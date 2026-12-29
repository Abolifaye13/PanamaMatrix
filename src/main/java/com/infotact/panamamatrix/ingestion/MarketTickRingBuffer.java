package com.infotact.panamamatrix.ingestion;

import com.infotact.panamamatrix.memory.OffHeapSlabAllocator;

import java.lang.foreign.MemorySegment;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Lock-free Single-Producer Single-Consumer (SPSC) off-heap ring buffer
 * backed by {@link OffHeapSlabAllocator}.
 *
 * <p>Do not call {@code allocator.reset()} while this ring buffer is active.</p>
 */
public final class MarketTickRingBuffer {

    private final MemorySegment buffer;
    private final int capacity;
    private final int mask;

    private final AtomicLong writeCursor = new AtomicLong(0L);
    private final AtomicLong readCursor = new AtomicLong(0L);

    public MarketTickRingBuffer(
            OffHeapSlabAllocator allocator,
            int capacity
    ) {
        Objects.requireNonNull(allocator, "Allocator cannot be null");

        if (capacity <= 0 || (capacity & (capacity - 1)) != 0) {
            throw new IllegalArgumentException(
                    "Capacity must be a power of 2, got: " + capacity
            );
        }

        this.capacity = capacity;
        this.mask = capacity - 1;

        long size = (long) capacity * TickLayout.SLOT_SIZE_BYTES;
        this.buffer = allocator.allocate(size, TickLayout.SLOT_SIZE_BYTES);
        this.buffer.fill((byte) 0);
    }

    // Producer: Write tick
    public boolean tryPublish(
            long timestampNanos,
            long volume,
            double price,
            double bid,
            double ask,
            int symbolId
    ) {
        validateTick(volume, price, bid, ask, symbolId);

        long write = writeCursor.getPlain();
        long read = readCursor.getAcquire();

        if (write - read >= capacity) {
            return false;
        }

        long offset = (write & mask) * TickLayout.SLOT_SIZE_BYTES;

        buffer.set(TickLayout.TIMESTAMP_LAYOUT,
                offset + TickLayout.TIMESTAMP_OFFSET, timestampNanos);
        buffer.set(TickLayout.VOLUME_LAYOUT,
                offset + TickLayout.VOLUME_OFFSET, volume);
        buffer.set(TickLayout.PRICE_LAYOUT,
                offset + TickLayout.PRICE_OFFSET, price);
        buffer.set(TickLayout.BID_LAYOUT,
                offset + TickLayout.BID_OFFSET, bid);
        buffer.set(TickLayout.ASK_LAYOUT,
                offset + TickLayout.ASK_OFFSET, ask);
        buffer.set(TickLayout.SYMBOL_ID_LAYOUT,
                offset + TickLayout.SYMBOL_ID_OFFSET, symbolId);

        long sequence = write + 1L;
        buffer.set(TickLayout.SEQUENCE_LAYOUT,
                offset + TickLayout.SEQUENCE_OFFSET, sequence);

        writeCursor.setRelease(sequence);
        return true;
    }

    // Consumer: Read tick
    public boolean tryRead(TickHandler handler) {
        Objects.requireNonNull(handler, "Tick handler cannot be null");

        long read = readCursor.getPlain();
        long write = writeCursor.getAcquire();

        if (write - read <= 0L) {
            return false;
        }

        long offset = (read & mask) * TickLayout.SLOT_SIZE_BYTES;

        long sequence = buffer.get(TickLayout.SEQUENCE_LAYOUT,
                offset + TickLayout.SEQUENCE_OFFSET);
        long timestampNanos = buffer.get(TickLayout.TIMESTAMP_LAYOUT,
                offset + TickLayout.TIMESTAMP_OFFSET);
        long volume = buffer.get(TickLayout.VOLUME_LAYOUT,
                offset + TickLayout.VOLUME_OFFSET);
        double price = buffer.get(TickLayout.PRICE_LAYOUT,
                offset + TickLayout.PRICE_OFFSET);
        double bid = buffer.get(TickLayout.BID_LAYOUT,
                offset + TickLayout.BID_OFFSET);
        double ask = buffer.get(TickLayout.ASK_LAYOUT,
                offset + TickLayout.ASK_OFFSET);
        int symbolId = buffer.get(TickLayout.SYMBOL_ID_LAYOUT,
                offset + TickLayout.SYMBOL_ID_OFFSET);

        // Release slot before invoking callback so a slow handler does not block the producer
        readCursor.setRelease(read + 1L);

        handler.onTick(
                sequence - 1L,
                timestampNanos,
                volume,
                price,
                bid,
                ask,
                symbolId
        );
        return true;
    }

    public int capacity() {
        return capacity;
    }

    public long size() {
        return Math.max(0L, writeCursor.getAcquire() - readCursor.getAcquire());
    }

    public boolean isEmpty() {
        return size() == 0L;
    }

    public long byteSize() {
        return buffer.byteSize();
    }

    private static void validateTick(
            long volume,
            double price,
            double bid,
            double ask,
            int symbolId
    ) {
        if (symbolId < 0) {
            throw new IllegalArgumentException(
                    "Symbol ID must be non-negative, got: " + symbolId
            );
        }
        if (volume < 0) {
            throw new IllegalArgumentException(
                    "Volume must be non-negative, got: " + volume
            );
        }

        validatePositive(price, "Price");
        validatePositive(bid, "Bid");
        validatePositive(ask, "Ask");

        if (bid > ask) {
            throw new IllegalArgumentException(
                    "Bid cannot exceed ask (bid=" + bid + ", ask=" + ask + ")"
            );
        }
    }

    private static void validatePositive(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(
                    fieldName + " must be a positive finite number, got: " + value
            );
        }
    }

    @FunctionalInterface
    public interface TickHandler {
        void onTick(
                long sequence,
                long timestampNanos,
                long volume,
                double price,
                double bid,
                double ask,
                int symbolId
        );
    }
}
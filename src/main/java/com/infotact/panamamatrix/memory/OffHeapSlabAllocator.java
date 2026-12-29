
package com.infotact.panamamatrix.memory;

import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException;
import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException.ErrorCode;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * High-performance off-heap slab allocator backed by
 * Project Panama's Foreign Function & Memory API.
 *
 * Supports aligned allocation, concurrent access,
 * lifecycle management and allocation metrics.
 */
public final class OffHeapSlabAllocator implements AutoCloseable {

    public static final long DEFAULT_SLAB_SIZE_BYTES =
            2L * 1024 * 1024 * 1024;

    public static final long DEFAULT_ALIGNMENT_BYTES = 64L;

    private final Arena arena;
    private final MemorySegment slab;
    private final long totalBytes;

    private final AtomicLong offset = new AtomicLong(0L);
    private final AtomicBoolean closed = new AtomicBoolean(false);

    // Allocation metrics
    private final AtomicLong allocationCount = new AtomicLong(0);
    private final AtomicLong paddingBytes = new AtomicLong(0);
    private final AtomicLong peakUsedBytes = new AtomicLong(0);
    private final AtomicLong failedAllocations = new AtomicLong(0);

    private final ReentrantReadWriteLock lifecycleLock =
            new ReentrantReadWriteLock();

    private final Lock readLock = lifecycleLock.readLock();
    private final Lock writeLock = lifecycleLock.writeLock();

    public OffHeapSlabAllocator() {
        this(DEFAULT_SLAB_SIZE_BYTES);
    }

    public OffHeapSlabAllocator(long totalBytes) {

        if (totalBytes <= 0) {
            throw new OffHeapMemoryException(
                    ErrorCode.INVALID_ARGUMENT,
                    "Slab size must be positive, got: " + totalBytes
            );
        }

        this.totalBytes = totalBytes;
        this.arena = Arena.ofShared();

        try {
            this.slab = arena.allocate(
                    totalBytes,
                    DEFAULT_ALIGNMENT_BYTES
            );

        } catch (OutOfMemoryError | IllegalArgumentException e) {

            this.arena.close();
            this.closed.set(true);

            throw new OffHeapMemoryException(
                    ErrorCode.ALLOCATION_FAILED,
                    "Failed to allocate off-heap slab of "
                            + totalBytes + " bytes",
                    e
            );
        }
    }

    /**
     * Allocates using default 64-byte alignment.
     */
    public MemorySegment allocate(long byteSize) {
        return allocate(byteSize, DEFAULT_ALIGNMENT_BYTES);
    }

    /**
     * Allocates an aligned memory slice.
     */
    public MemorySegment allocate(
            long byteSize,
            long byteAlignment
    ) {

        readLock.lock();

        try {
            try {
                ensureOpen();

                if (byteSize <= 0) {
                    throw new OffHeapMemoryException(
                            ErrorCode.INVALID_ARGUMENT,
                            "Allocation size must be positive, got: "
                                    + byteSize
                    );
                }

                if (byteAlignment <= 0
                        || (byteAlignment & (byteAlignment - 1)) != 0) {

                    throw new OffHeapMemoryException(
                            ErrorCode.INVALID_ARGUMENT,
                            "Alignment must be a positive power of two, got: "
                                    + byteAlignment
                    );
                }

                long baseAddress = slab.address();
                long mask = byteAlignment - 1;

                while (true) {

                    long current = offset.get();

                    long addressRemainder =
                            (baseAddress & mask) + (current & mask);

                    long padding =
                            (byteAlignment
                                    - (addressRemainder & mask)) & mask;

                    // Check padding arithmetic overflow.
                    if (current > Long.MAX_VALUE - padding) {
                        throw allocationFailed(
                                "Allocation offset overflow"
                        );
                    }

                    long alignedOffset = current + padding;

                    // Check allocation size overflow.
                    if (byteSize > Long.MAX_VALUE - alignedOffset) {
                        throw allocationFailed(
                                "Allocation size overflow"
                        );
                    }

                    long nextOffset = alignedOffset + byteSize;

                    if (nextOffset > totalBytes) {
                        throw allocationFailed(
                                "Off-heap slab exhausted: requested "
                                        + byteSize
                                        + " bytes, capacity "
                                        + totalBytes
                        );
                    }

                    if (offset.compareAndSet(current, nextOffset)) {

                        paddingBytes.addAndGet(padding);
                        allocationCount.incrementAndGet();

                        // Track highest memory usage.
                        peakUsedBytes.accumulateAndGet(
                                nextOffset,
                                Math::max
                        );

                        return slab.asSlice(
                                alignedOffset,
                                byteSize
                        );
                    }
                }

            } catch (OffHeapMemoryException e) {
                failedAllocations.incrementAndGet();
                throw e;
            }

        } finally {
            readLock.unlock();
        }
    }

    /**
     * Creates an allocation failure exception.
     */
    private OffHeapMemoryException allocationFailed(String message) {
        return new OffHeapMemoryException(
                ErrorCode.ALLOCATION_FAILED,
                message
        );
    }

    /**
     * Resets the bump pointer.
     * Previously allocated slices must not be in use.
     *
     * Allocation counters and historical peak usage
     * are retained across resets.
     */
    public void reset() {

        writeLock.lock();

        try {
            ensureOpen();
            offset.set(0L);

        } finally {
            writeLock.unlock();
        }
    }

    /**
     * Returns a snapshot of memory usage and allocation metrics.
     */
    public MemoryMetrics getMetrics() {

        readLock.lock();

        try {
            long used = offset.get();

            return new MemoryMetrics(
                    totalBytes,
                    used,
                    totalBytes - used,
                    closed.get(),
                    allocationCount.get(),
                    paddingBytes.get(),
                    peakUsedBytes.get(),
                    failedAllocations.get()
            );

        } finally {
            readLock.unlock();
        }
    }

    public boolean isClosed() {
        return closed.get();
    }

    /**
     * Releases native memory safely.
     */
    @Override
    public void close() {

        writeLock.lock();

        try {
            if (closed.compareAndSet(false, true)) {
                arena.close();
            }

        } finally {
            writeLock.unlock();
        }
    }

    /**
     * Ensures allocator is open.
     */
    private void ensureOpen() {

        if (closed.get()) {
            throw new OffHeapMemoryException(
                    ErrorCode.ARENA_CLOSED,
                    "Off-heap slab allocator is already closed."
            );
        }
    }
}

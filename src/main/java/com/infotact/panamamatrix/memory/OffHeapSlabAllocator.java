package com.infotact.panamamatrix.memory;

import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException;
import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException.ErrorCode;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
/**
 * High-performance, lock-free off-heap slab allocator backed by Project Panama's
 * Foreign Function & Memory (FFM) API.
 *
 * <p>Pre-allocates a contiguous native memory slab (default 2 GB) aligned to 64-byte
 * cache lines for SIMD/Vector API efficiency and serves zero-GC slices via atomic
 * bump-pointer allocation.</p>
 */
public final class OffHeapSlabAllocator implements AutoCloseable {

    public static final long DEFAULT_SLAB_SIZE_BYTES = 2L * 1024 * 1024 * 1024; // 2 GB
    public static final long DEFAULT_ALIGNMENT_BYTES = 64L; // 64-byte SIMD / cache-line alignment

    private final Arena arena;
    private final MemorySegment slab;
    private final long totalBytes;
    private final AtomicLong offset = new AtomicLong(0L);
    private final AtomicBoolean closed = new AtomicBoolean(false);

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
            this.slab = arena.allocate(totalBytes, DEFAULT_ALIGNMENT_BYTES);
        } catch (OutOfMemoryError | IllegalArgumentException e) {
            this.arena.close();
            this.closed.set(true);
            throw new OffHeapMemoryException(
                    ErrorCode.ALLOCATION_FAILED,
                    "Failed to allocate off-heap slab of " + totalBytes + " bytes",
                    e
            );
        }
    }


//     Allocates an aligned slice from the pre-allocated off-heap slab using default 64-byte alignment.
    public MemorySegment allocate(long byteSize) {
        return allocate(byteSize, DEFAULT_ALIGNMENT_BYTES);
    }


//      Lock-free bump-pointer allocation with explicit power-of-two byte alignment.

    public MemorySegment allocate(long byteSize, long byteAlignment) {
        ensureOpen();
        if (byteSize <= 0) {
            throw new OffHeapMemoryException(
                    ErrorCode.INVALID_ARGUMENT,
                    "Allocation size must be positive, got: " + byteSize
            );
        }
        if (byteAlignment <= 0 || (byteAlignment & (byteAlignment - 1)) != 0) {
            throw new OffHeapMemoryException(
                    ErrorCode.INVALID_ARGUMENT,
                    "Alignment must be a positive power of two, got: " + byteAlignment
            );
        }

        while (true) {
            long current = offset.get();
            long alignedOffset = alignUp(current, byteAlignment);
            long nextOffset = alignedOffset + byteSize;

            if (alignedOffset < current || nextOffset < alignedOffset || nextOffset > totalBytes) {
                throw new OffHeapMemoryException(
                        ErrorCode.ALLOCATION_FAILED,
                        String.format(
                                "Off-heap slab exhausted: requested %d bytes (aligned offset %d), total capacity %d bytes",
                                byteSize, alignedOffset, totalBytes
                        )
                );
            }

            if (offset.compareAndSet(current, nextOffset)) {
                return slab.asSlice(alignedOffset, byteSize);
            }
        }
    }


//      Resets the bump pointer back to zero so the slab can be reused without OS syscalls.
    public void reset() {
        ensureOpen();
        offset.set(0L);
    }


//      Returns an immutable point-in-time snapshot of off-heap memory usage.
    public MemoryMetrics getMetrics() {
        long used = offset.get();
        return new MemoryMetrics(totalBytes, used, totalBytes - used, closed.get());
    }

    public boolean isClosed() {
        return closed.get();
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            arena.close();
        }
    }

    private void ensureOpen() {
        if (closed.get()) {
            throw new OffHeapMemoryException(
                    ErrorCode.ARENA_CLOSED,
                    "Off-heap slab allocator is already closed."
            );
        }
    }

    private static long alignUp(long value, long alignment) {
        return (value + alignment - 1L) & -alignment;
    }
}
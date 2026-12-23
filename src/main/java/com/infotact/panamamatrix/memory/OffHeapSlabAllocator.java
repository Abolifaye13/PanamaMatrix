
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
 * Pre-allocates a contiguous native memory slab and
 * serves aligned memory slices using atomic bump-pointer allocation.
 *
 * Lifecycle operations are synchronized to prevent allocation
 * from racing with reset() or close().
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
     * Allocates an aligned slice using default 64-byte alignment.
     */
    public MemorySegment allocate(long byteSize) {
        return allocate(byteSize, DEFAULT_ALIGNMENT_BYTES);
    }

    /**
     * Allocates a memory slice with the requested power-of-two
     * alignment using the actual native memory address.
     *
     * Read lock prevents close() and reset() from running
     * while an allocation is in progress.
     */
    public MemorySegment allocate(
            long byteSize,
            long byteAlignment
    ) {

        readLock.lock();

        try {
            ensureOpen();

            if (byteSize <= 0) {
                throw new OffHeapMemoryException(
                        ErrorCode.INVALID_ARGUMENT,
                        "Allocation size must be positive, got: " + byteSize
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

                // Calculate padding using the actual native address.
                long addressRemainder =
                        (baseAddress & mask) + (current & mask);

                long padding =
                        (byteAlignment
                                - (addressRemainder & mask)) & mask;

                long alignedOffset = current + padding;
                long nextOffset = alignedOffset + byteSize;

                // Validate arithmetic overflow and slab capacity.
                if (alignedOffset < current
                        || nextOffset < alignedOffset
                        || nextOffset > totalBytes) {

                    throw new OffHeapMemoryException(
                            ErrorCode.ALLOCATION_FAILED,
                            String.format(
                                    "Off-heap slab exhausted: requested %d bytes "
                                            + "(aligned offset %d), "
                                            + "total capacity %d bytes",
                                    byteSize,
                                    alignedOffset,
                                    totalBytes
                            )
                    );
                }

                if (offset.compareAndSet(current, nextOffset)) {

                    return slab.asSlice(
                            alignedOffset,
                            byteSize
                    );
                }
            }

        } finally {
            readLock.unlock();
        }
    }

    /**
     * Resets the bump pointer so the slab can be reused.
     *
     * Write lock prevents concurrent allocations during reset.
     * Call only when no previously allocated slices are in use.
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
     * Returns a snapshot of current off-heap memory usage.
     */
    public MemoryMetrics getMetrics() {

        readLock.lock();

        try {
            long used = offset.get();

            return new MemoryMetrics(
                    totalBytes,
                    used,
                    totalBytes - used,
                    closed.get()
            );

        } finally {
            readLock.unlock();
        }
    }

    public boolean isClosed() {
        return closed.get();
    }

    /**
     * Releases native memory.
     *
     * Write lock ensures no allocation or reset operation
     * is in progress when the arena is closed.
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
     * Ensures allocator is still open.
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

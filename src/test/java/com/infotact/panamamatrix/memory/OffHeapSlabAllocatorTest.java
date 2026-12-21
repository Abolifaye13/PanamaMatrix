package com.infotact.panamamatrix.memory;

import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException;
import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException.ErrorCode;
import org.junit.jupiter.api.Test;

import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

import static org.junit.jupiter.api.Assertions.*;

class OffHeapSlabAllocatorTest {

    @Test
    void shouldAllocateAlignedSlicesAndTrackMetrics() {
        try (OffHeapSlabAllocator allocator = new OffHeapSlabAllocator(1024)) {
            MemorySegment first = allocator.allocate(100);
            assertEquals(100, first.byteSize());
            assertEquals(0, first.address() % 64);

            first.set(ValueLayout.JAVA_FLOAT, 0, 42.5f);
            first.set(ValueLayout.JAVA_FLOAT, 4, 99.25f);
            assertEquals(42.5f, first.get(ValueLayout.JAVA_FLOAT, 0));
            assertEquals(99.25f, first.get(ValueLayout.JAVA_FLOAT, 4));

            // Next allocation aligns to 128 (next 64-byte boundary after 100)
            MemorySegment second = allocator.allocate(64);
            assertEquals(0, second.address() % 64);

            MemoryMetrics metrics = allocator.getMetrics();
            assertEquals(1024, metrics.totalBytes());
            assertEquals(192, metrics.usedBytes());
            assertEquals(832, metrics.freeBytes());
            assertFalse(metrics.closed());
        }
    }

    @Test
    void shouldResetBumpPointerForZeroCostReuse() {
        try (OffHeapSlabAllocator allocator = new OffHeapSlabAllocator(512)) {
            allocator.allocate(256);
            assertEquals(256, allocator.getMetrics().usedBytes());

            allocator.reset();
            assertEquals(0, allocator.getMetrics().usedBytes());
            assertEquals(512, allocator.getMetrics().freeBytes());

            MemorySegment reused = allocator.allocate(512);
            assertEquals(512, reused.byteSize());
        }
    }

    @Test
    void shouldEnforceCapacityAndClosedArenaGuards() {
        OffHeapSlabAllocator allocator = new OffHeapSlabAllocator(256);
        allocator.allocate(200);

        OffHeapMemoryException exhausted = assertThrows(
                OffHeapMemoryException.class,
                () -> allocator.allocate(100)
        );
        assertEquals(ErrorCode.ALLOCATION_FAILED, exhausted.getErrorCode());

        allocator.close();
        assertTrue(allocator.isClosed());
        assertTrue(allocator.getMetrics().closed());

        OffHeapMemoryException afterClose = assertThrows(
                OffHeapMemoryException.class,
                () -> allocator.allocate(16)
        );
        assertEquals(ErrorCode.ARENA_CLOSED, afterClose.getErrorCode());

        assertDoesNotThrow(allocator::close);
    }

    @Test
    void shouldRejectInvalidArguments() {
        assertThrows(OffHeapMemoryException.class, () -> new OffHeapSlabAllocator(0));
        assertThrows(OffHeapMemoryException.class, () -> new OffHeapSlabAllocator(-64));

        try (OffHeapSlabAllocator allocator = new OffHeapSlabAllocator(512)) {
            assertThrows(OffHeapMemoryException.class, () -> allocator.allocate(0));
            assertThrows(OffHeapMemoryException.class, () -> allocator.allocate(-10));
            assertThrows(OffHeapMemoryException.class, () -> allocator.allocate(64, 3)); // non-power-of-2
        }
    }

    @Test
    void shouldAllocateDefaultTwoGigabyteSlabOffHeap() {
        try (OffHeapSlabAllocator allocator = new OffHeapSlabAllocator()) {
            assertEquals(OffHeapSlabAllocator.DEFAULT_SLAB_SIZE_BYTES, allocator.getMetrics().totalBytes());

            MemorySegment buffer = allocator.allocate(1024 * Float.BYTES);
            buffer.setAtIndex(ValueLayout.JAVA_FLOAT, 512, 123.45f);
            assertEquals(123.45f, buffer.getAtIndex(ValueLayout.JAVA_FLOAT, 512));
        }
    }
}
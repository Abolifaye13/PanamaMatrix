
package com.infotact.panamamatrix.memory;

import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException;
import com.infotact.panamamatrix.memory.exception.OffHeapMemoryException.ErrorCode;
import org.junit.jupiter.api.Test;

import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class OffHeapSlabAllocatorTest {

    @Test
    void shouldAllocateAlignedSlicesAndTrackMetrics() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(1024)) {

            MemorySegment first = allocator.allocate(100);

            assertEquals(100, first.byteSize());
            assertEquals(0, first.address() % 64);

            first.set(ValueLayout.JAVA_FLOAT, 0, 42.5f);
            first.set(ValueLayout.JAVA_FLOAT, 4, 99.25f);

            assertEquals(42.5f,
                    first.get(ValueLayout.JAVA_FLOAT, 0));
            assertEquals(99.25f,
                    first.get(ValueLayout.JAVA_FLOAT, 4));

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
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(512)) {

            allocator.allocate(256);

            assertEquals(256,
                    allocator.getMetrics().usedBytes());

            allocator.reset();

            assertEquals(0,
                    allocator.getMetrics().usedBytes());
            assertEquals(512,
                    allocator.getMetrics().freeBytes());

            MemorySegment reused = allocator.allocate(512);

            assertEquals(512, reused.byteSize());
        }
    }

    @Test
    void shouldEnforceCapacityAndClosedArenaGuards() {
        OffHeapSlabAllocator allocator =
                new OffHeapSlabAllocator(256);

        allocator.allocate(200);

        OffHeapMemoryException exhausted = assertThrows(
                OffHeapMemoryException.class,
                () -> allocator.allocate(100)
        );

        assertEquals(
                ErrorCode.ALLOCATION_FAILED,
                exhausted.getErrorCode()
        );

        allocator.close();

        assertTrue(allocator.isClosed());
        assertTrue(allocator.getMetrics().closed());

        OffHeapMemoryException afterClose = assertThrows(
                OffHeapMemoryException.class,
                () -> allocator.allocate(16)
        );

        assertEquals(
                ErrorCode.ARENA_CLOSED,
                afterClose.getErrorCode()
        );

        assertDoesNotThrow(allocator::close);
    }

    @Test
    void shouldRejectInvalidArguments() {
        assertThrows(
                OffHeapMemoryException.class,
                () -> new OffHeapSlabAllocator(0)
        );

        assertThrows(
                OffHeapMemoryException.class,
                () -> new OffHeapSlabAllocator(-64)
        );

        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(512)) {

            assertThrows(
                    OffHeapMemoryException.class,
                    () -> allocator.allocate(0)
            );

            assertThrows(
                    OffHeapMemoryException.class,
                    () -> allocator.allocate(-10)
            );

            assertThrows(
                    OffHeapMemoryException.class,
                    () -> allocator.allocate(64, 3)
            );
        }
    }

    @Test
    void shouldAllocateDefaultTwoGigabyteSlabOffHeap() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator()) {

            assertEquals(
                    OffHeapSlabAllocator.DEFAULT_SLAB_SIZE_BYTES,
                    allocator.getMetrics().totalBytes()
            );

            MemorySegment buffer =
                    allocator.allocate(1024 * Float.BYTES);

            buffer.setAtIndex(
                    ValueLayout.JAVA_FLOAT,
                    512,
                    123.45f
            );

            assertEquals(
                    123.45f,
                    buffer.getAtIndex(ValueLayout.JAVA_FLOAT, 512)
            );
        }
    }

    @Test
    void shouldRejectZeroAndNegativeAlignment() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(512)) {

            assertThrows(
                    OffHeapMemoryException.class,
                    () -> allocator.allocate(16, 0)
            );

            assertThrows(
                    OffHeapMemoryException.class,
                    () -> allocator.allocate(16, -64)
            );
        }
    }

    @Test
    void shouldRejectAllocationSizeOverflow() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(512)) {

            allocator.allocate(64);

            OffHeapMemoryException exception = assertThrows(
                    OffHeapMemoryException.class,
                    () -> allocator.allocate(Long.MAX_VALUE)
            );

            assertEquals(
                    ErrorCode.ALLOCATION_FAILED,
                    exception.getErrorCode()
            );
        }
    }

    @Test
    void shouldSupport128And256ByteAlignment() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(4096)) {

            MemorySegment first = allocator.allocate(32, 128);
            MemorySegment second = allocator.allocate(32, 256);
            MemorySegment third = allocator.allocate(32, 128);

            assertEquals(0, first.address() % 128);
            assertEquals(0, second.address() % 256);
            assertEquals(0, third.address() % 128);
        }
    }

    @Test
    void shouldAllocateNonOverlappingSlicesConcurrently()
            throws InterruptedException,
                   ExecutionException,
                   TimeoutException {

        int threadCount = 8;
        int allocationsPerThread = 100;
        int allocationSize = 64;

        int totalAllocations =
                threadCount * allocationsPerThread;

        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(65536)) {

            ExecutorService executor =
                    Executors.newFixedThreadPool(threadCount);

            try {
                CountDownLatch startLatch =
                        new CountDownLatch(1);

                List<Future<List<MemorySegment>>> futures =
                        new ArrayList<>();

                for (int thread = 0;
                     thread < threadCount;
                     thread++) {

                    futures.add(executor.submit(() -> {

                        List<MemorySegment> allocated =
                                new ArrayList<>();

                        startLatch.await();

                        for (int i = 0;
                             i < allocationsPerThread;
                             i++) {

                            allocated.add(
                                    allocator.allocate(allocationSize)
                            );
                        }

                        return allocated;
                    }));
                }

                startLatch.countDown();

                List<MemorySegment> allSegments =
                        new ArrayList<>();

                for (Future<List<MemorySegment>> future : futures) {
                    allSegments.addAll(
                            future.get(10, TimeUnit.SECONDS)
                    );
                }

                assertEquals(
                        totalAllocations,
                        allSegments.size()
                );

                List<Long> addresses = allSegments.stream()
                        .map(MemorySegment::address)
                        .sorted()
                        .toList();

                for (int i = 1; i < addresses.size(); i++) {

                    long previousEnd =
                            addresses.get(i - 1) + allocationSize;

                    assertTrue(
                            addresses.get(i) >= previousEnd,
                            "Concurrent allocations overlap"
                    );
                }

                assertEquals(
                        totalAllocations * allocationSize,
                        allocator.getMetrics().usedBytes()
                );

            } finally {
                executor.shutdownNow();

                assertTrue(
                        executor.awaitTermination(
                                5,
                                TimeUnit.SECONDS
                        ),
                        "Executor did not terminate in time"
                );
            }
        }
    }

    @Test
    void shouldHandleConcurrentAllocationAndCloseSafely()
            throws InterruptedException,
                   ExecutionException,
                   TimeoutException {

        int threadCount = 4;

        OffHeapSlabAllocator allocator =
                new OffHeapSlabAllocator(1024 * 1024);

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch allocationStarted =
                new CountDownLatch(threadCount);

        CountDownLatch continueAllocation =
                new CountDownLatch(1);

        List<Future<Void>> futures = new ArrayList<>();

        try {
            for (int thread = 0;
                 thread < threadCount;
                 thread++) {

                futures.add(executor.submit(() -> {

                    // Initial allocation must succeed before close.
                    MemorySegment initial =
                            allocator.allocate(64);

                    assertEquals(64, initial.byteSize());

                    allocationStarted.countDown();

                    continueAllocation.await();

                    // Allocation after close must be rejected.
                    OffHeapMemoryException exception =
                            assertThrows(
                                    OffHeapMemoryException.class,
                                    () -> allocator.allocate(64)
                            );

                    assertEquals(
                            ErrorCode.ARENA_CLOSED,
                            exception.getErrorCode()
                    );

                    return null;
                }));
            }

            assertTrue(
                    allocationStarted.await(5, TimeUnit.SECONDS),
                    "Workers did not complete initial allocations"
            );

            // All workers have completed their initial allocations.
            allocator.close();

            continueAllocation.countDown();

            for (Future<Void> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

            assertTrue(allocator.isClosed());

            assertTrue(
                    allocator.getMetrics().closed()
            );

            assertDoesNotThrow(allocator::close);

        } finally {
            continueAllocation.countDown();
            allocator.close();

            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(
                            5,
                            TimeUnit.SECONDS
                    ),
                    "Executor did not terminate in time"
            );
        }
    }

    @Test
    void shouldTrackSuccessfulAllocationsAndAlignmentPadding() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(1024)) {

            allocator.allocate(100);
            allocator.allocate(64);

            MemoryMetrics metrics = allocator.getMetrics();

            assertEquals(2, metrics.allocationCount());
            assertEquals(28, metrics.paddingBytes());
            assertEquals(192, metrics.peakUsedBytes());
            assertEquals(0, metrics.failedAllocations());
        }
    }

    @Test
    void shouldTrackFailedAllocations() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(256)) {

            allocator.allocate(200);

            assertThrows(
                    OffHeapMemoryException.class,
                    () -> allocator.allocate(100)
            );

            MemoryMetrics metrics = allocator.getMetrics();

            assertEquals(1, metrics.allocationCount());
            assertEquals(1, metrics.failedAllocations());
        }
    }

    @Test
    void shouldPreserveHistoricalMetricsAfterReset() {
        try (OffHeapSlabAllocator allocator =
                     new OffHeapSlabAllocator(512)) {

            allocator.allocate(128);
            allocator.reset();

            MemoryMetrics metrics = allocator.getMetrics();

            assertEquals(0, metrics.usedBytes());
            assertEquals(1, metrics.allocationCount());
            assertEquals(128, metrics.peakUsedBytes());
        }
    }

}

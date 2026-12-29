
package com.infotact.panamamatrix.memory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemoryMetricsTest {

    @Test
    void utilizationPercentShouldReturnZeroWhenTotalBytesIsZero() {
        MemoryMetrics metrics = new MemoryMetrics(0, 0, 0, false);
        assertEquals(0.0, metrics.utilizationPercent());
    }

    @Test
    void utilizationPercentShouldReturnFiftyPercent() {
        MemoryMetrics metrics = new MemoryMetrics(1000, 500, 500, false);
        assertEquals(50.0, metrics.utilizationPercent());
    }

    @Test
    void utilizationPercentShouldReturnHundredPercent() {
        MemoryMetrics metrics = new MemoryMetrics(1000, 1000, 0, false);
        assertEquals(100.0, metrics.utilizationPercent());
    }

    @Test
    void utilizationPercentShouldReturnZeroWhenUsedBytesIsZero() {
        MemoryMetrics metrics = new MemoryMetrics(1000, 0, 1000, false);
        assertEquals(0.0, metrics.utilizationPercent());
    }

    @Test
    void shouldReturnCorrectMemoryValues() {
        MemoryMetrics metrics = new MemoryMetrics(1000, 400, 600, true);

        assertEquals(1000, metrics.totalBytes());
        assertEquals(400, metrics.usedBytes());
        assertEquals(600, metrics.freeBytes());
        assertTrue(metrics.closed());
    }

    @Test
    void shouldPreserveBackwardCompatibleConstructor() {
        MemoryMetrics metrics = new MemoryMetrics(1000, 400, 600, false);

        assertEquals(0, metrics.allocationCount());
        assertEquals(0, metrics.paddingBytes());
        assertEquals(400, metrics.peakUsedBytes());
        assertEquals(0, metrics.failedAllocations());
    }

    @Test
    void shouldReturnExtendedAllocationMetrics() {
        MemoryMetrics metrics =
                new MemoryMetrics(2048, 512, 1536, false,
                        5, 32, 768, 2);

        assertEquals(5, metrics.allocationCount());
        assertEquals(32, metrics.paddingBytes());
        assertEquals(768, metrics.peakUsedBytes());
        assertEquals(2, metrics.failedAllocations());
    }
}

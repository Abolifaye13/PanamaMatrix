
package com.infotact.panamamatrix.memory;

public record MemoryMetrics(
        long totalBytes,
        long usedBytes,
        long freeBytes,
        boolean closed,
        long allocationCount,
        long paddingBytes,
        long peakUsedBytes,
        long failedAllocations
) {

    // Backward-compatible constructor
    public MemoryMetrics(
            long totalBytes,
            long usedBytes,
            long freeBytes,
            boolean closed
    ) {
        this(
                totalBytes,
                usedBytes,
                freeBytes,
                closed,
                0,
                0,
                usedBytes,
                0
        );
    }

    public double utilizationPercent() {
        if (totalBytes <= 0) {
            return 0.0;
        }

        return (usedBytes * 100.0) / totalBytes;
    }
}

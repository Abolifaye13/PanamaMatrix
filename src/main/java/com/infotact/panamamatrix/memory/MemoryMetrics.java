package com.infotact.panamamatrix.memory;

public record MemoryMetrics(
        long totalBytes,
        long usedBytes,
        long freeBytes,
        boolean closed
) {
    public double utilizationPercent() {

        if (totalBytes == 0) {
            return 0.0;
        }

        double percentage = (usedBytes * 100.0) / totalBytes;

        return percentage;
    }
}
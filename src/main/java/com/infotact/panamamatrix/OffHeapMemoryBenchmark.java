
package com.infotact.panamamatrix;

import com.infotact.panamamatrix.memory.OffHeapSlabAllocator;

import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.*;

@State(Scope.Thread)
@BenchmarkMode({Mode.AverageTime, Mode.Throughput})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class OffHeapMemoryBenchmark {

    private static final long DOUBLE_BYTES = Double.BYTES;

    @Param({"10", "1000", "100000"})
    public int inputSize;

    private double[] heapData;

    private OffHeapSlabAllocator allocator;
    private MemorySegment offHeapData;

    /**
     * Initializes heap and off-heap memory once per benchmark trial.
     */
    @Setup(Level.Trial)
    public void setup() {

        if (inputSize <= 0) {
            throw new IllegalArgumentException(
                    "Input size must be positive"
            );
        }

        long requiredBytes = Math.multiplyExact(
                (long) inputSize,
                DOUBLE_BYTES
        );

        heapData = new double[inputSize];

        allocator = new OffHeapSlabAllocator(requiredBytes + 4096);

        offHeapData = allocator.allocate(
                requiredBytes,
                OffHeapSlabAllocator.DEFAULT_ALIGNMENT_BYTES
        );

        for (int i = 0; i < inputSize; i++) {

            double value = 100.0 + i;

            heapData[i] = value;

            offHeapData.setAtIndex(
                    ValueLayout.JAVA_DOUBLE,
                    i,
                    value
            );
        }
    }

    /**
     * Measures heap array allocation.
     */
    @Benchmark
    public double[] heapAllocation() {

        return new double[inputSize];
    }

    /**
     * Measures off-heap slice allocation from an existing slab.
     *
     * reset() reuses the slab. The benchmark is thread-scoped,
     * so each benchmark worker owns its allocator.
     */
    @Benchmark
    public MemorySegment offHeapAllocation() {

        allocator.reset();

        return allocator.allocate(
                (long) inputSize * DOUBLE_BYTES,
                OffHeapSlabAllocator.DEFAULT_ALIGNMENT_BYTES
        );
    }

    /**
     * Measures sequential heap array read/write operations.
     */
    @Benchmark
    public double heapReadWrite() {

        double total = 0.0;

        for (int i = 0; i < inputSize; i++) {

            heapData[i] = heapData[i] + 1.0;

            total += heapData[i];
        }

        return total;
    }

    /**
     * Measures sequential off-heap MemorySegment read/write operations.
     */
    @Benchmark
    public double offHeapReadWrite() {

        double total = 0.0;

        for (int i = 0; i < inputSize; i++) {

            double value = offHeapData.getAtIndex(
                    ValueLayout.JAVA_DOUBLE,
                    i
            );

            value += 1.0;

            offHeapData.setAtIndex(
                    ValueLayout.JAVA_DOUBLE,
                    i,
                    value
            );

            total += value;
        }

        return total;
    }

    /**
     * Measures batch processing using heap arrays.
     */
    @Benchmark
    public double heapBatchProcessing() {

        double total = 0.0;

        for (int i = 0; i < inputSize; i++) {
            total += heapData[i] * 5.0;
        }

        return total;
    }

    /**
     * Measures batch processing using off-heap memory.
     */
    @Benchmark
    public double offHeapBatchProcessing() {

        double total = 0.0;

        for (int i = 0; i < inputSize; i++) {

            total += offHeapData.getAtIndex(
                    ValueLayout.JAVA_DOUBLE,
                    i
            ) * 5.0;
        }

        return total;
    }

    /**
     * Releases native memory after the benchmark trial.
     */
    @TearDown(Level.Trial)
    public void tearDown() {

        if (allocator != null && !allocator.isClosed()) {
            allocator.close();
        }
    }
}

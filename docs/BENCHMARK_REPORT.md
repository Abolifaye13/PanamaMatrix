# PanamaMatrix – JMH Benchmark Report

## 1. Introduction

This report documents JMH performance benchmarking for PanamaMatrix. It includes the initial synthetic pricing baseline and a comparison of heap and off-heap memory operations using the OffHeapSlabAllocator.

## 2. Benchmark Environment

| Component | Configuration |
|---|---|
| Programming Language | Java 21 |
| Benchmark Framework | JMH 1.37 |
| Build Tool | Maven 3.10.3 |
| Operating System | Windows 11 |
| Benchmark Modes | Average Time, Throughput |
| JVM | OpenJDK 64-Bit Server VM, 21.0.13.1 |

## 3. Benchmark Configuration

- Warm-up iterations: 3
- Measurement iterations: 5
- Forks: 2
- Warm-up duration: 1 second
- Measurement duration: 1 second
- Input sizes: 10, 1,000, 100,000
- Threads: 1

## 4. Benchmarks Implemented

### 4.1 Baseline Arithmetic

A fixed arithmetic calculation using price, quantity, and discount.

### 4.2 Batch Pricing Baseline

Loops through synthetic price and quantity arrays and calculates an aggregate value.

### 4.3 Heap vs Off-Heap Memory Benchmark

The additional `OffHeapMemoryBenchmark` compares:

- Heap array allocation.
- Off-heap slab-slice allocation using `OffHeapSlabAllocator`.
- Heap read/write operations.
- Off-heap read/write operations.
- Heap batch processing.
- Off-heap batch processing.

The existing `PricingBenchmark.java` remains unchanged.

## 5. Original Pricing Benchmark Results

### 5.1 Batch Pricing Baseline

| Input Size | Average Time (µs/op) | Throughput (ops/µs) |
|---:|---:|---:|
| 10 | 0.005 | 214.700 |
| 1,000 | 0.647 | 1.550 |
| 100,000 | 68.590 | 0.014 |

### 5.2 Baseline Arithmetic Throughput

| Input Size | Throughput (ops/µs) |
|---:|---:|
| 10 | 2127.205 |
| 1,000 | 2129.866 |
| 100,000 | 2130.369 |

## 6. Heap vs Off-Heap Results

The following results were collected using JMH 1.37, with the configured three warm-up iterations, five measurement iterations, and two forks.

### 6.1 Average Time

Lower values indicate lower average operation latency.

| Benchmark | Input Size | Average Time (µs/op) |
|---|---:|---:|
| Heap allocation | 10 | 0.008 |
| Heap allocation | 1,000 | 0.788 |
| Heap allocation | 100,000 | 83.142 |
| Off-heap allocation | 10 | 0.014 |
| Off-heap allocation | 1,000 | 0.014 |
| Off-heap allocation | 100,000 | 0.014 |
| Heap read/write | 10 | 0.004 |
| Heap read/write | 1,000 | 0.650 |
| Heap read/write | 100,000 | 69.049 |
| Off-heap read/write | 10 | 0.007 |
| Off-heap read/write | 1,000 | 0.660 |
| Off-heap read/write | 100,000 | 69.814 |
| Heap batch processing | 10 | 0.004 |
| Heap batch processing | 1,000 | 0.651 |
| Heap batch processing | 100,000 | 68.971 |
| Off-heap batch processing | 10 | 0.006 |
| Off-heap batch processing | 1,000 | 0.649 |
| Off-heap batch processing | 100,000 | 68.454 |

### 6.2 Throughput

Higher values indicate more operations completed per microsecond.

| Benchmark | Input Size | Throughput (ops/µs) |
|---|---:|---:|
| Heap allocation | 10 | 107.349 |
| Heap allocation | 1,000 | 1.248 |
| Heap allocation | 100,000 | 0.013 |
| Off-heap allocation | 10 | 66.639 |
| Off-heap allocation | 1,000 | 69.234 |
| Off-heap allocation | 100,000 | 70.392 |
| Heap read/write | 10 | 224.063 |
| Heap read/write | 1,000 | 1.532 |
| Heap read/write | 100,000 | 0.014 |
| Off-heap read/write | 10 | 128.997 |
| Off-heap read/write | 1,000 | 1.448 |
| Off-heap read/write | 100,000 | 0.014 |
| Heap batch processing | 10 | 230.782 |
| Heap batch processing | 1,000 | 1.545 |
| Heap batch processing | 100,000 | 0.014 |
| Off-heap batch processing | 10 | 170.200 |
| Off-heap batch processing | 1,000 | 1.534 |
| Off-heap batch processing | 100,000 | 0.014 |


### 6.3 Focused Allocation Benchmark — Input Size 1,000

A focused allocation benchmark was executed using JMH 1.37 with two forks, three warm-up iterations, and five measurement iterations per fork.

**Results**

| Benchmark | Mode | Score | Unit |
|---|---|---:|---|
| Heap allocation | Throughput | 1.299 | ops/µs |
| Off-heap slab-slice allocation | Throughput | 53.705 | ops/µs |
| Heap allocation | Average Time | 0.765 | µs/op |
| Off-heap slab-slice allocation | Average Time | 0.019 | µs/op |

**Benchmark configuration**
- Input size: 1,000
- Warm-up: 3 iterations
- Measurement: 5 iterations
- Forks: 2
- Threads: 1
- JMH version: 1.37
- JVM: OpenJDK 21.0.13.1

**Interpretation**

The off-heap slab-slice allocation benchmark reported lower average operation time than heap array allocation in this run. However, these operations are not equivalent: heap allocation creates a new array, whereas off-heap allocation reuses an existing native slab through the allocator's reset and slice-allocation mechanism.

Therefore, these measurements demonstrate the behavior of the implemented allocation strategies, not a definitive comparison of fresh heap and native-memory allocation performance.

The raw JMH results are saved in `reports/allocation-benchmark.json`.


## 7. Observations

- Heap allocation latency increases with input size.
- Off-heap slice allocation latency remains relatively stable in this benchmark.
- Heap read/write performs slightly better at input sizes 1,000 and 100,000.
- Heap and off-heap batch-processing results are close at larger input sizes.
- At input size 10, heap operations show higher throughput in read/write and batch-processing tests.
- Off-heap allocation throughput remains relatively stable across the tested input sizes.

These observations apply only to the tested implementation and environment.

## 8. Limitations

- The pricing benchmarks use synthetic calculations rather than the complete quantitative pricing engine.
- The off-heap allocation benchmark calls `allocator.reset()` before allocating a slab slice. Its measurement therefore includes reset and slice-allocation overhead; it does not measure fresh native-memory reservation.
- Heap allocation creates a new array, so the two allocation operations are not identical.
- Results depend on JVM behavior, hardware, operating system, and runtime conditions.
- JMH uses compiler blackholes in this environment; comparisons should be interpreted with appropriate caution.
- These results are not production performance measurements.
- Further profiling and repeated experiments are required before drawing general performance conclusions.

## 9. Future Improvements

- Benchmark actual quantitative pricing calculations.
- Separate allocator reset cost from off-heap allocation cost.
- Measure native-memory usage and allocation behavior.
- Evaluate larger workloads and multiple thread counts.
- Profile memory access and garbage-collection behavior.
- Perform additional controlled experiments.

## 10. Conclusion

The initial pricing baseline and heap-versus-off-heap benchmark suite have been executed successfully.

The results show that performance depends on the operation and workload size. Off-heap allocation has relatively stable measured latency in this implementation, while heap read/write and batch processing remain competitive.

Further profiling and controlled experiments are required to establish broader performance conclusions.

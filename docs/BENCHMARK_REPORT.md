# PanamaMatrix – JMH Benchmark Report

## 1. Introduction
This report documents the initial performance benchmarking performed for PanamaMatrix using Java Microbenchmark Harness (JMH). The objective is to establish a synthetic baseline for arithmetic and batch-processing operations.

## 2. Benchmark Environment

| Component | Configuration |
|---|---|
| Programming Language | Java 21 |
| Benchmark Framework | JMH 1.37 |
| Build Tool | Maven 3.10.3 |
| Operating System | Windows 11 |
| Benchmark Modes | Average Time, Throughput |

## 3. Benchmark Configuration
- Warm-up iterations: 3
- Measurement iterations: 5
- Forks: 2
- Warm-up duration: 1 second
- Measurement duration: 1 second
- Input sizes: 10, 1,000, 100,000

## 4. Benchmarks Implemented

### 4.1 Baseline Arithmetic
A fixed arithmetic calculation using price, quantity, and discount.

### 4.2 Batch Pricing Baseline
Loops through synthetic price and quantity arrays and calculates an aggregate value.

## 5. Benchmark Results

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

## 6. Observations
- Batch benchmark execution time increased as input size increased.
- Fixed arithmetic benchmark throughput remained relatively stable across input sizes.
- Both JMH benchmark methods executed successfully.
- These results are a preliminary synthetic baseline.

## 7. Limitations
- Synthetic arithmetic only; this is not the actual quantitative pricing engine.
- No off-heap memory allocation or access was measured.
- Results depend on the JVM, operating system, and hardware.
- These are not production performance measurements.

## 8. Future Benchmarking
After integration, benchmark:
- Actual pricing calculations.
- Off-heap allocation and deallocation.
- Off-heap read and write operations.
- Heap versus off-heap performance.
- Different workload sizes.

## 9. Conclusion
The initial JMH benchmarking infrastructure has been configured and successfully executed. Further benchmarking will be performed after integration of the pricing and off-heap modules.

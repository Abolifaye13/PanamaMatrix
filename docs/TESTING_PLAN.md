# PanamaMatrix – Testing Plan

## 1. Introduction

This document describes the testing strategy for the PanamaMatrix project, an off-heap quantitative pricing engine.

The purpose of testing is to verify correctness, reliability, memory safety, and performance of the application.

Testing is performed at different levels, including unit testing, integration testing, boundary testing, negative testing, and performance benchmarking.

## 2. Testing Objectives

- Verify the correctness of pricing calculations.
- Validate off-heap memory allocation and deallocation.
- Ensure correct memory access and prevent invalid memory operations.
- Verify integration between the pricing engine and off-heap memory modules.
- Identify edge cases and unexpected inputs.
- Measure application performance using JMH.
- Maintain code quality through automated tests and code coverage reports.

## 3. Testing Tools and Technologies

| Tool / Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Maven 3.10.3 | Build and dependency management |
| JUnit 5 | Unit testing |
| JaCoCo 0.8.14 | Code coverage measurement |
| JMH 1.37 | Performance benchmarking |
| Git and GitHub | Version control and collaboration |

## 4. Testing Strategy

### 4.1 Unit Testing

Unit testing verifies individual classes and methods independently.

Completed test classes:

| Test Class | Test Cases | Status |
|---|---:|---|
| MainTest | 1 | Passed |
| MemoryMetricsTest | 5 | Passed |
| OffHeapMemoryExceptionTest | 4 | Passed |
| **Total** | **10** | **Passed** |

MemoryMetricsTest covers:
- Zero total bytes.
- 50% utilization.
- 100% utilization.
- Zero used bytes.
- Record getters and closed status.

OffHeapMemoryExceptionTest covers:
- Error code storage.
- Error code in exception message.
- Cause preservation.
- All four supported error codes.

### 4.2 Integration Testing

Integration testing verifies that different project modules work together correctly.

Planned integration scenarios:
- Pricing engine integration with off-heap memory management.
- Correct transfer of pricing data between modules.
- Validation of memory access during pricing operations.
- Verification of resource cleanup after processing.

These tests remain pending until the pricing engine and actual off-heap memory manager are integrated.

### 4.3 Boundary Testing

Boundary testing checks behavior at minimum, maximum, and edge-case input values.

Planned scenarios:
- Empty input.
- Single pricing record.
- Large input batches.
- Zero values.
- Negative or invalid values, where applicable.
- Maximum supported input size.

### 4.4 Negative Testing

Negative testing verifies that the application handles invalid operations safely.

Planned scenarios:
- Invalid pricing inputs.
- Invalid memory access.
- Access after memory deallocation.
- Repeated cleanup operations.
- Unexpected or unsupported input values.

These scenarios will be tested against the final implementation.

## 5. Performance Testing

Java Microbenchmark Harness (JMH) is used to measure performance.

The initial benchmark setup includes:
- Baseline arithmetic calculation.
- Synthetic batch pricing calculation.
- Different input sizes.
- Average execution time.
- Throughput measurement.

### 5.1 Benchmark Configuration

| Parameter | Value |
|---|---|
| JMH Version | 1.37 |
| Warm-up Iterations | 3 |
| Measurement Iterations | 5 |
| Forks | 2 |
| Warm-up Duration | 1 second |
| Measurement Duration | 1 second |
| Input Sizes | 10, 1,000, 100,000 |
| Benchmark Modes | Average Time and Throughput |

### 5.2 Future Performance Tests

After integration, additional benchmarks will cover:
- Actual pricing engine calculations.
- Off-heap memory allocation and deallocation.
- Off-heap memory read and write operations.
- Heap versus off-heap performance.
- Large-volume pricing workloads.

The initial synthetic benchmark results are documented separately in `BENCHMARK_REPORT.md`.

## 6. Code Coverage

JaCoCo is configured to generate code coverage reports.

Generate the report using:

```powershell
mvn clean test
```

The HTML report is available at:

`target/site/jacoco/index.html`

## 7. Test Execution

Run all automated tests using:

```powershell
mvn clean test
```

## 8. Latest Test Results

Latest verified test execution:

| Metric | Result |
|---|---:|
| Total tests | 10 |
| Passed | 10 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build status | BUILD SUCCESS |

The above results were verified on December 17, 2026, before the documentation update.

## 9. Current Limitations

- The actual off-heap memory allocation manager is not yet available in the inspected implementation.
- Off-heap allocation, read/write, and lifecycle tests are pending.
- Pricing engine integration tests are pending.
- Heap versus off-heap performance comparison is pending.
- Current JMH benchmarks are synthetic baselines and do not represent actual off-heap performance.

## 10. Future Testing Scope

- Add unit tests for the completed pricing engine.
- Add integration tests after module integration.
- Test off-heap allocation and memory lifecycle.
- Benchmark heap versus off-heap operations.
- Extend negative and boundary test coverage.
- Update performance reports with actual integrated benchmark results.

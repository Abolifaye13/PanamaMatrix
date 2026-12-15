# PanamaMatrix – Testing and Performance Plan

## 1. Project Overview

**Project Name:** PanamaMatrix – Off-Heap Quantitative Pricing Engine  
**Technology Stack:** Java 21, Maven, JUnit 5, JMH, JaCoCo  
**Testing Responsibility:** Member 4 – Testing, Performance and Documentation

### Objective

The objective of the testing process is to verify the correctness, reliability, and performance of the quantitative pricing engine and off-heap memory management components.

Testing will be performed at unit, integration, and performance levels as the project modules become available.

## 2. Testing Strategy

### 2.1 Unit Testing

JUnit 5 will be used to validate individual components.

Planned test areas:

- Quantitative pricing calculations.
- Input validation and invalid inputs.
- Boundary and edge cases.
- Exception and error handling.
- Off-heap memory allocation and deallocation.
- Memory access and resource cleanup.

### 2.2 Integration Testing

Integration testing will verify that the pricing engine and off-heap memory components work correctly together.

Planned scenarios:

- Pricing calculations using the integrated application.
- Correct interaction between project modules.
- Handling invalid data across module boundaries.
- Resource cleanup after operations.

**Status:** Pending module integration.

### 2.3 Negative and Boundary Testing

The following scenarios will be considered:

- Null or invalid input values.
- Zero and negative values where applicable.
- Empty input data.
- Large input values.
- Invalid memory access.
- Repeated allocation and release operations.

Expected behavior will be finalized according to the actual module APIs and requirements.

## 3. Performance Testing

JMH (Java Microbenchmark Harness) will be used to measure the execution performance of selected operations.

### Planned Benchmarks

- Pricing calculation execution time.
- Off-heap memory allocation and access.
- Memory cleanup operations.
- Performance comparison across different input sizes.

### Benchmark Methodology

- Use warm-up iterations before measurement.
- Use multiple measurement iterations.
- Use separate benchmark forks where appropriate.
- Record execution time and relevant performance metrics.
- Compare results using consistent test conditions.

**Current Benchmark:** A basic arithmetic baseline benchmark has been implemented and executed successfully.

**Important:** The arithmetic baseline is only a benchmark setup verification. It does not represent actual pricing-engine or off-heap performance.

## 4. Code Coverage

JaCoCo will be used to measure test coverage.

Coverage analysis will help identify:

- Executed and unexecuted instructions.
- Untested code paths.
- Areas requiring additional test cases.

The coverage report will be reviewed after running the unit tests.

**Current Status:** Initial application smoke-test coverage report generated. The initial report showed 70% instruction coverage for the currently tested application code. This is not the overall project coverage.

## 5. Testing Tools

| Tool | Purpose |
|---|---|
| Java 21 | Application development |
| Maven | Build and test execution |
| JUnit 5 | Unit testing |
| JMH | Performance benchmarking |
| JaCoCo | Code coverage |
| Mockito | Mocking dependencies when required |

## 6. Test Execution Commands

Run the following commands from the project root directory.

### Run Unit Tests

```bash
mvn clean test
```

### Generate JaCoCo Coverage Report

```bash
mvn jacoco:report
```

Report location:

`target/site/jacoco/index.html`

### Build the Project and Benchmark JAR

```bash
mvn clean package -DskipTests
```

### Run the Baseline JMH Benchmark

```bash
java -jar target/benchmarks.jar baselineArithmetic -wi 1 -i 1 -w 1s -r 1s -f 1
```

The above command is intended for a quick benchmark smoke test. Longer runs with multiple iterations and forks should be used for meaningful performance analysis.

## 7. Pending Dependencies

The following work depends on the other project modules:

- Quantitative pricing engine implementation.
- Off-heap memory management implementation.
- Final project architecture and module integration.
- Actual pricing and memory performance benchmarks.
- Module-level and integration test cases.

## 8. Current Implementation Status

| Activity | Status |
|---|---|
| Maven project setup | Complete |
| JUnit 5 configuration | Complete |
| Initial application test | Passed |
| JaCoCo configuration | Complete |
| Initial coverage report | Generated |
| JMH configuration | Complete |
| Baseline arithmetic benchmark | Executed |
| Pricing engine unit tests | Pending integration |
| Off-heap memory tests | Pending integration |
| Actual performance comparison | Pending integration |
| Integration testing | Pending integration |

## 9. Conclusion

The initial testing and performance infrastructure for PanamaMatrix has been established using Maven, JUnit 5, JaCoCo, and JMH.

The next phase will focus on writing module-specific test cases, validating integrated functionality, measuring actual pricing and off-heap performance, and improving overall test coverage.


## 10. Initial JMH Benchmark Results

The initial JMH benchmark was executed successfully using Java 21 and JMH 1.37.

### Benchmark Configuration
- Warm-up iterations: 3
- Measurement iterations: 5
- Forks: 2
- Input sizes: 10, 1,000 and 100,000
- Benchmark modes: Average Time and Throughput

### Batch Pricing Baseline Results

| Input Size | Average Time (µs/op) | Throughput (ops/µs) |
|---|---:|---:|
| 10 | 0.005 | 214.700 |
| 1,000 | 0.647 | 1.550 |
| 100,000 | 68.590 | 0.014 |

### Observation
The batch pricing baseline showed an increase in execution time as the input size increased.

These results represent a synthetic arithmetic benchmark and should not be considered actual pricing-engine or off-heap performance results.

Actual module-level benchmarking will be performed after integration.

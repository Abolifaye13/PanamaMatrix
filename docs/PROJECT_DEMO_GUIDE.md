\# PanamaMatrix – Project Demo Guide



\## 1. Project Overview



PanamaMatrix is an Off-Heap Quantitative Pricing Engine developed using Java 21. It demonstrates core pricing calculations and off-heap memory processing using Java's Foreign Memory API.



\## 2. Technology Stack



\- Java 21

\- Maven

\- JUnit 5

\- Java Foreign Memory API

\- JMH (Java Microbenchmark Harness)

\- JaCoCo



\## 3. Core Pricing Engine



The Core Pricing Engine calculates:



\- Gross Amount = Unit Price × Quantity

\- Net Amount = Gross Amount − Discount



All monetary calculations use `BigDecimal` with a scale of 2 and `RoundingMode.HALF\_UP`.



\### Example Input



| Parameter | Value |

|---|---:|

| Unit Price | 500.00 |

| Quantity | 2 |

| Discount | 100.00 |



\### Expected Calculation



\- Gross Amount = 500.00 × 2 = 1000.00

\- Net Amount = 1000.00 − 100.00 = 900.00



\## 4. Off-Heap Pricing Processor



The Off-Heap Pricing Processor demonstrates:



1\. Serialization of pricing data.

2\. Storage in off-heap memory using MemorySegments.

3\. Retrieval and reconstruction of pricing records.

4\. Processing through the Core Pricing Engine.

5\. Memory usage monitoring and lifecycle management.



\## 5. Prerequisites



\- Java 21 installed.

\- Maven 3.x installed.

\- Git installed.



\*\*Important:\*\* The project uses Java 21 preview features. The `--enable-preview` flag is required when running the demo.



\## 6. Build and Test



Run the following command from the project root:



```powershell

mvn clean verify


# Core Pricing Engine

## 1. Overview

The Core Pricing Engine is a Java-based component of the PanamaMatrix project. It calculates pricing amounts using BigDecimal for accurate decimal arithmetic and supports batch processing through off-heap memory.

## 2. Architecture

The implementation consists of four main components:

- **PricingRecord:** Represents pricing input containing unit price, quantity, and discount.
- **PricingResult:** Stores gross amount, discount, and net amount.
- **PricingEngine:** Performs individual and batch pricing calculations.
- **OffHeapPricingProcessor:** Serializes pricing records into native memory, reads them back, and processes the reconstructed records.

## 3. Pricing Calculation

The engine uses the following formulas:

Gross Amount = Unit Price × Quantity

Net Amount = Gross Amount − Discount

All monetary calculations use BigDecimal with a scale of 2 and RoundingMode.HALF_UP.

## 4. Input Validation

PricingRecord validates:

- Unit price must not be negative.
- Quantity must not be negative.
- Discount must not be negative.
- Discount must not exceed the gross amount.
- Required values must not be null.

## 5. Off-Heap Processing

OffHeapPricingProcessor uses the OffHeapSlabAllocator and Java Foreign Memory API.

Processing workflow:

1. Validate the input batch.
2. Convert BigDecimal values into UTF-8 byte arrays.
3. Calculate the required native memory capacity.
4. Reset the allocator for reuse.
5. Allocate a memory segment.
6. Store each value with its length prefix.
7. Read the serialized values from native memory.
8. Reconstruct PricingRecord objects.
9. Calculate the combined batch total.

Unaligned integer layouts are used for length-prefix access because variable-length UTF-8 values do not guarantee four-byte alignment.

## 6. Memory Management

The processor uses the existing OffHeapSlabAllocator for native memory allocation and reuse.

The processor supports:

- Memory reset between batches.
- Memory usage metrics.
- Explicit resource cleanup through AutoCloseable.
- Rejection of processing after the processor is closed.

## 7. Testing

Dedicated OffHeapPricingProcessor tests cover:

- Single-record processing.
- Multiple-record batch processing.
- Decimal precision.
- Empty batches.
- Null batch and null record validation.
- Repeated batch processing.
- Memory metrics.
- Processing after close.

The complete project verification on 26 December 2026 reported:

- Total tests: 46
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: SUCCESS

## 8. Future Improvements

- Coordinate integration with the Black-Scholes pricing module.
- Evaluate performance using JMH benchmarks.
- Extend pricing functionality based on project requirements.
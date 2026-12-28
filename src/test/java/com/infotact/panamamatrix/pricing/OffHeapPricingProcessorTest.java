package com.infotact.panamamatrix.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OffHeapPricingProcessorTest {

    @Test
    void shouldProcessSingleRecordCorrectly() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024)) {

            PricingRecord record = new PricingRecord(
                    new BigDecimal("500.00"),
                    new BigDecimal("2"),
                    new BigDecimal("100.00")
            );

            BigDecimal result = processor.processBatch(List.of(record));

            assertEquals(new BigDecimal("900.00"), result);
        }
    }

    @Test
    void shouldProcessMultipleRecordsCorrectly() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(4096)) {

            List<PricingRecord> records = List.of(
                    new PricingRecord(
                            new BigDecimal("500.00"),
                            new BigDecimal("2"),
                            new BigDecimal("100.00")
                    ),
                    new PricingRecord(
                            new BigDecimal("200.00"),
                            new BigDecimal("3"),
                            new BigDecimal("50.00")
                    )
            );

            BigDecimal result = processor.processBatch(records);

            assertEquals(new BigDecimal("1450.00"), result);
        }
    }

    @Test
    void shouldPreserveDecimalPrecision() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024)) {

            PricingRecord record = new PricingRecord(
                    new BigDecimal("10.555"),
                    BigDecimal.ONE,
                    BigDecimal.ZERO
            );

            BigDecimal result = processor.processBatch(List.of(record));

            assertEquals(new BigDecimal("10.56"), result);
        }
    }

    @Test
    void shouldReturnZeroForEmptyBatch() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024)) {

            BigDecimal result = processor.processBatch(List.of());

            assertEquals(new BigDecimal("0.00"), result);
        }
    }

    @Test
    void shouldRejectNullBatch() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024)) {

            assertThrows(
                    NullPointerException.class,
                    () -> processor.processBatch(null)
            );
        }
    }

    @Test
    void shouldRejectNullRecordInsideBatch() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024)) {

            assertThrows(
                    NullPointerException.class,
                    () -> processor.processBatch(
                            java.util.Arrays.asList(
                                    (PricingRecord) null
                            )
                    )
            );
        }
    }

    @Test
    void shouldResetMemoryBetweenBatches() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024)) {

            PricingRecord record = new PricingRecord(
                    new BigDecimal("100.00"),
                    BigDecimal.ONE,
                    BigDecimal.ZERO
            );

            BigDecimal first = processor.processBatch(List.of(record));
            BigDecimal second = processor.processBatch(List.of(record));

            assertEquals(new BigDecimal("100.00"), first);
            assertEquals(new BigDecimal("100.00"), second);
        }
    }

    @Test
    void shouldExposeMemoryMetrics() {
        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024)) {

            processor.processBatch(List.of(
                    new PricingRecord(
                            new BigDecimal("100.00"),
                            BigDecimal.ONE,
                            BigDecimal.ZERO
                    )
            ));

            var metrics = processor.getMemoryMetrics();

            assertNotNull(metrics);
            assertTrue(metrics.usedBytes() > 0);
        }
    }

    @Test
    void shouldRejectProcessingAfterClose() {
        OffHeapPricingProcessor processor =
                new OffHeapPricingProcessor(1024);

        processor.close();

        assertThrows(
                IllegalStateException.class,
                () -> processor.processBatch(List.of(
                        new PricingRecord(
                                new BigDecimal("100.00"),
                                BigDecimal.ONE,
                                BigDecimal.ZERO
                        )
                ))
        );
    }
}
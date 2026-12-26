
package com.infotact.panamamatrix.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingEngineTest {

    private final PricingEngine engine = new PricingEngine();

    @Test
    void shouldCalculateNetAmountCorrectly() {
        PricingRecord record = new PricingRecord(
                new BigDecimal("500.00"),
                new BigDecimal("2"),
                new BigDecimal("100.00")
        );

        PricingResult result = engine.calculate(record);

        assertEquals(new BigDecimal("1000.00"), result.grossAmount());
        assertEquals(new BigDecimal("100.00"), result.discount());
        assertEquals(new BigDecimal("900.00"), result.netAmount());
    }

    @Test
    void shouldRoundGrossAmountUsingHalfUp() {
        PricingRecord record = new PricingRecord(
                new BigDecimal("10.555"),
                new BigDecimal("1"),
                BigDecimal.ZERO
        );

        PricingResult result = engine.calculate(record);

        assertEquals(new BigDecimal("10.56"), result.grossAmount());
        assertEquals(new BigDecimal("10.56"), result.netAmount());
    }

    @Test
    void shouldHandleZeroDiscount() {
        PricingRecord record = new PricingRecord(
                new BigDecimal("200.00"),
                new BigDecimal("3"),
                BigDecimal.ZERO
        );

        PricingResult result = engine.calculate(record);

        assertEquals(new BigDecimal("600.00"), result.netAmount());
    }

    @Test
    void shouldHandleFullDiscount() {
        PricingRecord record = new PricingRecord(
                new BigDecimal("100.00"),
                new BigDecimal("2"),
                new BigDecimal("200.00")
        );

        PricingResult result = engine.calculate(record);

        assertEquals(new BigDecimal("0.00"), result.netAmount());
    }

    @Test
    void shouldRejectNullPricingRecord() {
        assertThrows(
                NullPointerException.class,
                () -> engine.calculate(null)
        );
    }

    @Test
    void shouldCalculateBatchTotal() {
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

        BigDecimal total = engine.calculateBatch(records);

        assertEquals(new BigDecimal("1450.00"), total);
    }

    @Test
    void shouldReturnZeroForEmptyBatch() {
        BigDecimal total = engine.calculateBatch(List.of());

        assertEquals(new BigDecimal("0.00"), total);
    }

    @Test
    void shouldRejectNullBatch() {
        assertThrows(
                NullPointerException.class,
                () -> engine.calculateBatch(null)
        );
    }

    @Test
    void shouldRejectNegativeUnitPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PricingRecord(
                        new BigDecimal("-10.00"),
                        BigDecimal.ONE,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectNegativeQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PricingRecord(
                        new BigDecimal("10.00"),
                        new BigDecimal("-1"),
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectNegativeDiscount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PricingRecord(
                        new BigDecimal("100.00"),
                        BigDecimal.ONE,
                        new BigDecimal("-10.00")
                )
        );
    }

    @Test
    void shouldRejectDiscountGreaterThanGrossAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PricingRecord(
                        new BigDecimal("100.00"),
                        BigDecimal.ONE,
                        new BigDecimal("150.00")
                )
        );
    }
}

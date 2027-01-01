package com.infotact.panamamatrix.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PricingResultTest {

    @Test
    void shouldCreateValidPricingResult() {
        PricingResult result = new PricingResult(
                new BigDecimal("100.00"),
                new BigDecimal("20.00"),
                new BigDecimal("80.00")
        );

        assertEquals(new BigDecimal("100.00"), result.grossAmount());
        assertEquals(new BigDecimal("20.00"), result.discount());
        assertEquals(new BigDecimal("80.00"), result.netAmount());
    }

    @Test
    void shouldAcceptZeroValues() {
        PricingResult result = new PricingResult(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );

        assertEquals(0, result.netAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    void shouldRejectNullGrossAmount() {
        assertThrows(NullPointerException.class, () ->
                new PricingResult(
                        null,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectNullDiscount() {
        assertThrows(NullPointerException.class, () ->
                new PricingResult(
                        BigDecimal.TEN,
                        null,
                        BigDecimal.TEN
                )
        );
    }

    @Test
    void shouldRejectNullNetAmount() {
        assertThrows(NullPointerException.class, () ->
                new PricingResult(
                        BigDecimal.TEN,
                        BigDecimal.ZERO,
                        null
                )
        );
    }

    @Test
    void shouldRejectNegativeGrossAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingResult(
                        new BigDecimal("-10"),
                        BigDecimal.ZERO,
                        new BigDecimal("-10")
                )
        );
    }

    @Test
    void shouldRejectNegativeDiscount() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingResult(
                        BigDecimal.TEN,
                        BigDecimal.ONE.negate(),
                        new BigDecimal("11")
                )
        );
    }

    @Test
    void shouldRejectNegativeNetAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingResult(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ONE.negate()
                )
        );
    }

    @Test
    void shouldRejectIncorrectNetAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingResult(
                        new BigDecimal("100"),
                        new BigDecimal("20"),
                        new BigDecimal("90")
                )
        );
    }
}
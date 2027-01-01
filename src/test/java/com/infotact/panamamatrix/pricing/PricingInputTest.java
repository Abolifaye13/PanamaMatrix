package com.infotact.panamamatrix.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PricingInputTest {

    @Test
    void shouldRejectZeroStrikePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, 0.0, 1.0, 0.05, 0.20)
        );
    }

    @Test
    void shouldRejectNegativeStrikePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, -100.0, 1.0, 0.05, 0.20)
        );
    }

    @Test
    void shouldRejectZeroTimeToMaturity() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, 100.0, 0.0, 0.05, 0.20)
        );
    }

    @Test
    void shouldRejectNegativeTimeToMaturity() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, 100.0, -1.0, 0.05, 0.20)
        );
    }

    @Test
    void shouldRejectNonFiniteSpotPrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(Double.NaN, 100.0, 1.0, 0.05, 0.20)
        );
    }

    @Test
    void shouldRejectInfiniteStrikePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, Double.POSITIVE_INFINITY, 1.0, 0.05, 0.20)
        );
    }

    @Test
    void shouldRejectInfiniteTimeToMaturity() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, 100.0, Double.POSITIVE_INFINITY, 0.05, 0.20)
        );
    }

    @Test
    void shouldRejectNaNVolatility() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, 100.0, 1.0, 0.05, Double.NaN)
        );
    }

    @Test
    void shouldRejectNonFiniteRiskFreeRate() {
        assertThrows(IllegalArgumentException.class, () ->
                new PricingInput(100.0, 100.0, 1.0, Double.NaN, 0.20)
        );
    }

    @Test
    void shouldAcceptNegativeFiniteRiskFreeRate() {
        PricingInput input = new PricingInput(
                100.0, 100.0, 1.0, -0.01, 0.20
        );

        assertEquals(-0.01, input.riskFreeRate());
    }
}
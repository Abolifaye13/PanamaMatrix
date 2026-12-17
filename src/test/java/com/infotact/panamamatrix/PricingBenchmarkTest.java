package com.infotact.panamamatrix;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PricingBenchmarkTest {

    @Test
    void baselineArithmeticShouldReturnExpectedValue() {
        PricingBenchmark benchmark = new PricingBenchmark();

        assertEquals(490.0, benchmark.baselineArithmetic());
    }

    @Test
    void setupShouldInitializeArraysForInputSizeTen() {
        PricingBenchmark benchmark = new PricingBenchmark();
        benchmark.inputSize = 10;

        benchmark.setup();

        assertEquals(5225.0, benchmark.batchPricingBaseline());
    }

    @Test
    void batchPricingShouldReturnCorrectTotalForInputSizeOneThousand() {
        PricingBenchmark benchmark = new PricingBenchmark();
        benchmark.inputSize = 1000;

        benchmark.setup();

        assertEquals(2997500.0, benchmark.batchPricingBaseline());
    }

    @Test
    void batchPricingShouldReturnZeroForEmptyInput() {
        PricingBenchmark benchmark = new PricingBenchmark();
        benchmark.inputSize = 0;

        benchmark.setup();

        assertEquals(0.0, benchmark.batchPricingBaseline());
    }
}

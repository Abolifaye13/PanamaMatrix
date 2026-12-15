
package com.infotact.panamamatrix;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode({Mode.AverageTime, Mode.Throughput})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class PricingBenchmark {

    @Param({"10", "1000", "100000"})
    public int inputSize;

    private double[] prices;
    private double[] quantities;

    @Setup(Level.Trial)
    public void setup() {
        prices = new double[inputSize];
        quantities = new double[inputSize];

        for (int i = 0; i < inputSize; i++) {
            prices[i] = 100.0 + i;
            quantities[i] = 5.0;
        }
    }

    @Benchmark
    public double baselineArithmetic() {
        double price = 100.0;
        double quantity = 5.0;
        double discount = 10.0;

        return (price * quantity) - discount;
    }

    @Benchmark
    public double batchPricingBaseline() {
        double total = 0.0;

        for (int i = 0; i < inputSize; i++) {
            total += prices[i] * quantities[i];
        }

        return total;
    }
}

package com.infotact.panamamatrix.ingestion;

import java.util.Arrays;
import java.util.Objects;
import java.util.SplittableRandom;

/**
 * Deterministic synthetic market tick generator backed by a per-symbol random walk.
 *
 * <p>Intended for single-producer use with {@link MarketTickRingBuffer}.</p>
 */
public final class MockMarketDataGenerator {

    private static final long DEFAULT_SEED = 42L;
    private static final int DEFAULT_SYMBOL_COUNT = 8;
    private static final double DEFAULT_INITIAL_PRICE = 100.0;

    private static final double MAX_STEP_FRACTION = 0.005;              // +/- 0.5% per tick
    private static final double MIN_HALF_SPREAD_FRACTION = 0.0001;      // 1 bp half-spread
    private static final double HALF_SPREAD_RANGE_FRACTION = 0.0009;    // up to 10 bps half-spread (20 bps total)
    private static final double MIN_PRICE_FACTOR = 0.01;
    private static final int MAX_VOLUME = 1000;

    private final SplittableRandom random;
    private final double[] prices;
    private final double initialPrice;
    private final double minPrice;

    public MockMarketDataGenerator() {
        this(DEFAULT_SEED, DEFAULT_SYMBOL_COUNT, DEFAULT_INITIAL_PRICE);
    }

    public MockMarketDataGenerator(long seed, int symbolCount, double initialPrice) {
        if (symbolCount <= 0) {
            throw new IllegalArgumentException(
                    "Symbol count must be positive, got: " + symbolCount
            );
        }
        if (!Double.isFinite(initialPrice) || initialPrice <= 0.0) {
            throw new IllegalArgumentException(
                    "Initial price must be a positive finite number, got: " + initialPrice
            );
        }

        this.random = new SplittableRandom(seed);
        this.prices = new double[symbolCount];
        Arrays.fill(this.prices, initialPrice);
        this.initialPrice = initialPrice;
        this.minPrice = Math.max(Double.MIN_NORMAL, initialPrice * MIN_PRICE_FACTOR);
    }

    /**
     * Generates one synthetic tick and attempts to publish it into the ring buffer.
     *
     * @return {@code true} if published, {@code false} if the buffer is full
     */
    public boolean publishNext(MarketTickRingBuffer ringBuffer) {
        Objects.requireNonNull(ringBuffer, "Ring buffer cannot be null");

        int symbolId = random.nextInt(prices.length);
        double currentPrice = prices[symbolId];

        double deltaFraction = (random.nextDouble() - 0.5) * 2.0 * MAX_STEP_FRACTION;
        double nextPrice = currentPrice * (1.0 + deltaFraction);
        if (!Double.isFinite(nextPrice) || nextPrice < minPrice) {
            nextPrice = Math.max(initialPrice, minPrice);
        }

        double halfSpread = nextPrice
                * (MIN_HALF_SPREAD_FRACTION + random.nextDouble() * HALF_SPREAD_RANGE_FRACTION);
        double bid = Math.max(Double.MIN_NORMAL, nextPrice - halfSpread);
        double ask = nextPrice + halfSpread;
        if (!Double.isFinite(ask) || ask < bid) {
            ask = Math.max(bid, nextPrice);
        }

        long volume = 1L + random.nextInt(MAX_VOLUME);
        long timestampNanos = System.nanoTime();

        boolean published = ringBuffer.tryPublish(
                timestampNanos,
                volume,
                nextPrice,
                bid,
                ask,
                symbolId
        );

        if (published) {
            prices[symbolId] = nextPrice;
        }
        return published;
    }

    /**
     * Publishes up to {@code count} ticks, stopping early if the buffer fills up.
     *
     * @return number of ticks actually published
     */
    public int publishBatch(MarketTickRingBuffer ringBuffer, int count) {
        Objects.requireNonNull(ringBuffer, "Ring buffer cannot be null");
        if (count < 0) {
            throw new IllegalArgumentException(
                    "Count must be non-negative, got: " + count
            );
        }

        int published = 0;
        while (published < count && publishNext(ringBuffer)) {
            published++;
        }
        return published;
    }

    public int symbolCount() {
        return prices.length;
    }
}
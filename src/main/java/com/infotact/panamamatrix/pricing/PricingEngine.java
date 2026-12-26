package com.infotact.panamamatrix.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * Core pricing calculation engine.
 */
public final class PricingEngine {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * Calculates the price for a single record.
     */
    public PricingResult calculate(PricingRecord record) {
        Objects.requireNonNull(record, "Pricing record cannot be null");

        BigDecimal grossAmount = record.unitPrice()
                .multiply(record.quantity())
                .setScale(SCALE, ROUNDING_MODE);

        BigDecimal discount = record.discount()
                .setScale(SCALE, ROUNDING_MODE);

        BigDecimal netAmount = grossAmount
                .subtract(discount)
                .setScale(SCALE, ROUNDING_MODE);

        return new PricingResult(grossAmount, discount, netAmount);
    }

    /**
     * Calculates the combined net amount for multiple records.
     */
    public BigDecimal calculateBatch(List<PricingRecord> records) {
        Objects.requireNonNull(records, "Pricing records cannot be null");

        BigDecimal total = BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE);

        for (PricingRecord record : records) {
            total = total.add(calculate(record).netAmount());
        }

        return total.setScale(SCALE, ROUNDING_MODE);
    }
}

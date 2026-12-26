package com.infotact.panamamatrix.pricing;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents the result of a pricing calculation.
 */
public record PricingResult(
        BigDecimal grossAmount,
        BigDecimal discount,
        BigDecimal netAmount
) {

    public PricingResult {
        Objects.requireNonNull(grossAmount, "Gross amount cannot be null");
        Objects.requireNonNull(discount, "Discount cannot be null");
        Objects.requireNonNull(netAmount, "Net amount cannot be null");

        if (grossAmount.signum() < 0
                || discount.signum() < 0
                || netAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Pricing result values cannot be negative"
            );
        }

        if (grossAmount.subtract(discount).compareTo(netAmount) != 0) {
            throw new IllegalArgumentException(
                    "Net amount must equal gross amount minus discount"
            );
        }
    }
}

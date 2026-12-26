package com.infotact.panamamatrix.pricing;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a single pricing input record.
 */
public record PricingRecord(
        BigDecimal unitPrice,
        BigDecimal quantity,
        BigDecimal discount
) {

    public PricingRecord {
        Objects.requireNonNull(unitPrice, "Unit price cannot be null");
        Objects.requireNonNull(quantity, "Quantity cannot be null");
        Objects.requireNonNull(discount, "Discount cannot be null");

        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative"
            );
        }

        if (quantity.signum() < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative"
            );
        }

        if (discount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Discount cannot be negative"
            );
        }

        if (discount.compareTo(unitPrice.multiply(quantity)) > 0) {
            throw new IllegalArgumentException(
                    "Discount cannot exceed gross amount"
            );
        }
    }
}

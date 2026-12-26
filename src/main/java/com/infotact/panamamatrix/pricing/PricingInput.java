package com.infotact.panamamatrix.pricing;

public record PricingInput(
        double spotPrice,
        double strikePrice,
        double timeToMaturity,
        double riskFreeRate,
        double volatility
) {

    public PricingInput {
        validatePositive(spotPrice, "Spot price");
        validatePositive(strikePrice, "Strike price");
        validatePositive(timeToMaturity, "Time to maturity");
        validatePositive(volatility, "Volatility");

        if (!Double.isFinite(riskFreeRate)) {
            throw new IllegalArgumentException(
                    "Risk-free rate must be finite"
            );
        }
    }

    private static void validatePositive(
            double value,
            String fieldName
    ) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(
                    fieldName + " must be a positive finite number"
            );
        }
    }
}

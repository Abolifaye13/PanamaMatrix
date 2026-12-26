package com.infotact.panamamatrix.pricing;

public record OptionPricingResult(
        double callPrice,
        double putPrice,
        double d1,
        double d2
) {
}
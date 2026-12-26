package com.infotact.panamamatrix.blackscholes;

public record OptionPricingResult(
        double callPrice,
        double putPrice,
        double d1,
        double d2
) {
}
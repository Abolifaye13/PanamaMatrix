package com.infotact.panamamatrix.blackscholes;


import com.infotact.panamamatrix.pricing.PricingInput;

public class BlackScholesModel {

    public OptionPricingResult calculate(PricingInput input) {

        double S = input.spotPrice();
        double K = input.strikePrice();
        double T = input.timeToMaturity();
        double r = input.riskFreeRate();
        double sigma = input.volatility();

        double sqrtT = Math.sqrt(T);

        double d1 = (
                Math.log(S / K)
                        + (r + 0.5 * sigma * sigma) * T
        ) / (sigma * sqrtT);

        double d2 = d1 - sigma * sqrtT;

        double callPrice =
                S * normalCDF(d1)
                        - K * Math.exp(-r * T) * normalCDF(d2);

        double putPrice =
                K * Math.exp(-r * T) * normalCDF(-d2)
                        - S * normalCDF(-d1);

        return new OptionPricingResult(
                callPrice,
                putPrice,
                d1,
                d2
        );
    }

    private double normalCDF(double x) {

        double t = 1.0 / (1.0 + 0.2316419 * Math.abs(x));

        double d = 0.3989423
                * Math.exp(-x * x / 2.0);

        double probability = d * t * (
                0.3193815
                        + t * (-0.3565638
                        + t * (1.7814779
                        + t * (-1.8212560
                        + t * 1.3302744)))
        );

        if (x >= 0) {
            return 1.0 - probability;
        }

        return probability;
    }
}
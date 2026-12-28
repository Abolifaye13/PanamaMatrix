package com.infotact.panamamatrix;

import com.infotact.panamamatrix.blackscholes.BlackScholesModel;
import com.infotact.panamamatrix.blackscholes.OptionPricingResult;
import com.infotact.panamamatrix.pricing.PricingInput;

public class BlackScholesDemo {

    public static void main(String[] args) {

        PricingInput input = new PricingInput(
                100.0,
                100.0,
                1.0,
                0.05,
                0.20
        );

        BlackScholesModel model = new BlackScholesModel();
        OptionPricingResult result = model.calculate(input);

        System.out.println("=== Black-Scholes Pricing Demo ===");
        System.out.println("Spot Price: " + input.spotPrice());
        System.out.println("Strike Price: " + input.strikePrice());
        System.out.println("Time to Maturity: " + input.timeToMaturity());
        System.out.println("Risk-Free Rate: " + input.riskFreeRate());
        System.out.println("Volatility: " + input.volatility());
        System.out.println("Call Price: " + result.callPrice());
        System.out.println("Put Price: " + result.putPrice());
        System.out.println("d1: " + result.d1());
        System.out.println("d2: " + result.d2());
    }
}
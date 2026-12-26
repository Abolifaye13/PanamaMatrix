package com.infotact.panamamatrix;


import com.infotact.panamamatrix.blackscholes.BlackScholesModel;
import com.infotact.panamamatrix.pricing.PricingInput;
import com.infotact.panamamatrix.blackscholes.OptionPricingResult;

public class Main {

    public static void main(String[] args) {

        PricingInput input = new PricingInput(
                100.0,  // Spot price
                100.0,  // Strike price
                1.0,    // Time to maturity
                0.05,   // Risk-free rate
                0.20    // Volatility
        );

        BlackScholesModel model = new BlackScholesModel();

        OptionPricingResult result = model.calculate(input);

        System.out.println("PanamaMatrix Pricing Engine");
        System.out.println("---------------------------");
        System.out.printf("Call Price: %.4f%n", result.callPrice());
        System.out.printf("Put Price: %.4f%n", result.putPrice());
        System.out.printf("d1: %.4f%n", result.d1());
        System.out.printf("d2: %.4f%n", result.d2());
    }
}
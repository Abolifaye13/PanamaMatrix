package pricing;

public record PricingResult(
        double callPrice,
        double putPrice,
        double d1,
        double d2
) {
}
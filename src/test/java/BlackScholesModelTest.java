import com.infotact.panamamatrix.blackscholes.BlackScholesModel;
import com.infotact.panamamatrix.pricing.PricingInput;
import com.infotact.panamamatrix.blackscholes.OptionPricingResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlackScholesModelTest {

    private final BlackScholesModel model = new BlackScholesModel();

    @Test
    void shouldCalculateCallAndPutPrices() {

        PricingInput input = new PricingInput(
                100.0,
                100.0,
                1.0,
                0.05,
                0.20
        );

        OptionPricingResult result = model.calculate(input);

        assertEquals(10.4506, result.callPrice(), 0.01);
        assertEquals(5.5735, result.putPrice(), 0.01);
    }

    @Test
    void shouldCalculateD1AndD2() {

        PricingInput input = new PricingInput(
                100.0,
                100.0,
                1.0,
                0.05,
                0.20
        );

        OptionPricingResult result = model.calculate(input);

        assertEquals(0.35, result.d1(), 0.001);
        assertEquals(0.15, result.d2(), 0.001);
    }

    @Test
    void shouldRejectInvalidSpotPrice() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PricingInput(
                        -100.0,
                        100.0,
                        1.0,
                        0.05,
                        0.20
                )
        );
    }

    @Test
    void shouldRejectInvalidVolatility() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PricingInput(
                        100.0,
                        100.0,
                        1.0,
                        0.05,
                        0.0
                )
        );
    }
}
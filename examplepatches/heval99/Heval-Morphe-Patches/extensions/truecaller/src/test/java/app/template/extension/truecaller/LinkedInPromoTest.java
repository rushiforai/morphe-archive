package app.template.extension.truecaller;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LinkedInPromoTest {
    @Test
    public void featureOnAlwaysHidesThePromo() {
        assertFalse(LinkedInPromo.decide(true, true));
        assertFalse(LinkedInPromo.decide(true, false));
    }

    @Test
    public void featureOffKeepsTheStockAnswer() {
        assertTrue(LinkedInPromo.decide(false, true));
        assertFalse(LinkedInPromo.decide(false, false));
    }
}

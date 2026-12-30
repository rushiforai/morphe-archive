package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BarMarginTest {
    @Test
    public void pageContainersGiveUpAnyBarMargin() {
        assertTrue(LiquidGlassController.isBarMargin(147, 168, true));
        assertTrue(LiquidGlassController.isBarMargin(168, 168, true));
        assertFalse(LiquidGlassController.isBarMargin(0, 168, true));
        assertFalse(LiquidGlassController.isBarMargin(-65, 168, true));
    }

    @Test
    public void otherViewsOnlyGiveUpTheBarsExactHeight() {
        assertTrue(LiquidGlassController.isBarMargin(168, 168, false));
        assertFalse(LiquidGlassController.isBarMargin(147, 168, false));
        assertFalse(LiquidGlassController.isBarMargin(0, 168, false));
    }
}

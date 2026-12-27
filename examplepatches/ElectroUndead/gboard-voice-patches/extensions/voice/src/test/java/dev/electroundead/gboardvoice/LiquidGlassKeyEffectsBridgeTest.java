package dev.electroundead.gboardvoice;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public final class LiquidGlassKeyEffectsBridgeTest {
    @After
    public void tearDown() {
        LiquidGlassKeyEffectsBridge.clearAllForTest();
    }

    @Test
    public void captureReturnsFalseForNullTarget() {
        assertFalse(LiquidGlassKeyEffectsBridge.captureIfLiquidGlass(null));
    }

    @Test
    public void computeProgressClampsNegativeAndReachesOneAtDuration() {
        assertEquals(0f, LiquidGlassKeyEffectsBridge.computeProgress(100L, 200L), 0.0001f);
        assertEquals(0.5f, LiquidGlassKeyEffectsBridge.computeProgress(330L, 100L), 0.0001f);
        assertEquals(1.0f, LiquidGlassKeyEffectsBridge.computeProgress(560L, 100L), 0.0001f);
    }

    @Test
    public void drawOverlayNoOpsSafelyOnNullArgs() {
        LiquidGlassKeyEffectsBridge.drawOverlay(null, null);
    }
}
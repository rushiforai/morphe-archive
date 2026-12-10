package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OledNightDimmerTest {

    @Test
    public void clampsDimIntensityAndWarmthWithinSafeLimits() {
        assertEquals(0, OledNightDimmer.clampIntensity(-10));
        assertEquals(35, OledNightDimmer.clampIntensity(35));
        assertEquals(75, OledNightDimmer.clampIntensity(100));

        assertEquals(0, OledNightDimmer.clampWarmth(-5));
        assertEquals(20, OledNightDimmer.clampWarmth(20));
        assertEquals(60, OledNightDimmer.clampWarmth(99));
    }

    @Test
    public void evaluatesNightScheduleHoursAccurately() {
        assertTrue(OledNightDimmer.isNightHour(22));
        assertTrue(OledNightDimmer.isNightHour(23));
        assertTrue(OledNightDimmer.isNightHour(0));
        assertTrue(OledNightDimmer.isNightHour(5));
        assertFalse(OledNightDimmer.isNightHour(6));
        assertFalse(OledNightDimmer.isNightHour(12));
        assertFalse(OledNightDimmer.isNightHour(21));
    }

    @Test
    public void computesSafeCompositeScrimColor() {
        // Disabled -> transparent
        assertEquals(0, OledNightDimmer.computeOverlayColor(false, 50, 30, false, 23));
        // Auto-night outside 22:00-06:00 -> transparent
        assertEquals(0, OledNightDimmer.computeOverlayColor(true, 50, 30, true, 14));
        // Both zero -> transparent
        assertEquals(0, OledNightDimmer.computeOverlayColor(true, 0, 0, false, 23));

        // Pure neutral dim (50%, 0% warmth) -> pure black RGB with ~50% alpha
        int neutral = OledNightDimmer.computeOverlayColor(true, 50, 0, false, 23);
        int aNeutral = (neutral >>> 24) & 0xFF;
        int rNeutral = (neutral >>> 16) & 0xFF;
        int gNeutral = (neutral >>> 8) & 0xFF;
        int bNeutral = neutral & 0xFF;
        assertTrue("Expected ~128 alpha, got " + aNeutral, aNeutral >= 126 && aNeutral <= 129);
        assertEquals(0, rNeutral);
        assertEquals(0, gNeutral);
        assertEquals(0, bNeutral);

        // Warm amber filter active at night -> red > green > blue and alpha safely capped <= 215
        int warm = OledNightDimmer.computeOverlayColor(true, 75, 60, true, 23);
        int aWarm = (warm >>> 24) & 0xFF;
        int rWarm = (warm >>> 16) & 0xFF;
        int gWarm = (warm >>> 8) & 0xFF;
        int bWarm = warm & 0xFF;
        assertTrue("Alpha must never lock out screen (<= 215), got " + aWarm, aWarm > 150 && aWarm <= 215);
        assertTrue("Amber tint must have R > G > B", rWarm > gWarm && gWarm > bWarm);
    }
}

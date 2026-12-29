package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GlassNavigationBarTest {
    @Test
    public void centersTheBarOnTheScreen() {
        // On a 360dp wide screen the bar is 306dp wide before and 260.1dp after scaling, starting at 20dp.
        float left = 20 + GlassNavigationBar.centerPivot(360) * 306 * 0.15f;
        assertEquals(360 - 260.1f - left, left, 0.05f);
    }
}

package app.southstar21.extension.instagram.look;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ToneMathTest {
    @Test
    public void nudgeKeepsAColorThatAlreadyPasses() {
        assertEquals(0xFF000000, ToneMath.nudge(0xFF000000, 0xFFFFFFFF, 4.5));
    }

    @Test
    public void nudgeDarkensOnALightBackground() {
        int out = ToneMath.nudge(0xFF8899AA, 0xFFFFFFFF, 4.5);
        assertTrue(ToneMath.contrast(out, 0xFFFFFFFF) >= 4.5);
        assertTrue(ToneMath.luminance(out) < ToneMath.luminance(0xFF8899AA));
    }

    @Test
    public void nudgeLightensOnADarkBackground() {
        int out = ToneMath.nudge(0xFF445566, 0xFF000000, 4.5);
        assertTrue(ToneMath.contrast(out, 0xFF000000) >= 4.5);
        assertTrue(ToneMath.luminance(out) > ToneMath.luminance(0xFF445566));
    }

    @Test
    public void nudgeDarkensOnAMidBackgroundWhereLighterCannotReach() {
        // Luminance about 0.3: white reaches only 3:1 here, black about 7:1.
        int bg = 0xFF969696;
        int out = ToneMath.nudge(0xFF8A8A8A, bg, 4.5);
        assertTrue(ToneMath.contrast(out, bg) >= 4.5);
        assertTrue(ToneMath.luminance(out) < ToneMath.luminance(bg));
    }
}

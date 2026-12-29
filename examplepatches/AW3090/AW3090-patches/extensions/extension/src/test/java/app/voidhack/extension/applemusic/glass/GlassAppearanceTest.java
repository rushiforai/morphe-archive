package app.voidhack.extension.applemusic.glass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GlassAppearanceTest {
    @Test public void defaultsPreserveExistingBarAndSidebarOptics() {
        GlassAppearance original = new GlassAppearance(GlassAppearance.DEFAULT, GlassAppearance.DEFAULT);
        assertEquals(1f, original.blurScale, 0f);
        assertEquals(0f, original.tint, 0f);
        assertEquals(27f, original.maxRadius(60f, 1f), 0.001f);
        assertEquals(60f, original.maxRadius(320f, 1.5f), 0.001f);
    }

    @Test public void eachSliderChangesOnlyItsOwnEffectAcrossTheWholeRange() {
        GlassAppearance previous = new GlassAppearance(0, 0);
        for (int step = 1; step <= 100; step++) {
            GlassAppearance moreBlur = new GlassAppearance(step, step - 1);
            GlassAppearance moreTint = new GlassAppearance(step, step);
            assertTrue(moreBlur.blurScale > previous.blurScale);
            assertEquals(previous.tint, moreBlur.tint, 0f);
            assertTrue(moreTint.tint > moreBlur.tint);
            assertEquals(moreBlur.maxRadius(56f, 1f), moreTint.maxRadius(56f, 1f), 0f);
            previous = moreTint;
        }
    }

    @Test public void minimumBlurKeepsOnlyTheIndependentDropShadow() {
        GlassAppearance clear = new GlassAppearance(-1, 101);
        assertEquals(0f, clear.blurScale, 0f);
        assertEquals(1f, clear.tint, 0f);
        assertEquals(0f, clear.maxRadius(44f, 1f), 0f);
        assertEquals(8f, clear.maxRadius(56f, 1f), 0f);
    }
}

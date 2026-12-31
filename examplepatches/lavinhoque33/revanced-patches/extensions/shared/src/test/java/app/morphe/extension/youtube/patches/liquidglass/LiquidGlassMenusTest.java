/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassMenus.Frames;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassMenus.Frames.Action;

public class LiquidGlassMenusTest {
    @Test
    public void shortsFadeReusesBothFinishedLensesUntilTheLastFrame() {
        Frames frames = new Frames();
        Object first = new Object();
        Object second = new Object();

        assertEquals(Action.RENDER, frames.advance(first, null, 0, -840, 0x112233, 0.3f));
        assertEquals(Action.ROTATE, frames.advance(second, first, 0, -840, 0x332211, 0.6f));
        for (int frame = 1; frame < 24; frame++) {
            assertEquals(Action.REPLAY, frames.advance(second, first, 0, -840, 0x332211, 0.6f));
            assertTrue(frames.blending);
        }
        assertEquals(Action.REPLAY, frames.advance(second, null, 0, -840, 0x332211, 0.6f));
        assertFalse(frames.blending);
    }

    @Test
    public void translatedSheetsAndSkippedPicturesNeverBlendAnUnrelatedLens() {
        Frames frames = new Frames();
        Object first = new Object();
        Object second = new Object();

        frames.advance(first, null, 0, -600, 0, 0.3f);
        assertEquals(Action.RENDER, frames.advance(second, first, 0, -650, 0, 0.3f));
        assertFalse(frames.blending);
        assertEquals(Action.RENDER, frames.advance(second, first, 0, -700, 0, 0.3f));
        assertEquals(Action.RENDER, frames.advance(new Object(), first, 0, -700, 0, 0.3f));
        assertFalse(frames.blending);
    }

    @Test
    public void realTimeReplacesPicturesEvenWithIdenticalTintAndFinishesTheTintWhenPaused() {
        Frames frames = new Frames();
        Object paused = new Object();

        frames.advance(new Object(), null, 0, 0, 0, 0.3f);
        assertEquals(Action.RENDER, frames.advance(paused, null, 0, 0, 0, 0.3f));
        assertFalse(frames.blending);
        assertEquals(Action.RENDER, frames.advance(paused, null, 0, 0, 0x223344, 0.3f));
        assertEquals(Action.RENDER, frames.advance(paused, null, 0, 0, 0x223344, 0.6f));
        assertEquals(Action.REPLAY, frames.advance(paused, null, 0, 0, 0x223344, 0.6f));

        frames.clear();
        assertEquals(Action.RENDER, frames.advance(paused, null, 0, 0, 0x223344, 0.6f));
    }

    @Test
    public void videoLensBoundsItsPixelCostButRetainsTheRimOnLowDensityScreens() {
        assertEquals(768f, 1440 * LiquidGlassMenus.lensScale(true, 3f, 1440), 0.001f);
        assertEquals(1f, 2 * LiquidGlassMenus.lensScale(true, 2f, 2400), 0);
        assertEquals(1f, LiquidGlassMenus.lensScale(true, 0.75f, 1080), 0);
        assertEquals(1f, LiquidGlassMenus.lensScale(true, 3f, 640), 0);
        assertEquals(1f, LiquidGlassMenus.lensScale(false, 3f, 2400), 0);
    }

    @Test
    public void independentMenuOpacityCanClearOrStrengthenTheLiquidTint() {
        float regular = LiquidGlassMenus.tintAlpha(0.22f, 1, 0.3f, 0.3f, true, false);
        float overBrightVideo = LiquidGlassMenus.tintAlpha(0.22f, 1, 0.7f, 0.3f, true, false);
        assertEquals(0, LiquidGlassMenus.tintAlpha(0.78f, 1, 0, 0.3f, true, false), 0);
        assertTrue(overBrightVideo > regular);
        assertTrue(overBrightVideo < 1);
        assertEquals(1, LiquidGlassMenus.tintAlpha(0.22f, 1, 1, 0.3f, true, false), 0.001f);
    }

    @Test
    public void smallMenuTextGetsExtraContrastThatFadesAwayWithTheTint() {
        for (boolean dark : new boolean[]{true, false}) {
            float menu = LiquidGlassMenus.tintAlpha(0.22f, 1, 0.3f, 0.3f, dark, false);
            float snackbar = LiquidGlassMenus.tintAlpha(0.22f, 1, 0.3f, 0.3f, dark, true);
            assertTrue(menu > snackbar);
            assertEquals(0, LiquidGlassMenus.tintAlpha(0, 0, 0.3f, 0.3f, dark, false), 0);
            assertEquals(menu / 2, LiquidGlassMenus.tintAlpha(0.11f, 0.5f, 0.3f, 0.3f, dark, false), 0.001f);
        }
    }
}

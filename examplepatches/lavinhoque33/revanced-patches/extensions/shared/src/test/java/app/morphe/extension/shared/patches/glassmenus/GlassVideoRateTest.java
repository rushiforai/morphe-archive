/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.extension.shared.patches.glassmenus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class GlassVideoRateTest {
    @Test
    public void duplicateOnAFastDisplayDoesNotPauseRealTimeForTheIdleRefreshPeriod() {
        GlassVideoRate rate = GlassVideoRate.REAL_TIME;
        assertEquals(0, rate.followDelayMs(true, false, 1000, 1008));

        long wait = rate.followDelayMs(false, true, 1000, 1008);
        assertTrue(wait > 0 && wait < 42);
        assertEquals(0, rate.followDelayMs(false, true, 1000, 1008 + wait));
        assertEquals(0, rate.followDelayMs(false, true, 1000, 1082));

        assertEquals(-1, rate.followDelayMs(false, false, 1000, 1082));
        assertEquals(-1, GlassVideoRate.SMOOTH.followDelayMs(true, true, 1000, 1082));
    }

    @Test
    public void smoothIsTheBehaviorOfTheGlassBeforeTheSetting() {
        GlassVideoRate smooth = GlassVideoRate.SMOOTH;

        assertEquals(800, smooth.refreshMs);
        assertEquals(400, smooth.crossfadeMs);
        assertEquals(768, smooth.copyEdge);
        assertEquals(24, smooth.sampleGrid);
        assertEquals(600, smooth.tintGlideMs);
        assertFalse(smooth.followsEveryFrame());
    }

    @Test
    public void onlyRealTimeChainsItsCopiesAndItKeepsEachOneCheap() {
        for (GlassVideoRate rate : GlassVideoRate.values()) {
            assertEquals(rate == GlassVideoRate.REAL_TIME, rate.followsEveryFrame());
        }

        GlassVideoRate realTime = GlassVideoRate.REAL_TIME;
        assertEquals(0, realTime.crossfadeMs);
        assertTrue(realTime.copyEdge < GlassVideoRate.SMOOTH.copyEdge);
        assertTrue(realTime.sampleGrid < GlassVideoRate.SMOOTH.sampleGrid);
        assertTrue(realTime.tintGlideMs < GlassVideoRate.SMOOTH.tintGlideMs);
        // A video that stands still is still looked at, which restarts a chain that ended.
        assertTrue(realTime.refreshMs > 0);
    }

    @Test
    public void staticNeverRefreshesAndBatterySaverRefreshesLessOftenThanSmooth() {
        assertEquals(0, GlassVideoRate.STATIC.refreshMs);
        assertTrue(GlassVideoRate.BATTERY_SAVER.refreshMs > GlassVideoRate.SMOOTH.refreshMs);
    }

    @Test
    public void realTimeTintFollowsALineBecauseASmoothstepRestartedEverySnapshotWouldFreeze() {
        assertEquals(0.25f, GlassVideoRate.REAL_TIME.easeTint(0.25f), 0f);
        assertEquals(0.15625f, GlassVideoRate.SMOOTH.easeTint(0.25f), 1e-6f);

        for (GlassVideoRate rate : GlassVideoRate.values()) {
            assertEquals(0f, rate.easeTint(0f), 0f);
            assertEquals(1f, rate.easeTint(1f), 1e-6f);
        }
    }

    @Test
    public void onlyRealTimeDropsASnapshotThatLostItsPictureAndOnlyWhenThePreviousOneHadIt() {
        assertTrue(BlurRegion.dropsPicturelessSnapshot(GlassVideoRate.REAL_TIME, true, true));
        assertFalse(BlurRegion.dropsPicturelessSnapshot(GlassVideoRate.REAL_TIME, true, false));
        assertFalse(BlurRegion.dropsPicturelessSnapshot(GlassVideoRate.REAL_TIME, false, true));
        assertFalse(BlurRegion.dropsPicturelessSnapshot(GlassVideoRate.SMOOTH, true, true));
        assertFalse(BlurRegion.dropsPicturelessSnapshot(GlassVideoRate.STATIC, true, true));
    }
}

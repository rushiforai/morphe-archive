/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.app.Activity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.youtube.patches.FixMediaSessionStopPatch.BackgroundPlayback;
import app.morphe.extension.youtube.patches.FixMediaSessionStopPatch.ForegroundHandoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class ForegroundMediaHandoffTest {
    // Exercise the API 37 lifecycle policy without requiring its Android runtime.
    private final ForegroundHandoff handoff = ForegroundHandoff.forSdk(37);

    @Test
    public void preAndroid17LeavesStockVisibilityAndLifecycleUntouched() {
        assertNull(ForegroundHandoff.forSdk(36));

        Playback playback = new Playback();
        try (var activity = Robolectric.buildActivity(Activity.class).setup()) {
            FixMediaSessionStopPatch.setBackgroundPlayback(playback);
            FixMediaSessionStopPatch.onMainActivityPaused(activity.get());
            FixMediaSessionStopPatch.onMainActivityStopped();
        }

        assertEquals(List.of(), playback.actions);
        assertFalse(FixMediaSessionStopPatch.isAppInBackground(false));
        assertTrue(FixMediaSessionStopPatch.isAppInBackground(true));
    }

    @Test
    public void eligiblePlayingVideoPromotesOnPauseAndKeepsNativeBackgroundPlayback() {
        Playback playback = new Playback();
        handoff.register(playback);

        handoff.onPause(false, false, () -> false);
        handoff.onPause(false, false, () -> true);
        assertEquals(List.of("prepare", "promote"), playback.actions);
        assertFalse(handoff.isPromotingOnCurrentThread());

        // YouTube starts its own background transition before the stop hook runs.
        playback.idle = false;
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote"), playback.actions);
    }

    @Test
    public void pausedIneligibleAndAlreadyTransitioningPlayersDoNotStartService() {
        Playback paused = new Playback();
        paused.playing = false;
        Playback ineligible = new Playback();
        ineligible.eligible = false;
        Playback transitioning = new Playback();
        transitioning.idle = false;
        handoff.register(paused);
        handoff.register(ineligible);
        handoff.register(transitioning);

        handoff.onPause(false, false, () -> false);
        handoff.onStop(() -> false);

        assertEquals(List.of(), paused.actions);
        assertEquals(List.of(), ineligible.actions);
        assertEquals(List.of(), transitioning.actions);
    }

    @Test
    public void finishingAndPictureInPictureDoNotStartService() {
        Playback playback = new Playback();
        handoff.register(playback);

        handoff.onPause(true, false, () -> false);
        handoff.onPause(false, true, () -> false);
        handoff.onStop(() -> false);

        assertEquals(List.of(), playback.actions);
    }

    @Test
    public void stopsOnlyTheTemporaryServiceWhenNoPlaybackContinues() {
        Playback playback = new Playback();
        handoff.register(playback);

        handoff.onPause(false, false, () -> false);
        handoff.onStop(() -> true);
        assertEquals(List.of("prepare", "promote"), playback.actions);

        handoff.onStop(() -> false);
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote", "stop"), playback.actions);
    }

    @Test
    public void neverStopsAServiceAlreadyInForegroundBeforePause() {
        Playback playback = new Playback();
        handoff.register(playback);

        handoff.onPause(false, false, () -> true);
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote"), playback.actions);

        handoff.onPause(false, false, () -> false);
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote", "prepare", "promote", "stop"), playback.actions);
    }

    @Test
    public void preservesSharedServiceWhenEitherPreparedPlayerContinues() {
        Playback stopped = new Playback();
        Playback continuing = new Playback();
        handoff.register(stopped);
        handoff.register(continuing);
        handoff.onPause(false, false, () -> false);

        continuing.idle = false;
        handoff.onStop(() -> false);

        assertEquals(List.of("prepare", "promote"), stopped.actions);
        assertEquals(List.of("prepare", "promote"), continuing.actions);
    }

    @Test
    public void failedPromotionRestoresVisibilityAndStillCleansUpPreparation() {
        Playback playback = new Playback();
        playback.failPromotion = true;
        handoff.register(playback);

        assertThrows(IllegalStateException.class, () -> handoff.onPause(false, false, () -> false));
        assertFalse(handoff.isPromotingOnCurrentThread());
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote", "stop"), playback.actions);
    }

    private final class Playback implements BackgroundPlayback {
        private final List<String> actions = new ArrayList<>();
        private boolean playing = true;
        private boolean idle = true;
        private boolean eligible = true;
        private boolean failPromotion;

        @Override
        public boolean patch_isPlaying() {
            return playing;
        }

        @Override
        public boolean patch_isIdle() {
            return idle;
        }

        @Override
        public boolean patch_canPlayInBackground() {
            return eligible;
        }

        @Override
        public void patch_prepare() {
            assertFalse(handoff.isPromotingOnCurrentThread());
            actions.add("prepare");
        }

        @Override
        public void patch_moveToForeground() {
            assertTrue(handoff.isPromotingOnCurrentThread());
            actions.add("promote");
            if (failPromotion) throw new IllegalStateException("Native promotion failed");
        }

        @Override
        public void patch_stop() {
            actions.add("stop");
        }
    }
}

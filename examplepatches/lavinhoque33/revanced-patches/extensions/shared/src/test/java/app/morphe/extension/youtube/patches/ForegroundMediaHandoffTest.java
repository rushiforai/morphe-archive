/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.youtube.patches.FixMediaSessionStopPatch.AppVisibility;
import app.morphe.extension.youtube.patches.FixMediaSessionStopPatch.NotificationPlayback;
import app.morphe.extension.youtube.patches.FixMediaSessionStopPatch.ForegroundHandoff;
import app.morphe.extension.youtube.patches.FixMediaSessionStopPatch.MediaSession;
import app.morphe.extension.youtube.shared.PlayerType;

import static app.morphe.extension.youtube.shared.PlayerType.WATCH_WHILE_MAXIMIZED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class ForegroundMediaHandoffTest {
    // Exercise the API 37 lifecycle policy without requiring its Android runtime.
    private ForegroundHandoff handoff = new ForegroundHandoff(37);

    @Test
    public void preAndroid17LeavesStockVisibilityAndLifecycleUntouched() {
        handoff = new ForegroundHandoff(36);
        handoff.onResume(false);
        assertTrue(handoff.isPrepareAllowed());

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

        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> true);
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

        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
        handoff.onStop(() -> false);

        assertEquals(List.of(), paused.actions);
        assertEquals(List.of(), ineligible.actions);
        assertEquals(List.of(), transitioning.actions);
    }

    @Test
    public void finishingAndPictureInPictureDoNotStartService() {
        Playback playback = new Playback();
        handoff.register(playback);

        handoff.onPause(true, false, WATCH_WHILE_MAXIMIZED, () -> false);
        handoff.onPause(false, true, PlayerType.WATCH_WHILE_PICTURE_IN_PICTURE, () -> false);
        handoff.onStop(() -> false);

        assertEquals(List.of(), playback.actions);
    }

    @Test
    public void stopsOnlyTheTemporaryServiceWhenNoPlaybackContinues() {
        Playback playback = new Playback();
        handoff.register(playback);

        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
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

        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> true);
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote"), playback.actions);

        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote", "prepare", "promote", "stop"), playback.actions);
    }

    @Test
    public void preservesSharedServiceWhenEitherPreparedPlayerContinues() {
        Playback stopped = new Playback();
        Playback continuing = new Playback();
        handoff.register(stopped);
        handoff.register(continuing);
        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);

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

        assertThrows(IllegalStateException.class,
                () -> handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false));
        assertFalse(handoff.isPromotingOnCurrentThread());
        handoff.onStop(() -> false);
        assertEquals(List.of("prepare", "promote", "stop"), playback.actions);
    }

    @Test
    public void consecutiveHomeHandoffsDoNotNeedAnotherPlayingEvent() {
        handoff = new ForegroundHandoff(34);
        AppVisibility visibility = new AppVisibility(handoff);
        try (var main = Robolectric.buildActivity(Activity.class).setup()) {
            visibility.onActivityStarted(main.get());
            Playback playback = new Playback();
            handoff.register(playback);
            handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
            assertFalse(handoff.isPrepareAllowed());
            assertTrue(playback.actions.isEmpty());

            visibility.onActivityStopped(main.get());
            handoff.onStop(() -> false);
            assertTrue(handoff.isPrepareAllowed());
            visibility.onActivityStarted(main.get());
            assertFalse(handoff.isPrepareAllowed());
            assertTrue(playback.playing);

            handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
            visibility.onActivityStopped(main.get());
            assertEquals(List.of("prepare", "promote", "dismiss", "prepare", "promote"), playback.actions);

            playback.playing = false;
            visibility.onActivityStarted(main.get());
            assertFalse(playback.playing);
            assertEquals(List.of("prepare", "promote", "dismiss", "prepare", "promote", "dismiss"),
                    playback.actions);
        }
    }

    @Test
    public void activeTransitionProtectsSharedServiceEvenFromAnIdleController() {
        handoff = new ForegroundHandoff(36);
        handoff.onResume(true);
        Playback idle = new Playback();
        Playback transitioning = new Playback();
        handoff.register(idle);
        handoff.register(transitioning);
        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        transitioning.idle = false;
        handoff.onResume(true);
        assertEquals(List.of("prepare", "promote"), idle.actions);
        assertEquals(List.of("prepare", "promote"), transitioning.actions);

        handoff.onTransitionChanged();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(List.of("prepare", "promote"), idle.actions);

        transitioning.idle = true;
        handoff.onTransitionChanged();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(List.of("prepare", "promote", "dismiss"), idle.actions);
        assertEquals(List.of("prepare", "promote", "dismiss"), transitioning.actions);

        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        assertEquals(List.of("prepare", "promote", "dismiss", "prepare", "promote"), idle.actions);
        assertEquals(idle.actions, transitioning.actions);
    }

    @Test
    public void delayedIdleCleanupCannotUnbindTheNextBackgroundSession() {
        handoff = new ForegroundHandoff(36);
        handoff.onResume(true);
        Playback playback = new Playback();
        handoff.register(playback);
        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        playback.idle = false;
        handoff.onResume(true);
        playback.idle = true;
        handoff.onTransitionChanged();
        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(List.of("prepare", "promote", "prepare", "promote"), playback.actions);
    }

    @Test
    public void bothServiceRoutesWaitForHomeWhenConnectionFinishesInAnInternalActivity() {
        for (boolean alternate : new boolean[] {false, true}) {
            handoff = new ForegroundHandoff(36);
            AppVisibility visibility = new AppVisibility(handoff);
            try (var main = Robolectric.buildActivity(Activity.class).setup();
                 var settings = Robolectric.buildActivity(Activity.class).setup()) {
                visibility.onActivityStarted(main.get());
                ConnectedPlayback playback = new ConnectedPlayback(alternate);
                handoff.register(playback);
                handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
                visibility.onActivityStarted(settings.get());
                visibility.onActivityStopped(main.get());
                playback.connectLater(true);
                shadowOf(Looper.getMainLooper()).idle();
                assertEquals(0, playback.publications);

                visibility.onActivityPreStopped(settings.get());
                assertEquals(1, playback.publications);
                assertEquals(3, handoff.promotionTransition(3));
            }
        }
    }

    @Test
    public void bothServiceRoutesCanFinishAfterHomeOrPipButNotAfterReturning() {
        for (boolean alternate : new boolean[] {false, true}) {
            for (boolean pip : new boolean[] {false, true}) {
                handoff = new ForegroundHandoff(36);
                handoff.onResume(true);
                ConnectedPlayback playback = new ConnectedPlayback(alternate);
                handoff.register(playback);
                handoff.onPause(false, pip, WATCH_WHILE_MAXIMIZED, () -> false);
                if (!pip) handoff.onLeave(WATCH_WHILE_MAXIMIZED);
                assertEquals(0, playback.publications);
                assertFalse(handoff.isPromotingOnCurrentThread());

                // Native visibility is still stale when the connection arrives.
                playback.connectLater(false);
                shadowOf(Looper.getMainLooper()).idle();
                assertEquals(1, playback.publications);

                handoff.onResume(true);
                playback.connectLater(true);
                shadowOf(Looper.getMainLooper()).idle();
                assertEquals(1, playback.publications);
                assertEquals(1, handoff.promotionTransition(1));
            }
        }
    }

    @Test
    public void android17KeepsEarlyHandoffEvenWithAnImportedBackgroundOnlyPreference() {
        for (int sdk : new int[] {37, 38}) {
            for (boolean alternate : new boolean[] {false, true}) {
                for (boolean pip : new boolean[] {false, true}) {
                    checkPlatformCutoff(sdk, alternate, pip, false);
                    checkPlatformCutoff(sdk, alternate, pip, true);
                }
            }
        }
    }

    private void checkPlatformCutoff(int sdk, boolean alternate, boolean pip, boolean returnBeforeConnection) {
        handoff = new ForegroundHandoff(sdk);
        assertFalse(handoff.supportsBackgroundOnly());
        handoff.onResume(true);
        ConnectedPlayback playback = new ConnectedPlayback(alternate);
        handoff.register(playback);

        // Stock playback can prepare immediately; no background-only suppression while visible.
        assertTrue(handoff.isPrepareAllowed());
        playback.patch_prepare();
        handoff.onPause(false, pip, WATCH_WHILE_MAXIMIZED, () -> false);
        assertEquals(pip ? 0 : 1, playback.earlyHandoffs);
        assertEquals(pip ? 1 : 2, playback.preparations);

        playback.platformAllowsStart = false;
        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        playback.connectLater(false);
        if (returnBeforeConnection) {
            playback.platformAllowsStart = true;
            handoff.onResume(true);
        }
        shadowOf(Looper.getMainLooper()).idle();

        // A late, stale native callback must not be forced into either foreground-start route.
        assertEquals(0, playback.rejectedStarts);
        assertEquals(0, playback.publications);
        assertEquals(1, handoff.promotionTransition(1));
        assertFalse(handoff.isAppInBackground(false));
        assertTrue(handoff.isAppInBackground(true));
        assertTrue(handoff.isPrepareAllowed());
    }

    @Test
    public void transientPauseDoesNotPublishOnSupportedPlatforms() {
        for (int sdk : new int[] {34, 36}) {
            handoff = new ForegroundHandoff(sdk);
            handoff.onResume(true);
            Playback playback = new Playback();
            handoff.register(playback);
            handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
            assertFalse(handoff.isPrepareAllowed());
            assertTrue(playback.actions.isEmpty());

            handoff.onResume(true);
            assertTrue(playback.actions.isEmpty());
            assertTrue(playback.playing);
        }
    }

    @Test
    public void inAppActivityDoesNotPublishUntilItAlsoLeaves() {
        handoff = new ForegroundHandoff(36);
        AppVisibility visibility = new AppVisibility(handoff);
        try (var main = Robolectric.buildActivity(Activity.class).setup();
             var settings = Robolectric.buildActivity(Activity.class).setup()) {
            visibility.onActivityStarted(main.get());
            Playback playback = new Playback();
            handoff.register(playback);
            handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
            visibility.onActivityStarted(settings.get());
            visibility.onActivityPreStopped(main.get());
            visibility.onActivityStopped(main.get());
            handoff.onStop(() -> true);
            assertFalse(handoff.isPrepareAllowed());
            assertTrue(playback.actions.isEmpty());

            visibility.onActivityPreStopped(settings.get());
            visibility.onActivityStopped(settings.get());
            assertTrue(handoff.isPrepareAllowed());
            assertEquals(List.of("prepare", "promote"), playback.actions);
        }
    }

    @Test
    public void screenOffPublishesOnceEvenWhenStopFollowsAndUnlockDoesNotRestartPlayback() {
        handoff = new ForegroundHandoff(34);
        AppVisibility visibility = new AppVisibility(handoff);
        try (var main = Robolectric.buildActivity(Activity.class).setup()) {
            visibility.onActivityStarted(main.get());
            Playback playback = new Playback();
            handoff.register(playback);
            handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
            visibility.leave();
            assertEquals(List.of("prepare", "promote"), playback.actions);
            visibility.onActivityStopped(main.get());
            playback.playing = false;
            visibility.onActivityStarted(main.get());
            visibility.onActivityResumed(main.get());
            assertEquals(List.of("prepare", "promote", "dismiss"), playback.actions);
            assertFalse(playback.playing);
        }
    }

    @Test
    public void pipPublishesWithoutStopAndDisablingRestoresStockPreparation() {
        handoff = new ForegroundHandoff(34);
        handoff.onResume(true);
        Playback playback = new Playback();
        handoff.register(playback);
        handoff.onPause(false, true, PlayerType.WATCH_WHILE_PICTURE_IN_PICTURE, () -> false);
        handoff.onLeave(PlayerType.WATCH_WHILE_PICTURE_IN_PICTURE);
        assertTrue(handoff.isPrepareAllowed());
        assertEquals(List.of("prepare", "promote"), playback.actions);

        handoff.onResume(true);
        assertFalse(handoff.isPrepareAllowed());
        handoff.onResume(false);
        assertTrue(handoff.isPrepareAllowed());
        handoff.onPause(false, false, WATCH_WHILE_MAXIMIZED, () -> false);
        assertEquals(List.of("prepare", "promote", "dismiss"), playback.actions);
    }

    @Test
    public void onlyTheWatchPlayerRecoversAnInactiveSessionAfterInlinePlayback() {
        class Session implements MediaSession {
            int starts;

            public boolean patch_isActive() {
                return starts > 0;
            }

            public void patch_start() {
                starts++;
            }
        }

        handoff = new ForegroundHandoff(34);
        Session session = new Session();
        Playback playback = new Playback();
        handoff.onResume(true);
        handoff.registerSession(session);
        handoff.register(playback);
        handoff.onPause(true, false, WATCH_WHILE_MAXIMIZED, () -> false);
        handoff.onLeave(PlayerType.INLINE_MINIMAL);
        assertEquals(0, session.starts);
        assertTrue(playback.actions.isEmpty());

        handoff.onResume(true);
        playback.playing = false;
        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        assertEquals(0, session.starts);

        handoff.onResume(true);
        playback.playing = true;
        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        assertEquals(1, session.starts);
        handoff.onResume(true);
        handoff.onLeave(WATCH_WHILE_MAXIMIZED);
        assertEquals(1, session.starts);
    }

    /** Models the two stock connection paths, including visibility lag and alternate pending-state checks. */
    private final class ConnectedPlayback extends Playback {
        private final boolean alternate;
        private boolean connected;
        private boolean pending;
        private int publications;
        private boolean platformAllowsStart = true;
        private int rejectedStarts;
        private int preparations;
        private int earlyHandoffs;

        ConnectedPlayback(boolean alternate) {
            this.alternate = alternate;
        }

        @Override
        public void patch_prepare() {
            preparations++;
        }

        private void startForeground() {
            if (platformAllowsStart) publications++;
            else rejectedStarts++;
        }

        void connectLater(boolean nativeBackground) {
            new Handler(Looper.getMainLooper()).post(() -> {
                connected = true;
                if (!handoff.isAppInBackground(nativeBackground)) {
                    if (handoff.isPrepareAllowed()) patch_prepare();
                } else if (alternate) {
                    promoteAlternate(nativeBackground);
                } else if (pending) {
                    startForeground();
                }
            });
        }

        @Override
        public void patch_moveToForeground() {
            if (platformAllowsStart && handoff.isPromotingOnCurrentThread()) earlyHandoffs++;
            if (alternate) {
                if (connected) promoteAlternate(false);
            } else if (handoff.isPromotingOnCurrentThread() || handoff.isAppInBackground(false)) {
                if (connected) startForeground();
                else pending = true;
            }
        }

        private void promoteAlternate(boolean nativeBackground) {
            if (handoff.promotionTransition(1) == 2 && handoff.isAppInBackground(nativeBackground)) {
                startForeground();
            }
        }
    }

    private class Playback implements NotificationPlayback {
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
            playing = false;
            actions.add("stop");
        }

        @Override
        public void patch_dismissNotification() {
            actions.add("dismiss");
        }
    }
}

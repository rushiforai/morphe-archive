/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.testing.YouTubeTestApp;
import app.morphe.extension.youtube.videoplayer.VideoEffectFlyoutButton;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class VideoEffectSessionTest {
    private enum ViewType { DUAL, SURFACE }

    @Before
    public void startVideo() {
        YouTubeTestApp.install();
        Settings.VIDEO_EFFECT_REMEMBER.save(false);
        Settings.VIDEO_EFFECT_PRELOAD.save(false);
        Settings.VIDEO_EFFECT.save("");
        VideoEffectsPatch.setVideoId("first");
    }

    @After
    public void reset() {
        VideoEffectsPatch.setVideoId("finished");
        Settings.VIDEO_EFFECT.resetToDefault();
        Settings.VIDEO_EFFECT_REMEMBER.resetToDefault();
        Settings.VIDEO_EFFECT_PRELOAD.resetToDefault();
        VideoEffectsPatch.useGlVideoRenderer(false);
    }

    @Test
    public void preloadUsesBothShaderStagesWithoutSelectingAnEffect() {
        assertFalse(VideoEffectsPatch.useGlVideoRenderer(false));
        assertTrue(VideoEffectsPatch.useSecureSurfaceView(true));
        assertEquals("stock", VideoEffectsPatch.getFragmentShader("stock"));

        Settings.VIDEO_EFFECT_PRELOAD.save(true);
        assertTrue(VideoEffectsPatch.useGlVideoRenderer(false));
        assertFalse(VideoEffectsPatch.useSecureSurfaceView(true));
        assertEquals(ViewType.SURFACE, VideoEffectsPatch.getVideoViewType(ViewType.DUAL));
        assertNotEquals("stock", VideoEffectsPatch.getVertexShader("stock"));
        assertNotEquals("stock", VideoEffectsPatch.getFragmentShader("stock"));
        assertEquals("", VideoEffectsPatch.activeEffect());

        VideoEffectsPatch.selectFromPlayer("first", "Sharpen");
        VideoEffectsPatch.setVideoId("second");
        assertEquals("", VideoEffectsPatch.activeEffect());
        assertTrue(VideoEffectsPatch.useGlVideoRenderer(false));
    }

    @Test
    public void coldReloadKeepsTemporaryChoiceButReturningAfterAnotherVideoDoesNot() {
        VideoEffectsPatch.selectFromPlayer("first", "Sharpen");
        assertTrue(VideoEffectsPatch.useGlVideoRenderer(false));
        VideoEffectsPatch.setVideoId("");
        VideoEffectsPatch.setVideoId("first");
        assertEquals("Sharpen", VideoEffectsPatch.activeEffect());
        assertEquals("", Settings.VIDEO_EFFECT.get());

        VideoEffectsPatch.setVideoId("second");
        assertFalse(VideoEffectsPatch.useGlVideoRenderer(false));
        VideoEffectsPatch.setVideoId("first");
        assertEquals("", VideoEffectsPatch.activeEffect());
    }

    @Test
    public void onlyTheFlyoutReloadKeepsTheEffectAcrossDismissalOfTheSameVideo() {
        VideoEffectsPatch.endPlayback();
        VideoEffectsPatch.selectFromPlayer("first", "Sharpen");
        int[] launches = {0};
        var reload = VideoEffectsPatch.beginPlayerReload("first", () -> launches[0]++);
        VideoEffectsPatch.onPlayerDismissed(0);
        VideoEffectsPatch.setVideoId("");
        VideoEffectsPatch.endPlayback();
        reload.run();
        reload.run();
        assertEquals(1, launches[0]);

        assertTrue(VideoEffectsPatch.useGlVideoRenderer(false));
        VideoEffectsPatch.setVideoId("first");
        VideoEffectsPatch.setVideoId("first");
        assertEquals("Sharpen", VideoEffectsPatch.activeEffect());

        VideoEffectsPatch.onPlayerDismissed(0);
        assertFalse(VideoEffectsPatch.useGlVideoRenderer(false));
        VideoEffectsPatch.setVideoId("first");
        assertEquals("", VideoEffectsPatch.activeEffect());
    }

    @Test
    public void manualReopenRestoresSavedEffectEvenAfterTemporaryOff() {
        Settings.VIDEO_EFFECT.save("Sharpen");
        VideoEffectsPatch.selectFromPlayer("first", "");
        VideoEffectsPatch.onPlayerDismissed(1);
        VideoEffectsPatch.setVideoId("first");
        assertEquals("", VideoEffectsPatch.activeEffect());

        VideoEffectsPatch.endPlayback();
        VideoEffectsPatch.setVideoId("first");
        assertEquals("Sharpen", VideoEffectsPatch.activeEffect());
    }

    @Test
    public void minimizingOrWatchingAReelIsNotTheSameAsClosingThePlayer() {
        VideoEffectFlyoutButton.addFlyoutButton(null, 0, false);
        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
        VideoEffectsPatch.selectFromPlayer("first", "Sharpen");
        PlayerType.setFromString("WATCH_WHILE_MINIMIZED");
        PlayerType.setFromString("WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED");
        assertEquals("Sharpen", VideoEffectsPatch.activeEffect());

        PlayerType.setFromString("NONE");
        VideoEffectsPatch.setVideoId("first");
        assertEquals("", VideoEffectsPatch.activeEffect());

        ShortsPlayerState.set(ShortsPlayerState.OPEN);
        PlayerType.setFromString("HIDDEN");
        VideoEffectsPatch.selectFromPlayer("first", "Sharpen");
        PlayerType.setFromString("NONE");
        assertEquals("Sharpen", VideoEffectsPatch.activeEffect());

        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        VideoEffectsPatch.setVideoId("first");
        assertEquals("", VideoEffectsPatch.activeEffect());
    }

    @Test
    public void changingVideosCancelsReloadProtectionBeforeTheDelayedLaunch() {
        VideoEffectsPatch.selectFromPlayer("first", "Sharpen");
        int[] launches = {0};
        var reload = VideoEffectsPatch.beginPlayerReload("first", () -> launches[0]++);
        VideoEffectsPatch.setVideoId("second");
        VideoEffectsPatch.selectFromPlayer("second", "Enhance (high)");
        reload.run();
        assertEquals(0, launches[0]);
        assertEquals("Enhance (high)", VideoEffectsPatch.activeEffect());
        VideoEffectsPatch.onPlayerDismissed(0);
        VideoEffectsPatch.setVideoId("second");
        assertEquals("", VideoEffectsPatch.activeEffect());
    }

    @Test
    public void earlyOffAppliesUntilTheNextVideoEvenWithoutAReload() {
        Settings.VIDEO_EFFECT.save("Sharpen");
        VideoEffectsPatch.endPlayback();
        VideoEffectsPatch.selectFromPlayer("first", "");
        VideoEffectsPatch.setVideoId("first");
        VideoEffectsPatch.setVideoId("first");
        assertEquals("", VideoEffectsPatch.activeEffect());
        assertEquals("Sharpen", Settings.VIDEO_EFFECT.get());
        VideoEffectsPatch.setVideoId("second");
        assertEquals("Sharpen", VideoEffectsPatch.activeEffect());
    }

    @Test
    public void independentPlayerOpenCancelsBothRoutingAndLaunchBeforeItsIdArrives() {
        for (String next : new String[]{"first", "second"}) {
            VideoEffectsPatch.selectFromPlayer("first", "Sharpen");
            StringBuilder actions = new StringBuilder();
            var reload = VideoEffectsPatch.beginPlayerReload("first", () -> actions.append("route and open"));
            VideoEffectsPatch.onPlayerDismissed(0);
            VideoEffectsPatch.onPlayerOpened();
            reload.run();
            VideoEffectsPatch.setVideoId(next);
            assertEquals("", actions.toString());
            assertEquals("", VideoEffectsPatch.activeEffect());
            assertFalse(VideoEffectsPatch.useGlVideoRenderer(false));
        }
    }

    @Test
    public void staleCallbackCannotConsumeANewerReloadForTheSameVideo() {
        StringBuilder launches = new StringBuilder();
        var stale = VideoEffectsPatch.beginPlayerReload("first", () -> launches.append("old"));
        var current = VideoEffectsPatch.beginPlayerReload("first", () -> launches.append("new"));
        stale.run();
        current.run();
        assertEquals("new", launches.toString());
    }

    @Test
    public void temporaryOffKeepsRendererReadyForTheSavedEffect() {
        Settings.VIDEO_EFFECT.save("Sharpen");
        VideoEffectsPatch.selectFromPlayer("first", "");
        assertEquals("", VideoEffectsPatch.activeEffect());
        assertEquals("Sharpen", Settings.VIDEO_EFFECT.get());
        assertTrue(VideoEffectsPatch.useGlVideoRenderer(false));

        VideoEffectsPatch.setVideoId("second");
        assertEquals("Sharpen", VideoEffectsPatch.activeEffect());
    }

    @Test
    public void editingTemporarySelectionDoesNotRenameDefaultAndRememberingSupersedesOverride() {
        Settings.VIDEO_EFFECT.save("Sharpen");
        VideoEffectsPatch.selectFromPlayer("first", "Enhance (high)");
        VideoEffectsPatch.updateTemporaryEffect("Enhance (high)", "Edited");
        assertEquals("Edited", VideoEffectsPatch.activeEffect());
        assertEquals("Sharpen", Settings.VIDEO_EFFECT.get());

        Settings.VIDEO_EFFECT_REMEMBER.save(true);
        VideoEffectsPatch.selectFromPlayer("first", "");
        assertEquals("", VideoEffectsPatch.activeEffect());
        VideoEffectsPatch.setVideoId("second");
        assertEquals("", Settings.VIDEO_EFFECT.get());
    }
}

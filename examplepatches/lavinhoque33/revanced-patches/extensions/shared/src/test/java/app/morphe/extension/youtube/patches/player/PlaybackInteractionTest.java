/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-20.
 * Modified by lavinhoque33, 2026-12-08.
 * Written by lavinhoque33, 2026-11-17.
 */
package app.morphe.extension.youtube.patches.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.ListView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowDialog;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.swipe.SwipeControlsPatch;
import app.morphe.extension.youtube.patches.video.CustomPlaybackSpeedPatch.PlaybackSpeedMenuType;
import app.morphe.extension.youtube.patches.video.PlaybackSpeedPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.utils.VideoUtils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@LooperMode(LooperMode.Mode.PAUSED)
public class PlaybackInteractionTest {
    private final List<Float> appliedSpeeds = new ArrayList<>();
    private View timeBar;
    private static int setUpCount;

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.39.525";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        setField(Utils.class, "context", application);
        Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED.save(false);
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(false);
        Settings.DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC.save(false);
        Settings.DEFAULT_PLAYBACK_SPEED.save(-1.0f);
        Settings.DEFAULT_PLAYBACK_AUDIO_PITCH.save(1.25f);
        Settings.PLAYBACK_AUDIO_TIME_STRETCHING.save(true);
        Settings.DISABLE_FULLSCREEN_ZOOM_GESTURE.save(false);
        Settings.DISABLE_CHAPTER_SKIP_DOUBLE_TAP.save(false);
        Settings.ENABLE_SEEKBAR_TAPPING.save(true);
        Settings.SPEED_OVERLAY_VALUE.save(3.0f);
        // A regular video of its own, so that a speed kept for a live stream of an earlier test is gone.
        PlaybackSpeedPatch.newVideoStarted("", "", "set-up-video-" + setUpCount++, "", 1000, false);
        PlaybackSpeedPatch.newPlayerStarted();
        timeBar = new View(application);
    }

    @Test
    public void legacySpeedSheetUsesTheCurrentSpeedAndAppliesTheChosenRowWithoutNativeSheet() {
        var activity = Robolectric.buildActivity(Activity.class).setup().get();
        Settings.ENABLE_CUSTOM_PLAYBACK_SPEED.save(true);
        Settings.OVERLAY_BUTTON_SPEED_DIALOG_TYPE.save(PlaybackSpeedMenuType.YOUTUBE_LEGACY);
        openVideo("legacy-speed-video", false);
        VideoInformation.setPlaybackSpeed(1.25f);
        appliedSpeeds.clear();

        VideoUtils.showPlaybackSpeedDialog(activity, Settings.OVERLAY_BUTTON_SPEED_DIALOG_TYPE);
        var dialog = ShadowDialog.getLatestDialog();
        ListView list = dialog.findViewById(android.R.id.list);
        assertNotNull(list);
        assertEquals("1.25x", list.getItemAtPosition(list.getCheckedItemPosition()));

        int fasterRow = list.getCount() - 1;
        assertEquals("2.5x", list.getItemAtPosition(fasterRow));
        list.performItemClick(null, fasterRow, list.getItemIdAtPosition(fasterRow));

        assertEquals(List.of(2.5f), appliedSpeeds);
        assertEquals(2.5f, VideoInformation.getPlaybackSpeed(), 0);
    }

    @Test
    public void shortsLegacySpeedRowAppliesToTheActiveShort() {
        var activity = Robolectric.buildActivity(Activity.class).setup().get();
        Settings.ENABLE_CUSTOM_PLAYBACK_SPEED.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED_SHORTS.save(-2.0f);
        Settings.SHORTS_CUSTOM_ACTIONS_SPEED_DIALOG_TYPE.save(PlaybackSpeedMenuType.YOUTUBE_LEGACY);
        VideoInformation.setPlaybackSpeedMenu(appliedSpeeds::add);
        ShortsPlayerState.set(ShortsPlayerState.OPEN);

        try {
            VideoUtils.showPlaybackSpeedDialog(activity, Settings.SHORTS_CUSTOM_ACTIONS_SPEED_DIALOG_TYPE);
            ListView list = ShadowDialog.getLatestDialog().findViewById(android.R.id.list);
            assertNotNull(list);

            int slowRow = 2;
            assertEquals("0.75x", list.getItemAtPosition(slowRow));
            list.performItemClick(null, slowRow, list.getItemIdAtPosition(slowRow));

            assertEquals(List.of(0.75f), appliedSpeeds);
            assertEquals(0.75f, PlaybackSpeedPatch.getShortsPlaybackSpeed(1.0f), 0);
        } finally {
            ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        }
    }

    @Test
    public void autoSpeedResetsAtTheNextPlayer() {
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.75f);
        PlaybackSpeedPatch.newPlayerStarted();
        PlaybackSpeedPatch.setDefaultPlaybackSpeed(appliedSpeeds::add);

        assertEquals(List.of(1.0f), appliedSpeeds);
    }

    @Test
    public void autoSpeedResetsAtTheNextVideo() {
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.75f);
        PlaybackSpeedPatch.newVideoStarted("", "", "nextVideo", "", 1000, false);
        PlaybackSpeedPatch.setDefaultPlaybackSpeed(appliedSpeeds::add);

        assertEquals(List.of(1.0f), appliedSpeeds);
    }

    @Test
    public void rememberedAutoSpeedSurvivesNewPlayer() {
        Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED.save(true);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.75f);
        PlaybackSpeedPatch.newPlayerStarted();
        PlaybackSpeedPatch.setDefaultPlaybackSpeed(appliedSpeeds::add);

        assertEquals(List.of(1.75f), appliedSpeeds);
    }

    @Test
    public void normalDefaultWritesThroughThePlayerSetter() {
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.0f);
        VideoInformation.setPlaybackSpeed(2.0f);
        PlaybackSpeedPatch.setDefaultPlaybackSpeed(appliedSpeeds::add);

        assertEquals(List.of(1.0f), appliedSpeeds);
    }

    @Test
    public void manualSpeedWithinTheSameVideoIsNotOverridden() {
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.75f);
        PlaybackSpeedPatch.setDefaultPlaybackSpeed(appliedSpeeds::add);

        assertTrue(appliedSpeeds.isEmpty());
    }

    @Test
    public void liveStreamIsResetToNormalSpeedByDefault() {
        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);

        openVideo("live-reset", true);
        assertEquals(1.0f, lastAppliedSpeed(), 0);

        appliedSpeeds.clear();
        openVideo("live-reset", true);
        assertEquals(List.of(1.0f), appliedSpeeds);
    }

    @Test
    public void keptLiveStreamStartsAtTheConfiguredDefault() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);

        openVideo("live-kept-default", true);

        assertEquals(List.of(2.0f), appliedSpeeds);
    }

    @Test
    public void keptLiveStreamStartsAtTheRememberedSpeedWithAutoDefault() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED.save(true);
        openVideo("video-before-live-auto", false);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.75f);

        openVideo("live-kept-auto", true);

        assertEquals(1.75f, lastAppliedSpeed(), 0);
    }

    @Test
    public void manualLiveStreamSpeedSurvivesTheSameStreamReloadingWithoutRemembering() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);
        openVideo("live-kept-manual", true);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.5f);

        appliedSpeeds.clear();
        openVideo("live-kept-manual", true);
        openVideo("live-kept-manual", true);

        assertEquals(List.of(1.5f, 1.5f), appliedSpeeds);
    }

    @Test
    public void manualLiveStreamSpeedBeatsAutoThatForgetsAtTheNextPlayer() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        openVideo("live-kept-manual-auto", true);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.5f);

        appliedSpeeds.clear();
        openVideo("live-kept-manual-auto", true);

        assertEquals(List.of(1.5f), appliedSpeeds);
    }

    @Test
    public void manualLiveStreamSpeedIsReturnedToThePlayerHookOfOlderVersions() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.0f);
        openVideo("live-kept-hook", true);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.5f);
        openVideo("live-kept-hook", true);

        assertEquals(1.5f, PlaybackSpeedPatch.getPlaybackSpeed(1.0f), 0);
    }

    @Test
    public void manualLiveStreamSpeedDoesNotLeakToAnotherVideo() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);
        openVideo("live-kept-leak", true);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.5f);

        openVideo("live-kept-other", true);
        assertEquals(2.0f, lastAppliedSpeed(), 0);

        openVideo("video-after-live", false);
        assertEquals(2.0f, lastAppliedSpeed(), 0);

        Settings.DEFAULT_PLAYBACK_SPEED.save(-1.0f);
        openVideo("live-kept-leak-auto", true);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.5f);
        openVideo("live-kept-other-auto", true);
        assertEquals(1.0f, lastAppliedSpeed(), 0);
    }

    @Test
    public void keepingLiveStreamSpeedLeavesRegularVideosAlone() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.0f);
        openVideo("video-kept-manual", false);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.5f);

        appliedSpeeds.clear();
        openVideo("video-kept-manual", false);

        assertEquals(List.of(1.0f), appliedSpeeds);
    }

    @Test
    public void settingAppliesToLiveStreamsOpenedAfterChangingIt() {
        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);
        openVideo("live-after-change", true);
        assertEquals(1.0f, lastAppliedSpeed(), 0);

        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        openVideo("live-after-change", true);
        assertEquals(1.0f, lastAppliedSpeed(), 0);

        // The stream was reset while the setting was off, so it is still in the ignored streams.
        openVideo("video-between-live", false);
        openVideo("live-after-change", true);
        assertEquals(2.0f, lastAppliedSpeed(), 0);
    }

    @Test
    public void speedLostBeforeThePlayerWasReadyIsSetOnceWhenItMovesForward() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer player = new NativePlayer();
        openVideo("live-early-speed", true, player);
        assertEquals(1.0f, player.speed, 0);

        // The first time only starts the wait, a time that stays is not progress.
        playerTimeIs(5000);
        playerTimeIs(5000);
        assertEquals(List.of(1.5f), player.requests);

        player.ready = true;
        playerTimeIs(5100);
        assertEquals(1.5f, player.speed, 0);
        assertEquals(List.of(1.5f, 1.5f), player.requests);

        // Not forced again, also not on a player that refuses the speed, for example at the live edge.
        player.speed = 1.0f;
        playerTimeIs(5200);
        playerTimeIs(5300);
        assertEquals(1.0f, player.speed, 0);
        assertEquals(List.of(1.5f, 1.5f), player.requests);
    }

    @Test
    public void speedIsNotSetWhileTheTimeStaysOrGoesBack() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer player = new NativePlayer();
        openVideo("live-time-not-moving", true, player);
        player.ready = true;

        playerTimeIs(5000);
        playerTimeIs(5000);
        playerTimeIs(4000);
        playerTimeIs(4000);
        assertEquals(List.of(1.5f), player.requests);

        playerTimeIs(4100);
        assertEquals(List.of(1.5f, 1.5f), player.requests);
    }

    @Test
    public void retainedLiveStreamSpeedIsSetAgainWhenTheReloadedPlayerMovesForward() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);
        openVideo("live-reloaded-speed", true);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(1.5f);

        // The player of the same live stream is created again, nothing else tells that it changed.
        NativePlayer reloadedPlayer = new NativePlayer();
        openVideo("live-reloaded-speed", true, reloadedPlayer);
        assertEquals(1.0f, reloadedPlayer.speed, 0);

        reloadedPlayer.ready = true;
        playerTimeIs(9000);
        playerTimeIs(9100);
        assertEquals(1.5f, reloadedPlayer.speed, 0);
        assertEquals(List.of(1.5f, 1.5f), reloadedPlayer.requests);
    }

    @Test
    public void speedSetWhenThePlayerMovesForwardDoesNotOverwriteAManualChoice() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer pickedBeforeMoving = new NativePlayer();
        openVideo("live-picked-before-moving", true, pickedBeforeMoving);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(2.0f);
        pickedBeforeMoving.ready = true;
        playerTimeIs(1000);
        playerTimeIs(1100);
        assertEquals(List.of(1.5f), pickedBeforeMoving.requests);

        // The choice comes after the time moved forward, before the queued speed is set.
        NativePlayer pickedWhileQueued = new NativePlayer();
        openVideo("live-picked-while-queued", true, pickedWhileQueued);
        pickedWhileQueued.ready = true;
        playerTimeIs(1000);
        PlaybackSpeedPatch.videoTimeChanged(1100);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(2.0f);
        runQueuedWork();
        assertEquals(List.of(1.5f), pickedWhileQueued.requests);
    }

    @Test
    public void speedSetWhenThePlayerMovesForwardDoesNotReachAnotherLiveStream() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer replacedPlayer = new NativePlayer();
        openVideo("live-replaced", true, replacedPlayer);
        playerTimeIs(1000);

        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);
        NativePlayer nextPlayer = new NativePlayer();
        openVideo("live-replacing", true, nextPlayer);
        replacedPlayer.ready = true;
        nextPlayer.ready = true;

        // The time of the replaced player is not the start of the wait of the next one.
        playerTimeIs(1100);
        assertEquals(List.of(2.0f), nextPlayer.requests);
        playerTimeIs(1200);

        assertEquals(List.of(1.5f), replacedPlayer.requests);
        assertEquals(List.of(2.0f, 2.0f), nextPlayer.requests);
    }

    @Test
    public void speedQueuedForAPlayerIsDroppedWhenAnotherVideoOpens() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer queuedPlayer = new NativePlayer();
        openVideo("live-queued", true, queuedPlayer);
        playerTimeIs(1000);
        PlaybackSpeedPatch.videoTimeChanged(1100);

        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);
        NativePlayer nextPlayer = new NativePlayer();
        openVideo("video-after-queued", false, nextPlayer);
        runQueuedWork();

        assertEquals(List.of(1.5f), queuedPlayer.requests);
        assertEquals(List.of(2.0f), nextPlayer.requests);
    }

    @Test
    public void speedSetWhenThePlayerMovesForwardDoesNotReachARegularVideo() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer liveStreamPlayer = new NativePlayer();
        openVideo("live-then-video", true, liveStreamPlayer);

        Settings.DEFAULT_PLAYBACK_SPEED.save(1.25f);
        NativePlayer videoPlayer = new NativePlayer();
        openVideo("video-after-live", false, videoPlayer);
        liveStreamPlayer.ready = true;
        videoPlayer.ready = true;
        playerTimeIs(1000);
        playerTimeIs(1100);

        assertEquals(List.of(1.5f), liveStreamPlayer.requests);
        assertEquals(List.of(1.25f), videoPlayer.requests);
    }

    @Test
    public void speedIsNotSetAgainForRegularVideosAndResetLiveStreams() {
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer video = new NativePlayer();
        openVideo("video-not-set-again", false, video);
        video.ready = true;
        playerTimeIs(1000);
        playerTimeIs(1100);
        assertEquals(List.of(1.5f), video.requests);

        NativePlayer resetLiveStream = new NativePlayer();
        openVideo("live-not-set-again", true, resetLiveStream);
        resetLiveStream.ready = true;
        playerTimeIs(2000);
        playerTimeIs(2100);
        assertEquals(List.of(1.0f, 1.0f), resetLiveStream.requests);
    }

    @Test
    public void fasterLiveStreamSpeedIsSetAgainWhenTheStreamIsSeekedBackAndMovesForward() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer player = new NativePlayer();
        player.ready = true;
        player.refusesFasterSpeed = true;
        openVideo("live-seeked-back", true, player);

        // A player that loads a live stream reports the time 0 until it is ready.
        playerTimeIs(0);
        playerTimeIs(0);
        playerTimeIs(0);
        playerTimeIs(458_711_597L);
        assertEquals(List.of(1.5f), player.requests);
        playerTimeIs(458_712_483L);
        assertEquals(List.of(1.5f, 1.5f), player.requests);
        assertEquals(1.0f, player.speed, 0);

        // Pausing and jitter are not a seek, and the speed is not forced at the live edge.
        playerTimeIs(458_712_483L);
        playerTimeIs(458_711_000L);
        playerTimeIs(458_712_600L);
        playerTimeIs(458_712_600L);
        assertEquals(List.of(1.5f, 1.5f), player.requests);

        // The stream is seeked back, where the player plays faster.
        player.refusesFasterSpeed = false;
        playerTimeIs(437_378_701L);
        playerTimeIs(437_378_701L);
        assertEquals(List.of(1.5f, 1.5f), player.requests);
        playerTimeIs(437_378_801L);
        assertEquals(List.of(1.5f, 1.5f, 1.5f), player.requests);
        assertEquals(1.5f, player.speed, 0);

        // It is set once after the stream was seeked back, not again.
        playerTimeIs(437_378_901L);
        playerTimeIs(300_000_000L);
        playerTimeIs(300_000_100L);
        assertEquals(3, player.requests.size());
    }

    @Test
    public void scrubbingFurtherBackSetsTheFasterSpeedOnceWhenTheStreamMovesForward() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer player = new NativePlayer();
        player.ready = true;
        openVideo("live-scrubbed-back", true, player);
        playerTimeIs(458_000_000L);
        playerTimeIs(458_000_100L);
        assertEquals(List.of(1.5f, 1.5f), player.requests);

        playerTimeIs(437_000_000L);
        playerTimeIs(430_000_000L);
        playerTimeIs(430_000_000L);
        assertEquals(List.of(1.5f, 1.5f), player.requests);
        playerTimeIs(430_000_100L);
        assertEquals(List.of(1.5f, 1.5f, 1.5f), player.requests);
    }

    @Test
    public void slowerLiveStreamSpeedIsNotSetAgainWhenTheStreamIsSeekedBack() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(0.75f);
        NativePlayer player = new NativePlayer();
        player.ready = true;
        openVideo("live-slower-seeked-back", true, player);
        playerTimeIs(458_000_000L);
        playerTimeIs(458_000_100L);

        playerTimeIs(437_000_000L);
        playerTimeIs(437_000_100L);
        assertEquals(List.of(0.75f, 0.75f), player.requests);
    }

    @Test
    public void seekedBackLiveStreamIsNotSetAfterAManualChoice() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer pickedAfterStart = new NativePlayer();
        pickedAfterStart.ready = true;
        openVideo("live-picked-after-start", true, pickedAfterStart);
        playerTimeIs(458_000_000L);
        playerTimeIs(458_000_100L);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(2.0f);
        playerTimeIs(437_000_000L);
        playerTimeIs(437_000_100L);
        assertEquals(List.of(1.5f, 1.5f), pickedAfterStart.requests);

        // The choice comes after the stream moved forward, before the queued speed is set.
        NativePlayer pickedWhileQueued = new NativePlayer();
        pickedWhileQueued.ready = true;
        openVideo("live-picked-while-seeked-back", true, pickedWhileQueued);
        playerTimeIs(458_000_000L);
        playerTimeIs(458_000_100L);
        playerTimeIs(437_000_000L);
        PlaybackSpeedPatch.videoTimeChanged(437_000_100L);
        PlaybackSpeedPatch.userSelectedPlaybackSpeed(2.0f);
        runQueuedWork();
        assertEquals(List.of(1.5f, 1.5f), pickedWhileQueued.requests);
    }

    @Test
    public void seekedBackLiveStreamSpeedDoesNotReachAnotherVideo() {
        Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.save(true);
        Settings.DEFAULT_PLAYBACK_SPEED.save(1.5f);
        NativePlayer liveStreamPlayer = new NativePlayer();
        liveStreamPlayer.ready = true;
        openVideo("live-before-switch", true, liveStreamPlayer);
        playerTimeIs(458_000_000L);
        playerTimeIs(458_000_100L);

        Settings.DEFAULT_PLAYBACK_SPEED.save(1.25f);
        NativePlayer videoPlayer = new NativePlayer();
        videoPlayer.ready = true;
        openVideo("video-after-seek", false, videoPlayer);
        playerTimeIs(437_000_000L);
        playerTimeIs(437_000_100L);
        assertEquals(List.of(1.5f, 1.5f), liveStreamPlayer.requests);
        assertEquals(List.of(1.25f), videoPlayer.requests);

        // Another live stream waits for its own time, and sets its own speed.
        Settings.DEFAULT_PLAYBACK_SPEED.save(2.0f);
        NativePlayer nextPlayer = new NativePlayer();
        nextPlayer.ready = true;
        openVideo("live-after-switch", true, nextPlayer);
        playerTimeIs(437_000_000L);
        playerTimeIs(437_000_100L);
        assertEquals(List.of(1.5f, 1.5f), liveStreamPlayer.requests);
        assertEquals(List.of(2.0f, 2.0f), nextPlayer.requests);
    }

    @Test
    public void newPlayerStillRearmsTheIndependentPitchDefault() {
        assertEquals(1.25f, PlaybackSpeedPatch.getPlaybackAudioPitchOverride(), 0);
        assertEquals(-2.0f, PlaybackSpeedPatch.getPlaybackAudioPitchOverride(), 0);
        PlaybackSpeedPatch.newPlayerStarted();
        assertEquals(1.25f, PlaybackSpeedPatch.getPlaybackAudioPitchOverride(), 0);
    }

    @Test
    public void chapterSkipAccountFlagsFollowThePreference() {
        assertTrue(PlayerPatch.enableDoubleTapChaptersConfig(false));
        assertFalse(PlayerPatch.disableDoubleTapChaptersFeatureFlag(true));
        assertTrue(PlayerPatch.disableDoubleTapChapters(true));

        Settings.DISABLE_CHAPTER_SKIP_DOUBLE_TAP.save(true);
        assertFalse(PlayerPatch.enableDoubleTapChaptersConfig(false));
        assertTrue(PlayerPatch.disableDoubleTapChaptersFeatureFlag(false));
        assertFalse(PlayerPatch.disableDoubleTapChapters(true));
    }

    @Test
    public void directionalDoubleTapSeekKeepsNativeDefaultsAndIndependentOverrides() {
        assertEquals(0, DoubleTapSeekPatch.getOverrideSeconds(1));
        assertEquals(0, DoubleTapSeekPatch.getOverrideSeconds(2));

        Settings.DOUBLE_TAP_SEEK_FORWARD.save(30);
        assertEquals(30, DoubleTapSeekPatch.getOverrideSeconds(1));
        assertEquals(0, DoubleTapSeekPatch.getOverrideSeconds(2));

        Settings.DOUBLE_TAP_SEEK_BACKWARD.save(5);
        Settings.DISABLE_CHAPTER_SKIP_DOUBLE_TAP.save(true);
        assertEquals(30, DoubleTapSeekPatch.getOverrideSeconds(1));
        assertEquals(-5, DoubleTapSeekPatch.getOverrideSeconds(2));
        assertEquals(0, DoubleTapSeekPatch.getOverrideSeconds(0));

        Settings.DOUBLE_TAP_SEEK_FORWARD.save(0);
        assertEquals(0, DoubleTapSeekPatch.getOverrideSeconds(1));
        assertEquals(-5, DoubleTapSeekPatch.getOverrideSeconds(2));

        Settings.DOUBLE_TAP_SEEK_FORWARD.save(Integer.MAX_VALUE);
        Settings.DOUBLE_TAP_SEEK_BACKWARD.save(-5);
        assertEquals(0, DoubleTapSeekPatch.getOverrideSeconds(1));
        assertEquals(0, DoubleTapSeekPatch.getOverrideSeconds(2));
    }

    @Test
    public void heldShortShowsAndUsesTheConfiguredSpeed() {
        assertEquals(3.0f, PlayerPatch.speedOverlayValue(2.0f), 0);
        assertEquals("3x", PlayerPatch.getShortsTapAndHoldText("2x"));
    }

    @Test
    public void disabledTimebarCompletesOnlyGestureEndWithTappingEnabled() {
        timeBar.setEnabled(false);
        assertTrue(completeScrub(MotionEvent.ACTION_UP));
        assertTrue(completeScrub(MotionEvent.ACTION_CANCEL));
        assertFalse(completeScrub(MotionEvent.ACTION_DOWN));
        assertFalse(completeScrub(MotionEvent.ACTION_MOVE));

        timeBar.setEnabled(true);
        assertFalse(completeScrub(MotionEvent.ACTION_UP));
        timeBar.setEnabled(false);
        Settings.ENABLE_SEEKBAR_TAPPING.save(false);
        assertFalse(completeScrub(MotionEvent.ACTION_UP));
    }

    @Test
    public void twoFingerTapDelaysZoomUntilMovementOrTimeout() throws Exception {
        var detector = new ScaleGestureDetector(timeBar.getContext(),
                new ScaleGestureDetector.SimpleOnScaleGestureListener());
        setField(SwipeControlsPatch.class, "zoomFirstPointerMoved", false);
        long now = detector.getEventTime();
        setField(SwipeControlsPatch.class, "zoomSecondPointerDownTime", now - 1);
        assertTrue(SwipeControlsPatch.disableZoomGestureBegin(detector));

        setField(SwipeControlsPatch.class, "zoomFirstPointerMoved", true);
        assertFalse(SwipeControlsPatch.disableZoomGestureBegin(detector));

        setField(SwipeControlsPatch.class, "zoomFirstPointerMoved", false);
        setField(SwipeControlsPatch.class, "zoomSecondPointerDownTime",
                now - ViewConfiguration.getDoubleTapTimeout());
        assertFalse(SwipeControlsPatch.disableZoomGestureBegin(detector));

        Settings.DISABLE_FULLSCREEN_ZOOM_GESTURE.save(true);
        assertTrue(SwipeControlsPatch.disableZoomGestureBegin(detector));
    }

    @Test
    public void newTouchClearsPreviousZoomTapState() throws Exception {
        setField(SwipeControlsPatch.class, "zoomFirstPointerMoved", true);
        setField(SwipeControlsPatch.class, "zoomSecondPointerDownTime", 5L);
        MotionEvent down = MotionEvent.obtain(10, 10, MotionEvent.ACTION_DOWN, 20, 30, 0);
        SwipeControlsPatch.onZoomTouchEvent(timeBar, down);
        down.recycle();

        var detector = new ScaleGestureDetector(timeBar.getContext(),
                new ScaleGestureDetector.SimpleOnScaleGestureListener());
        assertFalse(SwipeControlsPatch.disableZoomGestureBegin(detector));
    }

    /**
     * Opens a video the way the player does: the controller is created, both video information hooks
     * deliver the video, and then the speed menu is initialized. Opening the same video again
     * is the player reloading it.
     */
    private void openVideo(String videoId, boolean isLiveStream) {
        openVideo(videoId, isLiveStream, appliedSpeeds::add);
    }

    private void openVideo(String videoId, boolean isLiveStream, VideoInformation.PlaybackSpeedMenuInterface menu) {
        VideoInformation.setPlaybackSpeedMenu(menu);
        PlaybackSpeedPatch.newPlayerStarted();
        PlaybackSpeedPatch.newVideoStarted("", "", videoId, "", 1000, isLiveStream);
        PlaybackSpeedPatch.newVideoStarted("", "", videoId, "", 1000, isLiveStream);
        PlaybackSpeedPatch.setDefaultPlaybackSpeed(menu);
    }

    /**
     * The player reports the playback time, and runs what it queued on the main thread.
     */
    private void playerTimeIs(long time) {
        PlaybackSpeedPatch.videoTimeChanged(time);
        runQueuedWork();
    }

    private void runQueuedWork() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    /**
     * A player that loses a speed that is set before it is ready, as the one of YouTube does.
     * At the live edge of a live stream it can also refuse a speed that is faster than normal.
     */
    private static final class NativePlayer implements VideoInformation.PlaybackSpeedMenuInterface {
        final List<Float> requests = new ArrayList<>();
        boolean ready;
        boolean refusesFasterSpeed;
        float speed = 1.0f;

        @Override
        public void patch_setSpeed(float requestedSpeed) {
            requests.add(requestedSpeed);
            if (ready && !(refusesFasterSpeed && requestedSpeed > 1.0f)) {
                speed = requestedSpeed;
            }
        }
    }

    private float lastAppliedSpeed() {
        return appliedSpeeds.get(appliedSpeeds.size() - 1);
    }

    private boolean completeScrub(int action) {
        MotionEvent event = MotionEvent.obtain(10, 20, action, 0, 0, 0);
        boolean complete = PlayerPatch.shouldCompleteScrub(timeBar, event);
        event.recycle();
        return complete;
    }

    private static void setField(Class<?> owner, String name, Object value) throws Exception {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}

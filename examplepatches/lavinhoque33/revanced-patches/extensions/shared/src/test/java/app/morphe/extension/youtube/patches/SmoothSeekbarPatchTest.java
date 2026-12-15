/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.player.SmoothSeekbarPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.ShortsSeekbar;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.shared.VideoState;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 26,
        instrumentedPackages = "app.morphe.extension.youtube.patches.SmoothSeekbarPatchTest")
public class SmoothSeekbarPatchTest {
    // 1000 px for 100 s: 10 px per second, one px per 100 ms.
    private static final long DURATION = 100_000;
    private static final long UPDATE_TIME = 10_000;
    private static final int UPDATE_RIGHT = 100;
    private static final int REEL_TIME_BAR_ID = 4242;

    private static final class FakeSeekbar extends View implements SmoothSeekbarPatch.ProgressBar {
        final Rect bounds = new Rect(0, 0, 1000, 10);
        long duration = DURATION;
        long progressTime = UPDATE_TIME;
        boolean dragged;
        int thumbX = UPDATE_RIGHT;
        int delayedRedraws;

        FakeSeekbar(Context context) {
            super(context);
        }

        @Override
        public Rect patch_getProgressBarBounds() {
            return bounds;
        }

        @Override
        public long patch_getProgressDuration() {
            return duration;
        }

        @Override
        public long patch_getProgressTime() {
            return progressTime;
        }

        @Override
        public boolean patch_isThumbDragged() {
            return dragged;
        }

        @Override
        public int patch_getThumbX() {
            return thumbX;
        }

        @Override
        public boolean postDelayed(Runnable action, long delayMillis) {
            delayedRedraws++;
            return true;
        }
    }

    private static final class FakeClock implements SmoothSeekbarPatch.PlaybackClock {
        long time = UPDATE_TIME;

        @Override
        public long patch_getVideoTime() {
            return time;
        }
    }

    /** The media player of the Short in front, and one that is prepared for the next Short. */
    private static final Object SHORTS_PLAYER = new Object();
    private static final Object PRELOADED_PLAYER = new Object();

    private FakeSeekbar seekbar;
    private FakeClock clock;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.39.525";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        Settings.SMOOTH_SEEKBAR.save(true);
        ReflectionHelpers.setStaticField(VideoInformation.class, "videoIsLiveStream", false);
        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        VideoState.setFromString(VideoState.PAUSED.name());

        seekbar = new FakeSeekbar(RuntimeEnvironment.getApplication());
        clock = new FakeClock();
        SmoothSeekbarPatch.setPlayer(clock);
        ShortsSeekbar.setReelTimeBarIdForTesting(REEL_TIME_BAR_ID);
        setShortsPauseHookInstalled(false);
        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
    }

    @After
    public void tearDown() {
        Settings.SMOOTH_SEEKBAR.resetToDefault();
        ReflectionHelpers.setStaticField(VideoInformation.class, "videoIsLiveStream", false);
        ReflectionHelpers.setStaticField(VideoInformation.class, "videoId", "");
        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        VideoState.setFromString(VideoState.PAUSED.name());
        SmoothSeekbarPatch.setPlayer(null);
        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
        setShortsPauseHookInstalled(false);
        ShortsSeekbar.setReelTimeBarIdForTesting(0);
    }

    private static void setShortsPauseHookInstalled(boolean installed) {
        ReflectionHelpers.setStaticField(SmoothSeekbarPatch.class, "shortsPauseHookInstalled", installed);
    }

    /** Makes the seekbar the one of the Shorts timebar, as the player controller of a Short is not known. */
    private void useShortsTimeBar() {
        setShortsPauseHookInstalled(true);
        FrameLayout reelTimeBar = new FrameLayout(RuntimeEnvironment.getApplication());
        reelTimeBar.setId(REEL_TIME_BAR_ID);
        reelTimeBar.addView(seekbar);
        ShortsPlayerState.set(ShortsPlayerState.OPEN);
        ReflectionHelpers.setStaticField(VideoInformation.class, "videoId", "first-short");
        // A controller of another Short that is nowhere near the time of this one.
        clock.time = DURATION + 5_000;
    }

    /** A progress update that drew the played part at its time, as the app does. */
    private Rect update(int right) {
        Rect played = new Rect(0, 0, right, 10);
        SmoothSeekbarPatch.setPlayedRect(seekbar, played);
        return played;
    }

    private Rect updateShortsProgress(long time, int right) {
        seekbar.progressTime = time;
        seekbar.thumbX = right;
        return update(right);
    }

    private Rect confirmShortsPlayback(long time, int right) {
        updateShortsProgress(time - 1_000, right - 10);
        SystemClock.sleep(1_000);
        return updateShortsProgress(time, right);
    }

    private int draw(Rect played, int thumbX) {
        SmoothSeekbarPatch.onSeekbarDraw(seekbar);
        return SmoothSeekbarPatch.getThumbX(seekbar, thumbX);
    }

    @Test
    public void movesPlayedPartAndThumbWithPlaybackBetweenUpdates() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME + 500;

        assertEquals(UPDATE_RIGHT + 5, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT + 5, played.right);
    }

    @Test
    public void neverPassesTheEndOfTheSeekbar() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = DURATION + 500;

        draw(played, UPDATE_RIGHT);
        assertEquals(seekbar.bounds.right, played.right);
    }

    @Test
    public void changesNothingWhenSettingIsOff() {
        Settings.SMOOTH_SEEKBAR.save(false);
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME + 500;

        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void disablingRestoresTheNativeRectBeforeTheNextProgressUpdate() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME + 500;
        assertEquals(UPDATE_RIGHT + 5, draw(played, UPDATE_RIGHT));

        Settings.SMOOTH_SEEKBAR.save(false);
        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void keepsNativeDrawingWhileThumbIsDragged() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME + 500;
        seekbar.dragged = true;

        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void keepsUpdateMadeWhileDraggedAfterRelease() {
        seekbar.dragged = true;
        Rect played = update(UPDATE_RIGHT);
        seekbar.dragged = false;
        clock.time = UPDATE_TIME + 500;

        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void keepsThumbThatASeekMovedAwayFromTheUpdate() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME + 500;
        final int seekedThumbX = 640;

        assertEquals(seekedThumbX, draw(played, seekedThumbX));
    }

    @Test
    public void keepsPlayedPartThatIsNotAtItsTime() {
        // A played part that is scaled differently from the seekbar, such as a clipped range.
        Rect played = update(40);
        seekbar.thumbX = 40;
        clock.time = UPDATE_TIME + 500;

        assertEquals(40, draw(played, 40));
        assertEquals(40, played.right);
    }

    @Test
    public void keepsNativeDrawingForLiveStreamsAndShorts() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME + 500;

        ReflectionHelpers.setStaticField(VideoInformation.class, "videoIsLiveStream", true);
        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));

        ReflectionHelpers.setStaticField(VideoInformation.class, "videoIsLiveStream", false);
        ShortsPlayerState.set(ShortsPlayerState.OPEN);
        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void keepsNativeDrawingForAClockOfAnotherVideo() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = DURATION + 5_000;

        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void doesNotMoveBackwardsBeforeTheNextUpdate() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME - 5_000;

        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void redrawsOnlyWhilePlaying() {
        Rect played = update(UPDATE_RIGHT);
        clock.time = UPDATE_TIME + 500;

        draw(played, UPDATE_RIGHT);
        assertEquals(0, seekbar.delayedRedraws);

        VideoState.setFromString(VideoState.PLAYING.name());
        draw(played, UPDATE_RIGHT);
        assertEquals(1, seekbar.delayedRedraws);
    }

    @Test
    public void waitsForNativePlaybackEvenIfThePlayerReportsPlayingDuringLoad() {
        useShortsTimeBar();
        Rect initial = updateShortsProgress(0, 0);
        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
        SystemClock.sleep(600);

        assertEquals(0, draw(initial, 0));
        assertEquals(0, initial.right);
        assertEquals(0, seekbar.delayedRedraws);

        // Rebuilding the progress geometry at the same time is not playback.
        Rect repeated = updateShortsProgress(0, 0);
        SystemClock.sleep(200);
        assertEquals(0, draw(repeated, 0));

        Rect playing = updateShortsProgress(800, 8);
        SystemClock.sleep(500);
        assertEquals(13, draw(playing, 8));
        assertEquals(13, playing.right);
    }

    @Test
    public void doesNotTreatARestoredPositionOrDragAsPlayback() {
        useShortsTimeBar();
        updateShortsProgress(0, 0);
        SystemClock.sleep(1_000);

        Rect restored = updateShortsProgress(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(1_000);
        assertEquals(UPDATE_RIGHT, draw(restored, UPDATE_RIGHT));

        seekbar.dragged = true;
        Rect dragged = updateShortsProgress(UPDATE_TIME + 1_000, UPDATE_RIGHT + 10);
        seekbar.dragged = false;
        SystemClock.sleep(500);
        assertEquals(UPDATE_RIGHT + 10, draw(dragged, UPDATE_RIGHT + 10));

        Rect released = updateShortsProgress(UPDATE_TIME + 2_000, UPDATE_RIGHT + 20);
        SystemClock.sleep(500);
        assertEquals(UPDATE_RIGHT + 20, draw(released, UPDATE_RIGHT + 20));
        assertEquals(0, seekbar.delayedRedraws);
    }

    @Test
    public void movesShortsSeekbarWithTheWallClockBetweenUpdates() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(500);

        assertEquals(UPDATE_RIGHT + 5, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT + 5, played.right);
    }

    @Test
    public void stopsShortsSeekbarWhilePausedAndMovesOnWhenItPlaysAgain() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(500);
        draw(played, UPDATE_RIGHT);

        SmoothSeekbarPatch.onShortsPlayerPaused(SHORTS_PLAYER);
        SystemClock.sleep(3_000);
        assertEquals(UPDATE_RIGHT + 5, draw(played, UPDATE_RIGHT));

        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
        assertEquals(UPDATE_RIGHT + 5, draw(played, UPDATE_RIGHT));
        SystemClock.sleep(200);
        assertEquals(UPDATE_RIGHT + 7, draw(played, UPDATE_RIGHT));
    }

    @Test
    public void doesNotRedrawAPausedShortsSeekbar() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SmoothSeekbarPatch.onShortsPlayerPaused(SHORTS_PLAYER);
        SystemClock.sleep(500);

        draw(played, UPDATE_RIGHT);
        assertEquals(0, seekbar.delayedRedraws);

        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
        draw(played, UPDATE_RIGHT);
        assertEquals(1, seekbar.delayedRedraws);
    }

    @Test
    public void endsTheMoveOfShortsSeekbarWhenNativeProgressStalls() {
        useShortsTimeBar();
        confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);

        // A native redraw with the same position must not start another extrapolation window.
        SystemClock.sleep(900);
        Rect stalled = updateShortsProgress(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(900);

        draw(stalled, UPDATE_RIGHT);
        assertEquals(UPDATE_RIGHT + 17, stalled.right);
        assertEquals(0, seekbar.delayedRedraws);
    }

    @Test
    public void keepsNativeDrawingOfShortsWhenThePauseIsNotKnown() {
        useShortsTimeBar();
        setShortsPauseHookInstalled(false);
        Rect played = update(UPDATE_RIGHT);
        SystemClock.sleep(500);

        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void keepsNativeDrawingOfShortsAfterASeekMovedTheTime() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        seekbar.progressTime = UPDATE_TIME + 3_000;
        SystemClock.sleep(500);

        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, played.right);
    }

    @Test
    public void holdsCommittedShortsScrubUntilFreshProgressConfirmsPlayback() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(500);
        assertShortsPosition(played, UPDATE_RIGHT, UPDATE_RIGHT + 5);
        final int redrawsBeforeSeek = seekbar.delayedRedraws;

        // A short backward seek: the old time is close enough to look like progress from the target.
        final long target = UPDATE_TIME - 1_000;
        final int targetX = UPDATE_RIGHT - 10;
        SmoothSeekbarPatch.onShortsSeekCommitted(seekbar, target);
        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
        SystemClock.sleep(1_000);
        assertShortsPosition(played, UPDATE_RIGHT, targetX);

        Rect echo = updateShortsProgress(target, targetX);
        assertShortsPosition(echo, targetX, targetX);
        SystemClock.sleep(1_000);
        Rect stale = updateShortsProgress(UPDATE_TIME, UPDATE_RIGHT);
        assertShortsPosition(stale, UPDATE_RIGHT, targetX);
        SystemClock.sleep(1_000);
        echo = updateShortsProgress(target, targetX);
        assertShortsPosition(echo, targetX, targetX);

        SystemClock.sleep(4_000);
        Rect firstFresh = updateShortsProgress(target + 800, targetX + 8);
        assertShortsPosition(firstFresh, targetX + 8, targetX);
        assertEquals(redrawsBeforeSeek, seekbar.delayedRedraws);

        SystemClock.sleep(1_000);
        Rect confirmedFresh = updateShortsProgress(target + 1_800, targetX + 18);
        assertShortsPosition(confirmedFresh, targetX + 18, targetX + 18);
        SystemClock.sleep(500);
        assertShortsPosition(confirmedFresh, targetX + 18, targetX + 23);
    }

    @Test
    public void letsADragOverrideTheHoldAndDiscardsItOnVideoChange() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SmoothSeekbarPatch.onShortsSeekCommitted(seekbar, 20_000);
        assertShortsPosition(played, UPDATE_RIGHT, 200);

        seekbar.dragged = true;
        Rect dragged = updateShortsProgress(30_000, 300);
        assertShortsPosition(dragged, 300, 300);
        SmoothSeekbarPatch.onShortsSeekCommitted(seekbar, 31_000);
        seekbar.dragged = false;
        assertShortsPosition(dragged, 300, 310);

        ReflectionHelpers.setStaticField(VideoInformation.class, "videoId", "next-short");
        assertShortsPosition(dragged, 300, 300);
    }

    @Test
    public void waitsThroughAZeroResetButRecognizesPlaybackAfterASeekNearTheEndLoops() {
        useShortsTimeBar();
        confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SmoothSeekbarPatch.onShortsSeekCommitted(seekbar, 99_500);

        SystemClock.sleep(500);
        Rect zero = updateShortsProgress(0, 0);
        assertShortsPosition(zero, 0, 995);
        SystemClock.sleep(1_000);
        Rect first = updateShortsProgress(1_000, 10);
        assertShortsPosition(first, 10, 995);

        SystemClock.sleep(1_000);
        Rect second = updateShortsProgress(2_000, 20);
        SystemClock.sleep(500);
        assertShortsPosition(second, 20, 25);
    }

    private void assertShortsPosition(Rect played, int nativeThumb, int expected) {
        assertEquals(expected, draw(played, nativeThumb));
        assertEquals(expected, played.right);
    }

    @Test
    public void doesNotStepBackWhenAShortsUpdateComesLate() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(1_000);
        assertEquals(UPDATE_RIGHT + 10, draw(played, UPDATE_RIGHT));

        // The next update reports a time a little behind the wall clock.
        seekbar.progressTime = UPDATE_TIME + 950;
        seekbar.thumbX = UPDATE_RIGHT + 9;
        Rect next = update(UPDATE_RIGHT + 9);
        assertEquals(UPDATE_RIGHT + 10, draw(next, UPDATE_RIGHT + 9));
        assertEquals(UPDATE_RIGHT + 10, next.right);

        SystemClock.sleep(200);
        assertEquals(UPDATE_RIGHT + 11, draw(next, UPDATE_RIGHT + 9));
    }

    @Test
    public void restartsShortsSeekbarFromTheStartWhenTheShortLoops() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(99_000, 990);
        SystemClock.sleep(500);
        assertEquals(995, draw(played, 990));

        Rect looped = updateShortsProgress(0, 0);
        assertEquals(0, draw(looped, 0));
        SystemClock.sleep(1_000);
        Rect playingAgain = updateShortsProgress(1_000, 10);
        SystemClock.sleep(500);
        assertEquals(15, draw(playingAgain, 10));
    }

    @Test
    public void movesAShortThatPlaysDespiteALatePauseReport() {
        useShortsTimeBar();
        SmoothSeekbarPatch.onShortsPlayerPaused(SHORTS_PLAYER);
        update(UPDATE_RIGHT);
        SystemClock.sleep(1_000);
        seekbar.progressTime = UPDATE_TIME + 1_000;
        seekbar.thumbX = UPDATE_RIGHT + 10;
        Rect played = update(UPDATE_RIGHT + 10);
        SystemClock.sleep(500);

        assertEquals(UPDATE_RIGHT + 15, draw(played, UPDATE_RIGHT + 10));
    }

    @Test
    public void freezesAShortRightAtThePauseAndResumesWithoutJumpingBack() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(400);
        assertEquals(UPDATE_RIGHT + 4, draw(played, UPDATE_RIGHT));

        // The pause comes before the next report would, so the played part must not run on to the cap.
        final int redrawsBeforePause = seekbar.delayedRedraws;
        SmoothSeekbarPatch.onShortsPlayerPaused(SHORTS_PLAYER);
        SystemClock.sleep(4_000);
        assertEquals(UPDATE_RIGHT + 4, draw(played, UPDATE_RIGHT));
        assertEquals(redrawsBeforePause, seekbar.delayedRedraws);

        // The Short plays again, and its first report is a little behind where the bar stopped.
        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
        assertEquals(UPDATE_RIGHT + 4, draw(played, UPDATE_RIGHT));
        seekbar.progressTime = UPDATE_TIME + 250;
        seekbar.thumbX = UPDATE_RIGHT + 2;
        Rect resumed = update(UPDATE_RIGHT + 2);
        assertEquals(UPDATE_RIGHT + 4, draw(resumed, UPDATE_RIGHT + 2));
        assertEquals(UPDATE_RIGHT + 4, resumed.right);
    }

    @Test
    public void drawsTheTimeAShortWasSoughtToWhilePaused() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(400);
        draw(played, UPDATE_RIGHT);
        SmoothSeekbarPatch.onShortsPlayerPaused(SHORTS_PLAYER);

        seekbar.progressTime = UPDATE_TIME + 20_000;
        seekbar.thumbX = UPDATE_RIGHT + 200;
        Rect sought = update(UPDATE_RIGHT + 200);
        SystemClock.sleep(2_000);

        assertEquals(UPDATE_RIGHT + 200, draw(sought, UPDATE_RIGHT + 200));
        assertEquals(UPDATE_RIGHT + 200, sought.right);
    }

    @Test
    public void doesNotCarryPlaybackConfirmationToTheNextShortOnAReusedSeekbar() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(400);
        assertEquals(UPDATE_RIGHT + 4, draw(played, UPDATE_RIGHT));

        // The next player reports playing before the old player stops or the new progress arrives.
        ReflectionHelpers.setStaticField(VideoInformation.class, "videoId", "next-short");
        SmoothSeekbarPatch.onShortsPlayerPlaying(PRELOADED_PLAYER);
        assertEquals(UPDATE_RIGHT, draw(played, UPDATE_RIGHT));

        // The new Short initially reports a nonzero resume position.
        Rect next = updateShortsProgress(20_000, 200);
        SystemClock.sleep(1_000);
        assertEquals(200, draw(next, 200));

        Rect playing = updateShortsProgress(21_000, 210);
        SystemClock.sleep(500);
        assertEquals(215, draw(playing, 210));
    }

    @Test
    public void doesNotReusePlaybackConfirmationWhenTheSameShortReopens() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(500);
        assertEquals(UPDATE_RIGHT + 5, draw(played, UPDATE_RIGHT));

        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        ShortsPlayerState.set(ShortsPlayerState.OPEN);
        SmoothSeekbarPatch.onShortsPlayerPlaying(SHORTS_PLAYER);
        Rect reopened = update(UPDATE_RIGHT);
        SystemClock.sleep(500);

        assertEquals(UPDATE_RIGHT, draw(reopened, UPDATE_RIGHT));
        assertEquals(UPDATE_RIGHT, reopened.right);
    }

    @Test
    public void ignoresPauseCallbacksOfPlayersThatAreNotTheShortInFront() {
        useShortsTimeBar();
        Rect played = confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(400);
        draw(played, UPDATE_RIGHT);

        // A player that is prepared for the next Short pauses.
        SmoothSeekbarPatch.onShortsPlayerPaused(PRELOADED_PLAYER);
        SystemClock.sleep(500);
        assertEquals(UPDATE_RIGHT + 9, draw(played, UPDATE_RIGHT));

        // After the swipe the next Short plays, and the Short that was left stops late.
        SmoothSeekbarPatch.onShortsPlayerPlaying(PRELOADED_PLAYER);
        SmoothSeekbarPatch.onShortsPlayerPaused(SHORTS_PLAYER);
        SystemClock.sleep(500);
        assertEquals(UPDATE_RIGHT + 14, draw(played, UPDATE_RIGHT));

        SmoothSeekbarPatch.onShortsPlayerPaused(PRELOADED_PLAYER);
        SystemClock.sleep(500);
        assertEquals(UPDATE_RIGHT + 14, draw(played, UPDATE_RIGHT));
    }

    @Test
    public void keepsAShortPausedWhenOnlyAResumeUpdateComes() {
        useShortsTimeBar();
        confirmShortsPlayback(UPDATE_TIME, UPDATE_RIGHT);
        SystemClock.sleep(500);
        SmoothSeekbarPatch.onShortsPlayerPaused(SHORTS_PLAYER);
        SystemClock.sleep(12_000);

        // The update of the resume reports the time the Short paused at.
        seekbar.progressTime = UPDATE_TIME + 500;
        seekbar.thumbX = UPDATE_RIGHT + 5;
        Rect played = update(UPDATE_RIGHT + 5);
        SystemClock.sleep(500);

        assertEquals(UPDATE_RIGHT + 5, draw(played, UPDATE_RIGHT + 5));
    }
}

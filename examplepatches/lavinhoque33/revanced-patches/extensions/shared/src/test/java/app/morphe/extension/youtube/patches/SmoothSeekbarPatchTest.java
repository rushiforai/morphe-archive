/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Rect;
import android.view.View;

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
    }

    @After
    public void tearDown() {
        Settings.SMOOTH_SEEKBAR.resetToDefault();
        ReflectionHelpers.setStaticField(VideoInformation.class, "videoIsLiveStream", false);
        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        VideoState.setFromString(VideoState.PAUSED.name());
        SmoothSeekbarPatch.setPlayer(null);
    }

    /** A progress update that drew the played part at its time, as the app does. */
    private Rect update(int right) {
        Rect played = new Rect(0, 0, right, 10);
        SmoothSeekbarPatch.setPlayedRect(seekbar, played);
        return played;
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
}

/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */

package app.morphe.extension.youtube.swipecontrols.controller.gesture.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.pm.PackageInfo;

import java.util.ArrayList;
import java.util.List;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.video.PlaybackSpeedValues;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.swipecontrols.misc.SwipeControlsOverlay;

/**
 * The speed swipe takes one 0.05 step for every unit of distance, on the watch player and on Shorts alike.
 * A step reads the speed back from {@link VideoInformation}, so a long swipe only keeps advancing if the
 * speed that was just applied is reported there before the next step.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class VolumeAndBrightnessScrollerSpeedTest {
    private static final float SPEED_DISTANCE_DP = 10f;
    private static final float DELTA = 1e-6f;

    /** One speed step, in pixels. */
    private int unit;

    private final List<Integer> reportedSteps = new ArrayList<>();
    private int speedChangeListenerRuns;
    private final Runnable speedChangeListener = () -> speedChangeListenerRuns++;

    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.getApplication();
        PackageInfo appInfo = new PackageInfo();
        appInfo.packageName = application.getPackageName();
        appInfo.applicationInfo = application.getApplicationInfo();
        appInfo.versionName = "21.45.90";
        Shadows.shadowOf(application.getPackageManager()).installPackage(appInfo);
        Utils.setContext(application);

        unit = Utils.dipToPixels(SPEED_DISTANCE_DP);
        VideoInformation.setPlaybackSpeed(1f);
        VideoInformation.addOnPlaybackSpeedChangeListener(speedChangeListener);
    }

    @After
    public void tearDown() {
        VideoInformation.removeOnPlaybackSpeedChangeListener(speedChangeListener);
        VideoInformation.setPlaybackSpeed(1f);
    }

    private VolumeAndBrightnessScrollerImpl scrollerReporting(Function1<Integer, Unit> adjustSpeed) {
        return new VolumeAndBrightnessScrollerImpl(
                null, null, new SilentOverlay(),
                10f, 10f, SPEED_DISTANCE_DP, 10f, 5,
                adjustSpeed, delta -> Unit.INSTANCE, null);
    }

    private VolumeAndBrightnessScrollerImpl scrollerRecordingSteps() {
        return scrollerReporting(steps -> {
            reportedSteps.add(steps);
            return Unit.INSTANCE;
        });
    }

    /** The accounting the speed swipe relies on: apply the step, then report the speed it reached. */
    private VolumeAndBrightnessScrollerImpl scrollerApplyingSteps() {
        return scrollerReporting(steps -> {
            float speed = PlaybackSpeedValues.adjustBySwipe(VideoInformation.getPlaybackSpeed(), steps);
            VideoInformation.setPlaybackSpeed(speed);
            return Unit.INSTANCE;
        });
    }

    @Test
    public void everyCrossedUnitIsAStepOfItsOwn() {
        VolumeAndBrightnessScrollerImpl scroller = scrollerRecordingSteps();

        scroller.scrollSpeed(3.5 * unit);
        assertEquals(List.of(1, 1, 1), reportedSteps);

        scroller.scrollSpeed(0.5 * unit);
        assertEquals(List.of(1, 1, 1, 1), reportedSteps);
    }

    @Test
    public void aScrollShorterThanOneStepWaitsForTheStepToComplete() {
        VolumeAndBrightnessScrollerImpl scroller = scrollerRecordingSteps();

        scroller.scrollSpeed(0.4 * unit);
        scroller.scrollSpeed(0.4 * unit);
        assertTrue(reportedSteps.isEmpty());

        scroller.scrollSpeed(0.4 * unit);
        assertEquals(List.of(1), reportedSteps);
    }

    @Test
    public void scrollingTheOtherWayStepsDownFromTheDistanceLeftOver() {
        VolumeAndBrightnessScrollerImpl scroller = scrollerRecordingSteps();

        scroller.scrollSpeed(1.5 * unit);
        scroller.scrollSpeed(-2.5 * unit);

        assertEquals(List.of(1, -1, -1), reportedSteps);
    }

    @Test
    public void resettingTheScrollerForgetsThePartOfAStep() {
        VolumeAndBrightnessScrollerImpl scroller = scrollerRecordingSteps();

        scroller.scrollSpeed(0.9 * unit);
        scroller.resetScroller();
        scroller.scrollSpeed(0.9 * unit);

        assertTrue(reportedSteps.isEmpty());
    }

    @Test
    public void aLongSwipeAndTheOneRightAfterItKeepAdvancingFromTheSpeedJustReached() {
        VolumeAndBrightnessScrollerImpl scroller = scrollerApplyingSteps();

        scroller.scrollSpeed(19 * unit);
        assertEquals(1.95f, VideoInformation.getPlaybackSpeed(), DELTA);

        // No waiting in between: the next gesture starts from the speed the last one reached.
        scroller.scrollSpeed(-4 * unit);
        assertEquals(1.75f, VideoInformation.getPlaybackSpeed(), DELTA);

        // One listener run for each speed that was reached, none for a step that changed nothing.
        assertEquals(23, speedChangeListenerRuns);
    }

    @Test
    public void theSpeedStaysWithinTheLimitsOfTheWatchPlayer() {
        VolumeAndBrightnessScrollerImpl scroller = scrollerApplyingSteps();

        scroller.scrollSpeed(300 * unit);
        assertEquals(8f, VideoInformation.getPlaybackSpeed(), DELTA);

        scroller.scrollSpeed(-300 * unit);
        assertEquals(0.05f, VideoInformation.getPlaybackSpeed(), DELTA);
    }

    @Test
    public void reportingTheSpeedAgainAfterTheOverrideDoesNotRunTheListenersTwice() {
        VideoInformation.overridePlaybackSpeed(1.5f);
        VideoInformation.setPlaybackSpeed(1.5f);

        assertEquals(1.5f, VideoInformation.getPlaybackSpeed(), DELTA);
        assertEquals(1, speedChangeListenerRuns);
    }

    private static final class SilentOverlay implements SwipeControlsOverlay {
        @Override
        public void onVolumeChanged(int newVolume, int maximumVolume, int boostStep) {
        }

        @Override
        public void onBrightnessChanged(double brightness) {
        }

        @Override
        public void onSpeedChanged(float speed) {
        }

        @Override
        public void onSeekChanged(int seekAmount) {
        }

        @Override
        public void onEnterSwipeSession() {
        }
    }
}

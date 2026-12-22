/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.settings.BaseSettings;
import app.hushgram.extension.shared.settings.PauseForTests;

/**
 * Hold and slide on feed videos: a held press on the playing video is taken, a sideways slide moves
 * the video with the finger and plays it from there, and anything else is left to Instagram.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FeedHoldSeekTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    private ActivityController<Activity> controller;
    private Activity activity;
    private FrameLayout video;
    private final Object player = new Object();
    private final Stand stand = new Stand();
    private float left;
    private float top;

    private static final class Stand implements FeedSeekBar.Player {
        final List<String> calls = new ArrayList<>();
        View showing;

        @Override public View view(Object of) {
            return showing;
        }

        @Override public boolean seekTo(Object of, int positionMs) {
            calls.add("seek " + positionMs);
            return true;
        }

        @Override public boolean pause(Object of) {
            calls.add("pause");
            return true;
        }

        @Override public boolean play(Object of) {
            calls.add("play");
            return true;
        }
    }

    @Before
    public void prepare() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        FeedSeekBar.resetForTests();
        FeedHoldSeek.resetForTests();
        FeedSeekBar.playerForTests(stand);
        FrameLayout feed = new FrameLayout(activity);
        video = new FrameLayout(activity);
        View cover = new View(activity);
        video.addView(cover, new FrameLayout.LayoutParams(600, 400));
        feed.addView(video, new FrameLayout.LayoutParams(600, 400));
        activity.setContentView(feed, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        stand.showing = cover;
        shadowOf(Looper.getMainLooper()).idle();
        int[] at = new int[2];
        video.getLocationOnScreen(at);
        left = at[0];
        top = at[1];
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        Settings.FEED_HOLD_SLIDE_SEEK.save(true);
        FeedHoldSeek.hooksForTests = true;
    }

    @After
    public void restore() {
        Settings.FEED_HOLD_SLIDE_SEEK.resetToDefault();
        FeedHoldSeek.resetForTests();
        FeedSeekBar.resetForTests();
        controller.pause().stop().destroy();
    }

    private MotionEvent event(int action, float x, float y) {
        long now = SystemClock.uptimeMillis();
        return MotionEvent.obtain(now, now, action, left + x, top + y, 0);
    }

    private boolean touch(int action, float x, float y) {
        return FeedHoldSeek.touch(activity, event(action, x, y));
    }

    @Test
    public void aHeldFingerSlidingRightMovesTheVideoAheadAndPlaysOn() {
        FeedHoldSeek.fed(player, 20_000, 120_000);
        assertFalse("a touch going down is Instagram's", touch(MotionEvent.ACTION_DOWN, 300, 200));
        assertTrue("the hold on the playing video is taken", FeedHoldSeek.pressed());
        assertTrue(touch(MotionEvent.ACTION_MOVE, 450, 205));
        assertEquals(FeedHoldSeek.SLIDING, FeedHoldSeek.stateForTests());
        assertTrue(touch(MotionEvent.ACTION_UP, 600, 205));
        // 150 px of a 600 px video, whose width is a minute.
        assertEquals("pause", stand.calls.get(0));
        assertEquals(Arrays.asList("seek 35000", "play"), stand.calls.subList(stand.calls.size() - 2, stand.calls.size()));
    }

    @Test
    public void slidingLeftGoesBackButNotPastTheStart() {
        FeedHoldSeek.fed(player, 5_000, 30_000);
        touch(MotionEvent.ACTION_DOWN, 300, 200);
        assertTrue(FeedHoldSeek.pressed());
        touch(MotionEvent.ACTION_MOVE, 200, 200);
        touch(MotionEvent.ACTION_UP, 0, 200);
        assertTrue(stand.calls.toString(), stand.calls.contains("seek 0"));
    }

    @Test
    public void aHoldLetGoWithoutSlidingDoesNothingButKeepsTheLiftFromTheViews() {
        FeedHoldSeek.fed(player, 5_000, 30_000);
        touch(MotionEvent.ACTION_DOWN, 300, 200);
        assertTrue(FeedHoldSeek.pressed());
        assertTrue("the lift of a taken press isn't a tap", touch(MotionEvent.ACTION_UP, 300, 200));
        assertEquals(new ArrayList<>(), stand.calls);
    }

    @Test
    public void aTouchOffTheVideoOrWithTheSwitchOffIsLeftAlone() {
        FeedHoldSeek.fed(player, 5_000, 30_000);
        touch(MotionEvent.ACTION_DOWN, 300, 500);
        assertFalse("below the video", FeedHoldSeek.pressed());

        Settings.FEED_HOLD_SLIDE_SEEK.save(false);
        touch(MotionEvent.ACTION_DOWN, 300, 200);
        assertFalse("the switch off", FeedHoldSeek.pressed());
    }

    @Test
    public void aMoveUpAfterTheHoldStaysInstagrams() {
        FeedHoldSeek.fed(player, 5_000, 30_000);
        touch(MotionEvent.ACTION_DOWN, 300, 200);
        assertTrue(FeedHoldSeek.pressed());
        assertFalse(touch(MotionEvent.ACTION_MOVE, 310, 100));
        assertEquals(new ArrayList<>(), stand.calls);
    }

    @Test
    public void theSlideIsAMinuteAcrossOrTheVideosLength() {
        assertEquals(30_000, FeedHoldSeek.target(0, 300, 600, 120_000));
        assertEquals(5_000, FeedHoldSeek.target(0, 300, 600, 10_000));
        assertEquals(9_999, FeedHoldSeek.target(8_000, 600, 600, 10_000));
        assertEquals("1:05 / 2:00\n-12s", FeedHoldSeek.text(65_000, -12_400, 120_000));
    }

    @Test
    public void aVideoWithNoPictureStripFollowsTheFingerWhileItSlides() {
        FeedHoldSeek.fed(player, 20_000, 120_000);
        touch(MotionEvent.ACTION_DOWN, 300, 200);
        assertTrue(FeedHoldSeek.pressed());
        touch(MotionEvent.ACTION_MOVE, 330, 200);
        touch(MotionEvent.ACTION_MOVE, 360, 200);
        assertEquals("the first move seeks at once", Arrays.asList("pause", "seek 23000"), stand.calls);
        touch(MotionEvent.ACTION_MOVE, 390, 200);
        assertEquals("the next waits", 2, stand.calls.size());
        shadowOf(Looper.getMainLooper()).idleFor(FeedHoldSeek.FOLLOW_MS, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals("then goes to where the finger is", "seek 26000", stand.calls.get(2));
        touch(MotionEvent.ACTION_UP, 390, 200);
        assertEquals("the lift seeks nowhere new and plays", "play", stand.calls.get(stand.calls.size() - 1));
        assertEquals(4, stand.calls.size());
    }
}

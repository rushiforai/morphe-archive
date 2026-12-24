package app.morphe.extension.instagram.patches.reels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.SeekBar;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35}, manifest = Config.NONE)
public class ReelSeekTouchTest {
    private Context context;
    private boolean prevSeekStatus;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        Utils.setContext(context);
        ReelSeekTouch.tabBarId = 0x7f0a9999;
        prevSeekStatus = SettingsStatus.reelSeekBar;
    }

    @After
    public void tearDown() {
        SharedPref.setStringPref(Settings.REEL_SEEK_BAR_OFFSET_DP.key, Settings.REEL_SEEK_BAR_OFFSET_DP.defaultValue);
        SharedPref.setStringPref(Settings.REEL_SEEK_BAR_TOUCH_HEIGHT.key, Settings.REEL_SEEK_BAR_TOUCH_HEIGHT.defaultValue);
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR.key, Settings.REEL_SEEK_BAR.defaultValue);
        SettingsStatus.reelSeekBar = prevSeekStatus;
    }

    @Test
    public void tapOverVisibleButtonPassesThroughInsteadOfScrubbing() {
        FrameLayout parent = new FrameLayout(context);
        View button = new View(context);
        button.setClickable(true);
        button.setEnabled(true);
        button.setVisibility(View.VISIBLE);
        button.setAlpha(1f);

        View strip = new View(context);
        parent.addView(button, new FrameLayout.LayoutParams(40, 40));
        parent.addView(strip, new FrameLayout.LayoutParams(400, 100));

        parent.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY));
        parent.layout(0, 0, 400, 200);
        button.layout(20, 20, 60, 60);
        strip.layout(0, 0, 400, 100);

        final boolean[] touched = {false};
        ReelSeekTouch.listen(strip, (v, event) -> {
            touched[0] = true;
            return true;
        });

        MotionEvent downOnButton = MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 30f, 30f, 0);
        assertSame(button, ReelSeekTouch.buttonAt(strip, 30f, 30f));
        assertFalse(strip.dispatchTouchEvent(downOnButton));
        assertFalse(touched[0]);
        downOnButton.recycle();

        MotionEvent downEmpty = MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 200f, 30f, 0);
        assertTrue(strip.dispatchTouchEvent(downEmpty));
        assertTrue(touched[0]);
        downEmpty.recycle();

        assertFalse(new SeekBar(context) == null);
    }

    @Test
    public void verticalSwipeReleasesScrubberToParentPager() {
        FrameLayout parent = new FrameLayout(context);
        View strip = new View(context);
        parent.addView(strip, new FrameLayout.LayoutParams(400, 120));
        parent.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY));
        parent.layout(0, 0, 400, 400);
        strip.layout(0, 280, 400, 400);

        final int[] lastAction = {-1};
        ReelSeekTouch.listen(strip, (v, event) -> {
            lastAction[0] = event.getActionMasked();
            return true;
        });

        MotionEvent down = MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, 200f, 80f, 0);
        assertTrue(strip.dispatchTouchEvent(down));
        assertEquals(MotionEvent.ACTION_DOWN, lastAction[0]);
        down.recycle();

        MotionEvent verticalMove = MotionEvent.obtain(0, 16, MotionEvent.ACTION_MOVE, 202f, 20f, 0);
        assertFalse(strip.dispatchTouchEvent(verticalMove));
        assertEquals(MotionEvent.ACTION_CANCEL, lastAction[0]);
        verticalMove.recycle();
    }

    @Test
    public void stripPlacementAppliesOffsetAndTouchHeight() {
        SettingsStatus.reelSeekBar = true;
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR.key, true);
        SharedPref.setStringPref(Settings.REEL_SEEK_BAR_OFFSET_DP.key, "8");
        SharedPref.setStringPref(Settings.REEL_SEEK_BAR_TOUCH_HEIGHT.key, "72");

        context.getResources().getDisplayMetrics().density = 2f;
        FrameLayout parent = new FrameLayout(context);
        View strip = new View(context);
        parent.addView(strip, new FrameLayout.LayoutParams(400, 80, android.view.Gravity.BOTTOM));
        parent.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY));
        parent.layout(0, 0, 400, 400);

        ReelSeekTouch.listen(strip, (v, e) -> true);
        // 72dp * 2 = 144px height; +8dp offset = -16px translationY (anchored bottom).
        assertEquals(144, strip.getLayoutParams().height);
        assertTrue(Math.abs(strip.getTranslationY() - (-16f)) < 0.5f);
    }
}

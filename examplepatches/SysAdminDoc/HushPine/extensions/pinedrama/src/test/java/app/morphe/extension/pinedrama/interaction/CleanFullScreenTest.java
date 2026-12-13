package app.morphe.extension.pinedrama.interaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.time.Duration;

/**
 * Issue #15: with the switch on, the full screen viewer shows no countdown and no title over a new
 * episode, and clear display keeps its bottom bar and Android's bars out of sight until a tap.
 * With it off, every answer is PineDrama's own.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class CleanFullScreenTest {
    private static final int HIDDEN_FLAGS = View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> controller;
    private Activity activity;
    /** Where PineDrama puts the bar while clear display is on. */
    private FrameLayout container;
    private View bar;

    @Before public void page() {
        CleanFullScreen.resetForTests();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        FrameLayout page = new FrameLayout(activity);
        container = new FrameLayout(activity);
        page.addView(container, new FrameLayout.LayoutParams(1080, 150));
        activity.setContentView(page, new ViewGroup.LayoutParams(1080, 1900));
        bar = new View(activity);
        idle();
    }

    @After public void reset() {
        Settings.CLEAN_FULL_SCREEN.resetToDefault();
        CleanFullScreen.resetForTests();
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static void idleFor(long millis) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

    /** PineDrama builds the bar once, then adds it to the page each time clear display starts. */
    private void startClearDisplay() {
        container.addView(bar, new FrameLayout.LayoutParams(1080, 150));
        idle();
    }

    private void endClearDisplay() {
        container.removeAllViews();
        idle();
    }

    private void frame() {
        bar.getViewTreeObserver().dispatchOnPreDraw();
    }

    /** Somewhere on the video, well away from the bar's place. */
    private void tapVideo() {
        int[] at = new int[2];
        container.getLocationOnScreen(at);
        tap(at[0] + container.getWidth() / 2f, at[1] + container.getHeight() + 200);
    }

    private void tapBar() {
        int[] at = new int[2];
        bar.getLocationOnScreen(at);
        tap(at[0] + bar.getWidth() / 2f, at[1] + bar.getHeight() / 2f);
    }

    /** The page loses the window's focus to another screen and gets it back. */
    private void leaveAndComeBack() {
        controller.windowFocusChanged(false);
        controller.windowFocusChanged(true);
        idle();
    }

    private void tap(float x, float y) {
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, x, y, 0);
        activity.getWindow().getCallback().dispatchTouchEvent(down);
        activity.getWindow().getCallback().dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
    }

    private int systemUi() {
        return activity.getWindow().getDecorView().getSystemUiVisibility();
    }

    @Test public void theSwitchAnswersForTheFullScreenViewer() {
        assertFalse("off by default, so the countdown stays", CleanFullScreen.hideCountdown());
        assertTrue("off by default, so PineDrama's yes stands", CleanFullScreen.titleOverNewEpisode(1));
        assertFalse("PineDrama's no stands either way", CleanFullScreen.titleOverNewEpisode(0));

        Settings.CLEAN_FULL_SCREEN.save(true);
        assertTrue(CleanFullScreen.hideCountdown());
        assertFalse("no title over a new episode", CleanFullScreen.titleOverNewEpisode(1));
        assertFalse(CleanFullScreen.titleOverNewEpisode(0));
    }

    @Test public void withTheSwitchOffClearDisplayIsPineDramas() {
        Object callback = activity.getWindow().getCallback();
        int before = systemUi();
        CleanFullScreen.clearBar(bar);
        startClearDisplay();
        frame();
        assertEquals("the bar shows as PineDrama built it", View.VISIBLE, bar.getVisibility());
        assertEquals("Android's bars are left alone", before, systemUi());
        assertSame("nothing watches the window's taps", callback, activity.getWindow().getCallback());
    }

    @Test public void theBarStaysHiddenInClearDisplayUntilATap() {
        Settings.CLEAN_FULL_SCREEN.save(true);
        CleanFullScreen.clearBar(bar);
        assertEquals("nothing changes before clear display starts", View.VISIBLE, bar.getVisibility());

        startClearDisplay();
        assertEquals("hidden as clear display starts", View.INVISIBLE, bar.getVisibility());

        // PineDrama shows its bar again every time it refreshes it.
        bar.setVisibility(View.VISIBLE);
        frame();
        assertEquals("hidden again before the frame draws", View.INVISIBLE, bar.getVisibility());

        tapVideo();
        frame();
        assertEquals("a tap on the video brings it back", View.VISIBLE, bar.getVisibility());
        idleFor(CleanFullScreen.REVEAL_MILLIS - 100);
        frame();
        assertEquals("and it stays for a few seconds", View.VISIBLE, bar.getVisibility());
        idleFor(200);
        assertEquals("then goes again", View.INVISIBLE, bar.getVisibility());
    }

    @Test public void aSecondTapAwayFromTheBarSendsItBack() {
        Settings.CLEAN_FULL_SCREEN.save(true);
        CleanFullScreen.clearBar(bar);
        startClearDisplay();
        assertTrue("the bar has a place on the page", bar.getWidth() > 0 && bar.getHeight() > 0);
        tapVideo();
        assertEquals(View.VISIBLE, bar.getVisibility());

        // On the bar itself: its buttons are being used, so it stays and its time starts over.
        idleFor(CleanFullScreen.REVEAL_MILLIS - 500);
        tapBar();
        idleFor(CleanFullScreen.REVEAL_MILLIS - 500);
        assertEquals("a tap on the bar keeps it out", View.VISIBLE, bar.getVisibility());

        tapVideo();
        assertEquals("a tap on the video sends it back", View.INVISIBLE, bar.getVisibility());
        idleFor(CleanFullScreen.REVEAL_MILLIS * 2);
        assertEquals(View.INVISIBLE, bar.getVisibility());
    }

    @Test public void aSwipeIsNotATap() {
        Settings.CLEAN_FULL_SCREEN.save(true);
        CleanFullScreen.clearBar(bar);
        startClearDisplay();
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 540, 1200, 0);
        MotionEvent move = MotionEvent.obtain(now, now + 30, MotionEvent.ACTION_MOVE, 540, 700, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, 540, 700, 0);
        activity.getWindow().getCallback().dispatchTouchEvent(down);
        activity.getWindow().getCallback().dispatchTouchEvent(move);
        activity.getWindow().getCallback().dispatchTouchEvent(up);
        down.recycle();
        move.recycle();
        up.recycle();
        assertEquals("swiping to the next video leaves the bar hidden", View.INVISIBLE, bar.getVisibility());
    }

    @Test public void leavingClearDisplayPutsEverythingBack() {
        int before = systemUi();
        Settings.CLEAN_FULL_SCREEN.save(true);
        CleanFullScreen.clearBar(bar);
        startClearDisplay();
        assertEquals("Android's status and navigation bars hide with it", HIDDEN_FLAGS, systemUi() & HIDDEN_FLAGS);

        endClearDisplay();
        assertEquals("the bar is PineDrama's again", View.VISIBLE, bar.getVisibility());
        assertEquals("Android's bars are back as they were", before, systemUi());
        tapVideo();
        idleFor(CleanFullScreen.REVEAL_MILLIS * 2);
        assertEquals("and a tap outside clear display changes nothing", View.VISIBLE, bar.getVisibility());

        // The same bar goes back in the next time clear display starts.
        startClearDisplay();
        assertEquals(View.INVISIBLE, bar.getVisibility());
        assertEquals(HIDDEN_FLAGS, systemUi() & HIDDEN_FLAGS);
    }

    @Test public void aBarPineDramaHidItselfStaysGone() {
        Settings.CLEAN_FULL_SCREEN.save(true);
        CleanFullScreen.clearBar(bar);
        startClearDisplay();
        // A photo post: PineDrama takes its bar away altogether.
        bar.setVisibility(View.GONE);
        frame();
        tapVideo();
        assertEquals("a tap doesn't bring back what PineDrama removed", View.GONE, bar.getVisibility());
        endClearDisplay();
        assertEquals(View.GONE, bar.getVisibility());
    }

    @Test public void turningTheSwitchOffInSettingsEndsItWhenThePageComesBack() {
        int before = systemUi();
        Settings.CLEAN_FULL_SCREEN.save(true);
        CleanFullScreen.clearBar(bar);
        startClearDisplay();
        assertEquals(View.INVISIBLE, bar.getVisibility());

        Settings.CLEAN_FULL_SCREEN.save(false);
        leaveAndComeBack();
        assertEquals("the bar shows again", View.VISIBLE, bar.getVisibility());
        assertEquals(before, systemUi());

        Settings.CLEAN_FULL_SCREEN.save(true);
        leaveAndComeBack();
        assertEquals("and turning it on takes effect the same way", View.INVISIBLE, bar.getVisibility());
    }

    @Config(sdk = 30)
    @Test public void onAndroid11AndUpTheBarsHideThroughTheInsetsController() {
        View decor = activity.getWindow().getDecorView();
        assertTrue("the status bar shows to begin with",
                decor.getRootWindowInsets().isVisible(WindowInsets.Type.statusBars()));
        Settings.CLEAN_FULL_SCREEN.save(true);
        CleanFullScreen.clearBar(bar);
        startClearDisplay();
        assertFalse("the status bar hides with clear display",
                decor.getRootWindowInsets().isVisible(WindowInsets.Type.statusBars()));
        assertFalse("and so does the navigation bar",
                decor.getRootWindowInsets().isVisible(WindowInsets.Type.navigationBars()));

        endClearDisplay();
        assertTrue("both come back when clear display ends",
                decor.getRootWindowInsets().isVisible(WindowInsets.Type.statusBars())
                        && decor.getRootWindowInsets().isVisible(WindowInsets.Type.navigationBars()));
    }
}

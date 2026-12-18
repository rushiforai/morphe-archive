package app.morphe.extension.instagram.patches.reels;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.SystemClock;
import android.view.MotionEvent;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

import java.time.Duration;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class ReelsNoLongPressMenuTest {
    private boolean prevStatus;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        prevStatus = SettingsStatus.reelNoLongPressMenu;
        SettingsStatus.reelNoLongPressMenu = true;
        SharedPref.setBooleanPref(Settings.REEL_NO_LONG_PRESS_MENU.key, Settings.REEL_NO_LONG_PRESS_MENU.defaultValue);
        ReelsNoLongPressMenu.forget();
    }

    @After
    public void tearDown() {
        ReelsNoLongPressMenu.forget();
        SharedPref.setBooleanPref(Settings.REEL_NO_LONG_PRESS_MENU.key, Settings.REEL_NO_LONG_PRESS_MENU.defaultValue);
        SettingsStatus.reelNoLongPressMenu = prevStatus;
    }

    @Test
    public void keepsSheetShutOnlyWhenEnabledAndTriggeredByRecentLongPress() {
        Object presenter = new Object();
        long down = SystemClock.uptimeMillis();
        MotionEvent press = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, 150f, 300f, 0);
        try {
            // Disabled by default: never suppresses.
            ReelsNoLongPressMenu.onReelTouch(press);
            ReelsNoLongPressMenu.onLongPress(new Object(), press);
            assertTrue(ReelsNoLongPressMenu.pressing());
            assertFalse(ReelsNoLongPressMenu.shouldSuppressMenu(presenter));

            // Enabled: suppresses the sheet opened by the hold.
            SharedPref.setBooleanPref(Settings.REEL_NO_LONG_PRESS_MENU.key, true);
            assertTrue(ReelsNoLongPressMenu.shouldSuppressMenu(presenter));

            // Newer finger down (e.g. tapping the 3-dot menu) invalidates the earlier long press.
            ShadowSystemClock.advanceBy(Duration.ofMillis(10));
            long next = SystemClock.uptimeMillis();
            MotionEvent tap = MotionEvent.obtain(next, next, MotionEvent.ACTION_DOWN, 200f, 400f, 0);
            try {
                ReelsNoLongPressMenu.onReelTouch(tap);
            } finally {
                tap.recycle();
            }
            assertFalse(ReelsNoLongPressMenu.pressing());
            assertFalse(ReelsNoLongPressMenu.shouldSuppressMenu(presenter));

            // Long press outside the 1000ms window does not suppress later sheets.
            ReelsNoLongPressMenu.onLongPress(new Object(), press);
            assertTrue(ReelsNoLongPressMenu.pressing());
            ShadowSystemClock.advanceBy(Duration.ofMillis(ReelsNoLongPressMenu.SHEET_FOLLOWS_MS + 1));
            assertFalse(ReelsNoLongPressMenu.pressing());
            assertFalse(ReelsNoLongPressMenu.shouldSuppressMenu(presenter));
        } finally {
            press.recycle();
        }
    }
}

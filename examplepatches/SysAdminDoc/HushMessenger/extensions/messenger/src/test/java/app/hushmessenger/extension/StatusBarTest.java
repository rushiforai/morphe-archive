package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Switch;
import java.util.Collections;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;
import static org.robolectric.Shadows.shadowOf;

/** Hide the status bar (#418): every Messenger window drops the status bar while the switch is on, and only that bar. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class StatusBarTest {
    /** A Messenger screen: like each of Messenger's, it sets up its view as it's created. */
    public static final class Screen extends Activity {
        @Override protected void onCreate(Bundle state) {
            super.onCreate(state);
            setContentView(new FrameLayout(this));
        }
    }

    private Application app;
    private ActivityController<Screen> screen;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        on(false, "");
        StatusBar.resetForTests();
    }

    @After public void tidy() {
        if (screen != null) screen.pause().stop().destroy();
        StatusBar.resetForTests();
        Settings.preferences.edit().clear().commit();
    }

    /** The switch on or off, in [state]: "", "paused", "safe" or "missing". */
    private void on(boolean on, String state) {
        Settings.initialize(app);
        Settings.preferences.edit().clear().putBoolean(StatusBar.KEY, on)
            .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(app);
        if (state.equals("missing")) Settings.installed = Collections.emptySet();
    }

    private Window shown() {
        screen = Robolectric.buildActivity(Screen.class).setup();
        return screen.get().getWindow();
    }

    /** The bars the window asks Android to show, from Android 11 on. */
    private static int asked(Window window) {
        WindowInsetsController bars = window.getDecorView().getWindowInsetsController();
        return ReflectionHelpers.callInstanceMethod(bars, "getRequestedVisibleTypes");
    }

    @SuppressWarnings("deprecation")
    private static boolean statusBar(Window window) {
        if (Build.VERSION.SDK_INT >= 30) return (asked(window) & WindowInsets.Type.statusBars()) != 0;
        return (window.getAttributes().flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) == 0;
    }

    @SuppressWarnings("deprecation")
    private static boolean navigationBar(Window window) {
        if (Build.VERSION.SDK_INT >= 30) return (asked(window) & WindowInsets.Type.navigationBars()) != 0;
        return (window.getDecorView().getSystemUiVisibility() & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) == 0
            && (window.getAttributes().flags & WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS) == 0;
    }

    private static int behavior(Window window) {
        return window.getDecorView().getWindowInsetsController().getSystemBarsBehavior();
    }

    /** What Android does as the window gets or loses the focus. */
    private static void focus(Window window, boolean focused) {
        ReflectionHelpers.callInstanceMethod(window.getDecorView().getViewTreeObserver(), "dispatchOnWindowFocusChange",
            ReflectionHelpers.ClassParameter.from(boolean.class, focused));
    }

    @Test public void onHidesOnlyTheStatusBarAndASwipeShowsItForAMoment() {
        on(true, "");
        Window window = shown();
        StatusBar.screenShown(screen.get());
        assertFalse(statusBar(window));
        assertTrue("The navigation bar is left alone", navigationBar(window));
        if (Build.VERSION.SDK_INT >= 30) {
            assertEquals(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE, behavior(window));
        }
        assertTrue(Settings.lastActive(StatusBar.KEY) > 0);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void offPauseSafeModeAndAMissingControlLeaveTheBar() {
        for (String state : new String[] {"off", "paused", "safe", "missing"}) {
            on(!state.equals("off"), state.equals("off") ? "" : state);
            Settings.activeAt.clear();
            Window window = shown();
            int stock = Build.VERSION.SDK_INT >= 30 ? behavior(window) : 0;
            StatusBar.screenShown(screen.get());
            assertTrue(state, statusBar(window));
            assertTrue(state, navigationBar(window));
            if (Build.VERSION.SDK_INT >= 30) assertEquals(state, stock, behavior(window));
            assertEquals(state, 0, Settings.lastActive(StatusBar.KEY));
            screen.pause().stop().destroy();
            screen = null;
        }
    }

    @Test public void offAndPauseGiveTheBarBackWithItsBehavior() {
        for (String state : new String[] {"off", "paused"}) {
            on(true, "");
            Window window = shown();
            int stock = Build.VERSION.SDK_INT >= 30 ? behavior(window) : 0;
            StatusBar.screenShown(screen.get());
            assertFalse(state, statusBar(window));
            if (state.equals("off")) Settings.preferences.edit().putBoolean(StatusBar.KEY, false).commit();
            else Settings.preferences.edit().putBoolean("paused", true).commit();
            screen.pause().resume();
            StatusBar.screenShown(screen.get());
            assertTrue(state, statusBar(window));
            assertTrue(state, navigationBar(window));
            if (Build.VERSION.SDK_INT >= 30) assertEquals(state, stock, behavior(window));
            screen.pause().stop().destroy();
            screen = null;
            StatusBar.resetForTests();
        }
    }

    @Test public void aBarMessengerHidItselfStaysHiddenOnceTheSwitchIsOff() {
        assumeTrue(Build.VERSION.SDK_INT < 30);
        on(true, "");
        Window window = shown();
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        StatusBar.screenShown(screen.get());
        Settings.preferences.edit().putBoolean(StatusBar.KEY, false).commit();
        StatusBar.screenShown(screen.get());
        assertFalse(statusBar(window));
    }

    @SuppressWarnings("deprecation")
    @Test public void theBarHidesAgainWhenTheWindowGetsTheFocusBack() {
        on(true, "");
        Window window = shown();
        StatusBar.screenShown(screen.get());
        // Messenger or Android shows it again, say as a video leaves full screen, while a dialog is up.
        if (Build.VERSION.SDK_INT >= 30) window.getDecorView().getWindowInsetsController().show(WindowInsets.Type.statusBars());
        else window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        focus(window, false);
        assertTrue("Nothing changes as the window loses the focus", statusBar(window));
        focus(window, true);
        assertFalse(statusBar(window));
        assertTrue(navigationBar(window));
        // The watcher is on the window once, however often the screen comes back.
        StatusBar.screenShown(screen.get());
        StatusBar.screenShown(screen.get());
        focus(window, true);
        assertFalse(statusBar(window));
        // Off, the focus coming back gives the bar back too.
        Settings.preferences.edit().putBoolean(StatusBar.KEY, false).commit();
        focus(window, true);
        assertTrue(statusBar(window));
    }

    @Test public void everyScreenFollowsOnceMessengersApplicationIsWatched() {
        on(true, "");
        StatusBar.register(app);
        StatusBar.register(app);
        Window window = shown();
        assertFalse("A screen with its view set up hides the bar as it comes up", statusBar(window));
        // One that sets up its view later gets it right after Android has.
        ActivityController<Activity> plain = Robolectric.buildActivity(Activity.class).setup();
        shadowOf(Looper.getMainLooper()).idle();
        assertFalse(statusBar(plain.get().getWindow()));
        plain.pause().stop().destroy();
        // Turned off, the screen gives its bar back the next time it comes to the front.
        Settings.preferences.edit().putBoolean(StatusBar.KEY, false).commit();
        screen.pause().resume();
        assertTrue(statusBar(window));
    }

    @Test public void aSheetsOwnWindowFollowsThroughTheDialogFragmentHook() {
        on(true, "");
        Window window = shown();
        Dialog dialog = new Dialog(screen.get());
        dialog.setContentView(new FrameLayout(screen.get()));
        dialog.show();
        // Blur behind menus is off: its hook still hands the dialog over.
        MenuBlur.shown(dialog);
        assertFalse(statusBar(dialog.getWindow()));
        assertTrue(navigationBar(dialog.getWindow()));
        assertTrue("The screen under it is the activity callbacks' to hide", statusBar(window));
        dialog.dismiss();
    }

    @Test public void settingsHideTheirOwnBarAsTheSwitchFlips() {
        on(false, "");
        OpenSections.all();
        try (var settings = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Window window = settings.get().getWindow();
            Switch control = window.getDecorView().findViewWithTag(StatusBar.KEY);
            assertNotNull("Hide the status bar row", control);
            assertTrue(statusBar(window));
            control.performClick();
            assertTrue(Settings.preferences.getBoolean(StatusBar.KEY, false));
            assertFalse(statusBar(window));
            assertTrue(navigationBar(window));
            control.performClick();
            assertTrue(statusBar(window));
        } finally {
            OpenSections.list(false);
        }
    }

    @Test public void itsSwitchSitsUnderFontsAndScreenWithTheExperimentalBadge() {
        String[] row = null;
        for (String[] control : SettingsActivity.CONTROLS) if (StatusBar.KEY.equals(control[0])) row = control;
        assertNotNull(row);
        assertEquals("Hide the status bar", row[1]);
        assertEquals("fonts_screen", row[3]);
        assertTrue(SettingsActivity.EXPERIMENTAL.contains(StatusBar.KEY));
    }
}

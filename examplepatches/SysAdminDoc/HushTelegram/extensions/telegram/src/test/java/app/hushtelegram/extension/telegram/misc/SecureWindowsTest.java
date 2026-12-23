/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.PopupWindow;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.lang.reflect.Field;
import java.util.ArrayList;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

/** Runs against each Android's own window code, which is what reads the marked settings. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 30, 33, 36})
public class SecureWindowsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() throws Exception { restore(); }

    @After public void restore() throws Exception {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.HIDE_FROM_SCREENSHOTS);
        Settings.HIDE_FROM_SCREENSHOTS.resetToDefault();
        HookStatus.clear();
        // The next test starts from the list Android made.
        Field field = list();
        field.set(global(), new ArrayList<>((ArrayList<?>) field.get(global())));
    }

    private static Object global() throws Exception {
        return Class.forName("android.view.WindowManagerGlobal").getMethod("getInstance").invoke(null);
    }

    private static Field list() throws Exception {
        Field field = Class.forName("android.view.WindowManagerGlobal").getDeclaredField("mParams");
        field.setAccessible(true);
        return field;
    }

    private static Application app() { return RuntimeEnvironment.getApplication(); }

    private static Activity screen() { return Robolectric.buildActivity(Activity.class).setup().get(); }

    /** The settings Android's own window object holds, which is what the system is told. */
    private static boolean secure(View inWindow) {
        Object window = inWindow.getRootView().getParent();
        assertNotNull("the view is in a window", window);
        WindowManager.LayoutParams told = ReflectionHelpers.getField(window, "mWindowAttributes");
        return (told.flags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
    }

    private static View added(Activity activity, WindowManager.LayoutParams params) {
        View view = new View(activity);
        activity.getWindowManager().addView(view, params);
        return view;
    }

    private static WindowManager.LayoutParams panel(Activity activity) {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(100, 100,
                WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, -3);
        params.token = activity.getWindow().getDecorView().getWindowToken();
        return params;
    }

    @Test public void offByDefaultEveryWindowIsAsTelegramMadeIt() throws Exception {
        assertFalse(Settings.HIDE_FROM_SCREENSHOTS.get());
        SecureWindows.onTelegramStart(app());
        assertSame(ArrayList.class, list().get(global()).getClass());
        Activity screen = screen();
        assertFalse(secure(screen.getWindow().getDecorView()));
        assertFalse(secure(added(screen, panel(screen))));
        // A chat Telegram protects itself stays protected.
        screen.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        assertTrue(secure(screen.getWindow().getDecorView()));
        screen.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        assertFalse(secure(screen.getWindow().getDecorView()));
    }

    @Test public void screensDialogsPopupsAndPlainWindowsAreAllMarked() {
        Settings.HIDE_FROM_SCREENSHOTS.save(true);
        SecureWindows.onTelegramStart(app());
        Activity screen = screen();
        assertTrue(secure(screen.getWindow().getDecorView()));
        AlertDialog dialog = new AlertDialog.Builder(screen).setMessage("text").show();
        assertTrue(secure(dialog.getWindow().getDecorView()));
        View content = new View(screen);
        PopupWindow popup = new PopupWindow(content, 50, 50);
        popup.showAtLocation(screen.getWindow().getDecorView(), Gravity.CENTER, 0, 0);
        assertTrue(secure(content));
        assertTrue(secure(added(screen, panel(screen))));
        assertTrue(String.join("\n", HookStatus.report()).contains("window kept out of screenshots"));
    }

    @Test public void aWindowTelegramUnmarksIsMarkedAgain() {
        Settings.HIDE_FROM_SCREENSHOTS.save(true);
        SecureWindows.onTelegramStart(app());
        Activity screen = screen();
        // Leaving a protected chat.
        screen.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        assertTrue(secure(screen.getWindow().getDecorView()));
        screen.getWindow().setFlags(0, WindowManager.LayoutParams.FLAG_SECURE);
        assertTrue(secure(screen.getWindow().getDecorView()));
        // The photo viewer and the stories change their own window's settings.
        WindowManager.LayoutParams params = panel(screen);
        View viewer = added(screen, params);
        params.flags &= ~WindowManager.LayoutParams.FLAG_SECURE;
        params.width = 200;
        screen.getWindowManager().updateViewLayout(viewer, params);
        assertTrue(secure(viewer));
        assertEquals("the rest of the change went through", 200, viewer.getLayoutParams().width);
    }

    @Test public void windowsCloseAndOpenAgainAsBefore() throws Exception {
        Settings.HIDE_FROM_SCREENSHOTS.save(true);
        SecureWindows.onTelegramStart(app());
        SecureWindows.onTelegramStart(app());
        Activity screen = screen();
        ArrayList<?> windows = (ArrayList<?>) list().get(global());
        int before = windows.size();
        View first = added(screen, panel(screen));
        View second = added(screen, panel(screen));
        assertEquals(before + 2, windows.size());
        screen.getWindowManager().removeViewImmediate(first);
        assertEquals(before + 1, windows.size());
        assertSame("the one left is still its own window's", second.getLayoutParams(), windows.get(before));
        screen.getWindowManager().removeViewImmediate(second);
        AlertDialog dialog = new AlertDialog.Builder(screen).setMessage("text").show();
        dialog.dismiss();
        ShadowLooper.idleMainLooper();
        assertEquals(before, windows.size());
        dialog.show();
        assertTrue(secure(dialog.getWindow().getDecorView()));
    }

    @Test public void pausedOrUnreadableNothingIsMarked() throws Exception {
        Settings.HIDE_FROM_SCREENSHOTS.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        SecureWindows.onTelegramStart(app());
        assertFalse(secure(screen().getWindow().getDecorView()));
        PauseForTests.resume();
        SettingReadsForTests.breakReads(Settings.HIDE_FROM_SCREENSHOTS);
        assertFalse(SecureWindows.on());
        SecureWindows.onTelegramStart(app());
        assertSame(ArrayList.class, list().get(global()).getClass());
    }

    @Test public void anAndroidWithoutTheListStillHasItsScreensMarkedAndSaysWhatIsMissing() {
        Settings.HIDE_FROM_SCREENSHOTS.save(true);
        SecureWindows.start(app(), "android.view.NoSuchWindows");
        Activity screen = screen();
        assertTrue(secure(screen.getWindow().getDecorView()));
        assertTrue(HookStatus.missing(FamilyNames.SUPPRESS_SCREENSHOT_NOTIFICATION).toString()
                .contains("android.view.NoSuchWindows#mParams"));
    }
}

/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.hardware.display.DisplayManager;
import android.view.Display;
import android.view.WindowManager;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RefreshRateTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.LIMIT_60_HZ);
        Settings.LIMIT_60_HZ.resetToDefault();
        RefreshRate.forgetForTests();
        HookStatus.clear();
    }

    @Test public void offByDefaultWindowsAskForTelegramsOwnRate() {
        assertFalse(Settings.LIMIT_60_HZ.get());
        assertEquals(120f, RefreshRate.rate(120f), 0f);
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.ALLOW_CHAT_BLUR));
    }

    @Test public void onATopRateOver60AsksFor60AndALowerOneStays() {
        Settings.LIMIT_60_HZ.save(true);
        assertEquals(60f, RefreshRate.rate(120f), 0f);
        assertEquals(60f, RefreshRate.rate(90f), 0f);
        assertEquals(48f, RefreshRate.rate(48f), 0f);
        // Before Telegram has read the screen it asks for nothing, and still does.
        assertEquals(0f, RefreshRate.rate(0f), 0f);
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchLeavesTheRateToTelegram() {
        Settings.LIMIT_60_HZ.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 120f, RefreshRate.rate(120f), 0f);
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(120f, RefreshRate.rate(120f), 0f));
        SettingReadsForTests.breakReads(Settings.LIMIT_60_HZ);
        assertEquals(120f, RefreshRate.rate(120f), 0f);
        assertFalse(HookStatus.missing(FamilyNames.ALLOW_CHAT_BLUR).isEmpty());
    }

    @Test public void theFastestModeAtOrUnder60AtTheSameSizeWins() throws Exception {
        Display.Mode current = mode(1, 1080, 2340, 120f);
        Display.Mode sixty = mode(2, 1080, 2340, 60.000004f);
        Display.Mode[] modes = {current, mode(3, 1080, 2340, 48f), sixty, mode(4, 1440, 3120, 60f), mode(5, 1080, 2340, 96f)};
        assertSame(sixty, RefreshRate.sixtyHertz(current, modes));
        // A screen with nothing at or under 60 Hz keeps its mode, and the window still asks for 60.
        assertNull(RefreshRate.sixtyHertz(current, new Display.Mode[] {current, mode(5, 1080, 2340, 96f)}));
    }

    @Test public void aScreenAsksForItsSixtyHertzModeAsItOpens() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        // Robolectric's activity isn't tied to a display, so the screen comes from the display service.
        Display display = activity.getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
        RefreshRate.limitFrom(activity.getWindow(), display);
        WindowManager.LayoutParams params = activity.getWindow().getAttributes();
        Display.Mode chosen = RefreshRate.sixtyHertz(display.getMode(), display.getSupportedModes());
        assertNotNull(chosen);
        assertEquals(chosen.getModeId(), params.preferredDisplayModeId);
        assertEquals(chosen.getRefreshRate(), params.preferredRefreshRate, 0f);
        // Popups and rotations ask for the rate the screen's 60 Hz mode reports.
        Settings.LIMIT_60_HZ.save(true);
        assertEquals(chosen.getRefreshRate(), RefreshRate.rate(120f), 0f);
    }

    @Test public void theScreenHookLeavesWindowsAloneWithTheSwitchOff() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        RefreshRate.limit(activity);
        WindowManager.LayoutParams params = activity.getWindow().getAttributes();
        assertEquals(0, params.preferredDisplayModeId);
        assertEquals(0f, params.preferredRefreshRate, 0f);
        RefreshRate.limit(null);
    }

    private static Display.Mode mode(int id, int width, int height, float hz) throws Exception {
        // The constructor is hidden from apps, so the test builds modes the way the framework does.
        return Display.Mode.class.getConstructor(int.class, int.class, int.class, float.class).newInstance(id, width, height, hz);
    }
}

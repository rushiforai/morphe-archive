/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static app.hushtelegram.extension.telegram.misc.DynamicColorsForTests.*;
import static org.junit.Assert.*;

import android.util.SparseArray;
import android.util.SparseIntArray;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class DynamicColorsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private DynamicColorsForTests.Phone phone;

    @Before public void reset() {
        restore();
        phone = usePhone();
        PatchFamilyForTests.inBuild(PatchFamily.DYNAMIC_COLORS);
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.DYNAMIC_COLORS);
        Settings.DYNAMIC_COLORS.resetToDefault();
        PatchFamilyForTests.reset();
        forget();
        HookStatus.clear();
    }

    private static void assertStock(String what) {
        SparseIntArray set = day();
        DynamicColors.recolor(set, "day.attheme");
        assertEquals(what, day().toString(), set.toString());
        assertEquals(what, 0, DynamicColors.color(set, BUTTON));
        assertEquals(what, 0, DynamicColors.color(set, LEFT_OUT));
        assertEquals(what, 0xFF6BA587, DynamicColors.wallpaper(0xFF6BA587));
    }

    @Test public void offByDefaultKeepsTelegramsColors() {
        assertFalse(Settings.DYNAMIC_COLORS.get());
        assertStock("off");
        DynamicColors.screenCreated();
        assertEquals(0, phone.refreshed);
    }

    @Test public void onMovesABuiltInThemeIntoThePhonesColors() {
        Settings.DYNAMIC_COLORS.save(true);
        SparseIntArray set = day();
        DynamicColors.recolor(set, "day.attheme");
        for (int id : new int[]{BUTTON, WINDOW, TEXT, OWN_BUBBLE}) {
            assertNotEquals("key " + id, day().get(id), set.get(id));
            assertEquals("both ways to ask agree", set.get(id), DynamicColors.color(set, id));
        }
        for (int id : new int[]{RED, BUBBLE, AVATAR}) {
            assertEquals("key " + id, day().get(id), set.get(id));
            assertEquals("Telegram answers key " + id, 0, DynamicColors.color(set, id));
        }
        // The theme leaves this key out and Telegram answers it some other way, so the set still does too.
        assertTrue(set.indexOfKey(LEFT_OUT) < 0);
        int leftOut = DynamicColors.color(set, LEFT_OUT);
        assertNotEquals(0, leftOut);
        assertNotEquals(LEFT_OUT_COLOR, leftOut);
        assertNotEquals(0xFF6BA587, DynamicColors.wallpaper(0xFF6BA587));
        assertTrue(String.join("\n", HookStatus.report()).contains("theme in the phone's colors 1"));
    }

    @Test public void anotherSetAndAnUnknownKeyAreTelegrams() {
        Settings.DYNAMIC_COLORS.save(true);
        SparseIntArray set = day();
        DynamicColors.recolor(set, "day.attheme");
        assertEquals("a theme preview or a chat's own theme", 0, DynamicColors.color(day(), BUTTON));
        assertEquals(0, DynamicColors.color(null, BUTTON));
        assertEquals(0, DynamicColors.color(set, -1));
        assertEquals(0, DynamicColors.color(set, 100000));
    }

    @Test public void aThemeFileKeepsItsColorsAndTakesOverFromABuiltInOne() {
        Settings.DYNAMIC_COLORS.save(true);
        SparseIntArray first = day();
        DynamicColors.recolor(first, "day.attheme");
        SparseIntArray file = day();
        DynamicColors.recolor(file, null);
        assertEquals(day().toString(), file.toString());
        assertEquals(0, DynamicColors.color(file, BUTTON));
        assertEquals("the last theme's answers are gone", 0, DynamicColors.color(first, BUTTON));
        assertEquals(0xFF6BA587, DynamicColors.wallpaper(0xFF6BA587));
    }

    @Test public void aNewWallpaperIsTakenWhenAndroidMakesTheScreenAgain() {
        Settings.DYNAMIC_COLORS.save(true);
        DynamicColors.screenCreated();
        assertEquals("nothing worked out yet", 0, phone.refreshed);
        DynamicColors.recolor(day(), "day.attheme");
        DynamicColors.screenCreated();
        assertEquals("the same colors", 0, phone.refreshed);
        phone.accent = GREEN;
        DynamicColors.screenCreated();
        assertEquals(1, phone.refreshed);
        PauseForTests.pause(HushTelegramPause.Reason.values()[1]);
        DynamicColors.screenCreated();
        assertEquals("not while paused", 1, phone.refreshed);
    }

    @Test public void pausingAnEarlyStartOrAnOlderPhoneKeepsTelegramsColors() {
        Settings.DYNAMIC_COLORS.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertStock(reason.name());
            assertTrue(Settings.DYNAMIC_COLORS.savedValue());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertStock("before the app is up"));
        DynamicColors.source = new DynamicColorsForTests.Phone() {
            @Override boolean supported() { return false; }
        };
        assertStock("Android 11");
    }

    @Test public void anUnreadableSwitchKeepsTelegramsColorsAndReportsIt() {
        Settings.DYNAMIC_COLORS.save(true);
        SettingReadsForTests.breakReads(Settings.DYNAMIC_COLORS);
        assertStock("unreadable");
        assertFalse(HookStatus.missing(FamilyNames.DYNAMIC_COLORS).isEmpty());
    }

    @Test public void aListTelegramHasntMadeYetChangesNothingAndIsReported() {
        Settings.DYNAMIC_COLORS.save(true);
        DynamicColors.source = new DynamicColorsForTests.Phone() {
            @Override SparseArray<?> names() { return new SparseArray<>(); }
        };
        assertStock("no names");
        assertEquals(1, HookStatus.missing(FamilyNames.DYNAMIC_COLORS).size());
    }

    @Test public void aFailureHalfwayLeavesTheSetAsItWas() {
        Settings.DYNAMIC_COLORS.save(true);
        DynamicColors.source = new DynamicColorsForTests.Phone() {
            @Override int telegram(SparseIntArray set, int key) {
                if (key == AVATAR + 5) throw new IllegalStateException("Telegram's lookup changed");
                return super.telegram(set, key);
            }
        };
        assertStock("a lookup that throws");
        assertFalse(HookStatus.missing(FamilyNames.DYNAMIC_COLORS).isEmpty());
    }

    @Test public void thePhonesPaletteIsReadFromAndroid() {
        int[][] palette = new DynamicColors.Source().palette(RuntimeEnvironment.getApplication());
        assertEquals(2, palette.length);
        for (int[] ramp : palette) {
            assertEquals(13, ramp.length);
            assertEquals("the lightest step", 0xFFFFFFFF, ramp[0]);
            assertEquals("the darkest step", 0xFF000000, ramp[12]);
            for (int i = 1; i < ramp.length; i++) {
                assertTrue("step " + i, PaletteColors.lab(ramp[i])[0] <= PaletteColors.lab(ramp[i - 1])[0]);
            }
        }
        assertTrue(new DynamicColors.Source().supported());
    }

    @Test
    @Config(sdk = 30)
    public void android11HasNoPalette() {
        assertFalse(new DynamicColors.Source().supported());
    }
}

/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-16.
 * Modified by lavinhoque33, 2026-11-20.
 */
package app.morphe.extension.youtube.patches.theme;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.utils.ThemeUtils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ThemePaletteTest {
    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, RuntimeEnvironment.getApplication());
        Settings.STATUS_BAR_TRANSLUCENCY.save(ThemePatch.StatusBarTranslucency.DEFAULT);
    }

    @Test
    @Config(qualifiers = "night")
    public void elevatedMetadataUsesTheResolvedAppThemeAndNeverForcesTheNativeFlagOn() {
        assertFalse(ThemeUtils.allowElevatedPlayer(true));

        ThemeUtils.updateLightDarkModeStatus(2);
        assertTrue(ThemeUtils.allowElevatedPlayer(true));
        assertFalse(ThemeUtils.allowElevatedPlayer(false));

        ThemeUtils.updateLightDarkModeStatus(1);
        assertFalse(ThemeUtils.allowElevatedPlayer(true));
    }

    private static int[] darkColors() throws Exception {
        Method method = ThemePatch.class.getDeclaredMethod("getSelectedDarkColors", Context.class);
        method.setAccessible(true);
        return (int[]) method.invoke(null, RuntimeEnvironment.getApplication());
    }

    @Test
    public void stockPreservesMainstageAndLegacyPalettesIndependently() throws Exception {
        Settings.DARK_THEME.save("stock");
        int[] colors = darkColors();
        assertEquals(18, colors.length);
        assertEquals(0xFF0F0F0F, colors[5]);
        assertEquals(0xFF212121, colors[1]);
        assertEquals(0xFF282828, colors[0]);
        assertEquals(0xFF141416, colors[15]);
        assertEquals(0xFF2D2D31, colors[16]);
        assertEquals(0xFF2A2A2D, colors[17]);
    }

    @Test
    public void selectedDarkColorReachesEveryMainstageSurface() throws Exception {
        Settings.DARK_THEME.save("dark_blue");
        int[] colors = darkColors();
        for (int index : new int[]{0, 1, 5, 15, 16, 17}) {
            assertEquals("palette slot " + index, 0xFF001029, colors[index]);
        }
        assertEquals(0xF2001029, colors[2]);
        assertEquals(0x99001029, colors[12]);
    }

    @Test
    public void darkPreviewIsTheColorTheSelectedThemeApplies() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        String[] keys = {"stock", "amoled_black", "modern_youtube", "classic_youtube", "catppuccin_mocha",
                "dark_pink", "dark_blue", "dark_green", "dark_yellow", "dark_orange", "dark_red"};

        for (String key : keys) {
            Settings.DARK_THEME.save(key);

            assertEquals(key, darkColors()[5], ThemePatch.getThemeColor(context, true, key));
        }
    }

    @Test
    public void lightPreviewIsTheColorTheSelectedThemeApplies() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        Method selected = ThemePatch.class.getDeclaredMethod("getSelectedLightColor", Context.class);
        selected.setAccessible(true);
        String[] keys = {"white", "catppuccin_latte", "light_pink", "light_blue", "light_green", "light_yellow",
                "light_orange", "light_red", "pale_blue", "pale_green", "pale_yellow"};

        for (String key : keys) {
            Settings.LIGHT_THEME.save(key);

            assertEquals(key, (int) selected.invoke(null, context), ThemePatch.getThemeColor(context, false, key));
        }
    }

    @Test
    public void previewDoesNotDependOnTheSelectedTheme() {
        Context context = RuntimeEnvironment.getApplication();
        Settings.DARK_THEME.save("dark_red");

        assertEquals(0xFF000000, ThemePatch.getThemeColor(context, true, "amoled_black"));
        assertEquals(0xFFFFE9AA, ThemePatch.getThemeColor(context, false, "pale_yellow"));
    }

    @Test
    public void embeddedTableInflatesAndContainsAllEighteenReplaceableDarkSlots() throws Exception {
        Class<?> overlay = Class.forName(ThemePatch.class.getName() + "$RuntimeResourceOverlay");
        Method inflate = overlay.getDeclaredMethod("inflateTable");
        inflate.setAccessible(true);
        byte[] table = (byte[]) inflate.invoke(null);
        assertTrue(table.length > 1000);

        Field placeholders = overlay.getDeclaredField("DARK_PLACEHOLDERS");
        placeholders.setAccessible(true);
        byte[][] darkPlaceholders = (byte[][]) placeholders.get(null);
        assertEquals(18, darkPlaceholders.length);
        Method replace = overlay.getDeclaredMethod("replacePlaceholderColor", byte[].class, byte[].class, int.class);
        replace.setAccessible(true);
        for (byte[] placeholder : darkPlaceholders) {
            replace.invoke(null, table, placeholder, 0xFF001029);
        }
    }
}

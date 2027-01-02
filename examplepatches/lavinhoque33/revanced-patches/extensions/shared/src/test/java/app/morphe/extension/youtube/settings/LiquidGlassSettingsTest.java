/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34,
        instrumentedPackages = "app.morphe.extension.youtube.settings.LiquidGlassSettingsTest")
public class LiquidGlassSettingsTest {
    private static final String OLD_STYLE = "morphe_navigation_bar_glass_style";

    @Before
    public void setUp() throws ReflectiveOperationException {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        var context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, app);
    }

    @Test
    public void legacyLiquidIsConsumedOnceAndCannotOverrideALaterOptOut() {
        Settings.LIQUID_GLASS.resetToDefault();
        Setting.preferences.saveString(OLD_STYLE, "LIQUID");
        Settings.migrateLiquidGlass();
        assertTrue(Settings.LIQUID_GLASS.get());
        assertTrue(Settings.LIQUID_GLASS_NAVIGATION_BAR.get());
        assertFalse(Settings.LIQUID_GLASS_MENUS.get());
        Settings.LIQUID_GLASS_MINIPLAYER.resetToDefault();
        Settings.LIQUID_GLASS_MENUS.resetToDefault();
        Settings.LIQUID_GLASS_BADGES.resetToDefault();
        Settings.LIQUID_GLASS_PLAYER_BUTTONS.resetToDefault();
        Settings.LIQUID_GLASS_SNACKBAR.resetToDefault();
        Settings.LIQUID_GLASS_TOP_BAR.resetToDefault();
        Settings.LIQUID_GLASS_REFRESH_INDICATOR.resetToDefault();
        Settings.LIQUID_GLASS_MINIPLAYER_TAB.resetToDefault();

        Settings.LIQUID_GLASS.save(false);
        Settings.migrateLiquidGlass();
        assertFalse(Settings.LIQUID_GLASS.get());
        assertFalse(Setting.preferences.preferences.contains(OLD_STYLE));
    }

    @Test
    public void legacyExportsMigrateWithoutOverwritingAnExplicitMasterSwitch() throws Exception {
        var legacy = new JSONObject().put("navigation_bar_glass_style", "liquid");
        Settings.migrateLiquidGlassImport(legacy);
        assertTrue(legacy.getBoolean("liquid_glass"));
        assertFalse(legacy.getBoolean("liquid_glass_badges"));
        assertFalse(legacy.getBoolean("liquid_glass_top_bar"));
        assertFalse(legacy.getBoolean("liquid_glass_refresh_indicator"));
        assertFalse(legacy.getBoolean("liquid_glass_miniplayer_tab"));

        var mixed = new JSONObject().put(OLD_STYLE, "LIQUID").put("liquid_glass", false);
        Settings.migrateLiquidGlassImport(mixed);
        assertFalse(mixed.getBoolean("liquid_glass"));
        assertFalse(mixed.has(OLD_STYLE));
    }

    @Test
    public void controlsCanUseLiquidGlassWithNoNavigationOrMenusButNotHiddenBackgrounds() {
        Settings.NAVIGATION_BAR_GLASS.save(false);
        Settings.GLASS_MENUS.save(false);
        Settings.GLASS_PLAYER_CONTROLS.save(true);
        Settings.LIQUID_GLASS.save(true);
        try {
            assertTrue(Settings.LIQUID_GLASS_PLAYER_BUTTONS.isAvailable());
            assertTrue(LiquidGlassSettings.CONTROLS);
            assertFalse(LiquidGlassSettings.ACTIVE);
            assertFalse(Settings.LIQUID_GLASS_SNACKBAR.isAvailable());

            Settings.HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND.save(true);
            assertFalse(Settings.LIQUID_GLASS_PLAYER_BUTTONS.isAvailable());
            assertFalse(Settings.GLASS_PLAYER_CONTROL_BUTTONS_TINT.isAvailable());
        } finally {
            Settings.HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND.resetToDefault();
            Settings.GLASS_PLAYER_CONTROLS.resetToDefault();
            Settings.LIQUID_GLASS.resetToDefault();
        }
    }
}

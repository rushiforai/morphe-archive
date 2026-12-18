package dev.jason.gboardpatches.extension.frostedglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.UserManager;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowUserManager;
import org.robolectric.util.ReflectionHelpers;

import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.customtheme.GboardCustomThemeDayNightRuntime;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = Build.VERSION_CODES.UPSIDE_DOWN_CAKE, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardFrostedGlassDayNightOpacityTest {
    private Context app;
    private SharedPreferences prefs;
    private ShadowUserManager shadowUserManager;
    private int originalUiMode;

    @Before
    public void setUp() {
        ReflectionHelpers.setStaticField(GboardFlagRuntimeContext.class, "applicationContext", null);
        GboardCustomThemeDayNightRuntime.resetForTesting();
        app = RuntimeEnvironment.getApplication();
        originalUiMode = app.getResources().getConfiguration().uiMode;
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        shadowUserManager = Shadow.extract(um);
        shadowUserManager.setUserUnlocked(true);
        prefs = GboardPatchesSettings.preferences(app);
        prefs.edit().clear().commit();
        setSystemNightMode(false);
    }

    @After
    public void tearDown() {
        if (prefs != null) {
            prefs.edit().clear().commit();
        }
        app.getResources().getConfiguration().uiMode = originalUiMode;
        if (shadowUserManager != null) {
            shadowUserManager.setUserUnlocked(true);
        }
        GboardCustomThemeDayNightRuntime.resetForTesting();
        ReflectionHelpers.setStaticField(GboardFlagRuntimeContext.class, "applicationContext", null);
    }

    @Test
    public void dayOverrideOffUsesBaseOpacityInBothDayAndNight() {
        GboardFrostedGlassSettings.writeTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeCustomOpacity(app, 60);
        GboardFrostedGlassSettings.writeKeyTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeKeyCustomOpacity(app, 40);
        GboardFrostedGlassSettings.writeDayOverrideEnabled(app, false);
        GboardFrostedGlassSettings.writeDayTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeDayCustomOpacity(app, 10);

        int expectedBg = Math.round((100 - 60) * 255f / 100f);
        int expectedKeys = Math.round((100 - 40) * 255f / 100f);

        assertEquals(expectedBg, GboardFrostedGlassSettingsRuntime.customOpacityPercent(false));
        assertEquals(expectedBg, GboardFrostedGlassSettingsRuntime.customOpacityPercent(true));
        assertEquals(expectedKeys, GboardFrostedGlassSettingsRuntime.customKeyOpacity(false));
        assertEquals(expectedKeys, GboardFrostedGlassSettingsRuntime.customKeyOpacity(true));
    }

    @Test
    public void dayOverrideOnAppliesSeparateDayOpacityAndInteractsWithDayNightRuntime() {
        GboardFrostedGlassSettings.writeTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeCustomOpacity(app, 70);
        GboardFrostedGlassSettings.writeKeyTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeKeyCustomOpacity(app, 50);

        GboardFrostedGlassSettings.writeDayOverrideEnabled(app, true);
        GboardFrostedGlassSettings.writeDayTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeDayCustomOpacity(app, 15);
        GboardFrostedGlassSettings.writeDayKeyTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeDayKeyCustomOpacity(app, 10);

        int nightBg = Math.round((100 - 70) * 255f / 100f);
        int dayBg = Math.round((100 - 15) * 255f / 100f);
        int nightKeys = Math.round((100 - 50) * 255f / 100f);
        int dayKeys = Math.round((100 - 10) * 255f / 100f);

        // Configure Day/Night custom theme runtime with per-app overrides.
        prefs.edit()
                .putBoolean("pref_custom_theme_enabled", true)
                .putBoolean("pref_custom_theme_day_night_enabled", true)
                .putStringSet("pref_custom_theme_force_day_apps", Collections.singleton("com.day.app"))
                .putStringSet("pref_custom_theme_force_night_apps", Collections.singleton("com.night.app"))
                .commit();

        // System night, but per-app Force Day active -> Day Frosted Glass opacity applies.
        setSystemNightMode(true);
        EditorInfo dayApp = new EditorInfo();
        dayApp.packageName = "com.day.app";
        GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, dayApp);
        boolean effectiveDay = GboardCustomThemeDayNightRuntime.isEffectiveDarkMode(app);
        assertFalse(effectiveDay);
        assertEquals(dayBg, GboardFrostedGlassSettingsRuntime.customOpacityPercent(effectiveDay));
        assertEquals(dayKeys, GboardFrostedGlassSettingsRuntime.customKeyOpacity(effectiveDay));

        // System day, but per-app Force Night active -> Night/Base Frosted Glass opacity applies.
        setSystemNightMode(false);
        EditorInfo nightApp = new EditorInfo();
        nightApp.packageName = "com.night.app";
        GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, nightApp);
        boolean effectiveNight = GboardCustomThemeDayNightRuntime.isEffectiveDarkMode(app);
        assertTrue(effectiveNight);
        assertEquals(nightBg, GboardFrostedGlassSettingsRuntime.customOpacityPercent(effectiveNight));
        assertEquals(nightKeys, GboardFrostedGlassSettingsRuntime.customKeyOpacity(effectiveNight));

        // Day transparency mode == theme returns -1 while Night keeps custom opacity.
        GboardFrostedGlassSettings.writeDayTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_THEME);
        GboardFrostedGlassSettings.writeDayKeyTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_THEME);
        assertEquals(-1, GboardFrostedGlassSettingsRuntime.customOpacityPercent(false));
        assertEquals(-1, GboardFrostedGlassSettingsRuntime.customKeyOpacity(false));
        assertEquals(nightBg, GboardFrostedGlassSettingsRuntime.customOpacityPercent(true));
        assertEquals(nightKeys, GboardFrostedGlassSettingsRuntime.customKeyOpacity(true));
    }

    @Test
    public void settingsFeatureKeepsTwoSectionsAndShowsDayRowsOnlyWhenEnabled() {
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardFrostedGlassSettingsFeature feature = new GboardFrostedGlassSettingsFeature(app);

        GboardFrostedGlassSettings.writeDayOverrideEnabled(app, false);
        List<GboardPatchesSettingsContract.Section> offSections = feature.buildScreen(host).getSections();
        assertEquals(2, offSections.size());
        assertEquals("FAQ", offSections.get(1).getTitle());
        int offRows = offSections.get(0).getItems().size();

        GboardFrostedGlassSettings.writeDayOverrideEnabled(app, true);
        GboardFrostedGlassSettings.writeDayTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        GboardFrostedGlassSettings.writeDayKeyTransparencyMode(app, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        List<GboardPatchesSettingsContract.Section> onSections = feature.buildScreen(host).getSections();
        assertEquals(2, onSections.size());
        assertEquals("FAQ", onSections.get(1).getTitle());
        assertEquals(offRows + 4, onSections.get(0).getItems().size());
    }

    private void setSystemNightMode(boolean night) {
        Configuration cfg = app.getResources().getConfiguration();
        cfg.uiMode = (cfg.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
    }
}

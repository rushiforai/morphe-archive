package app.morphe.extension.swiftkey.mods.layout;

import android.content.Context;

import app.morphe.extension.swiftkey.CustomLayoutsRuntime;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioEngine;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class BoundLayoutManualOverrideTest {

    private static final class FakeNativeThemeManager implements ThemeStudioRuntime.NativeThemePreview {
        @Override
        public void patch_previewTheme(String id) {}

        @Override
        public void patch_selectTheme(String id) {}
    }

    @Test
    public void manualSelectionSurvivesSwitchToBoundLayoutThemeAndResetsOnQuickStart() {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);
        CustomLayoutsRuntime.resetManualCards();

        // 1. Fresh state: no manual override.
        assertFalse(CustomLayoutsRuntime.isManualYielded(true, "kirhe_tufi_arr"));
        assertFalse(CustomLayoutsRuntime.isManualYielded(false, "kirhe_tufi_arr"));

        // 2. Selecting a RU layout manually while no bound preset is active yields future bindings for RU only.
        CustomLayoutsRuntime.markManualLayoutSelection("keyboard_layout_custom_ru_kirhe_ruen_arr");
        assertTrue(CustomLayoutsRuntime.isManualYielded(true, "kirhe_tufi_arr"));
        assertFalse(CustomLayoutsRuntime.isManualYielded(false, "kirhe_tufi_arr"));

        // 3. Switching native theme from another theme to tufi_grey_fioled (bound to kirhe_tufi_arr)
        // must NOT erase the user's manual layout choice.
        FakeNativeThemeManager manager = new FakeNativeThemeManager();
        ThemeStudioRuntime.rememberNativeTheme(manager, "light_dark_theme");

        ThemeStudioRuntime.selectTheme(context, "tufi_grey_fioled");
        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = true;
        cfg.boundLayoutPreset = "kirhe_tufi_arr";
        assertTrue("saveConfig failed: studioDir=" + ThemeStudioRuntime.getStudioDir(context),
                ThemeStudioRuntime.saveConfig(context, cfg));

        ThemeStudioRuntime.rememberNativeTheme(manager, "tufi_grey_fioled");
        assertEquals("kirhe_tufi_arr", ThemeStudioRuntime.getActiveBoundLayoutPreset());
        assertTrue("Switching to a bound-layout theme must preserve manual RU layout override",
                CustomLayoutsRuntime.isManualYielded(true, "kirhe_tufi_arr"));
        assertFalse(CustomLayoutsRuntime.isManualYielded(false, "kirhe_tufi_arr"));

        // 4. Explicitly applying the Tufi quick-start preset intentionally resets manual overrides.
        assertTrue(ThemeStudioRuntime.applyQuickStartPreset(context, "tufi_grey_fioled", "kirhe_tufi_arr", false, 100));
        assertFalse(CustomLayoutsRuntime.isManualYielded(true, "kirhe_tufi_arr"));
    }
}

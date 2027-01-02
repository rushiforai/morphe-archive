package dev.jason.gboardpatches.extension.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettings;
import dev.jason.gboardpatches.extension.cursormagnifier.GboardCursorMagnifierSettings;
import dev.jason.gboardpatches.extension.disablegifsstickers.GboardDisableGifsStickersSettings;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.hidelongpressaccents.GboardHideLongPressAccentsSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettings;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettings;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig;
import dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettings;
import dev.jason.gboardpatches.extension.splitkeyboard.GboardSplitKeyboardSettings;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsSettings;
import dev.jason.gboardpatches.extension.typingstats.GboardTypingStatsSettings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public class GboardPatchesResetManagerTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        context.getSharedPreferences(GboardPatchesSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit().clear().commit();
        context.getSharedPreferences(GboardTextShortcutsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit().clear().commit();
        context.getSharedPreferences(GboardClipboardSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit().clear().commit();
        context.getSharedPreferences(GboardTypingStatsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit().clear().commit();
        context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                .edit().clear().commit();
        GboardTextShortcutsSettings.invalidateCache();
        GboardCursorMagnifierSettings.invalidateCache();
        GboardHideLongPressAccentsSettings.invalidateCache();
    }

    @Test
    public void freshInstallMigrationKeepsSixOptInFeaturesDisabled() {
        GboardPatchesResetManager.ensureV428DefaultsMigrated(context);

        SharedPreferences core = GboardPatchesSettings.preferences(context);
        assertTrue(core.getBoolean(GboardPatchesResetManager.PREF_KEY_V428_DEFAULTS_MIGRATED, false));
        assertFalse(GboardCursorMagnifierSettings.readEnabled(core));
        assertFalse(GboardDisableGifsStickersSettings.readEnabled(core));
        assertFalse(GboardHideLongPressAccentsSettings.readEnabled(core));
        assertFalse(GboardLongPressQuickActionsSettings.readEnabled(core));
        assertFalse(GboardSplitKeyboardSettings.readEnabled(core));
        assertFalse(GboardTextShortcutsSettings.isEnabled(context));
    }

    @Test
    public void upgradeMigrationPreservesLegacyTrueAndRespectsExplicitFalse() {
        SharedPreferences core = GboardPatchesSettings.preferences(context);
        core.edit()
                .putString(GboardPatchesSettings.PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION, "4.27.2")
                .putBoolean(GboardDisableGifsStickersSettings.PREF_KEY_ENABLED, false)
                .commit();

        GboardPatchesResetManager.ensureV428DefaultsMigrated(context);

        assertTrue(GboardCursorMagnifierSettings.readEnabled(core));
        assertFalse(GboardDisableGifsStickersSettings.readEnabled(core));
        assertTrue(GboardHideLongPressAccentsSettings.readEnabled(core));
        assertTrue(GboardLongPressQuickActionsSettings.readEnabled(core));
        assertTrue(GboardSplitKeyboardSettings.readEnabled(core));
        assertTrue(GboardTextShortcutsSettings.isEnabled(context));
    }

    @Test
    public void resetAllPatchSettingsRestoresDefaultsWhilePreservingUserDataAndUiMetadata() {
        SharedPreferences core = GboardPatchesSettings.preferences(context);
        core.edit()
                .putString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, "ru")
                .putString(GboardPatchesSettings.PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION, "4.27.2")
                .putString(GboardPatchesSettings.PREF_KEY_NEW_SETTINGS_SEEN_IDS, "item_a")
                .putString(GboardSpacebarLogoSettings.PREF_KEY_IMAGE, "base64_logo_data")
                .putBoolean(GboardFrostedGlassSettings.PREF_KEY_ENABLED, true)
                .putBoolean(GboardFrostedGlassSettings.PREF_KEY_AMOLED_BLACK_ENABLED, true)
                .putBoolean(GboardLiquidGlassSettings.PREF_KEY_ENABLED, true)
                .putBoolean(GboardCursorMagnifierSettings.PREF_KEY_ENABLED, true)
                .putBoolean(GboardSplitKeyboardSettings.PREF_KEY_ENABLED, true)
                .putBoolean(GboardKeyEffectsSettings.PREF_EFFECTS_MASTER_ENABLED, true)
                .commit();

        SharedPreferences textShortcuts = context.getSharedPreferences(
                GboardTextShortcutsSettings.PREF_FILE, Context.MODE_PRIVATE);
        textShortcuts.edit()
                .putBoolean(GboardTextShortcutsSettings.KEY_ENABLED, true)
                .putInt(GboardTextShortcutsSettings.KEY_EXPANSION_MODE,
                        GboardTextShortcutsSettings.MODE_BOTH)
                .putString(GboardTextShortcutsSettings.KEY_ENTRIES_JSON,
                        "[{\"s\":\"omw\",\"p\":\"On my way!\"}]")
                .commit();

        SharedPreferences stats = context.getSharedPreferences(
                GboardTypingStatsSettings.PREF_FILE, Context.MODE_PRIVATE);
        stats.edit().putLong("total_chars", 12345L).commit();

        SharedPreferences stock = context.getSharedPreferences(
                context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        stock.edit().putString("keyboard_theme", "dark").commit();

        assertTrue(GboardPatchesResetManager.resetAllPatchSettings(context));

        // Reset patch settings return to defaults (all visual & 6 opt-in features OFF).
        assertFalse(GboardFrostedGlassSettings.readEnabled(core));
        assertFalse(GboardFrostedGlassSettings.readAmoledBlackEnabled(core));
        assertFalse(GboardLiquidGlassSettings.isEnabled(context));
        assertFalse(GboardCursorMagnifierSettings.readEnabled(core));
        assertFalse(GboardSplitKeyboardSettings.readEnabled(core));
        assertFalse(GboardKeyEffectsSettings.isEffectsMasterEnabled(context));
        assertFalse(GboardTextShortcutsSettings.isEnabled(context));
        assertEquals(GboardTextShortcutsSettings.DEFAULT_MODE,
                textShortcuts.getInt(GboardTextShortcutsSettings.KEY_EXPANSION_MODE, -1));

        // Preserved user data & UI metadata remain untouched.
        assertEquals("ru", core.getString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, ""));
        assertEquals("4.27.2",
                core.getString(GboardPatchesSettings.PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION, ""));
        assertEquals("item_a",
                core.getString(GboardPatchesSettings.PREF_KEY_NEW_SETTINGS_SEEN_IDS, ""));
        assertEquals("base64_logo_data",
                core.getString(GboardSpacebarLogoSettings.PREF_KEY_IMAGE, ""));
        assertEquals("[{\"s\":\"omw\",\"p\":\"On my way!\"}]",
                textShortcuts.getString(GboardTextShortcutsSettings.KEY_ENTRIES_JSON, ""));
        assertEquals("[{\"s\":\"omw\",\"p\":\"On my way!\"}]",
                GboardTextShortcutsSettings.prefs(context).getString(
                        GboardTextShortcutsSettings.KEY_ENTRIES_JSON, ""));
        assertEquals(12345L, stats.getLong("total_chars", 0L));
        assertEquals("dark", stock.getString("keyboard_theme", ""));
    }

    @Test
    public void localResetsOnlyClearTheirOwnModuleKeys() {
        SharedPreferences core = GboardPatchesSettings.preferences(context);
        core.edit()
                .putBoolean(GboardFrostedGlassSettings.PREF_KEY_ENABLED, true)
                .putBoolean(GboardFrostedGlassSettings.PREF_KEY_AMOLED_BLACK_ENABLED, true)
                .putBoolean(GboardKeyEffectsSettings.PREF_EFFECTS_MASTER_ENABLED, true)
                .putBoolean(GboardKeyEffectsSettings.PREF_CUSTOM_SOUND_ENABLED, true)
                .putBoolean(GboardSpacebarLogoSettings.PREF_KEY_ENABLED, true)
                .putString(GboardSpacebarLogoSettings.PREF_KEY_IMAGE, "kept_image")
                .putBoolean(GboardSecondToolbarConfig.PREF_KEY_ENABLED, true)
                .putString(GboardSecondToolbarConfig.PREF_KEY_CATALOG_JSON, "{\"kept\":true}")
                .commit();

        GboardPatchesResetManager.resetFrostedGlass(context);
        assertFalse(GboardFrostedGlassSettings.readEnabled(core));
        assertTrue(GboardFrostedGlassSettings.readAmoledBlackEnabled(core));

        GboardPatchesResetManager.resetKeyEffects(context);
        assertFalse(GboardKeyEffectsSettings.isEffectsMasterEnabled(context));
        assertTrue(core.getBoolean(GboardKeyEffectsSettings.PREF_CUSTOM_SOUND_ENABLED, false));

        GboardPatchesResetManager.resetSpacebarLogo(context);
        assertFalse(GboardSpacebarLogoSettings.readEnabled(core));
        assertEquals("kept_image", core.getString(GboardSpacebarLogoSettings.PREF_KEY_IMAGE, ""));

        GboardPatchesResetManager.resetSecondToolbar(context);
        assertFalse(core.getBoolean(GboardSecondToolbarConfig.PREF_KEY_ENABLED, false));
        assertEquals("{\"kept\":true}",
                core.getString(GboardSecondToolbarConfig.PREF_KEY_CATALOG_JSON, ""));
    }
}

package dev.jason.gboardpatches.extension.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.advancedvoice.GboardAdvancedVoiceRuntimeSettings;
import dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettings;
import dev.jason.gboardpatches.extension.clipboardcontentlimit.GboardClipboardContentLimitSettings;
import dev.jason.gboardpatches.extension.cursormagnifier.GboardCursorMagnifierSettings;
import dev.jason.gboardpatches.extension.disablegifsstickers.GboardDisableGifsStickersSettings;
import dev.jason.gboardpatches.extension.fastaccessbar.GboardFastAccessBarSettings;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.hidelongpressaccents.GboardHideLongPressAccentsSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeySoundsEngine;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettings;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettings;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.ocr.GboardOcrSettings;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettings;
import dev.jason.gboardpatches.extension.settingshomepage.GboardSettingsHomepageSettings;
import dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettings;
import dev.jason.gboardpatches.extension.splitkeyboard.GboardSplitKeyboardSettings;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettings;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsSettings;
import dev.jason.gboardpatches.extension.writingtools.GboardAiWritingToolsSettings;

/**
 * Centralized, Direct-Boot-safe reset manager for GboardSamsung patch settings and v4.28 default
 * migration.
 *
 * <p>Strictly preserves:
 * <ul>
 *   <li>Stock Gboard preferences ({@code <pkg>_preferences})</li>
 *   <li>Clipboard SQLite items and pinned clips</li>
 *   <li>Personal dictionary</li>
 *   <li>User-authored Text Shortcut entries ({@code pref_text_shortcuts_entries})</li>
 *   <li>Typing statistics ({@code gboard_typing_stats}) and custom symbol recents</li>
 *   <li>Imported files on disk (custom sound packs, custom themes, spacebar logo image)</li>
 *   <li>Settings UI metadata (selected UI language, What's New seen version, New badge state)</li>
 * </ul>
 */
public final class GboardPatchesResetManager {
    private static final String TAG = "GboardPatchesReset";

    public static final String PREF_KEY_V428_DEFAULTS_MIGRATED =
            "pref_v428_defaults_migrated";

    private static final String[] PRESERVED_CORE_KEYS = new String[] {
            GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE,
            GboardPatchesSettings.PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION,
            GboardPatchesSettings.PREF_KEY_NEW_SETTINGS_SEEN_IDS,
            GboardPatchesSettings.PREF_KEY_NEW_SETTINGS_VERSION_TIMESTAMPS
    };

    private static final String[] V428_LEGACY_TRUE_CORE_KEYS = new String[] {
            GboardCursorMagnifierSettings.PREF_KEY_ENABLED,
            GboardDisableGifsStickersSettings.PREF_KEY_ENABLED,
            GboardHideLongPressAccentsSettings.PREF_KEY_ENABLED,
            GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED,
            GboardSplitKeyboardSettings.PREF_KEY_ENABLED
    };

    private static final String[] DEDICATED_RESETTABLE_STORES = new String[] {
            GboardClipboardSettings.PREF_FILE,
            GboardClipboardSettings.LEGACY_PREF_FILE,
            GboardClipboardContentLimitSettings.PREF_FILE,
            GboardManualIncognitoSettings.PREF_FILE,
            GboardOcrSettings.PREF_FILE,
            GboardSymbolFooterOrderSettings.PREF_FILE,
            GboardSettingsHomepageSettings.PREF_FILE,
            GboardAiWritingToolsSettings.PREF_FILE
    };

    private static final String[] FROSTED_GLASS_KEYS = new String[] {
            GboardFrostedGlassSettings.PREF_KEY_ENABLED,
            GboardFrostedGlassSettings.PREF_KEY_BLUR_RADIUS_PX,
            GboardFrostedGlassSettings.PREF_KEY_TRANSPARENCY_MODE,
            GboardFrostedGlassSettings.PREF_KEY_CUSTOM_OPACITY,
            GboardFrostedGlassSettings.PREF_KEY_KEY_TRANSPARENCY_MODE,
            GboardFrostedGlassSettings.PREF_KEY_KEY_CUSTOM_OPACITY,
            GboardFrostedGlassSettings.PREF_KEY_SEAMLESS_NAV_BAR_ENABLED,
            "pref_frosted_glass_header_alpha",
            "pref_frosted_glass_body_alpha",
            "pref_frosted_glass_keytop_alpha"
    };

    private static final String[] SPACEBAR_LOGO_KEYS = new String[] {
            GboardSpacebarLogoSettings.PREF_KEY_ENABLED,
            GboardSpacebarLogoSettings.PREF_KEY_COLOR,
            GboardSpacebarLogoSettings.PREF_KEY_COLOR_SELECTION,
            GboardSpacebarLogoSettings.PREF_KEY_CUSTOM_COLOR,
            GboardSpacebarLogoSettings.PREF_KEY_ICON,
            GboardSpacebarLogoSettings.PREF_KEY_IMAGE_TINT,
            GboardSpacebarLogoSettings.PREF_KEY_SIZE_PERCENT,
            GboardSpacebarLogoSettings.PREF_KEY_LEGACY_SIZE_DP
    };

    private static final String[] SECOND_TOOLBAR_KEYS = new String[] {
            GboardSecondToolbarConfig.PREF_KEY_ENABLED,
            GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED,
            GboardSecondToolbarConfig.PREF_KEY_POSITION,
            GboardSecondToolbarConfig.PREF_KEY_ALIGNMENT,
            GboardSecondToolbarConfig.PREF_KEY_VISIBLE_COUNT,
            GboardSecondToolbarConfig.PREF_KEY_ICON_SCALE_PERCENT,
            GboardSecondToolbarConfig.PREF_KEY_ROW_HEIGHT_PERCENT,
            GboardSecondToolbarConfig.PREF_KEY_TOKENS_JSON
    };

    private static final String[] KEY_EFFECTS_KEYS = new String[] {
            GboardKeyEffectsSettings.PREF_EFFECTS_MASTER_ENABLED,
            GboardKeyEffectsSettings.PREF_EFFECT_MODE,
            GboardKeyEffectsSettings.PREF_KEY_COLOR_MODE,
            GboardKeyEffectsSettings.PREF_KEY_MOTION_MODE,
            GboardKeyEffectsSettings.PREF_EFFECT_PALETTE,
            GboardKeyEffectsSettings.PREF_CUSTOM_COLORS,
            GboardKeyEffectsSettings.PREF_KEY_COLOR_PALETTE,
            GboardKeyEffectsSettings.PREF_KEY_COLOR_CUSTOM_COLORS,
            GboardKeyEffectsSettings.PREF_EFFECT_INTENSITY,
            GboardKeyEffectsSettings.PREF_MOTION_ON_SUGGESTIONS
    };

    private GboardPatchesResetManager() {
    }

    /**
     * One-time migration for v4.28.0: existing users upgrading from <= 4.27.x keep the previous
     * enabled-by-default behavior for the 6 features that became opt-in on fresh installs and
     * after a global reset.
     */
    public static void ensureV428DefaultsMigrated(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return;
        }
        try {
            SharedPreferences core = GboardPatchesSettings.preferencesOrNull(context);
            if (core == null || core.getBoolean(PREF_KEY_V428_DEFAULTS_MIGRATED, false)) {
                return;
            }
            boolean isUpgrade = !core.getAll().isEmpty();
            SharedPreferences.Editor coreEditor = core.edit();
            if (isUpgrade) {
                for (String key : V428_LEGACY_TRUE_CORE_KEYS) {
                    if (!core.contains(key)) {
                        coreEditor.putBoolean(key, true);
                    }
                }
            }
            coreEditor.putBoolean(PREF_KEY_V428_DEFAULTS_MIGRATED, true).commit();

            SharedPreferences textShortcuts = GboardTextShortcutsSettings.prefs(context);
            if (textShortcuts != null && !textShortcuts.contains(GboardTextShortcutsSettings.KEY_ENABLED)) {
                String rawEntries = textShortcuts.getString(
                        GboardTextShortcutsSettings.KEY_ENTRIES_JSON, "");
                boolean hasEntries = rawEntries != null && rawEntries.trim().length() > 2;
                if (isUpgrade || hasEntries) {
                    textShortcuts.edit()
                            .putBoolean(GboardTextShortcutsSettings.KEY_ENABLED, true)
                            .commit();
                    GboardTextShortcutsSettings.invalidateCache();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to run v4.28 defaults migration", t);
        }
    }

    /** Resets all patch settings across DE & CE stores while preserving user data & UI metadata. */
    public static boolean resetAllPatchSettings(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        try {
            SharedPreferences coreCe = GboardPatchesSettings.preferencesOrNull(context);
            if (coreCe == null) {
                return false;
            }
            Map<String, Object> preserved = capturePreservedKeys(coreCe);
            // Also preserve imported spacebar logo image string if present so imported assets stay intact.
            String savedSpacebarImage = coreCe.getString(
                    GboardSpacebarLogoSettings.PREF_KEY_IMAGE, null);

            clearStoreBothStorages(context, GboardPatchesSettings.PREF_FILE);

            SharedPreferences.Editor restoreEditor = coreCe.edit();
            for (Map.Entry<String, Object> entry : preserved.entrySet()) {
                putEntry(restoreEditor, entry.getKey(), entry.getValue());
            }
            if (savedSpacebarImage != null && !savedSpacebarImage.isEmpty()) {
                restoreEditor.putString(GboardSpacebarLogoSettings.PREF_KEY_IMAGE, savedSpacebarImage);
            }
            restoreEditor.putBoolean(PREF_KEY_V428_DEFAULTS_MIGRATED, true);
            boolean coreOk = restoreEditor.commit();

            for (String storeName : DEDICATED_RESETTABLE_STORES) {
                clearStoreBothStorages(context, storeName);
            }

            // Text Shortcuts: preserve user-authored entries, reset only enabled toggle & mode.
            resetTextShortcutsToggleOnly(context);

            GboardPatchesSettings.ensureDefaults(coreCe);
            GboardLiquidGlassSettings.ensureDefaults(coreCe);
            GboardClipboardSettings.ensureDefaults(context);
            GboardSymbolFooterOrderSettings.ensureDefaults(context);
            GboardSecondToolbarSettings.ensureDefaults(coreCe);
            GboardFrostedGlassSettings.ensureDefaults(coreCe);
            GboardSpacebarLogoSettings.ensureDefaults(coreCe);

            invalidateAllCaches();
            try {
                Class<?> voiceSettings = Class.forName(
                        "dev.electroundead.gboardvoice.VoiceSettings",
                        false, context.getClassLoader());
                voiceSettings.getMethod("resetAllSettings", Context.class).invoke(null, context);
            } catch (Throwable ignored) {
            }
            return coreOk;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to reset all patch settings", t);
            return false;
        }
    }

    public static boolean resetFrostedGlass(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        boolean ok = removeKeysBothStorages(context, GboardPatchesSettings.PREF_FILE, FROSTED_GLASS_KEYS);
        SharedPreferences core = GboardPatchesSettings.preferencesOrNull(context);
        if (core != null) {
            GboardFrostedGlassSettings.ensureDefaults(core);
        }
        return ok;
    }

    public static boolean resetClipboardSettings(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        clearStoreBothStorages(context, GboardClipboardSettings.PREF_FILE);
        clearStoreBothStorages(context, GboardClipboardSettings.LEGACY_PREF_FILE);
        clearStoreBothStorages(context, GboardClipboardContentLimitSettings.PREF_FILE);
        GboardClipboardSettings.ensureDefaults(context);
        return true;
    }

    public static boolean resetSpacebarLogo(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        boolean ok = removeKeysBothStorages(context, GboardPatchesSettings.PREF_FILE, SPACEBAR_LOGO_KEYS);
        SharedPreferences core = GboardPatchesSettings.preferencesOrNull(context);
        if (core != null) {
            GboardSpacebarLogoSettings.ensureDefaults(core);
        }
        return ok;
    }

    public static boolean resetSecondToolbar(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        boolean ok = removeKeysBothStorages(context, GboardPatchesSettings.PREF_FILE, SECOND_TOOLBAR_KEYS);
        SharedPreferences core = GboardPatchesSettings.preferencesOrNull(context);
        if (core != null) {
            GboardSecondToolbarSettings.ensureDefaults(core);
        }
        return ok;
    }

    public static boolean resetKeyEffects(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        return removeKeysBothStorages(context, GboardPatchesSettings.PREF_FILE, KEY_EFFECTS_KEYS);
    }

    /** Shows a confirmation dialog via the host's managed dialog flow before executing a reset. */
    public static void showResetConfirmDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            String title,
            String message,
            String confirmLabel,
            String cancelLabel,
            Runnable onConfirm) {
        if (host == null || host.getContext() == null) {
            return;
        }
        Context ctx = host.getContext();
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            AlertDialog dialog = new AlertDialog.Builder(ctx)
                    .setTitle(title)
                    .setMessage(message)
                    .setNegativeButton(cancelLabel, null)
                    .setPositiveButton(confirmLabel, (d, which) -> {
                        if (onConfirm != null) {
                            onConfirm.run();
                        }
                    })
                    .create();
            dialog.setOnDismissListener(ignored -> onDismiss.run());
            dialog.show();
            return true;
        });
    }

    private static void resetTextShortcutsToggleOnly(Context context) {
        resetTextShortcutsInStore(openCeStore(context, GboardTextShortcutsSettings.PREF_FILE), false);
        resetTextShortcutsInStore(openDeStore(context, GboardTextShortcutsSettings.PREF_FILE), true);
        GboardTextShortcutsSettings.invalidateCache();
    }

    private static void resetTextShortcutsInStore(SharedPreferences prefs, boolean onlyIfNonEmpty) {
        if (prefs == null) {
            return;
        }
        try {
            if (onlyIfNonEmpty && prefs.getAll().isEmpty()) {
                return;
            }
            prefs.edit()
                    .putBoolean(GboardTextShortcutsSettings.KEY_ENABLED,
                            GboardTextShortcutsSettings.DEFAULT_ENABLED)
                    .putInt(GboardTextShortcutsSettings.KEY_EXPANSION_MODE,
                            GboardTextShortcutsSettings.DEFAULT_MODE)
                    .commit();
        } catch (Throwable ignored) {
            // Best-effort per storage contour.
        }
    }

    public static void invalidateAllCaches() {
        try { GboardLiquidGlassSettings.invalidateCache(); } catch (Throwable ignored) { }
        try { GboardFastAccessBarSettings.invalidateCache(); } catch (Throwable ignored) { }
        try { GboardKeySoundsEngine.invalidateCache(); } catch (Throwable ignored) { }
        try { GboardAdvancedVoiceRuntimeSettings.invalidateCachedSnapshot(); } catch (Throwable ignored) { }
        try { GboardTextShortcutsSettings.invalidateCache(); } catch (Throwable ignored) { }
        try { GboardHideLongPressAccentsSettings.invalidateCache(); } catch (Throwable ignored) { }
        try { GboardCursorMagnifierSettings.invalidateCache(); } catch (Throwable ignored) { }
    }

    private static Map<String, Object> capturePreservedKeys(SharedPreferences prefs) {
        Map<String, Object> preserved = new HashMap<>();
        Map<String, ?> all = prefs.getAll();
        for (String key : PRESERVED_CORE_KEYS) {
            if (all.containsKey(key)) {
                preserved.put(key, all.get(key));
            }
        }
        return preserved;
    }

    @SuppressWarnings("unchecked")
    private static void putEntry(SharedPreferences.Editor editor, String key, Object value) {
        if (value instanceof Boolean b) {
            editor.putBoolean(key, b);
        } else if (value instanceof Integer i) {
            editor.putInt(key, i);
        } else if (value instanceof Long l) {
            editor.putLong(key, l);
        } else if (value instanceof Float f) {
            editor.putFloat(key, f);
        } else if (value instanceof String s) {
            editor.putString(key, s);
        } else if (value instanceof Set<?> set) {
            editor.putStringSet(key, (Set<String>) set);
        }
    }

    private static void clearStoreBothStorages(Context context, String storeName) {
        SharedPreferences ce = openCeStore(context, storeName);
        if (ce != null) {
            try { ce.edit().clear().commit(); } catch (Throwable ignored) { }
        }
        SharedPreferences de = openDeStore(context, storeName);
        if (de != null) {
            try {
                if (!de.getAll().isEmpty()) {
                    de.edit().clear().commit();
                }
            } catch (Throwable ignored) { }
        }
    }

    private static boolean removeKeysBothStorages(Context context, String storeName, String[] keys) {
        boolean anyCommitted = false;
        SharedPreferences ce = openCeStore(context, storeName);
        if (ce != null) {
            try {
                SharedPreferences.Editor editor = ce.edit();
                for (String key : keys) {
                    editor.remove(key);
                }
                anyCommitted |= editor.commit();
            } catch (Throwable ignored) { }
        }
        SharedPreferences de = openDeStore(context, storeName);
        if (de != null) {
            try {
                if (!de.getAll().isEmpty()) {
                    SharedPreferences.Editor editor = de.edit();
                    for (String key : keys) {
                        editor.remove(key);
                    }
                    anyCommitted |= editor.commit();
                }
            } catch (Throwable ignored) { }
        }
        return anyCommitted;
    }

    private static SharedPreferences openCeStore(Context context, String storeName) {
        return GboardPatchesSettings.openCeStore(context, storeName);
    }

    private static SharedPreferences openDeStore(Context context, String storeName) {
        return GboardPatchesSettings.openDeStore(context, storeName);
    }
}

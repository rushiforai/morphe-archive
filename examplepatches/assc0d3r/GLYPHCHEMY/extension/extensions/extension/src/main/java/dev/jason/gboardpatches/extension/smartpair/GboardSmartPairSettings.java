package dev.jason.gboardpatches.extension.smartpair;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Preferences for Smart Pair Auto-Close &amp; Wrap Selection.
 *
 * <p>All switches default to ON: the patch is opt-in at the Morphe level, and once it is selected
 * the behaviour it advertises should work without a second trip to Gboard settings. The master
 * switch keeps a single place to turn the whole feature off without rebuilding.</p>
 *
 * <p>Reads go through {@link GboardPatchesSettings#readRuntimeSetting}, so a locked device or a
 * missing store falls back to stock behaviour instead of reaching into storage directly.</p>
 */
public final class GboardSmartPairSettings {
    public static final String PREF_KEY_ENABLED = "pref_smart_pair_enabled";
    public static final String PREF_KEY_AUTO_CLOSE = "pref_smart_pair_auto_close";
    public static final String PREF_KEY_WRAP_SELECTION = "pref_smart_pair_wrap_selection";
    public static final String PREF_KEY_SYMMETRIC_BACKSPACE =
            "pref_smart_pair_symmetric_backspace";

    public static final boolean DEFAULT_ENABLED = true;
    public static final boolean DEFAULT_AUTO_CLOSE = true;
    public static final boolean DEFAULT_WRAP_SELECTION = true;
    public static final boolean DEFAULT_SYMMETRIC_BACKSPACE = true;

    private GboardSmartPairSettings() {
    }

    public static boolean readEnabled(Context context) {
        return read(context, PREF_KEY_ENABLED, DEFAULT_ENABLED);
    }

    public static boolean writeEnabled(Context context, boolean value) {
        return write(context, PREF_KEY_ENABLED, value);
    }

    public static boolean readAutoClose(Context context) {
        return read(context, PREF_KEY_AUTO_CLOSE, DEFAULT_AUTO_CLOSE);
    }

    public static boolean writeAutoClose(Context context, boolean value) {
        return write(context, PREF_KEY_AUTO_CLOSE, value);
    }

    public static boolean readWrapSelection(Context context) {
        return read(context, PREF_KEY_WRAP_SELECTION, DEFAULT_WRAP_SELECTION);
    }

    public static boolean writeWrapSelection(Context context, boolean value) {
        return write(context, PREF_KEY_WRAP_SELECTION, value);
    }

    public static boolean readSymmetricBackspace(Context context) {
        return read(context, PREF_KEY_SYMMETRIC_BACKSPACE, DEFAULT_SYMMETRIC_BACKSPACE);
    }

    public static boolean writeSymmetricBackspace(Context context, boolean value) {
        return write(context, PREF_KEY_SYMMETRIC_BACKSPACE, value);
    }

    private static boolean read(Context context, String key, boolean fallback) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                preferences -> preferences.getBoolean(key, fallback),
                fallback);
    }

    private static boolean write(Context context, String key, boolean value) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().putBoolean(key, value).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }
}

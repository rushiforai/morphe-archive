package dev.jason.gboardpatches.extension.dictationcleaner;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Opt-in settings for the offline dictation filler and stutter cleaner. */
public final class GboardDictationCleanerSettings {
    public static final String PREF_KEY_ENABLED = "pref_dictation_cleaner_enabled";
    public static final String PREF_KEY_CUSTOM_FILLERS = "pref_dictation_cleaner_custom_fillers";
    public static final boolean DEFAULT_ENABLED = false;

    private GboardDictationCleanerSettings() {
    }

    public static boolean isEnabled(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        return preferences != null
                && preferences.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String readCustomFillers(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return "";
        }
        try {
            String value = preferences.getString(PREF_KEY_CUSTOM_FILLERS, "");
            return value == null ? "" : value;
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean writeCustomFillers(Context context, String fillers) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit()
                    .putString(PREF_KEY_CUSTOM_FILLERS, fillers == null ? "" : fillers)
                    .commit();
        } catch (Throwable ignored) {
            return false;
        }
    }
}

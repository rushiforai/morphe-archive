package dev.jason.gboardpatches.extension.textexpander;

import android.content.SharedPreferences;

import java.util.Map;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;

public final class GboardTextExpanderSettings {
    public static final String ENABLED = "pref_text_expander_enabled";
    public static final String SHORTCUTS = "pref_text_expander_shortcuts";
    public static final String SUGGESTIONS = "pref_text_expander_suggestions";
    public static final String PERSONAL_DICTIONARY = "pref_text_expander_personal_dictionary";
    public static final String STRIP_ACCENTS = "pref_text_expander_strip_accents";
    public static final String WRAP_SELECTION = "pref_text_expander_wrap_selection";
    /** Apps the keyboard was opened in, package TAB label per line, newest first. */
    public static final String RECENT_APPS = "pref_text_expander_recent_apps";

    private GboardTextExpanderSettings() { }

    public static boolean personalDictionary(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(PERSONAL_DICTIONARY, false);
    }

    public static boolean stripAccents(SharedPreferences preferences) {
        return preferences == null || preferences.getBoolean(STRIP_ACCENTS, true);
    }

    public static boolean wrapSelection(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(WRAP_SELECTION, false);
    }

    public static Map<String, String> recentApps(SharedPreferences preferences) {
        return GboardManualIncognitoSettings.decodeApps(
                preferences == null ? null : preferences.getString(RECENT_APPS, null));
    }

    public static boolean enabled(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(ENABLED, true);
    }

    public static boolean suggestions(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(SUGGESTIONS, true);
    }

    public static Map<String, String> shortcuts(SharedPreferences preferences) {
        return GboardTextExpander.decode(
                preferences == null ? null : preferences.getString(SHORTCUTS, null));
    }

    public static boolean writeShortcuts(SharedPreferences preferences, Map<String, String> value) {
        return preferences != null && preferences.edit()
                .putString(SHORTCUTS, GboardTextExpander.encode(value)).commit();
    }
}

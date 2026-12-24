package dev.jason.gboardpatches.extension.cursortrackpad;

import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettings;

public final class GboardCursorTrackpadSettings {
    /** Not the key of the original patch: opening its screen stored "off" there. */
    public static final String PREF_KEY_ENABLED = "pref_viet_space_trackpad";
    public static final boolean DEFAULT_ENABLED = true;

    private GboardCursorTrackpadSettings() {
    }

    public static boolean readEnabled(SharedPreferences preferences) {
        // Asked while typing, so without the copy of all settings that readEnabled() makes.
        try {
            return preferences != null && preferences.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        } catch (ClassCastException e) {
            return DEFAULT_ENABLED;
        }
    }

    public static void ensureDefault(SharedPreferences preferences) {
        GboardBooleanFlagSettings.ensureDefault(
                preferences, PREF_KEY_ENABLED, DEFAULT_ENABLED);
    }

    public static boolean writeEnabled(SharedPreferences preferences, boolean enabled) {
        return GboardBooleanFlagSettings.writeEnabled(preferences, PREF_KEY_ENABLED, enabled);
    }
}

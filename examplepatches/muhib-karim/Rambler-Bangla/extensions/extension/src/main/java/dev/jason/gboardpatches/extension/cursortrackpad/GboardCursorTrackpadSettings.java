package dev.jason.gboardpatches.extension.cursortrackpad;

import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettings;

public final class GboardCursorTrackpadSettings {
    public static final String PREF_KEY_ENABLED = "pref_force_cursor_trackpad_mode";
    public static final boolean DEFAULT_ENABLED = false;

    private GboardCursorTrackpadSettings() {}

    public static boolean readEnabled(SharedPreferences p) { return GboardBooleanFlagSettings.readEnabled(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static void ensureDefault(SharedPreferences p) { GboardBooleanFlagSettings.ensureDefault(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean writeEnabled(SharedPreferences p, boolean v) { return GboardBooleanFlagSettings.writeEnabled(p, PREF_KEY_ENABLED, v); }
}

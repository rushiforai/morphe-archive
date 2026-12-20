package dev.jason.gboardpatches.extension.splitkeyboard;

import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettings;

public final class GboardSplitKeyboardSettings {
    public static final String PREF_KEY_ENABLED = "pref_force_split_keyboard_enabled", PREF_KEY_AUTO_SPLIT_ENABLED = "pref_auto_split_keyboard_enabled";
    public static final boolean DEFAULT_ENABLED = true, DEFAULT_AUTO_SPLIT_ENABLED = false;
    private GboardSplitKeyboardSettings() {}
    public static boolean readEnabled(SharedPreferences p) { return GboardBooleanFlagSettings.readEnabled(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static void ensureDefault(SharedPreferences p) {
        GboardBooleanFlagSettings.ensureDefault(p, PREF_KEY_ENABLED, DEFAULT_ENABLED);
        GboardBooleanFlagSettings.ensureDefault(p, PREF_KEY_AUTO_SPLIT_ENABLED, DEFAULT_AUTO_SPLIT_ENABLED);
    }
    public static boolean writeEnabled(SharedPreferences p, boolean v) { return GboardBooleanFlagSettings.writeEnabled(p, PREF_KEY_ENABLED, v); }
    public static boolean readAutoSplitEnabled(SharedPreferences p) { return GboardBooleanFlagSettings.readEnabled(p, PREF_KEY_AUTO_SPLIT_ENABLED, DEFAULT_AUTO_SPLIT_ENABLED); }
    public static boolean writeAutoSplitEnabled(SharedPreferences p, boolean v) { return GboardBooleanFlagSettings.writeEnabled(p, PREF_KEY_AUTO_SPLIT_ENABLED, v); }
}

package dev.jason.gboardpatches.extension.accessibilitylayout;

import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettings;

public final class GboardAccessibilityLayoutSettings {
    public static final String PREF_KEY_ENABLED = "pref_show_accessibility_layout";
    public static final boolean DEFAULT_ENABLED = true;

    private GboardAccessibilityLayoutSettings() {}

    public static boolean readEnabled(SharedPreferences p) { return GboardBooleanFlagSettings.readEnabled(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static void ensureDefault(SharedPreferences p) { GboardBooleanFlagSettings.ensureDefault(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean writeEnabled(SharedPreferences p, boolean v) { return GboardBooleanFlagSettings.writeEnabled(p, PREF_KEY_ENABLED, v); }
}

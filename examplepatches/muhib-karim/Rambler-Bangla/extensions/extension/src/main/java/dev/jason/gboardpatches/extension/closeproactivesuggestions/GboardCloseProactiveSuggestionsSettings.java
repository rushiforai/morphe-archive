package dev.jason.gboardpatches.extension.closeproactivesuggestions;

import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettings;

public final class GboardCloseProactiveSuggestionsSettings {
    public static final String PREF_KEY_ENABLED = "pref_close_proactive_suggestions_access_point_enabled";
    public static final boolean DEFAULT_ENABLED = true;

    private GboardCloseProactiveSuggestionsSettings() {}

    public static boolean readEnabled(SharedPreferences p) {
        try { return GboardBooleanFlagSettings.readEnabled(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
        catch (Throwable ignored) { return false; }
    }

    public static void ensureDefault(SharedPreferences p) {
        try { GboardBooleanFlagSettings.ensureDefault(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
        catch (Throwable ignored) {}
    }

    public static boolean writeEnabled(SharedPreferences p, boolean v) {
        try { return GboardBooleanFlagSettings.writeEnabled(p, PREF_KEY_ENABLED, v); }
        catch (Throwable ignored) { return false; }
    }
}

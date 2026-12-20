package dev.jason.gboardpatches.extension.calculator;

import android.content.Context;
import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardCalculatorSettings {
    public static final String PREF_KEY_ENABLED = "pref_simple_calculator_enabled";
    public static final boolean DEFAULT_ENABLED = false;

    private GboardCalculatorSettings() {}

    public static boolean readEnabled(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        ensureDefault(prefs);
        return readEnabled(prefs);
    }

    static boolean readEnabled(SharedPreferences prefs) {
        if (prefs == null) return false;
        Object raw = prefs.getAll().get(PREF_KEY_ENABLED);
        if (raw instanceof Boolean v) return v;
        if (raw instanceof String s) return "true".equalsIgnoreCase(s) || (!"false".equalsIgnoreCase(s) && DEFAULT_ENABLED);
        return DEFAULT_ENABLED;
    }

    static void ensureDefault(SharedPreferences prefs) {
        if (prefs != null && !prefs.contains(PREF_KEY_ENABLED)) prefs.edit().putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED).commit();
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        return context != null && GboardPatchesSettings.preferences(context).edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
    }
}

package dev.jason.gboardpatches.extension.flagsettings;

import android.content.SharedPreferences;

public final class GboardBooleanFlagSettings {
    private GboardBooleanFlagSettings() {
    }

    public static boolean readEnabled(
            SharedPreferences preferences,
            String preferenceKey,
            boolean defaultEnabled) {
        if (preferences == null || preferenceKey == null || preferenceKey.isEmpty()) {
            return false;
        }
        if (!preferences.contains(preferenceKey)) {
            return defaultEnabled;
        }
        try {
            return preferences.getBoolean(preferenceKey, false);
        } catch (ClassCastException wrongType) {
            try {
                String value = preferences.getString(preferenceKey, null);
                if ("true".equalsIgnoreCase(value)) {
                    return true;
                }
                if ("false".equalsIgnoreCase(value)) {
                    return false;
                }
            } catch (ClassCastException ignored) {
                return false;
            }
            return false;
        }
    }

    public static void ensureDefault(
            SharedPreferences preferences,
            String preferenceKey,
            boolean defaultEnabled) {
        if (preferences == null || preferenceKey == null || preferenceKey.isEmpty()
                || preferences.contains(preferenceKey)) {
            return;
        }
        preferences.edit().putBoolean(preferenceKey, defaultEnabled).commit();
    }

    public static boolean writeEnabled(
            SharedPreferences preferences,
            String preferenceKey,
            boolean enabled) {
        if (preferences == null || preferenceKey == null || preferenceKey.isEmpty()) {
            return false;
        }
        return preferences.edit().putBoolean(preferenceKey, enabled).commit();
    }
}

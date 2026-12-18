package dev.jason.gboardpatches.extension.shiftcase;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardShiftCaseSettings {
    public static final String PREF_KEY_ENABLED = "pref_shift_case_cycling_enabled";
    public static final boolean DEFAULT_ENABLED = true;

    public static final String PREF_KEY_MODE = "pref_shift_case_cycling_mode";
    public static final String MODE_CYCLE = "cycle";
    public static final String MODE_CAPITALIZE = "capitalize";
    public static final String DEFAULT_MODE = MODE_CYCLE;

    private static final long CACHE_TTL_MS = 1000L;
    private static volatile boolean cachedEnabled = DEFAULT_ENABLED;
    private static volatile long cachedEnabledAtMs = -1L;
    private static volatile String cachedMode = DEFAULT_MODE;
    private static volatile long cachedModeAtMs = -1L;

    private GboardShiftCaseSettings() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null || !GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_SHIFT_CASE_CYCLING)) {
            return false;
        }
        long now = SystemClock.uptimeMillis();
        long at = cachedEnabledAtMs;
        if (at >= 0L && (now - at) < CACHE_TTL_MS) {
            return cachedEnabled;
        }
        boolean value = readEnabled(context);
        cachedEnabled = value;
        cachedEnabledAtMs = now;
        return value;
    }

    public static boolean readEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardShiftCaseSettings::readEnabled,
                DEFAULT_ENABLED);
    }

    public static boolean readEnabled(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_ENABLED;
        }
        try {
            return preferences.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        } catch (ClassCastException ignored) {
            return DEFAULT_ENABLED;
        }
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        if (prefs == null) return false;
        try {
            boolean saved = prefs.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
            if (saved) {
                cachedEnabled = enabled;
                cachedEnabledAtMs = SystemClock.uptimeMillis();
            }
            return saved;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static String getMode(Context context) {
        long now = SystemClock.uptimeMillis();
        long at = cachedModeAtMs;
        if (at >= 0L && (now - at) < CACHE_TTL_MS) {
            return cachedMode;
        }
        String value = readMode(context);
        cachedMode = value;
        cachedModeAtMs = now;
        return value;
    }

    public static String readMode(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardShiftCaseSettings::readMode,
                DEFAULT_MODE);
    }

    public static String readMode(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_MODE;
        }
        try {
            return normalizeMode(preferences.getString(PREF_KEY_MODE, DEFAULT_MODE));
        } catch (ClassCastException ignored) {
            return DEFAULT_MODE;
        }
    }

    public static boolean writeMode(Context context, String mode) {
        if (context == null) return false;
        String normalized = normalizeMode(mode);
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        if (prefs == null) return false;
        try {
            boolean saved = prefs.edit().putString(PREF_KEY_MODE, normalized).commit();
            if (saved) {
                cachedMode = normalized;
                cachedModeAtMs = SystemClock.uptimeMillis();
            }
            return saved;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static String normalizeMode(String mode) {
        if (MODE_CAPITALIZE.equals(mode)) {
            return MODE_CAPITALIZE;
        }
        return MODE_CYCLE;
    }
}

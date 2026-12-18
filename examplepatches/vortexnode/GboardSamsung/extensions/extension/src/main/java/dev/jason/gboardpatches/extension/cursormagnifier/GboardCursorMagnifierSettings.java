package dev.jason.gboardpatches.extension.cursormagnifier;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardCursorMagnifierSettings {
    public static final String PREF_KEY_ENABLED = "pref_cursor_magnifier_enabled";
    public static final boolean DEFAULT_ENABLED = true;

    public static final String PREF_KEY_CENTER_LOCK = "pref_cursor_magnifier_center_lock";
    public static final boolean DEFAULT_CENTER_LOCK = false;

    private static final long CACHE_TTL_MS = 1000L;
    private static volatile boolean cachedEnabled = DEFAULT_ENABLED;
    private static volatile long cachedAtMs = -1L;
    private static volatile boolean cachedCenterLocked = DEFAULT_CENTER_LOCK;
    private static volatile long cachedCenterAtMs = -1L;

    private GboardCursorMagnifierSettings() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null || !GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_CURSOR_MAGNIFIER)) {
            return false;
        }
        long now = SystemClock.uptimeMillis();
        long at = cachedAtMs;
        if (at >= 0L && (now - at) < CACHE_TTL_MS) {
            return cachedEnabled;
        }
        boolean value = readEnabled(context);
        cachedEnabled = value;
        cachedAtMs = now;
        return value;
    }

    public static boolean readEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardCursorMagnifierSettings::readEnabled,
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
        if (context == null) {
            return false;
        }
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            boolean saved = preferences.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
            if (saved) {
                cachedEnabled = enabled;
                cachedAtMs = SystemClock.uptimeMillis();
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static boolean isCenterLocked(Context context) {
        if (context == null) {
            return DEFAULT_CENTER_LOCK;
        }
        long now = SystemClock.uptimeMillis();
        long at = cachedCenterAtMs;
        if (at >= 0L && (now - at) < CACHE_TTL_MS) {
            return cachedCenterLocked;
        }
        boolean value = readCenterLocked(context);
        cachedCenterLocked = value;
        cachedCenterAtMs = now;
        return value;
    }

    public static boolean readCenterLocked(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardCursorMagnifierSettings::readCenterLocked,
                DEFAULT_CENTER_LOCK);
    }

    public static boolean readCenterLocked(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_CENTER_LOCK;
        }
        try {
            return preferences.getBoolean(PREF_KEY_CENTER_LOCK, DEFAULT_CENTER_LOCK);
        } catch (ClassCastException ignored) {
            return DEFAULT_CENTER_LOCK;
        }
    }

    public static boolean writeCenterLocked(Context context, boolean centerLocked) {
        if (context == null) {
            return false;
        }
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            boolean saved = preferences.edit().putBoolean(PREF_KEY_CENTER_LOCK, centerLocked).commit();
            if (saved) {
                cachedCenterLocked = centerLocked;
                cachedCenterAtMs = SystemClock.uptimeMillis();
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}

package dev.jason.gboardpatches.extension.toprownumberhints;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Preferences for hiding native 0-9 digit corner hints on top-row letter keys. */
public final class GboardTopRowNumberHintsSettings {
    public static final String PREF_KEY_ENABLED = "pref_hide_top_row_number_hints_enabled";
    public static final boolean DEFAULT_ENABLED = false;

    private static final long CACHE_TTL_MS = 1000L;
    private static volatile boolean cachedEnabled = DEFAULT_ENABLED;
    private static volatile long cachedAtMs = -1L;

    private GboardTopRowNumberHintsSettings() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) {
            return DEFAULT_ENABLED;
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
                GboardTopRowNumberHintsSettings::readEnabled,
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
}

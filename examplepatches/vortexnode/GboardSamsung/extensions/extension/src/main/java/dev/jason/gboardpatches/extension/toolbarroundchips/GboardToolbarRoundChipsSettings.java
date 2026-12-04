package dev.jason.gboardpatches.extension.toolbarroundchips;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Persistent settings for adaptive round icon chips in the top toolbar and the optional fixed
 * Rambler-style circular background behind the menu grid ({@code ⊞}) button.
 * Uses Direct Boot-safe reads via {@link GboardPatchesSettings#readRuntimeSetting} and brief
 * caching to avoid SharedPreferences lookups on every SoftKeyView bind.
 */
public final class GboardToolbarRoundChipsSettings {
    public static final String PREF_KEY_TOOLBAR_ROUND_CHIPS_ENABLED =
            "pref_toolbar_round_chips_enabled";
    public static final boolean DEFAULT_TOOLBAR_ROUND_CHIPS_ENABLED = false;

    public static final String PREF_KEY_MENU_GRID_CHIP_ENABLED =
            "pref_toolbar_round_chips_menu_grid_enabled";
    public static final boolean DEFAULT_MENU_GRID_CHIP_ENABLED = false;

    public static final String PREF_KEY_SMOOTH_SUGGESTIONS_ENABLED =
            "pref_toolbar_round_chips_smooth_suggestions";
    public static final boolean DEFAULT_SMOOTH_SUGGESTIONS_ENABLED = true;

    public static final String PREF_KEY_SMOOTH_SUGGESTIONS_STYLE =
            "pref_toolbar_round_chips_smooth_suggestions_style";
    public static final int SUGGESTION_STYLE_SOFT_WAVE = 0;
    public static final int SUGGESTION_STYLE_BOUNCE = 1;
    public static final int SUGGESTION_STYLE_SHRINK = 2;
    public static final int SUGGESTION_STYLE_GROW = 3;
    public static final int SUGGESTION_STYLE_TILT = 4;
    public static final int SUGGESTION_STYLE_SLIDE = 5;
    public static final int DEFAULT_SMOOTH_SUGGESTIONS_STYLE = SUGGESTION_STYLE_SOFT_WAVE;

    public static final String PREF_KEY_HIDE_SUGGESTION_DIVIDERS =
            "pref_toolbar_round_chips_hide_suggestion_dividers";
    public static final boolean DEFAULT_HIDE_SUGGESTION_DIVIDERS = false;

    private static final long CACHE_TTL_MS = 1000L;

    private static volatile boolean cachedEnabled = DEFAULT_TOOLBAR_ROUND_CHIPS_ENABLED;
    private static volatile long cachedTimestampMs = -1L;

    private static volatile boolean cachedMenuGridEnabled = DEFAULT_MENU_GRID_CHIP_ENABLED;
    private static volatile long cachedMenuGridTimestampMs = -1L;

    private static volatile boolean cachedSmoothSuggestionsEnabled = DEFAULT_SMOOTH_SUGGESTIONS_ENABLED;
    private static volatile long cachedSmoothSuggestionsTimestampMs = -1L;

    private static volatile int cachedSmoothSuggestionsStyle = DEFAULT_SMOOTH_SUGGESTIONS_STYLE;
    private static volatile long cachedSmoothSuggestionsStyleTimestampMs = -1L;

    private static volatile boolean cachedHideSuggestionDividers = DEFAULT_HIDE_SUGGESTION_DIVIDERS;
    private static volatile long cachedHideSuggestionDividersTimestampMs = -1L;

    private GboardToolbarRoundChipsSettings() {}

    public static boolean isEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedEnabled;
        }
        boolean value = readEnabled(context);
        cachedEnabled = value;
        cachedTimestampMs = now;
        return value;
    }

    public static boolean readEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardToolbarRoundChipsSettings::readEnabled,
                DEFAULT_TOOLBAR_ROUND_CHIPS_ENABLED);
    }

    public static boolean readEnabled(SharedPreferences preferences) {
        return readBoolean(
                preferences,
                PREF_KEY_TOOLBAR_ROUND_CHIPS_ENABLED,
                DEFAULT_TOOLBAR_ROUND_CHIPS_ENABLED);
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        if (context == null) return false;
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) return false;
        try {
            boolean saved = preferences.edit()
                    .putBoolean(PREF_KEY_TOOLBAR_ROUND_CHIPS_ENABLED, enabled)
                    .commit();
            if (saved) {
                cachedEnabled = enabled;
                cachedTimestampMs = currentTimeMs();
                GboardToolbarRoundChipsRuntime.onPreferenceChanged(enabled);
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static boolean isMenuGridEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedMenuGridTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedMenuGridEnabled;
        }
        boolean value = readMenuGridEnabled(context);
        cachedMenuGridEnabled = value;
        cachedMenuGridTimestampMs = now;
        return value;
    }

    public static boolean readMenuGridEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardToolbarRoundChipsSettings::readMenuGridEnabled,
                DEFAULT_MENU_GRID_CHIP_ENABLED);
    }

    public static boolean readMenuGridEnabled(SharedPreferences preferences) {
        return readBoolean(
                preferences,
                PREF_KEY_MENU_GRID_CHIP_ENABLED,
                DEFAULT_MENU_GRID_CHIP_ENABLED);
    }

    public static boolean writeMenuGridEnabled(Context context, boolean enabled) {
        if (context == null) return false;
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) return false;
        try {
            boolean saved = preferences.edit()
                    .putBoolean(PREF_KEY_MENU_GRID_CHIP_ENABLED, enabled)
                    .commit();
            if (saved) {
                cachedMenuGridEnabled = enabled;
                cachedMenuGridTimestampMs = currentTimeMs();
                GboardToolbarRoundChipsRuntime.onMenuGridPreferenceChanged(enabled);
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static void invalidateCache() {
        cachedTimestampMs = -1L;
        cachedEnabled = DEFAULT_TOOLBAR_ROUND_CHIPS_ENABLED;
        cachedMenuGridTimestampMs = -1L;
        cachedMenuGridEnabled = DEFAULT_MENU_GRID_CHIP_ENABLED;
        cachedSmoothSuggestionsTimestampMs = -1L;
        cachedSmoothSuggestionsEnabled = DEFAULT_SMOOTH_SUGGESTIONS_ENABLED;
        cachedSmoothSuggestionsStyleTimestampMs = -1L;
        cachedSmoothSuggestionsStyle = DEFAULT_SMOOTH_SUGGESTIONS_STYLE;
        cachedHideSuggestionDividersTimestampMs = -1L;
        cachedHideSuggestionDividers = DEFAULT_HIDE_SUGGESTION_DIVIDERS;
    }

    public static boolean isSmoothSuggestionsEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedSmoothSuggestionsTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedSmoothSuggestionsEnabled;
        }
        boolean value = readSmoothSuggestionsEnabled(context);
        cachedSmoothSuggestionsEnabled = value;
        cachedSmoothSuggestionsTimestampMs = now;
        return value;
    }

    public static boolean readSmoothSuggestionsEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardToolbarRoundChipsSettings::readSmoothSuggestionsEnabled,
                DEFAULT_SMOOTH_SUGGESTIONS_ENABLED);
    }

    public static boolean readSmoothSuggestionsEnabled(SharedPreferences preferences) {
        return readBoolean(
                preferences,
                PREF_KEY_SMOOTH_SUGGESTIONS_ENABLED,
                DEFAULT_SMOOTH_SUGGESTIONS_ENABLED);
    }

    public static boolean writeSmoothSuggestionsEnabled(Context context, boolean enabled) {
        if (context == null) return false;
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) return false;
        try {
            boolean saved = preferences.edit()
                    .putBoolean(PREF_KEY_SMOOTH_SUGGESTIONS_ENABLED, enabled)
                    .commit();
            if (saved) {
                cachedSmoothSuggestionsEnabled = enabled;
                cachedSmoothSuggestionsTimestampMs = currentTimeMs();
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static boolean isHideSuggestionDividersEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedHideSuggestionDividersTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedHideSuggestionDividers;
        }
        boolean value = readHideSuggestionDividersEnabled(context);
        cachedHideSuggestionDividers = value;
        cachedHideSuggestionDividersTimestampMs = now;
        return value;
    }

    public static boolean readHideSuggestionDividersEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardToolbarRoundChipsSettings::readHideSuggestionDividersEnabled,
                DEFAULT_HIDE_SUGGESTION_DIVIDERS);
    }

    public static boolean readHideSuggestionDividersEnabled(SharedPreferences preferences) {
        return readBoolean(
                preferences,
                PREF_KEY_HIDE_SUGGESTION_DIVIDERS,
                DEFAULT_HIDE_SUGGESTION_DIVIDERS);
    }

    public static boolean writeHideSuggestionDividersEnabled(Context context, boolean enabled) {
        if (context == null) return false;
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) return false;
        try {
            boolean saved = preferences.edit()
                    .putBoolean(PREF_KEY_HIDE_SUGGESTION_DIVIDERS, enabled)
                    .commit();
            if (saved) {
                cachedHideSuggestionDividers = enabled;
                cachedHideSuggestionDividersTimestampMs = currentTimeMs();
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static int getSmoothSuggestionsStyle(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedSmoothSuggestionsStyleTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedSmoothSuggestionsStyle;
        }
        int value = readSmoothSuggestionsStyle(context);
        cachedSmoothSuggestionsStyle = value;
        cachedSmoothSuggestionsStyleTimestampMs = now;
        return value;
    }

    public static int readSmoothSuggestionsStyle(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardToolbarRoundChipsSettings::readSmoothSuggestionsStyle,
                DEFAULT_SMOOTH_SUGGESTIONS_STYLE);
    }

    public static int readSmoothSuggestionsStyle(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_SMOOTH_SUGGESTIONS_STYLE;
        }
        Object raw = preferences.getAll().get(PREF_KEY_SMOOTH_SUGGESTIONS_STYLE);
        int val = DEFAULT_SMOOTH_SUGGESTIONS_STYLE;
        if (raw instanceof Integer i) {
            val = i;
        } else if (raw instanceof Number n) {
            val = n.intValue();
        } else if (raw instanceof String s) {
            try { val = Integer.parseInt(s); } catch (NumberFormatException ignored) {}
        }
        return Math.max(SUGGESTION_STYLE_SOFT_WAVE, Math.min(SUGGESTION_STYLE_SLIDE, val));
    }

    public static boolean writeSmoothSuggestionsStyle(Context context, int style) {
        if (context == null) return false;
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) return false;
        int clamped = Math.max(SUGGESTION_STYLE_SOFT_WAVE, Math.min(SUGGESTION_STYLE_SLIDE, style));
        try {
            boolean saved = preferences.edit()
                    .putInt(PREF_KEY_SMOOTH_SUGGESTIONS_STYLE, clamped)
                    .commit();
            if (saved) {
                cachedSmoothSuggestionsStyle = clamped;
                cachedSmoothSuggestionsStyleTimestampMs = currentTimeMs();
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static boolean readBoolean(
            SharedPreferences preferences, String key, boolean defaultValue) {
        if (preferences == null) {
            return defaultValue;
        }
        Object raw = preferences.getAll().get(key);
        if (raw == null && !preferences.contains(key)) {
            return defaultValue;
        }
        if (raw instanceof Boolean value) {
            return value;
        }
        if (raw instanceof String value) {
            if ("true".equalsIgnoreCase(value)) return true;
            if ("false".equalsIgnoreCase(value)) return false;
        }
        return defaultValue;
    }

    private static long currentTimeMs() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.nanoTime() / 1_000_000L;
        }
    }
}

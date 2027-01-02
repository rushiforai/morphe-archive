package dev.jason.gboardpatches.extension.spacebargesture;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettings;

/**
 * Persistent settings for the Samsung Spacebar Gestures & Language section.
 * All runtime reads go through {@link GboardPatchesSettings#readRuntimeSetting} for Direct Boot
 * safety and cache values briefly to avoid SharedPreferences lookups on every touch or key bind.
 */
public final class GboardSpacebarGestureSettings {
    public static final String PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_ENABLED =
            "pref_spacebar_language_swipe_enabled";
    public static final boolean DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED = true;

    public static final String PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_MODE =
            "pref_spacebar_language_swipe_mode";
    public static final String SWIPE_MODE_SAMSUNG = "samsung";
    public static final String SWIPE_MODE_GBOARD = "gboard";
    public static final String SWIPE_MODE_FREE = "free";
    public static final String DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE = SWIPE_MODE_SAMSUNG;

    public static final String PREF_KEY_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED =
            "pref_spacebar_language_chevrons_enabled";
    public static final boolean DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED = false;

    public static final String PREF_KEY_HIDE_LANGUAGE_SWITCH_KEY =
            "pref_hide_language_switch_key";
    public static final boolean DEFAULT_HIDE_LANGUAGE_SWITCH_KEY = false;

    public static final String PREF_KEY_SPACEBAR_LONG_PRESS_MODE =
            "pref_spacebar_long_press_mode";
    public static final String LONG_PRESS_MODE_CURSOR = "cursor";
    public static final String LONG_PRESS_MODE_WEB_SEARCH = "web_search";
    public static final String LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR = "web_search_or_cursor";
    public static final String DEFAULT_SPACEBAR_LONG_PRESS_MODE = LONG_PRESS_MODE_CURSOR;

    public static final String PREF_KEY_SPACEBAR_SEARCH_APP =
            "pref_spacebar_search_app";
    public static final String SEARCH_APP_AUTO = "auto";
    public static final String DEFAULT_SPACEBAR_SEARCH_APP = SEARCH_APP_AUTO;

    public static final String PREF_KEY_SPACEBAR_HIDDEN_SEARCH_APPS =
            "pref_spacebar_hidden_search_apps";

    public static final String PREF_KEY_PER_APP_LANGUAGE_MEMORY_ENABLED =
            "pref_per_app_language_memory_enabled";
    public static final boolean DEFAULT_PER_APP_LANGUAGE_MEMORY_ENABLED = false;

    private static final long CACHE_TTL_MS = 1000L;

    private static volatile boolean cachedPerAppLanguageMemory =
            DEFAULT_PER_APP_LANGUAGE_MEMORY_ENABLED;
    private static volatile long cachedPerAppLanguageMemoryTimestampMs = -1L;

    private static volatile boolean cachedSwipeEnabled = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED;
    private static volatile long cachedSwipeTimestampMs = -1L;

    private static volatile String cachedSwipeMode = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE;
    private static volatile long cachedSwipeModeTimestampMs = -1L;

    private static volatile boolean cachedChevronsEnabled =
            DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED;
    private static volatile long cachedChevronsTimestampMs = -1L;

    private static volatile boolean cachedHideGlobeKey = DEFAULT_HIDE_LANGUAGE_SWITCH_KEY;
    private static volatile long cachedHideGlobeTimestampMs = -1L;

    private static volatile String cachedLongPressMode = DEFAULT_SPACEBAR_LONG_PRESS_MODE;
    private static volatile long cachedLongPressModeTimestampMs = -1L;

    private static volatile String cachedSearchApp = DEFAULT_SPACEBAR_SEARCH_APP;
    private static volatile long cachedSearchAppTimestampMs = -1L;

    private GboardSpacebarGestureSettings() {
    }

    public static boolean isSpacebarLanguageSwipeEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedSwipeTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedSwipeEnabled;
        }
        boolean value = readSpacebarLanguageSwipeEnabled(context);
        cachedSwipeEnabled = value;
        cachedSwipeTimestampMs = now;
        return value;
    }

    public static boolean readSpacebarLanguageSwipeEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readSpacebarLanguageSwipeEnabled,
                DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED);
    }

    public static boolean readSpacebarLanguageSwipeEnabled(SharedPreferences preferences) {
        return readBoolean(
                preferences,
                PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_ENABLED,
                DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED);
    }

    public static boolean writeSpacebarLanguageSwipeEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_ENABLED, enabled);
        if (saved) {
            cachedSwipeEnabled = enabled;
            cachedSwipeTimestampMs = currentTimeMs();
        }
        return saved;
    }

    public static String getSpacebarLanguageSwipeMode(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedSwipeModeTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedSwipeMode;
        }
        String value = readSpacebarLanguageSwipeMode(context);
        cachedSwipeMode = value;
        cachedSwipeModeTimestampMs = now;
        return value;
    }

    public static String readSpacebarLanguageSwipeMode(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readSpacebarLanguageSwipeMode,
                DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE);
    }

    public static String readSpacebarLanguageSwipeMode(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE;
        }
        Object raw = preferences.getAll().get(PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_MODE);
        if (raw instanceof String value) {
            return normalizeSwipeMode(value);
        }
        return DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE;
    }

    public static boolean writeSpacebarLanguageSwipeMode(Context context, String mode) {
        String normalized = normalizeSwipeMode(mode);
        boolean saved = writeString(context, PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_MODE, normalized);
        if (saved) {
            cachedSwipeMode = normalized;
            cachedSwipeModeTimestampMs = currentTimeMs();
        }
        return saved;
    }

    public static String normalizeSwipeMode(String mode) {
        if (SWIPE_MODE_SAMSUNG.equals(mode)
                || SWIPE_MODE_GBOARD.equals(mode)
                || SWIPE_MODE_FREE.equals(mode)) {
            return mode;
        }
        return DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE;
    }

    public static boolean isSpacebarLanguageChevronsEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedChevronsTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) return cachedChevronsEnabled;
        boolean value = readSpacebarLanguageChevronsEnabled(context);
        cachedChevronsEnabled = value;
        cachedChevronsTimestampMs = now;
        return value;
    }

    public static boolean readSpacebarLanguageChevronsEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readSpacebarLanguageChevronsEnabled,
                DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED);
    }

    public static boolean readSpacebarLanguageChevronsEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED,
                DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED);
    }

    public static boolean writeSpacebarLanguageChevronsEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED, enabled);
        if (saved) {
            cachedChevronsEnabled = enabled;
            cachedChevronsTimestampMs = currentTimeMs();
            GboardSpacebarChevronRuntime.onChevronsPreferenceChanged(enabled);
            if (GboardSpacebarLogoSettings.snapshot(context).enabled) {
                GboardSpacebarLogoSettings.refreshRuntime(context);
            }
        }
        return saved;
    }

    public static boolean isHideLanguageSwitchKeyEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedHideGlobeTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedHideGlobeKey;
        }
        boolean value = readHideLanguageSwitchKeyEnabled(context);
        cachedHideGlobeKey = value;
        cachedHideGlobeTimestampMs = now;
        return value;
    }

    public static boolean readHideLanguageSwitchKeyEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readHideLanguageSwitchKeyEnabled,
                DEFAULT_HIDE_LANGUAGE_SWITCH_KEY);
    }

    public static boolean readHideLanguageSwitchKeyEnabled(SharedPreferences preferences) {
        return readBoolean(
                preferences,
                PREF_KEY_HIDE_LANGUAGE_SWITCH_KEY,
                DEFAULT_HIDE_LANGUAGE_SWITCH_KEY);
    }

    public static boolean writeHideLanguageSwitchKeyEnabled(Context context, boolean hidden) {
        boolean saved = writeBoolean(context, PREF_KEY_HIDE_LANGUAGE_SWITCH_KEY, hidden);
        if (saved) {
            cachedHideGlobeKey = hidden;
            cachedHideGlobeTimestampMs = currentTimeMs();
            GboardSpacebarGlobeKeyRuntime.onHidePreferenceChanged(hidden);
        }
        return saved;
    }

    public static String getSpacebarLongPressMode(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedLongPressModeTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedLongPressMode;
        }
        String value = readSpacebarLongPressMode(context);
        cachedLongPressMode = value;
        cachedLongPressModeTimestampMs = now;
        return value;
    }

    public static String readSpacebarLongPressMode(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readSpacebarLongPressMode,
                DEFAULT_SPACEBAR_LONG_PRESS_MODE);
    }

    public static String readSpacebarLongPressMode(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_SPACEBAR_LONG_PRESS_MODE;
        }
        Object raw = preferences.getAll().get(PREF_KEY_SPACEBAR_LONG_PRESS_MODE);
        if (raw instanceof String value) {
            return normalizeLongPressMode(value);
        }
        return DEFAULT_SPACEBAR_LONG_PRESS_MODE;
    }

    public static boolean writeSpacebarLongPressMode(Context context, String mode) {
        String normalized = normalizeLongPressMode(mode);
        boolean saved = writeString(context, PREF_KEY_SPACEBAR_LONG_PRESS_MODE, normalized);
        if (saved) {
            cachedLongPressMode = normalized;
            cachedLongPressModeTimestampMs = currentTimeMs();
        }
        return saved;
    }

    public static boolean isSpacebarSelectedTextSearchEnabled(Context context) {
        return LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR.equals(getSpacebarLongPressMode(context));
    }

    public static boolean readSpacebarSelectedTextSearchEnabled(Context context) {
        return LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR.equals(readSpacebarLongPressMode(context));
    }

    public static boolean writeSpacebarSelectedTextSearchEnabled(Context context, boolean enabled) {
        return writeSpacebarLongPressMode(
                context,
                enabled ? LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR : LONG_PRESS_MODE_CURSOR);
    }

    public static String normalizeLongPressMode(String mode) {
        if (LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR.equals(mode)
                || LONG_PRESS_MODE_WEB_SEARCH.equals(mode)) {
            return LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR;
        }
        return DEFAULT_SPACEBAR_LONG_PRESS_MODE;
    }

    public static String getSpacebarSearchApp(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedSearchAppTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedSearchApp;
        }
        String value = readSpacebarSearchApp(context);
        cachedSearchApp = value;
        cachedSearchAppTimestampMs = now;
        return value;
    }

    public static String readSpacebarSearchApp(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readSpacebarSearchApp,
                DEFAULT_SPACEBAR_SEARCH_APP);
    }

    public static String readSpacebarSearchApp(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_SPACEBAR_SEARCH_APP;
        }
        Object raw = preferences.getAll().get(PREF_KEY_SPACEBAR_SEARCH_APP);
        if (raw instanceof String value) {
            return normalizeSearchApp(value);
        }
        return DEFAULT_SPACEBAR_SEARCH_APP;
    }

    public static boolean writeSpacebarSearchApp(Context context, String packageName) {
        String normalized = normalizeSearchApp(packageName);
        boolean saved = writeString(context, PREF_KEY_SPACEBAR_SEARCH_APP, normalized);
        if (saved) {
            cachedSearchApp = normalized;
            cachedSearchAppTimestampMs = currentTimeMs();
        }
        return saved;
    }

    public static String normalizeSearchApp(String packageName) {
        if (packageName == null || packageName.isBlank() || SEARCH_APP_AUTO.equals(packageName)) {
            return SEARCH_APP_AUTO;
        }
        String trimmed = packageName.trim();
        if (trimmed.matches("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+")) {
            return trimmed;
        }
        return SEARCH_APP_AUTO;
    }

    public static java.util.Set<String> readHiddenSearchApps(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readHiddenSearchApps,
                java.util.Collections.emptySet());
    }

    public static java.util.Set<String> readHiddenSearchApps(SharedPreferences preferences) {
        if (preferences == null) {
            return java.util.Collections.emptySet();
        }
        Object raw = preferences.getAll().get(PREF_KEY_SPACEBAR_HIDDEN_SEARCH_APPS);
        if (!(raw instanceof String encoded) || encoded.isBlank()) {
            return java.util.Collections.emptySet();
        }
        java.util.Set<String> result = new java.util.LinkedHashSet<>();
        for (String part : encoded.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty() && trimmed.matches("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+")) {
                result.add(trimmed);
            }
        }
        return result;
    }

    public static boolean writeHiddenSearchApps(Context context, java.util.Set<String> packages) {
        java.util.List<String> sorted = new java.util.ArrayList<>();
        if (packages != null) {
            for (String pkg : packages) {
                if (pkg != null) {
                    String trimmed = pkg.trim();
                    if (!trimmed.isEmpty()
                            && trimmed.matches("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+")
                            && !sorted.contains(trimmed)) {
                        sorted.add(trimmed);
                    }
                }
            }
        }
        java.util.Collections.sort(sorted);
        return writeString(context, PREF_KEY_SPACEBAR_HIDDEN_SEARCH_APPS,
                String.join(",", sorted));
    }

    public static boolean hideSearchApp(Context context, String packageName) {
        String normalized = normalizeSearchApp(packageName);
        if (SEARCH_APP_AUTO.equals(normalized)) {
            return false;
        }
        java.util.Set<String> hidden = new java.util.LinkedHashSet<>(readHiddenSearchApps(context));
        if (!hidden.add(normalized)) {
            return true;
        }
        boolean saved = writeHiddenSearchApps(context, hidden);
        if (saved && normalized.equals(readSpacebarSearchApp(context))) {
            writeSpacebarSearchApp(context, SEARCH_APP_AUTO);
        }
        return saved;
    }

    public static boolean restoreAllHiddenSearchApps(Context context) {
        return writeHiddenSearchApps(context, java.util.Collections.emptySet());
    }

    public static boolean isPerAppLanguageMemoryEnabled(Context context) {
        long now = currentTimeMs();
        long cachedAt = cachedPerAppLanguageMemoryTimestampMs;
        if (cachedAt >= 0L && (now - cachedAt) < CACHE_TTL_MS) {
            return cachedPerAppLanguageMemory;
        }
        boolean value = readPerAppLanguageMemoryEnabled(context);
        cachedPerAppLanguageMemory = value;
        cachedPerAppLanguageMemoryTimestampMs = now;
        return value;
    }

    public static boolean readPerAppLanguageMemoryEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardSpacebarGestureSettings::readPerAppLanguageMemoryEnabled,
                DEFAULT_PER_APP_LANGUAGE_MEMORY_ENABLED);
    }

    public static boolean readPerAppLanguageMemoryEnabled(SharedPreferences preferences) {
        return readBoolean(
                preferences,
                PREF_KEY_PER_APP_LANGUAGE_MEMORY_ENABLED,
                DEFAULT_PER_APP_LANGUAGE_MEMORY_ENABLED);
    }

    public static boolean writePerAppLanguageMemoryEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_PER_APP_LANGUAGE_MEMORY_ENABLED, enabled);
        if (saved) {
            cachedPerAppLanguageMemory = enabled;
            cachedPerAppLanguageMemoryTimestampMs = currentTimeMs();
            GboardPerAppLanguageRuntime.resetSessionState();
        }
        return saved;
    }

    public static void invalidateCache() {
        cachedPerAppLanguageMemoryTimestampMs = -1L;
        cachedPerAppLanguageMemory = DEFAULT_PER_APP_LANGUAGE_MEMORY_ENABLED;
        GboardPerAppLanguageStore.invalidateCache();
        cachedSwipeTimestampMs = -1L;
        cachedSwipeModeTimestampMs = -1L;
        cachedChevronsTimestampMs = -1L;
        cachedHideGlobeTimestampMs = -1L;
        cachedLongPressModeTimestampMs = -1L;
        cachedSearchAppTimestampMs = -1L;
        cachedSwipeEnabled = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED;
        cachedSwipeMode = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE;
        cachedChevronsEnabled = DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED;
        cachedHideGlobeKey = DEFAULT_HIDE_LANGUAGE_SWITCH_KEY;
        cachedLongPressMode = DEFAULT_SPACEBAR_LONG_PRESS_MODE;
        cachedSearchApp = DEFAULT_SPACEBAR_SEARCH_APP;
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
            if ("true".equalsIgnoreCase(value)) {
                return true;
            }
            if ("false".equalsIgnoreCase(value)) {
                return false;
            }
        }
        return defaultValue;
    }

    static boolean writeString(Context context, String key, String value) {
        if (context == null) {
            return false;
        }
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().putString(key, value).commit();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static boolean writeBoolean(Context context, String key, boolean value) {
        if (context == null) {
            return false;
        }
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().putBoolean(key, value).commit();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static long currentTimeMs() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.nanoTime() / 1_000_000L;
        }
    }
}

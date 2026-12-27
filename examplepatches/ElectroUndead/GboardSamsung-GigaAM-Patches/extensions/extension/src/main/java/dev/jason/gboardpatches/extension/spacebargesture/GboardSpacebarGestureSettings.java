package dev.jason.gboardpatches.extension.spacebargesture;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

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

    private static final String PREF_LONG_PRESS_ACTION = "pref_spacebar_long_press_action";
    private static final String PREF_SEARCH_BROWSER = "pref_spacebar_search_browser";
    private static final String PREF_HIDDEN_BROWSERS = "pref_spacebar_hidden_browsers";
    static final String CURSOR_CONTROL = "cursor_control";
    static final String WEB_SEARCH = "web_search";
    static final String SEARCH_AND_CURSOR = "web_search_and_cursor";

    private static final long CACHE_TTL_MS = 1000L;

    private static volatile boolean cachedSwipeEnabled = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED;
    private static volatile long cachedSwipeTimestampMs = -1L;

    private static volatile String cachedSwipeMode = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE;
    private static volatile long cachedSwipeModeTimestampMs = -1L;

    private static volatile boolean cachedChevronsEnabled =
            DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED;
    private static volatile long cachedChevronsTimestampMs = -1L;

    private static volatile boolean cachedHideGlobeKey = DEFAULT_HIDE_LANGUAGE_SWITCH_KEY;
    private static volatile long cachedHideGlobeTimestampMs = -1L;

    private GboardSpacebarGestureSettings() {
    }

    static String readLongPressAction(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(context,
                prefs -> normalizeAction(prefs.getString(PREF_LONG_PRESS_ACTION, CURSOR_CONTROL)),
                CURSOR_CONTROL);
    }

    static boolean writeLongPressAction(Context context, String action) {
        return writeString(context, PREF_LONG_PRESS_ACTION, normalizeAction(action));
    }

    private static String normalizeAction(String action) {
        return WEB_SEARCH.equals(action) || SEARCH_AND_CURSOR.equals(action)
                ? action : CURSOR_CONTROL;
    }

    static boolean useSearchGesture(String action, String selectedText) {
        return WEB_SEARCH.equals(action)
                || (SEARCH_AND_CURSOR.equals(action) && selectedText != null);
    }

    static String readSearchBrowser(Context context) {
        String browser = GboardPatchesSettings.readRuntimeSetting(context,
                prefs -> prefs.getString(PREF_SEARCH_BROWSER, ""), "");
        return "system_default".equals(browser) ? "" : browser;
    }

    static Set<String> hiddenBrowsers(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(context,
                prefs -> new HashSet<>(prefs.getStringSet(PREF_HIDDEN_BROWSERS, Collections.emptySet())),
                Collections.emptySet());
    }

    static boolean writeSearchBrowser(Context context, String browser) {
        return updateBrowser(context, browser, false);
    }

    static boolean hideSearchBrowser(Context context, String browser) {
        return updateBrowser(context, browser, true);
    }

    private static boolean updateBrowser(Context context, String browser, boolean hide) {
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        if (prefs == null) return false;
        try {
            Set<String> hidden = new HashSet<>(prefs.getStringSet(
                    PREF_HIDDEN_BROWSERS, Collections.emptySet()));
            SharedPreferences.Editor edit = prefs.edit();
            if (hide) {
                hidden.add(browser);
                if (browser.equals(prefs.getString(PREF_SEARCH_BROWSER, ""))) {
                    edit.remove(PREF_SEARCH_BROWSER);
                }
            } else {
                hidden.remove(browser);
                edit.putString(PREF_SEARCH_BROWSER, browser);
            }
            return edit.putStringSet(PREF_HIDDEN_BROWSERS, hidden).commit();
        } catch (RuntimeException unavailable) {
            return false;
        }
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

    public static void invalidateCache() {
        cachedSwipeTimestampMs = -1L;
        cachedSwipeModeTimestampMs = -1L;
        cachedChevronsTimestampMs = -1L;
        cachedHideGlobeTimestampMs = -1L;
        cachedSwipeEnabled = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED;
        cachedSwipeMode = DEFAULT_SPACEBAR_LANGUAGE_SWIPE_MODE;
        cachedChevronsEnabled = DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED;
        cachedHideGlobeKey = DEFAULT_HIDE_LANGUAGE_SWITCH_KEY;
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

    private static boolean writeString(Context context, String key, String value) {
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

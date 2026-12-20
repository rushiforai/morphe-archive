package dev.jason.gboardpatches.extension.websearch;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import java.net.URI;

@SuppressLint("ApplySharedPref")
public final class GboardFloatingWebSearchSettings {
    public static final String PREF_KEY_ENABLED = "pref_floating_web_search_enabled",
            PREF_KEY_START_PAGE_MODE = "pref_floating_web_search_start_page_mode",
            PREF_KEY_CUSTOM_START_PAGE_URL = "pref_floating_web_search_custom_start_page_url",
            PREF_KEY_INITIAL_HEIGHT_PERCENT = "pref_floating_web_search_initial_height_percent",
            PREF_KEY_BROWSER_PROVIDER = "pref_floating_web_search_browser_provider",
            START_PAGE_GOOGLE = "google", START_PAGE_DUCKDUCKGO = "duckduckgo",
            START_PAGE_BING = "bing", START_PAGE_CUSTOM = "custom", BROWSER_SYSTEM_DEFAULT = "system_default",
            GOOGLE_URL = "https://www.google.com/", DUCKDUCKGO_URL = "https://duckduckgo.com/", BING_URL = "https://www.bing.com/",
            DEFAULT_START_PAGE_MODE = START_PAGE_GOOGLE, DEFAULT_CUSTOM_START_PAGE_URL = GOOGLE_URL,
            DEFAULT_BROWSER_PROVIDER = BROWSER_SYSTEM_DEFAULT;
    public static final boolean DEFAULT_ENABLED = true;
    public static final int DEFAULT_INITIAL_HEIGHT_PERCENT = 100;
    public static final int[] ALLOWED_HEIGHT_PERCENTAGES = {100, 90, 80, 70, 60, 50};
    private static final String LEGACY_PREF_KEY_ENABLED = "pref_inline_web_search_enabled";

    private GboardFloatingWebSearchSettings() {}

    public static GboardFloatingWebSearchSettingsSnapshot readSnapshotOrNull(SharedPreferences prefs) {
        Boolean enabled = readEnabledOrNull(prefs);
        if (enabled == null) return null;
        String mode = readStartPageMode(prefs), customUrl = readCustomStartPageUrl(prefs);
        return new GboardFloatingWebSearchSettingsSnapshot(enabled, mode, resolveStartPageUrl(mode, customUrl),
                customUrl, readInitialHeightPercent(prefs), readBrowserProvider(prefs));
    }

    public static Boolean readEnabledOrNull(SharedPreferences prefs) {
        if (prefs == null) return null;
        Object raw = prefs.getAll().get(PREF_KEY_ENABLED);
        if (raw == null && !prefs.contains(PREF_KEY_ENABLED)) {
            raw = prefs.getAll().get(LEGACY_PREF_KEY_ENABLED);
            if (raw == null && !prefs.contains(LEGACY_PREF_KEY_ENABLED)) return DEFAULT_ENABLED;
        }
        if (raw instanceof Boolean b) return b;
        if (raw instanceof String s) return "true".equalsIgnoreCase(s) ? Boolean.TRUE : ("false".equalsIgnoreCase(s) ? Boolean.FALSE : null);
        return null;
    }

    public static String readStartPageMode(SharedPreferences p) {
        String v = readString(p, PREF_KEY_START_PAGE_MODE, DEFAULT_START_PAGE_MODE);
        return isStartPageMode(v) ? v : DEFAULT_START_PAGE_MODE;
    }

    public static String readCustomStartPageUrl(SharedPreferences p) {
        String v = readString(p, PREF_KEY_CUSTOM_START_PAGE_URL, DEFAULT_CUSTOM_START_PAGE_URL);
        return isAllowedHttpsUrl(v) ? v : DEFAULT_CUSTOM_START_PAGE_URL;
    }

    public static int readInitialHeightPercent(SharedPreferences p) {
        Object raw = p == null ? null : p.getAll().get(PREF_KEY_INITIAL_HEIGHT_PERCENT);
        int v = DEFAULT_INITIAL_HEIGHT_PERCENT;
        if (raw instanceof Number n) v = n.intValue();
        else if (raw instanceof String s) try { v = Integer.parseInt(s); } catch (NumberFormatException ignored) {}
        return isAllowedHeightPercent(v) ? v : DEFAULT_INITIAL_HEIGHT_PERCENT;
    }

    public static String readBrowserProvider(SharedPreferences p) {
        String v = readString(p, PREF_KEY_BROWSER_PROVIDER, DEFAULT_BROWSER_PROVIDER);
        return isBrowserProviderValue(v) ? v : DEFAULT_BROWSER_PROVIDER;
    }

    public static String resolveStartPageUrl(String mode, String customUrl) {
        if (START_PAGE_DUCKDUCKGO.equals(mode)) return DUCKDUCKGO_URL;
        if (START_PAGE_BING.equals(mode)) return BING_URL;
        return START_PAGE_CUSTOM.equals(mode) && isAllowedHttpsUrl(customUrl) ? customUrl : GOOGLE_URL;
    }

    public static boolean isAllowedHttpsUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return false;
        try {
            URI uri = URI.create(rawUrl);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    public static boolean isAllowedHeightPercent(int v) {
        for (int a : ALLOWED_HEIGHT_PERCENTAGES) if (v == a) return true;
        return false;
    }

    public static boolean isStartPageMode(String v) {
        return START_PAGE_GOOGLE.equals(v) || START_PAGE_DUCKDUCKGO.equals(v) || START_PAGE_BING.equals(v) || START_PAGE_CUSTOM.equals(v);
    }

    public static boolean isBrowserProviderValue(String v) {
        return BROWSER_SYSTEM_DEFAULT.equals(v) || (v != null && v.matches("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+"));
    }

    public static void ensureDefaults(SharedPreferences prefs) {
        if (prefs == null) return;
        SharedPreferences.Editor ed = prefs.edit();
        boolean changed = false;
        if (!prefs.contains(PREF_KEY_ENABLED)) { Boolean leg = readEnabledOrNull(prefs); ed.putBoolean(PREF_KEY_ENABLED, leg != null ? leg : DEFAULT_ENABLED); changed = true; }
        if (!prefs.contains(PREF_KEY_START_PAGE_MODE)) { ed.putString(PREF_KEY_START_PAGE_MODE, DEFAULT_START_PAGE_MODE); changed = true; }
        if (!prefs.contains(PREF_KEY_CUSTOM_START_PAGE_URL)) { ed.putString(PREF_KEY_CUSTOM_START_PAGE_URL, DEFAULT_CUSTOM_START_PAGE_URL); changed = true; }
        if (!prefs.contains(PREF_KEY_INITIAL_HEIGHT_PERCENT)) { ed.putInt(PREF_KEY_INITIAL_HEIGHT_PERCENT, DEFAULT_INITIAL_HEIGHT_PERCENT); changed = true; }
        if (!prefs.contains(PREF_KEY_BROWSER_PROVIDER)) { ed.putString(PREF_KEY_BROWSER_PROVIDER, DEFAULT_BROWSER_PROVIDER); changed = true; }
        if (changed) ed.commit();
    }

    private static String readString(SharedPreferences p, String k, String def) {
        Object raw = p == null ? null : p.getAll().get(k);
        return raw instanceof String s ? s : def;
    }
}

package dev.jason.gboardpatches.extension.spacebargesture;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Compact LRU-bounded per-app language storage persisted in GboardPatches runtime preferences
 * (Direct Boot safe and automatically included in settings backup/reset).
 */
public final class GboardPerAppLanguageStore {
    public static final String PREF_KEY_PER_APP_LANGUAGE_MAP = "pref_per_app_language_map";
    static final int MAX_ENTRIES = 100;

    private static final Object LOCK = new Object();
    private static LinkedHashMap<String, String> cache;

    private GboardPerAppLanguageStore() {
    }

    public static String get(Context context, String packageName) {
        String key = sanitizeToken(packageName);
        if (context == null || key == null) {
            return null;
        }
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            return cache.get(key);
        }
    }

    public static void put(Context context, String packageName, String languageTag) {
        String key = sanitizeToken(packageName);
        String value = GboardSpacebarLanguageNavigator.normalizeLanguageTag(languageTag);
        if (context == null || key == null || value == null) {
            return;
        }
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            String existing = cache.get(key);
            if (value.equals(existing)) {
                // Touch LRU recency in memory without unnecessary disk writes if already most recent.
                return;
            }
            putWithLru(cache, key, value, MAX_ENTRIES);
            persistLocked(context);
        }
    }

    public static void remove(Context context, String packageName) {
        String key = sanitizeToken(packageName);
        if (context == null || key == null) {
            return;
        }
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            if (cache.remove(key) != null) {
                persistLocked(context);
            }
        }
    }

    public static int count(Context context) {
        if (context == null) {
            return 0;
        }
        synchronized (LOCK) {
            ensureLoadedLocked(context);
            return cache.size();
        }
    }

    public static void clear(Context context) {
        synchronized (LOCK) {
            if (cache != null) {
                cache.clear();
            } else {
                cache = new LinkedHashMap<>(16, 0.75f, true);
            }
            if (context != null) {
                GboardSpacebarGestureSettings.writeString(
                        context, PREF_KEY_PER_APP_LANGUAGE_MAP, "");
            }
        }
    }

    public static void invalidateCache() {
        synchronized (LOCK) {
            cache = null;
        }
    }

    static LinkedHashMap<String, String> parseMap(String serialized) {
        LinkedHashMap<String, String> map = new LinkedHashMap<>(16, 0.75f, true);
        if (serialized == null || serialized.isEmpty()) {
            return map;
        }
        String[] lines = serialized.split("\n");
        for (String line : lines) {
            int eq = line.indexOf('=');
            if (eq <= 0 || eq >= line.length() - 1) {
                continue;
            }
            String pkg = sanitizeToken(line.substring(0, eq));
            String tag = GboardSpacebarLanguageNavigator.normalizeLanguageTag(line.substring(eq + 1));
            if (pkg != null && tag != null) {
                putWithLru(map, pkg, tag, MAX_ENTRIES);
            }
        }
        return map;
    }

    static String serializeMap(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String pkg = sanitizeToken(entry.getKey());
            String tag = GboardSpacebarLanguageNavigator.normalizeLanguageTag(entry.getValue());
            if (pkg == null || tag == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(pkg).append('=').append(tag);
        }
        return sb.toString();
    }

    static void putWithLru(
            LinkedHashMap<String, String> map, String key, String value, int maxEntries) {
        map.put(key, value);
        while (map.size() > maxEntries) {
            String eldestKey = map.keySet().iterator().next();
            map.remove(eldestKey);
        }
    }

    static String sanitizeToken(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.indexOf('\n') >= 0 || trimmed.indexOf('=') >= 0) {
            return null;
        }
        return trimmed;
    }

    private static void ensureLoadedLocked(Context context) {
        if (cache != null) {
            return;
        }
        String raw = GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardPerAppLanguageStore::readRaw,
                "");
        cache = parseMap(raw);
    }

    private static String readRaw(SharedPreferences prefs) {
        if (prefs == null) {
            return "";
        }
        Object raw = prefs.getAll().get(PREF_KEY_PER_APP_LANGUAGE_MAP);
        return raw instanceof String s ? s : "";
    }

    private static void persistLocked(Context context) {
        GboardSpacebarGestureSettings.writeString(
                context, PREF_KEY_PER_APP_LANGUAGE_MAP, serializeMap(cache));
    }
}

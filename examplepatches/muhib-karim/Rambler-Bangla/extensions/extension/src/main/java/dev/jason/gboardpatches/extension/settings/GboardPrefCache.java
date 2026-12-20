package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.ref.WeakReference;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Listener-invalidated Direct-Boot-aware preference cache bound to {@link GboardPatchesSettings}
 * without direct storage calls, preserving {@code GboardSettingsAccessArchitectureTest} compliance.
 */
public final class GboardPrefCache {
    private static final Object ABSENT = new Object();
    private static final ConcurrentHashMap<String, Object> CACHE = new ConcurrentHashMap<>();
    private static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER =
            (prefs, key) -> {
                if (key == null) CACHE.clear();
                else CACHE.remove(key);
            };
    private static volatile WeakReference<Context> ownerRef;
    private static volatile SharedPreferences boundPrefs;
    private static volatile boolean boundUnlocked;

    private GboardPrefCache() {}

    private static SharedPreferences resolve(Context context) {
        if (context == null) return null;
        boolean unlocked = GboardPatchesSettings.isUserUnlocked(context);
        Context app = context.getApplicationContext();
        Context keyCtx = app != null ? app : context;
        WeakReference<Context> ref = ownerRef;
        SharedPreferences cur = boundPrefs;
        if (cur != null && ref != null && ref.get() == keyCtx && boundUnlocked == unlocked) {
            return cur;
        }
        synchronized (GboardPrefCache.class) {
            ref = ownerRef;
            cur = boundPrefs;
            if (cur != null && ref != null && ref.get() == keyCtx && boundUnlocked == unlocked) {
                return cur;
            }
            SharedPreferences next = GboardPatchesSettings.preferencesOrNull(context);
            if (cur != next) {
                if (cur != null) {
                    try { cur.unregisterOnSharedPreferenceChangeListener(LISTENER); } catch (Throwable ignored) {}
                }
                CACHE.clear();
                if (next != null) {
                    try { next.registerOnSharedPreferenceChangeListener(LISTENER); } catch (Throwable ignored) {}
                }
            }
            boundPrefs = next;
            ownerRef = new WeakReference<>(keyCtx);
            boundUnlocked = unlocked;
            return next;
        }
    }

    public static boolean getBoolean(Context context, String key, boolean fallback) {
        Object cached = CACHE.get(key);
        if (cached instanceof Boolean b && matchesUnlocked(context)) return b;
        SharedPreferences prefs = resolve(context);
        if (prefs == null) return fallback;
        boolean value = prefs.getBoolean(key, fallback);
        CACHE.put(key, prefs.contains(key) ? Boolean.valueOf(value) : ABSENT);
        return value;
    }

    public static int getInt(Context context, String key, int fallback) {
        Object cached = CACHE.get(key);
        if (cached instanceof Integer n && matchesUnlocked(context)) return n;
        SharedPreferences prefs = resolve(context);
        if (prefs == null) return fallback;
        int value = prefs.getInt(key, fallback);
        CACHE.put(key, prefs.contains(key) ? Integer.valueOf(value) : ABSENT);
        return value;
    }

    public static String getString(Context context, String key, String fallback) {
        Object cached = CACHE.get(key);
        if (cached != null && matchesUnlocked(context)) {
            return cached == ABSENT ? fallback : (String) cached;
        }
        SharedPreferences prefs = resolve(context);
        if (prefs == null) return fallback;
        if (!prefs.contains(key)) {
            CACHE.put(key, ABSENT);
            return fallback;
        }
        String value = prefs.getString(key, fallback);
        CACHE.put(key, value != null ? value : ABSENT);
        return value;
    }

    public static void invalidateKey(String key) {
        if (key == null) CACHE.clear();
        else CACHE.remove(key);
    }

    public static synchronized void clearForTesting() {
        SharedPreferences cur = boundPrefs;
        if (cur != null) {
            try { cur.unregisterOnSharedPreferenceChangeListener(LISTENER); } catch (Throwable ignored) {}
        }
        boundPrefs = null;
        ownerRef = null;
        CACHE.clear();
    }

    private static boolean matchesUnlocked(Context context) {
        return boundPrefs != null && boundUnlocked == GboardPatchesSettings.isUserUnlocked(context);
    }
}

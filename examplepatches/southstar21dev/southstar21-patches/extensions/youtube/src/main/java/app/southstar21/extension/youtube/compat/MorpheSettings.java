package app.southstar21.extension.youtube.compat;

import android.util.Log;

import java.lang.reflect.Method;

import app.southstar21.extension.youtube.YouTubeHooks;

/**
 * Morphe Patches' settings through their own objects, which keep the values in memory: for the settings
 * menu, long after their start up. What has to be known before that comes from
 * {@link app.southstar21.extension.shared.compat.MorphePreferences}. Never throws.
 */
final class MorpheSettings {
    /** Holds every Morphe Patches setting for YouTube: loading it registers them all. */
    static final String SETTINGS_CLASS = "app.morphe.extension.youtube.settings.Settings";
    private static final String SETTING_CLASS = "app.morphe.extension.shared.settings.Setting";

    private static boolean looked;
    private static Method fromPath;
    private static Method get;
    private static Method save;

    private MorpheSettings() {
    }

    /** What their setting {@code key} is at, in words ("true", an option's name), or {@code fallback} if they don't have it. */
    static String value(String key, String fallback) {
        try {
            Object setting = find(key);
            Object value = setting == null ? null : get.invoke(setting);
            return value != null ? value.toString() : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    /** Sets their switch {@code key}, as their own menu does. */
    static void set(String key, boolean on) {
        try {
            Object setting = find(key);
            if (setting != null) save.invoke(setting, on);
        } catch (Throwable t) {
            Log.e(YouTubeHooks.TAG, "Morphe Patches' " + key + " couldn't be set", t);
        }
    }

    private static Object find(String key) throws Exception {
        look();
        return fromPath == null ? null : fromPath.invoke(null, key);
    }

    private static synchronized void look() {
        if (looked) return;
        looked = true;
        try {
            ClassLoader loader = MorpheSettings.class.getClassLoader();
            Class.forName(SETTINGS_CLASS, true, loader);
            Class<?> setting = Class.forName(SETTING_CLASS, true, loader);
            get = setting.getMethod("get");
            save = setting.getMethod("save", Object.class);
            fromPath = setting.getMethod("getSettingFromPath", String.class);
        } catch (Throwable t) {
            Log.w(YouTubeHooks.TAG, "Morphe Patches' settings can't be read", t);
        }
    }
}

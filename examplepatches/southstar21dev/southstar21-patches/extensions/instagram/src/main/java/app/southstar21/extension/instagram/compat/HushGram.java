package app.southstar21.extension.instagram.compat;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.lang.reflect.Method;

import app.southstar21.extension.instagram.settings.Settings;

/**
 * Reads HushGram's settings, when its patches are in the same Instagram, so the menu can say
 * which of them clash with these patches, and turns one off when asked to from the menu.
 * <p>
 * HushGram keeps its switches in {@code morphe_prefs} under {@code hushgram_} keys and doesn't
 * store a value equal to its default, so a missing key means the default. Which of its patches
 * were applied is answered by its {@code SettingsStatus} class, one static method per patch.
 */
final class HushGram {
    private static final String STATUS_CLASS = "app.hushgram.extension.instagram.settings.SettingsStatus";
    private static final String ENTRY_CLASS = "app.hushgram.extension.instagram.settings.SettingsEntry";
    /** Holds every HushGram setting as a static field, so loading it registers them all. */
    private static final String SETTINGS_CLASS = "app.hushgram.extension.instagram.settings.Settings";
    private static final String SETTING_CLASS = "app.hushgram.extension.shared.settings.Setting";
    private static final String PREFERENCES = "morphe_prefs";

    private static volatile Class<?> status;
    private static volatile boolean looked;
    private static volatile Boolean safeModeFile;
    /** Its status methods, looked up once: they're asked on every focus and settings change. */
    private static final java.util.Map<String, Method> methods = new java.util.concurrent.ConcurrentHashMap<>();

    private HushGram() {
    }

    /** Whether HushGram's patches are in this Instagram. */
    static boolean installed() {
        return statusClass() != null;
    }

    /**
     * HushGram paused, or in safe mode: every switch of it reads as off until Instagram restarts,
     * so nothing it does can clash.
     */
    static boolean paused() {
        if (bool("hushgram_paused", false) || bool("hushgram_safe_mode", false)) return true;
        return safeModeFile();
    }

    /**
     * HushGram's safe mode file, looked for once per launch: safe mode lasts until a restart, and
     * this runs on the main thread each time Instagram gets focus.
     */
    private static boolean safeModeFile() {
        if (safeModeFile != null) return safeModeFile;
        Context context = Settings.applicationOrNull();
        if (context == null) return false;
        boolean found;
        try {
            File dir = context.getExternalFilesDir(null);
            found = dir != null && new File(dir, "hushgram-safe-mode").exists();
        } catch (Throwable t) {
            found = false;
        }
        safeModeFile = found;
        return found;
    }

    /** Whether the HushGram patch behind {@code statusMethod} was applied. */
    static boolean inBuild(String statusMethod) {
        Class<?> c = statusClass();
        if (c == null) return false;
        try {
            Method method = methods.get(statusMethod);
            if (method == null) {
                method = c.getMethod(statusMethod);
                methods.put(statusMethod, method);
            }
            return Boolean.TRUE.equals(method.invoke(null));
        } catch (Throwable t) {
            return false;
        }
    }

    /** Opens HushGram's settings screen over {@code activity}. False if that didn't work. */
    static boolean openSettings(android.app.Activity activity) {
        try {
            Class<?> entry = Class.forName(ENTRY_CLASS, true, HushGram.class.getClassLoader());
            Object shown = entry.getMethod("open", android.app.Activity.class).invoke(null, activity);
            return Boolean.TRUE.equals(shown);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Puts HushGram's setting {@code key} back to its default (off). Goes through HushGram's own
     * setting, so the value it keeps in memory changes too. If that can't be found, the key is
     * removed from its preferences, which HushGram reads as the default after a restart.
     */
    static boolean reset(String key) {
        ClassLoader loader = HushGram.class.getClassLoader();
        try {
            Class.forName(SETTINGS_CLASS, true, loader);
            Class<?> setting = Class.forName(SETTING_CLASS, true, loader);
            Object found = setting.getMethod("getSettingFromPath", String.class).invoke(null, key);
            if (found != null) {
                setting.getMethod("resetToDefault").invoke(found);
                return true;
            }
        } catch (Throwable ignored) {
            // Falls back to the preferences.
        }
        SharedPreferences prefs = preferences();
        return prefs != null && prefs.edit().remove(key).commit();
    }

    static boolean bool(String key, boolean defaultValue) {
        SharedPreferences prefs = preferences();
        if (prefs == null) return defaultValue;
        try {
            return prefs.getBoolean(key, defaultValue);
        } catch (ClassCastException e) {
            return defaultValue;
        }
    }

    static String string(String key, String defaultValue) {
        SharedPreferences prefs = preferences();
        if (prefs == null) return defaultValue;
        try {
            String value = prefs.getString(key, defaultValue);
            return value == null ? defaultValue : value;
        } catch (ClassCastException e) {
            return defaultValue;
        }
    }

    static int integer(String key, int defaultValue) {
        SharedPreferences prefs = preferences();
        if (prefs == null) return defaultValue;
        try {
            // Its whole numbers may be stored as text, like the ones it had before.
            Object value = prefs.getAll().get(key);
            return value == null ? defaultValue : Integer.parseInt(value.toString());
        } catch (Throwable t) {
            return defaultValue;
        }
    }

    static SharedPreferences preferences() {
        Context context = Settings.applicationOrNull();
        return context == null ? null : context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static Class<?> statusClass() {
        if (!looked) {
            Class<?> found;
            try {
                found = Class.forName(STATUS_CLASS, false, HushGram.class.getClassLoader());
            } catch (Throwable t) {
                found = null;
            }
            status = found;
            looked = true;
        }
        return status;
    }
}

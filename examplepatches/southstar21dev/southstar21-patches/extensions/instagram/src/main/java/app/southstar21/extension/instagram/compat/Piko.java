package app.southstar21.extension.instagram.compat;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.southstar21.extension.instagram.settings.Settings;

/**
 * Reads Piko's settings, when its patches are in the same Instagram, so the menu can say which
 * of them clash with these patches, and turns one off when asked to from the menu.
 * <p>
 * Piko keeps its switches in {@code piko_settings}, read through its own {@code SharedPref}
 * class each time they're used. Unlike HushGram, a missing key means the setting's default,
 * which can be on, so turning one off stores an explicit off value. Which of its patches were
 * applied is answered by its {@code SettingsStatus} class, one static flag per patch.
 * <p>
 * Everything goes through reflection and fails quietly: Piko's names aren't ours to rely on.
 */
final class Piko {
    private static final String STATUS_CLASS = "app.morphe.extension.instagram.settings.SettingsStatus";
    /** Piko's own store; its package is Piko's, so finding it tells Piko apart from other sources. */
    private static final String PREF_CLASS = "app.morphe.extension.crimera.sharedPreference.SharedPref";
    private static final String HOOK_CLASS = "app.morphe.extension.instagram.settings.ActivityHook";
    private static final String FRAGMENT_HOOK_CLASS =
            "app.morphe.extension.instagram.settings.preference.fragments.FragmentHook";
    static final String PREFERENCES = "piko_settings";

    private static volatile Class<?> status;
    private static volatile Class<?> store;
    private static volatile boolean looked;

    private Piko() {
    }

    /** Whether Piko's patches are in this Instagram. */
    static boolean installed() {
        look();
        return status != null && store != null;
    }

    /**
     * Whether the Piko patch behind {@code flag} was applied. Piko fills its flags in from its
     * Application.onCreate, and Look asks earlier, while Instagram starts. Until then this says yes
     * and the switch Piko stores decides: a switch of a patch that wasn't applied is never turned on.
     */
    static boolean inBuild(String flag) {
        if (!installed()) return false;
        try {
            // Add settings is in every Piko build: its flag is set once Piko has loaded the rest.
            if (!status.getField("addSettings").getBoolean(null)) return true;
            Field field = status.getField(flag);
            return field.getBoolean(null);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Turns Piko's switch {@code key} off. Goes through Piko's own store, so whatever it keeps
     * of the value changes too; if that can't be found, writes the preference directly, which
     * Piko reads the next time it looks.
     */
    static boolean turnOff(String key) {
        SharedPreferences prefs = preferences();
        if (prefs == null) return false;
        try {
            // A newer Piko that stores something else under this key would break on a boolean.
            Object stored = prefs.getAll().get(key);
            if (stored != null && !(stored instanceof Boolean)) return false;
        } catch (Throwable t) {
            return false;
        }
        if (installed()) {
            try {
                Method set = store.getMethod("setBooleanPref", String.class, Boolean.class);
                if (Boolean.TRUE.equals(set.invoke(null, key, Boolean.FALSE))) return true;
            } catch (Throwable ignored) {
                // Falls back to the preferences.
            }
        }
        return prefs.edit().putBoolean(key, false).commit();
    }

    /**
     * Stores {@code value} for Piko's text setting {@code key}, which Piko reads from its
     * preferences each time it's used. False if something else is stored under the key.
     */
    static boolean putString(String key, String value) {
        SharedPreferences prefs = preferences();
        if (prefs == null) return false;
        try {
            Object stored = prefs.getAll().get(key);
            if (stored != null && !(stored instanceof String)) return false;
        } catch (Throwable t) {
            return false;
        }
        return prefs.edit().putString(key, value).commit();
    }

    /** Opens Piko's settings over {@code activity}. False if that didn't work. */
    static boolean openSettings(Activity activity) {
        ClassLoader loader = Piko.class.getClassLoader();
        try {
            // What Piko's own settings buttons call.
            Class.forName(FRAGMENT_HOOK_CLASS, true, loader).getMethod("startSettings").invoke(null);
            return true;
        } catch (Throwable ignored) {
            // Falls back to Piko's settings screen intent.
        }
        try {
            Method create = Class.forName(HOOK_CLASS, true, loader).getDeclaredMethod("createProxyIntent", Context.class);
            create.setAccessible(true);
            Object intent = create.invoke(null, activity);
            if (!(intent instanceof Intent)) return false;
            activity.startActivity((Intent) intent);
            return true;
        } catch (Throwable t) {
            return false;
        }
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

    static SharedPreferences preferences() {
        Context context = Settings.applicationOrNull();
        return context == null ? null : context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static void look() {
        if (looked) return;
        ClassLoader loader = Piko.class.getClassLoader();
        try {
            Class<?> foundStatus = Class.forName(STATUS_CLASS, false, loader);
            Class<?> foundStore = Class.forName(PREF_CLASS, false, loader);
            status = foundStatus;
            store = foundStore;
        } catch (Throwable t) {
            status = null;
            store = null;
        }
        // Last: whoever sees it set sees both classes too.
        looked = true;
    }
}

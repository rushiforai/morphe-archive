/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

import android.content.Context;
import android.content.SharedPreferences;

import app.jellyfinsta.extension.instagram.constants.Constants;
import app.morphe.extension.shared.Utils;

public final class SharedPref {
    private static volatile SharedPreferences cachedPrefs;

    private SharedPref() {}

    private static SharedPreferences prefs() {
        SharedPreferences current = cachedPrefs;
        if (current != null) return current;
        Context context = Utils.getContext();
        if (context == null) return null;
        synchronized (SharedPref.class) {
            if (cachedPrefs == null) {
                cachedPrefs = context.getSharedPreferences(Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE);
            }
            return cachedPrefs;
        }
    }

    public static boolean getBooleanPref(BooleanSetting setting) {
        SharedPreferences p = prefs();
        if (p == null) return setting.defaultValue;
        return p.getBoolean(setting.key, setting.defaultValue);
    }

    public static boolean setBooleanPref(String key, boolean val) {
        SharedPreferences p = prefs();
        if (p == null) return false;
        p.edit().putBoolean(key, val).apply();
        return true;
    }

    public static String getStringPref(StringSetting setting) {
        return getStringPref(setting.key, setting.defaultValue);
    }

    public static String getStringPref(String key, String defaultValue) {
        SharedPreferences p = prefs();
        if (p == null) return defaultValue;
        String value = p.getString(key, defaultValue);
        return (value == null || value.trim().isEmpty()) ? defaultValue : value;
    }

    public static boolean setStringPref(String key, String val) {
        SharedPreferences p = prefs();
        if (p == null) return false;
        p.edit().putString(key, val).apply();
        return true;
    }

    public static boolean flush() {
        SharedPreferences p = prefs();
        if (p == null) return true;
        return p.edit().commit();
    }
}

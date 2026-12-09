package io.github.shreeyansb.extension.solidexplorer;

import android.content.SharedPreferences;
import android.util.Log;

import pl.solidexplorer.SEApp;

/**
 * Reads the settings added by the patches. They are stored in the preferences of the app,
 * so the settings screen of the app can change them.
 */
final class Settings {
    private static final String TAG = "MorpheSolidExplorer";

    private Settings() {
    }

    static boolean getBoolean(String key, boolean defaultValue) {
        try {
            SharedPreferences preferences = SEApp.getPreferences();
            return preferences == null ? defaultValue : preferences.getBoolean(key, defaultValue);
        } catch (Throwable ex) {
            Log.e(TAG, "Could not read setting: " + key, ex);
            return defaultValue;
        }
    }

    /**
     * @return The value of the setting, or null if it was not set.
     */
    static String getString(String key) {
        try {
            SharedPreferences preferences = SEApp.getPreferences();
            return preferences == null ? null : preferences.getString(key, null);
        } catch (Throwable ex) {
            Log.e(TAG, "Could not read setting: " + key, ex);
            return null;
        }
    }

    /**
     * Replaces the value of a setting with a new setting.
     */
    static void migrate(String oldKey, String newKey, String newValue) {
        try {
            SharedPreferences preferences = SEApp.getPreferences();
            if (preferences != null) {
                preferences.edit().putString(newKey, newValue).remove(oldKey).apply();
            }
        } catch (Throwable ex) {
            Log.e(TAG, "Could not change setting: " + newKey, ex);
        }
    }
}

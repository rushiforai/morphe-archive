/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.settings;

import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

public final class PreferenceMigrations {
    private static final String VERSION_KEY = "morphe_preferences_version";
    private static final int VERSION = 0;

    private PreferenceMigrations() {
    }

    public static void migrate(SharedPreferences preferences) {
        if (!preferences.contains(VERSION_KEY)) {
            preferences.edit().putInt(VERSION_KEY, VERSION).apply();
        }
    }

    public static void prepareRestore(JSONObject backup) throws JSONException {
        if (!backup.has(VERSION_KEY)) backup.put(VERSION_KEY, VERSION);
    }
}

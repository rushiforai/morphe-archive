package io.github.kelsios.artistfix;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashMap;
import java.util.Map;

/** The switches in the settings. All of them are on until the user turns them off, except the log. */
final class Prefs {

    static final String ENABLED = "enabled";
    static final String HINTS = "hints";
    static final String DOT = "dot";
    static final String AHEAD = "ahead";
    static final String MOBILE = "mobile";
    static final String ONE_PROFILE = "one_profile";
    /** The detailed log. Not among those that are exported, because it is only for finding a problem here. */
    static final String LOG = "log";
    private static final String[] ALL = {ENABLED, HINTS, DOT, AHEAD, MOBILE, ONE_PROFILE};

    private static final String FILE = "tidal_artist_fix";
    private static volatile SharedPreferences prefs;

    private Prefs() {
    }

    static void init(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static boolean isOn(String key) {
        SharedPreferences stored = prefs;
        boolean normally = !LOG.equals(key);
        return stored == null ? normally : stored.getBoolean(key, normally);
    }

    static void set(String key, boolean on) {
        SharedPreferences stored = prefs;
        if (stored != null) {
            stored.edit().putBoolean(key, on).apply();
        }
    }

    static Map<String, Boolean> all() {
        Map<String, Boolean> out = new LinkedHashMap<>();
        for (String key : ALL) {
            out.put(key, isOn(key));
        }
        return out;
    }

    /** Only takes over what this version knows. */
    static void setAll(Map<String, Boolean> values) {
        for (String key : ALL) {
            Boolean on = values.get(key);
            if (on != null) {
                set(key, on);
            }
        }
    }
}

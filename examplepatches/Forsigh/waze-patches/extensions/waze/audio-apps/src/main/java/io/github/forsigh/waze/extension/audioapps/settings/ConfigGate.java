package io.github.forsigh.waze.extension.audioapps.settings;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Answers "is this config override still wanted?" for the smali blocks the config patch injects.
 *
 * <p>The blocks used to return a constant, which meant a patched row could only be undone by building
 * again. Each one now asks here first: {@code null} means the row is off and Waze's own value must be
 * used, anything else is the forced value. The row list, including the value it forces, is emitted
 * into {@code com.waze.ConfigManager.uaRows()} at patch time, so this class never guesses what a
 * build contains.
 *
 * <p>Reads are cached: these getters sit on hot paths, and the row list is fixed for the life of the
 * process. The switch itself is read per call so a change takes effect on the next restart without
 * any bookkeeping here.
 */
public final class ConfigGate {

    private static final String TAG = "ForsighConfigGate";

    /** key -> {type, forcedValue}; null until the first question. */
    private static Map<String, String[]> rows;

    private ConfigGate() {
    }

    /** True when the row that owns [key] is still on. Unknown keys stay on: that is the old behaviour. */
    public static boolean isOn(String key) {
        try {
            return ForsighSettings.flag("cfg_" + key, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static Boolean boolOrNull(String key) {
        String[] row = row(key);
        if (row == null || !isOn(key)) {
            return null;
        }
        String chosen = ForsighSettings.value(key);
        return Boolean.valueOf("true".equalsIgnoreCase(chosen == null ? row[1] : chosen));
    }

    public static Long longOrNull(String key) {
        String[] row = row(key);
        if (row == null || !isOn(key)) {
            return null;
        }
        String chosen = ForsighSettings.value(key);
        try {
            return Long.valueOf(chosen == null ? row[1] : chosen);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String stringOrNull(String key) {
        String[] row = row(key);
        if (row == null || !isOn(key)) {
            return null;
        }
        String chosen = ForsighSettings.value(key);
        if (chosen != null) {
            // A chosen value is rare and worth one line: it proves the getter that Waze actually
            // calls is answering with the panel's pick, not the value baked at patch time.
            Log.i(TAG, "value " + key + " = " + chosen);
        }
        return chosen == null ? row[1] : chosen;
    }

    private static String[] row(String key) {
        Map<String, String[]> current = rows();
        return current == null ? null : current.get(key);
    }

    private static synchronized Map<String, String[]> rows() {
        if (rows != null) {
            return rows;
        }
        Map<String, String[]> parsed = new HashMap<>();
        try {
            Class<?> manager = Class.forName("com.waze.ConfigManager");
            Object raw = manager.getMethod("uaRows").invoke(null);
            if (raw instanceof String) {
                JSONArray array = new JSONArray((String) raw);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject row = array.optJSONObject(i);
                    if (row == null) {
                        continue;
                    }
                    JSONArray keys = row.optJSONArray("keys");
                    for (int k = 0; keys != null && k < keys.length(); k++) {
                        JSONObject entry = keys.optJSONObject(k);
                        if (entry == null) {
                            continue;
                        }
                        parsed.put(entry.optString("key"),
                                new String[]{entry.optString("type"), entry.optString("value")});
                    }
                }
            }
        } catch (Throwable t) {
            // No config patch in this build, or an older build without the row list. Leaving the map
            // empty means every gate returns null and the forced values never apply - which is the
            // same as those rows not being built in.
            Log.i(TAG, "no row list in this build: " + t.getClass().getSimpleName());
        }
        rows = parsed;
        return rows;
    }

    /** Row list for the panel: one entry per patch that forces config keys. */
    public static String rowList() {
        try {
            Class<?> manager = Class.forName("com.waze.ConfigManager");
            Object raw = manager.getMethod("uaRows").invoke(null);
            return raw instanceof String ? (String) raw : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}

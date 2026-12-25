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
    private static volatile Map<String, String[]> rows;

    private ConfigGate() {
    }

    /** True when the row that owns [key] is still on. Unknown keys stay on: that is the old behaviour. */
    public static boolean isOn(String key) {
        try {
            // Keys of the driving assistant follow its own switches (off by default), not a patch row.
            Boolean drive = io.github.forsigh.waze.extension.audioapps.drive.DriveConfig.gate(key);
            if (drive != null) return drive;
        } catch (Throwable ignored) {
            // no driving assistant in this build
        }
        try {
            return ForsighSettings.flag("cfg_" + key, defaultOn(key));
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Whether [key]'s row applies before the user has touched its switch. */
    public static boolean defaultOn(String key) {
        String[] row = row(key);
        return row == null || row.length < 3 || !"0".equals(row[2]);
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
        if (chosen != null && !chosen.equals(LOGGED.put(key, chosen))) {
            // A chosen value is rare and worth one line: it proves the getter that Waze actually
            // calls is answering with the chosen value, not the value baked at patch time. Once per
            // value: this getter sits on hot paths.
            Log.i(TAG, "value " + key + " = " + chosen);
        }
        return chosen == null ? row[1] : chosen;
    }

    /*
     * The native sync writes a forced value into Waze's native config store, and Waze saves that store.
     * Leaving the key alone once its row is off kept the forced value for good: with "Keyboard while
     * driving" off, the 999 km/h threshold stayed and the "don't type while driving" warning never came
     * back. So the sync asks here: the forced value while the row is on, Waze's own default once when
     * the row has just been turned off (only for a key this build wrote), then nothing.
     */

    public static Boolean nativeBool(String key) {
        Object value = nativeValue(key, boolOrNull(key));
        return value instanceof Boolean ? (Boolean) value : null;
    }

    public static Long nativeLong(String key) {
        Object value = nativeValue(key, longOrNull(key));
        return value instanceof Long ? (Long) value : null;
    }

    public static String nativeString(String key) {
        Object value = nativeValue(key, stringOrNull(key));
        return value instanceof String ? (String) value : null;
    }

    private static Object nativeValue(String key, Object forced) {
        try {
            String mark = "nw_" + key;
            boolean written = ForsighSettings.flag(mark, false);
            if (forced != null) {
                if (!written) {
                    ForsighSettings.storeFlag(mark, true);
                }
                return forced;
            }
            if (!written) {
                return null;
            }
            ForsighSettings.storeFlag(mark, false);
            Object config = Class.forName("com.waze.config.ConfigValues").getField(key).get(null);
            // com.waze.config.f.f(): the value the config falls back to, as declared in ConfigValues.
            java.lang.reflect.Method fallback = Class.forName("com.waze.config.f").getDeclaredMethod("f");
            fallback.setAccessible(true);
            Object value = fallback.invoke(config);
            Log.i(TAG, "row off: " + key + " back to Waze's default " + value);
            return value;
        } catch (Throwable t) {
            Log.w(TAG, "native value for " + key + ": " + t);
            return null;
        }
    }

    /** Last chosen value logged per key, so the getter logs a change once instead of every read. */
    private static final Map<String, String> LOGGED = new java.util.concurrent.ConcurrentHashMap<>();

    /*
     * Waze's own settings rows write through ConfigManager's setters, and the injected block at the
     * top of each setter reports the write here. Without this, a forced key undid the user's choice:
     * the row moved, then the getter (and the native write on the next config sync) put the patch's
     * value back - "Zoom automatique" switched itself on again after every restart. The choice is
     * kept as the row's chosen value, which the getter and the native writes already honour.
     */

    public static void userSetBool(String key, boolean value) {
        userSet(key, String.valueOf(value));
    }

    public static void userSetLong(String key, long value) {
        userSet(key, String.valueOf(value));
    }

    public static void userSetString(String key, String value) {
        userSet(key, value);
    }

    private static void userSet(String key, String value) {
        try {
            String[] row = row(key);
            if (value == null || row == null || !isOn(key) || drivingAssistantKey(key)) {
                return;
            }
            String chosen = ForsighSettings.value(key);
            if (same(row[0], chosen == null ? row[1] : chosen, value)) {
                return; // our own native write, or no change
            }
            ForsighSettings.storeValue(key, value);
            Log.i(TAG, "kept the choice made in Waze: " + key + " = " + value);
        } catch (Throwable ignored) {
            // a settings write must never fail because of us
        }
    }

    /** The driving assistant's keys follow its own switches; Waze writing them is not a user choice. */
    private static boolean drivingAssistantKey(String key) {
        try {
            return io.github.forsigh.waze.extension.audioapps.drive.DriveConfig.gate(key) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean same(String type, String current, String written) {
        if ("bool".equals(type)) {
            return "true".equalsIgnoreCase(current) == "true".equalsIgnoreCase(written);
        }
        if ("long".equals(type)) {
            try {
                return Long.parseLong(current) == Long.parseLong(written);
            } catch (Throwable ignored) {
                return false;
            }
        }
        return written.equals(current);
    }

    private static String[] row(String key) {
        Map<String, String[]> current = rows();
        return current == null ? null : current.get(key);
    }

    private static Map<String, String[]> rows() {
        Map<String, String[]> current = rows;
        if (current != null) {
            return current;
        }
        synchronized (ConfigGate.class) {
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
                                    new String[]{entry.optString("type"), entry.optString("value"),
                                            row.optBoolean("default", true) ? "1" : "0"});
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

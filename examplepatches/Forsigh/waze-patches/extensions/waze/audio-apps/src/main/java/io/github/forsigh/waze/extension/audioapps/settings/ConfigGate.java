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
        if (ForsighSettings.KEY_GOOGLE_TRAFFIC.equals("cfg_" + key) && !stockTrafficHidden) {
            return false;
        }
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

    /** True while the Google traffic layer is drawn; Waze's own layer is hidden only then. */
    private static volatile boolean stockTrafficHidden;

    /**
     * Called by the Google traffic extension when its layer appears on or leaves the map (offline, a
     * failed download, a wide zoom, the switch off): Waze's own traffic goes and comes back with it.
     */
    public static void hideStockTraffic(boolean hidden) {
        stockTrafficHidden = hidden;
        try {
            Class.forName("com.waze.ConfigManager").getMethod("uaNativeOverrides").invoke(null);
            Log.i(TAG, "Waze's own traffic " + (hidden ? "hidden" : "back"));
        } catch (Throwable t) {
            Log.w(TAG, "stock traffic: " + t);
        }
    }

    /** Whether [key]'s row applies before the user has touched its switch. */
    public static boolean defaultOn(String key) {
        String[] row = row(key);
        return row == null || row.length < 3 || !"0".equals(row[2]);
    }

    public static Boolean boolOrNull(String key) {
        String[] row = row(key);
        if (row == null || !isOn(key) || Boolean.TRUE.equals(READING.get())) {
            return null;
        }
        String chosen = ForsighSettings.value(key);
        return Boolean.valueOf("true".equalsIgnoreCase(chosen == null ? row[1] : chosen));
    }

    public static Long longOrNull(String key) {
        String[] row = row(key);
        if (row == null || !isOn(key) || Boolean.TRUE.equals(READING.get())) {
            return null;
        }
        String chosen = ForsighSettings.value(key);
        try {
            return Long.valueOf(chosen == null ? row[1] : chosen);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Whether Waze's service is to be in the foreground: Waze's own answer, or always while the keep alive row is on. */
    public static boolean foreground(boolean wanted) {
        return wanted || longOrNull("CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT_MS") != null;
    }

    public static String stringOrNull(String key) {
        String[] row = row(key);
        if (row == null || !isOn(key) || Boolean.TRUE.equals(READING.get())) {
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
     * back. So the sync asks here: the forced value while the row is on, the value Waze held before
     * (from its server or the user's own setting) once when the row has just been turned off (only for
     * a key this build wrote), then nothing. Without a value kept from before: Waze's default.
     */

    /** Set while Waze's own value is read through its patched getter, which then answers unforced. */
    private static final ThreadLocal<Boolean> READING = new ThreadLocal<>();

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
                    ForsighSettings.storeText(BEFORE + key, current(key));
                    ForsighSettings.storeFlag(mark, true);
                }
                return forced;
            }
            if (!written) {
                return null;
            }
            ForsighSettings.storeFlag(mark, false);
            Object config = Class.forName("com.waze.config.ConfigValues").getField(key).get(null);
            Object stock = defaultOf(config);
            Object value = parsed(ForsighSettings.flagText(BEFORE + key, null), stock);
            Log.i(TAG, "row off: " + key + " back to " + value + " (Waze's default " + stock + ")");
            return value;
        } catch (Throwable t) {
            Log.w(TAG, "native value for " + key + ": " + t);
            return null;
        }
    }

    /** Prefix of the value Waze held for a key before this build first wrote it. */
    private static final String BEFORE = "nb_";

    /** Waze's own value of [key] now, as text; null when it cannot be read. */
    private static String current(String key) {
        READING.set(Boolean.TRUE);
        try {
            Object config = Class.forName("com.waze.config.ConfigValues").getField(key).get(null);
            java.lang.reflect.Method get = config.getClass().getMethod("b");
            Object value = get.invoke(config);
            return value == null ? null : String.valueOf(value);
        } catch (Throwable t) {
            Log.w(TAG, "current value of " + key + ": " + t);
            return null;
        } finally {
            READING.remove();
        }
    }

    /** [text] in the type of [stock] (Boolean, Long or String), else [stock]. Pure. */
    static Object parsed(String text, Object stock) {
        if (text == null) return stock;
        if (stock instanceof Boolean) return Boolean.valueOf(text);
        if (stock instanceof Long) {
            try {
                return Long.valueOf(text);
            } catch (NumberFormatException e) {
                return stock;
            }
        }
        return stock instanceof String ? text : stock;
    }

    /**
     * Reads a ConfigValues key's declared default across Waze versions:
     * 5.29 defines non-primitive {@code f()} on {@code com.waze.config.f};
     * 5.30 defines package-private {@code a()} on the concrete {@code b}/{@code c}/{@code d} subclass
     * while {@code e.f()} returns the primitive int config ID.
     */
    static Object defaultOf(Object config) throws ReflectiveOperationException {
        if (config == null) throw new IllegalArgumentException("null config");
        Class<?> sup = config.getClass().getSuperclass();
        if (sup != null) {
            try {
                java.lang.reflect.Method f = sup.getDeclaredMethod("f");
                if (!f.getReturnType().isPrimitive()) {
                    f.setAccessible(true);
                    return f.invoke(config);
                }
            } catch (NoSuchMethodException ignored) {
            }
        }
        java.lang.reflect.Method a = config.getClass().getDeclaredMethod("a");
        if (!java.lang.reflect.Modifier.isPublic(a.getModifiers())) {
            a.setAccessible(true);
            return a.invoke(config);
        }
        throw new NoSuchMethodException("No default getter on " + config.getClass().getName());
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

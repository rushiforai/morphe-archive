package io.github.wertos97.extension.hudview;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;

/**
 * Toggles Waze's built-in map colour scheme while HUD mode is active.
 *
 * Waze rebuilds its MapContent and reloads the native Lua map skin whenever
 * CONFIG_VALUE_DISPLAY_MAP_SCHEME changes. We flip it to the other built-in scheme
 * (8 = editors/road-colouring, 12 = default) so the native renderer reloads our
 * HUD-palette skin files immediately, then restore the user's original value on exit.
 */
final class HudMapScheme {
    private static final String TAG = "HudView";
    private static final String PREFS = "hudview_runtime";
    private static final String KEY_ORIG = "map_scheme_backup";
    private static final String DEFAULT_SCHEME = "12";
    private static final String EDITORS_SCHEME = "8";

    private HudMapScheme() {
    }

    static synchronized void enter(Context context) {
        try {
            Object config = configObject();
            if (config == null) {
                Log.w(TAG, "map scheme config unavailable");
                return;
            }
            String current = read(config);
            if (current == null) current = DEFAULT_SCHEME;
            SharedPreferences prefs = prefs(context);
            if (prefs != null && !prefs.contains(KEY_ORIG)) {
                prefs.edit().putString(KEY_ORIG, current).apply();
            }
            String target = EDITORS_SCHEME.equals(current) ? DEFAULT_SCHEME : EDITORS_SCHEME;
            write(config, target);
            String after = read(config);
            Log.i(TAG, "map scheme switched to " + target + " (original " + current + ", getter now " + after + ")");
        } catch (Throwable t) {
            Log.e(TAG, "HudMapScheme.enter failed", t);
        }
    }

    static synchronized void exit(Context context) {
        try {
            SharedPreferences prefs = prefs(context);
            if (prefs == null) return;
            String original = prefs.getString(KEY_ORIG, null);
            if (original == null) return;
            Object config = configObject();
            if (config != null) {
                String current = read(config);
                if (!original.equals(current)) {
                    write(config, original);
                    Log.i(TAG, "map scheme restored to " + original);
                }
            }
            prefs.edit().remove(KEY_ORIG).apply();
        } catch (Throwable t) {
            Log.e(TAG, "HudMapScheme.exit failed", t);
        }
    }

    private static SharedPreferences prefs(Context context) {
        if (context == null) return null;
        try {
            return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object configObject() throws Exception {
        Class<?> values = Class.forName("com.waze.config.ConfigValues");
        return values.getField("CONFIG_VALUE_DISPLAY_MAP_SCHEME").get(null);
    }

    private static String read(Object config) throws Exception {
        Method getter = null;
        try {
            getter = config.getClass().getMethod("a");
        } catch (NoSuchMethodException ignored) {
        }
        if (getter == null) {
            try {
                getter = config.getClass().getMethod("b");
            } catch (NoSuchMethodException ignored) {
            }
        }
        if (getter == null) return null;
        Object value = getter.invoke(config);
        return value instanceof String ? (String) value : null;
    }

    private static void write(Object config, String value) throws Exception {
        Method setter = null;
        try {
            setter = config.getClass().getMethod("c", String.class);
        } catch (NoSuchMethodException ignored) {
        }
        if (setter == null) {
            try {
                setter = config.getClass().getMethod("d", String.class);
            } catch (NoSuchMethodException ignored) {
            }
        }
        if (setter == null) {
            setter = config.getClass().getMethod("d", Object.class);
        }
        setter.invoke(config, value);
    }
}

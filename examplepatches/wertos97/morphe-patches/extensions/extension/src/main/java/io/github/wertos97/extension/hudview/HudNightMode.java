package io.github.wertos97.extension.hudview;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;

/**
 * Switches Waze itself to its native dark/night theme while HUD mode is active.
 *
 * Waze's own "Map mode" setting is stored in CONFIG_VALUE_DISPLAY_MAP_SUB_SKIN
 * ("day", "night" or empty = automatic). Its observer updates the app night-mode
 * state, Compose theme and AppCompat theme, so the whole Waze UI becomes genuinely
 * dark - no colour inversion. The original user setting is restored on exit.
 */
final class HudNightMode {
    private static final String TAG = "HudView";
    private static final String PREFS = "hudview_runtime";
    private static final String KEY_ORIG = "sub_skin_backup";
    private static final String NIGHT = "night";

    private HudNightMode() {
    }

    static synchronized void enter(Context context) {
        try {
            Object config = configObject();
            if (config == null) return;
            String current = read(config);
            if (current == null) current = "";
            SharedPreferences prefs = prefs(context);
            if (prefs != null && !prefs.contains(KEY_ORIG)) {
                prefs.edit().putString(KEY_ORIG, current).apply();
            }
            if (!NIGHT.equals(current)) {
                write(config, NIGHT);
                Log.i(TAG, "Waze native night mode forced (was '" + current + "')");
            }
            requestNativeSkin(NIGHT);
        } catch (Throwable t) {
            Log.e(TAG, "HudNightMode.enter failed", t);
        }
    }

    /** Keeps Waze's automatic day/night scheduler from overriding HUD's dark theme. */
    static synchronized void enforce(Context context) {
        try {
            Object config = configObject();
            if (config == null) return;
            String current = read(config);
            if (!NIGHT.equals(current)) {
                write(config, NIGHT);
            }
        } catch (Throwable ignored) {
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
                    Log.i(TAG, "Waze native night mode restored to '" + original + "'");
                }
            }
            prefs.edit().remove(KEY_ORIG).apply();
        } catch (Throwable t) {
            Log.e(TAG, "HudNightMode.exit failed", t);
        }
    }

    /**
     * Asks Waze's native map to reload the skin Lua files for the given palette
     * ("day"/"night") through its own MapSkinNativeManager looper dispatch.
     */
    static void reloadNativeSkin() {
        requestNativeSkin(isWazeNightUi() ? NIGHT : "day");
    }

    private static void requestNativeSkin(String palette) {
        try {
            Class<?> s = Class.forName("com.waze.nightmode.s");
            Object manager = s.getMethod("g").invoke(null);
            if (manager == null) return;
            java.lang.reflect.Method a = manager.getClass().getMethod("a", String.class);
            a.invoke(manager, palette);
            Log.i(TAG, "requested native map skin reload: " + palette);
        } catch (Throwable t) {
            Log.e(TAG, "native map skin reload request failed", t);
        }
    }

    /** True when Waze is currently in dark/night UI mode. */
    static boolean isWazeNightUi() {
        try {
            Class<?> cls = Class.forName("com.waze.nightmode.s");
            Object day = cls.getMethod("e").invoke(null);
            if (day instanceof Boolean) return !((Boolean) day).booleanValue();
        } catch (Throwable ignored) {
        }
        try {
            Object config = configObject();
            if (config != null) return NIGHT.equals(read(config));
        } catch (Throwable ignored) {
        }
        return false;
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
        return values.getField("CONFIG_VALUE_DISPLAY_MAP_SUB_SKIN").get(null);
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

package dev.syrup.tekelsilen.extension;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.reseam.runtime.Export;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * The switches of the settings page. Each patch asks here whether it is switched on.
 *
 * <p>The values are read once, so a change only applies after restarting the app. That way the
 * patches never change their mind while a screen is open.
 */
@SuppressWarnings("unused")
public final class Settings {
    static final String DARK_MODE = "dark_mode";
    static final int DARK_LIKE_PHONE = 0;
    static final int DARK_NEVER = 1;
    static final int DARK_ALWAYS = 2;

    private static final String TAG = "TekelSilen";
    private static final Set<String> OFFERED = new LinkedHashSet<>();
    private static volatile Map<String, ?> active;

    private Settings() {
    }

    /** The patches add their switches here, so that the page only lists what has been applied. */
    @Export
    public static void offerAll() {
        offer("");
    }

    @Export
    public static void offer(String key) {
        OFFERED.add(key);
    }

    static synchronized boolean isOffered(String key) {
        if (OFFERED.isEmpty()) offerAll();
        return OFFERED.contains(key);
    }

    /** Replaced with true if there is a settings page. Without one, everything is on. */
    @Export
    public static boolean hasPage() {
        return false;
    }

    /** Whether a patch is switched on since the app was started. */
    @Export
    public static boolean isOn(String key) {
        Object value = active(key);
        return !(value instanceof Boolean) || (Boolean) value;
    }

    static int darkMode() {
        Object value = active(DARK_MODE);
        return value instanceof Integer ? (Integer) value : DARK_LIKE_PHONE;
    }

    private static Object active(String key) {
        if (!hasPage()) return null;
        Map<String, ?> values = active;
        if (values == null) {
            Context context = application();
            if (context == null) return null;
            values = new HashMap<>(preferences(context).getAll());
            active = values;
        }
        return values.get(key);
    }

    /** Whether a switch is on in the settings, also if that does not apply yet. */
    static boolean isSelected(Context context, String key) {
        return preferences(context).getBoolean(key, true);
    }

    static void select(Context context, String key, boolean on) {
        // Written right away, because the app may be restarted next.
        preferences(context).edit().putBoolean(key, on).commit();
    }

    static int selectedDarkMode(Context context) {
        return preferences(context).getInt(DARK_MODE, DARK_LIKE_PHONE);
    }

    static void selectDarkMode(Context context, int mode) {
        preferences(context).edit().putInt(DARK_MODE, mode).commit();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("tekel_silen_settings", Context.MODE_PRIVATE);
    }

    @SuppressLint("PrivateApi")
    private static Context application() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Throwable e) {
            Log.e(TAG, "Could not read the settings", e);
            return null;
        }
    }
}

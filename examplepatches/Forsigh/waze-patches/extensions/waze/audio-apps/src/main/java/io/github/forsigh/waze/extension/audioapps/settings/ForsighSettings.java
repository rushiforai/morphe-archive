package io.github.forsigh.waze.extension.audioapps.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

/**
 * The store behind the Forsigh Patches screen, and the tiny gate the patched code calls at
 * runtime.
 *
 * <p>Everything lives in Waze's own {@code forsigh_settings.xml}, so a preference survives app
 * updates and is readable by both the screen and the injected bytecode. The bytecode side has no
 * {@link Context} of its own, so {@link #flag(String, boolean)} resolves the application through
 * {@code AppGlobals} and falls back to {@code false} rather than taking the process down: a settings
 * screen that cannot be read must never crash Waze.
 */
public final class ForsighSettings {

    public static final String PREFS = "forsigh_settings";

    /** Written by {@link #init} so a launch can prove the store got its Context. */
    private static final String STORE_VERSION_KEY = "store_version";
    private static final int STORE_VERSION = 1;

    private static volatile SharedPreferences cached;

    /**
     * Called once from Waze's Application.onCreate. The generic config getters the patches hook are
     * static and contextless, so the app hands the store a Context at the earliest point it runs.
     */
    public static void init(Context context) {
        try {
            if (context != null) {
                cached = context.getApplicationContext()
                        .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                // Proof for the field: after a launch the file must carry this key, which is only
                // writable when the store really did receive a Context.
                cached.edit().putInt(STORE_VERSION_KEY, STORE_VERSION).apply();
                // No skin rewrite here. Waze unpacks and reads its skins from inside its own start-up,
                // and rewriting the files from Application.onCreate races that: on a device with the
                // A/B "experiment" skin set the map came up blank (flat canvas, no roads) because the
                // files changed under the loader. The extractor hook already paints the bytes as they
                // are unpacked, and the picker writes the files when a theme is picked, so the launch
                // path touches nothing.
            }
        } catch (Throwable ignored) {
        }
    }

    private static SharedPreferences store() {
        SharedPreferences current = cached;
        if (current != null) {
            return current;
        }
        Context context = appContext();
        return context == null ? null : context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Keys the screen and the bytecode share. */
    public static final String KEY_NO_CAR_ALERT_CARD = "no_car_alert_card";

    /** {@code resume_drive_prompt}: true means Waze may offer the last trip again. */
    public static final String KEY_RESUME_DRIVE_PROMPT = "resume_drive_prompt";

    /** {@code panel_lang}: panel language override ("fr", "zh_TW", ...); empty means Waze's own. */
    public static final String KEY_PANEL_LANG = "panel_lang";

    /** {@code hide_recents}: true keeps past destinations out of the recent lists. */
    public static final String KEY_HIDE_RECENTS = "hide_recents";

    /**
     * Google Maps traffic overlay. The key is the config override's own switch, so turning it off
     * also lets Waze's stock traffic layer back in; the overlay listens to this same preference.
     */
    public static final String KEY_GOOGLE_TRAFFIC = "cfg_CONFIG_VALUE_MAP_SHOW_TRAFFIC_JAMS";

    private ForsighSettings() {
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context, String key, boolean fallback) {
        return prefs(context).getBoolean(key, fallback);
    }

    public static void setEnabled(Context context, String key, boolean value) {
        prefs(context).edit().putBoolean(key, value).apply();
    }

    /** A string setting, for choices that are not on/off (the map themes). */
    public static void setText(Context context, String key, String value) {
        prefs(context).edit().putString(key, value).apply();
    }

    /**
     * A value the panel picked for one config key, overriding whatever the patch baked in.
     *
     * <p>Only the keys a row offers as choices use this. null means "leave the patch's value alone",
     * which is also what the Waze-decides entry writes.
     */
    public static String value(String key) {
        try {
            SharedPreferences current = store();
            return current == null ? null : current.getString("val_" + key, null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void setValue(Context context, String key, String value) {
        try {
            prefs(context).edit().putString("val_" + key, value).apply();
        } catch (Throwable ignored) {
        }
    }

    /** {@link #setValue} for the bytecode side, which has no Context of its own. */
    public static void storeValue(String key, String value) {
        try {
            SharedPreferences current = store();
            if (current != null) {
                current.edit().putString("val_" + key, value).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    /** Writes one text (null removes it) without a {@link Context}, for the bytecode side. */
    static void storeText(String key, String value) {
        try {
            SharedPreferences current = store();
            if (current != null) {
                current.edit().putString(key, value).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    /** Writes one flag without a {@link Context}, for the bytecode side. */
    public static void storeFlag(String key, boolean value) {
        try {
            SharedPreferences current = store();
            if (current != null) {
                current.edit().putBoolean(key, value).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void clearValue(Context context, String key) {
        try {
            prefs(context).edit().remove("val_" + key).apply();
        } catch (Throwable ignored) {
        }
    }

    public static String text(Context context, String key, String fallback) {
        String value = prefs(context).getString(key, fallback);
        return value == null ? fallback : value;
    }

    /** String form of {@link #flag(String, boolean)} for the runtime theme hook. */
    public static String flagText(String key, String fallback) {
        try {
            SharedPreferences current = store();
            String value = current == null ? fallback : current.getString(key, fallback);
            return value == null ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    // ------------------------------------------------------------------ pending restart

    public static void markPending(Context context, String key) {
        Set<String> pending = prefs(context).getInt("pending_pid", -1) == android.os.Process.myPid()
                ? prefs(context).getStringSet("pending", null) : null;
        java.util.HashSet<String> next = pending == null
                ? new java.util.HashSet<>() : new java.util.HashSet<>(pending);
        next.add(key);
        prefs(context).edit().putStringSet("pending", next)
                .putInt("pending_pid", android.os.Process.myPid()).apply();
    }

    public static int pendingCount(Context context) {
        // Every pending change applies at start-up, so any restart settles them, not only the
        // panel's own button: a count left by an earlier process is stale.
        if (prefs(context).getInt("pending_pid", -1) != android.os.Process.myPid()) {
            return 0;
        }
        Set<String> pending = prefs(context).getStringSet("pending", null);
        return pending == null ? 0 : pending.size();
    }

    public static boolean hasPending(Context context) {
        return pendingCount(context) > 0;
    }

    public static void clearPending(Context context) {
        // commit(), not apply(): the restart path exits the process right after this returns, and an
        // async write would be lost, leaving a stale count on the next launch.
        prefs(context).edit().remove("pending").commit();
    }

    // ------------------------------------------------------------------ bytecode gate

    /**
     * True while the resume-drive prompt should stay hidden.
     *
     * The row is included by default now (issue #51), so the switch starts ON = Waze may offer the
     * last trip again (stock). Turning it off hides the prompt.
     */
    public static boolean resumeDrivePromptHidden() {
        return !flag(KEY_RESUME_DRIVE_PROMPT, true);
    }

    /** {@code hide_recents}: true keeps past destinations out of the recent lists (stock: shown). */
    public static boolean recentsHidden() {
        return flag(KEY_HIDE_RECENTS, false);
    }

    /** Cached handle for {@link #recentsOrEmpty}, resolved once. */
    private static volatile java.lang.reflect.Method fetchRecents;

    /**
     * The recents list as the UI should see it: Waze's own bytes while the switch is off, an empty
     * byte array while it is on. Replaces the dispatcher's direct call so the switch needs no branch
     * injected into Waze's generated switch table (a label there resolved to the wrong offset and
     * fell into another case at boot). A read failure never reaches the caller as a crash: it logs
     * and returns the empty list.
     */
    public static byte[] recentsOrEmpty(Object placesManager) {
        if (recentsHidden()) {
            return new byte[0];
        }
        try {
            java.lang.reflect.Method method = fetchRecents;
            if (method == null) {
                method = Class.forName("com.waze.places.PlacesNativeManager")
                        .getDeclaredMethod("fetchRecentsNTV");
                method.setAccessible(true);
                fetchRecents = method;
            }
            Object result = method.invoke(placesManager);
            return result instanceof byte[] ? (byte[]) result : new byte[0];
        } catch (Throwable t) {
            android.util.Log.w("ForsighSettings", "recents read failed", t);
            return new byte[0];
        }
    }

    /** {@code no_car_alert_card}: true means the row suppresses the car alert card. */
    public static boolean noCarAlertCardEnabled() {
        return flag(KEY_NO_CAR_ALERT_CARD, false);
    }

    /**
     * Reads one flag without a {@link Context}. Called from injected smali, so it must never throw
     * and must stay cheap: a getter may run several times a second while driving.
     */
    public static boolean flag(String key, boolean fallback) {
        try {
            SharedPreferences current = store();
            return current == null ? fallback : current.getBoolean(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    static Context appContext() {
        try {
            Class<?> globals = Class.forName("android.app.AppGlobals");
            Method get = globals.getMethod("getInitialApplication");
            Object app = get.invoke(null);
            return app instanceof Context ? (Context) app : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Every key this build knows about, for a screen that wants to show defaults. */
    public static Map<String, ?> all(Context context) {
        return prefs(context).getAll();
    }
}

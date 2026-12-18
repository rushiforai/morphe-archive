package app.morphe.extension.miuicamera;

import android.util.Log;

import java.util.HashSet;
import java.util.Set;

/**
 * Compatibility defaults for the Xiaomi camera sysprop funnel (the in-app {@code Vr.g}
 * helper reads every customized system property through this point, with a caller-supplied
 * default). On a non-Xiaomi phone those properties are absent (or unreadable through the
 * hidden-API reflection the app uses), so the default is effectively the value the app sees:
 * this class swaps it for a generic-phone value for the keys in the table below.
 *
 * Keys deliberately NOT in the table: {@code ro.mi.os.version.code} /
 * {@code ro.miui.ui.version.code}. Those are read directly (outside the funnel) to decide
 * whether hidden Camera2 vendor-tag APIs exist; forging them here would desync both sides.
 *
 * Every key is logged once (tag {@code MiuiCamPort}) so device testing can see exactly what
 * the app asks for on the test phone.
 */
public final class PortProps {
    private static final String TAG = "MiuiCamPort";
    private static final Set<String> SEEN = new HashSet<>();

    private PortProps() {
    }

    private static void logOnce(String kind, String key, Object def) {
        if (SEEN.add(kind + ":" + key)) {
            Log.i(TAG, "prop " + kind + " key=" + key + " default=" + def);
        }
    }

    public static String str(String key, String def) {
        logOnce("str", key, def);
        // No compat overrides yet: filled in from MiuiCamPort logcat evidence on device.
        return def;
    }

    public static boolean bool(String key, boolean def) {
        logOnce("bool", key, def);
        return def;
    }

    public static int integer(String key, int def) {
        logOnce("int", key, def);
        return def;
    }

    public static long lng(String key, long def) {
        logOnce("long", key, def);
        return def;
    }
}

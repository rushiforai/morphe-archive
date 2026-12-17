package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Bridge to Waze's own {@code DriveToNativeManager}, captured when Waze builds it. Lets the
 * assistant add a native waypoint/stop on the active route (keeping the final destination intact)
 * or start a new drive without falling back to external intents.
 */
public final class DriveNav {
    private static volatile Object driveToManager;
    private static volatile Method navMethod;
    private static volatile Method destMethod;
    /** The thread inside our own call to Waze, so the navigate hook lets it through. */
    private static volatile Thread own;

    private DriveNav() {
    }

    /** Hook: {@code DriveToNativeManager.<init>}. Never throws. */
    public static void registerManager(Object mgr) {
        if (mgr == null) return;
        driveToManager = mgr;
        try {
            // DriveToNativeManagerBase.p(int lonE6, int latE6, String x10, boolean z, boolean z2, boolean z3)
            for (Method m : mgr.getClass().getMethods()) {
                if (!"p".equals(m.getName())) continue;
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 15 && pt[0] == int.class && pt[1] == int.class
                        && pt[12] == boolean.class && pt[13] == boolean.class && pt[14] == boolean.class) {
                    navMethod = m;
                    break;
                }
            }
            for (Method m : mgr.getClass().getMethods()) {
                if ("a".equals(m.getName()) && m.getParameterTypes().length == 0
                        && m.getReturnType().getName().endsWith("AddressItem")) {
                    destMethod = m;
                    break;
                }
            }
            Drive.log("nav: DriveToNativeManager hooked (p=" + (navMethod != null) + ", a=" + (destMethod != null) + ")");
        } catch (Throwable t) {
            Drive.log("nav: register failed " + t);
        }
    }

    /**
     * Adds a stop/waypoint natively to Waze's current route (keeping the final destination).
     * Returns true if handed directly to Waze's native router.
     */
    static boolean addStop(double lat, double lon, String name) {
        return invokeNative(lat, lon, name, true);
    }

    /**
     * Starts a new Waze drive natively (falls back to Waze deep link if needed).
     * Returns true when handled natively, false when the deep-link fallback was used.
     */
    static boolean navigate(Context context, double lat, double lon, String name) {
        if (invokeNative(lat, lon, name, false)) return true;
        if (context == null) context = Drive.app();
        if (context == null) return false;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(String.format(Locale.ROOT,
                    "waze://?ll=%.6f,%.6f&navigate=yes", lat, lon)));
            i.setPackage(context.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);
        } catch (Throwable t) {
            Drive.log("nav: intent fallback failed " + t);
        }
        return false;
    }

    /** True when coordinates are finite, within WGS84 bounds, and not (0, 0). Pure. */
    static boolean validCoords(double lat, double lon) {
        return !Double.isNaN(lat) && !Double.isNaN(lon) && !Double.isInfinite(lat) && !Double.isInfinite(lon)
                && Math.abs(lat) <= 90 && Math.abs(lon) <= 180 && (lat != 0 || lon != 0);
    }

    private static boolean invokeNative(double lat, double lon, String name, boolean asWaypoint) {
        if (!validCoords(lat, lon)) return false;
        Object mgr = driveToManager;
        Method m = navMethod;
        if (mgr == null || m == null) return false;
        try {
            int lonE6 = (int) Math.round(lon * 1e6);
            int latE6 = (int) Math.round(lat * 1e6);
            String title = name == null ? "" : name.trim();
            // z=true (skip decision popup), z2=asWaypoint (WAYPOINT vs NEW_DRIVE), z3=false (don't pollute recents)
            own = Thread.currentThread();
            try {
                m.invoke(mgr, lonE6, latE6, title, "", "", "", "", "", "", "", "", "", true, asWaypoint, false);
            } finally {
                own = null;
            }
            Drive.log("nav: native " + (asWaypoint ? "addStop" : "navigate") + " -> " + title
                    + String.format(Locale.ROOT, " (%.5f,%.5f)", lat, lon));
            return true;
        } catch (Throwable t) {
            Drive.log("nav: native call failed " + t);
            return false;
        }
    }

    /** True inside {@link #addStop} / {@link #navigate}'s own call to Waze (same thread). */
    static boolean internal() {
        return own == Thread.currentThread();
    }

    /** Starts the drive to (lat, lon) again natively, which drops Waze's stop. False when not possible. */
    static boolean restart(double lat, double lon, String name) {
        return invokeNative(lat, lon, name, false);
    }

    /** {latitude, longitude} of Waze's current navigating destination, or null if unavailable. */
    static double[] currentDestination() {
        Object mgr = driveToManager;
        Method m = destMethod;
        if (mgr == null || m == null) return null;
        try {
            Object item = m.invoke(mgr);
            if (item == null) return null;
            double lat = ((Number) Routes.call(item, "getLatitudeInt")).doubleValue() / 1e6;
            double lon = ((Number) Routes.call(item, "getLongitudeInt")).doubleValue() / 1e6;
            return validCoords(lat, lon) ? new double[] {lat, lon} : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Name of Waze's current navigating destination, or "" if unavailable. */
    static String currentDestinationName() {
        Object mgr = driveToManager;
        Method m = destMethod;
        if (mgr == null || m == null) return "";
        try {
            Object item = m.invoke(mgr);
            if (item == null) return "";
            Object title = Routes.call(item, "getTitle");
            if (title != null && !String.valueOf(title).trim().isEmpty()) return String.valueOf(title).trim();
            Object addr = Routes.call(item, "getAddress");
            return addr == null ? "" : String.valueOf(addr).trim();
        } catch (Throwable ignored) {
            return "";
        }
    }
}

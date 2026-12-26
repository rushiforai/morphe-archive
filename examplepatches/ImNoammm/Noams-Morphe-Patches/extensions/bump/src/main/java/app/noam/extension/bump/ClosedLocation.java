package app.noam.extension.bump;

import android.location.Location;

/**
 * No location while Bump is closed. Bump listens to the phone's location through one object with a start and a
 * stop. While none of its screens is showing that one is stopped, and what other ways bring in is dropped: passive
 * updates, geofences and the last known location. Bump also asks again and again for the "Allow all the time"
 * permission it needs for that; it's told that it has it, so it can be off in Android's settings too.
 */
public final class ClosedLocation {
    static final String KEY = "no_closed_location";
    private static Object updates;
    /** Whether Bump wants to listen, held back or not. */
    private static boolean wanted;
    private static boolean open;
    private static boolean pausing;

    private ClosedLocation() {
    }

    /** Bump starts listening to the location; true keeps it from doing that now. */
    public static synchronized boolean start(Object listening) {
        updates = listening;
        wanted = true;
        return holding();
    }

    /** Bump stops listening. */
    public static synchronized void stop() {
        if (!pausing) wanted = false;
    }

    /** A location on its way to Bump's core or a geofence of it: whether to drop that. */
    public static boolean drop() {
        return holding();
    }

    /** The last known location, when the core asks for it. */
    public static Location last(Location location) {
        return holding() ? null : location;
    }

    /** The permission Bump asks Android about: with the switch on, the normal one stands in for "all the time". */
    public static String asked(String permission) {
        return "android.permission.ACCESS_BACKGROUND_LOCATION".equals(permission) && Utils.getBoolean(KEY, false)
                ? "android.permission.ACCESS_FINE_LOCATION" : permission;
    }

    private static boolean holding() {
        return !open && Utils.getBoolean(KEY, false);
    }

    /** The first of Bump's screens is showing. */
    static synchronized void appShown() {
        open = true;
        if (wanted) listen(updates);
    }

    /** The last one is gone. */
    static synchronized void appHidden() {
        open = false;
        if (!wanted || !holding()) return;
        pausing = true;
        pause(updates);
        pausing = false;
    }

    /** The patch puts Bump's own start here; it does nothing when it's listening already. */
    private static void listen(Object listening) {
    }

    /** And its own stop. */
    private static void pause(Object listening) {
    }
}

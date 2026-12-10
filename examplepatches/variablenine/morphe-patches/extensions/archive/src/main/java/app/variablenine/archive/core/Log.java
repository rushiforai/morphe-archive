package app.variablenine.archive.core;

/**
 * Logging that can never take the host app down, and that never prints a user name or
 * anything a person wrote: counts and error types only.
 */
public final class Log {

    private static final String TAG = "ProfileArchive";

    private Log() {
    }

    public static void d(String message) {
        try {
            android.util.Log.d(TAG, message);
        } catch (Throwable ignored) {
            // Not on a device (unit tests): nothing to log to.
        }
    }

    public static void w(String message, Throwable t) {
        try {
            // The class of the failure only. Messages of network errors can contain the
            // address that was asked for, and with it the name of the profile.
            android.util.Log.w(TAG, t == null ? message : message + ": " + t.getClass().getName());
        } catch (Throwable ignored) {
            // See above.
        }
    }
}

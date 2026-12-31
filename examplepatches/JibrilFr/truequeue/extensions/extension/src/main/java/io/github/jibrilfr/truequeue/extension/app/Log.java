package io.github.jibrilfr.truequeue.extension.app;

/**
 * Writes to the log of the device. Never log what the user listens to: only counts and positions.
 */
public final class Log {

    private static final String TAG = "TrueQueue";

    private Log() {
    }

    public static void error(String message, Throwable error) {
        android.util.Log.e(TAG, message, error);
    }

    /** Only shown after {@code adb shell setprop log.tag.TrueQueue DEBUG}. */
    public static void debug(String message) {
        if (android.util.Log.isLoggable(TAG, android.util.Log.DEBUG)) android.util.Log.d(TAG, message);
    }
}

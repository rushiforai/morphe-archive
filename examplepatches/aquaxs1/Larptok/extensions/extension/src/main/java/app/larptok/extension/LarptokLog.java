package app.larptok.extension;

import android.util.Log;

/**
 * Every Larptok log line goes through here, under one tag, so the Hub's Logs page can pick
 * exactly these lines out of the system log. Nothing is buffered in the app: the lines live in
 * Android's own log buffer and are only read when the Logs page is opened.
 */
@SuppressWarnings("unused")
public final class LarptokLog {
    public static final String TAG = "Larptok";

    private LarptokLog() {
    }

    public static void i(String message) {
        Log.i(TAG, message);
    }

    public static void w(String message) {
        Log.w(TAG, message);
    }

    public static void e(String message, Throwable error) {
        Log.e(TAG, message, error);
    }
}

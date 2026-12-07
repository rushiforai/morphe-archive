package io.github.luckylunch6727.twitch.extension.shared;

import android.util.Log;

public final class Logger {
    private static final String TAG = "MorpheTwitch";

    private Logger() {
    }

    public static void d(String message) {
        Log.d(TAG, message);
    }

    public static void w(String message) {
        Log.w(TAG, message);
    }

    public static void e(String message, Throwable throwable) {
        Log.e(TAG, message, throwable);
    }
}

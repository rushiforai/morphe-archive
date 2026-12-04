/*
 * Copyright 2026 Save Instants contributors
 */
package app.saveinstants.extension;

import android.util.Log;

import java.util.function.Supplier;

/** Logcat logging under one tag, lazily built so a quiet path costs nothing. */
public final class Logger {
    static final String TAG = "SaveInstants";

    private Logger() {
    }

    public static void printDebug(Supplier<String> message) {
        try {
            Log.d(TAG, message.get());
        } catch (Throwable ignored) {
        }
    }

    public static void printInfo(Supplier<String> message) {
        try {
            Log.i(TAG, message.get());
        } catch (Throwable ignored) {
        }
    }

    public static void printException(Supplier<String> message, Throwable failure) {
        try {
            Log.e(TAG, message.get(), failure);
        } catch (Throwable ignored) {
        }
    }
}
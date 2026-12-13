/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/**
 * Thread-safe in-memory diagnostic ring buffer + CrashGuard (3 startup crashes in 60s -> safe mode).
 * Always chains cleanly to the original UncaughtExceptionHandler so crashes are never masked.
 */
public final class MessengerLogger {
    private static final String TAG = "ZaxorMessenger";
    private static final int MAX_LINES = 220;
    private static final long CRASH_WINDOW_MS = 60_000L;
    private static final int CRASH_THRESHOLD = 3;
    private static final String PREF_CRASH_FILE = "zaxor_messenger_crashguard";
    private static final String KEY_CRASH_COUNT = "startup_crash_count";
    private static final String KEY_CRASH_WINDOW_START = "startup_crash_window_start";
    private static final String KEY_SAFE_MODE = "safe_mode_active";
    private static final String KEY_LAST_CRASH = "last_crash_summary";

    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_LINES);
    private static volatile Context crashContext;
    private static volatile boolean crashHandlerInstalled;
    private static volatile boolean safeModeActive;
    private static volatile long processStartMs = System.currentTimeMillis();

    private MessengerLogger() {}

    public static void initCrashGuard(Context context) {
        processStartMs = System.currentTimeMillis();
        if (context != null) {
            Context app = context.getApplicationContext();
            crashContext = app != null ? app : context;
            try {
                SharedPreferences prefs = crashContext.getSharedPreferences(PREF_CRASH_FILE, Context.MODE_PRIVATE);
                long windowStart = prefs.getLong(KEY_CRASH_WINDOW_START, 0L);
                int count = prefs.getInt(KEY_CRASH_COUNT, 0);
                boolean persistedSafe = prefs.getBoolean(KEY_SAFE_MODE, false);
                if (persistedSafe) {
                    safeModeActive = true;
                    w("CrashGuard: Safe mode active from prior startup crashes. Clear in Messenger Aurora -> Logs.");
                } else if (windowStart > 0L && (processStartMs - windowStart) > CRASH_WINDOW_MS && count > 0) {
                    prefs.edit().putInt(KEY_CRASH_COUNT, 0).putLong(KEY_CRASH_WINDOW_START, 0L).apply();
                }
            } catch (Throwable t) {
                Log.w(TAG, "CrashGuard prefs unavailable: " + t.getMessage());
            }
        }
        installUncaughtHandler();
    }

    private static synchronized void installUncaughtHandler() {
        if (crashHandlerInstalled) return;
        crashHandlerInstalled = true;
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                String summary = (throwable == null ? "null" : throwable.getClass().getName() + ": " + throwable.getMessage());
                append("CRASH [" + (thread != null ? thread.getName() : "?") + "] " + summary);
                Context ctx = crashContext;
                if (ctx != null && (System.currentTimeMillis() - processStartMs) <= CRASH_WINDOW_MS) {
                    SharedPreferences prefs = ctx.getSharedPreferences(PREF_CRASH_FILE, Context.MODE_PRIVATE);
                    long now = System.currentTimeMillis();
                    long winStart = prefs.getLong(KEY_CRASH_WINDOW_START, 0L);
                    int count = (winStart > 0L && (now - winStart) <= CRASH_WINDOW_MS)
                            ? prefs.getInt(KEY_CRASH_COUNT, 0) + 1
                            : 1;
                    SharedPreferences.Editor ed = prefs.edit()
                            .putInt(KEY_CRASH_COUNT, count)
                            .putLong(KEY_CRASH_WINDOW_START, winStart > 0L && (now - winStart) <= CRASH_WINDOW_MS ? winStart : now)
                            .putString(KEY_LAST_CRASH, summary);
                    if (count >= CRASH_THRESHOLD) {
                        ed.putBoolean(KEY_SAFE_MODE, true);
                        safeModeActive = true;
                    }
                    ed.commit();
                }
            } catch (Throwable ignored) {
                // Never interfere with crash propagation
            } finally {
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            }
        });
    }

    public static boolean isSafeMode() {
        return safeModeActive;
    }

    public static void clearSafeMode(Context context) {
        safeModeActive = false;
        if (context != null) {
            try {
                context.getSharedPreferences(PREF_CRASH_FILE, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_SAFE_MODE, false)
                        .putInt(KEY_CRASH_COUNT, 0)
                        .putLong(KEY_CRASH_WINDOW_START, 0L)
                        .apply();
            } catch (Throwable ignored) {}
        }
        i("CrashGuard: Safe mode cleared by user.");
    }

    public static void i(String message) {
        append("I " + message);
        try { Log.i(TAG, message); } catch (Throwable ignored) {}
    }

    public static void w(String message) {
        append("W " + message);
        try { Log.w(TAG, message); } catch (Throwable ignored) {}
    }

    public static void e(String message, Throwable t) {
        String suffix = (t == null) ? "" : (" (" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")");
        append("E " + message + suffix);
        try { Log.e(TAG, message, t); } catch (Throwable ignored) {}
    }

    private static void append(String line) {
        String ts;
        try {
            ts = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
        } catch (Throwable t) {
            ts = "00:00:00";
        }
        synchronized (RING) {
            if (RING.size() >= MAX_LINES) {
                RING.removeFirst();
            }
            RING.addLast(ts + " " + line);
        }
    }

    public static String dump() {
        StringBuilder sb = new StringBuilder();
        synchronized (RING) {
            for (String line : RING) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    public static void clear() {
        synchronized (RING) {
            RING.clear();
        }
    }

    static void resetForTest() {
        safeModeActive = false;
        clear();
    }
}

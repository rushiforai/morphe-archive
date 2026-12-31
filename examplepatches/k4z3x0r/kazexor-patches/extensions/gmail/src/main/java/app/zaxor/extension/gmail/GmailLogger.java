/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailLogger.java
// Java / Android API 26+ / CrashGuard uncaught exception recorder, Safe Mode & Aurora Diagnostics feed

package app.zaxor.extension.gmail;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.zaxor.aurora.AuroraRedactor;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.Locale;

@SuppressWarnings("unused")
public final class GmailLogger {

    private static final String TAG = "GmailX0R";
    private static final String PREFS = "gmail_x0r_crashguard";
    private static final String KEY_CRASH_COUNT = "recent_crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_LAST_CRASH_TRACE = "last_crash_trace";
    private static final String KEY_SAFE_MODE = "safe_mode_active";
    private static final int MAX_RING = 160;
    private static final long CRASH_WINDOW_MS = 90_000L;
    private static final int SAFE_MODE_THRESHOLD = 3;

    private static final Deque<String> RING = new ArrayDeque<>(MAX_RING);
    private static volatile boolean handlerInstalled;

    private GmailLogger() {
    }

    public static void init(Context context) {
        if (context != null) {
            GmailSettings.init(context);
        }
    }

    public static void installCrashHandler(Context context) {
        installCrashGuard(context);
    }

    public static void installCrashGuard(Context context) {
        if (context == null || handlerInstalled) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        synchronized (GmailLogger.class) {
            if (handlerInstalled) return;
            handlerInstalled = true;
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                try {
                    recordCrash(app, thread, throwable);
                } catch (Throwable ignored) {
                }
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            });
        }
        info("CrashGuard", "Installed non-root diagnostic handler (bundle=" + BuildConfig.BUNDLE_VERSION + ")");
    }

    static void recordCrash(Context app, Thread thread, Throwable throwable) {
        if (app == null || throwable == null) return;
        SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long prevMs = prefs.getLong(KEY_LAST_CRASH_MS, 0L);
        int count = (now - prevMs) <= CRASH_WINDOW_MS ? prefs.getInt(KEY_CRASH_COUNT, 0) + 1 : 1;
        boolean triggerSafeMode = count >= SAFE_MODE_THRESHOLD;
        String rawTrace = "thread=" + (thread == null ? "unknown" : thread.getName())
                + "\n" + Log.getStackTraceString(throwable);
        String safeTrace = AuroraRedactor.redactSecrets(rawTrace);
        if (safeTrace.length() > 8192) {
            safeTrace = safeTrace.substring(0, 8192);
        }
        prefs.edit()
                .putInt(KEY_CRASH_COUNT, count)
                .putLong(KEY_LAST_CRASH_MS, now)
                .putString(KEY_LAST_CRASH_TRACE, safeTrace)
                .putBoolean(KEY_SAFE_MODE, triggerSafeMode || prefs.getBoolean(KEY_SAFE_MODE, false))
                .commit();
    }

    public static boolean isSafeModeActive() {
        Context ctx = GmailSettings.getAppContext();
        if (ctx == null) return false;
        try {
            return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SAFE_MODE, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clearSafeMode() {
        Context ctx = GmailSettings.getAppContext();
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean(KEY_SAFE_MODE, false)
                    .putInt(KEY_CRASH_COUNT, 0)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static String getLastCrashTrace() {
        Context ctx = GmailSettings.getAppContext();
        if (ctx == null) return "";
        try {
            return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LAST_CRASH_TRACE, "");
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void info(String msg) {
        append("I", TAG, msg);
    }

    public static void info(String component, String msg) {
        append("I", component, msg);
    }

    public static void warn(String msg) {
        append("W", TAG, msg);
    }

    public static void warn(String msg, Throwable t) {
        warn(TAG, msg, t);
    }

    public static void warn(String component, String msg) {
        append("W", component, msg);
    }

    public static void warn(String component, String msg, Throwable t) {
        append("W", component, msg + (t != null ? " [" + t.getClass().getSimpleName() + ": " + t.getMessage() + "]" : ""));
    }

    private static void append(String level, String component, String msg) {
        String ts = new SimpleDateFormat("HH:mm:ss.SSS", Locale.ROOT).format(new Date());
        String line = ts + " " + level + "/" + component + ": " + AuroraRedactor.redactSecrets(msg == null ? "" : msg);
        synchronized (RING) {
            if (RING.size() >= MAX_RING) RING.removeFirst();
            RING.addLast(line);
        }
    }

    public static String dumpDiagnostics() {
        return dumpLogs();
    }

    public static String dumpLogs() {
        StringBuilder sb = new StringBuilder();
        synchronized (RING) {
            for (String line : RING) {
                sb.append(line).append('\n');
            }
        }
        String lastCrash = getLastCrashTrace();
        if (lastCrash != null && !lastCrash.isEmpty()) {
            sb.append("\n--- Previous Session Crash Trace (Redacted) ---\n").append(lastCrash).append('\n');
        }
        return sb.toString();
    }
}

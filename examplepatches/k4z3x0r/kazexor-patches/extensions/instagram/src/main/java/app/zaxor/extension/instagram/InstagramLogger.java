/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramLogger.java
// Java / Android API 26+ / PII-redacted diagnostic logger & Safe Mode integration

package app.zaxor.extension.instagram;

import android.content.Context;
import android.util.Log;

import app.zaxor.aurora.AuroraCrashFlightRecorder;
import app.zaxor.aurora.AuroraDiagnosticReport;
import app.zaxor.aurora.AuroraRedactor;
import app.zaxor.aurora.AuroraSafeMode;

public final class InstagramLogger {

    private static final String TAG = "KazeXorIG";
    private static final String APP_BRAND = "Instagram X0R";
    private static volatile boolean initialized;

    private InstagramLogger() {}

    public static void init(final Context ctx) {
        if (initialized || ctx == null) return;
        initialized = true;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            try {
                AuroraCrashFlightRecorder.recordFaultEvent(appCtx, APP_BRAND, "UncaughtException", e);
                AuroraDiagnosticReport.recordError(appCtx, "InstagramX0R", e);
            } catch (Throwable ignored) {
            }
            if (prev != null) {
                prev.uncaughtException(t, e);
            }
        });
    }

    public static void markStable(Context ctx) {
        if (ctx == null) return;
        try {
            AuroraCrashFlightRecorder.markSessionStable(ctx);
        } catch (Throwable ignored) {
        }
    }

    public static boolean isSafeModeActive(Context ctx) {
        if (ctx == null) return false;
        try {
            return AuroraSafeMode.isEnabled(ctx) || AuroraCrashFlightRecorder.hasSuspectedCulprit(ctx);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void info(String msg) {
        if (msg == null) return;
        try {
            Log.i(TAG, AuroraRedactor.redact(msg));
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String msg) {
        if (msg == null) return;
        try {
            Log.w(TAG, AuroraRedactor.redact(msg));
        } catch (Throwable ignored) {
        }
    }

    public static void error(String msg, Throwable t) {
        try {
            Log.e(TAG, AuroraRedactor.redact(msg != null ? msg : "error"), t);
        } catch (Throwable ignored) {
        }
    }
}

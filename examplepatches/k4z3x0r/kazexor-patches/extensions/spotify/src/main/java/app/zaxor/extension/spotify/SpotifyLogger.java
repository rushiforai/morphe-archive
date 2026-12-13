/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyLogger.java
// Java 8 / Android API 26+ / Offline redacted diagnostics ring buffer & Safe Mode crash guard

package app.zaxor.extension.spotify;

import android.content.Context;

import app.zaxor.aurora.AuroraCrashFlightRecorder;
import app.zaxor.aurora.AuroraDiagnosticReport;
import app.zaxor.aurora.AuroraRedactor;
import app.zaxor.aurora.AuroraSafeMode;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@SuppressWarnings("unused")
public final class SpotifyLogger {

    public static final String APP_BRAND = "Spotify Aurora";
    private static final int MAX_LINES = 80;
    private static final String[] RING = new String[MAX_LINES];
    private static int ringCursor = 0;
    private static int ringCount = 0;
    private static volatile boolean crashHandlerInstalled = false;

    private SpotifyLogger() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            if (AuroraSafeMode.isEnabled(ctx)) {
                SpotifySettings.setMasterPaused(true);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isSafeModeActive(Context ctx) {
        try {
            return AuroraSafeMode.isEnabled(ctx) || AuroraCrashFlightRecorder.hasSuspectedCulprit(ctx);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clearSafeMode(Context ctx) {
        try {
            AuroraSafeMode.setEnabled(ctx, false);
            AuroraCrashFlightRecorder.markSessionStable(ctx);
        } catch (Throwable ignored) {
        }
        SpotifySettings.setMasterPaused(false);
    }

    public static void installCrashHandler(final Context appCtx) {
        if (crashHandlerInstalled || appCtx == null) return;
        crashHandlerInstalled = true;
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    AuroraCrashFlightRecorder.recordFaultEvent(appCtx, APP_BRAND, "UncaughtException", e);
                    AuroraDiagnosticReport.recordError(appCtx, "SpotifyX0R", e);
                } catch (Throwable ignored) {
                }
                if (prev != null) {
                    prev.uncaughtException(t, e);
                }
            }
        });
    }

    public static synchronized void info(String message) {
        append("I", message);
    }

    public static synchronized void warn(String message) {
        append("W", message);
    }

    public static synchronized void error(String message, Throwable t) {
        String detail = t == null ? message : (message + " :: " + t.getClass().getSimpleName() + ": " + t.getMessage());
        append("E", detail);
    }

    private static void append(String level, String raw) {
        String safe = AuroraRedactor.redact(raw == null ? "" : raw);
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        RING[ringCursor] = ts + " [" + level + "] " + safe;
        ringCursor = (ringCursor + 1) % MAX_LINES;
        if (ringCount < MAX_LINES) ringCount++;
    }

    public static synchronized String dumpDiagnostics() {
        StringBuilder sb = new StringBuilder();
        int start = (ringCursor - ringCount + MAX_LINES) % MAX_LINES;
        for (int i = 0; i < ringCount; i++) {
            String line = RING[(start + i) % MAX_LINES];
            if (line != null) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(line);
            }
        }
        return sb.toString();
    }
}

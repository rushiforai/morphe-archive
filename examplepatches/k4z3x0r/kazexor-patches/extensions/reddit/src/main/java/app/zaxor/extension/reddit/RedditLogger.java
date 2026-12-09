// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditLogger.java
// Java / Android API 26+ / Redacted ring-buffer diagnostics & CrashGuard Safe Mode for Reddit X0R

package app.zaxor.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.Locale;

import app.zaxor.aurora.AuroraRedactor;

public final class RedditLogger {

    private static final String TAG = "ZaxorReddit";
    private static final String CRASH_PREFS = "zaxor_reddit_crashguard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_LAST_STACK = "last_stack";
    private static final long CRASH_WINDOW_MS = 30_000L;
    private static final int SAFE_MODE_THRESHOLD = 3;
    private static final int MAX_RING_ENTRIES = 120;

    private static final Deque<String> RING = new ArrayDeque<>(MAX_RING_ENTRIES);
    private static volatile SharedPreferences crashPrefs;
    private static volatile boolean safeModeActive;
    private static volatile boolean handlerInstalled;

    private RedditLogger() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated()) return;
            Context app = ctx.getApplicationContext();
            Context target = app != null ? app : ctx;
            crashPrefs = target.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
            long last = crashPrefs.getLong(KEY_LAST_CRASH_MS, 0L);
            int count = crashPrefs.getInt(KEY_CRASH_COUNT, 0);
            if (System.currentTimeMillis() - last <= CRASH_WINDOW_MS && count >= SAFE_MODE_THRESHOLD) {
                safeModeActive = true;
            } else if (System.currentTimeMillis() - last > CRASH_WINDOW_MS && count > 0) {
                crashPrefs.edit().putInt(KEY_CRASH_COUNT, 0).apply();
                safeModeActive = false;
            }
        } catch (Throwable ignored) {
        }
    }

    public static void installCrashHandler(Context ctx) {
        if (handlerInstalled) return;
        handlerInstalled = true;
        init(ctx);
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                recordCrash(throwable);
            } catch (Throwable ignored) {
            }
            if (previous != null) previous.uncaughtException(thread, throwable);
        });
    }

    private static void recordCrash(Throwable throwable) {
        SharedPreferences p = crashPrefs;
        if (p == null) return;
        long now = System.currentTimeMillis();
        long prev = p.getLong(KEY_LAST_CRASH_MS, 0L);
        int count = (now - prev <= CRASH_WINDOW_MS) ? p.getInt(KEY_CRASH_COUNT, 0) + 1 : 1;
        StringWriter sw = new StringWriter();
        if (throwable != null) throwable.printStackTrace(new PrintWriter(sw));
        String redacted = AuroraRedactor.redact(sw.toString());
        if (redacted.length() > 1600) redacted = redacted.substring(0, 1600);
        p.edit()
                .putInt(KEY_CRASH_COUNT, count)
                .putLong(KEY_LAST_CRASH_MS, now)
                .putString(KEY_LAST_STACK, redacted)
                .commit();
        if (count >= SAFE_MODE_THRESHOLD) safeModeActive = true;
    }

    public static boolean isSafeModeActive() {
        return safeModeActive;
    }

    public static void clearSafeMode() {
        safeModeActive = false;
        SharedPreferences p = crashPrefs;
        if (p != null) p.edit().putInt(KEY_CRASH_COUNT, 0).putString(KEY_LAST_STACK, "").commit();
    }

    public static String getLastCrashSummary() {
        SharedPreferences p = crashPrefs;
        if (p == null) return "";
        return AuroraRedactor.redact(p.getString(KEY_LAST_STACK, ""));
    }

    public static void info(String msg) {
        append("I", msg);
        try {
            Log.i(TAG, AuroraRedactor.redact(msg));
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String msg, Throwable err) {
        String full = err != null ? msg + ": " + err.getClass().getSimpleName() + " " + err.getMessage() : msg;
        append("W", full);
        try {
            Log.w(TAG, AuroraRedactor.redact(full));
        } catch (Throwable ignored) {
        }
    }

    private static void append(String level, String raw) {
        String safe = AuroraRedactor.redact(raw == null ? "" : raw);
        String ts;
        try {
            ts = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
        } catch (Throwable ignored) {
            ts = "00:00:00";
        }
        synchronized (RING) {
            if (RING.size() >= MAX_RING_ENTRIES) RING.removeFirst();
            RING.addLast(ts + " [" + level + "] " + safe);
        }
    }

    public static String dumpDiagnostics() {
        StringBuilder sb = new StringBuilder();
        sb.append("Reddit X0R Diagnostics (redacted)\n");
        sb.append("Applied=").append(RedditSettings.getAppliedCount())
                .append(" SafeMode=").append(safeModeActive)
                .append(" MasterPaused=").append(RedditSettings.isMasterPaused()).append('\n');
        String last = getLastCrashSummary();
        if (!last.isEmpty()) sb.append("--- Last Crash ---\n").append(last).append('\n');
        sb.append("--- Recent Events ---\n");
        synchronized (RING) {
            for (String line : RING) sb.append(line).append('\n');
        }
        return AuroraRedactor.redact(sb.toString());
    }
}

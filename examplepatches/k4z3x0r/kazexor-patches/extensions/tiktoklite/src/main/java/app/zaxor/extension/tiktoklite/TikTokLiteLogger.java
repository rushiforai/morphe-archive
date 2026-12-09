// extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLiteLogger.java
package app.zaxor.extension.tiktoklite;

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

public final class TikTokLiteLogger {
    private static final String TAG = "ZaxorTikTokLite";
    private static final String CRASH_PREFS = "zaxor_tiktoklite_crashguard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_LAST_STACK = "last_stack";
    private static final long CRASH_WINDOW_MS = 30_000L;
    private static final int SAFE_MODE_THRESHOLD = 3;
    private static final int MAX_RING = 100;

    private static final Deque<String> RING = new ArrayDeque<>(MAX_RING);
    private static volatile SharedPreferences crashPrefs;
    private static volatile boolean safeModeActive;
    private static volatile boolean installed;

    private TikTokLiteLogger() {}

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated()) return;
            Context app = ctx.getApplicationContext();
            crashPrefs = (app != null ? app : ctx).getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
            long last = crashPrefs.getLong(KEY_LAST_CRASH_MS, 0L);
            int count = crashPrefs.getInt(KEY_CRASH_COUNT, 0);
            if (System.currentTimeMillis() - last <= CRASH_WINDOW_MS && count >= SAFE_MODE_THRESHOLD) {
                safeModeActive = true;
            } else if (System.currentTimeMillis() - last > CRASH_WINDOW_MS && count > 0) {
                crashPrefs.edit().putInt(KEY_CRASH_COUNT, 0).apply();
                safeModeActive = false;
            }
        } catch (Throwable ignored) {}
    }

    public static void installCrashHandler(Context ctx) {
        if (installed) return;
        installed = true;
        init(ctx);
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            try { recordCrash(e); } catch (Throwable ignored) {}
            if (prev != null) prev.uncaughtException(t, e);
        });
    }

    private static void recordCrash(Throwable e) {
        SharedPreferences p = crashPrefs;
        if (p == null) return;
        long now = System.currentTimeMillis();
        int count = (now - p.getLong(KEY_LAST_CRASH_MS, 0L) <= CRASH_WINDOW_MS) ? p.getInt(KEY_CRASH_COUNT, 0) + 1 : 1;
        StringWriter sw = new StringWriter();
        if (e != null) e.printStackTrace(new PrintWriter(sw));
        String red = AuroraRedactor.redact(sw.toString());
        if (red.length() > 1400) red = red.substring(0, 1400);
        p.edit().putInt(KEY_CRASH_COUNT, count).putLong(KEY_LAST_CRASH_MS, now).putString(KEY_LAST_STACK, red).commit();
        if (count >= SAFE_MODE_THRESHOLD) safeModeActive = true;
    }

    public static boolean isSafeModeActive() { return safeModeActive; }

    public static void clearSafeMode() {
        safeModeActive = false;
        SharedPreferences p = crashPrefs;
        if (p != null) p.edit().putInt(KEY_CRASH_COUNT, 0).putString(KEY_LAST_STACK, "").commit();
    }

    public static void info(String msg) {
        append("I", msg);
        try { Log.i(TAG, AuroraRedactor.redact(msg)); } catch (Throwable ignored) {}
    }

    public static void warn(String msg, Throwable e) {
        String s = e != null ? msg + ": " + e.getClass().getSimpleName() : msg;
        append("W", s);
        try { Log.w(TAG, AuroraRedactor.redact(s)); } catch (Throwable ignored) {}
    }

    private static void append(String lvl, String raw) {
        String safe = AuroraRedactor.redact(raw == null ? "" : raw);
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
        synchronized (RING) {
            if (RING.size() >= MAX_RING) RING.removeFirst();
            RING.addLast(ts + " [" + lvl + "] " + safe);
        }
    }

    public static String dumpDiagnostics() {
        StringBuilder sb = new StringBuilder("TikTok Lite X0R Diagnostics (redacted)\n");
        sb.append("Applied=").append(TikTokLiteSettings.getAppliedCount())
                .append(" SafeMode=").append(safeModeActive)
                .append(" MasterPaused=").append(TikTokLiteSettings.isMasterPaused()).append('\n');
        synchronized (RING) {
            for (String line : RING) sb.append(line).append('\n');
        }
        return AuroraRedactor.redact(sb.toString());
    }
}

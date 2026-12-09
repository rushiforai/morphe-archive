// extensions/alightmotion/src/main/java/app/zaxor/extension/alightmotion/AlightMotionLogger.java
package app.zaxor.extension.alightmotion;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedDeque;

import app.zaxor.aurora.AuroraRedactor;

public final class AlightMotionLogger {
    private static final String TAG = "ZaxorAlightMotion";
    private static final String CRASH_PREFS = "zaxor_alightmotion_crash_guard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_CRASH_TS = "crash_ts";
    private static final String KEY_SAFE_MODE = "safe_mode";
    private static final long CRASH_WINDOW_MS = 180_000L;
    private static final int MAX_EVENTS = 96;

    private static final ConcurrentLinkedDeque<String> RING = new ConcurrentLinkedDeque<>();
    private static volatile SharedPreferences crashPrefs;
    private static volatile boolean safeModeActive = false;

    private AlightMotionLogger() {}

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated()) return;
        } catch (Throwable ignored) { return; }
        Context app = ctx.getApplicationContext();
        Context target = app != null ? app : ctx;
        if (crashPrefs == null) {
            synchronized (AlightMotionLogger.class) {
                if (crashPrefs == null) {
                    try {
                        crashPrefs = target.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
                        safeModeActive = crashPrefs.getBoolean(KEY_SAFE_MODE, false);
                    } catch (Throwable ignored) {}
                }
            }
        }
    }

    public static void installCrashHandler(Context ctx) {
        init(ctx);
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        if (prev != null && prev.getClass().getName().startsWith("app.zaxor.extension.alightmotion.")) return;
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            recordCrash(e);
            if (prev != null) prev.uncaughtException(t, e);
        });
    }

    private static void recordCrash(Throwable e) {
        try {
            SharedPreferences p = crashPrefs;
            if (p == null) return;
            long now = System.currentTimeMillis();
            long prevTs = p.getLong(KEY_CRASH_TS, 0L);
            int cnt = (now - prevTs) <= CRASH_WINDOW_MS ? p.getInt(KEY_CRASH_COUNT, 0) + 1 : 1;
            boolean trigger = cnt >= 2;
            p.edit().putLong(KEY_CRASH_TS, now).putInt(KEY_CRASH_COUNT, cnt).putBoolean(KEY_SAFE_MODE, trigger).commit();
            if (trigger) safeModeActive = true;
            warn("Uncaught crash #" + cnt, e);
        } catch (Throwable ignored) {}
    }

    public static boolean isSafeModeActive() { return safeModeActive; }

    public static void clearSafeMode() {
        safeModeActive = false;
        SharedPreferences p = crashPrefs;
        if (p != null) p.edit().putBoolean(KEY_SAFE_MODE, false).putInt(KEY_CRASH_COUNT, 0).commit();
    }

    public static void info(String msg) { append("I", msg); try { Log.i(TAG, msg); } catch (Throwable ignored) {} }
    public static void warn(String msg, Throwable t) {
        String full = msg + (t == null ? "" : " | " + t.getClass().getSimpleName() + ": " + t.getMessage());
        append("W", full);
        try { Log.w(TAG, full); } catch (Throwable ignored) {}
    }

    private static void append(String lvl, String msg) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        RING.addLast(ts + " [" + lvl + "] " + AuroraRedactor.redact(msg));
        while (RING.size() > MAX_EVENTS) RING.pollFirst();
    }

    public static String dumpDiagnostics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Alight Motion X0R Diagnostics ===\n");
        sb.append("Bundle: ").append(BuildConfig.BUNDLE_VERSION).append('\n');
        sb.append("Android SDK: ").append(Build.VERSION.SDK_INT).append('\n');
        sb.append("Applied: ").append(AlightMotionSettings.getAppliedCount())
                .append(" | Active: ").append(AlightMotionSettings.getActiveFeatureCount())
                .append(" | SafeMode: ").append(safeModeActive).append('\n');
        for (String e : RING) sb.append(e).append('\n');
        return AuroraRedactor.redact(sb.toString());
    }
}

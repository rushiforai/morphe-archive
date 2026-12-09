// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardLogger.java
// Java / Android API 26+ / Redacted ring-buffer logger & CrashGuard Safe Mode tracker

package app.zaxor.extension.gboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

import app.zaxor.aurora.AuroraRedactor;

@SuppressWarnings("unused")
public final class GboardLogger {

    public static final String TAG = "ZaxorGboard";
    private static final int MAX_ENTRIES = 250;
    private static final String CRASH_PREFS = "zaxor_gboard_crash_guard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_LAST_STACK = "last_crash_stack";
    private static final long CRASH_WINDOW_MS = 60_000L;
    private static final int SAFE_MODE_THRESHOLD = 3;

    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_ENTRIES);
    private static volatile boolean safeModeActive;
    private static volatile boolean handlerInstalled;
    private static volatile Context appContext;

    private GboardLogger() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        try {
            SharedPreferences sp = appContext.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
            int count = sp.getInt(KEY_CRASH_COUNT, 0);
            long lastMs = sp.getLong(KEY_LAST_CRASH_MS, 0L);
            long now = System.currentTimeMillis();
            if (count >= SAFE_MODE_THRESHOLD && (now - lastMs) <= CRASH_WINDOW_MS * 5L) {
                safeModeActive = true;
                warn("CrashGuard Safe Mode engaged (" + count + " recent crashes)");
            } else if ((now - lastMs) > CRASH_WINDOW_MS) {
                sp.edit().putInt(KEY_CRASH_COUNT, 0).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void installCrashHandler(Context context) {
        init(context);
        if (handlerInstalled) return;
        synchronized (GboardLogger.class) {
            if (handlerInstalled) return;
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                try {
                    recordCrash(thread, throwable);
                } catch (Throwable ignored) {
                }
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            });
            handlerInstalled = true;
            info("CrashGuard UncaughtExceptionHandler installed");
        }
    }

    private static void recordCrash(Thread thread, Throwable throwable) {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.CRASH_HANDLER_LOGS)) return;
        StringWriter sw = new StringWriter();
        if (throwable != null) {
            throwable.printStackTrace(new PrintWriter(sw));
        }
        String redacted = redact(sw.toString());
        if (redacted.length() > 4000) {
            redacted = redacted.substring(0, 4000) + "...(truncated)";
        }
        append("FATAL", "Uncaught on " + (thread != null ? thread.getName() : "?") + ": " + redacted);
        Context ctx = appContext;
        if (ctx != null) {
            SharedPreferences sp = ctx.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            long last = sp.getLong(KEY_LAST_CRASH_MS, 0L);
            int prev = (now - last) <= CRASH_WINDOW_MS ? sp.getInt(KEY_CRASH_COUNT, 0) : 0;
            sp.edit()
                    .putInt(KEY_CRASH_COUNT, prev + 1)
                    .putLong(KEY_LAST_CRASH_MS, now)
                    .putString(KEY_LAST_STACK, redacted)
                    .commit();
        }
    }

    public static boolean isSafeModeActive() {
        return safeModeActive;
    }

    public static void clearSafeMode() {
        safeModeActive = false;
        Context ctx = appContext;
        if (ctx != null) {
            try {
                ctx.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_CRASH_COUNT, 0)
                        .remove(KEY_LAST_STACK)
                        .commit();
            } catch (Throwable ignored) {
            }
        }
        info("CrashGuard Safe Mode cleared by user");
    }

    static void setSafeModeForTests(boolean active) {
        safeModeActive = active;
    }

    public static String getLastCrashStack() {
        Context ctx = appContext;
        if (ctx == null) return "";
        try {
            return ctx.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE).getString(KEY_LAST_STACK, "");
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String redact(String input) {
        return AuroraRedactor.redactSecrets(input);
    }

    public static void info(String message) {
        String safe = redact(message);
        append("I", safe);
        try {
            Log.i(TAG, safe);
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String message) {
        warn(message, null);
    }

    public static void warn(String message, Throwable error) {
        String detail = error != null
                ? message + " [" + error.getClass().getSimpleName() + ": " + error.getMessage() + "]"
                : message;
        String safe = redact(detail);
        append("W", safe);
        try {
            Log.w(TAG, safe);
        } catch (Throwable ignored) {
        }
    }

    private static void append(String level, String message) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String line = ts + " " + level + "/ " + message;
        synchronized (RING) {
            if (RING.size() >= MAX_ENTRIES) {
                RING.removeFirst();
            }
            RING.addLast(line);
        }
    }

    public static String dumpRedactedLogs() {
        StringBuilder sb = new StringBuilder();
        synchronized (RING) {
            for (String line : RING) {
                sb.append(line).append('\n');
            }
        }
        String crash = getLastCrashStack();
        if (crash != null && !crash.isEmpty()) {
            sb.append("\n--- LAST CRASH (REDACTED) ---\n").append(crash).append('\n');
        }
        return sb.toString();
    }

    public static void clearLogs() {
        synchronized (RING) {
            RING.clear();
        }
    }
}

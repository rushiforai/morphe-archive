package app.zaxor.extension.instagram;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * CrashGuard Safe Mode & bounded ring-buffer diagnostic logger for Instagram X0R.
 *
 * Security & stability hardening:
 * - Uses monotonic SystemClock.elapsedRealtime() (>= 15s uptime) before resetting crash counters
 *   so crashes occurring 1–10 seconds after onActivityResumed() still trigger CrashGuard Safe Mode.
 * - Never writes user credentials, raw URLs, or private DM identifiers to global Android logcat.
 */
public final class InstagramLogger {
    private static final String TAG = "InstagramX0R";
    private static final String PREFS_NAME = "zaxor_instagram_crashguard";
    private static final String KEY_CRASH_COUNT = "startup_crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_SAFE_MODE = "safe_mode_active";
    private static final String KEY_LAST_STACK = "last_crash_summary";
    private static final int SAFE_MODE_THRESHOLD = 3;
    private static final long CRASH_WINDOW_MS = 180_000L;
    private static final long STABLE_UPTIME_MS = 15_000L;

    private static final int RING_CAPACITY = 64;
    private static final String[] RING = new String[RING_CAPACITY];
    private static int ringHead = 0;
    private static int ringSize = 0;
    private static final Object RING_LOCK = new Object();

    private static final long PROCESS_START_ELAPSED_MS = safeElapsedRealtime();
    private static volatile SharedPreferences crashPrefs;
    private static volatile boolean safeModeActive = false;
    private static volatile boolean initialized = false;
    private static volatile boolean sessionMarkedStable = false;
    private static Thread.UncaughtExceptionHandler previousHandler;

    private InstagramLogger() {
    }

    private static long safeElapsedRealtime() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    public static synchronized void init(Context context) {
        if (initialized || context == null) {
            return;
        }
        initialized = true;
        try {
            Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            crashPrefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            safeModeActive = crashPrefs.getBoolean(KEY_SAFE_MODE, false);
            long lastCrash = crashPrefs.getLong(KEY_LAST_CRASH_MS, 0L);
            int count = crashPrefs.getInt(KEY_CRASH_COUNT, 0);
            if (!safeModeActive && count >= SAFE_MODE_THRESHOLD
                    && (System.currentTimeMillis() - lastCrash) <= CRASH_WINDOW_MS) {
                safeModeActive = true;
                crashPrefs.edit().putBoolean(KEY_SAFE_MODE, true).apply();
            }
            installUncaughtHandler();
        } catch (Throwable ignored) {
        }
    }

    private static void installUncaughtHandler() {
        final Thread.UncaughtExceptionHandler existing = Thread.getDefaultUncaughtExceptionHandler();
        previousHandler = existing;
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    recordCrash(e);
                } catch (Throwable ignored) {
                }
                if (previousHandler != null) {
                    previousHandler.uncaughtException(t, e);
                }
            }
        });
    }

    private static void recordCrash(Throwable e) {
        SharedPreferences sp = crashPrefs;
        if (sp == null) {
            return;
        }
        long now = System.currentTimeMillis();
        long prev = sp.getLong(KEY_LAST_CRASH_MS, 0L);
        int count = (now - prev <= CRASH_WINDOW_MS) ? sp.getInt(KEY_CRASH_COUNT, 0) + 1 : 1;
        boolean triggerSafe = count >= SAFE_MODE_THRESHOLD;
        String summary = e != null ? e.getClass().getName() : "UnknownError";
        sp.edit()
                .putInt(KEY_CRASH_COUNT, count)
                .putLong(KEY_LAST_CRASH_MS, now)
                .putBoolean(KEY_SAFE_MODE, triggerSafe || sp.getBoolean(KEY_SAFE_MODE, false))
                .putString(KEY_LAST_STACK, summary)
                .commit();
        if (triggerSafe) {
            safeModeActive = true;
        }
    }

    /**
     * Only resets startup crash counter after the process has survived >= 15 seconds monotonically.
     */
    public static void markStableSessionIfEligible() {
        if (sessionMarkedStable) {
            return;
        }
        long uptime = safeElapsedRealtime() - PROCESS_START_ELAPSED_MS;
        if (uptime < STABLE_UPTIME_MS) {
            return;
        }
        sessionMarkedStable = true;
        SharedPreferences sp = crashPrefs;
        if (sp != null && !safeModeActive && sp.getInt(KEY_CRASH_COUNT, 0) > 0) {
            sp.edit().putInt(KEY_CRASH_COUNT, 0).apply();
        }
    }

    public static boolean isSafeMode() {
        return safeModeActive;
    }

    public static void clearSafeMode() {
        safeModeActive = false;
        SharedPreferences sp = crashPrefs;
        if (sp != null) {
            sp.edit()
                    .putBoolean(KEY_SAFE_MODE, false)
                    .putInt(KEY_CRASH_COUNT, 0)
                    .apply();
        }
        info("CrashGuard Safe Mode cleared by user");
    }

    public static String getLastCrashSummary() {
        SharedPreferences sp = crashPrefs;
        return sp != null ? sp.getString(KEY_LAST_STACK, "") : "";
    }

    public static void info(String message) {
        appendRing("I", message);
        try {
            Log.i(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Records a local diagnostic note strictly in the in-memory ring buffer without printing to logcat.
     */
    public static void localNote(String message) {
        appendRing("N", message);
    }

    public static void error(String message, Throwable t) {
        String safeType = t != null ? t.getClass().getSimpleName() : "Error";
        String line = message + " [" + safeType + "]";
        appendRing("E", line);
        try {
            Log.e(TAG, line);
        } catch (Throwable ignored) {
        }
    }

    private static void appendRing(String level, String message) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String entry = ts + " " + level + ": " + (message != null ? message : "");
        synchronized (RING_LOCK) {
            RING[ringHead] = entry;
            ringHead = (ringHead + 1) % RING_CAPACITY;
            if (ringSize < RING_CAPACITY) {
                ringSize++;
            }
        }
    }

    public static String dumpDiagnostics() {
        StringBuilder sb = new StringBuilder();
        sb.append("Instagram X0R Diagnostics\n");
        sb.append("SafeMode: ").append(safeModeActive).append('\n');
        sb.append("MasterPaused: ").append(InstagramSettings.isMasterPausedOnly()).append('\n');
        sb.append("AppliedPatches: ").append(InstagramSettings.getAppliedCount()).append('\n');
        sb.append("ActiveFeatures: ").append(InstagramSettings.getActiveCount()).append('\n');
        String lastCrash = getLastCrashSummary();
        if (lastCrash != null && !lastCrash.isEmpty()) {
            sb.append("LastCrash: ").append(lastCrash).append('\n');
        }
        sb.append("--- Recent Events ---\n");
        synchronized (RING_LOCK) {
            int start = (ringHead - ringSize + RING_CAPACITY) % RING_CAPACITY;
            for (int i = 0; i < ringSize; i++) {
                String row = RING[(start + i) % RING_CAPACITY];
                if (row != null) {
                    sb.append(row).append('\n');
                }
            }
        }
        return sb.toString();
    }

    static void setSafeModeForTest(boolean safe) {
        safeModeActive = safe;
    }

    static void resetForTest() {
        safeModeActive = false;
        sessionMarkedStable = false;
        initialized = false;
        crashPrefs = null;
    }
}

// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordLogger.java
// Java / Android API 26+ / Token-Redacted Ring Logger, Hook Telemetry & Safe Mode CrashGuard

package app.zaxor.extension.discord;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

public final class DiscordLogger {

    public static final String TAG = "DiscordX0R";
    private static final String CRASH_PREFS = "zaxor_discord_crash_guard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_CRASH_WINDOW_START = "crash_window_start";
    private static final String KEY_SAFE_MODE_UNTIL = "safe_mode_until";
    private static final String KEY_LAST_CRASH = "last_crash";
    private static final long CRASH_WINDOW_MS = 60_000L;
    private static final long SAFE_MODE_DURATION_MS = 5 * 60_000L;
    private static final int CRASH_THRESHOLD = 3;
    private static final int RING_CAPACITY = 200;

    // Redact Discord tokens, Authorization Bearer/Bot/Basic, JWTs, JSON secrets, Cookie headers, Webhooks, emails
    private static final Pattern SECRET_PATTERN = Pattern.compile(
            "(?i)(authorization\\s*[:=]\\s*(?:(?:bearer|bot|basic)\\s+)?[^\\s,;\"'\\}]+|"
                    + "(?:set-cookie|cookie)\\s*:\\s*[^\\r\\n]+|"
                    + "https?://(?:ptb\\.|canary\\.)?discord(?:app)?\\.com/api/webhooks/\\d+/[A-Za-z0-9_\\-]+|"
                    + "bearer\\s+[A-Za-z0-9._\\-+/=]+|bot\\s+[A-Za-z0-9._\\-]+|"
                    + "mfa\\.[A-Za-z0-9_\\-]{20,}|[A-Za-z0-9_\\-]{24,28}\\.[A-Za-z0-9_\\-]{6}\\.[A-Za-z0-9_\\-]{25,45}|"
                    + "eyJ[A-Za-z0-9_\\-]{8,}\\.[A-Za-z0-9_\\-]{8,}\\.[A-Za-z0-9_\\-]{8,}|"
                    + "\"(?:token|password|secret|authorization|cookie|session|api_?key|webhook)\"\\s*:\\s*\"[^\"]+\"|"
                    + "(?:token|cookie|session|secret|password|apikey|api_key|webhook)=[^&\\s]+|"
                    + "[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,})");
    private static final Pattern SAFE_HIT_KEY = Pattern.compile("^[a-z0-9_:\\-]{1,48}$");
    private static final int MAX_HOOK_HIT_KEYS = 128;

    private static final String[] RING = new String[RING_CAPACITY];
    private static int ringHead = 0;
    private static int ringSize = 0;
    private static final Object RING_LOCK = new Object();

    private static final Map<String, AtomicLong> HOOK_HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean CRASH_INSTALLED = new AtomicBoolean(false);
    private static volatile SharedPreferences crashPrefs;
    private static volatile boolean safeModeActive;

    private DiscordLogger() {
    }

    public static void init(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            crashPrefs = (app != null ? app : context).getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
            long until = crashPrefs.getLong(KEY_SAFE_MODE_UNTIL, 0L);
            safeModeActive = until > System.currentTimeMillis();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isSafeModeActive() {
        if (!safeModeActive) return false;
        SharedPreferences p = crashPrefs;
        if (p != null && p.getLong(KEY_SAFE_MODE_UNTIL, 0L) <= System.currentTimeMillis()) {
            safeModeActive = false;
        }
        return safeModeActive;
    }

    public static void clearSafeMode() {
        safeModeActive = false;
        SharedPreferences p = crashPrefs;
        if (p != null) {
            p.edit().putLong(KEY_SAFE_MODE_UNTIL, 0L).putInt(KEY_CRASH_COUNT, 0).apply();
        }
        info("Safe Mode cleared manually by user.");
    }

    public static void installCrashHandler(Context context) {
        if (!CRASH_INSTALLED.compareAndSet(false, true)) return;
        init(context);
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
    }

    private static void recordCrash(Thread thread, Throwable throwable) {
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        String trace = redact(sw.toString());
        if (trace.length() > 4000) trace = trace.substring(0, 4000);
        SharedPreferences p = crashPrefs;
        if (p != null) {
            long now = System.currentTimeMillis();
            long winStart = p.getLong(KEY_CRASH_WINDOW_START, 0L);
            int count = (now - winStart <= CRASH_WINDOW_MS) ? p.getInt(KEY_CRASH_COUNT, 0) + 1 : 1;
            if (count == 1) winStart = now;
            SharedPreferences.Editor ed = p.edit()
                    .putInt(KEY_CRASH_COUNT, count)
                    .putLong(KEY_CRASH_WINDOW_START, winStart)
                    .putString(KEY_LAST_CRASH, "Thread=" + (thread != null ? thread.getName() : "?") + "\n" + trace);
            if (count >= CRASH_THRESHOLD) {
                ed.putLong(KEY_SAFE_MODE_UNTIL, now + SAFE_MODE_DURATION_MS);
                safeModeActive = true;
            }
            ed.commit();
        }
        error("Uncaught exception captured by Discord X0R CrashGuard", throwable);
    }

    public static String getLastCrashReport() {
        SharedPreferences p = crashPrefs;
        return p != null ? p.getString(KEY_LAST_CRASH, "") : "";
    }

    public static void recordHit(String hookName) {
        if (hookName == null || !SAFE_HIT_KEY.matcher(hookName).matches()) return;
        AtomicLong c = HOOK_HITS.get(hookName);
        if (c == null) {
            if (HOOK_HITS.size() >= MAX_HOOK_HIT_KEYS) return;
            AtomicLong fresh = new AtomicLong(0L);
            AtomicLong prev = HOOK_HITS.putIfAbsent(hookName, fresh);
            c = prev != null ? prev : fresh;
        }
        c.incrementAndGet();
    }

    public static Map<String, Long> snapshotHookHits() {
        Map<String, Long> out = new ConcurrentHashMap<>();
        for (Map.Entry<String, AtomicLong> e : HOOK_HITS.entrySet()) {
            out.put(e.getKey(), e.getValue().get());
        }
        return out;
    }

    public static void info(String msg) {
        String clean = redact(msg);
        appendRing("I", clean);
        try {
            Log.i(TAG, clean);
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String msg) {
        String clean = redact(msg);
        appendRing("W", clean);
        try {
            Log.w(TAG, clean);
        } catch (Throwable ignored) {
        }
    }

    public static void error(String msg, Throwable t) {
        String clean = redact(msg + (t != null ? " [" + t.getClass().getSimpleName() + ": " + t.getMessage() + "]" : ""));
        appendRing("E", clean);
        try {
            Log.e(TAG, clean);
        } catch (Throwable ignored) {
        }
    }

    public static String redact(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        return SECRET_PATTERN.matcher(raw).replaceAll("[REDACTED]");
    }

    private static void appendRing(String level, String clean) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String line = ts + " " + level + ": " + clean;
        synchronized (RING_LOCK) {
            RING[ringHead] = line;
            ringHead = (ringHead + 1) % RING_CAPACITY;
            if (ringSize < RING_CAPACITY) ringSize++;
        }
    }

    public static List<String> getRecentLogs() {
        List<String> out = new ArrayList<>();
        synchronized (RING_LOCK) {
            int start = (ringHead - ringSize + RING_CAPACITY) % RING_CAPACITY;
            for (int i = 0; i < ringSize; i++) {
                String line = RING[(start + i) % RING_CAPACITY];
                if (line != null) out.add(line);
            }
        }
        return out;
    }

    public static String buildDiagnosticsText(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Discord X0R Diagnostics ===\n");
        sb.append("Bundle: v").append(BuildConfig.BUNDLE_VERSION).append('\n');
        sb.append("Package: ").append(context != null ? context.getPackageName() : "?").append('\n');
        sb.append("Applied features: ").append(DiscordSettings.getAppliedCount())
                .append(" / ").append(DiscordPatchFeature.values().length).append('\n');
        sb.append("Enabled active: ").append(DiscordSettings.getEnabledAppliedCount()).append('\n');
        sb.append("Master Pause: ").append(DiscordSettings.isMasterPaused()).append('\n');
        sb.append("Safe Mode: ").append(isSafeModeActive()).append("\n\n");
        sb.append("--- Live Native + Hermes Hook Hits ---\n");
        Map<String, Long> hits = snapshotHookHits();
        if (hits.isEmpty()) {
            sb.append("(none yet)\n");
        } else {
            for (Map.Entry<String, Long> e : hits.entrySet()) {
                sb.append("• ").append(redact(e.getKey())).append(": ").append(e.getValue()).append('\n');
            }
        }
        String crash = getLastCrashReport();
        if (crash != null && !crash.isEmpty()) {
            sb.append("\n--- Last Redacted Crash ---\n").append(crash).append('\n');
        }
        sb.append("\n--- Recent Logs ---\n");
        for (String line : getRecentLogs()) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }
}

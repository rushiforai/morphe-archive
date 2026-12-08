// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookLogger.java
// Java / Android API 26+ / Token/Cookie/JSON/Auth-redacted logger, hit counter & CrashGuard Safe Mode

package app.zaxor.extension.facebook;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

public final class FacebookLogger {

    public static final String TAG = "FacebookX0R";
    private static final String CRASH_PREFS = "zaxor_facebook_crash_guard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_SAFE_MODE = "safe_mode";
    private static final long CRASH_WINDOW_MS = 60_000L;
    private static final int SAFE_MODE_THRESHOLD = 3;
    private static final int MAX_RING = 80;

    // Comprehensive case-aware + case-insensitive secret & PII redaction
    private static final Pattern SECRET_RE = Pattern.compile(
            "(?:(?i:(?:Cookie|Set-Cookie|Authorization)\\s*[:=][^\\r\\n]+)"
                    + "|(?i:(?:Bearer|OAuth2?|Basic|FBAUTH|IGT)\\s+[A-Za-z0-9._\\-+/=:]+)"
                    + "|(?:EAA[A-Za-z0-9_\\-]{16,}|IG(?:QV|AA)[A-Za-z0-9_\\-]{16,})"
                    + "|(?i:(?:c_user|xs|datr|fr|sb|dbln|i_user|fb_dtsg)\\s*=\\s*[^;\\s,&\"']+)"
                    + "|(?i:[\"']?(?:access_token|refresh_token|id_token|session_key|fb_dtsg|sig|secret|password|authorization|token|c_user|xs|datr|fr|sb|dbln|i_user)[\"']?\\s*[:=]\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s,&}\"']+))"
                    + "|(?:eyJ[A-Za-z0-9_\\-]{8,}\\.eyJ[A-Za-z0-9_\\-]{8,}\\.[A-Za-z0-9_\\-]{8,})"
                    + "|(?i:https?://[^/\\s@\"']+@[^\\s\"']+)"
                    + "|(?:[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,})"
                    + "|(?i:(?:file|content)://[^\\s\"']+))"
    );

    private static final Deque<String> RING = new ArrayDeque<>(MAX_RING);
    private static final ConcurrentHashMap<String, AtomicInteger> HIT_COUNTS = new ConcurrentHashMap<>();
    private static volatile boolean safeModeActive = false;
    private static final AtomicBoolean CRASH_HANDLER_INSTALLED = new AtomicBoolean(false);

    private FacebookLogger() {}

    public static String redact(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        return SECRET_RE.matcher(raw).replaceAll("[REDACTED]");
    }

    public static void i(String msg) {
        String clean = redact(msg);
        appendRing("I", clean);
        try { Log.i(TAG, clean); } catch (Throwable ignored) {}
    }

    public static void w(String msg) {
        String clean = redact(msg);
        appendRing("W", clean);
        try { Log.w(TAG, clean); } catch (Throwable ignored) {}
    }

    public static void e(String msg, Throwable t) {
        StringBuilder sb = new StringBuilder(redact(msg));
        if (t != null) {
            sb.append(" [").append(t.getClass().getSimpleName());
            if (t.getMessage() != null) sb.append(": ").append(redact(t.getMessage()));
            sb.append(']');
        }
        String clean = sb.toString();
        appendRing("E", clean);
        try { Log.e(TAG, clean); } catch (Throwable ignored) {}
    }

    public static void recordHit(String key) {
        if (key == null || key.isEmpty()) return;
        AtomicInteger counter = HIT_COUNTS.get(key);
        if (counter == null) {
            AtomicInteger created = new AtomicInteger(0);
            AtomicInteger prev = HIT_COUNTS.putIfAbsent(key, created);
            counter = prev != null ? prev : created;
        }
        counter.incrementAndGet();
    }

    public static int getHitCount(String key) {
        AtomicInteger c = HIT_COUNTS.get(key);
        return c == null ? 0 : c.get();
    }

    public static int getTotalHits() {
        int sum = 0;
        for (AtomicInteger c : HIT_COUNTS.values()) sum += c.get();
        return sum;
    }

    public static String formatHitsSummary() {
        if (HIT_COUNTS.isEmpty()) return "(0)";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> entry : HIT_COUNTS.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(entry.getKey()).append('=').append(entry.getValue().get());
        }
        return sb.toString();
    }

    public static String getRecentLogsText() {
        StringBuilder sb = new StringBuilder();
        synchronized (RING) {
            for (String line : RING) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private static void appendRing(String level, String clean) {
        synchronized (RING) {
            if (RING.size() >= MAX_RING) RING.pollFirst();
            RING.addLast(level + " " + clean);
        }
    }

    public static boolean isSafeModeActive() {
        return safeModeActive;
    }

    public static void clearSafeMode(Context ctx) {
        safeModeActive = false;
        if (ctx == null) return;
        try {
            ctx.getApplicationContext()
                    .getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_SAFE_MODE, false)
                    .putInt(KEY_CRASH_COUNT, 0)
                    .apply();
        } catch (Throwable ignored) {}
    }

    public static void installCrashGuard(Context ctx) {
        if (ctx == null || !CRASH_HANDLER_INSTALLED.compareAndSet(false, true)) return;
        final Context appCtx = ctx.getApplicationContext();
        try {
            SharedPreferences sp = appCtx.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
            safeModeActive = sp.getBoolean(KEY_SAFE_MODE, false);
            long last = sp.getLong(KEY_LAST_CRASH_MS, 0L);
            if (last > 0L && System.currentTimeMillis() - last > CRASH_WINDOW_MS) {
                sp.edit().putInt(KEY_CRASH_COUNT, 0).apply();
            }
        } catch (Throwable ignored) {}

        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                SharedPreferences sp = appCtx.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
                long now = System.currentTimeMillis();
                long last = sp.getLong(KEY_LAST_CRASH_MS, 0L);
                int count = (now - last <= CRASH_WINDOW_MS) ? (sp.getInt(KEY_CRASH_COUNT, 0) + 1) : 1;
                SharedPreferences.Editor ed = sp.edit()
                        .putLong(KEY_LAST_CRASH_MS, now)
                        .putInt(KEY_CRASH_COUNT, count);
                if (count >= SAFE_MODE_THRESHOLD) ed.putBoolean(KEY_SAFE_MODE, true);
                ed.commit();
            } catch (Throwable ignored) {}
            if (prev != null) prev.uncaughtException(thread, throwable);
        });
    }
}

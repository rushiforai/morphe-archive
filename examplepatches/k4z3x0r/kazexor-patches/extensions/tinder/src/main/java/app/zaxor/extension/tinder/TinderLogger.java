// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderLogger.java
// Java / Android API 26+ / Redacted ring-buffer diagnostic logger & CrashGuard Safe Mode tracker

package app.zaxor.extension.tinder;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class TinderLogger {

    public static final String TAG = "ZaxorTinder";
    private static final int MAX_ENTRIES = 250;
    private static final String CRASH_PREFS = "zaxor_tinder_crash_guard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_LAST_STACK = "last_crash_stack";
    private static final long CRASH_WINDOW_MS = 60_000L;
    private static final int SAFE_MODE_THRESHOLD = 3;

    private static final Pattern AUTH_HEADER_RE = Pattern.compile(
            "(?i)(authorization[\"']?\\s*[:=]\\s*[\"']?(?:bearer|basic|token)\\s+)([^\\s,;\"']+)"
    );
    private static final Pattern COOKIE_HEADER_RE = Pattern.compile(
            "(?i)((?:set-)?cookie\\s*[:=]\\s*)([^\\r\\n]+)"
    );
    private static final Pattern SECRET_KV_RE = Pattern.compile(
            "(?i)(x-auth-token|authorization|bearer|access_token|refresh_token|auth_token|id_token|fcm_token|client_secret|secret|password|pin_hash|pin_salt|session_id|api[_-]?key|otp|sms_code|phone_number)([:=\\s\"']+)([^\\s,;\"'&}]{4,})"
    );
    private static final Pattern JWT_RE = Pattern.compile(
            "eyJ[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{4,}"
    );
    private static final Pattern EMAIL_RE = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
    );
    private static final Pattern PHONE_E164_RE = Pattern.compile(
            "(?<!\\w)\\+\\d{8,15}(?!\\w)"
    );
    private static final Pattern PHONE_FMT_RE = Pattern.compile(
            "(?<!\\w)(?:\\+\\d{1,3}[\\s.-]?)?(?:\\(\\d{2,4}\\)[\\s.-]?|\\d{2,4}[\\s.-])\\d{3,4}[\\s.-]\\d{3,4}(?!\\w)"
    );

    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_ENTRIES);
    private static volatile boolean safeModeActive;
    private static volatile boolean handlerInstalled;
    private static volatile Context appContext;

    private TinderLogger() {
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
        synchronized (TinderLogger.class) {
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
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.CRASH_HANDLER_LOGS)) {
            return;
        }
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
        if (input == null || input.isEmpty()) return "";
        String out = JWT_RE.matcher(input).replaceAll("<REDACTED_JWT>");
        out = AUTH_HEADER_RE.matcher(out).replaceAll("$1<REDACTED>");
        out = COOKIE_HEADER_RE.matcher(out).replaceAll("$1<REDACTED>");
        out = SECRET_KV_RE.matcher(out).replaceAll("$1$2<REDACTED>");
        out = EMAIL_RE.matcher(out).replaceAll("<REDACTED_EMAIL>");
        out = PHONE_E164_RE.matcher(out).replaceAll("<REDACTED_PHONE>");
        out = PHONE_FMT_RE.matcher(out).replaceAll("<REDACTED_PHONE>");
        return out;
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
        String detail = error != null ? message + " [" + error.getClass().getSimpleName() + ": " + error.getMessage() + "]" : message;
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

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosLogger.java
// Java / Android API 26+ / Redacted diagnostic ring buffer & CrashGuard Safe Mode for Photos X0R

package app.zaxor.extension.photos;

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
public final class PhotosLogger {

    private static final String TAG = "PhotosX0R";
    private static final String CRASH_PREFS = "zaxor_photos_crashguard";
    private static final String KEY_CRASH_COUNT = "crash_count";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_SAFE_MODE = "safe_mode";
    private static final String KEY_LAST_STACK = "last_stack";

    private static final int MAX_ENTRIES = 160;
    private static final long CRASH_WINDOW_MS = 45_000L;
    private static final int SAFE_MODE_THRESHOLD = 3;

    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_ENTRIES);
    private static volatile SharedPreferences crashPrefs;
    private static volatile boolean safeModeActive;
    private static volatile boolean handlerInstalled;

    private static final Pattern EMAIL_RE = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern BEARER_RE = Pattern.compile("(?i)(Bearer|OAuth|ya29\\.|AIza|1//)[\\s:=]*[A-Za-z0-9._~+/=-]{8,}");
    private static final Pattern COOKIE_RE = Pattern.compile(
            "(?i)(Cookie|Set-Cookie|Authorization|Proxy-Authorization|X-Goog-[A-Za-z0-9-]+)\\s*[:=]\\s*[^\\r\\n]+");
    private static final Pattern SECRET_KV_RE = Pattern.compile(
            "(?i)\\b(access_token|refresh_token|id_token|client_secret|api_key|sid|hsid|ssid|apisid|sapisid|__secure-[13]psid|osid)\\s*[:=]\\s*[^\\s&;,\"'\\r\\n]+");
    private static final Pattern PATH_RE = Pattern.compile(
            "(?i)(?:file|content)://[^\\s\"'<>\\)\\]]+|/(?:storage|sdcard|data|mnt|cache|proc|vendor|system)(?:/[^\\s:;\"'<>\\)\\],]+)+");
    private static final Pattern JWT_RE = Pattern.compile("eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{8,}");

    private PhotosLogger() {
    }

    public static void init(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            SharedPreferences sp = (app != null ? app : context).getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE);
            crashPrefs = sp;
            safeModeActive = sp.getBoolean(KEY_SAFE_MODE, false);
            PhotosDeviceProfileEngine.invalidateCache();
            long lastMs = sp.getLong(KEY_LAST_CRASH_MS, 0L);
            if (!safeModeActive && lastMs > 0L && (System.currentTimeMillis() - lastMs) > CRASH_WINDOW_MS) {
                sp.edit().putInt(KEY_CRASH_COUNT, 0).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void installCrashHandler(Context context) {
        init(context);
        if (handlerInstalled) return;
        handlerInstalled = true;
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                recordCrash(throwable);
            } catch (Throwable ignored) {
            }
            if (prev != null) {
                prev.uncaughtException(thread, throwable);
            }
        });
    }

    private static void recordCrash(Throwable t) {
        SharedPreferences sp = crashPrefs;
        if (sp == null) return;
        long now = System.currentTimeMillis();
        long prevMs = sp.getLong(KEY_LAST_CRASH_MS, 0L);
        int count = (prevMs > 0L && (now - prevMs) <= CRASH_WINDOW_MS) ? sp.getInt(KEY_CRASH_COUNT, 0) + 1 : 1;
        boolean trip = count >= SAFE_MODE_THRESHOLD;
        StringWriter sw = new StringWriter();
        if (t != null) {
            t.printStackTrace(new PrintWriter(sw));
        }
        String cleanStack = redact(sw.toString());
        if (cleanStack.length() > 3000) {
            cleanStack = cleanStack.substring(0, 3000);
        }
        sp.edit()
                .putInt(KEY_CRASH_COUNT, count)
                .putLong(KEY_LAST_CRASH_MS, now)
                .putBoolean(KEY_SAFE_MODE, trip || sp.getBoolean(KEY_SAFE_MODE, false))
                .putString(KEY_LAST_STACK, cleanStack)
                .commit();
        safeModeActive = trip || safeModeActive;
        PhotosDeviceProfileEngine.invalidateCache();
    }

    public static boolean isSafeModeActive() {
        return safeModeActive;
    }

    public static void clearSafeMode() {
        safeModeActive = false;
        PhotosDeviceProfileEngine.invalidateCache();
        SharedPreferences sp = crashPrefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_SAFE_MODE, false).putInt(KEY_CRASH_COUNT, 0).apply();
        }
        info("CrashGuard Safe Mode cleared by user");
    }

    public static String redact(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String s = JWT_RE.matcher(raw).replaceAll("[REDACTED_JWT]");
        s = COOKIE_RE.matcher(s).replaceAll("$1=[REDACTED]");
        s = SECRET_KV_RE.matcher(s).replaceAll("$1=[REDACTED]");
        s = BEARER_RE.matcher(s).replaceAll("[REDACTED_TOKEN]");
        s = PATH_RE.matcher(s).replaceAll("[REDACTED_PATH]");
        s = EMAIL_RE.matcher(s).replaceAll("[REDACTED_EMAIL]");
        return s;
    }

    public static void info(String msg) {
        append("I", msg, null);
        try {
            Log.i(TAG, redact(msg));
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String msg, Throwable t) {
        append("W", msg, t);
        try {
            String suffix = t != null
                    ? " (" + t.getClass().getSimpleName() + ": " + redact(String.valueOf(t.getMessage())) + ")"
                    : "";
            Log.w(TAG, redact(msg) + suffix);
        } catch (Throwable ignored) {
        }
    }

    private static void append(String level, String msg, Throwable t) {
        String ts;
        try {
            ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        } catch (Throwable ignored) {
            ts = "00:00:00";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(ts).append("] ").append(level).append(": ").append(redact(msg));
        if (t != null) {
            sb.append(" (").append(t.getClass().getSimpleName()).append(": ")
                    .append(redact(String.valueOf(t.getMessage()))).append(')');
        }
        synchronized (RING) {
            while (RING.size() >= MAX_ENTRIES) {
                RING.removeFirst();
            }
            RING.addLast(sb.toString());
        }
    }

    public static String dumpDiagnostics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Photos Aurora Diagnostics ===\n");
        sb.append("Bundle: ").append(BuildConfig.BUNDLE_VERSION)
                .append(" | Applied: ").append(PhotosSettings.getAppliedCount())
                .append(" | Active: ").append(PhotosSettings.getActiveFeatureCount())
                .append(" | SafeMode: ").append(safeModeActive)
                .append(" | MasterPause: ").append(PhotosSettings.isMasterPaused()).append('\n');
        sb.append("Hook hits: ").append(PhotosHooks.formatHitSummary()).append('\n');
        sb.append(PhotosDeviceProfileEngine.formatDiagnosticLine()).append("\n\n");
        synchronized (RING) {
            for (String line : RING) {
                sb.append(line).append('\n');
            }
        }
        SharedPreferences sp = crashPrefs;
        if (sp != null) {
            String last = sp.getString(KEY_LAST_STACK, "");
            if (last != null && !last.isEmpty()) {
                sb.append("\n--- Last Redacted Crash ---\n").append(last).append('\n');
            }
        }
        return sb.toString();
    }

    public static void clearLogs() {
        synchronized (RING) {
            RING.clear();
        }
        SharedPreferences sp = crashPrefs;
        if (sp != null) {
            sp.edit().remove(KEY_LAST_STACK).apply();
        }
    }
}

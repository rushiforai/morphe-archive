// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutLogger.java
// Java / Android API 26+ / Non-root CrashGuard, redacted hook telemetry, and draft crash recovery tracker

package app.zaxor.extension.capcut;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraDiagnosticReport;
import app.zaxor.aurora.AuroraRedactor;

@SuppressWarnings("unused")
public final class CapCutLogger {
    private static final String LOG_PREFS = "zaxor_capcut_crashguard";
    private static final String KEY_CRASH_STREAK = "crash_streak";
    private static final String KEY_LAST_CRASH_MS = "last_crash_ms";
    private static final String KEY_SAFE_MODE = "safe_mode";
    private static final String KEY_LAST_ERROR = "last_error";
    private static final String KEY_ACTIVE_EDITOR_TS = "active_editor_ts";
    private static final String KEY_RECOVERY_PENDING = "draft_recovery_pending";

    private static final Map<String, AtomicInteger> HOOK_HITS = new ConcurrentHashMap<>();
    private static volatile boolean safeModeActive;
    private static volatile boolean draftRecoveryNoticePending;
    private static volatile String lastErrorSummary = "";
    private static volatile SharedPreferences prefs;

    private CapCutLogger() { }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            prefs = app.getSharedPreferences(LOG_PREFS, Context.MODE_PRIVATE);
            safeModeActive = prefs.getBoolean(KEY_SAFE_MODE, false);
            lastErrorSummary = prefs.getString(KEY_LAST_ERROR, "");
            long prevEditorTs = prefs.getLong(KEY_ACTIVE_EDITOR_TS, 0L);
            if (prevEditorTs > 0L) {
                draftRecoveryNoticePending = true;
                prefs.edit().putBoolean(KEY_RECOVERY_PENDING, true).putLong(KEY_ACTIVE_EDITOR_TS, 0L).apply();
            } else {
                draftRecoveryNoticePending = prefs.getBoolean(KEY_RECOVERY_PENDING, false);
            }
            long lastCrash = prefs.getLong(KEY_LAST_CRASH_MS, 0L);
            if (lastCrash > 0L && (System.currentTimeMillis() - lastCrash) > 120_000L) {
                prefs.edit().putInt(KEY_CRASH_STREAK, 0).apply();
            }
        } catch (Throwable ignored) { }

        if (CapCutSettings.isFeatureActive(CapCutPatchFeature.CRASH_HANDLER_LOGS)) {
            AuroraDiagnosticReport.installCrashRecorder(app);
            installCrashGuard(app);
        }
    }

    private static volatile boolean installed;

    private static void installCrashGuard(Context app) {
        if (installed) return;
        installed = true;
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            try {
                if (e != null) {
                    AuroraDiagnosticReport.recordError(app, "CapCutUncaught", e);
                    String clean = AuroraRedactor.redactCrashExcerpt(e.getClass().getSimpleName() + ": " + e.getMessage());
                    lastErrorSummary = clean;
                    if (prefs != null) {
                        int streak = prefs.getInt(KEY_CRASH_STREAK, 0) + 1;
                        prefs.edit()
                                .putInt(KEY_CRASH_STREAK, streak)
                                .putLong(KEY_LAST_CRASH_MS, System.currentTimeMillis())
                                .putBoolean(KEY_SAFE_MODE, streak >= 3)
                                .putString(KEY_LAST_ERROR, clean)
                                .commit();
                    }
                }
            } catch (Throwable ignored) { }
            if (prev != null) prev.uncaughtException(t, e);
        });
    }

    public static void recordHit(String hookId) {
        if (hookId == null || hookId.isEmpty()) return;
        HOOK_HITS.computeIfAbsent(hookId, k -> new AtomicInteger()).incrementAndGet();
    }

    public static Map<String, Integer> snapshotHookHits() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Map.Entry<String, AtomicInteger> e : HOOK_HITS.entrySet()) {
            out.put(e.getKey(), e.getValue().get());
        }
        return Collections.unmodifiableMap(out);
    }

    public static int totalHookHits() {
        int sum = 0;
        for (AtomicInteger c : HOOK_HITS.values()) sum += c.get();
        return sum;
    }

    public static void markEditorSessionOpen() {
        if (prefs != null) {
            prefs.edit().putLong(KEY_ACTIVE_EDITOR_TS, System.currentTimeMillis()).apply();
        }
    }

    public static void markEditorSessionClosedCleanly() {
        if (prefs != null) {
            prefs.edit().putLong(KEY_ACTIVE_EDITOR_TS, 0L).apply();
        }
    }

    public static boolean isDraftRecoveryNoticePending() {
        return draftRecoveryNoticePending && CapCutSettings.isFeatureActive(CapCutPatchFeature.DRAFT_CRASH_RECOVERY_NOTICE);
    }

    public static void clearDraftRecoveryNotice() {
        draftRecoveryNoticePending = false;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_RECOVERY_PENDING, false).apply();
        }
    }

    public static boolean isSafeModeActive() {
        return safeModeActive;
    }

    public static void clearSafeMode() {
        safeModeActive = false;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_SAFE_MODE, false).putInt(KEY_CRASH_STREAK, 0).apply();
        }
    }

    public static String getLastErrorSummary() {
        return lastErrorSummary == null ? "" : lastErrorSummary;
    }

    public static void clearForTests() {
        HOOK_HITS.clear();
        safeModeActive = false;
        draftRecoveryNoticePending = false;
        lastErrorSummary = "";
        prefs = null;
        installed = false;
    }
}

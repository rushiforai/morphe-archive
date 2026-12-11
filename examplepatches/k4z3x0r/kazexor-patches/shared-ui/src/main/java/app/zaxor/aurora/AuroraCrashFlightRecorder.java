/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Aurora X0R v5.1 Crash Flight Recorder &amp; Single-Feature Culprit Isolation Engine.
 *
 * <p>Records the most recently toggled features in a bounded ring buffer and detects rapid
 * crash loops (&gt;= 2 faults within 20 seconds). When a loop is detected, it identifies the
 * most recently enabled feature so the user (or registered app isolator) can turn off ONLY that
 * single suspected feature instead of losing all other customizations.</p>
 */
public final class AuroraCrashFlightRecorder {
    private AuroraCrashFlightRecorder() { }

    public static final int MAX_TRAIL_ITEMS = 8;
    public static final long CRASH_LOOP_WINDOW_MS = 20_000L;

    private static final String KEY_LAST_CRASH_MS = "aurora_fr_last_crash_ms";
    private static final String KEY_CRASH_STREAK = "aurora_fr_crash_streak";
    private static final String KEY_SUSPECT_ID = "aurora_fr_suspect_id";
    private static final String KEY_SUSPECT_LABEL = "aurora_fr_suspect_label";

    /** Optional app-level callback allowing 1-tap disabling of only the single suspected feature. */
    public interface AppFeatureIsolator {
        boolean disableFeatureById(Context ctx, String featureId);
    }

    public static final class ToggleEvent {
        public final String appKey;
        public final String featureId;
        public final String featureLabel;
        public final boolean enabled;
        public final long timestampMs;

        public ToggleEvent(String appKey, String featureId, String featureLabel, boolean enabled, long timestampMs) {
            this.appKey = appKey;
            this.featureId = featureId;
            this.featureLabel = featureLabel;
            this.enabled = enabled;
            this.timestampMs = timestampMs;
        }
    }

    private static final List<ToggleEvent> RECENT_TOGGLES = Collections.synchronizedList(new ArrayList<>());
    private static final Map<String, AppFeatureIsolator> ISOLATORS = new ConcurrentHashMap<>();

    private static volatile long lastCrashTimestampMs;
    private static volatile int rapidCrashStreak;
    private static volatile String suspectedFeatureId = "";
    private static volatile String suspectedFeatureLabel = "";
    private static volatile String lastRedactedCrashSummary = "";

    public static void registerIsolator(String appKey, AppFeatureIsolator isolator) {
        if (appKey == null || appKey.trim().isEmpty()) return;
        String k = appKey.trim();
        if (isolator == null) {
            ISOLATORS.remove(k);
        } else {
            ISOLATORS.put(k, isolator);
        }
    }

    /** Records a feature switch change into the bounded in-memory Flight Recorder trail. */
    public static void recordFeatureToggle(String appKey, String featureId, String featureLabel, boolean enabled) {
        if (featureId == null || featureId.trim().isEmpty()) return;
        String safeApp = appKey != null ? appKey.trim() : "KazeXor";
        String safeId = featureId.trim();
        String safeLabel = featureLabel != null && !featureLabel.trim().isEmpty()
            ? AuroraRedactor.redact(featureLabel.trim())
            : safeId;
        synchronized (RECENT_TOGGLES) {
            if (RECENT_TOGGLES.size() >= MAX_TRAIL_ITEMS) {
                RECENT_TOGGLES.remove(0);
            }
            RECENT_TOGGLES.add(new ToggleEvent(safeApp, safeId, safeLabel, enabled, System.currentTimeMillis()));
        }
    }

    /** Records a crash/fault event and flags a suspected recently-enabled feature if a crash loop occurs. */
    public static boolean recordFaultEvent(Context ctx, String appKey, String source, Throwable err, long nowMs) {
        if (lastCrashTimestampMs > 0L && (nowMs - lastCrashTimestampMs) <= CRASH_LOOP_WINDOW_MS) {
            rapidCrashStreak++;
        } else {
            rapidCrashStreak = 1;
        }
        lastCrashTimestampMs = nowMs;

        String src = source != null && !source.trim().isEmpty() ? source.trim() : "runtime";
        String errType = err != null ? err.getClass().getSimpleName() : "Fault";
        String errMsg = err != null && err.getMessage() != null ? AuroraRedactor.redact(err.getMessage()) : "";
        if (errMsg.length() > 100) errMsg = errMsg.substring(0, 100) + "...";
        lastRedactedCrashSummary = src + " (" + errType + (errMsg.isEmpty() ? "" : ": " + errMsg) + ")";

        boolean loopDetected = rapidCrashStreak >= 2;
        if (loopDetected) {
            ToggleEvent culprit = findMostRecentEnabledToggle();
            if (culprit != null) {
                suspectedFeatureId = culprit.featureId;
                suspectedFeatureLabel = culprit.featureLabel;
            }
        }
        persistState(ctx);
        return loopDetected;
    }

    public static boolean recordFaultEvent(Context ctx, String appKey, String source, Throwable err) {
        return recordFaultEvent(ctx, appKey, source, err, System.currentTimeMillis());
    }

    /** Marks the current session healthy, clearing any active rapid crash streak. */
    public static void markSessionStable(Context ctx) {
        rapidCrashStreak = 0;
        lastCrashTimestampMs = 0L;
        persistState(ctx);
    }

    public static boolean hasSuspectedCulprit(Context ctx) {
        hydrateIfNeeded(ctx);
        return suspectedFeatureId != null && !suspectedFeatureId.isEmpty();
    }

    public static String getSuspectedFeatureId(Context ctx) {
        hydrateIfNeeded(ctx);
        return suspectedFeatureId != null ? suspectedFeatureId : "";
    }

    public static String getSuspectedFeatureLabel(Context ctx) {
        hydrateIfNeeded(ctx);
        return suspectedFeatureLabel != null ? suspectedFeatureLabel : "";
    }

    public static int getRapidCrashStreak() {
        return rapidCrashStreak;
    }

    /** Attempts to disable ONLY the suspected culprit feature via registered app isolator. */
    public static boolean isolateSuspectedFeature(Context ctx, String appKey) {
        hydrateIfNeeded(ctx);
        String id = suspectedFeatureId;
        if (id == null || id.isEmpty()) return false;
        AppFeatureIsolator isolator = findIsolator(appKey);
        boolean disabled = false;
        if (isolator != null) {
            try {
                disabled = isolator.disableFeatureById(ctx, id);
            } catch (Throwable ignored) { }
        }
        if (disabled) {
            suspectedFeatureId = "";
            suspectedFeatureLabel = "";
            rapidCrashStreak = 0;
            persistState(ctx);
        }
        return disabled;
    }

    public static List<ToggleEvent> recentToggles() {
        synchronized (RECENT_TOGGLES) {
            return new ArrayList<>(RECENT_TOGGLES);
        }
    }

    /** Formats a concise, PII-redacted Flight Recorder appendix for Hook Health &amp; Support reports. */
    public static String buildFlightRecorderAppendix(boolean vi) {
        StringBuilder sb = new StringBuilder();
        if (suspectedFeatureId != null && !suspectedFeatureId.isEmpty()) {
            sb.append("\u2022 ").append(vi ? "Nghi vấn gây lỗi gần nhất: " : "Suspected Culprit Feature: ")
                .append(suspectedFeatureLabel).append(" [").append(suspectedFeatureId).append("]\n");
        }
        if (lastRedactedCrashSummary != null && !lastRedactedCrashSummary.isEmpty()) {
            sb.append("\u2022 ").append(vi ? "Hộp đen sự cố gần nhất: " : "Flight Recorder Fault: ")
                .append(lastRedactedCrashSummary).append('\n');
        }
        List<ToggleEvent> trail = recentToggles();
        if (!trail.isEmpty()) {
            StringBuilder t = new StringBuilder();
            int start = Math.max(0, trail.size() - 4);
            for (int i = start; i < trail.size(); i++) {
                ToggleEvent ev = trail.get(i);
                if (t.length() > 0) t.append(" -> ");
                t.append(ev.featureId).append(ev.enabled ? "=ON" : "=OFF");
            }
            sb.append("\u2022 ").append(vi ? "Chuỗi bật/tắt gần đây: " : "Recent Toggle Trail: ").append(t);
        }
        return AuroraRedactor.redact(sb.toString().trim());
    }

    public static void resetForTests() {
        RECENT_TOGGLES.clear();
        ISOLATORS.clear();
        lastCrashTimestampMs = 0L;
        rapidCrashStreak = 0;
        suspectedFeatureId = "";
        suspectedFeatureLabel = "";
        lastRedactedCrashSummary = "";
    }

    private static ToggleEvent findMostRecentEnabledToggle() {
        synchronized (RECENT_TOGGLES) {
            for (int i = RECENT_TOGGLES.size() - 1; i >= 0; i--) {
                ToggleEvent ev = RECENT_TOGGLES.get(i);
                if (ev.enabled) return ev;
            }
        }
        return null;
    }

    private static AppFeatureIsolator findIsolator(String appKey) {
        if (appKey == null) return null;
        AppFeatureIsolator exact = ISOLATORS.get(appKey.trim());
        if (exact != null) return exact;
        String lower = appKey.trim().toLowerCase(Locale.US);
        for (Map.Entry<String, AppFeatureIsolator> e : ISOLATORS.entrySet()) {
            String k = e.getKey().toLowerCase(Locale.US);
            if (lower.contains(k) || k.contains(lower)) return e.getValue();
        }
        return null;
    }

    private static void hydrateIfNeeded(Context ctx) {
        if (ctx == null || (!suspectedFeatureId.isEmpty() && lastCrashTimestampMs > 0L)) return;
        try {
            Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            SharedPreferences sp = appCtx.getSharedPreferences(AuroraConfig.PREFS_NAME, Context.MODE_PRIVATE);
            if (lastCrashTimestampMs == 0L) {
                lastCrashTimestampMs = sp.getLong(KEY_LAST_CRASH_MS, 0L);
                rapidCrashStreak = sp.getInt(KEY_CRASH_STREAK, 0);
            }
            if (suspectedFeatureId.isEmpty()) {
                String savedId = sp.getString(KEY_SUSPECT_ID, "");
                String savedLabel = sp.getString(KEY_SUSPECT_LABEL, "");
                if (savedId != null && !savedId.isEmpty()) {
                    suspectedFeatureId = savedId;
                    suspectedFeatureLabel = savedLabel != null && !savedLabel.isEmpty() ? savedLabel : savedId;
                }
            }
        } catch (Throwable ignored) { }
    }

    private static void persistState(Context ctx) {
        if (ctx == null) return;
        try {
            Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            appCtx.getSharedPreferences(AuroraConfig.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_CRASH_MS, lastCrashTimestampMs)
                .putInt(KEY_CRASH_STREAK, rapidCrashStreak)
                .putString(KEY_SUSPECT_ID, suspectedFeatureId != null ? suspectedFeatureId : "")
                .putString(KEY_SUSPECT_LABEL, suspectedFeatureLabel != null ? suspectedFeatureLabel : "")
                .apply();
        } catch (Throwable ignored) { }
    }
}

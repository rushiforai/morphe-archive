/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Live Hook Health &amp; CrashGuard Telemetry registry shared across all KazeXor patched apps.
 *
 * <p>Records lock-free runtime hook invocations and shielded CrashGuard recoveries in memory,
 * computes an honest health score (0–100), and renders a Spatial Glass telemetry dashboard with
 * 1-tap PII-redacted export via {@link AuroraRedactor}.</p>
 */
public final class AuroraHookHealth {
    private AuroraHookHealth() { }

    private static final int MAX_RECENT_EVENTS = 16;
    private static final long PROCESS_START_MS = System.currentTimeMillis();

    private static final ConcurrentHashMap<String, AtomicLong> CATEGORY_HITS = new ConcurrentHashMap<>();
    private static final AtomicInteger TOTAL_HOOK_HITS = new AtomicInteger(0);
    private static final AtomicInteger CRASHES_GUARDED = new AtomicInteger(0);
    private static final List<String> RECENT_GUARDED_EVENTS = Collections.synchronizedList(new ArrayList<>());

    /** Records a successful hook execution inside a feature category (lock-free hot path). */
    public static void recordHookHit(String category) {
        if (category == null || category.trim().isEmpty()) return;
        TOTAL_HOOK_HITS.incrementAndGet();
        String key = category.trim();
        AtomicLong counter = CATEGORY_HITS.get(key);
        if (counter == null) {
            AtomicLong created = new AtomicLong(0L);
            AtomicLong prev = CATEGORY_HITS.putIfAbsent(key, created);
            counter = prev != null ? prev : created;
        }
        counter.incrementAndGet();
    }

    /** Records a guarded exception intercepted safely without crashing the host application. */
    public static void recordCrashGuarded(String source, Throwable err) {
        CRASHES_GUARDED.incrementAndGet();
        String src = source != null && !source.trim().isEmpty() ? source.trim() : "unknown";
        String type = err != null ? err.getClass().getSimpleName() : "Error";
        String msg = err != null && err.getMessage() != null ? AuroraRedactor.redact(err.getMessage()) : "";
        if (msg.length() > 90) msg = msg.substring(0, 90) + "...";
        String line = src + " (" + type + (msg.isEmpty() ? "" : (": " + msg)) + ")";
        synchronized (RECENT_GUARDED_EVENTS) {
            if (RECENT_GUARDED_EVENTS.size() >= MAX_RECENT_EVENTS) {
                RECENT_GUARDED_EVENTS.remove(0);
            }
            RECENT_GUARDED_EVENTS.add(line);
        }
    }

    public static int totalHookHits() {
        return TOTAL_HOOK_HITS.get();
    }

    public static int guardedCrashCount() {
        return CRASHES_GUARDED.get();
    }

    /** Computes an honest 0..100 runtime health score based on Safe Mode &amp; guarded crash events. */
    public static int computeHealthScore(boolean safeMode) {
        int guarded = CRASHES_GUARDED.get();
        int score = 100 - Math.min(60, guarded * 10);
        if (safeMode) score = Math.min(score, 90);
        return Math.max(20, score);
    }

    public static List<String> recentGuardedEvents() {
        synchronized (RECENT_GUARDED_EVENTS) {
            return new ArrayList<>(RECENT_GUARDED_EVENTS);
        }
    }

    /** Builds a structured, PII-redacted diagnostic report ready for Glass display or GitHub export. */
    public static String buildRedactedReport(String appName, int activeCount, int appliedCount,
            boolean safeMode, boolean vi) {
        long upSec = Math.max(0L, (System.currentTimeMillis() - PROCESS_START_MS) / 1000L);
        String upText = upSec >= 3600
            ? String.format(Locale.US, "%dh %dm", upSec / 3600, (upSec % 3600) / 60)
            : (upSec >= 60 ? String.format(Locale.US, "%dm %ds", upSec / 60, upSec % 60) : (upSec + "s"));
        int score = computeHealthScore(safeMode);
        int hits = TOTAL_HOOK_HITS.get();
        int guarded = CRASHES_GUARDED.get();

        StringBuilder sb = new StringBuilder();
        sb.append(score).append("/100\n");
        sb.append("\u2022 ").append(vi ? "Ứng dụng: " : "Application: ")
            .append(appName != null ? appName : "KazeXor X0R").append('\n');
        sb.append("\u2022 ").append(vi ? "Trạng thái vận hành: " : "Runtime State: ")
            .append(safeMode
                ? (vi ? "Chế Độ An Toàn (Safe Mode)" : "Safe Mode Active")
                : (guarded == 0 ? (vi ? "Xanh mượt • Ổn định 100%" : "Optimal • Zero Faults")
                    : (vi ? "Đang được CrashGuard bảo vệ" : "Protected by CrashGuard"))).append('\n');
        sb.append("\u2022 ").append(vi ? "Tính năng đang bật: " : "Active Suites/Controls: ")
            .append(activeCount).append(" / ").append(Math.max(appliedCount, activeCount)).append('\n');
        sb.append("\u2022 ").append(vi ? "Thời gian chạy phiên: " : "Session Uptime: ").append(upText).append('\n');
        sb.append("\u2022 ").append(vi ? "Lượt hook đã thực thi: " : "Verified Hook Hits: ").append(hits).append('\n');
        sb.append("\u2022 ").append(vi ? "Sự cố CrashGuard đã đỡ: " : "CrashGuard Shielded Events: ").append(guarded).append('\n');

        if (!CATEGORY_HITS.isEmpty()) {
            StringBuilder cats = new StringBuilder();
            int shown = 0;
            for (Map.Entry<String, AtomicLong> e : CATEGORY_HITS.entrySet()) {
                if (shown >= 6) break;
                if (cats.length() > 0) cats.append(", ");
                cats.append(e.getKey()).append('=').append(e.getValue().get());
                shown++;
            }
            sb.append("\u2022 ").append(vi ? "Nhóm đang sống: " : "Live Categories: ").append(cats).append('\n');
        }
        List<String> events = recentGuardedEvents();
        if (!events.isEmpty()) {
            sb.append("\u2022 ").append(vi ? "Nhật ký đỡ đạn gần nhất: " : "Latest Shielded Event: ")
                .append(events.get(events.size() - 1)).append('\n');
        }
        String flightAppendix = AuroraCrashFlightRecorder.buildFlightRecorderAppendix(vi);
        if (!flightAppendix.isEmpty()) {
            sb.append(flightAppendix);
        }
        return AuroraRedactor.redact(sb.toString().trim());
    }

    /** Opens the Aurora v5.0 Live Hook Health &amp; CrashGuard Telemetry Sheet. */
    public static Dialog showHealthDashboardSheet(Activity activity, AuroraTokens.BrandSpec brand,
            int activeCount, int appliedCount) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        String lang = AuroraI18n.resolveForAurora(activity, false);
        boolean vi = "vi".equals(lang);
        boolean safeMode = AuroraSafeMode.isEnabled(activity);
        String appName = brand != null && brand.appName != null ? brand.appName : "KazeXor X0R";
        String report = buildRedactedReport(appName, activeCount, appliedCount, safeMode, vi);

        return AuroraComponents.showGlassMessageModal(activity, brand,
            vi ? "Khám Bệnh Hook & CrashGuard" : "Live Hook Health & CrashGuard",
            vi ? "Đo trực tiếp tại bộ nhớ • Tự động ẩn PII 100%" : "Live in-memory telemetry • 100% PII-redacted",
            report, false,
            vi ? "Chép Báo Cáo Sạch" : "Copy Clean Report", () -> {
                try {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("X0R Hook Health", report));
                        Toast.makeText(activity,
                            vi ? "Đã chép báo cáo sức khỏe Hook sạch PII" : "Copied PII-redacted health report",
                            Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) { }
            },
            vi ? "Trung Tâm Hỗ Trợ" : "Support Center",
            () -> AuroraSupportCenterDialog.show(activity, brand, activeCount, appliedCount, lang),
            vi ? "Đóng" : "Close", null);
    }

    /** Resets telemetry counters for deterministic unit tests. */
    public static void resetForTests() {
        CATEGORY_HITS.clear();
        TOTAL_HOOK_HITS.set(0);
        CRASHES_GUARDED.set(0);
        RECENT_GUARDED_EVENTS.clear();
    }
}

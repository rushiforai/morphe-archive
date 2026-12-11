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
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Universal 1-Tap Smart Scenario Presets &amp; 1-Tap Undo Snapshot engine for Aurora X0R v5.1.
 *
 * <p>Allows users across Zalo, Google Photos, Locket, and Netflix to switch between curated
 * daily usage scenarios (Stealth Privacy, OLED 120Hz Smooth, Work Focus, Battery Saver) with
 * automatic pre-change {@code .kxprof} snapshot capture for instant 1-tap rollback.</p>
 */
public final class AuroraPresetProfiles {
    private AuroraPresetProfiles() { }

    public static final String PRESET_STEALTH = "stealth";
    public static final String PRESET_OLED_SMOOTH = "oled_120hz";
    public static final String PRESET_WORK_FOCUS = "work_focus";
    public static final String PRESET_BATTERY_SAVER = "battery_saver";

    private static final String KEY_UNDO_SNAPSHOT_PREFIX = "aurora_preset_undo_";
    private static final String KEY_ACTIVE_PRESET_PREFIX = "aurora_preset_active_";

    /** Per-app scenario callback that applies non-destructive toggles strictly gated by applied patches. */
    public interface AppPresetHandler {
        /** Applies the selected scenario and returns the number of app toggles updated. */
        int applyScenario(Context ctx, String presetId);
    }

    public static final class ApplyResult {
        public final boolean ok;
        public final String presetId;
        public final int appTogglesUpdated;
        public final boolean snapshotSaved;

        public ApplyResult(boolean ok, String presetId, int appTogglesUpdated, boolean snapshotSaved) {
            this.ok = ok;
            this.presetId = presetId;
            this.appTogglesUpdated = appTogglesUpdated;
            this.snapshotSaved = snapshotSaved;
        }
    }

    private static final Map<String, AppPresetHandler> HANDLERS = new ConcurrentHashMap<>();
    private static final Map<String, String> MEMORY_UNDO_SNAPSHOTS = new ConcurrentHashMap<>();
    private static final Map<String, String> MEMORY_ACTIVE_PRESET = new ConcurrentHashMap<>();

    public static void registerAppHandler(String appKey, AppPresetHandler handler) {
        if (appKey == null || appKey.trim().isEmpty()) return;
        String k = appKey.trim();
        if (handler == null) {
            HANDLERS.remove(k);
        } else {
            HANDLERS.put(k, handler);
        }
    }

    public static boolean isKnownPreset(String presetId) {
        return PRESET_STEALTH.equals(presetId)
            || PRESET_OLED_SMOOTH.equals(presetId)
            || PRESET_WORK_FOCUS.equals(presetId)
            || PRESET_BATTERY_SAVER.equals(presetId);
    }

    public static String getActivePreset(Context ctx, String appKey) {
        String safeKey = sanitizeKey(appKey);
        String mem = MEMORY_ACTIVE_PRESET.get(safeKey);
        if (mem != null) return mem;
        if (ctx != null) {
            try {
                SharedPreferences sp = prefs(ctx);
                if (sp != null) {
                    String saved = sp.getString(KEY_ACTIVE_PRESET_PREFIX + safeKey, "");
                    if (saved != null) {
                        MEMORY_ACTIVE_PRESET.put(safeKey, saved);
                        return saved;
                    }
                }
            } catch (Throwable ignored) { }
        }
        return "";
    }

    public static boolean hasUndoSnapshot(Context ctx, String appKey) {
        String snap = loadUndoSnapshot(ctx, sanitizeKey(appKey));
        return snap != null && snap.startsWith(AuroraProfileBackup.MAGIC_PREFIX);
    }

    /** Captures a sanitized rollback snapshot and applies Aurora + app-specific scenario toggles. */
    public static ApplyResult applyPreset(Context ctx, String appKey, String presetId) {
        if (!isKnownPreset(presetId)) {
            return new ApplyResult(false, "", 0, false);
        }
        String safeKey = sanitizeKey(appKey);
        boolean savedSnapshot = false;
        try {
            String snap = ctx != null
                ? AuroraProfileBackup.exportCurrentForApp(ctx, appKey != null ? appKey.trim() : safeKey)
                : AuroraProfileBackup.exportProfile(safeKey, new AuroraConfig(), null);
            if (snap != null && snap.startsWith(AuroraProfileBackup.MAGIC_PREFIX)) {
                saveUndoSnapshot(ctx, safeKey, snap);
                savedSnapshot = true;
            }
        } catch (Throwable ignored) { }

        if (ctx != null) {
            try {
                AuroraConfig cfg = AuroraConfig.load(ctx);
                applyAuroraVisualPreset(cfg, presetId);
                cfg.save(ctx);
            } catch (Throwable ignored) { }
        }

        int appUpdated = 0;
        AppPresetHandler handler = findHandler(appKey);
        if (handler != null) {
            try {
                appUpdated = Math.max(0, handler.applyScenario(ctx, presetId));
            } catch (Throwable err) {
                AuroraHookHealth.recordCrashGuarded("Preset:" + presetId, err);
            }
        }

        saveActivePreset(ctx, safeKey, presetId);
        AuroraCrashFlightRecorder.recordFeatureToggle(safeKey, "preset:" + presetId,
            presetTitle(presetId, false), true);
        return new ApplyResult(true, presetId, appUpdated, savedSnapshot);
    }

    /** Restores the exact non-sensitive settings snapshot captured before the last preset change. */
    public static AuroraProfileBackup.ImportResult undoLastPreset(Context ctx, String appKey) {
        String safeKey = sanitizeKey(appKey);
        String snap = loadUndoSnapshot(ctx, safeKey);
        if (snap == null || !snap.startsWith(AuroraProfileBackup.MAGIC_PREFIX)) {
            return new AuroraProfileBackup.ImportResult(false, safeKey, 0, 0, "No snapshot saved");
        }
        AuroraProfileBackup.ImportResult res = ctx != null
            ? AuroraProfileBackup.importIntoApp(ctx, appKey != null ? appKey.trim() : safeKey, snap)
            : AuroraProfileBackup.parseProfile(snap, null, null);
        if (res.ok) {
            clearUndoSnapshot(ctx, safeKey);
            saveActivePreset(ctx, safeKey, "");
        }
        return res;
    }

    /** Computes deterministic AuroraConfig adjustments for a scenario preset (pure JVM testable). */
    public static void applyAuroraVisualPreset(AuroraConfig cfg, String presetId) {
        if (cfg == null || !isKnownPreset(presetId)) return;
        if (PRESET_STEALTH.equals(presetId)) {
            cfg.surfaceMode = AuroraConfig.SURFACE_AMOLED;
            cfg.perfMode = AuroraConfig.PERF_BALANCED;
            cfg.bannerGlow = false;
        } else if (PRESET_OLED_SMOOTH.equals(presetId)) {
            cfg.surfaceMode = AuroraConfig.SURFACE_AMOLED;
            cfg.perfMode = AuroraConfig.PERF_ULTRA;
            cfg.highRefreshRate = true;
            cfg.bannerGlow = true;
        } else if (PRESET_WORK_FOCUS.equals(presetId)) {
            cfg.perfMode = AuroraConfig.PERF_BALANCED;
            cfg.bannerGlow = false;
        } else if (PRESET_BATTERY_SAVER.equals(presetId)) {
            cfg.surfaceMode = AuroraConfig.SURFACE_AMOLED;
            cfg.perfMode = AuroraConfig.PERF_MINIMAL;
            cfg.highRefreshRate = false;
            cfg.bannerGlow = false;
        }
    }

    public static String presetTitle(String presetId, boolean vi) {
        if (PRESET_STEALTH.equals(presetId)) {
            return vi ? "Ẩn Danh & Riêng Tư Tối Đa" : "Stealth Privacy Max";
        }
        if (PRESET_OLED_SMOOTH.equals(presetId)) {
            return vi ? "OLED Đen Tuyền & Siêu Mượt 120Hz" : "OLED True-Black & 120Hz Smooth";
        }
        if (PRESET_WORK_FOCUS.equals(presetId)) {
            return vi ? "Tập Trung Công Việc (Work Focus)" : "Work & Focus Mode";
        }
        if (PRESET_BATTERY_SAVER.equals(presetId)) {
            return vi ? "Tiết Kiệm Pin & Giảm Dữ Liệu" : "Battery & Bandwidth Saver";
        }
        return presetId != null ? presetId : "";
    }

    public static String presetSubtitle(String presetId, boolean vi) {
        if (PRESET_STEALTH.equals(presetId)) {
            return vi
                ? "Bật các khiên ẩn danh, chống theo dõi, xóa EXIF, bảo vệ màn hình gần đây & giao diện tối ít lộ sáng"
                : "Enables applied privacy shields, EXIF scrubbing, recents protection & low-glare AMOLED chrome";
        }
        if (PRESET_OLED_SMOOTH.equals(presetId)) {
            return vi
                ? "Đẩy tối đa 120Hz, nền đen thuần OLED #000000 & hiệu ứng Aurora Ultra mượt mà"
                : "Enables 120Hz high refresh rate, pure #000000 AMOLED surfaces & fluid Aurora Ultra motion";
        }
        if (PRESET_WORK_FOCUS.equals(presetId)) {
            return vi
                ? "Ưu tiên tập trung: dọn dẹp rác feed, giảm làm phiền, bật các khiên chống bấm nhầm trong công việc"
                : "Prioritizes focus: declutters noisy feeds, silences distractions & arms accidental-tap guards";
        }
        if (PRESET_BATTERY_SAVER.equals(presetId)) {
            return vi
                ? "Hạ tải hiệu ứng, tắt tự phát video nặng, ưu tiên nền đen OLED để kéo dài thời lượng pin"
                : "Reduces animations, curbs heavy video autoplay & favors AMOLED dark surfaces to stretch battery";
        }
        return "";
    }

    /** Opens the Aurora v5.1 1-Tap Scenario Presets &amp; Undo Glass Action Sheet. */
    public static Dialog showScenarioSheet(Activity activity, AuroraTokens.BrandSpec brand,
            Runnable onApplied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        String lang = AuroraI18n.resolveForAurora(activity, false);
        boolean vi = "vi".equals(lang);
        String appKey = brand != null && brand.appName != null ? brand.appName.trim() : "KazeXor";
        String active = getActivePreset(activity, appKey);

        List<AuroraComponents.SheetAction> actions = new ArrayList<>();
        String[] ordered = new String[] {
            PRESET_STEALTH, PRESET_OLED_SMOOTH, PRESET_WORK_FOCUS, PRESET_BATTERY_SAVER
        };
        for (final String id : ordered) {
            boolean selected = id.equals(active);
            actions.add(AuroraComponents.SheetAction.choice(
                presetTitle(id, vi),
                presetSubtitle(id, vi),
                selected,
                () -> {
                    ApplyResult res = applyPreset(activity, appKey, id);
                    if (res.ok) {
                        Toast.makeText(activity,
                            vi ? ("Đã kích hoạt kịch bản: " + presetTitle(id, true)
                                    + (res.appTogglesUpdated > 0 ? " (" + res.appTogglesUpdated + " mục)" : ""))
                                : ("Applied preset: " + presetTitle(id, false)
                                    + (res.appTogglesUpdated > 0 ? " (" + res.appTogglesUpdated + " toggles)" : "")),
                            Toast.LENGTH_SHORT).show();
                        if (onApplied != null) onApplied.run();
                    }
                }));
        }

        String secondaryLabel = hasUndoSnapshot(activity, appKey)
            ? (vi ? "Hoàn Tác Kịch Bản Trước" : "Undo Last Preset")
            : (vi ? "Đóng" : "Close");
        Runnable onSecondary = hasUndoSnapshot(activity, appKey)
            ? () -> {
                AuroraProfileBackup.ImportResult undone = undoLastPreset(activity, appKey);
                Toast.makeText(activity, undone.ok
                    ? (vi ? "Đã hoàn tác cấu hình trước khi đổi kịch bản!" : "Restored previous configuration!")
                    : (vi ? "Không có bản lưu trước để hoàn tác" : "No previous snapshot available"),
                    Toast.LENGTH_SHORT).show();
                if (undone.ok && onApplied != null) onApplied.run();
            }
            : null;

        return AuroraComponents.showGlassActionSheet(activity, brand,
            vi ? "Kịch Bản Thông Minh 1 Chạm" : "1-Tap Smart Scenarios",
            vi ? "Chuyển nhanh cấu hình theo ngữ cảnh • Tự lưu bản dự phòng để hoàn tác 1 chạm"
                : "Switch modes in one tap • Auto-saves a rollback snapshot before changing anything",
            actions, secondaryLabel, onSecondary);
    }

    public static void resetForTests() {
        HANDLERS.clear();
        MEMORY_UNDO_SNAPSHOTS.clear();
        MEMORY_ACTIVE_PRESET.clear();
    }

    private static AppPresetHandler findHandler(String appKey) {
        if (appKey == null) return null;
        AppPresetHandler exact = HANDLERS.get(appKey.trim());
        if (exact != null) return exact;
        String lower = appKey.trim().toLowerCase(java.util.Locale.US);
        for (Map.Entry<String, AppPresetHandler> e : HANDLERS.entrySet()) {
            String k = e.getKey().toLowerCase(java.util.Locale.US);
            if (lower.contains(k) || k.contains(lower)) return e.getValue();
        }
        return null;
    }

    private static SharedPreferences prefs(Context ctx) {
        if (ctx == null) return null;
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        return appCtx.getSharedPreferences(AuroraConfig.PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void saveUndoSnapshot(Context ctx, String safeKey, String snap) {
        MEMORY_UNDO_SNAPSHOTS.put(safeKey, snap);
        SharedPreferences sp = prefs(ctx);
        if (sp != null) {
            try { sp.edit().putString(KEY_UNDO_SNAPSHOT_PREFIX + safeKey, snap).apply(); } catch (Throwable ignored) { }
        }
    }

    private static String loadUndoSnapshot(Context ctx, String safeKey) {
        String mem = MEMORY_UNDO_SNAPSHOTS.get(safeKey);
        if (mem != null && !mem.isEmpty()) return mem;
        SharedPreferences sp = prefs(ctx);
        if (sp != null) {
            try {
                String saved = sp.getString(KEY_UNDO_SNAPSHOT_PREFIX + safeKey, "");
                if (saved != null && !saved.isEmpty()) {
                    MEMORY_UNDO_SNAPSHOTS.put(safeKey, saved);
                    return saved;
                }
            } catch (Throwable ignored) { }
        }
        return "";
    }

    private static void clearUndoSnapshot(Context ctx, String safeKey) {
        MEMORY_UNDO_SNAPSHOTS.remove(safeKey);
        SharedPreferences sp = prefs(ctx);
        if (sp != null) {
            try { sp.edit().remove(KEY_UNDO_SNAPSHOT_PREFIX + safeKey).apply(); } catch (Throwable ignored) { }
        }
    }

    private static void saveActivePreset(Context ctx, String safeKey, String presetId) {
        MEMORY_ACTIVE_PRESET.put(safeKey, presetId != null ? presetId : "");
        SharedPreferences sp = prefs(ctx);
        if (sp != null) {
            try { sp.edit().putString(KEY_ACTIVE_PRESET_PREFIX + safeKey, presetId != null ? presetId : "").apply(); } catch (Throwable ignored) { }
        }
    }

    private static String sanitizeKey(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "kazexor";
        StringBuilder sb = new StringBuilder();
        String trimmed = raw.trim().toLowerCase(java.util.Locale.US);
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_') {
                sb.append(c);
            }
        }
        return sb.length() > 0 ? sb.toString() : "kazexor";
    }
}

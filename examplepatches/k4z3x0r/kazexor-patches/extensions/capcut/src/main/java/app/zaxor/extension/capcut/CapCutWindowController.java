// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutWindowController.java
// Java / Android API 26+ / AMOLED, 120Hz, Color-Grading-Safe Dimmer, Safe-Zone Grid, Orientation, Back Guard & Floating X0R Pill

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class CapCutWindowController {
    private static final String TAG_DIMMER = "zaxor_capcut_dimmer";
    private static final String TAG_GRID = "zaxor_capcut_safe_grid";
    private static final String TAG_MATTE = "zaxor_capcut_cinema_matte";
    private static final String TAG_MATTE_GUIDES = "zaxor_capcut_cinema_matte_guides";
    private static final String TAG_WB_REF = "zaxor_capcut_wb_ref";
    private static final String TAG_GOLDEN = "zaxor_capcut_golden_ratio";
    private static final String TAG_OFFLINE = "zaxor_capcut_offline_badge";
    private static final String TAG_PILL = "zaxor_capcut_x0r_pill";

    private static final WeakHashMap<Activity, Boolean> WE_SET_KEEP_ON = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> WE_SET_SECURE = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Float> SAVED_BRIGHTNESS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> SAVED_ORIENTATION = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Float> SAVED_FONT_SCALE = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> OWNED_MONOCHROME = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Object> BACK_CALLBACKS = new WeakHashMap<>();
    private static volatile Paint monochromePaint;

    private static volatile long lastBackPressMs = 0L;
    private static volatile long exportStartMs = 0L;
    private static volatile long editSessionStartMs = 0L;
    private static volatile boolean sessionReminderShown = false;
    private static volatile boolean startupEditTabApplied = false;

    private CapCutWindowController() { }

    public static boolean isEditorActivity(Activity a) {
        if (a == null) return false;
        String n = a.getClass().getName().toLowerCase(Locale.ROOT);
        return n.contains("editactivity") || n.contains(".edit.") || n.contains("cutsame")
                || n.contains("record") || n.contains("camera") || n.contains("preview");
    }

    public static boolean isExportActivity(Activity a) {
        if (a == null) return false;
        String n = a.getClass().getName().toLowerCase(Locale.ROOT);
        return n.contains("export") || n.contains("publish") || n.contains("render");
    }

    public static boolean isMainActivity(Activity a) {
        if (a == null) return false;
        String n = a.getClass().getName().toLowerCase(Locale.ROOT);
        return n.endsWith(".mainactivity") || n.contains("homeactivity");
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof CapCutSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;

        boolean editor = isEditorActivity(activity);
        boolean export = isExportActivity(activity);

        // 1. AMOLED pure black chrome
        if (CapCutSettings.isFeatureActive(CapCutPatchFeature.AMOLED_EDITOR_CANVAS)) {
            try {
                w.setStatusBarColor(Color.BLACK);
                w.setNavigationBarColor(Color.BLACK);
                CapCutLogger.recordHit("amoled_editor_canvas");
            } catch (Throwable ignored) { }
        }

        // 2. 120Hz / adaptive high refresh rate
        if (CapCutSettings.isFeatureActive(CapCutPatchFeature.HIGH_REFRESH_RATE)) {
            AuroraConfig cfg = AuroraConfig.load(activity);
            cfg.highRefreshRate = true;
            AuroraMotion.applyHighRefreshRate(w, cfg);
            CapCutLogger.recordHit("high_refresh_rate");
        }

        // 2b. Home tab ergonomics (clean badges + prioritize Projects/Edit workspace)
        if (isMainActivity(activity)) {
            applyHomeErgonomics(activity);
        }

        // 3. Keep Screen On (Editor & Export wake-lock)
        boolean wantKeepOn = (editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.KEEP_SCREEN_ON_EDITOR))
                || (export && CapCutSettings.isFeatureActive(CapCutPatchFeature.EXPORT_WAKELOCK_CHIME));
        if (wantKeepOn) {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            WE_SET_KEEP_ON.put(activity, Boolean.TRUE);
            CapCutLogger.recordHit(export ? "export_wakelock_chime" : "keep_screen_on_editor");
        } else if (Boolean.TRUE.equals(WE_SET_KEEP_ON.remove(activity))) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        // 4. Privacy Recents Shield (FLAG_SECURE)
        boolean wantSecure = CapCutSettings.isFeatureActive(CapCutPatchFeature.PRIVACY_RECENTS_SHIELD)
                || CapCutAppLock.isLockEnabled();
        if (wantSecure) {
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            WE_SET_SECURE.put(activity, Boolean.TRUE);
            CapCutLogger.recordHit("privacy_recents_shield");
        } else if (Boolean.TRUE.equals(WE_SET_SECURE.remove(activity))) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }

        // 5. Outdoor preview brightness boost (Editor/Preview only, restored cleanly on exit)
        if (editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.OUTDOOR_BRIGHTNESS_BOOST)) {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null) {
                if (!SAVED_BRIGHTNESS.containsKey(activity)) {
                    SAVED_BRIGHTNESS.put(activity, lp.screenBrightness);
                }
                lp.screenBrightness = Math.max(0.5f, Math.min(1.0f, CapCutSettings.getBrightnessPct() / 100f));
                w.setAttributes(lp);
                CapCutLogger.recordHit("outdoor_brightness_boost");
            }
        } else if (SAVED_BRIGHTNESS.containsKey(activity)) {
            Float prev = SAVED_BRIGHTNESS.remove(activity);
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && prev != null) {
                lp.screenBrightness = prev;
                w.setAttributes(lp);
            }
        }

        // 6. Editor orientation lock (restorable)
        if (editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.EDITOR_ORIENTATION_LOCK)) {
            int mode = CapCutSettings.getOrientationMode();
            if (mode > 0) {
                if (!SAVED_ORIENTATION.containsKey(activity)) {
                    SAVED_ORIENTATION.put(activity, activity.getRequestedOrientation());
                }
                int target = mode == 1 ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        : (mode == 2 ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        : ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                try {
                    activity.setRequestedOrientation(target);
                    CapCutLogger.recordHit("editor_orientation_lock");
                } catch (Throwable ignored) { }
            }
        } else if (SAVED_ORIENTATION.containsKey(activity)) {
            Integer prev = SAVED_ORIENTATION.remove(activity);
            if (prev != null) {
                try { activity.setRequestedOrientation(prev); } catch (Throwable ignored) { }
            }
        }

        // 7. Color-grading-safe OLED night dimmer (auto-bypassed inside Editor/Preview!)
        applyNightDimmer(activity, !editor);

        // 7b. Wave R: B&W luminance contrast check mode (Editor/Preview GPU grayscale) + Custom UI font scale
        applyMonochromeLumaCheck(activity, editor);
        applyCustomFontScale(activity);

        // 8. Framing & social safe-zone grid overlay (Editor only)
        applySafeZoneGrid(activity, editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.FRAMING_SAFE_ZONE_GRID));
        applyCinemaMatteGuides(activity, editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.CINEMA_MATTE_GUIDES));
        applyGoldenRatioOverlay(activity, editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.GOLDEN_RATIO_OVERLAY));
        applyOfflineEditingBadge(activity, editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.OFFLINE_EDITING_BANNER));

        // 8b. Cinema aspect-ratio matte & 18% gray white-balance reference strip (Editor preview only)
        applyCinemaMatte(activity, editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.ASPECT_RATIO_CINEMA_MATTE));
        applyWhiteBalanceRef(activity, editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.WHITE_BALANCE_REF_PILL));

        // 8c. Wave V first-class editor controls (scrub, density, speed, A-B loop, HC timeline, audio headroom, keys)
        CapCutWaveVEngine.applyToActivity(activity, editor, export);

        // 9. Floating X0R Pill (MainActivity & non-fullscreen screens; hidden during editing/export)
        applyFloatingPill(activity, !editor && !export
                && CapCutSettings.isFeatureActive(CapCutPatchFeature.FLOATING_SETTINGS_PILL));

        // 10. Editor/Export accidental-exit double-back guard (API 33+ OnBackInvokedCallback)
        if ((editor || export) && CapCutSettings.isFeatureActive(CapCutPatchFeature.EDITOR_BACK_GUARD)) {
            installApi33BackGuard(activity);
        }

        // 11. Export pre-flight guards (low storage + thermal status + Wave V pre-export checkpoint & OOM shield)
        if (export) {
            CapCutWaveVEngine.setExportActive(true);
            if (exportStartMs == 0L) {
                exportStartMs = SystemClock.elapsedRealtime();
                CapCutWaveVEngine.maybeCreatePreExportCheckpointAsync(activity);
            }
            if (CapCutDraftManager.isLowStorageForExport(activity)) {
                long free = CapCutDraftManager.queryFreeStorageBytes(activity);
                Toast.makeText(activity,
                        CapCutI18n.t("Low storage warning: only " + CapCutDraftManager.formatBytes(free) + " free!",
                                "Cảnh báo bộ nhớ thấp: chỉ còn " + CapCutDraftManager.formatBytes(free) + " trống!"),
                        Toast.LENGTH_LONG).show();
            }
            checkThermalWarning(activity);
            checkBatteryWarning(activity);
            checkLowBatteryExportWarning(activity);
            showPreExportChecklist(activity);
        }

        // 12. Editor session tracking + eye-rest reminder
        if (editor) {
            CapCutLogger.markEditorSessionOpen();
            if (editSessionStartMs == 0L) {
                editSessionStartMs = SystemClock.elapsedRealtime();
                sessionReminderShown = false;
                CapCutSessionLedger.recordEditorEntry();
            } else if (!sessionReminderShown && CapCutSettings.isFeatureActive(CapCutPatchFeature.EDIT_SESSION_TIMER)) {
                long mins = (SystemClock.elapsedRealtime() - editSessionStartMs) / 60_000L;
                if (mins >= CapCutSettings.getSessionReminderMinutes()) {
                    sessionReminderShown = true;
                    CapCutLogger.recordHit("edit_session_timer");
                    Toast.makeText(activity,
                            CapCutI18n.t("You have been editing for " + mins + " min — take a quick eye break!",
                                    "Bạn đã dựng phim liên tục " + mins + " phút — nghỉ mắt một chút nhé!"),
                            Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        try {
            if (isEditorActivity(activity)) {
                CapCutLogger.markEditorSessionClosedCleanly();
                if (editSessionStartMs > 0L) {
                    long editSec = Math.max(0L, (SystemClock.elapsedRealtime() - editSessionStartMs) / 1000L);
                    CapCutSessionLedger.recordEditorDurationSec(editSec);
                    editSessionStartMs = 0L;
                }
                final Context appCtx = activity.getApplicationContext();
                if (appCtx != null && CapCutSettings.isFeatureActive(CapCutPatchFeature.AUTO_SNAPSHOT_DRAFTS)) {
                    new Thread(() -> CapCutDraftManager.maybeAutoSnapshotDrafts(appCtx), "CapCutX0R-AutoSnap").start();
                }
            }
            if (isExportActivity(activity)) {
                CapCutWaveVEngine.setExportActive(false);
            }
            if (isExportActivity(activity) && exportStartMs > 0L) {
                long sec = Math.max(1L, (SystemClock.elapsedRealtime() - exportStartMs) / 1000L);
                exportStartMs = 0L;
                CapCutSessionLedger.recordCompletedExport(sec);
                boolean warm = Build.VERSION.SDK_INT >= 29 && Api29Thermal.isModerateOrHigher(activity);
                CapCutSettings.recordExportHistory(sec, warm);
                if (CapCutSettings.isFeatureActive(CapCutPatchFeature.EXPORT_WAKELOCK_CHIME) && sec >= 3L) {
                    Toast.makeText(activity.getApplicationContext(),
                            CapCutI18n.t("Export finished in " + sec + "s",
                                    "Xuất video hoàn tất trong " + sec + " giây"),
                            Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Throwable ignored) {
        } finally {
            CapCutWaveVEngine.onActivityDestroyed(activity);
            unregisterApi33BackGuard(activity);
            WE_SET_KEEP_ON.remove(activity);
            WE_SET_SECURE.remove(activity);
            SAVED_BRIGHTNESS.remove(activity);
            SAVED_ORIENTATION.remove(activity);
            SAVED_FONT_SCALE.remove(activity);
            Window w = activity.getWindow();
            if (w != null && w.getDecorView() != null) {
                OWNED_MONOCHROME.remove(w.getDecorView());
            }
        }
    }

    private static void applyMonochromeLumaCheck(Activity activity, boolean editor) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        boolean want = editor && CapCutSettings.isFeatureActive(CapCutPatchFeature.MONOCHROME_LUMA_CHECK);
        try {
            if (want) {
                Paint p = monochromePaint;
                if (p == null) {
                    p = new Paint();
                    ColorMatrix cm = new ColorMatrix();
                    cm.setSaturation(0f);
                    p.setColorFilter(new ColorMatrixColorFilter(cm));
                    monochromePaint = p;
                }
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                OWNED_MONOCHROME.put(decor, Boolean.TRUE);
                CapCutLogger.recordHit("monochrome_luma_check");
            } else if (Boolean.TRUE.equals(OWNED_MONOCHROME.remove(decor))) {
                decor.setLayerType(View.LAYER_TYPE_NONE, null);
            }
        } catch (Throwable ignored) { }
    }

    private static void applyCustomFontScale(Activity activity) {
        try {
            Resources res = activity.getResources();
            if (res == null) return;
            Configuration cfg = res.getConfiguration();
            DisplayMetrics dm = res.getDisplayMetrics();
            if (cfg == null || dm == null) return;
            boolean active = CapCutSettings.isFeatureActive(CapCutPatchFeature.CUSTOM_UI_FONT_SCALE);
            int pct = CapCutSettings.getFontScalePct();
            if (active && pct != 100) {
                float target = pct / 100f;
                if (!SAVED_FONT_SCALE.containsKey(activity)) {
                    SAVED_FONT_SCALE.put(activity, cfg.fontScale);
                }
                if (Math.abs(cfg.fontScale - target) > 0.01f) {
                    cfg.fontScale = target;
                    dm.scaledDensity = dm.density * target;
                    res.updateConfiguration(cfg, dm);
                    CapCutLogger.recordHit("custom_ui_font_scale");
                }
            } else if (SAVED_FONT_SCALE.containsKey(activity)) {
                Float prev = SAVED_FONT_SCALE.remove(activity);
                if (prev != null && Math.abs(cfg.fontScale - prev) > 0.01f) {
                    cfg.fontScale = prev;
                    dm.scaledDensity = dm.density * prev;
                    res.updateConfiguration(cfg, dm);
                }
            }
        } catch (Throwable ignored) { }
    }

    private static void checkThermalWarning(Activity activity) {
        if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.EXPORT_THERMAL_MONITOR)) return;
        if (Build.VERSION.SDK_INT < 29) return;
        try {
            if (Api29Thermal.isModerateOrHigher(activity)) {
                CapCutLogger.recordHit("export_thermal_monitor");
                Toast.makeText(activity,
                        CapCutI18n.t("Device is warm — thermal throttling may slow export.",
                                "Thiết bị đang nóng — giới hạn nhiệt có thể làm chậm quá trình xuất."),
                        Toast.LENGTH_LONG).show();
            }
        } catch (Throwable ignored) { }
    }

    private static void checkBatteryWarning(Activity activity) {
        if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.EXPORT_BATTERY_GUARD)) return;
        try {
            Intent status = activity.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (status == null) return;
            int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int plugged = status.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            if (level >= 0 && scale > 0 && plugged == 0) {
                int pct = (level * 100) / scale;
                if (pct < CapCutSettings.getBatteryMinPct()) {
                    CapCutLogger.recordHit(CapCutPatchFeature.EXPORT_BATTERY_GUARD.id);
                    Toast.makeText(activity,
                            CapCutI18n.t("Low battery (" + pct + "%) — plug in charger before long export.",
                                    "Pin yếu (" + pct + "%) — nên cắm sạc trước khi xuất video dài."),
                            Toast.LENGTH_LONG).show();
                }
            }
        } catch (Throwable ignored) { }
    }

    private static final class Api29Thermal {
        static boolean isModerateOrHigher(Activity activity) {
            PowerManager pm = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_MODERATE;
        }
    }

    private static void applyHomeErgonomics(Activity activity) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        boolean cleanBadges = CapCutHooks.shouldCleanHomeBadges();
        boolean forceEditTab = !startupEditTabApplied && CapCutHooks.shouldForceDefaultEditTab();
        if (!cleanBadges && !forceEditTab) return;
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            try {
                if (cleanBadges) {
                    hideHomeBadgeViews(activity, decor, 0);
                }
                if (forceEditTab && !startupEditTabApplied) {
                    View editTab = findEditTabView(activity, decor, 0);
                    if (editTab != null) {
                        startupEditTabApplied = true;
                        if (!editTab.isSelected()) {
                            editTab.performClick();
                        }
                    }
                }
            } catch (Throwable ignored) { }
        });
    }

    private static void hideHomeBadgeViews(Activity activity, View v, int depth) {
        if (v == null || depth > 14) return;
        int id = v.getId();
        if (id != View.NO_ID && id > 0) {
            try {
                String name = activity.getResources().getResourceEntryName(id).toLowerCase(Locale.ROOT);
                if (name.contains("red_dot") || name.contains("reddot") || name.contains("badge_dot")
                        || name.endsWith("_badge") || name.contains("promo_badge")) {
                    v.setVisibility(View.GONE);
                    return;
                }
            } catch (Throwable ignored) { }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                hideHomeBadgeViews(activity, vg.getChildAt(i), depth + 1);
            }
        }
    }

    private static View findEditTabView(Activity activity, View v, int depth) {
        if (v == null || depth > 14) return null;
        int id = v.getId();
        if (id != View.NO_ID && id > 0 && v.isClickable()) {
            try {
                String name = activity.getResources().getResourceEntryName(id).toLowerCase(Locale.ROOT);
                if (name.contains("tab_edit") || name.contains("edit_tab") || name.contains("home_tab_edit")
                        || name.contains("tab_project")) {
                    return v;
                }
            } catch (Throwable ignored) { }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findEditTabView(activity, vg.getChildAt(i), depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static void applyNightDimmer(Activity activity, boolean allowOnScreen) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_DIMMER);
        int level = CapCutSettings.getDimmerLevel();
        boolean active = allowOnScreen && level > 0
                && CapCutSettings.isFeatureActive(CapCutPatchFeature.OLED_NIGHT_DIMMER);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        int alpha = Math.min(180, Math.round(level * 2.55f));
        int color = CapCutSettings.isDimmerWarm()
                ? Color.argb(alpha, 38, 18, 0)
                : Color.argb(alpha, 0, 0, 0);
        if (existing == null) {
            View overlay = new View(activity);
            overlay.setTag(TAG_DIMMER);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            overlay.setBackgroundColor(color);
            decor.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(color);
        }
        CapCutLogger.recordHit("oled_night_dimmer");
    }

    public static void applyNightDimmerToDialog(Activity host, Dialog dialog) {
        if (host == null || dialog == null || dialog.getWindow() == null) return;
        View decor = dialog.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(TAG_DIMMER);
        int level = CapCutSettings.getDimmerLevel();
        boolean active = level > 0 && CapCutSettings.isFeatureActive(CapCutPatchFeature.OLED_NIGHT_DIMMER);
        if (!active) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        int alpha = Math.min(180, Math.round(level * 2.55f));
        int color = CapCutSettings.isDimmerWarm()
                ? Color.argb(alpha, 38, 18, 0)
                : Color.argb(alpha, 0, 0, 0);
        if (existing == null) {
            View overlay = new View(host);
            overlay.setTag(TAG_DIMMER);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            overlay.setBackgroundColor(color);
            vg.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(color);
        }
    }

    private static void applySafeZoneGrid(Activity activity, boolean show) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_GRID);
        if (!show) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            existing.invalidate();
            return;
        }
        View grid = new View(activity) {
            private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint safe = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                line.setColor(0x6600E5FF);
                line.setStrokeWidth(Math.max(1f, AuroraMotion.dp(activity, 1f)));
                safe.setColor(0x88FFD166);
                safe.setStyle(Paint.Style.STROKE);
                safe.setStrokeWidth(Math.max(1.5f, AuroraMotion.dp(activity, 1.4f)));
                setClickable(false);
                setFocusable(false);
                setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }

            @Override
            protected void onDraw(Canvas c) {
                float w = getWidth();
                float h = getHeight();
                if (w <= 0 || h <= 0) return;
                line.setColor(CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_GRID, 0x6600E5FF));
                line.setStrokeWidth(CapCutWaveVEngine.getTimelineStrokeWidthPx(Math.max(1f, AuroraMotion.dp(activity, 1f))));
                safe.setColor(CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_SAFE_ZONE, 0x88FFD166));
                safe.setStrokeWidth(CapCutWaveVEngine.getTimelineStrokeWidthPx(Math.max(1.5f, AuroraMotion.dp(activity, 1.4f))));
                // Only draw across upper preview region (top 55%) to avoid covering timeline tracks
                float top = h * 0.08f;
                float bot = h * 0.56f;
                float ph = bot - top;
                int style = CapCutSettings.getGridStyle();
                if (style == 1) {
                    // Golden ratio (0.382 / 0.618)
                    c.drawLine(w * 0.382f, top, w * 0.382f, bot, line);
                    c.drawLine(w * 0.618f, top, w * 0.618f, bot, line);
                    c.drawLine(0f, top + ph * 0.382f, w, top + ph * 0.382f, line);
                    c.drawLine(0f, top + ph * 0.618f, w, top + ph * 0.618f, line);
                } else if (style == 2) {
                    // 9:16 TikTok / Reels / Shorts HUD safe-zone margins
                    c.drawRect(w * 0.08f, top + ph * 0.14f, w * 0.84f, bot - ph * 0.22f, safe);
                } else {
                    // Rule of Thirds (3x3)
                    c.drawLine(w / 3f, top, w / 3f, bot, line);
                    c.drawLine((w * 2f) / 3f, top, (w * 2f) / 3f, bot, line);
                    c.drawLine(0f, top + ph / 3f, w, top + ph / 3f, line);
                    c.drawLine(0f, top + (ph * 2f) / 3f, w, top + (ph * 2f) / 3f, line);
                }
            }
        };
        grid.setTag(TAG_GRID);
        decor.addView(grid, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        CapCutLogger.recordHit("framing_safe_zone_grid");
    }

    private static int queryUnpluggedBatteryPct(Context ctx) {
        if (ctx == null) return -1;
        try {
            Intent bat = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (bat == null) return -1;
            int level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                    || status == BatteryManager.BATTERY_STATUS_FULL;
            if (charging || level < 0 || scale <= 0) return -1;
            return Math.round((level * 100f) / scale);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void checkLowBatteryExportWarning(Activity activity) {
        if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.LOW_BATTERY_EXPORT_WARNING)) return;
        int pct = queryUnpluggedBatteryPct(activity);
        if (pct >= 0 && pct <= 20) {
            CapCutLogger.recordHit("low_battery_export_warning");
            Toast.makeText(activity,
                    CapCutI18n.t("Low battery (" + pct + "%) — plug in charger before heavy export!",
                            "Pin yếu (" + pct + "%) — hãy cắm sạc trước khi xuất video nặng!"),
                    Toast.LENGTH_LONG).show();
        }
    }

    private static void showPreExportChecklist(Activity activity) {
        if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.PRE_EXPORT_CHECKLIST)) return;
        long free = CapCutDraftManager.queryFreeStorageBytes(activity);
        boolean warm = Build.VERSION.SDK_INT >= 29 && Api29Thermal.isModerateOrHigher(activity);
        int unpluggedPct = queryUnpluggedBatteryPct(activity);
        String batStr = unpluggedPct >= 0 ? (unpluggedPct + "%") : "AC/OK";
        CapCutLogger.recordHit("pre_export_checklist");
        Toast.makeText(activity,
                CapCutI18n.t(
                        "Export Check • Free: " + CapCutDraftManager.formatBytes(free)
                                + " • Battery: " + batStr + " • Thermal: " + (warm ? "Warm" : "OK"),
                        "Kiểm tra xuất • Trống: " + CapCutDraftManager.formatBytes(free)
                                + " • Pin: " + batStr + " • Nhiệt: " + (warm ? "Nóng" : "Tốt")),
                Toast.LENGTH_LONG).show();
    }

    private static void applyCinemaMatteGuides(Activity activity, boolean show) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_MATTE_GUIDES);
        if (!show) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;
        View matte = new View(activity) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setColor(0x99FF5252);
                p.setStrokeWidth(Math.max(1.5f, AuroraMotion.dp(activity, 1.2f)));
                setClickable(false);
                setFocusable(false);
                setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }

            @Override
            protected void onDraw(Canvas c) {
                float w = getWidth();
                float h = getHeight();
                if (w <= 0 || h <= 0) return;
                p.setColor(CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_OVERLAY, 0x99FF5252));
                p.setStrokeWidth(CapCutWaveVEngine.getTimelineStrokeWidthPx(Math.max(1.5f, AuroraMotion.dp(activity, 1.2f))));
                float top = h * 0.14f;
                float bot = h * 0.50f;
                c.drawLine(0f, top, w, top, p);
                c.drawLine(0f, bot, w, bot, p);
            }
        };
        matte.setTag(TAG_MATTE_GUIDES);
        decor.addView(matte, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        CapCutLogger.recordHit("cinema_matte_guides");
    }

    private static void applyGoldenRatioOverlay(Activity activity, boolean show) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_GOLDEN);
        if (!show) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;
        View golden = new View(activity) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setColor(0x77FFD166);
                p.setStrokeWidth(Math.max(1f, AuroraMotion.dp(activity, 1f)));
                setClickable(false);
                setFocusable(false);
                setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }

            @Override
            protected void onDraw(Canvas c) {
                float w = getWidth();
                float h = getHeight();
                if (w <= 0 || h <= 0) return;
                p.setColor(CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_KEYFRAME, 0x77FFD166));
                p.setStrokeWidth(CapCutWaveVEngine.getTimelineStrokeWidthPx(Math.max(1f, AuroraMotion.dp(activity, 1f))));
                float top = h * 0.08f;
                float bot = h * 0.56f;
                float ph = bot - top;
                c.drawLine(w * 0.382f, top, w * 0.382f, bot, p);
                c.drawLine(w * 0.618f, top, w * 0.618f, bot, p);
                c.drawLine(0f, top + ph * 0.382f, w, top + ph * 0.382f, p);
                c.drawLine(0f, top + ph * 0.618f, w, top + ph * 0.618f, p);
                float cx = w * 0.5f;
                float cy = top + ph * 0.5f;
                float arm = AuroraMotion.dp(activity, 10);
                c.drawLine(cx - arm, cy, cx + arm, cy, p);
                c.drawLine(cx, cy - arm, cx, cy + arm, p);
            }
        };
        golden.setTag(TAG_GOLDEN);
        decor.addView(golden, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        CapCutLogger.recordHit("golden_ratio_overlay");
    }

    private static boolean isDeviceOffline(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            android.net.Network net = cm.getActiveNetwork();
            if (net == null) return true;
            NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            return caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void applyOfflineEditingBadge(Activity activity, boolean show) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_OFFLINE);
        boolean active = show && isDeviceOffline(activity);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextView badge = new TextView(activity);
        badge.setTag(TAG_OFFLINE);
        badge.setText(CapCutI18n.t("OFFLINE • Local", "NGOẠI TUYẾN • Lưu máy"));
        badge.setTextColor(0xFFFFFFFF);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setClickable(false);
        badge.setFocusable(false);
        badge.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        badge.setPadding(AuroraMotion.dp(activity, 8), AuroraMotion.dp(activity, 4),
                AuroraMotion.dp(activity, 8), AuroraMotion.dp(activity, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xB316202A);
        bg.setCornerRadius(AuroraMotion.dp(activity, 12));
        bg.setStroke(AuroraMotion.dp(activity, 1), 0xAA00E5FF);
        badge.setBackground(bg);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        lp.setMarginStart(AuroraMotion.dp(activity, 10));
        lp.topMargin = AuroraMotion.dp(activity, 42);
        decor.addView(badge, lp);
        CapCutLogger.recordHit("offline_editing_banner");
    }

    private static void applyCinemaMatte(Activity activity, boolean show) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_MATTE);
        if (!show) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            existing.invalidate();
            return;
        }
        View matte = new View(activity) {
            private final Paint shade = new Paint();
            private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                shade.setColor(0x99000000);
                border.setColor(0xAA00E5FF);
                border.setStyle(Paint.Style.STROKE);
                border.setStrokeWidth(Math.max(1f, AuroraMotion.dp(activity, 1f)));
                setClickable(false);
                setFocusable(false);
                setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }

            @Override
            protected void onDraw(Canvas c) {
                float w = getWidth();
                float h = getHeight();
                if (w <= 0 || h <= 0) return;
                float top = h * 0.08f;
                float bot = h * 0.56f;
                float ph = bot - top;
                int style = CapCutSettings.getMatteStyle();
                float targetRatio = style == 1 ? 1.85f : (style == 2 ? 0.8f : (style == 3 ? 1.0f : 2.39f));
                float frameW = w;
                float frameH = frameW / targetRatio;
                if (frameH > ph) {
                    frameH = ph;
                    frameW = frameH * targetRatio;
                }
                float left = (w - frameW) * 0.5f;
                float fTop = top + (ph - frameH) * 0.5f;
                float right = left + frameW;
                float fBot = fTop + frameH;
                if (fTop > top) c.drawRect(0f, top, w, fTop, shade);
                if (fBot < bot) c.drawRect(0f, fBot, w, bot, shade);
                if (left > 0f) c.drawRect(0f, fTop, left, fBot, shade);
                if (right < w) c.drawRect(right, fTop, w, fBot, shade);
                c.drawRect(left, fTop, right, fBot, border);
            }
        };
        matte.setTag(TAG_MATTE);
        decor.addView(matte, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        CapCutLogger.recordHit(CapCutPatchFeature.ASPECT_RATIO_CINEMA_MATTE.id);
    }

    private static void applyWhiteBalanceRef(Activity activity, boolean show) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_WB_REF);
        if (!show) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;
        View strip = new View(activity) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                stroke.setColor(0x66FFFFFF);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(Math.max(1f, AuroraMotion.dp(activity, 0.8f)));
                setClickable(false);
                setFocusable(false);
                setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }

            @Override
            protected void onDraw(Canvas c) {
                float w = getWidth();
                float h = getHeight();
                if (w <= 0 || h <= 0) return;
                float third = w / 3f;
                p.setColor(0xFF000000);
                c.drawRect(0f, 0f, third, h, p);
                p.setColor(0xFF777777); // sRGB ~18% neutral reflectance middle gray
                c.drawRect(third, 0f, third * 2f, h, p);
                p.setColor(0xFFFFFFFF); // D65 reference white
                c.drawRect(third * 2f, 0f, w, h, p);
                c.drawRect(0f, 0f, w, h, stroke);
            }
        };
        strip.setTag(TAG_WB_REF);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                AuroraMotion.dp(activity, 54), AuroraMotion.dp(activity, 12), Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        lp.topMargin = AuroraMotion.dp(activity, 44);
        decor.addView(strip, lp);
        CapCutLogger.recordHit(CapCutPatchFeature.WHITE_BALANCE_REF_PILL.id);
    }

    private static void applyFloatingPill(Activity activity, boolean show) {
        ViewGroup decor = getDecor(activity);
        if (decor == null) return;
        View existing = decor.findViewWithTag(TAG_PILL);
        if (!show) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;

        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(0xFFFFFFFF);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setMinWidth(AuroraMotion.dp(activity, 48));
        pill.setMinHeight(AuroraMotion.dp(activity, 48));
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setContentDescription(CapCutI18n.t("Open CapCut X0R Settings", "Mở cài đặt CapCut X0R"));
        AuroraComponents.setButtonRole(pill);
        int padH = AuroraMotion.dp(activity, 12);
        int padV = AuroraMotion.dp(activity, 8);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { 0xE60B1524, 0xE600607D });
        bg.setCornerRadius(AuroraMotion.dp(activity, 24));
        bg.setStroke(AuroraMotion.dp(activity, 1.2f), 0xCC00E5FF);
        pill.setBackground(bg);
        pill.setElevation(AuroraMotion.dp(activity, 6));
        pill.setOnClickListener(v -> CapCutRuntime.openSettings(activity));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        decor.addView(pill, lp);

        pill.post(() -> {
            int dw = decor.getWidth();
            int dh = decor.getHeight();
            float defX = Math.max(0f, dw - pill.getWidth() - AuroraMotion.dp(activity, 14));
            float defY = Math.max(AuroraMotion.dp(activity, 90), dh * 0.24f);
            float sx = CapCutSettings.getPillX(defX);
            float sy = CapCutSettings.getPillY(defY);
            pill.setX(Math.max(0f, Math.min(Math.max(0f, dw - pill.getWidth()), sx)));
            pill.setY(Math.max(AuroraMotion.dp(activity, 48), Math.min(Math.max(0f, dh - pill.getHeight() - AuroraMotion.dp(activity, 64)), sy)));
        });

        final float[] down = new float[4];
        final boolean[] moved = { false };
        pill.setOnTouchListener((v, ev) -> {
            int act = ev.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                down[0] = ev.getRawX();
                down[1] = ev.getRawY();
                down[2] = v.getX();
                down[3] = v.getY();
                moved[0] = false;
                return true;
            } else if (act == MotionEvent.ACTION_MOVE) {
                float dx = ev.getRawX() - down[0];
                float dy = ev.getRawY() - down[1];
                if (Math.abs(dx) > 10f || Math.abs(dy) > 10f) moved[0] = true;
                float nx = Math.max(0f, Math.min(decor.getWidth() - v.getWidth(), down[2] + dx));
                float ny = Math.max(AuroraMotion.dp(activity, 40),
                        Math.min(decor.getHeight() - v.getHeight() - AuroraMotion.dp(activity, 48), down[3] + dy));
                v.setX(nx);
                v.setY(ny);
                return true;
            } else if (act == MotionEvent.ACTION_UP) {
                if (!moved[0]) {
                    v.performClick();
                } else {
                    float snapX = (v.getX() + v.getWidth() * 0.5f < decor.getWidth() * 0.5f)
                            ? AuroraMotion.dp(activity, 8)
                            : Math.max(0f, decor.getWidth() - v.getWidth() - AuroraMotion.dp(activity, 8));
                    v.animate().x(snapX).setDuration(140L).start();
                    CapCutSettings.savePillPos(snapX, v.getY());
                }
                return true;
            }
            return false;
        });
        CapCutLogger.recordHit("floating_settings_pill");
    }

    private static void installApi33BackGuard(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || BACK_CALLBACKS.containsKey(activity)) return;
        Object cb = Api33BackGuard.register(activity, () -> {
            long now = SystemClock.elapsedRealtime();
            if (now - lastBackPressMs < 2000L) {
                lastBackPressMs = 0L;
                unregisterApi33BackGuard(activity);
                activity.finish();
            } else {
                lastBackPressMs = now;
                CapCutLogger.recordHit("editor_back_guard");
                Toast.makeText(activity,
                        CapCutI18n.t("Press Back again to exit editor",
                                "Bấm Back lần nữa để thoát trình dựng"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        if (cb != null) {
            BACK_CALLBACKS.put(activity, cb);
        }
    }

    private static void unregisterApi33BackGuard(Activity activity) {
        if (Build.VERSION.SDK_INT < 33) return;
        Object cb = BACK_CALLBACKS.remove(activity);
        if (cb != null) {
            Api33BackGuard.unregister(activity, cb);
        }
    }

    /** Outlined API 33+ predictive back guard helper so API 26-32 ART class verification stays clean. */
    private static final class Api33BackGuard {
        static Object register(Activity activity, Runnable onBack) {
            try {
                android.window.OnBackInvokedCallback cb = onBack::run;
                activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                return cb;
            } catch (Throwable ignored) {
                return null;
            }
        }

        static void unregister(Activity activity, Object cbObj) {
            if (cbObj instanceof android.window.OnBackInvokedCallback) {
                try {
                    activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                            (android.window.OnBackInvokedCallback) cbObj);
                } catch (Throwable ignored) { }
            }
        }
    }

    private static ViewGroup getDecor(Activity a) {
        Window w = a != null ? a.getWindow() : null;
        View v = w != null ? w.getDecorView() : null;
        return v instanceof ViewGroup ? (ViewGroup) v : null;
    }
}

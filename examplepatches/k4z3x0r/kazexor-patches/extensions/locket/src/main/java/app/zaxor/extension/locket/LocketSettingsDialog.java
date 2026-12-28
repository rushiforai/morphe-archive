/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettingsDialog.java
// Java / Android API 26+ / Aurora v7 Control Hub adapter for Locket

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.zaxor.aurora.AuroraControlHub;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHookHealth;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraPresetProfiles;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraTokens;

public final class LocketSettingsDialog {
    private static final java.util.concurrent.ExecutorService CACHE_CLEANUP =
            java.util.concurrent.Executors.newSingleThreadExecutor(task -> new Thread(task, "LocketCacheCleanup"));

    private static final int LOCKET_GOLD = 0xFFFFB800;
    private static final int LOCKET_AMBER = 0xFFFF7A00;
    private static final int LOCKET_CORAL = 0xFFF43F5E;

    private LocketSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = LocketSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "KazeXor cho Locket 2.6.2 và 2.6.0 trên Android",
                        "Trung tâm điều khiển Aurora v7.0 đồng bộ chuẩn Zalo: Hero Dashboard, Presets & Grouped List",
                        "Mở khóa Locket Gold, huy hiệu sao, video 60s, Ghost Mode & giữ khoảnh khắc đã xóa",
                        "Full Photo Fit nền mờ, chú thích 1000 ký tự, xóa watermark share & SSL/Firebase Guard"
                }
                : new String[]{
                        "KazeXor for Locket 2.6.2 and 2.6.0 on Android",
                        "Zalo-grade Aurora v7.0 Control Center: Hero Dashboard, Presets & Grouped List",
                        "Local Locket Gold, Gold badge, 60s video, Ghost Mode & deleted moment vault",
                        "Blurred Full Photo Fit, 1000-char captions, clean share export & SSL/Firebase Guard"
                };
        return new AuroraTokens.BrandSpec(
                "Locket X0R",
                vi ? "Trung tâm điều khiển Aurora v7.0" : "Aurora v7.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                LOCKET_GOLD,
                LOCKET_AMBER,
                LOCKET_CORAL,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        AuroraControlHub.show(activity, new Host(activity), onDismiss);
    }

    private static void applyLiveState(Activity activity) {
        LocketHooks.refreshTorch();
        LocketRuntime.applyWindowPreferences(activity);
        LocketViewfinderOverlay.syncForActivity(activity);
    }

    private static final class Host extends AuroraControlHub.Host {
        private final Activity activity;

        Host(Activity activity) {
            this.activity = activity;
        }

        @Override public AuroraTokens.BrandSpec brand() {
            return brandSpec(activity);
        }

        @Override public List<AuroraControlHub.Section> sections() {
            List<AuroraControlHub.Section> sections = new ArrayList<>();
            for (LocketPatchFeature.Section section : LocketPatchFeature.Section.values()) {
                List<AuroraControlHub.Feature> features = new ArrayList<>();
                for (LocketPatchFeature f : LocketPatchFeature.values()) {
                    if (f.section != section || !LocketSettings.hasLiveControl(f)) continue;
                    features.add(new AuroraControlHub.Feature(f.id, f.getTitle(), f.getDescription(), f));
                }
                if (!features.isEmpty()) {
                    sections.add(new AuroraControlHub.Section(
                            section.name(), section.getLocalizedTitle(), features));
                }
            }
            return sections;
        }

        @Override public boolean isEnabled(AuroraControlHub.Feature feature) {
            return LocketSettings.isEnabled((LocketPatchFeature) feature.tag());
        }

        @Override public boolean setEnabled(AuroraControlHub.Feature feature, boolean enabled,
                Runnable rebuild) {
            LocketPatchFeature f = (LocketPatchFeature) feature.tag();
            // The PIN flow verifies the current PIN, so the lock never flips from a plain switch.
            if (f == LocketPatchFeature.APP_LOCK) {
                LocketAppLock.promptSetPin(activity, rebuild);
                return false;
            }
            LocketSettings.setEnabled(f, enabled);
            applyLiveState(activity);
            return true;
        }

        @Override public android.view.View details(AuroraControlHub.Feature feature, AuroraTokens.AuroraPalette p,
                Runnable rebuild) {
            LocketPatchFeature f = (LocketPatchFeature) feature.tag();
            return AuroraControlHub.onOffBlock(activity, p, AuroraI18n.resolveForAurora(activity,
                    LocketSettings.isVietnamese()), LocketSettings.isActive(f),
                    f.getWhenOnDescription(), f.getWhenOffDescription());
        }

        @Override public boolean matches(AuroraControlHub.Feature feature, String query) {
            return ((LocketPatchFeature) feature.tag()).matchesQuery(query);
        }

        @Override public boolean isPaused() {
            return LocketSettings.isMasterPaused();
        }

        @Override public void setPaused(boolean paused, Runnable rebuild) {
            LocketSettings.setMasterPaused(paused);
            applyLiveState(activity);
        }

        @Override public void setAllEnabled(boolean enabled) {
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                if (!LocketSettings.hasLiveControl(f)) continue;
                if (f == LocketPatchFeature.APP_LOCK || (enabled && (f == LocketPatchFeature.PRIVATE_UPLOAD || f == LocketPatchFeature.POCKET_SHUTTER || f == LocketPatchFeature.POCKET_TOUCH_LOCK))) continue;
                LocketSettings.setEnabled(f, enabled);
            }
            applyLiveState(activity);
        }

        @Override public List<AuroraControlHub.Studio> studios(AuroraTokens.AuroraPalette p,
                Runnable rebuild) {
            return buildStudioItems(activity, p, LocketSettings.isVietnamese(), rebuild);
        }

        @Override public Runnable inlineAction(AuroraControlHub.Feature feature, Runnable rebuild) {
            return resolveInlineAction(activity, (LocketPatchFeature) feature.tag(), rebuild);
        }

        @Override public void registerIntegrations() {
            registerAuroraIntegrations(activity, brand());
        }

        @Override public void onWindow(Dialog dialog) {
            LocketRuntime.applyWindowPreferences(activity, dialog.getWindow());
        }
    }

    private static void registerAuroraIntegrations(
            final Activity activity,
            final AuroraTokens.BrandSpec brand
    ) {
        AuroraSafeMode.registerAppHandler(brand.appName, (ctx, safe) -> {
            LocketSettings.setMasterPaused(safe);
            LocketHooks.refreshTorch();
        LocketRuntime.applyWindowPreferences(activity);
            LocketViewfinderOverlay.syncForActivity(activity);
        });

        AuroraProfileBackup.registerAppAdapter(brand.appName, new AuroraProfileBackup.AppProfileAdapter() {
            @Override
            public Map<String, Object> exportNonSensitivePrefs(Context ctx) {
                return Collections.singletonMap("locket_profile_json", LocketSettings.exportProfileJson());
            }

            @Override
            public int importNonSensitivePrefs(Context ctx, Map<String, Object> entries) {
                if (entries == null || entries.isEmpty()) return 0;
                Object raw = entries.get("locket_profile_json");
                if (raw == null) return 0;
                boolean ok = LocketSettings.importProfileJson(String.valueOf(raw));
                if (ok) {
                    LocketHooks.refreshTorch();
        LocketRuntime.applyWindowPreferences(activity);
                    LocketViewfinderOverlay.syncForActivity(activity);
                    return 1;
                }
                return 0;
            }
        });

        AuroraPresetProfiles.registerAppHandler(brand.appName, (ctx, presetId) -> {
            int changed = 0;
            if (AuroraPresetProfiles.PRESET_STEALTH.equals(presetId)) {
                changed += enableIfApplied(LocketPatchFeature.GHOST_MODE, true);
                changed += enableIfApplied(LocketPatchFeature.RECENTS_PUSH, true);
                changed += enableIfApplied(LocketPatchFeature.EXIF_SCRUBBER, true);
                changed += enableIfApplied(LocketPatchFeature.TELEMETRY_SHIELD, true);
            } else if (AuroraPresetProfiles.PRESET_OLED_SMOOTH.equals(presetId)) {
                changed += enableIfApplied(LocketPatchFeature.AMOLED_THEME, true);
                changed += enableIfApplied(LocketPatchFeature.REFRESH_AWAKE, true);
            } else if (AuroraPresetProfiles.PRESET_WORK_FOCUS.equals(presetId)) {
                changed += enableIfApplied(LocketPatchFeature.AD_SHIELD, true);
                changed += enableIfApplied(LocketPatchFeature.FRIEND_DND, true);
                changed += enableIfApplied(LocketPatchFeature.WIDGET_BATTERY, true);
            } else if (AuroraPresetProfiles.PRESET_BATTERY_SAVER.equals(presetId)) {
                changed += enableIfApplied(LocketPatchFeature.WIDGET_BATTERY, true);
                changed += enableIfApplied(LocketPatchFeature.AUTOPLAY_STORAGE, true);
                changed += enableIfApplied(LocketPatchFeature.REFRESH_AWAKE, false);
            }
            if (changed > 0) {
                LocketHooks.refreshTorch();
        LocketRuntime.applyWindowPreferences(activity);
                LocketViewfinderOverlay.syncForActivity(activity);
            }
            return changed;
        });

        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                brand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return "active=" + LocketSettings.activeCount()
                                + "/" + LocketSettings.liveControlCount()
                                + " paused=" + LocketSettings.isMasterPaused()
                                + " floatingPill=" + LocketSettings.isFloatingPillEnabled()
                                + " hookHits=" + AuroraHookHealth.totalHookHits();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return "";
                    }
                });
    }

    private static int enableIfApplied(LocketPatchFeature f, boolean state) {
        if (!LocketSettings.hasLiveControl(f)) return 0;
        if (LocketSettings.isEnabled(f) == state) return 0;
        LocketSettings.setEnabled(f, state);
        return 1;
    }

    private static List<AuroraControlHub.Studio> buildStudioItems(
            final Activity activity,
            final AuroraTokens.AuroraPalette p,
            final boolean vi,
            final Runnable rebuildAll
    ) {
        List<AuroraControlHub.Studio> list = new ArrayList<>();

        if (LocketStudioActivity.available()) {
            list.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.SLIDERS, p.accent,
                    vi ? "Phòng Ảnh Studio" : "Photo Studio",
                    vi ? "LUT, ghép ảnh & vẽ" : "LUT, collage & doodle",
                    () -> activity.startActivity(new Intent(activity, LocketStudioActivity.class))));
        }

        if (LocketSettings.isApplied(LocketPatchFeature.FLAG_LAB)) {
            list.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.BOLT, 0xFFEC4899,
                    AuroraI18n.localize("Live Flag Lab", "Cờ Giao Diện"),
                    vi ? "Tùy chỉnh cờ hiển thị" : "Display flags",
                    () -> LocketStudioSheets.showFlagLabDialog(activity, false, rebuildAll)));

            list.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.BOLT, 0xFFEC4899,
                    vi ? "Cờ Bổ Sung" : "Additional Flags",
                    vi ? "Cấu hình nâng cao" : "Extra RemoteConfig",
                    () -> LocketStudioSheets.showFlagLabDialog(activity, true, rebuildAll)));
        }

        if (LocketSettings.hasProTuning()) {
            list.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.SLIDERS, 0xFFF59E0B,
                    vi ? "Tinh chỉnh Pro" : "Pro Tuning Lab",
                    vi ? "JPEG, Hz, giờ yên lặng" : "JPEG, Hz, quiet hours",
                    () -> LocketStudioSheets.showProTuningDialog(activity, rebuildAll)));
        }

        boolean pillOn = LocketSettings.isFloatingPillEnabled();
        list.add(new AuroraControlHub.Studio(true, true, AuroraGraphics.Icon.SPARKLE, 0xFF0A84FF,
                vi ? (pillOn ? "Nút nổi X0R: BẬT" : "Nút nổi X0R: TẮT")
                        : (pillOn ? "Floating Pill: ON" : "Floating Pill: OFF"),
                vi ? "Truy cập nhanh Hub" : "Quick Hub pill",
                () -> {
                    LocketSettings.setFloatingPillEnabled(!LocketSettings.isFloatingPillEnabled());
                    LocketRuntime.syncFloatingPill(activity);
                    rebuildAll.run();
                }));

        if (LocketSettings.isActive(LocketPatchFeature.CLEAN_SAVE)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.RESET, 0xFF10B981,
                    vi ? "Lưu hàng loạt ZIP" : "Bulk ZIP Saver",
                    vi ? "Tải ảnh/video từ export" : "Export archive saver",
                    () -> activity.startActivity(new Intent(activity, LocketArchiveActivity.class))));
        }

        for (LocketPatchFeature f : new LocketPatchFeature[] {LocketPatchFeature.HISTORY_LIBRARY,
                LocketPatchFeature.WIDGET_FRIENDS, LocketPatchFeature.BATTERY_CAPTION}) {
            if (LocketSettings.isActive(f)) list.add(new AuroraControlHub.Studio(true, false,
                    AuroraGraphics.Icon.SLIDERS, p.accent, f.getTitle(), f.getDescription(),
                    resolveInlineAction(activity, f, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.TIME_OFFSET)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.SLIDERS, 0xFF38BDF8,
                    LocketPatchFeature.TIME_OFFSET.getTitle(), String.valueOf(LocketSettings.getTimeShiftMinutes()),
                    () -> LocketStudioSheets.editValue(activity, LocketPatchFeature.TIME_OFFSET.getTitle(),
                            String.valueOf(LocketSettings.getTimeShiftMinutes()), "-90", LocketSettings::setTimeShiftMinutes, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.WEATHER_LOCATION)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.SLIDERS, 0xFF38BDF8,
                    LocketPatchFeature.WEATHER_LOCATION.getTitle(), LocketSettings.getWeatherLocation(),
                    () -> LocketStudioSheets.editValue(activity, LocketPatchFeature.WEATHER_LOCATION.getTitle(),
                            LocketSettings.getWeatherLocation(), "21.0285,105.8542", LocketSettings::setWeatherLocation, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.GOLD_ACCENT)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.SLIDERS, 0xFF38BDF8,
                    LocketPatchFeature.GOLD_ACCENT.getTitle(), LocketSettings.getAccentColour(),
                    () -> LocketStudioSheets.editValue(activity, LocketPatchFeature.GOLD_ACCENT.getTitle(),
                            LocketSettings.getAccentColour(), "#38BDF8", LocketSettings::setAccentColour, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.STREAK_DISPLAY)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.SLIDERS, 0xFF38BDF8,
                    LocketPatchFeature.STREAK_DISPLAY.getTitle(), String.valueOf(LocketSettings.getStreakDisplay()),
                    () -> LocketStudioSheets.editValue(activity, LocketPatchFeature.STREAK_DISPLAY.getTitle(),
                            String.valueOf(LocketSettings.getStreakDisplay()), "0", LocketSettings::setStreakDisplay, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.QUICK_REACTIONS)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.CHAT, 0xFFF59E0B,
                    vi ? "Biểu cảm nhanh" : "Quick Reactions",
                    LocketSettings.getQuickReactions().replace(",", " "),
                    () -> LocketStudioSheets.editReactions(activity, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.CAPTION_PACKS)
                || LocketSettings.isActive(LocketPatchFeature.TIMESTAMPS_COPY)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.CHAT, 0xFF06B6D4,
                    vi ? "Kho chú thích & Giờ" : "Captions & Time",
                    vi ? "Sao chép mẫu nhanh" : "Quick templates",
                    () -> LocketStudioSheets.showCaptionPacksDialog(activity)));
        }

        if (LocketSettings.isAppliedId("lk_kx_friend_book")) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.GLOBE, 0xFFF59E0B,
                    vi ? "Biệt danh & avatar" : "Nicknames & avatars",
                    vi ? "Đặt tên riêng, xem ảnh gốc" : "Private names, original photos",
                    () -> LocketFriendBookDialog.show(activity)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.ZOOM_TAP_STOPS)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.SLIDERS, 0xFF38BDF8,
                    LocketPatchFeature.ZOOM_TAP_STOPS.getTitle(),
                    AuroraI18n.localize("Set the ratios used by the zoom button", "Đặt các mức cho nút thu phóng"),
                    () -> LocketStudioSheets.showZoomStops(activity, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.LAYERS, 0xFF38BDF8,
                    AuroraI18n.localize("Guide ratio", "Tỷ lệ khung"),
                    LocketViewfinderOverlay.currentGuide().label,
                    () -> chooseGuide(activity, rebuildAll)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.LAYERS, 0xFF34D399,
                    LocketPatchFeature.WIDGET_IMAGE_STYLE.getTitle(),
                    AuroraI18n.localize("Applies on the next widget update", "Có hiệu lực ở lần cập nhật tiện ích tiếp theo"),
                    () -> LocketStudioSheets.showWidgetImageStyle(activity, rebuildAll)));
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.LAYERS, 0xFF34D399,
                    AuroraI18n.localize("Widget photo frames", "Khung ảnh tiện ích"),
                    AuroraI18n.localize("Use a PNG with a transparent center", "Dùng PNG có vùng giữa trong suốt"),
                    () -> activity.startActivity(new Intent(activity, LocketStudioActivity.class)
                            .putExtra(LocketStudioActivity.WIDGET_FRAMES, true))));
        }

        if (LocketLauncherShortcut.available(activity)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.LAYERS, p.accent,
                    AuroraI18n.localize("Home screen shortcut icon", "Biểu tượng lối tắt màn hình chính"),
                    AuroraI18n.localize("Pin a separate shortcut", "Ghim một lối tắt riêng"),
                    () -> LocketLauncherShortcut.show(activity)));
        }

        if (LocketSettings.isActive(LocketPatchFeature.MONTHLY_ZIP)) {
            LocketPatchFeature archive = LocketPatchFeature.MONTHLY_ZIP;
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.RESET, p.accent,
                    archive.getTitle(), archive.getDescription(), () -> {
                        if (LocketSettings.isActive(archive)) activity.startActivity(
                                new Intent(activity, LocketMonthlyZipActivity.class));
                    }));
        }

        if (LocketSettings.isActive(LocketPatchFeature.CAPTION_PHRASES)) {
            LocketPatchFeature phrases = LocketPatchFeature.CAPTION_PHRASES;
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.CHAT, p.accent,
                    phrases.getTitle(), phrases.getDescription(),
                    () -> LocketCaptionPhrases.show(activity, null, null)));
        }

        if (LocketSettings.isApplied(LocketPatchFeature.APP_LOCK)) {
            boolean hasPin = LocketSettings.hasLockPin();
            list.add(new AuroraControlHub.Studio(true, true, AuroraGraphics.Icon.LOCK, 0xFF38BDF8,
                    vi ? "Khóa PIN Locket" : "Locket Lock PIN",
                    hasPin ? (vi ? "Đã đặt mã PIN" : "PIN configured") : (vi ? "Chưa đặt mã PIN" : "No PIN set"),
                    () -> LocketAppLock.promptSetPin(activity, rebuildAll)));
        }

        if (LocketSettings.isApplied(LocketPatchFeature.AUTOPLAY_STORAGE)) {
            list.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.RESET, 0xFF10B981,
                    vi ? "Dọn Cache Ngay" : "Clean Cache Now",
                    vi ? "Tệp giải nén tạm quá 24 giờ" : "Archive temp files older than 24 h",
                    () -> cleanCache(activity)));
        }

        return list;
    }

    private static void cleanCache(final Activity activity) {
        android.content.Context app = activity.getApplicationContext();
        CACHE_CLEANUP.execute(() -> {
            long bytes = LocketRuntime.cleanCacheNow(app);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                String message = bytes < 0
                        ? AuroraI18n.localize("Cleanup incomplete", "Dọn tệp chưa hoàn tất")
                        : android.text.format.Formatter.formatFileSize(activity, bytes)
                                + AuroraI18n.localize(" cleared", " đã dọn");
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
            });
        });
    }

    private static void chooseGuide(final Activity activity, final Runnable rebuildAll) {
        LocketViewfinderOverlay.Guide[] guides = LocketViewfinderOverlay.Guide.values();
        String[] labels = new String[guides.length];
        for (int i = 0; i < guides.length; ++i) labels[i] = guides[i].label;
        new AlertDialog.Builder(activity)
                .setTitle(AuroraI18n.localize("Guide ratio", "Tỷ lệ khung"))
                .setSingleChoiceItems(labels, LocketViewfinderOverlay.currentGuide().ordinal(), (chooser, which) -> {
                    if (LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)) {
                        LocketViewfinderOverlay.chooseGuide(guides[which]);
                        LocketViewfinderOverlay.syncForActivity(activity);
                        rebuildAll.run();
                    }
                    chooser.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    private static Runnable resolveInlineAction(
            final Activity activity,
            final LocketPatchFeature f,
            final Runnable rebuildAll
    ) {
        switch (f) {
            case HQ_MEDIA:
            case WIDGET_BATTERY:
            case CUSTOM_FONT:
            case REFRESH_AWAKE:
            case FRIEND_DND:
                return () -> LocketStudioSheets.showProTuningDialog(activity, rebuildAll);
            case QUICK_REACTIONS:
                return () -> LocketStudioSheets.editReactions(activity, rebuildAll);
            case APP_LOCK:
                return () -> LocketAppLock.promptSetPin(activity, rebuildAll);
            case FLAG_LAB:
                return () -> LocketStudioSheets.showFlagLabDialog(activity, false, rebuildAll);
            case HISTORY_LIBRARY:
                return () -> LocketMoments.show(activity);
            case WIDGET_FRIENDS:
                return () -> LocketMoments.chooseFriends(activity);
            case BATTERY_CAPTION:
            case CAPTION_PACKS:
            case TIMESTAMPS_COPY:
                return () -> LocketStudioSheets.showCaptionPacksDialog(activity);
            case CLEAN_SAVE:
                return () -> activity.startActivity(new Intent(activity, LocketArchiveActivity.class));
            default:
                return null;
        }
    }
}

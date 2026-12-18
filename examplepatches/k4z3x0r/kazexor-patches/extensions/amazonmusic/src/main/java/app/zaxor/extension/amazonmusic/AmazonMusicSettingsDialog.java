/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/main/java/app/zaxor/extension/amazonmusic/AmazonMusicSettingsDialog.java

package app.zaxor.extension.amazonmusic;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class AmazonMusicSettingsDialog {

    private AmazonMusicSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = AmazonMusicSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Phòng thu EQ 5 dải, Tăng âm trầm (BassBoost), Giới hạn âm lượng & Hẹn giờ tắt nhạc mượt",
                        "Lá chắn Quảng cáo SDK / Telemetry, làm sạch liên kết Amazon & màn hình đen OLED 120Hz",
                        "Hỗ trợ cài song song Amazon Music X0R (com.amazon.mp3.x0r) & lối tắt Android 16 an toàn"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "Non-root 5-Band EQ, BassBoost, LoudnessEnhancer, Volume Ceiling & Logarithmic Sleep Fade",
                        "Ad SDK & Telemetry Shield, Clean Amazon Share URL Sanitizer, True Black OLED & 120Hz Lock",
                        "Side-by-Side Clone Package (com.amazon.mp3.x0r) & Android 16 Safer Intents launcher shortcut"
                };
        return new AuroraTokens.BrandSpec(
                "Amazon Music X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF00A8E1,
                0xFF25D1DA,
                0xFF6366F1,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        AmazonMusicSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = AmazonMusicSettings.isVietnamese();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, AuroraI18n.getActiveLanguageMode());
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int appliedCount = AmazonMusicSettings.getAppliedCount();
        int activeCount = 0;
        for (AmazonMusicPatchFeature f : AmazonMusicPatchFeature.values()) {
            if (AmazonMusicSettings.isActive(f)) activeCount++;
        }

        View hero = AuroraHubChrome.buildHeroDashboard(
                activity, brand, cfg, p,
                activeCount, appliedCount, vi,
                () -> {
                    dialog.dismiss();
                    show(activity, onDismiss);
                },
                dialog::dismiss
        );
        content.addView(hero);

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Chế độ An toàn (Tạm dừng mọi bản vá)" : "Safe Mode (Pause all tweaks)",
                vi ? "Tạm tắt nhanh mọi bản vá khi cần kiểm tra lỗi." : "Temporarily pauses all tweaks for quick diagnostics.",
                AmazonMusicSettings.isSafeMode(),
                (sw, checked) -> {
                    AmazonMusicSettings.setSafeMode(checked);
                    AmazonMusicAudioStudio.applyDsp(0);
                }
        ));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi X0R truy cập nhanh" : "Floating X0R quick-access pill",
                vi ? "Mặc định TẮT. Hiện nút kéo thả X0R để mở nhanh Hub." : "Default OFF. Shows a draggable X0R pill to open the Hub.",
                AmazonMusicSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    AmazonMusicSettings.setFloatingPillEnabled(checked);
                    AmazonMusicRuntime.syncFloatingPill(activity);
                }
        ));

        // Audio Studio quick DSP presets
        if (AmazonMusicSettings.isApplied(AmazonMusicPatchFeature.AUDIO_DSP_STUDIO)) {
            final String[] eqNames = vi
                    ? new String[]{"Mặc định (Flat)", "Bass Punch", "Vocal Studio", "Acoustic", "Đêm khuya", "Electronic"}
                    : new String[]{"Flat (Off)", "Bass Punch", "Vocal Studio", "Acoustic", "Late Night", "Electronic"};
            int curEq = AmazonMusicSettings.getEqPreset();
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🎛️ Cấu hình EQ 5 dải: " + eqNames[Math.min(curEq, eqNames.length - 1)]
                            : "🎛️ 5-Band EQ Preset: " + eqNames[Math.min(curEq, eqNames.length - 1)],
                    0,
                    v -> {
                        int next = (AmazonMusicSettings.getEqPreset() + 1) % eqNames.length;
                        AmazonMusicSettings.setEqPreset(next);
                        AmazonMusicAudioStudio.applyDsp(0);
                        Toast.makeText(activity, "EQ: " + eqNames[next], Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        show(activity, onDismiss);
                    }
            ));
        }

        if (AmazonMusicSettings.isApplied(AmazonMusicPatchFeature.SLEEP_FADEOUT_TIMER)) {
            int rem = AmazonMusicAudioStudio.getRemainingSleepMinutes();
            content.addView(AuroraComponents.makeButton(activity, p,
                    rem > 0
                            ? (vi ? "⏱️ Hẹn giờ tắt nhạc: còn " + rem + " phút (nhấn để hủy)" : "⏱️ Sleep Fade Timer: " + rem + "m left (tap to cancel)")
                            : (vi ? "⏱️ Bật hẹn giờ tắt nhạc 30 phút" : "⏱️ Start 30-Min Sleep Fade-Out Timer"),
                    1,
                    v -> {
                        if (AmazonMusicAudioStudio.getRemainingSleepMinutes() > 0) {
                            AmazonMusicAudioStudio.cancelSleepTimer();
                            Toast.makeText(activity, vi ? "Đã hủy hẹn giờ ngủ" : "Sleep timer canceled", Toast.LENGTH_SHORT).show();
                        } else {
                            AmazonMusicAudioStudio.startSleepTimer(activity, 30);
                            Toast.makeText(activity, vi ? "Đã đặt hẹn giờ ngủ 30 phút" : "30-min sleep timer started", Toast.LENGTH_SHORT).show();
                        }
                        dialog.dismiss();
                        show(activity, onDismiss);
                    }
            ));
        }

        // Strictly isApplied-gated feature sections
        for (AmazonMusicPatchFeature.Section section : AmazonMusicPatchFeature.Section.values()) {
            boolean hasAny = false;
            for (AmazonMusicPatchFeature f : AmazonMusicPatchFeature.values()) {
                if (f.section == section && f != AmazonMusicPatchFeature.SETTINGS_HUB && AmazonMusicSettings.isApplied(f)) {
                    hasAny = true;
                    break;
                }
            }
            if (!hasAny) continue;
            content.addView(AuroraComponents.makeSectionHeading(activity, p, vi ? section.titleVi : section.titleEn));
            for (final AmazonMusicPatchFeature f : AmazonMusicPatchFeature.values()) {
                if (f.section != section || f == AmazonMusicPatchFeature.SETTINGS_HUB || !AmazonMusicSettings.isApplied(f)) continue;
                content.addView(AuroraComponents.makeSwitchRow(
                        activity,
                        p,
                        f.title(vi),
                        f.description(vi),
                        AmazonMusicSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            AmazonMusicSettings.setFeatureEnabled(f, checked);
                            if (f == AmazonMusicPatchFeature.AUDIO_DSP_STUDIO) {
                                AmazonMusicAudioStudio.applyDsp(0);
                            }
                        }
                ));
            }
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🔄 Khởi động lại Amazon Music" : "🔄 Restart Amazon Music",
                1,
                v -> {
                    dialog.dismiss();
                    AmazonMusicRuntime.restartApp(activity);
                }
        ));

        dialog.setOnDismissListener(d -> {
            if (onDismiss != null) onDismiss.run();
        });
        dialog.show();
    }
}

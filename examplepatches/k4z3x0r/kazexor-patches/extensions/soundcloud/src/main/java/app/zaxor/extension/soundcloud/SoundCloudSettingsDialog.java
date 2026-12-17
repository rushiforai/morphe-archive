/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudSettingsDialog.java

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class SoundCloudSettingsDialog {

    private SoundCloudSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = SoundCloudSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Chặn quảng cáo âm thanh PlayAdFeatures/QueueStartAd, ẩn bình luận sóng nhạc & lọc Repost",
                        "Phòng thu Tốc độ 0.5x–2.5x + Cao độ Vinyl/Nightcore, EQ 5 dải, Hẹn giờ giảm âm Logarit",
                        "Đổi biểu tượng Sunset/Lavender gốc, gỡ mã ?si= & cài song song SoundCloud X0R 100% không Root"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "PlayAdFeatures / QueueStartAd Audio Ad Shield, Clean Waveform & Stream Repost Filter",
                        "0.5x–2.5x Speed & Vinyl Pitch Studio, 5-Band EQ / Sub-Bass / Loudness DSP & Log Sleep Fade",
                        "Sunset & Lavender Launcher Icon Switcher, ?si= Share Sanitizer & Side-by-Side Clone (non-root)"
                };
        int accent = SoundCloudVisualStudio.resolveAccentColor(context);
        return new AuroraTokens.BrandSpec(
                "SoundCloud X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                accent,
                0xFFFF8800,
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
        SoundCloudSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = SoundCloudSettings.isVietnamese();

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

        int appliedCount = SoundCloudSettings.getAppliedCount();
        int activeCount = 0;
        for (SoundCloudPatchFeature f : SoundCloudPatchFeature.values()) {
            if (SoundCloudSettings.isActive(f)) activeCount++;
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
                vi ? "Tạm tắt nhanh mọi bản vá trừ Khóa ứng dụng sinh trắc học." : "Temporarily pauses all tweaks except Biometric App Lock.",
                SoundCloudSettings.isSafeMode(),
                (sw, checked) -> {
                    SoundCloudSettings.setSafeMode(checked);
                    SoundCloudRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                SoundCloudSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    SoundCloudSettings.setFloatingPillEnabled(checked);
                    SoundCloudRuntime.syncFloatingPill(activity);
                }));

        if (SoundCloudSettings.isApplied(SoundCloudPatchFeature.PLAYBACK_SPEED_DSP_STUDIO)
                || SoundCloudSettings.isApplied(SoundCloudPatchFeature.SLEEP_FADEOUT_TIMER)
                || SoundCloudSettings.isApplied(SoundCloudPatchFeature.LAUNCHER_ICON_APPFEATURES_LAB)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🎛️ Mở Phòng Thu Tốc Độ 0.5x–2.5x, EQ 5 Dải & Đổi Icon Sunset/Lavender"
                            : "🎛️ Open 0.5x–2.5x Speed, 5-Band EQ DSP & Sunset/Lavender Icon Studio",
                    0, v -> SoundCloudAudioStudio.showStudioDialog(activity)));
        }

        if (SoundCloudSettings.isApplied(SoundCloudPatchFeature.CUSTOM_ACCENT_COLOR)
                || SoundCloudSettings.isApplied(SoundCloudPatchFeature.MATERIAL_YOU_THEME)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🎨 Chọn Màu Nhấn Studio (Accent) & Material You"
                            : "🎨 Choose Studio Accent Color & Material You",
                    1, v -> SoundCloudVisualStudio.showAccentPickerDialog(activity, () -> {
                        dialog.dismiss();
                        show(activity, onDismiss);
                    })));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🧪 Mở Phòng Chẩn Đoán Playback & AppFeatures Nội Bộ"
                        : "🧪 Open Native Playback & AppFeatures Diagnostics",
                1, v -> {
                    String[] candidates = new String[]{
                            "com.soundcloud.android.listeners.dev.playback.PlaybackDevActivity",
                            "com.soundcloud.android.properties.settings.AppFeaturesPreferencesActivity",
                            "com.moengage.sdk.debugger.MoEDebuggerActivity"
                    };
                    for (String cls : candidates) {
                        try {
                            Intent i = new Intent();
                            i.setClassName(activity.getPackageName(), cls);
                            activity.startActivity(i);
                            return;
                        } catch (Throwable ignored) {}
                    }
                    Toast.makeText(activity, vi ? "Menu ẩn bị hạn chế trên bản build này" : "Hidden debugger restricted on this build", Toast.LENGTH_SHORT).show();
                }));

        for (SoundCloudPatchFeature.Section sec : SoundCloudPatchFeature.Section.values()) {
            List<SoundCloudPatchFeature> secFeatures = new ArrayList<>();
            for (SoundCloudPatchFeature f : SoundCloudPatchFeature.values()) {
                if (f.section == sec && f != SoundCloudPatchFeature.SETTINGS_HUB && SoundCloudSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final SoundCloudPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        SoundCloudSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == SoundCloudPatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
                            SoundCloudSettings.setFeatureEnabled(f, checked);
                            SoundCloudRuntime.applyPolicies(activity);
                            Toast.makeText(activity,
                                    f.title(vi) + (checked ? (vi ? ": BẬT" : ": ON") : (vi ? ": TẮT" : ": OFF")),
                                    Toast.LENGTH_SHORT).show();
                        }));
            }
        }

        if (onDismiss != null) {
            dialog.setOnDismissListener(d -> onDismiss.run());
        }
        dialog.show();
    }
}

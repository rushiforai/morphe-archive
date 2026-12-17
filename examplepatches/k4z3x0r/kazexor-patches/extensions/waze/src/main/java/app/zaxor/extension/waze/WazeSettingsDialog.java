/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeSettingsDialog.java

package app.zaxor.extension.waze;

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

public final class WazeSettingsDialog {

    private WazeSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = WazeSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Bộ 16 bản vá Clean-Room cho Waze 5.30.0.0",
                        "Nền đen thuần OLED, 120Hz, Khóa sinh trắc học & Úp máy che màn hình",
                        "100% không cần Root, hỗ trợ cài song song Waze X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "16 Clean-Room modular patches for Waze 5.30.0.0",
                        "OLED Pure Black, Bedtime Dimmer, 120Hz, Biometric App Lock & Flip-to-Hide Panic Shield",
                        "100% non-root architecture with Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Waze X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF33CCFF,
                0xFF0099FF,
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
        WazeSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = WazeSettings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();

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

        int appliedCount = WazeSettings.getAppliedCount();
        int activeCount = 0;
        for (WazePatchFeature f : WazePatchFeature.values()) {
            if (WazeSettings.isActive(f)) activeCount++;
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
                WazeSettings.isSafeMode(),
                (sw, checked) -> {
                    WazeSettings.setSafeMode(checked);
                    WazeRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                WazeSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    WazeSettings.setFloatingPillEnabled(checked);
                    WazeRuntime.syncFloatingPill(activity);
                }));

        if (WazeSettings.isApplied(WazePatchFeature.MIRRORED_WINDSHIELD_HUD)
                || WazeSettings.isApplied(WazePatchFeature.HUD_COCKPIT_SPEEDOMETER)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🚘 Launch Mirrored OLED Night Windshield HUD (scaleX = -1f)",
                            "🚘 Mở Máy Chiếu Gương HUD Kính Lái OLED Ban Đêm"),
                    1, v -> {
                        dialog.dismiss();
                        WazeWindshieldHudOverlay.showHudProjector(activity);
                    }));
        }

        if (WazeSettings.isApplied(WazePatchFeature.UNIVERSAL_AUDIO_PARTNER)) {
            final String[] partners = new String[]{
                    "com.google.android.apps.youtube.music",
                    "app.morphe.android.apps.youtube.music",
                    "com.soundcloud.android",
                    "com.spotify.music",
                    "com.apple.android.music"
            };
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🎵 Audio Partner: " + WazeSettings.getCustomAudioPartnerPackage(),
                            "🎵 App Nhạc Đối Tác: " + WazeSettings.getCustomAudioPartnerPackage()),
                    1, v -> {
                        String cur = WazeSettings.getCustomAudioPartnerPackage();
                        int idx = 0;
                        for (int i = 0; i < partners.length; i++) {
                            if (partners[i].equals(cur)) {
                                idx = (i + 1) % partners.length;
                                break;
                            }
                        }
                        String next = partners[idx];
                        WazeSettings.setCustomAudioPartnerPackage(next);
                        Toast.makeText(activity, next, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        show(activity, onDismiss);
                    }));
        }

        if (WazeSettings.isApplied(WazePatchFeature.MAP_SKIN_THEME_OVERRIDE)) {
            final String[] skins = new String[]{"night", "amoled", "high_contrast", "default"};
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🎨 Map Skin Override: " + WazeSettings.getMapSkinOverride(),
                            "🎨 Giao diện Bản đồ: " + WazeSettings.getMapSkinOverride()),
                    1, v -> {
                        String cur = WazeSettings.getMapSkinOverride();
                        int idx = 0;
                        for (int i = 0; i < skins.length; i++) {
                            if (skins[i].equals(cur)) {
                                idx = (i + 1) % skins.length;
                                break;
                            }
                        }
                        String next = skins[idx];
                        WazeSettings.setMapSkinOverride(next);
                        Toast.makeText(activity, next, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        show(activity, onDismiss);
                    }));
        }

        if (WazeSettings.isApplied(WazePatchFeature.SYSTEM_TTS_NAVIGATION)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🗣️ Test Android System TTS Voice",
                            "🗣️ Thử Giọng Đọc Hệ Thống Android TTS"),
                    1, v -> WazeSystemTtsBridge.speak(
                            activity,
                            vi ? "Waze X0R đã sẵn sàng dẫn đường bằng giọng đọc hệ thống."
                                    : "Waze X0R system navigation voice is ready.",
                            "wz_test_tts")));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "🧪 Open Hidden Waze Debug Config List", "🧪 Mở Menu Ẩn Waze Config & Feature Flags"),
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.waze.config.DebugConfigListActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity,
                                AuroraI18n.localize(langMode, "Hidden config menu restricted on this build", "Menu ẩn bị hạn chế trên bản build này"),
                                Toast.LENGTH_SHORT).show();
                    }
                }));

        for (WazePatchFeature.Section sec : WazePatchFeature.Section.values()) {
            List<WazePatchFeature> secFeatures = new ArrayList<>();
            for (WazePatchFeature f : WazePatchFeature.values()) {
                if (f.section == sec && f != WazePatchFeature.SETTINGS_HUB && WazeSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, sec.title(vi));
            content.addView(header);
            for (final WazePatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        WazeSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == WazePatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
                            WazeSettings.setFeatureEnabled(f, checked);
                            WazeRuntime.applyPolicies(activity);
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

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSettingsDialog.java
// Java / Android API 26+ / Aurora v6.0 Control Hub for CapCut X0R (strict isApplied gating)

package app.zaxor.extension.capcut;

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

public final class CapCutSettingsDialog {

    private static final int CC_CYAN = 0xFF00C2FF;
    private static final int CC_VIOLET = 0xFF7C3AED;
    private static final int CC_PINK = 0xFFEC4899;

    private CapCutSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = CapCutSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism cho CapCut 20.5.0 với kiểm soát isApplied nghiêm ngặt",
                        "22 bản vá Clean-Room: Bỏ qua Splash Ad khởi động nóng, Gỡ kiểm tra Watermark, Lưới căn khung 9:16",
                        "Timeline 120Hz, Giữ sáng màn hình khi xuất 4K, Nền đen OLED, Màng lọc đêm & Dọn cache an toàn",
                        "Khóa sinh trắc học bảo vệ dự án kín & Cài song song CapCut X0R không cần Root"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Hub for CapCut 20.5.0 with strict isApplied gating",
                        "22 Clean-Room patches: Hot-Start Splash Ad Skipper, Clean Watermark Guard, 9:16 Safe-Zone Grid",
                        "120Hz Timeline, Keep Screen Awake During Export, OLED Studio, Night Dimmer & Safe Cache Cleaner",
                        "Biometric Project Vault Lock & Side-by-Side Clone coexistence (100% non-root)"
                };
        return new AuroraTokens.BrandSpec(
                "CapCut X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                CC_CYAN,
                CC_VIOLET,
                CC_PINK,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        CapCutSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = CapCutSettings.isVietnamese();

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

        int appliedCount = CapCutSettings.getAppliedCount();
        int activeCount = 0;
        for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
            if (CapCutSettings.isActive(f)) activeCount++;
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
                vi ? "Tạm tắt nhanh mọi bản vá trừ Khóa dự án sinh trắc học." : "Temporarily pauses all tweaks except Biometric Project Vault Lock.",
                CapCutSettings.isSafeMode(),
                (sw, checked) -> {
                    CapCutSettings.setSafeMode(checked);
                    CapCutRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub trong phòng dựng." : "Shows a compact corner X0R pill for one-tap Hub access inside the editor.",
                CapCutSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    CapCutSettings.setFloatingPillEnabled(checked);
                    CapCutRuntime.syncFloatingPill(activity);
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🧪 Mở Menu Ẩn CapCut Mediation Debugger" : "🧪 Open Hidden CapCut Mediation Debugger",
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.applovin.mediation.MaxDebuggerActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, vi ? "Menu ẩn bị hạn chế trên bản build này" : "Hidden debugger restricted on this build", Toast.LENGTH_SHORT).show();
                    }
                }));

        for (CapCutPatchFeature.Section sec : CapCutPatchFeature.Section.values()) {
            List<CapCutPatchFeature> secFeatures = new ArrayList<>();
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (f.section == sec && f != CapCutPatchFeature.SETTINGS_HUB && CapCutSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final CapCutPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        CapCutSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            CapCutSettings.setFeatureEnabled(f, checked);
                            CapCutRuntime.applyPolicies(activity);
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

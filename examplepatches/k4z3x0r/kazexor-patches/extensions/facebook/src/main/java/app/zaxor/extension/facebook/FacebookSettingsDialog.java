/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSettingsDialog.java
// Java / Android API 26+ / Aurora v6.0 Control Hub for Facebook X0R (strict isApplied gating)

package app.zaxor.extension.facebook;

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

public final class FacebookSettingsDialog {

    private static final int FB_BLUE = 0xFF1877F2;
    private static final int FB_CYAN = 0xFF06B6D4;
    private static final int FB_INDIGO = 0xFF6366F1;

    private FacebookSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = FacebookSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc vật lý & lọc tính năng tức thì",
                        "24 bản vá Clean-Room cho Facebook 589: Mở trình duyệt ngoài, Gỡ fbclid/utm, Chặn Sponsored & Meta AI",
                        "Nền đen thuần OLED, Màng lọc đêm, 120Hz, Khóa sinh trắc học & Úp máy che màn hình",
                        "100% không cần Root, giữ nguyên quyền riêng tư & cài song song Facebook X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "24 Clean-Room Facebook 589 patches: External Browser, Tracking Stripper, Sponsored & Meta AI Hider",
                        "OLED Pure Black, Bedtime Dimmer, 120Hz, Biometric App Lock & Flip-to-Hide Panic Shield",
                        "100% non-root architecture with Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Facebook X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                FB_BLUE,
                FB_CYAN,
                FB_INDIGO,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        FacebookSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = FacebookSettings.isVietnamese();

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

        int appliedCount = FacebookSettings.getAppliedCount();
        int activeCount = 0;
        for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
            if (FacebookSettings.isActive(f)) activeCount++;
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
                FacebookSettings.isSafeMode(),
                (sw, checked) -> {
                    FacebookSettings.setSafeMode(checked);
                    FacebookRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                FacebookSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    FacebookSettings.setFloatingPillEnabled(checked);
                    FacebookRuntime.syncFloatingPill(activity);
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🧪 Mở Menu Ẩn Gatekeeper & Quick Experiments" : "🧪 Open Hidden Gatekeeper & Quick Experiments",
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.facebook.abtest.gkprefs.GkSettingsListActivity");
                        activity.startActivity(i);
                    } catch (Throwable t) {
                        try {
                            Intent i2 = new Intent();
                            i2.setClassName(activity.getPackageName(), "com.facebook.abtest.qe.settings.QuickExperimentListActivity");
                            activity.startActivity(i2);
                        } catch (Throwable ignored) {
                            Toast.makeText(activity, vi ? "Menu ẩn bị hạn chế trên bản build này" : "Hidden lab menu restricted on this build", Toast.LENGTH_SHORT).show();
                        }
                    }
                }));

        for (FacebookPatchFeature.Section sec : FacebookPatchFeature.Section.values()) {
            List<FacebookPatchFeature> secFeatures = new ArrayList<>();
            for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
                if (f.section == sec && f != FacebookPatchFeature.SETTINGS_HUB && FacebookSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final FacebookPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        FacebookSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            FacebookSettings.setFeatureEnabled(f, checked);
                            FacebookRuntime.applyPolicies(activity);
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

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/main/java/app/zaxor/extension/warp1111/Warp1111SettingsDialog.java

package app.zaxor.extension.warp1111;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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

public final class Warp1111SettingsDialog {

    private Warp1111SettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = Warp1111Settings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Bộ 16 bản vá Clean-Room cho 1.1.1.1 WARP 6.38.12",
                        "Nền đen thuần OLED, 120Hz, Khóa sinh trắc học & Úp máy che màn hình",
                        "100% không cần Root, hỗ trợ cài song song 1.1.1.1 X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "16 Clean-Room modular patches for 1.1.1.1 WARP 6.38.12",
                        "OLED Pure Black, Bedtime Dimmer, 120Hz, Biometric App Lock & Flip-to-Hide Panic Shield",
                        "100% non-root architecture with Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "1.1.1.1 X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFF38020,
                0xFFFAAD3F,
                0xFF06B6D4,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Warp1111Settings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = Warp1111Settings.isVietnamese();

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

        int appliedCount = Warp1111Settings.getAppliedCount();
        int activeCount = 0;
        for (Warp1111PatchFeature f : Warp1111PatchFeature.values()) {
            if (Warp1111Settings.isActive(f)) activeCount++;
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
                Warp1111Settings.isSafeMode(),
                (sw, checked) -> {
                    Warp1111Settings.setSafeMode(checked);
                    Warp1111Runtime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                Warp1111Settings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    Warp1111Settings.setFloatingPillEnabled(checked);
                    Warp1111Runtime.syncFloatingPill(activity);
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🌐 Kiểm tra nhanh IP / WARP / DNS Leak" : "🌐 Quick IP / WARP / DNS Trace Check",
                1, v -> {
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://1.1.1.1/cdn-cgi/trace"));
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, vi ? "Không mở được trình duyệt kiểm tra" : "Unable to open trace URL", Toast.LENGTH_SHORT).show();
                    }
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "⚡ Chọn Giao Thức WireGuard / MASQUE" : "⚡ Switch WireGuard / MASQUE Protocol",
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.cloudflare.app.presentation.settings.TunnelProtocolActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, vi ? "Không mở được trang cấu hình giao thức" : "Protocol settings screen unavailable", Toast.LENGTH_SHORT).show();
                    }
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🔧 Mở Cấu Hình WARP Nâng Cao" : "🔧 Open Advanced WARP Settings",
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.cloudflare.app.presentation.settings.WarpSettingsActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, vi ? "Không mở được trang cấu hình WARP" : "WARP settings screen unavailable", Toast.LENGTH_SHORT).show();
                    }
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🏠 Ngoại Lệ Tên Miền Nội Bộ (Local Domain)" : "🏠 Local Domain Fallback Settings",
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.cloudflare.app.presentation.localdomainfallback.LocalDomainFallbackActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, vi ? "Không mở được trang ngoại lệ tên miền" : "Local domain fallback unavailable", Toast.LENGTH_SHORT).show();
                    }
                }));

        for (Warp1111PatchFeature.Section sec : Warp1111PatchFeature.Section.values()) {
            List<Warp1111PatchFeature> secFeatures = new ArrayList<>();
            for (Warp1111PatchFeature f : Warp1111PatchFeature.values()) {
                if (f.section == sec && f != Warp1111PatchFeature.SETTINGS_HUB && Warp1111Settings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final Warp1111PatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        Warp1111Settings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            Warp1111Settings.setFeatureEnabled(f, checked);
                            Warp1111Runtime.applyPolicies(activity);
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

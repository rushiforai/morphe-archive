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
                        "Trạm Chẩn Đoán Cloudflare Edge Trace (RTT ms, POP colo, WARP/TLS/HTTP) qua HTTPS chuẩn",
                        "Bảng điều khiển 1 chạm: Split-Tunnel, Nhật ký DNS, Wi-Fi tin cậy, Families & Private DNS",
                        "Chống chạm nhầm ngắt VPN, Nhấn Back 2 lần thoát, Nền đen OLED & 120Hz",
                        "100% không cần Root, bảo toàn TLS Pinning gốc, hỗ trợ cài song song 1.1.1.1 X0R"
                }
                : new String[]{
                        "Live Cloudflare Edge Trace Studio (RTT ms, POP colo city, WARP/TLS/HTTP) with intact TLS trust",
                        "1-Tap Command Deck: Split-Tunnel, Excluded Apps, DNS Logs, Trusted Wi-Fi, Families & Private DNS",
                        "Accidental VPN Disconnect Guard, Double-Back Exit, Pure Black OLED & 120Hz",
                        "100% non-root clean-room architecture with Side-by-Side Clone coexistence"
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
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, langMode);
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
                AuroraI18n.localize(langMode, "Safe Mode (Pause all tweaks)", "Chế độ An toàn (Tạm dừng mọi bản vá)"),
                AuroraI18n.localize(langMode, "Temporarily pauses all tweaks except Biometric App Lock.", "Tạm tắt nhanh mọi bản vá trừ Khóa ứng dụng sinh trắc học."),
                Warp1111Settings.isSafeMode(),
                (sw, checked) -> {
                    Warp1111Settings.setSafeMode(checked);
                    Warp1111Runtime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                AuroraI18n.localize(langMode, "Floating X0R quick-access pill (Default OFF)", "Nút nổi nhanh X0R (Mặc định TẮT)"),
                AuroraI18n.localize(langMode, "Shows a compact corner X0R pill for one-tap Hub access (long-press opens Edge Trace Studio).", "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub (nhấn giữ mở Trạm Chẩn Đoán Edge)."),
                Warp1111Settings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    Warp1111Settings.setFloatingPillEnabled(checked);
                    Warp1111Runtime.syncFloatingPill(activity);
                }));

        if (Warp1111Settings.isApplied(Warp1111PatchFeature.EDGE_TRACE_DIAGNOSTICS)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Edge Trace & Tunnel Command Deck", "Chẩn Đoán Edge & Bảng Điều Khiển Đường Hầm")));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🌐 Launch Live Edge Trace & Colo RTT Studio", "🌐 Mở Trạm Đo Edge Trace (Colo POP & Độ Trễ RTT)"),
                    1, v -> Warp1111TraceStudio.show(activity)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🩺 Native Diagnostics & Traceroute", "🩺 Chẩn Đoán Kết Nối & Traceroute Gốc"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_DIAGNOSTICS)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "📡 Connection Info & Options", "📡 Thông Tin & Tùy Chọn Kết Nối"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi,
                            Warp1111TraceStudio.ACT_CONNECTION_INFO, Warp1111TraceStudio.ACT_CONNECTION_OPTIONS)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "📜 Live DNS Query Log", "📜 Nhật Ký Truy Vấn DNS Trực Tiếp"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_DNS_LOGS)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🧩 Excluded Apps (Split-Tunnel)", "🧩 Loại Trừ Ứng Dụng (Split-Tunnel)"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_EXCLUDED_APPS)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🛣️ Split-Tunnel CIDR Routes", "🛣️ Tuyến Đường IP / CIDR Split-Tunnel"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_SPLIT_TUNNEL_ROUTES)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "📶 Trusted Wi-Fi Networks", "📶 Mạng Wi-Fi Tin Cậy"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_TRUSTED_NETWORKS)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🛡️ 1.1.1.1 for Families DNS Filter", "🛡️ Bộ Lọc DNS Gia Đình 1.1.1.1"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_FAMILIES_DNS)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "⚡ Switch WireGuard / MASQUE Protocol", "⚡ Chọn Giao Thức WireGuard / MASQUE"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_TUNNEL_PROTOCOL)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🏠 Local Domain Fallback Rules", "🏠 Ngoại Lệ Tên Miền Nội Bộ (Local Domain)"),
                    1, v -> Warp1111TraceStudio.launchInternalActivity(activity, vi, Warp1111TraceStudio.ACT_LOCAL_DOMAIN)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🔐 Android System Private DNS", "🔐 Cài Đặt Private DNS Hệ Thống Android"),
                    1, v -> Warp1111TraceStudio.launchSystemPrivateDns(activity, vi)));
        }

        for (Warp1111PatchFeature.Section sec : Warp1111PatchFeature.Section.values()) {
            List<Warp1111PatchFeature> secFeatures = new ArrayList<>();
            for (Warp1111PatchFeature f : Warp1111PatchFeature.values()) {
                if (f.section == sec && f != Warp1111PatchFeature.SETTINGS_HUB && Warp1111Settings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, sec.title(vi));
            content.addView(header);
            for (final Warp1111PatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        Warp1111Settings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == Warp1111PatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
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

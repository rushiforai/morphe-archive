/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettingsDialog.java

package app.zaxor.extension.reddit;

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

public final class RedditSettingsDialog {

    private RedditSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = RedditSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Bộ 18 bản vá Clean-Room cho Reddit 2026.50.0",
                        "Cây bình luận cầu vồng, Tự cuộn rảnh tay, Phím âm lượng, Dịch & Vault bình luận đã xóa",
                        "100% không cần Root, hỗ trợ cài song song Reddit X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "18 Clean-Room modular patches for Reddit 2026.50.0",
                        "Rainbow Comment Threads, Auto-Scroll, Volume Stepper, Inline Translator & Deleted Vault",
                        "100% non-root architecture with Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Reddit X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFFF4500,
                0xFFFF8717,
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
        RedditSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = RedditSettings.isVietnamese();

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

        int appliedCount = RedditSettings.getAppliedCount();
        int activeCount = 0;
        for (RedditPatchFeature f : RedditPatchFeature.values()) {
            if (RedditSettings.isActive(f)) activeCount++;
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
                RedditSettings.isSafeMode(),
                (sw, checked) -> {
                    RedditSettings.setSafeMode(checked);
                    RedditRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                RedditSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    RedditSettings.setFloatingPillEnabled(checked);
                    RedditRuntime.syncFloatingPill(activity);
                }));

        if (RedditSettings.isApplied(RedditPatchFeature.SPOILER_KEYWORD_SHIELD)
                || RedditSettings.isApplied(RedditPatchFeature.PROMOTED_FILTER)
                || RedditSettings.isApplied(RedditPatchFeature.CLEAN_SHARE_URL_SANITIZER)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🛡️ Mở Bộ lọc Từ khóa, Subreddit & Liên kết Chia sẻ"
                            : "🛡️ Open Feed Keyword, Subreddit & Share Studio",
                    0,
                    v -> RedditFeedFilterStudio.show(activity)));
        }

        if (RedditSettings.isApplied(RedditPatchFeature.FEED_AUTO_SCROLL)
                || RedditSettings.isApplied(RedditPatchFeature.CUSTOMIZE_BOTTOM_NAV)
                || RedditSettings.isApplied(RedditPatchFeature.NETWORK_PROXY_AND_QUIC)
                || RedditSettings.isApplied(RedditPatchFeature.FINER_TEXT_AND_FONT)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "⚡ Mở Studio Điều Hướng, Cỡ Chữ & Proxy"
                            : "⚡ Open Power, Navigation & Proxy Studio",
                    0,
                    v -> RedditPowerToolsEngine.showPowerStudio(activity)));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🧪 Mở Menu Ẩn Reddit Debug & Experiments" : "🧪 Open Hidden Reddit Debug & Experiments",
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.reddit.debug.DebugActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, vi ? "Menu ẩn bị hạn chế trên bản build này" : "Hidden debug menu restricted on this build", Toast.LENGTH_SHORT).show();
                    }
                }));

        for (RedditPatchFeature.Section sec : RedditPatchFeature.Section.values()) {
            List<RedditPatchFeature> secFeatures = new ArrayList<>();
            for (RedditPatchFeature f : RedditPatchFeature.values()) {
                if (f.section == sec && f != RedditPatchFeature.SETTINGS_HUB && RedditSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final RedditPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        RedditSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == RedditPatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
                            RedditSettings.setFeatureEnabled(f, checked);
                            RedditRuntime.applyPolicies(activity);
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

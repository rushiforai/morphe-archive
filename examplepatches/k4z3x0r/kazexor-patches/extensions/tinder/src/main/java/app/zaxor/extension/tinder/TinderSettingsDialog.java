/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSettingsDialog.java

package app.zaxor.extension.tinder;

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

public final class TinderSettingsDialog {

    private TinderSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = TinderSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Bộ 18 bản vá Clean-Room cho Tinder 17.47.0",
                        "Nền đen thuần OLED, 120Hz, Khóa sinh trắc học & Úp máy che màn hình",
                        "100% không cần Root, hỗ trợ cài song song Tinder X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "18 Clean-Room modular patches for Tinder 17.47.0",
                        "OLED Pure Black, Bedtime Dimmer, 120Hz, Biometric App Lock & Flip-to-Hide Panic Shield",
                        "100% non-root architecture with Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Tinder X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFFE3C72,
                0xFFFF655B,
                0xFFEC4899,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        TinderSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = TinderSettings.isVietnamese();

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

        int appliedCount = TinderSettings.getAppliedCount();
        int activeCount = 0;
        for (TinderPatchFeature f : TinderPatchFeature.values()) {
            if (TinderSettings.isActive(f)) activeCount++;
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
                TinderSettings.isSafeMode(),
                (sw, checked) -> {
                    TinderSettings.setSafeMode(checked);
                    TinderRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                TinderSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    TinderSettings.setFloatingPillEnabled(checked);
                    TinderRuntime.syncFloatingPill(activity);
                }));

        if (TinderSettings.isApplied(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD)
                || TinderSettings.isApplied(TinderPatchFeature.QUICK_BIO_TRANSLATOR)
                || TinderSettings.isApplied(TinderPatchFeature.LINK_SANITIZER)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    vi ? "Xác nhận Thao tác, Đổi Đơn vị km/mi & Hồ sơ"
                            : "Swipe Confirmations, Dual-Unit Distance & Bio Studio"));

            if (TinderSettings.isApplied(TinderPatchFeature.SUPERLIKE_ACCIDENT_GUARD)) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        vi ? "Xác nhận trước khi gửi Super Like" : "Confirm Before Sending Super Like",
                        vi ? "Hỏi xác nhận trước khi bấm nút Super Like để tránh tốn lượt nhầm."
                                : "Prompts for confirmation before committing a Super Like tap.",
                        TinderSettings.isConfirmSuperLikeEnabled(),
                        (sw, checked) -> TinderSettings.setConfirmSuperLikeEnabled(checked)));

                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        vi ? "Chống bấm nhầm nút Boost trả phí" : "Prevent Accidental Paid Boost Tap",
                        vi ? "Hỏi xác nhận trước khi kích hoạt Boost."
                                : "Prompts for confirmation before activating a Boost button tap.",
                        TinderSettings.isPreventAccidentalBoostEnabled(),
                        (sw, checked) -> TinderSettings.setPreventAccidentalBoostEnabled(checked)));

                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        vi ? "Xác nhận nút Bỏ qua (Pass / Quẹt trái)" : "Confirm Pass Button Tap (Left Swipe)",
                        vi ? "Hỏi xác nhận khi bấm nút Pass để không bỏ lỡ hồ sơ do trượt tay."
                                : "Requires confirmation on Gamepad Pass button taps.",
                        TinderSettings.isConfirmLeftSwipeEnabled(),
                        (sw, checked) -> TinderSettings.setConfirmLeftSwipeEnabled(checked)));

                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        vi ? "Xác nhận nút Thích (Like / Quẹt phải)" : "Confirm Like Button Tap (Right Swipe)",
                        vi ? "Hỏi xác nhận khi bấm nút Like trên bàn phím điều khiển."
                                : "Requires confirmation on Gamepad Like button taps.",
                        TinderSettings.isConfirmRightSwipeEnabled(),
                        (sw, checked) -> TinderSettings.setConfirmRightSwipeEnabled(checked)));
            }

            if (TinderSettings.isApplied(TinderPatchFeature.QUICK_BIO_TRANSLATOR)) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        vi ? "Hiển thị song song khoảng cách dặm & km (mi <-> km)"
                                : "Inline Dual-Unit Distance Converter (mi <-> km)",
                        vi ? "Tự động quy đổi nhãn '5 miles away' thành '5 mi (8.0 km) away' trực tiếp trên thẻ."
                                : "Appends metric km alongside miles (e.g., '5 mi (8.0 km) away') on profile cards.",
                        TinderSettings.isShowExactDistanceKmEnabled(),
                        (sw, checked) -> {
                            TinderSettings.setShowExactDistanceKmEnabled(checked);
                            TinderRuntime.applyPolicies(activity);
                        }));

                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        vi ? "Tự mở rộng toàn bộ Tiểu sử & Sao chép nhanh"
                                : "Auto-Expand Full Bio Preview & Quick-Copy",
                        vi ? "Bỏ giới hạn dòng tiểu sử bị cắt ngắn và nhấn giữ để sao chép văn bản."
                                : "Expands truncated profile bios on cards and enables long-press copy.",
                        TinderSettings.isExpandFullBioPreviewEnabled(),
                        (sw, checked) -> {
                            TinderSettings.setExpandFullBioPreviewEnabled(checked);
                            TinderRuntime.applyPolicies(activity);
                        }));
            }

            if (TinderSettings.isApplied(TinderPatchFeature.LINK_SANITIZER)) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        vi ? "Clipboard ẩn danh (Đánh dấu nhạy cảm Android 13+)"
                                : "Incognito Clipboard & Share Tracker Sanitizer",
                        vi ? "Tự gỡ token giới thiệu khi chia sẻ hồ sơ và ẩn nội dung xem trước trên bảng nhớ tạm."
                                : "Strips referral tokens on copied profile links and marks clips sensitive on Android 13+.",
                        TinderSettings.isIncognitoClipboardEnabled(),
                        (sw, checked) -> TinderSettings.setIncognitoClipboardEnabled(checked)));
            }
        }

        for (TinderPatchFeature.Section sec : TinderPatchFeature.Section.values()) {
            List<TinderPatchFeature> secFeatures = new ArrayList<>();
            for (TinderPatchFeature f : TinderPatchFeature.values()) {
                if (f.section == sec && f != TinderPatchFeature.SETTINGS_HUB && TinderSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final TinderPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        TinderSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == TinderPatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
                            TinderSettings.setFeatureEnabled(f, checked);
                            TinderRuntime.applyPolicies(activity);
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

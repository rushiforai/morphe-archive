/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoSettingsDialog.java

package app.zaxor.extension.duolingo;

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

public final class DuolingoSettingsDialog {

    private DuolingoSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = DuolingoSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Bộ 16 bản vá Clean-Room cho Duolingo 6.108.3",
                        "Nền đen thuần OLED, 120Hz, Khóa sinh trắc học & Úp máy che màn hình",
                        "100% không cần Root, hỗ trợ cài song song Duolingo X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "16 Clean-Room modular patches for Duolingo 6.108.3",
                        "OLED Pure Black, Bedtime Dimmer, 120Hz, Biometric App Lock & Flip-to-Hide Panic Shield",
                        "100% non-root architecture with Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Duolingo X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF58CC02,
                0xFF1CB0F6,
                0xFFFFC800,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        DuolingoSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = DuolingoSettings.isVietnamese();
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

        int appliedCount = DuolingoSettings.getAppliedCount();
        int activeCount = 0;
        for (DuolingoPatchFeature f : DuolingoPatchFeature.values()) {
            if (DuolingoSettings.isActive(f)) activeCount++;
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
                DuolingoSettings.isSafeMode(),
                (sw, checked) -> {
                    DuolingoSettings.setSafeMode(checked);
                    DuolingoRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                DuolingoSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    DuolingoSettings.setFloatingPillEnabled(checked);
                    DuolingoRuntime.syncFloatingPill(activity);
                }));

        if (DuolingoSettings.isApplied(DuolingoPatchFeature.STUDY_POMODORO_TIMER)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.HIGH_CONTRAST_SCRIPT_READER)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.LISTENING_CLARITY_BOOSTER)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🦉 Open Study Ergonomics Studio (Script 100–145% · Audio Boost · Pomodoro HUD)",
                            "🦉 Mở Trạm Học Tập (Phóng Chữ 100–145% · Tăng Rõ Luyện Nghe · Pomodoro)"),
                    1, v -> DuolingoStudyStudio.show(activity)));
        }

        if (DuolingoHiddenLab.isAnyHiddenLabFeatureApplied()) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🧬 Open Hidden Features & Sandbox Lab (DuoWorld · Chess · Math · Music · Flags · Icons)",
                            "🧬 Mở Phòng Thí Nghiệm Tính Năng Ẩn (DuoWorld · Cờ Vua · Toán · Nhạc · Cờ A/B · Icon)"),
                    1, v -> DuolingoHiddenLab.show(activity)));
        }

        if (DuolingoSettings.isApplied(DuolingoPatchFeature.FOCUS_MODE_APP_BLOCKER)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🧘 Open Native Duolingo Focus Mode Settings", "🧘 Mở Trang Cài Đặt Focus Mode Ẩn"),
                    1, v -> DuolingoStudyStudio.launchFocusModeSettings(activity, vi)));
        }

        if (DuolingoSettings.isApplied(DuolingoPatchFeature.ENABLE_DEBUG_MODE)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.EXPERIMENT_FLAGS_LAB)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🧪 Open Hidden Duolingo Debug & Country Lab", "🧪 Mở Menu Ẩn Duolingo Debug & Country Override"),
                    1, v -> {
                        try {
                            Intent i = new Intent();
                            i.setClassName(activity.getPackageName(), "com.duolingo.debug.DebugActivity");
                            activity.startActivity(i);
                        } catch (Throwable ignored) {
                            Toast.makeText(activity,
                                    AuroraI18n.localize(langMode, "Hidden debug menu restricted on this build", "Menu ẩn bị hạn chế trên bản build này"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }));
        }

        for (DuolingoPatchFeature.Section sec : DuolingoPatchFeature.Section.values()) {
            List<DuolingoPatchFeature> secFeatures = new ArrayList<>();
            for (DuolingoPatchFeature f : DuolingoPatchFeature.values()) {
                if (f.section == sec && f != DuolingoPatchFeature.SETTINGS_HUB && DuolingoSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, sec.title(vi));
            content.addView(header);
            for (final DuolingoPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        DuolingoSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == DuolingoPatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
                            DuolingoSettings.setFeatureEnabled(f, checked);
                            DuolingoRuntime.applyPolicies(activity);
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

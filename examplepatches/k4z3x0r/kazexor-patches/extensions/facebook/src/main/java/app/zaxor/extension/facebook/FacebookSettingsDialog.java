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
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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

    private static final String[][] DORMANT_NATIVE_LABS = {
            {"com.facebook.mobileconfig.ui.MobileConfigPreferenceActivity", "MobileConfig Preference Lab", "Phòng thí nghiệm MobileConfig"},
            {"com.facebook.navigation.tabbar.ui.tabcustomization.TabBarBadgeSettingsActivity", "Tab Bar Badge Settings", "Cài đặt chấm thông báo thanh Tab"},
            {"com.facebook.navigation.tabbar.ui.tabcustomization.TabCustomizationSettingsActivity", "Navigation Tab Customization", "Tùy biến thanh điều hướng"},
            {"com.facebook.feed.prefs.NativeFeedSettingsActivity", "Native Feed Debug Settings", "Cài đặt bảng tin nội bộ"},
            {"com.facebook.video.settings.VideoAutoPlaySettingsActivity", "Video Auto-Play Settings", "Cài đặt tự phát Video"},
            {"com.facebook.datasensitivity.DataSavingsModeSettingsActivity", "Data Savings Mode Settings", "Cài đặt tiết kiệm dữ liệu"},
            {"com.facebook.abtest.gkprefs.GkSettingsListActivity", "Gatekeeper (GK) Flags", "Cờ ẩn Gatekeeper (GK)"},
            {"com.facebook.abtest.qe.settings.QuickExperimentListActivity", "Quick Experiments (QE)", "Thử nghiệm nhanh (QE)"}
    };

    private static final String[] ICON_LABELS_EN = {
            "Default Classic Blue", "Meta Blue FB", "Katana Edition", "Quiet Cool",
            "Dreamy Aura", "Loved Rose", "Fierce Flame", "Vaporwave Neon",
            "Fab Prism", "WorldCup Gold"
    };

    private FacebookSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = FacebookSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc vật lý & lọc isApplied tuyệt đối",
                        "Đồng bộ & xóa chấm đỏ thông báo Vivo OriginOS / iQOO (#248) không mất thông báo hệ thống",
                        "52 tính năng Clean-Room cho Facebook 590.1.0.55.111: Tải Media HD Tigon, 10 biểu tượng sẵn & Tương thích Meta",
                        "100% không cần Root, Nền đen OLED, 120Hz, Chống chói HDR & Khóa sinh trắc học"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "Vivo OriginOS / iQOO launcher badge synchronization (#248) without cancelling notifications",
                        "52 Clean-Room Facebook 590.1.0.55.111 controls: Tigon HD Media Vault, 10 Built-In Icons & Meta Coexistence",
                        "100% non-root architecture with OLED Pure Black, 120Hz, Force SDR Anti-HDR & Biometric Lock"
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

        if (FacebookSettings.isApplied(FacebookPatchFeature.HD_MEDIA_REELS_SAVER)
                || FacebookSettings.isApplied(FacebookPatchFeature.FORCE_HD_PHOTO)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "⬇️ Mở Kho Tải Video, Reels & Ảnh HD" : "⬇️ Open HD Video, Reels & Photo Saver",
                    1, v -> showMediaSaverSheet(activity, vi)));
        }

        if (FacebookSettings.isApplied(FacebookPatchFeature.LIVE_ICON_NATIVE_LABS)
                || FacebookSettings.isApplied(FacebookPatchFeature.SETTINGS_HUB)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🎨 Đổi 10 Biểu Tượng Facebook Có Sẵn" : "🎨 Switch Built-In Facebook App Icon (10 Themes)",
                    1, v -> showIconSwitcherDialog(activity, vi)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🧪 Mở Phòng Thí Nghiệm MobileConfig & Cài Đặt Ẩn" : "🧪 Open Dormant MobileConfig & Native Settings Lab",
                    1, v -> showNativeLabsDialog(activity, vi)));
        }

        if (FacebookSettings.isApplied(FacebookPatchFeature.KEYWORD_FILTER)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🔇 Chỉnh danh sách từ khóa ẩn bài viết" : "🔇 Edit muted feed keywords",
                    1, v -> showMutedKeywordsDialog(activity, vi)));
        }

        for (FacebookPatchFeature.Section sec : FacebookPatchFeature.Section.values()) {
            List<FacebookPatchFeature> secFeatures = new ArrayList<>();
            for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
                if (f.section == sec && f != FacebookPatchFeature.SETTINGS_HUB && FacebookSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, sec.label(vi));
            content.addView(header);
            for (final FacebookPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        FacebookSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == FacebookPatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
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

    private static void showIconSwitcherDialog(final Activity activity, final boolean vi) {
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Đổi Biểu Tượng Facebook Có Sẵn" : "Switch Facebook Launcher Icon")
                .setItems(ICON_LABELS_EN, (d, which) -> {
                    boolean ok = FacebookRuntime.switchBuiltInLauncherIcon(
                            activity, FacebookRuntime.BUILTIN_LAUNCHER_ICON_ALIASES[which]);
                    Toast.makeText(activity,
                            ok ? ((vi ? "✅ Đã đổi biểu tượng: " : "✅ Switched icon: ") + ICON_LABELS_EN[which])
                                    : (vi ? "Launcher hiện tại không cho phép đổi alias" : "Launcher rejected icon alias change"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void showNativeLabsDialog(final Activity activity, final boolean vi) {
        String[] labels = new String[DORMANT_NATIVE_LABS.length];
        for (int i = 0; i < DORMANT_NATIVE_LABS.length; i++) {
            labels[i] = DORMANT_NATIVE_LABS[i][vi ? 2 : 1];
        }
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Phòng Thí Nghiệm Cài Đặt Ẩn Facebook" : "Facebook Dormant Native Settings Lab")
                .setItems(labels, (d, which) -> {
                    String targetCls = DORMANT_NATIVE_LABS[which][0];
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), targetCls);
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity,
                                vi ? "Màn hình nội bộ này bị giới hạn quyền trên bản build hiện tại"
                                        : "This internal screen is restricted on the current build",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void showMediaSaverSheet(final Activity activity, final boolean vi) {
        final List<String> urls = FacebookRuntime.getObservedMediaUrls();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        box.setPadding(pad, pad, pad, pad);

        final EditText input = new EditText(activity);
        input.setHint("https://...");
        input.setSingleLine(true);
        if (!urls.isEmpty()) {
            input.setText(urls.get(0));
        }
        box.addView(input);

        if (!urls.isEmpty()) {
            int max = Math.min(8, urls.size());
            for (int i = 0; i < max; i++) {
                final String candidate = urls.get(i);
                TextView row = new TextView(activity);
                row.setText((i + 1) + ". " + (candidate.length() > 62 ? candidate.substring(0, 62) + "…" : candidate));
                row.setTextColor(Color.parseColor("#38BDF8"));
                row.setPadding(0, pad / 3, 0, pad / 3);
                row.setOnClickListener(v -> input.setText(candidate));
                box.addView(row);
            }
        }

        new AlertDialog.Builder(activity)
                .setTitle(vi ? ("Tải Media HD (" + urls.size() + " luồng đã bắt)") : ("HD Media Saver (" + urls.size() + " streams)"))
                .setView(box)
                .setPositiveButton(vi ? "Lưu về Thư viện" : "Save to Gallery", (d, w) -> {
                    String u = input.getText() != null ? input.getText().toString().trim() : "";
                    if (!u.startsWith("https://")) {
                        Toast.makeText(activity, vi ? "Cần đường dẫn https:// hợp lệ" : "Valid https:// URL required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    FacebookRuntime.downloadMediaUrlToGallery(activity, u, vi);
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void showMutedKeywordsDialog(final Activity activity, final boolean vi) {
        final EditText input = new EditText(activity);
        input.setHint(vi ? "vd: tài xỉu, vay nóng, drama" : "e.g. giveaway, crypto, spoiler");
        input.setText(FacebookSettings.getMutedKeywords());
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Từ khóa ẩn bài viết (cách nhau dấu phẩy)" : "Muted feed keywords (comma-separated)")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    FacebookSettings.setMutedKeywords(input.getText() != null ? input.getText().toString() : "");
                    Toast.makeText(activity, vi ? "Đã lưu bộ lọc từ khóa" : "Saved keyword filter", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsSettingsDialog.java

package app.zaxor.extension.threads;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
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

public final class ThreadsSettingsDialog {

    private ThreadsSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = ThreadsSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "66 tính năng Clean-Room cho Threads 459.0.0.50.69: Chặn Ad-ID, Sửa lỗi ký lại & thông báo, Chặn phát hiện chụp màn hình, SIM Spoofer",
                        "Tắt Autoplay/Looping video, Ảnh HD tối đa, Floating Tab Bar, Giữ để Đăng lại, Lọc bình luận & Tin cậy chứng chỉ CA",
                        "100% không cần Root, hỗ trợ cài song song Threads X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "66 Clean-Room controls for Threads 459.0.0.50.69: Zero Ad-ID, Re-Signed Integrity & Push Fix, Anti-Screenshot, SIM Spoofer",
                        "Video Autoplay/Looping Control, Max HD Image Quality, Floating Tab Bar, Hold-to-Repost, Comment Filter & Trust User CA",
                        "100% non-root architecture with Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Threads X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF1F2937,
                0xFF06B6D4,
                0xFF8B5CF6,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ThreadsSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = ThreadsSettings.isVietnamese();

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

        int appliedCount = ThreadsSettings.getAppliedCount();
        int activeCount = 0;
        for (ThreadsPatchFeature f : ThreadsPatchFeature.values()) {
            if (ThreadsSettings.isActive(f)) activeCount++;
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
                ThreadsSettings.isSafeMode(),
                (sw, checked) -> {
                    ThreadsSettings.setSafeMode(checked);
                    ThreadsRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                ThreadsSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    ThreadsSettings.setFloatingPillEnabled(checked);
                    ThreadsRuntime.syncFloatingPill(activity);
                }));

        if (ThreadsSettings.isApplied(ThreadsPatchFeature.MEDIA_CAROUSEL_VOICE_SAVER)
                || ThreadsSettings.isApplied(ThreadsPatchFeature.EXIF_METADATA_SCRUBBER)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "⬇️ Mở Kho Tải Ảnh, Video, Carousel & Ghi Âm HD" : "⬇️ Open High-Res Photo, Video & Voice Saver",
                    1, v -> showMediaSaverSheet(activity, vi)));
        }

        if (ThreadsSettings.isApplied(ThreadsPatchFeature.THREAD_UNROLL_COPY)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "📋 Gom & Sao Chép Toàn Bộ Chuỗi Bài Đang Mở" : "📋 Unroll & Copy Active Thread Text",
                    1, v -> {
                        String text = ThreadsRuntime.unrollVisibleThreadText(ThreadsRuntime.getCurrentActivity());
                        if (text.isEmpty()) {
                            Toast.makeText(activity, vi ? "Chưa tìm thấy chuỗi văn bản trên màn hình" : "No visible thread text captured yet", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Threads Unroll", text));
                            Toast.makeText(activity, vi ? "✅ Đã sao chép chuỗi bài viết!" : "✅ Copied unrolled thread text!", Toast.LENGTH_SHORT).show();
                        }
                    }));
        }

        if (ThreadsSettings.isApplied(ThreadsPatchFeature.SPOILER_MUTE_SHIELD)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🔇 Chỉnh từ khóa ẩn Spoiler & bài không muốn xem" : "🔇 Edit muted Spoiler & feed keywords",
                    1, v -> showSpoilerKeywordsDialog(activity, vi)));
        }

        if (ThreadsSettings.isApplied(ThreadsPatchFeature.FILTER_COMMENTS)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "💬 Chỉnh từ khóa lọc bình luận (Comment Filter)" : "💬 Edit Comment & Reply Filter Keywords",
                    1, v -> showCommentFilterDialog(activity, vi)));
        }

        if (ThreadsSettings.isApplied(ThreadsPatchFeature.SPOOF_SIM_REGION)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    (vi ? "🌍 Chọn vùng SIM giả lập: " : "🌍 Set Spoofed SIM Region: ") + ThreadsSettings.getSimRegionIso().toUpperCase(java.util.Locale.US),
                    1, v -> showSimRegionDialog(activity, vi)));
        }

        if (ThreadsSettings.isApplied(ThreadsPatchFeature.CUSTOM_TYPOGRAPHY)) {
            String[] fontNames = {"Default", "Serif", "Monospace", "Condensed"};
            content.addView(AuroraComponents.makeButton(activity, p,
                    (vi ? "🔤 Phông chữ hiển thị: " : "🔤 Typography Style: ") + fontNames[ThreadsSettings.getFontStyle()],
                    1, v -> showFontStyleDialog(activity, vi)));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🧪 Mở Menu Ẩn Threads Compose Playground & DevTool" : "🧪 Open Hidden Threads Playground & DevTool",
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "libraries.foa.products.unifiedresponse.ui.playground.UnifiedResponseComposePlaygroundActivity");
                        activity.startActivity(i);
                    } catch (Throwable t) {
                        try {
                            Intent i2 = new Intent();
                            i2.setClassName(activity.getPackageName(), "com.instagram.quickpromotion.debug.devtoolv2.QuickPromotionDevToolV2Activity");
                            activity.startActivity(i2);
                        } catch (Throwable ignored) {
                            Toast.makeText(activity, vi ? "Menu ẩn bị hạn chế trên bản build này" : "Hidden devtool restricted on this build", Toast.LENGTH_SHORT).show();
                        }
                    }
                }));

        for (ThreadsPatchFeature.Section sec : ThreadsPatchFeature.Section.values()) {
            List<ThreadsPatchFeature> secFeatures = new ArrayList<>();
            for (ThreadsPatchFeature f : ThreadsPatchFeature.values()) {
                if (f.section == sec && f != ThreadsPatchFeature.SETTINGS_HUB && ThreadsSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, sec.label(vi));
            content.addView(header);
            for (final ThreadsPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        ThreadsSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == ThreadsPatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
                            ThreadsSettings.setFeatureEnabled(f, checked);
                            ThreadsRuntime.applyPolicies(activity);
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

    private static void showMediaSaverSheet(final Activity activity, final boolean vi) {
        final List<String> urls = ThreadsRuntime.getObservedMediaUrls();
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
                .setTitle(vi ? ("Tải Media Threads HD (" + urls.size() + " luồng)") : ("Threads High-Res Saver (" + urls.size() + " streams)"))
                .setView(box)
                .setPositiveButton(vi ? "Lưu về máy" : "Save to Gallery", (d, w) -> {
                    String u = input.getText() != null ? input.getText().toString().trim() : "";
                    if (!u.startsWith("https://")) {
                        Toast.makeText(activity, vi ? "Cần URL https:// hợp lệ" : "Valid https:// URL required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ThreadsRuntime.downloadMediaUrlToGallery(activity, u, vi);
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void showSpoilerKeywordsDialog(final Activity activity, final boolean vi) {
        final EditText input = new EditText(activity);
        input.setHint(vi ? "vd: tập cuối, spoiler, kết phim" : "e.g. finale, spoiler, leaked");
        input.setText(ThreadsSettings.getSpoilerKeywords());
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Từ khóa ẩn bài viết (cách nhau dấu phẩy)" : "Muted Spoiler Keywords (comma-separated)")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    ThreadsSettings.setSpoilerKeywords(input.getText() != null ? input.getText().toString() : "");
                    Toast.makeText(activity, vi ? "Đã lưu từ khóa ẩn Spoiler" : "Saved spoiler keywords", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static void showCommentFilterDialog(final Activity activity, final boolean vi) {
        final EditText input = new EditText(activity);
        input.setHint(vi ? "vd: crypto, giveaway, spam" : "e.g. crypto, giveaway, spam");
        input.setText(ThreadsSettings.getCommentFilterKeywords());
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Từ khóa lọc bình luận (cách nhau dấu phẩy)" : "Comment Filter Keywords (comma-separated)")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    ThreadsSettings.setCommentFilterKeywords(input.getText() != null ? input.getText().toString() : "");
                    Toast.makeText(activity, vi ? "Đã lưu bộ lọc bình luận" : "Saved comment filter keywords", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static void showSimRegionDialog(final Activity activity, final boolean vi) {
        final String[] codes = {"us", "jp", "gb", "kr", "vn", "de", "sg"};
        final String[] labels = {"US (United States)", "JP (Japan)", "GB (United Kingdom)", "KR (South Korea)", "VN (Vietnam)", "DE (Germany)", "SG (Singapore)"};
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Chọn quốc gia SIM giả lập" : "Select Spoofed SIM Region")
                .setItems(labels, (d, which) -> {
                    ThreadsSettings.setSimRegionIso(codes[which]);
                    Toast.makeText(activity, "SIM: " + codes[which].toUpperCase(java.util.Locale.US), Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private static void showFontStyleDialog(final Activity activity, final boolean vi) {
        final String[] labels = {
                vi ? "Mặc định hệ thống" : "System Default",
                "Serif",
                "Monospace",
                "Sans-Serif Condensed"
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Chọn phông chữ Threads" : "Select Threads Typography")
                .setItems(labels, (d, which) -> {
                    ThreadsSettings.setFontStyle(which);
                    Toast.makeText(activity, labels[which], Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}

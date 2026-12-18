/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingSettingsDialog.java

package app.zaxor.extension.booking;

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

public final class BookingSettingsDialog {

    private BookingSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = BookingSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "Bộ 19 bản vá Clean-Room cho Booking 71.8: Tổng giá gồm thuế, Giá/đêm, Soi giá gạch ngang, Theo dõi giá, So sánh đa nền tảng & Liên hệ trực tiếp",
                        "Chặn quảng cáo/hối thúc/bảo hiểm tầng Model, Ghi nhớ sắp xếp, Chế độ Stays-Only, Mở trình duyệt ngoài & Đồng bộ giao diện hệ thống",
                        "100% không cần Root, hỗ trợ MicroG/GmsCore, gỡ quyền thừa & cài song song Booking X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "19 Clean-Room modular patches for Booking 71.8: All-Inclusive & Per-Night Rates, Crossed-Out Deal Audit, Price Watch, Compare & Direct Contact",
                        "Model-layer Ad/Urgency/Insurance Filter, Persistent Sort, Stays-Only Focus, External Browser & Adaptive System Theme Sync",
                        "100% non-root architecture with MicroG/GmsCore Bridge, Permission Sanitizers & Side-by-Side Clone"
                };
        return new AuroraTokens.BrandSpec(
                "Booking X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF003580,
                0xFF006CE4,
                0xFFFFBA02,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        BookingSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = BookingSettings.isVietnamese();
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

        int appliedCount = BookingSettings.getAppliedCount();
        int activeCount = 0;
        for (BookingPatchFeature f : BookingPatchFeature.values()) {
            if (BookingSettings.isActive(f)) activeCount++;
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
                BookingSettings.isSafeMode(),
                (sw, checked) -> {
                    BookingSettings.setSafeMode(checked);
                    BookingRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                BookingSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    BookingSettings.setFloatingPillEnabled(checked);
                    BookingRuntime.syncFloatingPill(activity);
                }));

        if (BookingSettings.isApplied(BookingPatchFeature.TRAVEL_PRICE_TAXI_STUDIO)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🧳 Open Travel Price, 35-Currency Tax & Show-Taxi Studio",
                            "🧳 Mở Trạm Tính Giá Sau Thuế, 35 Ngoại Tệ & Thẻ Địa Chỉ Taxi"),
                    1, v -> BookingTravelStudio.show(activity)));
        }

        if (BookingSettings.isApplied(BookingPatchFeature.CROSSED_OUT_PRICE_AUDIT)
                || BookingSettings.isApplied(BookingPatchFeature.MULTI_SITE_PRICE_COMPARE)
                || BookingSettings.isApplied(BookingPatchFeature.LOCAL_PRICE_WATCH)
                || BookingSettings.isApplied(BookingPatchFeature.HOTEL_DIRECT_CONTACT)
                || BookingSettings.isApplied(BookingPatchFeature.REVIEW_TRUST_AUDIT)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🔍 Open Deal Audit, Price Watch & Hotel Contact Inspector",
                            "🔍 Mở Bảng Soi Giá Thật, Theo Dõi Giá & Liên Hệ Khách Sạn"),
                    1, v -> BookingPropertyIntel.showPropertyInspector(activity)));
        }

        if (BookingSettings.isApplied(BookingPatchFeature.GEO_PRICING_SHIELD)) {
            final String[] codes = {"sg", "vn", "th", "jp", "my", "de", "gb", "us"};
            final String[] labels = {
                    "SG — Singapore", "VN — Việt Nam", "TH — Thailand", "JP — Japan",
                    "MY — Malaysia", "DE — Germany", "GB — United Kingdom", "US — United States"
            };
            String cur = BookingSettings.getSpoofCountryCode().toUpperCase(java.util.Locale.US);
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode,
                            "🌍 Geo-Pricing Spoof Country: " + cur,
                            "🌍 Chọn Quốc Gia Ẩn Danh: " + cur),
                    1, v -> new android.app.AlertDialog.Builder(activity)
                            .setTitle(AuroraI18n.localize(langMode, "Select Spoofed Country Code", "Chọn Mã Quốc Gia Giả Lập"))
                            .setItems(labels, (d, idx) -> {
                                BookingSettings.setSpoofCountryCode(codes[idx]);
                                Toast.makeText(activity,
                                        AuroraI18n.localize(langMode,
                                                "Geo-Pricing country set to " + codes[idx].toUpperCase(java.util.Locale.US),
                                                "Đã đặt quốc gia ẩn danh: " + codes[idx].toUpperCase(java.util.Locale.US)),
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                show(activity, onDismiss);
                            })
                            .show()));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "🧪 Open Hidden Booking Search Debug Lab", "🧪 Mở Menu Ẩn Booking Search Debug Lab"),
                1, v -> {
                    try {
                        Intent i = new Intent();
                        i.setClassName(activity.getPackageName(), "com.booking.accommodations.searchresults.list.presentation.debugsettings.SRDebugSettingsActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity,
                                AuroraI18n.localize(langMode, "Hidden debug menu restricted on this build", "Menu ẩn bị hạn chế trên bản build này"),
                                Toast.LENGTH_SHORT).show();
                    }
                }));

        for (BookingPatchFeature.Section sec : BookingPatchFeature.Section.values()) {
            List<BookingPatchFeature> secFeatures = new ArrayList<>();
            for (BookingPatchFeature f : BookingPatchFeature.values()) {
                if (f.section == sec && f != BookingPatchFeature.SETTINGS_HUB && BookingSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, sec.title(vi));
            content.addView(header);
            for (final BookingPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        BookingSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            if (checked && f == BookingPatchFeature.BIOMETRIC_APP_LOCK
                                    && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, vi)) {
                                sw.setChecked(false);
                                return;
                            }
                            BookingSettings.setFeatureEnabled(f, checked);
                            BookingRuntime.applyPolicies(activity);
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

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketTheme.java
// Java / Android API 26+ / Locket-native color palette, typography, drawable, and dp helpers

package app.zaxor.extension.locket;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraTokens;

/**
 * Exact design tokens extracted from Locket's Hermes theme bundle plus cached asset-font and
 * resource-drawable loaders shared across the native Settings sheet.
 */
final class LocketTheme {

    static final int COLOR_BACKDROP = 0x99000000;          // BLACK60
    static final int COLOR_SHEET_BG = 0xFF171717;          // BOTTOM_SHEET_SURFACE
    static final int COLOR_SUBCARD_BG = 0xFF1B1A1D;        // RECESSED NESTED TRAY SURFACE
    static final int COLOR_CARD_BG = 0xFF242326;           // CARD / DARK_GRAY
    static final int COLOR_GOLD = 0xFFFFB800;              // YELLOW / GOLD_PRIMARY
    static final int COLOR_GOLD_LIGHT = 0xFFFFE399;        // GOLD_HIGHLIGHT_START
    static final int COLOR_GOLD_TINT = 0x1AFFB800;         // GOLD_PRIMARY10
    static final int COLOR_GOLD_STROKE = 0x4DFFB800;       // GOLD_PRIMARY30
    static final int COLOR_GOLD_BANNER = 0xFF1A1200;       // GOLD_BANNER_BACKGROUND
    static final int COLOR_WHITE = 0xFFFFFFFF;             // WHITE
    static final int COLOR_WHITE_60 = 0x99FFFFFF;          // WHITE60
    static final int COLOR_WHITE_50 = 0x80FFFFFF;          // WHITE50
    static final int COLOR_WHITE_20 = 0x33FFFFFF;          // WHITE20
    static final int COLOR_WHITE_08 = 0x14FFFFFF;          // WHITE08
    static final int COLOR_WHITE_06 = 0x0FFFFFFF;          // WHITE06
    static final int COLOR_LIVE_BG = 0x264ADE80;
    static final int COLOR_LIVE_TEXT = 0xFF4ADE80;
    static final int COLOR_DANGER = 0xFFFF453A;            // RED
    static final int COLOR_DANGER_TINT = 0x1AFF453A;

    final Context context;
    final Typeface fontBold;
    final Typeface fontSemibold;
    final Typeface fontMedium;
    final AuroraConfig auroraConfig;
    final AuroraTokens.AuroraPalette aurora;

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = LocketI18n.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Aurora X0R v5.0 Spatial Glass: 18 Gói Tinh Hoa (gọt từ 132 bản, mất 0 tính năng), Kính 120Hz & API 31+ Blur",
                        "Chế Độ An Toàn 1 Chạm, Khám Bệnh Hook & Sao lưu hồ sơ .kxprof xuyên thiết bị",
                        "Thẻ giải thích kép Khi BẬT / Khi TẮT trực tiếp trên từng công tắc, hỗ trợ 222+ ngôn ngữ chuẩn RTL",
                        "Hệ sinh thái Locket X0R toàn diện: Gold/VIP, Chống thu hồi, Studio Bộ lọc LUT, Đa Camera & Khóa sinh trắc"
                }
                : new String[]{
                        "Aurora X0R v5.0 Spatial Glass: 18 Curated Flagship Suites (consolidated from 132, zero feature loss) & API 31+ Blur",
                        "1-Tap X0R Safe Mode, Live Hook Health & CrashGuard Telemetry, and Portable .kxprof Profile Backup",
                        "Inline When ON / When OFF dual behavior cards on every toggle across 222+ languages & RTL",
                        "Full Locket X0R suite: Gold/VIP, Anti-Unsend, LUT & Caption Studios, Dual Cam & Biometric Lock"
                };
        return new AuroraTokens.BrandSpec(
                "Locket X0R",
                vi ? "Aurora X0R v5.0 • 18 Gói Tinh Hoa • Không cần Root" : "Aurora X0R v5.0 • 18 Flagship Suites • Non-Root",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFFFB800,
                0xFFFF6B00,
                0xFFA855F7,
                LocketPatchesDialog.GITHUB_ZAXOR_URL,
                changelog
        );
    }

    LocketTheme(Context context) {
        this.context = context;
        this.auroraConfig = AuroraConfig.load(context);
        this.aurora = AuroraTokens.resolve(context, true, auroraConfig, brandSpec(context));
        LocketCustomFontManager.init(context);
        Typeface customBold = LocketCustomFontManager.resolveOverride(Typeface.BOLD);
        Typeface customNorm = LocketCustomFontManager.resolveOverride(Typeface.NORMAL);
        this.fontBold = customBold != null ? customBold : loadAssetFont("fonts/ProximaSoftBold.otf", Typeface.DEFAULT_BOLD);
        this.fontSemibold = customBold != null ? customBold : loadAssetFont("fonts/ProximaSoftSemibold.otf", Typeface.DEFAULT_BOLD);
        this.fontMedium = customNorm != null ? customNorm : loadAssetFont("fonts/ProximaSoftMedium.otf", Typeface.DEFAULT);
    }

    int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    GradientDrawable buildSheetBackground() {
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{aurora.bgTop, aurora.bgMid, aurora.bgBottom}
        );
        float r = dp(Math.max(20, aurora.cornerRadiusDp + 8));
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        bg.setStroke(dp(1), aurora.cardBorder);
        return bg;
    }

    Drawable buildCardBackground() {
        return AuroraGraphics.makeGlassCard(context, aurora, false, false, 0);
    }

    GradientDrawable buildSubCardBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(aurora.cardElevated);
        bg.setCornerRadius(dp(Math.max(10, aurora.cornerRadiusDp - 4)));
        bg.setStroke(dp(1), aurora.cardBorder);
        return bg;
    }

    GradientDrawable buildSummaryStripBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(aurora.cardElevated);
        bg.setCornerRadius(dp(11));
        bg.setStroke(dp(1), aurora.cardBorder);
        return bg;
    }

    GradientDrawable buildValueChipBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(AuroraTokens.withAlpha(aurora.accent, aurora.dark ? 34 : 24));
        bg.setCornerRadius(dp(9));
        bg.setStroke(dp(1), AuroraTokens.withAlpha(aurora.accent, 95));
        return bg;
    }

    Drawable buildRowRipple() {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(Math.max(10, aurora.cornerRadiusDp - 2)));
        return new RippleDrawable(
                ColorStateList.valueOf(AuroraTokens.withAlpha(aurora.accent, aurora.dark ? 44 : 28)),
                null, mask);
    }

    Drawable loadLocketDrawable(String name) {
        try {
            int resId = context.getResources().getIdentifier(
                    name, "drawable", context.getPackageName());
            if (resId == 0) {
                return null;
            }
            return context.getDrawable(resId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    static boolean isActivityAlive(android.app.Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private Typeface loadAssetFont(String assetPath, Typeface fallback) {
        try {
            return Typeface.createFromAsset(context.getAssets(), assetPath);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}

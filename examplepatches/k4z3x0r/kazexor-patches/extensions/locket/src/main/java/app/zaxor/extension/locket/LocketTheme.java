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

    LocketTheme(Context context) {
        this.context = context;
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
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_SHEET_BG);
        float r = dp(28);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        bg.setStroke(dp(1), COLOR_WHITE_08);
        return bg;
    }

    GradientDrawable buildCardBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD_BG);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), COLOR_WHITE_06);
        return bg;
    }

    GradientDrawable buildSubCardBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_SUBCARD_BG);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), COLOR_WHITE_06);
        return bg;
    }

    GradientDrawable buildSummaryStripBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_SUBCARD_BG);
        bg.setCornerRadius(dp(11));
        bg.setStroke(dp(1), COLOR_WHITE_08);
        return bg;
    }

    GradientDrawable buildValueChipBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_WHITE_08);
        bg.setCornerRadius(dp(9));
        bg.setStroke(dp(1), COLOR_WHITE_08);
        return bg;
    }

    Drawable buildRowRipple() {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(16));
        return new RippleDrawable(ColorStateList.valueOf(COLOR_WHITE_08), null, mask);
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

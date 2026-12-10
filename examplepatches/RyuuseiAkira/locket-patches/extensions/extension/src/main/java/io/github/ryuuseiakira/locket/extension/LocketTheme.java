// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketTheme.java
// Java / Android API 26+ / Locket-native color palette, typography, drawable, and dp helpers

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;

import java.util.concurrent.ConcurrentHashMap;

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
    static final int COLOR_AUTHOR_HERO_START = 0xFF2B210E; // WARM GOLD-TINTED SPOTLIGHT START
    static final int COLOR_AUTHOR_HERO_END = 0xFF1E1C20;   // WARM CHARCOAL SPOTLIGHT END
    static final int COLOR_AUTHOR_DISC = 0xFF1B160C;       // AUTHOR EMBLEM INNER DISC
    static final int COLOR_WHITE = 0xFFFFFFFF;             // WHITE
    static final int COLOR_WHITE_88 = 0xE0FFFFFF;          // WHITE88 (SECONDARY EMPHASIS)
    static final int COLOR_WHITE_60 = 0x99FFFFFF;          // WHITE60
    static final int COLOR_WHITE_50 = 0x80FFFFFF;          // WHITE50
    static final int COLOR_WHITE_20 = 0x33FFFFFF;          // WHITE20
    static final int COLOR_WHITE_08 = 0x14FFFFFF;          // WHITE08
    static final int COLOR_WHITE_06 = 0x0FFFFFFF;          // WHITE06
    static final int COLOR_LIVE_BG = 0x264ADE80;
    static final int COLOR_LIVE_TEXT = 0xFF4ADE80;
    static final int COLOR_DANGER = 0xFFFF453A;            // RED
    static final int COLOR_DANGER_TINT = 0x1AFF453A;

    private static final ConcurrentHashMap<String, Typeface> FONT_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> DRAWABLE_ID_CACHE = new ConcurrentHashMap<>();

    final Context context;
    final Typeface fontBold;
    final Typeface fontSemibold;
    final Typeface fontMedium;

    LocketTheme(Context context) {
        this.context = context;
        this.fontBold = loadAssetFont("fonts/ProximaSoftBold.otf", Typeface.DEFAULT_BOLD);
        this.fontSemibold = loadAssetFont("fonts/ProximaSoftSemibold.otf", Typeface.DEFAULT_BOLD);
        this.fontMedium = loadAssetFont("fonts/ProximaSoftMedium.otf", Typeface.DEFAULT);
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

    GradientDrawable buildAuthorHeroBackground() {
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{COLOR_AUTHOR_HERO_START, COLOR_AUTHOR_HERO_END}
        );
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), COLOR_GOLD_STROKE);
        return bg;
    }

    GradientDrawable buildAuthorRingBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(COLOR_AUTHOR_DISC);
        bg.setStroke(dp(2), COLOR_GOLD);
        return bg;
    }

    Drawable buildCreditPillBackground(boolean primaryGold) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(primaryGold ? COLOR_GOLD_TINT : COLOR_SUBCARD_BG);
        content.setCornerRadius(dp(12));
        content.setStroke(dp(1), primaryGold ? COLOR_GOLD_STROKE : COLOR_WHITE_08);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(12));
        return new RippleDrawable(
                ColorStateList.valueOf(primaryGold ? COLOR_GOLD_STROKE : COLOR_WHITE_08),
                content,
                mask
        );
    }

    Drawable buildRowRipple() {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(16));
        return new RippleDrawable(ColorStateList.valueOf(COLOR_WHITE_08), null, mask);
    }

    Drawable buildCircularRipple() {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(0xFFFFFFFF);
        return new RippleDrawable(ColorStateList.valueOf(COLOR_WHITE_20), null, mask);
    }

    Drawable loadLocketDrawable(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        try {
            String pkg = context.getPackageName();
            String cacheKey = (pkg != null ? pkg : "") + ":" + name;
            Integer cachedId = DRAWABLE_ID_CACHE.get(cacheKey);
            int resId;
            if (cachedId != null) {
                resId = cachedId;
            } else {
                resId = context.getResources().getIdentifier(name, "drawable", pkg);
                DRAWABLE_ID_CACHE.put(cacheKey, resId);
            }
            if (resId == 0) {
                return null;
            }
            return context.getDrawable(resId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private Typeface loadAssetFont(String assetPath, Typeface fallback) {
        Typeface cached = FONT_CACHE.get(assetPath);
        if (cached != null) {
            return cached;
        }
        try {
            Typeface loaded = Typeface.createFromAsset(context.getAssets(), assetPath);
            if (loaded != null) {
                FONT_CACHE.putIfAbsent(assetPath, loaded);
                return loaded;
            }
            return fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}

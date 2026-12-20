/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Locket-native color palette, typography, drawable, and dp helpers

package me.toidicakhia.extension.locket.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;

import java.util.concurrent.ConcurrentHashMap;

import me.toidicakhia.extension.locket.LocketFonts;

/**
 * Exact design tokens matching Locket's dark bottom-sheet palette plus cached Proxima Soft
 * resource-font and resource-drawable loaders shared across native bottom sheets.
 */
public final class LocketTheme {

    public static final int COLOR_BACKDROP = 0x99000000;          // BLACK60
    public static final int COLOR_SHEET_BG = 0xFF171717;          // BOTTOM_SHEET_SURFACE
    public static final int COLOR_SUBCARD_BG = 0xFF1B1A1D;        // RECESSED NESTED TRAY SURFACE
    public static final int COLOR_CARD_BG = 0xFF242326;           // CARD / DARK_GRAY
    public static final int COLOR_GOLD = 0xFFFFB800;              // YELLOW / GOLD_PRIMARY
    public static final int COLOR_GOLD_LIGHT = 0xFFFFE399;        // GOLD_HIGHLIGHT_START
    public static final int COLOR_GOLD_TINT = 0x1AFFB800;         // GOLD_PRIMARY10
    public static final int COLOR_GOLD_STROKE = 0x4DFFB800;       // GOLD_PRIMARY30
    public static final int COLOR_GOLD_BANNER = 0xFF1A1200;       // GOLD_BANNER_BACKGROUND
    public static final int COLOR_AUTHOR_HERO_START = 0xFF2B210E; // WARM GOLD-TINTED SPOTLIGHT START
    public static final int COLOR_AUTHOR_HERO_END = 0xFF1E1C20;   // WARM CHARCOAL SPOTLIGHT END
    public static final int COLOR_AUTHOR_DISC = 0xFF1B160C;       // AUTHOR EMBLEM INNER DISC
    public static final int COLOR_WHITE = 0xFFFFFFFF;             // WHITE
    public static final int COLOR_WHITE_88 = 0xE0FFFFFF;          // WHITE88 (SECONDARY EMPHASIS)
    public static final int COLOR_WHITE_60 = 0x99FFFFFF;          // WHITE60
    public static final int COLOR_WHITE_50 = 0x80FFFFFF;          // WHITE50
    public static final int COLOR_WHITE_20 = 0x33FFFFFF;          // WHITE20
    public static final int COLOR_WHITE_08 = 0x14FFFFFF;          // WHITE08
    public static final int COLOR_WHITE_06 = 0x0FFFFFFF;          // WHITE06
    public static final int COLOR_LIVE_BG = 0x264ADE80;
    public static final int COLOR_LIVE_TEXT = 0xFF4ADE80;
    public static final int COLOR_DANGER = 0xFFFF453A;            // RED
    public static final int COLOR_DANGER_TINT = 0x1AFF453A;

    public static final String FONT_RES_BOLD = "proxima_soft_bold";
    public static final String FONT_RES_SEMIBOLD = "proxima_soft_semibold";
    public static final String FONT_RES_MEDIUM = "proxima_soft_medium";

    static final String STOCK_LOCKET_PACKAGE = "com.locket.Locket";

    interface IdentifierLookup {
        int getIdentifier(String name, String defType, String defPackage);
    }

    private static final ConcurrentHashMap<String, Integer> DRAWABLE_ID_CACHE = new ConcurrentHashMap<>();

    public final Context context;
    public final Typeface fontBold;
    public final Typeface fontSemibold;
    public final Typeface fontMedium;

    public LocketTheme(Context context) {
        this.context = context;
        this.fontBold = LocketFonts.resolveUiTypeface(context, LocketFonts.WEIGHT_BOLD);
        this.fontSemibold = LocketFonts.resolveUiTypeface(context, LocketFonts.WEIGHT_SEMIBOLD);
        this.fontMedium = LocketFonts.resolveUiTypeface(context, LocketFonts.WEIGHT_MEDIUM);
    }

    public int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    public float density() {
        return resolveDensity(context);
    }

    public GradientDrawable buildSheetBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_SHEET_BG);
        float r = dp(28);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        bg.setStroke(dp(1), COLOR_WHITE_08);
        return bg;
    }

    public GradientDrawable buildCardBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD_BG);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), COLOR_WHITE_06);
        return bg;
    }

    public GradientDrawable buildSubCardBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_SUBCARD_BG);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), COLOR_WHITE_06);
        return bg;
    }

    public GradientDrawable buildSummaryStripBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_SUBCARD_BG);
        bg.setCornerRadius(dp(11));
        bg.setStroke(dp(1), COLOR_WHITE_08);
        return bg;
    }

    public GradientDrawable buildValueChipBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_WHITE_08);
        bg.setCornerRadius(dp(9));
        bg.setStroke(dp(1), COLOR_WHITE_08);
        return bg;
    }

    public GradientDrawable buildAuthorHeroBackground() {
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{COLOR_AUTHOR_HERO_START, COLOR_AUTHOR_HERO_END}
        );
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), COLOR_GOLD_STROKE);
        return bg;
    }

    public GradientDrawable buildAuthorRingBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(COLOR_AUTHOR_DISC);
        bg.setStroke(dp(2), COLOR_GOLD);
        return bg;
    }

    public Drawable buildCreditPillBackground(boolean primaryGold) {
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

    public Drawable buildRowRipple() {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(16));
        return new RippleDrawable(ColorStateList.valueOf(COLOR_WHITE_08), null, mask);
    }

    public Drawable buildCircularRipple() {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(0xFFFFFFFF);
        return new RippleDrawable(ColorStateList.valueOf(COLOR_WHITE_20), null, mask);
    }

    public Drawable loadLocketDrawable(String name) {
        return loadLocketDrawable(context, name);
    }

    /**
     * Resolves a Locket icon drawable in order:
     * <ol>
     *   <li>Host APK package ({@code context.getPackageName()})</li>
     *   <li>Stock Locket package fallback ({@code "com.locket.Locket"}) for cloned APKs</li>
     *   <li>Crisp vector fallback from {@link LocketIcons#create(String, float)}</li>
     * </ol>
     */
    public static Drawable loadLocketDrawable(Context context, String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        float density = resolveDensity(context);
        if (context != null) {
            try {
                String pkg = context.getPackageName();
                String cacheKey = (pkg != null ? pkg : "") + ":" + name;
                Integer cachedId = DRAWABLE_ID_CACHE.get(cacheKey);
                int resId;
                if (cachedId != null) {
                    resId = cachedId;
                } else {
                    android.content.res.Resources res = context.getResources();
                    resId = res != null ? resolveDrawableResId(res::getIdentifier, name, pkg) : 0;
                    DRAWABLE_ID_CACHE.put(cacheKey, resId);
                }
                if (resId != 0) {
                    Drawable nativeDrawable = context.getDrawable(resId);
                    if (nativeDrawable != null) {
                        return nativeDrawable;
                    }
                }
            } catch (RuntimeException ignored) {
                // Fall through to vector registry below.
            }
        }
        return LocketIcons.create(name, density);
    }

    static int resolveDrawableResId(IdentifierLookup lookup, String name, String packageName) {
        if (lookup == null || name == null || name.isEmpty()) {
            return 0;
        }
        if (packageName != null && !packageName.isEmpty()) {
            int hostId = lookup.getIdentifier(name, "drawable", packageName);
            if (hostId != 0) {
                return hostId;
            }
        }
        if (!STOCK_LOCKET_PACKAGE.equals(packageName)) {
            return lookup.getIdentifier(name, "drawable", STOCK_LOCKET_PACKAGE);
        }
        return 0;
    }

    private static float resolveDensity(Context context) {
        if (context == null) {
            return 1f;
        }
        try {
            android.content.res.Resources res = context.getResources();
            if (res != null && res.getDisplayMetrics() != null && res.getDisplayMetrics().density > 0f) {
                return res.getDisplayMetrics().density;
            }
        } catch (RuntimeException ignored) {
        }
        return 1f;
    }
}

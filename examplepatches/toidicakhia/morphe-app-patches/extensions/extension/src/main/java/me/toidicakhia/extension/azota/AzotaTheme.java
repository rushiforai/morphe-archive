/*
 * Copyright (C) 2026 toidicakhia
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
package me.toidicakhia.extension.azota;

import android.content.Context;
import android.content.res.Configuration;
import android.util.TypedValue;

/**
 * Light and Dark color tokens, geometry constants, and WCAG 2.1 contrast helper
 * for the Azota Patches Settings bottom sheet.
 */
public final class AzotaTheme {

    public static final int SHEET_RADIUS_DP = 24;
    public static final int CARD_RADIUS_DP = 16;
    public static final int PILL_RADIUS_DP = 12;
    public static final int MIN_TOUCH_DP = 48;
    public static final int OUTER_PADDING_DP = 16;
    public static final int MOTION_MS = 200;

    public static final float TITLE_SP = 18f;
    public static final float ROW_TITLE_SP = 15f;
    public static final float ROW_SUBTITLE_SP = 13f;
    public static final float SECTION_SP = 12f;
    public static final float PILL_SP = 12f;
    public static final float DISABLED_ALPHA = 0.42f;

    private static final AzotaTheme LIGHT = new AzotaTheme(
            false,
            0xFFFFFFFF, // surface
            0xFFF5F7FA, // surfaceCard
            0xFFE5EAF0, // divider
            0xFF111827, // textPrimary
            0xFF4B5563, // textSecondary
            0xFF2262AE, // accent
            0xFF2262AE, // accentFill
            0xFFFFFFFF, // accentOnFill
            0xFFEAF0F7, // accentTint
            0xFF2262AE, // accentTintText
            0xFF15803D, // success
            0xFFF0FDF4, // successTint
            0xFFB45309, // warning
            0xFFFFFBEB, // warningTint
            0xFFFDE68A, // warningBorder
            0xFFB91C1C, // danger
            0xFFDC2626, // dangerFill
            0xFFFEF2F2, // dangerTint
            0xFFFECACA, // dangerBorder
            0xFF7B8CA1, // switchOffTrack
            0xFFFFFFFF, // switchThumb
            0x1A2262AE  // ripple
    );

    private static final AzotaTheme DARK = new AzotaTheme(
            true,
            0xFF12161F, // surface
            0xFF1B2230, // surfaceCard
            0xFF2A3342, // divider
            0xFFF3F4F6, // textPrimary
            0xFF9CA3AF, // textSecondary
            0xFF5B9BF0, // accent
            0xFF2262AE, // accentFill
            0xFFFFFFFF, // accentOnFill
            0xFF1E314D, // accentTint
            0xFF93C5FD, // accentTintText
            0xFF4ADE80, // success
            0xFF132A1F, // successTint
            0xFFFBBF24, // warning
            0xFF2C2415, // warningTint
            0xFF6B4F12, // warningBorder
            0xFFF87171, // danger
            0xFFDC2626, // dangerFill
            0xFF2D171A, // dangerTint
            0xFF6D262D, // dangerBorder
            0xFF64748B, // switchOffTrack
            0xFFF8FAFC, // switchThumb
            0x335B9BF0  // ripple
    );

    public final boolean isDark;
    public final int surface;
    public final int surfaceCard;
    public final int divider;
    public final int textPrimary;
    public final int textSecondary;
    public final int accent;
    public final int accentFill;
    public final int accentOnFill;
    public final int accentTint;
    public final int accentTintText;
    public final int success;
    public final int successTint;
    public final int warning;
    public final int warningTint;
    public final int warningBorder;
    public final int danger;
    public final int dangerFill;
    public final int dangerTint;
    public final int dangerBorder;
    public final int switchOffTrack;
    public final int switchThumb;
    public final int ripple;

    private AzotaTheme(
            boolean isDark,
            int surface,
            int surfaceCard,
            int divider,
            int textPrimary,
            int textSecondary,
            int accent,
            int accentFill,
            int accentOnFill,
            int accentTint,
            int accentTintText,
            int success,
            int successTint,
            int warning,
            int warningTint,
            int warningBorder,
            int danger,
            int dangerFill,
            int dangerTint,
            int dangerBorder,
            int switchOffTrack,
            int switchThumb,
            int ripple) {
        this.isDark = isDark;
        this.surface = surface;
        this.surfaceCard = surfaceCard;
        this.divider = divider;
        this.textPrimary = textPrimary;
        this.textSecondary = textSecondary;
        this.accent = accent;
        this.accentFill = accentFill;
        this.accentOnFill = accentOnFill;
        this.accentTint = accentTint;
        this.accentTintText = accentTintText;
        this.success = success;
        this.successTint = successTint;
        this.warning = warning;
        this.warningTint = warningTint;
        this.warningBorder = warningBorder;
        this.danger = danger;
        this.dangerFill = dangerFill;
        this.dangerTint = dangerTint;
        this.dangerBorder = dangerBorder;
        this.switchOffTrack = switchOffTrack;
        this.switchThumb = switchThumb;
        this.ripple = ripple;
    }

    public static AzotaTheme of(boolean dark) {
        return dark ? DARK : LIGHT;
    }

    public static AzotaTheme fromContext(Context context) {
        if (context == null || context.getResources() == null) {
            return LIGHT;
        }
        Configuration config = context.getResources().getConfiguration();
        if (config == null) {
            return LIGHT;
        }
        boolean night = (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        return of(night);
    }

    public static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()));
    }

    public static float dpF(Context context, float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics());
    }

    public static double contrastRatio(int fg, int bg) {
        double l1 = relativeLuminance(fg);
        double l2 = relativeLuminance(bg);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05d) / (darker + 0.05d);
    }

    private static double relativeLuminance(int argb) {
        double r = linearizeChannel((argb >> 16) & 0xFF);
        double g = linearizeChannel((argb >> 8) & 0xFF);
        double b = linearizeChannel(argb & 0xFF);
        return 0.2126d * r + 0.7152d * g + 0.0722d * b;
    }

    private static double linearizeChannel(int channel) {
        double srgb = channel / 255.0d;
        return srgb <= 0.04045d
                ? srgb / 12.92d
                : Math.pow((srgb + 0.055d) / 1.055d, 2.4d);
    }
}

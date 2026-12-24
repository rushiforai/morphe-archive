package com.zboard.extension.theme;

import android.graphics.Color;

/**
 * Pure-Java Dark, OLED Black, and Light palette & WCAG contrast guard for
 * Gboard's recommendation / correction strip, candidate chips, spell-check popup,
 * and Text correction settings screen.
 *
 * Non-destructive styling only: never sets OnClickListener(null), never consumes
 * touch events, and never disables/hides native correction candidate views.
 */
public final class ZBoardCorrectionThemeHelper {
    public enum TabMode { FOLLOW_GLASS, DARK, LIGHT, OLED_BLACK }

    public static final class Palette {
        public final boolean isDark;
        public final int stripBg;
        public final int stripBgFallback;
        public final int divider;
        public final int chipBg;
        public final int chipBorder;
        public final int chipRipple;
        public final int primaryText;
        public final int secondaryText;
        public final int mutedText;
        public final int popupBg;
        public final int popupBorder;
        public final int settingsBg;
        public final int settingsCardBg;

        Palette(boolean isDark, int stripBg, int stripBgFallback, int divider,
                int chipBg, int chipBorder, int chipRipple,
                int primaryText, int secondaryText, int mutedText,
                int popupBg, int popupBorder, int settingsBg, int settingsCardBg) {
            this.isDark = isDark;
            this.stripBg = stripBg;
            this.stripBgFallback = stripBgFallback;
            this.divider = divider;
            this.chipBg = chipBg;
            this.chipBorder = chipBorder;
            this.chipRipple = chipRipple;
            this.primaryText = primaryText;
            this.secondaryText = secondaryText;
            this.mutedText = mutedText;
            this.popupBg = popupBg;
            this.popupBorder = popupBorder;
            this.settingsBg = settingsBg;
            this.settingsCardBg = settingsCardBg;
        }
    }

    public static final Palette DARK = new Palette(
            true,
            0xE61E2128, 0xF01E2128, 0x1FFFFFFF,
            0xFF2C3038, 0x24FFFFFF, 0x33FFFFFF,
            0xFFFFFFFF, 0xFFE6ECF5, 0xFFD0D7E2,
            0xF222262E, 0x29FFFFFF, 0xFF121418, 0xFF1C1F26
    );

    public static final Palette OLED_BLACK = new Palette(
            true,
            0xFF000000, 0xFF000000, 0x26FFFFFF,
            0xFF111317, 0x26FFFFFF, 0x33FFFFFF,
            0xFFFFFFFF, 0xFFE6ECF5, 0xFFD0D7E2,
            0xFF0A0C0F, 0x29FFFFFF, 0xFF000000, 0xFF111317
    );

    public static final Palette LIGHT = new Palette(
            false,
            0xEBEEF2F7, 0xF5EEF2F7, 0x1A000000,
            0xFFFFFFFF, 0x1A000000, 0x1F000000,
            0xFF14171D, 0xFF3E4654, 0xFF5F6878,
            0xF7FFFFFF, 0x1F000000, 0xFFF3F5F9, 0xFFFFFFFF
    );

    private ZBoardCorrectionThemeHelper() {}

    public static Palette resolvePalette(TabMode mode, boolean systemDark) {
        if (mode == TabMode.DARK) return DARK;
        if (mode == TabMode.LIGHT) return LIGHT;
        if (mode == TabMode.OLED_BLACK) return OLED_BLACK;
        return systemDark ? DARK : LIGHT;
    }

    /** Calculates WCAG 2.1 relative luminance for an opaque ARGB color. */
    public static double relativeLuminance(int argb) {
        double r = linearize(((argb >> 16) & 0xFF) / 255.0);
        double g = linearize(((argb >> 8) & 0xFF) / 255.0);
        double b = linearize((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** Calculates WCAG 2.1 contrast ratio between two opaque ARGB colors. */
    public static double contrastRatio(int fg, int bg) {
        double l1 = relativeLuminance(fg);
        double l2 = relativeLuminance(bg);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    /**
     * Ensures readable text color with WCAG contrast >= 4.5:1 against {@code bg}.
     * Falls back to whichever of {@code #14171D} or {@code #F2F5FA} has higher contrast.
     */
    public static int ensureReadableTextColor(int text, int bg) {
        int opaqueBg = compositeOverDarkOrLight(bg, text);
        if (contrastRatio(text, opaqueBg) >= 4.5) {
            return text;
        }
        int darkText = 0xFF14171D;
        int lightText = 0xFFF2F5FA;
        return contrastRatio(darkText, opaqueBg) >= contrastRatio(lightText, opaqueBg) ? darkText : lightText;
    }

    private static int compositeOverDarkOrLight(int bg, int textHint) {
        int a = (bg >>> 24) & 0xFF;
        if (a == 255) return bg;
        int base = relativeLuminance(textHint) > 0.5 ? 0xFF121418 : 0xFFF3F5F9;
        float alpha = a / 255f;
        float inv = 1f - alpha;
        int r = Math.round(((bg >> 16) & 0xFF) * alpha + ((base >> 16) & 0xFF) * inv);
        int g = Math.round(((bg >> 8) & 0xFF) * alpha + ((base >> 8) & 0xFF) * inv);
        int b = Math.round((bg & 0xFF) * alpha + (base & 0xFF) * inv);
        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }

    /** Pure-framework helper to blend an accent color onto a surface at given alpha. */
    public static int withAlpha(int argb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        return Color.argb(a, (argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF);
    }
}

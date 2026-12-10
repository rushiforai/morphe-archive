/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

/**
 * Color math for the accent color: OKLab/OKLCH conversions, sRGB gamut mapping, WCAG contrast.
 *
 * <p>Every brand color is regenerated from the accent by following Zalo's own blue palette: the
 * accent takes the place of b55 (0068FF), lighter colors keep their position between b55 and white,
 * darker ones their position between black and b55, chroma scales with the accent's chroma and the
 * hue turns by the accent's hue offset. So b10..b100 keep the stock lightness/chroma curve, and
 * Zalo's other blues (1194FF links, 0085FF dark-mode primary, ...) land where they sit in the stock
 * palette.
 */
public final class AccentPalette {
    private AccentPalette() { }

    /** Zalo's b55, the anchor of the stock palette. */
    public static final int ZALO_BLUE = 0xFF0068FF;

    /** Stock ZDS light header gradient; Auto derives the end stop from the accent by this offset. */
    static final int ZALO_HEADER_START = 0xFF0085FF;
    static final int ZALO_HEADER_END = 0xFF00ADF4;

    private static final double[] ANCHOR = oklch(ZALO_BLUE);

    // ==================== palette ====================

    /** {@code original} (any alpha) moved from the stock palette onto the accent's palette. */
    public static int remap(int original, int accent) {
        double[] source = oklch(original);
        if (source[1] < 0.003) return original; // neutral grays are not brand colors
        double[] target = oklch(accent);
        double lightness;
        if (source[0] >= ANCHOR[0]) {
            lightness = 1 - (1 - source[0]) * (1 - target[0]) / (1 - ANCHOR[0]);
        } else {
            lightness = source[0] * target[0] / ANCHOR[0];
        }
        double chroma = source[1] * target[1] / ANCHOR[1];
        double hue = source[2] + (target[2] - ANCHOR[2]);
        return withAlpha(fromOklch(lightness, chroma, hue), original >>> 24);
    }

    /** "Auto" header end: the accent shifted like Zalo's 0085FF to 00ADF4 gradient. */
    public static int autoHeaderEnd(int accent) {
        double[] start = oklch(ZALO_HEADER_START);
        double[] end = oklch(ZALO_HEADER_END);
        double[] color = oklch(accent);
        double chroma = start[1] < 1e-4 ? color[1] : color[1] * end[1] / start[1];
        return fromOklch(clamp(color[0] + (end[0] - start[0])), chroma, color[2] + (end[2] - start[2]));
    }

    // ==================== contrast ====================

    /**
     * Minimum contrast for white content to stay white: WCAG's 3:1 for large text and UI graphics,
     * which is what sits on accent surfaces (header titles, icons, button labels). Zalo's own blue
     * keeps white content; only light accents switch to black.
     */
    static final double MIN_WHITE_CONTRAST = 3.0;

    /** White unless white falls below {@link #MIN_WHITE_CONTRAST} on {@code background}, then black. */
    public static int onColor(int background) {
        return contrast(0xFFFFFFFF, background) >= MIN_WHITE_CONTRAST ? 0xFFFFFFFF : 0xFF000000;
    }

    /** Like {@link #onColor}, judged on the worse of the two gradient stops. */
    public static int onGradient(int start, int end) {
        double white = Math.min(contrast(0xFFFFFFFF, start), contrast(0xFFFFFFFF, end));
        return white >= MIN_WHITE_CONTRAST ? 0xFFFFFFFF : 0xFF000000;
    }

    /** WCAG 2 contrast ratio of two opaque colors. */
    public static double contrast(int first, int second) {
        double a = luminance(first) + 0.05;
        double b = luminance(second) + 0.05;
        return a > b ? a / b : b / a;
    }

    private static double luminance(int color) {
        return 0.2126 * linear((color >> 16) & 0xFF) + 0.7152 * linear((color >> 8) & 0xFF) + 0.0722 * linear(color & 0xFF);
    }

    // ==================== OKLCH ====================

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int gamma(double linear) {
        double c = linear <= 0.0031308 ? 12.92 * linear : 1.055 * Math.pow(linear, 1 / 2.4) - 0.055;
        return (int) Math.round(Math.max(0, Math.min(1, c)) * 255);
    }

    /** {L, C, h (radians)} of an sRGB color (alpha ignored). */
    static double[] oklch(int color) {
        double r = linear((color >> 16) & 0xFF);
        double g = linear((color >> 8) & 0xFF);
        double b = linear(color & 0xFF);
        double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
        double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
        double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
        double lightness = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s;
        double a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s;
        double bb = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s;
        return new double[] { lightness, Math.hypot(a, bb), Math.atan2(bb, a) };
    }

    /** Linear sRGB of an OKLCH color; may be out of gamut. */
    private static double[] linearRgb(double lightness, double chroma, double hue) {
        double a = chroma * Math.cos(hue);
        double b = chroma * Math.sin(hue);
        double l = lightness + 0.3963377774 * a + 0.2158037573 * b;
        double m = lightness - 0.1055613458 * a - 0.0638541728 * b;
        double s = lightness - 0.0894841775 * a - 1.2914855480 * b;
        l = l * l * l;
        m = m * m * m;
        s = s * s * s;
        return new double[] {
            4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
        };
    }

    private static boolean inGamut(double[] rgb) {
        for (double channel : rgb) {
            if (channel < -1e-4 || channel > 1 + 1e-4) return false;
        }
        return true;
    }

    /** Opaque sRGB color; out-of-gamut colors keep lightness and hue and lose chroma. */
    static int fromOklch(double lightness, double chroma, double hue) {
        lightness = clamp(lightness);
        chroma = Math.max(0, chroma);
        double[] rgb = linearRgb(lightness, chroma, hue);
        if (!inGamut(rgb)) {
            double low = 0;
            double high = chroma;
            for (int step = 0; step < 24; step++) {
                double mid = (low + high) / 2;
                if (inGamut(linearRgb(lightness, mid, hue))) low = mid;
                else high = mid;
            }
            rgb = linearRgb(lightness, low, hue);
        }
        return 0xFF000000 | (gamma(rgb[0]) << 16) | (gamma(rgb[1]) << 8) | gamma(rgb[2]);
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0xFFFFFF);
    }
}

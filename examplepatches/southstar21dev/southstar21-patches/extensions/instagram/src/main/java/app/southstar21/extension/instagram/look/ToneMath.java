package app.southstar21.extension.instagram.look;

/** Color math for Look: OKLab, gamut clipping, WCAG contrast. Pure Java, no Android calls. */
final class ToneMath {
    private ToneMath() {
    }

    /** OKLab of an ARGB color, as {L, a, b}. */
    static double[] lab(int argb) {
        double r = lin(((argb >> 16) & 255) / 255.0);
        double g = lin(((argb >> 8) & 255) / 255.0);
        double b = lin((argb & 255) / 255.0);
        double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
        double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
        double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
        return new double[]{
                0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
                1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
                0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s};
    }

    /** OKLCH of an ARGB color, as {L, C, hue in degrees}. */
    static double[] lch(int argb) {
        double[] k = lab(argb);
        double c = Math.hypot(k[1], k[2]);
        double h = Math.toDegrees(Math.atan2(k[2], k[1]));
        if (h < 0) h += 360;
        return new double[]{k[0], c, h};
    }

    private static double lin(double c) {
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static double gamma(double c) {
        return c <= 0.0031308 ? 12.92 * c : 1.055 * Math.pow(c, 1 / 2.4) - 0.055;
    }

    /** Linear sRGB of an OKLab color. */
    private static void toLinear(double L, double a, double b, double[] out) {
        double l = L + 0.3963377774 * a + 0.2158037573 * b;
        double m = L - 0.1055613458 * a - 0.0638541728 * b;
        double s = L - 0.0894841775 * a - 1.2914855480 * b;
        l = l * l * l;
        m = m * m * m;
        s = s * s * s;
        out[0] = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s;
        out[1] = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s;
        out[2] = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s;
    }

    private static boolean inGamut(double[] rgb) {
        double e = 0.0005;
        return rgb[0] >= -e && rgb[0] <= 1 + e && rgb[1] >= -e && rgb[1] <= 1 + e && rgb[2] >= -e && rgb[2] <= 1 + e;
    }

    private static int pack(int alpha, double[] rgb) {
        int r = clampByte(gamma(Math.min(1, Math.max(0, rgb[0]))));
        int g = clampByte(gamma(Math.min(1, Math.max(0, rgb[1]))));
        int b = clampByte(gamma(Math.min(1, Math.max(0, rgb[2]))));
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    private static int clampByte(double v) {
        int i = (int) Math.round(v * 255);
        return i < 0 ? 0 : Math.min(i, 255);
    }

    /** An OKLCH color as ARGB; chroma is reduced until it fits in sRGB. */
    static int fromLch(double L, double C, double hueDeg, int alpha) {
        double[] rgb = new double[3];
        if (L <= 0) return alpha << 24;
        if (L >= 1) return (alpha << 24) | 0xFFFFFF;
        double h = Math.toRadians(hueDeg);
        double ca = Math.cos(h), sb = Math.sin(h);
        toLinear(L, C * ca, C * sb, rgb);
        if (!inGamut(rgb)) {
            double lo = 0, hi = C;
            for (int i = 0; i < 14; i++) {
                double mid = (lo + hi) / 2;
                toLinear(L, mid * ca, mid * sb, rgb);
                if (inGamut(rgb)) lo = mid;
                else hi = mid;
            }
            toLinear(L, lo * ca, lo * sb, rgb);
        }
        return pack(alpha, rgb);
    }

    /** An OKLab color as ARGB, chroma reduced to fit. */
    static int fromLab(double L, double a, double b, int alpha) {
        double c = Math.hypot(a, b);
        double h = Math.toDegrees(Math.atan2(b, a));
        if (h < 0) h += 360;
        return fromLch(L, c, h, alpha);
    }

    /** WCAG relative luminance. */
    static double luminance(int argb) {
        double r = lin(((argb >> 16) & 255) / 255.0);
        double g = lin(((argb >> 8) & 255) / 255.0);
        double b = lin((argb & 255) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    /** WCAG contrast of {@code fg} drawn on the opaque {@code bg}. */
    static double contrast(int fg, int bg) {
        int a = fg >>> 24;
        if (a < 255) fg = mix(bg, fg | 0xFF000000, a / 255.0);
        double l1 = luminance(fg), l2 = luminance(bg);
        double hi = Math.max(l1, l2), lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    /** sRGB mix of two colors, {@code t} of {@code b}. Alpha follows {@code a}. */
    static int mix(int a, int b, double t) {
        int out = a & 0xFF000000;
        for (int s = 16; s >= 0; s -= 8) {
            double x = (a >> s) & 255, y = (b >> s) & 255;
            int v = (int) Math.round(x + (y - x) * t);
            out |= Math.min(255, Math.max(0, v)) << s;
        }
        return out;
    }

    /**
     * {@code color} moved along lightness until it reaches {@code ratio} against {@code bg}: darker on a
     * light background, lighter on a dark one. On a mid background where that way can't reach the
     * ratio, the other way is tried. Hue and chroma stay.
     */
    static int nudge(int color, int bg, double ratio) {
        if (contrast(color, bg) >= ratio) return color;
        boolean darker = luminance(bg) > 0.4;
        int out = nudge(color, bg, ratio, darker);
        if (contrast(out, bg) >= ratio) return out;
        int other = nudge(color, bg, ratio, !darker);
        return contrast(other, bg) >= ratio ? other : out;
    }

    /** {@code color} moved along lightness one way until it reaches {@code ratio}, or as far as it goes. */
    private static int nudge(int color, int bg, double ratio, boolean darker) {
        double[] k = lch(color);
        int alpha = color >>> 24;
        double step = darker ? -0.005 : 0.005;
        double L = k[0];
        int out = color;
        for (int i = 0; i < 200; i++) {
            L += step;
            if (L <= 0 || L >= 1) break;
            out = fromLch(L, k[1], k[2], alpha);
            if (contrast(out, bg) >= ratio) return out;
        }
        return out;
    }

    /**
     * {@code color} moved along lightness to the nearest point that reaches {@code ratio} against
     * both {@code a} and {@code b} (a light and a dark background). Hue and chroma stay. When no
     * lightness reaches it on both, the one that comes closest.
     */
    static int nudgeBoth(int color, int a, int b, double ratio) {
        double worst = Math.min(contrast(color, a), contrast(color, b));
        if (worst >= ratio) return color;
        double[] k = lch(color);
        int alpha = color >>> 24;
        int best = color;
        for (int i = 1; i <= 200; i++) {
            for (int sign = -1; sign <= 1; sign += 2) {
                double L = k[0] + sign * i * 0.005;
                if (L <= 0 || L >= 1) continue;
                int out = fromLch(L, k[1], k[2], alpha);
                double m = Math.min(contrast(out, a), contrast(out, b));
                if (m >= ratio) return out;
                if (m > worst) {
                    worst = m;
                    best = out;
                }
            }
        }
        return best;
    }
}

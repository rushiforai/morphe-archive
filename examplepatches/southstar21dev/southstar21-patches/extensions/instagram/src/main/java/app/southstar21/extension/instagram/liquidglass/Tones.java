package app.southstar21.extension.instagram.liquidglass;

/**
 * Colors of one hue at any lightness, for making a Material palette from a single color. Works in
 * CIE LCh, where equal steps of lightness look equal, so words stay readable whatever the hue.
 */
final class Tones {
    private Tones() {
    }

    /** {@code color}'s lightness (0 to 100), chroma and hue (radians). */
    static double[] lch(int color) {
        double r = linear(color >> 16 & 0xFF), g = linear(color >> 8 & 0xFF), b = linear(color & 0xFF);
        double x = f((0.4124 * r + 0.3576 * g + 0.1805 * b) / 0.9505);
        double y = f(0.2126 * r + 0.7152 * g + 0.0722 * b);
        double z = f((0.0193 * r + 0.1192 * g + 0.9505 * b) / 1.089);
        double a = 500 * (x - y), bb = 200 * (y - z);
        return new double[]{116 * y - 16, Math.hypot(a, bb), Math.atan2(bb, a)};
    }

    /** The color of this hue and lightness, with as much of {@code chroma} as a screen can show. */
    static int tone(double lightness, double chroma, double hue) {
        if (lightness <= 0) return 0xFF000000;
        if (lightness >= 100) return 0xFFFFFFFF;
        double lo = 0, hi = chroma;
        if (fits(rgb(lightness, chroma, hue))) lo = chroma;
        else for (int i = 0; i < 12; i++) {
            double mid = (lo + hi) / 2;
            if (fits(rgb(lightness, mid, hue))) lo = mid;
            else hi = mid;
        }
        double[] c = rgb(lightness, lo, hue);
        return 0xFF000000 | channel(c[0]) << 16 | channel(c[1]) << 8 | channel(c[2]);
    }

    private static double[] rgb(double l, double c, double h) {
        double y = (l + 16) / 116, x = y + c * Math.cos(h) / 500, z = y - c * Math.sin(h) / 200;
        double xx = back(x) * 0.9505, yy = back(y), zz = back(z) * 1.089;
        return new double[]{3.2406 * xx - 1.5372 * yy - 0.4986 * zz, -0.9689 * xx + 1.8758 * yy + 0.0415 * zz,
                0.0557 * xx - 0.2040 * yy + 1.0570 * zz};
    }

    private static boolean fits(double[] c) {
        for (double v : c) if (v < -0.002 || v > 1.002) return false;
        return true;
    }

    private static int channel(double v) {
        v = Math.max(0, Math.min(1, v));
        v = v <= 0.0031308 ? 12.92 * v : 1.055 * Math.pow(v, 1 / 2.4) - 0.055;
        return (int) Math.round(v * 255);
    }

    private static double linear(int channel) {
        double v = channel / 255.0;
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    private static double f(double t) {
        return t > 216 / 24389.0 ? Math.cbrt(t) : (24389 / 27.0 * t + 16) / 116;
    }

    private static double back(double t) {
        double cube = t * t * t;
        return cube > 216 / 24389.0 ? cube : (116 * t - 16) / (24389 / 27.0);
    }
}

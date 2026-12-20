package dev.coloros17.gboard.extension.theme;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;

/**
 * Perceptual LCh / HCT-style chroma enhancement and Android Monet wallpaper accent resolver.
 * Ported in pure Java from COUI-Kit's HctColor.kt chroma convergence curve:
 * chroma' = 80 * (1 - exp(-3 * chroma / 80)), keeping hue faithful while making muted wallpaper
 * seeds pop vividly like ColorOS 17 accent controls and XiaoBu's Enter button.
 */
public final class HctColorUtil {
    public static final int COUI_BLUE_DARK = 0xFF1A8CFF;
    public static final int COUI_BLUE_LIGHT = 0xFF007AFF;
    public static final int ROSE_PINK = 0xFFFF2E93;
    public static final int EMERALD = 0xFF00B87C;
    public static final int AMBER = 0xFFFF8A00;

    private HctColorUtil() {
    }

    /**
     * Reads Android 12+ live Material You / Monet system wallpaper accent color.
     */
    public static int readSystemMonetAccent(Context context, boolean dark) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return dark ? COUI_BLUE_DARK : COUI_BLUE_LIGHT;
        }
        try {
            // system_accent1_400 in dark mode / 500 in light mode carries strong wallpaper chroma.
            int resId = dark
                    ? android.R.color.system_accent1_400
                    : android.R.color.system_accent1_500;
            return context.getResources().getColor(resId, context.getTheme()) | 0xFF000000;
        } catch (Throwable ignored) {
            return dark ? COUI_BLUE_DARK : COUI_BLUE_LIGHT;
        }
    }

    /**
     * Applies ColorOS 17's chroma convergence boost + target lightness calibration while preserving hue.
     */
    public static int enhanceColorOsAccent(int argb, boolean dark) {
        int r = Color.red(argb);
        int g = Color.green(argb);
        int b = Color.blue(argb);
        if (r == g && g == b) {
            // Neutral grayscale wallpaper: keep clean refined neutral accent.
            return dark ? 0xFFDADCE0 : 0xFF2B2D33;
        }

        double[] lab = rgbToLab(r, g, b);
        double l = lab[0];
        double a = lab[1];
        double bVal = lab[2];
        double chroma = Math.hypot(a, bVal);
        double hue = Math.atan2(bVal, a);

        // COUI-Kit HctColor smooth chroma convergence curve: boosts low/muted wallpaper chroma
        // vigorously while asymptotically approaching vivid ColorOS saturation.
        double boostedChroma = 84.0 * (1.0 - Math.exp(-3.0 * Math.max(chroma, 18.0) / 80.0));
        // Calibrate target lightness so Enter pops against dark translucent glass or milky light glass.
        double targetL = dark
                ? clamp(l * 0.35 + 58.0 * 0.65, 52.0, 66.0)
                : clamp(l * 0.35 + 50.0 * 0.65, 44.0, 58.0);

        return lchToClampedRgb(targetL, boostedChroma, hue);
    }

    /**
     * Returns high-contrast foreground color (pure white or deep charcoal) for icons/text on bgArgb.
     */
    public static int contrastForeground(int bgArgb) {
        double lum = relativeLuminance(bgArgb);
        // Slightly prefer crisp white on vibrant saturated ColorOS accents (e.g. pink/blue/green).
        return lum > 0.44 ? 0xE6000000 : 0xFFFFFFFF;
    }

    public static double relativeLuminance(int argb) {
        double r = srgbToLinear(Color.red(argb) / 255.0);
        double g = srgbToLinear(Color.green(argb) / 255.0);
        double b = srgbToLinear(Color.blue(argb) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    public static int darken(int argb, float factor) {
        int a = Color.alpha(argb);
        int r = Math.max(0, Math.min(255, Math.round(Color.red(argb) * (1f - factor))));
        int g = Math.max(0, Math.min(255, Math.round(Color.green(argb) * (1f - factor))));
        int b = Math.max(0, Math.min(255, Math.round(Color.blue(argb) * (1f - factor))));
        return Color.argb(a, r, g, b);
    }

    public static int lighten(int argb, float factor) {
        int a = Color.alpha(argb);
        int r = Math.min(255, Math.round(Color.red(argb) + (255 - Color.red(argb)) * factor));
        int g = Math.min(255, Math.round(Color.green(argb) + (255 - Color.green(argb)) * factor));
        int b = Math.min(255, Math.round(Color.blue(argb) + (255 - Color.blue(argb)) * factor));
        return Color.argb(a, r, g, b);
    }

    private static int lchToClampedRgb(double targetL, double targetChroma, double hue) {
        // Binary search maximum in-gamut chroma along the exact hue angle so hue never drifts.
        double lo = 0.0;
        double hi = targetChroma;
        int best = labToRgbIfInGamut(targetL, 0.0, 0.0);
        int full = labToRgbIfInGamut(targetL, targetChroma * Math.cos(hue), targetChroma * Math.sin(hue));
        if (full != 0) {
            return full;
        }
        for (int i = 0; i < 14; i++) {
            double mid = (lo + hi) * 0.5;
            int candidate = labToRgbIfInGamut(targetL, mid * Math.cos(hue), mid * Math.sin(hue));
            if (candidate != 0) {
                best = candidate;
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return best != 0 ? best : 0xFF1A8CFF;
    }

    private static double[] rgbToLab(int r, int g, int b) {
        double rl = srgbToLinear(r / 255.0);
        double gl = srgbToLinear(g / 255.0);
        double bl = srgbToLinear(b / 255.0);

        // sRGB to D65 XYZ
        double x = (rl * 0.4124564 + gl * 0.3575761 + bl * 0.1804375) / 0.95047;
        double y = (rl * 0.2126729 + gl * 0.7151522 + bl * 0.0721750);
        double z = (rl * 0.0193339 + gl * 0.1191920 + bl * 0.9503041) / 1.08883;

        double fx = labF(x);
        double fy = labF(y);
        double fz = labF(z);
        return new double[]{116.0 * fy - 16.0, 500.0 * (fx - fy), 200.0 * (fy - fz)};
    }

    private static int labToRgbIfInGamut(double l, double a, double bVal) {
        double fy = (l + 16.0) / 116.0;
        double fx = a / 500.0 + fy;
        double fz = fy - bVal / 200.0;

        double x = labFInv(fx) * 0.95047;
        double y = labFInv(fy);
        double z = labFInv(fz) * 1.08883;

        double rl = x * 3.2404542 + y * -1.5371385 + z * -0.4985314;
        double gl = x * -0.9692660 + y * 1.8760108 + z * 0.0415560;
        double bl = x * 0.0556434 + y * -0.2040259 + z * 1.0572252;

        if (rl < -0.002 || rl > 1.002 || gl < -0.002 || gl > 1.002 || bl < -0.002 || bl > 1.002) {
            return 0;
        }
        int r = (int) Math.round(clamp(linearToSrgb(clamp(rl, 0.0, 1.0)) * 255.0, 0.0, 255.0));
        int g = (int) Math.round(clamp(linearToSrgb(clamp(gl, 0.0, 1.0)) * 255.0, 0.0, 255.0));
        int b = (int) Math.round(clamp(linearToSrgb(clamp(bl, 0.0, 1.0)) * 255.0, 0.0, 255.0));
        return Color.argb(255, r, g, b);
    }

    private static double srgbToLinear(double c) {
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static double linearToSrgb(double c) {
        return c <= 0.0031308 ? c * 12.92 : 1.055 * Math.pow(c, 1.0 / 2.4) - 0.055;
    }

    private static double labF(double t) {
        return t > 0.008856 ? Math.cbrt(t) : (7.787 * t) + (16.0 / 116.0);
    }

    private static double labFInv(double t) {
        double t3 = t * t * t;
        return t3 > 0.008856 ? t3 : (t - 16.0 / 116.0) / 7.787;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}

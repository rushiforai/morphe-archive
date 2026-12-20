package app.bin0culars.extension.reddit;

import android.graphics.Color;

final class ThemeColorMath {

    private static final double XN = 0.95047;
    private static final double YN = 1.00000;
    private static final double ZN = 1.08883;
    private static final double LAB_EPSILON = 216.0 / 24389.0;
    private static final double LAB_KAPPA = 24389.0 / 27.0;
    private static final double LAB_DELTA = 6.0 / 29.0;

    private ThemeColorMath() {
    }

    static int blendARGB(int color1, int color2, float ratio) {
        final float inverseRatio = 1f - ratio;
        float a = Color.alpha(color1) * inverseRatio + Color.alpha(color2) * ratio;
        float r = Color.red(color1) * inverseRatio + Color.red(color2) * ratio;
        float g = Color.green(color1) * inverseRatio + Color.green(color2) * ratio;
        float b = Color.blue(color1) * inverseRatio + Color.blue(color2) * ratio;
        return Color.argb((int) a, (int) r, (int) g, (int) b);
    }

    static int setAlphaComponent(int color, int alpha) {
        if (alpha < 0 || alpha > 255) {
            throw new IllegalArgumentException("alpha must be between 0 and 255.");
        }
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    static double calculateLuminance(int color) {
        double r = srgbToLinear(Color.red(color));
        double g = srgbToLinear(Color.green(color));
        double b = srgbToLinear(Color.blue(color));
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    static double calculateContrast(int foreground, int background) {
        // Force background opaque; translucent inputs are rejected by AndroidX ColorUtils.
        background = setAlphaComponent(background, 255);
        if (Color.alpha(foreground) < 255) {
            foreground = compositeColors(foreground, background);
        }
        double luminance1 = calculateLuminance(foreground) + 0.05;
        double luminance2 = calculateLuminance(background) + 0.05;
        return Math.max(luminance1, luminance2) / Math.min(luminance1, luminance2);
    }

    static void colorToHSL(int color, float[] outHsl) {
        float rf = Color.red(color) / 255f;
        float gf = Color.green(color) / 255f;
        float bf = Color.blue(color) / 255f;

        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float deltaMaxMin = max - min;

        float h;
        float s;
        float l = (max + min) / 2f;

        if (max == min) {
            h = 0f;
            s = 0f;
        } else {
            if (max == rf) {
                h = ((gf - bf) / deltaMaxMin) % 6f;
            } else if (max == gf) {
                h = ((bf - rf) / deltaMaxMin) + 2f;
            } else {
                h = ((rf - gf) / deltaMaxMin) + 4f;
            }
            s = deltaMaxMin / (1f - Math.abs(2f * l - 1f));
        }

        h = (h * 60f) % 360f;
        if (h < 0f) {
            h += 360f;
        }

        outHsl[0] = constrain(h, 0f, 360f);
        outHsl[1] = constrain(s, 0f, 1f);
        outHsl[2] = constrain(l, 0f, 1f);
    }

    static int HSLToColor(float[] hsl) {
        float h = hsl[0];
        float s = hsl[1];
        float l = hsl[2];

        float c = (1f - Math.abs(2f * l - 1f)) * s;
        float m = l - 0.5f * c;
        float x = c * (1f - Math.abs((h / 60f % 2f) - 1f));

        int hueSegment = (int) h / 60;
        int r = 0;
        int g = 0;
        int b = 0;

        switch (hueSegment) {
            case 0:
                r = Math.round(255 * (c + m));
                g = Math.round(255 * (x + m));
                b = Math.round(255 * m);
                break;
            case 1:
                r = Math.round(255 * (x + m));
                g = Math.round(255 * (c + m));
                b = Math.round(255 * m);
                break;
            case 2:
                r = Math.round(255 * m);
                g = Math.round(255 * (c + m));
                b = Math.round(255 * (x + m));
                break;
            case 3:
                r = Math.round(255 * m);
                g = Math.round(255 * (x + m));
                b = Math.round(255 * (c + m));
                break;
            case 4:
                r = Math.round(255 * (x + m));
                g = Math.round(255 * m);
                b = Math.round(255 * (c + m));
                break;
            case 5:
            case 6:
                r = Math.round(255 * (c + m));
                g = Math.round(255 * m);
                b = Math.round(255 * (x + m));
                break;
            default:
                break;
        }

        return Color.rgb(constrain(r, 0, 255), constrain(g, 0, 255), constrain(b, 0, 255));
    }

    static double[] toLab(int argb) {
        double r = srgbToLinear(Color.red(argb));
        double g = srgbToLinear(Color.green(argb));
        double b = srgbToLinear(Color.blue(argb));

        double x = (0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / XN;
        double y = (0.2126729 * r + 0.7151522 * g + 0.0721750 * b) / YN;
        double z = (0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / ZN;

        double fx = labForward(x);
        double fy = labForward(y);
        double fz = labForward(z);

        return new double[]{
            116.0 * fy - 16.0,
            500.0 * (fx - fy),
            200.0 * (fy - fz)
        };
    }

    static int fromLab(double l, double a, double b) {
        double fy = (l + 16.0) / 116.0;
        double fx = a / 500.0 + fy;
        double fz = fy - b / 200.0;

        double x = XN * labInverse(fx);
        double y = YN * labInverse(fy);
        double z = ZN * labInverse(fz);

        double r = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z;
        double g = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z;
        double bChan = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z;

        return 0xFF000000
            | (linearToSrgb(r) << 16)
            | (linearToSrgb(g) << 8)
            | linearToSrgb(bChan);
    }

    private static float constrain(float amount, float low, float high) {
        return amount < low ? low : Math.min(amount, high);
    }

    private static int constrain(int amount, int low, int high) {
        return amount < low ? low : Math.min(amount, high);
    }

    private static int compositeColors(int foreground, int background) {
        int bgAlpha = Color.alpha(background);
        int fgAlpha = Color.alpha(foreground);
        int a = 255 - (((255 - bgAlpha) * (255 - fgAlpha)) / 255);
        int r = compositeComponent(Color.red(foreground), fgAlpha, Color.red(background), bgAlpha, a);
        int g = compositeComponent(Color.green(foreground), fgAlpha, Color.green(background), bgAlpha, a);
        int b = compositeComponent(Color.blue(foreground), fgAlpha, Color.blue(background), bgAlpha, a);
        return Color.argb(a, r, g, b);
    }

    private static int compositeComponent(int fgC, int fgA, int bgC, int bgA, int a) {
        if (a == 0) {
            return 0;
        }
        return ((255 * fgC * fgA) + (bgC * bgA * (255 - fgA))) / (a * 255);
    }

    private static double srgbToLinear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int linearToSrgb(double linear) {
        if (linear <= 0.0) {
            return 0;
        }
        if (linear >= 1.0) {
            return 255;
        }
        double srgb = linear <= 0.0031308
            ? 12.92 * linear
            : 1.055 * Math.pow(linear, 1.0 / 2.4) - 0.055;
        int quantized = (int) Math.round(srgb * 255.0);
        return Math.max(0, Math.min(255, quantized));
    }

    private static double labForward(double t) {
        return t > LAB_EPSILON ? Math.cbrt(t) : (LAB_KAPPA * t + 16.0) / 116.0;
    }

    private static double labInverse(double t) {
        return t > LAB_DELTA
            ? t * t * t
            : 3.0 * LAB_DELTA * LAB_DELTA * (t - 4.0 / 29.0);
    }
}

package app.artur9010.extension.glovo;

/**
 * Turns Glovo's design-system colours into a dark palette.
 *
 * <p>Glovo's Compose design system describes around 600 semantic colour tokens. Each one is a getter
 * that returns a packed 64-bit {@code androidx.compose.ui.graphics.Color}. The "Dark mode" patch
 * routes every such getter through {@link #of(long)}, so the tokens themselves become the choke
 * point instead of hundreds of call sites.
 *
 * <p>The transform is value-based rather than name-based, because R8 renames every token method on
 * every release. It deliberately keeps three properties:
 *
 * <ul>
 *   <li>Neutral colours (surfaces, text, borders, greys) have their lightness inverted, so white
 *       surfaces become near-black and black text becomes near-white.
 *   <li>Chromatic colours (brand green, purple, yellow, red) keep their hue and saturation and are
 *       only lifted off the floor, so a green button stays green and its now-dark label keeps a
 *       readable contrast ratio.
 *   <li>Translucent colours are left alone. They are dividers, scrims, ripples and shadows: a white
 *       10% divider is exactly what a dark theme wants, and inverting it would produce a black
 *       stripe on a black surface.
 * </ul>
 *
 * <p>All maths happens in Oklab, so lightness inversion is perceptual and does not wash out hues.
 */
public final class DarkColors {

    /** Surface colour used for pure white. Matches the window background set by the patch. */
    private static final int SURFACE_DARK = 0xFF121212;

    /** Text colour used for pure black. */
    private static final int TEXT_DARK = 0xFFF2F2F3;

    /**
     * Oklab chroma below which a colour counts as neutral. Greys, whites and near-greys sit well
     * under this; every brand colour sits well above it.
     */
    private static final double NEUTRAL_CHROMA = 0.045;

    /** Dark end of the inverted neutral ramp, i.e. the lightness of a dark surface. */
    private static final double NEUTRAL_MIN_L = 0.18;

    /** Light end of the inverted neutral ramp, i.e. the lightness of light text. */
    private static final double NEUTRAL_MAX_L = 0.96;

    /** Minimum lightness for chromatic colours so they stay visible on a dark surface. */
    private static final double ACCENT_MIN_L = 0.52;

    /**
     * Chromatic lightness at or above which a colour is treated as a surface and inverted instead of
     * being kept. Light brand tints are backgrounds in this design system.
     */
    private static final double ACCENT_SURFACE_L = 0.78;

    /**
     * Chroma kept when a light brand surface is inverted. The Glovo yellow is a page background, so
     * inverting its lightness alone would leave a muddy brown; flattening most of the chroma turns
     * it into the warm near-black a dark theme wants.
     */
    private static final double SURFACE_CHROMA_KEPT = 0.15;

    private DarkColors() {
    }

    /**
     * Converts one design-system colour to its dark-theme counterpart.
     *
     * <p>Compose packs sRGB colours as {@code ARGB << 32} with a zero low word. Any colour with a
     * non-zero low word uses a wide-gamut colour space with half-float channels; those are returned
     * unchanged, as is anything this transform cannot safely reason about.
     *
     * @param color packed Compose colour.
     * @return packed Compose colour.
     */
    public static long of(long color) {
        // Wide-gamut and unknown encodings are not sRGB: leave them untouched.
        if ((color & 0xFFFFFFFFL) != 0L) {
            return color;
        }

        int argb = (int) (color >>> 32);
        int alpha = argb >>> 24;

        // Translucent tokens are overlays (dividers, scrims, ripples, shadows) and already read
        // correctly on a dark background.
        if (alpha != 0xFF) {
            return color;
        }

        if (argb == 0xFFFFFFFF) {
            return pack(SURFACE_DARK);
        }
        if (argb == 0xFF000000) {
            return pack(TEXT_DARK);
        }

        double r = srgbToLinear(((argb >> 16) & 0xFF) / 255.0);
        double g = srgbToLinear(((argb >> 8) & 0xFF) / 255.0);
        double b = srgbToLinear((argb & 0xFF) / 255.0);

        double l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b;
        double m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b;
        double s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b;

        // Signed cube roots keep negative out-of-gamut components usable.
        double l3 = Math.cbrt(l);
        double m3 = Math.cbrt(m);
        double s3 = Math.cbrt(s);

        double lightness = 0.2104542553 * l3 + 0.7936177850 * m3 - 0.0040720468 * s3;
        double da = 1.9779984951 * l3 - 2.4285922050 * m3 + 0.4505937099 * s3;
        double db = 0.0259040371 * l3 + 0.7827717662 * m3 - 0.8086757660 * s3;

        double chroma = Math.sqrt(da * da + db * db);

        boolean neutral = chroma < NEUTRAL_CHROMA;
        boolean lightSurface = !neutral && lightness >= ACCENT_SURFACE_L;

        if (neutral) {
            // Surfaces, text and borders: invert the lightness across a compressed ramp so the
            // extremes land on the dark surface and light text instead of pure black and pure white.
            lightness = NEUTRAL_MIN_L + (1.0 - lightness) * (NEUTRAL_MAX_L - NEUTRAL_MIN_L);
        } else if (lightSurface) {
            // Light brand tints (the yellow page background and similar) are surfaces, not accents:
            // flatten them into a near-black with a hint of the original hue. Keeping the lightness
            // ramp here would leave a bright or muddy brown page behind light text.
            lightness = NEUTRAL_MIN_L;
            da *= SURFACE_CHROMA_KEPT;
            db *= SURFACE_CHROMA_KEPT;
        } else {
            // Mid-tone brand colours (buttons, highlights): keep hue and chroma, only move the
            // colour into a band that reads on dark. Their labels invert to dark, which is exactly
            // how a light accent button is built in a dark theme.
            if (lightness < ACCENT_MIN_L) {
                lightness = ACCENT_MIN_L;
            }
        }

        int out = oklabToArgb(lightness, da, db);
        if (out == 0) {
            // Out of gamut even after desaturation; keep the original rather than draw garbage.
            return color;
        }
        return pack(out);
    }

    private static long pack(int argb) {
        return ((long) argb) << 32;
    }

    /**
     * Converts Oklab back to sRGB, reducing chroma until the colour fits the sRGB gamut.
     *
     * @return opaque ARGB, or 0 when no in-gamut colour could be produced.
     */
    private static int oklabToArgb(double lightness, double da, double db) {
        double scale = 1.0;
        double[] rgb = toLinearRgb(lightness, da, db);
        for (int i = 0; i < 24 && !inGamut(rgb); i++) {
            scale *= 0.9;
            rgb = toLinearRgb(lightness, da * scale, db * scale);
        }
        if (!inGamut(rgb)) {
            return 0;
        }

        int r = (int) Math.round(linearToSrgb(rgb[0]) * 255.0);
        int g = (int) Math.round(linearToSrgb(rgb[1]) * 255.0);
        int b = (int) Math.round(linearToSrgb(rgb[2]) * 255.0);

        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static double[] toLinearRgb(double lightness, double da, double db) {
        double l3 = lightness + 0.3963377774 * da + 0.2158037573 * db;
        double m3 = lightness - 0.1055613458 * da - 0.0638541728 * db;
        double s3 = lightness - 0.0894841775 * da - 1.2914855480 * db;

        double l = l3 * l3 * l3;
        double m = m3 * m3 * m3;
        double s = s3 * s3 * s3;

        return new double[]{
                4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
                -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
                -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
        };
    }

    private static boolean inGamut(double[] rgb) {
        for (double channel : rgb) {
            if (channel < -1.0e-4 || channel > 1.0 + 1.0e-4) {
                return false;
            }
        }
        return true;
    }

    private static double srgbToLinear(double channel) {
        return channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    private static double linearToSrgb(double channel) {
        if (channel <= 0.0031308) {
            return channel * 12.92;
        }
        double value = 1.055 * Math.pow(channel, 1.0 / 2.4) - 0.055;
        if (value < 0.0) {
            return 0.0;
        }
        return value > 1.0 ? 1.0 : value;
    }
}

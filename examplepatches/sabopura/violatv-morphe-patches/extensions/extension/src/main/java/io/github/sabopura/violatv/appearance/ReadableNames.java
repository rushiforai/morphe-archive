package io.github.sabopura.violatv.appearance;

import java.util.LinkedHashMap;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature interface.readable_names. Chatters pick their name's colour, and a dark blue reads poorly on a dark chat.
 * Twitch's chat line builder asks one method for a name's colour on the chat's background (0 when the line goes over
 * the video). While the switch and the Nocturne look are on, a colour that stands out from that background by less
 * than 4.5 to 1 keeps its hue and moves only its lightness (OKLCH) until it does: lighter on a dark background,
 * darker on a light one, its chroma held to 0.17 so it does not glare. Colours that already read well stay. With
 * Stream Tint on, that background is the lightest (by day the darkest) its tint and glow can make it.
 */
public final class ReadableNames {
    private static final int FEATURE = Features.INTERFACE_READABLE_NAMES;
    /** The least contrast a name keeps, and the aim a little above it so rounding to whole channels keeps it. */
    static final double LEAST = 4.5;
    private static final double AIM = 4.55;
    static final double MOST_CHROMA = 0.17;
    /** Names come from chatters: the colours worked out are kept for at most this many pairs of colour and background. */
    static final int KEPT = 256;
    private static final Map<Long, Integer> MADE = new LinkedHashMap<Long, Integer>(KEPT, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Integer> eldest) {
            return size() > KEPT;
        }
    };

    private ReadableNames() {
    }

    /** Hook (ReplaceReturn of the chat line builder's name colour, with the background it is for): the colour to draw. */
    public static int color(int color, int background) {
        try {
            if (background == 0 || !on()) return color;
            // With Stream Tint on, the name must read on the lightest its tint and glow can show there too.
            int under = StreamTint.under(background);
            long pair = (long) color << 32 | under & 0xFFFFFFFFL;
            synchronized (MADE) {
                Integer made = MADE.get(pair);
                if (made != null) return made;
            }
            int readable = readable(color, under);
            synchronized (MADE) {
                MADE.put(pair, readable);
            }
            return readable;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return color;
        }
    }

    /**
     * [color] as it reads on the opaque [background]: itself when it stands out by 4.5 to 1, else its hue at the
     * lightness that does (its alpha kept). The settings' preview shows its names through this too.
     */
    public static int readable(int color, int background) {
        int opaque = color | 0xFF000000;
        if (contrast(opaque, background) >= LEAST) return color;
        double[] lab = oklab(opaque);
        double chroma = Math.min(Math.hypot(lab[1], lab[2]), MOST_CHROMA);
        double hue = Math.atan2(lab[2], lab[1]);
        boolean lighter = contrast(0xFFFFFFFF, background) >= contrast(0xFF000000, background);
        double from = lab[0];
        double to = lighter ? 1 : 0;
        // The contrast grows as the lightness moves toward [to]: halve the distance to the least lightness that reads.
        for (int step = 0; step < 24; step++) {
            double middle = (from + to) / 2;
            if (contrast(srgb(middle, chroma, hue), background) >= AIM) to = middle;
            else from = middle;
        }
        return color & 0xFF000000 | srgb(to, chroma, hue) & 0xFFFFFF;
    }

    /** The WCAG contrast of two opaque colours. */
    static double contrast(int one, int other) {
        double a = luminance(one);
        double b = luminance(other);
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }

    static double luminance(int color) {
        return 0.2126 * linear(color >> 16 & 0xFF) + 0.7152 * linear(color >> 8 & 0xFF) + 0.0722 * linear(color & 0xFF);
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** OKLab's lightness, a and b of [color]. */
    static double[] oklab(int color) {
        double r = linear(color >> 16 & 0xFF);
        double g = linear(color >> 8 & 0xFF);
        double b = linear(color & 0xFF);
        double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
        double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
        double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
        return new double[] {
            0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
            1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s,
        };
    }

    /**
     * The opaque sRGB colour of OKLCH ([lightness], [chroma], [hue] in radians): where that lies outside sRGB, the
     * same lightness and hue with the most chroma that fits.
     */
    static int srgb(double lightness, double chroma, double hue) {
        double low = 0;
        double high = chroma;
        double[] fits = linearRgb(lightness, 0, hue);
        if (inGamut(linearRgb(lightness, chroma, hue))) {
            fits = linearRgb(lightness, chroma, hue);
        } else {
            for (int step = 0; step < 16; step++) {
                double middle = (low + high) / 2;
                double[] rgb = linearRgb(lightness, middle, hue);
                if (inGamut(rgb)) {
                    low = middle;
                    fits = rgb;
                } else {
                    high = middle;
                }
            }
        }
        return 0xFF000000 | channel(fits[0]) << 16 | channel(fits[1]) << 8 | channel(fits[2]);
    }

    private static double[] linearRgb(double lightness, double chroma, double hue) {
        double a = chroma * Math.cos(hue);
        double b = chroma * Math.sin(hue);
        double l = Math.pow(lightness + 0.3963377774 * a + 0.2158037573 * b, 3);
        double m = Math.pow(lightness - 0.1055613458 * a - 0.0638541728 * b, 3);
        double s = Math.pow(lightness - 0.0894841775 * a - 1.2914855480 * b, 3);
        return new double[] {
            4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
        };
    }

    private static boolean inGamut(double[] rgb) {
        for (double c : rgb) if (c < -1e-9 || c > 1 + 1e-9) return false;
        return true;
    }

    /** An 8-bit sRGB channel of a linear value, clamped to 0..1. */
    private static int channel(double linear) {
        double c = Math.max(0, Math.min(1, linear));
        double encoded = c <= 0.0031308 ? 12.92 * c : 1.055 * Math.pow(c, 1 / 2.4) - 0.055;
        return (int) Math.round(encoded * 255);
    }

    /** Whether names are made readable now: this switch, and the Nocturne look whose part it is. */
    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE) && Nocturne.on();
    }
}

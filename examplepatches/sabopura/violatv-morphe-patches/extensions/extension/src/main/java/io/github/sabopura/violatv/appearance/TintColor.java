package io.github.sabopura.violatv.appearance;

/**
 * Stream Tint's colours, worked out in OKLab (with ReadableNames' conversions): the stream's main colour from a few
 * of its pixels, and the screen's colours tinted with its hue at the lightness they had, so text reads as before.
 * A stream colour is OKLab's a and b; {0, 0} is a grey stream, which tints nothing.
 */
final class TintColor {
    /** The roles a colour of the screen plays: the screen itself, a surface above it, the accent's fill, a line (no text on it). */
    static final int SCREEN = 0;
    static final int SURFACE = 1;
    static final int ACCENT = 2;
    static final int LINE = 3;
    /** The chroma each role takes on at full strength (the accent: the stream's own, up to 0.13), and by day the share of it. */
    static final double SCREEN_CHROMA = 0.05;
    static final double SURFACE_CHROMA = 0.055;
    static final double ACCENT_CHROMA = 0.13;
    static final double DAY = 0.45;
    /** The glow under the video at night: OKLCH lightness 0.33, the stream's chroma up to 0.11, 0.6 of the strength opaque. */
    static final double GLOW_LIGHTNESS = 0.33;
    static final double GLOW_CHROMA = 0.11;
    static final double GLOW_OPACITY = 0.6;
    /** A stream whose pixels average less chroma than this is grey; a new colour nearer than [CHANGE] to the last is the same. */
    static final double GREY = 0.03;
    static final double CHANGE = 0.05;
    /** Pixels darker or lighter than these tell nothing of the stream's colour; a frame of almost only them is unreadable. */
    static final double DARKEST = 0.12;
    static final double LIGHTEST = 0.97;
    /** Pixels with less chroma than this have no hue to count. */
    static final double HUELESS = 0.02;
    static final int BINS = 36;
    /** Text keeps 4.5 to 1 against what it lies on, or the contrast it had where it had less. */
    static final double LEAST = 4.5;
    private static final double[] NONE = {0, 0};

    private TintColor() {
    }

    /**
     * The main colour of [pixels] (opaque ARGB): the hue most of their chroma lies in (10° wide, with the hues either
     * side), as the mean a and b of the pixels there. {0, 0} for a grey picture; null for one with almost nothing
     * between black and white (a black frame, a protected video, a loading screen), which tells nothing.
     */
    static double[] dominant(int[] pixels) {
        double[] weight = new double[BINS];
        double[] sumA = new double[BINS];
        double[] sumB = new double[BINS];
        int[] count = new int[BINS];
        int read = 0;
        double chroma = 0;
        for (int pixel : pixels) {
            double[] lab = ReadableNames.oklab(pixel);
            if (lab[0] < DARKEST || lab[0] > LIGHTEST) continue;
            read++;
            double c = Math.hypot(lab[1], lab[2]);
            chroma += c;
            if (c < HUELESS) continue;
            int bin = bin(Math.atan2(lab[2], lab[1]));
            weight[bin] += c;
            sumA[bin] += lab[1];
            sumB[bin] += lab[2];
            count[bin]++;
        }
        if (read == 0 || read * 8 < pixels.length) return null;
        if (chroma / read < GREY) return NONE.clone();
        int peak = 0;
        double most = -1;
        for (int bin = 0; bin < BINS; bin++) {
            double around = weight[(bin + BINS - 1) % BINS] + weight[bin] + weight[(bin + 1) % BINS];
            if (around > most) {
                most = around;
                peak = bin;
            }
        }
        double a = 0, b = 0;
        int n = 0;
        for (int side = -1; side <= 1; side++) {
            int bin = (peak + side + BINS) % BINS;
            a += sumA[bin];
            b += sumB[bin];
            n += count[bin];
        }
        return new double[] {a / n, b / n};
    }

    /** The bin of hue [radians] (-π to π). */
    static int bin(double radians) {
        int bin = (int) Math.floor((radians + Math.PI) / (2 * Math.PI) * BINS);
        return Math.min(BINS - 1, Math.max(0, bin));
    }

    /** Whether [next] is a new colour after [last]: grey after a colour or the other way, or further than [CHANGE]. */
    static boolean differs(double[] last, double[] next) {
        if (last == null) return true;
        boolean wasGrey = grey(last);
        if (wasGrey || grey(next)) return wasGrey != grey(next);
        return Math.hypot(next[0] - last[0], next[1] - last[1]) > CHANGE;
    }

    static boolean grey(double[] stream) {
        return Math.hypot(stream[0], stream[1]) < GREY;
    }

    /**
     * [base] (ARGB, its alpha kept) tinted for [role] with the hue of [stream] at [strength] (0 to 1): base mixed in
     * OKLab with the same lightness at the role's chroma and the stream's hue. A grey stream leaves it as it is.
     */
    static int tint(int base, int role, double[] stream, double strength, boolean night) {
        double streamChroma = Math.hypot(stream[0], stream[1]);
        if (strength <= 0 || grey(stream)) return base;
        double hue = Math.atan2(stream[1], stream[0]);
        double[] lab = ReadableNames.oklab(base);
        double chroma = role == ACCENT ? Math.min(streamChroma, ACCENT_CHROMA) : role == SCREEN ? SCREEN_CHROMA : SURFACE_CHROMA;
        if (!night && role != ACCENT) chroma *= DAY;
        // The tinted colour as sRGB can show it (a light or dark colour holds less chroma).
        double[] target = ReadableNames.oklab(ReadableNames.srgb(lab[0], chroma, hue));
        return base & 0xFF000000 | lab(lerp(lab, target, strength)) & 0xFFFFFF;
    }

    /** The glow under the video: OKLCH (0.33, the stream's chroma up to 0.11, its hue), opaque. */
    static int glow(double[] stream) {
        return ReadableNames.srgb(GLOW_LIGHTNESS, Math.min(Math.hypot(stream[0], stream[1]), GLOW_CHROMA), Math.atan2(stream[1], stream[0]));
    }

    /** How opaque the glow is at its brightest, at [strength]: only at night, and not for a grey stream. */
    static double glowOpacity(double[] stream, double strength, boolean night) {
        return night && !grey(stream) ? GLOW_OPACITY * strength : 0;
    }

    /** [from] moved toward [to] by [amount] (0 to 1) in OKLab, their alphas too. */
    static int mix(int from, int to, double amount) {
        if (amount <= 0 || from == to) return from;
        if (amount >= 1) return to;
        int alpha = (int) Math.round((from >>> 24) + ((to >>> 24) - (from >>> 24)) * amount);
        return alpha << 24 | lab(lerp(ReadableNames.oklab(from), ReadableNames.oklab(to), amount)) & 0xFFFFFF;
    }

    /** [top] at [opacity] over the opaque [under], channel by channel. */
    static int over(int top, double opacity, int under) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = under >>> shift & 0xFF, b = top >>> shift & 0xFF;
            out |= (int) Math.round(a + (b - a) * opacity) << shift;
        }
        return out;
    }

    /** [color] as it shows over the opaque [under]: itself when opaque, else blended by its own alpha. */
    static int seen(int color, int under) {
        int alpha = color >>> 24;
        return alpha == 0xFF ? color : over(color, alpha / 255.0, under | 0xFF000000);
    }

    /**
     * The most of [strength] [role]'s tint can take on [base] (shown over the screen's [under] where it is not opaque)
     * while every one of [texts] reads on it as it must (see [reads]): all of it, or less where the tinted colour
     * would weaken them.
     */
    static double safe(int base, int role, double[] stream, double strength, boolean night, int[] texts, int under) {
        int seen = seen(base, under);
        if (reads(texts, seen, seen(tint(base, role, stream, strength, night), under))) return strength;
        double low = 0, high = strength;
        for (int step = 0; step < 12; step++) {
            double middle = (low + high) / 2;
            if (reads(texts, seen, seen(tint(base, role, stream, middle, night), under))) low = middle;
            else high = middle;
        }
        return low;
    }

    /**
     * Of the colours the opaque [background] can show under the tint and its glow at [strength], whatever the
     * stream's hue, the one a name (light on a dark background, dark on a light one) stands out from least: what a
     * name made readable on [background] must read on.
     */
    static int weakest(int background, double strength) {
        int opaque = background | 0xFF000000;
        boolean dark = ReadableNames.contrast(0xFFFFFFFF, opaque) >= ReadableNames.contrast(0xFF000000, opaque);
        int weakest = opaque;
        for (int bin = 0; bin < BINS * 2; bin++) {
            double hue = Math.PI * bin / BINS;
            // The glow's chroma follows the stream's, from barely coloured to its most.
            for (double chroma : new double[] {GREY, (GREY + GLOW_CHROMA) / 2, GLOW_CHROMA}) {
                double[] stream = {chroma * Math.cos(hue), chroma * Math.sin(hue)};
                weakest = weaker(weakest, opaque, stream, strength, dark);
            }
        }
        return weakest;
    }

    /** [weakest], or a colour [background] shows under [stream]'s tint or glow that a name stands out from less. */
    private static int weaker(int weakest, int background, double[] stream, double strength, boolean dark) {
        for (int role = SCREEN; role <= SURFACE; role++) {
            int tinted = tint(background, role, stream, strength, dark);
            int glowing = over(glow(stream), glowOpacity(stream, strength, dark), tinted);
            for (int shown : new int[] {tinted, glowing}) {
                double now = ReadableNames.luminance(shown);
                double was = ReadableNames.luminance(weakest);
                if (dark ? now > was : now < was) weakest = shown;
            }
        }
        return weakest;
    }

    /**
     * The most of [opacity] the [glow] can take over each of [surfaces] (tinted) while [texts] read there as they must
     * on the surface's own [bases].
     */
    static double safeGlow(int glow, double opacity, int[] bases, int[] surfaces, int[] texts) {
        double low = 0, high = opacity;
        if (glowReads(glow, opacity, bases, surfaces, texts)) return opacity;
        for (int step = 0; step < 12; step++) {
            double middle = (low + high) / 2;
            if (glowReads(glow, middle, bases, surfaces, texts)) low = middle;
            else high = middle;
        }
        return low;
    }

    private static boolean glowReads(int glow, double opacity, int[] bases, int[] surfaces, int[] texts) {
        for (int i = 0; i < surfaces.length; i++) {
            if (!reads(texts, bases[i], over(glow, opacity, surfaces[i] | 0xFF000000))) return false;
        }
        return true;
    }

    /** Whether each of [texts] stands out from [tinted] by 4.5 to 1, or by as much as from [base] where that was less. */
    static boolean reads(int[] texts, int base, int tinted) {
        for (int text : texts) {
            double need = Math.min(LEAST, ReadableNames.contrast(text | 0xFF000000, base | 0xFF000000));
            if (ReadableNames.contrast(text | 0xFF000000, tinted | 0xFF000000) < need - 1e-9) return false;
        }
        return true;
    }

    /** Near-linear, easing in and out a little: 60% linear, 40% smoothstep. */
    static double ease(double t) {
        double clamped = Math.max(0, Math.min(1, t));
        return 0.6 * clamped + 0.4 * clamped * clamped * (3 - 2 * clamped);
    }

    private static double[] lerp(double[] from, double[] to, double amount) {
        return new double[] {
            from[0] + (to[0] - from[0]) * amount,
            from[1] + (to[1] - from[1]) * amount,
            from[2] + (to[2] - from[2]) * amount,
        };
    }

    /** The opaque sRGB colour of OKLab [lab] (fitted into sRGB at its lightness and hue). */
    private static int lab(double[] lab) {
        return ReadableNames.srgb(lab[0], Math.hypot(lab[1], lab[2]), Math.atan2(lab[2], lab[1]));
    }
}

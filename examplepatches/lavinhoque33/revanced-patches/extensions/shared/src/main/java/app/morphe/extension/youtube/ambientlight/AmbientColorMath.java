/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6108
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10 (adapted port, without the Shorts colors).
 */

package app.morphe.extension.youtube.ambientlight;

import androidx.annotation.Nullable;

/**
 * Color work of {@link PageAmbientColors}, on ARGB ints.
 * It does not call {@link android.graphics.Color}, so it is fast for every pixel and can be
 * tested on the JVM.
 */
final class AmbientColorMath {
    private AmbientColorMath() {
    }

    private static final int HUE_BINS = 24;
    /** A pixel this close to the glow as it was drawn shows the glow, and not an image. */
    private static final int PAGE_GLOW_DISTANCE = 48;
    /** A pixel this close to a custom foreground color (or its blend onto the glow) is UI text or a button. */
    private static final int PAGE_FOREGROUND_DISTANCE = 36;
    /** Pixels darker than this are mostly the glow itself, which would keep its old color. */
    private static final int PAGE_MIN_VALUE = 72;
    /** Pixels less saturated than this percentage are not counted. */
    private static final int PAGE_MIN_SATURATION_PERCENT = 18;

    static int distance(int first, int second) {
        return Math.abs(((first >>> 16) & 0xFF) - ((second >>> 16) & 0xFF))
                + Math.abs(((first >>> 8) & 0xFF) - ((second >>> 8) & 0xFF))
                + Math.abs((first & 0xFF) - (second & 0xFF));
    }

    static int mix(int from, int to, float fraction) {
        if (fraction >= 1f) return to;
        if (fraction <= 0f) return from;
        return (mixChannel(from >>> 24, to >>> 24, fraction) << 24)
                | (mixChannel(from >>> 16, to >>> 16, fraction) << 16)
                | (mixChannel(from >>> 8, to >>> 8, fraction) << 8)
                | mixChannel(from, to, fraction);
    }

    private static int mixChannel(int from, int to, float fraction) {
        from &= 0xFF;
        return Math.round(from + ((to & 0xFF) - from) * fraction);
    }

    /** The color with its alpha scaled by the alpha given. */
    static int withAlpha(int color, int alpha) {
        alpha = clampByte(alpha) * (color >>> 24) / 255;
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static int clampByte(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static int max(int r, int g, int b) {
        return Math.max(r, Math.max(g, b));
    }

    private static int min(int r, int g, int b) {
        return Math.min(r, Math.min(g, b));
    }

    private static float saturation(int r, int g, int b) {
        final int max = max(r, g, b);
        return max == 0 ? 0 : (max - min(r, g, b)) / (float) max;
    }

    /**
     * The color with the saturation and value given and the same hue. In HSV, each channel is
     * {@code V * (1 - S) + V * S * (c - min) / (max - min)}.
     */
    private static int withSaturationValue(int alpha, int r, int g, int b, float saturation, float value) {
        final int min = min(r, g, b);
        final int chroma = max(r, g, b) - min;
        if (chroma == 0) saturation = 0;
        final float base = value * (1f - saturation) * 255f;
        final float scale = chroma == 0 ? 0 : value * saturation * 255f / chroma;
        return (alpha << 24)
                | (clampByte(Math.round(base + (r - min) * scale)) << 16)
                | (clampByte(Math.round(base + (g - min) * scale)) << 8)
                | clampByte(Math.round(base + (b - min) * scale));
    }

    /** The glow color of an image color: deep and rich on a dark page, pale on a light one. */
    static int pageGlowColor(int color, boolean dark) {
        final int r = (color >>> 16) & 0xFF;
        final int g = (color >>> 8) & 0xFF;
        final int b = color & 0xFF;
        final float saturation = saturation(r, g, b);
        return dark
                ? withSaturationValue(0xFF, r, g, b, Math.max(0.5f, Math.min(0.88f, saturation * 1.35f)), 0.52f)
                : withSaturationValue(0xFF, r, g, b, Math.max(0.14f, Math.min(0.32f, saturation * 0.45f)), 1f);
    }

    /** The color of the light in the top left corner of a page. */
    static int brighter(int color, boolean dark) {
        final int r = (color >>> 16) & 0xFF;
        final int g = (color >>> 8) & 0xFF;
        final int b = color & 0xFF;
        float saturation = saturation(r, g, b);
        float value = max(r, g, b) / 255f;
        if (dark) {
            value = Math.min(1f, value * 1.4f);
        } else {
            saturation = Math.min(1f, saturation * 1.3f);
        }
        return withSaturationValue(color >>> 24, r, g, b, saturation, value);
    }

    /**
     * The main colors of the images of a readback of a page.
     *
     * @param glowPixels What the glow looks like there, so that it is not taken for an image.
     * @param colors     {@code [primary, accent]} glow colors.
     * @return False if the page has too little color, as with gray images or images still loading.
     */
    static boolean pageColors(int[] pixels, int[] glowPixels, int width, int height,
                              boolean channel, boolean dark, int[] colors) {
        return pageColors(pixels, glowPixels, width, height, channel, dark, 0, null, colors);
    }

    /**
     * The main colors of the images of a readback of a page.
     *
     * @param glowPixels        What the glow looks like there, so that it is not taken for an image.
     * @param ignoredForeground Optional custom theme foreground color (such as colored text and
     *                          buttons) to exclude when chromatic, or {@code 0} to disable.
     * @param sampleRegions     Optional sub-rectangles in sample coordinates
     *                          {@code [left, top, right, bottom, ...]} to restrict sampling to
     *                          (such as a channel's banner and avatar), or {@code null} for the
     *                          whole readback.
     * @param colors            {@code [primary, accent]} glow colors.
     * @return False if the page has too little color, as with gray images or images still loading.
     */
    static boolean pageColors(int[] pixels, int[] glowPixels, int width, int height,
                              boolean channel, boolean dark, int ignoredForeground,
                              @Nullable int[] sampleRegions, int[] colors) {
        final int fgR = (ignoredForeground >>> 16) & 0xFF;
        final int fgG = (ignoredForeground >>> 8) & 0xFF;
        final int fgB = ignoredForeground & 0xFF;
        final int fgMax = max(fgR, fgG, fgB);
        final boolean ignoreForeground = ignoredForeground != 0
                && fgMax >= PAGE_MIN_VALUE
                && (fgMax - min(fgR, fgG, fgB)) * 100 >= fgMax * PAGE_MIN_SATURATION_PERCENT;
        final boolean masked = sampleRegions != null && sampleRegions.length >= 4;

        float[] weights = new float[HUE_BINS];
        float[] reds = new float[HUE_BINS];
        float[] greens = new float[HUE_BINS];
        float[] blues = new float[HUE_BINS];
        float total = 0;
        int countedPixels = 0;
        for (int y = 0; y < height; y++) {
            // The images higher up count more, as the glow is there.
            final float rowWeight = 1.5f - y / (float) height;
            final int rowStart = y * width;
            for (int x = 0; x < width; x++) {
                if (masked && !isInsideRegion(x, y, sampleRegions)) continue;
                countedPixels++;
                final int i = rowStart + x;
                final int pixel = pixels[i];
                final int r = (pixel >>> 16) & 0xFF;
                final int g = (pixel >>> 8) & 0xFF;
                final int b = pixel & 0xFF;
                final int max = max(r, g, b);
                if (max < PAGE_MIN_VALUE) continue;
                final int chroma = max - min(r, g, b);
                if (chroma * 100 < max * PAGE_MIN_SATURATION_PERCENT) continue;
                final int glowPixel = glowPixels[i];
                if (distance(pixel, glowPixel) < PAGE_GLOW_DISTANCE) continue;
                if (ignoreForeground && isForegroundPixel(r, g, b, glowPixel, fgR, fgG, fgB)) continue;
                // Vivid colors stand out more than large dull areas: S * S * V.
                final float weight = chroma * chroma / (255f * max) * rowWeight;
                // The hue in bins of 15 degrees, times the chroma.
                final int hue;
                if (max == r) {
                    hue = g >= b ? 4 * (g - b) : HUE_BINS * chroma - 4 * (b - g);
                } else if (max == g) {
                    hue = 8 * chroma + 4 * (b - r);
                } else {
                    hue = 16 * chroma + 4 * (r - g);
                }
                final int bin = Math.min(HUE_BINS - 1, hue / chroma);
                weights[bin] += weight;
                reds[bin] += r * weight;
                greens[bin] += g * weight;
                blues[bin] += b * weight;
                total += weight;
            }
        }

        // A channel without a banner has only its small avatar among the dark page.
        if (countedPixels == 0 || total < countedPixels * (channel ? 0.003f : 0.01f)) return false;

        float[] scores = new float[HUE_BINS];
        int top = 0;
        for (int bin = 0; bin < HUE_BINS; bin++) {
            scores[bin] = weights[bin]
                    + 0.6f * (weights[(bin + 1) % HUE_BINS] + weights[(bin + HUE_BINS - 1) % HUE_BINS]);
            if (scores[bin] > scores[top]) top = bin;
        }
        int accent = -1;
        for (int bin = 0; bin < HUE_BINS; bin++) {
            int apart = Math.abs(bin - top);
            apart = Math.min(apart, HUE_BINS - apart);
            if (apart >= HUE_BINS / 6 && scores[bin] >= scores[top] * 0.5f
                    && (accent < 0 || scores[bin] > scores[accent])) {
                accent = bin;
            }
        }

        colors[0] = pageGlowColor(averageColor(top, weights, reds, greens, blues), dark);
        colors[1] = accent >= 0
                ? pageGlowColor(averageColor(accent, weights, reds, greens, blues), dark)
                : colors[0];
        return true;
    }

    private static boolean isInsideRegion(int x, int y, int[] regions) {
        for (int i = 0; i + 3 < regions.length; i += 4) {
            if (x >= regions[i] && x < regions[i + 2] && y >= regions[i + 1] && y < regions[i + 3]) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return True if {@code (r, g, b)} lies close to the custom foreground color or to its
     *         anti-aliased blend over {@code glowPixel}.
     */
    private static boolean isForegroundPixel(int r, int g, int b, int glowPixel, int fgR, int fgG, int fgB) {
        if (Math.abs(r - fgR) + Math.abs(g - fgG) + Math.abs(b - fgB) <= PAGE_FOREGROUND_DISTANCE) {
            return true;
        }
        final int gr = (glowPixel >>> 16) & 0xFF;
        final int gg = (glowPixel >>> 8) & 0xFF;
        final int gb = glowPixel & 0xFF;
        final int dr = fgR - gr;
        final int dg = fgG - gg;
        final int db = fgB - gb;
        final int dd = dr * dr + dg * dg + db * db;
        if (dd == 0) return false;
        final int dot = (r - gr) * dr + (g - gg) * dg + (b - gb) * db;
        if (dot <= 0 || dot >= dd) return false;
        final int projR = gr + (int) ((long) dot * dr / dd);
        final int projG = gg + (int) ((long) dot * dg / dd);
        final int projB = gb + (int) ((long) dot * db / dd);
        return Math.abs(r - projR) + Math.abs(g - projG) + Math.abs(b - projB) <= PAGE_FOREGROUND_DISTANCE;
    }

    private static int averageColor(int bin, float[] weights, float[] reds, float[] greens, float[] blues) {
        float weight = 0, red = 0, green = 0, blue = 0;
        for (int offset = -1; offset <= 1; offset++) {
            final int index = (bin + offset + HUE_BINS) % HUE_BINS;
            final float factor = offset == 0 ? 1f : 0.5f;
            weight += weights[index] * factor;
            red += reds[index] * factor;
            green += greens[index] * factor;
            blue += blues[index] * factor;
        }
        if (weight <= 0) return 0xFF888888;
        return 0xFF000000
                | (clampByte(Math.round(red / weight)) << 16)
                | (clampByte(Math.round(green / weight)) << 8)
                | clampByte(Math.round(blue / weight));
    }

    /**
     * The color of a Litho fill of the page color that the glow shows through.
     *
     * @param replacement A translucent color that replaces it, or 0 if it is made transparent.
     */
    static int seeThroughLithoColor(int color, int replacement) {
        if (replacement != 0) return replacement;
        // A drawable keeps the color it has when it is given the color 0, which transparent
        // black of the black theme would be.
        return (color & 0x00FFFFFF) | 1;
    }
}

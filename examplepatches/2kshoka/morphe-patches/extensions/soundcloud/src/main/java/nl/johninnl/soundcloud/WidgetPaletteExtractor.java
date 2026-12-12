package nl.johninnl.soundcloud;

import android.graphics.Bitmap;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Lightweight, zero-dependency color palette extractor tailored for dark glassmorphism widgets.
 */
public final class WidgetPaletteExtractor {

    private static final int QUANTIZE_BITS = 5;
    private static final int QUANTIZE_SHIFT = 8 - QUANTIZE_BITS;
    private static final int HIST_SIZE = 1 << (QUANTIZE_BITS * 3);
    private static final int SAMPLE_MAX_DIM = 28;
    private static final int MERGE_DIST_SQ = 30 * 30;

    public static final int DEFAULT_PRIMARY_ACCENT = 0xFF72A7FF;
    public static final int DEFAULT_SECONDARY_ACCENT = 0xFFA485FF;
    public static final int DEFAULT_GLASS_TINT = 0xFF141822;
    public static final int DEFAULT_LIKED_TINT = 0xFFFF6A45;

    // Grayscale / near-monochrome covers get a neutral palette so they don't get a blue or purple cast.
    private static final float NEUTRAL_SATURATION = 0.14f;

    private WidgetPaletteExtractor() {
    }

    public static final class PaletteColors {
        public final int primaryAccent;
        public final int secondaryAccent;
        public final int glassTint;
        public final int likedTint;

        public PaletteColors(int primaryAccent, int secondaryAccent, int glassTint, int likedTint) {
            this.primaryAccent = primaryAccent;
            this.secondaryAccent = secondaryAccent;
            this.glassTint = glassTint;
            this.likedTint = likedTint;
        }

        public int cacheHash() {
            int h = primaryAccent;
            h = 31 * h + secondaryAccent;
            h = 31 * h + glassTint;
            h = 31 * h + likedTint;
            return h;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof PaletteColors)) return false;
            PaletteColors o = (PaletteColors) obj;
            return primaryAccent == o.primaryAccent
                    && secondaryAccent == o.secondaryAccent
                    && glassTint == o.glassTint
                    && likedTint == o.likedTint;
        }

        @Override
        public int hashCode() {
            return cacheHash();
        }
    }

    /**
     * Neutral palette that follows the cover's overall lightness: a black cover gives a dark gray
     * card (not pure black), a light gray cover gives a lighter gray one. The liked heart is a
     * light neutral so it always matches the cover.
     */
    public static PaletteColors neutralPalette(float coverLightness) {
        float l = Math.max(0f, Math.min(1f, coverLightness));
        float primaryL = Math.max(0.36f, Math.min(0.78f, 0.36f + 0.5f * l));
        float secondaryL = Math.max(0.28f, primaryL - 0.14f);
        float tintL = Math.max(0.135f, Math.min(0.24f, 0.135f + 0.26f * l));
        int primary = hslToRgb(new float[]{220f, 0.04f, primaryL}) | 0xFF000000;
        int secondary = hslToRgb(new float[]{220f, 0.04f, secondaryL}) | 0xFF000000;
        int tint = hslToRgb(new float[]{220f, 0.03f, tintL}) | 0xFF000000;
        int liked = lerpArgb(primary, 0xFFFFFFFF, 0.55f) | 0xFF000000;
        return new PaletteColors(primary, secondary, tint, liked);
    }

    public static PaletteColors defaultPalette() {
        return new PaletteColors(
                DEFAULT_PRIMARY_ACCENT,
                DEFAULT_SECONDARY_ACCENT,
                DEFAULT_GLASS_TINT,
                DEFAULT_LIKED_TINT
        );
    }

    public static PaletteColors extract(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) {
            return defaultPalette();
        }
        Bitmap working = bitmap;
        boolean needRecycleWorking = false;
        try {
            if (Build.VERSION.SDK_INT >= 26 && bitmap.getConfig() == Bitmap.Config.HARDWARE) {
                working = bitmap.copy(Bitmap.Config.ARGB_8888, false);
                if (working == null) return defaultPalette();
                needRecycleWorking = true;
            }
            int w = working.getWidth();
            int h = working.getHeight();
            Bitmap scaled = working;
            boolean needRecycleScaled = false;
            if (w > SAMPLE_MAX_DIM || h > SAMPLE_MAX_DIM) {
                float scale = Math.min((float) SAMPLE_MAX_DIM / w, (float) SAMPLE_MAX_DIM / h);
                int sw = Math.max(1, Math.round(w * scale));
                int sh = Math.max(1, Math.round(h * scale));
                scaled = Bitmap.createScaledBitmap(working, sw, sh, true);
                needRecycleScaled = (scaled != working);
                w = sw;
                h = sh;
            }
            try {
                int[] pixels = new int[w * h];
                scaled.getPixels(pixels, 0, w, 0, 0, w, h);
                return extractFromPixels(pixels, w, h);
            } finally {
                if (needRecycleScaled && scaled != null && !scaled.isRecycled()) {
                    scaled.recycle();
                }
            }
        } catch (Throwable ignored) {
            return defaultPalette();
        } finally {
            if (needRecycleWorking && working != null && !working.isRecycled()) {
                working.recycle();
            }
        }
    }

    /**
     * Pure-Java pixel extraction entry point (also directly unit-testable without Android Bitmap).
     */
    public static PaletteColors extractFromPixels(int[] argbPixels, int width, int height) {
        if (argbPixels == null || argbPixels.length == 0 || width <= 0 || height <= 0) {
            return defaultPalette();
        }

        int[] counts = new int[HIST_SIZE];
        long[] sumR = new long[HIST_SIZE];
        long[] sumG = new long[HIST_SIZE];
        long[] sumB = new long[HIST_SIZE];

        int validCount = 0;
        for (int c : argbPixels) {
            int a = (c >>> 24) & 0xFF;
            if (a < 128) continue;
            int r = (c >>> 16) & 0xFF;
            int g = (c >>> 8) & 0xFF;
            int b = c & 0xFF;
            int idx = ((r >> QUANTIZE_SHIFT) << (QUANTIZE_BITS * 2))
                    | ((g >> QUANTIZE_SHIFT) << QUANTIZE_BITS)
                    | (b >> QUANTIZE_SHIFT);
            counts[idx]++;
            sumR[idx] += r;
            sumG[idx] += g;
            sumB[idx] += b;
            validCount++;
        }

        if (validCount == 0) {
            return defaultPalette();
        }

        ArrayList<ColorCluster> rawClusters = new ArrayList<>();
        for (int i = 0; i < HIST_SIZE; i++) {
            int cnt = counts[i];
            if (cnt == 0) continue;
            rawClusters.add(new ColorCluster((int) (sumR[i] / cnt), (int) (sumG[i] / cnt), (int) (sumB[i] / cnt), cnt));
        }

        Collections.sort(rawClusters, new Comparator<ColorCluster>() {
            @Override
            public int compare(ColorCluster a, ColorCluster b) {
                return Integer.compare(b.count, a.count);
            }
        });

        ArrayList<ColorCluster> merged = new ArrayList<>();
        int limit = Math.min(rawClusters.size(), 96);
        for (int i = 0; i < limit; i++) {
            ColorCluster candidate = rawClusters.get(i);
            ColorCluster host = null;
            for (int j = 0; j < merged.size(); j++) {
                ColorCluster existing = merged.get(j);
                if (colorDistSq(candidate.r, candidate.g, candidate.b, existing.r, existing.g, existing.b) <= MERGE_DIST_SQ) {
                    host = existing;
                    break;
                }
            }
            if (host != null) {
                host.absorb(candidate);
            } else if (merged.size() < 20) {
                merged.add(candidate);
            }
        }

        if (merged.isEmpty()) {
            return defaultPalette();
        }

        float[] hsl = new float[3];
        ColorCluster bestPrimary = null;
        float bestPrimaryScore = -1f;
        ColorCluster bestDominant = merged.get(0);

        for (ColorCluster cl : merged) {
            rgbToHsl(cl.r, cl.g, cl.b, hsl);
            float s = hsl[1];
            float l = hsl[2];
            float popWeight = (float) Math.pow((double) cl.count / validCount, 0.42);
            float satWeight = 0.25f + 1.45f * s;
            float lumaWeight = 1.0f - Math.min(1.0f, Math.abs(l - 0.52f) * 1.45f);
            if (l < 0.08f || l > 0.93f) lumaWeight *= 0.2f;
            float score = popWeight * satWeight * (0.25f + lumaWeight);
            if (score > bestPrimaryScore) {
                bestPrimaryScore = score;
                bestPrimary = cl;
            }
        }

        if (bestPrimary == null) {
            bestPrimary = bestDominant;
        }

        float[] primaryHsl = new float[3];
        rgbToHsl(bestPrimary.r, bestPrimary.g, bestPrimary.b, primaryHsl);

        ColorCluster bestSecondary = null;
        float bestSecondaryScore = -1f;
        for (ColorCluster cl : merged) {
            if (cl == bestPrimary) continue;
            int distSq = colorDistSq(cl.r, cl.g, cl.b, bestPrimary.r, bestPrimary.g, bestPrimary.b);
            rgbToHsl(cl.r, cl.g, cl.b, hsl);
            float hueDiff = hueDistanceDeg(hsl[0], primaryHsl[0]);
            if (distSq < 42 * 42 && hueDiff < 24f) continue;

            float popWeight = (float) Math.pow((double) cl.count / validCount, 0.40);
            float satWeight = 0.25f + 1.25f * hsl[1];
            float contrastBonus = 0.45f + Math.min(1.0f, hueDiff / 90f);
            float score = popWeight * satWeight * contrastBonus;
            if (score > bestSecondaryScore) {
                bestSecondaryScore = score;
                bestSecondary = cl;
            }
        }

        // Overall lightness of the cover, weighted by how much of the image each cluster covers.
        float lightnessSum = 0f;
        long weightSum = 0L;
        for (ColorCluster cl : merged) {
            rgbToHsl(cl.r, cl.g, cl.b, hsl);
            lightnessSum += hsl[2] * cl.count;
            weightSum += cl.count;
        }
        float coverLightness = weightSum > 0 ? lightnessSum / weightSum : 0.3f;

        if (primaryHsl[1] < NEUTRAL_SATURATION) {
            return neutralPalette(coverLightness);
        }

        int primaryColor = rgb(bestPrimary.r, bestPrimary.g, bestPrimary.b);
        int primaryAccent = ensureAccentLegibleOnDark(primaryColor);

        int secondaryAccent;
        if (bestSecondary != null) {
            rgbToHsl(bestSecondary.r, bestSecondary.g, bestSecondary.b, hsl);
            if (hsl[1] >= NEUTRAL_SATURATION) {
                secondaryAccent = ensureAccentLegibleOnDark(rgb(bestSecondary.r, bestSecondary.g, bestSecondary.b));
            } else {
                secondaryAccent = deriveComplementaryAccent(primaryAccent);
            }
        } else {
            secondaryAccent = deriveComplementaryAccent(primaryAccent);
        }

        int glassTint = deriveDarkGlassTint(primaryAccent, secondaryAccent, bestDominant, coverLightness);
        int likedTint = deriveLikedAccent(primaryColor);

        return new PaletteColors(primaryAccent, secondaryAccent, glassTint, likedTint);
    }

    public static PaletteColors lerpPalette(PaletteColors a, PaletteColors b, float t) {
        if (t <= 0f) return a;
        if (t >= 1f) return b;
        return new PaletteColors(
                lerpArgb(a.primaryAccent, b.primaryAccent, t),
                lerpArgb(a.secondaryAccent, b.secondaryAccent, t),
                lerpArgb(a.glassTint, b.glassTint, t),
                lerpArgb(a.likedTint, b.likedTint, t)
        );
    }

    public static int lerpArgb(int c1, int c2, float t) {
        float clamped = Math.max(0f, Math.min(1f, t));
        int a1 = (c1 >>> 24) & 0xFF;
        int r1 = (c1 >>> 16) & 0xFF;
        int g1 = (c1 >>> 8) & 0xFF;
        int b1 = c1 & 0xFF;

        int a2 = (c2 >>> 24) & 0xFF;
        int r2 = (c2 >>> 16) & 0xFF;
        int g2 = (c2 >>> 8) & 0xFF;
        int b2 = c2 & 0xFF;

        int a = Math.round(a1 + (a2 - a1) * clamped);
        int r = Math.round(r1 + (r2 - r1) * clamped);
        int g = Math.round(g1 + (g2 - g1) * clamped);
        int b = Math.round(b1 + (b2 - b1) * clamped);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int rgbColor, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | (rgbColor & 0x00FFFFFF);
    }

    public static double relativeLuminance(int color) {
        double r = linearize(((color >>> 16) & 0xFF) / 255.0);
        double g = linearize(((color >>> 8) & 0xFF) / 255.0);
        double b = linearize((color & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    public static double contrastRatio(int fg, int bg) {
        double l1 = relativeLuminance(fg);
        double l2 = relativeLuminance(bg);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int ensureAccentLegibleOnDark(int color) {
        float[] hsl = new float[3];
        rgbToHsl((color >>> 16) & 0xFF, (color >>> 8) & 0xFF, color & 0xFF, hsl);
        // Dark covers keep darker accents (a deep navy stays deep) instead of turning pastel.
        float floorL = Math.max(0.38f, Math.min(0.56f, 0.30f + 0.9f * hsl[2]));
        double minLuminance = floorL >= 0.54f ? 0.22 : 0.06;
        hsl[1] = Math.max(0.45f, Math.min(0.88f, hsl[1]));
        hsl[2] = Math.max(floorL, Math.min(0.74f, hsl[2]));
        int out = hslToRgb(hsl);
        int guard = 0;
        while (relativeLuminance(out) < minLuminance && guard < 8) {
            hsl[2] = Math.min(0.84f, hsl[2] + 0.04f);
            out = hslToRgb(hsl);
            guard++;
        }
        return out;
    }

    private static int deriveComplementaryAccent(int primaryAccent) {
        float[] hsl = new float[3];
        rgbToHsl((primaryAccent >>> 16) & 0xFF, (primaryAccent >>> 8) & 0xFF, primaryAccent & 0xFF, hsl);
        hsl[0] = (hsl[0] + 44f) % 360f;
        hsl[1] = Math.max(0.48f, Math.min(0.82f, hsl[1]));
        hsl[2] = Math.max(0.40f, Math.min(0.72f, hsl[2]));
        return hslToRgb(hsl);
    }

    private static int deriveDarkGlassTint(int primaryAccent, int secondaryAccent, ColorCluster dominant, float coverLightness) {
        float[] domHsl = new float[3];
        rgbToHsl(dominant.r, dominant.g, dominant.b, domHsl);
        float[] accHsl = new float[3];
        rgbToHsl((primaryAccent >>> 16) & 0xFF, (primaryAccent >>> 8) & 0xFF, primaryAccent & 0xFF, accHsl);

        float hue = domHsl[1] >= 0.16f ? domHsl[0] : accHsl[0];
        float sat = Math.min(0.36f, Math.max(0.14f, Math.max(domHsl[1], accHsl[1]) * 0.42f));
        float light = Math.max(0.125f, Math.min(0.20f, 0.125f + 0.24f * coverLightness));

        int base = hslToRgb(new float[]{hue, sat, light});
        return lerpArgb(base, lerpArgb(DEFAULT_GLASS_TINT, secondaryAccent, 0.08f), 0.25f) | 0xFF000000;
    }

    private static int deriveLikedAccent(int coverColor) {
        float[] hsl = new float[3];
        rgbToHsl((coverColor >>> 16) & 0xFF, (coverColor >>> 8) & 0xFF, coverColor & 0xFF, hsl);
        // Keep the cover's own saturation: a muted cover gives a muted heart, not an orange one.
        hsl[1] = Math.max(0.12f, Math.min(0.92f, hsl[1] * 1.1f));
        hsl[2] = Math.max(0.66f, Math.min(0.80f, hsl[2]));
        return hslToRgb(hsl);
    }

    private static float hueDistanceDeg(float h1, float h2) {
        float d = Math.abs(h1 - h2) % 360f;
        return d > 180f ? 360f - d : d;
    }

    private static int colorDistSq(int r1, int g1, int b1, int r2, int g2, int b2) {
        int dr = r1 - r2;
        int dg = g1 - g2;
        int db = b1 - b2;
        return dr * dr + dg * dg + db * db;
    }

    private static int rgb(int r, int g, int b) {
        return 0xFF000000 | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    private static void rgbToHsl(int r, int g, int b, float[] out) {
        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float d = max - min;
        float l = (max + min) * 0.5f;
        float s;
        float h;
        if (d == 0f) {
            h = 0f;
            s = 0f;
        } else {
            s = l > 0.5f ? d / (2f - max - min) : d / (max + min);
            if (max == rf) h = ((gf - bf) / d + (gf < bf ? 6f : 0f)) * 60f;
            else if (max == gf) h = ((bf - rf) / d + 2f) * 60f;
            else h = ((rf - gf) / d + 4f) * 60f;
        }
        out[0] = h;
        out[1] = s;
        out[2] = l;
    }

    private static int hslToRgb(float[] hsl) {
        float h = ((hsl[0] % 360f) + 360f) % 360f;
        float s = Math.max(0f, Math.min(1f, hsl[1]));
        float l = Math.max(0f, Math.min(1f, hsl[2]));
        float c = (1f - Math.abs(2f * l - 1f)) * s;
        float x = c * (1f - Math.abs((h / 60f) % 2f - 1f));
        float m = l - c * 0.5f;
        float rf, gf, bf;
        if (h < 60f) { rf = c; gf = x; bf = 0f; }
        else if (h < 120f) { rf = x; gf = c; bf = 0f; }
        else if (h < 180f) { rf = 0f; gf = c; bf = x; }
        else if (h < 240f) { rf = 0f; gf = x; bf = c; }
        else if (h < 300f) { rf = x; gf = 0f; bf = c; }
        else { rf = c; gf = 0f; bf = x; }
        return rgb(
                Math.max(0, Math.min(255, Math.round((rf + m) * 255f))),
                Math.max(0, Math.min(255, Math.round((gf + m) * 255f))),
                Math.max(0, Math.min(255, Math.round((bf + m) * 255f)))
        );
    }

    private static final class ColorCluster {
        int r, g, b, count;
        ColorCluster(int r, int g, int b, int count) { this.r = r; this.g = g; this.b = b; this.count = count; }
        void absorb(ColorCluster other) {
            int total = count + other.count;
            if (total <= 0) return;
            r = (r * count + other.r * other.count) / total;
            g = (g * count + other.g * other.count) / total;
            b = (b * count + other.b * other.count) / total;
            count = total;
        }
    }
}

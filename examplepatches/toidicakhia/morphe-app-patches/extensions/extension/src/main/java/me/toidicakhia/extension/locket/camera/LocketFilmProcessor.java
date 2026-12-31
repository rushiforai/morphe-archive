/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Pure pixel, color-matrix, tone-curve, warp, sharpen, halation, and lofi math
// for LocketFilmStyle presets.

package me.toidicakhia.extension.locket.camera;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import java.util.Random;
import me.toidicakhia.extension.locket.camera.LocketFilmStyle.Preset;
import me.toidicakhia.extension.locket.debug.LocketLogger;

final class LocketFilmProcessor {

    private static Bitmap noiseTile;
    private static final int NOISE_TILE_SIZE = 256;

    private LocketFilmProcessor() {}

    /**
     * Applies one preset to a single pixel. Pure function over (r,g,b)
     * channels and pixel position; returns packed RGB in an int[3].
     * Grain uses a position hash (x,y) so it is stable per capture size.
     */
    static int[] applyToPixel(Preset preset, int r, int g, int b, int x, int y, int width, int height) {
        int packed = applyToPixelPacked(preset, r, g, b, x, y, width, height, new double[3]);
        return new int[] {(packed >> 16) & 0xFF, (packed >> 8) & 0xFF, packed & 0xFF};
    }

    /**
     * Zero-allocation per-pixel entry point writing intermediate graded channels
     * into caller-provided {@code scratchRgb} (length >= 3) and returning packed
     * {@code 0x00RRGGBB}.
     */
    static int applyToPixelPacked(Preset preset, int r, int g, int b, int x, int y, int width,
            int height, double[] scratchRgb) {
        double exposure = Math.pow(2.0, preset.exposureEv + preset.postExposure);
        return applyToPixelPacked(preset, r, g, b, x, y, width, height, exposure, scratchRgb);
    }

    static int applyToPixelPacked(Preset preset, int r, int g, int b, int x, int y, int width, int height,
            double exposure, double[] scratchRgb) {
        if (preset.pixelPalette != null && preset.pixelPalette.length > 0) {
            return nearestPaletteColor(r, g, b, preset.pixelPalette);
        }
        gradePixelInto(preset, r, g, b, exposure, scratchRgb);
        double red = scratchRgb[0];
        double green = scratchRgb[1];
        double blue = scratchRgb[2];

        // Posterize (non-lofi path; lofi uses its own kernel in applyPreset()).
        if (preset.posterizeSteps > 0 && !"lofi".equals(preset.id)) {
            double levels = preset.posterizeSteps - 1;
            red = Math.round(red / 255.0 * levels) * 255.0 / levels;
            green = Math.round(green / 255.0 * levels) * 255.0 / levels;
            blue = Math.round(blue / 255.0 * levels) * 255.0 / levels;
        }

        // Vignette: recovered smoothstep ramp 0.20 -> 0.72 in short-side
        // units, centered at (0.47, 0.53) for mode 7, else frame center.
        if (preset.vignette > 0 && width > 1 && height > 1) {
            double cx = (preset.colorMode == 7 ? 0.47 : 0.5) * width;
            double cy = (preset.colorMode == 7 ? 0.53 : 0.5) * height;
            double minDim = Math.min(width, height);
            double dx = (x - cx) / minDim;
            double dy = (y - cy) / minDim;
            double radius = Math.sqrt(dx * dx + dy * dy);
            double smooth = smoothstep(0.20, 0.72, radius);
            double factor = 1.0 - preset.vignette * smooth;
            red *= factor;
            green *= factor;
            blue *= factor;
        }

        // Grain: brightness weighting follows the recovered mode families
        // (modes 1/2 highlight-emphasized, 3/5/6 midtone-emphasized,
        // others fade out as brightness rises). Grain size quantizes the
        // hash cell; chroma mixes independent channel noise.
        if (preset.grain > 0) {
            double luma = (0.2126 * clamp(red) + 0.7152 * clamp(green) + 0.0722 * clamp(blue)) / 255.0;
            double weight;
            if (preset.colorMode == 1 || preset.colorMode == 2) {
                weight = 0.25 + 0.75 * smoothstep(0.55, 1.0, luma);
            } else if (preset.colorMode == 3 || preset.colorMode == 5 || preset.colorMode == 6) {
                weight = 0.35 + 0.65 * (4.0 * luma * (1.0 - luma));
            } else {
                weight = 1.0 - luma * 0.6;
            }
            int cellX = (int) Math.floor(x / Math.max(1.0, preset.grainSize));
            int cellY = (int) Math.floor(y / Math.max(1.0, preset.grainSize));
            double mono = (hash01(cellX, cellY) - 0.5) * 2.0;
            double chromaMix = Math.min(1.0, Math.max(0.0, preset.grainChroma));
            double nR = mono;
            double nG = mono;
            double nB = mono;
            if (chromaMix > 0) {
                nR = lerp(mono, (hash01(cellX + 911, cellY + 517) - 0.5) * 2.0, chromaMix);
                nG = lerp(mono, (hash01(cellX + 271, cellY + 829) - 0.5) * 2.0, chromaMix);
                nB = lerp(mono, (hash01(cellX + 613, cellY + 157) - 0.5) * 2.0, chromaMix);
            }
            red += nR * preset.grain * weight;
            green += nG * preset.grain * weight;
            blue += nB * preset.grain * weight;
            // Dark grain (recipe darkGrain): extra mono noise weighted
            // toward shadows. Zero for Fisheye.
            if (preset.darkGrain > 0) {
                double dark = (hash01(cellX + 733, cellY + 389) - 0.5) * 2.0 * preset.darkGrain * 255.0 * (1.0 - luma);
                red += dark;
                green += dark;
                blue += dark;
            }
        }

        return (clamp(red) << 16) | (clamp(green) << 8) | clamp(blue);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double smoothstep(double edge0, double edge1, double x) {
        double t = Math.min(1.0, Math.max(0.0, (x - edge0) / (edge1 - edge0)));
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Recovered color grading (cameraRefinement color function): warmth
     * gains, exposure, then the numeric mode branches with saturation
     * mix, shadow/highlight/midtone masks. Input/output in 0..255.
     * Flash weight is 0 (capture flash state is not exposed to writers).
     */
    static double[] gradePixel(Preset preset, double r255, double g255, double b255) {
        double[] out = new double[3];
        gradePixelInto(preset, r255, g255, b255, out);
        return out;
    }

    /**
     * Zero-allocation variant of {@link #gradePixel} writing R, G, B into {@code outRgb[0..2]}.
     */
    static void gradePixelInto(Preset preset, double r255, double g255, double b255, double[] outRgb) {
        double exposure = Math.pow(2.0, preset.exposureEv + preset.postExposure);
        gradePixelInto(preset, r255, g255, b255, exposure, outRgb);
    }

    /**
     * Zero-allocation variant of {@link #gradePixel} using a caller-hoisted
     * {@code exposure = Math.pow(2.0, preset.exposureEv + preset.postExposure)}.
     */
    static void gradePixelInto(Preset preset, double r255, double g255, double b255, double exposure, double[] outRgb) {
        double red = r255 * (1.0 + 0.14 * preset.warmth) * exposure;
        double green = g255 * (1.0 + 0.02 * preset.warmth) * exposure;
        double blue = b255 * (1.0 - 0.16 * preset.warmth) * exposure;

        double r = red / 255.0;
        double g = green / 255.0;
        double b = blue / 255.0;
        double outR;
        double outG;
        double outB;
        if (preset.colorMode == 3) {
            double y = 0.25 * r + 0.65 * g + 0.10 * b;
            outR = y;
            outG = y;
            outB = y;
        } else {
            double y = 0.2126 * r + 0.7152 * g + 0.0722 * b;
            double sat = preset.saturation;
            double cr = y + (r - y) * sat;
            double cg = y + (g - y) * sat;
            double cb = y + (b - y) * sat;
            double low = 1.0 - smoothstep(0.10, 0.55, y);
            double high = smoothstep(0.45, 0.90, y);
            double mid = 4.0 * y * (1.0 - y);
            double mask = smoothstep(0.0, 0.08, y) * (1.0 - smoothstep(0.9, 1.0, y));
            double blueDom = Math.max(0.0, cb - Math.max(cr, cg));
            double redDom = Math.max(0.0, cr - Math.max(cg, cb));
            switch (preset.colorMode) {
                case 2: {
                    double cyan = Math.max(0.0, Math.min(cg, cb) - cr);
                    double magenta = Math.max(0.0, Math.min(cr, cb) - cg);
                    outR = cr + 0.02 * redDom - 0.05 * magenta;
                    outG = cg - 0.04 * cyan;
                    outB = cb + 0.10 * (magenta + cyan);
                    break;
                }
                case 4: {
                    cr += -0.15 * 0.07 * low * mask;
                    cb += -0.1 * 0.07 * low * mask;
                    double warm = smoothstep(0.02, 0.15, cr - cb)
                            * (1.0 - smoothstep(0.12, 0.35, cr - cg))
                            * smoothstep(0.3, 0.7, y);
                    outR = cr + 0.018 * mask * warm;
                    outG = cg - 0.006 * mask * warm;
                    outB = cb + 0.01 * mask * warm;
                    break;
                }
                case 5:
                    outR = cr + mask * (0.035 * (low + 0.5 * mid) + 0.016 * high) + 0.20 * low * blueDom;
                    outG = cg + mask * (0.012 * (low + 0.5 * mid) - 0.012 * high) - 0.08 * low * blueDom;
                    outB = cb + mask * (-0.028 * (low + 0.5 * mid) - 0.018 * high) + 0.02 * low * blueDom;
                    break;
                case 6:
                    outR = cr + mask * (-0.07 * 0.05 * low) - 0.02 * blueDom;
                    outG = cg + 0.10 * blueDom;
                    outB = cb + mask * (-0.15 * 0.05 * low);
                    break;
                case 7: {
                    double cr2 = cr + low * -0.04 + high * 0.06;
                    double cg2 = cg + low * 0.02 + high * -0.01;
                    double cb2 = cb + low * 0.06 + high * 0.02;
                    if (preset.warmth < 0) {
                        double t = -preset.warmth;
                        outR = lerp(cr2, 0.5 + (cr2 - 0.5) * 0.85 + low * -0.04, t);
                        outG = lerp(cg2, 0.5 + (cg2 - 0.5) * 0.85 + low * 0.015, t);
                        outB = lerp(cb2, 0.5 + (cb2 - 0.5) * 0.85 + low * 0.05, t);
                    } else {
                        outR = cr2 + 0.06 * preset.warmth * mid;
                        outG = cg2 + 0.02 * preset.warmth * mid;
                        outB = cb2 - 0.06 * preset.warmth * mid;
                    }
                    break;
                }
                case 8:
                    outR = cr * (1.0 - 0.3 * blueDom) + 0.02 * mid;
                    outG = cg * (1.0 - 0.3 * blueDom) - 0.02 * mid;
                    outB = cb * (1.0 - 0.3 * blueDom) + 0.02 * mid;
                    break;
                case 10:
                    outR = lerp(y, cr + mask * -0.025, 1.0 - 0.15 * low);
                    outG = lerp(y, cg, 1.0 - 0.15 * low);
                    outB = lerp(y, cb + mask * 0.03, 1.0 - 0.15 * low);
                    break;
                case 11: {
                    double greenDom = Math.max(0.0, cg - Math.max(cr, cb));
                    double nr = cr * 1.02 + blueDom * -0.02 + redDom * 0.01 + greenDom * 0.02 + low * mask * 0.01;
                    double ng = cg * 1.0 + blueDom * 0.02 + redDom * 0.005 + greenDom * -0.015;
                    double nb = cb * 0.98 + blueDom * 0.01 + redDom * -0.01 + greenDom * -0.01 + low * mask * -0.01;
                    outR = nr * lerp(1.0, 1.0, high);
                    outG = ng * lerp(1.0, 0.99, high);
                    outB = nb * lerp(1.0, 0.965, high);
                    break;
                }
                case 12:
                    outR = (cr - 0.5) * 1.06 + 0.5 + blueDom * -0.01;
                    outG = (cg - 0.5) * 1.06 + 0.5;
                    outB = (cb - 0.5) * 1.06 + 0.5 + blueDom * 0.02;
                    break;
                default:
                    outR = cr;
                    outG = cg;
                    outB = cb;
                    break;
            }
        }

        outRgb[0] = outR;
        outRgb[1] = outG;
        outRgb[2] = outB;

        double contrast = preset.contrast;
        double lift = preset.fade * 42.0;
        double clip = preset.clip * 255.0;
        for (int i = 0; i < 3; i++) {
            double v = outRgb[i] * 255.0;
            v = (v - 128.0) * contrast + 128.0 + preset.brightness + lift;
            if (v > clip) {
                v = clip + (v - clip) * 0.3;
            }
            outRgb[i] = v;
        }
        // Recovered tone curve (host pass; recipe tones/tonePositions):
        // piecewise-linear per channel, after the mode color grade.
        if (preset.tones != null && preset.tonePositions != null) {
            for (int i = 0; i < 3; i++) {
                outRgb[i] = applyToneCurve(preset.tones, preset.tonePositions, outRgb[i] / 255.0) * 255.0;
            }
        }
    }

    /**
     * Piecewise-linear tone curve through (tonePositions, tones) knots.
     * Values outside the knot range clamp to the end outputs.
     */
    static double applyToneCurve(double[] tones, double[] positions, double value) {
        if (tones == null || positions == null || tones.length == 0 || tones.length != positions.length) {
            return value;
        }
        if (value <= positions[0]) {
            return tones[0];
        }
        for (int i = 1; i < positions.length; i++) {
            if (value <= positions[i]) {
                double span = positions[i] - positions[i - 1];
                if (span <= 0) {
                    return tones[i];
                }
                double t = (value - positions[i - 1]) / span;
                return tones[i - 1] + t * (tones[i] - tones[i - 1]);
            }
        }
        return tones[tones.length - 1];
    }

    /**
     * Composes the preset's linear grade (warmth → saturation →
     * contrast/brightness/fade) into one 4x5 ColorMatrix. Pure math,
     * mirroring {@link #applyToPixel} without grain/vignette/posterize.
     */
    static float[] buildColorMatrix(Preset preset) {
        float[] warmth = {
            (float) (1.0 + 0.14 * preset.warmth),
            0,
            0,
            0,
            0,
            0,
            (float) (1.0 + 0.02 * preset.warmth),
            0,
            0,
            0,
            0,
            0,
            (float) (1.0 - 0.16 * preset.warmth),
            0,
            0,
            0,
            0,
            0,
            1,
            0,
        };
        double s = preset.saturation;
        double lr = 0.213 * (1.0 - s);
        double lg = 0.715 * (1.0 - s);
        double lb = 0.072 * (1.0 - s);
        float[] saturation = {
            (float) (s + lr),
            (float) lg,
            (float) lb,
            0,
            0,
            (float) lr,
            (float) (s + lg),
            (float) lb,
            0,
            0,
            (float) lr,
            (float) lg,
            (float) (s + lb),
            0,
            0,
            0,
            0,
            0,
            1,
            0,
        };
        double c = preset.contrast;
        double lift = 128.0 * (1.0 - c) + preset.brightness + preset.fade * 42.0;
        float[] contrast = {
            (float) c,
            0,
            0,
            0,
            (float) lift,
            0,
            (float) c,
            0,
            0,
            (float) lift,
            0,
            0,
            (float) c,
            0,
            (float) lift,
            0,
            0,
            0,
            1,
            0,
        };
        return multiply4x5(contrast, multiply4x5(saturation, warmth));
    }

    /**
     * Returns a∘b for row-major 4x5 color matrices (b applied first).
     */
    static float[] multiply4x5(float[] a, float[] b) {
        float[] result = new float[20];
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                float sum = (col == 4 ? a[row * 5 + 4] : 0f);
                for (int k = 0; k < 4; k++) {
                    sum += a[row * 5 + k] * b[k * 5 + col];
                }
                result[row * 5 + col] = sum;
            }
        }
        return result;
    }

    /**
     * Deterministic grayscale noise tile shared by capture + preview.
     */
    static synchronized Bitmap noiseTile() {
        if (noiseTile != null) {
            return noiseTile;
        }
        Bitmap tile = Bitmap.createBitmap(NOISE_TILE_SIZE, NOISE_TILE_SIZE, Bitmap.Config.ARGB_8888);
        Random random = new Random(0xF17);
        int[] pixels = new int[NOISE_TILE_SIZE * NOISE_TILE_SIZE];
        for (int i = 0; i < pixels.length; i++) {
            int gray = random.nextInt(256);
            pixels[i] = 0xFF000000 | (gray << 16) | (gray << 8) | gray;
        }
        tile.setPixels(pixels, 0, NOISE_TILE_SIZE, 0, 0, NOISE_TILE_SIZE, NOISE_TILE_SIZE);
        noiseTile = tile;
        return tile;
    }

    /**
     * Applies the preset to a software copy of the bitmap. The input bitmap is
     * left untouched.
     */
    static Bitmap applyPreset(Bitmap bitmap, Preset preset) {
        Bitmap work = null;
        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            if (width <= 0 || height <= 0) {
                return bitmap;
            }
            // Software copy first (Canvas draw works for hardware-backed
            // snapshot sources where pixel reads would throw).
            work = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            new Canvas(work).drawBitmap(bitmap, 0, 0, null);

            if (LocketLutStore.isLut(preset)) {
                lutInPlace(work, LocketLutStore.load(preset));
            } else if ("lofi".equals(preset.id)) {
                lofiKernelInPlace(work, preset);
            } else if (preset.pixelPalette != null && preset.pixelPalette.length > 0) {
                mosaicInPlace(work, preset.pixelTiles, preset.pixelPalette);
            } else {
                if (preset.fisheyeK != 0 || preset.barrel != 0 || preset.ca > 0.001) {
                    warpInPlace(work, preset);
                }
                gradeLoopInPlace(work, preset);
                if (preset.pixelTiles > 0) {
                    mosaicInPlace(work, preset.pixelTiles, null);
                }
                if (preset.sharpAmount > 0) {
                    sharpenInPlace(work, preset);
                }
                blurMixInPlace(work, preset);
                if (preset.leak > 0 || preset.dust > 0) {
                    leakDustInPlace(work, preset);
                }
            }
            LocketLogger.d("LocketFilmStyle", "Applied " + preset.id + " to " + width + "x" + height + " capture");
            return work;
        } catch (Throwable error) {
            if (work != null && work != bitmap && !work.isRecycled()) {
                work.recycle();
            }
            LocketLogger.e("LocketFilmStyle", "Failed to apply film style", error);
            return bitmap;
        }
    }

    /**
     * Unsharp mask (recipe sharpRadius/sharpAmount): output =
     * src + amount * (src - gaussian(src)). Radius is in pixels;
     * sigma equals the radius. Pure pixel math lives in
     * {@link #sharpenPixels} so unit tests need no Bitmap.
     */
    private static void sharpenInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        int[] sharpened = sharpenPixels(pixels, width, height, preset.sharpRadius, preset.sharpAmount);
        bitmap.setPixels(sharpened, 0, width, 0, 0, width, height);
    }

    static int[] sharpenPixels(int[] src, int width, int height, double radius, double amount) {
        int[] dst = src.clone();
        if (width <= 0 || height <= 0 || amount <= 0) {
            return dst;
        }
        int half = Math.max(1, (int) Math.round(radius));
        double sigma = Math.max(0.5, radius);
        float[] weights = new float[half * 2 + 1];
        double sum = 0;
        for (int i = -half; i <= half; i++) {
            double w = Math.exp(-(i * i) / (2.0 * sigma * sigma));
            weights[i + half] = (float) w;
            sum += w;
        }
        float invSum = (float) (1.0 / sum);
        for (int i = 0; i < weights.length; i++) {
            weights[i] *= invSum;
        }
        int n = width * height;
        float[] horizontal = new float[n];
        float amountF = (float) amount;
        for (int shift : new int[] {16, 8, 0}) {
            for (int y = 0; y < height; y++) {
                int row = y * width;
                for (int x = 0; x < width; x++) {
                    float acc = 0f;
                    for (int k = -half; k <= half; k++) {
                        int sx = Math.min(width - 1, Math.max(0, x + k));
                        acc += weights[k + half] * ((src[row + sx] >> shift) & 0xFF);
                    }
                    horizontal[row + x] = acc;
                }
            }
            for (int y = 0; y < height; y++) {
                int row = y * width;
                for (int x = 0; x < width; x++) {
                    float acc = 0f;
                    for (int k = -half; k <= half; k++) {
                        int sy = Math.min(height - 1, Math.max(0, y + k));
                        acc += weights[k + half] * horizontal[sy * width + x];
                    }
                    int i = row + x;
                    int original = (src[i] >> shift) & 0xFF;
                    int value = clamp(original + amountF * (original - acc));
                    dst[i] = (dst[i] & ~(0xFF << shift)) | (value << shift);
                }
            }
        }
        return dst;
    }

    private static void lutInPlace(Bitmap bitmap, LocketCubeLut lut) {
        int width = bitmap.getWidth();
        int[] row = new int[width];
        for (int y = 0; y < bitmap.getHeight(); y++) {
            bitmap.getPixels(row, 0, width, 0, y, width, 1);
            for (int x = 0; x < width; x++) {
                int argb = row[x];
                row[x] = (argb & 0xFF000000) | lut.map((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF);
            }
            bitmap.setPixels(row, 0, width, 0, y, width, 1);
        }
    }

    private static void mosaicInPlace(Bitmap bitmap, int tiles, int[] palette) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        mosaicPixels(pixels, width, height, tiles, palette);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    /** Averages square tiles across the short side and optionally maps each average to a fixed palette. */
    static void mosaicPixels(int[] pixels, int width, int height, int tiles, int[] palette) {
        double step = Math.max(1.0, Math.min(width, height) / (double) tiles);
        for (int row = 0; (int) (row * step) < height; row++) {
            int top = (int) (row * step);
            int bottom = Math.min(height, (int) ((row + 1) * step));
            for (int col = 0; (int) (col * step) < width; col++) {
                int left = (int) (col * step);
                int right = Math.min(width, (int) ((col + 1) * step));
                long alpha = 0;
                long r = 0;
                long g = 0;
                long b = 0;
                for (int y = top; y < bottom; y++) {
                    for (int x = left; x < right; x++) {
                        int argb = pixels[y * width + x];
                        // Palette styles average premultiplied color, so invisible pixels
                        // cannot darken a tile. The original mosaic treats input as opaque.
                        int weight = palette == null ? 255 : argb >>> 24;
                        alpha += weight;
                        r += ((argb >> 16) & 0xFF) * weight;
                        g += ((argb >> 8) & 0xFF) * weight;
                        b += (argb & 0xFF) * weight;
                    }
                }
                int count = (bottom - top) * (right - left);
                int tile = 0;
                if (alpha > 0) {
                    int red = (int) (r / alpha);
                    int green = (int) (g / alpha);
                    int blue = (int) (b / alpha);
                    int rgb = palette == null || palette.length == 0
                            ? (red << 16) | (green << 8) | blue
                            : nearestPaletteColor(red, green, blue, palette);
                    tile = ((int) (alpha / count) << 24) | rgb;
                }
                for (int y = top; y < bottom; y++) {
                    java.util.Arrays.fill(pixels, y * width + left, y * width + right, tile);
                }
            }
        }
    }

    private static int nearestPaletteColor(int red, int green, int blue, int[] palette) {
        if (palette == null || palette.length == 0) {
            return (red << 16) | (green << 8) | blue;
        }
        int closest = palette[0];
        int minDistance = Integer.MAX_VALUE;
        for (int rgb : palette) {
            int dr = red - ((rgb >> 16) & 0xFF);
            int dg = green - ((rgb >> 8) & 0xFF);
            int db = blue - (rgb & 0xFF);
            int distance = 2 * dr * dr + 4 * dg * dg + 3 * db * db;
            if (distance < minDistance) {
                minDistance = distance;
                closest = rgb;
            }
        }
        return closest;
    }

    private static void gradeLoopInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        gradePixelsInPlace(pixels, width, height, preset);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    static void gradePixelsInPlace(int[] pixels, int width, int height, Preset preset) {
        double exposure = Math.pow(2.0, preset.exposureEv + preset.postExposure);
        double[] scratchRgb = new double[3];
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int argb = pixels[row + x];
                int rgb = applyToPixelPacked(preset, (argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, x, y, width,
                        height, exposure, scratchRgb);
                pixels[row + x] = (argb & 0xFF000000) | rgb;
            }
        }
    }

    /**
     * Recovered lens warp (lens.frag): radial scale from barrel/fisheye
     * coefficients with per-channel shifted sampling for chromatic
     * aberration. Bilinear sampling, clamped to frame edges.
     */
    static float[] warpSamplePos(double fx, double fy, int width, int height, double barrel, double fisheyeK) {
        float[] out = new float[2];
        warpSamplePosInto(fx, fy, width, height, barrel, fisheyeK, out);
        return out;
    }

    /**
     * Zero-allocation variant of {@link #warpSamplePos} writing (x, y) into {@code outPos[0..1]}.
     */
    static void warpSamplePosInto(double fx, double fy, int width, int height, double barrel,
            double fisheyeK, float[] outPos) {
        double dx = fx - width / 2.0;
        double dy = fy - height / 2.0;
        double minDim = Math.min(width, height);
        double cx = dx / minDim;
        double cy = dy / minDim;
        double radiusSquared = 4.0 * (cx * cx + cy * cy);
        double scale = 1.0 + barrel * radiusSquared;
        if (fisheyeK != 0) {
            double k = Math.max(fisheyeK, -0.45);
            scale = (1.0 + k * radiusSquared) / (1.0 + 2.0 * k);
        }
        outPos[0] = (float) (width / 2.0 + scale * dx);
        outPos[1] = (float) (height / 2.0 + scale * dy);
    }

    private static void warpInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] src = new int[width * height];
        bitmap.getPixels(src, 0, width, 0, 0, width, height);
        int[] dst = warpPixels(src, width, height, preset);
        bitmap.setPixels(dst, 0, width, 0, 0, width, height);
    }

    static int[] warpPixels(int[] src, int width, int height, Preset preset) {
        int[] dst = new int[width * height];
        float[] pos = new float[2];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Metal uses pixel centers. Bilinear array indices start at zero.
                warpSamplePosInto(x + 0.5, y + 0.5, width, height, preset.barrel, preset.fisheyeK, pos);
                double shiftX = preset.ca * (x + 0.5 - width / 2.0);
                double shiftY = preset.ca * (y + 0.5 - height / 2.0);
                double sx = pos[0] - 0.5;
                double sy = pos[1] - 0.5;
                int r = sampleChannel(src, width, height, sx + shiftX, sy + shiftY, 16);
                int g = sampleChannel(src, width, height, sx, sy, 8);
                int b = sampleChannel(src, width, height, sx - shiftX, sy - shiftY, 0);
                dst[y * width + x] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }
        return dst;
    }

    private static int sampleChannel(int[] pixels, int width, int height, double fx, double fy, int shift) {
        double cx = Math.min(Math.max(fx, 0.0), width - 1.0);
        double cy = Math.min(Math.max(fy, 0.0), height - 1.0);
        int x0 = (int) Math.floor(cx);
        int y0 = (int) Math.floor(cy);
        int x1 = Math.min(x0 + 1, width - 1);
        int y1 = Math.min(y0 + 1, height - 1);
        double tx = cx - x0;
        double ty = cy - y0;
        double v00 = (pixels[y0 * width + x0] >> shift) & 0xFF;
        double v10 = (pixels[y0 * width + x1] >> shift) & 0xFF;
        double v01 = (pixels[y1 * width + x0] >> shift) & 0xFF;
        double v11 = (pixels[y1 * width + x1] >> shift) & 0xFF;
        double v = (v00 * (1 - tx) + v10 * tx) * (1 - ty) + (v01 * (1 - tx) + v11 * tx) * ty;
        return clamp(v);
    }

    /**
     * Halation/bloom/blur mix against a downscaled-upscaled copy:
     * highlights bleed (tinted red at full halation), soft areas blur
     * radially for corner/center softness.
     */
    private static void blurMixInPlace(Bitmap bitmap, Preset preset) {
        if (preset.halation <= 0 && preset.bloom <= 0 && preset.centerBlur <= 0 && preset.cornerBlur <= 0) {
            return;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int smallW = Math.max(1, width / 6);
        int smallH = Math.max(1, height / 6);
        Bitmap small = null;
        Bitmap blurred = null;
        int[] orig;
        int[] blur;
        try {
            small = Bitmap.createScaledBitmap(bitmap, smallW, smallH, true);
            blurred = Bitmap.createScaledBitmap(small, width, height, true);
            if (small != bitmap && !small.isRecycled()) {
                small.recycle();
            }
            small = null;
            orig = new int[width * height];
            blur = new int[width * height];
            bitmap.getPixels(orig, 0, width, 0, 0, width, height);
            blurred.getPixels(blur, 0, width, 0, 0, width, height);
        } finally {
            if (blurred != null && blurred != small && blurred != bitmap && !blurred.isRecycled()) {
                blurred.recycle();
            }
            if (small != null && small != bitmap && !small.isRecycled()) {
                small.recycle();
            }
        }
        blurMixPixelsInPlace(orig, blur, width, height, preset);
        bitmap.setPixels(orig, 0, width, 0, 0, width, height);
    }

    static void blurMixPixelsInPlace(int[] orig, int[] blur, int width, int height, Preset preset) {
        if (width <= 0
                || height <= 0
                || (preset.halation <= 0 && preset.bloom <= 0 && preset.centerBlur <= 0 && preset.cornerBlur <= 0)) {
            return;
        }
        double minDim = Math.min(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                int argb = orig[i];
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                double luma = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
                double dx = (x - width / 2.0) / minDim;
                double dy = (y - height / 2.0) / minDim;
                double radius = Math.sqrt(dx * dx + dy * dy) * 2.0;
                double wHal = preset.halation * smoothstep(0.70, 1.0, luma);
                double wBloom = preset.bloom * smoothstep(preset.bloomThreshold, 1.0, luma);
                double wBlur =
                        preset.centerBlur * (1.0 - Math.min(radius, 1.0)) + preset.cornerBlur * Math.min(radius, 1.0);
                double w = Math.min(1.0, wHal + wBloom + wBlur);
                if (w <= 0) {
                    continue;
                }
                int alpha = (argb >>> 24) & 0xFF;
                int br = (blur[i] >> 16) & 0xFF;
                int bg = (blur[i] >> 8) & 0xFF;
                int bb = blur[i] & 0xFF;
                // Halation tint: crimson spread scaled by wHal (neutral when wHal == 0).
                double halTint = Math.min(1.0, wHal * 2.0);
                br = clamp(br * (1.0 + 0.5 * halTint));
                bg = clamp(bg * (1.0 - 0.1 * halTint));
                bb = clamp(bb * (1.0 - 0.15 * halTint));
                orig[i] = (alpha << 24)
                        | (clamp(r + (br - r) * w) << 16)
                        | (clamp(g + (bg - g) * w) << 8)
                        | clamp(b + (bb - b) * w);
            }
        }
    }

    /**
     * Super 8 / VHS still artifacts: warm edge leak + seeded dust specks.
     */
    private static void leakDustInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        long tick = (long) Math.floor(System.currentTimeMillis() / 1000.0 * 18.0);
        double leakSeed = hash01((int) (tick & 0xFFFF), 12345);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                int argb = pixels[i];
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                if (preset.leak > 0) {
                    // Warm leak strongest at the left/top edges, seeded per tick.
                    double edge = Math.max(0.0, 1.0 - (x / (double) width * 0.7 + y / (double) height * 0.5));
                    double amount = preset.leak * edge * edge * (0.4 + 0.6 * leakSeed);
                    r = clamp(r + 90 * amount);
                    g = clamp(g + 38 * amount);
                    b = clamp(b + 8 * amount);
                }
                if (preset.dust > 0) {
                    double h = hash01(x / 3, (y / 3) + (int) (tick & 0x3FF));
                    if (h > 1.0 - 0.0022 * preset.dust) {
                        int v = h > 0.9993 ? 235 : 25;
                        r = v;
                        g = v;
                        b = v;
                    }
                }
                pixels[i] = (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    /**
     * Recovered Lofi kernel: sharpen, contrast/lift, Bayer dither quantize.
     */
    private static void lofiKernelInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] src = new int[width * height];
        bitmap.getPixels(src, 0, width, 0, 0, width, height);
        int[] dst = new int[width * height];
        int[] bayer = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
        double sharpen = 0.35;
        double contrast = preset.contrast;
        double lift = preset.brightness / 255.0;
        double steps = Math.max(1.0, preset.posterizeSteps);
        for (int y = 0; y < height; y++) {
            int row = y * width;
            int rowUp = Math.max(0, y - 1) * width;
            int rowDown = Math.min(height - 1, y + 1) * width;
            int bayerRow = (y & 3) * 4;
            for (int x = 0; x < width; x++) {
                int xLeft = Math.max(0, x - 1);
                int xRight = Math.min(width - 1, x + 1);
                int c = src[row + x];
                int rPx = src[row + xRight];
                int lPx = src[row + xLeft];
                int dPx = src[rowDown + x];
                int uPx = src[rowUp + x];
                double threshold = (bayer[bayerRow + (x & 3)] + 0.5) / 16.0;
                int outR = lofiChannel((c >> 16) & 0xFF,
                        ((rPx >> 16) & 0xFF) + ((lPx >> 16) & 0xFF) + ((dPx >> 16) & 0xFF) + ((uPx >> 16) & 0xFF),
                        sharpen, contrast, lift, steps, threshold);
                int outG = lofiChannel((c >> 8) & 0xFF,
                        ((rPx >> 8) & 0xFF) + ((lPx >> 8) & 0xFF) + ((dPx >> 8) & 0xFF) + ((uPx >> 8) & 0xFF), sharpen,
                        contrast, lift, steps, threshold);
                int outB = lofiChannel(c & 0xFF, (rPx & 0xFF) + (lPx & 0xFF) + (dPx & 0xFF) + (uPx & 0xFF), sharpen,
                        contrast, lift, steps, threshold);
                dst[row + x] = 0xFF000000 | (outR << 16) | (outG << 8) | outB;
            }
        }
        bitmap.setPixels(dst, 0, width, 0, 0, width, height);
    }

    private static int lofiChannel(int center, int neighbors, double sharpen, double contrast, double lift,
            double steps, double threshold) {
        double sharp = center + sharpen * (center - 0.25 * neighbors);
        double color = sharp / 255.0;
        color = Math.min(1.0, Math.max(0.0, (color - 0.5) * contrast + 0.5 + lift));
        double quantized = Math.floor(color * steps + threshold) / steps;
        return clamp((0.06 + 0.9 * Math.min(1.0, Math.max(0.0, quantized))) * 255.0);
    }

    private static int clamp(double value) {
        if (value < 0) {
            return 0;
        }
        return value > 255 ? 255 : (int) Math.round(value);
    }

    private static double hash01(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        h ^= h >> 16;
        return (h & 0xFFFF) / 65535.0;
    }
}

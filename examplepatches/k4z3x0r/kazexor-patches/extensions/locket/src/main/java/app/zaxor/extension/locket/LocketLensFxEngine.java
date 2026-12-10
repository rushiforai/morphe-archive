/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketLensFxEngine.java
// Java / Android API 26+ / Pure-Java Optical Lens FX (0.5x Fisheye, Portrait Bokeh, Tilt-Shift, Disposable, Auto-HDR Backlight)

package app.zaxor.extension.locket;

import android.graphics.Bitmap;

import java.util.Locale;

/**
 * Pure pixel-array optical lens FX engine wired into {@link LocketPhotoProcessor} Stage 1.
 *
 * <p>Implements 5 genuine optical algorithms with bounded memory and zero native/root dependencies:
 * <ul>
 *   <li>{@code fisheye}: 0.5x spherical barrel coordinate remap with bilinear sampling and subtle lens vignette.</li>
 *   <li>{@code portrait_bokeh}: fast O(N) separable horizontal+vertical box blur smoothly blended outside an elliptical center subject mask.</li>
 *   <li>{@code tilt_shift}: miniature selective horizontal focus band with blurred top & bottom depth planes.</li>
 *   <li>{@code disposable_lens}: soft outer-edge optical falloff + warm 1990s plastic-lens edge chromatic shift.</li>
 *   <li>{@code backlight_hdr}: local tone-mapped shadow rescue + highlight roll-off for backlit portraits.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketLensFxEngine {

    public static final String MODE_OFF = "off";
    public static final String MODE_FISHEYE = "fisheye";
    public static final String MODE_PORTRAIT_BOKEH = "portrait_bokeh";
    public static final String MODE_TILT_SHIFT = "tilt_shift";
    public static final String MODE_DISPOSABLE = "disposable_lens";
    public static final String MODE_BACKLIGHT_HDR = "backlight_hdr";

    public static final String[] MODES = {
            MODE_OFF,
            MODE_FISHEYE,
            MODE_PORTRAIT_BOKEH,
            MODE_TILT_SHIFT,
            MODE_DISPOSABLE,
            MODE_BACKLIGHT_HDR,
    };

    private LocketLensFxEngine() {
    }

    public static boolean isActive() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.OPTICAL_LENS_FX)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.OPTICAL_LENS_FX)) {
            return false;
        }
        String mode = normalizeMode(LocketPatchesSettings.getOptionString(LocketPatchOption.LENS_FX_MODE));
        return !MODE_OFF.equals(mode);
    }

    public static String normalizeMode(String raw) {
        if (raw == null) {
            return MODE_OFF;
        }
        String s = raw.trim().toLowerCase(Locale.US);
        for (String m : MODES) {
            if (m.equals(s)) {
                return m;
            }
        }
        return MODE_OFF;
    }

    /** Applies the currently configured Lens FX if enabled; returns {@code src} unchanged when OFF. */
    public static Bitmap applyLensFxIfEnabled(Bitmap src) {
        if (src == null || src.isRecycled() || !isActive()) {
            return src;
        }
        String mode = normalizeMode(LocketPatchesSettings.getOptionString(LocketPatchOption.LENS_FX_MODE));
        int strengthPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.LENS_FX_STRENGTH_PCT);
        return applyLensFx(src, mode, strengthPct);
    }

    /** Deterministic pure-Java entry point usable by both live captures, Studio previews, and JVM unit tests. */
    public static Bitmap applyLensFx(Bitmap src, String rawMode, int strengthPct) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        String mode = normalizeMode(rawMode);
        if (MODE_OFF.equals(mode)) {
            return src;
        }
        float strength = Math.max(0.20f, Math.min(1.0f, strengthPct / 100f));
        int w = src.getWidth();
        int h = src.getHeight();
        if (w < 8 || h < 8) {
            return src;
        }
        Bitmap readable = src.getConfig() == Bitmap.Config.ARGB_8888
                ? src
                : src.copy(Bitmap.Config.ARGB_8888, false);
        if (readable == null) {
            return src;
        }
        try {
            int[] inPx = new int[w * h];
            readable.getPixels(inPx, 0, w, 0, 0, w, h);
            int[] outPx;
            switch (mode) {
                case MODE_FISHEYE:
                    outPx = applyFisheyePixels(inPx, w, h, strength);
                    break;
                case MODE_PORTRAIT_BOKEH:
                    outPx = applySelectiveBlurPixels(inPx, w, h, strength, false);
                    break;
                case MODE_TILT_SHIFT:
                    outPx = applySelectiveBlurPixels(inPx, w, h, strength, true);
                    break;
                case MODE_DISPOSABLE:
                    outPx = applyDisposableLensPixels(inPx, w, h, strength);
                    break;
                case MODE_BACKLIGHT_HDR:
                    outPx = applyBacklightHdrPixels(inPx, w, h, strength);
                    break;
                default:
                    return src;
            }
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            out.setPixels(outPx, 0, w, 0, 0, w, h);
            return out;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("LensFx", "Optical Lens FX failed (" + mode + "): " + t.getMessage());
            return src;
        } finally {
            if (readable != src && !readable.isRecycled()) {
                readable.recycle();
            }
        }
    }

    /** Pure pixel-array 0.5x Fisheye barrel distortion with bilinear interpolation and corner vignette. */
    static int[] applyFisheyePixels(int[] src, int w, int h, float strength) {
        int[] out = new int[w * h];
        float cx = (w - 1) * 0.5f;
        float cy = (h - 1) * 0.5f;
        float invRx = cx > 0f ? (1f / cx) : 1f;
        float invRy = cy > 0f ? (1f / cy) : 1f;
        float k = 0.55f * strength;
        float zoom = 1f / (1f + k * 0.52f);

        for (int y = 0; y < h; y++) {
            float ny = (y - cy) * invRy;
            float ny2 = ny * ny;
            int rowOff = y * w;
            for (int x = 0; x < w; x++) {
                float nx = (x - cx) * invRx;
                float r2 = nx * nx + ny2;
                float r = (float) Math.sqrt(r2);
                // Spherical barrel warp: expand center, compress edges smoothly
                float factor = zoom * (1f + k * r2);
                float sx = cx + nx * factor * cx;
                float sy = cy + ny * factor * cy;

                int pixel = sampleBilinear(src, w, h, sx, sy);
                // Subtle circular optical corner darkening
                if (r > 0.72f) {
                    float vig = 1f - Math.min(0.65f, (r - 0.72f) * 0.85f * strength);
                    pixel = scaleRgb(pixel, vig, vig, vig);
                }
                out[rowOff + x] = pixel;
            }
        }
        return out;
    }

    /** Pure pixel-array Portrait Radial Bokeh or Tilt-Shift Miniature using separable O(N) box blur. */
    static int[] applySelectiveBlurPixels(int[] src, int w, int h, float strength, boolean tiltShift) {
        int radius = Math.max(2, Math.min(22, Math.round(Math.min(w, h) * 0.018f * strength)));
        int[] blurred = boxBlur2Pass(src, w, h, radius);
        int[] out = new int[w * h];
        float cx = (w - 1) * 0.5f;
        float cy = (h - 1) * 0.5f;
        float invRx = cx > 0f ? (1f / cx) : 1f;
        float invRy = cy > 0f ? (1f / cy) : 1f;

        for (int y = 0; y < h; y++) {
            float ny = (y - cy) * invRy;
            int rowOff = y * w;
            for (int x = 0; x < w; x++) {
                float dist;
                if (tiltShift) {
                    dist = Math.abs(ny);
                } else {
                    float nx = (x - cx) * invRx;
                    // Vertical portrait ellipse
                    dist = (float) Math.sqrt(nx * nx * 1.15f + ny * ny * 0.85f);
                }
                float focusRadius = tiltShift ? 0.24f : 0.44f;
                float feather = tiltShift ? 0.34f : 0.42f;
                float t = clamp01((dist - focusRadius) / feather);
                float blend = t * t * (3f - 2f * t) * strength;
                int idx = rowOff + x;
                out[idx] = blendRgb(src[idx], blurred[idx], blend);
            }
        }
        return out;
    }

    /** Disposable plastic lens: slight soft edge blur + warm green/amber film shift + edge RGB offset. */
    static int[] applyDisposableLensPixels(int[] src, int w, int h, float strength) {
        int radius = Math.max(1, Math.min(8, Math.round(Math.min(w, h) * 0.006f * strength)));
        int[] soft = boxBlur2Pass(src, w, h, radius);
        int[] out = new int[w * h];
        float cx = (w - 1) * 0.5f;
        float cy = (h - 1) * 0.5f;
        float invRx = cx > 0f ? (1f / cx) : 1f;
        float invRy = cy > 0f ? (1f / cy) : 1f;
        int shiftMax = Math.max(1, Math.round(w * 0.005f * strength));

        for (int y = 0; y < h; y++) {
            float ny = (y - cy) * invRy;
            int rowOff = y * w;
            for (int x = 0; x < w; x++) {
                float nx = (x - cx) * invRx;
                float r = (float) Math.sqrt(nx * nx + ny * ny);
                float edge = clamp01((r - 0.35f) / 0.75f);
                int idx = rowOff + x;
                int base = blendRgb(src[idx], soft[idx], edge * 0.58f * strength);

                // Subtle plastic-lens lateral chromatic fringe on outer edges
                int dx = Math.round(nx * shiftMax * edge);
                int rx = clampInt(x + dx, 0, w - 1);
                int bx = clampInt(x - dx, 0, w - 1);
                int rCh = (src[rowOff + rx] >>> 16) & 0xFF;
                int gCh = (base >>> 8) & 0xFF;
                int bCh = src[rowOff + bx] & 0xFF;
                int aCh = (base >>> 24) & 0xFF;

                // Subtle Kodak FunSaver warm-green tint & lifted shadows
                float vig = 1f - Math.min(0.45f, edge * edge * 0.42f * strength);
                int rr = clamp255(Math.round((rCh * 1.03f + 4f * strength) * vig));
                int gg = clamp255(Math.round((gCh * 1.04f + 5f * strength) * vig));
                int bb = clamp255(Math.round((bCh * 0.94f + 3f * strength) * vig));
                out[idx] = (aCh << 24) | (rr << 16) | (gg << 8) | bb;
            }
        }
        return out;
    }

    /** Auto-HDR Backlight Rescue: local blurred luminance shadow lift + gentle highlight roll-off. */
    static int[] applyBacklightHdrPixels(int[] src, int w, int h, float strength) {
        int radius = Math.max(4, Math.min(28, Math.round(Math.min(w, h) * 0.025f)));
        int[] localEnv = boxBlur2Pass(src, w, h, radius);
        int[] out = new int[w * h];
        for (int i = 0; i < src.length; i++) {
            int c = src[i];
            int env = localEnv[i];
            int a = (c >>> 24) & 0xFF;
            int r = (c >>> 16) & 0xFF;
            int g = (c >>> 8) & 0xFF;
            int b = c & 0xFF;

            float envLuma = (((env >>> 16) & 0xFF) * 0.299f
                    + ((env >>> 8) & 0xFF) * 0.587f
                    + (env & 0xFF) * 0.114f) / 255f;
            float pixLuma = (r * 0.299f + g * 0.587f + b * 0.114f) / 255f;

            // Lift dark backlit regions smoothly, softly compress blown highlights
            float shadowBoost = 1f + Math.max(0f, 0.58f - envLuma) * 1.35f * strength;
            float hiCompress = pixLuma > 0.78f
                    ? (1f - (pixLuma - 0.78f) * 0.42f * strength)
                    : 1f;
            float gain = shadowBoost * hiCompress;
            // Preserve slight local contrast micro-pop
            float rr = clamp255f(r * gain);
            float gg = clamp255f(g * gain);
            float bb = clamp255f(b * gain);
            out[i] = (a << 24) | (Math.round(rr) << 16) | (Math.round(gg) << 8) | Math.round(bb);
        }
        return out;
    }

    private static int[] boxBlur2Pass(int[] src, int w, int h, int radius) {
        int[] tmp = new int[w * h];
        int[] dst = new int[w * h];
        boxBlurHorizontal(src, tmp, w, h, radius);
        boxBlurVertical(tmp, dst, w, h, radius);
        boxBlurHorizontal(dst, tmp, w, h, radius);
        boxBlurVertical(tmp, dst, w, h, radius);
        return dst;
    }

    private static void boxBlurHorizontal(int[] in, int[] out, int w, int h, int r) {
        int window = r * 2 + 1;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int sr = 0, sg = 0, sb = 0;
            for (int dx = -r; dx <= r; dx++) {
                int c = in[row + clampInt(dx, 0, w - 1)];
                sr += (c >>> 16) & 0xFF;
                sg += (c >>> 8) & 0xFF;
                sb += c & 0xFF;
            }
            for (int x = 0; x < w; x++) {
                int a = (in[row + x] >>> 24) & 0xFF;
                out[row + x] = (a << 24) | ((sr / window) << 16) | ((sg / window) << 8) | (sb / window);
                int addIdx = row + clampInt(x + r + 1, 0, w - 1);
                int subIdx = row + clampInt(x - r, 0, w - 1);
                int ca = in[addIdx];
                int cs = in[subIdx];
                sr += ((ca >>> 16) & 0xFF) - ((cs >>> 16) & 0xFF);
                sg += ((ca >>> 8) & 0xFF) - ((cs >>> 8) & 0xFF);
                sb += (ca & 0xFF) - (cs & 0xFF);
            }
        }
    }

    private static void boxBlurVertical(int[] in, int[] out, int w, int h, int r) {
        int window = r * 2 + 1;
        for (int x = 0; x < w; x++) {
            int sr = 0, sg = 0, sb = 0;
            for (int dy = -r; dy <= r; dy++) {
                int c = in[clampInt(dy, 0, h - 1) * w + x];
                sr += (c >>> 16) & 0xFF;
                sg += (c >>> 8) & 0xFF;
                sb += c & 0xFF;
            }
            for (int y = 0; y < h; y++) {
                int idx = y * w + x;
                int a = (in[idx] >>> 24) & 0xFF;
                out[idx] = (a << 24) | ((sr / window) << 16) | ((sg / window) << 8) | (sb / window);
                int addY = clampInt(y + r + 1, 0, h - 1);
                int subY = clampInt(y - r, 0, h - 1);
                int ca = in[addY * w + x];
                int cs = in[subY * w + x];
                sr += ((ca >>> 16) & 0xFF) - ((cs >>> 16) & 0xFF);
                sg += ((ca >>> 8) & 0xFF) - ((cs >>> 8) & 0xFF);
                sb += (ca & 0xFF) - (cs & 0xFF);
            }
        }
    }

    private static int sampleBilinear(int[] src, int w, int h, float fx, float fy) {
        float cx = Math.max(0f, Math.min(w - 1.001f, fx));
        float cy = Math.max(0f, Math.min(h - 1.001f, fy));
        int x0 = (int) cx;
        int y0 = (int) cy;
        int x1 = Math.min(w - 1, x0 + 1);
        int y1 = Math.min(h - 1, y0 + 1);
        float dx = cx - x0;
        float dy = cy - y0;

        int c00 = src[y0 * w + x0];
        int c10 = src[y0 * w + x1];
        int c01 = src[y1 * w + x0];
        int c11 = src[y1 * w + x1];

        int a = bilerp((c00 >>> 24) & 0xFF, (c10 >>> 24) & 0xFF, (c01 >>> 24) & 0xFF, (c11 >>> 24) & 0xFF, dx, dy);
        int r = bilerp((c00 >>> 16) & 0xFF, (c10 >>> 16) & 0xFF, (c01 >>> 16) & 0xFF, (c11 >>> 16) & 0xFF, dx, dy);
        int g = bilerp((c00 >>> 8) & 0xFF, (c10 >>> 8) & 0xFF, (c01 >>> 8) & 0xFF, (c11 >>> 8) & 0xFF, dx, dy);
        int b = bilerp(c00 & 0xFF, c10 & 0xFF, c01 & 0xFF, c11 & 0xFF, dx, dy);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int bilerp(int c00, int c10, int c01, int c11, float dx, float dy) {
        float top = c00 + (c10 - c00) * dx;
        float bot = c01 + (c11 - c01) * dx;
        return clamp255(Math.round(top + (bot - top) * dy));
    }

    private static int scaleRgb(int argb, float sr, float sg, float sb) {
        int a = (argb >>> 24) & 0xFF;
        int r = clamp255(Math.round(((argb >>> 16) & 0xFF) * sr));
        int g = clamp255(Math.round(((argb >>> 8) & 0xFF) * sg));
        int b = clamp255(Math.round((argb & 0xFF) * sb));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int blendRgb(int c1, int c2, float t) {
        float inv = 1f - t;
        int a = (c1 >>> 24) & 0xFF;
        int r = clamp255(Math.round(((c1 >>> 16) & 0xFF) * inv + ((c2 >>> 16) & 0xFF) * t));
        int g = clamp255(Math.round(((c1 >>> 8) & 0xFF) * inv + ((c2 >>> 8) & 0xFF) * t));
        int b = clamp255(Math.round((c1 & 0xFF) * inv + (c2 & 0xFF) * t));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static int clampInt(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static int clamp255(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }

    private static float clamp255f(float v) {
        return v < 0f ? 0f : (v > 255f ? 255f : v);
    }
}

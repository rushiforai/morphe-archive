/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketColorToneEngine.java
// Java / Android API 26+ / Real-Time Viewfinder, Photo & Video Pro Color Tone Grading + Live 3D LUT Matrix Approximator

package app.zaxor.extension.locket;

/**
 * Computes live 4x5 color-matrix transforms for Pro Color Tone sliders
 * (Temperature, Contrast, Saturation, Film Fade) and optionally composes an affine 3x4 color-matrix
 * approximation of the active 3D `.cube` LUT so {@code TextureView.setLayerPaint} previews both
 * custom tone tuning and 3D LUTs live on the viewfinder with 0 ms latency and full Adreno Vulkan safety.
 *
 * <p>Uses pure 4x5 float-array algebra matching AOSP {@code android.graphics.ColorMatrix} bit-for-bit
 * so math is zero-overhead and 100% verifiable in pure JVM unit tests.
 */
@SuppressWarnings("unused")
public final class LocketColorToneEngine {

    private LocketColorToneEngine() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.PRO_COLOR_TONE_STUDIO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.PRO_COLOR_TONE_STUDIO);
    }

    public static boolean hasNonNeutralTone() {
        if (!isFeatureActive()) {
            return false;
        }
        int temp = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_TEMP_SHIFT);
        int contrast = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_CONTRAST_SHIFT);
        int sat = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_SATURATION_SHIFT);
        int fade = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_FADE_PCT);
        return temp != 0 || contrast != 0 || sat != 0 || fade != 0;
    }

    public static boolean shouldPreviewLutOnViewfinder() {
        return isFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TONE_LIVE_LUT_PREVIEW)
                && LocketLutEngine.isActive();
    }

    /**
     * Returns the composed 20-float {@link ColorMatrix} array for the current Pro Tone sliders
     * (or {@code null} when disabled or all sliders are neutral).
     */
    public static float[] buildActiveToneMatrix() {
        if (!hasNonNeutralTone()) {
            return null;
        }
        int temp = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_TEMP_SHIFT);
        int contrast = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_CONTRAST_SHIFT);
        int sat = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_SATURATION_SHIFT);
        int fade = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_FADE_PCT);
        return buildToneMatrix(temp, contrast, sat, fade);
    }

    /**
     * Builds a pure deterministic 20-element 4x5 ColorMatrix array:
     * <ul>
     *   <li>{@code tempShift} in {@code [-50..+50]} (cool blue <-> warm amber)</li>
     *   <li>{@code contrastShift} in {@code [-30..+50]}</li>
     *   <li>{@code satShift} in {@code [-100..+50]}</li>
     *   <li>{@code fadePct} in {@code [0..40]} (lifted matte film blacks)</li>
     * </ul>
     */
    public static float[] buildToneMatrix(int tempShift, int contrastShift, int satShift, int fadePct) {
        int t = clampInt(tempShift, -50, 50);
        int c = clampInt(contrastShift, -30, 50);
        int s = clampInt(satShift, -100, 50);
        int f = clampInt(fadePct, 0, 40);
        if (t == 0 && c == 0 && s == 0 && f == 0) {
            return null;
        }

        float[] combined = identity4x5();

        // 1. Saturation (exact AOSP ColorMatrix.setSaturation Rec.709 weights)
        if (s != 0) {
            float sat = Math.max(0f, 1.0f + (s / 100f));
            float invSat = 1f - sat;
            float rW = 0.213f * invSat;
            float gW = 0.715f * invSat;
            float bW = 0.072f * invSat;
            combined = concat4x5(new float[]{
                    rW + sat, gW, bW, 0f, 0f,
                    rW, gW + sat, bW, 0f, 0f,
                    rW, gW, bW + sat, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
            }, combined);
        }

        // 2. Temperature (warm R+, B- / cool R-, B+)
        if (t != 0) {
            float tf = t / 50f;
            float rGain = 1f + tf * 0.14f;
            float gGain = 1f + tf * 0.03f;
            float bGain = 1f - tf * 0.16f;
            float rOff = tf * 6f;
            float bOff = -tf * 6f;
            combined = concat4x5(new float[]{
                    rGain, 0f, 0f, 0f, rOff,
                    0f, gGain, 0f, 0f, 0f,
                    0f, 0f, bGain, 0f, bOff,
                    0f, 0f, 0f, 1f, 0f
            }, combined);
        }

        // 3. Contrast around midpoint 128
        if (c != 0) {
            float scale = 1f + (c / 100f);
            float translate = (1f - scale) * 128f;
            combined = concat4x5(new float[]{
                    scale, 0f, 0f, 0f, translate,
                    0f, scale, 0f, 0f, translate,
                    0f, 0f, scale, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
            }, combined);
        }

        // 4. Matte Film Fade (lifts black floor smoothly without clipping whites)
        if (f > 0) {
            float lift = (f / 40f) * 34f;
            float compress = (255f - lift) / 255f;
            combined = concat4x5(new float[]{
                    compress, 0f, 0f, 0f, lift,
                    0f, compress, 0f, 0f, lift,
                    0f, 0f, compress, 0f, lift * 1.05f,
                    0f, 0f, 0f, 1f, 0f
            }, combined);
        }

        return combined;
    }

    /**
     * Composes an optional base filter matrix + Pro Color Tone matrix + optional Live 3D LUT
     * preview matrix (when {@code includeLiveLutPreview == true} for viewfinder/video preview).
     */
    public static float[] composePreviewOrExportMatrix(float[] baseFilterMatrix, boolean includeLiveLutPreview) {
        float[] tone = buildActiveToneMatrix();
        float[] lutApprox = includeLiveLutPreview && shouldPreviewLutOnViewfinder()
                ? LocketLutEngine.extractActiveLutPreviewMatrix()
                : null;
        if (baseFilterMatrix == null && tone == null && lutApprox == null) {
            return null;
        }
        float[] result = identity4x5();
        if (baseFilterMatrix != null && baseFilterMatrix.length == 20) {
            System.arraycopy(baseFilterMatrix, 0, result, 0, 20);
        }
        if (tone != null && tone.length == 20) {
            result = concat4x5(tone, result);
        }
        if (lutApprox != null && lutApprox.length == 20) {
            result = concat4x5(lutApprox, result);
        }
        return result;
    }

    private static float[] identity4x5() {
        return new float[]{
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
        };
    }

    /** Computes {@code post * pre} matching AOSP {@code ColorMatrix.setConcat(post, pre)}. */
    static float[] concat4x5(float[] post, float[] pre) {
        float[] out = new float[20];
        for (int r = 0; r < 4; r++) {
            int ro = r * 5;
            float p0 = post[ro];
            float p1 = post[ro + 1];
            float p2 = post[ro + 2];
            float p3 = post[ro + 3];
            float p4 = post[ro + 4];
            out[ro]     = p0 * pre[0] + p1 * pre[5] + p2 * pre[10] + p3 * pre[15];
            out[ro + 1] = p0 * pre[1] + p1 * pre[6] + p2 * pre[11] + p3 * pre[16];
            out[ro + 2] = p0 * pre[2] + p1 * pre[7] + p2 * pre[12] + p3 * pre[17];
            out[ro + 3] = p0 * pre[3] + p1 * pre[8] + p2 * pre[13] + p3 * pre[18];
            out[ro + 4] = p0 * pre[4] + p1 * pre[9] + p2 * pre[14] + p3 * pre[19] + p4;
        }
        return out;
    }

    /**
     * Fits a fast affine 3x4 {@link ColorMatrix} from the 4 corners of any 3D/1D LUT cube
     * ({@code black (0,0,0)}, {@code red (1,0,0)}, {@code green (0,1,0)}, {@code blue (0,0,1)})
     * blended by {@code alpha in [0..1]}.
     */
    public static float[] approximateLutAsColorMatrix(
            float[] blackRgb,
            float[] redRgb,
            float[] greenRgb,
            float[] blueRgb,
            float alpha
    ) {
        if (blackRgb == null || redRgb == null || greenRgb == null || blueRgb == null) {
            return null;
        }
        float a = Math.max(0f, Math.min(1f, alpha));
        if (a <= 0.001f) {
            return null;
        }
        float[] raw = new float[]{
                redRgb[0] - blackRgb[0], greenRgb[0] - blackRgb[0], blueRgb[0] - blackRgb[0], 0f, blackRgb[0] * 255f,
                redRgb[1] - blackRgb[1], greenRgb[1] - blackRgb[1], blueRgb[1] - blackRgb[1], 0f, blackRgb[1] * 255f,
                redRgb[2] - blackRgb[2], greenRgb[2] - blackRgb[2], blueRgb[2] - blackRgb[2], 0f, blackRgb[2] * 255f,
                0f, 0f, 0f, 1f, 0f
        };
        float[] identity = new float[]{
                1, 0, 0, 0, 0,
                0, 1, 0, 0, 0,
                0, 0, 1, 0, 0,
                0, 0, 0, 1, 0
        };
        float[] out = new float[20];
        for (int i = 0; i < 20; i++) {
            out[i] = identity[i] + (raw[i] - identity[i]) * a;
        }
        return out;
    }

    /**
     * Inverts an affine 3x4 RGB {@code ColorMatrix} ({@code y = A*x + b}) so a live viewfinder
     * preview LUT approximation baked into {@code TextureView.getBitmap()} can be undone cleanly
     * before applying the exact 3D LUT cube on export. Returns {@code null} if near-singular.
     */
    public static float[] invertAffineColorMatrix(float[] m) {
        if (m == null || m.length != 20) {
            return null;
        }
        float a00 = m[0], a01 = m[1], a02 = m[2], b0 = m[4];
        float a10 = m[5], a11 = m[6], a12 = m[7], b1 = m[9];
        float a20 = m[10], a21 = m[11], a22 = m[12], b2 = m[14];

        float c00 = a11 * a22 - a12 * a21;
        float c01 = -(a10 * a22 - a12 * a20);
        float c02 = a10 * a21 - a11 * a20;
        float det = a00 * c00 + a01 * c01 + a02 * c02;
        if (Math.abs(det) < 0.08f) {
            return null;
        }
        float invDet = 1f / det;
        float i00 = c00 * invDet;
        float i01 = -(a01 * a22 - a02 * a21) * invDet;
        float i02 = (a01 * a12 - a02 * a11) * invDet;
        float i10 = c01 * invDet;
        float i11 = (a00 * a22 - a02 * a20) * invDet;
        float i12 = -(a00 * a12 - a02 * a10) * invDet;
        float i20 = c02 * invDet;
        float i21 = -(a00 * a21 - a01 * a20) * invDet;
        float i22 = (a00 * a11 - a01 * a10) * invDet;

        float ib0 = -(i00 * b0 + i01 * b1 + i02 * b2);
        float ib1 = -(i10 * b0 + i11 * b1 + i12 * b2);
        float ib2 = -(i20 * b0 + i21 * b1 + i22 * b2);
        return new float[]{
                i00, i01, i02, 0f, ib0,
                i10, i11, i12, 0f, ib1,
                i20, i21, i22, 0f, ib2,
                0f, 0f, 0f, 1f, 0f
        };
    }

    /** Returns the inverse of the active viewfinder 3D LUT preview matrix, or {@code null}. */
    public static float[] invertActiveLutPreviewMatrix() {
        if (!shouldPreviewLutOnViewfinder()) {
            return null;
        }
        return invertAffineColorMatrix(LocketLutEngine.extractActiveLutPreviewMatrix());
    }

    public static void resetAllSliders(android.content.Context context) {
        if (context == null) return;
        LocketPatchesSettings.setOptionInt(context, LocketPatchOption.TONE_TEMP_SHIFT, 0);
        LocketPatchesSettings.setOptionInt(context, LocketPatchOption.TONE_CONTRAST_SHIFT, 0);
        LocketPatchesSettings.setOptionInt(context, LocketPatchOption.TONE_SATURATION_SHIFT, 0);
        LocketPatchesSettings.setOptionInt(context, LocketPatchOption.TONE_FADE_PCT, 0);
        LocketGridDrawable.refreshAll();
    }

    private static int clampInt(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pure pixel-math checks for the camera film presets (no Android runtime needed).
 */
class LocketFilmStyleTest {

    @Test
    void originalLeavesPixelsUntouched() {
        int[] rgb = LocketFilmStyle.applyToPixel(
                LocketFilmStyle.presetFor("original"), 120, 90, 60, 5, 5, 11, 11);
        assertEquals(120, rgb[0]);
        assertEquals(90, rgb[1]);
        assertEquals(60, rgb[2]);
    }

    @Test
    void warmFilmRaisesRedAboveBlue() {
        int[] leica = LocketFilmStyle.applyToPixel(
                LocketFilmStyle.presetFor("leica_m6"), 128, 128, 128, 50, 50, 100, 100);
        assertTrue(leica[0] > leica[2], "leica red should exceed blue");
        int[] cool = LocketFilmStyle.applyToPixel(
                LocketFilmStyle.presetFor("digicam"), 128, 128, 128, 50, 50, 100, 100);
        assertTrue(cool[2] > cool[0], "digicam blue should exceed red");
    }

    @Test
    void vignetteDarkensCornersMoreThanCenter() {
        LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor("quicksnap");
        int[] center = LocketFilmStyle.applyToPixel(preset, 200, 200, 200, 50, 50, 100, 100);
        int[] corner = LocketFilmStyle.applyToPixel(preset, 200, 200, 200, 0, 0, 100, 100);
        assertTrue(corner[0] < center[0], "corner should be darker");
    }

    @Test
    void grainIsDeterministicAndBounded() {
        LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor("super_8");
        int[] first = LocketFilmStyle.applyToPixel(preset, 80, 80, 80, 7, 9, 100, 100);
        int[] again = LocketFilmStyle.applyToPixel(preset, 80, 80, 80, 7, 9, 100, 100);
        assertEquals(first[0], again[0]);
        for (int channel : first) {
            assertTrue(channel >= 0 && channel <= 255);
        }
    }

    @Test
    void previewTintMatchesWarmthDirection() {
        int original = LocketFilmStyle.previewTintColor(LocketFilmStyle.presetFor("original"));
        assertEquals(0, original >>> 24);
        int warm = LocketFilmStyle.previewTintColor(LocketFilmStyle.presetFor("leica_m6"));
        assertTrue((warm >>> 24) > 0 && ((warm >> 16) & 0xFF) == 255, "warm tint is reddish");
        int cool = LocketFilmStyle.previewTintColor(LocketFilmStyle.presetFor("digicam"));
        assertTrue((cool >>> 24) > 0 && (cool & 0xFF) == 255, "cool tint is bluish");
    }

    @Test
    void colorMatrixMatchesPixelMathWithoutTextureEffects() {
        // Matrix (warmth → saturation → contrast) must agree with the
        // sequential pixel math for a mode-0 (saturation-only) preset.
        LocketFilmStyle.Preset preset = new LocketFilmStyle.Preset(
                "matrix", "Matrix", 1.12, 1.0, 0, 0, 0, 0, 0, 0);
        float[] m = LocketFilmStyle.buildColorMatrix(preset);
        int r = 180;
        int g = 120;
        int b = 60;
        int[] viaMatrix = new int[]{
                clampForTest(m[0] * r + m[1] * g + m[2] * b + m[4]),
                clampForTest(m[5] * r + m[6] * g + m[7] * b + m[9]),
                clampForTest(m[10] * r + m[11] * g + m[12] * b + m[14])};
        int[] viaPixel = LocketFilmStyle.applyToPixel(
                preset, r, g, b, 50, 50, 100, 100);
        // Pixel path adds grain/vignette on top; center pixel vignette ~0,
        // grain is small, so channels must stay close.
        for (int i = 0; i < 3; i++) {
            assertTrue(Math.abs(viaMatrix[i] - viaPixel[i]) <= 14,
                    "channel " + i + ": matrix=" + viaMatrix[i] + " pixel=" + viaPixel[i]);
        }
    }

    private static int clampForTest(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }

    @Test
    void recoveredFisheyeSamplesTheCorrectRadiusWithoutDarkeningCorners() {
        LocketFilmStyle.Preset p = LocketFilmStyle.presetFor("fisheye");
        float[] half = LocketFilmStyle.warpSamplePos(540, 360, 720, 720, p.barrel, p.fisheyeK);
        assertEquals(475.14706, half[0], 0.001);
        assertEquals(360, half[1], 0.001);
        assertEquals(0, p.vignette);
        assertEquals(0, p.cornerBlur);
        assertEquals(1.5, 360 * p.ca, 0.0001);
    }

    @Test
    void fisheyePresetCarriesRecoveredRecipeValues() {
        LocketFilmStyle.Preset p = LocketFilmStyle.presetFor("fisheye");
        assertEquals(12, p.colorMode);
        assertEquals(1.12, p.saturation, 0.0001);
        assertEquals(0, p.exposureEv, 0.0001);
        assertEquals(0, p.postExposure, 0.0001);
        assertEquals(0, p.warmth, 0.0001);
        assertEquals(0, p.brightness, 0.0001);
        assertEquals(0, p.fade, 0.0001);
        assertEquals(1.0, p.clip, 0.0001);
        assertEquals(0.35, p.fisheyeK, 0.0001);
        assertEquals(0, p.barrel, 0.0001);
        assertEquals(1.0 / 240.0, p.ca, 0.0000001);
        assertEquals(0, p.centerBlur, 0.0001);
        assertEquals(0, p.cornerBlur, 0.0001);
        assertEquals(0, p.darkGrain, 0.0001);
        assertEquals(0, p.grainChroma, 0.0001);
        assertEquals(1.0, p.grainSize, 0.0001);
        assertEquals(0, p.halation, 0.0001);
        assertEquals(0, p.bloom, 0.0001);
        assertEquals(1.0, p.sharpRadius, 0.0001);
        assertEquals(0.6, p.sharpAmount, 0.0001);
        assertEquals(0.85, p.jpegQuality, 0.0001);
        assertEquals(5.1, p.grain, 0.0001);
        assertTrue(p.previewChromaticAberration);
        double[] expectedTones = {0, 0.23, 0.50, 0.78, 1};
        double[] expectedPositions = {0, 0.25, 0.50, 0.75, 1};
        assertEquals(expectedTones.length, p.tones.length);
        for (int i = 0; i < expectedTones.length; i++) {
            assertEquals(expectedTones[i], p.tones[i], 0.0001);
            assertEquals(expectedPositions[i], p.tonePositions[i], 0.0001);
        }
    }

    @Test
    void fisheyeToneCurvePassesThroughRecoveredKnots() {
        LocketFilmStyle.Preset p = LocketFilmStyle.presetFor("fisheye");
        assertEquals(0, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 0), 0.0001);
        assertEquals(0.23, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 0.25), 0.0001);
        assertEquals(0.50, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 0.5), 0.0001);
        assertEquals(0.78, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 0.75), 0.0001);
        assertEquals(1, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 1), 0.0001);
        // Piecewise-linear between knots.
        assertEquals(0.115, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 0.125), 0.0001);
        assertEquals(0.64, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 0.625), 0.0001);
        // Out-of-range clamps to end outputs.
        assertEquals(0, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, -0.5), 0.0001);
        assertEquals(1, LocketFilmStyle.applyToneCurve(p.tones, p.tonePositions, 1.5), 0.0001);
    }

    @Test
    void fisheyeGradeMatchesMode12ShaderMath() {
        // Independently computed from color.frag case 12 with saturation
        // 1.12, then the recovered tone curve (contrast 1, clip 1).
        LocketFilmStyle.Preset p = LocketFilmStyle.presetFor("fisheye");
        double[] graded = LocketFilmStyle.gradePixel(p, 64, 128, 192);
        assertEquals(48.28, graded[0], 1.5);
        assertEquals(129.37, graded[1], 1.5);
        assertEquals(212.40, graded[2], 1.5);
        // Neutral gray stays neutral under mode 12 + tone curve.
        double[] gray = LocketFilmStyle.gradePixel(p, 128, 128, 128);
        assertEquals(128.09, gray[0], 1.0);
        assertEquals(gray[0], gray[1], 0.5);
        assertEquals(gray[0], gray[2], 0.5);
    }

    @Test
    void sharpeningOvershootsAtAStepEdge() {
        int width = 5;
        int height = 5;
        int[] src = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int v = x < 2 ? 100 : 160;
                src[y * width + x] = 0xFF000000 | (v << 16) | (v << 8) | v;
            }
        }
        int[] out = LocketFilmStyle.sharpenPixels(src, width, height, 1.0, 0.6);
        int rightOfEdge = (out[2 * width + 2] >> 16) & 0xFF;
        int leftOfEdge = (out[2 * width + 1] >> 16) & 0xFF;
        assertTrue(rightOfEdge > 160, "bright side should overshoot, was " + rightOfEdge);
        assertTrue(leftOfEdge < 100, "dark side should undershoot, was " + leftOfEdge);
        // Flat area is unchanged.
        int flat = (out[2 * width + 4] >> 16) & 0xFF;
        assertEquals(160, flat);
        // Zero amount is identity.
        int[] identity = LocketFilmStyle.sharpenPixels(src, width, height, 1.0, 0);
        assertEquals(src[2 * width + 2], identity[2 * width + 2]);
    }

    @Test
    void fisheyeWarpIsSymmetricAndMagnifiesCenter() {
        // Non-square frame: mirrored points sample mirrored positions.
        float[] right = LocketFilmStyle.warpSamplePos(540, 438, 720, 876, 0, 0.35);
        float[] left = LocketFilmStyle.warpSamplePos(180, 438, 720, 876, 0, 0.35);
        assertEquals(360f, (right[0] + left[0]) / 2f, 0.001f);
        assertEquals(right[1], left[1], 0.001f);
        // One pixel right of center samples 1/1.7 px right (~1.7x center
        // magnification at k = 0.35).
        float[] nearCenter = LocketFilmStyle.warpSamplePos(361, 438, 720, 876, 0, 0.35);
        assertEquals(360.58824f, nearCenter[0], 0.001f);
        // Live-preview shader shares the same radial scale.
        assertEquals(1.0f / 1.7f, LocketPreviewWarp.fisheyeScale(0.35f, 0), 0.0001f);
        assertEquals(1.0f, LocketPreviewWarp.fisheyeScale(0.35f, 2), 0.0001f);
    }

    @Test
    void fisheyeWarpKeepsCenterAndCornersFixed() {
        float[] center = LocketFilmStyle.warpSamplePos(360, 438, 720, 876, 0, 0.5);
        assertEquals(360f, center[0], 0.001f);
        assertEquals(438f, center[1], 0.001f);
        float[] corner = LocketFilmStyle.warpSamplePos(0, 0, 720, 720, 0, 0.5);
        assertEquals(0f, corner[0], 0.001f);
        assertEquals(0f, corner[1], 0.001f);
        // Edge midpoint samples inward (source radius 0.75R at output R).
        float[] edge = LocketFilmStyle.warpSamplePos(720, 360, 720, 720, 0, 0.5);
        assertEquals(630f, edge[0], 0.001f);
    }

    @Test
    void monochromeModeEqualizesChannels() {
        int[] rgb = LocketFilmStyle.applyToPixel(
                LocketFilmStyle.presetFor("kx_ilford_hp5"), 200, 120, 60, 50, 50, 100, 100);
        assertEquals(rgb[0], rgb[1]);
        assertEquals(rgb[1], rgb[2]);
    }

    @Test
    void unknownPresetFallsBackToOriginal() {
        assertEquals("original", LocketFilmStyle.presetFor("nope").id);
        assertEquals("Original", LocketFilmStyle.labelFor(null));
        assertEquals(22, LocketFilmStyle.presets().length);
    }

    @Test
    void zeroHalationBlurPresetDoesNotAddRedTint() {
        LocketFilmStyle.Preset preset = new LocketFilmStyle.Preset(
                "blur_only", "Blur Only", 1.0, 1.0, 0, 0, 0, 0, 0, 0);
        preset.halation = 0.0;
        preset.cornerBlur = 0.5;
        int width = 10;
        int height = 10;
        int gray = 0xFF000000 | (180 << 16) | (180 << 8) | 180;
        int[] orig = new int[width * height];
        int[] blur = new int[width * height];
        java.util.Arrays.fill(orig, gray);
        java.util.Arrays.fill(blur, gray);

        LocketFilmStyle.blurMixPixelsInPlace(orig, blur, width, height, preset);

        // Corner pixel (0, 0) has radius > 1.0, so wBlur = cornerBlur = 0.5 and wHal = 0.
        int corner = orig[0];
        int r = (corner >> 16) & 0xFF;
        int g = (corner >> 8) & 0xFF;
        int b = corner & 0xFF;
        assertEquals(g, b, "G and B must remain equal when halation == 0");
        assertEquals(180, r);
        assertEquals(180, g);
        assertEquals(180, b);
    }

    @Test
    void positiveHalationStillAddsWarmHighlightTint() {
        LocketFilmStyle.Preset preset = new LocketFilmStyle.Preset(
                "hal_only", "Halation Only", 1.0, 1.0, 0, 0, 0, 0, 0, 0);
        preset.halation = 0.55;
        int width = 5;
        int height = 5;
        int brightGray = 0xFF000000 | (230 << 16) | (230 << 8) | 230;
        int[] orig = new int[width * height];
        int[] blur = new int[width * height];
        java.util.Arrays.fill(orig, brightGray);
        java.util.Arrays.fill(blur, brightGray);

        LocketFilmStyle.blurMixPixelsInPlace(orig, blur, width, height, preset);

        int center = orig[2 * width + 2];
        int r = (center >> 16) & 0xFF;
        int g = (center >> 8) & 0xFF;
        int b = center & 0xFF;
        assertTrue(r > g && g > b,
                "positive halation on bright pixel should warm highlights: r=" + r + " g=" + g + " b=" + b);
    }

    @Test
    void fisheyeRenderEffectReflectionResolvesRuntimeShaderMethods() {
        assertTrue(
                LocketFilmStyle.hasFisheyeRenderEffectHandles(),
                "RuntimeShader.setFloatUniform and RenderEffect.createRuntimeShaderEffect handles must resolve");
    }
}

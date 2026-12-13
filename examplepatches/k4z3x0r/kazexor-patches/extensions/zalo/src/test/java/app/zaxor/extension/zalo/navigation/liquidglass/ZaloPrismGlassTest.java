package app.zaxor.extension.zalo.navigation.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ZaloPrismGlassTest {

    @Test
    public void samplingPaddingIs16PxAlignedWithMinimum32Px() {
        assertEquals(32, LiquidGlassView.computeSamplingPaddingPx(0f));
        assertEquals(32, LiquidGlassView.computeSamplingPaddingPx(8f));
        assertEquals(48, LiquidGlassView.computeSamplingPaddingPx(12f));
        assertEquals(80, LiquidGlassView.computeSamplingPaddingPx(24f));
    }

    @Test
    public void backdropVerticalClampGuardsTopAndNearestEdges() {
        assertEquals(0f, LiquidGlassView.computeBackdropOffsetY(-40f, true, false, 1000, 120), 0.001f);
        assertEquals(880f, LiquidGlassView.computeBackdropOffsetY(950f, true, false, 1000, 120), 0.001f);
        assertEquals(300f, LiquidGlassView.computeBackdropOffsetY(300f, true, false, 1000, 120), 0.001f);
        assertEquals(0f, LiquidGlassView.computeBackdropOffsetY(-25f, false, true, 1000, 120), 0.001f);
        assertEquals(-25f, LiquidGlassView.computeBackdropOffsetY(-25f, false, false, 1000, 120), 0.001f);
    }

    @Test
    public void nonOverlappingHeadersSkipBackdropCaptureWhileOverlappingDocksCapture() {
        // Header sitting above backdrop source without edge clamping -> never teleports content upward
        assertFalse(LiquidGlassView.shouldSampleBackdrop(-140f, false, false, 2000, 120));
        assertFalse(LiquidGlassView.shouldSampleBackdrop(-120f, false, false, 2000, 120));
        // Composer sitting completely below backdrop source -> never teleports bottom edge
        assertFalse(LiquidGlassView.shouldSampleBackdrop(2000f, false, false, 2000, 120));
        // Bottom dock overlapping pager -> captures live backdrop
        assertTrue(LiquidGlassView.shouldSampleBackdrop(1820f, false, false, 2000, 156));
        // Partial overlap at top -> captures real intersecting strip
        assertTrue(LiquidGlassView.shouldSampleBackdrop(-40f, false, false, 2000, 120));
        // Explicit edge-clamp mode still samples when requested
        assertTrue(LiquidGlassView.shouldSampleBackdrop(-140f, true, false, 2000, 120));
        assertTrue(LiquidGlassView.shouldSampleBackdrop(-140f, false, true, 2000, 120));
        // Degenerate zero dimensions never sample
        assertFalse(LiquidGlassView.shouldSampleBackdrop(0f, false, false, 0, 120));
        assertFalse(LiquidGlassView.shouldSampleBackdrop(0f, false, false, 2000, 0));
    }

    @Test
    public void prismShaderDefinesKazeXorUniformsAndThermalQualityTiers() {
        assertTrue(PrismOpticsRenderer.KAZEXOR_PRISM_AGSL.contains("uniform shader uBackdrop;"));
        assertTrue(PrismOpticsRenderer.KAZEXOR_PRISM_AGSL.contains("uniform float  uCauchySplit;"));
        assertTrue(PrismOpticsRenderer.KAZEXOR_PRISM_AGSL.contains("uniform float  uQualityTier;"));
        assertEquals(1f, PrismOpticsRenderer.resolveQualityTier(false), 0.001f);
        assertEquals(0f, PrismOpticsRenderer.resolveQualityTier(true), 0.001f);
        assertEquals(12.5f, LiquidGlassView.snapStep(12.48f, 2f), 0.001f);
        assertFalse(PrismOpticsRenderer.KAZEXOR_PRISM_AGSL.contains("shape1L"));
    }

    @Test
    public void prismShaderAvoidsVulkanUndefinedSmoothstepAndZeroPowOps() {
        // Issue #75 regression guard: Android 16 Vulkan/Adreno 830 treats smoothstep(edge0, edge1, x)
        // with edge0 >= edge1 and pow(0.0, y) as undefined (returning 0/NaN -> invisible glass).
        String agsl = PrismOpticsRenderer.KAZEXOR_PRISM_AGSL;
        assertFalse("smoothstep(1.0, -0.75, ...) is UB on Vulkan/SkSL",
            agsl.contains("smoothstep(1.0, -0.75"));
        assertTrue("Edge alpha must use ascending smoothstep(-0.75, 1.0, sdf)",
            agsl.contains("1.0 - smoothstep(-0.75, 1.0, sdf)"));
        assertFalse("Fresnel must avoid pow(0.0, 4.0) UB",
            agsl.contains("pow(rimWeight, 4.0)"));
        assertTrue("Rim bend power must guard rimWeight <= 0.0001",
            agsl.contains("rimWeight <= 0.0001"));
        assertTrue("Key specular power must guard keyAlign > 0.0001",
            agsl.contains("keyAlign > 0.0001"));
        assertTrue("Adaptive luminance boost must use ascending smoothstep(0.55, 0.96, luma)",
            agsl.contains("smoothstep(0.55, 0.96, luma)"));
        assertTrue("Light-mode adaptive boost must use ascending smoothstep(0.06, 0.45, luma)",
            agsl.contains("1.0 - smoothstep(0.06, 0.45, luma)"));
    }

    @Test
    public void adaptiveLuminanceTintPreservesCrystalClarityAndVeilsGlaringBackdrops() {
        // Dark glass over AMOLED black (luma=0.0): zero extra veil -> stays ultra-clear crystal.
        assertEquals(0.18f, PrismOpticsRenderer.computeAdaptiveTintAlpha(0.18f, 0.0f, true), 0.001f);
        // Dark glass over mid-dark content (luma=0.50): still zero extra veil.
        assertEquals(0.18f, PrismOpticsRenderer.computeAdaptiveTintAlpha(0.18f, 0.50f, true), 0.001f);
        // Dark glass over glaring white photo (luma=1.0): smoothly veils by +0.24 -> 0.42 for crisp white icons.
        assertEquals(0.42f, PrismOpticsRenderer.computeAdaptiveTintAlpha(0.18f, 1.0f, true), 0.001f);

        // Light glass over bright feed (luma=0.95): zero extra veil -> crystal clear.
        assertEquals(0.24f, PrismOpticsRenderer.computeAdaptiveTintAlpha(0.24f, 0.95f, false), 0.001f);
        // Light glass over deep dark photo (luma=0.0): smoothly frosts by +0.22 -> 0.46 for crisp dark icons.
        assertEquals(0.46f, PrismOpticsRenderer.computeAdaptiveTintAlpha(0.24f, 0.0f, false), 0.001f);
    }

    @Test
    public void scrollLinkedKeyLightVectorSweepsSmoothlyAndStaysUnitLength() {
        float[] rest = LiquidGlassView.computeKeyLightVector(0f);
        assertEquals(0.866f, rest[0], 0.001f);
        assertEquals(0.500f, rest[1], 0.001f);

        float[] up = LiquidGlassView.computeKeyLightVector(1f);
        float[] down = LiquidGlassView.computeKeyLightVector(-1f);
        assertEquals(1.0f, up[0] * up[0] + up[1] * up[1], 0.001f);
        assertEquals(1.0f, down[0] * down[0] + down[1] * down[1], 0.001f);
        assertTrue("Upward scroll must tilt key light steeper than resting 30 deg", up[1] > rest[1]);
        assertTrue("Downward scroll must tilt key light shallower than resting 30 deg", down[1] < rest[1]);
    }

    @Test
    public void api26To32FallbackSheenGeometryAndDarkTintDetectionWorkAcrossAllAndroid() {
        assertTrue(LiquidGlassView.isDarkSurfaceTint(0xEB0A0E16));
        assertTrue(LiquidGlassView.isDarkSurfaceTint(0x4812161E));
        assertFalse(LiquidGlassView.isDarkSurfaceTint(0xEBF8FBFF));
        assertFalse(LiquidGlassView.isDarkSurfaceTint(0x60FFFFFF));

        float[] rest = LiquidGlassView.computeFallbackSheenEndpoints(800f, 120f, 0f);
        float[] up = LiquidGlassView.computeFallbackSheenEndpoints(800f, 120f, 1f);
        assertEquals(4, rest.length);
        assertEquals(800f, rest[0] + rest[2], 0.01f);
        assertEquals(120f, rest[1] + rest[3], 0.01f);
        assertTrue("Fallback sheen gradient must rotate on scroll", Math.abs(up[1] - rest[1]) > 10f);
    }
}

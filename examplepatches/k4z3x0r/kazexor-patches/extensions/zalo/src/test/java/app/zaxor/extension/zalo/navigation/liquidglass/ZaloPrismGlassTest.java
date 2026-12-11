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
    }
}

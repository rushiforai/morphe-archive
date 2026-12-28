package org.ungoogled.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TurnPreviewFixesTest {

    private static double wrap180(double deg) {
        double d = deg;
        while (d > 180.0) d -= 360.0;
        while (d <= -180.0) d += 360.0;
        return d;
    }

    // Fix 1: M_STRAIGHT must never chain.
    @Test
    public void isChainableNext_rejectsStraight_acceptsTurns() {
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_STRAIGHT));
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_DEPART));
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_ROUNDABOUT));
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_UTURN_LEFT));
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_UTURN_RIGHT));
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_DESTINATION));
        assertFalse(TurnPreviewData.isChainableNext(TurnPreviewData.M_DESTINATION_RIGHT));
        assertTrue(TurnPreviewData.isChainableNext(TurnPreviewData.M_LEFT));
        assertTrue(TurnPreviewData.isChainableNext(TurnPreviewData.M_RIGHT));
        assertTrue(TurnPreviewData.isChainableNext(TurnPreviewData.M_SLIGHT_LEFT));
        assertTrue(TurnPreviewData.isChainableNext(TurnPreviewData.M_SHARP_RIGHT));
    }

    // Fix 2: safe shift keeps hairpin drawing inside the box.
    @Test
    public void computeSafeTurnShiftX_insideBoxZero_overflowsShiftedInward() {
        assertEquals(0f, TurnPreviewRenderer.computeSafeTurnShiftX(-10f, 30f, 50f), 0.0001f);
        float right = TurnPreviewRenderer.computeSafeTurnShiftX(-10f, 60f, 50f);
        assertTrue("expected negative shift, got " + right, right < 0f);
        assertTrue(60f + right <= 46.01f);
        float left = TurnPreviewRenderer.computeSafeTurnShiftX(-60f, 10f, 50f);
        assertTrue("expected positive shift, got " + left, left > 0f);
        assertTrue(-60f + left >= -46.01f);
    }

    private static double[][] buildSparseRing(double segM, double radiusM) {
        double stepDeg = 2.0 * Math.asin(Math.min(1.0, segM / (2.0 * radiusM))) * 180.0 / Math.PI;
        int ringN = Math.max(4, (int) Math.round(150.0 / stepDeg) + 1);
        double ex = Math.sin(300.0 * Math.PI / 180.0) * 10.0;
        double ey = Math.cos(300.0 * Math.PI / 180.0) * 10.0;
        int total = ringN + 6;
        double[] xs = new double[total];
        double[] ys = new double[total];
        for (int i = 0; i < ringN; i++) {
            double a = (-90.0 + i * (150.0 / (ringN - 1))) * Math.PI / 180.0;
            xs[i] = radiusM * Math.cos(a);
            ys[i] = radiusM * Math.sin(a);
        }
        double lastE = xs[ringN - 1];
        double lastN = ys[ringN - 1];
        for (int j = 1; j <= 6; j++) {
            xs[ringN - 1 + j] = lastE + ex * j;
            ys[ringN - 1 + j] = lastN + ey * j;
        }
        return new double[][] {xs, ys};
    }

    // Fix 3: sparse large ring must not exit early; long straight exit still found.
    @Test
    public void findRoundaboutExitSample_sparseLargeRing_noEarlyExit() {
        double[][] ring12 = buildSparseRing(12.0, 80.0);
        double[][] ring24 = buildSparseRing(24.0, 80.0);
        int exit12 = TurnPreviewData.findRoundaboutExitSample(
                ring12[0], ring12[1], ring12[0].length, 0.0, false);
        int exit24 = TurnPreviewData.findRoundaboutExitSample(
                ring24[0], ring24[1], ring24[0].length, 0.0, false);
        assertTrue("seg12 exitIdx=" + exit12,
                exit12 >= ring12[0].length - 8 && exit12 <= ring12[0].length - 7);
        assertTrue("seg24 exitIdx=" + exit24,
                exit24 >= ring24[0].length - 8 && exit24 <= ring24[0].length - 7);
        // Sparse exit bearing must be near the true 240 deg sweep (was 115 deg pre-fix).
        double outB = Math.toDegrees(Math.atan2(
                ring24[0][exit24 + 1] - ring24[0][exit24],
                ring24[1][exit24 + 1] - ring24[1][exit24]));
        while (outB < 0.0) outB += 360.0;
        while (outB >= 360.0) outB -= 360.0;
        double sweep24 = 180.0 - wrap180(outB);
        while (sweep24 <= 0.0) sweep24 += 360.0;
        while (sweep24 > 360.0) sweep24 -= 360.0;
        assertTrue("sweep24=" + sweep24 + " outB=" + outB,
                sweep24 >= 225.0 && sweep24 <= 245.0);
    }

    @Test
    public void findRoundaboutExitSample_longStraightTail_stillExits() {
        // Dense small ring (8m steps) + 30m straight tail: the sparse branch (firstSeg >= 22)
        // must fire on the tail and return its first vertex.
        double[][] ring = buildSparseRing(8.0, 25.0);
        int ringN = ring[0].length - 6;
        double ex = Math.sin(300.0 * Math.PI / 180.0) * 30.0;
        double ey = Math.cos(300.0 * Math.PI / 180.0) * 30.0;
        double lastE = ring[0][ringN - 1];
        double lastN = ring[1][ringN - 1];
        for (int j = 1; j <= 6; j++) {
            ring[0][ringN - 1 + j] = lastE + ex * j;
            ring[1][ringN - 1 + j] = lastN + ey * j;
        }
        int exit = TurnPreviewData.findRoundaboutExitSample(
                ring[0], ring[1], ring[0].length, 0.0, false);
        assertEquals(ringN - 1, exit);
    }

    // Fix 4: shaped U-turn mapping is continuous + monotonic for single-centerline.
    @Test
    public void mapShapedUturnVehDispS_singleCenterline_continuousAndMonotonic() {
        float startCum = 0f, routeEndCum = 200f;
        float anchorS = 100f, exitS = 100f; // single centerline: anchor == exit
        float dispAnchorS = 305.8f, dispExitS = 323.9f, dispTotalS = 629.7f;
        float pxPerM = 1.3f;
        float prev = Float.NEGATIVE_INFINITY;
        for (float vehCum = 50f; vehCum <= 150.01f; vehCum += 1f) {
            float s = TurnPreviewMapRenderer.mapShapedUturnVehDispS(
                    vehCum, startCum, routeEndCum, anchorS, exitS,
                    dispAnchorS, dispExitS, dispTotalS, pxPerM);
            assertTrue("non-monotonic at vehCum=" + vehCum + " s=" + s + " prev=" + prev,
                    s >= prev - 0.0001f);
            if (prev != Float.NEGATIVE_INFINITY) {
                float jump = s - prev;
                assertTrue("jump too large at vehCum=" + vehCum + " jump=" + jump, jump <= 4.0f);
            }
            prev = s;
        }
        float atAnchor = TurnPreviewMapRenderer.mapShapedUturnVehDispS(
                anchorS, startCum, routeEndCum, anchorS, exitS,
                dispAnchorS, dispExitS, dispTotalS, pxPerM);
        float mid = (dispAnchorS + dispExitS) * 0.5f;
        assertEquals(mid, atAnchor, 0.5f);
    }

    @Test
    public void isExitCleared_singleCenterlineUturn_waitsPastArch() {
        TurnPreviewData.MapPreview map = new TurnPreviewData.MapPreview(
                TurnPreviewData.M_UTURN_LEFT, 0, 0, 0, 0, 0f, 115f, 0.42f,
                new int[] {0, 10, 20}, new int[] {0, 10, 0},
                new float[] {0f, 100f, 200f}, 3, 1, 1, 0, 2, false, "", false, 0, 0, 1L);
        assertFalse(TurnPreviewMapRenderer.isExitCleared(map, 0f));
        assertTrue(TurnPreviewMapRenderer.isExitCleared(map, -5f));
    }

    // Fix 5: only near-apex vertices above yClip are trimmed.
    @Test
    public void shouldTrimUturnVertex_farCurveKept_nearApexTrimmed() {
        // Far curved approach vertex, outside arc corridor: keep.
        assertFalse(TurnPreviewMapRenderer.shouldTrimUturnVertex(
                -10f, 0f, 60f, 200f, 0f, 26f));
        // Near apex, within 20m along cum: trim.
        assertTrue(TurnPreviewMapRenderer.shouldTrimUturnVertex(
                -10f, 0f, 5f, 0f, 0f, 26f));
        // Below clip line: never trim.
        assertFalse(TurnPreviewMapRenderer.shouldTrimUturnVertex(
                10f, 0f, 5f, 0f, 0f, 26f));
        // Within corridor horizontally even if far along cum: trim.
        assertTrue(TurnPreviewMapRenderer.shouldTrimUturnVertex(
                -10f, 0f, 60f, 4f, 0f, 26f));
    }

    // Fix 6: fallback pushes center into island interior; badge nudged off route.
    @Test
    public void estimateRoundaboutCenterFallback_shortFlaredArc_pushesIntoIsland() {
        // Short flared arc (Nguyen Thi Nghia exit-1 style): entry at bottom-left, exit to the right.
        double[] ringXs = {-20.0, -15.0, -6.0, 10.0};
        double[] ringYs = {2.0, -10.0, -17.0, -34.0};
        double[] outRht = new double[3];
        TurnPreviewData.estimateRoundaboutCenterFallback(ringXs, ringYs, 4, false, outRht);
        double distToP2Rht = Math.hypot(outRht[0] - (-6.0), outRht[1] - (-17.0));
        assertTrue("RHT fallback should push center off the ring, dist=" + distToP2Rht,
                distToP2Rht > 12.0);
        double[] outLht = new double[3];
        TurnPreviewData.estimateRoundaboutCenterFallback(ringXs, ringYs, 4, true, outLht);
        double distToP2Lht = Math.hypot(outLht[0] - (-6.0), outLht[1] - (-17.0));
        assertTrue("LHT fallback should push center off the ring, dist=" + distToP2Lht,
                distToP2Lht > 12.0);
    }

    @Test
    public void nudgeBadgeOffRoute_pushesBadgeAwayFromRoute() {
        float[] dx = {0f, 100f};
        float[] dy = {0f, 0f};
        float[] out = new float[2];
        TurnPreviewMapRenderer.nudgeBadgeOffRoute(50f, 2f, dx, dy, 2,
                14f, 14f, -1000f, -1000f, 1000f, 1000f, out);
        assertEquals(50f, out[0], 0.01f);
        assertTrue("badge should move off the route line, y=" + out[1], out[1] > 10f);
    }

    // Fix 7: pin headroom expands span only for visibly clipped-near-top pins.
    @Test
    public void adjustViewportForPinHeadroom_clippedPinExpanded_farPinUntouched() {
        float[] vp = {120f, 0.56f};
        TurnPreviewData.adjustViewportForPinHeadroom(50.0, vp);
        double pinSyAfter = vp[1] * 136.0 - 50.0 * (156.0 / vp[0]);
        assertTrue("span=" + vp[0] + " pinSy=" + pinSyAfter, pinSyAfter >= 29.5);
        assertTrue(vp[0] > 160f && vp[0] < 180f);

        float[] vpFar = {120f, 0.56f};
        TurnPreviewData.adjustViewportForPinHeadroom(100.0, vpFar);
        assertEquals(120f, vpFar[0], 0.0001f);
        assertEquals(0.56f, vpFar[1], 0.0001f);
    }

    // Fix 8: chevron curvature gate now 1.05 rad with tighter curb distance;
    // driven trail is preserved once the vehicle has entered the viewport.
    @Test
    public void chevronCurvatureGate_keepsSmoothCurve_blocksSharpCorner() {
        assertFalse(TurnPreviewMapRenderer.shouldSuppressChevron(0.85));
        assertTrue(TurnPreviewMapRenderer.shouldSuppressChevron(1.4));
        assertEquals(0f, TurnPreviewMapRenderer.resolveDrivenStartS(120f, true, false, 1f), 0.001f);
        assertEquals(0f, TurnPreviewMapRenderer.resolveDrivenStartS(120f, false, true, 1f), 0.001f);
        assertEquals(120f, TurnPreviewMapRenderer.resolveDrivenStartS(120f, false, false, 1f), 0.001f);
    }

    // Fix 9: cross-fade only V2 -> V2.
    @Test
    public void shouldCrossFadeToNext_onlyV2ToV2() {
        assertTrue(TurnPreviewOverlay.shouldCrossFadeToNext(true, true));
        assertFalse(TurnPreviewOverlay.shouldCrossFadeToNext(false, true));
        assertFalse(TurnPreviewOverlay.shouldCrossFadeToNext(true, false));
        assertFalse(TurnPreviewOverlay.shouldCrossFadeToNext(false, false));
    }

    // Fix 11: urgent exit arm/extra waits are tighter for close next steps.
    @Test
    public void computeExitArmTargetMs_tighterForUrgentNextStep() {
        assertEquals(875L, TurnPreviewMapRenderer.computeExitArmTargetMs(25, 10f));
        assertEquals(200L, TurnPreviewMapRenderer.computeExitExtraWaitMs(25));
        assertEquals(350L, TurnPreviewMapRenderer.computeExitArmTargetMs(10, 10f));
        assertEquals(200L, TurnPreviewMapRenderer.computeExitExtraWaitMs(10));
        assertEquals(1800L, TurnPreviewMapRenderer.computeExitArmTargetMs(100, 10f));
        assertEquals(600L, TurnPreviewMapRenderer.computeExitExtraWaitMs(100));
        assertEquals(600L, TurnPreviewMapRenderer.computeExitExtraWaitMs(0));
    }

    // Fix 12: border/divider contrast boosted only on UI/Map theme mismatch.
    @Test
    public void resolveV2Colors_boostContrastOnlyOnMismatch() {
        assertEquals(TurnPreviewRenderer.CARD_BORDER_NIGHT,
                TurnPreviewMapRenderer.resolveV2BorderColor(true, true));
        assertEquals(TurnPreviewRenderer.CARD_BORDER_DAY,
                TurnPreviewMapRenderer.resolveV2BorderColor(false, false));
        assertEquals(0x42000000,
                TurnPreviewMapRenderer.resolveV2BorderColor(true, false));
        assertEquals(0x47FFFFFF,
                TurnPreviewMapRenderer.resolveV2BorderColor(false, true));
        assertEquals(0x26FFFFFF,
                TurnPreviewMapRenderer.resolveV2DividerColor(true, true));
        assertEquals(0x26FFFFFF,
                TurnPreviewMapRenderer.resolveV2DividerColor(false, false));
        assertEquals(0x59000000,
                TurnPreviewMapRenderer.resolveV2DividerColor(true, false));
        assertEquals(0x40FFFFFF,
                TurnPreviewMapRenderer.resolveV2DividerColor(false, true));
    }
}

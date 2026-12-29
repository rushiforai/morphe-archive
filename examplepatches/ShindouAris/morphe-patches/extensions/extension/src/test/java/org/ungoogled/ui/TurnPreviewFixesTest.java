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

    private static double[][] buildCircularArc(double r, double startDeg, double endDeg, double stepDeg) {
        int n = Math.max(2, (int) Math.round(Math.abs(endDeg - startDeg) / stepDeg));
        double[] xs = new double[n + 1];
        double[] ys = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * i / n);
            xs[i] = r * Math.cos(rad);
            ys[i] = r * Math.sin(rad);
        }
        return new double[][] {xs, ys};
    }

    @Test
    public void estimateRoundaboutCenter_threeWidelySpacedPoints_keepsBothEndpoints() {
        for (boolean leftHand : new boolean[] {false, true}) {
            double[][] arc = buildCircularArc(60.0, 0.0, leftHand ? -90.0 : 90.0, 45.0);
            double[] center = new double[3];
            assertTrue(TurnPreviewData.estimateRoundaboutCenter(arc[0], arc[1], 3, leftHand, center));
            assertEquals(0.0, center[0], 0.01);
            assertEquals(0.0, center[1], 0.01);
            assertEquals(120.0, center[2], 0.01);
        }
    }

    @Test
    public void estimateRoundaboutCenter_flaredAndTailedExit3_recoversTrueCenter() {
        // Reproduce screenshot: RHT R=11.4m, ~250 deg CCW ring with 10m entry tail and CW exit flare.
        double[][] ring = buildCircularArc(11.4, -80.0, 170.0, 25.0);
        int rn = ring[0].length;
        int total = 2 + rn + 5;
        double[] xs = new double[total];
        double[] ys = new double[total];
        xs[0] = 2.0; ys[0] = -21.0;
        xs[1] = 2.0; ys[1] = -16.0;
        System.arraycopy(ring[0], 0, xs, 2, rn);
        System.arraycopy(ring[1], 0, ys, 2, rn);
        // CW exit flare curving slightly upward/right after leaving West side (-11.4, 0)
        xs[2 + rn] = -14.0; ys[2 + rn] = 3.5;
        xs[2 + rn + 1] = -18.0; ys[2 + rn + 1] = 4.2;
        xs[2 + rn + 2] = -23.0; ys[2 + rn + 2] = 4.2;
        xs[2 + rn + 3] = -29.0; ys[2 + rn + 3] = 5.5;
        xs[2 + rn + 4] = -35.0; ys[2 + rn + 4] = 7.0;

        double[] out = new double[3];
        assertTrue("RHT Exit 3 with entry/exit flares should resolve",
                TurnPreviewData.estimateRoundaboutCenter(xs, ys, total, false, out));
        double err = Math.hypot(out[0], out[1]);
        assertTrue("RHT center error=" + err + " (" + out[0] + "," + out[1] + ")", err <= 2.0);
        assertTrue("RHT diameter=" + out[2], out[2] >= 19.0 && out[2] <= 27.0);

        // LHT mirror (~250 deg CW) with entry/exit tails.
        double[] lhtXs = new double[total];
        double[] lhtYs = new double[total];
        for (int i = 0; i < total; i++) {
            lhtXs[i] = -xs[i];
            lhtYs[i] = ys[i];
        }
        double[] outLht = new double[3];
        assertTrue("LHT Exit 3 with entry/exit flares should resolve",
                TurnPreviewData.estimateRoundaboutCenter(lhtXs, lhtYs, total, true, outLht));
        double errLht = Math.hypot(outLht[0], outLht[1]);
        assertTrue("LHT center error=" + errLht + " (" + outLht[0] + "," + outLht[1] + ")", errLht <= 2.0);
        assertTrue("LHT diameter=" + outLht[2], outLht[2] >= 19.0 && outLht[2] <= 27.0);

        // Mini-roundabout (R = 4.5m, 270 deg).
        double[][] mini = buildCircularArc(4.5, -90.0, 180.0, 30.0);
        double[] outMini = new double[3];
        assertTrue("Mini-roundabout R=4.5m should resolve",
                TurnPreviewData.estimateRoundaboutCenter(mini[0], mini[1], mini[0].length, false, outMini));
        double errMini = Math.hypot(outMini[0], outMini[1]);
        assertTrue("Mini center error=" + errMini, errMini <= 1.5);
        assertTrue("Mini diameter=" + outMini[2], outMini[2] >= 7.5 && outMini[2] <= 10.5);
    }

    @Test
    public void estimateRoundaboutCenterFallback_allSweepsRhtAndLht_staysInsideIsland() {
        double[] out = new double[3];

        // RHT Exit 3 (250 deg) pure and with entry/exit tails
        double[][] rht250 = buildCircularArc(11.4, -80.0, 170.0, 25.0);
        TurnPreviewData.estimateRoundaboutCenterFallback(rht250[0], rht250[1], rht250[0].length, false, out);
        assertTrue("RHT 250deg pure fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);

        int rn = rht250[0].length;
        double[] tailedX = new double[rn + 6];
        double[] tailedY = new double[rn + 6];
        tailedX[0] = 2.0; tailedY[0] = -21.0;
        tailedX[1] = 2.0; tailedY[1] = -16.0;
        System.arraycopy(rht250[0], 0, tailedX, 2, rn);
        System.arraycopy(rht250[1], 0, tailedY, 2, rn);
        tailedX[2 + rn] = -16.0; tailedY[2 + rn] = 2.0;
        tailedX[3 + rn] = -21.0; tailedY[3 + rn] = 3.0;
        tailedX[4 + rn] = -26.0; tailedY[4 + rn] = 4.0;
        tailedX[5 + rn] = -31.0; tailedY[5 + rn] = 5.0;
        TurnPreviewData.estimateRoundaboutCenterFallback(tailedX, tailedY, tailedX.length, false, out);
        assertTrue("RHT 250deg tailed fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);

        // LHT Exit 3 (270 deg CW)
        double[][] lht270 = buildCircularArc(11.4, 270.0, 0.0, 25.0);
        TurnPreviewData.estimateRoundaboutCenterFallback(lht270[0], lht270[1], lht270[0].length, true, out);
        assertTrue("LHT 270deg fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);

        // RHT & LHT Exit 2 (180 deg)
        double[][] rht180 = buildCircularArc(11.4, -90.0, 90.0, 25.0);
        TurnPreviewData.estimateRoundaboutCenterFallback(rht180[0], rht180[1], rht180[0].length, false, out);
        assertTrue("RHT 180deg fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);

        double[][] lht180 = buildCircularArc(11.4, 270.0, 90.0, 25.0);
        TurnPreviewData.estimateRoundaboutCenterFallback(lht180[0], lht180[1], lht180[0].length, true, out);
        assertTrue("LHT 180deg fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);

        // RHT U-turn (340 deg & 360 deg)
        double[][] ut340 = buildCircularArc(12.0, -90.0, 250.0, 25.0);
        TurnPreviewData.estimateRoundaboutCenterFallback(ut340[0], ut340[1], ut340[0].length, false, out);
        assertTrue("RHT 340deg fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);

        double[][] ut360 = buildCircularArc(12.0, -90.0, 270.0, 25.0);
        TurnPreviewData.estimateRoundaboutCenterFallback(ut360[0], ut360[1], ut360[0].length, false, out);
        assertTrue("RHT 360deg fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);

        // RHT Exit 1 (90 deg)
        double[][] rht90 = buildCircularArc(11.4, -90.0, 0.0, 15.0);
        TurnPreviewData.estimateRoundaboutCenterFallback(rht90[0], rht90[1], rht90[0].length, false, out);
        assertTrue("RHT 90deg fallback off-center: (" + out[0] + "," + out[1] + ")",
                Math.hypot(out[0], out[1]) <= 3.0);
    }

    @Test
    public void nudgeBadgeOffRoute_surroundedSmallRing_keepsCenter() {
        float[] out = new float[2];

        // Small 270 deg C-ring (R=8.0 dp and R=12.7 dp)
        for (double r : new double[] {8.0, 12.7}) {
            double[][] cRing = buildCircularArc(r, -90.0, 180.0, 15.0);
            float[] rx = new float[cRing[0].length];
            float[] ry = new float[cRing[1].length];
            for (int i = 0; i < rx.length; i++) {
                rx[i] = (float) cRing[0][i];
                ry[i] = (float) cRing[1][i];
            }
            TurnPreviewMapRenderer.nudgeBadgeOffRoute(0f, 0f, rx, ry, rx.length,
                    13.0f, 14.0f, -1000f, -1000f, 1000f, 1000f, out);
            assertEquals("R=" + r + " C-ring X should not nudge", 0f, out[0], 0.01f);
            assertEquals("R=" + r + " C-ring Y should not nudge", 0f, out[1], 0.01f);
        }

        // 180 deg semicircle (R=8.0 dp) + straight entry/exit arms
        double[][] semi = buildCircularArc(8.0, -90.0, 90.0, 15.0);
        int sn = semi[0].length;
        float[] sx = new float[sn + 2];
        float[] sy = new float[sn + 2];
        sx[0] = 0f; sy[0] = -30f;
        for (int i = 0; i < sn; i++) {
            sx[i + 1] = (float) semi[0][i];
            sy[i + 1] = (float) semi[1][i];
        }
        sx[sn + 1] = 0f; sy[sn + 1] = 30f;
        TurnPreviewMapRenderer.nudgeBadgeOffRoute(0f, 0f, sx, sy, sx.length,
                13.0f, 14.0f, -1000f, -1000f, 1000f, 1000f, out);
        assertEquals(0f, out[0], 0.01f);
        assertEquals(0f, out[1], 0.01f);

        // 360 deg ring (R=6.0 dp)
        double[][] full = buildCircularArc(6.0, -90.0, 270.0, 15.0);
        float[] fx = new float[full[0].length];
        float[] fy = new float[full[1].length];
        for (int i = 0; i < fx.length; i++) {
            fx[i] = (float) full[0][i];
            fy[i] = (float) full[1][i];
        }
        TurnPreviewMapRenderer.nudgeBadgeOffRoute(0f, 0f, fx, fy, fx.length,
                13.0f, 14.0f, -1000f, -1000f, 1000f, 1000f, out);
        assertEquals(0f, out[0], 0.01f);
        assertEquals(0f, out[1], 0.01f);

        // 1-sided flared arc below (0, 0) must still nudge upward away from the route
        float[] ax = {-20f, -10f, 0f, 10f, 20f};
        float[] ay = {-8f, -5f, -4f, -5f, -8f};
        TurnPreviewMapRenderer.nudgeBadgeOffRoute(0f, 0f, ax, ay, ax.length,
                13.0f, 14.0f, -1000f, -1000f, 1000f, 1000f, out);
        assertTrue("1-sided arc should still nudge upward, y=" + out[1], out[1] > 5f);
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

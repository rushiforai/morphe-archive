package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.graphics.*;
import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.RecordingCanvas;
import dev.abotmaker.ramblerenhancements.RamblerWaveformSettings.SettingsSnapshot;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBorderWaveformRendererTest {
    private static final RectF H_PILL = new RectF(16f, 16f, 576f, 128f);
    private static final RectF V_PILL = new RectF(16f, 16f, 128f, 496f);
    private static final RectF CIRCLE = new RectF(16f, 16f, 128f, 128f);
    private static final int ACCENT = Color.parseColor("#4285F4");

    private static SettingsSnapshot snap(String l, String p, String lc, String pc, String glow, float dot, float gi, float vr) {
        return new SettingsSnapshot(l, p, lc, pc, glow, dot, gi, vr);
    }

    private static boolean drawN(RamblerBorderWaveformRenderer r, Canvas c, RectF b, float rad, boolean dark, int acc, SettingsSnapshot s, int st, float lvl, boolean rm, long t0, int n) {
        boolean p = false; for (int f = 0; f < n; f++) p = r.drawBorder(c, b, rad, 2f, dark, acc, s, st, 1f / 60f, lvl, rm, t0 + f * 16L); return p;
    }

    @Test public void allNineListeningStylesRenderOnHorizontalVerticalPillAndCircle() {
        RectF[] contours = {H_PILL, V_PILL, CIRCLE}; String[] names = {"horizontal_pill", "vertical_pill", "circle"};
        assertEquals(29, RamblerTestFixtures.ALL_LISTENING_STYLES.length);
        for (String style : RamblerTestFixtures.ALL_LISTENING_STYLES) {
            for (int c = 0; c < contours.length; c++) {
                for (boolean dark : new boolean[]{true, false}) {
                    RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
                    SettingsSnapshot s = snap(style, RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.2f, 1.2f, 1.1f);
                    RecordingCanvas cv = new RecordingCanvas();
                    String ctx = style + "/" + names[c] + "/dark=" + dark;
                    assertTrue(ctx, drawN(r, cv, contours[c], 56f, dark, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.72f, false, 1016L, 12));
                    assertTrue(ctx, cv.drawOps > 0);
                    assertTrue(ctx, r.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, 1016L + 11 * 16L));
                }
            }
        }
    }

    @Test public void allSevenProcessingStylesRenderOnHorizontalVerticalPillAndCircle() {
        RectF[] contours = {H_PILL, V_PILL, CIRCLE}; String[] names = {"horizontal_pill", "vertical_pill", "circle"};
        assertEquals(27, RamblerTestFixtures.ALL_PROCESSING_STYLES.length);
        for (String style : RamblerTestFixtures.ALL_PROCESSING_STYLES) {
            for (int c = 0; c < contours.length; c++) {
                for (boolean dark : new boolean[]{true, false}) {
                    RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
                    SettingsSnapshot s = snap(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, style, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 3.5f, 1.3f, 1.0f);
                    RecordingCanvas cv = new RecordingCanvas();
                    String ctx = style + "/" + names[c] + "/dark=" + dark;
                    assertTrue(ctx, drawN(r, cv, contours[c], 56f, dark, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 0f, false, 2016L, 12));
                    assertTrue(ctx, cv.drawOps > 0);
                    assertTrue(ctx, r.isAnimating(RamblerBorderWaveformRenderer.STAGE_PROCESSING, 2016L + 11 * 16L));
                }
            }
        }
    }

    @Test public void rendersCleanlyOnRealBitmapCanvasForPillAndCircle() {
        RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
        SettingsSnapshot s = snap(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1f, 1f);
        Bitmap pb = Bitmap.createBitmap(600, 160, Bitmap.Config.ARGB_8888);
        assertTrue(drawN(r, new Canvas(pb), H_PILL, 56f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.8f, false, 1000L, 10));
        pb.recycle();
        Bitmap ob = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
        Canvas oc = new Canvas(ob);
        assertTrue(drawN(r, oc, CIRCLE, 56f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 0f, false, 2000L, 10));
        r.triggerCommitSweep(2200L);
        assertTrue(r.drawBorder(oc, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 1f / 60f, 0f, false, 2280L));
        ob.recycle();
    }

    @Test public void respectsCustomColorsHexDefaultAndThemeAutoAcrossDarkAndLight() {
        String emerald = "#34D399", coral = "#FF614F", violet = "#A78BFA";
        SettingsSnapshot emSnap = snap(RamblerWaveformSettings.LISTENING_STOCK, RamblerWaveformSettings.PROCESSING_SWEEP, emerald, violet, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1.2f, 1f);
        RecordingCanvas ec = new RecordingCanvas();
        drawN(new RamblerBorderWaveformRenderer(), ec, H_PILL, 56f, true, ACCENT, emSnap, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.5f, false, 1000L, 10);
        assertTrue(ec.observedRgbColors.contains(Color.parseColor(emerald) & 0x00FFFFFF));

        RecordingCanvas vc = new RecordingCanvas();
        drawN(new RamblerBorderWaveformRenderer(), vc, CIRCLE, 56f, true, ACCENT, emSnap, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 0f, false, 1000L, 10);
        assertTrue(vc.observedRgbColors.contains(Color.parseColor(violet) & 0x00FFFFFF));

        int customAccent = Color.parseColor(coral);
        SettingsSnapshot autoSnap = snap(RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.COLOR_THEME_AUTO, RamblerWaveformSettings.COLOR_THEME_AUTO, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1f, 1f);
        for (boolean dark : new boolean[]{true, false}) {
            RecordingCanvas ac = new RecordingCanvas(); RamblerBorderWaveformRenderer ar = new RamblerBorderWaveformRenderer();
            assertTrue(drawN(ar, ac, H_PILL, 56f, dark, customAccent, autoSnap, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.6f, false, 1000L, 10));
            assertTrue(ac.observedRgbColors.contains(customAccent & 0x00FFFFFF));
            RecordingCanvas zc = new RecordingCanvas();
            assertTrue(ar.drawBorder(zc, H_PILL, 56f, 2f, dark, 0, autoSnap, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0f, false, 2000L));
            assertTrue(zc.drawOps > 0);
        }

        RecordingCanvas gc = new RecordingCanvas();
        new RamblerBorderWaveformRenderer().drawBorder(gc, CIRCLE, 56f, 2f, true, ACCENT,
                snap(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1f, 1f),
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.65f, false, 1000L);
        assertTrue(gc.sweepGradientOps > 0);

        RecordingCanvas gemC = new RecordingCanvas(); RamblerBorderWaveformRenderer gemR = new RamblerBorderWaveformRenderer();
        drawN(gemR, gemC, CIRCLE, 56f, true, ACCENT,
                snap(RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1f, 1f),
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.7f, false, 3000L, 20);
        assertTrue(gemC.sweepGradientOps > 0);
        assertEquals(1, gemR.getGradientRebuildCountForTesting());
    }

    @Test public void hexDotScopeRespectsDotSpacingDp() {
        RamblerBorderWaveformRenderer dr = new RamblerBorderWaveformRenderer(), sr = new RamblerBorderWaveformRenderer();
        RecordingCanvas dc = new RecordingCanvas(), sc = new RecordingCanvas();
        SettingsSnapshot ds = snap(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_STRIP, RamblerWaveformSettings.MIN_DOT_SPACING_DP, 0f, 1f);
        SettingsSnapshot ss = snap(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_STRIP, RamblerWaveformSettings.MAX_DOT_SPACING_DP, 0f, 1f);
        for (int f = 0; f < 10; f++) {
            dc.resetCounts(); sc.resetCounts();
            dr.drawBorder(dc, H_PILL, 56f, 2f, true, ACCENT, ds, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.6f, false, 1000L + f * 16L);
            sr.drawBorder(sc, H_PILL, 56f, 2f, true, ACCENT, ss, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.6f, false, 1000L + f * 16L);
        }
        assertTrue(dc.circleCount > sc.circleCount);
    }

    @Test public void reduceMotionRendersStaticRingWithoutSpinAndSupportsCommitSweep() {
        RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
        SettingsSnapshot s = snap(RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, RamblerWaveformSettings.PROCESSING_COMET_ORBIT, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1f, 1f);
        RecordingCanvas low = new RecordingCanvas(), high = new RecordingCanvas(), proc = new RecordingCanvas();
        assertFalse(r.drawBorder(low, H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.05f, true, 1000L));
        assertTrue(low.drawOps > 0);
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, 1000L));
        assertFalse(r.drawBorder(high, H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.95f, true, 1016L));
        assertTrue(high.drawOps > 0 && high.lastNonGlowStrokeWidth > low.lastNonGlowStrokeWidth);
        assertFalse(r.drawBorder(proc, CIRCLE, 56f, 2f, false, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0f, true, 1032L));
        assertTrue(proc.drawOps > 0);
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1032L));

        long sw = 1200L; r.triggerCommitSweep(sw);
        assertTrue(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, sw + 80L));
        RecordingCanvas swC = new RecordingCanvas(), idleC = new RecordingCanvas(), normC = new RecordingCanvas();
        assertTrue(r.drawBorder(swC, CIRCLE, 56f, 2f, false, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.4f, true, sw + 80L));
        assertTrue(swC.drawOps > 0);
        assertFalse(r.drawBorder(idleC, CIRCLE, 56f, 2f, false, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 1f / 60f, 0f, true, sw + 300L));
        assertEquals(0, idleC.drawOps);
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, sw + 300L));
        assertTrue(r.drawBorder(normC, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.5f, false, sw + 400L));
        assertTrue(normC.drawOps > 0 && r.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, sw + 400L));
    }

    @Test public void commitSweepLifecycle280msCompletesGracefullyEvenWhenIdle() {
        RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
        SettingsSnapshot s = snap(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.PROCESSING_FLOW, "#34D399", "#22D3EE", RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1.2f, 1f);
        long t0 = 5000L;
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t0));
        r.triggerCommitSweep(t0);
        for (long dt : new long[]{0L, 140L, 279L}) assertTrue(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t0 + dt));
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t0 + 280L));
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t0 + 400L));

        int cyan = Color.parseColor("#22D3EE") & 0x00FFFFFF;
        for (long dt : new long[]{0L, 70L, 160L, 250L}) {
            RecordingCanvas c = new RecordingCanvas();
            assertTrue(r.drawBorder(c, H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 1f / 60f, 0f, false, t0 + dt));
            assertTrue(c.drawOps > 0 && c.observedRgbColors.contains(cyan));
        }
        RecordingCanvas after = new RecordingCanvas();
        assertFalse(r.drawBorder(after, H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 1f / 60f, 0f, false, t0 + 280L));
        assertEquals(0, after.drawOps);
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t0 + 280L));

        r.triggerCommitSweep(9000L);
        RecordingCanvas rmc = new RecordingCanvas();
        assertTrue(r.drawBorder(rmc, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 1f / 60f, 0f, true, 9100L));
        assertTrue(rmc.drawOps > 0);
        assertFalse(r.drawBorder(new RecordingCanvas(), CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 1f / 60f, 0f, true, 9300L));
    }

    @Test public void smoothFadeInAndFadeOutToIdleAndReset() {
        RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
        SettingsSnapshot s = RamblerWaveformSettings.defaultSnapshot(); long t = 1000L;
        RecordingCanvas init = new RecordingCanvas();
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t));
        assertFalse(r.drawBorder(init, H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 1f / 60f, 0f, false, t));
        assertEquals(0, init.drawOps);

        for (int f = 0; f < 3; f++) { t += 16L; assertTrue(r.drawBorder(new RecordingCanvas(), H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.7f, false, t)); }
        assertTrue(r.getOpacityForTesting() > 0.1f && r.getOpacityForTesting() < 0.95f);
        for (int f = 0; f < 10; f++) { t += 16L; r.drawBorder(new RecordingCanvas(), H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.7f, false, t); }
        assertEquals(1.0f, r.getOpacityForTesting(), 0.001f);

        for (int f = 0; f < 4; f++) {
            t += 16L; RecordingCanvas fc = new RecordingCanvas();
            assertTrue(r.drawBorder(fc, H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 0.016f, 0f, false, t));
            assertTrue(fc.drawOps > 0 && r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t));
        }
        assertTrue(r.getOpacityForTesting() > 0.1f && r.getOpacityForTesting() < 0.9f);
        boolean last = true;
        for (int f = 0; f < 16; f++) { t += 16L; last = r.drawBorder(new RecordingCanvas(), H_PILL, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_IDLE, 0.016f, 0f, false, t); }
        assertFalse(last); assertEquals(0f, r.getOpacityForTesting(), 0.0001f); assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t));

        r.drawBorder(new RecordingCanvas(), CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.2f, 0.9f, false, t + 16L);
        r.triggerCommitSweep(t + 16L);
        assertTrue(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t + 32L));
        r.reset();
        assertEquals(0f, r.getOpacityForTesting(), 0.0001f);
        assertFalse(r.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t + 32L));
    }

    @Test public void cachedGeometryAndSweepGradientRebuildOnlyOnChange() {
        RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
        SettingsSnapshot gs = snap(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1f, 1f);
        RecordingCanvas c = new RecordingCanvas();
        for (int f = 0; f < 60; f++) assertTrue(r.drawBorder(c, H_PILL, 56f, 2f, true, ACCENT, gs, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.5f + 0.3f * (f % 2), false, 1000L + f * 16L));
        assertEquals(1, r.getGeometryRebuildCountForTesting()); assertEquals(1, r.getGradientRebuildCountForTesting());

        RectF shifted = new RectF(40f, 32f, 600f, 144f);
        r.drawBorder(c, shifted, 56f, 2f, true, ACCENT, gs, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.5f, false, 3000L);
        assertEquals(2, r.getGeometryRebuildCountForTesting()); assertEquals(2, r.getGradientRebuildCountForTesting());
        r.drawBorder(c, shifted, 24f, 2f, true, ACCENT, gs, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.5f, false, 3016L);
        assertEquals(3, r.getGeometryRebuildCountForTesting()); assertEquals(2, r.getGradientRebuildCountForTesting());
        for (int f = 0; f < 30; f++) r.drawBorder(c, shifted, 24f, 2f, true, ACCENT, gs, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0f, false, 3100L + f * 16L);
        assertEquals(3, r.getGeometryRebuildCountForTesting()); assertEquals(3, r.getGradientRebuildCountForTesting());
    }

    @Test public void outwardNormalsAlwaysPointAwayFromCenterOnPillAndCircle() {
        RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer(); float[] n = new float[2];
        float[][] normCases = {{100,0,1,0,0,-1}, {100,0,-1,0,0,-1}, {200,50,0,1,1,0}, {100,100,0,0,0,1}};
        for (float[] nc : normCases) {
            RamblerBorderWaveformRenderer.computeOutwardNormal(nc[0], nc[1], nc[2], nc[3], 100f, 50f, n);
            assertEquals(nc[4], n[0], 1e-4f); assertEquals(nc[5], n[1], 1e-4f);
        }
        RectF[] contours = {H_PILL, V_PILL, CIRCLE}; float[] radii = {56f, 56f, 999f}; boolean[] expCircle = {false, false, true};
        float[] pos = new float[2], normal = new float[2];
        for (int c = 0; c < contours.length; c++) {
            assertTrue(r.ensureGeometryForTesting(contours[c], radii[c]));
            assertEquals(expCircle[c], r.isCircleGeometryForTesting());
            float perim = r.getPerimeterLengthForTesting(); assertTrue(perim > 100f);
            float cx = contours[c].centerX(), cy = contours[c].centerY();
            for (int i = 0; i < 64; i++) {
                r.sampleContourForTesting((i / 64f) * perim, pos, normal);
                assertEquals(1.0f, (float) Math.hypot(normal[0], normal[1]), 1e-3f);
                assertTrue(normal[0] * (pos[0] - cx) + normal[1] * (pos[1] - cy) > 0f);
            }
        }
    }

    @Test public void degenerateAndDefensiveInputsNeverCrash() {
        RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
        SettingsSnapshot s = RamblerWaveformSettings.defaultSnapshot(); RecordingCanvas c = new RecordingCanvas();
        assertFalse(r.drawBorder(null, H_PILL, 28f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        RectF[] badBounds = {null, new RectF(0, 0, 0, 0), new RectF(10, 10, 11, 11), new RectF(50, 50, 10, 10), new RectF(Float.NaN, 0, 100, 50)};
        for (RectF b : badBounds) assertFalse(r.drawBorder(c, b, 4f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        assertEquals(0, c.drawOps);
        assertTrue(r.drawBorder(c, H_PILL, Float.NaN, -3f, true, 0, null, RamblerBorderWaveformRenderer.STAGE_LISTENING, Float.NaN, Float.POSITIVE_INFINITY, false, 1000L));
        assertTrue(c.drawOps > 0);
        r.reset(); assertFalse(r.isAnimating(99, 2000L));
        assertFalse(r.drawBorder(new RecordingCanvas(), H_PILL, 28f, 2f, true, ACCENT, s, -7, 0.016f, 0.5f, false, 2000L));
    }

    @Test public void aiBrandBorderStylesCacheSweepGradientsWithZeroPerFrameRebuilds() {
        String[][] pairs = {
            {RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.COLOR_BRAND_GEMINI},
            {RamblerWaveformSettings.LISTENING_CLAUDE_SPARK, RamblerWaveformSettings.COLOR_BRAND_CLAUDE},
            {RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY},
            {RamblerWaveformSettings.LISTENING_SIRI_AURA, RamblerWaveformSettings.COLOR_BRAND_SIRI},
            {RamblerWaveformSettings.LISTENING_LIQUID_GLASS, RamblerWaveformSettings.COLOR_THEME_AUTO},
            {RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.COLOR_BRAND_GEMINI},
            {RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.COLOR_BRAND_SIRI}
        };
        for (String[] pair : pairs) {
            RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
            SettingsSnapshot s = snap(pair[0], pair[0], pair[1], pair[1], RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 3.2f, 1.3f, 1.1f);
            RecordingCanvas c = new RecordingCanvas(); long t = 1000L;
            for (int f = 0; f < 20; f++) { t += 16L; assertTrue(r.drawBorder(c, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.65f, false, t)); }
            assertEquals(1, r.getGradientRebuildCountForTesting()); assertTrue(c.sweepGradientOps > 0);
            int beforeProc = r.getGradientRebuildCountForTesting(); t += 16L;
            assertTrue(r.drawBorder(c, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0f, false, t));
            int afterFirst = r.getGradientRebuildCountForTesting();
            if (RamblerWaveformSettings.isBrandColor(pair[1])) assertEquals(beforeProc, afterFirst); else assertTrue(afterFirst <= beforeProc + 1);
            for (int f = 1; f < 20; f++) { t += 16L; assertTrue(r.drawBorder(c, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0f, false, t)); }
            assertEquals(afterFirst, r.getGradientRebuildCountForTesting());
        }
    }

    @Test public void fullAreaBorderStylesCacheGradientsAndRespectColorsAndReduceMotion() {
        String[] plasmas = {RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT, RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES, RamblerWaveformSettings.LISTENING_PLASMA_HALO, RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, RamblerWaveformSettings.LISTENING_PLASMA_FLARE};
        for (String style : plasmas) {
            RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
            SettingsSnapshot s = snap(style, style, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 3.2f, 1.3f, 1.1f);
            RecordingCanvas c = new RecordingCanvas();
            for (int f = 0; f < 20; f++) assertTrue(r.drawBorder(c, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.7f, false, 4016L + f * 16L));
            assertEquals(1, r.getGradientRebuildCountForTesting()); assertTrue(c.sweepGradientOps > 0);
            int bp = r.getGradientRebuildCountForTesting();
            for (int f = 0; f < 20; f++) assertTrue(r.drawBorder(c, CIRCLE, 56f, 2f, true, ACCENT, s, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0f, false, 4336L + f * 16L));
            assertTrue(r.getGradientRebuildCountForTesting() <= bp + 1);
        }
        String emerald = "#34D399"; int emRgb = Color.parseColor(emerald) & 0x00FFFFFF;
        for (String rep : new String[]{RamblerWaveformSettings.LISTENING_MATRIX_WAVE, RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, RamblerWaveformSettings.LISTENING_SPHERE_GYRO}) {
            RamblerBorderWaveformRenderer r = new RamblerBorderWaveformRenderer();
            SettingsSnapshot cs = snap(rep, rep, emerald, emerald, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.2f, 1.2f, 1f);
            RecordingCanvas cc = new RecordingCanvas(), ac = new RecordingCanvas(), rmc = new RecordingCanvas();
            assertTrue(drawN(r, cc, H_PILL, 56f, true, ACCENT, cs, RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.7f, false, 1000L, 10));
            assertTrue(cc.observedRgbColors.contains(emRgb));
            assertTrue(drawN(r, ac, H_PILL, 56f, false, ACCENT, snap(rep, rep, RamblerWaveformSettings.COLOR_THEME_AUTO, RamblerWaveformSettings.COLOR_THEME_AUTO, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.2f, 1.2f, 1f), RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.7f, false, 1100L, 10));
            assertTrue(ac.observedRgbColors.contains(ACCENT & 0x00FFFFFF));
            assertFalse(r.drawBorder(rmc, H_PILL, 56f, 2f, true, ACCENT, cs, RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0f, true, 1200L));
            assertTrue(rmc.drawOps > 0 && !r.isAnimating(RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1200L));
        }
    }
}

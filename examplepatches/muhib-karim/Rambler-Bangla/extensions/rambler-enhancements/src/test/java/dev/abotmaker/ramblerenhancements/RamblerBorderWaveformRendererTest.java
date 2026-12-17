package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.HashSet;
import java.util.Set;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBorderWaveformRendererTest {
    private static final String[] ALL_LISTENING_STYLES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
            RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
            RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
            RamblerWaveformSettings.LISTENING_AURORA_WAVE,
            RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
            RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
            RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
            RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.LISTENING_SIRI_AURA,
            RamblerWaveformSettings.LISTENING_LIQUID_GLASS,
            RamblerWaveformSettings.LISTENING_MATRIX_WAVE,
            RamblerWaveformSettings.LISTENING_MATRIX_CORNER,
            RamblerWaveformSettings.LISTENING_MATRIX_FRAME,
            RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND,
            RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE,
            RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT,
            RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES,
            RamblerWaveformSettings.LISTENING_PLASMA_HALO,
            RamblerWaveformSettings.LISTENING_PLASMA_VORTEX,
            RamblerWaveformSettings.LISTENING_PLASMA_FLARE,
            RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI,
            RamblerWaveformSettings.LISTENING_SPHERE_MORPH,
            RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN,
            RamblerWaveformSettings.LISTENING_SPHERE_SWARM,
            RamblerWaveformSettings.LISTENING_SPHERE_GYRO,
            RamblerWaveformSettings.LISTENING_STOCK,
            RamblerWaveformSettings.LISTENING_STOCK_GRADIENT,
    };

    private static final String[] ALL_PROCESSING_STYLES = {
            RamblerWaveformSettings.PROCESSING_FLOW,
            RamblerWaveformSettings.PROCESSING_PULSE,
            RamblerWaveformSettings.PROCESSING_SWEEP,
            RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
            RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
            RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
            RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
            RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
            RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.PROCESSING_SIRI_AURA,
            RamblerWaveformSettings.PROCESSING_LIQUID_GLASS,
            RamblerWaveformSettings.PROCESSING_MATRIX_WAVE,
            RamblerWaveformSettings.PROCESSING_MATRIX_CORNER,
            RamblerWaveformSettings.PROCESSING_MATRIX_FRAME,
            RamblerWaveformSettings.PROCESSING_MATRIX_DIAMOND,
            RamblerWaveformSettings.PROCESSING_MATRIX_SPARKLE,
            RamblerWaveformSettings.PROCESSING_PLASMA_FILAMENT,
            RamblerWaveformSettings.PROCESSING_PLASMA_RIPPLES,
            RamblerWaveformSettings.PROCESSING_PLASMA_HALO,
            RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX,
            RamblerWaveformSettings.PROCESSING_PLASMA_FLARE,
            RamblerWaveformSettings.PROCESSING_SPHERE_FIBONACCI,
            RamblerWaveformSettings.PROCESSING_SPHERE_MORPH,
            RamblerWaveformSettings.PROCESSING_SPHERE_MERIDIAN,
            RamblerWaveformSettings.PROCESSING_SPHERE_SWARM,
            RamblerWaveformSettings.PROCESSING_SPHERE_GYRO,
    };

    private static final RectF HORIZONTAL_PILL = new RectF(16f, 16f, 576f, 128f);
    private static final float HORIZONTAL_PILL_RADIUS = 56f;

    private static final RectF VERTICAL_PILL = new RectF(16f, 16f, 128f, 496f);
    private static final float VERTICAL_PILL_RADIUS = 56f;

    private static final RectF CIRCULAR_ORB = new RectF(16f, 16f, 128f, 128f);
    private static final float CIRCULAR_ORB_RADIUS = 56f;

    private static final int THEME_ACCENT = Color.parseColor("#4285F4");

    @Test
    public void allNineListeningStylesRenderOnHorizontalVerticalPillAndCircle() {
        RectF[] contours = {HORIZONTAL_PILL, VERTICAL_PILL, CIRCULAR_ORB};
        float[] radii = {HORIZONTAL_PILL_RADIUS, VERTICAL_PILL_RADIUS, CIRCULAR_ORB_RADIUS};
        String[] contourNames = {"horizontal_pill", "vertical_pill", "circle"};
        boolean[] darkModes = {true, false};

        assertEquals(29, ALL_LISTENING_STYLES.length);

        for (String style : ALL_LISTENING_STYLES) {
            for (int c = 0; c < contours.length; c++) {
                for (boolean isDark : darkModes) {
                    RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
                    RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                            style,
                            RamblerWaveformSettings.PROCESSING_FLOW,
                            RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                            RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                            RamblerWaveformSettings.GLOW_LOOK_STRIP,
                            3.2f,
                            1.2f,
                            1.1f);
                    RecordingCanvas canvas = new RecordingCanvas();
                    boolean painted = false;
                    long t = 1000L;
                    for (int f = 0; f < 12; f++) {
                        t += 16L;
                        painted = renderer.drawBorder(
                                canvas,
                                contours[c],
                                radii[c],
                                2.0f,
                                isDark,
                                THEME_ACCENT,
                                snap,
                                RamblerBorderWaveformRenderer.STAGE_LISTENING,
                                1.0f / 60.0f,
                                0.72f,
                                false,
                                t);
                    }
                    String ctx = style + "/" + contourNames[c] + "/dark=" + isDark;
                    assertTrue("Expected drawBorder=true for " + ctx, painted);
                    assertTrue("Expected Canvas draw ops for " + ctx, canvas.drawOps > 0);
                    assertTrue("Expected isAnimating=true while listening for " + ctx,
                            renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, t));
                }
            }
        }
    }

    @Test
    public void allSevenProcessingStylesRenderOnHorizontalVerticalPillAndCircle() {
        RectF[] contours = {HORIZONTAL_PILL, VERTICAL_PILL, CIRCULAR_ORB};
        float[] radii = {HORIZONTAL_PILL_RADIUS, VERTICAL_PILL_RADIUS, CIRCULAR_ORB_RADIUS};
        String[] contourNames = {"horizontal_pill", "vertical_pill", "circle"};
        boolean[] darkModes = {true, false};

        assertEquals(27, ALL_PROCESSING_STYLES.length);

        for (String style : ALL_PROCESSING_STYLES) {
            for (int c = 0; c < contours.length; c++) {
                for (boolean isDark : darkModes) {
                    RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
                    RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                            style,
                            RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                            RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                            RamblerWaveformSettings.GLOW_LOOK_IOS_HALO,
                            3.5f,
                            1.3f,
                            1.0f);
                    RecordingCanvas canvas = new RecordingCanvas();
                    boolean painted = false;
                    long t = 2000L;
                    for (int f = 0; f < 12; f++) {
                        t += 16L;
                        painted = renderer.drawBorder(
                                canvas,
                                contours[c],
                                radii[c],
                                2.0f,
                                isDark,
                                THEME_ACCENT,
                                snap,
                                RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                                1.0f / 60.0f,
                                0.0f,
                                false,
                                t);
                    }
                    String ctx = style + "/" + contourNames[c] + "/dark=" + isDark;
                    assertTrue("Expected drawBorder=true for " + ctx, painted);
                    assertTrue("Expected Canvas draw ops for " + ctx, canvas.drawOps > 0);
                    assertTrue("Expected isAnimating=true while processing for " + ctx,
                            renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_PROCESSING, t));
                }
            }
        }
    }

    @Test
    public void rendersCleanlyOnRealBitmapCanvasForPillAndCircle() {
        Bitmap pillBitmap = Bitmap.createBitmap(600, 160, Bitmap.Config.ARGB_8888);
        Canvas pillCanvas = new Canvas(pillBitmap);
        RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                RamblerWaveformSettings.LISTENING_STOCK_GRADIENT,
                RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
                "#34D399",
                "#A78BFA",
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                3.5f,
                1.0f,
                1.0f);

        for (int f = 0; f < 10; f++) {
            assertTrue(renderer.drawBorder(
                    pillCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, snap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    1.0f / 60.0f, 0.8f, false, 1000L + f * 16L));
        }
        pillBitmap.recycle();

        Bitmap orbBitmap = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
        Canvas orbCanvas = new Canvas(orbBitmap);
        for (int f = 0; f < 10; f++) {
            assertTrue(renderer.drawBorder(
                    orbCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                    true, THEME_ACCENT, snap,
                    RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                    1.0f / 60.0f, 0.0f, false, 2000L + f * 16L));
        }
        renderer.triggerCommitSweep(2200L);
        assertTrue(renderer.drawBorder(
                orbCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_IDLE,
                1.0f / 60.0f, 0.0f, false, 2280L));
        orbBitmap.recycle();
    }

    @Test
    public void respectsCustomColorsHexDefaultAndThemeAutoAcrossDarkAndLight() {
        String emerald = "#34D399";
        String coral = "#FF614F";
        String violet = "#A78BFA";

        int expectedEmeraldRgb = Color.parseColor(emerald) & 0x00FFFFFF;
        int expectedVioletRgb = Color.parseColor(violet) & 0x00FFFFFF;

        // Listening custom emerald on dark
        RecordingCanvas emeraldCanvas = new RecordingCanvas();
        RamblerBorderWaveformRenderer emeraldRenderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot emeraldSnap = snapshot(
                RamblerWaveformSettings.LISTENING_STOCK,
                RamblerWaveformSettings.PROCESSING_SWEEP,
                emerald,
                violet,
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                3.5f,
                1.2f,
                1.0f);
        for (int f = 0; f < 10; f++) {
            emeraldRenderer.drawBorder(
                    emeraldCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, emeraldSnap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    1.0f / 60.0f, 0.5f, false, 1000L + f * 16L);
        }
        assertTrue("Expected custom listening emerald RGB in glow/stroke paints",
                emeraldCanvas.observedRgbColors.contains(expectedEmeraldRgb));

        // Processing custom violet on dark
        RecordingCanvas violetCanvas = new RecordingCanvas();
        RamblerBorderWaveformRenderer violetRenderer = new RamblerBorderWaveformRenderer();
        for (int f = 0; f < 10; f++) {
            violetRenderer.drawBorder(
                    violetCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                    true, THEME_ACCENT, emeraldSnap,
                    RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                    1.0f / 60.0f, 0.0f, false, 1000L + f * 16L);
        }
        assertTrue("Expected custom processing violet RGB in stroke paints",
                violetCanvas.observedRgbColors.contains(expectedVioletRgb));

        // AUTO uses themeAccent on listening (both dark & light) and handles themeAccent == 0 safely
        int customAccent = Color.parseColor(coral);
        int expectedAccentRgb = customAccent & 0x00FFFFFF;
        for (boolean isDark : new boolean[]{true, false}) {
            RecordingCanvas autoCanvas = new RecordingCanvas();
            RamblerBorderWaveformRenderer autoRenderer = new RamblerBorderWaveformRenderer();
            RamblerWaveformSettings.SettingsSnapshot autoSnap = snapshot(
                    RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
                    RamblerWaveformSettings.PROCESSING_FLOW,
                    RamblerWaveformSettings.COLOR_THEME_AUTO,
                    RamblerWaveformSettings.COLOR_THEME_AUTO,
                    RamblerWaveformSettings.GLOW_LOOK_STRIP,
                    3.5f,
                    1.0f,
                    1.0f);
            for (int f = 0; f < 10; f++) {
                assertTrue(autoRenderer.drawBorder(
                        autoCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                        isDark, customAccent, autoSnap,
                        RamblerBorderWaveformRenderer.STAGE_LISTENING,
                        1.0f / 60.0f, 0.6f, false, 1000L + f * 16L));
            }
            assertTrue("Expected AUTO listening to emit themeAccent RGB (isDark=" + isDark + ")",
                    autoCanvas.observedRgbColors.contains(expectedAccentRgb));

            // Zero themeAccent fallback must still paint cleanly
            RecordingCanvas zeroAccentCanvas = new RecordingCanvas();
            assertTrue(autoRenderer.drawBorder(
                    zeroAccentCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    isDark, 0, autoSnap,
                    RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                    1.0f / 60.0f, 0.0f, false, 2000L));
            assertTrue(zeroAccentCanvas.drawOps > 0);
        }

        // HEX_DEFAULT stock uses themeAccent and stock_gradient / aurora / prism bind SweepGradient
        RecordingCanvas glifCanvas = new RecordingCanvas();
        RamblerBorderWaveformRenderer glifRenderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot glifSnap = snapshot(
                RamblerWaveformSettings.LISTENING_STOCK_GRADIENT,
                RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                3.5f,
                1.0f,
                1.0f);
        glifRenderer.drawBorder(
                glifCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                true, THEME_ACCENT, glifSnap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING,
                1.0f / 60.0f, 0.65f, false, 1000L);
        assertTrue("Expected GLIF stock_gradient to use SweepGradient", glifCanvas.sweepGradientOps > 0);

        // Gemini Starlight caches its SweepGradient cleanly (1 rebuild across 20 animated frames)
        RecordingCanvas geminiCanvas = new RecordingCanvas();
        RamblerBorderWaveformRenderer geminiRenderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot geminiSnap = snapshot(
                RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
                RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                3.5f,
                1.0f,
                1.0f);
        for (int f = 0; f < 20; f++) {
            geminiRenderer.drawBorder(
                    geminiCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                    true, THEME_ACCENT, geminiSnap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    1.0f / 60.0f, 0.7f, false, 3000L + f * 16L);
        }
        assertTrue("Expected Gemini Starlight to bind SweepGradient", geminiCanvas.sweepGradientOps > 0);
        assertEquals("Expected Gemini Starlight SweepGradient to cache cleanly with 0 per-frame rebuilds",
                1, geminiRenderer.getGradientRebuildCountForTesting());
    }

    @Test
    public void hexDotScopeRespectsDotSpacingDp() {
        RamblerBorderWaveformRenderer denseRenderer = new RamblerBorderWaveformRenderer();
        RamblerBorderWaveformRenderer sparseRenderer = new RamblerBorderWaveformRenderer();
        RecordingCanvas denseCanvas = new RecordingCanvas();
        RecordingCanvas sparseCanvas = new RecordingCanvas();

        RamblerWaveformSettings.SettingsSnapshot denseSnap = snapshot(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                RamblerWaveformSettings.PROCESSING_FLOW,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                RamblerWaveformSettings.MIN_DOT_SPACING_DP,
                0.0f,
                1.0f);
        RamblerWaveformSettings.SettingsSnapshot sparseSnap = snapshot(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                RamblerWaveformSettings.PROCESSING_FLOW,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                RamblerWaveformSettings.MAX_DOT_SPACING_DP,
                0.0f,
                1.0f);

        for (int f = 0; f < 10; f++) {
            denseCanvas.resetCounts();
            sparseCanvas.resetCounts();
            denseRenderer.drawBorder(
                    denseCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, denseSnap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    1.0f / 60.0f, 0.6f, false, 1000L + f * 16L);
            sparseRenderer.drawBorder(
                    sparseCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, sparseSnap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    1.0f / 60.0f, 0.6f, false, 1000L + f * 16L);
        }
        assertTrue("Denser dotSpacingDp should draw more perimeter dots ("
                        + denseCanvas.circleOps + " vs " + sparseCanvas.circleOps + ")",
                denseCanvas.circleOps > sparseCanvas.circleOps);
    }

    @Test
    public void reduceMotionRendersStaticRingWithoutSpinAndSupportsCommitSweep() {
        RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
                RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
                "#34D399",
                "#A78BFA",
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                3.5f,
                1.0f,
                1.0f);

        // Low voice level: draws static border ring, returns false (no 60-120fps spin)
        RecordingCanvas lowCanvas = new RecordingCanvas();
        assertFalse("reduceMotion listening without commit sweep must not spin",
                renderer.drawBorder(
                        lowCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                        true, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_LISTENING,
                        1.0f / 60.0f, 0.05f, true, 1000L));
        assertTrue("reduceMotion listening must still draw static ring", lowCanvas.drawOps > 0);
        assertFalse("isAnimating must be false under reduceMotion without sweep",
                renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, 1000L));
        float lowStroke = lowCanvas.lastNonGlowStrokeWidth;

        // High voice level should subtly thicken static border ring while still returning false
        RecordingCanvas highCanvas = new RecordingCanvas();
        assertFalse(renderer.drawBorder(
                highCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING,
                1.0f / 60.0f, 0.95f, true, 1016L));
        assertTrue(highCanvas.drawOps > 0);
        assertTrue("Expected speech level to subtly modulate reduceMotion ring width ("
                        + highCanvas.lastNonGlowStrokeWidth + " vs " + lowStroke + ")",
                highCanvas.lastNonGlowStrokeWidth > lowStroke);

        // Processing in reduceMotion renders steady soft accent ring without spin
        RecordingCanvas procCanvas = new RecordingCanvas();
        assertFalse("reduceMotion processing without commit sweep must not spin",
                renderer.drawBorder(
                        procCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                        false, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                        1.0f / 60.0f, 0.0f, true, 1032L));
        assertTrue("reduceMotion processing must still draw static ring", procCanvas.drawOps > 0);
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1032L));

        // Active commit sweep under reduceMotion returns true during 0..279ms and false at >=280ms
        long sweepStart = 1200L;
        renderer.triggerCommitSweep(sweepStart);
        assertTrue(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, sweepStart + 80L));
        RecordingCanvas sweepCanvas = new RecordingCanvas();
        assertTrue("Active commit sweep must return true even under reduceMotion",
                renderer.drawBorder(
                        sweepCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                        false, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_LISTENING,
                        1.0f / 60.0f, 0.4f, true, sweepStart + 80L));
        assertTrue(sweepCanvas.drawOps > 0);

        // Once sweep completes (>280ms) and stage is IDLE under reduceMotion, draws nothing & returns false
        RecordingCanvas idleCanvas = new RecordingCanvas();
        assertFalse("Expected drawBorder=false once idle under reduceMotion",
                renderer.drawBorder(
                        idleCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                        false, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_IDLE,
                        1.0f / 60.0f, 0.0f, true, sweepStart + 300L));
        assertEquals(0, idleCanvas.drawOps);
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, sweepStart + 300L));

        // Disabling reduceMotion resumes normal continuous animation
        RecordingCanvas normalCanvas = new RecordingCanvas();
        assertTrue(renderer.drawBorder(
                normalCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING,
                1.0f / 60.0f, 0.5f, false, sweepStart + 400L));
        assertTrue(normalCanvas.drawOps > 0);
        assertTrue(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_LISTENING, sweepStart + 400L));
    }

    @Test
    public void commitSweepLifecycle280msCompletesGracefullyEvenWhenIdle() {
        RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                RamblerWaveformSettings.PROCESSING_FLOW,
                "#34D399",
                "#22D3EE",
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                3.5f,
                1.2f,
                1.0f);

        long startMs = 5000L;
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, startMs));

        // Trigger commit sweep right as stage flips to IDLE
        renderer.triggerCommitSweep(startMs);
        assertTrue(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, startMs));
        assertTrue(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, startMs + 140L));
        assertTrue(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, startMs + 279L));
        assertFalse("Commit sweep must end at 280ms",
                renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, startMs + 280L));
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, startMs + 400L));

        // Draw throughout 0..279ms on both pill and circle while STAGE_IDLE
        int expectedCyanRgb = Color.parseColor("#22D3EE") & 0x00FFFFFF;
        long[] activeTimes = {startMs, startMs + 70L, startMs + 160L, startMs + 250L};
        for (long t : activeTimes) {
            RecordingCanvas canvas = new RecordingCanvas();
            boolean painted = renderer.drawBorder(
                    canvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, snap,
                    RamblerBorderWaveformRenderer.STAGE_IDLE,
                    1.0f / 60.0f, 0.0f, false, t);
            assertTrue("Expected commit sweep to paint at t=" + (t - startMs) + "ms", painted);
            assertTrue("Expected draw ops at t=" + (t - startMs) + "ms", canvas.drawOps > 0);
            assertTrue("Expected processing color in commit sweep",
                    canvas.observedRgbColors.contains(expectedCyanRgb));
        }

        // At >= 280ms, commit sweep is done and idle returns false with zero draw ops
        RecordingCanvas afterCanvas = new RecordingCanvas();
        boolean paintedAfter = renderer.drawBorder(
                afterCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_IDLE,
                1.0f / 60.0f, 0.0f, false, startMs + 280L);
        assertFalse("Expected commit sweep finished at +280ms", paintedAfter);
        assertEquals(0, afterCanvas.drawOps);
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, startMs + 280L));

        // Also test commit sweep on circle with reduceMotion == true
        long rmStart = 9000L;
        renderer.triggerCommitSweep(rmStart);
        RecordingCanvas rmCanvas = new RecordingCanvas();
        assertTrue(renderer.drawBorder(
                rmCanvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_IDLE,
                1.0f / 60.0f, 0.0f, true, rmStart + 100L));
        assertTrue(rmCanvas.drawOps > 0);
        assertFalse(renderer.drawBorder(
                new RecordingCanvas(), CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_IDLE,
                1.0f / 60.0f, 0.0f, true, rmStart + 300L));
    }

    @Test
    public void smoothFadeInAndFadeOutToIdleAndReset() {
        RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.defaultSnapshot();
        long t = 1000L;

        // Fresh renderer at IDLE does nothing
        RecordingCanvas initialIdle = new RecordingCanvas();
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t));
        assertFalse(renderer.drawBorder(
                initialIdle, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_IDLE,
                1.0f / 60.0f, 0.0f, false, t));
        assertEquals(0, initialIdle.drawOps);

        // Smooth fade-in (~140ms): partial after 48ms, full after ~160ms
        for (int f = 0; f < 3; f++) {
            t += 16L;
            assertTrue(renderer.drawBorder(
                    new RecordingCanvas(), HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, snap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    0.016f, 0.7f, false, t));
        }
        float midInOpacity = renderer.getOpacityForTesting();
        assertTrue("Expected partial fade-in opacity after 48ms, got " + midInOpacity,
                midInOpacity > 0.1f && midInOpacity < 0.95f);

        for (int f = 0; f < 10; f++) {
            t += 16L;
            renderer.drawBorder(
                    new RecordingCanvas(), HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, snap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    0.016f, 0.7f, false, t);
        }
        assertEquals(1.0f, renderer.getOpacityForTesting(), 0.001f);

        // Smooth fade-out (~180ms): still animating after 64ms, cleanly done after 240ms
        for (int f = 0; f < 4; f++) {
            t += 16L;
            RecordingCanvas fadeCanvas = new RecordingCanvas();
            assertTrue("Expected fade-out to stay active during 180ms tail",
                    renderer.drawBorder(
                            fadeCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                            true, THEME_ACCENT, snap,
                            RamblerBorderWaveformRenderer.STAGE_IDLE,
                            0.016f, 0.0f, false, t));
            assertTrue(fadeCanvas.drawOps > 0);
            assertTrue(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t));
        }
        float midOutOpacity = renderer.getOpacityForTesting();
        assertTrue("Expected mid fade-out opacity between 0 and 1, got " + midOutOpacity,
                midOutOpacity > 0.1f && midOutOpacity < 0.9f);

        // Advance remaining ~200ms until fade finishes
        boolean lastPainted = true;
        for (int f = 0; f < 16; f++) {
            t += 16L;
            lastPainted = renderer.drawBorder(
                    new RecordingCanvas(), HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, snap,
                    RamblerBorderWaveformRenderer.STAGE_IDLE,
                    0.016f, 0.0f, false, t);
        }
        assertFalse("Expected fade-out to complete to idle", lastPainted);
        assertEquals(0.0f, renderer.getOpacityForTesting(), 0.0001f);
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t));

        // reset() immediately clears active opacity and commit sweep
        renderer.drawBorder(
                new RecordingCanvas(), CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f,
                true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING,
                0.2f, 0.9f, false, t + 16L);
        renderer.triggerCommitSweep(t + 16L);
        assertTrue(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t + 32L));
        renderer.reset();
        assertEquals(0.0f, renderer.getOpacityForTesting(), 0.0001f);
        assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_IDLE, t + 32L));
    }

    @Test
    public void cachedGeometryAndSweepGradientRebuildOnlyOnChange() {
        RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot glifSnap = snapshot(
                RamblerWaveformSettings.LISTENING_STOCK_GRADIENT,
                RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
                "#34D399",
                "#A78BFA",
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                3.5f,
                1.0f,
                1.0f);
        RecordingCanvas canvas = new RecordingCanvas();

        // 60 frames at identical bounds -> 1 geometry build, 1 SweepGradient build!
        for (int f = 0; f < 60; f++) {
            assertTrue(renderer.drawBorder(
                    canvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f,
                    true, THEME_ACCENT, glifSnap,
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    1.0f / 60.0f, 0.5f + 0.3f * (f % 2), false, 1000L + f * 16L));
        }
        assertEquals("Geometry must be cached across identical-bounds frames",
                1, renderer.getGeometryRebuildCountForTesting());
        assertEquals("SweepGradient must be cached across identical style/center frames",
                1, renderer.getGradientRebuildCountForTesting());

        // Moving left/top or changing radius rebuilds geometry + gradient (center moved)
        RectF shiftedPill = new RectF(40f, 32f, 600f, 144f);
        renderer.drawBorder(
                canvas, shiftedPill, HORIZONTAL_PILL_RADIUS, 2.0f,
                true, THEME_ACCENT, glifSnap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING,
                1.0f / 60.0f, 0.5f, false, 3000L);
        assertEquals(2, renderer.getGeometryRebuildCountForTesting());
        assertEquals(2, renderer.getGradientRebuildCountForTesting());

        // Changing only cornerRadiusPx rebuilds geometry, NOT gradient (center unchanged!)
        renderer.drawBorder(
                canvas, shiftedPill, 24f, 2.0f,
                true, THEME_ACCENT, glifSnap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING,
                1.0f / 60.0f, 0.5f, false, 3016L);
        assertEquals(3, renderer.getGeometryRebuildCountForTesting());
        assertEquals(2, renderer.getGradientRebuildCountForTesting());

        // Switching to Prism Shimmer processing rebuilds gradient once, then caches it
        for (int f = 0; f < 30; f++) {
            renderer.drawBorder(
                    canvas, shiftedPill, 24f, 2.0f,
                    true, THEME_ACCENT, glifSnap,
                    RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                    1.0f / 60.0f, 0.0f, false, 3100L + f * 16L);
        }
        assertEquals(3, renderer.getGeometryRebuildCountForTesting());
        assertEquals("Prism SweepGradient should rebuild once and stay cached",
                3, renderer.getGradientRebuildCountForTesting());
    }

    @Test
    public void outwardNormalsAlwaysPointAwayFromCenterOnPillAndCircle() {
        RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();

        // Direct unit tests of computeOutwardNormal for CW, flipped CCW, and degenerate tangent
        float[] n = new float[2];
        // Top edge CW tangent (+1, 0) -> outward (0, -1)
        RamblerBorderWaveformRenderer.computeOutwardNormal(100f, 0f, 1f, 0f, 100f, 50f, n);
        assertEquals(0f, n[0], 1e-4f);
        assertEquals(-1f, n[1], 1e-4f);

        // Top edge flipped CCW tangent (-1, 0) -> still corrected to outward (0, -1)!
        RamblerBorderWaveformRenderer.computeOutwardNormal(100f, 0f, -1f, 0f, 100f, 50f, n);
        assertEquals(0f, n[0], 1e-4f);
        assertEquals(-1f, n[1], 1e-4f);

        // Right edge CW tangent (0, +1) -> outward (+1, 0)
        RamblerBorderWaveformRenderer.computeOutwardNormal(200f, 50f, 0f, 1f, 100f, 50f, n);
        assertEquals(1f, n[0], 1e-4f);
        assertEquals(0f, n[1], 1e-4f);

        // Degenerate zero tangent -> falls back to radial outward direction
        RamblerBorderWaveformRenderer.computeOutwardNormal(100f, 100f, 0f, 0f, 100f, 50f, n);
        assertEquals(0f, n[0], 1e-4f);
        assertEquals(1f, n[1], 1e-4f);

        // Sample 64 perimeter points on horizontal pill, vertical pill, and circular orb
        RectF[] contours = {HORIZONTAL_PILL, VERTICAL_PILL, CIRCULAR_ORB};
        float[] radii = {HORIZONTAL_PILL_RADIUS, VERTICAL_PILL_RADIUS, 999f}; // >= min(w,h)/2 -> circle
        boolean[] expectedCircle = {false, false, true};

        float[] pos = new float[2];
        float[] normal = new float[2];
        for (int c = 0; c < contours.length; c++) {
            assertTrue(renderer.ensureGeometryForTesting(contours[c], radii[c]));
            assertEquals(expectedCircle[c], renderer.isCircleGeometryForTesting());
            float perim = renderer.getPerimeterLengthForTesting();
            assertTrue("Expected positive perimeter length", perim > 100f);

            float cx = contours[c].centerX();
            float cy = contours[c].centerY();
            for (int i = 0; i < 64; i++) {
                float d = (i / 64.0f) * perim;
                renderer.sampleContourForTesting(d, pos, normal);
                float len = (float) Math.sqrt(normal[0] * normal[0] + normal[1] * normal[1]);
                assertEquals("Normal must be unit length", 1.0f, len, 1e-3f);
                float dot = normal[0] * (pos[0] - cx) + normal[1] * (pos[1] - cy);
                assertTrue("Outward normal must point strictly away from center (dot=" + dot + ")",
                        dot > 0.0f);
            }
        }
    }

    @Test
    public void degenerateAndDefensiveInputsNeverCrash() {
        RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
        RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.defaultSnapshot();
        RecordingCanvas canvas = new RecordingCanvas();

        assertFalse(renderer.drawBorder(
                null, HORIZONTAL_PILL, 28f, 2f, true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        assertFalse(renderer.drawBorder(
                canvas, null, 28f, 2f, true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        assertFalse(renderer.drawBorder(
                canvas, new RectF(0f, 0f, 0f, 0f), 0f, 2f, true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        assertFalse(renderer.drawBorder(
                canvas, new RectF(10f, 10f, 11f, 11f), 4f, 2f, true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        assertFalse(renderer.drawBorder(
                canvas, new RectF(50f, 50f, 10f, 10f), 4f, 2f, true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        assertFalse(renderer.drawBorder(
                canvas, new RectF(Float.NaN, 0f, 100f, 50f), 10f, 2f, true, THEME_ACCENT, snap,
                RamblerBorderWaveformRenderer.STAGE_LISTENING, 0.016f, 0.5f, false, 1000L));
        assertEquals(0, canvas.drawOps);

        // Null settings + NaN/negative numeric parameters degrade gracefully on valid bounds
        assertTrue(renderer.drawBorder(
                canvas, HORIZONTAL_PILL, Float.NaN, -3.0f, true, 0, null,
                RamblerBorderWaveformRenderer.STAGE_LISTENING, Float.NaN, Float.POSITIVE_INFINITY,
                false, 1000L));
        assertTrue(canvas.drawOps > 0);

        // Unknown stage treated safely as IDLE
        renderer.reset();
        assertFalse(renderer.isAnimating(99, 2000L));
        assertFalse(renderer.drawBorder(
                new RecordingCanvas(), HORIZONTAL_PILL, 28f, 2f, true, THEME_ACCENT, snap,
                -7, 0.016f, 0.5f, false, 2000L));
    }

    @Test
    public void aiBrandBorderStylesCacheSweepGradientsWithZeroPerFrameRebuilds() {
        String[][] pairs = {
                {RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.COLOR_BRAND_GEMINI},
                {RamblerWaveformSettings.LISTENING_CLAUDE_SPARK, RamblerWaveformSettings.COLOR_BRAND_CLAUDE},
                {RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY},
                {RamblerWaveformSettings.LISTENING_SIRI_AURA, RamblerWaveformSettings.COLOR_BRAND_SIRI},
                {RamblerWaveformSettings.LISTENING_LIQUID_GLASS, RamblerWaveformSettings.COLOR_THEME_AUTO},
                {RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.COLOR_BRAND_GEMINI},
                {RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.COLOR_BRAND_SIRI},
        };
        for (String[] pair : pairs) {
            RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
            RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                    pair[0], pair[0], pair[1], pair[1],
                    RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 3.2f, 1.3f, 1.1f);
            RecordingCanvas canvas = new RecordingCanvas();
            long t = 1000L;
            for (int f = 0; f < 20; f++) {
                t += 16L;
                assertTrue(renderer.drawBorder(
                        canvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f, true, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.65f, false, t));
            }
            assertEquals("Expected single cached SweepGradient build across 20 listening frames for " + pair[0],
                    1, renderer.getGradientRebuildCountForTesting());
            assertTrue("Expected SweepGradient draw ops for " + pair[0], canvas.sweepGradientOps > 0);

            int beforeProc = renderer.getGradientRebuildCountForTesting();
            boolean isBrandColor = RamblerWaveformSettings.isBrandColor(pair[1]);
            t += 16L;
            assertTrue(renderer.drawBorder(
                    canvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f, true, THEME_ACCENT, snap,
                    RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0.0f, false, t));
            int afterFirstProc = renderer.getGradientRebuildCountForTesting();
            if (isBrandColor) {
                assertEquals("Expected zero gradient rebuilds on processing transition for brand " + pair[0],
                        beforeProc, afterFirstProc);
            } else {
                assertTrue("Expected at most one hue-shifted gradient rebuild on processing transition for " + pair[0],
                        afterFirstProc <= beforeProc + 1);
            }
            for (int f = 1; f < 20; f++) {
                t += 16L;
                assertTrue(renderer.drawBorder(
                        canvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f, true, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0.0f, false, t));
            }
            assertEquals("Expected zero gradient rebuilds during remaining 19 processing frames for " + pair[0],
                    afterFirstProc, renderer.getGradientRebuildCountForTesting());
        }
    }

    @Test
    public void fullAreaBorderStylesCacheGradientsAndRespectColorsAndReduceMotion() {
        String[] plasmaStyles = {
                RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT,
                RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES,
                RamblerWaveformSettings.LISTENING_PLASMA_HALO,
                RamblerWaveformSettings.LISTENING_PLASMA_VORTEX,
                RamblerWaveformSettings.LISTENING_PLASMA_FLARE,
        };
        for (String style : plasmaStyles) {
            RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
            RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                    style, style,
                    RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                    RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                    RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 3.2f, 1.3f, 1.1f);
            RecordingCanvas canvas = new RecordingCanvas();
            long t = 4000L;
            for (int f = 0; f < 20; f++) {
                t += 16L;
                assertTrue(renderer.drawBorder(
                        canvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f, true, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.7f, false, t));
            }
            assertEquals("Expected single SweepGradient build for plasma style " + style,
                    1, renderer.getGradientRebuildCountForTesting());
            assertTrue(canvas.sweepGradientOps > 0);

            int beforeProc = renderer.getGradientRebuildCountForTesting();
            for (int f = 0; f < 20; f++) {
                t += 16L;
                assertTrue(renderer.drawBorder(
                        canvas, CIRCULAR_ORB, CIRCULAR_ORB_RADIUS, 2.0f, true, THEME_ACCENT, snap,
                        RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1f / 60f, 0.0f, false, t));
            }
            assertTrue("Expected at most 1 rebuild switching to processing for " + style,
                    renderer.getGradientRebuildCountForTesting() <= beforeProc + 1);
        }

        // Custom color + AUTO + reduceMotion checks across representative styles from each family
        String emerald = "#34D399";
        int expectedEmeraldRgb = Color.parseColor(emerald) & 0x00FFFFFF;
        String[] reps = {
                RamblerWaveformSettings.LISTENING_MATRIX_WAVE,
                RamblerWaveformSettings.LISTENING_PLASMA_VORTEX,
                RamblerWaveformSettings.LISTENING_SPHERE_GYRO,
        };
        for (String rep : reps) {
            RamblerBorderWaveformRenderer renderer = new RamblerBorderWaveformRenderer();
            RamblerWaveformSettings.SettingsSnapshot customSnap = snapshot(
                    rep, rep, emerald, emerald, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.2f, 1.2f, 1.0f);
            RecordingCanvas customCanvas = new RecordingCanvas();
            for (int f = 0; f < 10; f++) {
                assertTrue(renderer.drawBorder(
                        customCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f, true, THEME_ACCENT,
                        customSnap, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.7f, false, 1000L + f * 16L));
            }
            assertTrue("Expected custom emerald RGB in border for " + rep,
                    customCanvas.observedRgbColors.contains(expectedEmeraldRgb));

            RamblerWaveformSettings.SettingsSnapshot autoSnap = snapshot(
                    rep, rep, RamblerWaveformSettings.COLOR_THEME_AUTO, RamblerWaveformSettings.COLOR_THEME_AUTO,
                    RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.2f, 1.2f, 1.0f);
            RecordingCanvas autoCanvas = new RecordingCanvas();
            for (int f = 0; f < 10; f++) {
                assertTrue(renderer.drawBorder(
                        autoCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f, false, THEME_ACCENT,
                        autoSnap, RamblerBorderWaveformRenderer.STAGE_LISTENING, 1f / 60f, 0.7f, false, 1100L + f * 16L));
            }
            assertTrue("Expected AUTO themeAccent RGB in border for " + rep,
                    autoCanvas.observedRgbColors.contains(THEME_ACCENT & 0x00FFFFFF));

            RecordingCanvas rmCanvas = new RecordingCanvas();
            assertFalse("reduceMotion must not spin for " + rep,
                    renderer.drawBorder(rmCanvas, HORIZONTAL_PILL, HORIZONTAL_PILL_RADIUS, 2.0f, true,
                            THEME_ACCENT, customSnap, RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                            1f / 60f, 0.0f, true, 1200L));
            assertTrue(rmCanvas.drawOps > 0);
            assertFalse(renderer.isAnimating(RamblerBorderWaveformRenderer.STAGE_PROCESSING, 1200L));
        }
    }

    private static RamblerWaveformSettings.SettingsSnapshot snapshot(
            String listeningStyle,
            String processingStyle,
            String listeningColor,
            String processingColor,
            String glowLook,
            float dotSpacingDp,
            float glowIntensity,
            float voiceResponse) {
        return new RamblerWaveformSettings.SettingsSnapshot(
                listeningStyle,
                processingStyle,
                listeningColor,
                processingColor,
                glowLook,
                dotSpacingDp,
                glowIntensity,
                voiceResponse);
    }

    private static final class RecordingCanvas extends Canvas {
        int drawOps;
        int circleOps;
        int sweepGradientOps;
        float lastNonGlowStrokeWidth;
        final Set<Integer> observedRgbColors = new HashSet<>();

        void resetCounts() {
            drawOps = 0;
            circleOps = 0;
            sweepGradientOps = 0;
            lastNonGlowStrokeWidth = 0f;
            observedRgbColors.clear();
        }

        private void recordPaint(Paint paint) {
            drawOps++;
            if (paint == null) {
                return;
            }
            observedRgbColors.add(paint.getColor() & 0x00FFFFFF);
            if (paint.getShader() instanceof SweepGradient) {
                sweepGradientOps++;
            }
            int effectiveAlpha = Math.max(paint.getAlpha(), Color.alpha(paint.getColor()));
            if (paint.getStyle() == Paint.Style.STROKE && effectiveAlpha > 140) {
                lastNonGlowStrokeWidth = paint.getStrokeWidth();
            }
        }

        @Override
        public void drawPath(Path path, Paint paint) {
            if (path != null) {
                recordPaint(paint);
            }
        }

        @Override
        public void drawCircle(float cx, float cy, float radius, Paint paint) {
            assertTrue("Circle coordinates and radius must be finite",
                    Float.isFinite(cx) && Float.isFinite(cy) && Float.isFinite(radius));
            if (radius > 0.0f) {
                circleOps++;
                recordPaint(paint);
            }
        }

        @Override
        public void drawLine(float startX, float startY, float stopX, float stopY, Paint paint) {
            assertTrue("Line coordinates must be finite",
                    Float.isFinite(startX) && Float.isFinite(startY)
                            && Float.isFinite(stopX) && Float.isFinite(stopY));
            recordPaint(paint);
        }

        @Override
        public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
            if (rect != null) {
                assertTrue("RoundRect bounds and radii must be finite",
                        Float.isFinite(rect.left) && Float.isFinite(rect.top)
                                && Float.isFinite(rect.right) && Float.isFinite(rect.bottom)
                                && Float.isFinite(rx) && Float.isFinite(ry));
                recordPaint(paint);
            }
        }
    }
}

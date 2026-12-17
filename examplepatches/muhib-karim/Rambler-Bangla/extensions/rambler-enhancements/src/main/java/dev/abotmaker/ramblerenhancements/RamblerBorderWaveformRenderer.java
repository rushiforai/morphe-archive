package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import java.util.Arrays;

/**
 * Zero-allocation API 26+ animated perimeter waveform border renderer for the Rambler Bangla
 * Floating Voice Toolbar (horizontal &amp; vertical rounded-rect pills) and Shrinkable Circular
 * Rambler+ Orb. Supports all Listening &amp; Processing styles, the 280 ms Commit Sweep, smooth
 * voice envelopes, fade transitions, slot colors, and {@code reduceMotion}.
 */
public final class RamblerBorderWaveformRenderer {
    public static final int STAGE_IDLE = 0;
    public static final int STAGE_LISTENING = 1;
    public static final int STAGE_PROCESSING = 2;

    static final long COMMIT_SWEEP_DURATION_MS = 280L;

    private static final float TAU = RamblerWaveformPrimitives.TAU;
    private static final float FADE_IN_SECONDS = 0.14f;
    private static final float FADE_OUT_SECONDS = 0.18f;
    private static final float STAGE_CROSSFADE_SECONDS = 0.12f;
    private static final float MIN_VISIBLE_OPACITY = 0.008f;

    private static final int SPLINE_SAMPLES = 72;
    private static final int MAX_EQ_BARS = 56;
    private static final int WAVE_HISTORY = 48;
    private static final int MAX_PARTICLES = 44;

    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint glowPaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint shaderPaint = RamblerWaveformPrimitives.newRoundStrokePaint();

    private final RamblerWaveformPrimitives.ContourCache contour = new RamblerWaveformPrimitives.ContourCache();
    private final RamblerWaveformPrimitives.SweepGradientCache sweepCache = new RamblerWaveformPrimitives.SweepGradientCache();
    private final Path segmentPath = new Path();
    private final Path wavePath = new Path();
    private final RectF scratchRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();

    private final float[] posScratch = new float[2];
    private final float[] normalScratch = new float[2];
    private final float[] splineX = new float[SPLINE_SAMPLES];
    private final float[] splineY = new float[SPLINE_SAMPLES];

    private final float[] listenBaseRgb = new float[3], listenCoreRgb = new float[3];
    private final float[] processBaseRgb = new float[3], processCoreRgb = new float[3];
    private final float[] frameBaseRgb = new float[3], frameCoreRgb = new float[3];
    private final float[] sweepBaseRgb = new float[3], sweepCoreRgb = new float[3];
    private final float[] hsvScratch = new float[3];

    private final float[] eqHeight = new float[MAX_EQ_BARS];
    private final float[] eqVel = new float[MAX_EQ_BARS];
    private final float[] eqPeak = new float[MAX_EQ_BARS];
    private final float[] eqHold = new float[MAX_EQ_BARS];
    private final float[] waveHistory = new float[WAVE_HISTORY];
    private final float[] partU = new float[MAX_PARTICLES], partRadial = new float[MAX_PARTICLES];
    private final float[] partSpeed = new float[MAX_PARTICLES], partAge = new float[MAX_PARTICLES];
    private final float[] partMaxAge = new float[MAX_PARTICLES], partSeed = new float[MAX_PARTICLES];

    private int waveHead;
    private float waveShiftAccum;
    private boolean particlesSeeded;
    private int rngState = 0x6D2B79F5;

    private float time, phase, envelope, slowEnvelope, prevLevel, onsetKick, opacity, stageMix;
    private int lastActiveStage = STAGE_LISTENING;
    private boolean lastReduceMotion;
    private long commitSweepStartMs = -1L;
    private boolean commitSweepActive;

    public RamblerBorderWaveformRenderer() {
        resetSimulationBuffers();
    }

    public void reset() {
        time = phase = envelope = slowEnvelope = prevLevel = onsetKick = opacity = stageMix = 0.0f;
        lastActiveStage = STAGE_LISTENING;
        lastReduceMotion = false;
        commitSweepStartMs = -1L;
        commitSweepActive = false;
        resetSimulationBuffers();
    }

    public void triggerCommitSweep(long nowUptimeMs) {
        commitSweepStartMs = Math.max(0L, nowUptimeMs);
        commitSweepActive = true;
    }

    public boolean isAnimating(int stage, long nowUptimeMs) {
        if (isCommitSweepRunning(nowUptimeMs)) {
            return true;
        }
        if (lastReduceMotion) {
            return false;
        }
        int normalized = normalizeStage(stage);
        return normalized == STAGE_LISTENING || normalized == STAGE_PROCESSING || opacity > MIN_VISIBLE_OPACITY;
    }

    public boolean drawBorder(
            Canvas canvas, RectF contourBounds, float cornerRadiusPx, float density,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            int stage, float dtSeconds, float level01, boolean reduceMotion, long nowUptimeMs) {
        if (canvas == null || contourBounds == null) {
            return false;
        }
        float rawW = contourBounds.width(), rawH = contourBounds.height();
        if (!RamblerWaveformPrimitives.isFinitePositive(rawW)
                || !RamblerWaveformPrimitives.isFinitePositive(rawH)
                || rawW <= 2.0f || rawH <= 2.0f
                || !Float.isFinite(contourBounds.left) || !Float.isFinite(contourBounds.top)) {
            return false;
        }
        RamblerWaveformSettings.SettingsSnapshot snap =
                settings != null ? settings : RamblerWaveformSettings.defaultSnapshot();
        float safeDensity = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
        float safeCorner = Float.isFinite(cornerRadiusPx) ? Math.max(0.0f, cornerRadiusPx) : 0.0f;
        if (!contour.ensure(contourBounds, safeCorner)) {
            return false;
        }

        lastReduceMotion = reduceMotion;
        int normalizedStage = normalizeStage(stage);
        float rawDt = (Float.isFinite(dtSeconds) && dtSeconds > 0.0f) ? dtSeconds : 0.0f;
        float physicsDt = RamblerWaveformPrimitives.clamp(rawDt, 0.0f, 0.05f);
        float fadeDt = RamblerWaveformPrimitives.clamp(rawDt, 0.0f, 0.5f);

        float commitProgress = computeAndUpdateCommitSweep(nowUptimeMs);
        boolean hasCommitSweep = commitProgress >= 0.0f;
        boolean stageActive = normalizedStage == STAGE_LISTENING || normalizedStage == STAGE_PROCESSING;

        if (stageActive) {
            boolean freshEntry = opacity <= 0.01f;
            lastActiveStage = normalizedStage;
            float targetMix = normalizedStage == STAGE_PROCESSING ? 1.0f : 0.0f;
            if (freshEntry || reduceMotion) {
                stageMix = targetMix;
            } else if (fadeDt > 0.0f) {
                stageMix = RamblerWaveformPrimitives.moveToward(stageMix, targetMix, fadeDt / STAGE_CROSSFADE_SECONDS);
            }
            opacity = reduceMotion ? 1.0f
                    : RamblerWaveformPrimitives.clamp(opacity + (fadeDt > 0.0f ? fadeDt : (1.0f / 60.0f)) / FADE_IN_SECONDS, 0.0f, 1.0f);
        } else if (reduceMotion) {
            opacity = 0.0f;
        } else if (opacity > 0.0f) {
            opacity = RamblerWaveformPrimitives.clamp(opacity - fadeDt / FADE_OUT_SECONDS, 0.0f, 1.0f);
            if (opacity <= MIN_VISIBLE_OPACITY) {
                opacity = 0.0f;
            }
        }

        if (opacity <= MIN_VISIBLE_OPACITY && !hasCommitSweep) {
            opacity = 0.0f;
            return false;
        }

        float level = Float.isFinite(level01) ? RamblerWaveformPrimitives.clamp(level01, 0.0f, 1.0f) : 0.0f;
        float response = snap.getVoiceResponse();
        int effectiveStage = stageActive ? normalizedStage : lastActiveStage;
        float inputLevel = effectiveStage == STAGE_LISTENING ? level : 0.0f;
        float targetEnv = RamblerWaveformPrimitives.clamp(0.10f + inputLevel * 0.90f * response, 0.08f, 1.25f);
        float deltaLevel = Math.max(0.0f, inputLevel - prevLevel);
        prevLevel = inputLevel;

        if (reduceMotion) {
            envelope = slowEnvelope = targetEnv;
            onsetKick = 0.0f;
        } else {
            float envRate = targetEnv > envelope ? (18.0f * response) : 6.5f;
            envelope += (targetEnv - envelope) * (1.0f - (float) Math.exp(-envRate * physicsDt));
            slowEnvelope += (envelope - slowEnvelope) * (1.0f - (float) Math.exp(-5.0f * physicsDt));
            onsetKick = Math.max(onsetKick * (float) Math.exp(-10.0f * physicsDt), Math.min(0.45f, deltaLevel * 2.2f));
            time = RamblerWaveformPrimitives.wrapPhase(time + physicsDt, 3600.0f);
            phase = RamblerWaveformPrimitives.wrapPhase(phase + physicsDt * (2.5f + 3.8f * envelope), TAU * 64.0f);
        }

        boolean painted = false;
        float smoothAlpha = 0.35f * opacity + 0.65f * RamblerWaveformPrimitives.smoothstep(0.0f, 1.0f, opacity);
        if (opacity > MIN_VISIBLE_OPACITY) {
            float listenAlpha = resolveSlotPalette(snap, isDark, themeAccent, false, listenBaseRgb, listenCoreRgb);
            float processAlpha = resolveSlotPalette(snap, isDark, themeAccent, true, processBaseRgb, processCoreRgb);
            for (int c = 0; c < 3; c++) {
                frameBaseRgb[c] = listenBaseRgb[c] + (processBaseRgb[c] - listenBaseRgb[c]) * stageMix;
                frameCoreRgb[c] = listenCoreRgb[c] + (processCoreRgb[c] - listenCoreRgb[c]) * stageMix;
            }
            float effectiveOpacity = RamblerWaveformPrimitives.clamp(
                    smoothAlpha * (listenAlpha + (processAlpha - listenAlpha) * stageMix), 0.0f, 1.0f);

            if (effectiveOpacity > 0.0002f) {
                int baseRgb = HexDotScopeRenderer.packRgb(frameBaseRgb[0], frameBaseRgb[1], frameBaseRgb[2]);
                int coreRgb = HexDotScopeRenderer.packRgb(frameCoreRgb[0], frameCoreRgb[1], frameCoreRgb[2]);
                float compactScale = RamblerWaveformPrimitives.clamp(
                        Math.min(contour.width, contour.height) / safeDensity / 48.0f, 0.65f, 1.0f);

                if (reduceMotion) {
                    drawReducedMotionBorder(canvas, safeDensity, isDark, snap, effectiveStage, level, effectiveOpacity, baseRgb, coreRgb);
                } else if (effectiveStage == STAGE_LISTENING) {
                    drawListeningBorder(canvas, safeDensity, isDark, snap, physicsDt, compactScale, effectiveOpacity, baseRgb, coreRgb);
                } else {
                    drawProcessingBorder(canvas, safeDensity, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
                }
                painted = true;
            }
        }

        if (hasCommitSweep) {
            drawCommitSweep(canvas, safeDensity, isDark, themeAccent, snap, commitProgress, reduceMotion);
            painted = true;
        }
        return (!reduceMotion || hasCommitSweep) && painted;
    }

    private float resolveSlotPalette(
            RamblerWaveformSettings.SettingsSnapshot snap, boolean isDark, int themeAccent,
            boolean processing, float[] outBase, float[] outCore) {
        String style = processing ? snap.getProcessingStyle() : snap.getListeningStyle();
        String colorSpec = processing ? snap.getProcessingColorValue() : snap.getListeningColorValue();
        if (!processing && RamblerWaveformSettings.LISTENING_STOCK.equals(style)
                && RamblerWaveformSettings.isHexDefault(colorSpec)) {
            int accent = themeAccent != 0 ? themeAccent : RamblerWaveformPrimitives.GLIF_BLUE;
            float r = Color.red(accent) / 255.0f, g = Color.green(accent) / 255.0f, b = Color.blue(accent) / 255.0f;
            outBase[0] = r; outBase[1] = g; outBase[2] = b;
            HexDotScopeRenderer.derivePhosphorCore(r, g, b, isDark, outCore);
            return RamblerWaveformPrimitives.clamp(Color.alpha(accent) / 255.0f, 0.25f, 1.0f);
        }
        return RamblerWaveformPrimitives.resolveEffectiveSlotPalette(
                style, colorSpec, isDark, themeAccent, processing, outBase, outCore, hsvScratch);
    }

    // -------------------------------------------------------------------------
    // Reduce Motion Static Ring
    // -------------------------------------------------------------------------

    private void drawReducedMotionBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            int effectiveStage, float level, float eff, int baseRgb, int coreRgb) {
        boolean listening = effectiveStage == STAGE_LISTENING;
        float voiceLift = listening ? RamblerWaveformPrimitives.clamp(level * snap.getVoiceResponse(), 0.0f, 1.0f) : 0.0f;
        float coreStrokePx = (listening ? (1.85f + 1.05f * voiceLift) : 2.0f) * d;

        if (snap.getGlowIntensity() > 0.01f) {
            drawParallelStroke(canvas, glowPaint, 0.5f * d, baseRgb,
                    (isDark ? 0.22f : 0.14f) * (listening ? (0.75f + 0.45f * voiceLift) : 0.85f)
                            * Math.min(1.5f, snap.getGlowIntensity()) * eff,
                    0.65f, coreStrokePx + 2.6f * d);
        }

        String activeStyle = listening ? snap.getListeningStyle() : snap.getProcessingStyle();
        String activeColor = listening ? snap.getListeningColorValue() : snap.getProcessingColorValue();
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(activeStyle, activeColor);
        SweepGradient staticGrad = null;
        float gradAlpha = 0.84f;
        if (RamblerWaveformSettings.isBrandStyle(activeStyle)
                || RamblerWaveformSettings.isPlasmaStyle(activeStyle)
                || effectiveBrand != null) {
            staticGrad = sweepCache.getForBrandOrHarmonic(effectiveBrand, baseRgb, coreRgb, contour.cx, contour.cy);
            gradAlpha = 0.84f + 0.14f * voiceLift;
        } else if (listening && RamblerWaveformSettings.LISTENING_STOCK_GRADIENT.equals(activeStyle)) {
            staticGrad = sweepCache.get(RamblerWaveformPrimitives.GRAD_GLIF, 0, 0, contour.cx, contour.cy);
            gradAlpha = 0.78f + 0.20f * voiceLift;
        } else if (!listening && RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER.equals(activeStyle)) {
            staticGrad = sweepCache.get(RamblerWaveformPrimitives.GRAD_PRISM,
                    HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]),
                    HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]),
                    contour.cx, contour.cy);
        }
        if (staticGrad != null) {
            shaderMatrix.reset();
            staticGrad.setLocalMatrix(shaderMatrix);
            shaderPaint.setShader(staticGrad);
            shaderPaint.setStrokeWidth(coreStrokePx);
            shaderPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(gradAlpha * eff, 1.0f));
            canvas.drawPath(contour.path, shaderPaint);
            return;
        }

        int ringRgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, listening ? (0.35f + 0.45f * voiceLift) : 0.42f);
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, contour.path, ringRgb,
                (listening ? (0.70f + 0.26f * voiceLift) : 0.78f) * eff, 1.0f, coreStrokePx);
    }

    // -------------------------------------------------------------------------
    // Listening Styles Dispatch
    // -------------------------------------------------------------------------

    private void drawListeningBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float dt, float compactScale, float eff, int baseRgb, int coreRgb) {
        switch (snap.getListeningStyle()) {
            case RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE:
                drawListeningHexAndroidWave(canvas, d, isDark, snap, dt, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.LISTENING_LIQUID_RIBBON:
                drawListeningLiquidRibbon(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.LISTENING_SPECTRUM_BARS:
                drawListeningSpectrumBars(canvas, d, isDark, snap, dt, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.LISTENING_AURORA_WAVE:
                drawListeningAuroraWave(canvas, d, isDark, snap, compactScale, eff); break;
            case RamblerWaveformSettings.LISTENING_VOICE_FILAMENT:
                drawListeningVoiceFilament(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.LISTENING_PARTICLE_STREAM:
                drawListeningParticleStream(canvas, d, isDark, snap, dt, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.LISTENING_STOCK:
                drawListeningStock(canvas, d, isDark, snap, compactScale, eff, baseRgb); break;
            case RamblerWaveformSettings.LISTENING_STOCK_GRADIENT:
                drawListeningStockGradient(canvas, d, isDark, snap, compactScale, eff); break;
            case RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR:
            case RamblerWaveformSettings.LISTENING_CLAUDE_SPARK:
            case RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT:
            case RamblerWaveformSettings.LISTENING_SIRI_AURA:
            case RamblerWaveformSettings.LISTENING_LIQUID_GLASS:
                drawListeningBrandBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.LISTENING_MATRIX_WAVE:
            case RamblerWaveformSettings.LISTENING_MATRIX_CORNER:
            case RamblerWaveformSettings.LISTENING_MATRIX_FRAME:
            case RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND:
            case RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE:
                drawFullAreaMatrixBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb, true); break;
            case RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT:
            case RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES:
            case RamblerWaveformSettings.LISTENING_PLASMA_HALO:
            case RamblerWaveformSettings.LISTENING_PLASMA_VORTEX:
            case RamblerWaveformSettings.LISTENING_PLASMA_FLARE:
                drawFullAreaPlasmaBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb, true); break;
            case RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI:
            case RamblerWaveformSettings.LISTENING_SPHERE_MORPH:
            case RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN:
            case RamblerWaveformSettings.LISTENING_SPHERE_SWARM:
            case RamblerWaveformSettings.LISTENING_SPHERE_GYRO:
                drawFullAreaSphereBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb, true); break;
            default:
                drawListeningHexDotScope(canvas, d, isDark, snap, compactScale, eff, baseRgb); break;
        }
    }

    private void drawListeningHexDotScope(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.22f, baseRgb);
        float spacingDp = snap.getDotSpacingDp();
        float spacingScale = spacingDp / RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP;
        int dotCount = RamblerWaveformPrimitives.clampInt(
                Math.round(contour.perimeterLength / (RamblerWaveformPrimitives.clamp(spacingDp * 1.95f, 4.2f, 9.6f) * d)),
                16, 120);
        int cycles = Math.max(2, Math.round(contour.perimeterLength / (66.0f * d)));
        float maxRadialPx = 4.2f * compactScale * d;
        float glowScale = snap.getGlowIntensity();
        boolean iosHalo = snap.isIosHaloGlow();
        int glowRgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 0.5f);

        for (int i = 0; i < dotCount; i++) {
            float u = i / (float) dotCount;
            contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
            float px = posScratch[0], py = posScratch[1], nx = normalScratch[0], ny = normalScratch[1];
            for (int strand = 0; strand < 2; strand++) {
                float w = strand == 0
                        ? (0.68f * (float) Math.sin(u * TAU * cycles + phase * 1.15f)
                                + 0.32f * (float) Math.sin(u * TAU * (cycles + 1) - phase * 0.72f))
                        : (0.68f * (float) Math.sin(u * TAU * cycles - phase * 0.92f + 1.57f)
                                + 0.32f * (float) Math.cos(u * TAU * (cycles + 2) + phase * 0.61f));
                float power = RamblerWaveformPrimitives.clamp(0.24f + 0.76f * Math.abs(w) * (0.35f + 0.65f * envelope), 0.14f, 1.0f);
                float radial = 0.32f * maxRadialPx * (0.35f + 0.65f * envelope) + w * maxRadialPx * (0.25f + 0.75f * envelope);
                float dx = px + nx * radial, dy = py + ny * radial;
                float dotR = (0.85f + 0.75f * power) * d * (0.82f + 0.24f * spacingScale);
                if (glowScale > 0.01f && power > 0.30f) {
                    RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, dx, dy, dotR * (iosHalo ? 2.55f : 2.10f), glowRgb,
                            (isDark ? 0.22f : 0.13f) * (iosHalo ? 1.25f : 1.0f) * power * power * Math.min(1.7f, glowScale) * eff, 0.72f);
                }
                int rgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp(power * power * 1.05f, 0.0f, 0.95f));
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, dx, dy, dotR, rgb,
                        (0.32f + 0.66f * power) * (strand == 0 ? 1.0f : 0.78f) * eff, 1.0f);
            }
        }
    }

    private void drawListeningHexAndroidWave(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float dt, float compactScale, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.26f, baseRgb);
        waveShiftAccum += dt * (16.0f + 22.0f * envelope);
        while (waveShiftAccum >= 1.0f) {
            waveShiftAccum -= 1.0f;
            waveHead = (waveHead + 1) % WAVE_HISTORY;
            waveHistory[waveHead] = RamblerWaveformPrimitives.clamp(0.18f + 0.82f * envelope, 0.14f, 1.0f);
        }
        float glowScale = snap.getGlowIntensity();
        int pulseCount = contour.perimeterLength > 180.0f * d ? 4 : 3;
        float baseArcLen = contour.perimeterLength / (pulseCount * 2.15f);
        float scrollOffset = (time * (0.42f + 0.55f * envelope)) * contour.perimeterLength;

        for (int p = 0; p < pulseCount; p++) {
            float histSample = waveHistory[(waveHead - p * 7 + WAVE_HISTORY * 4) % WAVE_HISTORY];
            float pulseEnergy = RamblerWaveformPrimitives.clamp(0.32f + 0.68f * Math.max(histSample, envelope * 0.85f), 0.22f, 1.0f);
            float startD = scrollOffset + (p * contour.perimeterLength) / pulseCount;
            float segLen = baseArcLen * (0.68f + 0.55f * pulseEnergy);
            float strokeW = (1.65f + 1.85f * pulseEnergy) * d;

            if (contour.extractWrappedSegment(startD, segLen, segmentPath, posScratch)) {
                if (glowScale > 0.01f) {
                    RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, segmentPath, baseRgb,
                            (isDark ? 0.28f : 0.16f) * pulseEnergy * Math.min(1.6f, glowScale) * eff, 0.72f, strokeW + 3.2f * d);
                }
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, segmentPath, baseRgb,
                        (0.55f + 0.42f * pulseEnergy) * eff, 1.0f, strokeW);
            }
            float crestLen = segLen * 0.46f;
            drawSegmentStroke(canvas, strokePaint, startD + (segLen - crestLen) * 0.5f, crestLen, coreRgb,
                    (0.68f + 0.30f * pulseEnergy) * eff, 1.0f, strokeW * 0.62f);

            contour.sample(startD + segLen * 0.5f, posScratch, normalScratch);
            float waveDisp = (1.2f + 2.8f * pulseEnergy * compactScale) * d * (0.55f + 0.45f * (float) Math.sin(phase * 1.6f + p * 1.9f));
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint,
                    posScratch[0] + normalScratch[0] * waveDisp, posScratch[1] + normalScratch[1] * waveDisp,
                    (1.15f + 0.80f * pulseEnergy) * d, coreRgb, 0.90f * pulseEnergy * eff, 1.0f);
        }
    }

    private void drawListeningLiquidRibbon(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb) {
        float spacingNorm = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int baseHarmonic = Math.max(2, Math.round(contour.perimeterLength / (72.0f * d))) + (spacingNorm < 0.35f ? 1 : 0);
        float maxAmpPx = 4.6f * compactScale * d;
        float glowScale = snap.getGlowIntensity();
        float liftScale = 0.70f + 0.30f * Math.min(1.6f, glowScale);

        for (int layer = 0; layer < 3; layer++) {
            float layerEnv = layer == 1 ? slowEnvelope : envelope;
            float layerAmp = maxAmpPx * (layer == 0 ? 1.0f : (layer == 1 ? 0.74f : 0.54f)) * (0.22f + 0.78f * layerEnv);
            int freq1 = baseHarmonic + layer, freq2 = baseHarmonic * 2 + (layer == 2 ? 1 : 0);
            float layerPhase = phase * (layer == 0 ? 1.0f : (layer == 1 ? -0.78f : 1.32f)) + layer * 1.45f;
            for (int i = 0; i < SPLINE_SAMPLES; i++) {
                float u = i / (float) SPLINE_SAMPLES;
                contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
                float w = (float) Math.sin(u * TAU * freq1 + layerPhase) + 0.42f * (float) Math.sin(u * TAU * freq2 - layerPhase * 0.72f);
                float disp = (0.38f + 0.62f * w * 0.72f) * layerAmp;
                splineX[i] = posScratch[0] + normalScratch[0] * disp;
                splineY[i] = posScratch[1] + normalScratch[1] * disp;
            }
            RamblerWaveformPrimitives.buildClosedMidpointSpline(wavePath, splineX, splineY, SPLINE_SAMPLES);
            if (layer == 0 && glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, wavePath, baseRgb,
                        (isDark ? 0.24f : 0.14f) * liftScale * eff, 0.68f, (5.2f + 2.2f * slowEnvelope) * d);
            }
            int rgb = layer == 2 ? coreRgb : RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, layer == 0 ? 0.15f : 0.50f);
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, rgb,
                    (layer == 0 ? 0.42f : (layer == 1 ? 0.62f : 0.92f)) * eff, 1.0f,
                    (layer == 0 ? 3.1f : (layer == 1 ? 2.2f : 1.55f)) * d * (0.85f + 0.25f * layerEnv));
        }
    }

    private void drawListeningSpectrumBars(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float dt, float compactScale, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.34f, baseRgb);
        float pitchDp = RamblerWaveformPrimitives.clamp(snap.getDotSpacingDp() * 2.35f, 5.2f, 10.6f);
        int barCount = RamblerWaveformPrimitives.clampInt(Math.round(contour.perimeterLength / (pitchDp * d)), 16, MAX_EQ_BARS);
        float barStrokePx = RamblerWaveformPrimitives.clamp(pitchDp * 0.40f, 1.6f, 3.2f) * d;
        float minLenPx = 1.4f * d, maxLenPx = 6.2f * compactScale * d, startOff = 0.35f * d;
        float stiffness = 135.0f * snap.getVoiceResponse(), glowScale = snap.getGlowIntensity();

        for (int i = 0; i < barCount; i++) {
            float u = i / (float) barCount;
            float band = 0.48f * (0.55f + 0.45f * (float) Math.sin(phase * 1.15f - u * TAU * 2.0f))
                    + 0.34f * (0.55f + 0.45f * (float) Math.cos(phase * 2.05f + u * TAU * 4.0f))
                    + 0.18f * (0.55f + 0.45f * (float) Math.sin(phase * 3.10f - u * TAU * 6.0f));
            float energy = RamblerWaveformPrimitives.clamp(0.08f + (envelope * 0.88f + onsetKick * 0.62f) * band, 0.05f, 1.0f);
            eqVel[i] += ((energy - eqHeight[i]) * stiffness - eqVel[i] * 16.5f) * dt;
            eqHeight[i] = RamblerWaveformPrimitives.clamp(eqHeight[i] + eqVel[i] * dt, 0.05f, 1.0f);
            if (eqHeight[i] >= eqPeak[i]) {
                eqPeak[i] = eqHeight[i];
                eqHold[i] = 0.18f;
            } else if (eqHold[i] > 0.0f) {
                eqHold[i] -= dt;
            } else {
                eqPeak[i] = Math.max(eqHeight[i], eqPeak[i] - 0.90f * dt);
            }

            contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
            float px = posScratch[0], py = posScratch[1], nx = normalScratch[0], ny = normalScratch[1];
            float hNorm = eqHeight[i], barLen = minLenPx + (maxLenPx - minLenPx) * hNorm;
            float x0 = px + nx * startOff, y0 = py + ny * startOff;
            float x1 = px + nx * (startOff + barLen), y1 = py + ny * (startOff + barLen);

            if (glowScale > 0.01f && hNorm > 0.16f) {
                RamblerWaveformPrimitives.drawStrokeLine(canvas, glowPaint, x0, y0, x1, y1, baseRgb,
                        (isDark ? 0.24f : 0.14f) * hNorm * Math.min(1.6f, glowScale) * eff, 0.65f, barStrokePx + 2.2f * d);
            }
            int barRgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb,
                    RamblerWaveformPrimitives.clamp((hNorm - 0.25f) * 1.25f, 0.0f, 1.0f));
            RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint, x0, y0, x1, y1, barRgb,
                    (0.46f + 0.52f * hNorm) * eff, 1.0f, barStrokePx);
            if (eqPeak[i] > hNorm + 0.06f) {
                float peakDist = startOff + minLenPx + (maxLenPx - minLenPx) * eqPeak[i] + 1.1f * d;
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, px + nx * peakDist, py + ny * peakDist,
                        barStrokePx * 0.45f, coreRgb, 0.86f * eff, 1.0f);
            }
        }
    }

    private void drawListeningAuroraWave(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff) {
        SweepGradient aurora = sweepCache.get(RamblerWaveformPrimitives.GRAD_AURORA,
                HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]),
                HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]),
                contour.cx, contour.cy);
        float glowScale = snap.getGlowIntensity();
        float liftScale = 0.72f + 0.28f * Math.min(1.7f, glowScale);
        float angle1 = (time * (38.0f + 54.0f * slowEnvelope)) % 360.0f;
        float angle2 = (360.0f - ((time * (26.0f + 36.0f * slowEnvelope) + 125.0f) % 360.0f)) % 360.0f;

        if (glowScale > 0.01f) {
            installSweep(aurora, angle1, (5.2f + 2.8f * slowEnvelope) * d,
                    (isDark ? 0.34f : 0.22f) * liftScale * eff, 0.72f);
            contour.drawParallel(canvas, (0.9f + 1.1f * slowEnvelope) * compactScale * d, shaderPaint, scratchRect);
        }
        int freq = Math.max(2, Math.round(contour.perimeterLength / (90.0f * d)));
        float ampPx = (1.6f + 2.6f * envelope) * compactScale * d;
        for (int i = 0; i < SPLINE_SAMPLES; i++) {
            float u = i / (float) SPLINE_SAMPLES;
            contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
            float disp = (0.55f + 0.45f * (float) Math.cos(u * TAU * freq + phase * 0.72f)) * ampPx;
            splineX[i] = posScratch[0] + normalScratch[0] * disp;
            splineY[i] = posScratch[1] + normalScratch[1] * disp;
        }
        RamblerWaveformPrimitives.buildClosedMidpointSpline(wavePath, splineX, splineY, SPLINE_SAMPLES);
        installSweep(aurora, angle2, (2.6f + 1.4f * envelope) * d, (isDark ? 0.66f : 0.52f) * eff, 0.90f);
        canvas.drawPath(wavePath, shaderPaint);

        installSweep(aurora, angle1, (1.75f + 0.85f * envelope) * d, 0.92f * eff, 1.0f);
        canvas.drawPath(contour.path, shaderPaint);
    }

    private void drawListeningVoiceFilament(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.20f, baseRgb);
        float spacingNorm = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int freq = Math.max(3, Math.round(contour.perimeterLength / ((46.0f + 18.0f * spacingNorm) * d)));
        float maxDeflectPx = 4.4f * compactScale * d, glowScale = snap.getGlowIntensity();
        float sparkBoost = RamblerWaveformPrimitives.clamp(envelope + onsetKick * 0.8f, 0.10f, 1.35f);

        for (int strand = 0; strand < 2; strand++) {
            float sign = strand == 0 ? 1.0f : -1.0f;
            float strandPhase = phase * (strand == 0 ? 1.45f : -1.18f) + strand * 1.9f;
            for (int i = 0; i < SPLINE_SAMPLES; i++) {
                float u = i / (float) SPLINE_SAMPLES;
                contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
                float h = (float) Math.sin(u * TAU * freq + strandPhase)
                        + 0.44f * (float) Math.sin(u * TAU * (freq * 2) - strandPhase * 1.45f)
                        + 0.20f * (float) Math.cos(u * TAU * (freq * 3) + strandPhase * 0.85f);
                float disp = sign * h * 0.62f * maxDeflectPx * (0.20f + 0.80f * sparkBoost);
                splineX[i] = posScratch[0] + normalScratch[0] * disp;
                splineY[i] = posScratch[1] + normalScratch[1] * disp;
            }
            RamblerWaveformPrimitives.buildClosedMidpointSpline(wavePath, splineX, splineY, SPLINE_SAMPLES);
            if (glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, wavePath, baseRgb,
                        (isDark ? 0.26f : 0.15f) * (strand == 0 ? 1.0f : 0.72f) * Math.min(1.6f, glowScale) * eff,
                        0.70f, (strand == 0 ? 4.4f : 3.2f) * d);
            }
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, strand == 0 ? coreRgb : baseRgb,
                    (strand == 0 ? 0.94f : 0.66f) * eff, 1.0f, (strand == 0 ? 1.65f : 1.25f) * d);
        }

        if (sparkBoost > 0.22f) {
            int sparkCount = contour.perimeterLength > 180.0f * d ? 6 : 4;
            float sparkIntensity = RamblerWaveformPrimitives.clamp((sparkBoost - 0.18f) * 1.15f, 0.0f, 1.0f);
            for (int s = 0; s < sparkCount; s++) {
                float u = RamblerWaveformPrimitives.positiveMod((s / (float) sparkCount) + time * (0.28f + 0.18f * (s & 1)), 1.0f);
                contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
                float flicker = 0.55f + 0.45f * (float) Math.sin(phase * 3.2f + s * 2.3f);
                float outOff = (1.2f + 2.8f * sparkIntensity * flicker) * compactScale * d;
                float sx = posScratch[0] + normalScratch[0] * outOff, sy = posScratch[1] + normalScratch[1] * outOff;
                if (glowScale > 0.01f) {
                    RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, sx, sy, (2.6f + 1.2f * sparkIntensity) * d,
                            baseRgb, 0.32f * sparkIntensity * flicker * Math.min(1.5f, glowScale) * eff, 0.72f);
                }
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, sx, sy, (1.1f + 0.65f * sparkIntensity) * d,
                        coreRgb, 0.95f * sparkIntensity * flicker * eff, 1.0f);
            }
        }
    }

    private void drawListeningParticleStream(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float dt, float compactScale, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.24f, baseRgb);
        if (!particlesSeeded) {
            for (int i = 0; i < MAX_PARTICLES; i++) {
                respawnParticle(i, true);
            }
            particlesSeeded = true;
        }
        float spacingNorm = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int activeCount = RamblerWaveformPrimitives.clampInt(
                Math.round(MAX_PARTICLES - 16.0f * RamblerWaveformPrimitives.clamp(spacingNorm, 0.0f, 1.0f)), 22, MAX_PARTICLES);
        float baseDotR = (1.05f + 0.65f * spacingNorm) * d, maxFlarePx = 5.4f * compactScale * d;
        float speedBoost = 0.65f + 1.95f * envelope, glowScale = snap.getGlowIntensity();

        for (int i = 0; i < activeCount; i++) {
            partAge[i] += dt * (0.75f + 0.65f * envelope);
            if (partAge[i] >= partMaxAge[i]) {
                respawnParticle(i, false);
            } else {
                partU[i] = RamblerWaveformPrimitives.positiveMod(partU[i] + partSpeed[i] * speedBoost * dt, 1.0f);
                partRadial[i] += (0.28f + 0.85f * envelope) * dt;
            }
            float life = RamblerWaveformPrimitives.clamp(partAge[i] / Math.max(0.15f, partMaxAge[i]), 0.0f, 1.0f);
            float alpha = RamblerWaveformPrimitives.smoothstep(0.0f, 0.16f, life)
                    * (1.0f - RamblerWaveformPrimitives.smoothstep(0.60f, 1.0f, life))
                    * (0.45f + 0.55f * RamblerWaveformPrimitives.clamp(envelope, 0.0f, 1.0f)) * eff;
            if (alpha <= 0.01f) {
                continue;
            }
            float dist = partU[i] * contour.perimeterLength;
            contour.sample(dist, posScratch, normalScratch);
            float radialOff = (0.3f + RamblerWaveformPrimitives.clamp(partRadial[i], 0.0f, 1.1f) * (0.35f + 0.65f * envelope)) * maxFlarePx;
            float px = posScratch[0] + normalScratch[0] * radialOff, py = posScratch[1] + normalScratch[1] * radialOff;

            float streakLen = RamblerWaveformPrimitives.clamp(partSpeed[i] * speedBoost * contour.perimeterLength * 0.045f, 1.6f * d, 9.0f * d);
            contour.sample(RamblerWaveformPrimitives.positiveMod(dist - streakLen, contour.perimeterLength), posScratch, normalScratch);
            RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint,
                    posScratch[0] + normalScratch[0] * (radialOff * 0.85f), posScratch[1] + normalScratch[1] * (radialOff * 0.85f),
                    px, py, baseRgb, alpha * 0.48f, 0.75f, baseDotR * 1.05f);

            float r = baseDotR * (0.65f + 0.55f * (1.0f - life) + 0.30f * envelope);
            if (glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, px, py, r * 2.25f, baseRgb,
                        alpha * (isDark ? 0.32f : 0.20f) * Math.min(1.6f, glowScale), 0.70f);
            }
            int dotRgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp(1.0f - life * 0.6f, 0.2f, 1.0f));
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, px, py, r, dotRgb, alpha, 1.0f);
        }
    }

    private void drawListeningStock(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb) {
        float pulse = RamblerWaveformPrimitives.clamp(0.18f * (0.5f + 0.5f * (float) Math.sin(time * 3.1f)) + 0.82f * envelope, 0.12f, 1.15f);
        float glowScale = snap.getGlowIntensity();
        float expandPx = (0.35f + 1.35f * pulse) * compactScale * d, coreStrokePx = (2.0f + 1.45f * pulse) * d;
        if (glowScale > 0.01f) {
            float gScale = Math.min(1.8f, glowScale) * eff;
            drawParallelStroke(canvas, glowPaint, expandPx + 0.6f * d, baseRgb,
                    (isDark ? 0.18f : 0.11f) * (0.55f + 0.55f * pulse) * gScale, 0.58f, coreStrokePx + 4.4f * d);
            drawParallelStroke(canvas, glowPaint, expandPx * 0.5f, baseRgb,
                    (isDark ? 0.30f : 0.20f) * (0.60f + 0.45f * pulse) * gScale, 0.72f, coreStrokePx + 2.0f * d);
        }
        int ringRgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp(0.25f + 0.55f * pulse, 0.0f, 0.90f));
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, contour.path, ringRgb, (0.76f + 0.22f * pulse) * eff, 1.0f, coreStrokePx);
    }

    private void drawListeningStockGradient(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff) {
        SweepGradient glif = sweepCache.get(RamblerWaveformPrimitives.GRAD_GLIF, 0, 0, contour.cx, contour.cy);
        float angleDeg = (time * (78.0f + 110.0f * slowEnvelope)) % 360.0f;
        float pulse = RamblerWaveformPrimitives.clamp(0.15f + 0.85f * envelope, 0.15f, 1.15f);
        float glowScale = snap.getGlowIntensity(), coreStrokePx = (2.2f + 1.35f * pulse) * d;
        if (glowScale > 0.01f) {
            installSweep(glif, angleDeg, coreStrokePx + 3.8f * d,
                    (isDark ? 0.32f : 0.20f) * (0.60f + 0.45f * pulse) * Math.min(1.7f, glowScale) * eff, 0.75f);
            contour.drawParallel(canvas, (0.5f + 1.0f * pulse) * compactScale * d, shaderPaint, scratchRect);
        }
        installSweep(glif, angleDeg, coreStrokePx, (0.84f + 0.16f * pulse) * eff, 1.0f);
        canvas.drawPath(contour.path, shaderPaint);
    }

    /** 5-pass Gaussian-weighted optical glow along {@code contour.path} using installed shader. */
    private void drawGaussianSweepContour(
            Canvas canvas, float d, boolean isDark, float glowScale, float compactScale,
            float eff, float coreStrokePx, float pulse) {
        if (glowScale > 0.01f) {
            float scale = (isDark ? 1.0f : 0.62f) * (0.64f + 0.42f * pulse) * Math.min(1.75f, glowScale) * eff;
            drawGaussianPass(canvas, coreStrokePx + 8.6f * d, 0.085f * scale, 0.24f, (1.15f + 0.90f * pulse) * compactScale * d);
            drawGaussianPass(canvas, coreStrokePx + 5.4f * d, 0.165f * scale, 0.42f, (0.65f + 0.55f * pulse) * compactScale * d);
            drawGaussianPass(canvas, coreStrokePx + 2.8f * d, 0.340f * scale, 0.68f, (0.25f + 0.28f * pulse) * compactScale * d);
        }
        shaderPaint.setStrokeWidth(coreStrokePx);
        shaderPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte((0.86f + 0.12f * pulse) * eff, 0.98f));
        canvas.drawPath(contour.path, shaderPaint);
    }

    private void drawGaussianPass(Canvas canvas, float strokeW, float alpha, float maxAlpha, float offsetPx) {
        shaderPaint.setStrokeWidth(strokeW);
        shaderPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(alpha, maxAlpha));
        contour.drawParallel(canvas, offsetPx, shaderPaint, scratchRect);
    }

    /** Unified Listening border renderer for all 5 AI brand &amp; Liquid Glass styles. */
    private void drawListeningBrandBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb) {
        String style = snap.getListeningStyle();
        String brand = RamblerWaveformSettings.resolveEffectiveBrand(style, snap.getListeningColorValue());
        SweepGradient grad = sweepCache.getForBrandOrHarmonic(brand,
                HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]),
                HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]),
                contour.cx, contour.cy);

        boolean isPerplexity = RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR.equals(style);
        boolean isClaude = RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style);
        boolean isGemini = RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT.equals(style);
        boolean isSiri = RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style);

        float angleDeg = isPerplexity ? (phase * 22.0f) % 360.0f
                : isClaude ? (phase * 20.0f) % 360.0f
                : isGemini ? (phase * 24.0f) % 360.0f
                : isSiri ? (time * (48.0f + 42.0f * slowEnvelope)) % 360.0f
                : (time * 36.0f + phase * 12.0f) % 360.0f;
        float pulse = isSiri ? RamblerWaveformPrimitives.clamp(0.22f + 0.80f * envelope, 0.22f, 1.18f)
                : isGemini ? RamblerWaveformPrimitives.clamp(0.18f + 0.82f * envelope, 0.18f, 1.18f)
                : (!isPerplexity && !isClaude) ? RamblerWaveformPrimitives.clamp(0.18f + 0.80f * envelope, 0.18f, 1.14f)
                : RamblerWaveformPrimitives.clamp(0.18f + 0.82f * envelope, 0.18f, 1.16f);

        float glowMul = isSiri ? 1.12f : (!isPerplexity && !isClaude && !isGemini ? 0.78f : 1.0f);
        float alphaMul = (!isPerplexity && !isClaude && !isGemini && !isSiri) ? 0.74f : 1.0f;
        float coreStrokePx = (isPerplexity ? (1.85f + 1.05f * pulse)
                : isClaude ? (1.90f + 1.05f * pulse)
                : isGemini ? (1.85f + 1.10f * pulse)
                : isSiri ? (1.95f + 1.15f * pulse) : (1.45f + 0.65f * pulse)) * d;

        shaderMatrix.setRotate(angleDeg, contour.cx, contour.cy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);
        drawGaussianSweepContour(canvas, d, isDark, snap.getGlowIntensity() * glowMul, compactScale,
                eff * alphaMul, coreStrokePx, pulse);

        float perim = contour.perimeterLength;
        if (isPerplexity) {
            float maxRippleOutPx = (3.6f + 2.6f * RamblerWaveformPrimitives.clamp(envelope, 0.0f, 1.0f)) * compactScale * d;
            for (int r = 0; r < 2; r++) {
                float p = RamblerWaveformPrimitives.positiveMod(phase * 0.15f + r * 0.5f, 1.0f);
                float fade = RamblerWaveformPrimitives.smoothstep(0.0f, 0.18f, p) * (1.0f - RamblerWaveformPrimitives.smoothstep(0.28f, 1.0f, p));
                drawParallelStroke(canvas, strokePaint, (1.0f - (1.0f - p) * (1.0f - p)) * maxRippleOutPx,
                        RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 1.0f - p),
                        fade * (0.30f + 0.36f * envelope) * eff, 0.62f, (1.45f - 0.65f * p) * d);
            }
            drawOpposingArcs(canvas, phase * 0.14f * perim, perim * (0.16f + 0.08f * envelope),
                    coreRgb, (0.68f + 0.24f * envelope) * eff, 0.92f, 1.15f * d);
        } else if (isClaude) {
            float shimmerLen = perim * (0.20f + 0.08f * envelope);
            float s1 = phase * 0.13f * perim;
            float s2 = perim - RamblerWaveformPrimitives.positiveMod((phase * 0.09f + 0.5f) * perim, perim);
            drawSegmentStroke(canvas, strokePaint, s1, shimmerLen, coreRgb, (0.72f + 0.22f * pulse) * eff, 0.94f, (1.45f + 0.45f * pulse) * d);
            drawSegmentStroke(canvas, strokePaint, s2, shimmerLen * 0.72f, coreRgb, (0.72f + 0.22f * pulse) * eff, 0.94f, (1.45f + 0.45f * pulse) * d);
        } else if (isGemini) {
            drawSegmentStroke(canvas, strokePaint, phase * 0.13f * perim, perim * (0.20f + 0.08f * pulse),
                    isDark ? 0xF2F7FF : coreRgb, (isDark ? 0.74f : 0.48f) * (0.72f + 0.28f * pulse) * eff, 0.90f, 1.10f * d);
        } else if (isSiri) {
            drawOpposingArcs(canvas, (time * 0.24f + phase * 0.06f) * perim, perim * (0.18f + 0.08f * pulse),
                    isDark ? 0xFFF8F1 : coreRgb, (isDark ? 0.66f : 0.44f) * eff, 0.86f, 1.15f * d);
        } else {
            float arcLen = perim * (0.22f + 0.08f * pulse), travel = (time * 0.22f + phase * 0.05f) * perim;
            drawSegmentStroke(canvas, strokePaint, travel, arcLen, isDark ? 0xFFFFFF : coreRgb,
                    (isDark ? 0.88f : 0.68f) * eff, 0.96f, (1.55f + 0.55f * pulse) * d);
            drawSegmentStroke(canvas, strokePaint, travel + perim * 0.5f, arcLen * 0.82f, baseRgb,
                    (isDark ? 0.72f : 0.56f) * eff, 0.88f, (1.45f + 0.45f * pulse) * d);
        }
    }

    // -------------------------------------------------------------------------
    // Processing Styles Dispatch
    // -------------------------------------------------------------------------

    private void drawProcessingBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb) {
        switch (snap.getProcessingStyle()) {
            case RamblerWaveformSettings.PROCESSING_PULSE:
                drawProcessingPulse(canvas, d, isDark, snap, compactScale, eff, baseRgb); break;
            case RamblerWaveformSettings.PROCESSING_SWEEP:
                drawProcessingSweep(canvas, d, isDark, snap, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.PROCESSING_COMET_ORBIT:
                drawProcessingCometOrbit(canvas, d, isDark, snap, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.PROCESSING_THINKING_WAVE:
                drawProcessingThinkingWave(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE:
                drawProcessingHarmonicRipple(canvas, d, isDark, snap, compactScale, eff, coreRgb); break;
            case RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER:
                drawProcessingPrismShimmer(canvas, d, isDark, snap, compactScale, eff, coreRgb); break;
            case RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR:
            case RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK:
            case RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT:
            case RamblerWaveformSettings.PROCESSING_SIRI_AURA:
            case RamblerWaveformSettings.PROCESSING_LIQUID_GLASS:
                drawProcessingBrandBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb); break;
            case RamblerWaveformSettings.PROCESSING_MATRIX_WAVE:
            case RamblerWaveformSettings.PROCESSING_MATRIX_CORNER:
            case RamblerWaveformSettings.PROCESSING_MATRIX_FRAME:
            case RamblerWaveformSettings.PROCESSING_MATRIX_DIAMOND:
            case RamblerWaveformSettings.PROCESSING_MATRIX_SPARKLE:
                drawFullAreaMatrixBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb, false); break;
            case RamblerWaveformSettings.PROCESSING_PLASMA_FILAMENT:
            case RamblerWaveformSettings.PROCESSING_PLASMA_RIPPLES:
            case RamblerWaveformSettings.PROCESSING_PLASMA_HALO:
            case RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX:
            case RamblerWaveformSettings.PROCESSING_PLASMA_FLARE:
                drawFullAreaPlasmaBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb, false); break;
            case RamblerWaveformSettings.PROCESSING_SPHERE_FIBONACCI:
            case RamblerWaveformSettings.PROCESSING_SPHERE_MORPH:
            case RamblerWaveformSettings.PROCESSING_SPHERE_MERIDIAN:
            case RamblerWaveformSettings.PROCESSING_SPHERE_SWARM:
            case RamblerWaveformSettings.PROCESSING_SPHERE_GYRO:
                drawFullAreaSphereBorder(canvas, d, isDark, snap, compactScale, eff, baseRgb, coreRgb, false); break;
            default:
                drawProcessingFlow(canvas, d, isDark, snap, eff, baseRgb, coreRgb); break;
        }
    }

    private void drawProcessingFlow(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.28f, baseRgb);
        float glowScale = snap.getGlowIntensity(), travel = time * 0.58f * contour.perimeterLength, waveLen = contour.perimeterLength * 0.34f;
        for (int w = 0; w < 2; w++) {
            float startD = travel + (w * contour.perimeterLength) * 0.5f;
            if (contour.extractWrappedSegment(startD, waveLen, segmentPath, posScratch)) {
                if (glowScale > 0.01f) {
                    RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, segmentPath, baseRgb,
                            (isDark ? 0.28f : 0.17f) * Math.min(1.6f, glowScale) * eff, 0.68f, 5.4f * d);
                }
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, segmentPath, baseRgb, 0.70f * eff, 1.0f, 2.4f * d);
            }
            drawSegmentStroke(canvas, strokePaint, startD + waveLen * 0.45f, waveLen * 0.55f, coreRgb, 0.92f * eff, 1.0f, 1.9f * d);
        }
    }

    private void drawProcessingPulse(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb) {
        float breath = 0.5f + 0.5f * (float) Math.sin(time * 2.5f);
        float glowScale = snap.getGlowIntensity(), expandPx = (0.8f + 2.4f * breath) * compactScale * d;
        if (glowScale > 0.01f) {
            float gScale = Math.min(1.7f, glowScale) * eff;
            drawParallelStroke(canvas, glowPaint, expandPx, baseRgb,
                    (isDark ? 0.22f : 0.14f) * (0.45f + 0.55f * breath) * gScale, 0.62f, (4.2f + 2.8f * breath) * d);
            drawParallelStroke(canvas, glowPaint, expandPx * 0.45f, baseRgb,
                    (isDark ? 0.34f : 0.22f) * (0.50f + 0.50f * breath) * gScale, 0.72f, (2.8f + 1.4f * breath) * d);
        }
        int ringRgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 0.25f + 0.65f * breath);
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, contour.path, ringRgb, (0.55f + 0.42f * breath) * eff, 1.0f, (1.75f + 0.95f * breath) * d);
    }

    private void drawProcessingSweep(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.30f, baseRgb);
        float glowScale = snap.getGlowIntensity(), arcLen = contour.perimeterLength * 0.26f, headStart = time * 0.82f * contour.perimeterLength;
        if (contour.extractWrappedSegment(headStart, arcLen, segmentPath, posScratch)) {
            if (glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, segmentPath, baseRgb,
                        (isDark ? 0.34f : 0.22f) * Math.min(1.6f, glowScale) * eff, 0.72f, 5.8f * d);
            }
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, segmentPath, baseRgb, 0.76f * eff, 1.0f, 2.6f * d);
        }
        float hotLen = arcLen * 0.44f;
        drawSegmentStroke(canvas, strokePaint, headStart + (arcLen - hotLen) * 0.5f, hotLen, coreRgb, 0.96f * eff, 1.0f, 2.1f * d);
    }

    private void drawProcessingCometOrbit(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.20f, baseRgb);
        float glowScale = snap.getGlowIntensity(), headDist = time * 0.88f * contour.perimeterLength;
        int tailSlices = 8;
        float sliceLen = (contour.perimeterLength * 0.42f) / tailSlices;
        for (int s = tailSlices - 1; s >= 0; s--) {
            float frac = 1.0f - (s / (float) tailSlices);
            int rgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, frac * frac * 0.72f);
            drawSegmentStroke(canvas, strokePaint, headDist - (s + 1) * sliceLen, sliceLen * 1.12f,
                    rgb, frac * frac * 0.84f * eff, 0.92f, (0.9f + 2.1f * frac) * d);
        }
        contour.sample(headDist, posScratch, normalScratch);
        if (glowScale > 0.01f) {
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, posScratch[0], posScratch[1], 5.0f * d, baseRgb,
                    (isDark ? 0.42f : 0.26f) * Math.min(1.6f, glowScale) * eff, 0.78f);
        }
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, posScratch[0], posScratch[1], 2.35f * d, coreRgb, 0.98f * eff, 1.0f);
    }

    private void drawProcessingThinkingWave(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb) {
        int cycles = Math.max(2, Math.round(contour.perimeterLength / (78.0f * d)));
        float ampPx = 3.2f * compactScale * d, breath = 0.62f + 0.38f * (float) Math.sin(time * 2.1f);
        float glowScale = snap.getGlowIntensity();
        for (int strand = 0; strand < 2; strand++) {
            float sign = strand == 0 ? 1.0f : -1.0f, strandPhase = time * (strand == 0 ? 2.9f : -2.2f) + strand * 1.3f;
            for (int i = 0; i < SPLINE_SAMPLES; i++) {
                float u = i / (float) SPLINE_SAMPLES;
                contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
                float disp = sign * (float) Math.sin(u * TAU * cycles + strandPhase) * ampPx * breath;
                splineX[i] = posScratch[0] + normalScratch[0] * disp;
                splineY[i] = posScratch[1] + normalScratch[1] * disp;
            }
            RamblerWaveformPrimitives.buildClosedMidpointSpline(wavePath, splineX, splineY, SPLINE_SAMPLES);
            if (strand == 0 && glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, wavePath, baseRgb,
                        (isDark ? 0.24f : 0.14f) * Math.min(1.6f, glowScale) * eff, 0.65f, 4.4f * d);
            }
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, strand == 0 ? coreRgb : baseRgb,
                    (strand == 0 ? 0.90f : 0.54f) * eff, 1.0f, (strand == 0 ? 1.85f : 1.35f) * d);
        }
        float crestDist = time * 0.56f * contour.perimeterLength;
        contour.sample(crestDist, posScratch, normalScratch);
        float crestDisp = (float) Math.sin(RamblerWaveformPrimitives.positiveMod(crestDist / contour.perimeterLength, 1.0f) * TAU * cycles + time * 2.9f) * ampPx * breath;
        float cx = posScratch[0] + normalScratch[0] * crestDisp, cy = posScratch[1] + normalScratch[1] * crestDisp;
        if (glowScale > 0.01f) {
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx, cy, 4.4f * d, baseRgb, 0.34f * Math.min(1.6f, glowScale) * eff, 0.70f);
        }
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx, cy, 2.0f * d, coreRgb, 0.92f * eff, 1.0f);
    }

    private void drawProcessingHarmonicRipple(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int coreRgb) {
        float glowScale = snap.getGlowIntensity(), maxRippleOutPx = 5.8f * compactScale * d;
        for (int r = 0; r < 3; r++) {
            float p = RamblerWaveformPrimitives.positiveMod(time * 0.68f + (r / 3.0f), 1.0f);
            float alpha = RamblerWaveformPrimitives.smoothstep(0.0f, 0.14f, p)
                    * (1.0f - RamblerWaveformPrimitives.smoothstep(0.18f, 1.0f, p))
                    * (isDark ? 0.72f : 0.56f) * (0.72f + 0.28f * Math.min(1.6f, glowScale)) * eff;
            drawParallelStroke(canvas, strokePaint, (1.0f - (1.0f - p) * (1.0f - p)) * maxRippleOutPx,
                    RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 1.0f - p), alpha, 0.88f, (2.1f - p) * d);
        }
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, contour.path, coreRgb, 0.84f * eff, 1.0f, 1.85f * d);
    }

    private void drawProcessingPrismShimmer(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int coreRgb) {
        SweepGradient prism = sweepCache.get(RamblerWaveformPrimitives.GRAD_PRISM,
                HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]),
                HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]),
                contour.cx, contour.cy);
        float angleDeg = (time * 84.0f) % 360.0f;
        if (snap.getGlowIntensity() > 0.01f) {
            installSweep(prism, angleDeg, 5.0f * d, (isDark ? 0.30f : 0.18f) * Math.min(1.7f, snap.getGlowIntensity()) * eff, 0.70f);
            contour.drawParallel(canvas, 0.8f * compactScale * d, shaderPaint, scratchRect);
        }
        installSweep(prism, angleDeg, 2.35f * d, 0.92f * eff, 1.0f);
        canvas.drawPath(contour.path, shaderPaint);

        float glintLen = contour.perimeterLength * 0.12f;
        float g1 = time * 0.95f * contour.perimeterLength;
        float g2 = contour.perimeterLength - RamblerWaveformPrimitives.positiveMod((time * 0.64f + 0.37f) * contour.perimeterLength, contour.perimeterLength);
        drawSegmentStroke(canvas, strokePaint, g1, glintLen, coreRgb, 0.78f * eff, 0.95f, 1.75f * d);
        drawSegmentStroke(canvas, strokePaint, g2, glintLen * 0.8f, coreRgb, 0.78f * eff, 0.95f, 1.75f * d);
    }

    /** Unified Processing border renderer for all 5 AI brand &amp; Liquid Glass styles. */
    private void drawProcessingBrandBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb) {
        String style = snap.getProcessingStyle();
        String brand = RamblerWaveformSettings.resolveEffectiveBrand(style, snap.getProcessingColorValue());
        SweepGradient grad = sweepCache.getForBrandOrHarmonic(brand,
                HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]),
                HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]),
                contour.cx, contour.cy);

        boolean isPerplexity = RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR.equals(style);
        boolean isClaude = RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK.equals(style);
        boolean isGemini = RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT.equals(style);
        boolean isSiri = RamblerWaveformSettings.PROCESSING_SIRI_AURA.equals(style);

        float speedDeg = isPerplexity ? 88.0f : isClaude ? 82.0f : isGemini ? 96.0f : isSiri ? 108.0f : 74.0f;
        float pulse = isPerplexity ? 0.56f
                : isClaude ? (0.62f + 0.34f * (float) Math.sin(time * 2.4f))
                : isGemini ? (0.55f + 0.25f * (float) Math.sin(time * 2.8f))
                : isSiri ? (0.62f + 0.28f * (float) Math.sin(time * 2.6f)) : 0.55f;
        float glowMul = isSiri ? 1.12f : (!isPerplexity && !isClaude && !isGemini ? 0.80f : 1.0f);
        float alphaMul = (!isPerplexity && !isClaude && !isGemini && !isSiri) ? 0.76f : 1.0f;
        float coreStrokePx = (isPerplexity ? 1.95f : isClaude ? 2.0f : isGemini ? 2.05f : isSiri ? 2.10f : 1.65f) * d;

        shaderMatrix.setRotate((time * speedDeg) % 360.0f, contour.cx, contour.cy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);
        drawGaussianSweepContour(canvas, d, isDark, snap.getGlowIntensity() * glowMul, compactScale,
                eff * alphaMul, coreStrokePx, pulse);

        float perim = contour.perimeterLength;
        if (isPerplexity) {
            drawOpposingArcs(canvas, time * 0.64f * perim, perim * 0.24f, coreRgb, 0.86f * eff, 0.96f, 1.65f * d);
        } else if (isClaude) {
            drawOpposingArcs(canvas, time * 0.54f * perim, perim * 0.22f, coreRgb, 0.84f * eff, 0.94f, 1.60f * d);
        } else if (isGemini) {
            drawSegmentStroke(canvas, strokePaint, time * 0.62f * perim, perim * 0.24f,
                    isDark ? 0xF2F7FF : coreRgb, (isDark ? 0.80f : 0.52f) * eff, 0.92f, 1.25f * d);
        } else if (isSiri) {
            drawOpposingArcs(canvas, time * 0.58f * perim, perim * 0.22f,
                    isDark ? 0xFFF8F1 : coreRgb, (isDark ? 0.74f : 0.48f) * eff, 0.90f, 1.30f * d);
        } else {
            float arcLen = perim * 0.26f, travel = time * 0.66f * perim;
            drawSegmentStroke(canvas, strokePaint, travel, arcLen, isDark ? 0xFFFFFF : coreRgb,
                    (isDark ? 0.90f : 0.68f) * eff, 0.96f, 1.75f * d);
            drawSegmentStroke(canvas, strokePaint, travel + perim * 0.5f, arcLen * 0.82f, baseRgb,
                    (isDark ? 0.74f : 0.56f) * eff, 0.90f, 1.55f * d);
        }
    }

    // -------------------------------------------------------------------------
    // Full-Area Studio Families (Matrix, Plasma, 3D Sphere) Border Renderers
    // -------------------------------------------------------------------------

    private void drawFullAreaMatrixBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb, boolean listening) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.24f, baseRgb);
        String style = listening ? snap.getListeningStyle() : snap.getProcessingStyle();
        int stepCount = RamblerWaveformPrimitives.clampInt(
                Math.round(contour.perimeterLength / (Math.max(4.8f, snap.getDotSpacingDp() * 2.2f) * d)), 16, 48);
        float segSpan = contour.perimeterLength / stepCount;
        float blockLen = segSpan * 0.62f;
        float glowScale = snap.getGlowIntensity();
        float drive = listening ? RamblerWaveformPrimitives.clamp(0.32f + 0.72f * envelope, 0.26f, 1.18f) : 0.78f;
        float ph = listening ? phase : (time * 2.5f);
        boolean corner = RamblerWaveformSettings.LISTENING_MATRIX_CORNER.equals(style);
        boolean frameChase = RamblerWaveformSettings.LISTENING_MATRIX_FRAME.equals(style);
        boolean diamond = RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND.equals(style);
        boolean sparkle = RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE.equals(style);

        for (int i = 0; i < stepCount; i++) {
            float u = i / (float) stepCount;
            float e;
            if (corner) {
                e = 0.5f + 0.5f * (float) Math.sin(u * TAU * 2.0f - ph * 1.15f);
            } else if (frameChase) {
                e = Math.max(0.18f, (float) Math.pow(0.5f + 0.5f * (float) Math.sin(u * TAU * 3.0f - ph * 1.55f), 1.6f));
            } else if (diamond) {
                e = 0.5f + 0.5f * (float) Math.cos(u * TAU * 4.0f - ph * 1.35f);
            } else if (sparkle) {
                float h = RamblerWaveformPrimitives.positiveMod((float) Math.sin(i * 19.37f) * 4375.54f, 1.0f);
                e = 0.30f + 0.70f * (0.5f + 0.5f * (float) Math.sin(time * (3.2f + h * 3.5f) + h * TAU));
            } else {
                e = 0.5f + 0.5f * (float) Math.sin(u * TAU * 2.5f + ph * 1.25f);
            }
            float power = RamblerWaveformPrimitives.clamp(e * drive, 0.14f, 1.0f);
            float startD = i * segSpan;
            float strokeW = (1.5f + 1.45f * power * compactScale) * d;
            if (glowScale > 0.01f && power > 0.42f) {
                drawSegmentStroke(canvas, glowPaint, startD, blockLen, baseRgb,
                        (isDark ? 0.24f : 0.14f) * power * Math.min(1.6f, glowScale) * eff, 0.65f, strokeW + 2.8f * d);
            }
            int col = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp((power - 0.35f) * 1.5f, 0.0f, 1.0f));
            drawSegmentStroke(canvas, strokePaint, startD, blockLen, col, (0.36f + 0.62f * power) * eff, 1.0f, strokeW);
        }
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, contour.path, coreRgb, 0.22f * eff, 0.45f, 1.0f * d);
    }

    private void drawFullAreaPlasmaBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb, boolean listening) {
        String style = listening ? snap.getListeningStyle() : snap.getProcessingStyle();
        String colorSpec = listening ? snap.getListeningColorValue() : snap.getProcessingColorValue();
        String brand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorSpec);
        int gradBase = HexDotScopeRenderer.packRgb(
                listening ? listenBaseRgb[0] : processBaseRgb[0],
                listening ? listenBaseRgb[1] : processBaseRgb[1],
                listening ? listenBaseRgb[2] : processBaseRgb[2]);
        int gradCore = HexDotScopeRenderer.packRgb(
                listening ? listenCoreRgb[0] : processCoreRgb[0],
                listening ? listenCoreRgb[1] : processCoreRgb[1],
                listening ? listenCoreRgb[2] : processCoreRgb[2]);
        SweepGradient grad = sweepCache.getForBrandOrHarmonic(brand, gradBase, gradCore, contour.cx, contour.cy);

        float pulse = listening ? RamblerWaveformPrimitives.clamp(0.22f + 0.80f * envelope, 0.20f, 1.18f)
                : (0.60f + 0.26f * (float) Math.sin(time * 2.5f));
        float angleDeg = (time * (listening ? 54.0f : 92.0f) + phase * 14.0f) % 360.0f;
        float coreStrokePx = (1.90f + 1.05f * pulse) * d;

        shaderMatrix.setRotate(angleDeg, contour.cx, contour.cy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);
        drawGaussianSweepContour(canvas, d, isDark, snap.getGlowIntensity() * 1.10f, compactScale, eff, coreStrokePx, pulse);

        float perim = contour.perimeterLength;
        if (RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES.equals(style)) {
            float maxRippleOut = (4.2f + 2.4f * Math.min(1.0f, pulse)) * compactScale * d;
            for (int r = 0; r < 2; r++) {
                float p = RamblerWaveformPrimitives.positiveMod(time * 0.56f + r * 0.5f, 1.0f);
                float fade = RamblerWaveformPrimitives.smoothstep(0.0f, 0.16f, p) * (1.0f - RamblerWaveformPrimitives.smoothstep(0.26f, 1.0f, p));
                drawParallelStroke(canvas, strokePaint, (1.0f - (1.0f - p) * (1.0f - p)) * maxRippleOut,
                        coreRgb, fade * 0.65f * eff, 0.82f, (1.55f - 0.65f * p) * d);
            }
        } else if (RamblerWaveformSettings.LISTENING_PLASMA_FLARE.equals(style)) {
            for (int k = 0; k < 4; k++) {
                float dist = (time * 0.42f + k * 0.25f) * perim;
                contour.sample(dist, posScratch, normalScratch);
                float flareOff = (1.0f + 1.8f * pulse) * compactScale * d;
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint,
                        posScratch[0] + normalScratch[0] * flareOff, posScratch[1] + normalScratch[1] * flareOff,
                        (1.6f + 0.9f * pulse) * d, coreRgb, 0.90f * eff, 0.98f);
            }
        } else {
            drawOpposingArcs(canvas, (time * 0.34f + phase * 0.08f) * perim, perim * (0.20f + 0.08f * pulse),
                    coreRgb, (0.72f + 0.22f * pulse) * eff, 0.94f, 1.35f * d);
            drawSegmentStroke(canvas, strokePaint, time * -0.26f * perim, perim * 0.18f,
                    baseRgb, 0.68f * eff, 0.90f, 1.45f * d);
        }
    }

    private void drawFullAreaSphereBorder(
            Canvas canvas, float d, boolean isDark, RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale, float eff, int baseRgb, int coreRgb, boolean listening) {
        drawSubtleBaseTrack(canvas, d, isDark, eff * 0.22f, baseRgb);
        int beadCount = RamblerWaveformPrimitives.clampInt(
                Math.round(contour.perimeterLength / (Math.max(4.4f, snap.getDotSpacingDp() * 2.1f) * d)), 20, 56);
        float maxRadialPx = (2.8f + (listening ? 2.6f * envelope : 1.6f)) * compactScale * d;
        float glowScale = snap.getGlowIntensity();
        float spin = listening ? phase * 1.15f : time * 2.6f;

        for (int pass = 0; pass < 2; pass++) {
            boolean frontPass = pass == 1;
            for (int i = 0; i < beadCount; i++) {
                float u = i / (float) beadCount;
                float depthAngle = u * TAU * 3.0f + spin;
                float z = (float) Math.sin(depthAngle);
                if ((z >= 0.0f) != frontPass) {
                    continue;
                }
                contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
                float radial = (float) Math.cos(depthAngle) * maxRadialPx;
                float bx = posScratch[0] + normalScratch[0] * radial;
                float by = posScratch[1] + normalScratch[1] * radial;
                float depth01 = (z + 1.0f) * 0.5f;
                float dotR = (0.75f + 1.05f * depth01) * d;
                if (frontPass && glowScale > 0.01f && depth01 > 0.60f) {
                    RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, bx, by, dotR * 2.15f,
                            baseRgb, (isDark ? 0.24f : 0.14f) * Math.min(1.6f, glowScale) * eff, 0.65f);
                }
                int col = frontPass ? RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, depth01) : baseRgb;
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, bx, by, dotR,
                        col, (0.24f + 0.72f * depth01) * eff, 0.98f);
            }
        }
        drawSegmentStroke(canvas, strokePaint, time * 0.40f * contour.perimeterLength,
                contour.perimeterLength * 0.16f, coreRgb, 0.56f * eff, 0.85f, 1.15f * d);
    }
    // -------------------------------------------------------------------------
    // 280 ms Celebratory Commit Sweep
    // -------------------------------------------------------------------------

    private void drawCommitSweep(
            Canvas canvas, float d, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot snap, float progress, boolean reduceMotion) {
        float slotAlpha = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(
                snap.getProcessingStyle(), snap.getProcessingColorValue(), isDark, themeAccent, true,
                sweepBaseRgb, sweepCoreRgb, hsvScratch);
        int baseRgb = HexDotScopeRenderer.packRgb(sweepBaseRgb[0], sweepBaseRgb[1], sweepBaseRgb[2]);
        int coreRgb = HexDotScopeRenderer.packRgb(sweepCoreRgb[0], sweepCoreRgb[1], sweepCoreRgb[2]);

        float env = RamblerWaveformPrimitives.clamp(
                (0.25f + 0.75f * RamblerWaveformPrimitives.smoothstep(0.0f, 0.10f, progress))
                        * (1.0f - RamblerWaveformPrimitives.smoothstep(0.55f, 1.0f, progress)) * slotAlpha,
                0.0f, 1.0f);
        if (env <= 0.005f) {
            return;
        }
        float glowScale = Math.max(0.5f, Math.min(1.6f, snap.getGlowIntensity()));
        if (reduceMotion) {
            RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, contour.path, baseRgb, (isDark ? 0.36f : 0.24f) * env, 0.72f, 4.2f * d);
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, contour.path, coreRgb, 0.92f * env, 1.0f, 2.4f * d);
            return;
        }

        float inv = 1.0f - progress;
        float headDist = (1.0f - inv * inv * inv) * contour.perimeterLength;
        float wakeLen = Math.min(headDist, contour.perimeterLength * 0.48f);

        if (progress > 0.58f) {
            float flashEnv = (float) Math.sin(((progress - 0.58f) / 0.42f) * Math.PI);
            RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, contour.path, coreRgb,
                    (isDark ? 0.34f : 0.22f) * flashEnv * slotAlpha, 0.65f, 4.5f * d);
        }
        if (wakeLen > 0.5f && contour.extractWrappedSegment(headDist - wakeLen, wakeLen, segmentPath, posScratch)) {
            RamblerWaveformPrimitives.drawStrokePath(canvas, glowPaint, segmentPath, baseRgb, (isDark ? 0.44f : 0.28f) * env * glowScale, 0.80f, 6.4f * d);
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, segmentPath, baseRgb, 0.86f * env, 1.0f, 2.8f * d);
        }
        float leadLen = Math.min(headDist, contour.perimeterLength * 0.18f);
        if (leadLen > 0.5f) {
            drawSegmentStroke(canvas, strokePaint, headDist - leadLen, leadLen, coreRgb, 0.98f * env, 1.0f, 2.4f * d);
        }
        contour.sample(headDist, posScratch, normalScratch);
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, posScratch[0], posScratch[1], 5.6f * d, baseRgb, 0.50f * env * glowScale, 0.85f);
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, posScratch[0], posScratch[1], 2.6f * d, coreRgb, 0.98f * env, 1.0f);
    }

    // -------------------------------------------------------------------------
    // Helpers & Package-Private Test Hooks
    // -------------------------------------------------------------------------

    private void installSweep(SweepGradient grad, float angleDeg, float strokeW, float alpha, float maxAlpha) {
        shaderMatrix.setRotate(angleDeg, contour.cx, contour.cy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);
        shaderPaint.setStrokeWidth(strokeW);
        shaderPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(alpha, maxAlpha));
    }

    private void drawSubtleBaseTrack(Canvas canvas, float d, boolean isDark, float alpha, int baseRgb) {
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, contour.path, baseRgb,
                alpha * (isDark ? 1.0f : 0.85f), 0.45f, 1.1f * d);
    }

    private void drawParallelStroke(Canvas canvas, Paint paint, float offsetPx, int rgb, float alpha, float maxAlpha, float widthPx) {
        int a = RamblerWaveformPrimitives.toAlphaByte(alpha, maxAlpha);
        if (a >= 2) {
            paint.setColor((a << 24) | (rgb & 0xFFFFFF));
            paint.setStrokeWidth(widthPx);
            contour.drawParallel(canvas, offsetPx, paint, scratchRect);
        }
    }

    private void drawSegmentStroke(Canvas canvas, Paint paint, float startD, float len, int rgb, float alpha, float maxAlpha, float widthPx) {
        if (contour.extractWrappedSegment(startD, len, segmentPath, posScratch)) {
            RamblerWaveformPrimitives.drawStrokePath(canvas, paint, segmentPath, rgb, alpha, maxAlpha, widthPx);
        }
    }

    private void drawOpposingArcs(Canvas canvas, float travel, float arcLen, int rgb, float alpha, float maxAlpha, float widthPx) {
        drawSegmentStroke(canvas, strokePaint, travel, arcLen, rgb, alpha, maxAlpha, widthPx);
        drawSegmentStroke(canvas, strokePaint, travel + contour.perimeterLength * 0.5f, arcLen, rgb, alpha, maxAlpha, widthPx);
    }

    static void computeOutwardNormal(
            float px, float py, float tanX, float tanY, float centerX, float centerY, float[] outNormal) {
        RamblerWaveformPrimitives.ContourCache.computeOutwardNormal(px, py, tanX, tanY, centerX, centerY, outNormal);
    }

    private void resetSimulationBuffers() {
        Arrays.fill(eqHeight, 0.08f);
        Arrays.fill(eqVel, 0.0f);
        Arrays.fill(eqPeak, 0.10f);
        Arrays.fill(eqHold, 0.0f);
        Arrays.fill(waveHistory, 0.18f);
        waveHead = 0;
        waveShiftAccum = 0.0f;
        particlesSeeded = false;
        rngState = 0x6D2B79F5;
    }

    private void respawnParticle(int index, boolean randomInitialAge) {
        partU[index] = nextRand01();
        partRadial[index] = 0.0f;
        partSpeed[index] = 0.07f + 0.16f * nextRand01();
        partMaxAge[index] = 0.70f + 0.85f * nextRand01();
        partAge[index] = randomInitialAge ? (partMaxAge[index] * nextRand01()) : 0.0f;
        partSeed[index] = nextRand01();
    }

    private float nextRand01() {
        int x = rngState;
        x ^= x << 13;
        x ^= x >>> 17;
        x ^= x << 5;
        rngState = x;
        return (x & 0x7FFFFFFF) / (float) 0x80000000L;
    }

    private boolean isCommitSweepRunning(long nowUptimeMs) {
        if (!commitSweepActive || commitSweepStartMs < 0L) {
            return false;
        }
        long elapsed = nowUptimeMs - commitSweepStartMs;
        return elapsed >= 0L && elapsed < COMMIT_SWEEP_DURATION_MS;
    }

    private float computeAndUpdateCommitSweep(long nowUptimeMs) {
        if (!commitSweepActive || commitSweepStartMs < 0L) {
            return -1.0f;
        }
        long elapsed = nowUptimeMs - commitSweepStartMs;
        if (elapsed < 0L || elapsed >= COMMIT_SWEEP_DURATION_MS) {
            commitSweepActive = false;
            commitSweepStartMs = -1L;
            return -1.0f;
        }
        return elapsed / (float) COMMIT_SWEEP_DURATION_MS;
    }

    private static int normalizeStage(int stage) {
        return (stage == STAGE_LISTENING || stage == STAGE_PROCESSING) ? stage : STAGE_IDLE;
    }

    boolean ensureGeometryForTesting(RectF bounds, float cornerRadiusPx) {
        return bounds != null && bounds.width() > 2.0f && bounds.height() > 2.0f
                && contour.ensure(bounds, Math.max(0.0f, cornerRadiusPx));
    }

    float getPerimeterLengthForTesting() { return contour.perimeterLength; }
    boolean isCircleGeometryForTesting() { return contour.isCircle; }
    void sampleContourForTesting(float distancePx, float[] outPos, float[] outNormal) { contour.sample(distancePx, outPos, outNormal); }
    int getGeometryRebuildCountForTesting() { return contour.rebuildCount; }
    int getGradientRebuildCountForTesting() { return sweepCache.rebuildCount; }
    float getOpacityForTesting() { return opacity; }
}

package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import java.util.Arrays;

/** Zero-allocation closed-contour perimeter renderer driving Orb and Floating Toolbar borders across all 56 styles. */
public final class RamblerBorderWaveformRenderer {
    public static final int STAGE_IDLE = 0, STAGE_LISTENING = 1, STAGE_PROCESSING = 2;
    static final long COMMIT_SWEEP_DURATION_MS = 280L;

    private static final float TAU = RamblerWaveformPrimitives.TAU, FADE_IN_S = 0.14f, FADE_OUT_S = 0.18f, STAGE_CROSSFADE_S = 0.12f, MIN_VIS_OP = 0.008f;
    private static final int SPLINE_SAMPLES = 72, MAX_EQ_BARS = 56, WAVE_HISTORY = 48, MAX_PARTICLES = 44;

    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(), glowPaint = RamblerWaveformPrimitives.newRoundStrokePaint(),
            fillPaint = RamblerWaveformPrimitives.newFillPaint(), shaderPaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final RamblerWaveformPrimitives.ContourCache contour = new RamblerWaveformPrimitives.ContourCache();
    private final RamblerWaveformPrimitives.SweepGradientCache sweepCache = new RamblerWaveformPrimitives.SweepGradientCache();
    private final Path segmentPath = new Path(), wavePath = new Path();
    private final RectF scratchRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final float[] posScratch = new float[2], normalScratch = new float[2], splineX = new float[SPLINE_SAMPLES], splineY = new float[SPLINE_SAMPLES],
            listenBaseRgb = new float[3], listenCoreRgb = new float[3], processBaseRgb = new float[3], processCoreRgb = new float[3],
            frameBaseRgb = new float[3], frameCoreRgb = new float[3], sweepBaseRgb = new float[3], sweepCoreRgb = new float[3], hsvScratch = new float[3],
            eqHeight = new float[MAX_EQ_BARS], eqVel = new float[MAX_EQ_BARS], eqPeak = new float[MAX_EQ_BARS], eqHold = new float[MAX_EQ_BARS],
            waveHistory = new float[WAVE_HISTORY], partU = new float[MAX_PARTICLES], partRadial = new float[MAX_PARTICLES],
            partSpeed = new float[MAX_PARTICLES], partAge = new float[MAX_PARTICLES], partMaxAge = new float[MAX_PARTICLES], partSeed = new float[MAX_PARTICLES];
    private int waveHead, rngState = 0x6D2B79F5, lastActiveStage = STAGE_LISTENING;
    private float waveShiftAccum, time, phase, envelope, slowEnvelope, prevLevel, onsetKick, opacity, stageMix;
    private boolean particlesSeeded, lastReduceMotion, commitSweepActive;
    private long commitSweepStartMs = -1L;

    public RamblerBorderWaveformRenderer() { resetSimulationBuffers(); }
    public void reset() {
        time = phase = envelope = slowEnvelope = prevLevel = onsetKick = opacity = stageMix = 0f;
        lastActiveStage = STAGE_LISTENING; lastReduceMotion = false; commitSweepStartMs = -1L; commitSweepActive = false; resetSimulationBuffers();
    }
    public void triggerCommitSweep(long nowUptimeMs) { commitSweepStartMs = Math.max(0L, nowUptimeMs); commitSweepActive = true; }
    public boolean isAnimating(int stage, long nowUptimeMs) {
        if (isCommitSweepRunning(nowUptimeMs)) return true;
        if (lastReduceMotion) return false;
        int n = normalizeStage(stage); return n == STAGE_LISTENING || n == STAGE_PROCESSING || opacity > MIN_VIS_OP;
    }

    public boolean drawBorder(Canvas c, RectF b, float cr, float density, boolean dark, int acc,
            RamblerWaveformSettings.SettingsSnapshot settings, int stage, float dtSec, float lvl, boolean rm, long nowMs) {
        if (c == null || b == null || !RamblerWaveformPrimitives.isFinitePositive(b.width()) || !RamblerWaveformPrimitives.isFinitePositive(b.height())
                || b.width() <= 2f || b.height() <= 2f || !Float.isFinite(b.left) || !Float.isFinite(b.top)) return false;
        RamblerWaveformSettings.SettingsSnapshot snap = settings != null ? settings : RamblerWaveformSettings.defaultSnapshot();
        float d = (Float.isFinite(density) && density > 0.5f) ? density : 1f;
        if (!contour.ensure(b, Float.isFinite(cr) ? Math.max(0f, cr) : 0f)) return false;
        lastReduceMotion = rm; int norm = normalizeStage(stage);
        float rawDt = (Float.isFinite(dtSec) && dtSec > 0f) ? dtSec : 0f, dt = RamblerWaveformPrimitives.clamp(rawDt, 0f, 0.05f), fadeDt = RamblerWaveformPrimitives.clamp(rawDt, 0f, 0.5f);
        float commitP = computeAndUpdateCommitSweep(nowMs); boolean hasCommit = commitP >= 0f, active = norm == STAGE_LISTENING || norm == STAGE_PROCESSING;
        if (active) {
            boolean fresh = opacity <= 0.01f; lastActiveStage = norm; float tm = norm == STAGE_PROCESSING ? 1f : 0f;
            stageMix = (fresh || rm) ? tm : (fadeDt > 0f ? RamblerWaveformPrimitives.moveToward(stageMix, tm, fadeDt / STAGE_CROSSFADE_S) : stageMix);
            opacity = rm ? 1f : RamblerWaveformPrimitives.clamp(opacity + (fadeDt > 0f ? fadeDt : (1f / 60f)) / FADE_IN_S, 0f, 1f);
        } else opacity = rm ? 0f : RamblerWaveformPrimitives.clamp(opacity - fadeDt / FADE_OUT_S, 0f, 1f);
        if (opacity <= MIN_VIS_OP && !hasCommit) { opacity = 0f; return false; }

        float level = Float.isFinite(lvl) ? RamblerWaveformPrimitives.clamp(lvl, 0f, 1f) : 0f, resp = snap.getVoiceResponse();
        int effStage = active ? norm : lastActiveStage; float inLvl = effStage == STAGE_LISTENING ? level : 0f;
        float tEnv = RamblerWaveformPrimitives.clamp(0.10f + inLvl * 0.90f * resp, 0.08f, 1.25f), delta = Math.max(0f, inLvl - prevLevel); prevLevel = inLvl;
        if (rm) { envelope = slowEnvelope = tEnv; onsetKick = 0f; }
        else {
            envelope = RamblerWaveformPrimitives.expApproach(envelope, tEnv, tEnv > envelope ? 18f * resp : 6.5f, dt);
            slowEnvelope = RamblerWaveformPrimitives.expApproach(slowEnvelope, envelope, 5f, dt);
            onsetKick = Math.max(onsetKick * (float) Math.exp(-10f * dt), Math.min(0.45f, delta * 2.2f));
            time = RamblerWaveformPrimitives.wrapPhase(time + dt, 3600f);
            phase = RamblerWaveformPrimitives.wrapPhase(phase + dt * (2.5f + 3.8f * envelope), TAU * 64f);
        }

        boolean painted = false; float smoothAlpha = 0.35f * opacity + 0.65f * RamblerWaveformPrimitives.smoothstep(0f, 1f, opacity);
        if (opacity > MIN_VIS_OP) {
            float la = resolveSlotPalette(snap, dark, acc, false, listenBaseRgb, listenCoreRgb);
            float pa = resolveSlotPalette(snap, dark, acc, true, processBaseRgb, processCoreRgb);
            for (int i = 0; i < 3; i++) { frameBaseRgb[i] = listenBaseRgb[i] + (processBaseRgb[i] - listenBaseRgb[i]) * stageMix; frameCoreRgb[i] = listenCoreRgb[i] + (processCoreRgb[i] - listenCoreRgb[i]) * stageMix; }
            float eff = RamblerWaveformPrimitives.clamp(smoothAlpha * (la + (pa - la) * stageMix), 0f, 1f);
            if (eff > 0.0002f) {
                int baseRgb = HexDotScopeRenderer.packRgb(frameBaseRgb[0], frameBaseRgb[1], frameBaseRgb[2]), coreRgb = HexDotScopeRenderer.packRgb(frameCoreRgb[0], frameCoreRgb[1], frameCoreRgb[2]);
                float cs = RamblerWaveformPrimitives.clamp(Math.min(contour.width, contour.height) / d / 48f, 0.65f, 1f);
                if (rm) drawReducedMotionBorder(c, d, dark, snap, effStage, level, eff, baseRgb, coreRgb);
                else if (effStage == STAGE_LISTENING) drawListeningBorder(c, d, dark, snap, dt, cs, eff, baseRgb, coreRgb);
                else drawProcessingBorder(c, d, dark, snap, cs, eff, baseRgb, coreRgb);
                painted = true;
            }
        }
        if (hasCommit) { drawCommitSweep(c, d, dark, acc, snap, commitP, rm); painted = true; }
        return (!rm || hasCommit) && painted;
    }

    private float resolveSlotPalette(RamblerWaveformSettings.SettingsSnapshot snap, boolean dark, int acc, boolean proc, float[] outB, float[] outC) {
        String st = proc ? snap.getProcessingStyle() : snap.getListeningStyle(), col = proc ? snap.getProcessingColorValue() : snap.getListeningColorValue();
        if (!proc && RamblerWaveformSettings.LISTENING_STOCK.equals(st) && RamblerWaveformSettings.isHexDefault(col)) {
            int ac = acc != 0 ? acc : RamblerWaveformPrimitives.GLIF_BLUE;
            float r = Color.red(ac) / 255f, g = Color.green(ac) / 255f, b = Color.blue(ac) / 255f;
            outB[0] = r; outB[1] = g; outB[2] = b; HexDotScopeRenderer.derivePhosphorCore(r, g, b, dark, outC);
            return RamblerWaveformPrimitives.clamp(Color.alpha(ac) / 255f, 0.25f, 1f);
        }
        return RamblerWaveformPrimitives.resolveEffectiveSlotPalette(st, col, dark, acc, proc, outB, outC, hsvScratch);
    }

    private void drawReducedMotionBorder(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, int stage, float lvl, float eff, int baseRgb, int coreRgb) {
        boolean lis = stage == STAGE_LISTENING; float lift = lis ? RamblerWaveformPrimitives.clamp(lvl * snap.getVoiceResponse(), 0f, 1f) : 0f, sw = (lis ? (1.85f + 1.05f * lift) : 2f) * d;
        if (snap.getGlowIntensity() > 0.01f) drawParallelStroke(c, glowPaint, 0.5f * d, baseRgb, (dark ? 0.22f : 0.14f) * (lis ? (0.75f + 0.45f * lift) : 0.85f) * Math.min(1.5f, snap.getGlowIntensity()) * eff, 0.65f, sw + 2.6f * d);
        String st = lis ? snap.getListeningStyle() : snap.getProcessingStyle(), br = RamblerWaveformSettings.resolveEffectiveBrand(st, lis ? snap.getListeningColorValue() : snap.getProcessingColorValue());
        SweepGradient grad = null; float ga = 0.84f;
        if (RamblerWaveformSettings.isBrandStyle(st) || RamblerWaveformSettings.isPlasmaStyle(st) || br != null) { grad = sweepCache.getForBrandOrHarmonic(br, baseRgb, coreRgb, contour.cx, contour.cy); ga = 0.84f + 0.14f * lift; }
        else if (lis && RamblerWaveformSettings.LISTENING_STOCK_GRADIENT.equals(st)) { grad = sweepCache.get(RamblerWaveformPrimitives.GRAD_GLIF, 0, 0, contour.cx, contour.cy); ga = 0.78f + 0.20f * lift; }
        else if (!lis && RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER.equals(st)) grad = sweepCache.get(RamblerWaveformPrimitives.GRAD_PRISM, HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]), HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]), contour.cx, contour.cy);
        if (grad != null) { installSweep(grad, 0f, sw, ga * eff, 1f); c.drawPath(contour.path, shaderPaint); return; }
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, contour.path, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, lis ? (0.35f + 0.45f * lift) : 0.42f), (lis ? (0.70f + 0.26f * lift) : 0.78f) * eff, 1f, sw);
    }

    private void drawListeningBorder(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float dt, float cs, float eff, int baseRgb, int coreRgb) {
        String s = snap.getListeningStyle(); int fam = RamblerWaveformSettings.fullAreaFamilyOf(s);
        if (fam != 0) { dispatchFullAreaBorder(fam, c, d, dark, snap, cs, eff, baseRgb, coreRgb, true); return; }
        if (RamblerWaveformSettings.isBrandStyle(s)) { drawBrandBorder(c, d, dark, snap, cs, eff, baseRgb, coreRgb, true); return; }
        switch (s) {
            case RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE -> drawListeningHexAndroidWave(c, d, dark, snap, dt, cs, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.LISTENING_LIQUID_RIBBON -> drawListeningLiquidRibbon(c, d, dark, snap, cs, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.LISTENING_SPECTRUM_BARS -> drawListeningSpectrumBars(c, d, dark, snap, dt, cs, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.LISTENING_AURORA_WAVE -> drawListeningAuroraWave(c, d, dark, snap, cs, eff);
            case RamblerWaveformSettings.LISTENING_VOICE_FILAMENT -> drawListeningVoiceFilament(c, d, dark, snap, cs, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.LISTENING_PARTICLE_STREAM -> drawListeningParticleStream(c, d, dark, snap, dt, cs, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.LISTENING_STOCK -> drawListeningStock(c, d, dark, snap, cs, eff, baseRgb);
            case RamblerWaveformSettings.LISTENING_STOCK_GRADIENT -> drawListeningStockGradient(c, d, dark, snap, cs, eff);
            default -> drawListeningHexDotScope(c, d, dark, snap, cs, eff, baseRgb);
        }
    }

    private void drawProcessingBorder(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb) {
        String s = snap.getProcessingStyle(); int fam = RamblerWaveformSettings.fullAreaFamilyOf(s);
        if (fam != 0) { dispatchFullAreaBorder(fam, c, d, dark, snap, cs, eff, baseRgb, coreRgb, false); return; }
        if (RamblerWaveformSettings.isBrandStyle(s)) { drawBrandBorder(c, d, dark, snap, cs, eff, baseRgb, coreRgb, false); return; }
        switch (s) {
            case RamblerWaveformSettings.PROCESSING_PULSE -> drawProcessingPulse(c, d, dark, snap, cs, eff, baseRgb);
            case RamblerWaveformSettings.PROCESSING_SWEEP -> drawProcessingSweep(c, d, dark, snap, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.PROCESSING_COMET_ORBIT -> drawProcessingCometOrbit(c, d, dark, snap, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.PROCESSING_THINKING_WAVE -> drawProcessingThinkingWave(c, d, dark, snap, cs, eff, baseRgb, coreRgb);
            case RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE -> drawProcessingHarmonicRipple(c, d, dark, snap, cs, eff, coreRgb);
            case RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER -> drawProcessingPrismShimmer(c, d, dark, snap, cs, eff, coreRgb);
            default -> drawProcessingFlow(c, d, dark, snap, eff, baseRgb, coreRgb);
        }
    }

    private void dispatchFullAreaBorder(int fam, Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb, boolean lis) {
        if (fam == 1) drawFullAreaMatrixBorder(c, d, dark, snap, cs, eff, baseRgb, coreRgb, lis);
        else if (fam == 2) drawFullAreaPlasmaBorder(c, d, dark, snap, cs, eff, baseRgb, coreRgb, lis);
        else drawFullAreaSphereBorder(c, d, dark, snap, cs, eff, baseRgb, coreRgb, lis);
    }

    private void sampleHarmonicSpline(int f1, int f2, int f3, float p1, float p2, float p3, float w1, float w2, float w3, float bias, float mul) {
        for (int i = 0; i < SPLINE_SAMPLES; i++) {
            float u = i / (float) SPLINE_SAMPLES; contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
            float h = w1 * (float) Math.sin(u * TAU * f1 + p1) + (w2 != 0f ? w2 * (float) (f2 == f1 ? Math.cos(u * TAU * f2 + p2) : Math.sin(u * TAU * f2 + p2)) : 0f)
                    + (w3 != 0f ? w3 * (float) Math.cos(u * TAU * f3 + p3) : 0f);
            float disp = (bias + h) * mul; splineX[i] = posScratch[0] + normalScratch[0] * disp; splineY[i] = posScratch[1] + normalScratch[1] * disp;
        }
        RamblerWaveformPrimitives.buildClosedMidpointSpline(wavePath, splineX, splineY, SPLINE_SAMPLES);
    }

    private void drawListeningHexDotScope(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.22f, baseRgb);
        float spDp = snap.getDotSpacingDp(), spScale = spDp / RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP, maxR = 4.2f * cs * d, gs = snap.getGlowIntensity();
        int dots = RamblerWaveformPrimitives.clampInt(Math.round(contour.perimeterLength / (RamblerWaveformPrimitives.clamp(spDp * 1.95f, 4.2f, 9.6f) * d)), 16, 120);
        int cycles = Math.max(2, Math.round(contour.perimeterLength / (66f * d))), glowRgb = RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 0.5f);
        boolean iosHalo = snap.isIosHaloGlow();
        for (int i = 0; i < dots; i++) {
            float u = i / (float) dots; contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
            float px = posScratch[0], py = posScratch[1], nx = normalScratch[0], ny = normalScratch[1];
            for (int st = 0; st < 2; st++) {
                float w = st == 0 ? (0.68f * (float) Math.sin(u * TAU * cycles + phase * 1.15f) + 0.32f * (float) Math.sin(u * TAU * (cycles + 1) - phase * 0.72f))
                        : (0.68f * (float) Math.sin(u * TAU * cycles - phase * 0.92f + 1.57f) + 0.32f * (float) Math.cos(u * TAU * (cycles + 2) + phase * 0.61f));
                float power = RamblerWaveformPrimitives.clamp(0.24f + 0.76f * Math.abs(w) * (0.35f + 0.65f * envelope), 0.14f, 1f);
                float rad = (0.32f * (0.35f + 0.65f * envelope) + w * (0.25f + 0.75f * envelope)) * maxR, dx = px + nx * rad, dy = py + ny * rad, dotR = (0.85f + 0.75f * power) * d * (0.82f + 0.24f * spScale);
                if (gs > 0.01f && power > 0.30f) RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, dx, dy, dotR * (iosHalo ? 2.55f : 2.10f), glowRgb, (dark ? 0.22f : 0.13f) * (iosHalo ? 1.25f : 1f) * power * power * Math.min(1.7f, gs) * eff, 0.72f);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, dx, dy, dotR, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp(power * power * 1.05f, 0f, 0.95f)), (0.32f + 0.66f * power) * (st == 0 ? 1f : 0.78f) * eff, 1f);
            }
        }
    }

    private void drawListeningHexAndroidWave(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float dt, float cs, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.26f, baseRgb);
        waveShiftAccum += dt * (16f + 22f * envelope);
        while (waveShiftAccum >= 1f) { waveShiftAccum -= 1f; waveHead = (waveHead + 1) % WAVE_HISTORY; waveHistory[waveHead] = RamblerWaveformPrimitives.clamp(0.18f + 0.82f * envelope, 0.14f, 1f); }
        float gs = snap.getGlowIntensity(), scrollOff = time * (0.42f + 0.55f * envelope) * contour.perimeterLength;
        int pulses = contour.perimeterLength > 180f * d ? 4 : 3; float baseLen = contour.perimeterLength / (pulses * 2.15f);
        for (int p = 0; p < pulses; p++) {
            float pe = RamblerWaveformPrimitives.clamp(0.32f + 0.68f * Math.max(waveHistory[(waveHead - p * 7 + WAVE_HISTORY * 4) % WAVE_HISTORY], envelope * 0.85f), 0.22f, 1f);
            float startD = scrollOff + (p * contour.perimeterLength) / pulses, segLen = baseLen * (0.68f + 0.55f * pe), sw = (1.65f + 1.85f * pe) * d;
            drawGlowAndSegment(c, startD, segLen, baseRgb, gs > 0.01f ? (dark ? 0.28f : 0.16f) * pe * Math.min(1.6f, gs) * eff : 0f, 0.72f, sw + 3.2f * d, (0.55f + 0.42f * pe) * eff, sw);
            drawSegmentStroke(c, strokePaint, startD + (segLen - segLen * 0.46f) * 0.5f, segLen * 0.46f, coreRgb, (0.68f + 0.30f * pe) * eff, 1f, sw * 0.62f);
            contour.sample(startD + segLen * 0.5f, posScratch, normalScratch);
            float disp = (1.2f + 2.8f * pe * cs) * d * (0.55f + 0.45f * (float) Math.sin(phase * 1.6f + p * 1.9f));
            RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, posScratch[0] + normalScratch[0] * disp, posScratch[1] + normalScratch[1] * disp, (1.15f + 0.80f * pe) * d, coreRgb, 0.90f * pe * eff, 1f);
        }
    }

    private void drawListeningLiquidRibbon(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb) {
        float spN = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP) / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int baseH = Math.max(2, Math.round(contour.perimeterLength / (72f * d))) + (spN < 0.35f ? 1 : 0);
        float maxAmp = 4.6f * cs * d, gs = snap.getGlowIntensity(), lift = 0.70f + 0.30f * Math.min(1.6f, gs);
        for (int lyr = 0; lyr < 3; lyr++) {
            float lEnv = lyr == 1 ? slowEnvelope : envelope, lAmp = maxAmp * (lyr == 0 ? 1f : (lyr == 1 ? 0.74f : 0.54f)) * (0.22f + 0.78f * lEnv);
            float lp = phase * (lyr == 0 ? 1f : (lyr == 1 ? -0.78f : 1.32f)) + lyr * 1.45f;
            sampleHarmonicSpline(baseH + lyr, baseH * 2 + (lyr == 2 ? 1 : 0), 0, lp, -lp * 0.72f, 0f, 0.4464f, 0.1875f, 0f, 0.38f, lAmp);
            int rgb = lyr == 2 ? coreRgb : RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, lyr == 0 ? 0.15f : 0.50f);
            RamblerWaveformPrimitives.drawDualStroke(c, strokePaint, wavePath, baseRgb, rgb,
                    (lyr == 0 && gs > 0.01f) ? (dark ? 0.24f : 0.14f) * lift * eff : 0f, 0.68f, (5.2f + 2.2f * slowEnvelope) * d,
                    (lyr == 0 ? 0.42f : (lyr == 1 ? 0.62f : 0.92f)) * eff, (lyr == 0 ? 3.1f : (lyr == 1 ? 2.2f : 1.55f)) * d * (0.85f + 0.25f * lEnv));
        }
    }

    private void drawListeningSpectrumBars(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float dt, float cs, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.34f, baseRgb);
        float pitchDp = RamblerWaveformPrimitives.clamp(snap.getDotSpacingDp() * 2.35f, 5.2f, 10.6f), barSw = RamblerWaveformPrimitives.clamp(pitchDp * 0.40f, 1.6f, 3.2f) * d;
        int bars = RamblerWaveformPrimitives.clampInt(Math.round(contour.perimeterLength / (pitchDp * d)), 16, MAX_EQ_BARS);
        float minL = 1.4f * d, maxL = 6.2f * cs * d, off = 0.35f * d, stiff = 135f * snap.getVoiceResponse(), gs = snap.getGlowIntensity();
        for (int i = 0; i < bars; i++) {
            float u = i / (float) bars, band = 0.48f * (0.55f + 0.45f * (float) Math.sin(phase * 1.15f - u * TAU * 2f)) + 0.34f * (0.55f + 0.45f * (float) Math.cos(phase * 2.05f + u * TAU * 4f)) + 0.18f * (0.55f + 0.45f * (float) Math.sin(phase * 3.10f - u * TAU * 6f));
            eqVel[i] += ((RamblerWaveformPrimitives.clamp(0.08f + (envelope * 0.88f + onsetKick * 0.62f) * band, 0.05f, 1f) - eqHeight[i]) * stiff - eqVel[i] * 16.5f) * dt;
            float hN = eqHeight[i] = RamblerWaveformPrimitives.clamp(eqHeight[i] + eqVel[i] * dt, 0.05f, 1f), len = minL + (maxL - minL) * hN;
            if (hN >= eqPeak[i]) { eqPeak[i] = hN; eqHold[i] = 0.18f; } else if (eqHold[i] > 0f) eqHold[i] -= dt; else eqPeak[i] = Math.max(hN, eqPeak[i] - 0.90f * dt);
            contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
            float px = posScratch[0], py = posScratch[1], nx = normalScratch[0], ny = normalScratch[1], x0 = px + nx * off, y0 = py + ny * off, x1 = px + nx * (off + len), y1 = py + ny * (off + len);
            if (gs > 0.01f && hN > 0.16f) RamblerWaveformPrimitives.drawStrokeLine(c, glowPaint, x0, y0, x1, y1, baseRgb, (dark ? 0.24f : 0.14f) * hN * Math.min(1.6f, gs) * eff, 0.65f, barSw + 2.2f * d);
            RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, x0, y0, x1, y1, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp((hN - 0.25f) * 1.25f, 0f, 1f)), (0.46f + 0.52f * hN) * eff, 1f, barSw);
            if (eqPeak[i] > hN + 0.06f) { float pd = off + minL + (maxL - minL) * eqPeak[i] + 1.1f * d; RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, px + nx * pd, py + ny * pd, barSw * 0.45f, coreRgb, 0.86f * eff, 1f); }
        }
    }

    private void drawListeningAuroraWave(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff) {
        SweepGradient aurora = sweepCache.get(RamblerWaveformPrimitives.GRAD_AURORA, HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]),
                HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]), contour.cx, contour.cy);
        float gs = snap.getGlowIntensity(), lift = 0.72f + 0.28f * Math.min(1.7f, gs), a1 = (time * (38f + 54f * slowEnvelope)) % 360f, a2 = (360f - ((time * (26f + 36f * slowEnvelope) + 125f) % 360f)) % 360f;
        if (gs > 0.01f) { installSweep(aurora, a1, (5.2f + 2.8f * slowEnvelope) * d, (dark ? 0.34f : 0.22f) * lift * eff, 0.72f); contour.drawParallel(c, (0.9f + 1.1f * slowEnvelope) * cs * d, shaderPaint, scratchRect); }
        int freq = Math.max(2, Math.round(contour.perimeterLength / (90f * d)));
        sampleHarmonicSpline(freq, freq, 0, phase * 0.72f, phase * 0.72f, 0f, 0f, 0.45f, 0f, 0.55f, (1.6f + 2.6f * envelope) * cs * d);
        installSweep(aurora, a2, (2.6f + 1.4f * envelope) * d, (dark ? 0.66f : 0.52f) * eff, 0.90f); c.drawPath(wavePath, shaderPaint);
        installSweep(aurora, a1, (1.75f + 0.85f * envelope) * d, 0.92f * eff, 1f); c.drawPath(contour.path, shaderPaint);
    }

    private void drawListeningVoiceFilament(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.20f, baseRgb);
        float spN = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP) / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int freq = Math.max(3, Math.round(contour.perimeterLength / ((46f + 18f * spN) * d)));
        float maxD = 4.4f * cs * d, gs = snap.getGlowIntensity(), sb = RamblerWaveformPrimitives.clamp(envelope + onsetKick * 0.8f, 0.10f, 1.35f);
        for (int st = 0; st < 2; st++) {
            float sign = st == 0 ? 1f : -1f, sp = phase * (st == 0 ? 1.45f : -1.18f) + st * 1.9f;
            sampleHarmonicSpline(freq, freq * 2, freq * 3, sp, -sp * 1.45f, sp * 0.85f, 1f, 0.44f, 0.20f, 0f, sign * 0.62f * maxD * (0.20f + 0.80f * sb));
            RamblerWaveformPrimitives.drawDualStroke(c, strokePaint, wavePath, baseRgb, st == 0 ? coreRgb : baseRgb,
                    gs > 0.01f ? (dark ? 0.26f : 0.15f) * (st == 0 ? 1f : 0.72f) * Math.min(1.6f, gs) * eff : 0f, 0.70f, (st == 0 ? 4.4f : 3.2f) * d,
                    (st == 0 ? 0.94f : 0.66f) * eff, (st == 0 ? 1.65f : 1.25f) * d);
        }
        if (sb > 0.22f) {
            int sparks = contour.perimeterLength > 180f * d ? 6 : 4; float si = RamblerWaveformPrimitives.clamp((sb - 0.18f) * 1.15f, 0f, 1f);
            for (int s = 0; s < sparks; s++) {
                contour.sample(RamblerWaveformPrimitives.positiveMod((s / (float) sparks) + time * (0.28f + 0.18f * (s & 1)), 1f) * contour.perimeterLength, posScratch, normalScratch);
                float fl = 0.55f + 0.45f * (float) Math.sin(phase * 3.2f + s * 2.3f), off = (1.2f + 2.8f * si * fl) * cs * d;
                float sx = posScratch[0] + normalScratch[0] * off, sy = posScratch[1] + normalScratch[1] * off;
                if (gs > 0.01f) RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, sx, sy, (2.6f + 1.2f * si) * d, baseRgb, 0.32f * si * fl * Math.min(1.5f, gs) * eff, 0.72f);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, sx, sy, (1.1f + 0.65f * si) * d, coreRgb, 0.95f * si * fl * eff, 1f);
            }
        }
    }

    private void drawListeningParticleStream(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float dt, float cs, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.24f, baseRgb);
        if (!particlesSeeded) { for (int i = 0; i < MAX_PARTICLES; i++) respawnParticle(i, true); particlesSeeded = true; }
        float spN = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP) / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int active = RamblerWaveformPrimitives.clampInt(Math.round(MAX_PARTICLES - 16f * RamblerWaveformPrimitives.clamp(spN, 0f, 1f)), 22, MAX_PARTICLES);
        float baseDotR = (1.05f + 0.65f * spN) * d, maxFl = 5.4f * cs * d, speedB = 0.65f + 1.95f * envelope, gs = snap.getGlowIntensity();
        for (int i = 0; i < active; i++) {
            partAge[i] += dt * (0.75f + 0.65f * envelope);
            if (partAge[i] >= partMaxAge[i]) respawnParticle(i, false);
            else { partU[i] = RamblerWaveformPrimitives.positiveMod(partU[i] + partSpeed[i] * speedB * dt, 1f); partRadial[i] += (0.28f + 0.85f * envelope) * dt; }
            float life = RamblerWaveformPrimitives.clamp(partAge[i] / Math.max(0.15f, partMaxAge[i]), 0f, 1f);
            float alpha = RamblerWaveformPrimitives.smoothstep(0f, 0.16f, life) * (1f - RamblerWaveformPrimitives.smoothstep(0.60f, 1f, life)) * (0.45f + 0.55f * RamblerWaveformPrimitives.clamp(envelope, 0f, 1f)) * eff;
            if (alpha <= 0.01f) continue;
            float dist = partU[i] * contour.perimeterLength; contour.sample(dist, posScratch, normalScratch);
            float ro = (0.3f + RamblerWaveformPrimitives.clamp(partRadial[i], 0f, 1.1f) * (0.35f + 0.65f * envelope)) * maxFl, px = posScratch[0] + normalScratch[0] * ro, py = posScratch[1] + normalScratch[1] * ro;
            contour.sample(RamblerWaveformPrimitives.positiveMod(dist - RamblerWaveformPrimitives.clamp(partSpeed[i] * speedB * contour.perimeterLength * 0.045f, 1.6f * d, 9f * d), contour.perimeterLength), posScratch, normalScratch);
            RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, posScratch[0] + normalScratch[0] * ro * 0.85f, posScratch[1] + normalScratch[1] * ro * 0.85f, px, py, baseRgb, alpha * 0.48f, 0.75f, baseDotR * 1.05f);
            float r = baseDotR * (0.65f + 0.55f * (1f - life) + 0.30f * envelope);
            if (gs > 0.01f) RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, px, py, r * 2.25f, baseRgb, alpha * (dark ? 0.32f : 0.20f) * Math.min(1.6f, gs), 0.70f);
            RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, px, py, r, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp(1f - life * 0.6f, 0.2f, 1f)), alpha, 1f);
        }
    }

    private void drawListeningStock(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb) {
        float pulse = RamblerWaveformPrimitives.clamp(0.18f * (0.5f + 0.5f * (float) Math.sin(time * 3.1f)) + 0.82f * envelope, 0.12f, 1.15f);
        float gs = snap.getGlowIntensity(), expandPx = (0.35f + 1.35f * pulse) * cs * d, coreW = (2f + 1.45f * pulse) * d;
        if (gs > 0.01f) {
            float g = Math.min(1.8f, gs) * eff;
            drawParallelStroke(c, glowPaint, expandPx + 0.6f * d, baseRgb, (dark ? 0.18f : 0.11f) * (0.55f + 0.55f * pulse) * g, 0.58f, coreW + 4.4f * d);
            drawParallelStroke(c, glowPaint, expandPx * 0.5f, baseRgb, (dark ? 0.30f : 0.20f) * (0.60f + 0.45f * pulse) * g, 0.72f, coreW + 2f * d);
        }
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, contour.path, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp(0.25f + 0.55f * pulse, 0f, 0.90f)), (0.76f + 0.22f * pulse) * eff, 1f, coreW);
    }

    private void drawListeningStockGradient(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff) {
        SweepGradient glif = sweepCache.get(RamblerWaveformPrimitives.GRAD_GLIF, 0, 0, contour.cx, contour.cy);
        float angleDeg = (time * (78f + 110f * slowEnvelope)) % 360f, pulse = RamblerWaveformPrimitives.clamp(0.15f + 0.85f * envelope, 0.15f, 1.15f), coreW = (2.2f + 1.35f * pulse) * d;
        if (snap.getGlowIntensity() > 0.01f) { installSweep(glif, angleDeg, coreW + 3.8f * d, (dark ? 0.32f : 0.20f) * (0.60f + 0.45f * pulse) * Math.min(1.7f, snap.getGlowIntensity()) * eff, 0.75f); contour.drawParallel(c, (0.5f + pulse) * cs * d, shaderPaint, scratchRect); }
        installSweep(glif, angleDeg, coreW, (0.84f + 0.16f * pulse) * eff, 1f); c.drawPath(contour.path, shaderPaint);
    }

    private void drawGaussianSweepContour(Canvas c, float d, boolean dark, float glowScale, float cs, float eff, float coreW, float pulse) {
        if (glowScale > 0.01f) {
            float sc = (dark ? 1f : 0.62f) * (0.64f + 0.42f * pulse) * Math.min(1.75f, glowScale) * eff;
            drawGaussianPass(c, coreW + 8.6f * d, 0.085f * sc, 0.24f, (1.15f + 0.90f * pulse) * cs * d);
            drawGaussianPass(c, coreW + 5.4f * d, 0.165f * sc, 0.42f, (0.65f + 0.55f * pulse) * cs * d);
            drawGaussianPass(c, coreW + 2.8f * d, 0.340f * sc, 0.68f, (0.25f + 0.28f * pulse) * cs * d);
        }
        shaderPaint.setStrokeWidth(coreW); shaderPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte((0.86f + 0.12f * pulse) * eff, 0.98f)); c.drawPath(contour.path, shaderPaint);
    }
    private void drawGaussianPass(Canvas c, float sw, float a, float maxA, float off) { shaderPaint.setStrokeWidth(sw); shaderPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(a, maxA)); contour.drawParallel(c, off, shaderPaint, scratchRect); }

    private void installBrandOrPlasmaSweep(String style, String col, boolean lis, float angleDeg) {
        float[] brB = lis ? listenBaseRgb : processBaseRgb, brC = lis ? listenCoreRgb : processCoreRgb;
        SweepGradient grad = sweepCache.getForBrandOrHarmonic(RamblerWaveformSettings.resolveEffectiveBrand(style, col),
                HexDotScopeRenderer.packRgb(brB[0], brB[1], brB[2]), HexDotScopeRenderer.packRgb(brC[0], brC[1], brC[2]), contour.cx, contour.cy);
        shaderMatrix.setRotate(angleDeg, contour.cx, contour.cy); grad.setLocalMatrix(shaderMatrix); shaderPaint.setShader(grad);
    }

    private void drawBrandBorder(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb, boolean lis) {
        String st = lis ? snap.getListeningStyle() : snap.getProcessingStyle(), col = lis ? snap.getListeningColorValue() : snap.getProcessingColorValue();
        boolean ppx = RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR.equals(st), claude = RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(st),
                gemini = RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT.equals(st), siri = RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(st);
        float angleDeg = (lis ? (ppx ? phase * 22f : claude ? phase * 20f : gemini ? phase * 24f : siri ? time * (48f + 42f * slowEnvelope) : (time * 36f + phase * 12f))
                : (time * (ppx ? 88f : claude ? 82f : gemini ? 96f : siri ? 108f : 74f))) % 360f;
        float pulse = lis ? RamblerWaveformPrimitives.clamp((siri ? 0.22f : 0.18f) + (gemini || (!siri && !ppx && !claude) ? 0.82f : 0.80f) * envelope, siri ? 0.22f : 0.18f, (siri || gemini) ? 1.18f : ((ppx || claude) ? 1.16f : 1.14f))
                : (ppx ? 0.56f : claude ? (0.62f + 0.34f * (float) Math.sin(time * 2.4f)) : gemini ? (0.55f + 0.25f * (float) Math.sin(time * 2.8f)) : siri ? (0.62f + 0.28f * (float) Math.sin(time * 2.6f)) : 0.55f);
        float glowMul = siri ? 1.12f : (!ppx && !claude && !gemini ? (lis ? 0.78f : 0.80f) : 1f), alphaMul = (!ppx && !claude && !gemini && !siri) ? (lis ? 0.74f : 0.76f) : 1f;
        float coreW = (lis ? (ppx ? 1.85f + 1.05f * pulse : claude ? 1.90f + 1.05f * pulse : gemini ? 1.85f + 1.10f * pulse : siri ? 1.95f + 1.15f * pulse : 1.45f + 0.65f * pulse)
                : (ppx ? 1.95f : claude ? 2f : gemini ? 2.05f : siri ? 2.10f : 1.65f)) * d;
        installBrandOrPlasmaSweep(st, col, lis, angleDeg);
        drawGaussianSweepContour(c, d, dark, snap.getGlowIntensity() * glowMul, cs, eff * alphaMul, coreW, pulse);

        float perim = contour.perimeterLength;
        if (ppx) {
            if (lis) {
                float maxR = (3.6f + 2.6f * RamblerWaveformPrimitives.clamp(envelope, 0f, 1f)) * cs * d;
                for (int r = 0; r < 2; r++) {
                    float p = RamblerWaveformPrimitives.positiveMod(phase * 0.15f + r * 0.5f, 1f);
                    drawParallelStroke(c, strokePaint, (1f - (1f - p) * (1f - p)) * maxR, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 1f - p),
                            RamblerWaveformPrimitives.smoothstep(0f, 0.18f, p) * (1f - RamblerWaveformPrimitives.smoothstep(0.28f, 1f, p)) * (0.30f + 0.36f * envelope) * eff, 0.62f, (1.45f - 0.65f * p) * d);
                }
                drawOpposingArcs(c, phase * 0.14f * perim, perim * (0.16f + 0.08f * envelope), coreRgb, (0.68f + 0.24f * envelope) * eff, 0.92f, 1.15f * d);
            } else drawOpposingArcs(c, time * 0.64f * perim, perim * 0.24f, coreRgb, 0.86f * eff, 0.96f, 1.65f * d);
        } else if (claude) {
            if (lis) {
                float len = perim * (0.20f + 0.08f * envelope), a = (0.72f + 0.22f * pulse) * eff, w = (1.45f + 0.45f * pulse) * d;
                drawSegmentStroke(c, strokePaint, phase * 0.13f * perim, len, coreRgb, a, 0.94f, w);
                drawSegmentStroke(c, strokePaint, perim - RamblerWaveformPrimitives.positiveMod((phase * 0.09f + 0.5f) * perim, perim), len * 0.72f, coreRgb, a, 0.94f, w);
            } else drawOpposingArcs(c, time * 0.54f * perim, perim * 0.22f, coreRgb, 0.84f * eff, 0.94f, 1.60f * d);
        } else if (gemini) {
            drawSegmentStroke(c, strokePaint, (lis ? phase * 0.13f : time * 0.62f) * perim, perim * (lis ? (0.20f + 0.08f * pulse) : 0.24f),
                    dark ? 0xF2F7FF : coreRgb, (lis ? (dark ? 0.74f : 0.48f) * (0.72f + 0.28f * pulse) : (dark ? 0.80f : 0.52f)) * eff, lis ? 0.90f : 0.92f, (lis ? 1.10f : 1.25f) * d);
        } else if (siri) {
            drawOpposingArcs(c, (lis ? (time * 0.24f + phase * 0.06f) : time * 0.58f) * perim, perim * (lis ? (0.18f + 0.08f * pulse) : 0.22f),
                    dark ? 0xFFF8F1 : coreRgb, (lis ? (dark ? 0.66f : 0.44f) : (dark ? 0.74f : 0.48f)) * eff, lis ? 0.86f : 0.90f, (lis ? 1.15f : 1.30f) * d);
        } else {
            float arcLen = perim * (lis ? (0.22f + 0.08f * pulse) : 0.26f), travel = (lis ? (time * 0.22f + phase * 0.05f) : time * 0.66f) * perim;
            drawSegmentStroke(c, strokePaint, travel, arcLen, dark ? 0xFFFFFF : coreRgb, (lis ? (dark ? 0.88f : 0.68f) : (dark ? 0.90f : 0.68f)) * eff, 0.96f, (lis ? 1.55f + 0.55f * pulse : 1.75f) * d);
            drawSegmentStroke(c, strokePaint, travel + perim * 0.5f, arcLen * 0.82f, baseRgb, (lis ? (dark ? 0.72f : 0.56f) : (dark ? 0.74f : 0.56f)) * eff, lis ? 0.88f : 0.90f, (lis ? 1.45f + 0.45f * pulse : 1.55f) * d);
        }
    }

    private void drawProcessingFlow(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.28f, baseRgb);
        float gs = snap.getGlowIntensity(), travel = time * 0.58f * contour.perimeterLength, waveLen = contour.perimeterLength * 0.34f;
        for (int w = 0; w < 2; w++) {
            float startD = travel + (w * contour.perimeterLength) * 0.5f;
            drawGlowAndSegment(c, startD, waveLen, baseRgb, gs > 0.01f ? (dark ? 0.28f : 0.17f) * Math.min(1.6f, gs) * eff : 0f, 0.68f, 5.4f * d, 0.70f * eff, 2.4f * d);
            drawSegmentStroke(c, strokePaint, startD + waveLen * 0.45f, waveLen * 0.55f, coreRgb, 0.92f * eff, 1f, 1.9f * d);
        }
    }

    private void drawProcessingPulse(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb) {
        float breath = 0.5f + 0.5f * (float) Math.sin(time * 2.5f), gs = snap.getGlowIntensity(), exp = (0.8f + 2.4f * breath) * cs * d;
        if (gs > 0.01f) {
            float g = Math.min(1.7f, gs) * eff;
            drawParallelStroke(c, glowPaint, exp, baseRgb, (dark ? 0.22f : 0.14f) * (0.45f + 0.55f * breath) * g, 0.62f, (4.2f + 2.8f * breath) * d);
            drawParallelStroke(c, glowPaint, exp * 0.45f, baseRgb, (dark ? 0.34f : 0.22f) * (0.50f + 0.50f * breath) * g, 0.72f, (2.8f + 1.4f * breath) * d);
        }
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, contour.path, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 0.25f + 0.65f * breath), (0.55f + 0.42f * breath) * eff, 1f, (1.75f + 0.95f * breath) * d);
    }

    private void drawProcessingSweep(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.30f, baseRgb);
        float gs = snap.getGlowIntensity(), arcLen = contour.perimeterLength * 0.26f, head = time * 0.82f * contour.perimeterLength;
        drawGlowAndSegment(c, head, arcLen, baseRgb, gs > 0.01f ? (dark ? 0.34f : 0.22f) * Math.min(1.6f, gs) * eff : 0f, 0.72f, 5.8f * d, 0.76f * eff, 2.6f * d);
        drawSegmentStroke(c, strokePaint, head + (arcLen - arcLen * 0.44f) * 0.5f, arcLen * 0.44f, coreRgb, 0.96f * eff, 1f, 2.1f * d);
    }

    private void drawProcessingCometOrbit(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float eff, int baseRgb, int coreRgb) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.20f, baseRgb);
        float gs = snap.getGlowIntensity(), head = time * 0.88f * contour.perimeterLength, sl = (contour.perimeterLength * 0.42f) / 8;
        for (int s = 7; s >= 0; s--) {
            float frac = 1f - s / 8f;
            drawSegmentStroke(c, strokePaint, head - (s + 1) * sl, sl * 1.12f, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, frac * frac * 0.72f), frac * frac * 0.84f * eff, 0.92f, (0.9f + 2.1f * frac) * d);
        }
        contour.sample(head, posScratch, normalScratch);
        if (gs > 0.01f) RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, posScratch[0], posScratch[1], 5f * d, baseRgb, (dark ? 0.42f : 0.26f) * Math.min(1.6f, gs) * eff, 0.78f);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, posScratch[0], posScratch[1], 2.35f * d, coreRgb, 0.98f * eff, 1f);
    }

    private void drawProcessingThinkingWave(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb) {
        int cycles = Math.max(2, Math.round(contour.perimeterLength / (78f * d)));
        float ampPx = 3.2f * cs * d, breath = 0.62f + 0.38f * (float) Math.sin(time * 2.1f), gs = snap.getGlowIntensity();
        for (int st = 0; st < 2; st++) {
            float sign = st == 0 ? 1f : -1f, sp = time * (st == 0 ? 2.9f : -2.2f) + st * 1.3f;
            sampleHarmonicSpline(cycles, 0, 0, sp, 0f, 0f, 1f, 0f, 0f, 0f, sign * ampPx * breath);
            RamblerWaveformPrimitives.drawDualStroke(c, strokePaint, wavePath, baseRgb, st == 0 ? coreRgb : baseRgb,
                    (st == 0 && gs > 0.01f) ? (dark ? 0.24f : 0.14f) * Math.min(1.6f, gs) * eff : 0f, 0.65f, 4.4f * d, (st == 0 ? 0.90f : 0.54f) * eff, (st == 0 ? 1.85f : 1.35f) * d);
        }
        float cd = time * 0.56f * contour.perimeterLength; contour.sample(cd, posScratch, normalScratch);
        float dOff = (float) Math.sin(RamblerWaveformPrimitives.positiveMod(cd / contour.perimeterLength, 1f) * TAU * cycles + time * 2.9f) * ampPx * breath;
        float cx = posScratch[0] + normalScratch[0] * dOff, cy = posScratch[1] + normalScratch[1] * dOff;
        if (gs > 0.01f) RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx, cy, 4.4f * d, baseRgb, 0.34f * Math.min(1.6f, gs) * eff, 0.70f);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx, cy, 2f * d, coreRgb, 0.92f * eff, 1f);
    }

    private void drawProcessingHarmonicRipple(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int coreRgb) {
        float maxR = 5.8f * cs * d, sc = (dark ? 0.72f : 0.56f) * (0.72f + 0.28f * Math.min(1.6f, snap.getGlowIntensity())) * eff;
        for (int r = 0; r < 3; r++) {
            float p = RamblerWaveformPrimitives.positiveMod(time * 0.68f + r / 3f, 1f);
            drawParallelStroke(c, strokePaint, (1f - (1f - p) * (1f - p)) * maxR, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, 1f - p),
                    RamblerWaveformPrimitives.smoothstep(0f, 0.14f, p) * (1f - RamblerWaveformPrimitives.smoothstep(0.18f, 1f, p)) * sc, 0.88f, (2.1f - p) * d);
        }
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, contour.path, coreRgb, 0.84f * eff, 1f, 1.85f * d);
    }

    private void drawProcessingPrismShimmer(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int coreRgb) {
        SweepGradient prism = sweepCache.get(RamblerWaveformPrimitives.GRAD_PRISM, HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]),
                HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]), contour.cx, contour.cy);
        float angleDeg = (time * 84f) % 360f;
        if (snap.getGlowIntensity() > 0.01f) { installSweep(prism, angleDeg, 5f * d, (dark ? 0.30f : 0.18f) * Math.min(1.7f, snap.getGlowIntensity()) * eff, 0.70f); contour.drawParallel(c, 0.8f * cs * d, shaderPaint, scratchRect); }
        installSweep(prism, angleDeg, 2.35f * d, 0.92f * eff, 1f); c.drawPath(contour.path, shaderPaint);
        float glint = contour.perimeterLength * 0.12f, g2 = contour.perimeterLength - RamblerWaveformPrimitives.positiveMod((time * 0.64f + 0.37f) * contour.perimeterLength, contour.perimeterLength);
        drawSegmentStroke(c, strokePaint, time * 0.95f * contour.perimeterLength, glint, coreRgb, 0.78f * eff, 0.95f, 1.75f * d);
        drawSegmentStroke(c, strokePaint, g2, glint * 0.8f, coreRgb, 0.78f * eff, 0.95f, 1.75f * d);
    }

    private void drawFullAreaMatrixBorder(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb, boolean lis) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.24f, baseRgb);
        String style = lis ? snap.getListeningStyle() : snap.getProcessingStyle();
        int steps = RamblerWaveformPrimitives.clampInt(Math.round(contour.perimeterLength / (Math.max(4.8f, snap.getDotSpacingDp() * 2.2f) * d)), 16, 48);
        float segSpan = contour.perimeterLength / steps, blockLen = segSpan * 0.62f, gs = snap.getGlowIntensity();
        float drive = lis ? RamblerWaveformPrimitives.clamp(0.32f + 0.72f * envelope, 0.26f, 1.18f) : 0.78f, ph = lis ? phase : (time * 2.5f);
        int kind = RamblerWaveformSettings.LISTENING_MATRIX_CORNER.equals(style) ? 1 : RamblerWaveformSettings.LISTENING_MATRIX_FRAME.equals(style) ? 2
                : RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND.equals(style) ? 3 : RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE.equals(style) ? 4 : 0;
        for (int i = 0; i < steps; i++) {
            float u = i / (float) steps;
            float e = kind == 1 ? (0.5f + 0.5f * (float) Math.sin(u * TAU * 2f - ph * 1.15f))
                    : kind == 2 ? Math.max(0.18f, (float) Math.pow(0.5f + 0.5f * (float) Math.sin(u * TAU * 3f - ph * 1.55f), 1.6f))
                    : kind == 3 ? (0.5f + 0.5f * (float) Math.cos(u * TAU * 4f - ph * 1.35f))
                    : kind == 4 ? (0.30f + 0.70f * (0.5f + 0.5f * (float) Math.sin(time * (3.2f + RamblerWaveformPrimitives.positiveMod((float) Math.sin(i * 19.37f) * 4375.54f, 1f) * 3.5f) + RamblerWaveformPrimitives.positiveMod((float) Math.sin(i * 19.37f) * 4375.54f, 1f) * TAU)))
                    : (0.5f + 0.5f * (float) Math.sin(u * TAU * 2.5f + ph * 1.25f));
            float power = RamblerWaveformPrimitives.clamp(e * drive, 0.14f, 1f), startD = i * segSpan, sw = (1.5f + 1.45f * power * cs) * d;
            if (gs > 0.01f && power > 0.42f) drawSegmentStroke(c, glowPaint, startD, blockLen, baseRgb, (dark ? 0.24f : 0.14f) * power * Math.min(1.6f, gs) * eff, 0.65f, sw + 2.8f * d);
            drawSegmentStroke(c, strokePaint, startD, blockLen, RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, RamblerWaveformPrimitives.clamp((power - 0.35f) * 1.5f, 0f, 1f)), (0.36f + 0.62f * power) * eff, 1f, sw);
        }
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, contour.path, coreRgb, 0.22f * eff, 0.45f, d);
    }

    private void drawFullAreaPlasmaBorder(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb, boolean lis) {
        String st = lis ? snap.getListeningStyle() : snap.getProcessingStyle(), col = lis ? snap.getListeningColorValue() : snap.getProcessingColorValue();
        float pulse = lis ? RamblerWaveformPrimitives.clamp(0.22f + 0.80f * envelope, 0.20f, 1.18f) : (0.60f + 0.26f * (float) Math.sin(time * 2.5f));
        installBrandOrPlasmaSweep(st, col, lis, (time * (lis ? 54f : 92f) + phase * 14f) % 360f);
        drawGaussianSweepContour(c, d, dark, snap.getGlowIntensity() * 1.10f, cs, eff, (1.90f + 1.05f * pulse) * d, pulse);
        float perim = contour.perimeterLength;
        if (RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES.equals(st)) {
            float maxOut = (4.2f + 2.4f * Math.min(1f, pulse)) * cs * d;
            for (int r = 0; r < 2; r++) {
                float p = RamblerWaveformPrimitives.positiveMod(time * 0.56f + r * 0.5f, 1f);
                drawParallelStroke(c, strokePaint, (1f - (1f - p) * (1f - p)) * maxOut, coreRgb, RamblerWaveformPrimitives.smoothstep(0f, 0.16f, p) * (1f - RamblerWaveformPrimitives.smoothstep(0.26f, 1f, p)) * 0.65f * eff, 0.82f, (1.55f - 0.65f * p) * d);
            }
        } else if (RamblerWaveformSettings.LISTENING_PLASMA_FLARE.equals(st)) {
            float off = (1f + 1.8f * pulse) * cs * d;
            for (int k = 0; k < 4; k++) { contour.sample((time * 0.42f + k * 0.25f) * perim, posScratch, normalScratch); RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, posScratch[0] + normalScratch[0] * off, posScratch[1] + normalScratch[1] * off, (1.6f + 0.9f * pulse) * d, coreRgb, 0.90f * eff, 0.98f); }
        } else {
            drawOpposingArcs(c, (time * 0.34f + phase * 0.08f) * perim, perim * (0.20f + 0.08f * pulse), coreRgb, (0.72f + 0.22f * pulse) * eff, 0.94f, 1.35f * d);
            drawSegmentStroke(c, strokePaint, time * -0.26f * perim, perim * 0.18f, baseRgb, 0.68f * eff, 0.90f, 1.45f * d);
        }
    }

    private void drawFullAreaSphereBorder(Canvas c, float d, boolean dark, RamblerWaveformSettings.SettingsSnapshot snap, float cs, float eff, int baseRgb, int coreRgb, boolean lis) {
        drawSubtleBaseTrack(c, d, dark, eff * 0.22f, baseRgb);
        int beads = RamblerWaveformPrimitives.clampInt(Math.round(contour.perimeterLength / (Math.max(4.4f, snap.getDotSpacingDp() * 2.1f) * d)), 20, 56);
        float maxRad = (2.8f + (lis ? 2.6f * envelope : 1.6f)) * cs * d, gs = snap.getGlowIntensity(), spin = lis ? phase * 1.15f : time * 2.6f;
        for (int pass = 0; pass < 2; pass++) {
            boolean front = pass == 1;
            for (int i = 0; i < beads; i++) {
                float u = i / (float) beads, da = u * TAU * 3f + spin, z = (float) Math.sin(da); if ((z >= 0f) != front) continue;
                contour.sample(u * contour.perimeterLength, posScratch, normalScratch);
                float rad = (float) Math.cos(da) * maxRad, bx = posScratch[0] + normalScratch[0] * rad, by = posScratch[1] + normalScratch[1] * rad, d01 = (z + 1f) * 0.5f, dr = (0.75f + 1.05f * d01) * d;
                if (front && gs > 0.01f && d01 > 0.60f) RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, bx, by, dr * 2.15f, baseRgb, (dark ? 0.24f : 0.14f) * Math.min(1.6f, gs) * eff, 0.65f);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, bx, by, dr, front ? RamblerWaveformPrimitives.lerpRgb(frameBaseRgb, frameCoreRgb, d01) : baseRgb, (0.24f + 0.72f * d01) * eff, 0.98f);
            }
        }
        drawSegmentStroke(c, strokePaint, time * 0.40f * contour.perimeterLength, contour.perimeterLength * 0.16f, coreRgb, 0.56f * eff, 0.85f, 1.15f * d);
    }

    private void drawCommitSweep(Canvas c, float d, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot snap, float progress, boolean rm) {
        float slotA = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(snap.getProcessingStyle(), snap.getProcessingColorValue(), dark, acc, true, sweepBaseRgb, sweepCoreRgb, hsvScratch);
        int baseRgb = HexDotScopeRenderer.packRgb(sweepBaseRgb[0], sweepBaseRgb[1], sweepBaseRgb[2]), coreRgb = HexDotScopeRenderer.packRgb(sweepCoreRgb[0], sweepCoreRgb[1], sweepCoreRgb[2]);
        float env = RamblerWaveformPrimitives.clamp((0.25f + 0.75f * RamblerWaveformPrimitives.smoothstep(0f, 0.10f, progress)) * (1f - RamblerWaveformPrimitives.smoothstep(0.55f, 1f, progress)) * slotA, 0f, 1f);
        if (env <= 0.005f) return;
        float gs = Math.max(0.5f, Math.min(1.6f, snap.getGlowIntensity()));
        if (rm) { RamblerWaveformPrimitives.drawDualStroke(c, strokePaint, contour.path, baseRgb, coreRgb, (dark ? 0.36f : 0.24f) * env, 0.72f, 4.2f * d, 0.92f * env, 2.4f * d); return; }
        float inv = 1f - progress, head = (1f - inv * inv * inv) * contour.perimeterLength, wake = Math.min(head, contour.perimeterLength * 0.48f), lead = Math.min(head, contour.perimeterLength * 0.18f);
        if (progress > 0.58f) RamblerWaveformPrimitives.drawStrokePath(c, glowPaint, contour.path, coreRgb, (dark ? 0.34f : 0.22f) * (float) Math.sin(((progress - 0.58f) / 0.42f) * Math.PI) * slotA, 0.65f, 4.5f * d);
        drawGlowAndSegment(c, head - wake, wake, baseRgb, (dark ? 0.44f : 0.28f) * env * gs, 0.80f, 6.4f * d, 0.86f * env, 2.8f * d);
        if (lead > 0.5f) drawSegmentStroke(c, strokePaint, head - lead, lead, coreRgb, 0.98f * env, 1f, 2.4f * d);
        contour.sample(head, posScratch, normalScratch);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, posScratch[0], posScratch[1], 5.6f * d, baseRgb, 0.50f * env * gs, 0.85f);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, posScratch[0], posScratch[1], 2.6f * d, coreRgb, 0.98f * env, 1f);
    }

    private void installSweep(SweepGradient grad, float angleDeg, float sw, float a, float maxA) {
        shaderMatrix.setRotate(angleDeg, contour.cx, contour.cy); grad.setLocalMatrix(shaderMatrix); shaderPaint.setShader(grad);
        shaderPaint.setStrokeWidth(sw); shaderPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(a, maxA));
    }
    private void drawSubtleBaseTrack(Canvas c, float d, boolean dark, float a, int baseRgb) { RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, contour.path, baseRgb, a * (dark ? 1f : 0.85f), 0.45f, 1.1f * d); }
    private void drawParallelStroke(Canvas c, Paint p, float offPx, int rgb, float a, float maxA, float wPx) { int ab = RamblerWaveformPrimitives.toAlphaByte(a, maxA); if (ab >= 2) { p.setColor((ab << 24) | (rgb & 0xFFFFFF)); p.setStrokeWidth(wPx); contour.drawParallel(c, offPx, p, scratchRect); } }
    private void drawSegmentStroke(Canvas c, Paint p, float startD, float len, int rgb, float a, float maxA, float wPx) { if (len > 0.5f && contour.extractWrappedSegment(startD, len, segmentPath, posScratch)) RamblerWaveformPrimitives.drawStrokePath(c, p, segmentPath, rgb, a, maxA, wPx); }
    private void drawGlowAndSegment(Canvas c, float startD, float len, int rgb, float ga, float gMax, float gw, float sa, float sw) {
        if (len > 0.5f && contour.extractWrappedSegment(startD, len, segmentPath, posScratch)) {
            if (ga > 0.005f) RamblerWaveformPrimitives.drawStrokePath(c, glowPaint, segmentPath, rgb, ga, gMax, gw);
            RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, segmentPath, rgb, sa, 1f, sw);
        }
    }
    private void drawOpposingArcs(Canvas c, float travel, float arcLen, int rgb, float a, float maxA, float wPx) {
        drawSegmentStroke(c, strokePaint, travel, arcLen, rgb, a, maxA, wPx);
        drawSegmentStroke(c, strokePaint, travel + contour.perimeterLength * 0.5f, arcLen, rgb, a, maxA, wPx);
    }

    static void computeOutwardNormal(float px, float py, float tanX, float tanY, float cx, float cy, float[] out) { RamblerWaveformPrimitives.ContourCache.computeOutwardNormal(px, py, tanX, tanY, cx, cy, out); }
    private void resetSimulationBuffers() { Arrays.fill(eqHeight, 0.08f); Arrays.fill(eqVel, 0f); Arrays.fill(eqPeak, 0.10f); Arrays.fill(eqHold, 0f); Arrays.fill(waveHistory, 0.18f); waveHead = 0; waveShiftAccum = 0f; particlesSeeded = false; rngState = 0x6D2B79F5; }
    private void respawnParticle(int i, boolean rnd) { partU[i] = nextRand01(); partRadial[i] = 0f; partSpeed[i] = 0.07f + 0.16f * nextRand01(); partMaxAge[i] = 0.70f + 0.85f * nextRand01(); partAge[i] = rnd ? (partMaxAge[i] * nextRand01()) : 0f; partSeed[i] = nextRand01(); }
    private float nextRand01() { int x = rngState; x ^= x << 13; x ^= x >>> 17; x ^= x << 5; rngState = x; return (x & 0x7FFFFFFF) / (float) 0x80000000L; }
    private boolean isCommitSweepRunning(long nowMs) { long e = nowMs - commitSweepStartMs; return commitSweepActive && commitSweepStartMs >= 0L && e >= 0L && e < COMMIT_SWEEP_DURATION_MS; }
    private float computeAndUpdateCommitSweep(long nowMs) { if (!commitSweepActive || commitSweepStartMs < 0L) return -1f; long e = nowMs - commitSweepStartMs; if (e < 0L || e >= COMMIT_SWEEP_DURATION_MS) { commitSweepActive = false; commitSweepStartMs = -1L; return -1f; } return e / (float) COMMIT_SWEEP_DURATION_MS; }
    private static int normalizeStage(int s) { return (s == STAGE_LISTENING || s == STAGE_PROCESSING) ? s : STAGE_IDLE; }
    boolean ensureGeometryForTesting(RectF b, float r) { return b != null && b.width() > 2f && b.height() > 2f && contour.ensure(b, Math.max(0f, r)); }
    float getPerimeterLengthForTesting() { return contour.perimeterLength; }
    boolean isCircleGeometryForTesting() { return contour.isCircle; }
    void sampleContourForTesting(float d, float[] outP, float[] outN) { contour.sample(d, outP, outN); }
    int getGeometryRebuildCountForTesting() { return contour.rebuildCount; }
    int getGradientRebuildCountForTesting() { return sweepCache.rebuildCount; }
    float getOpacityForTesting() { return opacity; }
}

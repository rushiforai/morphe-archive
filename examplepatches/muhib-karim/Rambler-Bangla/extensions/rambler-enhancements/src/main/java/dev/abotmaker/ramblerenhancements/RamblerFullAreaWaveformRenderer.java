package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for Rambler Bangla's 15 Full-Area Studio
 * animations across the Keyboard Dictation Bar, Floating Voice Toolbar Pill, Circular Voice Orb,
 * and the 3x5 Live Visual Selector Grid:
 * <ul>
 *   <li>Row 1 — LED Pixel Matrix Grid (wave, corner rise, perimeter frame, diamond cross, sparkle)</li>
 *   <li>Row 2 — Luminous Plasma / Nebula Fields (filament, ripples, halo, vortex, flare burst)</li>
 *   <li>Row 3 — 3D Dotted Particle Spheres &amp; Orbits (fibonacci, morph, meridian, swarm, gyro)</li>
 * </ul>
 */
final class RamblerFullAreaWaveformRenderer {
    private static final float TAU = RamblerWaveformPrimitives.TAU;
    private static final float PI = RamblerWaveformPrimitives.PI;

    private static final int MATRIX_THUMB_N = 5;
    private static final int PLASMA_POINTS = 48;
    private static final int FLARE_RAYS = 14;
    private static final int FIB_COUNT = 112;
    private static final int MERIDIAN_COUNT = 120;
    private static final int SWARM_COUNT = 120;
    private static final int GYRO_RING_POINTS = 44;
    private static final int GYRO_AXIS_POINTS = 28;
    private static final int MAX_3D_POINTS = 144;

    private static final float REDUCE_MOTION_TIME = 1.35f;
    private static final float REDUCE_MOTION_PHASE = 2.10f;

    // Precomputed unit Fibonacci sphere coordinates (0 runtime allocations).
    private static final float[] FIB_X = new float[FIB_COUNT];
    private static final float[] FIB_Y = new float[FIB_COUNT];
    private static final float[] FIB_Z = new float[FIB_COUNT];
    private static final float[] MORPH_THETA = new float[FIB_COUNT];
    private static final float[] MORPH_PHI = new float[FIB_COUNT];

    // Precomputed Meridian sphere points (6 longitude rings x 14 + 3 latitude rings x 8).
    private static final float[] MER_X = new float[MERIDIAN_COUNT];
    private static final float[] MER_Y = new float[MERIDIAN_COUNT];
    private static final float[] MER_Z = new float[MERIDIAN_COUNT];

    // Precomputed deterministic particle swarm seeds (110 particles).
    private static final float[] SWARM_R = new float[SWARM_COUNT];
    private static final float[] SWARM_THETA = new float[SWARM_COUNT];
    private static final float[] SWARM_PHI = new float[SWARM_COUNT];
    private static final float[] SWARM_SIZE = new float[SWARM_COUNT];

    static {
        final float goldenAngle = 2.3999632f;
        for (int i = 0; i < FIB_COUNT; i++) {
            float y = 1.0f - (2.0f * (i + 0.5f)) / FIB_COUNT;
            float r = (float) Math.sqrt(Math.max(0.0f, 1.0f - y * y));
            float theta = goldenAngle * i;
            FIB_X[i] = (float) Math.cos(theta) * r;
            FIB_Y[i] = y;
            FIB_Z[i] = (float) Math.sin(theta) * r;
            MORPH_THETA[i] = theta;
            MORPH_PHI[i] = (float) Math.acos(RamblerWaveformPrimitives.clamp(y, -1.0f, 1.0f));
        }

        // Precomputed Meridian sphere points (6 longitude rings x 16 + 3 latitude rings x 8 = 120).
        int idx = 0;
        for (int ring = 0; ring < 6; ring++) {
            float lon = ring * (PI / 6.0f);
            float cosLon = (float) Math.cos(lon);
            float sinLon = (float) Math.sin(lon);
            for (int p = 0; p < 16; p++) {
                float lat = (p / 16.0f) * TAU;
                float cosLat = (float) Math.cos(lat);
                MER_X[idx] = cosLat * cosLon;
                MER_Y[idx] = (float) Math.sin(lat);
                MER_Z[idx] = cosLat * sinLon;
                idx++;
            }
        }
        float[] latRadii = {-0.52f, 0.0f, 0.52f};
        for (float yLat : latRadii) {
            float ringR = (float) Math.sqrt(Math.max(0.0f, 1.0f - yLat * yLat));
            for (int p = 0; p < 8; p++) {
                float a = (p / 8.0f) * TAU;
                MER_X[idx] = (float) Math.cos(a) * ringR;
                MER_Y[idx] = yLat;
                MER_Z[idx] = (float) Math.sin(a) * ringR;
                idx++;
            }
        }

        int rng = 0x517CC1B7;
        for (int i = 0; i < SWARM_COUNT; i++) {
            rng ^= (rng << 13);
            rng ^= (rng >>> 17);
            rng ^= (rng << 5);
            float r1 = ((rng >>> 1) & 0xFFFF) / 65535.0f;
            rng ^= (rng << 13);
            rng ^= (rng >>> 17);
            rng ^= (rng << 5);
            float r2 = ((rng >>> 1) & 0xFFFF) / 65535.0f;
            rng ^= (rng << 13);
            rng ^= (rng >>> 17);
            rng ^= (rng << 5);
            float r3 = ((rng >>> 1) & 0xFFFF) / 65535.0f;
            rng ^= (rng << 13);
            rng ^= (rng >>> 17);
            rng ^= (rng << 5);
            float r4 = ((rng >>> 1) & 0xFFFF) / 65535.0f;
            SWARM_R[i] = 0.28f + 0.72f * (float) Math.sqrt(r1);
            SWARM_THETA[i] = r2 * TAU;
            SWARM_PHI[i] = (r3 - 0.5f) * PI * 0.92f;
            SWARM_SIZE[i] = 0.55f + 1.05f * r4;
        }
    }

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
    private final RamblerWaveformPrimitives.BeamLinearCache beamCache = new RamblerWaveformPrimitives.BeamLinearCache(0x48, 0xCC);
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint glowPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint shaderFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path wavePath = new Path();
    private final Path auxPath = new Path();
    private final Path clipPath = new Path();
    private final RectF scratchRect = new RectF();
    private final RectF tileRect = new RectF();
    private final Rect thumbRect = new Rect();
    private final Matrix shaderMatrix = new Matrix();
    private final int[] chord5 = new int[5];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];

    private final float[] projX = new float[MAX_3D_POINTS];
    private final float[] projY = new float[MAX_3D_POINTS];
    private final float[] projZ = new float[MAX_3D_POINTS];
    private final float[] projR = new float[MAX_3D_POINTS];
    private final float[] projAlpha = new float[MAX_3D_POINTS];

    private float time;
    private float phase;
    private float envelope = 0.16f;
    private float slowEnvelope = 0.16f;

    void reset() {
        time = 0.0f;
        phase = 0.0f;
        envelope = 0.16f;
        slowEnvelope = 0.16f;
    }

    boolean drawListening(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        return drawBarInternal(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, false, dtSeconds, level01, externalOpacity, reduceMotion);
    }

    boolean drawProcessing(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds, float externalOpacity, boolean reduceMotion) {
        return drawBarInternal(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, true, dtSeconds, 0.0f, externalOpacity, reduceMotion);
    }

    private boolean drawBarInternal(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            boolean isProcessing, float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, externalOpacity, isProcessing, true)) {
            return false;
        }
        String style = isProcessing ? settings.getProcessingStyle() : settings.getListeningStyle();
        String colorSpec = isProcessing ? settings.getProcessingColorValue() : settings.getListeningColorValue();
        int family = RamblerWaveformSettings.fullAreaFamilyOf(style);
        if (family == 0) {
            return false;
        }

        float targetEnv = isProcessing ? 0.56f
                : RamblerWaveformPrimitives.clamp(0.18f + frame.level * 0.92f * frame.response, 0.14f, 1.24f);
        if (reduceMotion) {
            envelope = targetEnv;
            slowEnvelope = targetEnv;
        } else {
            float rate = targetEnv > envelope ? (15.0f * frame.response) : 5.2f;
            envelope += (targetEnv - envelope) * (1.0f - (float) Math.exp(-rate * frame.dt));
            slowEnvelope += (envelope - slowEnvelope) * (1.0f - (float) Math.exp(-3.4f * frame.dt));
            time = RamblerWaveformPrimitives.wrapPhase(time + frame.dt, 3600.0f);
            phase = RamblerWaveformPrimitives.wrapPhase(
                    phase + frame.dt * (isProcessing ? 2.40f : (1.85f + 3.45f * envelope)), TAU * 64.0f);
        }

        RamblerWaveformPrimitives.resolveFullAreaChord5(
                family, colorSpec, isDark, frame.baseColor, frame.coreColor, chord5, hsvScratch);

        float t = reduceMotion ? REDUCE_MOTION_TIME : time;
        float ph = reduceMotion ? REDUCE_MOTION_PHASE : phase;
        float env = envelope;

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, env,
                isProcessing ? 0.0f : 1.0f, isProcessing ? 1.0f : 0.0f, 0.78f);
        try {
            if (family == 1) {
                drawMatrixRect(canvas, bounds.left, bounds.top, frame.widthPx, frame.heightPx,
                        frame.density, isDark, isProcessing, style, t, ph, env, frame.glowScale,
                        frame.effectiveOpacity, reduceMotion, false);
            } else if (family == 2) {
                drawPlasmaRect(canvas, bounds.left, bounds.top, frame.widthPx, frame.heightPx,
                        frame.density, isDark, isProcessing, style, t, ph, env, frame.glowScale,
                        frame.effectiveOpacity, reduceMotion, false);
            } else {
                drawSphereRect(canvas, bounds.left, bounds.top, frame.widthPx, frame.heightPx,
                        frame.density, isDark, isProcessing, style, t, ph, env, frame.glowScale,
                        frame.effectiveOpacity, reduceMotion, false);
            }
        } finally {
            frame.endClip(canvas);
        }
        return true;
    }

    boolean drawToolbarSurface(
            Canvas canvas, RectF pillContour, float cornerRadiusPx, float density,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot snap,
            int voiceStage, float dtSeconds, float level01, boolean reduceMotion) {
        if (canvas == null || pillContour == null || snap == null || !snap.isFullBarGlowEnabled()) {
            return false;
        }
        float w = pillContour.width();
        float h = pillContour.height();
        if (!RamblerWaveformPrimitives.isFinitePositive(w) || !RamblerWaveformPrimitives.isFinitePositive(h)
                || w <= 8.0f || h <= 8.0f
                || !Float.isFinite(pillContour.left) || !Float.isFinite(pillContour.top)) {
            return false;
        }
        boolean isProcessing = voiceStage == RamblerBorderWaveformRenderer.STAGE_PROCESSING;
        if (!isProcessing && voiceStage != RamblerBorderWaveformRenderer.STAGE_LISTENING) {
            return false;
        }
        String style = isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle();
        int family = RamblerWaveformSettings.fullAreaFamilyOf(style);
        if (family == 0) {
            return false;
        }
        String colorSpec = isProcessing ? snap.getProcessingColorValue() : snap.getListeningColorValue();
        float slotAlpha = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(
                style, colorSpec, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
        RamblerWaveformPrimitives.resolveFullAreaChord5(
                family, colorSpec, isDark, baseColor, coreColor, chord5, hsvScratch);

        advanceClock(snap, isProcessing, dtSeconds, level01, reduceMotion);
        float safeD = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
        float t = reduceMotion ? REDUCE_MOTION_TIME : time;
        float ph = reduceMotion ? REDUCE_MOTION_PHASE : phase;
        float eff = (isDark ? 0.68f : 0.56f) * slotAlpha;
        float r = Math.min(Math.max(0.0f, cornerRadiusPx), Math.min(w, h) * 0.5f);

        int save = canvas.save();
        clipPath.rewind();
        clipPath.addRoundRect(pillContour, r, r, Path.Direction.CW);
        canvas.clipPath(clipPath);
        try {
            if (family == 1) {
                drawMatrixRect(canvas, pillContour.left, pillContour.top, w, h, safeD, isDark, isProcessing,
                        style, t, ph, envelope, snap.getGlowIntensity(), eff, reduceMotion, false);
            } else if (family == 2) {
                drawPlasmaRect(canvas, pillContour.left, pillContour.top, w, h, safeD, isDark, isProcessing,
                        style, t, ph, envelope, snap.getGlowIntensity(), eff, reduceMotion, false);
            } else {
                drawSphereRect(canvas, pillContour.left, pillContour.top, w, h, safeD, isDark, isProcessing,
                        style, t, ph, envelope, snap.getGlowIntensity(), eff, reduceMotion, false);
            }
        } finally {
            canvas.restoreToCount(save);
        }
        return true;
    }

    boolean drawOrbCenterpiece(
            Canvas canvas, RectF orbContour, float density, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot snap, int voiceStage,
            float dtSeconds, float level01, boolean reduceMotion) {
        if (canvas == null || orbContour == null || snap == null) {
            return false;
        }
        float w = orbContour.width();
        float h = orbContour.height();
        if (!RamblerWaveformPrimitives.isFinitePositive(w) || !RamblerWaveformPrimitives.isFinitePositive(h)
                || w <= 4.0f || h <= 4.0f
                || !Float.isFinite(orbContour.left) || !Float.isFinite(orbContour.top)) {
            return false;
        }
        boolean isProcessing = voiceStage == RamblerBorderWaveformRenderer.STAGE_PROCESSING;
        if (!isProcessing && voiceStage != RamblerBorderWaveformRenderer.STAGE_LISTENING) {
            return false;
        }
        String style = isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle();
        int family = RamblerWaveformSettings.fullAreaFamilyOf(style);
        if (family == 0) {
            return false;
        }
        String colorSpec = isProcessing ? snap.getProcessingColorValue() : snap.getListeningColorValue();
        float slotAlpha = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(
                style, colorSpec, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
        RamblerWaveformPrimitives.resolveFullAreaChord5(
                family, colorSpec, isDark, baseColor, coreColor, chord5, hsvScratch);

        advanceClock(snap, isProcessing, dtSeconds, level01, reduceMotion);
        float safeD = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
        float t = reduceMotion ? REDUCE_MOTION_TIME : time;
        float ph = reduceMotion ? REDUCE_MOTION_PHASE : phase;
        float cx = orbContour.centerX();
        float cy = orbContour.centerY();
        float orbR = Math.min(w, h) * 0.5f;
        float emblemCy = cy - w * 0.06f;
        float emblemHalf = w * 0.36f;

        int save = canvas.save();
        clipPath.rewind();
        clipPath.addCircle(cx, cy, orbR, Path.Direction.CW);
        canvas.clipPath(clipPath);
        try {
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy,
                    orbR * 1.05f, orbR * 1.05f, chord5[2] & 0xFFFFFF,
                    (isDark ? 0.32f : 0.20f) * (0.76f + 0.28f * slowEnvelope) * slotAlpha);
            if (family == 1) {
                drawMatrixRect(canvas, cx - emblemHalf, emblemCy - emblemHalf,
                        emblemHalf * 2.0f, emblemHalf * 2.0f, safeD, isDark, isProcessing,
                        style, t, ph, envelope, snap.getGlowIntensity(), slotAlpha, reduceMotion, true);
            } else if (family == 2) {
                drawPlasmaRect(canvas, cx - emblemHalf, emblemCy - emblemHalf,
                        emblemHalf * 2.0f, emblemHalf * 2.0f, safeD, isDark, isProcessing,
                        style, t, ph, envelope, snap.getGlowIntensity(), slotAlpha, reduceMotion, true);
            } else {
                drawSphereRect(canvas, cx - emblemHalf, emblemCy - emblemHalf,
                        emblemHalf * 2.0f, emblemHalf * 2.0f, safeD, isDark, isProcessing,
                        style, t, ph, envelope, snap.getGlowIntensity(), slotAlpha, reduceMotion, true);
            }
        } finally {
            canvas.restoreToCount(save);
        }
        return true;
    }

    void drawSquareThumbnail(
            Canvas canvas, RectF boxRect, float density, boolean isDark, int themeAccent,
            String style, String colorSpec, float demoTime, float demoLevel,
            boolean isProcessing, boolean reduceMotion) {
        if (canvas == null || boxRect == null || boxRect.width() <= 4.0f || boxRect.height() <= 4.0f) {
            return;
        }
        int family = RamblerWaveformSettings.fullAreaFamilyOf(style);
        if (family == 0) {
            return;
        }
        float slotAlpha = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(
                style, colorSpec, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
        RamblerWaveformPrimitives.resolveFullAreaChord5(
                family, colorSpec, isDark, baseColor, coreColor, chord5, hsvScratch);

        float safeD = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
        float t = reduceMotion ? REDUCE_MOTION_TIME : demoTime;
        float env = isProcessing ? 0.56f : RamblerWaveformPrimitives.clamp(0.24f + 0.76f * demoLevel, 0.16f, 1.12f);
        float ph = reduceMotion ? REDUCE_MOTION_PHASE : (demoTime * (isProcessing ? 2.40f : 3.20f));

        if (family == 1) {
            drawMatrixRect(canvas, boxRect.left, boxRect.top, boxRect.width(), boxRect.height(),
                    safeD, isDark, isProcessing, style, t, ph, env, 1.0f, slotAlpha, reduceMotion, true);
        } else if (family == 2) {
            drawPlasmaRect(canvas, boxRect.left, boxRect.top, boxRect.width(), boxRect.height(),
                    safeD, isDark, isProcessing, style, t, ph, env, 1.0f, slotAlpha, reduceMotion, true);
        } else {
            drawSphereRect(canvas, boxRect.left, boxRect.top, boxRect.width(), boxRect.height(),
                    safeD, isDark, isProcessing, style, t, ph, env, 1.0f, slotAlpha, reduceMotion, true);
        }
    }

    private void advanceClock(
            RamblerWaveformSettings.SettingsSnapshot snap, boolean isProcessing,
            float dtSeconds, float level01, boolean reduceMotion) {
        float dt = RamblerWaveformPrimitives.clamp(
                (Float.isFinite(dtSeconds) && dtSeconds > 0.0f) ? dtSeconds : 0.0f, 0.0f, 0.05f);
        float level = isProcessing ? 0.0f
                : RamblerWaveformPrimitives.clamp(Float.isFinite(level01) ? level01 : 0.0f, 0.0f, 1.0f);
        float response = snap.getVoiceResponse();
        float targetEnv = isProcessing ? 0.56f
                : RamblerWaveformPrimitives.clamp(0.18f + level * 0.92f * response, 0.14f, 1.24f);
        if (reduceMotion) {
            envelope = targetEnv;
            slowEnvelope = targetEnv;
        } else {
            envelope += (targetEnv - envelope)
                    * (1.0f - (float) Math.exp(-(targetEnv > envelope ? 15.0f * response : 5.2f) * dt));
            slowEnvelope += (envelope - slowEnvelope) * (1.0f - (float) Math.exp(-3.4f * dt));
            time = RamblerWaveformPrimitives.wrapPhase(time + dt, 3600.0f);
            phase = RamblerWaveformPrimitives.wrapPhase(
                    phase + dt * (isProcessing ? 2.40f : (1.85f + 3.45f * envelope)), TAU * 64.0f);
        }
    }

    // =========================================================================
    // FAMILY 1 — 5x5 / Panoramic LED Pixel Matrix Grid
    // =========================================================================

    private void drawMatrixRect(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, String style,
            float t, float ph, float env, float glowScale, float eff, boolean reduceMotion,
            boolean squareEmblem) {
        int rows;
        int cols;
        float pitch;
        float startX;
        float startY;
        if (squareEmblem) {
            rows = MATRIX_THUMB_N;
            cols = MATRIX_THUMB_N;
            float span = Math.min(w, h) * 0.88f;
            pitch = span / MATRIX_THUMB_N;
            startX = left + (w - span) * 0.5f;
            startY = top + (h - span) * 0.5f;
        } else {
            float heightDp = h / Math.max(1.0f, d);
            rows = RamblerWaveformPrimitives.clampInt(Math.round(heightDp / 9.5f), 5, 7);
            float usableH = h * 0.90f;
            pitch = usableH / rows;
            float usableW = w * 0.94f;
            cols = RamblerWaveformPrimitives.clampInt((int) Math.floor(usableW / Math.max(4.0f, pitch)), 8, 44);
            float colStep = usableW / cols;
            float cellSizePitch = Math.min(pitch, colStep);
            startX = left + (w - cols * colStep) * 0.5f;
            startY = top + (h - rows * pitch) * 0.5f;
            if (colStep > pitch) {
                pitch = cellSizePitch;
                startX = left + w * 0.03f;
                // Spread evenly edge-to-edge while preserving crisp square cells.
                float fullColPitch = (w * 0.94f) / cols;
                drawMatrixCells(canvas, left, top, w, h, d, isDark, isProcessing, style, t, ph, env,
                        glowScale, eff, cols, rows, startX, startY, fullColPitch, pitch, squareEmblem);
                return;
            }
        }
        drawMatrixCells(canvas, left, top, w, h, d, isDark, isProcessing, style, t, ph, env,
                glowScale, eff, cols, rows, startX, startY, pitch, pitch, squareEmblem);
    }

    private void drawMatrixCells(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, String style,
            float t, float ph, float env, float glowScale, float eff,
            int cols, int rows, float startX, float startY, float stepX, float stepY,
            boolean squareEmblem) {
        float tileSide = Math.min(stepX, stepY) * 0.78f;
        float tileRadius = Math.max(1.2f, tileSide * 0.22f);
        int dimRgb = chord5[0] & 0xFFFFFF;
        int midRgb = chord5[2] & 0xFFFFFF;
        int brightRgb = chord5[3] & 0xFFFFFF;
        int coreRgb = chord5[4] & 0xFFFFFF;
        float glowFactor = Math.min(1.6f, Math.max(0.20f, glowScale));

        if (!squareEmblem && glowScale > 0.01f) {
            float washA = (isDark ? 0.22f : 0.14f) * (0.68f + 0.36f * slowEnvelope) * glowFactor * eff;
            for (int k = 0; k < 3; k++) {
                float u = k == 0 ? 0.16f : (k == 1 ? 0.50f : 0.84f);
                float shift = 0.08f * (float) Math.sin(t * (0.9f + 0.3f * k) + k * 2.1f);
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        left + w * (u + shift), top + h * 0.5f, w * 0.24f, h * 0.65f,
                        chord5[1 + k] & 0xFFFFFF, washA);
            }
        }

        int pattern = RamblerWaveformSettings.LISTENING_MATRIX_CORNER.equals(style) ? 1
                : RamblerWaveformSettings.LISTENING_MATRIX_FRAME.equals(style) ? 2
                : RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND.equals(style) ? 3
                : RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE.equals(style) ? 4 : 0;

        float drive = isProcessing ? 0.78f : RamblerWaveformPrimitives.clamp(0.42f + 0.75f * env, 0.35f, 1.25f);
        float dimBaseAlpha = (isDark ? 0.14f : 0.11f) * eff;

        for (int r = 0; r < rows; r++) {
            float v = rows > 1 ? (r / (float) (rows - 1)) : 0.5f;
            float cy = startY + (r + 0.5f) * stepY;
            for (int c = 0; c < cols; c++) {
                float u = cols > 1 ? (c / (float) (cols - 1)) : 0.5f;
                float cx = startX + (c + 0.5f) * stepX;
                float rawE = evalMatrixEnergy(pattern, c, r, cols, rows, u, v, t, ph, drive, squareEmblem);
                float e = RamblerWaveformPrimitives.clamp(rawE, 0.0f, 1.0f);

                tileRect.set(cx - tileSide * 0.5f, cy - tileSide * 0.5f,
                        cx + tileSide * 0.5f, cy + tileSide * 0.5f);

                if (e < 0.08f) {
                    RamblerWaveformPrimitives.drawFillRoundRect(
                            canvas, fillPaint, tileRect, tileRadius, tileRadius, dimRgb, dimBaseAlpha, 0.28f);
                    continue;
                }

                if (glowScale > 0.01f && e > 0.45f) {
                    float pad = tileSide * (0.22f + 0.14f * e);
                    scratchRect.set(tileRect.left - pad, tileRect.top - pad,
                            tileRect.right + pad, tileRect.bottom + pad);
                    RamblerWaveformPrimitives.drawFillRoundRect(
                            canvas, glowPaint, scratchRect, tileRadius + pad, tileRadius + pad,
                            midRgb, (isDark ? 0.26f : 0.16f) * e * e * glowFactor * eff, 0.55f);
                }

                int colRgb = e > 0.78f ? coreRgb : (e > 0.42f ? brightRgb : midRgb);
                float alpha = RamblerWaveformPrimitives.clamp((0.20f + 0.78f * e) * eff, 0.0f, 1.0f);
                RamblerWaveformPrimitives.drawFillRoundRect(
                        canvas, fillPaint, tileRect, tileRadius, tileRadius, colRgb, alpha, 0.98f);
            }
        }
    }

    private static float evalMatrixEnergy(
            int pattern, int col, int row, int cols, int rows, float u, float v,
            float t, float ph, float drive, boolean squareEmblem) {
        switch (pattern) {
            case 1: {
                // Diagonal corner-rise ascending wave from bottom-left to top-right.
                float diag = u * 0.65f + (1.0f - v) * 0.55f;
                float wave1 = 0.5f + 0.5f * (float) Math.sin(diag * TAU * 1.35f - ph * 1.15f);
                float wave2 = 0.5f + 0.5f * (float) Math.cos((u - v) * TAU * 0.9f + t * 2.2f);
                float lift = RamblerWaveformPrimitives.smoothstep(0.15f, 0.95f, (1.0f - v) * 0.45f + wave1 * 0.70f);
                return (0.14f + 0.86f * lift * (0.72f + 0.28f * wave2)) * drive;
            }
            case 2: {
                // Perimeter / concentric rectangular frame chase.
                float dx = Math.min(u, 1.0f - u);
                float dy = Math.min(v, 1.0f - v);
                float ringDist = squareEmblem ? Math.min(dx, dy) : Math.min(dx * 1.6f, dy);
                float perimAngle = (float) Math.atan2(v - 0.5f, u - 0.5f);
                float chase = 0.5f + 0.5f * (float) Math.sin(perimAngle * 2.0f - ph * 1.35f);
                float shell = 1.0f - RamblerWaveformPrimitives.smoothstep(0.0f, 0.34f, Math.abs(ringDist - 0.06f));
                float innerRipple = 0.5f + 0.5f * (float) Math.cos(ringDist * 14.0f - t * 4.4f);
                return RamblerWaveformPrimitives.clamp(0.68f * shell * (0.45f + 0.55f * chase) + 0.42f * innerRipple, 0.0f, 1.0f) * drive;
            }
            case 3: {
                // Center diamond & cross pulse.
                float dist = Math.abs(u - 0.5f) * (squareEmblem ? 1.15f : 1.55f) + Math.abs(v - 0.5f);
                float pulse = 0.5f + 0.5f * (float) Math.cos(dist * 7.2f - ph * 1.45f);
                float diamond = 1.0f - RamblerWaveformPrimitives.smoothstep(0.10f, 0.82f, dist);
                float cross = (Math.abs(u - 0.5f) < 0.14f || Math.abs(v - 0.5f) < 0.20f) ? 0.30f : 0.0f;
                return RamblerWaveformPrimitives.clamp((0.25f + 0.75f * diamond) * (0.45f + 0.55f * pulse) + cross * pulse, 0.0f, 1.0f) * drive;
            }
            case 4: {
                // Diagonal scatter / twinkling starfield matrix.
                float hash = RamblerWaveformPrimitives.positiveMod(
                        (float) Math.sin(col * 12.9898f + row * 78.233f) * 43758.5453f, 1.0f);
                float diagSweep = 0.5f + 0.5f * (float) Math.sin((u * 1.25f - v * 0.85f) * TAU - ph * 1.10f);
                float twinkle = 0.5f + 0.5f * (float) Math.sin(t * (3.6f + hash * 4.2f) + hash * TAU);
                float gate = hash > 0.34f ? twinkle : (twinkle * 0.38f);
                return RamblerWaveformPrimitives.clamp(gate * (0.45f + 0.55f * diagSweep), 0.0f, 1.0f) * drive;
            }
            default: {
                // Full column wave sweep across rounded tile matrix.
                float wave1 = 0.5f + 0.5f * (float) Math.sin(u * TAU * (squareEmblem ? 1.15f : 2.15f) - ph * 1.25f);
                float wave2 = 0.5f + 0.5f * (float) Math.cos(u * TAU * 3.1f + ph * 0.72f);
                float vertEnv = 1.0f - Math.abs(v - 0.5f) * 0.65f;
                float band = RamblerWaveformPrimitives.smoothstep(0.12f, 0.92f, wave1 * 0.72f + wave2 * 0.28f);
                return RamblerWaveformPrimitives.clamp(band * vertEnv * 1.08f, 0.0f, 1.0f) * drive;
            }
        }
    }

    // =========================================================================
    // FAMILY 2 — Luminous Blue-Violet Plasma / Ethereal Nebula Fields
    // =========================================================================

    private void drawPlasmaRect(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, String style,
            float t, float ph, float env, float glowScale, float eff, boolean reduceMotion,
            boolean compactOrb) {
        float cx = left + w * 0.5f;
        float cy = top + h * 0.5f;
        float glowFactor = Math.min(1.65f, Math.max(0.25f, glowScale));
        int deepRgb = chord5[0] & 0xFFFFFF;
        int blueRgb = chord5[1] & 0xFFFFFF;
        int violetRgb = chord5[2] & 0xFFFFFF;
        int lavenderRgb = chord5[3] & 0xFFFFFF;
        int coreRgb = chord5[4] & 0xFFFFFF;

        float cloudAlpha = (isDark ? 0.42f : 0.26f) * (0.72f + 0.34f * slowEnvelope) * glowFactor * eff;
        if (compactOrb) {
            float r = Math.min(w, h) * 0.48f;
            float orbPulse = (0.86f + 0.14f * slowEnvelope) * Math.min(1.25f, glowFactor) * eff;
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy,
                    r * 1.18f, r * 1.18f, blueRgb, 0.62f * orbPulse);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy,
                    r * 0.96f, r * 0.96f, violetRgb, 0.78f * orbPulse);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx + r * 0.14f * (float) Math.cos(t * 1.15f), cy - r * 0.12f * (float) Math.sin(t * 0.95f),
                    r * 0.74f, r * 0.74f, lavenderRgb, 0.58f * orbPulse);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx - r * 0.18f * (float) Math.sin(t * 1.05f), cy + r * 0.14f * (float) Math.cos(t * 1.25f),
                    r * 0.46f, r * 0.46f, coreRgb, 0.36f * orbPulse);
        } else {
            for (int c = 0; c < 4; c++) {
                float anchorU = c == 0 ? 0.12f : (c == 1 ? 0.38f : (c == 2 ? 0.64f : 0.88f));
                float u = anchorU + 0.08f * (float) Math.sin(t * (0.65f + c * 0.19f) + c * 1.618f);
                float vy = 0.5f + 0.18f * (float) Math.cos(t * (0.78f + c * 0.14f) + c * 2.1f);
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        left + w * u, top + h * vy, w * 0.30f, h * 0.88f,
                        chord5[c] & 0xFFFFFF, cloudAlpha * (c == 1 || c == 2 ? 1.0f : 0.82f));
            }
        }

        if (RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES.equals(style)) {
            drawPlasmaRipples(canvas, left, top, w, h, d, isDark, isProcessing, t, ph, env,
                    glowFactor, eff, compactOrb, deepRgb, blueRgb, violetRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_PLASMA_HALO.equals(style)) {
            drawPlasmaHalo(canvas, left, top, w, h, d, isDark, isProcessing, t, ph, env,
                    glowFactor, eff, compactOrb, blueRgb, violetRgb, lavenderRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_PLASMA_VORTEX.equals(style)) {
            drawPlasmaVortex(canvas, left, top, w, h, d, isDark, isProcessing, t, ph, env,
                    glowFactor, eff, compactOrb, blueRgb, violetRgb, lavenderRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_PLASMA_FLARE.equals(style)) {
            drawPlasmaFlare(canvas, left, top, w, h, d, isDark, isProcessing, t, ph, env,
                    glowFactor, eff, compactOrb, blueRgb, violetRgb, lavenderRgb, coreRgb);
        } else {
            drawPlasmaFilament(canvas, left, top, w, h, d, isDark, isProcessing, t, ph, env,
                    glowFactor, eff, compactOrb, blueRgb, violetRgb, lavenderRgb, coreRgb);
        }
    }

    private void drawPlasmaFilament(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, float t, float ph, float env,
            float glowFactor, float eff, boolean compactOrb,
            int blueRgb, int violetRgb, int lavenderRgb, int coreRgb) {
        float midY = top + h * 0.5f;
        float spanScale = compactOrb ? 0.84f : 0.96f;
        float startX = left + w * (0.5f - spanScale * 0.5f);
        float spanW = w * spanScale;
        float amp = h * (isProcessing ? 0.22f : (0.16f + 0.24f * Math.min(1.1f, env)));
        float uStroke = compactOrb ? Math.max(0.8f, Math.min(w, h) / 64.0f) : d;

        for (int s = 0; s < 3; s++) {
            float sign = s == 0 ? 1.0f : (s == 1 ? -1.0f : 0.72f);
            float lPhase = ph * (s == 0 ? 1.10f : (s == 1 ? -0.86f : 1.42f)) + s * 1.45f;
            wavePath.rewind();
            for (int i = 0; i < PLASMA_POINTS; i++) {
                float u = i / (float) (PLASMA_POINTS - 1);
                float x = startX + u * spanW;
                float edge = compactOrb ? (float) Math.sin(u * PI) : (0.35f + 0.65f * (float) Math.sin(u * PI));
                float caustic = 0.62f * (float) Math.sin(u * TAU * (1.4f + s * 0.55f) + lPhase)
                        + 0.38f * (float) Math.cos(u * TAU * 3.1f - lPhase * 0.74f);
                float y = midY + sign * caustic * amp * edge;
                if (i == 0) { wavePath.moveTo(x, y); } else { wavePath.lineTo(x, y); }
            }
            int glowCol = s == 0 ? violetRgb : (s == 1 ? blueRgb : lavenderRgb);
            if (glowFactor > 0.2f) {
                float haloAlpha = compactOrb ? (0.30f * glowFactor * eff) : ((isDark ? 0.28f : 0.18f) * glowFactor * eff);
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, glowCol,
                        haloAlpha, 0.55f, (s == 0 ? 6.4f : 4.4f) * uStroke);
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, lavenderRgb,
                        (s == 0 ? (compactOrb ? 0.48f : 0.58f) : 0.30f) * eff, 0.82f, (s == 0 ? 2.6f : 1.8f) * uStroke);
            }
            if (s < 2) {
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, coreRgb,
                        (s == 0 ? (compactOrb ? 0.72f : 0.92f) : 0.48f) * eff, 0.96f, (s == 0 ? 1.15f : 0.80f) * uStroke);
            }
        }
        float orbU = 0.5f + 0.34f * (float) Math.sin(t * 1.45f);
        float nodeX = startX + orbU * spanW;
        float nodeY = midY + (0.62f * (float) Math.sin(orbU * TAU * 1.4f + ph * 1.1f)) * amp;
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, nodeX, nodeY,
                Math.min(w, h) * 0.24f, Math.min(w, h) * 0.24f, coreRgb, 0.56f * eff);
    }

    private void drawPlasmaRipples(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, float t, float ph, float env,
            float glowFactor, float eff, boolean compactOrb,
            int deepRgb, int blueRgb, int violetRgb, int coreRgb) {
        float cx = left + w * 0.5f;
        float cy = top + h * 0.5f;
        float baseR = Math.min(w, h) * (compactOrb ? 0.46f : 0.54f);
        int ringCount = compactOrb ? 3 : 5;
        float uStroke = compactOrb ? Math.max(0.8f, Math.min(w, h) / 64.0f) : d;

        for (int i = 0; i < ringCount; i++) {
            float p = RamblerWaveformPrimitives.positiveMod(t * (isProcessing ? 0.55f : 0.42f) + (i / (float) ringCount), 1.0f);
            float swell = 0.78f + 0.30f * Math.min(1.0f, env);
            float shiftX = compactOrb ? (-baseR * 0.22f + p * baseR * 0.48f)
                    : (left + w * (0.14f + 0.72f * p) - cx);
            float rx = (compactOrb ? baseR : Math.max(baseR * 1.25f, w * 0.22f)) * (0.45f + 0.70f * p) * swell;
            float ry = (compactOrb ? baseR : h * 0.46f) * (0.45f + 0.65f * p) * swell;
            float alpha = RamblerWaveformPrimitives.smoothstep(0.0f, 0.16f, p)
                    * (1.0f - RamblerWaveformPrimitives.smoothstep(0.32f, 1.0f, p)) * eff;
            if (alpha <= 0.01f) continue;

            int shellCol = (i & 1) == 0 ? blueRgb : violetRgb;
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx + shiftX, cy, rx * 0.96f, ry * 0.96f, shellCol, alpha * (compactOrb ? 0.46f : 0.36f) * glowFactor);

            scratchRect.set(cx + shiftX - rx, cy - ry, cx + shiftX + rx, cy + ry);
            float arcAlpha = compactOrb ? alpha * 0.54f : alpha * 0.75f;
            strokePaint.setStrokeWidth((compactOrb ? 2.6f : 2.2f) * uStroke * (1.20f - 0.50f * p));
            strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(arcAlpha * 0.5f, 0.65f) << 24) | shellCol);
            canvas.drawArc(scratchRect, -110.0f + ph * 8.0f, 130.0f, false, strokePaint);
            strokePaint.setStrokeWidth((compactOrb ? 1.25f : 2.2f) * uStroke * (1.20f - 0.50f * p));
            strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(arcAlpha, 0.90f) << 24) | coreRgb);
            canvas.drawArc(scratchRect, -110.0f + ph * 8.0f, 130.0f, false, strokePaint);
            strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(alpha * 0.36f, 0.70f) << 24) | deepRgb);
            canvas.drawArc(scratchRect, 80.0f + ph * 8.0f, 110.0f, false, strokePaint);
        }
    }

    private void drawPlasmaHalo(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, float t, float ph, float env,
            float glowFactor, float eff, boolean compactOrb,
            int blueRgb, int violetRgb, int lavenderRgb, int coreRgb) {
        float cx = left + w * 0.5f;
        float cy = top + h * 0.5f;
        float pulse = 0.80f + 0.24f * (float) Math.sin(t * 2.4f) + 0.16f * Math.min(1.0f, env);
        float uStroke = compactOrb ? Math.max(0.8f, Math.min(w, h) / 64.0f) : d;

        if (compactOrb) {
            float r = Math.min(w, h) * 0.42f * RamblerWaveformPrimitives.clamp(pulse, 0.74f, 1.04f);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, r * 0.95f, r * 0.95f,
                    violetRgb, 0.42f * glowFactor * eff);
            strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(0.30f * glowFactor * eff, 0.52f) << 24) | blueRgb);
            strokePaint.setStrokeWidth(4.2f * uStroke);
            canvas.drawCircle(cx, cy, r, strokePaint);
            strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(0.56f * eff, 0.85f) << 24) | lavenderRgb);
            strokePaint.setStrokeWidth(1.6f * uStroke);
            canvas.drawCircle(cx, cy, r, strokePaint);
            scratchRect.set(cx - r, cy - r, cx + r, cy + r);
            strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(0.76f * eff, 0.94f) << 24) | coreRgb);
            strokePaint.setStrokeWidth(2.1f * uStroke);
            canvas.drawArc(scratchRect, (t * 95.0f) % 360.0f, 88.0f, false, strokePaint);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx + r * 0.45f * (float) Math.cos(t * 1.65f), cy + r * 0.45f * (float) Math.sin(t * 1.65f),
                    r * 0.42f, r * 0.42f, coreRgb, 0.44f * eff);
            return;
        }

        float inset = Math.min(h * 0.10f, 5.5f * d);
        float rad = Math.max(4.0f, (h - inset * 2.0f) * 0.5f);
        scratchRect.set(left + inset, top + inset, left + w - inset, top + h - inset);
        strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte((isDark ? 0.32f : 0.20f) * glowFactor * eff, 0.52f) << 24) | blueRgb);
        strokePaint.setStrokeWidth(5.8f * d);
        canvas.drawRoundRect(scratchRect, rad, rad, strokePaint);
        strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(0.68f * eff, 0.88f) << 24) | lavenderRgb);
        strokePaint.setStrokeWidth(2.1f * d);
        canvas.drawRoundRect(scratchRect, rad, rad, strokePaint);
        strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(0.84f * eff, 0.96f) << 24) | coreRgb);
        strokePaint.setStrokeWidth(1.05f * d);
        canvas.drawRoundRect(scratchRect, rad, rad, strokePaint);

        float cycle = RamblerWaveformPrimitives.positiveMod(t * (isProcessing ? 0.58f : 0.36f), 1.0f);
        float beamCx = left + (-0.2f + 1.4f * cycle) * w;
        float beamHalfW = w * 0.28f;
        LinearGradient beam = beamCache.get(violetRgb, coreRgb);
        shaderMatrix.setScale(beamHalfW * 2.0f, 1.0f);
        shaderMatrix.postTranslate(beamCx - beamHalfW, top);
        beam.setLocalMatrix(shaderMatrix);
        shaderFillPaint.setShader(beam);
        shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(0.42f * glowFactor * eff, 0.65f));
        scratchRect.set(left, top, left + w, top + h);
        canvas.drawRect(scratchRect, shaderFillPaint);
        shaderFillPaint.setShader(null);
    }

    private void drawPlasmaVortex(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, float t, float ph, float env,
            float glowFactor, float eff, boolean compactOrb,
            int blueRgb, int violetRgb, int lavenderRgb, int coreRgb) {
        float cx = left + w * 0.5f;
        float cy = top + h * 0.5f;
        float rx = w * (compactOrb ? 0.41f : 0.48f);
        float ry = h * (compactOrb ? 0.41f : 0.42f);
        float twistScale = 0.72f + 0.34f * Math.min(1.1f, env);
        float uStroke = compactOrb ? Math.max(0.8f, Math.min(w, h) / 64.0f) : d;

        for (int loop = 0; loop < 3; loop++) {
            float rot = t * (loop == 0 ? 1.15f : (loop == 1 ? -0.92f : 1.48f)) + loop * (TAU / 3.0f);
            float cosR = (float) Math.cos(rot);
            float sinR = (float) Math.sin(rot);
            float aspect = 0.55f + 0.28f * (float) Math.sin(ph * 0.6f + loop * 1.3f);

            wavePath.rewind();
            int pts = 36;
            for (int i = 0; i <= pts; i++) {
                float a = (i / (float) pts) * TAU;
                float lx = rx * (float) Math.cos(a) * twistScale;
                float ly = ry * aspect * (float) Math.sin(a + 0.35f * (float) Math.sin(a * 2.0f + ph));
                float px = cx + (compactOrb ? (lx * cosR - ly * sinR) : (lx + 0.14f * ly * cosR));
                float py = cy + (compactOrb ? (lx * sinR + ly * cosR) : (ly * 0.95f + 0.22f * ry * (float) Math.sin(a * 2.0f + rot)));
                if (i == 0) { wavePath.moveTo(px, py); } else { wavePath.lineTo(px, py); }
            }
            wavePath.close();
            int col = loop == 0 ? violetRgb : (loop == 1 ? blueRgb : lavenderRgb);
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, col,
                    (isDark ? 0.28f : 0.18f) * glowFactor * eff, 0.58f, (compactOrb ? 3.8f : 4.6f) * uStroke);
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, lavenderRgb,
                    (compactOrb ? 0.48f : 0.62f) * eff, 0.86f, (compactOrb ? 1.6f : 2.0f) * uStroke);
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, coreRgb,
                    (compactOrb ? 0.64f : 0.82f) * eff, 0.94f, (compactOrb ? 0.85f : 1.05f) * uStroke);
        }
    }

    private void drawPlasmaFlare(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, float t, float ph, float env,
            float glowFactor, float eff, boolean compactOrb,
            int blueRgb, int violetRgb, int lavenderRgb, int coreRgb) {
        float cx = left + w * 0.5f;
        float cy = top + h * 0.5f;
        float minDim = Math.min(w, h);
        float maxRx = compactOrb ? minDim * 0.48f : w * 0.49f;
        float maxRy = compactOrb ? minDim * 0.48f : h * 0.48f;
        float burst = 0.72f + 0.35f * Math.min(1.1f, env) + 0.14f * (float) Math.sin(t * 3.8f);
        float uStroke = compactOrb ? Math.max(0.8f, minDim / 64.0f) : d;

        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy,
                minDim * 0.55f, minDim * 0.55f, coreRgb, (isDark ? 0.56f : 0.36f) * glowFactor * eff);

        float rotOff = t * (isProcessing ? 0.55f : 0.38f);
        for (int i = 0; i < FLARE_RAYS; i++) {
            float angle = rotOff + i * (TAU / FLARE_RAYS);
            float flicker = 0.52f + 0.48f * (float) Math.sin(ph * 1.4f + i * 1.73f);
            float lenMul = (0.45f + 0.55f * flicker) * burst;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            float innerR = minDim * 0.08f;
            float x0 = cx + cos * innerR;
            float y0 = cy + sin * innerR;
            float x1 = cx + cos * maxRx * lenMul;
            float y1 = cy + sin * maxRy * lenMul;
            int col = (i % 3 == 0) ? coreRgb : ((i % 3 == 1) ? lavenderRgb : blueRgb);
            RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint, x0, y0, x1, y1,
                    violetRgb, 0.24f * flicker * glowFactor * eff, 0.48f, (compactOrb ? 3.0f : 3.8f) * uStroke);
            RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint, x0, y0, x1, y1,
                    col, (0.42f + 0.44f * flicker) * eff, 0.94f, (compactOrb ? 1.05f : 1.35f) * uStroke);
        }
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy,
                minDim * 0.34f, minDim * 0.34f, coreRgb, 0.68f * eff);
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx, cy,
                Math.max(1.5f * uStroke, minDim * (compactOrb ? 0.09f : 0.12f) + minDim * 0.025f * burst),
                coreRgb, 0.90f * eff, 1.0f);
    }

    // =========================================================================
    // FAMILY 3 — 3D Dotted Particle Spheres & Orbital Rings
    // =========================================================================

    private void drawSphereRect(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, String style,
            float t, float ph, float env, float glowScale, float eff, boolean reduceMotion,
            boolean compactOrb) {
        float cx = left + w * 0.5f;
        float cy = top + h * 0.5f;
        float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale));
        int deepRgb = chord5[0] & 0xFFFFFF;
        int midRgb = chord5[2] & 0xFFFFFF;
        int brightRgb = chord5[3] & 0xFFFFFF;
        int coreRgb = chord5[4] & 0xFFFFFF;

        // Soft full-area deep atmosphere behind 3D particle system.
        if (glowFactor > 0.01f) {
            float bgA = (isDark ? 0.22f : 0.14f) * (0.72f + 0.30f * slowEnvelope) * glowFactor * eff;
            if (compactOrb) {
                float r = Math.min(w, h) * 0.50f;
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, r, r, midRgb, bgA);
            } else {
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        left + w * 0.18f, cy, w * 0.26f, h * 0.78f, deepRgb, bgA * 0.75f);
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        cx, cy, w * 0.34f, h * 0.88f, midRgb, bgA);
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        left + w * 0.82f, cy, w * 0.26f, h * 0.78f, deepRgb, bgA * 0.75f);
            }
        }

        if (RamblerWaveformSettings.LISTENING_SPHERE_GYRO.equals(style)) {
            drawSphereGyro(canvas, left, top, w, h, d, isDark, isProcessing, t, ph, env, eff, compactOrb, deepRgb, midRgb, brightRgb, coreRgb);
            return;
        }

        int kind = RamblerWaveformSettings.LISTENING_SPHERE_MORPH.equals(style) ? 1
                : RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN.equals(style) ? 2
                : RamblerWaveformSettings.LISTENING_SPHERE_SWARM.equals(style) ? 3 : 0;

        float minDim = Math.min(w, h);
        float scale = compactOrb ? 0.44f : 0.45f;
        float radiusY = minDim * scale;
        float radiusX = (compactOrb || kind == 0 || kind == 2) ? radiusY : (w * 0.47f);
        float yaw = t * (isProcessing ? 0.95f : (0.58f + 0.65f * env));
        float pitch = 0.36f + 0.18f * (float) Math.sin(t * 0.62f);
        float cosY = (float) Math.cos(yaw);
        float sinY = (float) Math.sin(yaw);
        float cosP = (float) Math.cos(pitch);
        float sinP = (float) Math.sin(pitch);

        int count = kind == 2 ? MERIDIAN_COUNT : (kind == 3 ? SWARM_COUNT : FIB_COUNT);
        float dotScale = compactOrb
                ? RamblerWaveformPrimitives.clamp(minDim * 0.0135f, 0.85f, 2.75f)
                : RamblerWaveformPrimitives.clamp(minDim * 0.015f, 1.0f, 2.2f * d);

        for (int i = 0; i < count; i++) {
            float x0;
            float y0;
            float z0;
            float sizeBoost = 1.0f;

            if (kind == 1) {
                float theta = MORPH_THETA[i];
                float phi = MORPH_PHI[i];
                float deform = 1.0f + (0.14f + 0.16f * Math.min(1.0f, env))
                        * (float) Math.sin(phi * 4.0f + ph * 1.15f)
                        * (float) Math.cos(theta * 3.0f - t * 1.7f);
                float sinPhi = (float) Math.sin(phi);
                x0 = sinPhi * (float) Math.cos(theta) * deform;
                y0 = (float) Math.cos(phi) * deform;
                z0 = sinPhi * (float) Math.sin(theta) * deform;
                sizeBoost = 0.95f + 0.35f * (deform - 1.0f);
            } else if (kind == 2) {
                x0 = MER_X[i];
                y0 = MER_Y[i];
                z0 = MER_Z[i];
                sizeBoost = 0.92f + 0.18f * Math.min(1.0f, env);
            } else if (kind == 3) {
                float angle = SWARM_THETA[i] + t * (1.25f - 0.55f * SWARM_R[i]) * (isProcessing ? 1.15f : (0.8f + 0.6f * env));
                float r = SWARM_R[i] * (0.90f + 0.16f * (float) Math.sin(ph * 0.9f + i * 0.37f));
                float cosPhi = (float) Math.cos(SWARM_PHI[i]);
                x0 = r * cosPhi * (float) Math.cos(angle);
                y0 = r * (float) Math.sin(SWARM_PHI[i]) + 0.08f * (float) Math.sin(angle * 2.0f + ph);
                z0 = r * cosPhi * (float) Math.sin(angle);
                sizeBoost = SWARM_SIZE[i];
            } else {
                float breathe = 1.0f + (0.04f + 0.14f * Math.min(1.0f, env))
                        * (float) Math.sin(FIB_Y[i] * 3.2f + ph * 1.1f);
                x0 = FIB_X[i] * breathe;
                y0 = FIB_Y[i] * breathe;
                z0 = FIB_Z[i] * breathe;
            }

            float rx0 = x0 * cosY + z0 * sinY;
            float rz0 = -x0 * sinY + z0 * cosY;
            float ry = y0 * cosP - rz0 * sinP;
            float rz = y0 * sinP + rz0 * cosP;
            float persp = 1.95f / (2.60f - rz * 0.62f);

            projX[i] = cx + rx0 * radiusX * persp;
            projY[i] = cy + ry * radiusY * persp;
            projZ[i] = rz;
            float depth01 = RamblerWaveformPrimitives.clamp((rz + 1.05f) * 0.48f, 0.0f, 1.0f);
            projR[i] = Math.max(0.70f, (0.48f + 0.86f * depth01) * sizeBoost * dotScale);
            projAlpha[i] = (0.20f + 0.78f * depth01 * depth01) * eff;
        }

        // For centered spheres inside a wide dictation bar, emit flanking panoramic 3D orbital star waves
        // so animation spans 100% of bounds edge-to-edge without stretching the central globe itself.
        if (!compactOrb && (kind == 0 || kind == 2)) {
            drawPanoramicOrbitWings(canvas, left, w, cy, minDim, d, t, ph, env, eff, deepRgb, midRgb, brightRgb, coreRgb);
        }

        for (int pass = 0; pass < 2; pass++) {
            boolean front = pass == 1;
            for (int i = 0; i < count; i++) {
                if ((projZ[i] >= 0.0f) != front) continue;
                int rgb = front ? (projZ[i] > 0.50f ? coreRgb : brightRgb) : (isDark ? midRgb : deepRgb);
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, projX[i], projY[i], projR[i], rgb, projAlpha[i], 0.98f);
            }
        }
    }

    private void drawPanoramicOrbitWings(
            Canvas canvas, float left, float w, float cy, float minDim, float d,
            float t, float ph, float env, float eff, int deepRgb, int midRgb, int brightRgb, int coreRgb) {
        int wingDots = 38;
        float ampY = minDim * (0.28f + 0.14f * Math.min(1.0f, env));
        for (int i = 0; i < wingDots; i++) {
            float u = (i + 0.5f) / wingDots;
            float x = left + u * w;
            float angle = u * TAU * 2.5f + t * 1.55f;
            float z = (float) Math.sin(angle);
            float y = cy + (float) Math.cos(angle) * ampY * (0.55f + 0.45f * (float) Math.sin(u * PI + ph * 0.5f));
            float depth01 = (z + 1.0f) * 0.5f;
            int col = depth01 > 0.65f ? coreRgb : (depth01 > 0.35f ? brightRgb : midRgb);
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, x, y,
                    (0.75f + 1.05f * depth01) * d, col, (0.22f + 0.68f * depth01) * eff, 0.95f);

            float yMirror = cy - (y - cy) * 0.85f;
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, x, yMirror,
                    (0.65f + 0.85f * (1.0f - depth01)) * d, deepRgb, (0.18f + 0.44f * (1.0f - depth01)) * eff, 0.80f);
        }
    }

    private void drawSphereGyro(
            Canvas canvas, float left, float top, float w, float h, float d,
            boolean isDark, boolean isProcessing, float t, float ph, float env, float eff,
            boolean compactOrb, int deepRgb, int midRgb, int brightRgb, int coreRgb) {
        float cx = left + w * 0.5f;
        float cy = top + h * 0.5f;
        float minDim = Math.min(w, h);
        float rx = compactOrb ? minDim * 0.44f : w * 0.46f;
        float ry = compactOrb ? minDim * 0.38f : h * 0.43f;
        float dotBase = compactOrb
                ? RamblerWaveformPrimitives.clamp(minDim * 0.0125f, 0.80f, 2.35f)
                : RamblerWaveformPrimitives.clamp(minDim * 0.014f, 1.0f, 2.1f * d);
        float tiltSpin = t * (isProcessing ? 1.15f : (0.72f + 0.55f * env));

        // 2 tilted intersecting 3D dotted elliptical rings.
        for (int ring = 0; ring < 2; ring++) {
            float tilt = ring == 0 ? 0.62f : -0.62f;
            float ringYaw = tiltSpin * (ring == 0 ? 1.0f : -0.82f) + ring * 1.15f;
            float cosR = (float) Math.cos(ringYaw);
            float sinR = (float) Math.sin(ringYaw);
            float cosT = (float) Math.cos(tilt);
            float sinT = (float) Math.sin(tilt);

            for (int i = 0; i < GYRO_RING_POINTS; i++) {
                float a = (i / (float) GYRO_RING_POINTS) * TAU;
                float ex = (float) Math.cos(a) * rx;
                float ez = (float) Math.sin(a) * rx * 0.88f;
                float ey = (float) Math.sin(a) * ry * 0.90f;
                float x1 = ex * cosR - ez * sinR;
                float z1 = ex * sinR + ez * cosR;
                float y2 = ey * cosT - z1 * sinT;
                float z2 = ey * sinT + z1 * cosT;
                float depth01 = RamblerWaveformPrimitives.clamp(0.5f + z2 / (Math.max(rx, 1.0f) * 2.0f), 0.0f, 1.0f);
                int col = depth01 > 0.68f ? coreRgb : (depth01 > 0.35f ? brightRgb : (isDark ? midRgb : deepRgb));
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint,
                        cx + x1, cy + y2, dotBase * (0.62f + 0.72f * depth01),
                        col, (0.26f + 0.68f * depth01) * eff, 0.96f);
            }
        }

        // Bold diagonal rotating axis spine crossing through the orbital rings.
        float axisAngle = -0.68f + 0.28f * (float) Math.sin(ph * 0.55f);
        float cosA = (float) Math.cos(axisAngle);
        float sinA = (float) Math.sin(axisAngle);
        float axisHalfX = rx * 0.96f;
        float axisHalfY = ry * 0.96f;
        for (int i = 0; i < GYRO_AXIS_POINTS; i++) {
            float u = (i / (float) (GYRO_AXIS_POINTS - 1)) * 2.0f - 1.0f;
            float x = cx + u * axisHalfX * cosA;
            float y = cy + u * axisHalfY * sinA;
            float edge = 1.0f - 0.32f * Math.abs(u);
            float spineScale = compactOrb ? (0.82f + 0.32f * edge) : (1.05f + 0.45f * edge);
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, x, y,
                    dotBase * spineScale, coreRgb, (0.78f * edge + 0.18f) * eff, 0.98f);
        }
    }
}

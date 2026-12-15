package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Consolidated zero-allocation API 26+ {@link Canvas} renderer for the four standalone Processing
 * styles ({@code comet_orbit}, {@code thinking_wave}, {@code harmonic_ripple},
 * {@code prism_shimmer}) plus delegation for brand Processing styles.
 */
final class RamblerProcessingEffectsRenderer {
    private static final int COMET_COUNT = 3;
    private static final int COMET_TAIL = 10;
    private static final int WAVE_POINTS = 48;
    private static final int RIPPLE_BARS = 29;
    private static final float[] SHIMMER_POS = {0.0f, 0.30f, 0.50f, 0.70f, 1.0f};

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final RamblerWaveformPrimitives.SymmetricLinearCache shimmerCache =
            new RamblerWaveformPrimitives.SymmetricLinearCache(SHIMMER_POS, 0.50f);
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint shimmerPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path wavePath = new Path();
    private final RectF scratchRect = new RectF();
    private final Matrix shimmerMatrix = new Matrix();
    private final float[][] cometTailX = new float[COMET_COUNT][COMET_TAIL];
    private final float[][] cometTailY = new float[COMET_COUNT][COMET_TAIL];

    private RamblerAiBrandWaveformRenderer aiBrandRenderer;
    private float time;

    void reset() {
        time = 0.0f;
        if (aiBrandRenderer != null) {
            aiBrandRenderer.reset();
        }
    }

    boolean draw(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds, float externalOpacity, boolean reduceMotion) {
        if (canvas == null || bounds == null || settings == null) {
            return false;
        }
        String processingStyle = settings.getProcessingStyle();
        if (RamblerWaveformSettings.isBrandStyle(processingStyle)) {
            if (aiBrandRenderer == null) {
                aiBrandRenderer = new RamblerAiBrandWaveformRenderer();
            }
            return aiBrandRenderer.drawProcessing(
                    canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                    windowFadeDp, isDark, themeAccent, settings, dtSeconds, externalOpacity, reduceMotion);
        }
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, 0.0f, externalOpacity, true, false)) {
            return false;
        }
        if (!reduceMotion) {
            time = RamblerWaveformPrimitives.wrapPhase(time + frame.dt, 3600.0f);
        }

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, 0.55f, 0.0f, 1.0f, 1.0f);
        try {
            if (RamblerWaveformSettings.PROCESSING_COMET_ORBIT.equals(processingStyle)) {
                drawCometOrbit(canvas, isDark, reduceMotion);
            } else if (RamblerWaveformSettings.PROCESSING_THINKING_WAVE.equals(processingStyle)) {
                drawThinkingWave(canvas, isDark, reduceMotion);
            } else if (RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE.equals(processingStyle)) {
                drawHarmonicRipple(canvas, isDark, reduceMotion);
            } else {
                drawPrismShimmer(canvas, isDark, reduceMotion);
            }
        } finally {
            frame.endClip(canvas);
        }
        return true;
    }

    private void drawCometOrbit(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float midX = (frame.startX + frame.endX) * 0.5f;
        float midY = frame.centerY;
        float orbitRx = Math.min(frame.spanX * 0.34f, 96.0f * frame.density);
        float orbitRy = frame.heightPx * 0.24f;
        float beadR = 2.8f * frame.density;

        if (reduceMotion) {
            for (int c = 0; c < COMET_COUNT; c++) {
                RamblerWaveformPrimitives.drawFillCircle(
                        canvas, fillPaint, midX + (c - 1) * orbitRx * 0.55f, midY, beadR,
                        frame.coreColor, 0.75f * frame.effectiveOpacity, 1.0f);
            }
            return;
        }

        for (int c = 0; c < COMET_COUNT; c++) {
            float offset = c * (RamblerWaveformPrimitives.TAU / COMET_COUNT);
            for (int s = 0; s < COMET_TAIL; s++) {
                float tSample = time * 2.35f + offset - s * 0.095f;
                cometTailX[c][s] = midX + orbitRx * (float) Math.sin(tSample);
                cometTailY[c][s] = midY + orbitRy * (float) Math.sin(2.0f * tSample);
            }
            for (int s = COMET_TAIL - 1; s >= 1; s--) {
                float frac = 1.0f - (s / (float) COMET_TAIL);
                RamblerWaveformPrimitives.drawFillCircle(
                        canvas, fillPaint, cometTailX[c][s], cometTailY[c][s],
                        beadR * (0.35f + 0.55f * frac), frame.baseColor,
                        frac * frac * 0.62f * frame.effectiveOpacity, 0.85f);
            }
            float hx = cometTailX[c][0];
            float hy = cometTailY[c][0];
            if (frame.glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawFillCircle(
                        canvas, frame.glowPaint, hx, hy, beadR * 2.4f, frame.baseColor,
                        (isDark ? 0.32f : 0.20f) * Math.min(1.6f, frame.glowScale) * frame.effectiveOpacity, 0.7f);
            }
            RamblerWaveformPrimitives.drawFillCircle(
                    canvas, fillPaint, hx, hy, beadR, frame.coreColor, 0.95f * frame.effectiveOpacity, 1.0f);
        }
    }

    private void drawThinkingWave(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float ampPx = frame.heightPx * 0.20f;
        float breath = reduceMotion ? 0.55f : (0.58f + 0.42f * (float) Math.sin(time * 2.1f));

        for (int strand = 0; strand < 2; strand++) {
            float strandSign = strand == 0 ? 1.0f : -1.0f;
            float strandPhase = reduceMotion ? (strand * 1.2f) : (time * (strand == 0 ? 2.8f : -2.1f));
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float xPx = frame.startX + u * frame.spanX;
                float win = frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                float c = (u - 0.5f) * 2.0f;
                float env = (float) Math.exp(-c * c * 2.2f) * win;
                float y = frame.centerY
                        + strandSign * (float) Math.sin(u * RamblerWaveformPrimitives.TAU * 2.2f + strandPhase)
                        * ampPx * breath * env;
                if (i == 0) {
                    wavePath.moveTo(xPx, y);
                } else {
                    wavePath.lineTo(xPx, y);
                }
            }
            if (frame.glowScale > 0.01f && strand == 0) {
                RamblerWaveformPrimitives.drawStrokePath(
                        canvas, strokePaint, wavePath, frame.baseColor,
                        (isDark ? 0.24f : 0.14f) * Math.min(1.6f, frame.glowScale) * frame.effectiveOpacity,
                        0.65f, 4.5f * frame.density);
            }
            float strandAlpha = (strand == 0 ? (reduceMotion ? 0.55f : 0.88f) : 0.44f) * frame.effectiveOpacity;
            RamblerWaveformPrimitives.drawStrokePath(
                    canvas, strokePaint, wavePath, strand == 0 ? frame.coreColor : frame.baseColor,
                    strandAlpha, 1.0f, (strand == 0 ? 1.85f : 1.35f) * frame.density);
        }

        if (!reduceMotion) {
            float crestU = (time * 0.62f) % 1.0f;
            float crestX = frame.startX + crestU * frame.spanX;
            float env = (float) Math.sin(crestU * Math.PI);
            float crestY = frame.centerY
                    + (float) Math.sin(crestU * RamblerWaveformPrimitives.TAU * 2.2f + time * 2.8f) * ampPx * breath * env;
            int ca = RamblerWaveformPrimitives.toAlphaByte(0.85f * env * frame.effectiveOpacity, 1.0f);
            if (ca >= 2) {
                frame.glowPaint.setColor((Math.round(ca * 0.35f) << 24) | frame.baseColor);
                canvas.drawCircle(crestX, crestY, 6.0f * frame.density, frame.glowPaint);
                fillPaint.setColor((ca << 24) | frame.coreColor);
                canvas.drawCircle(crestX, crestY, 2.4f * frame.density, fillPaint);
            }
        }
    }

    private void drawHarmonicRipple(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float pitchPx = frame.spanX / Math.max(1, RIPPLE_BARS - 1);
        float halfBarW = Math.max(2.0f * frame.density, Math.min(4.2f * frame.density, pitchPx * 0.52f)) * 0.5f;
        float maxHalfH = frame.heightPx * 0.34f;
        float minHalfH = Math.max(1.8f * frame.density, frame.heightPx * 0.06f);
        float halfIdx = (RIPPLE_BARS - 1) * 0.5f;

        for (int i = 0; i < RIPPLE_BARS; i++) {
            float cx = frame.startX + i * pitchPx;
            float win = frame.scopeWindowAtPx(cx, Float.MIN_VALUE);
            float dist = halfIdx > 0.0f ? Math.abs(i - halfIdx) / halfIdx : 0.0f;
            float arch = (float) Math.exp(-dist * dist * 2.1f);
            float wave = reduceMotion ? 0.58f : (0.48f + 0.52f * (float) Math.cos(dist * 7.8f - time * 5.2f));
            float hNorm = RamblerWaveformPrimitives.clamp(arch * wave * win, 0.05f, 1.0f);
            float hPx = minHalfH + (maxHalfH - minHalfH) * hNorm;

            if (frame.glowScale > 0.01f && hNorm > 0.25f) {
                float pad = 1.5f * frame.density;
                scratchRect.set(cx - halfBarW - pad, frame.centerY - hPx - pad,
                        cx + halfBarW + pad, frame.centerY + hPx + pad);
                RamblerWaveformPrimitives.drawFillRoundRect(
                        canvas, frame.glowPaint, scratchRect, halfBarW + pad, halfBarW + pad,
                        frame.baseColor,
                        (isDark ? 0.22f : 0.14f) * hNorm * Math.min(1.5f, frame.glowScale) * frame.effectiveOpacity,
                        0.6f);
            }
            float coreMix = RamblerWaveformPrimitives.clamp((hNorm - 0.35f) * 1.4f, 0.0f, 1.0f);
            int rgb = RamblerWaveformPrimitives.lerpRgb(frame.baseRgb, frame.coreRgb, coreMix);
            scratchRect.set(cx - halfBarW, frame.centerY - hPx, cx + halfBarW, frame.centerY + hPx);
            RamblerWaveformPrimitives.drawFillRoundRect(
                    canvas, fillPaint, scratchRect, halfBarW, halfBarW, rgb,
                    (0.35f + 0.60f * hNorm) * win * frame.effectiveOpacity, 1.0f);
        }
    }

    private void drawPrismShimmer(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float pillW = Math.min(frame.spanX * 0.86f, 210.0f * frame.density);
        float pillH = Math.min(frame.heightPx * 0.32f, 9.0f * frame.density);
        float left = (frame.startX + frame.endX - pillW) * 0.5f;
        float top = frame.bounds.top + (frame.heightPx - pillH) * 0.5f;
        float r = pillH * 0.5f;

        if (frame.glowScale > 0.01f) {
            float pad = 3.5f * frame.density;
            scratchRect.set(left - pad, top - pad, left + pillW + pad, top + pillH + pad);
            RamblerWaveformPrimitives.drawFillRoundRect(
                    canvas, frame.glowPaint, scratchRect, r + pad, r + pad, frame.baseColor,
                    (isDark ? 0.20f : 0.12f) * Math.min(1.6f, frame.glowScale) * frame.effectiveOpacity, 0.55f);
        }
        scratchRect.set(left, top, left + pillW, top + pillH);
        RamblerWaveformPrimitives.drawFillRoundRect(
                canvas, fillPaint, scratchRect, r, r, frame.baseColor,
                (isDark ? 0.30f : 0.24f) * frame.effectiveOpacity, 0.65f);

        int shimA = RamblerWaveformPrimitives.toAlphaByte(0.92f * frame.effectiveOpacity, 1.0f);
        LinearGradient shimmer = shimmerCache.get(frame.baseColor, frame.coreColor, shimA);
        shimmerPaint.setShader(shimmer);

        float bandW = pillW * 0.52f;
        if (reduceMotion) {
            drawShimmerBand(canvas, shimmer, left + (pillW - bandW) * 0.5f, bandW, r);
        } else {
            float u1 = (time * 0.72f) % 1.0f;
            float x1 = left - bandW * 0.4f + u1 * (pillW + bandW * 0.8f);
            drawShimmerBand(canvas, shimmer, x1 - bandW * 0.5f, bandW, r);

            float u2 = 1.0f - ((time * 0.48f + 0.37f) % 1.0f);
            float x2 = left - bandW * 0.4f + u2 * (pillW + bandW * 0.8f);
            drawShimmerBand(canvas, shimmer, x2 - bandW * 0.375f, bandW * 0.75f, r);
        }
    }

    private void drawShimmerBand(Canvas canvas, LinearGradient shader, float translateX, float scaleW, float r) {
        shimmerMatrix.setScale(scaleW, 1.0f);
        shimmerMatrix.postTranslate(translateX, 0.0f);
        shader.setLocalMatrix(shimmerMatrix);
        canvas.drawRoundRect(scratchRect, r, r, shimmerPaint);
    }
}

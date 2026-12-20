package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/** Zero-allocation {@link Canvas} renderer for standalone Processing styles plus brand Processing delegation. */
final class RamblerProcessingEffectsRenderer {
    private static final int COMET_COUNT = 3, COMET_TAIL = 10, WAVE_POINTS = 48, RIPPLE_BARS = 29;
    private static final float[] SHIMMER_POS = {0f, 0.30f, 0.50f, 0.70f, 1f};

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final RamblerWaveformPrimitives.SymmetricLinearCache shimmerCache = new RamblerWaveformPrimitives.SymmetricLinearCache(SHIMMER_POS, 0.50f);
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint(), strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(),
            shimmerPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path wavePath = new Path();
    private final RectF scratchRect = new RectF();
    private final Matrix shimmerMatrix = new Matrix();
    private final float[][] cometTailX = new float[COMET_COUNT][COMET_TAIL], cometTailY = new float[COMET_COUNT][COMET_TAIL];
    private RamblerAiBrandWaveformRenderer aiBrandRenderer;
    private float time;

    void reset() { time = 0f; if (aiBrandRenderer != null) aiBrandRenderer.reset(); }

    boolean draw(Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx, float leadingInsetDp,
            float trailingInsetDp, float windowFadeDp, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings, float dtSeconds, float externalOpacity, boolean reduceMotion) {
        if (canvas == null || bounds == null || settings == null) return false;
        String style = settings.getProcessingStyle();
        if (RamblerWaveformSettings.isBrandStyle(style)) {
            if (aiBrandRenderer == null) aiBrandRenderer = new RamblerAiBrandWaveformRenderer();
            return aiBrandRenderer.drawProcessing(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp,
                    trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, externalOpacity, reduceMotion);
        }
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, 0f, externalOpacity, true, false)) return false;
        if (!reduceMotion) time = RamblerWaveformPrimitives.wrapPhase(time + frame.dt, 3600f);

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, 0.55f, 0f, 1f, 1f);
        try {
            if (RamblerWaveformSettings.PROCESSING_COMET_ORBIT.equals(style)) drawCometOrbit(canvas, isDark, reduceMotion);
            else if (RamblerWaveformSettings.PROCESSING_THINKING_WAVE.equals(style)) drawThinkingWave(canvas, isDark, reduceMotion);
            else if (RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE.equals(style)) drawHarmonicRipple(canvas, isDark, reduceMotion);
            else drawPrismShimmer(canvas, isDark, reduceMotion);
        } finally { frame.endClip(canvas); }
        return true;
    }

    private void drawCometOrbit(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float midX = (frame.startX + frame.endX) * 0.5f, midY = frame.centerY;
        float orbitRx = Math.min(frame.spanX * 0.34f, 96f * frame.density), orbitRy = frame.heightPx * 0.24f, beadR = 2.8f * frame.density;
        if (reduceMotion) {
            for (int c = 0; c < COMET_COUNT; c++) RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, midX + (c - 1) * orbitRx * 0.55f, midY, beadR, frame.coreColor, 0.75f * frame.effectiveOpacity, 1f);
            return;
        }
        for (int c = 0; c < COMET_COUNT; c++) {
            float offset = c * (RamblerWaveformPrimitives.TAU / COMET_COUNT);
            for (int s = 0; s < COMET_TAIL; s++) {
                float ts = time * 2.35f + offset - s * 0.095f;
                cometTailX[c][s] = midX + orbitRx * (float) Math.sin(ts);
                cometTailY[c][s] = midY + orbitRy * (float) Math.sin(2f * ts);
            }
            for (int s = COMET_TAIL - 1; s >= 1; s--) {
                float frac = 1f - s / (float) COMET_TAIL;
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cometTailX[c][s], cometTailY[c][s],
                        beadR * (0.35f + 0.55f * frac), frame.baseColor, frac * frac * 0.62f * frame.effectiveOpacity, 0.85f);
            }
            float hx = cometTailX[c][0], hy = cometTailY[c][0];
            if (frame.glowScale > 0.01f) RamblerWaveformPrimitives.drawFillCircle(canvas, frame.glowPaint, hx, hy, beadR * 2.4f, frame.baseColor,
                    (isDark ? 0.32f : 0.20f) * Math.min(1.6f, frame.glowScale) * frame.effectiveOpacity, 0.7f);
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, hx, hy, beadR, frame.coreColor, 0.95f * frame.effectiveOpacity, 1f);
        }
    }

    private void drawThinkingWave(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float ampPx = frame.heightPx * 0.20f, breath = reduceMotion ? 0.55f : (0.58f + 0.42f * (float) Math.sin(time * 2.1f));
        for (int strand = 0; strand < 2; strand++) {
            float sign = strand == 0 ? 1f : -1f, sp = reduceMotion ? (strand * 1.2f) : (time * (strand == 0 ? 2.8f : -2.1f));
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1), xPx = frame.startX + u * frame.spanX;
                float env = RamblerWaveformPrimitives.bellWindow(u, 2.2f, frame.scopeWindowAtPx(xPx, Float.MIN_VALUE));
                float y = frame.centerY + sign * (float) Math.sin(u * RamblerWaveformPrimitives.TAU * 2.2f + sp) * ampPx * breath * env;
                if (i == 0) wavePath.moveTo(xPx, y); else wavePath.lineTo(xPx, y);
            }
            float glowA = (frame.glowScale > 0.01f && strand == 0) ? (isDark ? 0.24f : 0.14f) * Math.min(1.6f, frame.glowScale) * frame.effectiveOpacity : 0f;
            RamblerWaveformPrimitives.drawDualStroke(canvas, strokePaint, wavePath, frame.baseColor,
                    strand == 0 ? frame.coreColor : frame.baseColor, glowA, 0.65f, 4.5f * frame.density,
                    (strand == 0 ? (reduceMotion ? 0.55f : 0.88f) : 0.44f) * frame.effectiveOpacity, (strand == 0 ? 1.85f : 1.35f) * frame.density);
        }
        if (!reduceMotion) {
            float cu = (time * 0.62f) % 1f, cx = frame.startX + cu * frame.spanX, env = (float) Math.sin(cu * Math.PI);
            float cy = frame.centerY + (float) Math.sin(cu * RamblerWaveformPrimitives.TAU * 2.2f + time * 2.8f) * ampPx * breath * env;
            int ca = RamblerWaveformPrimitives.toAlphaByte(0.85f * env * frame.effectiveOpacity, 1f);
            if (ca >= 2) {
                frame.glowPaint.setColor((Math.round(ca * 0.35f) << 24) | frame.baseColor); canvas.drawCircle(cx, cy, 6f * frame.density, frame.glowPaint);
                fillPaint.setColor((ca << 24) | frame.coreColor); canvas.drawCircle(cx, cy, 2.4f * frame.density, fillPaint);
            }
        }
    }

    private void drawHarmonicRipple(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float pitchPx = frame.spanX / Math.max(1, RIPPLE_BARS - 1);
        float halfW = Math.max(2f * frame.density, Math.min(4.2f * frame.density, pitchPx * 0.52f)) * 0.5f;
        float maxH = frame.heightPx * 0.34f, minH = Math.max(1.8f * frame.density, frame.heightPx * 0.06f), halfIdx = (RIPPLE_BARS - 1) * 0.5f;
        for (int i = 0; i < RIPPLE_BARS; i++) {
            float cx = frame.startX + i * pitchPx, win = frame.scopeWindowAtPx(cx, Float.MIN_VALUE);
            float dist = halfIdx > 0f ? Math.abs(i - halfIdx) / halfIdx : 0f, arch = (float) Math.exp(-dist * dist * 2.1f);
            float wave = reduceMotion ? 0.58f : (0.48f + 0.52f * (float) Math.cos(dist * 7.8f - time * 5.2f));
            float hNorm = RamblerWaveformPrimitives.clamp(arch * wave * win, 0.05f, 1f), hPx = minH + (maxH - minH) * hNorm;
            if (frame.glowScale > 0.01f && hNorm > 0.25f) {
                float pad = 1.5f * frame.density;
                scratchRect.set(cx - halfW - pad, frame.centerY - hPx - pad, cx + halfW + pad, frame.centerY + hPx + pad);
                RamblerWaveformPrimitives.drawFillRoundRect(canvas, frame.glowPaint, scratchRect, halfW + pad, halfW + pad, frame.baseColor,
                        (isDark ? 0.22f : 0.14f) * hNorm * Math.min(1.5f, frame.glowScale) * frame.effectiveOpacity, 0.6f);
            }
            int rgb = RamblerWaveformPrimitives.lerpRgb(frame.baseRgb, frame.coreRgb, RamblerWaveformPrimitives.clamp((hNorm - 0.35f) * 1.4f, 0f, 1f));
            scratchRect.set(cx - halfW, frame.centerY - hPx, cx + halfW, frame.centerY + hPx);
            RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, halfW, halfW, rgb, (0.35f + 0.60f * hNorm) * win * frame.effectiveOpacity, 1f);
        }
    }

    private void drawPrismShimmer(Canvas canvas, boolean isDark, boolean reduceMotion) {
        float pillW = Math.min(frame.spanX * 0.86f, 210f * frame.density), pillH = Math.min(frame.heightPx * 0.32f, 9f * frame.density);
        float left = (frame.startX + frame.endX - pillW) * 0.5f, top = frame.bounds.top + (frame.heightPx - pillH) * 0.5f, r = pillH * 0.5f;
        if (frame.glowScale > 0.01f) {
            float pad = 3.5f * frame.density;
            scratchRect.set(left - pad, top - pad, left + pillW + pad, top + pillH + pad);
            RamblerWaveformPrimitives.drawFillRoundRect(canvas, frame.glowPaint, scratchRect, r + pad, r + pad, frame.baseColor,
                    (isDark ? 0.20f : 0.12f) * Math.min(1.6f, frame.glowScale) * frame.effectiveOpacity, 0.55f);
        }
        scratchRect.set(left, top, left + pillW, top + pillH);
        RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, r, r, frame.baseColor, (isDark ? 0.30f : 0.24f) * frame.effectiveOpacity, 0.65f);
        LinearGradient shimmer = shimmerCache.get(frame.baseColor, frame.coreColor, RamblerWaveformPrimitives.toAlphaByte(0.92f * frame.effectiveOpacity, 1f));
        shimmerPaint.setShader(shimmer);
        float bandW = pillW * 0.52f;
        if (reduceMotion) drawShimmerBand(canvas, shimmer, left + (pillW - bandW) * 0.5f, bandW, r);
        else {
            float x1 = left - bandW * 0.4f + ((time * 0.72f) % 1f) * (pillW + bandW * 0.8f);
            float x2 = left - bandW * 0.4f + (1f - ((time * 0.48f + 0.37f) % 1f)) * (pillW + bandW * 0.8f);
            drawShimmerBand(canvas, shimmer, x1 - bandW * 0.5f, bandW, r);
            drawShimmerBand(canvas, shimmer, x2 - bandW * 0.375f, bandW * 0.75f, r);
        }
    }

    private void drawShimmerBand(Canvas canvas, LinearGradient shader, float tx, float scaleW, float r) {
        shimmerMatrix.setScale(scaleW, 1f); shimmerMatrix.postTranslate(tx, 0f); shader.setLocalMatrix(shimmerMatrix);
        canvas.drawRoundRect(scratchRect, r, r, shimmerPaint);
    }
}

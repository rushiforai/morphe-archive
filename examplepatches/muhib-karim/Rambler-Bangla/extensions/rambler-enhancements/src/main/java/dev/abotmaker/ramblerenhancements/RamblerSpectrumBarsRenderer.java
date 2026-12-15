package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code spectrum_bars} Listening style:
 * center-mirrored studio EQ capsules with spring-damped floating peak-hold caps.
 */
final class RamblerSpectrumBarsRenderer {
    private static final int MAX_BARS = 48;
    private static final float TAU = RamblerWaveformPrimitives.TAU;

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final Paint barPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint peakPaint = RamblerWaveformPrimitives.newFillPaint();
    private final RectF barRect = new RectF();
    private final float[] barHeight = new float[MAX_BARS];
    private final float[] barVel = new float[MAX_BARS];
    private final float[] peakLevel = new float[MAX_BARS];
    private final float[] peakHold = new float[MAX_BARS];

    private float phase = 0.0f;
    private float prevLevel = 0.0f;
    private float onsetKick = 0.0f;

    void reset() {
        phase = 0.0f;
        prevLevel = 0.0f;
        onsetKick = 0.0f;
        for (int i = 0; i < MAX_BARS; i++) {
            barHeight[i] = 0.08f;
            barVel[i] = 0.0f;
            peakLevel[i] = 0.12f;
            peakHold[i] = 0.0f;
        }
    }

    boolean draw(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, externalOpacity, false, false)) {
            return false;
        }
        float deltaLevel = Math.max(0.0f, frame.level - prevLevel);
        prevLevel = frame.level;
        if (!reduceMotion) {
            onsetKick = Math.max(onsetKick * (float) Math.exp(-10.0f * frame.dt), Math.min(0.45f, deltaLevel * 2.2f));
            phase = RamblerWaveformPrimitives.wrapPhase(phase + frame.dt * (3.2f + 4.5f * frame.level), TAU * 64.0f);
        } else {
            onsetKick = 0.0f;
        }

        float usableStartDp = Math.max(8.0f, leadingInsetDp + 6.0f);
        float usableEndDp = Math.min(frame.widthDp - 8.0f, frame.widthDp - trailingInsetDp - 6.0f);
        float usableWidthDp = Math.max(24.0f, usableEndDp - usableStartDp);

        float pitchDp = RamblerWaveformPrimitives.clamp(settings.getDotSpacingDp() * 1.95f, 4.4f, 9.2f);
        int barCount = RamblerWaveformPrimitives.clampInt((int) (usableWidthDp / pitchDp), 7, MAX_BARS);
        if ((barCount & 1) == 0 && barCount > 7) {
            barCount--;
        }
        float barWidthPx = Math.max(2.0f * frame.density, pitchDp * 0.56f * frame.density);
        float halfBarW = barWidthPx * 0.5f;
        float maxHalfBarPx = frame.heightPx * 0.38f;
        float minHalfBarPx = Math.max(1.8f * frame.density, frame.heightPx * 0.055f);
        float totalSpanPx = (barCount - 1) * pitchDp * frame.density;
        float originX = bounds.left + (usableStartDp + usableEndDp) * 0.5f * frame.density - totalSpanPx * 0.5f;

        frame.beginClipAndHalo(
                canvas, cornerRadiusPx, isDark, settings, Math.min(1.0f, frame.level + onsetKick), 1.0f, 0.0f, 1.0f);
        try {
            float halfIndex = (barCount - 1) * 0.5f;
            float stiffness = 130.0f * frame.response;
            float damping = 16.5f;

            for (int i = 0; i < barCount; i++) {
                float cxPx = originX + i * pitchDp * frame.density;
                float win = frame.scopeWindowAtPx(cxPx, Float.MIN_VALUE);
                float dist = halfIndex > 0.0f ? Math.abs(i - halfIndex) / halfIndex : 0.0f;
                float formantEnvelope = (float) Math.exp(-dist * dist * 1.95f);

                if (reduceMotion) {
                    float target = (0.12f + 0.84f * frame.level * frame.response) * (0.28f + 0.72f * formantEnvelope) * win;
                    barHeight[i] = RamblerWaveformPrimitives.clamp(target, 0.04f, 1.0f);
                    barVel[i] = 0.0f;
                    peakLevel[i] = barHeight[i];
                } else {
                    float band = 0.48f * (0.55f + 0.45f * (float) Math.sin(phase * 1.15f - dist * 5.2f))
                            + 0.34f * (0.55f + 0.45f * (float) Math.cos(phase * 2.05f + dist * 9.4f))
                            + 0.18f * (0.55f + 0.45f * (float) Math.sin(phase * 3.1f - dist * 13.0f));
                    float energy = RamblerWaveformPrimitives.clamp(
                            (0.08f + (frame.level * 0.96f + onsetKick * 0.65f) * frame.response * band) * formantEnvelope,
                            0.04f, 1.0f) * win;
                    barVel[i] += ((energy - barHeight[i]) * stiffness - barVel[i] * damping) * frame.dt;
                    barHeight[i] = RamblerWaveformPrimitives.clamp(barHeight[i] + barVel[i] * frame.dt, 0.04f, 1.0f);

                    if (barHeight[i] >= peakLevel[i]) {
                        peakLevel[i] = barHeight[i];
                        peakHold[i] = 0.20f;
                    } else if (peakHold[i] > 0.0f) {
                        peakHold[i] -= frame.dt;
                    } else {
                        peakLevel[i] = Math.max(barHeight[i], peakLevel[i] - 0.85f * frame.dt);
                    }
                }

                float hNorm = barHeight[i];
                float halfBarPx = minHalfBarPx + (maxHalfBarPx - minHalfBarPx) * hNorm;

                if (frame.glowScale > 0.01f && hNorm > 0.12f) {
                    float pad = (1.6f + 1.4f * hNorm) * frame.density;
                    barRect.set(cxPx - halfBarW - pad, frame.centerY - halfBarPx - pad,
                            cxPx + halfBarW + pad, frame.centerY + halfBarPx + pad);
                    RamblerWaveformPrimitives.drawFillRoundRect(
                            canvas, frame.glowPaint, barRect, halfBarW + pad, halfBarW + pad, frame.baseColor,
                            (isDark ? 0.24f : 0.14f) * hNorm * Math.min(1.6f, frame.glowScale) * win * frame.effectiveOpacity,
                            0.65f);
                }

                int barRgb = RamblerWaveformPrimitives.lerpRgb(frame.baseRgb, frame.coreRgb, (hNorm - 0.25f) * 1.15f);
                barRect.set(cxPx - halfBarW, frame.centerY - halfBarPx, cxPx + halfBarW, frame.centerY + halfBarPx);
                RamblerWaveformPrimitives.drawFillRoundRect(
                        canvas, barPaint, barRect, halfBarW, halfBarW, barRgb,
                        (0.40f + 0.56f * hNorm) * win * frame.effectiveOpacity, 1.0f);

                if (!reduceMotion && peakLevel[i] > hNorm + 0.04f && peakLevel[i] > 0.14f) {
                    float peakHalfPx = minHalfBarPx + (maxHalfBarPx - minHalfBarPx) * peakLevel[i];
                    float capH = Math.max(1.5f * frame.density, barWidthPx * 0.55f);
                    int pa = RamblerWaveformPrimitives.toAlphaByte(0.86f * win * frame.effectiveOpacity, 1.0f);
                    if (pa >= 2) {
                        peakPaint.setColor((pa << 24) | frame.coreColor);
                        barRect.set(cxPx - halfBarW, frame.centerY - peakHalfPx - capH - frame.density,
                                cxPx + halfBarW, frame.centerY - peakHalfPx - frame.density);
                        canvas.drawRoundRect(barRect, capH * 0.5f, capH * 0.5f, peakPaint);
                        barRect.set(cxPx - halfBarW, frame.centerY + peakHalfPx + frame.density,
                                cxPx + halfBarW, frame.centerY + peakHalfPx + capH + frame.density);
                        canvas.drawRoundRect(barRect, capH * 0.5f, capH * 0.5f, peakPaint);
                    }
                }
            }
        } finally {
            frame.endClip(canvas);
        }
        return true;
    }
}

package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

/** Zero-allocation {@link Canvas} renderer for {@code spectrum_bars}: center-mirrored studio EQ capsules with peak caps. */
final class RamblerSpectrumBarsRenderer {
    private static final int MAX_BARS = 48;
    private static final float TAU = RamblerWaveformPrimitives.TAU;

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final Paint barPaint = RamblerWaveformPrimitives.newFillPaint(), peakPaint = RamblerWaveformPrimitives.newFillPaint();
    private final RectF barRect = new RectF();
    private final float[] barHeight = new float[MAX_BARS], barVel = new float[MAX_BARS], peakLevel = new float[MAX_BARS], peakHold = new float[MAX_BARS];
    private float phase, prevLevel, onsetKick;

    void reset() {
        phase = prevLevel = onsetKick = 0f;
        for (int i = 0; i < MAX_BARS; i++) { barHeight[i] = 0.08f; barVel[i] = 0f; peakLevel[i] = 0.12f; peakHold[i] = 0f; }
    }

    boolean draw(Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx, float leadingInsetDp,
            float trailingInsetDp, float windowFadeDp, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings, float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, externalOpacity, false, false)) return false;
        float deltaLevel = Math.max(0f, frame.level - prevLevel);
        prevLevel = frame.level;
        if (!reduceMotion) {
            onsetKick = Math.max(onsetKick * (float) Math.exp(-10f * frame.dt), Math.min(0.45f, deltaLevel * 2.2f));
            phase = RamblerWaveformPrimitives.wrapPhase(phase + frame.dt * (3.2f + 4.5f * frame.level), TAU * 64f);
        } else onsetKick = 0f;

        float usableStartDp = Math.max(8f, leadingInsetDp + 6f), usableEndDp = Math.min(frame.widthDp - 8f, frame.widthDp - trailingInsetDp - 6f);
        float pitchDp = RamblerWaveformPrimitives.clamp(settings.getDotSpacingDp() * 1.95f, 4.4f, 9.2f);
        int barCount = RamblerWaveformPrimitives.clampInt((int) (Math.max(24f, usableEndDp - usableStartDp) / pitchDp), 7, MAX_BARS);
        if ((barCount & 1) == 0 && barCount > 7) barCount--;
        float barWidthPx = Math.max(2f * frame.density, pitchDp * 0.56f * frame.density), halfBarW = barWidthPx * 0.5f;
        float maxHalfBarPx = frame.heightPx * 0.38f, minHalfBarPx = Math.max(1.8f * frame.density, frame.heightPx * 0.055f);
        float originX = bounds.left + (usableStartDp + usableEndDp) * 0.5f * frame.density - (barCount - 1) * pitchDp * frame.density * 0.5f;

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, Math.min(1f, frame.level + onsetKick), 1f, 0f, 1f);
        try {
            float halfIndex = (barCount - 1) * 0.5f, stiffness = 130f * frame.response;
            for (int i = 0; i < barCount; i++) {
                float cxPx = originX + i * pitchDp * frame.density, win = frame.scopeWindowAtPx(cxPx, Float.MIN_VALUE);
                float dist = halfIndex > 0f ? Math.abs(i - halfIndex) / halfIndex : 0f;
                float formant = (float) Math.exp(-dist * dist * 1.95f);
                if (reduceMotion) {
                    barHeight[i] = RamblerWaveformPrimitives.clamp((0.12f + 0.84f * frame.level * frame.response) * (0.28f + 0.72f * formant) * win, 0.04f, 1f);
                    barVel[i] = 0f; peakLevel[i] = barHeight[i];
                } else {
                    float band = 0.48f * (0.55f + 0.45f * (float) Math.sin(phase * 1.15f - dist * 5.2f))
                            + 0.34f * (0.55f + 0.45f * (float) Math.cos(phase * 2.05f + dist * 9.4f))
                            + 0.18f * (0.55f + 0.45f * (float) Math.sin(phase * 3.1f - dist * 13f));
                    float energy = RamblerWaveformPrimitives.clamp((0.08f + (frame.level * 0.96f + onsetKick * 0.65f) * frame.response * band) * formant, 0.04f, 1f) * win;
                    barVel[i] += ((energy - barHeight[i]) * stiffness - barVel[i] * 16.5f) * frame.dt;
                    barHeight[i] = RamblerWaveformPrimitives.clamp(barHeight[i] + barVel[i] * frame.dt, 0.04f, 1f);
                    if (barHeight[i] >= peakLevel[i]) { peakLevel[i] = barHeight[i]; peakHold[i] = 0.20f; }
                    else if (peakHold[i] > 0f) peakHold[i] -= frame.dt;
                    else peakLevel[i] = Math.max(barHeight[i], peakLevel[i] - 0.85f * frame.dt);
                }
                float hNorm = barHeight[i], halfBarPx = minHalfBarPx + (maxHalfBarPx - minHalfBarPx) * hNorm;
                if (frame.glowScale > 0.01f && hNorm > 0.12f) {
                    float pad = (1.6f + 1.4f * hNorm) * frame.density;
                    barRect.set(cxPx - halfBarW - pad, frame.centerY - halfBarPx - pad, cxPx + halfBarW + pad, frame.centerY + halfBarPx + pad);
                    RamblerWaveformPrimitives.drawFillRoundRect(canvas, frame.glowPaint, barRect, halfBarW + pad, halfBarW + pad, frame.baseColor,
                            (isDark ? 0.24f : 0.14f) * hNorm * Math.min(1.6f, frame.glowScale) * win * frame.effectiveOpacity, 0.65f);
                }
                int barRgb = RamblerWaveformPrimitives.lerpRgb(frame.baseRgb, frame.coreRgb, (hNorm - 0.25f) * 1.15f);
                barRect.set(cxPx - halfBarW, frame.centerY - halfBarPx, cxPx + halfBarW, frame.centerY + halfBarPx);
                RamblerWaveformPrimitives.drawFillRoundRect(canvas, barPaint, barRect, halfBarW, halfBarW, barRgb, (0.40f + 0.56f * hNorm) * win * frame.effectiveOpacity, 1f);
                if (!reduceMotion && peakLevel[i] > hNorm + 0.04f && peakLevel[i] > 0.14f) {
                    float peakHalfPx = minHalfBarPx + (maxHalfBarPx - minHalfBarPx) * peakLevel[i], capH = Math.max(1.5f * frame.density, barWidthPx * 0.55f);
                    int pa = RamblerWaveformPrimitives.toAlphaByte(0.86f * win * frame.effectiveOpacity, 1f);
                    if (pa >= 2) {
                        peakPaint.setColor((pa << 24) | frame.coreColor);
                        barRect.set(cxPx - halfBarW, frame.centerY - peakHalfPx - capH - frame.density, cxPx + halfBarW, frame.centerY - peakHalfPx - frame.density);
                        canvas.drawRoundRect(barRect, capH * 0.5f, capH * 0.5f, peakPaint);
                        barRect.set(cxPx - halfBarW, frame.centerY + peakHalfPx + frame.density, cxPx + halfBarW, frame.centerY + peakHalfPx + capH + frame.density);
                        canvas.drawRoundRect(barRect, capH * 0.5f, capH * 0.5f, peakPaint);
                    }
                }
            }
        } finally { frame.endClip(canvas); }
        return true;
    }
}

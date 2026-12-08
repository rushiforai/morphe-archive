package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code spectrum_bars} Listening style:
 * center-mirrored studio EQ capsules with spring-damped floating peak-hold caps.
 */
final class RamblerSpectrumBarsRenderer {
    private static final int MAX_BARS = 48;
    private static final float TAU = HexDotScopeSimulation.TAU;

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint peakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final RectF barRect = new RectF();
    private final float[] clipRadii = new float[8];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] lobeScratch = new float[3];
    private final float[] barHeight = new float[MAX_BARS];
    private final float[] barVel = new float[MAX_BARS];
    private final float[] peakLevel = new float[MAX_BARS];
    private final float[] peakHold = new float[MAX_BARS];

    private float phase = 0.0f;
    private float prevLevel = 0.0f;
    private float onsetKick = 0.0f;

    RamblerSpectrumBarsRenderer() {
        barPaint.setStyle(Paint.Style.FILL);
        peakPaint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.FILL);
    }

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
            Canvas canvas,
            Rect bounds,
            float rawDensity,
            float cornerRadiusPx,
            float leadingInsetDp,
            float trailingInsetDp,
            float windowFadeDp,
            boolean isDark,
            int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds,
            float level01,
            float externalOpacity,
            boolean reduceMotion) {
        if (canvas == null || bounds == null || settings == null) {
            return false;
        }
        int widthPx = bounds.width();
        int heightPx = bounds.height();
        if (widthPx <= 8 || heightPx <= 8) {
            return false;
        }
        float density = Math.max(1.0f, rawDensity);
        float slotAlpha = HexDotScopeRenderer.resolveSlotColors(
                settings.getListeningColorValue(),
                isDark,
                themeAccent,
                false,
                baseRgb,
                coreRgb,
                hsvScratch);
        float effectiveOpacity = HexDotScopeSimulation.clamp(externalOpacity, 0.0f, 1.0f) * slotAlpha;
        if (effectiveOpacity <= 0.002f) {
            return false;
        }

        float dt = HexDotScopeSimulation.clamp(dtSeconds, 0.0f, 0.05f);
        float level = HexDotScopeSimulation.clamp(level01, 0.0f, 1.0f);
        float response = settings.getVoiceResponse();
        float deltaLevel = Math.max(0.0f, level - prevLevel);
        prevLevel = level;
        if (!reduceMotion) {
            onsetKick = Math.max(onsetKick * (float) Math.exp(-10.0f * dt), Math.min(0.45f, deltaLevel * 2.2f));
            phase += dt * (3.2f + 4.5f * level);
            if (phase > TAU * 64.0f) {
                phase -= TAU * 64.0f;
            }
        } else {
            onsetKick = 0.0f;
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float radiusDp = cornerRadiusPx / density;
        float usableStartDp = Math.max(8.0f, leadingInsetDp + 6.0f);
        float usableEndDp = Math.min(widthDp - 8.0f, widthDp - trailingInsetDp - 6.0f);
        float usableWidthDp = Math.max(24.0f, usableEndDp - usableStartDp);

        // Bar pitch derived from dotSpacingDp (denser = more slim studio bars)
        float pitchDp = HexDotScopeSimulation.clamp(settings.getDotSpacingDp() * 1.95f, 4.4f, 9.2f);
        int barCount = Math.max(7, Math.min(MAX_BARS, (int) (usableWidthDp / pitchDp)));
        if ((barCount & 1) == 0 && barCount > 7) {
            barCount--; // Odd count centers cleanly
        }
        float barWidthPx = Math.max(2.0f * density, pitchDp * 0.56f * density);
        float halfBarW = barWidthPx * 0.5f;
        float cornerR = halfBarW;
        float maxHalfBarPx = heightPx * 0.38f;
        float minHalfBarPx = Math.max(1.8f * density, heightPx * 0.055f);
        float centerY = bounds.top + heightPx * 0.5f;
        float totalSpanPx = (barCount - 1) * pitchDp * density;
        float originX = bounds.left + (usableStartDp + usableEndDp) * 0.5f * density - totalSpanPx * 0.5f;
        float glowScale = settings.getGlowIntensity();
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

        int saveCount = 0;
        boolean clipped = cornerRadiusPx > 0.5f;
        if (clipped) {
            saveCount = HexDotScopeRenderer.clipBottomRoundedCorners(
                    canvas, bounds, cornerRadiusPx, clipPath, clipRect, clipRadii);
        }
        try {
            if (settings.isIosHaloGlow() && glowScale > 0.01f) {
                HexDotScopeRenderer.drawIosEdgeLobes(
                        canvas, bounds, density, widthDp, heightDp,
                        leadingInsetDp, trailingInsetDp, isDark,
                        Math.min(1.0f, level + onsetKick), 1.0f, 0.0f, glowScale, effectiveOpacity,
                        baseRgb, coreRgb, lobeScratch, glowPaint);
            }

            float halfIndex = (barCount - 1) * 0.5f;
            float stiffness = 130.0f * response;
            float damping = 16.5f;

            for (int i = 0; i < barCount; i++) {
                float cxPx = originX + i * pitchDp * density;
                float pxDp = (cxPx - bounds.left) / density - halfW;
                float win = HexDotScopeRenderer.scopeWindow(
                        pxDp, 0.0f, halfW, halfH, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp);
                float dist = halfIndex > 0.0f ? Math.abs(i - halfIndex) / halfIndex : 0.0f;
                float formantEnvelope = (float) Math.exp(-dist * dist * 1.95f);

                float target;
                if (reduceMotion) {
                    target = (0.12f + 0.84f * level * response) * (0.28f + 0.72f * formantEnvelope) * win;
                    barHeight[i] = HexDotScopeSimulation.clamp(target, 0.04f, 1.0f);
                    barVel[i] = 0.0f;
                    peakLevel[i] = barHeight[i];
                } else {
                    float bass = 0.55f + 0.45f * (float) Math.sin(phase * 1.15f - dist * 5.2f);
                    float mid = 0.55f + 0.45f * (float) Math.cos(phase * 2.05f + dist * 9.4f);
                    float presence = 0.55f + 0.45f * (float) Math.sin(phase * 3.1f - dist * 13.0f);
                    float band = 0.48f * bass + 0.34f * mid + 0.18f * presence;
                    float energy = HexDotScopeSimulation.clamp(
                            (0.08f + (level * 0.96f + onsetKick * 0.65f) * response * band) * formantEnvelope,
                            0.04f, 1.0f) * win;
                    float accel = (energy - barHeight[i]) * stiffness - barVel[i] * damping;
                    barVel[i] += accel * dt;
                    barHeight[i] = HexDotScopeSimulation.clamp(barHeight[i] + barVel[i] * dt, 0.04f, 1.0f);

                    if (barHeight[i] >= peakLevel[i]) {
                        peakLevel[i] = barHeight[i];
                        peakHold[i] = 0.20f;
                    } else if (peakHold[i] > 0.0f) {
                        peakHold[i] -= dt;
                    } else {
                        peakLevel[i] = Math.max(barHeight[i], peakLevel[i] - 0.85f * dt);
                    }
                }

                float hNorm = barHeight[i];
                float halfBarPx = minHalfBarPx + (maxHalfBarPx - minHalfBarPx) * hNorm;
                float barAlpha = HexDotScopeSimulation.clamp((0.40f + 0.56f * hNorm) * win * effectiveOpacity, 0.0f, 1.0f);

                // Behind-bar soft glow capsule
                if (glowScale > 0.01f && hNorm > 0.12f) {
                    float gAlpha = HexDotScopeSimulation.clamp(
                            (isDark ? 0.24f : 0.14f) * hNorm * Math.min(1.6f, glowScale) * win * effectiveOpacity,
                            0.0f, 0.65f);
                    int ga = Math.round(255.0f * gAlpha);
                    if (ga >= 2) {
                        float pad = (1.6f + 1.4f * hNorm) * density;
                        barRect.set(cxPx - halfBarW - pad, centerY - halfBarPx - pad,
                                cxPx + halfBarW + pad, centerY + halfBarPx + pad);
                        glowPaint.setColor((ga << 24) | baseColor);
                        canvas.drawRoundRect(barRect, cornerR + pad, cornerR + pad, glowPaint);
                    }
                }

                // Main rounded studio capsule (blends base -> core on louder bars)
                float coreMix = HexDotScopeSimulation.clamp((hNorm - 0.25f) * 1.15f, 0.0f, 1.0f);
                int barRgb = HexDotScopeRenderer.packRgb(
                        baseRgb[0] + (coreRgb[0] - baseRgb[0]) * coreMix,
                        baseRgb[1] + (coreRgb[1] - baseRgb[1]) * coreMix,
                        baseRgb[2] + (coreRgb[2] - baseRgb[2]) * coreMix);
                int ba = Math.round(255.0f * barAlpha);
                if (ba >= 2) {
                    barRect.set(cxPx - halfBarW, centerY - halfBarPx, cxPx + halfBarW, centerY + halfBarPx);
                    barPaint.setColor((ba << 24) | barRgb);
                    canvas.drawRoundRect(barRect, cornerR, cornerR, barPaint);
                }

                // Floating spring-damped peak-hold caps (top & bottom mirror)
                if (!reduceMotion && peakLevel[i] > barHeight[i] + 0.04f && peakLevel[i] > 0.14f) {
                    float peakHalfPx = minHalfBarPx + (maxHalfBarPx - minHalfBarPx) * peakLevel[i];
                    float capH = Math.max(1.5f * density, barWidthPx * 0.55f);
                    int pa = Math.round(255.0f * HexDotScopeSimulation.clamp(0.86f * win * effectiveOpacity, 0.0f, 1.0f));
                    if (pa >= 2) {
                        peakPaint.setColor((pa << 24) | coreColor);
                        barRect.set(cxPx - halfBarW, centerY - peakHalfPx - capH - density,
                                cxPx + halfBarW, centerY - peakHalfPx - density);
                        canvas.drawRoundRect(barRect, capH * 0.5f, capH * 0.5f, peakPaint);
                        barRect.set(cxPx - halfBarW, centerY + peakHalfPx + density,
                                cxPx + halfBarW, centerY + peakHalfPx + capH + density);
                        canvas.drawRoundRect(barRect, capH * 0.5f, capH * 0.5f, peakPaint);
                    }
                }
            }
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
        return true;
    }
}

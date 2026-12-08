package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code liquid_ribbon} Listening style:
 * three overlapping translucent harmonic silk ribbons plus an incandescent core crest.
 */
final class RamblerLiquidRibbonRenderer {
    private static final int SAMPLES = 56;
    private static final float TAU = HexDotScopeSimulation.TAU;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ribbonPath = new Path();
    private final Path corePath = new Path();
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final float[] clipRadii = new float[8];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] lobeScratch = new float[3];
    private final float[] xs = new float[SAMPLES];
    private final float[] ys = new float[SAMPLES];

    private float phase = 0.0f;
    private float envelope = 0.14f;
    private float secondaryEnv = 0.10f;

    RamblerLiquidRibbonRenderer() {
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
    }

    void reset() {
        phase = 0.0f;
        envelope = 0.14f;
        secondaryEnv = 0.10f;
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
        float response = settings.getVoiceResponse();
        float level = HexDotScopeSimulation.clamp(level01, 0.0f, 1.0f);
        float targetEnv = HexDotScopeSimulation.clamp(0.12f + level * 0.92f * response, 0.10f, 1.15f);
        if (reduceMotion) {
            envelope = targetEnv;
            secondaryEnv = targetEnv * 0.72f;
        } else {
            float rate = targetEnv > envelope ? (16.0f * response) : 7.0f;
            float k = 1.0f - (float) Math.exp(-rate * dt);
            envelope += (targetEnv - envelope) * k;
            secondaryEnv += (envelope - secondaryEnv) * (1.0f - (float) Math.exp(-5.0f * dt));
            phase += dt * (2.6f + 3.4f * envelope);
            if (phase > TAU * 64.0f) {
                phase -= TAU * 64.0f;
            }
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float radiusDp = cornerRadiusPx / density;
        float centerY = bounds.top + heightPx * 0.5f;
        float maxAmpPx = heightPx * 0.34f;
        float spacingNorm = (settings.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        float freqScale = 1.35f - 0.55f * HexDotScopeSimulation.clamp(spacingNorm, 0.0f, 1.0f);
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
                        envelope, 1.0f, 0.0f, glowScale, effectiveOpacity,
                        baseRgb, coreRgb, lobeScratch, glowPaint);
            }

            float startX = bounds.left + Math.max(0.0f, leadingInsetDp) * density;
            float endX = bounds.right - Math.max(0.0f, trailingInsetDp) * density;
            if (endX <= startX + 8.0f) {
                startX = bounds.left;
                endX = bounds.right;
            }
            float spanX = endX - startX;

            // Three overlapping translucent silk ribbons (back -> mid -> front)
            for (int layer = 0; layer < 3; layer++) {
                float layerAmp = (layer == 0 ? 0.96f : (layer == 1 ? 0.72f : 0.52f)) * maxAmpPx;
                float layerFreq = (layer == 0 ? 2.1f : (layer == 1 ? 3.0f : 4.1f)) * freqScale;
                float layerPhase = reduceMotion
                        ? (layer * 0.85f)
                        : (phase * (layer == 0 ? 1.0f : (layer == 1 ? -0.78f : 1.32f)) + layer * 1.4f);
                float layerEnv = layer == 1 ? secondaryEnv : envelope;
                float ribbonThicknessPx = (2.2f + (2 - layer) * 1.6f + 3.2f * layerEnv) * density
                        * (0.85f + 0.3f * spacingNorm);

                for (int i = 0; i < SAMPLES; i++) {
                    float u = i / (float) (SAMPLES - 1);
                    float xPx = startX + u * spanX;
                    float pxDp = (xPx - bounds.left) / density - halfW;
                    float win = HexDotScopeRenderer.scopeWindow(
                            pxDp, 0.0f, halfW, halfH, radiusDp,
                            leadingInsetDp, trailingInsetDp, windowFadeDp);
                    float centered = (u - 0.5f) * 2.0f;
                    float bell = (float) Math.exp(-centered * centered * 2.1f) * win;
                    float w1 = (float) Math.sin(u * TAU * layerFreq + layerPhase);
                    float w2 = 0.42f * (float) Math.sin(u * TAU * (layerFreq * 1.65f) - layerPhase * 0.7f);
                    float yOff = (w1 + w2) * 0.72f * layerAmp * layerEnv * bell;
                    xs[i] = xPx;
                    ys[i] = centerY + yOff;
                }

                // Closed translucent silk ribbon band around centerline
                ribbonPath.rewind();
                ribbonPath.moveTo(xs[0], centerY);
                for (int i = 1; i < SAMPLES; i++) {
                    float u = i / (float) (SAMPLES - 1);
                    float taper = (float) Math.sin(u * Math.PI);
                    float halfThick = ribbonThicknessPx * (0.20f + 0.80f * taper);
                    float prevX = xs[i - 1];
                    float prevU = (i - 1) / (float) (SAMPLES - 1);
                    float prevTaper = (float) Math.sin(prevU * Math.PI);
                    float prevThick = ribbonThicknessPx * (0.20f + 0.80f * prevTaper);
                    ribbonPath.quadTo(
                            prevX, ys[i - 1] - prevThick,
                            (prevX + xs[i]) * 0.5f, ((ys[i - 1] - prevThick) + (ys[i] - halfThick)) * 0.5f);
                }
                ribbonPath.lineTo(xs[SAMPLES - 1], centerY);
                for (int i = SAMPLES - 2; i >= 0; i--) {
                    float u = i / (float) (SAMPLES - 1);
                    float taper = (float) Math.sin(u * Math.PI);
                    float halfThick = ribbonThicknessPx * (0.20f + 0.80f * taper);
                    float nextX = xs[i + 1];
                    float nextU = (i + 1) / (float) (SAMPLES - 1);
                    float nextTaper = (float) Math.sin(nextU * Math.PI);
                    float nextThick = ribbonThicknessPx * (0.20f + 0.80f * nextTaper);
                    ribbonPath.quadTo(
                            nextX, ys[i + 1] + nextThick,
                            (nextX + xs[i]) * 0.5f, ((ys[i + 1] + nextThick) + (ys[i] + halfThick)) * 0.5f);
                }
                ribbonPath.close();

                float layerOpacity = (layer == 0 ? 0.24f : (layer == 1 ? 0.30f : 0.36f))
                        * (0.65f + 0.35f * Math.min(1.6f, glowScale))
                        * effectiveOpacity;
                int fillAlpha = Math.round(255.0f * HexDotScopeSimulation.clamp(layerOpacity, 0.0f, 0.85f));
                if (fillAlpha >= 2) {
                    fillPaint.setColor((fillAlpha << 24) | (layer == 2 ? coreColor : baseColor));
                    canvas.drawPath(ribbonPath, fillPaint);
                }

                // Store primary strand as incandescent core crest
                if (layer == 0) {
                    corePath.rewind();
                    corePath.moveTo(xs[0], ys[0]);
                    for (int i = 1; i < SAMPLES; i++) {
                        corePath.quadTo(
                                xs[i - 1], ys[i - 1],
                                (xs[i - 1] + xs[i]) * 0.5f, (ys[i - 1] + ys[i]) * 0.5f);
                    }
                    corePath.lineTo(xs[SAMPLES - 1], ys[SAMPLES - 1]);
                }
            }

            // Soft bloom stroke along primary crest
            if (glowScale > 0.01f) {
                float bloomAlpha = HexDotScopeSimulation.clamp(
                        (isDark ? 0.26f : 0.16f) * Math.min(1.8f, glowScale) * effectiveOpacity,
                        0.0f, 0.72f);
                int a = Math.round(255.0f * bloomAlpha);
                if (a >= 2) {
                    strokePaint.setColor((a << 24) | baseColor);
                    strokePaint.setStrokeWidth((4.2f + 2.5f * envelope) * density);
                    canvas.drawPath(corePath, strokePaint);
                }
            }

            // Crisp incandescent core spline
            int coreAlpha = Math.round(255.0f * HexDotScopeSimulation.clamp(0.92f * effectiveOpacity, 0.0f, 1.0f));
            if (coreAlpha >= 2) {
                strokePaint.setColor((coreAlpha << 24) | coreColor);
                strokePaint.setStrokeWidth((1.5f + 0.9f * spacingNorm) * density);
                canvas.drawPath(corePath, strokePaint);
            }
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
        return true;
    }
}

package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code aurora_wave} Listening style:
 * four flowing Gaussian aurora light curtains painted with a cached horizontal
 * {@link LinearGradient} + {@link Matrix}, crowned by a crisp horizon spline.
 */
final class RamblerAuroraWaveRenderer {
    private static final int SAMPLES = 48;
    private static final float TAU = HexDotScopeSimulation.TAU;

    private final Paint curtainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint horizonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path curtainPath = new Path();
    private final Path horizonPath = new Path();
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final float[] clipRadii = new float[8];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] lobeScratch = new float[3];
    private final int[] gradColors = new int[5];
    private final float[] gradPositions = {0.0f, 0.22f, 0.50f, 0.78f, 1.0f};

    private LinearGradient cachedGradient;
    private int cachedBaseRgb = -1;
    private int cachedCoreRgb = -1;
    private int cachedAlphaByte = -1;

    private float drift = 0.0f;
    private float swell = 0.16f;

    RamblerAuroraWaveRenderer() {
        curtainPaint.setStyle(Paint.Style.FILL);
        horizonPaint.setStyle(Paint.Style.STROKE);
        horizonPaint.setStrokeCap(Paint.Cap.ROUND);
        horizonPaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
    }

    void reset() {
        drift = 0.0f;
        swell = 0.16f;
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
        float targetSwell = HexDotScopeSimulation.clamp(0.16f + level * 0.88f * response, 0.12f, 1.15f);
        if (reduceMotion) {
            swell = targetSwell;
        } else {
            float k = 1.0f - (float) Math.exp(-(targetSwell > swell ? 11.0f * response : 4.8f) * dt);
            swell += (targetSwell - swell) * k;
            drift += dt * (1.35f + 2.15f * swell);
            if (drift > TAU * 64.0f) {
                drift -= TAU * 64.0f;
            }
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float radiusDp = cornerRadiusPx / density;
        float glowScale = settings.getGlowIntensity();
        float spacingNorm = (settings.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

        float startX = bounds.left + Math.max(0.0f, leadingInsetDp) * density;
        float endX = bounds.right - Math.max(0.0f, trailingInsetDp) * density;
        if (endX <= startX + 8.0f) {
            startX = bounds.left;
            endX = bounds.right;
        }
        float spanX = endX - startX;
        float centerY = bounds.top + heightPx * 0.52f;
        float liftScale = 0.68f + 0.32f * Math.min(1.6f, glowScale);

        int alphaByte = Math.round(255.0f * HexDotScopeSimulation.clamp(
                (isDark ? 0.34f : 0.24f) * liftScale * effectiveOpacity, 0.0f, 0.78f));
        if (cachedGradient == null
                || cachedBaseRgb != baseColor
                || cachedCoreRgb != coreColor
                || cachedAlphaByte != alphaByte) {
            int midAlpha = Math.round(alphaByte * 0.72f);
            gradColors[0] = baseColor; // alpha 0
            gradColors[1] = (midAlpha << 24) | baseColor;
            gradColors[2] = (alphaByte << 24) | coreColor;
            gradColors[3] = (midAlpha << 24) | baseColor;
            gradColors[4] = baseColor; // alpha 0
            cachedGradient = new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    gradColors, gradPositions, Shader.TileMode.CLAMP);
            cachedBaseRgb = baseColor;
            cachedCoreRgb = coreColor;
            cachedAlphaByte = alphaByte;
        }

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
                        swell, 1.0f, 0.0f, glowScale, effectiveOpacity,
                        baseRgb, coreRgb, lobeScratch, glowPaint);
            }

            // 4 overlapping flowing aurora swells
            if (alphaByte >= 2) {
                for (int layer = 0; layer < 4; layer++) {
                    float layerScale = 1.0f - layer * 0.16f;
                    float layerFreq = (1.35f + layer * 0.65f) * (1.25f - 0.40f * spacingNorm);
                    float layerDrift = reduceMotion
                            ? (layer * 0.9f)
                            : (drift * (layer % 2 == 0 ? 1.0f : -0.74f) + layer * 1.55f);
                    float maxCurtainPx = heightPx * (0.28f + 0.14f * layerScale) * swell * liftScale;
                    float shiftU = reduceMotion ? 0.0f : 0.12f * (float) Math.sin(layerDrift * 0.55f);

                    shaderMatrix.reset();
                    shaderMatrix.setScale(spanX * (0.88f + 0.12f * layerScale), 1.0f);
                    shaderMatrix.postTranslate(startX + shiftU * spanX, 0.0f);
                    cachedGradient.setLocalMatrix(shaderMatrix);
                    curtainPaint.setShader(cachedGradient);

                    curtainPath.rewind();
                    curtainPath.moveTo(startX, centerY);
                    for (int i = 0; i < SAMPLES; i++) {
                        float u = i / (float) (SAMPLES - 1);
                        float xPx = startX + u * spanX;
                        float pxDp = (xPx - bounds.left) / density - halfW;
                        float win = HexDotScopeRenderer.scopeWindow(
                                pxDp, 0.0f, halfW, halfH, radiusDp,
                                leadingInsetDp, trailingInsetDp, windowFadeDp);
                        float c = (u - 0.5f) * 2.0f;
                        float env = (float) Math.exp(-c * c * (1.45f + layer * 0.35f)) * win;
                        float ridge = 0.55f + 0.45f * (float) Math.cos(u * TAU * layerFreq + layerDrift);
                        float yTop = centerY - maxCurtainPx * ridge * env;
                        curtainPath.lineTo(xPx, yTop);
                    }
                    for (int i = SAMPLES - 1; i >= 0; i--) {
                        float u = i / (float) (SAMPLES - 1);
                        float xPx = startX + u * spanX;
                        float pxDp = (xPx - bounds.left) / density - halfW;
                        float win = HexDotScopeRenderer.scopeWindow(
                                pxDp, 0.0f, halfW, halfH, radiusDp,
                                leadingInsetDp, trailingInsetDp, windowFadeDp);
                        float c = (u - 0.5f) * 2.0f;
                        float env = (float) Math.exp(-c * c * 1.9f) * win;
                        float yBot = centerY + maxCurtainPx * 0.42f * env;
                        curtainPath.lineTo(xPx, yBot);
                    }
                    curtainPath.close();
                    canvas.drawPath(curtainPath, curtainPaint);
                }
            }

            // Razor-sharp luminous horizon core spline
            horizonPath.rewind();
            for (int i = 0; i < SAMPLES; i++) {
                float u = i / (float) (SAMPLES - 1);
                float xPx = startX + u * spanX;
                float pxDp = (xPx - bounds.left) / density - halfW;
                float win = HexDotScopeRenderer.scopeWindow(
                        pxDp, 0.0f, halfW, halfH, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp);
                float c = (u - 0.5f) * 2.0f;
                float env = (float) Math.exp(-c * c * 2.2f) * win;
                float ripple = reduceMotion
                        ? 0.0f
                        : (float) Math.sin(u * TAU * 2.4f + drift * 1.4f);
                float y = centerY - ripple * heightPx * 0.14f * swell * env;
                if (i == 0) {
                    horizonPath.moveTo(xPx, y);
                } else {
                    horizonPath.lineTo(xPx, y);
                }
            }
            if (glowScale > 0.01f) {
                int haloA = Math.round(255.0f * HexDotScopeSimulation.clamp(
                        (isDark ? 0.28f : 0.18f) * Math.min(1.6f, glowScale) * effectiveOpacity,
                        0.0f, 0.7f));
                if (haloA >= 2) {
                    horizonPaint.setColor((haloA << 24) | baseColor);
                    horizonPaint.setStrokeWidth((4.0f + 2.0f * swell) * density);
                    canvas.drawPath(horizonPath, horizonPaint);
                }
            }
            int coreA = Math.round(255.0f * HexDotScopeSimulation.clamp(0.92f * effectiveOpacity, 0.0f, 1.0f));
            if (coreA >= 2) {
                horizonPaint.setColor((coreA << 24) | coreColor);
                horizonPaint.setStrokeWidth((1.4f + 0.6f * spacingNorm) * density);
                canvas.drawPath(horizonPath, horizonPaint);
            }
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
        return true;
    }
}

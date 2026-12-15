package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code aurora_wave} Listening style:
 * four flowing Gaussian aurora light curtains with a cached horizontal gradient and horizon spline.
 */
final class RamblerAuroraWaveRenderer {
    private static final int SAMPLES = 48;
    private static final float TAU = RamblerWaveformPrimitives.TAU;
    private static final float[] GRAD_POS = {0.0f, 0.22f, 0.50f, 0.78f, 1.0f};

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final RamblerWaveformPrimitives.SymmetricLinearCache gradCache =
            new RamblerWaveformPrimitives.SymmetricLinearCache(GRAD_POS, 0.72f);
    private final Paint curtainPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint horizonPaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Path curtainPath = new Path();
    private final Path horizonPath = new Path();
    private final Matrix shaderMatrix = new Matrix();

    private float drift = 0.0f;
    private float swell = 0.16f;

    void reset() {
        drift = 0.0f;
        swell = 0.16f;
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
        float targetSwell = RamblerWaveformPrimitives.clamp(0.16f + frame.level * 0.88f * frame.response, 0.12f, 1.15f);
        if (reduceMotion) {
            swell = targetSwell;
        } else {
            float k = 1.0f - (float) Math.exp(-(targetSwell > swell ? 11.0f * frame.response : 4.8f) * frame.dt);
            swell += (targetSwell - swell) * k;
            drift = RamblerWaveformPrimitives.wrapPhase(drift + frame.dt * (1.35f + 2.15f * swell), TAU * 64.0f);
        }

        float centerY = bounds.top + frame.heightPx * 0.52f;
        float liftScale = 0.68f + 0.32f * Math.min(1.6f, frame.glowScale);
        int alphaByte = RamblerWaveformPrimitives.toAlphaByte(
                (isDark ? 0.34f : 0.24f) * liftScale * frame.effectiveOpacity, 0.78f);
        LinearGradient grad = alphaByte >= 2 ? gradCache.get(frame.baseColor, frame.coreColor, alphaByte) : null;

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, swell, 1.0f, 0.0f, 1.0f);
        try {
            if (grad != null) {
                for (int layer = 0; layer < 4; layer++) {
                    float layerScale = 1.0f - layer * 0.16f;
                    float layerFreq = (1.35f + layer * 0.65f) * (1.25f - 0.40f * frame.spacingNorm);
                    float layerDrift = reduceMotion
                            ? (layer * 0.9f)
                            : (drift * (layer % 2 == 0 ? 1.0f : -0.74f) + layer * 1.55f);
                    float maxCurtainPx = frame.heightPx * (0.28f + 0.14f * layerScale) * swell * liftScale;
                    float shiftU = reduceMotion ? 0.0f : 0.12f * (float) Math.sin(layerDrift * 0.55f);

                    shaderMatrix.reset();
                    shaderMatrix.setScale(frame.spanX * (0.88f + 0.12f * layerScale), 1.0f);
                    shaderMatrix.postTranslate(frame.startX + shiftU * frame.spanX, 0.0f);
                    grad.setLocalMatrix(shaderMatrix);
                    curtainPaint.setShader(grad);

                    curtainPath.rewind();
                    curtainPath.moveTo(frame.startX, centerY);
                    for (int i = 0; i < SAMPLES; i++) {
                        float u = i / (float) (SAMPLES - 1);
                        float xPx = frame.startX + u * frame.spanX;
                        float win = frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                        float c = (u - 0.5f) * 2.0f;
                        float env = (float) Math.exp(-c * c * (1.45f + layer * 0.35f)) * win;
                        float ridge = 0.55f + 0.45f * (float) Math.cos(u * TAU * layerFreq + layerDrift);
                        curtainPath.lineTo(xPx, centerY - maxCurtainPx * ridge * env);
                    }
                    for (int i = SAMPLES - 1; i >= 0; i--) {
                        float u = i / (float) (SAMPLES - 1);
                        float xPx = frame.startX + u * frame.spanX;
                        float win = frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                        float c = (u - 0.5f) * 2.0f;
                        float env = (float) Math.exp(-c * c * 1.9f) * win;
                        curtainPath.lineTo(xPx, centerY + maxCurtainPx * 0.42f * env);
                    }
                    curtainPath.close();
                    canvas.drawPath(curtainPath, curtainPaint);
                }
            }

            horizonPath.rewind();
            for (int i = 0; i < SAMPLES; i++) {
                float u = i / (float) (SAMPLES - 1);
                float xPx = frame.startX + u * frame.spanX;
                float win = frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                float c = (u - 0.5f) * 2.0f;
                float env = (float) Math.exp(-c * c * 2.2f) * win;
                float ripple = reduceMotion ? 0.0f : (float) Math.sin(u * TAU * 2.4f + drift * 1.4f);
                float y = centerY - ripple * frame.heightPx * 0.14f * swell * env;
                if (i == 0) {
                    horizonPath.moveTo(xPx, y);
                } else {
                    horizonPath.lineTo(xPx, y);
                }
            }
            if (frame.glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawStrokePath(
                        canvas, horizonPaint, horizonPath, frame.baseColor,
                        (isDark ? 0.28f : 0.18f) * Math.min(1.6f, frame.glowScale) * frame.effectiveOpacity,
                        0.7f, (4.0f + 2.0f * swell) * frame.density);
            }
            RamblerWaveformPrimitives.drawStrokePath(
                    canvas, horizonPaint, horizonPath, frame.coreColor,
                    0.92f * frame.effectiveOpacity, 1.0f, (1.4f + 0.6f * frame.spacingNorm) * frame.density);
        } finally {
            frame.endClip(canvas);
        }
        return true;
    }
}

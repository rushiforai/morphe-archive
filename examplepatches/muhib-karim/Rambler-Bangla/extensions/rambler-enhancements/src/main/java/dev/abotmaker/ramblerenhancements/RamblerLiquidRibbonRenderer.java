package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code liquid_ribbon} Listening style:
 * three overlapping translucent harmonic silk ribbons plus an incandescent core crest.
 */
final class RamblerLiquidRibbonRenderer {
    private static final int SAMPLES = 56;
    private static final float TAU = RamblerWaveformPrimitives.TAU;
    private static final float[] LAYER_AMP = {0.96f, 0.72f, 0.52f};
    private static final float[] LAYER_FREQ = {2.1f, 3.0f, 4.1f};
    private static final float[] LAYER_PHASE_SPEED = {1.0f, -0.78f, 1.32f};
    private static final float[] LAYER_OPACITY = {0.24f, 0.30f, 0.36f};

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Path ribbonPath = new Path();
    private final Path corePath = new Path();
    private final float[] xs = new float[SAMPLES];
    private final float[] ys = new float[SAMPLES];
    private final float[] halfThicks = new float[SAMPLES];

    private float phase = 0.0f;
    private float envelope = 0.14f;
    private float secondaryEnv = 0.10f;

    void reset() {
        phase = 0.0f;
        envelope = 0.14f;
        secondaryEnv = 0.10f;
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
        float targetEnv = RamblerWaveformPrimitives.clamp(0.12f + frame.level * 0.92f * frame.response, 0.10f, 1.15f);
        if (reduceMotion) {
            envelope = targetEnv;
            secondaryEnv = targetEnv * 0.72f;
        } else {
            float rate = targetEnv > envelope ? (16.0f * frame.response) : 7.0f;
            envelope += (targetEnv - envelope) * (1.0f - (float) Math.exp(-rate * frame.dt));
            secondaryEnv += (envelope - secondaryEnv) * (1.0f - (float) Math.exp(-5.0f * frame.dt));
            phase = RamblerWaveformPrimitives.wrapPhase(phase + frame.dt * (2.6f + 3.4f * envelope), TAU * 64.0f);
        }

        float maxAmpPx = frame.heightPx * 0.34f;
        float freqScale = 1.35f - 0.55f * RamblerWaveformPrimitives.clamp(frame.spacingNorm, 0.0f, 1.0f);
        float glowBoost = 0.65f + 0.35f * Math.min(1.6f, frame.glowScale);
        float invMax = 1.0f / (SAMPLES - 1);

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, envelope, 1.0f, 0.0f, 1.0f);
        try {
            for (int layer = 0; layer < 3; layer++) {
                float layerAmp = LAYER_AMP[layer] * maxAmpPx;
                float layerFreq = LAYER_FREQ[layer] * freqScale;
                float layerPhase = reduceMotion ? (layer * 0.85f) : (phase * LAYER_PHASE_SPEED[layer] + layer * 1.4f);
                float layerEnv = layer == 1 ? secondaryEnv : envelope;
                float ribbonThick = (2.2f + (2 - layer) * 1.6f + 3.2f * layerEnv) * frame.density
                        * (0.85f + 0.3f * frame.spacingNorm);

                for (int i = 0; i < SAMPLES; i++) {
                    float u = i * invMax;
                    float xPx = frame.startX + u * frame.spanX;
                    float win = frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                    float centered = (u - 0.5f) * 2.0f;
                    float bell = (float) Math.exp(-centered * centered * 2.1f) * win;
                    float w1 = (float) Math.sin(u * TAU * layerFreq + layerPhase);
                    float w2 = 0.42f * (float) Math.sin(u * TAU * (layerFreq * 1.65f) - layerPhase * 0.7f);
                    xs[i] = xPx;
                    ys[i] = frame.centerY + (w1 + w2) * 0.72f * layerAmp * layerEnv * bell;
                    halfThicks[i] = ribbonThick * (0.20f + 0.80f * (float) Math.sin(u * Math.PI));
                }

                ribbonPath.rewind();
                ribbonPath.moveTo(xs[0], frame.centerY);
                for (int i = 1; i < SAMPLES; i++) {
                    float prevTop = ys[i - 1] - halfThicks[i - 1];
                    ribbonPath.quadTo(xs[i - 1], prevTop,
                            (xs[i - 1] + xs[i]) * 0.5f, (prevTop + ys[i] - halfThicks[i]) * 0.5f);
                }
                ribbonPath.lineTo(xs[SAMPLES - 1], frame.centerY);
                for (int i = SAMPLES - 2; i >= 0; i--) {
                    float nextBot = ys[i + 1] + halfThicks[i + 1];
                    ribbonPath.quadTo(xs[i + 1], nextBot,
                            (xs[i + 1] + xs[i]) * 0.5f, (nextBot + ys[i] + halfThicks[i]) * 0.5f);
                }
                ribbonPath.close();

                int fillAlpha = RamblerWaveformPrimitives.toAlphaByte(
                        LAYER_OPACITY[layer] * glowBoost * frame.effectiveOpacity, 0.85f);
                if (fillAlpha >= 2) {
                    fillPaint.setColor((fillAlpha << 24) | (layer == 2 ? frame.coreColor : frame.baseColor));
                    canvas.drawPath(ribbonPath, fillPaint);
                }
                if (layer == 0) {
                    RamblerWaveformPrimitives.buildOpenMidpointSpline(corePath, xs, ys, SAMPLES);
                }
            }

            if (frame.glowScale > 0.01f) {
                RamblerWaveformPrimitives.drawStrokePath(
                        canvas, strokePaint, corePath, frame.baseColor,
                        (isDark ? 0.26f : 0.16f) * Math.min(1.8f, frame.glowScale) * frame.effectiveOpacity,
                        0.72f, (4.2f + 2.5f * envelope) * frame.density);
            }
            RamblerWaveformPrimitives.drawStrokePath(
                    canvas, strokePaint, corePath, frame.coreColor,
                    0.92f * frame.effectiveOpacity, 1.0f, (1.5f + 0.9f * frame.spacingNorm) * frame.density);
        } finally {
            frame.endClip(canvas);
        }
        return true;
    }
}

package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import java.util.Arrays;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code voice_filament} Listening style:
 * an analog CRT phosphor spline with two fading ghost-echo trails stored in a pre-allocated ring.
 */
final class RamblerVoiceFilamentRenderer {
    private static final int TRAILS = 3;
    private static final int POINTS = 64;
    private static final float ECHO_CAPTURE_INTERVAL_S = 1.0f / 28.0f;

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Path tracePath = new Path();
    private final float[][] echoY = new float[TRAILS][POINTS];

    private int headSlot;
    private boolean initialized;
    private float echoAccum;
    private float phase;
    private float envelope = 0.08f;

    void reset() {
        headSlot = 0;
        initialized = false;
        echoAccum = 0.0f;
        phase = 0.0f;
        envelope = 0.08f;
        for (int t = 0; t < TRAILS; t++) {
            Arrays.fill(echoY[t], 0.0f);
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
        float targetEnv = RamblerWaveformPrimitives.clamp(0.06f + frame.level * 0.96f * frame.response, 0.05f, 1.15f);
        if (reduceMotion) {
            envelope = targetEnv;
        } else {
            float k = 1.0f - (float) Math.exp(-(targetEnv > envelope ? 20.0f * frame.response : 8.5f) * frame.dt);
            envelope += (targetEnv - envelope) * k;
            phase = RamblerWaveformPrimitives.wrapPhase(
                    phase + frame.dt * (4.2f + 6.5f * envelope), RamblerWaveformPrimitives.TAU * 64.0f);
            echoAccum += frame.dt;
            if (echoAccum >= ECHO_CAPTURE_INTERVAL_S) {
                echoAccum -= ECHO_CAPTURE_INTERVAL_S;
                headSlot = (headSlot + 1) % TRAILS;
            }
        }

        float freq = 3.2f - 1.1f * RamblerWaveformPrimitives.clamp(frame.spacingNorm, 0.0f, 1.0f);
        float strokeBasePx = (1.35f + 0.95f * frame.spacingNorm) * frame.density;
        float maxDeflectPx = frame.heightPx * 0.38f;

        float[] liveY = echoY[headSlot];
        for (int i = 0; i < POINTS; i++) {
            float u = i / (float) (POINTS - 1);
            float win = frame.scopeWindowAtPx(frame.startX + u * frame.spanX, Float.MIN_VALUE);
            float c = (u - 0.5f) * 2.0f;
            float bell = (float) Math.exp(-c * c * 2.35f) * win;
            float sig;
            if (reduceMotion) {
                sig = (float) Math.sin(u * RamblerWaveformPrimitives.TAU * 2.0f) * envelope * bell;
            } else {
                float tau = RamblerWaveformPrimitives.TAU;
                float h1 = (float) Math.sin(u * tau * freq + phase);
                float h2 = 0.45f * (float) Math.sin(u * tau * (freq * 2.13f) - phase * 1.45f);
                float h3 = 0.22f * (float) Math.cos(u * tau * (freq * 3.41f) + phase * 0.82f);
                sig = (h1 + h2 + h3) * 0.64f * envelope * bell;
            }
            liveY[i] = sig * maxDeflectPx;
        }
        if (!initialized) {
            for (int t = 0; t < TRAILS; t++) {
                if (t != headSlot) {
                    System.arraycopy(liveY, 0, echoY[t], 0, POINTS);
                }
            }
            initialized = true;
        }

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, envelope, 1.0f, 0.0f, 1.0f);
        try {
            if (!reduceMotion) {
                for (int age = TRAILS - 1; age >= 1; age--) {
                    buildSplinePath(frame.startX, frame.spanX, frame.centerY, echoY[(headSlot - age + TRAILS) % TRAILS]);
                    RamblerWaveformPrimitives.drawStrokePath(
                            canvas, strokePaint, tracePath, frame.baseColor,
                            (age == 2 ? 0.14f : 0.28f) * frame.effectiveOpacity, 0.7f,
                            strokeBasePx * (age == 2 ? 0.85f : 1.0f));
                }
            }
            buildSplinePath(frame.startX, frame.spanX, frame.centerY, liveY);
            if (frame.glowScale > 0.01f) {
                float gMult = Math.min(1.8f, frame.glowScale) * frame.effectiveOpacity;
                RamblerWaveformPrimitives.drawStrokePath(
                        canvas, strokePaint, tracePath, frame.baseColor,
                        (isDark ? 0.16f : 0.10f) * gMult, 0.55f, strokeBasePx * 4.4f);
                RamblerWaveformPrimitives.drawStrokePath(
                        canvas, strokePaint, tracePath, frame.baseColor,
                        (isDark ? 0.34f : 0.22f) * gMult, 0.75f, strokeBasePx * 2.2f);
            }
            RamblerWaveformPrimitives.drawStrokePath(
                    canvas, strokePaint, tracePath, frame.coreColor,
                    0.96f * frame.effectiveOpacity, 1.0f, strokeBasePx);
        } finally {
            frame.endClip(canvas);
        }
        return true;
    }

    private void buildSplinePath(float startX, float spanX, float centerY, float[] ys) {
        tracePath.rewind();
        tracePath.moveTo(startX, centerY + ys[0]);
        float inv = 1.0f / (POINTS - 1);
        for (int i = 1; i < POINTS; i++) {
            float prevX = startX + (i - 1) * inv * spanX;
            float currX = startX + i * inv * spanX;
            float prevY = centerY + ys[i - 1];
            float currY = centerY + ys[i];
            tracePath.quadTo(prevX, prevY, (prevX + currX) * 0.5f, (prevY + currY) * 0.5f);
        }
        tracePath.lineTo(startX + spanX, centerY + ys[POINTS - 1]);
    }
}

package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import java.util.Arrays;

/** Zero-allocation {@link Canvas} renderer for {@code voice_filament}: CRT phosphor spline with dual ghost-echo trails. */
final class RamblerVoiceFilamentRenderer {
    private static final int TRAILS = 3, POINTS = 64;
    private static final float ECHO_CAPTURE_INTERVAL_S = 1.0f / 28.0f;

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Path tracePath = new Path();
    private final float[][] echoY = new float[TRAILS][POINTS];
    private final float[] xs = new float[POINTS], ysScratch = new float[POINTS];
    private int headSlot;
    private boolean initialized;
    private float echoAccum, phase, envelope = 0.08f;

    void reset() {
        headSlot = 0; initialized = false; echoAccum = phase = 0f; envelope = 0.08f;
        for (int t = 0; t < TRAILS; t++) Arrays.fill(echoY[t], 0f);
    }

    boolean draw(Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx, float leadingInsetDp,
            float trailingInsetDp, float windowFadeDp, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings, float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, externalOpacity, false, false)) return false;
        float target = RamblerWaveformPrimitives.clamp(0.06f + frame.level * 0.96f * frame.response, 0.05f, 1.15f);
        if (reduceMotion) envelope = target;
        else {
            envelope = RamblerWaveformPrimitives.expApproach(envelope, target, target > envelope ? 20f * frame.response : 8.5f, frame.dt);
            phase = RamblerWaveformPrimitives.wrapPhase(phase + frame.dt * (4.2f + 6.5f * envelope), RamblerWaveformPrimitives.TAU * 64f);
            if ((echoAccum += frame.dt) >= ECHO_CAPTURE_INTERVAL_S) { echoAccum -= ECHO_CAPTURE_INTERVAL_S; headSlot = (headSlot + 1) % TRAILS; }
        }
        float freq = 3.2f - 1.1f * RamblerWaveformPrimitives.clamp(frame.spacingNorm, 0f, 1f);
        float strokeBasePx = (1.35f + 0.95f * frame.spacingNorm) * frame.density, maxDeflectPx = frame.heightPx * 0.38f;
        float[] liveY = echoY[headSlot];
        float inv = 1f / (POINTS - 1);
        for (int i = 0; i < POINTS; i++) {
            float u = i * inv, xPx = frame.startX + u * frame.spanX;
            xs[i] = xPx;
            float bell = RamblerWaveformPrimitives.bellWindow(u, 2.35f, frame.scopeWindowAtPx(xPx, Float.MIN_VALUE));
            float sig = reduceMotion ? (float) Math.sin(u * RamblerWaveformPrimitives.TAU * 2f) * envelope * bell
                    : ((float) Math.sin(u * RamblerWaveformPrimitives.TAU * freq + phase)
                            + 0.45f * (float) Math.sin(u * RamblerWaveformPrimitives.TAU * freq * 2.13f - phase * 1.45f)
                            + 0.22f * (float) Math.cos(u * RamblerWaveformPrimitives.TAU * freq * 3.41f + phase * 0.82f)) * 0.64f * envelope * bell;
            liveY[i] = sig * maxDeflectPx;
        }
        if (!initialized) {
            for (int t = 0; t < TRAILS; t++) if (t != headSlot) System.arraycopy(liveY, 0, echoY[t], 0, POINTS);
            initialized = true;
        }

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, envelope, 1f, 0f, 1f);
        try {
            if (!reduceMotion) {
                for (int age = TRAILS - 1; age >= 1; age--) {
                    buildOffsetSpline(echoY[(headSlot - age + TRAILS) % TRAILS]);
                    RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, tracePath, frame.baseColor,
                            (age == 2 ? 0.14f : 0.28f) * frame.effectiveOpacity, 0.7f, strokeBasePx * (age == 2 ? 0.85f : 1f));
                }
            }
            buildOffsetSpline(liveY);
            if (frame.glowScale > 0.01f) {
                float gm = Math.min(1.8f, frame.glowScale) * frame.effectiveOpacity;
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, tracePath, frame.baseColor, (isDark ? 0.16f : 0.10f) * gm, 0.55f, strokeBasePx * 4.4f);
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, tracePath, frame.baseColor, (isDark ? 0.34f : 0.22f) * gm, 0.75f, strokeBasePx * 2.2f);
            }
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, tracePath, frame.coreColor, 0.96f * frame.effectiveOpacity, 1f, strokeBasePx);
        } finally { frame.endClip(canvas); }
        return true;
    }

    private void buildOffsetSpline(float[] offsets) {
        for (int i = 0; i < POINTS; i++) ysScratch[i] = frame.centerY + offsets[i];
        RamblerWaveformPrimitives.buildOpenMidpointSpline(tracePath, xs, ysScratch, POINTS);
    }
}

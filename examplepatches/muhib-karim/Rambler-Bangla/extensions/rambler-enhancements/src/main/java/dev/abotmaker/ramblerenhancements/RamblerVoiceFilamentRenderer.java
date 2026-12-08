package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code voice_filament} Listening style:
 * a razor-sharp analog CRT phosphor spline with two fading ghost-echo trails stored in a
 * pre-allocated {@code float[3][64]} ring buffer.
 */
final class RamblerVoiceFilamentRenderer {
    private static final int TRAILS = 3;
    private static final int POINTS = 64;
    private static final float TAU = HexDotScopeSimulation.TAU;
    private static final float ECHO_CAPTURE_INTERVAL_S = 1.0f / 28.0f;

    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tracePath = new Path();
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final float[] clipRadii = new float[8];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] lobeScratch = new float[3];
    private final float[][] echoY = new float[TRAILS][POINTS];

    private int headSlot = 0;
    private boolean initialized = false;
    private float echoAccum = 0.0f;
    private float phase = 0.0f;
    private float envelope = 0.08f;

    RamblerVoiceFilamentRenderer() {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
    }

    void reset() {
        headSlot = 0;
        initialized = false;
        echoAccum = 0.0f;
        phase = 0.0f;
        envelope = 0.08f;
        for (int t = 0; t < TRAILS; t++) {
            for (int i = 0; i < POINTS; i++) {
                echoY[t][i] = 0.0f;
            }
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
        float targetEnv = HexDotScopeSimulation.clamp(0.06f + level * 0.96f * response, 0.05f, 1.15f);
        if (reduceMotion) {
            envelope = targetEnv;
        } else {
            float k = 1.0f - (float) Math.exp(-(targetEnv > envelope ? 20.0f * response : 8.5f) * dt);
            envelope += (targetEnv - envelope) * k;
            phase += dt * (4.2f + 6.5f * envelope);
            if (phase > TAU * 64.0f) {
                phase -= TAU * 64.0f;
            }
            echoAccum += dt;
            if (echoAccum >= ECHO_CAPTURE_INTERVAL_S) {
                echoAccum -= ECHO_CAPTURE_INTERVAL_S;
                headSlot = (headSlot + 1) % TRAILS;
            }
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float radiusDp = cornerRadiusPx / density;
        float spacingNorm = (settings.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        float freq = 3.2f - 1.1f * HexDotScopeSimulation.clamp(spacingNorm, 0.0f, 1.0f);
        float strokeBasePx = (1.35f + 0.95f * spacingNorm) * density;
        float glowScale = settings.getGlowIntensity();
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

        float startX = bounds.left + Math.max(0.0f, leadingInsetDp) * density;
        float endX = bounds.right - Math.max(0.0f, trailingInsetDp) * density;
        if (endX <= startX + 8.0f) {
            startX = bounds.left;
            endX = bounds.right;
        }
        float spanX = endX - startX;
        float centerY = bounds.top + heightPx * 0.5f;
        float maxDeflectPx = heightPx * 0.38f;

        float[] liveY = echoY[headSlot];
        for (int i = 0; i < POINTS; i++) {
            float u = i / (float) (POINTS - 1);
            float xPx = startX + u * spanX;
            float pxDp = (xPx - bounds.left) / density - halfW;
            float win = HexDotScopeRenderer.scopeWindow(
                    pxDp, 0.0f, halfW, halfH, radiusDp,
                    leadingInsetDp, trailingInsetDp, windowFadeDp);
            float c = (u - 0.5f) * 2.0f;
            float bell = (float) Math.exp(-c * c * 2.35f) * win;
            float sig;
            if (reduceMotion) {
                sig = (float) Math.sin(u * TAU * 2.0f) * envelope * bell;
            } else {
                float h1 = (float) Math.sin(u * TAU * freq + phase);
                float h2 = 0.45f * (float) Math.sin(u * TAU * (freq * 2.13f) - phase * 1.45f);
                float h3 = 0.22f * (float) Math.cos(u * TAU * (freq * 3.41f) + phase * 0.82f);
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

            // 2 fading ghost-echo trails (oldest -> newer)
            if (!reduceMotion) {
                for (int age = TRAILS - 1; age >= 1; age--) {
                    int slot = (headSlot - age + TRAILS) % TRAILS;
                    float[] ys = echoY[slot];
                    buildSplinePath(startX, spanX, centerY, ys);
                    float echoAlpha = (age == 2 ? 0.14f : 0.28f) * effectiveOpacity;
                    int ea = Math.round(255.0f * HexDotScopeSimulation.clamp(echoAlpha, 0.0f, 0.7f));
                    if (ea >= 2) {
                        strokePaint.setColor((ea << 24) | baseColor);
                        strokePaint.setStrokeWidth(strokeBasePx * (age == 2 ? 0.85f : 1.0f));
                        canvas.drawPath(tracePath, strokePaint);
                    }
                }
            }

            // Live phosphor trace with 2-pass bloom
            buildSplinePath(startX, spanX, centerY, liveY);
            if (glowScale > 0.01f) {
                float gMult = Math.min(1.8f, glowScale);
                int outerA = Math.round(255.0f * HexDotScopeSimulation.clamp(
                        (isDark ? 0.16f : 0.10f) * gMult * effectiveOpacity, 0.0f, 0.55f));
                if (outerA >= 2) {
                    strokePaint.setColor((outerA << 24) | baseColor);
                    strokePaint.setStrokeWidth(strokeBasePx * 4.4f);
                    canvas.drawPath(tracePath, strokePaint);
                }
                int innerA = Math.round(255.0f * HexDotScopeSimulation.clamp(
                        (isDark ? 0.34f : 0.22f) * gMult * effectiveOpacity, 0.0f, 0.75f));
                if (innerA >= 2) {
                    strokePaint.setColor((innerA << 24) | baseColor);
                    strokePaint.setStrokeWidth(strokeBasePx * 2.2f);
                    canvas.drawPath(tracePath, strokePaint);
                }
            }

            int coreA = Math.round(255.0f * HexDotScopeSimulation.clamp(0.96f * effectiveOpacity, 0.0f, 1.0f));
            if (coreA >= 2) {
                strokePaint.setColor((coreA << 24) | coreColor);
                strokePaint.setStrokeWidth(strokeBasePx);
                canvas.drawPath(tracePath, strokePaint);
            }
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
        return true;
    }

    private void buildSplinePath(float startX, float spanX, float centerY, float[] ys) {
        tracePath.rewind();
        float x0 = startX;
        float y0 = centerY + ys[0];
        tracePath.moveTo(x0, y0);
        float invDenom = 1.0f / (POINTS - 1);
        for (int i = 1; i < POINTS; i++) {
            float prevX = startX + (i - 1) * invDenom * spanX;
            float currX = startX + i * invDenom * spanX;
            float prevY = centerY + ys[i - 1];
            float currY = centerY + ys[i];
            tracePath.quadTo(prevX, prevY, (prevX + currX) * 0.5f, (prevY + currY) * 0.5f);
        }
        tracePath.lineTo(startX + spanX, centerY + ys[POINTS - 1]);
    }
}

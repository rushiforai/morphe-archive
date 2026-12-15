package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Zero-allocation Android {@link Canvas} renderer for Hex by Anomaly's Android keyboard
 * scrolling 7-row dot sine waveform ({@code DotScopeView.kt}), respecting Gboard's rounded
 * header corners, button edge insets, Listening color, and minimal Hex tuning.
 */
public final class HexAndroidWaveRenderer {
    private static final float BASE_STEP_DP = 5.0f;
    private static final float BASE_RADIUS_DP = 0.95f;
    private static final float ROW_SPACING_RATIO = 0.72f;
    private static final float WAVE_FREQ = 0.55f;
    private static final float WAVE_AMPLITUDE_ROWS = 2.65f;

    private final Paint dotPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint glowPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final float[] clipRadii = new float[8];
    private final float[] listenBase = new float[3];
    private final float[] listenCore = new float[3];
    private final float[] scratchGlow = new float[3];

    public HexAndroidWaveRenderer() {
    }

    public boolean draw(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccentColor, RamblerWaveformSettings.SettingsSnapshot settings,
            HexAndroidWaveSimulation sim, float externalOpacity) {
        if (canvas == null || bounds == null || sim == null || settings == null) {
            return false;
        }
        int widthPx = bounds.width();
        int heightPx = bounds.height();
        if (widthPx <= 4 || heightPx <= 4) {
            return false;
        }
        float density = Math.max(1.0f, rawDensity);
        float colorAlpha = HexDotScopeRenderer.resolveSlotColors(
                settings.getListeningColorValue(), isDark, themeAccentColor, false, listenBase, listenCore);
        float effectiveOpacity = RamblerWaveformPrimitives.clamp(
                sim.getOpacity() * externalOpacity * colorAlpha, 0.0f, 1.0f);
        if (effectiveOpacity <= 0.002f) {
            return false;
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float radiusDp = RamblerWaveformPrimitives.clamp(
                cornerRadiusPx > 0.0f ? (cornerRadiusPx / density) : halfH, 0.0f, halfH);

        float spacingScale = settings.getDotSpacingDp() / RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP;
        float stepPx = Math.max(3.0f, BASE_STEP_DP * spacingScale * density);
        int columns = Math.max(1, (int) (widthPx / stepPx));
        float rowPitchPx = Math.max(2.0f, Math.min(stepPx * ROW_SPACING_RATIO, (heightPx - 6.0f * density) / 6.0f));
        float dotRadiusPx = Math.max(1.2f, BASE_RADIUS_DP * spacingScale * density);

        boolean clipped = cornerRadiusPx > 0.5f;
        int saveCount = clipped
                ? HexDotScopeRenderer.clipBottomRoundedCorners(canvas, bounds, cornerRadiusPx, clipPath, clipRect, clipRadii)
                : 0;
        try {
            float glowScale = settings.getGlowIntensity();
            boolean iosHalo = settings.isIosHaloGlow();
            if (iosHalo && glowScale > 0.01f) {
                HexDotScopeRenderer.drawIosEdgeLobes(
                        canvas, bounds, density, widthDp, heightDp, leadingInsetDp, trailingInsetDp, isDark,
                        sim.getCurrentLevel(), 1.0f, 0.0f, glowScale, effectiveOpacity,
                        listenBase, listenCore, scratchGlow, glowPaint);
            }

            float[] levels = sim.getLevels();
            int levelCount = levels.length;
            int tick = sim.getTick();
            float centerX = bounds.left + widthPx * 0.5f;
            float centerY = bounds.top + heightPx * 0.5f;
            int glowRgb = RamblerWaveformPrimitives.lerpRgb(listenBase, listenCore, 0.5f);
            float colStepPx = (float) widthPx / columns;

            for (int x = 0; x < columns; x++) {
                float cxPx = bounds.left + (x + 0.5f) * colStepPx;
                float cxDp = (cxPx - centerX) / density;
                float level = levels[Math.min(levelCount - 1, x * levelCount / columns)];
                float wave = level * (float) Math.sin((x + tick) * WAVE_FREQ) * WAVE_AMPLITUDE_ROWS;

                for (int y = -3; y <= 3; y++) {
                    float cyPx = centerY + y * rowPitchPx;
                    float win = HexDotScopeRenderer.scopeWindow(
                            cxDp, (cyPx - centerY) / density, halfW, halfH, radiusDp,
                            leadingInsetDp, trailingInsetDp, windowFadeDp);
                    if (win <= 0.01f) {
                        continue;
                    }
                    float edge = RamblerWaveformPrimitives.clamp(1.0f - Math.abs(y - wave), 0.0f, 1.0f);
                    float rawAlpha = (26.0f + 220.0f * edge) / 255.0f;
                    int alphaByte = RamblerWaveformPrimitives.toAlphaByte(rawAlpha * win * effectiveOpacity, 1.0f);
                    if (alphaByte < 2) {
                        continue;
                    }
                    if (glowScale > 0.01f && edge > 0.35f) {
                        float halo = (iosHalo ? 0.22f : 0.14f) * glowScale * edge * edge * win * effectiveOpacity;
                        RamblerWaveformPrimitives.drawFillCircle(
                                canvas, glowPaint, cxPx, cyPx, dotRadiusPx * (iosHalo ? 2.5f : 2.1f), glowRgb, halo, 0.75f);
                    }
                    dotPaint.setColor((alphaByte << 24)
                            | RamblerWaveformPrimitives.lerpRgb(listenBase, listenCore, edge * edge * 0.75f));
                    canvas.drawCircle(cxPx, cyPx, dotRadiusPx, dotPaint);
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

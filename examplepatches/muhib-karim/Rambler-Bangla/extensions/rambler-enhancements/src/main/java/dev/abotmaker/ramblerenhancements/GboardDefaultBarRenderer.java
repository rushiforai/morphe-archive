package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

/** Stand-in for Gboard's Rambler light bar on Android 10-12: feathered rounded band that widens with speech level. */
final class GboardDefaultBarRenderer {
    private static final int[] GLIF_STOPS = {
            0xFF3186FF, 0xFF9378FF, 0xFFF96BD6, 0xFFFC413F, 0xFFFF6B2B, 0xFFFEC700,
            0xFFFFDB0F, 0xFF88DE42, 0xFF0EBC5F, 0xFF00A9BB, 0xFF3C90FF,
    };
    private static final float[] GLIF_POSITIONS = {0.20f, 0.26f, 0.29f, 0.33f, 0.44f, 0.49f, 0.57f, 0.61f, 0.74f, 0.78f, 0.82f};

    private final Paint paint = RamblerWaveformPrimitives.newFillPaint();
    private final RectF rect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final int[] gradientColors = new int[GLIF_STOPS.length + 2], solidColors = new int[4];
    private final float[] gradientPositions = new float[GLIF_STOPS.length + 2], solidPositions = new float[4];
    private LinearGradient cachedShader;
    private boolean cachedGradient;
    private int cachedBaseColor, cachedAlphaByte = -1;
    private float cachedEdgeRatio = Float.NaN;

    boolean draw(Canvas canvas, Rect bounds, float rawDensity, int themeAccent, float level01, float opacity, boolean processing, boolean gradient) {
        if (canvas == null || bounds == null) return false;
        int widthPx = bounds.width(), heightPx = bounds.height();
        if (widthPx <= 8 || heightPx <= 8) return false;
        float alpha = RamblerWaveformPrimitives.clamp(opacity, 0f, 1f);
        if (alpha <= 0.002f) return false;
        float density = Math.max(1f, rawDensity), fullWidth = widthPx - 8f * density;
        if (fullWidth <= 4f) return false;

        float bandHeight = Math.min(heightPx * 0.42f, 10f * density), corner = bandHeight * 0.5f;
        float bandWidth = Math.max(Math.min(fullWidth, 26f * density), fullWidth * (processing ? 0.55f : (0.18f + 0.82f * RamblerWaveformPrimitives.clamp(level01, 0f, 1f))));
        float left = bounds.left + (widthPx - bandWidth) * 0.5f, top = bounds.top + (heightPx - bandHeight) * 0.5f;
        rect.set(left, top, left + bandWidth, top + bandHeight);

        int base = processing ? RamblerWaveformPrimitives.blendColor(themeAccent | 0xFF000000, 0xFFFFFFFF, 0.18f) : themeAccent;
        float edge = Math.min(0.45f, Math.max(2f, Math.min(bandWidth * 0.18f, 16f * density)) / Math.max(1f, bandWidth));
        int alphaByte = Math.round(255f * alpha);

        if (cachedShader == null || cachedGradient != gradient || cachedBaseColor != base || cachedAlphaByte != alphaByte
                || Float.isNaN(cachedEdgeRatio) || Math.abs(edge - cachedEdgeRatio) > 0.002f) {
            int clear = RamblerWaveformPrimitives.withAlpha(base, 0);
            if (gradient) {
                gradientColors[0] = clear; gradientPositions[0] = 0f;
                for (int i = 0; i < GLIF_STOPS.length; i++) {
                    gradientColors[i + 1] = RamblerWaveformPrimitives.withAlpha(GLIF_STOPS[i], alphaByte);
                    gradientPositions[i + 1] = edge + (1f - 2f * edge) * GLIF_POSITIONS[i];
                }
                gradientColors[gradientColors.length - 1] = clear; gradientPositions[gradientPositions.length - 1] = 1f;
                cachedShader = new LinearGradient(0f, 0f, 1f, 0f, gradientColors, gradientPositions, Shader.TileMode.CLAMP);
            } else {
                int solid = RamblerWaveformPrimitives.withAlpha(base, alphaByte);
                solidColors[0] = clear; solidColors[1] = solid; solidColors[2] = solid; solidColors[3] = clear;
                solidPositions[0] = 0f; solidPositions[1] = edge; solidPositions[2] = 1f - edge; solidPositions[3] = 1f;
                cachedShader = new LinearGradient(0f, 0f, 1f, 0f, solidColors, solidPositions, Shader.TileMode.CLAMP);
            }
            cachedGradient = gradient; cachedBaseColor = base; cachedAlphaByte = alphaByte; cachedEdgeRatio = edge;
        }
        shaderMatrix.setScale(Math.max(1f, bandWidth), 1f); shaderMatrix.postTranslate(rect.left, rect.top);
        cachedShader.setLocalMatrix(shaderMatrix); paint.setShader(cachedShader);
        canvas.drawRoundRect(rect, corner, corner, paint); paint.setShader(null);
        return true;
    }
}

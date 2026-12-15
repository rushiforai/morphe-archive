package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Stand-in for Gboard's own Rambler light bar on Android 10-12 (where AGSL {@code RuntimeShader}
 * is unavailable): a centred rounded band with feathered ends that widens with speech level.
 */
final class GboardDefaultBarRenderer {
    /** Gboard's own GLIF colour-wheel stops copied from its AGSL light-bar RuntimeShader. */
    private static final int[] GLIF_STOPS = {
            0xFF3186FF, 0xFF9378FF, 0xFFF96BD6, 0xFFFC413F, 0xFFFF6B2B, 0xFFFEC700,
            0xFFFFDB0F, 0xFF88DE42, 0xFF0EBC5F, 0xFF00A9BB, 0xFF3C90FF,
    };
    private static final float[] GLIF_POSITIONS = {
            0.20f, 0.26f, 0.29f, 0.33f, 0.44f, 0.49f, 0.57f, 0.61f, 0.74f, 0.78f, 0.82f,
    };

    private final Paint paint = RamblerWaveformPrimitives.newFillPaint();
    private final RectF rect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final int[] gradientColors = new int[GLIF_STOPS.length + 2];
    private final float[] gradientPositions = new float[GLIF_STOPS.length + 2];
    private final int[] solidColors = new int[4];
    private final float[] solidPositions = new float[4];

    private LinearGradient cachedShader;
    private boolean cachedGradient;
    private int cachedBaseColor;
    private int cachedAlphaByte = -1;
    private float cachedEdgeRatio = Float.NaN;

    /** @param level01 speech loudness 0..1 (0 while idle) @return true when something was drawn */
    boolean draw(
            Canvas canvas, Rect bounds, float rawDensity, int themeAccent,
            float level01, float opacity, boolean processing, boolean gradient) {
        if (canvas == null || bounds == null) {
            return false;
        }
        int widthPx = bounds.width();
        int heightPx = bounds.height();
        if (widthPx <= 8 || heightPx <= 8) {
            return false;
        }
        float alpha = RamblerWaveformPrimitives.clamp(opacity, 0.0f, 1.0f);
        if (alpha <= 0.002f) {
            return false;
        }
        float density = Math.max(1.0f, rawDensity);
        float fullWidth = widthPx - 8.0f * density;
        if (fullWidth <= 4.0f) {
            return false;
        }

        float bandHeight = Math.min(heightPx * 0.42f, 10.0f * density);
        float corner = bandHeight * 0.5f;
        float level = RamblerWaveformPrimitives.clamp(level01, 0.0f, 1.0f);
        float bandWidth = Math.max(
                Math.min(fullWidth, 26.0f * density),
                fullWidth * (processing ? 0.55f : (0.18f + 0.82f * level)));
        float left = bounds.left + (widthPx - bandWidth) * 0.5f;
        float top = bounds.top + (heightPx - bandHeight) * 0.5f;
        rect.set(left, top, left + bandWidth, top + bandHeight);

        int base = processing
                ? RamblerWaveformPrimitives.blendColor(themeAccent | 0xFF000000, 0xFFFFFFFF, 0.18f)
                : themeAccent;
        float feather = Math.max(2.0f, Math.min(bandWidth * 0.18f, 16.0f * density));
        float edge = Math.min(0.45f, feather / Math.max(1.0f, bandWidth));
        int alphaByte = Math.round(255.0f * alpha);

        if (cachedShader == null || cachedGradient != gradient || cachedBaseColor != base
                || cachedAlphaByte != alphaByte || Float.isNaN(cachedEdgeRatio)
                || Math.abs(edge - cachedEdgeRatio) > 0.002f) {
            int clear = RamblerWaveformPrimitives.withAlpha(base, 0);
            if (gradient) {
                gradientColors[0] = clear;
                gradientPositions[0] = 0.0f;
                for (int i = 0; i < GLIF_STOPS.length; i++) {
                    gradientColors[i + 1] = RamblerWaveformPrimitives.withAlpha(GLIF_STOPS[i], alphaByte);
                    gradientPositions[i + 1] = edge + (1.0f - 2.0f * edge) * GLIF_POSITIONS[i];
                }
                gradientColors[gradientColors.length - 1] = clear;
                gradientPositions[gradientPositions.length - 1] = 1.0f;
                cachedShader = new LinearGradient(0f, 0f, 1f, 0f, gradientColors, gradientPositions, Shader.TileMode.CLAMP);
            } else {
                int solid = RamblerWaveformPrimitives.withAlpha(base, alphaByte);
                solidColors[0] = clear;
                solidColors[1] = solid;
                solidColors[2] = solid;
                solidColors[3] = clear;
                solidPositions[0] = 0.0f;
                solidPositions[1] = edge;
                solidPositions[2] = 1.0f - edge;
                solidPositions[3] = 1.0f;
                cachedShader = new LinearGradient(0f, 0f, 1f, 0f, solidColors, solidPositions, Shader.TileMode.CLAMP);
            }
            cachedGradient = gradient;
            cachedBaseColor = base;
            cachedAlphaByte = alphaByte;
            cachedEdgeRatio = edge;
        }
        shaderMatrix.setScale(Math.max(1.0f, bandWidth), 1.0f);
        shaderMatrix.postTranslate(rect.left, rect.top);
        cachedShader.setLocalMatrix(shaderMatrix);
        paint.setShader(cachedShader);
        canvas.drawRoundRect(rect, corner, corner, paint);
        paint.setShader(null);
        return true;
    }
}

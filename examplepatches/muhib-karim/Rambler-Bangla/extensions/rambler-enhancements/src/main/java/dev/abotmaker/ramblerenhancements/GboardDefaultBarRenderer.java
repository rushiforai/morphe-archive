package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Stand-in for Gboard's own Rambler light bar on Android 10-12.
 *
 * <p>Gboard's light bar is an AGSL {@code RuntimeShader}, which only exists on Android 13+. Below
 * that, "Gboard Default" had nothing to draw at all, so choosing it on an Android 12 phone showed an
 * empty strip. This renderer approximates the stock bar: a centred rounded band with feathered ends
 * that widens with the speech level, so the option behaves the same everywhere.</p>
 */
final class GboardDefaultBarRenderer {
    /**
     * Gboard's own "GLIF" colour-wheel stops, copied from the light-bar AGSL source
     * ({@code getGradientColor} in the RuntimeShader program): blue, purple, pink, red, orange,
     * yellow, green, teal, blue. Used for the gradient look of the stock bar.
     */
    private static final int[] GLIF_STOPS = {
            0xFF3186FF, 0xFF9378FF, 0xFFF96BD6, 0xFFFC413F, 0xFFFF6B2B, 0xFFFEC700,
            0xFFFFDB0F, 0xFF88DE42, 0xFF0EBC5F, 0xFF00A9BB, 0xFF3C90FF,
    };
    private static final float[] GLIF_POSITIONS = {
            0.20f, 0.26f, 0.29f, 0.33f, 0.44f, 0.49f, 0.57f, 0.61f, 0.74f, 0.78f, 0.82f,
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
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

    GboardDefaultBarRenderer() {
        paint.setStyle(Paint.Style.FILL);
    }

    /**
     * @param level01 speech loudness 0..1 (0 while idle)
     * @return true when something was drawn
     */
    boolean draw(
            Canvas canvas,
            Rect bounds,
            float rawDensity,
            int themeAccent,
            float level01,
            float opacity,
            boolean processing,
            boolean gradient) {
        if (canvas == null || bounds == null) {
            return false;
        }
        int widthPx = bounds.width();
        int heightPx = bounds.height();
        if (widthPx <= 8 || heightPx <= 8) {
            return false;
        }
        float alpha = HexDotScopeSimulation.clamp(opacity, 0.0f, 1.0f);
        if (alpha <= 0.002f) {
            return false;
        }
        float density = Math.max(1.0f, rawDensity);
        float level = HexDotScopeSimulation.clamp(level01, 0.0f, 1.0f);

        // Band geometry: a thin, vertically centred bar that grows with the voice.
        float bandHeight = Math.min(heightPx * 0.42f, 10.0f * density);
        float corner = bandHeight * 0.5f;
        float fullWidth = widthPx - 8.0f * density;
        float minWidth = Math.min(fullWidth, 26.0f * density);
        float growth = processing ? 0.55f : (0.18f + 0.82f * level);
        float bandWidth = Math.max(minWidth, fullWidth * growth);
        float left = bounds.left + (widthPx - bandWidth) * 0.5f;
        float top = bounds.top + (heightPx - bandHeight) * 0.5f;
        rect.set(left, top, left + bandWidth, top + bandHeight);

        int base = processing ? blendToward(themeAccent, 0.18f) : themeAccent;
        // Feathered ends, the way the AGSL bar fades in and out instead of stopping hard.
        float feather = Math.max(2.0f, Math.min(bandWidth * 0.18f, 16.0f * density));
        int clear = withAlpha(base, 0);
        float edge = feather / Math.max(1.0f, bandWidth);
        int alphaByte = Math.round(255.0f * alpha);
        if (cachedShader == null
                || cachedGradient != gradient
                || cachedBaseColor != base
                || cachedAlphaByte != alphaByte
                || Float.isNaN(cachedEdgeRatio)
                || Math.abs(edge - cachedEdgeRatio) > 0.002f) {
            if (gradient) {
                // Same shape, painted with the GLIF colour wheel, faded at both ends.
                gradientColors[0] = clear;
                gradientPositions[0] = 0.0f;
                for (int i = 0; i < GLIF_STOPS.length; i++) {
                    gradientColors[i + 1] = withAlpha(GLIF_STOPS[i], alphaByte);
                    gradientPositions[i + 1] = edge + (1.0f - 2.0f * edge) * GLIF_POSITIONS[i];
                }
                gradientColors[gradientColors.length - 1] = clear;
                gradientPositions[gradientPositions.length - 1] = 1.0f;
                cachedShader = new LinearGradient(
                        0.0f, 0.0f, 1.0f, 0.0f,
                        gradientColors, gradientPositions, Shader.TileMode.CLAMP);
            } else {
                int solid = withAlpha(base, alphaByte);
                solidColors[0] = clear;
                solidColors[1] = solid;
                solidColors[2] = solid;
                solidColors[3] = clear;
                solidPositions[0] = 0.0f;
                solidPositions[1] = edge;
                solidPositions[2] = 1.0f - edge;
                solidPositions[3] = 1.0f;
                cachedShader = new LinearGradient(
                        0.0f, 0.0f, 1.0f, 0.0f,
                        solidColors, solidPositions, Shader.TileMode.CLAMP);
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

    private static int withAlpha(int color, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    /** Nudges a colour toward the surface so the processing bar reads as calmer than listening. */
    private static int blendToward(int color, float amount) {
        float f = HexDotScopeSimulation.clamp(amount, 0.0f, 1.0f);
        int r = Math.round(Color.red(color) * (1.0f - f) + 255.0f * f);
        int g = Math.round(Color.green(color) * (1.0f - f) + 255.0f * f);
        int b = Math.round(Color.blue(color) * (1.0f - f) + 255.0f * f);
        return Color.rgb(r, g, b);
    }
}
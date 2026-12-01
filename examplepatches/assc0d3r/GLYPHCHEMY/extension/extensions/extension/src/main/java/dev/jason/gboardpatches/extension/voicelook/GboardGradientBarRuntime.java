package dev.jason.gboardpatches.extension.voicelook;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Paints Gboard's Rambler light bar with its own GLIF colour wheel instead of the solid accent
 * colour. Called from the bar Drawable's draw(Canvas) at the exact instruction where Gboard would
 * have painted the stock band, so every visibility, fade and geometry decision stays Gboard's.
 *
 * <p>The stops are copied from the light-bar AGSL program (getGradientColor): blue, purple, pink,
 * red, orange, yellow, green, teal, blue.</p>
 */
public final class GboardGradientBarRuntime {
    private static final int[] GLIF_STOPS = {
            0xFF3186FF, 0xFF9378FF, 0xFFF96BD6, 0xFFFC413F, 0xFFFF6B2B, 0xFFFEC700,
            0xFFFFDB0F, 0xFF88DE42, 0xFF0EBC5F, 0xFF00A9BB, 0xFF3C90FF,
    };
    private static final float[] GLIF_POSITIONS = {
            0.20f, 0.26f, 0.29f, 0.33f, 0.44f, 0.49f, 0.57f, 0.61f, 0.74f, 0.78f, 0.82f,
    };

    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF RECT = new RectF();

    private GboardGradientBarRuntime() {}

    /** Draws the gradient band over the bar's bounds; harmless when there is nothing to paint. */
    public static void draw(Drawable bar, Canvas canvas) {
        if (bar == null || canvas == null) return;
        Rect bounds = bar.getBounds();
        if (bounds == null) return;
        int widthPx = bounds.width();
        int heightPx = bounds.height();
        if (widthPx <= 8 || heightPx <= 8) return;

        float density = Math.max(1.0f, canvas.getDensity());
        float bandHeight = Math.min(heightPx * 0.42f, 10.0f * density);
        float corner = bandHeight * 0.5f;
        float fullWidth = widthPx - 8.0f * density;
        if (fullWidth <= 0.0f) return;
        float minWidth = Math.min(fullWidth, 26.0f * density);
        float bandWidth = Math.max(minWidth, fullWidth * 0.86f);
        float left = bounds.left + (widthPx - bandWidth) * 0.5f;
        float top = bounds.top + (heightPx - bandHeight) * 0.5f;
        RECT.set(left, top, left + bandWidth, top + bandHeight);

        float feather = Math.max(2.0f, Math.min(bandWidth * 0.18f, 16.0f * density));
        float edge = feather / Math.max(1.0f, bandWidth);
        int clear = 0x00FFFFFF;
        int[] colors = new int[GLIF_STOPS.length + 2];
        float[] positions = new float[GLIF_STOPS.length + 2];
        colors[0] = clear;
        positions[0] = 0.0f;
        for (int i = 0; i < GLIF_STOPS.length; i++) {
            colors[i + 1] = GLIF_STOPS[i];
            positions[i + 1] = edge + (1.0f - 2.0f * edge) * GLIF_POSITIONS[i];
        }
        colors[colors.length - 1] = clear;
        positions[positions.length - 1] = 1.0f;

        PAINT.setStyle(Paint.Style.FILL);
        PAINT.setShader(new LinearGradient(
                RECT.left, RECT.top, RECT.right, RECT.top,
                colors, positions, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(RECT, corner, corner, PAINT);
        PAINT.setShader(null);
    }
}
package app.southstar21.extension.shared.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * The resting pill as a small piece of glass: a soft shadow under it, a body lit from above,
 * a gloss band over the upper half and a bright rim along the top edge.
 */
public final class GlassyCapsule {
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gloss = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF glossRect = new RectF();
    private final Matrix matrix = new Matrix();

    private LinearGradient bodyShader, glossShader, rimShader;
    private float shadersAlpha = -1f;
    private boolean shadersDark;

    /** Draws the capsule over {@code capsule} with corner radius {@code r}, faded by {@code alpha}. */
    public void draw(Canvas canvas, RectF capsule, float r, boolean dark, float alpha, float density) {
        // Shadow, slightly below the pill.
        shadow.setColor(Color.argb(Math.round((dark ? 0x30 : 0x12) * alpha), 0, 0, 0));
        shadow.setShadowLayer(4f * density, 0f, 1.5f * density,
                Color.argb(Math.round((dark ? 0x60 : 0x30) * alpha), 0, 0, 0));
        canvas.drawRoundRect(capsule, r, r, shadow);

        // Body: lighter at the top, a little darker at the bottom.
        ensureShaders(dark, alpha);
        placeVertical(body, bodyShader, capsule.top, capsule.bottom);
        canvas.drawRoundRect(capsule, r, r, body);

        // Gloss over the upper half.
        float inset = Math.min(r * 0.45f, 6f * density);
        glossRect.set(capsule.left + inset, capsule.top + 1.5f * density, capsule.right - inset, capsule.centerY());
        float gr = glossRect.height() / 2f;
        placeVertical(gloss, glossShader, glossRect.top, glossRect.bottom);
        canvas.drawRoundRect(glossRect, gr, gr, gloss);

        // Rim: bright along the top, faint in the middle, a soft glint at the bottom.
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1f, 1f * density));
        placeVertical(rim, rimShader, capsule.top, capsule.bottom);
        float half = rim.getStrokeWidth() / 2f;
        glossRect.set(capsule.left + half, capsule.top + half, capsule.right - half, capsule.bottom - half);
        canvas.drawRoundRect(glossRect, r - half, r - half, rim);
    }

    /** Vertical unit gradients (0..1 down the shape), rebuilt only when the fade or mode changes. */
    private void ensureShaders(boolean dark, float alpha) {
        if (bodyShader != null && shadersAlpha == alpha && shadersDark == dark) return;
        shadersAlpha = alpha;
        shadersDark = dark;
        int top = dark ? Color.argb(Math.round(0x48 * alpha), 0xFF, 0xFF, 0xFF)
                : Color.argb(Math.round(0x70 * alpha), 0xFF, 0xFF, 0xFF);
        int bottom = dark ? Color.argb(Math.round(0x14 * alpha), 0xFF, 0xFF, 0xFF)
                : Color.argb(Math.round(0x22 * alpha), 0, 0, 0);
        bodyShader = new LinearGradient(0, 0, 0, 1, top, bottom, Shader.TileMode.CLAMP);
        glossShader = new LinearGradient(0, 0, 0, 1,
                Color.argb(Math.round((dark ? 0x38 : 0x60) * alpha), 0xFF, 0xFF, 0xFF),
                Color.argb(0, 0xFF, 0xFF, 0xFF), Shader.TileMode.CLAMP);
        rimShader = new LinearGradient(0, 0, 0, 1,
                new int[]{Color.argb(Math.round((dark ? 0x90 : 0xE0) * alpha), 0xFF, 0xFF, 0xFF),
                        Color.argb(Math.round(0x10 * alpha), 0xFF, 0xFF, 0xFF),
                        Color.argb(Math.round((dark ? 0x40 : 0x70) * alpha), 0xFF, 0xFF, 0xFF)},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP);
    }

    /** Puts a unit vertical gradient over {@code top} to {@code bottom} on {@code paint}. */
    private void placeVertical(Paint paint, LinearGradient g, float top, float bottom) {
        matrix.setScale(1f, bottom - top);
        matrix.postTranslate(0f, top);
        g.setLocalMatrix(matrix);
        paint.setShader(g);
    }
}

package app.aqua.extension.glass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * The skin of a glass surface: a light white tint, a frost layer for readability, and an optional
 * rim; with the GPU lens underneath it leaves a thin edge uncovered where the lens draws its
 * colour-adapting edge light.
 */
public final class GlassSkin extends Drawable {
    /** Corner radius in px; negative = full capsule. */
    public float cornerRadius = -1f;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frost = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float tintAlpha = 0.45f;
    private Integer plate = null;
    private boolean rimOn = false;
    private int contentColor = Color.WHITE;
    private float edgeInset = 0f;
    private int layerAlpha = 255;

    public GlassSkin(float density) {
        frost.setColor(Color.TRANSPARENT);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(1.3f * density);
    }

    public void setFrost(int color) { frost.setColor(color); invalidateSelf(); }
    public void setEdgeInset(float px) { edgeInset = px; invalidateSelf(); }
    public void setRim(boolean on) { rimOn = on; rebuild(); invalidateSelf(); }
    public void setContentColor(int c) { contentColor = c; rebuild(); invalidateSelf(); }
    public void setTint(float alpha, Integer plateColor) { tintAlpha = alpha; plate = plateColor; rebuild(); invalidateSelf(); }

    /** With the GPU lens (frost + edge inset) or a solid translucent frosted plate fallback. */
    public static GlassSkin forSurface(float density, boolean night, boolean lens) {
        GlassSkin s = new GlassSkin(density);
        int text = night ? Color.WHITE : 0xFF1D1F24;
        if (lens) {
            s.setTint(0.45f, null);
            s.setFrost(night ? Color.argb(110, 22, 24, 30) : Color.argb(150, 250, 250, 252));
            s.setEdgeInset(2.2f * density);
        } else {
            s.setTint(1f, night ? Color.argb(215, 27, 30, 38) : Color.argb(215, 248, 249, 251));
            s.setRim(true);
        }
        s.setContentColor(text);
        return s;
    }

    @Override
    protected void onBoundsChange(Rect bounds) { rebuild(); }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }

    private void rebuild() {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        float top = b.top, bottom = b.bottom;
        if (plate != null) {
            fill.setShader(null);
            fill.setColor(plate);
        } else {
            fill.setColor(Color.WHITE);
            fill.setShader(new LinearGradient(
                0f, top, 0f, bottom,
                Color.argb(clamp((int) (0x42 * tintAlpha)), 255, 255, 255),
                Color.argb(clamp((int) (0x1C * tintAlpha)), 255, 255, 255),
                Shader.TileMode.CLAMP
            ));
        }
        if (rimOn) {
            int base = Color.alpha(contentColor);
            int rgb = contentColor & 0x00FFFFFF;
            rim.setShader(new LinearGradient(
                0f, top, 0f, bottom,
                new int[]{
                    rgb | (clamp((int) (base * 0.55f)) << 24),
                    rgb | (clamp((int) (base * 0.07f)) << 24),
                    rgb | (clamp((int) (base * 0.40f)) << 24)
                },
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
            ));
        }
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        float maxR = Math.min(b.width(), b.height()) / 2f;
        float r = cornerRadius < 0 ? maxR : Math.min(cornerRadius, maxR);
        int layer = -1;
        if (layerAlpha < 255) layer = canvas.saveLayerAlpha(b.left, b.top, b.right, b.bottom, layerAlpha);
        rect.set(b);
        float ei = edgeInset;
        if (ei > 0f) rect.inset(ei * 0.55f, ei * 0.55f);
        float fr = Math.max(0f, r - ei * 0.55f);
        canvas.drawRoundRect(rect, fr, fr, fill);
        if (Color.alpha(frost.getColor()) > 0) canvas.drawRoundRect(rect, fr, fr, frost);
        if (rimOn) {
            rect.set(b);
            float rh = rim.getStrokeWidth() / 2f;
            rect.inset(rh, rh);
            canvas.drawRoundRect(rect, Math.max(0f, r - rh), Math.max(0f, r - rh), rim);
        }
        if (layer >= 0) canvas.restoreToCount(layer);
    }

    @Override public void setAlpha(int alpha) { layerAlpha = alpha; invalidateSelf(); }
    @Override public int getAlpha() { return layerAlpha; }
    @Override public void setColorFilter(ColorFilter cf) { fill.setColorFilter(cf); frost.setColorFilter(cf); }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

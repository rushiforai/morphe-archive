package app.laftel.extension.shared;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/**
 * The round face of the patches' floating buttons with a glyph on it: dark with a white glyph, or, on a
 * page in Laftel's light theme ({@link #setDark}), the other way round.
 */
public abstract class RoundIcon extends Drawable {

    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final float density;
    private int alpha = 255;
    private boolean dark = true;

    protected RoundIcon(float density) {
        this.density = density;
    }

    public void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        invalidateSelf();
    }

    /** The glyph's color. */
    protected final int glyph() {
        return dark ? 0xFFFFFFFF : 0xFF333333;
    }

    /** What is cut out of the glyph. */
    protected final int cutout() {
        return dark ? 0xFF333333 : 0xFFFFFFFF;
    }

    /** Draws the glyph around (cx, cy). Set colors with {@link #color}. */
    protected abstract void drawGlyph(Canvas canvas, float cx, float cy);

    /** The paint's color, with the drawable's own alpha applied. */
    protected final void color(int color) {
        paint.setColor(color);
        paint.setAlpha(Math.round(paint.getAlpha() * alpha / 255f));
    }

    @Override
    protected boolean onStateChange(int[] state) {
        invalidateSelf();
        return true;
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    public void draw(Canvas canvas) {
        android.graphics.Rect b = getBounds();
        float cx = b.exactCenterX();
        float cy = b.exactCenterY();
        float radius = Math.min(b.width(), b.height()) / 2f;
        boolean pressed = false;
        for (int s : getState()) if (s == android.R.attr.state_pressed) pressed = true;
        paint.setStyle(Paint.Style.FILL);
        color(pressed ? 0xCC816BFF : dark ? 0x99000000 : 0xF2FFFFFF);
        canvas.drawCircle(cx, cy, radius, paint);
        // A light ring: the dark circle alone is invisible on a black picture (bm-1 D2). A white one
        // needs a dark ring on a white page.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f * density);
        color(dark ? 0x80FFFFFF : 0x4D000000);
        canvas.drawCircle(cx, cy, radius - 0.75f * density, paint);
        paint.setStyle(Paint.Style.FILL);
        drawGlyph(canvas, cx, cy);
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

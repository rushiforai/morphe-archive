package io.github.sabopura.violatv.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * A thin line down the left of what it backs, [left] from its edge and [width] wide: the mark that a feature's choices,
 * checks and lists belong to the switch above them (QA 1.1.0, DESIGN-4).
 */
final class SideLine extends Drawable {
    private final Paint paint = new Paint();
    private final int left;
    private final int width;
    /** Where it draws, kept as Android sets it. */
    private final Rect area = new Rect();

    SideLine(int color, int left, int width) {
        paint.setColor(color);
        this.left = left;
        this.width = width;
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        area.set(bounds);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawRect(area.left + left, area.top, area.left + left + width, area.bottom, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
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

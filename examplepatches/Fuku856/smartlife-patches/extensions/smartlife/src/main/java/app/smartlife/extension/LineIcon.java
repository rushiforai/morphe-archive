package app.smartlife.extension;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * Simple stroked icons for the settings screen (on a 24 x 24 grid, like Material icons), drawn
 * in code because the extension has no resources. Mirrored in right-to-left layouts.
 */
final class LineIcon extends Drawable {

    /** The "navigate up" arrow of the top bar. */
    static final int BACK = 0;
    /** An arrow out of a box: the row opens a link outside the app. */
    static final int OPEN_EXTERNAL = 1;

    private static final float GRID = 24f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final int size;

    LineIcon(int type, int color, int sizePx) {
        size = sizePx;
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(2f);
        if (type == BACK) {
            path.moveTo(20f, 12f);
            path.lineTo(4.5f, 12f);
            path.moveTo(11f, 5f);
            path.lineTo(4f, 12f);
            path.lineTo(11f, 19f);
        } else {
            path.moveTo(14f, 4f);
            path.lineTo(20f, 4f);
            path.lineTo(20f, 10f);
            path.moveTo(20f, 4f);
            path.lineTo(11f, 13f);
            path.moveTo(18f, 14f);
            path.lineTo(18f, 19f);
            path.quadTo(18f, 20f, 17f, 20f);
            path.lineTo(5f, 20f);
            path.quadTo(4f, 20f, 4f, 19f);
            path.lineTo(4f, 7f);
            path.quadTo(4f, 6f, 5f, 6f);
            path.lineTo(10f, 6f);
        }
        setAutoMirrored(true);
        setBounds(0, 0, sizePx, sizePx);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        if (isAutoMirrored() && getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL) {
            canvas.translate(bounds.width(), 0f);
            canvas.scale(-1f, 1f);
        }
        canvas.scale(bounds.width() / GRID, bounds.height() / GRID);
        canvas.drawPath(path, paint);
        canvas.restoreToCount(save);
    }

    @Override public int getIntrinsicWidth() { return size; }
    @Override public int getIntrinsicHeight() { return size; }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

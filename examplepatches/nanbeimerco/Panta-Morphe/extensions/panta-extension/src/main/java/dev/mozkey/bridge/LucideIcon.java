package dev.mozkey.bridge;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Icons from Lucide (https://lucide.dev, ISC License, Copyright (c) Lucide Contributors),
 * drawn from their SVG paths: a 24x24 box, 2-unit strokes, round caps and joins.
 * Every icon fills its bounds the same way, so icons side by side line up.
 */
final class LucideIcon extends Drawable {
    static final int PLUS = 0;    // lucide "plus"
    static final int UNDO = 1;    // lucide "undo-2"
    static final int CHECK = 2;   // lucide "check"
    static final int ARROW_LEFT = 3;  // lucide "arrow-left"

    private final Path path = new Path();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    LucideIcon(int icon, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(2f);
        paint.setColor(color);
        switch (icon) {
            case PLUS:
                // M5 12h14  M12 5v14
                path.moveTo(5, 12); path.lineTo(19, 12);
                path.moveTo(12, 5); path.lineTo(12, 19);
                break;
            case UNDO:
                // M9 14 4 9l5-5
                path.moveTo(9, 14); path.lineTo(4, 9); path.lineTo(9, 4);
                // M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5a5.5 5.5 0 0 1-5.5 5.5H11
                path.moveTo(4, 9); path.lineTo(14.5f, 9);
                path.arcTo(new RectF(9, 9, 20, 20), -90, 180, false);
                path.lineTo(11, 20);
                break;
            case ARROW_LEFT:
                // m12 19-7-7 7-7  M19 12H5
                path.moveTo(12, 19); path.lineTo(5, 12); path.lineTo(12, 5);
                path.moveTo(19, 12); path.lineTo(5, 12);
                break;
            default:
                // M20 6 9 17l-5-5
                path.moveTo(20, 6); path.lineTo(9, 17); path.lineTo(4, 12);
                break;
        }
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        float scale = Math.min(b.width(), b.height()) / 24f;
        canvas.save();
        canvas.translate(b.exactCenterX() - 12 * scale, b.exactCenterY() - 12 * scale);
        canvas.scale(scale, scale);
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    void setColor(int color) { paint.setColor(color); invalidateSelf(); }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

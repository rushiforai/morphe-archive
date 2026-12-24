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
    static final int ARROW_UP_RIGHT = 4;  // lucide "arrow-up-right"
    static final int TRASH = 5;       // lucide "trash-2" (without the inner lines)
    static final int CHEVRON_UP = 6;  // lucide "chevron-up"
    static final int CHEVRON_DOWN = 7;  // lucide "chevron-down"
    static final int X = 8;           // lucide "x"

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
            case ARROW_UP_RIGHT:
                // M7 7h10v10  M7 17 17 7
                path.moveTo(7, 7); path.lineTo(17, 7); path.lineTo(17, 17);
                path.moveTo(7, 17); path.lineTo(17, 7);
                break;
            case TRASH:
                // M3 6h18  M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6  M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2
                path.moveTo(3, 6); path.lineTo(21, 6);
                path.moveTo(19, 6); path.lineTo(19, 20); path.cubicTo(19, 21, 18, 22, 17, 22);
                path.lineTo(7, 22); path.cubicTo(6, 22, 5, 21, 5, 20); path.lineTo(5, 6);
                path.moveTo(8, 6); path.lineTo(8, 4); path.cubicTo(8, 3, 9, 2, 10, 2);
                path.lineTo(14, 2); path.cubicTo(15, 2, 16, 3, 16, 4); path.lineTo(16, 6);
                break;
            case CHEVRON_UP:
                // m18 15-6-6-6 6
                path.moveTo(18, 15); path.lineTo(12, 9); path.lineTo(6, 15);
                break;
            case CHEVRON_DOWN:
                // m6 9 6 6 6-6
                path.moveTo(6, 9); path.lineTo(12, 15); path.lineTo(18, 9);
                break;
            case X:
                // M18 6 6 18  m6 6 12 12
                path.moveTo(18, 6); path.lineTo(6, 18);
                path.moveTo(6, 6); path.lineTo(18, 18);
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

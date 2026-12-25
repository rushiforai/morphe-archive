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
    static final int BOOK_PLUS = 9;   // lucide "book-plus"

    static final int ROTATE_CCW = 10;     // lucide "rotate-ccw"
    static final int CHEVRON_RIGHT = 11;  // lucide "chevron-right"
    static final int DOWNLOAD = 12;       // lucide "download"
    static final int KEYBOARD = 13;       // lucide "keyboard"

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
            case ROTATE_CCW:
                // M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8  M3 3v5h5
                path.arcTo(new RectF(3, 3, 21, 21), 180, -270, true);
                path.arcTo(new RectF(2.25f, 3, 21.75f, 22.5f), -90, -43.9f, false);
                path.lineTo(3, 8);
                path.moveTo(3, 3); path.lineTo(3, 8); path.lineTo(8, 8);
                break;
            case CHEVRON_RIGHT:
                // m9 18 6-6-6-6
                path.moveTo(9, 18); path.lineTo(15, 12); path.lineTo(9, 6);
                break;
            case DOWNLOAD:
                // M12 15V3  M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4  m7 10 5 5 5-5
                path.moveTo(12, 15); path.lineTo(12, 3);
                path.moveTo(21, 15); path.lineTo(21, 19);
                path.arcTo(new RectF(17, 17, 21, 21), 0, 90, false);
                path.lineTo(5, 21);
                path.arcTo(new RectF(3, 17, 7, 21), 90, 90, false);
                path.lineTo(3, 15);
                path.moveTo(7, 10); path.lineTo(12, 15); path.lineTo(17, 10);
                break;
            case KEYBOARD: {
                // rect 20x16 at 2,4 rx 2;  M7 16h10;  the keys: M10 8h.01 ...
                path.addRoundRect(new RectF(2, 4, 22, 20), 2, 2, Path.Direction.CW);
                path.moveTo(7, 16); path.lineTo(17, 16);
                float[] dots = {6, 8, 10, 8, 14, 8, 18, 8, 8, 12, 12, 12, 16, 12};
                for (int i = 0; i < dots.length; i += 2) {
                    path.moveTo(dots[i], dots[i + 1]);
                    path.lineTo(dots[i] + 0.01f, dots[i + 1]);
                }
                break;
            }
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
            case BOOK_PLUS:
                // M12 7v6 M9 10h6
                path.moveTo(12, 7); path.lineTo(12, 13);
                path.moveTo(9, 10); path.lineTo(15, 10);
                // M4 19.5v-15A2.5 2.5 0 0 1 6.5 2H19a1 1 0 0 1 1 1v18a1 1 0 0 1-1 1H6.5a1 1 0 0 1 0-5H20
                path.moveTo(4, 19.5f); path.lineTo(4, 4.5f);
                path.arcTo(new RectF(4, 2, 9, 7), 180, 90, false);
                path.lineTo(19, 2);
                path.arcTo(new RectF(18, 2, 20, 4), -90, 90, false);
                path.lineTo(20, 21);
                path.arcTo(new RectF(18, 20, 20, 22), 0, 90, false);
                path.lineTo(6.5f, 22);
                path.arcTo(new RectF(4, 17, 9, 22), 90, 180, false);
                path.lineTo(20, 17);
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

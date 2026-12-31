// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Lucide outlines drawn locally without host resource IDs. See THIRD_PARTY_NOTICES.md. */
final class ReviewIcon extends Drawable {
    enum Symbol { CLOSE, SETTINGS, PHOTO, ROTATE, SEARCH, DOWN, GLOBE, CAMERA, CODE, FLASH, FLASH_OFF,
        THEME, ACCENT, SIZE, QUALITY, RESET, FULL, SQUARE, CHECK, NEXT, SYSTEM, LIGHT, DARK, BLACK }

    private final Path path = new Path();
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int size;

    ReviewIcon(Symbol symbol, int color, int size) {
        this.size = size;
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeCap(Paint.Cap.ROUND);
        pen.setStrokeJoin(Paint.Join.ROUND);
        pen.setStrokeWidth(2f);
        pen.setColor(color);
        LucidePaths.append(path, symbol);
        setBounds(0,0,size,size);
    }
    @Override public int getIntrinsicHeight() { return size; }
    @Override public int getIntrinsicWidth() { return size; }
    @Override public void draw(Canvas c) {
        Rect bounds = getBounds();
        c.save();
        c.translate(bounds.left, bounds.top);
        c.scale(bounds.width() / 24f, bounds.height() / 24f);
        c.drawPath(path, pen);
        c.restore();
    }
    @Override public void setAlpha(int alpha) { pen.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter f) { pen.setColorFilter(f); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

package io.github.sabopura.violatv.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import io.github.sabopura.violatv.core.Features;

/** The line drawings of the settings screen, drawn on a 24-unit grid in the current colour. */
final class Glyph extends Drawable {
    static final int SEARCH = -1;
    static final int BACK = -2;
    /** The drop-down triangle of a choice's box, filled. */
    static final int DROP = -3;
    /** The ways to start (Starts), each its own drawing rather than its group's: quiet, saving, and chat at its liveliest. */
    static final int MOON = -4;
    static final int BATTERY = -5;
    static final int HEART = -6;
    static final int CLEAR = -7;

    private final int icon;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    Glyph(int icon, int color) {
        this.icon = icon;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
    }

    /** The drawing's place, kept as Android sets it. */
    private final Rect area = new Rect();

    @Override
    protected void onBoundsChange(Rect bounds) {
        area.set(bounds);
    }

    @Override
    public void draw(Canvas canvas) {
        float unit = Math.min(area.width(), area.height()) / 24f;
        canvas.save();
        canvas.translate(area.left, area.top);
        canvas.scale(unit, unit);
        paint.setStrokeWidth(1.8f);
        paint.setStyle(icon == DROP ? Paint.Style.FILL : Paint.Style.STROKE);
        path.reset();
        switch (icon) {
            case CLEAR:
                path.moveTo(6, 6); path.lineTo(18, 18);
                path.moveTo(18, 6); path.lineTo(6, 18);
                break;
            case Features.ICON_SHIELD:
                path.moveTo(12, 3); path.lineTo(19, 6); path.lineTo(19, 11); path.cubicTo(19, 16, 15.5f, 19, 12, 21);
                path.cubicTo(8.5f, 19, 5, 16, 5, 11); path.lineTo(5, 6); path.close();
                path.moveTo(9, 12); path.lineTo(11, 14); path.lineTo(15, 10);
                break;
            case Features.ICON_LOCK:
                path.addRoundRect(new RectF(5, 10, 19, 20), 2, 2, Path.Direction.CW);
                path.moveTo(8, 10); path.lineTo(8, 7); path.cubicTo(8, 2, 16, 2, 16, 7); path.lineTo(16, 10);
                break;
            case Features.ICON_PLAY:
                path.addCircle(12, 12, 9, Path.Direction.CW);
                path.moveTo(10, 8.5f); path.lineTo(15, 12); path.lineTo(10, 15.5f); path.close();
                break;
            case Features.ICON_CHAT:
                path.moveTo(4, 5); path.lineTo(20, 5); path.lineTo(20, 16); path.lineTo(9, 16); path.lineTo(4, 20); path.close();
                break;
            case Features.ICON_SMILE:
                path.addCircle(12, 12, 9, Path.Direction.CW);
                path.moveTo(8.5f, 14); path.quadTo(12, 17.5f, 15.5f, 14);
                path.moveTo(9, 9.5f); path.lineTo(9, 10); path.moveTo(15, 9.5f); path.lineTo(15, 10);
                break;
            case Features.ICON_DANMAKU:
                path.moveTo(4, 7); path.lineTo(15, 7); path.moveTo(8, 12); path.lineTo(20, 12); path.moveTo(4, 17); path.lineTo(13, 17);
                break;
            case Features.ICON_GIFT:
                path.addRect(4, 9, 20, 20, Path.Direction.CW);
                path.moveTo(12, 9); path.lineTo(12, 20); path.moveTo(4, 13); path.lineTo(20, 13);
                path.moveTo(12, 9); path.cubicTo(10, 5, 6, 6, 7, 9); path.moveTo(12, 9); path.cubicTo(14, 5, 18, 6, 17, 9);
                break;
            case Features.ICON_HOME:
                path.moveTo(4, 11); path.lineTo(12, 4); path.lineTo(20, 11); path.lineTo(20, 20); path.lineTo(4, 20); path.close();
                path.moveTo(10, 20); path.lineTo(10, 15); path.lineTo(14, 15); path.lineTo(14, 20);
                break;
            case Features.ICON_PERSON:
                path.addCircle(12, 8, 4, Path.Direction.CW);
                path.moveTo(4, 20); path.cubicTo(4, 15, 20, 15, 20, 20);
                break;
            case Features.ICON_APP:
                path.addRoundRect(new RectF(5, 5, 19, 19), 4, 4, Path.Direction.CW);
                break;
            case Features.ICON_SPARKLE:
                path.moveTo(12, 3); path.quadTo(13, 11, 21, 12); path.quadTo(13, 13, 12, 21); path.quadTo(11, 13, 3, 12);
                path.quadTo(11, 11, 12, 3); path.close();
                break;
            case SEARCH:
                path.addCircle(11, 11, 6, Path.Direction.CW);
                path.moveTo(16, 16); path.lineTo(20, 20);
                break;
            case MOON:
                path.moveTo(15, 4); path.cubicTo(8, 4, 5, 9, 5, 13); path.cubicTo(5, 17.5f, 8.5f, 21, 13, 21);
                path.cubicTo(17, 21, 19.5f, 18.5f, 20.5f, 16); path.cubicTo(14, 17, 10, 11, 15, 4); path.close();
                break;
            case BATTERY:
                path.addRoundRect(new RectF(3, 7, 19, 17), 2, 2, Path.Direction.CW);
                path.moveTo(21, 10.5f); path.lineTo(21, 13.5f);
                path.moveTo(12, 9); path.lineTo(9.5f, 12.5f); path.lineTo(12.5f, 12.5f); path.lineTo(10, 15);
                break;
            case HEART:
                path.moveTo(12, 20); path.cubicTo(5, 15, 3, 11.5f, 3, 8.5f); path.cubicTo(3, 5.5f, 5.5f, 4, 7.5f, 4);
                path.cubicTo(9.5f, 4, 11, 5, 12, 6.5f); path.cubicTo(13, 5, 14.5f, 4, 16.5f, 4); path.cubicTo(18.5f, 4, 21, 5.5f, 21, 8.5f);
                path.cubicTo(21, 11.5f, 19, 15, 12, 20); path.close();
                break;
            case DROP:
                path.moveTo(7, 10); path.lineTo(17, 10); path.lineTo(12, 15); path.close();
                break;
            case BACK:
                path.moveTo(20, 12); path.lineTo(4, 12); path.moveTo(10, 6); path.lineTo(4, 12); path.lineTo(10, 18);
                break;
            default: // Features.ICON_INFO
                path.addCircle(12, 12, 9, Path.Direction.CW);
                path.moveTo(12, 11); path.lineTo(12, 17); path.moveTo(12, 7.5f); path.lineTo(12, 8);
        }
        canvas.drawPath(path, paint);
        canvas.restore();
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

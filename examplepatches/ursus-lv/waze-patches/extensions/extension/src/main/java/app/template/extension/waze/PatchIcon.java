package app.template.extension.waze;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** A line icon. Drawn here, because an extension can't have resources of its own. */
final class PatchIcon extends Drawable {
    // In a square of 24 by 24: M moves, L draws a line, Z closes the shape, and A draws an arc
    // (left, top, right, bottom, start and sweep in degrees).
    static final String RESTORE = "A 4.5 4.5 19.5 19.5 200 310 M 4.5 4.5 L 4.5 9.5 L 9.5 9.5";
    static final String FOLDER = "M 3.5 5.5 L 9 5.5 L 11 8 L 20.5 8 L 20.5 18.5 L 3.5 18.5 Z";
    static final String ADD = "M 12 5 L 12 19 M 5 12 L 19 12";
    static final String REMOVE = "M 5 12 L 19 12";
    static final String COPY_TO = "M 12 15 L 12 4.5 M 8 8.5 L 12 4.5 L 16 8.5 "
            + "M 4.5 14.5 L 4.5 19.5 L 19.5 19.5 L 19.5 14.5";
    static final String OPEN_FROM = "M 12 4.5 L 12 15 M 8 11 L 12 15 L 16 11 "
            + "M 4.5 14.5 L 4.5 19.5 L 19.5 19.5 L 19.5 14.5";
    static final String SAVE = "M 5 12.5 L 10 17.5 L 19.5 7";
    static final String EDIT = "M 4.5 19.5 L 5.5 15 L 16 4.5 L 19.5 8 L 9 18.5 Z M 13.5 7 L 17 10.5";
    static final String DELETE = "M 4.5 7 L 19.5 7 M 9 7 L 9 4.5 L 15 4.5 L 15 7 "
            + "M 6.5 7 L 7.5 19.5 L 16.5 19.5 L 17.5 7 M 10 10.5 L 10 16 M 14 10.5 L 14 16";

    private final Path path = new Path();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int size;

    PatchIcon(String shape, int color, int size) {
        this.size = size;
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        String[] parts = shape.split(" ");
        for (int i = 0; i < parts.length; ) {
            switch (parts[i++]) {
                case "M":
                    path.moveTo(number(parts, i), number(parts, i + 1));
                    i += 2;
                    break;
                case "L":
                    path.lineTo(number(parts, i), number(parts, i + 1));
                    i += 2;
                    break;
                case "A":
                    path.addArc(number(parts, i), number(parts, i + 1), number(parts, i + 2),
                            number(parts, i + 3), number(parts, i + 4), number(parts, i + 5));
                    i += 6;
                    break;
                default:
                    path.close();
            }
        }
    }

    private static float number(String[] parts, int index) {
        return Float.parseFloat(parts[index]);
    }

    @Override
    public void draw(Canvas canvas) {
        int saved = canvas.save();
        canvas.translate(getBounds().left, getBounds().top);
        canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
        canvas.drawPath(path, paint);
        canvas.restoreToCount(saved);
    }

    @Override
    public int getIntrinsicWidth() {
        return size;
    }

    @Override
    public int getIntrinsicHeight() {
        return size;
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

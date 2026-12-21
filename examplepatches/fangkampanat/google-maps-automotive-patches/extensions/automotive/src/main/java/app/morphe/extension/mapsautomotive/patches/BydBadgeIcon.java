package app.morphe.extension.mapsautomotive.patches;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.widget.TextView;

/** A 24 dp symbol in the free space after a battery reading. Long readings keep the whole line. */
final class BydBadgeIcon extends Drawable {
    static final int ROAD = 0, HEALTH = 1, THERMOMETER = 2, SUN = 3;

    private final TextView value, label;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    BydBadgeIcon(int kind, TextView value, TextView label) {
        this.value = value;
        this.label = label;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(1.85f);
        switch (kind) {
            case ROAD:
                line(3, 21, 7.5f, 3);
                line(21, 21, 16.5f, 3);
                line(12, 3, 12, 5);
                line(12, 9, 12, 12);
                line(12, 16, 12, 21);
                break;
            case HEALTH:
                path.moveTo(12, 21);
                path.cubicTo(9, 18, 2, 13, 2, 8.6f);
                path.cubicTo(2, 3.7f, 8, 1.3f, 12, 6.2f);
                path.cubicTo(16, 1.3f, 22, 3.7f, 22, 8.6f);
                path.cubicTo(22, 13, 15, 18, 12, 21);
                path.moveTo(3, 12);
                path.lineTo(8.5f, 12);
                path.lineTo(10.5f, 9);
                path.lineTo(13.2f, 14.5f);
                path.lineTo(15.2f, 12);
                path.lineTo(21, 12);
                break;
            case THERMOMETER:
                path.moveTo(7, 13);
                path.lineTo(7, 5);
                path.cubicTo(7, 1, 13, 1, 13, 5);
                path.lineTo(13, 13);
                path.cubicTo(17, 16, 15, 22, 10, 22);
                path.cubicTo(5, 22, 3, 16, 7, 13);
                line(10, 9, 10, 17);
                path.addCircle(10, 17, 1.1f, Path.Direction.CW);
                line(17, 5, 20, 5);
                line(17, 9, 19, 9);
                break;
            case SUN:
                path.addCircle(12, 12, 4.5f, Path.Direction.CW);
                for (int i = 0; i < 8; i++) {
                    float x = (float) Math.cos(Math.PI * i / 4), y = (float) Math.sin(Math.PI * i / 4);
                    line(12 + 7.6f * x, 12 + 7.6f * y, 12 + 10 * x, 12 + 10 * y);
                }
                break;
        }
    }

    private void line(float x, float y, float endX, float endY) {
        path.moveTo(x, y);
        path.lineTo(endX, endY);
    }

    @Override
    public void draw(Canvas canvas) {
        Layout layout = value.getLayout();
        if (layout == null || layout.getLineCount() != 1) return;
        float dp = value.getResources().getDisplayMetrics().density;
        float size = Math.min(24 * dp, value.getWidth() - layout.getLineRight(0) - 4 * dp);
        if (size < 16 * dp) return;
        paint.setColor(label.getCurrentTextColor());
        canvas.save();
        canvas.translate(value.getWidth() - size, (value.getHeight() - size) / 2);
        canvas.scale(size / 24, size / 24);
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

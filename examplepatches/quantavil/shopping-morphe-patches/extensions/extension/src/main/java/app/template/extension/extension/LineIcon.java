package app.template.extension.extension;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** Stroked vector icon on a 24x24 grid, matching WebView SVG icons without app resources. */
abstract class LineIcon extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    LineIcon(int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
    }

    final void seg(float x1, float y1, float x2, float y2) {
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
    }

    final void polygon(boolean filled, float... xy) {
        if (xy == null || xy.length < 4) return;
        paint.setStyle(filled ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
        path.moveTo(xy[0], xy[1]);
        for (int i = 2; i + 1 < xy.length; i += 2) {
            path.lineTo(xy[i], xy[i + 1]);
        }
        path.close();
    }

    @Override public final void draw(Canvas canvas) {
        int save = canvas.save();
        float scale = Math.min(getBounds().width(), getBounds().height()) / 24f;
        canvas.translate(getBounds().left, getBounds().top);
        canvas.scale(scale, scale);
        paint.setStrokeWidth(2f);
        canvas.drawPath(path, paint);
        canvas.restoreToCount(save);
    }

    @Override public final void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public final void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public final int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

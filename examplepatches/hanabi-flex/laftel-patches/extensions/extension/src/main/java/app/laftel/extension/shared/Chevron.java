package app.laftel.extension.shared;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** The fold button's arrow: up to fold a window, down to unfold it. */
public final class Chevron extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float density;
    private boolean down;

    public Chevron(float density) {
        this.density = density;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.75f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(0xCCFFFFFF);
    }

    public void setColor(int color) {
        paint.setColor(color);
        invalidateSelf();
    }

    public void setDown(boolean down) {
        if (this.down == down) return;
        this.down = down;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        float w = 5 * density;
        float h = (down ? 2.5f : -2.5f) * density;
        path.reset();
        path.moveTo(cx - w, cy - h);
        path.lineTo(cx, cy + h);
        path.lineTo(cx + w, cy - h);
        canvas.drawPath(path, paint);
    }

    @Override
    public void setAlpha(int alpha) {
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

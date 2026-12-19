package app.larptok.extension.badge;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * TikTok's verified badge, drawn: a turquoise disc with a white, round-capped check. Geometry
 * taken from the reference image (1200 px grid: disc centre 600/600, radius 500; check from
 * 410/558 down to 562/710 and up to 800/472, stroke about 112).
 */
public final class VerifiedBadgeDrawable extends Drawable {
    private static final int DISC = 0xFF4FD0E1;
    private static final int CHECK = 0xFFFFFFFF;

    private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint check = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final int size;

    public VerifiedBadgeDrawable(int sizePx) {
        size = sizePx;
        disc.setColor(DISC);
        disc.setStyle(Paint.Style.FILL);
        check.setColor(CHECK);
        check.setStyle(Paint.Style.STROKE);
        check.setStrokeCap(Paint.Cap.ROUND);
        check.setStrokeJoin(Paint.Join.ROUND);
        setBounds(0, 0, sizePx, sizePx);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        float unit = Math.min(b.width(), b.height()) / 1000f; // The disc spans 1000 of the 1200 grid.
        float left = b.exactCenterX() - 500 * unit;
        float top = b.exactCenterY() - 500 * unit;
        canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), 500 * unit, disc);
        check.setStrokeWidth(112 * unit);
        path.reset();
        path.moveTo(left + (410 - 100) * unit, top + (558 - 100) * unit);
        path.lineTo(left + (562 - 100) * unit, top + (710 - 100) * unit);
        path.lineTo(left + (800 - 100) * unit, top + (472 - 100) * unit);
        canvas.drawPath(path, check);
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
        disc.setAlpha(alpha);
        check.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        disc.setColorFilter(filter);
        check.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

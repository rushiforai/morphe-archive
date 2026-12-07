package app.fbglass.extension;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Draws [inner] with a rounded hole cut out (the tab bar under the pressed glass capsule). */
public final class HoleDrawable extends Drawable {
    private final Drawable inner;
    private final Path path = new Path();
    private boolean hole = false;
    private float strength = 1f;

    public HoleDrawable(Drawable inner) { this.inner = inner; }

    public void setHole(RectF r, float radius, float strength) {
        if (r == null) {
            if (!hole) return;
            hole = false;
        } else {
            hole = true;
            this.strength = strength;
            path.reset();
            path.addRoundRect(r, radius, radius, Path.Direction.CW);
        }
        invalidateSelf();
    }

    @Override protected void onBoundsChange(Rect bounds) { inner.setBounds(bounds); }

    @Override
    public void draw(Canvas canvas) {
        if (hole) {
            int s = canvas.save();
            canvas.clipOutPath(path);
            inner.draw(canvas);
            canvas.restoreToCount(s);
            if (strength < 0.995f) {
                int s2 = canvas.save();
                canvas.clipPath(path);
                int a = inner.getAlpha();
                inner.setAlpha((int) (a * (1f - strength)));
                inner.draw(canvas);
                inner.setAlpha(a);
                canvas.restoreToCount(s2);
            }
        } else {
            inner.draw(canvas);
        }
    }

    @Override public void setAlpha(int alpha) { inner.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter cf) { inner.setColorFilter(cf); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

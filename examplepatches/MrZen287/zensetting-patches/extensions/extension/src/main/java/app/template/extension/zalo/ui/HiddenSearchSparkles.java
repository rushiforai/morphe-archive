package app.template.extension.zalo.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.widget.ImageView;

public final class HiddenSearchSparkles {
    private HiddenSearchSparkles() {}

    public static void show(ImageView view, int unusedOriginalColor) {
        if (view != null && app.template.extension.zalo.settings.NezumiPrefs.stockAppearance(view.getContext())) {
            view.setColorFilter(unusedOriginalColor);
            return;
        }
        updateNavigation(view);
        if (view.getDrawable() instanceof SparkleDrawable) return;
        float density = view.getResources().getDisplayMetrics().density;
        Drawable original = view.getDrawable();
        view.clearAnimation();
        view.animate().cancel();
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.clearColorFilter();
        view.setImageDrawable(new SparkleDrawable(original, Math.round(28 * density)));
    }

    public static void clear(ImageView view) {
        updateNavigation(view);
        if (view.getDrawable() instanceof SparkleDrawable) {
            SparkleDrawable icon = (SparkleDrawable) view.getDrawable();
            icon.unscheduleSelf(icon.redraw);
            view.setImageDrawable(icon.original);
        }
        view.clearColorFilter();
    }

    private static void updateNavigation(ImageView view) {
    }

    private static final class SparkleDrawable extends Drawable {
        final Drawable original;
        final int size;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path star = new Path();
        final Runnable redraw = this::invalidateSelf;
        private int alpha = 255;

        SparkleDrawable(Drawable original, int size) {
            this.original = original;
            this.size = size;
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int value) { alpha = value; invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

        @Override public void draw(Canvas canvas) {
            int frame = canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(getBounds().width() / 28f, getBounds().height() / 28f);
            paint.setColor(android.graphics.Color.WHITE);
            paint.setAlpha(alpha);
            paint.setStrokeWidth(2.4f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(11.5f, 12.5f, 5.5f, paint);
            canvas.drawLine(15.6f, 16.6f, 21, 22, paint);
            paint.setStyle(Paint.Style.FILL);
            long now = SystemClock.uptimeMillis();
            drawStar(canvas, 19.5f, 5.5f, 2.6f, now, 0);
            drawStar(canvas, 24, 11, 2.3f, now, 320);
            drawStar(canvas, 5, 5, 2.2f, now, 670);
            canvas.restoreToCount(frame);
            if (isVisible()) {
                unscheduleSelf(redraw);
                scheduleSelf(redraw, now + 50);
            }
        }

        private void drawStar(Canvas canvas, float x, float y, float radius, long now, int offset) {
            float pulse = (1 + (float) Math.sin((now + offset) % 1100 * 2 * Math.PI / 1100)) / 2;
            float r = radius * (0.78f + 0.22f * pulse);
            float waist = r * 0.27f;
            paint.setAlpha(Math.round(alpha * (0.48f + 0.52f * pulse)));
            star.reset();
            star.moveTo(x, y - r);
            star.lineTo(x + waist, y - waist);
            star.lineTo(x + r, y);
            star.lineTo(x + waist, y + waist);
            star.lineTo(x, y + r);
            star.lineTo(x - waist, y + waist);
            star.lineTo(x - r, y);
            star.lineTo(x - waist, y - waist);
            star.close();
            canvas.drawPath(star, paint);
        }
    }
}

package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

/**
 * Material 3 Expressive's wavy circular progress, drawn over a determinate progress bar: the
 * part done as a wave around the circle, 4dp thick, and the rest as a plain track 4dp after it.
 * The wave travels slowly along the ring so a download that is waiting still reads as alive.
 */
final class WavyRing extends android.graphics.drawable.Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF oval = new RectF();
    private final WeakReference<ProgressBar> bar;
    private final float density;
    private final int active;
    private final int track;
    private final long started = SystemClock.uptimeMillis();

    WavyRing(ProgressBar bar, float density, int active, int track) {
        this.bar = new WeakReference<>(bar);
        this.density = density;
        this.active = active;
        this.track = track;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        ProgressBar progress = bar.get();
        if (progress == null) return;
        Rect bounds = getBounds();
        float cx = bounds.exactCenterX();
        float cy = bounds.exactCenterY();
        float stroke = 4 * density;
        float amplitude = 1.6f * density;
        float radius = Math.min(bounds.width(), bounds.height()) / 2f - stroke - amplitude;
        if (radius <= 0) return;
        int max = Math.max(1, progress.getMax());
        float done = Math.max(0f, Math.min(1f, progress.getProgress() / (float) max));
        paint.setStrokeWidth(stroke);
        double circumference = 2 * Math.PI * radius;
        float gap = (float) Math.toDegrees((4 * density + stroke) / radius);
        float sweep = 360f * done;
        // The rest of the ring, a gap clear of the wave at each end.
        if (360f - sweep > 2 * gap) {
            paint.setColor(track);
            oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
            canvas.drawArc(oval, -90 + sweep + gap, 360 - sweep - 2 * gap, false, paint);
        }
        if (sweep > 0.5f) {
            int waves = Math.max(3, (int) Math.round(circumference / (15 * density)));
            double phase = (SystemClock.uptimeMillis() - started) / 1000.0 * 2;
            path.reset();
            int points = Math.max(12, Math.round(sweep * 2));
            for (int at = 0; at <= points; at++) {
                double angle = Math.toRadians(-90 + sweep * at / points);
                double wave = Math.sin(angle * waves + phase) * amplitude;
                float x = cx + (float) (Math.cos(angle) * (radius + wave));
                float y = cy + (float) (Math.sin(angle) * (radius + wave));
                if (at == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            paint.setColor(active);
            canvas.drawPath(path, paint);
        }
        invalidateSelf();
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

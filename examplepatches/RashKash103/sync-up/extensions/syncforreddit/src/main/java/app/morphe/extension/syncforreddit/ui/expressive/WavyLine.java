package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.SystemClock;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

/**
 * Material 3 Expressive's wavy linear progress, drawn over a page's loading bar: the part loaded
 * as a wave travelling along the line, and the rest as a plain track a little after it, ending
 * in a stop mark. Where the bar is indeterminate the wave runs the whole width.
 */
final class WavyLine extends android.graphics.drawable.Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final WeakReference<ProgressBar> bar;
    private final float density;
    private final int active;
    private final int track;
    private final long started = SystemClock.uptimeMillis();

    WavyLine(ProgressBar bar, float density, int active, int track) {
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
        if (progress == null || progress.getVisibility() != android.view.View.VISIBLE) return;
        Rect bounds = getBounds();
        float stroke = 3 * density;
        float amplitude = 1.5f * density;
        float cy = bounds.exactCenterY();
        float left = bounds.left + stroke;
        float right = bounds.right - stroke;
        if (right <= left) return;
        float done = progress.isIndeterminate() ? 1f : Math.max(0f, Math.min(1f,
                progress.getProgress() / (float) Math.max(1, progress.getMax())));
        float end = left + (right - left) * done;
        float gap = 4 * density + stroke;
        paint.setStrokeWidth(stroke);
        if (right - end > gap) {
            paint.setColor(track);
            canvas.drawLine(end + gap, cy, right, cy, paint);
            canvas.drawPoint(right, cy, paint);
        }
        if (end > left + 0.5f) {
            double length = 20 * density;
            double phase = (SystemClock.uptimeMillis() - started) / 1000.0 * 2 * Math.PI;
            path.reset();
            for (float x = left; x <= end; x += density) {
                float y = cy + (float) (Math.sin((x - left) / length * 2 * Math.PI - phase)
                        * amplitude);
                if (x == left) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            paint.setColor(active);
            canvas.drawPath(path, paint);
        }
        invalidateSelf();
    }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

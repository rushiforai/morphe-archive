package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * What the Expressive style gives a small floating pill of another patch's, such as the AI
 * label over a picture: Material 3 Expressive's tonal colors, its shape-morphing loading
 * indicator in place of a spinner, and its wavy progress, drawn along the bottom of the pill.
 */
public final class ExpressivePill {

    private ExpressivePill() {}

    /** @return Whether the Expressive style is chosen, so the pill is to be dressed in it. */
    public static boolean on() {
        return ExpressiveConfig.styled();
    }

    /** The pill's fill: the primary container, a tonal color rather than a dark scrim. */
    public static int container() {
        return Colors.primaryContainer(ExpressiveLook.dark());
    }

    /** The words and icons on it. */
    public static int ink() {
        return Colors.onPrimaryContainer(ExpressiveLook.dark());
    }

    /** Material's loading indicator, shapes morphing as it turns, uncontained, in the ink. */
    public static Drawable loader() {
        return new Loading(0, Colors.primary(ExpressiveLook.dark()));
    }

    /**
     * Wavy progress along the bottom of the pill: set the share done with {@link
     * Drawable#setLevel} from 0 to 10000. Nothing is drawn at level 0.
     */
    public static Drawable wave(float density) {
        boolean dark = ExpressiveLook.dark();
        return new WavyBand(density, Colors.primary(dark), Colors.outlineVariant(dark));
    }

    /**
     * Expressive's wavy linear progress, kept within a pill: the part done as a wave travelling
     * along a line near the bottom edge, the rest as a plain track a gap after it. The line is
     * inset by the pill's rounded ends, so it never reaches past them.
     */
    private static final class WavyBand extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float density;
        private final int active, track;
        private final long started = SystemClock.uptimeMillis();

        WavyBand(float density, int active, int track) {
            this.density = density;
            this.active = active;
            this.track = track;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(2.5f * density);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            float done = getLevel() / 10000f;
            if (done <= 0) return;
            Rect bounds = getBounds();
            float inset = bounds.height() / 2f;
            float left = bounds.left + inset, right = bounds.right - inset;
            if (right <= left) return;
            float y = bounds.bottom - 8 * density;
            float end = left + (right - left) * Math.min(1, done);
            float amplitude = 1.5f * density, wavelength = 10 * density;
            float phase = (SystemClock.uptimeMillis() - started) / 1000f * wavelength;

            path.reset();
            for (float x = left; x <= end; x += density) {
                // The wave eases in from flat at its start, so its end meets the line cleanly.
                float ease = Math.min(1, (x - left) / wavelength);
                float wave = (float) Math.sin((x - left - phase) / wavelength * 2 * Math.PI);
                float at = y + amplitude * ease * wave;
                if (x == left) path.moveTo(x, at); else path.lineTo(x, at);
            }
            paint.setColor(active);
            canvas.drawPath(path, paint);

            float gap = 4 * density;
            if (end + gap < right) {
                paint.setColor(track);
                canvas.drawLine(end + gap, y, right, y, paint);
            }
            // Only while drawn: a hidden pill is never asked to draw, and so stops.
            if (done < 1) invalidateSelf();
        }

        @Override
        protected boolean onLevelChange(int level) {
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}

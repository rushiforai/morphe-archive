package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Material 3 Expressive's loading indicator: a shape that morphs through seven of Material's
 * shapes as it turns, drawn in a disc of its own where it is contained.
 *
 * <p>Material builds its shapes as rounded polygons; Sync carries no library for those, so each
 * shape here is its outline's distance from the middle at each angle. Every one of the seven is
 * star-shaped about its middle, so the outline is exact enough at this size, and morphing is no
 * more than moving between two such distances angle by angle. Each shape is held for 650ms and
 * reached on a spring (stiffness 200, damping 0.6), turning 90 degrees as it goes and 50 more
 * over each cycle, as Material's does.
 */
final class Loading extends android.graphics.drawable.Drawable {
    /** How many points around the outline. */
    private static final int POINTS = 120;
    private static final long PER_SHAPE_MS = 650;
    private static final float STIFFNESS = 200f;
    private static final float DAMPING_RATIO = 0.6f;

    /** Material's sequence: soft burst, 9-sided cookie, pentagon, pill, sunny, 4-sided cookie, oval. */
    private static final float[][] SHAPES = new float[7][POINTS];

    static {
        for (int at = 0; at < POINTS; at++) {
            double angle = 2 * Math.PI * at / POINTS;
            SHAPES[0][at] = (float) (0.92 + 0.08 * Math.cos(10 * angle));
            SHAPES[1][at] = (float) (0.88 + 0.12 * Math.cos(9 * angle));
            SHAPES[2][at] = polygon(angle, 5, 0.82);
            SHAPES[3][at] = superellipse(angle + Math.PI / 4, 1.0, 0.55, 4);
            SHAPES[4][at] = (float) (0.88 + 0.12 * Math.cos(8 * angle));
            SHAPES[5][at] = (float) (0.84 + 0.16 * Math.cos(4 * angle));
            SHAPES[6][at] = superellipse(angle - Math.PI / 4, 1.0, 0.68, 2);
        }
        // Each the same size to the eye: scaled so its largest reach is the same.
        for (float[] shape : SHAPES) {
            float most = 0;
            for (float reach : shape) most = Math.max(most, reach);
            for (int at = 0; at < POINTS; at++) shape[at] /= most;
        }
    }

    /** A regular polygon's outline with its corners rounded by a share of a circle. */
    private static float polygon(double angle, int sides, double rounded) {
        double slice = 2 * Math.PI / sides;
        double within = ((angle % slice) + slice) % slice - slice / 2;
        double flat = Math.cos(Math.PI / sides) / Math.cos(within);
        return (float) (flat * rounded + Math.cos(Math.PI / sides) * (1 - rounded) * 1.1);
    }

    private static float superellipse(double angle, double a, double b, double power) {
        double x = Math.abs(Math.cos(angle)) / a;
        double y = Math.abs(Math.sin(angle)) / b;
        return (float) (1 / Math.pow(Math.pow(x, power) + Math.pow(y, power), 1 / power));
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final long started = SystemClock.uptimeMillis();
    /** The disc behind the shape, or 0 where it is not contained. */
    private final int container;
    private final int ink;
    /** The shape's reach as a share of half the drawing's size. */
    private final float reach;

    Loading(int container, int ink) {
        this.container = container;
        this.ink = ink;
        // Material's contained indicator is a 48dp disc around a 38dp shape, less a margin.
        reach = container != 0 ? 0.62f : 0.79f;
    }

    /** Where a spring from 0 to 1 has got to after this long. */
    private static float spring(float seconds) {
        double omega = Math.sqrt(STIFFNESS);
        double zeta = DAMPING_RATIO;
        double damped = omega * Math.sqrt(1 - zeta * zeta);
        double decay = Math.exp(-zeta * omega * seconds);
        return (float) (1 - decay * (Math.cos(damped * seconds)
                + zeta * omega / damped * Math.sin(damped * seconds)));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        float cx = bounds.exactCenterX();
        float cy = bounds.exactCenterY();
        float half = Math.min(bounds.width(), bounds.height()) / 2f;
        if (half <= 0) return;
        long time = SystemClock.uptimeMillis() - started;
        int step = (int) (time / PER_SHAPE_MS);
        float into = spring((time % PER_SHAPE_MS) / 1000f);
        float[] from = SHAPES[step % SHAPES.length];
        float[] to = SHAPES[(step + 1) % SHAPES.length];
        double turned = Math.toRadians(step * 90 + into * 90
                + (time / (double) (PER_SHAPE_MS * SHAPES.length)) * 50);
        if (container != 0) {
            paint.setColor(container);
            canvas.drawCircle(cx, cy, half, paint);
        }
        path.reset();
        float size = half * reach;
        for (int at = 0; at < POINTS; at++) {
            double angle = 2 * Math.PI * at / POINTS + turned;
            float distance = (from[at] + (to[at] - from[at]) * into) * size;
            float x = cx + (float) (Math.cos(angle) * distance);
            float y = cy + (float) (Math.sin(angle) * distance);
            if (at == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        paint.setColor(ink);
        canvas.drawPath(path, paint);
        // Only while it is drawn: a hidden indicator is never asked to draw, and so stops.
        invalidateSelf();
    }

    @Override
    public int getIntrinsicWidth() {
        return -1;
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

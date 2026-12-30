package app.template.extension;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.Choreographer;

/** The page loading line, animated all the way to the end in each of its three styles. */
public final class LoadingBar {
    private LoadingBar() {}

    /** What Firefox last reported; 0 while nothing loads. */
    static int value;
    /** Set while the address bar is on screen and our line replaces Firefox's. */
    static boolean active;
    static Runnable redraw;
    /** 0: straight, under the corners. 1: follows the corners. 2: around the address box. */
    static int style;
    static float thickness = 3;
    static final RectF box = new RectF();
    /** Counts page loads, so the address box is measured again for each. */
    static int load;

    private static float shown, alpha;
    private static long last, heard;
    private static boolean ticking;

    /** Called with the value Firefox is about to draw; 0 draws nothing. */
    public static int progress(int progress) {
        if (progress > 0 && progress < 100) {
            if (value == 0 || progress < value) {
                shown = 0;
                load++;
            }
            if (progress != value) heard = SystemClock.uptimeMillis();
            value = progress;
            alpha = 1;
        } else if (value > 0) {
            value = 100;
        }
        if (value > 0 && !ticking) {
            ticking = true;
            last = SystemClock.uptimeMillis();
            Choreographer.getInstance().postFrameCallback(LoadingBar::tick);
        }
        return active ? 0 : progress;
    }

    private static void tick(long frame) {
        long now = SystemClock.uptimeMillis();
        float seconds = Math.min(50, now - last) / 1000f;
        last = now;
        // In case Firefox removes its bar without ever reporting the end.
        if (value < 100 && now - heard > 20000) value = 100;
        if (shown < value) {
            float speed = Math.max(140, Math.min(520, (value - shown) * 10));
            shown = Math.min(value, shown + speed * seconds);
        } else if (value < 100) {
            // Keep creeping while the page is quiet.
            shown = Math.min(Math.max(shown, 92), shown + 8 * seconds);
        } else {
            alpha -= 8 * seconds;
            if (alpha <= 0) {
                value = 0;
                shown = 0;
            }
        }
        if (redraw != null) redraw.run();
        if (value > 0) Choreographer.getInstance().postFrameCallback(LoadingBar::tick);
        else ticking = false;
    }

    static void draw(Canvas canvas, float x, float y, float w, float r, boolean top, int color) {
        if (!active || value <= 0 || w <= 0) return;
        int faded = (color & 0x00FFFFFF) | (Math.max(0, (int) (alpha * 255)) << 24);
        if (style == 3) {
            inside(canvas, box, faded, thickness, shown);
        } else if (style == 2) {
            around(canvas, box, faded, thickness, shown);
        } else if (style == 1) {
            line(canvas, x, y, w, r, top, faded, 0, thickness, shown);
        } else {
            // Only along the flat part of the edge, so it never runs over a corner. It starts
            // where the left curve ends and stops where the right one begins.
            line(canvas, x + r, y, w - 2 * r, 0, !top, faded, -thickness, thickness, shown);
        }
    }

    /** A line along the address bar's edge; "lift" is 0 except for the straight style. */
    static void line(Canvas canvas, float x, float y, float w, float r, boolean top, int color,
            float lift, float thick, float percent) {
        float dp = Resources.getSystem().getDisplayMetrics().density;
        float half = Math.abs(thick) / 2 * dp;
        float edge = top ? y - half : y + half;
        float d = 2 * r;
        Path path = new Path();
        if (r < 1) {
            path.moveTo(x, edge);
            path.lineTo(x + w, edge);
        } else if (top) {
            path.moveTo(x, edge + r);
            path.arcTo(new RectF(x, edge, x + d, edge + d), 180, 90);
            path.lineTo(x + w - r, edge);
            path.arcTo(new RectF(x + w - d, edge, x + w, edge + d), 270, 90);
        } else {
            path.moveTo(x, edge - r);
            path.arcTo(new RectF(x, edge - d, x + d, edge), 180, -90);
            path.lineTo(x + w - r, edge);
            path.arcTo(new RectF(x + w - d, edge - d, x + w, edge), 90, -90);
        }
        stroke(canvas, path, color, Math.abs(thick), percent);
    }

    /** Along the bottom of the address box, cut to its rounded shape. */
    static void inside(Canvas canvas, RectF area, int color, float thick, float percent) {
        if (area.isEmpty()) return;
        float dp = Resources.getSystem().getDisplayMetrics().density;
        float r = area.height() / 2;
        Path shape = new Path();
        shape.addRoundRect(area, r, r, Path.Direction.CW);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        canvas.save();
        canvas.clipPath(shape);
        canvas.drawRect(area.left, area.bottom - thick * dp,
                area.left + area.width() * percent / 100f, area.bottom, paint);
        canvas.restore();
    }

    /** Two halves around the address box, both running from left to right. */
    static void around(Canvas canvas, RectF area, int color, float thick, float percent) {
        if (area.isEmpty()) return;
        float r = area.height() / 2, d = 2 * r, middle = area.centerY();
        Path upper = new Path();
        upper.moveTo(area.left, middle);
        upper.arcTo(new RectF(area.left, area.top, area.left + d, area.bottom), 180, 90);
        upper.lineTo(area.right - r, area.top);
        upper.arcTo(new RectF(area.right - d, area.top, area.right, area.bottom), 270, 90);
        Path lower = new Path();
        lower.moveTo(area.left, middle);
        lower.arcTo(new RectF(area.left, area.top, area.left + d, area.bottom), 180, -90);
        lower.lineTo(area.right - r, area.bottom);
        lower.arcTo(new RectF(area.right - d, area.top, area.right, area.bottom), 90, -90);
        stroke(canvas, upper, color, thick, percent);
        stroke(canvas, lower, color, thick, percent);
    }

    private static void stroke(Canvas canvas, Path path, int color, float thick, float percent) {
        PathMeasure measure = new PathMeasure(path, false);
        Path done = new Path();
        measure.getSegment(0, measure.getLength() * percent / 100f, done, true);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(thick * Resources.getSystem().getDisplayMetrics().density);
        paint.setColor(color);
        canvas.drawPath(done, paint);
    }
}

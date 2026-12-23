package app.morphe.extension.syncforreddit.ui.navigation;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * The pill's icons, drawn as strokes rather than taken from the app.
 *
 * <p>Most of the app's own drawables are stubs left by the resource shrinker, and the ones that
 * survive carry fills that vanish in one of the two themes. A stroke in the pill's own text color
 * follows whatever the pill is drawn in, at any size.
 */
final class PillIcon extends Drawable {
    enum Shape {
        UP, DOWN, LEFT, RIGHT, TOP, END, FIRST, LAST, REFRESH, OPEN, CLOSE, ENTER, BACK, COMMENTS,
        SORT
    }

    private final Shape shape;

    /**
     * How far the two arrows of {@link Shape#OPEN} have gone towards each other, from nought,
     * apart, to one, where they meet as the close button's X.
     */
    private float morph;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    PillIcon(Shape shape, int color, float strokeWidth) {
        this.shape = shape;
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    /** @return The color it draws in. */
    int color() {
        return paint.getColor();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        float size = Math.min(bounds.width(), bounds.height());
        float cx = bounds.exactCenterX();
        float cy = bounds.exactCenterY();
        // Half the width of a chevron, and how far it rises.
        float half = size * 0.22f;
        float rise = size * 0.12f;
        path.reset();
        switch (shape) {
            case UP:
                chevron(cx, cy, half, rise, true, false);
                break;
            case DOWN:
                chevron(cx, cy, half, rise, false, false);
                break;
            case LEFT:
                chevron(cx, cy, half, rise, true, true);
                break;
            case RIGHT:
                chevron(cx, cy, half, rise, false, true);
                break;
            case SORT:
                // An arrow up on the left and an arrow down on the right, as the toolbar's sort.
                float apart = half * 0.95f;
                float reach = half * 1.15f;
                line(cx - apart, cy + reach, cx - apart, cy - reach);
                chevron(cx - apart, cy - reach + rise, half * 0.55f, rise, true, false);
                line(cx + apart, cy - reach, cx + apart, cy + reach);
                chevron(cx + apart, cy + reach - rise, half * 0.55f, rise, false, false);
                break;
            case TOP:
                chevron(cx, cy + rise * 0.8f, half, rise, true, false);
                line(cx - half, cy - rise * 1.6f, cx + half, cy - rise * 1.6f);
                break;
            case END:
                chevron(cx, cy - rise * 0.8f, half, rise, false, false);
                line(cx - half, cy + rise * 1.6f, cx + half, cy + rise * 1.6f);
                break;
            case FIRST:
                chevron(cx + rise * 0.8f, cy, half, rise, true, true);
                line(cx - rise * 1.6f, cy - half, cx - rise * 1.6f, cy + half);
                break;
            case LAST:
                chevron(cx - rise * 0.8f, cy, half, rise, false, true);
                line(cx + rise * 1.6f, cy - half, cx + rise * 1.6f, cy + half);
                break;
            case OPEN:
                arrowsToX(cx, cy, half, rise, morph);
                break;
            case ENTER:
                // A rounded frame with an arrow going into it: open what is at the top.
                float box = half * 1.05f;
                path.addRoundRect(new RectF(cx - box, cy - box, cx + box, cy + box),
                        box * 0.35f, box * 0.35f, Path.Direction.CW);
                chevron(cx + rise * 0.3f, cy, half * 0.55f, rise * 0.6f, false, true);
                line(cx - box * 0.55f, cy, cx + rise * 0.9f, cy);
                break;
            case BACK:
                // An arrow pointing left, with its shaft.
                chevron(cx - half * 0.35f, cy, half * 0.75f, rise * 0.95f, true, true);
                line(cx - half * 0.35f - rise * 0.95f, cy, cx + half, cy);
                break;
            case COMMENTS:
                // A speech bubble, as Sync draws its comment count.
                float w = half * 1.05f;
                float h = half * 0.8f;
                RectF bubble = new RectF(cx - w, cy - h - rise * 0.4f, cx + w,
                        cy + h - rise * 0.4f);
                path.addRoundRect(bubble, h * 0.45f, h * 0.45f, Path.Direction.CW);
                path.moveTo(cx - w * 0.45f, bubble.bottom);
                path.lineTo(cx - w * 0.6f, bubble.bottom + rise * 1.3f);
                path.lineTo(cx - w * 0.05f, bubble.bottom);
                break;
            case CLOSE:
                // The same two arrows, met: so opening and closing can turn one into the other.
                arrowsToX(cx, cy, half, rise, 1f - morph);
                break;
            case REFRESH:
                // Clockwise from just below three o'clock round to the upper right, with the
                // arrowhead at that end pointing the way the arc runs.
                float r = half;
                RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);
                path.addArc(oval, 20f, 300f);
                double end = Math.toRadians(-40);
                float tx = cx + (float) (r * Math.cos(end));
                float ty = cy + (float) (r * Math.sin(end));
                double along = end + Math.PI / 2;
                float head = size * 0.11f;
                for (double wing : new double[] {Math.toRadians(150), Math.toRadians(-150)}) {
                    path.moveTo(tx, ty);
                    path.lineTo(tx + (float) (head * Math.cos(along + wing)),
                            ty + (float) (head * Math.sin(along + wing)));
                }
                break;
        }
        canvas.drawPath(path, paint);
    }

    /**
     * The up and down arrows of the closed pill, or the X that closes it, or anything between.
     * The X is the two arrows passed through each other until their points meet in the middle:
     * the up arrow moves down to be its lower half and the down arrow up to be its upper half.
     * Apart, they sit far enough from each other to read as up and down, not as one diamond.
     */
    private void arrowsToX(float cx, float cy, float half, float rise, float toX) {
        float t = Math.max(0f, Math.min(1f, toX));
        float c = half * 0.8f;
        float apart = rise * 1.9f;
        float width = lerp(half * 0.8f, c, t);
        float height = lerp(rise * 0.8f, c / 2f, t);
        float offset = lerp(apart, -c / 2f, t);
        chevron(cx, cy - offset, width, height, true, false);
        chevron(cx, cy + offset, width, height, false, false);
    }

    private static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }

    /** Moves the arrows towards the X, or the X towards the arrows, and draws again. */
    void setMorph(float morph) {
        if (this.morph != morph) {
            this.morph = morph;
            invalidateSelf();
        }
    }

    /** A chevron centered on the point, pointing up or left where {@code back} is set. */
    private void chevron(float cx, float cy, float half, float rise, boolean back,
                         boolean sideways) {
        float tip = back ? -rise : rise;
        if (sideways) {
            path.moveTo(cx - tip, cy - half);
            path.lineTo(cx + tip, cy);
            path.lineTo(cx - tip, cy + half);
        } else {
            path.moveTo(cx - half, cy - tip);
            path.lineTo(cx, cy + tip);
            path.lineTo(cx + half, cy - tip);
        }
    }

    private void line(float x1, float y1, float x2, float y2) {
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {
        paint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

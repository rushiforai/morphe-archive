package app.morphe.extension.syncforreddit.ui.glass;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.animation.PathInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * An icon that turns into another rather than being swapped for it.
 *
 * <p>Each kind is drawn in a box of twenty-four, as Tabler's icons are, from shapes whose corners
 * move between the two states, so any point between them is a shape of its own. Where Sync would
 * have swapped one picture for the other, this is told which state it should be in and moves
 * there.
 */
final class MorphIcon extends Drawable {
    /** A chevron pointing up, whose two strokes swing round into an X. */
    static final int CHEVRON_TO_CLOSE = 0;
    /** Two pause bars, which fold into the two halves of a play triangle. */
    static final int PAUSE_TO_PLAY = 1;
    /** A speaker with its sound waves, which fade as a slash is drawn across it. */
    static final int SOUND_TO_MUTE = 2;

    private static final PathInterpolator CURVE = new PathInterpolator(0.2f, 0f, 0f, 1f);
    private static final long MS = 320;

    private final int kind;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    /** 0 is the first state of the pair, 1 the second. */
    private float state;
    private boolean target;
    @Nullable
    private ValueAnimator moving;

    /** The size of the icon it stands in for, so a button draws it at that size. */
    private final int size;

    MorphIcon(int kind, int color, int size) {
        this.kind = kind;
        this.size = size;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL);
        setColor(color);
    }

    void setColor(int color) {
        // Asked for on every frame, and a redraw asked for on every frame never ends: the viewer
        // drew sixty times a second for as long as a picture was open.
        if (line.getColor() == color && fill.getColor() == color) return;
        line.setColor(color);
        fill.setColor(color);
        invalidateSelf();
    }

    /** @return The state it is in, or on its way to. */
    boolean isSecond() {
        return target;
    }

    /**
     * Holds the icon part of the way between its two states, for a change that is being dragged
     * rather than tapped, so the icon moves with whatever is moving.
     */
    void hold(float at) {
        if (moving != null) {
            moving.cancel();
            moving = null;
        }
        float clamped = Math.max(0f, Math.min(1f, at));
        if (clamped == state) return;
        state = clamped;
        target = clamped >= 0.5f;
        invalidateSelf();
    }

    /** Moves to one state or the other, at once or by animating. */
    void become(boolean second, boolean animate) {
        if (second == target && (moving != null || state == (second ? 1f : 0f))) {
            return;
        }
        target = second;
        if (moving != null) {
            moving.cancel();
            moving = null;
        }
        float to = second ? 1f : 0f;
        if (!animate) {
            state = to;
            invalidateSelf();
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(state, to);
        animator.setDuration(Math.round(MS * GlassConfig.speed));
        animator.setInterpolator(CURVE);
        animator.addUpdateListener(a -> {
            state = (float) a.getAnimatedValue();
            invalidateSelf();
        });
        moving = animator;
        animator.start();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        float size = Math.min(bounds.width(), bounds.height());
        if (size <= 0) return;
        float unit = size / 24f;
        canvas.save();
        canvas.translate(bounds.exactCenterX() - size / 2f, bounds.exactCenterY() - size / 2f);
        canvas.scale(unit, unit);
        line.setStrokeWidth(2f);
        switch (kind) {
            case CHEVRON_TO_CLOSE: chevronToClose(canvas); break;
            case PAUSE_TO_PLAY: pauseToPlay(canvas); break;
            default: soundToMute(canvas); break;
        }
        canvas.restore();
    }

    private static float mix(float from, float to, float at) {
        return from + (to - from) * at;
    }

    /** Two strokes meeting at the top of a chevron, swinging out to cross as an X. */
    /**
     * Tabler's chevron-up and its X. The X is four legs from its middle, and the chevron is two
     * from its point, each exactly as long as one of the X's, pointing where the X's lower two
     * do. So going to the chevron, the upper two legs fold down onto the lower two as the middle
     * rises to the chevron's point, and no leg changes length.
     */
    private void chevronToClose(Canvas canvas) {
        float t = state;
        float cx = 12f;
        float cy = mix(9f, 12f, t);
        // Down-left and down-right, which the lower legs keep throughout.
        leg(canvas, cx, cy, 135f);
        leg(canvas, cx, cy, 45f);
        // The upper legs, folded onto those at the chevron and opened out to the X.
        leg(canvas, cx, cy, mix(135f, 225f, t));
        leg(canvas, cx, cy, mix(45f, -45f, t));
    }

    /** The length of one leg of the X, and of the chevron, in Tabler's 24 units. */
    private static final float LEG = (float) Math.sqrt(72);

    private void leg(Canvas canvas, float cx, float cy, float degrees) {
        double at = Math.toRadians(degrees);
        canvas.drawLine(cx, cy, cx + LEG * (float) Math.cos(at), cy + LEG * (float) Math.sin(at),
                line);
    }

    /**
     * Each pause bar is a quadrilateral, and each half of the play triangle is one too, so each
     * bar folds into one half.
     */
    private void pauseToPlay(Canvas canvas) {
        float t = state;
        quad(canvas,
                mix(6, 7, t), mix(5, 4, t),
                mix(10, 13, t), mix(5, 7.5f, t),
                mix(10, 13, t), mix(19, 16.5f, t),
                mix(6, 7, t), mix(19, 20, t));
        quad(canvas,
                mix(14, 12.9f, t), mix(5, 7.4f, t),
                mix(18, 20, t), mix(5, 12, t),
                mix(18, 20, t), mix(19, 12, t),
                mix(14, 12.9f, t), mix(19, 16.6f, t));
    }

    private void quad(Canvas canvas, float ax, float ay, float bx, float by,
            float cx, float cy, float dx, float dy) {
        path.reset();
        path.moveTo(ax, ay);
        path.lineTo(bx, by);
        path.lineTo(cx, cy);
        path.lineTo(dx, dy);
        path.close();
        canvas.drawPath(path, fill);
    }

    /** A speaker whose two waves fade as a slash is drawn across it from corner to corner. */
    private void soundToMute(Canvas canvas) {
        float t = state;
        path.reset();
        path.moveTo(6, 15);
        path.lineTo(4, 15);
        path.rLineTo(0, -6);
        path.lineTo(6, 9);
        path.lineTo(10.5f, 5);
        path.lineTo(10.5f, 19);
        path.close();
        canvas.drawPath(path, line);
        int alpha = line.getAlpha();
        line.setAlpha(Math.round(alpha * (1f - t)));
        path.reset();
        path.moveTo(15, 8);
        path.quadTo(17.5f, 12, 15, 16);
        canvas.drawPath(path, line);
        path.reset();
        path.moveTo(17.7f, 5);
        path.quadTo(22.5f, 12, 17.7f, 19);
        canvas.drawPath(path, line);
        line.setAlpha(alpha);
        if (t > 0f) {
            canvas.drawLine(3, 3, mix(3, 21, t), mix(3, 21, t), line);
        }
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
        line.setAlpha(alpha);
        fill.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {
        line.setColorFilter(filter);
        fill.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

package app.southstar21.extension.instagram.mascot;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * A view that shows one live mascot: a {@link Body} drawn by {@link MascotArt}, ticking on
 * the next animation frame only while the body moves. Used for the overlay and for every
 * preview (studio stage, page card, sheets), so previews are the real thing.
 * <p>
 * The body is drawn with its feet at the bottom center of the view, minus
 * {@link #setBaseInset(float)}; the view is about 2 sizes wide and 2.2 tall so hats, hearts and
 * z's fit. CONTRACT (owned by the art work): keep these signatures.
 * <p>
 * Exactly: it measures {@code 2 * size} wide and {@code 2.2 * size + inset} tall (unless its
 * parent asks for a fixed size), and the feet sit at ({@code width / 2}, {@code height - inset}).
 * <p>
 * Frames: it steps the body every frame while something moves, every
 * {@link Body#IDLE_FRAME_MS} while it only breathes, and not at all once it's asleep and
 * settled, or while the view is detached or hidden. A step that changes nothing on screen
 * isn't drawn. With the system's animations off (reduced motion) the body settles at once.
 */
public class MascotView extends View {
    private final Body body = new Body();
    private final float density;
    private float size;
    private float baseInset;
    private boolean tapToPet = true;
    private boolean hoverThrough;

    /** A step is posted (on the next frame or after a delay). */
    private boolean ticking;
    private final Runnable tick = this::tick;
    /** What was drawn last, to skip steps that change nothing on screen. */
    private final Pose drawn = new Pose();
    private boolean drawnValid;

    private float downX, downY;
    private long downTime;
    private boolean tapCandidate;

    public MascotView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        size = 36 * density;
        body.setSize(size);
        setClickable(true);
    }

    public Body body() {
        return body;
    }

    /** Body width in px. Call before layout; the view measures to fit (see class doc). */
    public void setBodySize(float px) {
        if (px <= 0 || px == size) return;
        size = px;
        body.setSize(px);
        requestLayout();
        drawnValid = false;
        invalidate();
    }

    /** Space under the feet, px (e.g. so it stands on a line inside the view). */
    public void setBaseInset(float px) {
        if (px == baseInset) return;
        baseInset = px;
        requestLayout();
        drawnValid = false;
        invalidate();
    }

    /** Where the feet are, in this view's coordinates. */
    public float feetX() {
        return getWidth() / 2f;
    }

    public float feetY() {
        return getHeight() - baseInset;
    }

    /** When true (the default for previews), a tap pets it. The overlay sets false and handles touch itself. */
    public void setTapToPet(boolean tapToPet) {
        this.tapToPet = tapToPet;
        setClickable(tapToPet);
    }

    /**
     * When true, touch exploration (TalkBack's hover) goes through it to what's under it. The
     * overlay on the bar stands over the selected tab, and that tab should be found there; the
     * mascot is still reached by swiping, with its actions.
     */
    public void setHoverThrough(boolean through) {
        hoverThrough = through;
    }

    @Override
    protected boolean dispatchHoverEvent(MotionEvent event) {
        if (hoverThrough) return false;
        return super.dispatchHoverEvent(event);
    }

    /** Asks for frames until the body settles; call after poking the body from outside. */
    public void wakeFrames() {
        if (!canTick()) return;
        // Whatever was planned (maybe a slow idle tick), step on the very next frame instead.
        removeCallbacks(tick);
        ticking = true;
        postOnAnimation(tick);
    }

    private void tick() {
        ticking = false;
        if (!canTick()) return;
        long now = SystemClock.uptimeMillis();
        boolean more = body.step(now);
        if (!drawnValid || !same(drawn, body.pose)) invalidate();
        if (!more) return;
        long delay = body.nextFrameDelayMs(now);
        ticking = true;
        if (delay <= 0) postOnAnimation(tick);
        else postOnAnimationDelayed(tick, delay);
    }

    /**
     * Attached, shown, and its window visible: isShown() alone stays true while the app is in the
     * background, so a poke from outside then would tick (unseen) until the window comes back.
     */
    private boolean canTick() {
        return isAttachedToWindow() && isShown() && getWindowVisibility() == VISIBLE;
    }

    private void stopFrames() {
        removeCallbacks(tick);
        ticking = false;
    }

    // region View

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = (int) Math.ceil(2 * size);
        int h = (int) Math.ceil(2.2f * size + baseInset);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        MascotArt.draw(canvas, body.pose, feetX(), feetY(), size);
        copy(body.pose, drawn);
        drawnValid = true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        body.setReducedMotion(reducedMotion());
        wakeFrames();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopFrames();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (isShown()) {
            if (!ticking) wakeFrames();
        } else {
            stopFrames();
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE && isShown()) {
            body.setReducedMotion(reducedMotion());
            if (!ticking) wakeFrames();
        } else if (visibility != VISIBLE) {
            stopFrames();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!tapToPet) return super.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                downTime = event.getEventTime();
                tapCandidate = true;
                return true;
            case MotionEvent.ACTION_MOVE: {
                float slop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
                if (Math.abs(event.getX() - downX) > slop || Math.abs(event.getY() - downY) > slop) tapCandidate = false;
                return true;
            }
            case MotionEvent.ACTION_UP:
                if (tapCandidate && event.getEventTime() - downTime < ViewConfiguration.getLongPressTimeout()) {
                    body.pet();
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    wakeFrames();
                    performClick();
                }
                tapCandidate = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                tapCandidate = false;
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    // endregion

    // region Helpers

    /** The system's animations are off (developer options or accessibility "remove animations"). */
    private boolean reducedMotion() {
        if (!ValueAnimator.areAnimatorsEnabled()) return true;
        try {
            return Settings.Global.getFloat(getContext().getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean same(Pose a, Pose b) {
        return a.character == b.character && a.hue == b.hue && a.wear == b.wear && a.secret == b.secret
                && a.expression == b.expression && a.lookX == b.lookX && a.lookY == b.lookY && a.blink == b.blink
                && a.scaleX == b.scaleX && a.scaleY == b.scaleY && a.rotation == b.rotation && a.facing == b.facing
                && a.runPhase == b.runPhase && a.running == b.running && a.lift == b.lift && a.alpha == b.alpha
                && a.zzz == b.zzz && a.holding == b.holding && a.hearts[0] == b.hearts[0]
                && a.hearts[1] == b.hearts[1] && a.hearts[2] == b.hearts[2];
    }

    private static void copy(Pose from, Pose to) {
        to.character = from.character;
        to.hue = from.hue;
        to.wear = from.wear;
        to.secret = from.secret;
        to.expression = from.expression;
        to.lookX = from.lookX;
        to.lookY = from.lookY;
        to.blink = from.blink;
        to.scaleX = from.scaleX;
        to.scaleY = from.scaleY;
        to.rotation = from.rotation;
        to.facing = from.facing;
        to.runPhase = from.runPhase;
        to.running = from.running;
        to.lift = from.lift;
        to.alpha = from.alpha;
        to.zzz = from.zzz;
        to.holding = from.holding;
        System.arraycopy(from.hearts, 0, to.hearts, 0, 3);
    }

    // endregion
}

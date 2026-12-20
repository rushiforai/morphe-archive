package app.tweakbox.extension.reddit;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

/** Shows one section at a time. A sideways swipe or a tap on another tab slides the next one in. */
final class ChatSectionPager extends FrameLayout {
    interface Host {
        /** Put the neighbouring section on screen with {@link #show}. False when there is none. */
        boolean turn(int step);
        /** The swipe ended. When it went back, the section from before the swipe has to be shown again. */
        void turned(boolean stayed);
        /** How much of the previous section is still in view, from 1 to 0. */
        void moved(float remaining);
    }

    /** Contract I02: one length and one curve for the content, the underline and the title colours. */
    private static final int SLIDE_MS = 200;
    private static final Interpolator SLIDE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    private final Host host;
    private final int slop, flingSpeed;
    private View shown, leaving;
    /** The shown section came from the end (1) or the start (-1) of the tab strip. */
    private int side;
    private float remaining;
    private ValueAnimator slide;
    private VelocityTracker velocity;
    private float downX, downY, originX;
    private boolean dragging, refused;

    ChatSectionPager(Context context, Host host) {
        super(context);
        this.host = host;
        if (Diagnostics.RECORDING) Diagnostics.delegated(this, "search.pager");
        ViewConfiguration config = ViewConfiguration.get(context);
        slop = config.getScaledTouchSlop();
        flingSpeed = config.getScaledMinimumFlingVelocity() * 4;
    }

    boolean moving() { return leaving != null; }

    /** {@code step} tells from which side the section comes. Zero puts it in place at once. */
    void show(View next, int step) {
        if (next == shown) return;
        settleNow();
        if (next == shown) return;
        leaving = null;
        remaining = 0f;
        View previous = shown;
        shown = next;
        next.setVisibility(VISIBLE);
        boolean animate = step != 0 && previous != null && getWidth() > 0 && isShown()
                && (dragging || ValueAnimator.areAnimatorsEnabled());
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child != next && !(animate && child == previous)) child.setVisibility(GONE);
        }
        if (!animate) {
            next.setTranslationX(0f);
            host.moved(0f);
            return;
        }
        leaving = previous;
        side = step;
        move(1f);
        // The new section is laid out in this frame. Starting the clock now would skip the first part of the slide.
        if (!dragging) {
            pending = () -> {
                pending = null;
                if (leaving != null && slide == null && !dragging) slideTo(0f, 0f, null);
            };
            postOnAnimation(pending);
        }
    }

    private Runnable pending;

    private int direction() { return getLayoutDirection() == LAYOUT_DIRECTION_RTL ? -side : side; }

    private void move(float value) {
        remaining = value;
        if (leaving == null) return;
        int width = getWidth();
        shown.setTranslationX(direction() * value * width);
        leaving.setTranslationX(direction() * (value - 1f) * width);
        host.moved(value);
    }

    private void slideTo(float end, float speed, Runnable after) {
        ValueAnimator animator = ValueAnimator.ofFloat(remaining, end);
        // A fast swipe keeps its speed instead of slowing down to the usual pace.
        long time = speed <= 0 ? SLIDE_MS
                : Math.max(90, Math.min(SLIDE_MS, (long) (3000f * Math.abs(remaining - end) * getWidth() / speed)));
        animator.setDuration(ValueAnimator.areAnimatorsEnabled() ? time : 0);
        animator.setInterpolator(SLIDE);
        animator.addUpdateListener(a -> move((float) a.getAnimatedValue()));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                if (slide != animation) return;
                slide = null;
                rest();
                if (after != null) after.run();
            }
        });
        slide = animator;
        animator.start();
    }

    private void rest() {
        View gone = leaving;
        boolean back = remaining > 0.5f;
        leaving = null;
        remaining = 0f;
        if (gone != null && !back) {
            gone.setVisibility(GONE);
            gone.setTranslationX(0f);
        }
        if (!back && shown != null) shown.setTranslationX(0f);
        if (!back) host.moved(0f);
    }

    /** A new touch or another section ends what is still sliding. */
    void settleNow() {
        if (pending != null) {
            removeCallbacks(pending);
            pending = null;
            if (leaving != null && !dragging) {
                move(0f);
                rest();
                return;
            }
        }
        if (slide != null) slide.end();
        else if (leaving != null && !dragging) rest();
    }

    /** Content that scrolls sideways itself keeps the touch. */
    private static boolean scrolls(View view, int direction, float x, float y) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                float cx = x + group.getScrollX() - child.getLeft() - child.getTranslationX();
                float cy = y + group.getScrollY() - child.getTop() - child.getTranslationY();
                if (child.getVisibility() == VISIBLE && cx >= 0 && cy >= 0 && cx < child.getWidth()
                        && cy < child.getHeight() && scrolls(child, direction, cx, cy)) return true;
            }
        }
        return view.canScrollHorizontally(direction);
    }

    private boolean start(MotionEvent event) {
        if (dragging || refused) return dragging;
        float dx = event.getX() - downX, dy = event.getY() - downY;
        if (Math.abs(dx) < slop && Math.abs(dy) < slop) return false;
        // Mostly sideways. Anything else belongs to the list.
        if (Math.abs(dx) < 1.5f * Math.abs(dy) || scrolls(this, dx < 0 ? 1 : -1, downX, downY)) {
            refused = true;
            return false;
        }
        int step = dx < 0 == (getLayoutDirection() != LAYOUT_DIRECTION_RTL) ? 1 : -1;
        dragging = true;
        if (!host.turn(step) || leaving == null) {
            dragging = false;
            refused = true;
            return false;
        }
        originX = event.getX();
        getParent().requestDisallowInterceptTouchEvent(true);
        return true;
    }

    private void track(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            settleNow();
            if (velocity != null) velocity.recycle();
            velocity = VelocityTracker.obtain();
            downX = event.getX();
            downY = event.getY();
            dragging = false;
            refused = false;
        }
        if (velocity != null) velocity.addMovement(event);
        if (event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN && !dragging) refused = true;
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        track(event);
        return event.getActionMasked() == MotionEvent.ACTION_MOVE && start(event);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        // The intercepting call has seen the press already.
        if (action != MotionEvent.ACTION_DOWN) track(event);
        if (action == MotionEvent.ACTION_MOVE && start(event)) {
            float moved = -direction() * (event.getX() - originX);
            move(Math.max(0f, Math.min(1f, 1f - moved / Math.max(1, getWidth()))));
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            finish(action == MotionEvent.ACTION_CANCEL);
        }
        return true;
    }

    private void finish(boolean cancelled) {
        if (!dragging) return;
        float speed = 0f;
        if (velocity != null) {
            velocity.computeCurrentVelocity(1000);
            speed = -direction() * velocity.getXVelocity();
            velocity.recycle();
            velocity = null;
        }
        dragging = false;
        if (leaving == null) {
            // Something else replaced the section during the swipe.
            host.turned(true);
            return;
        }
        boolean stays = !cancelled && (speed > flingSpeed || (speed > -flingSpeed && remaining < 0.5f));
        slideTo(stays ? 0f : 1f, Math.abs(speed), () -> host.turned(stays));
    }
}

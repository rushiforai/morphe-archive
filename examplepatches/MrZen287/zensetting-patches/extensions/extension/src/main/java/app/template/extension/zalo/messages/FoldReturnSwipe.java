package app.template.extension.zalo.messages;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.template.extension.zalo.ui.ZenGesture;
import app.template.extension.zalo.ui.ZenMotion;

import java.util.function.BooleanSupplier;

/** A right swipe on a full-screen Fold dialog returns to the empty Messages pane. */
public final class FoldReturnSwipe extends FrameLayout {
    static final int RIGHT_ENTRANCE_MS = ZenMotion.FOLD_ENTER_MS;
    static final int EXIT_MS = ZenMotion.EXIT_MS;
    static final int RETURN_MS = ZenMotion.RETURN_MS;
    static final android.view.animation.Interpolator RIGHT_ENTRANCE = ZenMotion.slideEnter();
    private final Dialog dialog;
    private final View page;
    private final View underlay;
    private final BooleanSupplier split;
    private final Runnable dismiss;
    private final int slop;
    private final int minimumFling;
    private final ZenGesture.Tracker velocity;
    private float downX;
    private float downY;
    private boolean candidate;
    private boolean dragging;
    private boolean settling;
    private android.animation.ValueAnimator settleAnimation;
    private Runnable revealChanged;
    // [Antigravity 2026-12-06] Optional right-to-left swipe callback (synced threshold with right-swipe)
    private Runnable leftSwipeAction;
    private java.util.function.BooleanSupplier leftSwipeEnabled = () -> false;
    private java.util.function.BooleanSupplier leftSwipeBlocked = () -> false;
    private boolean leftDragging;
    private float dragOrigin;
    private float pendingOffset;
    private boolean framePending;
    private final Runnable dragFrame = () -> {
        framePending = false;
        if (dragging) render(pendingOffset);
    };

    public static void install(Dialog dialog, View page, BooleanSupplier split, Runnable dismiss) {
        if (!(page.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) page.getParent();
        int index = parent.indexOfChild(page);
        ViewGroup.LayoutParams params = page.getLayoutParams();
        parent.removeViewAt(index);
        FoldReturnSwipe wrapper = new FoldReturnSwipe(dialog, page, null, split, dismiss);
        parent.addView(wrapper, index, params);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    public static void slideIn(View view) {
        slideIn(view, 1f);
    }

    public static void slideInFromLeft(View view) {
        slideIn(view, -1f);
    }

    static void slideInFromLeft(View view, int duration) {
        slideIn(view, -1f, duration);
    }

    private static void slideIn(View view, float start) {
        slideIn(view, start, RIGHT_ENTRANCE_MS);
    }

    private static void slideIn(View view, float start, int duration) {
        if (!ZenMotion.enabled()) return;
        android.view.animation.TranslateAnimation slide = new android.view.animation.TranslateAnimation(
            android.view.animation.Animation.RELATIVE_TO_SELF, start,
            android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
            android.view.animation.Animation.ABSOLUTE, 0f,
            android.view.animation.Animation.ABSOLUTE, 0f);
        slide.setInterpolator(RIGHT_ENTRANCE);
        slide.setDuration(duration);
        view.startAnimation(slide);
    }

    public static FoldReturnSwipe detail(View page, View underlay, BooleanSupplier split, Runnable dismiss) {
        return new FoldReturnSwipe(null, page, underlay, split, dismiss);
    }

    private FoldReturnSwipe(Dialog dialog, View page, View underlay, BooleanSupplier split, Runnable dismiss) {
        super(page.getContext());
        this.dialog = dialog;
        this.page = page;
        this.underlay = underlay;
        this.split = split;
        this.dismiss = dismiss;
        ViewConfiguration configuration = ViewConfiguration.get(getContext());
        slop = configuration.getScaledTouchSlop();
        minimumFling = configuration.getScaledMinimumFlingVelocity();
        velocity = new ZenGesture.Tracker(configuration.getScaledMaximumFlingVelocity());
        if (underlay != null) {
            addView(underlay, new FrameLayout.LayoutParams(-1, -1));
        }
        addView(page, new FrameLayout.LayoutParams(-1, -1));
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            velocity.resetAndTrack(event);
        } else {
            velocity.addMovement(event);
        }
        boolean handled = super.dispatchTouchEvent(event);
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) velocity.recycle();
        return handled;
    }

    @Override protected void onDetachedFromWindow() {
        cancelMotion();
        velocity.recycle();
        super.onDetachedFromWindow();
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        if (settling) return true;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            dragging = false;
            leftDragging = false;
            downX = event.getRawX();
            downY = event.getRawY();
            boolean blocked = ZenGesture.blocksHorizontalSwipe(page, (int) downX, (int) downY);
            candidate = split.getAsBoolean() && (dialog == null || FoldMessages.isFoldWidth(this)) && !blocked;
        } else if (action == MotionEvent.ACTION_MOVE && candidate) {
            float dx = event.getRawX() - downX;
            float dy = Math.abs(event.getRawY() - downY);
            if (dx > 0f && ZenGesture.locksHorizontal(dx, dy, slop)) {
                page.clearAnimation();
                dragging = true;
                dragOrigin = event.getRawX() - Math.min(slop, dx - slop);
                move(event);
                return true;
            }
            if ((leftSwipeEnabled.getAsBoolean() || leftSwipeBlocked.getAsBoolean())
                    && dx < 0f && ZenGesture.locksHorizontal(-dx, dy, slop)) {
                page.clearAnimation();
                page.animate().cancel();
                leftDragging = true;
                return true;
            }
            if (dx < -slop || dy > slop) candidate = false;
        } else {
            candidate = false;
        }
        return false;
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (settling) return true;
        if (leftDragging) {
            boolean blocked = leftSwipeBlocked.getAsBoolean() && !leftSwipeEnabled.getAsBoolean();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE: {
                    if (!blocked) {
                        float offset = Math.max(0f, downX - event.getRawX());
                        float damped = Math.min(offset * 0.22f, Math.max(1f, getWidth()) * 0.14f);
                        page.setTranslationX(-damped);
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP: {
                    leftDragging = false;
                    if (blocked) return true;
                    float offset = Math.max(0f, downX - event.getRawX());
                    float speed = -velocity.xVelocity();
                    page.animate().translationX(0f).setDuration(140L).start();
                    if (ZenGesture.isCommit(offset, speed, getWidth(), slop, minimumFling)) {
                        ZenGesture.hapticTick(this);
                        if (leftSwipeAction != null) leftSwipeAction.run();
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_POINTER_DOWN:
                    leftDragging = false;
                    if (!blocked) page.animate().translationX(0f).setDuration(140L).start();
                    return true;
                default:
                    return true;
            }
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                return candidate;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && !onInterceptTouchEvent(event)) return candidate;
                move(event);
                return true;
            case MotionEvent.ACTION_UP:
                if (!dragging) return false;
                float offset = offsetFor(event);
                render(offset);
                float speed = velocity.xVelocity();
                boolean commit = ZenGesture.isCommit(offset, speed, getWidth(), slop, minimumFling);
                if (commit) ZenGesture.hapticTick(this);
                finish(commit, speed);
                return true;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (!dragging) return false;
                finish(false, 0f);
                return true;
            default:
                return true;
        }
    }

    private void move(MotionEvent event) {
        pendingOffset = offsetFor(event);
        if (!framePending) {
            framePending = true;
            postOnAnimation(dragFrame);
        }
    }

    private float offsetFor(MotionEvent event) {
        return ZenGesture.clampDragOffset(event.getRawX() - dragOrigin, getWidth());
    }

    public void setOnRevealChanged(Runnable callback) {
        revealChanged = callback;
    }

    public void setOnLeftSwipe(java.util.function.BooleanSupplier enabled, Runnable callback) {
        leftSwipeEnabled = enabled;
        leftSwipeAction = callback;
    }

    public void setLeftSwipeBlocked(java.util.function.BooleanSupplier blocked) {
        leftSwipeBlocked = blocked != null ? blocked : () -> false;
    }

    @Override public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        // Media grids request exclusive scrolling before the direction is known.
        // Keep observing horizontal drags while leaving vertical scrolling with the grid.
        if (disallowIntercept && candidate && (leftSwipeEnabled.getAsBoolean() || leftSwipeBlocked.getAsBoolean())) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            return;
        }
        super.requestDisallowInterceptTouchEvent(disallowIntercept);
    }

    public int getExposedWidth() {
        return page.getVisibility() == VISIBLE ? Math.round(page.getTranslationX()) : getWidth();
    }

    private void render(float offset) {
        page.setTranslationX(offset);
        if (revealChanged != null) revealChanged.run();
    }

    public void closeDetail() {
        if (settling) return;
        render(0f);
        finish(true, 0f);
    }

    public void setDetailVisible(boolean visible) {
        cancelMotion();
        settling = false;
        dragging = false;
        leftDragging = false;
        page.setTranslationX(0f);
        page.setVisibility(visible ? VISIBLE : INVISIBLE);
        if (revealChanged != null) revealChanged.run();
    }

    private void cancelMotion() {
        removeCallbacks(dragFrame);
        framePending = false;
        if (settleAnimation == null) return;
        android.animation.ValueAnimator previous = settleAnimation;
        settleAnimation = null;
        previous.cancel();
    }

    private void finish(boolean commit, float speed) {
        cancelMotion();
        dragging = false;
        settling = true;
        if (commit && dialog != null) {
            int id = getResources().getIdentifier("sliding_tabs", "id", getContext().getPackageName());
            FoldMessages.showMessagesHome(getContext(), dialog.findViewById(id));
        }
        Runnable end = () -> {
            if (underlay != null) setDetailVisible(!commit);
            else if (!commit) page.setTranslationX(0f);
            settling = false;
            if (commit && (dialog == null || dialog.isShowing())) dismiss.run();
        };
        if (!ZenMotion.enabled()) {
            end.run();
            return;
        }
        float start = page.getTranslationX();
        float distance = (commit ? getWidth() : 0f) - start;
        int duration = ZenMotion.settleDurationMs(distance, speed, getWidth(), commit ? EXIT_MS : RETURN_MS);
        if (duration <= 0) {
            end.run();
            return;
        }
        float slope = ZenMotion.releaseSlope(distance, speed, duration);
        settleAnimation = android.animation.ValueAnimator.ofFloat(0f, 1f);
        settleAnimation.setDuration(duration);
        settleAnimation.setInterpolator(ZenMotion.releaseHermite(slope));
        settleAnimation.addUpdateListener(frame -> render(start + distance * (Float) frame.getAnimatedValue()));
        settleAnimation.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                if (settleAnimation != animation) return;
                settleAnimation = null;
                end.run();
            }
        });
        settleAnimation.start();
    }
}

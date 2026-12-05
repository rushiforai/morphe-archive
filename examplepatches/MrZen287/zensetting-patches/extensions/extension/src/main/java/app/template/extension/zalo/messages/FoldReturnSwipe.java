package app.template.extension.zalo.messages;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.SeekBar;

import java.util.function.BooleanSupplier;

/** A right swipe on a full-screen Fold dialog returns to the empty Messages pane. */
public final class FoldReturnSwipe extends FrameLayout {
    static final int RIGHT_ENTRANCE_MS = 340;
    static final int EXIT_MS = 230;
    static final int RETURN_MS = 170;
    static final android.view.animation.Interpolator RIGHT_ENTRANCE =
        new android.view.animation.PathInterpolator(.20f, .56f, .30f, 1f);
    private final Dialog dialog;
    private final View page;
    private final View underlay;
    private final BooleanSupplier split;
    private final Runnable dismiss;
    private final int slop;
    private final int minimumFling;
    private final int maximumFling;
    private float downX;
    private float downY;
    private boolean candidate;
    private boolean dragging;
    private boolean settling;
    private VelocityTracker velocity;
    private android.animation.ValueAnimator settleAnimation;
    private Runnable revealChanged;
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

    static void slideInFromLeft(View view) {
        slideIn(view, -1f);
    }

    private static void slideIn(View view, float start) {
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
        android.view.animation.TranslateAnimation slide = new android.view.animation.TranslateAnimation(
            android.view.animation.Animation.RELATIVE_TO_SELF, start,
            android.view.animation.Animation.RELATIVE_TO_SELF, 0f,
            android.view.animation.Animation.ABSOLUTE, 0f,
            android.view.animation.Animation.ABSOLUTE, 0f);
        slide.setInterpolator(RIGHT_ENTRANCE);
        slide.setDuration(RIGHT_ENTRANCE_MS);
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
        maximumFling = configuration.getScaledMaximumFlingVelocity();
        if (underlay != null) {
            addView(underlay, new FrameLayout.LayoutParams(-1, -1));
        }
        addView(page, new FrameLayout.LayoutParams(-1, -1));
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            recycleVelocity();
            velocity = VelocityTracker.obtain();
        }
        if (velocity != null) velocity.addMovement(event);
        boolean handled = super.dispatchTouchEvent(event);
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) recycleVelocity();
        return handled;
    }

    @Override protected void onDetachedFromWindow() {
        cancelMotion();
        recycleVelocity();
        super.onDetachedFromWindow();
    }

    private void recycleVelocity() {
        if (velocity != null) velocity.recycle();
        velocity = null;
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        if (settling) return true;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            dragging = false;
            downX = event.getRawX();
            downY = event.getRawY();
            candidate = split.getAsBoolean() && (dialog == null || FoldMessages.isFoldWidth(this))
                && !blocksSwipe(page, (int) downX, (int) downY);
        } else if (action == MotionEvent.ACTION_MOVE && candidate) {
            float dx = event.getRawX() - downX;
            float dy = Math.abs(event.getRawY() - downY);
            if (dx > slop && dx > 1.35f * dy) {
                page.clearAnimation();
                dragging = true;
                dragOrigin = event.getRawX() - Math.min(slop, dx - slop);
                move(event);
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
                float speed = releaseSpeed();
                boolean passedDistance = offset >= Math.max(4f * slop, getWidth() * .18f);
                boolean fling = speed >= minimumFling && offset >= Math.max(2f * slop, getWidth() * .07f);
                finish(fling || (passedDistance && speed > -minimumFling), speed);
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
        return Math.min(getWidth(), Math.max(0f, event.getRawX() - dragOrigin));
    }

    private float releaseSpeed() {
        if (velocity == null) return 0f;
        velocity.computeCurrentVelocity(1000, maximumFling);
        return velocity.getXVelocity();
    }

    public void setOnRevealChanged(Runnable callback) {
        revealChanged = callback;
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
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) {
            end.run();
            return;
        }
        float start = page.getTranslationX();
        float distance = (commit ? getWidth() : 0f) - start;
        if (Math.abs(distance) < 1f) {
            end.run();
            return;
        }
        float towardTarget = Math.max(0f, speed * Math.signum(distance));
        int maxDuration = commit ? EXIT_MS : RETURN_MS;
        float nominalSpeed = Math.max(1, getWidth()) * 1000f / maxDuration;
        int duration = Math.round(1000f * Math.abs(distance) / Math.max(nominalSpeed, towardTarget));
        duration = Math.max(95, Math.min(maxDuration, duration));
        // Start with the measured release velocity and settle to zero without overshooting.
        float slope = Math.min(2.6f, towardTarget * duration / (1000f * Math.abs(distance)));
        settleAnimation = android.animation.ValueAnimator.ofFloat(0f, 1f);
        settleAnimation.setDuration(duration);
        settleAnimation.setInterpolator(t -> t * (t * (3f - 2f * t) + slope * (1f - t) * (1f - t)));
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

    private static boolean blocksSwipe(View view, int x, int y) {
        if (!view.isShown()) return false;
        if (view instanceof SeekBar || view instanceof EditText || view instanceof HorizontalScrollView) {
            Rect bounds = new Rect();
            int[] position = new int[2];
            if (!view.getLocalVisibleRect(bounds)) return false;
            view.getLocationOnScreen(position);
            bounds.offset(position[0], position[1]);
            return bounds.contains(x, y);
        }
        if (view instanceof ViewGroup) {
            ViewGroup children = (ViewGroup) view;
            for (int i = 0; i < children.getChildCount(); i++) {
                if (blocksSwipe(children.getChildAt(i), x, y)) return true;
            }
        }
        return false;
    }
}

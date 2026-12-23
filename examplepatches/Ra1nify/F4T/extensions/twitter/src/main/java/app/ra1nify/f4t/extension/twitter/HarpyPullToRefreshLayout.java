package app.ra1nify.f4t.extension.twitter;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;

/**
 * Pure-framework pull-to-refresh container (no androidx dependency).
 * Wraps a scrollable child and renders a Harpy-styled circular refresh indicator.
 */
final class HarpyPullToRefreshLayout extends FrameLayout {

    interface OnRefreshListener {
        void onRefresh();
    }

    private static final long AUTO_DISMISS_MS = 4500L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final int touchSlop;
    private final float triggerPx;
    private final float maxPullPx;
    private final float hiddenOffsetPx;
    private final float restingOffsetPx;

    private HarpyTheme theme;
    private View scrollTarget;
    private OnRefreshListener listener;

    private final FrameLayout indicator;
    private final ImageView iconView;
    private final HarpySpinner progressBar;

    private int activePointerId = MotionEvent.INVALID_POINTER_ID;
    private float downX;
    private float downY;
    private float currentPull;
    private boolean dragging;
    private boolean refreshing;

    private final Runnable autoDismissTask = new Runnable() {
        @Override
        public void run() {
            setRefreshing(false);
        }
    };

    HarpyPullToRefreshLayout(Context context, HarpyTheme theme) {
        super(context);
        this.theme = theme;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.triggerPx = dp(64);
        this.maxPullPx = dp(124);
        this.hiddenOffsetPx = -dp(48);
        this.restingOffsetPx = dp(12);

        indicator = new FrameLayout(context);
        FrameLayout.LayoutParams indicatorLp =
                new FrameLayout.LayoutParams(dp(40), dp(40));
        indicatorLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        indicatorLp.topMargin = dp(8);
        indicator.setLayoutParams(indicatorLp);

        iconView = HarpyIcons.create(context, HarpyIcons.Icon.REFRESH, dp(20), theme.accent);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(dp(20), dp(20));
        iconLp.gravity = Gravity.CENTER;
        indicator.addView(iconView, iconLp);

        progressBar = new HarpySpinner(context, theme);
        progressBar.setVisibility(View.GONE);
        FrameLayout.LayoutParams progLp = new FrameLayout.LayoutParams(dp(20), dp(20));
        progLp.gravity = Gravity.CENTER;
        indicator.addView(progressBar, progLp);

        indicator.setAlpha(0f);
        indicator.setTranslationY(hiddenOffsetPx);
        indicator.setVisibility(View.GONE);
        addView(indicator);
        applyTheme();
    }

    @Override
    public void onViewAdded(View child) {
        super.onViewAdded(child);
        if (indicator != null && child != indicator) {
            indicator.bringToFront();
        }
    }

    void setScrollTarget(View target) {
        this.scrollTarget = target;
    }

    void setTopOffsetPx(int px) {
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) indicator.getLayoutParams();
        lp.topMargin = Math.max(0, px) + dp(8);
        indicator.setLayoutParams(lp);
    }

    void setOnRefreshListener(OnRefreshListener listener) {
        this.listener = listener;
    }

    void setTheme(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        applyTheme();
    }

    boolean isRefreshing() {
        return refreshing;
    }

    void setRefreshing(boolean active) {
        handler.removeCallbacks(autoDismissTask);
        if (active) {
            refreshing = true;
            dragging = false;
            currentPull = triggerPx;
            iconView.setVisibility(View.GONE);
            progressBar.setVisibility(View.VISIBLE);
            indicator.animate().cancel();
            indicator.setVisibility(View.VISIBLE);
            indicator.animate()
                    .translationY(restingOffsetPx)
                    .alpha(1f)
                    .setDuration(180)
                    .setListener(null)
                    .start();
            handler.postDelayed(autoDismissTask, AUTO_DISMISS_MS);
        } else {
            refreshing = false;
            currentPull = 0f;
            animateIndicatorHide();
        }
    }

    private void applyTheme() {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.alternateCard);
        bg.setStroke(dp(1), theme.divider);
        indicator.setBackground(bg);
        HarpyIcons.setIcon(iconView, HarpyIcons.Icon.REFRESH, dp(20), theme.accent);
        progressBar.setTheme(theme);
    }

    private boolean canChildScrollUp() {
        View target = scrollTarget;
        if (target == null) {
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child != indicator) {
                    target = child;
                    break;
                }
            }
        }
        return target != null && target.canScrollVertically(-1);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (listener == null || refreshing || !isEnabled() || canChildScrollUp()) {
            return false;
        }
        int action = ev.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                activePointerId = ev.getPointerId(0);
                downX = ev.getX();
                downY = ev.getY();
                dragging = false;
                currentPull = 0f;
                break;
            case MotionEvent.ACTION_MOVE:
                if (activePointerId == MotionEvent.INVALID_POINTER_ID) return false;
                int index = ev.findPointerIndex(activePointerId);
                if (index < 0) return false;
                float dx = ev.getX(index) - downX;
                float dy = ev.getY(index) - downY;
                if (dy > touchSlop && dy > Math.abs(dx) * 1.2f && !canChildScrollUp()) {
                    dragging = true;
                    ViewParent parent = getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                dragging = false;
                break;
            default:
                break;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (listener == null || refreshing || !isEnabled()) {
            return super.onTouchEvent(ev);
        }
        int action = ev.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                activePointerId = ev.getPointerId(0);
                downX = ev.getX();
                downY = ev.getY();
                dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE: {
                if (activePointerId == MotionEvent.INVALID_POINTER_ID) return false;
                int index = ev.findPointerIndex(activePointerId);
                if (index < 0) return false;
                float dy = ev.getY(index) - downY;
                if (!dragging && dy > touchSlop && !canChildScrollUp()) {
                    dragging = true;
                }
                if (dragging) {
                    float raw = Math.max(0f, dy - touchSlop);
                    currentPull = Math.min(maxPullPx, raw * 0.48f);
                    updateIndicatorForPull(currentPull);
                    return true;
                }
                break;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                boolean wasDragging = dragging;
                float pull = currentPull;
                dragging = false;
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                if (wasDragging) {
                    if (action == MotionEvent.ACTION_UP && pull >= triggerPx) {
                        setRefreshing(true);
                        if (listener != null) listener.onRefresh();
                    } else {
                        currentPull = 0f;
                        animateIndicatorHide();
                    }
                    return true;
                }
                break;
            }
            default:
                break;
        }
        return super.onTouchEvent(ev);
    }

    private void updateIndicatorForPull(float pull) {
        indicator.animate().cancel();
        if (pull <= 0.5f) {
            indicator.setVisibility(View.GONE);
            indicator.setAlpha(0f);
            indicator.setTranslationY(hiddenOffsetPx);
            return;
        }
        indicator.setVisibility(View.VISIBLE);
        iconView.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.GONE);
        float progress = Math.min(1f, pull / triggerPx);
        indicator.setAlpha(Math.min(1f, progress * 1.25f));
        indicator.setTranslationY(-dp(28) + pull);
        iconView.setRotation(progress * 270f);
    }

    private void animateIndicatorHide() {
        indicator.animate().cancel();
        if (indicator.getVisibility() != View.VISIBLE) {
            indicator.setAlpha(0f);
            indicator.setTranslationY(hiddenOffsetPx);
            iconView.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
            return;
        }
        indicator.animate()
                .translationY(hiddenOffsetPx)
                .alpha(0f)
                .setDuration(180)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (!refreshing && !dragging) {
                            indicator.setVisibility(View.GONE);
                            iconView.setVisibility(View.VISIBLE);
                            progressBar.setVisibility(View.GONE);
                        }
                    }
                })
                .start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(autoDismissTask);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

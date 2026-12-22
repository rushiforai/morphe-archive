package me.toidicakhia.extension.tdtu.m3e;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * M3E damped pull-to-refresh container with polar-morph badge and spring settle.
 */
public final class M3ePullRefreshLayout extends FrameLayout {

    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int INVALID_POINTER = -1;
    private static final long COMPLETE_HOLD_MS = 260L;
    private static final long MORPH_SPIN_PERIOD_MS = 2400L;

    private enum BadgeMode {
        PULLING,
        REFRESHING,
        COMPLETE
    }

    private M3eColorScheme scheme;
    private ScrollView targetScrollView;
    private Runnable onRefreshListener;

    private final LinearLayout pillView;
    private final PullMorphBadgeView badgeView;
    private final TextView labelView;

    private final int touchSlop;
    private final float triggerPx;
    private final float maxPullPx;
    private final float refreshingOffsetPx;
    private final float contentPullFactor = 0.62f;

    private int topInsetPx = 0;
    private int activePointerId = INVALID_POINTER;
    private float initialDownX = 0f;
    private float initialDownY = 0f;
    private float lastMotionY = 0f;
    private float currentRawPull = 0f;
    private float currentContentOffset = 0f;
    private boolean isBeingDragged = false;
    private boolean thresholdCrossed = false;
    private boolean refreshing = false;
    private boolean completing = false;

    private ValueAnimator settleAnimator;
    private Runnable completeRetractRunnable;

    public static float computeDampedPull(float rawPullPx, float maxPullPx) {
        if (rawPullPx <= 0f || maxPullPx <= 0f) {
            return 0f;
        }
        double damped = maxPullPx * (1.0 - Math.exp(-rawPullPx / (maxPullPx * 1.15)));
        float result = (float) damped;
        return result >= maxPullPx ? Math.nextDown(maxPullPx) : result;
    }

    public static float computePullProgress(float dampedPx, float triggerPx) {
        if (triggerPx <= 0f) {
            return 0f;
        }
        return Math.max(0f, dampedPx / triggerPx);
    }

    public M3ePullRefreshLayout(Context ctx, M3eColorScheme scheme) {
        super(ctx);
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        this.triggerPx = M3eComponents.dpF(ctx, 72f);
        this.maxPullPx = M3eComponents.dpF(ctx, 108f);
        this.refreshingOffsetPx = M3eComponents.dpF(ctx, 56f);

        setClipChildren(false);
        setClipToPadding(false);

        pillView = M3eComponents.hRow(ctx);
        pillView.setGravity(Gravity.CENTER_VERTICAL);
        pillView.setPadding(
                M3eComponents.dp(ctx, 8),
                M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 16),
                M3eComponents.dp(ctx, 6));
        pillView.setElevation(M3eComponents.dpF(ctx, 4f));
        pillView.setClickable(false);
        pillView.setFocusable(false);
        pillView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        pillView.setVisibility(View.INVISIBLE);
        pillView.setAlpha(0f);

        badgeView = new PullMorphBadgeView(ctx);
        badgeView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        pillView.addView(badgeView, new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 36), M3eComponents.dp(ctx, 36)));

        labelView = M3eTypography.text(ctx, TdtuM3eStrings.get("pull_to_refresh"),
                M3eTypography.Role.LABEL_LARGE, this.scheme.onSurface);
        labelView.setSingleLine(true);
        labelView.setMaxLines(1);
        labelView.setEllipsize(TextUtils.TruncateAt.END);
        labelView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams lpLabel = M3eComponents.marginLp(
                WRAP, WRAP, M3eComponents.dp(ctx, 10), 0, 0, 0);
        pillView.addView(labelView, lpLabel);

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                WRAP, WRAP, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        pillLp.topMargin = topInsetPx + M3eComponents.dp(ctx, 10);
        addView(pillView, pillLp);

        pillView.setTranslationY(hiddenPillY());
        applyScheme(this.scheme);
    }

    public void setTargetScrollView(ScrollView sv) {
        this.targetScrollView = sv;
        bringChildToFront(pillView);
    }

    public void setTopInsetPx(int px) {
        this.topInsetPx = Math.max(0, px);
        ViewGroup.LayoutParams lp = pillView.getLayoutParams();
        if (lp instanceof FrameLayout.LayoutParams) {
            ((FrameLayout.LayoutParams) lp).topMargin = this.topInsetPx + M3eComponents.dp(getContext(), 10);
            pillView.setLayoutParams(lp);
        }
        if (!refreshing && !completing && !isBeingDragged) {
            pillView.setTranslationY(hiddenPillY());
        }
    }

    public void setOnRefreshListener(Runnable listener) {
        this.onRefreshListener = listener;
    }

    public void applyScheme(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        pillView.setBackground(M3eShapes.pillWithStroke(
                getContext(), scheme.surfaceContainerHighest, scheme.outlineVariant, 1f));
        labelView.setTextColor(scheme.onSurface);
        badgeView.applyScheme(scheme);
    }

    public boolean isRefreshing() {
        return refreshing;
    }

    public void setRefreshing(boolean refreshing) {
        cancelCompleteRunnable();
        if (refreshing) {
            if (this.refreshing) {
                return;
            }
            this.refreshing = true;
            this.completing = false;
            this.isBeingDragged = false;
            this.activePointerId = INVALID_POINTER;
            this.thresholdCrossed = false;
            showRefreshingState();
        } else {
            this.refreshing = false;
            this.completing = false;
            retractToIdle(true);
        }
    }

    public void completeRefresh(boolean success) {
        cancelCompleteRunnable();
        if (!refreshing && !completing
                && currentContentOffset <= 0.5f
                && pillView.getVisibility() != View.VISIBLE) {
            return;
        }
        this.refreshing = false;
        this.isBeingDragged = false;
        this.activePointerId = INVALID_POINTER;
        this.thresholdCrossed = false;

        if (success) {
            this.completing = true;
            cancelSettleAnimator();
            pillView.animate().setListener(null).cancel();
            badgeView.animate().setListener(null).cancel();
            pillView.setVisibility(View.VISIBLE);
            pillView.setAlpha(1f);
            pillView.setTranslationY(0f);
            pillView.setScaleX(1f);
            pillView.setScaleY(1f);
            badgeView.setMode(BadgeMode.COMPLETE);
            String nextLabel = TdtuM3eStrings.get("refresh_updated");
            if (!nextLabel.contentEquals(labelView.getText())) {
                labelView.setText(nextLabel);
            }
            if (M3eMotion.areAnimationsEnabled()) {
                badgeView.setScaleX(0.78f);
                badgeView.setScaleY(0.78f);
                badgeView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(220L)
                        .setInterpolator(M3eMotion.defaultSpatial())
                        .start();
            } else {
                badgeView.setScaleX(1f);
                badgeView.setScaleY(1f);
            }
            completeRetractRunnable = () -> {
                completeRetractRunnable = null;
                completing = false;
                retractToIdle(true);
            };
            postDelayed(completeRetractRunnable, COMPLETE_HOLD_MS);
        } else {
            this.completing = false;
            retractToIdle(true);
        }
    }

    public void cancelAnimations() {
        cancelCompleteRunnable();
        cancelSettleAnimator();
        pillView.animate().setListener(null).cancel();
        badgeView.animate().setListener(null).cancel();
        badgeView.cancelAnimations();
        isBeingDragged = false;
        activePointerId = INVALID_POINTER;
        thresholdCrossed = false;
        refreshing = false;
        completing = false;
        currentRawPull = 0f;
        applyContentOffset(0f);
        pillView.setScaleX(1f);
        pillView.setScaleY(1f);
        pillView.setAlpha(0f);
        pillView.setTranslationY(hiddenPillY());
        pillView.setVisibility(View.INVISIBLE);
        badgeView.setScaleX(1f);
        badgeView.setScaleY(1f);
        badgeView.setMode(BadgeMode.PULLING);
        badgeView.setPullProgress(0f);
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimations();
        super.onDetachedFromWindow();
    }

    @Override
    public void bringChildToFront(View child) {
        super.bringChildToFront(child);
        if (child != pillView && pillView != null && indexOfChild(pillView) >= 0) {
            super.bringChildToFront(pillView);
        }
    }

    @Override
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        super.addView(child, index, params);
        if (child != pillView && pillView != null && indexOfChild(pillView) >= 0) {
            super.bringChildToFront(pillView);
        }
    }

    private float hiddenPillY() {
        return -(topInsetPx + M3eComponents.dpF(getContext(), 64f));
    }

    private boolean canTargetScrollUp() {
        if (targetScrollView == null) {
            return false;
        }
        return targetScrollView.getScrollY() > 0 || targetScrollView.canScrollVertically(-1);
    }

    private void applyContentOffset(float offsetPx) {
        currentContentOffset = offsetPx;
        if (targetScrollView != null) {
            targetScrollView.setTranslationY(offsetPx);
        }
    }

    private void cancelSettleAnimator() {
        if (settleAnimator != null) {
            settleAnimator.cancel();
            settleAnimator = null;
        }
    }

    private void cancelCompleteRunnable() {
        if (completeRetractRunnable != null) {
            removeCallbacks(completeRetractRunnable);
            completeRetractRunnable = null;
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (!isEnabled() || refreshing || completing || targetScrollView == null || canTargetScrollUp()) {
            return false;
        }
        int action = ev.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                activePointerId = ev.getPointerId(0);
                isBeingDragged = false;
                thresholdCrossed = false;
                initialDownX = ev.getX(0);
                initialDownY = ev.getY(0);
                lastMotionY = initialDownY;
                break;
            case MotionEvent.ACTION_POINTER_DOWN: {
                int idx = ev.getActionIndex();
                if (idx >= 0) {
                    activePointerId = ev.getPointerId(idx);
                    initialDownX = ev.getX(idx);
                    initialDownY = ev.getY(idx);
                    lastMotionY = initialDownY;
                }
                break;
            }
            case MotionEvent.ACTION_MOVE: {
                if (activePointerId == INVALID_POINTER) {
                    return false;
                }
                int idx = ev.findPointerIndex(activePointerId);
                if (idx < 0) {
                    return false;
                }
                float x = ev.getX(idx);
                float y = ev.getY(idx);
                float dx = x - initialDownX;
                float dy = y - initialDownY;
                if (dy > touchSlop && Math.abs(dy) > Math.abs(dx) * 1.25f) {
                    if (targetScrollView.getScrollY() == 0 && !targetScrollView.canScrollVertically(-1)) {
                        isBeingDragged = true;
                        cancelSettleAnimator();
                        pillView.animate().setListener(null).cancel();
                        lastMotionY = y;
                        currentRawPull = Math.max(0f, dy - touchSlop);
                        updatePullVisuals(currentRawPull);
                        return true;
                    }
                }
                break;
            }
            case MotionEvent.ACTION_POINTER_UP:
                onSecondaryPointerUp(ev);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isBeingDragged = false;
                activePointerId = INVALID_POINTER;
                break;
            default:
                break;
        }
        return isBeingDragged;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (!isEnabled() || refreshing || completing || targetScrollView == null) {
            return false;
        }
        int action = ev.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                activePointerId = ev.getPointerId(0);
                isBeingDragged = false;
                initialDownX = ev.getX(0);
                initialDownY = ev.getY(0);
                lastMotionY = initialDownY;
                return true;
            case MotionEvent.ACTION_POINTER_DOWN: {
                int idx = ev.getActionIndex();
                if (idx >= 0) {
                    activePointerId = ev.getPointerId(idx);
                    lastMotionY = ev.getY(idx);
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                int idx = ev.findPointerIndex(activePointerId);
                if (idx < 0) {
                    return false;
                }
                float y = ev.getY(idx);
                if (!isBeingDragged) {
                    float dx = ev.getX(idx) - initialDownX;
                    float dy = y - initialDownY;
                    if (canTargetScrollUp()) {
                        return false;
                    }
                    if (dy > touchSlop && Math.abs(dy) > Math.abs(dx) * 1.25f) {
                        isBeingDragged = true;
                        currentRawPull = Math.max(0f, dy - touchSlop);
                        lastMotionY = y;
                        updatePullVisuals(currentRawPull);
                    }
                    return true;
                }
                float deltaY = y - lastMotionY;
                lastMotionY = y;
                currentRawPull = Math.max(0f, currentRawPull + deltaY);
                updatePullVisuals(currentRawPull);
                return true;
            }
            case MotionEvent.ACTION_POINTER_UP:
                onSecondaryPointerUp(ev);
                return true;
            case MotionEvent.ACTION_UP: {
                if (isBeingDragged) {
                    float damped = computeDampedPull(currentRawPull, maxPullPx);
                    float progress = computePullProgress(damped, triggerPx);
                    isBeingDragged = false;
                    activePointerId = INVALID_POINTER;
                    if (progress >= 1.0f) {
                        startRefreshingFromPull();
                    } else {
                        thresholdCrossed = false;
                        retractToIdle(true);
                    }
                } else {
                    activePointerId = INVALID_POINTER;
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                isBeingDragged = false;
                activePointerId = INVALID_POINTER;
                thresholdCrossed = false;
                retractToIdle(true);
                return false;
            default:
                return true;
        }
    }

    private void onSecondaryPointerUp(MotionEvent ev) {
        int pointerIndex = ev.getActionIndex();
        int pointerId = ev.getPointerId(pointerIndex);
        if (pointerId == activePointerId) {
            int newPointerIndex = pointerIndex == 0 ? 1 : 0;
            if (newPointerIndex < ev.getPointerCount()) {
                activePointerId = ev.getPointerId(newPointerIndex);
                lastMotionY = ev.getY(newPointerIndex);
                initialDownX = ev.getX(newPointerIndex);
                initialDownY = ev.getY(newPointerIndex) - currentRawPull;
            } else {
                activePointerId = INVALID_POINTER;
            }
        }
    }

    private void updatePullVisuals(float rawPull) {
        float damped = computeDampedPull(rawPull, maxPullPx);
        float progress = computePullProgress(damped, triggerPx);
        boolean crossed = progress >= 1.0f;

        if (crossed && !thresholdCrossed) {
            thresholdCrossed = true;
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (M3eMotion.areAnimationsEnabled()) {
                pillView.animate().setListener(null).cancel();
                pillView.animate()
                        .scaleX(1.12f)
                        .scaleY(1.12f)
                        .setDuration(90L)
                        .setInterpolator(M3eMotion.fastSpatial())
                        .withEndAction(() -> {
                            if (isAttachedToWindow()) {
                                pillView.animate()
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(220L)
                                        .setInterpolator(M3eMotion.defaultSpatial())
                                        .start();
                            }
                        })
                        .start();
            }
        } else if (!crossed && thresholdCrossed) {
            thresholdCrossed = false;
        }

        badgeView.setMode(BadgeMode.PULLING);
        badgeView.setPullProgress(progress);
        String nextLabel = TdtuM3eStrings.get(crossed ? "release_to_refresh" : "pull_to_refresh");
        if (!nextLabel.contentEquals(labelView.getText())) {
            labelView.setText(nextLabel);
        }

        if (!M3eMotion.areAnimationsEnabled()) {
            // Reduced motion: snap state without rubber-band offset
            applyContentOffset(0f);
            boolean show = rawPull > touchSlop;
            pillView.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
            pillView.setAlpha(show ? 1f : 0f);
            pillView.setTranslationY(show ? 0f : hiddenPillY());
            pillView.setScaleX(1f);
            pillView.setScaleY(1f);
            return;
        }

        applyContentOffset(damped * contentPullFactor);
        pillView.setVisibility(rawPull > 1f ? View.VISIBLE : View.INVISIBLE);
        float hiddenY = hiddenPillY();
        float showFrac = Math.min(1f, progress * 1.35f);
        float overpullBonus = Math.max(0f, damped - triggerPx) * 0.25f;
        float pillY = hiddenY + (0f - hiddenY) * showFrac + overpullBonus;
        pillView.setTranslationY(pillY);
        pillView.setAlpha(Math.max(0f, Math.min(1f, progress * 1.6f)));
    }

    private void startRefreshingFromPull() {
        cancelCompleteRunnable();
        this.refreshing = true;
        this.completing = false;
        this.thresholdCrossed = false;
        showRefreshingState();
        if (onRefreshListener != null) {
            onRefreshListener.run();
        }
    }

    private void showRefreshingState() {
        cancelSettleAnimator();
        pillView.animate().setListener(null).cancel();
        badgeView.animate().setListener(null).cancel();
        bringChildToFront(pillView);
        pillView.setVisibility(View.VISIBLE);
        pillView.setScaleX(1f);
        pillView.setScaleY(1f);
        badgeView.setMode(BadgeMode.REFRESHING);
        String nextLabel = TdtuM3eStrings.get("refreshing");
        if (!nextLabel.contentEquals(labelView.getText())) {
            labelView.setText(nextLabel);
        }

        if (!M3eMotion.areAnimationsEnabled()) {
            applyContentOffset(refreshingOffsetPx);
            pillView.setTranslationY(0f);
            pillView.setAlpha(1f);
            return;
        }

        final float startY = currentContentOffset;
        settleAnimator = ValueAnimator.ofFloat(startY, refreshingOffsetPx);
        settleAnimator.setDuration(240L);
        settleAnimator.setInterpolator(M3eMotion.defaultSpatial());
        settleAnimator.addUpdateListener(a -> applyContentOffset((float) a.getAnimatedValue()));
        settleAnimator.start();

        pillView.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(220L)
                .setInterpolator(M3eMotion.defaultSpatial())
                .start();
    }

    private void retractToIdle(boolean animate) {
        cancelSettleAnimator();
        cancelCompleteRunnable();
        pillView.animate().setListener(null).cancel();
        badgeView.animate().setListener(null).cancel();
        badgeView.setMode(BadgeMode.PULLING);
        badgeView.setPullProgress(0f);
        currentRawPull = 0f;
        float hiddenY = hiddenPillY();

        if (!animate || !M3eMotion.areAnimationsEnabled()) {
            applyContentOffset(0f);
            pillView.setTranslationY(hiddenY);
            pillView.setAlpha(0f);
            pillView.setScaleX(1f);
            pillView.setScaleY(1f);
            badgeView.setScaleX(1f);
            badgeView.setScaleY(1f);
            pillView.setVisibility(View.INVISIBLE);
            return;
        }

        final float startY = currentContentOffset;
        if (Math.abs(startY) > 0.5f) {
            settleAnimator = ValueAnimator.ofFloat(startY, 0f);
            settleAnimator.setDuration(280L);
            settleAnimator.setInterpolator(M3eMotion.defaultSpatial());
            settleAnimator.addUpdateListener(a -> applyContentOffset((float) a.getAnimatedValue()));
            settleAnimator.start();
        } else {
            applyContentOffset(0f);
        }

        pillView.animate()
                .translationY(hiddenY)
                .alpha(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220L)
                .setInterpolator(M3eMotion.defaultEffects())
                .setListener(new AnimatorListenerAdapter() {
                    private boolean cancelled;

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        cancelled = true;
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        pillView.animate().setListener(null);
                        if (!cancelled && !refreshing && !completing && !isBeingDragged) {
                            pillView.setVisibility(View.INVISIBLE);
                            pillView.setTranslationY(hiddenPillY());
                            pillView.setAlpha(0f);
                            badgeView.setScaleX(1f);
                            badgeView.setScaleY(1f);
                        }
                    }
                })
                .start();
    }

    private static final class PullMorphBadgeView extends View {
        private static final M3eShapes.ShapeType[] MORPH_CYCLE = new M3eShapes.ShapeType[]{
                M3eShapes.ShapeType.COOKIE_4,
                M3eShapes.ShapeType.CLOVER_4,
                M3eShapes.ShapeType.SUNNY,
                M3eShapes.ShapeType.VERY_SUNNY
        };

        private final Paint shapePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shapePath = new Path();
        private final RectF bounds = new RectF();

        private int fillColor = 0xFF0E4499;
        private int iconColor = 0xFFD9E6FF;
        private Drawable refreshIcon;
        private Drawable checkIcon;

        private BadgeMode mode = BadgeMode.PULLING;
        private float pullProgress = 0f;
        private float spinPhase = 0f;
        private ValueAnimator spinAnimator;

        PullMorphBadgeView(Context ctx) {
            super(ctx);
            shapePaint.setStyle(Paint.Style.FILL);
            shapePaint.setColor(fillColor);
            refreshIcon = M3eIcons.get(ctx, M3eIcons.Icon.REFRESH, 18f, iconColor);
            checkIcon = M3eIcons.get(ctx, M3eIcons.Icon.CHECK, 18f, iconColor);
        }

        void applyScheme(M3eColorScheme scheme) {
            if (scheme == null) {
                return;
            }
            this.fillColor = scheme.primaryContainer;
            this.iconColor = scheme.onPrimaryContainer;
            shapePaint.setColor(fillColor);
            refreshIcon = M3eIcons.get(getContext(), M3eIcons.Icon.REFRESH, 18f, iconColor);
            checkIcon = M3eIcons.get(getContext(), M3eIcons.Icon.CHECK, 18f, iconColor);
            invalidate();
        }

        void setMode(BadgeMode mode) {
            BadgeMode next = mode != null ? mode : BadgeMode.PULLING;
            if (this.mode == next) {
                syncSpinAnimator();
                return;
            }
            this.mode = next;
            syncSpinAnimator();
            invalidate();
        }

        void setPullProgress(float progress) {
            this.pullProgress = Math.max(0f, progress);
            invalidate();
        }

        void cancelAnimations() {
            if (spinAnimator != null) {
                spinAnimator.cancel();
                spinAnimator = null;
            }
            spinPhase = 0f;
        }

        private void syncSpinAnimator() {
            boolean shouldSpin = mode == BadgeMode.REFRESHING
                    && isAttachedToWindow()
                    && isShown()
                    && getWindowVisibility() == VISIBLE
                    && M3eMotion.areAnimationsEnabled();
            if (shouldSpin && spinAnimator == null) {
                spinAnimator = ValueAnimator.ofFloat(0f, MORPH_CYCLE.length);
                spinAnimator.setDuration(MORPH_SPIN_PERIOD_MS);
                spinAnimator.setRepeatCount(ValueAnimator.INFINITE);
                spinAnimator.setInterpolator(new LinearInterpolator());
                spinAnimator.addUpdateListener(a -> {
                    spinPhase = (float) a.getAnimatedValue();
                    invalidate();
                });
                spinAnimator.start();
            } else if (!shouldSpin && spinAnimator != null) {
                spinAnimator.cancel();
                spinAnimator = null;
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            syncSpinAnimator();
        }

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            syncSpinAnimator();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            syncSpinAnimator();
        }

        @Override
        protected void onDetachedFromWindow() {
            cancelAnimations();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth() - getPaddingLeft() - getPaddingRight();
            float h = getHeight() - getPaddingTop() - getPaddingBottom();
            float size = Math.min(w, h);
            if (size <= 0f) {
                return;
            }
            float cx = getPaddingLeft() + w * 0.5f;
            float cy = getPaddingTop() + h * 0.5f;
            float half = size * 0.48f;
            bounds.set(cx - half, cy - half, cx + half, cy + half);

            boolean animOn = M3eMotion.areAnimationsEnabled();
            if (!animOn || mode == BadgeMode.COMPLETE) {
                M3eShapes.buildMorphedPath(
                        M3eShapes.ShapeType.COOKIE_7,
                        M3eShapes.ShapeType.COOKIE_7,
                        0f,
                        bounds,
                        0f,
                        shapePath
                );
                canvas.drawPath(shapePath, shapePaint);
                Drawable icon = (mode == BadgeMode.COMPLETE) ? checkIcon : refreshIcon;
                drawCenteredIcon(canvas, icon, cx, cy, size * 0.50f, 0f);
                return;
            }

            float morphT;
            float rotDeg;
            if (mode == BadgeMode.REFRESHING) {
                int idx = ((int) Math.floor(spinPhase)) % MORPH_CYCLE.length;
                int next = (idx + 1) % MORPH_CYCLE.length;
                morphT = spinPhase - (float) Math.floor(spinPhase);
                rotDeg = (spinPhase / MORPH_CYCLE.length) * 360f;
                M3eShapes.buildMorphedPath(
                        MORPH_CYCLE[idx], MORPH_CYCLE[next], morphT, bounds, rotDeg, shapePath);
                canvas.drawPath(shapePath, shapePaint);
                drawCenteredIcon(canvas, refreshIcon, cx, cy, size * 0.48f, rotDeg);
            } else {
                float clamped = Math.max(0f, Math.min(1f, pullProgress));
                float scaled = clamped * (MORPH_CYCLE.length - 1);
                int idx = Math.min(MORPH_CYCLE.length - 2, (int) Math.floor(scaled));
                int next = idx + 1;
                morphT = scaled - idx;
                rotDeg = clamped * 180f;
                M3eShapes.buildMorphedPath(
                        MORPH_CYCLE[idx], MORPH_CYCLE[next], morphT, bounds, rotDeg, shapePath);
                canvas.drawPath(shapePath, shapePaint);
                drawCenteredIcon(canvas, refreshIcon, cx, cy, size * 0.48f, rotDeg);
            }
        }

        private void drawCenteredIcon(
                Canvas canvas, Drawable icon, float cx, float cy, float iconDim, float rotDeg
        ) {
            if (icon == null) {
                return;
            }
            int halfIcon = Math.round(iconDim * 0.5f);
            int icx = Math.round(cx);
            int icy = Math.round(cy);
            boolean rotate = Math.abs(rotDeg % 360f) > 0.01f;
            if (rotate) {
                canvas.save();
                canvas.rotate(rotDeg, cx, cy);
            }
            icon.setBounds(icx - halfIcon, icy - halfIcon, icx + halfIcon, icy + halfIcon);
            icon.draw(canvas);
            if (rotate) {
                canvas.restore();
            }
        }
    }
}

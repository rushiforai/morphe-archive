package dev.jason.gboardpatches.extension.settings;

import android.animation.*;
import android.content.Context;
import android.view.*;
import android.view.animation.PathInterpolator;

final class GboardFoldFrame extends ViewGroup {
    static final long DURATION_MS = 220L;
    static final TimeInterpolator EASING = new PathInterpolator(0f, 0f, 0.2f, 1f);
    private float fraction = 1f; private int gap; private boolean open = true;
    private ValueAnimator foldAnimator, gapAnimator;

    GboardFoldFrame(Context context) { super(context); }
    View getContent() { return getChildCount() == 0 ? null : getChildAt(0); }
    boolean isOpen() { return open; }

    void setContent(View content) {
        removeAllViews();
        if (content.getParent() instanceof ViewGroup p) p.removeView(content);
        addView(content, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    void fold(boolean open, boolean animate, Runnable onClosed) {
        this.open = open; if (foldAnimator != null) { foldAnimator.cancel(); foldAnimator = null; }
        float target = open ? 1f : 0f; if (open) setVisibility(VISIBLE);
        if (!animate || (fraction == target && getAlpha() == target)) { fraction = target; setAlpha(target); requestLayout(); finishFold(open, onClosed); return; }
        float fromF = fraction, fromA = getAlpha();
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f); a.setDuration(DURATION_MS); a.setInterpolator(EASING);
        a.addUpdateListener(anim -> { float p = anim.getAnimatedFraction(); fraction = fromF + (target - fromF) * p; setAlpha(fromA + (target - fromA) * p); requestLayout(); });
        a.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;
            @Override public void onAnimationCancel(Animator anim) { cancelled = true; }
            @Override public void onAnimationEnd(Animator anim) { if (!cancelled) { foldAnimator = null; finishFold(open, onClosed); } }
        });
        foldAnimator = a; a.start();
    }

    void setGap(int gap, boolean animate) {
        if (gapAnimator != null) { gapAnimator.cancel(); gapAnimator = null; }
        if (!animate || this.gap == gap) { this.gap = gap; requestLayout(); return; }
        gapAnimator = ValueAnimator.ofInt(this.gap, gap); gapAnimator.setDuration(DURATION_MS); gapAnimator.setInterpolator(EASING);
        gapAnimator.addUpdateListener(a -> { this.gap = (int) a.getAnimatedValue(); requestLayout(); }); gapAnimator.start();
    }

    void cancelAnimations() {
        if (foldAnimator != null) { foldAnimator.cancel(); foldAnimator = null; }
        if (gapAnimator != null) { gapAnimator.cancel(); gapAnimator = null; }
    }
    private void finishFold(boolean open, Runnable onClosed) { if (!open) { setVisibility(GONE); if (onClosed != null) onClosed.run(); } }

    @Override protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec), full = gap; View c = getContent();
        if (c != null && c.getVisibility() != GONE) {
            c.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            full += c.getMeasuredHeight();
        }
        setMeasuredDimension(w, Math.round(full * fraction));
    }

    @Override protected void onLayout(boolean ch, int l, int t, int r, int b) {
        View c = getContent(); if (c != null) { int h = b - t; c.layout(0, h - c.getMeasuredHeight(), r - l, h); }
    }
}

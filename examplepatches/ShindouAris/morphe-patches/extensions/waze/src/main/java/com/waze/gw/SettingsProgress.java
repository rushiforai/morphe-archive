package com.waze.gw;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.LinearInterpolator;

/** Material 3 linear track with rounded ends, a gap and a stop indicator. */
final class SettingsProgress extends View {
    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int active, track, maximum;
    private final float thickness, gap;
    private int progress;
    private boolean indeterminate;
    private float phase;
    private final ValueAnimator sweep = ValueAnimator.ofFloat(0f, 1f);

    SettingsProgress(Context context, SettingsTheme colors, int maximum) {
        super(context);
        this.maximum = Math.max(1, maximum);
        active = colors.primary;
        track = colors.container;
        thickness = gap = colors.dp(4);
        setMinimumHeight(colors.dp(4));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        sweep.setInterpolator(new LinearInterpolator());
        sweep.setDuration(1800);
        sweep.setRepeatCount(ValueAnimator.INFINITE);
        sweep.addUpdateListener(a -> {
            phase = (float) a.getAnimatedValue();
            invalidate();
        });
    }

    void setProgress(int value) {
        int next = Math.max(0, Math.min(maximum, value));
        if (next == progress && !indeterminate) return;
        setIndeterminate(false);
        progress = next;
        invalidate();
    }

    void setIndeterminate(boolean enabled) {
        if (indeterminate == enabled) return;
        indeterminate = enabled;
        phase = .28f;
        animateIfVisible(isShown() && getWindowVisibility() == VISIBLE);
        invalidate();
    }

    private void animateIfVisible(boolean visible) {
        if (visible && indeterminate && isAttachedToWindow()
                && (android.os.Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled())) {
            if (!sweep.isStarted()) sweep.start();
        } else if (sweep.isStarted()) sweep.cancel();
    }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        animateIfVisible(visible);
    }

    @Override protected void onDetachedFromWindow() {
        sweep.cancel();
        super.onDetachedFromWindow();
    }

    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo node) {
        super.onInitializeAccessibilityNodeInfo(node);
        node.setClassName("android.widget.ProgressBar");
        if (!indeterminate) node.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, 0, maximum, progress));
    }

    private void segment(Canvas canvas, float start, float end, int color) {
        if (end <= start) return;
        float cy = getHeight() * .5f;
        float r = Math.min(thickness, getHeight()) * .5f;
        brush.setColor(color);
        canvas.drawRoundRect(start, cy-r, end, cy+r, r, r, brush);
    }

    private static float ease(float t) {
        t = Math.max(0, Math.min(1, t));
        return t*t*(3-2*t);
    }

    @Override protected void onDraw(Canvas canvas) {
        float width = getWidth();
        canvas.save();
        if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) canvas.scale(-1, 1, width/2, 0);
        if (indeterminate) {
            // Two offset strokes travel independently across the track.
            float head = width * ease(phase / .54f);
            float tail = width * ease((phase - .17f) / .45f);
            float head2 = width * ease((phase - .46f) / .46f);
            float tail2 = width * ease((phase - .68f) / .32f);
            segment(canvas, 0, tail2-gap, track);
            segment(canvas, head2 == 0 ? 0 : head2+gap, tail == width ? width : tail-gap, track);
            segment(canvas, head+gap, width, track);
            segment(canvas, tail, head, active);
            segment(canvas, tail2, head2, active);
        } else {
            float end = width * progress / maximum;
            segment(canvas, end + Math.min(gap, end), width, track);
            segment(canvas, 0, end, active);
            if (width-end >= thickness+gap) {
                brush.setColor(active);
                canvas.drawCircle(width-thickness/2, getHeight()/2f, thickness/2, brush);
            }
        }
        canvas.restore();
    }
}

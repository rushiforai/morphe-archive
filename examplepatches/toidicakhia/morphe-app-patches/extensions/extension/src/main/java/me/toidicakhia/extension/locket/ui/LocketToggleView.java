/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Custom animated pill toggle matching Locket's gold switch

package me.toidicakhia.extension.locket.ui;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.Switch;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Capsule toggle styled after Locket's {@code ToggleButton} (50dp x 30dp track,
 * {@code #FFB800} active gold fill, {@code WHITE15} inactive fill, 24dp circular white thumb).
 */
public final class LocketToggleView extends View {

    public interface OnToggleListener {
        void onToggled(boolean checked);
    }

    private static final int TRACK_ON = 0xFFFFB800;
    private static final int TRACK_OFF = 0x26FFFFFF;
    private static final int THUMB_COLOR = 0xFFFFFFFF;

    private final int widthPx;
    private final int heightPx;
    private final float padPx;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final ArgbEvaluator argbEvaluator = new ArgbEvaluator();

    private boolean checked;
    private float progress;
    private ValueAnimator animator;
    private OnToggleListener listener;

    public LocketToggleView(Context context, boolean initialChecked) {
        this(context, initialChecked, false);
    }

    public LocketToggleView(Context context, boolean initialChecked, boolean compact) {
        super(context);
        this.widthPx = dp(compact ? 42 : 50);
        this.heightPx = dp(compact ? 24 : 30);
        this.padPx = compact ? dp(2) + 0.5f : dp(3);
        this.checked = initialChecked;
        this.progress = initialChecked ? 1f : 0f;
        setMinimumWidth(this.widthPx);
        setMinimumHeight(this.heightPx);
        thumbPaint.setColor(THUMB_COLOR);
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> toggle());
    }

    public void setOnToggleListener(OnToggleListener listener) {
        this.listener = listener;
    }

    public boolean isChecked() {
        return checked;
    }

    public void toggle() {
        if (!isEnabled()) {
            return;
        }
        if (!LocketSettings.DISABLE_HAPTICS.isActive()) {
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        setChecked(!checked, true);
        if (listener != null) {
            listener.onToggled(checked);
        }
    }

    public void setChecked(boolean value, boolean animate) {
        if (checked == value && !animate) {
            return;
        }
        checked = value;
        float target = value ? 1f : 0f;
        if (animator != null) {
            animator.cancel();
        }
        if (!animate || !ValueAnimator.areAnimatorsEnabled()) {
            progress = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(160L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            progress = (Float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (info != null) {
            info.setClassName(Switch.class.getName());
            info.setCheckable(true);
            info.setChecked(checked);
        }
    }

    @Override
    public void onInitializeAccessibilityEvent(AccessibilityEvent event) {
        super.onInitializeAccessibilityEvent(event);
        if (event != null) {
            event.setClassName(Switch.class.getName());
            event.setChecked(checked);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(widthPx, heightPx);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float radius = h / 2f;

        int trackColor = (Integer) argbEvaluator.evaluate(progress, TRACK_OFF, TRACK_ON);
        trackPaint.setColor(trackColor);
        trackRect.set(0f, 0f, w, h);
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        float thumbRadius = (h - 2f * padPx) / 2f;
        float startCx = padPx + thumbRadius;
        float endCx = w - padPx - thumbRadius;
        float cx = startCx + (endCx - startCx) * progress;
        canvas.drawCircle(cx, radius, thumbRadius, thumbPaint);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }
}

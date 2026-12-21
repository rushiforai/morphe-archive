/*
 * Copyright (C) 2026 toidicakhia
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
package me.toidicakhia.extension.azota;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.Checkable;

/**
 * Pure Android custom toggle switch with a 48dp minimum touch target,
 * 200ms animated thumb travel (honoring system animator settings), focus ring,
 * and {@code android.widget.Switch} accessibility semantics.
 */
public final class AzotaToggleView extends View implements Checkable {

    public interface OnCheckedChangeListener {
        void onCheckedChanged(AzotaToggleView view, boolean isChecked);
    }

    private final AzotaTheme theme;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint focusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final RectF focusRect = new RectF();

    private final int minTouchPx;
    private final float trackWidthPx;
    private final float trackHeightPx;
    private final float thumbDiameterPx;
    private final float thumbInsetPx;
    private final float focusStrokePx;
    private final float focusGapPx;
    private final float shadowOffsetPx;

    private boolean checked;
    private float thumbProgress;
    private ValueAnimator animator;
    private OnCheckedChangeListener listener;

    public AzotaToggleView(Context context, AzotaTheme theme) {
        super(context);
        this.theme = theme;
        this.minTouchPx = AzotaTheme.dp(context, AzotaTheme.MIN_TOUCH_DP);
        this.trackWidthPx = AzotaTheme.dpF(context, 44f);
        this.trackHeightPx = AzotaTheme.dpF(context, 26f);
        this.thumbDiameterPx = AzotaTheme.dpF(context, 20f);
        this.thumbInsetPx = (trackHeightPx - thumbDiameterPx) / 2f;
        this.focusStrokePx = AzotaTheme.dpF(context, 2f);
        this.focusGapPx = AzotaTheme.dpF(context, 3f);
        this.shadowOffsetPx = AzotaTheme.dpF(context, 1f);

        trackPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setColor(theme.switchThumb);
        thumbShadowPaint.setStyle(Paint.Style.FILL);
        thumbShadowPaint.setColor(0x26000000);
        focusPaint.setStyle(Paint.Style.STROKE);
        focusPaint.setStrokeWidth(focusStrokePx);
        focusPaint.setColor(theme.accent);

        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> {
            if (isEnabled()) {
                toggle();
            }
        });
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean isChecked() {
        return checked;
    }

    @Override
    public void setChecked(boolean checked) {
        setChecked(checked, isLaidOut() && areAnimatorsEnabled());
    }

    public void setChecked(boolean checked, boolean animate) {
        boolean changed = this.checked != checked;
        this.checked = checked;
        float target = checked ? 1f : 0f;
        cancelAnimator();
        if (animate && areAnimatorsEnabled()) {
            animator = ValueAnimator.ofFloat(thumbProgress, target);
            animator.setDuration(AzotaTheme.MOTION_MS);
            animator.setInterpolator(new DecelerateInterpolator(2f));
            animator.addUpdateListener(anim -> {
                thumbProgress = (float) anim.getAnimatedValue();
                invalidate();
            });
            animator.start();
        } else {
            thumbProgress = target;
            invalidate();
        }
        if (changed && listener != null) {
            listener.onCheckedChanged(this, checked);
        }
    }

    @Override
    public void toggle() {
        setChecked(!checked, areAnimatorsEnabled());
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setAlpha(enabled ? 1f : AzotaTheme.DISABLED_ALPHA);
        invalidate();
    }

    @Override
    protected void onFocusChanged(boolean gainFocus, int direction, Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimator();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredWidth = Math.max(minTouchPx, Math.round(trackWidthPx) + getPaddingLeft() + getPaddingRight());
        int desiredHeight = Math.max(minTouchPx, Math.round(trackHeightPx) + getPaddingTop() + getPaddingBottom());
        setMeasuredDimension(
                resolveSize(desiredWidth, widthMeasureSpec),
                resolveSize(desiredHeight, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float left = (getWidth() - trackWidthPx) / 2f;
        float top = (getHeight() - trackHeightPx) / 2f;
        trackRect.set(left, top, left + trackWidthPx, top + trackHeightPx);
        float radius = trackHeightPx / 2f;

        trackPaint.setColor(blendColor(theme.switchOffTrack, theme.accentFill, thumbProgress));
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        if (isFocused()) {
            focusRect.set(
                    trackRect.left - focusGapPx,
                    trackRect.top - focusGapPx,
                    trackRect.right + focusGapPx,
                    trackRect.bottom + focusGapPx);
            float focusRadius = (trackHeightPx / 2f) + focusGapPx;
            canvas.drawRoundRect(focusRect, focusRadius, focusRadius, focusPaint);
        }

        float thumbRadius = thumbDiameterPx / 2f;
        float travel = trackWidthPx - (thumbInsetPx * 2f) - thumbDiameterPx;
        float cx = trackRect.left + thumbInsetPx + thumbRadius + (travel * thumbProgress);
        float cy = trackRect.centerY();

        canvas.drawCircle(cx, cy + shadowOffsetPx, thumbRadius, thumbShadowPaint);
        canvas.drawCircle(cx, cy, thumbRadius, thumbPaint);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Switch");
        info.setCheckable(true);
        info.setChecked(checked);
    }

    @Override
    public void onInitializeAccessibilityEvent(AccessibilityEvent event) {
        super.onInitializeAccessibilityEvent(event);
        event.setClassName("android.widget.Switch");
        event.setChecked(checked);
    }

    private void cancelAnimator() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    private static boolean areAnimatorsEnabled() {
        if (Build.VERSION.SDK_INT >= 26) {
            return ValueAnimator.areAnimatorsEnabled();
        }
        return true;
    }

    private static int blendColor(int from, int to, float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        float inv = 1f - clamped;
        int a = Math.round(((from >>> 24) & 0xFF) * inv + ((to >>> 24) & 0xFF) * clamped);
        int r = Math.round(((from >> 16) & 0xFF) * inv + ((to >> 16) & 0xFF) * clamped);
        int g = Math.round(((from >> 8) & 0xFF) * inv + ((to >> 8) & 0xFF) * clamped);
        int b = Math.round((from & 0xFF) * inv + (to & 0xFF) * clamped);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}

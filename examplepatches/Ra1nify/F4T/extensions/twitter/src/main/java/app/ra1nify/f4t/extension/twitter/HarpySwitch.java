package app.ra1nify.f4t.extension.twitter;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Checkable;

/**
 * Self-drawn Harpy toggle switch replacing stock MD2 android.widget.Switch.
 * Styled after rby SwitchTheme: pill track (primary@50% when checked), smooth animated thumb.
 */
final class HarpySwitch extends View implements Checkable {

    interface OnCheckedChangeListener {
        void onCheckedChanged(HarpySwitch view, boolean isChecked);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();

    private HarpyTheme theme;
    private boolean checked;
    private float position;
    private boolean pressed;
    private ValueAnimator animator;
    private OnCheckedChangeListener listener;

    HarpySwitch(Context context, HarpyTheme theme) {
        super(context);
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        borderPaint.setStyle(Paint.Style.STROKE);
        setClickable(true);
        setFocusable(true);
    }

    void setTheme(HarpyTheme theme) {
        if (theme == null) return;
        this.theme = theme;
        invalidate();
    }

    void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean isChecked() {
        return checked;
    }

    /** Programmatically updates checked state without firing user-change listener. */
    @Override
    public void setChecked(boolean checked) {
        setCheckedInternal(checked, false, isAttachedToWindow());
    }

    @Override
    public void toggle() {
        if (!isEnabled()) return;
        setCheckedInternal(!checked, true, true);
    }

    private void setCheckedInternal(boolean next, boolean notify, boolean animate) {
        boolean changed = this.checked != next;
        this.checked = next;
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        float target = next ? 1f : 0f;
        if (animate && !theme.performanceMode) {
            animator = ValueAnimator.ofFloat(position, target);
            animator.setDuration(200L);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    position = ((Float) animation.getAnimatedValue()).floatValue();
                    invalidate();
                }
            });
            animator.start();
        } else {
            position = target;
            invalidate();
        }
        if (changed && notify && listener != null) {
            listener.onCheckedChanged(this, checked);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        toggle();
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            pressed = true;
            invalidate();
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            pressed = false;
            invalidate();
        }
        return super.onTouchEvent(event);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setAlpha(enabled ? 1f : 0.45f);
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
        int desiredW = dp(48) + getPaddingLeft() + getPaddingRight();
        int desiredH = dp(28) + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(
                resolveSize(desiredW, widthMeasureSpec),
                resolveSize(desiredH, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float availW = getWidth() - getPaddingLeft() - getPaddingRight();
        float availH = getHeight() - getPaddingTop() - getPaddingBottom();
        float trackW = Math.min(availW, dp(44));
        float trackH = Math.min(availH, dp(24));
        float left = getPaddingLeft() + (availW - trackW) / 2f;
        float top = getPaddingTop() + (availH - trackH) / 2f;
        trackRect.set(left, top, left + trackW, top + trackH);
        float radius = trackH / 2f;

        int trackOff = HarpyTheme.withAlpha(theme.text, 0x26);
        int trackOn = HarpyTheme.withAlpha(theme.primary, 0x80);
        trackPaint.setColor(blendArgb(trackOff, trackOn, position));
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        if (position < 0.99f) {
            borderPaint.setStrokeWidth(Math.max(1f, dp(1)));
            borderPaint.setColor(HarpyTheme.withAlpha(theme.text,
                    Math.round((1f - position) * 0x38)));
            canvas.drawRoundRect(trackRect, radius, radius, borderPaint);
        }

        float thumbBaseR = trackH * 0.36f;
        float thumbR = thumbBaseR * (pressed ? 1.12f : 1f);
        float inset = trackH / 2f;
        float cx = trackRect.left + inset + (trackW - trackH) * position;
        float cy = trackRect.centerY();

        if (pressed) {
            thumbPaint.setColor(HarpyTheme.withAlpha(
                    checked ? theme.primary : theme.secondary, 0x28));
            canvas.drawCircle(cx, cy, thumbR * 1.55f, thumbPaint);
        }

        int thumbOff = theme.dark
                ? HarpyTheme.withAlpha(theme.text, 0xCC)
                : theme.subtext;
        thumbPaint.setColor(blendArgb(thumbOff, theme.primary, position));
        canvas.drawCircle(cx, cy, thumbR, thumbPaint);
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private static int blendArgb(int from, int to, float t) {
        int fa = (from >>> 24) & 0xFF;
        int fr = (from >>> 16) & 0xFF;
        int fg = (from >>> 8) & 0xFF;
        int fb = from & 0xFF;
        int ta = (to >>> 24) & 0xFF;
        int tr = (to >>> 16) & 0xFF;
        int tg = (to >>> 8) & 0xFF;
        int tb = to & 0xFF;
        int a = Math.round(fa + (ta - fa) * t);
        int r = Math.round(fr + (tr - fr) * t);
        int g = Math.round(fg + (tg - fg) * t);
        int b = Math.round(fb + (tb - fb) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}

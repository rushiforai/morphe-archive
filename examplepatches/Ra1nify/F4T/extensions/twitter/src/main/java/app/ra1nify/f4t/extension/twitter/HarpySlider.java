package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;

/**
 * Self-drawn slider replacing stock MD2 SeekBar for both continuous playback scrubbing
 * and discrete stepped settings (e.g. font size scale).
 */
final class HarpySlider extends View {

    interface OnChangeListener {
        void onProgressChanged(HarpySlider slider, int progress, boolean fromUser);

        void onStartTrackingTouch(HarpySlider slider);

        void onStopTrackingTouch(HarpySlider slider);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();

    private HarpyTheme theme;
    private int max = 100;
    private int progress;
    private int secondaryProgress;
    private boolean showStepTicks;
    private boolean dragging;
    private Integer customInactiveColor;
    private Integer customActiveColor;
    private OnChangeListener listener;

    HarpySlider(Context context, HarpyTheme theme) {
        super(context);
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        setClickable(true);
    }

    void setTheme(HarpyTheme theme) {
        if (theme == null) return;
        this.theme = theme;
        invalidate();
    }

    void setCustomColors(int inactiveColor, int activeColor) {
        this.customInactiveColor = Integer.valueOf(inactiveColor);
        this.customActiveColor = Integer.valueOf(activeColor);
        invalidate();
    }

    void setMax(int max) {
        this.max = Math.max(1, max);
        if (progress > this.max) progress = this.max;
        invalidate();
    }

    int getMax() {
        return max;
    }

    void setProgress(int value) {
        int clamped = Math.max(0, Math.min(max, value));
        if (clamped == progress) return;
        progress = clamped;
        invalidate();
    }

    int getProgress() {
        return progress;
    }

    void setSecondaryProgress(int value) {
        int clamped = Math.max(0, Math.min(max, value));
        if (clamped == secondaryProgress) return;
        secondaryProgress = clamped;
        invalidate();
    }

    void setShowStepTicks(boolean show) {
        this.showStepTicks = show;
        invalidate();
    }

    void setOnChangeListener(OnChangeListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            ViewParent parent = getParent();
            if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
            dragging = true;
            if (listener != null) listener.onStartTrackingTouch(this);
            updateFromTouch(event.getX());
            invalidate();
            return true;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            if (dragging) updateFromTouch(event.getX());
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (dragging) {
                updateFromTouch(event.getX());
                dragging = false;
                if (listener != null) listener.onStopTrackingTouch(this);
                invalidate();
            }
            ViewParent parent = getParent();
            if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void updateFromTouch(float x) {
        float thumbPad = dp(10);
        float left = getPaddingLeft() + thumbPad;
        float right = getWidth() - getPaddingRight() - thumbPad;
        float span = Math.max(1f, right - left);
        float ratio = Math.max(0f, Math.min(1f, (x - left) / span));
        int next = Math.round(ratio * max);
        if (next != progress) {
            progress = next;
            invalidate();
            if (listener != null) listener.onProgressChanged(this, progress, true);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredW = Math.round(dp(160)) + getPaddingLeft() + getPaddingRight();
        int desiredH = Math.round(dp(28)) + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(
                resolveSize(desiredW, widthMeasureSpec),
                resolveSize(desiredH, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float thumbPad = dp(10);
        float left = getPaddingLeft() + thumbPad;
        float right = getWidth() - getPaddingRight() - thumbPad;
        float cy = getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom()) / 2f;
        if (right <= left) return;

        float trackH = dp(dragging ? 5f : 4f);
        float trackR = trackH / 2f;
        int inactive = customInactiveColor != null
                ? customInactiveColor.intValue()
                : HarpyTheme.withAlpha(theme.text, 0x2E);
        int active = customActiveColor != null
                ? customActiveColor.intValue()
                : theme.primary;

        trackRect.set(left, cy - trackR, right, cy + trackR);
        trackPaint.setColor(inactive);
        canvas.drawRoundRect(trackRect, trackR, trackR, trackPaint);

        if (secondaryProgress > 0) {
            float secFrac = (float) secondaryProgress / (float) max;
            float secX = left + (right - left) * secFrac;
            trackRect.set(left, cy - trackR, secX, cy + trackR);
            trackPaint.setColor(HarpyTheme.withAlpha(active, 0x55));
            canvas.drawRoundRect(trackRect, trackR, trackR, trackPaint);
        }

        float frac = (float) progress / (float) max;
        float thumbX = left + (right - left) * frac;
        if (thumbX > left) {
            trackRect.set(left, cy - trackR, thumbX, cy + trackR);
            trackPaint.setColor(active);
            canvas.drawRoundRect(trackRect, trackR, trackR, trackPaint);
        }

        if (showStepTicks && max > 0 && max <= 12) {
            for (int i = 0; i <= max; i++) {
                float tx = left + (right - left) * ((float) i / (float) max);
                boolean passed = i <= progress;
                tickPaint.setColor(passed
                        ? HarpyTheme.withAlpha(theme.onPrimary, 0x80)
                        : HarpyTheme.withAlpha(theme.text, 0x55));
                canvas.drawCircle(tx, cy, dp(1.5f), tickPaint);
            }
        }

        float thumbR = dp(dragging ? 9f : 7f);
        if (dragging) {
            thumbPaint.setColor(HarpyTheme.withAlpha(active, 0x33));
            canvas.drawCircle(thumbX, cy, thumbR * 1.7f, thumbPaint);
        }
        thumbPaint.setColor(active);
        canvas.drawCircle(thumbX, cy, thumbR, thumbPaint);
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }
}

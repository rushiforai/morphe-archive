package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/**
 * Self-drawn indeterminate circular spinner replacing stock MD2 ProgressBar.
 * Automatically pauses animation when hidden or detached.
 */
final class HarpySpinner extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();
    private int color;
    private int trackColor;
    private long startTimeMs;

    HarpySpinner(Context context, HarpyTheme theme) {
        this(context, theme != null ? theme.accent : 0xFFF3AA2F);
    }

    HarpySpinner(Context context, int color) {
        super(context);
        this.color = color;
        this.trackColor = HarpyTheme.withAlpha(color, 0x22);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setStyle(Paint.Style.STROKE);
        startTimeMs = SystemClock.uptimeMillis();
    }

    void setColor(int color) {
        this.color = color;
        this.trackColor = HarpyTheme.withAlpha(color, 0x22);
        invalidate();
    }

    void setTheme(HarpyTheme theme) {
        if (theme != null) setColor(theme.accent);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startTimeMs = SystemClock.uptimeMillis();
        if (isShown()) postInvalidateOnAnimation();
    }

    @Override
    public void setVisibility(int visibility) {
        int prev = getVisibility();
        super.setVisibility(visibility);
        if (visibility == VISIBLE && prev != VISIBLE) {
            startTimeMs = SystemClock.uptimeMillis();
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int def = Math.round(32f * getResources().getDisplayMetrics().density);
        setMeasuredDimension(
                resolveSize(def, widthMeasureSpec),
                resolveSize(def, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth() - getPaddingLeft() - getPaddingRight();
        float h = getHeight() - getPaddingTop() - getPaddingBottom();
        float size = Math.min(w, h);
        if (size <= 0f) return;

        float stroke = Math.max(2f, size * 0.11f);
        paint.setStrokeWidth(stroke);
        paint.setColor(color);
        trackPaint.setStrokeWidth(stroke);
        trackPaint.setColor(trackColor);

        float cx = getPaddingLeft() + w / 2f;
        float cy = getPaddingTop() + h / 2f;
        float r = (size - stroke) / 2f;
        arcRect.set(cx - r, cy - r, cx + r, cy + r);

        canvas.drawOval(arcRect, trackPaint);

        long elapsed = SystemClock.uptimeMillis() - startTimeMs;
        float rot = (elapsed % 1350L) / 1350f * 360f;
        float phase = (elapsed % 1800L) / 1800f;
        float wave = (float) (0.5 - 0.5 * Math.cos(phase * Math.PI * 2.0));
        float sweep = 36f + wave * 210f;
        float start = rot + phase * 180f;

        canvas.drawArc(arcRect, start, sweep, false, paint);
        if (isShown() && isAttachedToWindow()) {
            postInvalidateOnAnimation();
        }
    }
}

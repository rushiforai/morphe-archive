package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Straight horizontal fade-out duration slider (1..60s) matching SleepTimerDial's width and accent.
 */
final class SleepTimerFadeSlider extends View {

    interface Listener {
        void onFadeSecondsChanged(int seconds);
    }

    private static final int ACCENT = 0xFFFF5500;
    private static final int MIN_SEC = SleepTimer.MIN_FADE_SECONDS;
    private static final int MAX_SEC = SleepTimer.MAX_FADE_SECONDS;
    private static final int DEFAULT_SEC = SleepTimer.DEFAULT_FADE_SECONDS;

    private final float density;
    private final int touchSlop;
    private final boolean dark;
    private final String title;
    private final String unit;

    private int value = DEFAULT_SEC;
    private float targetVisual = DEFAULT_SEC;
    private float displayValue = DEFAULT_SEC;
    private float pressFrac;
    private Listener listener;

    private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handleRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float barLeft;
    private float barRight;
    private float barY;
    private float thumbR;
    private boolean dragging;
    private boolean moved;
    private float downX;
    private long lastTapUpAt;
    private long lastHapticAt;
    private boolean animating;

    private final Runnable animTick = new Runnable() {
        @Override
        public void run() {
            float targetPress = dragging ? 1f : 0f;
            float dv = targetVisual - displayValue;
            float dp = targetPress - pressFrac;
            boolean more = false;

            if (Math.abs(dv) > 0.05f) {
                displayValue += dv * (dragging ? 0.55f : 0.30f);
                more = true;
            } else {
                displayValue = targetVisual;
            }

            if (Math.abs(dp) > 0.01f) {
                pressFrac += dp * 0.30f;
                more = true;
            } else {
                pressFrac = targetPress;
            }

            invalidate();
            if (more) {
                postOnAnimation(this);
            } else {
                animating = false;
            }
        }
    };

    SleepTimerFadeSlider(Context context, boolean dark, boolean vi, int initialSeconds) {
        super(context);
        this.dark = dark;
        this.density = context.getResources().getDisplayMetrics().density;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.title = vi ? "Giảm dần âm lượng" : "Fade out";
        this.unit = vi ? "giây" : "s";

        int clamped = clamp(initialSeconds);
        this.value = clamped;
        this.targetVisual = clamped;
        this.displayValue = clamped;

        titlePaint.setTextSize(12.5f * density);
        titlePaint.setColor(dark ? 0xB3FFFFFF : 0x99000000);
        titlePaint.setTypeface(Typeface.DEFAULT_BOLD);

        valPaint.setTextSize(12.5f * density);
        valPaint.setColor(ACCENT);
        valPaint.setTypeface(Typeface.DEFAULT_BOLD);
        valPaint.setTextAlign(Paint.Align.RIGHT);

        trackPaint.setStrokeWidth(4.0f * density);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(dark ? 0x33FFFFFF : 0x1F000000);

        activePaint.setStrokeWidth(4.2f * density);
        activePaint.setStrokeCap(Paint.Cap.ROUND);
        activePaint.setColor(ACCENT);

        glowPaint.setStyle(Paint.Style.FILL);

        handleFillPaint.setStyle(Paint.Style.FILL);
        handleFillPaint.setColor(0xFFFFFFFF);

        handleRingPaint.setStyle(Paint.Style.STROKE);
        handleRingPaint.setStrokeWidth(2.2f * density);
        handleRingPaint.setColor(ACCENT);

        setHapticFeedbackEnabled(true);
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    private void startAnim() {
        if (!animating && isAttachedToWindow()) {
            animating = true;
            postOnAnimation(animTick);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        animating = false;
        removeCallbacks(animTick);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = (int) (46f * density + 0.5f);
        setMeasuredDimension(w, resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        thumbR = 7.5f * density;
        barLeft = thumbR + 2f * density;
        barRight = Math.max(barLeft + 10f, w - thumbR - 2f * density);
        barY = h - 12f * density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawText(title, 2f * density, 15f * density, titlePaint);
        canvas.drawText(value + " " + unit, getWidth() - 2f * density, 15f * density, valPaint);

        canvas.drawLine(barLeft, barY, barRight, barY, trackPaint);
        float thumbX = valToX(displayValue);
        if (thumbX > barLeft + 0.5f) {
            canvas.drawLine(barLeft, barY, thumbX, barY, activePaint);
        }

        float r = thumbR * (1.0f + 0.16f * pressFrac);
        if (pressFrac > 0.02f) {
            int ga = Math.round(52 * pressFrac);
            glowPaint.setColor((ACCENT & 0x00FFFFFF) | (ga << 24));
            canvas.drawCircle(thumbX, barY, r * 1.55f, glowPaint);
        }
        canvas.drawCircle(thumbX, barY, r, handleFillPaint);
        canvas.drawCircle(thumbX, barY, r, handleRingPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                dragging = true;
                moved = false;
                downX = event.getX();
                applyX(downX);
                startAnim();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (!dragging) return false;
                if (!moved && Math.abs(event.getX() - downX) > touchSlop) {
                    moved = true;
                }
                applyX(event.getX());
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                boolean wasMoved = moved;
                dragging = false;
                moved = false;
                if (!wasMoved && event.getActionMasked() == MotionEvent.ACTION_UP) {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastTapUpAt < 280L) {
                        lastTapUpAt = 0L;
                        if (value != DEFAULT_SEC) {
                            value = DEFAULT_SEC;
                            tick();
                            if (listener != null) listener.onFadeSecondsChanged(value);
                        }
                    } else {
                        lastTapUpAt = now;
                    }
                }
                targetVisual = value;
                startAnim();
                return true;

            default:
                return super.onTouchEvent(event);
        }
    }

    private void applyX(float x) {
        float norm = Math.max(0f, Math.min(1f, (x - barLeft) / Math.max(1f, barRight - barLeft)));
        float continuous = MIN_SEC + norm * (MAX_SEC - MIN_SEC);
        targetVisual = continuous;
        int snapped = clamp(Math.round(continuous));
        if (snapped != value) {
            value = snapped;
            tick();
            if (listener != null) listener.onFadeSecondsChanged(value);
        }
        startAnim();
    }

    private float valToX(float v) {
        float clamped = Math.max(MIN_SEC, Math.min(MAX_SEC, v));
        float norm = (clamped - MIN_SEC) / (float) (MAX_SEC - MIN_SEC);
        return barLeft + norm * (barRight - barLeft);
    }

    private static int clamp(int v) {
        return Math.max(MIN_SEC, Math.min(MAX_SEC, v));
    }

    private void tick() {
        long now = SystemClock.uptimeMillis();
        if (now - lastHapticAt < 28L) return;
        lastHapticAt = now;
        performHapticFeedback(Build.VERSION.SDK_INT >= 34
                ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                : HapticFeedbackConstants.CLOCK_TICK);
    }
}

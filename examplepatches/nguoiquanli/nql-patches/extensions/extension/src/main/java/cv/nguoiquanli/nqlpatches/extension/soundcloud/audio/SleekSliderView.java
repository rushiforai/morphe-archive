package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Smooth animated horizontal slider:
 * - Tracks finger continuously without jerky step-jumps while dragging.
 * - Smoothly animates/snaps into the nearest discrete step when released.
 * - Supports double-tap reset and unified AMOLED accent palette.
 */
final class SleekSliderView extends View {

    interface ValueFormatter {
        String format(float value);
    }

    interface Listener {
        void onValueChanged(float value);
    }

    private static final int ACCENT = 0xFFFF6214;
    private static final int ACCENT_TEXT = 0xFFFF7A33;
    private final float density;
    private final int touchSlop;
    private final boolean dark;

    private final String title;
    private final float min;
    private final float max;
    private final float step;
    private final float defaultValue;
    private final boolean bipolar;
    private final ValueFormatter formatter;

    private float value;        // snapped logical value
    private float targetVisual; // continuous during drag, snapped on release
    private float displayValue; // smoothly interpolated visual value
    private float pressFrac;
    private Listener listener;

    private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float barLeft, barRight, barY, thumbR;
    private boolean dragging;
    private boolean moved;
    private float downX;
    private long lastTapUpAt;
    private long lastHapticAt;
    private float lastTickVal;
    private boolean animating;

    private final Runnable animTick = new Runnable() {
        @Override
        public void run() {
            float targetPress = dragging ? 1f : 0f;
            float dv = targetVisual - displayValue;
            float dp = targetPress - pressFrac;
            boolean more = false;

            if (Math.abs(dv) > (max - min) * 0.0015f) {
                displayValue += dv * (dragging ? 0.52f : 0.28f);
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

    SleekSliderView(
            Context context,
            boolean dark,
            String title,
            float min,
            float max,
            float step,
            float defaultValue,
            boolean bipolar,
            ValueFormatter formatter
    ) {
        super(context);
        this.dark = dark;
        this.density = context.getResources().getDisplayMetrics().density;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.title = title;
        this.min = min;
        this.max = max;
        this.step = step;
        this.defaultValue = defaultValue;
        this.bipolar = bipolar;
        this.formatter = formatter;
        this.value = defaultValue;
        this.targetVisual = defaultValue;
        this.displayValue = defaultValue;

        titlePaint.setTextSize(12.5f * density);
        titlePaint.setColor(dark ? 0xDDFFFFFF : 0xDD1A1A1A);
        titlePaint.setTypeface(Typeface.DEFAULT_BOLD);

        valPaint.setTextSize(12f * density);
        valPaint.setColor(ACCENT_TEXT);
        valPaint.setTypeface(Typeface.DEFAULT_BOLD);
        valPaint.setTextAlign(Paint.Align.RIGHT);

        trackPaint.setStrokeWidth(3.5f * density);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(dark ? 0x2FFFFFFF : 0x22000000);

        activePaint.setStrokeWidth(3.8f * density);
        activePaint.setStrokeCap(Paint.Cap.ROUND);
        activePaint.setColor(ACCENT);

        glowPaint.setStyle(Paint.Style.FILL);

        thumbPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setColor(ACCENT);

        thumbCorePaint.setStyle(Paint.Style.FILL);
        thumbCorePaint.setColor(0xFFFFFFFF);

        setHapticFeedbackEnabled(true);
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setValue(float v) {
        float next = snap(clamp(v));
        if (Math.abs(next - value) > 1e-5f || Math.abs(next - targetVisual) > 1e-5f) {
            value = next;
            targetVisual = next;
            if (!isAttachedToWindow()) {
                displayValue = next;
                invalidate();
            } else {
                startAnim();
            }
        }
    }

    float getValue() {
        return value;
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
        int h = (int) (46f * density);
        setMeasuredDimension(w, resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        thumbR = 7.5f * density;
        barLeft = 8f * density;
        barRight = Math.max(barLeft + 10f, w - 8f * density);
        barY = h - 12f * density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float alpha = isEnabled() ? 1.0f : 0.42f;
        titlePaint.setAlpha((int) (0xDD * alpha));
        valPaint.setAlpha((int) (255 * alpha));
        trackPaint.setAlpha((int) ((dark ? 0x2F : 0x22) * alpha));
        activePaint.setAlpha((int) (255 * alpha));
        thumbPaint.setAlpha((int) (255 * alpha));

        canvas.drawText(title, 2f * density, 16f * density, titlePaint);
        String readout = formatter != null ? formatter.format(value) : String.valueOf(value);
        canvas.drawText(readout, getWidth() - 2f * density, 16f * density, valPaint);

        canvas.drawLine(barLeft, barY, barRight, barY, trackPaint);
        float thumbX = valToX(displayValue);
        float originX = bipolar ? valToX(0f) : barLeft;
        if (Math.abs(thumbX - originX) > 1f) {
            canvas.drawLine(originX, barY, thumbX, barY, activePaint);
        }

        float r = thumbR * (1.0f + 0.18f * pressFrac);
        if (pressFrac > 0.02f) {
            int ga = Math.round(52 * pressFrac * alpha);
            glowPaint.setColor((ACCENT & 0x00FFFFFF) | (ga << 24));
            canvas.drawCircle(thumbX, barY, r * 1.55f, glowPaint);
        }
        canvas.drawCircle(thumbX, barY, r, thumbPaint);
        canvas.drawCircle(thumbX, barY, r * 0.42f, thumbCorePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                dragging = true;
                moved = false;
                downX = event.getX();
                lastTickVal = value;
                applyXContinuous(downX);
                startAnim();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (!dragging) return false;
                if (!moved && Math.abs(event.getX() - downX) > touchSlop) {
                    moved = true;
                }
                applyXContinuous(event.getX());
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
                        if (Math.abs(value - defaultValue) > 1e-4f) {
                            value = defaultValue;
                            tick();
                            if (listener != null) listener.onValueChanged(value);
                        }
                    } else {
                        lastTapUpAt = now;
                    }
                }
                // Smoothly snap visual thumb onto exact discrete step when finger releases
                targetVisual = value;
                startAnim();
                return true;

            default:
                return super.onTouchEvent(event);
        }
    }

    private void applyXContinuous(float x) {
        float norm = Math.max(0f, Math.min(1f, (x - barLeft) / Math.max(1f, barRight - barLeft)));
        float continuous = clamp(min + norm * (max - min));
        if (bipolar && Math.abs(continuous) <= step * 0.51f) {
            continuous = 0f;
        }
        targetVisual = continuous;
        float snapped = snap(continuous);
        if (bipolar && Math.abs(snapped) <= step * 0.51f) {
            snapped = 0f;
        }
        if (Math.abs(snapped - value) > 1e-4f) {
            value = snapped;
            if (Math.abs(snapped - lastTickVal) >= Math.max(step, (max - min) / 36f) || snapped == defaultValue) {
                lastTickVal = snapped;
                tick();
            }
            if (listener != null) listener.onValueChanged(value);
        }
        startAnim();
    }

    private float valToX(float v) {
        float norm = (clamp(v) - min) / Math.max(1e-5f, max - min);
        return barLeft + norm * (barRight - barLeft);
    }

    private float clamp(float v) {
        return Math.max(min, Math.min(max, v));
    }

    private float snap(float v) {
        if (step <= 0f) return v;
        return clamp(Math.round(v / step) * step);
    }

    private void tick() {
        long now = SystemClock.uptimeMillis();
        if (now - lastHapticAt < 28L) return;
        lastHapticAt = now;
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }
}
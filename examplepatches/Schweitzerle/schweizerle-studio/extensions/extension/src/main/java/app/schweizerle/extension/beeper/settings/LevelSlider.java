package app.schweizerle.extension.beeper.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * A slider that is its own label: the name on the left, the value on the right and the level as a
 * fill behind them. A notch marks the default, a double tap returns to it. Reports a fraction 0..1.
 */
final class LevelSlider extends View {

    interface Listener {
        void onChanged(float fraction);
    }

    static final int HEIGHT_DP = 46;
    private static final float CORNER_DP = 13f, TEXT_SP = 13.5f, PAD_DP = 13f;
    private static final long DOUBLE_TAP_MS = 280L;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Path clip = new Path();
    private final String title;
    private final float normal;
    private boolean pressed;
    private long tappedAt;
    private final float density;
    private float fraction;
    private Listener listener;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean dragging;
    private Runnable onCommit;

    void onCommit(Runnable action) { onCommit = action; }

    private final float min;
    private final float max;

    LevelSlider(Context context, Options.Range option) {
        super(context);
        min = option.min;
        max = option.max;
        setContentDescription(option.title);
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        density = context.getResources().getDisplayMetrics().density;
        title = option.title;
        normal = (option.defaultValue - min) / (max - min);
        text.setTypeface(Ui.MEDIUM);
        text.setFontFeatureSettings("tnum");
        text.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, TEXT_SP, getResources().getDisplayMetrics()));
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    void setFraction(float fraction) {
        this.fraction = Math.max(0f, Math.min(1f, fraction));
        invalidate();
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * A drag only starts once the finger moves sideways, so a vertical swipe that starts on the
     * slider still scrolls the page. A tap without movement jumps to that spot.
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                dragging = false;
                pressed = true;
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging) {
                    float dx = Math.abs(event.getX() - downX);
                    float dy = Math.abs(event.getY() - downY);
                    if (dx > touchSlop && dx > dy) {
                        dragging = true;
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                }
                if (dragging) {
                    moveTo(event.getX());
                }
                return true;
            case MotionEvent.ACTION_UP:
                tapOrDrop(event);
                // fall through to finish one history step
            case MotionEvent.ACTION_CANCEL:
                if (onCommit != null) onCommit.run();
                dragging = false;
                pressed = false;
                invalidate();
                return true;
            default:
                return true;
        }
    }

    private void tapOrDrop(MotionEvent event) {
        boolean second = !dragging && event.getEventTime() - tappedAt < DOUBLE_TAP_MS;
        tappedAt = dragging ? 0 : event.getEventTime();
        if (second) {
            performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            change(normal);
        } else moveTo(event.getX());
    }

    private void moveTo(float x) {
        float side = CORNER_DP * density * .5f, next = (x - side) / (getWidth() - 2 * side);
        // The default is easy to find again: it catches the finger and can be felt.
        if (Math.abs(next - normal) < .018f) next = normal;
        float before = fraction;
        change(next);
        boolean edge = fraction == 0 || fraction == 1 || fraction == normal;
        if (edge && before != fraction) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo node) {
        super.onInitializeAccessibilityNodeInfo(node);
        node.setClassName("android.widget.SeekBar");
        node.setRangeInfo(new AccessibilityNodeInfo.RangeInfo(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
                min * 100, max * 100, Math.round((min + fraction * (max - min)) * 100)));
        node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
        node.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
        node.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle args) {
        if (!isEnabled()) return false;
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            change(fraction + (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? .05f : -.05f));
            return true;
        }
        if (action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId() && args != null) {
            change((args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE) / 100 - min) / (max - min));
            return true;
        }
        return super.performAccessibilityAction(action, args);
    }

    @Override
    public boolean onKeyDown(int code, KeyEvent event) {
        if (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT) {
            change(fraction + (code == KeyEvent.KEYCODE_DPAD_LEFT ? -.05f : .05f));
            return true;
        }
        return super.onKeyDown(code, event);
    }

    private void change(float value) {
        setFraction(value);
        if (listener != null) {
            listener.onChanged(fraction);
            if (!pressed && onCommit != null) onCommit.run();
        }
    }

    @Override
    protected void onMeasure(int width, int height) {
        int tall = Math.max(Math.round(HEIGHT_DP * density), Math.round(text.getTextSize() * 2.4f));
        setMeasuredDimension(MeasureSpec.getSize(width), resolveSize(tall, height));
    }

    /** The number steps to the other side of the handle before the two would overlap. */
    private float valueLeft(float w, float handle, float width) {
        float gap = 7 * density, right = w - PAD_DP * density, left = right - width;
        boolean covered = handle > left - gap && handle < right + gap;
        return covered ? handle - gap - width : left;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight(), r = CORNER_DP * density, x = w * fraction;
        clip.rewind();
        clip.addRoundRect(0, 0, w, h, r, r, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        canvas.drawColor(Palette.FIELD);
        paint.setColor(pressed ? Palette.FILL_PRESSED : Palette.FILL);
        canvas.drawRect(0, 0, x, h, paint);
        paint.setColor(Palette.NOTCH);
        float notch = Math.max(r * .5f, Math.min(w - r * .5f, w * normal));
        canvas.drawRect(notch - .75f * density, h - 7 * density, notch + .75f * density, h, paint);
        // The edge of the fill is the handle.
        paint.setColor(Palette.ACCENT);
        float handle = Math.max(1.5f * density, Math.min(w - 1.5f * density, x)), half = (pressed ? 2.4f : 1.5f) * density;
        canvas.drawRect(handle - half, 0, handle + half, h, paint);
        canvas.restore();
        float base = h / 2 - (text.ascent() + text.descent()) / 2;
        String value = Math.round(100 * (min + (max - min) * fraction)) + " %";
        text.setColor(Palette.INK);
        canvas.drawText(title, PAD_DP * density, base, text);
        text.setColor(Palette.ACCENT);
        canvas.drawText(value, valueLeft(w, handle, text.measureText(value)), base, text);
    }
}

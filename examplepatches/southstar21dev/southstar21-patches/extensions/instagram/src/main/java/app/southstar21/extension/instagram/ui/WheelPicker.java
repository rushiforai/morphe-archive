package app.southstar21.extension.instagram.ui;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.instagram.ui.WheelPicker;
import app.southstar21.extension.shared.settings.Tr;

/**
 * A wheel of values, as in the menu's time sheet: five rows showing, the picked one in the middle
 * big and bold, the others smaller and fading out. Drag or fling it; it eases onto a row, never
 * past it. It goes round, so after the last value comes the first again.
 */
@SuppressLint("ViewConstructor")
public final class WheelPicker extends View implements BottomSheet.DragsVertically {
    public interface Listener {
        void onPicked(int index);
    }

    private static final int SHOWN = 5;

    private final Fluid.Palette p;
    private final float density;
    private final String[] labels;
    /** Where the wheel is, in rows: the row in the middle is round(offset). */
    private float offset;
    private int picked;
    private Listener listener;
    private ValueAnimator settle;
    private VelocityTracker tracker;
    private float lastY, downY;
    private boolean dragging;
    private final int slop;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public WheelPicker(Context context, Fluid.Palette p, String[] labels, int picked) {
        super(context);
        this.p = p;
        this.density = context.getResources().getDisplayMetrics().density;
        this.labels = labels;
        this.picked = picked;
        this.offset = picked;
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        paint.setTextAlign(Paint.Align.CENTER);
        setFocusable(true);
        setClickable(true);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public int picked() {
        return picked;
    }

    /** Turns the wheel to {@code index}, easing there if {@code animate}. */
    public void setPicked(int index, boolean animate) {
        if (settle != null) settle.cancel();
        int n = labels.length;
        index = ((index % n) + n) % n;
        // The short way round.
        float from = offset;
        float base = Math.round(from) - mod(Math.round(from), n) + index;
        if (base - from > n / 2f) base -= n;
        if (from - base > n / 2f) base += n;
        picked = index;
        if (!animate) {
            offset = base;
            invalidate();
            return;
        }
        glide(base);
    }

    private static int mod(int a, int n) {
        return ((a % n) + n) % n;
    }

    private float rowHeight() {
        return 44 * density;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(rowHeight() * SHOWN));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float row = rowHeight(), mid = getHeight() / 2f, cx = getWidth() / 2f;
        int n = labels.length;
        int first = (int) Math.floor(offset) - SHOWN / 2 - 1;
        for (int i = first; i <= first + SHOWN + 2; i++) {
            float y = mid + (i - offset) * row;
            float away = Math.abs(i - offset);
            if (away > SHOWN / 2f + 0.5f) continue;
            // Bigger and bolder near the middle, fainter away from it.
            float near = Math.max(0f, 1f - away);
            paint.setTextSize((22 + 8 * near) * density);
            paint.setTypeface(near > 0.5f ? Fluid.BOLD : Fluid.MEDIUM);
            paint.setColor(near > 0.5f ? p.text : p.sub);
            float alpha = away < 1f ? 1f - 0.45f * away : Math.max(0.15f, 0.55f - 0.3f * (away - 1f));
            paint.setAlpha(Math.round(255 * alpha));
            float base = y - (paint.descent() + paint.ascent()) / 2f;
            canvas.drawText(labels[mod(i, n)], cx, base, paint);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (settle != null) settle.cancel();
                tracker = VelocityTracker.obtain();
                tracker.addMovement(e);
                lastY = downY = e.getY();
                dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE: {
                if (tracker != null) tracker.addMovement(e);
                if (!dragging && Math.abs(e.getY() - downY) > slop) {
                    dragging = true;
                    ViewParent parent = getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                }
                if (dragging) {
                    int before = Math.round(offset);
                    offset -= (e.getY() - lastY) / rowHeight();
                    if (Math.round(offset) != before) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    invalidate();
                }
                lastY = e.getY();
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                float velocity = 0f;
                if (tracker != null) {
                    tracker.addMovement(e);
                    tracker.computeCurrentVelocity(1000);
                    velocity = tracker.getYVelocity();
                    tracker.recycle();
                    tracker = null;
                }
                float target;
                if (dragging) {
                    // A fling carries on a way, as far as its speed takes it, then lands on a row.
                    target = Math.round(offset - velocity * 0.18f / rowHeight());
                } else if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                    // A tap on a row above or below turns the wheel to it.
                    target = Math.round(offset + (e.getY() - getHeight() / 2f) / rowHeight());
                } else {
                    target = Math.round(offset);
                }
                dragging = false;
                glide(target);
                return true;
            }
            default:
                return true;
        }
    }

    private void glide(float target) {
        if (settle != null) settle.cancel();
        float from = offset;
        settle = ValueAnimator.ofFloat(from, target);
        settle.setDuration((long) Math.min(700, 220 + 60 * Math.abs(target - from)));
        settle.setInterpolator(Motion.SPRING);
        int[] lastRow = {Math.round(from)};
        settle.addUpdateListener(a -> {
            offset = (float) a.getAnimatedValue();
            int r = Math.round(offset);
            if (r != lastRow[0]) {
                lastRow[0] = r;
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
            invalidate();
        });
        settle.start();
        int now = mod(Math.round(target), labels.length);
        if (now != picked) {
            picked = now;
            if (listener != null) listener.onPicked(now);
        }
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        CharSequence what = getContentDescription();
        info.setContentDescription(what != null && what.length() > 0 ? what + ", " + labels[picked] : labels[picked]);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        int step = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? 1
                : action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD ? -1 : 0;
        if (step == 0) return super.performAccessibilityAction(action, arguments);
        glide(Math.round(offset) + step);
        return true;
    }
}

package app.template.extension;

import android.content.Context;
import android.graphics.*;
import android.view.*;

import java.util.function.IntConsumer;

/** Material 3 slider: a thick split track, a slim upright handle and an end dot. */
final class Slider extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int max, fill, rest;
    private final IntConsumer changed;
    private final float dp;
    private int value;
    private float downX, downY;
    private boolean held;

    Slider(Context c, int value, int max, int fill, int ignored, IntConsumer changed) {
        super(c);
        this.max = Math.max(1, max);
        this.value = Math.max(0, Math.min(this.max, value));
        this.fill = fill;
        // The quiet half is a pale (or deep, at night) shade of the same accent.
        boolean night = Reflect.night(c);
        this.rest = Reflect.system(c, night ? "system_accent1_700" : "system_accent1_100",
                night ? 0xFF46464F : 0xFFE8DEF8);
        this.changed = changed;
        dp = c.getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onMeasure(int width, int height) {
        setMeasuredDimension(MeasureSpec.getSize(width), (int) (48 * dp));
    }

    private void part(Canvas canvas, float l, float r, float leftCorner, float rightCorner, int color) {
        if (r - l < 1) return;
        float mid = getHeight() / 2f;
        float a = leftCorner * dp, b = rightCorner * dp;
        Path path = new Path();
        path.addRoundRect(new RectF(l, mid - 8 * dp, r, mid + 8 * dp),
                new float[] {a, a, b, b, b, b, a, a}, Path.Direction.CW);
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float left = 16 * dp, right = getWidth() - 16 * dp, mid = getHeight() / 2f;
        float x = left + (right - left) * value / max;
        float wide = (held ? 1 : 2) * dp, gap = 6 * dp + wide;
        part(canvas, left, x - gap, 8, 2, fill);
        part(canvas, x + gap, right, 2, 8, rest);
        paint.setColor(fill);
        if (right - x - gap > 10 * dp) canvas.drawCircle(right - 7 * dp, mid, 2 * dp, paint);
        canvas.drawRoundRect(x - wide, mid - 22 * dp, x + wide, mid + 22 * dp, wide, wide, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = e.getX();
            downY = e.getY();
            held = true;
            invalidate();
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            held = false;
            invalidate();
            if (action == MotionEvent.ACTION_CANCEL) return true;
        }
        float dx = Math.abs(e.getX() - downX), dy = Math.abs(e.getY() - downY);
        boolean sideways = dx > ViewConfiguration.get(getContext()).getScaledTouchSlop() && dx > dy;
        // A sideways drag belongs to the slider; an up or down drag scrolls the page.
        if (sideways) getParent().requestDisallowInterceptTouchEvent(true);
        if (sideways || action == MotionEvent.ACTION_UP) {
            float part = (e.getX() - 16 * dp) / Math.max(1f, getWidth() - 32 * dp);
            int next = Math.round(Math.max(0f, Math.min(1f, part)) * max);
            if (next != value) {
                value = next;
                invalidate();
                changed.accept(value);
            }
        }
        return true;
    }
}

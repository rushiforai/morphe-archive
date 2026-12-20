package dev.jason.gboardpatches.extension.swipedismiss;

public final class GboardSwipeDismissGesture {
    public static final float DISTANCE_DP = 48f, DIRECTION_RATIO = 1.2f;
    public static final long DEFAULT_LONG_PRESS_TIMEOUT_MS = 300L, MAX_SWIPE_DURATION_MS = 500L;
    private int pointerId = -1; private float downX, downY; private long downTime; private boolean hasLeftTouchSlop, consumed;

    public static boolean isHeaderStart(float x, float y, int left, int top, int right, int bottom) {
        return right > left && bottom > top && x >= left && x < right && y >= top && y < bottom;
    }

    public void begin(boolean admitted, int id, float x, float y) { begin(admitted, id, x, y, 0L); }
    public void begin(boolean admitted, int id, float x, float y, long downTime) {
        reset(); if (admitted && id >= 0) { pointerId = id; downX = x; downY = y; this.downTime = downTime; }
    }
    public boolean move(int id, float x, float y, float density, float touchSlop) { return move(id, x, y, density, touchSlop, 0L, Long.MAX_VALUE); }

    public boolean move(int id, float x, float y, float density, float touchSlop, long eventTime, long longPressTimeout) {
        if (id != pointerId || consumed) return false;
        float dx = Math.abs(x - downX), dy = y - downY, slop = Math.max(touchSlop, 0f);
        if (dy < -slop || (dx > slop && dx > dy)) return fail();
        if (eventTime > 0L && downTime > 0L && eventTime >= downTime) {
            long elapsed = eventTime - downTime;
            long timeout = longPressTimeout > 0L ? Math.min(longPressTimeout, DEFAULT_LONG_PRESS_TIMEOUT_MS) : DEFAULT_LONG_PRESS_TIMEOUT_MS;
            if (elapsed > MAX_SWIPE_DURATION_MS) return fail();
            boolean withinSlop = dx <= slop && Math.abs(dy) <= slop;
            if (withinSlop || !hasLeftTouchSlop) { if (elapsed >= timeout) return fail(); if (!withinSlop) hasLeftTouchSlop = true; }
        }
        if (dy >= DISTANCE_DP * (density > 0f ? density : 1f) && dy >= dx * DIRECTION_RATIO) { consumed = true; return true; }
        return false;
    }

    private boolean fail() { reset(); return false; }
    public boolean isConsumed() { return consumed; }
    public boolean isTracking() { return pointerId >= 0; }
    public void reset() { pointerId = -1; downTime = 0L; hasLeftTouchSlop = false; consumed = false; }
}

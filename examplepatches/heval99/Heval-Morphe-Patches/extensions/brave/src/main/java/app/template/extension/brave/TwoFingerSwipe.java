package app.template.extension.brave;

/**
 * Recognises a two-finger swipe down: both fingers move down by at least the minimum distance while the
 * distance between them changes by no more than a quarter (otherwise it is a pinch). Fires once per gesture.
 * Plain values only, so it can be unit tested without Android.
 */
final class TwoFingerSwipe {
    // MotionEvent action codes.
    static final int DOWN = 0;
    static final int UP = 1;
    static final int MOVE = 2;
    static final int CANCEL = 3;
    static final int POINTER_DOWN = 5;
    static final int POINTER_UP = 6;

    private boolean tracking;
    private boolean fired;
    private float startY0;
    private float startY1;
    private float startSpread;

    void reset() {
        tracking = false;
        fired = false;
    }

    /** Returns true on the move that completes the swipe. */
    boolean onEvent(int action, int pointers, float x0, float y0, float x1, float y1, float minDistance) {
        switch (action) {
            case DOWN:
                reset();
                return false;
            case POINTER_DOWN:
                tracking = pointers == 2 && !fired;
                startY0 = y0;
                startY1 = y1;
                startSpread = spread(x0, y0, x1, y1);
                return false;
            case MOVE:
                if (!tracking || pointers != 2) return false;
                float change = Math.abs(spread(x0, y0, x1, y1) - startSpread);
                if (change > Math.max(0.25f * startSpread, 0.5f * minDistance)) {
                    tracking = false; // a pinch
                    return false;
                }
                if (y0 - startY0 >= minDistance && y1 - startY1 >= minDistance) {
                    tracking = false;
                    fired = true;
                    return true;
                }
                return false;
            case UP:
            case CANCEL:
                reset();
                return false;
            case POINTER_UP:
                tracking = false;
                return false;
            default:
                return false;
        }
    }

    private static float spread(float x0, float y0, float x1, float y1) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}

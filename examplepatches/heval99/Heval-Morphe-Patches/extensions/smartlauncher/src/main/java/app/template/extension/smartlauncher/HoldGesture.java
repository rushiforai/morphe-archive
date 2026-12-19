package app.template.extension.smartlauncher;

/**
 * Decision logic of the "hold the drawer title" gesture, kept free of Android types so it runs in
 * plain JVM tests. The caller owns the timer: it calls {@link #start} on touch down, {@link #move}
 * on every move, {@link #cancel} on up/cancel, and {@link #fire} when the hold time has passed.
 */
final class HoldGesture {
    /** How long the title must be held, in milliseconds. */
    static final long HOLD_MS = 1000;

    private boolean armed;
    private float downX;
    private float downY;

    void start(float x, float y) {
        armed = true;
        downX = x;
        downY = y;
    }

    /** Disarms the gesture when the finger left the touch slop around the down point. */
    boolean move(float x, float y, float slop) {
        if (!armed) return false;
        float dx = x - downX;
        float dy = y - downY;
        if (dx * dx + dy * dy > slop * slop) armed = false;
        return armed;
    }

    void cancel() {
        armed = false;
    }

    /** True once per start, and only while the gesture is still armed. */
    boolean fire() {
        boolean wasArmed = armed;
        armed = false;
        return wasArmed;
    }

    boolean isArmed() {
        return armed;
    }
}

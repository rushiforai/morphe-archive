package app.southstar21.extension.shared.bar;

/**
 * A finger so quick over the page that it was gone before anything moved: its travel never counted, as
 * nothing had scrolled with it yet. Told of the whole gesture, this says what is still owed as it lifts.
 */
final class Flick {
    /** How long after the finger the page may start to move and still be its doing. */
    static final long WAIT_MS = 200;

    private float downX, downY;
    private boolean settled = true;
    private float owed;
    private long until;

    void down(float x, float y) {
        downX = x;
        downY = y;
        settled = false;
        owed = 0f;
    }

    /** Its travel counted, or it is something else (a pinch, a press on the bar, a sheet). */
    void settle() {
        settled = true;
    }

    /**
     * The finger lifts.
     *
     * @return how far it went up or down, or 0 when that counted already or is no scroll
     */
    float up(float x, float y, float threshold) {
        if (settled) return 0f;
        settled = true;
        float dx = x - downX, dy = y - downY;
        return Math.abs(dy) > threshold && Math.abs(dy) > Math.abs(dx) * 1.5f ? dy : 0f;
    }

    /** Nothing has moved yet: {@code dy} counts once something does. */
    void owe(float dy, long now) {
        owed = dy;
        until = now + WAIT_MS;
    }

    /** Something in the window scrolled: what a flick just before is owed for it, once, or 0. */
    float take(long now) {
        float dy = now <= until ? owed : 0f;
        owed = 0f;
        return dy;
    }
}

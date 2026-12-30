package app.template.extension.truecaller.glass;

/**
 * Hide on scroll for a page that moves no views (#260): what the finger's movement on it asks for, free of
 * Android types so a JVM unit test can check it. A drag counts from the touch slop on, and only when it is
 * mostly vertical, made with one finger and on a page that can scroll. After the threshold in one direction
 * it asks to hide the bar (the page goes down) or to show it (back up); turning around starts again. The
 * request outlives the finger for a moment, because a flick can end before the page has moved.
 */
final class FingerScroll {

    /** How long a request stays valid after the finger left the screen. */
    static final long SETTLE_MS = 500;

    private enum State { IDLE, UNDECIDED, SCROLLING, LIFTED }

    private final float slop;

    private final float threshold;

    private State state = State.IDLE;

    private float startX;

    private float startY;

    private float lastY;

    /** Distance in the current direction: positive while the page goes down, negative while it goes up. */
    private float travel;

    /** The page can scroll further down; at its end, pushing on moves nothing. */
    private boolean roomBelow;

    private long liftedAt;

    FingerScroll(float slop, float threshold) {
        this.slop = Math.max(1f, slop);
        this.threshold = Math.max(1f, threshold);
    }

    float startX() {
        return this.startX;
    }

    float startY() {
        return this.startY;
    }

    /** The first finger went down on the page. */
    void start(float x, float y) {
        this.state = State.UNDECIDED;
        this.startX = x;
        this.startY = y;
        this.travel = 0f;
        this.roomBelow = true;
    }

    /**
     * The finger moved.
     *
     * @return true once per drag, when it has become a vertical one: call {@link #setPage} then
     */
    boolean move(float x, float y) {
        if (this.state == State.SCROLLING) {
            add(this.lastY - y);
            this.lastY = y;
            return false;
        }
        if (this.state != State.UNDECIDED) {
            return false;
        }
        final float dx = Math.abs(x - this.startX);
        final float dy = Math.abs(y - this.startY);
        if (Math.max(dx, dy) <= this.slop) {
            return false;
        }
        if (dx >= dy) {
            cancel(); // a swipe to the side: pager, carousel or a row's swipe action
            return false;
        }
        this.state = State.SCROLLING;
        this.lastY = this.startY + ((y > this.startY) ? this.slop : -this.slop);
        add(this.lastY - y);
        this.lastY = y;
        return true;
    }

    /** What the page under the finger can do; one that cannot scroll ends the drag. */
    void setPage(boolean canScrollDown, boolean canScrollUp) {
        if (!canScrollDown && !canScrollUp) {
            cancel();
            return;
        }
        this.roomBelow = canScrollDown || this.travel < 0f;
        if (!this.roomBelow) {
            this.travel = 0f;
        }
    }

    /** The finger left the screen; what it asked for stays valid for SETTLE_MS. */
    void lift(long now) {
        if (this.state == State.SCROLLING) {
            this.state = State.LIFTED;
            this.liftedAt = now;
        } else {
            cancel();
        }
    }

    /** Ends the drag and drops what it asked for (second finger, system gesture, touch on the bar). */
    void cancel() {
        this.state = State.IDLE;
        this.travel = 0f;
    }

    /** The request was carried out or is out of date; a running drag counts again from here. */
    void forget() {
        this.travel = 0f;
    }

    boolean wantsHide(long now) {
        return this.travel >= this.threshold && isValid(now);
    }

    boolean wantsShow(long now) {
        return this.travel <= -this.threshold && isValid(now);
    }

    private boolean isValid(long now) {
        return this.state == State.SCROLLING || (this.state == State.LIFTED && now - this.liftedAt <= SETTLE_MS);
    }

    private void add(float step) {
        if (step == 0f) {
            return;
        }
        if (step < 0f) {
            this.roomBelow = true; // it went up, so it can come back down
        } else if (!this.roomBelow) {
            this.travel = 0f;
            return;
        }
        if ((step > 0f) != (this.travel > 0f)) {
            this.travel = 0f;
        }
        this.travel += step;
    }
}

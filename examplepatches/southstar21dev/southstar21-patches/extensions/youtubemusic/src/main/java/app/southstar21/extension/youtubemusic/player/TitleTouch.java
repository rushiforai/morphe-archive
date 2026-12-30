package app.southstar21.extension.youtubemusic.player;

/**
 * Tells a tap from a finger held or drawn along, which Android makes a click of too. Only that gesture's
 * own click is held back, not what comes after it. Without Android types, for the tests.
 */
final class TitleTouch {
    /** How far a finger may move in a tap (pixels). */
    float slop = 24f;

    private float downX, downY;
    private long downAt;
    private boolean moved, other;
    private int gesture;

    void down(long time, float x, float y) {
        gesture++;
        downX = x;
        downY = y;
        downAt = time;
        moved = false;
        other = false;
    }

    void move(float x, float y, int fingers) {
        moved |= fingers > 1 || Math.hypot(x - downX, y - downY) > slop;
    }

    /** The finger is up again. True if it wasn't a tap: {@link #clicked} is due after its click. */
    boolean up(long time, long hold) {
        other = moved || time - downAt >= hold;
        return other;
    }

    /** The number of the gesture that's on or was last. */
    int gesture() {
        return gesture;
    }

    /** The click of a gesture has come, if there was one. */
    void clicked(int gesture) {
        if (gesture == this.gesture) other = false;
    }

    /** Whether a click now comes from a gesture that wasn't a tap. */
    boolean standsBack() {
        return other;
    }
}

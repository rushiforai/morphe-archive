package app.southstar21.extension.youtubemusic.player;

/**
 * Tells the second tap of a double tap, by the same measures as Android's own GestureDetector, so none
 * it would count is missed. Without Android types, for the tests.
 */
final class DoubleTap {
    /** How long after a tap a second one still counts (ms), and how far from it (pixels). */
    private final long timeout;
    private final float slop;
    private boolean armed;
    private long upAt;
    private float downX, downY;
    private boolean downInside;

    DoubleTap(long timeout, float slop) {
        this.timeout = timeout;
        this.slop = slop;
    }

    /**
     * A finger goes down, {@code inside} the place that matters or not. True if it's a second tap with
     * either of the two inside: YouTube Music goes by the first.
     */
    boolean down(long time, float x, float y, boolean inside) {
        boolean second = armed && time - upAt <= timeout && Math.hypot(x - downX, y - downY) <= slop
                && (inside || downInside);
        armed = false;
        downX = x;
        downY = y;
        downInside = inside;
        return second;
    }

    /** The finger is up again. */
    void up(long time) {
        armed = true;
        upAt = time;
    }

    /** The touch was taken over. */
    void cancel() {
        armed = false;
    }

    /** Whether {@code x} is on the middle third of something this wide, where a double tap doesn't seek. */
    static boolean middle(float x, float left, float width) {
        return x >= left + width / 3f - 1f && x <= left + width * 2f / 3f + 1f;
    }
}

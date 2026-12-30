package app.template.extension.monefy;

/** A tap that starts and ends in the empty centre of the chart. Free of Android types so it runs in plain JVM tests. */
final class CentreTap {
    // The values of MotionEvent.ACTION_DOWN, ACTION_UP and ACTION_MOVE.
    static final int DOWN = 0;
    static final int UP = 1;
    static final int MOVE = 2;

    private boolean started;

    /** True on the UP that completes a tap. A swipe the pager takes over ends in a cancel, which is none. */
    boolean touch(int action, boolean inCentre) {
        switch (action) {
            case DOWN:
                started = inCentre;
                return false;
            case MOVE:
                started &= inCentre;
                return false;
            case UP:
                boolean tap = started && inCentre;
                started = false;
                return tap;
            default:
                started = false;
                return false;
        }
    }
}

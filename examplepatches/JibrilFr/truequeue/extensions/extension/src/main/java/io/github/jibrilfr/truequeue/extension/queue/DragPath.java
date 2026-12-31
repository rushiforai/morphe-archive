package io.github.jibrilfr.truequeue.extension.queue;

/**
 * Follows an entry while the user drags it, to tell when they only put it back.
 *
 * <p>The place right after the last song of the user is also the one of the first song of the playlist. This song joins
 * the user's queue if it comes back there from above, and stays in the playlist if it comes back from below.
 */
final class DragPath {

    private static final int NONE = -1;

    private int origin = NONE;
    private boolean wentUp;

    /** The entry moved over another one. */
    void move(int from, int to) {
        if (origin == NONE) origin = from;
        wentUp |= to < origin;
    }

    /** @return If dropping the entry at this index changes nothing. */
    boolean isBack(int to) {
        return to == origin && !wentUp;
    }

    /** The user dropped the entry. */
    void end() {
        origin = NONE;
        wentUp = false;
    }
}

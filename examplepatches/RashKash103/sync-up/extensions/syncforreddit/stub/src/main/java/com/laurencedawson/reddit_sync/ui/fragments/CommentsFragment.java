package com.laurencedawson.reddit_sync.ui.fragments;

/**
 * A post's comments.
 *
 * <p>Compile only. The four members are the ones Sync's own comment navigation buttons are bound
 * to, which is why they keep their names: each follows whichever navigation mode the reader chose
 * (parent comments, the poster's, a keyword, and the rest).
 */
public class CommentsFragment {
    /** The next comment in the chosen navigation mode. */
    public void onNextClicked() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The previous comment in the chosen navigation mode. */
    public void onPreviousClicked() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The end of the thread. */
    public boolean nextLongPressed() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The top of the thread. */
    public boolean previousLongPressed() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The thread, which holds the post once it has arrived. */
    public ya.c A3() {
        throw new UnsupportedOperationException("Stub");
    }
}

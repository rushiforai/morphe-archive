package app.southstar21.extension.x.navbar;

/**
 * Whether the page behind the glass looks different than on the frame before. Asked on every frame, so
 * it only compares numbers.
 * <p>
 * X counts its new recordings of the page, but a page that scrolls is moved rather than recorded again. That
 * shows as a frame X asked for. Frames the bar asked for itself look the same from the outside, so those
 * don't count: otherwise telling the bar about a change would be the next change, without end.
 */
final class PageWatch {
    /** So many frames in a row where a new recording came right after telling the bar: it's the bar that causes them. */
    static final int ECHOES = 10;

    private long recordings = Long.MIN_VALUE, place = Long.MIN_VALUE;
    private boolean told;
    private int echoes;

    /**
     * @param recordings how often X has recorded the page
     * @param place      where the recordings and the bar are, in a number
     * @param drawn      something in the window asked for this frame
     * @param own        the bar did
     */
    boolean changed(long recordings, long place, boolean drawn, boolean own) {
        boolean moved = place != this.place;
        boolean recorded = recordings != this.recordings;
        this.place = place;
        this.recordings = recordings;
        boolean theirs = drawn && !own;
        echoes = recorded && own && !moved ? echoes + (told ? 1 : 0) : 0;
        told = moved || theirs || recorded && echoes < ECHOES;
        return told;
    }
}

package app.template.extension.truecaller.glass;

/**
 * The decisions of Hide on scroll (#279), free of Android types so a JVM unit test can check them.
 * The bar slides away once the page has scrolled down by more than the threshold in one direction,
 * and comes back after the same distance up, at the top of the list, while the bar is touched, or
 * on reset (tab or page change). A step larger than the limit is a content jump, not a scroll.
 */
final class ScrollHiding {

    /** Distance the page must scroll in one direction before the bar slides, in dp. */
    static final int THRESHOLD_DP = 24;

    /** Extra distance below the bar's bottom margin when it is out, so its shadow and rim go too, in dp. */
    static final int HIDDEN_EXTRA_DP = 16;

    private final int threshold;

    /** Distance scrolled in the current direction: positive down, negative up. */
    private int travel;

    private boolean hidden;

    ScrollHiding(int threshold) {
        this.threshold = Math.max(1, threshold);
    }

    boolean isHidden() {
        return this.hidden;
    }

    /**
     * One scroll step of the page.
     *
     * @param dy how far the content moved: positive when it scrolled down (finger moving up)
     * @param atTop the list cannot scroll up any further
     * @param touchingBar the user is pressing or swiping the bar itself
     * @param limit the largest believable step (larger is a content change); 0 or less for no limit
     * @return whether the bar is now hidden
     */
    boolean onScroll(int dy, boolean atTop, boolean touchingBar, int limit) {
        if (atTop || touchingBar) {
            return reset();
        }
        if (dy == 0) {
            return this.hidden;
        }
        if (limit > 0 && Math.abs(dy) > limit) {
            this.travel = 0;
            return this.hidden;
        }
        if ((dy > 0) != (this.travel > 0)) {
            this.travel = 0;
        }
        this.travel = clampedSum(this.travel, dy);
        if (this.travel >= this.threshold) {
            this.hidden = true;
        } else if (this.travel <= -this.threshold) {
            this.hidden = false;
        }
        return this.hidden;
    }

    /** The bar was hidden by the finger's movement instead (FingerScroll): count from here. */
    void hide() {
        this.travel = 0;
        this.hidden = true;
    }

    /** Shows the bar and forgets the distance scrolled; returns false (not hidden). */
    boolean reset() {
        this.travel = 0;
        this.hidden = false;
        return false;
    }

    /**
     * How far a list's content has scrolled, from its own scroll position and the top of one of its
     * children: a ScrollView moves its scroll position, a RecyclerView moves its children.
     */
    static int contentOffset(int scrollY, int anchorTop) {
        return scrollY - anchorTop;
    }

    /** How far the bar moves down to leave the screen: its height, its bottom margin and the extra. */
    static int hiddenOffset(int barHeight, int bottomMargin, int extra) {
        return Math.max(0, barHeight) + Math.max(0, bottomMargin) + Math.max(0, extra);
    }

    private static int clampedSum(int a, int b) {
        final long sum = (long) a + b;
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, sum));
    }
}

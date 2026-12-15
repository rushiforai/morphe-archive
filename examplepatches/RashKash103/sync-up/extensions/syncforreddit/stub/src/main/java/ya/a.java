package ya;

/**
 * What a feed is told when one of its rows is tapped. The posts fragment is one.
 *
 * <p>Compile only, and only what is called is declared.
 */
public interface a {
    /**
     * Opens a post's picture, video, or album in Sync's viewer. The views are for the
     * transition into it, and nothing is a valid answer: Sync's own small cards pass nothing.
     */
    void k(r0.d[] views, xa.d post);

    /** Opens a post's comments. */
    void v(xa.d post);
}

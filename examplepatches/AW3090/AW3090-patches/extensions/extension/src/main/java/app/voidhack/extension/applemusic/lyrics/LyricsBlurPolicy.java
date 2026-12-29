package app.voidhack.extension.applemusic.lyrics;

/** Pure-JVM blur level calculations for unfocused synced lyrics rows. */
public final class LyricsBlurPolicy {
    public static final int NO_ANCHOR = Integer.MIN_VALUE;

    private LyricsBlurPolicy() {}

    /**
     * Computes the 1-based blur level ({@code 1..maxLevels}) for a lyric line, or {@code 0} when
     * the row should remain sharp.
     *
     * <p>The sharp focus interval is inclusive {@code [firstAnchor, lastAnchor]}:
     * <ul>
     *   <li>Normal active line(s): {@code firstAnchor <= lastAnchor}. Lines inside the range stay
     *       sharp; lines above blur by {@code firstAnchor - lineIndex}, and lines below blur by
     *       {@code lineIndex - lastAnchor}.</li>
     *   <li>Active interlude at adapter slot {@code k >= 0}: {@code firstAnchor = k} and
     *       {@code lastAnchor = k - 1}. The interlude row itself has {@code lineIndex < 0} and
     *       stays sharp, while line {@code k - 1} above and line {@code k} below both get level 1.</li>
     * </ul>
     */
    public static int blurLevel(int lineIndex, int firstAnchor, int lastAnchor, int maxLevels) {
        if (lineIndex < 0 || maxLevels <= 0 || firstAnchor == NO_ANCHOR || lastAnchor == NO_ANCHOR) {
            return 0;
        }
        int distance;
        if (lineIndex < firstAnchor) {
            distance = firstAnchor - lineIndex;
        } else if (lineIndex > lastAnchor) {
            distance = lineIndex - lastAnchor;
        } else {
            return 0;
        }
        return Math.min(distance, maxLevels);
    }
}

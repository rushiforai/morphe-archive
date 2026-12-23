package app.tikkamasalla.stremio.oneahead;

/**
 * SP-139: which opening that the player already holds settles the question for the live theme path (the stored theme
 * song matched on the sound the listener heard, {@link ThemeLiveStage}).
 *
 * <p>Until now ANY opening stopped that path ("theme-live ... done why=has-op") and kept its range out. Two TV cases,
 * both with the listener's own match:
 * <ul>
 * <li>Round ZTh, Dragon Ball Super S1E6: it arrived 9 s after the first picture as a button ("sp51 late-listener ...
 *     action=keep:uncorroborated"), the theme path stopped a moment before its lock, and nothing skipped by itself.</li>
 * <li>Round ZTg, The Future Diary S1E5: the listener's match 35.0-107.9 was skipped, the theme path stopped, and the
 *     13 s the song runs on (to 121) played.</li>
 * </ul>
 * The listener's match already ranks below the theme song where the lists are merged (IntroSkipBridge.combine places
 * a theme range first; the listener's is added last and only where nothing overlaps), so the theme path may go on
 * and its range may come in. Every other source keeps its place there, button or not (a theme range fills only a
 * type no real source has), so every other opening still settles it: letting the theme path run against a database
 * button would be work thrown away (review of SP-139). Pure rule.
 */
public final class ThemeRank {
    private ThemeRank() {
    }

    /**
     * True when an opening from {@code source} leaves nothing for the theme path to add: every opening except the
     * listener's own match ({@link ListenerSource#SOURCE}), automatic or a button. Never throws.
     */
    public static boolean opSettles(String source) {
        return !ListenerSource.SOURCE.equals(source);
    }

    /** SP-355: the worker's opening [start, end) is the one of the {@code song} the theme path verified whole in this playback. */
    private static boolean sameOpening(double[] song, String source, double start, double end) {
        return song != null && OneAheadResult.SOURCE.equals(source) && start < song[1] && song[0] < end;
    }

    /**
     * SP-355: a song verified whole that runs past the worker's opening takes its place, also when that one was skipped
     * already (TV 12-21 Band of Brothers S1E3: 9.4-102.8 skipped, 8-134.9 verified at 107 and dropped without a line; the
     * opening's last 28 s played).
     */
    public static boolean songExtends(double[] song, String source, double start, double end) {
        return sameOpening(song, source, start, end) && song[1] > end + 1.0;
    }

    /** SP-355: the song stands for this worker opening: it runs past it, or the worker's is not worth a jump of its own beyond it. */
    public static boolean songStandsFor(double[] song, String source, double start, double end) {
        return songExtends(song, source, start, end) || songKeepsOut(song, source, start, end);
    }

    /**
     * SP-355: with the whole song on the player's list, a worker range of the same opening that differs by less than a
     * follow-up jump is worth ({@link ThemeLiveAuto#FOLLOW_MIN_LEFT_S}) is left out: The Glory S1E2, song 8-62.5, worker 6-66.1
     * (1.8 s past the file's own chapter end): a second jump, or a button, for 3.6 s that are not the opening's.
     */
    public static boolean songKeepsOut(double[] song, String source, double start, double end) {
        return sameOpening(song, source, start, end) && end < song[1] + ThemeLiveAuto.FOLLOW_MIN_LEFT_S
                && start > song[0] - ThemeLiveAuto.FOLLOW_MIN_LEFT_S;
    }
}

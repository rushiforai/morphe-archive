package app.tikkamasalla.stremio.introskip;

/**
 * SP-346: whether an OP-26c subtitle recap guess may be offered as a "Skip Recap" button. Pure.
 *
 * <p>Device 12-18 22:21, Dexter S2E3: the cue-gap mode framed 100.6-171.4 s from a "Previously on" line in a subtitle
 * file running about 100 s off the video, over the opening titles (box opening 79.8-177.5, databases: recap 0-73).
 * Recorder 12-17/18, every logged proposal: cue-gap matched a real recap in 0 of 2 (the other, 29.5-96.7 against a
 * database recap 32-47, ran 50 s into story because no 3 s pause followed the recap), so it is log-only: only the
 * modes listed in {@link #offers} make a button. A guess that starts inside a known opening, or covers more than
 * {@link #OVERLAP_TOL_S} of one, is dropped; a guess running at most that far into an opening ends at its start
 * ({@link #clampEnd}). The bridge rebuilds its list on every arrival, so a guess an opening overlaps later is
 * withdrawn with its button.
 */
final class RecapGuess {
    static final String OFFER = "offer", SHADOW = "shadow", DROP = "drop-overlap";
    /** Overlap (seconds) a guess ending at an opening's start may have: the two boundaries differ by 1-2 s. */
    static final double OVERLAP_TOL_S = 2.0;

    private RecapGuess() {
    }

    /**
     * The OP-26c modes that may offer a button: a "Previously on" cue with cross-episode quotes, or framed by the
     * opening. SP-346b (coordinator ruling 12-18): quotes alone ("xep") are log-only like cue-gap: 0 of 2 comparable
     * proposals matched a database recap and 13 of 18 sat on an opening; cue+xep matched 4 of 4.
     */
    static boolean offers(String mode) {
        return "cue+xep".equals(mode) || "cue".equals(mode);
    }

    /** {@code openings}: {start, end} in seconds of the openings the player knows. Never throws. */
    static String verdict(String mode, double start, double end, java.util.List<double[]> openings) {
        if (!offers(mode) || !(end - start >= 1.0) || start < 0.0) return SHADOW;
        if (openings != null) {
            for (double[] o : openings) {
                if (o == null || o.length < 2) continue;
                double overlap = Math.min(end, o[1]) - Math.max(start, o[0]);
                if (overlap > OVERLAP_TOL_S || (overlap > 0.0 && start >= o[0])) return DROP;
            }
        }
        return OFFER;
    }

    /** The end of an offered guess: the start of an opening it runs into (by at most OVERLAP_TOL_S), else its own. */
    static double clampEnd(double start, double end, java.util.List<double[]> openings) {
        double e = end;
        if (openings != null) {
            for (double[] o : openings) {
                if (o != null && o.length >= 2 && o[0] > start && o[0] < e) e = o[0];
            }
        }
        return e;
    }
}

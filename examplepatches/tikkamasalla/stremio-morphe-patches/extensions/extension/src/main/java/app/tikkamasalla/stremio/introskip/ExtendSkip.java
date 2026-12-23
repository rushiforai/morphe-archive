package app.tikkamasalla.stremio.introskip;

import java.util.List;

/**
 * SP-337: an opening that the app already auto-skipped in part, and that is then learned longer (the live theme match
 * finishing the song while the playhead is inside it), is skipped to its new end. Before, the longer range arrived
 * marked "skipped" and only the Skip Intro button showed for the rest of the opening.
 *
 * The rule, all of it: the new range is the same opening as one we auto-skipped (it overlaps or touches that range and
 * ends later than where that skip landed), the playhead is inside it at or after that landing, and the viewer has not
 * seeked backwards since that skip. Pure: IntroSkipBridge keeps the records and asks.
 */
final class ExtendSkip {
    private ExtendSkip() {
    }

    /** Less than this much of the new range left: not worth a seek (the same 3 s skip() uses to mark a segment skipped). */
    static final double MIN_LEFT_S = 3.0;
    /** Float slack for "touches". */
    static final double TOUCH_S = 0.05;

    /** One automatic skip of this media: the window it skipped, where it landed and the uptime ms it was made at. */
    static final class Done {
        final String label;
        final double start, end, land;
        final long at;

        Done(String label, double start, double end, double land, long at) {
            this.label = label;
            this.start = start;
            this.end = end;
            this.land = land;
            this.at = at;
        }
    }

    /** CR-27: a gain below this waits for the names on screen while their scan is still due. */
    static final double SMALL_GAIN_S = 15.0;

    /**
     * CR-27: credits are skipped on once per episode at most (since the viewer last went back). So a small gain (TV 12-22,
     * Cyberpunk: Edgerunners S2E2: the song's last 9.5 s) does not use it up while the names' scan is due and more than
     * twice that is left after it; there the names ran 100 s on. Asked beside {@link #allowed}. Pure.
     */
    static boolean creditsMayExtend(List<Done> done, long lastBackAt, double end, boolean textDue, double leftAfter) {
        int n = 0;
        double furthest = Double.NEGATIVE_INFINITY;
        for (Done d : done) {
            if (!"credits".equals(d.label) || lastBackAt >= d.at) continue;
            n++;
            furthest = Math.max(furthest, Math.max(d.land, d.end));
        }
        return n < 2 && !(textDue && end - furthest < SMALL_GAIN_S && leftAfter > 2 * SMALL_GAIN_S);
    }

    /**
     * May the range [start, end) of {@code label} be auto-skipped from {@code pos} although its key counts as skipped?
     * Openings and recaps only: credits and previews keep SP-116's "inherit, never skip twice".
     * A skip made by this rule is a record too: the range it skipped to is not skipped to again.
     *
     * @param lastBackAt uptime ms of the last backward jump of the playhead (0 = none)
     */
    static boolean allowed(List<Done> done, long lastBackAt, String label, boolean opOrRecap,
                           double start, double end, double pos) {
        if (!opOrRecap || done == null || label == null) return false;
        if (!(pos >= start && pos < end) || !(end - pos >= MIN_LEFT_S)) return false;
        boolean any = false;
        double furthest = Double.NEGATIVE_INFINITY;
        for (Done d : done) {
            if (!label.equals(d.label)) continue;
            if (lastBackAt >= d.at) continue; // the viewer went back after that skip
            if (start > d.end + TOUCH_S || end < d.start - TOUCH_S) continue; // not the same opening
            any = true;
            furthest = Math.max(furthest, Math.max(d.land, d.end)); // an EOF-clamped skip lands short of its window's end
        }
        // The playhead is at or after where the last skip of this opening landed or was meant to (a seek that
        // snapped short of its end is not repeated), and the range ends later than that, by at least MIN_LEFT_S.
        return any && pos >= furthest && end > furthest;
    }
}

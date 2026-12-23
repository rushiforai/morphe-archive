package app.tikkamasalla.stremio.introskip;

/**
 * Pure decision for a segment that becomes known while playback is already inside it.
 *
 * <p>A stored one-ahead result can land minutes after playback ran into its range (the
 * episode was opened by a link and left alone): the arrival hold then latches the gate's
 * "user seek" and the button shows instead of the remainder auto-skipping. A real viewer
 * seek into the segment must keep the button. The difference is continuity: no seek key
 * and no position jump since playback entered the segment means it ran in on its own.
 *
 * <p>The entry moment is estimated from the arrival time at ~1x
 * ({@code knownAt - (pos - start)}); the estimate errs towards the button when the
 * position moved between arrival and the gate poll. Thresholds: MIN_REMAIN_S (5 s)
 * below which playing through beats a seek; no tolerance on seeks/jumps at or after
 * entry (a seek key that caused the landing is simultaneous with it, far after entry).
 */
final class LateArrival {
    /** Remainder below this never auto-skips on late arrival (too little left to jump for). */
    static final double MIN_REMAIN_S = 5.0;

    private LateArrival() {
    }

    /**
     * True when a segment already containing {@code pos} may auto-skip its remainder.
     * Every input is a snapshot taken by the caller: segment bounds and position in
     * seconds; times as uptime ms (0 = never/unknown: no seek key pressed, no jump seen,
     * segment known since before playback, playback start not observed). {@code autoWanted}
     * and {@code buttonOnly} are the gate's own flags, so this can never widen what the
     * normal auto-skip would do; null when false is "keep today's behaviour".
     */
    static boolean shouldAuto(double segStart, double segEnd, double pos,
                              long knownAtMs, long lastSeekKeyAtMs, long lastJumpAtMs,
                              long playbackStartMs, boolean autoWanted, boolean buttonOnly) {
        return shouldAuto(segStart, segEnd, pos, knownAtMs, lastSeekKeyAtMs, lastJumpAtMs, playbackStartMs,
                autoWanted, buttonOnly, 0.0);
    }

    /**
     * SP-137: the same decision when the app itself jumped over part of {@code [segStart, pos]} with its own
     * automatic skips ({@code ownSkippedInsideS} seconds, see {@link #ownSkippedInside}). Those seconds were not
     * played, so playback entered the segment that much LATER than the 1x estimate says. Device, round ZTf: an
     * episode opened at a saved position, the viewer went back to the start (seek at 06:30:45), the live theme
     * path skipped a first piece 7.7 -> 23.6 s (06:30:53) and the whole opening 3.66-89.04 arrived at 06:31:12
     * with the playhead at 41.7 s. The estimate "entered 38 s ago" fell before the viewer's seek, the gate latched
     * "user seek" and a button showed for the remaining 47 s. Playback had entered 22 s ago, after that seek.
     */
    static boolean shouldAuto(double segStart, double segEnd, double pos,
                              long knownAtMs, long lastSeekKeyAtMs, long lastJumpAtMs,
                              long playbackStartMs, boolean autoWanted, boolean buttonOnly,
                              double ownSkippedInsideS) {
        return shouldAuto(segStart, segEnd, pos, knownAtMs, lastSeekKeyAtMs, lastJumpAtMs, playbackStartMs,
                autoWanted, buttonOnly, ownSkippedInsideS, 0L);
    }

    /**
     * SP-346: the same decision, where a seek counts as "the viewer chose to be here" only if this range (or an
     * overlapping one of the same type) was already delivered to the player when the seek happened
     * ({@code firstKnownAtMs}, see {@link #knownSince}; 0 = unknown, today's rule). Device 12-18 22:21, Dexter S2E3:
     * the viewer fast-forwarded 10 -> 85 s at 22:21:47 while no opening was known; the opening 79.8-177.5 arrived
     * at 22:22:26 with the playhead at 119.5 s, the seek fell after the 1x entry estimate and the button showed.
     * A seek or jump made before the range was known no longer blocks: the remainder skips like any late arrival.
     */
    static boolean shouldAuto(double segStart, double segEnd, double pos,
                              long knownAtMs, long lastSeekKeyAtMs, long lastJumpAtMs,
                              long playbackStartMs, boolean autoWanted, boolean buttonOnly,
                              double ownSkippedInsideS, long firstKnownAtMs) {
        if (!autoWanted || buttonOnly) return false;
        if (!(segEnd > segStart) || segStart < 0 || pos != pos) return false;
        if (pos < segStart || pos >= segEnd) return false;
        if (segEnd - pos < MIN_REMAIN_S) return false;
        if (knownAtMs <= 0 || playbackStartMs <= 0 || knownAtMs <= playbackStartMs) return false;
        double own = ownSkippedInsideS == ownSkippedInsideS ? Math.max(0.0, Math.min(ownSkippedInsideS, pos - segStart)) : 0.0;
        long enteredAtMs = knownAtMs - (long) ((pos - segStart - own) * 1000.0);
        long known = firstKnownAtMs > 0L ? firstKnownAtMs : Long.MIN_VALUE;
        if (lastSeekKeyAtMs >= enteredAtMs && lastSeekKeyAtMs >= known) return false;
        if (lastJumpAtMs >= enteredAtMs && lastJumpAtMs >= known) return false;
        return true;
    }

    /** SP-346: first delivery to the player of a range of one type, per media (the bridge clears it). */
    static final class Known {
        final String label;
        double start, end;
        final long atMs;

        Known(String label, double start, double end, long atMs) {
            this.label = label;
            this.start = start;
            this.end = end;
            this.atMs = atMs;
        }
    }

    /**
     * SP-346: earliest uptime ms at which a range of {@code label} overlapping [start, end] was delivered, or 0 when
     * none was. A refined or re-merged window of an opening the viewer already saw offered keeps the first time.
     */
    static long knownSince(java.util.List<Known> book, String label, double start, double end) {
        long at = 0L;
        if (book == null || label == null) return at;
        for (Known k : book) {
            if (label.equals(k.label) && start < k.end && end > k.start && (at == 0L || k.atMs < at)) at = k.atMs;
        }
        return at;
    }

    /** SP-346: records a delivered range (at most 64 per media); an overlapping one keeps its first time. */
    static void noteKnown(java.util.List<Known> book, String label, double start, double end, long nowMs) {
        if (book == null || label == null || !(end > start) || nowMs <= 0L) return;
        for (Known k : book) {
            if (label.equals(k.label) && start < k.end && end > k.start) {
                k.start = Math.min(k.start, start);
                k.end = Math.max(k.end, end);
                return;
            }
        }
        if (book.size() < 64) book.add(new Known(label, start, end, nowMs));
    }

    /**
     * SP-137: seconds of {@code [segStart, pos]} that the app's own automatic skips jumped over, less the seconds
     * those seeks took (nothing played while they loaded). {@code skips} holds
     * {from s, to s, uptime ms, landed 0/1, wait s} per skip. Only skips made AFTER {@code sinceMs} (the viewer's last
     * seek key or position jump) count: a viewer who seeks back into the segment after one of our skips went there on
     * purpose, and that skip must not make the seek look older than playback's entry.
     *
     * <p>Review of SP-137: an over-count here is the unsafe direction (it moves the entry estimate later, past a
     * viewer's deliberate seek into the segment), so (1) only a skip whose landing was confirmed counts
     * ({@link #settleOwnSkip}; a seek that did not land skipped nothing and playback then PLAYED those seconds),
     * (2) the pieces are counted as a union, so a re-armed or repeated skip over the same seconds counts once, and
     * (3) the wait of each counted seek is taken off: the entry estimate is "arrival minus the seconds played", and
     * the seconds a seek spent loading passed on the clock without being played. Never throws.
     */
    static double ownSkippedInside(double segStart, double pos, java.util.List<double[]> skips, long sinceMs) {
        try {
            if (skips == null || !(pos > segStart)) return 0.0;
            int n = 0;
            double wait = 0.0;
            double[] lo = new double[skips.size()], hi = new double[skips.size()];
            for (double[] k : skips) {
                if (k == null || k.length < 5 || !(k[3] > 0.5) || !(k[1] > k[0]) || !(k[2] > sinceMs)) continue;
                double a = Math.max(k[0], segStart), b = Math.min(k[1], pos);
                if (b > a) {
                    lo[n] = a;
                    hi[n] = b;
                    n++;
                    if (k[4] > 0.0) wait += k[4];
                }
            }
            double sum = 0.0, covered = segStart;
            boolean[] used = new boolean[n];
            for (int i = 0; i < n; i++) { // at most 8 rows: take the lowest remaining start each time
                int m = -1;
                for (int j = 0; j < n; j++) if (!used[j] && (m < 0 || lo[j] < lo[m])) m = j;
                used[m] = true;
                double a = Math.max(lo[m], covered);
                if (hi[m] > a) {
                    sum += hi[m] - a;
                    covered = hi[m];
                }
            }
            double eff = Math.min(sum, pos - segStart) - wait;
            return eff > 0.0 ? eff : 0.0;
        } catch (RuntimeException ignored) {
            return 0.0;
        }
    }

    /**
     * SP-137 (review): the landing judgement for the own skip made at {@code skippedAtMs}, called once when the
     * bridge's guard window for that skip ends, {@code elapsedS} seconds after it. {@code pos} is the DECODED
     * playhead, or NaN when the bridge cannot vouch for it (the player is still loading the seek, so the position is
     * only ExoPlayer's masked target; or a seek key followed the skip).
     * <ul>
     * <li>NaN, or more than {@code tolS} short of the target (the bridge's own "did not land" rule, it re-arms), or
     *     further past the target than playback at double speed could have carried it (someone else moved the
     *     playhead): the row is removed, nothing counts.</li>
     * <li>short of the target by less: it landed early (a keyframe); the playhead may have been playing ever since
     *     the skip, at up to double speed, so only the seconds before {@code pos - 2 * elapsedS} count, and the whole
     *     wait counts as not played.</li>
     * <li>at or past the target: it landed; the row counts as recorded, and the part of the wait in which nothing
     *     played ({@code elapsedS} less the seconds played past the target) is kept with it.</li>
     * </ul>
     * A row that is never judged (a reset, a second skip before the judgement) never counts. Never throws.
     */
    static void settleOwnSkip(java.util.List<double[]> skips, long skippedAtMs, double pos, double elapsedS, double tolS) {
        try {
            if (skips == null) return;
            for (int i = skips.size() - 1; i >= 0; i--) {
                double[] k = skips.get(i);
                if (k == null || k.length < 5 || k[2] != (double) skippedAtMs) continue;
                if (k[3] > 0.5) return;
                double el = elapsedS == elapsedS ? Math.max(0.0, elapsedS) : 0.0;
                if (pos != pos || pos < k[1] - tolS || pos > k[1] + 2.0 * el + tolS) {
                    skips.remove(i);
                    return;
                }
                if (pos < k[1]) {
                    double landed = pos - 2.0 * el;
                    if (!(landed > k[0])) {
                        skips.remove(i);
                        return;
                    }
                    k[1] = landed;
                    k[4] = el;
                } else {
                    k[4] = Math.max(0.0, el - (pos - k[1]));
                }
                k[3] = 1.0;
                return;
            }
        } catch (RuntimeException ignored) {
        }
    }

    /** SP-140: what the end of the guard window after a skip found ({@link #guardVerdict}). */
    static final int GUARD_LANDED = 0, GUARD_MISSED = 1, GUARD_VIEWER_SEEK = 2;

    /**
     * SP-140: the bridge waits out a guard window (2.5 s, up to 6 s while the seek loads) after a skip and then looks
     * where the playhead is. More than {@code tolS} short of the target used to mean one thing only: the seek did not
     * land, so the automatic skip was re-armed and fired again. But the polls inside that window return early and
     * never see a viewer's seek, so a viewer who pressed rewind right after an automatic skip (to watch what was
     * skipped) was read the same way and thrown forward again, up to three times.
     * <ul>
     * <li>at or past {@code target - tolS}, or no position: {@link #GUARD_LANDED}, as before;</li>
     * <li>short of it and a seek key at or after the skip: {@link #GUARD_VIEWER_SEEK}: the viewer moved the playhead;
     *     nothing is re-armed and the bridge treats it as the seek landing it is;</li>
     * <li>short of it with no seek key since the skip: {@link #GUARD_MISSED}, re-armed as before.</li>
     * </ul>
     * Never throws.
     */
    static int guardVerdict(double pos, double target, double tolS, long lastSeekKeyAtMs, long skippedAtMs) {
        if (pos != pos || target != target || !(pos < target - tolS)) return GUARD_LANDED;
        return skippedAtMs > 0 && lastSeekKeyAtMs >= skippedAtMs ? GUARD_VIEWER_SEEK : GUARD_MISSED;
    }
}

package app.tikkamasalla.stremio.progress;

/**
 * Standalone checks (no JUnit, no device) for the Compose result values handed to the stock handler:
 * the watched outcome is replayed with the stock rule of each build (2.5.0 duration/position, 2.7.1
 * position/duration, float, > 0.7f) and must equal the extension's own 90% rule.
 */
public final class ComposeResultSelfTest {
    private static int total, fails;

    private static void check(String name, boolean ok) {
        total++;
        if (!ok) { fails++; System.out.println("FAIL " + name); } else System.out.println("PASS " + name);
    }

    /** Stock vh.c() (2.7.1) / nh case 22 (2.5.0) watched decision for a non-completed result. */
    private static boolean stockWatched(long pos, long dur, boolean fixed) {
        float r;
        if (fixed) r = dur > 0 ? (float) pos / (float) dur : 0f;
        else r = pos != 0 ? (float) dur / (float) pos : 0f;
        return r > 0.7f;
    }

    private static boolean ourWatched(long pos, long dur) {
        return dur > 0 && pos > 0 && pos >= (long) (dur * JournalPolicy.WATCHED_RATIO);
    }

    public static void main(String[] a) {
        long dur = 2_640_000L; // 44 min
        for (boolean fixed : new boolean[]{false, true}) {
            boolean anyMismatch = false;
            for (long pos = 1000L; pos <= dur; pos += 1000L) {
                boolean watched = ourWatched(pos, dur);
                long sent = ExternalProgress.Gate.composeDispatchDuration(pos, dur, watched, fixed);
                if (stockWatched(pos, sent, fixed) != watched) {
                    anyMismatch = true;
                    System.out.println("  mismatch fixed=" + fixed + " pos=" + pos + " sent=" + sent);
                    break;
                }
            }
            check("stock watched == 90% rule for every second, fixed=" + fixed, !anyMismatch);
        }
        // 2.7.1 keeps the real duration (Continue Watching bar) up to 69%, position only from 70% to <90%.
        check("fixed 40% -> real duration", ExternalProgress.Gate.composeDispatchDuration(dur * 40 / 100, dur, false, true) == dur);
        check("fixed 69% -> real duration", ExternalProgress.Gate.composeDispatchDuration(dur * 69 / 100, dur, false, true) == dur);
        check("fixed 80% -> 0", ExternalProgress.Gate.composeDispatchDuration(dur * 80 / 100, dur, false, true) == 0L);
        check("fixed 92% watched -> real", ExternalProgress.Gate.composeDispatchDuration(dur * 92 / 100, dur, true, true) == dur);
        check("inverted 40% -> 0 (upstream 2.5.0 behaviour)", ExternalProgress.Gate.composeDispatchDuration(dur * 40 / 100, dur, false, false) == 0L);
        check("no duration -> 0", ExternalProgress.Gate.composeDispatchDuration(5000L, 0L, false, true) == 0L);

        // Resume point: early Back / no position keeps the start; a real position or completion stands.
        check("early-back keeps start", ExternalProgress.Gate.composeKeepStart(false, true, 0L, 1_200_000L) == 1_200_000L);
        check("no position keeps start", ExternalProgress.Gate.composeKeepStart(false, false, 0L, 1_200_000L) == 1_200_000L);
        check("real position stands", ExternalProgress.Gate.composeKeepStart(false, false, 1_500_000L, 1_200_000L) == -1L);
        check("completed stands", ExternalProgress.Gate.composeKeepStart(true, true, 0L, 1_200_000L) == -1L);
        check("no start -> nothing to keep", ExternalProgress.Gate.composeKeepStart(false, true, 0L, 0L) == -1L);
        // The guard itself: Back after 10 s at 0:05 when launched at 20:00 is early-back.
        check("JournalPolicy early-back zeroes (kept by composeKeepStart)",
                JournalPolicy.finish(5000L, dur, false, 1_200_000L, 10_000L).keptStart);
        // Record ownership: only the launch this process made may feed the stock Seek.
        check("record of this launch", ExternalProgress.Gate.recordMatchesLaunch(true, "tt1:1:2", "tt1:1:2"));
        check("record of another video", !ExternalProgress.Gate.recordMatchesLaunch(true, "tt1:1:1", "tt1:1:2"));
        check("no launch in this process", !ExternalProgress.Gate.recordMatchesLaunch(false, "tt1:1:2", "tt1:1:2"));
        check("unknown launch video", !ExternalProgress.Gate.recordMatchesLaunch(true, "", ""));
        check("no record", !ExternalProgress.Gate.recordMatchesLaunch(true, null, "tt1:1:2"));

        System.out.println(fails == 0 ? "ALL PASSED (" + total + ")" : fails + " of " + total + " FAILED");
        if (fails != 0) System.exit(1);
    }
}

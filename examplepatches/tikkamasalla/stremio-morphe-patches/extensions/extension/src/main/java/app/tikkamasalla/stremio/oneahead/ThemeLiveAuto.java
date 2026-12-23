package app.tikkamasalla.stremio.oneahead;

/**
 * SP-28 AUTO-skip end policy for the playing-episode live match ({@link ThemeLive} on the
 * listener's heard audio): once the start locks from the first 10-15 s of song, what end the
 * automatic jump may use. Pure rules, no Android, no IO.
 *
 * <ul>
 * <li>Episodes 2+ (unanimous stored TV-edit length): jump end {@code start + storedLen - 0.25}
 * (never longer), published once matched audio reaches near it or the run drops off; a shorter
 * cut caps at the furthest matched point (min-only).</li>
 * <li>First sighting (no stored length): never the clip's total duration. Auto only up to the
 * furthest matched point, once matched extent reaches {@link #MIN_JUMP_S} and the run dropped
 * off or 30 s of matched song lie beyond a playhead already near the song; at most one
 * follow-up once the real end is confirmed and ≥10 s remains; never a third jump.</li>
 * </ul>
 *
 * Zero story cut: start never early (frame-inward lock edges), end never late (min of matched
 * audio, one hop inward of the last good window).
 */
public final class ThemeLiveAuto {
    private ThemeLiveAuto() {
    }

    /** Min matched-song extent (s) arming any first-sighting jump: never jump on 15-20 s of match. */
    public static final double MIN_JUMP_S = 30.0;
    /** First-sighting banked floor (s): matched song beyond the playhead needed to fire mid-run. */
    public static final double MIN_BANK_S = 30.0;
    /** Follow-up only when this much song (s) remains at the confirmed end. */
    public static final double FOLLOW_MIN_LEFT_S = 10.0;
    /** At most a partial plus one follow-up per opening. */
    public static final int MAX_JUMPS = 2;
    /** E2+ end check (s): matched audio must reach near the stored end (or the run must end). */
    public static final double END_NEAR_S = 3.0;
    /** Min matched-song extent (s) for an early 10-15 s lock mark/partial (~12 s heard = 2 windows). */
    public static final double EARLY_LOCK_MIN_S = 9.9;
    /** Lead window (s) ahead of start within which an early lock places its mark/partial. */
    public static final double EARLY_LOCK_LEAD_S = 12.0;
    /** Min matched audio ahead of playhead (s) so the 2 s trimmed end still leaves > MIN_LEFT_S. */
    public static final double EARLY_LOCK_AHEAD_S = 6.0;
    /** SP-138: this episode's own start may lie at most this far (s) from the remembered one, either way. */
    public static final double MEMORY_START_TOL_S = 3.0;

    /** E2+ conservative jump end: start + unanimous stored TV-edit length − 0.25 s (never longer). */
    public static double storedEnd(double startS, double storedLenS) {
        return startS + storedLenS - ListenerSource.END_CAP_PAD_S;
    }

    /** True when a unanimous stored TV-edit length is available (episodes 2+). */
    public static boolean hasStoredLen(double storedLenS) {
        return storedLenS > 0 && Double.isFinite(storedLenS);
    }

    /** Left-edge safe start (episode clock): 0.85 local trim on o.wins (+2-frame refine margin). */
    /**
     * SP-263: an early skip starts at a window holding at least this share of the run's best window. A window that
     * a louder voice covers for more than HOP_S + TRIM_S scores below it (synthetic +1.6 dB voice: 6 s 0.55, 4 s 0.60
     * against 0.77), a soft intro or a voice below the song does not (0.59-0.73).
     */
    public static final double EDGE_PEAK_REL = 0.75;

    public static double safeStartS(ThemeLive.Out o) { return safeStartS(o, EDGE_PEAK_REL); }

    /** peakRel 0 gives the start before SP-263 (local 0.85 trim only), for the decision log. */
    public static double safeStartS(ThemeLive.Out o, double peakRel) {
        try {
            if (o == null) return Double.NaN;
            double raw = Math.max(o.startS, o.coreStartS) + 2.0 * ThemeCoarse.HOP / ThemeLive.SR;
            if (o.wins == null || o.wins.length == 0) return raw;
            int endGood = -1, lo = 0;
            for (int i = 0; i < o.wins.length; i++) {
                if (o.wins[i] >= ThemeLive.GOOD_ABS) endGood = i; else break;
            }
            if (endGood < 0) return Double.NaN;
            double pk = 0;
            for (int i = 0; i <= endGood; i++) pk = Math.max(pk, o.wins[i]);
            while (lo < endGood) {
                double ref = 0;
                if (endGood - lo >= 3) {
                    double a = o.wins[lo + 1], b = o.wins[lo + 2], c = o.wins[lo + 3];
                    ref = Math.max(Math.min(a, b), Math.min(Math.max(a, b), c));
                } else for (int k = lo; k <= endGood; k++) if (o.wins[k] > ref) ref = o.wins[k];
                if (o.wins[lo] < Math.max(0.85 * ref, Math.min(peakRel * pk, ThemeLive.LOOSE_HI_NCC))) lo++; else break; // SP-263: never below the run's peak share
            }
            return lo == 0 ? raw : Math.max(raw, o.coreStartS + (o.midOff + lo + 1) * OneAheadThemeMatcher.HOP_S);
        } catch (RuntimeException bad) { return Double.NaN; }
    }

    /**
     * Furthest contiguously matched episode-clock second from window 0: end of the last unbroken
     * GOOD window ({@code >= GOOD_ABS}), one hop inward like {@link ThemeLive#block} edges.
     * Stops at the first non-song gap so an early partial never bridges a story scene. Never throws.
     */
    public static double matchedEndS(ThemeLive.Out o) {
        try {
            if (o == null || o.wins == null || o.wins.length == 0) return Double.NaN;
            int endGood = -1;
            for (int i = 0; i < o.wins.length; i++) {
                if (o.wins[i] >= ThemeLive.GOOD_ABS) endGood = i;
                else break; // stop at first non-song gap: never bridge across a story scene
            }
            if (endGood < 0) return Double.NaN;
            // Trim story-contaminated ramp-down edge windows (e.g. 4 s song + 6 s story ~0.38)
            // against the nearest interior song windows (0.85 local reference, like trimLocalEdges).
            while (endGood > 0) {
                double ref;
                if (endGood >= 3) {
                    double x = o.wins[endGood - 3], y = o.wins[endGood - 2], z = o.wins[endGood - 1];
                    ref = Math.max(Math.min(x, y), Math.min(Math.max(x, y), z));
                } else {
                    ref = 0;
                    for (int k = 0; k <= endGood; k++) if (o.wins[k] > ref) ref = o.wins[k];
                }
                if (o.wins[endGood] < 0.85 * ref) endGood--;
                else break;
            }
            double hop = OneAheadThemeMatcher.HOP_S, win = OneAheadThemeMatcher.WIN_S;
            return o.coreStartS + (o.midOff + endGood) * hop + (win - hop);
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    /**
     * True when the match run dropped off: the last scored window is weak while heard audio
     * continues past the furthest matched point (so the weakness is the song ending, not audio
     * not yet heard). Never throws.
     */
    public static boolean dropOffSeen(ThemeLive.Out o) {
        try {
            if (o == null || o.wins == null || o.wins.length == 0) return false;
            if (!(o.lastWin < ThemeLive.GOOD_ABS)) return false;
            double m = matchedEndS(o);
            return Double.isFinite(m) && o.heardS >= m + OneAheadThemeMatcher.HOP_S;
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /**
     * E2+ jump end (episode clock), or NaN when the end is not confirmed yet. Confirmed once
     * matched audio reaches near the stored end (short end check) or the run drops off; a
     * shorter cut caps at the furthest matched point (min-only). Never throws.
     */
    public static double storedJumpEnd(double startS, double storedLenS, double matchedEndS, boolean dropOff) {
        try {
            if (!hasStoredLen(storedLenS)) return Double.NaN;
            if (!(matchedEndS > startS)) return Double.NaN;
            double cap = storedEnd(startS, storedLenS);
            if (!(matchedEndS >= cap - END_NEAR_S || dropOff)) return Double.NaN;
            return Math.min(cap, matchedEndS);
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    /**
     * First-sighting first jump end (episode clock), or NaN for no jump yet. Fires only once
     * matched extent reaches {@link #MIN_JUMP_S} and the run dropped off at the song end, or
     * 30 s of matched song lie beyond a playhead already near the song ({@code leadWindowS},
     * the stage passes {@link ThemeLiveStage#EARLY_PREFIX_LEAD_S}). The target is the furthest
     * matched point — never the clip's total duration. Never throws.
     */
    public static double firstJumpEnd(double startS, double matchedEndS, boolean dropOff,
                                      double playheadS, double leadWindowS) {
        try {
            if (!(matchedEndS > startS) || !(playheadS >= 0)) return Double.NaN;
            if (!(matchedEndS - startS >= MIN_JUMP_S)) return Double.NaN;
            boolean banked = playheadS >= startS - leadWindowS && matchedEndS - playheadS >= MIN_BANK_S;
            if (!(dropOff || banked)) return Double.NaN;
            return matchedEndS;
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    /**
     * Early-lock partial/mark end (episode clock) once 10-15 s of contiguous song matched and
     * the song is still actively matching ({@code !dropOff}, never an already-ended short stub),
     * with the playhead within {@link #EARLY_LOCK_LEAD_S} of the start (or inside the song).
     * Capped to {@link #storedEnd} when a unanimous stored length is present. Never throws.
     */
    public static double earlyLockEnd(double startS, double storedLenS, double matchedEndS,
                                      boolean dropOff, double playheadS) {
        try {
            if (dropOff || !(matchedEndS > startS) || !(playheadS >= 0)) return Double.NaN;
            double end = hasStoredLen(storedLenS)
                    ? Math.min(storedEnd(startS, storedLenS), matchedEndS) : matchedEndS;
            if (!(end - startS >= EARLY_LOCK_MIN_S)) return Double.NaN;
            if (!(playheadS >= startS - EARLY_LOCK_LEAD_S)) return Double.NaN;
            if (!(end - playheadS >= EARLY_LOCK_AHEAD_S)) return Double.NaN;
            return end;
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    /** SP-138: the listener heard the file from (about) its beginning: nothing can lie before what it heard. */
    public static final double MEMORY_FILE_START_S = 1.5;

    /**
     * SP-331: a first-sighting opening went in two jumps: a partial piece as far as the song was matched, then the rest
     * once the listener had heard the song's end, with seconds of the opening resuming in between (TV recorder logs
     * 11-28..12-18: 221 of 223 first-sighting early pieces, median 5.2 s seen between the jumps). The listener hears no
     * faster than the player loads (heard = loaded at the jump; the loader still fills at 3-7x real time), so holding the
     * first jump costs the same seconds as the gap between two jumps, shown at the opening's start instead of in its
     * middle, and the opening goes in one jump. The first jump is held while all of this holds: the song's expected end
     * lies more than {@link #HOLD_MIN_GAIN_S} past the piece; the song still matches clean up to the matcher's newest
     * window (a voice-over, another mix or the song's end jumps at once, as before); the piece ends at least
     * {@link #HOLD_AHEAD_S} past the playhead; and, at the rate the sound is coming in, the song's end plus
     * {@link #HOLD_PAST_END_S} is heard before the playhead is {@link #HOLD_MAX_S} into the opening (before it, if
     * the lock came early: then nothing is seen at all). A rate not measured yet (the first second after a lock or a
     * seek) holds only while the playhead is still before the song. A hold already on is not let go because the piece
     * has grown close to the song's end ({@code holding}): the whole-song verdict is then a round or two away, and a
     * piece that ends 2-4 s short of it would take the follow-up's place (under 4 s more is never a second jump) and
     * leave the opening's last seconds playing. A song whose end was heard ({@code ended}: the drop-off) goes at once.
     * Returns null to hold, else why the piece goes now.
     */
    public static String holdFirstJump(double fromS, double pieceEndS, double songEndS, boolean songAtFrontier, boolean ended,
                                       boolean holding, double edgeS, double ratePerS, double playheadS) {
        if (!(playheadS >= 0) || !(pieceEndS > fromS)) return "no-piece";
        if (ended) return "ended";
        if (!holding && !(songEndS > pieceEndS + HOLD_MIN_GAIN_S)) return "no-gain";
        if (!(songEndS > fromS)) return "no-gain";
        if (!songAtFrontier) return "broken";
        if (playheadS - fromS > HOLD_MAX_S) return "deadline";
        if (pieceEndS - playheadS < HOLD_AHEAD_S) return "near-piece";
        if (!(edgeS >= 0)) return "no-edge";
        double need = songEndS + HOLD_PAST_END_S - edgeS, wait;
        if (!(need > 0)) wait = 0.0;
        else if (Double.isNaN(ratePerS)) return playheadS < fromS ? null : "slow"; // not measured yet: waiting costs nothing before the song
        else if (ratePerS > HOLD_MIN_RATE) wait = need / ratePerS;
        else return "slow";
        return playheadS + wait - fromS <= HOLD_MAX_S ? null : "late";
    }

    /** SP-338: the first jump waits at most this long (ms) for the end probe's answer. */
    public static final long PROBE_MAX_MS = 9_000L;

    /**
     * SP-338: null = the first jump waits for the end probe; else why it does not: a piece already went ("jumped"),
     * or the answer took longer than {@link #PROBE_MAX_MS} ("timeout"). Before the song's start waiting costs nothing.
     */
    public static String probeHold(long waitedMs, double fromS, double playheadS, int jumps) {
        if (jumps > 0) return "jumped";
        if (!(playheadS >= 0) || !Double.isFinite(fromS)) return "no-pos";
        // Bounded by time only. A budget in seconds of the opening (HOLD_MAX_S, as the hold of SP-331 has) let the
        // first jump go just before the answer: scoreboard 12-18 (291 shows, a 28 s read taking 7 s): 22 rows stayed
        // at two jumps with the answer a median 1.0 s late; waiting the whole PROBE_MAX_MS gives 114 shows in one
        // jump against 101, the same mean seconds of opening seen (20.3 s), no story cut.
        if (waitedMs > PROBE_MAX_MS) return "timeout";
        return null;
    }

    /** SP-331: the most of the opening (s from the song's start) shown while the first jump is held. */
    public static final double HOLD_MAX_S = 10.0;
    /** SP-331: a hold is only worth it when the song runs at least this much (s) past the piece. */
    public static final double HOLD_MIN_GAIN_S = 3.0;
    /** SP-331: sound past the song's expected end (one matcher hop) that the whole-song verdict needs. */
    public static final double HOLD_PAST_END_S = OneAheadThemeMatcher.HOP_S;
    /** SP-331: below this rate (s of sound per s) the sound comes in barely faster than it plays: no hold. */
    public static final double HOLD_MIN_RATE = 1.2;
    /** SP-331: the piece must still end at least this far (s) past the playhead, else it goes now. */
    public static final double HOLD_AHEAD_S = 6.0;

    /**
     * SP-138: true when the lock is PROVEN to sit at the song's beginning, which the memory needs because it counts
     * the opening's end from there: the listener heard the file from its start, so no earlier part of the song can
     * have been missed. Heard sound before the lock does not prove it (review of SP-138): heard from 4.5 s inside
     * an opening, a repeated phrase 2 s later looks the same as a start. A file joined later (a saved position, a
     * late bind, a restart after a gap) is judged by what is heard, as before the memory existed.
     * TV round ZTj 10:58: an episode opened at a saved position on a file with several sound
     * tracks; the listener first bound another track, and what it then heard of the right one began about 9 s into
     * the opening. The song's first seconds matched there weakly (a repeated phrase: "LOCATED loc=0.6 at=6.73-106.8
     * ... lag=0.0 conf=0.53"), 6.7 s late. The heard windows soon showed it (a 9-window block, 8.73-29.3); a
     * remembered end counted from that start would have ended 6.4 s after the real opening. Never throws.
     */
    public static boolean startProven(double heardFromS, double songStartS) {
        try {
            if (!Double.isFinite(heardFromS) || !Double.isFinite(songStartS) || heardFromS < 0) return false;
            return heardFromS <= MEMORY_FILE_START_S && songStartS >= heardFromS - 1.0;
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /**
     * SP-138: true when any window scored so far is not song. The heard sound then shows something the remembered
     * episodes cannot know (a drop-off, or a non-song stretch inside the opening: ZTi, Mushi-Shi S1E4 has 8 s of it
     * after 20 s), and what was heard decides: the partial up to the gap and the judged block after it, as before.
     * Never throws.
     */
    public static boolean weakHeard(ThemeLive.Out o) {
        try {
            if (o == null || o.wins == null) return false;
            for (double w : o.wins) if (!(w >= ThemeLive.GOOD_ABS)) return true;
            return false;
        } catch (RuntimeException bad) {
            return true;
        }
    }

    /** SP-266 (review): true when two or more contiguous windows after the first clean run score below {@link #EARLY_CLEAN_MIN}. */
    public static boolean voicedAfterClean(ThemeLive.Out o) {
        try {
            if (o == null || o.wins == null) return false;
            int startClean = -1, endClean = -1;
            for (int lo = 0; lo < o.wins.length; lo++) {
                if (!(o.wins[lo] >= EARLY_CLEAN_MIN)) continue;
                int hi = lo;
                while (hi + 1 < o.wins.length && o.wins[hi + 1] >= EARLY_CLEAN_MIN) hi++;
                if (hi > lo) { startClean = lo; endClean = hi; break; }
            }
            if (endClean < 0) return false;
            double peak = 0;
            for (int i = startClean; i <= endClean; i++) if (o.wins[i] > peak) peak = o.wins[i];
            double floor = carryFloor(o, startClean, endClean); // SP-332: EARLY_CLEAN_MIN, or a song file's own level
            endClean = carryEnd(o.wins, endClean, floor);
            // A voice over the song drops below BOTH that floor and 0.88*cleanPeak (on real 0.83-0.98 openings
            // 0.88*peak >= 0.73 so the ceiling stays 0.72; on low-SNR clean tracks at 0.76, 0.71 noise ripples do not trip).
            double ceil = Math.min(floor, 0.88 * peak);
            int run = 0;
            for (int i = endClean + 1; i < o.wins.length; i++) {
                double w = o.wins[i];
                if (w < ThemeLive.GOOD_ABS) break; // song ended: 1-2 trailing ramp-down windows are not voiced song
                if (w < ceil) {
                    if (++run >= 3) return true; // sustained voiced song (>= 3 contiguous windows)
                } else {
                    if (run >= 2) return true; // >= 2 contiguous voiced windows inside the song before clean resumes
                    run = 0;
                }
            }
            return false;
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /**
     * SP-266: a window at or above this score is clean song. A character's voice over the song (synthetic +1.6 dB)
     * scores 0.46-0.71 with 2-8 s of it in a 10 s window; real openings in the TV logs score 0.83-0.98 on every window.
     */
    public static final double EARLY_CLEAN_MIN = 0.72;

    /**
     * SP-332: a TelevisionTunes song file (clip id {@link #SONG_FILE_ID}, OneAheadSp75 live clips) is not the episode's
     * own mix: it ripples well below EARLY_CLEAN_MIN with no voice in it. Band of Brothers S1E3 on the TV 12-18: 0.66-0.78
     * at the lock, 0.43-0.89 over the whole verified song (server heads: dips to 0.61 under 0.78-0.89). The absolute
     * floor took that ripple for a voice: the early piece stopped at the first dip (11.5-21.4 of a song matched to 137,
     * "sp331 no hold why=broken") and the verified song was cut back to the first clean run (8.1-24.1, stored without a
     * jump), so 97 s of the opening played. For such a clip a clean run, once STARTED by two windows at EARLY_CLEAN_MIN,
     * goes on while the windows hold this share of that start's best window. A voice over the song, or the song going
     * on under the first scene, still drops the run below it (Downton S1E3: 0.30-0.46 under 0.73). Clips cut from the
     * show's own episodes (0.83-0.98 flat on the TV) keep the absolute floor, and so do the SP-266 voice cases.
     */
    public static final double CLEAN_CARRY_REL = 0.70;
    /** SP-332: id prefix of the live matcher's TelevisionTunes song files (OneAheadSp75 liveClipFor / tfcOne). */
    static final String SONG_FILE_ID = "sp309-";

    /** SP-332: the floor that carries on a clean run started by windows lo..hi (all at EARLY_CLEAN_MIN or more). */
    static double carryFloor(ThemeLive.Out o, int lo, int hi) {
        if (o.clipId == null || !o.clipId.startsWith(SONG_FILE_ID)) return EARLY_CLEAN_MIN;
        double pk = 0;
        for (int i = lo; i <= hi; i++) pk = Math.max(pk, o.wins[i]);
        return Math.min(EARLY_CLEAN_MIN, CLEAN_CARRY_REL * pk);
    }

    /** SP-332: the last window of a run ending at hi, carried on while the windows hold {@code floor}. */
    static int carryEnd(double[] w, int hi, double floor) {
        while (hi + 1 < w.length && w[hi + 1] >= floor) hi++;
        return hi;
    }

    /** SP-266: true when any window heard so far is not clean song (below {@link #EARLY_CLEAN_MIN}): the memory never reaches across it. */
    public static boolean voicedHeard(ThemeLive.Out o) {
        try {
            if (o == null || o.wins == null) return false;
            for (double w : o.wins) if (!(w >= EARLY_CLEAN_MIN)) return true;
            return false;
        } catch (RuntimeException bad) {
            return true;
        }
    }

    /**
     * SP-266: the first run of at least two contiguous clean windows as {start, end} on the episode clock, with the
     * edges of {@link #safeStartS} and {@link #matchedEndS}; null when no such run was heard (a voice over all of it).
     * An early skip never reaches outside it: a window with a voice in it neither starts nor carries the skip.
     */
    public static double[] cleanRange(ThemeLive.Out o) {
        try {
            if (o == null || o.wins == null) return null;
            for (int lo = 0; lo < o.wins.length; lo++) {
                if (!(o.wins[lo] >= EARLY_CLEAN_MIN)) continue;
                int hi = lo;
                while (hi + 1 < o.wins.length && o.wins[hi + 1] >= EARLY_CLEAN_MIN) hi++;
                if (hi == lo) continue;
                hi = carryEnd(o.wins, hi, carryFloor(o, lo, hi)); // SP-332
                double hop = OneAheadThemeMatcher.HOP_S, raw = Math.max(o.startS, o.coreStartS) + 2.0 * ThemeCoarse.HOP / ThemeLive.SR;
                double s = (o.midOff == 0 && lo == 0) ? raw
                        : Math.max(raw, o.coreStartS + (o.midOff + lo + (lo == 0 ? 0 : 1)) * hop);
                double e = o.coreStartS + (o.midOff + hi) * hop + (OneAheadThemeMatcher.WIN_S - hop);
                if (e > s) return new double[]{s, e};
                lo = hi;
            }
            return null;
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * SP-138: the whole opening at a confirmed lock, from the season's song-end memory, or null.
     * {@code mem} = {earliest delivered start, earliest delivered end} in seconds after the song's first second, the
     * agreement of at least two OTHER measured episodes ({@link ThemeEndMemory#recall}); both are already trimmed
     * inward. {@code dropOff}: the caller passes "a drop-off or any weak window was heard" ({@link #weakHeard}).
     *
     * <p>Device behind it (rounds ZTg / ZTh, Mushi-Shi S1E2): located 7 s after the first picture with 16 s heard,
     * the whole opening only 9 s later, after the song had been heard to its end.
     *
     * <p>Fires only on the evidence an early lock needs anyway and only when this episode looks like the
     * remembered ones from the song's first second on:
     * <ul>
     * <li>the lock starts at the song's beginning ({@code midOff == 0}) and at least
     *     {@link #EARLY_LOCK_MIN_S} of song are matched without a break;</li>
     * <li>the song has not dropped off in the heard sound (then the heard end decides, as before);</li>
     * <li>this episode's own start lies within {@link #MEMORY_START_TOL_S} of the remembered one, earlier or later;</li>
     * <li>the playhead is inside the song or within {@link #EARLY_LOCK_LEAD_S} of it (further away the full
     *     verify arrives in time by itself).</li>
     * </ul>
     * The end is the remembered end less the pad, never past the song itself, and never past a deposited season
     * length (min-only, like every other end here). The one thing it cannot see: an episode whose opening is cut
     * shorter than in the two remembered ones. Never throws.
     */
    public static double[] memoryRange(double[] mem, double songStartS, double songEndS, int midOff,
                                       double safeStartS, double matchedEndS, boolean dropOff,
                                       double playheadS, double storedLenS) {
        try {
            if (mem == null || mem.length < 2 || !Double.isFinite(mem[0]) || !Double.isFinite(mem[1]) || !(mem[1] > mem[0])) return null;
            if (midOff != 0 || dropOff) return null;
            if (!Double.isFinite(songStartS) || !Double.isFinite(safeStartS) || !(playheadS >= 0)) return null;
            if (!(matchedEndS - safeStartS >= EARLY_LOCK_MIN_S)) return null;
            if (!(playheadS >= safeStartS - EARLY_LOCK_LEAD_S)) return null;
            double memStart = songStartS + mem[0];
            double ownStart = Math.max(0.0, safeStartS) + OneAheadThemeMatcher.TRIM_S;
            // Both sides (review of SP-138): later than remembered = not the same picture; EARLIER than remembered =
            // the remembered episodes did not judge those seconds as song (an interior scene), so their end does not
            // vouch for skipping from here. The delivered start is this episode's own (what the early partial uses).
            if (!(Math.abs(ownStart - memStart) <= MEMORY_START_TOL_S)) return null;
            double start = ownStart;
            double end = songStartS + mem[1] - ListenerSource.END_CAP_PAD_S;
            if (hasStoredLen(storedLenS)) end = Math.min(end, storedEnd(Math.max(0.0, songStartS), storedLenS)); // SP-263b R3
            if (Double.isFinite(songEndS) && end > songEndS) return null;
            if (!(end > matchedEndS)) return null;
            if (!(end - start >= MIN_JUMP_S)) return null;
            return new double[]{start, end};
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * EOF-confirm for an ending song: the listener has heard essentially the whole file
     * ({@code heardS} within one matcher hop of {@code durSec}) and the last scored window
     * is still song, so the song runs to the end of the file. Reuses the matcher hop and the
     * live window fields, never the clip length. Never throws.
     */
    public static boolean eofConfirmed(double heardS, double durSec, double lastWin) {
        try {
            if (!Double.isFinite(heardS) || !Double.isFinite(durSec) || !(durSec > 0)) return false;
            // Live pipeline uncommitable tail: feed MARGIN_S (newest 1 s unread) + matcher
            // HOLD_S (1 s held back) + CHUNK_S (4 s commit quantum) = 6.0 s never commit
            // while the clip does not fully finish before EOF. HOP_S (2.0 s) is unreachable
            // on real episodes (e.g. 1440 s: tailSec 216, 216-2=208 %4==2 stalls at 1436<1438).
            double slack = ThemeLiveFeed.MARGIN_S + ThemeLive.HOLD_S + ThemeLive.CHUNK_S;
            return heardS >= durSec - slack && lastWin >= ThemeLive.GOOD_ABS;
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /**
     * SP-28b ending Jump #1 end (episode clock), or NaN for no jump yet. The 10-15 s
     * {@link #earlyLockEnd} first; once 30 s of song are banked (or the run dropped off)
     * the {@link #firstJumpEnd} up to the furthest matched point. Never the clip's total
     * duration, never past the stored cap when one exists: the min-only bound. Never throws.
     */
    public static double edEarlyEnd(double startS, double storedLenS, double matchedEndS,
                                    boolean dropOff, double playheadS, double leadWindowS) {
        try {
            double e = earlyLockEnd(startS, storedLenS, matchedEndS, dropOff, playheadS);
            if (Double.isFinite(e)) return e;
            double eff = hasStoredLen(storedLenS) && matchedEndS > startS
                    ? Math.min(matchedEndS, storedEnd(startS, storedLenS)) : matchedEndS;
            return firstJumpEnd(startS, eff, dropOff, playheadS, leadWindowS);
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    /**
     * SP-28b ending Jump #2 end (episode clock), or NaN for no follow-up (the rest plays).
     * At most one: only when exactly one jump fired, the matched end grew at least 4 s past
     * the first end, the end is confirmed (song drop-off or EOF-confirm), and at least
     * {@link #FOLLOW_MIN_LEFT_S} of song remains. Never throws.
     */
    public static double edFollowEnd(int jumpsFired, double firstEndS, double matchedEndS,
                                     boolean dropOff, boolean eof, double playheadS) {
        try {
            if (jumpsFired != 1) return Double.NaN;
            if (!(matchedEndS > firstEndS + 4.0)) return Double.NaN;
            if (!(dropOff || eof)) return Double.NaN;
            if (!(matchedEndS - playheadS >= FOLLOW_MIN_LEFT_S)) return Double.NaN;
            return matchedEndS;
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    /**
     * Follow-up jump end after a partial first-sighting jump, or NaN for no follow-up (the rest
     * plays). At most one: only when exactly one jump fired, the real end is confirmed (a new
     * drop-off past the first end), and at least {@link #FOLLOW_MIN_LEFT_S} of song remains.
     * Never throws.
     */
    public static double followUpEnd(int jumpsFired, double firstEndS, double matchedEndS,
                                     boolean dropOff, double playheadS) {
        try {
            if (jumpsFired != 1) return Double.NaN;
            if (!(matchedEndS > firstEndS + 1.0)) return Double.NaN;
            if (!dropOff) return Double.NaN;
            if (!(matchedEndS - playheadS >= FOLLOW_MIN_LEFT_S)) return Double.NaN;
            return matchedEndS;
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }
}

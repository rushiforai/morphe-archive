package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * The look-ahead listener's intro match as a skip source ("listener"): pure rules, no Android, no IO.
 *
 * <p>The listener (liveear/) matches the playing episode against a per-season intro template learned
 * from earlier episodes and deposits the match ({@link DbAudioVerify#noteListener}). The bridge hands it
 * to {@link Memo#decide} on every merge. The match becomes a skip only when every trust rule holds; one
 * rule short and it is a mark (a button, no automatic skip) or nothing. Intro only: never recap, credits
 * or preview.
 *
 * <ul>
 * <li>support: the template behind the match is built from at least {@link #MIN_SUPPORT} episodes with
 * full coverage of its span, or from one such episode plus an intro of another source that overlaps the
 * match by at least {@link #AGREE_FRACTION}, or from one such episode plus stored detector intros of at
 * least {@link #NEIGHBOUR_MIN_EPISODES} other episodes of the season whose lengths agree with the match
 * (see {@link #neighbourAgreements}); a template learned from one partial window (support 0) never
 * creates a skip;</li>
 * <li>confidence at or above {@link #MIN_CONF} (the floor of the matcher's own gates, the only one the
 * offline harness has) and a length within the detector's intro bounds;</li>
 * <li>the match must reach the merge at least {@link #MIN_LEAD_S} before the playhead reaches the start
 * the skip would have; later it is a mark only, for this playback. One exception: a match corroborated
 * by the stored neighbour results while the playhead is already inside the heard span skips the
 * remainder (the bridge seeks from the playhead to the trimmed end, never backwards, never past it),
 * when at least {@link #MIN_LEAD_S} of it remains;</li>
 * <li>priority: below a chapter, a database quorum, a stored detector result and anything else that is
 * not one unconfirmed database; above ONE database range the audio check did not confirm and that lies
 * outside the reach of the database template rules (overlap or a start within
 * {@link EdgeMerge#TEMPLATE_NEAR_S}), which {@link EdgeMerge#dbConditional} owns;</li>
 * <li>safety trims: the skip starts {@link #START_TRIM_S} late and ends {@link #END_TRIM_S} early, the
 * same inward cuts the other on-device sources use (borrowed intro start, detector end without a silence
 * edge); never the reverse.</li>
 * </ul>
 *
 * The decision is remembered per item ({@link Memo}), so it cannot flip while the item plays.
 */
public final class ListenerSource {
    /** Source tag of the segment the merge receives. */
    public static final String SOURCE = "listener";

    /** Episodes with full coverage of the template span needed on their own. */
    public static final int MIN_SUPPORT = 2;
    /** Overlap (of the longer of the two ranges) with another source's intro that stands in for the second episode. */
    public static final double AGREE_FRACTION = 0.80;
    /** Stored neighbour episodes whose detector intro lengths must agree to stand in for the second episode. */
    public static final int NEIGHBOUR_MIN_EPISODES = 2;
    /** Length agreement with a stored neighbour intro (s): positions differ across episodes, lengths do not. */
    public static final double NEIGHBOUR_LEN_TOL_S = 2.0;
    /**
     * Shortest match (and shortest neighbour intro) the neighbour rule accepts (s). The bench failure class
     * is a recurring short cue: with the premiere missing from its references the detector itself stores
     * such a cue (~11.5 s) as the intro of several episodes, so length agreement alone is not evidence
     * under this floor (bench: floor 0 accepts 2 wrong under that store, 25 s accepts none).
     */
    public static final double NEIGHBOUR_MIN_LEN_S = 25.0;
    /** Match confidence floor: the matcher reports 0.55 at its NCC gate and up from there. */
    public static final double MIN_CONF = 0.55;
    /** The match must arrive and be decided at least this long before the playhead reaches the skip start (s). */
    public static final double MIN_LEAD_S = 3.0;
    /** Once the playhead is this close to the start, the decided edges no longer move (s). */
    public static final double LOCK_S = 2.0;
    /** Skip starts this much after the matched start: the borrowed-intro start trim. */
    public static final double START_TRIM_S = OneAheadBorrow.INTRO_START_TRIM_S;
    /** Skip ends this much before the matched end: the detector's cut for an end with no silence edge. */
    public static final double END_TRIM_S = new Detector.Config().noTroughCut;
    /**
     * End safety pad for the stored-length cap (s): the stored TV-edit length and the raw
     * listener start each carry ~0.05-0.3 s of measurement error. The capped end is
     * {@code rawStart + storedThemeLen - END_CAP_PAD_S}, anchored to the RAW start and
     * combined by min() (inner bounds), so it may only pull an over-long end inward.
     */
    public static final double END_CAP_PAD_S = 0.25;
    /** Intro length bounds: the detector's. */
    public static final double INTRO_MIN_S = new Detector.Config().introMin;
    public static final double INTRO_MAX_S = new Detector.Config().introMax;
    /** Credits start trim (borrowed-credits trim), length bounds (20..600 s) and tail position floor. */
    public static final double CREDITS_START_TRIM_S = OneAheadBorrow.CREDITS_START_TRIM_S;
    public static final double CREDITS_MIN_S = new Detector.Config().creditsMin;
    public static final double CREDITS_MAX_S = 600.0;
    public static final double CREDITS_MIN_POS_FRAC = 0.50;
    /** Late auto-skip: heard remainder below this never auto-skips (s). */
    public static final double LATE_MIN_REMAIN_S = 4.0;
    /** Late auto-skip: a live-locked match must sit within this of the median stored neighbour start (s). */
    public static final double EXPECT_POS_TOL_S = 30.0;
    /** Late auto-skip: the live lock must sit at most this far into the template (s). */
    public static final double LOCK_TOFF_MAX_S = 2.0;
    /** Late auto-skip with live-lock data: the playhead at most this far past the match start (s). */
    public static final double LATE_INTRO_PHASE_S = 5.0;

    private ListenerSource() {
    }

    /** What the listener reported, as deposited: file clock seconds of the match, the template's support, the confidence, the lead at arrival. */
    public static final class Offer {
        public final double start, end, conf, lead;
        public final int support;
        /** Heard-audio end (file clock); NaN when unknown (a legacy offer keeps today's behaviour). */
        public final double heardEnd;
        /** Template offset of the lock; NaN when unknown (a legacy offer keeps today's behaviour). */
        public final double templateOff;

        public Offer(double start, double end, int support, double conf, double lead) {
            this(start, end, support, conf, lead, Double.NaN, Double.NaN);
        }

        public Offer(double start, double end, int support, double conf, double lead, double heardEnd,
                     double templateOff) {
            this.start = start;
            this.end = end;
            this.support = support;
            this.conf = conf;
            this.lead = lead;
            this.heardEnd = heardEnd;
            this.templateOff = templateOff;
        }
    }

    /** An intro the merge already holds: a chapter, ONE unchanged database range, or anything else. */
    public static final int EX_CHAPTER = 1, EX_DB_SINGLE = 2, EX_OTHER = 3;

    public static final class Existing {
        public final double start, end;
        public final String source;
        public final int kind;
        /** For EX_DB_SINGLE: the audio check confirmed the range. */
        public final boolean dbConfirmed;

        public Existing(double start, double end, String source, int kind, boolean dbConfirmed) {
            this.start = start;
            this.end = end;
            this.source = source == null ? "" : source;
            this.kind = kind;
            this.dbConfirmed = dbConfirmed;
        }
    }

    /** What the caller knows about the segment list and the item. */
    public interface Env {
        /** True when the app has already auto-skipped the intro with exactly these edges in this item. */
        boolean skipped(double start, double end);

        /** True when an intro with these edges fits: sane and overlapping no other segment (the replaced one aside). */
        boolean placeable(double start, double end, Existing replaced);
    }

    public static final class Ctx {
        public double runtime = -1;
        /** Playhead seconds, negative when unknown. */
        public double pos = -1;
        /** Every real source has answered (the same gate the detector fill waits for). */
        public boolean lookupsDone;
        /** Intro segments the merge holds right now. */
        public final List<Existing> intros = new ArrayList<Existing>();
        /** Every other source's intro range (chapter, database, detector, text...), {start, end}, for agreement. */
        public final List<double[]> others = new ArrayList<double[]>();
        /**
         * Stored detector intro ranges {start, end} of OTHER episodes of the same season (each in its
         * own file clock; only lengths are compared), one entry per distinct episode, for neighbour
         * agreement. Empty when none are stored.
         */
        public final List<double[]> neighbours = new ArrayList<double[]>();
        /**
         * Stored TV-edit theme length (s) of this show: from an earlier episode's stored
         * detector intros. Capped at decision time (see
         * {@link #END_CAP_PAD_S}); {@code <= 0} or NaN = none stored (today's behaviour).
         */
        public double storedThemeLenS = -1;
        public Env env;
    }

    public static final int PENDING = 0, SKIP = 1, MARK = 2, REJECT = 3;

    public static final class Result {
        public final int action;
        /** Why: the rejection reason, or the reason a mark is only a mark; null for a skip. */
        public final String reason;
        /** The edges after the safety trims (skip and mark). */
        public final double start, end;
        /** The unconfirmed database range this skip stands in for (removed from the list), or null. */
        public final Existing replaces;
        /** True on the one call that took the decision (log it once). */
        public final boolean first;
        /** True when a support-1 match passed on stored neighbour agreement (not on a same-episode range). */
        public final boolean viaNeighbours;
        /** SP-51 log line for the late path ({@code sp51 late-listener ...}), null off it. */
        public final String sp51;

        Result(int action, String reason, double start, double end, Existing replaces, boolean first) {
            this(action, reason, start, end, replaces, first, false);
        }

        Result(int action, String reason, double start, double end, Existing replaces, boolean first,
               boolean viaNeighbours) {
            this(action, reason, start, end, replaces, first, viaNeighbours, null);
        }

        Result(int action, String reason, double start, double end, Existing replaces, boolean first,
               boolean viaNeighbours, String sp51) {
            this.action = action;
            this.reason = reason;
            this.start = start;
            this.end = end;
            this.replaces = replaces;
            this.first = first;
            this.viaNeighbours = viaNeighbours;
            this.sp51 = sp51;
        }

        /** skip, mark-only, rejected:reason (or pending:reason). */
        public String word() {
            if (action == SKIP) return "skip";
            if (action == MARK) return "mark-only";
            if (action == REJECT) return "rejected:" + reason;
            return "pending:" + reason;
        }
    }

    /** The one log line per item. */
    public static String logLine(Offer o, Result r) {
        String line = String.format(Locale.US, "live-ear source intro=[%.2f,%.2f) support=%d conf=%.2f lead=%.2f decision=%s",
                o.start, o.end, o.support, o.conf, o.lead, r.word());
        if (r.action == SKIP || r.action == MARK) {
            line += String.format(Locale.US, " edges=[%.2f,%.2f)", r.start, r.end);
            if (r.action == MARK && r.reason != null) line += " why=" + r.reason;
            if (r.replaces != null) {
                line += String.format(Locale.US, " replaces=[%.2f,%.2f)", r.replaces.start, r.replaces.end);
            }
            if (r.viaNeighbours) line += " via=neighbours";
        }
        return line;
    }

    /** The one log line per item for a listener credits decision. */
    public static String logLineCredits(Offer o, Result r) {
        String line = String.format(Locale.US, "live-ear source credits=[%.2f,%.2f) support=%d conf=%.2f lead=%.2f decision=%s", o.start, o.end, o.support, o.conf, o.lead, r.word());
        if (r.action != SKIP && r.action != MARK) return line;
        return line + String.format(Locale.US, " edges=[%.2f,%.2f)", r.start, r.end) + (r.action == MARK && r.reason != null ? " why=" + r.reason : "");
    }

    /** Overlap of two ranges as a fraction of the longer one (0 when disjoint or invalid). */
    public static double agreement(double aStart, double aEnd, double bStart, double bEnd) {
        if (!(aEnd > aStart) || !(bEnd > bStart)) return 0.0;
        double inter = Math.min(aEnd, bEnd) - Math.max(aStart, bStart);
        if (!(inter > 0)) return 0.0;
        return inter / Math.max(aEnd - aStart, bEnd - bStart);
    }

    /**
     * How many stored neighbour intros agree in LENGTH with a match of {@code len} seconds: an intro sits
     * at a different position in each episode (cold opens) but keeps its length, so lengths are compared,
     * never positions. The match and each counted intro must reach {@link #NEIGHBOUR_MIN_LEN_S}; lengths
     * must be within {@link #NEIGHBOUR_LEN_TOL_S}. Entries are one per distinct neighbour episode (the
     * gatherer's contract); malformed entries count for nothing. Never throws.
     */
    public static int neighbourAgreements(double len, List<double[]> neighbours) {
        if (!(len >= NEIGHBOUR_MIN_LEN_S) || neighbours == null) return 0;
        int n = 0;
        for (double[] r : neighbours) {
            if (r == null || r.length < 2) continue;
            double nl = r[1] - r[0];
            if (nl >= NEIGHBOUR_MIN_LEN_S && Math.abs(nl - len) <= NEIGHBOUR_LEN_TOL_S) n++;
        }
        return n;
    }

    /** True when a stored TV-edit theme length is available for the end cap. */
    static boolean hasStoredThemeLen(Ctx c) {
        return c != null && c.storedThemeLenS > 0 && Double.isFinite(c.storedThemeLenS);
    }

    /**
     * Stored TV-edit theme length (s) from earlier episodes: the minimum length of the
     * unanimous cluster of neighbour intros that agree within {@link #NEIGHBOUR_LEN_TOL_S},
     * or -1 when fewer than {@link #NEIGHBOUR_MIN_EPISODES} agree or not all stored valid
     * intros agree. Only lengths are compared (positions differ per episode). The unanimous
     * minimum keeps a shorter recurring edit from being overrun by a longer one. Never throws.
     */
    public static double storedThemeLen(List<double[]> neighbours) {
        try {
            if (neighbours == null) return -1;
            java.util.ArrayList<Double> ls = new java.util.ArrayList<Double>();
            for (double[] r : neighbours) {
                if (r == null || r.length < 2) continue;
                double l = r[1] - r[0];
                if (l >= NEIGHBOUR_MIN_LEN_S && l <= INTRO_MAX_S && Double.isFinite(l)) ls.add(l);
            }
            if (ls.size() < NEIGHBOUR_MIN_EPISODES) return -1;
            java.util.Collections.sort(ls);
            for (int i = 0; i < ls.size(); i++) {
                int j = i;
                while (j + 1 < ls.size() && ls.get(j + 1) - ls.get(i) <= NEIGHBOUR_LEN_TOL_S + 1e-9) j++;
                int n = j - i + 1;
                if (n >= NEIGHBOUR_MIN_EPISODES && n == ls.size()) {
                    return ls.get(i); // conservative min of unanimous season cluster
                }
            }
            return -1;
        } catch (RuntimeException bad) {
            return -1;
        }
    }

    /**
     * Length the neighbour rule judges under the cap: the raw length pulled inward to
     * {@code themeLen - PAD} when a stored length is present (min-only, never stretched).
     */
    static double cappedLen(Offer o, Ctx c) {
        double len = o.end - o.start;
        if (hasStoredThemeLen(c)) {
            double cl = c.storedThemeLenS - END_CAP_PAD_S;
            if (cl < len) len = cl;
        }
        return len;
    }

    /**
     * Final end under the stored-length cap (inner bounds): the listener's trimmed end
     * pulled inward to {@code rawStart + themeLen - PAD} when a stored length is present.
     * Anchored to the RAW start (never the trimmed start) and min-only: a short opening
     * keeps its own end. Never throws.
     */
    static double cappedEnd(Offer o, Ctx c) {
        double e = o.end - END_TRIM_S;
        if (hasStoredThemeLen(c)) {
            double cap = o.start + c.storedThemeLenS - END_CAP_PAD_S;
            if (cap < e) e = cap;
        }
        return e;
    }

    /** The decision for an offer right now, from the trust rules alone (no memory). */
    public static Result evaluate(Offer o, Ctx c) {
        if (o == null || c == null || c.env == null) return new Result(PENDING, "input", 0, 0, null, false);
        if (!c.lookupsDone) return new Result(PENDING, "lookups", 0, 0, null, false);
        if (!(c.pos >= 0)) return new Result(PENDING, "position", 0, 0, null, false);
        double rawEndForGates = hasStoredThemeLen(c) ? Math.min(o.end, o.start + c.storedThemeLenS) : o.end;
        double len = rawEndForGates - o.start;
        if (!(len >= INTRO_MIN_S && len <= INTRO_MAX_S)) return reject("length");
        if (!(o.conf >= MIN_CONF)) return reject("conf");
        boolean viaNeighbours = false;
        if (o.support < MIN_SUPPORT) {
            if (o.support < 1) return reject("support-0");
            double cLen = cappedLen(o, c);
            boolean capAgrees = hasStoredThemeLen(c) && cLen >= NEIGHBOUR_MIN_LEN_S
                    && Math.abs(cLen - c.storedThemeLenS) <= NEIGHBOUR_LEN_TOL_S;
            boolean neighbourOk = neighbourAgreements(cLen, c.neighbours) >= NEIGHBOUR_MIN_EPISODES || capAgrees;
            double best = 0;
            for (double[] r : c.others) best = Math.max(best, agreement(o.start, rawEndForGates, r[0], r[1]));
            if ((neighbourOk && best < AGREE_FRACTION) || capAgrees) {
                viaNeighbours = true;
            } else if (best < AGREE_FRACTION) {
                return reject("support-1-no-agreement");
            }
        }
        double s = o.start + START_TRIM_S, e = cappedEnd(o, c);
        if (!(e > s)) return reject("trimmed-empty");
        Cover cover = cover(o.start, c, rawEndForGates);
        if (cover.rejectWhy != null) return reject(cover.rejectWhy);
        Existing replaces = cover.replaces;
        if (c.pos >= e) return reject("passed");
        if (!c.env.placeable(s, e, replaces)) return reject("overlap");
        boolean arrivedLate = !(o.lead + START_TRIM_S >= MIN_LEAD_S);
        boolean decidedLate = !(s - c.pos >= MIN_LEAD_S);
        if (arrivedLate || decidedLate) {
            // SP-51: one fully-gated late path — every late offer (including the lead-hole
            // pos < start) lands here under the same gates and the heardEnd clamp. A match the
            // corroboration below does not cover stays a mark, as today; a covered one auto-skips
            // its heard remainder (the bridge seeks playhead -> end, never backwards, never past
            // heard audio). The late skip never stands in for another source (replaces == null).
            double cLenForLate = cappedLen(o, c);
            boolean provenLiveWithCap = o.support >= MIN_SUPPORT && hasStoredThemeLen(c)
                    && cLenForLate >= NEIGHBOUR_MIN_LEN_S
                    && Math.abs(cLenForLate - c.storedThemeLenS) <= NEIGHBOUR_LEN_TOL_S;
            String keep = lateKeepReason(o, c, s, e, viaNeighbours, provenLiveWithCap, replaces);
            double le = lateEnd(o, e);
            if (keep == null) {
                return new Result(SKIP, null, s, le, null, true, viaNeighbours,
                        sp51Line(c.pos, s, le, o.heardEnd, true, null));
            }
            return new Result(MARK, arrivedLate ? "late-arrival" : "late-decision", s, e, replaces, true,
                    viaNeighbours, sp51Line(c.pos, s, e, o.heardEnd, false, keep));
        }
        return new Result(SKIP, null, s, e, replaces, true, viaNeighbours);
    }

    /** The priority order against the intros the merge holds: a rejection, or the far single-database range stood in for. */
    static final class Cover {
        String rejectWhy;
        Existing replaces;
    }

    /** The priority order against the merge's intros: the loop {@link #evaluate} always ran; {@link Memo} re-runs it. */
    static Cover cover(double oStart, Ctx c, double rawEndForGates) {
        Cover k = new Cover();
        for (Existing ex : c.intros) {
            if (ex.kind == EX_CHAPTER) { k.rejectWhy = "covered:chapter"; return k; }
            if (ex.kind != EX_DB_SINGLE) { k.rejectWhy = "covered:" + ex.source; return k; }
            // One database range: where the template rules reach it, they decide (EdgeMerge.dbConditional).
            boolean reach = Math.min(rawEndForGates, ex.end) - Math.max(oStart, ex.start) > 0
                    || Math.abs(oStart - ex.start) <= EdgeMerge.TEMPLATE_NEAR_S;
            if (reach) { k.rejectWhy = "covered:db-cond"; return k; }
            if (ex.dbConfirmed) { k.rejectWhy = "covered:db-confirmed"; return k; }
            if (c.env.skipped(ex.start, ex.end)) { k.rejectWhy = "db-skipped"; return k; }
            k.replaces = ex;
        }
        return k;
    }

    /** Late end under the heard clamp: min(matched end, heardEnd - END_TRIM_S), or the matched end without live data. */
    static double lateEnd(Offer o, double e) {
        if (Double.isFinite(o.heardEnd) && o.heardEnd > 0) return Math.min(e, o.heardEnd - END_TRIM_S);
        return e;
    }

    /** Median start of the stored neighbour intros (NaN when none usable). Never throws. */
    static double medianStart(List<double[]> neighbours) {
        try {
            if (neighbours == null) return Double.NaN;
            java.util.ArrayList<Double> starts = new java.util.ArrayList<Double>();
            for (double[] r : neighbours) {
                if (r != null && r.length >= 2 && Double.isFinite(r[0]) && r[1] > r[0]) starts.add(r[0]);
            }
            if (starts.isEmpty()) return Double.NaN;
            java.util.Collections.sort(starts);
            int n = starts.size();
            return n % 2 == 1 ? starts.get(n / 2) : 0.5 * (starts.get(n / 2 - 1) + starts.get(n / 2));
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    /**
     * Why a late offer keeps today's behaviour (a button, never an auto-skip): null when every
     * late gate passes. Corroboration and the empty-neighbour fail-closed hold for every offer;
     * position, projection and intro-phase need live-lock data (a legacy offer without it keeps
     * today's behaviour). Never throws.
     */
    static String lateKeepReason(Offer o, Ctx c, double s, double e, boolean viaNeighbours,
                                 boolean provenLiveWithCap, Existing replaces) {
        if (replaces != null) return "covered";
        if (!(viaNeighbours || provenLiveWithCap)) return "uncorroborated";
        if (c.neighbours.isEmpty()) return "neighbours";
        if (!(c.pos >= o.start)) return "before-start";
        boolean liveLock = Double.isFinite(o.heardEnd) && o.heardEnd > 0 && Double.isFinite(o.templateOff);
        if (liveLock) {
            double med = medianStart(c.neighbours);
            if (!Double.isFinite(med) || Math.abs(o.start - med) > EXPECT_POS_TOL_S) return "position";
        }
        if (!(cappedLen(o, c) >= NEIGHBOUR_MIN_LEN_S)) return "length";
        if (liveLock && !(o.templateOff <= LOCK_TOFF_MAX_S)) return "projected";
        if (liveLock && c.pos - o.start > LATE_INTRO_PHASE_S) return "phase";
        double le = lateEnd(o, e);
        if (!(le > s)) return "empty";
        if (le - c.pos < LATE_MIN_REMAIN_S) return "short";
        return null;
    }

    /** The one SP-51 log line per late decision (seconds only). Never throws. */
    static String sp51Line(double pos, double a, double b, double heardEnd, boolean auto, String why) {
        try {
            return String.format(Locale.US, "sp51 late-listener pos=%.2f span=%.2f-%.2f heardEnd=%.2f action=%s",
                    pos, a, b, heardEnd, auto ? "auto" : "keep:" + why);
        } catch (RuntimeException bad) {
            return "sp51 late-listener action=" + (auto ? "auto" : "keep:" + why);
        }
    }

    /**
     * CR-3 (TV 12-22, Tokyo Revengers S4E10: neighbours 1331.4-1372.3, the listener's ending 1331.4-1420.1 refused as
     * "covered"; 48 s of the song played after the skip): does the offer run on past held detector credits, starting
     * inside them or at their end? Pure.
     */
    public static boolean extendsCredits(double heldStart, double heldEnd, Offer o) {
        return o != null && o.end - END_TRIM_S > heldEnd + EXTEND_MIN_S && o.start <= heldEnd + EXTEND_GAP_S && o.end > heldStart;
    }
    static final double EXTEND_MIN_S = 3.0, EXTEND_GAP_S = 3.0;

    /** Pure trust rules for a live-listener credits offer: full support, tail window, no existing credits. */
    public static Result evaluateCredits(Offer o, Ctx c) {
        if (o == null || c == null || c.env == null) return new Result(PENDING, "input", 0, 0, null, false);
        if (!c.lookupsDone) return new Result(PENDING, "lookups", 0, 0, null, false);
        if (!(c.runtime > 0)) return new Result(PENDING, "runtime", 0, 0, null, false);
        if (!(c.pos >= 0)) return new Result(PENDING, "position", 0, 0, null, false);
        if (!Double.isFinite(o.start) || !Double.isFinite(o.end) || !(o.end > o.start)) return reject("range");
        double len = o.end - o.start;
        if (!(len >= CREDITS_MIN_S && len <= CREDITS_MAX_S)) return reject("length");
        if (!(o.conf >= MIN_CONF)) return reject("conf");
        if (o.support < MIN_SUPPORT) return reject(o.support < 1 ? "support-0" : "support-low");
        double minStart = Math.max(c.runtime * CREDITS_MIN_POS_FRAC, c.runtime - OneAheadPlanner.tailSec(c.runtime));
        if (o.start < minStart || o.start >= c.runtime) return reject("early");
        double s = o.start + CREDITS_START_TRIM_S, e = Math.min(o.end - END_TRIM_S, c.runtime);
        if (!(e > s)) return reject("trimmed-empty");
        for (Existing ex : c.intros) return reject("covered:" + (ex.kind == EX_CHAPTER ? "chapter" : ex.source));
        if (c.pos >= e) return reject("passed");
        if (!c.env.placeable(s, e, null)) return reject("overlap");
        boolean arrivedLate = !(o.lead + CREDITS_START_TRIM_S >= MIN_LEAD_S), decidedLate = !(s - c.pos >= MIN_LEAD_S);
        // CR-2: a late credits match skips the rest by itself (the bridge seeks playhead -> e, never backwards, never past e).
        // The listener offers a match only after it heard and verified the credits to their end, so nothing here is unheard.
        if ((arrivedLate || decidedLate) && e - c.pos < LATE_MIN_REMAIN_S)
            return new Result(MARK, arrivedLate ? "late-arrival" : "late-decision", s, e, null, true);
        return new Result(SKIP, null, s, e, null, true);
    }

    private static Result reject(String why) {
        return new Result(REJECT, why, 0, 0, null, true);
    }

    /**
     * The decision per item, so it cannot flip while the item plays: a rejection stays, a skip stays a
     * skip and a mark stays a mark. The edges follow the match's end extension until the playhead is within
     * {@link #LOCK_S} of the start or the app has skipped the range; they never move after that.
     * Cleared when the media is reset.
     */
    public static final class Memo {
        private static final class Entry {
            int action;
            String reason;
            double rawStart, rawEnd, start, end;
            Existing replaces;
            boolean viaNeighbours;
            /** The recorded decision was the late auto path: re-check the merge's intros on every decide. */
            boolean lateSkip;
        }

        private final HashMap<String, Entry> map = new HashMap<String, Entry>();

        public synchronized void clear() {
            map.clear();
        }

        public synchronized Result decide(String key, Offer o, Ctx c) {
            Entry en = map.get(key);
            if (en == null) {
                Result r = evaluate(o, c);
                if (r.action == PENDING) return r;
                en = new Entry();
                en.action = r.action;
                en.reason = r.reason;
                en.rawStart = o.start;
                en.rawEnd = o.end;
                en.start = r.start;
                en.end = r.end;
                en.replaces = r.replaces;
                en.viaNeighbours = r.viaNeighbours;
                en.lateSkip = r.action == SKIP && r.sp51 != null;
                map.put(key, en);
                return r;
            }
            if (en.action == REJECT) return new Result(REJECT, en.reason, 0, 0, null, false);
            if (en.lateSkip) {
                // A cached late skip only fills a span nothing else will skip: a chapter, a
                // database, a detector or a one-ahead intro that arrived after the lock owns the
                // span now, so the listener yields (no second skip, no override).
                double gated = hasStoredThemeLen(c) ? Math.min(en.rawEnd, en.rawStart + c.storedThemeLenS)
                        : en.rawEnd;
                Cover cover = cover(en.rawStart, c, gated);
                if (cover.rejectWhy != null || cover.replaces != null) return new Result(REJECT, cover.rejectWhy != null ? cover.rejectWhy : "covered:" + cover.replaces.source, 0, 0, null, false);
            }
            boolean locked = c.env.skipped(en.start, en.end) || (c.pos >= 0 && c.pos >= en.start - LOCK_S);
            if (!locked && (o.start != en.rawStart || o.end != en.rawEnd)) {
                double s = o.start + START_TRIM_S, e = cappedEnd(o, c);
                double rawEndForGates = hasStoredThemeLen(c) ? Math.min(o.end, o.start + c.storedThemeLenS) : o.end;
                double len = rawEndForGates - o.start;
                if (len >= INTRO_MIN_S && len <= INTRO_MAX_S && e > s && c.env.placeable(s, e, en.replaces)) {
                    en.rawStart = o.start;
                    en.rawEnd = o.end;
                    en.start = s;
                    en.end = e;
                }
            }
            return new Result(en.action, en.reason, en.start, en.end, en.replaces, false, en.viaNeighbours);
        }

        /** Per-item memo for credits offers; yields immediately if another credits source arrives later. */
        public synchronized Result decideCredits(String key, Offer o, Ctx c) {
            Entry en = map.get(key);
            if (en == null) {
                Result r = evaluateCredits(o, c);
                if (r.action == PENDING) return r;
                en = new Entry(); en.action = r.action; en.reason = r.reason; en.rawStart = o.start; en.rawEnd = o.end; en.start = r.start; en.end = r.end;
                map.put(key, en); return r;
            }
            if (en.action == REJECT) return new Result(REJECT, en.reason, 0, 0, null, false);
            if (c != null && !c.intros.isEmpty()) {
                Existing ex = c.intros.get(0);
                return new Result(REJECT, "covered:" + (ex.kind == EX_CHAPTER ? "chapter" : ex.source), 0, 0, null, false);
            }
            return new Result(en.action, en.reason, en.start, en.end, null, false);
        }
    }

    // ---- stored neighbour intros deposited for the merge (gathered on the listener's worker thread) ----

    private static final int NEIGHBOUR_DEPOSIT_CAP = 8;
    private static final java.util.LinkedHashMap<String, List<double[]>> NEIGHBOUR_DEPOSIT =
            new java.util.LinkedHashMap<>();

    private static String depositKey(String videoId, String stream) {
        return (videoId == null ? "" : videoId) + "\u0001" + (stream == null ? "" : stream);
    }

    /**
     * Deposit the stored detector intro ranges of other episodes of the playing episode's season
     * (one {start, end} per distinct episode, each in its own file clock), for the bridge to hand
     * to {@link #evaluate} as {@link Ctx#neighbours}. Gathered off the merge thread because it reads
     * the stores. A later deposit for the same episode and stream replaces it. Bounded, never throws.
     */
    public static void noteNeighbours(String videoId, String stream, List<double[]> spans) {
        try {
            if (videoId == null || videoId.isEmpty() || spans == null || spans.isEmpty()) return;
            List<double[]> copy = new ArrayList<double[]>();
            for (double[] r : spans) {
                if (r != null && r.length >= 2 && r[1] > r[0]) copy.add(new double[]{r[0], r[1]});
            }
            if (copy.isEmpty()) return;
            synchronized (NEIGHBOUR_DEPOSIT) {
                String k = depositKey(videoId, stream);
                NEIGHBOUR_DEPOSIT.remove(k);
                NEIGHBOUR_DEPOSIT.put(k, copy);
                while (NEIGHBOUR_DEPOSIT.size() > NEIGHBOUR_DEPOSIT_CAP) {
                    NEIGHBOUR_DEPOSIT.remove(NEIGHBOUR_DEPOSIT.keySet().iterator().next());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    /** The deposited neighbour intros of one stream of an episode (copies), empty when none. Never throws. */
    public static List<double[]> neighboursFor(String videoId, String stream) {
        try {
            synchronized (NEIGHBOUR_DEPOSIT) {
                List<double[]> got = NEIGHBOUR_DEPOSIT.get(depositKey(videoId, stream));
                if (got == null) return new ArrayList<double[]>();
                List<double[]> out = new ArrayList<double[]>();
                for (double[] r : got) out.add(new double[]{r[0], r[1]});
                return out;
            }
        } catch (RuntimeException bad) {
            return new ArrayList<double[]>();
        }
    }

    /**
     * Drop an episode's neighbour deposits of every stream other than {@code keepStream}
     * (null = none kept), mirroring the listener deposit's clearing on a target change. Never throws.
     */
    public static void clearNeighbours(String videoId, String keepStream) {
        try {
            if (videoId == null) return;
            String prefix = videoId + "\u0001";
            String keep = keepStream == null ? null : depositKey(videoId, keepStream);
            synchronized (NEIGHBOUR_DEPOSIT) {
                java.util.Iterator<String> it = NEIGHBOUR_DEPOSIT.keySet().iterator();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.startsWith(prefix) && !k.equals(keep)) it.remove();
                }
            }
        } catch (RuntimeException ignored) {
        }
    }
}

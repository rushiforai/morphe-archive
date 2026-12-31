package app.tikkamasalla.stremio.oneahead;

import java.util.Locale;

/**
 * Edge-merge: when an online-database range and a Fingerprint Lookahead (on-TV detector)
 * range overlap for the same segment type, the skip uses the detector's start and end.
 *
 * <p>Rules, per segment type: a file-chapters or own-times winner is never touched (callers
 * only pass online-database winners here); a database range with no detector range is
 * unchanged; a detector range with no database range is unchanged (lowest-source fill
 * elsewhere); both present with overlap of at least 50 percent of the shorter range take
 * the detector edges ("edge-merge"); both present with less overlap keep the database
 * range ("edge-conflict"). Never a union: only one side's edges are ever used.
 *
 * <p>Detector-first (intro/credits only, while Fingerprint Lookahead is on): when a detector
 * result for this file was loaded, a same-type strict-detector range that overlaps the
 * database range by at least half of the shorter one wins ("detector-first", the normal
 * agreeing case). Below that, the two disagree: the winner is picked by evidence already
 * available at merge time, in order: (a) two database families agree with the range
 * (each edge within 5 s) - keep the database range ("db-quorum"); (b) the detector range
 * came from 3+ references with a silence edge - keep the detector range
 * ("strong-detector"); (c) otherwise keep the database range ("default"). With no
 * same-type detector range the database range is kept exactly as if no detector existed
 * (an empty detector never deletes). See {@link #detectorFirst}.
 *
 * <p>Pure Java (no Android), shared by the Stremio bridge and the Vimu path.
 */
public final class EdgeMerge {
    private EdgeMerge() {
    }

    /** Overlap counts when it covers at least this fraction of the shorter range. */
    public static final double MIN_OVERLAP_FRAC = 0.50;

    /** Log word when the detector edges replace the database range. */
    public static final String MERGED = "edge-merge";
    /** Log word when both ranges exist but overlap too little: the database range stands. */
    public static final String CONFLICT = "edge-conflict";
    /** Log word when the detector-first rule replaces a database range with the detector edges. */
    public static final String DETECTOR_FIRST = "detector-first";
    /** Log word when the detector-first rule keeps the database range because the detector is empty. */
    public static final String DETECTOR_FIRST_KEEP = "detector-first keep-db";
    /**
     * Prefix of the detector-first disagreement line: {@code
     * "detector-first disagree <type> det=[s,e) db=[s,e) keep=<db|detector> why=<reason>"}.
     * Reasons: db-quorum, strong-detector, default.
     */
    public static final String DISAGREE = "detector-first disagree";
    /** Per-edge agreement tolerance for the database quorum: two database families whose
     * edges both land within this of the range agree with it. */
    public static final double DB_QUORUM_EDGE_S = 5.0;
    /** Detector references needed for the strong-detector branch (with a silence edge). */
    public static final int STRONG_DET_REFS = 3;
    /** Log word when a kept online-database opening is demoted to a button because the app's
     * own detection contradicts it inside the heard head window (SP-279). */
    public static final String DB_CONTRADICT_BUTTON = "db-contradict button";

    /**
     * True for an online-database source: AniSkip, TheIntroDB, IntroDB.app, SkipDB
     * (any case, any suffix such as inner-bounds or snap markers). Chapters, Own times,
     * One-ahead, borrowed, inferred and synthetic sources are not databases.
     */
    public static boolean isOnlineDatabase(String source) {
        if (source == null) return false;
        String s = source.toLowerCase(Locale.US);
        return s.startsWith("aniskip") || s.startsWith("introdb") || s.startsWith("skipdb");
    }

    /**
     * True for an on-TV detector range: the Fingerprint Lookahead result, including the
     * theme-song backup produced by the same job. Borrowed chapters (donor-file chapters
     * verified by the audio proof) are not detector ranges and keep today's behaviour. The identical-opening
     * prefix range is a fill of last resort, never a detector: it cannot move a real source's edges.
     */
    public static boolean isDetector(String source) {
        return source != null && source.startsWith(OneAheadResult.SOURCE) && !PrefixMatcher.SOURCE.equals(source);
    }

    /**
     * Strict detector for the detector-first rule: exactly {@link OneAheadResult#SOURCE}.
     * The theme-song backup ("One-ahead themes") and any suffixed source do not count:
     * only a real Fingerprint Lookahead range satisfies rules 1 and 2.
     */
    public static boolean isDetectorExact(String source) {
        return OneAheadResult.SOURCE.equals(source);
    }

    /**
     * Normalizes Stremio labels ("OP", "recap", "credits", "preview"), Vimu names
     * ("Intro", "Credits", "Preview", "Recap", "OP") and detector labels ("OP",
     * "credits") to "intro", "recap", "credits" or "preview". Anything else
     * (post_credits markers, chapter names, null) maps to null and never matches.
     */
    public static String kind(String label) {
        if (label == null) return null;
        String l = label.trim().toLowerCase(Locale.US);
        if ("op".equals(l) || "intro".equals(l)) return "intro";
        if ("recap".equals(l)) return "recap";
        if ("credits".equals(l)) return "credits";
        if ("preview".equals(l)) return "preview";
        return null;
    }

    /** True when the overlap of two bounded ranges covers at least half of the shorter one. */
    public static boolean overlapsEnough(double aStart, double aEnd, double bStart, double bEnd) {
        if (!Double.isFinite(aStart) || !Double.isFinite(aEnd)
                || !Double.isFinite(bStart) || !Double.isFinite(bEnd)) return false;
        if (!(aEnd > aStart) || !(bEnd > bStart)) return false;
        double overlap = Math.min(aEnd, bEnd) - Math.max(aStart, bStart);
        if (!(overlap > 0)) return false;
        double shorter = Math.min(aEnd - aStart, bEnd - bStart);
        return overlap >= MIN_OVERLAP_FRAC * shorter;
    }

    /**
     * Decides one online-database winner against one detector range of the same episode.
     * Returns {@link #MERGED} (use the detector start and end), {@link #CONFLICT} (keep
     * the winner, both exist but overlap too little), or null (nothing to do: winner is
     * not an online database, no detector range of this type, or either range invalid).
     */
    public static String decide(String winnerLabel, String winnerSource, double winnerStart, double winnerEnd,
                                String detLabel, String detSource, double detStart, double detEnd) {
        if (!isOnlineDatabase(winnerSource) || !isDetector(detSource)) return null;
        String winnerKind = kind(winnerLabel);
        if (winnerKind == null || !winnerKind.equals(kind(detLabel))) return null;
        if (!Double.isFinite(winnerStart) || !Double.isFinite(winnerEnd)
                || !Double.isFinite(detStart) || !Double.isFinite(detEnd)) return null;
        if (!(winnerEnd > winnerStart) || !(detEnd > detStart)) return null;
        return overlapsEnough(winnerStart, winnerEnd, detStart, detEnd) ? MERGED : CONFLICT;
    }

    /**
     * True when another database family agrees with the winner on the range: some
     * same-type online-database range (raw, any source but the winner's own family -
     * copies of one feed never quorum) has both edges within {@link #DB_QUORUM_EDGE_S}.
     * Each entry is {start, end, family}; families are the caller's familyOf() values.
     * Pure: no Android, no IO.
     */
    public static boolean dbQuorum(int winnerFamily, double winnerStart, double winnerEnd,
                                   java.util.List<double[]> ranges) {
        if (ranges == null) return false;
        for (double[] r : ranges) {
            if (r == null || r.length < 3) continue;
            if ((int) r[2] == winnerFamily) continue;
            if (Math.abs(r[0] - winnerStart) <= DB_QUORUM_EDGE_S
                    && Math.abs(r[1] - winnerEnd) <= DB_QUORUM_EDGE_S) return true;
        }
        return false;
    }

    /** True when the detector-first word uses the detector edges (agree or strong-detector). */
    public static boolean keepsDetector(String word) {
        if (DETECTOR_FIRST.equals(word)) return true;
        return word != null && word.startsWith(DISAGREE) && word.contains("keep=detector");
    }

    /**
     * Detector-first decision for intro/credits online-database winners. Pure: no Android, no IO.
     * HAS_RESULT means a detector result for this exact file was loaded (a finished run,
     * including an empty one). Rules: a same-type strict-detector range overlapping the
     * database range by at least half of the shorter range wins (the agreeing case);
     * below that the two disagree and evidence already available at merge time decides, in
     * order: (a) dbQuorum - keep the database range; (b) the detector range came from at
     * least {@link #STRONG_DET_REFS} references with a silence edge - keep the detector
     * range; (c) otherwise keep the database range. HAS_RESULT with no same-type strict
     * detector range keeps the database range (an empty detector never deletes); no result,
     * a non-database winner, or a recap/preview winner leaves the database untouched. The
     * theme backup never counts (exact match only).
     *
     * @param hasResult true when the detector finished for this file (even with zero ranges)
     * @param detLabel/detSource/detStart/detEnd the same-type detector candidate, or nulls when none
     * @param dbQuorum true when two database families agree with the range (each edge within 5 s)
     * @param detRefs how many references agreed on the detector range (0 when unknown)
     * @param detStartTrough true when the detector start had a silence edge
     * @return {@link #DETECTOR_FIRST} (use the detector edges), {@link #DETECTOR_FIRST_KEEP}
     *         (keep the database range: the detector is empty), a {@link #DISAGREE} line
     *         (keep=db or keep=detector with the reason), or null (keep the database range,
     *         no detector-first log).
     */
    public static String detectorFirst(String winnerLabel, String winnerSource, double winnerStart, double winnerEnd,
                                       String detLabel, String detSource, double detStart, double detEnd,
                                       boolean hasResult, boolean dbQuorum, int detRefs,
                                       boolean detStartTrough) {
        return detectorFirst(winnerLabel, winnerSource, winnerStart, winnerEnd,
                detLabel, detSource, detStart, detEnd, hasResult, dbQuorum, detRefs,
                detStartTrough, false);
    }

    public static String detectorFirst(String winnerLabel, String winnerSource, double winnerStart, double winnerEnd,
                                       String detLabel, String detSource, double detStart, double detEnd,
                                       boolean hasResult, boolean dbQuorum, int detRefs,
                                       boolean detStartTrough, boolean detProvisional) {
        if (!hasResult) return null;
        if (!isOnlineDatabase(winnerSource)) return null;
        String winnerKind = kind(winnerLabel);
        if (!"intro".equals(winnerKind) && !"credits".equals(winnerKind)) return null;
        if (!Double.isFinite(winnerStart) || !Double.isFinite(winnerEnd)) return null;
        if (!(winnerEnd > winnerStart)) return null;
        boolean detPresent = detLabel != null && isDetectorExact(detSource)
                && winnerKind.equals(kind(detLabel))
                && Double.isFinite(detStart) && Double.isFinite(detEnd) && (detEnd > detStart);
        if (!detPresent) return DETECTOR_FIRST_KEEP;
        double detLen = detEnd - detStart;
        double winLen = winnerEnd - winnerStart;
        boolean provisionalPartial = detProvisional && !detStartTrough && "intro".equals(winnerKind)
                && detLen < winLen * 0.68 && (winLen - detLen) >= 20.0;
        if (overlapsEnough(winnerStart, winnerEnd, detStart, detEnd)) {
            if (provisionalPartial) {
                return disagree(winnerKind, detStart, detEnd, winnerStart, winnerEnd, "db",
                        "provisional-partial");
            }
            return DETECTOR_FIRST;
        }
        if (dbQuorum) return disagree(winnerKind, detStart, detEnd, winnerStart, winnerEnd, "db",
                "db-quorum");
        if (detProvisional && !detStartTrough && "intro".equals(winnerKind)
                && winnerSource != null && winnerSource.contains("snapped to chapters")) {
            return disagree(winnerKind, detStart, detEnd, winnerStart, winnerEnd, "db",
                    "provisional-vs-chapter-db");
        }
        if (detRefs >= STRONG_DET_REFS && detStartTrough) return disagree(winnerKind, detStart,
                detEnd, winnerStart, winnerEnd, "detector", "strong-detector");
        return disagree(winnerKind, detStart, detEnd, winnerStart, winnerEnd, "db", "default");
    }

    private static String disagree(String type, double detStart, double detEnd, double dbStart,
                                   double dbEnd, String keep, String why) {
        return String.format(java.util.Locale.US, "%s %s det=[%.3f,%.3f) db=[%.3f,%.3f) keep=%s why=%s",
                DISAGREE, type, detStart, detEnd, dbStart, dbEnd, keep, why);
    }

    /**
     * Detector-first decision for intro/credits online-database winners. Pure: no Android, no IO.
     * HAS_RESULT means a detector result for this exact file was loaded (a finished run,
     * including an empty one). Rules: a same-type strict-detector range overlapping the
     * database range by at least half of the shorter range wins (the agreeing case); below
     * that the two disagree and, with no evidence passed, the database range is kept
     * ({@code keep=db why=default}). HAS_RESULT with no same-type strict-detector range
     * keeps the database range (an empty detector never deletes); no result, a
     * non-database winner, or a recap/preview winner leaves the database untouched. The
     * theme backup never counts (exact match only). Prefer the overload with quorum and
     * detector evidence; this one passes none.
     *
     * @param hasResult true when the detector finished for this file (even with zero ranges)
     * @param detLabel/detSource/detStart/detEnd the same-type detector candidate, or nulls when none
     * @return {@link #DETECTOR_FIRST} (use the detector edges), {@link #DETECTOR_FIRST_KEEP}
     *         (keep the database range: the detector is empty), a {@link #DISAGREE} keep-db
     *         line, or null (keep the database range, no detector-first log).
     */
    public static String detectorFirst(String winnerLabel, String winnerSource, double winnerStart, double winnerEnd,
                                       String detLabel, String detSource, double detStart, double detEnd,
                                       boolean hasResult) {
        return detectorFirst(winnerLabel, winnerSource, winnerStart, winnerEnd,
                detLabel, detSource, detStart, detEnd, hasResult, false, 0, false);
    }

    /**
     * Minimum head-window end (seconds) the detector is known to have heard when it produced
     * an opening ending at {@code detEndSec}: at least the default first head read for
     * {@code runtimeSec} ({@link OneAheadPlanner#firstHeadSec}) and at least {@code detEndSec}
     * itself. Returns 0 when neither is valid. Pure.
     */
    public static double heardHeadEnd(double runtimeSec, double detEndSec) {
        double det = Double.isFinite(detEndSec) && detEndSec > 0 ? detEndSec : 0.0;
        if (Double.isFinite(runtimeSec) && runtimeSec > 0) {
            return Math.max(OneAheadPlanner.firstHeadSec(runtimeSec), det);
        }
        return det;
    }

    /**
     * SP-279: demote, never refuse. True when a kept online-database opening should be
     * offered as a button (never an automatic skip) because the app's own detection has a
     * decided (non-provisional) opening elsewhere ({@code !overlapsEnough}) and heard the
     * database range ({@code winnerEnd <= heardHeadEnd(runtimeSec, detEnd)}) with no match.
     *
     * <p>Applies only to online-database "intro" winners contradicted by a decided detector
     * intro ({@link #isDetector}, non-provisional). Chapters, own times, credits, recap,
     * preview, empty detector, agreeing ranges, provisional ranges, and database ranges
     * past the detector's heard head window all return false. Pure: no Android, no IO.
     */
    public static boolean demotesContradictedDbIntro(String winnerLabel, String winnerSource,
                                                     double winnerStart, double winnerEnd,
                                                     String detLabel, String detSource,
                                                     double detStart, double detEnd,
                                                     boolean detProvisional, double runtimeSec) {
        if (detProvisional) return false;
        if (!isOnlineDatabase(winnerSource) || !isDetector(detSource)) return false;
        if (!"intro".equals(kind(winnerLabel)) || !"intro".equals(kind(detLabel))) return false;
        if (!Double.isFinite(winnerStart) || !Double.isFinite(winnerEnd)
                || !Double.isFinite(detStart) || !Double.isFinite(detEnd)) return false;
        if (!(winnerEnd > winnerStart) || !(detEnd > detStart)) return false;
        if (overlapsEnough(winnerStart, winnerEnd, detStart, detEnd)) return false;
        double heard = heardHeadEnd(runtimeSec, detEnd);
        return heard > 0 && winnerEnd <= heard + 1e-6;
    }

    // ---- conditional single-database intro (audio verdict) ---------------------------

    /** Log word while no audio has decided the range: behaviour unchanged. */
    public static final String COND_NO_AUDIO = "db-cond no-audio";
    /** Log word when the stated range passed the audio rule. */
    public static final String COND_CONFIRMED = "db-cond confirmed";
    /** Log word when the audio rejects the range everywhere: no skip, no mark. */
    public static final String COND_REJECTED = "db-cond rejected";
    /** Log word when the verdict arrived after the playhead passed the range start: unchanged. */
    public static final String COND_LATE = "db-cond late";
    /** Log prefix when the audio found the range at another place: "db-cond shifted by=&lt;s&gt;". */
    public static final String COND_SHIFTED = "db-cond shifted by=";
    /** Log word when the season template agrees with the database range: identity beats the statistics. */
    public static final String COND_TEMPLATE_CONFIRMED = "db-cond confirmed template";
    /** Log prefix when the template range replaces the database range (full line is built by the decision). */
    public static final String COND_TEMPLATE_REPLACE = "db-cond template-replace";
    /** Template and database ranges agree when both edges are this close (s); beyond it the template wins. */
    public static final double TEMPLATE_AGREE_S = 3.0;
    /** A template range shorter than this is not used (s). */
    static final double TEMPLATE_MIN_LEN_S = 10.0;
    /** A template replaces a database range only when the two overlap or their starts are this close (s). */
    public static final double TEMPLATE_NEAR_S = 30.0;
    /** Log word when a template replacement was refused (placement) and the audio verdict decided. */
    public static final String COND_TEMPLATE_REFUSED = "db-cond template-refused";
    /** Keep the range as it is. */
    public static final int COND_KEEP = 0;
    /** Use the shifted edges. */
    public static final int COND_SHIFT = 1;
    /** Drop the range (no skip, no mark). */
    public static final int COND_DROP = 2;

    /**
     * True when an intro range is backed by ONE online database only: an online-database
     * source that no merge touched (no quorum merge, snap to chapters, detector edges),
     * with no other database family agreeing and an untouched raw database entry behind it.
     * Quorum, chapter-backed and detector-backed ranges are never conditional. Pure.
     */
    public static boolean singleDbIntro(String label, String source, boolean quorum,
                                        boolean rawDatabaseEntry) {
        if (!"intro".equals(kind(label)) || !isOnlineDatabase(source)) return false;
        if (quorum || !rawDatabaseEntry) return false;
        String l = source.toLowerCase(Locale.US);
        return !(l.contains("+") || l.contains("inner-bounds") || l.contains("snapped")
                || l.contains("detector") || l.contains("chapter"));
    }

    /** What to do with one single-database intro: action, the edges to use, and the log word (or null). */
    public static final class CondAction {
        public final int action;
        public final double start, end;
        public final String log;

        CondAction(int action, double start, double end, String log) {
            this.action = action;
            this.start = start;
            this.end = end;
            this.log = log;
        }
    }

    /**
     * Applies the audio verdict to one single-database intro range. {@code verdict} null
     * means no audio has decided it yet (unchanged, {@link #COND_NO_AUDIO}); {@code late}
     * means the verdict arrived after the playhead passed the range start (unchanged,
     * {@link #COND_LATE}). A shifted range must keep its length, stay inside
     * [0, runtime] when the runtime is known, and stay within the search distance;
     * anything else is dropped (when in doubt, no skip). Pure: no Android, no IO.
     */
    public static CondAction dbConditional(DbAudioVerify.Cond verdict, double start, double end,
                                           double runtime, boolean late) {
        if (verdict == null) return new CondAction(COND_KEEP, start, end, COND_NO_AUDIO);
        if (late) return new CondAction(COND_KEEP, start, end, COND_LATE);
        if (verdict.state == DbAudioVerify.Cond.CONFIRMED) {
            return new CondAction(COND_KEEP, start, end, COND_CONFIRMED);
        }
        if (verdict.state == DbAudioVerify.Cond.SHIFTED) {
            double len = end - start;
            boolean ok = Double.isFinite(verdict.start) && Double.isFinite(verdict.end)
                    && verdict.start >= 0.0
                    && Math.abs((verdict.end - verdict.start) - len) <= 1e-6
                    && Math.abs(verdict.shift) <= DbAudioVerify.SHIFT_SEARCH_SEC + 1e-6
                    && Math.abs((verdict.start - start) - verdict.shift) <= 1e-6
                    && !(Double.isFinite(runtime) && runtime > 0 && verdict.end > runtime);
            if (ok) {
                return new CondAction(COND_SHIFT, verdict.start, verdict.end,
                        String.format(Locale.US, "%s%.1f", COND_SHIFTED, verdict.shift));
            }
        }
        return new CondAction(COND_DROP, start, end, COND_REJECTED);
    }

    /**
     * Like {@link #dbConditional(DbAudioVerify.Cond, double, double, double, boolean)} with the
     * season-template match range of this episode ({@code template} = {start, end} or null).
     * The template carries the content identity of the season's theme, so it outranks the audio
     * statistics: it confirms a range within {@link #TEMPLATE_AGREE_S} of it on both edges, and replaces
     * a range that disagrees by more than that with exactly its own range (never wider than the
     * template, inside [0, runtime]). A template that is unusable (bad numbers, outside the file, under
     * 10 s) is ignored. A replacement happens only while it can still help and cannot move a skip
     * across the episode: not when {@code late} is set, not once the playhead is within 2 s of the
     * EARLIER of the two range starts ({@code playhead} negative = unknown), and only when the two
     * ranges overlap or their starts are within {@link #TEMPLATE_NEAR_S}; a template farther away
     * leaves the range to the audio verdict. Pure: no Android, no IO.
     */
    public static CondAction dbConditional(DbAudioVerify.Cond verdict, double[] template, double start,
                                           double end, double runtime, boolean late, double playhead) {
        if (template == null || template.length < 2) return dbConditional(verdict, start, end, runtime, late);
        double ts = template[0], te = template[1];
        boolean usable = Double.isFinite(ts) && Double.isFinite(te) && ts >= 0.0 && te - ts >= TEMPLATE_MIN_LEN_S
                && !(Double.isFinite(runtime) && runtime > 0 && te > runtime + 1e-6);
        if (!usable) return dbConditional(verdict, start, end, runtime, late);
        if (Math.abs(ts - start) <= TEMPLATE_AGREE_S && Math.abs(te - end) <= TEMPLATE_AGREE_S) {
            return new CondAction(COND_KEEP, start, end, COND_TEMPLATE_CONFIRMED);
        }
        if (late) return new CondAction(COND_KEEP, start, end, COND_LATE);
        if (playhead >= 0 && playhead >= Math.min(ts, start) - 2.0) {
            return new CondAction(COND_KEEP, start, end, COND_LATE);
        }
        boolean near = (ts < end && te > start) || Math.abs(ts - start) <= TEMPLATE_NEAR_S;
        if (!near) return dbConditional(verdict, start, end, runtime, late);
        return new CondAction(COND_SHIFT, ts, te, String.format(Locale.US, "%s db=[%.1f,%.1f) tpl=[%.1f,%.1f)",
                COND_TEMPLATE_REPLACE, start, end, ts, te));
    }

    // ---- credits-text start merge (reviewer section B) ----------------------------

    /**
     * Starts agree when they are this close: the audio edge wins (measured better aligned).
     */
    public static final double CREDITS_AGREE_S = 10.0;
    /** CR-3: most seconds from the audio range's end to the text start (10 s of black or logo, and the 4 s the guard trims off the first names). */
    public static final double CREDITS_JOIN_S = 14.0;
    /**
     * CR-28: how far names seen on screen may lengthen a range that ends at {@code rangeEnd}: to {@code namesEnd}, the last
     * moment they were OBSERVED (never the guard's end, which is the file's end when no long scene was found), if the
     * range reaches {@code namesFrom} (CreditsGuard.namesRun: at most {@link #CREDITS_JOIN_S} before the names, no scene
     * between). NaN = not at all. Pure.
     */
    public static double observedEnd(double rangeEnd, double namesFrom, double namesEnd) {
        return rangeEnd >= namesFrom && namesEnd > rangeEnd ? namesEnd : Double.NaN;
    }

    /**
     * CR-27: where the credits of a verified ending song end when the names on screen run on: {@link #observedEnd}, if the names
     * begin inside the song or at most {@link #CREDITS_JOIN_S} after it. NaN = the song stands as it is. Pure.
     */
    public static double songRunsOn(double songStart, double songEnd, double textStart, double textEnd) {
        return textStart >= songStart && textStart - songEnd <= CREDITS_JOIN_S && textEnd > songEnd + 1.0 ? textEnd : Double.NaN;
    }

    /** Log word when both ranges agree: the audio edge wins. */
    public static final String CREDITS_AGREE = "credits agree";
    /** Log word when both ranges disagree: see the rule below. */
    public static final String CREDITS_DISAGREE = "credits disagree";

    /**
     * True for the text-scan source: the stored text result beside the audio detector result.
     * A text range is detector-grade (it merges like a detector range below) but never deletes.
     */
    public static boolean isText(String source) {
        return OneAheadResult.TEXT.equals(source);
    }

    /** One merged CREDITS START: the start and end the skip mark takes, plus the log word. */
    public static final class CreditsStart {
        /** Merged start seconds. */
        public final double start;
        /** Merged end seconds (the existing end rule: audio end, else end of file). */
        public final double end;
        /** Log word (agree/disagree line) or null when the merge stays silent. */
        public final String log;

        CreditsStart(double start, double end, String log) {
            this.start = start;
            this.end = end;
            this.log = log;
        }
    }

    /**
     * Text rules strong enough to pull an earlier start off weak audio: the anchored
     * T3/R6 rules plus the rolling-run rules (bright rolls R6 cannot see). Pure.
     */
    public static boolean isStrongTextRule(String rule) {
        return "T3".equals(rule) || "R6".equals(rule)
                || "TAILRUN".equals(rule) || "MIDROLL".equals(rule) || "LEXRUN".equals(rule);
    }

    /**
     * Merge rule for the CREDITS START only (reviewer section B). Pure: no Android, no IO.
     * Chapters still outrank everything (callers merge after chapters won). Invalid sides
     * count as absent; a text-only merge needs a finite positive duration for the end-of-file
     * end, otherwise there is nothing to build. Text never deletes.
     *
     * <ul>
     * <li>within 10 s: audio edge (unchanged);</li>
     * <li>text later than audio by more than 10 s: text start (music pre-laps the scene);</li>
     * <li>text earlier than audio by more than 10 s: text start when the text rule is strong
     * (T3, R6, TAILRUN, MIDROLL or LEXRUN) AND (audio came from fewer than 3 references OR
     * audio start has no silence edge); otherwise audio start;</li>
     * <li>text-only: start from text; end is end of file, capped at a valid
     * guard text end (past the start, at least 1 s short of end-of-file);</li>
     * </ul>
     *
     * <p>CR-3 (TV, Dexter: Resurrection S2E4: neighbours 3597.7-3614.9, names on screen to 3643.6; 9 s were skipped):
     * where both agree on the start, or the names begin at most {@link #CREDITS_JOIN_S} after the audio range ends (a
     * song, then the roll: Cyberpunk: Edgerunners S2E2, 1465.4-1553.3 and 1565.0-1653.1), the end is the last moment
     * names were seen ({@link #observedEnd}, CR-28), when that is later.
     *
     * <p>Stinger-safe end ({@code textEnd}): the guard's credits end. Whenever it is finite,
     * past the chosen start, and at least 1 s short of the merged end, it replaces that end,
     * so an audio match running to end-of-file never swallows a mid- or post-credits story
     * scene the guard already cut. It also replaces a missing end (unknown duration) when
     * it is past the chosen start. A finite text end at or before the chosen start while the
     * merged end runs on, or no usable end at all, means disagreement: null, never a blessed
     * audio range the text side just overrode. NaN (as passed by the 9-arg overload) keeps
     * today's end.
     *
     * @param audioRefs how many references agreed on the audio start (0 when unknown)
     * @param audioStartTrough true when the audio start had a silence edge
     * @param textRule the text rule that fired ("T3"/"R6"/"TAILRUN"/"MIDROLL"/"LEXRUN"/"none")
     * @param textEnd the guard's credits end, or NaN when unknown
     * @param namesFrom a range ending here or later may be lengthened to {@code namesEnd}, the end of the names seen on the frames; NaN = not known: text lengthens nothing
     * @return the merged start/end plus log word, or null when neither side exists.
     */
    public static CreditsStart mergeCreditsStart(double audioStart, double audioEnd, boolean hasAudio,
                                                 int audioRefs, boolean audioStartTrough,
                                                 double textStart, boolean hasText, String textRule,
                                                 double textEnd, double namesFrom, double namesEnd, double durationSec) {
        boolean a = hasAudio && Double.isFinite(audioStart) && Double.isFinite(audioEnd)
                && audioStart >= 0 && audioEnd > audioStart;
        boolean t = hasText && Double.isFinite(textStart) && textStart >= 0;
        // A text end only counts when it is a real bounded span: finite and past the
        // text start. An unset or invalid end (Java default 0.0, -1.0) counts as absent.
        double te = (t && Double.isFinite(textEnd) && textEnd > textStart) ? textEnd : Double.NaN;
        double dur = Double.isFinite(durationSec) && durationSec > 0 ? durationSec : Double.NaN;
        if (!a && !t) return null;
        if (a && !t) return new CreditsStart(audioStart, audioEnd, null);
        if (!a) {
            if (Double.isNaN(dur)) return null;
            double onlyEnd = dur;
            if (Double.isFinite(te) && te < onlyEnd - 1.0) {
                onlyEnd = te;
            }
            return new CreditsStart(textStart, onlyEnd, null);
        }
        double diff = Math.abs(audioStart - textStart);
        boolean strongText = isStrongTextRule(textRule);
        double chosen;
        String src;
        String log;
        double seen = Double.isFinite(te) ? observedEnd(audioEnd, namesFrom, Math.min(namesEnd, te)) : Double.NaN; // CR-28
        boolean joined = textStart > audioEnd && textStart - audioEnd <= CREDITS_JOIN_S; // CR-3
        if (joined && !(seen > textStart)) return new CreditsStart(audioStart, audioEnd, null); // CR-28: the names were not seen running on: the range stands
        if (joined) {
            chosen = audioStart;
            src = "audio+text";
            log = String.format(java.util.Locale.US, "credits joined audio=%.3f-%.3f text=%.3f-%.3f", audioStart, audioEnd, textStart, seen);
        } else if (diff <= CREDITS_AGREE_S) {
            chosen = (audioStart >= textStart - 2.0 || audioStartTrough)
                    ? audioStart : Math.max(audioStart, textStart - 2.0);
            src = "audio+text";
            log = CREDITS_AGREE;
        } else if (textStart > audioStart + CREDITS_AGREE_S) {
            chosen = textStart;
            src = "text_clamp:" + textRule;
            log = String.format(java.util.Locale.US,
                    "%s audio=%.3f text=%.3f use=%.3f", CREDITS_DISAGREE, audioStart, textStart, chosen);
        } else {
            boolean audioLateSubseg = (audioStart - textStart >= 20.0)
                    && (audioEnd >= durationSec - 15.0);
            if (strongText && (audioRefs <= 1 || !audioStartTrough || audioLateSubseg)) {
                chosen = textStart;
                src = "text_win:" + textRule;
            } else {
                chosen = audioStart;
                src = "audio";
            }
            log = String.format(java.util.Locale.US,
                    "%s audio=%.3f text=%.3f use=%.3f", CREDITS_DISAGREE, audioStart, textStart, chosen);
        }
        chosen = clamp(chosen, durationSec);
        double durOrNaN = Double.isFinite(durationSec) && durationSec > 0 ? durationSec : Double.NaN;
        double end = audioEnd > chosen ? audioEnd : durOrNaN;
        if (Double.isFinite(te) && te <= chosen) return null;
        if (Double.isFinite(te) && chosen > textStart && te - chosen < 5.0) return null;
        if (Double.isFinite(te) && te > chosen
                && (!Double.isFinite(end) || te < end - 1.0)) {
            end = te;
        }
        if ((joined || CREDITS_AGREE.equals(log)) && seen > end + 1.0) end = seen; // CR-3 (false when not known)
        // No usable end (unknown duration, pre-lap audio): report no agreement rather than
        // fall back to an audio range the text side just overrode.
        if (Double.isNaN(end) || !(end > chosen)) return null;
        if (CREDITS_AGREE.equals(log)) {
            return new CreditsStart(chosen, end, log);
        }
        return new CreditsStart(chosen, end, log + " src=" + src);
    }

    /** The same without a record of where names were seen: the text lengthens nothing (CR-28). */
    public static CreditsStart mergeCreditsStart(double audioStart, double audioEnd, boolean hasAudio,
                                                 int audioRefs, boolean audioStartTrough,
                                                 double textStart, boolean hasText, String textRule,
                                                 double textEnd, double durationSec) {
        return mergeCreditsStart(audioStart, audioEnd, hasAudio, audioRefs, audioStartTrough, textStart, hasText, textRule,
                textEnd, Double.NaN, Double.NaN, durationSec);
    }

    /**
     * Same as {@link #mergeCreditsStart(double, double, boolean, int, boolean, double,
     * boolean, String, double, double)} with an unknown text end: today's end (audio end,
     * else end of file). Existing callers keep byte-identical behaviour.
     */
    public static CreditsStart mergeCreditsStart(double audioStart, double audioEnd, boolean hasAudio,
                                                 int audioRefs, boolean audioStartTrough,
                                                 double textStart, boolean hasText, String textRule,
                                                 double durationSec) {
        return mergeCreditsStart(audioStart, audioEnd, hasAudio, audioRefs, audioStartTrough,
                textStart, hasText, textRule, Double.NaN, durationSec);
    }

    static double clamp(double v, double dur) {
        if (!Double.isFinite(v)) return v;
        if (v < 0) return 0;
        if (Double.isFinite(dur) && dur > 0 && v > dur) return dur;
        return v;
    }
}

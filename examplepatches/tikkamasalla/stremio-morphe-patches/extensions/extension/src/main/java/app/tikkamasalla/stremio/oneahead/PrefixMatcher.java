package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Intro that starts at the very beginning of the episode: the opening of the playing file is the same recording as the
 * opening of two neighbouring episodes of the same season, up to the intro's end. Pure logic on the 4 kHz head
 * {@link Track}s of {@link EpisodeFeatures} (first {@link #ANALYSE_S} s only); no Android calls, no fetching.
 *
 * Per neighbour: lag from the first 15 s (+-2 s), then 1 s windows (hop 0.25 s) of normalised correlation at that lag.
 * The first non-silent window must match (0.95); the run goes on while windows stay at 0.8 or more, and its end is
 * refined with 0.1 s windows. Over both neighbours: the run starts within 3 s of 0:00, lasts 20 s or more, and the two
 * ends agree within 1.5 s. The result ends 1 s inside the shorter run. One usable neighbour gives a mark only.
 */
public final class PrefixMatcher {
    /** Source tag for the merge. */
    public static final String TAG = "prefix";
    /** Source label of a stored result; starts with the one-ahead source so every one-ahead reader accepts it. */
    public static final String SOURCE = OneAheadResult.SOURCE + " " + TAG;
    /** The merge places this source last: only when no other source fired, in the slot of the borrowed candidate. */
    public static final boolean LOW_PRIORITY = true, ONLY_IF_NO_OTHER_SOURCE = true;

    public static final double ANALYSE_S = 120.0, EARLY_ANALYSE_MAX_S = 240.0;
    public static final double EDGE_MARGIN_S = OneAheadPlanner.HEAD_END_MARGIN_SEC;
    public static final double MAX_START_S = 3.0, MIN_RUN_S = 20.0, AGREE_S = 1.5, TRIM_S = 1.0;
    public static final int NEIGHBOURS = 2;
    static final double SHORT_PREMIERE_MAX_S = 65.0, RECAP_PAUSE_SHARE_MIN = 0.35, RECAP_PAUSES_PER_MIN = 15.0, RECAP_CENV_MED_MAX = 0.35;
    /** SP-77fC3 Blocker 3b: later-intro floor is Detector.Config.introMin (10 s), not 15/12 s. */
    static final double LATER_MIN_S = new Detector.Config().introMin;
    /** SP-77fC3 Blocker 3c: shared openings shorter than this wait for 240 s growth before publishing. */
    static final double SHORT_OPENING_WAIT_S = 45.0;

    static final double LAG_WINDOW_S = 15.0, LAG_MAX_S = 2.0, LAG_MIN_NCC = 0.2;
    /** Fractional lag: a peak offset below this (samples) is left alone; the neighbour is shifted by the offset otherwise. */
    static final double FRAC_MIN = 0.15;
    /** Half length of the windowed-sinc shift filter (samples). */
    static final int SHIFT_HALF = 12;
    static final double WIN_S = 1.0, HOP_S = 0.25, MATCH_NCC = 0.95, DIVERGE_NCC = 0.8;
    static final double FINE_WIN_S = 0.1, FINE_HOP_S = 0.02, FINE_NCC = 0.9;
    /** Mean power below this (rms 1e-3, about -60 dBFS) in both files: the window is silent. */
    static final double SILENT_POWER = 1e-6;
    /** Samples per accumulation chunk (10 ms); every window and hop above is a whole number of chunks. */
    static final int CH = 40;

    public static final int NONE = 0, MARK = 1, SKIP = 2;

    private PrefixMatcher() {
    }

    /** The identical opening of one file pair, in the first file's clock. */
    public static final class Run {
        public final boolean found;
        /** First non-silent identical window, and where the identical run stops (refined). */
        public final double t0, end;
        /** Second file's clock = first file's clock minus lag. */
        public final double lagS, lagNcc;
        /** The run reached the end of the analysed audio without diverging. */
        public final boolean open;
        public final String note;

        Run(boolean found, double t0, double end, double lagS, double lagNcc, boolean open, String note) {
            this.found = found;
            this.t0 = t0;
            this.end = end;
            this.lagS = lagS;
            this.lagNcc = lagNcc;
            this.open = open;
            this.note = note;
        }

        public double len() {
            return found ? end - t0 : 0.0;
        }

        /** Starts within 3 s, closed, 20 s or more. */
        public boolean emits() {
            return found && !open && t0 <= MAX_START_S && len() >= MIN_RUN_S;
        }
    }

    public static final class Result {
        /** NONE, MARK (button only) or SKIP (may auto-skip). */
        public final int kind;
        /** Skip range in the target's file clock, end already trimmed. 0, 0 for NONE. */
        public final double start, end;
        /** Neighbours that passed the identity and language rules, and how many of the first two showed the run. */
        public final int usable, supporters;
        /** Run length (shorter of the two) and the difference between the two ends; 0 when not measured. */
        public final double runLen, endSpread;
        public final String reason;

        Result(int kind, double start, double end, int usable, int supporters, double runLen, double endSpread, String reason) {
            this.kind = kind;
            this.start = start;
            this.end = end;
            this.usable = usable;
            this.supporters = supporters;
            this.runLen = runLen;
            this.endSpread = endSpread;
            this.reason = reason;
        }

        public boolean autoSkip() {
            return kind == SKIP;
        }

        @Override
        public String toString() {
            return TAG + (kind == SKIP ? " skip " : kind == MARK ? " mark " : " none ") + start + "-" + end
                    + " usable=" + usable + " supporters=" + supporters + " " + reason;
        }
    }

    private static Result none(int usable, int supporters, String why) {
        return new Result(NONE, 0, 0, usable, supporters, 0, 0, why);
    }

    /**
     * The rule. neighbours are ordered nearest episode first; only the first two that pass the same-file and language
     * rules are looked at. Never throws on short or missing windows: returns NONE.
     */
    public static Result decide(EpisodeFeatures target, List<EpisodeFeatures> neighbours) {
        if (target == null || target.head == null || target.head.offset != 0.0) return none(0, 0, "no head window at 0:00");
        String targetNorm = TrackChooser.normalize(target.language);
        List<EpisodeFeatures> use = new ArrayList<>();
        for (EpisodeFeatures r : neighbours) {
            if (use.size() == NEIGHBOURS) break;
            if (r == null || r.head == null || r.head.offset != 0.0) continue;
            if (r.sameFileAs(target) || sameFileInList(use, r)) continue;
            String rn = TrackChooser.normalize(r.language);
            if (!targetNorm.isEmpty() && !rn.isEmpty() && !targetNorm.equals(rn)) continue;
            use.add(r);
        }
        if (use.isEmpty()) return none(0, 0, "no usable neighbour");
        List<Run> runs = new ArrayList<>();
        for (EpisodeFeatures r : use) runs.add(pairRun(target.head, r.head));
        int sup = 0;
        for (Run r : runs) if (r.emits()) sup++;
        double avail = Math.min(target.head.end(), target.fileEnd());
        if (use.size() == 1) {
            Run a = runs.get(0);
            if (!a.emits()) return none(1, 0, "one neighbour: " + why(a));
            return build(MARK, a.t0, a.end, avail, 1, 1, a.len(), 0, "one neighbour: mark only");
        }
        Run a = runs.get(0), b = runs.get(1);
        if (sup < 2) return none(2, sup, sup == 0 ? "no identical opening: " + why(a) : "only one neighbour shows the run: " + why(a.emits() ? b : a));
        double spread = Math.abs(a.end - b.end);
        if (spread > AGREE_S) return none(2, 2, "neighbours disagree on the end by " + Math.round(spread * 100) / 100.0 + " s");
        return build(SKIP, Math.max(a.t0, b.t0), Math.min(a.end, b.end), avail, 2, 2, Math.min(a.len(), b.len()), spread, "two neighbours agree");
    }

    /** True when r is the same file as one already in the list (one neighbour counted twice is not two neighbours). */
    static boolean sameFileInList(List<EpisodeFeatures> list, EpisodeFeatures r) {
        for (EpisodeFeatures u : list) if (r.sameFileAs(u)) return true;
        return false;
    }

    private static String why(Run r) {
        if (!r.found) return r.note;
        if (r.open) return "run not closed inside the analysed audio";
        if (r.t0 > MAX_START_S) return "run starts at " + Math.round(r.t0 * 100) / 100.0 + " s";
        return "run only " + Math.round(r.len() * 100) / 100.0 + " s";
    }

    private static Result build(int kind, double t0, double runEnd, double avail, int usable, int sup, double len, double spread, String why) {
        double end = Math.min(runEnd, avail) - TRIM_S;
        if (end <= t0) return none(usable, sup, "nothing left after the trim");
        return new Result(kind, t0, end, usable, sup, len, spread, why);
    }

    /** SP-77f verdict of an early heads-phase identical-opening check. */
    public static final class EarlyDecision {
        public enum Action { PUBLISH, WAIT, REFUSE }
        public final Action action;
        public final double start, end;
        public final boolean hasSpan;
        public final int usable, supporters;
        public final String reason;
        EarlyDecision(Action action, double start, double end, boolean hasSpan, int usable, int supporters, String reason) {
            this.action = action; this.start = start; this.end = end; this.hasSpan = hasSpan;
            this.usable = usable; this.supporters = supporters; this.reason = reason == null ? "" : reason;
        }
        static EarlyDecision publish(double s, double e, int u, int sup) { return new EarlyDecision(Action.PUBLISH, s, e, true, u, sup, ""); }
        static EarlyDecision waitNone(int u, int sup) { return new EarlyDecision(Action.WAIT, 0, 0, false, u, sup, ""); }
        static EarlyDecision waitSpan(double s, double e, int u, int sup) { return new EarlyDecision(Action.WAIT, s, e, true, u, sup, ""); }
        static EarlyDecision refuse(int u, int sup, String why) { return new EarlyDecision(Action.REFUSE, 0, 0, false, u, sup, why); }
        static EarlyDecision refuseSpan(double s, double e, int u, int sup, String why) { return new EarlyDecision(Action.REFUSE, s, e, true, u, sup, why); }
        public boolean publish() { return action == Action.PUBLISH; }
        public Detector.Segment toSegment() {
            Detector.Segment seg = new Detector.Segment();
            seg.type = "intro"; seg.start = start; seg.end = end; seg.refCount = supporters; seg.confidence = 0.85;
            seg.gates.addAll(Arrays.asList("prefix", "refs", "not_clipped", "tight"));
            return seg;
        }
        public String logLine(String videoId, int refsInHand, long elapsedMs) {
            String vid = videoId == null || videoId.isEmpty() ? "-" : videoId;
            String sp = hasSpan ? String.format(Locale.US, "%.1f-%.1f", start, end) : "none";
            String dec = action == Action.PUBLISH ? "publish" : action == Action.WAIT ? "wait" : "refuse:" + (reason.isEmpty() ? "rejected" : reason);
            return String.format(Locale.US, "sp77f prefix vid=%s refs=%d span=%s at=%.1f decision=%s", vid, refsInHand, sp, Math.max(0L, elapsedMs) / 1000.0, dec);
        }
    }

    public static EarlyDecision decideEarly(EpisodeFeatures target, List<EpisodeFeatures> refs,
                                            boolean canGrowHeads, boolean moreRefsPossible, boolean pinnedReady) {
        return decideEarly(target, refs, Double.POSITIVE_INFINITY, canGrowHeads, moreRefsPossible, pinnedReady, null);
    }

    /** SP-77f: heads-phase identical-opening check (>=2 agreeing refs, clear read edge, story/recap guards; never buttons). */
    public static EarlyDecision decideEarly(EpisodeFeatures target, List<EpisodeFeatures> refs, double prefixEdgeSec,
                                            boolean canGrowHeads, boolean moreRefsPossible, boolean pinnedReady, Detector.Result detRes) {
        if (detRes != null && OneAheadRunner.introOf(detRes) != null) return EarlyDecision.refuse(0, 0, "detector-intro");
        if (target == null || target.head == null || target.head.offset != 0.0) return EarlyDecision.refuse(0, 0, "no-target-head");
        double tHeadEnd = target.head.end(), tFileEnd = target.fileEnd(), avail = Math.min(tHeadEnd, tFileEnd);
        boolean tAtEof = target.eof || (tFileEnd > 0 && tHeadEnd >= tFileEnd - 0.5);
        if (tHeadEnd < ANALYSE_S - 0.5 && !tAtEof) return canGrowHeads ? EarlyDecision.waitNone(0, 0) : EarlyDecision.refuse(0, 0, "short-target");
        if (avail < MIN_RUN_S + TRIM_S) return EarlyDecision.refuse(0, 0, "short-target");
        String targetNorm = TrackChooser.normalize(target.language);
        List<EpisodeFeatures> usable = new ArrayList<>();
        if (refs != null) for (EpisodeFeatures r : refs) {
            if (r == null || r.head == null || r.head.offset != 0.0) continue;
            if (r.sameFileAs(target) || sameFileInList(usable, r) || sameEpId(target.id, r.id) || sameEpIdInList(usable, r.id)
                    || ((r.eof || r.head.end() >= EARLY_ANALYSE_MAX_S - 0.5) && droppedAsDupAudio(detRes, r.id))) continue;
            String rn = TrackChooser.normalize(r.language);
            if (!targetNorm.isEmpty() && !rn.isEmpty() && !targetNorm.equals(rn)) continue;
            usable.add(r);
        }
        final int[] te = Detector.epOrder(target.id);
        usable.sort((x, y) -> Long.compare(epDistance(te, Detector.epOrder(x.id)), epDistance(te, Detector.epOrder(y.id))));
        int uCount = usable.size();
        if (uCount == 0) return moreRefsPossible ? EarlyDecision.waitNone(0, 0) : EarlyDecision.refuse(0, 0, "no-usable-ref");
        Run[] runs = new Run[uCount];
        double[] readEdges = new double[uCount];
        double tReadEdge = tAtEof ? Double.POSITIVE_INFINITY : tHeadEnd;
        for (int i = 0; i < uCount; i++) {
            EpisodeFeatures u = usable.get(i);
            runs[i] = pairRun(target.head, u.head, EARLY_ANALYSE_MAX_S);
            boolean uAtEof = u.eof || (u.fileEnd() > 0 && u.head.end() >= u.fileEnd() - 0.5);
            readEdges[i] = Math.min(prefixEdgeSec, Math.min(tReadEdge, uAtEof ? Double.POSITIVE_INFINITY : u.head.end() + (runs[i].found ? runs[i].lagS : 0.0)));
        }
        if (uCount == 1) {
            Run r0 = runs[0];
            if (r0.found && r0.t0 <= MAX_START_S && r0.len() >= MIN_RUN_S) {
                double pEnd = Math.max(r0.t0 + 0.1, Math.min(r0.end, avail) - TRIM_S);
                return (moreRefsPossible || (touchesEdge(r0, avail, readEdges[0]) && canGrowHeads))
                        ? EarlyDecision.waitSpan(r0.t0, pEnd, 1, 1) : EarlyDecision.refuseSpan(r0.t0, pEnd, 1, 1, "one-ref");
            }
            if (usable.get(0).head.end() < ANALYSE_S - 0.5 && canGrowHeads) return EarlyDecision.waitNone(1, 0);
            return moreRefsPossible ? EarlyDecision.waitNone(1, 0) : EarlyDecision.refuse(1, 0, "no-match");
        }
        for (int i = 0; i < uCount; i++) {
            Run ri = runs[i];
            if (!ri.found || ri.t0 > MAX_START_S || ri.len() < MIN_RUN_S) continue;
            for (int j = i + 1; j < uCount; j++) {
                Run rj = runs[j];
                if (!rj.found || rj.t0 > MAX_START_S || rj.len() < MIN_RUN_S || Math.abs(ri.t0 - rj.t0) > AGREE_S) continue;
                if (!touchesEdge(ri, avail, readEdges[i]) && !touchesEdge(rj, avail, readEdges[j])) continue;
                if (!(Math.min(ri.end, rj.end) > Math.min(readEdges[i], readEdges[j]) - EDGE_MARGIN_S
                        || (!ri.open && !rj.open && Math.abs(ri.end - rj.end) <= AGREE_S))) continue;
                double st = Math.max(ri.t0, rj.t0), pEnd = Math.max(st + 0.1, Math.min(Math.min(ri.end, rj.end), avail) - TRIM_S);
                if (ri.open && rj.open && Math.min(ri.end, rj.end) >= EARLY_ANALYSE_MAX_S - 1.0) return EarlyDecision.refuseSpan(st, pEnd, uCount, 2, "open-run");
                return canGrowHeads ? EarlyDecision.waitSpan(st, pEnd, uCount, 2) : EarlyDecision.refuseSpan(st, pEnd, uCount, 2, "touches-end");
            }
        }
        List<Integer> emitters = new ArrayList<>();
        for (int i = 0; i < uCount; i++) if (runs[i].emits()) emitters.add(i);
        if (emitters.isEmpty()) {
            int openFull = 0;
            for (int i = 0; i < uCount; i++) if (runs[i].found && runs[i].open && runs[i].t0 <= MAX_START_S) openFull++;
            return EarlyDecision.refuse(uCount, 0, openFull >= 2 ? "open-run" : "no-match");
        }
        if (emitters.size() == 1) {
            int sole = emitters.get(0);
            Run ra = runs[sole];
            double pEnd = Math.max(ra.t0 + 0.1, Math.min(ra.end, avail) - TRIM_S);
            for (int k = 0; k < uCount; k++) if (k != sole && runs[k].found && runs[k].t0 <= MAX_START_S) {
                if (runs[k].open && readEdges[k] < ra.end + EDGE_MARGIN_S && canGrowHeads) return EarlyDecision.waitSpan(ra.t0, pEnd, uCount, 1);
                return EarlyDecision.refuseSpan(ra.t0, pEnd, uCount, 1, "recap-dissent");
            }
            int earliest = earliestBeforeTarget(te, usable);
            if (earliest >= 0 && earliest != sole && usable.get(earliest).head.end() >= ra.end + 2.0 && ra.len() < SHORT_PREMIERE_MAX_S)
                return EarlyDecision.refuseSpan(ra.t0, pEnd, uCount, 1, "recap-premiere");
            return moreRefsPossible ? EarlyDecision.waitSpan(ra.t0, pEnd, uCount, 1) : EarlyDecision.refuseSpan(ra.t0, pEnd, uCount, 1, "one-ref");
        }
        List<Integer> cluster = bestAgreeingCluster(emitters, runs);
        if (cluster.size() < NEIGHBOURS) {
            Run ra = runs[emitters.get(0)];
            return EarlyDecision.refuseSpan(ra.t0, Math.max(ra.t0 + 0.1, Math.min(ra.end, avail) - TRIM_S), uCount, emitters.size(), "end-spread");
        }
        double start = 0.0, rawEnd = Double.POSITIVE_INFINITY;
        for (int idx : cluster) { start = Math.max(start, runs[idx].t0); rawEnd = Math.min(rawEnd, runs[idx].end); }
        double rawLen = rawEnd - start, trimmedEnd = Math.min(rawEnd, avail) - TRIM_S;
        if (trimmedEnd <= start || trimmedEnd - start < MIN_RUN_S - TRIM_S) return EarlyDecision.refuse(uCount, cluster.size(), "trimmed-short");
        for (int k = 0; k < uCount; k++) {
            if (cluster.contains(k) || !runs[k].found || runs[k].t0 > MAX_START_S) continue;
            if (runs[k].open && readEdges[k] < rawEnd + EDGE_MARGIN_S && canGrowHeads) return EarlyDecision.waitSpan(start, trimmedEnd, uCount, cluster.size());
            if (runs[k].open || Math.abs(runs[k].end - rawEnd) > AGREE_S) return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "recap-dissent");
        }
        if (!pinnedReady) return EarlyDecision.waitSpan(start, trimmedEnd, uCount, cluster.size());
        int earliest = earliestBeforeTarget(te, usable);
        if (earliest >= 0 && !cluster.contains(earliest) && usable.get(earliest).head.end() >= rawEnd + 2.0
                && (rawLen < SHORT_PREMIERE_MAX_S || cluster.size() < 3))
            return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "recap-premiere");
        if (detRes != null && detRes.notes != null) for (String n : detRes.notes) {
            if (n == null || !n.startsWith("intro group ")) continue;
            double[] se = OneAheadRunner.sp49GroupRange(n);
            if (se == null) continue;
            String low = n.toLowerCase(Locale.US);
            double ov = Math.min(se[1], rawEnd) - Math.max(se[0], start);
            if (ov >= 0.5 * Math.min(rawLen, Math.max(10.0, se[1] - se[0])) && (low.contains("replay of ") || low.contains("absent from")))
                return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "replay");
            if (ov >= 0.5 * rawLen && (low.contains("composite") || low.contains("dissenting reference outside")))
                return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "recap-dissent");
            if ((se[0] > MAX_START_S + 2.0 || se[1] > rawEnd + 5.0) && se[1] - se[0] >= LATER_MIN_S && se[1] > rawEnd + 2.0) {
                return (low.contains(": clipped") && canGrowHeads)
                        ? EarlyDecision.waitSpan(start, trimmedEnd, uCount, cluster.size())
                        : EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "replay");
            }
        }
        int later = laterSharedStretch(target, usable, cluster, runs, rawEnd, tAtEof);
        if (later == 2 && canGrowHeads) return EarlyDecision.waitSpan(start, trimmedEnd, uCount, cluster.size());
        if (later > 0) return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "replay");
        // SP-77fC3 Blocker 3c: short shared openings wait for 240 s growth so a later cold-open
        // title past 120 s is seen; long openings (>=45 s) still publish at 120 s. After growth
        // (prefixEdge no longer a 120 s prefix) the same call publishes unless growth found a
        // later intro group above, which already refused.
        if (rawLen < SHORT_OPENING_WAIT_S && canGrowHeads
                && Double.isFinite(prefixEdgeSec) && prefixEdgeSec < EARLY_ANALYSE_MAX_S - 0.5)
            return EarlyDecision.waitSpan(start, trimmedEnd, uCount, cluster.size());
        if (target.head.cenv != null) {
            if (cenvMedian(target.head, start, rawEnd) >= RECAP_CENV_MED_MAX) return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "recap-dialogue");
            trimmedEnd = centreStopEnd(target.head, start, trimmedEnd);
            if (trimmedEnd - start < MIN_RUN_S - TRIM_S) return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "trimmed-short");
        }
        if (speechRecapCadence(target.head, start, rawEnd)) return EarlyDecision.refuseSpan(start, trimmedEnd, uCount, cluster.size(), "recap-speech");
        return EarlyDecision.publish(start, trimmedEnd, uCount, cluster.size());
    }

    private static boolean sameEpId(String a, String b) { return a != null && !a.isEmpty() && a.equals(b); }
    private static boolean sameEpIdInList(List<EpisodeFeatures> list, String id) {
        if (id != null && !id.isEmpty()) for (EpisodeFeatures u : list) if (id.equals(u.id)) return true;
        return false;
    }
    private static boolean touchesEdge(Run r, double avail, double readEdge) {
        return Double.isFinite(readEdge) && (r.open ? readEdge < EARLY_ANALYSE_MAX_S - 0.5 : (Math.min(r.end, avail) - TRIM_S) > readEdge - EDGE_MARGIN_S);
    }
    private static boolean droppedAsDupAudio(Detector.Result detRes, String id) {
        if (detRes != null && detRes.notes != null && id != null) for (String s : detRes.notes)
            if (s != null && s.startsWith("reference " + id + " dropped") && (s.toLowerCase(Locale.US).contains("same audio") || s.toLowerCase(Locale.US).contains("same file"))) return true;
        return false;
    }
    private static long epDistance(int[] t, int[] o) {
        return (t[0] == Integer.MAX_VALUE || o[0] == Integer.MAX_VALUE) ? Long.MAX_VALUE : Math.abs((long) t[0] - o[0]) * 100_000L + Math.abs((long) t[1] - o[1]);
    }
    private static int earliestBeforeTarget(int[] te, List<EpisodeFeatures> usable) {
        if (te[0] == Integer.MAX_VALUE) return -1;
        int bestIdx = -1, b0 = Integer.MAX_VALUE, b1 = Integer.MAX_VALUE;
        for (int i = 0; i < usable.size(); i++) {
            int[] re = Detector.epOrder(usable.get(i).id);
            if ((re[0] < te[0] || (re[0] == te[0] && re[1] < te[1])) && (re[0] < b0 || (re[0] == b0 && re[1] < b1))) { bestIdx = i; b0 = re[0]; b1 = re[1]; }
        }
        return bestIdx;
    }
    private static List<Integer> bestAgreeingCluster(List<Integer> emitters, Run[] runs) {
        List<Integer> best = new ArrayList<>();
        for (int i = 0; i < emitters.size(); i++) {
            List<Integer> cur = new ArrayList<>(); cur.add(emitters.get(i));
            for (int j = 0; j < emitters.size(); j++) if (j != i) {
                int c = emitters.get(j); boolean ok = true;
                for (int m : cur) if (Math.abs(runs[c].t0 - runs[m].t0) > AGREE_S || Math.abs(runs[c].end - runs[m].end) > AGREE_S) { ok = false; break; }
                if (ok) cur.add(c);
            }
            if (cur.size() > best.size()) best = cur;
        }
        return best;
    }
    private static int laterSharedStretch(EpisodeFeatures target, List<EpisodeFeatures> usable, List<Integer> cluster, Run[] runs, double rawEnd, boolean tAtEof) {
        double maxPost = OneAheadPlanner.HEAD_EXTENDED_SEC, from = rawEnd + 2.0, tTo = Math.min(target.head.end(), maxPost);
        if (tTo - from < LATER_MIN_S) return 0;
        Track tPost = target.head.slice(from, tTo);
        if (tPost.n < (int) (LATER_MIN_S * Track.SR)) return 0;
        Correlator corr = new Correlator();
        Correlator.Spec tSpec = corr.spec(tPost, null);
        int unclipped = 0, clipped = 0;
        for (int idx = 0; idx < usable.size(); idx++) {
            EpisodeFeatures u = usable.get(idx);
            double uFrom = (cluster.contains(idx) || (runs[idx].found && runs[idx].t0 <= MAX_START_S)) ? Math.max(0.0, rawEnd - Math.abs(runs[idx].lagS) + 1.0) : 0.0;
            double uTo = Math.min(u.head.end(), maxPost);
            if (uTo - uFrom < LATER_MIN_S) continue;
            Track uPost = u.head.slice(uFrom, uTo);
            if (uPost.n < (int) (LATER_MIN_S * Track.SR)) continue;
            boolean uAtEof = u.eof || (u.fileEnd() > 0 && u.head.end() >= u.fileEnd() - 0.5), hitFull = false, hitClip = false;
            for (Correlator.Lag lag : corr.topLags(tSpec, corr.spec(uPost, null), 3, (int) (LATER_MIN_S * Track.SR)))
                for (Correlator.Stretch s : Correlator.stretches(tPost, uPost, lag.lag)) {
                    if (s.ncc < 0.80 || s.density < 0.75) continue;
                    if (s.len() >= LATER_MIN_S && (!s.clipEnd || (tAtEof && uAtEof))) hitFull = true;
                    else if (s.len() >= 8.0 && s.clipEnd && (!tAtEof || !uAtEof)) hitClip = true;
                    else if (s.len() >= LATER_MIN_S) hitFull = true;
                }
            if (hitFull) unclipped++; else if (hitClip) clipped++;
        }
        return unclipped >= 2 ? 1 : (unclipped + clipped >= 1 ? 2 : 0);
    }
    private static double cenvMedian(Track t, double cs, double ce) {
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int i0 = Math.max(0, (int) ((cs - t.offset) / fr)), i1 = Math.min(t.cenv.length, (int) Math.ceil((ce - t.offset) / fr)), n = i1 - i0;
        if (n < 100) return 0.0;
        int[] s = new int[n];
        for (int i = 0; i < n; i++) s[i] = t.cenv[i0 + i] & 0xFF;
        Arrays.sort(s);
        return s[n / 2] / 127.0;
    }
    private static double centreStopEnd(Track t, double cs, double ce) {
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int i0 = Math.max(0, (int) ((cs - t.offset) / fr)), i1 = Math.min(t.cenv.length, (int) Math.ceil((Math.min(ce + 15.0, t.end()) - t.offset) / fr)), n = i1 - i0;
        if (n < 250) return ce;
        double thr = Math.max(0.10, 1.5 * cenvMedian(t, cs, Math.min(ce + 15.0, t.end())));
        int win = (int) Math.round(5.0 / fr), step = (int) Math.round(1.0 / fr), nm = (n - win) / step + 1, pre = (int) Math.round(3.0 / fr);
        if (nm < 3) return ce;
        double[] m = new double[nm]; int[] w = new int[win];
        for (int i = 0; i < nm; i++) { for (int j = 0; j < win; j++) w[j] = t.cenv[i0 + i * step + j] & 0xFF; Arrays.sort(w); m[i] = w[win / 2] / 127.0; }
        for (int i = 0; i + 3 <= nm; i++) {
            int b0 = Math.max(0, i0 + i * step - pre), bn = i0 + i * step - b0;
            if (m[i] <= thr || bn < 50) continue;
            int[] b = new int[bn]; for (int j = 0; j < bn; j++) b[j] = t.cenv[b0 + j] & 0xFF; Arrays.sort(b);
            if (m[i] >= 3.0 * Math.max(0.02, b[bn / 2] / 127.0) && m[i + 1] > thr && m[i + 2] > thr) {
                double at = t.offset + (i0 + i * step) * fr;
                return (at < ce && ce - at >= 1.0) ? at : ce;
            }
        }
        return ce;
    }
    static boolean speechRecapCadence(Track t, double cs, double ce) {
        if (t == null || t.env == null || ce - cs < 10.0) return false;
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int i0 = Math.max(0, (int) Math.round((cs + 1.0 - t.offset) / fr)), i1 = Math.min(t.env.length, (int) Math.round((ce - 1.0 - t.offset) / fr)), n = i1 - i0;
        if (n < 200) return false;
        int[] vals = new int[n]; for (int i = 0; i < n; i++) vals[i] = t.env[i0 + i] & 0x7F; Arrays.sort(vals);
        if (vals[n / 4] >= 80) return false;
        int pauseThr = vals[n / 4] + 18, pauseFrames = 0, pauseRuns = 0, run = 0;
        for (int i = i0; i < i1; i++) if ((t.env[i] & 0x7F) >= pauseThr) run++; else { if (run >= 10) { pauseFrames += run; pauseRuns++; } run = 0; }
        if (run >= 10) { pauseFrames += run; pauseRuns++; }
        return (pauseFrames / (double) n) >= RECAP_PAUSE_SHARE_MIN && (pauseRuns / ((n * fr) / 60.0)) >= RECAP_PAUSES_PER_MIN;
    }

    private static final java.util.WeakHashMap<Track, java.util.WeakHashMap<Track, Run>> EARLY_RUN_MEMO = new java.util.WeakHashMap<>();

    /** The identical opening of target and ref (both heads from 0:00), in the target's clock. */
    public static Run pairRun(Track a, Track b) {
        return pairRun(a, b, ANALYSE_S);
    }

    /** Same as {@link #pairRun(Track, Track)} up to {@code maxAnalyseSec} seconds. */
    public static Run pairRun(Track a, Track b, double maxAnalyseSec) {
        boolean memo = maxAnalyseSec == EARLY_ANALYSE_MAX_S && a != null && b != null;
        if (memo) synchronized (EARLY_RUN_MEMO) {
            java.util.WeakHashMap<Track, Run> m = EARLY_RUN_MEMO.get(a);
            Run hit = m == null ? null : m.get(b);
            if (hit != null) return hit;
        }
        Run out = pairRunCompute(a, b, maxAnalyseSec);
        if (memo) synchronized (EARLY_RUN_MEMO) {
            if (EARLY_RUN_MEMO.size() > 16) EARLY_RUN_MEMO.clear();
            java.util.WeakHashMap<Track, Run> m = EARLY_RUN_MEMO.get(a);
            if (m == null) { m = new java.util.WeakHashMap<>(); EARLY_RUN_MEMO.put(a, m); }
            if (m.size() > 16) m.clear();
            m.put(b, out);
        }
        return out;
    }

    private static Run pairRunCompute(Track a, Track b, double maxAnalyseSec) {
        int nMax = (int) (maxAnalyseSec * Track.SR);
        int na = Math.min(a.n, nMax), nb = Math.min(b.n, nMax);
        double[] lag = bestLag(a, b, Math.min(na, nb));
        if (lag == null) return new Run(false, 0, 0, 0, 0, false, "window too short");
        int k = (int) lag[0];
        double ncc0 = lag[1], frac = lag[2];
        double lagS = (k + frac) / Track.SR;
        if (ncc0 < LAG_MIN_NCC) return new Run(false, 0, 0, lagS, ncc0, false, "no common start");
        int ia = Math.max(k, 0), ib = Math.max(-k, 0);
        double tOff = ia / (double) Track.SR;
        int nc = Math.min(na - ia, nb - ib) / CH;
        int w = (int) Math.round(WIN_S * Track.SR) / CH, hop = (int) Math.round(HOP_S * Track.SR) / CH;
        if (nc < w + hop) return new Run(false, 0, 0, lagS, ncc0, false, "window too short");
        // A true delay between two samples (an odd number of 8 kHz samples in the source) leaves the whole-sample lag
        // half a sample off, enough to keep the first window under 0.95: the neighbour is moved by the fraction first.
        Grid g = new Grid(a, Math.abs(frac) >= FRAC_MIN ? shifted(b, nb, frac) : b, ia, ib, nc);
        int nw = (nc - w) / hop + 1;
        double[] ncc = new double[nw];
        boolean[] silent = new boolean[nw];
        for (int i = 0; i < nw; i++) {
            ncc[i] = g.ncc(i * hop, w);
            silent[i] = g.silent(i * hop, w);
        }
        int first = -1;
        for (int i = 0; i < nw; i++) {
            if (silent[i]) continue;
            if (ncc[i] >= MATCH_NCC) first = i;
            break;
        }
        if (first < 0) return new Run(false, 0, 0, lagS, ncc0, false, "first sound differs");
        int div = first;
        while (div < nw && (silent[div] || ncc[div] >= DIVERGE_NCC)) div++;
        double t0 = tOff + first * hop * CH / (double) Track.SR;
        if (div >= nw) return new Run(true, t0, tOff + nc * CH / (double) Track.SR, lagS, ncc0, true, "open");
        int fw = (int) Math.round(FINE_WIN_S * Track.SR) / CH, fh = (int) Math.round(FINE_HOP_S * Track.SR) / CH;
        int lo = Math.max(first, div - 5) * hop;
        int hi = Math.min(div * hop + 2 * w, nc);
        int endChunk = div * hop;
        for (int c = lo; c + fw <= hi; c += fh) {
            if (!g.silent(c, fw) && g.ncc(c, fw) < FINE_NCC) {
                endChunk = c;
                break;
            }
        }
        return new Run(true, t0, tOff + endChunk * CH / (double) Track.SR, lagS, ncc0, false, "ok");
    }

    /** The first n samples of t moved so that out(i) = t(i - delta): windowed sinc, taps fixed because delta is. */
    static Track shifted(Track t, int n, double delta) {
        double ph = -delta - Math.floor(-delta);
        double[] w = new double[2 * SHIFT_HALF];
        double sum = 0;
        for (int q = 0; q < w.length; q++) {
            double x = ph + (SHIFT_HALF - 1 - q);
            double sinc = Math.abs(x) < 1e-9 ? 1.0 : Math.sin(Math.PI * x) / (Math.PI * x);
            w[q] = sinc * 0.5 * (1.0 + Math.cos(Math.PI * x / SHIFT_HALF));
            sum += w[q];
        }
        int j0 = (int) Math.floor(-delta);
        float[] out = new float[n];
        for (int i = 0; i < n; i++) {
            int m0 = i + j0 + 1 - SHIFT_HALF;
            double acc = 0;
            for (int q = 0; q < w.length; q++) {
                int m = m0 + q;
                if (m >= 0 && m < t.n) acc += w[q] * t.sampleAt(m);
            }
            out[i] = (float) (acc / sum);
        }
        return new Track(t.offset, n, null, null, out, 1f, t.env, null);
    }

    /**
     * Lag k (samples, |k| <= 2 s) maximising sum a[t+k] b[t] over the first 15 s, its correlation, and the peak's
     * offset from k in samples (parabola through the three points around it, within +-0.5). Null when too short.
     */
    static double[] bestLag(Track a, Track b, int nAvail) {
        int n = Math.min((int) (LAG_WINDOW_S * Track.SR), nAvail);
        int m = (int) (LAG_MAX_S * Track.SR);
        if (n < 2 * m) return null;
        int len = Rfft.nextPow2(2 * n);
        Rfft fft = new Rfft(len);
        float[] x = new float[len], y = new float[len];
        double ex = 0, ey = 0;
        for (int i = 0; i < n; i++) {
            x[i] = a.sampleAt(i);
            y[i] = b.sampleAt(i);
            ex += (double) x[i] * x[i];
            ey += (double) y[i] * y[i];
        }
        fft.forward(x);
        fft.forward(y);
        x[0] *= y[0];
        x[1] *= y[1];
        for (int i = 2; i < len; i += 2) {
            float xr = x[i], xi = x[i + 1], yr = y[i], yi = y[i + 1];
            x[i] = xr * yr + xi * yi;
            x[i + 1] = xi * yr - xr * yi;
        }
        fft.inverse(x);
        int best = -m;
        float bv = Float.NEGATIVE_INFINITY;
        for (int k = -m; k <= m; k++) {
            float v = x[k >= 0 ? k : len + k];
            if (v > bv) {
                bv = v;
                best = k;
            }
        }
        float ym = x[(best - 1) >= 0 ? best - 1 : len + best - 1], y0 = x[best >= 0 ? best : len + best];
        float yp = x[(best + 1) >= 0 ? best + 1 : len + best + 1];
        double den = ym - 2.0 * y0 + yp;
        double frac = den < 0 ? Math.max(-0.5, Math.min(0.5, 0.5 * (ym - yp) / den)) : 0.0;
        return new double[]{best, bv / (Math.sqrt(ex * ey) + 1e-12), frac};
    }

    /** Chunk sums of the aligned pair: a from ia, b from ib. */
    private static final class Grid {
        final double[] cp, ca, cb, pa, pb;

        Grid(Track a, Track b, int ia, int ib, int nc) {
            cp = new double[nc + 1];
            ca = new double[nc + 1];
            cb = new double[nc + 1];
            pa = new double[nc + 1];
            pb = new double[nc + 1];
            double[] pow = new double[128];
            for (int i = 0; i < 128; i++) pow[i] = Math.pow(10.0, -i / 10.0);
            for (int c = 0; c < nc; c++) {
                double p = 0, x2 = 0, y2 = 0;
                int sa = ia + c * CH, sb = ib + c * CH;
                for (int j = 0; j < CH; j++) {
                    double xs = a.sampleAt(sa + j), ys = b.sampleAt(sb + j);
                    p += xs * ys;
                    x2 += xs * xs;
                    y2 += ys * ys;
                }
                cp[c + 1] = cp[c] + p;
                ca[c + 1] = ca[c] + x2;
                cb[c + 1] = cb[c] + y2;
                pa[c + 1] = pa[c] + level(a, sa + CH / 2, pow);
                pb[c + 1] = pb[c] + level(b, sb + CH / 2, pow);
            }
        }

        private static double level(Track t, int sample, double[] pow) {
            int e = sample / Track.ENV_SAMPLES;
            if (e >= t.env.length) return 0.0;
            return pow[t.env[e] & 0x7F];
        }

        double ncc(int c0, int w) {
            return (cp[c0 + w] - cp[c0]) / (Math.sqrt((ca[c0 + w] - ca[c0]) * (cb[c0 + w] - cb[c0])) + 1e-12);
        }

        boolean silent(int c0, int w) {
            return (pa[c0 + w] - pa[c0]) / w < SILENT_POWER && (pb[c0 + w] - pb[c0]) / w < SILENT_POWER;
        }
    }
}

package app.tikkamasalla.stremio.oneahead;

/**
 * Audio verification for online-database skip ranges (Row 46): a database row is
 * trusted for an automatic skip only when the episode's own audio shows a boundary
 * where the row says one is. Log-only: this class never marks, skips, or drops
 * anything; callers log {@link #logLine}.
 *
 * <p>Rule R1 (measured offline in db-audio-verify REPORT.md, zero bad rows on tune
 * and hold-out): ACCEPT a row iff all four hold —
 * (1) silence dip >= 10 dB within +-4 s of the start edge and of the end edge,
 * (2) both dips within 3.0 s of their edge,
 * (3) start level step <= 0 dB (not quieter after the start: theme/music begins),
 * (4) end syllabic-modulation delta >= -0.2 (modulation preserved or rising after
 * the end: dialogue/activity resumes, not continuous music).
 *
 * <p>Zero-start waiver (finding 3.2c): a database intro that starts at or near
 * the file start (dbS < 4 s, e.g. Mouse 0-21 s) can never satisfy (1)-(3) for
 * the start edge, because the window before the start does not exist. The START
 * edge is then taken as confirmed by position (file start) and only the END
 * edge needs audio evidence — but stronger evidence: dip + modulation (as in
 * R1) plus a level-resumption condition (end step >= 0 dB: not quieter after
 * the end), which rejects mid-theme scene cuts that happen to dip. Measured:
 * zero bad rows on both halves; all R1-accepted rows stay accepted.
 *
 * <p>Features come from the stored detector windows only (4 kHz int8 mono +
 * 20 ms level track; centre-energy sidecar is runtime-only and never cached, so
 * speech-likeness is mono-derived: syllabic-modulation index + tonal
 * autocorrelation peak). Snapped edges are the dip peaks; measured offline,
 * snapping does not improve already-good database edges, so the verdict (not the
 * snap) is the value.
 *
 * <p>Pure Java, no Android: unit-tested with fixtures cut from the bench.
 */
public final class DbAudioVerify {
    /** Silence dip floor (dB above the +-15 s baseline median). */
    public static final double DIP_MIN_DB = 10.0;
    /** Dip search half-window around each edge (s). */
    public static final double EDGE_WIN_SEC = 4.0;
    /** Start edge confirmed by position when the row starts at the file start. */
    public static final double ZERO_START_WAIVE_SEC = 4.0;
    /** Dip must sit this close to the edge (s). */
    public static final double DIP_TOL_SEC = 3.0;
    /** Start level step ceiling (dB, env after minus before; negative = louder). */
    public static final double START_STEP_MAX_DB = 0.0;
    /** End modulation-delta floor. */
    public static final double END_MODD_MIN = -0.2;
    /** Baseline half-window for the dip depth median (s). */
    static final double BASE_SEC = 15.0;
    /** Level-step and modulation side windows (s). */
    static final double SIDE_SEC = 3.0;
    /** Env frames per second (20 ms level track). */
    static final int ENV_FPS = 50;
    /** Samples per env frame at 4 kHz. */
    static final int ENV_SAMPLES = 80;
    /** Tonal autocorrelation lag range (80..1000 Hz at 4 kHz). */
    static final int TONAL_MIN_LAG = 4, TONAL_MAX_LAG = 50;

    private DbAudioVerify() {
    }

    /** A database range to verify: kind is "intro" or "credits". */
    public static final class Range {
        public final String kind;
        public final double start, end;
        public final String src;
        /** True when only this one database backs the range (no quorum, chapter or detector):
         * only such a range is made conditional on the audio verdict (see {@link Cond}). */
        public final boolean single;

        public Range(String kind, double start, double end, String src) {
            this(kind, start, end, src, false);
        }

        public Range(String kind, double start, double end, String src, boolean single) {
            this.kind = kind == null ? "" : kind;
            this.start = start;
            this.end = end;
            this.src = src == null ? "" : src;
            this.single = single;
        }
    }

    /** Verdict plus snapped edges (dip peaks) and a short feature word for the log. */
    public static final class Result {
        public final boolean verified;
        public final double snapStart, snapEnd;
        public final String why;

        public Result(boolean verified, double snapStart, double snapEnd, String why) {
            this.verified = verified;
            this.snapStart = snapStart;
            this.snapEnd = snapEnd;
            this.why = why == null ? "" : why;
        }

        static Result refused(double dbS, double dbE, String why) {
            return new Result(false, dbS, dbE, why);
        }
    }

    /**
     * Exact app log line:
     * {@code db-verify <type> db=[s,e) src=<database> verdict=<ok|no> snapped=[s,e) why=<features>}.
     */
    public static String logLine(String kind, double dbS, double dbE, String src, Result r) {
        String k = kind == null ? "?" : kind;
        String s = src == null || src.isEmpty() ? "-" : src;
        return "db-verify " + k + " db=[" + f3(dbS) + "," + f3(dbE) + ") src=" + s
                + " verdict=" + (r.verified ? "ok" : "no")
                + " snapped=[" + f3(r.snapStart) + "," + f3(r.snapEnd) + ") why=" + r.why;
    }

    static String f3(double v) {
        return String.format(java.util.Locale.US, "%.3f", v);
    }

    // ---- feed (a): stored detector windows of the target episode ----

    /**
     * Verify against the episode's stored head/tail windows. Returns
     * verified=false with why="outside-window" when an edge lies outside both
     * windows (cannot be checked offline): counted separately, never trusted.
     */
    public static Result verifyStored(EpisodeFeatures f, String kind,
                                      double dbS, double dbE, String src) {
        if (f == null || f.head == null || f.tail == null) {
            return Result.refused(dbS, dbE, "no-features");
        }
        Edge s = edge(pick(f, dbS), dbS);
        Edge e = edge(pick(f, dbE), dbE);
        if (s == null || e == null) return Result.refused(dbS, dbE, "outside-window");
        Result r = decide(kind, dbS, dbE, s, e);
        recordCond(kind, dbS, dbE, r, f, null);
        return r;
    }

    // ---- feed (b): LiveEar heard audio during playback ----

    /**
     * Verify against a heard-audio slice (e.g. LiveEarWindows.buildHeadTailSlice).
     * The range must lie ahead of the playhead and inside what has been heard;
     * otherwise verified=false with why="waiting-heard" (not a rejection).
     */
    public static Result verifyHeard(Track heard, double heardEnd, double playheadSec,
                                     String kind, double dbS, double dbE, String src) {
        if (heard == null) return Result.refused(dbS, dbE, "no-heard");
        if (!(playheadSec <= dbS)) return Result.refused(dbS, dbE, "not-ahead");
        // A row starting at the file start has no pre-start window: require coverage
        // from the file start, not from dbS - 4 s (which no heard slice can meet).
        double reqStart = Math.max(0.0, dbS - EDGE_WIN_SEC) + 0.5;
        if (!(heard.offset <= reqStart && heard.end() >= dbE + EDGE_WIN_SEC)) {
            return Result.refused(dbS, dbE, "waiting-heard");
        }
        if (!(heardEnd >= dbE + EDGE_WIN_SEC)) return Result.refused(dbS, dbE, "waiting-heard");
        Edge s = edge(heard, dbS);
        Edge e = edge(heard, dbE);
        if (s == null || e == null) return Result.refused(dbS, dbE, "outside-window");
        Result r = decide(kind, dbS, dbE, s, e);
        recordCond(kind, dbS, dbE, r, null, heard);
        return r;
    }

    // ---- pending ranges: the database layer deposits, the audio paths consume ----

    static final int PENDING_CAP = 8;
    static final java.util.LinkedHashMap<String, java.util.List<Range>> PENDING =
            new java.util.LinkedHashMap<>();

    /** Deposit database ranges for an episode (log-only hook; bounded, never throws). */
    public static void noteRanges(String videoId, java.util.List<Range> rs) {
        try {
            if (videoId == null || videoId.isEmpty() || rs == null || rs.isEmpty()) return;
            synchronized (PENDING) {
                PENDING.put(videoId, new java.util.ArrayList<>(rs));
                while (PENDING.size() > PENDING_CAP) {
                    PENDING.remove(PENDING.keySet().iterator().next());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    /** Ranges deposited for an episode (empty when none). Never throws. */
    public static java.util.List<Range> pendingFor(String videoId) {
        return pendingFor(videoId, "");
    }

    /**
     * Ranges deposited for an episode; the calling thread's verify feeds record their verdicts
     * for this episode AND this stream (see {@link #scope}). Never throws.
     */
    public static java.util.List<Range> pendingFor(String videoId, String stream) {
        try {
            PENDING_VID.set(videoId);
            PENDING_STREAM.set(stream == null ? "" : stream);
            return pending(videoId);
        } catch (RuntimeException bad) {
            return java.util.Collections.<Range>emptyList();
        }
    }

    private static java.util.List<Range> pending(String videoId) {
        synchronized (PENDING) {
            java.util.List<Range> rs = PENDING.get(videoId);
            return rs == null ? java.util.Collections.<Range>emptyList()
                    : new java.util.ArrayList<>(rs);
        }
    }

    /**
     * Key of the per-stream stores (template, verdicts): the episode id plus the stream the
     * listener heard (the item's link string, the same one the listener binds its identity to:
     * {@code LiveEar.Target.url}, the bridge's {@code player.mediaUri()}). The same id from another
     * release or link never inherits a template or verdict; the file size and head hash exist on
     * the listener side only, so they cannot key a store the bridge also reads.
     */
    static String scope(String videoId, String stream) {
        return videoId + "\u0001" + (stream == null ? "" : stream);
    }

    // ---- season-template match range (identity evidence), fed by the LiveEar match ----

    static final java.util.LinkedHashMap<String, double[]> TEMPLATE = new java.util.LinkedHashMap<>();

    /**
     * Record the intro range the LiveEar season-template match reported for an episode (file clock
     * seconds). A later call for the same episode replaces it (the end extension). Bounded, never throws.
     */
    public static void noteTemplate(String videoId, double start, double end) {
        noteTemplate(videoId, "", start, end);
    }

    /** As {@link #noteTemplate(String, double, double)}, for one stream of the episode. */
    public static void noteTemplate(String videoId, String stream, double start, double end) {
        try {
            if (videoId == null || videoId.isEmpty() || !(end > start) || Double.isNaN(start)
                    || Double.isInfinite(end)) return;
            synchronized (TEMPLATE) {
                String k = scope(videoId, stream);
                TEMPLATE.remove(k); // most recent last, so the bound keeps the latest entries
                TEMPLATE.put(k, new double[]{start, end});
                while (TEMPLATE.size() > PENDING_CAP) {
                    TEMPLATE.remove(TEMPLATE.keySet().iterator().next());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    /** The template match range {start, end} for an episode, or null. Never throws. */
    public static double[] templateFor(String videoId) {
        return templateFor(videoId, "");
    }

    /** The template match range for one stream of an episode, or null. Never throws. */
    public static double[] templateFor(String videoId, String stream) {
        try {
            synchronized (TEMPLATE) {
                double[] t = TEMPLATE.get(scope(videoId, stream));
                return t == null ? null : t.clone();
            }
        } catch (RuntimeException bad) {
            return null;
        }
    }

    // ---- listener match offered as a skip source (see ListenerSource), fed by the LiveEar match ----

    static final java.util.LinkedHashMap<String, double[]> LISTENER = new java.util.LinkedHashMap<>();

    /**
     * Record the intro the LiveEar season-template match reported for one stream of an episode, with what
     * the trust rules need: the support of the template behind it (episodes with full coverage of its span),
     * the match confidence and the lead (start minus playhead at the deciding check). A later match for the
     * same stream replaces it. Bounded, never throws.
     */
    public static void noteListener(String videoId, String stream, double start, double end, int support,
                                    double conf, double lead) {
        try {
            if (videoId == null || videoId.isEmpty() || !(end > start) || Double.isNaN(start)
                    || Double.isInfinite(end)) return;
            synchronized (LISTENER) {
                String k = scope(videoId, stream);
                LISTENER.remove(k);
                LISTENER.put(k, new double[]{start, end, support, conf, lead, System.currentTimeMillis()});
                while (LISTENER.size() > PENDING_CAP) {
                    LISTENER.remove(LISTENER.keySet().iterator().next());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    /** True when any listener match is deposited (a cheap check for the per-poll merge). Never throws. */
    public static boolean anyListener() {
        try {
            synchronized (LISTENER) {
                return !LISTENER.isEmpty();
            }
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /** The end extension of a match: moves only the end of the entry that has this start. Never throws. */
    public static void extendListener(String videoId, String stream, double start, double newEnd) {
        try {
            synchronized (LISTENER) {
                double[] o = LISTENER.get(scope(videoId, stream));
                if (o == null || Math.abs(o[0] - start) > 1e-6 || !(newEnd > o[1])) return;
                o[1] = newEnd;
            }
        } catch (RuntimeException ignored) {
        }
    }

    /**
     * The listener match of one stream of an episode: {start, end, support, conf, lead, noted at (ms,
     * wall clock)}, or null. Never throws.
     */
    public static double[] listenerFor(String videoId, String stream) {
        try {
            synchronized (LISTENER) {
                double[] t = LISTENER.get(scope(videoId, stream));
                return t == null ? null : t.clone();
            }
        } catch (RuntimeException bad) {
            return null;
        }
    }

    static final java.util.LinkedHashMap<String, double[]> LISTENER_HEARD = new java.util.LinkedHashMap<>();

    /**
     * Live-lock data of the listener match of one stream: the heard-audio end and the lock offset,
     * for the SP-51 late gates. Deposited with the match (which keeps its own call); matched by
     * start, so an end extension needs no update. Bounded, never throws.
     */
    public static void noteListenerHeard(String videoId, String stream, double start, double heardEnd,
                                         double templateOff) {
        try {
            if (videoId == null || videoId.isEmpty() || !Double.isFinite(heardEnd) || !(heardEnd > 0)
                    || !Double.isFinite(start) || !Double.isFinite(templateOff)) return;
            synchronized (LISTENER_HEARD) {
                String k = scope(videoId, stream);
                LISTENER_HEARD.remove(k);
                LISTENER_HEARD.put(k, new double[]{start, heardEnd, templateOff});
                while (LISTENER_HEARD.size() > PENDING_CAP) {
                    LISTENER_HEARD.remove(LISTENER_HEARD.keySet().iterator().next());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    /** The live-lock data {start, heardEnd, templateOff} of one stream, or null. Never throws. */
    public static double[] listenerHeardFor(String videoId, String stream) {
        try {
            synchronized (LISTENER_HEARD) {
                double[] t = LISTENER_HEARD.get(scope(videoId, stream));
                return t == null ? null : t.clone();
            }
        } catch (RuntimeException bad) {
            return null;
        }
    }

    static final java.util.LinkedHashMap<String, double[]> LISTENER_CREDITS = new java.util.LinkedHashMap<>();

    /** Record the live-listener credits match for one stream (separate from intro). Bounded, never throws. */
    public static void noteListenerCredits(String videoId, String stream, double start, double end, int support, double conf, double lead) {
        try {
            if (videoId == null || videoId.isEmpty() || !(end > start) || !Double.isFinite(start) || !Double.isFinite(end)) return;
            synchronized (LISTENER_CREDITS) {
                String k = scope(videoId, stream);
                LISTENER_CREDITS.remove(k);
                LISTENER_CREDITS.put(k, new double[]{start, end, support, conf, lead, System.currentTimeMillis()});
                while (LISTENER_CREDITS.size() > PENDING_CAP) LISTENER_CREDITS.remove(LISTENER_CREDITS.keySet().iterator().next());
            }
        } catch (RuntimeException ignored) { }
    }
    public static boolean anyListenerCredits() {
        try { synchronized (LISTENER_CREDITS) { return !LISTENER_CREDITS.isEmpty(); } } catch (RuntimeException bad) { return false; }
    }
    public static double[] listenerCreditsFor(String videoId, String stream) {
        try { synchronized (LISTENER_CREDITS) { double[] t = LISTENER_CREDITS.get(scope(videoId, stream)); return t == null ? null : t.clone(); } }
        catch (RuntimeException bad) { return null; }
    }

    /** Drop an episode's ranges, templates and verdicts of every stream (target change). Never throws. */
    public static void clearPending(String videoId) {
        try {
            synchronized (PENDING) {
                PENDING.remove(videoId);
            }
            clearStreams(videoId, null);
        } catch (RuntimeException ignored) {
        }
    }

    /**
     * Drop the templates and verdicts of an episode that belong to any stream other than
     * {@code keepStream} (null = none kept). The deposited ranges stay (they describe the
     * episode, the bridge deposits them again only when its signature changes). Never throws.
     */
    public static void clearStreams(String videoId, String keepStream) {
        try {
            if (videoId == null) return;
            String prefix = videoId + "\u0001";
            String keep = keepStream == null ? null : scope(videoId, keepStream);
            synchronized (TEMPLATE) {
                java.util.Iterator<String> it = TEMPLATE.keySet().iterator();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.startsWith(prefix) && !k.equals(keep)) it.remove();
                }
            }
            synchronized (COND) {
                java.util.Iterator<String> it = COND.keySet().iterator();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.startsWith(prefix) && !k.equals(keep)) it.remove();
                }
            }
            synchronized (LISTENER) {
                java.util.Iterator<String> it = LISTENER.keySet().iterator();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.startsWith(prefix) && !k.equals(keep)) it.remove();
                }
            }
            synchronized (LISTENER_HEARD) {
                java.util.Iterator<String> it = LISTENER_HEARD.keySet().iterator();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.startsWith(prefix) && !k.equals(keep)) it.remove();
                }
            }
            synchronized (LISTENER_CREDITS) {
                for (java.util.Iterator<String> it = LISTENER_CREDITS.keySet().iterator(); it.hasNext(); ) { String k = it.next(); if (k.startsWith(prefix) && !k.equals(keep)) it.remove(); }
            }
        } catch (RuntimeException ignored) {
        }
    }

    // ---- conditional intro (single database): confirm, shift, or reject by the audio ----

    /** Round one's silence-edge offset search: off (it recovered 2 of 525 shifted rows; the template is the shift engine). */
    static boolean shiftSearchOn = false;

    /** Offset search half-range (s) around the stated range. */
    public static final double SHIFT_SEARCH_SEC = 120.0;
    /** Offset search grid (s). */
    static final double SHIFT_STEP_SEC = 0.5;
    /** Accepted positions closer than this belong to one alignment (s). */
    static final double SHIFT_CLUSTER_GAP_SEC = 2.0;
    /** Search tightness, tuned offline (db-audio-conditional REPORT): dip depth, dip distance. */
    static double shiftDipMinDb = DIP_MIN_DB;
    static double shiftDipTolSec = DIP_TOL_SEC;
    /** Ranges shorter than this are never searched: short dip pairs occur by chance. */
    static double shiftMinLenSec = 30.0;
    /** Allow the file-start waiver for a searched position that starts within the first 4 s. */
    static boolean shiftWaive = false;
    /** The chosen alignment must have a dip pair at least this strong (dB, the shallower edge). */
    static double shiftStrongDb = 14.0;
    /** ...and beat every other alignment by at least this much (dB); infinite = any second one rejects. */
    static double shiftMarginDb = Double.POSITIVE_INFINITY;

    /**
     * Terminal audio verdict for one single-database intro range. CONFIRMED: the stated
     * range passed the audio rule (use it). SHIFTED: it failed, but the same-length range
     * at {@code shift} seconds is the one unambiguous place the audio rule accepts
     * ({@code start}/{@code end} are the shifted edges). REJECTED: the audio rejects the
     * stated range and no unambiguous shifted one exists (no skip, no mark).
     */
    public static final class Cond {
        public static final int CONFIRMED = 1, SHIFTED = 2, REJECTED = 3;
        public final int state;
        public final double start, end, shift;
        public final String why;

        Cond(int state, double start, double end, double shift, String why) {
            this.state = state;
            this.start = start;
            this.end = end;
            this.shift = shift;
            this.why = why == null ? "" : why;
        }
    }

    static final java.util.LinkedHashMap<String, java.util.Map<String, Cond>> COND =
            new java.util.LinkedHashMap<>();
    /** Episode whose pending ranges the calling thread just read (the verify feeds pass no id). */
    static final ThreadLocal<String> PENDING_VID = new ThreadLocal<>();
    /** Stream the calling thread's verify feeds hear (see {@link #scope}). */
    static final ThreadLocal<String> PENDING_STREAM = new ThreadLocal<>();

    static String condKey(String kind, double start, double end) {
        return kind + "|" + f3(start) + "|" + f3(end);
    }

    /** The terminal verdict for a deposited range, or null while no audio has decided it. Never throws. */
    public static Cond condFor(String videoId, String kind, double start, double end) {
        return condFor(videoId, "", kind, start, end);
    }

    /** The terminal verdict for a deposited range of one stream of the episode, or null. Never throws. */
    public static Cond condFor(String videoId, String stream, String kind, double start, double end) {
        try {
            synchronized (COND) {
                java.util.Map<String, Cond> m = COND.get(scope(videoId, stream));
                return m == null ? null : m.get(condKey(kind, start, end));
            }
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Feed hook: after an intro range was checked at its stated place, record the
     * conditional verdict for a deposited single-database range. A range that is not
     * deposited as single, or no deposit for the calling thread's episode, records nothing
     * (log-only as before). Never throws.
     */
    static void recordCond(String kind, double dbS, double dbE, Result r0,
                           EpisodeFeatures f, Track heard) {
        try {
            if (!"intro".equals(kind)) return;
            String vid = PENDING_VID.get();
            if (vid == null) return;
            String stream = PENDING_STREAM.get();
            if (stream == null) stream = "";
            boolean single = false;
            for (Range rg : pending(vid)) {
                if ("intro".equals(rg.kind) && rg.single && f3(rg.start).equals(f3(dbS))
                        && f3(rg.end).equals(f3(dbE))) {
                    single = true;
                    break;
                }
            }
            if (!single) return;
            Cond known = condFor(vid, stream, kind, dbS, dbE);
            if (known != null && known.state != Cond.REJECTED) return; // positive evidence stands
            Track tr = f != null ? pick(f, dbS) : heard;
            Span sp = span(tr, dbS, dbE);
            if (!sp.ok) return; // inside not covered: stays undecided
            String sw = " mod90=" + f2(sp.modP90) + " cPf=" + f2(sp.cPf) + " stripLv=" + f1(sp.stripLv)
                    + " stripMod=" + f2(sp.stripMod);
            Edge ed = spanEndDipOn ? dipEdge(audioAt(f, heard, dbE), dbE) : null;
            Cond c;
            if (r0.verified && spanS(sp, spanModP90Max)) {
                c = new Cond(Cond.CONFIRMED, dbS, dbE, 0.0, "confirmed edges+span" + sw);
            } else if (spanStrict(sp)) {
                c = new Cond(Cond.CONFIRMED, dbS, dbE, 0.0, "confirmed span r1=" + (r0.verified ? "ok" : "no") + sw);
            } else if (endDipOk(sp, ed)) {
                c = new Cond(Cond.CONFIRMED, dbS, dbE, 0.0, "confirmed span+enddip eDip=" + f1(ed.depthDb) + "dB@"
                        + signed(ed.distSec) + "s r1=" + (r0.verified ? "ok" : "no") + sw);
            } else if (shiftSearchOn && !r0.verified) {
                c = searchShift(f, heard, dbS, dbE);
            } else {
                c = new Cond(Cond.REJECTED, dbS, dbE, 0.0, "unconfirmed r1=" + (r0.verified ? "ok" : "no") + sw);
            }
            String key = condKey(kind, dbS, dbE);
            synchronized (COND) {
                String scoped = scope(vid, stream);
                java.util.Map<String, Cond> m = COND.get(scoped);
                if (m == null) {
                    m = new java.util.HashMap<>();
                    COND.put(scoped, m);
                    while (COND.size() > PENDING_CAP) {
                        COND.remove(COND.keySet().iterator().next());
                    }
                }
                Cond old = m.get(key);
                // Positive evidence is never overturned; a rejection can still be upgraded.
                if (old == null || (old.state == Cond.REJECTED && c.state != Cond.REJECTED)) {
                    m.put(key, c);
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static Track audioAt(EpisodeFeatures f, Track heard, double t) {
        if (f != null) return pick(f, t);
        return heard != null && heard.offset <= t && t < heard.end() ? heard : null;
    }

    /** The edge's whole +-4 s window must lie inside the track (searched positions need full evidence). */
    private static boolean windowCovered(Track tr, double t) {
        return tr != null && t - EDGE_WIN_SEC >= tr.offset - 1e-6 && t + EDGE_WIN_SEC <= tr.end() + 1e-6;
    }

    /**
     * All same-length positions within +-{@link #SHIFT_SEARCH_SEC} of the stated range (the
     * stated place itself is skipped) where BOTH edges pass the full rule with no file-start
     * waiver, grouped into alignments (accepted positions closer than the cluster gap).
     * Each cluster is {bestShift, strength, sumDist, span}: bestShift is the accepted
     * position with the smallest summed edge-to-dip distance, strength is the shallower of
     * its two dips (dB), span the cluster width (s). Positions need their whole edge windows
     * inside the audio; the range keeps its length, starts at >= 0 and ends within the
     * file end when known. Pure: audio comes from {@code f} (stored windows) or
     * {@code heard} (one slice).
     */
    static java.util.List<double[]> shiftClusters(EpisodeFeatures f, Track heard,
                                                  double dbS, double dbE) {
        double len = dbE - dbS;
        java.util.List<double[]> out = new java.util.ArrayList<>();
        if (len < shiftMinLenSec) return out;
        double fileEnd = f != null ? f.fileEnd() : 0.0;
        java.util.List<double[]> acc = new java.util.ArrayList<>(); // {delta, sumDist, strength}
        for (double d = -SHIFT_SEARCH_SEC; d <= SHIFT_SEARCH_SEC + 1e-9; d += SHIFT_STEP_SEC) {
            double cs = dbS + d, ce = cs + len;
            if (Math.abs(d) < 1e-9 || cs < 0.0) continue;
            if (fileEnd > 0 && ce > fileEnd) continue;
            boolean waived = shiftWaive && cs < ZERO_START_WAIVE_SEC;
            Track ts = audioAt(f, heard, cs), te = audioAt(f, heard, ce);
            if (waived ? ts == null : !windowCovered(ts, cs)) continue;
            if (!windowCovered(te, ce)) continue;
            Edge s = dipEdge(ts, cs);
            if (s == null) continue;
            if (!waived && (s.depthDb < shiftDipMinDb || Math.abs(s.distSec) > shiftDipTolSec)) continue;
            Edge e = dipEdge(te, ce);
            if (e == null || e.depthDb < shiftDipMinDb || Math.abs(e.distSec) > shiftDipTolSec) continue;
            fillEdge(ts, cs, s);
            fillEdge(te, ce, e);
            if (decide("intro", cs, ce, s, e, shiftWaive).verified) {
                acc.add(new double[]{d, Math.abs(s.distSec) + Math.abs(e.distSec),
                        Math.min(waived ? e.depthDb : s.depthDb, e.depthDb)});
            }
        }
        int i = 0;
        while (i < acc.size()) {
            int j = i;
            while (j + 1 < acc.size() && acc.get(j + 1)[0] - acc.get(j)[0] <= SHIFT_CLUSTER_GAP_SEC + 1e-9) j++;
            double[] best = acc.get(i);
            double mid = 0.5 * (acc.get(i)[0] + acc.get(j)[0]);
            double strength = 0.0;
            for (int k = i; k <= j; k++) {
                double[] a = acc.get(k);
                strength = Math.max(strength, a[2]);
                if (a[1] < best[1] - 1e-9
                        || (Math.abs(a[1] - best[1]) <= 1e-9 && Math.abs(a[0] - mid) < Math.abs(best[0] - mid))) {
                    best = a;
                }
            }
            out.add(new double[]{best[0], strength, best[1], acc.get(j)[0] - acc.get(i)[0]});
            i = j + 1;
        }
        return out;
    }

    /** The stated place failed: the shifted verdict, or REJECTED (no alignment / not unambiguous). */
    static Cond searchShift(EpisodeFeatures f, Track heard, double dbS, double dbE) {
        if (dbE - dbS < shiftMinLenSec) return new Cond(Cond.REJECTED, dbS, dbE, 0.0, "too-short-to-search");
        java.util.List<double[]> cl = shiftClusters(f, heard, dbS, dbE);
        if (cl.isEmpty()) return new Cond(Cond.REJECTED, dbS, dbE, 0.0, "no-shift");
        int top = 0;
        for (int i = 1; i < cl.size(); i++) if (cl.get(i)[1] > cl.get(top)[1]) top = i;
        double second = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < cl.size(); i++) if (i != top) second = Math.max(second, cl.get(i)[1]);
        double[] c = cl.get(top);
        if (c[1] < shiftStrongDb || (cl.size() > 1 && c[1] - second < shiftMarginDb)) {
            return new Cond(Cond.REJECTED, dbS, dbE, 0.0, "ambiguous-shift clusters=" + cl.size());
        }
        return new Cond(Cond.SHIFTED, dbS + c[0], dbE + c[0], c[0],
                "shifted clusters=" + cl.size() + " strength=" + f1(c[1]) + " span=" + f1(c[3]));
    }

    // ---- in-span statistics at the stated place (is the inside an intro, and not the story) ----

    /** Pause windows: 0.5 s of the 20 ms level track. */
    static final int PAUSE_WIN = 25;

    /**
     * Statistics of one candidate range [s, e) on one track: the inside {@code [s+1, e-1]}, the
     * 15 s before and after, and the head / tail strips of the inside. Levels are env (dB below
     * full scale, larger = quieter). NaN where the track does not cover a part.
     */
    static final class Span {
        boolean ok;
        double len;
        /** Inside median level (dB below full scale), pause fractions (0.5 s windows holding a pause
         * this many dB below the inside median), longest pause run (s), level spread and stationarity. */
        double med, pf8, pf12, pf15, run10, run15, spread, sd05, sd2, jump2;
        /** Mean syllabic modulation and tonal peak over 4 s blocks of the inside, 90th percentile of the block modulation. */
        double mod, modP90, tonal;
        /** Outside before [s-15, s-2] and after [e+2, e+15]: median level, pause fraction, modulation. */
        double medPre, medPost, pfPre, pfPost, modPre, modPost;
        /** Head strip [s+1, s+10], tail strip [e-10, e-1], core [s+10, e-10] (range >= 30 s). */
        double medH, medT, medC, pfH, pfT, pfC, modH, modT, modC;
        /** Derived: smallest (outside pause share - inside pause share) over the sides that exist;
         * largest strip level deviation from the core (dB); largest strip modulation excess over the core. */
        double cPf = Double.NaN, stripLv = Double.NaN, stripMod = Double.NaN;
    }

    /** Share of 0.5 s windows in [a, b) with at least half their frames >= ref + dropDb (quiet). */
    static double pauseShare(Track tr, double a, double b, double ref, double dropDb) {
        int i0 = Math.max(0, (int) Math.round((a - tr.offset) * ENV_FPS));
        int i1 = Math.min(tr.env.length, (int) Math.round((b - tr.offset) * ENV_FPS));
        if (i1 - i0 < PAUSE_WIN || Double.isNaN(ref)) return Double.NaN;
        int n = 0, p = 0;
        for (int i = i0; i + PAUSE_WIN <= i1; i += PAUSE_WIN) {
            int q = 0;
            for (int j = i; j < i + PAUSE_WIN; j++) if ((tr.env[j] & 0xFF) >= ref + dropDb) q++;
            if (q * 2 >= PAUSE_WIN) p++;
            n++;
        }
        return n == 0 ? Double.NaN : p / (double) n;
    }

    /** Longest run (s) of frames in [a, b) at least dropDb below ref. */
    static double longestPause(Track tr, double a, double b, double ref, double dropDb) {
        int i0 = Math.max(0, (int) Math.round((a - tr.offset) * ENV_FPS));
        int i1 = Math.min(tr.env.length, (int) Math.round((b - tr.offset) * ENV_FPS));
        if (i1 <= i0 || Double.isNaN(ref)) return Double.NaN;
        int best = 0, cur = 0;
        for (int i = i0; i < i1; i++) {
            if ((tr.env[i] & 0xFF) >= ref + dropDb) {
                cur++;
                if (cur > best) best = cur;
            } else {
                cur = 0;
            }
        }
        return best / (double) ENV_FPS;
    }

    /** Mean modulation index, its 90th percentile and the mean tonal peak over 4 s blocks (3 s hop) of [a, b). */
    static double[] blockMod(Track tr, double a, double b) {
        java.util.List<Double> ms = new java.util.ArrayList<>();
        double tsum = 0;
        int tn = 0;
        for (double t = a; t + 3.0 <= b + 1e-9; t += 3.0) {
            float[] x = samples(tr, t, Math.min(b, t + 4.0));
            double m = modIndex(x);
            if (!Double.isNaN(m)) ms.add(m);
            double tp = tonalPeak(x);
            if (!Double.isNaN(tp)) {
                tsum += tp;
                tn++;
            }
        }
        if (ms.isEmpty()) return new double[]{Double.NaN, Double.NaN, Double.NaN};
        double sum = 0;
        for (double m : ms) sum += m;
        java.util.Collections.sort(ms);
        double p90 = ms.get(Math.min(ms.size() - 1, (int) Math.floor(0.9 * ms.size())));
        return new double[]{sum / ms.size(), p90, tn == 0 ? Double.NaN : tsum / tn};
    }

    /** Median env (dB below full scale) of [a, b); NaN when the track holds under 1 s of it. */
    static double medLevel(Track tr, double a, double b) {
        if (b - a < 1.0 || a < tr.offset - 1e-6 || b > tr.end() + 1e-6) return Double.NaN;
        return medianEnv(tr.env, tr.offset, a, b);
    }

    /** Statistics of [s, e) on {@code tr}; {@code ok} false when the inside is not covered. */
    static Span span(Track tr, double s, double e) {
        Span r = new Span();
        r.len = e - s;
        if (tr == null || tr.env == null || r.len < 6.0) return r;
        double a = s + 1.0, b = e - 1.0;
        if (a < tr.offset - 1e-6 || b > tr.end() + 1e-6) return r;
        r.ok = true;
        r.med = medLevel(tr, a, b);
        r.pf8 = pauseShare(tr, a, b, r.med, 8.0);
        r.pf12 = pauseShare(tr, a, b, r.med, 12.0);
        r.pf15 = pauseShare(tr, a, b, r.med, 15.0);
        r.run10 = longestPause(tr, a, b, r.med, 10.0);
        r.run15 = longestPause(tr, a, b, r.med, 15.0);
        java.util.List<Double> w = new java.util.ArrayList<>();
        for (double t = a; t + 0.5 <= b + 1e-9; t += 0.5) w.add(medianEnv(tr.env, tr.offset, t, t + 0.5));
        r.spread = Double.NaN;
        r.sd05 = Double.NaN;
        if (w.size() >= 4) {
            java.util.List<Double> sw = new java.util.ArrayList<>(w);
            java.util.Collections.sort(sw);
            r.spread = sw.get((int) Math.floor(0.9 * (sw.size() - 1))) - sw.get((int) Math.floor(0.1 * (sw.size() - 1)));
            r.sd05 = sd(w);
        }
        java.util.List<Double> bl = new java.util.ArrayList<>();
        for (double t = a; t + 2.0 <= b + 1e-9; t += 2.0) bl.add(medianEnv(tr.env, tr.offset, t, t + 2.0));
        r.sd2 = bl.size() >= 3 ? sd(bl) : Double.NaN;
        double jmp = 0;
        for (int i = 1; i < bl.size(); i++) jmp = Math.max(jmp, Math.abs(bl.get(i) - bl.get(i - 1)));
        r.jump2 = bl.size() >= 3 ? jmp : Double.NaN;
        double[] bm = blockMod(tr, a, b);
        r.mod = bm[0];
        r.modP90 = bm[1];
        r.tonal = bm[2];
        double ps = Math.max(tr.offset, s - 15.0), pe = s - 2.0;
        if (pe - ps >= 6.0) {
            r.medPre = medLevel(tr, ps, pe);
            r.pfPre = pauseShare(tr, ps, pe, r.med, 12.0);
            r.modPre = blockMod(tr, ps, pe)[0];
        } else {
            r.medPre = r.pfPre = r.modPre = Double.NaN;
        }
        double qs = e + 2.0, qe = Math.min(tr.end(), e + 15.0);
        if (qe - qs >= 6.0) {
            r.medPost = medLevel(tr, qs, qe);
            r.pfPost = pauseShare(tr, qs, qe, r.med, 12.0);
            r.modPost = blockMod(tr, qs, qe)[0];
        } else {
            r.medPost = r.pfPost = r.modPost = Double.NaN;
        }
        if (r.len >= 30.0) {
            double h0 = s + 1.0, h1 = s + 10.0, t0 = e - 10.0, t1 = e - 1.0, c0 = s + 10.0, c1 = e - 10.0;
            r.medH = medLevel(tr, h0, h1);
            r.medT = medLevel(tr, t0, t1);
            r.medC = medLevel(tr, c0, c1);
            r.pfH = pauseShare(tr, h0, h1, r.med, 12.0);
            r.pfT = pauseShare(tr, t0, t1, r.med, 12.0);
            r.pfC = pauseShare(tr, c0, c1, r.med, 12.0);
            r.modH = blockMod(tr, h0, h1)[0];
            r.modT = blockMod(tr, t0, t1)[0];
            r.modC = blockMod(tr, c0, c1)[0];
        } else {
            r.medH = r.medT = r.medC = r.pfH = r.pfT = r.pfC = r.modH = r.modT = r.modC = Double.NaN;
        }
        double c = Double.POSITIVE_INFINITY;
        if (!Double.isNaN(r.pfPre)) c = Math.min(c, r.pfPre - r.pf12);
        if (!Double.isNaN(r.pfPost)) c = Math.min(c, r.pfPost - r.pf12);
        r.cPf = Double.isInfinite(c) ? Double.NaN : c;
        if (!Double.isNaN(r.medH) && !Double.isNaN(r.medT) && !Double.isNaN(r.medC)) {
            r.stripLv = Math.max(Math.abs(r.medH - r.medC), Math.abs(r.medT - r.medC));
        }
        if (!Double.isNaN(r.modH) && !Double.isNaN(r.modT) && !Double.isNaN(r.modC)) {
            r.stripMod = Math.max(r.modH - r.modC, r.modT - r.modC);
        }
        return r;
    }

    // ---- the in-span rule S (thresholds: 90th percentile of the right ranges of the tune half, rounded) ----

    /** S: the inside has no strongly speech-modulated 4 s block (90th percentile of the modulation index). */
    static double spanModP90Max = 1.2;
    /** S: the outside is at least this much pausier (speech) than the inside (pause-share difference). */
    static double spanContrastMin = 0.04;
    /** S: head and tail 10 s strips stay within this many dB of the core level. */
    static double spanStripLvMax = 6.0;
    /** Strict S (no hard silence edges needed): tighter modulation, strip modulation excess ceiling. */
    static double spanStrictModP90Max = 1.0;
    static double spanStripModMax = 0.2;

    /** True when the inside looks like a continuous intro and the outside like story (a missing statistic passes). */
    static boolean spanS(Span r, double modP90Max) {
        return r.ok && !(r.modP90 > modP90Max) && !(r.cPf < spanContrastMin) && !(r.stripLv > spanStripLvMax);
    }

    /** R_dip: the end edge needs a silence dip at least this deep (dB), as in the offline experiment. */
    static double spanEndDipMinDb = 25.0;
    /** R_dip: ...within this many seconds of the claimed end. */
    static double spanEndDipTolSec = 3.0;

    /** R_dip switch: false turns the whole end-dip confirmation branch off. Off by default: the tightened rule kept
     * 30 of 83 right rows in the replay (27 without the branch), too few to carry the extra risk. */
    static boolean spanEndDipOn = false;
    /** R_dip: the dip may lie at most this many seconds before the claimed end (a real end earlier than claimed). */
    static double spanEndDipBeforeSec = 1.0;

    /** R_dip confirmation for S hard: end-edge dip of at least {@link #spanEndDipMinDb} from {@link #spanEndDipBeforeSec}
     * before to {@link #spanEndDipTolSec} after the claimed end; a range of 30 s or more also needs a story-free start
     * strip (a missing strip value passes). */
    static boolean endDipOk(Span sp, Edge e) {
        if (!spanEndDipOn || e == null || !spanS(sp, spanModP90Max)) return false;
        if (sp.len >= 30.0 && sp.stripMod > spanStripModMax) return false;
        return e.depthDb >= spanEndDipMinDb && e.distSec >= -spanEndDipBeforeSec && e.distSec <= spanEndDipTolSec;
    }

    /** Strict S: also needs both strips (range >= 30 s) and little modulation excess in them. */
    static boolean spanStrict(Span r) {
        return spanS(r, spanStrictModP90Max) && !Double.isNaN(r.stripLv) && !Double.isNaN(r.stripMod)
                && r.stripMod <= spanStripModMax;
    }

    static double sd(java.util.List<Double> v) {
        double m = 0;
        for (double x : v) m += x;
        m /= v.size();
        double q = 0;
        for (double x : v) q += (x - m) * (x - m);
        return Math.sqrt(q / v.size());
    }

    // ---- core ----

    static Track pick(EpisodeFeatures f, double t) {
        if (f.head != null && f.head.offset <= t && t < f.head.end()) return f.head;
        if (f.tail != null && f.tail.offset <= t && t < f.tail.end()) return f.tail;
        return null;
    }

    static final class Edge {
        double depthDb, distSec, stepDb = Double.NaN, modd = Double.NaN;
        double dipT, tonalBefore, tonalAfter;
        boolean hasStep, hasModd;
    }

    static Edge edge(Track tr, double t) {
        Edge e = dipEdge(tr, t);
        if (e == null) return null;
        fillEdge(tr, t, e);
        return e;
    }

    /** Dip features only (cheap: env track only): depth, distance, dip time. Null outside the track. */
    static Edge dipEdge(Track tr, double t) {
        if (tr == null || tr.env == null || tr.env.length == 0 || tr.n <= 0) return null;
        double sr = Track.SR;
        if (!(tr.offset <= t && t < tr.offset + tr.n / sr)) return null;
        Edge e = new Edge();
        // Dip: quietest env frame in [t-4, t+4] vs median of [t-15, t+15].
        int i0 = Math.max(0, (int) Math.floor((t - EDGE_WIN_SEC - tr.offset) * ENV_FPS));
        int i1 = Math.min(tr.env.length, (int) Math.ceil((t + EDGE_WIN_SEC - tr.offset) * ENV_FPS));
        if (i1 - i0 < 2) return null;
        int k = i0;
        for (int i = i0 + 1; i < i1; i++) {
            if ((tr.env[i] & 0xFF) > (tr.env[k] & 0xFF)) k = i;
        }
        double peak = (tr.env[k] & 0xFF);
        e.dipT = tr.offset + k / (double) ENV_FPS;
        e.distSec = e.dipT - t;
        e.depthDb = peak - medianEnv(tr.env, tr.offset, t - BASE_SEC, t + BASE_SEC);
        return e;
    }

    /** Level step, modulation and tonal features (reads the signal): completes {@link #dipEdge}. */
    static void fillEdge(Track tr, double t, Edge e) {
        // Level step: median env [t, t+3] minus median env [t-3, t].
        double after = medianEnv(tr.env, tr.offset, t, t + SIDE_SEC);
        double before = medianEnv(tr.env, tr.offset, t - SIDE_SEC, t);
        e.hasStep = !Double.isNaN(after) && !Double.isNaN(before);
        if (e.hasStep) e.stepDb = after - before;
        // Modulation + tonal from signal blocks before/after.
        float[] sb = samples(tr, t - SIDE_SEC, t);
        float[] sa = samples(tr, t, t + SIDE_SEC);
        double mb = modIndex(sb), ma = modIndex(sa);
        e.hasModd = !Double.isNaN(mb) && !Double.isNaN(ma);
        if (e.hasModd) e.modd = ma - mb;
        e.tonalBefore = tonalPeak(sb);
        e.tonalAfter = tonalPeak(sa);
    }

    static double medianEnv(byte[] env, double offset, double a, double b) {
        int i0 = Math.max(0, (int) Math.floor((a - offset) * ENV_FPS));
        int i1 = Math.min(env.length, (int) Math.ceil((b - offset) * ENV_FPS));
        if (i1 - i0 < 1) return Double.NaN;
        double[] v = new double[i1 - i0];
        for (int i = i0; i < i1; i++) v[i - i0] = env[i] & 0xFF;
        java.util.Arrays.sort(v);
        int n = v.length;
        return n % 2 == 1 ? v[n / 2] : 0.5 * (v[n / 2 - 1] + v[n / 2]);
    }

    static float[] samples(Track tr, double a, double b) {
        int i0 = Math.max(0, (int) Math.floor((a - tr.offset) * Track.SR));
        int i1 = Math.min(tr.n, (int) Math.ceil((b - tr.offset) * Track.SR));
        if (i1 - i0 < Track.SR) return null; // need ~1 s, like the offline scorer
        float[] x = new float[i1 - i0];
        for (int i = i0; i < i1; i++) x[i - i0] = tr.sampleAt(i);
        return x;
    }

    /** Syllabic-modulation index: std/mean of 20 ms frame energies. NaN when short. */
    static double modIndex(float[] x) {
        if (x == null || x.length < Track.SR) return Double.NaN;
        int frames = x.length / ENV_SAMPLES;
        if (frames < 2) return Double.NaN;
        double sum = 0;
        double[] e = new double[frames];
        for (int j = 0; j < frames; j++) {
            double s = 0;
            for (int i = j * ENV_SAMPLES, end = i + ENV_SAMPLES; i < end; i++) {
                s += (double) x[i] * x[i];
            }
            e[j] = s / ENV_SAMPLES;
            sum += e[j];
        }
        double mean = sum / frames;
        if (!(mean > 0)) return Double.NaN;
        double v = 0;
        for (double ej : e) v += (ej - mean) * (ej - mean);
        return Math.sqrt(v / frames) / mean;
    }

    /** Normalized autocorrelation peak over lags 4..50 (first 1 s block). */
    static double tonalPeak(float[] x) {
        if (x == null || x.length < Track.SR) return Double.NaN;
        int n = Math.min(x.length, Track.SR);
        double mean = 0;
        for (int i = 0; i < n; i++) mean += x[i];
        mean /= n;
        double e0 = 0;
        for (int i = 0; i < n; i++) {
            double d = x[i] - mean;
            e0 += d * d;
        }
        if (!(e0 > 0)) return 0.0;
        double best = 0;
        for (int lag = TONAL_MIN_LAG; lag <= TONAL_MAX_LAG; lag++) {
            double s = 0;
            for (int i = 0; i + lag < n; i++) s += (x[i] - mean) * (x[i + lag] - mean);
            if (s / e0 > best) best = s / e0;
        }
        return Math.max(0.0, Math.min(1.0, best));
    }

    static Result decide(String kind, double dbS, double dbE, Edge s, Edge e) {
        return decide(kind, dbS, dbE, s, e, true);
    }

    /** {@code allowWaive} false: the file-start waiver never applies (a searched position is not the file start). */
    static Result decide(String kind, double dbS, double dbE, Edge s, Edge e, boolean allowWaive) {
        String feats = "sDip=" + f1(s.depthDb) + "dB@" + signed(s.distSec) + "s"
                + " sStep=" + (s.hasStep ? f1(s.stepDb) : "na")
                + " eDip=" + f1(e.depthDb) + "dB@" + signed(e.distSec) + "s"
                + " eStep=" + (e.hasStep ? f1(e.stepDb) : "na")
                + " eModd=" + (e.hasModd ? f2(e.modd) : "na")
                + " sTon=" + f2(s.tonalAfter) + " eTon=" + f2(e.tonalBefore);
        boolean waived = allowWaive && dbS < ZERO_START_WAIVE_SEC;
        boolean startOk = waived
                || (s.depthDb >= DIP_MIN_DB && Math.abs(s.distSec) <= DIP_TOL_SEC
                        && s.hasStep && s.stepDb <= START_STEP_MAX_DB);
        boolean endOk = e.depthDb >= DIP_MIN_DB && Math.abs(e.distSec) <= DIP_TOL_SEC
                && e.hasModd && e.modd >= END_MODD_MIN
                && (!waived || (e.hasStep && e.stepDb >= 0.0));
        boolean ok = startOk && endOk;
        if (ok) return new Result(true, s.dipT, e.dipT, feats);
        return new Result(false, s.dipT, e.dipT, "reject " + feats);
    }

    static String f1(double v) {
        if (Double.isNaN(v)) return "na";
        return String.format(java.util.Locale.US, "%.1f", v);
    }

    static String f2(double v) {
        if (Double.isNaN(v)) return "na";
        return String.format(java.util.Locale.US, "%.2f", v);
    }

    static String signed(double v) {
        if (Double.isNaN(v)) return "na";
        return (v >= 0 ? "+" : "") + String.format(java.util.Locale.US, "%.1f", v);
    }
}

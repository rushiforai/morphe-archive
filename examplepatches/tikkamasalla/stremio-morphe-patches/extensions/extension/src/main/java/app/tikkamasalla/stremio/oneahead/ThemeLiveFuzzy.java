package app.tikkamasalla.stremio.oneahead;

/**
 * SP-75 P2 live-action locate: finds a cached theme song inside the playing episode's head with
 * Chromaprint codes and auto-skips it. Pure Java, no Android, no I/O: callers supply codes and
 * silence masks, this class applies the plan gate, the matched-subspan edges, the Plex-confirm
 * rule and the playhead handover. The numbers below are the approved p4 gate (diag75p4 gate4.py):
 * span >= 15.0 s, core >= 4.5 s, span-mean <= 10, hi-share >= 0.30, uniqueness (a second passing
 * lag more than 30 s away refuses), pads +2.0/-3.0 s, skip refused below 10 s.
 */
public final class ThemeLiveFuzzy {
    private ThemeLiveFuzzy() {}

    /** Nominal seconds per Chromaprint code (hop 1365 at 11025 Hz). */
    public static final double HOP_S = ChromaPrint.SECONDS_PER_CODE;
    /** Gate: matched span (expanded) at least this long (s). */
    public static final double SPAN_MIN_S = 15.0;
    /** Gate: longest core run (smoothed <= 10 over audible pairs) at least this long (s). */
    public static final double CORE_MIN_S = 4.5;
    /** Gate: mean differing bits over the matched subspan at most this. */
    public static final double SPAN_MEAN_MAX = 10.0;
    /** Gate: share of the matched subspan with at most 8 differing bits at least this. */
    public static final double HI_MIN = 0.30;
    /** Uniqueness second-peak gate: span at least this (s); core/mean/hi as the main gate. */
    public static final double LOOSE_SPAN_S = 12.0;
    /** Uniqueness separation: a second passing lag at least this far away (s) refuses. */
    public static final double UNI_SEP_S = 30.0;
    /** Centered smoothing width over frame distances (diag75p4: w=12, sm[i]=mean(raw[i-6..i+5])). */
    public static final int SMOOTH_W = 12;
    /** Smoothed-distance ceiling of the core run (diag T_CORE). */
    public static final double T_CORE = 10.0;
    /** Smoothed-distance ceiling of the expansion (diag T_EXPAND). */
    public static final double T_EXPAND = 13.0;
    /** Frame distance counted as near-identical (diag hi). */
    public static final int HI_BITS = 8;
    /** Skip starts this far into the matched music (diag PAD_S). */
    public static final double PAD_START_S = 2.0;
    /** Skip ends this far before the matched music ends (diag PAD_E). */
    public static final double PAD_END_S = 3.0;
    /** A skip shorter than this (s) is refused (never a sliver). */
    public static final double MIN_SKIP_S = 10.0;
    /** Handover lead: publish only when the playhead is at least this far before the skip start. */
    public static final double LEAD_S = 2.0;
    /** A passing televisiontunes match overlapping the Plex skip by at least this (s) confirms it. */
    public static final double CONFIRM_OVERLAP_S = 5.0;
    /** Candidate lags kept per clip (best-first): winner + uniqueness field. */
    public static final int CAND_K = 4;

    /** Codes spanned by the uniqueness separation, at least 1. */
    public static int uniGapCodes() {
        return Math.max(1, (int) Math.round(UNI_SEP_S / HOP_S));
    }

    /** True when the mask says frame i is silent (null/short mask: nothing is silent past its end). */
    static boolean silAt(boolean[] sil, int i) {
        return sil != null && i >= 0 && i < sil.length && sil[i];
    }

    /**
     * Centered smoothing of the frame distances with an even width, matching
     * {@code numpy.convolve(raw, ones(W)/W, mode='same')}: for W=12, out[i] is the mean of
     * raw[i-6..i+5], zero-padded past the ends (always divided by W). ('same' with an even
     * kernel takes full[(W-1)//2:(W-1)//2+n], i.e. 6 frames behind and 5 ahead.)
     */
    static double[] smooth(int[] raw) {
        int n = raw.length, w = SMOOTH_W, back = w / 2, ahead = w - 1 - back;
        double[] sm = new double[n];
        for (int i = 0; i < n; i++) {
            long sum = 0;
            for (int j = i - back; j <= i + ahead; j++) {
                if (j >= 0 && j < n) sum += raw[j];
            }
            sm[i] = sum / (double) w;
        }
        return sm;
    }

    /** Matched subspan of the clip at one lag: longest audible core run, expanded while near. */
    public static final class Span {
        /** False when no audible core run exists at this lag. */
        public final boolean ok;
        /** Core run [b0..b1] and expanded matched span [a0..a1], clip-relative code indexes. */
        public final int a0, a1;
        /** Expanded span (s), longest core run (s), span raw-mean, hi share (raw <= 8). */
        public final double spanS, coreS, mean, hi;
        Span(boolean ok, int a0, int a1, double spanS, double coreS, double mean, double hi) {
            this.ok = ok; this.a0 = a0; this.a1 = a1;
            this.spanS = spanS; this.coreS = coreS; this.mean = mean; this.hi = hi;
        }
    }

    /**
     * Walks {@link ChromaMatch#frameDistances} at one lag over the matched span only (diag
     * lib4.matched_span with use_rms=True, centered, expand): silent pairs break runs and never
     * bound the span. Never throws; !ok when no audible core run exists.
     */
    public static Span spanAt(int[] clip, boolean[] clipSil, int[] head, boolean[] headSil, int lag) {
        if (clip == null || head == null || clip.length == 0
                || lag < 0 || lag > head.length - clip.length) {
            return new Span(false, -1, -1, 0.0, 0.0, 99.0, 0.0);
        }
        int lc = clip.length;
        int[] raw = new int[lc];
        for (int j = 0; j < lc; j++) raw[j] = Integer.bitCount(clip[j] ^ head[lag + j]);
        double[] sm = smooth(raw);
        boolean[] good = new boolean[lc];
        for (int j = 0; j < lc; j++) good[j] = !silAt(headSil, lag + j) && !silAt(clipSil, j);
        int b0 = -1, b1 = -1, cur = -1;
        for (int j = 0; j <= lc; j++) {
            boolean v = j < lc && sm[j] <= T_CORE && good[j];
            if (v && cur < 0) cur = j;
            if (!v && cur >= 0) {
                if (b0 < 0 || j - cur > b1 - b0) { b0 = cur; b1 = j - 1; }
                cur = -1;
            }
        }
        if (b0 < 0) return new Span(false, -1, -1, 0.0, 0.0, 99.0, 0.0);
        int a0 = b0, a1 = b1;
        while (a0 > 0 && sm[a0 - 1] <= T_EXPAND && good[a0 - 1]) a0--;
        while (a1 < lc - 1 && sm[a1 + 1] <= T_EXPAND && good[a1 + 1]) a1++;
        long sum = 0;
        int hi = 0;
        for (int j = a0; j <= a1; j++) {
            sum += raw[j];
            if (raw[j] <= HI_BITS) hi++;
        }
        int len = a1 - a0 + 1;
        return new Span(true, a0, a1, len * HOP_S, (b1 - b0 + 1) * HOP_S,
                sum / (double) len, hi / (double) len);
    }

    /** Gate check with a span floor: span >= floor, core >= 4.5, mean <= 10, hi >= 0.30. */
    public static boolean passes(Span s, double spanFloorS) {
        return s != null && s.ok && s.spanS >= spanFloorS && s.coreS >= CORE_MIN_S
                && s.mean <= SPAN_MEAN_MAX && s.hi >= HI_MIN;
    }

    /** One clip-vs-head decision: the winning lag, its span, and the uniqueness runner-up. */
    public static final class Match {
        public final boolean pass;
        /** "pass", "no-lag", "gate-fail" or "multi-peak". */
        public final String why;
        /** Winning lag in head codes (0 when none). */
        public final int lag;
        /** Episode-clock offset of the clip's code 0 (s): lag * HOP_S. */
        public final double offsetS;
        public final Span span;
        /** Runner-up lag (codes) and its span; span null when no runner-up was gated. */
        public final int secondLag;
        public final Span second;
        Match(boolean pass, String why, int lag, Span span, int secondLag, Span second) {
            this.pass = pass; this.why = why; this.lag = lag;
            this.offsetS = lag * HOP_S; this.span = span;
            this.secondLag = secondLag; this.second = second;
        }
    }

    /**
     * Full gate for one clip: winning candidate lag by lowest windowed mean (ties: smaller lag,
     * the {@link ChromaMatch#candidateLags} contract), {@link #spanAt} at the winner, then the
     * uniqueness walk (a second lag passing the loose gate more than 30 s away refuses).
     * The window is the whole clip, so lag scores are full-overlap audible means like the
     * diag slide. Never throws.
     */
    public static Match match(int[] clip, boolean[] clipSil, int[] head, boolean[] headSil) {
        try {
            if (clip == null || head == null || clip.length == 0 || head.length < clip.length) {
                return new Match(false, "no-lag", 0,
                        new Span(false, -1, -1, 0.0, 0.0, 99.0, 0.0), 0, null);
            }
            int[] lags = ChromaMatch.candidateLags(clip, clipSil, head, headSil,
                    CAND_K, uniGapCodes(), clip.length);
            if (lags == null || lags.length == 0) {
                return new Match(false, "no-lag", 0,
                        new Span(false, -1, -1, 0.0, 0.0, 99.0, 0.0), 0, null);
            }
            Span first = spanAt(clip, clipSil, head, headSil, lags[0]);
            if (!passes(first, SPAN_MIN_S)) {
                return new Match(false, "gate-fail", lags[0], first, 0, null);
            }
            for (int k = 1; k < lags.length; k++) {
                if (Math.abs(lags[k] - lags[0]) * HOP_S < UNI_SEP_S) continue;
                Span s2 = spanAt(clip, clipSil, head, headSil, lags[k]);
                if (passes(s2, LOOSE_SPAN_S)) {
                    return new Match(false, "multi-peak", lags[0], first, lags[k], s2);
                }
            }
            return new Match(true, "pass", lags[0], first, 0, null);
        } catch (RuntimeException bad) {
            return new Match(false, "no-lag", 0,
                    new Span(false, -1, -1, 0.0, 0.0, 99.0, 0.0), 0, null);
        }
    }

    /**
     * Skip edges from the MATCHED subspan only: [offset + a0*H + 2.0, offset + a1*H - 3.0],
     * a1 inclusive. Null when the skip would be below 10 s. Never offset + raw clip length.
     */
    public static double[] edges(double offsetS, int a0, int a1) {
        double s0 = offsetS + a0 * HOP_S + PAD_START_S;
        double s1 = offsetS + a1 * HOP_S - PAD_END_S;
        if (!(s1 - s0 >= MIN_SKIP_S)) return null;
        return new double[]{s0, s1};
    }

    /** Overlap of two ranges in seconds (0 when either is empty or they do not touch). */
    public static double overlap(double a0, double a1, double b0, double b1) {
        if (!(a1 > a0) || !(b1 > b0)) return 0.0;
        return Math.max(0.0, Math.min(a1, b1) - Math.max(a0, b0));
    }

    /**
     * A passing televisiontunes match confirms the Plex skip when it overlaps it by at least 5 s
     * (diag75p4 gate4: same intro, publish Plex); below 5 s it is a conflicting second intro and
     * the whole decision refuses. Never throws.
     */
    public static boolean tvtConfirms(double plexS0, double plexS1, double tvtS0, double tvtS1) {
        return overlap(plexS0, plexS1, tvtS0, tvtS1) >= CONFIRM_OVERLAP_S;
    }

    /**
     * Handover: publish only when the playhead sits at least 2 s before the skip start; an
     * unknown playhead (negative/NaN) drops: with no lead proven the remainder rule cannot run.
     */
    public static boolean publishDue(double playheadS, double skipStartS) {
        return Double.isFinite(playheadS) && Double.isFinite(skipStartS) && playheadS >= 0
                && playheadS < skipStartS - LEAD_S;
    }

    /** Formats a span bound pair for the locate line (one decimal, - for none). */
    static String spanStr(Match m) {
        if (m == null || m.span == null || !m.span.ok) return "0.0-0.0";
        return String.format(java.util.Locale.US, "%.1f-%.1f",
                m.offsetS + m.span.a0 * HOP_S, m.offsetS + m.span.a1 * HOP_S);
    }

    /**
     * The one log line per evaluated clip:
     * {@code sp75 locate show=<imdb> ep=<S:E> clip=<plex|tvt> span=<s>-<e> core=<n> mean=<x> hi=<x>
     * decision=<publish|drop:reason> ms=<n>}. Unexpanded spans log 0.0-0.0 with core 0.0.
     */
    public static String locateLine(String imdb, String epTag, String clipKind, Match m,
                                    String decision, long ms) {
        String span = "0.0-0.0", core = "0.0", mean = "99.0", hi = "0.00";
        if (m != null && m.span != null && m.span.ok) {
            span = spanStr(m);
            core = String.format(java.util.Locale.US, "%.1f", m.span.coreS);
            mean = String.format(java.util.Locale.US, "%.1f", m.span.mean);
            hi = String.format(java.util.Locale.US, "%.2f", m.span.hi);
        }
        return "sp75 locate show=" + (imdb == null ? "" : imdb) + " ep=" + (epTag == null ? "" : epTag)
                + " clip=" + (clipKind == null ? "none" : clipKind) + " span=" + span + " core=" + core
                + " mean=" + mean + " hi=" + hi + " decision=" + decision + " ms=" + ms;
    }

    /** SP-309: strict solo TelevisionTunes gate (verified 4/4 full wins, 0 false positives on 9-show bench). */
    public static final double SOLO_TVT_CORE_MIN_S = 12.0;
    public static final double SOLO_TVT_MEAN_MAX = 9.0;
    public static final double SOLO_TVT_HI_MIN = 0.45;
    public static final double SOLO_TVT_MIN_LEN_S = 15.0;
    public static final double SOLO_TVT_MAX_LEN_S = 135.0;

    /** SP-309: true when a solo TelevisionTunes Chromaprint match clears the strict zero-FP gate. */
    public static boolean soloTvtPass(Match m, double[] edges) {
        if (m == null || !m.pass || m.span == null || edges == null || edges.length < 2) return false;
        double len = edges[1] - edges[0];
        if (!Double.isFinite(len) || len < SOLO_TVT_MIN_LEN_S || len > SOLO_TVT_MAX_LEN_S) return false;
        return m.span.coreS >= SOLO_TVT_CORE_MIN_S
                && m.span.mean <= SOLO_TVT_MEAN_MAX
                && m.span.hi >= SOLO_TVT_HI_MIN;
    }

    /**
     * SP-309: when a confirming TelevisionTunes clip covers a substantially longer full opening
     * (up to 135 s) than Plex's 30 s preview stub, promote to the full-length TelevisionTunes span.
     */
    public static double[] sp309ChooseSpan(double[] plexSkip, double[] tvtSkip) {
        if (tvtSkip == null || tvtSkip.length < 2) return plexSkip;
        double tLen = tvtSkip[1] - tvtSkip[0];
        if (!Double.isFinite(tLen) || tLen < MIN_SKIP_S || tLen > SOLO_TVT_MAX_LEN_S) return plexSkip;
        if (plexSkip == null || plexSkip.length < 2) return tvtSkip;
        if (!tvtConfirms(plexSkip[0], plexSkip[1], tvtSkip[0], tvtSkip[1])) return plexSkip;
        double pLen = plexSkip[1] - plexSkip[0];
        if (tLen > pLen + 5.0) return tvtSkip;
        return plexSkip;
    }
}

package app.tikkamasalla.stremio.liveear;

import app.tikkamasalla.stremio.oneahead.Correlator;
import app.tikkamasalla.stremio.oneahead.Detector;
import app.tikkamasalla.stremio.oneahead.EpisodeFeatures;
import app.tikkamasalla.stremio.oneahead.OneAheadStores;
import app.tikkamasalla.stremio.oneahead.Track;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.zip.CRC32;

/**
 * Season template for listen-while-playing matching.
 *
 * <p>When two episodes of a season have stored windows and the pairwise matcher agrees on an
 * intro (and separately on a credits) segment within 1 s, the agreed span's features are cut
 * into a template: a CORE (the part common to both episodes) and an optional SUFFIX (a part
 * present in only one, e.g. a sponsor card). Templates live in the same features directory as
 * episode windows, so the existing 300 MB LRU cap covers them; each is intro-length
 * (about 4 KB/s int8, so a 90 s theme is about 0.36 MB).
 *
 * <p>At most 2 intro templates per season (alternating themes): a new build that agrees with
 * an existing slot refreshes it, otherwise it takes a free slot, otherwise it replaces the
 * oldest file.
 */
public final class LiveEarTemplate {
    public static final String TYPE_INTRO = "intro";
    public static final String TYPE_CREDITS = "credits";
    public static final int MAX_INTRO_SLOTS = 2;
    public static final int MAX_CREDITS_SLOTS = 1;
    /** Pairwise agreement bar for the build (both edges, seconds). */
    public static final double AGREE_SEC = 1.0;
    /** Build-time candidate gates: the detector's loose tier. Recall lives here;
     * precision is enforced at match time by the tightened live gates. */
    public static final double BUILD_NCC = 0.65;
    public static final double BUILD_DENS = 0.70;
    /** Pieces of one shared segment merge across gaps up to this (detector slotGap). */
    public static final double MERGE_GAP = 25.0;
    /** Shortest piece entering a merged group (Correlator MIN_STRETCH). */
    public static final double PIECE_MIN = 4.0;
    public static final double INTRO_MIN = 10.0;
    public static final double INTRO_MAX = 240.0;
    public static final double CRED_MIN = 20.0;
    public static final double CRED_MAX = 700.0;
    /** Suffix shorter than this is dropped (edge wobble, not a sponsor card). */
    public static final double SUFFIX_MIN = 2.0;

    /** Why the last build returned null (log line material, never null). */
    public static String lastWhy = "";

    /**
     * Pacing hook for the multi-second template build (live-ear thread): {@link #pause}
     * returns false to continue, true to abort. The budget owner (LiveEar) sets this to
     * its fold-and-sleep function; the default never aborts so results are byte-for-byte
     * the same as before. Checked between pair comparisons and between the other
     * multi-second build steps; on abort the build returns null ("not built yet") with
     * {@link #aborted} set and no partial template stored.
     */
    public interface Pacer {
        boolean pause();
    }

    /** Current pacing hook (default: never abort). Set by the budget owner. */
    public static volatile Pacer pacer = () -> false;

    /**
     * True when the last build returned null because {@link #pacer} asked to stop.
     * Cleared at each build entry; the seeder must not cache an aborted attempt as failed
     * (the next poll resumes or restarts the build).
     */
    public static volatile boolean aborted;

    /** Cumulative wall-clock ms spent building the last completed template (across any pacer resumes). */
    static volatile long lastBuildMs;
    /** SP-142: count of template builds satisfied from the persisted disk cache / fast reuse (0 pairwise FFTs). */
    static volatile int cacheHits;
    /** Minimum whole-core NCC to fast-confirm that a stored full-coverage template already matches episode N+1. */
    static final double FAST_REUSE_NCC = 0.72;

    private static final Object BUILD_LOCK = new Object();

    private static final class CachedPair {
        final Detector.Cand[] cands; final double[] frac;
        CachedPair(Detector.Cand[] c, double[] f) { cands = c; frac = f; }
    }
    private static final class DetProgress {
        final String key, pairKey;
        final java.util.Map<String, CachedPair> pairs = new java.util.concurrent.ConcurrentHashMap<>();
        volatile boolean hintsDone, done;
        volatile java.util.Map<String, double[]> hints;
        volatile String doneWhy = "";
        volatile long elapsedMs;
        DetProgress(String k, String pk) { key = k; pairKey = pk; }
    }
    private static final class PairProgress {
        final String key;
        volatile int nextIdx;
        volatile Template best;
        volatile EpisodeFeatures[] bestPair;
        volatile String lastWhy = "";
        volatile long elapsedMs;
        PairProgress(String k) { key = k; }
    }
    private static volatile DetProgress detProg;
    private static volatile PairProgress pairProg;

    /** Drop any in-flight incremental template build state. */
    static void clearProgress() { detProg = null; pairProg = null; }

    private static String pairBuildKey(List<EpisodeFeatures> seasonEps, EpisodeFeatures premiere,
                                       java.util.Map<String, java.util.List<double[]>> gapsById) {
        List<EpisodeFeatures> eps = seasonEps.size() > 5 ? seasonEps.subList(0, 5) : seasonEps;
        StringBuilder kb = new StringBuilder(epKey(premiere)).append('|').append(gapsKey(gapsById, premiere));
        for (EpisodeFeatures e : eps) kb.append(';').append(epKey(e)).append(':').append(gapsKey(gapsById, e));
        return kb.toString();
    }

    private static String epKey(EpisodeFeatures e) {
        return e == null ? "null" : e.id + ":" + e.fileSize + ":" + e.headHash + ":" + (e.head == null ? 0 : e.head.n);
    }

    private static String gapsKey(java.util.Map<String, java.util.List<double[]>> gapsById, EpisodeFeatures e) {
        java.util.List<double[]> g = gapsFor(gapsById, e);
        if (g.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (double[] r : g) if (r != null && r.length >= 2) sb.append(Math.round(r[0] * 10)).append('-').append(Math.round(r[1] * 10)).append(',');
        return sb.toString();
    }

    private static Detector.Cand copyCand(Detector.Cand c, int refIndex) {
        Detector.Cand n = new Detector.Cand();
        n.ref = refIndex; n.start = c.start; n.end = c.end; n.ncc = c.ncc; n.density = c.density;
        n.off = c.off; n.eofTarget = c.eofTarget; n.eofRef = c.eofRef;
        n.q75 = c.q75; n.mel = c.mel; n.hcov = c.hcov;
        n.clipStart = c.clipStart; n.clipEnd = c.clipEnd;
        n.anchor = c.anchor; n.hash = c.hash; n.xlang = c.xlang;
        return n;
    }

    /**
     * Checks {@link #pacer}: on abort sets {@link #aborted} and {@link #lastWhy} and
     * returns true. Never throws. Package-visible so the match seeder can pace its own loop.
     */
    public static boolean shouldAbort() {
        try {
            Pacer p = pacer;
            if (p != null && p.pause()) {
                aborted = true;
                lastWhy = "aborted";
                return true;
            }
        } catch (RuntimeException bad) {
            // fail-soft: a broken pacer never aborts the build
        }
        return false;
    }

    private LiveEarTemplate() {
    }

    /** One stored template: core track plus optional suffix track (null when absent). */
    public static final class Template {
        public final String season;
        public final String type;
        public final int slot;
        public final Track core;
        public final Track suffix;
        public final double agreeNcc;
        /**
         * How many full-coverage episodes support this core (no unheard gap inside
         * it). A gappy build may confirm the core but never raises this number.
         */
        public final int support;
        /**
         * Estimated seconds from the true segment start to the core start (cold-open or
         * title card before the shared theme). The matcher reports start = corePos - leadIn.
         * 0 when no common silence edge was found (then the report starts at the core).
         */
        public final double leadIn;
        /** Audio before/after the core sharing the fixed lag (edge extension); null when absent. */
        public final Track pre;
        public final Track post;
        /**
         * Provenance: this template was seeded from the lookahead's head-pass neighbour
         * episodes ("source=lookahead-heads refs=N"), 0 when built any other way. Persisted
         * in the id (" lhN") so the poll keeps trying the normal multi-episode seed, which
         * replaces this template when it exists.
         */
        public final int lookaheadRefs;

        Template(String season, String type, int slot, Track core, Track suffix, double agreeNcc, double leadIn) {
            this(season, type, slot, core, suffix, agreeNcc, leadIn, null, null, 2);
        }

        Template(String season, String type, int slot, Track core, Track suffix, double agreeNcc,
                 double leadIn, Track pre, Track post) {
            this(season, type, slot, core, suffix, agreeNcc, leadIn, pre, post, 2);
        }

        Template(String season, String type, int slot, Track core, Track suffix, double agreeNcc,
                 double leadIn, Track pre, Track post, int support) {
            this(season, type, slot, core, suffix, agreeNcc, leadIn, pre, post, support, 0);
        }

        Template(String season, String type, int slot, Track core, Track suffix, double agreeNcc,
                 double leadIn, Track pre, Track post, int support, int lookaheadRefs) {
            this.season = season;
            this.type = type;
            this.slot = slot;
            this.core = core;
            this.suffix = suffix;
            this.agreeNcc = agreeNcc;
            this.leadIn = leadIn;
            this.support = Math.max(0, support);
            this.pre = (pre != null && pre.n > 0) ? pre : null;
            this.post = (post != null && post.n > 0) ? post : null;
            this.lookaheadRefs = Math.max(0, lookaheadRefs);
        }

        /** The same template marked as seeded from the lookahead's head-pass neighbours. */
        Template withLookaheadHeads(int refs) {
            return new Template(season, type, slot, core, suffix, agreeNcc, leadIn, pre, post,
                    support, refs);
        }

        /** The same template with its support capped (button-only: it cannot skip alone). */
        Template withSupportCap(int cap) {
            if (support <= cap) return this;
            return new Template(season, type, slot, core, suffix, agreeNcc, leadIn, pre, post,
                    cap, lookaheadRefs);
        }

        public double start() {
            return core.offset;
        }

        public double end() {
            return core.offset + core.n / (double) Track.SR;
        }

        public double length() {
            return core.n / (double) Track.SR;
        }

        public boolean hasSuffix() {
            return suffix != null && suffix.n > 0;
        }

        public boolean hasPre() {
            return pre != null && pre.n > 0;
        }

        public boolean hasPost() {
            return post != null && post.n > 0;
        }

        public double preSec() {
            return hasPre() ? pre.n / (double) Track.SR : 0;
        }

        public double postSec() {
            return hasPost() ? post.n / (double) Track.SR : 0;
        }

        EpisodeFeatures toFeatures() {
            Track tail = hasSuffix() ? suffix : core.slice(0, 0);
            Track head = core;
            double wPre = 0, wPost = 0;
            // Persist the extension alongside the core: [pre][core][post] contiguous,
            // with the split points in the id (old templates without them load core-only).
            if (hasPre() || hasPost()) {
                Track packed = concatTracks(pre, core, post);
                if (packed != null) {
                    head = packed;
                    wPre = preSec();
                    wPost = postSec();
                }
            }
            CRC32 crc = new CRC32();
            byte[] q = coreQ8(head);
            crc.update(q, 0, q.length);
            long hash = crc.getValue();
            String id = season + " live-" + type + "_" + slot + " lin" + Math.round(leadIn * 1000.0)
                    + " pre" + Math.round(wPre * 1000.0) + " post" + Math.round(wPost * 1000.0)
                    + (lookaheadRefs > 0 ? " lh" + lookaheadRefs : "")
                    + " sup" + support;
            return new EpisodeFeatures(id, coreBytes(head), hash,
                    null, head.end(), 0, false, head, tail);
        }

        private static byte[] coreQ8(Track t) {
            if (t == null || t.n == 0) return new byte[0];
            byte[] out = new byte[t.n];
            for (int i = 0; i < t.n; i++) out[i] = (byte) Math.max(-127, Math.min(127, Math.round(t.sampleAt(i) / t.quantStep())));
            return out;
        }

        private static long coreBytes(Track t) {
            return t.bits() == 16 ? 2L * t.n : t.bits() == 32 ? 4L * t.n : (long) t.n;
        }
    }

    /** Season of a bench id (show_s01e02 -&gt; show_s01) or a Stremio video id (tt..:s:e -&gt; tt..:s). */
    public static String seasonOf(String videoId) {
        if (videoId == null || videoId.isEmpty()) return "";
        if (videoId.contains(":") && !videoId.contains("_s")) {
            int at = videoId.lastIndexOf(':');
            if (at > 0) return videoId.substring(0, at);
            return videoId;
        }
        int at = videoId.lastIndexOf("_s");
        if (at >= 0) {
            String rest = videoId.substring(at + 2);
            int e = rest.indexOf('e');
            if (e > 0) {
                String season = rest.substring(0, e), ep = rest.substring(e + 1);
                if (season.matches("[0-9]+") && ep.matches("[0-9]+.*")) return videoId.substring(0, at) + "_s" + season;
            }
        }
        return videoId;
    }

    /** Build an intro template from two stored episode windows; null with {@link #lastWhy} set. */
    public static Template buildIntro(EpisodeFeatures a, EpisodeFeatures b) {
        return build(a, b, true, null, null);
    }

    /** Gap-aware intro build: unheard spans of each episode (file clock, may be null = full). */
    public static Template buildIntro(EpisodeFeatures a, EpisodeFeatures b,
                                      java.util.List<double[]> gapsA, java.util.List<double[]> gapsB) {
        return build(a, b, true, gapsA, gapsB);
    }

    /** Build a credits template from two stored episode windows; null with {@link #lastWhy} set. */
    public static Template buildCredits(EpisodeFeatures a, EpisodeFeatures b) {
        return build(a, b, false, null, null);
    }

    /** Gap-aware credits build: unheard spans of each episode (file clock, may be null = full). */
    public static Template buildCredits(EpisodeFeatures a, EpisodeFeatures b,
                                        java.util.List<double[]> gapsA, java.util.List<double[]> gapsB) {
        return build(a, b, false, gapsA, gapsB);
    }

    // ---- step-3 sanity gates for short head cores (reject logo stings/recaps, keep real intros) ----

    /** Head cores shorter than this must pass all four short gates. */
    public static final double SHORT_MAX_SEC = 18.0;
    /** Gate 1: strict agreement floor (the loose 0.65 tier never passes under 18 s). */
    public static final double SHORT_NCC_MIN = 0.80;
    public static final double SHORT_DENS_MIN = 0.75;
    /** Gate 2: silence trough depth above the core median and minimum run. */
    public static final double SHORT_TROUGH_DB = 20.0;
    public static final double SHORT_TROUGH_MIN_SEC = 0.10;
    /** Gate 2 passes with at least this many of the 4 edge checks (file start counts). */
    public static final int SHORT_TROUGHS_NEED = 3;
    /** Gate 3: mono pause-fraction ceiling inside the core (cenv absent on LiveEar tracks). */
    public static final double SHORT_PAUSE_MAX = 0.40;
    /** Gate 4: the core audio must reappear in the season premiere at this NCC. */
    public static final double SHORT_PREM_NCC = 0.80;
    /**
     * A season with no stored premiere (the viewer started mid-season). Gate 4 guarded one measured
     * case: a cue that recurs in later episodes but is not the title (Mandalorian 13.7 s and 18-23 s
     * cues; the third-episode fallback cut story in 4 episodes, live-ear-step3 REPORT). With no
     * premiere nothing in the audio tells that cue from the title, so the premiere is a witness, not a
     * requirement: a template built without one is "unwitnessed". It is built and stored, the match
     * is deposited, but its support is capped here, so the listener-source rule (support >= 2, or
     * support 1 with another source's intro agreeing on the range) cannot let it skip alone. A
     * premiere stored later gives the next build full support (store keeps the larger count).
     * Gates 1-3 for short cores still apply to every build.
     */
    public static final int UNWITNESSED_SUPPORT_CAP = 1;

    /**
     * Gated intro build: the pairwise core plus all four short-core sanity gates.
     * Gates 1-3 need only the pair; gate 4 needs the season premiere (null rejects
     * short cores: without the premiere a sting shared by later episodes cannot be
     * told from the title — the Mandalorian 13.7 s cue passes every other gate and
     * a third-episode fallback reintroduces its story cuts, proven in measurement).
     * With no premiere stored the build is allowed and the result is unwitnessed (support
     * capped at {@link #UNWITNESSED_SUPPORT_CAP}). Returns null with {@link #lastWhy} set on any failure. The ungated
     * {@link #buildIntro} stays for compatibility/tests.
     */
    public static Template buildIntroGated(EpisodeFeatures a, EpisodeFeatures b,
                                           EpisodeFeatures premiere) {
        return buildIntroGated(a, b, premiere, null, null);
    }

    /** Gap-aware gated intro build (gaps may be null = full coverage). */
    public static Template buildIntroGated(EpisodeFeatures a, EpisodeFeatures b,
                                           EpisodeFeatures premiere,
                                           java.util.List<double[]> gapsA, java.util.List<double[]> gapsB) {
        return buildIntroGated(a, b, premiere, gapsA, gapsB, null);
    }

    /** As above, with the premiere's own unheard spans (null = full coverage): see {@link #witnesses}. */
    public static Template buildIntroGated(EpisodeFeatures a, EpisodeFeatures b,
                                           EpisodeFeatures premiere,
                                           java.util.List<double[]> gapsA, java.util.List<double[]> gapsB,
                                           java.util.List<double[]> premiereGaps) {
        beginBuild(); try { Template t = build(a, b, true, gapsA, gapsB); if (t == null) return null; String why = shortGatesWhy(t, a, b, premiere, premiereGaps); if (why != null) { lastWhy = why; return null; } return unwitnessed(t, premiere, premiereGaps); } finally { endBuild(); }
    }

    /** True when a season premiere with a head window is available as a witness. */
    static boolean hasPremiere(EpisodeFeatures premiere) {
        return premiere != null && premiere.head != null;
    }

    /** True when the premiere has a head and none of its unheard spans overlaps the core [start, end) (a gap there is unknown). */
    static boolean witnesses(EpisodeFeatures premiere, java.util.List<double[]> premiereGaps,
                             double start, double end) {
        return hasPremiere(premiere) && !gapOverlaps(premiereGaps, start, end);
    }

    /** The template with its support capped when no premiere witnesses it (see {@link #UNWITNESSED_SUPPORT_CAP}). */
    static Template unwitnessed(Template t, EpisodeFeatures premiere, java.util.List<double[]> premiereGaps) {
        if (t == null || t.support <= UNWITNESSED_SUPPORT_CAP
                || witnesses(premiere, premiereGaps, t.start(), t.end())) return t;
        return new Template(t.season, t.type, t.slot, t.core, t.suffix, t.agreeNcc, t.leadIn,
                t.pre, t.post, UNWITNESSED_SUPPORT_CAP);
    }

    /** Null when all gates pass, else the rejection reason. Never throws. */
    public static String shortGatesWhy(Template t, EpisodeFeatures a, EpisodeFeatures b,
                                       EpisodeFeatures premiere) {
        return shortGatesWhy(t, a, b, premiere, null);
    }

    /** As above, with the premiere's own unheard spans (null = full coverage). */
    public static String shortGatesWhy(Template t, EpisodeFeatures a, EpisodeFeatures b,
                                       EpisodeFeatures premiere, java.util.List<double[]> premiereGaps) {
        try {
            if (t == null) return "null-template";
            if (!TYPE_INTRO.equals(t.type)) return null;
            double coreLen = t.length();
            // Premiere anchoring applies to every head template (short or long): the
            // season's standard title must be in the premiere (waveform) or the same
            // theme in a different recording (mel). A recurring cue shared by later
            // episodes but absent from the premiere is a sting/recap/score bed, not
            // the title (Mandalorian 13 s and 18-23 s cues are all rejected here).
            String pg0 = premiereGateWhyLong(t, premiere, premiereGaps);
            if (pg0 != null) return pg0;
            if (coreLen >= SHORT_MAX_SEC) return null;
            Track x = a == null ? null : a.head, y = b == null ? null : b.head;
            if (x == null || y == null) return "short-gate null-window";
            // Gate 1: strict whole-span agreement at the best lag (not the loose tier).
            double[] rs = recomputedStats(x, y, t.start(), t.end());
            if (rs[0] < SHORT_NCC_MIN) return "short-gate ncc " + fmt(rs[0]) + "<" + fmt(SHORT_NCC_MIN);
            if (rs[1] < SHORT_DENS_MIN) return "short-gate dens " + fmt(rs[1]) + "<" + fmt(SHORT_DENS_MIN);
            // Gate 2: silence edge near the ends in both build episodes.
            double lagSec = bestLagSec(x, y, t.start(), t.end());
            double ys = t.start() - lagSec, ye = t.end() - lagSec;
            int troughs = 0;
            if (troughOrStart(x, t.start(), t.end(), true)) troughs++;
            if (troughOrStart(y, ys, ye, true)) troughs++;
            if (troughOrStart(x, t.start(), t.end(), false)) troughs++;
            if (troughOrStart(y, ys, ye, false)) troughs++;
            if (troughs < SHORT_TROUGHS_NEED)
                return "short-gate troughs " + troughs + "<" + SHORT_TROUGHS_NEED;
            // Gate 3: not speech-like (mono pause fallback; cenv absent on LiveEar tracks).
            double px = pauseFraction(x, t.start(), t.end());
            double py = pauseFraction(y, ys, ye);
            double pm = Math.max(px, py);
            if (pm > SHORT_PAUSE_MAX)
                return "short-gate pause " + fmt(pm) + ">" + fmt(SHORT_PAUSE_MAX);
            return null;
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /** Gate 4 for long detector cores: premiere waveform >= 0.80, else landmark mel >= 0.70. */
    static String premiereGateWhyLong(Template t, EpisodeFeatures premiere, java.util.List<double[]> premiereGaps) {
        try {
            // No premiere stored, or one of its unheard spans lies over the core: no witness to hold the
            // core against; the caller caps support.
            if (!witnesses(premiere, premiereGaps, t.start(), t.end())) return null;
            // File-start long-title rule (step-3 step 3 refinement): a 30 s+ segment
            // starting within 2.5 s of file start (black leader 0-1 s + fade-in from
            // ~2 s) and shared identically across episodes can only be the opening
            // title (cold opens differ per episode; distributor cards run under 15 s
            // and are caught by logo suppression). This recovers seasons whose
            // premiere carries a divergent extended intro (avatar) while still
            // rejecting mid-file stings (mandalorian 18-23 s cues) and file-start logos.
            if (t.start() <= 2.5 && t.length() >= 30.0) return null;
            double ncc = coreVsHeadNcc(t.core, premiere.head);
            if (ncc >= SHORT_PREM_NCC) return null;
            double mel = coreVsPremiereMel(t.core, premiere.head);
            if (mel >= 0.70) return null;
            return "short-gate premiere long ncc=" + fmt(ncc) + " mel=" + fmt(mel) + " (need 0.80/0.70)";
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /** Landmark melCos of the core against the premiere head at the best hash lag (<0 on no match). */
    public static double coreVsPremiereMel(Track core, Track head) {
        if (core == null || head == null || core.n < 4 * Track.SR) return -1;
        try {
            app.tikkamasalla.stremio.oneahead.Landmark lm = new app.tikkamasalla.stremio.oneahead.Landmark();
            app.tikkamasalla.stremio.oneahead.Landmark.Feat fc = lm.feat(core);
            app.tikkamasalla.stremio.oneahead.Landmark.Feat fh = lm.feat(head);
            app.tikkamasalla.stremio.oneahead.Landmark.Match[] ms = lm.match(core, fc, head, fh, 3, 25);
            if (ms == null || ms.length == 0) return -1;
            double best = -1;
            for (app.tikkamasalla.stremio.oneahead.Landmark.Match m : ms) {
                double v;
                try {
                    v = app.tikkamasalla.stremio.oneahead.Landmark.melCos(fc, fh, m.lagFrames, core, head,
                            core.offset, core.offset + core.n / (double) Track.SR);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (v > best) best = v;
            }
            return best;
        } catch (RuntimeException bad) {
            return -1;
        }
    }

    /** Gate 4: null when passed, else the reason. Null premiere rejects. Never throws. */
    static String premiereGateWhy(Template t, EpisodeFeatures premiere) {
        try {
            if (premiere == null || premiere.head == null)
                return "short-gate premiere unverified (need premiere)";
            double ncc = coreVsHeadNcc(t.core, premiere.head);
            if (ncc < SHORT_PREM_NCC)
                return "short-gate premiere " + fmt(ncc) + "<" + fmt(SHORT_PREM_NCC);
            return null;
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Distributor-card suppression: a short file-start sample-identical core is a
     * logo, not the title, when the season also shares a much longer segment (the
     * title sits beyond a clipped premiere window, e.g. StrangerThings e01's title
     * at 509 s while its logo is at 0 s). Returns null (abstain) in that case,
     * else the input. Never throws.
     */
    public static Template suppressLogo(Template best, List<EpisodeFeatures> seasonEps) {
        try {
            if (best == null) return best;
            aborted = false;
            if (best.length() >= 15.0) return best;
            if (best.start() > 1.5) return best;
            if (best.agreeNcc < 0.99) return best;
            if (seasonEps == null || seasonEps.size() < 2) return best;
            List<EpisodeFeatures> eps = seasonEps.size() > 5 ? new ArrayList<>(seasonEps.subList(0, 5)) : seasonEps;
            for (int i = 0; i < eps.size(); i++) {
                for (int j = i + 1; j < eps.size(); j++) {
                    EpisodeFeatures a = eps.get(i), b = eps.get(j);
                    if (a != null && b != null) {
                        Template t = build(a, b, true, null, null);
                        if (t != null && t.length() >= 25.0) {
                            lastWhy = "logo suppressed (short file-start ncc~1 with longer alternative)";
                            return null;
                        }
                    }
                    // Yield between pair comparisons; abort discards the candidate (no store).
                    if (shouldAbort()) return null;
                }
            }
            return best;
        } catch (RuntimeException bad) {
            return best;
        }
    }

    /** Season premiere: bench sXXe01 or Stremio video id ending :1 (episode 0 = special, never premiere). */
    public static boolean isPremiere(String id) {
        if (id == null || id.isEmpty()) return false;
        int at = id.lastIndexOf("_s");
        if (at >= 0) {
            try {
                String[] se = id.substring(at + 2).split("e");
                return Integer.parseInt(se[1]) == 1;
            } catch (RuntimeException bad) {
                return false;
            }
        }
        String[] p = id.split(":");
        if (p.length >= 3) {
            try {
                return Integer.parseInt(p[p.length - 1]) == 1;
            } catch (RuntimeException bad) {
                return false;
            }
        }
        return false;
    }

    /** Best whole-core NCC of the core track against a head track (minOverlap 4 s). */
    public static double coreVsHeadNcc(Track core, Track head) {
        if (core == null || head == null || core.n < 4 * Track.SR) return -1;
        try {
            Correlator corr = new Correlator();
            Correlator.Spec sc = spec(corr, core);
            Correlator.Spec sh = spec(corr, head);
            Correlator.Lag[] lags = corr.topLags(sc, sh, 5, 4 * Track.SR);
            double best = -2;
            double L = core.n / (double) Track.SR;
            for (Correlator.Lag l : lags) {
                double[] ws;
                try {
                    ws = Correlator.stats(core, head, l.lag, 0, L, 0.6);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (ws[0] > best) best = ws[0];
            }
            try {
                double[] ws = Correlator.stats(core, head, 0, 0, L, 0.6);
                if (ws[0] > best) best = ws[0];
            } catch (RuntimeException bad) {
            }
            return best;
        } catch (RuntimeException bad) {
            return -1;
        }
    }

    /** Whole-span stats at the best of the top lags (plus lag 0) over [cs, ce). */
    static double[] recomputedStats(Track x, Track y, double cs, double ce) {
        try {
            Correlator corr = new Correlator();
            Correlator.Spec sx = spec(corr, x);
            Correlator.Spec sy = spec(corr, y);
            Correlator.Lag[] lags = corr.topLags(sx, sy, 5);
            double bestN = -2, bestD = 0, bestQ = 0;
            for (Correlator.Lag l : lags) {
                double[] ws;
                try {
                    ws = Correlator.stats(x, y, l.lag, cs - x.offset, ce - x.offset, 0.6);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (ws[0] > bestN) { bestN = ws[0]; bestD = ws[1]; bestQ = ws[2]; }
            }
            try {
                double[] ws = Correlator.stats(x, y, 0, cs - x.offset, ce - x.offset, 0.6);
                if (ws[0] > bestN) { bestN = ws[0]; bestD = ws[1]; bestQ = ws[2]; }
            } catch (RuntimeException bad) {
            }
            return new double[]{bestN, bestD, bestQ};
        } catch (RuntimeException bad) {
            return new double[]{0, 0, 0};
        }
    }

    /** Lag (seconds, x-time = y-time + lag) maximising whole-span NCC over the core. */
    static double bestLagSec(Track x, Track y, double cs, double ce) {
        try {
            Correlator corr = new Correlator();
            Correlator.Spec sx = spec(corr, x);
            Correlator.Spec sy = spec(corr, y);
            Correlator.Lag[] lags = corr.topLags(sx, sy, 5);
            double best = 0, bestN = -2;
            for (Correlator.Lag l : lags) {
                double[] ws;
                try {
                    ws = Correlator.stats(x, y, l.lag, cs - x.offset, ce - x.offset, 0.6);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (ws[0] > bestN) { bestN = ws[0]; best = l.lag / (double) Track.SR; }
            }
            try {
                double[] ws = Correlator.stats(x, y, 0, cs - x.offset, ce - x.offset, 0.6);
                if (ws[0] > bestN) best = 0;
            } catch (RuntimeException bad) {
            }
            return best;
        } catch (RuntimeException bad) {
            return 0;
        }
    }

    static double medianEnvLocal(Track t, double from, double to) {
        int a = (int) Math.max(0, Math.floor((from - t.offset) * Track.SR / (double) Track.ENV_SAMPLES));
        int b = (int) Math.min(t.env.length, Math.ceil((to - t.offset) * Track.SR / (double) Track.ENV_SAMPLES));
        if (b <= a) return 0;
        int[] vs = new int[b - a];
        for (int i = a; i < b; i++) vs[i - a] = t.env[i] & 0xFF;
        java.util.Arrays.sort(vs);
        return vs[vs.length / 2];
    }

    static boolean hasTroughRun(Track t, double from, double to, double thr) {
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int i0 = (int) Math.max(0, Math.floor((from - t.offset) / fr));
        int i1 = (int) Math.min(t.env.length, Math.ceil((to - t.offset) / fr));
        int need = Math.max(1, (int) Math.round(SHORT_TROUGH_MIN_SEC / fr));
        for (int i = i0; i + need <= i1; i++) {
            boolean ok = true;
            for (int j = i; j < i + need; j++) if ((t.env[j] & 0xFF) < thr) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }

    static boolean troughOrStart(Track t, double cs, double ce, boolean start) {
        if (t == null || t.env == null) return false;
        double edge = start ? cs : ce;
        if (start && cs - t.offset <= 1.5) return true;
        double med = medianEnvLocal(t, cs, ce);
        double thr = med + SHORT_TROUGH_DB;
        double from = Math.max(t.offset, start ? edge - 1.5 : edge - 1.8);
        double to = Math.min(t.end(), start ? edge + 1.8 : edge + 1.5);
        if (to <= from) return false;
        return hasTroughRun(t, from, to, thr);
    }

    /** Share of 0.5 s windows inside (cs+1, ce-1) holding a 0.5 s +15 dB pause. */
    static double pauseFraction(Track t, double cs, double ce) {
        if (t == null || t.env == null) return 0;
        boolean longSpan = ce - cs >= 2.5; double med = longSpan ? medianEnvLocal(t, cs, ce) : Math.min(Math.min(medianEnvLocal(t, cs, (cs + ce) * 0.5), medianEnvLocal(t, (cs + ce) * 0.5, ce)), medianEnvLocal(t, cs - 3.0, ce + 3.0)); double thr = med + 15.0; double from = longSpan ? cs + 1.0 : cs, to = longSpan ? ce - 1.0 : ce; if (to - from < 0.5) return 0;
        int n = 0, paused = 0;
        for (double s = from; s + 0.5 <= to + 1e-9; s += 0.5) {
            n++;
            if (hasTroughRun(t, s, s + 0.5, thr)) paused++;
        }
        return n == 0 ? 0 : paused / (double) n;
    }

    // ---- step-3 step 2: template from the multi-reference detector + all-pairs fallback ----

    /**
     * Cut a template from the detector's accepted intro segment on these features.
     * The full accepted range becomes the core (the detector already edge-trimmed it);
     * there is no suffix (no single-episode extras are transferred). Null when the
     * range is unusable. The caller applies the short-core sanity gates.
     */
    public static Template fromDetectorSegment(EpisodeFeatures f, Detector.Segment seg, boolean head) {
        if (f == null || seg == null) return null;
        try {
            Track src = head ? f.head : f.tail;
            if (src == null) return null;
            double s = Math.max(0.0, seg.start - src.offset);
            double e = Math.min(src.n / (double) Track.SR, seg.end - src.offset);
            if (e - s < INTRO_MIN) return null;
            if (head && (e - s > INTRO_MAX || s > Math.min(600.0, 0.25 * f.fileEnd()))) return null;
            if (!head && (e - s > CRED_MAX || s < 0.5 * f.fileEnd())) return null;
            Track full = src.slice(s, e);
            if (full.n < 4 * Track.SR) return null;
            double agree = seg.nccMin > 0 ? seg.nccMin : 0.80;
            return new Template(seasonOf(f.id), head ? TYPE_INTRO : TYPE_CREDITS, 0, full, null, agree, 0.0);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Detector-first intro build: run the multi-reference detector on the target with
     * other stored season episodes as references (up to 3, head-only). When it accepts
     * an intro, cut the template from that range; the premiere must hold it
     * (waveform >= 0.80, or for long cores mel >= 0.70 with >= 25 landmark votes, so a
     * different recording of the same theme still passes but a story cue fails).
     * Else null with lastWhy set (the caller falls back to {@link #bestPairwise}).
     * Needs >= 2 references.
     */
    public static Template buildFromDetector(EpisodeFeatures target, List<EpisodeFeatures> seasonEps,
                                             EpisodeFeatures premiere) {
        return buildFromDetector(target, seasonEps, premiere, null);
    }

    /** The references of a detector build: the first three other episodes of the season with a head window. */
    static List<EpisodeFeatures> detectorRefs(EpisodeFeatures target, List<EpisodeFeatures> seasonEps) {
        List<EpisodeFeatures> refs = new ArrayList<>();
        for (EpisodeFeatures e : seasonEps) {
            if (e == null || e == target) continue;
            if (e.id != null && target.id != null && e.id.equals(target.id)) continue;
            if (e.head == null) continue;
            refs.add(e);
            if (refs.size() >= 3) break;
        }
        return refs;
    }

    /**
     * Gap-aware detector-first intro build (gapsById maps episode id to unheard spans;
     * a missing entry means full coverage). Needs >= 2 references.
     */
    public static Template buildFromDetector(EpisodeFeatures target, List<EpisodeFeatures> seasonEps,
                                             EpisodeFeatures premiere,
                                             java.util.Map<String, java.util.List<double[]>> gapsById) {
        synchronized (BUILD_LOCK) {
        lastWhy = "";
        aborted = false;
        if (target == null || seasonEps == null) {
            lastWhy = "null-detector-input";
            return null;
        }
        List<EpisodeFeatures> refs = detectorRefs(target, seasonEps);
        if (refs.size() < 2) {
            lastWhy = "detector need-refs " + refs.size();
            return null;
        }
        StringBuilder kb = new StringBuilder(epKey(target)).append('|').append(epKey(premiere))
                .append('|').append(gapsKey(gapsById, target)).append('|').append(gapsKey(gapsById, premiere));
        for (EpisodeFeatures r : refs) kb.append(';').append(epKey(r)).append(':').append(gapsKey(gapsById, r));
        String buildKey = kb.toString();
        String pKey = pairBuildKey(seasonEps, premiere, gapsById);
        DetProgress prog = detProg;
        if (prog == null || !buildKey.equals(prog.key)) {
            prog = new DetProgress(buildKey, pKey);
            detProg = prog;
        } else if (prog.done) {
            lastWhy = prog.doneWhy;
            return null;
        }
        long t0 = System.nanoTime();
        beginBuild(); try {
            Detector detector = new Detector(new Detector.Config());
            detector.pairSource = headOnlySource(prog);
            java.util.Map<String, double[]> hints = hintPass(target, refs, prog);
            if (aborted) return null;
            Detector.Result res = detector.detect(target, refs, hints);
            if (aborted) return null;
            Detector.Segment seg = null;
            for (Detector.Segment s : res.segments) {
                if ("intro".equals(s.type)) { seg = s; break; }
            }
            if (seg == null) {
                lastWhy = "detector no-intro";
                prog.done = true;
                prog.doneWhy = lastWhy;
                return null;
            }
            Template t = fromDetectorSegment(target, seg, true);
            if (t == null) {
                lastWhy = "detector uncuttable";
                prog.done = true;
                prog.doneWhy = lastWhy;
                return null;
            }
            // Full-coverage support: the target against the segment range, plus every
            // reference whose head has no unheard gap at all (ref clocks are not mapped
            // here, so only gap-free references count).
            int support = (gapAffects(gapsFor(gapsById, target), seg.start, seg.end) ? 0 : 1);
            for (EpisodeFeatures r : refs) {
                java.util.List<double[]> g = gapsFor(gapsById, r);
                if (g.isEmpty()) support++;
            }
            t = new Template(t.season, t.type, t.slot, t.core, t.suffix, t.agreeNcc, t.leadIn,
                    t.pre, t.post, support);
            // Grow the detector range with the same lag-locked extension as pairwise
            // cores (stage 1): the detector trims conservatively, and the tag/outro
            // confirmed at match time moves partials to found without story risk.
            try {
                Track dx = target.head, dy = refs.get(0).head;
                if (dx != null && dy != null) {
                    double lagSec = bestLagSec(dx, dy, t.start(), t.end());
                    int lag = (int) Math.round(lagSec * Track.SR);
                    Track[] ext = buildExtension(dx, dy, lag, t.start(), t.end());
                    if ((ext[0] != null && ext[0].n > 0) || (ext[1] != null && ext[1].n > 0)) {
                        t = new Template(t.season, t.type, t.slot, t.core, t.suffix,
                                t.agreeNcc, t.leadIn, ext[0], ext[1], t.support);
                    }
                }
            } catch (RuntimeException bad) {
                // keep the unextended core
            }
            // Detector trusts its own strict/trough/replay gates for the range, but the
            // season check is ours: the premiere must hold the core (waveform for short
            // cores; waveform-or-mel for long ones so a different recording still passes).
            // A recurring story cue shared by later episodes but absent from the premiere
            // (Mandalorian) is rejected here even when long enough to escape the short gates.
            String why;
            java.util.List<double[]> premGaps = gapsFor(gapsById, premiere);
            if (t.length() < SHORT_MAX_SEC) {
                why = shortGatesWhy(t, target, refs.get(0), premiere, premGaps);
            } else {
                why = premiereGateWhyLong(t, premiere, premGaps);
            }
            if (why != null) {
                lastWhy = why + " (detector [" + fmt(seg.start) + "," + fmt(seg.end) + "])";
                prog.done = true;
                prog.doneWhy = lastWhy;
                return null;
            }
            Template out = unwitnessed(t, premiere, premGaps);
            prog.elapsedMs += (System.nanoTime() - t0) / 1000000L;
            t0 = -1L;
            lastBuildMs = prog.elapsedMs;
            detProg = null;
            return out;
        } catch (RuntimeException bad) {
            lastWhy = "detector err";
            return null;
        } finally {
            if (t0 >= 0) prog.elapsedMs += (System.nanoTime() - t0) / 1000000L;
            endBuild();
        }
        }
    }

    /** Premiere-context hint pass (mirrors OneAheadRunner.hintPass): earliest ep's intro or empty. */
    static java.util.Map<String, double[]> hintPass(EpisodeFeatures t, List<EpisodeFeatures> refs) {
        return hintPass(t, refs, null);
    }

    private static java.util.Map<String, double[]> hintPass(EpisodeFeatures t, List<EpisodeFeatures> refs,
                                                            DetProgress prog) {
        if (prog != null && prog.hintsDone) return prog.hints;
        java.util.Map<String, double[]> hints = new java.util.HashMap<>();
        try {
            List<EpisodeFeatures> all = new ArrayList<>(refs);
            all.add(t);
            EpisodeFeatures earliest = all.get(0);
            for (EpisodeFeatures e : all) {
                int[] a = Detector.epOrder(e.id), b = Detector.epOrder(earliest.id);
                if (a[0] < b[0] || (a[0] == b[0] && a[1] < b[1])) earliest = e;
            }
            List<EpisodeFeatures> others = new ArrayList<>(all);
            others.remove(earliest);
            if (others.size() < 2) {
                if (prog != null) { prog.hints = hints; prog.hintsDone = true; }
                return hints;
            }
            Detector hd = Detector.hintDetector();
            hd.pairSource = headOnlySource(prog);
            Detector.Result r = hd.detect(earliest, others, null);
            if (aborted) return hints;
            for (Detector.Segment s : r.segments) {
                if ("intro".equals(s.type)) {
                    hints.put(earliest.id, new double[]{s.start, s.end});
                    break;
                }
            }
            if (prog != null) { prog.hints = hints; prog.hintsDone = true; }
        } catch (RuntimeException bad) {
            hints.clear();
        }
        return hints;
    }

    /** Head-only pair source for the live-ear detector path (intros only; skips tail work). */
    static Detector.PairSource headOnlySource() {
        return headOnlySource(null);
    }

    private static Detector.PairSource headOnlySource(final DetProgress prog) {
        return new Detector.PairSource() {
            final Correlator corr = new Correlator();
            public java.util.List<Detector.Cand> pair(EpisodeFeatures target, EpisodeFeatures ref,
                                                      int refIndex, boolean head, double[] frac) {
                java.util.List<Detector.Cand> out = new java.util.ArrayList<>();
                if (!head || aborted) {
                    if (frac != null && frac.length >= 2) { frac[0] = 0; frac[1] = 0; }
                    return out;
                }
                Track t = target.head, r = ref.head;
                if (t == null || r == null) return out;
                String pk = prog == null ? null : epKey(target) + "|" + epKey(ref);
                if (pk != null) {
                    CachedPair hit = prog.pairs.get(pk);
                    if (hit != null) {
                        for (Detector.Cand c : hit.cands) out.add(copyCand(c, refIndex));
                        if (frac != null && frac.length >= 2) { frac[0] = hit.frac[0]; frac[1] = hit.frac[1]; }
                        return out;
                    }
                }
                try {
                    Correlator.Spec st = spec(corr, t);
                    Correlator.Spec sr = spec(corr, r);
                    Correlator.Lag[] lags = corr.topLags(st, sr, 5);
                    double[] f = frac != null && frac.length >= 2 ? frac : new double[2];
                    java.util.List<Detector.Cand> computed = Detector.candidates(
                            lags, t, target.fileEnd(), r, ref.fileEnd(), refIndex, f);
                    if (pk != null) {
                        Detector.Cand[] saved = new Detector.Cand[computed.size()];
                        for (int i = 0; i < saved.length; i++) saved[i] = copyCand(computed.get(i), 0);
                        prog.pairs.put(pk, new CachedPair(saved, new double[]{f[0], f[1]}));
                        shouldAbort();
                    }
                    return computed;
                } catch (RuntimeException bad) {
                    return out;
                }
            }
        };
    }

    /**
     * All-pairs gated fallback among up to 5 stored episodes (not only the first other
     * episode), so a premiere without the standard intro does not block the season.
     * Short cores require the premiere; returns the longest gated core, or null.
     */
    public static Template bestPairwise(List<EpisodeFeatures> seasonEps, EpisodeFeatures premiere) {
        return bestPairwise(seasonEps, premiere, null);
    }

    /**
     * Gap-aware all-pairs fallback (gapsById maps episode id to unheard spans; a missing
     * entry means full coverage). Short cores require the premiere; returns the longest
     * gated core, or null.
     */
    public static Template bestPairwise(List<EpisodeFeatures> seasonEps, EpisodeFeatures premiere,
                                        java.util.Map<String, java.util.List<double[]>> gapsById) {
        synchronized (BUILD_LOCK) {
        lastWhy = "no-pair";
        aborted = false;
        lastBestPair = null;
        if (seasonEps == null || seasonEps.size() < 2) return null;
        List<EpisodeFeatures> eps = seasonEps.size() > 5 ? new ArrayList<>(seasonEps.subList(0, 5)) : seasonEps;
        String buildKey = pairBuildKey(eps, premiere, gapsById);
        PairProgress prog = pairProg;
        if (prog == null || !buildKey.equals(prog.key)) {
            prog = new PairProgress(buildKey);
            pairProg = prog;
        }
        java.util.List<double[]> premGaps = gapsFor(gapsById, premiere);
        long t0 = System.nanoTime();
        beginBuild(); try {
            int idx = 0;
            for (int i = 0; i < eps.size(); i++) {
                for (int j = i + 1; j < eps.size(); j++, idx++) {
                    if (idx < prog.nextIdx) continue;
                    EpisodeFeatures a = eps.get(i), b = eps.get(j);
                    if (a != null && b != null
                            && !(a.id != null && a.id.equals(b.id))) {
                        // two stored copies of ONE episode (another release or language) share all their audio
                        Template t = buildIntroGated(a, b, premiere, gapsFor(gapsById, a), gapsFor(gapsById, b), premGaps);
                        if (aborted) {
                            lastBestPair = null;
                            return null;
                        }
                        prog.lastWhy = lastWhy;
                        if (t != null && (prog.best == null || t.length() > prog.best.length())) {
                            prog.best = t;
                            prog.bestPair = new EpisodeFeatures[]{a, b};
                        }
                    }
                    prog.nextIdx = idx + 1;
                    // Yield between pair comparisons so the budget can sleep; keep partial
                    // progress so the next poll resumes instead of restarting from pair 0.
                    if (shouldAbort()) {
                        lastBestPair = null;
                        return null;
                    }
                }
            }
        } finally {
            prog.elapsedMs += (System.nanoTime() - t0) / 1000000L;
            endBuild();
        }
        DetProgress dp = detProg;
        long detMs = (dp != null && buildKey.equals(dp.pairKey)) ? dp.elapsedMs : 0L;
        lastBuildMs = detMs + prog.elapsedMs;
        Template best = prog.best;
        lastBestPair = prog.bestPair;
        String why = prog.lastWhy;
        pairProg = null;
        if (best == null) lastWhy = why.isEmpty() ? "no-pair" : why;
        return best;
        }
    }

    /** The two episodes that built the template the last {@link #bestPairwise} call returned (null when none). */
    static volatile EpisodeFeatures[] lastBestPair;

    /** Unheard spans for an episode (null/empty = full coverage). Never null. */
    static java.util.List<double[]> gapsFor(java.util.Map<String, java.util.List<double[]>> gapsById,
                                            EpisodeFeatures e) {
        try {
            if (gapsById == null || e == null || e.id == null) return java.util.Collections.<double[]>emptyList();
            java.util.List<double[]> g = gapsById.get(e.id);
            return g == null ? java.util.Collections.<double[]>emptyList() : g;
        } catch (RuntimeException bad) {
            return java.util.Collections.<double[]>emptyList();
        }
    }

    private static final class Span {
        double start, end, ncc, dens;
        int lag;
    }

    private static Template build(EpisodeFeatures a, EpisodeFeatures b, boolean head,
                                    java.util.List<double[]> gapsA, java.util.List<double[]> gapsB) {
        lastWhy = "";
        if (a == null || b == null) {
            lastWhy = "null-episode";
            return null;
        }
        Track x = head ? a.head : a.tail;
        Track y = head ? b.head : b.tail;
        if (x == null || y == null) {
            lastWhy = "null-window";
            return null;
        }
        if (a.sameFileAs(b)) {
            lastWhy = "dup-file";
            return null;
        }
        double minLen = head ? INTRO_MIN : CRED_MIN;
        double maxLen = head ? INTRO_MAX : CRED_MAX;
        beginBuild(); try { Correlator corr = new Correlator();
        List<Span> g1 = allSpans(corr, x, y, minLen, maxLen);
        List<Span> g2 = allSpans(corr, y, x, minLen, maxLen);
        if (g1.isEmpty() || g2.isEmpty()) {
            lastWhy = "no-span g1=" + g1.size() + " g2=" + g2.size();
            return null;
        }
        // All-vs-all mirror agreement within AGREE_SEC at both edges (the detector's
        // bestGroup idea for two episodes): the pair with the longest intersection wins.
        // Lags must mirror sample-exactly (k2 == -k1: the same physical alignment both
        // ways); the mirror box is mapped onto x's file clock with the FORWARD lag:
        // x-time = y-time + (x.offset - y.offset) + k1/SR. Positions differ by the lag
        // itself (cold opens differ), so mapping with the mirror's own lag is wrong.
        double off = (x.offset - y.offset);
        Span b1 = null;
        Span b2 = null;
        double b2s = 0, b2e = 0, bestCore = -1;
        for (Span a1 : g1) {
            for (Span a2 : g2) {
                if (a2.lag != -a1.lag) continue;
                double m2s = a2.start + off + a1.lag / (double) Track.SR;
                double m2e = a2.end + off + a1.lag / (double) Track.SR;
                if (Math.abs(a1.start - m2s) > AGREE_SEC || Math.abs(a1.end - m2e) > AGREE_SEC) continue;
                double cs0 = Math.max(a1.start, m2s), ce0 = Math.min(a1.end, m2e);
                if (ce0 - cs0 > bestCore) {
                    bestCore = ce0 - cs0;
                    b1 = a1;
                    b2 = a2;
                    b2s = m2s;
                    b2e = m2e;
                }
            }
        }
        if (b1 == null) {
            lastWhy = "disagree " + fmt(g1.get(0).start) + "-" + fmt(g1.get(0).end)
                    + " vs " + fmt(g2.get(0).start + off - g2.get(0).lag / (double) Track.SR)
                    + "-" + fmt(g2.get(0).end + off - g2.get(0).lag / (double) Track.SR);
            return null;
        }
        Span s1 = b1;
        double s2s = b2s, s2e = b2e;
        double cs = Math.max(s1.start, s2s), ce = Math.min(s1.end, s2e);
        if (ce - cs < minLen) {
            lastWhy = "core-short " + fmt(ce - cs);
            return null;
        }
        double fileEnd = a.fileEnd();
        if (head) {
            double posMax = Math.min(600.0, 0.25 * fileEnd);
            if (s1.start < 0 || s1.start > posMax) {
                lastWhy = "intro-outside-window start=" + fmt(s1.start);
                return null;
            }
        } else {
            if (s1.start < 0.5 * fileEnd) {
                lastWhy = "credits-too-early start=" + fmt(s1.start);
                return null;
            }
        }
        double us = Math.min(s1.start, s2s), ue = Math.max(s1.end, s2e);
        Track core = x.slice(cs - x.offset, ce - x.offset);
        Track suffix = null;
        // Suffix: the union part sticking out on one side, cut from the episode that has it.
        double leftExtra = cs - us, rightExtra = ue - ce;
        if (leftExtra >= SUFFIX_MIN && leftExtra >= rightExtra) {
            suffix = x.slice(us - x.offset, cs - x.offset);
        } else if (rightExtra >= SUFFIX_MIN) {
            suffix = x.slice(ce - x.offset, ue - x.offset);
        }
        String type = head ? TYPE_INTRO : TYPE_CREDITS;
        double leadIn = head ? estimateLeadIn(x, cs, y, b2.start, gapsA, gapsB) : 0.0;
        Track pre = null, post = null;
        if (head) {
            Track[] ext = buildExtension(x, y, b1.lag, cs, ce);
            pre = ext[0];
            post = ext[1];
        }
        // Full-coverage support: episodes with no unheard gap inside the core they built
        // (b's span is on its own file clock; a's core is on x's). Unknown coverage (null)
        // counts as full: only proven gaps reduce the count.
        int support = (gapAffects(gapsA, cs, ce) ? 0 : 1)
                + (gapAffects(gapsB, b2.start, b2.end) ? 0 : 1);
        return new Template(seasonOf(a.id), type, 0, core, suffix, Math.min(b1.ncc, b2.ncc), leadIn, pre, post, support); } finally { endBuild(); }
    }

    // ---- step-3 edge extension (stage 1: template-time lag-locked pre/post) ----

    /** Max seconds to reach outward from the core at build time. */
    public static final double EXT_PRE_MAX = 35.0;
    public static final double EXT_POST_MAX = 65.0;
    /** Extension agreement floor on 2 s blocks (speech beds score below this). */
    public static final double EXT_NCC = 0.35;
    /** Shortest kept extension side (edge wobble, not a tag). */
    public static final double EXT_MIN = 3.0;

    /**
     * Follow the fixed lag outward from [cs, ce] in 1 s steps while the two episodes
     * still agree spectrally (1 s blocks at NCC >= 0.35) and neither side turns
     * speech-like (block pause fraction <= 0.40). Stops at the first failing block
     * (no bridging: a narration dip ends the musical tag). Returns {pre, post}
     * (null when a side is shorter than 3 s). Never crosses a joint speech onset
     * by construction (pause gate); the trough/verification happens at match time
     * against the playing episode's heard audio, never past what was heard.
     */
    static Track[] buildExtension(Track x, Track y, int lag, double cs, double ce) {
        Track[] out = new Track[]{null, null};
        try {
            double lagSec = lag / (double) Track.SR;
            double yOff = (x.offset - y.offset);
            // Pre: step backward from cs, up to EXT_PRE_MAX.
            double pre0 = cs;
            for (double t = 1.0; t <= EXT_PRE_MAX + 1e-9; t += 1.0) {
                double b1 = cs - t, b0 = cs - t + 1.0;
                if (b1 < Math.max(x.offset, 0)) break;
                double q1 = b1 - lagSec - yOff, q0 = b0 - lagSec - yOff;
                if (q1 < y.offset) break;
                double[] ws;
                try {
                    ws = Correlator.stats(x, y, lag, b1 - x.offset, b0 - x.offset, 0.6);
                } catch (RuntimeException bad) {
                    break;
                }
                if (ws[0] < EXT_NCC) break;
                double px = pauseFraction(x, b1, b0);
                double py = pauseFraction(y, q1, q0);
                if (Math.max(px, py) > SHORT_PAUSE_MAX) break;
                pre0 = b1;
            }
            if (cs - pre0 >= EXT_MIN) {
                try {
                    out[0] = x.slice(pre0 - x.offset, cs - x.offset);
                    if (out[0].n < 3 * Track.SR) out[0] = null;
                } catch (RuntimeException bad) {
                    out[0] = null;
                }
            }
            // Post: step forward from ce, up to EXT_POST_MAX.
            double post1 = ce;
            for (double t = 1.0; t <= EXT_POST_MAX + 1e-9; t += 1.0) {
                double b0 = ce + t - 1.0, b1 = ce + t;
                if (b1 > x.end()) break;
                double q0 = b0 - lagSec - yOff, q1 = b1 - lagSec - yOff;
                if (q1 > y.end()) break;
                double[] ws;
                try {
                    ws = Correlator.stats(x, y, lag, b0 - x.offset, b1 - x.offset, 0.6);
                } catch (RuntimeException bad) {
                    break;
                }
                if (ws[0] < EXT_NCC) break;
                double px = pauseFraction(x, b0, b1);
                double py = pauseFraction(y, q0, q1);
                if (Math.max(px, py) > SHORT_PAUSE_MAX) break;
                post1 = b1;
            }
            if (post1 - ce >= EXT_MIN) {
                try {
                    out[1] = x.slice(ce - x.offset, post1 - x.offset);
                    if (out[1].n < 3 * Track.SR) out[1] = null;
                } catch (RuntimeException bad) {
                    out[1] = null;
                }
            }
        } catch (RuntimeException bad) {
            out[0] = null;
            out[1] = null;
        }
        return out;
    }

    /**
     * Seconds from the shared segment start back to the nearest common silence edge
     * (cold open ends, theme starts). Each episode is scanned around its own span start,
     * back up to 120 s, for a 0.5 s window at least 12 dB quieter than the segment onset
     * in BOTH episodes (level track is dB below full scale, so silence reads high).
     * 0 when none found.
     */
    static double estimateLeadIn(Track x, double xStart, Track y, double yStart) {
        return estimateLeadIn(x, xStart, y, yStart, null, null);
    }

    /**
     * As above, gap-aware: an unheard span is stored as digital silence, which would read as
     * the silence edge the scan looks for. A scan window that touches an unheard gap (either
     * episode) ends the scan with 0: unheard is unknown, never an edge (a viewer who jumped to
     * shortly before the intro has zeros before the jump point).
     */
    static double estimateLeadIn(Track x, double xStart, Track y, double yStart,
                                 java.util.List<double[]> gapsX, java.util.List<double[]> gapsY) {
        try {
            double refX = medianEnv(x, xStart, Math.min(xStart + 5, x.end()));
            double refY = medianEnv(y, yStart, Math.min(yStart + 5, y.end()));
            for (double dt = 0; dt <= 120; dt += 0.1) {
                double x1 = xStart - dt;
                double y1 = yStart - dt;
                if (x1 - 0.5 <= x.offset || y1 - 0.5 <= y.offset) break;
                if (gapAffects(gapsX, x1 - 0.5, x1) || gapAffects(gapsY, y1 - 0.5, y1)) return 0.0;
                double mx = medianEnv(x, x1 - 0.5, x1);
                double my = medianEnv(y, y1 - 0.5, y1);
                if (mx >= refX + 12 && my >= refY + 12) return Math.min(dt + 0.5, 120.0);
            }
        } catch (RuntimeException bad) {
            // fall through to 0
        }
        return 0.0;
    }

    private static double medianEnv(Track t, double from, double to) {
        return medianEnvRange(t, from, to);
    }

    /** Median level (dB below full scale) over [from, to); package-visible for the matcher. */
    static double medianEnvRange(Track t, double from, double to) {
        int a = (int) Math.max(0, Math.floor((from - t.offset) * Track.SR / (double) Track.ENV_SAMPLES));
        int b = (int) Math.min(t.env.length, Math.ceil((to - t.offset) * Track.SR / (double) Track.ENV_SAMPLES));
        if (b <= a) return 0;
        int[] vs = new int[b - a];
        for (int i = a; i < b; i++) vs[i - a] = t.env[i] & 0xFF;
        java.util.Arrays.sort(vs);
        return vs[vs.length / 2];
    }

    /**
     * All merged groups of loose-tier pieces, one per lag: pieces at least PIECE_MIN long
     * whose whole-span stats pass BUILD_NCC/BUILD_DENS, merged across gaps up to MERGE_GAP
     * (the detector's slotGap for intro parts split by a card or silence), boxes fitting
     * [minLen, maxLen]. Newest-lag... no ordering: the caller cross-matches both directions.
     */
    private static final ThreadLocal<java.util.Map<Track, Correlator.Spec>> SPEC_CACHE = new ThreadLocal<>();
    private static final ThreadLocal<int[]> SPEC_DEPTH = new ThreadLocal<>();

    static void beginBuild() {
        int[] d = SPEC_DEPTH.get();
        if (d == null) SPEC_DEPTH.set(d = new int[1]);
        if (d[0]++ == 0) SPEC_CACHE.set(new java.util.IdentityHashMap<Track, Correlator.Spec>());
    }

    static void endBuild() {
        int[] d = SPEC_DEPTH.get();
        if (d != null && --d[0] <= 0) { d[0] = 0; SPEC_CACHE.remove(); }
    }

    static Correlator.Spec spec(Correlator corr, Track t) {
        java.util.Map<Track, Correlator.Spec> m = t == null ? null : SPEC_CACHE.get();
        if (m == null) return t == null ? null : corr.spec(t, null);
        Correlator.Spec s = m.get(t);
        if (s == null) m.put(t, s = corr.spec(t, null));
        return s;
    }

    private static List<Span> allSpans(Correlator corr, Track x, Track y, double minLen, double maxLen) {
        Correlator.Spec sx = spec(corr, x);
        Correlator.Spec sy = spec(corr, y);
        Correlator.Lag[] lags = corr.topLags(sx, sy, 5);
        // Lag 0 (same clock) is not always in the top peaks; it is one cheap extra probe.
        boolean hasZero = false;
        for (Correlator.Lag l : lags) if (l.lag == 0) hasZero = true;
        // Pieces per lag.
        java.util.Map<Integer, List<Span>> perLag = new java.util.HashMap<>();
        int total = lags.length + (hasZero ? 0 : 1);
        for (int li = 0; li < total; li++) {
            int k = li < lags.length ? lags[li].lag : 0;
            List<Correlator.Stretch> spans;
            try {
                spans = Correlator.stretches(x, y, k);
            } catch (RuntimeException bad) {
                continue;
            }
            for (Correlator.Stretch st : spans) {
                if (st.end - st.start < PIECE_MIN) continue;
                double[] ws;
                try {
                    ws = Correlator.stats(x, y, k, st.start - x.offset, st.end - x.offset, 0.6);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (ws[0] < BUILD_NCC || ws[1] < BUILD_DENS) continue;
                Span s = new Span();
                s.start = st.start;
                s.end = st.end;
                s.ncc = ws[0];
                s.dens = ws[1];
                s.lag = k;
                if (!perLag.containsKey(k)) perLag.put(k, new ArrayList<Span>());
                perLag.get(k).add(s);
            }
        }
        // Merge within each lag; keep every merged box in range.
        List<Span> out = new ArrayList<>();
        for (List<Span> pieces : perLag.values()) {
            Collections.sort(pieces, Comparator.comparingDouble(s -> s.start));
            double gs = pieces.get(0).start, ge = pieces.get(0).end, gn = pieces.get(0).ncc;
            int glag = pieces.get(0).lag;
            for (int i = 1; i <= pieces.size(); i++) {
                if (i < pieces.size() && pieces.get(i).start - ge <= MERGE_GAP) {
                    ge = Math.max(ge, pieces.get(i).end);
                    gn = Math.min(gn, pieces.get(i).ncc);
                    continue;
                }
                if (ge - gs >= minLen && ge - gs <= maxLen) {
                    Span s = new Span();
                    s.start = gs;
                    s.end = ge;
                    s.ncc = gn;
                    s.dens = 1.0;
                    s.lag = glag;
                    out.add(s);
                }
                if (i < pieces.size()) {
                    gs = pieces.get(i).start;
                    ge = pieces.get(i).end;
                    gn = pieces.get(i).ncc;
                    glag = pieces.get(i).lag;
                }
            }
        }
        return out;
    }

    private static String fmt(double v) {
        return String.valueOf(Math.round(v * 10) / 10.0);
    }

    // ---- storage (same features dir, so the existing LRU cap covers templates) ----

    static String keyPrefix(String season, String type) {
        String k = OneAheadStores.key(season + " live-" + type, 0, 0);
        return k.substring(0, k.length() - 3);
    }

    /** Bumped by every template write (writeSlot): the cache below is stale when it changes. */
    static volatile long storeGen;
    /** Test seam: how many times loadAll really read the directory. */
    static volatile int diskLoads;

    private static final class Cached {
        final long gen;
        final String fp;
        final List<Template> list;
        Cached(long gen, String fp, List<Template> list) {
            this.gen = gen;
            this.fp = fp;
            this.list = list;
        }
    }

    private static final java.util.LinkedHashMap<String, Cached> CACHE = new java.util.LinkedHashMap<>();
    /** One season at a time: the templates hold audio tracks (a few MB each), only the playing season matters. */
    private static final int CACHE_MAX = 1;

    /**
     * Fingerprint of the season's own template files (names plus each file's
     * last-modified time and length, sorted): unrelated files in the directory never
     * change it, while a new, changed or removed template is picked up at the next call.
     * Never throws; empty when there is no template file.
     */
    static String templateFingerprint(File dir, String prefix) {
        try {
            if (dir == null || prefix == null || !dir.isDirectory()) return "";
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix));
            if (fs == null || fs.length == 0) return "";
            java.util.Arrays.sort(fs, (a, b) -> a.getName().compareTo(b.getName()));
            StringBuilder sb = new StringBuilder();
            for (File f : fs) sb.append(f.getName()).append(':').append(f.lastModified())
                    .append(':').append(f.length()).append(';');
            return sb.toString();
        } catch (RuntimeException bad) {
            return "";
        }
    }

    /**
     * {@link #loadAll} for the poll that runs every 2 s until a match locks: one disk read per
     * season+type, then the same (read-only) list until a template is written ({@link #storeGen})
     * or the season's own template files change (names, last-modified times, lengths).
     * Files of other seasons or non-template files never invalidate it.
     * An empty season (no template yet) is cached too. Never throws.
     */
    public static List<Template> loadAllCached(File dir, String season, String type) {
        if (dir == null) return new ArrayList<>();
        try {
            String prefix = keyPrefix(season, type);
            String key = dir.getPath() + "|" + prefix;
            long gen = storeGen;
            String fpBefore = templateFingerprint(dir, prefix);
            synchronized (CACHE) {
                Cached c = CACHE.get(key);
                if (c != null && c.gen == gen && c.fp.equals(fpBefore)) return c.list;
            }
            List<Template> fresh = java.util.Collections.unmodifiableList(loadAll(dir, season, type));
            // FeatureStore.load touches each file's last-modified (LRU), so the cached key
            // must be the post-read fingerprint: otherwise our own read would invalidate
            // the next poll. External new/changed/removed templates still change it.
            String fpAfter = templateFingerprint(dir, prefix);
            synchronized (CACHE) {
                CACHE.remove(key);
                CACHE.put(key, new Cached(gen, fpAfter, fresh));
                while (CACHE.size() > CACHE_MAX) CACHE.remove(CACHE.keySet().iterator().next());
            }
            return fresh;
        } catch (RuntimeException bad) {
            return new ArrayList<>();
        }
    }

    /** Drop the cached template lists (a match locked: the poll stops reading them). */
    static void clearCache() {
        synchronized (CACHE) {
            CACHE.clear();
        }
    }

    /**
     * True when a template file of this season+type is stored: names only, no file is
     * parsed (the fast-intro admission asks on the player poll). Never throws.
     */
    public static boolean hasStoredTemplate(File dir, String season, String type) {
        try {
            if (dir == null || season == null || season.isEmpty() || !dir.isDirectory()) return false;
            final String prefix = keyPrefix(season, type);
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix));
            return fs != null && fs.length > 0;
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /** All stored templates of a season+type, ordered by slot. Never throws. */
    public static List<Template> loadAll(File dir, String season, String type) {
        diskLoads++;
        List<Template> out = new ArrayList<>();
        if (dir == null || !dir.isDirectory()) return out;
        String prefix = keyPrefix(season, type);
        OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(dir);
        File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix));
        if (fs == null) return out;
        for (File f : fs) {
            String k = f.getName().substring(0, f.getName().length() - 5);
            try {
                EpisodeFeatures e = store.load(k);
                if (e == null || e.head == null) continue;
                int slot = parseSlot(k.substring(prefix.length()));
                Track suffix = (e.tail != null && e.tail.n > 0) ? e.tail : null;
                double[] pp = parsePrePost(e.id);
                Track pre = null, post = null, core = e.head;
                if ((pp[0] > 0 || pp[1] > 0) && e.head.n > 0) {
                    int na = (int) Math.round(pp[0] * Track.SR);
                    int nb = (int) Math.round(pp[1] * Track.SR);
                    na = Math.max(0, Math.min(na, e.head.n));
                    nb = Math.max(0, Math.min(nb, e.head.n - na));
                    int nc = e.head.n - na - nb;
                    if (nc > 0 && na + nb > 0) {
                        try {
                            if (na > 0) pre = e.head.slice(0, na / (double) Track.SR);
                            core = e.head.slice(na / (double) Track.SR, (na + nc) / (double) Track.SR);
                            if (nb > 0) post = e.head.slice((na + nc) / (double) Track.SR,
                                    e.head.n / (double) Track.SR);
                        } catch (RuntimeException bad) {
                            pre = null;
                            post = null;
                            core = e.head;
                        }
                    }
                }
                out.add(new Template(season, type, slot, core, suffix, 0, parseLeadIn(e.id), pre, post,
                        parseSupport(e.id), parseLookaheadRefs(e.id)));
            } catch (RuntimeException bad) {
                // corrupt entry: load() already deleted it; skip.
            }
        }
        Collections.sort(out, Comparator.comparingInt(t -> t.slot));
        return out;
    }

    private static int parseSlot(String rest) {
        try {
            int u = rest.indexOf('_');
            return Integer.parseInt(u < 0 ? rest : rest.substring(0, u));
        } catch (RuntimeException bad) {
            return 0;
        }
    }

    /** Lookahead-heads provenance from the template id (" lh2" before " sup"), 0 when absent. */
    static int parseLookaheadRefs(String id) {
        if (id == null) return 0;
        try {
            int at = id.lastIndexOf(" lh");
            if (at < 0) return 0;
            String rest = id.substring(at + 3).trim();
            int sp = rest.indexOf(' ');
            if (sp >= 0) rest = rest.substring(0, sp);
            return Math.max(0, Integer.parseInt(rest));
        } catch (RuntimeException bad) {
            return 0;
        }
    }

    /** Support count from the template id (" sup3" suffix), 1 when absent (old files). */
    static int parseSupport(String id) {
        if (id == null) return 1;
        try {
            int at = id.lastIndexOf(" sup");
            if (at < 0) return 1;
            return Math.max(0, Integer.parseInt(id.substring(at + 4).trim()));
        } catch (RuntimeException bad) {
            return 1;
        }
    }

    /** Lead-in millis from the template id suffix (" lin1234"), 0 when absent. */
    static double parseLeadIn(String id) {
        if (id == null) return 0;
        int at = id.lastIndexOf(" lin");
        if (at < 0) return 0;
        String rest = id.substring(at + 4).trim();
        int sp = rest.indexOf(' ');
        if (sp >= 0) rest = rest.substring(0, sp);
        try {
            return Long.parseLong(rest) / 1000.0;
        } catch (RuntimeException bad) {
            return 0;
        }
    }

    /** Pre/post seconds from the template id (" pre1234 post5678"), {0,0} when absent. */
    static double[] parsePrePost(String id) {
        double[] out = new double[]{0, 0};
        if (id == null) return out;
        try {
            int at = id.lastIndexOf(" pre");
            if (at >= 0) {
                String rest = id.substring(at + 4).trim();
                int sp = rest.indexOf(' ');
                out[0] = Long.parseLong(sp < 0 ? rest : rest.substring(0, sp)) / 1000.0;
                int bt = id.lastIndexOf(" post");
                if (bt >= 0) {
                    String r = id.substring(bt + 5).trim();
                    int sq = r.indexOf(' ');
                    out[1] = Long.parseLong(sq < 0 ? r : r.substring(0, sq)) / 1000.0;
                }
            }
        } catch (RuntimeException bad) {
            out[0] = 0;
            out[1] = 0;
        }
        return out;
    }

    /** Concatenate int8 pre/core/post (nulls skipped) with matching env slices. Null when unusable. */
    static Track concatTracks(Track pre, Track core, Track post) {
        try {
            if (core == null || core.n == 0 || core.q8 == null) return null;
            int n = core.n + (pre != null && pre.q8 != null ? pre.n : 0) + (post != null && post.q8 != null ? post.n : 0);
            if (n <= 0) return null;
            byte[] q = new byte[n];
            int at = 0;
            double off = core.offset - (pre != null && pre.q8 != null ? pre.n / (double) Track.SR : 0);
            byte[] env = null;
            int ne = 0;
            if (core.env != null) {
                ne = core.env.length + (pre != null && pre.env != null ? pre.env.length : 0)
                        + (post != null && post.env != null ? post.env.length : 0);
                env = new byte[ne];
            }
            int ea = 0;
            Track[] parts = new Track[]{pre, core, post};
            for (Track p : parts) {
                if (p == null || p.q8 == null || p.n == 0) continue;
                System.arraycopy(p.q8, 0, q, at, p.n);
                at += p.n;
                if (env != null && p.env != null) {
                    System.arraycopy(p.env, 0, env, ea, p.env.length);
                    ea += p.env.length;
                } else if (env != null) {
                    ea += p.env == null ? 0 : p.env.length;
                }
            }
            if (at != n) return null;
            return new Track(off, n, q, null, null, core.step, env != null ? env : new byte[0], null);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Store a template: refresh the agreeing slot, else take a free slot, else replace the
     * oldest file. Returns the stored slot, or -1 on failure. Never throws.
     */
    public static int store(File dir, Template t) {
        return store(dir, t, java.util.Collections.<double[]>emptyList());
    }

    /**
     * Gap-aware store: a new candidate built from windows with an unheard gap inside a
     * stored template's core range may CONFIRM or EXTEND that template but never
     * shorten it. The longer verified core is kept; the unheard region is unknown,
     * not different. A candidate with the same left edge that is LONGER extends the
     * stored slot. {@code unheard} lists [startSec, endSec) file-clock gaps in the
     * build episodes (empty = full coverage). Never throws.
     */
    public static int store(File dir, Template t, java.util.List<double[]> unheard) {
        if (dir == null || t == null) return -1;
        try {
            LiveEarStore.ensureCurrent(dir);
            int maxSlots = TYPE_INTRO.equals(t.type) ? MAX_INTRO_SLOTS : MAX_CREDITS_SLOTS;
            List<Template> have = loadAll(dir, t.season, t.type);
            if (unheard == null) unheard = java.util.Collections.<double[]>emptyList();
            if (!unheard.isEmpty()) {
                // The candidate is shorter only because audio was never heard when it
                // either sits on the stored core's clock with a gap inside the stored
                // range, or (other episode clocks) ends where hearing stopped / starts
                // where it resumed. Keep the longest stored core (support unchanged:
                // no new full-coverage episode confirmed it).
                boolean cut = gapCuts(unheard, t.start(), t.end());
                Template keep = null;
                for (Template h : have) {
                    if (h.length() <= t.length() + AGREE_SEC) continue;
                    boolean sameClock = Math.abs(t.start() - h.start()) <= AGREE_SEC
                            && gapOverlaps(unheard, h.start(), h.end());
                    if (!sameClock && !cut) continue;
                    if (keep == null || h.length() > keep.length()) keep = h;
                }
                if (keep != null) return keep.slot;
            }
            int slot = -1;
            for (Template h : have) {
                boolean sameStart = Math.abs(h.start() - t.start()) <= AGREE_SEC;
                if (sameStart && Math.abs(h.end() - t.end()) <= AGREE_SEC) {
                    // Exact re-agreement: refresh, keeping the best full-coverage count.
                    return writeSlot(dir, t, h.slot, Math.max(h.support, t.support));
                }
                if (sameStart && t.end() > h.end() + AGREE_SEC) {
                    // Same intro, longer evidence: extend the stored slot in place.
                    return writeSlot(dir, t, h.slot, Math.max(h.support, t.support));
                }
            }
            if (slot < 0) {
                boolean[] used = new boolean[maxSlots];
                for (Template h : have) if (h.slot >= 0 && h.slot < maxSlots) used[h.slot] = true;
                for (int i = 0; i < maxSlots; i++) if (!used[i]) {
                    slot = i;
                    break;
                }
            }
            if (slot < 0) {
                // All slots taken by disagreeing themes: replace the oldest file.
                String prefix = keyPrefix(t.season, t.type);
                File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix));
                File oldest = null;
                if (fs != null) for (File f : fs) {
                    if (oldest == null || f.lastModified() < oldest.lastModified()) oldest = f;
                }
                slot = oldest == null ? 0 : parseSlot(oldest.getName().substring(prefix.length(), oldest.getName().length() - 5));
                if (slot < 0 || slot >= maxSlots) slot = 0;
            }
            return writeSlot(dir, t, slot, t.support);
        } catch (Exception bad) {
            return -1;
        }
    }

    /** Writes {@code t} into {@code slot} (core + suffix only, as before) and drops older files of that slot. */
    private static int writeSlot(File dir, Template t, int slot, int support) throws java.io.IOException {
        Template slotted = new Template(t.season, t.type, slot, t.core, t.suffix, t.agreeNcc, t.leadIn, t.pre, t.post, support, t.lookaheadRefs);
        EpisodeFeatures e = slotted.toFeatures();
        String key = OneAheadStores.key(t.season + " live-" + t.type + "_" + slot, e.fileSize, e.headHash);
        new OneAheadStores.FeatureStore(dir).save(key, e);
        deleteSuperseded(dir, t.season, t.type, slot, key);
        storeGen++;
        return slot;
    }

    /**
     * Deletes superseded files of a refreshed/extended slot: the new content hashes to
     * a new key, so the old file would otherwise linger and loadAll would see two
     * templates for one slot. Only files parsing to {@code slot} are removed; the new
     * key itself is kept. Never throws.
     */
    /**
     * SP-142: deterministic fingerprint of one season+type template build's inputs (episode ids,
     * sizes, hashes, window lengths, and gaps) for the persisted disk cache in {@link LiveEarStore}.
     */
    static String buildCacheKey(String season, String type, String anchorId, List<EpisodeFeatures> eps,
                                java.util.Map<String, java.util.List<double[]>> gaps) {
        if (season == null || type == null || eps == null || eps.isEmpty()) return "";
        boolean head = TYPE_INTRO.equals(type);
        List<String> parts = new ArrayList<>(eps.size());
        for (EpisodeFeatures e : eps) {
            if (e == null) continue;
            Track tr = head ? e.head : e.tail;
            parts.add((e.id == null ? "" : e.id) + ":" + e.fileSize + ":" + e.headHash
                    + ":" + (tr == null ? 0 : tr.n) + ":" + gapsKey(gaps, e));
        }
        Collections.sort(parts);
        StringBuilder sb = new StringBuilder(season).append('|').append(type)
                .append('|').append(anchorId == null ? "" : anchorId);
        for (String p : parts) sb.append(';').append(p);
        CRC32 crc = new CRC32();
        crc.update(sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return Long.toHexString(crc.getValue()) + "-" + parts.size();
    }

    /**
     * SP-142: checks if a persisted template on disk can be reused without running a multi-second
     * pairwise FFT build:
     * 1. Exact build-key hit in {@link LiveEarStore#readTemplateCacheKey} whose stored slot exists
     *    on disk (0 FFTs, survives process restarts).
     * 2. Fast single-template confirmation against {@code cur} for an already-verified full-coverage
     *    non-lookahead template ({@code support >= 3, lookaheadRefs == 0}): one coreVsHeadNcc check
     *    (~20 ms) instead of ~58 s of all-pairs FFT builds across episode N+1.
     * Returns the reusable Template, or null when a full build is needed (e.g. first build,
     * temporary lookahead template, or season switched to a different OP2). Never throws.
     */
    static Template findReusableTemplate(File dir, String season, String type, String buildKey,
                                         EpisodeFeatures cur, java.util.List<double[]> curGaps) {
        if (dir == null || season == null || season.isEmpty() || type == null || type.isEmpty()) return null;
        try {
            List<Template> have = loadAll(dir, season, type);
            if (have.isEmpty()) return null;
            if (buildKey != null && !buildKey.isEmpty()) {
                String cached = LiveEarStore.readTemplateCacheKey(dir, season, type);
                if (cached != null) {
                    int sep = cached.indexOf('|');
                    if (sep > 0 && buildKey.equals(cached.substring(sep + 1))) {
                        int wantSlot = Integer.parseInt(cached.substring(0, sep));
                        for (Template h : have) {
                            if (h.slot == wantSlot && h.lookaheadRefs == 0) return h;
                        }
                    }
                }
            }
            if (cur == null) return null;
            Track win = TYPE_INTRO.equals(type) ? cur.head : cur.tail;
            if (win == null || win.n < 4 * Track.SR) return null;
            if (curGaps != null && !curGaps.isEmpty()) return null;
            for (Template h : have) {
                if (h.lookaheadRefs > 0 || h.support < 3 || h.core == null || h.core.n < 4 * Track.SR || h.core.n > win.n) continue;
                double ncc = coreVsHeadNcc(h.core, win);
                if (ncc >= FAST_REUSE_NCC) return h;
            }
        } catch (RuntimeException bad) {
            return null;
        }
        return null;
    }

    /** Records a disk-cache / fast-confirm template reuse: updates persisted key and counters. */
    static void recordCacheReuse(File dir, Template h, String buildKey) {
        if (h == null) return;
        LiveEarStore.writeTemplateCacheKey(dir, h.season, h.type, h.slot, buildKey);
        storeGen++;
        cacheHits++;
        lastBuildMs = 0L;
        aborted = false;
        lastWhy = "";
    }

    static void deleteSuperseded(File dir, String season, String type, int slot, String keepKey) {
        try {
            String prefix = keyPrefix(season, type);
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix));
            if (fs == null) return;
            for (File f : fs) {
                String n = f.getName();
                String k = n.substring(0, n.length() - 5);
                if (k.equals(keepKey)) continue;
                int s = parseSlot(n.substring(prefix.length(), n.length() - 5));
                if (s == slot) {
                    try { f.delete(); } catch (RuntimeException bad) { /* best effort */ }
                }
            }
        } catch (RuntimeException bad) { /* fail-soft */ }
    }

    /** A core this close to a gap edge was cut by coverage, not by the music. */
    static final double GAP_EDGE_SEC = 1.5;

    /**
     * True when the span ends where an unheard gap begins or starts where one ends
     * (within {@link #GAP_EDGE_SEC}): the core stops because hearing stopped (or
     * resumed), which says nothing about the real theme length. Clock-free: it holds
     * for any episode whose gaps are listed. Never throws.
     */
    static boolean gapCuts(java.util.List<double[]> unheard, double start, double end) {
        try {
            if (unheard == null) return false;
            for (double[] g : unheard) {
                if (g == null || g.length < 2) continue;
                if (Math.abs(end - g[0]) <= GAP_EDGE_SEC || Math.abs(start - g[1]) <= GAP_EDGE_SEC) return true;
            }
        } catch (RuntimeException bad) { /* fail-soft: no cut claimed */ }
        return false;
    }

    /** True when gaps lie inside the span or cut it at an edge (not full coverage). */
    static boolean gapAffects(java.util.List<double[]> unheard, double start, double end) {
        return gapOverlaps(unheard, start, end) || gapCuts(unheard, start, end);
    }

    /** True when any unheard gap overlaps [start, end). Never throws. */
    static boolean gapOverlaps(java.util.List<double[]> unheard, double start, double end) {
        try {
            if (unheard == null) return false;
            for (double[] g : unheard) {
                if (g == null || g.length < 2) continue;
                if (g[0] < end - 1e-9 && g[1] > start + 1e-9) return true;
            }
        } catch (RuntimeException bad) { /* fail-soft: no overlap claimed */ }
        return false;
    }
}

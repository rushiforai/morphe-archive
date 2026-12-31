package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.liveear.LiveEarMatcher;
import app.tikkamasalla.stremio.liveear.LiveEarTemplate;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Fast intro for a playing episode whose season already has a stored intro template:
 * match the template against a short progressive head read (45 s, then 120 s, then
 * 240 s) in the worker, instead of waiting for the whole-episode comparison. Pure
 * matching and safety rules live here; the reads and the delivery (the runner's
 * early-intro store) stay in {@link OneAheadRunner}. Never throws.
 *
 * <p>The matcher ({@link LiveEarMatcher}) locks on the last 8 s before a heard end,
 * so one in-hand head is swept over heard ends exactly like the live poll stepping
 * through playback (and like the offline bench): the first lock wins. A lock counts
 * for a read step only when its reported end lies at least {@link #END_MARGIN_SEC}
 * inside the audio in hand, so an intro ending past the step waits for the next one.
 *
 * <p>Safety is the listener's rule ({@link ListenerSource}): an automatic skip needs
 * template support 2 or more, or support 1 plus at least 2 stored neighbour detector
 * intros agreeing in length (25 s floor included), at the matcher's own confidence
 * floor. A confident match short of that bar is a button (logged, never stored here,
 * the same convention as a held early intro); support 0 is nothing. Delivered edges
 * take the same inward trims the listener merge applies.
 */
public final class FastIntro {
    /**
     * Loose high-window threshold (0.65) for theme matching, identical to
     * {@link OneAheadThemes#LOOSE_HI_NCC}. Carbon's design names it
     * {@code OneAheadThemeMatcher.LOOSE_HI_NCC}; that constant does not exist on this
     * tree, so the value lives here without editing the matcher. See REPORT.md.
     */
    static final double LOOSE_HI_NCC = 0.65;

    /**
     * Interior-median edge reference for theme windows (local equivalent of Carbon's
     * {@code ThemeLive.edgeRef}, which does not exist on this tree): median of
     * {@code w[r0+2..r1-2]} when the run holds 7+ windows (22 s+), else the run's max.
     * Using the interior median drops single-window chorus spikes without letting edge
     * ramps pull the threshold down; short cuts keep today's max behaviour.
     */
    static double edgeRef(double[] w, int r0, int r1) {
        try {
            if (w == null || w.length == 0 || r0 < 0 || r1 >= w.length || r0 > r1)
                return ThemeLive.GOOD_ABS;
            int len = r1 - r0 + 1;
            if (len < 7) {
                double mx = w[r0];
                for (int i = r0 + 1; i <= r1; i++) if (w[i] > mx) mx = w[i];
                return mx;
            }
            int a = r0 + 2, b = r1 - 2;
            double[] inner = java.util.Arrays.copyOfRange(w, a, b + 1);
            java.util.Arrays.sort(inner);
            int m = inner.length / 2;
            if (inner.length % 2 == 1) return inner[m];
            return 0.5 * (inner[m - 1] + inner[m]);
        } catch (Exception e) {
            return ThemeLive.GOOD_ABS;
        }
    }

    /** Good-window threshold from the longest {@code >= GOOD_ABS} run via {@link #edgeRef}. */
    static double goodFor(double[] w) {
        try {
            if (w == null || w.length == 0) return ThemeLive.GOOD_ABS;
            int bestR0 = 0, bestR1 = -1, cur0 = -1;
            for (int i = 0; i <= w.length; i++) {
                boolean g = i < w.length && w[i] >= ThemeLive.GOOD_ABS;
                if (g && cur0 < 0) cur0 = i;
                if (!g && cur0 >= 0) {
                    if (bestR1 < 0 || (i - 1 - cur0) > (bestR1 - bestR0)) {
                        bestR0 = cur0;
                        bestR1 = i - 1;
                    }
                    cur0 = -1;
                }
            }
            if (bestR1 < 0) return ThemeLive.GOOD_ABS;
            return Math.max(ThemeLive.GOOD_ABS, ThemeLive.GOOD_REL * edgeRef(w, bestR0, bestR1));
        } catch (Exception e) {
            return ThemeLive.GOOD_ABS;
        }
    }
    /** Progressive head reads of the fast pass (seconds of audio in hand). */
    public static final double[] STEP_SEC = {45.0, 120.0, 240.0};
    /** A lock is accepted at a step only with its end at least this far inside the step. */
    public static final double END_MARGIN_SEC = 10.0;
    /** Sweep of heard ends inside one in-hand head (the bench's step). */
    static final double SWEEP_FROM_SEC = 16.0, SWEEP_STEP_SEC = 8.0;
    /** Out-of-order end-verification window length (seconds) around expected clip end. */
    public static final double THEME_END_WIN_SEC = 20.0;
    /** Prior-guided probe window length (seconds) read first around stored show opening start. */
    public static final double PRIOR_PROBE_SEC = 15.0;
    /** Minimum song overlap (seconds) required inside the short prior probe to locate a theme clip. */
    static final double PRIOR_MIN_OVERLAP_SEC = 8.0;
    /** Prefix window length (seconds) verified strictly once a prior probe locates the song start. */
    static final double PRIOR_PREFIX_SEC = 20.0;
    /** Most stored sibling results read when estimating a show's prior opening start. */
    static final int PRIOR_READ_CAP = 16;
    /** Trailing zero pad (seconds) so a 20 s prefix at the step boundary stays inside topLag's range. */
    static final double THEME_LOCATE_PAD_SEC = 2.0;
    /** Minimum unpadded prefix overlap (seconds) in the read step to lock a theme clip. */
    static final double THEME_MIN_PREFIX_SEC = 18.0;
    /** Offline bench gate for this path (wrong=0, story cut within the p49 baseline). */
    static boolean benchGateOk = true;
    /** Optional test sink for step log lines; null in production. */
    static List<String> testStepLog;
    /** Package-private counters for tests verifying the fast pass uses the windowed path. */
    static int windowedStepCalls;
    static int fullStepCalls;

    private static void logStep(String line) {
        List<String> sink = testStepLog;
        if (sink != null) sink.add(line);
        try { android.util.Log.i("OneAhead", line); } catch (Throwable ignored) { }
    }

    private FastIntro() {
    }

    /** One raw template lock on the audio in hand (untrimmed file-clock edges). */
    public static final class Found {
        public final double start, end, conf;
        public final int support;

        public Found(double start, double end, double conf, int support) {
            this.start = start; this.end = end; this.conf = conf; this.support = support;
        }

        public double length() {
            return end - start;
        }
    }

    /** Highest template support in the list, 0 when empty (the start line's number). */
    public static int maxSupport(List<LiveEarTemplate.Template> tpls) {
        int best = 0;
        if (tpls != null) for (LiveEarTemplate.Template t : tpls) best = Math.max(best, t.support);
        return best;
    }

    /** Prepares templates once so progressive steps do not recompute core/pre/post spectra. */
    static List<LiveEarMatcher.Prepared> prepare(List<LiveEarTemplate.Template> tpls) {
        List<LiveEarMatcher.Prepared> preps = new ArrayList<>();
        if (tpls == null || tpls.isEmpty()) return preps;
        Correlator corr = new Correlator();
        for (LiveEarTemplate.Template t : tpls) {
            LiveEarMatcher.Prepared p = LiveEarMatcher.prepare(t, corr);
            if (p != null) preps.add(p);
        }
        return preps;
    }

    /**
     * First sweep grid point strictly past {@code prevHeadEnd}: when the previous step
     * returned null on an identical head prefix, every grid point &lt;= {@code prevHeadEnd}
     * is provably unchanged and needs no repeat. Returns {@link #SWEEP_FROM_SEC} before
     * any sweep ran.
     */
    static double nextSweepFrom(double prevHeadEnd) {
        if (!(prevHeadEnd >= SWEEP_FROM_SEC)) return SWEEP_FROM_SEC;
        long steps = (long) Math.floor((prevHeadEnd - SWEEP_FROM_SEC) / SWEEP_STEP_SEC) + 1L;
        return SWEEP_FROM_SEC + steps * SWEEP_STEP_SEC;
    }

    /**
     * First template lock inside the head in hand, sweeping heard ends like the live
     * poll. Null when nothing locks. The head must start at file 0 (a target head).
     */
    public static Found match(List<LiveEarTemplate.Template> tpls, Track head, double durationSec) {
        return matchPrepared(prepare(tpls), head, durationSec, SWEEP_FROM_SEC);
    }

    /** Same match resuming the heard-end sweep from {@code fromSec}. */
    public static Found match(List<LiveEarTemplate.Template> tpls, Track head, double durationSec, double fromSec) {
        return matchPrepared(prepare(tpls), head, durationSec, fromSec);
    }

    /** Same match over already-prepared templates, resuming from {@code fromSec}. */
    static Found matchPrepared(List<LiveEarMatcher.Prepared> preps, Track head, double durationSec, double fromSec) {
        if (preps == null || preps.isEmpty() || head == null || head.n <= 0 || !(durationSec > 0)) return null;
        long t0 = System.currentTimeMillis();
        try {
            if (fromSec <= SWEEP_FROM_SEC) {
                for (LiveEarMatcher.Prepared p : preps) {
                    if (p != null) { p.bestScore = 0.0; p.bestAt = -1.0; }
                }
            }
            double headEnd = head.end();
            if (headEnd < SWEEP_FROM_SEC) return null;
            LiveEarMatcher.Config cfg = new LiveEarMatcher.Config();
            double start = Math.max(SWEEP_FROM_SEC, fromSec);
            for (double he = start; ; he += SWEEP_STEP_SEC) {
                double at = Math.min(he, headEnd);
                for (LiveEarMatcher.Prepared p : preps) {
                    LiveEarMatcher.Decision d =
                            LiveEarMatcher.matchExtended(p, head, at, durationSec, 0, cfg);
                    if (d != null) return new Found(d.start, d.end, d.conf, p.template.support);
                }
                if (at >= headEnd) break;
            }
            return null;
        } catch (RuntimeException bad) {
            return null;
        } finally {
            logStep(stepLine(head.end(), "templates", preps.size(), System.currentTimeMillis() - t0));
        }
    }

    /**
     * Diagnostic line per template from values already in hand (no repeated sweep).
     * Never throws.
     */
    static List<String> bestLines(List<LiveEarMatcher.Prepared> preps, Track head, double durationSec) {
        List<String> out = new ArrayList<>();
        try {
            if (preps == null || preps.isEmpty() || head == null || head.n <= 0 || !(durationSec > 0)) return out;
            double headEnd = head.end();
            LiveEarMatcher.Config cfg = new LiveEarMatcher.Config();
            boolean anyUnseen = false;
            for (LiveEarMatcher.Prepared p : preps) {
                if (p != null && p.template != null && p.template.core != null && p.bestAt < 0) {
                    anyUnseen = true;
                    break;
                }
            }
            if (anyUnseen && headEnd >= SWEEP_FROM_SEC) {
                for (double he = SWEEP_FROM_SEC; ; he += SWEEP_STEP_SEC) {
                    double at = Math.min(he, headEnd);
                    for (LiveEarMatcher.Prepared p : preps) {
                        LiveEarMatcher.matchExtended(p, head, at, durationSec, 0, cfg);
                    }
                    if (at >= headEnd) break;
                }
            }
            for (LiveEarMatcher.Prepared p : preps) {
                if (p == null || p.template == null || p.template.core == null) continue;
                out.add(bestLine(p.template.slot, p.template.start(), p.template.end(),
                        p.bestAt >= 0 ? p.bestScore : 0.0, cfg.nccMin,
                        p.bestAt >= 0 ? p.bestAt : headEnd));
            }
        } catch (RuntimeException ignored) {
        }
        return out;
    }

    /** True when the lock's end lies at least {@link #END_MARGIN_SEC} inside the read step. */
    public static boolean endInside(Found f, double readEndSec) {
        return f != null && f.end <= readEndSec - END_MARGIN_SEC;
    }

    /** The delivered edges: the listener merge's inward trims, or null when nothing is left. */
    public static double[] trimmed(Found f) {
        if (f == null) return null;
        double s = f.start + ListenerSource.START_TRIM_S, e = f.end - ListenerSource.END_TRIM_S;
        return e > s ? new double[]{s, e} : null;
    }

    /**
     * True when a fast template match is dramatically shorter (< 72% and >= 20 s shorter)
     * than the season's own verified neighbour detector intros (median >= 30 s across >= 2 eps).
     * Blocks truncated loud-middle LiveEar templates from being delivered as full auto-skip openings. Pure.
     */
    static boolean isPartialTemplateVsNeighbours(double len, List<double[]> neighbours) {
        if (neighbours == null || neighbours.size() < 2 || !Double.isFinite(len)) return false;
        double[] lens = new double[neighbours.size()];
        int n = 0;
        for (double[] se : neighbours) {
            if (se == null || se.length < 2) continue;
            double d = se[1] - se[0];
            if (Double.isFinite(d) && d >= ListenerSource.INTRO_MIN_S && d <= ListenerSource.INTRO_MAX_S) {
                lens[n++] = d;
            }
        }
        if (n < 2) return false;
        java.util.Arrays.sort(lens, 0, n);
        double med = (n % 2 == 1) ? lens[n / 2] : 0.5 * (lens[n / 2 - 1] + lens[n / 2]);
        return med >= 30.0 && len < med * 0.72 && (med - len) >= 20.0;
    }

    /**
     * The fast-path decision for one lock: "deliver", "button", or "none:&lt;why&gt;".
     * Neighbours are the stored detector intro ranges of other season episodes
     * ({@link #neighbourIntros}); only their lengths compare.
     */
    public static String decision(Found f, List<double[]> neighbours) {
        if (f == null) return "none:no-match";
        double len = f.length();
        if (!(len >= ListenerSource.INTRO_MIN_S && len <= ListenerSource.INTRO_MAX_S)) return "none:length";
        if (!(f.conf >= ListenerSource.MIN_CONF)) return "none:conf";
        if (trimmed(f) == null) return "none:trimmed-empty";
        if (isPartialTemplateVsNeighbours(len, neighbours)) return "none:partial-template";
        if (f.support >= ListenerSource.MIN_SUPPORT) return benchGateOk ? "deliver" : "button";
        if (f.support == 1) {
            if (ListenerSource.neighbourAgreements(len, neighbours)
                    >= ListenerSource.NEIGHBOUR_MIN_EPISODES) return benchGateOk ? "deliver" : "button";
            return "button";
        }
        return "none:support-0";
    }

    /** Most neighbour episodes read for one decision (the rule needs two). */
    static final int NEIGHBOUR_READ_CAP = 8;

    /**
     * Stored detector intros of the season's other episodes (one {start, end} per
     * distinct episode, plain detector results bound to each stored feature's file
     * identity, the playing track's language only): the same gather the listener
     * deposits for its merge, read here in the worker. Never throws.
     */
    public static List<double[]> neighbourIntros(File featureDir, String videoId, String lang) {
        List<double[]> out = new ArrayList<>();
        try {
            if (featureDir == null || videoId == null || videoId.isEmpty()) return out;
            File parent = featureDir.getParentFile();
            if (parent == null || !featureDir.isDirectory()) return out;
            String season = LiveEarTemplate.seasonOf(videoId);
            if (season.isEmpty()) return out;
            String key = OneAheadStores.key(season, 0, 0);
            final String prefix = key.substring(0, key.length() - 3);
            File[] fs = featureDir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix)
                    && n.indexOf("live-") < 0
                    && !new File(d, n.substring(0, n.length() - 5) + ".liveinfo").isFile());
            if (fs == null) return out;
            java.util.Arrays.sort(fs, (a, b) -> a.getName().compareTo(b.getName()));
            File resultsDir = new File(parent, "results");
            OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(featureDir);
            OneAheadStores.ResultStore results = new OneAheadStores.ResultStore(resultsDir);
            java.util.Set<String> seen = new java.util.HashSet<>();
            java.util.Set<String> seenResultKeys = new java.util.HashSet<>();
            seen.add(videoId);
            String selfResultKey = OneAheadStores.key(videoId, 0, 0);
            seenResultKeys.add(selfResultKey);
            String want = TrackChooser.normalize(lang);
            for (File f : fs) {
                if (out.size() >= NEIGHBOUR_READ_CAP) break;
                EpisodeFeatures e = store.load(f.getName().substring(0, f.getName().length() - 5));
                if (e == null || e.id == null || seen.contains(e.id)) continue;
                String have = TrackChooser.normalize(e.language);
                if (!want.isEmpty() && !have.isEmpty() && !want.equals(have)) continue;
                OneAheadResult r = results.load(e.id, e.fileSize, e.headHash);
                if (r == null) continue;
                for (OneAheadResult.Segment s : r.segments) {
                    if ("intro".equals(s.type) && OneAheadResult.SOURCE.equals(s.source) && s.end > s.start) {
                        seen.add(e.id);
                        seenResultKeys.add(OneAheadStores.key(e.id, 0, 0));
                        out.add(new double[]{s.start, s.end});
                        break;
                    }
                }
            }
            // When a season was played via large files while features/ holds smaller stand-in
            // .oafc copies, results.load(id, proxySize, proxyHash) misses every neighbour. Also scan
            // confirmed non-provisional season .oars records directly so partial-template guard sees
            // the season's true opening length.
            if (out.size() < NEIGHBOUR_READ_CAP && resultsDir.isDirectory()) {
                File[] rfs = resultsDir.listFiles((d, n) -> n.endsWith(".oars") && n.startsWith(prefix));
                if (rfs != null) {
                    java.util.Arrays.sort(rfs, (a, b) -> a.getName().compareTo(b.getName()));
                    for (File rf : rfs) {
                        if (out.size() >= NEIGHBOUR_READ_CAP) break;
                        String rn = rf.getName();
                        String rKey = rn.substring(0, rn.length() - 5);
                        if (seenResultKeys.contains(rKey)) continue;
                        OneAheadResult r = results.loadAnyFile(rf, rKey);
                        if (r == null || r.segments == null) continue;
                        for (OneAheadResult.Segment s : r.segments) {
                            if ("intro".equals(s.type) && !s.provisional
                                    && (OneAheadResult.SOURCE.equals(s.source) || OneAheadResult.THEME.equals(s.source))
                                    && s.end > s.start) {
                                seenResultKeys.add(rKey);
                                out.add(new double[]{s.start, s.end});
                                break;
                            }
                        }
                    }
                }
            }
        } catch (RuntimeException bad) {
            // No corroboration is a safe answer.
        }
        return out;
    }

    // ---- the job's log lines (pure, so tests pin the exact wording) ----

    public static String startLine(String vid, String src, int support) {
        return "fast-intro start vid=" + vid + " src=" + src + " template=support " + support;
    }

    public static String startLine(String vid, String src, int support, long delayMs) {
        return startLine(vid, src, support) + " delayMs=" + Math.max(0L, delayMs);
    }

    public static String sourceLine(String source, String lang, String why) {
        String l = lang == null || lang.isEmpty() ? "-" : lang;
        return "fast-intro source=" + source + " lang=" + l + " why=" + why;
    }

    public static String readLine(double toSec, long bytes, long ms) {
        return String.format(Locale.US, "fast-intro read to=%d bytes=%d ms=%d",
                Math.round(toSec), bytes, ms);
    }

    public static String matchLine(Found f, long atMs, String decision) {
        return String.format(Locale.US, "fast-intro match intro=%.1f-%.1f conf=%.2f at_ms=%d decision=%s",
                f.start, f.end, f.conf, atMs, decision);
    }

    public static String skipLine(String why) {
        return "fast-intro skip why=" + why;
    }

    /** Target-only fall-through line when a slow target has no usable fast stand-in (pure, pinned by test). */
    public static String targetOnlyLine(double estSec) {
        return "fast-intro target-only est_s=" + Math.round(estSec) + " why=no-stand-in";
    }

    public static String bestLine(int slot, double coreStart, double coreEnd,
                                  double score, double need, double atSec) {
        return String.format(Locale.US, "fast-intro best slot=%d core=%.2f-%.2f score=%.2f need=%.2f at=%.1f",
                slot, coreStart, coreEnd, score, need, atSec);
    }

    public static String themeLine(String clip, double start, double end,
                                   double lagNcc, double median, int hiN, long atMs) {
        return String.format(Locale.US,
                "fast-intro theme clip=%s intro=%.1f-%.1f lag=%.2f med=%.2f hi=%d at_ms=%d",
                clip, start, end, lagNcc, median, hiN, atMs);
    }

    /** After-read cost of one fast-pass part: to=<45|120|240> what=<templates|theme> n=<things compared> ms=<duration>. */
    public static String stepLine(double toSec, String what, int n, long ms) {
        return String.format(Locale.US, "fast-intro step to=%d what=%s n=%d ms=%d",
                Math.round(toSec), what, n, ms);
    }

    /** Per-step cost split of the windowed theme compare only: prep=<8k buffer> feats=<frame feats>
     * coarse=<energy match> refine=<band polish+verify>. Prior-probe and end-window verify CPU is
     * timed in the step ms / prior ms instead (see priorVerifyLine), never in these parts. */
    public static String splitLine(long prep, long feats, long coarse, long refine, long ms) {
        return String.format(Locale.US, "fast-intro step split prep=%d feats=%d coarse=%d refine=%d ms=%d",
                prep, feats, coarse, refine, ms);
    }

    /** Prior verify cost (prefix + end + interior band verifies across hits), untimed in priorLine. */
    public static String priorVerifyLine(long ms) {
        return String.format(Locale.US, "fast-intro prior verify ms=%d", ms);
    }

    /** Prior-guided probe log line: prior start, probed window, hit/miss, compare ms. */
    public static String priorLine(double priorStart, double fromSec, double toSec, boolean hit, long ms) {
        return String.format(Locale.US, "fast-intro prior at=%.1f win=%.1f-%.1f hit=%s ms=%d",
                priorStart, fromSec, toSec, hit ? "yes" : "no", ms);
    }

    /** Prior-guided skip log line: one of these is emitted for every silent prior exit. Pure. */
    public static String priorSkipLine(String why, String detail) {
        String w = why == null || why.isEmpty() ? "-" : why;
        String d = detail == null ? "" : detail.trim();
        return d.isEmpty() ? "fast-intro prior skip why=" + w
                : "fast-intro prior skip why=" + w + " " + d;
    }

    /** Most likely opening start (s) from stored sibling results (same season, else same show), or -1. Never throws. */
    public static double priorIntroStart(File resultsDir, String videoId) {
        try {
            List<Double> starts = priorIntroStarts(resultsDir, videoId);
            if (starts.isEmpty()) return -1.0;
            int mid = starts.size() / 2;
            return (starts.size() & 1) == 1 ? starts.get(mid) : 0.5 * (starts.get(mid - 1) + starts.get(mid));
        } catch (RuntimeException ignored) { return -1.0; }
    }

    /** Sorted stored sibling intro starts (same season, else same show), empty when none. Never throws. */
    public static List<Double> priorIntroStarts(File resultsDir, String videoId) {
        List<Double> out = new ArrayList<>();
        try {
            if (resultsDir == null || !resultsDir.isDirectory() || videoId == null || videoId.isEmpty()) return out;
            String selfName = OneAheadStores.key(videoId, 0, 0) + ".oars";
            OneAheadStores.ResultStore rs = new OneAheadStores.ResultStore(resultsDir);
            String season = LiveEarTemplate.seasonOf(videoId), meta = PlayingChecks.metaIdOf(videoId);
            List<Double> starts = null;
            if (!season.isEmpty()) {
                starts = rs.introStartsForPrefix(seasonBase(season), selfName, PRIOR_READ_CAP);
            }
            if ((starts == null || starts.isEmpty()) && !meta.isEmpty() && !meta.equals(season)) {
                starts = rs.introStartsForPrefix(seasonBase(meta), selfName, PRIOR_READ_CAP);
            }
            if (starts != null) out.addAll(starts);
        } catch (RuntimeException ignored) { }
        java.util.Collections.sort(out);
        return out;
    }

    /**
     * Sibling result-file base for a season (or show): the sanitized id without the
     * {@code "_0_0"} size/hash suffix. The old "key minus 3 chars" form kept a trailing
     * {@code "_"}, which only matches siblings whose id continues with a sanitized
     * separator (colon ids) and never matches bench ids ({@code show_s01e02} continues
     * with {@code e}); callers match this base boundary-aware instead.
     */
    static String seasonBase(String season) {
        String k = OneAheadStores.key(season, 0, 0);
        return k.endsWith("_0_0") ? k.substring(0, k.length() - 4) : k;
    }

    /** Short probe window [from, to) around a prior opening start, or null when out of range. */
    public static double[] priorProbeWindow(double priorStart, double durationSec) {
        if (!(priorStart >= 0.0) || !(durationSec > 0.0) || priorStart >= durationSec - PRIOR_MIN_OVERLAP_SEC) return null;
        double from = Math.max(0.0, priorStart - OneAheadThemeMatcher.TRIM_S);
        double to = Math.min(durationSec, from + PRIOR_PROBE_SEC);
        if (to - from < PRIOR_MIN_OVERLAP_SEC) from = Math.max(0.0, to - PRIOR_PROBE_SEC);
        if (to - from < PRIOR_MIN_OVERLAP_SEC) return null;
        return new double[]{Math.round(from * 10.0) / 10.0, Math.round(to * 10.0) / 10.0};
    }

    /**
     * Probe window over stored sibling starts: keeps the short 15 s {@link #priorProbeWindow}
     * around the median whenever every stored start already fits inside it with at least
     * {@link #PRIOR_MIN_OVERLAP_SEC} of song overlap, and widens to {@code [min-10, max+15]}
     * when stored starts spread wider (e.g. Ergo Proxy S1: 63 s, 94 s -> 53.0-109.0, covering
     * E12's 57 s start). Same validation and 0.1 s rounding as {@link #priorProbeWindow}.
     */
    public static double[] priorSpreadWindow(List<Double> starts, double durationSec) {
        try {
            if (starts == null || starts.isEmpty() || !(durationSec > 0.0)) return null;
            List<Double> valid = new ArrayList<>(starts.size());
            for (Double s : starts) {
                if (s != null && s >= 0.0) valid.add(s);
            }
            if (valid.isEmpty()) return null;
            java.util.Collections.sort(valid);
            double min = valid.get(0), max = valid.get(valid.size() - 1);
            if (min >= durationSec - PRIOR_MIN_OVERLAP_SEC) return null;
            int mid = valid.size() / 2;
            double median = (valid.size() & 1) == 1 ? valid.get(mid)
                    : 0.5 * (valid.get(mid - 1) + valid.get(mid));
            double[] shortWin = priorProbeWindow(median, durationSec);
            if (shortWin != null && min >= shortWin[0] - 1e-9
                    && max <= shortWin[1] - PRIOR_MIN_OVERLAP_SEC + 1e-9) {
                return shortWin;
            }
            double from = Math.max(0.0, min - 10.0);
            double to = Math.min(durationSec, max + 15.0);
            if (to - from < PRIOR_MIN_OVERLAP_SEC) from = Math.max(0.0, to - PRIOR_MIN_OVERLAP_SEC);
            if (to - from < PRIOR_MIN_OVERLAP_SEC) return null;
            return new double[]{Math.round(from * 10.0) / 10.0, Math.round(to * 10.0) / 10.0};
        } catch (RuntimeException ignored) { return null; }
    }

    /**
     * SP-32 tight prior window: stored start -5 s to stored start +25 s (~30 s of
     * audio). Keeps the cheap SP-16 shortcut (episode 2+ song-start locate) while
     * the 9.9 s E23 probe (45-136 s, 21.5 MB at the old 4.0 MB/s floor) can never
     * recur. Same validation and 0.1 s rounding as {@link #priorProbeWindow}.
     */
    public static final double PRIOR_TIGHT_BEFORE_SEC = 5.0;
    public static final double PRIOR_TIGHT_AFTER_SEC = 25.0;
    /** A later read splits around a retained prior head only when the overlap saves at least this much audio. */
    public static final double PRIOR_REUSE_MIN_SAVE_SEC = 5.0;

    /** Tight 30 s probe window [priorStart-5, priorStart+25] around one stored start, or null when out of range. */
    public static double[] priorTightWindow(double priorStart, double durationSec) {
        if (!(priorStart >= 0.0) || !(durationSec > 0.0) || priorStart >= durationSec - PRIOR_MIN_OVERLAP_SEC) return null;
        double from = Math.max(0.0, priorStart - PRIOR_TIGHT_BEFORE_SEC);
        double to = Math.min(durationSec, from + PRIOR_TIGHT_BEFORE_SEC + PRIOR_TIGHT_AFTER_SEC);
        if (to - from < PRIOR_MIN_OVERLAP_SEC) from = Math.max(0.0, to - PRIOR_TIGHT_BEFORE_SEC - PRIOR_TIGHT_AFTER_SEC);
        if (to - from < PRIOR_MIN_OVERLAP_SEC) return null;
        return new double[]{Math.round(from * 10.0) / 10.0, Math.round(to * 10.0) / 10.0};
    }

    /** Tight window around the median stored sibling start (same season, else show), or null when none. */
    public static double[] priorTightWindowForStarts(List<Double> starts, double durationSec) {
        try {
            if (starts == null || starts.isEmpty() || !(durationSec > 0.0)) return null;
            List<Double> valid = new ArrayList<>(starts.size());
            for (Double s : starts) {
                if (s != null && s >= 0.0) valid.add(s);
            }
            if (valid.isEmpty()) return null;
            java.util.Collections.sort(valid);
            int mid = valid.size() / 2;
            double median = (valid.size() & 1) == 1 ? valid.get(mid)
                    : 0.5 * (valid.get(mid - 1) + valid.get(mid));
            return priorTightWindow(median, durationSec);
        } catch (RuntimeException ignored) { return null; }
    }

    /**
     * SP-32 reuse: missing sub-ranges of [reqFrom, reqTo) not covered by the retained
     * prior head [priorFrom, priorTo), at decoded-audio time granularity. Returns one
     * range (the whole request, no split) when there is no usable overlap or the overlap
     * saves less than {@link #PRIOR_REUSE_MIN_SAVE_SEC} of audio; else the 1-2 gaps
     * around the overlap so the caller fetches only what is missing and joins only
     * contiguous Tracks (never stitches raw MKV bytes across a gap).
     */
    public static List<double[]> priorMissingRanges(double priorFrom, double priorTo,
                                                    double reqFrom, double reqTo) {
        List<double[]> out = new ArrayList<>(2);
        if (!(reqTo > reqFrom)) return out;
        if (!(priorTo > priorFrom)) {
            out.add(new double[]{reqFrom, reqTo});
            return out;
        }
        double lo = Math.max(reqFrom, priorFrom), hi = Math.min(reqTo, priorTo);
        double saved = hi - lo;
        if (!(saved >= PRIOR_REUSE_MIN_SAVE_SEC)) {
            out.add(new double[]{reqFrom, reqTo});
            return out;
        }
        if (reqFrom < lo - 1e-9) out.add(new double[]{reqFrom, lo});
        if (hi < reqTo - 1e-9) out.add(new double[]{hi, reqTo});
        return out;
    }

    /** First hit from a short prior probe: locates where to read next; never delivers a skip alone. */
    static final class ProbeHit {
        final OneAheadThemes.Cand cand;
        final double speed, coreStart, coreEnd, lagNcc;
        final float[] thp;
        ProbeHit(OneAheadThemes.Cand cand, double speed, double coreStart, double coreEnd, double lagNcc, float[] thp) {
            this.cand = cand; this.speed = speed; this.coreStart = coreStart;
            this.coreEnd = coreEnd; this.lagNcc = lagNcc; this.thp = thp;
        }
    }

    /**
     * Sample-level locate kept for the existing prior-probe self-tests only (like
     * {@link #matchThemeStepFull}): the live prior path uses the band-only overload
     * below, so no whole-probe prep FFT or sample verify runs on the live step.
     */
    static ProbeHit locateThemeInProbe(OneAheadThemes.Cand c, OneAheadThemeMatcher.PreparedEp pep, double durationSec) {
        try {
            if (c == null || pep == null || !(durationSec > 0.0)) return null;
            int sr = OneAheadThemeMatcher.SR, minOv = (int) (PRIOR_MIN_OVERLAP_SEC * sr), m = pep.epp.length;
            if (m < minOv) return null;
            ProbeHit best = null;
            for (int k = 0; k < OneAheadThemeMatcher.SPEEDS.length; k++) {
                if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) { System.out.println("sp59 speed refused f=" + OneAheadThemeMatcher.SPEEDS[k]); continue; }
                float[] thp = c.thp(k);
                if (thp == null || thp.length < (int) (THEME_MIN_PREFIX_SEC * sr)) continue;
                int n = thp.length;
                double[] lag = pep.peakLags(pep.xcorr(thp, 0), OneAheadThemeMatcher.energy(thp), n, 0, minOv,
                        true, -(m - minOv), n - minOv, false, 0, -1)[0];
                if (lag == null || lag[1] < ThemeLive.LOCATE_NCC) continue;
                int epCore = -(int) lag[0];
                double coreStart = pep.off + epCore / (double) sr, coreEnd = coreStart + n / (double) sr;
                if (coreStart < 0 || coreEnd > durationSec + 1.0) continue;
                List<double[]> wins = OneAheadThemeMatcher.winNccs(thp, pep.epp, epCore);
                if (!wins.isEmpty()) {
                    double mx = -1.0;
                    for (double[] w : wins) if (w[1] > mx) mx = w[1];
                    if (mx < ThemeLive.GOOD_ABS) continue;
                } else if (lag[1] < ThemeLive.GOOD_ABS) continue;
                if (best == null || lag[1] > best.lagNcc) {
                    best = new ProbeHit(c, OneAheadThemeMatcher.SPEEDS[k], coreStart, coreEnd, lag[1], thp);
                }
            }
            return best;
        } catch (RuntimeException ignored) { return null; }
    }

    /** Locates one theme candidate inside a short raw probe (~15 s) in band space; only decides where to read next. Never throws. */
    static ProbeHit locateThemeInProbe(OneAheadThemes.Cand c, float[] probeRaw, double probeOff, double durationSec) {
        try {
            if (c == null || probeRaw == null || !(durationSec > 0.0)) return null;
            int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP;
            int minOv = (int) (PRIOR_MIN_OVERLAP_SEC * sr), m = probeRaw.length;
            if (m < minOv) return null;
            ThemeCoarse.Feats hf = ThemeCoarse.featsRaw(probeRaw);
            if (hf == null || hf.t == 0) return null;
            ThemeCoarse.Feats hd = ThemeCoarse.downsample(hf);
            int loF = ThemeCoarse.ceilDiv(-(m - minOv), hopS);
            ProbeHit best = null;
            for (int k = 0; k < OneAheadThemeMatcher.SPEEDS.length; k++) {
                if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) { System.out.println("sp59 speed refused f=" + OneAheadThemeMatcher.SPEEDS[k]); continue; }
                float[] th = c.th(k);
                if (th == null || th.length < (int) (THEME_MIN_PREFIX_SEC * sr)) continue;
                int n = th.length;
                ThemeCoarse.Feats cf = c.coarseFeat(k);
                if (cf == null) continue;
                ThemeCoarse.Feats cd = ThemeCoarse.downsample(cf);
                ThemeCoarse.Corr co = correlateCoarse(cd, hd, -(m - minOv), n - minOv);
                if (co.s.length == 0) continue;
                int hiF = Math.floorDiv(n - minOv, hopS);
                int loC = (int) Math.floor(loF / (double) ThemeCoarse.COARSE_STEP) - 1;
                int hiC = (int) Math.ceil(hiF / (double) ThemeCoarse.COARSE_STEP) + 1;
                int[] kcs = ThemeCoarse.peaks(co, Math.max(loC, co.kMinF), Math.min(hiC, co.kMinF + co.s.length - 1),
                        (ThemeCoarse.SEP_F + ThemeCoarse.COARSE_STEP - 1) / ThemeCoarse.COARSE_STEP,
                        (ThemeCoarse.EXCL_F + ThemeCoarse.COARSE_STEP - 1) / ThemeCoarse.COARSE_STEP);
                for (int kc : kcs) {
                    int kf0 = kc * ThemeCoarse.COARSE_STEP;
                    int kf = ThemeCoarse.refineBand(cf, hf, kf0, loF, hiF);
                    double v = ThemeCoarse.bandNccAt(cf, hf, kf);
                    if (v < ThemeLive.GOOD_ABS) continue;
                    int epCore = -kf * hopS;
                    double coreStart = probeOff + epCore / (double) sr, coreEnd = coreStart + n / (double) sr;
                    // A start before the file cannot be verified downstream, so reject it
                    // instead of clamping. A negative epCore with coreStart >= 0 (theme
                    // began before this probe window) stays valid.
                    if (coreStart < 0 || coreEnd > durationSec + 1.0) continue;
                    if (best == null || v > best.lagNcc) {
                        best = new ProbeHit(c, OneAheadThemeMatcher.SPEEDS[k], coreStart, coreEnd, v, null);
                    }
                }
                // No early break on a strong speed-0 locate: a wrong-speed hit that
                // still clears the gate must not hide the correct-speed alignment, and
                // the probe is short enough that trying every speed is bounded.
            }
            return best;
        } catch (RuntimeException ignored) { return null; }
    }

    /** Full strict prefix verification for a prior-probe hit on {@code prefTrack}: band-energy
     * only (same gates as {@link #verifyPrefixBand}). Never throws. */
    static ThemeFound verifyThemePrefixAt(ProbeHit hit, Track prefTrack, double durationSec) {
        try {
            if (hit == null || hit.cand == null || hit.cand.core == null
                    || prefTrack == null || prefTrack.n <= 0 || !(durationSec > 0.0)) return null;
            int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP, minOv = (int) (THEME_MIN_PREFIX_SEC * sr);
            int ki = -1;
            for (int k = 0; k < OneAheadThemeMatcher.SPEEDS.length; k++)
                if (OneAheadThemeMatcher.SPEEDS[k] == hit.speed) { ki = k; break; }
            if (ki < 0) return null;
            if (!Sp59Tempo.rescaleOk(hit.speed)) { System.out.println("sp59 speed refused f=" + hit.speed); return null; }
            float[] th = hit.cand.th(ki);
            ThemeCoarse.Feats cf = hit.cand.coarseFeat(ki);
            float[] rawPref = to8k(prefTrack);
            if (th == null || cf == null || rawPref.length < minOv) return null;
            ThemeCoarse.Feats hf = ThemeCoarse.featsRaw(rawPref);
            // Global band peak over the prefix read, as the baseline step search does over its
            // heads: the probe locate accepted an 8 s-overlap peak, so with a repetitive theme
            // (e.g. [A A B]) the template head can lock onto a later repeat. The global peak
            // over the longer prefix read (which extends past the repeat) then sits at the true
            // in-template offset and disagrees, and the hit is rejected (0.25 s probe-vs-peak
            // gate before and after the +-3-frame refine from the peak). Same 0.25 s tolerance
            // as the old sample re-search. One FFT
            // correlation over the same bounds (not a per-lag bandNccAt loop).
            int kf0 = (int) Math.round((prefTrack.offset - hit.coreStart) * sr / (double) hopS);
            ThemeCoarse.Corr co = ThemeCoarse.correlate(cf, hf, -(rawPref.length - minOv), th.length - minOv);
            if (co.s.length == 0) return null;
            int best = co.kMinF;
            for (int i = 1; i < co.s.length; i++) if (co.s[i] > co.s[best - co.kMinF]) best = co.kMinF + i;
            if (Math.abs(best - kf0) * hopS > sr / 4) return null;
            int kf = ThemeCoarse.refineBand(cf, hf, best, best - 3, best + 3);
            if (Math.abs(kf - kf0) * hopS > sr / 4) return null;
            int epCore = -kf * hopS;
            if (epCore + th.length <= hf.t * hopS + ThemeCoarse.WIN)
                return verifyFullBand(hit.cand, cf, hf, kf, hit.speed, prefTrack.offset, prefTrack.end(), durationSec, th.length);
            return verifyPrefixBand(hit.cand, cf, hf, kf, hit.speed, prefTrack.offset, durationSec, minOv, th.length);
        } catch (RuntimeException ignored) { return null; }
    }

    static void emitStepLog(double toSec, String what, int n, long ms) {
        logStep(stepLine(toSec, what, n, ms));
    }

    static void emitSplitLog(long[] split, long ms) {
        if (split == null) return;
        logStep(splitLine(split[0], split[1], split[2], split[3], ms));
    }

    /** One verified full-length theme-clip match on the fast pass (or pending end-window verification). */
    public static final class ThemeFound {
        public final String clip;
        public final double start, end, coreStart, coreEnd, speed;
        public final double lagNcc, median;
        public final int hiN;
        public final boolean needsEndWindow;
        final OneAheadThemeStore.Core core;
        final double[] prefixWins;
        final float[] thp;

        ThemeFound(String clip, double start, double end, double coreStart, double coreEnd, double speed,
                   double lagNcc, double median, int hiN, boolean needsEndWindow,
                   OneAheadThemeStore.Core core, double[] prefixWins, float[] thp) {
            this.clip = clip; this.start = start; this.end = end;
            this.coreStart = coreStart; this.coreEnd = coreEnd; this.speed = speed;
            this.lagNcc = lagNcc; this.median = median; this.hiN = hiN;
            this.needsEndWindow = needsEndWindow; this.core = core;
            this.prefixWins = prefixWins; this.thp = thp;
        }
    }

    /** Converts a 4 kHz Track window to 8 kHz samples via the 6-point interpolator of ThemeLiveFeed. */
    static float[] to8k(Track t) {
        if (t == null || t.n <= 0) return new float[0];
        int n = t.n;
        float[] x = new float[n + 5];
        x[0] = x[1] = t.at(0);
        for (int i = 0; i < n; i++) x[i + 2] = t.at(i);
        x[n + 2] = x[n + 3] = x[n + 4] = t.at(n - 1);
        return ThemeLiveFeed.up2(x, n);
    }

    /** Matches ranked opening theme clips against the head in hand via the bounded windowed path. */
    static ThemeFound matchThemeStep(FastThemeState st, List<OneAheadThemes.Cand> cands,
                                     Track head, double durationSec) {
        return matchThemeStepWindowed(st, cands, null, head, durationSec);
    }

    /** Same bounded windowed match with already-ready lookahead candidates so one PreparedEp covers the step. */
    static ThemeFound matchThemeStep(FastThemeState st, List<OneAheadThemes.Cand> cands,
                                     List<OneAheadThemes.Cand> lookahead, Track head, double durationSec) {
        return matchThemeStepWindowed(st, cands, lookahead, head, durationSec, true);
    }

    static ThemeFound matchThemeStepNoLog(FastThemeState st, List<OneAheadThemes.Cand> cands,
                                          List<OneAheadThemes.Cand> lookahead, Track head, double durationSec) {
        return matchThemeStepWindowed(st, cands, lookahead, head, durationSec, false);
    }

    /** Matches ranked opening theme clips against the head in hand (in-place when covered, else prefix + end window). */
    static ThemeFound matchThemeStep(List<OneAheadThemes.Cand> cands, Track head, double durationSec) {
        return matchThemeStepFull(cands, head, durationSec);
    }

    /** Unchanged full-head theme search, kept package-private for test edge and timing comparison. */
    static ThemeFound matchThemeStepFull(List<OneAheadThemes.Cand> cands, Track head, double durationSec) {
        fullStepCalls++;
        try {
            if (cands == null || cands.isEmpty() || head == null || head.n <= 0 || !(durationSec > 0)) return null;
            float[] epx = to8k(head), eppFull = null, eppPad = null;
            int sr = OneAheadThemeMatcher.SR;
            if (epx.length < (int) (THEME_MIN_PREFIX_SEC * sr)) return null;
            for (OneAheadThemes.Cand c : cands) {
                if (c == null || c.thp(0) == null) continue;
                int minFullLen = (int) (c.thp(0).length * OneAheadThemeMatcher.SPEEDS[1]);
                if (epx.length >= minFullLen && c.thp(1) != null && epx.length >= c.thp(1).length) {
                    OneAheadThemeMatcher.Match full = OneAheadThemes.matchFullClip(c, epx, head.offset);
                    if (full != null && full.endS <= head.end() + 0.5) {
                        // Safety: in-place fast delivery is the whole song or edge bleed only
                        // (at most 2 windows missing). A shortened opening's truncated block
                        // (many windows missing) must not deliver here; it needs the
                        // prefix+end verification path (which fails when the end is story).
                        boolean edgeOnly = true;
                        try {
                            ThemeLive.Trust ft = ThemeLive.trust(full, epx, head.offset,
                                    c.core == null ? null : c.core.pcm, c.core == null ? 0 : c.core.lead);
                            if (ft.rejected() || ft.wins - ft.blockWins > 2) edgeOnly = false;
                        } catch (Throwable ignored) { edgeOnly = true; }
                        if (edgeOnly) {
                            int trailSamp = c.core == null ? 0 : c.core.trail;
                            return new ThemeFound(c.base, Math.max(0.0, full.startS), Math.min(durationSec, full.endS),
                                    full.coreStartS, full.endS - trailSamp / (double) sr / full.speed,
                                    full.speed, full.lagNcc, full.median, full.hiN, false, c.core, full.winNcc, null);
                        }
                    }
                }
                if (eppFull == null) {
                    eppFull = OneAheadThemeMatcher.prep(epx);
                    eppPad = java.util.Arrays.copyOf(eppFull, eppFull.length + (int) (THEME_LOCATE_PAD_SEC * sr));
                }
                ThemeFound part = matchThemePrefix(c, eppFull, eppPad, head.offset, durationSec);
                if (part != null) return part;
            }
            return null;
        } catch (RuntimeException bad) { return null; }
    }

    private static ThemeFound matchThemePrefix(OneAheadThemes.Cand c, float[] eppFull, float[] eppPad,
                                               double off, double durationSec) {
        int sr = OneAheadThemeMatcher.SR, minOv = (int) (THEME_MIN_PREFIX_SEC * sr);
        for (int k = 0; k < OneAheadThemeMatcher.SPEEDS.length; k++) {
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) { System.out.println("sp59 speed refused f=" + OneAheadThemeMatcher.SPEEDS[k]); continue; }
            double speed = OneAheadThemeMatcher.SPEEDS[k];
            float[] th = c.th(k), thp = c.thp(k);
            if (th == null || thp == null) continue;
            double[] lag = OneAheadThemeMatcher.topLag(thp, eppPad);
            if (lag == null) continue;
            int epCore = -(int) lag[0], ov = eppFull.length - epCore;
            if (epCore < 0 || epCore + th.length <= eppFull.length || ov < minOv) continue;
            double coreStart = off + epCore / (double) sr, coreEnd = coreStart + th.length / (double) sr;
            if (coreEnd > durationSec + 1.0) continue;
            double cc = 0, ex = 0, ey = 0;
            for (int i = 0; i < ov; i++) {
                double a = thp[i], b = eppFull[epCore + i];
                cc += a * b; ex += a * a; ey += b * b;
            }
            double ncc = cc / Math.sqrt(ex * ey + 1e-9);
            List<double[]> wins = OneAheadThemeMatcher.winNccs(thp, eppFull, epCore);
            if (wins.size() < ThemeLive.MIN_BLOCK_WINS) continue;
            double[] raw = new double[wins.size()];
            double mn = 9, pk = 0;
            int hi = 0;
            for (int i = 0; i < raw.length; i++) {
                double v = raw[i] = wins.get(i)[1];
                if (v < mn) mn = v;
                if (v > pk) pk = v;
                if (v >= LOOSE_HI_NCC) hi++;
            }
            double[] sorted = raw.clone();
            java.util.Arrays.sort(sorted);
            double med = sorted[sorted.length / 2], good = goodFor(raw);
            if (ncc < OneAheadThemeMatcher.LOOSE_LAG || med < OneAheadThemeMatcher.LOOSE_MED
                    || hi < OneAheadThemeMatcher.LOOSE_HI) continue;
            // Cold-open bleed into window 0: allow leading weak windows 0..i0-1 when the
            // suffix from i0 holds the whole block (all >= GOOD_ABS, first >= good).
            int i0 = -1;
            for (int cand = 0; cand < raw.length; cand++) {
                if (raw.length - cand < ThemeLive.MIN_BLOCK_WINS) break;
                boolean allGood = true;
                for (int j = cand; j < raw.length; j++) {
                    if (raw[j] < ThemeLive.GOOD_ABS) { allGood = false; break; }
                }
                if (!allGood) continue;
                if (raw[cand] < good) continue;
                i0 = cand;
                break;
            }
            if (i0 < 0) continue;
            double leadS = c.core == null ? 0 : c.core.lead / (double) sr / speed;
            double trailS = c.core == null ? 0 : c.core.trail / (double) sr / speed;
            double bestStart;
            if (i0 == 0) {
                bestStart = Math.max(0.0, Math.round((coreStart - leadS) * 1000.0) / 1000.0);
            } else {
                // Past the speech: one hop inward from the first good window's edge.
                bestStart = Math.max(0.0,
                        Math.round((coreStart + (i0 + 1) * OneAheadThemeMatcher.HOP_S) * 1000.0) / 1000.0);
            }
            double bestEnd = Math.min(durationSec, Math.round((coreEnd + trailS) * 1000.0) / 1000.0);
            double[] keptWins = i0 == 0 ? raw : java.util.Arrays.copyOfRange(raw, i0, raw.length);
            return new ThemeFound(c.base, bestStart, bestEnd, coreStart, coreEnd, speed,
                    Math.round(ncc * 1000.0) / 1000.0, Math.round(med * 1000.0) / 1000.0,
                    hi, true, c.core, keptWins, thp);
        }
        return null;
    }

    /**
     * Job-scoped fast-pass theme state across the 45/120/240 s steps of one file: incremental
     * 8 kHz head buffer, shared per-step prepared/FFT windows, and per-candidate searched-to
     * high-water marks. Owned by a single {@code fastPass} call and released in its finally block.
     */
    static final class FastThemeState {
        final String jobFileKey;
        double trackOffset = Double.NaN;
        int trackN;
        long prefixHash;
        Track lastTrack;
        float[] epx = new float[0];
        double headEnd = -1.0;
        OneAheadThemeMatcher.PreparedEp fullPrepared;
        double winStartSec = Double.NaN;
        OneAheadThemeMatcher.PreparedEp winPrepared;
        final java.util.Map<String, Double> searchedTo = new java.util.HashMap<String, Double>();
        int preparedBuilds;
        /** Incremental raw-frame head features across steps (only new audio takes FFTs). */
        float[] headLin;
        int headLinT, headLinSamp;
        ThemeCoarse.Feats headFeats;
        /** Per-step split accumulators: prep, feats, coarse, verify (ms). Reset per step. */
        final long[] split = new long[4];
        private boolean released;

        /** Zeroes the per-step split accumulators. */
        void resetSplit() {
            split[0] = split[1] = split[2] = split[3] = 0L;
        }

        FastThemeState() {
            this("");
        }

        FastThemeState(String jobFileKey) {
            this.jobFileKey = jobFileKey == null ? "" : jobFileKey;
        }

        /** Drops per-step PreparedEp / FFT buffers after the step's theme loop while keeping epx and searchedTo. */
        void clearStepPrepared() {
            fullPrepared = null;
            winPrepared = null;
            winStartSec = Double.NaN;
        }

        /** Releases all retained audio/FFT buffers and per-candidate marks; idempotent. */
        void release() {
            trackOffset = Double.NaN;
            trackN = 0;
            prefixHash = 0L;
            lastTrack = null;
            epx = new float[0];
            headEnd = -1.0;
            fullPrepared = null;
            winStartSec = Double.NaN;
            winPrepared = null;
            headLin = null;
            headLinT = 0;
            headLinSamp = 0;
            headFeats = null;
            resetSplit();
            searchedTo.clear();
            released = true;
        }

        /** Resets retained audio/search state mid-job (e.g. when a head prefix was not kept). */
        void reset() {
            release();
            released = false;
        }

        boolean isReleased() {
            return released && trackN == 0 && lastTrack == null && (epx == null || epx.length == 0)
                    && fullPrepared == null && winPrepared == null && headFeats == null
                    && (headLin == null || headLin.length == 0) && searchedTo.isEmpty();
        }
    }

    private static long prefixHash(Track head, int len) {
        long h = 0x9E3779B97F4A7C15L ^ len;
        if (len <= 0) return h;
        int samples = Math.min(len, 32);
        for (int i = 0; i < samples; i++) {
            int idx = (int) (((long) i * (len - 1)) / Math.max(1, samples - 1));
            h = (h * 0xBF58476D1CE4E5B9L) ^ Float.floatToIntBits(head.at(idx));
        }
        return h;
    }

    /** Appends only the new head audio to the state's 8 kHz buffer, bit-identical to {@link #to8k}. */
    static float[] extendEpx(FastThemeState st, Track head) {
        if (st == null || head == null || head.n <= 0) return st == null ? new float[0] : st.epx;
        if (head == st.lastTrack && st.epx != null && st.epx.length == 2 * head.n) return st.epx;
        if (st.epx == null) st.epx = new float[0];
        int n = head.n;
        if (st.trackN <= 0 || st.epx.length != 2 * st.trackN || n < st.trackN
                || Math.abs(head.offset - st.trackOffset) > 1e-6
                || prefixHash(head, st.trackN) != st.prefixHash) {
            st.epx = to8k(head);
            st.trackOffset = head.offset;
            st.trackN = n;
            st.prefixHash = prefixHash(head, n);
            st.headEnd = head.end();
            st.lastTrack = head;
            st.fullPrepared = null;
            st.winPrepared = null;
            st.winStartSec = Double.NaN;
            st.headLin = null;
            st.headLinT = 0;
            st.headLinSamp = 0;
            st.headFeats = null;
            st.searchedTo.clear();
            return st.epx;
        }
        if (n == st.trackN) {
            st.lastTrack = head;
            return st.epx;
        }
        int start = Math.max(0, st.trackN - 3);
        int cnt = n - start;
        float[] x = new float[cnt + 5];
        for (int i = -2; i < cnt + 3; i++) {
            int idx = start + i;
            if (idx < 0) idx = 0;
            else if (idx >= n) idx = n - 1;
            x[i + 2] = head.at(idx);
        }
        float[] part = ThemeLiveFeed.up2(x, cnt);
        float[] grown = java.util.Arrays.copyOf(st.epx, 2 * n);
        System.arraycopy(part, 0, grown, 2 * start, part.length);
        st.epx = grown;
        st.trackN = n;
        st.prefixHash = prefixHash(head, n);
        st.headEnd = head.end();
        st.lastTrack = head;
        st.fullPrepared = null;
        st.winPrepared = null;
        st.winStartSec = Double.NaN;
        return st.epx;
    }

    /**
     * Feature view over raw-head samples [aSamp, bSamp): frame rows sliced from the
     * whole-head-centred features (no new FFTs, same per-band baseline as the whole-head
     * search). Null when uncovered.
     */
    static ThemeCoarse.Feats sliceFeats(FastThemeState st, int aSamp, int bSamp) {
        if (st == null || st.headLin == null || st.headLinT <= 0) return null;
        int fa = Math.max(0, aSamp / ThemeCoarse.HOP);
        int rows = ThemeCoarse.frameCount(Math.max(0, bSamp - fa * ThemeCoarse.HOP));
        int fb = Math.min(st.headLinT, fa + rows);
        if (fb <= fa) return null;
        if (st.headFeats != null && st.headFeats.t == st.headLinT)
            return FrameSummaries.slice(st.headFeats, fa, fb);
        // Fallback when no whole-head-centred view exists: rebuild the whole-head
        // features first so the slice keeps the whole-head temporal baseline instead
        // of re-centring over the slice alone.
        return FrameSummaries.slice(FrameSummaries.featsFromEnergies(st.headLin, st.headLinT), fa, fb);
    }

    /** Per-candidate window start for a repeat search (existing safety margin, never a new threshold). */
    static double themeWindowStart(double prevHeadEnd, double clipLenSec) {
        return OneAheadThemeMatcher.fastWindowStart(prevHeadEnd, clipLenSec, END_MARGIN_SEC);
    }

    /**
     * Head band-energy features for the live step, built straight from the raw 8 kHz buffer
     * (no whole-head prep FFT) and extended incrementally: only frames past headLinSamp take
     * new 512-pt FFTs, then gain/centering re-runs over all frames (cheap). Null when empty.
     */
    static ThemeCoarse.Feats extendHeadFeats(FastThemeState st) {
        if (st == null || st.epx == null || st.epx.length == 0) return null;
        if (st.headFeats != null && st.headLinSamp == st.epx.length) return st.headFeats;
        st.headLin = FrameSummaries.grow(st.epx, st.headLin, st.headLinT, st.headLinSamp);
        st.headLinT = ThemeCoarse.frameCount(st.epx.length);
        st.headLinSamp = st.epx.length;
        st.headFeats = FrameSummaries.featsFromEnergies(st.headLin, st.headLinT);
        return st.headFeats;
    }

    private static OneAheadThemeMatcher.PreparedEp ensureFullPrepared(FastThemeState st, float[] epx, double off0) {
        if (st.fullPrepared == null) {
            if (st.winPrepared != null && st.winStartSec <= off0 + 1e-6) {
                st.fullPrepared = st.winPrepared;
            } else {
                long g0 = System.currentTimeMillis();
                st.fullPrepared = new OneAheadThemeMatcher.PreparedEp(epx, off0, st.headFeats);
                st.preparedBuilds++;
                st.split[1] += System.currentTimeMillis() - g0;
            }
            st.winPrepared = null;
            st.winStartSec = Double.NaN;
        }
        return st.fullPrepared;
    }

    private static double lookaheadMinStart(FastThemeState st, List<OneAheadThemes.Cand> list, int fromIdx,
                                            double off0, double newEnd, double u0, int sr) {
        if (list == null || u0 <= off0 + 1e-6) return u0;
        for (int cj = fromIdx; cj < list.size(); cj++) {
            OneAheadThemes.Cand c2 = list.get(cj);
            if (c2 == null || c2.core == null || c2.core.pcm == null || c2.core.pcm.length <= 0) continue;
            String k2 = c2.base == null ? "" : c2.base;
            Double ps2 = k2.length() > 0 ? st.searchedTo.get(k2) : null;
            if (ps2 == null || !(ps2.doubleValue() > 0.0)) return off0;
            if (newEnd <= ps2.doubleValue() + 0.001) continue;
            double w2 = themeWindowStart(ps2.doubleValue(), (c2.core.pcm.length + c2.core.trail) / (double) sr);
            double cw2 = Math.max(off0, Math.floor(w2 / 5.0) * 5.0);
            if (cw2 < u0) u0 = cw2;
            if (u0 <= off0 + 1e-6) return off0;
        }
        return u0;
    }

    /**
     * Windowed theme step over ready clips (never waits, never sleeps). Shares the incremental
     * 8 kHz conversion and incremental raw-frame head features across all candidates, speeds
     * and steps; only frames past the last step take new FFTs. Repeat pairs the state already
     * compared are skipped; anything else is searched whole-head (a repeat hit resolves to the
     * same lag as the windowed search, and a newly available clip is covered once). Same gates,
     * edges and thresholds as {@link #matchThemeStepFull}. Never throws.
     */
    static ThemeFound matchThemeStepWindowed(FastThemeState st, List<OneAheadThemes.Cand> cands,
                                             Track head, double durationSec) {
        return matchThemeStepWindowed(st, cands, null, head, durationSec);
    }

    static ThemeFound matchThemeStepWindowed(FastThemeState st, List<OneAheadThemes.Cand> cands,
                                             List<OneAheadThemes.Cand> lookahead, Track head, double durationSec) {
        return matchThemeStepWindowed(st, cands, lookahead, head, durationSec, true);
    }

    private static ThemeFound matchThemeStepWindowed(FastThemeState st, List<OneAheadThemes.Cand> cands,
                                                     List<OneAheadThemes.Cand> lookahead, Track head,
                                                     double durationSec, boolean emitStepLog) {
        windowedStepCalls++;
        if (st == null || st.released || cands == null || cands.isEmpty() || head == null || head.n <= 0
                || !(durationSec > 0)) return null;
        long t0 = System.currentTimeMillis();
        int compared = 0;
        if (emitStepLog) st.resetSplit();
        try {
            long p0 = System.currentTimeMillis();
            float[] epx = extendEpx(st, head);
            st.split[0] += System.currentTimeMillis() - p0;
            int sr = OneAheadThemeMatcher.SR;
            if (epx.length < (int) (THEME_MIN_PREFIX_SEC * sr)) return null;
            long f0 = System.currentTimeMillis();
            ThemeCoarse.Feats hf = extendHeadFeats(st);
            st.split[1] += System.currentTimeMillis() - f0;
            if (hf == null) return null;
            double off0 = head.offset, newEnd = head.end();
            for (int ci = 0; ci < cands.size(); ci++) {
                OneAheadThemes.Cand c = cands.get(ci);
                if (c == null || c.core == null || c.core.pcm == null || c.core.pcm.length <= 0) continue;
                String key = c.base == null ? "" : c.base;
                Double prevSeen = key.length() > 0 ? st.searchedTo.get(key) : null;
                if (prevSeen != null && newEnd <= prevSeen.doubleValue() + 0.001) continue;
                compared++;
                OneAheadThemeMatcher.PreparedEp pep;
                if (st.fullPrepared != null) {
                    pep = st.fullPrepared;
                } else if (prevSeen == null || !(prevSeen.doubleValue() > 0.0)) {
                    pep = ensureFullPrepared(st, epx, off0);
                } else {
                    double clipLen = (c.core.pcm.length + c.core.trail) / (double) sr;
                    double w0 = themeWindowStart(prevSeen.doubleValue(), clipLen);
                    double cacheW0 = Math.max(off0, Math.floor(w0 / 5.0) * 5.0);
                    if (cacheW0 <= off0 + 1e-6) {
                        pep = ensureFullPrepared(st, epx, off0);
                    } else {
                        if (st.winPrepared == null || cacheW0 < st.winStartSec - 1e-6) {
                            double u0 = lookaheadMinStart(st, cands, ci + 1, off0, newEnd, cacheW0, sr);
                            u0 = lookaheadMinStart(st, lookahead, 0, off0, newEnd, u0, sr);
                            if (u0 <= off0 + 1e-6) {
                                pep = ensureFullPrepared(st, epx, off0);
                            } else {
                                int a = Math.max(0, Math.min(epx.length, (int) Math.round((u0 - off0) * sr)));
                                a -= a % ThemeCoarse.HOP; // frame grid: slice feats start exactly at epxWin[0]
                                long g0 = System.currentTimeMillis();
                                float[] epxWin = java.util.Arrays.copyOfRange(epx, a, epx.length);
                                ThemeCoarse.Feats hfWin = sliceFeats(st, a, epx.length);
                                if (hfWin == null) {
                                    pep = ensureFullPrepared(st, epx, off0);
                                } else {
                                    st.winPrepared = new OneAheadThemeMatcher.PreparedEp(epxWin, off0 + a / (double) sr, hfWin);
                                    st.preparedBuilds++;
                                    st.split[1] += System.currentTimeMillis() - g0;
                                    st.winStartSec = st.winPrepared.off;
                                    pep = st.winPrepared;
                                }
                            }
                        } else {
                            pep = st.winPrepared;
                        }
                    }
                }
                ThemeFound hit = matchCandOnPrepared(c, pep, epx, off0, newEnd, durationSec, st.split);
                if (key.length() > 0) st.searchedTo.put(key, Double.valueOf(newEnd));
                if (hit != null) return hit;
            }
            return null;
        } catch (RuntimeException bad) {
            return null;
        } finally {
            if (emitStepLog && compared > 0) {
                long ms = System.currentTimeMillis() - t0;
                logStep(stepLine(head.end(), "theme", compared, ms));
                logStep(splitLine(st.split[0], st.split[1], st.split[2], st.split[3], ms));
                st.resetSplit();
            }
        }
    }

    private static boolean anySpeedFits(OneAheadThemes.Cand c, int startK, int epLen) {
        // SAME length source as OneAheadThemes.matchCandEpx/matchFullClip: the per-speed
        // clip length, never baseLen * SPEED. prep() preserves length, so the raw
        // per-speed audio (c.th(j).length) is exact here without the whole-clip prep
        // FFT that c.thp(j) would run per uncached speed on the live step; this stays
        // correct for pre-prepared (.tfp) clips and any future SPEEDS alike.
        for (int j = startK; j < OneAheadThemeMatcher.SPEEDS.length; j++) {
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[j])) { System.out.println("sp59 speed refused f=" + OneAheadThemeMatcher.SPEEDS[j]); continue; }
            float[] th;
            try {
                th = c.th(j);
            } catch (RuntimeException bad) {
                continue;
            }
            if (th != null && th.length <= epLen) return true;
        }
        return false;
    }

    /** Full + prefix check for one candidate: coarse FFT at 160ms, refine at 20ms within +-1s, band-energy verify only. */
    private static ThemeFound matchCandOnPrepared(OneAheadThemes.Cand c, OneAheadThemeMatcher.PreparedEp pep,
                                                  float[] epx, double off0, double newEnd, double durationSec,
                                                  long[] split) {
        if (pep == null || pep.epp == null || pep.epp.length <= 0) return null;
        int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP;
        int minOv = (int) (THEME_MIN_PREFIX_SEC * sr);
        int nSpd = OneAheadThemeMatcher.SPEEDS.length, m = pep.epp.length;
        double bestNcc = Double.NEGATIVE_INFINITY, bestMed = 0, bestSpeed = 1;
        int bestKf = 0, bestHi = 0, bestThLen = 0;
        double[] bestWin = null;
        OneAheadThemes.Cand bestCand = null;
        ThemeFound firstPrefix = null;
        for (int k = 0; k < nSpd; k++) {
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) { System.out.println("sp59 speed refused f=" + OneAheadThemeMatcher.SPEEDS[k]); continue; }
            double speed = OneAheadThemeMatcher.SPEEDS[k];
            // First call per speed builds the whole clip's frame FFTs via featsRaw:
            // time it in the feats bucket so prep+feats+coarse+refine is not understated.
            long g0 = System.currentTimeMillis();
            float[] th = c.th(k);
            ThemeCoarse.Feats cf = th == null ? null : c.coarseFeat(k);
            if (split != null) split[1] += System.currentTimeMillis() - g0;
            if (th == null) {
                if (bestNcc == Double.NEGATIVE_INFINITY && firstPrefix != null && !anySpeedFits(c, k + 1, m)) return firstPrefix;
                continue;
            }
            int n = th.length;
            boolean wantFull = n <= m;
            boolean wantPref = firstPrefix == null;
            if (!wantFull && !wantPref) {
                if (bestNcc == Double.NEGATIVE_INFINITY && firstPrefix != null && !anySpeedFits(c, k + 1, m)) return firstPrefix;
                continue;
            }
            ThemeCoarse.Feats hf = pep.coarseHead();
            // A ~20 s clip yields 997 frames via frameCount, not MIN_OV_F=1000: use the
            // frameCount-consistent floor on the clip side so short themes still verify.
            if (cf == null || hf == null || cf.t < ThemeCoarse.frameCount(20 * sr) || hf.t < ThemeCoarse.MIN_OV_F) {
                if (bestNcc == Double.NEGATIVE_INFINITY && firstPrefix != null && !anySpeedFits(c, k + 1, m)) return firstPrefix;
                continue;
            }
            long c0 = System.currentTimeMillis();
            ThemeCoarse.Feats cc = ThemeCoarse.downsample(cf), hc = ThemeCoarse.downsample(hf);
            ThemeCoarse.Corr coC = correlateCoarse(cc, hc, -(m - 20 * sr), n - 20 * sr);
            if (split != null) split[2] += System.currentTimeMillis() - c0;
            if (coC.s.length == 0) {
                if (bestNcc == Double.NEGATIVE_INFINITY && firstPrefix != null && !anySpeedFits(c, k + 1, m)) return firstPrefix;
                continue;
            }
            if (wantFull) {
                int loF = ThemeCoarse.ceilDiv(-(m - n), hopS), hiF = 0;
                int loC = (int) Math.floor(loF / (double) ThemeCoarse.COARSE_STEP) - 1;
                int hiC = (int) Math.ceil(hiF / (double) ThemeCoarse.COARSE_STEP) + 1;
                // Coarse lags (160 ms): scale the 2 s / 4 s fine-frame gates to 13 / 25 coarse frames.
                int[] kcs = ThemeCoarse.peaks(coC, Math.max(loC, coC.kMinF), Math.min(hiC, coC.kMinF + coC.s.length - 1),
                        (ThemeCoarse.SEP_F + ThemeCoarse.COARSE_STEP - 1) / ThemeCoarse.COARSE_STEP,
                        (ThemeCoarse.EXCL_F + ThemeCoarse.COARSE_STEP - 1) / ThemeCoarse.COARSE_STEP);
                for (int kc : kcs) {
                    int kf0 = kc * ThemeCoarse.COARSE_STEP;
                    long v0 = System.currentTimeMillis();
                    int kf = ThemeCoarse.refineBand(cf, hf, kf0, loF, hiF);
                    int epCore = -kf * hopS;
                    ThemeFound tf = null;
                    if (epCore >= 0 && epCore + n <= m) tf = verifyFullBand(c, cf, hf, kf, speed, pep.off, newEnd, durationSec, n);
                    if (split != null) split[3] += System.currentTimeMillis() - v0;
                    if (tf != null && tf.lagNcc > bestNcc) {
                        bestNcc = tf.lagNcc; bestMed = tf.median; bestSpeed = speed; bestKf = kf;
                        bestHi = tf.hiN; bestThLen = n; bestWin = tf.prefixWins; bestCand = c;
                    }
                }
            }
            if (firstPrefix == null && wantPref) {
                int loF = ThemeCoarse.ceilDiv(-(m - minOv), hopS);
                int hiF = -ThemeCoarse.ceilDiv(-Math.min(0, -(m - n) - 1), hopS);
                int loC = (int) Math.floor(loF / (double) ThemeCoarse.COARSE_STEP) - 1;
                int hiC = (int) Math.ceil(hiF / (double) ThemeCoarse.COARSE_STEP) + 1;
                // Coarse lags (160 ms): scale the 2 s / 4 s fine-frame gates to 13 / 25 coarse frames.
                int[] kcs = ThemeCoarse.peaks(coC, Math.max(loC, coC.kMinF), Math.min(hiC, coC.kMinF + coC.s.length - 1),
                        (ThemeCoarse.SEP_F + ThemeCoarse.COARSE_STEP - 1) / ThemeCoarse.COARSE_STEP,
                        (ThemeCoarse.EXCL_F + ThemeCoarse.COARSE_STEP - 1) / ThemeCoarse.COARSE_STEP);
                for (int kc : kcs) {
                    int kf0 = kc * ThemeCoarse.COARSE_STEP;
                    long v0 = System.currentTimeMillis();
                    int kf = ThemeCoarse.refineBand(cf, hf, kf0, loF, hiF);
                    ThemeFound tf = verifyPrefixBand(c, cf, hf, kf, speed, pep.off, durationSec, minOv, n);
                    if (split != null) split[3] += System.currentTimeMillis() - v0;
                    if (tf != null) { firstPrefix = tf; break; }
                }
            }
            if (bestNcc == Double.NEGATIVE_INFINITY && firstPrefix != null && !anySpeedFits(c, k + 1, m)) return firstPrefix;
        }
        if (bestNcc != Double.NEGATIVE_INFINITY && bestWin != null && bestCand != null) {
            return buildFullFound(bestCand, bestKf, bestThLen, bestSpeed, bestNcc, bestMed, bestHi, bestWin, pep.off, newEnd, durationSec);
        }
        return firstPrefix;
    }

    /** Coarse FFT correlation on downsampled feats (hop 160ms). Same maths as correlate, cheaper. */
    private static ThemeCoarse.Corr correlateCoarse(ThemeCoarse.Feats c, ThemeCoarse.Feats h, int kMinS, int kMaxS) {
        try {
            int hopC = ThemeCoarse.HOP * ThemeCoarse.COARSE_STEP, tc = c.t, te = h.t;
            int kMinF = ThemeCoarse.ceilDiv(kMinS, hopC), kMaxF = -ThemeCoarse.ceilDiv(-kMaxS, hopC);
            // 8 s floor (prior 15 s probe): the step's own 20 s bounds still gate the live step.
            if (tc < 8 * OneAheadThemeMatcher.SR / hopC || te < 8 * OneAheadThemeMatcher.SR / hopC || kMaxF < kMinF)
                return new ThemeCoarse.Corr(new float[0], 0, 0, 0);
            int nfft = Rfft.nextPow2(tc + te);
            float[] acc = new float[nfft], tmp = new float[nfft], hb = new float[nfft];
            Rfft fft = Track.planFor(nfft);
            for (int b = 0; b < ThemeCoarse.B; b++) {
                java.util.Arrays.fill(tmp, 0f);
                for (int i = 0; i < tc; i++) tmp[i] = c.d[i * ThemeCoarse.B + b];
                fft.forward(tmp);
                java.util.Arrays.fill(hb, 0f);
                for (int i = 0; i < te; i++) hb[i] = h.d[i * ThemeCoarse.B + b];
                fft.forward(hb);
                acc[0] += tmp[0] * hb[0];
                acc[1] += tmp[1] * hb[1];
                for (int kk = 1, hh = nfft / 2; kk < hh; kk++) {
                    float ar = tmp[2 * kk], ai = tmp[2 * kk + 1], br = hb[2 * kk], bi = hb[2 * kk + 1];
                    acc[2 * kk] += ar * br + ai * bi;
                    acc[2 * kk + 1] += ai * br - ar * bi;
                }
            }
            fft.inverse(acc);
            int nk = kMaxF - kMinF + 1;
            float[] s = new float[nk];
            for (int kf = kMinF; kf <= kMaxF; kf++) {
                int lo = Math.max(0, kf), hi = Math.min(tc, te + kf);
                double ex = c.cum[hi] - c.cum[lo];
                int hlo = Math.max(0, lo - kf);
                double ey = h.cum[Math.min(te, hi - kf)] - h.cum[hlo];
                double cc = kf >= 0 ? acc[kf] : acc[nfft + kf];
                s[kf - kMinF] = (float) (cc / Math.sqrt(Math.max(ex, 0) * Math.max(ey, 0) + 1e-9));
            }
            double[] sorted = new double[nk];
            for (int i = 0; i < nk; i++) sorted[i] = s[i];
            java.util.Arrays.sort(sorted);
            double med = nk % 2 == 1 ? sorted[nk / 2] : 0.5 * (sorted[nk / 2 - 1] + sorted[nk / 2]);
            double v = 0;
            for (double q : sorted) v += (q - med) * (q - med);
            return new ThemeCoarse.Corr(s, kMinF, med, Math.sqrt(v / Math.max(nk, 1)));
        } catch (RuntimeException bad) { return new ThemeCoarse.Corr(new float[0], 0, 0, 0); }
    }

    /** Band-energy full verify: whole + every 10 s window must clear loose + all-good gates. Null or hit (no end window). */
    private static ThemeFound verifyFullBand(OneAheadThemes.Cand c, ThemeCoarse.Feats cf, ThemeCoarse.Feats hf, int kf,
                                             double speed, double off, double newEnd, double durationSec, int nSamp) {
        try {
            int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP;
            int epCore = -kf * hopS;
            int n = nSamp;
            if (epCore < 0 || epCore + n > hf.t * hopS + ThemeCoarse.WIN) return null;
            double whole = ThemeCoarse.bandNccAt(cf, hf, kf);
            double[] w = ThemeCoarse.windowBandNccs(cf, hf, kf);
            if (w.length < ThemeLive.MIN_BLOCK_WINS) return null;
            double mn = 9, pk = 0;
            int hi = 0;
            for (double v : w) { if (v < mn) mn = v; if (v > pk) pk = v; if (v >= LOOSE_HI_NCC) hi++; }
            double[] srt = w.clone();
            java.util.Arrays.sort(srt);
            // Edge reference is the interior median (like ThemeLive.trust), not the peak:
            // a single chorus spike must not lift the threshold and chop a clean or
            // gain+noise-degraded intro; shortened/story still fails via mn.
            double med = srt[srt.length / 2], good = goodFor(w);
            if (!(whole >= OneAheadThemeMatcher.LOOSE_LAG && med >= OneAheadThemeMatcher.LOOSE_MED && hi >= OneAheadThemeMatcher.LOOSE_HI)) return null;
            if (!(mn >= ThemeLive.GOOD_ABS && w[0] >= good && w[w.length - 1] >= good)) return null;
            double leadS = c.core.lead / (double) sr / speed, trailS = c.core.trail / (double) sr / speed;
            double coreStart = off + epCore / (double) sr;
            // Edges are frame-quantized (20 ms grid): shrink one hop inward so the delivered
            // span never starts before / ends after the true theme onset on a hard boundary.
            double startS = Math.ceil((coreStart - leadS + 0.02) * 1000.0) / 1000.0;
            double endS = Math.floor((coreStart + n / (double) sr + trailS - 0.02) * 1000.0) / 1000.0;
            if (!(endS <= newEnd + 0.5) || !(endS > startS)) return null;
            return new ThemeFound(c.base, Math.max(0.0, startS), Math.min(durationSec, endS), coreStart,
                    coreStart + n / (double) sr, speed,
                    Math.round(whole * 1000.0) / 1000.0, Math.round(med * 1000.0) / 1000.0, hi, false, c.core, w, null);
        } catch (RuntimeException bad) { return null; }
    }

    /** Band-energy prefix verify: overlap windows must clear loose + first-good gates. Null or hit (needs end window). */
    private static ThemeFound verifyPrefixBand(OneAheadThemes.Cand c, ThemeCoarse.Feats cf, ThemeCoarse.Feats hf, int kf,
                                               double speed, double off, double durationSec, int minOv, int nSamp) {
        try {
            int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP;
            int epCore = -kf * hopS;
            int ov = Math.min(nSamp, hf.t * hopS + ThemeCoarse.WIN - epCore);
            if (epCore < 0 || ov < minOv) return null;
            if (epCore + nSamp <= hf.t * hopS + ThemeCoarse.WIN) return null;
            double whole = ThemeCoarse.bandNccAt(cf, hf, kf);
            double[] w = ThemeCoarse.windowBandNccs(cf, hf, kf);
            if (w.length < ThemeLive.MIN_BLOCK_WINS) return null;
            double mn = 9, pk = 0;
            int hi = 0;
            for (double v : w) { if (v < mn) mn = v; if (v > pk) pk = v; if (v >= LOOSE_HI_NCC) hi++; }
            double[] srt = w.clone();
            java.util.Arrays.sort(srt);
            double med = srt[srt.length / 2], good = goodFor(w);
            if (!(whole >= OneAheadThemeMatcher.LOOSE_LAG && med >= OneAheadThemeMatcher.LOOSE_MED && hi >= OneAheadThemeMatcher.LOOSE_HI)) return null;
            if (!(mn >= ThemeLive.GOOD_ABS && w[0] >= good)) return null;
            double leadS = c.core.lead / (double) sr / speed, trailS = c.core.trail / (double) sr / speed;
            double coreStart = off + epCore / (double) sr, coreEnd = coreStart + nSamp / (double) sr;
            if (coreEnd > durationSec + 1.0) return null;
            // Frame-quantized edges: shrink one hop inward (see verifyFullBand).
            double startS = Math.max(0.0, Math.ceil((coreStart - leadS + 0.02) * 1000.0) / 1000.0);
            double endS = Math.min(durationSec, Math.floor((coreEnd + trailS - 0.02) * 1000.0) / 1000.0);
            return new ThemeFound(c.base, startS, endS, coreStart, coreEnd, speed,
                    Math.round(whole * 1000.0) / 1000.0, Math.round(med * 1000.0) / 1000.0, hi, true, c.core, w, null);
        } catch (RuntimeException bad) { return null; }
    }

    /** Rebuilds the delivered full hit with exact sample clip length (keeps 0.02 edge equality). */
    private static ThemeFound buildFullFound(OneAheadThemes.Cand c, int kf, int nSamp, double speed,
                                             double whole, double med, int hi, double[] w, double off, double newEnd, double durationSec) {
        int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP;
        int epCore = -kf * hopS;
        double leadS = c.core.lead / (double) sr / speed, trailS = c.core.trail / (double) sr / speed;
        double coreStart = off + epCore / (double) sr;
        // Frame-quantized edges: shrink one hop inward (see verifyFullBand).
        double startS = Math.ceil((coreStart - leadS + 0.02) * 1000.0) / 1000.0;
        double endS = Math.floor((coreStart + nSamp / (double) sr + trailS - 0.02) * 1000.0) / 1000.0;
        if (!(endS <= newEnd + 0.5) || !(endS > startS)) return null;
        return new ThemeFound(c.base, Math.max(0.0, startS), Math.min(durationSec, endS), coreStart,
                coreStart + nSamp / (double) sr, speed,
                Math.round(whole * 1000.0) / 1000.0, Math.round(med * 1000.0) / 1000.0, hi, false, c.core, w, null);
    }

    /** Verifies that the clip's last part sits at the expected end in {@code endTrack}: band-energy loose + all-good. */
    static ThemeFound verifyThemeEnd(ThemeFound tf, Track endTrack) {
        try {
            if (tf == null || tf.core == null || tf.core.pcm == null || endTrack == null || endTrack.n <= 0) return null;
            if (tf.prefixWins == null || tf.prefixWins.length < ThemeLive.MIN_BLOCK_WINS) return null;
            int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP;
            float[] endRaw = to8k(endTrack);
            ThemeCoarse.Feats hf = ThemeCoarse.featsRaw(endRaw);
            if (!Sp59Tempo.rescaleOk(tf.speed)) { System.out.println("sp59 speed refused f=" + tf.speed); return null; }
            float[] rawClip = OneAheadThemeMatcher.resample(tf.core.pcm, tf.speed);
            ThemeCoarse.Feats cf = ThemeCoarse.featsRaw(rawClip);
            if (cf.t < ThemeCoarse.frameCount(20 * sr) || hf.t < 10 * sr / hopS) return null;
            int kf0 = (int) Math.round((endTrack.offset - tf.coreStart) * sr / (double) hopS);
            int kf = ThemeCoarse.refineBand(cf, hf, kf0, kf0 - 5, kf0 + 5);
            double whole = ThemeCoarse.bandNccAt(cf, hf, kf);
            if (!(whole >= OneAheadThemeMatcher.LOOSE_LAG)) return null;
            double[] endArr = ThemeCoarse.windowBandNccs(cf, hf, kf);
            if (endArr.length < ThemeLive.MIN_BLOCK_WINS) return null;
            int winF = 10 * sr / hopS, hopF = 2 * sr / hopS;
            int cnt = (cf.t - winF) / hopF + 1;
            if (cnt > 0) {
                int lastS = (cnt - 1) * hopF, lastE = lastS - kf;
                if (lastE < 0 || lastE + winF > hf.t) return null;
            }
            double endMin = 9, endPk = 0;
            int endHi = 0;
            for (double v : endArr) { if (v < endMin) endMin = v; if (v > endPk) endPk = v; if (v >= LOOSE_HI_NCC) endHi++; }
            double[] endSorted = endArr.clone();
            java.util.Arrays.sort(endSorted);
            if (!(endSorted[endSorted.length / 2] >= OneAheadThemeMatcher.LOOSE_MED && endHi >= OneAheadThemeMatcher.LOOSE_HI)) return null;
            double[] comb = new double[tf.prefixWins.length + endArr.length];
            System.arraycopy(tf.prefixWins, 0, comb, 0, tf.prefixWins.length);
            System.arraycopy(endArr, 0, comb, tf.prefixWins.length, endArr.length);
            double mn = 9, pk = 0;
            int hi = 0;
            for (double v : comb) { if (v < mn) mn = v; if (v > pk) pk = v; if (v >= LOOSE_HI_NCC) hi++; }
            // Both combined edges are judged against the combined run (int/p56
            // strictness): when the end part is weaker than the prefix part, the
            // threshold must not drop to the weak end alone, or a shortened theme
            // whose tail was replaced by story could pass this gate.
            double good = goodFor(comb);
            if (!(mn >= ThemeLive.GOOD_ABS && comb[0] >= good && comb[comb.length - 1] >= good)) return null;
            double[] combSorted = comb.clone();
            java.util.Arrays.sort(combSorted);
            double combMed = combSorted[combSorted.length / 2], combLag = 0.5 * (tf.lagNcc + whole);
            if (!(combLag >= OneAheadThemeMatcher.LOOSE_LAG && combMed >= OneAheadThemeMatcher.LOOSE_MED && hi >= OneAheadThemeMatcher.LOOSE_HI)) return null;
            return new ThemeFound(tf.clip, tf.start, tf.end, tf.coreStart, tf.coreEnd, tf.speed,
                    Math.round(combLag * 1000.0) / 1000.0, Math.round(combMed * 1000.0) / 1000.0,
                    hi, false, tf.core, comb, null);
        } catch (RuntimeException bad) { return null; }
    }

    /**
     * Verifies that the clip segment expected inside {@code midTrack} sits there at the
     * alignment implied by {@code tf.coreStart}: band-energy loose + window gates.
     * Used by the prior path so no part of a delivered span is inferred. Never throws.
     */
    static boolean verifyThemeInterior(ThemeFound tf, Track midTrack) {
        try {
            if (tf == null || tf.core == null || tf.core.pcm == null
                    || midTrack == null || midTrack.n <= 0) return false;
            int sr = OneAheadThemeMatcher.SR, hopS = ThemeCoarse.HOP;
            ThemeCoarse.Feats hf = ThemeCoarse.featsRaw(to8k(midTrack));
            if (!Sp59Tempo.rescaleOk(tf.speed)) return false;
            ThemeCoarse.Feats cf = ThemeCoarse.featsRaw(OneAheadThemeMatcher.resample(tf.core.pcm, tf.speed));
            // Mid window is a 20 s slice (997 frames via frameCount): needs one 10 s
            // window, not the 20 s full-clip floor (same as the end window).
            if (cf.t < ThemeCoarse.frameCount(20 * sr) || hf.t < 10 * sr / hopS) return false;
            int kf0 = (int) Math.round((midTrack.offset - tf.coreStart) * sr / (double) hopS);
            int kf = ThemeCoarse.refineBand(cf, hf, kf0, kf0 - 5, kf0 + 5);
            double whole = ThemeCoarse.bandNccAt(cf, hf, kf);
            if (!(whole >= OneAheadThemeMatcher.LOOSE_LAG)) return false;
            double[] w = ThemeCoarse.windowBandNccs(cf, hf, kf);
            if (w.length < ThemeLive.MIN_BLOCK_WINS) return false;
            double mn = 9;
            int hi = 0;
            for (double v : w) { if (v < mn) mn = v; if (v >= LOOSE_HI_NCC) hi++; }
            double[] sorted = w.clone();
            java.util.Arrays.sort(sorted);
            return mn >= ThemeLive.GOOD_ABS && sorted[sorted.length / 2] >= OneAheadThemeMatcher.LOOSE_MED
                    && hi >= OneAheadThemeMatcher.LOOSE_HI;
        } catch (RuntimeException bad) { return false; }
    }
}


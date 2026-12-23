package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.List;

/**
 * Small copies as references: which release of a reference episode is read, and the duration check that runs once its
 * container is open. Pure rules, no Android; the trigger builds the choice, the runner applies the check.
 *
 * A reference is another episode, so its duration is not compared with the target's: the check asks whether the copy
 * is an episode of this season at all (not a sample, a cut-off file or a double episode). A speed or cut difference
 * inside that range cannot be seen from durations (a PAL copy is 4 percent short, an episode is often 10 percent
 * longer than the next); the audio guards on the row and the detector's own agreement rules carry that part.
 */
public final class OneAheadSmallRef {
    private OneAheadSmallRef() {}

    /** A reference never runs under this share of the target's real duration (sample, truncated or wrong file). */
    public static final double TARGET_FLOOR_SHARE = 0.60;
    /** Lower side of the typical duration (median of the target and the references read so far). */
    public static final double BAND = 0.15;
    /** SP-41t: upper side of the typical duration widened to 0.30 while keeping the lower floor intact. */
    public static final double BAND_UP = 0.30;
    /** Added to the tolerance so that a duration exactly on an edge of the range is not lost to floating point. */
    static final double EDGE_SLACK_S = 1e-6;
    /** References outside this share of the target's duration (either side) are left out of the median. */
    static final double OUTLIER_LO = 0.60, OUTLIER_HI = 1.40;
    /** Small rows tried for one episode before today's pick is taken. */
    public static final int MAX_SMALL_TRIES = 2;
    /**
     * A reference is read for its head (240 s) plus extensions, so a huge copy costs
     * many bytes before it votes. Above this mean bitrate a same-language row loses to
     * a fast other-language row (at most half its size): the detector's own guards
     * still decide, and the wanted row stays first in {@code alts}.
     */
    public static final long FAST_REF_MAX_BPS = 333_333L;

    private static double median(double target, List<Double> others) {
        List<Double> all = new ArrayList<>();
        all.add(target);
        // A reference far from the target's own length (a double episode, a special) must not drag the typical duration.
        if (others != null) for (Double d : others) if (d != null && d >= OUTLIER_LO * target && d <= OUTLIER_HI * target) all.add(d);
        java.util.Collections.sort(all);
        int n = all.size();
        return n % 2 == 1 ? all.get(n / 2) : (all.get(n / 2 - 1) + all.get(n / 2)) / 2.0;
    }

    /** {lo, hi} in seconds a reference's stated duration must lie in, or null when the target's real duration is unknown. */
    public static double[] range(double targetSec, List<Double> others) {
        if (!(targetSec > 0)) return null;
        double m = median(targetSec, others);
        double lo = Math.max(TARGET_FLOOR_SHARE * targetSec, (1.0 - BAND) * m);
        return new double[] { lo, (1.0 + BAND_UP) * m };
    }

    /**
     * What a copy must lie in: {@link #range} widened to take in the band around the target itself, so that one outlier
     * (a double episode) among the references read cannot refuse a copy of the target's own length.
     */
    static double[] gateRange(double targetSec, List<Double> others) {
        double[] r = range(targetSec, others);
        if (r == null) return null;
        return new double[] { Math.min(r[0], (1.0 - BAND) * targetSec), Math.max(r[1], (1.0 + BAND_UP) * targetSec) };
    }

    /** The same range as the fetcher's early gate takes it: {expected, tolerance}, |duration - expected| > tolerance refuses. */
    public static double[] expectGate(double targetSec, List<Double> others) {
        double[] r = gateRange(targetSec, others);
        return r == null ? null : new double[] { (r[0] + r[1]) / 2.0, (r[1] - r[0]) / 2.0 + EDGE_SLACK_S };
    }

    /** True when a copy of this stated duration may be read as a reference. An unknown duration never is; an unknown target gates nothing. */
    public static boolean accepts(double durSec, double targetSec, List<Double> others) {
        double[] g = expectGate(targetSec, others);
        if (g == null) return true;
        return durSec > 0 && Math.abs(durSec - g[0]) <= g[1];
    }

    /**
     * The failures after which the next release of the same episode is tried (clean refusals of this copy, not network
     * trouble): a refused duration, no wanted track, a container the demuxers cannot open, stored features of that
     * copy that disagree with its identity.
     */
    public static boolean retryable(String failure) {
        return failure != null && (failure.startsWith("DURATION_GATE") || failure.startsWith("NO_TRACK")
                || failure.startsWith("UNSUPPORTED") || failure.equals("cache-mismatch")
                || failure.startsWith("RATE_GATE") || failure.startsWith("MALFORMED")
                || failure.startsWith("DECODER_FAILED") || failure.startsWith("DECODER_MISSING")
                || failure.startsWith("FILE_CHANGED") || failure.startsWith("NO_RANGE_SUPPORT")
                || failure.startsWith("LINK_EXPIRED"));
    }

    /** The word of the fallback log line for a retryable failure. */
    public static String retryWord(String failure) {
        return failure == null ? "other" : failure.startsWith("DURATION_GATE") ? "duration-gate"
                : failure.startsWith("NO_TRACK") ? "no-track" : failure.startsWith("UNSUPPORTED") ? "unsupported"
                : failure.equals("cache-mismatch") ? failure
                : failure.startsWith("RATE_GATE") ? "rate-gate"
                : failure.startsWith("MALFORMED") ? "malformed"
                : failure.startsWith("DECODER_FAILED") ? "decoder-failed"
                : failure.startsWith("DECODER_MISSING") ? "decoder-missing"
                : failure.startsWith("FILE_CHANGED") ? "file-changed"
                : failure.startsWith("NO_RANGE_SUPPORT") ? "no-range"
                : failure.startsWith("LINK_EXPIRED") ? "link-expired" : "other";
    }

    // ---- SP-41e: judge copies by their REAL size --------------------------------
    // A listed size can lie (a row listed at 691 MB can probe at ~6.6 GB): after the
    // head probe the real size (id[0]) is known, so copies are judged by real MB per
    // minute of episode instead of their listed bytes. General rules, no show names.
    /** A live copy above this real MB per minute of episode must not end probing: keep
     * waiting for a lighter copy until the probe cap; use the heavy one only if nothing
     * lighter answers. Above a normal small copy (5-14 MB/min) by a clear margin. */
    public static final double SP41E_ABS_MB_PER_MIN = 40.0;
    /** Extra wait for a lighter copy once a heavy one is in hand (SP-41f): the wait stays
     * inside the probe window (~5 s); after that the heavy copy is used (or the next
     * episode's light copy, which settles on its own). */
    public static final long SP41E_LIGHTER_WAIT_MS = 5_000L;
    /** A copy more than this many times heavier than the lightest live copy found is skipped. */
    public static final double SP41E_HEAVY_RATIO = 3.0;
    /** Mid-read guard: abort when bytes per decoded audio-second exceed this many times
     * the copy's own file rate (fileSize/durationSec). */
    public static final double SP41E_ABORT_RATIO = 3.0;
    /** The guard measures only after this many wall seconds ... */
    public static final double SP41E_ABORT_WALL_S = 10.0;
    /** ... and this many decoded audio seconds (startup header/index bytes must not trip it). */
    public static final double SP41E_ABORT_MIN_AUDIO_S = 30.0;
    /** SP-41o: absolute mid-read ceiling (MB/min) for uniformly heavy reference/stand-in reads. */
    public static final double SP41O_ABS_ABORT_MB_PER_MIN = 48.0;
    /** SP-41o: wall-time trigger (s) and decoded-audio trigger (s) for the absolute mid-read abort. */
    public static final double SP41O_ABORT_WALL_S = 10.0;
    public static final double SP41O_ABORT_MIN_AUDIO_S = 20.0;
    static final double SP41O_ABORT_AUDIO_FLOOR_S = 5.0;

    /** SP-41z: stand-ins are judged by the cost of what is actually read (first 240 s),
     * not the whole-file rate. A 4K stand-in costs size*min(240,dur)/dur bytes for the
     * 240 s head the detector reads; 350 MB admits ~6 GB at 70 min while the half rule
     * still binds. References keep the 40 MB/min ceiling. */
    public static final long STANDIN_FIRST240_MAX_BYTES = 350_000_000L;
    public static final double STANDIN_FIRST_SEC = 240.0;

    /** First-240 s read cost of a stand-in copy, or size when duration unknown. */
    public static double first240Bytes(long realBytes, double durationSec) {
        if (realBytes <= 0) return 0;
        if (!(durationSec > 0) || !Double.isFinite(durationSec)) return (double) realBytes;
        return ((double) realBytes) * Math.min(STANDIN_FIRST_SEC, durationSec) / durationSec;
    }

    /** True when a stand-in's first-240 s cost fits the 350 MB budget. Unknown or
     * non-positive durations never qualify (fail closed): a copy whose runtime is
     * unknown cannot be priced. A known runtime under 60 s (a 10 s clip) is never an
     * episode stand-in: floorBytes and DURATION_GATE_S are both inactive when the
     * target runtime is unknown, so the cost check alone must refuse it. */
    public static boolean standInCostOk(long realBytes, double durationSec) {
        if (realBytes <= 0 || !(durationSec > 0) || !Double.isFinite(durationSec)) return false;
        if (durationSec < 60.0) return false;
        return first240Bytes(realBytes, durationSec) <= (double) STANDIN_FIRST240_MAX_BYTES;
    }

    /** Real MB per minute of episode from a probed size, or -1 when unpriceable. */
    public static double realMbPerMin(long realBytes, double durationSec) {
        if (realBytes <= 0 || !(durationSec > 0) || !Double.isFinite(durationSec)) return -1;
        return (realBytes / 1_000_000.0) / (durationSec / 60.0);
    }

    /** True when this copy's real MB/min exceeds the 40 MB/min ceiling. */
    public static boolean exceedsCeiling(long realBytes, double durationSec) {
        return waitLighter(realMbPerMin(realBytes, durationSec));
    }

    /** True when this copy's real rate is more than 3x the lightest live copy found. */
    public static boolean skipHeavy(double rate, double lightest) {
        return rate > 0 && lightest > 0 && rate > SP41E_HEAVY_RATIO * lightest;
    }

    /** True when this live copy is absolutely heavy: hold it, keep waiting for a lighter copy. */
    public static boolean waitLighter(double rate) {
        return rate > SP41E_ABS_MB_PER_MIN;
    }

    /**
     * Mid-read abort decision: after the settling window, bytes per decoded audio-second
     * past 3x the copy's own file rate mean the read is blowing up (re-fetch storms,
     * pathological index walks), so abort it and move to the next copy. Pure.
     */
    public static boolean rateAbort(long bytes, double audioSec, double wallSec, long fileSize, double durSec) {
        if (!(wallSec >= SP41E_ABORT_WALL_S) || !(audioSec >= SP41E_ABORT_MIN_AUDIO_S)) return false;
        if (fileSize <= 0 || !(durSec > 0) || !Double.isFinite(durSec) || bytes <= 0) return false;
        double expected = (double) fileSize / durSec;
        return expected > 0 && ((double) bytes / audioSec) > SP41E_ABORT_RATIO * expected;
    }

    /**
     * SP-41o: absolute mid-read abort for uniformly heavy reference/stand-in copies.
     * Fires once wall >= 10 s OR decoded audio >= 20 s (past a 5 s audio floor so startup header
     * bytes never trip it) if actual bytes per minute of decoded audio exceed 48 MB/min. Pure.
     */
    public static boolean absRateAbort(long bytes, double audioSec, double wallSec) {
        return absRateAbort(bytes, audioSec, wallSec, SP41O_ABS_ABORT_MB_PER_MIN);
    }

    /** SP-41z: stand-in mid-read ceiling matching the 350 MB / 240 s admission budget
     * (350 MB / 240 s = 87.5 MB/min, plus headroom): stand-ins admitted at 48-87.5 MB/min
     * must not be aborted by the 48 MB/min reference ceiling. References keep 48. Pure. */
    public static final double STANDIN_ABS_ABORT_MB_PER_MIN = 105.0;

    /** Same absolute abort against an explicit ceiling (stand-ins use the 105 MB/min
     * stand-in ceiling, references use the 48 MB/min ceiling). Pure. */
    public static boolean absRateAbort(long bytes, double audioSec, double wallSec, double ceilingMbPerMin) {
        if (bytes <= 0 || !(audioSec >= SP41O_ABORT_AUDIO_FLOOR_S)) return false;
        if (!(wallSec >= SP41O_ABORT_WALL_S || audioSec >= SP41O_ABORT_MIN_AUDIO_S)) return false;
        if (!(ceilingMbPerMin > 0) || !Double.isFinite(ceilingMbPerMin)) return false;
        double mbPerMin = (bytes / 1_000_000.0) / (audioSec / 60.0);
        return mbPerMin > ceilingMbPerMin;
    }

    /** The per-copy log line (no URL, no file name). */
    public static String sp41eCopyLine(String episodeId, double rate, String action) {
        long v = rate > 0 && Double.isFinite(rate) ? Math.round(rate) : -1;
        return "sp41e copy ep=" + episodeId + " real_mb_per_min=" + v + " action=" + action;
    }

    /** SP-41o timeable pricing line (no URL, no file name): action is use, refuse, or abort. */
    public static String sp41oPriceLine(String role, String ep, double rate, String action) {
        long v = rate > 0 && Double.isFinite(rate) ? Math.round(rate) : -1;
        return "sp41o price role=" + (role == null ? "ref" : role)
                + " ep=" + (ep == null ? "-" : ep)
                + " real_mb_per_min=" + v
                + " action=" + action;
    }

    /**
     * SP-41o: prices every probed reference (cached, small-ref, today, and c.small==null) against
     * the 40 MB/min ceiling. Light/cached copies are kept first up to maxRefs; >40 MB/min heavy
     * copies are refused unless the run would drop below minRefs, in which case the lightest
     * heavy fallbacks sort last and only fill up to minRefs. Pure.
     */
    static List<OneAheadPlanner.FileRef> selectPricedRefs(List<OneAheadPlanner.FileRef> candidates,
                                                          double defaultDurSec, int minRefs, int maxRefs,
                                                          java.util.function.Consumer<String> log) {
        List<OneAheadPlanner.FileRef> light = new ArrayList<>();
        List<OneAheadPlanner.FileRef> heavy = new ArrayList<>();
        if (candidates != null) {
            for (OneAheadPlanner.FileRef r : candidates) {
                if (r == null) continue;
                if (r.cached) {
                    light.add(r);
                    continue;
                }
                double d = r.durationSec > 0 ? r.durationSec : defaultDurSec;
                double rate = realMbPerMin(r.fileSize, d);
                if (waitLighter(rate)) {
                    if (log != null) log.accept(sp41oPriceLine("ref", r.episodeId, rate, "refuse"));
                    heavy.add(r);
                } else {
                    if (log != null) log.accept(sp41oPriceLine("ref", r.episodeId, rate, "use"));
                    light.add(r);
                }
            }
        }
        List<OneAheadPlanner.FileRef> out = new ArrayList<>();
        for (OneAheadPlanner.FileRef r : light) {
            if (out.size() >= maxRefs) break;
            out.add(r);
        }
        if (out.size() < minRefs && !heavy.isEmpty()) {
            heavy.sort(java.util.Comparator.comparingLong(r -> r.fileSize));
            for (OneAheadPlanner.FileRef r : heavy) {
                if (out.size() >= minRefs || out.size() >= maxRefs) break;
                double d = r.durationSec > 0 ? r.durationSec : defaultDurSec;
                if (log != null) log.accept(sp41oPriceLine("ref-fallback", r.episodeId, realMbPerMin(r.fileSize, d), "use"));
                out.add(r);
            }
        }
        return out;
    }

    /** Comparator over episode ids: nearest-first to the target, episode 1 (the pilot) last.
     * Later episodes win distance ties (their intros match the target's era); unnumbered
     * ids keep their input order. Pure; general rule, no show names. */
    static java.util.Comparator<String> epDistance(String targetId) {
        final int[] t = Detector.epOrder(targetId);
        final boolean nt = OneAheadPlanner.isNumberedTarget(t);
        return (a, b) -> {
            int[] ea = Detector.epOrder(a), eb = Detector.epOrder(b);
            boolean ka = OneAheadPlanner.isNumberedTarget(ea), kb = OneAheadPlanner.isNumberedTarget(eb);
            boolean pa = ka && ea[ea.length - 1] == 1, pb = kb && eb[eb.length - 1] == 1;
            if (pa != pb) return pa ? 1 : -1;
            if (!nt) return 0;
            if (ka != kb) return ka ? -1 : 1;
            if (!ka) return 0;
            boolean sa = sameSeason(t, ea), sb = sameSeason(t, eb);
            if (sa != sb) return sa ? -1 : 1;
            if (sa) {
                int da = Math.abs(ea[ea.length - 1] - t[t.length - 1]);
                int db = Math.abs(eb[eb.length - 1] - t[t.length - 1]);
                if (da != db) return da - db;
                return eb[eb.length - 1] - ea[ea.length - 1];
            }
            int da = OneAheadPlanner.epBand(t, ea), db = OneAheadPlanner.epBand(t, eb);
            if (da != db) return da - db;
            return 0;
        };
    }

    /** Same season prefix (all but the episode number equal); needs numbered ids of equal shape. */
    private static boolean sameSeason(int[] t, int[] e) {
        if (t.length != e.length || t.length < 2) return false;
        for (int i = 0; i < t.length - 1; i++) if (t[i] != e[i]) return false;
        return true;
    }

    /** Reference episodes nearest-first with episode 1 (the pilot) last: pilots often lack
     * the intro or open long, so they must not be read first. Stable. */
    static List<EpisodePick> orderRefEpisodes(List<EpisodePick> in, String targetId) {
        List<EpisodePick> out = new ArrayList<>(in);
        if (out.size() < 2 || targetId == null || targetId.isEmpty()) return out;
        final java.util.Comparator<String> cmp = epDistance(targetId);
        out.sort((a, b) -> cmp.compare(a == null ? null : a.episodeId, b == null ? null : b.episodeId));
        return out;
    }

    /** One episode's choice: the row to read first, the rows to try when its container is refused, and why. */
    public static final class Pick {
        public final String[] row;
        /** Rows after {@link #row}, in order; the last is today's pick when {@link #defaultLast}. */
        public final List<String[]> alts;
        public final boolean defaultLast;
        /** True when {@link #row} is a small copy that the duration check must clear; false for today's pick. */
        public final boolean gated;
        public final int rows, cached, passed;
        public final String reason;
        Pick(String[] row, List<String[]> alts, boolean defaultLast, boolean gated, int rows, int cached, int passed, String reason) {
            this.row = row; this.alts = alts; this.defaultLast = defaultLast; this.gated = gated;
            this.rows = rows; this.cached = cached; this.passed = passed; this.reason = reason;
        }
    }

    private static boolean sameUrl(String[] a, String[] b) {
        return a != null && b != null && a.length > 0 && b.length > 0 && a[0] != null && a[0].equals(b[0]);
    }

    // ---- release-name identity (same episode of the same show) ----------------------------------
    // A stream list for one episode can carry same-named other titles (another year, another season,
    // another show). Before anything is downloaded a name is all there is: parse its episode token,
    // year and title, and let the list itself say what is normal (the most common episode, year and
    // title among its rows). A row that plainly disagrees is never a reference, on any pick path.

    private static final java.util.regex.Pattern EP_SE = java.util.regex.Pattern.compile(
            "(?<![a-z0-9])s(\\d{1,3})[\\s._\u2022\u00b7-]{0,5}ep?(\\d{1,4})(?![0-9])");
    private static final java.util.regex.Pattern EP_NXM = java.util.regex.Pattern.compile(
            "(?<![0-9])(\\d{1,2})x(\\d{2,3})(?![0-9])");
    private static final java.util.regex.Pattern EP_ONLY = java.util.regex.Pattern.compile(
            "(?<![a-z0-9])ep?(\\d{1,4})(?![0-9])");
    private static final java.util.regex.Pattern YEAR = java.util.regex.Pattern.compile(
            "(?<![0-9])(19\\d{2}|20\\d{2})(?![0-9])");

    /**
     * SP-201: preserves episode identity from {@code stream.title} when {@code stream.fileName} is blank or
     * carries only an episode title / season-less number (e.g. "Thirty-Eight Snub.mkv", "02.mkv", ""), so
     * stand-in and neighbour identity checks do not reject valid single-episode rows while keeping any file
     * extension at the end and leaving pack headers without an episode number rejected as packs. Pure.
     */
    public static String sp201RowFileName(String fileName, String title) {
        String fn = fileName == null ? "" : fileName.trim();
        int[] fEp = nameEpisode(fn);
        if (fEp != null && fEp[0] > 0) return fn;
        if (title == null) return fn;
        String bestLine = "";
        String firstLine = "";
        for (String raw : title.split("\\r?\\n")) {
            String ln = raw == null ? "" : raw.trim();
            if (ln.isEmpty()) continue;
            if (firstLine.isEmpty()) firstLine = ln;
            int[] tEp = nameEpisode(ln);
            if (tEp != null && (tEp[0] > 0 || bestLine.isEmpty())) {
                bestLine = ln;
                if (tEp[0] > 0) break;
            }
        }
        if (fn.isEmpty()) return !bestLine.isEmpty() ? bestLine : firstLine;
        if (bestLine.isEmpty() || bestLine.endsWith(fn)) return bestLine.isEmpty() ? fn : bestLine;
        return bestLine + " " + fn;
    }

    /** {season, episode} a release name declares, episode-only numbering as season 0; null when it declares none. */
    public static int[] nameEpisode(String name) {
        if (name == null) return null;
        String n = name.toLowerCase(java.util.Locale.ROOT);
        java.util.regex.Matcher m = EP_SE.matcher(n);
        if (m.find()) return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))};
        m = EP_NXM.matcher(n);
        if (m.find()) return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))};
        m = EP_ONLY.matcher(n);
        if (m.find()) return new int[]{0, Integer.parseInt(m.group(1))};
        return null;
    }

    /** The 4-digit year a release name declares, 0 when it declares none. Geometry (1920x1080 either side) never counts. */
    static int nameYear(String name) {
        if (name == null) return 0;
        java.util.regex.Matcher m = YEAR.matcher(name);
        while (m.find()) {
            int s = m.start(), e = m.end();
            boolean beforeX = s > 0 && (name.charAt(s - 1) == 'x' || name.charAt(s - 1) == 'X');
            boolean afterX = e < name.length() && (name.charAt(e) == 'x' || name.charAt(e) == 'X');
            if (beforeX || afterX) continue;
            return Integer.parseInt(m.group(1));
        }
        return 0;
    }

    // Weak episode styles StreamRanker also counts (same shapes and exclusions):
    // anime "- 05", "#4", "[04]", "04v2". Years, resolutions and codec tags never count.
    private static final java.util.regex.Pattern WEAK_DASH = java.util.regex.Pattern.compile(
            "(?:^|[\\s._])-\\s*[._]?(\\d{2,4})(?:v\\d)?(?=[\\s._]|$|\\[|\\()");
    private static final java.util.regex.Pattern WEAK_HASH = java.util.regex.Pattern.compile(
            "(?<![A-Za-z0-9&#])#[ ]?(\\d{1,4})(?:v\\d)?(?![A-Za-z0-9])(?!\\.\\d)");
    private static final java.util.regex.Pattern WEAK_BRACKET = java.util.regex.Pattern.compile("\\[(\\d{2,3})(?:v\\d)?\\]");
    private static final java.util.regex.Pattern WEAK_VERSIONED = java.util.regex.Pattern.compile(
            "(?<![A-Za-z0-9])(\\d{2,3})v\\d{1,2}(?![A-Za-z0-9])");

    private static boolean resolutionOrYear(int e) {
        return (e >= 1900 && e <= 2099) || e == 240 || e == 360 || e == 480 || e == 540 || e == 576
                || e == 720 || e == 1080 || e == 1440 || e == 2160 || e == 4320 || e == 264 || e == 265;
    }

    private static int number(String s) {
        try { return Integer.parseInt(s); } catch (RuntimeException bad) { return -1; }
    }

    /**
     * True when a release name declares an episode number in any style the picker counts
     * ({@link #nameEpisode} plus the weak anime styles above). A numberless name is a pack
     * or collection, never one episode.
     */
    static boolean hasEpisodeToken(String name) {
        if (name == null) return false;
        if (nameEpisode(name) != null) return true;
        java.util.regex.Matcher m = WEAK_DASH.matcher(name);
        while (m.find()) if (!resolutionOrYear(number(m.group(1)))) return true;
        m = WEAK_HASH.matcher(name);
        while (m.find()) if (!resolutionOrYear(number(m.group(1)))) return true;
        m = WEAK_BRACKET.matcher(name);
        while (m.find()) if (!resolutionOrYear(number(m.group(1)))) return true;
        m = WEAK_VERSIONED.matcher(name);
        while (m.find()) if (!resolutionOrYear(number(m.group(1)))) return true;
        return false;
    }

    /** Title words before the episode token (year dropped), "" when the name has no episode token. One leading [...] group tag stripped. */
    static String nameTitle(String name) {
        if (name == null) return "";
        String n = name.toLowerCase(java.util.Locale.ROOT);
        int cut = -1;
        java.util.regex.Matcher m = EP_SE.matcher(n);
        if (m.find()) cut = m.start();
        if (cut < 0) { m = EP_NXM.matcher(n); if (m.find()) cut = m.start(); }
        if (cut < 0) { m = EP_ONLY.matcher(n); if (m.find()) cut = m.start(); }
        if (cut < 0) return "";
        String head = n.substring(0, cut).trim();
        int b0 = head.indexOf('[');
        if (b0 >= 0 && head.substring(0, b0).replaceAll("[^a-z0-9]+", "").isEmpty()) {
            int close = head.indexOf(']', b0);
            if (close > b0) head = head.substring(close + 1).trim();
        }
        StringBuilder b = new StringBuilder();
        for (String w : head.split("[^a-z0-9]+")) {
            if (w.isEmpty() || (w.length() == 4 && YEAR.matcher(w).matches())) continue;
            if (b.length() > 0) b.append(' ');
            b.append(w);
        }
        return b.toString();
    }

    /** What the rows of one list agree on: modal episode, modal year and modal title (each only on a clear vote). */
    static final class Consensus {
        int season = -1, episode = -1, year = 0;
        String title = "";
        /** SP-351b: other accepted titles (OneAheadProxyProbe.sp351Titles); null = the consensus title only. */
        java.util.Set<String> sp351Titles;
    }

    /** SP-351b: the list's accepted titles, the light-copy rule without a playing file (a neighbour list has none). */
    static Consensus withTitles(Consensus cons, List<String[]> rows, int[] wantEp) {
        if (cons == null || rows == null) return cons;
        String[] urls = new String[rows.size()], names = new String[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            urls[i] = r != null && r.length > 0 ? r[0] : null;
            names[i] = r != null && r.length > 1 ? r[1] : null;
        }
        cons.sp351Titles = OneAheadProxyProbe.sp351Titles(urls, names, null, cons,
                wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1]);
        return cons;
    }

    /** Shared StreamRanker episode decision for a release name (no copy): MULTI/REJECT/PACK refuse. */
    static int sharedKind(String name, int wantSeason, int wantEpisode, int absEpisode) {
        try {
            String n = name == null ? "" : name;
            return app.tikkamasalla.stremio.introskip.StreamRanker.episodeKind(
                    new app.tikkamasalla.stremio.introskip.StreamRanker.Stream("", n, "", "", ""), wantSeason, wantEpisode, absEpisode);
        } catch (Throwable ignored) {
            return app.tikkamasalla.stremio.introskip.StreamRanker.EP_UNKNOWN;
        }
    }

    /** Shared StreamRanker alternate-cut flag for a release name (no copy): broadcast cut is false. */
    static boolean sharedAltCut(String name) {
        try {
            String n = name == null ? "" : name;
            return app.tikkamasalla.stremio.introskip.StreamRanker.isAltCut(
                    new app.tikkamasalla.stremio.introskip.StreamRanker.Stream("", n, "", "", ""));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static <T> java.util.Map.Entry<T, Integer> modal(java.util.Map<T, Integer> votes) {
        java.util.Map.Entry<T, Integer> best = null;
        boolean tie = false;
        for (java.util.Map.Entry<T, Integer> e : votes.entrySet()) {
            if (best == null || e.getValue() > best.getValue()) { best = e; tie = false; }
            else if (e.getValue().equals(best.getValue())) tie = true;
        }
        return tie ? null : best;
    }

    static Consensus consensusOf(List<String[]> rows) {
        Consensus c = new Consensus();
        if (rows == null) return c;
        java.util.Map<String, Integer> eps = new java.util.HashMap<>(), years = new java.util.HashMap<>(), titles = new java.util.HashMap<>();
        for (String[] r : rows) {
            if (r == null || r.length < 2) continue;
            int[] ep = nameEpisode(r[1]);
            if (ep != null) eps.merge(ep[0] + ":" + ep[1], 1, Integer::sum);
            int y = nameYear(r[1]);
            if (y > 0) years.merge(String.valueOf(y), 1, Integer::sum);
            String t = nameTitle(r[1]);
            if (!t.isEmpty()) titles.merge(t, 1, Integer::sum);
        }
        java.util.Map.Entry<String, Integer> e = modal(eps);
        if (e != null && e.getValue() >= 2) {
            c.season = Integer.parseInt(e.getKey().split(":")[0]);
            c.episode = Integer.parseInt(e.getKey().split(":")[1]);
        }
        java.util.Map.Entry<String, Integer> y = modal(years);
        if (y != null && y.getValue() >= 2) c.year = Integer.parseInt(y.getKey());
        java.util.Map.Entry<String, Integer> t = modal(titles);
        if (t != null && t.getValue() >= 2) c.title = t.getKey();
        return c;
    }

    /** {season, episode} of an episode id like tt6611916:1:3, null when it does not end in two numbers. */
    static int[] episodeOf(String episodeId) {
        if (episodeId == null) return null;
        String[] p = episodeId.split(":");
        if (p.length < 3) return null;
        try {
            return new int[]{Integer.parseInt(p[p.length - 2].trim()), Integer.parseInt(p[p.length - 1].trim())};
        } catch (RuntimeException bad) { return null; }
    }

    /**
     * True when a release name can be the wanted episode: a declared episode, year or title that
     * disagrees with the list's consensus (or with the wanted episode, when known) refuses it.
     * A name that declares nothing is not refused here; the size floor and the duration check
     * after the open carry it.
     * Shared StreamRanker decisions (no copy): a double/triple file (MULTI), a season-less number
     * for season 2+ without the absolute number (REJECT), and a season/series pack (PACK) refuse.
     */
    static boolean identitySafe(String name, Consensus cons, int wantSeason, int wantEpisode) {
        return identitySafe(name, cons, wantSeason, wantEpisode, 0);
    }

    /** Same check with the absolute episode number known (anime season-less "Show - 27" for 2:3). */
    static boolean identitySafe(String name, Consensus cons, int wantSeason, int wantEpisode, int absEpisode) {
        if (name == null || cons == null) return true;
        if (wantEpisode > 0) {
            int kind = sharedKind(name, wantSeason, wantEpisode, absEpisode);
            if (kind == app.tikkamasalla.stremio.introskip.StreamRanker.EP_REJECT
                    || kind == app.tikkamasalla.stremio.introskip.StreamRanker.EP_MULTI
                    || kind == app.tikkamasalla.stremio.introskip.StreamRanker.EP_PACK) return false;
        }
        int[] ep = nameEpisode(name);
        if (ep != null) {
            if (wantEpisode > 0 && ep[1] != wantEpisode) return false;
            if (wantSeason > 0 && ep[0] > 0 && ep[0] != wantSeason) return false;
            if (cons.episode > 0 && ep[1] != cons.episode) return false;
            if (cons.season > 0 && ep[0] > 0 && ep[0] != cons.season) return false;
        }
        int y = nameYear(name);
        if (y > 0 && cons.year > 0 && y != cons.year) return false;
        String t = nameTitle(name);
        return t.isEmpty() || cons.title.isEmpty() || t.equals(cons.title)
                || OneAheadProxyProbe.sp351TitleOk(name, cons, cons.sp351Titles, wantSeason, wantEpisode); // SP-351b
    }

    /**
     * The smallest row that passes every guard of {@link OneAheadGate#smallReferenceRows} (cached, language, layout, floor,
     * not junk), then up to {@link #MAX_SMALL_TRIES} - 1 more, then today's pick {@code dflt}. No row passing, or the smallest
     * one being today's pick, leaves today's pick alone and unchecked.
     */
    public static Pick choose(List<String[]> rows, OneAheadGate.RefWant want, String[] dflt) {
        return choose(rows, want, dflt, null);
    }

    /**
     * The same choice with the wanted episode known (an id like tt6611916:1:3): a name declaring
     * another season or episode is refused outright, not only against the list's consensus.
     * When no row passes every guard and the identity check, nothing is picked (reason
     * {@code none-safe}): the old code returned today's group-first pick unchecked in that case,
     * which read same-named other titles (a 200 MB 25-minute anime for a 54-minute episode).
     */
    public static Pick choose(List<String[]> rows, OneAheadGate.RefWant want, String[] dflt, String episodeId) {
        return choose(rows, want, dflt, episodeId, 0);
    }

    /**
     * Same choice with the absolute episode number known (anime "Show - 27" for 2:3 with abs 27):
     * a season-less number matches season 2+ only through the absolute number (shared StreamRanker rule).
     */
    public static Pick choose(List<String[]> rows, OneAheadGate.RefWant want, String[] dflt, String episodeId, int absEpisode) {
        int n = rows == null ? 0 : rows.size(), cached = 0;
        if (rows != null) for (String[] r : rows) if (r != null && r.length > 2 && "1".equals(r[2])) cached++;
        int[] wantEp = episodeOf(episodeId);
        Consensus cons = withTitles(consensusOf(rows), rows, wantEp); // SP-351b
        List<String[]> ok = new ArrayList<>();
        for (String[] r : OneAheadGate.smallReferenceRows(rows, want)) {
            if (identitySafe(r.length > 1 ? r[1] : "", cons,
                    wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode)) ok.add(r);
        }
        ok = sp348WantedFirst(ok, want); // SP-348
        if (ok.isEmpty()) {
            // Unknown layout (job admitted before the player reported the track): the layout
            // guard refused every row. Try again without it, still through identitySafe: a
            // wanted-language row refused only for the layout wins over any other-language row,
            // so language fallback below is the last resort.
            if (want != null && want.channels <= 0) {
                List<String[]> fallback = new ArrayList<>();
                for (String[] r : OneAheadGate.smallReferenceRows(rows, want, false)) {
                    if (identitySafe(r.length > 1 ? r[1] : "", cons,
                            wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode)) fallback.add(r);
                }
                fallback = sp348WantedFirst(fallback, want); // SP-348
                if (!fallback.isEmpty()) {
                    // SP-174: the playing file's release family first here too (the stand-in is ranked that way;
                    // the known-layout path below has done it since SP-45). The rest stay smallest first.
                    String fbReason174 = "layout-unknown-safe";
                    String[] fam174 = SP174_ENABLED && want.targetName != null && !want.targetName.isEmpty()
                            ? sameFamilyPick(fallback, want) : null;
                    if (fam174 != null) {
                        if (fam174 != fallback.get(0)) { fallback.remove(fam174); fallback.add(0, fam174); }
                        fbReason174 = "layout-unknown-same-family";
                    }
                    if (sameUrl(fallback.get(0), dflt)) {
                        List<String[]> falts = new ArrayList<>();
                        for (int i = 1; i < fallback.size() && falts.size() < SP204_MAX_READ_FALLBACKS; i++)
                            if (!sameUrl(fallback.get(i), dflt)) falts.add(fallback.get(i));
                        return new Pick(dflt, falts, false, false, n, cached, fallback.size(), fbReason174);
                    }
                    List<String[]> falts = new ArrayList<>();
                    for (int i = 1; i < fallback.size() && falts.size() < MAX_SMALL_TRIES - 1; i++) if (!sameUrl(fallback.get(i), dflt)) falts.add(fallback.get(i));
                    boolean faltail = dflt != null && identitySafe(dflt.length > 1 ? dflt[1] : "", cons,
                            wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode);
                    if (faltail) falts.add(dflt);
                    return new Pick(fallback.get(0), falts, faltail, true, n, cached, fallback.size(), fbReason174);
                }
            }
            // Same-pack wanted-language rows before any other-language row.
            Pick packOrNone = samePackOrNone(rows, want, cons, wantEp, absEpisode, n, cached);
            if (packOrNone.row != null) return packOrNone;
            // Wanted-language preference, last resort: a row refused only for the wanted language
            // (every other gate passes, identity holds) is allowed when no wanted-language row passes.
            // Same cached/floor/junk/layout rules as above, smallest first; a row that also fails
            // another gate stays refused for that gate.
            if (want != null && want.lang != null && !want.lang.isEmpty()) {
                OneAheadGate.RefWant noLang = new OneAheadGate.RefWant(want.group, "", want.channels,
                        want.durationSec, want.targetName);
                List<String[]> other = new ArrayList<>();
                if (rows != null) for (String[] r : rows) {
                    if (r == null || r.length < 2) continue;
                    if (!"language".equals(OneAheadGate.smallRefuseReason(r, want, true))) continue;
                    if (OneAheadGate.smallRefuseReason(r, noLang, true) != null) continue;
                    if (!identitySafe(r[1] == null ? "" : r[1], cons,
                            wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode)) continue;
                    other.add(r);
                }
                final java.util.Map<String[], Long> otherSizes = new java.util.IdentityHashMap<>();
                for (String[] r : other) otherSizes.put(r, sizeOf(r));
                other.sort((x, y) -> {
                    boolean ax = sharedAltCut(x[1] == null ? "" : x[1]);
                    boolean ay = sharedAltCut(y[1] == null ? "" : y[1]);
                    if (ax != ay) return ax ? 1 : -1;
                    return OneAheadGate.compareCopySize(otherSizes.get(x), x[1], otherSizes.get(y), y[1]);
                });
                if (!other.isEmpty()) {
                    if (sameUrl(other.get(0), dflt)) return new Pick(dflt, new ArrayList<String[]>(), false, false, n, cached, other.size(), "lang-fallback");
                    List<String[]> alts = new ArrayList<>();
                    for (int i = 1; i < other.size() && alts.size() < MAX_SMALL_TRIES - 1; i++) if (!sameUrl(other.get(i), dflt)) alts.add(other.get(i));
                    boolean tail = dflt != null && identitySafe(dflt.length > 1 ? dflt[1] : "", cons,
                            wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode);
                    if (tail) alts.add(dflt);
                    return new Pick(other.get(0), alts, tail, true, n, cached, other.size(), "lang-fallback");
                }
            }
            // SP-158 (demote, do not refuse): nothing passed and no last resort above stepped in. Rows that pass
            // every guard except the sound layout (the name declares another channel count, or declares none and
            // is another release group), in the wanted language and identity-safe, are the last resort, smallest
            // first. A neighbour only lends its opening; the detector publishes on its own score. TV 11-30 and
            // 12-03: 14 to 16 of 16 to 18 rows per neighbour were refused for the layout alone, the job ran with
            // no neighbour and found nothing on three episodes of one show.
            // Only a file that names its own episode and is episode-sized: a season pack, a nameless row or a
            // pack-total size is never a last resort (their only guard so far was the layout one).
            if (want != null && want.channels > 0) {
                List<String[]> lay = sp158LayoutRows(rows, want, cons, wantEp, absEpisode);
                if (!lay.isEmpty()) {
                    // Review 12-03: the chain is the guarded rows and nothing else, always gated. Today's pick
                    // is in it only when it passed every guard above itself (then it is one of lay): it is
                    // never appended as the ungated 'today' tail, which the size floor, the heavy-row skip
                    // and the duration gate do not look at.
                    List<String[]> lalts = new ArrayList<>();
                    for (int i = 1; i < lay.size() && lalts.size() < MAX_SMALL_TRIES - 1; i++) if (!sameUrl(lay.get(i), lay.get(0))) lalts.add(lay.get(i));
                    return new Pick(lay.get(0), lalts, false, true, n, cached, lay.size(), "layout-fallback");
                }
            }
            return packOrNone;
        }
        // SP-294 (tier 1): when every strict-layout row exceeds the 40 MB/min ceiling (guaranteed
        // SP-41e wait / RATE_GATE abort, e.g. 5 GB 1080p K-drama), prefer a fast wanted-language
        // silent-layout SP-158 copy (declaredChannels == 0, e.g. 318-480 MB mSD/MeGusta) over both
        // the heavy 5 GB copy and other-language dubs (SP-07).
        Pick sp294Silent = sp294SpeedLayoutPick(rows, ok, want, cons, wantEp, absEpisode, n, cached, true);
        if (sp294Silent != null) return sp294Silent;
        // Reference speed rule (SP-07): a huge wanted-language row costs many bytes
        // before it votes. When it averages over FAST_REF_MAX_BPS, a fast
        // identity-safe other-language row (at most half its size) wins instead,
        // keeping the wanted row first in alts. General rule, no show names.
        if (want != null && want.durationSec > 0 && want.lang != null && !want.lang.isEmpty() && !ok.isEmpty()) {
            long wantedSize = sizeOf(ok.get(0));
            if (wantedSize > 0 && (double) wantedSize / want.durationSec > FAST_REF_MAX_BPS) {
                OneAheadGate.RefWant noLang = new OneAheadGate.RefWant(want.group, "", want.channels,
                        want.durationSec, want.targetName);
                List<String[]> other = new ArrayList<>();
                for (String[] r : rows) {
                    if (r == null || r.length < 2) continue;
                    if (!"language".equals(OneAheadGate.smallRefuseReason(r, want, true))) continue;
                    if (OneAheadGate.smallRefuseReason(r, noLang, true) != null) continue;
                    if (!identitySafe(r[1] == null ? "" : r[1], cons,
                            wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode)) continue;
                    other.add(r);
                }
                final java.util.Map<String[], Long> otherSizes = new java.util.IdentityHashMap<>();
                for (String[] r : other) otherSizes.put(r, sizeOf(r));
                other.sort((x, y) -> {
                    boolean ax = sharedAltCut(x[1] == null ? "" : x[1]);
                    boolean ay = sharedAltCut(y[1] == null ? "" : y[1]);
                    if (ax != ay) return ax ? 1 : -1;
                    return OneAheadGate.compareCopySize(otherSizes.get(x), x[1], otherSizes.get(y), y[1]);
                });
                String[] fast = null;
                for (String[] r : other) {
                    long s = sizeOf(r);
                    if (s <= 0) continue;
                    if ((double) s / want.durationSec <= FAST_REF_MAX_BPS && s * 2 <= wantedSize) { fast = r; break; }
                }
                if (fast != null) {
                    List<String[]> speedAlts = new ArrayList<>();
                    speedAlts.add(ok.get(0));
                    boolean speedTail = dflt != null && !sameUrl(dflt, fast) && !sameUrl(dflt, ok.get(0))
                            && identitySafe(dflt.length > 1 ? dflt[1] : "", cons,
                            wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode);
                    if (speedTail) speedAlts.add(dflt);
                    return new Pick(fast, speedAlts, speedTail, true, n, cached, other.size(), "speed-other-lang");
                }
            }
        }
        // SP-294 (tier 2): if no silent-layout row and no SP-07 other-language row stepped in while
        // every strict-layout row still exceeds 40 MB/min, accept a fast wanted-language SP-158 row
        // even with a declared opposite layout, keeping ok.get(0) as the gated fallback.
        Pick sp294Any = sp294SpeedLayoutPick(rows, ok, want, cons, wantEp, absEpisode, n, cached, false);
        if (sp294Any != null) return sp294Any;
        String reason = "smallest-ok";
        if (sameUrl(ok.get(0), dflt)) {
            List<String[]> alts = new ArrayList<>();
            for (int i = 1; i < ok.size() && alts.size() < SP204_MAX_READ_FALLBACKS; i++)
                if (!sameUrl(ok.get(i), dflt)) alts.add(ok.get(i));
            return new Pick(dflt, alts, false, false, n, cached, ok.size(), reason);
        }
        // SP-45: the same release family as the playing file first (the same release group or
        // source tag, via sameSource: the slice-1 stand-in rule rankChain already probes in).
        // Only among rows that passed every guard, and only when the playing row is known
        // (non-empty targetName, so old 4-arg RefWant callers keep smallest-ok exactly). The
        // duration gate and the 40 MB/min ceiling still apply downstream (resolve/accepts and
        // exceedsCeiling); language already passed in ok. Falls back to smallest-ok otherwise.
        String[] first = ok.get(0);
        if (want != null && want.targetName != null && !want.targetName.isEmpty()) {
            String[] fam = sameFamilyPick(ok, want);
            if (fam != null) { first = fam; reason = "same-family"; }
        }
        List<String[]> alts = new ArrayList<>();
        for (int i = 0; i < ok.size() && alts.size() < MAX_SMALL_TRIES - 1; i++) {
            String[] r = ok.get(i);
            if (sameUrl(r, first) || sameUrl(r, dflt)) continue;
            alts.add(r);
        }
        // Today's pick closes the chain only when its own name passes the identity check:
        // a same-named other title must not re-enter as the unchecked last row.
        boolean tail = dflt != null && !sameUrl(first, dflt) && identitySafe(dflt.length > 1 ? dflt[1] : "", cons,
                wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode);
        if (tail) alts.add(dflt);
        return new Pick(first, alts, tail, true, n, cached, ok.size(), reason);
    }

    /** SP-158 / SP-294: wanted-language rows that pass every guard except layout plus episode/size/identity checks. */
    private static List<String[]> sp158LayoutRows(List<String[]> rows, OneAheadGate.RefWant want, Consensus cons,
                                                  int[] wantEp, int absEpisode) {
        List<String[]> lay = new ArrayList<>();
        if (rows == null || want == null || want.channels <= 0) return lay;
        long sp158Max = sp158SizeMax(want.durationSec);
        int ws = wantEp == null ? 0 : wantEp[0], we = wantEp == null ? 0 : wantEp[1];
        for (String[] r : OneAheadGate.smallReferenceRows(rows, want, false)) {
            String nm = r.length > 1 && r[1] != null ? r[1] : "";
            if (nameEpisode(nm) == null) continue;
            if (sp158Max > 0 && sizeOf(r) > sp158Max) continue;
            if (!identitySafe(nm, cons, ws, we, absEpisode)) continue;
            if (identityRefuseReason(nm, cons, ws, we, absEpisode) != null) continue;
            lay.add(r);
        }
        return sp348WantedFirst(lay, want); // SP-348
    }

    /**
     * SP-348 (TV 12-18, The Sacred Jewel S1E2, Korean): the three smallest neighbour copies were Indian multi-dubs named
     * "[Tam + Tel + Hin]" with no Korean track. The comparison found the opening (7-62 s) on all three, but only across
     * languages, and refused it (Detector crossAloneMin). OneAheadGate.languageClash knows only full language words, so
     * these short tags passed it. A row whose name declares such languages and not the wanted one now RANKS after
     * every other row of the same list. This is a ranking, never a refusal: with nothing else listed it is read as before.
     */
    /** SP-348: short tags (counted when two or more appear) and full names (counted alone), each with its language code. */
    private static final java.util.Map<String, String> SP348_TAGS = sp348Map("tam tam tel tel hin hin mal mal kan kan ben ben"
            + " mar mar guj guj pun pan ori ori urd urd");
    private static final java.util.Map<String, String> SP348_WORDS = sp348Map("tamil tam telugu tel hindi hin malayalam mal"
            + " kannada kan bengali ben marathi mar gujarati guj punjabi pan urdu urd");
    /** SP-348 (review): full names of other languages a name may give next to the tags: naming the wanted one keeps the row. */
    private static final java.util.Map<String, String> SP348_NAMED = sp348Map("korean kor japanese jpn english eng chinese zho"
            + " mandarin zho thai tha arabic ara spanish spa french fra german deu italian ita russian rus portuguese por");

    private static java.util.Map<String, String> sp348Map(String pairs) {
        java.util.Map<String, String> m = new java.util.HashMap<>();
        String[] p = pairs.split(" ");
        for (int i = 0; i + 1 < p.length; i += 2) m.put(p[i], p[i + 1]);
        return m;
    }

    /** SP-348: true when the name declares only languages other than {@code wantLang} (two short tags, or one full name). Pure. */
    static boolean sp348OtherLangOnly(String name, String wantLang) {
        String want = Lang.normalize(wantLang);
        if (want.isEmpty() || name == null || name.isEmpty()) return false;
        int tags = 0, words = 0;
        for (String w : name.toLowerCase(java.util.Locale.ROOT).split("[^a-z]+")) {
            if (w.equals("multi") || w.equals("dual")) return false;
            String tag = SP348_TAGS.get(w), word = SP348_WORDS.get(w), named = SP348_NAMED.get(w);
            // the wanted language is named (a short code, a listed tag or a full name): never demoted
            if (want.equals(tag) || want.equals(word) || want.equals(named)
                    || (w.length() == 3 && want.equals(Lang.normalize(w)))) return false;
            if (tag != null) tags++;
            else if (word != null) words++;
        }
        return words > 0 || tags >= 2;
    }

    /** SP-348: the same rows, those naming only other languages last (stable; the list is returned as is when none do). */
    static List<String[]> sp348WantedFirst(List<String[]> rows, OneAheadGate.RefWant want) {
        String lang = want == null || want.lang == null ? "" : want.lang;
        if (rows == null || rows.size() < 2 || Lang.normalize(lang).isEmpty()) return rows;
        List<String[]> first = new ArrayList<>(rows.size()), last = new ArrayList<>();
        for (String[] r : rows) (sp348OtherLangOnly(r != null && r.length > 1 ? r[1] : "", lang) ? last : first).add(r);
        if (last.isEmpty()) return rows;
        first.addAll(last);
        return first;
    }

    /**
     * SP-294: when every strict-layout copy of the same cut in {@code ok} exceeds the 40 MB/min
     * ceiling ({@link #exceedsCeiling}), looks for a fast wanted-language SP-158 layout-fallback
     * copy (<= 40 MB/min and at most half the lightest heavy copy in {@code ok}), keeping up to
     * {@code MAX_SMALL_TRIES - 1} runner-up fast copies plus {@code ok.get(0)} as gated fallbacks.
     * When {@code silentOnly} is true, only silent-layout rows ({@code declaredChannels == 0},
     * e.g. mSD / MeGusta) qualify so wanted-language silent rows outrank SP-07 other-language dubs
     * without disturbing declared-opposite-layout cases.
     */
    private static Pick sp294SpeedLayoutPick(List<String[]> rows, List<String[]> ok, OneAheadGate.RefWant want,
                                             Consensus cons, int[] wantEp, int absEpisode,
                                             int n, int cached, boolean silentOnly) {
        if (ok == null || ok.isEmpty() || want == null || want.channels <= 0 || !(want.durationSec > 0)) return null;
        String ok0Name = ok.get(0).length > 1 && ok.get(0)[1] != null ? ok.get(0)[1] : "";
        boolean okAlt = sharedAltCut(ok0Name);
        long heavySize = Long.MAX_VALUE;
        for (String[] r : ok) {
            String nm = r != null && r.length > 1 && r[1] != null ? r[1] : "";
            if (sharedAltCut(nm) != okAlt) continue;
            long s = sizeOf(r);
            if (s <= 0) continue;
            if (!exceedsCeiling(s, want.durationSec)) return null;
            if (s < heavySize) heavySize = s;
        }
        if (heavySize == Long.MAX_VALUE || heavySize <= 0) return null;
        long halfHeavy = heavySize / 2L;
        List<String[]> fastLay = new ArrayList<>();
        for (String[] r : sp158LayoutRows(rows, want, cons, wantEp, absEpisode)) {
            if (!"layout".equals(OneAheadGate.smallRefuseReason(r, want, true))) continue;
            String nm = r.length > 1 && r[1] != null ? r[1] : "";
            if (!okAlt && sharedAltCut(nm)) continue;
            if (silentOnly && OneAheadGate.declaredChannels(nm) != 0) continue;
            long s = sizeOf(r);
            if (s <= 0 || exceedsCeiling(s, want.durationSec) || s > halfHeavy) continue;
            fastLay.add(r);
        }
        if (fastLay.isEmpty()) return null;
        if (!silentOnly) {
            // Keep broadcast-cut ordering from smallReferenceRows, preferring silent layout over declared mismatch.
            fastLay.sort((x, y) -> {
                String xn = x.length > 1 && x[1] != null ? x[1] : "";
                String yn = y.length > 1 && y[1] != null ? y[1] : "";
                boolean lx = sp348OtherLangOnly(xn, want.lang), ly = sp348OtherLangOnly(yn, want.lang); // SP-348
                if (lx != ly) return lx ? 1 : -1;
                boolean ax = sharedAltCut(xn), ay = sharedAltCut(yn);
                if (ax != ay) return ax ? 1 : -1;
                boolean sx = OneAheadGate.declaredChannels(xn) == 0;
                boolean sy = OneAheadGate.declaredChannels(yn) == 0;
                if (sx != sy) return sx ? -1 : 1;
                return OneAheadGate.compareCopySize(sizeOf(x), xn, sizeOf(y), yn);
            });
        }
        String[] first = fastLay.get(0);
        List<String[]> alts = new ArrayList<>();
        for (int i = 1; i < fastLay.size() && alts.size() < MAX_SMALL_TRIES - 1; i++) {
            String[] r = fastLay.get(i);
            if (sameUrl(r, first) || sameUrl(r, ok.get(0))) continue;
            alts.add(r);
        }
        if (!sameUrl(ok.get(0), first)) alts.add(ok.get(0));
        return new Pick(first, alts, false, true, n, cached, fastLay.size(), "speed-layout-fallback");
    }

    /** Exact normalised release name match (uses StreamRanker's title normalisation; no fuzzy matching). */
    static boolean sameReleaseName(String a, String b) {
        if (a == null || b == null) return false;
        String na, nb;
        try {
            na = app.tikkamasalla.stremio.introskip.StreamRanker.normalizeTitle(a);
            nb = app.tikkamasalla.stremio.introskip.StreamRanker.normalizeTitle(b);
            if (!na.isEmpty() || !nb.isEmpty()) {
                return !na.isEmpty() && na.equals(nb)
                        && app.tikkamasalla.stremio.introskip.StreamRanker.nativeKey(a)
                                .equals(app.tikkamasalla.stremio.introskip.StreamRanker.nativeKey(b));
            }
            String ka = app.tikkamasalla.stremio.introskip.StreamRanker.nativeKey(a);
            String kb = app.tikkamasalla.stremio.introskip.StreamRanker.nativeKey(b);
            return !ka.isEmpty() && ka.equals(kb);
        } catch (Throwable ignored) {
            na = a.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
            nb = b.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
            return !na.isEmpty() && na.equals(nb);
        }
    }

    /**
     * Addon row name of the playing stream from the target episode's own cached rows:
     * exact URL match first, else the sole row when its stated size fits the probed file
     * (within 20%, covering GB/GiB rounding), else "".
     */
    static String playingRowName(List<String> urls, List<String> names, List<String> sizes,
                                 String targetUrl, long targetSize) {
        if (urls == null || names == null || urls.isEmpty()) return "";
        if (targetUrl != null && !targetUrl.isEmpty()) {
            for (int i = 0; i < urls.size() && i < names.size(); i++) {
                if (targetUrl.equals(urls.get(i))) {
                    String nm = names.get(i);
                    return nm == null ? "" : nm;
                }
            }
        }
        if (urls.size() == 1 && !names.isEmpty()) {
            String nm = names.get(0);
            if (nm == null || nm.isEmpty()) return "";
            long rowSize = 0;
            if (sizes != null && !sizes.isEmpty() && sizes.get(0) != null) {
                try { rowSize = Long.parseLong(sizes.get(0).trim()); } catch (RuntimeException ignored) { }
            }
            if (rowSize <= 0 || targetSize <= 0
                    || Math.abs(rowSize - targetSize) <= Math.max(targetSize / 5L, 50_000_000L)) return nm;
        }
        return "";
    }

    /**
     * Last-resort rows when normal selection found nothing: cached, episode-sized, non-junk,
     * no language clash, no declared layout clash, no episode number in the name (pack/unknown,
     * never wrong-episode/wrong-season/multi/wrong-year), matching the playing stream's own row
     * name. Smallest first.
     */
    static List<String[]> samePackRows(List<String[]> rows, OneAheadGate.RefWant want, Consensus cons,
                                       int wantSeason, int wantEpisode, int absEpisode) {
        List<String[]> out = new ArrayList<>();
        if (rows == null || want == null || !(want.durationSec > 0) || want.targetName.isEmpty()) return out;
        long floor = OneAheadGate.smallRefFloor(want.durationSec);
        long maxBytes = OneAheadGate.smallRefPackMax(want.durationSec);
        final java.util.Map<String[], Long> sizes = new java.util.IdentityHashMap<>();
        for (String[] row : rows) {
            if (row == null || row.length < 4 || !"1".equals(row[2])) continue;
            long size;
            try { size = Long.parseLong(row[3]); } catch (RuntimeException unknown) { continue; }
            if (size < floor || size > maxBytes) continue;
            String name = row[1] == null ? "" : row[1];
            if (name.isEmpty() || !sameReleaseName(name, want.targetName)) continue;
            if (OneAheadGate.junkName(name) || OneAheadGate.languageClash(name, want.lang)) continue;
            if (want.channels > 0) {
                int declared = OneAheadGate.declaredChannels(name);
                if (declared != 0 && declared != (want.channels > 2 ? 6 : 2)) continue;
            }
            if (nameEpisode(name) != null) continue;
            int kind = sharedKind(name, wantSeason, wantEpisode > 0 ? wantEpisode : 9999, absEpisode);
            if (kind != app.tikkamasalla.stremio.introskip.StreamRanker.EP_PACK
                    && kind != app.tikkamasalla.stremio.introskip.StreamRanker.EP_UNKNOWN) continue;
            int y = nameYear(name);
            if (cons != null && y > 0 && cons.year > 0 && y != cons.year) continue;
            out.add(row);
            sizes.put(row, size);
        }
        out.sort((x, y) -> Long.compare(sizes.get(x), sizes.get(y)));
        return out;
    }

    private static Pick samePackOrNone(List<String[]> rows, OneAheadGate.RefWant want, Consensus cons,
                                       int[] wantEp, int absEpisode, int n, int cached) {
        List<String[]> pack = samePackRows(rows, want, cons,
                wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode);
        if (pack.isEmpty()) return new Pick(null, new ArrayList<String[]>(), false, false, n, cached, 0, "none-safe");
        List<String[]> alts = new ArrayList<>();
        for (int i = 1; i < pack.size() && alts.size() < MAX_SMALL_TRIES - 1; i++) {
            if (!sameUrl(pack.get(i), pack.get(0))) alts.add(pack.get(i));
        }
        return new Pick(pack.get(0), alts, false, true, n, cached, pack.size(), "same-pack");
    }

    /**
     * True when no row passed only because the layout guard could not be evaluated: the viewer's channel count is
     * unknown, or a row that passes every other guard declares no layout and is not the target's release group.
     */
    static boolean layoutUnknown(List<String[]> rows, OneAheadGate.RefWant want) {
        List<String[]> rest = OneAheadGate.smallReferenceRows(rows, want, false);
        if (rest.isEmpty()) return false;
        if (want.channels <= 0) return true;
        for (String[] r : rest) if (OneAheadGate.declaredChannels(r[1] == null ? "" : r[1]) == 0) return true;
        return false;
    }

    /** Why one gate-passing row still fails identity, null when it is the wanted episode of the wanted show. */
    static String identityRefuseReason(String name, Consensus cons, int wantSeason, int wantEpisode, int absEpisode) {
        if (name == null) name = "";
        if (cons == null) return null;
        if (wantEpisode > 0) {
            int kind = sharedKind(name, wantSeason, wantEpisode, absEpisode);
            if (kind == app.tikkamasalla.stremio.introskip.StreamRanker.EP_PACK) return "pack";
            if (kind == app.tikkamasalla.stremio.introskip.StreamRanker.EP_REJECT
                    || kind == app.tikkamasalla.stremio.introskip.StreamRanker.EP_MULTI) return "wrong-episode";
        }
        int[] ep = nameEpisode(name);
        if (ep != null) {
            if (wantEpisode > 0 && ep[1] != wantEpisode) return "wrong-episode";
            if (wantSeason > 0 && ep[0] > 0 && ep[0] != wantSeason) return "wrong-season";
            if (cons.episode > 0 && ep[1] != cons.episode) return "wrong-episode";
            if (cons.season > 0 && ep[0] > 0 && ep[0] != cons.season) return "wrong-season";
        }
        int y = nameYear(name);
        if (y > 0 && cons.year > 0 && y != cons.year) return "wrong-year";
        String t = nameTitle(name);
        if (!t.isEmpty() && !cons.title.isEmpty() && !t.equals(cons.title)
                && !OneAheadProxyProbe.sp351TitleOk(name, cons, cons.sp351Titles, wantSeason, wantEpisode)) return "wrong-title"; // SP-351b
        return null;
    }

    /** Aggregated per-row refusal counts for a none-safe episode, e.g. "layout:5,language:2,pack:1". */
    static String noneSafeReasons(List<String[]> rows, OneAheadGate.RefWant want, String episodeId, int absEpisode) {
        int[] wantEp = episodeOf(episodeId);
        Consensus cons = withTitles(consensusOf(rows), rows, wantEp); // SP-351b
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        boolean layoutGuard = want != null && want.channels > 0;
        if (rows != null) for (String[] r : rows) {
            String name = r != null && r.length > 1 && r[1] != null ? r[1] : "";
            String reason = OneAheadGate.smallRefuseReason(r, want, layoutGuard);
            if (reason == null) {
                String id = identityRefuseReason(name, cons,
                        wantEp == null ? 0 : wantEp[0], wantEp == null ? 0 : wantEp[1], absEpisode);
                reason = id == null ? "pass" : id;
            }
            if ("layout-unknown".equals(reason)) reason = "layout";
            counts.put(reason, counts.containsKey(reason) ? counts.get(reason) + 1 : 1);
        }
        StringBuilder b = new StringBuilder();
        for (java.util.Map.Entry<String, Integer> e : counts.entrySet()) {
            if (b.length() > 0) b.append(',');
            b.append(e.getKey()).append(':').append(e.getValue());
        }
        return b.toString();
    }

    /**
     * SP-158 diagnostics: why the rows that fail the layout guard ALONE were not taken as a last resort, as counts
     * in the order the guards run: "no-episode:14,too-big:0,identity:2,ok:0". Numbers only.
     */
    public static String lastResortReasons(List<String[]> rows, OneAheadGate.RefWant want, String episodeId, int absEpisode) {
        int noEp = 0, big = 0, ident = 0, ok = 0;
        try {
            int[] wantEp = episodeOf(episodeId);
            Consensus cons = withTitles(consensusOf(rows), rows, wantEp); // SP-351b
            long max = want == null ? 0 : OneAheadGate.smallRefPackMax(want.durationSec);
            int ws = wantEp == null ? 0 : wantEp[0], we = wantEp == null ? 0 : wantEp[1];
            if (want != null) for (String[] r : OneAheadGate.smallReferenceRows(rows, want, false)) {
                if (OneAheadGate.smallRefuseReason(r, want, true) == null) continue; // passes the layout too: not our row
                String nm = r.length > 1 && r[1] != null ? r[1] : "";
                if (nameEpisode(nm) == null) noEp++;
                else if (max > 0 && sizeOf(r) > max) big++;
                else if (!identitySafe(nm, cons, ws, we, absEpisode) || identityRefuseReason(nm, cons, ws, we, absEpisode) != null) ident++;
                else ok++;
            }
        } catch (RuntimeException ignored) {
            // diagnostics only
        }
        return "no-episode:" + noEp + ",too-big:" + big + ",identity:" + ident + ",ok:" + ok;
    }

    /**
     * SP-158 diagnostics: the SHAPE of a row name: capitals as A, small letters as a, digits as 9, everything else
     * kept, runs of one class cut to three, at most 70 characters. It shows how a release is written (where a
     * season or an episode number sits) without showing what it says.
     */
    public static String shapeOf(String name) {
        if (name == null) return "";
        StringBuilder b = new StringBuilder();
        char last = 0;
        int run = 0;
        for (int i = 0; i < name.length() && b.length() < 70; i++) {
            char c = name.charAt(i);
            char k = Character.isUpperCase(c) ? 'A' : Character.isLowerCase(c) ? 'a' : Character.isDigit(c) ? '9'
                    : Character.isLetter(c) ? 'a' : c > 126 ? '?' : c;
            if (k == '\n' || k == '\r' || k == '\t') k = ' ';
            if (k == last && (k == 'A' || k == 'a' || k == '9' || k == '?' || k == ' ')) {
                if (++run >= 3) continue;
            } else {
                run = 0;
            }
            last = k;
            b.append(k);
        }
        return b.toString();
    }

    /** SP-158: the largest file a last-resort row may be: the episode-size limit of the runtime, or of a 60 minute
     * episode when the runtime is unknown (review 12-03: no limit applied then). */
    static long sp158SizeMax(double durationSec) {
        long m = OneAheadGate.smallRefPackMax(durationSec);
        return m > 0 ? m : OneAheadGate.smallRefPackMax(3600.0);
    }

    /** SP-158 diagnostics: the distinct shapes (at most max) of the rows that fail the layout guard alone, with their size in MB. */
    public static List<String> layoutRowShapes(List<String[]> rows, OneAheadGate.RefWant want, int max) {
        List<String> out = new ArrayList<>();
        try {
            java.util.Set<String> seen = new java.util.LinkedHashSet<>();
            if (want != null) for (String[] r : OneAheadGate.smallReferenceRows(rows, want, false)) {
                if (out.size() >= max) break;
                if (OneAheadGate.smallRefuseReason(r, want, true) == null) continue;
                String s = shapeOf(r.length > 1 ? r[1] : "");
                if (seen.add(s)) out.add(s + " mb=" + sizeOf(r) / 1_000_000L);
            }
        } catch (RuntimeException ignored) {
            // diagnostics only
        }
        return out;
    }

    /** The once-per-job log line for a none-safe episode (no URL, no file name). */
    public static String noneSafeLine(String episodeId, int rows, String reasons) {
        return "oneahead ref none-safe ep=" + episodeId + " rows=" + rows + " reasons=" + reasons;
    }

    /** The per-reference log line (no URL, no file name). */
    public static String pickLine(String episodeId, int rows, long sizeBytes, String reason) {
        return "oneahead ref pick ep=" + episodeId + " rows=" + rows + " chosen=" + (sizeBytes > 0 ? sizeBytes / 1_000_000L : 0)
                + " reason=" + reason;
    }

    /** Size in bytes of a row, 0 when unknown. */
    public static long sizeOf(String[] row) {
        try { return row == null || row.length < 4 ? 0 : Math.max(0, Long.parseLong(row[3])); }
        catch (RuntimeException unknown) { return 0; }
    }

    /** The next release of one episode, with the identity probed; gated = the duration check applies to it. */
    public static final class Step {
        public final OneAheadPlanner.FileRef ref;
        public final boolean gated;
        public final long sizeBytes;
        public Step(OneAheadPlanner.FileRef ref, boolean gated, long sizeBytes) {
            this.ref = ref; this.gated = gated; this.sizeBytes = sizeBytes;
        }
    }

    /** SP-173: a probed size under the floor divided by this is no episode at all (150 MB per hour / 8 = 18.75 MB per hour). */
    static final int SP173_JUNK_DIV = 8;

    /** SP-173: true when a copy's real size is absurd for the episode: under an eighth of the size floor. Unknown floor: never. Pure. */
    static boolean sp173Junk(long realBytes, long floorBytes) {
        return floorBytes > 0 && realBytes < floorBytes / SP173_JUNK_DIV;
    }

    /** Resolves the next release on demand (a link probe), null when none is left. */
    public interface Next { Step next(); }

    /** Probes the head of a link: {size, head hash}, null when it cannot be read. */
    public interface Probe { long[] head(String url); }

    // SP-204d: what a probe of the SP-87 replacement search gives instead of a head (compared by identity; only
    // sp204dProbe returns them with walk set, so every other probe path keeps its plain null).
    static final long[] SP204D_REFUSED = new long[0], SP204D_TIMEOUT = new long[0], SP204D_KNOWN_DEAD = new long[0];
    static final int SP204D_OTHER = 0, SP204D_DEAD = 1, SP204D_REFUSAL = 2, SP204D_TIMED_OUT = 3, SP204D_BACKOFF = 4,
            SP204D_SERVICE = 5;
    /** SP-204d: the pick line's word per kind; fallback:no-link only for a link that answered dead now. */
    static final String[] SP204D_WORDS = {"fallback:link-error", "fallback:no-link", "fallback:refused-budget",
            "fallback:timeout", "fallback:refused-backoff", "fallback:refused-service"};
    private static final ThreadLocal<String[]> SP204D_WORD = ThreadLocal.withInitial(() -> new String[1]);

    /** SP-204d: the word of the last sp204dProbe on this thread that gave no head (null if none); cleared on read. */
    static String sp204dTakeWord() {
        String[] w = SP204D_WORD.get();
        String s = w[0];
        w[0] = null;
        return s;
    }

    /** SP-204d: the probe of a job's reference path, wrapped so it records dead links (and walks, with walk). */
    static Probe sp204dWrap(java.util.Set<String> dead, boolean walk, Probe probe) {
        return url -> sp204dProbe(url, dead, walk, probe);
    }
    /** SP-204d: why the last {@link #probeHttpHead} on this thread gave no head (set before it returns null). */
    static final ThreadLocal<int[]> SP204D_FAIL = ThreadLocal.withInitial(() -> new int[1]);

    /** SP-204d: dead is an answer of the link itself (a 4xx); a refusal is the gate's or the service's (429); a cut is neither. */
    static int sp204dKind(Throwable t) {
        if (!(t instanceof app.tikkamasalla.stremio.oneahead.demux.DemuxException)) return SP204D_OTHER;
        app.tikkamasalla.stremio.oneahead.demux.DemuxException d = (app.tikkamasalla.stremio.oneahead.demux.DemuxException) t;
        String m = d.getMessage();
        // Only the gate's own refusals sent no request and may keep the row; a 429/503/509 is the service's answer
        // to a charged request and uses the row up as on the main line (review rows2 B2).
        if (d.kind == app.tikkamasalla.stremio.oneahead.demux.DemuxException.Kind.RATE_LIMITED)
            return m == null || !m.contains("debrid gate") ? SP204D_SERVICE
                    : m.contains("budget exhausted") ? SP204D_REFUSAL : SP204D_BACKOFF;
        if (d.kind == app.tikkamasalla.stremio.oneahead.demux.DemuxException.Kind.LINK_EXPIRED) return SP204D_DEAD;
        return m != null && m.contains("Timeout") ? SP204D_TIMED_OUT : SP204D_OTHER;
    }

    /**
     * SP-204d: one link probe of a job. A link that answered dead is remembered in {@code dead} (every reference path
     * records). With {@code walk} (the SP-87 replacement search only) a remembered link is not asked again, and the
     * answer says why there is no head: {@link #SP204D_KNOWN_DEAD}, {@link #SP204D_REFUSED} (gate budget, backoff or a
     * 429: the walk ends there) or {@link #SP204D_TIMEOUT}. Without {@code walk} the answer is exactly the probe's.
     */
    static long[] sp204dProbe(String url, java.util.Set<String> dead, boolean walk, Probe probe) {
        String[] w = SP204D_WORD.get();
        if (walk && url != null && dead != null && dead.contains(url)) { w[0] = "fallback:known-dead"; return SP204D_KNOWN_DEAD; }
        SP204D_FAIL.get()[0] = SP204D_OTHER;
        long[] id = probe.head(url);
        w[0] = null;
        if (id != null) return id;
        int k = SP204D_FAIL.get()[0];
        w[0] = SP204D_WORDS[k];
        if (k == SP204D_DEAD && url != null && dead != null) dead.add(url);
        if (!walk) return null;
        // Only the gate's BUDGET refusal sets the row aside; a backoff (after the service said rate limited) uses it up
        // as the main line does, logged refused-backoff: never more requests than main (ruling 12-11).
        return k == SP204D_REFUSAL ? SP204D_REFUSED : k == SP204D_TIMED_OUT ? SP204D_TIMEOUT : null;
    }

    /** Builds the step of a row that was probed. */
    public interface Build { Step step(String[] row, long[] id, boolean gated); }

    /**
     * The rows of one choice in order, each resolved (link probed) only when it is asked for; the last may be today's
     * pick, which is never gated and never held to the floor. A link that cannot be probed, or whose probed size is
     * under {@code floorBytes}, is skipped with a log line (the pick line already said the row was chosen).
     * The duration is recovered from the floor (the exact inverse of
     * {@link OneAheadGate#smallRefFloor}) so callers that only know the floor keep the old behaviour.
     */
    public static Next resolve(final Pick pick, final String episodeId, final long floorBytes, final Probe probe,
                               final Build build, final java.util.function.Consumer<String> log) {
        return resolve(pick, episodeId, floorBytes,
                floorBytes > 0 ? floorBytes * 3600.0 / OneAheadGate.SMALL_REF_MIN_BYTES_PER_HOUR : 0,
                probe, build, log);
    }

    /**
     * Same resolution with the episode runtime known: after the head probe the copy's real MB
     * per minute is judged (SP-41e). A copy more than 3x heavier than the lightest live copy
     * found is skipped; an absolutely heavy copy (over {@link #SP41E_ABS_MB_PER_MIN}) is held
     * and returned only at chain exhaustion, so a lighter later copy wins. Today's pick is
     * exempt (it is the last resort) but still loses to a lighter held copy.
     */
    public static Next resolve(final Pick pick, final String episodeId, final long floorBytes, final double durationSec,
                               final Probe probe, final Build build, final java.util.function.Consumer<String> log) {
        return resolve(pick, episodeId, floorBytes, durationSec, probe, build, log, null);
    }

    /** SP-41p: same resolution with an optional per-run cancel check so closed/timed-out runs stop probing at once. */
    public static Next resolve(final Pick pick, final String episodeId, final long floorBytes, final double durationSec,
                               final Probe probe, final Build build, final java.util.function.Consumer<String> log,
                               final java.util.function.BooleanSupplier cancelled) {
        final List<String[]> chain = new ArrayList<>();
        if (pick.row == null) return () -> null;
        chain.add(pick.row);
        chain.addAll(pick.alts);
        final int[] at = {0};
        final double[] lightest = {Double.NaN};
        final Step[] held = {null};
        final double[] heldRate = {0};
        final long[] firstHoldNs = {-1L};
        // SP-204d: rows the gate refused (no request sent), offered again first on the next call, with their own today flag
        final List<String[]> deferred = new ArrayList<>();
        final List<Boolean> deferredToday = new ArrayList<>();
        return () -> {
            int again = deferred.size();
            while (again > 0 || at[0] < chain.size()) {
                if (cancelled != null && cancelled.getAsBoolean()) return null;
                // SP-41e CFX B3(a): the 5 s lighter-copy wait caps the whole chain, not only
                // heavy rows — a dead/below-floor/skip-heavy row must not probe past the cap.
                if (held[0] != null && firstHoldNs[0] >= 0
                        && System.nanoTime() - firstHoldNs[0] >= SP41E_LIGHTER_WAIT_MS * 1_000_000L) {
                    log.accept(sp41eCopyLine(episodeId, heldRate[0], "use"));
                    Step h = held[0];
                    held[0] = null;
                    firstHoldNs[0] = -1L;
                    return h;
                }
                String[] row;
                boolean today;
                if (again > 0) {
                    again--;
                    row = deferred.remove(0);
                    today = deferredToday.remove(0);
                } else {
                    row = chain.get(at[0]++);
                    today = pick.defaultLast && at[0] == chain.size();
                }
                long[] id = probe.head(row[0]);
                String why204 = sp204dTakeWord(); // SP-204d: refused / timeout / link-error are not no-link
                if (cancelled != null && cancelled.getAsBoolean()) return null;
                // SP-204d: a gate refusal says nothing about the copy: the row is set aside for a later call and the walk
                // goes on, so a cached copy behind it is still read (review rows2 B1; before, it was logged no-link).
                if (id == SP204D_REFUSED) {
                    deferred.add(row);
                    deferredToday.add(today);
                    log.accept(pickLine(episodeId, pick.rows, sizeOf(row), why204 != null ? why204 : "fallback:refused-budget"));
                    continue;
                }
                if (id == SP204D_KNOWN_DEAD || id == SP204D_TIMEOUT) {
                    log.accept(pickLine(episodeId, pick.rows, sizeOf(row),
                            id == SP204D_TIMEOUT ? "fallback:timeout" : "fallback:known-dead"));
                    continue;
                }
                if (id == null) { log.accept(pickLine(episodeId, pick.rows, sizeOf(row), why204 != null ? why204 : "fallback:no-link")); continue; }
                if (!today && id[0] < floorBytes) { log.accept(pickLine(episodeId, pick.rows, id[0], "fallback:below-floor")); continue; }
                // SP-173: today's pick is exempt from the floor, not from sense: 3 MB (or 0) is no 44 minute episode
                if (today && sp173Junk(id[0], floorBytes)) { log.accept(pickLine(episodeId, pick.rows, id[0], "fallback:junk-size")); continue; }
                double rate = realMbPerMin(id[0], durationSec);
                if (!today && skipHeavy(rate, lightest[0])) {
                    log.accept(sp41eCopyLine(episodeId, rate, "skip-heavy"));
                    continue;
                }
                if (!today && waitLighter(rate)) {
                    long nowNs = System.nanoTime();
                    if (firstHoldNs[0] < 0) firstHoldNs[0] = nowNs;
                    if (nowNs - firstHoldNs[0] < SP41E_LIGHTER_WAIT_MS * 1_000_000L) {
                        if (held[0] == null || rate < heldRate[0]) {
                            held[0] = build.step(row, id, true);
                            heldRate[0] = rate;
                        }
                        if (rate > 0 && (Double.isNaN(lightest[0]) || rate < lightest[0])) lightest[0] = rate;
                        log.accept(sp41eCopyLine(episodeId, rate, "wait-lighter"));
                        continue;
                    }
                    // SP-41e2 (SP-41f): the extra wait for a lighter copy stays inside the
                    // probe window: use the lightest heavy in hand, not a later row.
                    if (held[0] != null && !(rate > 0 && rate <= heldRate[0])) {
                        log.accept(sp41eCopyLine(episodeId, heldRate[0], "use"));
                        Step h = held[0];
                        held[0] = null;
                        return h;
                    }
                    if (rate > 0 && (Double.isNaN(lightest[0]) || rate < lightest[0])) lightest[0] = rate;
                    log.accept(sp41eCopyLine(episodeId, rate, "use"));
                    return build.step(row, id, true);
                }
                if (rate > 0 && (Double.isNaN(lightest[0]) || rate < lightest[0])) lightest[0] = rate;
                if (today && held[0] != null) {
                    Step now = build.step(row, id, false);
                    if (now != null && (Double.isNaN(rate) || rate <= heldRate[0])) {
                        log.accept(sp41eCopyLine(episodeId, rate, "use"));
                        held[0] = null;
                        return now;
                    }
                    log.accept(sp41eCopyLine(episodeId, heldRate[0], "use"));
                    Step h = held[0];
                    // SP-41e CFX B3(b): a heavier today must survive as the ungated fallback —
                    // keep it for the next call instead of dropping the reference.
                    held[0] = now;
                    heldRate[0] = rate;
                    firstHoldNs[0] = -1L;
                    return h;
                }
                log.accept(sp41eCopyLine(episodeId, rate, "use"));
                return build.step(row, id, !today);
            }
            if (held[0] != null) {
                log.accept(sp41eCopyLine(episodeId, heldRate[0], "use"));
                Step h = held[0];
                held[0] = null;
                return h;
            }
            return null;
        };
    }

    /** What the runner holds for one reference episode whose first release is a small copy. */
    public static final class Entry {
        public final int rows;
        public final Next next;
        /** The release a pass over this episode ended on (null until the first one is refused): a later pass starts there, not at the first copy. */
        // (SP-204 review) volatile: obtain writes it on the runner thread, the head prefetch helpers read it on theirs.
        public volatile Step resolved;
        public Entry(int rows, Next next) { this.rows = rows; this.next = next; }
    }

    /** SP-204: how many further copies a read failure may try when the first copy was today's pick (each is one head read). */
    public static final int SP204_MAX_READ_FALLBACKS = 3;

    /** At most {@code max} further steps of a chain; a null chain gives none. */
    static Next capped(final Next chain, final int max) {
        final int[] used = {0};
        return () -> {
            if (chain == null || used[0] >= max) return null;
            used[0]++;
            return chain.next();
        };
    }

    /**
     * SP-204: what the runner keeps for one emitted reference, so that a copy that fails at the READ can be replaced.
     * A gated first copy: its rows and the remaining chain, as before. Today's pick (not gated) kept nothing, so a
     * copy that passed the link probe and then had no usable audio track lost the whole neighbour (Breaking Bad S4E2
     * on the TV, 12-11: two of three neighbours, with 68 and 70 rows listed). It now keeps the remaining chain too,
     * at most {@link #SP204_MAX_READ_FALLBACKS} further copies, and starts resolved on its own step: the first read
     * is exactly as before (no duration gate), only a retryable read failure moves on, and every further copy is a
     * gated one. Null when there is no step or no chain object; a chain that is already used up still gives an entry
     * (its next() answers null, which obtain reads as "no further copy").
     */
    static Entry entryOf(LiveEpisode le) {
        if (le == null || le.step == null) return null;
        if (le.step.gated) return new Entry(le.rows, le.fallbackNext);
        if (le.fallbackNext == null) return null;
        Entry e = new Entry(le.rows, capped(le.fallbackNext, SP204_MAX_READ_FALLBACKS));
        e.resolved = le.step;
        return e;
    }

    // ---- SP-41c: parallel live-copy picker -------------------------------------
    // Dead copies cluster per episode, so the up-to-6 first-byte slots spread ACROSS 2-3 reference
    // episodes; at most 2 rich (header/track) reads run at once. Guards unchanged (picks are
    // pre-filtered); only ranking changes: playing stream's source, then session-live, then smallest.

    public static final int SP41C_MAX_FIRST_BYTE_SLOTS = 6; // first-byte probes at once across episodes
    public static final int SP41C_MAX_EPISODES = 3; // reference episodes probed at once
    public static final int SP41C_MAX_RICH_AT_ONCE = 2; // rich (header/track) reads at once
    public static final long SP41C_PROBE_CAP_MS = 10_000L; // one window: live first byte seen at 1.5-7.9 s

    /** Urls whose first byte arrived for other episodes this session (advisory rank hint). */
    private static final java.util.Set<String> SESSION_LIVE =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());

    public static void noteSessionLive(String url) { // session answer (rank hint only, never admits a refused row)
        if (url != null && !url.isEmpty()) SESSION_LIVE.add(url);
    }
    public static void clearSessionLive() { SESSION_LIVE.clear(); } // tests

    /** Same addon/source as the playing stream: same release group, else same disc-vs-streaming family (shared OneAheadProxy rule). Pure. */
    static boolean sameSource(String rowName, OneAheadGate.RefWant want) {
        if (rowName == null || want == null) return false;
        String g = OneAheadGate.releaseGroup(rowName);
        if (!g.isEmpty() && !want.group.isEmpty() && g.equalsIgnoreCase(want.group)) return true;
        try {
            int f = OneAheadProxy.sourceFamily(rowName);
            int t = OneAheadProxy.sourceFamily(want.targetName);
            return f != OneAheadProxy.SRC_NONE && f == t;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Chain (row + alts) in probe order: same-source, then session-live, then smallest (stable). Null live reads the session cache. */
    public static List<String[]> rankChain(Pick pick, OneAheadGate.RefWant want, java.util.Set<String> live) {
        List<String[]> chain = new ArrayList<>();
        if (pick == null || pick.row == null) return chain;
        chain.add(pick.row);
        if (pick.alts != null) for (String[] r : pick.alts) if (r != null) chain.add(r);
        final java.util.Map<String[], int[]> key = new java.util.IdentityHashMap<>();
        for (String[] r : chain) {
            String u = r.length > 0 && r[0] != null ? r[0] : "";
            key.put(r, new int[]{sameSource(r.length > 1 && r[1] != null ? r[1] : "", want) ? 0 : 1,
                    live != null ? (live.contains(u) ? 0 : 1) : (SESSION_LIVE.contains(u) ? 0 : 1)});
        }
        chain.sort((x, y) -> {
            int[] a = key.get(x), b = key.get(y);
            if (a[0] != b[0]) return a[0] - b[0];
            if (a[1] != b[1]) return a[1] - b[1];
            return OneAheadGate.compareCopySize(sizeOf(x), x.length > 1 ? x[1] : "", sizeOf(y), y.length > 1 ? y[1] : "");
        });
        return chain;
    }

    /** One candidate reference episode: its filtered pick, floor and ranking want. */
    public static final class EpisodePick {
        public final String episodeId; public final Pick pick; public final long floorBytes; public final OneAheadGate.RefWant want;
        public EpisodePick(String episodeId, Pick pick, long floorBytes, OneAheadGate.RefWant want) {
            this.episodeId = episodeId == null ? "" : episodeId;
            this.pick = pick; this.floorBytes = floorBytes; this.want = want;
        }
    }

    /** Header/track validation of a live first byte: null when unreadable or refused. */
    public static final class RichId {
        public final long size, hash; public final boolean unsupported;
        public RichId(long size, long hash, boolean unsupported) { this.size = size; this.hash = hash; this.unsupported = unsupported; }
        public static RichId ok(long size, long hash) { return new RichId(size, hash, false); }
    }

    /** Header/track read of one url. */
    public interface RichProbe { RichId rich(String url); }

    /** One episode's validated live copy. */
    public static final class LiveRef {
        public final String episodeId; public final Step step; public final int tried; public final long firstLiveMs;
        LiveRef(String episodeId, Step step, int tried, long firstLiveMs) {
            this.episodeId = episodeId; this.step = step; this.tried = tried; this.firstLiveMs = firstLiveMs;
        }
    }

    /** The per-reference log line (no URL, no file name). */
    public static String sp41cLine(String episodeId, int tried, long firstLiveMs, long chosenBytes) {
        return "sp41c ref ep=" + episodeId + " tried=" + tried + " first_live_ms=" + firstLiveMs
                + " chosen_mb=" + (chosenBytes > 0 ? chosenBytes / 1_000_000L : 0);
    }

    private static final class Sp41cDone {
        final boolean head; final int ep; final String[] row; final long[] id; final RichId rich; final long ms; final boolean today;
        Sp41cDone(boolean h, int e, String[] r, long[] id, RichId q, long ms, boolean t) {
            head = h; ep = e; row = r; this.id = id; rich = q; this.ms = ms; today = t;
        }
    }

    /** SP-174: kill switch (tests). Declared here, away from the resolver, so it merges beside SP-173. */
    static volatile boolean SP174_ENABLED = true;

    /** First row in guard-passing order from the same release family as the playing file
     * (same release group, else same disc-vs-streaming family), or null when the playing row is
     * unknown or no guard-passing row matches. Pure; the caller keeps every other rule. */
    static String[] sameFamilyPick(List<String[]> ok, OneAheadGate.RefWant want) {
        if (ok == null || want == null || want.targetName == null || want.targetName.isEmpty()) return null;
        boolean wantAlt = sharedAltCut(want.targetName);
        // Exact release group first (when known), then the disc-vs-streaming family fallback.
        // Both passes skip alternate-cut mismatches (story-cut risk) and >40 MB/min rows.
        if (want.group != null && !want.group.isEmpty()) {
            for (String[] r : ok) {
                if (r == null || r.length < 2) continue;
                String name = r[1] == null ? "" : r[1];
                if (sharedAltCut(name) != wantAlt) continue;
                if (want.durationSec > 0 && exceedsCeiling(sizeOf(r), want.durationSec)) continue;
                String g = OneAheadGate.releaseGroup(name);
                if (!g.isEmpty() && g.equalsIgnoreCase(want.group)) return r;
            }
        }
        for (String[] r : ok) {
            if (r == null || r.length < 2) continue;
            String name = r[1] == null ? "" : r[1];
            if (sharedAltCut(name) != wantAlt) continue;
            if (want.durationSec > 0 && exceedsCeiling(sizeOf(r), want.durationSec)) continue;
            if (sameSource(name, want)) return r;
        }
        return null;
    }

    // ---- SP-45: one more reference when a reference shares nothing ---------------------------
    // A reference with no intro in common with the target (zero shared stretch: no candidate at
    // all against the target) does not use up a slot: plan one more reference episode, within
    // the existing MAX_REFS and the existing TorBox budget. The premiere stays in the set
    // (add-only; the pilot sorts last anyway, so it is never preferred as the extra).

    /** At most this many extra episodes are planned per job. */
    static final int SP45_MAX_EXTRA = 2;

    /** True when one more episode may be planned: a slot is free, the per-job cap is not hit,
     * and the TorBox gate is not backed off (the extra resolve goes through DebridLinkGate). Pure. */
    static boolean extraRefAllowed(int refsNow, int extrasUsed, boolean gateOk) {
        return gateOk && extrasUsed < SP45_MAX_EXTRA && refsNow < OneAheadPlanner.MAX_REFS;
    }

    /**
     * The episode to add for dead references: the nearest unused episode of the same season
     * (nearest-first with the pilot last, the same order references probe in), or null when no
     * dead reference funds it, the per-job cap is hit, the set is already full, or nothing
     * unused is left. Never removes: E1 and every reference in hand stay. Pure.
     *
     * @param seasonIds  season episode ids in order, or null/empty (the Runner path): then the
     *                 nearest numbered gap among the target and the episodes in hand is proposed.
     */
    static String planExtraRef(List<String> seasonIds, String targetId,
                               List<String> refEpisodeIds, java.util.Set<String> deadEpisodeIds,
                               int extrasUsed) {
        if (deadEpisodeIds == null || deadEpisodeIds.isEmpty()) return null;
        if (extrasUsed >= SP45_MAX_EXTRA) return null;
        int have = refEpisodeIds == null ? 0 : refEpisodeIds.size();
        if (have + 1 > OneAheadPlanner.MAX_REFS) return null;
        java.util.Set<String> inHand = new java.util.HashSet<>();
        if (refEpisodeIds != null) for (String e : refEpisodeIds) if (e != null) inHand.add(e);
        if (targetId != null) inHand.add(targetId);
        List<String> cand = new ArrayList<>();
        int[] tt = Detector.epOrder(targetId);
        boolean numbered = OneAheadPlanner.isNumberedTarget(tt);
        if (seasonIds != null && !seasonIds.isEmpty()) {
            for (String e : seasonIds) {
                if (e == null || inHand.contains(e)) continue;
                if (numbered) {
                    int[] ee = Detector.epOrder(e);
                    if (!OneAheadPlanner.isNumberedTarget(ee) || ee.length != tt.length) continue;
                    boolean same = true;
                    for (int i = 0; i < tt.length - 1; i++) if (tt[i] != ee[i]) { same = false; break; }
                    if (!same) continue;
                }
                cand.add(e);
            }
        } else if (numbered && targetId != null) {
            // No season list: nearest numbered gap around the target (later wins ties, as in
            // epDistance). Bounded: past MAX_REFS gaps there is no season left worth guessing.
            java.util.Set<Integer> used = new java.util.HashSet<>();
            used.add(tt[tt.length - 1]);
            if (refEpisodeIds != null) for (String e : refEpisodeIds) {
                int[] ee = Detector.epOrder(e);
                if (OneAheadPlanner.isNumberedTarget(ee) && ee.length == tt.length) {
                    boolean same = true;
                    for (int i = 0; i < tt.length - 1; i++) if (tt[i] != ee[i]) { same = false; break; }
                    if (same) used.add(ee[ee.length - 1]);
                }
            }
            int t = tt[tt.length - 1];
            for (int d = 1; d <= OneAheadPlanner.MAX_REFS * 2; d++) {
                boolean up = !used.contains(t + d), down = t - d > 0 && !used.contains(t - d);
                if (up) { cand.add(renumber(targetId, t + d)); break; }
                if (down) { cand.add(renumber(targetId, t - d)); break; }
            }
        }
        if (cand.isEmpty()) return null;
        if (cand.size() > 1) {
            final java.util.Comparator<String> cmp = epDistance(targetId);
            cand.sort(cmp);
        }
        String pick = cand.get(0);
        return pick == null || pick.isEmpty() || inHand.contains(pick) ? null : pick;
    }

    /** The target id with its trailing episode number replaced (gap fallback only); "" when unshaped. */
    private static String renumber(String targetId, int episode) {
        if (targetId == null) return "";
        int cut = targetId.lastIndexOf(':');
        if (cut < 0) return "";
        try {
            Integer.parseInt(targetId.substring(cut + 1).trim());
        } catch (RuntimeException bad) {
            return "";
        }
        return targetId.substring(0, cut + 1) + episode;
    }

    /** Episode number for the log (an index, never a URL, id or show name); the raw token when unnumbered. */
    static String sp45EpNum(String episodeId) {
        try {
            int[] e = Detector.epOrder(episodeId);
            if (OneAheadPlanner.isNumberedTarget(e)) return String.valueOf(e[e.length - 1]);
        } catch (Throwable ignored) { /* fall through to the raw token */ }
        if (episodeId == null) return "-";
        int cut = episodeId.lastIndexOf(':');
        return cut >= 0 && cut + 1 < episodeId.length() ? episodeId.substring(cut + 1) : episodeId;
    }

    /** The per-extra log line (no URL, id or show name): "sp45 extra-ref ep=<n> why=no-shared-stretch refs_now=<n>". */
    static String sp45ExtraRefLine(String episodeId, int refsNow) {
        return "sp45 extra-ref ep=" + sp45EpNum(episodeId) + " why=no-shared-stretch refs_now=" + refsNow;
    }

    // ---- SP-69a: replacement full-episode refs when drops leave fewer than 2 usable ----
    // Clips (SP-66), truncated files (SP-62) or dead links can empty the set while the
    // search is still open. The SP-45 pattern (nearest unused same-season episode, the
    // earliest never skipped, at most 2 extras, TorBox-gated, add-only) is reused: the
    // only difference is what funds the extra (dropped refs, not dead refs) and that a
    // heavy copy the size rule refused is allowed as a replacement (240 s head only).
    /** At most this many replacement episodes are planned per job (same cap as SP-45). */
    static final int SP69A_MAX_EXTRA = 2;
    /** Bounded head window (s) for a heavy replacement: never a full-file read. */
    static final double SP69A_HEAD_SEC = 240.0;

    /** True when another reference is needed: fewer than 2 usable while the search runs. Pure. */
    static boolean sp69aNeedReplace(int usableNow) {
        return usableNow < OneAheadPlanner.MIN_REFS;
    }

    /** True when one more replacement may be planned: a slot is free, the per-job cap is
     * not hit, and the TorBox gate is not backed off. Pure. */
    static boolean sp69aExtraAllowed(int usableNow, int extrasUsed, boolean gateOk) {
        return gateOk && extrasUsed < SP69A_MAX_EXTRA && usableNow < OneAheadPlanner.MIN_REFS
                && usableNow < OneAheadPlanner.MAX_REFS;
    }

    /** Canonical drop reason for the log: clips first, then truncated, then dead links. Pure. */
    static String sp69aDropReason(int clipDrops, int truncDrops, int deadDrops) {
        if (clipDrops > 0) return "clip";
        if (truncDrops > 0) return "truncated";
        return "dead";
    }

    /** True when this copy is heavy under the 40 MB/min ceiling (allowed only as a bounded replacement). Pure. */
    static boolean sp69aIsHeavy(long sizeBytes, double durSec) {
        return exceedsCeiling(sizeBytes, durSec);
    }

    /** Bounded head window (s) for a heavy replacement: 240 s, capped at the file length. Pure. */
    static double sp69aHeadSec(double durSec) {
        if (!(durSec > 0) || !Double.isFinite(durSec)) return SP69A_HEAD_SEC;
        return Math.min(SP69A_HEAD_SEC, durSec);
    }

    /** The episode to add for dropped references: same choice as SP-45 (nearest unused
     * same-season episode, pilot-last, add-only). Reuses the dead-ref pattern with the
     * dropped ids funding the extra. Pure. */
    static String sp69aPlanReplace(List<String> seasonIds, String targetId,
                                   List<String> refEpisodeIds, java.util.Set<String> droppedIds,
                                   int extrasUsed) {
        List<String> ids = refEpisodeIds;
        if (seasonIds != null && !seasonIds.isEmpty()) {
            java.util.Set<String> skip = new java.util.HashSet<>();
            if (refEpisodeIds != null) skip.addAll(refEpisodeIds);
            if (targetId != null) skip.add(targetId);
            for (String e : seasonIds) {
                if (e != null && !skip.contains(e)
                        && app.tikkamasalla.stremio.oneahead.OneAheadGate.candidateFinale(e, seasonIds)) {
                    skip.add(e);
                }
            }
            ids = new java.util.ArrayList<>(skip);
        }
        return planExtraRef(seasonIds, targetId, ids, droppedIds, extrasUsed);
    }

    /** The per-replacement log line (no URL, id or name). Pure. */
    static String sp69aReplaceLine(int dropped, String reason, String pickedEpisodeId,
                                   long sizeBytes, boolean heavy) {
        String r = "clip".equals(reason) || "truncated".equals(reason) || "dead".equals(reason) ? reason : "dead";
        long mb = sizeBytes > 0 ? sizeBytes / 1_000_000L : 0;
        return "sp69a replace dropped=" + Math.max(0, dropped) + " reason=" + r
                + " picked=" + sp45EpNum(pickedEpisodeId)
                + " size_mb=" + mb + " heavy=" + (heavy ? "yes" : "no");
    }

    // ---- SP-87 slice 1: another release family's copy of the same neighbour episode ----
    // When every neighbour in hand shares nothing with the playing episode, the copies are the
    // likely cause and not the episodes: a release family that holds another cut, or runs at
    // another speed, does so on every episode of the season (White Lotus and Doctor Who in TV
    // round ZH). The neighbour keeps its place and its one vote; only the copy changes.
    /** At most this many replacement copies are read per job. */
    static final int SP87_MAX_REPLACE = 2;
    /** SP-287: two dead neighbours (no candidate with target) suffice to replace them early without waiting for every remaining neighbour. */
    static final int SP87_EARLY_DEAD_MIN = 2;

    /** True when replacement copies may be read: at least one neighbour is in hand, either every
     * one of them is dead or at least {@link #SP87_EARLY_DEAD_MIN} (SP-287) are dead (compare
     * recorded with no candidate at all), the per-job cap is not hit and the TorBox gate is not
     * backed off. Pure. */
    static boolean sp87ShouldReplace(int refsInHand, int deadRefs, int used, boolean gateOk) {
        return gateOk && refsInHand >= 1
                && (deadRefs >= refsInHand || deadRefs >= SP87_EARLY_DEAD_MIN)
                && used < SP87_MAX_REPLACE;
    }

    /** Family of a copy for the "another family" test: its release group, else its disc-or-streaming
     * source (the {@link #sameSource} pair), else "" (unknown). Lower case, never logged. Pure. */
    static String sp87FamilyKey(String rowName) {
        if (rowName == null || rowName.isEmpty()) return "";
        try {
            String g = OneAheadGate.releaseGroup(rowName);
            if (g != null && !g.isEmpty()) return "g:" + g.toLowerCase(java.util.Locale.ROOT);
            int f = OneAheadProxy.sourceFamily(rowName);
            if (f != OneAheadProxy.SRC_NONE) return "s:" + f;
        } catch (Throwable ignored) {
            // Unknown.
        }
        return "";
    }

    /** The rows ({url, fileName, cached, size}) of another family than the dead copy, in their order.
     * The dead row itself never returns. A row of unknown family is kept only when the dead copy's
     * family is known (it then cannot be shown to be the same one). Pure. */
    static List<String[]> sp87OtherFamilyRows(List<String[]> rows, String[] deadRow) {
        List<String[]> out = new ArrayList<>();
        if (rows == null || deadRow == null) return out;
        String dead = sp87FamilyKey(deadRow.length > 1 ? deadRow[1] : "");
        for (String[] r : rows) {
            if (r == null || r.length < 2 || sameUrl(r, deadRow)) continue;
            String k = sp87FamilyKey(r[1]);
            if (dead.isEmpty() ? k.isEmpty() : k.equals(dead)) continue;
            out.add(r);
        }
        return out;
    }

    /** The per-replacement log line (no URL, id or name):
     * "sp87 repick ep=<n> from_mb=<n> to_mb=<n> why=<word>"; to_mb=0 when nothing was read. Pure. */
    static String sp87RepickLine(String episodeId, long fromBytes, long toBytes, String why) {
        return "sp87 repick ep=" + sp45EpNum(episodeId)
                + " from_mb=" + (fromBytes > 0 ? fromBytes / 1_000_000L : 0)
                + " to_mb=" + (toBytes > 0 ? toBytes / 1_000_000L : 0)
                + " why=" + (why == null || why.isEmpty() ? "other-family" : why);
    }

    /** The row ({url, fileName, cached, size}) of the copy that was read, found among rows in
     * hand by its url hash, or null (no rows, hash not known, not among them). Pure. */
    static String[] sp87DeadRow(List<String[]> rows, long deadUrlHash) {
        if (rows == null || deadUrlHash == 0L) return null;
        for (String[] row : rows) {
            if (row != null && row.length > 0 && row[0] != null
                    && OneAheadStores.urlHash(row[0]) == deadUrlHash) return row;
        }
        return null;
    }

    /** True when the copy that was read carries the playing file's own release group (both
     * known). No copy is nearer to the playing file, so when it shares nothing the copies are
     * not the cause: it is never replaced. Not known is false. Pure. */
    static boolean sp87OwnGroup(String[] deadRow, String playingGroup) {
        if (deadRow == null || deadRow.length < 2 || deadRow[1] == null
                || playingGroup == null || playingGroup.isEmpty()) return false;
        try {
            return OneAheadGate.sameFamily(deadRow[1], playingGroup);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The line once a replacement copy was compared with the playing episode (no URL, id or
     * name): "sp87 after ep=<n> shared=yes|no|unknown". yes: the copies were the cause, a second
     * neighbour may be replaced; no: the original copy went back and nothing more is replaced. Pure. */
    static String sp87AfterLine(String episodeId, int shared) {
        return "sp87 after ep=" + sp45EpNum(episodeId)
                + " shared=" + (shared == 1 ? "yes" : shared == 0 ? "no" : "unknown");
    }

    /** First live copy per episode (null live reads the session cache; null rich skips validation).
     * Slots spread 6/3/2 rows over 1/2/3 episodes, never 6-on-1; all cancel at MIN_REFS. Today's tail is never
     * gated/floored; dead/below-floor rows keep resolve()'s fallback words; empty map is clean NO_REFS input. */
    public static java.util.Map<String, LiveRef> resolveLive(
            java.util.List<EpisodePick> episodes, final Probe firstByte, final RichProbe rich,
            final Build build, java.util.Set<String> live, final java.util.function.Consumer<String> log) {
        return resolveLive(episodes, null, firstByte, rich, build, live, log);
    }

    /**
     * Same parallel pick with the target episode known: reference episodes probe nearest-first
     * with episode 1 (the pilot) last, and real-size judgement applies per arrival (SP-41e): a
     * copy more than 3x heavier than the lightest live copy seen for its episode is skipped, and
     * an absolutely heavy copy is held while lighter rows are still in flight (settled at the cap
     * or when nothing lighter can answer, so it never ends the probing).
     */
    public static java.util.Map<String, LiveRef> resolveLive(
            java.util.List<EpisodePick> episodes, String targetId, final Probe firstByte, final RichProbe rich,
            final Build build, java.util.Set<String> live, final java.util.function.Consumer<String> log) {
        java.util.Map<String, LiveRef> out = new java.util.LinkedHashMap<>();
        if (episodes == null || episodes.isEmpty() || firstByte == null || build == null) return out;
        final List<EpisodePick> kept = new ArrayList<>();
        for (EpisodePick e : episodes) {
            if (e == null || e.pick == null || e.pick.row == null) continue;
            kept.add(e);
        }
        if (kept.isEmpty()) return out;
        // Nearest-first with the pilot last decides which episodes take the slots: the pilot
        // is the first to lose a slot when more episodes arrive than the cap probes at once.
        final List<EpisodePick> ordered = orderRefEpisodes(kept, targetId);
        final List<EpisodePick> eps = ordered.size() > SP41C_MAX_EPISODES
                ? new ArrayList<>(ordered.subList(0, SP41C_MAX_EPISODES)) : ordered;
        final int n = eps.size(), perEp = n <= 1 ? SP41C_MAX_FIRST_BYTE_SLOTS : (n == 2 ? 3 : 2);
        final long t0ns = System.nanoTime();
        final java.util.function.Consumer<String> say = log == null ? m -> { } : log;
        final List<List<String[]>> rows = new ArrayList<>(n);
        final List<String[]> tails = new ArrayList<>(n);
        for (EpisodePick e : eps) {
            List<String[]> chain = new ArrayList<>();
            chain.add(e.pick.row);
            if (e.pick.alts != null) for (String[] r : e.pick.alts) if (r != null) chain.add(r);
            tails.add(chain.get(chain.size() - 1));
            List<String[]> ranked = rankChain(e.pick, e.want, live);
            rows.add(ranked.size() > perEp ? new ArrayList<>(ranked.subList(0, perEp)) : ranked);
        }
        java.util.concurrent.ExecutorService headPool = sp41cPool(SP41C_MAX_FIRST_BYTE_SLOTS, "sp41c-first-byte");
        java.util.concurrent.ExecutorService richPool = sp41cPool(SP41C_MAX_RICH_AT_ONCE, "sp41c-rich");
        final java.util.concurrent.LinkedBlockingQueue<Object> done = new java.util.concurrent.LinkedBlockingQueue<>();
        final List<List<java.util.concurrent.Future<?>>> flights = new ArrayList<>(n);
        for (int i = 0; i < n; i++) flights.add(new ArrayList<java.util.concurrent.Future<?>>());
        final int[] started = new int[n];
        final int[] epLive = new int[n]; // SP-41e CFX B2: explicit in-flight per episode (no Future.isDone race)
        final long[] firstLive = {-1L, -1L, -1L}; // n <= SP41C_MAX_EPISODES = 3
        final boolean[] settled = new boolean[n];
        final String[][] heldRow = new String[n][]; // absolutely heavy head waiting for a lighter row
        final long[][] heldId = new long[n][];
        final boolean[] heldToday = new boolean[n];
        final Step[] heldStep = new Step[n]; // validated rich step waiting for a lighter row
        final double[] heldRate = new double[n];
        final long[] heldSinceMs = new long[n]; // window age of the first hold per episode (-1 = none)
        java.util.Arrays.fill(heldSinceMs, -1L);
        final double[] epLight = {Double.NaN, Double.NaN, Double.NaN}; // lightest live rate seen per episode
        try {
            for (int i = 0; i < n; i++) {
                final int ep = i;
                final EpisodePick eq = eps.get(i);
                final String[] tail = tails.get(i);
                for (String[] r : rows.get(i)) {
                    final boolean today = eq.pick.defaultLast && sameUrl(r, tail);
                    epLive[ep]++;
                    java.util.concurrent.Future<?> f = headPool.submit(() -> {
                        long[] id = null;
                        try { id = firstByte.head(r[0]); } catch (Throwable ignored) { }
                        if (Thread.currentThread().isInterrupted()) return;
                        done.offer(new Sp41cDone(true, ep, r, id, null, (System.nanoTime() - t0ns) / 1_000_000L, today));
                    });
                    flights.get(ep).add(f);
                    started[ep]++;
                }
            }
            final long deadlineNs = t0ns + SP41C_PROBE_CAP_MS * 1_000_000L;
            while (true) {
                if (out.size() >= OneAheadPlanner.MIN_REFS) break;
                long leftMs = (deadlineNs - System.nanoTime()) / 1_000_000L;
                Object d;
                try { d = done.poll(Math.max(0L, Math.min(leftMs, 100L)), java.util.concurrent.TimeUnit.MILLISECONDS); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                // SP-41e CFX B1: the lighter-copy expiry sweep runs on every tick, including
                // poll timeouts — a heavy held while others hang must settle at ~5 s, not at cap.
                // SP-41e2 (SP-41f): the extra wait for a lighter copy stays inside the
                // probe window: settle episodes whose hold aged past the cap now, even
                // while their other rows are still in flight.
                long nowMs = (System.nanoTime() - t0ns) / 1_000_000L;
                for (int i = 0; i < n; i++) {
                    if (settled[i] || (heldStep[i] == null && heldRow[i] == null)
                            || heldSinceMs[i] < 0 || nowMs - heldSinceMs[i] < SP41E_LIGHTER_WAIT_MS) continue;
                    sp41eSettleHeld(i, eps, started, firstLive, settled, out, build, flights, rich,
                            heldStep, heldRow, heldId, heldToday, heldRate, say);
                    if (settled[i]) epLive[i] = 0;
                    heldStep[i] = null;
                    heldRow[i] = null;
                    heldSinceMs[i] = -1L;
                }
                if (out.size() >= OneAheadPlanner.MIN_REFS) break;
                if (d == null) {
                    if (leftMs <= 0 || !sp41cInFlight(settled, epLive)) break;
                    continue;
                }
                Sp41cDone x = (Sp41cDone) d;
                // SP-41e CFX B2: the completed task never counts itself as in flight.
                if (x.ep >= 0 && x.ep < n) {
                    epLive[x.ep]--;
                    if (epLive[x.ep] < 0) epLive[x.ep] = 0;
                }
                if (x.head) {
                    if (settled[x.ep]) continue;
                    String word = null;
                    long probed = 0;
                    if (x.id == null) { word = "fallback:no-link"; probed = sizeOf(x.row); }
                    else if (!x.today && x.id[0] < eps.get(x.ep).floorBytes) { word = "fallback:below-floor"; probed = x.id[0]; }
                    else if (x.today && sp173Junk(x.id[0], eps.get(x.ep).floorBytes)) { word = "fallback:junk-size"; probed = x.id[0]; } // SP-173
                    double rate = word == null ? realMbPerMin(x.id[0], epDur(eps.get(x.ep))) : -1;
                    if (word == null && rate > 0
                            && (Double.isNaN(epLight[x.ep]) || rate < epLight[x.ep])) epLight[x.ep] = rate;
                    if (firstLive[x.ep] < 0 && word == null) firstLive[x.ep] = x.ms;
                    if (word != null) {
                        say.accept(pickLine(eps.get(x.ep).episodeId, eps.get(x.ep).pick.rows, probed, word));
                    } else if (!x.today && skipHeavy(rate, epLight[x.ep])) {
                        say.accept(sp41eCopyLine(eps.get(x.ep).episodeId, rate, "skip-heavy"));
                    } else if (waitLighter(rate) && sp41cEpInFlight(settled, epLive, x.ep)
                            && (heldSinceMs[x.ep] < 0 || x.ms - heldSinceMs[x.ep] < SP41E_LIGHTER_WAIT_MS)) {
                        // Absolutely heavy while lighter rows may still answer, inside the
                        // lighter-copy wait (SP-41e2 cap): hold the head, keep waiting (no
                        // rich submit, no cancel); settled at the wait cap or window end.
                        if (heldSinceMs[x.ep] < 0) heldSinceMs[x.ep] = x.ms;
                        if (heldRow[x.ep] == null || rate < heldRate[x.ep]) {
                            heldRow[x.ep] = x.row;
                            heldId[x.ep] = x.id;
                            heldToday[x.ep] = x.today;
                            heldRate[x.ep] = rate;
                            heldStep[x.ep] = null;
                        }
                        say.accept(sp41eCopyLine(eps.get(x.ep).episodeId, rate, "wait-lighter"));
                    } else if (rich == null) {
                        heldRow[x.ep] = null; // a lighter copy arrived: the held heavy is dropped
                        say.accept(sp41eCopyLine(eps.get(x.ep).episodeId, rate, "use"));
                        sp41cSettle(x.ep, x.row, x.id, x.today, eps, started, firstLive, settled, out, build, flights);
                        if (settled[x.ep]) { epLive[x.ep] = 0; flights.get(x.ep).clear(); }
                    } else {
                        // SP-41e CFX B2: count only queued + new rich; cancelled never-started
                        // heads never offer, so they leave the explicit counter.
                        int queued = 0;
                        for (Object o : done) {
                            if (o instanceof Sp41cDone && ((Sp41cDone) o).ep == x.ep) queued++;
                        }
                        sp41cCancel(flights.get(x.ep));
                        flights.get(x.ep).clear();
                        epLive[x.ep] = queued;
                        final int rep = x.ep;
                        final String[] rrow = x.row;
                        final long[] rid = x.id;
                        final boolean rtoday = x.today;
                        epLive[x.ep]++;
                        flights.get(x.ep).add(richPool.submit(() -> {
                            RichId q = null;
                            try { q = rich.rich(rrow[0]); } catch (Throwable ignored) { }
                            if (Thread.currentThread().isInterrupted()) return;
                            done.offer(new Sp41cDone(false, rep, rrow, rid, q,
                                    (System.nanoTime() - t0ns) / 1_000_000L, rtoday));
                        }));
                    }
                } else {
                    if (settled[x.ep]) continue;
                    if (x.rich == null || x.rich.unsupported || x.rich.size <= 0) {
                        say.accept(pickLine(eps.get(x.ep).episodeId, eps.get(x.ep).pick.rows, sizeOf(x.row), "fallback:no-link"));
                    } else {
                        double rRate = realMbPerMin(x.rich.size, epDur(eps.get(x.ep)));
                        if (rRate > 0 && (Double.isNaN(epLight[x.ep]) || rRate < epLight[x.ep])) epLight[x.ep] = rRate;
                        if (!x.today && skipHeavy(rRate, epLight[x.ep])) {
                            say.accept(sp41eCopyLine(eps.get(x.ep).episodeId, rRate, "skip-heavy"));
                        } else if (waitLighter(rRate) && sp41cEpInFlight(settled, epLive, x.ep)
                                && (heldSinceMs[x.ep] < 0 || x.ms - heldSinceMs[x.ep] < SP41E_LIGHTER_WAIT_MS)) {
                            if (heldSinceMs[x.ep] < 0) heldSinceMs[x.ep] = x.ms;
                            if (heldStep[x.ep] == null || rRate < heldRate[x.ep]) {
                                Step h = null;
                                // SP-41e CFX B2: a held small copy stays gated (needs the duration check).
                                try { h = build.step(x.row, new long[]{x.rich.size, x.rich.hash}, !x.today); }
                                catch (Throwable ignored) { }
                                if (h != null) {
                                    heldStep[x.ep] = h;
                                    heldRate[x.ep] = rRate;
                                }
                            }
                            say.accept(sp41eCopyLine(eps.get(x.ep).episodeId, rRate, "wait-lighter"));
                        } else {
                            heldRow[x.ep] = null;
                            heldStep[x.ep] = null;
                            say.accept(sp41eCopyLine(eps.get(x.ep).episodeId, rRate, "use"));
                            sp41cSettle(x.ep, x.row, new long[]{x.rich.size, x.rich.hash}, x.today,
                                    eps, started, firstLive, settled, out, build, flights);
                            if (settled[x.ep]) { epLive[x.ep] = 0; flights.get(x.ep).clear(); }
                        }
                    }
                }
            }
            // A held heavy copy is used only when nothing lighter answered: validated
            // rich steps first, then held heads (validated inline when a rich probe runs).
            // The lighter-copy wait (SP-41e2 cap) settles the same way through the sweep.
            for (int i = 0; i < n; i++) {
                if (settled[i] || out.size() >= SP41C_MAX_EPISODES) continue;
                sp41eSettleHeld(i, eps, started, firstLive, settled, out, build, flights, rich,
                        heldStep, heldRow, heldId, heldToday, heldRate, say);
                if (settled[i]) { epLive[i] = 0; flights.get(i).clear(); }
            }
        } finally {
            for (List<java.util.concurrent.Future<?>> fs : flights) sp41cCancel(fs);
            headPool.shutdownNow();
            richPool.shutdownNow();
        }
        for (int i = 0; i < n; i++) if (started[i] > 0) {
            LiveRef r = out.get(eps.get(i).episodeId);
            say.accept(sp41cLine(eps.get(i).episodeId, started[i], firstLive[i], r == null ? 0 : r.step.sizeBytes));
        }
        return out;
    }

    private static double epDur(EpisodePick e) {
        return e != null && e.want != null ? e.want.durationSec : 0;
    }

    private static boolean sp41cEpInFlight(boolean[] settled, int[] epLive, int ep) {
        if (ep < 0 || settled == null || epLive == null || ep >= settled.length || ep >= epLive.length || settled[ep]) return false;
        return epLive[ep] > 0;
    }

    private static java.util.concurrent.ExecutorService sp41cPool(int threads, final String name) {
        return java.util.concurrent.Executors.newFixedThreadPool(Math.max(1, threads),
                r -> { Thread t = new Thread(r, name); t.setDaemon(true); return t; });
    }

    private static void sp41cCancel(List<java.util.concurrent.Future<?>> fs) {
        for (java.util.concurrent.Future<?> f : fs) try { f.cancel(true); } catch (Throwable ignored) { }
    }

    private static boolean sp41cInFlight(boolean[] settled, int[] epLive) {
        if (settled == null || epLive == null) return false;
        for (int i = 0; i < settled.length && i < epLive.length; i++) {
            if (settled[i]) continue;
            if (epLive[i] > 0) return true;
        }
        return false;
    }

    private static void sp41cSettle(int ep, String[] row, long[] id, boolean today, List<EpisodePick> eps,
                                    int[] started, long[] firstLive, boolean[] settled, java.util.Map<String, LiveRef> out,
                                    Build build, List<List<java.util.concurrent.Future<?>>> flights) {
        if (settled[ep]) return;
        Step s = null;
        try { s = build.step(row, id, !today); } catch (Throwable ignored) { }
        if (s == null) return;
        settled[ep] = true;
        sp41cCancel(flights.get(ep));
        flights.get(ep).clear();
        out.put(eps.get(ep).episodeId, new LiveRef(eps.get(ep).episodeId, s, started[ep], firstLive[ep]));
    }

    /** Settles one episode's held heavy copy (SP-41e2): a validated rich step first, else the
     * held head (validated inline when a rich probe runs). Same outcome at the window end and
     * when the lighter-copy wait runs out; a refused held head logs the fallback word. */
    private static void sp41eSettleHeld(int i, List<EpisodePick> eps, int[] started, long[] firstLive,
                                        boolean[] settled, java.util.Map<String, LiveRef> out, Build build,
                                        List<List<java.util.concurrent.Future<?>>> flights, RichProbe rich,
                                        Step[] heldStep, String[][] heldRow, long[][] heldId, boolean[] heldToday,
                                        double[] heldRate, java.util.function.Consumer<String> say) {
        if (settled[i]) return;
        if (heldStep[i] != null) {
            settled[i] = true;
            sp41cCancel(flights.get(i));
            flights.get(i).clear();
            say.accept(sp41eCopyLine(eps.get(i).episodeId, heldRate[i], "use"));
            out.put(eps.get(i).episodeId, new LiveRef(eps.get(i).episodeId, heldStep[i], started[i], firstLive[i]));
        } else if (heldRow[i] != null) {
            if (rich != null) {
                RichId q = null;
                try { q = rich.rich(heldRow[i][0]); } catch (Throwable ignored) { }
                if (q == null || q.unsupported || q.size <= 0) {
                    say.accept(pickLine(eps.get(i).episodeId, eps.get(i).pick.rows,
                            sizeOf(heldRow[i]), "fallback:no-link"));
                    heldRow[i] = null;
                    return;
                }
                say.accept(sp41eCopyLine(eps.get(i).episodeId, heldRate[i], "use"));
                sp41cSettle(i, heldRow[i], new long[]{q.size, q.hash}, heldToday[i],
                        eps, started, firstLive, settled, out, build, flights);
            } else {
                say.accept(sp41eCopyLine(eps.get(i).episodeId, heldRate[i], "use"));
                sp41cSettle(i, heldRow[i], heldId[i], heldToday[i],
                        eps, started, firstLive, settled, out, build, flights);
            }
        } else {
            return;
        }
        heldStep[i] = null;
        heldRow[i] = null;
    }

    // ---- SP-41w: incremental round-robin reference probing (2-wide, dead episode cannot stall others) ----

    /** One resolved reference episode emitted incrementally as soon as a usable copy answers. */
    static final class LiveEpisode {
        final String episodeId; final Step step; final Next fallbackNext;
        final int rows, tried; final long firstLiveMs; final boolean heavy;
        LiveEpisode(String ep, Step s, Next fb, int rows, int tried, long firstMs, boolean heavy) {
            this.episodeId = ep; this.step = s; this.fallbackNext = fb;
            this.rows = rows; this.tried = tried; this.firstLiveMs = firstMs; this.heavy = heavy;
        }
    }

    private static final class RrDone {
        final int ep; final String[] row; final long[] id; final long ms; final boolean today;
        String why; // SP-204d: the pick-line word when there is no head (null: no-link)
        RrDone(int ep, String[] row, long[] id, long ms, boolean today) {
            this.ep = ep; this.row = row; this.id = id; this.ms = ms; this.today = today;
        }
    }

    /** Race-free per-probe abort slot so per-probe timeout cancellation disconnects live sockets immediately. */
    private static final class ProbeAbortSlot {
        private boolean aborted;
        private Runnable hook;
        synchronized boolean attach(Runnable r) {
            if (aborted) return false;
            hook = r;
            return true;
        }
        synchronized void detach() { hook = null; }
        void abort() {
            Runnable r;
            synchronized (this) { aborted = true; r = hook; hook = null; }
            if (r != null) try { r.run(); } catch (Throwable ignored) { }
        }
    }

    private static final ThreadLocal<ProbeAbortSlot> ACTIVE_PROBE_ABORT = new ThreadLocal<>();

    /**
     * SP-41w: bounded-timeout 16 KB head probe over an HttpRangeSource. Configures connect/read
     * socket timeouts and zero IO retries (fail-fast) so a hanging copy releases its
     * DebridLinkGate permit and terminates its worker thread within timeoutMs, and attaches
     * source::abort to the enclosing probeRoundRobin task (if any).
     */
    static long[] probeHttpHead(app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource source,
                                int headBytes,
                                app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard,
                                long timeoutMs) {
        if (source == null || (guard != null && guard.isCancelled())) return null;
        long t = Math.max(200L, timeoutMs);
        source.connectTimeoutMs = t;
        source.readTimeoutMs = t;
        source.failFastOnRateLimit = true;
        source.maxErrors = 0;
        ProbeAbortSlot slot = ACTIVE_PROBE_ABORT.get();
        if (slot != null && !slot.attach(source::abort)) return null;
        try {
            byte[] buf = new byte[headBytes];
            int n = 0;
            while (n < buf.length) {
                if ((guard != null && guard.isCancelled()) || Thread.currentThread().isInterrupted()) return null;
                int got = source.read(n, buf, n, buf.length - n);
                if (got <= 0) break;
                n += got;
            }
            if (guard != null && guard.isCancelled()) return null;
            if (n <= 0 || source.length() <= 0 || n < Math.min((long) headBytes, source.length())) {
                SP204D_FAIL.get()[0] = SP204D_DEAD; // SP-204d: the link answered with no copy behind it
                return null;
            }
            return new long[]{source.length(), OneAheadGate.headHash(buf, 0, n)};
        } catch (Throwable failed) {
            SP204D_FAIL.get()[0] = sp204dKind(failed);
            return null;
        } finally {
            if (slot != null) slot.detach();
        }
    }

    /**
     * SP-41w: incremental round-robin probing across reference episodes at up to {@code maxParallel}
     * (capped at 2) concurrent probes. At most one probe per episode is in flight at a time,
     * hanging probes expire after {@code perProbeTimeoutMs}, every row obeys the 40 MB/min ceiling
     * (SP-41o), light copies emit immediately via {@code onReady}, and held heavy fallbacks emit
     * at the end only if light copies fall short of {@code minRefs}.
     */
    static List<LiveEpisode> probeRoundRobin(
            List<EpisodePick> episodes, int maxParallel, int minRefs, int maxRefs,
            long perProbeTimeoutMs, long totalCapMs, final Probe probe, final Build build,
            java.util.Set<String> live, final java.util.function.BooleanSupplier cancelled,
            final java.util.function.Consumer<LiveEpisode> onReady,
            final java.util.function.Consumer<String> onEpisodeSettled,
            final java.util.function.Consumer<String> log) {
        return probeRoundRobin(episodes, maxParallel, minRefs, maxRefs, perProbeTimeoutMs, totalCapMs,
                probe, probe, build, live, cancelled, cancelled, null, onReady, onEpisodeSettled, log);
    }

    /**
     * SP-41w: same incremental round-robin probing with a separate fallback probe/cancel supplier for
     * post-timeout runner retries and an ordered list of {@code pinnedEpisodeIds} (earliest earlier
     * episodes) that are never dropped or cancelled while unsettled even if later episodes fill {@code maxRefs}.
     */
    static List<LiveEpisode> probeRoundRobin(
            List<EpisodePick> episodes, int maxParallel, int minRefs, int maxRefs,
            long perProbeTimeoutMs, long totalCapMs, final Probe probe, final Probe fallbackProbe,
            final Build build, java.util.Set<String> live,
            final java.util.function.BooleanSupplier cancelled,
            final java.util.function.BooleanSupplier fallbackCancelled,
            final List<String> pinnedEpisodeIds,
            final java.util.function.Consumer<LiveEpisode> onReady,
            final java.util.function.Consumer<String> onEpisodeSettled,
            final java.util.function.Consumer<String> log) {
        final List<LiveEpisode> emitted = new ArrayList<>();
        if (episodes == null || episodes.isEmpty() || probe == null || build == null) return emitted;
        final List<EpisodePick> eps = new ArrayList<>();
        for (EpisodePick e : episodes) if (e != null && e.pick != null && e.pick.row != null) eps.add(e);
        if (eps.isEmpty()) return emitted;
        final int n = eps.size();
        final List<Integer> pinnedList = new ArrayList<>();
        if (pinnedEpisodeIds != null) {
            for (String pid : pinnedEpisodeIds) {
                if (pid == null) continue;
                for (int i = 0; i < n; i++) {
                    if (pid.equals(eps.get(i).episodeId) && !pinnedList.contains(i)) {
                        pinnedList.add(i);
                        break;
                    }
                }
            }
        }
        final int[] pinnedIdx = new int[pinnedList.size()];
        for (int i = 0; i < pinnedIdx.length; i++) pinnedIdx[i] = pinnedList.get(i);
        if (maxRefs <= 0 && pinnedIdx.length == 0) return emitted;
        final Probe fbProbe = fallbackProbe != null ? fallbackProbe : probe;
        final java.util.function.BooleanSupplier fbCancelled = fallbackCancelled != null ? fallbackCancelled : cancelled;
        final int par = Math.max(1, Math.min(maxParallel, OneAheadProxyProbe.MAX_PARALLEL));
        final int maxPool = par + 2;
        final long perTimeoutNs = Math.max(500L, perProbeTimeoutMs) * 1_000_000L;
        final long t0ns = System.nanoTime(), deadlineNs = t0ns + Math.max(1_000L, totalCapMs) * 1_000_000L;
        final java.util.function.Consumer<String> say = log == null ? m -> { } : log;
        final List<List<String[]>> chains = new ArrayList<>(n);
        final List<String[]> tails = new ArrayList<>(n);
        for (EpisodePick e : eps) {
            List<String[]> raw = new ArrayList<>();
            raw.add(e.pick.row);
            if (e.pick.alts != null) for (String[] r : e.pick.alts) if (r != null) raw.add(r);
            tails.add(raw.get(raw.size() - 1));
            if (!e.pick.gated && !e.pick.defaultLast && raw.size() > 1) {
                List<String[]> tailAlts = new ArrayList<>();
                for (int i = 2; i < raw.size(); i++) tailAlts.add(raw.get(i));
                List<String[]> rankedAlts = rankChain(new Pick(raw.get(1), tailAlts, false, true,
                        e.pick.rows, e.pick.cached, e.pick.passed, e.pick.reason), e.want, live);
                List<String[]> ordered = new ArrayList<>(1 + rankedAlts.size());
                ordered.add(raw.get(0));
                ordered.addAll(rankedAlts);
                chains.add(ordered);
            } else {
                chains.add(rankChain(e.pick, e.want, live));
            }
        }
        final int[] nextRow = new int[n], tried = new int[n];
        final long[] firstLive = new long[n], heldSinceNs = new long[n];
        java.util.Arrays.fill(firstLive, -1L);
        java.util.Arrays.fill(heldSinceNs, -1L);
        final boolean[] settled = new boolean[n], epBusy = new boolean[n], emittedLight = new boolean[n];
        final double[] epLight = new double[n], heldRate = new double[n];
        java.util.Arrays.fill(epLight, Double.NaN);
        final Step[] heldStep = new Step[n];
        final List<java.util.concurrent.Future<RrDone>> futs = new ArrayList<>();
        final List<Integer> futEp = new ArrayList<>();
        final List<Long> futStartNs = new ArrayList<>();
        final List<Boolean> futDone = new ArrayList<>(), futStalled = new ArrayList<>();
        final List<ProbeAbortSlot> futAbort = new ArrayList<>();
        final java.util.concurrent.atomic.AtomicInteger liveWorkers = new java.util.concurrent.atomic.AtomicInteger(0);
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(maxPool, r -> {
            Thread t = new Thread(r, "sp41w-ref-probe"); t.setDaemon(true); return t;
        });
        java.util.concurrent.CompletionService<RrDone> cs = new java.util.concurrent.ExecutorCompletionService<>(pool);
        int inFlight = 0, lightCount = 0, rrCursor = 0;
        try {
            while (lightCount < maxRefs || activePinnedIdx(pinnedIdx, settled, emittedLight) >= 0) {
                if (cancelled != null && cancelled.getAsBoolean()) break;
                long nowNs = System.nanoTime(), leftMs = (deadlineNs - nowNs) / 1_000_000L;
                if (leftMs <= 0L) break;
                for (int fi = 0; fi < futs.size(); fi++) {
                    if (futDone.get(fi) || nowNs - futStartNs.get(fi) <= perTimeoutNs) continue;
                    futAbort.get(fi).abort();
                    try { futs.get(fi).cancel(true); } catch (Throwable ignored) { }
                    futDone.set(fi, Boolean.TRUE); futStalled.set(fi, Boolean.TRUE);
                    inFlight = Math.max(0, inFlight - 1);
                    int sep = futEp.get(fi); epBusy[sep] = false;
                    say.accept(pickLine(eps.get(sep).episodeId, eps.get(sep).pick.rows, 0L, "fallback:timeout"));
                    if (nextRow[sep] >= chains.get(sep).size()
                            || (heldSinceNs[sep] >= 0 && nowNs - heldSinceNs[sep] >= SP41E_LIGHTER_WAIT_MS * 1_000_000L)) {
                        if (!settled[sep]) {
                            settled[sep] = true;
                            if (onEpisodeSettled != null) onEpisodeSettled.accept(eps.get(sep).episodeId);
                        }
                    }
                }
                for (int i = 0; i < n; i++) {
                    if (settled[i] || epBusy[i]) continue;
                    if (nextRow[i] >= chains.get(i).size()
                            || (heldSinceNs[i] >= 0 && nowNs - heldSinceNs[i] >= SP41E_LIGHTER_WAIT_MS * 1_000_000L)) {
                        settled[i] = true;
                        if (onEpisodeSettled != null) onEpisodeSettled.accept(eps.get(i).episodeId);
                    }
                }
                if (lightCount >= maxRefs && activePinnedIdx(pinnedIdx, settled, emittedLight) < 0) break;
                while (inFlight < par && liveWorkers.get() < maxPool
                        && (cancelled == null || !cancelled.getAsBoolean())
                        && !app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) {
                    int pinNeed = activePinnedIdx(pinnedIdx, settled, emittedLight);
                    if (lightCount >= maxRefs && pinNeed < 0) break;
                    int pickEp = -1;
                    if (lightCount >= maxRefs) {
                        if (!epBusy[pinNeed]) {
                            if (nextRow[pinNeed] >= chains.get(pinNeed).size()
                                    || (heldSinceNs[pinNeed] >= 0 && nowNs - heldSinceNs[pinNeed] >= SP41E_LIGHTER_WAIT_MS * 1_000_000L)) {
                                settled[pinNeed] = true;
                                if (onEpisodeSettled != null) onEpisodeSettled.accept(eps.get(pinNeed).episodeId);
                                continue;
                            }
                            pickEp = pinNeed;
                        }
                    } else {
                        for (int k = 0; k < n; k++) {
                            int cand = (rrCursor + k) % n;
                            if (settled[cand] || epBusy[cand]) continue;
                            if (nextRow[cand] >= chains.get(cand).size()
                                    || (heldSinceNs[cand] >= 0 && nowNs - heldSinceNs[cand] >= SP41E_LIGHTER_WAIT_MS * 1_000_000L)) {
                                settled[cand] = true;
                                if (onEpisodeSettled != null) onEpisodeSettled.accept(eps.get(cand).episodeId);
                                continue;
                            }
                            pickEp = cand; rrCursor = (cand + 1) % n; break;
                        }
                    }
                    if (pickEp < 0) break;
                    final int ep = pickEp;
                    final String[] row = chains.get(ep).get(nextRow[ep]++);
                    final Pick epPick = eps.get(ep).pick;
                    final boolean today = epPick.defaultLast ? sameUrl(row, tails.get(ep))
                            : (!epPick.gated && sameUrl(row, epPick.row));
                    final ProbeAbortSlot abortSlot = new ProbeAbortSlot();
                    epBusy[ep] = true; tried[ep]++;
                    liveWorkers.incrementAndGet();
                    java.util.concurrent.Future<RrDone> submitted;
                    try {
                        submitted = cs.submit(() -> {
                            ACTIVE_PROBE_ABORT.set(abortSlot);
                            long[] id = null;
                            try { id = probe.head(row[0]); } catch (Throwable ignored) { }
                            finally {
                                ACTIVE_PROBE_ABORT.remove();
                                abortSlot.detach();
                                liveWorkers.decrementAndGet();
                            }
                            RrDone rd = new RrDone(ep, row, id, (System.nanoTime() - t0ns) / 1_000_000L, today);
                            rd.why = sp204dTakeWord();
                            return rd;
                        });
                    } catch (Throwable submitFail) {
                        liveWorkers.decrementAndGet();
                        epBusy[ep] = false;
                        break;
                    }
                    futs.add(submitted);
                    futEp.add(ep); futStartNs.add(System.nanoTime());
                    futDone.add(Boolean.FALSE); futStalled.add(Boolean.FALSE);
                    futAbort.add(abortSlot);
                    inFlight++;
                }
                if (inFlight == 0) {
                    if (app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) break;
                    if (liveWorkers.get() >= maxPool) {
                        try { cs.poll(Math.max(1L, Math.min(leftMs, 50L)), java.util.concurrent.TimeUnit.MILLISECONDS); }
                        catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                        continue;
                    }
                    if (lightCount >= maxRefs) {
                        int pinNeed = activePinnedIdx(pinnedIdx, settled, emittedLight);
                        if (pinNeed < 0) break;
                        continue;
                    }
                    if (!hasUntriedEpisode(n, settled, epBusy, nextRow, chains, heldSinceNs, System.nanoTime(), false)) break;
                    continue;
                }
                java.util.concurrent.Future<RrDone> ready;
                try { ready = cs.poll(Math.max(1L, Math.min(leftMs, 100L)), java.util.concurrent.TimeUnit.MILLISECONDS); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                if (ready == null) continue;
                int fi = futs.indexOf(ready);
                if (fi >= 0) {
                    if (futStalled.get(fi)) continue;
                    futDone.set(fi, Boolean.TRUE); inFlight = Math.max(0, inFlight - 1);
                    epBusy[futEp.get(fi)] = false;
                }
                RrDone doneItem = null;
                try { doneItem = ready.get(); } catch (Throwable ignored) { }
                if (doneItem == null) continue;
                int ep = doneItem.ep; epBusy[ep] = false;
                if (settled[ep] || (cancelled != null && cancelled.getAsBoolean())) continue;
                EpisodePick eq = eps.get(ep);
                String word = doneItem.id == null ? (doneItem.why != null ? doneItem.why : "fallback:no-link")
                        : (!doneItem.today && doneItem.id[0] < eq.floorBytes ? "fallback:below-floor"
                        : (doneItem.today && sp173Junk(doneItem.id[0], eq.floorBytes) ? "fallback:junk-size" : null)); // SP-173
                long probed = doneItem.id == null ? sizeOf(doneItem.row) : doneItem.id[0];
                double rate = word == null ? realMbPerMin(doneItem.id[0], epDur(eq)) : -1;
                boolean heldToday = false; // rows1: only today's own heavy row of an UNGATED pick (never a defaultLast chain) settles at once, as a one-row chain did
                if (word == null && rate > 0 && (Double.isNaN(epLight[ep]) || rate < epLight[ep])) epLight[ep] = rate;
                if (firstLive[ep] < 0 && word == null) firstLive[ep] = doneItem.ms;
                if (word != null) {
                    say.accept(pickLine(eq.episodeId, eq.pick.rows, probed, word));
                } else if (!doneItem.today && skipHeavy(rate, epLight[ep])) {
                    say.accept(sp41eCopyLine(eq.episodeId, rate, "skip-heavy"));
                } else if (waitLighter(rate)) {
                    heldToday = doneItem.today && !eq.pick.defaultLast;
                    if (heldSinceNs[ep] < 0) heldSinceNs[ep] = System.nanoTime();
                    Step hs = null;
                    try { hs = build.step(doneItem.row, doneItem.id, !doneItem.today); } catch (Throwable ignored) { }
                    if (hs != null && (heldStep[ep] == null || rate < heldRate[ep])) { heldStep[ep] = hs; heldRate[ep] = rate; }
                    say.accept(sp41eCopyLine(eq.episodeId, rate, "wait-lighter"));
                    say.accept(sp41oPriceLine("ref", eq.episodeId, rate, "refuse"));
                } else {
                    if (lightCount >= maxRefs && !isNeededPinned(ep, pinnedIdx, emittedLight)) {
                        settled[ep] = true;
                        if (onEpisodeSettled != null) onEpisodeSettled.accept(eq.episodeId);
                        continue;
                    }
                    Step s = null;
                    try { s = build.step(doneItem.row, doneItem.id, !doneItem.today); } catch (Throwable ignored) { }
                    if (s != null) {
                        settled[ep] = true; emittedLight[ep] = true; heldStep[ep] = null; lightCount++;
                        noteSessionLive(doneItem.row[0]);
                        say.accept(sp41eCopyLine(eq.episodeId, rate, "use"));
                        say.accept(sp41oPriceLine("ref", eq.episodeId, rate, "use"));
                        say.accept(sp41cLine(eq.episodeId, tried[ep], firstLive[ep], s.sizeBytes));
                        say.accept("sp41w ref-ready ep=" + eq.episodeId + " tried=" + tried[ep]
                                + " ms=" + doneItem.ms + " chosen_mb=" + (s.sizeBytes > 0 ? s.sizeBytes / 1_000_000L : 0)
                                + " light=" + lightCount);
                        Next rem = remainingNext(eq, chains.get(ep), tails.get(ep), nextRow[ep], fbProbe, build, say, fbCancelled);
                        LiveEpisode le = new LiveEpisode(eq.episodeId, s, rem, eq.pick.rows, tried[ep], firstLive[ep], false);
                        emitted.add(le);
                        if (onReady != null) onReady.accept(le);
                        if (onEpisodeSettled != null) onEpisodeSettled.accept(eq.episodeId);
                        continue;
                    }
                }
                if (!settled[ep] && (nextRow[ep] >= chains.get(ep).size() || heldToday
                        || (heldSinceNs[ep] >= 0 && System.nanoTime() - heldSinceNs[ep] >= SP41E_LIGHTER_WAIT_MS * 1_000_000L))) {
                    settled[ep] = true;
                    if (onEpisodeSettled != null) onEpisodeSettled.accept(eq.episodeId);
                }
            }
        } finally {
            for (int fi = 0; fi < futs.size(); fi++) {
                if (!futDone.get(fi)) {
                    futAbort.get(fi).abort();
                    try { futs.get(fi).cancel(true); } catch (Throwable ignored) { }
                }
            }
            pool.shutdownNow();
        }
        if ((cancelled == null || !cancelled.getAsBoolean()) && lightCount < minRefs) {
            List<Integer> heavies = new ArrayList<>();
            for (int i = 0; i < n; i++) if (heldStep[i] != null) heavies.add(i);
            boolean anyPinnedLight = false;
            for (int idx : pinnedIdx) if (emittedLight[idx]) { anyPinnedLight = true; break; }
            final boolean preferPinnedHeavy = !anyPinnedLight && !pinnedList.isEmpty();
            heavies.sort((a, b) -> {
                if (preferPinnedHeavy) {
                    int pa = pinnedList.indexOf(a), pb = pinnedList.indexOf(b);
                    if (pa >= 0 || pb >= 0) {
                        if (pa >= 0 && pb >= 0) return Integer.compare(pa, pb);
                        return pa >= 0 ? -1 : 1;
                    }
                }
                return Long.compare(heldStep[a].sizeBytes, heldStep[b].sizeBytes);
            });
            for (int ep : heavies) {
                if (emitted.size() >= minRefs || emitted.size() >= maxRefs) break;
                EpisodePick eq = eps.get(ep); Step hs = heldStep[ep];
                say.accept(sp41oPriceLine("ref-fallback", eq.episodeId, heldRate[ep], "use"));
                say.accept(sp41cLine(eq.episodeId, tried[ep], firstLive[ep], hs.sizeBytes));
                Next rem = remainingNext(eq, chains.get(ep), tails.get(ep), nextRow[ep], fbProbe, build, say, fbCancelled);
                LiveEpisode le = new LiveEpisode(eq.episodeId, hs, rem, eq.pick.rows, tried[ep], firstLive[ep], true);
                emitted.add(le);
                if (onReady != null) onReady.accept(le);
            }
        }
        for (int i = 0; i < n; i++) if (!settled[i] && onEpisodeSettled != null) onEpisodeSettled.accept(eps.get(i).episodeId);
        return emitted;
    }

    /** Earliest unsettled pinned episode before any pinned episode has emitted a light copy, or -1. */
    private static int activePinnedIdx(int[] pinnedIdx, boolean[] settled, boolean[] emittedLight) {
        for (int idx : pinnedIdx) {
            if (emittedLight[idx]) return -1;
            if (!settled[idx]) return idx;
        }
        return -1;
    }

    /** True when {@code ep} is a pinned episode ahead of (or with no) already-emitted pinned light copy. */
    private static boolean isNeededPinned(int ep, int[] pinnedIdx, boolean[] emittedLight) {
        for (int idx : pinnedIdx) {
            if (emittedLight[idx]) return false;
            if (idx == ep) return true;
        }
        return false;
    }

    private static boolean hasUntriedEpisode(int n, boolean[] settled, boolean[] epBusy, int[] nextRow,
                                             List<List<String[]>> chains, long[] heldSinceNs, long nowNs,
                                             boolean includeBusy) {
        for (int i = 0; i < n; i++) {
            if (settled[i] || (!includeBusy && epBusy[i]) || nextRow[i] >= chains.get(i).size()) continue;
            if (heldSinceNs[i] >= 0 && nowNs - heldSinceNs[i] >= SP41E_LIGHTER_WAIT_MS * 1_000_000L) continue;
            return true;
        }
        return false;
    }

    private static Next remainingNext(EpisodePick eq, List<String[]> ranked, String[] tail, int fromIdx,
                                      Probe probe, Build build, java.util.function.Consumer<String> log,
                                      java.util.function.BooleanSupplier cancelled) {
        if (ranked == null || fromIdx >= ranked.size()) return () -> null;
        List<String[]> alts = new ArrayList<>();
        for (int i = fromIdx + 1; i < ranked.size(); i++) alts.add(ranked.get(i));
        boolean defLast = eq.pick.defaultLast && sameUrl(ranked.get(ranked.size() - 1), tail);
        Pick remPick = new Pick(ranked.get(fromIdx), alts, defLast, eq.pick.gated, eq.pick.rows, eq.pick.cached, eq.pick.passed, eq.pick.reason);
        return resolve(remPick, eq.episodeId, eq.floorBytes, epDur(eq), probe, build, log, cancelled);
    }

    // ---- SP-66: a sample or clip is never a reference ------------------------------------
    static final double SP66_MB_PER_MIN = 2.0;
    static final long SP66_UNKNOWN_MIN_BYTES = 20_000_000L;
    public static final double SP66_DURATION_SHARE = 0.40;
    public static final double SP66_UNKNOWN_FALLBACK_SEC = 600.0;

    static String sp66PrefilterRefuse(String[] row, OneAheadGate.RefWant want, String showHint) {
        try {
            if (row == null || row.length < 4 || !"1".equals(row[2])) return null;
            String name = row[1] == null ? "" : row[1];
            if (app.tikkamasalla.stremio.introskip.StreamRanker.isSampleClipRow(name, showHint)) return "title";
            long size;
            try { size = Long.parseLong(row[3]); } catch (RuntimeException unknown) { return null; }
            if (size <= 0) return null;
            double exp = want == null ? 0 : want.durationSec;
            if (!(exp > 0)) return size < SP66_UNKNOWN_MIN_BYTES ? "size" : null;
            return size < SP66_MB_PER_MIN * 1_000_000.0 / 60.0 * exp ? "size" : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String sp66SizeWant(OneAheadGate.RefWant want) {
        double exp = want == null ? 0 : want.durationSec;
        return !(exp > 0) ? "size>=20mb" : "size>=" + Math.max(1L, Math.round(SP66_MB_PER_MIN / 60.0 * exp)) + "mb";
    }

    public static String sp66Want(double playingSec) {
        return playingSec > 0 ? "dur>=" + Math.round(SP66_DURATION_SHARE * playingSec) + "s"
                : "dur>=" + Math.round(SP66_UNKNOWN_FALLBACK_SEC) + "s";
    }

    public static boolean sp66NotEpisode(double durSec, double playingSec) {
        if (!(durSec > 0)) return false;
        return playingSec > 0 ? durSec < SP66_DURATION_SHARE * playingSec : durSec < SP66_UNKNOWN_FALLBACK_SEC;
    }

    public static String sp66Line(String role, String net, double durSec, long sizeBytes, String want, String action) {
        long mb = sizeBytes > 0 ? sizeBytes / 1_000_000L : 0;
        String d = durSec > 0 ? String.valueOf(Math.round(durSec)) : "-";
        return "sp66 notepisode role=" + role + " net=" + net + " dur=" + d + " size_mb=" + mb
                + " want=" + want + " action=" + action;
    }

    public static String sp66PrefilterLine(int skipped, int saved) {
        return "sp66 prefilter skipped=" + skipped + " resolves_saved=" + saved;
    }

    static List<String[]> sp66Prefilter(List<String[]> rows, OneAheadGate.RefWant want, String showHint,
                                        java.util.function.Consumer<String> log) {
        List<String[]> out = new ArrayList<>();
        if (rows == null) return out;
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            String net = sp66PrefilterRefuse(r, want, showHint);
            if (net == null) {
                if (r != null) out.add(r);
            } else if (log != null) {
                log.accept(sp66Line("ref:" + i, net, -1, sizeOf(r), sp66SizeWant(want), "skip"));
            }
        }
        return out;
    }
}

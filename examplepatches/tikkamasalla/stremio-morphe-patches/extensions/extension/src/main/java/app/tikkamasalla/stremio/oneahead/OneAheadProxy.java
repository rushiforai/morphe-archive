package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Proxy target: when the prepared file is expensive (big 4K), run detection on a small
 * cached stream of the same episode, then map its edges onto the big file with two short
 * reads. Reuses the alignment code path (Correlator.spec/topLags, peak 0.5 like Borrow).
 * Pure except for Correlator; no Borrow behaviour change (no edit to Borrow).
 */
public final class OneAheadProxy {
    static final double SEARCH_S = 8.0, WIN_S = 20.0, HEAD_FRAC = 0.35;
    static final double TAIL_END_MARGIN_S = 30.0, CONST_TOL_S = 0.3, DRIFT_MAX_S = 2.5;
    static final double DURATION_GATE_S = 3.0;
    /** SP-50: slop for window-fit compares (sub-sample at 8 kHz; never zero-pads a sample). */
    static final double SP50_FIT_EPS = 1e-6;
    static final double RMS_FLOOR = 0.004;
    /** A target under this size can never have a half-size copy that still passes the floor. */
    static final long TARGET_FLOOR_BYTES = 300_000_000L;
    /** The proxy must save at least this many window bytes over reading the target itself. */
    static final long MIN_SAVED_BYTES = 100_000_000L;

    private OneAheadProxy() {}

    /**
     * The proxy may be tried at all when the target's size is known and at or above the floor.
     * This is only the gate for asking for rows and probing them; whether a proxy is actually
     * used is decided per candidate in {@link #pick} (at most half the target's size and at
     * least {@link #MIN_SAVED_BYTES} saved over the planner's window estimate).
     */
    public static boolean eligible(OneAheadPlanner.FileRef target) {
        return target != null && (target.fileSize == 0 || target.fileSize >= TARGET_FLOOR_BYTES);
    }

    /** Planner-priced window bytes of f; an unknown duration is priced on the target's runtime. */
    static long windowBytes(OneAheadPlanner.FileRef f, OneAheadPlanner.FileRef durRef) {
        if (f == null || f.fileSize <= 0) return 0;
        if (f.estimatedFullBytes >= 0) return f.estimatedFullBytes;
        if (f.durationSec > 0) return OneAheadPlanner.estimate(f, OneAheadPlanner.Mode.FULL);
        if (durRef != null && durRef.fileSize > 0 && durRef != f) {
            long t = windowBytes(durRef, durRef);
            if (t > 0) return Math.round(t * (double) f.fileSize / (double) durRef.fileSize);
        }
        return f.fileSize;
    }

    /** Window bytes saved by reading cand's windows instead of the target's (planner estimate). */
    public static long savedBytes(OneAheadPlanner.FileRef target, OneAheadPlanner.FileRef cand) {
        if (target == null || cand == null) return 0;
        return windowBytes(target, target) - windowBytes(cand, target);
    }

    static boolean savesEnough(OneAheadPlanner.FileRef target, OneAheadPlanner.FileRef cand) {
        return cand != null && savedBytes(target, cand) >= MIN_SAVED_BYTES;
    }

    /** The size rule on raw sizes: at most half the target, saving at least MIN_SAVED_BYTES. */
    static boolean sizeRule(long candSize, long targetSize, double targetDurSec) {
        if (candSize <= 0 || targetSize <= 0 || candSize * 2 > targetSize) return false;
        long saved;
        if (targetDurSec > 0) {
            OneAheadPlanner.FileRef t = new OneAheadPlanner.FileRef("", "", 0, targetSize, 0,
                    targetDurSec, OneAheadPlanner.Container.UNKNOWN, false, true, "", -1);
            long tEst = OneAheadPlanner.estimate(t, OneAheadPlanner.Mode.FULL);
            saved = tEst - Math.round(tEst * (double) candSize / (double) targetSize);
        } else {
            saved = targetSize - candSize;
        }
        return saved >= MIN_SAVED_BYTES;
    }

    /**
     * Smallest cached same-episode row at most half of T, saving at least MIN_SAVED_BYTES over
     * the windows the job will read, duration within 3 s when both known, language matching the
     * job's track when both are known. A row under the reference size floor for the target's
     * runtime (150 MB per hour, the gate's {@code SMALL_REF_MIN_BYTES_PER_HOUR}) cannot be a
     * full copy of the episode and is refused: a same-named shorter title must never stand in
     * for the playing episode.
     */
    public static OneAheadPlanner.FileRef pick(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows) {
        List<OneAheadPlanner.FileRef> ordered = pickOrdered(target, rows);
        return ordered.isEmpty() ? null : ordered.get(0);
    }

    /**
     * All rows {@link #pick} would accept, smallest first. {@link #pick} is its first element:
     * the same filters run in the same order, then a size-ascending sort (stable, so equal
     * sizes keep bundle order). The runner tries the first three when the header probe
     * refuses one (duration-gate/no-lang-track).
     */
    public static List<OneAheadPlanner.FileRef> pickOrdered(OneAheadPlanner.FileRef target,
            List<OneAheadPlanner.FileRef> rows) {
        return pickOrdered(target, rows, null);
    }

    /** SP-50: longest stand-in a capped copy may be: 1% of the target, at most 60 s. */
    public static double durationCapSec(double targetDurSec) {
        if (!(targetDurSec > 0) || !Double.isFinite(targetDurSec)) return DURATION_GATE_S;
        return Math.min(0.01 * targetDurSec, 60.0);
    }

    /** SP-50: a stated duration in the capped band (over 3 s, within the cap). */
    public static boolean isCappedGap(double durSec, double targetDurSec) {
        if (!(durSec > 0) || !(targetDurSec > 0)
                || !Double.isFinite(durSec) || !Double.isFinite(targetDurSec)) return false;
        double d = Math.abs(durSec - targetDurSec);
        return d > DURATION_GATE_S && d <= durationCapSec(targetDurSec);
    }

    /** SP-41o: same pick, exempting stand-ins whose features are already stored on disk (0 network bytes). */
    public static List<OneAheadPlanner.FileRef> pickOrdered(OneAheadPlanner.FileRef target,
            List<OneAheadPlanner.FileRef> rows,
            java.util.function.Predicate<OneAheadPlanner.FileRef> storedOnDisk) {
        return pickOrdered(target, rows, storedOnDisk, DURATION_GATE_S);
    }

    /**
     * Same pick with an explicit duration gate: tryProxy passes the SP-50 cap so longer copies
     * reach the two-window check, fastPass passes 3 s so longer copies never reach the
     * single-window map. Exact (within 3 s) rows sort before unknown rows, capped-gap rows last;
     * size decides within a group (stable, so equal sizes keep bundle order). Pure.
     */
    public static List<OneAheadPlanner.FileRef> pickOrdered(OneAheadPlanner.FileRef target,
            List<OneAheadPlanner.FileRef> rows,
            java.util.function.Predicate<OneAheadPlanner.FileRef> storedOnDisk,
            double maxGapSec) {
        List<OneAheadPlanner.FileRef> out = new ArrayList<>();
        if (target == null || rows == null || rows.isEmpty()) return out;
        if (!eligible(target)) return out;
        if (!(target.durationSec > 0) || !Double.isFinite(target.durationSec)) return out;
        double maxGap = maxGapSec > 0 && Double.isFinite(maxGapSec) ? maxGapSec : DURATION_GATE_S;
        // SP-50 CFX: the cap never tightens the 3 s floor: a short target's cap (e.g. 2.0 s at
        // 200 s) still admits the stand-ins the 3 s gate admits.
        if (maxGap < DURATION_GATE_S) maxGap = DURATION_GATE_S;
        long floor = target.durationSec > 0 ? OneAheadGate.smallRefFloor(target.durationSec) : 0;
        for (OneAheadPlanner.FileRef r : rows) {
            if (r == null || !r.cached || r.fileSize <= 0) continue;
            if (floor > 0 && r.fileSize < floor) continue;
            if (target.fileSize > 0 && r.fileSize * 2 > target.fileSize) continue;
            if (!savesEnough(target, r)) continue;
            double priceDur = r.durationSec > 0 ? r.durationSec : target.durationSec;
            boolean alreadyStored = storedOnDisk != null && storedOnDisk.test(r);
            if (!alreadyStored && !OneAheadSmallRef.standInCostOk(r.fileSize, priceDur)) continue;
            if (r.sameFile(target)) continue;
            if (r.durationSec > 0 && target.durationSec > 0
                    && Math.abs(r.durationSec - target.durationSec) > maxGap) continue;
            // SP-114 review fix: normalized codes (en = eng); a row with probed tracks is judged by lacksPlayingLang in the sort.
            String rowLang = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(r.language);
            String tgtLang = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(target.language);
            if (r.probedLangs.isEmpty() && !tgtLang.isEmpty() && !rowLang.isEmpty() && !tgtLang.equals(rowLang)) continue;
            // SP-114c: a copy without the playing language is kept and sorted after every copy that has it.
            out.add(r);
        }
        final boolean langKnown = !app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(target.language).isEmpty();
        out.sort((a, b) -> {
            boolean xa = lacksPlayingLang(target, a), xb = lacksPlayingLang(target, b);
            if (xa != xb) return xa ? 1 : -1;
            int ca = gapClass(a, target), cb = gapClass(b, target);
            if (ca != cb) return Integer.compare(ca, cb);
            if (!langKnown) {
                // SP-114: playing language not known yet: own release family first, then a copy with several audio tracks.
                if (a.sameFamily != b.sameFamily) return a.sameFamily ? -1 : 1;
                boolean ma = a.probedLangs.indexOf(',') >= 0, mb = b.probedLangs.indexOf(',') >= 0;
                if (ma != mb) return ma ? -1 : 1;
            }
            return Long.compare(a.fileSize, b.fileSize);
        });
        return out;
    }

    /**
     * SP-114: true when the playing audio language is known and the copy's probed tracks do not include it.
     * SP-114c: such a copy is sorted after every copy that carries the language, never refused (the
     * line-up locks on the real file, so it is still usable when it is the only one). An unreadable
     * ("und") track or a copy whose header listed no language never counts as lacking it.
     */
    static boolean lacksPlayingLang(OneAheadPlanner.FileRef target, OneAheadPlanner.FileRef r) {
        String want = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(target.language);
        if (want.isEmpty()) return false;
        if (!r.probedLangs.isEmpty()) {
            for (String l : r.probedLangs.split(",")) if (l.equals(want) || l.equals("und")) return false;
            return true;
        }
        if (r.otherLang) return true;
        String p = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(r.probedLang);
        return !p.isEmpty() && !p.equals(want);
    }

    /** SP-50 sort group: exact (within 3 s) first, unknown duration next, capped-gap last. Pure. */
    static int gapClass(OneAheadPlanner.FileRef r, OneAheadPlanner.FileRef target) {
        if (!(r.durationSec > 0) || !(target.durationSec > 0)
                || !Double.isFinite(r.durationSec) || !Double.isFinite(target.durationSec)) return 1;
        return Math.abs(r.durationSec - target.durationSec) <= DURATION_GATE_S ? 0 : 2;
    }

    /** Source families for the same-cut preference: disc vs streaming. */
    static final int SRC_BLU = 0, SRC_WEB = 1, SRC_NONE = 2;

    /** Family of a release name (case-insensitive, word-bounded): BLU (BluRay/BDRip/BD/Remux, incl. Blu-Ray), WEB (WEB/WEBDL/WEBRIP/AMZN/NF/CR), else NONE. Pure. */
    static int sourceFamily(String fileName) {
        if (fileName == null) return SRC_NONE;
        String u = fileName.toUpperCase(Locale.ROOT);
        boolean blu = false, web = false, hasBlu = false, hasRay = false;
        int n = u.length(), s = 0;
        for (int i = 0; i <= n; i++) {
            char c = i < n ? u.charAt(i) : ' ';
            if (!((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) {
                if (i > s) {
                    String t = u.substring(s, i);
                    if (t.equals("BLURAY") || t.equals("BDRIP") || t.equals("BD") || t.equals("REMUX")) blu = true;
                    else if (t.equals("WEB") || t.equals("WEBDL") || t.equals("WEBRIP") || t.equals("AMZN") || t.equals("NF") || t.equals("CR")) web = true;
                    else if (t.equals("BLU")) hasBlu = true;
                    else if (t.equals("RAY")) hasRay = true;
                }
                s = i + 1;
            }
        }
        if (blu || (hasBlu && hasRay)) return SRC_BLU;
        return web ? SRC_WEB : SRC_NONE;
    }

    /** Order candidates: same source family as the target first, then by size, then index. Pure. */
    static List<Integer> orderBySource(String targetName, String[] names, long[] sizes, List<Integer> idx) {
        int tf = sourceFamily(targetName);
        List<Integer> out = new ArrayList<>(idx);
        out.sort((a, b) -> {
            int fa = tf == SRC_NONE ? SRC_NONE : sourceFamily(a < names.length ? names[a] : null);
            int fb = tf == SRC_NONE ? SRC_NONE : sourceFamily(b < names.length ? names[b] : null);
            boolean sa = fa == tf && tf != SRC_NONE, sb = fb == tf && tf != SRC_NONE;
            if (sa != sb) return sa ? -1 : 1;
            long xa = a < sizes.length ? sizes[a] : 0, xb = b < sizes.length ? sizes[b] : 0;
            String na = a < names.length ? names[a] : "", nb = b < names.length ? names[b] : "";
            int c = OneAheadGate.compareCopySize(xa, na, xb, nb);
            if (c != 0) return c;
            return Integer.compare(a, b);
        });
        return out;
    }

    /** A cached other row passing the half-size and saved-bytes rule (before floor/duration). Unknown target runtime fails closed (a 10 s clip must not pass as a stand-in). */
    private static boolean sizePass(OneAheadPlanner.FileRef target, OneAheadPlanner.FileRef r) {
        if (r == null || !r.cached || r.fileSize <= 0) return false;
        if (target != null && r.sameFile(target)) return false;
        if (target == null || target.fileSize <= 0) return false;
        if (!(target.durationSec > 0) || !Double.isFinite(target.durationSec)) return false;
        double priceDur = r.durationSec > 0 ? r.durationSec : target.durationSec;
        if (!OneAheadSmallRef.standInCostOk(r.fileSize, priceDur)) return false;
        return r.fileSize * 2 <= target.fileSize && savesEnough(target, r);
    }

    /**
     * Pure proxy skip reason for one run (the log's reason word), or null when the proxy can run.
     * Order matters: no-other-stream (no rows excluding the target) comes before none-cached
     * (rows exist but none cached), then not-eligible, so a target whose only cached
     * same-episode stream is itself logs no-other-stream (the p35 case), never reaching eligible().
     * proxyLang is the decoded proxy language when already known (after the proxy fetch), else null.
     */
    public static String skipReason(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows,
                                    boolean windowsSet) {
        return skipReason(target, rows, windowsSet, null);
    }

    public static String skipReason(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows,
                                    boolean windowsSet, String proxyLang) {
        return skipReason(target, rows, windowsSet, proxyLang, DURATION_GATE_S);
    }

    /**
     * Same skip reason with an explicit duration gate: tryProxy passes the SP-50 cap so longer
     * copies proceed to the two-window check, every other caller keeps 3 s. Pure.
     */
    public static String skipReason(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows,
                                    boolean windowsSet, double maxGapSec) {
        return skipReason(target, rows, windowsSet, null, maxGapSec);
    }

    public static String skipReason(OneAheadPlanner.FileRef target, List<OneAheadPlanner.FileRef> rows,
                                    boolean windowsSet, String proxyLang, double maxGapSec) {
        double maxGap = maxGapSec > 0 && Double.isFinite(maxGapSec) ? maxGapSec : DURATION_GATE_S;
        // SP-50 CFX: the cap never tightens the 3 s floor: a short target's cap (e.g. 2.0 s at
        // 200 s) still admits the stand-ins the 3 s gate admits.
        if (maxGap < DURATION_GATE_S) maxGap = DURATION_GATE_S;
        if (!windowsSet) return "setting";
        if (rows == null || rows.isEmpty()) return "no-other-stream";
        int otherRows = 0;
        boolean anyCachedOther = false;
        if (target != null) {
            for (OneAheadPlanner.FileRef r : rows) {
                if (r == null) continue;
                if (r.sameFile(target)) continue;
                otherRows++;
                if (r.cached && r.fileSize > 0) anyCachedOther = true;
            }
        } else {
            for (OneAheadPlanner.FileRef r : rows) {
                if (r == null) continue;
                otherRows++;
                if (r.cached && r.fileSize > 0) anyCachedOther = true;
            }
        }
        if (otherRows == 0) return "no-other-stream";
        if (!anyCachedOther) return "none-cached";
        if (!eligible(target) || target.fileSize <= 0) return "not-eligible";
        boolean anySmall = false;
        for (OneAheadPlanner.FileRef r : rows) {
            if (!sizePass(target, r)) continue;
            anySmall = true;
            break;
        }
        if (!anySmall) return "no-smaller-half";
        boolean anyDur = false;
        for (OneAheadPlanner.FileRef r : rows) {
            if (!sizePass(target, r)) continue;
            if (r.durationSec > 0 && target != null && target.durationSec > 0
                    && Math.abs(r.durationSec - target.durationSec) > maxGap) continue;
            anyDur = true;
            break;
        }
        if (!anyDur) return "duration-gate";
        long floor = target != null && target.durationSec > 0 ? OneAheadGate.smallRefFloor(target.durationSec) : 0;
        if (floor > 0) {
            boolean anySize = false;
            for (OneAheadPlanner.FileRef r : rows) {
                if (!sizePass(target, r)) continue;
                if (r.durationSec > 0 && target != null && target.durationSec > 0
                        && Math.abs(r.durationSec - target.durationSec) > maxGap) continue;
                if (r.fileSize >= floor) { anySize = true; break; }
            }
            if (!anySize) return "too-small";
        }
        boolean anyLang = false;
        for (OneAheadPlanner.FileRef r : rows) {
            if (!sizePass(target, r)) continue;
            if (r.durationSec > 0 && target != null && target.durationSec > 0
                    && Math.abs(r.durationSec - target.durationSec) > maxGap) continue;
            if (floor > 0 && r.fileSize < floor) continue;
            if (target == null || target.language == null || target.language.isEmpty()
                    || r.language == null || r.language.isEmpty()
                    || target.language.equals(r.language)) { anyLang = true; break; }
        }
        if (!anyLang) return "no-lang-track";
        if (proxyLang != null && !proxyLang.isEmpty() && target != null
                && target.language != null && !target.language.isEmpty()
                && !target.language.equals(proxyLang)) return "no-lang-track";
        return null;
    }

    /** Target size for the skip log, one decimal GB. */
    public static String targetGb(OneAheadPlanner.FileRef target) {
        double gb = target == null || target.fileSize <= 0 ? 0 : target.fileSize / 1_000_000_000.0;
        return String.format(java.util.Locale.US, "%.1f", gb);
    }

    /** One window alignment: T-P offset in seconds, peak of the top lag. Not ok when rejected. */
    public static final class Lock {
        public final boolean ok;
        public final double offset, peak;
        Lock(boolean ok, double offset, double peak) { this.ok = ok; this.offset = offset; this.peak = peak; }
    }

    /**
     * T window [tStart,tStart+len) against P search [pSearchStart,pSearchStart+pSearch.length/SR).
     * Returns T-minus-P shift. Same code path as Borrow.lock (spec + topLags, peak gate 0.5).
     */
    static Lock alignOne(Correlator c, float[] tWin, double tStart, float[] pSearch, double pSearchStart) {
        if (c == null || tWin == null || pSearch == null) return new Lock(false, 0, 0);
        if (tWin.length < 6 * Track.SR || pSearch.length <= tWin.length) return new Lock(false, 0, 0);
        Correlator.Spec st = c.spec(Track.build(0, tWin, 32), null);
        Correlator.Spec sp = c.spec(Track.build(0, pSearch, 32), null);
        Correlator.Lag[] lags = c.topLags(st, sp, 3,
                (int) Math.min(Correlator.MIN_OVERLAP, 0.7 * tWin.length));
        if (lags.length == 0 || lags[0].peak < OneAheadBorrow.PEAK) return new Lock(false, 0, 0);
        double shift = (tStart - pSearchStart) + lags[0].lag / (double) Track.SR;
        if (shift < -SEARCH_S - 0.5 || shift > SEARCH_S + 0.5) return new Lock(false, 0, 0);
        return new Lock(true, shift, lags[0].peak);
    }

    /** Nominal 20 s starts on P clock: head at 35% of head, tail inside tail ending before dur-30. Null when no fit. */
    static double[] nominals(EpisodeFeatures p, double tDur) {
        if (p == null || p.head == null || p.tail == null) return null;
        double headLen = p.head.n / (double) Track.SR;
        // The P search spans [nom-8, nom+28]: it must sit inside the cached track.
        if (headLen < WIN_S + 2 * SEARCH_S) return null;
        double headNom = p.head.offset + HEAD_FRAC * headLen;
        headNom = Math.max(p.head.offset + SEARCH_S, Math.min(headNom, p.head.end() - WIN_S - SEARCH_S));
        double tailStart = p.tail.offset, tailLen = p.tail.n / (double) Track.SR;
        double pDur = p.duration > 0 ? p.duration : tailStart + tailLen;
        double limit = Math.min(pDur, tDur > 0 ? tDur : pDur) - TAIL_END_MARGIN_S - WIN_S;
        if (tailLen < WIN_S + 2 * SEARCH_S) return null;
        double tailNom = tailStart + HEAD_FRAC * tailLen;
        tailNom = Math.max(tailStart + SEARCH_S, Math.min(tailNom, limit));
        if (tailNom < tailStart + SEARCH_S || tailNom > limit) return null;
        if (tailNom + WIN_S > pDur - TAIL_END_MARGIN_S) return null;
        if (tailNom + WIN_S + SEARCH_S > p.tail.end()) return null;
        // Prefer windows where P has audio: slide +-10 s when the nominal is near-silent.
        headNom = withEnergy(p.head, headNom);
        tailNom = withEnergy(p.tail, tailNom);
        return new double[]{headNom, tailNom};
    }

    private static double withEnergy(Track t, double nom) {
        if (rms(slice(t, nom, WIN_S)) > RMS_FLOOR) return nom;
        for (double d : new double[]{-10, 10, -20, 20}) {
            double cand = nom + d;
            if (cand < t.offset + SEARCH_S || cand + WIN_S + SEARCH_S > t.end()) continue;
            if (rms(slice(t, cand, WIN_S)) > RMS_FLOOR) return cand;
        }
        return nom;
    }

    static float[] slice(Track t, double start, double len) {
        int n = (int) Math.round(len * Track.SR);
        float[] out = new float[Math.max(0, n)];
        int base = (int) Math.round((start - t.offset) * Track.SR);
        for (int i = 0; i < out.length; i++) {
            int j = base + i;
            out[i] = j >= 0 && j < t.n ? t.at(j) : 0f;
        }
        return out;
    }

    private static double rms(float[] x) {
        if (x == null || x.length == 0) return 0;
        double s = 0;
        for (float v : x) s += (double) v * v;
        return Math.sqrt(s / x.length);
    }

    /** Alignment decision over the two windows. Null means ALIGN FAILED (fallback to today's path). */
    public static final class Align {
        public final double headOff, tailOff, headAnchor, tailAnchor;
        public final boolean constant;
        public final double shift, drift;
        Align(double ho, double to, double ha, double ta, boolean c) {
            headOff = ho; tailOff = to; headAnchor = ha; tailAnchor = ta; constant = c;
            shift = (ho + to) / 2.0; drift = to - ho;
        }
    }

    static Align decide(Lock head, Lock tail, double headAnchor, double tailAnchor) {
        if (head == null || tail == null || !head.ok || !tail.ok) return null;
        double d = Math.abs(head.offset - tail.offset);
        if (d <= CONST_TOL_S) return new Align(head.offset, tail.offset, headAnchor, tailAnchor, true);
        if (d <= DRIFT_MAX_S) return new Align(head.offset, tail.offset, headAnchor, tailAnchor, false);
        return null;
    }

    /** Map one P-clock edge to T clock, then clamp to [0,durT]. */
    public static double map(double edgeP, Align a, double durT) {
        double shift = a.constant ? a.shift
                : a.headOff + (a.tailOff - a.headOff) * (edgeP - a.headAnchor)
                / Math.max(1e-9, a.tailAnchor - a.headAnchor);
        double v = edgeP + shift;
        if (v < 0) return 0;
        if (v > durT) return durT;
        return v;
    }

    /**
     * SP-50 intro-anchored windows (20 s each): W1 over the intro start
     * ({@code [start-8, start+12]}), W2 past the intro end ({@code [end+5, end+25]}).
     * Returns {@code [w1Start, w2Start]} (length {@link #WIN_S} each), or null for a bad span.
     * Pure.
     */
    static double[] introWindows(double introStart, double introEnd) {
        if (!(introEnd > introStart) || !Double.isFinite(introStart) || !Double.isFinite(introEnd)) return null;
        return new double[]{introStart - SEARCH_S, introEnd + 5.0};
    }

    /**
     * SP-50 clamped T windows (binding guard 1): W1 must start at or after 0, W2 must end
     * inside the read head. When either window cannot fit (an early intro under ~16 s, or a
     * late intro near the head end) the longer copy is refused: the caller keeps the 3 s gate.
     * Never zero-pads. Pure.
     */
    static boolean sp50WindowsFit(double w1Start, double w2Start, double headEnd) {
        if (!(headEnd > 0) || !Double.isFinite(headEnd)) return false;
        if (!(w1Start >= 0)) return false;
        return w2Start + WIN_S <= headEnd + SP50_FIT_EPS;
    }

    /**
     * SP-50 P-search fit (binding guard 1): the search {@code [nom-8, nom+28]} must sit inside
     * the stand-in head. Never zero-padded: a search past either end refuses the copy. Pure.
     */
    static boolean sp50SearchFit(double nom, Track head) {
        if (head == null) return false;
        double s0 = nom - SEARCH_S, s1 = nom + WIN_S + SEARCH_S;
        return s0 + SP50_FIT_EPS >= head.offset && s1 <= head.end() + SP50_FIT_EPS;
    }

    /**
     * SP-50 two-window decision (binding guard 1): both windows must align at the same constant
     * shift within {@link #CONST_TOL_S} (the {@link #DRIFT_MAX_S} bound is subsumed). Any drift is
     * refused: longer copies are never drift-interpolated. Null means ALIGN FAILED. Pure.
     */
    static Align sp50Decide(Lock w1, Lock w2, double anchor1, double anchor2) {
        Align a = decide(w1, w2, anchor1, anchor2);
        return (a != null && a.constant) ? a : null;
    }

    /**
     * SP-50 intro-only filter (binding guard 2): a stand-in whose duration differs by more than
     * 3 s may publish INTRO marks only. Credits from it are dropped, never mapped from the head
     * shift. Pure.
     */
    static boolean sp50KeepSegment(boolean capped, Detector.Segment s) {
        return !capped || s == null || "intro".equals(s.type);
    }

    /**
     * SP-50 evidence line for a capped stand-in decision (binding guard 6). Exact copies stay
     * quiet; every capped consideration logs exactly one line. Pure.
     */
    static String sp50Line(double durDiff, boolean w1, boolean w2, double shift, String action) {
        return String.format(java.util.Locale.US, "sp50 standin dur_diff=%.1f w1=%s w2=%s shift=%.3f action=%s",
                durDiff, w1 ? "ok" : "skip", w2 ? "ok" : "skip", shift, action);
    }
}

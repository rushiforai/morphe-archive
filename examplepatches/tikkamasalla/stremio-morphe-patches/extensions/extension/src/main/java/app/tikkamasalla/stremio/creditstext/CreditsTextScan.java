package app.tikkamasalla.stremio.creditstext;

import app.tikkamasalla.stremio.oneahead.OneAheadPlanner;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Step-2 scan: grab video keyframes across the detector's tail window and run the text
 * models on them, feeding the step-1 rule (same package: Box, CreditsRule, Lexicon, R6Rule
 * for the decision plus the pure-Java det/rec port DbPost, RotRect, ImageUtil, RecPre, Ctc,
 * all copied verbatim from
 * the credits-java1 study project, lib/src/main/java/credits/ with only the
 * package line changed; only the ONNX-session wrappers CreditsReader/Models and the
 * test-only Frame/StreamingReader are not copied — OrtBackend drives the sessions instead).
 *
 * <p>Search order is coarse from the end backwards (~4 s grid snapped to the container index:
 * MKV Cues, MP4 stss, via {@code Demuxer.KeyframeLog.fromIndex()} with NO extra full reads)
 * until credits evidence stops. Per frame (DemuxVideoEyes): ranged read of just that frame's
 * bytes through the existing ranged reader (quotas, pace, byte counters), single MediaCodec
 * for the scan (flush() between keyframes, background priority, software at or below 1080p,
 * one fallback to the other kind, never the playing player's decoder), downscale to height
 * 352, detection; recognition runs only where the decision needs words (see
 * {@link #needsWords}: layout/dark/aligned evidence, a small stacked card, or a large centred
 * card line) and then on at most {@link #MAX_REC_BOXES} boxes, because R6, the layout rule
 * and the guard all decide from boxes and picture statistics alone. Codec-specific data
 * comes from the container header (CodecPrivate avcC/hvcC) as Annex-B csd; VP9/AV1 need none.
 * All ceilings are constants below.
 */
public final class CreditsTextScan {
    private CreditsTextScan() {
    }

    /** Frame spacing over the tail window (step 1 measured at this grid). */
    public static final double STEP_SEC = 4.0;
    /** Hard ceilings: frames, bytes read, wall time. */
    public static final int MAX_FRAMES = 150;
    public static final long MAX_BYTES = 250L * 1024L * 1024L;
    public static final long MAX_WALL_MS = 6L * 60L * 1000L;
    /**
     * Java-heap proxy for the scan's device memory: ORT native heap runs ~64 MB on the TV
     * (keyframe-probe medians) plus frame and buffer allocations, so the low-memory gate
     * keeps this floor before opening sessions.
     */
    public static final long MEM_BYTES = 96L * 1024L * 1024L;
    /** Minimum day-budget left to start (a bounded 8 MB cluster scan plus the index reads). */
    public static final long MIN_START_BYTES = 8L * 1024L * 1024L;
    /** Detector frame height (multiple of 32; kfprobe ProbeUtil DST_H). */
    public static final int DOWN_H = 352;
    /** Backward search stops after this many consecutive frames with no evidence. */
    public static final int STOP_QUIET_FRAMES = 6;
    /** Per-frame evidence beyond boxes: the R6 dark-frame gate (score3b cR4). */
    public static final double DARK_MEAN = 40.0;
    public static final double DARK_STD = 25.0;
    /** A still-image credits card only counts this close to the end of the file. */
    public static final double CARD_WINDOW_SEC = 30.0;
    /** Signature difference at or below which two frames are the same still picture. */
    static final double CARD_STILL_DIFF = 3.0;
    /** A card box is small at or below this normalized height (credits body text). */
    static final double CARD_SMALL_H = 0.06;
    /** Max normalized width of a thin vertical credits column (e.g. CJK vertical staff lists). */
    static final double VERTICAL_SMALL_W = 0.05;
    /** Widest gap between the two frames of a card pair (3 grid steps: one missed frame). */
    static final double CARD_MAX_GAP_SEC = 12.0;
    /** Small boxes on one card frame that make a still pair a credits card. */
    static final int CARD_MIN_SMALL_BOXES = 4;
    /** Tail window (seconds before eof) where a static few-box R6 run is a card (0 restores old AUTO). */
    public static double r6CardWindowSec = CARD_WINDOW_SEC;
    /** Max boxes per frame on a static R6 dedication card. */
    public static int r6CardMaxBoxes = 3;
    /** Min fraction of boxes repeating in place (IoU >= 0.5) across frames of a static R6 card. */
    public static double r6CardSameFrac = 0.6;
    /** Boxes on one frame for it to count as text-heavy in the tail-run fallback. */
    static final int TAIL_RUN_MIN_BOXES = 8;
    /** Consecutive text-heavy frames that make a tail run. */
    static final int TAIL_RUN_MIN_FRAMES = 3;
    /** Widest gap inside a tail run (the R6 run gap: sparse keyframes stay one run). */
    static final double TAIL_RUN_MAX_GAP_SEC = 24.0;
    /** Minimum dense frames and span (seconds) for an early-ending dense roll (MIDROLL). */
    static final int MID_ROLL_MIN_FRAMES = 12;
    static final double MID_ROLL_MIN_SEC = 60.0;
    /** A T3/R6 answer this close to the end of the file is an end sliver, not a roll. */
    static final double TAIL_SLIVER_SEC = 10.0;
    /** Minimum moving/aligned small-box frames for a TAILRUN to auto-skip (0 restores old AUTO). */
    public static int tailRunMinRollFrames = 2;
    /** Maximum fraction of boxes repeating at the same position (IoU >= 0.5) on a rolling frame. */
    public static double tailRunMaxSameFrac = 0.5;

    /** Override for tests; defaults mirror the constants above. */
    public static final class Limits {
        public int maxFrames = MAX_FRAMES;
        public long maxBytes = MAX_BYTES;
        public long maxWallMs = MAX_WALL_MS;
        public int stopQuiet = STOP_QUIET_FRAMES;
        /** Every video keyframe time of the container index (ascending, seconds), or null. */
        public List<Double> keyframesAsc;
        /** Consecutive "no video range" failures after which the scan stops (0 = never). */
        public int maxNoRange = MAX_NO_RANGE;
        /** Skip interior-roll and disconnected-zone recognition when provably redundant. */
        boolean skipInteriorRec = true;
        /** SP-311: optional zero-decode end-credits bitrate cliff [start, end] (seconds), or NaN. */
        public double bitrateCliffSec = Double.NaN;
        public double bitrateCliffEndSec = Double.NaN;
    }

    /** Consecutive "no video range" failures that end the scan (each costs a cluster walk). */
    public static final int MAX_NO_RANGE = 3;
    /** Tolerance of the container lookup around a keyframe time (seconds). */
    public static final double KEYFRAME_TOL = 1.0;

    /** One frame's detection output (plain holder; no ONNX types). */
    public static final class Det {
        public double t;
        public final List<Box> boxes = new ArrayList<Box>();
        public double meanOut;
        public double stdOut;
        public long detMs;
        public long decodeMs;
        /** The 640x352 RGB frame (device only; fakes leave null). Dropped once its signature is taken. */
        public byte[] rgb;
        /** 8x8 outside-box luma signature (FrameStats), null when the frame carried no pixels. */
        public byte[] sig;
    }

    /**
     * Device or fake eyes: fetch bytes, decode, downscale, detect, recognize.
     * The fake replays recorded boxes/strings from step-1 fixtures (no models).
     */
    public interface Eyes {
        /** Ranged read + decode + downscale + detect one frame at tSec. */
        Det detect(double tSec) throws Exception;

        /** Recognize the detected boxes into out (ch + ko); returns recMs. Empty boxes: no-op. */
        long recognize(Det d, CreditsRule.RecFrame out) throws Exception;

        /** Body bytes read so far (drives the MAX_BYTES ceiling and counters). */
        long bytesRead();

        /** True when the job is no longer wanted: the scan stops with stop="cancelled". */
        boolean cancelled();

        /** Native heap peak in bytes, or -1 when unknown (device fills via Debug). */
        long peakNativeBytes();

        /** Why the scan must stop for lack of memory now (heap, native, device), else null. */
        default String lowMemoryReason() {
            return null;
        }
    }

    /** What one run did (start time or none, plus counters). */
    public static final class Result {
        public boolean found;
        public double startSec = Double.NaN;
        public String rule = "none";
        public int frames;
        public long bytes;
        public long decodeMs;
        public long detMs;
        public long recMs;
        public long peakNativeMB = -1;
        /** Provisional (not final eof) answers seen, for the early-stop proof. */
        public int provisional;
        public String stop = "";
        /** Next-episode preview card (same scan, tail zone): start or NaN. */
        public boolean previewFound;
        public double previewStartSec = Double.NaN;
        public String previewRule = "none";
        public String previewText = "";
        /** What the preview rule was given as the credits start and run end (card log line). */
        double cardCreditsStart = Double.NaN, cardRunEnd = Double.NaN;
        /**
         * The credits-over-story guard's answer for the text start (CreditsGuard.AUTO / MARK /
         * NONE; NONE when no text start or no picture statistics). With AUTO or MARK, startSec
         * has already moved to the guard's start (never earlier than the text start).
         */
        public int guardMode = CreditsGuard.NONE;
        /** The text start before the guard moved it (NaN when nothing was found). */
        public double overlayStartSec = Double.NaN;
        /** First frame of the non-story run (NaN when none) and the credits end the guard found. */
        public double rollStartSec = Double.NaN;
        public double endSec = Double.NaN;
        /** CR-28: a credits range ending at namesFromSec or later may be lengthened to namesEndSec (CreditsGuard.namesRun); NaN when none. */
        public double namesFromSec = Double.NaN, namesEndSec = Double.NaN;
        public String guardWhy = "";
        /** Still-image card answer: the guard is forced to MARK (button only, never AUTO). */
        public boolean cardOnly;
    }

    /**
     * Keyframe times in the tail window at ~STEP_SEC spacing, ascending. Pure function of the
     * container index: MKV Cues / MP4 stss times (microseconds) need no extra full reads.
     */
    public static List<Double> pickTimes(long[] keyframeUs, double durationSec) {
        double tailStart = Math.max(0, durationSec - OneAheadPlanner.tailSec(durationSec));
        List<Double> asc = new ArrayList<Double>();
        if (keyframeUs != null) {
            long[] ks = keyframeUs.clone();
            java.util.Arrays.sort(ks);
            for (long k : ks) {
                double t = k / 1e6;
                if (t >= tailStart && t <= durationSec) {
                    asc.add(t);
                }
            }
        }
        List<Double> out = new ArrayList<Double>();
        double last = Double.NaN;
        for (double t : asc) {
            if (out.isEmpty() || t - last >= STEP_SEC - 1e-6) {
                out.add(t);
                last = t;
            }
        }
        return out;
    }

    /** Short single-line exception text for the skip log, capped at 120 chars. */
    static String shortMsg(Throwable e) {
        String m = String.valueOf(e.getMessage()).replace((char) 13, (char) 32).replace((char) 10, (char) 32);
        return m.length() > 120 ? m.substring(0, 120) : m;
    }

    /** Boxes sent to recognition on one frame (device cost ~1.5 s per box). */
    public static final int MAX_REC_BOXES = 3;

    /**
     * True when words can change the decision for this frame. Everything else the decision
     * uses (R6 alignment/dark gate, the layout rule, the guard) reads boxes and picture
     * statistics only, so a frame failing every test below keeps an empty RecFrame: its
     * lex/thanks/namecard flags stay false, which is the safe direction (no anchor, no run).
     * The tests: layout or dark evidence; an aligned multi-row non-subtitle arrangement
     * (bright or two-column rolls the layout rule misses, and credits before 88% of the
     * file where layoutHit is off); a 2-3 box card with a line above the subtitle zone;
     * or a large centred line (next-episode card / heading).
     */
    static boolean needsWords(Det d, double durationSec) {
        if (d.boxes.isEmpty()) {
            return false;
        }
        if (cheapEvidence(d, durationSec)) {
            return true;
        }
        if (d.boxes.size() >= 3) {
            List<Double> ts = new ArrayList<Double>();
            ts.add(d.t);
            List<List<Box>> bx = new ArrayList<List<Box>>();
            bx.add(d.boxes);
            List<double[]> gs = new ArrayList<double[]>();
            gs.add(new double[]{d.meanOut, d.stdOut});
            R6Rule.F f = R6Rule.feats(ts, bx, gs).get(0);
            if (f.aligned && !f.veto) {
                return true;
            }
        }
        if (d.boxes.size() >= 2 && d.boxes.size() <= 3) {
            for (Box b : d.boxes) {
                if ((b.y0 + b.y1) / 2.0 < 0.72) {
                    return true;
                }
            }
        }
        // CR-15d: bright 2-column or scattered >=4-box tail credits (common in Japanese/Chinese
        // anime endings) can miss both layoutHit (tall/unaligned boxes) and R6 alignedSpec.
        // Require >=2 distinct rows above the subtitle zone inside the 88% tail.
        if (durationSec > 0 && d.t >= 0.88 * durationSec && d.boxes.size() >= 4) {
            double firstY = Double.NaN;
            for (Box b : d.boxes) {
                double cy = (b.y0 + b.y1) / 2.0;
                if (cy >= 0.72) continue;
                if (Double.isNaN(firstY)) {
                    firstY = cy;
                } else if (Math.abs(cy - firstY) > 0.02) {
                    return true;
                }
            }
        }
        for (Box b : d.boxes) {
            if (PreviewCard.largeCentred(b)) {
                return true;
            }
        }
        return false;
    }

    /** Preview-zone variant: the card is usually the only text, so small frames count too. */
    static boolean previewNeedsWords(Det d, double durationSec) {
        return !d.boxes.isEmpty() && (needsWords(d, durationSec) || d.boxes.size() <= 3);
    }

    /**
     * The boxes worth recognising on one frame.
     *
     * <p>CR-15c2 box-pick rule (review of c1): reading order (top line first,
     * left first in a row) inside each zone partition, at most MAX_REC_BOXES,
     * with the largest centred card line kept when present (PreviewCard preview /
     * heading). Subtitle-zone boxes fill leftover slots only when fewer
     * non-subtitle boxes exist. Area-descending was reverted: it systematically
     * evicted the narrow thanks/veto headers and role-token lines the safety
     * and targeting logic reads. Since every non-subtitle cy &lt; 0.75 sorts
     * before every subtitle cy, partition + reading-order equals overall
     * reading-order, so fixture replays keep today's selection exactly.
     *
     * <p>Per-path recognition budgets (review point 5): the coarse loop
     * recognizes inline only where needsWords/nearEvidence holds; post-lock
     * wantsWords frames defer (DEFER_R6/LAY/BRIDGE/TIE) for
     * backfillBridge/resolveDeferred (pool-bounded iteration, latest run
     * first, early exit on a validated run with no deferred left); the bracket
     * refinement (:1895 site) is EXEMPT and keeps its own &lt;=4 decode budget;
     * preview refill recognizes only previewNeedsWords frames (zone width
     * caps it at ~120 frames). There is no global "&lt;=2 per scan" bound.
     */
    static List<Box> pickRecBoxes(List<Box> boxes) {
        List<Box> nonSub = new ArrayList<Box>();
        List<Box> sub = new ArrayList<Box>();
        for (Box b : boxes) {
            if (b.cy() < 0.75) {
                nonSub.add(b);
            } else {
                sub.add(b);
            }
        }
        java.util.Comparator<Box> byReadingOrder = new java.util.Comparator<Box>() {
            @Override
            public int compare(Box a, Box b) {
                // CR-15c2: pure reading order (pre-CR-15 comparator). Area
                // ordering evicted narrow veto/role lines on every show.
                int c = Double.compare((a.y0 + a.y1) / 2.0, (b.y0 + b.y1) / 2.0);
                return c != 0 ? c : Double.compare(a.x0, b.x0);
            }
        };
        Collections.sort(nonSub, byReadingOrder);
        Collections.sort(sub, byReadingOrder);
        List<Box> out = new ArrayList<Box>();
        for (Box b : nonSub) {
            if (out.size() >= MAX_REC_BOXES) {
                break;
            }
            out.add(b);
        }
        for (Box b : sub) {
            if (out.size() >= MAX_REC_BOXES) {
                break;
            }
            out.add(b);
        }
        Box card = null;
        for (Box b : boxes) {
            if (PreviewCard.largeCentred(b)
                    && (card == null || b.y1 - b.y0 > card.y1 - card.y0)) {
                card = b;
            }
        }
        if (card != null && !out.contains(card)) {
            if (out.size() >= MAX_REC_BOXES) {
                out.set(out.size() - 1, card);
            } else {
                out.add(card);
            }
        }
        return out;
    }

    static double boxArea(Box b) {
        return Math.max(0.0, b.x1 - b.x0) * Math.max(0.0, b.y1 - b.y0);
    }

    static long qArea(double a) {
        return Math.round(a * 1e9);
    }

    /** Remove and return the Rec for {@code want} (identity first, then geometry), or null. */
    private static CreditsRule.Rec takeRec(List<CreditsRule.Rec> recs, Box want) {
        for (int i = 0; i < recs.size(); i++) {
            if (recs.get(i).box == want) {
                return recs.remove(i);
            }
        }
        for (int i = 0; i < recs.size(); i++) {
            CreditsRule.Rec r = recs.get(i);
            if (r.box != null && r.box.x0 == want.x0 && r.box.y0 == want.y0
                    && r.box.x1 == want.x1 && r.box.y1 == want.y1) {
                return recs.remove(i);
            }
        }
        return null;
    }

    /**
     * Recognise at most MAX_REC_BOXES boxes of {@code d} into {@code out}, aligned to all
     * of the frame's boxes (empty text where a box was not recognised). Det.boxes is
     * restored even when recognition throws.
     */
    static long recognizeCapped(Eyes eyes, Det d, CreditsRule.RecFrame out) throws Exception {
        if (d.boxes.isEmpty()) {
            return 0;
        }
        List<Box> all = new ArrayList<Box>(d.boxes);
        List<Box> pick = pickRecBoxes(all);
        long ms;
        try {
            d.boxes.clear();
            d.boxes.addAll(pick);
            ms = eyes.recognize(d, out);
        } finally {
            d.boxes.clear();
            d.boxes.addAll(all);
        }
        List<CreditsRule.Rec> ch = new ArrayList<CreditsRule.Rec>(out.ch);
        List<CreditsRule.Rec> ko = new ArrayList<CreditsRule.Rec>(out.ko);
        out.ch.clear();
        out.ko.clear();
        for (Box b : all) {
            CreditsRule.Rec c = takeRec(ch, b);
            out.ch.add(new CreditsRule.Rec(b, c == null || c.text == null ? "" : c.text));
            CreditsRule.Rec k = takeRec(ko, b);
            out.ko.add(new CreditsRule.Rec(b, k == null || k.text == null ? "" : k.text));
        }
        return ms;
    }

    /** Frame carries credits evidence without any recognition (layout rule or dark R6 frame). */
    static boolean cheapEvidence(Det d, double durationSec) {
        if (!d.boxes.isEmpty()) {
            List<double[]> flat = new ArrayList<double[]>();
            for (Box b : d.boxes) {
                flat.add(new double[]{b.x0, b.y0, b.x1, b.y1});
            }
            if (CreditsRule.layoutHit(flat, d.t, durationSec, CreditsRule.HF)) {
                return true;
            }
        }
        return d.meanOut < DARK_MEAN && d.stdOut < DARK_STD;
    }

    /**
     * 2 s-grid times in [zoneStart, eof] missing from the coarse pass (within 1 s of an
     * existing frame counts as covered). Pure, for tests.
     */
    static List<Double> previewRefillTimes(List<Double> haveAsc, double zoneStart,
                                           double eof) {
        return previewRefillTimes(haveAsc, zoneStart, eof, null);
    }

    /**
     * Same, over the container's keyframe index when it is known: a grid time is replaced by
     * the real keyframe within 1 s of it (no keyframe there: no request, because a lookup for a
     * time between keyframes walks clusters at 4 KB per request, about 17 s on the Streamer),
     * and nothing past the last keyframe is asked for. Null index: the plain grid.
     */
    static List<Double> previewRefillTimes(List<Double> haveAsc, double zoneStart,
                                           double eof, List<Double> keyframesAsc) {
        List<Double> out = new ArrayList<Double>();
        double lastKf = lastKeyframe(keyframesAsc);
        for (double t = zoneStart; t <= eof + 1e-9; t += PreviewCard.REFINE_SEC) {
            if (near(haveAsc, t)) {
                continue;
            }
            double use = t;
            if (keyframesAsc != null) {
                use = nearestKeyframe(keyframesAsc, t);
                if (Double.isNaN(use) || near(haveAsc, use) || out.contains(use)) {
                    continue;
                }
            }
            if (!pastLastKeyframe(use, lastKf)) {
                out.add(use);
            }
        }
        return out;
    }

    private static boolean near(List<Double> have, double t) {
        for (double h : have) {
            if (Math.abs(h - t) < 1.0) {
                return true;
            }
        }
        return false;
    }

    /** Index keyframe closest to t within KEYFRAME_TOL, else NaN. */
    static double nearestKeyframe(List<Double> keyframesAsc, double t) {
        double best = Double.NaN;
        for (double k : keyframesAsc) {
            if (Math.abs(k - t) <= KEYFRAME_TOL
                    && (Double.isNaN(best) || Math.abs(k - t) < Math.abs(best - t))) {
                best = k;
            }
        }
        return best;
    }

    /** Last keyframe time of an ascending index, NaN when none. */
    static double lastKeyframe(List<Double> keyframesAsc) {
        return keyframesAsc == null || keyframesAsc.isEmpty() ? Double.NaN
                : keyframesAsc.get(keyframesAsc.size() - 1);
    }

    /** True when t lies beyond the last keyframe (plus the lookup tolerance): nothing to decode. */
    static boolean pastLastKeyframe(double t, double lastKf) {
        return !Double.isNaN(lastKf) && t > lastKf + KEYFRAME_TOL;
    }

    /**
     * Before every frame: memory that shrank mid-scan ends the run at once with one log line.
     * CANCELLED so the runner stores nothing and the scan may run again later.
     */
    static void checkMemory(Eyes eyes, DemuxLog log) throws DemuxException {
        String why = eyes.lowMemoryReason();
        if (why != null) {
            if (log != null) {
                log.log("credits-text abort reason=low-memory " + why);
            }
            throw new DemuxException(DemuxException.Kind.CANCELLED, "low-memory " + why);
        }
    }

    /** One line per frame: where the time went (decode, detection, recognition, boxes). */
    static void frameTiming(DemuxLog log, Det d, long recMs) {
        if (log != null) {
            log.log("credits-text frame t=" + d.t + " decMs=" + d.decodeMs + " detMs=" + d.detMs
                    + " recMs=" + recMs + " boxes=" + d.boxes.size());
        }
    }

    /**
     * After recognition (which reads {@code d.rgb}): take the frame's signature outside the
     * detected boxes, log the one per-frame picture line the guard replays from, and drop the
     * 640x352 RGB so the scan no longer holds up to 150 of them. Never throws.
     */
    static void takePicture(Det d, DemuxLog log, List<Double> sortedKf) {
        try {
            d.sig = FrameStats.signature(d, OrtBackend.DET_W, OrtBackend.DET_H);
            d.rgb = null;
            if (log != null) {
                log.log(FrameStats.logLine(d.t, kfGap(sortedKf, d.t), d.boxes.size(), d.meanOut,
                        d.stdOut, d.sig));
            }
        } catch (RuntimeException bad) {
            d.sig = null; // the guard treats a frame without a signature as uncomparable
        }
    }

    /** Seconds from the previous keyframe of the container index to t, NaN when unknown. */
    static double kfGap(List<Double> kfAsc, double t) {
        if (kfAsc == null || kfAsc.isEmpty()) {
            return Double.NaN;
        }
        int lo = 0, hi = kfAsc.size() - 1, best = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (kfAsc.get(mid) < t - 1e-6) {
                best = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return best < 0 ? Double.NaN : t - kfAsc.get(best);
    }

    /** Fills the guard fields of {@code out} from the scanned frames and the text start; logs the decision. */
    static void applyGuard(Result out, List<Det> detsAsc, double durationSec, DemuxLog log) {
        applyGuard(out, detsAsc, detsAsc, null, durationSec, log);
    }

    /** CR-28: {@code allAsc} (the preview refill's frames too) and the keyframe index say where the names were last seen. */
    static void applyGuard(Result out, List<Det> detsAsc, List<Det> allAsc, List<Double> keyframesAsc, double durationSec, DemuxLog log) {
        out.overlayStartSec = out.found ? out.startSec : Double.NaN;
        if (!out.found || !Double.isFinite(out.startSec)) {
            return;
        }
        double endCap = Double.isFinite(out.endSec) && out.endSec > out.startSec
                ? Math.min(durationSec, out.endSec) : durationSec;
        if (out.cardOnly) {
            // Still-image card: a button only, never an automatic skip, and the start
            // stays on the card (the guard would trim it inward or promote a roll).
            out.guardMode = CreditsGuard.MARK;
            out.guardWhy = "still-card";
            out.endSec = endCap;
            if (log != null) {
                log.log("credits-text guard textStart=" + out.overlayStartSec + " eof=" + durationSec
                        + " mode=MARK gstart=" + out.startSec + " roll=NaN end=" + out.endSec
                        + " why=still-card");
            }
            return;
        }
        try {
            List<CreditsGuard.Frame> gf = guardFrames(detsAsc, endCap);
            CreditsGuard.Decision g = CreditsGuard.decide(gf, out.startSec, endCap,
                    new CreditsGuard.Params());
            out.guardMode = g.mode;
            out.rollStartSec = g.rollStartSec;
            out.endSec = g.endSec;
            out.guardWhy = g.why;
            if (g.mode != CreditsGuard.NONE) {
                out.startSec = g.startSec;
            }
            if (log != null) {
                log.log("credits-text guard textStart=" + out.overlayStartSec + " eof=" + durationSec
                        + " mode=" + (g.mode == CreditsGuard.AUTO ? "AUTO"
                                : g.mode == CreditsGuard.MARK ? "MARK" : "NONE")
                        + " gstart=" + g.startSec + " roll=" + g.rollStartSec + " end=" + g.endSec
                        + " why=" + g.why);
            }
            double[] names = g.mode == CreditsGuard.NONE ? null : CreditsGuard.namesRun(guardFrames(allAsc, durationSec),
                    out.overlayStartSec, g.endSec, durationSec, keyframesAsc, new CreditsGuard.Params());
            if (names != null) {
                out.namesFromSec = names[0];
                out.namesEndSec = names[1];
            }
            if (log != null) log.log("credits-text names seen=" + out.namesFromSec + "-" + out.namesEndSec + " eof=" + durationSec);
        } catch (RuntimeException bad) {
            out.guardMode = CreditsGuard.NONE; // the guard never breaks the credits answer
        }
    }

    /** The scanned frames up to {@code cap} as the guard sees them. */
    private static List<CreditsGuard.Frame> guardFrames(List<Det> detsAsc, double cap) {
        List<CreditsGuard.Frame> gf = new ArrayList<CreditsGuard.Frame>();
        Det prevDense = null;
        for (Det x : detsAsc) {
            if (x.t <= cap + 1e-6) {
                boolean dense = isDenseCreditsFrame(x);
                boolean moved = dense && prevDense != null
                        && sameBoxFrac(prevDense.boxes, x.boxes) <= tailRunMaxSameFrac;
                if (dense) {
                    prevDense = x;
                }
                gf.add(new CreditsGuard.Frame(x.t, x.boxes.size(), x.meanOut, x.stdOut, x.sig,
                        dense, moved));
            }
        }
        return gf;
    }

    /** A hardware decoder that would not start or gave no first frame: the scan ends. */
    static boolean isDecoderBusy(Exception e) {
        return e instanceof DemuxException
                && ((DemuxException) e).kind == DemuxException.Kind.CANCELLED
                && String.valueOf(e.getMessage()).contains("decoder-busy");
    }

    static void abortBusy(Exception e, DemuxLog log) throws DemuxException {
        if (log != null) {
            log.log("credits-text abort reason=decoder-busy");
        }
        throw (DemuxException) e;
    }

    static boolean isNoRange(Exception e) {
        return String.valueOf(e.getMessage()).contains("no video range");
    }

    /** Zone start for refinement: after the credits run end when credits were found
     * (else after the credits start, else the last 240 s), never before the last 240 s.
     * When no credits were found, clamped to max(0.85*eof, eof-122). */
    static double previewZoneStart(List<Det> detsAsc, List<CreditsRule.RecFrame> recsAsc,
                                   double eof, String episodeId,
                                   Map<String, Double> medians) {
        double zs = eof - PreviewCard.LAST_NO_CREDITS_SEC;
        Result p = decide(detsAsc, recsAsc, eof, episodeId, medians);
        if (!p.found) {
            double cap = Math.max(0.85 * eof, eof - PreviewCard.MAX_LEN_SEC - PreviewCard.PAD_SEC);
            if (cap > zs) {
                zs = cap;
            }
            return zs;
        }
        double anchor = "TAILRUN".equals(p.rule) ? p.startSec
                : previewRunEnd(detsAsc, recsAsc, eof, p.rule, episodeId, medians);
        if (!Double.isFinite(anchor) && Double.isFinite(p.startSec)) {
            anchor = p.startSec;
        }
        if (Double.isFinite(anchor) && anchor > zs) {
            zs = anchor;
        }
        return zs;
    }

    /** Fill the preview zone to 2 s spacing (same ceilings and error tolerance as the
     * coarse pass); results land in got/recs for the final decide. */
    static void refinePreviewZone(List<Det> got, List<CreditsRule.RecFrame> recs,
                                  double durationSec, String episodeId,
                                  Map<String, Double> medians, Eyes eyes, Limits lim,
                                  DemuxLog log, Result out, long wall0) throws Exception {
        List<Det> asc = new ArrayList<Det>(got);
        Collections.sort(asc, (a, b) -> Double.compare(a.t, b.t));
        List<CreditsRule.RecFrame> rasc = new ArrayList<CreditsRule.RecFrame>(recs);
        Collections.sort(rasc, (a, b) -> Double.compare(a.t, b.t));
        double zs = previewZoneStart(asc, rasc, durationSec, episodeId, medians);
        List<Double> have = new ArrayList<Double>();
        for (Det d : asc) {
            have.add(d.t);
        }
        int noRange = 0;
        for (double t : previewRefillTimes(have, zs, durationSec, lim.keyframesAsc)) {
            if (eyes.cancelled()) {
                out.stop = "cancelled";
                break;
            }
            if (got.size() >= lim.maxFrames) {
                out.stop = "frames";
                break;
            }
            if (eyes.bytesRead() > lim.maxBytes) {
                out.stop = "bytes";
                break;
            }
            if (System.currentTimeMillis() - wall0 > lim.maxWallMs) {
                out.stop = "wall";
                break;
            }
            checkMemory(eyes, log);
            Det d;
            try {
                d = eyes.detect(t);
            } catch (Exception e) {
                if (isDecoderBusy(e)) {
                    abortBusy(e, log);
                }
                if (log != null) {
                    log.log("credits-text skip t=" + t + " err=" + e.getClass().getSimpleName()
                            + " msg=" + shortMsg(e));
                }
                if (isNoRange(e) && lim.maxNoRange > 0 && ++noRange >= lim.maxNoRange) {
                    out.stop = "no-range";
                    break;
                }
                continue;
            }
            noRange = 0;
            out.frames++;
            out.detMs += d.detMs;
            out.decodeMs += d.decodeMs;
            CreditsRule.RecFrame rf = new CreditsRule.RecFrame();
            rf.t = d.t;
            long rec = 0;
            if (previewNeedsWords(d, durationSec)) {
                rec = recognizeCapped(eyes, d, rf);
                out.recMs += rec;
            }
            frameTiming(log, d, rec);
            takePicture(d, log, lim.keyframesAsc);
            got.add(d);
            recs.add(rf);
        }
    }

    /** Rule-only decision mirroring step-1 CreditsReader.decide (T3 + single-episode R6, T4 min). */
    public static Result decide(List<Det> dets, List<CreditsRule.RecFrame> recs,
                                double eof, String episodeId, Map<String, Double> r6SeasonMedianByEp) {
        Result r = new Result();
        List<double[]> boxRows = new ArrayList<double[]>();
        List<Double> means = new ArrayList<Double>();
        for (Det d : dets) {
            double[] flat = new double[d.boxes.size() * 4];
            for (int i = 0; i < d.boxes.size(); i++) {
                Box b = d.boxes.get(i);
                flat[i * 4] = b.x0;
                flat[i * 4 + 1] = b.y0;
                flat[i * 4 + 2] = b.x1;
                flat[i * 4 + 3] = b.y1;
            }
            boxRows.add(flat);
            means.add(d.meanOut);
        }
        List<CreditsRule.Feat> feats = CreditsRule.buildFeats(recs, boxRows, means, eof);
        CreditsRule.Pred t3Std = CreditsRule.predictT3Std(feats, eof);
        CreditsRule.Pred t3 = CreditsRule.predictT3(feats, eof);
        List<Double> ts = new ArrayList<Double>();
        List<List<Box>> bx = new ArrayList<List<Box>>();
        List<double[]> gs = new ArrayList<double[]>();
        for (Det d : dets) {
            ts.add(d.t);
            bx.add(d.boxes);
            gs.add(new double[]{d.meanOut, d.stdOut});
        }
        double[] r4 = R6Rule.longestReach(R6Rule.feats(ts, bx, gs));
        CreditsRule.Pred r6 = null;
        if (r4 != null) {
            boolean ok = true;
            Double med = r6SeasonMedianByEp == null || episodeId == null ? null
                    : r6SeasonMedianByEp.get(episodeId);
            if (med != null && !med.isNaN() && med > 0) {
                double dur = r4[1] - r4[0];
                if (Math.abs(dur - med) / med > 0.20) {
                    ok = false;
                }
                if (Math.abs(r4[0] - (eof - med)) > 15.0) {
                    ok = false;
                }
            }
            if (ok) {
                r6 = new CreditsRule.Pred(r4[0], r4[1]);
            }
        }
        CreditsRule.Pred t4 = CreditsRule.combineT4(t3, r6, eof);
        Double tailRun = tailRunStart(dets, recs, eof);
        // A declared next-episode preview explains the tail text: the run is the
        // preview, not the credits, and the preview path keeps its answer.
        if (tailRun != null && PreviewCard.decide(previewFrames(recs), Double.NaN,
                Double.NaN, eof) != null) {
            tailRun = null;
        }
        double[] midRoll = midRollSpan(dets, recs, eof);
        if (midRoll != null && (tailRun == null || midRoll[0] < tailRun - 1e-6)
                && (t4 == null || (midRoll[0] < t4.start && eof - t4.start <= TAIL_SLIVER_SEC))) {
            // An early-ending dense roll (>= 60 s) precedes any short preview text
            // run or end sliver at the tail: report the real roll, not the tail.
            r.found = true;
            r.startSec = midRoll[0];
            r.endSec = midRoll[1];
            r.rule = "MIDROLL";
            r.cardOnly = !tailRunRolls(dets, recs, midRoll[0], midRoll[1]);
            fillPreview(r, dets, recs, Double.NaN, Double.NaN, eof);
            return r;
        }
        boolean cjkOnlyT4 = t4 != null && t3Std == null && r6 == null;
        if (tailRun != null && (t4 == null
                || (tailRun < t4.start && eof - t4.start <= TAIL_SLIVER_SEC)
                || (cjkOnlyT4 && tailRun <= t4.start + 1e-6 && tailRunRolls(dets, recs, tailRun)))) {
            // Bright rolling credits are invisible to R6 (its cR4 gate needs a dark
            // frame) and may give T3 no lexicon anchor, so all that survives is an
            // end sliver or nothing. A sustained text-heavy run ending near the end
            // of the file is the credits: start at its first frame. The guard still
            // decides automatic vs button-only, unchanged.
            r.found = true;
            r.startSec = tailRun;
            r.rule = "TAILRUN";
            r.cardOnly = !tailRunRolls(dets, recs, tailRun);
            fillPreview(r, dets, recs, tailRun, previewRunEnd(dets, recs, eof,
                    "TAILRUN", episodeId, r6SeasonMedianByEp), eof);
            return r;
        }
        if (t4 == null) {
            Double card = cardStart(dets, recs, eof);
            if (card != null) {
                r.found = true;
                r.startSec = card;
                r.rule = "CARD";
                r.cardOnly = true;
                fillPreview(r, dets, recs, card, previewRunEnd(dets, recs, eof,
                    "CARD", episodeId, r6SeasonMedianByEp), eof);
                return r;
            }
            fillPreview(r, dets, recs, Double.NaN, Double.NaN, eof);
            return r;
        }
        r.found = true;
        r.startSec = t4.start;
        r.rule = (r6 != null && (t3 == null || r6.start <= t3.start)) ? "R6" : "T3";
        if (t3 == null && r6 != null && r6DedicationCard(dets, recs, r6.start, eof)) {
            r.cardOnly = true;
        }
        fillPreview(r, dets, recs, t4.start, previewRunEnd(dets, recs, eof,
                r.rule, episodeId, r6SeasonMedianByEp), eof);
        return r;
    }

    /**
     * Start of a tail text run, or null: at least TAIL_RUN_MIN_FRAMES consecutive
     * scanned frames (ascending, gaps at most TAIL_RUN_MAX_GAP_SEC) carrying at
     * least TAIL_RUN_MIN_BOXES text boxes each, with the last one inside the last
     * CARD_WINDOW_SEC before eof. Pure box counts: no recognition, no picture
     * statistics. A run ending earlier is story text, not credits. A recognised
     * next-episode preview card frame is not heavy: the preview tail belongs to
     * the preview path, not to the credits.
     */
    static Double tailRunStart(List<Det> detsAsc, List<CreditsRule.RecFrame> recsAsc,
                               double eof) {
        double[] span = tailRunSpan(detsAsc, recsAsc, eof);
        return span == null ? null : span[0];
    }

    /**
     * Start and end {startSec, lastHeavySec} of the latest qualifying tail text run
     * (same walk as tailRunStart), or null. The end is the last connected heavy
     * non-preview frame: a lone heavy frame past the run is story text, not credits,
     * and must not advance the preview zone.
     */
    static double[] tailRunSpan(List<Det> detsAsc, List<CreditsRule.RecFrame> recsAsc,
                                double eof) {
        if (detsAsc == null || !(eof > 0)) {
            return null;
        }
        double[] found = null;
        int runLen = 0, sparseSinceLast = 0;
        double runStart = Double.NaN, lastHeavyT = Double.NaN;
        for (Det d : detsAsc) {
            boolean preview = isPreviewFrame(recAt(recsAsc, d.t));
            boolean heavy = !preview && d.boxes.size() >= TAIL_RUN_MIN_BOXES;
            if (heavy) {
                if (runLen > 0) {
                    double gap = d.t - lastHeavyT;
                    if (gap <= TAIL_RUN_MAX_GAP_SEC
                            && (sparseSinceLast <= 1 || gap <= TAIL_SLIVER_SEC)) {
                        lastHeavyT = d.t;
                        runLen++;
                        sparseSinceLast = 0;
                        continue;
                    }
                    if (runLen >= TAIL_RUN_MIN_FRAMES && eof - lastHeavyT <= CARD_WINDOW_SEC) {
                        found = new double[]{runStart, lastHeavyT};
                    }
                }
                runStart = d.t;
                lastHeavyT = d.t;
                runLen = 1;
                sparseSinceLast = 0;
            } else if (preview) {
                if (runLen >= TAIL_RUN_MIN_FRAMES && eof - lastHeavyT <= CARD_WINDOW_SEC) {
                    found = new double[]{runStart, lastHeavyT};
                }
                runLen = 0;
                sparseSinceLast = 0;
            } else if (runLen > 0) {
                sparseSinceLast++;
            }
        }
        if (runLen >= TAIL_RUN_MIN_FRAMES && eof - lastHeavyT <= CARD_WINDOW_SEC) {
            found = new double[]{runStart, lastHeavyT};
        }
        return found;
    }

    static boolean tailRunRolls(List<Det> detsAsc, List<CreditsRule.RecFrame> recsAsc,
                                double fromSec) {
        return tailRunRolls(detsAsc, recsAsc, fromSec, Double.POSITIVE_INFINITY);
    }

    static boolean tailRunRolls(List<Det> detsAsc, List<CreditsRule.RecFrame> recsAsc,
                                double fromSec, double toSec) {
        if (tailRunMinRollFrames <= 0) {
            return true;
        }
        int rollFrames = 0;
        Det prev = null;
        for (Det d : detsAsc) {
            if (d.t < fromSec - 1e-6 || d.t > toSec + 1e-6 || d.boxes.size() < TAIL_RUN_MIN_BOXES) {
                continue;
            }
            if (hasLexLine(recAt(recsAsc, d.t))) {
                return true;
            }
            boolean moved = prev != null && sameBoxFrac(prev.boxes, d.boxes) <= tailRunMaxSameFrac;
            if (isDenseCreditsFrame(d) && moved) {
                rollFrames++;
            }
            prev = d;
        }
        return rollFrames >= tailRunMinRollFrames;
    }

    /**
     * True when a frame carries dense structured credits typography (not sparse story overlay,
     * not big signs/chat, not bottom-only subtitles): at least TAIL_RUN_MIN_BOXES boxes, not
     * vetoed as bottom subtitles, and either horizontal small aligned multi-row text above
     * the bottom subtitle band (y0 < 0.75) or thin vertical Y-aligned multi-column text
     * above that band.
     */
    static boolean isDenseCreditsFrame(Det d) {
        if (d == null || d.boxes.size() < TAIL_RUN_MIN_BOXES) {
            return false;
        }
        List<Box> upper = new ArrayList<Box>();
        int upperSmall = 0;
        for (Box b : d.boxes) {
            if (b.y0 < 0.75) {
                upper.add(b);
                if (b.y1 - b.y0 <= CARD_SMALL_H) {
                    upperSmall++;
                }
            }
        }
        if (upper.size() < CARD_MIN_SMALL_BOXES) {
            return false;
        }
        List<Double> ts = Collections.singletonList(d.t);
        List<double[]> gs = Collections.singletonList(new double[]{d.meanOut, d.stdOut});
        if (R6Rule.feats(ts, Collections.singletonList(d.boxes), gs).get(0).veto) {
            return false;
        }
        R6Rule.F fUp = R6Rule.feats(ts, Collections.singletonList(upper), gs).get(0);
        if (upperSmall >= CARD_MIN_SMALL_BOXES && fUp.aligned && fUp.nrows >= 2) {
            return true;
        }
        return isVerticalCreditsFrame(d);
    }

    /** Thin vertical credit columns over bright or dark footage (e.g. CJK vertical staff
     * lists): genuinely tall boxes above the subtitle band (y0 < 0.75, true pixel aspect
     * at least 2:1 and at least 0.08 tall), X-aligned across 2+ Y rows after transposing.
     * The pixel-aspect, height and band gates keep single-line horizontal words
     * (subtitles, captions) out: on 16:9 the old normalized h >= w * 1.5 test admitted
     * boxes wider than tall in pixels. */
    static boolean isVerticalCreditsFrame(Det d) {
        List<double[]> vert = new ArrayList<double[]>();
        for (Box b : d.boxes) {
            double w = b.x1 - b.x0;
            double h = b.y1 - b.y0;
            if (b.y0 < 0.75 && w > 0 && w <= VERTICAL_SMALL_W && h >= w * 1.5 && h <= 0.85
                    && h * R6Rule.REF_H >= w * R6Rule.REF_W * 2.0 && h >= 0.08) {
                vert.add(new double[]{b.y0 * R6Rule.REF_W, b.x0 * R6Rule.REF_H,
                        b.y1 * R6Rule.REF_W, b.x1 * R6Rule.REF_H});
            }
        }
        return vert.size() >= CARD_MIN_SMALL_BOXES && R6Rule.alignedSpec(vert);
    }

    /**
     * Start and end [startSec, endSec] of a long dense text roll that ends before the end of
     * the file (MIDROLL), or null: at least MID_ROLL_MIN_FRAMES scanned frames carrying at
     * least TAIL_RUN_MIN_BOXES boxes each, spanning at least MID_ROLL_MIN_SEC from first to
     * last dense frame, tolerant of single sparse frames inside the run, bounded on both sides
     * by scanned frames without dense text.
     */
    static double[] midRollSpan(List<Det> detsAsc, List<CreditsRule.RecFrame> recsAsc,
                                double eof) {
        if (detsAsc == null || detsAsc.size() < 3 || !(eof > 0)) {
            return null;
        }
        int n = detsAsc.size();
        boolean[] heavy = new boolean[n];
        boolean[] preview = new boolean[n];
        for (int i = 0; i < n; i++) {
            Det d = detsAsc.get(i);
            preview[i] = isPreviewFrame(recAt(recsAsc, d.t));
            heavy[i] = !preview[i] && d.boxes.size() >= TAIL_RUN_MIN_BOXES;
        }
        double[] found = null;
        int firstIdx = -1, lastIdx = -1, denseCount = 0, sparseSinceLast = 0;
        for (int i = 0; i < n; i++) {
            Det d = detsAsc.get(i);
            if (heavy[i]) {
                if (denseCount > 0) {
                    double gap = d.t - detsAsc.get(lastIdx).t;
                    if (gap <= TAIL_RUN_MAX_GAP_SEC
                            && (sparseSinceLast <= 1 || gap <= TAIL_SLIVER_SEC)) {
                        lastIdx = i;
                        denseCount++;
                        sparseSinceLast = 0;
                        continue;
                    }
                    found = checkMidRollRun(detsAsc, heavy, firstIdx, lastIdx, denseCount, eof, found);
                }
                firstIdx = i;
                lastIdx = i;
                denseCount = 1;
                sparseSinceLast = 0;
            } else if (preview[i]) {
                if (denseCount > 0) {
                    found = checkMidRollRun(detsAsc, heavy, firstIdx, lastIdx, denseCount, eof, found);
                    denseCount = 0;
                    sparseSinceLast = 0;
                }
            } else if (denseCount > 0) {
                sparseSinceLast++;
            }
        }
        if (denseCount > 0) {
            found = checkMidRollRun(detsAsc, heavy, firstIdx, lastIdx, denseCount, eof, found);
        }
        return found;
    }

    private static double[] checkMidRollRun(List<Det> detsAsc, boolean[] heavy,
                                            int firstIdx, int lastIdx, int denseCount,
                                            double eof, double[] prevFound) {
        if (firstIdx <= 0 || heavy[firstIdx - 1]
                || lastIdx >= detsAsc.size() - 1 || heavy[lastIdx + 1]) {
            return prevFound;
        }
        double firstT = detsAsc.get(firstIdx).t;
        double lastT = detsAsc.get(lastIdx).t;
        if (denseCount < MID_ROLL_MIN_FRAMES || lastT - firstT < MID_ROLL_MIN_SEC) {
            return prevFound;
        }
        return new double[]{firstT, Math.min(eof, lastT)};
    }

    static double sameBoxFrac(List<Box> a, List<Box> b) {
        if (b.isEmpty()) {
            return 0.0;
        }
        int same = 0;
        for (Box y : b) {
            for (Box x : a) {
                if (Box.iou(x, y) >= 0.5) {
                    same++;
                    break;
                }
            }
        }
        return (double) same / b.size();
    }

    /**
     * Start of a still-image credits card, or null: at least 2 consecutive frames with the
     * same outside-box signature (diff at most CARD_STILL_DIFF), carrying at least
     * CARD_MIN_SMALL_BOXES small boxes on one of them or a lexicon line on either, with the
     * first frame inside the last CARD_WINDOW_SEC before eof. A lone still card fails the
     * roll rules (too few active frames for T3, too bright for R6), so without this path it
     * produced neither a skip nor a button. The answer is button-only (see applyGuard).
     * Frames are read in the order given (callers pass ascending time, as for the rules).
     */
    static Double cardStart(List<Det> dets, List<CreditsRule.RecFrame> recs, double eof) {
        if (dets == null || dets.size() < 2 || !(eof > 0)) {
            return null;
        }
        for (int i = 0; i + 1 < dets.size(); i++) {
            Det a = dets.get(i);
            Det b = dets.get(i + 1);
            if (a.t < eof - CARD_WINDOW_SEC || a.t > eof) {
                continue;
            }
            if (!(b.t > a.t) || b.t > eof || b.t - a.t > CARD_MAX_GAP_SEC) {
                continue;
            }
            if (a.boxes.isEmpty() || b.boxes.isEmpty()) {
                continue; // the card text must be present on both frames, not flash on one
            }
            double d = FrameStats.diff(a.sig, b.sig);
            if (Double.isNaN(d) || d > CARD_STILL_DIFF) {
                continue;
            }
            CreditsRule.RecFrame ra = recAt(recs, a.t);
            CreditsRule.RecFrame rb = recAt(recs, b.t);
            if (isPreviewFrame(ra) || isPreviewFrame(rb)) {
                continue; // a next-episode preview card belongs to the preview path
            }
            if (smallBoxes(a) >= CARD_MIN_SMALL_BOXES || smallBoxes(b) >= CARD_MIN_SMALL_BOXES
                    || hasLexLine(ra) || hasLexLine(rb)) {
                return a.t;
            }
        }
        return null;
    }

    static boolean r6DedicationCard(List<Det> detsAsc, List<CreditsRule.RecFrame> recsAsc,
                                    double fromSec, double eof) {
        if (r6CardWindowSec <= 0 || eof - fromSec > r6CardWindowSec) {
            return false;
        }
        Det prev = null;
        int textFrames = 0;
        for (Det d : detsAsc) {
            if (d.t < fromSec - 1e-6 || d.boxes.isEmpty()) {
                continue;
            }
            textFrames++;
            if (d.boxes.size() > r6CardMaxBoxes || hasLexLine(recAt(recsAsc, d.t))) {
                return false;
            }
            if (prev != null) {
                int same = 0;
                for (Box y : d.boxes) {
                    for (Box x : prev.boxes) {
                        if (Box.iou(x, y) >= 0.5) {
                            same++;
                            break;
                        }
                    }
                }
                if ((double) same / d.boxes.size() < r6CardSameFrac) {
                    return false;
                }
            }
            prev = d;
        }
        return textFrames > 0;
    }

    /** The recognised frame at time t (matched by timestamp, not list position), or null. */
    static CreditsRule.RecFrame recAt(List<CreditsRule.RecFrame> recs, double t) {
        if (recs == null) {
            return null;
        }
        for (CreditsRule.RecFrame rf : recs) {
            if (rf != null && Math.abs(rf.t - t) < 1e-6) {
                return rf;
            }
        }
        return null;
    }

    /** True when the frame's recognised lines make it a next-episode preview card. */
    static boolean isPreviewFrame(CreditsRule.RecFrame rf) {
        if (rf == null) {
            return false;
        }
        List<CreditsRule.RecFrame> one = new ArrayList<CreditsRule.RecFrame>();
        one.add(rf);
        List<PreviewCard.Frame> pf = previewFrames(one);
        return !pf.isEmpty() && PreviewCard.isCardFrame(pf.get(0));
    }

    /** Boxes no taller than CARD_SMALL_H (a large centred heading alone is not a card). */
    static int smallBoxes(Det d) {
        int n = 0;
        for (Box b : d.boxes) {
            if (b.y1 - b.y0 <= CARD_SMALL_H) {
                n++;
            }
        }
        return n;
    }

    /**
     * Intended behaviour at every genuineHit caller (review point 8): the CJK
     * path is a separate Feat flag, never inside genuineHit, so
     * <ul>
     * <li>CreditsRule.buildFeats gen flag: EN/KO only (cjk via cjkRole/cjkDense).</li>
     * <li>PreviewCard.cardRule: EN/KO only; CJK staff lines are rejected by the
     * JA_ROLES loop there, never fired as previews (PreviewCard untouched).</li>
     * <li>hasLexLine (below): EN/KO only, deliberately. Giving kanji role
     * lines lex-equivalence here reset quiet, fired cardStart and marked
     * tailRunRolls on recorded fixtures (tt1639109 T3 + lost preview), so CJK
     * stays non-anchoring until the TV round verifies the pinned model
     * (review point 10). The brief's JP path clears via geometry instead:
     * moving rolls through TAILRUN + moving-roll guard, static cards through
     * CARD (still-pair + small boxes), both lex-independent.</li>
     * <li>hasActiveText (below): plus kanji role AND density lines above the
     * zone (active text the bridge/backfill/defer logic must see on JP runs;
     * kana-only lines are not). Answer-neutral on the 14 preview tails and
     * the cache replays (see proof).</li>
     * </ul>
     * True when any recognised line of the frame is a genuine lexicon hit.
     */
    static boolean hasLexLine(CreditsRule.RecFrame rf) {
        if (rf == null) {
            return false;
        }
        for (CreditsRule.Rec r : rf.ch) {
            if (r.text != null && Lexicon.genuineHit(r.text).hit) {
                return true;
            }
        }
        for (CreditsRule.Rec r : rf.ko) {
            if (r.text != null && Lexicon.genuineHit(r.text).hit) {
                return true;
            }
        }
        return false;
    }

    /**
     * The credits text run end for the preview zone: the maximum end timestamp across
     * T3 active non-card frames, R6 (r4[1] - 2.0), TAILRUN (last heavy non-preview
     * frame) and MIDROLL (midRoll[1]). NaN when none exists.
     */
    static double previewRunEnd(List<Det> dets, List<CreditsRule.RecFrame> recs, double eof) {
        return previewRunEnd(dets, recs, eof, null, null, null);
    }

    /**
     * The credits text run end for the preview zone: the end timestamp of the
     * winning rule's span only (null rule: legacy max over all spans). Gating to
     * the winner keeps a losing rule's reach (median-rejected R6, single heavy
     * story frame) from pushing the zone start past the preview card.
     */
    static double previewRunEnd(List<Det> dets, List<CreditsRule.RecFrame> recs, double eof,
                                String rule, String episodeId, Map<String, Double> medians) {
        // Sort local copies by t ascending: callers may pass unsorted scan order,
        // and the R6 prefix must never bridge across a preview card.
        List<Det> sdets = new ArrayList<Det>(dets);
        Collections.sort(sdets, (a, b) -> Double.compare(a.t, b.t));
        List<CreditsRule.RecFrame> srecs = new ArrayList<CreditsRule.RecFrame>(recs);
        Collections.sort(srecs, (a, b) -> Double.compare(a.t, b.t));
        List<PreviewCard.Frame> frames = previewFrames(srecs);
        List<double[]> boxRows = new ArrayList<double[]>();
        List<Double> means = new ArrayList<Double>();
        for (Det d : sdets) {
            double[] flat = new double[d.boxes.size() * 4];
            for (int i = 0; i < d.boxes.size(); i++) {
                Box b = d.boxes.get(i);
                flat[i * 4] = b.x0;
                flat[i * 4 + 1] = b.y0;
                flat[i * 4 + 2] = b.x1;
                flat[i * 4 + 3] = b.y1;
            }
            boxRows.add(flat);
            means.add(d.meanOut);
        }
        List<CreditsRule.Feat> feats = CreditsRule.buildFeats(srecs, boxRows, means, eof);
        double end = Double.NaN;
        // Winner-only gating: for rule R6 the run end is the R6 reach (which stops at
        // the tail preview card). Including the loose T3 lay45 max would let preview
        // text past the card dominate (cfx2d2a) and swallow the preview.
        boolean t3 = rule == null || "T3".equals(rule);
        boolean r6 = rule == null || "R6".equals(rule);
        boolean tr = rule == null || "TAILRUN".equals(rule);
        boolean mr = rule == null || "MIDROLL".equals(rule);
        if (t3) {
            boolean cjkOnlyT3 = CreditsRule.predictT3Std(feats, eof) == null
                    && CreditsRule.predictT3Cjk(feats, eof) != null;
            for (int i = 0; i < feats.size() && i < frames.size(); i++) {
                CreditsRule.Feat f = feats.get(i);
                boolean act = cjkOnlyT3
                        ? (CreditsRule.cjkRoleTail(f, eof) || CreditsRule.lexF(f))
                        : CreditsRule.active(f);
                if (act && !PreviewCard.isCardFrame(frames.get(i))) {
                    end = f.t;
                }
            }
        }
        // R6 reach end (last frame = r4[1] - 2.0).
        if (r6) {
        try {
            List<Double> ts = new ArrayList<Double>();
            List<List<Box>> bx = new ArrayList<List<Box>>();
            List<double[]> gs = new ArrayList<double[]>();
            int r6Frames = 0;
            for (int i = 0; i < sdets.size(); i++) {
                Det d = sdets.get(i);
                boolean r6f = isR6Frame(d);
                if (r6f) r6Frames++;
                if (r6Frames >= 4 && !r6f && i < frames.size()
                        && PreviewCard.isCardFrame(frames.get(i))
                        && eof - d.t <= PreviewCard.MAX_LEN_SEC + PreviewCard.PAD_SEC) {
                    break;
                }
                ts.add(d.t);
                bx.add(d.boxes);
                gs.add(new double[]{d.meanOut, d.stdOut});
            }
            double[] r4 = R6Rule.longestReach(R6Rule.feats(ts, bx, gs));
            if (r4 != null && Double.isFinite(r4[1])) {
                // Same season-median gate as decide(): a rejected R6 run must not
                // advance the preview zone past the preview card.
                boolean ok = true;
                Double med = medians == null || episodeId == null ? null : medians.get(episodeId);
                if (med != null && !med.isNaN() && med > 0) {
                    double dur = r4[1] - r4[0];
                    if (Math.abs(dur - med) / med > 0.20) {
                        ok = false;
                    }
                    if (Math.abs(r4[0] - (eof - med)) > 15.0) {
                        ok = false;
                    }
                }
                if (ok) {
                    double cand = r4[1] - 2.0;
                    if (Double.isFinite(cand) && (Double.isNaN(end) || cand > end)) {
                        end = cand;
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        }
        // TAILRUN: end of the real connected run (tailRunSpan), never a lone heavy frame.
        if (tr) {
        double[] span = tailRunSpan(sdets, srecs, eof);
        if (span != null && Double.isFinite(span[1])
                && (Double.isNaN(end) || span[1] > end)) {
            end = span[1];
        }
        }
        // MIDROLL end.
        if (mr) {
        try {
            double[] mid = midRollSpan(sdets, srecs, eof);
            if (mid != null && Double.isFinite(mid[1])
                    && (Double.isNaN(end) || mid[1] > end)) {
                end = mid[1];
            }
        } catch (RuntimeException ignored) {
        }
        }
        return end;
    }

    /** RecFrame (ch + ko, box-aligned) into preview frames; mirrors frameStrings. */
    static List<PreviewCard.Frame> previewFrames(List<CreditsRule.RecFrame> recs) {
        List<PreviewCard.Frame> out = new ArrayList<PreviewCard.Frame>();
        for (CreditsRule.RecFrame r : recs) {
            PreviewCard.Frame f = new PreviewCard.Frame();
            f.t = r.t;
            for (int i = 0; i < r.ch.size(); i++) {
                CreditsRule.Rec c = r.ch.get(i);
                String t = c.text == null ? "" : c.text.strip();
                if (t.length() > 80) {
                    t = t.substring(0, 80);
                }
                if (!t.isEmpty() && c.box != null) {
                    f.lines.add(new PreviewCard.Line(t, c.box));
                }
                if (i < r.ko.size()) {
                    CreditsRule.Rec k = r.ko.get(i);
                    String tk = k.text == null ? "" : k.text.strip();
                    if (tk.length() > 80) {
                        tk = tk.substring(0, 80);
                    }
                    if (!tk.isEmpty() && k.box != null) {
                        f.lines.add(new PreviewCard.Line(tk, k.box));
                    }
                }
            }
            out.add(f);
        }
        return out;
    }

    /** The scan's one card line ({@link PreviewCard#report}), from the frames the rule saw. */
    private static void logCard(DemuxLog log, List<Det> dets, List<CreditsRule.RecFrame> recs,
                                double eof, Result fin) {
        try {
            List<PreviewCard.Frame> frames = previewFrames(recs);
            for (PreviewCard.Frame f : frames) {
                for (Det d : dets) {
                    if (d.t == f.t) {
                        f.boxes = d.boxes.size();
                    }
                }
            }
            log.log("credits-text card " + PreviewCard.report(frames, fin.cardCreditsStart,
                    fin.cardRunEnd, eof));
        } catch (Throwable bad) {
            // Diagnostics only: nothing here may end the scan.
        }
    }

    /** Preview decision on the same frames; always runs (pure, no extra reads). */
    static void fillPreview(Result r, List<Det> dets, List<CreditsRule.RecFrame> recs,
                            double creditsStart, double runEnd, double eof) {
        r.cardCreditsStart = creditsStart;
        r.cardRunEnd = runEnd;
        try {
            PreviewCard.Pred p = PreviewCard.decide(previewFrames(recs), creditsStart,
                    runEnd, eof);
            if (p != null) {
                r.previewFound = true;
                r.previewStartSec = p.start;
                r.previewRule = p.rule;
                r.previewText = p.text;
            }
        } catch (RuntimeException bad) {
            // Preview is optional: a bad frame never breaks the credits answer.
        }
    }

    /**
     * Max deferred frames whose 640x352 RGB stays buffered for start-bracket/bridge
     * rec: 6 x 640x352x3 B ~= 4.0 MB (review point 4 MB cap). A deferred frame that
     * lost its RGB (cap pressure, or a fake Eyes that never holds pixels) is
     * re-detected on demand in recognizeDeferred (one extra detect per such frame,
     * counted in out.detMs); device recognize on a null rgb would no-op, so the
     * re-detect path is mandatory, never best-effort.
     */
    private static final int MAX_DEFERRED_RGB = 6, DEFER_R6 = 1, DEFER_LAY = 2, DEFER_BRIDGE = 3;
    /** Resolve picker discipline (review point 3): iterate earliest-candidate +
     * confirm (>=+8 s, retry on non-lex) until isValidT3Run can pass, latest
     * run first, with fallback to today's behaviour (left deferred, final
     * decide on exactly the recognized set). Deliberately no numeric pick cap:
     * measured caps (12 per call, then 6 per already-valid run) starved the
     * true early run (deep-lex T3 2541->2781, bright-before-dark T3 lost to
     * R6). Boundedness is structural: each iteration recognizes exactly one
     * previously-unrecognized deferred frame (pool-bounded), and a run with
     * no deferred that validates exits early. */

    private static final class Deferred {
        final Det det; final CreditsRule.RecFrame rec; final int kind, gotIdx; final boolean hadRgb;
        byte[] rgb; boolean recognized;
        Deferred(Det d, CreditsRule.RecFrame r, int k, int idx, byte[] rgb) {
            det = d; rec = r; kind = k; gotIdx = idx; hadRgb = rgb != null; this.rgb = rgb;
        }
    }
    private static final class TailState {
        boolean t3Locked;
        double lockedFirstT = Double.NaN, lockedMaxLexT = Double.NaN,
                lockedOptFirstT = Double.NaN, minOptFirstT = Double.NaN;
    }
    private static boolean isR6Frame(Det d) {
        return d.boxes.size() >= 3 && d.meanOut < DARK_MEAN && d.stdOut < DARK_STD
                && R6Rule.cR4(R6Rule.feats(Collections.singletonList(d.t), Collections.singletonList(d.boxes),
                        Collections.singletonList(new double[]{d.meanOut, d.stdOut})).get(0));
    }
    private static boolean isLayoutFrame(Det d, double dur) {
        if (d.boxes.isEmpty()) return false;
        List<double[]> flat = new ArrayList<double[]>(d.boxes.size());
        for (Box b : d.boxes) flat.add(new double[]{b.x0, b.y0, b.x1, b.y1});
        return CreditsRule.layoutHit(flat, d.t, dur, CreditsRule.HF);
    }
    private static boolean hasActiveText(CreditsRule.RecFrame rf) {
        if (rf == null) return false;
        for (CreditsRule.Str s : CreditsRule.frameStrings(rf)) {
            Lexicon.Hit lh = Lexicon.lexiconHit(s.text);
            if (Lexicon.genuineHit(s.text).hit || Lexicon.thanksHit(s.text) || Lexicon.namecardHit(s.text)
                    || (lh.hit && ("copyright-sign".equals(lh.matched) || "roman-year".equals(lh.matched))))
                return true;
            // CR-15: kanji role and density lines above the zone are active
            // text (see hasLexLine contract above); kana-only lines are not.
            if (s.cy < 0.75 && (Lexicon.cjkRoleHit(s.text).hit || Lexicon.cjkDensityLine(s.text)))
                return true;
        }
        return false;
    }
    private static List<CreditsRule.Feat> buildFeatsFor(List<Det> asc, List<CreditsRule.RecFrame> rasc, double eof) {
        List<double[]> rows = new ArrayList<double[]>(asc.size());
        List<Double> means = new ArrayList<Double>(asc.size());
        for (Det d : asc) {
            double[] f = new double[d.boxes.size() * 4];
            for (int i = 0; i < d.boxes.size(); i++) {
                Box b = d.boxes.get(i);
                f[i * 4] = b.x0; f[i * 4 + 1] = b.y0; f[i * 4 + 2] = b.x1; f[i * 4 + 3] = b.y1;
            }
            rows.add(f); means.add(d.meanOut);
        }
        return CreditsRule.buildFeats(rasc, rows, means, eof);
    }
    /**
     * CR-15d, log only: one line per scan with the CJK flags CR-15c2 computes but counts nowhere
     * (role = exact kanji role token, dense = stacked kanji lines), the frames they would add as
     * active, and T3 with them counted as layout-grade next to T3 and the rule's answer without
     * them. Never throws, changes nothing.
     */
    private static void logCjkFlags(DemuxLog log, List<Det> asc, List<CreditsRule.RecFrame> rasc,
                                    double dur, Result fin) {
        try {
            List<CreditsRule.Feat> feats = buildFeatsFor(asc, rasc, dur);
            int role = 0, dense = 0, lay = 0, recFrames = 0, ocrLines = 0;
            StringBuilder roleT = new StringBuilder(), denseT = new StringBuilder();
            for (CreditsRule.RecFrame rf : rasc) {
                int n = CreditsRule.frameStrings(rf).size();
                if (n > 0) {
                    recFrames++;
                    ocrLines += n;
                }
            }
            for (CreditsRule.Feat f : feats) {
                if (f.lay45) lay++;
                if (f.cjkRole) { role++; if (role <= 8) roleT.append(roleT.length() > 0 ? "," : "").append(f.t); }
                if (f.cjkDense) { dense++; if (dense <= 8) denseT.append(denseT.length() > 0 ? "," : "").append(f.t); }
            }
            CreditsRule.Pred t3 = CreditsRule.predictT3(feats, dur);
            CreditsRule.Pred cjkT3 = CreditsRule.predictT3Cjk(feats, dur);
            log.log("credits-text credits cjk-flags frames=" + feats.size()
                    + " recFrames=" + recFrames + " ocrLines=" + ocrLines
                    + " lay45=" + lay + " role=" + role + " roleT=" + roleT
                    + " dense=" + dense + " denseT=" + denseT
                    + " cjkT3=" + (cjkT3 == null ? "none" : String.valueOf(cjkT3.start))
                    + " t3=" + (t3 == null ? "none" : String.valueOf(t3.start))
                    + " found=" + fin.found + " rule=" + fin.rule + " start=" + fin.startSec
                    + " eof=" + dur);
        } catch (Throwable ignored) {
            // Diagnostic line only.
        }
    }
    private static CreditsRule.Pred computeR6(List<Det> asc, double eof, String ep, Map<String, Double> meds) {
        List<Double> ts = new ArrayList<Double>(asc.size());
        List<List<Box>> bx = new ArrayList<List<Box>>(asc.size());
        List<double[]> gs = new ArrayList<double[]>(asc.size());
        for (Det d : asc) { ts.add(d.t); bx.add(d.boxes); gs.add(new double[]{d.meanOut, d.stdOut}); }
        double[] r4 = R6Rule.longestReach(R6Rule.feats(ts, bx, gs));
        if (r4 == null) return null;
        Double med = meds == null || ep == null ? null : meds.get(ep);
        if (med != null && !med.isNaN() && med > 0 && (Math.abs((r4[1] - r4[0]) - med) / med > 0.20
                || Math.abs(r4[0] - (eof - med)) > 15.0)) return null;
        return new CreditsRule.Pred(r4[0], r4[1]);
    }
    private static Deferred pickDeferred(List<Deferred> deferred, double lo, double hi, boolean earliest, int kind) {
        Deferred best = null;
        for (Deferred def : deferred) {
            if (def.recognized || def.det.boxes.isEmpty() || (kind != 0 && def.kind != kind)
                    || def.det.t < lo || def.det.t > hi) continue;
            if (best == null || (earliest ? def.det.t < best.det.t : def.det.t > best.det.t)) best = def;
        }
        return best;
    }
    private static List<List<CreditsRule.Feat>> activeRuns(List<CreditsRule.Feat> feats, List<Deferred> opt) {
        List<List<CreditsRule.Feat>> runs = new ArrayList<List<CreditsRule.Feat>>();
        List<CreditsRule.Feat> cur = null;
        for (CreditsRule.Feat f : feats) {
            if (!CreditsRule.active(f)
                    && (opt == null || pickDeferred(opt, f.t - 1e-6, f.t + 1e-6, true, 0) == null)) continue;
            if (cur == null || f.t - cur.get(cur.size() - 1).t > CreditsRule.G + 1e-9) {
                if (cur != null) runs.add(cur);
                cur = new ArrayList<CreditsRule.Feat>();
            }
            cur.add(f);
        }
        if (cur != null) runs.add(cur);
        return runs;
    }
    /** Returns {nl, nw, minLexT, maxLexT} for an active run. */
    private static double[] runStats(List<CreditsRule.Feat> r) {
        double nl = 0.0, nw = 0.0, minLex = Double.NaN, maxLex = Double.NaN;
        for (CreditsRule.Feat f : r) {
            if (CreditsRule.lexF(f)) {
                nl += 1.0;
                if (Double.isNaN(minLex) || f.t < minLex) minLex = f.t;
                if (Double.isNaN(maxLex) || f.t > maxLex) maxLex = f.t;
            // CR-15c2: CJK lay-grade is compute/log-only until the TV round
            // (review of c1); kanji density/role never count here.
            } else if (f.lay45) nl += 0.5;
            if (f.sw || f.nc || f.lay45) nw += 1.0;
        }
        return new double[]{nl, nw, minLex, maxLex};
    }
    private static boolean isValidT3Run(List<CreditsRule.Feat> r, double eof) {
        double[] s = runStats(r);
        if (s[0] < CreditsRule.H || s[1] < CreditsRule.W || Double.isNaN(s[2])) return false;
        double a = (r.get(0).t < s[2] && s[2] - r.get(0).t <= 16.0 + 1e-9 && r.get(0).lay45) ? r.get(0).t : s[2];
        return a + CreditsRule.PAD <= eof && s[3] + 1e-9 >= a + CreditsRule.PAD;
    }
    private static boolean betterRun(List<CreditsRule.Feat> r, List<CreditsRule.Feat> best) {
        if (best == null) return true;
        double rHi = r.get(r.size() - 1).t, bHi = best.get(best.size() - 1).t;
        return rHi > bHi || (rHi == bHi && r.get(0).t < best.get(0).t);
    }
    private static TailState computeTailState(List<Det> got, List<CreditsRule.RecFrame> recs,
                                              List<Deferred> deferred, double dur) {
        TailState st = new TailState();
        if (got.isEmpty()) return st;
        List<Det> asc = new ArrayList<Det>(got); Collections.sort(asc, (a, b) -> Double.compare(a.t, b.t));
        List<CreditsRule.RecFrame> rasc = new ArrayList<CreditsRule.RecFrame>(recs);
        Collections.sort(rasc, (a, b) -> Double.compare(a.t, b.t));
        List<CreditsRule.Feat> feats = buildFeatsFor(asc, rasc, dur), best = null;
        double bestMaxLex = Double.NaN;
        for (List<CreditsRule.Feat> r : activeRuns(feats, null)) {
            if (dur - r.get(r.size() - 1).t > CreditsRule.E + 1e-9) continue;
            double[] s = runStats(r);
            if (s[0] >= CreditsRule.H && s[1] >= CreditsRule.W && !Double.isNaN(s[2])
                    && s[2] + CreditsRule.PAD < dur - TAIL_SLIVER_SEC
                    && s[3] + 1e-9 >= s[2] + CreditsRule.PAD && betterRun(r, best)) { best = r; bestMaxLex = s[3]; }
        }
        if (best != null) { st.t3Locked = true; st.lockedFirstT = best.get(0).t; st.lockedMaxLexT = bestMaxLex; }
        for (List<CreditsRule.Feat> r : activeRuns(feats, deferred)) {
            if (dur - r.get(r.size() - 1).t > CreditsRule.E + 1e-9) continue;
            double lo = r.get(0).t, hi = r.get(r.size() - 1).t;
            if (Double.isNaN(st.minOptFirstT) || lo < st.minOptFirstT) st.minOptFirstT = lo;
            if (best != null && lo <= st.lockedFirstT + 1e-9 && hi >= st.lockedFirstT - 1e-9) st.lockedOptFirstT = lo;
        }
        // CR-15d: keep minOptFirstT advancing through tail CJK frames so skipDead never cuts off
        // Japanese/Chinese credits preceding a late English copyright card.
        List<CreditsRule.Feat> cjkCur = null;
        List<List<CreditsRule.Feat>> cjkRuns = new ArrayList<List<CreditsRule.Feat>>();
        for (CreditsRule.Feat f : feats) {
            boolean cjkOpt = CreditsRule.active(f)
                    || CreditsRule.cjkRoleTail(f, dur) || CreditsRule.cjkDenseTail(f, dur)
                    || (deferred != null && pickDeferred(deferred, f.t - 1e-6, f.t + 1e-6, true, 0) != null);
            if (!cjkOpt) continue;
            if (cjkCur == null || f.t - cjkCur.get(cjkCur.size() - 1).t > CreditsRule.G + 1e-9) {
                if (cjkCur != null) cjkRuns.add(cjkCur);
                cjkCur = new ArrayList<CreditsRule.Feat>();
            }
            cjkCur.add(f);
        }
        if (cjkCur != null) cjkRuns.add(cjkCur);
        for (List<CreditsRule.Feat> r : cjkRuns) {
            if (dur - r.get(r.size() - 1).t > CreditsRule.E + 1e-9) continue;
            double lo = r.get(0).t;
            if (Double.isNaN(st.minOptFirstT) || lo < st.minOptFirstT) st.minOptFirstT = lo;
        }
        return st;
    }
    private static boolean deferredStop(Eyes eyes, Limits lim, long wall0, Result out, DemuxLog log)
            throws DemuxException {
        if (eyes.bytesRead() > lim.maxBytes) { out.stop = "bytes"; return true; }
        if (System.currentTimeMillis() - wall0 > lim.maxWallMs) { out.stop = "wall"; return true; }
        if (eyes.cancelled()) { out.stop = "cancelled"; return true; }
        checkMemory(eyes, log);
        return false;
    }
    private static long recognizeDeferred(Deferred def, Eyes eyes, Result out, DemuxLog log) throws Exception {
        if (def.recognized || def.det.boxes.isEmpty()) { def.recognized = true; def.rgb = null; return 0; }
        long rec;
        if (def.rgb != null) {
            def.det.rgb = def.rgb;
            try { rec = recognizeCapped(eyes, def.det, def.rec); } finally { def.det.rgb = null; def.rgb = null; }
        } else if (def.hadRgb) {
            Det fresh;
            try {
                fresh = eyes.detect(def.det.t);
            } catch (Exception e) {
                if (isDecoderBusy(e)) abortBusy(e, log);
                if (log != null) log.log("credits-text skip t=" + def.det.t + " err="
                        + e.getClass().getSimpleName() + " msg=" + shortMsg(e));
                def.recognized = true;
                return 0;
            }
            out.detMs += fresh.detMs;
            out.decodeMs += fresh.decodeMs;
            try { rec = recognizeCapped(eyes, fresh, def.rec); } finally { fresh.rgb = null; }
        } else rec = recognizeCapped(eyes, def.det, def.rec);
        def.recognized = true; out.recMs += rec;
        if (log != null) log.log("credits-text deferred-rec t=" + def.det.t + " recMs=" + rec
                + " boxes=" + def.det.boxes.size());
        return rec;
    }
    private static int backfillBridge(List<Deferred> deferred, double loExcl, double hiExcl, double dur,
                                      Eyes eyes, Limits lim, long wall0, Result out, DemuxLog log,
                                      int gotSize, int quiet, int[] bfState) throws Exception {
        for (Deferred def; (def = pickDeferred(deferred, loExcl + 1e-6, hiExcl - 1e-6, true, DEFER_BRIDGE)) != null; ) {
            if (deferredStop(eyes, lim, wall0, out, log)) break;
            recognizeDeferred(def, eyes, out, log); bfState[0] = 1;
            if (hasLexLine(def.rec)) quiet = Math.min(quiet, Math.max(0, gotSize - 1 - def.gotIdx));
            if (isLayoutFrame(def.det, dur) || hasActiveText(def.rec)) { bfState[1] = Math.max(bfState[1], def.gotIdx); break; }
        }
        return quiet;
    }
    /** Resolve deferred frames that can still change T3/R6; returns highest gotIdx resolved, or -1. */
    private static int resolveDeferred(List<Det> got, List<CreditsRule.RecFrame> recs,
                                       List<Deferred> deferred, double dur, String ep,
                                       Map<String, Double> meds, Eyes eyes, Limits lim, long wall0,
                                       Result out, DemuxLog log) throws Exception {
        if (pickDeferred(deferred, -Double.MAX_VALUE, Double.MAX_VALUE, true, 0) == null) return -1;
        List<Det> asc = new ArrayList<Det>(got); Collections.sort(asc, (a, b) -> Double.compare(a.t, b.t));
        List<CreditsRule.RecFrame> rasc = new ArrayList<CreditsRule.RecFrame>(recs);
        Collections.sort(rasc, (a, b) -> Double.compare(a.t, b.t));
        int maxGotIdx = -1;
        CreditsRule.Pred r6 = computeR6(asc, dur, ep, meds);
        boolean r6Dom = r6 != null && (dur - r6.start > CARD_WINDOW_SEC);
        outer:
        while (pickDeferred(deferred, -Double.MAX_VALUE, Double.MAX_VALUE, true, 0) != null) {
            if (deferredStop(eyes, lim, wall0, out, log)) break;
            List<CreditsRule.Feat> feats = buildFeatsFor(asc, rasc, dur);
            List<List<CreditsRule.Feat>> optRuns = activeRuns(feats, deferred);
            Collections.sort(optRuns, (a, b) -> {
                int c = Double.compare(b.get(b.size() - 1).t, a.get(a.size() - 1).t);
                return c != 0 ? c : Double.compare(a.get(0).t, b.get(0).t);
            });
            for (List<CreditsRule.Feat> opt : optRuns) {
                double optLo = opt.get(0).t, optHi = opt.get(opt.size() - 1).t;
                if (dur - optHi > CreditsRule.E + 1e-9 || (r6Dom && optLo + CreditsRule.PAD >= r6.start - 1e-9)) continue;
                if (pickDeferred(deferred, optLo - 1e-9, optHi + 1e-9, true, 0) == null) {
                    if (isValidT3Run(opt, dur)) break outer; else continue;
                }
                List<CreditsRule.Feat> cur = null;
                for (List<CreditsRule.Feat> r : activeRuns(feats, null)) {
                    if (dur - r.get(r.size() - 1).t <= CreditsRule.E + 1e-9
                            && r.get(r.size() - 1).t >= optLo - 1e-9 && r.get(0).t <= optHi + 1e-9
                            && betterRun(r, cur)) cur = r;
                }
                Deferred pick;
                if (cur == null) {
                    pick = pickDeferred(deferred, optLo - 1e-9, optHi + 1e-9, false, 0);
                } else {
                    CreditsRule.Feat r0 = cur.get(0); double curHi = cur.get(cur.size() - 1).t;
                    pick = pickDeferred(deferred, Math.max(optLo - 1e-9, r0.t - CreditsRule.G - 1e-9), r0.t - 1e-9, true, 0);
                    if (pick == null) {
                        double[] s = runStats(cur);
                        boolean anchorMin = !Double.isNaN(s[2])
                                && (s[2] <= r0.t + 1e-9 || (r0.lay45 && s[2] - r0.t <= 16.0 + 1e-9));
                        if (!anchorMin && !(r6Dom && r0.t + CreditsRule.PAD >= r6.start - 1e-9)) {
                            double upper = Double.isNaN(s[2]) ? curHi + 1e-9 : s[2] - 1e-9;
                            if (r6Dom) {
                                double cap = r6.start - CreditsRule.PAD - 1e-9;
                                if (r0.lay45 && r0.t + CreditsRule.PAD < r6.start - 1e-9) cap = Math.max(cap, r0.t + 16.0 + 1e-9);
                                upper = Math.min(upper, cap);
                            }
                            pick = pickDeferred(deferred, r0.t - 1e-9, upper, true, 0);
                        }
                    }
                    if (pick == null && !isValidT3Run(cur, dur)) pick = pickDeferred(deferred, r0.t - 1e-9, curHi + 1e-9, false, 0);
                    if (pick == null && isValidT3Run(cur, dur)) break outer;
                }
                if (pick != null) {
                    // No numeric pick cap: a measured cap (12/call, then 6/run)
                    // starved validation of the true early run (deep-lex
                    // T3 2541->2781, bright-before-dark T3->R6). The loop is
                    // inherently pool-bounded: every iteration recognizes
                    // exactly one previously-unrecognized deferred frame, and
                    // the valid-no-deferred run exits early. Fallback is
                    // today's behaviour (left deferred, decide on exactly the
                    // recognized set). TV round may add a measured cap.
                    recognizeDeferred(pick, eyes, out, log); maxGotIdx = Math.max(maxGotIdx, pick.gotIdx);
                    continue outer;
                }
            }
            break;
        }
        return maxGotIdx;
    }

    /**
     * Coarse search from the end backwards. Stops early when the provisional answer is stable
     * and evidence has stopped, or at any ceiling. Never touches skip marks.
     */
    public static Result scan(List<Double> timesAsc, double durationSec, String episodeId,
                              Map<String, Double> medians, Eyes eyes, Limits lim,
                              DemuxLog log) throws Exception {
        return scan(timesAsc, durationSec, episodeId, medians, eyes, lim, log, false);
    }

    /**
     * Same scan with the preview-card refinement ({@code withPreview}): after the coarse
     * pass, the preview zone (after the credits run end, else the last 240 s) is filled
     * to 2 s spacing, because the 4 s coarse grid alone would miss a short card. Extra
     * frames cost one ranged keyframe read each and are counted in frames/bytes like
     * coarse frames (zone width caps them: at most 120, typically 8-20 for a 15-40 s
     * preview tail).
     */
    public static Result scan(List<Double> timesAsc, double durationSec, String episodeId,
                              Map<String, Double> medians, Eyes eyes, Limits lim,
                              DemuxLog log, boolean withPreview) throws Exception {
        Result out = new Result();
        if (lim == null) {
            lim = new Limits();
        }
        long wall0 = System.currentTimeMillis();
        List<Double> desc = new ArrayList<Double>(timesAsc);
        Collections.sort(desc, Collections.<Double>reverseOrder());
        List<Det> got = new ArrayList<Det>();
        List<CreditsRule.RecFrame> recs = new ArrayList<CreditsRule.RecFrame>();
        int quiet = 0;
        int noRange = 0;
        double evidenceT = Double.NaN; // newest word-worthy frame seen (scan runs backwards)
        boolean tailLogged = false;
        double lastKf = lastKeyframe(lim.keyframesAsc);
        String provisionalStart = "";
        double prevProvStart = Double.NaN;
        List<Deferred> deferred = new ArrayList<Deferred>();
        boolean hasActiveNonCardTail = false;
        boolean r6Allowed = medians == null || episodeId == null || !medians.containsKey(episodeId);
        double r6RunStart = Double.NaN, newestT = Double.NaN;
        TailState tailState = new TailState();
        boolean cliffJumped = false;
        List<Double> cliffDeferred = new ArrayList<Double>();
        try {
        for (int di = 0; di < desc.size(); di++) {
            double t = desc.get(di);
            if (got.size() >= lim.maxFrames) {
                out.stop = "frames";
                break;
            }
            if (eyes.bytesRead() > lim.maxBytes) {
                out.stop = "bytes";
                break;
            }
            if (System.currentTimeMillis() - wall0 > lim.maxWallMs) {
                out.stop = "wall";
                break;
            }
            if (eyes.cancelled()) {
                out.stop = "cancelled";
                break;
            }
            checkMemory(eyes, log);
            if (pastLastKeyframe(t, lastKf)) {
                if (!tailLogged && log != null) {
                    tailLogged = true;
                    log.log("credits-text skip-tail from=" + t + " lastKeyframe=" + lastKf
                            + " duration=" + durationSec);
                }
                if (di == desc.size() - 1 && !cliffDeferred.isEmpty() && provisionalStart.isEmpty()) {
                    int restored = cliffDeferred.size();
                    desc.addAll(di + 1, cliffDeferred);
                    cliffDeferred.clear();
                    quiet = 0;
                    evidenceT = Double.NaN;
                    if (log != null) log.log("sp311 cliff-fallback restored=" + restored);
                }
                continue;
            }
            Det d;
            try {
                d = eyes.detect(t);
            } catch (Exception e) {
                if (isDecoderBusy(e)) {
                    abortBusy(e, log);
                }
                if (log != null) {
                    log.log("credits-text skip t=" + t + " err=" + e.getClass().getSimpleName()
                            + " msg=" + shortMsg(e));
                }
                if (isNoRange(e) && lim.maxNoRange > 0 && ++noRange >= lim.maxNoRange) {
                    out.stop = "no-range";
                    break;
                }
                if (di == desc.size() - 1 && !cliffDeferred.isEmpty() && provisionalStart.isEmpty()) {
                    int restored = cliffDeferred.size();
                    desc.addAll(di + 1, cliffDeferred);
                    cliffDeferred.clear();
                    quiet = 0;
                    evidenceT = Double.NaN;
                    if (log != null) log.log("sp311 cliff-fallback restored=" + restored);
                }
                continue;
            }
            noRange = 0;
            out.frames++;
            out.detMs += d.detMs;
            out.decodeMs += d.decodeMs;
            if (Double.isNaN(newestT)) newestT = d.t;
            boolean isLay = lim.skipInteriorRec && isLayoutFrame(d, durationSec);
            boolean r6Extends = false;
            if (lim.skipInteriorRec && isR6Frame(d)) {
                if (Double.isNaN(r6RunStart) ? (newestT - d.t <= 24.0 + 1e-6)
                        : (r6RunStart - d.t <= 24.0 + 1e-6)) {
                    r6RunStart = d.t;
                    r6Extends = true;
                }
            }
            double nextDescT = Double.NaN;
            for (int nj = di + 1; nj < desc.size(); nj++) {
                if (!pastLastKeyframe(desc.get(nj), lastKf)) { nextDescT = desc.get(nj); break; }
            }
            int[] bfState = {0, -1};
            if (lim.skipInteriorRec && tailState.t3Locked && !Double.isNaN(tailState.lockedFirstT)
                    && tailState.lockedFirstT - d.t > CreditsRule.G + 1e-9) {
                quiet = backfillBridge(deferred, d.t, tailState.lockedFirstT, durationSec,
                        eyes, lim, wall0, out, log, got.size(), quiet, bfState);
                if (!out.stop.isEmpty()) { d.rgb = null; break; }
                if (bfState[0] != 0) tailState = computeTailState(got, recs, deferred, durationSec);
            }
            CreditsRule.RecFrame rf = new CreditsRule.RecFrame();
            rf.t = d.t;
            long rec = 0;
            // Words near known evidence can carry the run's second anchor (end cards sit
            // low like subtitles, so geometry alone misses them); far frames stay wordless.
            // "Near" is within 8 s on either side: the scan runs backwards, so a stale
            // evidence time older than the frame must not count as near.
            boolean nearEvidence = !Double.isNaN(evidenceT) && Math.abs(evidenceT - d.t) <= 8.0;
            boolean wantsWords = needsWords(d, durationSec);
            if (wantsWords) {
                evidenceT = d.t;
                nearEvidence = true;
            }
            int deferKind = 0;
            boolean skipDead = false;
            if (lim.skipInteriorRec && !d.boxes.isEmpty() && (wantsWords || nearEvidence)
                    && hasActiveNonCardTail && !provisionalStart.isEmpty()
                    && d.t < durationSec - CARD_WINDOW_SEC) {
                boolean r6Dom = r6Allowed && !Double.isNaN(r6RunStart)
                        && durationSec - r6RunStart > CARD_WINDOW_SEC;
                if (r6Allowed && r6Extends) {
                    deferKind = DEFER_R6;
                } else if (tailState.t3Locked && isLay && !Double.isNaN(tailState.lockedOptFirstT)
                        && tailState.lockedOptFirstT - d.t <= CreditsRule.G + 1e-6
                        && d.t <= tailState.lockedMaxLexT - CreditsRule.PAD + 1e-9) {
                    deferKind = DEFER_LAY;
                } else if (tailState.t3Locked && wantsWords && !Double.isNaN(tailState.lockedFirstT)
                        && !Double.isNaN(nextDescT)
                        && tailState.lockedFirstT - nextDescT <= CreditsRule.G
                        && d.t <= tailState.lockedMaxLexT - CreditsRule.PAD + 1e-9) {
                    deferKind = DEFER_BRIDGE;
                } else if ((tailState.t3Locked || r6Dom) && !Double.isNaN(tailState.minOptFirstT)
                        && tailState.minOptFirstT - d.t > CreditsRule.G + 1e-6) {
                    skipDead = true;
                }
                // CR-15 tie-breaker kind NOT shipped (review point 2 vs 6):
                // a DEFER_TIE kind for post-lock penumbra/candidates was
                // prototyped and measured: broad candidate deferral cost +6
                // recs on the nonlay long roll (resolve re-recognizes hidden
                // anchors at overhead), and penumbra deferral stranded frame
                // 956 in CreditsTextScanFastSelfTest (the recorded contract
                // requires <=8 s pre-evidence frames to be probed; resolve
                // validates via 952 first and breaks, leaving 956 deferred).
                // Point 6 restricts test edits to rec counts only, so the
                // contract stands and the kind is out. The tie-breaker ships
                // as: largest-non-subtitle box-pick (fewer wasted box-recs),
                // CJK-aware deferral gates (JP runs open R6/LAY/BRIDGE via
                // hasActiveText), and the documented pool-bounded resolve.
            }
            byte[] savedRgb = deferKind != 0 ? d.rgb : null;
            if ((wantsWords || nearEvidence) && deferKind == 0 && !skipDead) {
                rec = recognizeCapped(eyes, d, rf);
                out.recMs += rec;
            }
            frameTiming(log, d, rec);
            takePicture(d, log, lim.keyframesAsc);
            int gotIdx = got.size();
            got.add(d);
            recs.add(rf);
            if (deferKind != 0) {
                deferred.add(new Deferred(d, rf, deferKind, gotIdx, savedRgb));
                for (int i = deferred.size() - 1, kept = 0; i >= 0; i--) {
                    Deferred df = deferred.get(i);
                    if (df.rgb != null) { if (df.recognized || kept >= MAX_DEFERRED_RGB) df.rgb = null; else kept++; }
                }
            } else if (!hasActiveNonCardTail && (isLay || hasActiveText(rf)) && !isPreviewFrame(rf)) {
                hasActiveNonCardTail = true;
            }
            // A text-heavy frame is credits evidence by box count alone (the TAILRUN
            // rule counts it without words), so it is never quiet; Korean lines count
            // like Chinese ones (hasLexLine reads both).
            boolean lex = hasLexLine(rf);
            boolean cjkRoleTail = durationSec > 0 && d.t >= 0.88 * durationSec
                    && CreditsRule.cjkRoleFrame(CreditsRule.frameStrings(rf));
            if (lex || cjkRoleTail || cheapEvidence(d, durationSec)
                    || d.boxes.size() >= TAIL_RUN_MIN_BOXES) {
                quiet = 0;
            } else {
                quiet++;
            }
            if (lim.skipInteriorRec && deferKind == 0 && !(isLay || hasActiveText(rf))
                    && tailState.t3Locked && !Double.isNaN(tailState.lockedFirstT)
                    && (Double.isNaN(nextDescT)
                            || tailState.lockedFirstT - nextDescT > CreditsRule.G + 1e-9)) {
                quiet = backfillBridge(deferred, d.t, tailState.lockedFirstT, durationSec,
                        eyes, lim, wall0, out, log, got.size(), quiet, bfState);
                if (!out.stop.isEmpty()) break;
            }
            // Provisional T3 on frames so far (eof = newest seen): stability feeds early stop.
            if (got.size() >= 4) {
                List<Det> asc = new ArrayList<Det>(got);
                Collections.sort(asc, (a, b) -> Double.compare(a.t, b.t));
                List<CreditsRule.RecFrame> rasc = new ArrayList<CreditsRule.RecFrame>(recs);
                Collections.sort(rasc, (a, b) -> Double.compare(a.t, b.t));
                if (lim.skipInteriorRec) {
                    tailState = computeTailState(got, recs, deferred, durationSec);
                }
                double eof = asc.get(asc.size() - 1).t;
                Result p = decide(asc, rasc, eof, episodeId, medians);
                if (p.found) {
                    out.provisional++;
                    if (!Double.isNaN(prevProvStart) && p.startSec < prevProvStart - 1e-9) {
                        quiet = (bfState[1] >= 0 && !(isLay || hasActiveText(rf)))
                                ? Math.min(quiet, Math.max(0, got.size() - 1 - bfState[1])) : 0;
                    }
                    prevProvStart = p.startSec;
                    provisionalStart = String.valueOf(p.startSec);
                }
            }
            // SP-311: if a quiet post-credits/preview tail yields >= stopQuiet empty frames before
            // reaching a zero-decode bitrate cliff plateau, speculatively jump once to cliffEnd + 8 s
            // (preserving full roll & endSec for CreditsGuard). Deferred frames are restored if the
            // cliff yields no credits, guaranteeing zero recall regression on false dark cliffs.
            if (!cliffJumped && provisionalStart.isEmpty() && quiet >= lim.stopQuiet
                    && Double.isFinite(lim.bitrateCliffEndSec) && t > lim.bitrateCliffEndSec + 12.0) {
                double targetT = lim.bitrateCliffEndSec + 8.0;
                int nextDi = di + 1;
                while (nextDi + 1 < desc.size() && desc.get(nextDi) > targetT) nextDi++;
                if (nextDi > di + 1 && nextDi < desc.size() && desc.get(nextDi) <= targetT) {
                    cliffJumped = true;
                    for (int si = di + 1; si < nextDi; si++) cliffDeferred.add(desc.get(si));
                    if (log != null) {
                        log.log(String.format(java.util.Locale.US,
                                "sp311 cliff-jump from=%.1f to=%.1f skipped=%d",
                                t, desc.get(nextDi), cliffDeferred.size()));
                    }
                    di = nextDi - 1;
                    quiet = 0;
                    evidenceT = Double.NaN;
                    continue;
                }
            }
            if (!cliffDeferred.isEmpty() && provisionalStart.isEmpty()
                    && (quiet >= lim.stopQuiet
                            || (Double.isFinite(lim.bitrateCliffSec) && t < lim.bitrateCliffSec - 16.0)
                            || di == desc.size() - 1)) {
                int restored = cliffDeferred.size();
                desc.addAll(di + 1, cliffDeferred);
                cliffDeferred.clear();
                quiet = 0;
                evidenceT = Double.NaN;
                if (log != null) {
                    log.log("sp311 cliff-fallback restored=" + restored);
                }
                continue;
            }
            if (!provisionalStart.isEmpty() && quiet >= lim.stopQuiet) {
                int resolvedIdx = lim.skipInteriorRec ? resolveDeferred(got, recs, deferred,
                        durationSec, episodeId, medians, eyes, lim, wall0, out, log) : -1;
                if (!out.stop.isEmpty()) break;
                if (resolvedIdx >= 0) {
                    tailState = computeTailState(got, recs, deferred, durationSec);
                    List<Det> asc = new ArrayList<Det>(got);
                    Collections.sort(asc, (a, b) -> Double.compare(a.t, b.t));
                    List<CreditsRule.RecFrame> rasc = new ArrayList<CreditsRule.RecFrame>(recs);
                    Collections.sort(rasc, (a, b) -> Double.compare(a.t, b.t));
                    Result p = decide(asc, rasc, asc.get(asc.size() - 1).t, episodeId, medians);
                    if (p.found && !Double.isNaN(prevProvStart)
                            && p.startSec < prevProvStart - 1e-9) {
                        quiet = Math.min(quiet, Math.max(0, got.size() - 1 - resolvedIdx));
                        prevProvStart = p.startSec;
                        provisionalStart = String.valueOf(p.startSec);
                    }
                }
                if (quiet >= lim.stopQuiet) {
                    out.stop = "quiet";
                    break;
                }
            }
        }
        if (lim.skipInteriorRec && !"cancelled".equals(out.stop)
                && !"bytes".equals(out.stop) && !"wall".equals(out.stop)
                && !"quiet".equals(out.stop)) {
            resolveDeferred(got, recs, deferred, durationSec, episodeId, medians, eyes, lim, wall0, out, log);
        }
        } finally {
            for (Deferred def : deferred) def.rgb = null;
        }
        if (out.stop.isEmpty()) {
            out.stop = "end";
        }
        // Bracket refinement: pickTimes drops a scene-cut keyframe < STEP_SEC after the
        // last kept story keyframe, so the first decision can sit one keyframe late.
        // Use the raw anchor (T3 start minus PAD, else the start itself) and binary-
        // search the dropped index keyframes strictly inside (tPrev, rawStart),
        // at most 4 decodes, stopping when the bracket width is <= 0.5 s.
        List<Det> preAsc = new ArrayList<Det>(got);
        Collections.sort(preAsc, (a, b) -> Double.compare(a.t, b.t));
        List<CreditsRule.RecFrame> preRasc = new ArrayList<CreditsRule.RecFrame>(recs);
        Collections.sort(preRasc, (a, b) -> Double.compare(a.t, b.t));
        Result pre = decide(preAsc, preRasc, durationSec, episodeId, medians);
        if (pre.found && lim.keyframesAsc != null && !lim.keyframesAsc.isEmpty()) {
            double rawStart = "T3".equals(pre.rule) ? pre.startSec - CreditsRule.PAD : pre.startSec;
            double tPrev = Double.NaN;
            for (Det d : preAsc) {
                if (d.t < rawStart - 1e-6 && (Double.isNaN(tPrev) || d.t > tPrev)) {
                    tPrev = d.t;
                }
            }
            if (!Double.isNaN(tPrev) && !Double.isNaN(rawStart) && rawStart > tPrev) {
                List<Double> cands = new ArrayList<Double>();
                for (double kf : lim.keyframesAsc) {
                    if (kf > tPrev + 1e-6 && kf < rawStart - 1e-6) {
                        boolean have = false;
                        for (Det d : preAsc) {
                            if (Math.abs(d.t - kf) < 1e-6) {
                                have = true;
                                break;
                            }
                        }
                        if (!have) {
                            cands.add(kf);
                        }
                    }
                }
                Collections.sort(cands);
                double lo = tPrev, hi = rawStart;
                int decodes = 0;
                while (hi - lo > 0.5 + 1e-9 && decodes < 4) {
                    List<Double> inside = new ArrayList<Double>();
                    for (double kf : cands) {
                        if (kf > lo + 1e-6 && kf < hi - 1e-6) {
                            inside.add(kf);
                        }
                    }
                    if (inside.isEmpty()) {
                        break;
                    }
                    double mid = inside.get(inside.size() / 2);
                    if (got.size() >= lim.maxFrames) break;
                    if (eyes.bytesRead() > lim.maxBytes) break;
                    if (System.currentTimeMillis() - wall0 > lim.maxWallMs) break;
                    if (eyes.cancelled()) break;
                    // Low memory aborts the scan at once, like the main loop above
                    // (defect 3: never swallow DemuxException into a plain break that
                    // runs more decodes on a low-memory box).
                    checkMemory(eyes, log);
                    if (pastLastKeyframe(mid, lastKf)) {
                        cands.remove(Double.valueOf(mid));
                        continue;
                    }
                    Det d;
                    try {
                        d = eyes.detect(mid);
                    } catch (Exception e) {
                        // A busy decoder aborts the scan at once, like the main loop
                        // above (defect 3: never swallow it into a break that keeps
                        // decoding on the playing player's decoder).
                        if (isDecoderBusy(e)) {
                            abortBusy(e, log);
                        }
                        if (log != null) log.log("credits-text skip t=" + mid + " err="
                                + e.getClass().getSimpleName() + " msg=" + shortMsg(e));
                        if (isNoRange(e) && lim.maxNoRange > 0 && ++noRange >= lim.maxNoRange) break;
                        // A failed decode still spent the ranged read: count it so
                        // repeated errors cannot bypass the decode cap (defect 5).
                        decodes++;
                        cands.remove(Double.valueOf(mid));
                        continue;
                    }
                    noRange = 0;
                    out.frames++;
                    out.detMs += d.detMs;
                    out.decodeMs += d.decodeMs;
                    // Every attempted decode counts toward the bracket budget, even
                    // when recognition below throws (defect 5: error paths must not
                    // bypass the 4-decode cap).
                    decodes++;
                    CreditsRule.RecFrame rf = new CreditsRule.RecFrame();
                    rf.t = d.t;
                    long rec = 0;
                    boolean nearEvidence = !Double.isNaN(evidenceT) && Math.abs(evidenceT - d.t) <= 8.0;
                    boolean wantsWords = needsWords(d, durationSec);
                    if (wantsWords) {
                        evidenceT = d.t;
                        nearEvidence = true;
                    }
                    if (wantsWords || nearEvidence) {
                        try {
                            rec = recognizeCapped(eyes, d, rf);
                        } catch (Exception e) {
                            if (log != null) log.log("credits-text skip t=" + mid + " err="
                                    + e.getClass().getSimpleName() + " msg=" + shortMsg(e));
                            cands.remove(Double.valueOf(mid));
                            continue;
                        }
                        out.recMs += rec;
                    }
                    frameTiming(log, d, rec);
                    takePicture(d, log, lim.keyframesAsc);
                    got.add(d);
                    recs.add(rf);
                    preAsc.add(d);
                    Collections.sort(preAsc, (a, b) -> Double.compare(a.t, b.t));
                    preRasc.add(rf);
                    Collections.sort(preRasc, (a, b) -> Double.compare(a.t, b.t));
                    cands.remove(Double.valueOf(mid));
                    Result step = decide(preAsc, preRasc, durationSec, episodeId, medians);
                    double stepRaw = step.found
                            ? ("T3".equals(step.rule) ? step.startSec - CreditsRule.PAD : step.startSec)
                            : Double.NaN;
                    boolean creditsLike = (!Double.isNaN(stepRaw) && stepRaw <= mid + 1e-6)
                            || ("T3".equals(pre.rule) && (hasLexLine(rf)
                                    || isLayoutFrame(d, durationSec) || hasActiveText(rf)));
                    if (creditsLike) {
                        hi = mid;
                    } else {
                        lo = mid;
                    }
                }
            }
        }
        // The guard was fitted on the 4 s coarse grid: the 2 s preview refill is not shown to it.
        List<Det> coarseAsc = new ArrayList<Det>(got);
        Collections.sort(coarseAsc, (a, b) -> Double.compare(a.t, b.t));
        if (withPreview && !"cancelled".equals(out.stop) && timesAsc != null && !timesAsc.isEmpty()) {
            refinePreviewZone(got, recs, durationSec, episodeId, medians, eyes, lim, log,
                    out, wall0);
            if (lim.skipInteriorRec && !"cancelled".equals(out.stop)
                    && pickDeferred(deferred, -Double.MAX_VALUE, Double.MAX_VALUE, true, 0) != null) {
                List<Det> pa = new ArrayList<Det>(got);
                Collections.sort(pa, (a, b) -> Double.compare(a.t, b.t));
                List<CreditsRule.RecFrame> pra = new ArrayList<CreditsRule.RecFrame>(recs);
                Collections.sort(pra, (a, b) -> Double.compare(a.t, b.t));
                Result postPv = decide(pa, pra, durationSec, episodeId, medians);
                if (!postPv.found || !"TAILRUN".equals(postPv.rule)) {
                    resolveDeferred(got, recs, deferred, durationSec, episodeId, medians,
                            eyes, lim, wall0, out, log);
                }
            }
        }
        List<Det> asc = new ArrayList<Det>(got);
        Collections.sort(asc, (a, b) -> Double.compare(a.t, b.t));
        List<CreditsRule.RecFrame> rasc = new ArrayList<CreditsRule.RecFrame>(recs);
        Collections.sort(rasc, (a, b) -> Double.compare(a.t, b.t));
        Result fin = decide(asc, rasc, durationSec, episodeId, medians);
        out.found = fin.found;
        out.startSec = fin.startSec;
        out.endSec = fin.endSec;
        out.rule = fin.rule;
        out.cardOnly = fin.cardOnly;
        out.previewFound = fin.previewFound;
        out.previewStartSec = fin.previewStartSec;
        out.previewRule = fin.previewRule;
        out.previewText = fin.previewText;
        applyGuard(out, coarseAsc, asc, lim.keyframesAsc, durationSec, log);
        out.bytes = eyes.bytesRead();
        if (log != null) {
            log.log("credits-text timing frames=" + out.frames + " decMs=" + out.decodeMs
                    + " detMs=" + out.detMs + " recMs=" + out.recMs + " wallMs="
                    + (System.currentTimeMillis() - wall0) + " stop=" + out.stop);
            logCjkFlags(log, asc, rasc, durationSec, fin);
            if (withPreview && !"cancelled".equals(out.stop)) {
                logCard(log, asc, rasc, durationSec, fin);
            }
        }
        try {
            long peak = eyes.peakNativeBytes();
            if (peak > 0) {
                out.peakNativeMB = peak / (1024 * 1024);
            }
        } catch (Throwable ignored) {
            // Peak stays unknown.
        }
        return out;
    }
}

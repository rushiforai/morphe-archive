package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Credits-over-story guard: decides, from the picture statistics of the frames the text scan
 * already decoded, whether the text start the scan found is safe to skip automatically.
 *
 * <p>Owner rule: names that run over a still-progressing story scene are STORY, not credits.
 * The credits roll starts at the first sustained run of non-story background after the first
 * text: black, or a picture that does not change (a held card). Before that start the result
 * is a mark only (a button), never an automatic skip. The text scan itself cannot tell the two
 * apart (its start is the first name), so this class reads the frames the scan holds.
 *
 * <p>Rule, all thresholds in {@link Params}:
 * <ul>
 * <li>An EDGE between two consecutive scanned frames is "non-story" when their outside-box
 * signatures differ by at most {@code stillDiff} ({@link FrameStats#diff}), or when both are
 * dark ({@code meanOut < DARK_MEAN}, {@code stdOut < DARK_STD}, the R6 gate) and differ by at
 * most {@code darkDiff}. A pair whose signatures cannot be compared is not an edge.</li>
 * <li>The ROLL starts at the first frame of the first run of at least {@code runFrames}
 * consecutive frames, at or after the first text frame, that are linked by non-story edges and
 * of which at least {@code minTextFrames} carry text boxes (a held logo card alone is not a
 * roll), OR at the first frame of a sustained bright moving credits roll (at least
 * {@code movingRollMinFrames} dense structured credits frames spanning at least
 * {@code movingRollMinSec} seconds with at least {@code movingRollMinMoved} box-movement
 * transitions and at least one third of dense transitions moving, bridging at most a
 * brief dip within {@code movingRollBridgeSec} once an established moving prefix is seen
 * (and at most one sparse frame within {@code stingerSec} after such a prefix),
 * splitting across static dense prefixes (preserved across within-gap unmoved
 * dropouts), across more than 2
 * consecutive unmoved dense steps, and across wider gaps (so a >= 15 s multi-frame story gap
 * starts a new run; a >= 15 s subtitled/sparse story run then ends the skip via the end rule).
 * When both exist, the earlier roll start wins.</li>
 * <li>Roll found: AUTO, start = max(overlayStart + trim, rollStart). No roll: MARK, start =
 * overlayStart + trim, never auto-skipped. The start never moves earlier than the text start.
 * An AUTO range holding {@code stingerSec} or more with no scanned frame becomes MARK (frame-gap).</li>
 * <li>End: the last credits frame before the first changing story run
 * (at least {@code stingerFrames} frames spanning at least {@code stingerSec}), whether that
 * run sits in the middle of the credits or trails into the file end; else the end of the file.
 * Bright frames count as story once a moving roll exists anywhere ahead (even when the
 * classic roll won the start), so a subtitled C-part ends the skip; dark frames with
 * fewer than credits-like box counts are judged by picture change alone, so a subtitled
 * night scene ends the skip too. Dense credits frames and still/dark-unchanging frames
 * stay non-story.
 * Only runs beginning after the decided start count, else the trailing result stands, so
 * the end never precedes the start and never moves later than the trailing rule gave.
 * The credits that follow a middle run get no second skip span: they play.</li>
 * </ul>
 * Safe direction by construction: every change relative to today's result is a LATER start, a
 * button instead of an automatic skip, or an EARLIER end. Pure, no Android, no logging.
 */
public final class CreditsGuard {
    private CreditsGuard() {
    }

    /** Thresholds. The defaults are the values fitted on the 78-episode bench (see the report). */
    public static final class Params {
        /** Max signature difference (0..254) for two frames to count as the same picture. */
        public double stillDiff = 3.0;
        /** Same, when both frames also pass the dark gate. */
        public double darkDiff = 6.0;
        /** Frames in a row (linked by edges) that make a roll. */
        public int runFrames = 3;
        /** Seconds the start moves inward from the first text frame. */
        public double trimSec = 4.0;
        /** Frames of a run that must carry text (a held logo card alone is not a roll). */
        public int minTextFrames = 2;
        /** Trailing text-free bright changing frames that end the credits (stinger). */
        public int stingerFrames = 3;
        /** Minimum seconds the stinger spans. */
        public double stingerSec = 15.0;
        /** Max signature difference for a dark text-free frame to stay non-story (255 restores old rule). */
        public double stingerDarkDiff = 6.0;
        /** Max boxes on a bright changing stinger frame when no moving roll exists
         * (with a moving roll ahead, sparse subtitle/overlay frames end the skip). */
        public int stingerMaxBoxes = 1;
        /** Min dense rolling-credits frames for bright moving credits to auto-skip (0 disables). */
        public int movingRollMinFrames = 8;
        /** Min span (seconds) from first to last dense frame of a bright moving credits roll. */
        public double movingRollMinSec = 48.0;
        /** Min box-movement transitions inside a bright moving credits roll (rejects static signs/HUD). */
        public int movingRollMinMoved = 5;
        /** Max gap (seconds) bridged inside a bright moving credits roll. */
        public double movingRollMaxGapSec = 24.0;
        /** Max multi-sparse-frame dip (seconds) bridged inside a bright moving credits roll. */
        public double movingRollBridgeSec = 10.0;

        public Params copy() {
            Params p = new Params();
            p.stillDiff = stillDiff;
            p.darkDiff = darkDiff;
            p.runFrames = runFrames;
            p.minTextFrames = minTextFrames;
            p.trimSec = trimSec;
            p.stingerFrames = stingerFrames;
            p.stingerSec = stingerSec;
            p.stingerDarkDiff = stingerDarkDiff;
            p.stingerMaxBoxes = stingerMaxBoxes;
            p.movingRollMinFrames = movingRollMinFrames;
            p.movingRollMinSec = movingRollMinSec;
            p.movingRollMinMoved = movingRollMinMoved;
            p.movingRollMaxGapSec = movingRollMaxGapSec;
            p.movingRollBridgeSec = movingRollBridgeSec;
            return p;
        }
    }

    /** One scanned frame as the guard sees it. */
    public static final class Frame {
        public final double t;
        public final int boxes;
        public final double meanOut;
        public final double stdOut;
        /** {@link FrameStats#signature} or null when the frame carried no pixels. */
        public final byte[] sig;
        /** True when box geometry matches dense structured credits (not story overlay/signs/subtitles). */
        public final boolean denseCredits;
        /** True when boxes moved/changed relative to the previous dense credits frame (not static HUD). */
        public final boolean boxesMoved;

        public Frame(double t, int boxes, double meanOut, double stdOut, byte[] sig) {
            this(t, boxes, meanOut, stdOut, sig, false, false);
        }

        public Frame(double t, int boxes, double meanOut, double stdOut, byte[] sig,
                     boolean denseCredits, boolean boxesMoved) {
            this.t = t;
            this.boxes = boxes;
            this.meanOut = meanOut;
            this.stdOut = stdOut;
            this.sig = sig;
            this.denseCredits = denseCredits;
            this.boxesMoved = boxesMoved;
        }

        boolean dark() {
            return meanOut < CreditsTextScan.DARK_MEAN && stdOut < CreditsTextScan.DARK_STD;
        }
    }

    public static final int AUTO = 0;
    public static final int MARK = 1;
    /** No picture statistics at all (fakes, old logs): the caller keeps today's behaviour. */
    public static final int NONE = 2;

    /** The guard's answer. */
    public static final class Decision {
        public int mode = NONE;
        /** Start to store (valid for AUTO and MARK). */
        public double startSec = Double.NaN;
        /** First frame of the non-story run, NaN when there is none. */
        public double rollStartSec = Double.NaN;
        /** End of the credits (last credits frame + one step), or the end of the file. */
        public double endSec = Double.NaN;
        public String why = "";

        @Override
        public String toString() {
            return (mode == AUTO ? "AUTO" : mode == MARK ? "MARK" : "NONE") + " start="
                    + String.format(Locale.ROOT, "%.1f", startSec) + " roll="
                    + String.format(Locale.ROOT, "%.1f", rollStartSec) + " end="
                    + String.format(Locale.ROOT, "%.1f", endSec) + " " + why;
        }
    }

    /** Are frames a and b the same non-story picture (held card or black)? */
    static boolean edge(Frame a, Frame b, Params p) {
        double d = FrameStats.diff(a.sig, b.sig);
        if (Double.isNaN(d)) {
            return false;
        }
        if (d <= p.stillDiff) {
            return true;
        }
        return a.dark() && b.dark() && d <= p.darkDiff;
    }

    /**
     * Decide for the text start {@code overlayStart} (today's result of
     * {@link CreditsTextScan#decide}) over the scanned frames (ascending by t, any spacing),
     * {@code eof} the file duration.
     */
    public static Decision decide(List<Frame> framesAsc, double overlayStart, double eof,
                                  Params p) {
        Decision r = new Decision();
        r.endSec = eof;
        if (p == null) {
            p = new Params();
        }
        if (!Double.isFinite(overlayStart)) {
            r.why = "no-start";
            return r;
        }
        if (!(eof > overlayStart)) { // 0, NaN or before the text: nothing to clamp against
            r.why = "no-eof";
            return r;
        }
        double markStart = overlayStart + p.trimSec;
        if (markStart >= eof) {
            markStart = overlayStart; // too close to the end of the file to trim inward
        }
        r.startSec = markStart;
        int n = framesAsc == null ? 0 : framesAsc.size();
        int sigs = 0;
        int first = n;
        for (int i = 0; i < n; i++) {
            Frame f = framesAsc.get(i);
            if (f.sig != null) {
                sigs++;
            }
            if (first == n && f.t >= overlayStart - 1e-6) {
                first = i;
            }
        }
        if (sigs == 0) {
            r.why = "no-pictures";
            return r;
        }
        int need = Math.max(2, p.runFrames);
        int roll = -1;
        int runStart = first;
        for (int i = first; i < n && roll < 0; i++) {
            boolean linked = i + 1 < n && edge(framesAsc.get(i), framesAsc.get(i + 1), p);
            if (linked) {
                continue;
            }
            // frames runStart..i form one maximal run of the same non-story picture
            if (i - runStart + 1 >= need && textFrames(framesAsc, runStart, i) >= p.minTextFrames) {
                roll = runStart;
            }
            runStart = i + 1;
        }
        int movingRoll = movingRollStart(framesAsc, first, p);
        boolean usedMoving = movingRoll >= 0 && (roll < 0 || movingRoll < roll);
        if (usedMoving) {
            roll = movingRoll;
        }
        if (roll < 0) {
            r.mode = MARK;
            r.why = "no-roll";
        } else {
            r.rollStartSec = framesAsc.get(roll).t;
            r.mode = AUTO;
            r.startSec = Math.max(markStart, r.rollStartSec);
            if (usedMoving) {
                r.why = r.rollStartSec <= markStart ? "moving-roll-at-text" : "moving-roll-later";
            } else {
                r.why = r.rollStartSec <= markStart ? "roll-at-text" : "roll-later";
            }
        }
        // Only story runs that begin after the decided start count: a run that ends at or
        // before the start leaves the trailing result standing, so the end never moves later
        // than before and never precedes the start.
        int from = Math.max(first, 0);
        double startT = r.startSec;
        // The end rule gets "a moving roll exists", not "the moving roll won the start":
        // a classic roll winning (or tying) the start must not hide a subtitled C-part
        // behind the moving roll that follows. Only an earlier end can result.
        boolean movingRollFound = movingRoll >= 0;
        double before = trailingEndOf(framesAsc, from, eof, p, movingRollFound);
        double mid = endOf(framesAsc, from, eof, p, startT, movingRollFound);
        if (!(mid > startT)) { // computed end not after the start: keep the trailing result
            mid = before;
        }
        r.endSec = Math.min(mid, before); // only shorten
        if (r.startSec >= r.endSec - 1.0) { // never an automatic skip over an inverted range
            r.mode = MARK;
            r.startSec = markStart;
            r.rollStartSec = Double.NaN; // a MARK has no roll: the store would re-promote it to an automatic skip
            if (roll >= 0) { // keep "no-roll" when there was no roll to begin with
                r.why = "start-after-end";
            }
        }
        // A stretch of stingerSec or more inside the range with no scanned frame may hold story
        // the end rule cannot see (it needs scanned frames): a button, never an automatic skip.
        // Start and end stay; only AUTO turns into MARK.
        if (r.mode == AUTO && longestUnscanned(framesAsc, r.startSec, r.endSec) >= p.stingerSec - 1e-6) {
            r.mode = MARK;
            r.rollStartSec = Double.NaN; // a MARK has no roll (see above)
            r.why = "frame-gap";
        }
        return r;
    }

    /** Longest part of [from, to] with no scanned frame in it; {@code to} counts as the last point. */
    static double longestUnscanned(List<Frame> f, double from, double to) {
        double prev = Double.NEGATIVE_INFINITY, worst = 0;
        for (int i = 0; i <= f.size(); i++) {
            double t = i < f.size() ? f.get(i).t : to;
            worst = Math.max(worst, Math.min(t, to) - Math.max(prev, from));
            prev = Math.max(prev, t);
        }
        return worst;
    }

    /**
     * First frame index of a sustained bright moving credits roll at or after {@code first}, or -1.
     * Requires at least {@code movingRollMinFrames} dense structured credits frames spanning at
     * least {@code movingRollMinSec} seconds with at least {@code movingRollMinMoved} box-movement
     * transitions (and at least a third of dense-to-dense steps moving), bridging at most a
     * brief dip within {@code movingRollBridgeSec} once an established moving prefix
     * ({@code denseCount >= 4, movedCount >= 2}) is seen, and at most one sparse frame
     * within {@code stingerSec} after such a prefix; an isolated dense frame never bridges
     * across sparse frames; splits across static dense prefixes (preserved across
     * within-gap unmoved dropouts), across more than 2
     * consecutive unmoved dense steps, and across wider gaps (so a >= 15 s multi-frame story
     * gap starts a new run).
     */
    static int movingRollStart(List<Frame> framesAsc, int first, Params p) {
        if (p.movingRollMinFrames <= 0 || framesAsc == null || first < 0 || first >= framesAsc.size()) {
            return -1;
        }
        int n = framesAsc.size(), firstIdx = -1, lastIdx = -1, lastDenseIdx = -1;
        int denseCount = 0, movedCount = 0, unmovedRun = 0, sparseSinceLast = 0;
        boolean staticPrev = false;
        for (int i = first; i < n; i++) {
            Frame f = framesAsc.get(i);
            if (!f.denseCredits) {
                if (lastDenseIdx >= 0) sparseSinceLast++;
                continue;
            }
            double gap = lastDenseIdx >= 0 ? f.t - framesAsc.get(lastDenseIdx).t : Double.NaN;
            boolean withinMaxGap = lastDenseIdx >= 0 && gap >= -1e-6
                    && gap <= p.movingRollMaxGapSec + 1e-6;
            boolean bridged = withinMaxGap
                    && (sparseSinceLast == 0
                        || (denseCount >= 4 && movedCount >= 2
                            && ((sparseSinceLast == 1 && gap < p.stingerSec - 1e-6)
                                || gap <= p.movingRollBridgeSec + 1e-6)));
            lastDenseIdx = i;
            sparseSinceLast = 0;
            if (!bridged) {
                if (denseCount > 0 && isMovingRollRun(framesAsc, firstIdx, lastIdx, denseCount, movedCount, p)) {
                    return firstIdx;
                }
                boolean unmovedPrefix = staticPrev || (denseCount > 0 && movedCount == 0);
                denseCount = 0;
                staticPrev = unmovedPrefix && withinMaxGap;
            }
            if (denseCount == 0) {
                if (staticPrev && !f.boxesMoved) continue;
                firstIdx = lastIdx = i;
                denseCount = 1;
                movedCount = unmovedRun = 0;
                staticPrev = false;
                continue;
            }
            if (f.boxesMoved) {
                lastIdx = i;
                denseCount++;
                movedCount++;
                unmovedRun = 0;
            } else if (movedCount == 0 || unmovedRun + 1 > 2) {
                if (isMovingRollRun(framesAsc, firstIdx, lastIdx, denseCount, movedCount, p)) {
                    return firstIdx;
                }
                denseCount = 0;
                staticPrev = true;
            } else {
                lastIdx = i;
                denseCount++;
                unmovedRun++;
            }
        }
        return denseCount > 0 && isMovingRollRun(framesAsc, firstIdx, lastIdx, denseCount, movedCount, p)
                ? firstIdx : -1;
    }

    private static boolean isMovingRollRun(List<Frame> framesAsc, int firstIdx, int lastIdx,
                                           int denseCount, int movedCount, Params p) {
        if (firstIdx < 0 || lastIdx <= firstIdx || denseCount < p.movingRollMinFrames) {
            return false;
        }
        double span = framesAsc.get(lastIdx).t - framesAsc.get(firstIdx).t;
        if (span + 1e-6 < p.movingRollMinSec) {
            return false;
        }
        int transitions = denseCount - 1;
        return movedCount >= p.movingRollMinMoved && movedCount * 3 >= transitions;
    }

    private static int textFrames(List<Frame> f, int from, int to) {
        int c = 0;
        for (int i = from; i <= to; i++) {
            if (f.get(i).boxes > 0) {
                c++;
            }
        }
        return c;
    }

    /**
     * End of the credits: the last credits frame before the first changing
     * story run (at least {@code stingerFrames} frames spanning at least {@code stingerSec})
     * that begins after the decided credits start, whether that run sits in the middle of
     * the credits or trails into the file end; else eof. Only shortens: a run needs a
     * credits frame before it, and the end never moves past eof. Short gaps inside
     * a credits roll stay one credits run: they fail the same minimum run the trailing
     * rule uses. A run that ends at or before the start does not count (see {@code decide}).
     */
    static double endOf(List<Frame> f, int from, double eof, Params p, double startT) {
        return endOf(f, from, eof, p, startT, false);
    }

    static double endOf(List<Frame> f, int from, double eof, Params p, double startT,
                        boolean movingRoll) {
        int n = f.size();
        int i = from;
        while (i < n) {
            if (!isStory(f, i, p, movingRoll)) {
                i++;
                continue;
            }
            int runStart = i;
            while (i + 1 < n && isStory(f, i + 1, p, movingRoll)) {
                i++;
            }
            int runEnd = i; // inclusive: frames runStart..runEnd all look like story
            // the gap the story occupies: until the credits resume, else until the file end
            double afterT = runEnd + 1 < n ? f.get(runEnd + 1).t : eof;
            if (runEnd - runStart + 1 >= p.stingerFrames && runStart > from
                    && f.get(runStart).t > startT
                    && afterT - f.get(runStart).t >= p.stingerSec) {
                return f.get(runStart - 1).t; // last credits frame: the skip never covers story
            }
            i++;
        }
        return eof;
    }

    /**
     * End of the credits before the middle-run rule: the last credits frame before a
     * trailing changing story run, else eof. The reference the middle-run
     * rule shortens from, and the fallback when a middle run ends at or before the start.
     */
    static double trailingEndOf(List<Frame> f, int from, double eof, Params p) {
        return trailingEndOf(f, from, eof, p, false);
    }

    static double trailingEndOf(List<Frame> f, int from, double eof, Params p,
                                boolean movingRoll) {
        int n = f.size();
        int k = n;
        // trailing frames (from the file end backwards) that look like story, not credits
        while (k - 1 >= from && isStory(f, k - 1, p, movingRoll)) {
            k--;
        }
        int cnt = n - k;
        if (cnt >= p.stingerFrames && k > from && k < n) {
            double span = eof - f.get(k).t;
            if (span >= p.stingerSec) {
                return f.get(k - 1).t; // last credits frame: the skip never lands inside the scene
            }
        }
        return eof;
    }

    /** CR-28: seconds after the last frame that showed names, when another picture is known to follow. */
    static final double NAMES_MARGIN_S = 1.0;
    /** CR-28: names on the file's last keyframe count to the file's end when no more than this is left (JoJo S6E1 10.3 s, Cyberpunk S2E2 9.2 s). */
    static final double NAMES_TAIL_S = 12.0;
    /** CR-28: fewer text boxes than this are a subtitle or a sign, not names. */
    static final int NAMES_MIN_BOXES = 3;
    /** CR-28: between the range and the names one unknown picture may stand, in at most this long (Cyberpunk S2E2: an end card, 6.0 s). */
    static final double NAMES_CARD_S = 8.0;

    /**
     * CR-28: the last unbroken run of names OBSERVED on the scanned frames, as {from, end}, or null: a credits range that
     * ends at {@code from} or later may be lengthened to {@code end}. {@link Decision#endSec} is the file's end unless a
     * long scene was found, so it says nothing about where the names stop. The run is broken by a frame that looks like
     * story, by any other picture without names that is not black, and by two frames in a row without names; a lone frame
     * with text ({@link Params#minTextFrames}) is a card or a logo, not a run. {@code end} is the last frame with names plus
     * {@link #NAMES_MARGIN_S}; it is the file's end only when the file has no keyframe after that frame (nothing more could
     * be read) and at most {@link #NAMES_TAIL_S} are left; never past the guard's end. {@code from} is the join distance
     * before the first name, or the last scene in it. Pure.
     */
    public static double[] namesRun(List<Frame> f, double textStart, double guardEnd, double eof, List<Double> keyframesAsc, Params p) {
        int last = -1, first = -1, seen = 0, without = 0;
        for (int i = 0; i < f.size() && f.get(i).t <= guardEnd + 1e-6; i++) {
            if (f.get(i).t >= textStart - 1e-6 && names(f, i, p)) last = i;
        }
        for (int i = last; i >= 0 && f.get(i).t >= textStart - 1e-6; i--) {
            if (names(f, i, p)) {
                first = i;
                seen++;
                without = 0;
            } else if (++without > 1 || !f.get(i).dark() || scene(f, i, p)) break;
        }
        if (seen < p.minTextFrames) return null;
        double t = f.get(last).t, end = t + NAMES_MARGIN_S, lastKf = CreditsTextScan.lastKeyframe(keyframesAsc);
        if (last == f.size() - 1 && lastKf <= t + 0.01 && eof - t <= NAMES_TAIL_S) end = eof;
        double from = f.get(first).t - app.tikkamasalla.stremio.oneahead.EdgeMerge.CREDITS_JOIN_S;
        for (int i = first - 1, scenes = 0; i > 0 && f.get(i).t > from; i--) {
            if (scene(f, i, p) && (++scenes > 1 || f.get(i + 1).t - f.get(i - 1).t > NAMES_CARD_S)) from = f.get(i).t;
        }
        return new double[]{from, Math.min(end, Math.min(eof, guardEnd))};
    }

    /** CR-28: a frame that looks like story; an empty black one (its picture has no spread at all) does not. */
    private static boolean scene(List<Frame> f, int i, Params p) {
        return isStory(f, i, p, true) && !(f.get(i).dark() && f.get(i).stdOut < 0.5);
    }

    /** CR-28: a dense credits layout, or some text on black or on a picture that stands still. */
    private static boolean names(List<Frame> f, int i, Params p) {
        Frame c = f.get(i);
        return c.denseCredits || c.boxes >= NAMES_MIN_BOXES && (c.dark() || i > 0 && edge(f.get(i - 1), c, p)) && !isStory(f, i, p, true);
    }

    private static boolean isStory(List<Frame> f, int i, Params p) {
        return isStory(f, i, p, false);
    }

    private static boolean isStory(List<Frame> f, int i, Params p, boolean movingRoll) {
        Frame c = f.get(i);
        if (c.denseCredits || i == 0) {
            return false;
        }
        // Bright: once a moving roll exists anywhere ahead, sparse subtitle/overlay
        // frames over changing footage end the skip even when the classic roll won the
        // start. Dark: frames with credits-like box counts stay non-story (dense
        // credits over dark footage share the diff gate with night story scenes; the
        // count tells them apart where dense flags are absent, e.g. log replay), while
        // frames with fewer boxes are judged by picture change, so a subtitled night
        // scene ends the skip. Only an earlier end can result.
        boolean dark = c.meanOut <= CreditsTextScan.DARK_MEAN;
        if (dark ? c.boxes >= CreditsTextScan.TAIL_RUN_MIN_BOXES
                 : (!movingRoll && c.boxes > p.stingerMaxBoxes)) {
            return false;
        }
        Frame prev = f.get(i - 1);
        double d = FrameStats.diff(prev.sig, c.sig);
        if (Double.isNaN(d)) {
            // a text-heavy credits frame before it shares too few cells: the bright text-free
            // frame is still the first stinger frame (both signatures exist, just not comparable)
            return !dark && prev.sig != null && c.sig != null;
        }
        return d > (dark ? p.stingerDarkDiff : p.stillDiff);
    }

    /** Build guard frames from a scan's detections (signature from the held RGB). */
    public static List<Frame> fromDets(List<CreditsTextScan.Det> detsAsc, int w, int h) {
        List<Frame> out = new ArrayList<Frame>();
        CreditsTextScan.Det prevDense = null;
        for (CreditsTextScan.Det d : detsAsc) {
            boolean dense = CreditsTextScan.isDenseCreditsFrame(d);
            boolean moved = dense && prevDense != null
                    && CreditsTextScan.sameBoxFrac(prevDense.boxes, d.boxes)
                    <= CreditsTextScan.tailRunMaxSameFrac;
            if (dense) {
                prevDense = d;
            }
            out.add(new Frame(d.t, d.boxes.size(), d.meanOut, d.stdOut,
                    d.sig != null ? d.sig : FrameStats.signature(d, w, h), dense, moved));
        }
        return out;
    }

    /**
     * Parse one {@link FrameStats#logLine} (a device log line) back into a frame, or null.
     * Lets the guard be replayed on a device run offline.
     */
    public static Frame fromLogLine(String line) {
        if (line == null || !line.contains("credits-text pic ")) {
            return null;
        }
        try {
            double t = Double.parseDouble(field(line, "t="));
            int boxes = Integer.parseInt(field(line, "boxes="));
            double mean = Double.parseDouble(field(line, "mean="));
            double std = Double.parseDouble(field(line, "std="));
            String hex = field(line, "sig=");
            byte[] sig = FrameStats.fromHex(hex);
            if (sig == null && !"-".equals(hex)) {
                return null;
            }
            return new Frame(t, boxes, mean, std, sig);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    private static String field(String line, String key) {
        int i = line.indexOf(" " + key);
        if (i < 0) {
            throw new IllegalArgumentException(key);
        }
        i += key.length() + 1;
        int j = line.indexOf(' ', i);
        return j < 0 ? line.substring(i).trim() : line.substring(i, j);
    }
}

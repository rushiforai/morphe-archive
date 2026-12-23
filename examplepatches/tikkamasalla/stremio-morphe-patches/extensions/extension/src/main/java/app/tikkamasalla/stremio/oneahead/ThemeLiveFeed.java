package app.tikkamasalla.stremio.oneahead;

import java.util.List;

/**
 * Feeds one {@link ThemeLive} from the listener's heard audio and keeps the contiguity contract: the
 * instance only ever sees one unbroken stretch of audio. A hole of up to {@link #HOLE_S} in the heard
 * spans is already silence in the listener's buffer and is passed on as it is; any longer gap (a seek, a
 * dropped span, audio that was never decoded) ends the instance and starts a NEW one at the next heard span
 * with its own offset, so no edge is ever shifted by a missing stretch. Pure Java; one poll per couple of
 * seconds from the stage's own thread (never the listener's worker).
 *
 * Raw audio is the listener's 4 kHz mono; it goes to the matcher's 8 kHz through a 6-point interpolator
 * (the matcher band is 80-1500 Hz, so nothing above 2 kHz is lost).
 */
public final class ThemeLiveFeed {
    /** The heard audio of one window (head or tail) of the playing file. */
    public interface Source {
        /** Heard [start, end) spans on the file clock, ascending. */
        List<double[]> spans();

        /** Copies up to len raw 4 kHz samples starting at fromSec into dst; returns how many. */
        int read(double fromSec, float[] dst, int len);
    }

    public static final int RAW_SR = 4000;
    /** Longest gap passed on as silence; a longer one restarts the instance. */
    public static final double HOLE_S = 0.5;
    /** The newest second of a heard span is not read yet (the listener's thread is still writing it). */
    public static final double MARGIN_S = 1.0;
    /** A span after a gap must hold this much audio before the instance restarts on it. */
    public static final double RESTART_MIN_S = 5.0;
    public static final int MAX_RESTARTS = 6;
    /** At most this much audio goes to the matcher per poll: a backlog is fed over the next polls (no heap or CPU burst). */
    public static final double MAX_SLICE_S = 16.0;

    private final ThemeLive.Clip clip;
    private final double locateEveryS;
    private ThemeLive tl;
    /** Next raw sample to read, on the 4 kHz grid of the file clock. */
    private long cursor = -1;
    private int restarts, stalls;
    private volatile boolean cancelled;
    /** True from a (re)start until the first samples are read: there is no left context before the span. */
    private boolean fresh;
    private ThemeLive.Out last;
    /**
     * Episode-anchored start limits: an opening must start below headMax, an ending at or
     * above tailMin (the same limit a normal start has, whatever the viewer seeks to).
     * Uncapped by default so old direct uses behave as before; the stage sets them per kind.
     */
    private double headMaxStartS = Double.POSITIVE_INFINITY;
    private double tailMinStartS = Double.NEGATIVE_INFINITY;
    private boolean earlyLock = true;
    /** SP-143: instances created by this feed search sparsely while several chunks are in hand (ThemeLive.sparseSearch). */
    private boolean sparse = true;
    /** SP-143: the last poll() handed new sound to the matcher. */
    private boolean took;
    // ---- SP-130: sound heard after a jump back ---------------------------------------------------------
    // TV round ZTd: two episodes started at a saved position (89 s) and were taken back to the start. The
    // first instance began at 89 s; the sound heard from 2 s on was an EARLIER span, and poll() only ever
    // restarted on a later one, so the opening (1-91 s) was never searched: the instance stood at
    // "SEARCHING heard=93.2" for 83 s while the listener heard 2-72 s (Shadows House S1E5: 81.9 of 90 s of
    // the opening seen). A feed now goes back to unread sound before its instance's start while that
    // instance has located nothing, and no instance is ever restarted on sound an earlier one has read.
    /** File-clock stretches [from, to) that earlier instances of this feed have read. */
    private final java.util.ArrayList<double[]> read = new java.util.ArrayList<double[]>();
    /** File-clock start of the instance now running. */
    private double beganS;
    /** Restarts that went back (the rest went forward); the reason of the last restart ("back", "gap", "" for none). */
    private int backRestarts;
    private String lastRestart = "";
    /** SP-138: the last poll() left heard sound unread (see {@link #behind()}). */
    private boolean behind;

    public ThemeLiveFeed(ThemeLive.Clip clip, double locateEveryS) {
        this.clip = clip;
        this.locateEveryS = locateEveryS;
    }

    /** Enables or disables the SP-28 early lock on instances created by this feed (SP-28b: head and tail on). */
    public ThemeLiveFeed earlyLock(boolean on) { earlyLock = on; return this; }

    /** An opening may only start below this episode-clock second (HEAD_S): seeks past it never restart. */
    public ThemeLiveFeed capHeadTo(double maxStartS) { headMaxStartS = maxStartS; return this; }

    /** An ending may only start at or above this episode-clock second (tail window start). */
    public ThemeLiveFeed floorTailTo(double minStartS) { tailMinStartS = minStartS; return this; }

    /** SP-143 test seam: the old search on every chunk for instances created from now on. */
    ThemeLiveFeed sparseSearch(boolean on) { sparse = on; return this; }

    /** SP-143: poll() takes nothing below a quarter second of new sound; a hair more so that rounding never matters. */
    private static final double MIN_NEW_S = 0.26;

    /**
     * SP-143: {seconds of sound still missing before the matcher can take its next whole chunk (zero or less: one
     * is ready now), end of the heard stretch being read, the second this feed has read up to}, judged on the
     * listener's spans as they are now. The
     * stage waits by it instead of always half a second. Null when the last poll() took no sound, or when this
     * feed reads nothing. Reads only; never throws.
     */
    double[] ahead(List<double[]> sp) {
        try {
            if (!took || cancelled || tl == null || sp == null || sp.isEmpty()) return null;
            if (last != null && (last.phase == ThemeLive.Phase.VERIFIED || last.phase == ThemeLive.Phase.REJECTED)) return null;
            double cur = cursor / (double) RAW_SR;
            double end = run(sp, cur)[0];
            if (end < 0) return null;
            double waiting = Math.max(0.0, end - MARGIN_S - cur);
            double until = Math.max(MIN_NEW_S - waiting, ThemeLive.CHUNK_S + ThemeLive.HOLD_S - waiting - tl.pendingS());
            return new double[]{until, end, cur};
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * SP-143: the last poll() was this feed's first standing-still poll (the rule in poll(): a later span after a
     * gap takes over only once this stretch has stood still for two polls; a decoder pause is not a seek). The
     * stage then keeps its normal wait even when another feed of the type has a backlog, so the two polls are
     * never closer together than before, whether the later span is there at the first poll or appears between
     * the two.
     */
    boolean stallPending() {
        return !cancelled && tl != null && stalls == 1
                && (last == null || (last.phase != ThemeLive.Phase.VERIFIED && last.phase != ThemeLive.Phase.REJECTED));
    }

    public void cancel() {
        cancelled = true;
        if (tl != null) tl.cancel();
    }

    public int restarts() { return restarts; }

    /** SP-130: how many of the restarts went back to earlier sound. */
    public int backRestarts() { return backRestarts; }

    /** SP-130: "back" or "gap" for the last restart, "" before any; and where the running instance began. */
    public String lastRestart() { return lastRestart; }

    public double beganS() { return tl == null ? -1 : beganS + shiftS; }

    /** The song this feed matches (SP-120: the stage logs its prep timings). */
    ThemeLive.Clip clip() { return clip; }

    public ThemeLive.Out last() { return shift(last); }

    /** SP-355: this feed reads a copy whose sound runs {@code shiftS} earlier than the playing file: results are given on the playing file's clock. */
    private double shiftS;
    private ThemeLive.Out rawOut, movedOut;

    private double endCutS; // SP-359

    void shiftBy(double s) { shiftBy(s, 0); }

    void shiftBy(double s, double endCut) { shiftS = s; endCutS = endCut; rawOut = null; }

    private ThemeLive.Out shift(ThemeLive.Out o) {
        if (o == null || shiftS == 0 && endCutS == 0) return o;
        if (o != rawOut) { rawOut = o; movedOut = o.shifted(shiftS, endCutS); }
        return movedOut;
    }

    /**
     * SP-138: true while heard sound that the last poll() saw is still waiting to go to the matcher (the
     * {@link #MAX_SLICE_S} cap: a backlog after a late start or a jump back; or a later heard span after a gap,
     * which this instance never reads: the feed restarts on it two polls later; or the stretch being read is no
     * longer in the source). A later span counts from RESTART_MIN_S of unread sound on, like the restart itself: a
     * shorter leftover (the second or two heard at a saved position before a jump back) would otherwise keep the
     * memory out for the whole episode. What the matcher says then is older
     * than what was heard: a song that has already ended in the heard sound can still look alive.
     */
    boolean behind() { return behind; }

    /**
     * Feeds all remaining samples up to run[0] (at most MARGIN_S + 0.25 s past where
     * poll() stops) with flush=true, so a song ending at the buffer end still gets
     * fullReady. Still pushes an empty flush when nothing remains so HOLD_S flushes.
     */
    ThemeLive.Out flush(Source src) {
        if (last != null && (last.phase == ThemeLive.Phase.VERIFIED || last.phase == ThemeLive.Phase.REJECTED)) return last;
        if (cancelled) return last = dead("cancelled");
        List<double[]> sp = src.spans();
        if (sp.isEmpty() || tl == null) return last;
        double[] run = run(sp, cursor / (double) RAW_SR);
        if (run[0] < 0) return last;
        long upto = (long) Math.floor(run[0] * RAW_SR);
        int n = (int) (upto - cursor);
        if (n <= 0) {
            last = tl.push(new float[0], 0, 0, true);
            return last;
        }
        // Remainder after poll() is at most 1.25 s; chunk defensively so a direct
        // flush() without polls never bursts the heap.
        long at = cursor;
        while (at < upto && !cancelled) {
            int step = (int) Math.min(upto - at, (long) (MAX_SLICE_S * RAW_SR));
            boolean lastStep = at + step >= upto;
            float[] x = new float[step + 5];
            if (fresh) {
                float[] y = new float[step + 3];
                src.read(at / (double) RAW_SR, y, step + 3);
                System.arraycopy(y, 0, x, 2, step + 3);
                x[0] = x[1] = x[2];
                fresh = false;
            } else {
                src.read((at - 2) / (double) RAW_SR, x, step + 5);
            }
            last = tl.push(up2(x, step), 0, 2 * step, lastStep);
            at += step;
            if (last != null && (last.phase == ThemeLive.Phase.VERIFIED || last.phase == ThemeLive.Phase.REJECTED)) break;
        }
        cursor = upto;
        return last;
    }

    /** Latest result of the instance now running (null before any audio). */
    public ThemeLive.Out poll(Source src) { return shift(poll0(src)); }

    private ThemeLive.Out poll0(Source src) {
        took = false;
        if (last != null && (last.phase == ThemeLive.Phase.VERIFIED || last.phase == ThemeLive.Phase.REJECTED)) return last;
        if (cancelled) return last = dead("cancelled");
        List<double[]> sp = src.spans();
        if (sp.isEmpty()) {
            if (last != null) behind = true; // SP-138 (review): the heard sound is gone: a result in hand is stale
            return last;
        }
        if (tl == null) {
            double first = sp.get(0)[0];
            if (first >= headMaxStartS) return last = dead("beyond-head");
            if (first < tailMinStartS) {
                // SP-267: the listener's window can start a few ms below the floor (its length is whole seconds):
                // heard sound that reaches past the floor starts the ending at the floor's first sample, never below.
                double at = floorSample();
                first = -1;
                for (double[] s : sp) if (s[1] > at) { first = Math.max(s[0], at); break; }
                if (first < 0) return last;
            }
            begin(first);
        }
        // SP-130: unread sound BEFORE this instance's start (an earlier span, or the heard run itself now reaching
        // back) can only come from a jump back, so it needs no standing-still wait; but only while this instance
        // has located nothing: a located song stays ahead of whatever the viewer went back to.
        if (last == null || last.phase == ThemeLive.Phase.SEARCHING) {
            double back = -1;
            for (double[] s : sp) {
                if (s[0] >= beganS - HOLE_S) break;
                // an ending never starts below its floor: only the part of the span at or above it counts
                back = unreadIn(Math.max(s[0], tailMinStartS), Math.min(s[1], beganS));
                if (back >= 0) break;
            }
            if (back >= 0) {
                if (++restarts > MAX_RESTARTS) return last = dead("too-many-gaps");
                backRestarts++;
                lastRestart = "back";
                begin(back);
                stalls = 0;
            }
        }
        double[] run = run(sp, cursor / (double) RAW_SR);
        if (run[0] - MARGIN_S - cursor / (double) RAW_SR < 0.25) {
            // Nothing new in the stretch being read. A later span after a gap takes over only once this one
            // has stood still for two polls (a decoder pause is not a seek).
            // SP-138: this stretch is read; a later span after a gap is heard sound too, and so is everything when
            // the stretch itself is gone from the source (shed, or cleared by a seek): the result in hand is stale.
            behind = run[0] < 0 || run[1] >= 0;
            if (++stalls < 2 || run[1] < 0) return last;
            if (++restarts > MAX_RESTARTS) return last = dead("too-many-gaps");
            if (run[1] >= headMaxStartS) return last = dead("beyond-head");
            if (run[1] < tailMinStartS) return last;
            lastRestart = "gap";
            begin(run[1]);
            run = run(sp, cursor / (double) RAW_SR);
        }
        stalls = 0;
        long live = (long) Math.floor((run[0] - MARGIN_S) * RAW_SR);
        long upto = Math.min(live, cursor + (long) (MAX_SLICE_S * RAW_SR));
        if (run[0] < 0 || upto - cursor < RAW_SR / 4) {
            behind = run[0] < 0 || run[1] >= 0; // SP-138 (review): the early return judges it too
            return last;
        }
        int n = (int) (upto - cursor);
        float[] x = new float[n + 5];
        if (fresh) {
            float[] y = new float[n + 3];
            src.read(cursor / (double) RAW_SR, y, n + 3);
            System.arraycopy(y, 0, x, 2, n + 3);
            x[0] = x[1] = x[2];
            fresh = false;
        } else {
            src.read((cursor - 2) / (double) RAW_SR, x, n + 5);
        }
        last = tl.push(up2(x, n), 0, 2 * n, false);
        cursor = upto;
        behind = upto < live || run[1] >= 0; // SP-138: the slice cap, or a later span after a gap, left heard sound unread
        took = true;
        return last;
    }

    /**
     * {end of the heard run that holds (or starts within HOLE_S after) {@code at}, merging holes up to HOLE_S;
     * start of the first later span worth a restart, or -1 for either}.
     */
    private double[] run(List<double[]> sp, double at) {
        double end = -1, next = -1;
        for (double[] s : sp) {
            if (s[1] <= at) continue;
            if (end < 0 && s[0] <= at + HOLE_S) end = s[1];
            else if (end >= 0 && s[0] - end <= HOLE_S) end = Math.max(end, s[1]);
            // SP-130: only sound no instance has read is worth a restart (a span never read: its start, as before).
            else if (next < 0) next = unreadIn(s[0], s[1]);
        }
        return new double[]{end, next};
    }

    /**
     * SP-130: start of the first stretch of at least RESTART_MIN_S inside [a, b) that no instance of this feed
     * has read (the running one included), or -1. The read stretches are few (MAX_RESTARTS + 1 at most).
     */
    private double unreadIn(double a, double b) {
        double x = a;
        double cur = cursor / (double) RAW_SR;
        while (b - x >= RESTART_MIN_S) {
            double stop = b, jump = -1;
            for (int i = 0; i <= read.size(); i++) {
                double r0, r1;
                if (i < read.size()) {
                    r0 = read.get(i)[0];
                    r1 = read.get(i)[1];
                } else if (tl != null) {
                    r0 = beganS;
                    r1 = cur;
                } else {
                    break;
                }
                if (!(r1 > r0)) continue;
                if (x >= r0 - HOLE_S && x < r1) jump = Math.max(jump, r1);
                else if (r0 > x) stop = Math.min(stop, r0);
            }
            if (jump >= 0) {
                x = jump;
                continue;
            }
            if (stop - x >= RESTART_MIN_S) return x;
            x = stop;
        }
        return -1;
    }

    /** SP-267: the first sample on the 4 kHz grid at or above the ending floor (begin() keeps it exactly). */
    private double floorSample() {
        long k = (long) Math.ceil(tailMinStartS * RAW_SR);
        if ((double) k / RAW_SR < tailMinStartS) k++;
        return (double) k / RAW_SR;
    }

    private void begin(double startS) {
        if (tl != null) {
            tl.cancel();
            read.add(new double[]{beganS, cursor / (double) RAW_SR});
        }
        cursor = Math.round(startS * RAW_SR);
        beganS = cursor / (double) RAW_SR;
        fresh = true;
        // Review of SP-130: the ended instance's result must not outlive it. Today a restart is always followed by a
        // push in the same poll (a restart needs RESTART_MIN_S of sound, a push 1.25 s), so this changes nothing that
        // can be reached; it keeps "only while SEARCHING" and the stage from ever judging a dead instance's result.
        last = null;
        behind = false;
        tl = new ThemeLive(clip, cursor / (double) RAW_SR).locateEvery(locateEveryS).earlyLock(earlyLock).sparseSearch(sparse);
    }

    private static ThemeLive.Out dead(String why) {
        ThemeLive.Out o = new ThemeLive.Out();
        o.phase = ThemeLive.Phase.REJECTED;
        o.why = why;
        return o;
    }

    /**
     * x holds 2 samples of left context, n samples, 3 of right context (n + 5). Output 2n samples at 8 kHz:
     * the input sample itself, then the 6-point (3, -25, 150, 150, -25, 3) / 256 midpoint to the next one.
     */
    static float[] up2(float[] x, int n) {
        float[] out = new float[2 * n];
        for (int i = 0; i < n; i++) {
            int c = i + 2;
            out[2 * i] = x[c];
            out[2 * i + 1] = (3f * (x[c - 2] + x[c + 3]) - 25f * (x[c - 1] + x[c + 2]) + 150f * (x[c] + x[c + 1])) / 256f;
        }
        return out;
    }
}

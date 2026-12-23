package app.tikkamasalla.stremio.liveear;

import app.tikkamasalla.stremio.oneahead.OneAheadPlanner;
import app.tikkamasalla.stremio.oneahead.Track;

public final class LiveEarWindows {
    static final double CELL_SEC = 0.1;
    static final int HOLE_CELLS = 5; // 0.5 s max internal gap

    public final double durationSec, headLenSec, tailStartSec, tailLenSec;
    private final float[] head, tail;
    private final boolean[] headCov, tailCov;
    private boolean headDone, tailDone;

    public LiveEarWindows(double durationSec) {
        this.durationSec = durationSec;
        // LiveEar taps RAM during playback (zero network bytes), so the head reaches
        // 600 s (step-3 step 4): intros after a long cold open (lost e03 at 359 s)
        // stay inside the stored window. The fetched detector windows keep the
        // planner's 360 s cap (unfixable audio-only composites beyond it).
        this.headLenSec = Math.min(600.0, 0.25 * durationSec);
        this.tailStartSec = Math.max(0, durationSec - OneAheadPlanner.tailSec(durationSec));
        this.tailLenSec = Math.max(0, durationSec - tailStartSec);
        this.head = new float[(int) (headLenSec * Track.SR)];
        this.tail = new float[(int) (tailLenSec * Track.SR)];
        this.headCov = new boolean[cells(headLenSec)];
        this.tailCov = new boolean[cells(tailLenSec)];
    }

    private static int cells(double lenSec) {
        return Math.max(1, (int) Math.ceil(lenSec / CELL_SEC));
    }

    /** Returns true if a sample at {@code ptsUs} falls within head or (tail - preRollUs). */
    public boolean inWindow(long ptsUs, long preRollUs) {
        double t = ptsUs / 1e6;
        double preSec = Math.max(0.0, preRollUs / 1e6);
        boolean inHead = !headDone && t >= 0.0 && t < headLenSec + 1.0;
        boolean inTail = !tailDone && t >= (tailStartSec - preSec) && t < durationSec + 1.0;
        return inHead || inTail;
    }

    /**
     * Places one 4 kHz mono block. Returns a bitmask of newly completed windows: 1 = head,
     * 2 = tail. Fast-paths blocks completely outside both windows in O(1).
     */
    /** Test access only. */
    float[] headForTest() { return head; }

    /** Test access only. */
    float[] tailForTest() { return tail; }

    /** Test access only. */
    double tailStartSecForTest() { return tailStartSec; }

    public int place(short[] mono, int count, long ptsUs) {
        if (count <= 0 || (headDone && tailDone)) return 0;
        double sr = Track.SR;
        double baseSec = ptsUs / 1e6;
        double endSec = baseSec + count / sr;

        boolean overlapsHead = !headDone && endSec >= 0.0 && baseSec < headLenSec;
        boolean overlapsTail = !tailDone && endSec >= tailStartSec && baseSec < durationSec;
        if (!overlapsHead && !overlapsTail) {
            return 0;
        }

        int done = 0;
        // Sample positions are whole numbers counted from the buffer's first sample. Truncating t * sr per
        // sample (t = base + i / sr in floating point) landed many samples on the index before their own and
        // left the next one silent: about one sample in five was lost for buffers starting off the sample grid.
        // floor, as the per-sample truncation did for exact values; the small epsilon keeps a base that is
        // a whole sample in exact arithmetic (572561 stored as 572560.9999999) on its own slot.
        long baseAt = (long) Math.floor(baseSec * sr + 1e-6);
        long tailBaseAt = (long) Math.floor(tailStartSec * sr + 1e-6);
        for (int i = 0; i < count; i++) {
            double t = baseSec + i / sr;
            float v = mono[i] / 32768f;
            if (overlapsHead && t >= 0 && t < headLenSec) {
                long at = baseAt + i;
                if (at >= 0 && at < head.length) head[(int) at] = v;
                int c = (int) (t / CELL_SEC);
                if (c >= 0 && c < headCov.length) headCov[c] = true;
            }
            if (overlapsTail && t >= tailStartSec && t < durationSec) {
                long at = baseAt + i - tailBaseAt;
                if (at >= 0 && at < tail.length) tail[(int) at] = v;
                int c = (int) ((t - tailStartSec) / CELL_SEC);
                if (c >= 0 && c < tailCov.length) tailCov[c] = true;
            }
        }
        if (!headDone && complete(headCov)) { headDone = true; done |= 1; }
        if (!tailDone && complete(tailCov)) { tailDone = true; done |= 2; }
        return done;
    }

    static boolean complete(boolean[] cov) {
        // Vacuous coverage is NOT complete: no covered cell yet means no samples arrived.
        // (Otherwise the first middle-of-episode block would mark empty windows done and
        // the !headDone/!tailDone placement gates would drop the real samples forever.)
        boolean any = false;
        int run = 0;
        for (boolean b : cov) {
            if (b) { any = true; run = 0; }
            else if (++run > HOLE_CELLS) return false;
        }
        return any;
    }

    public boolean headDone() { return headDone; }
    public boolean tailDone() { return tailDone; }
    public boolean allDone() { return headDone && tailDone; }

    /** End of actually-heard head audio: past the last covered 0.1 s cell, 0 when none. */
    public double heardEndSec() {
        for (int i = headCov.length - 1; i >= 0; i--) {
            if (headCov[i]) return Math.min((i + 1) * CELL_SEC, headLenSec);
        }
        return 0;
    }

    /** End of actually-heard tail audio (file clock): past the last covered 0.1 s cell, 0 when none. */
    public double tailHeardEndSec() {
        for (int i = tailCov.length - 1; i >= 0; i--) if (tailCov[i]) return Math.min(tailStartSec + (i + 1) * CELL_SEC, durationSec);
        return 0;
    }

    public boolean anyCoverage() {
        for (boolean b : headCov) if (b) return true;
        for (boolean b : tailCov) if (b) return true;
        return false;
    }

    /**
     * Read-only copy for the theme stage on its own thread: raw 4 kHz samples of the head (or tail) window
     * from {@code fromSec} on the file clock, at most {@code len} of them; returns the count (0 when
     * outside the window). Callers read only inside spans {@link #headSpans}/{@link #tailSpans} reported
     * earlier: the worker thread keeps writing, a not-yet-visible sample reads as silence.
     */
    public int copyRaw(boolean tailWindow, double fromSec, float[] dst, int len) {
        float[] a = tailWindow ? tail : head;
        int at = (int) Math.round((fromSec - (tailWindow ? tailStartSec : 0)) * Track.SR);
        int n = Math.min(Math.min(len, dst.length), a.length - at);
        if (at < 0 || n <= 0) return 0;
        System.arraycopy(a, at, dst, 0, n);
        return n;
    }

    public Track buildHead() { return Track.build(0, head, 8); }
    public Track buildTail() { return Track.build(tailStartSec, tail, 8); }

    /** Head track over heard audio only: [0, endSec), clamped to the buffer. Never throws. */
    public Track buildHeadPrefix(double endSec) {
        try {
            int m = (int) Math.max(0, Math.min(head.length, Math.round(endSec * Track.SR)));
            float[] pcm = new float[m];
            System.arraycopy(head, 0, pcm, 0, m);
            return Track.build(0, pcm, 8);
        } catch (RuntimeException bad) {
            return Track.build(0, new float[0], 8);
        }
    }

    /**
     * Head slice [startSec, endSec) at file clock, clamped to the heard buffer.
     * Per-poll matching needs only the last {@code querySec} seconds (LiveEarMatcher
     * querySec=8.0) plus a small margin: 12 s is 48k samples (64k FFT) vs 600 s at
     * 2.4M samples (4M FFT). The full prefix is built at most once, after a lock,
     * when edges are extended. Never throws.
     */
    public Track buildHeadTailSlice(double startSec, double endSec) {
        try {
            double s = Math.max(0.0, startSec);
            double e = Math.max(s, Math.min(headLenSec, endSec));
            int a = (int) Math.max(0, Math.min(head.length, Math.round(s * Track.SR)));
            int b = (int) Math.max(a, Math.min(head.length, Math.round(e * Track.SR)));
            int m = b - a;
            float[] pcm = new float[m];
            System.arraycopy(head, a, pcm, 0, m);
            return Track.build(s, pcm, 8);
        } catch (RuntimeException bad) {
            return Track.build(Math.max(0.0, startSec), new float[0], 8);
        }
    }

    /** Tail slice [startSec, endSec) at file clock, clamped to the tail buffer. Never throws. */
    public Track buildTailSlice(double startSec, double endSec) {
        try {
            double s = Math.max(tailStartSec, startSec), e = Math.max(s, Math.min(durationSec, endSec));
            int a = (int) Math.max(0, Math.min(tail.length, Math.round((s - tailStartSec) * Track.SR)));
            int b = (int) Math.max(a, Math.min(tail.length, Math.round((e - tailStartSec) * Track.SR)));
            float[] pcm = new float[b - a]; System.arraycopy(tail, a, pcm, 0, b - a);
            return Track.build(tailStartSec + a / (double) Track.SR, pcm, 8);
        } catch (RuntimeException bad) { return Track.build(Math.max(tailStartSec, startSec), new float[0], 8); }
    }

    public String headRanges() { return ranges(headCov, 0); }
    public String tailRanges() { return ranges(tailCov, tailStartSec); }

    /**
     * Heard head spans as [startSec, endSec) file-clock intervals: maximal runs of
     * covered 0.1 s cells. A region that was never heard appears in NO span: it is
     * unknown, never "different". Never null, never throws.
     */
    public java.util.List<double[]> headSpans() { return spans(headCov, 0); }

    /**
     * Unheard gaps of the head window: the complement of {@link #headSpans} over
     * [0, headLenSec), ignoring holes of up to {@link #HOLE_CELLS} cells (the same
     * tolerance that completes a window) and always including the never-reached tail
     * after the last heard cell. Template builds treat these as unknown (confirm or
     * extend only, never shorten a stored core they overlap). Never null, never throws.
     */
    public java.util.List<double[]> headGaps() { return gaps(headCov, 0, headLenSec); }

    /** Unheard gaps of the tail window on the file clock (same rules as {@link #headGaps}). */
    public java.util.List<double[]> tailGaps() { return gaps(tailCov, tailStartSec, tailStartSec + tailLenSec); }

    static java.util.List<double[]> gaps(boolean[] cov, double baseSec, double endSec) {
        java.util.List<double[]> gaps = new java.util.ArrayList<double[]>();
        try {
            double minGap = HOLE_CELLS * CELL_SEC;
            double at = baseSec;
            for (double[] s : spans(cov, baseSec)) {
                if (s[0] - at > minGap + 1e-9) gaps.add(new double[]{at, s[0]});
                at = Math.max(at, s[1]);
            }
            if (endSec - at > minGap + 1e-9) gaps.add(new double[]{at, endSec});
        } catch (RuntimeException bad) { /* fail-soft: unknown gaps, not wrong ones */ }
        return gaps;
    }

    /**
     * Heard tail spans as [startSec, endSec) file-clock intervals. Never null.
     */
    public java.util.List<double[]> tailSpans() { return spans(tailCov, tailStartSec); }

    static java.util.List<double[]> spans(boolean[] cov, double baseSec) {
        java.util.List<double[]> out = new java.util.ArrayList<double[]>();
        int i = 0;
        while (i < cov.length) {
            if (!cov[i]) { i++; continue; }
            int j = i;
            while (j < cov.length && cov[j]) j++;
            out.add(new double[]{baseSec + i * CELL_SEC, baseSec + j * CELL_SEC});
            i = j;
        }
        return out;
    }

    static String ranges(boolean[] cov, double baseSec) {
        StringBuilder b = new StringBuilder();
        int i = 0;
        while (i < cov.length) {
            if (!cov[i]) { i++; continue; }
            int j = i;
            while (j < cov.length && cov[j]) j++;
            if (b.length() > 0) b.append(',');
            b.append(fmt(baseSec + i * CELL_SEC)).append('-').append(fmt(baseSec + j * CELL_SEC));
            i = j;
        }
        return b.toString();
    }

    private static String fmt(double v) {
        return String.valueOf(Math.round(v * 10) / 10.0);
    }
}

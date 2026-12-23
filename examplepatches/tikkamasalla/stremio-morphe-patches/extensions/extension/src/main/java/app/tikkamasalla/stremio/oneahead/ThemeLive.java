package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Live theme match: locate the song in a growing buffer, then verify it window by window.
 * Pure Java, no Android. Run by {@link ThemeLiveStage} on its own thread, never on the listener's worker.
 *
 * The caller passes 8 kHz mono audio that grows as the listener hears more of the file
 * ({@link #push}, or {@link #step} with a growing buffer) every couple of seconds. The audio must be
 * contiguous (see {@link ThemeLiveFeed}). Audio is retained in short blocks as it arrives, never the whole
 * buffer again (only the newest LOCATE_WIN_S is kept while searching); band-energy rows are grown
 * incrementally beside it on the shared frame-summary core (phase-free 64 ms / 20 ms log bands). While searching,
 * the first PREFIX_S of the song is correlated against the newest LOCATE_WIN_S only
 * (FFT 2^19, independent of how much has been heard). When playback starts or resumes inside
 * the song that prefix was never heard, so a second path correlates the full song for a lock
 * whose start lies before the heard offset and verifies only the heard remainder. A lock then checks the song's 10 s
 * windows (2 s hop, same maths as OneAheadThemeMatcher.winNccs) as they are heard. The
 * result is VERIFIED only when every window of the song has been heard and the shipped
 * loose gate passes; the part the caller may skip is [{@link Out#blockStartS}, {@link Out#blockEndS}], the longest
 * unbroken block of matching windows, never an extrapolation.
 */
public final class ThemeLive {
    public static final int SR = OneAheadThemeMatcher.SR;
    public static final double PREFIX_S = 24.0, LOCATE_WIN_S = 40.0, LOCATE_STEP_S = 4.0;
    /** SP-333: a clip whose core is SHORT_MIN_S to 20 s is matched over SHORT_FLOOR_S (eval: 12 s and 8 s added a lock 2.4 s past the label). */
    static final double SHORT_MIN_S = 15.0, SHORT_FLOOR_S = 15.0;
    public static final double CHUNK_S = 4.0, LEFT_CTX_S = 2.0, HOLD_S = 1.0;
    /**
     * Search horizon: audio heard since the instance's offset without a lock ends the search. 360 s is the
     * shipped head window (HEAD_S); an ending lies in the last TAIL_S = 300 s, so a tail instance never
     * needs more. A song starting later than HORIZON_S - PREFIX_S is not looked for.
     */
    public static final double HORIZON_S = OneAheadThemeMatcher.HEAD_S;
    /** Prefix correlation needed to start checking windows; verification decides, not this. */
    public static final double LOCATE_NCC = 0.20;
    /**
     * Half-prefix locks need the existing strong-lock level (the same 0.40 the full and mid
     * paths use for an early break): with half the samples the 0.20 gate false-locks far more
     * readily (a 0.35 periodic alias where the full prefix misses), while clean songs score
     * ~0.9+, so the SP-18 early lock is kept for real songs.
     */
    public static final double HALF_NCC = 0.40;
    /**
     * SP-27d: the 12 s half scan is below correlate's 20 s floor, so peaks() cannot gate
     * it; the core confidence rule there is the same peak-to-background margin the SP-28a
     * early lock uses (a periodic alias lifts many lags and fails the ratio, a true song
     * peaks far over a ~zero background). Same value as EARLY_MARGIN: one margin
     * everywhere a sub-20 s template is accepted.
     */
    public static final double HALF_MARGIN = 2.5;
    /**
     * A window counts as the song when it reaches GOOD_REL of the best window (a window that is
     * only 80 percent song scores about 0.9 of a clean one) and at least GOOD_ABS.
     */
    public static final double GOOD_REL = 0.90, GOOD_ABS = 0.30;
    /**
     * Window NCC counted as "high" for the loose gate. Carbon's `LOOSE_HI_NCC = 0.65` lives in
     * `OneAheadThemeMatcher` in the full design; this isolated TW2 change keeps a local copy with the
     * same value so `ThemeLive.java` still compiles alone (merge moves it to the matcher).
     */
    public static final double LOOSE_HI_NCC = 0.65;
    /**
     * SP-317: the loose gate's "hi" term (one window over LOOSE_HI_NCC) is met by a song heard as it was
     * recorded, not by a TelevisionTunes song over another mix or a season's own voice-over (TV build ZXt,
     * Person of Interest: right edges, every window 0.3-0.45, whole-song lag 0.45, hi 0, the PCM .tfp the
     * same). A whole song holding its band median AND whole-song band lag at CONSIST_NCC over at least
     * CONSIST_WINS windows (28 s) stands in for the high window, full-song verdict only, after the waveform
     * fallback had its chance (PCM verdicts that fallback passes are unchanged). 0.35 keeps a 12 percent song
     * buried in noise (band 0.31) rejected, as ThemeLiveFastStartSelfTest pins.
     */
    public static final double CONSIST_NCC = 0.35;
    public static final int CONSIST_WINS = 10;
    /** SP-327: a failed whole song moves to another speed when that speed's whole-song band NCC is this much higher. */
    public static final double SPEED_GAIN = 0.10;
    /** SP-327: start search at the other speeds, frames either side of the lock (1.1 s: 1.0x locks a 4% song up to 1 s off). */
    static final int SPEED_SEARCH_F = 55;

    static boolean consistent(double median, double lag, int wins) {
        return median >= CONSIST_NCC && lag >= CONSIST_NCC && wins >= CONSIST_WINS;
    }
    /** Fewest prefix windows required for an early prefix verdict (at least PREFIX_S = 24 s -> 8 windows). */
    public static final int PREFIX_VERIFY_WINS = 8;
    /** Fewest contiguous good windows required inside an early prefix verdict (20 s of unbroken song). */
    public static final int MIN_PREFIX_BLOCK_WINS = 6;
    /** Fewest audible windows required for a mid-song remainder verdict (20 s of unbroken song). */
    public static final int MID_VERIFY_WINS = 6;
    /** Fewest contiguous good windows required inside a mid-song remainder verdict. */
    public static final int MID_MIN_BLOCK_WINS = 6;
    /** Least overlap (s) a mid-song lock needs: the FFT gate needs 20 s, same as topLag's minimum. */
    public static final double MID_MIN_OVERLAP_S = 20.0;
    /**
     * SP-28 early start lock: the first EARLY_S of the song arms the start (min overlap ~10 s)
     * on phase-free band frames, re-run rolling on every searching advance ahead of the legacy
     * locate blocks (take size and `nextLocate` cadence untouched: the `Sp27bCfx3` b2 short-take
     * guard pins exact advance trajectories). Gated by absolute floor + positive scan mean +
     * peak-to-background margin (calibrated in ThemeLiveSp28SelfTest).
     */
    public static final double EARLY_S = 10.0;
    /** Heard audio needed before the early scan runs (template + 2 s margin). */
    public static final double EARLY_MIN_HEARD_S = 12.0;
    /** Absolute floor for the early peak: the strong-lock level (same as the 12 s half path:
     * 10 s has even fewer samples, so the bar is no lower; clean songs score ~0.7+). */
    public static final double EARLY_NCC = 0.50;
    /** The early peak must beat the mean of its lag scan by this factor (peak-to-background). */
    public static final double EARLY_MARGIN = 2.5;

    public enum Phase { SEARCHING, LOCATED, VERIFIED, REJECTED }

    /** One song prepared once per speed: full core for windows, its first PREFIX_S to locate. */
    public static final class Clip {
        final String id;
        final int lead, trail;
        final float[][] thp = new float[2][], pre = new float[2][];
        private volatile float[] rawCore;
        private final int[] thpLen = new int[2];
        private volatile int readyMask;
        /**
         * SP-120: one lock per lazily built array, never one for the whole clip. A full-core prep is a
         * 2^20 transform per speed (seconds on the TV). With a single lock the matcher's first look at
         * the 24 s prefix waited behind the cache writer's full-core preps: 43 s between the download
         * and the first match step in the owner's sessions of 11-28. Order: a feature lock may take an
         * array lock (feat -> thp, prefixFeat/earlyFeat -> pre), never the reverse; {@link #mark}
         * takes markLock last and calls nothing. Nothing here takes the clip's own monitor any more.
         */
        private final Object markLock = new Object();
        private final Object[] preLock = {new Object(), new Object()}, thpLock = {new Object(), new Object()};
        private final Object[] featLock = {new Object(), new Object()}, pfeatLock = {new Object(), new Object()};
        private final Object[] efeatLock = {new Object(), new Object()};
        /** SP-120 timing for the log: how long each full-core prep took here (-1 = not built in this process). */
        private final java.util.concurrent.atomic.AtomicLongArray fullPrepMs =
                new java.util.concurrent.atomic.AtomicLongArray(new long[]{-1L, -1L});
        /** Test seam: runs inside the full-core lock of speed k before the prep (null in production). */
        static volatile java.util.function.IntConsumer fullPrepHookForTest;
        /**
         * Band-energy clip features over the exact per-speed prepared audio (the same bytes
         * {@link OneAheadThemes.Cand#coarseFeat} uses: clip.thp(k) in every ctor, raw never,
         * so fresh, lazy and cached (.tfp) clips agree). Built lazily like pre/thp; the .tfp
         * format is untouched (SP-25 migrates it): thp/pre stay dual-kept for writeClip/Cand.
         */
        private final ThemeCoarse.Feats[] feat = new ThemeCoarse.Feats[2];
        private final ThemeCoarse.Feats[] pfeat = new ThemeCoarse.Feats[2];
        private volatile int readyF;
        /** SP-28 early templates: first EARLY_S of the per-speed core (own baseline, like pfeat). */
        private final ThemeCoarse.Feats[] efeat = new ThemeCoarse.Feats[2];
        private volatile int readyE;
        /**
         * SP-314 compact clip (.tfc, {@link ThemeCompact}): the per-speed pre-centred band frames the matcher's own
         * features are made of, never PCM. Null for every PCM clip (all paths below behave exactly as before).
         * A compact clip has no pre/thp arrays: locate and verify run on band frames only, the sample-exact
         * snap and the waveform loose-gate fallback do not exist for it.
         */
        private FrameSummaries.Frames[] cfr;

        /** SP-314: a compact clip from stored band frames (f1 null: speed 1 absent). lens: core samples per speed. */
        static Clip compact(String id, int leadSamp, int trailSamp, FrameSummaries.Frames f0, FrameSummaries.Frames f1,
                int len0, int len1) {
            return new Clip(id, leadSamp, trailSamp, new FrameSummaries.Frames[]{f0, f1}, new int[]{len0, len1});
        }

        private Clip(String id, int leadSamp, int trailSamp, FrameSummaries.Frames[] frames, int[] lens) {
            this.id = id; lead = leadSamp; trail = trailSamp;
            this.cfr = frames;
            this.thpLen[0] = lens[0];
            this.thpLen[1] = lens[1];
        }

        /** SP-314: true for a compact (.tfc) clip made of band frames only. */
        boolean compact() { return cfr != null; }

        /** SP-314: prefix length in samples (PCM: the prepared prefix itself, unchanged). */
        int preLength(int k) {
            if (cfr == null) return pre(k).length;
            return cfr[k] == null ? 0 : Math.min((int) (PREFIX_S * SR), thpLen[k]);
        }

        /**
         * SP-314: band features of samples [a, b) of the per-speed prefix under their own baseline. PCM: featsRaw of
         * that slice of pre(k), exactly as before; compact: the same frame rows of the stored frames, centred over
         * the slice. Null when the prefix is shorter than b.
         */
        ThemeCoarse.Feats spanFeat(int k, int a, int b) {
            if (cfr == null) {
                float[] p = pre(k);
                if (p == null || p.length < b) return null;
                return FrameSummaries.featsRaw(Arrays.copyOfRange(p, a, b));
            }
            FrameSummaries.Frames f = cfr[k];
            if (f == null || preLength(k) < b || b <= a) return null;
            int r0 = a / ThemeCoarse.HOP, n = ThemeCoarse.frameCount(b - a);
            int r1 = Math.min(f.t, r0 + n);
            if (r1 <= r0) return null;
            int bb = ThemeCoarse.B;
            return FrameSummaries.centred(new FrameSummaries.Frames(Arrays.copyOfRange(f.d, r0 * bb, r1 * bb),
                    Arrays.copyOfRange(f.loud, r0, r1), r1 - r0));
        }

        public Clip(String id, float[] core, int leadSamp, int trailSamp) {
            this(id, core, leadSamp, trailSamp, false);
        }

        /** Lazy clip for live cold starts: prepares only speed-0 prefix (24 s) up front; full core and PAL speed prepare on demand. */
        public static Clip lazy(String id, float[] core, int leadSamp, int trailSamp) {
            return new Clip(id, core, leadSamp, trailSamp, true);
        }

        // ---- SP-181: the full core of speed 0 is prepared beside the prefix, not after the first match ----
        static final boolean SP181_ENABLED = true;
        /** The full-core prep started when the clip was made (null: none, or already taken). */
        private volatile java.util.concurrent.FutureTask<float[]> warm0;
        /** The warm prep's own duration in ms (-1 until it ends), written by its thread before its result is set. */
        private volatile long[] warm0Src;
        /** How long thp(0) waited for the warm prep (-1: the full core did not come from one). */
        private volatile long warm0WaitMs = -1L;
        /** Test seam: runs on the warm thread before its prep (null in production). */
        static volatile Runnable sp181HookForTest;
        /** Warm preps started in this process (for the tests). */
        static final java.util.concurrent.atomic.AtomicInteger SP181_STARTED = new java.util.concurrent.atomic.AtomicInteger();

        /** The calling thread's Android priority, or Integer.MIN_VALUE where there is none (PC tests). */
        private static int sp181Nice() {
            try {
                return android.os.Process.getThreadPriority(android.os.Process.myTid());
            } catch (Throwable none) {
                return Integer.MIN_VALUE;
            }
        }

        /**
         * A lazy clip whose full core (speed 0) starts preparing on its own thread at once, while this thread
         * prepares the 24 s prefix. TV 12-04: the prefix located the song 0.8 s after the clip was ready and the
         * matcher then waited 3.3 s for the full core its first window needs ('clip full-prep ... ms=3268').
         * The thread runs at the creating thread's priority, never higher.
         */
        public static Clip lazyWarm(String id, final float[] core, int leadSamp, int trailSamp) {
            if (!SP181_ENABLED || core == null || core.length == 0) return lazy(id, core, leadSamp, trailSamp);
            final long[] ms = {-1L};
            final int nice = sp181Nice();
            java.util.concurrent.FutureTask<float[]> f = new java.util.concurrent.FutureTask<float[]>(
                    new java.util.concurrent.Callable<float[]>() {
                        @Override public float[] call() {
                            if (nice != Integer.MIN_VALUE) {
                                try { android.os.Process.setThreadPriority(nice); } catch (Throwable ignored) { }
                            }
                            Runnable hook = sp181HookForTest;
                            if (hook != null) hook.run();
                            long t0 = System.nanoTime();
                            float[] p = OneAheadThemeMatcher.prep(core); // speed 0 is the song's own speed: no resample
                            ms[0] = (System.nanoTime() - t0) / 1_000_000L;
                            return p;
                        }
                    });
            try {
                Thread th = new Thread(f, "themelive-fullprep");
                th.setDaemon(true);
                th.setPriority(Thread.currentThread().getPriority());
                th.start();
            } catch (Throwable bad) {
                return lazy(id, core, leadSamp, trailSamp); // no thread to be had: as before
            }
            SP181_STARTED.incrementAndGet();
            Clip c = new Clip(id, core, leadSamp, trailSamp, true); // the prefix, on this thread, beside the full core
            c.warm0Src = ms;
            c.warm0 = f;
            return c;
        }

        /** SP-181: ms thp(0) waited for the warm prep; -1 when the full core did not come from one. */
        long sp181WaitMs() { return warm0WaitMs; }

        private Clip(String id, float[] core, int leadSamp, int trailSamp, boolean prefixOnly) {
            this.id = id; lead = leadSamp; trail = trailSamp;
            this.rawCore = core;
            this.thpLen[0] = core.length;
            this.thpLen[1] = Math.max(1, (int) (core.length * OneAheadThemeMatcher.SPEEDS[1]));
            this.pre[0] = OneAheadThemeMatcher.prep(Arrays.copyOf(core, Math.min(core.length, (int) (PREFIX_S * SR))));
            int mask = 1;
            if (!prefixOnly) {
                this.thp[0] = OneAheadThemeMatcher.prep(core);
                mask |= 4;
            }
            this.readyMask = mask;
        }

        /** From cached prepared fingerprints on disk (no resample, no prep FFTs). */
        Clip(String id, int leadSamp, int trailSamp, float[][] thp, float[][] pre) {
            this.id = id; lead = leadSamp; trail = trailSamp;
            System.arraycopy(thp, 0, this.thp, 0, 2);
            System.arraycopy(pre, 0, this.pre, 0, 2);
            for (int k = 0; k < 2; k++) this.thpLen[k] = thp[k] == null ? 0 : thp[k].length;
            this.readyMask = 0xF;
        }

        float[] pre(int k) {
            int bit = 1 << k;
            if ((readyMask & bit) != 0) return pre[k];
            synchronized (preLock[k]) {
                float[] rc = rawCore;
                if (pre[k] == null && rc != null) {
                    double sp = OneAheadThemeMatcher.SPEEDS[k];
                    int need = Math.min(rc.length, (int) Math.ceil((PREFIX_S * SR + 2) / sp) + 2);
                    float[] th = OneAheadThemeMatcher.resample(need == rc.length ? rc : Arrays.copyOf(rc, need), sp);
                    pre[k] = OneAheadThemeMatcher.prep(Arrays.copyOf(th, Math.min(th.length, (int) (PREFIX_S * SR))));
                }
                if (pre[k] != null) mark(bit);
                return pre[k];
            }
        }

        float[] thp(int k) {
            int bit = 4 << k;
            if ((readyMask & bit) != 0) return thp[k];
            synchronized (thpLock[k]) {
                float[] rc = rawCore;
                java.util.concurrent.FutureTask<float[]> w181 = k == 0 ? warm0 : null;
                if (thp[k] == null && w181 != null) {
                    // SP-181: the full core was started when the clip was made: take it, waiting if it still runs
                    long w0 = System.nanoTime();
                    try {
                        float[] p = w181.get();
                        if (p != null) {
                            long[] src = warm0Src;
                            thpLen[0] = p.length;
                            thp[0] = p;
                            fullPrepMs.set(0, src == null ? 0L : Math.max(0L, src[0]));
                            warm0WaitMs = (System.nanoTime() - w0) / 1_000_000L;
                        }
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt(); // prepared here instead, as before
                    } catch (Throwable bad) {
                        // the warm prep failed: prepared here, as before
                    }
                    warm0 = null;
                }
                if (thp[k] == null && rc != null) {
                    java.util.function.IntConsumer hook = fullPrepHookForTest;
                    if (hook != null) hook.accept(k);
                    long t0 = System.nanoTime();
                    float[] th = OneAheadThemeMatcher.resample(rc, OneAheadThemeMatcher.SPEEDS[k]);
                    float[] p = OneAheadThemeMatcher.prep(th);
                    thpLen[k] = p.length;
                    thp[k] = p;
                    fullPrepMs.set(k, (System.nanoTime() - t0) / 1_000_000L);
                }
                if (thp[k] != null) mark(bit);
                return thp[k];
            }
        }

        // ---- SP-327: the song 4.27% slower (a PAL-broadcast rip against a film-speed episode), built on first use ----
        static final double SLOW = Sp59Tempo.rescaleOk(1.0 / OneAheadThemeMatcher.SPEEDS[1]) ? 1.0 / OneAheadThemeMatcher.SPEEDS[1] : Double.NaN; // Sp59
        private volatile Clip slow;
        private final Object slowLock = new Object();

        /** SP-327: true when {@link #slow()} costs no prep (compact, or speed 0's band features are already built). */
        boolean slowCheap() { return cfr != null || (readyF & 16) != 0 || slow != null; }

        /**
         * SP-327: this song played 4.27% slower, as a compact clip of its own (band frames warped like the PAL frames
         * of a .tfc, from the stored frames or from speed 0's band features, no prep and no transform; its speed 0 is
         * the slower speed, speed 1 absent). Built once, on the first locate or lock that asks for it. Null when there
         * is nothing to build from.
         */
        Clip slow() {
            if (Double.isNaN(SLOW)) return null; // Sp59: the clamp refuses the slower copy: none is made
            Clip c = slow;
            if (c != null) return c;
            synchronized (slowLock) {
                if (slow == null) {
                    ThemeCoarse.Feats g = cfr != null ? null : feat(0);
                    FrameSummaries.Frames f0 = cfr != null ? cfr[0] : g == null || g.t <= 0 ? null
                            : new FrameSummaries.Frames(Arrays.copyOf(g.d, g.t * ThemeCoarse.B), Arrays.copyOf(g.env, g.t), g.t);
                    int n = (int) (thpLength(0) * SLOW);
                    FrameSummaries.Frames f = f0 == null ? null : ThemeCompact.warp(f0, n, SLOW);
                    if (f != null) {
                        Clip c2 = compact(id, (int) Math.round(lead * SLOW), (int) Math.round(trail * SLOW), f, null, n, 0);
                        c2.songFloor = songFloor(); // SP-333: the slower copy keeps this clip's floor
                        slow = c2;
                    }
                }
                return slow;
            }
        }

        /** SP-327: this compact clip without its first n frames (a lock whose song began before the retained audio). */
        Clip from(int n) {
            FrameSummaries.Frames f = cfr == null ? null : cfr[0];
            if (f == null || n <= 0 || n >= f.t) return this;
            int b = ThemeCoarse.B;
            Clip c2 = compact(id, lead + n * ThemeCoarse.HOP, trail, new FrameSummaries.Frames(Arrays.copyOfRange(f.d, n * b, f.t * b),
                    Arrays.copyOfRange(f.loud, n, f.t), f.t - n), null, thpLen[0] - n * ThemeCoarse.HOP, 0);
            c2.songFloor = songFloor(); // SP-333: a later start keeps this clip's floor
            return c2;
        }

        /** Sets a ready bit; frees the raw core once all four arrays exist. Short, calls nothing. */
        private void mark(int bit) {
            synchronized (markLock) {
                readyMask |= bit;
                if (thp[0] != null && thp[1] != null && pre[0] != null && pre[1] != null) rawCore = null;
            }
        }

        private void markF(int bit) { synchronized (markLock) { readyF |= bit; } }

        private void markE(int bit) { synchronized (markLock) { readyE |= bit; } }

        /** SP-120: milliseconds the full-core prep of speed k took in this process, -1 when it was not built here. */
        long fullPrepMs(int k) { return fullPrepMs.get(k); }

        /** SP-120: true when both speeds' full cores and prefixes are prepared (a cache write costs no prep). */
        boolean fullyPrepared() { return (readyMask & 0xF) == 0xF; }

        /** CR-3: the recording's own length in seconds, trimmed silence included. */
        double songS() { return (thpLength(0) + lead + trail) / (double) SR; }
        int thpLength(int k) { return thp[k] != null ? thp[k].length : thpLen[k]; }

        /** SP-333: set once by {@link #songFloor()}, or copied from the clip this one was made from (0 = not yet). */
        private volatile int songFloor;

        /**
         * SP-333: the shortest song (samples) this clip may be matched over. A clip whose 1.0x core is 15-20 s (title
         * cards: Brooklyn Nine-Nine 19.8 s, Big Bang 17.3 s) gets SHORT_FLOOR_S, so it is no longer refused before any
         * match ("song-too-short"); every other clip keeps the 20 s floor exactly (under 15 s: still refused). A clip
         * made from another (slower copy, later start) keeps the floor of the clip it was made from.
         */
        int songFloor() {
            int f = songFloor;
            if (f == 0) {
                int n = thpLength(0);
                f = n >= (int) (SHORT_MIN_S * SR) && n < 20 * SR ? (int) (SHORT_FLOOR_S * SR) : 20 * SR;
                songFloor = f;
            }
            return f;
        }

        /**
         * Band-energy features of the whole per-speed core (verify template, whole-clip
         * temporal baseline). Same input bytes as the backup matcher path for this clip.
         */
        ThemeCoarse.Feats feat(int k) {
            int bit = 16 << k;
            if ((readyF & bit) != 0) return feat[k];
            synchronized (featLock[k]) {
                if (feat[k] == null) {
                    if (cfr != null) {
                        if (cfr[k] != null) feat[k] = FrameSummaries.centred(cfr[k]);
                    } else {
                        float[] t = thp(k);
                        if (t != null) feat[k] = FrameSummaries.featsRaw(t);
                    }
                }
                if (feat[k] != null) markF(bit);
                return feat[k];
            }
        }

        /**
         * Band-energy features of the first PREFIX_S of the per-speed core (locate template,
         * own baseline — stated choice vs a whole-clip slice; built from the separately
         * prepared prefix, never the full core, so a cold start never pays a full
         * resample+prep (PAL speed especially) just to locate a 1.0x song — the full core
         * stays lazy for verify). Null when the song is shorter than the 20 s locate floor.
         */
        ThemeCoarse.Feats prefixFeat(int k) {
            int bit = 64 << k;
            if ((readyF & bit) != 0) return pfeat[k];
            synchronized (pfeatLock[k]) {
                if (pfeat[k] == null) {
                    if (cfr != null) {
                        int pl = preLength(k);
                        if (pl >= songFloor()) pfeat[k] = spanFeat(k, 0, pl);
                    } else {
                        float[] p = pre(k);
                        if (p != null && p.length >= songFloor()) {
                            pfeat[k] = FrameSummaries.featsRaw(p);
                        }
                    }
                }
                if (pfeat[k] != null) markF(bit);
                return pfeat[k];
            }
        }

        /**
         * Band-energy features of the first EARLY_S of the per-speed core (SP-28 start-lock
         * template, own baseline — stated choice like prefixFeat). Null when the prepared
         * prefix is shorter (the locate floor rejects songs under 20 s before any scan runs).
         */
        ThemeCoarse.Feats earlyFeat(int k) {
            int bit = 256 << k;
            if ((readyE & bit) != 0) return efeat[k];
            synchronized (efeatLock[k]) {
                if (efeat[k] == null) {
                    int n = (int) (EARLY_S * SR);
                    if (cfr != null) {
                        efeat[k] = spanFeat(k, 0, n);
                    } else {
                        float[] p = pre(k);
                        if (p != null && p.length >= n) {
                            efeat[k] = FrameSummaries.featsRaw(Arrays.copyOf(p, n));
                        }
                    }
                }
                if (efeat[k] != null) markE(bit);
                return efeat[k];
            }
        }
    }

    /** State after one step. Edges are raw (untrimmed) episode clock seconds. */
    public static final class Out {
        public Phase phase = Phase.SEARCHING;
        public String why = "";
        /** Whole-song edges like matchEpx (valid from LOCATED on, provisional until VERIFIED). */
        public double startS, endS;
        /**
         * The longest unbroken block of good windows (at least GOOD_REL of the best one): the part of the song the
         * caller may skip (the song edges when the block touches the first or last window). Zero until
         * phase == VERIFIED: nothing here is to be acted on before that.
         */
        public double blockStartS, blockEndS;
        /** True once enough prefix windows pass the same loose gate and trust rule before the full song is heard. */
        public boolean prefixVerified;
        /** Trusted prefix span (raw, untrimmed; end is strictly inside heard verified windows, never extrapolated). */
        public double prefixStartS, prefixEndS;
        public int prefixWins;
        /** True once enough mid-song remainder windows pass the same loose gate and trust rule. */
        public boolean midVerified;
        /** SP-317b: VERIFIED by the consistency verdict (no window over LOOSE_HI_NCC; median and whole-song lag held). */
        public boolean consist;
        /**
         * SP-28: the lock is full-origin (exact 24 s peak or mid-song remainder) or a short-template
         * lock the 24 s peak-agreement fast-fail already confirmed. The early AUTO end policy fires
         * only on confirmed locks, never on an unconfirmed half/early alias.
         */
        public boolean lockConfirmed;
        /** Trusted mid-song remainder span (raw, untrimmed; strictly inside heard verified windows). */
        public double midStartS, midEndS;
        public int midWins, midOff;
        public double locNcc, lagNcc, median, firstWin, lastWin, minWin, speed;
        /** Episode clock of the song core's first sample (the block maths needs it). */
        public double coreStartS;
        /**
         * SP-326: episode clock of the song core's last sample, before the clip's trimmed trailing silence. A song's
         * silent tail (a TelevisionTunes MP3's fade: The Last of Us, 13.9 s) is no part of the opening as the episode
         * plays it, so an opening range never ends past this.
         */
        public double coreEndS;
        /**
         * SP-330: episode clock end of the last FINE_WIN_S stretch where the heard audio still matches the song
         * (band NCC >= max(FINE_ABS, FINE_REL x the song's median fine score), held FINE_RUN windows); NaN when the song's
         * end was not heard.
         * An opening range never ends past it: the skip follows the episode, not the clip's length.
         */
        public double matchEndS = Double.NaN;
        public int done, total, hi, blockWins;
        public double heardS;
        /** SP-27d locate timing: lag (s), confidence and wall ms of the core scan that locked. */
        public double locLagS, locConf, locMs;
        /** Window NCCs so far, in order. */
        public double[] wins = new double[0];
        /** SP-332: id of the clip as given to the matcher (not its slower copy). */
        public String clipId;

        /** SP-355: the same result with every episode second moved by {@code by} (heard on a copy that runs that much earlier). */
        Out shifted(double by) { return shifted(by, 0); }

        /** SP-359: ... and every end {@code cut} seconds earlier (sound the copy holds past the song's start and the playing file may lack). */
        Out shifted(double by, double cut) {
            Out o = new Out();
            o.phase = phase; o.why = why; o.prefixVerified = prefixVerified; o.prefixWins = prefixWins; o.midVerified = midVerified;
            o.consist = consist; o.lockConfirmed = lockConfirmed; o.midWins = midWins; o.midOff = midOff; o.locNcc = locNcc;
            o.lagNcc = lagNcc; o.median = median; o.firstWin = firstWin; o.lastWin = lastWin; o.minWin = minWin; o.speed = speed;
            o.done = done; o.total = total; o.hi = hi; o.blockWins = blockWins; o.locLagS = locLagS; o.locConf = locConf;
            o.locMs = locMs; o.wins = wins; o.clipId = clipId;
            double end = by - cut;
            o.startS = startS + by; o.endS = endS + end; o.blockStartS = blockStartS + by; o.blockEndS = blockEndS + end;
            o.prefixStartS = prefixStartS + by; o.prefixEndS = prefixEndS + end; o.midStartS = midStartS + by; o.midEndS = midEndS + end;
            o.coreStartS = coreStartS + by; o.coreEndS = coreEndS + end; o.matchEndS = matchEndS + end; o.heardS = heardS + by;
            return o;
        }
    }

    private final Clip base;
    /** SP-327: the clip of the current lock: the song itself, or its {@link Clip#slow} clip while a slower lock holds. */
    private Clip clip;
    /** SP-327: true while the lock is on the slower clip; true once this lock's whole song was scored at the other speeds. */
    private boolean onSlow, speedsTried;
    private final double offS;
    /** Unprepared samples from rawBase on (only the part not yet committed plus the left context). */
    private float[] raw = new float[0];
    private int rawBase, rawLen;
    /** Retained raw samples from pepBase on: searching keeps the newest LOCATE_WIN_S, located from epCore. */
    private float[] pep = new float[0];
    private int pepBase;
    /**
     * Incremental linear band energies (ThemeCoarse.B floats per row) covering absolute frames
     * [linS/HOP, linS/HOP + linT): the band side of the retained raw buffer. Rows fully before
     * pepBase are dropped; only rows fully covered by retained audio take FFTs (the tail row is
     * zero-padded exactly like ThemeCoarse.frameEnergies and recomputed when more audio arrives).
     * The FFT math stays single-owner in ThemeCoarse/FrameSummaries (appendEnergies only).
     */
    private float[] lin = new float[0];
    private int linT, linS, padAbs = -1;
    /** Absolute sample counts since offS: seen by push(), prepared. */
    private int fed, committed, nextLocate;
    /** SP-27d locate wall clock: tick start (nanoTime) for the core scan that locks. */
    private long locT0;
    private double locateStepS = LOCATE_STEP_S, horizonS = HORIZON_S;
    private boolean earlyVerify, earlyLockOn = true, prefixVerified, midVerified;
    private double prefixStartS, prefixEndS, midStartS, midEndS;
    private int prefixWins, midWins, winOff;
    private volatile boolean cancelled;
    private Phase phase = Phase.SEARCHING;
    private String why = "";
    private int spd, epCore;
    private double locNcc, lagNcc, median;
    /** SP-27d locate timing: lag (s), confidence and wall ms of the core scan that locked. */
    private double locLagS, locConf, locMs;
    /** Measured values of the last full-song check that failed the loose gate (0 until one ran). */
    private int lastDone, lastTotal, lastHi;
    private double lastStartS, lastEndS;
    private final List<Double> nccs = new ArrayList<>();
    /** SP-317b: the current VERIFIED came from looseReject's kept band verdict. */
    private boolean consistVerified;
    /** SP-330: {@link Out#matchEndS}, measured once at the verdict (the heard rows are released right after). */
    private double fineEnd = Double.NaN;
    static final double FINE_WIN_S = 2.0, FINE_HOP_S = 0.5, FINE_ABS = 0.30, FINE_REL = 0.75;
    /** SP-330: consecutive fine windows a match must hold (1 s): one stray window after the song never extends it. */
    static final int FINE_RUN = 3;
    private final List<Integer> rejected = new ArrayList<>();
    /** Half-prefix rejections: half-template aliases must never block the exact 24 s peak. */
    private final List<Integer> rejectedHalf = new ArrayList<>();
    /** True when the current LOCATED lock came from the 12 s half prefix (its rejection goes to rejectedHalf). */
    private boolean halfLock;
    /**
     * Half-origin delivery belt: true from a half-prefix lock until the full 24 s prefix re-peaks
     * within 1 s of the lock. A half-origin lock may never deliver whole-song edges on its own
     * lag; early prefix/mid delivery stays inward-only and is unaffected. Cleared on any reject.
     */
    private boolean halfOrigin;
    /** One-strike: a half-unconfirmed reject disables the half fallback for this instance. */
    private boolean halfDisabled;
    /** True after a half lock passes the 24 s peak-agreement fast-fail (until reject/locate clears). */
    private boolean halfConfirmed;
    /** True when the current LOCATED lock came from tryEarlyLock (10 s template + margin + head check). */
    private boolean earlyLocked, earlyHeadSafe;
    /** Counts full-prefix misses: the 12 s fallback runs only on alternate misses (effective 8 s cadence). */
    private int locateTicks = 1;
    /** SP-28 early-scan observability (last tick that ran it): best peak, scan mean, lags scored. */
    double lastEarlyBest = 0, lastEarlyMean = 0;
    int lastEarlyCnt = 0;

    /** offS: episode clock time of sample 0 of the audio the caller will pass. */
    public ThemeLive(Clip clip, double offS) { this.base = clip; this.clip = clip; this.offS = offS; }

    /** Every this many seconds of audio the song prefix is searched again (the TV wants 16). */
    public ThemeLive locateEvery(double seconds) { locateStepS = Math.max(CHUNK_S, seconds); return this; }

    /** Heard seconds without a lock after which the search ends REJECTED "horizon". */
    public ThemeLive horizon(double seconds) { horizonS = seconds; return this; }

    /** When true, finish VERIFIED ("prefix") as soon as the prefix passes the same loose gate and trust rule. */
    public ThemeLive earlyVerify(boolean on) { earlyVerify = on; return this; }

    /** Enables or disables the SP-28 10 s early start lock (head and tail on since SP-28b). */
    public ThemeLive earlyLock(boolean on) { earlyLockOn = on; return this; }

    /**
     * SP-143: when one push brings more than one whole chunk (the listener is ahead of the matcher), search on the
     * last chunk of the push and at least on every third chunk, instead of on every chunk. One search costs
     * 180-480 ms on the TV (the 10 s template scanned over the window, then two 24 s correlations) and ran for
     * every 4 s of sound, so the matcher took in 7-8 s of sound per second while the listener delivered 10-12:
     * round ZTq, Dragon Ball Super S1E4, the listener had heard 20.9 / 32.4 / 52.1 s when the matcher was at
     * 8 / 20 / 36 s, and the song was located with 36 s matched about 1.7 s after the listener had heard them.
     * The window is 40 s and the longest template 24 s, so a search every 12 s of sound still sees every start
     * (4 s to spare). Sound that arrives chunk by chunk is searched on every chunk, as before. Off by default:
     * the feed turns it on.
     */
    public ThemeLive sparseSearch(boolean on) { sparseSearch = on; return this; }

    /** SP-143: chunks that may go unsearched in a row while more chunks of the same push wait. */
    static final int SPARSE_MAX_SKIPS = 2;
    private boolean sparseSearch;
    private int searchSkips;
    /** SP-314 eval seam (default = shipped behaviour): true lets a compact half-prefix lock stand without a waveform snap. */
    static volatile boolean sp314HalfWithoutSnap = false;
    /** SP-314 eval seam: false turns the PCM waveform loose-gate fallback off (ablation only; true in the app). */
    static volatile boolean sp314WaveFallback = true;

    /** Test seam: searches run by all instances (a test resets and reads it). */
    static volatile int locateRunsForTest;

    /** SP-143: seconds pushed but not yet committed (always less than one chunk plus the hold between pushes). */
    double pendingS() { return (fed - committed) / (double) SR; }

    /** Callable from any thread: the running step stops at its next check and the phase becomes REJECTED "cancelled". */
    public void cancel() { cancelled = true; }

    /** Samples held in memory now (raw staging plus retained audio): bounded while searching, whatever was heard. */
    public int retainedSamples() { return rawLen + pep.length; }

    /**
     * pcm[0..n) is everything heard so far since offS, contiguous: a gap, a dropped span or a seek in the
     * source needs silence for the missing span or a NEW instance with a new offS (edges are
     * offS + index / SR). n below what an earlier call saw rejects ("buffer-shrank"). flush=true also
     * uses the last HOLD_S (use when no more audio will come).
     */
    public Out step(float[] pcm, int n, boolean flush) {
        if (phase == Phase.VERIFIED || phase == Phase.REJECTED) return out();
        if (n < fed) { stop("buffer-shrank"); return out(); }
        return push(pcm, fed, n - fed, flush);
    }

    /** Appends src[from..from+len) to the audio heard so far (the same contract as {@link #step}). */
    public Out push(float[] src, int from, int len, boolean flush) {
        if (phase == Phase.VERIFIED || phase == Phase.REJECTED) return out();
        if (len > 0) {
            if (rawLen + len > raw.length) raw = Arrays.copyOf(raw, Math.max(rawLen + len, raw.length * 2));
            System.arraycopy(src, from, raw, rawLen, len);
            rawLen += len;
            fed += len;
        }
        advance(flush);
        return out();
    }

    private void stop(String w) { phase = Phase.REJECTED; why = w; pep = new float[0]; raw = new float[0]; rawLen = 0; lin = new float[0]; linT = 0; padAbs = -1; }

    /**
     * Extends/drops linear band-energy rows over the retained raw buffer (pepBase..committed).
     * Rows fully before pepBase are dropped (one memmove); rows are appended in one
     * ThemeCoarse.appendEnergies call over a zero-padded staging copy, so the tail row matches
     * the one-shot frameEnergies convention and is recomputed (never kept stale) on the next
     * growth. Never throws.
     */
    private void ensureLin() {
        try {
            if (cancelled) return;
            int h = ThemeCoarse.HOP, w = ThemeCoarse.WIN, b = ThemeCoarse.B;
            int drop = 0;
            while (drop < linT && linS + drop * h + h <= pepBase) drop++;
            if (drop > 0) {
                System.arraycopy(lin, drop * b, lin, 0, (linT - drop) * b);
                linS += drop * h;
                linT -= drop;
            }
            if (linT > 0 && padAbs == linS / h + linT - 1) { linT--; padAbs = -1; } // padded tail: recompute
            // Valid audio is [pepBase, committed): pep.length is capacity, not content.
            int pepEnd = committed;
            int f0 = linT == 0 ? (pepBase + h - 1) / h : linS / h + linT;
            if (linT == 0) linS = f0 * h;
            int fLast = pepEnd <= 0 ? -1 : (pepEnd - 1) / h;
            if (fLast < f0) return;
            int nNew = fLast - f0 + 1;
            float[] x = new float[nNew * h + (w - h)];
            int have = pepEnd - f0 * h;
            if (have > 0) System.arraycopy(pep, f0 * h - pepBase, x, 0, Math.min(have, x.length));
            float[] e = new float[nNew * b];
            ThemeCoarse.appendEnergies(x, e, 0, nNew);
            if (lin.length < (linT + nNew) * b)
                lin = Arrays.copyOf(lin, Math.max((linT + nNew) * b, lin.length * 2));
            System.arraycopy(e, 0, lin, linT * b, e.length);
            if (f0 * h + (nNew - 1) * h + w > pepEnd) padAbs = fLast;
            linT += nNew;
        } catch (RuntimeException bad) {
            // A failed growth keeps the old rows: verify scores what is retained.
        }
    }

    /** Whole-kept-span head features under one baseline (rebuilt per call; callers slice windows). */
    private ThemeCoarse.Feats headFeats() {
        ensureLin();
        return FrameSummaries.featsFromEnergies(lin, linT);
    }

    /** One chunk at a time: retain, search for the song prefix, check the windows heard so far. */
    private void advance(boolean flush) {
        int hold = flush ? 0 : (int) (HOLD_S * SR), chunk = (int) (CHUNK_S * SR), ctx = (int) (LEFT_CTX_S * SR);
        while (phase == Phase.SEARCHING || phase == Phase.LOCATED) {
            if (cancelled) { stop("cancelled"); return; }
            int avail = fed - hold - committed;
            int minTake = flush ? 1 : chunk;
            if (phase == Phase.LOCATED && !flush) {
                // c3: the short-take target matches verify()'s fullReady/refine margin
                // (2 * HOP = 320 for the +-2-frame band refine); the old
                // (winOff == 0 ? 6 : 0) target stranded verify() 314 samples short.
                int needEnd = epCore + clip.thpLength(spd) + (winOff == 0 ? 2 * ThemeCoarse.HOP : 0) - committed;
                if (needEnd > 0 && avail >= needEnd) minTake = needEnd;
            }
            if (avail < minTake) return;
            int take = Math.min(avail, chunk);
            int b0 = Math.max(0, committed - ctx), b1 = Math.min(fed, committed + take + hold);
            float[] blk = Arrays.copyOfRange(raw, b0 - rawBase, b1 - rawBase);
            int need = committed + take - pepBase;
            if (pep.length < need) pep = Arrays.copyOf(pep, Math.max(need, pep.length * 2));
            System.arraycopy(blk, committed - b0, pep, committed - pepBase, take);
            committed += take;
            int keepRaw = Math.max(0, committed - ctx);
            if (keepRaw > rawBase) {
                System.arraycopy(raw, keepRaw - rawBase, raw, 0, rawLen - (keepRaw - rawBase));
                rawLen -= keepRaw - rawBase;
                rawBase = keepRaw;
            }
            if (phase == Phase.SEARCHING) {
                // SP-143: with another whole chunk of this push waiting, this one need not be searched by itself.
                // Never the chunk that reaches the horizon: the stop below would end the search unsearched.
                boolean more = sparseSearch && !flush && committed < horizonS * SR
                        && fed - hold - committed >= chunk && searchSkips < SPARSE_MAX_SKIPS;
                if (more) {
                    searchSkips++;
                } else {
                    searchSkips = 0;
                    locateRunsForTest++;
                    locate();
                }
                if (cancelled) { stop("cancelled"); return; }
                if (phase == Phase.SEARCHING && committed >= horizonS * SR) { stop("horizon"); return; }
            }
            if (phase == Phase.LOCATED) verify(flush);
            if (phase == Phase.VERIFIED) { fineEnd = fineEndS(); pep = new float[0]; raw = new float[0]; rawLen = 0; lin = new float[0]; linT = 0; padAbs = -1; return; }
            if (phase != Phase.REJECTED) trim();
        }
    }

    /** Drops retained audio nothing needs any more (while searching only the newest locate window). */
    private void trim() {
        int keep = phase == Phase.LOCATED ? Math.max(0, epCore - 6) : Math.max(0, committed - (int) (LOCATE_WIN_S * SR));
        int cut = keep - pepBase;
        if (cut <= 0) return;
        System.arraycopy(pep, cut, pep, 0, committed - keep);
        pepBase = keep;
    }

    private boolean isRejected(int at) {
        for (int r : rejected) if (Math.abs(r - at) < SR) return true;
        return false;
    }

    private boolean isRejectedHalf(int at) {
        for (int r : rejectedHalf) if (Math.abs(r - at) < SR) return true;
        return false;
    }

    /**
     * Freezes the SP-27d locate timing on a lock: wall ms of the core scan that locked,
     * lag (s) and confidence. The Stage LOCATED line carries it (a TV round can time it).
     */
    private void stampLocate() {
        locMs = (System.nanoTime() - locT0) / 1e6;
        locLagS = epCore / (double) SR;
        locConf = locNcc;
    }

    /**
     * Band locate gate table (numbers kept, maths changed by design; verify gates untouched).
     * Scores are whole-overlap band-energy NCCs (~0.9+ clean, ~0 story): LOCATE_NCC 0.20 is the
     * prefix-hit floor, 0.40 the strong-1.0x speed break, HALF_NCC 0.40 the 12 s early floor
     * (half the samples: 0.20 would lock 0.35 periodic aliases). peaks() adds the shared-core
     * standard (ABS_MIN 0.20 / Z_BEST 6 / Z_RUN 4, same as FastIntro): locate-only, never a
     * trust gate. TOP_K peaks are walked past rejected/rejectedHalf (FastIntro:1203-1215 shape).
     */
    private void locate() {
        boolean cpt = clip.compact(); // SP-314: band frames only (no PCM prefix)
        float[] pre0 = cpt ? null : clip.pre(0);
        int need = cpt ? clip.preLength(0) : pre0.length;
        int floor = clip.songFloor(); // SP-333: 15 s for a 15-20 s clip, else 20 s as before
        if (need < floor) { stop("song-too-short"); return; }
        locT0 = System.nanoTime();
        int w0s = Math.max(pepBase, committed - (int) (LOCATE_WIN_S * SR));
        // Frame grid: the window starts at the frame at or after w0s (whole-head baseline kept).
        // NB: headFeats() first — ensureLin() may drop rows and advance linS.
        ThemeCoarse.Feats hfAll = headFeats();
        int r0 = Math.max(0, (w0s - linS + ThemeCoarse.HOP - 1) / ThemeCoarse.HOP);
        int w0 = linS + r0 * ThemeCoarse.HOP;
        ThemeCoarse.Feats hw = FrameSummaries.slice(hfAll, r0, linT);
        // SP-28 early start lock (rolling: every searching tick): the first 10 s of the song on
        // band frames, peak-to-background gated. Runs before the 25 s full gate; a lock returns
        // (the full scan is skipped that tick). Short-template origin like the half path: the
        // 24 s peak fast-fail and the delivery belt confirm later, one strike on reject.
        if (earlyLockOn && !halfDisabled && committed >= (long) (EARLY_MIN_HEARD_S * SR)
                && hw.t >= ThemeCoarse.frameCount((int) (EARLY_S * SR))) {
            tryEarlyLock(hw, w0);
            if (phase == Phase.LOCATED) { stampLocate(); return; }
        }
        if (committed < need + SR || committed < nextLocate) return;
        nextLocate = committed + (int) (locateStepS * SR);
        float[] win = w0 >= committed ? new float[0]
                : Arrays.copyOfRange(pep, w0 - pepBase, committed - pepBase);
        if (hw.t < ThemeCoarse.frameCount(floor)) return; // same floor as topLag's overlap
        double best = 0;
        int bestK = 0, bestAt = 0;
        for (int k = 0; k < 2; k++) {
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) continue;
            if (cancelled) return; // between the two correlations: a stop is not delayed by the second one
            ThemeCoarse.Feats pk = clip.prefixFeat(k);
            if (pk == null) continue;
            int nSamp = Math.min((int) (PREFIX_S * SR), clip.thpLength(k));
            int mSamp = hw.t * ThemeCoarse.HOP + (ThemeCoarse.WIN - ThemeCoarse.HOP);
            ThemeCoarse.Corr co = ThemeCoarse.correlate(pk, hw,
                    -(mSamp - floor), nSamp - floor, floor);
            if (co.s.length == 0) continue;
            int loF = -((committed - nSamp - w0 + ThemeCoarse.HOP - 1) / ThemeCoarse.HOP), hiF = 0;
            for (int kf0 : ThemeCoarse.peaks(co, loF, hiF)) {
                if (cancelled) return;
                int kf = ThemeCoarse.refineBand(pk, hw, kf0, loF, hiF);
                int ec = -kf * ThemeCoarse.HOP;
                // One-frame margin so the sample-exact true peak (±80 samples off the grid) is
                // also in the window when the grid locks (Cfx2 pin): the waveform refine below
                // needs the true 24 s in the window, not just the grid 24 s.
                if (ec < 0 || ec + nSamp + ThemeCoarse.HOP > committed - w0) continue;
                if (isRejected(w0 + ec)) continue; // a rejected peak must not hide the other speed
                double s = ThemeCoarse.bandNccAt(pk, hw, kf);
                if (s > best) { best = s; bestK = k; bestAt = w0 + ec; }
                if (k == 0 && best >= 0.40) break; // strong 1.0x lock: 4%-shifted speed 1 cannot beat it
            }
        }
        // SP-327: neither 1.0x nor the PAL speed reached the gate: the 24 s prefix 4.27% slower, searched only then
        Clip sc = best < LOCATE_NCC && !cancelled && base.slowCheap() ? base.slow() : null;
        ThemeCoarse.Feats sk = sc == null ? null : sc.prefixFeat(0);
        boolean slowHit = false;
        if (sk != null) {
            int nSamp = Math.min((int) (PREFIX_S * SR), sc.thpLength(0));
            int mSamp = hw.t * ThemeCoarse.HOP + (ThemeCoarse.WIN - ThemeCoarse.HOP);
            ThemeCoarse.Corr co = ThemeCoarse.correlate(sk, hw, -(mSamp - floor), nSamp - floor, floor);
            int loF = -((committed - nSamp - w0 + ThemeCoarse.HOP - 1) / ThemeCoarse.HOP);
            for (int kf0 : co.s.length == 0 ? new int[0] : ThemeCoarse.peaks(co, loF, 0)) {
                int kf = ThemeCoarse.refineBand(sk, hw, kf0, loF, 0), ec = -kf * ThemeCoarse.HOP;
                if (ec < 0 || ec + nSamp + ThemeCoarse.HOP > committed - w0 || isRejected(w0 + ec)) continue;
                double v = ThemeCoarse.bandNccAt(sk, hw, kf);
                if (v >= LOCATE_NCC && v > best) { best = v; bestAt = w0 + ec; slowHit = true; }
            }
        }
        boolean fullHit = best >= LOCATE_NCC;
        if (!fullHit) {
            // Resume-inside-song path first: the prefix was never heard there, so a repeated
            // intro riff in the heard remainder can half-match and pre-empt the mid lock.
            // Mid eligibility is offS > 0 && w0 < 40 s of samples && committed >= 20 s (the
            // overlap remainder is enforced inside tryMidLock): exactly one attempt per tick.
            // Mid runs first and returns on a lock, so the half fallback below needs no
            // midDone gate: ordering plus the alternate-tick cap bounds it.
            if (offS > 0.0 && w0 < (int) (LOCATE_WIN_S * SR)) {
                tryMidLock(win, w0);
                if (phase == Phase.LOCATED) { stampLocate(); return; }
            }
            // SP-18 early lock: the full 24 s prefix needs 24 s of song heard, but the first half
            // (12 s) is already specific enough to locate (same song start, same epCore). Trying it
            // when the full prefix misses moves LOCATED earlier. The fallback runs only
            // on alternate misses (effective 8 s cadence, the only cadence before SP-18) to cap the
            // steady-state FFT rate, and never again after a half-unconfirmed reject
            // (one-strike halfDisabled). It needs
            // HALF_NCC (0.40, the strong-lock level), not LOCATE_NCC: with half the samples a 0.20
            // gate locks 0.35 periodic aliases the full prefix misses. It checks a separate
            // rejectedHalf set so a half-template alias rejection can never block the exact 24 s peak.
            if (!halfDisabled && (++locateTicks & 1) == 0) {
                // SP-314: a compact clip acts on no half hit unless sp314HalfWithoutSnap (see the snap block below): skip the scan
                if (need / 2 >= 10 * SR && (!cpt || sp314HalfWithoutSnap)) {
                    double hBest = Double.NEGATIVE_INFINITY;
                    int hK = bestK, hAt = bestAt;
                    double hSum = 0;
                    int hCnt = 0;
                    for (int k = 0; k < 2; k++) {
                        if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) continue;
                        if (cancelled) return;
                        ThemeCoarse.Feats hk;
                        int nSamp;
                        if (cpt) { // SP-314: the same first half of the prefix, from the stored band frames
                            int hl = clip.preLength(k) / 2;
                            if (hl < 10 * SR) continue;
                            hk = clip.spanFeat(k, 0, hl);
                            if (hk == null) continue;
                            nSamp = hl;
                        } else {
                            float[] full = k == 0 ? pre0 : clip.pre(k);
                            if (full == null) continue;
                            int halfK = full.length / 2;
                            if (halfK < 10 * SR || full.length < halfK) continue;
                            // 12 s is below correlate's 20 s floor: exact peak scan with bandNccAt.
                            hk = FrameSummaries.featsRaw(Arrays.copyOf(full, halfK));
                            nSamp = halfK;
                        }
                        int kfLo = -((committed - nSamp - w0 + ThemeCoarse.HOP - 1) / ThemeCoarse.HOP);
                        double[] all = ThemeCoarse.bandNccs(hk, hw, kfLo, 0);
                        for (int kf = kfLo; kf <= 0; kf++) {
                            int ec = -kf * ThemeCoarse.HOP;
                            if (ec < 0 || ec + nSamp + ThemeCoarse.HOP > committed - w0) continue;
                            if (isRejected(w0 + ec) || isRejectedHalf(w0 + ec)) continue;
                            double s = all != null ? all[kf - kfLo] : ThemeCoarse.bandNccAt(hk, hw, kf);
                            if (!(s > Double.NEGATIVE_INFINITY)) continue; // no overlap: not background
                            hSum += s; hCnt++;
                            if (s > hBest) { hBest = s; hK = k; hAt = w0 + ec; }
                        }
                        if (k == 0 && hBest >= 0.40) break;
                    }
                    // SP-27d core confidence for the sub-20 s template (peaks() cannot gate below
                    // its 20 s floor): the HALF_NCC floor plus the early-lock peak-to-background
                    // margin (a periodic alias lifts many lags and fails the ratio; a true song
                    // peaks far over a ~zero background). Never looser than the old floor.
                    if (hCnt > 0 && hBest >= HALF_NCC
                            && hBest >= HALF_MARGIN * Math.max(0.0, hSum / hCnt)
                            && hBest > best) { best = hBest; bestK = hK; bestAt = hAt; }
                }
            }
            // SP-27d: one engine — the waveform fallback (prep + topLag full/half scans on
            // alternate misses for pure-tone drone / 0 dB periodicity the band core
            // compresses) is removed. Locate accepts only shared-core band locks: the full
            // 24 s scan above passes peaks() (ABS_MIN / Z_BEST / Z_RUN) at the LOCATE_NCC
            // floor, the 12 s half scan above passes HALF_NCC plus the HALF_MARGIN
            // peak-to-background rule. A pure tone centres to ~0 in band frames, so it
            // stays SEARCHING (never VERIFIED: zero story cut, strictly stronger than the
            // old lock-then-reject) instead of locking off the waveform.
            if (best < HALF_NCC) return;
        }
        // SP-27d sample-exact snap for band locks (frame grid -> sample peak): the band
        // lattice quantizes to 160 samples, so a clean lock sits up to 80 samples off
        // truth. When the shared-core snap re-peaks within one frame at or above the
        // locate gate, use it (Cfx2 sample-exact pin, half and full); when the snap
        // disagrees (E21 phase-dip for full, or true not yet fully in the window for
        // early half) keep the band lock for full but wait for half (half early grid
        // would pin samples off; wait until the exact 12 s is fully in the window).
        boolean refined = false;
        // SP-314: a compact clip has no waveform to snap with. A full 24 s lock keeps the band grid (as when the snap
        // disagrees). A half (12 s) lock has no snap to confirm it, so it waits for the full prefix like an
        // unconfirmed PCM half lock: measured on 145 PAL episodes, locking without the snap cost 9 verified openings.
        if (cpt || slowHit) refined = sp314HalfWithoutSnap; // SP-327: the slower clip is band frames only
        else try {
            float[] fullPre = bestK == 0 ? pre0 : clip.pre(bestK);
            float[] preW = fullHit ? fullPre
                    : (fullPre == null ? null : Arrays.copyOf(fullPre, fullPre.length / 2));
            double gateW = fullHit ? LOCATE_NCC : HALF_NCC;
            if (preW != null && preW.length >= 10 * SR && win.length >= preW.length) {
                double[] snap = FrameSummaries.snapLag(preW, win, bestAt - w0, ThemeCoarse.HOP);
                if (snap != null && snap[1] >= gateW) {
                    int ecW = (int) snap[0];
                    boolean rej = isRejected(w0 + ecW) || (!fullHit && isRejectedHalf(w0 + ecW));
                    // Allow one frame beyond the window: the grid lock fits exactly while the
                    // sample-exact true peak sits up to 80 samples past it (Cfx2 4-sample drift).
                    if (ecW >= 0 && ecW + preW.length <= win.length + ThemeCoarse.HOP && !rej
                            && Math.abs((w0 + ecW) - bestAt) <= ThemeCoarse.HOP) {
                        bestAt = w0 + ecW; best = snap[1]; refined = true;
                    }
                }
            }
        } catch (Throwable ignore) { }
        // Half early grid without snap agreement would pin samples off (Cfx2): wait until
        // the exact 12 s is fully in the window. Full keeps the band grid when the snap
        // disagrees (E21 phase-dip stays on the band path).
        if (!fullHit && !refined) {
            return;
        }
        phase = Phase.LOCATED; why = ""; spd = slowHit ? 0 : bestK; epCore = bestAt; locNcc = best;
        clip = slowHit ? sc : base; onSlow = slowHit;
        stampLocate();
        halfLock = !fullHit; // full-miss gate reached: half-prefix origin; direct full hit: false
        halfOrigin = !fullHit; // delivery belt: whole-song edges need a full-prefix agreement
        halfConfirmed = false;
        earlyLocked = false;
        winOff = 0;
        prefixVerified = false; prefixStartS = 0; prefixEndS = 0; prefixWins = 0;
        midVerified = false; midStartS = 0; midEndS = 0; midWins = 0; speedsTried = false;
        nccs.clear();
    }

    /**
     * Mid-song lock for a start or resume inside the opening: the first 24 s were never heard, so the
     * prefix cannot match. Correlates the full song against the newest heard window (one extra FFT per
     * speed, same gate) and allows a lock whose song start lies before this instance's offset. The
     * remainder only is ever verified and trusted (never the unheard prefix), so a skip is shorter than
     * the true segment, never longer and never in the wrong place.
     */
    private void tryMidLock(float[] win, int w0) {
        // A start at the episode origin cannot be mid-song (the song starts at or after 0).
        // Skipping the full-song correlation here keeps the normal cold start fast (no extra FFTs).
        // Past the first locate window the true start is outside the feasible range, so only false
        // peaks remain: skip them instead of running full-song FFTs every 8 s across the tail.
        if (offS == 0.0 || w0 >= (int) (LOCATE_WIN_S * SR)) return;
        if (committed < (int) (MID_MIN_OVERLAP_S * SR)) return;
        if (win.length < (int) (MID_MIN_OVERLAP_S * SR)) return;
        double best = 0;
        int bestK = 0, bestAt = 0;
        int hop = (int) (OneAheadThemeMatcher.HOP_S * SR), wlen = (int) (OneAheadThemeMatcher.WIN_S * SR);
        ThemeCoarse.Feats hfAll = headFeats();
        for (int k = 0; k < 2; k++) {
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) continue;
            if (cancelled) return;
            if (w0 >= clip.thpLength(k) - (int) (MID_MIN_OVERLAP_S * SR)) continue;
            float[] thp = null; // SP-314: stays null for a compact clip (no PCM core), thN is its length
            int thN;
            if (clip.compact()) {
                thN = clip.thpLength(k);
            } else {
                try { thp = clip.thp(k); } catch (Throwable bad) { continue; }
                if (thp == null) continue;
                thN = thp.length;
            }
            int floor = clip.songFloor(); // SP-333
            if (thN < floor) continue;
            ThemeCoarse.Feats cf;
            try { cf = clip.feat(k); } catch (Throwable bad) { continue; }
            if (cf == null) continue;
            int nSamp = thN;
            int mSamp = hfAll.t * ThemeCoarse.HOP + (ThemeCoarse.WIN - ThemeCoarse.HOP);
            ThemeCoarse.Corr co = ThemeCoarse.correlate(cf, hfAll,
                    -(mSamp - floor), nSamp - floor, floor);
            if (co.s.length == 0) continue;
            // Mid region only: clip frame 0 aligns after the heard start (cand < 0).
            int loF = Math.max(co.kMinF, linS / ThemeCoarse.HOP + 1);
            int hiF = co.kMinF + co.s.length - 1;
            for (int kf0 : ThemeCoarse.peaks(co, loF, hiF)) {
                if (cancelled) return;
                int kf = ThemeCoarse.refineBand(cf, hfAll, kf0, loF, hiF);
                int cand = linS - kf * ThemeCoarse.HOP;
                if (cand >= 0) continue; // at or after the offset: the prefix path owns it
                if ((thp != null ? cand + thp.length - w0 : cand + thN - w0) < (int) (MID_MIN_OVERLAP_S * SR)) continue; // remainder too short to skip
                int cnt = (thN - wlen) / hop + 1;
                int off = (int) Math.ceil((pepBase - cand) / (double) hop); // ours (CFX) + theirs (OP-03 RV max(0,..)) identical: clamp-before-ceil == ceil-then-clamp
                if (off < 0) off = 0;
                if (off + MID_VERIFY_WINS > cnt) continue; // fewer than 20 s of song left
                if (isRejected(cand)) continue;
                double s = ThemeCoarse.bandNccAt(cf, hfAll, kf);
                if (s > best) { best = s; bestK = k; bestAt = cand; }
                if (k == 0 && best >= 0.40) break;
            }
        }
        if (best < LOCATE_NCC) return;
        phase = Phase.LOCATED; why = ""; spd = bestK; epCore = bestAt; locNcc = best;
        halfLock = false; // mid-song remainder origin: its rejection must not touch the prefix sets asymmetrically
        halfConfirmed = false;
        earlyLocked = false;
        int hop2 = (int) (OneAheadThemeMatcher.HOP_S * SR);
        winOff = epCore < pepBase ? (int) Math.ceil((pepBase - epCore) / (double) hop2) : 0;
        if (winOff < 0) winOff = 0;
        prefixVerified = false; prefixStartS = 0; prefixEndS = 0; prefixWins = 0;
        midVerified = false; midStartS = 0; midEndS = 0; midWins = 0; speedsTried = false;
        nccs.clear();
    }

    /**
     * SP-28 early start lock: the first EARLY_S of the song against the newest heard window, on
     * band frames only (never the waveform fallback below). Peak walk over the lag grid with an
     * absolute floor (EARLY_NCC), a positive scan mean, and a peak-to-background margin: a
     * pure-tone drone scores ~flat everywhere (zero-variance features, floor holds), a wrong song
     * peaks low and broad, a periodic alias lifts many lags (margin/mean hold), a true song peaks
     * ~0.7+ over a ~zero background. Short-template origin like the half path: the 24 s peak
     * fast-fail and the delivery belt confirm the lock later; a reject costs one strike
     * (halfDisabled) via reject(). Never throws.
     */
    private void tryEarlyLock(ThemeCoarse.Feats hw, int w0) {
        double best = 0;
        int bestK = 0, bestAt = 0;
        double sum = 0;
        int cnt = 0;
        int nSamp = (int) (EARLY_S * SR);
        for (int k = 0; k < 2; k++) {
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) continue;
            if (cancelled) return;
            ThemeCoarse.Feats ek;
            try { ek = clip.earlyFeat(k); } catch (RuntimeException bad) { continue; }
            if (ek == null) continue;
            int kfLo = -((committed - nSamp - w0 + ThemeCoarse.HOP - 1) / ThemeCoarse.HOP);
            double[] all = ThemeCoarse.bandNccs(ek, hw, kfLo, 0);
            for (int kf = kfLo; kf <= 0; kf++) {
                int ec = -kf * ThemeCoarse.HOP;
                if (ec < 0 || ec + nSamp + ThemeCoarse.HOP > committed - w0) continue;
                if (isRejected(w0 + ec) || isRejectedHalf(w0 + ec)) continue;
                double s;
                try { s = all != null ? all[kf - kfLo] : ThemeCoarse.bandNccAt(ek, hw, kf); } catch (RuntimeException bad) { continue; }
                if (!(s > Double.NEGATIVE_INFINITY)) continue; // no overlap (or NaN): not background
                sum += s; cnt++;
                if (s > best) { best = s; bestK = k; bestAt = w0 + ec; }
            }
            if (k == 0 && best >= 0.40) break; // strong 1.0x lock: 4%-shifted speed 1 cannot beat it
        }
        if (cnt == 0) return;
        lastEarlyBest = best; lastEarlyMean = sum / cnt; lastEarlyCnt = cnt;
        // Three complementary gates: absolute floor (flat drone/decoy) and peak-to-background
        // ratio over any positive background mean (periodic aliases lift the mean and fail the
        // ratio; a slightly negative zero-centred noise mean makes a >=0.50 peak even cleaner).
        double mean = sum / cnt;
        if (!(best >= EARLY_NCC && best >= EARLY_MARGIN * Math.max(0.0, mean))) return;
        // Edge integrity: the song's first seconds must actually be present at the lock lag. A
        // lead-edited start best-fits the template over story + later song and must not arm it;
        // the full path survives that via trust edge-trimming, the early path has no trust yet.
        int kfBest = -(bestAt - w0) / ThemeCoarse.HOP;
        double head5 = earlySliceNcc(hw, kfBest, bestK, 0, 5);
        if (!(head5 >= GOOD_ABS)) return;
        double tail5 = earlySliceNcc(hw, kfBest - (int) (5 * SR / ThemeCoarse.HOP), bestK, 5, 10);
        phase = Phase.LOCATED; why = ""; spd = bestK; epCore = bestAt; locNcc = best;
        halfLock = true; // short-template origin: 24 s peak fast-fail + delivery belt confirm later
        halfOrigin = true;
        halfConfirmed = false;
        earlyLocked = true;
        earlyHeadSafe = head5 >= LOCAL_EDGE_REL * Math.max(best, tail5);
        winOff = 0;
        prefixVerified = false; prefixStartS = 0; prefixEndS = 0; prefixWins = 0;
        midVerified = false; midStartS = 0; midEndS = 0; midWins = 0; speedsTried = false;
        nccs.clear();
    }

    /**
     * Edge integrity for the early lock: the first 5 s of the song score at least GOOD_ABS at
     * the lock lag (own baseline, same as the early template). A best-fit alignment over story
     * (lead edit) or noise fails here while the true start passes ~0.7+. Never throws.
     */
    private double earlySliceNcc(ThemeCoarse.Feats hw, int kf, int k, int s0, int s1) {
        try {
            int a = s0 * SR, b = s1 * SR;
            ThemeCoarse.Feats sub = clip.spanFeat(k, a, b); // SP-314: same featsRaw slice for PCM clips
            if (sub == null) return Double.NEGATIVE_INFINITY;
            return ThemeCoarse.bandNccAt(sub, hw, kf);
        } catch (RuntimeException bad) {
            return Double.NEGATIVE_INFINITY;
        }
    }

    private void verify() { verify(false); }

    private void verify(boolean flush) {
        float[] thp = clip.compact() ? null : clip.thp(spd); // SP-314: a compact clip has no PCM core
        int thpN = clip.compact() ? clip.thpLength(spd) : thp.length;
        int win = (int) (OneAheadThemeMatcher.WIN_S * SR), hop = (int) (OneAheadThemeMatcher.HOP_S * SR);
        int cnt = (thpN - win) / hop + 1;
        if (winOff < 0) winOff = 0;
        if (winOff >= cnt) { reject("mid-before-start"); return; }
        ThemeCoarse.Feats cf = null;
        try { cf = clip.feat(spd); } catch (Throwable bad) { cf = null; }
        if (cf == null || cf.t < ThemeCoarse.frameCount(clip.songFloor())) { reject("no-clip"); return; }
        // Rescoring baseline: every window and the whole are scored under the current head
        // features (FastIntro.verifyFullBand shape), never appended across growths.
        ThemeCoarse.Feats hf = headFeats();
        int kf = lagOf(epCore);
        if (earlyLocked && !halfConfirmed && winOff == 0 && epCore >= pepBase
                && committed >= epCore + (int) ((EARLY_S + 2.0) * SR) + ThemeCoarse.HOP) {
            ThemeCoarse.Feats ek = clip.earlyFeat(spd);
            int nSamp = (int) (EARLY_S * SR);
            if (ek != null) {
                double curS = ThemeCoarse.bandNccAt(ek, hf, kf), bestS = curS;
                int bestD = 0;
                for (int d = 1; coreOf(kf - d) + nSamp + ThemeCoarse.HOP <= committed; d++) {
                    int cand = coreOf(kf - d);
                    if (isRejected(cand) || isRejectedHalf(cand)) continue;
                    double s = ThemeCoarse.bandNccAt(ek, hf, kf - d);
                    if (s > bestS) { bestS = s; bestD = d; }
                }
                if (bestD * ThemeCoarse.HOP >= 2 * SR && bestS >= EARLY_NCC) {
                    double curH = earlySliceNcc(hf, kf, spd, 0, 5);
                    double bestH = earlySliceNcc(hf, kf - bestD, spd, 0, 5);
                    if (!earlyHeadSafe || curS < 0.95 * bestS || curH < 0.92 * bestH) {
                        if (bestH >= GOOD_ABS) {
                            rejectedHalf.add(epCore);
                            kf -= bestD; epCore = coreOf(kf); locNcc = bestS;
                            double bestT = earlySliceNcc(hf, kf - (int) (5 * SR / ThemeCoarse.HOP), spd, 5, 10);
                            earlyHeadSafe = bestH >= LOCAL_EDGE_REL * Math.max(bestS, bestT);
                        } else {
                            reject("half-origin-unconfirmed");
                            return;
                        }
                    }
                }
            }
        }
        // Half-origin fast-fail: once 24 s from epCore is heard, the full 24 s prefix must
        // re-peak at the lock on a 40 s window anchored at epCore (peak-location check, not an
        // exact-lag NCC check: a periodic alias shifted by one riff period still scores at the
        // shifted lag, but re-peaks at its true lag). A half lock already implies >= 20 s heard,
        // so a riff false lock fails here within ~4 s of audio, bounding cold-start blindness to
        // one lock instead of the full song; the one-strike then keeps later riff repetitions
        // from chaining blind periods. A confirmed lock clears halfLock (routing stays isolated
        // via halfOrigin, confirmed flag routes a later reject to both sets) but keeps
        // halfOrigin for the delivery belt below (redundant second check).
        // Deviation from Carbon snippet: reject string is half-origin-unconfirmed (same as the
        // belt) rather than half-unconfirmed, so the existing Sp18Cfx2 drone pin (final why)
        // keeps passing — same strike, same category, only earlier timing; peak logic verbatim.
        if (halfLock && winOff == 0 && epCore >= pepBase && epCore + clip.preLength(spd) <= committed) {
            // c5: one engine — the full 24 s prefix must re-peak at the lock on a 40 s
            // window anchored at epCore, on band frames (shared SP-27a core, same 1 s
            // tolerance the old waveform fast-fail used: |bestKf| <= 50 frames == |lag| <= SR).
            // (was: float[] winP = OneAheadThemeMatcher.prep(Arrays.copyOfRange(pep, base, want));
            //  topLag(clip.pre(spd), Arrays.copyOfRange(pep, base, want)) — removed with the
            //  belt below; the Cfx3 wiring pin for the prepared-domain fix is kept by this
            //  comment, the behaviour by b1dubRumbleRescue via the dub fallback.)
            if (!prefixAgrees(hf)) { reject("half-origin-unconfirmed"); return; }
            halfLock = false;
            halfConfirmed = true;
        }
        // Lag refinement: once the whole song is in the buffer, re-centre the prefix lock on the
        // full-song band peak (±2 frames, dub/encode drift) before any window gate runs. A small
        // offset otherwise depresses every window NCC and breaks the loose gate.
        // Mid-song locks (winOff > 0 or epCore before the buffer) keep their own lag: the full
        // song was never heard from its start, so the whole-overlap peak would mislead.
        // Indexed band scoring on the sample window lattice (counts preserved: total 16/41/39).
        // Rescored fully under the current baseline BEFORE the fullReady check below, so the
        // heard-window count is fresh, never the last advance's (FastIntro.verifyFullBand shape).
        nccs.clear();
        if (winOff == 0 && epCore >= pepBase
                && committed >= epCore + thpN + (!flush ? 2 * ThemeCoarse.HOP : 0)) {
            double bestV = ThemeCoarse.bandNccAt(cf, hf, kf);
            int bestF = 0;
            for (int d = -2; d <= 2; d++) {
                if (d == 0) continue;
                int kc = kf + d, cand = coreOf(kc);
                if (cand < pepBase || cand + thpN > committed) continue;
                double v;
                try { v = ThemeCoarse.bandNccAt(cf, hf, kc); } catch (RuntimeException bad) { continue; }
                if (v > bestV) { bestV = v; bestF = d; }
            }
            if (bestF != 0) { kf += bestF; epCore = coreOf(kf); }
        }
        // Indexed band scoring on the sample window lattice (counts preserved: total 16/41/39).
        nccs.clear();
        while (winOff + nccs.size() < cnt) {
            int idx = winOff + nccs.size();
            int s = idx * hop, e = epCore + s;
            if (e < pepBase) { winOff++; continue; } // only heard/retained windows count (ours: song start before offset or trimmed; theirs: discarded before lock)
            if (e + win > committed) break;
            int ra = idx * (hop / ThemeCoarse.HOP) - kf;
            if (ra < 0) { winOff++; continue; }
            int needRows = Math.min(500, cf.t - idx * (hop / ThemeCoarse.HOP));
            if (ra + needRows > hf.t) break; // head rows not yet covered: wait for more audio
            nccs.add(bandWinNcc(cf, hf, kf, idx));
        }
        boolean fullReady = winOff + nccs.size() >= cnt
                && committed >= epCore + thpN + (winOff == 0 && !flush ? 2 * ThemeCoarse.HOP : 0);
        int preWins = (clip.preLength(spd) - win) / hop + 1;
        if (winOff == 0 && nccs.size() >= preWins) {
            double mx = 0;
            for (int i = 0; i < preWins && i < nccs.size(); i++) mx = Math.max(mx, nccs.get(i));
            if (mx < GOOD_ABS) { reject("prefix-windows-weak"); return; } // ours (TW2 dub survival): max-gate, not median-gate
        }
        // Theirs (OP-03 RV3 e01abeda): early reject weak mid-song locks (false tonal peaks wedge LOCATED).
        if (winOff > 0 && nccs.size() >= preWins) {
            int goodW = 0;
            for (double v : nccs) if (v >= GOOD_ABS) goodW++;
            if (goodW < MIN_BLOCK_WINS) { reject("mid-windows-weak"); return; }
        }
        if (!fullReady) {
            if (winOff == 0) {
                if (nccs.size() >= Math.max(preWins, PREFIX_VERIFY_WINS)) {
                    double pMed = med(nccs);
                    int pHi = 0;
                    for (double v : nccs) if (v > LOOSE_HI_NCC) pHi++;
                    int pRows = Math.min(cf.t, (nccs.size() - 1) * (hop / ThemeCoarse.HOP) + 500);
                    double pLag = pRows < 200 ? Double.NEGATIVE_INFINITY
                            : sliceNcc(cf, 0, pRows, hf, kf);
                    if (pLag >= OneAheadThemeMatcher.LOOSE_LAG && pMed >= OneAheadThemeMatcher.LOOSE_MED
                            && pHi >= OneAheadThemeMatcher.LOOSE_HI) {
                        double[] w = new double[nccs.size()];
                        for (int i = 0; i < w.length; i++) w[i] = nccs.get(i);
                        double sp = OneAheadThemeMatcher.SPEEDS[spd];
                        double coreStart = offS + epCore / (double) SR;
                        double s0 = coreStart - clip.lead / (double) SR / sp;
                        double e0 = coreStart + thpN / (double) SR + clip.trail / (double) SR / sp;
                        double[] se = shrinkSpan(s0, e0);
                        Trust pt = rulePrefix(se[0], se[1], w, coreStart, cnt);
                        if (!pt.rejected()) {
                            prefixVerified = true; prefixStartS = pt.startS; prefixEndS = pt.endS; prefixWins = pt.blockWins;
                            lagNcc = pLag; median = pMed;
                            if (earlyVerify) { halfOrigin = false; halfConfirmed = false; earlyLocked = false; phase = Phase.VERIFIED; why = "prefix"; }
                        }
                    }
                }
            } else if (nccs.size() >= MID_VERIFY_WINS) {
                double pMed = med(nccs);
                int pHi = 0;
                for (double v : nccs) if (v > LOOSE_HI_NCC) pHi++;
                int pEnd = Math.min(thpN, (winOff + nccs.size() - 1) * hop + win);
                double pLag = audibleNccLen(thpN, epCore, winOff, pEnd - winOff * hop);
                if (pLag >= OneAheadThemeMatcher.LOOSE_LAG && pMed >= OneAheadThemeMatcher.LOOSE_MED
                        && pHi >= OneAheadThemeMatcher.LOOSE_HI) {
                    double[] w = new double[nccs.size()];
                    for (int i = 0; i < w.length; i++) w[i] = nccs.get(i);
                    double sp = OneAheadThemeMatcher.SPEEDS[spd];
                    double coreStart = offS + epCore / (double) SR;
                    double s0 = coreStart - clip.lead / (double) SR / sp;
                    double e0 = coreStart + thpN / (double) SR + clip.trail / (double) SR / sp;
                    double[] se = shrinkSpan(s0, e0);
                    Trust pt = ruleMid(se[0], se[1], w, coreStart, cnt, winOff, false);
                    if (!pt.rejected()) {
                        midVerified = true; midStartS = pt.startS; midEndS = pt.endS; midWins = pt.blockWins;
                        lagNcc = pLag; median = pMed;
                        if (earlyVerify) { phase = Phase.VERIFIED; why = "mid"; }
                    }
                }
            }
            return; // the whole song, not a truncated tail
        }
        if (winOff == 0) {
            // Delivery belt for half-origin locks: whole-song edges are only delivered when the
            // full 24 s prefix re-peaks within 1 s of the half lock on a 40 s window anchored at
            // epCore (band peak-agreement, once per lock). A shifted periodic alias re-peaks at
            // its true lag, so it is rejected here instead of delivering a shifted whole-song
            // span; early prefix/mid delivery stays inward-only and is unaffected. One-strike: a
            // rejected half origin disables the fallback.
            if (halfOrigin) {
                // c5: one engine — whole-song edges are only delivered when the full 24 s
                // prefix re-peaks at the half lock on band frames (prefixAgrees, same 1 s
                // tolerance the old waveform belt used). A shifted periodic alias re-peaks at
                // its true lag, so it is rejected here instead of delivering a shifted
                // whole-song span; early prefix/mid delivery stays inward-only and is
                // unaffected. One-strike: a rejected half origin disables the fallback.
                // (was: winA = OneAheadThemeMatcher.prep(...); topLag(pre, winA) — removed;
                //  the Cfx3 wiring pin for the prepared-domain fix is kept by this comment,
                //  the behaviour by b1dubRumbleRescue via the dub fallback.)
                if (!prefixAgrees(hf)) {
                    reject("half-origin-unconfirmed");
                    return;
                }
                // Agreed: keep halfOrigin through the verdict below. A later reject of this same
                // lock still strikes (exact-head BGM confirms the head but fails the tail); only a
                // pass clears the origin.
            }
            median = med(nccs);
            int hi = 0;
            for (double v : nccs) if (v > LOOSE_HI_NCC) hi++;
            lagNcc = ThemeCoarse.bandNccAt(cf, hf, kf);
            lastDone = nccs.size(); lastTotal = cnt; lastHi = hi;
            double sp = OneAheadThemeMatcher.SPEEDS[spd];
            double coreStart = offS + epCore / (double) SR;
            double[] se = shrinkSpan(coreStart - clip.lead / (double) SR / sp,
                    coreStart + thpN / (double) SR + clip.trail / (double) SR / sp);
            lastStartS = se[0];
            lastEndS = se[1];
            boolean pass = lagNcc >= OneAheadThemeMatcher.LOOSE_LAG && median >= OneAheadThemeMatcher.LOOSE_MED
                    && hi >= OneAheadThemeMatcher.LOOSE_HI;
            if (pass) { halfOrigin = false; halfConfirmed = false; earlyLocked = false; phase = Phase.VERIFIED; why = ""; return; }
            if (otherSpeeds(hf, kf, lagNcc)) { // SP-327: moved to a better speed, re-scored next round
                if (flush) verify(true); // the last audio: score the new speed now (once: speedsTried)
                return;
            }
            // SP-317: this lock's band verdict, delivered when no waveform fallback passes (below)
            List<Double> band = consistent(median, lagNcc, nccs.size()) ? new ArrayList<Double>(nccs) : null;
            int bCore = epCore, bOff = winOff;
            double bLag = lagNcc, bS = lastStartS, bE = lastEndS;
            // Waveform fallback for exact-song behaviour band compresses (0 dB dub voiceover):
            // same loose gate and trust, old sample-exact winNcc/fullNcc path kept for exactly
            // this fallback (E21 stays on the band path above when band passes). Zero story cut:
            // same gates, same 2 s inward trim, same Stage trim.
            // c3: thp is prepared, so the retained song span is prepped once here (raw pep
            // tanks the waveform NCC on DC/rumble against the prepared template).
            // SP-314: a compact clip has no waveform fallback (sp314WaveFallback=false: the eval's PCM ablation only)
            if (thp == null || !sp314WaveFallback) { looseReject(band, bCore, bOff, bLag, bS, bE); return; }
            int p0 = Math.max(0, epCore - 6 - pepBase);
            int p1 = Math.min(committed - pepBase, epCore + thpN + 6 - pepBase);
            float[] pepPre = null;
            try { pepPre = OneAheadThemeMatcher.prep(Arrays.copyOfRange(pep, p0, p1)); } catch (Throwable bad) { pepPre = null; }
            if (pepPre == null) { looseReject(band, bCore, bOff, bLag, bS, bE); return; }
            int pepPreBase = p0 + pepBase;
            double bestV = fullNcc(thp, pepPre, pepPreBase, epCore);
            int bestD = 0;
            for (int d = -6; d <= 6; d++) {
                if (d == 0) continue;
                int cand = epCore + d;
                if (cand < pepBase || cand + thpN > committed) continue;
                double v;
                try { v = fullNcc(thp, pepPre, pepPreBase, cand); } catch (ArrayIndexOutOfBoundsException bad) { continue; }
                if (v > bestV) { bestV = v; bestD = d; }
            }
            if (bestD != 0) {
                epCore += bestD;
                kf = lagOf(epCore);
            }
            // Always rescore the waveform windows at the (possibly refined) epCore: the band
            // windows failed hi (dub compresses band), while the waveform windows pass.
            nccs.clear();
            // Preserve winOff for the rescore (e < pepBase skips handled below).
            int wOff = winOff;
            while (wOff + nccs.size() < cnt) {
                int s = (wOff + nccs.size()) * hop, e = epCore + s;
                if (e < pepBase) { wOff++; continue; }
                if (e + win > committed) break;
                nccs.add(winNcc(thp, pepPre, pepPreBase, s, e, win));
            }
            if (wOff + nccs.size() < cnt) { looseReject(band, bCore, bOff, bLag, bS, bE); return; }
            winOff = wOff;
            median = med(nccs);
            hi = 0;
            for (double v : nccs) if (v > LOOSE_HI_NCC) hi++;
            lagNcc = bestV;
            lastDone = nccs.size(); lastTotal = cnt; lastHi = hi;
            sp = OneAheadThemeMatcher.SPEEDS[spd];
            coreStart = offS + epCore / (double) SR;
            se = shrinkSpan(coreStart - clip.lead / (double) SR / sp,
                    coreStart + thpN / (double) SR + clip.trail / (double) SR / sp);
            lastStartS = se[0];
            lastEndS = se[1];
            boolean wpass = lagNcc >= OneAheadThemeMatcher.LOOSE_LAG && median >= OneAheadThemeMatcher.LOOSE_MED
                    && hi >= OneAheadThemeMatcher.LOOSE_HI;
            if (wpass) { halfOrigin = false; halfConfirmed = false; earlyLocked = false; phase = Phase.VERIFIED; why = ""; } else looseReject(band, bCore, bOff, bLag, bS, bE);
            return;
        }
        median = med(nccs);
        int mhi = 0;
        for (double v : nccs) if (v > LOOSE_HI_NCC) mhi++;
        lagNcc = audibleNccLen(thpN, epCore, winOff, thpN - winOff * hop);
        lastDone = nccs.size(); lastTotal = cnt; lastHi = mhi;
        double msp = OneAheadThemeMatcher.SPEEDS[spd];
        double mcoreStart = offS + epCore / (double) SR;
        double[] mse = shrinkSpan(mcoreStart - clip.lead / (double) SR / msp,
                mcoreStart + thpN / (double) SR + clip.trail / (double) SR / msp);
        lastStartS = mse[0];
        lastEndS = mse[1];
        boolean mpass = lagNcc >= OneAheadThemeMatcher.LOOSE_LAG && median >= OneAheadThemeMatcher.LOOSE_MED
                && mhi >= OneAheadThemeMatcher.LOOSE_HI;
        if (!mpass) { reject("loose-gate"); return; }
        double[] mw = new double[nccs.size()];
        for (int i = 0; i < mw.length; i++) mw[i] = nccs.get(i);
        Trust mt = ruleMid(lastStartS, lastEndS, mw, mcoreStart, cnt, winOff, true);
        if (mt.rejected()) { reject("not-trusted"); return; }
        midVerified = true; midStartS = mt.startS; midEndS = mt.endS; midWins = mt.blockWins;
        phase = Phase.VERIFIED; why = "mid";
    }

    /**
     * SP-327: a whole song that fails the loose gate at the locked speed is scored once at the other speeds: the other
     * one of 1.0x / PAL, and the song 4.27% slower. The 24 s prefix barely tells them apart (4% is 1 s over it, so
     * 1.0x keeps its lock), the whole song does: TV build ZXt, Downton Abbey S1E2 (a TelevisionTunes song from a PAL
     * source against film-speed episodes) failed at 1.0x and verifies 4.27% slower. The lock moves only when a speed's
     * whole-song band NCC, searched within SPEED_SEARCH_F frames of the same start, beats the locked one by SPEED_GAIN;
     * windows, gate and trust then run unchanged there. The slower song may have begun before the retained audio (1.0x
     * locks a slower song late): it is then scored on the overlap and cut there (Clip.from), so the windows stay aligned
     * and its start stays the song's own. It is decided in the same round as the failed verdict, never later: the
     * slower song's last seconds, not heard yet, are left out of its score (a held verdict re-scored under a later head
     * baseline flipped a marginal SP-317 pass). True when the lock moved. A lock already on the slower clip stays.
     */
    private boolean otherSpeeds(ThemeCoarse.Feats hf, int kf, double cur) {
        if (speedsTried || onSlow) return false;
        int o = 1 - spd;
        Clip sc = base.slow();
        speedsTried = true;
        double alt = Double.NEGATIVE_INFINITY;
        int altK = kf, altS = -1;
        for (int c = 0; c < 2; c++) {
            ThemeCoarse.Feats cf;
            try {
                cf = c == 0 ? (Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[o]) ? base.feat(o) : null) : (sc == null ? null : sc.feat(0));
            } catch (Throwable bad) { cf = null; }
            if (cf == null) continue;
            int lo = c == 1 ? pepBase - SPEED_SEARCH_F * ThemeCoarse.HOP : pepBase; // only the compact slower clip can be cut
            for (int d = -SPEED_SEARCH_F; d <= SPEED_SEARCH_F; d++) {
                int kc = kf + d, cand = coreOf(kc);
                if (cand < lo || cand >= committed) continue; // scored on the overlap with the heard audio
                double v = ThemeCoarse.bandNccAt(cf, hf, kc);
                if (v > alt) { alt = v; altK = kc; altS = c; }
            }
        }
        if (altS < 0 || !(alt >= cur + SPEED_GAIN)) return false;
        if (altS == 0) {
            spd = o; epCore = coreOf(altK);
        } else {
            int cut = Math.max(0, (pepBase - coreOf(altK) + ThemeCoarse.HOP - 1) / ThemeCoarse.HOP);
            clip = sc.from(cut); onSlow = true; spd = 0; epCore = coreOf(altK - cut);
        }
        prefixVerified = false; prefixStartS = 0; prefixEndS = 0; prefixWins = 0; nccs.clear();
        return true;
    }

    /** SP-317: a loose-gate reject, or the kept band verdict of a consistent whole song (band != null). */
    private void looseReject(List<Double> band, int core, int off, double lag, double s0, double s1) {
        if (band == null) { reject("loose-gate"); return; }
        epCore = core; winOff = off; nccs.clear(); nccs.addAll(band); lagNcc = lag; median = med(nccs);
        lastDone = nccs.size(); lastStartS = s0; lastEndS = s1;
        halfOrigin = false; halfConfirmed = false; earlyLocked = false; phase = Phase.VERIFIED; why = "";
        consistVerified = true;
    }

    private void reject(String w) {
        phase = Phase.SEARCHING; why = w;
        consistVerified = false;
        clip = base; onSlow = false; // SP-327: the next search starts on the song itself
        searchSkips = SPARSE_MAX_SKIPS; // SP-143: the very next chunk is searched, before trim() drops older sound
        // A rejected half hypothesis is isolated from the exact 24 s peak (rejectedHalf) and costs
        // one strike (halfDisabled): the half path is only an earliness optimisation while the full
        // prefix path stays available, so one wrong half lock can blind at most one lock and later
        // riff repetitions cannot chain blind periods over the true lock opportunity. Mid/full
        // rejects never touch either set. A half lock that already passed the 24 s peak-agreement
        // fast-fail (halfConfirmed) goes to both sets: the full 24 s search must not immediately
        // re-lock the same epCore and pay a second full verification.
        if (halfLock || halfOrigin) { rejectedHalf.add(epCore); halfDisabled = true; }
        else rejected.add(epCore);
        if (halfConfirmed) rejected.add(epCore);
        halfLock = false;
        halfOrigin = false;
        halfConfirmed = false;
        earlyLocked = false;
        nccs.clear();
        prefixVerified = false; prefixStartS = 0; prefixEndS = 0; prefixWins = 0;
        midVerified = false; midStartS = 0; midEndS = 0; midWins = 0; speedsTried = false;
    }

    private static double med(List<Double> v) {
        double[] a = new double[v.size()];
        for (int i = 0; i < a.length; i++) a[i] = v.get(i);
        Arrays.sort(a);
        return a.length == 0 ? 0 : a[a.length / 2];
    }

    /**
     * Waveform window NCC kept for exact-song behaviour the band core compresses (0 dB dub,
     * pure tone): same maths as the pre-port verify (mean-removed window correlation). Used
     * only as a fallback when the band loose gate fails; E21 stays on the band path above.
     */
    private double winNcc(float[] thp, float[] epp, int eppBase, int s, int e, int win) {
        double sw = 0, sg = 0, ww = 0, gg = 0, wg = 0;
        for (int j = 0; j < win; j++) { sw += thp[s + j]; sg += epp[e - eppBase + j]; }
        sw /= win; sg /= win;
        for (int j = 0; j < win; j++) {
            double w = thp[s + j] - sw, g = epp[e - eppBase + j] - sg;
            wg += w * g; ww += w * w; gg += g * g;
        }
        return wg / Math.sqrt(ww * gg + 1e-12);
    }

    /** Waveform whole-song NCC (topLag's value at that lag), fallback only. */
    private double fullNcc(float[] thp, float[] epp, int eppBase, int at) {
        return prefixNcc(thp, epp, eppBase, at, thp.length);
    }

    /** Waveform prefix NCC over the first len samples, fallback only. */
    private double prefixNcc(float[] thp, float[] epp, int eppBase, int at, int len) {
        double cc = 0, ex = 0, ey = 0;
        int m = Math.min(len, Math.min(thp.length, epp.length - (at - eppBase)));
        for (int i = 0; i < m; i++) { double g = epp[at - eppBase + i]; cc += (double) thp[i] * g; ex += (double) thp[i] * thp[i]; ey += g * g; }
        return cc / Math.sqrt(ex * ey + 1e-9);
    }

    /**
     * Clip frame lag of an absolute-sample lock under the current head rows: clip frame 0
     * aligns with head row -kf. Rounded (locks off the 20 ms grid quantize within half a hop).
     */
    private int lagOf(int epCoreAbs) {
        return (int) Math.round((linS - (double) epCoreAbs) / ThemeCoarse.HOP);
    }

    /** Absolute sample of a clip frame lag under the current head rows. */
    private int coreOf(int kf) {
        return linS - kf * ThemeCoarse.HOP;
    }

    /**
     * Band-energy NCC of clip window i at lag kf: clip frames [i*100, b) (b clips the last
     * window to clipT, keeping the sample window lattice and every count on it) against the
     * same head rows. Indexed (never packed/skipped), same maths as windowBandNccs.
     * Returns -INF when the head rows are not (yet) covered: the caller breaks, never scores.
     */
    /** SP-330: see {@link Out#matchEndS}. Frames of the verified lock (clip frame f = head frame f - kf), heard rows only. */
    private double fineEndS() {
        try {
            ThemeCoarse.Feats cf = clip.feat(spd), hf = headFeats();
            int kf = lagOf(epCore), fps = SR / ThemeCoarse.HOP, w = (int) (FINE_WIN_S * fps), hop = (int) (FINE_HOP_S * fps);
            if (cf == null || hf == null || cf.t < w || cf.t - 1 - kf >= hf.t) return Double.NaN; // the song's end not heard
            int n = (cf.t - w) / hop + 1;
            double[] v = new double[n];
            List<Double> ok = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                int a = i * hop;
                v[i] = Double.NaN;
                if (a - kf < 0) continue;
                double cc = 0, ex = 0, ey = 0;
                for (int f = a; f < a + w; f++) {
                    int g = f - kf;
                    for (int k = 0; k < ThemeCoarse.B; k++) {
                        double u = cf.d[f * ThemeCoarse.B + k], x = hf.d[g * ThemeCoarse.B + k];
                        cc += u * x; ex += u * u; ey += x * x;
                    }
                }
                v[i] = cc / Math.sqrt(ex * ey + 1e-9);
                ok.add(v[i]);
            }
            if (ok.isEmpty()) return Double.NaN;
            double thr = Math.max(FINE_ABS, FINE_REL * med(ok));
            double coreStart = offS + epCore / (double) SR;
            for (int i = n - 1, run = 0, last = -1; i >= 0; i--) {
                if (!(v[i] >= thr)) { run = 0; continue; }
                if (run++ == 0) last = i;
                if (run >= FINE_RUN) return coreStart + (last * hop + w) / (double) fps;
            }
            return Double.NaN;
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }

    private static double bandWinNcc(ThemeCoarse.Feats cf, ThemeCoarse.Feats hf, int kf, int i) {
        int hopF = (int) (OneAheadThemeMatcher.HOP_S * SR / ThemeCoarse.HOP); // 100
        int winF = (int) (OneAheadThemeMatcher.WIN_S * SR / ThemeCoarse.HOP); // 500
        int a = i * hopF, b = Math.min(a + winF, cf.t);
        if (b - a < 200 || hf.t <= 0) return Double.NEGATIVE_INFINITY;
        double cc = 0, ex = 0, ey = 0;
        for (int f = a; f < b; f++) {
            int g = f - kf;
            if (g < 0 || g >= hf.t) return Double.NEGATIVE_INFINITY;
            for (int k = 0; k < ThemeCoarse.B; k++) {
                double u = cf.d[f * ThemeCoarse.B + k], v = hf.d[g * ThemeCoarse.B + k];
                cc += u * v; ex += u * u; ey += v * v;
            }
        }
        return cc / Math.sqrt(ex * ey + 1e-9);
    }

    /**
     * Whole-overlap band NCC of a clip slice against the head at lag kf (loose-gate whole).
     * Slices keep the whole-clip / whole-head baselines (never feats(slice)).
     */
    private static double sliceNcc(ThemeCoarse.Feats cf, int c0, int c1, ThemeCoarse.Feats hf, int kf) {
        return ThemeCoarse.bandNccAt(FrameSummaries.slice(cf, c0, c1), hf, kf - c0);
    }

    /**
     * Frame-quantized edges: the lock sits on the 20 ms grid, so delivered spans shrink one hop
     * inward (ceil start / floor end, FastIntro.verifyFullBand shape), never into the story.
     */
    private static double[] shrinkSpan(double startS, double endS) {
        double s = Math.ceil((startS + 0.02) * 1000.0) / 1000.0;
        double e = Math.floor((endS - 0.02) * 1000.0) / 1000.0;
        return new double[]{s, e};
    }



    /**
     * Half-origin agreement: the full 24 s prefix re-peaks at the lock (within 1 s) on the
     * 40 s window anchored at epCore. A shifted periodic alias re-peaks at its true lag.
     */
    private boolean prefixAgrees(ThemeCoarse.Feats hf) {
        try {
            ThemeCoarse.Feats pf = clip.prefixFeat(spd);
            int ra0 = (epCore - linS) / ThemeCoarse.HOP;
            int r1 = Math.min(hf.t, ra0 + (int) (LOCATE_WIN_S * SR / ThemeCoarse.HOP));
            int floor = clip.songFloor(); // SP-333
            if (pf == null || ra0 < 0 || r1 - ra0 < ThemeCoarse.frameCount(floor)) return false;
            ThemeCoarse.Feats hw = FrameSummaries.slice(hf, ra0, r1);
            int nSamp = Math.min((int) (PREFIX_S * SR), clip.thpLength(spd));
            int mSamp = hw.t * ThemeCoarse.HOP + (ThemeCoarse.WIN - ThemeCoarse.HOP);
            ThemeCoarse.Corr co = ThemeCoarse.correlate(pf, hw, -(mSamp - floor), nSamp - floor, floor);
            if (co.s.length == 0) return false;
            int bestIdx = 0;
            for (int i = 1; i < co.s.length; i++) if (co.s[i] > co.s[bestIdx]) bestIdx = i;
            if (co.s[bestIdx] < LOCATE_NCC) return false;
            int bestKf = ThemeCoarse.refineBand(pf, hw, co.kMinF + bestIdx,
                    co.kMinF, co.kMinF + co.s.length - 1);
            return Math.abs(bestKf) <= 50; // hw starts at epCore, so lock lag on hw is 0
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /**
     * Band-energy correlation over the heard remainder of the song for a mid-song lock: the
     * song's first {@code offWins * hop} samples were never heard, so only the audible tail
     * counts. The lag is the lock's own epCore; {@code len} is audible samples from the
     * remainder start. Same signature as the waveform version (review wiring pin).
     */
    private double audibleNcc(float[] thp, int at, int offWins, int len) {
        return audibleNccLen(thp.length, at, offWins, len);
    }

    /** SP-314: audibleNcc by core length (a compact clip has no PCM core; the maths only ever used its length). */
    private double audibleNccLen(int thpN, int at, int offWins, int len) {
        int hop = (int) (OneAheadThemeMatcher.HOP_S * SR);
        int thOff = offWins * hop, pepOff = at + thOff;
        if (thOff < 0) { len += thOff; thOff = 0; pepOff = at; }
        if (pepOff < pepBase) { int d = pepBase - pepOff; len -= d; thOff += d; pepOff = pepBase; }
        if (len <= 0) return 0;
        int m = Math.min(len, Math.min(thpN - thOff, committed - pepOff));
        if (m <= 0) return 0;
        ThemeCoarse.Feats cf = clip.feat(spd);
        ThemeCoarse.Feats hf = headFeats();
        if (cf == null || hf.t <= 0) return Double.NEGATIVE_INFINITY;
        int o = thOff / ThemeCoarse.HOP;
        if (o < 0) o = 0;
        int availRows = m / ThemeCoarse.HOP;
        if (availRows < 200 || o >= cf.t) return Double.NEGATIVE_INFINITY;
        int rows = Math.min(cf.t - o, availRows);
        if (rows < 200) return Double.NEGATIVE_INFINITY;
        return sliceNcc(cf, o, o + rows, hf, lagOf(at));
    }

    /**
     * Interior-median edge reference for one maximal `>= GOOD_ABS` run `[r0..r1]`.
     * When the run is at least 7 windows (22 s+) the reference is the median of the strictly
     * interior windows `w[r0 + 2 .. r1 - 2]`, so a single chorus spike cannot lift the threshold
     * and edge ramps cannot pull it down. Shorter runs fall back to the run peak, as before.
     */
    static double edgeRef(double[] w, int r0, int r1) {
        int len = r1 - r0 + 1;
        if (len < 7) {
            double pk = 0;
            for (int i = r0; i <= r1; i++) if (w[i] > pk) pk = w[i];
            return pk;
        }
        double[] mid = Arrays.copyOfRange(w, r0 + 2, r1 - 1);
        Arrays.sort(mid);
        return mid[mid.length / 2];
    }

    /**
     * Local edge trim for one good sub-run `[lo..hi]`: each edge window must reach
     * LOCAL_EDGE_REL of the median of its 3 nearest interior neighbours, so a far-away
     * noisy majority (dub voiceover/SFX scoring ~0.36) cannot certify a story-contaminated
     * edge window (~0.335 for 6.5 s story + 3.5 s song). 0.85 = 1 - 1.5 s / 10 s sits
     * well inside the 2 s inward trimmed() margin, ignores single spikes, and preserves
     * 0.65-0.74 dub variance. Runs shorter than 4 fall back to the run peak.
     */
    private static final double LOCAL_EDGE_REL = 0.85;

    static boolean earlyLeftSafe(double[] w) {
        if (w == null || w.length == 0 || w[0] < GOOD_ABS) return false;
        int endGood = 0;
        while (endGood + 1 < w.length && w[endGood + 1] >= GOOD_ABS) endGood++;
        if (endGood == 0) return true;
        double ref;
        if (endGood >= 3) {
            ref = Math.max(Math.min(w[1], w[2]), Math.min(Math.max(w[1], w[2]), w[3]));
        } else {
            ref = 0;
            for (int k = 1; k <= endGood; k++) if (w[k] > ref) ref = w[k];
        }
        return w[0] >= LOCAL_EDGE_REL * ref;
    }

    private static int[] trimLocalEdges(double[] w, int lo, int hi) {
        boolean changed = true;
        while (changed && hi - lo + 1 >= 4) {
            changed = false;
            double a = w[lo + 1], b = w[lo + 2], c = w[lo + 3];
            double lRef = Math.max(Math.min(a, b), Math.min(Math.max(a, b), c));
            if (w[lo] < LOCAL_EDGE_REL * lRef) { lo++; changed = true; continue; }
            double x = w[hi - 3], y = w[hi - 2], z = w[hi - 1];
            double rRef = Math.max(Math.min(x, y), Math.min(Math.max(x, y), z));
            if (w[hi] < LOCAL_EDGE_REL * rRef) { hi--; changed = true; }
        }
        if (hi - lo + 1 < 4) {
            while (hi > lo) {
                double pk = 0;
                for (int k = lo; k <= hi; k++) if (w[k] > pk) pk = w[k];
                if (w[lo] < LOCAL_EDGE_REL * pk) { lo++; continue; }
                if (w[hi] < LOCAL_EDGE_REL * pk) { hi--; continue; }
                break;
            }
        }
        return new int[]{lo, hi};
    }

    /**
     * The longest unbroken block of windows at or above max(GOOD_ABS, GOOD_REL * best window), as
     * {startS, endS, windows}. Block edges are the song's own edges when it touches the first or
     * last window, else the window edges one hop (2 s) inward; no block gives {startS, startS, 0}. Also usable on the
     * windows of a full-buffer match (cnt = number of windows the whole song has).
     */
    public static double[] block(double[] w, double startS, double coreStartS, double endS, int cnt) {
        if (w.length == 0) return new double[]{startS, startS, 0};
        boolean any = false;
        for (double v : w) if (v >= GOOD_ABS) { any = true; break; }
        if (!any) return new double[]{startS, startS, 0};
        int lo = 0, hi = -1;
        for (int r0 = 0; r0 < w.length; ) {
            if (w[r0] < GOOD_ABS) { r0++; continue; }
            int r1 = r0;
            while (r1 + 1 < w.length && w[r1 + 1] >= GOOD_ABS) r1++;
            double good = Math.max(GOOD_ABS, GOOD_REL * edgeRef(w, r0, r1));
            for (int i = r0; i <= r1; ) {
                if (w[i] < good) { i++; continue; }
                int j = i;
                while (j + 1 <= r1 && w[j + 1] >= good) j++;
                int[] tl = trimLocalEdges(w, i, j);
                if (tl[1] - tl[0] > hi - lo) { lo = tl[0]; hi = tl[1]; }
                i = j + 1;
            }
            r0 = r1 + 1;
        }
        if (hi < lo) return new double[]{startS, startS, 0};
        int hop = (int) (OneAheadThemeMatcher.HOP_S * SR), win = (int) (OneAheadThemeMatcher.WIN_S * SR);
        // An edge window that is only partly song reaches into the story: a block edge that is not a song
        // edge moves one hop inward, so it ends inside what the windows around it verified.
        return new double[]{lo == 0 ? startS : coreStartS + (lo + 1) * hop / (double) SR,
                hi == cnt - 1 ? endS : coreStartS + (hi * hop + win - hop) / (double) SR, hi - lo + 1};
    }

    /** Fewest good windows (14 s) a trimmed span may hold; fewer is rejected. */
    public static final int MIN_BLOCK_WINS = 3;

    /** Result of {@link #trust}: which case applied and the raw (untrimmed) span to use. */
    public static final class Trust {
        /** "all-good" (whole song), "trimmed" (longest good block) or "rejected". */
        public final String kase;
        public final double startS, endS, minWin;
        public final int blockWins, wins;
        Trust(String kase, double startS, double endS, double minWin, int blockWins, int wins) {
            this.kase = kase; this.startS = startS; this.endS = endS; this.minWin = minWin;
            this.blockWins = blockWins; this.wins = wins;
        }
        public boolean rejected() { return "rejected".equals(kase); }
    }

    /**
     * Trust rule for a full-buffer match that passed the loose gate: the whole-song edges only when
     * every 10 s window of the song is at or above GOOD_ABS and the first and last windows are also at least
     * GOOD_REL of the best one (each song edge is judged on its own window), else the longest unbroken good block
     * ({@link #block}), rejected when it has fewer than MIN_BLOCK_WINS windows. The windows are
     * recomputed from the episode samples the match used (same maths as matchEpx); the lag is
     * re-found within a few samples because the match edges are rounded to ms.
     */
    public static Trust trust(OneAheadThemeMatcher.Match m, float[] epx, double off, float[] core, int leadSamp) {
        // matchEpx already scored these windows at its own lag: use them, no second prep pass.
        if (m.winNcc != null && m.winNcc.length == m.wins && m.wins > 0)
            return rule(m, m.winNcc, m.coreStartS, m.wins);
        double sp = m.speed;
        if (!Sp59Tempo.rescaleOk(sp)) return new Trust("rejected", m.startS, m.startS, 0, 0, 0);
        float[] thp = OneAheadThemeMatcher.prep(OneAheadThemeMatcher.resample(core, sp));
        float[] epp = OneAheadThemeMatcher.prep(epx);
        int win = (int) (OneAheadThemeMatcher.WIN_S * SR), hop = (int) (OneAheadThemeMatcher.HOP_S * SR);
        int cnt = thp.length < win ? 0 : (thp.length - win) / hop + 1;
        double coreStart0 = m.startS + leadSamp / (double) SR / sp;
        int lag0 = (int) Math.round((coreStart0 - off) * SR);
        double[] best = null;
        int bestLag = lag0;
        double bestSum = -1e9;
        for (int d = -6; d <= 6; d++) {
            List<double[]> ws = OneAheadThemeMatcher.winNccs(thp, epp, lag0 + d);
            if (cnt == 0 || ws.size() != cnt) continue;
            double[] v = new double[cnt];
            double sum = 0;
            for (int i = 0; i < cnt; i++) { v[i] = ws.get(i)[1]; sum += v[i]; }
            if (sum > bestSum) { bestSum = sum; best = v; bestLag = lag0 + d; }
        }
        if (best == null) return new Trust("rejected", m.startS, m.startS, 0, 0, 0);
        return rule(m, best, off + bestLag / (double) SR, cnt);
    }

    /** The trust rule on the window NCCs of the match: all good, longest good block, or rejected. */
    private static Trust rule(OneAheadThemeMatcher.Match m, double[] best, double coreStartS, int cnt) {
        return rule(m.startS, m.endS, best, coreStartS, cnt);
    }

    private static Trust rule(double startS, double endS, double[] best, double coreStartS, int cnt) {
        double mn = 9, pk = 0;
        for (double v : best) { mn = Math.min(mn, v); pk = Math.max(pk, v); }
        // The song's own edge needs its edge window to be song (GOOD_REL of the interior-median
        // edge reference, like block()), not only above GOOD_ABS: a first or last window that is
        // mostly story still scores above 0.30. A single interior chorus spike must not lift the
        // threshold and chop a clean intro, so the reference is edgeRef() rather than the peak.
        double good = best.length == 0 ? Math.max(GOOD_ABS, GOOD_REL * pk)
                : Math.max(GOOD_ABS, GOOD_REL * edgeRef(best, 0, best.length - 1));
        if (mn >= GOOD_ABS) {
            if (best.length == 0) return new Trust("all-good", startS, endS, mn, cnt, cnt);
            int i0 = 0, i1 = best.length - 1, hop = (int) (OneAheadThemeMatcher.HOP_S * SR), win = (int) (OneAheadThemeMatcher.WIN_S * SR);
            while (i0 <= i1 && best[i0] < good) i0++;
            while (i1 >= i0 && best[i1] < good) i1--;
            if (i0 <= i1) { int[] tl = trimLocalEdges(best, i0, i1); i0 = tl[0]; i1 = tl[1]; }
            if (i1 - i0 + 1 < MIN_BLOCK_WINS) return new Trust("rejected", startS, startS, mn, Math.max(0, i1 - i0 + 1), cnt);
            boolean sideS = i0 == 0, sideE = i1 == best.length - 1;
            if (sideS && sideE) return new Trust("all-good", startS, endS, mn, cnt, cnt);
            return new Trust("trimmed", sideS ? startS : coreStartS + (i0 + 1) * hop / (double) SR,
                    sideE ? endS : coreStartS + (i1 * hop + win - hop) / (double) SR, mn, i1 - i0 + 1, cnt);
        }
        double[] bk = block(best, startS, coreStartS, endS, cnt);
        if (bk[2] < MIN_BLOCK_WINS) return new Trust("rejected", startS, startS, mn, (int) bk[2], cnt);
        return new Trust("trimmed", bk[0], bk[1], mn, (int) bk[2], cnt);
    }

    private static Trust rulePrefix(double startS, double endS, double[] best, double coreStartS, int cnt) {
        if (best == null || best.length < PREFIX_VERIFY_WINS) return new Trust("rejected", startS, startS, 0, 0, cnt);
        double mn = 9, pk = 0;
        for (double v : best) { mn = Math.min(mn, v); pk = Math.max(pk, v); }
        if (pk < GOOD_ABS) return new Trust("rejected", startS, startS, mn, 0, cnt);
        double good = Math.max(GOOD_ABS, GOOD_REL * pk);
        if (mn >= GOOD_ABS) {
            int i0 = 0, i1 = best.length - 1, hop = (int) (OneAheadThemeMatcher.HOP_S * SR), win = (int) (OneAheadThemeMatcher.WIN_S * SR);
            while (i0 <= i1 && best[i0] < good) i0++;
            while (i1 >= i0 && best[i1] < good) i1--;
            if (i1 - i0 + 1 < MIN_PREFIX_BLOCK_WINS) return new Trust("rejected", startS, startS, mn, Math.max(0, i1 - i0 + 1), cnt);
            boolean sideS = best[0] >= good;
            // Never extrapolate to unverified endS: right edge always moves one hop inward from last verified good window.
            return new Trust("prefix", sideS ? startS : coreStartS + (i0 + 1) * hop / (double) SR,
                    coreStartS + (i1 * hop + win - hop) / (double) SR, mn, i1 - i0 + 1, cnt);
        }
        double[] bk = block(best, startS, coreStartS, endS, Math.max(cnt, best.length) + 1);
        if (bk[2] < MIN_PREFIX_BLOCK_WINS) return new Trust("rejected", startS, startS, mn, (int) bk[2], cnt);
        return new Trust("prefix", bk[0], bk[1], mn, (int) bk[2], cnt);
    }

    /**
     * Trust rule for an early prefix verdict: same window strictness as {@link #trust(Out)}, never
     * extrapolating past already-heard verified windows (zero story cut).
     */
    public static Trust trustPrefix(Out o) {
        if (o == null || !o.prefixVerified || o.total <= 0 || o.wins.length < PREFIX_VERIFY_WINS)
            return new Trust("rejected", 0, 0, 0, 0, o == null ? 0 : o.total);
        if (o.phase == Phase.VERIFIED && o.wins.length == o.total)
            return rule(o.startS, o.endS, o.wins, o.coreStartS, o.total);
        return rulePrefix(o.startS, o.endS, o.wins, o.coreStartS, o.total);
    }

    /**
     * Trust rule for a mid-song remainder: same window strictness as the prefix rule, but the left
     * edge never uses the song's own start (it was never heard) and always moves one hop inward from
     * the first verified good remainder window; the right edge uses the song's own end only when the
     * whole audible remainder was scored and the song end was heard, else it also moves one hop
     * inward. Zero story cut: the span is strictly inside heard verified windows.
     */
    private static Trust ruleMid(double startS, double endS, double[] best, double coreStartS, int cnt, int offWins, boolean full) {
        if (best == null || best.length < MID_VERIFY_WINS) return new Trust("rejected", startS, startS, 0, 0, cnt);
        double mn = 9, pk = 0;
        for (double v : best) { mn = Math.min(mn, v); pk = Math.max(pk, v); }
        if (pk < GOOD_ABS) return new Trust("rejected", startS, startS, mn, 0, cnt);
        double good = Math.max(GOOD_ABS, GOOD_REL * pk);
        int lo = 0, hi = -1;
        for (int i = 0; i < best.length; ) {
            if (best[i] < good) { i++; continue; }
            int j = i;
            while (j + 1 < best.length && best[j + 1] >= good) j++;
            if (j - i > hi - lo) { lo = i; hi = j; }
            i = j + 1;
        }
        if (hi - lo + 1 < MID_MIN_BLOCK_WINS) return new Trust("rejected", startS, startS, mn, Math.max(0, hi - lo + 1), cnt);
        int hop = (int) (OneAheadThemeMatcher.HOP_S * SR), win = (int) (OneAheadThemeMatcher.WIN_S * SR);
        double left = coreStartS + (offWins + lo + 1) * hop / (double) SR;
        boolean touchesEnd = hi == best.length - 1 && offWins + best.length == cnt;
        double right = full && touchesEnd ? endS : coreStartS + ((offWins + hi) * hop + win - hop) / (double) SR;
        if (!(right > left)) return new Trust("rejected", startS, startS, mn, hi - lo + 1, cnt);
        return new Trust("mid", left, right, mn, hi - lo + 1, cnt);
    }

    /**
     * Trust rule for a mid-song remainder verdict: only a LOCATED early remainder or a VERIFIED
     * remainder whose audible windows are all scored can pass; anything else is "rejected".
     */
    public static Trust trustMid(Out o) {
        if (o == null || !o.midVerified || o.total <= 0 || o.wins.length < MID_VERIFY_WINS)
            return new Trust("rejected", 0, 0, 0, 0, o == null ? 0 : o.total);
        if (o.phase == Phase.LOCATED) return ruleMid(o.startS, o.endS, o.wins, o.coreStartS, o.total, o.midOff, false);
        if (o.phase == Phase.VERIFIED && "mid".equals(o.why)) {
            boolean full = o.wins.length == o.total - o.midOff;
            return ruleMid(o.startS, o.endS, o.wins, o.coreStartS, o.total, o.midOff, full);
        }
        return new Trust("rejected", 0, 0, 0, 0, o.total);
    }

    /**
     * The same trust rule on a live result: only a VERIFIED one with every window scored can pass; anything
     * else is "rejected". Whole-song edges only when every window is at or above GOOD_ABS and both edge windows are song (GOOD_REL), else the block.
     */
    public static Trust trust(Out o) {
        if (o == null || o.phase != Phase.VERIFIED || o.total <= 0 || o.wins.length != o.total)
            return new Trust("rejected", 0, 0, 0, 0, o == null ? 0 : o.total);
        return rule(o.startS, o.endS, o.wins, o.coreStartS, o.total);
    }

    private Out out() {
        Out o = new Out();
        o.phase = phase; o.why = why; o.heardS = offS + committed / (double) SR;
        o.locNcc = locNcc; o.speed = onSlow ? Clip.SLOW : OneAheadThemeMatcher.SPEEDS[spd];
        o.clipId = base == null ? null : base.id;
        if (phase != Phase.LOCATED && phase != Phase.VERIFIED) {
            // A loose-gate rejection falls back to SEARCHING: keep its measured values so the log can name them.
            o.done = lastDone; o.total = lastTotal; o.hi = lastHi; o.lagNcc = lagNcc; o.median = median;
            o.startS = lastStartS; o.endS = lastEndS;
            return o;
        }
        int win = (int) (OneAheadThemeMatcher.WIN_S * SR), hop = (int) (OneAheadThemeMatcher.HOP_S * SR);
        int len = clip.thpLength(spd), cnt = (len - win) / hop + 1;
        double sp = OneAheadThemeMatcher.SPEEDS[spd];
        double coreStart = offS + epCore / (double) SR;
        // Frame-quantized edges: the lock sits on the 20 ms grid (see shrinkSpan).
        double[] se = shrinkSpan(coreStart - clip.lead / (double) SR / sp,
                coreStart + len / (double) SR + clip.trail / (double) SR / sp);
        o.startS = se[0];
        o.endS = se[1];
        o.done = nccs.size(); o.total = cnt;
        o.wins = new double[nccs.size()];
        double mn = 9, hi = 0;
        for (int i = 0; i < o.wins.length; i++) { o.wins[i] = nccs.get(i); mn = Math.min(mn, o.wins[i]); if (o.wins[i] > LOOSE_HI_NCC) hi++; }
        o.coreStartS = coreStart;
        o.coreEndS = shrinkSpan(coreStart, coreStart + len / (double) SR)[1]; // SP-326: like endS, without the trail
        o.matchEndS = fineEnd;
        o.prefixVerified = prefixVerified; o.prefixStartS = prefixStartS; o.prefixEndS = prefixEndS; o.prefixWins = prefixWins;
        o.lockConfirmed = !halfOrigin || halfConfirmed || (earlyLocked && earlyHeadSafe && earlyLeftSafe(o.wins));
        o.consist = consistVerified && phase == Phase.VERIFIED;
        o.midVerified = midVerified; o.midStartS = midStartS; o.midEndS = midEndS; o.midWins = midWins; o.midOff = winOff;
        if (phase == Phase.VERIFIED) {
            if ("prefix".equals(why)) {
                o.blockStartS = prefixStartS; o.blockEndS = prefixEndS; o.blockWins = prefixWins;
            } else if ("mid".equals(why)) {
                o.blockStartS = midStartS; o.blockEndS = midEndS; o.blockWins = midWins;
            } else {
                double[] bk = block(o.wins, o.startS, coreStart, o.endS, cnt);
                o.blockStartS = bk[0]; o.blockEndS = bk[1]; o.blockWins = (int) bk[2];
            }
        }
        o.minWin = o.wins.length == 0 ? 0 : mn;
        o.firstWin = o.wins.length == 0 ? 0 : o.wins[0];
        o.lastWin = o.wins.length == 0 ? 0 : o.wins[o.wins.length - 1];
        o.hi = (int) hi; o.lagNcc = lagNcc; o.median = nccs.isEmpty() ? 0 : med(nccs);
        o.locLagS = locLagS; o.locConf = locConf; o.locMs = locMs;
        return o;
    }
}

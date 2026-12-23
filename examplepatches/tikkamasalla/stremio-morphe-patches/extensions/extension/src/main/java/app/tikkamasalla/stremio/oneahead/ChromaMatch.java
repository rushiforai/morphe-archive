package app.tikkamasalla.stremio.oneahead;

/**
 * Sliding comparison for Chromaprint code arrays A and B (any PCM length, 15 s
 * clip to 600 s head). For every offset: the count of points with at most N
 * differing bits (popcount via {@link Integer#bitCount}), the offset histogram,
 * the mean differing bits over the overlap, the longest run at most N bits, and
 * the margin to the second-best offset at least 5 s away. Pure functions, no I/O.
 */
public final class ChromaMatch {
    /** Nominal seconds per code (hop 1365 at 11025 Hz). */
    public static final double SECONDS_PER_CODE = ChromaPrint.SECONDS_PER_CODE;
    /** Codes spanned by 5 s, the required separation of the runner-up. */
    public static final int MARGIN_SEP_CODES = (int) Math.round(5.0 / SECONDS_PER_CODE);

    private ChromaMatch() {}

    /** Codes spanned by the given seconds, at least 1. */
    public static int secondsToCodes(double seconds) {
        return Math.max(1, (int) Math.round(seconds / SECONDS_PER_CODE));
    }

    /** One comparison: best offset by count, its stats, the runner-up margin. */
    public static final class Result {
        /** Best offset in codes (B index minus A index; + means B lags A). */
        public final int bestOffset;
        public final int bestCount;
        public final double bestMean;
        public final int bestOverlap;
        /** Longest run of points at most N bits at the best offset (overlap-relative). */
        public final int longestStart;
        public final int longestLen;
        /** Best offset at least 5 s from {@link #bestOffset}, and the vote margin. */
        public final int secondOffset;
        public final int secondCount;
        public final int margin;
        /** Histogram over offsets [{@link #minOffset} .. maxOffset]; counts[i] at minOffset + i. */
        public final int minOffset;
        public final int[] counts;

        Result(int bestOffset, int bestCount, double bestMean, int bestOverlap,
                int longestStart, int longestLen, int secondOffset, int secondCount,
                int minOffset, int[] counts) {
            this.bestOffset = bestOffset;
            this.bestCount = bestCount;
            this.bestMean = bestMean;
            this.bestOverlap = bestOverlap;
            this.longestStart = longestStart;
            this.longestLen = longestLen;
            this.secondOffset = secondOffset;
            this.secondCount = secondCount;
            this.margin = bestCount - secondCount;
            this.minOffset = minOffset;
            this.counts = counts;
        }

        /** Count at an offset (0 outside the range). */
        public int countAt(int offset) {
            int i = offset - minOffset;
            return i < 0 || i >= counts.length ? 0 : counts[i];
        }
    }

    /**
     * Full sliding comparison at threshold {@code maxBits} (e.g. 6, the skipper point
     * threshold). Ties keep the smallest offset (insertion order), like the diag scripts.
     */
    public static Result compare(int[] a, int[] b, int maxBits) {
        if (a == null) a = new int[0];
        if (b == null) b = new int[0];
        int na = a.length, nb = b.length;
        if (na == 0 || nb == 0) {
            return new Result(0, 0, 32.0, 0, 0, 0, 0, 0, 0, new int[0]);
        }
        int minK = -(na - 1), maxK = nb - 1;
        int[] counts = new int[maxK - minK + 1];
        int bestK = minK, bestC = -1;
        for (int k = minK; k <= maxK; k++) {
            // sp77k: one pass per lag (the count). The mean used to cost a second
            // full pass over every lag, though only the winner's was ever read.
            int c = countAt(a, b, k, maxBits);
            counts[k - minK] = c;
            if (c > bestC) {
                bestC = c;
                bestK = k;
            }
        }
        logOnce();
        double bestMean = meanAt(a, b, bestK);
        int bestN = overlap(a.length, b.length, bestK);
        int[] lr = longestRunAt(a, b, bestK, maxBits);
        int secondK = bestK, secondC = 0;
        boolean found = false;
        for (int k = minK; k <= maxK; k++) {
            if (Math.abs(k - bestK) < MARGIN_SEP_CODES) continue;
            if (!found || counts[k - minK] > secondC) {
                secondC = counts[k - minK];
                secondK = k;
                found = true;
            }
        }
        if (!found) {
            secondK = bestK;
            secondC = 0;
        }
        return new Result(bestK, bestC, bestMean, bestN, lr[0], lr[1],
                secondK, secondC, minK, counts);
    }

    /** One sp77k line per JVM, proving the single-pass path ran. */
    private static boolean logged77;

    private static void logOnce() {
        if (!logged77) {
            logged77 = true;
            System.out.println("sp77k chromamatch single-pass compare");
        }
    }

    static int overlap(int na, int nb, int k) {
        int a0 = Math.max(0, -k), b0 = Math.max(0, k);
        return Math.min(na - a0, nb - b0);
    }

    /** Count of overlap points with at most {@code maxBits} differing bits. */
    public static int countAt(int[] a, int[] b, int offset, int maxBits) {
        int a0 = Math.max(0, -offset), b0 = Math.max(0, offset);
        int n = Math.min(a.length - a0, b.length - b0);
        int c = 0;
        for (int i = 0; i < n; i++) {
            if (Integer.bitCount(a[a0 + i] ^ b[b0 + i]) <= maxBits) c++;
        }
        return c;
    }

    /** Mean differing bits over the overlap (32.0 when empty). */
    public static double meanAt(int[] a, int[] b, int offset) {
        int a0 = Math.max(0, -offset), b0 = Math.max(0, offset);
        int n = Math.min(a.length - a0, b.length - b0);
        if (n <= 0) return 32.0;
        long sum = 0;
        for (int i = 0; i < n; i++) sum += Integer.bitCount(a[a0 + i] ^ b[b0 + i]);
        return sum / (double) n;
    }

    /**
     * Longest run of points at most {@code maxBits} at the offset, as
     * {overlap-relative start, length in codes} ({0, 0} when none).
     */
    public static int[] longestRunAt(int[] a, int[] b, int offset, int maxBits) {        int a0 = Math.max(0, -offset), b0 = Math.max(0, offset);
        int n = Math.min(a.length - a0, b.length - b0);
        int best = 0, bestStart = 0, cur = 0, curStart = 0;
        for (int i = 0; i < n; i++) {
            if (Integer.bitCount(a[a0 + i] ^ b[b0 + i]) <= maxBits) {
                if (cur == 0) curStart = i;
                cur++;
                if (cur > best) {
                    best = cur;
                    bestStart = curStart;
                }
            } else {
                cur = 0;
            }
        }
        return new int[]{bestStart, best};
    }

    /**
     * Per-frame distances of the clip against the episode head at the given
     * lag: result[i] = differing bits of clip[i] vs epHead[lagFrames + i],
     * length == clip.length. Returns empty when the lag is out of range
     * (0 &lt;= lagFrames &lt;= epHead.length - clip.length) or the clip does
     * not fit; never throws.
     */
    public static int[] frameDistances(int[] clip, int[] epHead, int lagFrames) {
        if (clip == null || epHead == null || clip.length == 0) return new int[0];
        if (lagFrames < 0 || lagFrames > epHead.length - clip.length) return new int[0];
        int[] d = new int[clip.length];
        for (int i = 0; i < clip.length; i++) {
            d[i] = Integer.bitCount(clip[i] ^ epHead[lagFrames + i]);
        }
        return d;
    }

    private static boolean silAt(boolean[] sil, int i) {
        return sil != null && i >= 0 && i < sil.length && sil[i];
    }

    /**
     * Candidate lags of the clip inside the episode head (SP-75 slide-in).
     * Only lags where the clip fits fully are considered
     * (0 &lt;= lag &lt;= epHead.length - clip.length). Each lag scores by its
     * best windowed subspan of {@code windowFrames} consecutive codes (or the
     * whole clip when shorter): the mean differing bits over the non-silent
     * pairs of the window (positions where the clip or the head is silent are
     * skipped; a window with no audible pair scores +inf). Lags are ranked by
     * score (ties: smaller lag first) and greedily taken best-first with
     * non-maximum suppression of {@code minGapFrames} codes, up to {@code k}
     * lags, returned best-first. Null silence arrays mean "nothing silent";
     * short ones are false past their end. Empty when nothing fits or no lag
     * has an audible window; never throws.
     */
    public static int[] candidateLags(int[] clip, boolean[] clipSil, int[] epHead,
            boolean[] epSil, int k, int minGapFrames, int windowFrames) {
        if (clip == null || epHead == null || k <= 0) return new int[0];
        int n = clip.length, m = epHead.length;
        if (n == 0 || m < n) return new int[0];
        int w = windowFrames <= 0 ? n : Math.min(windowFrames, n);
        int nLags = m - n + 1;
        long[] prefSum = new long[n + 1];
        int[] prefCnt = new int[n + 1];
        double[] score = new double[nLags];
        for (int lag = 0; lag < nLags; lag++) {
            for (int i = 0; i < n; i++) {
                boolean sil = silAt(clipSil, i) || silAt(epSil, lag + i);
                prefSum[i + 1] = prefSum[i] + (sil ? 0 : Integer.bitCount(clip[i] ^ epHead[lag + i]));
                prefCnt[i + 1] = prefCnt[i] + (sil ? 0 : 1);
            }
            double best = Double.POSITIVE_INFINITY;
            for (int s = 0; s + w <= n; s++) {
                int cnt = prefCnt[s + w] - prefCnt[s];
                if (cnt == 0) continue;
                double mean = (prefSum[s + w] - prefSum[s]) / (double) cnt;
                if (mean < best) best = mean;
            }
            score[lag] = best;
        }
        Integer[] order = new Integer[nLags];
        for (int i = 0; i < nLags; i++) order[i] = i;
        java.util.Arrays.sort(order, new java.util.Comparator<Integer>() {
            public int compare(Integer x, Integer y) {
                int c = Double.compare(score[x], score[y]);
                return c != 0 ? c : x - y;
            }
        });
        int[] out = new int[Math.min(k, nLags)];
        int nOut = 0;
        for (int i = 0; i < nLags && nOut < out.length; i++) {
            int lag = order[i];
            if (Double.isInfinite(score[lag])) break;
            boolean near = false;
            for (int j = 0; j < nOut; j++) {
                if (Math.abs(out[j] - lag) < minGapFrames) {
                    near = true;
                    break;
                }
            }
            if (!near) out[nOut++] = lag;
        }
        return java.util.Arrays.copyOf(out, nOut);
    }
}

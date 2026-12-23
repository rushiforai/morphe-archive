package app.tikkamasalla.stremio.creditstext;

import app.tikkamasalla.stremio.oneahead.OneAheadPlanner;

import java.util.Arrays;
import java.util.Locale;

/**
 * SP-311: Zero-decode container bitstream profiler.
 * Computes GOP-level bitrate and keyframe spacing directly from MKV Cues / MP4 stss+stco offsets
 * (zero pixel decoding, codec-agnostic across H.264/HEVC/VP9/AV1) to detect:
 *  (1) End-credits bitrate cliffs (sustained <=42% bitrate plateau in the episode tail, including
 *      behind a post-credits stinger up to 120 s) so CreditsTextScan can speculatively skip
 *      quiet post-credits tails with zero-regret fallback;
 *  (2) Rapid-cut keyframe cadence in the first 210 s (compressed-domain recap edit density).
 */
public final class BitstreamProfile {
    static final int MIN_GOPS = 20;
    static final double MIN_DUR_SEC = 120.0;
    static final double CLIFF_RATIO_MAX = 0.42;
    static final double CLIFF_MIN_SPAN_SEC = 15.0;
    static final int CLIFF_MIN_GOPS = 3;
    static final double STINGER_TAIL_MAX_SEC = 120.0;
    static final double HEAD_RECAP_WINDOW_SEC = 210.0;
    static final double FAST_KF_RATIO = 0.55;
    static final double FAST_KF_MAX_SEC = 2.0;

    private BitstreamProfile() {}

    public static final class Profile {
        public final double bodyMbps;
        public final double tailMbps;
        public final double dropRatio;
        public final double cliffSec;
        public final double cliffEndSec;
        public final double bodyMedKfGap;
        public final int headFastKfCount;

        Profile(double bodyMbps, double tailMbps, double dropRatio, double cliffSec, double cliffEndSec,
                double bodyMedKfGap, int headFastKfCount) {
            this.bodyMbps = bodyMbps;
            this.tailMbps = tailMbps;
            this.dropRatio = dropRatio;
            this.cliffSec = cliffSec;
            this.cliffEndSec = cliffEndSec;
            this.bodyMedKfGap = bodyMedKfGap;
            this.headFastKfCount = headFastKfCount;
        }
    }

    private static double median(double[] arr, int n) {
        if (n <= 0) return Double.NaN;
        double[] cp = Arrays.copyOf(arr, n);
        Arrays.sort(cp);
        return (n & 1) == 1 ? cp[n >>> 1] : 0.5 * (cp[(n >>> 1) - 1] + cp[n >>> 1]);
    }

    public static Profile analyze(long[][] indexWithOffsets, double durationSec) {
        if (indexWithOffsets == null || indexWithOffsets.length < 2
                || indexWithOffsets[0] == null || indexWithOffsets[1] == null) return null;
        long[] ptsUs = indexWithOffsets[0];
        long[] offs = indexWithOffsets[1];
        int m = Math.min(ptsUs.length, offs.length);
        if (m < MIN_GOPS + 1) return null;

        double dur = durationSec > 0 ? durationSec : (ptsUs[m - 1] / 1e6);
        if (!Double.isFinite(dur) || dur < MIN_DUR_SEC) return null;

        double[] t0 = new double[m - 1];
        double[] t1 = new double[m - 1];
        double[] dt = new double[m - 1];
        double[] bps = new double[m - 1];
        int g = 0;
        for (int i = 0; i + 1 < m; i++) {
            double s0 = ptsUs[i] / 1e6;
            double s1 = ptsUs[i + 1] / 1e6;
            double d = s1 - s0;
            long db = offs[i + 1] - offs[i];
            if (d < 0.25 || d > 30.0 || db <= 0L) continue;
            t0[g] = s0;
            t1[g] = s1;
            dt[g] = d;
            bps[g] = (db * 8.0) / d;
            g++;
        }
        if (g < MIN_GOPS) return null;

        double bodyLo = dur * 0.20, bodyHi = dur * 0.80;
        double[] bodyRates = new double[g];
        double[] bodyGaps = new double[g];
        int bn = 0;
        for (int i = 0; i < g; i++) {
            if (t0[i] >= bodyLo && t1[i] <= bodyHi) {
                bodyRates[bn] = bps[i];
                bodyGaps[bn] = dt[i];
                bn++;
            }
        }
        if (bn < 10) return null;
        double bodyBps = median(bodyRates, bn);
        double bodyGap = median(bodyGaps, bn);
        if (!(bodyBps > 0) || !Double.isFinite(bodyBps)) return null;

        int headFastKf = 0;
        double fastCeil = Math.min(FAST_KF_MAX_SEC, bodyGap * FAST_KF_RATIO);
        for (int i = 0; i < g && t0[i] < HEAD_RECAP_WINDOW_SEC; i++) {
            if (dt[i] <= fastCeil) headFastKf++;
        }

        // Tail end-credits bitrate cliff: scan backwards across tail window for sustained <=42% plateau
        double tailWindowStart = Math.max(dur * 0.70, dur - OneAheadPlanner.tailSec(dur));
        double cliffThr = bodyBps * CLIFF_RATIO_MAX;
        double cliffSec = Double.NaN;
        double cliffEndSec = Double.NaN;
        double tailBps = Double.NaN;

        // Walk backwards, allowing up to STINGER_TAIL_MAX_SEC at very EOF before the low-bitrate roll
        int bestStartIdx = -1, bestEndIdx = -1;
        int i = g - 1;
        while (i >= 0 && t1[i] >= tailWindowStart) {
            if (bps[i] > cliffThr) {
                if (dur - t0[i] > STINGER_TAIL_MAX_SEC && bestStartIdx < 0) break;
                i--;
                continue;
            }
            int runEnd = i;
            int runStart = i;
            int lowCount = 1;
            int spikeBudget = 1;
            int j = i - 1;
            while (j >= 0 && t0[j] >= tailWindowStart) {
                if (bps[j] <= cliffThr) {
                    runStart = j;
                    lowCount++;
                    j--;
                } else if (spikeBudget > 0 && j - 1 >= 0 && bps[j - 1] <= cliffThr) {
                    spikeBudget--;
                    j--;
                } else {
                    break;
                }
            }
            double span = t1[runEnd] - t0[runStart];
            if (lowCount >= CLIFF_MIN_GOPS && span >= CLIFF_MIN_SPAN_SEC) {
                bestStartIdx = runStart;
                bestEndIdx = runEnd;
                break;
            }
            i = j;
        }

        if (bestStartIdx >= 0) {
            cliffSec = t0[bestStartIdx];
            cliffEndSec = t1[bestEndIdx];
            double[] runRates = new double[bestEndIdx - bestStartIdx + 1];
            int rn = 0;
            for (int k = bestStartIdx; k <= bestEndIdx; k++) runRates[rn++] = bps[k];
            tailBps = median(runRates, rn);
        }

        double bodyMbps = bodyBps / 1_000_000.0;
        double tailMbps = Double.isFinite(tailBps) ? tailBps / 1_000_000.0 : Double.NaN;
        double ratio = Double.isFinite(tailBps) ? tailBps / bodyBps : Double.NaN;
        return new Profile(bodyMbps, tailMbps, ratio, cliffSec, cliffEndSec, bodyGap, headFastKf);
    }

    public static String logLine(Profile p) {
        if (p == null) return "sp311 bitstream-profile none";
        return String.format(Locale.US,
                "sp311 bitstream-profile bodyMbps=%.2f tailMbps=%s drop=%s cliff_s=%s cliffEnd_s=%s kfGap=%.2f headFastKf=%d",
                p.bodyMbps,
                Double.isFinite(p.tailMbps) ? String.format(Locale.US, "%.2f", p.tailMbps) : "none",
                Double.isFinite(p.dropRatio) ? String.format(Locale.US, "%.2f", p.dropRatio) : "none",
                Double.isFinite(p.cliffSec) ? String.format(Locale.US, "%.1f", p.cliffSec) : "none",
                Double.isFinite(p.cliffEndSec) ? String.format(Locale.US, "%.1f", p.cliffEndSec) : "none",
                p.bodyMedKfGap, p.headFastKfCount);
    }
}

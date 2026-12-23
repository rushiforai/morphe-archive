package app.tikkamasalla.stremio.oneahead;

import java.util.List;

/**
 * SP-76s: a neighbour compare that found nothing is retried once with the neighbour
 * resampled at the PAL/NTSC speed ratio (Doctor Who: playing file 2693.0 s, same-episode
 * copies 2808 s, ratio 25/23.976 = 1.04271; neighbours from the slow family; sp42
 * none-found on every neighbour at tempo +0.0%).
 *
 * The normal compare always runs first and is never replaced: the retry only runs after
 * it found nothing, reuses the already-decoded audio (no new reads), and goes through
 * the same Detector rules, bars and publish gate. The target is never resampled, so a
 * retry span is already on the playing file's own clock (edges need no mapping back).
 * Simulation (Sp76SpeedSimMeasure, 114 stored episodes): slow neighbours 36 -> 0
 * published; one retry at the known ratio -> the same 36 back, edges moved 0.00 s;
 * a retry at the wrong speed on normal neighbours -> 0 published (no false result).
 */
public final class Sp76SpeedRetry {
    /** A slow-family neighbour runs longer than the playing file by this (25/23.976). */
    public static final double R_SLOW = 25.0 / 23.976;
    /** A fast-family neighbour runs shorter than the playing file by this (23.976/25). */
    public static final double R_FAST = 23.976 / 25.0;
    /** SP-214: 25 fps against 24.000 fps (0.10% off 25/23.976: waveform NCC collapses if not tried). */
    public static final double R_SLOW_24 = 25.0 / 24.0;
    /** SP-214: 24.000 fps against 25 fps. */
    public static final double R_FAST_24 = 24.0 / 25.0;
    /** SP-195: 24.000 fps against 23.976 fps (0.10% speed gap). */
    public static final double R_24_NTSC = 24.0 / 23.976;
    /** SP-195: 23.976 fps against 24.000 fps. */
    public static final double R_NTSC_24 = 23.976 / 24.0;
    /** Cache slot count for {@link #ratioSlot(double)}. */
    static final int RATIO_SLOTS = 6;
    /** A same-episode length ratio within this of either speed ratio counts as evidence. */
    public static final double TOL = 0.003;

    private Sp76SpeedRetry() {}

    /**
     * The speed ratio otherDur points at, or 0: R_SLOW when the other copy runs longer
     * (slow family), R_FAST when it runs shorter, else 0 (no evidence). Pure.
     */
    public static double matchRatio(double targetDur, double otherDur) {
        if (!(targetDur > 0) || !(otherDur > 0)
                || !Double.isFinite(targetDur) || !Double.isFinite(otherDur)) return 0;
        double r = otherDur / targetDur;
        if (Math.abs(r / R_SLOW - 1.0) <= TOL) return R_SLOW;
        if (Math.abs(r / R_FAST - 1.0) <= TOL) return R_FAST;
        return 0;
    }

    /**
     * Retry direction when the compared head ht is a stand-in copy (a different file from the target)
     * that runs at the opposite speed to the playing target: the evidence is relative to the target,
     * the compare is relative to the stand-in, so the direction is inverted. A same-clock stand-in,
     * the target itself, an unknown duration or no evidence keep the evidence unchanged. Pure.
     */
    static double standInRatio(double evidence, OneAheadPlanner.FileRef target, EpisodeFeatures ht) {
        if (evidence == 0 || target == null || ht == null || ht.fileSize == target.fileSize) return evidence;
        double s = matchRatio(target.durationSec, ht.duration);
        return s == R_SLOW ? R_FAST : s == R_FAST ? R_SLOW : evidence;
    }

    /**
     * First same-episode duration pointing at a speed ratio, or 0. Pure.
     * Null/empty durs (unknown container durations) never count as evidence.
     */
    public static double evidenceRatio(double targetDur, List<Double> sameEpDurs) {
        if (sameEpDurs == null) return 0;
        for (Double d : sameEpDurs) {
            if (d == null) continue;
            double r = matchRatio(targetDur, d.doubleValue());
            if (r != 0) return r;
        }
        return 0;
    }

    /**
     * The neighbour's already-decoded head resampled by sampleScale (new length
     * round(n*sampleScale); 4-tap Catmull-Rom cubic interpolation, pre-AGC env/cenv
     * resampled and re-quantized directly without re-running Track.prep FFTs/AGC):
     * to undo a slow family of ratio R_SLOW pass 1/R_SLOW. The Detector reports spans
     * on the untouched target's clock, so no edge mapping is needed. SP-59c owner guard:
     * a factor outside +-6% is refused (the input view is returned unscaled).
     */
    static EpisodeFeatures resampledRef(EpisodeFeatures r, double sampleScale) {
        if (r == null || r.head == null) return r;
        if (!Sp59Tempo.rescaleOk(sampleScale)) return r;
        if (sampleScale == 1.0) return r;
        Track h = r.head;
        int n = h.n;
        int m = Math.max(1, (int) Math.round(n * sampleScale));
        float[] out = new float[m];
        for (int j = 0; j < m; j++) {
            double pos = j / sampleScale;
            int i = (int) Math.floor(pos);
            float f = (float) (pos - i);
            float y0 = h.sampleAt(Math.min(Math.max(i - 1, 0), n - 1));
            float y1 = h.sampleAt(Math.min(Math.max(i, 0), n - 1));
            float y2 = h.sampleAt(Math.min(Math.max(i + 1, 0), n - 1));
            float y3 = h.sampleAt(Math.min(Math.max(i + 2, 0), n - 1));
            float a0 = -0.5f * y0 + 1.5f * y1 - 1.5f * y2 + 0.5f * y3;
            float a1 = y0 - 2.5f * y1 + 2.0f * y2 - 0.5f * y3;
            float a2 = -0.5f * y0 + 0.5f * y2;
            out[j] = ((a0 * f + a1) * f + a2) * f + y1;
        }
        int envN = (int) Math.ceil(m / (double) Track.ENV_SAMPLES);
        byte[] env = resampleLevel(h.env, envN, sampleScale);
        Track rh = Track.quantize(h.offset * sampleScale, out, env, h.bits());
        if (h.cenv != null && h.cenv.length > 0) {
            rh = rh.withCenv(resampleLevel(h.cenv, envN, sampleScale));
        }
        double dur = r.duration > 0 ? r.duration * sampleScale : r.duration;
        double end = r.audioEnd > 0 ? r.audioEnd * sampleScale : r.audioEnd;
        return new EpisodeFeatures(r.id, r.fileSize, r.headHash, r.language, dur, end,
                r.finale, rh, null, r.langRule, r.eof);
    }

    private static byte[] resampleLevel(byte[] src, int envN, double sampleScale) {
        byte[] dst = new byte[envN];
        if (src == null || src.length == 0) return dst;
        int last = src.length - 1;
        for (int j = 0; j < envN; j++) {
            int o = (int) Math.min(last, Math.max(0, Math.round(j / sampleScale)));
            dst[j] = src[o];
        }
        return dst;
    }

    /**
     * SP-214 / SP-195: ordered retry ratios for the given evidence ratio (0 = blind all-failed).
     * Evidence tries its 25/23.976 ratio first and its 25/24 partner only if the first finds nothing;
     * blind tries both PAL/NTSC directions, both 25/24 directions, and both 24/23.976 directions. Pure.
     */
    public static double[] directionsFor(double evidenceRatio) {
        if (evidenceRatio == R_SLOW) return new double[]{R_SLOW, R_SLOW_24};
        if (evidenceRatio == R_FAST) return new double[]{R_FAST, R_FAST_24};
        if (evidenceRatio == R_SLOW_24) return new double[]{R_SLOW_24, R_SLOW};
        if (evidenceRatio == R_FAST_24) return new double[]{R_FAST_24, R_FAST};
        if (evidenceRatio == R_24_NTSC) return new double[]{R_24_NTSC, R_NTSC_24};
        if (evidenceRatio == R_NTSC_24) return new double[]{R_NTSC_24, R_24_NTSC};
        return new double[]{R_SLOW, R_FAST, R_SLOW_24, R_FAST_24, R_24_NTSC, R_NTSC_24};
    }

    /** Cache slot in {@code [0, RATIO_SLOTS)} for a standard speed ratio, or -1 if unknown. Pure. */
    static int ratioSlot(double dir) {
        if (dir == R_SLOW) return 0;
        if (dir == R_FAST) return 1;
        if (dir == R_SLOW_24) return 2;
        if (dir == R_FAST_24) return 3;
        if (dir == R_24_NTSC) return 4;
        if (dir == R_NTSC_24) return 5;
        return -1;
    }

    /**
     * SP-214: true for the four secondary ratios (25/24, 24/25, 24/23.976, 23.976/24) which in blind
     * mode skip the heavy landmark hash tier (waveform+loose already catch exact speed resamples) and
     * are evicted immediately when they find nothing. Pure.
     */
    public static boolean isSecondaryBlind(double dir) {
        return dir == R_SLOW_24 || dir == R_FAST_24 || dir == R_24_NTSC || dir == R_NTSC_24;
    }

    /** One line per retried compare (no URL or show name beyond the episode id the brief orders). */
    static String logLine(String epId, double ratio, String gate, Detector.Segment found, long ms) {
        String span = found == null ? "none"
                : String.format(java.util.Locale.US, "%.1f-%.1f", found.start, found.end);
        return String.format(java.util.Locale.US, "sp76 speed-retry ep=%s ratio=%.5f gate=%s found=%s ms=%d",
                epId == null ? "-" : epId, ratio, gate, span, ms);
    }
}

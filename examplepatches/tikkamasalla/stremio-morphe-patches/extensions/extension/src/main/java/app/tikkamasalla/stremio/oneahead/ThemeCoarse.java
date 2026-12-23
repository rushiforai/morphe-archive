package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.ChipDsp;

/** SP-23 coarse matcher: phase-free 64 ms-window / 20 ms-hop log band-energy features
 * (12 mel-like bands 80-1500 Hz, mean-centered, ~160x fewer points) replace sample-level
 * whole-head FFT correlation. FFT multi-band correlation (summed cross-spectra, one inverse
 * FFT) with per-lag normalisation; exact per-speed features (pinned f4-2); band refine;
 * downstream gates untouched; start up, end down. */
final class ThemeCoarse {
    static final int WIN = 512, HOP = 160, B = 12;
    static final double F0 = 80.0, F1 = 1500.0, LOG_EPS = 1e-3;
    static final int TOP_K = 5, SEP_F = 2 * 8000 / HOP, EXCL_F = 4 * 8000 / HOP;
    static final int MIN_OV_F = 20 * 8000 / HOP;
    /** NEW coarse gate (calibrated in REPORT.md; old waveform thresholds NOT reused here). */
    static final double ABS_MIN = 0.20, Z_BEST = 6.0, Z_RUN = 4.0;
    private ThemeCoarse() {}
    /** Frame features: T x B log band energies (per-band mean-centered) + envelope. */
    static final class Feats {
        final float[] d; // [t*B+b]
        final float[] env; // [t] per-frame loudness (mean log energy before centering)
        final double[] cum, cumEnv; // [t+1] cumulative sum-of-squares
        final int t;
        Feats(float[] d, float[] env, double[] cum, double[] cumEnv, int t) {
            this.d = d; this.env = env; this.cum = cum; this.cumEnv = cumEnv; this.t = t;
        }
    }
    private static volatile float[][] bandW;
    static float[][] weights() {
        float[][] w = bandW;
        if (w != null) return w;
        synchronized (ThemeCoarse.class) {
            if (bandW != null) return bandW;
            int bins = WIN / 2 + 1;
            w = new float[B][bins];
            double hz = OneAheadThemeMatcher.SR / (double) WIN;
            double r = Math.pow(F1 / F0, 1.0 / (2 * B));
            double[] e = new double[2 * B + 1];
            for (int i = 0; i < e.length; i++) e[i] = F0 * Math.pow(r, i);
            for (int b = 0; b < B; b++)
                for (int k = 0; k < bins; k++) {
                    double f = k * hz;
                    if (f > e[b] && f < e[b + 2])
                        w[b][k] = (float) (f < e[b + 1] ? (f - e[b]) / (e[b + 1] - e[b])
                                : (e[b + 2] - f) / (e[b + 2] - e[b + 1]));
                }
            bandW = w;
            return w;
        }
    }
    /** Frame features of prepared audio. Never throws. */
    static Feats feats(float[] x) {
        try {
            if (x == null || x.length == 0)
                return new Feats(new float[0], new float[0], new double[1], new double[1], 0);
            int n = x.length, t = n < WIN ? 1 : 1 + (n - WIN) / HOP;
            float[][] w = weights();
            int bins = WIN / 2 + 1;
            float[] d = new float[t * B], loud = new float[t], z = new float[WIN], win = new float[WIN];
            for (int j = 0; j < WIN; j++) win[j] = (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * j / (WIN - 1)));
            for (int f = 0; f < t; f++) {
                int s0 = f * HOP;
                for (int j = 0; j < WIN; j++) { int ix = s0 + j; z[j] = (ix < n ? x[ix] : 0f) * win[j]; }
                Track.planFor(WIN).forward(z);
                double p0 = (double) z[0] * z[0], pn = (double) z[1] * z[1];
                for (int b = 0; b < B; b++) {
                    double e = w[b][0] * p0 + w[b][bins - 1] * pn;
                    for (int k = 1; k < bins - 1; k++) {
                        float wb = w[b][k];
                        if (wb != 0) e += wb * ((double) z[2 * k] * z[2 * k] + (double) z[2 * k + 1] * z[2 * k + 1]);
                    }
                    d[f * B + b] = (float) Math.log(e + LOG_EPS);
                }
            }
            for (int f = 0; f < t; f++) { // per-frame spectral shape (E): remove frame mean across bands
                double m = 0;
                for (int b = 0; b < B; b++) m += d[f * B + b];
                m /= B;
                loud[f] = (float) m; // loudness envelope before centering (never the ~0 centred sum)
                for (int b = 0; b < B; b++) d[f * B + b] -= (float) m;
            }
            for (int b = 0; b < B; b++) { // temporal mean-centering: non-matches fall near 0
                double m = 0;
                for (int f = 0; f < t; f++) m += d[f * B + b];
                m /= Math.max(t, 1);
                for (int f = 0; f < t; f++) d[f * B + b] -= (float) m;
            }
            return finish(d, loud, t);
        } catch (RuntimeException bad) {
            return new Feats(new float[0], new float[0], new double[1], new double[1], 0);
        }
    }
    static Feats finish(float[] d, float[] env, int t) {
        float[] e = env != null && env.length >= t ? env : new float[t];
        double[] cum = new double[t + 1], cumEnv = new double[t + 1];
        for (int i = 0; i < t; i++) {
            double se = e[i], e2 = 0;
            for (int b = 0; b < B; b++) { float v = d[i * B + b]; e2 += (double) v * v; }
            cum[i + 1] = cum[i] + e2;
            cumEnv[i + 1] = cumEnv[i] + se * se;
        }
        return new Feats(d, e, cum, cumEnv, t);
    }
    /** Frame count of nSamp raw samples at this hop (same convention as feats). */
    static int frameCount(int nSamp) {
        return nSamp <= 0 ? 0 : (nSamp < WIN ? 1 : 1 + (nSamp - WIN) / HOP);
    }
    /** Linear band energies of raw 8 kHz audio, same Hann/weights/windows as feats (no prep FFT). */
    static float[] frameEnergies(float[] x) {
        int n = x == null ? 0 : x.length, t = frameCount(n);
        float[] e = new float[t * B];
        if (t == 0) return e;
        appendEnergies(x, e, 0, t);
        return e;
    }
    /** Appends linear band-energy rows [fromT, toT) of raw x into e (same math as frameEnergies). */
    static void appendEnergies(float[] x, float[] e, int fromT, int toT) {
        int n = x.length, bins = WIN / 2 + 1;
        float[][] w = weights();
        float[] z = new float[WIN], win = new float[WIN];
        for (int j = 0; j < WIN; j++) win[j] = (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * j / (WIN - 1)));
        for (int f = fromT; f < toT; f++) {
            int s0 = f * HOP;
            for (int j = 0; j < WIN; j++) { int ix = s0 + j; z[j] = (ix < n ? x[ix] : 0f) * win[j]; }
            Track.planFor(WIN).forward(z);
            double p0 = (double) z[0] * z[0], pn = (double) z[1] * z[1];
            for (int b = 0; b < B; b++) {
                double v = w[b][0] * p0 + w[b][bins - 1] * pn;
                for (int k = 1; k < bins - 1; k++) {
                    float wb = w[b][k];
                    if (wb != 0) v += wb * ((double) z[2 * k] * z[2 * k] + (double) z[2 * k + 1] * z[2 * k + 1]);
                }
                e[f * B + b] = (float) v;
            }
        }
    }
    /**
     * Extends kept linear-energy rows [0, oldT) of the first oldSamp samples with rows for the
     * grown raw buffer x (same samples: caller guarantees the prefix via extendEpx's guard).
     * Fully-covered frames are kept verbatim; only new/partial frames take FFTs.
     * Delegates to the shared FrameSummaries core (single math owner, no second pipeline).
     */
    static float[] growEnergies(float[] x, float[] old, int oldT, int oldSamp) {
        return FrameSummaries.grow(x, old, oldT, oldSamp);
    }
    /**
     * Gain control + log + centering over linear band energies (E: log, per-frame
     * mean removal for spectral shape, per-band temporal centering). No whole-head
     * FFT; division-free so prep/raw inputs agree after per-frame normalisation.
     * Delegates to the shared FrameSummaries core (single math owner, no second pipeline).
     */
    static Feats featsFromEnergies(float[] e, int t) {
        return FrameSummaries.featsFromEnergies(e, t);
    }
    /** One-shot head features straight from raw 8 kHz audio (no whole-head prep FFT). Never throws. */
    static Feats featsRaw(float[] x) {
        return FrameSummaries.featsRaw(x);
    }
    /**
     * Feature view over whole-head-centred rows [t0, t1): the same per-band baseline as
     * the whole-head search (no slice re-centring, so scores match the head search exactly).
     * Never throws.
     */
    static Feats sliceCentered(Feats f, int t0, int t1) {
        int a = Math.max(0, t0), b = Math.min(f == null ? 0 : f.t, t1);
        if (b <= a) return new Feats(new float[0], new float[0], new double[1], new double[1], 0);
        return finish(java.util.Arrays.copyOfRange(f.d, a * B, b * B),
                java.util.Arrays.copyOfRange(f.env, a, b), b - a);
    }
    /**
     * Feature view over linear-energy rows [t0, t1) with gain/centering re-run on the
     * slice (edges approximate the full-head smoothing). Fallback only, when no
     * whole-head-centred view exists; the live step prefers {@link #sliceCentered}.
     * Never throws.
     */
    static Feats featsFromRange(float[] e, int t0, int t1) {
        if (e == null) return new Feats(new float[0], new float[0], new double[1], new double[1], 0);
        int t1c = Math.min(t1, e.length / B);
        if (t1c <= t0) return new Feats(new float[0], new float[0], new double[1], new double[1], 0);
        return featsFromEnergies(java.util.Arrays.copyOfRange(e, t0 * B, t1c * B), t1c - t0);
    }
    /** Coarse search hop in fine frames: 8 x 20ms = 160ms (6.25 frames/s, within 100-200ms). */
    static final int COARSE_STEP = 8;
    /** Coarse view: block-average of STEP fine frames, loudness averaged too. Never throws. */
    static Feats downsample(Feats f) {
        try {
            if (f == null || f.t <= 0) return new Feats(new float[0], new float[0], new double[1], new double[1], 0);
            int tc = (f.t + COARSE_STEP - 1) / COARSE_STEP;
            float[] d = new float[tc * B], de = new float[tc];
            for (int c = 0; c < tc; c++) {
                int a = c * COARSE_STEP, b = Math.min(f.t, a + COARSE_STEP);
                double le = 0;
                for (int i = a; i < b; i++) le += f.env[i];
                de[c] = (float) (le / Math.max(1, b - a));
                for (int k = 0; k < B; k++) {
                    double s = 0;
                    for (int i = a; i < b; i++) s += f.d[i * B + k];
                    d[c * B + k] = (float) (s / Math.max(1, b - a));
                }
            }
            return finish(d, de, tc);
        } catch (RuntimeException bad) {
            return new Feats(new float[0], new float[0], new double[1], new double[1], 0);
        }
    }
    /** Whole-overlap band-energy NCC at fine frame lag kf (clip frame 0 aligns with head frame -kf). */
    static double bandNccAt(Feats c, Feats h, int kf) {
        try {
            int lo = Math.max(0, kf), hi = Math.min(c.t, h.t + kf);
            if (hi - lo < 200) return Double.NEGATIVE_INFINITY;
            double cc = 0;
            for (int i = lo; i < hi; i++) {
                int j = i - kf;
                for (int b = 0; b < B; b++) cc += (double) c.d[i * B + b] * h.d[j * B + b];
            }
            return normed(c, h, kf, lo, hi, cc);
        } catch (RuntimeException bad) { return Double.NEGATIVE_INFINITY; }
    }
    private static double normed(Feats c, Feats h, int kf, int lo, int hi, double cc) {
        double ex = c.cum[hi] - c.cum[lo];
        int hlo = Math.max(0, lo - kf);
        double ey = h.cum[Math.min(h.t, hi - kf)] - h.cum[hlo];
        return cc / Math.sqrt(Math.max(ex, 0) * Math.max(ey, 0) + 1e-9);
    }
    /** SPEED-2: {@link #bandNccAt} of every lag in [kfLo, kfHi] by the native loop, the same bits; null = the caller asks lag by lag. */
    static double[] bandNccs(Feats c, Feats h, int kfLo, int kfHi) {
        int n = kfHi - kfLo + 1;
        if (n < 1 || 4 * c.t * B < ChipDsp.PINNED_BYTES || 4 * h.t * B < ChipDsp.PINNED_BYTES
                || c.d.length < c.t * B || h.d.length < h.t * B || !ChipDsp.on()) return null;
        double[] r = new double[Math.max(n, ChipDsp.PINNED_BYTES / 8)];
        ChipDsp.bandSums(c.d, c.t, h.d, h.t, B, kfLo, n, r);
        for (int i = 0; i < n; i++) {
            int kf = kfLo + i, lo = Math.max(0, kf), hi = Math.min(c.t, h.t + kf);
            r[i] = hi - lo < 200 ? Double.NEGATIVE_INFINITY : normed(c, h, kf, lo, hi, r[i]);
        }
        return r;
    }
    /** Per 10 s window (2 s hop) band-energy NCCs at fine lag kf; OOB windows skipped like winNccs. */
    static double[] windowBandNccs(Feats c, Feats h, int kf) {
        try {
            int sr = OneAheadThemeMatcher.SR;
            int winF = 10 * sr / HOP, hopF = 2 * sr / HOP;
            int cnt = (c.t - winF) / hopF + 1;
            // The clip needs 20 s for enough windows (frameCount-consistent floor: a 20 s
            // clip yields 997 frames, not MIN_OV_F=1000); the head only needs one 10 s window:
            // a 20 s end/interior track must verify (zero-story-cut end check).
            if (cnt <= 0 || c.t < frameCount(20 * sr) || h.t < winF) return new double[0];
            java.util.ArrayList<Double> out = new java.util.ArrayList<>();
            for (int i = 0; i < cnt; i++) {
                int s = i * hopF, e = s - kf;
                if (e < 0 || e + winF > h.t) continue;
                double cc = 0, ex = 0, ey = 0;
                for (int f = 0; f < winF; f++) {
                    for (int b = 0; b < B; b++) {
                        double a = c.d[(s + f) * B + b], bb = h.d[(e + f) * B + b];
                        cc += a * bb; ex += a * a; ey += bb * bb;
                    }
                }
                out.add(cc / Math.sqrt(ex * ey + 1e-9));
            }
            double[] r = new double[out.size()];
            for (int i = 0; i < r.length; i++) r[i] = out.get(i);
            return r;
        } catch (RuntimeException bad) { return new double[0]; }
    }
    /** Fine-hop band-energy argmax at 20ms steps over +-10 frames (0.2 s): exact scan
     * (ranges <= 20 frames keep the exact full scan; wider ranges keep the stride fallback). Never rejects. */
    static int refineBand(Feats c, Feats h, int kf0, int loF, int hiF) {
        try {
            int lo = Math.max(loF, kf0 - 10), hi = Math.min(hiF, kf0 + 10);
            int best = kf0;
            double bestV = bandNccAt(c, h, kf0);
            if (hi - lo <= 20) {
                for (int kf = lo; kf <= hi; kf++) {
                    if (kf == kf0) continue;
                    double v = bandNccAt(c, h, kf);
                    if (v > bestV) { bestV = v; best = kf; }
                }
                return best;
            }
            int best1 = kf0, best2 = Integer.MIN_VALUE;
            double bestV1 = bestV, bestV2 = Double.NEGATIVE_INFINITY;
            for (int kf = lo; kf <= hi; kf += 5) {
                if (kf == kf0) continue;
                double v = bandNccAt(c, h, kf);
                if (v > bestV1) { bestV2 = bestV1; best2 = best1; bestV1 = v; best1 = kf; }
                else if (v > bestV2) { bestV2 = v; best2 = kf; }
            }
            int rlo = Math.max(lo, best1 - 5), rhi = Math.min(hi, best1 + 5);
            for (int kf = rlo; kf <= rhi; kf++) {
                if (kf == kf0) continue;
                double v = bandNccAt(c, h, kf);
                if (v > bestV1) { bestV1 = v; best1 = kf; }
            }
            if (best2 != Integer.MIN_VALUE) {
                int r2lo = Math.max(lo, best2 - 5), r2hi = Math.min(hi, best2 + 5);
                for (int kf = r2lo; kf <= r2hi; kf++) {
                    double v = bandNccAt(c, h, kf);
                    if (v > bestV1) { bestV1 = v; best1 = kf; }
                }
            }
            return best1;
        } catch (RuntimeException bad) { return kf0; }
    }
    /** Whole-range multi-band normalised correlation of clip vs head features. */
    static final class Corr {
        final float[] s; // over frame lags [kMinF..]
        final int kMinF;
        final double med, sd;
        Corr(float[] s, int kMinF, double med, double sd) { this.s = s; this.kMinF = kMinF; this.med = med; this.sd = sd; }
    }
    static Corr correlate(Feats c, Feats h, int kMinS, int kMaxS) {
        return correlate(c, h, kMinS, kMaxS, 20 * OneAheadThemeMatcher.SR);
    }
    /** SP-333: floorSamp is the shortest song matched (ThemeLive.Clip.songFloor: 15 s for a 15-20 s clip, else 20 s). */
    static Corr correlate(Feats c, Feats h, int kMinS, int kMaxS, int floorSamp) {
        try {
            int tc = c.t, te = h.t;
            int kMinF = ceilDiv(kMinS, HOP), kMaxF = -ceilDiv(-kMaxS, HOP);
            // 20.0 s frame-consistent floor (997, not MIN_OV_F=1000) so a 20 s prefix verifies.
            if (tc < frameCount(floorSamp) || te < frameCount(floorSamp) || kMaxF < kMinF)
                return new Corr(new float[0], 0, 0, 0);
            int nfft = Rfft.nextPow2(tc + te);
            float[] acc = new float[nfft], tmp = new float[nfft], hb = new float[nfft];
            Rfft fft = Track.planFor(nfft);
            for (int b = 0; b < B; b++) { // re-zero: forward() overwrites the whole array in place
                java.util.Arrays.fill(tmp, 0f);
                for (int i = 0; i < tc; i++) tmp[i] = c.d[i * B + b];
                fft.forward(tmp);
                java.util.Arrays.fill(hb, 0f);
                for (int i = 0; i < te; i++) hb[i] = h.d[i * B + b];
                fft.forward(hb);
                acc[0] += tmp[0] * hb[0];
                acc[1] += tmp[1] * hb[1];
                for (int k = 1, hh = nfft / 2; k < hh; k++) {
                    float ar = tmp[2 * k], ai = tmp[2 * k + 1], br = hb[2 * k], bi = hb[2 * k + 1];
                    acc[2 * k] += ar * br + ai * bi;
                    acc[2 * k + 1] += ai * br - ar * bi;
                }
            }
            fft.inverse(acc);
            int nk = kMaxF - kMinF + 1;
            float[] s = new float[nk];
            for (int kf = kMinF; kf <= kMaxF; kf++) {
                int lo = Math.max(0, kf), hi = Math.min(tc, te + kf);
                double ex = c.cum[hi] - c.cum[lo];
                int hlo = Math.max(0, lo - kf);
                double ey = h.cum[Math.min(te, hi - kf)] - h.cum[hlo];
                double cc = kf >= 0 ? acc[kf] : acc[nfft + kf];
                s[kf - kMinF] = (float) (cc / Math.sqrt(Math.max(ex, 0) * Math.max(ey, 0) + 1e-9));
            }
            double[] sorted = new double[nk];
            for (int i = 0; i < nk; i++) sorted[i] = s[i];
            java.util.Arrays.sort(sorted);
            double med = nk % 2 == 1 ? sorted[nk / 2] : 0.5 * (sorted[nk / 2 - 1] + sorted[nk / 2]);
            double v = 0;
            for (double q : sorted) v += (q - med) * (q - med);
            return new Corr(s, kMinF, med, Math.sqrt(v / Math.max(nk, 1)));
        } catch (RuntimeException bad) {
            return new Corr(new float[0], 0, 0, 0);
        }
    }
    /** Ranked top-K frame lags in [loF,hiF] (>=2 s apart); empty when the coarse gate rejects. */
    static int[] peaks(Corr co, int loF, int hiF) {
        return peaks(co, loF, hiF, SEP_F, EXCL_F);
    }
    /** Same ranked peaks with explicit separation/exclusion (coarse lags pass scaled values). Never throws. */
    static int[] peaks(Corr co, int loF, int hiF, int sepF, int exclF) {
        try {
            if (co.s.length == 0 || co.sd < 1e-12) return new int[0];
            int lo = Math.max(loF, co.kMinF), hi = Math.min(hiF, co.kMinF + co.s.length - 1);
            if (hi < lo) return new int[0];
            Integer[] order = new Integer[hi - lo + 1];
            for (int i = 0; i < order.length; i++) order[i] = lo + i;
            java.util.Arrays.sort(order, (a, b) -> Float.compare(co.s[b - co.kMinF], co.s[a - co.kMinF]));
            java.util.ArrayList<Integer> kept = new java.util.ArrayList<>();
            for (int kf : order) {
                if (kept.size() >= TOP_K) break;
                boolean far = true;
                for (int q : kept) if (Math.abs(q - kf) < sepF) { far = false; break; }
                if (far) kept.add(kf);
            }
            if (kept.isEmpty()) return new int[0];
            int best = kept.get(0);
            float bestS = co.s[best - co.kMinF], runner = Float.NEGATIVE_INFINITY;
            for (int kf = lo; kf <= hi; kf++) { // runner-up excludes EVERY kept peak's shoulder
                boolean near = false;
                for (int q : kept) if (Math.abs(kf - q) <= exclF) { near = true; break; }
                if (!near) runner = Math.max(runner, co.s[kf - co.kMinF]);
            }
            if (!(bestS >= ABS_MIN && (bestS - co.med) / co.sd >= Z_BEST
                    && (runner == Float.NEGATIVE_INFINITY || (bestS - runner) / co.sd >= Z_RUN)))
                return new int[0];
            int[] out = new int[kept.size()];
            for (int i = 0; i < out.length; i++) out[i] = kept.get(i);
            return out;
        } catch (RuntimeException bad) {
            return new int[0];
        }
    }
    static int ceilDiv(int a, int b) {
        int q = a / b;
        return (a > 0 && a % b != 0) ? q + 1 : q;
    }
}

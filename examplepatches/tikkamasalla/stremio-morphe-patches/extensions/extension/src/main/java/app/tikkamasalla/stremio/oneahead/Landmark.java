package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.ChipDsp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Landmark hashing over the 4 kHz band-limited signal (spectral peak pairs, the
 * SoundFingerprinting/Shazam idea, written for this codebase): proposes lags where the same
 * music survives in a different mix but whole-window waveform correlation buries it. Peaks are
 * picked one per quasi-log band so dialogue formants cannot take every slot; pair hashes vote
 * for a frame lag, which is then refined to one sample on the waveform before any stretch is
 * measured. Also carries the log-band energies for the centred-modulation verifier. All state
 * is per call except the FFT plans; a 360 s window is ~11k frames.
 */
public final class Landmark {
    static final int NFFT = 512, HOP = 128;                 // 128 ms window, 32 ms hop, 7.8 Hz bins
    static final int BANDS = 12;
    private static final int BIN_LO = 10, BIN_HI = 192;     // 78..1500 Hz
    private static final int[] PEAK_BANDS = {10, 23, 46, 92, 192};
    private static final int MAX_DT = 24, FANOUT = 8;       // pair reach 0.77 s
    private static final int ENV_QUIET = 55;                // dB below FS: AGC'd silence makes phantom peaks
    private static final int REFINE_WIN = 1024;
    private static final int REFINE_NFFT = 2048;

    private static final int[] BAND_K0 = new int[BANDS];
    private static final int[] BAND_K1 = new int[BANDS];
    private static final int BIN_NEED_LO, BIN_NEED_HI;

    static {
        double[] edges = new double[BANDS + 1];
        for (int b = 0; b <= BANDS; b++) edges[b] = 80 * Math.pow(1500.0 / 80, b / (double) BANDS);
        int lo = BIN_LO - 1, hi = BIN_HI;
        for (int b = 0; b < BANDS; b++) {
            BAND_K0[b] = Math.max(1, (int) Math.round(edges[b] * NFFT / Track.SR));
            BAND_K1[b] = Math.min(NFFT / 2, Math.max(BAND_K0[b] + 1, (int) Math.round(edges[b + 1] * NFFT / Track.SR)));
            if (BAND_K0[b] < lo) lo = BAND_K0[b];
            if (BAND_K1[b] > hi) hi = BAND_K1[b];
        }
        BIN_NEED_LO = Math.max(1, lo);
        BIN_NEED_HI = Math.min(NFFT / 2 - 1, hi);
    }

    private static final float[] HANN = new float[NFFT];
    static {
        for (int i = 0; i < NFFT; i++) HANN[i] = (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * i / (NFFT - 1)));
    }

    private final Rfft fft = Rfft.of(NFFT);
    private final Rfft refineFft = Rfft.of(REFINE_NFFT);
    private final float[] buf = new float[NFFT];
    private final float[] hann = HANN;
    private final float[] refZt = new float[REFINE_NFFT];
    private final float[] refZr = new float[REFINE_NFFT];
    private final float[] refAcc = new float[REFINE_NFFT];

    public Landmark() {
    }

    /** Per-track features: peak bins per frame (quantised, -1 = none), log band energies, packed hashes. */
    public static final class Feat {
        int frames;
        int[] peaks;        // frames * 4, quantised bin or -1
        float[] logE;       // frames * BANDS
        public int[] hash, hframe; // parallel: pair hash, anchor frame
    }

    public static final class Match {
        public int lag;          // samples, Correlator convention: target[m] ~ ref[m - lag]
        public int lagFrames, votes;
        public int[] hitFrames;  // target anchor frames voting at lagFrames
    }

    public Feat feat(Track t) {
        Feat f = new Feat();
        f.frames = t.n < NFFT ? 0 : (t.n - NFFT) / HOP + 1;
        f.peaks = new int[f.frames * 4];
        Arrays.fill(f.peaks, -1);
        f.logE = new float[f.frames * BANDS];
        float[] pow = new float[NFFT / 2 + 1];
        float[] mag = new float[NFFT / 2 + 1];
        float[] sig = new float[t.n];
        if (t.q8 != null) {
            byte[] q = t.q8;
            float st = t.step;
            for (int i = 0; i < t.n; i++) sig[i] = q[i] * st;
        } else {
            for (int i = 0; i < t.n; i++) sig[i] = t.at(i);
        }
        final int needLo = BIN_NEED_LO, needHi = BIN_NEED_HI;
        final float[] w = hann;
        final float[] b0 = buf;
        final int block = 64, bins = NFFT / 2 + 1; // SPEED-2: frames per native call
        final float[] many = 4 * t.n >= ChipDsp.PINNED_BYTES && ChipDsp.on() ? new float[block * bins] : null;
        for (int fr = 0; fr < f.frames; fr++) {
            int base = fr * HOP;
            if (many != null) {
                if (fr % block == 0) fft.chipPowers(sig, base, HOP, Math.min(block, f.frames - fr), w, needLo, needHi, many);
                System.arraycopy(many, fr % block * bins + needLo, pow, needLo, needHi - needLo + 1);
            } else {
                for (int i = 0; i < NFFT; i++) b0[i] = sig[base + i] * w[i];
                fft.forward(b0);
                for (int k = needLo; k <= needHi; k++) {
                    float re = b0[2 * k], im = b0[2 * k + 1];
                    pow[k] = re * re + im * im;
                }
            }
            int logOff = fr * BANDS;
            for (int b = 0; b < BANDS; b++) {
                int k0 = BAND_K0[b], k1 = BAND_K1[b];
                double p = 0;
                for (int k = k0; k < k1; k++) p += pow[k];
                f.logE[logOff + b] = (float) Math.log10(p + 1e-9);
            }
            int ei = base / Track.ENV_SAMPLES;
            if (t.env != null && ei >= 0 && ei < t.env.length && (t.env[ei] & 0xFF) > ENV_QUIET) continue;
            // Peak checks only read bins [BIN_LO - 1 .. BIN_HI] = [9 .. 192]
            for (int k = BIN_LO - 1; k <= BIN_HI; k++) mag[k] = (float) Math.sqrt(pow[k]);
            int pkOff = fr * 4;
            for (int b = 0; b < 4; b++) {
                int k0 = PEAK_BANDS[b], k1 = PEAK_BANDS[b + 1], best = -1;
                double mean = 0;
                for (int k = k0; k < k1; k++) mean += mag[k];
                mean /= Math.max(1, k1 - k0);
                for (int k = k0; k < k1; k++) {
                    if (mag[k] <= mag[k - 1] || mag[k] < mag[k + 1]) continue;
                    if (best < 0 || mag[k] > mag[best]) best = k;
                }
                if (best >= BIN_LO && best < BIN_HI && mag[best] > 2.5 * mean) f.peaks[pkOff + b] = best >> 1;
            }
        }
        // Peak list in time order, then pair hashes with bounded fan-out.
        int np = 0;
        for (int v : f.peaks) if (v >= 0) np++;
        int[] pf = new int[np], pq = new int[np];
        for (int fr = 0, j = 0; fr < f.frames; fr++) for (int b = 0; b < 4; b++) {
            int q = f.peaks[fr * 4 + b];
            if (q >= 0) { pf[j] = fr; pq[j] = q; j++; }
        }
        int cap = Math.max(16, np * FANOUT), nh = 0;
        int[] hh = new int[cap], hf = new int[cap];
        for (int i = 0; i < np; i++) {
            int made = 0, lastF = -1, inF = 0;
            for (int j = i + 1; j < np && made < FANOUT; j++) {
                int dt = pf[j] - pf[i];
                if (dt > MAX_DT) break;
                if (dt < 1) continue;
                if (pf[j] != lastF) { lastF = pf[j]; inF = 0; }
                if (inF >= 2) continue; // two loud frames must not eat the whole 0.77 s reach
                inF++;
                hh[nh] = (pq[i] << 12) | (pq[j] << 5) | dt;
                hf[nh] = pf[i];
                nh++;
                made++;
            }
        }
        f.hash = Arrays.copyOf(hh, nh);
        f.hframe = Arrays.copyOf(hf, nh);
        return f;
    }

    /** Best frame lags by hash votes (zero-boxing primitive CSR index), refined to one sample on the waveform. */
    public Match[] match(Track t, Feat ft, Track r, Feat fr, int maxLags, int minVotes) {
        if (fr.hash.length == 0 || ft.hash.length == 0 || maxLags <= 0) return new Match[0];
        // Open-addressed primitive hash table -> CSR frame list (zero Integer / HashMap.Node allocations).
        int cap = 16;
        int need = Math.max(16, fr.hash.length * 2);
        while (cap < need) cap <<= 1;
        int mask = cap - 1;
        int[] keys = new int[cap];
        Arrays.fill(keys, -1);
        int[] cnt = new int[cap];
        final int[] rHash = fr.hash, rFrame = fr.hframe;
        for (int i = 0; i < rHash.length; i++) {
            int h = rHash[i];
            int s = (h * 0x9E3779B9) & mask;
            while (keys[s] != -1 && keys[s] != h) s = (s + 1) & mask;
            keys[s] = h;
            cnt[s]++;
        }
        int[] off = new int[cap];
        int totalKept = 0;
        for (int s = 0; s < cap; s++) {
            int c = cnt[s];
            if (c > 0 && c <= 20) {
                off[s] = totalKept;
                totalKept += c;
                cnt[s] = 0;
            } else {
                off[s] = -1;
            }
        }
        if (totalKept == 0) return new Match[0];
        int[] frames = new int[totalKept];
        for (int i = 0; i < rHash.length; i++) {
            int h = rHash[i];
            int s = (h * 0x9E3779B9) & mask;
            while (keys[s] != h) s = (s + 1) & mask;
            int o = off[s];
            if (o < 0) continue;
            frames[o + cnt[s]++] = rFrame[i];
        }
        int span = ft.frames + fr.frames + 1;
        int[] votes = new int[span];
        final int[] tHash = ft.hash, tFrame = ft.hframe;
        final int rFrames = fr.frames;
        for (int i = 0; i < tHash.length; i++) {
            int h = tHash[i];
            int s = (h * 0x9E3779B9) & mask;
            while (keys[s] != -1 && keys[s] != h) s = (s + 1) & mask;
            if (keys[s] != h) continue;
            int o = off[s];
            if (o < 0) continue;
            int end = o + cnt[s];
            int tf = tFrame[i] + rFrames;
            for (int p = o; p < end; p++) votes[tf - frames[p]]++;
        }
        List<Match> out = new ArrayList<>();
        boolean[] dead = new boolean[span];
        int[] hitBuf = new int[256];
        for (int pick = 0; pick < maxLags; pick++) {
            int best = -1;
            for (int i = 0; i < span; i++) if (!dead[i] && (best < 0 || votes[i] > votes[best])) best = i;
            if (best < 0 || votes[best] < minVotes) break;
            Match m = new Match();
            m.lagFrames = best - rFrames;
            m.votes = votes[best];
            int nh = 0;
            final int wantLag = m.lagFrames;
            for (int i = 0; i < tHash.length; i++) {
                int h = tHash[i];
                int s = (h * 0x9E3779B9) & mask;
                while (keys[s] != -1 && keys[s] != h) s = (s + 1) & mask;
                if (keys[s] != h) continue;
                int o = off[s];
                if (o < 0) continue;
                int end = o + cnt[s];
                int tf = tFrame[i];
                for (int p = o; p < end; p++) {
                    if (tf - frames[p] == wantLag) {
                        if (nh == hitBuf.length) hitBuf = Arrays.copyOf(hitBuf, hitBuf.length * 2);
                        hitBuf[nh++] = tf;
                        break;
                    }
                }
            }
            Arrays.sort(hitBuf, 0, nh);
            int nd = 0;
            for (int i = 0; i < nh; i++) if (i == 0 || hitBuf[i] != hitBuf[i - 1]) hitBuf[nd++] = hitBuf[i];
            m.hitFrames = Arrays.copyOf(hitBuf, nd);
            m.lag = refine(t, r, m.lagFrames * HOP, m.hitFrames);
            out.add(m);
            int sep = (int) Math.round(2.0 * Track.SR / HOP);
            for (int i = Math.max(0, best - sep); i < Math.min(span, best + sep + 1); i++) dead[i] = true;
        }
        return out.toArray(new Match[0]);
    }

    /**
     * Sample-exact lag near k0 maximising waveform correlation around the voting anchors.
     * SP-303: evaluates all interior anchor cross-correlations across k0 +- HOP simultaneously via
     * one summed 2048-pt FFT + sliding anchor energy (~30x faster than 129 brute-force scans),
     * handling any boundary-clipped anchor identically in time domain.
     */
    private int refine(Track t, Track r, int k0, int[] hitFrames) {
        if (hitFrames.length == 0) return k0;
        int take = Math.min(hitFrames.length, 24);
        int[] edgeBases = new int[take];
        int nEdge = 0, nInt = 0;
        double aInt = 0;
        double[] bInt = new double[2 * HOP + 1];
        Arrays.fill(refAcc, 0f);

        final byte[] tq = t.q8, rq = r.q8;
        final float tStep = t.step, rStep = r.step;
        final int rWinLen = REFINE_WIN + 2 * HOP; // 1280 samples covers d in [-128, +128]
        for (int s = 0; s < take; s++) {
            int base = hitFrames[(int) ((long) s * hitFrames.length / take)] * HOP;
            int rBase = base - k0 - HOP;
            if (base < 0 || base + REFINE_WIN > t.n || rBase < 0 || rBase + rWinLen > r.n) {
                edgeBases[nEdge++] = base;
                continue;
            }
            nInt++;
            if (tq != null) {
                for (int i = 0; i < REFINE_WIN; i++) {
                    float v = tq[base + i] * tStep;
                    refZt[i] = v;
                    aInt += (double) v * v;
                }
            } else {
                for (int i = 0; i < REFINE_WIN; i++) {
                    float v = t.at(base + i);
                    refZt[i] = v;
                    aInt += (double) v * v;
                }
            }
            Arrays.fill(refZt, REFINE_WIN, REFINE_NFFT, 0f);

            if (rq != null) {
                for (int i = 0; i < rWinLen; i++) refZr[i] = rq[rBase + i] * rStep;
            } else {
                for (int i = 0; i < rWinLen; i++) refZr[i] = r.at(rBase + i);
            }
            Arrays.fill(refZr, rWinLen, REFINE_NFFT, 0f);

            // Sliding 1024-sample energy over refZr[0..1279]: shift = HOP - d -> bInt[d + HOP] = bInt[2*HOP - shift]
            double wSum = 0;
            for (int i = 0; i < REFINE_WIN; i++) wSum += (double) refZr[i] * refZr[i];
            bInt[2 * HOP] += wSum;
            for (int shift = 1; shift <= 2 * HOP; shift++) {
                double hiV = refZr[shift + REFINE_WIN - 1], loV = refZr[shift - 1];
                wSum += hiV * hiV - loV * loV;
                if (wSum < 0) wSum = 0;
                bInt[2 * HOP - shift] += wSum;
            }

            refineFft.forward(refZt);
            refineFft.forward(refZr);
            refAcc[0] += refZt[0] * refZr[0];
            refAcc[1] += refZt[1] * refZr[1];
            for (int i = 2; i < REFINE_NFFT; i += 2) {
                float ar = refZt[i], ai = refZt[i + 1], br = refZr[i], bi = refZr[i + 1];
                refAcc[i] += ar * br + ai * bi;
                refAcc[i + 1] += ai * br - ar * bi;
            }
        }
        if (nInt > 0) refineFft.inverse(refAcc);

        int best = k0;
        double bestV = Double.NEGATIVE_INFINITY;
        for (int d = -HOP; d <= HOP; d += 2) {
            double v = evalRefineLag(t, r, k0 + d, d, nInt > 0, aInt, bInt[d + HOP], edgeBases, nEdge);
            if (v > bestV) { bestV = v; best = k0 + d; }
        }
        int c0 = best;
        for (int k = Math.max(k0 - HOP, c0 - 2); k <= Math.min(k0 + HOP, c0 + 2); k++) {
            if (k == c0) continue;
            int d = k - k0;
            double v = evalRefineLag(t, r, k, d, nInt > 0, aInt, bInt[d + HOP], edgeBases, nEdge);
            if (v > bestV) { bestV = v; best = k; }
        }
        return best;
    }

    private double evalRefineLag(Track t, Track r, int k, int d, boolean hasInt, double aInt, double bIntVal,
                                 int[] edgeBases, int nEdge) {
        double p = hasInt ? refAcc[d == HOP ? 0 : (REFINE_NFFT - HOP + d)] : 0.0;
        double a = aInt, b = bIntVal;
        for (int e = 0; e < nEdge; e++) {
            int base = edgeBases[e];
            for (int i = 0; i < REFINE_WIN; i++) {
                int ti = base + i, ri = ti - k;
                if (ti < 0 || ti >= t.n || ri < 0 || ri >= r.n) continue;
                double x = t.at(ti), y = r.at(ri);
                p += x * y; a += x * x; b += y * y;
            }
        }
        return (a <= 0 || b <= 0) ? Double.NEGATIVE_INFINITY : p / Math.sqrt(a * b + 1e-12);
    }

    /** Share of whole 1 s buckets of [s, e) (target clock) holding at least one voting anchor. */
    public static double coverage(Match m, Track t, double s, double e) {
        int buckets = (int) Math.ceil(e - s);
        if (buckets <= 0) return 0;
        boolean[] hit = new boolean[buckets];
        for (int fr : m.hitFrames) {
            double at = t.offset + fr * HOP / (double) Track.SR;
            int b = (int) Math.floor(at - s);
            if (b >= 0 && b < buckets) hit[b] = true;
        }
        int n = 0;
        for (boolean h : hit) if (h) n++;
        return n / (double) buckets;
    }

    /** Centred log-band modulation correlation over the aligned span: static EQ and stationary
     * beds score ~0, the same chord/rhythm pattern scores high through a different mix. */
    public static double melCos(Feat ft, Feat fr, int lagFrames, Track t, Track r, double s, double e) {
        int f0 = Math.max(0, (int) Math.round((s - t.offset) * Track.SR / HOP));
        int f1 = Math.min(ft.frames, (int) Math.round((e - t.offset) * Track.SR / HOP));
        int n = 0;
        double[] mt = new double[BANDS], mr = new double[BANDS];
        for (int f = f0; f < f1; f++) {
            int g = f - lagFrames;
            if (g < 0 || g >= fr.frames) continue;
            n++;
            for (int b = 0; b < BANDS; b++) { mt[b] += ft.logE[f * BANDS + b]; mr[b] += fr.logE[g * BANDS + b]; }
        }
        if (n < 20) return 0;
        for (int b = 0; b < BANDS; b++) { mt[b] /= n; mr[b] /= n; }
        double p = 0, a = 0, bb = 0;
        for (int f = f0; f < f1; f++) {
            int g = f - lagFrames;
            if (g < 0 || g >= fr.frames) continue;
            for (int b = 0; b < BANDS; b++) {
                double x = ft.logE[f * BANDS + b] - mt[b], y = fr.logE[g * BANDS + b] - mr[b];
                p += x * y; a += x * x; bb += y * y;
            }
        }
        return p / Math.sqrt(a * bb + 1e-12);
    }
}

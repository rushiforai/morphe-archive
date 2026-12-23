package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.ChipDsp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Audio alignment at 4 kHz with bounded memory. top_lags is computed by uniformly partitioned cross-correlation, so the
 * largest working array is one 2^17 block spectrum instead of a 2^22 FFT; lag energies slide instead of using prefix arrays;
 * stretches keep per-hop sums only. Lag convention: a[m] ~ b[m - k].
 */
public final class Correlator {
    public static final int WIN = 400, HOP = 100;
    static final int GAP = 23;                       // 0.6 s of 0.025 s steps, truncated
    static final double THR = 0.6, MIN_STRETCH = 4.0;
    static final int MIN_OVERLAP = 20 * Track.SR;
    static final int SEP = 2 * Track.SR;
    public static final int BLOCK = 1 << 16;         // 16.384 s
    private static final int PEAK_BIN = 100;
    private static final int HIST = 10000;

    private final Rfft fft = Rfft.of(2 * BLOCK);
    /** Scratch spectra for the diagonal loop: swapped, never copied (prev always
     * holds the previous diagonal's spectrum at emission time). */
    private float[] cur = new float[2 * BLOCK];
    private float[] prev = new float[2 * BLOCK];

    /** Block spectra of a window. A null block is one the mask left out (a sparse probe). */
    public static final class Spec {
        final Track t;
        final float[][] blocks;
        final boolean[] mask;

        Spec(Track t, float[][] blocks, boolean[] mask) {
            this.t = t;
            this.blocks = blocks;
            this.mask = mask;
        }
    }

    public static final class Lag {
        public final int lag;
        public final double peak, noise;
        final double noiseScore;

        public Lag(int lag, double peak, double noise) {
            this(lag, peak, noise, noise);
        }

        Lag(int lag, double peak, double noise, double noiseScore) {
            this.lag = lag;
            this.peak = peak;
            this.noise = noise;
            this.noiseScore = noiseScore;
        }

        /** The same peak seen from the other window. */
        public Lag mirror() {
            return new Lag(-lag, peak, noise, noiseScore);
        }
    }

    /** A run where the two windows are the same recording at one lag; times in the first window's file clock. */
    public static final class Stretch {
        public double start, end, ncc, density, q75;
        public boolean clipStart, clipEnd;
        public int lag, windows;

        public double len() {
            return end - start;
        }
    }

    public static int blocksOf(int n) {
        return (n + BLOCK - 1) / BLOCK;
    }

    /** Which blocks a probe looks at: every {@code every}-th one, starting at the first. */
    public static boolean[] probeMask(int n, int every) {
        boolean[] m = new boolean[blocksOf(n)];
        for (int i = 0; i < m.length; i++) m[i] = i % every == 0;
        return m;
    }

    public Spec spec(Track t, boolean[] mask) {
        int nb = blocksOf(t.n);
        float[][] out = new float[nb][];
        final byte[] q8 = t.q8;
        final float[] ff = t.f;
        final float step = t.step;
        for (int p = 0; p < nb; p++) {
            if (mask != null && !mask[p]) continue;
            float[] z = new float[2 * BLOCK];
            int base = p * BLOCK, m = Math.min(BLOCK, t.n - base);
            if (q8 != null) {
                for (int i = 0; i < m; i++) z[i] = q8[base + i] * step;
            } else if (ff != null) {
                System.arraycopy(ff, base, z, 0, m);
            } else {
                for (int i = 0; i < m; i++) z[i] = t.at(base + i);
            }
            fft.forward(z);
            out[p] = z;
        }
        return new Spec(t, out, mask);
    }

    /** Coarse-search decimation: block-averaged samples. Same clock and offset,
     * fewer samples. Only at()/n/offset are used on the result. */
    static final int COARSE_DECIM = 4;
    /** Coarse shortlist kept for full-resolution refinement. 12, not 5: on the 98 scored episodes of the
     * owner shows (scoreboard v0, 2026-12-11) 12 peaks score 94 found / 3 wrong / 43 missed / 23 unverified
     * against 90 / 3 / 47 / 23 with 5, no row gets worse, detect time +8 % (the exact search: +70 %). */
    static final int COARSE_K = 12;
    /** Refine lags map*DECIM-RW..map*DECIM+RW at full resolution. */
    static final int REFINE_WIN = 3;

    static Track decimate(Track t) {
        int m = t.n / COARSE_DECIM;
        float[] f = new float[m];
        if (t.q8 != null) {
            byte[] q = t.q8;
            float scale = t.step * (1f / COARSE_DECIM);
            for (int i = 0, j = 0; i < m; i++, j += 4) {
                f[i] = (q[j] + q[j + 1] + q[j + 2] + q[j + 3]) * scale;
            }
        } else {
            for (int i = 0; i < m; i++) {
                float s = 0;
                for (int j = 0; j < COARSE_DECIM; j++) s += t.at(COARSE_DECIM * i + j);
                f[i] = s / COARSE_DECIM;
            }
        }
        byte[] env = new byte[(t.env.length + COARSE_DECIM - 1) / COARSE_DECIM];
        for (int i = 0; i < env.length; i++) env[i] = t.env[Math.min(t.env.length - 1, COARSE_DECIM * i)];
        return new Track(t.offset, m, null, null, f, 1f, env, null);
    }

    /**
     * SP-303: 256-sample block prefix sums of squares for O(1) overlap energy queries on q8 tracks
     * (~30 KB for a 240 s track instead of 7.6 MB for per-sample prefix sums).
     */
    static long[] sqBlocks(byte[] q) {
        int nb = (q.length + 255) >>> 8;
        long[] blk = new long[nb + 1];
        long acc = 0;
        for (int b = 0; b < nb; b++) {
            int s = b << 8, e = Math.min(q.length, s + 256);
            int sum = 0;
            for (int i = s; i < e; i++) {
                int u = q[i];
                sum += u * u;
            }
            acc += sum;
            blk[b + 1] = acc;
        }
        return blk;
    }

    static long rangeSq(byte[] q, long[] blk, int lo, int hi) {
        if (lo >= hi) return 0L;
        int bLo = (lo + 255) >>> 8;
        int bHi = hi >>> 8;
        if (bLo >= bHi) {
            long sum = 0;
            for (int i = lo; i < hi; i++) {
                int u = q[i];
                sum += u * u;
            }
            return sum;
        }
        long sum = blk[bHi] - blk[bLo];
        int headEnd = bLo << 8;
        for (int i = lo; i < headEnd; i++) {
            int u = q[i];
            sum += u * u;
        }
        for (int i = bHi << 8; i < hi; i++) {
            int u = q[i];
            sum += u * u;
        }
        return sum;
    }

    /**
     * SP-303: Fused 7-lag strip-mined int32 dot product for q8 tracks over L0 - 3 .. L0 + 3
     * (REFINE_WIN = 3). Single memory pass over qx and qy with 65536-sample int32 blocks (max
     * 65536 * 127 * 127 = 1.057e9 < Integer.MAX_VALUE) gives bit-identical long sums to 7 separate
     * directNcc scans at ~7x less memory bandwidth and 32-bit ARMv7 MACs.
     */
    static void dot7q8(byte[] qx, byte[] qy, int L0, long[] out7) {
        Arrays.fill(out7, 0L);
        int na = qx.length, nb = qy.length;
        int loC = Math.max(0, L0 + 3);
        int hiC = Math.min(na, nb + L0 - 3);
        if (hiC > loC) {
            long p0 = 0, p1 = 0, p2 = 0, p3 = 0, p4 = 0, p5 = 0, p6 = 0;
            final boolean chip = Math.min(na, nb) >= ChipDsp.PINNED_BYTES && ChipDsp.on();
            if (chip) ChipDsp.dot7(qx, loC, qy, loC - L0, hiC - loC, out7);
            else for (int cur = loC; cur < hiC; ) {
                int end = Math.min(hiC, cur + 65536);
                int a0 = 0, a1 = 0, a2 = 0, a3 = 0, a4 = 0, a5 = 0, a6 = 0;
                int j = cur - L0;
                int yM3 = qy[j - 3], yM2 = qy[j - 2], yM1 = qy[j - 1];
                int y0 = qy[j], yP1 = qy[j + 1], yP2 = qy[j + 2];
                for (int i = cur; i < end; i++, j++) {
                    int yP3 = qy[j + 3];
                    int u = qx[i];
                    a0 += u * yP3; // d = -3 -> qy[i - (L0 - 3)] = qy[j + 3]
                    a1 += u * yP2; // d = -2
                    a2 += u * yP1; // d = -1
                    a3 += u * y0;  // d =  0
                    a4 += u * yM1; // d = +1
                    a5 += u * yM2; // d = +2
                    a6 += u * yM3; // d = +3
                    yM3 = yM2; yM2 = yM1; yM1 = y0; y0 = yP1; yP1 = yP2; yP2 = yP3;
                }
                p0 += a0; p1 += a1; p2 += a2; p3 += a3; p4 += a4; p5 += a5; p6 += a6;
                cur = end;
            }
            if (!chip) {
                out7[0] = p0; out7[1] = p1; out7[2] = p2; out7[3] = p3;
                out7[4] = p4; out7[5] = p5; out7[6] = p6;
            }
            for (int d = -3; d <= 3; d++) {
                int L = L0 + d;
                int lo = Math.max(0, L), hi = Math.min(na, nb + L);
                long edge = 0;
                for (int i = lo; i < loC; i++) edge += (long) qx[i] * qy[i - L];
                for (int i = hiC; i < hi; i++) edge += (long) qx[i] * qy[i - L];
                out7[d + 3] += edge;
            }
        } else {
            for (int d = -3; d <= 3; d++) {
                int L = L0 + d;
                int lo = Math.max(0, L), hi = Math.min(na, nb + L);
                long p = 0;
                for (int i = lo; i < hi; i++) p += (long) qx[i] * qy[i - L];
                out7[d + 3] = p;
            }
        }
    }

    /** Whole-overlap NCC at one lag, evaluated directly in the time domain: the
     * same quantity the sliding loop of topLags() ranks by, for refinement.
     * Quantized tracks accumulate exact integer sums (products of int8/int16
     * fit in a long over any window here); only the final quotient rounds, so
     * values match the double loop to ~1ulp at a multiple of the speed. */
    static double directNcc(Track x, Track y, int k) {
        int lo = Math.max(0, k), hi = Math.min(x.n, y.n + k);
        if (x.q8 != null && y.q8 != null) return directNccInt(x.q8, y.q8, x.step, y.step, lo, hi, k);
        if (x.q16 != null && y.q16 != null) return directNccInt(x.q16, y.q16, x.step, y.step, lo, hi, k);
        if (x.q8 != null && y.q16 != null) return directNccInt(x.q8, y.q16, x.step, y.step, lo, hi, k);
        if (x.q16 != null && y.q8 != null) return directNccInt(x.q16, y.q8, x.step, y.step, lo, hi, k);
        double p = 0, a = 0, b = 0;
        for (int i = lo; i < hi; i++) {
            double u = x.at(i), v = y.at(i - k);
            p += u * v;
            a += u * u;
            b += v * v;
        }
        return p / Math.sqrt(a * b + 1e-9);
    }

    private static double directNccInt(byte[] qx, byte[] qy, float sx, float sy, int lo, int hi, int k) {
        long p = 0, a = 0, b = 0;
        for (int i = lo; i < hi; i++) {
            int u = qx[i], v = qy[i - k];
            p += (long) u * v;
            a += (long) u * u;
            b += (long) v * v;
        }
        double pd = p * (double) sx * sy, ad = a * (double) sx * sx, bd = b * (double) sy * sy;
        return pd / Math.sqrt(ad * bd + 1e-9);
    }

    private static double directNccInt(short[] qx, short[] qy, float sx, float sy, int lo, int hi, int k) {
        long p = 0, a = 0, b = 0;
        for (int i = lo; i < hi; i++) {
            int u = qx[i], v = qy[i - k];
            p += (long) u * v;
            a += (long) u * u;
            b += (long) v * v;
        }
        double pd = p * (double) sx * sy, ad = a * (double) sx * sx, bd = b * (double) sy * sy;
        return pd / Math.sqrt(ad * bd + 1e-9);
    }

    private static double directNccInt(byte[] qx, short[] qy, float sx, float sy, int lo, int hi, int k) {
        long p = 0, a = 0, b = 0;
        for (int i = lo; i < hi; i++) {
            int u = qx[i], v = qy[i - k];
            p += (long) u * v;
            a += (long) u * u;
            b += (long) v * v;
        }
        double pd = p * (double) sx * sy, ad = a * (double) sx * sx, bd = b * (double) sy * sy;
        return pd / Math.sqrt(ad * bd + 1e-9);
    }

    private static double directNccInt(short[] qx, byte[] qy, float sx, float sy, int lo, int hi, int k) {
        long p = 0, a = 0, b = 0;
        for (int i = lo; i < hi; i++) {
            int u = qx[i], v = qy[i - k];
            p += (long) u * v;
            a += (long) u * u;
            b += (long) v * v;
        }
        double pd = p * (double) sx * sy, ad = a * (double) sx * sx, bd = b * (double) sy * sy;
        return pd / Math.sqrt(ad * bd + 1e-9);
    }

    /** True when any 4 s active window loses >75% of its energy to 4:1 boxcar decimation (500-1500 Hz bright audio). */
    public static boolean hasBrightWindow(Track t) {
        if (t == null) return false;
        int win = 4 * Track.SR;
        if (t.q8 != null) {
            byte[] q = t.q8;
            double scale2 = (double) t.step * t.step;
            double thresh = 1.0 / scale2;
            for (int base = 0; base + win <= t.n; base += win) {
                long eFull = 0, eDec4 = 0;
                for (int i = base, end = base + win; i < end; i += 4) {
                    int x0 = q[i], x1 = q[i + 1], x2 = q[i + 2], x3 = q[i + 3];
                    eFull += x0 * x0 + x1 * x1 + x2 * x2 + x3 * x3;
                    int s = x0 + x1 + x2 + x3;
                    eDec4 += s * s;
                }
                if (eFull > thresh && eDec4 < eFull) return true; // 0.25 * eDec4 < 0.25 * eFull
            }
            return false;
        }
        for (int base = 0; base + win <= t.n; base += win) {
            double eFull = 0, eDec = 0;
            for (int i = base, end = base + win; i < end; i += COARSE_DECIM) {
                float x0 = t.at(i), x1 = t.at(i + 1), x2 = t.at(i + 2), x3 = t.at(i + 3);
                eFull += x0 * x0 + x1 * x1 + x2 * x2 + x3 * x3;
                float s = x0 + x1 + x2 + x3;
                eDec += 0.25 * s * s;
            }
            if (eFull > 1.0 && eDec < 0.25 * eFull) return true;
        }
        return false;
    }

    boolean lastFastExact;
    int exactFallbackTargetSpecsForTest;

    public Lag[] topLagsFast(Track xa, Track xb, Spec csa, int k, int minOverlap) {
        return topLagsFast(xa, xb, csa, null, k, minOverlap);
    }

    Lag[] topLagsFast(Track xa, Track xb, Spec csa, Spec[] saFullCache, int k, int minOverlap) {
        lastFastExact = false;
        int na = xa.n, nb = xb.n;
        int kMin = -(nb - minOverlap), kMax = na - minOverlap;
        if (kMax < kMin) return new Lag[0];
        Track dxb = decimate(xb);
        Spec cb = spec(dxb, null);
        Lag[] coarse = topLags(csa, cb, COARSE_K, minOverlap / COARSE_DECIM);
        if (coarse.length == 0) {
            if (!hasBrightWindow(xa) || !hasBrightWindow(xb)) return new Lag[0];
            lastFastExact = true;
            Spec sa = sp304FullSpec(xa, saFullCache);
            return topLags(sa, spec(xb, null), k, minOverlap);
        }
        int nk = kMax - kMin + 1;
        int nbins = nk / PEAK_BIN + 1;
        float[] binV = new float[nbins];
        float[] binRaw = new float[nbins];
        int[] binK = new int[nbins];
        Arrays.fill(binV, -2f);
        int maxOv = Math.min(na, nb);
        if (xa.q8 != null && xb.q8 != null && REFINE_WIN == 3) {
            byte[] qx = xa.q8, qy = xb.q8;
            long[] sx2 = sqBlocks(qx), sy2 = sqBlocks(qy);
            double sxy = (double) xa.step * xb.step;
            double sxx = (double) xa.step * xa.step;
            double syy = (double) xb.step * xb.step;
            long[] p7 = new long[7];
            for (Lag cl : coarse) {
                int L0 = cl.lag * COARSE_DECIM;
                dot7q8(qx, qy, L0, p7);
                for (int d = -3; d <= 3; d++) {
                    int L = L0 + d;
                    if (L < kMin || L > kMax) continue;
                    int lo = Math.max(0, L), hi = Math.min(na, nb + L);
                    long a = rangeSq(qx, sx2, lo, hi);
                    long b = rangeSq(qy, sy2, lo - L, hi - L);
                    double v = (p7[d + 3] * sxy) / Math.sqrt((a * sxx) * (b * syy) + 1e-9);
                    double score = v * Math.sqrt((double) (hi - lo) / maxOv);
                    int bin = (L - kMin) / PEAK_BIN;
                    if (score > binV[bin]) {
                        binV[bin] = (float) score;
                        binRaw[bin] = (float) v;
                        binK[bin] = L;
                    }
                }
            }
        } else {
            int[] cand = new int[coarse.length * (2 * REFINE_WIN + 1) + 1];
            int nc = 0;
            for (Lag cl : coarse) {
                for (int d = -REFINE_WIN; d <= REFINE_WIN; d++) {
                    int L = cl.lag * COARSE_DECIM + d;
                    if (L < kMin || L > kMax) continue;
                    cand[nc++] = L;
                }
            }
            Arrays.sort(cand, 0, nc);
            int prevL = Integer.MIN_VALUE;
            for (int i = 0; i < nc; i++) {
                int L = cand[i];
                if (L == prevL) continue;
                prevL = L;
                double v = directNcc(xa, xb, L);
                int ov = Math.min(na, nb + L) - Math.max(0, L);
                double score = v * Math.sqrt((double) ov / maxOv);
                int bin = (L - kMin) / PEAK_BIN;
                if (score > binV[bin]) {
                    binV[bin] = (float) score;
                    binRaw[bin] = (float) v;
                    binK[bin] = L;
                }
            }
        }
        double fullNoise = coarse[0].noise / Math.sqrt(COARSE_DECIM);
        double fullNoiseScore = coarse[0].noiseScore / Math.sqrt(COARSE_DECIM);
        double bar = Math.max(0.012, 8.0 * fullNoiseScore);
        List<Lag> res = new ArrayList<>();
        for (int t = 0; t < k; t++) {
            int best = 0;
            for (int i = 1; i < nbins; i++) if (binV[i] > binV[best]) best = i;
            if (binV[best] < bar) break;
            int kk = binK[best];
            res.add(new Lag(kk, binRaw[best], fullNoise, fullNoiseScore));
            for (int i = 0; i < nbins; i++) if (binV[i] > -2f && Math.abs(binK[i] - kk) <= SEP) binV[i] = -2f;
        }
        if (res.isEmpty() && hasBrightWindow(xa) && hasBrightWindow(xb)) {
            lastFastExact = true;
            Spec sa = sp304FullSpec(xa, saFullCache);
            return topLags(sa, spec(xb, null), k, minOverlap);
        }
        return res.toArray(new Lag[0]);
    }

    /** SP-304: thread-safe shared target full-rate spectrum build for parallel window() exact fallback. */
    private Spec sp304FullSpec(Track xa, Spec[] saFullCache) {
        if (saFullCache == null) {
            exactFallbackTargetSpecsForTest++;
            return spec(xa, null);
        }
        synchronized (saFullCache) {
            Spec sa = saFullCache[0];
            if (sa != null && sa.t == xa) return sa;
            sa = spec(xa, null);
            exactFallbackTargetSpecsForTest++;
            saFullCache[0] = sa;
            return sa;
        }
    }

    private static float atm(Spec s, int i) {
        if (s.mask != null && !s.mask[i / BLOCK]) return 0f;
        return s.t.at(i);
    }

    /** Lag candidates, best first: peaks of the overlap-normalised correlation, at least 2 s apart. */
    public Lag[] topLags(Spec sa, Spec sb, int k) {
        return topLags(sa, sb, k, MIN_OVERLAP);
    }

    public Lag[] topLags(Spec sa, Spec sb, int k, int minOverlap) {
        int na = sa.t.n, nb = sb.t.n;
        int kMin = -(nb - minOverlap), kMax = na - minOverlap;
        if (kMax < kMin) return new Lag[0];
        int P = sa.blocks.length, Q = sb.blocks.length;
        int nk = kMax - kMin + 1;
        int nbins = nk / PEAK_BIN + 1;
        final boolean fastFloat = sa.mask == null && sb.mask == null && sa.t.f != null && sb.t.f != null;
        final boolean fastQ8 = sa.mask == null && sb.mask == null && sa.t.q8 != null && sb.t.q8 != null;
        // SPEED-2: the block sums and the scan as native loops; the bins get at least the size that never moves
        final boolean chip = (fastFloat || fastQ8) && Math.min(na, nb) >= ChipDsp.PINNED_BYTES && ChipDsp.on();
        final int binRoom = chip ? Math.max(nbins, ChipDsp.PINNED_BYTES / 4) : nbins;
        float[] binV = new float[binRoom];
        float[] binRaw = new float[binRoom];
        int[] binK = new int[binRoom];
        Arrays.fill(binV, -2f);
        int maxOv = Math.min(na, nb);
        double invMaxOv = 1.0 / maxOv;
        int[] hist = new int[HIST + 1];
        int[] histRaw = new int[HIST + 1];

        // sliding overlap energies, in double to keep the running sums exact
        int lo = Math.max(0, kMin);
        int aLo = lo, aHi = lo, bLo = lo - kMin, bHi = lo - kMin;
        double ex = 0, ey = 0;

        final float[] af = fastFloat ? sa.t.f : null, bf = fastFloat ? sb.t.f : null;
        final byte[] aq = fastQ8 ? sa.t.q8 : null, bq = fastQ8 ? sb.t.q8 : null;
        final double aStep2 = fastQ8 ? (double) sa.t.step * sa.t.step : 1.0;
        final double bStep2 = fastQ8 ? (double) sb.t.step * sb.t.step : 1.0;

        final int[] ip = {kMin, kMax, na, nb, aLo, aHi, bLo, bHi, PEAK_BIN, HIST};
        final double[] dp = {ex, ey, aStep2, bStep2, invMaxOv};
        boolean havePrev = false;
        for (int d = -(Q - 1) - 1; d <= P - 1; d++) {
            // C_{d+1}: the sum of all block pairs with p - q = d + 1
            int dn = d + 1;
            boolean any = false;
            if (dn <= P - 1) {
                Arrays.fill(cur, 0f);
                for (int q = 0; q < Q; q++) {
                    int p = q + dn;
                    if (p < 0 || p >= P || sa.blocks[p] == null || sb.blocks[q] == null) continue;
                    any = true;
                    float[] A = sa.blocks[p], B = sb.blocks[q];
                    if (chip) {
                        ChipDsp.mac(cur, A, B, 2 * BLOCK);
                        continue;
                    }
                    cur[0] += A[0] * B[0];
                    cur[1] += A[1] * B[1];
                    for (int i = 2; i < 2 * BLOCK; i += 2) {
                        float ar = A[i], ai = A[i + 1], br = B[i], bi = B[i + 1];
                        cur[i] += ar * br + ai * bi;
                        cur[i + 1] += ai * br - ar * bi;
                    }
                }
                if (any) fft.inverse(cur);
            }
            // emit c[dL + s], s in [0, L): positive part of C_d (prev) plus negative part of C_{d+1} (cur)
            if (chip) {
                float[] pv = havePrev ? prev : null, cu = any ? cur : null;
                if (fastQ8) ChipDsp.scanBytes(d, BLOCK, ip, dp, aq, bq, pv, cu, hist, histRaw, binV, binRaw, binK);
                else ChipDsp.scanFloats(d, BLOCK, ip, dp, af, bf, pv, cu, hist, histRaw, binV, binRaw, binK);
            } else if (d >= -(Q - 1) - 1) {
                long base = (long) d * BLOCK;
                for (int s = 0; s < BLOCK; s++) {
                    long kl = base + s;
                    if (kl < kMin) continue;
                    if (kl > kMax) break;
                    int kk = (int) kl;
                    int l2 = Math.max(0, kk), h2 = Math.min(na, nb + kk);
                    int bl = l2 - kk, bh = h2 - kk;
                    if (fastFloat) {
                        while (aHi < h2) { float v = af[aHi++]; ex += (double) v * v; }
                        while (aLo < l2) { float v = af[aLo++]; ex -= (double) v * v; }
                        while (bLo > bl) { float v = bf[--bLo]; ey += (double) v * v; }
                        while (bHi < bh) { float v = bf[bHi++]; ey += (double) v * v; }
                        while (bHi > bh) { float v = bf[--bHi]; ey -= (double) v * v; }
                        while (bLo < bl) { float v = bf[bLo++]; ey -= (double) v * v; }
                    } else if (fastQ8) {
                        while (aHi < h2) { int v = aq[aHi++]; ex += (v * v) * aStep2; }
                        while (aLo < l2) { int v = aq[aLo++]; ex -= (v * v) * aStep2; }
                        while (bLo > bl) { int v = bq[--bLo]; ey += (v * v) * bStep2; }
                        while (bHi < bh) { int v = bq[bHi++]; ey += (v * v) * bStep2; }
                        while (bHi > bh) { int v = bq[--bHi]; ey -= (v * v) * bStep2; }
                        while (bLo < bl) { int v = bq[bLo++]; ey -= (v * v) * bStep2; }
                    } else {
                        while (aHi < h2) { float v = atm(sa, aHi++); ex += (double) v * v; }
                        while (aLo < l2) { float v = atm(sa, aLo++); ex -= (double) v * v; }
                        while (bLo > bl) { float v = atm(sb, --bLo); ey += (double) v * v; }
                        while (bHi < bh) { float v = atm(sb, bHi++); ey += (double) v * v; }
                        while (bHi > bh) { float v = atm(sb, --bHi); ey -= (double) v * v; }
                        while (bLo < bl) { float v = atm(sb, bLo++); ey -= (double) v * v; }
                    }
                    double c = (havePrev ? prev[s] : 0f) + (any ? cur[BLOCK + s] : 0f);
                    double ncc = c / Math.sqrt(Math.max(ex, 0) * Math.max(ey, 0) + 1e-9);
                    double score = ncc * Math.sqrt((h2 - l2) * invMaxOv);
                    int hbS = (int) (Math.abs(score) * HIST);
                    hist[hbS > HIST ? HIST : hbS]++;
                    int hbR = (int) (Math.abs(ncc) * HIST);
                    histRaw[hbR > HIST ? HIST : hbR]++;
                    int bin = (kk - kMin) / PEAK_BIN;
                    if (score > binV[bin]) {
                        binV[bin] = (float) score;
                        binRaw[bin] = (float) ncc;
                        binK[bin] = kk;
                    }
                }
            }
            havePrev = any;
            if (any) {
                float[] tmp = cur;
                cur = prev;
                prev = tmp;
            }
        }
        // median of |score| for bar; median of raw |ncc| for exported Lag.noise
        long half = (nk + 1) / 2;
        double noiseScore = medianHist(hist, half);
        double noiseRaw = medianHist(histRaw, half);
        double bar = Math.max(0.012, 8.0 * noiseScore);
        List<Lag> res = new ArrayList<>();
        for (int t = 0; t < k; t++) {
            int best = 0;
            for (int i = 1; i < nbins; i++) if (binV[i] > binV[best]) best = i;
            if (binV[best] < bar) break;
            int kk = binK[best];
            res.add(new Lag(kk, binRaw[best], noiseRaw, noiseScore));
            for (int i = 0; i < nbins; i++) if (binV[i] > -2f && Math.abs(binK[i] - kk) <= SEP) binV[i] = -2f;
        }
        return res.toArray(new Lag[0]);
    }

    private static double medianHist(int[] hist, long half) {
        long seen = 0;
        for (int i = 0; i <= HIST; i++) {
            seen += hist[i];
            if (seen >= half) return (i + 0.5) / HIST;
        }
        return 0;
    }

    /** Every run of 0.1 s windows at NCC >= 0.5 at lag k, gaps up to 0.6 s bridged, at least 4 s long. */
    public static List<Stretch> stretches(Track x, Track y, int k) {
        return stretches(x, y, k, THR, GAP, MIN_STRETCH, THR);
    }

    /** As above with explicit thresholds (landmark tier): windows at NCC >= thr bridge gaps of
     * gapHops hops, runs of at least minSec; edges then trim inward to the first/last window at
     * NCC >= edgeThr so chance collisions past the music cannot stretch the span into story. */
    public static List<Stretch> stretches(Track x, Track y, int k, double thr, int gapHops, double minSec, double edgeThr) {
        List<Stretch> res = new ArrayList<>();
        int lo = Math.max(0, k), hi = Math.min(x.n, y.n + k), n = hi - lo;
        if (n < 2 * WIN) return res;
        int m = (n - WIN + HOP - 1) / HOP;
        int chunks = m + WIN / HOP;
        double[] cp = new double[chunks], cx = new double[chunks], cy = new double[chunks];
        if (x.q8 != null && y.q8 != null) {
            byte[] qx = x.q8, qy = y.q8;
            double sxy = (double) x.step * y.step;
            double sxx = (double) x.step * x.step;
            double syy = (double) y.step * y.step;
            int yBase = lo - k;
            if (3 * chunks >= ChipDsp.PINNED_BYTES / 4 && ChipDsp.on()) {
                int[] sums = new int[3 * chunks];
                ChipDsp.hopSums(qx, lo, qy, yBase, n, HOP, chunks, sums);
                for (int c = 0; c < chunks; c++) {
                    cp[c] = sums[3 * c] * sxy; cx[c] = sums[3 * c + 1] * sxx; cy[c] = sums[3 * c + 2] * syy;
                }
            } else for (int c = 0, i = 0; c < chunks; c++) {
                int p = 0, a = 0, b = 0; // max 100 * 127 * 127 = 1.61M, well inside int32
                for (int e = Math.min(n, i + HOP); i < e; i++) {
                    int xs = qx[lo + i], ys = qy[yBase + i];
                    p += xs * ys;
                    a += xs * xs;
                    b += ys * ys;
                }
                cp[c] = p * sxy; cx[c] = a * sxx; cy[c] = b * syy;
            }
        } else {
            for (int c = 0, i = 0; c < chunks; c++) {
                double p = 0, a = 0, b = 0;
                for (int e = Math.min(n, i + HOP); i < e; i++) {
                    double xs = x.at(lo + i), ys = y.at(lo - k + i);
                    p += xs * ys;
                    a += xs * xs;
                    b += ys * ys;
                }
                cp[c] = p; cx[c] = a; cy[c] = b;
            }
        }
        double[] ncc = new double[m], ex = new double[m], ey = new double[m];
        int w = WIN / HOP;
        int np = 0;
        for (int i = 0; i < m; i++) {
            double p = 0, a = 0, b = 0;
            for (int j = i; j < i + w; j++) { p += cp[j]; a += cx[j]; b += cy[j]; }
            ncc[i] = p / Math.sqrt(a * b + 1e-12);
            ex[i] = a;
            ey[i] = b;
            if (a > 0) np++;
        }
        double[] pos = new double[np];
        for (int i = 0, j = 0; i < m; i++) if (ex[i] > 0) pos[j++] = ex[i];
        Arrays.sort(pos);
        double floor = np == 0 ? 0 : 1e-4 * (np % 2 == 1 ? pos[np / 2] : 0.5 * (pos[np / 2 - 1] + pos[np / 2]));
        boolean[] match = new boolean[m];
        for (int i = 0; i < m; i++) {
            boolean live = ex[i] > floor && ey[i] > floor;
            if (!live) ncc[i] = -1.0;
            match[i] = ncc[i] >= thr;
        }
        double h = HOP / (double) Track.SR;
        double c0 = (lo + WIN / 2.0) / Track.SR;
        int i = 0;
        while (i < m) {
            if (!match[i]) { i++; continue; }
            int j = i, last = i, cnt = 0;
            while (j < m && j - last <= gapHops) {
                if (match[j]) { last = j; cnt++; }
                j++;
            }
            int iE = i, lastE = last;
            while (iE <= lastE && ncc[iE] < edgeThr) iE++;
            while (lastE >= iE && ncc[lastE] < edgeThr) lastE--;
            double s, e;
            boolean cs = iE == 0, ce = lastE == m - 1;
            if (iE > lastE) { s = 1; e = 0; }
            else if (cs) s = c0;
            else {
                double n0 = ncc[iE - 1], n1 = ncc[iE];
                double f = n1 != n0 ? (edgeThr - n0) / (n1 - n0) : 0.0;
                s = c0 + (iE - 1) * h + f * h;
            }
            if (iE > lastE) e = 0;
            else if (ce) e = c0 + lastE * h;
            else {
                double n0 = ncc[lastE], n1 = ncc[lastE + 1];
                double f = n0 != n1 ? (n0 - edgeThr) / (n0 - n1) : 0.0;
                e = c0 + lastE * h + f * h;
            }
            if (e - s >= minSec) {
                int i0 = Math.max((int) Math.round(s * Track.SR) - lo, 0), i1 = Math.min((int) Math.round(e * Track.SR) - lo, n);
                double p, a, b;
                if (x.q8 != null && y.q8 != null) {
                    byte[] qx = x.q8, qy = y.q8;
                    int yBase = lo - k;
                    long pl = 0, al = 0, bl = 0;
                    for (int cur = i0; cur < i1; ) {
                        int end = Math.min(i1, cur + 65536);
                        int pi = 0, ai = 0, bi = 0;
                        for (int t = cur; t < end; t++) {
                            int xs = qx[lo + t], ys = qy[yBase + t];
                            pi += xs * ys; ai += xs * xs; bi += ys * ys;
                        }
                        pl += pi; al += ai; bl += bi;
                        cur = end;
                    }
                    p = pl * (double) x.step * y.step;
                    a = al * (double) x.step * x.step;
                    b = bl * (double) y.step * y.step;
                } else {
                    p = 0; a = 0; b = 0;
                    for (int t = i0; t < i1; t++) {
                        double xs = x.at(lo + t), ys = y.at(lo - k + t);
                        p += xs * ys;
                        a += xs * xs;
                        b += ys * ys;
                    }
                }
                Stretch st = new Stretch();
                st.start = s + x.offset;
                st.end = e + x.offset;
                st.ncc = p / Math.sqrt(a * b + 1e-12);
                int cntE = 0;
                for (int q = iE; q <= lastE; q++) if (match[q]) cntE++;
                st.density = cntE * h / Math.max(e - s, 1e-9);
                cnt = cntE;
                double[] wq = new double[Math.max(0, lastE - iE + 1)];
                for (int q = 0; q < wq.length; q++) wq[q] = ncc[iE + q];
                Arrays.sort(wq);
                st.q75 = wq.length == 0 ? 0 : wq[(int) Math.min(wq.length - 1, (long) (0.75 * wq.length))];
                st.clipStart = cs;
                st.clipEnd = ce;
                st.lag = k;
                st.windows = cnt;
                res.add(st);
            }
            i = last + 1;
        }
        return res;
    }

    /** Waveform stats over one span at lag k: {whole-span ncc, share of 0.1 s windows at
     * NCC >= thr, 75th-percentile window NCC}. Same windows as stretches(). */
    public static double[] stats(Track x, Track y, int k, double s, double e, double thr) {
        int lo = Math.max(0, k);
        int i0 = Math.max(0, (int) Math.round(s * Track.SR) - lo), i1 = Math.min(Math.min(x.n, y.n + k) - lo, (int) Math.round(e * Track.SR) - lo);
        if (i1 - i0 < 2 * WIN) return new double[]{0, 0, 0};
        double p = 0, a = 0, b = 0;
        for (int t = i0; t < i1; t++) {
            double xs = x.at(lo + t), ys = y.at(lo - k + t);
            p += xs * ys; a += xs * xs; b += ys * ys;
        }
        int m = (i1 - i0 - WIN) / HOP + 1, cnt = 0;
        double[] wq = new double[m];
        for (int i = 0; i < m; i++) {
            double wp = 0, wa = 0, wb = 0;
            for (int t = i0 + i * HOP, te = t + WIN; t < te; t++) {
                double xs = x.at(lo + t), ys = y.at(lo - k + t);
                wp += xs * ys; wa += xs * xs; wb += ys * ys;
            }
            wq[i] = wp / Math.sqrt(wa * wb + 1e-12);
            if (wq[i] >= thr) cnt++;
        }
        Arrays.sort(wq);
        return new double[]{p / Math.sqrt(a * b + 1e-12), cnt / (double) m, wq[(int) Math.min(m - 1, (long) (0.75 * m))]};
    }
}

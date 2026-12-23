package app.tikkamasalla.stremio.oneahead;

import java.util.HashMap;
import java.util.Map;

/**
 * One analysed audio window of an episode at 4 kHz: the band-limited signal with gain control (80-1500 Hz, 1 s sliding RMS),
 * held as int8, int16 or float, plus a coarse level track for edge checks. Times are file-clock seconds at {@link #offset}.
 */
public final class Track {
    public static final int SR = 4000;
    public static final int ENV_SAMPLES = 80;       // 20 ms
    private static final double BAND_LO = 80.0, BAND_HI = 1500.0;
    /** SP-306: fused zero-phase 8th-order Butterworth bandpass + 4 ms block sliding RMS/AGC (replaces 1M-pt FFT). */
    static final boolean SP306_FAST_PREP = true;
    private static final int AGC_BLOCK = 16; // 4 ms at 4 kHz
    private static final double Q1 = 0.541196100146197;   // 1 / (2 * cos(pi / 8))
    private static final double Q2 = 1.3065629648763766;  // 1 / (2 * cos(3 * pi / 8))
    private static final double[] H1 = biquad(BAND_LO, SR, Q1, true);
    private static final double[] H2 = biquad(BAND_LO, SR, Q2, true);
    private static final double[] L1 = biquad(BAND_HI, SR, Q1, false);
    private static final double[] L2 = biquad(BAND_HI, SR, Q2, false);

    private static double[] biquad(double fc, double fs, double q, boolean highPass) {
        double w0 = 2.0 * Math.PI * fc / fs;
        double c = Math.cos(w0), s = Math.sin(w0), a = s / (2.0 * q), a0 = 1.0 + a;
        double b0 = (highPass ? (1.0 + c) : (1.0 - c)) * 0.5 / a0;
        double b1 = (highPass ? -(1.0 + c) : (1.0 - c)) / a0;
        return new double[]{b0, b1, b0, -2.0 * c / a0, (1.0 - a) / a0};
    }

    public final double offset;
    public final int n;
    public final byte[] q8;
    final short[] q16;
    final float[] f;
    public final float step;
    /** Level per 20 ms in whole dB below full scale (0..127), computed before band-limiting and AGC. */
    public final byte[] env;
    /** Centre-channel energy fraction per 20 ms (0..127 = 0..1 of total channel energy), for
     * 5.1 mixes: dialogue drives it up ~7x over score (0.055 theme vs 0.38 dialogue).
     * Null when unavailable (stereo, unmeasured): callers fall back to the mono path. */
    public final byte[] cenv;

    /** Direct construction is public for the live-ear template packer (contiguous pre/core/post). */
    public Track(double offset, int n, byte[] q8, short[] q16, float[] f, float step, byte[] env, byte[] cenv) {
        this.offset = offset;
        this.n = n;
        this.q8 = q8;
        this.q16 = q16;
        this.f = f;
        this.step = step;
        this.env = env;
        this.cenv = cenv;
    }

    float at(int i) {
        if (q8 != null) return q8[i] * step;
        if (q16 != null) return q16[i] * step;
        return f[i];
    }

    /** Sample value at array index i. Public for the live-ear matcher (same as {@link #at}). */
    public float sampleAt(int i) {
        return at(i);
    }

    /** Quantizer step (q8/q16 to float). Public for live-ear template keys. */
    public float quantStep() {
        return step;
    }

    /**
     * Sub-window [fromSec, toSec) in array seconds. Keeps the file-clock offset, the
     * quantizer step and the matching level slice; the centre-energy sidecar is dropped
     * (callers re-attach it when they have it). Never throws: clamps to the array.
     */
    public Track slice(double fromSec, double toSec) {
        int a = (int) Math.max(0, Math.round(fromSec * SR));
        int b = (int) Math.min(n, Math.round(toSec * SR));
        if (b < a) b = a;
        int m = b - a;
        byte[] q8s = null;
        short[] q16s = null;
        float[] fs = null;
        if (q8 != null) {
            q8s = new byte[m];
            System.arraycopy(q8, a, q8s, 0, m);
        } else if (q16 != null) {
            q16s = new short[m];
            System.arraycopy(q16, a, q16s, 0, m);
        } else {
            fs = new float[m];
            System.arraycopy(f, a, fs, 0, m);
        }
        int ea = (int) Math.max(0, Math.floor(fromSec * SR / (double) ENV_SAMPLES));
        int eb = (int) Math.min(env.length, Math.ceil(toSec * SR / (double) ENV_SAMPLES));
        if (eb < ea) eb = ea;
        byte[] envs = new byte[eb - ea];
        System.arraycopy(env, ea, envs, 0, envs.length);
        return new Track(offset + a / (double) SR, m, q8s, q16s, fs, step, envs, null);
    }

    public int bits() {
        return q8 != null ? 8 : q16 != null ? 16 : 32;
    }

    public double end() {
        return offset + n / (double) SR;
    }

    /** Builds a window from 4 kHz PCM. bits is 8, 16, or 32 for float. pcm is not kept. */
    public static Track build(double offset, float[] pcm, int bits) {
        byte[] env = level(pcm);
        float[] p = bits < 0 ? pcm : prep(pcm); // bits < 0: pcm is already prepped, kept as float (cross-checks)
        return quantize(offset, p, env, bits);
    }

    /** Same track with centre-fraction levels attached (runtime only, never cached). */
    public Track withCenv(byte[] cenv) {
        return new Track(offset, n, q8, q16, f, step, env, cenv);
    }

    static Track quantize(double offset, float[] p, byte[] env, int bits) {
        int n = p.length;
        if (bits == 8) {
            float step = 4f / 127f;
            float inv = 127f / 4f;
            byte[] q = new byte[n];
            for (int i = 0; i < n; i++) {
                int v = Math.round(p[i] * inv);
                q[i] = (byte) (v > 127 ? 127 : v < -127 ? -127 : v);
            }
            return new Track(offset, n, q, null, null, step, env, null);
        }
        if (bits == 16) {
            float step = 8f / 32767f;
            float inv = 32767f / 8f;
            short[] q = new short[n];
            for (int i = 0; i < n; i++) {
                int v = Math.round(p[i] * inv);
                q[i] = (short) (v > 32767 ? 32767 : v < -32767 ? -32767 : v);
            }
            return new Track(offset, n, null, q, null, step, env, null);
        }
        return new Track(offset, n, null, null, p, 1f, env, null);
    }

    /** RMS level per 20 ms in whole dB below full scale. */
    static byte[] level(float[] x) {
        int m = x.length / ENV_SAMPLES;
        byte[] e = new byte[m];
        for (int i = 0; i < m; i++) {
            double s = 0;
            for (int j = i * ENV_SAMPLES, end = j + ENV_SAMPLES; j < end; j++) s += (double) x[j] * x[j];
            double db = 10.0 * Math.log10(s / ENV_SAMPLES + 1e-13);
            e[i] = (byte) Math.max(0, Math.min(127, (int) Math.round(-db)));
        }
        return e;
    }

    /**
     * FFT plans by size, kept across windows: the twiddle tables are pure functions of the size and the
     * transform keeps no state between calls, so one plan serves every window (and both build threads).
     * Recomputing them cost millions of trig calls per file for identical values.
     */
    private static final Map<Integer, Rfft> PLANS = new HashMap<>();

    static Rfft planFor(int nfft) {
        synchronized (PLANS) {
            Rfft f = PLANS.get(nfft);
            if (f == null) {
                if (PLANS.size() >= 4) PLANS.clear();
                f = new Rfft(nfft);
                PLANS.put(nfft, f);
            }
            return f;
        }
    }

    /**
     * SP-306: Zero mean, fused zero-phase 8th-order Butterworth band limit (80-1500 Hz), and 1 s
     * sliding RMS gain control at 4 ms block resolution (in-place AGC, ~0.998 NCC vs legacy FFT,
     * zero 1M-point FFT / 4 MB twiddle cache thrash).
     */
    public static float[] prep(float[] x) {
        int n = x.length;
        if (n == 0) return new float[0];
        double mean = 0;
        for (float v : x) mean += v;
        mean /= n;
        float[] z = new float[n];
        double h1b0 = H1[0], h1b1 = H1[1], h1b2 = H1[2], h1a1 = H1[3], h1a2 = H1[4];
        double h2b0 = H2[0], h2b1 = H2[1], h2b2 = H2[2], h2a1 = H2[3], h2a2 = H2[4];
        double l1b0 = L1[0], l1b1 = L1[1], l1b2 = L1[2], l1a1 = L1[3], l1a2 = L1[4];
        double l2b0 = L2[0], l2b1 = L2[1], l2b2 = L2[2], l2a1 = L2[3], l2a2 = L2[4];
        double h1z1 = 0, h1z2 = 0, h2z1 = 0, h2z2 = 0, l1z1 = 0, l1z2 = 0, l2z1 = 0, l2z2 = 0;
        for (int i = 0; i < n; i++) {
            double in = x[i] - mean;
            double y = h1b0 * in + h1z1; h1z1 = h1b1 * in - h1a1 * y + h1z2; h1z2 = h1b2 * in - h1a2 * y;
            double u = h2b0 * y  + h2z1; h2z1 = h2b1 * y  - h2a1 * u + h2z2; h2z2 = h2b2 * y  - h2a2 * u;
            double v = l1b0 * u  + l1z1; l1z1 = l1b1 * u  - l1a1 * v + l1z2; l1z2 = l1b2 * u  - l1a2 * v;
            double w = l2b0 * v  + l2z1; l2z1 = l2b1 * v  - l2a1 * w + l2z2; l2z2 = l2b2 * v  - l2a2 * w;
            z[i] = (float) w;
        }
        h1z1 = 0; h1z2 = 0; h2z1 = 0; h2z2 = 0; l1z1 = 0; l1z2 = 0; l2z1 = 0; l2z2 = 0;
        int nb = (n + AGC_BLOCK - 1) >>> 4;
        double[] blkE = new double[nb];
        for (int i = n - 1; i >= 0; i--) {
            double in = z[i];
            double y = h1b0 * in + h1z1; h1z1 = h1b1 * in - h1a1 * y + h1z2; h1z2 = h1b2 * in - h1a2 * y;
            double u = h2b0 * y  + h2z1; h2z1 = h2b1 * y  - h2a1 * u + h2z2; h2z2 = h2b2 * y  - h2a2 * u;
            double v = l1b0 * u  + l1z1; l1z1 = l1b1 * u  - l1a1 * v + l1z2; l1z2 = l1b2 * u  - l1a2 * v;
            double w = l2b0 * v  + l2z1; l2z1 = l2b1 * v  - l2a1 * w + l2z2; l2z2 = l2b2 * v  - l2a2 * w;
            float wf = (float) w;
            z[i] = wf;
            blkE[i >>> 4] += (double) wf * wf;
        }
        int wb = (SR / 2) / AGC_BLOCK;
        float[] bRms = new float[nb];
        double cur = 0;
        int b0 = 0, b1 = 0;
        for (int k = 0; k < nb; k++) {
            int lo = Math.max(0, k - wb), hi = Math.min(nb, k + wb);
            while (b1 < hi) cur += blkE[b1++];
            while (b0 < lo) cur -= blkE[b0++];
            int cnt = Math.min(n, hi << 4) - (lo << 4);
            bRms[k] = (float) Math.sqrt(cur > 0.0 ? cur / Math.max(cnt, 1) : 0.0);
        }
        double med = medianOf(bRms);
        float add = (float) (0.2 * (med + 1e-9));
        for (int k = 0; k < nb; k++) {
            float inv = 1.0f / (bRms[k] + add);
            int start = k << 4, end = Math.min(n, start + AGC_BLOCK);
            for (int i = start; i < end; i++) z[i] *= inv;
        }
        return z;
    }

    /**
     * The same median the sort produced, by selection instead of a full sort: the middle order
     * statistic (the pair around it for an even count) is the identical float value either way,
     * so the gain control that divides by it stays bit-identical. Works on a clone; env is kept.
     */
    static double medianOf(float[] env) {
        int n = env.length;
        if (n == 0) return 0;
        float[] s = env.clone();
        if (n % 2 == 1) return select(s, n / 2);
        float hi = select(s, n / 2);
        float lo = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < n / 2; i++) if (s[i] > lo) lo = s[i];
        return 0.5 * (lo + hi);
    }

    /** Puts the k-th smallest value (0-based, duplicates counted) at index k and returns it. */
    private static float select(float[] a, int k) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            // Median-of-three pivot keeps the partitions balanced on flat stretches.
            if (a[mid] < a[lo]) swap(a, lo, mid);
            if (a[hi] < a[lo]) swap(a, lo, hi);
            if (a[hi] < a[mid]) swap(a, mid, hi);
            float pivot = a[mid];
            // Three-way partition: a flat stretch (many equal values) is settled in one pass.
            int lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            if (k < lt) hi = lt - 1;
            else if (k > gt) lo = gt + 1;
            else break;
        }
        return a[k];
    }

    private static void swap(float[] a, int i, int j) {
        float t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
}

package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.ChipDsp;

/**
 * In-place real FFT on float data with twiddles computed in double. Forward output is packed:
 * z[0]=X[0], z[1]=X[n/2], z[2k]=Re X[k], z[2k+1]=Im X[k]. inverse(forward(x)) == x.
 */
final class Rfft {
    final int n;
    private final int h;
    private final float[] wr, wi; // e^(-2 pi i k / n), k < n/2
    /** Base-4 digit-reversed permutation of h points (involution), or null when mixed4/rev2 is used. */
    private final int[] rev4;
    /** Disjoint cycles of mixed radix-2 + base-4 permutation for h = 2 * 4^m (n > 8192), -1 terminated per cycle. */
    private final int[] revCycles;
    /** True when h = 2 * 4^m (n > 8192): first stage is radix-2 (len=2), remaining stages are radix-4. */
    private final boolean mixed4;
    /**
     * sp77k: cached bit-reversal of h points for the radix-2 path (used for small odd powers of 2
     * n <= 8192 such as ChromaPrint's 4096-point FFT so Sp77kIdentitySelfTest stays bit-identical).
     */
    private final int[] rev2;

    /** SP-304: thread-safe cache of immutable Rfft plans up to 131072 points (<1.3 MB max). */
    private static final int CACHE_MAX_LOG2 = 17; // 2^17 = 131072
    private static final java.util.concurrent.atomic.AtomicReferenceArray<Rfft> SMALL_CACHE =
            new java.util.concurrent.atomic.AtomicReferenceArray<>(CACHE_MAX_LOG2 + 1);

    static Rfft of(int n) {
        if (n < 4 || (n & (n - 1)) != 0) throw new IllegalArgumentException("size " + n);
        int log2 = Integer.numberOfTrailingZeros(n);
        if (log2 > CACHE_MAX_LOG2) return new Rfft(n);
        Rfft f = SMALL_CACHE.get(log2);
        if (f != null) return f;
        synchronized (SMALL_CACHE) {
            f = SMALL_CACHE.get(log2);
            if (f == null) {
                f = new Rfft(n);
                SMALL_CACHE.set(log2, f);
            }
            return f;
        }
    }

    Rfft(int n) {
        if (n < 4 || (n & (n - 1)) != 0) throw new IllegalArgumentException("size " + n);
        this.n = n;
        h = n / 2;
        wr = new float[h];
        wi = new float[h];
        for (int k = 0; k < h; k++) {
            double a = -2.0 * Math.PI * k / n;
            wr[k] = (float) Math.cos(a);
            wi[k] = (float) Math.sin(a);
        }
        if (isPow4(h)) {
            rev4 = revBase4(h);
            revCycles = null;
            mixed4 = false;
            rev2 = null;
        } else if (n > 8192 && isPow4(h >> 1)) {
            // SP-302: large odd powers of 2 (e.g. n=1048576 for 240 s Track.build) take 1 radix-2 + radix-4
            rev4 = null;
            revCycles = packCycles(revMixed4(h));
            mixed4 = true;
            rev2 = null;
        } else {
            rev4 = null;
            revCycles = null;
            mixed4 = false;
            rev2 = revBit2(h);
            logRev2Once(n);
        }
    }

    /** One sp77k line per JVM, proving the cached-reversal path was constructed. */
    private static boolean rev2Logged;

    private static void logRev2Once(int n) {
        if (!rev2Logged) {
            rev2Logged = true;
            System.out.println("sp77k rfft cached bit-reversal n=" + n);
        }
    }

    private static boolean isPow4(int v) {
        return v >= 4 && (v & (v - 1)) == 0 && v % 3 == 1;
    }

    private static int[] revBase4(int v) {
        int m = 0;
        for (int t = v; t > 1; t >>= 2) m++;
        int[] r = new int[v];
        for (int i = 0; i < v; i++) {
            int x = i, y = 0;
            for (int d = 0; d < m; d++) {
                y = (y << 2) | (x & 3);
                x >>= 2;
            }
            r[i] = y;
        }
        return r;
    }

    /** Digit reversal for h = 2 * 4^m: m base-4 digits from LSB, then 1 final MSB bit (initial radix-2 stage). */
    private static int[] revMixed4(int v) {
        int m = 0;
        for (int t = v >> 1; t > 1; t >>= 2) m++;
        int[] r = new int[v];
        for (int i = 0; i < v; i++) {
            int x = i, y = 0;
            for (int d = 0; d < m; d++) {
                y = (y << 2) | (x & 3);
                x >>= 2;
            }
            r[i] = (y << 1) | (x & 1);
        }
        return r;
    }

    /**
     * Packs non-trivial disjoint cycles of permutation {@code perm} (where {@code dst[perm[i]] = src[i]})
     * into a compact flat array: each cycle is stored in reverse order [c_{L-1}, ..., c_0, -1] with
     * pre-doubled complex offsets (2*idx) so in-place application uses zero allocation and minimal writes.
     */
    private static int[] packCycles(int[] perm) {
        int v = perm.length;
        boolean[] seen = new boolean[v];
        int[] tmp = new int[v + (v >> 1) + 4];
        int len = 0;
        int[] cyc = new int[64];
        for (int i = 0; i < v; i++) {
            if (seen[i] || perm[i] == i) {
                seen[i] = true;
                continue;
            }
            int k = 0, cur = i;
            while (!seen[cur]) {
                seen[cur] = true;
                if (k == cyc.length) cyc = java.util.Arrays.copyOf(cyc, cyc.length * 2);
                cyc[k++] = cur << 1;
                cur = perm[cur];
            }
            if (len + k + 1 > tmp.length) tmp = java.util.Arrays.copyOf(tmp, Math.max(tmp.length * 2, len + k + 1));
            for (int j = k - 1; j >= 0; j--) tmp[len++] = cyc[j];
            tmp[len++] = -1;
        }
        return java.util.Arrays.copyOf(tmp, len);
    }

    private static int[] revBit2(int v) {
        int[] r = new int[v];
        for (int i = 1, j = 0; i < v; i++) {
            int bit = v >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j |= bit;
            r[i] = j;
        }
        return r;
    }

    static int nextPow2(int v) {
        int m = 4;
        while (m < v) m <<= 1;
        return m;
    }

    /** SPEED-2: sizes the native transform takes: a digit reversal by fours and arrays that never move (12 KB and more). */
    private boolean chip() {
        return rev4 != null && n >= 8192 && ChipDsp.on();
    }

    private volatile float[] chipTw;

    /** The stages' twiddles from the second stage on, six groups of four columns each, by the expressions of the Java stages. */
    float[] chipTwiddles() {
        float[] tw = chipTw;
        if (tw != null) return tw;
        int len = 0;
        for (int l = 4; 4 * l <= h; l *= 4) len += 6 * l;
        tw = new float[len];
        int at = 0;
        for (int l = 4; 4 * l <= h; l *= 4) {
            double a = -1.0 * 2.0 * Math.PI / (4 * l);
            float cw = (float) Math.cos(a), sw = (float) Math.sin(a), c1 = 1f, s1 = 0f;
            for (int j = 0, step = n / (4 * l); j < l; j++) {
                float c2, s2, c3, s3;
                if (n <= 8192) {
                    c2 = c1 * c1 - s1 * s1; s2 = 2 * c1 * s1;
                    c3 = c1 * c2 - s1 * s2; s3 = s1 * c2 + c1 * s2;
                } else {
                    c1 = wr[j * step]; s1 = wi[j * step];
                    c2 = wr[2 * j * step]; s2 = wi[2 * j * step];
                    c3 = c1 * c2 - s1 * s2; s3 = c1 * s2 + s1 * c2;
                }
                int o = at + (j >> 2) * 24 + (j & 3);
                tw[o] = c1; tw[o + 4] = s1; tw[o + 8] = c2; tw[o + 12] = s2; tw[o + 16] = c3; tw[o + 20] = s3;
                if (n <= 8192) {
                    float t = c1 * cw - s1 * sw;
                    s1 = c1 * sw + s1 * cw;
                    c1 = t;
                }
            }
            at += 6 * l;
        }
        chipTw = tw;
        return tw;
    }

    /** Power spectra of {@code count} windowed frames of sig ({@link ChipDsp#powers}); only the 512-point plan has them. */
    void chipPowers(float[] sig, int at, int hop, int count, float[] window, int binLo, int binHi, float[] out) {
        ChipDsp.powers(sig, at, hop, count, window, h, rev4, chipTwiddles(), wr, wi, binLo, binHi, h + 1, out);
    }

    void forward(float[] z) {
        if (chip()) {
            ChipDsp.fft(z, h, rev4, chipTwiddles(), wr, wi, false, n <= 8192);
            return;
        }
        cfft(z, false);
        float r0 = z[0], i0 = z[1];
        z[0] = r0 + i0;
        z[1] = r0 - i0;
        for (int k = 1; k <= h / 2; k++) {
            int j = h - k, ka = 2 * k, ja = 2 * j;
            float zr = z[ka], zi = z[ka + 1], yr = z[ja], yi = z[ja + 1];
            float er = 0.5f * (zr + yr), ei = 0.5f * (zi - yi);
            float or = 0.5f * (zi + yi), oi = 0.5f * (yr - zr);
            float tr = or * wr[k] - oi * wi[k], ti = or * wi[k] + oi * wr[k];
            z[ka] = er + tr;
            z[ka + 1] = ei + ti;
            z[ja] = er - tr;
            z[ja + 1] = ti - ei;
        }
    }

    void inverse(float[] z) {
        if (chip()) {
            ChipDsp.fft(z, h, rev4, chipTwiddles(), wr, wi, true, n <= 8192);
            return;
        }
        float a0 = z[0], a1 = z[1];
        z[0] = 0.5f * (a0 + a1);
        z[1] = 0.5f * (a0 - a1);
        for (int k = 1; k <= h / 2; k++) {
            int j = h - k, ka = 2 * k, ja = 2 * j;
            float xr = z[ka], xi = z[ka + 1], yr = z[ja], yi = -z[ja + 1];
            float er = 0.5f * (xr + yr), ei = 0.5f * (xi + yi);
            float dr = 0.5f * (xr - yr), di = 0.5f * (xi - yi);
            float or = dr * wr[k] + di * wi[k], oi = di * wr[k] - dr * wi[k];
            z[ka] = er - oi;
            z[ka + 1] = ei + or;
            z[ja] = er + oi;
            z[ja + 1] = or - ei;
        }
        cfft(z, true);
        float s = 1.0f / h;
        for (int i = 0; i < n; i++) z[i] *= s;
    }

    private void cfft(float[] z, boolean inverse) {
        if (rev4 != null || revCycles != null) {
            if (n <= 8192) cfft4ExactSmall(z, inverse);
            else cfft4CacheFriendly(z, inverse);
            return;
        }
        for (int i = 0; i < h; i++) {
            int j = rev2[i];
            if (i < j) {
                float t = z[2 * i]; z[2 * i] = z[2 * j]; z[2 * j] = t;
                t = z[2 * i + 1]; z[2 * i + 1] = z[2 * j + 1]; z[2 * j + 1] = t;
            }
        }
        float sign = inverse ? -1f : 1f;
        for (int len = 2; len <= h; len <<= 1) {
            int half = len >> 1, step = n / len;
            for (int i = 0; i < h; i += len) {
                for (int m = 0, t = 0; m < half; m++, t += step) {
                    float cr = wr[t], ci = sign * wi[t];
                    int a = 2 * (i + m), b = a + len;
                    float vr = z[b] * cr - z[b + 1] * ci, vi = z[b] * ci + z[b + 1] * cr;
                    z[b] = z[a] - vr;
                    z[b + 1] = z[a + 1] - vi;
                    z[a] += vr;
                    z[a + 1] += vi;
                }
            }
        }
    }

    /**
     * Exact pre-SP-302 radix-4 arithmetic for small sizes (n <= 8192) so Sp77kIdentitySelfTest
     * remains bit-identical.
     */
    private void cfft4ExactSmall(float[] z, boolean inverse) {
        int n4 = h;
        for (int i = 0; i < n4; i++) {
            int j = rev4[i];
            if (i < j) {
                float t = z[2 * i]; z[2 * i] = z[2 * j]; z[2 * j] = t;
                t = z[2 * i + 1]; z[2 * i + 1] = z[2 * j + 1]; z[2 * j + 1] = t;
            }
        }
        float sign = inverse ? 1f : -1f;
        for (int len = 4, l = 1; len <= n4; len *= 4, l *= 4) {
            double a = sign * 2.0 * Math.PI / len;
            float cw = (float) Math.cos(a), sw = (float) Math.sin(a);
            float c1 = 1f, s1 = 0f;
            for (int j = 0; j < l; j++) {
                float c2 = c1 * c1 - s1 * s1, s2 = 2 * c1 * s1;
                float c3 = c1 * c2 - s1 * s2, s3 = s1 * c2 + c1 * s2;
                for (int i = j; i < n4; i += len) {
                    int a0 = 2 * i, b0 = 2 * (i + l), c0 = 2 * (i + 2 * l), d0 = 2 * (i + 3 * l);
                    float ar = z[a0], ai = z[a0 + 1];
                    float br = z[b0], bi = z[b0 + 1];
                    float cr = z[c0], ci = z[c0 + 1];
                    float dr = z[d0], di = z[d0 + 1];
                    float bwr = br * c1 - bi * s1, bwi = br * s1 + bi * c1;
                    float cwr = cr * c2 - ci * s2, cwi = cr * s2 + ci * c2;
                    float dwr = dr * c3 - di * s3, dwi = dr * s3 + di * c3;
                    float y0r = ar + bwr + cwr + dwr, y0i = ai + bwi + cwi + dwi;
                    float y2r = ar - bwr + cwr - dwr, y2i = ai - bwi + cwi - dwi;
                    float y1r, y1i, y3r, y3i;
                    if (!inverse) {
                        y1r = ar + bwi - cwr - dwi;
                        y1i = ai - bwr - cwi + dwr;
                        y3r = ar - bwi - cwr + dwi;
                        y3i = ai + bwr - cwi - dwr;
                    } else {
                        y1r = ar - bwi - cwr + dwi;
                        y1i = ai + bwr - cwi - dwr;
                        y3r = ar + bwi - cwr - dwi;
                        y3i = ai - bwr - cwi + dwr;
                    }
                    z[a0] = y0r; z[a0 + 1] = y0i;
                    z[b0] = y1r; z[b0 + 1] = y1i;
                    z[c0] = y2r; z[c0 + 1] = y2i;
                    z[d0] = y3r; z[d0 + 1] = y3i;
                }
                float t = c1 * cw - s1 * sw;
                s1 = c1 * sw + s1 * cw;
                c1 = t;
            }
        }
    }

    /**
     * SP-302 cache-friendly block-ordered radix-4 (and mixed radix-2 + radix-4 for large odd
     * powers of 2 such as n = 1,048,576): outer loop walks contiguous len-element blocks so stages
     * up to L1/L2 stay cache-resident, and reads exact double-precision twiddles directly from wr/wi
     * (no trig recurrence drift or extra complex multiplies).
     */
    private void cfft4CacheFriendly(float[] z, boolean inverse) {
        final int n4 = h;
        if (revCycles != null) {
            final int[] cyc = revCycles;
            int idx = 0, clen = cyc.length;
            while (idx < clen) {
                int first = cyc[idx++];
                float tr = z[first], ti = z[first + 1];
                int dst = first;
                int next = cyc[idx++];
                while (next >= 0) {
                    z[dst] = z[next];
                    z[dst + 1] = z[next + 1];
                    dst = next;
                    next = cyc[idx++];
                }
                z[dst] = tr;
                z[dst + 1] = ti;
            }
        } else {
            final int[] rev = rev4;
            for (int i = 0; i < n4; i++) {
                int j = rev[i];
                if (i < j) {
                    int ii = i << 1, jj = j << 1;
                    float t = z[ii]; z[ii] = z[jj]; z[jj] = t;
                    t = z[ii + 1]; z[ii + 1] = z[jj + 1]; z[jj + 1] = t;
                }
            }
        }
        int len = 4, l = 1;
        if (mixed4) {
            // Initial twiddle-free radix-2 stage (len = 2)
            for (int a0 = 0; a0 < n; a0 += 4) {
                float ar = z[a0], ai = z[a0 + 1], br = z[a0 + 2], bi = z[a0 + 3];
                z[a0] = ar + br;
                z[a0 + 1] = ai + bi;
                z[a0 + 2] = ar - br;
                z[a0 + 3] = ai - bi;
            }
            len = 8;
            l = 2;
        }
        final float[] twr = wr, twi = wi;
        for (; len <= n4; len <<= 2, l <<= 2) {
            final int step = n / len;
            final int l2 = l << 1, l4 = l << 2, l6 = l2 + l4;
            final int len2 = len << 1;
            if (!inverse) {
                for (int base = 0; base < n; base += len2) {
                    // j = 0: twiddles are (1, 0)
                    {
                        int a0 = base, b0 = a0 + l2, c0 = a0 + l4, d0 = a0 + l6;
                        float ar = z[a0], ai = z[a0 + 1], br = z[b0], bi = z[b0 + 1];
                        float cr = z[c0], ci = z[c0 + 1], dr = z[d0], di = z[d0 + 1];
                        float acR = ar + cr, acI = ai + ci, bdR = br + dr, bdI = bi + di;
                        float amcR = ar - cr, amcI = ai - ci, bmdR = br - dr, bmdI = bi - di;
                        z[a0] = acR + bdR; z[a0 + 1] = acI + bdI;
                        z[c0] = acR - bdR; z[c0 + 1] = acI - bdI;
                        z[b0] = amcR + bmdI; z[b0 + 1] = amcI - bmdR;
                        z[d0] = amcR - bmdI; z[d0 + 1] = amcI + bmdR;
                    }
                    for (int j = 1, t1 = step; j < l; j++, t1 += step) {
                        int t2 = t1 << 1;
                        float c1 = twr[t1], s1 = twi[t1];
                        float c2 = twr[t2], s2 = twi[t2];
                        float c3 = c1 * c2 - s1 * s2, s3 = c1 * s2 + s1 * c2;
                        int a0 = base + (j << 1), b0 = a0 + l2, c0 = a0 + l4, d0 = a0 + l6;
                        float ar = z[a0], ai = z[a0 + 1];
                        float br = z[b0], bi = z[b0 + 1];
                        float cr = z[c0], ci = z[c0 + 1];
                        float dr = z[d0], di = z[d0 + 1];
                        float bwr = br * c1 - bi * s1, bwi = br * s1 + bi * c1;
                        float cwr = cr * c2 - ci * s2, cwi = cr * s2 + ci * c2;
                        float dwr = dr * c3 - di * s3, dwi = dr * s3 + di * c3;
                        float acR = ar + cwr, acI = ai + cwi, bdR = bwr + dwr, bdI = bwi + dwi;
                        float amcR = ar - cwr, amcI = ai - cwi, bmdR = bwr - dwr, bmdI = bwi - dwi;
                        z[a0] = acR + bdR; z[a0 + 1] = acI + bdI;
                        z[c0] = acR - bdR; z[c0 + 1] = acI - bdI;
                        z[b0] = amcR + bmdI; z[b0 + 1] = amcI - bmdR;
                        z[d0] = amcR - bmdI; z[d0 + 1] = amcI + bmdR;
                    }
                }
            } else {
                for (int base = 0; base < n; base += len2) {
                    {
                        int a0 = base, b0 = a0 + l2, c0 = a0 + l4, d0 = a0 + l6;
                        float ar = z[a0], ai = z[a0 + 1], br = z[b0], bi = z[b0 + 1];
                        float cr = z[c0], ci = z[c0 + 1], dr = z[d0], di = z[d0 + 1];
                        float acR = ar + cr, acI = ai + ci, bdR = br + dr, bdI = bi + di;
                        float amcR = ar - cr, amcI = ai - ci, bmdR = br - dr, bmdI = bi - di;
                        z[a0] = acR + bdR; z[a0 + 1] = acI + bdI;
                        z[c0] = acR - bdR; z[c0 + 1] = acI - bdI;
                        z[b0] = amcR - bmdI; z[b0 + 1] = amcI + bmdR;
                        z[d0] = amcR + bmdI; z[d0 + 1] = amcI - bmdR;
                    }
                    for (int j = 1, t1 = step; j < l; j++, t1 += step) {
                        int t2 = t1 << 1;
                        float c1 = twr[t1], s1 = -twi[t1];
                        float c2 = twr[t2], s2 = -twi[t2];
                        float c3 = c1 * c2 - s1 * s2, s3 = c1 * s2 + s1 * c2;
                        int a0 = base + (j << 1), b0 = a0 + l2, c0 = a0 + l4, d0 = a0 + l6;
                        float ar = z[a0], ai = z[a0 + 1];
                        float br = z[b0], bi = z[b0 + 1];
                        float cr = z[c0], ci = z[c0 + 1];
                        float dr = z[d0], di = z[d0 + 1];
                        float bwr = br * c1 - bi * s1, bwi = br * s1 + bi * c1;
                        float cwr = cr * c2 - ci * s2, cwi = cr * s2 + ci * c2;
                        float dwr = dr * c3 - di * s3, dwi = dr * s3 + di * c3;
                        float acR = ar + cwr, acI = ai + cwi, bdR = bwr + dwr, bdI = bwi + dwi;
                        float amcR = ar - cwr, amcI = ai - cwi, bmdR = bwr - dwr, bmdI = bwi - dwi;
                        z[a0] = acR + bdR; z[a0 + 1] = acI + bdI;
                        z[c0] = acR - bdR; z[c0 + 1] = acI - bdI;
                        z[b0] = amcR - bmdI; z[b0 + 1] = amcI + bmdR;
                        z[d0] = amcR + bmdI; z[d0 + 1] = amcI - bmdR;
                    }
                }
            }
        }
    }
}

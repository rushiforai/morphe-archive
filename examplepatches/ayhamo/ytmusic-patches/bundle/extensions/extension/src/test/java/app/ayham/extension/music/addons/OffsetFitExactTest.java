package app.ayham.extension.music.addons;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Random;

import org.junit.Test;

/**
 * The meters' short cuts change no digit: each against the plain sum it stands for (every index
 * worked out on its own, bounds tested per sample), and silence(n) against n zeros added.
 */
public class OffsetFitExactTest {
    private static final int R = OffsetFit.FIT_RATE;

    private static float[] noise(int seed, int n, double amp) {
        Random r = new Random(seed);
        float[] x = new float[n];
        for (int i = 0; i < n; i++) x[i] = (float) (amp * (2 * r.nextDouble() - 1));
        return x;
    }

    private static int[] lengths(double rate) {
        int blk = (int) Math.round(0.4 * rate), hop = (int) Math.round(0.1 * rate);
        return new int[]{1, 20, 50, 178, 179, 500, blk - 1, blk, blk + hop, 3 * blk + 7};
    }

    // ---- loudness ----

    private static double loudness(float[] x, double rate) {
        double f0 = 1681.974450955533, G = 3.999843853973347, Q = 0.7071752369554196;
        double K = Math.tan((Math.PI * f0) / rate), Vh = Math.pow(10, G / 20), Vb = Math.pow(Vh, 0.4996667741545416);
        double a0 = 1 + K / Q + K * K;
        double[] s = {(Vh + (Vb * K) / Q + K * K) / a0, (2 * (K * K - Vh)) / a0, (Vh - (Vb * K) / Q + K * K) / a0,
                1, (2 * (K * K - 1)) / a0, (1 - K / Q + K * K) / a0};
        double hf0 = 38.13547087602444, hQ = 0.5003270373238773;
        double hK = Math.tan((Math.PI * hf0) / rate), d = 1 + hK / hQ + hK * hK;
        double[] h = {1, -2, 1, 1, (2 * (hK * hK - 1)) / d, (1 - hK / hQ + hK * hK) / d};
        int blk = (int) Math.round(0.4 * rate), hop = (int) Math.round(0.1 * rate);
        float[] weighted = new float[x.length];
        double sx1 = 0, sx2 = 0, sy1 = 0, sy2 = 0, hx1 = 0, hx2 = 0, hy1 = 0, hy2 = 0;
        double[] z = new double[x.length / hop + 1];
        int nz = 0;
        for (int n = 0; n < x.length; n++) {
            float v = x[n];
            double y = (s[0] * v + s[1] * sx1 + s[2] * sx2 - s[4] * sy1 - s[5] * sy2) / s[3];
            sx2 = sx1;
            sx1 = v;
            sy2 = sy1;
            sy1 = y;
            float o = (float) y;
            double k = (h[0] * o + h[1] * hx1 + h[2] * hx2 - h[4] * hy1 - h[5] * hy2) / h[3];
            hx2 = hx1;
            hx1 = o;
            hy2 = hy1;
            hy1 = k;
            weighted[n] = (float) k;
            int count = n + 1;
            if (count >= blk && (count - blk) % hop == 0) {
                double e = 0;
                for (int i = count - blk; i < count; i++) {
                    double q = weighted[i];
                    e += q * q;
                }
                z[nz++] = e / blk;
            }
        }
        double sum = 0;
        int n = 0;
        for (int i = 0; i < nz; i++) if (lufs(z[i]) > -70) {
            sum += z[i];
            n++;
        }
        if (n == 0) return Double.NEGATIVE_INFINITY;
        double rel = lufs(sum / n) - 10, gated = 0;
        int gn = 0;
        for (int i = 0; i < nz; i++) if (lufs(z[i]) > -70 && lufs(z[i]) > rel) {
            gated += z[i];
            gn++;
        }
        return lufs(gated / gn);
    }

    private static double lufs(double v) {
        return -0.691 + 10 * Math.log10(v);
    }

    @Test
    public void loudnessIsThePlainSum() {
        for (double rate : new double[]{22050, 48000})
            for (int n : lengths(rate)) {
                float[] x = noise(n, n, 0.5);
                assertEquals(rate + " Hz, " + n, loudness(x, rate), OffsetFit.integratedLufs(x, rate), 0);
            }
    }

    // ---- the 4 kHz stream ----

    private static float[] low(float[] x) {
        int W = OffsetFit.W, den = OffsetFit.LOW_DEN;
        double g = 2.0 * OffsetFit.FINE_CUTOFF / R;
        float[] out = new float[x.length];
        int nOut = 0;
        for (long n = 0; ; n++) {
            int p = (int) (n * OffsetFit.LOW_NUM % den);
            int first = p == 0 ? -W : -W + 1;
            long k0 = n * OffsetFit.LOW_NUM / den + first;
            if (k0 > x.length - 1) return Arrays.copyOf(out, nOut);
            double frac = (double) p / den, s = 0;
            for (int i = 0; i < W - first + 1; i++) {
                long k = k0 + i;
                if (k < 0 || k >= x.length) continue;
                double u = frac - (first + i), a = Math.PI * g * u, sinc = u == 0 ? 1 : Math.sin(a) / a;
                s += x[(int) k] * (g * sinc * (0.5 + 0.5 * Math.cos((Math.PI * u) / W)));
            }
            if (nOut == out.length) out = Arrays.copyOf(out, nOut * 2);
            out[nOut++] = (float) s;
        }
    }

    @Test
    public void theLowStreamIsThePlainSum() {
        for (int n : lengths(R)) {
            float[] x = noise(n, n, 0.5), want = low(x);
            // (silence past its end: no value more than expected)
            assertArrayEquals("" + n, Arrays.copyOf(want, want.length + 8), OffsetFit.Side.of(x).low(0, want.length + 8), 0f);
        }
    }

    // ---- true peak ----

    private static double truePeak(double aboveDb, float[]... channels) {
        double floor = OffsetFit.PeakMeter.FLOOR_DB, floorLin = Math.pow(10, floor / 20), step = 0.01;
        int bins = (int) Math.round((24 - floor) / step) + 1, H = 8;
        double[] binPeak = new double[bins];
        double peak = 0;
        for (float[] x : channels) {
            for (float v : x) peak = Math.max(peak, Math.abs(v));
            for (int j = 0; j + 1 < x.length; j++) {
                double trig = Math.max(Math.abs(x[j]), Math.abs(x[j + 1]));
                if (trig < floorLin) continue;
                double over = 0;
                for (int p = 1; p < 4; p++) {
                    double s = 0;
                    for (int m = -H + 1; m <= H; m++) {
                        double u = p / 4.0 - m, a = Math.PI * u;
                        float v = j + m < 0 || j + m >= x.length ? 0 : x[j + m];
                        s += v * ((Math.sin(a) / a) * (0.5 + 0.5 * Math.cos(a / H)));
                    }
                    over = Math.max(over, Math.abs(s));
                }
                int bin = (int) Math.min(bins - 1, Math.max(0, Math.floor((20 * Math.log10(trig) - floor) / step)));
                binPeak[bin] = Math.max(binPeak[bin], over);
            }
        }
        for (int b = (int) Math.max(0, Math.floor((aboveDb - floor) / step)); b < bins; b++) peak = Math.max(peak, binPeak[b]);
        return peak > 0 ? 20 * Math.log10(peak) : Double.NEGATIVE_INFINITY;
    }

    @Test
    public void theTruePeakIsThePlainSum() {
        for (double rate : new double[]{22050, 48000})
            for (int n : lengths(rate))
                for (double amp : new double[]{0.2, 0.7, 1}) {
                    float[] l = noise(n, n, amp), r = noise(n + 1, n, amp * 0.9);
                    OffsetFit.PeakMeter mono = OffsetFit.PeakMeter.of(l), stereo = OffsetFit.PeakMeter.of(l, r);
                    for (double above : new double[]{-10.5, -8, -4.5, 0}) {
                        String at = n + " samples, " + amp + ", over " + above;
                        assertEquals(at, truePeak(above, l), mono.truePeakDb(above), 0);
                        assertEquals(at + ", stereo", truePeak(above, l, r), stereo.truePeakDb(above), 0);
                    }
                }
    }

    // ---- silence ----

    @Test
    public void silenceIsZerosAdded() {
        float[] song = noise(7, 3 * R + 11, 0.5);
        for (int n : new int[]{0, 1, 220, 221, 2204, 2205, 8819, 8820, 8821, 11025, R * 7 + 3, R * 180}) {
            OffsetFit.Side added = new OffsetFit.Side(), told = new OffsetFit.Side();
            float[] zeros = new float[8192];
            for (int i = 0; i < n; i += zeros.length) added.add(zeros, 0, Math.min(zeros.length, n - i));
            told.silence(n);
            for (OffsetFit.Side s : new OffsetFit.Side[]{added, told}) {
                s.add(song, 0, song.length);
                s.finish();
            }
            int all = (int) (added.durationSec() * OffsetFit.FINE_RATE) + 100;
            assertEquals("" + n, added.durationSec(), told.durationSec(), 0);
            assertArrayEquals("" + n, added.rms(), told.rms(), 0f);
            assertArrayEquals("" + n, added.low(0, all), told.low(0, all), 0f);
            assertEquals("" + n, added.lufs(), told.lufs(), 0);
        }
    }

    @Test(expected = IllegalStateException.class)
    public void silenceOnlyBeforeTheAudio() {
        OffsetFit.Side s = new OffsetFit.Side();
        s.add(new float[]{0.1f}, 0, 1);
        s.silence(10);
    }
}

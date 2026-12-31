package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Random;

import org.junit.Test;

/** The low end and the loudness measured in one pass give the very numbers of one filtered copy per stage. */
public class EvidenceTest {
    private static final double[] RATES = {22050, 24000, 44100, 48000};
    private static final int[] LENGTHS = {0, 1, 7, 2204, 2205, 100003};

    /** Seeded noise, a sweep from 20 Hz up, and a signal clipped hard. */
    private static float[][] signals(int n, double sr) {
        Random r = new Random(3);
        float[] noise = new float[n], sweep = new float[n], clipped = new float[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            noise[i] = r.nextFloat() * 2 - 1;
            phase += 2 * Math.PI * (20 + 5000.0 * i / n) / sr;
            sweep[i] = (float) (0.8 * Math.sin(phase));
            clipped[i] = (float) Math.max(-1, Math.min(1, 4 * Math.sin(2 * Math.PI * 55 * i / sr) + noise[i]));
        }
        return new float[][]{noise, sweep, clipped};
    }

    private static float[] lowByCopies(float[] x, double sr) {
        float[] pre = KickLock.biquad(KickLock.biquad(x, true, 400, sr), true, 400, sr);
        int step = (int) Math.max(1, Math.round(sr / 2756.25));
        float[] low = new float[pre.length / step];
        for (int i = 0; i < low.length; i++) low[i] = pre[i * step];
        return low;
    }

    private static double[] loudnessByCopies(float[] x, double sr) {
        double K = Math.tan(Math.PI * 1681.974450955533 / sr);
        double Q1 = 0.7071752369554196, Vh = Math.pow(10, 3.999843853973347 / 20), Vb = Math.pow(Vh, 0.4996667741545416);
        double a0 = 1 + K / Q1 + K * K;
        float[] shelf = Evidence.kStage(x, (Vh + Vb * K / Q1 + K * K) / a0, 2 * (K * K - Vh) / a0, (Vh - Vb * K / Q1 + K * K) / a0,
                2 * (K * K - 1) / a0, (1 - K / Q1 + K * K) / a0);
        K = Math.tan(Math.PI * 38.13547087602444 / sr);
        double Q2 = 0.5003270373238773;
        a0 = 1 + K / Q2 + K * K;
        float[] z = Evidence.kStage(shelf, 1, -2, 1, 2 * (K * K - 1) / a0, (1 - K / Q2 + K * K) / a0);
        int n = (int) Math.round(Evidence.LOUDNESS_STEP * sr), count = z.length / n;
        if (count == 0) return null;
        double[] values = new double[count];
        for (int j = 0; j < count; j++) {
            double ss = 0;
            for (int k = j * n; k < (j + 1) * n; k++) ss += (double) z[k] * z[k];
            values[j] = Math.max(-120, Math.round(10 * Math.log10(ss / n + 1e-30) * 10) / 10.0);
        }
        return values;
    }

    @Test
    public void theLowCopyIsTheSongFilteredTwice() {
        for (double sr : RATES) for (int n : LENGTHS) for (float[] x : signals(n, sr)) {
            Evidence.Low l = Evidence.lowCopy(x, sr);
            assertArrayEquals(n + " at " + sr, lowByCopies(x, sr), l.low, 0f);
        }
    }

    @Test
    public void theLoudnessIsTheTwoStages() {
        for (double sr : RATES) for (int n : LENGTHS) for (float[] x : signals(n, sr)) {
            double[] want = loudnessByCopies(x, sr);
            Analysis.Curve got = Evidence.loudnessCurve(x, sr);
            if (want == null) {
                assertNull(got);
                continue;
            }
            assertArrayEquals(n + " at " + sr, want, got.values, 0);
            assertEquals(Evidence.LOUDNESS_STEP, got.step, 0);
        }
    }
}

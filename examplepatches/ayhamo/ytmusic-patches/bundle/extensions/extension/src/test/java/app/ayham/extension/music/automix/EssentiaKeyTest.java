package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.Random;

import org.junit.Test;

/** analysis-cases.md "The key [all]" (107d0f51): Essentia's KeyExtractor, ported. */
public class EssentiaKeyTest {
    /** Notes as A-relative semitones, each with its first 4 harmonics, 12 s at 44.1 kHz. */
    private static float[] chord(double... semis) {
        float[] x = new float[EssentiaKey.SR * 12];
        for (double s : semis) {
            double f = 220 * Math.pow(2, s / 12);
            for (int h = 1; h <= 4; h++)
                for (int i = 0; i < x.length; i++) x[i] += (float) (0.1 / h * Math.sin(2 * Math.PI * f * h * i / EssentiaKey.SR));
        }
        return x;
    }

    @Test
    public void aMajorTriadIsItsMajorKey() {
        float[] c = chord(3, 7, 10, 15);   // C E G C
        EssentiaKey.Key k = EssentiaKey.of(c, c.length);
        assertEquals("C major", k.name);
        assertTrue(k.strength > 0.5);
    }

    @Test
    public void aMinorTriadIsItsMinorKey() {
        float[] c = chord(0, 3, 7, 12);   // A C E A
        assertEquals("A minor", EssentiaKey.of(c, c.length).name);
        c = chord(9, 12, 16);   // F# A C#
        assertEquals("F# minor", EssentiaKey.of(c, c.length).name);
    }

    @Test
    public void silenceIsMinorAtZero() {
        float[] c = new float[EssentiaKey.SR * 3];
        EssentiaKey.Key k = EssentiaKey.of(c, c.length);
        assertEquals("A minor", k.name);
        assertEquals(0, k.strength, 1e-12);
    }

    /** The tables are used as they are, the correlation over σ = √Σ(x − x̄)². */
    @Test
    public void theProfileOfATableIsThatTableAtOne() {
        double[] maj = {1, 0, 0.42, 0, 0.53, 0.37, 0, 0.77, 0, 0.38, 0.21, 0.30};
        EssentiaKey.Key k = EssentiaKey.key(maj);
        assertEquals("A major", k.name);
        assertEquals(1, k.strength, 1e-9);
        double[] shifted = new double[12];
        for (int i = 0; i < 12; i++) shifted[(i + 3) % 12] = maj[i];
        assertEquals("C major", EssentiaKey.key(shifted).name);
    }

    @Test
    public void everyKeyNameMapsOntoTheWheel() {
        for (String n : EssentiaKey.NOTES)
            for (String m : new String[]{" major", " minor"}) assertTrue(n + m, BeatGrid.camelot(n + m, new Analysis()));
    }

    /** The fft with its turns worked out inside each block, as it was before they were kept. */
    private static void plainFft(double[] re, double[] im) {
        int n = re.length;
        for (int i = 1, j = 0; i < n; i++) {
            int b = n >> 1;
            for (; (j & b) != 0; b >>= 1) j ^= b;
            j ^= b;
            if (i < j) {
                double t = re[i];
                re[i] = re[j];
                re[j] = t;
                t = im[i];
                im[i] = im[j];
                im[j] = t;
            }
        }
        for (int len = 2; len <= n; len <<= 1) {
            double a = -2 * Math.PI / len, wr = Math.cos(a), wi = Math.sin(a);
            int h = len / 2;
            for (int i = 0; i < n; i += len) {
                double cr = 1, ci = 0;
                for (int k = 0; k < h; k++) {
                    double ur = re[i + k], ui = im[i + k];
                    double xr = re[i + k + h] * cr - im[i + k + h] * ci, xi = re[i + k + h] * ci + im[i + k + h] * cr;
                    re[i + k] = ur + xr;
                    im[i + k] = ui + xi;
                    re[i + k + h] = ur - xr;
                    im[i + k + h] = ui - xi;
                    double t = cr * wr - ci * wi;
                    ci = cr * wi + ci * wr;
                    cr = t;
                }
            }
        }
    }

    @Test
    public void theFftWithKeptTurnsGivesTheSameBits() {
        Random r = new Random(5);
        for (int n : new int[]{512, 1024, 4096, 8192}) {
            double[] re = new double[n], im = new double[n];
            for (int i = 0; i < n; i++) {
                re[i] = r.nextDouble() * 2 - 1;
                im[i] = r.nextDouble() * 2 - 1;
            }
            double[] re2 = re.clone(), im2 = im.clone();
            plainFft(re, im);
            EssentiaKey.fft(re2, im2);
            assertArrayEquals(re, re2, 0);
            assertArrayEquals(im, im2, 0);
        }
    }

    /** The key with every magnitude of the spectrum worked out. */
    private static EssentiaKey.Key wholeSpectrum(float[] x) {
        int N = EssentiaKey.N, frames = 0;
        double[] win = new double[N], acc = new double[12], re = new double[N], im = new double[N], mag = new double[N / 2 + 1];
        double sum = 0;
        for (int i = 0; i < N; i++) {
            win[i] = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / (N - 1));
            sum += win[i];
        }
        for (int i = 0; i < N; i++) win[i] *= 2 / sum;
        for (long start = -N / 2; ; start += EssentiaKey.HOP) {
            for (int k = 0; k < N; k++) {
                int j = (k + N / 2) % N;
                long s = start + j;
                re[k] = (s >= 0 && s < x.length ? x[(int) s] : 0) * win[j];
                im[k] = 0;
            }
            plainFft(re, im);
            for (int k = 0; k <= N / 2; k++) mag[k] = Math.hypot(re[k], im[k]);
            EssentiaKey.hpcp(EssentiaKey.whiten(mag, EssentiaKey.peaks(mag)), acc);
            frames++;
            if (start + N / 2 >= x.length) break;
        }
        double[] p = new double[12];
        double mx = 0;
        for (int k = 0; k < 12; k++) {
            p[k] = acc[k] / frames;
            mx = Math.max(mx, p[k]);
        }
        for (int k = 0; k < 12; k++) {
            p[k] = mx > 0 ? p[k] / mx : 0;
            if (p[k] < 0.2) p[k] = 0;
        }
        return EssentiaKey.key(p);
    }

    private static void same(EssentiaKey.Key want, EssentiaKey.Key got) {
        assertEquals(want.name, got.name);
        assertEquals(want.strength, got.strength, 0);
    }

    private static float[] noise(int n) {
        Random r = new Random(9);
        float[] x = new float[n];
        for (int i = 0; i < n; i++) x[i] = r.nextFloat() * 2 - 1;
        return x;
    }

    @Test
    public void theMagnitudesLeftOutChangeNothing() {
        float[] high = new float[EssentiaKey.SR * 3], click = new float[EssentiaKey.SR];
        for (int i = 0; i < high.length; i++) high[i] = (float) (0.5 * Math.sin(2 * Math.PI * 9000 * i / EssentiaKey.SR));
        click[EssentiaKey.N] = 1;
        float[] both = chord(0, 3, 7, 12);
        for (int i = 0; i < high.length; i++) both[i] += high[i];
        for (float[] x : new float[][]{chord(3, 7, 10, 15), noise(EssentiaKey.SR * 3), new float[EssentiaKey.SR], high, both, click})
            same(wholeSpectrum(x), EssentiaKey.of(x, x.length));
    }

    /** A song read in pieces (an odd length, one of them short: silence there) has the key of the whole array. */
    @Test
    public void aSongInPiecesHasTheKeyOfTheWhole() {
        final int piece = 44101, gap = 700;
        final float[] c = chord(0, 3, 7, 12), n = noise(c.length);
        for (int i = 0; i < c.length; i++) c[i] += 0.05f * n[i];
        Arrays.fill(c, 2 * piece - gap, 2 * piece, 0f);
        int[] loads = {0};
        Analyzer.Pieces p = new Analyzer.Pieces(piece, i -> {
            assertEquals("in order, each once", loads[0]++, i);
            return Arrays.copyOfRange(c, i * piece, Math.min(c.length, (i + 1) * piece - (i == 1 ? gap : 0)));
        });
        same(EssentiaKey.of(c, c.length), EssentiaKey.of(p, c.length));
        assertEquals((c.length + piece - 1) / piece, loads[0]);
    }

    @Test
    public void aStepBackPastThePiecesHeldIsAnError() {
        Analyzer.Pieces p = new Analyzer.Pieces(10, i -> new float[]{i, i, i});
        assertEquals(2, p.at(21), 0);
        assertEquals(1, p.at(12), 0);
        assertEquals("silent after a short piece's end", 0, p.at(15), 0);
        try {
            p.at(9);
            fail();
        } catch (IllegalStateException expected) {
            // the key then fails, and the native analyser's is taken
        }
    }
}

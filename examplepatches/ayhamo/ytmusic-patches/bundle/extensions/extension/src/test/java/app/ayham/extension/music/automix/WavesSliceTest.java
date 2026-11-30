package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Random;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * The overview's band pass on bulk-copied 8 s slices (Pcm.readShorts) gives the same waveform, bit
 * for bit, as the old path (Pcm.read: a ByteBuffer.getShort per sample into float arrays).
 */
public class WavesSliceTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    /** [sec] of 44.1 kHz stereo from [firstFrame]: a kick-ish low tone, a mid tone and noise. */
    private Analyzer.Pcm part(String name, long firstFrame, double sec, long seed) throws IOException {
        int rate = 44100;
        File f = tmp.newFile(name);
        Random rnd = new Random(seed);
        long n = Math.round(sec * rate);
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(f), 1 << 16))) {
            Analyzer.Pcm.writeHeader(out, rate, firstFrame);
            for (long k = 0; k < n; k++) {
                double t = (firstFrame + k) / (double) rate;
                double v = 0.45 * Math.sin(2 * Math.PI * 60 * t) * Math.exp(-8 * (t % 0.5)) + 0.2 * Math.sin(2 * Math.PI * 900 * t)
                        + 0.15 * (rnd.nextDouble() * 2 - 1);
                short l = Analyzer.clip((float) v), r = Analyzer.clip((float) (v * 0.8 + 0.05 * (rnd.nextDouble() * 2 - 1)));
                out.writeShort(Short.reverseBytes(l));
                out.writeShort(Short.reverseBytes(r));
            }
        }
        return Analyzer.Pcm.open(f);
    }

    /** The old Pcm.frames for an unjoined part: a getShort per sample. */
    private static float[][] oldRead(Analyzer.Pcm p, double from, double to) throws IOException {
        long a = Math.max(p.firstFrame, (long) Math.floor(from * p.rate));
        long b = Math.min(p.firstFrame + p.frames, (long) Math.ceil(to * p.rate));
        int n = (int) Math.max(0, b - a);
        float[] l = new float[n], r = new float[n];
        if (n == 0) return new float[][]{l, r};
        byte[] raw = new byte[n * 4];
        try (RandomAccessFile f = new RandomAccessFile(p.file, "r")) {
            f.seek(16 + (a - p.firstFrame) * 4);
            f.readFully(raw);
        }
        ByteBuffer bb = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < n; i++) {
            l[i] = bb.getShort() / 32768f;
            r[i] = bb.getShort() / 32768f;
        }
        return new float[][]{l, r};
    }

    /** Waves.bands as it was before the bulk slices (verbatim but for oldRead). */
    private static Waves.Seg oldBands(Analyzer.Pcm pcm) throws IOException {
        int FR = Waves.FR, sr = pcm.rate, hop = Math.round(sr / (float) FR);
        double first = pcm.start();
        long firstCol = (long) Math.ceil(first * FR);
        int n = (int) Math.max(0, Math.floor(pcm.end() * FR) - firstCol);
        Waves.Seg s = new Waves.Seg();
        s.start = firstCol / (double) FR;
        s.low = new float[n];
        s.mid = new float[n];
        s.high = new float[n];
        double[] L = Waves.biquad(true, 200, sr), H = Waves.biquad(false, 2500, sr);
        double l1 = 0, l2 = 0, ly1 = 0, ly2 = 0, h1 = 0, h2 = 0, hy1 = 0, hy2 = 0;
        double sliceSec = 8;
        for (double from = s.start; from < s.start + n / (double) FR; from += sliceSec) {
            float[][] lr = oldRead(pcm, from, Math.min(from + sliceSec, s.start + n / (double) FR));
            int base = (int) Math.round((from - s.start) * sr);
            for (int i = 0; i < lr[0].length; i++) {
                double x = (lr[0][i] + lr[1][i]) / 2;
                double lo = L[0] * x + L[1] * l1 + L[2] * l2 - L[3] * ly1 - L[4] * ly2;
                l2 = l1;
                l1 = x;
                ly2 = ly1;
                ly1 = lo;
                double hi = H[0] * x + H[1] * h1 + H[2] * h2 - H[3] * hy1 - H[4] * hy2;
                h2 = h1;
                h1 = x;
                hy2 = hy1;
                hy1 = hi;
                int col = (base + i) / hop;
                if (col < 0 || col >= n) continue;
                float al = (float) Math.abs(lo), ah = (float) Math.abs(hi), am = (float) Math.abs(x - lo - hi);
                if (al > s.low[col]) s.low[col] = al;
                if (am > s.mid[col]) s.mid[col] = am;
                if (ah > s.high[col]) s.high[col] = ah;
            }
        }
        return s;
    }

    @Test
    public void theSlicedBandPassGivesTheOldWaveformBitForBit() throws Exception {
        // an opening from 0 and an end that starts off the 1/40 s grid (as a real end does)
        for (Analyzer.Pcm p : new Analyzer.Pcm[]{part("a.head", 0, 21.3, 1), part("a.tail", 7_777_777, 19.7, 2)}) {
            Waves.Seg want = oldBands(p), got = Waves.bands(p);
            assertEquals(want.start, got.start, 0);
            assertArrayEquals(want.low, got.low, 0f);
            assertArrayEquals(want.mid, got.mid, 0f);
            assertArrayEquals(want.high, got.high, 0f);
        }
    }

    @Test
    public void readGivesTheSameFloatsAsTheGetShortPath() throws Exception {
        Analyzer.Pcm p = part("b.head", 1234, 9.1, 3);
        float[][] want = oldRead(p, 0.4, 8.7), got = p.read(0.4, 8.7);
        assertArrayEquals(want[0], got[0], 0f);
        assertArrayEquals(want[1], got[1], 0f);
        short[] s = p.readShorts(0.4, 8.7);
        assertEquals(2 * want[0].length, s.length);
        for (int i = 0; i < want[0].length; i++) {
            assertEquals(want[0][i], s[2 * i] / 32768f, 0f);
            assertEquals(want[1][i], s[2 * i + 1] / 32768f, 0f);
        }
    }

    @Test
    public void joinedPartsReadTheSameAsShortsAndFloats() throws Exception {
        Analyzer.Pcm head = part("c.head", 0, 6, 4), tail = part("c.tail", 4 * 44100, 5, 5);
        Analyzer.Pcm j = Analyzer.Pcm.joined(head, tail);
        float[][] f = j.read(3, 8);
        short[] s = j.readShorts(3, 8);
        assertEquals(2 * f[0].length, s.length);
        for (int i = 0; i < f[0].length; i++) {
            assertEquals(f[0][i], s[2 * i] / 32768f, 0f);
            assertEquals(f[1][i], s[2 * i + 1] / 32768f, 0f);
        }
    }

    /** Old vs new on a 150 s opening (the size Automix keeps), best of 5; printed, not asserted (JVM, not ART). */
    @Test
    public void benchmarkOldAndNewBandPass() throws Exception {
        Analyzer.Pcm p = part("d.head", 0, 150, 6);
        long bestOld = Long.MAX_VALUE, bestNew = Long.MAX_VALUE, bestOldRead = Long.MAX_VALUE, bestNewRead = Long.MAX_VALUE;
        for (int rep = 0; rep < 5; rep++) {
            long t = System.nanoTime();
            oldBands(p);
            bestOld = Math.min(bestOld, System.nanoTime() - t);
            t = System.nanoTime();
            Waves.bands(p);
            bestNew = Math.min(bestNew, System.nanoTime() - t);
            t = System.nanoTime();
            for (double from = 0; from < 150; from += 8) oldRead(p, from, Math.min(150, from + 8));
            bestOldRead = Math.min(bestOldRead, System.nanoTime() - t);
            t = System.nanoTime();
            for (double from = 0; from < 150; from += 8) p.readShorts(from, Math.min(150, from + 8));
            bestNewRead = Math.min(bestNewRead, System.nanoTime() - t);
        }
        System.out.printf("WAVEBENCH 150 s: band pass old %d ms, new %d ms; reading alone old %d ms, new %d ms%n",
                bestOld / 1_000_000, bestNew / 1_000_000, bestOldRead / 1_000_000, bestNewRead / 1_000_000);
    }
}

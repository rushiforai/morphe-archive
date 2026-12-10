package app.morphed.extension.twitch.musicfilter;

import static app.morphed.extension.twitch.musicfilter.Canceller.DELAY;
import static app.morphed.extension.twitch.musicfilter.Canceller.HOP;
import static app.morphed.extension.twitch.musicfilter.Canceller.SIZE;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * The port against Mor's Python filter (filter.bin, made by Mor's make_filter_fixture.py): the same stream and
 * song through every case the Filter tells apart must come out the same. The fixture's stream plays the song 300 parts
 * in a million fast (a streamer's clocks), so the Follower's place and speed are checked too.
 */
public class FilterTest {
    static ByteBuffer resource(String name) throws IOException {
        try (InputStream in = FilterTest.class.getResourceAsStream("/musicfilter/" + name)) {
            byte[] bytes = in.readAllBytes();
            return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        }
    }

    private static final class Fixture {
        int n;
        int[][] timeline; // at, song, offset, round
        float[][] stream;
        SongCopy copy;
        float[][] expected;
    }

    private static Fixture read() throws IOException {
        ByteBuffer buf = resource("filter.bin");
        Fixture f = new Fixture();
        f.n = buf.getInt();
        int songLength = buf.getInt();
        int pieces = buf.getInt();
        f.timeline = new int[pieces][];
        for (int i = 0; i < pieces; i++) f.timeline[i] = new int[]{buf.getInt(), buf.getInt(), buf.getInt(), buf.getInt()};
        f.stream = new float[][]{floats(buf, f.n), floats(buf, f.n)};
        short[] left = new short[songLength], right = new short[songLength];
        for (int i = 0; i < songLength; i++) left[i] = buf.getShort();
        for (int i = 0; i < songLength; i++) right[i] = buf.getShort();
        f.copy = new SongCopy("vid", left, right);
        int outLength = buf.getInt();
        f.expected = new float[][]{floats(buf, outLength), floats(buf, outLength)};
        return f;
    }

    static float[] floats(ByteBuffer buf, int count) {
        float[] out = new float[count];
        for (int i = 0; i < count; i++) out[i] = buf.getFloat();
        return out;
    }

    private static final Song[] SONGS = {null, new Song("k1", "Title", "Artist"), new Song("k2", "Other", "Artist")};

    @Test
    public void portTakesTheSongOutExactlyAsThePythonFilterDoes() throws IOException {
        Fixture f = read();
        long[] heard = {0};
        Filter filter = new Filter((mono, length) -> heard[0] += length, text -> {
            throw new AssertionError("broke: " + text);
        });
        List<float[]> left = new ArrayList<>(), right = new ArrayList<>();
        float[] l = new float[128], r = new float[128];
        for (int start = 0; start < f.n; start += 128) {
            for (int[] piece : f.timeline) {
                if (piece[0] != start) continue;
                filter.wanted = piece[1] < 0 ? null : new Playing(SONGS[piece[1]], f.copy, piece[2], piece[3]);
            }
            System.arraycopy(f.stream[0], start, l, 0, 128);
            System.arraycopy(f.stream[1], start, r, 0, 128);
            filter.push(l, r, 128, (a, b) -> { // (the blocks are the filter's own, reused: copied)
                left.add(a.clone());
                right.add(b.clone());
            });
        }
        assertEquals(f.expected[0].length, left.size() * HOP);
        double worst = 0, peak = 0;
        for (int block = 0; block < left.size(); block++) {
            for (int i = 0; i < HOP; i++) {
                int at = block * HOP + i;
                worst = Math.max(worst, Math.abs(left.get(block)[i] - f.expected[0][at]));
                worst = Math.max(worst, Math.abs(right.get(block)[i] - f.expected[1][at]));
                peak = Math.max(peak, Math.abs(f.expected[0][at]));
            }
        }
        assertTrue("largest difference " + worst + " (peak " + peak + ")", worst < 1e-4 * Math.max(peak, 1));
        assertEquals(f.n, heard[0]); // every sample went to the tracker
    }

    @Test
    public void songIsMostlyGoneOnceTheCancellersHaveLearnedItTheVoiceOverItLeft() throws IOException {
        Fixture f = read();
        // the song plays from HOP*20 on under a hiss of 0.05 (its "voice"): once learned, what's left is about that
        int from = HOP * 30, to = HOP * 110;
        double in = 0, out = 0;
        for (int i = from; i < to; i++) {
            in += f.stream[0][i] * f.stream[0][i];
            out += f.expected[0][i + DELAY] * f.expected[0][i + DELAY];
        }
        double voice = 0.05 * 0.05 * (to - from);
        assertTrue("left " + out / voice + " of the voice's power", out < voice * 1.3);
        assertTrue(out < in * 0.25);
    }

    /** Pushes the fixture's stream from 0 up to end in 128-sample pieces. */
    private static void run(Filter filter, Fixture f, int end) {
        float[] l = new float[128], r = new float[128];
        for (int start = 0; start + 128 <= end; start += 128) {
            System.arraycopy(f.stream[0], start, l, 0, 128);
            System.arraycopy(f.stream[1], start, r, 0, 128);
            filter.push(l, r, 128, (a, b) -> { });
        }
    }

    @Test
    public void theCopyIsReadAtTheStreamsSpeedItsPlaceAndSpeedFollowTheSong() throws IOException {
        Fixture f = read();
        Filter filter = new Filter((mono, length) -> { }, text -> {
            throw new AssertionError("broke: " + text);
        });
        filter.wanted = new Playing(SONGS[1], f.copy, 0, 0);
        run(filter, f, HOP * 120); // (until the fixture's first move)
        assertTrue(filter.follower.known);
        assertEquals(300, filter.follower.rate * 1e6, 20);
    }

    @Test
    public void theRemovalIsToldAboutOnceASecondWhileASongIsTakenOut() throws IOException {
        Fixture f = read();
        List<Filter.Removal> told = new ArrayList<>();
        Filter filter = new Filter((mono, length) -> { }, text -> { }, told::add);
        filter.wanted = new Playing(SONGS[1], f.copy, 0, 0, 3e-4, 0);
        run(filter, f, (int) (2.2 * 48000));
        assertEquals(2, told.size());
        Filter.Removal second = told.get(1);
        assertTrue(second.removed + " dB", second.removed > 3);
        assertEquals(3e-4, second.rate, 5e-5);
        assertTrue("the song was found in step with its copy", second.clear > 0);
        assertEquals(2, second.ears.length);
        assertEquals(2, second.volumes.length);
    }

    @Test
    public void theInterpolatorReadsWholeSamplesAsTheyAreAndBetweenThemTheSoundThere() {
        short[] tone = new short[4000];
        for (int i = 0; i < tone.length; i++) tone[i] = (short) Math.round(Math.sin(2 * Math.PI * 440 * i / 48000) * 16000);
        float[] whole = new float[64];
        Follower.read(tone, 1000, 0, 64, whole);
        for (int i = 0; i < 64; i++) assertEquals(tone[1000 + i] / 32768.0, whole[i], 1e-6);
        float[] half = new float[64];
        Follower.read(tone, 1000.5, 0, 64, half);
        for (int i = 0; i < 64; i++) {
            assertEquals(Math.sin(2 * Math.PI * 440 * (1000.5 + i) / 48000) * 16000 / 32768, half[i], 2e-4);
        }
        float[] before = new float[64];
        Follower.read(tone, -500, 0, 64, before);
        for (float v : before) assertEquals(0f, v, 0);
    }

    @Test
    public void aLearnedSpeedOutlastsANewPlaceTheTrackersFirstGuessIsHeldToWhatCanBe() {
        Follower f = new Follower();
        f.rate = 3e-4;
        f.known = true;
        f.place(1000, 0.0);
        assertEquals(1000, f.pos, 0);
        assertEquals(3e-4, f.rate, 0);
        Follower g = new Follower();
        g.place(1000, 5.0);
        assertEquals(Follower.MAX_RATE, g.rate, 0);
    }

    /** A canceller that counts its fresh starts (the one in its constructor not counted). */
    private static class Counted extends Canceller {
        int resets = -1;

        @Override
        public void reset() {
            resets++;
            super.reset();
        }
    }

    @Test
    public void anEarLockedOutStartsAfreshOnlyWhenItsCancellerHearsTheSongAtNothing() {
        Filter filter = new Filter((mono, length) -> { }, text -> { });
        Counted left = new Counted(), right = new Counted();
        left.resets = right.resets = 0;
        filter.cancellers[0] = left;
        filter.cancellers[1] = right;
        left.volume = 0.9;
        right.volume = 0.01; // (the right one locked out: it hears the song at almost nothing)
        for (int s = 0; s < 4; s++) assertEquals(0, filter.checkEars(new double[]{20, 0.5}).length);
        assertArrayEquals(new int[]{1}, filter.checkEars(new double[]{20, 0.5}));
        assertSame("the same canceller, its sound flowing on", right, filter.cancellers[1]);
        assertEquals(1, right.resets);
        // not an ear whose canceller works (a mic in that ear only: the talk keeps it from taking much out)
        right.volume = 0.8;
        for (int s = 0; s < 10; s++) assertEquals(0, filter.checkEars(new double[]{20, 0.5}).length);
        right.volume = 0.01;
        left.volume = 0.01;
        // not when both ears take little out (the song quiet under talk), nor when a second between breaks the run
        for (int s = 0; s < 10; s++) assertEquals(0, filter.checkEars(new double[]{3, 0.5}).length);
        for (int s = 0; s < 4; s++) filter.checkEars(new double[]{0.5, 12});
        filter.checkEars(new double[]{4, 12});
        for (int s = 0; s < 4; s++) assertEquals(0, filter.checkEars(new double[]{0.5, 12}).length);
        assertArrayEquals(new int[]{0}, filter.checkEars(new double[]{0.5, 12}));
        assertEquals(0, filter.checkEars(new double[]{Double.NaN, 12}).length); // (nothing heard there: not judged)
    }

    @Test
    public void whileASongIsTakenOutAStuckEarIsToldAndMadeAfresh() throws IOException {
        Fixture f = read();
        List<Filter.Removal> told = new ArrayList<>();
        Filter filter = new Filter((mono, length) -> { }, text -> { }, told::add);
        filter.wanted = new Playing(SONGS[1], f.copy, 0, 0, 3e-4, 0);
        int[] resets = {0};
        Canceller locked = new Canceller() { // learns as before, but gives the stream back untouched
            @Override
            public float[] process(float[] streamHop, float[] songHop) {
                super.process(streamHop, songHop);
                volume = 0.01; // (locked out: hears the song at nothing)
                return streamHop.clone();
            }

            @Override
            public void reset() {
                resets[0]++;
                super.reset();
            }
        };
        resets[0] = 0;
        filter.cancellers[1] = locked;
        filter.stuck[1] = 2; // (the fixture is 4 s: as if locked out two seconds before it)
        run(filter, f, f.n);
        assertFalse(told.isEmpty());
        for (Filter.Removal r : told) {
            assertTrue("the right ear gives the stream back, the left takes the song out", r.ears[1] < 0.5 && r.ears[0] > 6);
            assertEquals(0.01, r.volumes[1], 0);
        }
        boolean fresh = false;
        for (Filter.Removal r : told) for (int ch : r.fresh) fresh |= ch == 1;
        assertTrue("the locked-out right ear started afresh", fresh);
        assertEquals(1, resets[0]);
    }

    @Test
    public void aRetryStartsTheSameCancellersAfreshNeverNewOnes() {
        Filter filter = new Filter((mono, length) -> { }, text -> { });
        Canceller left = filter.cancellers[0], right = filter.cancellers[1];
        SongCopy copy = new SongCopy("v", new short[HOP * 40], new short[HOP * 40]);
        Song song = new Song("k", "t", "a");
        float[] block = new float[HOP];
        filter.wanted = new Playing(song, copy, 0, 0);
        filter.push(block, block, HOP, (a, b) -> { });
        Follower before = filter.follower;
        filter.wanted = new Playing(song, copy, 0, 1);
        filter.push(block, block, HOP, (a, b) -> { });
        assertSame(left, filter.cancellers[0]);
        assertSame(right, filter.cancellers[1]);
        assertNotSame("the speed learned may be what failed: from nothing", before, filter.follower);
    }

    @Test
    public void withoutASongTheSoundGoesThroughDelayBehind() {
        Canceller c = new Canceller();
        float[] input = new float[HOP * 8];
        for (int i = 0; i < input.length; i++) input[i] = (float) (Math.sin(i / 7.0) * 0.5);
        float[] out = new float[input.length];
        for (int i = 0; i < 8; i++) {
            float[] hop = new float[HOP];
            System.arraycopy(input, i * HOP, hop, 0, HOP);
            System.arraycopy(c.process(hop, null), 0, out, i * HOP, HOP);
        }
        for (int i = SIZE; i < out.length; i++) assertEquals(input[i - DELAY], out[i], 1e-5);
    }

    @Test
    public void frameFftAndItsInverseGiveBackTheSamples() {
        FrameFft fft = new FrameFft(SIZE);
        double[] x = new double[SIZE];
        for (int i = 0; i < SIZE; i++) x[i] = Math.cos(i * 0.37) + (i % 5) * 0.1;
        double[] re = new double[SIZE / 2 + 1], im = new double[SIZE / 2 + 1], back = new double[SIZE];
        fft.rfft(x, re, im);
        double dc = 0;
        for (double v : x) dc += v;
        assertEquals(dc, re[0], 1e-9);
        fft.irfft(re, im, back);
        for (int i = 0; i < SIZE; i++) assertEquals(x[i], back[i], 1e-9);
    }

    @Test
    public void aSongsPlaceRunsAtItsSpeedFromItsAnchor() {
        SongCopy copy = new SongCopy("v", new short[10], new short[10]);
        Playing p = new Playing(new Song("k", "t", "a"), copy, 100, 0, 1e-3, 48000);
        assertEquals(48100, p.at(48000), 1e-9);
        assertEquals(96100 + 48, p.at(96000), 1e-9);
        assertEquals(96100, p.at(96000, 0.0), 1e-9);
        Playing moved = p.movedTo(5000, 2000, 2e-4);
        assertEquals(5000, moved.at(2000), 1e-9);
        assertEquals(2e-4, moved.rate, 0);
    }

    @Test
    public void aFilterThatBreaksLetsTheSoundThroughStillInStep() {
        List<String> problems = new ArrayList<>();
        Filter filter = new Filter((mono, length) -> { }, problems::add);
        filter.wanted = new Playing(new Song("k", "t", "a"), new SongCopy("v", new short[HOP * 20], new short[HOP * 20]), 0, 0);
        filter.cancellers[0] = new Canceller() {
            @Override
            public float[] process(float[] stream, float[] song) {
                throw new IllegalStateException("boom");
            }
        };
        float[] block = new float[HOP];
        for (int i = 0; i < HOP; i++) block[i] = (float) i / HOP;
        List<Float> flat = new ArrayList<>();
        for (int i = 0; i < 6; i++) filter.push(block, block, HOP, (a, b) -> { for (float v : a) flat.add(v); });
        assertEquals(1, problems.size());
        assertTrue(problems.get(0), problems.get(0).startsWith("Filter broke | ") && problems.get(0).contains("broke, the sound plays unfiltered: boom"));
        for (int i = DELAY; i < flat.size(); i++) assertEquals(block[(i - DELAY) % HOP], flat.get(i), 1e-7);
    }

    @Test
    public void switchedOffTheSoundGoesThroughTheSameDelay() {
        Filter filter = new Filter((mono, length) -> { }, text -> { });
        filter.enabled = false;
        float[] block = new float[HOP];
        for (int i = 0; i < HOP; i++) block[i] = (float) Math.sin(i / 9.0);
        List<Float> flat = new ArrayList<>();
        for (int i = 0; i < 6; i++) filter.push(block, block, HOP, (a, b) -> { for (float v : a) flat.add(v); });
        for (int i = 0; i < DELAY; i++) assertEquals(0f, flat.get(i), 0);
        for (int i = DELAY; i < flat.size(); i++) assertEquals(block[(i - DELAY) % HOP], flat.get(i), 1e-7);
    }
}

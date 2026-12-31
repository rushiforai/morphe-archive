package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** A mix's voice and drum parts, made on a PC (MixParts): the file, when they play, and how they are laid in. */
public class MixPartsTest {
    private static final String A = "aaaaaaaaaaa", B = "bbbbbbbbbbb";
    private static final String LANES = "\"lanes\":{\"volume\":\"overlap\",\"eq\":\"none\",\"effect\":\"none\"}";
    private static final String OV = "{\"v\":1,\"preset\":\"custom\"," + LANES + ",\"bars\":8,\"beatMatch\":\"off\",\"gridBpm\":120,"
            + "\"speed\":{\"out\":1.1},\"window\":{\"out\":{\"sec\":60},\"in\":{\"sec\":10}},\"cues\":{\"in\":[[3,40]]},"
            + "\"split\":{\"out\":[{\"part\":\"vocals\",\"at\":1,\"to\":3,\"sec\":61}],\"bars\":16,\"window\":{\"out\":{\"sec\":61},\"in\":{\"sec\":12}},"
            + "\"lanes\":{\"volume\":\"centerCut\",\"eq\":\"none\",\"effect\":\"none\"}}}";

    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

    private static MixOverride ov(String json) {
        return MixOverride.fromJson(Json.parse(json));
    }

    private static String index(int frames) {
        return "{\"format\":\"automix-parts\",\"version\":1,\"parts\":[{\"from\":\"" + A + "\",\"to\":\"" + B + "\",\"override\":" + OV
                + ",\"out\":{\"at\":1,\"to\":3,\"rate\":1.1,\"tape\":{\"file\":\"t.pcm\",\"gain\":2,\"frames\":" + frames + "}}}]}";
    }

    private File zip(String index, byte[] pcm) throws IOException {
        File f = tmp.newFile();
        try (ZipOutputStream o = new ZipOutputStream(new FileOutputStream(f))) {
            for (Object[] e : new Object[][]{{"mixes.json", "{}".getBytes(StandardCharsets.UTF_8)}, {"parts.json", index.getBytes(StandardCharsets.UTF_8)}, {"t.pcm", pcm}}) {
                o.putNextEntry(new ZipEntry((String) e[0]));
                o.write((byte[]) e[1]);
            }
        }
        return f;
    }

    @Test
    public void keptReadBackAndPlayedAtTheirLevel() throws IOException {
        int[] n = {0};
        File dir = new File(tmp.getRoot(), "parts");
        assertEquals("{}", MixParts.keep(zip(index(2), new byte[]{(byte) 0xff, 0x7f, 0x01, (byte) 0x80, 0, 0, 0, 0x40}), dir, n));
        assertEquals(1, n[0]);
        Map<String, MixParts.Row> kept = MixParts.kept(dir);
        MixParts.Row r = kept.get(A + ">" + B);
        assertNotNull(r);
        float[] x = MixParts.load(r, r.out.tape);
        assertEquals(2f, x[0], 1e-4);
        assertEquals(-2f, x[1], 1e-4);
        assertEquals(1f, x[3], 1e-3);
        assertNull(r.in);
    }

    /** [frames] of one sample value, left and right. */
    private static byte[] pcm(int frames, int value) {
        byte[] b = new byte[4 * frames];
        for (int i = 0; i < b.length; i += 2) {
            b[i] = (byte) value;
            b[i + 1] = (byte) (value >> 8);
        }
        return b;
    }

    @Test
    public void aKeptMixKeepsItsPartsAndTheOthersGetTheFiles() throws IOException {
        File dir = new File(tmp.getRoot(), "kept"), stage = new File(tmp.getRoot(), "stage");
        String key = A + ">" + B, other = B + ">" + A;
        MixParts.keep(zip(index(2), pcm(2, 16384)), dir, new int[1]);
        String changed = index(3).replace("\"bars\":8", "\"bars\":4");
        MixParts.keep(zip(changed, pcm(3, 8192)), stage, new int[1]);
        MixParts.keep(zip(changed.replace("\"from\":\"" + A + "\",\"to\":\"" + B, "\"from\":\"" + B + "\",\"to\":\"" + A), pcm(3, 8192)), stage, new int[1]);

        // the saved mix stays: so do its parts; the other pair's come in
        assertEquals(1, MixParts.take(stage, dir, Collections.singleton(key)));
        assertFalse(stage.exists());
        Map<String, MixParts.Row> kept = MixParts.kept(dir);
        assertEquals(2, kept.size());
        assertEquals(8, kept.get(key).whole.bars);
        assertEquals(4, MixParts.load(kept.get(key), kept.get(key).out.tape).length);
        assertEquals(1f, MixParts.load(kept.get(key), kept.get(key).out.tape)[0], 1e-3);
        assertEquals(4, kept.get(other).whole.bars);

        // refused: none is taken
        MixParts.keep(zip(changed, pcm(3, 8192)), stage, new int[1]);
        assertEquals(0, MixParts.take(stage, dir, null));
        assertFalse(stage.exists());
        assertEquals(8, MixParts.kept(dir).get(key).whole.bars);

        // replaced: the file's
        MixParts.keep(zip(changed, pcm(3, 8192)), stage, new int[1]);
        assertEquals(1, MixParts.take(stage, dir, Collections.emptySet()));
        MixParts.Row r = MixParts.kept(dir).get(key);
        assertEquals(4, r.whole.bars);
        float[] x = MixParts.load(r, r.out.tape);
        assertEquals(6, x.length);
        assertEquals(0.5f, x[0], 1e-3);
    }

    @Test
    public void aLongPartIsReadWholeAndACutOneIsRefused() throws IOException {
        int frames = 40_001;
        byte[] pcm = new byte[4 * frames];
        new java.util.Random(1).nextBytes(pcm);
        File dir = new File(tmp.getRoot(), "long");
        MixParts.keep(zip(index(frames), pcm), dir, new int[1]);
        MixParts.Row r = MixParts.kept(dir).get(A + ">" + B);
        java.nio.ShortBuffer s = java.nio.ByteBuffer.wrap(pcm).order(java.nio.ByteOrder.LITTLE_ENDIAN).asShortBuffer();
        float[] x = MixParts.load(r, r.out.tape);
        assertEquals(2 * frames, x.length);
        float g = 2f / 32767f;
        for (int i = 0; i < x.length; i++) assertEquals("at " + i, s.get(i) * g, x[i], 0);
        r.out.tape.frames++;
        try {
            MixParts.load(r, r.out.tape);
        } catch (EOFException e) {
            return;
        }
        throw new AssertionError("read past its end");
    }

    @Test
    public void aFileCutShortOrFromANewerToolIsRefused() throws IOException {
        for (File f : new File[]{zip(index(3), new byte[8]), zip(index(2).replace("\"version\":1", "\"version\":2"), new byte[8]), zip(index(2).replace("t.pcm", "../t.pcm"), new byte[8])}) {
            try {
                MixParts.keep(f, new File(tmp.getRoot(), "none"), new int[1]);
            } catch (IOException e) {
                continue;
            }
            throw new AssertionError("kept");
        }
        assertTrue(MixParts.kept(new File(tmp.getRoot(), "none")).isEmpty());
    }

    @Test
    public void theirDrawingPlaysOnlyWhileTheSavedMixIsTheirs() throws IOException {
        MixParts.Row r = MixParts.read(index(2), null).get(0);
        assertEquals("centerCut", r.play.volume);
        assertEquals(16, r.play.bars);
        assertEquals(61, r.play.out.sec, 0);
        assertNull(r.play.cuesIn);            // (split has none: the whole songs' don't play with it)
        assertEquals(1.1, r.play.speedOut, 0);
        assertEquals("overlap", r.whole.volume);
        MixOverride saved = ov(OV);
        saved.savedAt = 5;
        assertTrue(r.madeFor(saved));
        saved.lock = true;
        saved.savedAt = 6;
        assertTrue(r.madeFor(saved));
        saved.bars = 32;
        saved.savedAt = 7;
        assertFalse(r.madeFor(saved));
    }

    private static Mix mix(double inRate) {
        Mix m = new Mix();
        m.t0 = 2;
        m.D = 10;
        m.in.knotT = new double[]{2, 6, 12};
        m.in.knotP = new double[]{0, 4, 4 + 6 * inRate};
        m.in.runOn = true;
        return m;
    }

    private static Engine.Region line(double sec) {
        Engine.Region r = new Engine.Region();
        r.start = 0;
        r.left = new float[(int) (sec * Engine.SR)];
        java.util.Arrays.fill(r.left, 0.25f);
        r.right = r.left.clone();
        return r;
    }

    private static float[] tape(double sec) {
        float[] x = new float[2 * (int) (sec * Engine.SR)];
        for (int i = 0; i < x.length; i++) x[i] = (i % 2 == 0 ? 0.5f : -0.5f) * Math.min(1, (i / 2 + 1) / (float) MixParts.FADE);   // (made with its soft start)
        return x;
    }

    @Test
    public void theTapeTakesTheSongsPlaceAndBComesBackWhereItWouldHaveBeen() {
        MixParts.Side s = new MixParts.Side();
        s.at = 1;
        s.to = 3;
        s.rate = 1;
        Engine.Region b = line(20), a = line(2.5);
        float[] left = b.left, right = b.right;
        assertTrue(MixParts.lay(mix(1), mix(1).in, b, s, tape(2), true));
        // written in place: a line of minutes isn't held twice
        assertSame(left, b.left);
        assertSame(right, b.right);
        int sr = Engine.SR;
        assertEquals(0.25f, b.left[sr - 10], 0);
        assertEquals(0.5f, b.left[2 * sr], 0);
        assertEquals(-0.5f, b.right[2 * sr], 0);
        assertEquals(0.25f, b.left[3 * sr + 10], 0);
        assertEquals(20 * sr, b.left.length);
        // no jump at either edge
        for (int i = 1; i < b.left.length; i++) assertTrue("at " + i, Math.abs(b.left[i] - b.left[i - 1]) < 0.01);
        // A's line is made as long as its tape; past it, silence
        assertTrue(MixParts.lay(mix(1), mix(1).in, a, s, tape(2), false));
        assertEquals(3 * sr, a.left.length);
        Engine.Region longer = line(5);
        assertTrue(MixParts.lay(mix(1), mix(1).in, longer, s, tape(2), false));
        assertEquals(0f, longer.left[4 * sr], 0);
    }

    @Test
    public void aDeckThatChangesSpeedUnderTheTapeIsRefused() {
        MixParts.Side s = new MixParts.Side();
        s.at = 1;
        s.to = 8;
        s.rate = 1;
        assertFalse(MixParts.lay(mix(1.05), mix(1.05).in, line(20), s, tape(7), true));
        s.to = 3.9;
        assertTrue(MixParts.lay(mix(1.05), mix(1.05).in, line(20), s, tape(2.9), true));
    }

    @Test
    public void drumsStartAndStopOnTheirFrame() {
        float[] block = new float[2 * 8], drums = new float[2 * 1000];
        java.util.Arrays.fill(drums, 1f);
        MixParts.addDrums(block, 8, 96, drums, 100, 100000);
        assertEquals(0f, block[2 * 3], 0);
        assertEquals(1f, block[2 * 4], 0);
        java.util.Arrays.fill(block, 0);
        MixParts.addDrums(block, 8, 496, drums, 100, 500);
        assertTrue(block[2 * 3] < 0.01f);
        assertEquals(0f, block[2 * 4], 0);
    }

    /** Every mix of a real file of parts (AYHAM_MIX_PARTS; needs local test data) lies on its plan's decks. */
    @Test
    public void realPartsFitTheirMixes() throws Exception {
        String path = System.getenv("AYHAM_MIX_PARTS");
        Assume.assumeTrue(path != null && new File(path).isFile());
        File dir = new File(tmp.getRoot(), "real");
        int[] n = {0};
        MixFile.Read file = MixFile.read(MixParts.keep(new File(path), dir, n));
        Map<String, MixParts.Row> kept = MixParts.kept(dir);
        assertEquals(n[0], kept.size());
        assertEquals(n[0], file.mixes.size());
        StringBuilder bad = new StringBuilder();
        for (MixFile.Mix f : file.mixes) {
            MixParts.Row r = kept.get(f.key);
            MixOverride saved = f.override.copy();
            saved.savedAt = 1;
            if (!r.madeFor(saved)) bad.append(f.key).append(": not its mix\n");
            double bpm = r.play.gridBpm > 0 ? r.play.gridBpm : 100, so = Double.isNaN(r.play.speedOut) ? 1 : r.play.speedOut, si = Double.isNaN(r.play.speedIn) ? 1 : r.play.speedIn;
            Planner.Plan p = Planner.plan(new Planner.Settings(), "a", "b", PlannerTest.song("a", bpm, 260, 1), PlannerTest.song("b", bpm, 260, 1), 260, 0, 4.5, null, r.play, so, si);
            if (!MixParts.fits(p)) {
                bad.append(f.key).append(": plan ").append(p).append('\n');
                continue;
            }
            Mix m = Mix.blend(p, "a", "b", 260);
            for (boolean in : new boolean[]{false, true}) {
                MixParts.Side s = in ? r.in : r.out;
                if (s == null) continue;
                Mix.Deck d = in ? m.in : m.out;
                Engine.Region g = line(d.needTo - Math.max(0, d.needFrom));
                g.start = Math.max(0, d.needFrom);
                if (!MixParts.lay(m, d, g, s, MixParts.load(r, s.tape), in))
                    bad.append(f.key).append(in ? " in" : " out").append(": not laid, parts to ").append(s.to).append(" of ").append(m.D).append(" s, ").append(s.rate).append(" against ").append(d.rateAt(m.t0 + s.at)).append(" and ").append(d.rateAt(MixParts.end(m, s, in) - 0.01)).append('\n');
            }
        }
        assertEquals("", bad.toString());
    }
}

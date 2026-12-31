package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Random;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** The analyser's files in the cache: the decks' audio, the kept downloads, and what a killed app leaves. */
public class AnalyzerFilesTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File cache;
    private Context context;

    @Before
    public void folders() throws IOException {
        cache = tmp.newFolder("cache");
        File files = tmp.newFolder("files");
        context = new ContextWrapper(null) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public File getCacheDir() {
                return cache;
            }

            @Override
            public File getFilesDir() {
                return files;
            }
        };
    }

    private static Field field(Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /** A file of [bytes] (its content a hole), [ageMs] old. */
    private static File plant(File dir, String name, long bytes, long ageMs) throws IOException {
        assertTrue(dir.isDirectory() || dir.mkdirs());
        File f = new File(dir, name);
        try (RandomAccessFile r = new RandomAccessFile(f, "rw")) {
            r.setLength(bytes);
        }
        assertTrue(f.setLastModified(System.currentTimeMillis() - ageMs));
        return f;
    }

    private void decoded(String id) throws IOException {
        File dir = Analyzer.pcmDir(context);
        assertTrue(dir.isDirectory() || dir.mkdirs());
        for (File f : new File[]{Analyzer.headFile(context, id), Analyzer.tailFile(context, id)})
            try (DataOutputStream out = new DataOutputStream(new FileOutputStream(f))) {
                Analyzer.Pcm.writeHeader(out, 44100, 0);
            }
    }

    /** The tick asks for the same songs all the time: their files are looked at now and then, a missing one is still noticed. */
    @Test
    @SuppressWarnings("unchecked")
    public void aReadySongsFilesAreLookedAtEveryFewSeconds() throws Exception {
        String id = "seenlately1";
        Map<String, String> status = (Map<String, String>) field(Analyzer.class, "status").get(null);
        Collection<String> queue = (Collection<String>) field(Analyzer.class, "queue").get(null);
        Field worker = field(Analyzer.class, "worker");
        Object was = worker.get(null);
        // (a worker never started: what is queued stays queued)
        worker.set(null, new Thread());
        try {
            // (the clock stands at 0 in these tests)
            decoded(id);
            status.put(id, "ready");
            for (int i = 0; i < 20; i++) Analyzer.request(context, id, true);
            assertEquals("ready", status.get(id));
            assertFalse(queue.contains(id));

            assertTrue(Analyzer.headFile(context, id).delete());
            assertTrue(Analyzer.pcmSeenLately(id, Analyzer.PCM_SEEN_MS - 1));
            assertFalse(Analyzer.pcmSeenLately(id, Analyzer.PCM_SEEN_MS));
            Analyzer.request(context, id, true);
            assertEquals("pending", status.get(id));
            assertTrue(queue.contains(id));

            // the settings' Clear: looked at again at once
            decoded(id);
            assertTrue(Analyzer.pcmSeenLately(id, 0));
            Analyzer.clear(context);
            assertFalse(Analyzer.pcmSeenLately(id, 0));
        } finally {
            queue.remove(id);
            status.remove(id);
            worker.set(null, was);
        }
    }

    @Test
    public void aSampleIsWrittenLowByteFirstAsTheStreamDid() throws IOException {
        byte[] got = new byte[4 * 65536];
        ByteArrayOutputStream want = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(want);
        int at = 0;
        for (int v = Short.MIN_VALUE; v <= Short.MAX_VALUE; v++) {
            at = Analyzer.Pcm.put(got, at, (short) v);
            out.writeShort(Short.reverseBytes((short) v));
        }
        assertArrayEquals(want.toByteArray(), Arrays.copyOf(got, at));
    }

    @Test
    public void anAddonsDeckFileIsTheSameBytesWrittenInBlocks() throws IOException {
        File f = tmp.newFile("a.part");
        ByteArrayOutputStream want = new ByteArrayOutputStream();
        DataOutputStream old = new DataOutputStream(want);
        Analyzer.Pcm.writeHeader(old, 44100, 1234);
        AddonPcm.Writer w = new AddonPcm.Writer(f, 44100, 44100, 1234);
        Random r = new Random(1);
        // blocks that grow and shrink, over full scale at times
        for (int n : new int[]{1, 1000, 4096, 17, 9000, 0, 300}) {
            int off = n % 7;
            float[][] b = new float[2][off + n];
            for (float[] ch : b) for (int i = 0; i < ch.length; i++) ch[i] = r.nextFloat() * 2.4f - 1.2f;
            w.add(b, off, n);
            for (int i = off; i < off + n; i++) {
                old.writeShort(Short.reverseBytes(Analyzer.clip(b[0][i])));
                old.writeShort(Short.reverseBytes(Analyzer.clip(b[1][i])));
            }
        }
        w.finish();
        assertArrayEquals(want.toByteArray(), Files.readAllBytes(f.toPath()));
    }

    @Test
    public void theMonoIsTheSameWhateverLengthTheFileStates() {
        int rate = 44100, frames = rate * 60;
        double[] stated = {-1, 60, 50, 0};
        Analyzer.Fold plain = new Analyzer.Fold(rate);
        Analyzer.Fold[] sized = new Analyzer.Fold[stated.length];
        for (int k = 0; k < sized.length; k++) sized[k] = new Analyzer.Fold(rate, stated[k]);
        assertEquals("made once at the song's size", 61 * 22050, sized[1].mono.length);
        Random r = new Random(2);
        for (int i = 0; i < frames; i++) {
            float a = r.nextFloat() * 2 - 1, b = r.nextFloat() * 2 - 1;
            plain.push(a, b);
            for (Analyzer.Fold f : sized) f.push(a, b);
        }
        short[] want = Arrays.copyOf(plain.mono, plain.length);
        for (Analyzer.Fold f : sized) assertArrayEquals(want, Arrays.copyOf(f.mono, f.length));
        assertEquals("never grown", 61 * 22050, sized[1].mono.length);
    }

    @Test
    public void whatAKilledAppLeftIsDeletedAndNothingElse() throws IOException {
        long old = 2 * 3_600_000, fresh = 60_000;
        File automix = new File(cache, "automix");
        File[] go = {
                plant(new File(automix, "queue-pcm"), "a.head.part", 10, fresh),
                plant(new File(automix, "queue-pcm"), "a.tail.part", 10, old),
                plant(new File(automix, "dl"), "a.webm.12.part", 10, old),
                plant(cache, "mix-parts123.zip", 10, old)};
        File[] stay = {
                plant(new File(automix, "dl"), "b.webm.13.part", 10, fresh),
                plant(cache, "mix-parts456.zip", 10, fresh),
                plant(cache, "other.zip", 10, old),
                plant(new File(automix, "loudness"), "a", 10, old),
                plant(new File(automix, "pcm"), "a.head", 10, old)};
        Analyzer.sweepLeftovers(context);
        for (File f : go) assertFalse(f.getName(), f.exists());
        for (File f : stay) assertTrue(f.getName(), f.exists());
    }

    /** The deck now playing from [file] (null: none). */
    private static void playing(File file) throws Exception {
        Object deck = null;
        if (file != null) {
            Constructor<StreamDeck> c = StreamDeck.class.getDeclaredConstructor(String.class, Object.class, File.class);
            c.setAccessible(true);
            deck = c.newInstance("playing", null, file);
        }
        field(StreamDeck.class, "current").set(null, deck);
    }

    @Test
    public void theNewestCopiesUpToTheLimitAreKept() throws Exception {
        File deck = StreamDeck.dir(context);
        long size = 4L << 20;
        File[] songs = new File[60];
        for (int i = 0; i < songs.length; i++) songs[i] = plant(deck, "song" + i + ".webm", size, 10_000L * (i + 1));
        // the oldest of all: the song playing, and the one kept now
        File current = plant(deck, "playing.webm", size, 5_000_000);
        File download = plant(new File(cache, "automix/queue"), "kept.m4a", size, 6_000_000);
        try {
            playing(current);
            StreamDeck.keep(context, "kept", download);
            int fit = (int) (StreamDeck.KEEP_BYTES / size);
            for (int i = 0; i < songs.length; i++) assertEquals(songs[i].getName(), i < fit, songs[i].exists());
            assertTrue(current.exists());
            assertFalse(download.exists());
            assertEquals(new File(deck, "kept.m4a"), StreamDeck.fileOf(context, "kept"));

            StreamDeck.clearKept(context);
            assertArrayEquals(new File[]{current}, deck.listFiles());
        } finally {
            playing(null);
        }
    }

    @Test
    public void aFewLongSongsAreKeptOverTheLimit() throws Exception {
        File deck = StreamDeck.dir(context);
        File[] songs = new File[6];
        for (int i = 0; i < songs.length; i++) songs[i] = plant(deck, "long" + i + ".webm", 100L << 20, 10_000L * (i + 1));
        StreamDeck.keep(context, "long0", songs[0]);
        for (int i = 0; i < songs.length; i++) assertEquals(songs[i].getName(), i < StreamDeck.KEEP_FILES, songs[i].exists());
    }
}

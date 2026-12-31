package app.ayham.extension.music.automix;

import android.content.Context;
import android.util.Log;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Mixes drawn with parts of a song (its voice, its drums, drums of their own): the phone can't split a
 * song (6 GB of memory), so a PC makes each such mix's sound once and a mix file that is a .zip brings
 * it: mixes.json (the mix file), parts.json and the sound, 48 kHz 16 bit stereo. Per side of a mix a
 * tape, at the song's own speed, laid over the deck's line in place of the song, and drums, at the mix's
 * speed, played beside the stretcher. They play while the saved mix is the one they were made for; edited,
 * the mix plays whole songs, as it does without them.
 */
public final class MixParts {
    private static final String TAG = "AyhamAutomix", DIR = "mix_parts", STAGE = "mix_parts_new";
    static final String FORMAT = "automix-parts", INDEX = "parts.json", MIXES = "mixes.json";
    /** A file of parts at most (the ten mixes of 2026-12-28: under 60 MB), one side's sound at most. */
    static final long MAX_FILE = 300L << 20;
    static final int MAX_SEC = 185, SR = Engine.SR;
    /** A deck with parts stays under this many times full scale (the extension's own bound for a tape). */
    static final float LOUDEST = 8;
    /** The tape's edges: the song goes out over them as the tape comes in. */
    static final int FADE = SR * 6 / 1000;

    /** One kind of sound of a side: its entry, the gain that brings it to its level, its length. */
    static final class Sound {
        String file;
        float gain;
        int frames;
    }

    static final class Side {
        /** Mix seconds the parts play from and to, and the song's speed they were made at. */
        double at, to, rate;
        Sound tape, drums;
    }

    /** One mix's parts. */
    public static final class Row {
        String key;
        /** The saved mix they were made for, and the drawing that plays with them. */
        MixOverride whole;
        public MixOverride play;
        Side out, in;
        File file;
        private Map<String, Object> json;
        /** They couldn't be laid in: whole songs until the app starts again. */
        volatile boolean broken;
        private long checkedAt = -1;
        private boolean fits;

        /** Whether [saved] is the mix these were made for (looked at again when it is saved anew). */
        synchronized boolean madeFor(MixOverride saved) {
            if (checkedAt != saved.savedAt || saved.savedAt == 0) {
                fits = sameMix(saved, whole);
                checkedAt = saved.savedAt;
            }
            return fits;
        }
    }

    private MixParts() {
    }

    private static Map<String, Row> rows;

    /** The parts of the pair's saved mix [saved], or null: whole songs. */
    public static Row of(Context ctx, String pair, MixOverride saved) {
        if (ctx == null || saved == null || saved.loop() || saved.noTransition()) return null;
        Row r = rows(ctx).get(pair);
        return r != null && !r.broken && r.madeFor(saved) ? r : null;
    }

    private static synchronized Map<String, Row> rows(Context ctx) {
        if (rows == null) rows = kept(new File(ctx.getFilesDir(), DIR));
        return rows;
    }

    /** Reads the parts' index ahead (off the main thread): [of] then answers at once. */
    static void warm(Context ctx) {
        try {
            empty(new File(ctx.getFilesDir(), STAGE));   // an import the last run never finished
            rows(ctx);
        } catch (Throwable t) {
            Log.w(TAG, "the mixes' parts not read ahead", t);
        }
    }

    /** The mixes with parts in [dir], by pair. */
    static Map<String, Row> kept(File dir) {
        Map<String, Row> m = new HashMap<>();
        File[] files = dir.listFiles((d, n) -> n.endsWith(".zip"));
        if (files != null) for (File f : files) {
            try (ZipFile z = new ZipFile(f)) {
                for (Row r : read(text(z, INDEX), z)) {
                    r.file = f;
                    m.put(r.key, r);
                }
            } catch (Throwable t) {
                Log.w(TAG, "a mix's parts are unreadable", t);
            }
        }
        return m;
    }

    /** Same edit, locked or not. */
    static boolean sameMix(MixOverride a, MixOverride b) {
        MixOverride x = a.copy(), y = b.copy();
        x.lock = y.lock = false;
        return MixFile.same(x, y);
    }

    /** Whether the plan plays the drawing on plain decks: the only kind the parts can be laid on. */
    static boolean fits(Planner.Plan p) {
        return !p.fallback && ("blend".equals(p.style) || "crossfade".equals(p.style)) && p.glide == null && p.shape == null;
    }

    // ---- the file

    /**
     * A mix file's text out of a .zip; [count] gets how many mixes have parts. The parts wait beside the kept
     * ones until [take]: the listener may still keep the saved mixes.
     */
    static String importZip(Context ctx, File zip, int[] count) throws IOException {
        File stage = new File(ctx.getFilesDir(), STAGE);
        empty(stage);
        return keep(zip, stage, count);
    }

    /** The imported parts into the kept ones, but for the pairs in [skip] (null: none is taken); how many mixes got theirs. */
    static int take(Context ctx, Set<String> skip) {
        int n = take(new File(ctx.getFilesDir(), STAGE), new File(ctx.getFilesDir(), DIR), skip);
        if (n > 0) {
            synchronized (MixParts.class) {
                rows = null;
            }
            rows(ctx);   // read here, not by the next tick on the main thread
        }
        return n;
    }

    static int take(File stage, File dir, Set<String> skip) {
        int n = 0;
        File[] files = skip == null ? null : stage.listFiles((d, name) -> name.endsWith(".zip"));
        if (files != null && files.length > 0) {
            List<String> kept = new ArrayList<>();
            for (String pair : skip) kept.add(fileName(pair));
            dir.mkdirs();
            for (File f : files) {
                if (kept.contains(f.getName())) continue;
                try {
                    Files.move(f.toPath(), new File(dir, f.getName()).toPath(), StandardCopyOption.ATOMIC_MOVE);
                    n++;
                } catch (IOException e) {
                    Log.w(TAG, "a mix's parts could not be kept", e);
                }
            }
        }
        empty(stage);
        return n;
    }

    private static void empty(File stage) {
        File[] files = stage.listFiles();
        if (files != null) for (File f : files) f.delete();
        stage.delete();
    }

    private static String fileName(String pair) {
        return pair.replace('>', '_') + ".zip";
    }

    /** [zip]'s mix file, its parts written into [dir], a file per mix. */
    static String keep(File zip, File dir, int[] count) throws IOException {
        try (ZipFile z = new ZipFile(zip)) {
            String mixes = text(z, MIXES);
            List<Row> list = read(text(z, INDEX), z);
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("no folder for the parts");
            for (Row r : list) {
                File f = new File(dir, fileName(r.key)), tmp = new File(dir, f.getName() + ".tmp");
                try {
                    write(z, r, tmp);
                    if (!tmp.renameTo(f)) throw new IOException("the parts could not be kept");
                } finally {
                    tmp.delete();
                }
            }
            count[0] = list.size();
            return mixes;
        }
    }

    /** One mix's parts as a file of their own. */
    private static void write(ZipFile z, Row r, File to) throws IOException {
        try (ZipOutputStream o = new ZipOutputStream(new FileOutputStream(to))) {
            o.setLevel(1);
            o.putNextEntry(new ZipEntry(INDEX));
            Map<String, Object> j = new LinkedHashMap<>();
            j.put("format", FORMAT);
            j.put("version", 1);
            j.put("parts", Collections.singletonList(r.json));
            o.write(Json.write(j).getBytes(StandardCharsets.UTF_8));
            byte[] buf = new byte[65536];
            for (Side s : new Side[]{r.out, r.in}) {
                if (s == null) continue;
                for (Sound x : new Sound[]{s.tape, s.drums}) {
                    if (x == null) continue;
                    o.putNextEntry(new ZipEntry(x.file));
                    try (InputStream in = z.getInputStream(z.getEntry(x.file))) {
                        long left = 4L * x.frames;
                        for (int n; left > 0 && (n = in.read(buf, 0, (int) Math.min(buf.length, left))) > 0; left -= n) o.write(buf, 0, n);
                        if (left > 0) throw new IOException("a part is cut short");
                    }
                }
            }
        }
    }

    private static String text(ZipFile z, String name) throws IOException {
        ZipEntry e = z.getEntry(name);
        if (e == null) throw new IOException("no " + name);
        try (InputStream in = z.getInputStream(e)) {
            String t = MixFilesPreference.readCapped(in, MixFile.MAX_BYTES);
            if (t == null) throw new IOException(name + " is too big");
            return t;
        }
    }

    /** Each mix of parts.json whose sound is in [z] (null: not looked for). */
    @SuppressWarnings("unchecked")
    static List<Row> read(String index, ZipFile z) throws IOException {
        Object o = Json.parse(index);
        if (!(o instanceof Map) || !FORMAT.equals(((Map<String, Object>) o).get("format")) || num(((Map<String, Object>) o).get("version")) != 1
                || !(((Map<String, Object>) o).get("parts") instanceof List)) throw new IOException("not a file of parts this app reads");
        List<Row> list = new ArrayList<>();
        for (Object x : (List<Object>) ((Map<String, Object>) o).get("parts")) {
            if (!(x instanceof Map)) continue;
            Map<String, Object> m = (Map<String, Object>) x;
            String from = String.valueOf(m.get("from")), to = String.valueOf(m.get("to"));
            if (!from.matches("[\\w-]{11}") || !to.matches("[\\w-]{11}") || !(m.get("override") instanceof Map)) continue;
            Row r = new Row();
            r.key = from + ">" + to;
            r.json = m;
            r.whole = MixOverride.fromJson(m.get("override"));
            r.play = MixOverride.fromJson(playing((Map<String, Object>) m.get("override")));
            r.out = side(m.get("out"), z);
            r.in = side(m.get("in"), z);
            if (r.whole != null && r.play != null && (r.out != null || r.in != null)) list.add(r);
        }
        return list;
    }

    /** The mix as it plays with its parts: their drawing (split's lanes, bars, window, cues) in place of the whole songs'. */
    @SuppressWarnings("unchecked")
    static Map<String, Object> playing(Map<String, Object> override) {
        Map<String, Object> m = new LinkedHashMap<>(override);
        Object s = m.remove("split");
        if (!(s instanceof Map) || !(((Map<String, Object>) s).get("lanes") instanceof Map)) return m;
        m.put("preset", "custom");
        for (String k : new String[]{"lanes", "bars", "window", "cues"}) {
            m.remove(k);
            Object v = ((Map<String, Object>) s).get(k);
            if (v != null) m.put(k, v);
        }
        return m;
    }

    private static double num(Object v) {
        return v instanceof Number ? ((Number) v).doubleValue() : Double.NaN;
    }

    @SuppressWarnings("unchecked")
    private static Side side(Object j, ZipFile z) throws IOException {
        if (!(j instanceof Map)) return null;
        Map<String, Object> m = (Map<String, Object>) j;
        Side s = new Side();
        s.at = num(m.get("at"));
        s.to = num(m.get("to"));
        s.rate = num(m.get("rate"));
        if (!(s.at >= 0 && s.to > s.at && s.to <= MAX_SEC && s.rate >= 0.5 && s.rate <= 2)) throw new IOException("a side's times are off");
        s.tape = sound(m.get("tape"), z);
        s.drums = sound(m.get("drums"), z);
        return s.tape == null ? null : s;
    }

    @SuppressWarnings("unchecked")
    private static Sound sound(Object j, ZipFile z) throws IOException {
        if (!(j instanceof Map)) return null;
        Map<String, Object> m = (Map<String, Object>) j;
        Sound s = new Sound();
        s.file = String.valueOf(m.get("file"));
        double gain = num(m.get("gain")), frames = num(m.get("frames"));
        if (!s.file.matches("[\\w-]{1,80}\\.pcm") || !(gain > 0 && gain <= 16) || !(frames >= 1 && frames <= 2L * MAX_SEC * SR)) throw new IOException("a part is off");
        s.gain = (float) gain;
        s.frames = (int) frames;
        if (z != null) {
            ZipEntry e = z.getEntry(s.file);
            if (e == null || e.getSize() != 4L * s.frames) throw new IOException("a part is missing or cut short");
        }
        return s;
    }

    // ---- in the mix

    /** A sound's samples, left and right in turn, at its level. */
    static float[] load(Row r, Sound s) throws IOException {
        try (ZipFile z = new ZipFile(r.file); DataInputStream in = new DataInputStream(z.getInputStream(z.getEntry(s.file)))) {
            byte[] b = new byte[65536];
            float[] x = new float[2 * s.frames];
            float g = s.gain / 32767f;
            for (int i = 0; i < x.length; ) {
                int n = Math.min(b.length, 2 * (x.length - i));
                in.readFully(b, 0, n);
                for (int j = 0; j < n; j += 2) x[i++] = (short) (b[j] & 0xff | b[j + 1] << 8) * g;
            }
            return x;
        }
    }

    /** The mix second a side's parts end at: the last one's end, B's half a second before the mix's at the latest (it plays on whole). */
    static double end(Mix m, Side s, boolean in) {
        return m.t0 + Math.min(s.to, in ? m.D - 0.5 : m.D + 0.1);
    }

    /**
     * The tape [x] laid over the deck's line [r] from the first part on: A's is silent after
     * it, B plays on where it would have been. False: the deck doesn't keep the speed the tape was made at,
     * or its line doesn't reach it. The line is written in place (copied only to make it longer); a false
     * leaves it untouched.
     */
    static boolean lay(Mix m, Mix.Deck d, Engine.Region r, Side s, float[] x, boolean in) {
        double from = m.t0 + s.at, to = end(m, s, in), start = d.deckAt(from);
        if (!(to > from + 0.05)) return false;
        for (double t = from; t < to; t += 0.1) if (Math.abs(d.deckAt(t) - start - (t - from) * s.rate) > 0.01) return false;
        int a = (int) Math.round((start - r.start) * Engine.SR), n = Math.min(x.length / 2, (int) Math.round((to - from) * s.rate * Engine.SR));
        if (a < 0 || a > r.left.length || in && a + n > r.left.length) return false;
        int len = in ? r.left.length : Math.max(r.left.length, a + n);
        float[] l = len == r.left.length ? r.left : java.util.Arrays.copyOf(r.left, len);
        float[] q = len == r.right.length ? r.right : java.util.Arrays.copyOf(r.right, len);
        for (int i = 0; a + i < len; i++) {
            float song = Math.max(0, 1 - (i + 1f) / FADE), tape = 1;
            if (in) {
                if (i >= n) break;
                song = Math.max(song, 1 - (float) (n - i) / FADE);
                tape *= Math.min(1, (float) (n - i) / FADE);
            }
            l[a + i] = l[a + i] * song + (i < n ? x[2 * i] * tape : 0);
            q[a + i] = q[a + i] * song + (i < n ? x[2 * i + 1] * tape : 0);
        }
        r.left = l;
        r.right = q;
        return true;
    }

    /** [n] frames of the drums [x], which start at mix frame [start] and stop at [stop], added to a deck's block at mix frame [f]. */
    static void addDrums(float[] block, int n, long f, float[] x, long start, long stop) {
        for (int i = 0; i < n; i++) {
            long k = f + i - start;
            if (k < 0 || k >= x.length / 2 || f + i >= stop) continue;
            float g = Math.min(1, (stop - f - i) / (float) FADE);
            block[2 * i] += x[2 * (int) k] * g;
            block[2 * i + 1] += x[2 * (int) k + 1] * g;
        }
    }

}

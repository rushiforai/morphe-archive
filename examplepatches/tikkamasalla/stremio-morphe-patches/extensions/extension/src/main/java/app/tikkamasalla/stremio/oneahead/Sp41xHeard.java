package app.tikkamasalla.stremio.oneahead;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * SP-41x: the playing file's own sound, as the player already decoded it, handed from the
 * listener (app process) to the detector (worker process) through small files.
 *
 * <p>Why: when a smaller copy stands in for the playing file, its intro times are mapped onto
 * the playing file's clock by lining up 20 s of both. Those 20 s of the playing file were a
 * network slice of the big file (46 to 222 MB, 6 to 23 s each on the TV). The listener holds the
 * same samples in memory already: raw 4 kHz mono placed by presentation time, exactly the form
 * the slice reader returns. The two processes share no memory, so the listener writes every
 * fully heard {@link #CHUNK_SEC} s stretch of the head once, and the detector builds a window
 * from the stretches that cover it. Anything not covered is read from the network as before.
 *
 * <p>Layout: {@code filesDir/oneahead/live-heard/}, per stream one {@code <key>.info} line and
 * {@code <key>.cNNNN.s16} files of exactly {@link #CHUNK_SEC} s of little-endian 16-bit samples
 * (stretch N starts at N * CHUNK_SEC on the file clock). A stretch file exists only when every
 * 0.1 s cell of it was heard, and it is written atomically, so a reader never sees a partial
 * one. The key carries the episode id and a hex url hash only: no URL, no token, no name.
 */
public final class Sp41xHeard {
    /** Seconds of sound per stretch file. A 20 s window needs two or three of them. */
    public static final int CHUNK_SEC = 10;
    /** Only the head is ever lined up (the listener's own head window ends at 600 s). */
    public static final int MAX_SEC = 600;
    /** A stretch is written once the listener is this far past its end: its last cells are settled. */
    public static final double SETTLE_SEC = 0.5;
    /** Streams kept on disk, oldest out first (at most 4.8 MB each). */
    public static final int MAX_STREAMS = 3;
    /**
     * The listener's length and the job's must agree this closely to be the same file. The
     * listener's is the player's length in whole seconds (rounded, or cut off when no lookup
     * ran), the job's is the player's or the header's to the millisecond: on the TV they were
     * 0.0 to 0.4 s apart (round ZJ, seven episodes). One second of rounding plus half a second.
     */
    static final double DUR_TOL_SEC = 1.5;
    static final int CHUNK_SAMPLES = CHUNK_SEC * Track.SR;
    static final int MAX_CHUNKS = MAX_SEC / CHUNK_SEC;
    static final String DIR_NAME = "live-heard";

    private Sp41xHeard() {}

    /** What the listener heard of the head: spans on the file clock and the raw samples. */
    public interface Source {
        /** Heard spans as [startSec, endSec), in order. Never null. */
        List<double[]> spans();
        /** Raw 4 kHz mono samples from {@code fromSec} on; returns how many were copied. */
        int copy(double fromSec, float[] dst, int len);
    }

    /** The folder both sides use, under the one-ahead store. */
    public static File dir(File storeDir) {
        return storeDir == null ? null : new File(storeDir, DIR_NAME);
    }

    /** File key of one stream: episode id plus hex url hash (the URL itself is discarded). */
    public static String key(String videoId, long urlHash) {
        return LiveHeadCache.key(videoId, urlHash, "");
    }

    static File infoFile(File dir, String key) {
        return new File(dir, key + ".info");
    }

    static File chunkFile(File dir, String key, int k) {
        return new File(dir, key + String.format(Locale.ROOT, ".c%04d.s16", k));
    }

    private static String infoLine(String lang, double durationSec) {
        return "v1 lang=" + (lang == null || lang.isEmpty() ? "-" : lang)
                + String.format(Locale.ROOT, " dur=%.3f", durationSec);
    }

    /** {lang, duration} of a stream's info line, or null when missing or unreadable. */
    private static String[] readInfo(File dir, String key) {
        File f = infoFile(dir, key);
        if (!f.isFile() || f.length() > 256) return null;
        try (InputStream in = new FileInputStream(f)) {
            byte[] b = new byte[(int) f.length()];
            int n = 0;
            while (n < b.length) {
                int r = in.read(b, n, b.length - n);
                if (r < 0) break;
                n += r;
            }
            String[] p = new String(b, 0, n, StandardCharsets.UTF_8).trim().split(" ");
            if (p.length != 3 || !"v1".equals(p[0]) || !p[1].startsWith("lang=") || !p[2].startsWith("dur=")) return null;
            return new String[]{p[1].substring(5), p[2].substring(4)};
        } catch (IOException | RuntimeException bad) {
            return null;
        }
    }

    private static void deleteStream(File dir, final String key) {
        File[] fs = dir.listFiles((d, n) -> n.startsWith(key + "."));
        if (fs == null) return;
        for (File f : fs) {
            try {
                f.delete();
            } catch (RuntimeException ignored) { /* best effort */ }
        }
    }

    /** True when one heard span holds the whole of [a, b). */
    static boolean covered(List<double[]> spans, double a, double b) {
        if (spans == null) return false;
        for (double[] s : spans) {
            if (s != null && s.length >= 2 && s[0] <= a + 1e-6 && s[1] >= b - 1e-6) return true;
        }
        return false;
    }

    /**
     * Listener side, one per identified target, confined to the listener's worker thread.
     * {@link #due} costs nothing on almost every decoded block; file work happens once per
     * {@link #CHUNK_SEC} s of heard sound.
     */
    public static final class Writer {
        private final Source src;
        private File dir;
        private String key;
        private boolean open;
        private int next; // first stretch not looked at yet
        private double lastEnd = -1;
        private int written;

        public Writer(Source src) {
            this.src = src;
        }

        /** Stretch files written by this writer so far. */
        public int written() {
            return written;
        }

        /** True when the block that ends at {@code endSec} completes a stretch, or jumped back. */
        public boolean due(double endSec) {
            if (lastEnd >= 0 && endSec < lastEnd - 1.0) return true;
            lastEnd = endSec;
            return next < MAX_CHUNKS && (next + 1) * (double) CHUNK_SEC + SETTLE_SEC <= endSec;
        }

        /**
         * Writes every stretch that is now fully heard and settled; returns how many files were
         * written. A stretch with an unheard cell is passed over; it is looked at again only
         * when the listener hears that part again after a jump back. Never throws.
         */
        public int onHeard(File heardDir, String videoId, long urlHash, String lang, double durationSec,
                           double endSec) {
            int wrote = 0;
            try {
                if (src == null || heardDir == null || videoId == null || videoId.isEmpty()) return 0;
                if (lastEnd >= 0 && endSec < lastEnd - 1.0) {
                    next = Math.max(0, Math.min(next, (int) Math.floor(endSec / CHUNK_SEC)));
                }
                lastEnd = endSec;
                if (!open) {
                    open(heardDir, videoId, urlHash, lang, durationSec);
                    if (!open) return 0;
                }
                List<double[]> spans = null;
                while (next < MAX_CHUNKS && (next + 1) * (double) CHUNK_SEC + SETTLE_SEC <= endSec) {
                    int k = next++;
                    File f = chunkFile(dir, key, k);
                    if (f.isFile() && f.length() == CHUNK_SAMPLES * 2L) continue;
                    if (spans == null) spans = src.spans();
                    if (!covered(spans, k * (double) CHUNK_SEC, (k + 1) * (double) CHUNK_SEC)) continue;
                    float[] pcm = new float[CHUNK_SAMPLES];
                    if (src.copy(k * (double) CHUNK_SEC, pcm, CHUNK_SAMPLES) != CHUNK_SAMPLES) continue;
                    writeChunk(f, pcm);
                    wrote++;
                }
            } catch (IOException | RuntimeException ignored) {
                // The detector reads the network slice instead, as before.
            }
            written += wrote;
            return wrote;
        }

        private void open(File heardDir, String videoId, long urlHash, String lang, double durationSec)
                throws IOException {
            heardDir.mkdirs();
            if (!heardDir.isDirectory()) return;
            String k = Sp41xHeard.key(videoId, urlHash);
            String line = infoLine(lang, durationSec);
            String[] have = readInfo(heardDir, k);
            String[] want = readInfoLine(line);
            // Stretches of another audio track or another length never mix with this one's.
            if (have == null || !have[0].equals(want[0]) || !have[1].equals(want[1])) {
                deleteStream(heardDir, k);
                File tmp = new File(heardDir, k + ".info.tmp");
                try (OutputStream o = new FileOutputStream(tmp)) {
                    o.write(line.getBytes(StandardCharsets.UTF_8));
                }
                LiveHeadCache.move(tmp, infoFile(heardDir, k));
            } else {
                infoFile(heardDir, k).setLastModified(System.currentTimeMillis());
            }
            evict(heardDir, k);
            dir = heardDir;
            key = k;
            open = true;
        }

        private static String[] readInfoLine(String line) {
            String[] p = line.split(" ");
            return new String[]{p[1].substring(5), p[2].substring(4)};
        }

        private static void writeChunk(File f, float[] pcm) throws IOException {
            ByteBuffer b = ByteBuffer.allocate(pcm.length * 2).order(ByteOrder.LITTLE_ENDIAN);
            for (float v : pcm) {
                int s = Math.round(v * 32768f);
                b.putShort((short) Math.max(-32768, Math.min(32767, s)));
            }
            File tmp = new File(f.getPath() + ".tmp");
            try (OutputStream o = new FileOutputStream(tmp)) {
                o.write(b.array());
            }
            LiveHeadCache.move(tmp, f);
        }

        /** Keeps the newest {@link #MAX_STREAMS} streams (by their info file), this one included. */
        private static void evict(File heardDir, String keep) {
            File[] infos = heardDir.listFiles((d, n) -> n.endsWith(".info"));
            if (infos == null || infos.length <= MAX_STREAMS) return;
            Arrays.sort(infos, Comparator.comparingLong(File::lastModified));
            int drop = infos.length - MAX_STREAMS;
            for (File info : infos) {
                if (drop <= 0) break;
                String name = info.getName();
                String k = name.substring(0, name.length() - ".info".length());
                if (k.equals(keep)) continue;
                deleteStream(heardDir, k);
                drop--;
            }
        }
    }

    /** One window request's outcome: the samples, or why the network must be read instead. */
    public static final class Read {
        /** Raw 4 kHz mono samples of the window, or null. */
        public final float[] pcm;
        /** "heard", or the reason for a miss: no-info, other-length, not-heard, outside. */
        public final String why;

        Read(float[] pcm, String why) {
            this.pcm = pcm;
            this.why = why;
        }
    }

    /**
     * Detector side: {@code lenSec} seconds of the playing file from {@code startSec} on the file
     * clock, built from stretch files, or a miss. The stream must be this very one (episode id
     * and url hash in the key) and of this length. Reads at most three small files. Never throws.
     */
    public static Read window(File heardDir, String videoId, long urlHash, double durationSec,
                              double startSec, double lenSec) {
        try {
            if (heardDir == null || videoId == null || videoId.isEmpty() || !(lenSec > 0)
                    || !(startSec >= 0) || !Double.isFinite(startSec) || !Double.isFinite(lenSec)) {
                return new Read(null, "outside");
            }
            String key = key(videoId, urlHash);
            String[] info = readInfo(heardDir, key);
            if (info == null) return new Read(null, "no-info");
            double dur;
            try {
                dur = Double.parseDouble(info[1]);
            } catch (NumberFormatException bad) {
                return new Read(null, "no-info");
            }
            if (durationSec > 0 && dur > 0 && Math.abs(dur - durationSec) > DUR_TOL_SEC) {
                return new Read(null, "other-length");
            }
            int n = (int) Math.round(lenSec * Track.SR);
            long first = Math.round(startSec * Track.SR);
            long last = first + n - 1;
            if (n <= 0 || last / CHUNK_SAMPLES >= MAX_CHUNKS) return new Read(null, "outside");
            float[] out = new float[n];
            List<short[]> held = new ArrayList<>();
            int k0 = (int) (first / CHUNK_SAMPLES), k1 = (int) (last / CHUNK_SAMPLES);
            for (int k = k0; k <= k1; k++) {
                short[] c = readChunk(chunkFile(heardDir, key, k));
                if (c == null) return new Read(null, "not-heard");
                held.add(c);
            }
            for (int i = 0; i < n; i++) {
                long at = first + i;
                short[] c = held.get((int) (at / CHUNK_SAMPLES) - k0);
                out[i] = c[(int) (at % CHUNK_SAMPLES)] / 32768f;
            }
            return new Read(out, "heard");
        } catch (RuntimeException bad) {
            return new Read(null, "error");
        }
    }

    /**
     * SP-170: seconds of the head heard without a hole from 0 (whole stretches), for this very stream and length;
     * 0 when the first stretch is missing (a resumed episode), the stream is another or nothing is readable.
     * Reads no samples. Never throws.
     */
    public static double contiguousSec(File heardDir, String videoId, long urlHash, double durationSec) {
        try {
            if (heardDir == null || videoId == null || videoId.isEmpty()) return 0;
            String key = key(videoId, urlHash);
            String[] info = readInfo(heardDir, key);
            if (info == null) return 0;
            double dur;
            try {
                dur = Double.parseDouble(info[1]);
            } catch (NumberFormatException bad) {
                return 0;
            }
            if (durationSec > 0 && dur > 0 && Math.abs(dur - durationSec) > DUR_TOL_SEC) return 0;
            int k = 0;
            while (k < MAX_CHUNKS) {
                File f = chunkFile(heardDir, key, k);
                if (!f.isFile() || f.length() != CHUNK_SAMPLES * 2L) break;
                k++;
            }
            return k * (double) CHUNK_SEC;
        } catch (RuntimeException bad) {
            return 0;
        }
    }

    /** SP-170: the heard head may start at this stretch at the latest (playback starts a few seconds in, so the
     * first stretch is often not whole). */
    static final int HEAD_SPAN_FIRST_MAX = 2;

    /**
     * SP-170: the first unbroken run of whole heard stretches of this very stream and length that starts within the
     * first HEAD_SPAN_FIRST_MAX + 1 stretches: {fromSec, toSec}, or null. Reads no samples. Never throws.
     */
    public static double[] headSpan(File heardDir, String videoId, long urlHash, double durationSec) {
        try {
            if (heardDir == null || videoId == null || videoId.isEmpty()) return null;
            String key = key(videoId, urlHash);
            String[] info = readInfo(heardDir, key);
            if (info == null) return null;
            double dur;
            try {
                dur = Double.parseDouble(info[1]);
            } catch (NumberFormatException bad) {
                return null;
            }
            if (durationSec > 0 && dur > 0 && Math.abs(dur - durationSec) > DUR_TOL_SEC) return null;
            int k0 = -1;
            for (int k = 0; k <= HEAD_SPAN_FIRST_MAX && k < MAX_CHUNKS; k++) {
                File f = chunkFile(heardDir, key, k);
                if (f.isFile() && f.length() == CHUNK_SAMPLES * 2L) {
                    k0 = k;
                    break;
                }
            }
            if (k0 < 0) return null;
            int k = k0;
            while (k < MAX_CHUNKS) {
                File f = chunkFile(heardDir, key, k);
                if (!f.isFile() || f.length() != CHUNK_SAMPLES * 2L) break;
                k++;
            }
            return new double[]{k0 * (double) CHUNK_SEC, k * (double) CHUNK_SEC};
        } catch (RuntimeException bad) {
            return null;
        }
    }

    private static short[] readChunk(File f) {
        if (!f.isFile() || f.length() != CHUNK_SAMPLES * 2L) return null;
        byte[] b = new byte[CHUNK_SAMPLES * 2];
        try (InputStream in = new FileInputStream(f)) {
            int n = 0;
            while (n < b.length) {
                int r = in.read(b, n, b.length - n);
                if (r < 0) return null;
                n += r;
            }
        } catch (IOException bad) {
            return null;
        }
        short[] s = new short[CHUNK_SAMPLES];
        ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(s);
        return s;
    }
}

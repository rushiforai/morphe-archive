package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Comparator;

/**
 * SP-10 live-head cache: head-only 4 kHz tracks the listener (`LiveEar`) exports while an
 * episode plays, so a later detector run can start from the heard head with zero network bytes
 * and fetch only the unread extension past {@code liveHead.end()}.
 *
 * <p>Layout: {@code filesDir/oneahead/live-head/}, one {@code .oafc} file per
 * {@code (videoId, streamUrlHash, normalizedLang)} key holding a head-only
 * {@link FeatureCache} entry (tail omitted, {@code FLAG_HEAD_ONLY}), written atomically
 * (tmp + rename). At most {@link #MAX_ENTRIES} entries are kept, oldest out first (LRU by
 * last-modified, touched on load like {@code FeatureStore}). No URL or token is ever written:
 * keys carry the episode id, a hex url hash and the normalized language only.
 */
public final class LiveHeadCache {
    /** Max entries kept (LRU by last-modified); live heads are short-lived playback state. */
    public static final int MAX_ENTRIES = 4;

    private final File dir;

    public LiveHeadCache(File dir) {
        this.dir = dir;
        if (dir != null) dir.mkdirs();
    }

    /** One load result: the heard head plus the container duration it was heard from. */
    public static final class Entry {
        public final Track track;
        public final double durationSec;
        public final String language;
        Entry(Track track, double durationSec) {
            this(track, durationSec, "");
        }
        Entry(Track track, double durationSec, String language) {
            this.track = track;
            this.durationSec = durationSec;
            this.language = language == null ? "" : TrackChooser.normalize(language);
        }
    }

    /** File key for {@code (videoId, streamUrlHash, normalizedLang)} (the URL itself is discarded). */
    public static String key(String videoId, long urlHash, String language) {
        String lang = TrackChooser.normalize(language);
        String s = (videoId == null ? "ep" : videoId) + "_" + Long.toHexString(urlHash)
                + (lang.isEmpty() ? "" : "_" + lang);
        return s.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    /**
     * Stores the heard head prefix. Overwrites any older entry for the same key atomically.
     * Never stores an empty track.
     */
    public synchronized void save(String videoId, long urlHash, String language,
                                  double durationSec, Track head) throws IOException {
        if (dir == null) throw new IOException("no dir");
        if (head == null || head.n <= 0) throw new IOException("empty head");
        String lang = TrackChooser.normalize(language);
        EpisodeFeatures e = new EpisodeFeatures(videoId, 0, urlHash,
                lang.isEmpty() ? null : lang, durationSec, head.end(), false, head, null);
        String k = key(videoId, urlHash, language);
        dir.mkdirs();
        File tmp = new File(dir, k + ".tmp"), dst = new File(dir, k + ".oafc");
        try (OutputStream o = new FileOutputStream(tmp)) {
            FeatureCache.write(e, o);
        }
        move(tmp, dst);
        evict();
    }

    /** The heard head for this key, or null on a miss or a corrupt entry (deleted). Never throws. */
    public synchronized Track load(String videoId, long urlHash, String language) {
        Entry e = loadEntry(videoId, urlHash, language);
        return e == null ? null : e.track;
    }

    /** The heard head plus its container duration, or null on a miss or a corrupt entry. Never throws. */
    public synchronized Entry loadEntry(String videoId, long urlHash, String language) {
        if (dir == null) return null;
        File f = new File(dir, key(videoId, urlHash, language) + ".oafc");
        if (!f.isFile()) return null;
        try (InputStream in = new FileInputStream(f)) {
            EpisodeFeatures e = FeatureCache.read(in);
            if (e.head == null || e.head.n <= 0) {
                f.delete();
                return null;
            }
            f.setLastModified(System.currentTimeMillis()); // LRU touch
            return new Entry(e.head, e.duration, e.language);
        } catch (IOException | RuntimeException bad) {
            f.delete(); // corrupt or old version: a miss, re-exported while playing
            return null;
        }
    }

    /**
     * SP-308: loads the longest valid heard head for this exact (videoId, urlHash) stream across
     * any language when the caller has no explicit language filter yet. Verifies stored (id, headHash)
     * so filename prefix collisions can never match another stream.
     */
    public synchronized Entry loadAnyForStream(String videoId, long urlHash) {
        if (dir == null || videoId == null || videoId.isEmpty() || urlHash == 0L) return null;
        String base = key(videoId, urlHash, "");
        File[] fs = dir.listFiles((d, n) -> n.equals(base + ".oafc")
                || (n.startsWith(base + "_") && n.endsWith(".oafc")));
        if (fs == null || fs.length == 0) return null;
        Entry best = null;
        File bestFile = null;
        for (File f : fs) {
            if (!f.isFile()) continue;
            try (InputStream in = new FileInputStream(f)) {
                EpisodeFeatures e = FeatureCache.read(in);
                if (e.head == null || e.head.n <= 0) {
                    f.delete();
                    continue;
                }
                if (!videoId.equals(e.id) || e.headHash != urlHash) continue;
                if (best == null || e.head.end() > best.track.end()) {
                    best = new Entry(e.head, e.duration, e.language);
                    bestFile = f;
                }
            } catch (IOException | RuntimeException bad) {
                f.delete();
            }
        }
        if (bestFile != null) bestFile.setLastModified(System.currentTimeMillis());
        return best;
    }

    synchronized void evict() {
        if (dir == null) return;
        File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc"));
        if (fs == null || fs.length <= MAX_ENTRIES) return;
        Arrays.sort(fs, Comparator.comparingLong(File::lastModified));
        for (int i = 0; i < fs.length - MAX_ENTRIES; i++) {
            try {
                fs[i].delete();
            } catch (RuntimeException ignored) { /* best effort */ }
        }
    }

    static void move(File tmp, File dst) throws IOException {
        try {
            Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}

package app.tikkamasalla.stremio.liveear;

import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * Store format/version marker for the listener's own entries (episode windows and
 * season templates) inside the shared features directory.
 *
 * <p>The directory also holds the audio detector's own feature cache
 * (OneAheadRunner features, DbAudioVerify oneahead_fp is separate), which must NEVER
 * be touched: listener windows always carry a {@code .liveinfo} sidecar (the only
 * writer is LiveEar.writeLiveInfo; the detector never writes one) and listener
 * templates carry a {@code live-<type>} infix (the same convention
 * LiveEarMatch.maybeBuildTemplates uses to tell episodes from templates). Only files
 * matching one of those two marks are ever deleted here.
 *
 * <p>Entries written before the marker existed count as version 0. On the first
 * listener access after an upgrade, stale entries are ignored and deleted lazily and
 * one line is logged:
 * {@code live-ear store version <old> -> <new>: discarded <n> entries}.
 * All entry points are fail-soft and never throw into the caller.
 */
public final class LiveEarStore {
    static final String TAG = "OneAhead";
    /** Current listener store version. Bump when the window/template format changes. */
    static final int VERSION = 1;
    private static final String VERSION_FILE = "liveear.version";

    /** (dir path + old version) combinations already logged by this process. */
    private static final Set<String> logged = new HashSet<String>();

    private LiveEarStore() {
    }

    /**
     * Makes {@code dir} current: reads the marker, and when it is older than
     * {@link #VERSION} deletes stale listener entries (windows with a liveinfo
     * sidecar, live-intro/live-credits templates) without touching the detector's
     * own files. Returns the number of discarded entries (0 when already current).
     * Never throws.
     */
    public static int ensureCurrent(File dir) {
        if (dir == null) return 0;
        if (!dir.exists()) {
            // Fresh install: no features directory yet. Nothing to discard, but the marker must exist
            // before the first window is saved, or the next call (version 0) deletes that window.
            if (!dir.mkdirs() && !dir.isDirectory()) return 0;
            writeVersion(dir, VERSION);
            return 0;
        }
        if (!dir.isDirectory()) return 0;
        int old;
        try {
            old = readVersion(dir);
        } catch (RuntimeException bad) {
            return 0;
        }
        if (old >= VERSION) return 0;
        int discarded = 0;
        try {
            File[] fs = dir.listFiles();
            if (fs != null) {
                for (File f : fs) {
                    String n;
                    try {
                        n = f.getName();
                    } catch (RuntimeException bad) {
                        continue;
                    }
                    if (n.endsWith(".livecache") || n.endsWith(".livecache.tmp") || (n.contains(".livecache.") && n.endsWith(".tmp"))) {
                        try { f.delete(); } catch (RuntimeException bad) { /* best effort */ }
                        continue;
                    }
                    if (!n.endsWith(".oafc")) continue;
                    String base = n.substring(0, n.length() - 5);
                    boolean window = new File(dir, base + ".liveinfo").isFile();
                    boolean template = n.contains("live-intro") || n.contains("live-credits");
                    if (!window && !template) continue; // detector's own entry: never touch
                    try {
                        new File(dir, base + ".liveinfo").delete();
                        new File(dir, base + ".liveinfo.tmp").delete();
                    } catch (RuntimeException bad) { /* best effort */ }
                    try {
                        if (f.delete()) discarded++;
                    } catch (RuntimeException bad) { /* best effort */ }
                }
            }
            writeVersion(dir, VERSION);
        } catch (RuntimeException bad) {
            return discarded;
        }
        logOnce(dir, old, discarded);
        return discarded;
    }

    /** Marker value in {@code dir}: the file content, or 0 when missing/unparsable. */
    static int readVersion(File dir) {
        java.io.BufferedReader r = null;
        try {
            File f = new File(dir, VERSION_FILE);
            if (!f.isFile()) return 0;
            r = new java.io.BufferedReader(new java.io.FileReader(f));
            String line = r.readLine();
            if (line == null) return 0;
            int v = Integer.parseInt(line.trim());
            return v < 0 ? 0 : v;
        } catch (IOException | RuntimeException bad) {
            return 0;
        } finally {
            if (r != null) try { r.close(); } catch (IOException ignored) { /* best effort */ }
        }
    }

    private static void writeVersion(File dir, int v) {
        File tmp = new File(dir, VERSION_FILE + ".tmp");
        File dst = new File(dir, VERSION_FILE);
        try {
            FileWriter w = new FileWriter(tmp);
            try {
                w.write(Integer.toString(v) + "\n");
            } finally {
                try { w.close(); } catch (IOException ignored) { /* best effort */ }
            }
            try {
                tmp.renameTo(dst);
            } catch (RuntimeException bad) { /* best effort */ }
        } catch (IOException bad) { /* best effort: the next access retries */ }
    }

    private static void logOnce(File dir, int old, int discarded) {
        String key;
        try {
            key = dir.getCanonicalPath() + "|" + old;
        } catch (IOException bad) {
            try {
                key = dir.getPath() + "|" + old;
            } catch (RuntimeException worse) {
                return;
            }
        }
        synchronized (logged) {
            if (!logged.add(key)) return;
        }
        try {
            Log.i(TAG, "live-ear store version " + old + " -> " + VERSION
                    + ": discarded " + discarded + " entries");
        } catch (RuntimeException ignored) { /* logging must never break the store */ }
    }

    // ---- SP-142: persisted template build cache metadata (.livecache) --------

    private static File templateCacheFile(File dir, String season, String type) {
        String safe = (season == null ? "" : season).replaceAll("[^A-Za-z0-9._-]", "_");
        return new File(dir, safe + "_live-" + type + ".livecache");
    }

    /**
     * Reads the persisted {@code slot|buildKey} metadata for one season+type template build,
     * or null when absent/unreadable. Never throws.
     */
    static String readTemplateCacheKey(File dir, String season, String type) {
        if (dir == null || season == null || season.isEmpty() || type == null || type.isEmpty()) return null;
        java.io.BufferedReader r = null;
        try {
            File f = templateCacheFile(dir, season, type);
            if (!f.isFile() || f.length() > 8192L) return null;
            r = new java.io.BufferedReader(new java.io.FileReader(f));
            String line = r.readLine();
            if (line == null) return null;
            line = line.trim();
            return line.indexOf('|') > 0 ? line : null;
        } catch (IOException | RuntimeException bad) {
            return null;
        } finally {
            if (r != null) try { r.close(); } catch (IOException ignored) { }
        }
    }

    /**
     * Persists {@code slot|buildKey} atomically via .tmp rename so later episodes and restarts
     * reuse an identical stored template without spending ~58 s rebuilding it. Never throws.
     */
    static void writeTemplateCacheKey(File dir, String season, String type, int slot, String buildKey) {
        if (dir == null || season == null || season.isEmpty() || type == null || type.isEmpty()
                || slot < 0 || buildKey == null || buildKey.isEmpty()) return;
        File dst = templateCacheFile(dir, season, type);
        File tmp = new File(dir, dst.getName() + "." + System.nanoTime() + ".tmp");
        try {
            if (!dir.isDirectory()) dir.mkdirs();
            FileWriter w = new FileWriter(tmp);
            try {
                w.write(slot + "|" + buildKey + "\n");
            } finally {
                try { w.close(); } catch (IOException ignored) { }
            }
            if (!tmp.renameTo(dst)) {
                FileWriter w2 = new FileWriter(dst);
                try {
                    w2.write(slot + "|" + buildKey + "\n");
                } finally {
                    try { w2.close(); } catch (IOException ignored) { }
                    tmp.delete();
                }
            }
        } catch (IOException | RuntimeException bad) {
            try { tmp.delete(); } catch (RuntimeException ignored) { }
        }
    }
}

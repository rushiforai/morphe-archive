package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;

/**
 * On-disk stores. Feature cache: detector int8 files (FeatureCache format), 300 MB total,
 * oldest out first, pinned entries survive eviction. Results: one file per video id, bound
 * to the measured file identity and detector version. Attempts: one line per file per
 * day (at most 2 tries, a finished file is never retried). Corrupt or old-version files are rejected cleanly (deleted
 * for cache/attempts, ignored for results) — a bad file is a miss, never a crash.
 * No URL or token is ever written: keys are episode id + file identity only.
 */
public final class OneAheadStores {
    public static final long FEATURE_CAP = 300_000_000L;
    private OneAheadStores() {}

    public static String key(String episodeId, long size, long hash) {
        String s = (episodeId == null ? "ep" : episodeId) + "_" + size + "_" + Long.toHexString(hash);
        return s.replaceAll("[^A-Za-z0-9._-]", "_");
    }
    /**
     * Language form of the key. A run that chose a language addresses episode_lang_size_hash (the
     * infix keeps size and hash trailing, so keySize and keyHash parse it unchanged); a run with
     * no language keeps the legacy episode_size_hash. Entries without the field are "language
     * unknown": only a no-language run (chooser rules 4 or 5) ever addresses them, so a cached
     * Russian decode is never reused for an English run.
     */
    public static String key(String episodeId, long size, long hash, String language) {
        String lang = TrackChooser.normalize(language);
        if (lang.isEmpty()) return key(episodeId, size, hash);
        String s = (episodeId == null ? "ep" : episodeId) + "_" + lang + "_" + size + "_" + Long.toHexString(hash);
        return s.replaceAll("[^A-Za-z0-9._-]", "_");
    }
    static String hashUrl(String url) { // for planner FileRef.urlHash; the URL itself is discarded
        long h = 1125899906842597L;
        if (url != null) for (int i = 0; i < url.length(); i++) h = 31 * h + url.charAt(i);
        return Long.toHexString(h);
    }
    public static long urlHash(String url) {
        long h = 1125899906842597L;
        if (url != null) for (int i = 0; i < url.length(); i++) h = 31 * h + url.charAt(i);
        return h;
    }

    // ---- feature cache ----------------------------------------------------
    public static final class FeatureStore {
        private final File dir;
        private final Set<String> pinned = new HashSet<>();
        public FeatureStore(File dir) { this.dir = dir; dir.mkdirs(); }
        public synchronized void pin(String k) { pinned.add(k); }
        public synchronized void unpin(String k) { pinned.remove(k); }
        public synchronized boolean has(String k) {
            if (!new File(dir, k + ".oafc").isFile()) return false;
            return !livePartial(k); // a live-ear partial entry is "not cached"
        }

        /** True when the live-ear sidecar marks this key partial (never throws). */
        private boolean livePartial(String k) {
            java.io.BufferedReader r = null;
            try {
                r = new java.io.BufferedReader(new java.io.FileReader(new File(dir, k + ".liveinfo")));
                String line;
                while ((line = r.readLine()) != null) {
                    if (line.trim().equals("status=partial")) return true;
                }
                return false;
            } catch (IOException | RuntimeException bad) {
                return false; // no sidecar (file path) or unreadable: not partial
            } finally {
                if (r != null) try { r.close(); } catch (IOException ignored) { /* best effort */ }
            }
        }

        public synchronized EpisodeFeatures load(String k) {
            File f = new File(dir, k + ".oafc");
            if (!f.isFile() || livePartial(k)) return null;
            try (InputStream in = new FileInputStream(f)) {
                EpisodeFeatures e = FeatureCache.read(in);
                f.setLastModified(System.currentTimeMillis()); // LRU touch
                return e;
            } catch (IOException | RuntimeException bad) {
                f.delete(); // corrupt or old version: a miss, re-derived later
                return null;
            }
        }

        public synchronized void save(String k, EpisodeFeatures e) throws IOException {
            dir.mkdirs();
            File tmp = new File(dir, k + ".tmp"), dst = new File(dir, k + ".oafc");
            try (OutputStream o = new FileOutputStream(tmp)) { FeatureCache.write(e, o); }
            move(tmp, dst);
            evict();
        }

        synchronized void evict() {
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc"));
            if (fs == null) return;
            long total = 0;
            for (File f : fs) total += f.length();
            Arrays.sort(fs, Comparator.comparingLong(File::lastModified));
            for (File f : fs) {
                if (total <= FEATURE_CAP) break;
                String k = f.getName().substring(0, f.getName().length() - 5); // strip the ".oafc" suffix only
                if (pinned.contains(k)) continue;
                long len = f.length();
                if (f.delete()) total -= len;
            }
        }
        /** The stored key for an episode in the run's language, or null. */
        public synchronized String keyForEpisode(String episodeId, String language) {
            String lang = TrackChooser.normalize(language);
            if (lang.isEmpty()) return keyForEpisode(episodeId);
            String prefix = key(episodeId, 0, 0);
            prefix = prefix.substring(0, prefix.length() - 3); // keeps the trailing separator
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc"));
            if (fs == null) return null;
            for (File f : fs) {
                String k = f.getName().substring(0, f.getName().length() - 5);
                if (!k.startsWith(prefix + lang + "_")) continue;
                if (livePartial(k)) continue; // a live-ear partial entry is "not cached"
                try (InputStream in = new FileInputStream(f)) {
                    if (FeatureCache.isCurrent(in)) return k;
                } catch (IOException bad) { /* unreadable: deleted below */ }
                f.delete(); // an old version is a miss: the episode is fetched again
            }
            return null;
        }
        /** The stored key for an episode (its file identity is parsed from the key), or null. */
        public synchronized String keyForEpisode(String episodeId) {
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc"));
            if (fs == null) return null;
            String prefix = key(episodeId, 0, 0);
            prefix = prefix.substring(0, prefix.length() - 3); // keeps the trailing separator
            for (File f : fs) {
                String k = f.getName().substring(0, f.getName().length() - 5);
                if (!k.startsWith(prefix)) continue;
                if (livePartial(k)) continue; // a live-ear partial entry is "not cached"
                try (InputStream in = new FileInputStream(f)) {
                    if (FeatureCache.isCurrent(in)) return k;
                } catch (IOException bad) { /* unreadable: deleted below */ }
                f.delete(); // an old version is a miss: the episode is fetched again
            }
            return null;
        }

        public synchronized long totalBytes() {
            long t = 0; File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc"));
            if (fs != null) for (File f : fs) t += f.length();
            return t;
        }
    }

    /** SP-366: the stored theme song of one episode goes: its end was found wrong. */
    static void dropSong(File storeDir, String videoId) {
        if (storeDir != null) new ResultStore(new File(storeDir, "results")).dropSources(key(videoId, 0, 0) + ".", OneAheadResult.THEME);
    }

    // ---- results ----------------------------------------------------------
    public static final class ResultStore {
        private static final int MAGIC = 0x4F415253, VERSION = 4;
        private final File dir;
        public ResultStore(File dir) { this.dir = dir; dir.mkdirs(); }

        public synchronized void save(OneAheadResult r) throws IOException {
            dir.mkdirs();
            underLock(r.videoId, () -> { // SP-354: the app process writes the theme stage's song into the same record
                OneAheadResult cur = null;
                try { cur = load(r.videoId, r.fileSize, r.headHash); } catch (RuntimeException bad) { cur = null; }
                File tmp = new File(dir, key(r.videoId, 0, 0) + ".tmp");
                File dst = new File(dir, key(r.videoId, 0, 0) + ".oars");
                writeTmp(tmp, sp354WorkerOver(cur, r));
                move(tmp, dst);
            });
        }

        // ---- SP-354: a theme-verified whole song for a file, and its precedence over worker spans ----

        private interface IoBody { void run() throws IOException; }

        private static final Object JVM_LOCK = new Object();
        static final double SP354_TOL_S = 1.0;

        /**
         * SP-354: one record's read-modify-write across the two processes (the app's theme stage, the :oneahead
         * worker): results-locks/<key>.lock held with FileChannel.lock, inside a JVM-wide lock (two FileLocks of one
         * process on one file would throw). Never held across a network read.
         */
        private void underLock(String videoId, IoBody body) throws IOException {
            underLockName(key(videoId, 0, 0), body);
        }

        private void underLockName(String recordKey, IoBody body) throws IOException {
            synchronized (JVM_LOCK) {
                File ld = new File(dir.getAbsoluteFile().getParentFile(), dir.getName() + "-locks"); // beside, not in, the records
                ld.mkdirs();
                File lf = new File(ld, recordKey + ".lock");
                try (RandomAccessFile raf = new RandomAccessFile(lf, "rw");
                     java.nio.channels.FileLock fl = raf.getChannel().lock()) {
                    body.run();
                }
            }
        }

        private static OneAheadResult.Segment introOf(OneAheadResult r) { return segOf(r, "intro"); }

        private static OneAheadResult.Segment segOf(OneAheadResult r, String type) {
            if (r != null) for (OneAheadResult.Segment s : r.segments) if (type.equals(s.type)) return s;
            return null;
        }

        /** SP-354 / CR-3: why a verified whole song replaces a held span (it contains it, or overlaps it and is longer); null = the span stays. Pure. */
        public static String songOver(double heldStart, double heldEnd, double start, double end) {
            if (!(start < heldEnd && heldStart < end)) return null;
            return start <= heldStart + SP354_TOL_S && end >= heldEnd - SP354_TOL_S ? "contains"
                    : heldEnd - heldStart < end - start ? "overlaps-shorter" : null;
        }

        private static boolean songOf(OneAheadResult.Segment s) {
            return s != null && OneAheadResult.THEME.equals(s.source) && !s.provisional;
        }

        /** r with its segment of {@code song}'s type replaced by {@code song} (other types as in r). */
        private static OneAheadResult withSong(OneAheadResult r, OneAheadResult.Segment song, boolean songOnly) {
            OneAheadResult out = new OneAheadResult(r.videoId, r.fileSize, r.headHash, r.detectorVersion);
            out.fileDurationSec = r.fileDurationSec;
            for (OneAheadResult.Segment s : r.segments) if (!song.type.equals(s.type)) out.segments.add(copySeg(s));
            out.segments.add(copySeg(song));
            out.introTight = r.introTight && !"intro".equals(song.type);
            out.songOnly = songOnly;
            return out;
        }

        private String note(String vid, OneAheadResult.Segment s, String kept, String why) {
            boolean cr = s != null && "credits".equals(s.type);
            String line = String.format(java.util.Locale.US, (cr ? "cr3 store vid=%s credits=%s" : "sp354 store vid=%s intro=%s") + " kept=%s why=%s", vid,
                    s == null ? "none" : String.format(java.util.Locale.US, "%.2f-%.2f", s.start, s.end), kept, why);
            try { android.util.Log.i("OneAhead", line); } catch (Throwable ignored) { /* PC tests */ }
            return line;
        }

        /**
         * SP-354: a worker write never replaces a stored theme-verified whole song with a shorter, partial or other
         * span, nor drops it; only a longer worker span that contains the song replaces it, and only when it is tight
         * (OneAheadResult.introTight) or a song the worker verified itself. CR-3: the same for the ending song. Pure.
         */
        OneAheadResult sp354WorkerOver(OneAheadResult cur, OneAheadResult r) {
            boolean creditsTight = r.creditsTight;
            return songStays(cur, songStays(cur, r, "intro", r.introTight), "credits", creditsTight);
        }

        private OneAheadResult songStays(OneAheadResult cur, OneAheadResult r, String type, boolean tight) {
            OneAheadResult.Segment song = segOf(cur, type);
            if (!songOf(song)) return r;
            OneAheadResult.Segment nu = segOf(r, type);
            boolean overlap = nu != null && nu.start < song.end && song.start < nu.end, whole = tight || songOf(nu);
            if (nu != null && whole && !nu.provisional && nu.start <= song.start + SP354_TOL_S
                    && nu.end >= song.end - SP354_TOL_S && nu.end - nu.start > song.end - song.start) {
                note(r.videoId, nu, "worker", "longer-tight");
                return r;
            }
            note(r.videoId, song, "theme", nu == null ? "credits".equals(type) ? "no-credits" : "no-opening" : !overlap ? "disagree" : !whole ? "partial" : "shorter");
            boolean open = "intro".equals(type) ? cur.songOnly && nu != null && nu.provisional : r.songOnly;
            return withSong(r, song, open); // an early piece finishes no run
        }

        /**
         * SP-354: the theme stage's verified whole song for this exact file (size, head hash) into its record, under
         * the lock: it replaces a stored opening it contains, one it overlaps that is shorter, and a longer one from the
         * worker's compare that is not known to be tight; with no overlap, or any other longer one, the stored opening
         * stays. Other types stay. Returns the decision line.
         */
        public synchronized String saveSongIntro(String videoId, long size, long hash, double durSec, double start,
                                                 double end) throws IOException {
            final String[] line = {""};
            if (videoId == null || videoId.isEmpty() || !(end > start)) return "sp354 store skipped why=bad-span";
            dir.mkdirs();
            underLock(videoId, () -> {
                OneAheadResult cur = null;
                try { cur = load(videoId, size, hash); } catch (RuntimeException bad) { cur = null; }
                OneAheadResult.Segment song = new OneAheadResult.Segment("intro", start, end, false, OneAheadResult.THEME);
                OneAheadResult base = cur != null ? cur : new OneAheadResult(videoId, size, hash, OneAheadResult.DETECTOR_VERSION);
                if (!(base.fileDurationSec > 0)) base.fileDurationSec = durSec;
                OneAheadResult.Segment st = introOf(cur);
                boolean overlap = st != null && start < st.end && st.start < end;
                String over = st == null ? "no-opening" : songOver(st.start, st.end, start, end);
                String why = over != null || !overlap ? over
                        : !cur.introTight && !songOf(st) && !OneAheadResult.BORROWED.equals(st.source) ? "stored-not-tight" : null;
                if (why == null) {
                    line[0] = note(videoId, st, songOf(st) ? "theme" : "worker", overlap ? "stored-longer" : "disagree");
                    return;
                }
                File tmp = new File(dir, key(videoId, 0, 0) + ".tmp");
                File dst = new File(dir, key(videoId, 0, 0) + ".oars");
                // no worker run has finished on this file yet: nothing stored, an early piece alone, or this song before
                boolean open = cur == null || cur.songOnly || cur.segments.size() == 1 && st != null && st.provisional;
                writeTmp(tmp, withSong(base, song, open));
                move(tmp, dst);
                line[0] = note(videoId, song, "theme", why);
            });
            return line[0];
        }

        private static void writeTmp(File tmp, OneAheadResult r) throws IOException {
            CRC32 crc = new CRC32();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream o = new DataOutputStream(bos);
            o.writeInt(MAGIC); o.writeShort(VERSION); o.writeInt(r.detectorVersion);
            o.writeLong(r.fileSize); o.writeLong(r.headHash);
            o.writeInt(r.segments.size());
            for (OneAheadResult.Segment s : r.segments) {
                o.writeUTF(s.type); o.writeDouble(s.start); o.writeDouble(s.end); o.writeBoolean(s.eofAgree); o.writeUTF(s.source);
                o.writeInt(s.refCount); o.writeBoolean(s.startTrough); o.writeBoolean(s.provisional);
            }
            o.writeByte((r.introTight ? 1 : 0) | (r.songOnly ? 2 : 0)); // SP-354: after the segments, an older reader stops before it
            o.flush();
            crc.update(bos.toByteArray());
            try (DataOutputStream f = new DataOutputStream(new FileOutputStream(tmp))) {
                f.write(bos.toByteArray()); f.writeInt((int) crc.getValue());
            }
        }

        /** Copy of one segment (segments are immutable, the list is not). */
        public static OneAheadResult.Segment copySeg(OneAheadResult.Segment s) {
            if (s == null) return null;
            return new OneAheadResult.Segment(s.type, s.start, s.end, s.eofAgree, s.source,
                    s.refCount, s.startTrough, s.provisional);
        }

        /**
         * Merges an overlay onto a base by type: every type present in the overlay replaces
         * the base segment of that type, other base types stay. Never mutates either input.
         */
        public static OneAheadResult mergeOverlay(OneAheadResult base, OneAheadResult overlay) {
            OneAheadResult out = new OneAheadResult(overlay.videoId, overlay.fileSize,
                    overlay.headHash, OneAheadResult.DETECTOR_VERSION);
            out.fileDurationSec = overlay.fileDurationSec > 0 ? overlay.fileDurationSec : base.fileDurationSec;
            java.util.Set<String> over = new java.util.HashSet<String>();
            for (OneAheadResult.Segment s : overlay.segments) over.add(s.type);
            for (OneAheadResult.Segment s : base.segments) {
                if (!over.contains(s.type)) out.segments.add(copySeg(s));
            }
            for (OneAheadResult.Segment s : overlay.segments) out.segments.add(copySeg(s));
            return out;
        }

        /** True when both lists hold the same types with the same edges and sources. */
        static boolean sameSegments(java.util.List<OneAheadResult.Segment> a,
                                    java.util.List<OneAheadResult.Segment> b) {
            if (a == null || b == null) return a == b;
            if (a.size() != b.size()) return false;
            java.util.Map<String, OneAheadResult.Segment> ma = new java.util.HashMap<String, OneAheadResult.Segment>();
            java.util.Map<String, OneAheadResult.Segment> mb = new java.util.HashMap<String, OneAheadResult.Segment>();
            for (OneAheadResult.Segment s : a) {
                if (!ma.containsKey(s.type)) ma.put(s.type, s);
                else return false;
            }
            for (OneAheadResult.Segment s : b) {
                if (!mb.containsKey(s.type)) mb.put(s.type, s);
                else return false;
            }
            if (!ma.keySet().equals(mb.keySet())) return false;
            for (String t : ma.keySet()) {
                OneAheadResult.Segment x = ma.get(t), y = mb.get(t);
                if (x.start != y.start || x.end != y.end) return false;
                if (x.eofAgree != y.eofAgree) return false;
                if (x.refCount != y.refCount || x.startTrough != y.startTrough || x.provisional != y.provisional) return false;
                String xs = x.source == null ? "" : x.source, ys = y.source == null ? "" : y.source;
                if (!xs.equals(ys)) return false;
            }
            return true;
        }

        /**
         * Read-merge-write by type: the overlay's types replace the stored ones, other stored
         * types stay. A record for another file (different size or hash) is not merged, it is
         * overwritten. The tmp file plus atomic rename is the existing crash safety; the load
         * just before the rename merges again when the file changed under us. Only
         * synchronized inside one process; across the two processes a simultaneous write can
         * still lose one side (last rename wins for a type both wrote at once).
         */
        public synchronized void saveMerged(OneAheadResult r) throws IOException {
            if (r == null) return;
            dir.mkdirs();
            underLock(r.videoId, () -> { // SP-354: locked, so the re-read guard is no longer needed
                OneAheadResult cur = null;
                try { cur = load(r.videoId, r.fileSize, r.headHash); } catch (RuntimeException bad) { cur = null; }
                OneAheadResult toSave = cur == null ? r : mergeOverlay(cur, r);
                if (toSave != r) toSave.introTight = introOf(r) != null ? r.introTight : cur.introTight;
                File tmp = new File(dir, key(r.videoId, 0, 0) + ".tmp");
                File dst = new File(dir, key(r.videoId, 0, 0) + ".oars");
                writeTmp(tmp, sp354WorkerOver(cur, toSave));
                move(tmp, dst);
            });
        }

        /** A result file exists for this video id; says nothing about which file it binds to. */
        public synchronized boolean has(String videoId) {
            return new File(dir, key(videoId, 0, 0) + ".oars").isFile();
        }

        /**
         * SP-60 peek: the stored kind without any identity or version check ("intro" when the
         * file shows an intro/OP segment, "no-intro" when it parses but has none, "unreadable"
         * when a file exists but fails to parse, "none" when there is no file; SP-354: "song-only" for the
         * theme stage's song before any finished worker run, which stands for no audio job).
         * Mirrors hasIntroSegment (OneAheadRunner:314).
         */
        public synchronized String peekStoredKind(String videoId) {
            try {
                if (videoId == null) return "none";
                File f = new File(dir, key(videoId, 0, 0) + ".oars");
                if (!f.isFile()) return "none";
                OneAheadResult r = readFile(f, videoId);
                if (r == null || r.segments == null) return "unreadable";
                if (r.songOnly) return "song-only";
                boolean hasProvisionalIntro = false;
                for (OneAheadResult.Segment s : r.segments) {
                    if (s != null && ("intro".equals(s.type) || "OP".equals(s.type))) {
                        if (!s.provisional) return "intro";
                        hasProvisionalIntro = true;
                    }
                }
                return hasProvisionalIntro ? "intro-provisional" : "no-intro";
            } catch (Throwable t) {
                try {
                    File f = new File(dir, key(videoId, 0, 0) + ".oars");
                    return f.isFile() ? "unreadable" : "none";
                } catch (Throwable t2) { return "none"; }
            }
        }

        /**
         * SP-336: removes the segments of the given sources from every stored result whose file name starts with
         * {@code prefix}; a result left with none is deleted. Returns how many files changed.
         */
        public synchronized int dropSources(String prefix, String... sources) {
            int n = 0;
            File[] fs = dir.listFiles((d, name) -> name.startsWith(prefix) && name.endsWith(".oars"));
            if (fs == null) return 0;
            final int[] cnt = {0};
            for (File f : fs) {
                String name = f.getName();
                try {
                    underLockName(name.substring(0, name.length() - ".oars".length()), () -> { // SP-354
                        OneAheadResult r = readFile(f, name);
                        if (r == null) return;
                        boolean any = false;
                        for (java.util.Iterator<OneAheadResult.Segment> it = r.segments.iterator(); it.hasNext(); ) {
                            String src = it.next().source;
                            for (String s : sources) if (s.equals(src)) { it.remove(); any = true; break; }
                        }
                        if (!any) return;
                        if (r.segments.isEmpty()) { if (f.delete()) cnt[0]++; return; }
                        File tmp = new File(dir, name + ".tmp");
                        writeTmp(tmp, r);
                        move(tmp, f);
                        cnt[0]++;
                    });
                } catch (IOException bad) { /* kept: next check retries */ }
            }
            return n + cnt[0];
        }

        /**
         * Removes the stored result file for this video id (a run that ends without a final result takes its early
         * opening back). SP-354: a theme-verified song in it is not the run's own and stays. True when nothing of the
         * run is left: deleted, or only the song's record kept.
         */
        public synchronized boolean delete(String videoId) {
            if (videoId == null) return false;
            final boolean[] gone = {false};
            try { // SP-354: under the record lock, so a concurrent write cannot bring the record back
                underLock(videoId, () -> {
                    File f = new File(dir, key(videoId, 0, 0) + ".oars");
                    OneAheadResult.Segment st = introOf(readFile(f, videoId));
                    if (songOf(st)) note(videoId, st, "theme", "run-taken-back");
                    gone[0] = songOf(st) || f.delete();
                });
            } catch (IOException bad) { return false; }
            return gone[0];
        }

        /** The stored result, or null when absent, corrupt, old-version, or for another file. */
        public synchronized OneAheadResult load(String videoId, long size, long hash) {
            File f = new File(dir, key(videoId, 0, 0) + ".oars");
            OneAheadResult r = readFile(f, videoId);
            return r != null && r.appliesTo(size, hash) ? r : null;
        }

        /**
         * Reads a stored result file for a season scan without binding to a specific release's
         * fileSize/headHash (used by FastIntro partial-template length corroboration when features/
         * holds a stand-in proxy .oafc while results/ holds the playing file's .oars).
         */
        public synchronized OneAheadResult loadAnyFile(File f, String videoId) {
            try {
                if (f == null || !f.isFile()) return null;
                return readFile(f, videoId);
            } catch (RuntimeException bad) {
                return null;
            }
        }

        private static OneAheadResult readFile(File f, String videoId) {
            if (f == null || !f.isFile()) return null;
            try {
                byte[] all = Files.readAllBytes(f.toPath());
                if (all.length < 8) return null;
                CRC32 crc = new CRC32(); crc.update(all, 0, all.length - 4);
                int stored = 0;
                for (int i = all.length - 4; i < all.length; i++) stored = (stored << 8) | (all[i] & 0xFF);
                if ((int) crc.getValue() != stored) return null;
                DataInputStream d = new DataInputStream(new ByteArrayInputStream(all));
                if (d.readInt() != MAGIC) return null;
                int ver = d.readUnsignedShort();
                if (ver != VERSION && ver != 3 && ver != 2) return null;
                int dv = d.readInt(); long fs = d.readLong(); long hh = d.readLong();
                OneAheadResult r = new OneAheadResult(videoId, fs, hh, dv);
                int n = d.readInt();
                if (n < 0 || n > 8) return null;
                for (int i = 0; i < n; i++) {
                    String type = d.readUTF();
                    double s = d.readDouble(), e = d.readDouble();
                    boolean eof = d.readBoolean();
                    String src = d.readUTF();
                    if (ver >= 3) {
                        int rc = d.readInt();
                        boolean st = d.readBoolean();
                        boolean prov = ver >= 4 && d.readBoolean();
                        r.segments.add(new OneAheadResult.Segment(type, s, e, eof, src, rc, st, prov));
                    } else {
                        r.segments.add(new OneAheadResult.Segment(type, s, e, eof, src, 0, false, false));
                    }
                }
                if (d.available() > 4) { int fl = d.readByte(); r.introTight = (fl & 1) != 0; r.songOnly = (fl & 2) != 0; } // SP-354
                return r;
            } catch (IOException | RuntimeException bad) { return null; }
        }

        /**
         * Stored intro start times (seconds) for valid current-version result files matching
         * {@code prefix} (excluding {@code excludeFileName}). Read-order hint only; never throws.
         */
        synchronized List<Double> introStartsForPrefix(String prefix, String excludeFileName, int cap) {
            List<Double> out = new ArrayList<>();
            try {
                if (dir == null || !dir.isDirectory() || prefix == null || prefix.isEmpty()) return out;
                // Boundary-aware sibling match: the old "key minus 3 chars" prefix kept a
                // trailing "_" that only matches siblings continuing with a sanitized
                // separator (colon ids) and never bench ids (show_s01e02 continues with
                // 'e'). Match the season/show base plus one boundary char instead, so S1
                // also never matches S10 ("_1" + "0" is not a boundary).
                String p = prefix.endsWith("_") && prefix.length() > 1
                        ? prefix.substring(0, prefix.length() - 1) : prefix;
                final String b = p;
                File[] fs = dir.listFiles((d, n) -> n.endsWith(".oars") && !n.equals(excludeFileName)
                        && n.length() > b.length() + 5 && n.startsWith(b)
                        && (n.charAt(b.length()) == '_' || n.charAt(b.length()) == 'e'));
                if (fs == null || fs.length == 0) return out;
                Arrays.sort(fs, Comparator.comparing(File::getName));
                // Bound the files opened, not only the usable starts collected: this
                // runs on the fast path before any audio is read, and a show with
                // many old-version result files must not delay it unboundedly.
                int scanned = 0;
                for (File f : fs) {
                    if (out.size() >= cap || ++scanned > cap) break;
                    OneAheadResult r = readFile(f, "");
                    if (r == null || r.detectorVersion != OneAheadResult.DETECTOR_VERSION) continue;
                    for (OneAheadResult.Segment s : r.segments) {
                        if ("intro".equals(s.type) && s.end > s.start && s.start >= 0) {
                            out.add(s.start);
                            break;
                        }
                    }
                }
            } catch (RuntimeException ignored) { }
            return out;
        }
    }

    // ---- attempts (one file gets at most 2 tries per day, a finished file none) ----
    public static final class AttemptLog {
        private final File file;
        public AttemptLog(File dir) { dir.mkdirs(); this.file = new File(dir, "attempts.txt"); }
        /**
         * A newly installed build starts with a clean slate: an older build may have failed for a reason the
         * new one fixes, and its tries must not use up the new build's two per day. The build id is kept
         * beside the log. True when the log was cleared.
         */
        public static synchronized boolean resetOnNewBuild(File dir, String buildId) {
            String want = buildId == null ? "" : buildId.trim();
            if (dir == null || want.isEmpty()) return false;
            try {
                dir.mkdirs();
                File mark = new File(dir, "attempts.build");
                String have = mark.isFile()
                        ? new String(Files.readAllBytes(mark.toPath()), java.nio.charset.StandardCharsets.UTF_8).trim() : "";
                if (want.equals(have)) return false;
                new File(dir, "attempts.txt").delete();
                try (FileWriter w = new FileWriter(mark, false)) { w.write(want); }
                return true;
            } catch (IOException | RuntimeException bad) {
                return false;
            }
        }

        /**
         * SP-60: one fresh search per (episode, build) lives in attempts.txt, cleared by
         * resetOnNewBuild. Class lock (like resetOnNewBuild), UTF-8 throughout. Fail closed:
         * an empty build or an I/O error reads as tried, so a no-intro/unreadable file can
         * never re-search unboundedly.
         */
        public static synchronized boolean sp60Tried(File storeDir, String build, String vid) {
            try {
                String b = build == null ? "" : build.trim();
                if (storeDir == null || vid == null || vid.isEmpty()) return false;
                if (b.isEmpty()) return true;
                resetOnNewBuild(storeDir, b);
                File f = new File(storeDir, "attempts.txt");
                if (!f.isFile()) return false;
                String want = "sp60 " + b + " " + vid;
                for (String l : Files.readAllLines(f.toPath(), java.nio.charset.StandardCharsets.UTF_8)) {
                    if (l.trim().equals(want)) return true;
                }
                return false;
            } catch (IOException | RuntimeException bad) { return true; }
        }

        /** SP-60: consume this build's one fresh search for an episode. Never throws. */
        public static synchronized void sp60Mark(File storeDir, String build, String vid) {
            try {
                String b = build == null ? "" : build.trim();
                if (storeDir == null || b.isEmpty() || vid == null || vid.isEmpty()) return;
                resetOnNewBuild(storeDir, b);
                if (sp60Tried(storeDir, b, vid)) return;
                storeDir.mkdirs();
                Files.write(new File(storeDir, "attempts.txt").toPath(),
                        ("sp60 " + b + " " + vid + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException | RuntimeException ignored) { /* marker is best-effort */ }
        }

        private synchronized List<String> lines() {
            List<String> s = new ArrayList<>(); // a list: identical byte lines must both count
            try {
                if (file.isFile()) for (String l : Files.readAllLines(file.toPath()))
                    if (!l.trim().isEmpty()) s.add(l.trim());
            } catch (IOException | RuntimeException bad) {
                file.delete(); // corrupt log: the next mark starts clean instead of failing every check
                s.clear();
            }
            return s;
        }
        public synchronized boolean attemptedToday(String episodeId, String day) {
            int n = 0;
            for (String l : lines()) {
                if (l.startsWith(day + " " + episodeId + " ")) n++;
                else if (l.startsWith(day + " -" + episodeId + " ")) n--;
            }
            return n > 0;
        }
        /** Tries started for this exact file today (episode id plus size and head hash). */
        public synchronized int attemptsToday(String fileKey, String day) {
            int n = 0;
            String mark = day + " " + fileKey + " ";
            String back = day + " -" + fileKey + " ";
            for (String l : lines()) {
                if (l.startsWith(mark)) n++;
                else if (l.startsWith(back)) n--;
            }
            if (n < 0) n = 0;
            if (n > 99) n = 99;
            return n;
        }
        /** A finished try (done or no-segments) blocks any retry for this file today. */
        public synchronized boolean finishedToday(String fileKey, String day) {
            String done = day + " " + fileKey + ":done";
            for (String l : lines()) if (l.startsWith(done)) return true;
            return false;
        }
        /** Records a finished try; the start mark already counted toward the show cap. */
        public synchronized void markDone(String fileKey, String day) {
            if (finishedToday(fileKey, day)) return;
            try (FileWriter w = new FileWriter(file, true)) {
                w.write(day + " " + fileKey + ":done\n");
            } catch (IOException ignored) { /* see lines() */ }
        }
        /** True when this file may not start another try today: finished or already tried twice. */
        public synchronized boolean blockedToday(String fileKey, String day) {
            return finishedToday(fileKey, day) || attemptsToday(fileKey, day) >= 2;
        }
        public synchronized int showEpisodesToday(String showId, String day) {
            int n = 0;
            for (String l : lines()) {
                if (!l.startsWith(day + " ") || !(l.contains(" show=" + showId + " ") || l.endsWith(" show=" + showId))) continue;
                n += l.startsWith(day + " -") ? -1 : 1;
            }
            return n;
        }
        public synchronized void mark(String episodeId, String showId, String day) {
            try (FileWriter w = new FileWriter(file, true)) {
                w.write(day + " " + episodeId + " show=" + showId + " \n");
            } catch (IOException ignored) { /* see lines() */ }
        }
        /** Takes a mark back: a job stopped by the setting or the heap did not use its attempt. */
        public synchronized void unmark(String episodeId, String showId, String day) {
            try (FileWriter w = new FileWriter(file, true)) {
                w.write(day + " -" + episodeId + " show=" + showId + " \n");
            } catch (IOException ignored) { /* see lines() */ }
        }

        /** Media bytes spent on a day, summed from the same append-only log. */
        public synchronized long bytesToday(String day) {
            long n = 0;
            for (String l : lines()) {
                if (!l.startsWith(day + " bytes=")) continue;
                try { n += Long.parseLong(l.substring(day.length() + 7).trim()); } catch (NumberFormatException ignored) {}
            }
            return n;
        }
        public synchronized void addBytes(String day, long bytes) {
            if (bytes <= 0) return;
            try (FileWriter w = new FileWriter(file, true)) { w.write(day + " bytes=" + bytes + "\n"); }
            catch (IOException ignored) { /* see lines() */ }
        }
    }

    /** File size recorded in a feature-cache key, or 0 when unparsable. */
    public static long keySize(String k) {
        try {
            int a = k.lastIndexOf('_'), b = k.lastIndexOf('_', a - 1);
            return Long.parseLong(k.substring(b + 1, a));
        } catch (RuntimeException bad) { return 0; }
    }

    /** Head hash recorded in a feature-cache key, or 0 when unparsable. */
    public static long keyHash(String k) {
        try {
            return Long.parseUnsignedLong(k.substring(k.lastIndexOf('_') + 1), 16);
        } catch (RuntimeException bad) { return 0; }
    }

    // ---- detector language (the detector's own small store, not the viewer's TrackMemory) ----
    /**
     * What audio language worked for a show (one line per show: "show lang"). Written when a run
     * ends DONE with at least one segment, read as chooser rule 2b on later runs of the same show.
     */
    public static final class DetectorLangStore {
        private final File file;
        public DetectorLangStore(File dir) { dir.mkdirs(); this.file = new File(dir, "detector-lang.txt"); }

        /** The show's remembered detector language (normalized), or "" when none. */
        public synchronized String load(String show) {
            try {
                String key = normKey(show);
                if (key.isEmpty() || !file.isFile()) return "";
                for (String line : Files.readAllLines(file.toPath())) {
                    String l = line == null ? "" : line.trim();
                    if (l.isEmpty() || l.startsWith("#")) continue;
                    int sp = l.indexOf(' ');
                    if (sp <= 0) continue;
                    if (l.substring(0, sp).equals(key)) return TrackChooser.normalize(l.substring(sp + 1));
                }
            } catch (IOException | RuntimeException bad) { /* a bad file is a miss */ }
            return "";
        }

        /** Remembers the language that worked for a show (normalized, "" clears nothing). */
        public synchronized void save(String show, String lang) {
            try {
                String key = normKey(show);
                String norm = TrackChooser.normalize(lang);
                if (key.isEmpty() || norm.isEmpty()) return;
                java.util.LinkedHashMap<String, String> all = new java.util.LinkedHashMap<>();
                if (file.isFile()) {
                    for (String line : Files.readAllLines(file.toPath())) {
                        String l = line == null ? "" : line.trim();
                        if (l.isEmpty() || l.startsWith("#")) continue;
                        int sp = l.indexOf(' ');
                        if (sp <= 0) continue;
                        String k = l.substring(0, sp), v = TrackChooser.normalize(l.substring(sp + 1));
                        if (!k.isEmpty() && !v.isEmpty()) all.put(k, v);
                    }
                }
                all.put(key, norm);
                StringBuilder sb = new StringBuilder();
                for (java.util.Map.Entry<String, String> e : all.entrySet())
                    sb.append(e.getKey()).append(' ').append(e.getValue()).append('\n');
                dir().mkdirs();
                File tmp = new File(dir(), "detector-lang.tmp");
                Files.write(tmp.toPath(), sb.toString().getBytes("UTF-8"));
                move(tmp, file);
            } catch (IOException | RuntimeException bad) { /* remembering is optional */ }
        }

        private File dir() { File p = file.getParentFile(); return p == null ? new File(".") : p; }

        private static String normKey(String show) {
            String s = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(show);
            if (s.isEmpty() && show != null) {
                s = show.trim();
                if (s.length() > 64) s = s.substring(0, 64);
                s = s.replaceAll("[^A-Za-z0-9._:-]", "_");
            }
            return s;
        }
    }

    // ---- played language (what listen-while-playing actually heard, not what the player read) ----
    /**
     * Language of the audio track that was really playing (one line per show:
     * "show lang channels"). Written when listen-while-playing starts on a file
     * with a known language, read as chooser rule 1b on later runs of the same show.
     */
    public static final class PlayedLangStore {
        private final File file;
        public PlayedLangStore(File dir) { dir.mkdirs(); this.file = new File(dir, "played-lang.txt"); }

        /** Heard entry for a show, or null language with 0 channels when none. Never throws. */
        public static final class Entry {
            public final String lang;
            public final int channels;
            Entry(String lang, int channels) { this.lang = lang; this.channels = channels; }
        }

        /** The show's heard language (normalized), or "" when none. */
        public synchronized String load(String show) { return loadEntry(show).lang; }

        /** The show's heard channel count, or 0 when none. */
        public synchronized int loadChannels(String show) { return loadEntry(show).channels; }

        /** The show's heard language and channels (normalized, 0 when unknown). */
        public synchronized Entry loadEntry(String show) {
            try {
                String key = normKey(show);
                if (key.isEmpty() || !file.isFile()) return new Entry("", 0);
                for (String line : Files.readAllLines(file.toPath())) {
                    String l = line == null ? "" : line.trim();
                    if (l.isEmpty() || l.startsWith("#")) continue;
                    String[] parts = l.split("\\s+");
                    if (parts.length < 2 || !parts[0].equals(key)) continue;
                    String norm = TrackChooser.normalize(parts[1]);
                    if (norm.isEmpty()) continue;
                    int ch = 0;
                    if (parts.length >= 3) try { ch = Integer.parseInt(parts[2]); } catch (RuntimeException bad) { ch = 0; }
                    if (ch < 0) ch = 0;
                    return new Entry(norm, ch);
                }
            } catch (IOException | RuntimeException bad) { /* a bad file is a miss */ }
            return new Entry("", 0);
        }

        /** Remembers the heard language for a show (normalized; und/empty records nothing). */
        public synchronized void save(String show, String lang, int channels) {
            try {
                String key = normKey(show);
                String norm = TrackChooser.normalize(lang);
                if (key.isEmpty() || norm.isEmpty()) return;
                int ch = Math.max(0, channels);
                java.util.LinkedHashMap<String, Entry> all = new java.util.LinkedHashMap<>();
                if (file.isFile()) {
                    for (String line : Files.readAllLines(file.toPath())) {
                        String l = line == null ? "" : line.trim();
                        if (l.isEmpty() || l.startsWith("#")) continue;
                        String[] parts = l.split("\\s+");
                        if (parts.length < 2) continue;
                        String v = TrackChooser.normalize(parts[1]);
                        if (parts[0].isEmpty() || v.isEmpty()) continue;
                        int c = 0;
                        if (parts.length >= 3) try { c = Integer.parseInt(parts[2]); } catch (RuntimeException bad) { c = 0; }
                        all.put(parts[0], new Entry(v, Math.max(0, c)));
                    }
                }
                all.put(key, new Entry(norm, ch));
                StringBuilder sb = new StringBuilder();
                for (java.util.Map.Entry<String, Entry> e : all.entrySet())
                    sb.append(e.getKey()).append(' ').append(e.getValue().lang)
                            .append(' ').append(e.getValue().channels).append('\n');
                dir().mkdirs();
                File tmp = new File(dir(), "played-lang.tmp");
                Files.write(tmp.toPath(), sb.toString().getBytes("UTF-8"));
                move(tmp, file);
            } catch (IOException | RuntimeException bad) { /* remembering is optional */ }
        }

        private File dir() { File p = file.getParentFile(); return p == null ? new File(".") : p; }

        private static String normKey(String show) {
            String s = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(show);
            if (s.isEmpty() && show != null) {
                s = show.trim();
                if (s.length() > 64) s = s.substring(0, 64);
                s = s.replaceAll("[^A-Za-z0-9._:-]", "_");
            }
            return s;
        }
    }

    static void move(File tmp, File dst) throws IOException {
        try { Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
        catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}

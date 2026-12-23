package app.tikkamasalla.stremio.oneahead;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.zip.CRC32;

/**
 * Per-episode Chromaprint code store beside the existing per-show stores: one small
 * blob per episode (about 19 KB for 600 s: 4825 little codes), capped per show so
 * later episodes reuse earlier ones as references. Layout: magic "CCH1", version,
 * count, codes, CRC-32. A corrupt file is a miss (null), never a crash.
 */
public final class ChromaCodeStore {
    static final int MAGIC = 0x43434831; // "CCH1"
    static final int VERSION = 1;
    /**
     * Head blob version (SP-75bfx2): the header carries the playing file's identity
     * (fileSize + headHash) and window length, so a cached head is only reused for the
     * exact same file and window. SP-68's runner tap shares this pair.
     */
    static final int HEAD_VERSION = 3;
    /** Newest episodes kept per show; oldest files fall out first. */
    public static final int MAX_EPISODES_PER_SHOW = 12;
    static final String SUFFIX = ".chroma";

    private ChromaCodeStore() {}

    static String sanitize(String s) {
        if (s == null) s = "";
        String t = s.replaceAll("[^A-Za-z0-9._-]", "_");
        return t.isEmpty() ? "_" : t;
    }

    /** Directory of one show's codes, created on save. */
    static File showDir(File storeDir, String showId) {
        return new File(storeDir, sanitize(showId));
    }

    /** File of one episode's codes. */
    static File fileFor(File storeDir, String showId, String episodeId) {
        return new File(showDir(storeDir, showId), sanitize(episodeId) + SUFFIX);
    }

    /** Saves one episode's codes (atomic rename, LRU touch, per-show cap enforced). */
    public static void save(File storeDir, String showId, String episodeId, int[] codes) throws IOException {
        if (storeDir == null || episodeId == null || codes == null) throw new IOException("bad args");
        File dir = showDir(storeDir, showId);
        dir.mkdirs();
        File dst = new File(dir, sanitize(episodeId) + SUFFIX);
        File tmp = new File(dir, sanitize(episodeId) + ".tmp");
        CRC32 crc = new CRC32();
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream(4 + 4 + 4 + codes.length * 4);
            DataOutputStream o = new DataOutputStream(bos);
            o.writeInt(MAGIC);
            o.writeInt(VERSION);
            o.writeInt(codes.length);
            for (int c : codes) o.writeInt(c);
            o.flush();
            byte[] body = bos.toByteArray();
            crc.update(body);
            DataOutputStream f = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp), 32768));
            try {
                f.write(body);
                f.writeInt((int) crc.getValue());
            } finally {
                f.close();
            }
        } catch (IOException bad) {
            tmp.delete();
            throw bad;
        }
        try {
            java.nio.file.Files.move(tmp.toPath(), dst.toPath(),
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.nio.file.AtomicMoveNotSupportedException again) {
            java.nio.file.Files.move(tmp.toPath(), dst.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        dst.setLastModified(System.currentTimeMillis());
        evict(dir);
    }

    /** Loads one episode's codes, or null on miss/corrupt/version skew (LRU touch on hit). */
    public static int[] load(File storeDir, String showId, String episodeId) {
        if (storeDir == null || episodeId == null) return null;
        File f = fileFor(storeDir, showId, episodeId);
        if (!f.isFile()) return null;
        try {
            byte[] all = java.nio.file.Files.readAllBytes(f.toPath());
            if (all.length < 16) return null;
            CRC32 crc = new CRC32();
            crc.update(all, 0, all.length - 4);
            int stored = ((all[all.length - 4] & 0xFF) << 24) | ((all[all.length - 3] & 0xFF) << 16)
                    | ((all[all.length - 2] & 0xFF) << 8) | (all[all.length - 1] & 0xFF);
            if ((int) crc.getValue() != stored) return null;
            DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(f), 32768));
            try {
                if (in.readInt() != MAGIC || in.readInt() != VERSION) return null;
                int n = in.readInt();
                if (n < 0 || n > 40000) return null;
                int[] codes = new int[n];
                for (int i = 0; i < n; i++) codes[i] = in.readInt();
                f.setLastModified(System.currentTimeMillis());
                return codes;
            } finally {
                in.close();
            }
        } catch (IOException | RuntimeException bad) {
            return null;
        }
    }

    /** Episode ids with a stored blob, oldest first. Never throws. */
    public static List<String> listEpisodes(File storeDir, String showId) {
        List<String> out = new ArrayList<String>();
        try {
            File dir = showDir(storeDir, showId);
            File[] fs = dir.listFiles();
            if (fs == null) return out;
            Arrays.sort(fs, Comparator.comparingLong(File::lastModified));
            for (File f : fs) {
                String n = f.getName();
                if (f.isFile() && n.endsWith(SUFFIX)) out.add(n.substring(0, n.length() - SUFFIX.length()));
            }
        } catch (RuntimeException ignored) { }
        return out;
    }

    /** Drops oldest blobs past the per-show cap. Never throws. */
    static void evict(File dir) {
        try {
            File[] fs = dir.listFiles((d, n) -> n.endsWith(SUFFIX));
            if (fs == null || fs.length <= MAX_EPISODES_PER_SHOW) return;
            Arrays.sort(fs, Comparator.comparingLong(File::lastModified));
            for (int i = 0; i < fs.length - MAX_EPISODES_PER_SHOW; i++) fs[i].delete();
        } catch (RuntimeException ignored) { }
    }

    /**
     * Saves one playing-episode head: the header stores the playing file's identity
     * and window next to the codes. A blob without a matching identity is never
     * reused. Unknown identity refuses: nothing unscoped is ever stored.
     */
    public static void saveHead(File storeDir, String showId, String episodeId,
            long fileSize, long headHash, long winMs, int[] codes) throws IOException {
        if (storeDir == null || episodeId == null || codes == null) throw new IOException("bad args");
        if (fileSize <= 0 || headHash == 0) throw new IOException("head needs file identity");
        File dir = showDir(storeDir, showId);
        dir.mkdirs();
        File dst = new File(dir, sanitize(episodeId) + SUFFIX);
        File tmp = new File(dir, sanitize(episodeId) + ".tmp");
        CRC32 crc = new CRC32();
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream(
                    4 + 4 + 8 + 8 + 8 + 4 + codes.length * 4);
            DataOutputStream o = new DataOutputStream(bos);
            o.writeInt(MAGIC);
            o.writeInt(HEAD_VERSION);
            o.writeLong(fileSize);
            o.writeLong(headHash);
            o.writeLong(winMs);
            o.writeInt(codes.length);
            for (int c : codes) o.writeInt(c);
            o.flush();
            byte[] body = bos.toByteArray();
            crc.update(body);
            DataOutputStream f = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp), 32768));
            try {
                f.write(body);
                f.writeInt((int) crc.getValue());
            } finally {
                f.close();
            }
        } catch (IOException bad) {
            tmp.delete();
            throw bad;
        }
        try {
            java.nio.file.Files.move(tmp.toPath(), dst.toPath(),
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.nio.file.AtomicMoveNotSupportedException again) {
            java.nio.file.Files.move(tmp.toPath(), dst.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        dst.setLastModified(System.currentTimeMillis());
        evict(dir);
    }

    /**
     * Loads one playing-episode head only when the stored identity and window equal
     * the playing file's; null on any miss, mismatch, or version skew (a legacy
     * blob is a miss, never reused). Never throws.
     */
    public static int[] loadHead(File storeDir, String showId, String episodeId,
            long fileSize, long headHash, long winMs) {
        if (storeDir == null || episodeId == null) return null;
        if (fileSize <= 0 || headHash == 0) return null;
        File f = fileFor(storeDir, showId, episodeId);
        if (!f.isFile()) return null;
        try {
            byte[] all = java.nio.file.Files.readAllBytes(f.toPath());
            if (all.length < 4 + 4 + 8 + 8 + 8 + 4 + 4) return null;
            CRC32 crc = new CRC32();
            crc.update(all, 0, all.length - 4);
            int stored = ((all[all.length - 4] & 0xFF) << 24) | ((all[all.length - 3] & 0xFF) << 16)
                    | ((all[all.length - 2] & 0xFF) << 8) | (all[all.length - 1] & 0xFF);
            if ((int) crc.getValue() != stored) return null;
            DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(f), 32768));
            try {
                if (in.readInt() != MAGIC || in.readInt() != HEAD_VERSION) return null;
                if (in.readLong() != fileSize || in.readLong() != headHash) return null;
                if (in.readLong() != winMs) return null;
                int n = in.readInt();
                if (n < 0 || n > 40000) return null;
                int[] codes = new int[n];
                for (int i = 0; i < n; i++) codes[i] = in.readInt();
                f.setLastModified(System.currentTimeMillis());
                return codes;
            } finally {
                in.close();
            }
        } catch (IOException | RuntimeException bad) {
            return null;
        }
    }
}

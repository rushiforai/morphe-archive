package dev.materialtidal.extension.tidal.player.lyrics;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels.LyricLineData;
import dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels.SyllableLyricsDocument;
import dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels.SyllableSpan;
import dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels.WordGroup;

/**
 * Pure-Java persistent LRU disk cache for {@link SyllableLyricsDocument} (including negative
 * lookups so tracks without community lyrics do not repeatedly hit all providers on restart).
 */
public final class SyllableLyricsDiskCache {

    public static final long POSITIVE_TTL_MS = 30L * 24L * 60L * 60L * 1000L; // 30 days
    public static final long NEGATIVE_TTL_MS = 24L * 60L * 60L * 1000L;       // 24 hours
    private static final int MAGIC = 0x4D544C31; // "MTL1"
    private static final String CACHE_DIR_NAME = "mt_lyrics_v1";

    public static final class DiskLookupResult {
        public final boolean hit;
        public final SyllableLyricsDocument document; // null on negative cache hit

        public DiskLookupResult(boolean hit, SyllableLyricsDocument document) {
            this.hit = hit;
            this.document = document;
        }
    }

    private static volatile File cacheDir;
    private static volatile int maxFiles = 400;

    private SyllableLyricsDiskCache() {
    }

    public static void setCacheRootDir(File cacheRootDir) {
        if (cacheRootDir != null) {
            File dir = new File(cacheRootDir, CACHE_DIR_NAME);
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            cacheDir = dir;
        }
    }

    public static void setMaxFiles(int limit) {
        maxFiles = Math.max(50, limit);
    }

    public static DiskLookupResult get(String cacheKey, long nowMs) {
        File dir = cacheDir;
        if (dir == null || cacheKey == null || cacheKey.isEmpty()) {
            return new DiskLookupResult(false, null);
        }
        File file = fileForKey(dir, cacheKey);
        if (!file.isFile()) {
            return new DiskLookupResult(false, null);
        }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(file))) {
            if (dis.readInt() != MAGIC) {
                return new DiskLookupResult(false, null);
            }
            String storedKey = dis.readUTF();
            if (!cacheKey.equals(storedKey)) {
                return new DiskLookupResult(false, null);
            }
            long storedAtMs = dis.readLong();
            boolean hasDoc = dis.readBoolean();
            long ttl = hasDoc ? POSITIVE_TTL_MS : NEGATIVE_TTL_MS;
            if (Math.max(0L, nowMs - storedAtMs) > ttl) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
                return new DiskLookupResult(false, null);
            }
            if (!hasDoc) {
                //noinspection ResultOfMethodCallIgnored
                file.setLastModified(nowMs);
                return new DiskLookupResult(true, null);
            }
            String provider = dis.readUTF();
            boolean hasWordOrSyl = dis.readBoolean();
            boolean isLineSynced = dis.readBoolean();
            boolean isAiAligned = dis.readBoolean();
            int lineCount = dis.readInt();
            if (lineCount < 0 || lineCount > 5000) {
                return new DiskLookupResult(false, null);
            }
            List<LyricLineData> lines = new ArrayList<>(lineCount);
            for (int i = 0; i < lineCount; i++) {
                String fullText = dis.readUTF();
                long startMs = dis.readLong();
                long endMs = dis.readLong();
                boolean isOpposite = dis.readBoolean();
                boolean isBreak = dis.readBoolean();
                List<WordGroup> words = readWords(dis);
                List<WordGroup> bgWords = readWords(dis);
                lines.add(new LyricLineData(fullText, startMs, endMs, words, bgWords, isOpposite, isBreak));
            }
            //noinspection ResultOfMethodCallIgnored
            file.setLastModified(nowMs);
            return new DiskLookupResult(
                    true,
                    new SyllableLyricsDocument(provider, hasWordOrSyl, isLineSynced, isAiAligned, lines)
            );
        } catch (Throwable ignored) {
            return new DiskLookupResult(false, null);
        }
    }

    public static void put(String cacheKey, SyllableLyricsDocument doc, long nowMs) {
        File dir = cacheDir;
        if (dir == null || cacheKey == null || cacheKey.isEmpty()) {
            return;
        }
        File target = fileForKey(dir, cacheKey);
        File tmp = new File(dir, target.getName() + ".tmp");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream(4096);
            try (DataOutputStream dos = new DataOutputStream(baos)) {
                dos.writeInt(MAGIC);
                dos.writeUTF(cacheKey);
                dos.writeLong(nowMs);
                dos.writeBoolean(doc != null);
                if (doc != null) {
                    dos.writeUTF(doc.providerName != null ? doc.providerName : "");
                    dos.writeBoolean(doc.hasWordOrSyllableTiming);
                    dos.writeBoolean(doc.isLineSynced);
                    dos.writeBoolean(doc.isAiAligned);
                    dos.writeInt(doc.lines.size());
                    for (LyricLineData line : doc.lines) {
                        dos.writeUTF(line.fullText != null ? line.fullText : "");
                        dos.writeLong(line.startMs);
                        dos.writeLong(line.endMs);
                        dos.writeBoolean(line.isOppositeSide);
                        dos.writeBoolean(line.isInstrumentalBreak);
                        writeWords(dos, line.words);
                        writeWords(dos, line.bgWords);
                    }
                }
            }
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(baos.toByteArray());
                fos.flush();
            }
            if (target.exists()) {
                //noinspection ResultOfMethodCallIgnored
                target.delete();
            }
            if (!tmp.renameTo(target)) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
            pruneIfNeeded(dir);
        } catch (Throwable ignored) {
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    public static void clearAll() {
        File dir = cacheDir;
        if (dir != null && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
        }
    }

    public static int getFileCount() {
        File dir = cacheDir;
        if (dir == null || !dir.isDirectory()) {
            return 0;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return 0;
        }
        int c = 0;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".bin")) {
                c++;
            }
        }
        return c;
    }

    private static List<WordGroup> readWords(DataInputStream dis) throws Exception {
        int count = dis.readInt();
        if (count < 0 || count > 1000) {
            throw new IllegalStateException("Corrupt word count");
        }
        List<WordGroup> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String text = dis.readUTF();
            boolean trailing = dis.readBoolean();
            long sMs = dis.readLong();
            long eMs = dis.readLong();
            boolean isBg = dis.readBoolean();
            int sylCount = dis.readInt();
            if (sylCount < 0 || sylCount > 256) {
                throw new IllegalStateException("Corrupt syllable count");
            }
            List<SyllableSpan> syls = new ArrayList<>(sylCount);
            for (int j = 0; j < sylCount; j++) {
                String st = dis.readUTF();
                long ss = dis.readLong();
                long se = dis.readLong();
                syls.add(new SyllableSpan(st, ss, se));
            }
            list.add(new WordGroup(text, trailing, syls, sMs, eMs, isBg));
        }
        return list;
    }

    private static void writeWords(DataOutputStream dos, List<WordGroup> words) throws Exception {
        dos.writeInt(words != null ? words.size() : 0);
        if (words == null) {
            return;
        }
        for (WordGroup wg : words) {
            dos.writeUTF(wg.text != null ? wg.text : "");
            dos.writeBoolean(wg.trailingSpace);
            dos.writeLong(wg.startMs);
            dos.writeLong(wg.endMs);
            dos.writeBoolean(wg.isBackground);
            dos.writeInt(wg.syllables.size());
            for (SyllableSpan sp : wg.syllables) {
                dos.writeUTF(sp.text != null ? sp.text : "");
                dos.writeLong(sp.startMs);
                dos.writeLong(sp.endMs);
            }
        }
    }

    private static void pruneIfNeeded(File dir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        List<File> bins = new ArrayList<>(files.length);
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".bin")) {
                bins.add(f);
            }
        }
        int limit = maxFiles;
        if (bins.size() <= limit) {
            return;
        }
        bins.sort(Comparator.comparingLong(File::lastModified));
        int toRemove = bins.size() - Math.max(10, (limit * 4) / 5);
        for (int i = 0; i < toRemove && i < bins.size(); i++) {
            //noinspection ResultOfMethodCallIgnored
            bins.get(i).delete();
        }
    }

    private static File fileForKey(File dir, String key) {
        return new File(dir, sha256Hex(key) + ".bin");
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte b : dig) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return Integer.toHexString(Arrays.hashCode(input.toCharArray()));
        }
    }
}

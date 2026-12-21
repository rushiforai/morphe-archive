package dev.electroundead.gboardvoice.yandexdict;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Fast, zero-GC-friendly reader for compact YDIC v1 binary dictionaries.
 *
 * Layout (big-endian):
 *   Header (32 bytes):
 *     0..3   "YDIC"
 *     4..7   version = 1
 *     8..11  wordCount
 *     12..15 biCount
 *     16..19 wordsOffset (32)
 *     20..23 biOffset
 *     24..27 poolOffset
 *     28..31 poolSize
 *   Word table (wordCount * 8 bytes, sorted ascending by UTF-8 bytes):
 *     poolOff (int32), poolLen (uint16), score (uint16)
 *   Bigram table (biCount * 20 bytes, sorted ascending by unsigned 64-bit FNV-1a hash):
 *     hash (int64), w1 (int32), w2 (int32), w3 (int32)   (-1 if absent)
 *   UTF-8 string pool (poolSize bytes)
 */
public final class YandexDictEngine {
    private static final int MAGIC_YDIC = 0x59444943; // "YDIC"
    private static final int SUPPORTED_VERSION = 1;
    private static final int HEADER_SIZE = 32;
    private static final int WORD_ENTRY_SIZE = 8;
    private static final int BI_ENTRY_SIZE = 20;
    private static final int MAX_PREFIX_SCAN = 2048;

    private final ByteBuffer buffer;
    private final int wordCount;
    private final int biCount;
    private final int wordsOffset;
    private final int biOffset;
    private final int poolOffset;
    private final int poolSize;
    private final String sourceLabel;

    private YandexDictEngine(
            ByteBuffer buffer,
            int wordCount,
            int biCount,
            int wordsOffset,
            int biOffset,
            int poolOffset,
            int poolSize,
            String sourceLabel) {
        this.buffer = buffer;
        this.wordCount = wordCount;
        this.biCount = biCount;
        this.wordsOffset = wordsOffset;
        this.biOffset = biOffset;
        this.poolOffset = poolOffset;
        this.poolSize = poolSize;
        this.sourceLabel = sourceLabel;
    }

    public static YandexDictEngine openFile(File file) throws Exception {
        if (file == null || !file.isFile() || file.length() < HEADER_SIZE) {
            throw new IllegalArgumentException("Dictionary file missing or too small");
        }
        try (RandomAccessFile raf = new RandomAccessFile(file, "r");
                FileChannel ch = raf.getChannel()) {
            ByteBuffer mapped = ch.map(FileChannel.MapMode.READ_ONLY, 0, ch.size());
            return parse(mapped, file.getName());
        }
    }

    public static YandexDictEngine fromBytes(byte[] bytes, String label) {
        return parse(ByteBuffer.wrap(bytes), label == null ? "memory" : label);
    }

    private static YandexDictEngine parse(ByteBuffer buf, String label) {
        ByteBuffer view = buf.duplicate().order(ByteOrder.BIG_ENDIAN);
        if (view.capacity() < HEADER_SIZE) {
            throw new IllegalArgumentException("YDIC header truncated");
        }
        int magic = view.getInt(0);
        int version = view.getInt(4);
        if (magic != MAGIC_YDIC) {
            throw new IllegalArgumentException("Invalid YDIC magic");
        }
        if (version != SUPPORTED_VERSION) {
            throw new IllegalArgumentException("Unsupported YDIC version: " + version);
        }
        int wordCount = view.getInt(8);
        int biCount = view.getInt(12);
        int wordsOffset = view.getInt(16);
        int biOffset = view.getInt(20);
        int poolOffset = view.getInt(24);
        int poolSize = view.getInt(28);
        if (wordCount < 0 || biCount < 0 || wordsOffset < HEADER_SIZE || poolSize < 0) {
            throw new IllegalArgumentException("Corrupt YDIC header counts");
        }
        long minEnd = (long) poolOffset + poolSize;
        if (minEnd > view.capacity()) {
            throw new IllegalArgumentException("YDIC file truncated");
        }
        return new YandexDictEngine(
                view, wordCount, biCount, wordsOffset, biOffset, poolOffset, poolSize, label);
    }

    public int getWordCount() {
        return wordCount;
    }

    public int getBigramContextCount() {
        return biCount;
    }

    public String getSourceLabel() {
        return sourceLabel;
    }

    /** Returns up to {@code limit} best completions matching {@code prefix}, ranked by score desc. */
    public List<String> lookupPrefix(String prefix, int limit) {
        if (prefix == null || limit <= 0 || wordCount == 0) {
            return Collections.emptyList();
        }
        String norm = prefix.trim().toLowerCase();
        if (norm.isEmpty()) {
            return Collections.emptyList();
        }
        byte[] needle = norm.getBytes(StandardCharsets.UTF_8);
        int start = lowerBoundWord(needle);
        if (start >= wordCount) {
            return Collections.emptyList();
        }

        List<Candidate> found = new ArrayList<>(Math.min(limit * 4, 64));
        int scanned = 0;
        for (int i = start; i < wordCount && scanned < MAX_PREFIX_SCAN; i++, scanned++) {
            int entryPos = wordsOffset + i * WORD_ENTRY_SIZE;
            int off = buffer.getInt(entryPos);
            int len = buffer.getShort(entryPos + 4) & 0xFFFF;
            if (!hasPrefix(off, len, needle)) {
                break;
            }
            // Skip exact match if user already typed the full word? Keep it ranked slightly lower
            // so completions come first when available.
            int score = buffer.getShort(entryPos + 6) & 0xFFFF;
            boolean exact = (len == needle.length);
            found.add(new Candidate(i, exact ? (score / 2) : score, len));
        }
        if (found.isEmpty()) {
            return Collections.emptyList();
        }
        found.sort(new Comparator<Candidate>() {
            @Override
            public int compare(Candidate a, Candidate b) {
                int c = Integer.compare(b.score, a.score);
                if (c != 0) return c;
                return Integer.compare(a.length, b.length);
            }
        });
        int outCount = Math.min(limit, found.size());
        List<String> out = new ArrayList<>(outCount);
        for (int i = 0; i < outCount; i++) {
            out.add(readWord(found.get(i).wordIndex));
        }
        return out;
    }

    /** Returns up to {@code limit} predicted next words following {@code prevWord}. */
    public List<String> lookupNext(String prevWord, int limit) {
        if (prevWord == null || limit <= 0 || biCount == 0) {
            return Collections.emptyList();
        }
        String norm = prevWord.trim().toLowerCase();
        if (norm.isEmpty()) {
            return Collections.emptyList();
        }
        long hash = fnv1a64(norm.getBytes(StandardCharsets.UTF_8));
        int idx = binarySearchBigram(hash);
        if (idx < 0) {
            return Collections.emptyList();
        }
        int entryPos = biOffset + idx * BI_ENTRY_SIZE;
        List<String> out = new ArrayList<>(Math.min(limit, 3));
        for (int slot = 0; slot < 3 && out.size() < limit; slot++) {
            int wordIdx = buffer.getInt(entryPos + 8 + slot * 4);
            if (wordIdx >= 0 && wordIdx < wordCount) {
                out.add(readWord(wordIdx));
            }
        }
        return out;
    }

    public String readWord(int index) {
        int entryPos = wordsOffset + index * WORD_ENTRY_SIZE;
        int off = buffer.getInt(entryPos);
        int len = buffer.getShort(entryPos + 4) & 0xFFFF;
        byte[] out = new byte[len];
        ByteBuffer dup = buffer.duplicate();
        dup.position(poolOffset + off);
        dup.get(out, 0, len);
        return new String(out, StandardCharsets.UTF_8);
    }

    private int lowerBoundWord(byte[] needle) {
        int lo = 0;
        int hi = wordCount;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            int entryPos = wordsOffset + mid * WORD_ENTRY_SIZE;
            int off = buffer.getInt(entryPos);
            int len = buffer.getShort(entryPos + 4) & 0xFFFF;
            if (comparePoolBytes(off, len, needle) < 0) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    private int comparePoolBytes(int off, int len, byte[] needle) {
        int min = Math.min(len, needle.length);
        int base = poolOffset + off;
        for (int i = 0; i < min; i++) {
            int a = buffer.get(base + i) & 0xFF;
            int b = needle[i] & 0xFF;
            if (a != b) {
                return a - b;
            }
        }
        return len - needle.length;
    }

    private boolean hasPrefix(int off, int len, byte[] prefix) {
        if (len < prefix.length) {
            return false;
        }
        int base = poolOffset + off;
        for (int i = 0; i < prefix.length; i++) {
            if ((buffer.get(base + i) & 0xFF) != (prefix[i] & 0xFF)) {
                return false;
            }
        }
        return true;
    }

    private int binarySearchBigram(long hash) {
        int lo = 0;
        int hi = biCount - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long midHash = buffer.getLong(biOffset + mid * BI_ENTRY_SIZE);
            int cmp = Long.compareUnsigned(midHash, hash);
            if (cmp < 0) {
                lo = mid + 1;
            } else if (cmp > 0) {
                hi = mid - 1;
            } else {
                return mid;
            }
        }
        return -1;
    }

    public static long fnv1a64(byte[] bytes) {
        long h = 0xcbf29ce484222325L;
        for (byte b : bytes) {
            h ^= (b & 0xFFL);
            h *= 0x100000001b3L;
        }
        return h;
    }

    private static final class Candidate {
        final int wordIndex;
        final int score;
        final int length;

        Candidate(int wordIndex, int score, int length) {
            this.wordIndex = wordIndex;
            this.score = score;
            this.length = length;
        }
    }
}

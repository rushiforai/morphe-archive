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

    /** Returns the index of {@code word} (exact UTF-8 match) or -1. */
    public int indexOfWord(String word) {
        if (word == null || word.isEmpty() || wordCount == 0) {
            return -1;
        }
        byte[] needle = word.getBytes(StandardCharsets.UTF_8);
        int i = lowerBoundWord(needle);
        if (i >= wordCount) {
            return -1;
        }
        int entryPos = wordsOffset + i * WORD_ENTRY_SIZE;
        int off = buffer.getInt(entryPos);
        int len = buffer.getShort(entryPos + 4) & 0xFFFF;
        return comparePoolBytes(off, len, needle) == 0 ? i : -1;
    }

    public boolean containsWord(String word) {
        if (word == null) return false;
        return indexOfWord(word) >= 0 || indexOfWord(word.toLowerCase()) >= 0;
    }

    public int scoreAt(int index) {
        return buffer.getShort(wordsOffset + index * WORD_ENTRY_SIZE + 6) & 0xFFFF;
    }

    private static final String CORRECTION_ALPHABET = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя";
    private static final int COMPLETION_PENALTY = 3000;
    private static final int EDIT_COMPLETION_PENALTY = 7000;
    private static final int MAX_COMPLETION_SCAN = 64;

    /**
     * Returns the best dictionary replacement for a word that is not in the dictionary:
     * one edit away (delete / transpose / substitute / insert), or a short completion of
     * the word or of one of its edits. Returns null when the word is known or nothing
     * frequent enough is found.
     */
    public String findCorrection(String word, int minScore) {
        if (word == null || wordCount == 0) {
            return null;
        }
        String w = word.toLowerCase();
        if (w.length() < 3 || containsWord(word)) {
            return null;
        }
        int bestIndex = -1;
        int bestScore = Integer.MIN_VALUE;
        int[] completions = new int[MAX_COMPLETION_SCAN];

        int n = collectCompletions(w, 2, completions);
        for (int k = 0; k < n; k++) {
            int s = scoreAt(completions[k]);
            if (s >= minScore && s - COMPLETION_PENALTY > bestScore) {
                bestScore = s - COMPLETION_PENALTY;
                bestIndex = completions[k];
            }
        }
        int len = w.length();
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        StringBuilder sb = new StringBuilder(len + 1);
        for (int pass = 0; pass < 4; pass++) {
            int limit = pass == 3 ? len + 1 : len;
            for (int i = 0; i < limit; i++) {
                if (pass == 0) {
                    tryEdit(sb, w.substring(0, i) + w.substring(i + 1), seen);
                } else if (pass == 1) {
                    if (i + 1 >= len) continue;
                    tryEdit(sb, w.substring(0, i) + w.charAt(i + 1) + w.charAt(i) + w.substring(i + 2), seen);
                } else {
                    for (int c = 0; c < CORRECTION_ALPHABET.length(); c++) {
                        char ch = CORRECTION_ALPHABET.charAt(c);
                        if (pass == 2) {
                            if (ch == w.charAt(i)) continue;
                            tryEdit(sb, w.substring(0, i) + ch + w.substring(i + 1), seen);
                        } else {
                            tryEdit(sb, w.substring(0, i) + ch + w.substring(i), seen);
                        }
                    }
                }
            }
        }
        seen.remove(w);
        for (String e : seen) {
            int j = indexOfWord(e);
            if (j >= 0) {
                int s = scoreAt(j);
                if (s >= minScore && s > bestScore) {
                    bestScore = s;
                    bestIndex = j;
                }
            }
            if (len >= 4) {
                int m = collectCompletions(e, 1, completions);
                for (int k = 0; k < m; k++) {
                    int s = scoreAt(completions[k]);
                    if (s >= minScore && s - EDIT_COMPLETION_PENALTY > bestScore) {
                        bestScore = s - EDIT_COMPLETION_PENALTY;
                        bestIndex = completions[k];
                    }
                }
            }
        }
        return bestIndex >= 0 ? readWord(bestIndex) : null;
    }

    private static void tryEdit(StringBuilder unused, String candidate, java.util.Set<String> seen) {
        if (!candidate.isEmpty()) {
            seen.add(candidate);
        }
    }

    /** Collects words that start with {@code prefix} and are 1..maxExtra chars longer. */
    private int collectCompletions(String prefix, int maxExtra, int[] out) {
        byte[] needle = prefix.getBytes(StandardCharsets.UTF_8);
        int i = lowerBoundWord(needle);
        int count = 0;
        int prefixChars = prefix.length();
        for (int scanned = 0; i < wordCount && scanned < MAX_PREFIX_SCAN && count < out.length; i++, scanned++) {
            int entryPos = wordsOffset + i * WORD_ENTRY_SIZE;
            int off = buffer.getInt(entryPos);
            int len = buffer.getShort(entryPos + 4) & 0xFFFF;
            if (!hasPrefix(off, len, needle)) {
                break;
            }
            int extraBytes = len - needle.length;
            if (extraBytes <= 0 || extraBytes > maxExtra * 2) {
                continue;
            }
            int extraChars = new String(readBytes(off + needle.length, extraBytes), StandardCharsets.UTF_8).length();
            if (extraChars >= 1 && extraChars <= maxExtra) {
                out[count++] = i;
            }
        }
        return count;
    }

    private byte[] readBytes(int poolOff, int len) {
        byte[] out = new byte[len];
        for (int k = 0; k < len; k++) {
            out[k] = buffer.get(poolOffset + poolOff + k);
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

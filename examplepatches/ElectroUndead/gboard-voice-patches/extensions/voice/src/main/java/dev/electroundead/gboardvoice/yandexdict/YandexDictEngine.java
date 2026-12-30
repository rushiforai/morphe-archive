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
    private static final int DIRECT_SCAN_LIMIT = 4096;
    private static final int HOT_SCORE_THRESHOLD = 20000;

    private final ByteBuffer buffer;
    private final int wordCount;
    private final int biCount;
    private final int wordsOffset;
    private final int biOffset;
    private final int poolOffset;
    private final int poolSize;
    private final String sourceLabel;
    private final int[] hotWordIndices;

    private YandexDictEngine(
            ByteBuffer buffer,
            int wordCount,
            int biCount,
            int wordsOffset,
            int biOffset,
            int poolOffset,
            int poolSize,
            String sourceLabel,
            int[] hotWordIndices) {
        this.buffer = buffer;
        this.wordCount = wordCount;
        this.biCount = biCount;
        this.wordsOffset = wordsOffset;
        this.biOffset = biOffset;
        this.poolOffset = poolOffset;
        this.poolSize = poolSize;
        this.sourceLabel = sourceLabel;
        this.hotWordIndices = hotWordIndices;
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
        int[] hot = buildHotWordIndex(view, wordCount, wordsOffset);
        return new YandexDictEngine(
                view, wordCount, biCount, wordsOffset, biOffset, poolOffset, poolSize, label, hot);
    }

    /**
     * Pre-indexes word indices with score >= HOT_SCORE_THRESHOLD (~3% of a 1.7M dictionary,
     * ~220 KB) in ascending alphabetical wordIndex order so short prefixes ("п", "пр", "при")
     * find exact global top-K matches in < 0.1 ms without scanning hundreds of thousands of words.
     */
    private static int[] buildHotWordIndex(ByteBuffer view, int wordCount, int wordsOffset) {
        if (wordCount <= DIRECT_SCAN_LIMIT) {
            return new int[0];
        }
        int count = 0;
        for (int i = 0; i < wordCount; i++) {
            int score = view.getShort(wordsOffset + i * WORD_ENTRY_SIZE + 6) & 0xFFFF;
            if (score >= HOT_SCORE_THRESHOLD) {
                count++;
            }
        }
        int[] hot = new int[count];
        int k = 0;
        for (int i = 0; i < wordCount; i++) {
            int score = view.getShort(wordsOffset + i * WORD_ENTRY_SIZE + 6) & 0xFFFF;
            if (score >= HOT_SCORE_THRESHOLD) {
                hot[k++] = i;
            }
        }
        return hot;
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
        return lookupPrefixInternal(prefix, limit, null);
    }

    private static final int RARE_PREFIX_SCORE_THRESHOLD = 12000;
    private static final int HIGH_FREQ_CORRECTION_MIN_SCORE = 20000;

    /**
     * Combined suggestion query for the live strip:
     * 1. Exact prefix completions across the full prefix range.
     * 2. If no prefix completions exist (e.g. "приае", "приает"), fall back to typo corrections.
     * 3. If a 4+ letter input only matches ultra-rare prefixes (e.g. "малоко" -> "малакология" /
     *    "малокомплектные"), prepend any high-frequency 1-edit correction (e.g. "молоко").
     */
    public List<String> lookupSuggestions(String word, int limit, int correctionMinScore) {
        if (word == null || limit <= 0 || wordCount == 0) {
            return Collections.emptyList();
        }
        int[] topScore = new int[1];
        List<String> completions = lookupPrefixInternal(word, limit, topScore);
        String trimmed = word.trim();
        if (completions.isEmpty()) {
            if (trimmed.length() >= 3) {
                return lookupCorrections(trimmed, limit, correctionMinScore);
            }
            return completions;
        }
        if (trimmed.length() >= 4 && topScore[0] < RARE_PREFIX_SCORE_THRESHOLD) {
            List<String> corrections = lookupCorrections(
                    trimmed, limit, Math.max(correctionMinScore, HIGH_FREQ_CORRECTION_MIN_SCORE));
            if (!corrections.isEmpty()) {
                List<String> merged = new ArrayList<>(limit);
                for (String c : corrections) {
                    if (!merged.contains(c)) {
                        merged.add(c);
                        if (merged.size() >= limit) return merged;
                    }
                }
                for (String p : completions) {
                    if (!merged.contains(p)) {
                        merged.add(p);
                        if (merged.size() >= limit) return merged;
                    }
                }
                return merged;
            }
        }
        return completions;
    }

    private List<String> lookupPrefixInternal(String prefix, int limit, int[] outTopScore) {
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
        int end = upperBoundPrefix(needle, start);
        if (end <= start) {
            return Collections.emptyList();
        }

        int[] topIdx = new int[limit];
        int[] topScore = new int[limit];
        int[] topLen = new int[limit];
        int topCount = 0;

        int range = end - start;
        boolean usedHotFastPath = false;
        if (range > DIRECT_SCAN_LIMIT && hotWordIndices.length > 0) {
            int hotStart = lowerBoundInt(hotWordIndices, start);
            int hotEnd = lowerBoundInt(hotWordIndices, end);
            for (int h = hotStart; h < hotEnd; h++) {
                int i = hotWordIndices[h];
                int entryPos = wordsOffset + i * WORD_ENTRY_SIZE;
                int len = buffer.getShort(entryPos + 4) & 0xFFFF;
                int score = buffer.getShort(entryPos + 6) & 0xFFFF;
                int eff = (len == needle.length) ? (score / 2) : score;
                topCount = insertTopK(topIdx, topScore, topLen, topCount, limit, i, eff, len);
            }
            // Mathematically exact global top-K whenever the weakest top item >= HOT_SCORE_THRESHOLD,
            // because no excluded entry outside hotWordIndices has score >= HOT_SCORE_THRESHOLD.
            if (topCount >= limit && topScore[topCount - 1] >= HOT_SCORE_THRESHOLD) {
                usedHotFastPath = true;
            }
        }

        if (!usedHotFastPath) {
            topCount = 0;
            for (int i = start; i < end; i++) {
                int entryPos = wordsOffset + i * WORD_ENTRY_SIZE;
                int len = buffer.getShort(entryPos + 4) & 0xFFFF;
                int score = buffer.getShort(entryPos + 6) & 0xFFFF;
                int eff = (len == needle.length) ? (score / 2) : score;
                topCount = insertTopK(topIdx, topScore, topLen, topCount, limit, i, eff, len);
            }
        }

        if (topCount == 0) {
            return Collections.emptyList();
        }
        if (outTopScore != null && outTopScore.length > 0) {
            outTopScore[0] = topScore[0];
        }
        List<String> out = new ArrayList<>(topCount);
        for (int i = 0; i < topCount; i++) {
            out.add(readWord(topIdx[i]));
        }
        return out;
    }

    private static int insertTopK(
            int[] idxArr, int[] scoreArr, int[] lenArr,
            int count, int limit, int idx, int effScore, int len) {
        if (count == limit) {
            int last = limit - 1;
            if (effScore < scoreArr[last] || (effScore == scoreArr[last] && len >= lenArr[last])) {
                return count;
            }
        }
        int pos = count < limit ? count : limit - 1;
        if (count < limit) {
            count++;
        }
        while (pos > 0) {
            int prev = pos - 1;
            if (effScore > scoreArr[prev] || (effScore == scoreArr[prev] && len < lenArr[prev])) {
                idxArr[pos] = idxArr[prev];
                scoreArr[pos] = scoreArr[prev];
                lenArr[pos] = lenArr[prev];
                pos = prev;
            } else {
                break;
            }
        }
        idxArr[pos] = idx;
        scoreArr[pos] = effScore;
        lenArr[pos] = len;
        return count;
    }

    private static int lowerBoundInt(int[] arr, int target) {
        int lo = 0;
        int hi = arr.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (arr[mid] < target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    private int upperBoundPrefix(byte[] needle, int start) {
        int lo = start;
        int hi = wordCount;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            int entryPos = wordsOffset + mid * WORD_ENTRY_SIZE;
            int off = buffer.getInt(entryPos);
            int len = buffer.getShort(entryPos + 4) & 0xFFFF;
            if (hasPrefix(off, len, needle)) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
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
    private static final int STRONG_EXACT_EDIT_SCORE = 28000;

    /**
     * Returns the single best dictionary replacement for an unknown word, or null.
     */
    public String findCorrection(String word, int minScore) {
        List<String> list = lookupCorrections(word, 1, minScore);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Returns up to {@code limit} best dictionary corrections for a word not in the dictionary:
     * one edit away (delete / transpose / substitute / insert), or a short completion of
     * the word or of one of its edits. Ranked by effective score desc.
     */
    public List<String> lookupCorrections(String word, int limit, int minScore) {
        if (word == null || limit <= 0 || wordCount == 0) {
            return Collections.emptyList();
        }
        String w = word.toLowerCase();
        if (w.length() < 3 || containsWord(word)) {
            return Collections.emptyList();
        }

        java.util.HashMap<Integer, Integer> bestByWordIdx = new java.util.HashMap<>();
        int[] compIdx = new int[limit];
        int[] compScore = new int[limit];
        int[] compLen = new int[limit];

        int n = collectTopCompletions(w, 2, limit, compIdx, compScore, compLen);
        for (int k = 0; k < n; k++) {
            int s = compScore[k];
            if (s >= minScore) {
                recordCandidate(bestByWordIdx, compIdx[k], s - COMPLETION_PENALTY);
            }
        }

        int len = w.length();
        java.util.HashSet<String> seen = new java.util.HashSet<>(len * 70);
        for (int pass = 0; pass < 4; pass++) {
            int maxI = pass == 3 ? len + 1 : len;
            for (int i = 0; i < maxI; i++) {
                if (pass == 0) {
                    tryEdit(w.substring(0, i) + w.substring(i + 1), seen);
                } else if (pass == 1) {
                    if (i + 1 >= len) continue;
                    tryEdit(w.substring(0, i) + w.charAt(i + 1) + w.charAt(i) + w.substring(i + 2), seen);
                } else {
                    for (int c = 0; c < CORRECTION_ALPHABET.length(); c++) {
                        char ch = CORRECTION_ALPHABET.charAt(c);
                        if (pass == 2) {
                            if (ch == w.charAt(i)) continue;
                            tryEdit(w.substring(0, i) + ch + w.substring(i + 1), seen);
                        } else {
                            tryEdit(w.substring(0, i) + ch + w.substring(i), seen);
                        }
                    }
                }
            }
        }
        seen.remove(w);

        int strongExactCount = 0;
        for (String e : seen) {
            int j = indexOfWord(e);
            if (j >= 0) {
                int s = scoreAt(j);
                if (s >= minScore) {
                    recordCandidate(bestByWordIdx, j, s);
                    if (s >= STRONG_EXACT_EDIT_SCORE) {
                        strongExactCount++;
                    }
                }
            }
        }

        // Only scan 1-edit short completions (e.g. "приае" -> "приве" + "т" = "привет") when
        // exact 1-edit matches didn't already saturate strong suggestions.
        if (len >= 4 && strongExactCount < limit) {
            int[] editCompIdx = new int[2];
            int[] editCompScore = new int[2];
            int[] editCompLen = new int[2];
            for (String e : seen) {
                int m = collectTopCompletions(e, 1, 2, editCompIdx, editCompScore, editCompLen);
                for (int k = 0; k < m; k++) {
                    int s = editCompScore[k];
                    if (s >= minScore) {
                        recordCandidate(bestByWordIdx, editCompIdx[k], s - EDIT_COMPLETION_PENALTY);
                    }
                }
            }
        }

        if (bestByWordIdx.isEmpty()) {
            return Collections.emptyList();
        }
        List<Candidate> ranked = new ArrayList<>(bestByWordIdx.size());
        for (java.util.Map.Entry<Integer, Integer> entry : bestByWordIdx.entrySet()) {
            int idx = entry.getKey();
            int byteLen = buffer.getShort(wordsOffset + idx * WORD_ENTRY_SIZE + 4) & 0xFFFF;
            ranked.add(new Candidate(idx, entry.getValue(), byteLen));
        }
        ranked.sort(new Comparator<Candidate>() {
            @Override
            public int compare(Candidate a, Candidate b) {
                int c = Integer.compare(b.score, a.score);
                if (c != 0) return c;
                return Integer.compare(a.length, b.length);
            }
        });
        int outCount = Math.min(limit, ranked.size());
        List<String> out = new ArrayList<>(outCount);
        for (int i = 0; i < outCount; i++) {
            out.add(readWord(ranked.get(i).wordIndex));
        }
        return out;
    }

    private static void recordCandidate(java.util.Map<Integer, Integer> map, int idx, int effScore) {
        Integer prev = map.get(idx);
        if (prev == null || effScore > prev) {
            map.put(idx, effScore);
        }
    }

    private static void tryEdit(String candidate, java.util.Set<String> seen) {
        if (!candidate.isEmpty()) {
            seen.add(candidate);
        }
    }

    /**
     * Collects top-K highest-scoring words starting with {@code prefix} that are 1..maxExtra
     * Cyrillic chars (2..maxExtra*2 UTF-8 bytes) longer than {@code prefix}.
     */
    private int collectTopCompletions(
            String prefix, int maxExtra, int limit, int[] topIdx, int[] topScore, int[] topLen) {
        byte[] needle = prefix.getBytes(StandardCharsets.UTF_8);
        int start = lowerBoundWord(needle);
        if (start >= wordCount) {
            return 0;
        }
        int entry0 = wordsOffset + start * WORD_ENTRY_SIZE;
        if (!hasPrefix(buffer.getInt(entry0), buffer.getShort(entry0 + 4) & 0xFFFF, needle)) {
            return 0;
        }
        int end = upperBoundPrefix(needle, start);
        int minBytes = needle.length + 1;
        int maxBytes = needle.length + maxExtra * 2;
        int count = 0;

        if (end - start > DIRECT_SCAN_LIMIT && hotWordIndices.length > 0) {
            int hotStart = lowerBoundInt(hotWordIndices, start);
            int hotEnd = lowerBoundInt(hotWordIndices, end);
            for (int h = hotStart; h < hotEnd; h++) {
                int i = hotWordIndices[h];
                int entryPos = wordsOffset + i * WORD_ENTRY_SIZE;
                int len = buffer.getShort(entryPos + 4) & 0xFFFF;
                if (len < minBytes || len > maxBytes) continue;
                int score = buffer.getShort(entryPos + 6) & 0xFFFF;
                count = insertTopK(topIdx, topScore, topLen, count, limit, i, score, len);
            }
            if (count >= limit && topScore[count - 1] >= HOT_SCORE_THRESHOLD) {
                return count;
            }
            count = 0;
        }

        for (int i = start; i < end; i++) {
            int entryPos = wordsOffset + i * WORD_ENTRY_SIZE;
            int len = buffer.getShort(entryPos + 4) & 0xFFFF;
            if (len < minBytes || len > maxBytes) continue;
            int score = buffer.getShort(entryPos + 6) & 0xFFFF;
            count = insertTopK(topIdx, topScore, topLen, count, limit, i, score, len);
        }
        return count;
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

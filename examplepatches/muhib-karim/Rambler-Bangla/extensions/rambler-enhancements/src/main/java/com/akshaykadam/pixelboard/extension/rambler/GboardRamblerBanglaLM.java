package com.akshaykadam.pixelboard.extension.rambler;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Lightweight 100%-offline statistical Bengali context language model (unigrams + clause-scoped
 * adjacent bigrams quantized from ~7.6M Bengali tokens). Never blocks voice commits on cold boot
 * beyond a single bounded wait, and only alters an observed word when context + confusion skeleton
 * strongly agree.
 */
public final class GboardRamblerBanglaLM {
    private static final double UNK_UNIGRAM_LOG_P = -7.25;
    private static final double BACKOFF_FLOOR_LOG_P = -7.95;
    private static final double BACKOFF_PENALTY = 1.35;
    private static final int TOP_SKEL_WORDS = 20000;
    private static final int TOP_SKEL3_WORDS = 15000;
    private static final int TOP_CON_WORDS = 12000;
    private static final int MAX_BUCKET_ENTRIES = 24;
    private static final int MAX_DISAMBIG_WORDS = 128;
    private static final int MAX_TOKEN_LEN = 48;

    private static final double TRIGRAM_BONUS_CAP = 0.85;
    private static final double COMMON_VALID_UNIGRAM_FLOOR = -5.80;

    private static final HashMap<String, String[]> CONFUSABLE_GROUPS = buildConfusableGroups();
    private static final HashMap<String, String> CURATED_SPLIT_COMPOUNDS = buildCuratedSplitCompounds();
    private static final HashSet<String> BOUND_ENCLITICS = new HashSet<>(Arrays.asList(
            "টা", "টি", "টার", "টির", "টায়", "টিতে", "টাকে", "টাতে",
            "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "গুলোই",
            "খানা", "খানি", "টুকু"));
    private static final HashSet<String> BLOCKED_MERGE_W1 = new HashSet<>(Arrays.asList(
            "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ",
            "সব", "কোন", "কোনো", "যে", "সে", "এই", "ওই", "সেই", "কি", "কী",
            "না", "আর", "বা", "ও", "এ", "তার", "এর", "আমার", "তোমার",
            "করে", "হয়ে", "নিয়ে", "হয়", "তো", "জন"));
    private static final HashSet<String> HOME_MODIFIERS = new HashSet<>(Arrays.asList(
            "একটা", "একটি", "খুব", "অনেক", "বড়", "ছোট", "নতুন", "সুন্দর", "কোন", "কোনো"));

    private static HashMap<String, String> buildCuratedSplitCompounds() {
        String[][] pairs = new String[][] {
                {"বিশ্ব", "বিদ্যালয়", "বিশ্ববিদ্যালয়"},
                {"অর্থ", "নীতি", "অর্থনীতি"},
                {"রাজ", "নীতি", "রাজনীতি"},
                {"প্রধান", "মন্ত্রী", "প্রধানমন্ত্রী"},
                {"বাংলা", "দেশ", "বাংলাদেশ"},
                {"বাংলা", "দেশে", "বাংলাদেশে"},
                {"বাংলা", "দেশের", "বাংলাদেশের"},
                {"যোগা", "যোগ", "যোগাযোগ"},
                {"কিছু", "ক্ষণ", "কিছুক্ষণ"},
                {"অনেক", "ক্ষণ", "অনেকক্ষণ"},
                {"তাড়া", "তাড়ি", "তাড়াতাড়ি"},
                {"ঘোরা", "ঘুরি", "ঘোরাঘুরি"},
                {"আশে", "পাশে", "আশেপাশে"},
                {"কাছা", "কাছি", "কাছাকাছি"},
                {"মোটামু", "টি", "মোটামুটি"},
                {"পড়া", "শোনা", "পড়াশোনা"},
                {"ভালো", "বাসি", "ভালোবাসি"},
                {"রাম", "বলার", "রাম্বলার"},
        };
        HashMap<String, String> map = new HashMap<>(64);
        for (String[] p : pairs) {
            map.put(p[0] + "\u0000" + p[1], p[2]);
        }
        return map;
    }

    private static HashMap<String, String[]> buildConfusableGroups() {
        String[][] groups = new String[][] {
                {"আছে", "আসে"},
                {"পরে", "পড়ে"},
                {"পারে", "পাড়ে"},
                {"খবর", "খাবার"},
                {"ভুল", "ফুল"},
                {"কাজ", "কাছ"},
                {"বৃষ্টি", "দৃষ্টি"},
                {"বাসা", "ভাষা"},
                {"ছাড়া", "সারা", "সাড়া"},
                {"জোরে", "জর্জ"},
                {"দিন", "ডিন", "দীন"},
                {"টাকা", "তাকা"},
                {"আস্তে", "আসতে"},
                {"নামে", "নেম"},
                {"সব", "সাব", "শব"},
                {"বাড়ি", "বারি"},
                {"পড়া", "পরা"},
                {"পড়তে", "পরতে"},
                {"পড়ছে", "পরছে"},
                {"পড়েছে", "পরেছে"},
                {"পড়ি", "পরি"},
                {"পড়েছি", "পরেছি"},
                {"পাড়", "পার"},
                {"কথা", "কোথা"},
                {"জোর", "জোড়"},
                {"জাল", "জল", "ঝাল"},
                {"দান", "ধান", "ডান"},
                {"বন", "বোন"},
                {"বসে", "বাসে"},
                {"ভাত", "বাত"},
                {"মনে", "মানে"},
                {"মাস", "মাছ"},
                {"সোনা", "শোনা"},
                {"সাল", "শাল"},
                {"হাত", "হাট"},
                {"জমা", "জামা"},
                {"ডাক", "ঢাক"},
                {"তারা", "তাড়া"},
                {"ধরা", "ধারা"},
                {"পাতা", "পাঠা"},
                {"গড়া", "গরা"},
                {"ঘোড়া", "ঘোরা"},
                {"ভরা", "ভড়া"},
                {"সরা", "সড়া"},
                {"কড়া", "করা"},
                {"নাড়া", "নারা"},
                {"চাস", "চাষ"},
                {"কুল", "কূল"},
                {"বিনা", "বীণা"},
                {"বানি", "বাণী"},
                {"শাপ", "সাপ"},
                {"শর", "সর"},
                {"নিচ", "নীচ"},
                {"বেস", "বেশ"},
                {"আসি", "আছি", "আশি"},
                {"আসো", "আছো"},
                {"করুন", "করুণ"},
                {"আস", "আশ"},
                {"ডাল", "ঢাল"},
                {"চাল", "ছাল"},
                {"কাল", "খাল"},
                {"দর", "ধর"},
                {"মাথা", "মাতা"},
                {"খেলা", "খোলা"},
                {"লাগে", "লেগে"},
                {"ঝড়", "জ্বর"},
                {"ছোট", "চোট"},
        };
        HashMap<String, String[]> map = new HashMap<>(256);
        for (String[] g : groups) {
            for (String w : g) {
                map.put(w, g);
            }
        }
        return map;
    }

    private static volatile Snapshot snapshot;
    private static volatile boolean loading;
    private static volatile long loadMs = -1L;
    private static volatile long lastLoadFailureMs;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;
    private static volatile CountDownLatch READY = new CountDownLatch(1);
    private static final Object LOAD_LOCK = new Object();
    private static final ThreadLocal<Boolean> COLD_WAITED = new ThreadLocal<>();

    private static final ThreadLocal<byte[]> UTF8_SCRATCH = new ThreadLocal<byte[]>() {
        @Override
        protected byte[] initialValue() {
            return new byte[256];
        }
    };

    /**
     * Compact CSR + open-addressing UTF-8 byte-keyed inverted index ({@code key -> vocabId list})
     * with zero {@code HashMap$Node}, zero retained {@code String} keys, and unsigned 16-bit
     * {@code char[]} postings (vocabCount &le; 65,535).
     */
    static final class CompactIntListIndex {
        static final CompactIntListIndex EMPTY = new CompactIntListIndex(
                new byte[0], new int[] {0}, new int[] {0}, new char[0], new int[0]);

        final byte[] keyBlob;
        final int[] keyOffsets;    // length = numKeys + 1
        final int[] postingStarts; // length = numKeys + 1
        final char[] postings;     // flat unsigned 16-bit vocab IDs
        final int[] hashTable;     // power-of-2 open addressing: -1 = empty, else keyIdx
        final int hashMask;

        CompactIntListIndex(
                byte[] keyBlob,
                int[] keyOffsets,
                int[] postingStarts,
                char[] postings,
                int[] hashTable) {
            this.keyBlob = keyBlob;
            this.keyOffsets = keyOffsets;
            this.postingStarts = postingStarts;
            this.postings = postings;
            this.hashTable = hashTable;
            this.hashMask = hashTable.length == 0 ? 0 : (hashTable.length - 1);
        }

        int findKeyIndex(String key) {
            if (key == null || key.isEmpty() || hashTable.length == 0) {
                return -1;
            }
            byte[] buf = encodeScratchUtf8(key);
            int keyLen = GboardRamblerBanglaLexicon.appendUtf8(buf, 0, key);
            int slot = GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, keyLen) & hashMask;
            int[] table = hashTable;
            int[] offs = keyOffsets;
            byte[] kb = keyBlob;
            while (true) {
                int k = table[slot];
                if (k < 0) {
                    return -1;
                }
                int start = offs[k];
                int len = offs[k + 1] - start;
                if (len == keyLen && GboardRamblerLoanRepair.bytesEqual(kb, start, buf, 0, keyLen)) {
                    return k;
                }
                slot = (slot + 1) & hashMask;
            }
        }
    }

    /** Zero-boxing primitive linked-list builder for {@link CompactIntListIndex}. */
    private static final class CompactIntListBuilder {
        private byte[] keyBlob;
        private int keyBlobPos;
        private int[] keyOffsets;
        private int[] keyHead;
        private int[] keyTail;
        private byte[] keyBucketCount;
        private int keyCount;
        private int[] hashTable;
        private int hashMask;
        private char[] nodeWordId;
        private int[] nodeNext;
        private int nodeCount;

        CompactIntListBuilder(int estKeys, int estBytes) {
            int cap = GboardRamblerLoanRepair.tableCapacityFor(estKeys);
            this.keyBlob = new byte[Math.max(1024, estBytes)];
            this.keyOffsets = new int[Math.max(64, estKeys) + 1];
            this.keyHead = new int[Math.max(64, estKeys)];
            this.keyTail = new int[Math.max(64, estKeys)];
            this.keyBucketCount = new byte[Math.max(64, estKeys)];
            this.hashTable = new int[cap];
            Arrays.fill(this.hashTable, -1);
            this.hashMask = cap - 1;
            this.nodeWordId = new char[Math.max(64, estKeys)];
            this.nodeNext = new int[Math.max(64, estKeys)];
        }

        void add(String key, int wordId) {
            if (key == null || key.isEmpty()) {
                return;
            }
            byte[] buf = encodeScratchUtf8(key);
            int keyLen = GboardRamblerBanglaLexicon.appendUtf8(buf, 0, key);
            int hash = GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, keyLen);
            int slot = hash & hashMask;
            int k = -1;
            while (true) {
                int existing = hashTable[slot];
                if (existing < 0) {
                    if ((keyCount + 1) * 2 > hashTable.length) {
                        rehash();
                        slot = hash & hashMask;
                        while (hashTable[slot] >= 0) {
                            slot = (slot + 1) & hashMask;
                        }
                    }
                    k = keyCount++;
                    if (k + 1 >= keyOffsets.length) {
                        int nextLen = keyOffsets.length * 2;
                        keyOffsets = Arrays.copyOf(keyOffsets, nextLen);
                        keyHead = Arrays.copyOf(keyHead, nextLen);
                        keyTail = Arrays.copyOf(keyTail, nextLen);
                        keyBucketCount = Arrays.copyOf(keyBucketCount, nextLen);
                    }
                    if (keyBlobPos + keyLen > keyBlob.length) {
                        keyBlob = Arrays.copyOf(keyBlob, Math.max(keyBlob.length * 2, keyBlobPos + keyLen + 4096));
                    }
                    keyOffsets[k] = keyBlobPos;
                    System.arraycopy(buf, 0, keyBlob, keyBlobPos, keyLen);
                    keyBlobPos += keyLen;
                    keyOffsets[k + 1] = keyBlobPos;
                    keyHead[k] = -1;
                    keyTail[k] = -1;
                    keyBucketCount[k] = 0;
                    hashTable[slot] = k;
                    break;
                }
                int eStart = keyOffsets[existing];
                int eLen = keyOffsets[existing + 1] - eStart;
                if (eLen == keyLen && GboardRamblerLoanRepair.bytesEqual(keyBlob, eStart, buf, 0, keyLen)) {
                    k = existing;
                    break;
                }
                slot = (slot + 1) & hashMask;
            }
            int cnt = keyBucketCount[k] & 0xFF;
            if (cnt >= MAX_BUCKET_ENTRIES) {
                return;
            }
            int n = nodeCount++;
            if (n >= nodeWordId.length) {
                int nextLen = nodeWordId.length * 2;
                nodeWordId = Arrays.copyOf(nodeWordId, nextLen);
                nodeNext = Arrays.copyOf(nodeNext, nextLen);
            }
            nodeWordId[n] = (char) wordId;
            nodeNext[n] = -1;
            if (keyHead[k] < 0) {
                keyHead[k] = n;
            } else {
                nodeNext[keyTail[k]] = n;
            }
            keyTail[k] = n;
            keyBucketCount[k] = (byte) (cnt + 1);
        }

        private void rehash() {
            int newCap = hashTable.length << 1;
            int[] next = new int[newCap];
            Arrays.fill(next, -1);
            int mask = newCap - 1;
            for (int k = 0; k < keyCount; k++) {
                int start = keyOffsets[k];
                int len = keyOffsets[k + 1] - start;
                int slot = GboardRamblerLoanRepair.fnv1a32Bytes(keyBlob, start, len) & mask;
                while (next[slot] >= 0) {
                    slot = (slot + 1) & mask;
                }
                next[slot] = k;
            }
            hashTable = next;
            hashMask = mask;
        }

        CompactIntListIndex build() {
            if (keyCount == 0) {
                return CompactIntListIndex.EMPTY;
            }
            byte[] finalBlob = keyBlobPos == keyBlob.length ? keyBlob : Arrays.copyOf(keyBlob, keyBlobPos);
            int[] finalOffsets = Arrays.copyOf(keyOffsets, keyCount + 1);
            finalOffsets[keyCount] = keyBlobPos;
            int[] postingStarts = new int[keyCount + 1];
            char[] postings = new char[nodeCount];
            int p = 0;
            for (int k = 0; k < keyCount; k++) {
                postingStarts[k] = p;
                int n = keyHead[k];
                while (n >= 0) {
                    postings[p++] = nodeWordId[n];
                    n = nodeNext[n];
                }
            }
            postingStarts[keyCount] = p;
            int cap = GboardRamblerLoanRepair.tableCapacityFor(keyCount);
            int[] finalTable;
            if (cap == hashTable.length) {
                finalTable = hashTable;
            } else {
                finalTable = new int[cap];
                Arrays.fill(finalTable, -1);
                int mask = cap - 1;
                for (int k = 0; k < keyCount; k++) {
                    int start = finalOffsets[k];
                    int len = finalOffsets[k + 1] - start;
                    int slot = GboardRamblerLoanRepair.fnv1a32Bytes(finalBlob, start, len) & mask;
                    while (finalTable[slot] >= 0) {
                        slot = (slot + 1) & mask;
                    }
                    finalTable[slot] = k;
                }
            }
            return new CompactIntListIndex(finalBlob, finalOffsets, postingStarts, postings, finalTable);
        }
    }

    private static byte[] encodeScratchUtf8(String s) {
        int maxBytes = s.length() * 3 + 4;
        byte[] buf = UTF8_SCRATCH.get();
        if (buf.length < maxBytes) {
            buf = new byte[maxBytes];
        }
        return buf;
    }

    static final class Snapshot {
        final int vocabCount;
        final byte[] vocabBlob;
        final int[] vocabOffsets;   // length = vocabCount + 1
        final int[] vocabHashTable; // open-addressing linear-probing over vocabBlob, -1 = empty
        final int vocabHashMask;
        final byte[] unigramQ;
        final long[] bigramEntries;     // sorted ascending on (entry >>> 8) = ((long) w1 << 16) | w2
        final long[] skipBigramEntries; // distance-2 skip-bigrams (w_{i-2}, w_i), RBLM v2+
        final long[] trigramEntries;    // RBLM v3: ((w1<<40)|(w2<<24)|(w3<<8)|q), sorted on (entry >>> 8)
        final long[] mergeEntries;      // RBLM v3: ((w1<<40)|(w2<<24)|(wm<<8)|dq), sorted on (entry >>> 24)
        final long[] confusableEntries; // RBLM v3: ((src<<24)|(dst<<8)|margin_q), sorted on (entry >>> 8)
        final CompactIntListIndex skel1Index;
        final CompactIntListIndex skel2Index;
        final CompactIntListIndex skel3Index;
        final CompactIntListIndex conKeyIndex;

        Snapshot(
                int vocabCount,
                byte[] vocabBlob,
                int[] vocabOffsets,
                int[] vocabHashTable,
                byte[] unigramQ,
                long[] bigramEntries,
                long[] skipBigramEntries,
                long[] trigramEntries,
                long[] mergeEntries,
                long[] confusableEntries,
                CompactIntListIndex skel1Index,
                CompactIntListIndex skel2Index,
                CompactIntListIndex skel3Index,
                CompactIntListIndex conKeyIndex) {
            this.vocabCount = vocabCount;
            this.vocabBlob = vocabBlob;
            this.vocabOffsets = vocabOffsets;
            this.vocabHashTable = vocabHashTable;
            this.vocabHashMask = vocabHashTable.length == 0 ? 0 : (vocabHashTable.length - 1);
            this.unigramQ = unigramQ;
            this.bigramEntries = bigramEntries;
            this.skipBigramEntries = skipBigramEntries;
            this.trigramEntries = trigramEntries;
            this.mergeEntries = mergeEntries;
            this.confusableEntries = confusableEntries;
            this.skel1Index = skel1Index;
            this.skel2Index = skel2Index;
            this.skel3Index = skel3Index;
            this.conKeyIndex = conKeyIndex;
        }
    }

    private static int wordId(Snapshot s, String word) {
        if (s == null || word == null || word.isEmpty() || s.vocabHashTable.length == 0) {
            return -1;
        }
        byte[] buf = encodeScratchUtf8(word);
        int len = GboardRamblerBanglaLexicon.appendUtf8(buf, 0, word);
        int slot = GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, len) & s.vocabHashMask;
        int[] table = s.vocabHashTable;
        int[] offs = s.vocabOffsets;
        byte[] vb = s.vocabBlob;
        while (true) {
            int id = table[slot];
            if (id < 0) {
                return -1;
            }
            int start = offs[id];
            int wLen = offs[id + 1] - start;
            if (wLen == len && GboardRamblerLoanRepair.bytesEqual(vb, start, buf, 0, len)) {
                return id;
            }
            slot = (slot + 1) & s.vocabHashMask;
        }
    }

    private static String wordAt(Snapshot s, int id) {
        int start = s.vocabOffsets[id];
        return new String(s.vocabBlob, start, s.vocabOffsets[id + 1] - start, StandardCharsets.UTF_8);
    }

    private GboardRamblerBanglaLM() {
    }

    /** Starts one-time background decompression & indexing; never throws. */
    public static void preload() {
        if (snapshot != null || loading) {
            return;
        }
        long failAt = lastLoadFailureMs;
        if (failAt != 0L) {
            long elapsed = System.currentTimeMillis() - failAt;
            if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                return;
            }
        }
        synchronized (GboardRamblerBanglaLM.class) {
            if (snapshot != null || loading) {
                return;
            }
            failAt = lastLoadFailureMs;
            if (failAt != 0L) {
                long elapsed = System.currentTimeMillis() - failAt;
                if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                    return;
                }
            }
            if (READY.getCount() == 0L) {
                READY = new CountDownLatch(1);
            }
            loading = true;
        }
        try {
            Thread t = new Thread(() -> {
                GboardRamblerScriptFix.setBackgroundThreadPrioritySafely();
                loadNow();
            }, "rambler-bn-lm");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            synchronized (GboardRamblerBanglaLM.class) {
                loading = false;
                lastLoadFailureMs = System.currentTimeMillis();
                READY.countDown();
            }
        }
    }

    static void resetColdWaitForVoice() {
        COLD_WAITED.remove();
    }

    /** Returns the loaded LM snapshot, waiting once within the shared 150 ms cold-start deadline. */
    static Snapshot ensureSnapshotNonBlocking() {
        Snapshot s = snapshot;
        if (s != null) {
            return s;
        }
        preload();
        s = snapshot;
        if (s != null) {
            return s;
        }
        if (loading && GboardRamblerLoanSpell.inVoice() && COLD_WAITED.get() != Boolean.TRUE) {
            COLD_WAITED.set(Boolean.TRUE);
            long remMs = GboardRamblerLoanSpell.remainingColdWaitMs();
            if (remMs > 0L) {
                try {
                    READY.await(remMs, TimeUnit.MILLISECONDS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
            s = snapshot;
        }
        return s;
    }

    /** Deterministic blocking loader for JVM unit tests only. */
    public static int loadBlockingForTesting() {
        loadNow();
        Snapshot s = snapshot;
        return s == null ? 0 : s.vocabCount;
    }

    public static boolean isLoaded() {
        Snapshot s = snapshot;
        return s != null && s.vocabCount > 0;
    }

    public static long getLoadMs() {
        return loadMs;
    }

    public static int vocabCount() {
        Snapshot s = snapshot;
        return s != null ? s.vocabCount : GboardRamblerBanglaLMData.VOCAB_COUNT;
    }

    public static int bigramCount() {
        Snapshot s = snapshot;
        return s != null ? s.bigramEntries.length : GboardRamblerBanglaLMData.BIGRAM_COUNT;
    }

    public static int skipBigramCount() {
        Snapshot s = snapshot;
        return s != null ? s.skipBigramEntries.length : GboardRamblerBanglaLMData.SKIP_BIGRAM_COUNT;
    }

    public static int trigramCount() {
        Snapshot s = snapshot;
        return s != null ? s.trigramEntries.length : GboardRamblerBanglaLMData.TRIGRAM_COUNT;
    }

    public static int mergeCount() {
        Snapshot s = snapshot;
        return s != null ? s.mergeEntries.length : GboardRamblerBanglaLMData.MERGE_COUNT;
    }

    public static int confusableCount() {
        Snapshot s = snapshot;
        return s != null ? s.confusableEntries.length : GboardRamblerBanglaLMData.CONFUSABLE_COUNT;
    }

    static double unigramLogP(String word) {
        Snapshot s = ensureSnapshotNonBlocking();
        return unigramLogP(s, word);
    }

    private static double unigramLogP(Snapshot s, String word) {
        if (s == null || word == null) {
            return UNK_UNIGRAM_LOG_P;
        }
        int id = wordId(s, word);
        if (id < 0) {
            return UNK_UNIGRAM_LOG_P;
        }
        return -((s.unigramQ[id] & 0xFF) / 32.0);
    }

    static boolean hasExplicitBigram(String prev, String word) {
        Snapshot s = ensureSnapshotNonBlocking();
        return findExplicitBigramQ(s, prev, word) >= 0;
    }

    static double bigramLogP(String prev, String word) {
        Snapshot s = ensureSnapshotNonBlocking();
        return bigramLogP(s, prev, word);
    }

    private static double bigramLogP(Snapshot s, String prev, String word) {
        if (prev == null || prev.isEmpty()) {
            return unigramLogP(s, word);
        }
        int q = findExplicitBigramQ(s, prev, word);
        if (q >= 0) {
            return -(q / 32.0);
        }
        double bo = unigramLogP(s, word) - BACKOFF_PENALTY;
        return bo < BACKOFF_FLOOR_LOG_P ? BACKOFF_FLOOR_LOG_P : bo;
    }

    static double contextScore(String prev, String cand, String next) {
        Snapshot s = ensureSnapshotNonBlocking();
        return contextScore(s, prev, cand, next);
    }

    private static boolean isNaturalAseSubject(String prev) {
        if (prev == null) {
            return false;
        }
        return "লেখা".equals(prev)
                || "বানান".equals(prev)
                || "মেসেজ".equals(prev)
                || "কল".equals(prev)
                || "ফোন".equals(prev)
                || "রিপ্লাই".equals(prev)
                || "নোটিফিকেশন".equals(prev)
                || "উত্তর".equals(prev)
                || "কথা".equals(prev)
                || "আওয়াজ".equals(prev)
                || "শব্দ".equals(prev);
    }

    private static boolean isNaturalPoreTemporalContext(String prev, String next) {
        if ("তাই".equals(prev) || "একটু".equals(prev) || "অনেক".equals(prev)
                || "কিছুক্ষণ".equals(prev) || "এর".equals(prev) || "তার".equals(prev)
                || "ঘণ্টা".equals(prev) || "ঘন্টা".equals(prev) || "মিনিট".equals(prev)
                || "দিন".equals(prev) || "সপ্তাহ".equals(prev) || "মাস".equals(prev) || "বছর".equals(prev)) {
            return true;
        }
        return "যাব".equals(next) || "যাবো".equals(next) || "আসব".equals(next) || "আসবো".equals(next)
                || "করব".equals(next) || "করবো".equals(next) || "বলব".equals(next) || "বলবো".equals(next)
                || "দেখব".equals(next) || "দেখবো".equals(next) || "খাব".equals(next) || "খাবো".equals(next)
                || "পাঠাব".equals(next) || "পাঠাবো".equals(next) || "কথা".equals(next) || "দেখা".equals(next);
    }

    private static boolean isClothingWearableNoun(String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }
        if (isClothingWearableStem(word)) {
            return true;
        }
        String[] enclitics = {"গুলো", "গুলা", "টা", "টি"};
        for (String suf : enclitics) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)) {
                if (isClothingWearableStem(word.substring(0, word.length() - suf.length()))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isClothingWearableStem(String w) {
        return "জামা".equals(w) || "জুতা".equals(w) || "জুতো".equals(w)
                || "শাড়ি".equals(w) || "কাপড়".equals(w) || "শার্ট".equals(w)
                || "প্যান্ট".equals(w) || "চশমা".equals(w) || "পাঞ্জাবি".equals(w)
                || "গেঞ্জি".equals(w) || "টুপি".equals(w) || "ঘড়ি".equals(w)
                || "মালা".equals(w) || "স্যান্ডেল".equals(w) || "বোরকা".equals(w)
                || "হিজাব".equals(w) || "মাস্ক".equals(w) || "পোশাক".equals(w)
                || "জ্যাকেট".equals(w) || "কোট".equals(w) || "সোয়েটার".equals(w)
                || "ব্লাউজ".equals(w) || "লুঙ্গি".equals(w) || "ওড়না".equals(w)
                || "মোজা".equals(w) || "বেল্ট".equals(w) || "জামাকাপড়".equals(w);
    }

    private static boolean isSittingSurfaceForBose(String prev) {
        return "চেয়ারে".equals(prev) || "মেঝেতে".equals(prev) || "বিছানায়".equals(prev)
                || "সোফায়".equals(prev) || "মাটিতে".equals(prev) || "পাশে".equals(prev)
                || "পাড়ে".equals(prev) || "একসাথে".equals(prev) || "চুপচাপ".equals(prev)
                || "এখানে".equals(prev) || "ওখানে".equals(prev);
    }

    private static boolean isBusContextPrev(String prev) {
        if (prev == null || prev.isEmpty()) {
            return false;
        }
        for (int i = 0; i < prev.length(); i++) {
            char c = prev.charAt(i);
            if ((c >= '0' && c <= '9') || (c >= '\u09e6' && c <= '\u09ef')) {
                return true;
            }
        }
        return "আমি".equals(prev) || "আমরা".equals(prev) || "তুমি".equals(prev)
                || "তোমরা".equals(prev) || "আপনি".equals(prev) || "আপনারা".equals(prev)
                || "সে".equals(prev) || "তারা".equals(prev) || "ও".equals(prev)
                || "ওরা".equals(prev) || "তিনি".equals(prev) || "এখন".equals(prev)
                || "আজ".equals(prev) || "আজকে".equals(prev) || "কাল".equals(prev)
                || "কালকে".equals(prev) || "সকালের".equals(prev) || "রাতের".equals(prev)
                || "দুপুরের".equals(prev) || "বিকেলের".equals(prev) || "লোকাল".equals(prev)
                || "নতুন".equals(prev) || "বড়".equals(prev) || "ছোট".equals(prev)
                || "কোন".equals(prev) || "কোনো".equals(prev) || "এই".equals(prev)
                || "ওই".equals(prev) || "সেই".equals(prev) || "একটা".equals(prev)
                || "একটি".equals(prev) || "পরের".equals(prev) || "আগের".equals(prev)
                || "শেষ".equals(prev) || "প্রথম".equals(prev) || "থেকে".equals(prev)
                || "দিয়ে".equals(prev) || "বরং".equals(prev) || "ঢাকার".equals(prev)
                || "ঢাকা".equals(prev) || "চট্টগ্রামের".equals(prev) || "রাস্তার".equals(prev)
                || "অফিসের".equals(prev) || "কলেজের".equals(prev) || "স্কুলের".equals(prev)
                || "বিশ্ববিদ্যালয়ের".equals(prev)
                || "এক".equals(prev) || "দুই".equals(prev) || "তিন".equals(prev)
                || "চার".equals(prev) || "পাঁচ".equals(prev) || "ছয়".equals(prev)
                || "সাত".equals(prev) || "আট".equals(prev) || "নয়".equals(prev)
                || "দশ".equals(prev);
    }

    private static boolean isBusContextNext(String next) {
        return "আছি".equals(next) || "আছে".equals(next) || "আছো".equals(next)
                || "আছেন".equals(next) || "যাই".equals(next) || "যাচ্ছি".equals(next)
                || "যাচ্ছে".equals(next) || "যাব".equals(next) || "যাবো".equals(next)
                || "করে".equals(next) || "উঠে".equals(next) || "উঠব".equals(next)
                || "উঠবো".equals(next) || "চড়ে".equals(next) || "চলে".equals(next)
                || "ছিলাম".equals(next) || "ছিল".equals(next);
    }

    private static boolean isOpenableForKhola(String prev) {
        if (prev == null || prev.isEmpty()) {
            return false;
        }
        String base = prev;
        if (base.length() > 3 && (base.endsWith("টা") || base.endsWith("টি"))) {
            base = base.substring(0, base.length() - 2);
        } else if (base.length() > 5 && (base.endsWith("গুলো") || base.endsWith("গুলা"))) {
            base = base.substring(0, base.length() - 4);
        }
        return "দরজা".equals(base) || "জানালা".equals(base) || "দোকান".equals(base)
                || "অফিস".equals(base) || "গেট".equals(base) || "ব্যাংক".equals(base)
                || "হাসপাতাল".equals(base) || "মার্কেট".equals(base) || "বাজার".equals(base)
                || "বই".equals(base) || "খাতা".equals(base) || "বক্স".equals(base)
                || "প্যাকেট".equals(base);
    }

    private static boolean isNumericUnitWord(String w) {
        return "শতাংশ".equals(w) || "পার্সেন্ট".equals(w) || "টাকা".equals(w)
                || "বছর".equals(w) || "দিন".equals(w) || "জন".equals(w)
                || "মিনিট".equals(w) || "ঘণ্টা".equals(w) || "সেকেন্ড".equals(w)
                || "হাজার".equals(w) || "লাখ".equals(w) || "কোটি".equals(w)
                || "ডিগ্রি".equals(w) || "কেজি".equals(w) || "গ্রাম".equals(w)
                || "লিটার".equals(w) || "মিটার".equals(w) || "কিলোমিটার".equals(w)
                || "মাইল".equals(w) || "ফুট".equals(w) || "ইঞ্চি".equals(w)
                || "পয়েন্ট".equals(w) || "নম্বর".equals(w) || "মাস".equals(w)
                || "সপ্তাহ".equals(w) || "পৃষ্ঠা".equals(w) || "ডলার".equals(w)
                || "ইউরো".equals(w) || "টি".equals(w) || "টা".equals(w) || "খানা".equals(w);
    }

    private static boolean isBlockedContextualFlip(String obs, String cand, String prev, String next) {
        if (("আছি".equals(obs) && "আশি".equals(cand)) || ("আশি".equals(obs) && "আছি".equals(cand))) {
            return true;
        }
        if ("আশি".equals(obs) && "আসি".equals(cand) && isNumericUnitWord(next)) {
            return true;
        }
        if ("আসি".equals(obs) && "আছি".equals(cand)) {
            if ("চলে".equals(prev) || "ঘুরে".equals(prev) || "ফিরে".equals(prev)
                    || "নিয়ে".equals(prev) || "দিয়ে".equals(prev) || "এসে".equals(prev)
                    || "বাড়ি".equals(prev) || "বাসায়".equals(prev) || "পরে".equals(prev)
                    || "আগে".equals(prev) || "নিচে".equals(prev) || "উপরে".equals(prev)
                    || "ভেতরে".equals(prev)) {
                return true;
            }
        }
        if ("আসো".equals(obs) && "আছো".equals(cand)) {
            if ("চলে".equals(prev) || "ঘুরে".equals(prev) || "ফিরে".equals(prev)
                    || "নিয়ে".equals(prev) || "দিয়ে".equals(prev) || "দেখিয়ে".equals(prev)
                    || "ভেতরে".equals(prev) || "বাইরে".equals(prev) || "এখানে".equals(prev)
                    || "তাড়াতাড়ি".equals(prev) || "দ্রুত".equals(prev)
                    || "বাড়ি".equals(prev) || "বাসায়".equals(prev)) {
                return true;
            }
        }
        if ("বাসে".equals(obs) && "বসে".equals(cand)) {
            if (!isSittingSurfaceForBose(prev) && (isBusContextPrev(prev) || isBusContextNext(next))) {
                return true;
            }
        }
        if ((("পরতে".equals(obs) && "পড়তে".equals(cand))
                || ("পরে".equals(obs) && "পড়ে".equals(cand))
                || ("পরি".equals(obs) && "পড়ি".equals(cand))
                || ("পরেছি".equals(obs) && "পড়েছি".equals(cand))
                || ("পরেছে".equals(obs) && "পড়েছে".equals(cand))
                || ("পরছে".equals(obs) && "পড়ছে".equals(cand))
                || ("পরা".equals(obs) && "পড়া".equals(cand)))
                && isClothingWearableNoun(prev)) {
            return true;
        }
        if ("খেলা".equals(obs) && "খোলা".equals(cand)) {
            if (!isOpenableForKhola(prev)) {
                if ("আজ".equals(prev) || "আজকে".equals(prev) || "কাল".equals(prev)
                        || "কালকে".equals(prev) || "এখন".equals(prev) || "রাতে".equals(prev)
                        || "বিকেলে".equals(prev) || "সকালে".equals(prev) || "বাংলাদেশের".equals(prev)
                        || "ক্রিকেট".equals(prev) || "ফুটবল".equals(prev) || "হকি".equals(prev)
                        || "ব্যাডমিন্টন".equals(prev) || "টেনিস".equals(prev) || "ভালো".equals(prev)
                        || "বড়".equals(prev) || "দারুণ".equals(prev) || "সুন্দর".equals(prev)
                        || "ফাইনাল".equals(prev) || "আজকের".equals(prev) || "কালকের".equals(prev)
                        || "সঙ্গে".equals(prev) || "সাথে".equals(prev)
                        || "আছে".equals(next) || "হবে".equals(next) || "হচ্ছে".equals(next)
                        || "চলছে".equals(next) || "শুরু".equals(next) || "শেষ".equals(next)
                        || "দেখব".equals(next) || "দেখবো".equals(next) || "দেখছি".equals(next)
                        || "দেখেছো".equals(next) || "দেখলাম".equals(next)
                        || "খেলব".equals(next) || "খেলবো".equals(next)) {
                    return true;
                }
            }
        }
        if ("আসে".equals(obs) && "আছে".equals(cand) && isNaturalAseSubject(prev)) {
            return true;
        }
        if ("পরে".equals(obs) && "পড়ে".equals(cand) && isNaturalPoreTemporalContext(prev, next)) {
            return true;
        }
        if ("পাস".equals(obs) && "পাশ".equals(cand)) {
            return true;
        }
        if ("ফুল".equals(obs) && "ভুল".equals(cand)) {
            if ("সাদা".equals(prev) || "লাল".equals(prev) || "নীল".equals(prev)
                    || "হলুদ".equals(prev) || "গোলাপি".equals(prev) || "তাজা".equals(prev)
                    || "সুন্দর".equals(prev) || "বাগানে".equals(prev) || "বাগানের".equals(prev)
                    || "হাতে".equals(next) || "তুলে".equals(next) || "ফুটেছে".equals(next)
                    || "ফোটে".equals(next) || "দিয়ে".equals(next)) {
                return true;
            }
        }
        if ("ঝাল".equals(obs) && "জল".equals(cand)) {
            if ("একটু".equals(prev) || "কম".equals(prev) || "বেশি".equals(prev)
                    || "খুব".equals(prev) || "তরকারিতে".equals(prev) || "ভর্তায়".equals(prev)
                    || "বেশি".equals(next) || "কম".equals(next) || "খেতে".equals(next)
                    || "লাগে".equals(next) || "হয়েছে".equals(next)) {
                return true;
            }
        }
        if ("খাবার".equals(obs) && "খবর".equals(cand)) {
            if ("গরম".equals(prev) || "ঠান্ডা".equals(prev) || "মজার".equals(prev)
                    || "তাজা".equals(prev) || "দুপুরের".equals(prev) || "রাতের".equals(prev)
                    || "সকালের".equals(prev) || "টেবিলে".equals(prev)
                    || "রাখা".equals(next) || "খেয়ে".equals(next) || "খাব".equals(next)
                    || "খাবো".equals(next) || "তৈরি".equals(next) || "রান্না".equals(next)
                    || "দাও".equals(next) || "দিও".equals(next)) {
                return true;
            }
        }
        if ("শব".equals(obs) && "সব".equals(cand)) {
            if ("একটি".equals(prev) || "একটা".equals(prev) || "অজ্ঞাত".equals(prev)
                    || "মৃত".equals(prev) || "তার".equals(prev) || "তাঁর".equals(prev)
                    || "মানুষের".equals(prev) || "শিশুর".equals(prev) || "নারীর".equals(prev)
                    || "ভেসে".equals(next) || "ভাসছে".equals(next) || "পড়ে".equals(next)
                    || "উদ্ধার".equals(next) || "বহন".equals(next) || "দেহ".equals(next)
                    || "দাহ".equals(next) || "সৎকার".equals(next) || "পোড়ানো".equals(next)) {
                return true;
            }
        }
        if ("পড়ে".equals(obs) && "পারে".equals(cand)
                && (prev == null || (!prev.endsWith("তে") && !"না".equals(prev)))) {
            return true;
        }
        return false;
    }

    /** Never downgrade standard Bangla Academy chandrabindu (ঁ) or retroflex nasal conjuncts (ণ্ট/ণ্ঠ/ণ্ড) to informal spellings. */
    private static boolean isOrthographyDowngrade(String obs, String cand) {
        if (obs.indexOf('\u0981') >= 0 && obs.replace("\u0981", "").equals(cand)) {
            return true;
        }
        if (obs.contains("\u09a3\u09cd") && obs.replace("\u09a3\u09cd", "\u09a8\u09cd").equals(cand)) {
            return true;
        }
        return false;
    }

    private static double skipBigramLogP(Snapshot s, String w1, String w2) {
        if (s == null || s.skipBigramEntries.length == 0 || w1 == null || w2 == null) {
            return 0.0;
        }
        int q = findExplicitPairQ(s, s.skipBigramEntries, w1, w2);
        if (q >= 0) {
            return -(q / 32.0);
        }
        // Return flat floor on miss so skip-bigram terms add zero unigram frequency bias when absent.
        return BACKOFF_FLOOR_LOG_P;
    }

    static boolean hasExplicitTrigram(String w1, String w2, String w3) {
        Snapshot s = ensureSnapshotNonBlocking();
        return findExplicitTrigramQ(s, w1, w2, w3) >= 0;
    }

    private static int findExplicitTrigramQ(Snapshot s, String w1, String w2, String w3) {
        if (s == null || s.trigramEntries.length == 0 || w1 == null || w2 == null || w3 == null) {
            return -1;
        }
        int id1 = wordId(s, w1);
        int id2 = wordId(s, w2);
        int id3 = wordId(s, w3);
        if (id1 < 0 || id2 < 0 || id3 < 0) {
            return -1;
        }
        long target = (((long) id1) << 32) | (((long) id2) << 16) | (id3 & 0xFFFFL);
        long[] arr = s.trigramEntries;
        int lo = 0;
        int hi = arr.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long val = arr[mid];
            long key = val >>> 8;
            if (key < target) {
                lo = mid + 1;
            } else if (key > target) {
                hi = mid - 1;
            } else {
                return (int) (val & 0xFFL);
            }
        }
        return -1;
    }

    private static double trigramBonus(Snapshot s, String w1, String w2, String w3) {
        int q = findExplicitTrigramQ(s, w1, w2, w3);
        if (q < 0) {
            return 0.0;
        }
        double triLp = -(q / 32.0);
        double biLp = bigramLogP(s, w2, w3);
        double bonus = 0.55 * (triLp - biLp);
        if (bonus > TRIGRAM_BONUS_CAP) {
            return TRIGRAM_BONUS_CAP;
        }
        if (bonus < -TRIGRAM_BONUS_CAP) {
            return -TRIGRAM_BONUS_CAP;
        }
        return bonus;
    }

    private static double contextScore(Snapshot s, String prev, String cand, String next) {
        return contextScore(s, null, prev, cand, next, null);
    }

    private static double contextScore(
            Snapshot s, String prev2, String prev, String cand, String next, String next2) {
        double left = (prev != null && !prev.isEmpty())
                ? bigramLogP(s, prev, cand)
                : unigramLogP(s, cand);
        double right = (next != null && !next.isEmpty())
                ? bigramLogP(s, cand, next)
                : 0.0;
        double skipScore = 0.0;
        if (s != null && s.skipBigramEntries.length > 0) {
            if (prev2 != null && !prev2.isEmpty()) {
                skipScore += 0.30 * skipBigramLogP(s, prev2, cand);
            }
            if (next2 != null && !next2.isEmpty()) {
                skipScore += 0.30 * skipBigramLogP(s, cand, next2);
            }
        }
        double triScore = 0.0;
        if (s != null && s.trigramEntries.length > 0) {
            if (prev2 != null && prev != null) {
                triScore += trigramBonus(s, prev2, prev, cand);
            }
            if (prev != null && next != null) {
                triScore += trigramBonus(s, prev, cand, next);
            }
            if (next != null && next2 != null) {
                triScore += trigramBonus(s, cand, next, next2);
            }
        }
        return left + right + skipScore + triScore + 0.15 * unigramLogP(s, cand);
    }

    /**
     * Contextually disambiguates homophones within clause boundaries when statistical evidence is
     * strong and supported by an explicit adjacent bigram (never crossing punctuation or Latin gaps).
     */
    public static String disambiguateSentence(String text, Set<String> protectedWords) {
        if (text == null || text.isEmpty() || !containsBengali(text)) {
            return text;
        }
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.vocabCount == 0) {
            return text;
        }

        ArrayList<String> tokens = new ArrayList<>();
        ArrayList<Boolean> isBnWord = new ArrayList<>();
        int n = text.length();
        int idx = 0;
        while (idx < n) {
            char c = text.charAt(idx);
            if (isBnWordChar(c)) {
                int end = idx + 1;
                while (end < n && isBnWordChar(text.charAt(end))) {
                    end++;
                }
                tokens.add(text.substring(idx, end));
                isBnWord.add(Boolean.TRUE);
                idx = end;
            } else {
                int end = idx + 1;
                while (end < n && !isBnWordChar(text.charAt(end))) {
                    end++;
                }
                tokens.add(text.substring(idx, end));
                isBnWord.add(Boolean.FALSE);
                idx = end;
            }
        }

        boolean changed = false;

        // Pass 1 (RBLM v3): High-confidence 1-to-2 OOV splits (e.g. "ভালোআছি" -> "ভালো আছি", "করবনা" -> "করব না").
        // Disjoint from compound merges (only splits OOV non-lexicon words with explicit bigram support).
        changed |= applyOovSplits(s, tokens, isBnWord, protectedWords);

        // Pass 2 & 3 (RBLM v3): Bounded fixpoint loop (max 3 iterations) running contextual
        // homophone/OOV disambiguation followed by safe compound merges until convergence,
        // guaranteeing strict idempotency f(f(x)) == f(x) even on cascading homophones.
        for (int iter = 0; iter < 3; iter++) {
            boolean iterChanged = disambiguateTokens(s, tokens, isBnWord, protectedWords);
            if (tokens.size() >= 3 && applyCompoundMerges(s, tokens, isBnWord, protectedWords)) {
                iterChanged = true;
            }
            if (iterChanged) {
                changed = true;
            } else {
                break;
            }
        }

        if (!changed) {
            return text;
        }
        int m = tokens.size();
        StringBuilder sb = new StringBuilder(n + 16);
        for (int i = 0; i < m; i++) {
            sb.append(tokens.get(i));
        }
        return sb.toString();
    }

    private static boolean disambiguateTokens(
            Snapshot s, ArrayList<String> tokens, ArrayList<Boolean> isBnWord, Set<String> protectedWords) {
        int m = tokens.size();
        boolean changed = false;
        int processedWords = 0;
        for (int t = 0; t < m; t++) {
            if (!isBnWord.get(t)) {
                continue;
            }
            if (++processedWords > MAX_DISAMBIG_WORDS) {
                break;
            }
            String obs = tokens.get(t);
            if (obs.length() < 2 || obs.length() > MAX_TOKEN_LEN || "টা".equals(obs) || "টি".equals(obs)) {
                continue;
            }
            if (protectedWords != null && protectedWords.contains(obs)) {
                continue;
            }
            if (GboardRamblerLoanSpell.isCuratedLoanOutput(obs)
                    || GboardRamblerLoanRepair.isCanonicalLoanTarget(obs)) {
                continue;
            }
            // Do not alter sub-tokens attached to a hyphen (e.g. সাব-কমিটি, বাংলা-ইংলিশ).
            if (touchesHyphen(tokens, isBnWord, t)) {
                continue;
            }

            String prev = (t >= 2 && isBnWord.get(t - 2) && isPureSpaces(tokens.get(t - 1)))
                    ? tokens.get(t - 2)
                    : null;
            String prev2 = (prev != null && t >= 4 && isBnWord.get(t - 4) && isPureSpaces(tokens.get(t - 3)))
                    ? tokens.get(t - 4)
                    : null;
            String next = (t + 2 < m && isBnWord.get(t + 2) && isPureSpaces(tokens.get(t + 1)))
                    ? tokens.get(t + 2)
                    : null;
            String next2 = (next != null && t + 4 < m && isBnWord.get(t + 4) && isPureSpaces(tokens.get(t + 3)))
                    ? tokens.get(t + 4)
                    : null;
            if (prev == null && next == null) {
                continue;
            }

            boolean lexicalCohesion = wordId(s, obs) >= 0
                    && hasClauseLexicalCohesion(tokens, isBnWord, t, obs);

            // Clause-level 2-best Viterbi when adjacent tokens are both in CONFUSABLE_GROUPS
            if (next != null
                    && !lexicalCohesion
                    && CONFUSABLE_GROUPS.containsKey(obs)
                    && CONFUSABLE_GROUPS.containsKey(next)
                    && (protectedWords == null || !protectedWords.contains(next))
                    && !GboardRamblerLoanSpell.isCuratedLoanOutput(next)
                    && !GboardRamblerLoanRepair.isCanonicalLoanTarget(next)
                    && !touchesHyphen(tokens, isBnWord, t + 2)
                    && !(wordId(s, next) >= 0 && hasClauseLexicalCohesion(tokens, isBnWord, t + 2, next))) {
                String[] joint = pickBestConfusablePair(s, prev2, prev, obs, next, next2);
                if (joint != null) {
                    if (!joint[0].equals(obs)) {
                        tokens.set(t, joint[0]);
                        changed = true;
                    }
                    if (!joint[1].equals(next)) {
                        tokens.set(t + 2, joint[1]);
                        changed = true;
                    }
                    t += 2;
                    continue;
                }
            }

            String bestCand = pickBestCandidate(s, obs, prev2, prev, next, next2, lexicalCohesion);
            if (bestCand != null && !bestCand.equals(obs)) {
                tokens.set(t, bestCand);
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Protects an already-valid in-vocab word (e.g. "বন") when another longer Bengali compound word
     * in the same clause contains it as a clean compound boundary prefix or suffix (e.g. "সুন্দরবন"),
     * preventing topical lexical cohesion from being destroyed by a local bigram bias ("বড় বোন").
     */
    private static boolean hasClauseLexicalCohesion(
            ArrayList<String> tokens, ArrayList<Boolean> isBnWord, int idx, String obs) {
        int obsLen = obs.length();
        if (obsLen < 2) {
            return false;
        }
        int lo = idx;
        while (lo > 0) {
            if (!isBnWord.get(lo - 1) && hasSentenceBoundary(tokens.get(lo - 1))) {
                break;
            }
            lo--;
        }
        int hi = idx;
        int m = tokens.size();
        while (hi + 1 < m) {
            if (!isBnWord.get(hi + 1) && hasSentenceBoundary(tokens.get(hi + 1))) {
                break;
            }
            hi++;
        }
        for (int j = lo; j <= hi; j++) {
            if (j == idx || !isBnWord.get(j)) {
                continue;
            }
            String other = tokens.get(j);
            int oLen = other.length();
            if (oLen < obsLen + 2) {
                continue;
            }
            if (other.endsWith(obs) && other.charAt(oLen - obsLen - 1) != '\u09cd') {
                return true;
            }
            if (other.startsWith(obs)) {
                char after = other.charAt(obsLen);
                boolean combining = (after >= '\u09be' && after <= '\u09cd')
                        || after == '\u09d7' || after == '\u09bc' || after == '\u0981';
                if (!combining) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasSentenceBoundary(String sep) {
        for (int i = 0; i < sep.length(); i++) {
            char c = sep.charAt(i);
            if (c == '.' || c == '?' || c == '!' || c == '\u0964' || c == '\u0965'
                    || c == '\n' || c == '\r') {
                return true;
            }
        }
        return false;
    }

    private static String[] pickBestConfusablePair(
            Snapshot s, String prev2, String prev, String obs1, String obs2, String next2) {
        // Only engage joint 2-word Viterbi when the observed pair itself lacks an explicit bigram,
        // and only accept genuine 2-word joint fixes (1-word edits go through pickBestCandidate's full guards).
        if (findExplicitBigramQ(s, obs1, obs2) >= 0) {
            return null;
        }
        if (prev != null && findExplicitBigramQ(s, prev, obs1) >= 0
                && next2 != null && findExplicitBigramQ(s, obs2, next2) >= 0) {
            return null;
        }
        String[] g1 = CONFUSABLE_GROUPS.get(obs1);
        String[] g2 = CONFUSABLE_GROUPS.get(obs2);
        if (g1 == null || g2 == null) {
            return null;
        }
        double obsPairScore = scorePair(s, prev2, prev, obs1, obs2, next2);
        String best1 = obs1;
        String best2 = obs2;
        double bestGain = 0.0;
        for (String c1 : g1) {
            if (c1.equals(obs1)) continue;
            if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs1, c1, 3)) continue;
            if (isBlockedContextualFlip(obs1, c1, prev, obs2)) continue;
            for (String c2 : g2) {
                if (c2.equals(obs2)) continue;
                if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs2, c2, 3)) continue;
                if (isBlockedContextualFlip(obs2, c2, c1, next2)) continue;
                if (findExplicitBigramQ(s, c1, c2) < 0) continue;
                double gain = scorePair(s, prev2, prev, c1, c2, next2) - obsPairScore;
                if (gain >= 3.80 && gain > bestGain) {
                    bestGain = gain;
                    best1 = c1;
                    best2 = c2;
                }
            }
        }
        if (best1.equals(obs1) && best2.equals(obs2)) {
            return null;
        }
        return new String[] {best1, best2};
    }

    private static double scorePair(
            Snapshot s, String prev2, String prev, String w1, String w2, String next2) {
        double sc = (prev != null ? bigramLogP(s, prev, w1) : unigramLogP(s, w1))
                + bigramLogP(s, w1, w2)
                + (next2 != null ? bigramLogP(s, w2, next2) : 0.0)
                + 0.15 * (unigramLogP(s, w1) + unigramLogP(s, w2));
        if (s.skipBigramEntries.length > 0) {
            if (prev2 != null) sc += 0.30 * skipBigramLogP(s, prev2, w1);
            if (prev != null) sc += 0.30 * skipBigramLogP(s, prev, w2);
            if (next2 != null) sc += 0.30 * skipBigramLogP(s, w1, next2);
        }
        return sc;
    }

    private static String pickBestCandidate(
            Snapshot s,
            String obs,
            String prev2,
            String prev,
            String next,
            String next2,
            boolean lexicalCohesion) {
        double obsScore = contextScore(s, prev2, prev, obs, next, next2);
        boolean prevExpObs = prev != null && findExplicitBigramQ(s, prev, obs) >= 0;
        boolean nextExpObs = next != null && findExplicitBigramQ(s, obs, next) >= 0;
        boolean doubleSupportedObs = prevExpObs && nextExpObs;
        boolean anyExpObs = prevExpObs || nextExpObs;
        double uObs = unigramLogP(s, obs);
        int obsVocabId = wordId(s, obs);
        boolean obsInVocab = obsVocabId >= 0;
        boolean obsCommonValid = obsInVocab && uObs >= COMMON_VALID_UNIGRAM_FLOOR;

        // Tier A: phonetic skeleton equivalents (confusable groups / calibrated phonetic pairs / OOV skeletons)
        String k1 = GboardRamblerBanglaLexicon.skeleton1(obs);
        String k2 = GboardRamblerBanglaLexicon.skeleton2(obs);
        String bestTierA = null;
        double bestAdjustedScore = Double.NEGATIVE_INFINITY;

        if (!doubleSupportedObs && !lexicalCohesion) {
            // 1. Curated spoken-Bangla ASR confusable pairs (symmetric, strictly context-gated)
            String[] confGroup = CONFUSABLE_GROUPS.get(obs);
            if (confGroup != null) {
                for (String cand : confGroup) {
                    if (cand.equals(obs) || !GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 3)) {
                        continue;
                    }
                    if (isBlockedContextualFlip(obs, cand, prev, next)) {
                        continue;
                    }
                    boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                    boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                    if (!prevExpCand && !nextExpCand) {
                        continue;
                    }
                    double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                    double minGain = !anyExpObs
                            ? 1.65
                            : ((prevExpCand && nextExpCand) ? 2.40 : 3.20);
                    if (gain >= minGain) {
                        double adjusted = gain + 0.45;
                        if (adjusted > bestAdjustedScore) {
                            bestAdjustedScore = adjusted;
                            bestTierA = cand;
                        }
                    }
                }
            }

            // 1b. RBLM v3/v4 BanglaBERT-calibrated directed homophone pairs
            // Already vetted by BanglaBERT MLM/ELECTRA calibration; guard with tight edit distance
            // and both-side bigram support on frequent words without over-filtering via phoneticClose.
            if (s.confusableEntries.length > 0 && obsInVocab) {
                int obsId = obsVocabId;
                int pos = findFirstConfusableIndex(s.confusableEntries, obsId);
                while (pos >= 0 && pos < s.confusableEntries.length) {
                    long entry = s.confusableEntries[pos];
                    int srcId = (int) (entry >>> 24);
                    if (srcId != obsId) {
                        break;
                    }
                    int dstId = (int) ((entry >>> 8) & 0xFFFFL);
                    if (dstId < 0 || dstId >= s.vocabCount) {
                        pos++;
                        continue;
                    }
                    double calMargin = (entry & 0xFFL) / 32.0;
                    String cand = wordAt(s, dstId);
                    pos++;
                    if (cand.equals(obs) || isOrthographyDowngrade(obs, cand)
                            || isBlockedContextualFlip(obs, cand, prev, next)) {
                        continue;
                    }
                    if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 2)
                            && !GboardRamblerBanglaLexicon.editDistanceAtMost(
                                    k1, GboardRamblerBanglaLexicon.skeleton1(cand), 2)) {
                        continue;
                    }
                    boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                    boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                    if (!prevExpCand && !nextExpCand) {
                        continue;
                    }
                    if (uObs >= -5.20 && !(prevExpCand && nextExpCand)) {
                        continue;
                    }
                    double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                    double minGain = !anyExpObs
                            ? Math.max(1.65, calMargin)
                            : ((prevExpCand && nextExpCand) ? Math.max(2.40, calMargin + 0.50) : Math.max(3.20, calMargin + 1.0));
                    if (gain >= minGain && gain + 0.35 > bestAdjustedScore) {
                        bestAdjustedScore = gain + 0.35;
                        bestTierA = cand;
                    }
                }
            }

            // 2 & 3. Phonetic skeletons (skel1 / skel2 / skel3): strictly for OOV / ASR-corrupted tokens,
            // NEVER to overwrite already-valid common Bengali vocab words or valid/inflected lexicon words
            // (including generated BD colloquial inflections and -তম/-বার derivatives).
            if (!obsCommonValid && !GboardRamblerBanglaLexicon.isKnownOrInflected(obs)) {
                for (int level = 0; level < 2; level++) {
                    CompactIntListIndex idx = level == 0 ? s.skel1Index : s.skel2Index;
                    int ki = idx.findKeyIndex(level == 0 ? k1 : k2);
                    if (ki < 0) {
                        continue;
                    }
                    double bonus = level == 0 ? 0.40 : 0.20;
                    int pStart = idx.postingStarts[ki];
                    int pEnd = idx.postingStarts[ki + 1];
                    for (int p = pStart; p < pEnd; p++) {
                        String cand = wordAt(s, idx.postings[p]);
                        if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 2) {
                            continue;
                        }
                        if (isOrthographyDowngrade(obs, cand) || isBlockedContextualFlip(obs, cand, prev, next)) {
                            continue;
                        }
                        if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 2)) {
                            continue;
                        }
                        boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                        boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                        if (!prevExpCand && !nextExpCand) {
                            continue;
                        }
                        double minGain = !anyExpObs
                                ? (level == 0 ? 1.85 : 2.05)
                                : ((prevExpCand && nextExpCand) ? 3.20 : 4.20);
                        double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                        if (gain >= minGain && gain + bonus > bestAdjustedScore) {
                            bestAdjustedScore = gain + bonus;
                            bestTierA = cand;
                        }
                    }
                }

                // 3. Level-3 dental<->retroflex & hasanta-tolerant skeleton (OOV / ultra-rare only, e.g. গন্তা -> ঘণ্টা)
                // Never corrupt a valid or inflected authoritative Bengali word (e.g. আষাঢ় -> আসার or BD colloquial inflections).
                {
                    String k3 = GboardRamblerBanglaLexicon.skeleton3(obs);
                    int ki3 = s.skel3Index.findKeyIndex(k3);
                    if (ki3 >= 0) {
                        int maxDist = obs.length() <= 4 ? 1 : 2;
                        int pStart = s.skel3Index.postingStarts[ki3];
                        int pEnd = s.skel3Index.postingStarts[ki3 + 1];
                        for (int p = pStart; p < pEnd; p++) {
                            String cand = wordAt(s, s.skel3Index.postings[p]);
                            if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 2) {
                                continue;
                            }
                            if (isOrthographyDowngrade(obs, cand) || isBlockedContextualFlip(obs, cand, prev, next)) {
                                continue;
                            }
                            if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, maxDist)
                                    && !GboardRamblerBanglaLexicon.editDistanceAtMost(
                                            k1, GboardRamblerBanglaLexicon.skeleton1(cand), maxDist)) {
                                continue;
                            }
                            if (!isDentalRetroflexOrHasantaDiff(obs, cand)) {
                                continue;
                            }
                            boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                            boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                            if (!prevExpCand && !nextExpCand) {
                                continue;
                            }
                            double minGain;
                            if (!anyExpObs) {
                                minGain = (prevExpCand && nextExpCand) ? 2.20 : 2.80;
                            } else if (prevExpCand && nextExpCand) {
                                minGain = 3.40;
                            } else {
                                continue;
                            }
                            double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                            if (gain >= minGain && gain > bestAdjustedScore) {
                                bestAdjustedScore = gain;
                                bestTierA = cand;
                            }
                        }
                    }
                }
            }
        }
        if (bestTierA != null) {
            return bestTierA;
        }

        // Tier B: consonant-skeleton matra slips (strictly on out-of-lexicon unsupported obs, never overwriting valid/inflected Bengali words)
        if (!anyExpObs && uObs < -5.50 && !GboardRamblerBanglaLexicon.isKnownOrInflected(obs)) {
            String ck = consonantKey(obs);
            int kiCon = s.conKeyIndex.findKeyIndex(ck);
            if (kiCon >= 0) {
                String bestTierB = null;
                double bestGainB = 0.0;
                int pStart = s.conKeyIndex.postingStarts[kiCon];
                int pEnd = s.conKeyIndex.postingStarts[kiCon + 1];
                for (int p = pStart; p < pEnd; p++) {
                    String cand = wordAt(s, s.conKeyIndex.postings[p]);
                    if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 1) {
                        continue;
                    }
                    if (obs.endsWith("\u09c7") && cand.length() == obs.length() - 1 && obs.startsWith(cand)) {
                        continue;
                    }
                    if (isPresentContPerfPair(obs, cand) || isVowelHeightVerbPair(obs, cand)) {
                        continue;
                    }
                    if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 1)) {
                        continue;
                    }
                    boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                    boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                    if (!prevExpCand && !nextExpCand) {
                        continue;
                    }
                    double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                    double minGain = (prevExpCand && nextExpCand) ? 2.50 : 4.20;
                    if (gain >= minGain && gain > bestGainB) {
                        bestGainB = gain;
                        bestTierB = cand;
                    }
                }
                return bestTierB;
            }
        }
        return null;
    }

    private static boolean isVowelHeightVerbPair(String a, String b) {
        if (a.length() != b.length() || !a.endsWith("\u09c7") || !b.endsWith("\u09c7")) {
            return false;
        }
        int diffs = 0;
        for (int i = 0; i < a.length(); i++) {
            char ca = a.charAt(i);
            char cb = b.charAt(i);
            if (ca != cb) {
                boolean pair = (ca == '\u09cb' && cb == '\u09c1')
                        || (ca == '\u09c1' && cb == '\u09cb')
                        || (ca == '\u09c7' && cb == '\u09bf')
                        || (ca == '\u09bf' && cb == '\u09c7');
                if (!pair) {
                    return false;
                }
                diffs++;
            }
        }
        return diffs == 1;
    }

    private static boolean isPresentContPerfPair(String a, String b) {
        String[][] suffixes = {
                {"\u099b\u09bf", "\u09c7\u099b\u09bf"},
                {"\u099b\u09c7", "\u09c7\u099b\u09c7"},
                {"\u099b\u09cb", "\u09c7\u099b\u09cb"},
                {"\u099b\u09bf\u09b2\u09be\u09ae", "\u09c7\u099b\u09bf\u09b2\u09be\u09ae"},
                {"\u099b\u09c7\u09a8", "\u09c7\u099b\u09c7\u09a8"}
        };
        for (String[] pair : suffixes) {
            if ((a.endsWith(pair[0]) && b.endsWith(pair[1]))
                    || (a.endsWith(pair[1]) && b.endsWith(pair[0]))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Ensures skel3 candidates only bridge dental<->retroflex, initial অ/আ, or missing hasanta (্),
     * never dropping an unrelated syllable consonant like উঠতে->উঠে or আসেননি->আসেনি.
     */
    private static boolean isDentalRetroflexOrHasantaDiff(String a, String b) {
        String na = skel3FeatureNorm(a);
        String nb = skel3FeatureNorm(b);
        return na.equals(nb);
    }

    private static String skel3FeatureNorm(String w) {
        String s2 = GboardRamblerBanglaLexicon.skeleton2(w);
        int n = s2.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s2.charAt(i);
            if (c == '\u09cd') {
                continue;
            }
            if (i == 0 && c == '\u0986') {
                c = '\u0985';
            } else if (c == '\u099f' || c == '\u09a0' || c == '\u09a5') {
                c = '\u09a4';
            } else if (c == '\u09a1' || c == '\u09a2' || c == '\u09a7') {
                c = '\u09a6';
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static boolean applyCompoundMerges(
            Snapshot s, ArrayList<String> tokens, ArrayList<Boolean> isBnWord, Set<String> protectedWords) {
        boolean any = false;
        int i = 0;
        while (i + 2 < tokens.size()) {
            if (!isBnWord.get(i) || !isBnWord.get(i + 2) || !isPureSpaces(tokens.get(i + 1))) {
                i++;
                continue;
            }
            String w1 = tokens.get(i);
            String w2 = tokens.get(i + 2);
            if ((protectedWords != null && (protectedWords.contains(w1) || protectedWords.contains(w2)))
                    || touchesHyphen(tokens, isBnWord, i)
                    || touchesHyphen(tokens, isBnWord, i + 2)) {
                i++;
                continue;
            }
            String merged = resolveSafeCompoundMerge(s, tokens, isBnWord, i, w1, w2);
            if (merged != null) {
                tokens.set(i, merged);
                tokens.remove(i + 2);
                tokens.remove(i + 1);
                isBnWord.remove(i + 2);
                isBnWord.remove(i + 1);
                any = true;
            } else {
                i++;
            }
        }
        return any;
    }

    /**
     * Allows 2-to-1 compound merges ONLY for genuine ASR-broken single-word compounds, split
     * noun + bound classifier/enclitic pairs (e.g. ভিডিও টা -> ভিডিওটা, ফাইল গুলো -> ফাইলগুলো),
     * or bound/rare stems. Never merges standard valid spaced 2-word Bengali phrases such as
     * "সব সময়", "সব কিছু", "এর পরে", "তার পরে", "এক বার", "এক জন", "এক দিন", "কোন কিছু", etc.
     */
    private static String resolveSafeCompoundMerge(
            Snapshot s,
            ArrayList<String> tokens,
            ArrayList<Boolean> isBnWord,
            int idx,
            String w1,
            String w2) {
        String curated = CURATED_SPLIT_COMPOUNDS.get(w1 + "\u0000" + w2);
        if (curated != null) {
            return curated;
        }
        if ("ভালো".equals(w1) && "বাসা".equals(w2)) {
            String prev = (idx >= 2 && isBnWord.get(idx - 2) && isPureSpaces(tokens.get(idx - 1)))
                    ? tokens.get(idx - 2)
                    : null;
            if (prev == null || !HOME_MODIFIERS.contains(prev)) {
                return "ভালোবাসা";
            }
            return null;
        }
        if (s.mergeEntries.length == 0 || BLOCKED_MERGE_W1.contains(w1) || w1.equals(w2)) {
            return null;
        }
        long mergeEntry = findMergeEntry(s, w1, w2);
        if (mergeEntry < 0L) {
            return null;
        }
        int mergedId = (int) ((mergeEntry >>> 8) & 0xFFFFL);
        int dq = (int) (mergeEntry & 0xFFL);
        if (mergedId < 0 || mergedId >= s.vocabCount) {
            return null;
        }
        String merged = wordAt(s, mergedId);
        double uMerged = unigramLogP(s, merged);
        int biQ = findExplicitBigramQ(s, w1, w2);
        double u1 = unigramLogP(s, w1);
        if (BOUND_ENCLITICS.contains(w2)) {
            if (biQ < 0) {
                return (dq >= 190 || (dq >= 48 && uMerged >= -5.65)) ? merged : null;
            }
            double splitJoint = u1 - (biQ / 32.0);
            double mergeDelta = dq / 32.0;
            return (dq >= 190
                    || (dq >= 40 && mergeDelta >= 1.25 && uMerged >= -5.65 && (uMerged - splitJoint) >= 1.20))
                    ? merged
                    : null;
        }
        if (dq >= 190) {
            return merged;
        }
        if (dq >= 48) {
            double u2 = unigramLogP(s, w2);
            double weaker = u1 < u2 ? u1 : u2;
            if (weaker < -5.30 && uMerged >= -4.60 && uMerged > weaker + 0.80) {
                if (biQ < 0) {
                    return merged;
                }
                double splitJoint = u1 - (biQ / 32.0);
                if ((uMerged - splitJoint) >= 1.00) {
                    return merged;
                }
            }
        }
        return null;
    }

    private static boolean applyOovSplits(
            Snapshot s, ArrayList<String> tokens, ArrayList<Boolean> isBnWord, Set<String> protectedWords) {
        boolean any = false;
        int i = 0;
        while (i < tokens.size()) {
            if (!isBnWord.get(i)) {
                i++;
                continue;
            }
            String w = tokens.get(i);
            int len = w.length();
            if (len < 4 || len > 22
                    || (protectedWords != null && protectedWords.contains(w))
                    || GboardRamblerLoanSpell.isCuratedLoanOutput(w)
                    || wordId(s, w) >= 0
                    || GboardRamblerBanglaLexicon.isKnownOrInflected(w)
                    || touchesHyphen(tokens, isBnWord, i)) {
                i++;
                continue;
            }
            String bestL = null;
            String bestR = null;
            double bestScore = Double.NEGATIVE_INFINITY;
            for (int cut = 2; cut <= len - 2; cut++) {
                char boundary = w.charAt(cut);
                // Never split before a combining matra or hasanta
                if ((boundary >= '\u09be' && boundary <= '\u09cd') || boundary == '\u09d7'
                        || boundary == '\u09bc' || boundary == '\u0981') {
                    continue;
                }
                String left = w.substring(0, cut);
                String right = w.substring(cut);
                int biQ = findExplicitBigramQ(s, left, right);
                if (biQ < 0) {
                    continue;
                }
                double sc = unigramLogP(s, left) + (-(biQ / 32.0));
                if (sc > bestScore && sc >= -6.40) {
                    bestScore = sc;
                    bestL = left;
                    bestR = right;
                }
            }
            if (bestL != null) {
                tokens.set(i, bestL);
                tokens.add(i + 1, " ");
                tokens.add(i + 2, bestR);
                isBnWord.add(i + 1, Boolean.FALSE);
                isBnWord.add(i + 2, Boolean.TRUE);
                any = true;
                i += 3;
            } else {
                i++;
            }
        }
        return any;
    }

    private static long findMergeEntry(Snapshot s, String w1, String w2) {
        if (s == null || s.mergeEntries.length == 0) {
            return -1L;
        }
        int id1 = wordId(s, w1);
        int id2 = wordId(s, w2);
        if (id1 < 0 || id2 < 0) {
            return -1L;
        }
        long target = (((long) id1) << 16) | (id2 & 0xFFFFL);
        long[] arr = s.mergeEntries;
        int lo = 0;
        int hi = arr.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long val = arr[mid];
            long key = val >>> 24;
            if (key < target) {
                lo = mid + 1;
            } else if (key > target) {
                hi = mid - 1;
            } else {
                return val;
            }
        }
        return -1L;
    }

    private static int findFirstConfusableIndex(long[] arr, int srcId) {
        int lo = 0;
        int hi = arr.length - 1;
        int ans = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int sId = (int) (arr[mid] >>> 24);
            if (sId < srcId) {
                lo = mid + 1;
            } else if (sId > srcId) {
                hi = mid - 1;
            } else {
                ans = mid;
                hi = mid - 1;
            }
        }
        return ans;
    }

    private static int findExplicitBigramQ(Snapshot s, String w1, String w2) {
        return s == null ? -1 : findExplicitPairQ(s, s.bigramEntries, w1, w2);
    }

    private static int findExplicitPairQ(Snapshot s, long[] arr, String w1, String w2) {
        if (s == null || arr == null || arr.length == 0 || w1 == null || w2 == null) {
            return -1;
        }
        int id1 = wordId(s, w1);
        int id2 = wordId(s, w2);
        if (id1 < 0 || id2 < 0) {
            return -1;
        }
        long target = (((long) id1) << 16) | (id2 & 0xFFFFL);
        int lo = 0;
        int hi = arr.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long val = arr[mid];
            long key = val >>> 8;
            if (key < target) {
                lo = mid + 1;
            } else if (key > target) {
                hi = mid - 1;
            } else {
                return (int) (val & 0xFFL);
            }
        }
        return -1;
    }

    private static String consonantKey(String w) {
        String s1 = GboardRamblerBanglaLexicon.skeleton1(w);
        int n = s1.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s1.charAt(i);
            if ((c >= '\u09be' && c <= '\u09cc') || c == '\u09d7' || c == '\u0981') {
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Loads synchronously on the caller's background thread while setting {@code loading=true}
     * and respecting retry cooldowns, without holding the class monitor across heavy decoding.
     */
    static void loadQuietlyIfNeeded() {
        if (snapshot != null || loading) {
            return;
        }
        long failAt = lastLoadFailureMs;
        if (failAt != 0L) {
            long elapsed = System.currentTimeMillis() - failAt;
            if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                return;
            }
        }
        synchronized (GboardRamblerBanglaLM.class) {
            if (snapshot != null || loading) {
                return;
            }
            failAt = lastLoadFailureMs;
            if (failAt != 0L) {
                long elapsed = System.currentTimeMillis() - failAt;
                if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                    return;
                }
            }
            if (READY.getCount() == 0L) {
                READY = new CountDownLatch(1);
            }
            loading = true;
        }
        loadNow();
    }

    static void loadNow() {
        if (snapshot != null) {
            loading = false;
            READY.countDown();
            return;
        }
        synchronized (LOAD_LOCK) {
            if (snapshot != null) {
                READY.countDown();
                return;
            }
            long t0 = System.nanoTime();
            try {
                byte[] gz = GboardRamblerBanglaLexicon.decodeBase64Chunks(
                        GboardRamblerBanglaLMData.lmGzipBase64Chunks());

                int vc;
                int bc;
                int sc = 0;
                int tc = 0;
                int mc = 0;
                int cc = 0;
                byte[] vocabBlob;
                int[] vocabOffsets;
                byte[] unigramQ;
                long[] bigramEntries;
                long[] skipBigramEntries;
                long[] trigramEntries;
                long[] mergeEntries;
                long[] confusableEntries;

                try (DataInputStream dis = new DataInputStream(
                        new BufferedInputStream(
                                new GZIPInputStream(new ByteArrayInputStream(gz), 16384), 16384))) {
                    byte[] hdr = new byte[16];
                    dis.readFully(hdr, 0, 16);
                    if (hdr[0] != 'R' || hdr[1] != 'B' || hdr[2] != 'L' || hdr[3] != 'M') {
                        throw new IllegalStateException("Invalid RBLM header");
                    }
                    int ver = u16(hdr, 4);
                    if (ver != 1 && ver != 2 && ver != 3 && ver != 4) {
                        throw new IllegalStateException("Unsupported RBLM version: " + ver);
                    }
                    vc = u16(hdr, 6);
                    bc = s32(hdr, 8);
                    int vlen;
                    if (ver == 1) {
                        vlen = s32(hdr, 12);
                    } else if (ver == 2) {
                        sc = s32(hdr, 12);
                        vlen = dis.readInt();
                    } else {
                        sc = s32(hdr, 12);
                        tc = dis.readInt();
                        mc = dis.readInt();
                        cc = dis.readInt();
                        vlen = dis.readInt();
                    }

                    byte[] rawVocab = new byte[vlen];
                    dis.readFully(rawVocab, 0, vlen);
                    vocabOffsets = new int[vc + 1];
                    int writePos = 0;
                    int wIdx = 0;
                    vocabOffsets[0] = 0;
                    for (int i = 0; i < vlen; i++) {
                        byte b = rawVocab[i];
                        if (b == '\n' && wIdx + 1 < vc) {
                            vocabOffsets[++wIdx] = writePos;
                        } else {
                            rawVocab[writePos++] = b;
                        }
                    }
                    while (wIdx + 1 < vc) {
                        vocabOffsets[++wIdx] = writePos;
                    }
                    vocabOffsets[vc] = writePos;
                    vocabBlob = writePos == rawVocab.length ? rawVocab : Arrays.copyOf(rawVocab, writePos);

                    unigramQ = new byte[vc];
                    dis.readFully(unigramQ, 0, vc);

                    int maxTableCount = Math.max(Math.max(bc, sc), Math.max(Math.max(tc, mc), cc));
                    byte[] ioScratch = new byte[Math.max(64, maxTableCount * 2)];
                    bigramEntries = readPairTableStream(dis, bc, ioScratch);
                    skipBigramEntries = sc > 0 ? readPairTableStream(dis, sc, ioScratch) : new long[0];
                    trigramEntries = tc > 0 ? readTripleTableStream(dis, tc, ioScratch) : new long[0];
                    mergeEntries = mc > 0 ? readTripleTableStream(dis, mc, ioScratch) : new long[0];
                    confusableEntries = cc > 0 ? readPairTableStream(dis, cc, ioScratch) : new long[0];
                }

                // Open-addressing UTF-8 vocab hash table (50% load factor, zero String/Integer/HashMap$Node)
                int vocabCap = GboardRamblerLoanRepair.tableCapacityFor(vc);
                int[] vocabHashTable = new int[vocabCap];
                Arrays.fill(vocabHashTable, -1);
                int vocabMask = vocabCap - 1;
                for (int i = 0; i < vc; i++) {
                    int start = vocabOffsets[i];
                    int len = vocabOffsets[i + 1] - start;
                    if (len == 0) {
                        continue;
                    }
                    int slot = GboardRamblerLoanRepair.fnv1a32Bytes(vocabBlob, start, len) & vocabMask;
                    while (true) {
                        int existing = vocabHashTable[slot];
                        if (existing < 0) {
                            vocabHashTable[slot] = i;
                            break;
                        }
                        int eStart = vocabOffsets[existing];
                        int eLen = vocabOffsets[existing + 1] - eStart;
                        if (eLen == len && GboardRamblerLoanRepair.bytesEqual(vocabBlob, eStart, vocabBlob, start, len)) {
                            vocabHashTable[slot] = i;
                            break;
                        }
                        slot = (slot + 1) & vocabMask;
                    }
                }

                // Build compact CSR skeleton indexes directly via primitive linked-list builders
                // (zero HashMap<String, ArrayList<Integer>> and zero boxed Integer allocations).
                CompactIntListBuilder rawS1 = new CompactIntListBuilder(18000, 260000);
                CompactIntListBuilder rawS2 = new CompactIntListBuilder(16000, 220000);
                CompactIntListBuilder rawS3 = new CompactIntListBuilder(12000, 160000);
                CompactIntListBuilder rawCon = new CompactIntListBuilder(10000, 120000);
                int skelLimit = Math.min(vc, TOP_SKEL_WORDS);
                for (int i = 0; i < skelLimit; i++) {
                    int start = vocabOffsets[i];
                    int len = vocabOffsets[i + 1] - start;
                    if (len < 2) {
                        continue;
                    }
                    String w = new String(vocabBlob, start, len, StandardCharsets.UTF_8);
                    if (w.length() < 2) {
                        continue;
                    }
                    rawS1.add(GboardRamblerBanglaLexicon.skeleton1(w), i);
                    rawS2.add(GboardRamblerBanglaLexicon.skeleton2(w), i);
                    if (i < TOP_SKEL3_WORDS) {
                        rawS3.add(GboardRamblerBanglaLexicon.skeleton3(w), i);
                    }
                    if (i < TOP_CON_WORDS) {
                        rawCon.add(consonantKey(w), i);
                    }
                }

                snapshot = new Snapshot(
                        vc,
                        vocabBlob,
                        vocabOffsets,
                        vocabHashTable,
                        unigramQ,
                        bigramEntries,
                        skipBigramEntries,
                        trigramEntries,
                        mergeEntries,
                        confusableEntries,
                        rawS1.build(),
                        rawS2.build(),
                        rawS3.build(),
                        rawCon.build());
                loadMs = (System.nanoTime() - t0) / 1_000_000L;
                lastLoadFailureMs = 0L;
            } catch (Throwable err) {
                // Do not permanently cache an empty failed snapshot; allow retry after cooldown.
                lastLoadFailureMs = System.currentTimeMillis();
            } finally {
                loading = false;
                READY.countDown();
            }
        }
    }

    private static long[] readTripleTableStream(DataInputStream dis, int count, byte[] tmp) throws Exception {
        long[] entries = new long[count];
        int bytes2 = count * 2;
        dis.readFully(tmp, 0, bytes2);
        int currW1 = 0;
        for (int i = 0; i < count; i++) {
            currW1 += u16(tmp, i * 2);
            entries[i] = ((long) currW1) << 40;
        }
        dis.readFully(tmp, 0, bytes2);
        for (int i = 0; i < count; i++) {
            entries[i] |= ((long) u16(tmp, i * 2)) << 24;
        }
        dis.readFully(tmp, 0, bytes2);
        for (int i = 0; i < count; i++) {
            entries[i] |= ((long) u16(tmp, i * 2)) << 8;
        }
        dis.readFully(tmp, 0, count);
        for (int i = 0; i < count; i++) {
            entries[i] |= (tmp[i] & 0xFFL);
        }
        return entries;
    }

    private static long[] readPairTableStream(DataInputStream dis, int count, byte[] tmp) throws Exception {
        long[] entries = new long[count];
        int bytes2 = count * 2;
        dis.readFully(tmp, 0, bytes2);
        int currW1 = 0;
        for (int i = 0; i < count; i++) {
            currW1 += u16(tmp, i * 2);
            entries[i] = ((long) currW1) << 24;
        }
        dis.readFully(tmp, 0, bytes2);
        for (int i = 0; i < count; i++) {
            entries[i] |= ((long) u16(tmp, i * 2)) << 8;
        }
        dis.readFully(tmp, 0, count);
        for (int i = 0; i < count; i++) {
            entries[i] |= (tmp[i] & 0xFFL);
        }
        return entries;
    }

    private static int u16(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int s32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    private static boolean containsBengali(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0980' && c <= '\u09ff') {
                return true;
            }
        }
        return false;
    }

    private static boolean isBnWordChar(char c) {
        return (c >= '\u0980' && c <= '\u09ff'
                && !(c >= '\u09e6' && c <= '\u09ef')
                && c != '\u0964' && c != '\u0965' && c != '\u09f7')
                || c == '\u200c'
                || c == '\u200d';
    }

    private static boolean isPureSpaces(String sep) {
        for (int i = 0; i < sep.length(); i++) {
            char c = sep.charAt(i);
            if (c != ' ' && c != '\t') {
                return false;
            }
        }
        return !sep.isEmpty();
    }

    private static boolean touchesHyphen(ArrayList<String> tokens, ArrayList<Boolean> isBnWord, int idx) {
        if (idx > 0 && !isBnWord.get(idx - 1)) {
            String left = tokens.get(idx - 1);
            if (!left.isEmpty() && isHyphen(left.charAt(left.length() - 1))) {
                return true;
            }
        }
        if (idx + 1 < tokens.size() && !isBnWord.get(idx + 1)) {
            String right = tokens.get(idx + 1);
            if (!right.isEmpty() && isHyphen(right.charAt(0))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isHyphen(char c) {
        return c == '-' || c == '\u2010' || c == '\u2011' || c == '\u2012'
                || c == '\u2013' || c == '\u2014' || c == '\u2212';
    }
}

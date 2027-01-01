package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLexicon.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanRepair.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

/** Lightweight 100%-offline statistical Bengali context language model (unigrams + clause-scoped adjacent bigrams quantized from ~7.6M Bengali tokens). Never blocks voice commits on cold boot beyond a single bounded wait, and only alters an observed word when context + confusion skeleton strongly agree. */
public final class GboardRamblerBanglaLM {
    private static final double UNK_UNIGRAM_LOG_P = -7.25, BACKOFF_FLOOR_LOG_P = -7.95, BACKOFF_PENALTY = 1.35, TRIGRAM_BONUS_CAP = 0.85, COMMON_VALID_UNIGRAM_FLOOR = -5.80;
    private static final int TOP_SKEL_WORDS = 20000, TOP_SKEL3_WORDS = 15000, TOP_CON_WORDS = 12000, MAX_BUCKET_ENTRIES = 24, MAX_DISAMBIG_WORDS = 128, MAX_TOKEN_LEN = 48, LM_CACHE_MAGIC = 0x52424C4D, LM_CACHE_VERSION = 1;
    private static final String LM_CACHE_FILE = "rblm_idx_v1.bin";
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    private static final HashMap<String, String[]> CONFUSABLE_GROUPS = buildConfusableGroups();
    private static final HashMap<String, String> CURATED_SPLIT_COMPOUNDS = buildCuratedSplitCompounds();
    private static final HashSet<String> BOUND_ENCLITICS = wordSet("টা টি টার টির টায় টিতে টাকে তাতে গুলো গুলা গুলোর গুলোকে গুলোতে গুলোই খানা খানি টুকু");
    private static final HashSet<String> BLOCKED_MERGE_W1 = wordSet("এক দুই তিন চার পাঁচ ছয় সাত আট নয় দশ সব কোন কোনো যে সে এই ওই সেই কি কী না আর বা ও এ তার এর আমার তোমার করে হয়ে নিয়ে হয় তো জন");
    private static final HashSet<String> HOME_MODIFIERS = wordSet("একটা একটি খুব অনেক বড় ছোট নতুন সুন্দর কোন কোনো");
    private static final String[] WEARABLE_ENCLITICS = {"গুলো", "গুলা", "টা", "টি"};
    private static final String[] PRESENT_CONT_PERF_SUFFIXES = {"\u099b\u09bf", "\u09c7\u099b\u09bf", "\u099b\u09c7", "\u09c7\u099b\u09c7", "\u099b\u09cb", "\u09c7\u099b\u09cb", "\u099b\u09bf\u09b2\u09be\u09ae", "\u09c7\u099b\u09bf\u09b2\u09be\u09ae", "\u099b\u09c7\u09a8", "\u09c7\u099b\u09c7\u09a8"};
    private static final HashSet<String> ASE_SUBJECTS = wordSet("লেখা বানান মেসেজ কল ফোন রিপ্লাই নোটিফিকেশন উত্তর কথা আওয়াজ শব্দ");
    private static final HashSet<String> PORE_PREV = wordSet("তাই একটু অনেক কিছুক্ষণ এর তার ঘণ্টা ঘন্টা মিনিট দিন সপ্তাহ মাস বছর");
    private static final HashSet<String> PORE_NEXT = wordSet("যাব যাবো আসব আসবো করব করবো বলব বলবো দেখব দেখবো খাব খাবো পাঠাব পাঠাবো কথা দেখা");
    private static final HashSet<String> WEARABLE_STEMS = wordSet("জামা জুতা জুতো শাড়ি কাপড় শার্ট প্যান্ট চশমা পাঞ্জাবি গেঞ্জি টুপি ঘড়ি মালা স্যান্ডেল বোরকা হিজাব মাস্ক পোশাক জ্যাকেট কোট সোয়েটার ব্লাউজ লুঙ্গি ওড়না মোজা বেল্ট জামাকাপড়");
    private static final HashMap<String, String> WEARABLE_FLIP_PAIRS = kvMap("পরতে=পড়তে পরে=পড়ে পরি=পড়ি পরেছি=পড়েছি পরেছে=পড়েছে পরছে=পড়ছে পরা=পড়া");
    private static final HashSet<String> SITTING_SURFACES = wordSet("চেয়ারে মেঝেতে বিছানায় সোফায় মাটিতে পাশে পাড়ে একসাথে চুপচাপ এখানে ওখানে");
    private static final HashSet<String> BUS_PREV = wordSet("আমি আমরা তুমি তোমরা আপনি আপনারা সে তারা ও ওরা তিনি এখন আজ আজকে কাল কালকে সকালের রাতের দুপুরের বিকেলের লোকাল নতুন বড় ছোট কোন কোনো এই ওই সেই একটা একটি পরের আগের শেষ প্রথম থেকে দিয়ে বরং ঢাকার ঢাকা চট্টগ্রামের রাস্তার অফিসের কলেজের স্কুলের বিশ্ববিদ্যালয়ের এক দুই তিন চার পাঁচ ছয় সাত আট নয় দশ");
    private static final HashSet<String> BUS_NEXT = wordSet("আছি আছে আছো আছেন যাই যাচ্ছি যাচ্ছে যাব যাবো করে উঠে উঠব উঠবো চড়ে চলে ছিলাম ছিল");
    private static final HashSet<String> OPENABLE_BASES = wordSet("দরজা জানালা দোকান অফিস গেট ব্যাংক হাসপাতাল মার্কেট বাজার বই খাতা বক্স প্যাকেট");
    private static final HashSet<String> NUMERIC_UNITS = wordSet("শতাংশ পার্সেন্ট টাকা বছর দিন জন মিনিট ঘণ্টা সেকেন্ড হাজার লাখ কোটি ডিগ্রি কেজি গ্রাম লিটার মিটার কিলোমিটার মাইল ফুট ইঞ্চি পয়েন্ট নম্বর মাস সপ্তাহ পৃষ্ঠা ডলার ইউরো টি টা খানা");
    private static final HashSet<String> ASI_PREV = wordSet("চলে ঘুরে ফিরে নিয়ে দিয়ে এসে বাড়ি বাসায় পরে আগে নিচে উপরে ভেতরে");
    private static final HashSet<String> ASO_PREV = wordSet("চলে ঘুরে ফিরে নিয়ে দিয়ে দেখিয়ে ভেতরে বাইরে এখানে তাড়াতাড়ি দ্রুত বাড়ি বাসায়");
    private static final HashSet<String> KHELA_PREV = wordSet("আজ আজকে কাল কালকে এখন রাতে বিকেলে সকালে বাংলাদেশের ক্রিকেট ফুটবল হকি ব্যাডমিন্টন টেনিস ভালো বড় দারুণ সুন্দর ফাইনাল আজকের কালকের সঙ্গে সাথে");
    private static final HashSet<String> KHELA_NEXT = wordSet("আছে হবে হচ্ছে চলছে শুরু শেষ দেখব দেখবো দেখছি দেখেছো দেখলাম খেলব খেলবো");
    private static final HashSet<String> FUL_PREV = wordSet("সাদা লাল নীল হলুদ গোলাপি তাজা সুন্দর বাগানে বাগানের"), FUL_NEXT = wordSet("হাতে তুলে ফুটেছে ফোটে দিয়ে");
    private static final HashSet<String> JHAL_PREV = wordSet("একটু কম বেশি খুব তরকারিতে ভর্তায়"), JHAL_NEXT = wordSet("বেশি কম খেতে লাগে হয়েছে");
    private static final HashSet<String> KHABAR_PREV = wordSet("গরম ঠান্ডা মজার তাজা দুপুরের রাতের সকালের টেবিলে"), KHABAR_NEXT = wordSet("রাখা খেয়ে খাব খাবো তৈরি রান্না দাও দিও");
    private static final HashSet<String> SHOB_PREV = wordSet("একটি একটা অজ্ঞাত মৃত তার তাঁর মানুষের শিশুর নারীর"), SHOB_NEXT = wordSet("ভেসে ভাসছে পড়ে উদ্ধার বহন দেহ দাহ সৎকার পোড়ানো");

    private static HashMap<String, String> buildCuratedSplitCompounds() {
        String p = "বিশ্ব+বিদ্যালয়=বিশ্ববিদ্যালয় অর্থ+নীতি=অর্থনীতি রাজ+নীতি=রাজনীতি প্রধান+মন্ত্রী=প্রধানমন্ত্রী বাংলা+দেশ=বাংলাদেশ বাংলা+দেশে=বাংলাদেশে বাংলা+দেশের=বাংলাদেশের যোগা+যোগ=যোগাযোগ কিছু+ক্ষণ=কিছুক্ষণ অনেক+ক্ষণ=অনেকক্ষণ তাড়া+তাড়ি=তাড়াতাড়ি ঘোরা+ঘুরি=ঘোরাঘুরি আশে+পাশে=আশেপাশে কাছা+কাছি=কাছাকাছি মোটামু+টি=মোটামুটি পড়া+শোনা=পড়াশোনা ভালো+বাসি=ভালোবাসি রাম+বলার=রাম্বলার";
        HashMap<String, String> map = new HashMap<>(64);
        for (String it : p.split(" ")) { int plus = it.indexOf('+'), eq = it.indexOf('='); map.put(it.substring(0, plus) + "\u0000" + it.substring(plus + 1, eq), it.substring(eq + 1)); }
        return map;
    }

    private static HashMap<String, String[]> buildConfusableGroups() {
        String p = "আছে/আসে পরে/পড়ে পারে/পাড়ে খবর/খাবার ভুল/ফুল কাজ/কাছ বৃষ্টি/দৃষ্টি বাসা/ভাষা ছাড়া/সারা/সাড়া জোরে/জর্জ দিন/ডিন/দীন টাকা/তাকা আস্তে/আসতে নামে/নেম সব/সাব/শব বাড়ি/বারি পড়া/পরা পড়তে/পরতে পড়ছে/পরছে পড়েছে/পরেছে পড়ি/পরি পড়েছি/পরেছি পাড়/পার কথা/কোথা জোর/জোড় জাল/জল/ঝাল দান/ধান/ডান বন/বোন বসে/বাসে ভাত/বাত মনে/মানে মাস/মাছ সোনা/শোনা সাল/শাল হাত/হাট জমা/জামা ডাক/ঢাক তারা/তাড়া ধরা/ধারা পাতা/পাঠা গড়া/গরা ঘোড়া/ঘোরা ভরা/ভড়া সরা/সড়া কড়া/করা নাড়া/নারা চাস/চাষ কুল/কূল বিনা/বীণা বানি/বাণী শাপ/সাপ শর/সর নিচ/নীচ বেস/বেশ আসি/আছি/আশি আসো/আছো করুন/করুণ আস/আশ ডাল/ঢাল চাল/ছাল কাল/খাল দর/ধর মাথা/মাতা খেলা/খোলা লাগে/লেগে ঝড়/জ্বর ছোট/চোট";
        HashMap<String, String[]> map = new HashMap<>(256);
        for (String grp : p.split(" ")) { String[] g = grp.split("/"); for (String w : g) map.put(w, g); }
        return map;
    }

    private static volatile Snapshot snapshot; private static volatile boolean loading; private static volatile long loadMs = -1L, lastLoadFailureMs;
    private static volatile CountDownLatch READY = new CountDownLatch(1);
    private static final Object LOAD_LOCK = new Object(); private static final ThreadLocal<Boolean> COLD_WAITED = new ThreadLocal<>();

    /** Compact CSR + open-addressing UTF-8 byte-keyed inverted index ({@code key -> vocabId list}). */
    static final class CompactIntListIndex {
        static final CompactIntListIndex EMPTY = new CompactIntListIndex(new byte[0], new int[] {0}, new int[] {0}, new char[0], new int[0]);
        final byte[] keyBlob; final int[] keyOffsets, postingStarts, hashTable; final char[] postings; final int hashMask;
        CompactIntListIndex(byte[] kb, int[] ko, int[] ps, char[] po, int[] ht) { keyBlob = kb; keyOffsets = ko; postingStarts = ps; postings = po; hashTable = ht; hashMask = ht.length == 0 ? 0 : (ht.length - 1); }
        int findKeyIndex(String key) { return (key == null || key.isEmpty() || hashTable.length == 0) ? -1 : probeUtf8Table(key, keyBlob, keyOffsets, 1, 0, hashTable); }
    }

    /** Zero-boxing primitive linked-list builder for {@link CompactIntListIndex}. */
    private static final class CompactIntListBuilder {
        private byte[] keyBlob, keyBucketCount; private int keyBlobPos, keyCount, hashMask, nodeCount;
        private int[] keyOffsets, keyHead, keyTail, hashTable, nodeNext; private char[] nodeWordId;
        CompactIntListBuilder(int estK, int estB) {
            int cap = tableCapacityFor(estK), kCap = Math.max(64, estK); keyBlob = new byte[Math.max(1024, estB)]; keyOffsets = new int[kCap + 1];
            keyHead = new int[kCap]; keyTail = new int[kCap]; keyBucketCount = new byte[kCap]; hashTable = new int[cap]; Arrays.fill(hashTable, -1); hashMask = cap - 1; nodeWordId = new char[kCap]; nodeNext = new int[kCap];
        }
        void add(String key, int wordId) {
            if (key == null || key.isEmpty()) return;
            byte[] buf = utf8Scratch(key.length() * 3 + 4); int keyLen = GboardRamblerPayloadCodec.appendUtf8(buf, 0, key);
            int hash = fnv1a32Bytes(buf, 0, keyLen), slot = hash & hashMask, k = -1;
            while (true) {
                int ex = hashTable[slot];
                if (ex < 0) {
                    if ((keyCount + 1) * 2 > hashTable.length) {
                        hashTable = buildHashTable(keyBlob, keyOffsets, 1, 0, keyCount, hashTable.length << 1, false, null);
                        hashMask = hashTable.length - 1; slot = hash & hashMask; while (hashTable[slot] >= 0) slot = (slot + 1) & hashMask;
                    }
                    k = keyCount++;
                    if (k + 1 >= keyOffsets.length) { int nl = keyOffsets.length * 2; keyOffsets = Arrays.copyOf(keyOffsets, nl); keyHead = Arrays.copyOf(keyHead, nl); keyTail = Arrays.copyOf(keyTail, nl); keyBucketCount = Arrays.copyOf(keyBucketCount, nl); }
                    if (keyBlobPos + keyLen > keyBlob.length) keyBlob = Arrays.copyOf(keyBlob, Math.max(keyBlob.length * 2, keyBlobPos + keyLen + 4096));
                    keyOffsets[k] = keyBlobPos; System.arraycopy(buf, 0, keyBlob, keyBlobPos, keyLen); keyOffsets[k + 1] = (keyBlobPos += keyLen);
                    keyHead[k] = keyTail[k] = -1; keyBucketCount[k] = 0; hashTable[slot] = k; break;
                }
                int eSt = keyOffsets[ex]; if (keyOffsets[ex + 1] - eSt == keyLen && bytesEqual(keyBlob, eSt, buf, 0, keyLen)) { k = ex; break; }
                slot = (slot + 1) & hashMask;
            }
            int cnt = keyBucketCount[k] & 0xFF; if (cnt >= MAX_BUCKET_ENTRIES) return;
            int n = nodeCount++; if (n >= nodeWordId.length) { nodeWordId = Arrays.copyOf(nodeWordId, nodeWordId.length * 2); nodeNext = Arrays.copyOf(nodeNext, nodeNext.length * 2); }
            nodeWordId[n] = (char) wordId; nodeNext[n] = -1; if (keyHead[k] < 0) keyHead[k] = n; else nodeNext[keyTail[k]] = n; keyTail[k] = n; keyBucketCount[k] = (byte) (cnt + 1);
        }
        CompactIntListIndex build() {
            if (keyCount == 0) return CompactIntListIndex.EMPTY;
            byte[] fb = keyBlobPos == keyBlob.length ? keyBlob : Arrays.copyOf(keyBlob, keyBlobPos);
            int[] fo = Arrays.copyOf(keyOffsets, keyCount + 1), ps = new int[keyCount + 1]; fo[keyCount] = keyBlobPos; char[] po = new char[nodeCount];
            for (int k = 0, p = 0; k < keyCount; k++) { ps[k] = p; for (int n = keyHead[k]; n >= 0; n = nodeNext[n]) po[p++] = nodeWordId[n]; if (k + 1 == keyCount) ps[keyCount] = p; }
            int cap = tableCapacityFor(keyCount); int[] ft = cap == hashTable.length ? hashTable : buildHashTable(fb, fo, 1, 0, keyCount, cap, false, null);
            return new CompactIntListIndex(fb, fo, ps, po, ft);
        }
    }

    static final class Snapshot {
        final int vocabCount, vocabHashMask; final byte[] vocabBlob, unigramQ; final int[] vocabOffsets, vocabHashTable;
        final long[] bigramEntries, skipBigramEntries, trigramEntries, mergeEntries, confusableEntries;
        final CompactIntListIndex skel1Index, skel2Index, skel3Index, conKeyIndex; volatile int[] sortedVocabByUtf8;
        Snapshot(int vc, byte[] vb, int[] vo, int[] vht, byte[] uq, long[] bg, long[] sb, long[] tg, long[] mg, long[] cf,
                CompactIntListIndex s1, CompactIntListIndex s2, CompactIntListIndex s3, CompactIntListIndex ck) {
            vocabCount = vc; vocabBlob = vb; vocabOffsets = vo; vocabHashTable = vht; vocabHashMask = vht.length == 0 ? 0 : (vht.length - 1);
            unigramQ = uq; bigramEntries = bg; skipBigramEntries = sb; trigramEntries = tg; mergeEntries = mg; confusableEntries = cf;
            skel1Index = s1; skel2Index = s2; skel3Index = s3; conKeyIndex = ck;
        }
        int[] getSortedVocabByUtf8() {
            int[] idx = sortedVocabByUtf8; if (idx != null) return idx;
            synchronized (this) { if ((idx = sortedVocabByUtf8) == null) sortedVocabByUtf8 = (idx = buildSortedVocabByUtf8(this)); return idx; }
        }
    }

    private GboardRamblerBanglaLM() {}
    private static int wordId(Snapshot s, String word) { return (s == null || word == null || word.isEmpty() || s.vocabHashTable.length == 0) ? -1 : probeUtf8Table(word, s.vocabBlob, s.vocabOffsets, 1, 0, s.vocabHashTable); }
    private static String wordAt(Snapshot s, int id) { int st = s.vocabOffsets[id]; return new String(s.vocabBlob, st, s.vocabOffsets[id + 1] - st, StandardCharsets.UTF_8); }

    private static boolean tryBeginLoad() {
        if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return false;
        synchronized (GboardRamblerBanglaLM.class) {
            if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return false;
            if (READY.getCount() == 0L) READY = new CountDownLatch(1); loading = true; return true;
        }
    }

    public static void preload() {
        if (!tryBeginLoad()) return;
        spawnDaemon("rambler-bn-lm", GboardRamblerBanglaLM::loadNow, () -> {
            synchronized (GboardRamblerBanglaLM.class) { loading = false; lastLoadFailureMs = System.currentTimeMillis(); READY.countDown(); }
        });
    }

    static void resetColdWaitForVoice() { COLD_WAITED.remove(); }

    static Snapshot ensureSnapshotNonBlocking() {
        Snapshot s = snapshot; if (s != null) return s;
        preload(); if ((s = snapshot) != null) return s;
        if (loading && GboardRamblerLoanSpell.inVoice()) { awaitColdWaitOnce(READY, COLD_WAITED); s = snapshot; }
        return s;
    }

    public static int loadBlockingForTesting() { loadNow(); Snapshot s = snapshot; return s == null ? 0 : s.vocabCount; }
    public static boolean isLoaded() { Snapshot s = snapshot; return s != null && s.vocabCount > 0; }
    public static void warmPrefixIndex() { Snapshot s = snapshot; if (s != null) s.getSortedVocabByUtf8(); }
    public static long getLoadMs() { return loadMs; }
    public static int vocabCount() { Snapshot s = snapshot; return s != null ? s.vocabCount : VOCAB_COUNT; }
    public static int bigramCount() { Snapshot s = snapshot; return s != null ? s.bigramEntries.length : BIGRAM_COUNT; }
    public static int skipBigramCount() { Snapshot s = snapshot; return s != null ? s.skipBigramEntries.length : SKIP_BIGRAM_COUNT; }
    public static int trigramCount() { Snapshot s = snapshot; return s != null ? s.trigramEntries.length : TRIGRAM_COUNT; }
    public static int mergeCount() { Snapshot s = snapshot; return s != null ? s.mergeEntries.length : MERGE_COUNT; }
    public static int confusableCount() { Snapshot s = snapshot; return s != null ? s.confusableEntries.length : CONFUSABLE_COUNT; }
    static double unigramLogP(String word) { return unigramLogP(ensureSnapshotNonBlocking(), word); }
    public static double wordUnigramLogP(String word) { return (word == null || word.isEmpty()) ? UNK_UNIGRAM_LOG_P : unigramLogP(ensureSnapshotNonBlocking(), Normalizer.normalize(word.trim(), Normalizer.Form.NFC)); }

    /** Zero-boxing primitive open-addressing candidate score accumulator. */
    private static final class CandScores {
        int[] ids = new int[64], table = new int[128]; double[] scores = new double[64]; int count;
        CandScores() { Arrays.fill(table, -1); }
        void put(int wid, double sc, int mode) {
            int mask = table.length - 1, slot = (wid * 0x9E3779B9) & mask;
            while (true) {
                int ex = table[slot];
                if (ex < 0) {
                    if ((count + 1) * 2 > table.length) {
                        int[] nt = new int[table.length << 1]; Arrays.fill(nt, -1); int nm = nt.length - 1;
                        for (int i = 0; i < count; i++) { int ns = (ids[i] * 0x9E3779B9) & nm; while (nt[ns] >= 0) ns = (ns + 1) & nm; nt[ns] = i; }
                        table = nt; mask = nm; slot = (wid * 0x9E3779B9) & mask; while (table[slot] >= 0) slot = (slot + 1) & mask;
                    }
                    int idx = count++; if (idx == ids.length) { ids = Arrays.copyOf(ids, ids.length << 1); scores = Arrays.copyOf(scores, scores.length << 1); }
                    ids[idx] = wid; scores[idx] = sc; table[slot] = idx; return;
                }
                if (ids[ex] == wid) { if (mode == 0 && sc > scores[ex]) scores[ex] = sc; else if (mode == 1) scores[ex] += 0.10; return; }
                slot = (slot + 1) & mask;
            }
        }
        boolean contains(int wid) { for (int mask = table.length - 1, slot = (wid * 0x9E3779B9) & mask; ; slot = (slot + 1) & mask) { int ex = table[slot]; if (ex < 0) return false; if (ids[ex] == wid) return true; } }
    }

    public static List<String> predictNextWords(String prev2, String prev1, String partialPrefix, int limit) {
        if (limit <= 0) return Collections.emptyList();
        Snapshot s = ensureSnapshotNonBlocking(); if (s == null || s.vocabCount <= 0) return Collections.emptyList();
        String p2 = normalizePredictToken(prev2), p1 = normalizePredictToken(prev1), prefix = normalizePredictToken(partialPrefix);
        byte[] prefixUtf8 = null; int prefixLen = 0;
        if (prefix != null && !prefix.isEmpty()) { byte[] sc = utf8Scratch(prefix.length() * 3 + 4); prefixLen = GboardRamblerPayloadCodec.appendUtf8(sc, 0, prefix); prefixUtf8 = Arrays.copyOf(sc, prefixLen); }
        int idPrev2 = p2 == null ? -1 : wordId(s, p2), idPrev1 = p1 == null ? -1 : wordId(s, p1);
        CandScores cs = new CandScores();
        if (idPrev2 >= 0 && idPrev1 >= 0 && s.trigramEntries.length > 0) {
            long target = (((long) idPrev2) << 16) | (idPrev1 & 0xFFFFL);
            for (int i = lowerBoundShift24(s.trigramEntries, target); i >= 0 && i < s.trigramEntries.length; i++) {
                long e = s.trigramEntries[i]; if ((e >>> 24) != target) break; int w3 = (int) ((e >>> 8) & 0xFFFFL);
                if (w3 >= 0 && w3 < s.vocabCount && (prefixLen == 0 || wordStartsWithUtf8(s, w3, prefixUtf8, prefixLen))) cs.put(w3, -((e & 0xFFL) / 32.0) + 0.75 + 0.05 * unigramIdLogP(s, w3), 0);
            }
        }
        if (idPrev1 >= 0 && s.bigramEntries.length > 0) {
            for (int i = lowerBoundShift24(s.bigramEntries, idPrev1); i >= 0 && i < s.bigramEntries.length; i++) {
                long e = s.bigramEntries[i]; if ((int) (e >>> 24) != idPrev1) break; int w2 = (int) ((e >>> 8) & 0xFFFFL);
                if (w2 >= 0 && w2 < s.vocabCount && (prefixLen == 0 || wordStartsWithUtf8(s, w2, prefixUtf8, prefixLen))) cs.put(w2, -((e & 0xFFL) / 32.0) + 0.05 * unigramIdLogP(s, w2), 1);
            }
        }
        if (prefixLen > 0 && cs.count < limit) {
            int[] sorted = s.getSortedVocabByUtf8();
            for (int i = lowerBoundPrefixUtf8(s, sorted, prefixUtf8, prefixLen); i < sorted.length; i++) {
                int wid = sorted[i], st = s.vocabOffsets[wid], len = s.vocabOffsets[wid + 1] - st;
                if (len < prefixLen || !bytesEqual(s.vocabBlob, st, prefixUtf8, 0, prefixLen)) break;
                if (len > prefixLen && !cs.contains(wid)) cs.put(wid, unigramIdLogP(s, wid) - BACKOFF_PENALTY, 2);
            }
        }
        if (cs.count == 0) return Collections.emptyList();
        ArrayList<String> out = new ArrayList<>(Math.min(limit, cs.count));
        while (out.size() < limit) {
            int bestIdx = -1, bestId = Integer.MAX_VALUE; double bestSc = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < cs.count; i++) {
                int id = cs.ids[i]; if (id < 0) continue; int cmp = Double.compare(cs.scores[i], bestSc);
                if (cmp > 0 || (cmp == 0 && id < bestId)) { bestSc = cs.scores[i]; bestId = id; bestIdx = i; }
            }
            if (bestIdx < 0) break; cs.ids[bestIdx] = -1; String w = wordAt(s, bestId); if (isValidPredictedBanglaWord(w)) out.add(w);
        }
        return out.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(out);
    }

    private static String normalizePredictToken(String raw) { if (raw == null) return null; String t = raw.trim(); return t.isEmpty() ? null : Normalizer.normalize(t, Normalizer.Form.NFC); }
    private static double unigramIdLogP(Snapshot s, int id) { return (s == null || id < 0 || id >= s.unigramQ.length) ? UNK_UNIGRAM_LOG_P : -((s.unigramQ[id] & 0xFF) / 32.0); }
    private static boolean wordStartsWithUtf8(Snapshot s, int id, byte[] p, int plen) { int st = s.vocabOffsets[id]; return s.vocabOffsets[id + 1] - st > plen && bytesEqual(s.vocabBlob, st, p, 0, plen); }

    private static int[] buildSortedVocabByUtf8(Snapshot s) {
        int n = s.vocabCount; int[] arr = new int[n], tmp = new int[n]; for (int i = 0; i < n; i++) arr[i] = i;
        for (int w = 1; w < n; w <<= 1) for (int i = 0; i < n; i += (w << 1)) {
            int mid = Math.min(i + w, n), end = Math.min(i + (w << 1), n); if (mid >= end) continue;
            int p = i, q = mid, k = i;
            while (p < mid && q < end) {
                int aO = s.vocabOffsets[arr[p]], bO = s.vocabOffsets[arr[q]];
                tmp[k++] = compareUtf8Bytes(s.vocabBlob, aO, s.vocabOffsets[arr[p] + 1] - aO, s.vocabBlob, bO, s.vocabOffsets[arr[q] + 1] - bO, false) <= 0 ? arr[p++] : arr[q++];
            }
            while (p < mid) tmp[k++] = arr[p++]; while (q < end) tmp[k++] = arr[q++]; System.arraycopy(tmp, i, arr, i, end - i);
        }
        return arr;
    }

    private static int lowerBoundPrefixUtf8(Snapshot s, int[] sorted, byte[] p, int plen) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) { int mid = (lo + hi) >>> 1, wid = sorted[mid], off = s.vocabOffsets[wid]; if (compareUtf8Bytes(s.vocabBlob, off, s.vocabOffsets[wid + 1] - off, p, 0, plen, false) < 0) lo = mid + 1; else hi = mid; }
        return lo;
    }

    private static int lowerBoundShift24(long[] arr, long target) {
        int lo = 0, hi = arr.length - 1, ans = -1;
        while (lo <= hi) { int mid = (lo + hi) >>> 1; long k = arr[mid] >>> 24; if (k < target) lo = mid + 1; else { if (k == target) ans = mid; hi = mid - 1; } }
        return ans;
    }

    private static boolean isValidPredictedBanglaWord(String w) {
        if (w == null || w.isEmpty() || !containsBengali(w)) return false;
        for (int i = 0; i < w.length(); i++) if (!isBengaliWordChar(w.charAt(i))) return false;
        return true;
    }

    private static double unigramLogP(Snapshot s, String word) { int id = wordId(s, word); return id < 0 ? UNK_UNIGRAM_LOG_P : -((s.unigramQ[id] & 0xFF) / 32.0); }
    static boolean hasExplicitBigram(String prev, String word) { return findExplicitBigramQ(ensureSnapshotNonBlocking(), prev, word) >= 0; }
    static double bigramLogP(String prev, String word) { return bigramLogP(ensureSnapshotNonBlocking(), prev, word); }
    private static double bigramLogP(Snapshot s, String prev, String word) { if (prev == null || prev.isEmpty()) return unigramLogP(s, word); int q = findExplicitBigramQ(s, prev, word); return q >= 0 ? -(q / 32.0) : Math.max(BACKOFF_FLOOR_LOG_P, unigramLogP(s, word) - BACKOFF_PENALTY); }
    static double contextScore(String prev, String cand, String next) { return contextScore(ensureSnapshotNonBlocking(), null, prev, cand, next, null); }

    private static boolean isClothingWearableNoun(String word) {
        if (word == null || word.isEmpty()) return false; if (WEARABLE_STEMS.contains(word)) return true;
        for (String suf : WEARABLE_ENCLITICS) if (word.length() > suf.length() + 1 && word.endsWith(suf) && WEARABLE_STEMS.contains(word.substring(0, word.length() - suf.length()))) return true;
        return false;
    }

    private static boolean isBusContextPrev(String prev) {
        if (prev == null || prev.isEmpty()) return false;
        for (int i = 0; i < prev.length(); i++) { char c = prev.charAt(i); if ((c >= '0' && c <= '9') || isBengaliDigit(c)) return true; }
        return BUS_PREV.contains(prev);
    }

    private static boolean isOpenableForKhola(String prev) {
        if (prev == null || prev.isEmpty()) return false; String base = prev;
        if (base.length() > 3 && (base.endsWith("টা") || base.endsWith("টি"))) base = base.substring(0, base.length() - 2);
        else if (base.length() > 5 && (base.endsWith("গুলো") || base.endsWith("গুলা"))) base = base.substring(0, base.length() - 4);
        return OPENABLE_BASES.contains(base);
    }

    private static boolean isBlockedContextualFlip(String obs, String cand, String prev, String next) {
        if (cand.equals(WEARABLE_FLIP_PAIRS.get(obs)) && isClothingWearableNoun(prev)) return true;
        return switch (obs) {
            case "আছি" -> "আশি".equals(cand); case "আশি" -> "আছি".equals(cand) || ("আসি".equals(cand) && NUMERIC_UNITS.contains(next));
            case "আসি" -> "আছি".equals(cand) && ASI_PREV.contains(prev); case "আসো" -> "আছো".equals(cand) && ASO_PREV.contains(prev);
            case "বাসে" -> "বসে".equals(cand) && !SITTING_SURFACES.contains(prev) && (isBusContextPrev(prev) || BUS_NEXT.contains(next));
            case "খেলা" -> "খোলা".equals(cand) && !isOpenableForKhola(prev) && (KHELA_PREV.contains(prev) || KHELA_NEXT.contains(next));
            case "আসে" -> "আছে".equals(cand) && ASE_SUBJECTS.contains(prev); case "পরে" -> "পড়ে".equals(cand) && (PORE_PREV.contains(prev) || PORE_NEXT.contains(next));
            case "পাস" -> "পাশ".equals(cand); case "ফুল" -> "ভুল".equals(cand) && (FUL_PREV.contains(prev) || FUL_NEXT.contains(next));
            case "ঝাল" -> "জল".equals(cand) && (JHAL_PREV.contains(prev) || JHAL_NEXT.contains(next)); case "খাবার" -> "খবর".equals(cand) && (KHABAR_PREV.contains(prev) || KHABAR_NEXT.contains(next));
            case "শব" -> "সব".equals(cand) && (SHOB_PREV.contains(prev) || SHOB_NEXT.contains(next)); case "পড়ে" -> "পারে".equals(cand) && (prev == null || (!prev.endsWith("তে") && !"না".equals(prev)));
            default -> false;
        };
    }

    private static boolean isOrthographyDowngrade(String obs, String cand) {
        return (obs.indexOf('\u0981') >= 0 && obs.replace("\u0981", "").equals(cand)) || (obs.contains("\u09a3\u09cd") && obs.replace("\u09a3\u09cd", "\u09a8\u09cd").equals(cand));
    }

    private static double skipBigramLogP(Snapshot s, String w1, String w2) {
        if (s == null || s.skipBigramEntries.length == 0 || w1 == null || w2 == null) return 0.0;
        int q = findExplicitPairQ(s, s.skipBigramEntries, w1, w2); return q >= 0 ? -(q / 32.0) : BACKOFF_FLOOR_LOG_P;
    }

    static boolean hasExplicitTrigram(String w1, String w2, String w3) { return findExplicitTrigramQ(ensureSnapshotNonBlocking(), w1, w2, w3) >= 0; }

    private static long bsearchEntry(long[] arr, long target, int keyShift) {
        for (int lo = 0, hi = arr.length - 1; lo <= hi; ) {
            int mid = (lo + hi) >>> 1; long val = arr[mid], k = val >>> keyShift;
            if (k < target) lo = mid + 1; else if (k > target) hi = mid - 1; else return val;
        }
        return -1L;
    }

    private static int findExplicitTrigramQ(Snapshot s, String w1, String w2, String w3) {
        if (s == null || s.trigramEntries.length == 0 || w1 == null || w2 == null || w3 == null) return -1;
        int id1 = wordId(s, w1), id2 = wordId(s, w2), id3 = wordId(s, w3); if (id1 < 0 || id2 < 0 || id3 < 0) return -1;
        long val = bsearchEntry(s.trigramEntries, (((long) id1) << 32) | (((long) id2) << 16) | (id3 & 0xFFFFL), 8);
        return val < 0L ? -1 : (int) (val & 0xFFL);
    }

    private static double trigramBonus(Snapshot s, String w1, String w2, String w3) {
        int q = findExplicitTrigramQ(s, w1, w2, w3);
        return q < 0 ? 0.0 : Math.max(-TRIGRAM_BONUS_CAP, Math.min(TRIGRAM_BONUS_CAP, 0.55 * (-(q / 32.0) - bigramLogP(s, w2, w3))));
    }

    private static double contextScore(Snapshot s, String prev2, String prev, String cand, String next, String next2) {
        double score = (prev != null && !prev.isEmpty() ? bigramLogP(s, prev, cand) : unigramLogP(s, cand))
                + (next != null && !next.isEmpty() ? bigramLogP(s, cand, next) : 0.0) + 0.15 * unigramLogP(s, cand);
        if (s != null && s.skipBigramEntries.length > 0) {
            if (prev2 != null && !prev2.isEmpty()) score += 0.30 * skipBigramLogP(s, prev2, cand);
            if (next2 != null && !next2.isEmpty()) score += 0.30 * skipBigramLogP(s, cand, next2);
        }
        if (s != null && s.trigramEntries.length > 0) {
            if (prev2 != null && prev != null) score += trigramBonus(s, prev2, prev, cand);
            if (prev != null && next != null) score += trigramBonus(s, prev, cand, next);
            if (next != null && next2 != null) score += trigramBonus(s, cand, next, next2);
        }
        return score;
    }

    /** Flat primitive token buffer avoiding {@code ArrayList<Boolean>} boxing during disambiguation. */
    private static final class TokBuf {
        String[] toks; boolean[] isBn; int size;
        TokBuf(int cap) { toks = new String[cap]; isBn = new boolean[cap]; }
        void add(String t, boolean bn) { if (size == toks.length) { toks = Arrays.copyOf(toks, size * 2); isBn = Arrays.copyOf(isBn, size * 2); } toks[size] = t; isBn[size++] = bn; }
        void insert2(int pos, String t1, boolean b1, String t2, boolean b2) {
            if (size + 2 > toks.length) { int nc = Math.max(toks.length * 2, size + 4); toks = Arrays.copyOf(toks, nc); isBn = Arrays.copyOf(isBn, nc); }
            System.arraycopy(toks, pos, toks, pos + 2, size - pos); System.arraycopy(isBn, pos, isBn, pos + 2, size - pos);
            toks[pos] = t1; isBn[pos] = b1; toks[pos + 1] = t2; isBn[pos + 1] = b2; size += 2;
        }
        void remove2(int pos) { System.arraycopy(toks, pos + 2, toks, pos, size - pos - 2); System.arraycopy(isBn, pos + 2, isBn, pos, size - pos - 2); size -= 2; }
    }

    public static String disambiguateSentence(String text, Set<String> protectedWords) {
        if (text == null || text.isEmpty() || !containsBengali(text)) return text;
        Snapshot s = ensureSnapshotNonBlocking(); if (s == null || s.vocabCount == 0) return text;
        int n = text.length(); TokBuf tb = new TokBuf(Math.min(Math.max(16, n), 128));
        for (int idx = 0; idx < n; ) {
            boolean bn = isBengaliWordChar(text.charAt(idx)); int end = idx + 1;
            while (end < n && isBengaliWordChar(text.charAt(end)) == bn) end++;
            tb.add(text.substring(idx, end), bn); idx = end;
        }
        boolean changed = applyOovSplits(s, tb, protectedWords);
        for (int iter = 0; iter < 3; iter++) {
            boolean ic = disambiguateTokens(s, tb, protectedWords); if (tb.size >= 3 && applyCompoundMerges(s, tb, protectedWords)) ic = true;
            if (!ic) break; changed = true;
        }
        if (!changed) return text;
        StringBuilder sb = new StringBuilder(n + 16); for (int i = 0; i < tb.size; i++) sb.append(tb.toks[i]);
        return sb.toString();
    }

    private static String adjacentWord(TokBuf tb, int base, int dir) {
        int sep = base + dir, wi = base + 2 * dir; return (wi >= 0 && wi < tb.size && tb.isBn[wi] && isPureSpaces(tb.toks[sep])) ? tb.toks[wi] : null;
    }

    private static boolean disambiguateTokens(Snapshot s, TokBuf tb, Set<String> protectedWords) {
        int processed = 0; boolean changed = false;
        for (int t = 0; t < tb.size; t++) {
            if (!tb.isBn[t]) continue; if (++processed > MAX_DISAMBIG_WORDS) break;
            String obs = tb.toks[t];
            if (obs.length() < 2 || obs.length() > MAX_TOKEN_LEN || "টা".equals(obs) || "টি".equals(obs) || isLockedToken(obs, protectedWords) || touchesHyphen(tb, t)) continue;
            String prev = adjacentWord(tb, t, -1), prev2 = prev != null ? adjacentWord(tb, t - 2, -1) : null, next = adjacentWord(tb, t, 1), next2 = next != null ? adjacentWord(tb, t + 2, 1) : null;
            if (prev == null && next == null) continue;
            boolean coh = wordId(s, obs) >= 0 && hasClauseLexicalCohesion(tb, t, obs);
            if (next != null && !coh && CONFUSABLE_GROUPS.containsKey(obs) && CONFUSABLE_GROUPS.containsKey(next)
                    && !isLockedToken(next, protectedWords) && !touchesHyphen(tb, t + 2) && !(wordId(s, next) >= 0 && hasClauseLexicalCohesion(tb, t + 2, next))) {
                String[] joint = pickBestConfusablePair(s, prev2, prev, obs, next, next2);
                if (joint != null) { if (!joint[0].equals(obs)) { tb.toks[t] = joint[0]; changed = true; } if (!joint[1].equals(next)) { tb.toks[t + 2] = joint[1]; changed = true; } t += 2; continue; }
            }
            String best = pickBestCandidate(s, obs, prev2, prev, next, next2, coh);
            if (best != null && !best.equals(obs)) { tb.toks[t] = best; changed = true; }
        }
        return changed;
    }

    private static boolean isLockedToken(String w, Set<String> protectedWords) { return (protectedWords != null && protectedWords.contains(w)) || GboardRamblerLoanSpell.isCuratedLoanOutput(w) || isCanonicalLoanTarget(w); }
    private static boolean isCombiningMark(char c) { return (c >= '\u09be' && c <= '\u09cd') || c == '\u09d7' || c == '\u09bc' || c == '\u0981'; }

    private static boolean hasClauseLexicalCohesion(TokBuf tb, int idx, String obs) {
        int obsLen = obs.length(), lo = idx, hi = idx, m = tb.size; if (obsLen < 2) return false;
        while (lo > 0 && (tb.isBn[lo - 1] || !hasSentenceBoundary(tb.toks[lo - 1]))) lo--;
        while (hi + 1 < m && (tb.isBn[hi + 1] || !hasSentenceBoundary(tb.toks[hi + 1]))) hi++;
        for (int j = lo; j <= hi; j++) {
            if (j == idx || !tb.isBn[j]) continue;
            String o = tb.toks[j]; int oLen = o.length(); if (oLen < obsLen + 2) continue;
            if ((o.endsWith(obs) && o.charAt(oLen - obsLen - 1) != '\u09cd') || (o.startsWith(obs) && !isCombiningMark(o.charAt(obsLen)))) return true;
        }
        return false;
    }

    private static boolean hasSentenceBoundary(String sep) { for (int i = 0; i < sep.length(); i++) if (".?!\u0964\u0965\n\r".indexOf(sep.charAt(i)) >= 0) return true; return false; }

    private static String[] pickBestConfusablePair(Snapshot s, String prev2, String prev, String obs1, String obs2, String next2) {
        if (findExplicitBigramQ(s, obs1, obs2) >= 0) return null;
        if (prev != null && findExplicitBigramQ(s, prev, obs1) >= 0 && next2 != null && findExplicitBigramQ(s, obs2, next2) >= 0) return null;
        String[] g1 = CONFUSABLE_GROUPS.get(obs1), g2 = CONFUSABLE_GROUPS.get(obs2); if (g1 == null || g2 == null) return null;
        double obsSc = scorePair(s, prev2, prev, obs1, obs2, next2), bestGain = 0.0; String best1 = obs1, best2 = obs2;
        for (String c1 : g1) {
            if (c1.equals(obs1) || !editDistanceAtMost(obs1, c1, 3) || isBlockedContextualFlip(obs1, c1, prev, obs2)) continue;
            for (String c2 : g2) {
                if (c2.equals(obs2) || !editDistanceAtMost(obs2, c2, 3) || isBlockedContextualFlip(obs2, c2, c1, next2) || findExplicitBigramQ(s, c1, c2) < 0) continue;
                double gain = scorePair(s, prev2, prev, c1, c2, next2) - obsSc;
                if (gain >= 3.80 && gain > bestGain) { bestGain = gain; best1 = c1; best2 = c2; }
            }
        }
        return (best1.equals(obs1) && best2.equals(obs2)) ? null : new String[] {best1, best2};
    }

    private static double scorePair(Snapshot s, String prev2, String prev, String w1, String w2, String next2) {
        double sc = (prev != null ? bigramLogP(s, prev, w1) : unigramLogP(s, w1)) + bigramLogP(s, w1, w2) + (next2 != null ? bigramLogP(s, w2, next2) : 0.0) + 0.15 * (unigramLogP(s, w1) + unigramLogP(s, w2));
        if (s.skipBigramEntries.length > 0) { if (prev2 != null) sc += 0.30 * skipBigramLogP(s, prev2, w1); if (prev != null) sc += 0.30 * skipBigramLogP(s, prev, w2); if (next2 != null) sc += 0.30 * skipBigramLogP(s, w1, next2); }
        return sc;
    }

    private static int adjBigramMask(Snapshot s, String prev, String cand, String next) {
        return (prev != null && findExplicitBigramQ(s, prev, cand) >= 0 ? 1 : 0) | (next != null && findExplicitBigramQ(s, cand, next) >= 0 ? 2 : 0);
    }

    private static String pickBestCandidate(Snapshot s, String obs, String prev2, String prev, String next, String next2, boolean lexicalCohesion) {
        double obsScore = contextScore(s, prev2, prev, obs, next, next2), uObs = unigramLogP(s, obs), bestAdj = Double.NEGATIVE_INFINITY;
        boolean pExpObs = prev != null && findExplicitBigramQ(s, prev, obs) >= 0, nExpObs = next != null && findExplicitBigramQ(s, obs, next) >= 0, anyExpObs = pExpObs || nExpObs;
        int obsId = wordId(s, obs); boolean obsInVocab = obsId >= 0, obsCommonValid = obsInVocab && uObs >= COMMON_VALID_UNIGRAM_FLOOR;
        String k1 = skeleton1(obs), k2 = skeleton2(obs), bestTierA = null;

        if (!(pExpObs && nExpObs) && !lexicalCohesion) {
            String[] confGroup = CONFUSABLE_GROUPS.get(obs);
            if (confGroup != null) for (String cand : confGroup) {
                if (cand.equals(obs) || !editDistanceAtMost(obs, cand, 3) || isBlockedContextualFlip(obs, cand, prev, next)) continue;
                int adj = adjBigramMask(s, prev, cand, next); if (adj == 0) continue;
                double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore, minGain = !anyExpObs ? 1.65 : (adj == 3 ? 2.40 : 3.20);
                if (gain >= minGain && gain + 0.45 > bestAdj) { bestAdj = gain + 0.45; bestTierA = cand; }
            }
            if (s.confusableEntries.length > 0 && obsInVocab) {
                for (int pos = lowerBoundShift24(s.confusableEntries, obsId); pos >= 0 && pos < s.confusableEntries.length; pos++) {
                    long entry = s.confusableEntries[pos]; if ((int) (entry >>> 24) != obsId) break;
                    int dstId = (int) ((entry >>> 8) & 0xFFFFL); if (dstId < 0 || dstId >= s.vocabCount) continue;
                    double calMargin = (entry & 0xFFL) / 32.0; String cand = wordAt(s, dstId);
                    if (cand.equals(obs) || isOrthographyDowngrade(obs, cand) || isBlockedContextualFlip(obs, cand, prev, next) || (!editDistanceAtMost(obs, cand, 2) && !editDistanceAtMost(k1, skeleton1(cand), 2))) continue;
                    int adj = adjBigramMask(s, prev, cand, next); if (adj == 0 || (uObs >= -5.20 && adj != 3)) continue;
                    double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore, minGain = !anyExpObs ? Math.max(1.65, calMargin) : (adj == 3 ? Math.max(2.40, calMargin + 0.50) : Math.max(3.20, calMargin + 1.0));
                    if (gain >= minGain && gain + 0.35 > bestAdj) { bestAdj = gain + 0.35; bestTierA = cand; }
                }
            }
            if (!obsCommonValid && !isKnownOrInflected(obs)) {
                for (int lv = 0; lv < 2; lv++) {
                    CompactIntListIndex idx = lv == 0 ? s.skel1Index : s.skel2Index; int ki = idx.findKeyIndex(lv == 0 ? k1 : k2); if (ki < 0) continue;
                    double bonus = lv == 0 ? 0.40 : 0.20;
                    for (int p = idx.postingStarts[ki], pEnd = idx.postingStarts[ki + 1]; p < pEnd; p++) {
                        String cand = wordAt(s, idx.postings[p]);
                        if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 2 || isOrthographyDowngrade(obs, cand) || isBlockedContextualFlip(obs, cand, prev, next) || !editDistanceAtMost(obs, cand, 2)) continue;
                        int adj = adjBigramMask(s, prev, cand, next); if (adj == 0) continue;
                        double minGain = !anyExpObs ? (lv == 0 ? 1.85 : 2.05) : (adj == 3 ? 3.20 : 4.20), gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                        if (gain >= minGain && gain + bonus > bestAdj) { bestAdj = gain + bonus; bestTierA = cand; }
                    }
                }
                int ki3 = s.skel3Index.findKeyIndex(skeleton3(obs));
                if (ki3 >= 0) {
                    int maxDist = obs.length() <= 4 ? 1 : 2;
                    for (int p = s.skel3Index.postingStarts[ki3], pEnd = s.skel3Index.postingStarts[ki3 + 1]; p < pEnd; p++) {
                        String cand = wordAt(s, s.skel3Index.postings[p]);
                        if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 2 || isOrthographyDowngrade(obs, cand) || isBlockedContextualFlip(obs, cand, prev, next)) continue;
                        if ((!editDistanceAtMost(obs, cand, maxDist) && !editDistanceAtMost(k1, skeleton1(cand), maxDist)) || !skel3FeatureNorm(obs).equals(skel3FeatureNorm(cand))) continue;
                        int adj = adjBigramMask(s, prev, cand, next); if (adj == 0) continue;
                        double minGain = !anyExpObs ? (adj == 3 ? 2.20 : 2.80) : (adj == 3 ? 3.40 : Double.POSITIVE_INFINITY); if (minGain == Double.POSITIVE_INFINITY) continue;
                        double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                        if (gain >= minGain && gain > bestAdj) { bestAdj = gain; bestTierA = cand; }
                    }
                }
            }
        }
        if (bestTierA != null) return bestTierA;
        if (!anyExpObs && uObs < -5.50 && !isKnownOrInflected(obs)) {
            int kiCon = s.conKeyIndex.findKeyIndex(consonantKey(obs));
            if (kiCon >= 0) {
                String bestB = null; double bestGainB = 0.0;
                for (int p = s.conKeyIndex.postingStarts[kiCon], pEnd = s.conKeyIndex.postingStarts[kiCon + 1]; p < pEnd; p++) {
                    String cand = wordAt(s, s.conKeyIndex.postings[p]);
                    if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 1 || (obs.endsWith("\u09c7") && cand.length() == obs.length() - 1 && obs.startsWith(cand))
                            || isPresentContPerfPair(obs, cand) || isVowelHeightVerbPair(obs, cand) || !editDistanceAtMost(obs, cand, 1)) continue;
                    int adj = adjBigramMask(s, prev, cand, next); if (adj == 0) continue;
                    double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                    if (gain >= (adj == 3 ? 2.50 : 4.20) && gain > bestGainB) { bestGainB = gain; bestB = cand; }
                }
                return bestB;
            }
        }
        return null;
    }

    private static boolean isVowelHeightVerbPair(String a, String b) {
        if (a.length() != b.length() || !a.endsWith("\u09c7") || !b.endsWith("\u09c7")) return false; int diffs = 0;
        for (int i = 0; i < a.length(); i++) { char ca = a.charAt(i), cb = b.charAt(i); if (ca != cb) { if (!((ca == '\u09cb' && cb == '\u09c1') || (ca == '\u09c1' && cb == '\u09cb') || (ca == '\u09c7' && cb == '\u09bf') || (ca == '\u09bf' && cb == '\u09c7'))) return false; diffs++; } }
        return diffs == 1;
    }

    private static boolean isPresentContPerfPair(String a, String b) {
        for (int i = 0; i < PRESENT_CONT_PERF_SUFFIXES.length; i += 2) { String s0 = PRESENT_CONT_PERF_SUFFIXES[i], s1 = PRESENT_CONT_PERF_SUFFIXES[i + 1]; if ((a.endsWith(s0) && b.endsWith(s1)) || (a.endsWith(s1) && b.endsWith(s0))) return true; }
        return false;
    }

    private static String skel3FeatureNorm(String w) {
        String s2 = skeleton2(w); StringBuilder sb = new StringBuilder(s2.length());
        for (int i = 0; i < s2.length(); i++) {
            char c = s2.charAt(i); if (c == '\u09cd') continue;
            if (i == 0 && c == '\u0986') c = '\u0985'; else if (c == '\u099f' || c == '\u09a0' || c == '\u09a5') c = '\u09a4'; else if (c == '\u09a1' || c == '\u09a2' || c == '\u09a7') c = '\u09a6';
            sb.append(c);
        }
        return sb.toString();
    }

    private static boolean applyCompoundMerges(Snapshot s, TokBuf tb, Set<String> protectedWords) {
        boolean any = false;
        for (int i = 0; i + 2 < tb.size; ) {
            if (!tb.isBn[i] || !tb.isBn[i + 2] || !isPureSpaces(tb.toks[i + 1])) { i++; continue; }
            String w1 = tb.toks[i], w2 = tb.toks[i + 2];
            if ((protectedWords != null && (protectedWords.contains(w1) || protectedWords.contains(w2))) || touchesHyphen(tb, i) || touchesHyphen(tb, i + 2)) { i++; continue; }
            String merged = resolveSafeCompoundMerge(s, tb, i, w1, w2);
            if (merged != null) { tb.toks[i] = merged; tb.remove2(i + 1); any = true; } else i++;
        }
        return any;
    }

    private static String resolveSafeCompoundMerge(Snapshot s, TokBuf tb, int idx, String w1, String w2) {
        String curated = CURATED_SPLIT_COMPOUNDS.get(w1 + "\u0000" + w2); if (curated != null) return curated;
        if ("ভালো".equals(w1) && "বাসা".equals(w2)) { String p = adjacentWord(tb, idx, -1); return (p == null || !HOME_MODIFIERS.contains(p)) ? "ভালোবাসা" : null; }
        if (s.mergeEntries.length == 0 || BLOCKED_MERGE_W1.contains(w1) || w1.equals(w2)) return null;
        long me = findMergeEntry(s, w1, w2); if (me < 0L) return null;
        int mergedId = (int) ((me >>> 8) & 0xFFFFL), dq = (int) (me & 0xFFL); if (mergedId < 0 || mergedId >= s.vocabCount) return null;
        String merged = wordAt(s, mergedId); double uM = unigramLogP(s, merged), u1 = unigramLogP(s, w1); int biQ = findExplicitBigramQ(s, w1, w2);
        if (BOUND_ENCLITICS.contains(w2)) {
            if (biQ < 0) return (dq >= 190 || (dq >= 48 && uM >= -5.65)) ? merged : null;
            return (dq >= 190 || (dq >= 40 && (dq / 32.0) >= 1.25 && uM >= -5.65 && (uM - (u1 - (biQ / 32.0))) >= 1.20)) ? merged : null;
        }
        if (dq >= 190) return merged;
        if (dq >= 48) { double weaker = Math.min(u1, unigramLogP(s, w2)); if (weaker < -5.30 && uM >= -4.60 && uM > weaker + 0.80 && (biQ < 0 || (uM - (u1 - (biQ / 32.0))) >= 1.00)) return merged; }
        return null;
    }

    private static boolean applyOovSplits(Snapshot s, TokBuf tb, Set<String> protectedWords) {
        boolean any = false;
        for (int i = 0; i < tb.size; ) {
            if (!tb.isBn[i]) { i++; continue; }
            String w = tb.toks[i]; int len = w.length();
            if (len < 4 || len > 22 || (protectedWords != null && protectedWords.contains(w)) || GboardRamblerLoanSpell.isCuratedLoanOutput(w)
                    || wordId(s, w) >= 0 || isKnownOrInflected(w) || touchesHyphen(tb, i)) { i++; continue; }
            String bestL = null, bestR = null; double bestSc = Double.NEGATIVE_INFINITY;
            for (int cut = 2; cut <= len - 2; cut++) {
                if (isCombiningMark(w.charAt(cut))) continue;
                String l = w.substring(0, cut), r = w.substring(cut); int biQ = findExplicitBigramQ(s, l, r); if (biQ < 0) continue;
                double sc = unigramLogP(s, l) - (biQ / 32.0); if (sc > bestSc && sc >= -6.40) { bestSc = sc; bestL = l; bestR = r; }
            }
            if (bestL != null) { tb.toks[i] = bestL; tb.insert2(i + 1, " ", false, bestR, true); any = true; i += 3; } else i++;
        }
        return any;
    }

    private static long findMergeEntry(Snapshot s, String w1, String w2) { if (s == null || s.mergeEntries.length == 0) return -1L; int id1 = wordId(s, w1), id2 = wordId(s, w2); return (id1 < 0 || id2 < 0) ? -1L : bsearchEntry(s.mergeEntries, (((long) id1) << 16) | (id2 & 0xFFFFL), 24); }
    private static int findExplicitBigramQ(Snapshot s, String w1, String w2) { return s == null ? -1 : findExplicitPairQ(s, s.bigramEntries, w1, w2); }

    private static int findExplicitPairQ(Snapshot s, long[] arr, String w1, String w2) {
        if (s == null || arr == null || arr.length == 0 || w1 == null || w2 == null) return -1;
        int id1 = wordId(s, w1), id2 = wordId(s, w2); if (id1 < 0 || id2 < 0) return -1;
        long val = bsearchEntry(arr, (((long) id1) << 16) | (id2 & 0xFFFFL), 8); return val < 0L ? -1 : (int) (val & 0xFFL);
    }

    private static String consonantKey(String w) {
        String s1 = skeleton1(w); StringBuilder sb = new StringBuilder(s1.length());
        for (int i = 0; i < s1.length(); i++) { char c = s1.charAt(i); if (!((c >= '\u09be' && c <= '\u09cc') || c == '\u09d7' || c == '\u0981')) sb.append(c); }
        return sb.toString();
    }

    static void loadQuietlyIfNeeded() { if (tryBeginLoad()) loadNow(); }
    private static int cacheSchemaHash() { return ((((((VOCAB_COUNT * 31 + BIGRAM_COUNT) * 31 + SKIP_BIGRAM_COUNT) * 31 + TRIGRAM_COUNT) * 31 + MERGE_COUNT) * 31 + CONFUSABLE_COUNT) * 31) + ASSET_SHA256.hashCode(); }

    private static void writeCompactIndex(FileChannel ch, ByteBuffer buf, CompactIntListIndex idx) throws IOException {
        writeAlignedByteArray(ch, buf, idx.keyBlob); writeAlignedIntArray(ch, buf, idx.keyOffsets);
        writeAlignedIntArray(ch, buf, idx.postingStarts); writeAlignedCharArray(ch, buf, idx.postings); writeAlignedIntArray(ch, buf, idx.hashTable);
    }

    private static CompactIntListIndex readCompactIndex(ByteBuffer src) throws IOException {
        byte[] kb = readAlignedByteArray(src, 4_000_000); int[] ko = readAlignedIntArray(src, 262_144), ps = readAlignedIntArray(src, 262_144);
        char[] po = readAlignedCharArray(src, 524_288); int[] ht = readAlignedIntArray(src, 262_144);
        if (ko.length == 0 || ko.length != ps.length || (ht.length != 0 && !isPowerOfTwoNonEmpty(ht))) throw new IOException("Corrupt compact LM index");
        return ht.length == 0 ? CompactIntListIndex.EMPTY : new CompactIntListIndex(kb, ko, ps, po, ht);
    }

    private static Snapshot tryLoadBinaryCache(File cacheFile) {
        if (cacheFile == null || !cacheFile.isFile()) return null;
        try {
            MappedByteBuffer mbb = mapCacheFileReadOnly(cacheFile, LM_CACHE_MAGIC, LM_CACHE_VERSION, cacheSchemaHash()); if (mbb == null) return null;
            int vc = mbb.getInt(); if (vc <= 0 || vc > 65_535) throw new IOException("Invalid LM vocab count");
            byte[] vb = readAlignedByteArray(mbb, 8_000_000); int[] vo = readAlignedIntArray(mbb, 100_000), vht = readAlignedIntArray(mbb, 262_144);
            byte[] uq = readAlignedByteArray(mbb, 100_000);
            long[] bg = readAlignedLongArray(mbb, 1_000_000), sb = readAlignedLongArray(mbb, 1_000_000), tg = readAlignedLongArray(mbb, 1_000_000), mg = readAlignedLongArray(mbb, 200_000), cf = readAlignedLongArray(mbb, 200_000);
            CompactIntListIndex s1 = readCompactIndex(mbb), s2 = readCompactIndex(mbb), s3 = readCompactIndex(mbb), ck = readCompactIndex(mbb);
            align8Read(mbb); if (mbb.remaining() != 4 || mbb.getInt() != ~LM_CACHE_MAGIC) throw new IOException("Corrupt LM cache footer");
            if (vo.length < vc + 1 || uq.length != vc || !isPowerOfTwoNonEmpty(vht)) throw new IOException("Invalid LM vocab tables");
            return new Snapshot(vc, vb, vo, vht, uq, bg, sb, tg, mg, cf, s1, s2, s3, ck);
        } catch (Throwable ignored) { cacheFile.delete(); return null; }
    }

    private static boolean writeBinaryCache(File cacheDir, Snapshot s) {
        if (cacheDir == null || s == null) return false;
        return writeBinaryCacheAtomic(cacheDir, LM_CACHE_FILE, LM_CACHE_MAGIC, LM_CACHE_VERSION, cacheSchemaHash(), (ch, buf) -> {
            buf.clear(); buf.putInt(s.vocabCount); buf.flip(); while (buf.hasRemaining()) ch.write(buf);
            writeAlignedByteArray(ch, buf, s.vocabBlob); writeAlignedIntArray(ch, buf, s.vocabOffsets); writeAlignedIntArray(ch, buf, s.vocabHashTable);
            writeAlignedByteArray(ch, buf, s.unigramQ); writeAlignedLongArray(ch, buf, s.bigramEntries); writeAlignedLongArray(ch, buf, s.skipBigramEntries);
            writeAlignedLongArray(ch, buf, s.trigramEntries); writeAlignedLongArray(ch, buf, s.mergeEntries); writeAlignedLongArray(ch, buf, s.confusableEntries);
            writeCompactIndex(ch, buf, s.skel1Index); writeCompactIndex(ch, buf, s.skel2Index); writeCompactIndex(ch, buf, s.skel3Index); writeCompactIndex(ch, buf, s.conKeyIndex);
        });
    }

    static void loadNow() {
        if (snapshot != null) { loading = false; READY.countDown(); return; }
        synchronized (LOAD_LOCK) {
            if (snapshot != null) { READY.countDown(); return; }
            long t0 = System.nanoTime();
            try {
                File cacheDir = resolveUnlockedCacheDir();
                if (cacheDir != null) { Snapshot c = tryLoadBinaryCache(new File(cacheDir, LM_CACHE_FILE)); if (c != null) { snapshot = c; loadMs = (System.nanoTime() - t0) / 1_000_000L; lastLoadFailureMs = 0L; return; } }
                int vc, bc, sc = 0, tc = 0, mc = 0, cc = 0, vlen; byte[] vocabBlob, unigramQ; int[] vocabOffsets; long[] bg, sb, tg, mg, cf;
                try (DataInputStream dis = new DataInputStream(new BufferedInputStream(openGzipAsset(assetName(), 16384), 16384))) {
                    byte[] hdr = new byte[16]; dis.readFully(hdr, 0, 16); if (!hasMagic(hdr, 16, LM_CACHE_MAGIC)) throw new IllegalStateException("Invalid RBLM header");
                    int ver = u16(hdr, 4); if (ver < 1 || ver > 4) throw new IllegalStateException("Unsupported RBLM version: " + ver);
                    vc = u16(hdr, 6); bc = s32(hdr, 8);
                    if (ver == 1) vlen = s32(hdr, 12);
                    else if (ver == 2) { sc = s32(hdr, 12); vlen = dis.readInt(); }
                    else { sc = s32(hdr, 12); tc = dis.readInt(); mc = dis.readInt(); cc = dis.readInt(); vlen = dis.readInt(); }
                    byte[] rawVocab = new byte[vlen]; dis.readFully(rawVocab, 0, vlen); vocabOffsets = new int[vc + 1]; vocabBlob = parseLineTable(rawVocab, 0, vlen, vc, true, vocabOffsets);
                    unigramQ = new byte[vc]; dis.readFully(unigramQ, 0, vc);
                    byte[] scratch = new byte[Math.max(64, Math.max(Math.max(bc, sc), Math.max(Math.max(tc, mc), cc)) * 2)];
                    bg = readTupleTableStream(dis, bc, scratch, false); sb = sc > 0 ? readTupleTableStream(dis, sc, scratch, false) : new long[0];
                    tg = tc > 0 ? readTupleTableStream(dis, tc, scratch, true) : new long[0]; mg = mc > 0 ? readTupleTableStream(dis, mc, scratch, true) : new long[0];
                    cf = cc > 0 ? readTupleTableStream(dis, cc, scratch, false) : new long[0];
                }
                int[] vocabHashTable = buildHashTable(vocabBlob, vocabOffsets, 1, 0, vc, 0, true, null);
                CompactIntListBuilder rawS1 = new CompactIntListBuilder(18000, 260000), rawS2 = new CompactIntListBuilder(16000, 220000),
                        rawS3 = new CompactIntListBuilder(12000, 160000), rawCon = new CompactIntListBuilder(10000, 120000);
                for (int i = 0, skelLimit = Math.min(vc, TOP_SKEL_WORDS); i < skelLimit; i++) {
                    int st = vocabOffsets[i], len = vocabOffsets[i + 1] - st; if (len < 2) continue;
                    String w = new String(vocabBlob, st, len, StandardCharsets.UTF_8); if (w.length() < 2) continue;
                    rawS1.add(skeleton1(w), i); rawS2.add(skeleton2(w), i); if (i < TOP_SKEL3_WORDS) rawS3.add(skeleton3(w), i); if (i < TOP_CON_WORDS) rawCon.add(consonantKey(w), i);
                }
                Snapshot built = new Snapshot(vc, vocabBlob, vocabOffsets, vocabHashTable, unigramQ, bg, sb, tg, mg, cf, rawS1.build(), rawS2.build(), rawS3.build(), rawCon.build());
                snapshot = built; if (cacheDir != null) writeBinaryCache(cacheDir, built); loadMs = (System.nanoTime() - t0) / 1_000_000L; lastLoadFailureMs = 0L;
            } catch (Throwable err) { lastLoadFailureMs = System.currentTimeMillis(); }
            finally { loading = false; READY.countDown(); }
        }
    }

    private static long[] readTupleTableStream(DataInputStream dis, int count, byte[] tmp, boolean triple) throws Exception {
        long[] entries = new long[count]; int bytes2 = count * 2, w1Shift = triple ? 40 : 24;
        dis.readFully(tmp, 0, bytes2); for (int i = 0, currW1 = 0; i < count; i++) entries[i] = ((long) (currW1 += u16(tmp, i * 2))) << w1Shift;
        if (triple) { dis.readFully(tmp, 0, bytes2); for (int i = 0; i < count; i++) entries[i] |= ((long) u16(tmp, i * 2)) << 24; }
        dis.readFully(tmp, 0, bytes2); for (int i = 0; i < count; i++) entries[i] |= ((long) u16(tmp, i * 2)) << 8;
        dis.readFully(tmp, 0, count); for (int i = 0; i < count; i++) entries[i] |= (tmp[i] & 0xFFL);
        return entries;
    }

    private static boolean isPureSpaces(String sep) { if (sep.isEmpty()) return false; for (int i = 0; i < sep.length(); i++) { char c = sep.charAt(i); if (c != ' ' && c != '\t') return false; } return true; }

    private static boolean touchesHyphen(TokBuf tb, int idx) {
        if (idx > 0 && !tb.isBn[idx - 1] && !tb.toks[idx - 1].isEmpty() && isHyphen(tb.toks[idx - 1].charAt(tb.toks[idx - 1].length() - 1))) return true;
        return idx + 1 < tb.size && !tb.isBn[idx + 1] && !tb.toks[idx + 1].isEmpty() && isHyphen(tb.toks[idx + 1].charAt(0));
    }
}

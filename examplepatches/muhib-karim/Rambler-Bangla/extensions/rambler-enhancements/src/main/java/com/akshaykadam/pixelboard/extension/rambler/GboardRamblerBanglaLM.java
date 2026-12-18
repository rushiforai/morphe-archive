package com.akshaykadam.pixelboard.extension.rambler;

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
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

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
    private static final int LM_CACHE_MAGIC = 0x52424C4D; // "RBLM"
    private static final int LM_CACHE_VERSION = 1;
    private static final String LM_CACHE_FILE = "rblm_idx_v1.bin";

    private static final HashMap<String, String[]> CONFUSABLE_GROUPS = buildConfusableGroups();
    private static final HashMap<String, String> CURATED_SPLIT_COMPOUNDS = buildCuratedSplitCompounds();
    private static final HashSet<String> BOUND_ENCLITICS = GboardRamblerPayloadCodec.stringSet(
            "টা", "টি", "টার", "টির", "টায়", "টিতে", "টাকে", "টাতে",
            "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "গুলোই", "খানা", "খানি", "টুকু");
    private static final HashSet<String> BLOCKED_MERGE_W1 = GboardRamblerPayloadCodec.stringSet(
            "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ",
            "সব", "কোন", "কোনো", "যে", "সে", "এই", "ওই", "সেই", "কি", "কী",
            "না", "আর", "বা", "ও", "এ", "তার", "এর", "আমার", "তোমার", "করে", "হয়ে", "নিয়ে", "হয়", "তো", "জন");
    private static final HashSet<String> HOME_MODIFIERS = GboardRamblerPayloadCodec.stringSet(
            "একটা", "একটি", "খুব", "অনেক", "বড়", "ছোট", "নতুন", "সুন্দর", "কোন", "কোনো");

    private static final String[] WEARABLE_ENCLITICS = {"গুলো", "গুলা", "টা", "টি"};
    private static final String[][] PRESENT_CONT_PERF_SUFFIXES = {
            {"\u099b\u09bf", "\u09c7\u099b\u09bf"}, {"\u099b\u09c7", "\u09c7\u099b\u09c7"},
            {"\u099b\u09cb", "\u09c7\u099b\u09cb"}, {"\u099b\u09bf\u09b2\u09be\u09ae", "\u09c7\u099b\u09bf\u09b2\u09be\u09ae"},
            {"\u099b\u09c7\u09a8", "\u09c7\u099b\u09c7\u09a8"}};

    private static final HashSet<String> ASE_SUBJECTS = GboardRamblerPayloadCodec.stringSet(
            "লেখা", "বানান", "মেসেজ", "কল", "ফোন", "রিপ্লাই", "নোটিফিকেশন", "উত্তর", "কথা", "আওয়াজ", "শব্দ");
    private static final HashSet<String> PORE_PREV = GboardRamblerPayloadCodec.stringSet(
            "তাই", "একটু", "অনেক", "কিছুক্ষণ", "এর", "তার", "ঘণ্টা", "ঘন্টা", "মিনিট", "দিন", "সপ্তাহ", "মাস", "বছর");
    private static final HashSet<String> PORE_NEXT = GboardRamblerPayloadCodec.stringSet(
            "যাব", "যাবো", "আসব", "আসবো", "করব", "করবো", "বলব", "বলবো",
            "দেখব", "দেখবো", "খাব", "খাবো", "পাঠাব", "পাঠাবো", "কথা", "দেখা");
    private static final HashSet<String> WEARABLE_STEMS = GboardRamblerPayloadCodec.stringSet(
            "জামা", "জুতা", "জুতো", "শাড়ি", "কাপড়", "শার্ট", "প্যান্ট", "চশমা", "পাঞ্জাবি",
            "গেঞ্জি", "টুপি", "ঘড়ি", "মালা", "স্যান্ডেল", "বোরকা", "হিজাব", "মাস্ক", "পোশাক",
            "জ্যাকেট", "কোট", "সোয়েটার", "ব্লাউজ", "লুঙ্গি", "ওড়না", "মোজা", "বেল্ট", "জামাকাপড়");
    private static final HashMap<String, String> WEARABLE_FLIP_PAIRS = GboardRamblerPayloadCodec.stringMap(
            "পরতে", "পড়তে", "পরে", "পড়ে", "পরি", "পড়ি", "পরেছি", "পড়েছি",
            "পরেছে", "পড়েছে", "পরছে", "পড়ছে", "পরা", "পড়া");
    private static final HashSet<String> SITTING_SURFACES = GboardRamblerPayloadCodec.stringSet(
            "চেয়ারে", "মেঝেতে", "বিছানায়", "সোফায়", "মাটিতে", "পাশে", "পাড়ে", "একসাথে", "চুপচাপ", "এখানে", "ওখানে");
    private static final HashSet<String> BUS_PREV = GboardRamblerPayloadCodec.stringSet(
            "আমি", "আমরা", "তুমি", "তোমরা", "আপনি", "আপনারা", "সে", "তারা", "ও", "ওরা", "তিনি",
            "এখন", "আজ", "আজকে", "কাল", "কালকে", "সকালের", "রাতের", "দুপুরের", "বিকেলের", "লোকাল",
            "নতুন", "বড়", "ছোট", "কোন", "কোনো", "এই", "ওই", "সেই", "একটা", "একটি", "পরের", "আগের",
            "শেষ", "প্রথম", "থেকে", "দিয়ে", "বরং", "ঢাকার", "ঢাকা", "চট্টগ্রামের", "রাস্তার",
            "অফিসের", "কলেজের", "স্কুলের", "বিশ্ববিদ্যালয়ের",
            "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ");
    private static final HashSet<String> BUS_NEXT = GboardRamblerPayloadCodec.stringSet(
            "আছি", "আছে", "আছো", "আছেন", "যাই", "যাচ্ছি", "যাচ্ছে", "যাব", "যাবো",
            "করে", "উঠে", "উঠব", "উঠবো", "চড়ে", "চলে", "ছিলাম", "ছিল");
    private static final HashSet<String> OPENABLE_BASES = GboardRamblerPayloadCodec.stringSet(
            "দরজা", "জানালা", "দোকান", "অফিস", "গেট", "ব্যাংক", "হাসপাতাল", "মার্কেট", "বাজার", "বই", "খাতা", "বক্স", "প্যাকেট");
    private static final HashSet<String> NUMERIC_UNITS = GboardRamblerPayloadCodec.stringSet(
            "শতাংশ", "পার্সেন্ট", "টাকা", "বছর", "দিন", "জন", "মিনিট", "ঘণ্টা", "সেকেন্ড",
            "হাজার", "লাখ", "কোটি", "ডিগ্রি", "কেজি", "গ্রাম", "লিটার", "মিটার", "কিলোমিটার",
            "মাইল", "ফুট", "ইঞ্চি", "পয়েন্ট", "নম্বর", "মাস", "সপ্তাহ", "পৃষ্ঠা", "ডলার", "ইউরো", "টি", "টা", "খানা");
    private static final HashSet<String> ASI_PREV = GboardRamblerPayloadCodec.stringSet(
            "চলে", "ঘুরে", "ফিরে", "নিয়ে", "দিয়ে", "এসে", "বাড়ি", "বাসায়", "পরে", "আগে", "নিচে", "উপরে", "ভেতরে");
    private static final HashSet<String> ASO_PREV = GboardRamblerPayloadCodec.stringSet(
            "চলে", "ঘুরে", "ফিরে", "নিয়ে", "দিয়ে", "দেখিয়ে", "ভেতরে", "বাইরে", "এখানে", "তাড়াতাড়ি", "দ্রুত", "বাড়ি", "বাসায়");
    private static final HashSet<String> KHELA_PREV = GboardRamblerPayloadCodec.stringSet(
            "আজ", "আজকে", "কাল", "কালকে", "এখন", "রাতে", "বিকেলে", "সকালে", "বাংলাদেশের",
            "ক্রিকেট", "ফুটবল", "হকি", "ব্যাডমিন্টন", "টেনিস", "ভালো", "বড়", "দারুণ", "সুন্দর",
            "ফাইনাল", "আজকের", "কালকের", "সঙ্গে", "সাথে");
    private static final HashSet<String> KHELA_NEXT = GboardRamblerPayloadCodec.stringSet(
            "আছে", "হবে", "হচ্ছে", "চলছে", "শুরু", "শেষ", "দেখব", "দেখবো", "দেখছি", "দেখেছো", "দেখলাম", "খেলব", "খেলবো");
    private static final HashSet<String> FUL_PREV = GboardRamblerPayloadCodec.stringSet(
            "সাদা", "লাল", "নীল", "হলুদ", "গোলাপি", "তাজা", "সুন্দর", "বাগানে", "বাগানের");
    private static final HashSet<String> FUL_NEXT = GboardRamblerPayloadCodec.stringSet(
            "হাতে", "তুলে", "ফুটেছে", "ফোটে", "দিয়ে");
    private static final HashSet<String> JHAL_PREV = GboardRamblerPayloadCodec.stringSet(
            "একটু", "কম", "বেশি", "খুব", "তরকারিতে", "ভর্তায়");
    private static final HashSet<String> JHAL_NEXT = GboardRamblerPayloadCodec.stringSet(
            "বেশি", "কম", "খেতে", "লাগে", "হয়েছে");
    private static final HashSet<String> KHABAR_PREV = GboardRamblerPayloadCodec.stringSet(
            "গরম", "ঠান্ডা", "মজার", "তাজা", "দুপুরের", "রাতের", "সকালের", "টেবিলে");
    private static final HashSet<String> KHABAR_NEXT = GboardRamblerPayloadCodec.stringSet(
            "রাখা", "খেয়ে", "খাব", "খাবো", "তৈরি", "রান্না", "দাও", "দিও");
    private static final HashSet<String> SHOB_PREV = GboardRamblerPayloadCodec.stringSet(
            "একটি", "একটা", "অজ্ঞাত", "মৃত", "তার", "তাঁর", "মানুষের", "শিশুর", "নারীর");
    private static final HashSet<String> SHOB_NEXT = GboardRamblerPayloadCodec.stringSet(
            "ভেসে", "ভাসছে", "পড়ে", "উদ্ধার", "বহন", "দেহ", "দাহ", "সৎকার", "পোড়ানো");

    private static HashMap<String, String> buildCuratedSplitCompounds() {
        String[] triplets = {
                "বিশ্ব", "বিদ্যালয়", "বিশ্ববিদ্যালয়", "অর্থ", "নীতি", "অর্থনীতি", "রাজ", "নীতি", "রাজনীতি",
                "প্রধান", "মন্ত্রী", "প্রধানমন্ত্রী", "বাংলা", "দেশ", "বাংলাদেশ", "বাংলা", "দেশে", "বাংলাদেশে",
                "বাংলা", "দেশের", "বাংলাদেশের", "যোগা", "যোগ", "যোগাযোগ", "কিছু", "ক্ষণ", "কিছুক্ষণ",
                "অনেক", "ক্ষণ", "অনেকক্ষণ", "তাড়া", "তাড়ি", "তাড়াতাড়ি", "ঘোরা", "ঘুরি", "ঘোরাঘুরি",
                "আশে", "পাশে", "আশেপাশে", "কাছা", "কাছি", "কাছাকাছি", "মোটামু", "টি", "মোটামুটি",
                "পড়া", "শোনা", "পড়াশোনা", "ভালো", "বাসি", "ভালোবাসি", "রাম", "বলার", "রাম্বলার"
        };
        HashMap<String, String> map = new HashMap<>(64);
        for (int i = 0; i < triplets.length; i += 3) {
            map.put(triplets[i] + "\u0000" + triplets[i + 1], triplets[i + 2]);
        }
        return map;
    }

    private static HashMap<String, String[]> buildConfusableGroups() {
        String[][] groups = {
                {"আছে", "আসে"}, {"পরে", "পড়ে"}, {"পারে", "পাড়ে"}, {"খবর", "খাবার"}, {"ভুল", "ফুল"},
                {"কাজ", "কাছ"}, {"বৃষ্টি", "দৃষ্টি"}, {"বাসা", "ভাষা"}, {"ছাড়া", "সারা", "সাড়া"}, {"জোরে", "জর্জ"},
                {"দিন", "ডিন", "দীন"}, {"টাকা", "তাকা"}, {"আস্তে", "আসতে"}, {"নামে", "নেম"}, {"সব", "সাব", "শব"},
                {"বাড়ি", "বারি"}, {"পড়া", "পরা"}, {"পড়তে", "পরতে"}, {"পড়ছে", "পরছে"}, {"পড়েছে", "পরেছে"},
                {"পড়ি", "পরি"}, {"পড়েছি", "পরেছি"}, {"পাড়", "পার"}, {"কথা", "কোথা"}, {"জোর", "জোড়"},
                {"জাল", "জল", "ঝাল"}, {"দান", "ধান", "ডান"}, {"বন", "বোন"}, {"বসে", "বাসে"}, {"ভাত", "বাত"},
                {"মনে", "মানে"}, {"মাস", "মাছ"}, {"সোনা", "শোনা"}, {"সাল", "শাল"}, {"হাত", "হাট"},
                {"জমা", "জামা"}, {"ডাক", "ঢাক"}, {"তারা", "তাড়া"}, {"ধরা", "ধারা"}, {"পাতা", "পাঠা"},
                {"গড়া", "গরা"}, {"ঘোড়া", "ঘোরা"}, {"ভরা", "ভড়া"}, {"সরা", "সড়া"}, {"কড়া", "করা"},
                {"নাড়া", "নারা"}, {"চাস", "চাষ"}, {"কুল", "কূল"}, {"বিনা", "বীণা"}, {"বানি", "বাণী"},
                {"শাপ", "সাপ"}, {"শর", "সর"}, {"নিচ", "নীচ"}, {"বেস", "বেশ"}, {"আসি", "আছি", "আশি"},
                {"আসো", "আছো"}, {"করুন", "করুণ"}, {"আস", "আশ"}, {"ডাল", "ঢাল"}, {"চাল", "ছাল"},
                {"কাল", "খাল"}, {"দর", "ধর"}, {"মাথা", "মাতা"}, {"খেলা", "খোলা"}, {"লাগে", "লেগে"},
                {"ঝড়", "জ্বর"}, {"ছোট", "চোট"}
        };
        HashMap<String, String[]> map = new HashMap<>(256);
        for (String[] g : groups) {
            for (String w : g) map.put(w, g);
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
    private static final ThreadLocal<byte[]> UTF8_SCRATCH = ThreadLocal.withInitial(() -> new byte[256]);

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
                byte[] keyBlob, int[] keyOffsets, int[] postingStarts, char[] postings, int[] hashTable) {
            this.keyBlob = keyBlob;
            this.keyOffsets = keyOffsets;
            this.postingStarts = postingStarts;
            this.postings = postings;
            this.hashTable = hashTable;
            this.hashMask = hashTable.length == 0 ? 0 : (hashTable.length - 1);
        }

        int findKeyIndex(String key) {
            if (key == null || key.isEmpty() || hashTable.length == 0) return -1;
            return probeUtf8Table(key, keyBlob, keyOffsets, hashTable, hashMask);
        }
    }

    private static int probeUtf8Table(String key, byte[] blob, int[] offsets, int[] table, int mask) {
        byte[] buf = encodeScratchUtf8(key);
        int keyLen = GboardRamblerPayloadCodec.appendUtf8(buf, 0, key);
        int slot = GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, keyLen) & mask;
        while (true) {
            int k = table[slot];
            if (k < 0) return -1;
            int start = offsets[k];
            if (offsets[k + 1] - start == keyLen && GboardRamblerLoanRepair.bytesEqual(blob, start, buf, 0, keyLen)) {
                return k;
            }
            slot = (slot + 1) & mask;
        }
    }

    private static int[] buildUniqueHashTable(byte[] blob, int[] offsets, int keyCount, int cap) {
        int[] next = new int[cap];
        Arrays.fill(next, -1);
        int mask = cap - 1;
        for (int k = 0; k < keyCount; k++) {
            int start = offsets[k];
            int slot = GboardRamblerLoanRepair.fnv1a32Bytes(blob, start, offsets[k + 1] - start) & mask;
            while (next[slot] >= 0) slot = (slot + 1) & mask;
            next[slot] = k;
        }
        return next;
    }

    /** Zero-boxing primitive linked-list builder for {@link CompactIntListIndex}. */
    private static final class CompactIntListBuilder {
        private byte[] keyBlob;
        private int keyBlobPos;
        private int[] keyOffsets, keyHead, keyTail, hashTable, nodeNext;
        private byte[] keyBucketCount;
        private char[] nodeWordId;
        private int keyCount, hashMask, nodeCount;

        CompactIntListBuilder(int estKeys, int estBytes) {
            int cap = GboardRamblerLoanRepair.tableCapacityFor(estKeys);
            int kCap = Math.max(64, estKeys);
            keyBlob = new byte[Math.max(1024, estBytes)];
            keyOffsets = new int[kCap + 1];
            keyHead = new int[kCap];
            keyTail = new int[kCap];
            keyBucketCount = new byte[kCap];
            hashTable = new int[cap];
            Arrays.fill(hashTable, -1);
            hashMask = cap - 1;
            nodeWordId = new char[kCap];
            nodeNext = new int[kCap];
        }

        void add(String key, int wordId) {
            if (key == null || key.isEmpty()) return;
            byte[] buf = encodeScratchUtf8(key);
            int keyLen = GboardRamblerPayloadCodec.appendUtf8(buf, 0, key);
            int hash = GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, keyLen);
            int slot = hash & hashMask;
            int k = -1;
            while (true) {
                int existing = hashTable[slot];
                if (existing < 0) {
                    if ((keyCount + 1) * 2 > hashTable.length) {
                        hashTable = buildUniqueHashTable(keyBlob, keyOffsets, keyCount, hashTable.length << 1);
                        hashMask = hashTable.length - 1;
                        slot = hash & hashMask;
                        while (hashTable[slot] >= 0) slot = (slot + 1) & hashMask;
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
                if (keyOffsets[existing + 1] - eStart == keyLen
                        && GboardRamblerLoanRepair.bytesEqual(keyBlob, eStart, buf, 0, keyLen)) {
                    k = existing;
                    break;
                }
                slot = (slot + 1) & hashMask;
            }
            int cnt = keyBucketCount[k] & 0xFF;
            if (cnt >= MAX_BUCKET_ENTRIES) return;
            int n = nodeCount++;
            if (n >= nodeWordId.length) {
                int nextLen = nodeWordId.length * 2;
                nodeWordId = Arrays.copyOf(nodeWordId, nextLen);
                nodeNext = Arrays.copyOf(nodeNext, nextLen);
            }
            nodeWordId[n] = (char) wordId;
            nodeNext[n] = -1;
            if (keyHead[k] < 0) keyHead[k] = n;
            else nodeNext[keyTail[k]] = n;
            keyTail[k] = n;
            keyBucketCount[k] = (byte) (cnt + 1);
        }

        CompactIntListIndex build() {
            if (keyCount == 0) return CompactIntListIndex.EMPTY;
            byte[] finalBlob = keyBlobPos == keyBlob.length ? keyBlob : Arrays.copyOf(keyBlob, keyBlobPos);
            int[] finalOffsets = Arrays.copyOf(keyOffsets, keyCount + 1);
            finalOffsets[keyCount] = keyBlobPos;
            int[] postingStarts = new int[keyCount + 1];
            char[] postings = new char[nodeCount];
            int p = 0;
            for (int k = 0; k < keyCount; k++) {
                postingStarts[k] = p;
                for (int n = keyHead[k]; n >= 0; n = nodeNext[n]) postings[p++] = nodeWordId[n];
            }
            postingStarts[keyCount] = p;
            int cap = GboardRamblerLoanRepair.tableCapacityFor(keyCount);
            int[] finalTable = cap == hashTable.length
                    ? hashTable
                    : buildUniqueHashTable(finalBlob, finalOffsets, keyCount, cap);
            return new CompactIntListIndex(finalBlob, finalOffsets, postingStarts, postings, finalTable);
        }
    }

    private static byte[] encodeScratchUtf8(String s) {
        int maxBytes = s.length() * 3 + 4;
        byte[] buf = UTF8_SCRATCH.get();
        return buf.length < maxBytes ? new byte[maxBytes] : buf;
    }

    static final class Snapshot {
        final int vocabCount;
        final byte[] vocabBlob;
        final int[] vocabOffsets;
        final int[] vocabHashTable;
        final int vocabHashMask;
        final byte[] unigramQ;
        final long[] bigramEntries;     // sorted on (entry >>> 8) = ((long) w1 << 16) | w2
        final long[] skipBigramEntries; // distance-2 skip-bigrams (w_{i-2}, w_i), RBLM v2+
        final long[] trigramEntries;    // RBLM v3: ((w1<<40)|(w2<<24)|(w3<<8)|q), sorted on (entry >>> 8)
        final long[] mergeEntries;      // RBLM v3: ((w1<<40)|(w2<<24)|(wm<<8)|dq), sorted on (entry >>> 24)
        final long[] confusableEntries; // RBLM v3: ((src<<24)|(dst<<8)|margin_q), sorted on (entry >>> 8)
        final CompactIntListIndex skel1Index, skel2Index, skel3Index, conKeyIndex;

        Snapshot(
                int vocabCount, byte[] vocabBlob, int[] vocabOffsets, int[] vocabHashTable, byte[] unigramQ,
                long[] bigramEntries, long[] skipBigramEntries, long[] trigramEntries,
                long[] mergeEntries, long[] confusableEntries,
                CompactIntListIndex skel1Index, CompactIntListIndex skel2Index,
                CompactIntListIndex skel3Index, CompactIntListIndex conKeyIndex) {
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
        if (s == null || word == null || word.isEmpty() || s.vocabHashTable.length == 0) return -1;
        return probeUtf8Table(word, s.vocabBlob, s.vocabOffsets, s.vocabHashTable, s.vocabHashMask);
    }

    private static String wordAt(Snapshot s, int id) {
        int start = s.vocabOffsets[id];
        return new String(s.vocabBlob, start, s.vocabOffsets[id + 1] - start, StandardCharsets.UTF_8);
    }

    private GboardRamblerBanglaLM() {}

    private static boolean inFailureCooldown() {
        long failAt = lastLoadFailureMs;
        if (failAt == 0L) return false;
        long elapsed = System.currentTimeMillis() - failAt;
        return elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS;
    }

    private static boolean tryBeginLoad() {
        if (snapshot != null || loading || inFailureCooldown()) return false;
        synchronized (GboardRamblerBanglaLM.class) {
            if (snapshot != null || loading || inFailureCooldown()) return false;
            if (READY.getCount() == 0L) READY = new CountDownLatch(1);
            loading = true;
            return true;
        }
    }

    /** Starts one-time background decompression & indexing; never throws. */
    public static void preload() {
        if (!tryBeginLoad()) return;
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

    static void resetColdWaitForVoice() { COLD_WAITED.remove(); }

    /** Returns the loaded LM snapshot, waiting once within the shared 150 ms cold-start deadline. */
    static Snapshot ensureSnapshotNonBlocking() {
        Snapshot s = snapshot;
        if (s != null) return s;
        preload();
        if ((s = snapshot) != null) return s;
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

    public static boolean isLoaded() { Snapshot s = snapshot; return s != null && s.vocabCount > 0; }
    public static long getLoadMs() { return loadMs; }
    public static int vocabCount() { Snapshot s = snapshot; return s != null ? s.vocabCount : GboardRamblerBanglaLMData.VOCAB_COUNT; }
    public static int bigramCount() { Snapshot s = snapshot; return s != null ? s.bigramEntries.length : GboardRamblerBanglaLMData.BIGRAM_COUNT; }
    public static int skipBigramCount() { Snapshot s = snapshot; return s != null ? s.skipBigramEntries.length : GboardRamblerBanglaLMData.SKIP_BIGRAM_COUNT; }
    public static int trigramCount() { Snapshot s = snapshot; return s != null ? s.trigramEntries.length : GboardRamblerBanglaLMData.TRIGRAM_COUNT; }
    public static int mergeCount() { Snapshot s = snapshot; return s != null ? s.mergeEntries.length : GboardRamblerBanglaLMData.MERGE_COUNT; }
    public static int confusableCount() { Snapshot s = snapshot; return s != null ? s.confusableEntries.length : GboardRamblerBanglaLMData.CONFUSABLE_COUNT; }

    static double unigramLogP(String word) { return unigramLogP(ensureSnapshotNonBlocking(), word); }

    /** Public unigram log-probability helper (negative logP; smaller magnitude = more frequent). */
    public static double wordUnigramLogP(String word) {
        if (word == null || word.isEmpty()) return UNK_UNIGRAM_LOG_P;
        String nfc = Normalizer.normalize(word.trim(), Normalizer.Form.NFC);
        return unigramLogP(ensureSnapshotNonBlocking(), nfc);
    }

    /**
     * Predicts top next Bengali words using O(log N) trigram/bigram binary search,
     * falling back to vocabulary prefix completions when {@code partialPrefix} is provided.
     */
    public static List<String> predictNextWords(
            String prev2, String prev1, String partialPrefix, int limit) {
        if (limit <= 0) return Collections.emptyList();
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.vocabCount <= 0) return Collections.emptyList();

        String p2 = normalizePredictToken(prev2);
        String p1 = normalizePredictToken(prev1);
        String prefix = normalizePredictToken(partialPrefix);
        byte[] prefixUtf8 = null;
        int prefixLen = 0;
        if (prefix != null && !prefix.isEmpty()) {
            byte[] scratch = encodeScratchUtf8(prefix);
            prefixLen = GboardRamblerPayloadCodec.appendUtf8(scratch, 0, prefix);
            prefixUtf8 = Arrays.copyOf(scratch, prefixLen);
        }

        int idPrev2 = p2 == null ? -1 : wordId(s, p2);
        int idPrev1 = p1 == null ? -1 : wordId(s, p1);
        HashMap<Integer, Double> scores = new HashMap<>(32);

        if (idPrev2 >= 0 && idPrev1 >= 0 && s.trigramEntries.length > 0) {
            long targetPrefix = (((long) idPrev2) << 16) | (idPrev1 & 0xFFFFL);
            int idx = lowerBoundTrigram(s.trigramEntries, targetPrefix);
            if (idx >= 0) {
                for (int i = idx; i < s.trigramEntries.length; i++) {
                    long entry = s.trigramEntries[i];
                    if ((entry >>> 24) != targetPrefix) break;
                    int w3 = (int) ((entry >>> 8) & 0xFFFFL);
                    if (w3 < 0 || w3 >= s.vocabCount) continue;
                    if (prefixLen > 0 && !wordStartsWithUtf8(s, w3, prefixUtf8, prefixLen)) continue;
                    int q = (int) (entry & 0xFFL);
                    double sc = -(q / 32.0) + 0.75 + 0.05 * unigramIdLogP(s, w3);
                    Double cur = scores.get(w3);
                    if (cur == null || sc > cur) scores.put(w3, sc);
                }
            }
        }

        if (idPrev1 >= 0 && s.bigramEntries.length > 0) {
            int idx = lowerBoundBigram(s.bigramEntries, idPrev1);
            if (idx >= 0) {
                for (int i = idx; i < s.bigramEntries.length; i++) {
                    long entry = s.bigramEntries[i];
                    if ((int) (entry >>> 24) != idPrev1) break;
                    int w2 = (int) ((entry >>> 8) & 0xFFFFL);
                    if (w2 < 0 || w2 >= s.vocabCount) continue;
                    if (prefixLen > 0 && !wordStartsWithUtf8(s, w2, prefixUtf8, prefixLen)) continue;
                    int q = (int) (entry & 0xFFL);
                    double sc = -(q / 32.0) + 0.05 * unigramIdLogP(s, w2);
                    Double cur = scores.get(w2);
                    scores.put(w2, cur == null ? sc : (cur + 0.10));
                }
            }
        }

        if (prefixLen > 0 && scores.size() < limit) {
            for (int wid = 0; wid < s.vocabCount; wid++) {
                if (scores.containsKey(wid)) continue;
                if (wordStartsWithUtf8(s, wid, prefixUtf8, prefixLen)) {
                    scores.put(wid, unigramIdLogP(s, wid) - BACKOFF_PENALTY);
                }
            }
        }

        if (scores.isEmpty()) return Collections.emptyList();
        ArrayList<Map.Entry<Integer, Double>> ranked = new ArrayList<>(scores.entrySet());
        Collections.sort(ranked, new Comparator<Map.Entry<Integer, Double>>() {
            @Override
            public int compare(Map.Entry<Integer, Double> a, Map.Entry<Integer, Double> b) {
                int cmp = Double.compare(b.getValue(), a.getValue());
                return cmp != 0 ? cmp : Integer.compare(a.getKey(), b.getKey());
            }
        });

        ArrayList<String> out = new ArrayList<>(Math.min(limit, ranked.size()));
        for (int i = 0; i < ranked.size() && out.size() < limit; i++) {
            String w = wordAt(s, ranked.get(i).getKey());
            if (isValidPredictedBanglaWord(w)) out.add(w);
        }
        return out.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(out);
    }

    private static String normalizePredictToken(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        return Normalizer.normalize(trimmed, Normalizer.Form.NFC);
    }

    private static double unigramIdLogP(Snapshot s, int id) {
        if (s == null || id < 0 || id >= s.unigramQ.length) return UNK_UNIGRAM_LOG_P;
        return -((s.unigramQ[id] & 0xFF) / 32.0);
    }

    private static boolean wordStartsWithUtf8(Snapshot s, int id, byte[] prefixUtf8, int prefixLen) {
        int start = s.vocabOffsets[id];
        int len = s.vocabOffsets[id + 1] - start;
        if (len <= prefixLen) return false;
        return GboardRamblerLoanRepair.bytesEqual(s.vocabBlob, start, prefixUtf8, 0, prefixLen);
    }

    private static int lowerBoundBigram(long[] arr, int w1Id) {
        int lo = 0, hi = arr.length - 1, ans = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int w1 = (int) (arr[mid] >>> 24);
            if (w1 < w1Id) lo = mid + 1;
            else if (w1 > w1Id) hi = mid - 1;
            else { ans = mid; hi = mid - 1; }
        }
        return ans;
    }

    private static int lowerBoundTrigram(long[] arr, long targetPrefix) {
        int lo = 0, hi = arr.length - 1, ans = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long key = arr[mid] >>> 24;
            if (key < targetPrefix) lo = mid + 1;
            else if (key > targetPrefix) hi = mid - 1;
            else { ans = mid; hi = mid - 1; }
        }
        return ans;
    }

    private static boolean isValidPredictedBanglaWord(String w) {
        if (w == null || w.isEmpty() || !GboardRamblerPayloadCodec.containsBengali(w)) return false;
        for (int i = 0; i < w.length(); i++) {
            if (!GboardRamblerPayloadCodec.isBengaliWordChar(w.charAt(i))) return false;
        }
        return true;
    }

    private static double unigramLogP(Snapshot s, String word) {
        if (s == null || word == null) return UNK_UNIGRAM_LOG_P;
        int id = wordId(s, word);
        return id < 0 ? UNK_UNIGRAM_LOG_P : -((s.unigramQ[id] & 0xFF) / 32.0);
    }

    static boolean hasExplicitBigram(String prev, String word) {
        return findExplicitBigramQ(ensureSnapshotNonBlocking(), prev, word) >= 0;
    }

    static double bigramLogP(String prev, String word) { return bigramLogP(ensureSnapshotNonBlocking(), prev, word); }

    private static double bigramLogP(Snapshot s, String prev, String word) {
        if (prev == null || prev.isEmpty()) return unigramLogP(s, word);
        int q = findExplicitBigramQ(s, prev, word);
        if (q >= 0) return -(q / 32.0);
        return Math.max(BACKOFF_FLOOR_LOG_P, unigramLogP(s, word) - BACKOFF_PENALTY);
    }

    static double contextScore(String prev, String cand, String next) {
        return contextScore(ensureSnapshotNonBlocking(), null, prev, cand, next, null);
    }

    private static boolean isClothingWearableNoun(String word) {
        if (word == null || word.isEmpty()) return false;
        if (WEARABLE_STEMS.contains(word)) return true;
        for (String suf : WEARABLE_ENCLITICS) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)
                    && WEARABLE_STEMS.contains(word.substring(0, word.length() - suf.length()))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBusContextPrev(String prev) {
        if (prev == null || prev.isEmpty()) return false;
        for (int i = 0; i < prev.length(); i++) {
            char c = prev.charAt(i);
            if ((c >= '0' && c <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(c)) return true;
        }
        return BUS_PREV.contains(prev);
    }

    private static boolean isOpenableForKhola(String prev) {
        if (prev == null || prev.isEmpty()) return false;
        String base = prev;
        if (base.length() > 3 && (base.endsWith("টা") || base.endsWith("টি"))) {
            base = base.substring(0, base.length() - 2);
        } else if (base.length() > 5 && (base.endsWith("গুলো") || base.endsWith("গুলা"))) {
            base = base.substring(0, base.length() - 4);
        }
        return OPENABLE_BASES.contains(base);
    }

    private static boolean isBlockedContextualFlip(String obs, String cand, String prev, String next) {
        if (("আছি".equals(obs) && "আশি".equals(cand)) || ("আশি".equals(obs) && "আছি".equals(cand))) return true;
        if ("আশি".equals(obs) && "আসি".equals(cand) && NUMERIC_UNITS.contains(next)) return true;
        if ("আসি".equals(obs) && "আছি".equals(cand) && ASI_PREV.contains(prev)) return true;
        if ("আসো".equals(obs) && "আছো".equals(cand) && ASO_PREV.contains(prev)) return true;
        if ("বাসে".equals(obs) && "বসে".equals(cand)
                && !SITTING_SURFACES.contains(prev) && (isBusContextPrev(prev) || BUS_NEXT.contains(next))) {
            return true;
        }
        if (cand.equals(WEARABLE_FLIP_PAIRS.get(obs)) && isClothingWearableNoun(prev)) return true;
        if ("খেলা".equals(obs) && "খোলা".equals(cand)
                && !isOpenableForKhola(prev) && (KHELA_PREV.contains(prev) || KHELA_NEXT.contains(next))) {
            return true;
        }
        if ("আসে".equals(obs) && "আছে".equals(cand) && ASE_SUBJECTS.contains(prev)) return true;
        if ("পরে".equals(obs) && "পড়ে".equals(cand) && (PORE_PREV.contains(prev) || PORE_NEXT.contains(next))) return true;
        if ("পাস".equals(obs) && "পাশ".equals(cand)) return true;
        if ("ফুল".equals(obs) && "ভুল".equals(cand) && (FUL_PREV.contains(prev) || FUL_NEXT.contains(next))) return true;
        if ("ঝাল".equals(obs) && "জল".equals(cand) && (JHAL_PREV.contains(prev) || JHAL_NEXT.contains(next))) return true;
        if ("খাবার".equals(obs) && "খবর".equals(cand) && (KHABAR_PREV.contains(prev) || KHABAR_NEXT.contains(next))) return true;
        if ("শব".equals(obs) && "সব".equals(cand) && (SHOB_PREV.contains(prev) || SHOB_NEXT.contains(next))) return true;
        return "পড়ে".equals(obs) && "পারে".equals(cand)
                && (prev == null || (!prev.endsWith("তে") && !"না".equals(prev)));
    }

    /** Never downgrade standard Bangla Academy chandrabindu (ঁ) or retroflex nasal conjuncts (ণ্ট/ণ্ঠ/ণ্ড) to informal spellings. */
    private static boolean isOrthographyDowngrade(String obs, String cand) {
        return (obs.indexOf('\u0981') >= 0 && obs.replace("\u0981", "").equals(cand))
                || (obs.contains("\u09a3\u09cd") && obs.replace("\u09a3\u09cd", "\u09a8\u09cd").equals(cand));
    }

    private static double skipBigramLogP(Snapshot s, String w1, String w2) {
        if (s == null || s.skipBigramEntries.length == 0 || w1 == null || w2 == null) return 0.0;
        int q = findExplicitPairQ(s, s.skipBigramEntries, w1, w2);
        // Flat floor on miss so skip-bigram terms add zero unigram frequency bias when absent.
        return q >= 0 ? -(q / 32.0) : BACKOFF_FLOOR_LOG_P;
    }

    static boolean hasExplicitTrigram(String w1, String w2, String w3) {
        return findExplicitTrigramQ(ensureSnapshotNonBlocking(), w1, w2, w3) >= 0;
    }

    private static long bsearchEntry(long[] arr, long target, int keyShift) {
        int lo = 0, hi = arr.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long val = arr[mid];
            long key = val >>> keyShift;
            if (key < target) lo = mid + 1;
            else if (key > target) hi = mid - 1;
            else return val;
        }
        return -1L;
    }

    private static int findExplicitTrigramQ(Snapshot s, String w1, String w2, String w3) {
        if (s == null || s.trigramEntries.length == 0 || w1 == null || w2 == null || w3 == null) return -1;
        int id1 = wordId(s, w1), id2 = wordId(s, w2), id3 = wordId(s, w3);
        if (id1 < 0 || id2 < 0 || id3 < 0) return -1;
        long val = bsearchEntry(s.trigramEntries, (((long) id1) << 32) | (((long) id2) << 16) | (id3 & 0xFFFFL), 8);
        return val < 0L ? -1 : (int) (val & 0xFFL);
    }

    private static double trigramBonus(Snapshot s, String w1, String w2, String w3) {
        int q = findExplicitTrigramQ(s, w1, w2, w3);
        if (q < 0) return 0.0;
        double bonus = 0.55 * (-(q / 32.0) - bigramLogP(s, w2, w3));
        return Math.max(-TRIGRAM_BONUS_CAP, Math.min(TRIGRAM_BONUS_CAP, bonus));
    }

    private static double contextScore(
            Snapshot s, String prev2, String prev, String cand, String next, String next2) {
        double score = (prev != null && !prev.isEmpty() ? bigramLogP(s, prev, cand) : unigramLogP(s, cand))
                + (next != null && !next.isEmpty() ? bigramLogP(s, cand, next) : 0.0)
                + 0.15 * unigramLogP(s, cand);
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

    /**
     * Contextually disambiguates homophones within clause boundaries when statistical evidence is
     * strong and supported by an explicit adjacent bigram (never crossing punctuation or Latin gaps).
     */
    public static String disambiguateSentence(String text, Set<String> protectedWords) {
        if (text == null || text.isEmpty() || !GboardRamblerPayloadCodec.containsBengali(text)) return text;
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.vocabCount == 0) return text;

        ArrayList<String> tokens = new ArrayList<>();
        ArrayList<Boolean> isBnWord = new ArrayList<>();
        int n = text.length();
        for (int idx = 0; idx < n; ) {
            boolean bn = GboardRamblerPayloadCodec.isBengaliWordChar(text.charAt(idx));
            int end = idx + 1;
            while (end < n && GboardRamblerPayloadCodec.isBengaliWordChar(text.charAt(end)) == bn) end++;
            tokens.add(text.substring(idx, end));
            isBnWord.add(bn);
            idx = end;
        }

        // Pass 1: High-confidence 1-to-2 OOV splits; Pass 2 & 3: bounded fixpoint disambig + merges.
        boolean changed = applyOovSplits(s, tokens, isBnWord, protectedWords);
        for (int iter = 0; iter < 3; iter++) {
            boolean iterChanged = disambiguateTokens(s, tokens, isBnWord, protectedWords);
            if (tokens.size() >= 3 && applyCompoundMerges(s, tokens, isBnWord, protectedWords)) iterChanged = true;
            if (!iterChanged) break;
            changed = true;
        }
        if (!changed) return text;
        StringBuilder sb = new StringBuilder(n + 16);
        for (int i = 0; i < tokens.size(); i++) sb.append(tokens.get(i));
        return sb.toString();
    }

    private static String adjacentWord(ArrayList<String> tokens, ArrayList<Boolean> isBnWord, int base, int dir) {
        int sepIdx = base + dir, wordIdx = base + 2 * dir;
        if (wordIdx < 0 || wordIdx >= tokens.size()) return null;
        return isBnWord.get(wordIdx) && isPureSpaces(tokens.get(sepIdx)) ? tokens.get(wordIdx) : null;
    }

    private static boolean disambiguateTokens(
            Snapshot s, ArrayList<String> tokens, ArrayList<Boolean> isBnWord, Set<String> protectedWords) {
        int m = tokens.size(), processedWords = 0;
        boolean changed = false;
        for (int t = 0; t < m; t++) {
            if (!isBnWord.get(t)) continue;
            if (++processedWords > MAX_DISAMBIG_WORDS) break;
            String obs = tokens.get(t);
            if (obs.length() < 2 || obs.length() > MAX_TOKEN_LEN || "টা".equals(obs) || "টি".equals(obs)) continue;
            if (isLockedToken(obs, protectedWords) || touchesHyphen(tokens, isBnWord, t)) continue;

            String prev = adjacentWord(tokens, isBnWord, t, -1);
            String prev2 = prev != null ? adjacentWord(tokens, isBnWord, t - 2, -1) : null;
            String next = adjacentWord(tokens, isBnWord, t, 1);
            String next2 = next != null ? adjacentWord(tokens, isBnWord, t + 2, 1) : null;
            if (prev == null && next == null) continue;

            boolean lexicalCohesion = wordId(s, obs) >= 0 && hasClauseLexicalCohesion(tokens, isBnWord, t, obs);

            // Clause-level 2-best Viterbi when adjacent tokens are both in CONFUSABLE_GROUPS
            if (next != null && !lexicalCohesion
                    && CONFUSABLE_GROUPS.containsKey(obs) && CONFUSABLE_GROUPS.containsKey(next)
                    && !isLockedToken(next, protectedWords)
                    && !touchesHyphen(tokens, isBnWord, t + 2)
                    && !(wordId(s, next) >= 0 && hasClauseLexicalCohesion(tokens, isBnWord, t + 2, next))) {
                String[] joint = pickBestConfusablePair(s, prev2, prev, obs, next, next2);
                if (joint != null) {
                    if (!joint[0].equals(obs)) { tokens.set(t, joint[0]); changed = true; }
                    if (!joint[1].equals(next)) { tokens.set(t + 2, joint[1]); changed = true; }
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

    private static boolean isLockedToken(String w, Set<String> protectedWords) {
        return (protectedWords != null && protectedWords.contains(w))
                || GboardRamblerLoanSpell.isCuratedLoanOutput(w)
                || GboardRamblerLoanRepair.isCanonicalLoanTarget(w);
    }

    private static boolean isCombiningMark(char c) {
        return (c >= '\u09be' && c <= '\u09cd') || c == '\u09d7' || c == '\u09bc' || c == '\u0981';
    }

    /** Protects an in-vocab word (e.g. "বন") when a longer compound in the same clause contains it (e.g. "সুন্দরবন"). */
    private static boolean hasClauseLexicalCohesion(
            ArrayList<String> tokens, ArrayList<Boolean> isBnWord, int idx, String obs) {
        int obsLen = obs.length();
        if (obsLen < 2) return false;
        int lo = idx, hi = idx, m = tokens.size();
        while (lo > 0 && (isBnWord.get(lo - 1) || !hasSentenceBoundary(tokens.get(lo - 1)))) lo--;
        while (hi + 1 < m && (isBnWord.get(hi + 1) || !hasSentenceBoundary(tokens.get(hi + 1)))) hi++;
        for (int j = lo; j <= hi; j++) {
            if (j == idx || !isBnWord.get(j)) continue;
            String other = tokens.get(j);
            int oLen = other.length();
            if (oLen < obsLen + 2) continue;
            if (other.endsWith(obs) && other.charAt(oLen - obsLen - 1) != '\u09cd') return true;
            if (other.startsWith(obs) && !isCombiningMark(other.charAt(obsLen))) return true;
        }
        return false;
    }

    private static boolean hasSentenceBoundary(String sep) {
        for (int i = 0; i < sep.length(); i++) {
            char c = sep.charAt(i);
            if (c == '.' || c == '?' || c == '!' || c == '\u0964' || c == '\u0965' || c == '\n' || c == '\r') {
                return true;
            }
        }
        return false;
    }

    private static String[] pickBestConfusablePair(
            Snapshot s, String prev2, String prev, String obs1, String obs2, String next2) {
        if (findExplicitBigramQ(s, obs1, obs2) >= 0) return null;
        if (prev != null && findExplicitBigramQ(s, prev, obs1) >= 0
                && next2 != null && findExplicitBigramQ(s, obs2, next2) >= 0) return null;
        String[] g1 = CONFUSABLE_GROUPS.get(obs1), g2 = CONFUSABLE_GROUPS.get(obs2);
        if (g1 == null || g2 == null) return null;
        double obsPairScore = scorePair(s, prev2, prev, obs1, obs2, next2);
        String best1 = obs1, best2 = obs2;
        double bestGain = 0.0;
        for (String c1 : g1) {
            if (c1.equals(obs1) || !GboardRamblerBanglaLexicon.editDistanceAtMost(obs1, c1, 3)
                    || isBlockedContextualFlip(obs1, c1, prev, obs2)) continue;
            for (String c2 : g2) {
                if (c2.equals(obs2) || !GboardRamblerBanglaLexicon.editDistanceAtMost(obs2, c2, 3)
                        || isBlockedContextualFlip(obs2, c2, c1, next2)
                        || findExplicitBigramQ(s, c1, c2) < 0) continue;
                double gain = scorePair(s, prev2, prev, c1, c2, next2) - obsPairScore;
                if (gain >= 3.80 && gain > bestGain) {
                    bestGain = gain;
                    best1 = c1;
                    best2 = c2;
                }
            }
        }
        return (best1.equals(obs1) && best2.equals(obs2)) ? null : new String[] {best1, best2};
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
            Snapshot s, String obs, String prev2, String prev, String next, String next2, boolean lexicalCohesion) {
        double obsScore = contextScore(s, prev2, prev, obs, next, next2);
        boolean prevExpObs = prev != null && findExplicitBigramQ(s, prev, obs) >= 0;
        boolean nextExpObs = next != null && findExplicitBigramQ(s, obs, next) >= 0;
        boolean doubleSupportedObs = prevExpObs && nextExpObs;
        boolean anyExpObs = prevExpObs || nextExpObs;
        double uObs = unigramLogP(s, obs);
        int obsVocabId = wordId(s, obs);
        boolean obsInVocab = obsVocabId >= 0;
        boolean obsCommonValid = obsInVocab && uObs >= COMMON_VALID_UNIGRAM_FLOOR;

        String k1 = GboardRamblerBanglaLexicon.skeleton1(obs);
        String k2 = GboardRamblerBanglaLexicon.skeleton2(obs);
        String bestTierA = null;
        double bestAdjustedScore = Double.NEGATIVE_INFINITY;

        if (!doubleSupportedObs && !lexicalCohesion) {
            // 1. Curated spoken-Bangla ASR confusable pairs
            String[] confGroup = CONFUSABLE_GROUPS.get(obs);
            if (confGroup != null) {
                for (String cand : confGroup) {
                    if (cand.equals(obs) || !GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 3)
                            || isBlockedContextualFlip(obs, cand, prev, next)) continue;
                    boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                    boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                    if (!prevExpCand && !nextExpCand) continue;
                    double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                    double minGain = !anyExpObs ? 1.65 : ((prevExpCand && nextExpCand) ? 2.40 : 3.20);
                    if (gain >= minGain && gain + 0.45 > bestAdjustedScore) {
                        bestAdjustedScore = gain + 0.45;
                        bestTierA = cand;
                    }
                }
            }

            // 1b. RBLM v3/v4 BanglaBERT-calibrated directed homophone pairs
            if (s.confusableEntries.length > 0 && obsInVocab) {
                int pos = findFirstConfusableIndex(s.confusableEntries, obsVocabId);
                while (pos >= 0 && pos < s.confusableEntries.length) {
                    long entry = s.confusableEntries[pos++];
                    if ((int) (entry >>> 24) != obsVocabId) break;
                    int dstId = (int) ((entry >>> 8) & 0xFFFFL);
                    if (dstId < 0 || dstId >= s.vocabCount) continue;
                    double calMargin = (entry & 0xFFL) / 32.0;
                    String cand = wordAt(s, dstId);
                    if (cand.equals(obs) || isOrthographyDowngrade(obs, cand)
                            || isBlockedContextualFlip(obs, cand, prev, next)) continue;
                    if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 2)
                            && !GboardRamblerBanglaLexicon.editDistanceAtMost(
                                    k1, GboardRamblerBanglaLexicon.skeleton1(cand), 2)) continue;
                    boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                    boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                    if ((!prevExpCand && !nextExpCand) || (uObs >= -5.20 && !(prevExpCand && nextExpCand))) continue;
                    double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                    double minGain = !anyExpObs
                            ? Math.max(1.65, calMargin)
                            : ((prevExpCand && nextExpCand)
                                    ? Math.max(2.40, calMargin + 0.50)
                                    : Math.max(3.20, calMargin + 1.0));
                    if (gain >= minGain && gain + 0.35 > bestAdjustedScore) {
                        bestAdjustedScore = gain + 0.35;
                        bestTierA = cand;
                    }
                }
            }

            // 2 & 3. Phonetic skeletons (skel1 / skel2 / skel3): OOV / ASR-corrupted tokens only
            if (!obsCommonValid && !GboardRamblerBanglaLexicon.isKnownOrInflected(obs)) {
                for (int level = 0; level < 2; level++) {
                    CompactIntListIndex idx = level == 0 ? s.skel1Index : s.skel2Index;
                    int ki = idx.findKeyIndex(level == 0 ? k1 : k2);
                    if (ki < 0) continue;
                    double bonus = level == 0 ? 0.40 : 0.20;
                    for (int p = idx.postingStarts[ki], pEnd = idx.postingStarts[ki + 1]; p < pEnd; p++) {
                        String cand = wordAt(s, idx.postings[p]);
                        if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 2
                                || isOrthographyDowngrade(obs, cand) || isBlockedContextualFlip(obs, cand, prev, next)
                                || !GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 2)) continue;
                        boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                        boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                        if (!prevExpCand && !nextExpCand) continue;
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

                // 3. Level-3 dental<->retroflex & hasanta-tolerant skeleton
                int ki3 = s.skel3Index.findKeyIndex(GboardRamblerBanglaLexicon.skeleton3(obs));
                if (ki3 >= 0) {
                    int maxDist = obs.length() <= 4 ? 1 : 2;
                    for (int p = s.skel3Index.postingStarts[ki3], pEnd = s.skel3Index.postingStarts[ki3 + 1]; p < pEnd; p++) {
                        String cand = wordAt(s, s.skel3Index.postings[p]);
                        if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 2
                                || isOrthographyDowngrade(obs, cand) || isBlockedContextualFlip(obs, cand, prev, next)) continue;
                        if (!GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, maxDist)
                                && !GboardRamblerBanglaLexicon.editDistanceAtMost(
                                        k1, GboardRamblerBanglaLexicon.skeleton1(cand), maxDist)) continue;
                        if (!skel3FeatureNorm(obs).equals(skel3FeatureNorm(cand))) continue;
                        boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                        boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                        if (!prevExpCand && !nextExpCand) continue;
                        double minGain;
                        if (!anyExpObs) minGain = (prevExpCand && nextExpCand) ? 2.20 : 2.80;
                        else if (prevExpCand && nextExpCand) minGain = 3.40;
                        else continue;
                        double gain = contextScore(s, prev2, prev, cand, next, next2) - obsScore;
                        if (gain >= minGain && gain > bestAdjustedScore) {
                            bestAdjustedScore = gain;
                            bestTierA = cand;
                        }
                    }
                }
            }
        }
        if (bestTierA != null) return bestTierA;

        // Tier B: consonant-skeleton matra slips (out-of-lexicon unsupported obs only)
        if (!anyExpObs && uObs < -5.50 && !GboardRamblerBanglaLexicon.isKnownOrInflected(obs)) {
            int kiCon = s.conKeyIndex.findKeyIndex(consonantKey(obs));
            if (kiCon >= 0) {
                String bestTierB = null;
                double bestGainB = 0.0;
                for (int p = s.conKeyIndex.postingStarts[kiCon], pEnd = s.conKeyIndex.postingStarts[kiCon + 1]; p < pEnd; p++) {
                    String cand = wordAt(s, s.conKeyIndex.postings[p]);
                    if (cand.equals(obs) || Math.abs(cand.length() - obs.length()) > 1) continue;
                    if (obs.endsWith("\u09c7") && cand.length() == obs.length() - 1 && obs.startsWith(cand)) continue;
                    if (isPresentContPerfPair(obs, cand) || isVowelHeightVerbPair(obs, cand)
                            || !GboardRamblerBanglaLexicon.editDistanceAtMost(obs, cand, 1)) continue;
                    boolean prevExpCand = prev != null && findExplicitBigramQ(s, prev, cand) >= 0;
                    boolean nextExpCand = next != null && findExplicitBigramQ(s, cand, next) >= 0;
                    if (!prevExpCand && !nextExpCand) continue;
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
        if (a.length() != b.length() || !a.endsWith("\u09c7") || !b.endsWith("\u09c7")) return false;
        int diffs = 0;
        for (int i = 0; i < a.length(); i++) {
            char ca = a.charAt(i), cb = b.charAt(i);
            if (ca != cb) {
                if (!((ca == '\u09cb' && cb == '\u09c1') || (ca == '\u09c1' && cb == '\u09cb')
                        || (ca == '\u09c7' && cb == '\u09bf') || (ca == '\u09bf' && cb == '\u09c7'))) return false;
                diffs++;
            }
        }
        return diffs == 1;
    }

    private static boolean isPresentContPerfPair(String a, String b) {
        for (String[] pair : PRESENT_CONT_PERF_SUFFIXES) {
            if ((a.endsWith(pair[0]) && b.endsWith(pair[1])) || (a.endsWith(pair[1]) && b.endsWith(pair[0]))) {
                return true;
            }
        }
        return false;
    }

    private static String skel3FeatureNorm(String w) {
        String s2 = GboardRamblerBanglaLexicon.skeleton2(w);
        int n = s2.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s2.charAt(i);
            if (c == '\u09cd') continue;
            if (i == 0 && c == '\u0986') c = '\u0985';
            else if (c == '\u099f' || c == '\u09a0' || c == '\u09a5') c = '\u09a4';
            else if (c == '\u09a1' || c == '\u09a2' || c == '\u09a7') c = '\u09a6';
            sb.append(c);
        }
        return sb.toString();
    }

    private static boolean applyCompoundMerges(
            Snapshot s, ArrayList<String> tokens, ArrayList<Boolean> isBnWord, Set<String> protectedWords) {
        boolean any = false;
        for (int i = 0; i + 2 < tokens.size(); ) {
            if (!isBnWord.get(i) || !isBnWord.get(i + 2) || !isPureSpaces(tokens.get(i + 1))) { i++; continue; }
            String w1 = tokens.get(i), w2 = tokens.get(i + 2);
            if ((protectedWords != null && (protectedWords.contains(w1) || protectedWords.contains(w2)))
                    || touchesHyphen(tokens, isBnWord, i) || touchesHyphen(tokens, isBnWord, i + 2)) {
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

    private static String resolveSafeCompoundMerge(
            Snapshot s, ArrayList<String> tokens, ArrayList<Boolean> isBnWord, int idx, String w1, String w2) {
        String curated = CURATED_SPLIT_COMPOUNDS.get(w1 + "\u0000" + w2);
        if (curated != null) return curated;
        if ("ভালো".equals(w1) && "বাসা".equals(w2)) {
            String prev = adjacentWord(tokens, isBnWord, idx, -1);
            return (prev == null || !HOME_MODIFIERS.contains(prev)) ? "ভালোবাসা" : null;
        }
        if (s.mergeEntries.length == 0 || BLOCKED_MERGE_W1.contains(w1) || w1.equals(w2)) return null;
        long mergeEntry = findMergeEntry(s, w1, w2);
        if (mergeEntry < 0L) return null;
        int mergedId = (int) ((mergeEntry >>> 8) & 0xFFFFL);
        int dq = (int) (mergeEntry & 0xFFL);
        if (mergedId < 0 || mergedId >= s.vocabCount) return null;
        String merged = wordAt(s, mergedId);
        double uMerged = unigramLogP(s, merged);
        int biQ = findExplicitBigramQ(s, w1, w2);
        double u1 = unigramLogP(s, w1);
        if (BOUND_ENCLITICS.contains(w2)) {
            if (biQ < 0) return (dq >= 190 || (dq >= 48 && uMerged >= -5.65)) ? merged : null;
            double splitJoint = u1 - (biQ / 32.0);
            return (dq >= 190 || (dq >= 40 && (dq / 32.0) >= 1.25 && uMerged >= -5.65 && (uMerged - splitJoint) >= 1.20))
                    ? merged : null;
        }
        if (dq >= 190) return merged;
        if (dq >= 48) {
            double weaker = Math.min(u1, unigramLogP(s, w2));
            if (weaker < -5.30 && uMerged >= -4.60 && uMerged > weaker + 0.80) {
                if (biQ < 0 || (uMerged - (u1 - (biQ / 32.0))) >= 1.00) return merged;
            }
        }
        return null;
    }

    private static boolean applyOovSplits(
            Snapshot s, ArrayList<String> tokens, ArrayList<Boolean> isBnWord, Set<String> protectedWords) {
        boolean any = false;
        for (int i = 0; i < tokens.size(); ) {
            if (!isBnWord.get(i)) { i++; continue; }
            String w = tokens.get(i);
            int len = w.length();
            if (len < 4 || len > 22 || (protectedWords != null && protectedWords.contains(w))
                    || GboardRamblerLoanSpell.isCuratedLoanOutput(w) || wordId(s, w) >= 0
                    || GboardRamblerBanglaLexicon.isKnownOrInflected(w) || touchesHyphen(tokens, isBnWord, i)) {
                i++;
                continue;
            }
            String bestL = null, bestR = null;
            double bestScore = Double.NEGATIVE_INFINITY;
            for (int cut = 2; cut <= len - 2; cut++) {
                if (isCombiningMark(w.charAt(cut))) continue;
                String left = w.substring(0, cut), right = w.substring(cut);
                int biQ = findExplicitBigramQ(s, left, right);
                if (biQ < 0) continue;
                double sc = unigramLogP(s, left) - (biQ / 32.0);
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
        if (s == null || s.mergeEntries.length == 0) return -1L;
        int id1 = wordId(s, w1), id2 = wordId(s, w2);
        if (id1 < 0 || id2 < 0) return -1L;
        return bsearchEntry(s.mergeEntries, (((long) id1) << 16) | (id2 & 0xFFFFL), 24);
    }

    private static int findFirstConfusableIndex(long[] arr, int srcId) {
        int lo = 0, hi = arr.length - 1, ans = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int sId = (int) (arr[mid] >>> 24);
            if (sId < srcId) lo = mid + 1;
            else if (sId > srcId) hi = mid - 1;
            else { ans = mid; hi = mid - 1; }
        }
        return ans;
    }

    private static int findExplicitBigramQ(Snapshot s, String w1, String w2) {
        return s == null ? -1 : findExplicitPairQ(s, s.bigramEntries, w1, w2);
    }

    private static int findExplicitPairQ(Snapshot s, long[] arr, String w1, String w2) {
        if (s == null || arr == null || arr.length == 0 || w1 == null || w2 == null) return -1;
        int id1 = wordId(s, w1), id2 = wordId(s, w2);
        if (id1 < 0 || id2 < 0) return -1;
        long val = bsearchEntry(arr, (((long) id1) << 16) | (id2 & 0xFFFFL), 8);
        return val < 0L ? -1 : (int) (val & 0xFFL);
    }

    private static String consonantKey(String w) {
        String s1 = GboardRamblerBanglaLexicon.skeleton1(w);
        int n = s1.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s1.charAt(i);
            if (!((c >= '\u09be' && c <= '\u09cc') || c == '\u09d7' || c == '\u0981')) sb.append(c);
        }
        return sb.toString();
    }

    /** Loads synchronously on caller's background thread while respecting retry cooldowns. */
    static void loadQuietlyIfNeeded() {
        if (tryBeginLoad()) loadNow();
    }

    private static int cacheSchemaHash() {
        int h = GboardRamblerBanglaLMData.VOCAB_COUNT;
        h = h * 31 + GboardRamblerBanglaLMData.BIGRAM_COUNT;
        h = h * 31 + GboardRamblerBanglaLMData.SKIP_BIGRAM_COUNT;
        h = h * 31 + GboardRamblerBanglaLMData.TRIGRAM_COUNT;
        h = h * 31 + GboardRamblerBanglaLMData.MERGE_COUNT;
        h = h * 31 + GboardRamblerBanglaLMData.CONFUSABLE_COUNT;
        h = h * 31 + GboardRamblerBanglaLMData.ASSET_SHA256.hashCode();
        return h;
    }

    private static void writeCompactIndex(FileChannel ch, ByteBuffer buf, CompactIntListIndex idx)
            throws IOException {
        GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, idx.keyBlob);
        GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, idx.keyOffsets);
        GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, idx.postingStarts);
        GboardRamblerPayloadCodec.writeAlignedCharArray(ch, buf, idx.postings);
        GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, idx.hashTable);
    }

    private static CompactIntListIndex readCompactIndex(ByteBuffer src) throws IOException {
        byte[] keyBlob = GboardRamblerPayloadCodec.readAlignedByteArray(src, 4_000_000);
        int[] keyOffsets = GboardRamblerPayloadCodec.readAlignedIntArray(src, 262_144);
        int[] postingStarts = GboardRamblerPayloadCodec.readAlignedIntArray(src, 262_144);
        char[] postings = GboardRamblerPayloadCodec.readAlignedCharArray(src, 524_288);
        int[] hashTable = GboardRamblerPayloadCodec.readAlignedIntArray(src, 262_144);
        if (keyOffsets.length == 0 || keyOffsets.length != postingStarts.length
                || (hashTable.length != 0 && (hashTable.length & (hashTable.length - 1)) != 0)) {
            throw new IOException("Corrupt compact LM index");
        }
        return hashTable.length == 0
                ? CompactIntListIndex.EMPTY
                : new CompactIntListIndex(keyBlob, keyOffsets, postingStarts, postings, hashTable);
    }

    private static Snapshot tryLoadBinaryCache(File cacheFile) {
        if (cacheFile == null || !cacheFile.isFile()) return null;
        try {
            MappedByteBuffer mbb = GboardRamblerPayloadCodec.mapCacheFileReadOnly(
                    cacheFile, LM_CACHE_MAGIC, LM_CACHE_VERSION, cacheSchemaHash());
            if (mbb == null) return null;
            int vc = mbb.getInt();
            if (vc <= 0 || vc > 65_535) throw new IOException("Invalid LM vocab count");
            byte[] vocabBlob = GboardRamblerPayloadCodec.readAlignedByteArray(mbb, 8_000_000);
            int[] vocabOffsets = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 100_000);
            int[] vocabHashTable = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 262_144);
            byte[] unigramQ = GboardRamblerPayloadCodec.readAlignedByteArray(mbb, 100_000);
            long[] bigrams = GboardRamblerPayloadCodec.readAlignedLongArray(mbb, 1_000_000);
            long[] skipBigrams = GboardRamblerPayloadCodec.readAlignedLongArray(mbb, 1_000_000);
            long[] trigrams = GboardRamblerPayloadCodec.readAlignedLongArray(mbb, 1_000_000);
            long[] merges = GboardRamblerPayloadCodec.readAlignedLongArray(mbb, 200_000);
            long[] confusables = GboardRamblerPayloadCodec.readAlignedLongArray(mbb, 200_000);
            CompactIntListIndex skel1 = readCompactIndex(mbb);
            CompactIntListIndex skel2 = readCompactIndex(mbb);
            CompactIntListIndex skel3 = readCompactIndex(mbb);
            CompactIntListIndex conKey = readCompactIndex(mbb);
            GboardRamblerPayloadCodec.align8Read(mbb);
            if (mbb.remaining() != 4 || mbb.getInt() != ~LM_CACHE_MAGIC) {
                throw new IOException("Corrupt LM cache footer");
            }
            if (vocabOffsets.length < vc + 1 || unigramQ.length != vc
                    || vocabHashTable.length == 0
                    || (vocabHashTable.length & (vocabHashTable.length - 1)) != 0) {
                throw new IOException("Invalid LM vocab tables");
            }
            return new Snapshot(vc, vocabBlob, vocabOffsets, vocabHashTable, unigramQ,
                    bigrams, skipBigrams, trigrams, merges, confusables,
                    skel1, skel2, skel3, conKey);
        } catch (Throwable ignored) {
            cacheFile.delete();
            return null;
        }
    }

    private static boolean writeBinaryCache(File cacheDir, Snapshot s) {
        if (cacheDir == null || s == null) return false;
        return GboardRamblerPayloadCodec.writeBinaryCacheAtomic(
                cacheDir, LM_CACHE_FILE, LM_CACHE_MAGIC, LM_CACHE_VERSION, cacheSchemaHash(),
                (ch, buf) -> {
                    buf.clear();
                    buf.putInt(s.vocabCount);
                    buf.flip();
                    while (buf.hasRemaining()) ch.write(buf);
                    GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, s.vocabBlob);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.vocabOffsets);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.vocabHashTable);
                    GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, s.unigramQ);
                    GboardRamblerPayloadCodec.writeAlignedLongArray(ch, buf, s.bigramEntries);
                    GboardRamblerPayloadCodec.writeAlignedLongArray(ch, buf, s.skipBigramEntries);
                    GboardRamblerPayloadCodec.writeAlignedLongArray(ch, buf, s.trigramEntries);
                    GboardRamblerPayloadCodec.writeAlignedLongArray(ch, buf, s.mergeEntries);
                    GboardRamblerPayloadCodec.writeAlignedLongArray(ch, buf, s.confusableEntries);
                    writeCompactIndex(ch, buf, s.skel1Index);
                    writeCompactIndex(ch, buf, s.skel2Index);
                    writeCompactIndex(ch, buf, s.skel3Index);
                    writeCompactIndex(ch, buf, s.conKeyIndex);
                });
    }

    static void loadNow() {
        if (snapshot != null) { loading = false; READY.countDown(); return; }
        synchronized (LOAD_LOCK) {
            if (snapshot != null) { READY.countDown(); return; }
            long t0 = System.nanoTime();
            try {
                File cacheDir = GboardRamblerPayloadCodec.resolveUnlockedCacheDir();
                if (cacheDir != null) {
                    Snapshot cached = tryLoadBinaryCache(new File(cacheDir, LM_CACHE_FILE));
                    if (cached != null) {
                        snapshot = cached;
                        loadMs = (System.nanoTime() - t0) / 1_000_000L;
                        lastLoadFailureMs = 0L;
                        return;
                    }
                }

                int vc, bc, sc = 0, tc = 0, mc = 0, cc = 0;
                byte[] vocabBlob, unigramQ;
                int[] vocabOffsets;
                long[] bigramEntries, skipBigramEntries, trigramEntries, mergeEntries, confusableEntries;

                try (DataInputStream dis = new DataInputStream(new BufferedInputStream(
                        GboardRamblerPayloadCodec.openGzipAsset(
                                GboardRamblerBanglaLMData.assetName(), 16384), 16384))) {
                    byte[] hdr = new byte[16];
                    dis.readFully(hdr, 0, 16);
                    if (hdr[0] != 'R' || hdr[1] != 'B' || hdr[2] != 'L' || hdr[3] != 'M') {
                        throw new IllegalStateException("Invalid RBLM header");
                    }
                    int ver = GboardRamblerPayloadCodec.u16(hdr, 4);
                    if (ver < 1 || ver > 4) throw new IllegalStateException("Unsupported RBLM version: " + ver);
                    vc = GboardRamblerPayloadCodec.u16(hdr, 6);
                    bc = GboardRamblerPayloadCodec.s32(hdr, 8);
                    int vlen;
                    if (ver == 1) {
                        vlen = GboardRamblerPayloadCodec.s32(hdr, 12);
                    } else if (ver == 2) {
                        sc = GboardRamblerPayloadCodec.s32(hdr, 12);
                        vlen = dis.readInt();
                    } else {
                        sc = GboardRamblerPayloadCodec.s32(hdr, 12);
                        tc = dis.readInt();
                        mc = dis.readInt();
                        cc = dis.readInt();
                        vlen = dis.readInt();
                    }

                    byte[] rawVocab = new byte[vlen];
                    dis.readFully(rawVocab, 0, vlen);
                    vocabOffsets = new int[vc + 1];
                    int writePos = 0, wIdx = 0;
                    for (int i = 0; i < vlen; i++) {
                        byte b = rawVocab[i];
                        if (b == '\n') {
                            if (wIdx + 1 < vc) vocabOffsets[++wIdx] = writePos;
                        } else if (b != '\r') {
                            rawVocab[writePos++] = b;
                        }
                    }
                    while (wIdx + 1 < vc) vocabOffsets[++wIdx] = writePos;
                    vocabOffsets[vc] = writePos;
                    vocabBlob = writePos == rawVocab.length ? rawVocab : Arrays.copyOf(rawVocab, writePos);

                    unigramQ = new byte[vc];
                    dis.readFully(unigramQ, 0, vc);

                    int maxTableCount = Math.max(Math.max(bc, sc), Math.max(Math.max(tc, mc), cc));
                    byte[] ioScratch = new byte[Math.max(64, maxTableCount * 2)];
                    bigramEntries = readTupleTableStream(dis, bc, ioScratch, false);
                    skipBigramEntries = sc > 0 ? readTupleTableStream(dis, sc, ioScratch, false) : new long[0];
                    trigramEntries = tc > 0 ? readTupleTableStream(dis, tc, ioScratch, true) : new long[0];
                    mergeEntries = mc > 0 ? readTupleTableStream(dis, mc, ioScratch, true) : new long[0];
                    confusableEntries = cc > 0 ? readTupleTableStream(dis, cc, ioScratch, false) : new long[0];
                }

                int vocabCap = GboardRamblerLoanRepair.tableCapacityFor(vc);
                int[] vocabHashTable = new int[vocabCap];
                Arrays.fill(vocabHashTable, -1);
                int vocabMask = vocabCap - 1;
                for (int i = 0; i < vc; i++) {
                    int start = vocabOffsets[i], len = vocabOffsets[i + 1] - start;
                    if (len == 0) continue;
                    int slot = GboardRamblerLoanRepair.fnv1a32Bytes(vocabBlob, start, len) & vocabMask;
                    while (true) {
                        int existing = vocabHashTable[slot];
                        if (existing < 0) { vocabHashTable[slot] = i; break; }
                        int eStart = vocabOffsets[existing];
                        if (vocabOffsets[existing + 1] - eStart == len
                                && GboardRamblerLoanRepair.bytesEqual(vocabBlob, eStart, vocabBlob, start, len)) {
                            vocabHashTable[slot] = i;
                            break;
                        }
                        slot = (slot + 1) & vocabMask;
                    }
                }

                CompactIntListBuilder rawS1 = new CompactIntListBuilder(18000, 260000);
                CompactIntListBuilder rawS2 = new CompactIntListBuilder(16000, 220000);
                CompactIntListBuilder rawS3 = new CompactIntListBuilder(12000, 160000);
                CompactIntListBuilder rawCon = new CompactIntListBuilder(10000, 120000);
                int skelLimit = Math.min(vc, TOP_SKEL_WORDS);
                for (int i = 0; i < skelLimit; i++) {
                    int start = vocabOffsets[i], len = vocabOffsets[i + 1] - start;
                    if (len < 2) continue;
                    String w = new String(vocabBlob, start, len, StandardCharsets.UTF_8);
                    if (w.length() < 2) continue;
                    rawS1.add(GboardRamblerBanglaLexicon.skeleton1(w), i);
                    rawS2.add(GboardRamblerBanglaLexicon.skeleton2(w), i);
                    if (i < TOP_SKEL3_WORDS) rawS3.add(GboardRamblerBanglaLexicon.skeleton3(w), i);
                    if (i < TOP_CON_WORDS) rawCon.add(consonantKey(w), i);
                }

                Snapshot built = new Snapshot(
                        vc, vocabBlob, vocabOffsets, vocabHashTable, unigramQ,
                        bigramEntries, skipBigramEntries, trigramEntries, mergeEntries, confusableEntries,
                        rawS1.build(), rawS2.build(), rawS3.build(), rawCon.build());
                snapshot = built;
                if (cacheDir != null) {
                    writeBinaryCache(cacheDir, built);
                }
                loadMs = (System.nanoTime() - t0) / 1_000_000L;
                lastLoadFailureMs = 0L;
            } catch (Throwable err) {
                lastLoadFailureMs = System.currentTimeMillis();
            } finally {
                loading = false;
                READY.countDown();
            }
        }
    }

    private static long[] readTupleTableStream(
            DataInputStream dis, int count, byte[] tmp, boolean triple) throws Exception {
        long[] entries = new long[count];
        int bytes2 = count * 2;
        int w1Shift = triple ? 40 : 24;
        dis.readFully(tmp, 0, bytes2);
        int currW1 = 0;
        for (int i = 0; i < count; i++) {
            currW1 += GboardRamblerPayloadCodec.u16(tmp, i * 2);
            entries[i] = ((long) currW1) << w1Shift;
        }
        if (triple) {
            dis.readFully(tmp, 0, bytes2);
            for (int i = 0; i < count; i++) entries[i] |= ((long) GboardRamblerPayloadCodec.u16(tmp, i * 2)) << 24;
        }
        dis.readFully(tmp, 0, bytes2);
        for (int i = 0; i < count; i++) entries[i] |= ((long) GboardRamblerPayloadCodec.u16(tmp, i * 2)) << 8;
        dis.readFully(tmp, 0, count);
        for (int i = 0; i < count; i++) entries[i] |= (tmp[i] & 0xFFL);
        return entries;
    }

    private static boolean isPureSpaces(String sep) {
        if (sep.isEmpty()) return false;
        for (int i = 0; i < sep.length(); i++) {
            char c = sep.charAt(i);
            if (c != ' ' && c != '\t') return false;
        }
        return true;
    }

    private static boolean touchesHyphen(ArrayList<String> tokens, ArrayList<Boolean> isBnWord, int idx) {
        if (idx > 0 && !isBnWord.get(idx - 1)) {
            String left = tokens.get(idx - 1);
            if (!left.isEmpty() && GboardRamblerPayloadCodec.isHyphen(left.charAt(left.length() - 1))) return true;
        }
        if (idx + 1 < tokens.size() && !isBnWord.get(idx + 1)) {
            String right = tokens.get(idx + 1);
            if (!right.isEmpty() && GboardRamblerPayloadCodec.isHyphen(right.charAt(0))) return true;
        }
        return false;
    }
}

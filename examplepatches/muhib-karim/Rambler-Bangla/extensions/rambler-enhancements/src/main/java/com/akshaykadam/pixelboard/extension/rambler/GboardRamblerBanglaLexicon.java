package com.akshaykadam.pixelboard.extension.rambler;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Full-language offline Bengali orthography &amp; phonetic-skeleton spell-correction engine.
 *
 * <p>Backed by 144,346 authoritative Bengali words (including 54,495 productive inflections
 * from 89,851 stems) built from OpenBangla Keyboard (GPL-3.0) and LibreOffice {@code bn_BD}
 * Hunspell (GPL-2.0+/LGPL/MPL), with 29,724 spoken Bengali usage entries ranked from HermitDave
 * FrequencyWords (MIT / CC-BY-SA).</p>
 *
 * <p>Design invariants:
 * <ul>
 *   <li><b>Zero false positives on valid Bengali words:</b> All 144,346 valid words are stored in
 *       a compact sorted UTF-8 byte blob (~3.5 MB, zero per-word String GC overhead) and checked
 *       via binary search in ~5 microseconds.</li>
 *   <li><b>Level-1 Strict Homophone Skeleton:</b> Collapses Bengali characters pronounced
 *       identically in spoken Bangla ({@code শ/স/ষ}, {@code ণ/ন}, {@code ি/ী}, {@code ু/ূ},
 *       {@code য/জ}, {@code ড়/ঢ়/র}, {@code ৎ/ত}, {@code ং/ঙ}, {@code ঁ}) and snaps any OOV
 *       word to the highest-frequency valid Bengali word with the exact same sound skeleton.</li>
 *   <li><b>Level-2 Aspiration, Jofola &amp; Geminate Skeleton:</b> Over the top 20,000 spoken
 *       words (guarded by edit distance &le; 2), repairs common ASR/LLM mistakes such as
 *       {@code বুযে} &rarr; {@code বুঝে}, {@code খাছি} &rarr; {@code খাচ্ছি},
 *       {@code বেবহার} &rarr; {@code ব্যবহার}, and {@code উপস্তিত} &rarr; {@code উপস্থিত}.</li>
 *   <li><b>Agglutinative Suffix Fallback:</b> Strips common Bengali suffixes ({@code গুলো},
 *       {@code দের}, {@code টা}, {@code টি}, {@code কে}, {@code তে}, {@code এর}, {@code ই},
 *       {@code ও}, etc.), repairs the stem, and re-attaches the suffix.</li>
 * </ul>
 */
public final class GboardRamblerBanglaLexicon {

    private static final String[] SUFFIXES = {
        "গুলোতে", "গুলোই", "গুলোর", "গুলোকে", "গুলোও", "গুলাতে", "গুলাই", "গুলার", "গুলাও",
        "গুলো", "গুলা", "টুকু", "তুকু", "ভাবেই", "ভাবে", "দেরকে", "দেরই", "দেরও", "দের",
        "টাকে", "টাতে", "টার", "টায়", "টাও", "টাই",
        "টিকে", "টিতে", "টির", "টিও", "টিই", "মতো", "মত",
        "টা", "টি", "কেও", "কেই", "তেও", "তেই",
        "কে", "তে", "এর", "ের", "রা", "ই", "ও", "ে", "য়", "র"
    };

    private static final String[] PROTECT_SUFFIXES = {
        "গুলোতে", "গুলোই", "গুলোর", "গুলোকে", "গুলাতে", "গুলাই", "গুলার",
        "গুলো", "গুলা", "টুকু", "দেরকে", "দেরই", "দের", "টাকে", "টাতে", "টার", "টাও", "টাই", "টায়",
        "টিকে", "টিতে", "টির", "টিও", "টিই", "টা", "টি", "কেও", "কেই", "তেও", "তেই",
        "\u09af\u09bc\u09c7\u09b0", "\u09af\u09bc\u09c7",
        "তম", "বার", "জন",
        "কে", "তে", "এর", "ের", "ে", "য়", "রা", "ই", "ও"
    };

    private static final String[][] COLLOQUIAL_VERB_ENDINGS = {
        {"তেসিলাম", "তেছিলাম"},
        {"তেশিলাম", "তেছিলাম"},
        {"তেচিলাম", "তেছিলাম"},
        {"তেসিলা", "তেছিলা"},
        {"তেশিলা", "তেছিলা"},
        {"তেসিলো", "তেছিলো"},
        {"তেশিলো", "তেছিলো"},
        {"তেসিল", "তেছিল"},
        {"তেশিল", "তেছিল"},
        {"তেসেন", "তেছেন"},
        {"তেশেন", "তেছেন"},
        {"তেসি", "তেছি"},
        {"তেশি", "তেছি"},
        {"তেচি", "তেছি"},
        {"তেসে", "তেছে"},
        {"তেশে", "তেছে"},
        {"তেচে", "তেছে"},
        {"তেসো", "তেছো"},
        {"তেশো", "তেছো"},
        {"তেচো", "তেছো"},
        {"তাসি", "তাছি"},
        {"তাসে", "তাছে"},
        {"তাচি", "তাছি"},
        {"তাচে", "তাছে"},
    };

    private static final String[][] SHORT_COLLOQUIAL_VERB_ENDINGS = {
        {"সিলাম", "ছিলাম"},
        {"চিলাম", "ছিলাম"},
        {"সিলা", "ছিলা"},
        {"চিলা", "ছিলা"},
        {"সিলো", "ছিলো"},
        {"চিলো", "ছিলো"},
        {"সিল", "ছিল"},
        {"চিল", "ছিল"},
        {"সেন", "ছেন"},
        {"চেন", "ছেন"},
        {"সি", "ছি"},
        {"চি", "ছি"},
        {"সে", "ছে"},
        {"চে", "ছে"},
        {"সো", "ছো"},
        {"চো", "ছো"},
    };

    private static final String[][] GENITIVE_TA_TO_TTA = {
        {"তাকে", "টাকে"},
        {"তাতে", "টাতে"},
        {"তার", "টার"},
        {"তাও", "টাও"},
        {"তাই", "টাই"},
        {"তা", "টা"},
    };

    private static final String[][] NASAL_CONJUNCT_PAIRS = {
        {"\u09a8\u0997", "\u0999\u09cd\u0997"}, {"\u09a8\u09cd\u0997", "\u0999\u09cd\u0997"}, {"\u0982\u0997", "\u0999\u09cd\u0997"},
        {"\u09a8\u0995", "\u0999\u09cd\u0995"}, {"\u09a8\u09cd\u0995", "\u0999\u09cd\u0995"}, {"\u0982\u0995", "\u0999\u09cd\u0995"},
        {"\u09a8\u0996", "\u0999\u09cd\u0996"}, {"\u09a8\u09cd\u0996", "\u0999\u09cd\u0996"}, {"\u0982\u0996", "\u0999\u09cd\u0996"},
        {"\u09a8\u0998", "\u0999\u09cd\u0998"}, {"\u09a8\u09cd\u0998", "\u0999\u09cd\u0998"}, {"\u0982\u0998", "\u0999\u09cd\u0998"},
        {"\u09a8\u099a", "\u099e\u09cd\u099a"}, {"\u09a8\u09cd\u099a", "\u099e\u09cd\u099a"},
        {"\u09a8\u099b", "\u099e\u09cd\u099b"}, {"\u09a8\u09cd\u099b", "\u099e\u09cd\u099b"},
        {"\u09a8\u099c", "\u099e\u09cd\u099c"}, {"\u09a8\u09cd\u099c", "\u099e\u09cd\u099c"},
        {"\u09a8\u099d", "\u099e\u09cd\u099d"}, {"\u09a8\u09cd\u099d", "\u099e\u09cd\u099d"},
    };

    private static final char[] BENGALI_CONSONANTS = {
        '\u0995', '\u0996', '\u0997', '\u0998', '\u0999',
        '\u099a', '\u099b', '\u099c', '\u099d', '\u099e',
        '\u099f', '\u09a0', '\u09a1', '\u09a2', '\u09a3',
        '\u09a4', '\u09a5', '\u09a6', '\u09a7', '\u09a8',
        '\u09aa', '\u09ab', '\u09ac', '\u09ad', '\u09ae',
        '\u09af', '\u09b0', '\u09b2',
        '\u09b6', '\u09b7', '\u09b8', '\u09b9',
        '\u09dc', '\u09dd', '\u09df',
    };

    private static final int TOP_SPOKEN_LIMIT = 5000;
    private static final int MAX_INDEXED_SPOKEN = 65534;

    private static final class Snapshot {
        final byte[] validBlob;
        final int[] validOffsets; // length = validCount + 1
        final int validCount;
        final byte[] spokenBlob;
        final int[] spokenOffsets; // length = spokenCount + 1
        final int spokenCount;
        final int[] l1Table;       // open-addressing: (hash16 << 16) | (spokenIdx + 1), 0 = empty
        final int[] l2Table;
        final int[] l3Table;
        final int[] l4Table;
        final int[] topSpokenTable; // open-addressing over spokenBlob[0..TOP_SPOKEN_LIMIT): spokenIdx, -1 = empty

        Snapshot(byte[] validBlob, int[] validOffsets, int validCount,
                byte[] spokenBlob, int[] spokenOffsets, int spokenCount,
                int[] l1Table, int[] l2Table, int[] l3Table, int[] l4Table,
                int[] topSpokenTable) {
            this.validBlob = validBlob;
            this.validOffsets = validOffsets;
            this.validCount = validCount;
            this.spokenBlob = spokenBlob;
            this.spokenOffsets = spokenOffsets;
            this.spokenCount = spokenCount;
            this.l1Table = l1Table;
            this.l2Table = l2Table;
            this.l3Table = l3Table;
            this.l4Table = l4Table;
            this.topSpokenTable = topSpokenTable;
        }
    }

    private static volatile Snapshot snapshot;
    private static volatile boolean loading;
    private static volatile long lastLoadFailureMs;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;
    private static volatile CountDownLatch READY = new CountDownLatch(1);
    private static volatile long loadMs = -1L;
    private static final Object LOAD_LOCK = new Object();

    private GboardRamblerBanglaLexicon() {
    }

    /** Starts one-time background decompression &amp; indexing; never throws. */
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
        synchronized (GboardRamblerBanglaLexicon.class) {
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
            }, "rambler-bn-lexicon");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            synchronized (GboardRamblerBanglaLexicon.class) {
                loading = false;
                lastLoadFailureMs = System.currentTimeMillis();
                READY.countDown();
            }
        }
    }

    private static final ThreadLocal<Boolean> COLD_WAITED = new ThreadLocal<>();
    private static final int MAX_CORRECT_WORD_LEN = 48;
    private static final ThreadLocal<byte[]> UTF8_SCRATCH = new ThreadLocal<byte[]>() {
        @Override
        protected byte[] initialValue() {
            return new byte[256];
        }
    };

    static void resetColdWaitForVoice() {
        COLD_WAITED.remove();
        GboardRamblerBanglaLM.resetColdWaitForVoice();
    }

    /**
     * Returns the loaded snapshot, waiting within the single shared 150ms voice cold-start
     * deadline (at most once per voice commit) when preload is still finishing; non-voice callers
     * stay 0 ms non-blocking.
     */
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
                    CountDownLatch latch = READY;
                    latch.await(remMs, TimeUnit.MILLISECONDS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
            s = snapshot;
        }
        return s;
    }

    /** Deterministic blocking loader for JVM unit tests only (never called on voice commit thread). */
    public static int loadBlockingForTesting() {
        loadNow();
        Snapshot s = snapshot;
        return s == null ? 0 : s.validCount;
    }

    public static int validWordCount() {
        Snapshot s = snapshot;
        if (s == null) {
            loadNow();
            s = snapshot;
        }
        return s == null ? 0 : s.validCount;
    }

    static int loadedValidWordCount() {
        Snapshot s = snapshot;
        return s == null ? -1 : s.validCount;
    }

    public static long getLoadMs() {
        return loadMs;
    }

    public static boolean isValid(String word) {
        if (word == null || word.length() < 2 || hasIllegalMatraAfterDeadChar(word)) {
            return false;
        }
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.validCount == 0) {
            return false;
        }
        return containsWord(s, word);
    }

    /** Returns true if {@code word} is directly in the 150k lexicon OR a valid stem + compatible Bengali suffix. */
    public static boolean isKnownOrInflected(String word) {
        if (word == null || word.length() < 2 || hasIllegalMatraAfterDeadChar(word)) {
            return false;
        }
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.validCount == 0) {
            return false;
        }
        return containsWord(s, word) || hasValidStemAndSuffix(s, word);
    }

    /**
     * Repairs an out-of-vocabulary Bengali word using the lean spoken+core lexicon, phonetic-skeleton
     * snap (Level 1 + Level 2), and agglutinative suffix stripping. Never blocks voice commits.
     */
    public static String correctWord(String word) {
        if (word == null || word.length() < 2 || word.length() > MAX_CORRECT_WORD_LEN) {
            return word;
        }
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.validCount == 0) {
            return word;
        }
        String direct = correctNoSuffix(s, word, true);
        if (!direct.equals(word)) {
            return direct;
        }
        if (containsWord(s, word) || hasValidStemAndSuffix(s, word)) {
            return word;
        }
        // Agglutinative suffix stripping fallback (e.g. শবকিছুই -> সবকিছু + ই, সিক্ষকরা -> শিক্ষক + রা)
        for (String suf : SUFFIXES) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)) {
                String stem = word.substring(0, word.length() - suf.length());
                String outSuf = "তুকু".equals(suf) ? "টুকু" : suf;
                String fixedStem = correctNoSuffix(s, stem, false);
                boolean stemRepaired = !fixedStem.equals(stem);
                if (!stemRepaired && "তুকু".equals(suf) && containsWord(s, stem)) {
                    stemRepaired = true;
                }
                if (stemRepaired && isSuffixCompatible(fixedStem, outSuf)) {
                    return fixedStem + outSuf;
                }
            }
        }
        return word;
    }

    static boolean isSuffixCompatible(String stem, String suf) {
        if (stem.isEmpty()) {
            return false;
        }
        char last = stem.charAt(stem.length() - 1);
        if (last == '\u09cd' || last == '\u0981') {
            return false;
        }
        boolean vowelSignEnd = (last >= '\u09be' && last <= '\u09cc') || last == '\u09d7';
        boolean indepVowelEnd = (last >= '\u0985' && last <= '\u0994');
        if ("\u09c7\u09b0".equals(suf) || "\u09c7".equals(suf)) {
            return !vowelSignEnd && !indepVowelEnd && last != '\u09ce' && last != '\u0982' && last != '\u0983';
        }
        if ("\u09af\u09bc\u09c7\u09b0".equals(suf) || "\u09af\u09bc\u09c7".equals(suf)) {
            return last == '\u0982' || vowelSignEnd || indepVowelEnd;
        }
        if ("\u09af\u09bc".equals(suf) || "\u09b0".equals(suf)) {
            return vowelSignEnd || indepVowelEnd;
        }
        return true;
    }

    private static boolean hasValidStemAndSuffix(Snapshot s, String word) {
        for (String suf : PROTECT_SUFFIXES) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)) {
                String stem = word.substring(0, word.length() - suf.length());
                if (isSuffixCompatible(stem, suf)) {
                    if (containsWord(s, stem)) {
                        return true;
                    }
                    // Khanda-ta morphophonemic stem match: বিদ্যুতের -> বিদ্যুৎ + ের, ভবিষ্যতের -> ভবিষ্যৎ + ের
                    if (("\u09c7\u09b0".equals(suf) || "\u09c7".equals(suf))
                            && stem.charAt(stem.length() - 1) == '\u09a4') {
                        String khandaStem = stem.substring(0, stem.length() - 1) + '\u09ce';
                        if (containsWord(s, khandaStem)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static String correctNoSuffix(Snapshot s, String word, boolean allowStemGuard) {
        if (word.length() < 2) {
            return word;
        }
        // Normalize illegal jofola (\u09CD\u09DF / \u09CD\u09AF\u09BC -> \u09CD\u09AF, e.g. ব্য়াপার -> ব্যাপার)
        String clean = fixIllegalJofola(word);
        if (containsWord(s, clean)) {
            return clean;
        }
        // Repair extra া after jofola (ব্যাক্তি -> ব্যক্তি, ব্যাবহার -> ব্যবহার, ব্যাতিক্রম -> ব্যতিক্রম)
        String jofolaAakarFixed = repairExtraAakarAfterJofola(s, clean);
        if (jofolaAakarFixed != null) {
            return jofolaAakarFixed;
        }
        // Exact missing-hasanta geminate conjunct repair (চছ -> চ্ছ, চচ -> চ্চ, e.g. যাচছে -> যাচ্ছে, খাচছে -> খাচ্ছে, হচছে -> হচ্ছে)
        if (clean.contains("চছ")) {
            String cand = clean.replace("চছ", "চ্ছ");
            if (containsWord(s, cand)) {
                return cand;
            }
            clean = cand;
        } else if (clean.contains("চচ")) {
            String cand = clean.replace("চচ", "চ্চ");
            if (containsWord(s, cand)) {
                return cand;
            }
        }
        String nasalFixed = repairNasalConjunctInValid(s, clean);
        if (nasalFixed != null) {
            return nasalFixed;
        }
        String nggaForm = (clean.contains("\u09a8\u0997") || clean.contains("\u09a8\u09cd\u0997"))
                ? clean.replace("\u09a8\u09cd\u0997", "\u0999\u09cd\u0997").replace("\u09a8\u0997", "\u0999\u09cd\u0997")
                : null;
        // Colloquial Bengali verb endings (-তেসি -> -তেছি, -তেসে -> -তেছে, -তাসি -> -তাছি, etc.) on OOV verbs
        for (String[] pair : COLLOQUIAL_VERB_ENDINGS) {
            if (clean.length() > pair[0].length() + 1 && clean.endsWith(pair[0])) {
                String stem = clean.substring(0, clean.length() - pair[0].length());
                String cand = stem + pair[1];
                if (containsWord(s, cand)) {
                    return cand;
                }
                if (containsWord(s, stem + "তে") || containsWord(s, stem + "ে")) {
                    clean = cand;
                }
                break;
            }
        }
        // Short colloquial Bengali verb endings (-সি/-চি -> -ছি / -চ্ছি, -সে/-চে -> -ছে / -চ্ছে, etc.)
        for (String[] pair : SHORT_COLLOQUIAL_VERB_ENDINGS) {
            if (clean.length() > pair[0].length() + 1 && clean.endsWith(pair[0])) {
                String stem = clean.substring(0, clean.length() - pair[0].length());
                String cand = stem + pair[1];
                if (containsWord(s, cand)) {
                    return cand;
                }
                if (stem.length() >= 2) {
                    String gemCand = stem + "\u099a\u09cd" + pair[1];
                    if (containsWord(s, gemCand)) {
                        return gemCand;
                    }
                }
                String c2 = lookupSkeletonWord(s, 2, skeleton2(cand));
                if (c2 != null
                        && c2.endsWith(pair[1])
                        && Math.abs(c2.length() - cand.length()) <= 1
                        && editDistanceAtMost(skeleton1(cand), skeleton1(c2), 1)) {
                    return c2;
                }
            }
        }
        // Genitive (-েরতা* -> -েরটা*) and general OOV noun classifier (-তা* -> -টা*),
        // strictly guarded against abstract -তা nouns (stem+"তা" valid) and 2nd-person -তা verbs (stem+"তাম"/"তেন" valid).
        for (String[] pair : GENITIVE_TA_TO_TTA) {
            if (clean.length() > pair[0].length() + 1 && clean.endsWith(pair[0])) {
                String stem = clean.substring(0, clean.length() - pair[0].length());
                if (stem.length() >= 3 && stem.endsWith("\u09c7\u09b0") && containsWord(s, stem)) {
                    return stem + pair[1];
                }
                if (!containsWord(s, stem + "\u09a4\u09be")) {
                    boolean isBareTa = "\u09a4\u09be".equals(pair[0]);
                    if (isBareTa
                            && (containsWord(s, stem + "\u09a4\u09be\u09ae")
                                    || containsWord(s, stem + "\u09a4\u09c7\u09a8"))) {
                        return clean;
                    }
                    String target = stem + pair[1];
                    if (containsWord(s, target)
                            || (!isBareTa && containsWord(s, stem + "\u099f\u09be"))) {
                        return target;
                    }
                }
            }
        }
        // OOV word-final ৈ -> ই (Avro 'oi' diphthong artifact: সবৈ -> সবই, একৈ -> একই)
        if (clean.length() >= 3 && clean.charAt(clean.length() - 1) == '\u09c8') {
            String cand = clean.substring(0, clean.length() - 1) + '\u0987';
            if (containsWord(s, cand)) {
                return cand;
            }
        }
        // Trailing -ো: strip ONLY after ro-fola conjunct (চৈত্রো -> চৈত্র, মাত্রো -> মাত্র);
        // valid stems + -ো (বলো, বসো, দাবো, বলছিলো) are natural colloquial forms and stay untouched.
        if (clean.length() >= 3 && clean.charAt(clean.length() - 1) == '\u09cb') {
            String stripped = clean.substring(0, clean.length() - 1);
            if (clean.length() >= 4
                    && clean.charAt(clean.length() - 3) == '\u09cd'
                    && clean.charAt(clean.length() - 2) == '\u09b0') {
                if (containsWord(s, stripped)) {
                    return stripped;
                }
                String strippedL1 = lookupSkeletonWord(s, 1, skeleton1(stripped));
                if (strippedL1 != null) {
                    return strippedL1;
                }
                String strippedHom = repairSingleHomophoneInValid(s, stripped);
                if (strippedHom != null) {
                    return strippedHom;
                }
            } else if (containsWord(s, stripped)) {
                return clean;
            }
        }
        // Level 1: strict homophone skeleton (শ/স/ষ, ন/ণ, ি/ী, ু/ূ, য/জ, ড়/ঢ়/র, ৎ/ত, ং/ঙ, ঁ)
        String k1 = skeleton1(clean);
        int cand1Idx = lookupSkeletonIndex(s, 1, k1);
        String cand1 = cand1Idx >= 0 ? spokenWord(s, cand1Idx) : null;
        if (cand1Idx >= 0 && cand1Idx < 1500) {
            return cand1;
        }
        // Top-600 spoken voicing slips before rare homophones & stem guard
        // (e.g. আসকে -> আজকে, শেজ -> শেষ, আজবে -> আসবে, মানুজ -> মানুষ, পসন্দ -> পছন্দ, রিলিস -> রিলিজ)
        String topVoicing = repairSingleVoicingInSpoken(s, clean, 600);
        if (topVoicing != null) {
            return topVoicing;
        }
        if (cand1 != null) {
            return cand1;
        }
        // Full valid-set single-char homophone repair (covers formal & literary words absent
        // from top-29K spoken index, e.g. পৌশ -> পৌষ, শ্রাবন -> শ্রাবণ, আশ্বীন -> আশ্বিন)
        String fullHomophone = repairSingleHomophoneInValid(s, clean);
        if (fullHomophone != null) {
            return fullHomophone;
        }
        // Protect valid_stem + valid_suffix (e.g. পরতে, দইটা, কতটায়, ডেস্কটপে, শুকাতে, মিটিংয়ের, বিদ্যুতের) before L2/L3/L4
        if (allowStemGuard && hasValidStemAndSuffix(s, clean)) {
            return clean;
        }
        String spokenVoicing = repairSingleVoicingInSpoken(s, clean, 5000);
        if (spokenVoicing != null) {
            return spokenVoicing;
        }
        // Full valid-set single missing-hasanta conjunct repair + Level 2..4 phonetic skeletons
        if (clean.length() >= 3) {
            String conjunct = repairMissingHasantaInValid(s, clean);
            if (conjunct != null) {
                return conjunct;
            }
            String medialFixed = repairMedialIndependentVowelInValid(s, clean);
            if (medialFixed == null && nggaForm != null) {
                medialFixed = repairMedialIndependentVowelInValid(s, nggaForm);
            }
            if (medialFixed != null) {
                return medialFixed;
            }
            String aakarFixed = repairRomanizedAakarInValid(s, clean);
            if (aakarFixed == null && nggaForm != null) {
                aakarFixed = repairRomanizedAakarInValid(s, nggaForm);
            }
            if (aakarFixed != null) {
                return aakarFixed;
            }
            String aspFixed = repairSingleAspirationInValid(s, clean);
            if (aspFixed != null) {
                return aspFixed;
            }
            String jofolaNo = repairJofolaNoInValid(s, clean);
            if (jofolaNo != null) {
                return jofolaNo;
            }
            String baJofolaOmission = repairConjunctOmissionInValid(s, clean);
            if (baJofolaOmission != null) {
                return baJofolaOmission;
            }
            if (clean.length() == 4) {
                String okarFixed = repairMissingOkar4Char(s, clean);
                if (okarFixed != null) {
                    return okarFixed;
                }
            }
            // Level 2: aspiration + ব্য/বে jofola + geminate skeleton (top 22K spoken words)
            String k2 = skeleton2(clean);
            String cand2 = lookupSkeletonWord(s, 2, k2);
            if (cand2 != null
                    && Math.abs(cand2.length() - clean.length()) <= 2
                    && editDistanceAtMost(k1, skeleton1(cand2), 2)) {
                return cand2;
            }
            // Level 3: Romanized Banglish dental<->retroflex (ট/ঠ/ত/থ, ড/ঢ/দ/ধ), initial আ<->অ, ৈ/ৌ
            String k3 = skeleton3(clean);
            String cand3 = lookupSkeletonWord(s, 3, k3);
            if (cand3 != null
                    && Math.abs(cand3.length() - clean.length()) <= 2
                    && editDistanceAtMost(k1, skeleton1(cand3), 2)) {
                return cand3;
            }
            // Level 4: vowel-tolerant dental<->retroflex (clean.length() >= 5 prevents short-word corruption)
            if (clean.length() >= 5) {
                String k4 = skeleton4(clean);
                String cand4 = lookupSkeletonWord(s, 4, k4);
                if (cand4 != null
                        && Math.abs(cand4.length() - clean.length()) <= 2
                        && editDistanceAtMost(k3, skeleton3(cand4), 1)) {
                    return cand4;
                }
            }
        }
        return clean;
    }

    private static String repairSingleHomophoneInValid(Snapshot s, String word) {
        int n = word.length();
        char[] buf = word.toCharArray();
        for (int i = 0; i < n; i++) {
            char orig = buf[i];
            // Handle 2-char NFC nukta sequences: ড় (ড+়), ঢ় (ঢ+়) <-> র
            if (i + 1 < n && buf[i + 1] == '\u09bc' && (orig == '\u09a1' || orig == '\u09a2')) {
                String prefix = word.substring(0, i);
                String tail = word.substring(i + 2);
                String swapPartner = orig == '\u09a1' ? "\u09a2\u09bc" : "\u09a1\u09bc";
                for (String rep : new String[] { "\u09b0", swapPartner }) {
                    String cand = prefix + rep + tail;
                    if (containsWord(s, cand)) {
                        return cand;
                    }
                }
                i++;
                continue;
            }
            if (orig == '\u09b0') {
                String prefix = word.substring(0, i);
                String tail = word.substring(i + 1);
                for (String rep : new String[] { "\u09a1\u09bc", "\u09a2\u09bc" }) {
                    String cand = prefix + rep + tail;
                    if (containsWord(s, cand)) {
                        return cand;
                    }
                }
                continue;
            }
            char[] alts = homophoneAlternatives(orig);
            if (alts == null) {
                continue;
            }
            for (char alt : alts) {
                buf[i] = alt;
                String cand = new String(buf);
                if (!hasIllegalMatraAfterDeadChar(cand) && containsWord(s, cand)) {
                    return cand;
                }
            }
            buf[i] = orig;
        }
        return null;
    }

    private static String repairSingleVoicingInSpoken(Snapshot s, String word, int maxRank) {
        int n = word.length();
        if (n < 3 || s.topSpokenTable == null || s.topSpokenTable.length == 0
                || GboardRamblerLoanSpell.isKnownLoanOutput(word)) {
            return null;
        }
        char[] buf = word.toCharArray();
        String best = null;
        int bestRank = maxRank;
        for (int i = 0; i < n; i++) {
            char orig = buf[i];
            char[] alts = voicingAlternatives(orig);
            if (alts == null) {
                continue;
            }
            for (char alt : alts) {
                buf[i] = alt;
                String cand = new String(buf);
                int rank = lookupTopSpokenRank(s, cand);
                if (rank >= 0 && rank < bestRank) {
                    bestRank = rank;
                    best = cand;
                }
            }
            buf[i] = orig;
        }
        return best;
    }

    private static char[] voicingAlternatives(char c) {
        switch (c) {
            case '\u099c': return new char[] { '\u09b8', '\u09b6', '\u09b7', '\u099b' }; // জ -> স, শ, ষ, ছ
            case '\u09b8': return new char[] { '\u099c', '\u099b' };                   // স -> জ, ছ
            case '\u09b6': return new char[] { '\u099c', '\u099b' };                   // শ -> জ, ছ
            case '\u09b7': return new char[] { '\u099c' };                             // ষ -> জ
            case '\u099b': return new char[] { '\u09b8', '\u099c' };                   // ছ -> স, জ
            default: return null;
        }
    }

    private static char[] homophoneAlternatives(char c) {
        switch (c) {
            case '\u09b6': return new char[] {'\u09b8', '\u09b7'}; // শ -> স, ষ
            case '\u09b8': return new char[] {'\u09b6', '\u09b7'}; // স -> শ, ষ
            case '\u09b7': return new char[] {'\u09b6', '\u09b8'}; // ষ -> শ, স
            case '\u09a8': return new char[] {'\u09a3'};           // ন -> ণ
            case '\u09a3': return new char[] {'\u09a8'};           // ণ -> ন
            case '\u09bf': return new char[] {'\u09c0'};           // ি -> ী
            case '\u09c0': return new char[] {'\u09bf'};           // ী -> ি
            case '\u09c1': return new char[] {'\u09c2'};           // ু -> ূ
            case '\u09c2': return new char[] {'\u09c1'};           // ূ -> ু
            case '\u099c': return new char[] {'\u09af'};           // জ -> য
            case '\u09af': return new char[] {'\u099c'};           // য -> জ
            case '\u09a4': return new char[] {'\u09ce'};           // ত -> ৎ
            case '\u09ce': return new char[] {'\u09a4'};           // ৎ -> ত
            default: return null;
        }
    }

    private static String repairMissingHasantaInValid(Snapshot s, String word) {
        int n = word.length();
        for (int i = 0; i + 1 < n; i++) {
            char c1 = word.charAt(i);
            char c2 = word.charAt(i + 1);
            if (isBengaliConsonant(c1) && isBengaliConsonant(c2)) {
                String cand = word.substring(0, i + 1) + '\u09cd' + word.substring(i + 1);
                if (containsWord(s, cand)) {
                    return cand;
                }
            }
        }
        return null;
    }

    private static String repairNasalConjunctInValid(Snapshot s, String word) {
        for (String[] pair : NASAL_CONJUNCT_PAIRS) {
            if (word.contains(pair[0])) {
                String cand = word.replace(pair[0], pair[1]);
                if (containsWord(s, cand)) {
                    return cand;
                }
            }
        }
        return null;
    }

    private static String repairMedialIndependentVowelInValid(Snapshot s, String word) {
        int n = word.length();
        for (int i = 1; i < n; i++) {
            if (!isBengaliConsonant(word.charAt(i - 1))) {
                continue;
            }
            char c = word.charAt(i);
            String sign = medialVowelToSign(c);
            if (sign == null) {
                continue;
            }
            String signed = word.substring(0, i) + sign + word.substring(i + 1);
            if (containsWord(s, signed)) {
                return signed;
            }
            if (n >= 5 && (c == '\u0986' || c == '\u0985')) {
                String unique = null;
                int hits = 0;
                for (char ch : BENGALI_CONSONANTS) {
                    String cand = word.substring(0, i) + ch + word.substring(i + 1);
                    if (containsWord(s, cand)) {
                        unique = cand;
                        hits++;
                        if (hits > 1) {
                            break;
                        }
                    }
                }
                if (hits == 1) {
                    return unique;
                }
            }
        }
        return null;
    }

    private static String medialVowelToSign(char c) {
        switch (c) {
            case '\u0985': return "";       // অ
            case '\u0986': return "\u09be"; // আ -> া
            default: return null;
        }
    }

    /** Repairs a single missing/extra consonant aspiration when valid in the 144K lexicon uniquely (e.g. লিখচিলাম -> লিখছিলাম). */
    private static String repairSingleAspirationInValid(Snapshot s, String word) {
        int n = word.length();
        if (n < 4) {
            return null;
        }
        char[] buf = word.toCharArray();
        String unique = null;
        int hits = 0;
        for (int i = 0; i < n; i++) {
            char orig = buf[i];
            char alt = aspirationPartner(orig);
            if (alt == 0) {
                continue;
            }
            buf[i] = alt;
            String cand = new String(buf);
            if (containsWord(s, cand)) {
                unique = cand;
                hits++;
                if (hits > 1) {
                    return null;
                }
            }
            buf[i] = orig;
        }
        return hits == 1 ? unique : null;
    }

    private static char aspirationPartner(char c) {
        switch (c) {
            case '\u0995': return '\u0996'; // ক -> খ
            case '\u0996': return '\u0995'; // খ -> ক
            case '\u0997': return '\u0998'; // গ -> ঘ
            case '\u0998': return '\u0997'; // ঘ -> গ
            case '\u099a': return '\u099b'; // চ -> ছ
            case '\u099b': return '\u099a'; // ছ -> চ
            case '\u099c': return '\u099d'; // জ -> ঝ
            case '\u099d': return '\u099c'; // ঝ -> জ
            case '\u099f': return '\u09a0'; // ট -> ঠ
            case '\u09a0': return '\u099f'; // ঠ -> ট
            case '\u09a1': return '\u09a2'; // ড -> ঢ
            case '\u09a2': return '\u09a1'; // ঢ -> ড
            case '\u09a4': return '\u09a5'; // ত -> থ
            case '\u09a5': return '\u09a4'; // থ -> ত
            case '\u09a6': return '\u09a7'; // দ -> ধ
            case '\u09a7': return '\u09a6'; // ধ -> দ
            case '\u09aa': return '\u09ab'; // প -> ফ
            case '\u09ab': return '\u09aa'; // ফ -> প
            case '\u09ac': return '\u09ad'; // ব -> ভ
            case '\u09ad': return '\u09ac'; // ভ -> ব
            default: return 0;
        }
    }

    /** Repairs OOV -নো words ending in phonetic -ন্য (e.g. যনো -> জন্য). */
    private static String repairJofolaNoInValid(Snapshot s, String word) {
        if (word.length() < 3 || !word.endsWith("\u09a8\u09cb")) {
            return null;
        }
        String cand = word.substring(0, word.length() - 2) + "\u09a8\u09cd\u09af";
        if (containsWord(s, cand)) {
            return cand;
        }
        return repairSingleHomophoneInValid(s, cand);
    }

    /** Repairs OOV 4-char words missing first-syllable ো against top-29K spoken words (e.g. লকযন -> লোকজন). */
    private static String repairMissingOkar4Char(Snapshot s, String word) {
        if (word.length() != 4 || !isBengaliConsonant(word.charAt(0))
                || !isBengaliConsonant(word.charAt(1)) || word.charAt(1) == '\u09bc') {
            return null;
        }
        String cand = word.substring(0, 1) + '\u09cb' + word.substring(1);
        String hit = lookupSkeletonWord(s, 1, skeleton1(cand));
        if (hit != null && hit.length() == cand.length()) {
            return hit;
        }
        return null;
    }

    /** Strips spurious া after ্য on OOV words when valid/L1 exists (ব্যাক্তি -> ব্যক্তি, ব্যাবহার -> ব্যবহার). */
    private static String repairExtraAakarAfterJofola(Snapshot s, String word) {
        if (!word.contains("\u09cd\u09af\u09be")) {
            return null;
        }
        String allStripped = word.replace("\u09cd\u09af\u09be", "\u09cd\u09af");
        String hitAll = matchValidOrSameLenL1(s, allStripped);
        if (hitAll != null) {
            return hitAll;
        }
        int from = 0;
        while (true) {
            int idx = word.indexOf("\u09cd\u09af\u09be", from);
            if (idx < 0) {
                break;
            }
            String cand = word.substring(0, idx + 2) + word.substring(idx + 3);
            String hit = matchValidOrSameLenL1(s, cand);
            if (hit != null) {
                return hit;
            }
            from = idx + 3;
        }
        return null;
    }

    /** Repairs missing ব-ফলা / য-ফলা conjuncts on OOV words (গুরুত্তপুর্ন -> গুরুত্বপূর্ণ, দায়িত্ত -> দায়িত্ব, ধন্নবাদ -> ধন্যবাদ, সপ্ন -> স্বপ্ন). */
    private static String repairConjunctOmissionInValid(Snapshot s, String word) {
        if (word.contains("\u09a4\u09cd\u09a4")) {
            String cand = word.replace("\u09a4\u09cd\u09a4", "\u09a4\u09cd\u09ac");
            if (containsWord(s, cand)) {
                return cand;
            }
            String hit = lookupSkeletonWord(s, 1, skeleton1(cand));
            if (hit != null && Math.abs(hit.length() - cand.length()) <= 1
                    && editDistanceAtMost(skeleton1(cand), skeleton1(hit), 1)) {
                return hit;
            }
        }
        if (word.contains("\u09a8\u09cd\u09a8")) {
            String cand = word.replace("\u09a8\u09cd\u09a8", "\u09a8\u09cd\u09af");
            String hit = matchValidOrSameLenL1(s, cand);
            if (hit != null) {
                return hit;
            }
        }
        char c0 = word.charAt(0);
        if (word.length() >= 4 && (c0 == '\u09b8' || c0 == '\u09a6' || c0 == '\u09a4' || c0 == '\u09a8')) {
            char c1 = word.charAt(1);
            if (c1 != '\u09cd' && c1 != '\u09bc') {
                String cand = word.substring(0, 1) + "\u09cd\u09ac" + word.substring(1);
                String hit = matchValidOrSameLenL1(s, cand);
                if (hit != null) {
                    return hit;
                }
            }
        }
        return null;
    }

    private static String matchValidOrSameLenL1(Snapshot s, String cand) {
        if (containsWord(s, cand)) {
            return cand;
        }
        if (cand.length() >= 3) {
            String hit = lookupSkeletonWord(s, 1, skeleton1(cand));
            if (hit != null && hit.length() == cand.length()) {
                return hit;
            }
        }
        return null;
    }

    private static String repairRomanizedAakarInValid(Snapshot s, String word) {
        int n = word.length();
        if (n < 7
                || word.contains("\u09cd\u09af\u09be")
                || word.contains("\u09cd\u099f")
                || word.contains("\u09cd\u09a1")) {
            return null;
        }
        int[] idxs = new int[4];
        int count = 0;
        for (int i = 0; i < n - 1; i++) {
            if (word.charAt(i) != '\u09be') {
                continue;
            }
            if (i >= 2 && word.charAt(i - 2) == '\u09cd' && word.charAt(i - 1) == '\u09af') {
                continue;
            }
            char nxt = word.charAt(i + 1);
            if (nxt == '\u0987' || nxt == '\u0989' || nxt == '\u0993'
                    || nxt == '\u09df' || nxt == '\u09af') {
                continue;
            }
            if (nxt == '\u09b0' && i + 2 < n && word.charAt(i + 2) == '\u09cd') {
                continue;
            }
            if (count == 4) {
                count = 5;
                break;
            }
            idxs[count++] = i;
        }
        if (count >= 1 && count <= 4) {
            String uniqueDrop = null;
            int dropHits = 0;
            int totalMasks = 1 << count;
            for (int mask = 1; mask < totalMasks; mask++) {
                StringBuilder sb = new StringBuilder(n);
                for (int j = 0; j < n; j++) {
                    boolean skip = false;
                    for (int b = 0; b < count; b++) {
                        if ((mask & (1 << b)) != 0 && idxs[b] == j) {
                            skip = true;
                            break;
                        }
                    }
                    if (!skip) {
                        sb.append(word.charAt(j));
                    }
                }
                String cand = sb.toString();
                if (containsWord(s, cand)) {
                    uniqueDrop = cand;
                    dropHits++;
                    if (dropHits > 1) {
                        break;
                    }
                }
            }
            if (dropHits == 1) {
                return uniqueDrop;
            }
        }
        return null;
    }

    private static boolean isBengaliConsonant(char c) {
        return (c >= '\u0995' && c <= '\u09b9') || (c >= '\u09dc' && c <= '\u09df') || c == '\u09bc';
    }

    static String fixIllegalJofola(String text) {
        if (text == null || text.indexOf('\u09cd') < 0) {
            return text;
        }
        String out = text;
        if (out.indexOf("\u09cd\u09df") >= 0) {
            out = out.replace("\u09cd\u09df", "\u09cd\u09af");
        }
        if (out.indexOf("\u09cd\u09af\u09bc") >= 0) {
            out = out.replace("\u09cd\u09af\u09bc", "\u09cd\u09af");
        }
        return out;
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
        synchronized (GboardRamblerBanglaLexicon.class) {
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
                // 1. Load frequency-ranked spoken authoritative Bengali words into a single flat
                //    UTF-8 blob + int[] offsets, indexed by 16-bit-tagged open-addressing int[]
                //    tables (zero HashMap$Node, zero retained String objects, zero boxed Integers).
                byte[] spokenBlob = new byte[640_000];
                int spokenBlobPos = 0;
                int[] spokenOffsets = new int[34_000];
                int spokenIdx = 0;

                int[] l1Table = new int[65536];
                int[] l2Table = new int[32768];
                int[] l3Table = new int[32768];
                int[] l4Table = new int[16384];
                int l1Count = 0;
                int l2Count = 0;
                int l3Count = 0;
                int l4Count = 0;
                int[] topSpokenTable = new int[16384];
                Arrays.fill(topSpokenTable, -1);

                byte[] spokenGz = decodeBase64Chunks(GboardRamblerBanglaLexiconData.spokenGzipBase64Chunks());
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(new GZIPInputStream(new ByteArrayInputStream(spokenGz), 32768), StandardCharsets.UTF_8), 32768)) {
                    String w;
                    while ((w = br.readLine()) != null) {
                        if (w.length() < 2) {
                            continue;
                        }
                        if (spokenIdx + 1 >= spokenOffsets.length) {
                            spokenOffsets = Arrays.copyOf(spokenOffsets, spokenOffsets.length * 2);
                        }
                        int needed = w.length() * 3 + 4;
                        if (spokenBlobPos + needed > spokenBlob.length) {
                            spokenBlob = Arrays.copyOf(spokenBlob, Math.max(spokenBlob.length * 2, spokenBlobPos + needed + 4096));
                        }
                        spokenOffsets[spokenIdx] = spokenBlobPos;
                        spokenBlobPos = appendUtf8(spokenBlob, spokenBlobPos, w);
                        spokenOffsets[spokenIdx + 1] = spokenBlobPos;

                        if (spokenIdx < TOP_SPOKEN_LIMIT) {
                            insertTopSpoken(topSpokenTable, spokenBlob, spokenOffsets, spokenIdx);
                        }
                        if (spokenIdx < MAX_INDEXED_SPOKEN) {
                            if ((l1Count + 1) * 2 > l1Table.length) {
                                l1Table = rehashSkeletonTable(l1Table, spokenBlob, spokenOffsets, 1);
                            }
                            if (insertSkeleton(l1Table, spokenBlob, spokenOffsets, 1, skeleton1(w), spokenIdx)) {
                                l1Count++;
                            }
                            if (spokenIdx < 22000) {
                                if ((l2Count + 1) * 2 > l2Table.length) {
                                    l2Table = rehashSkeletonTable(l2Table, spokenBlob, spokenOffsets, 2);
                                }
                                if (insertSkeleton(l2Table, spokenBlob, spokenOffsets, 2, skeleton2(w), spokenIdx)) {
                                    l2Count++;
                                }
                            }
                            if (spokenIdx < 25000) {
                                if ((l3Count + 1) * 2 > l3Table.length) {
                                    l3Table = rehashSkeletonTable(l3Table, spokenBlob, spokenOffsets, 3);
                                }
                                if (insertSkeleton(l3Table, spokenBlob, spokenOffsets, 3, skeleton3(w), spokenIdx)) {
                                    l3Count++;
                                }
                            }
                            if (spokenIdx < 10000) {
                                if ((l4Count + 1) * 2 > l4Table.length) {
                                    l4Table = rehashSkeletonTable(l4Table, spokenBlob, spokenOffsets, 4);
                                }
                                if (insertSkeleton(l4Table, spokenBlob, spokenOffsets, 4, skeleton4(w), spokenIdx)) {
                                    l4Count++;
                                }
                            }
                        }
                        spokenIdx++;
                    }
                }
                spokenOffsets[spokenIdx] = spokenBlobPos;
                if (spokenBlobPos != spokenBlob.length) {
                    spokenBlob = Arrays.copyOf(spokenBlob, spokenBlobPos);
                }
                if (spokenIdx + 1 != spokenOffsets.length) {
                    spokenOffsets = Arrays.copyOf(spokenOffsets, spokenIdx + 1);
                }

                // 2. Decode every sorted authoritative Bengali word (roots plus generated inflections)
                //    directly from UTF-8 delta bytes into flat validBlob + int[] validOffsets
                //    (zero transient String allocations and zero 4.4 MB temp array copy).
                byte[] validGz = decodeBase64Chunks(GboardRamblerBanglaLexiconData.validDeltaGzipBase64Chunks());
                int estValidBytes = Math.max(65536, GboardRamblerBanglaLexiconData.VALID_COUNT * 23 + 32768);
                byte[] blob = new byte[estValidBytes];
                int blobPos = 0;
                int maxCount = GboardRamblerBanglaLexiconData.VALID_COUNT + 64;
                int[] offsets = new int[maxCount + 1];
                int count = 0;

                byte[] prevUtf8 = new byte[256];
                int[] charToByte = new int[129];
                int prevCharLen = 0;
                byte[] lineBuf = new byte[256];
                int lineLen = 0;
                byte[] ioBuf = new byte[16384];

                try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(validGz), 16384)) {
                    int n;
                    while ((n = gis.read(ioBuf)) >= 0) {
                        for (int i = 0; i < n; i++) {
                            byte b = ioBuf[i];
                            if (b == '\n') {
                                int effLen = (lineLen > 0 && lineBuf[lineLen - 1] == '\r') ? (lineLen - 1) : lineLen;
                                if (effLen > 0) {
                                    int lcp = (lineBuf[0] & 0xFF) - 33;
                                    if (lcp < 0 || lcp > prevCharLen) {
                                        lcp = 0;
                                    }
                                    int bpos = charToByte[lcp];
                                    int clen = lcp;
                                    int sufBytes = effLen - 1;
                                    if (bpos + sufBytes > prevUtf8.length) {
                                        prevUtf8 = Arrays.copyOf(prevUtf8, Math.max(prevUtf8.length * 2, bpos + sufBytes + 64));
                                    }
                                    if (clen + sufBytes + 2 >= charToByte.length) {
                                        charToByte = Arrays.copyOf(charToByte, Math.max(charToByte.length * 2, clen + sufBytes + 16));
                                    }
                                    for (int j = 1; j < effLen; j++) {
                                        byte lb = lineBuf[j];
                                        if ((lb & 0xC0) != 0x80) {
                                            charToByte[clen] = bpos;
                                            clen += ((lb & 0xF8) == 0xF0) ? 2 : 1;
                                        }
                                        prevUtf8[bpos++] = lb;
                                    }
                                    charToByte[clen] = bpos;
                                    prevCharLen = clen;

                                    if (count >= maxCount) {
                                        offsets = Arrays.copyOf(offsets, offsets.length * 2);
                                        maxCount = offsets.length - 1;
                                    }
                                    if (blobPos + bpos > blob.length) {
                                        blob = Arrays.copyOf(blob, Math.max(blob.length * 2, blobPos + bpos + 4096));
                                    }
                                    offsets[count] = blobPos;
                                    System.arraycopy(prevUtf8, 0, blob, blobPos, bpos);
                                    blobPos += bpos;
                                    count++;
                                }
                                lineLen = 0;
                            } else {
                                if (lineLen == lineBuf.length) {
                                    lineBuf = Arrays.copyOf(lineBuf, lineBuf.length * 2);
                                }
                                lineBuf[lineLen++] = b;
                            }
                        }
                    }
                }
                if (lineLen > 0) {
                    int effLen = lineBuf[lineLen - 1] == '\r' ? (lineLen - 1) : lineLen;
                    if (effLen > 0) {
                        int lcp = (lineBuf[0] & 0xFF) - 33;
                        if (lcp < 0 || lcp > prevCharLen) {
                            lcp = 0;
                        }
                        int bpos = charToByte[lcp];
                        int clen = lcp;
                        int sufBytes = effLen - 1;
                        if (bpos + sufBytes > prevUtf8.length) {
                            prevUtf8 = Arrays.copyOf(prevUtf8, bpos + sufBytes + 64);
                        }
                        if (clen + sufBytes + 2 >= charToByte.length) {
                            charToByte = Arrays.copyOf(charToByte, clen + sufBytes + 16);
                        }
                        for (int j = 1; j < effLen; j++) {
                            byte lb = lineBuf[j];
                            if ((lb & 0xC0) != 0x80) {
                                charToByte[clen] = bpos;
                                clen += ((lb & 0xF8) == 0xF0) ? 2 : 1;
                            }
                            prevUtf8[bpos++] = lb;
                        }
                        charToByte[clen] = bpos;
                        if (count >= maxCount) {
                            offsets = Arrays.copyOf(offsets, offsets.length + 2);
                        }
                        if (blobPos + bpos > blob.length) {
                            blob = Arrays.copyOf(blob, blobPos + bpos);
                        }
                        offsets[count] = blobPos;
                        System.arraycopy(prevUtf8, 0, blob, blobPos, bpos);
                        blobPos += bpos;
                        count++;
                    }
                }
                offsets[count] = blobPos;
                if (blob.length - blobPos > 65536) {
                    blob = Arrays.copyOf(blob, blobPos);
                }
                if (offsets.length - (count + 1) > 256) {
                    offsets = Arrays.copyOf(offsets, count + 1);
                }

                snapshot = new Snapshot(
                        blob, offsets, count,
                        spokenBlob, spokenOffsets, spokenIdx,
                        l1Table, l2Table, l3Table, l4Table, topSpokenTable);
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

    private static String spokenWord(Snapshot s, int idx) {
        int start = s.spokenOffsets[idx];
        return new String(s.spokenBlob, start, s.spokenOffsets[idx + 1] - start, StandardCharsets.UTF_8);
    }

    private static int[] tableForLevel(Snapshot s, int level) {
        switch (level) {
            case 1: return s.l1Table;
            case 2: return s.l2Table;
            case 3: return s.l3Table;
            case 4: return s.l4Table;
            default: return null;
        }
    }

    private static String skeletonForLevel(int level, String w) {
        switch (level) {
            case 1: return skeleton1(w);
            case 2: return skeleton2(w);
            case 3: return skeleton3(w);
            case 4: return skeleton4(w);
            default: return w;
        }
    }

    private static String lookupSkeletonWord(Snapshot s, int level, String key) {
        int idx = lookupSkeletonIndex(s, level, key);
        return idx >= 0 ? spokenWord(s, idx) : null;
    }

    private static int lookupSkeletonIndex(Snapshot s, int level, String key) {
        int[] table = tableForLevel(s, level);
        if (table == null || table.length == 0 || key == null || key.isEmpty()) {
            return -1;
        }
        int hash = fnv1a32Utf8(key);
        int tag = hash & 0xFFFF0000;
        int mask = table.length - 1;
        int slot = hash & mask;
        while (true) {
            int entry = table[slot];
            if (entry == 0) {
                return -1;
            }
            if ((entry & 0xFFFF0000) == tag) {
                int idx = (entry & 0xFFFF) - 1;
                String cand = spokenWord(s, idx);
                if (key.equals(skeletonForLevel(level, cand))) {
                    return idx;
                }
            }
            slot = (slot + 1) & mask;
        }
    }

    private static boolean insertSkeleton(
            int[] table, byte[] spokenBlob, int[] spokenOffsets, int level, String key, int spokenIdx) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        int hash = fnv1a32Utf8(key);
        int tag = hash & 0xFFFF0000;
        int mask = table.length - 1;
        int slot = hash & mask;
        while (true) {
            int entry = table[slot];
            if (entry == 0) {
                table[slot] = tag | (spokenIdx + 1);
                return true;
            }
            if ((entry & 0xFFFF0000) == tag) {
                int existingIdx = (entry & 0xFFFF) - 1;
                int start = spokenOffsets[existingIdx];
                String existingWord = new String(
                        spokenBlob, start, spokenOffsets[existingIdx + 1] - start, StandardCharsets.UTF_8);
                if (key.equals(skeletonForLevel(level, existingWord))) {
                    return false;
                }
            }
            slot = (slot + 1) & mask;
        }
    }

    private static int[] rehashSkeletonTable(
            int[] oldTable, byte[] spokenBlob, int[] spokenOffsets, int level) {
        int newCap = oldTable.length << 1;
        int[] next = new int[newCap];
        int mask = newCap - 1;
        for (int i = 0; i < oldTable.length; i++) {
            int entry = oldTable[i];
            if (entry == 0) {
                continue;
            }
            int idx = (entry & 0xFFFF) - 1;
            int start = spokenOffsets[idx];
            String w = new String(spokenBlob, start, spokenOffsets[idx + 1] - start, StandardCharsets.UTF_8);
            int hash = fnv1a32Utf8(skeletonForLevel(level, w));
            int slot = hash & mask;
            while (next[slot] != 0) {
                slot = (slot + 1) & mask;
            }
            next[slot] = entry;
        }
        return next;
    }

    private static void insertTopSpoken(int[] table, byte[] spokenBlob, int[] spokenOffsets, int spokenIdx) {
        int start = spokenOffsets[spokenIdx];
        int len = spokenOffsets[spokenIdx + 1] - start;
        int mask = table.length - 1;
        int slot = GboardRamblerLoanRepair.fnv1a32Bytes(spokenBlob, start, len) & mask;
        while (true) {
            int existing = table[slot];
            if (existing < 0) {
                table[slot] = spokenIdx;
                return;
            }
            int eStart = spokenOffsets[existing];
            int eLen = spokenOffsets[existing + 1] - eStart;
            if (eLen == len && GboardRamblerLoanRepair.bytesEqual(spokenBlob, eStart, spokenBlob, start, len)) {
                return; // keep earliest (highest-frequency) rank
            }
            slot = (slot + 1) & mask;
        }
    }

    private static int lookupTopSpokenRank(Snapshot s, String word) {
        int[] table = s.topSpokenTable;
        if (table == null || table.length == 0 || word == null || word.isEmpty()) {
            return -1;
        }
        int maxBytes = word.length() * 3 + 4;
        byte[] buf = UTF8_SCRATCH.get();
        if (buf.length < maxBytes) {
            buf = new byte[maxBytes];
        }
        int len = appendUtf8(buf, 0, word);
        int mask = table.length - 1;
        int slot = GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, len) & mask;
        byte[] blob = s.spokenBlob;
        int[] offs = s.spokenOffsets;
        while (true) {
            int idx = table[slot];
            if (idx < 0) {
                return -1;
            }
            int start = offs[idx];
            int eLen = offs[idx + 1] - start;
            if (eLen == len && GboardRamblerLoanRepair.bytesEqual(blob, start, buf, 0, len)) {
                return idx;
            }
            slot = (slot + 1) & mask;
        }
    }

    private static int fnv1a32Utf8(String s) {
        int h = 0x811c9dc5;
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                h ^= c;
                h *= 0x01000193;
            } else if (c < 0x800) {
                h ^= (0xC0 | (c >>> 6));
                h *= 0x01000193;
                h ^= (0x80 | (c & 0x3F));
                h *= 0x01000193;
            } else if (c >= '\uD800' && c <= '\uDBFF' && i + 1 < n) {
                char lo = s.charAt(i + 1);
                if (lo >= '\uDC00' && lo <= '\uDFFF') {
                    int cp = Character.toCodePoint(c, lo);
                    i++;
                    h ^= (0xF0 | (cp >>> 18));
                    h *= 0x01000193;
                    h ^= (0x80 | ((cp >>> 12) & 0x3F));
                    h *= 0x01000193;
                    h ^= (0x80 | ((cp >>> 6) & 0x3F));
                    h *= 0x01000193;
                    h ^= (0x80 | (cp & 0x3F));
                    h *= 0x01000193;
                } else {
                    h ^= 0xEF; h *= 0x01000193;
                    h ^= 0xBF; h *= 0x01000193;
                    h ^= 0xBD; h *= 0x01000193;
                }
            } else if (c >= '\uDC00' && c <= '\uDFFF') {
                h ^= 0xEF; h *= 0x01000193;
                h ^= 0xBF; h *= 0x01000193;
                h ^= 0xBD; h *= 0x01000193;
            } else {
                h ^= (0xE0 | (c >>> 12));
                h *= 0x01000193;
                h ^= (0x80 | ((c >>> 6) & 0x3F));
                h *= 0x01000193;
                h ^= (0x80 | (c & 0x3F));
                h *= 0x01000193;
            }
        }
        return h;
    }

    /** Rejects malformed entries where a dependent vowel matra follows khanda-ta (ৎ) or anusvara (ং). */
    private static boolean hasIllegalMatraAfterDeadChar(String w) {
        for (int i = 1; i < w.length(); i++) {
            char c = w.charAt(i);
            if ((c >= '\u09be' && c <= '\u09cc') || c == '\u09d7') {
                char prev = w.charAt(i - 1);
                if (prev == '\u09ce' || prev == '\u0982' || prev == '\u0983') {
                    return true;
                }
            }
        }
        return false;
    }

    /** Lower penalty prefers modern everyday letters (ন, স, ি, ু) over archaic/Sanskritized ones (ণ, ষ, ী, ূ) on ties. */
    private static int modernOrthoPenalty(String w) {
        int pen = 0;
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (c == '\u09a3' || c == '\u09b7' || c == '\u0988' || c == '\u098a') {
                pen += 3;
            } else if (c == '\u09c0' || c == '\u09c2' || c == '\u09ce' || c == '\u0999') {
                pen += 1;
            }
        }
        return pen;
    }

    /** Zero-allocation UTF-8 binary search using reusable thread-local byte scratch buffer. */
    private static boolean containsWord(Snapshot s, String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }
        int maxBytes = word.length() * 3;
        byte[] buf = UTF8_SCRATCH.get();
        if (buf.length < maxBytes) {
            buf = new byte[maxBytes];
        }
        int keyLen = appendUtf8(buf, 0, word);
        return containsUtf8(s, buf, keyLen);
    }

    /** Binary search on UTF-8 sorted byte blob (UTF-8 preserves BMP Unicode code-point order). */
    private static boolean containsUtf8(Snapshot s, byte[] key, int keyLen) {
        int lo = 0;
        int hi = s.validCount - 1;
        byte[] blob = s.validBlob;
        int[] offsets = s.validOffsets;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int start = offsets[mid];
            int len = offsets[mid + 1] - start;
            int cmp = compareUnsigned(blob, start, len, key, keyLen);
            if (cmp < 0) {
                lo = mid + 1;
            } else if (cmp > 0) {
                hi = mid - 1;
            } else {
                return true;
            }
        }
        return false;
    }

    /** Returns true iff any word in the 150K lexicon starts with {@code prefix}. */
    static boolean hasPrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return false;
        }
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.validCount == 0) {
            return false;
        }
        int maxBytes = prefix.length() * 3;
        byte[] key = UTF8_SCRATCH.get();
        if (key.length < maxBytes) {
            key = new byte[maxBytes];
        }
        int keyLen = appendUtf8(key, 0, prefix);
        int lo = 0;
        int hi = s.validCount - 1;
        byte[] blob = s.validBlob;
        int[] offsets = s.validOffsets;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int start = offsets[mid];
            int len = offsets[mid + 1] - start;
            int cmp = comparePrefixUnsigned(blob, start, len, key, keyLen);
            if (cmp < 0) {
                lo = mid + 1;
            } else if (cmp > 0) {
                hi = mid - 1;
            } else {
                return true;
            }
        }
        return false;
    }

    private static int comparePrefixUnsigned(byte[] a, int aOff, int aLen, byte[] p, int pLen) {
        int min = Math.min(aLen, pLen);
        for (int i = 0; i < min; i++) {
            int va = a[aOff + i] & 0xFF;
            int vb = p[i] & 0xFF;
            if (va != vb) {
                return va - vb;
            }
        }
        return aLen >= pLen ? 0 : -1;
    }

    private static int compareUnsigned(byte[] a, int aOff, int aLen, byte[] b, int bLen) {
        int min = Math.min(aLen, bLen);
        for (int i = 0; i < min; i++) {
            int va = a[aOff + i] & 0xFF;
            int vb = b[i] & 0xFF;
            if (va != vb) {
                return va - vb;
            }
        }
        return aLen - bLen;
    }

    /**
     * Level-1 Strict Homophone Skeleton: collapses Bengali characters that sound identical in
     * modern spoken Bangla (শ/স/ষ, ন/ণ, ি/ী, ু/ূ, য/জ, ড়/ঢ়/র, ৎ/ত, ং/ঙ, ঁ).
     */
    static String skeleton1(String w) {
        int n = w.length();
        boolean needsMap = false;
        for (int i = 0; i < n; i++) {
            char c = w.charAt(i);
            if (c == '\u09bc' || c == '\u09b6' || c == '\u09b7' || c == '\u09a3' || c == '\u09c0' || c == '\u0988'
                    || c == '\u09c2' || c == '\u098a' || c == '\u09af' || c == '\u09dc' || c == '\u09dd'
                    || c == '\u09ce' || c == '\u0999' || c == '\u0981') {
                needsMap = true;
                break;
            }
        }
        if (!needsMap) {
            return w;
        }
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = w.charAt(i);
            // Handle decomposed nukta sequences (ড+়, ঢ+় -> র; য+় -> য়)
            if (i + 1 < n && w.charAt(i + 1) == '\u09bc') {
                if (c == '\u09a1' || c == '\u09a2') {
                    sb.append('\u09b0'); // র
                    i++;
                    continue;
                }
                if (c == '\u09af') {
                    sb.append('\u09df'); // য়
                    i++;
                    continue;
                }
            }
            switch (c) {
                case '\u09b6': // শ
                case '\u09b7': // ষ
                    sb.append('\u09b8'); // স
                    break;
                case '\u09a3': // ণ
                    sb.append('\u09a8'); // ন
                    break;
                case '\u09c0': // ী
                    sb.append('\u09bf'); // ি
                    break;
                case '\u0988': // ঈ
                    sb.append('\u0987'); // ই
                    break;
                case '\u09c2': // ূ
                    sb.append('\u09c1'); // ু
                    break;
                case '\u098a': // ঊ
                    sb.append('\u0989'); // উ
                    break;
                case '\u09af': // য
                    sb.append('\u099c'); // জ
                    break;
                case '\u09dc': // ড়
                case '\u09dd': // ঢ়
                    sb.append('\u09b0'); // র
                    break;
                case '\u09ce': // ৎ
                    sb.append('\u09a4'); // ত
                    break;
                case '\u0999': // ঙ
                    sb.append('\u0982'); // ং
                    break;
                case '\u0981': // ঁ
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    /**
     * Level-2 Aspiration, Jofola (ব্য↔বে) &amp; Geminate Skeleton: collapses jofola on actual
     * অন্তঃস্থ য (virama + U+09AF, BEFORE য->জ folding so র্জ/ঞ্জ/জ্জ stay conjuncts!), plus
     * geminates (খাছি->খাচ্ছি) and aspirated consonants.
     */
    static String skeleton2(String w) {
        int rawLen = w.length();
        StringBuilder pre = new StringBuilder(rawLen);
        for (int i = 0; i < rawLen; i++) {
            char c = w.charAt(i);
            // Collapse real jofola (consonant + ্ + য, NOT ্য + ় and NOT ্ + জ) when not followed by া
            if (i + 2 < rawLen && w.charAt(i + 1) == '\u09cd' && w.charAt(i + 2) == '\u09af'
                    && (i + 3 >= rawLen || w.charAt(i + 3) != '\u09bc')) {
                pre.append(c);
                if (i + 3 >= rawLen || w.charAt(i + 3) != '\u09be') {
                    pre.append('\u09c7'); // ে
                }
                i += 2;
                continue;
            }
            pre.append(c);
        }
        String s1 = skeleton1(pre.toString());
        int n = s1.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s1.charAt(i);
            // Collapse doubled/aspirated geminate consonants (e.g. চ্ছ -> চ, ক্ক -> ক, ত্ত -> ত);
            // keep য় (\u09df) distinct so মেঝে never collides with মেয়ে.
            if (i + 2 < n && s1.charAt(i + 1) == '\u09cd'
                    && foldAspiration(c) == foldAspiration(s1.charAt(i + 2))) {
                sb.append(foldAspiration(c));
                i += 2;
                continue;
            }
            sb.append(foldAspiration(c));
        }
        return sb.toString();
    }

    private static char foldAspiration(char c) {
        switch (c) {
            case '\u099d': return '\u099c'; // ঝ -> জ
            case '\u09ad': return '\u09ac'; // ভ -> ব
            case '\u0996': return '\u0995'; // খ -> ক
            case '\u0998': return '\u0997'; // ঘ -> গ
            case '\u09a5': return '\u09a4'; // থ -> ত
            case '\u09a7': return '\u09a6'; // ধ -> দ
            case '\u099b': return '\u099a'; // ছ -> চ
            case '\u09ab': return '\u09aa'; // ফ -> প
            case '\u09a0': return '\u099f'; // ঠ -> ট
            case '\u09a2': return '\u09a1'; // ঢ -> ড
            default: return c;
        }
    }

    /**
     * Level-3 Romanized-Banglish Repair Skeleton: collapses dental vs retroflex ambiguity
     * (ট/ঠ/ত/থ -> ত, ড/ঢ/দ/ধ -> দ), initial আ <-> অ, Avro diphthongs (ৈ -> ই, ৌ -> উ),
     * missing conjunct hasanta (্: হচছে -> হচ্ছে, কিনতু -> কিন্তু), and nasal+sibilant (নস -> ংস: আনশ -> অংশ).
     */
    static String skeleton3(String w) {
        String s2 = skeleton2(w);
        int n = s2.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s2.charAt(i);
            if (c == '\u09cd') { // ignore missing/extra hasanta in OOV conjunct repair (হচছে -> হচ্ছে)
                continue;
            }
            char mapped;
            if (i == 0 && c == '\u0986') { // initial আ -> অ
                mapped = '\u0985';
            } else if (c == '\u09a8' && i + 1 < n && s2.charAt(i + 1) == '\u09b8') {
                // nasal + sibilant (নশ/নস -> ংস, e.g. আনশ -> অংশ, সংসা -> শংসা)
                mapped = '\u0982';
            } else if (c == '\u099f' || c == '\u09a0' || c == '\u09a5') { // ট, ঠ, থ -> ত
                mapped = '\u09a4';
            } else if (c == '\u09a1' || c == '\u09a2' || c == '\u09a7') { // ড, ঢ, ধ -> দ
                mapped = '\u09a6';
            } else if (c == '\u09c8') { // ৈ -> ই
                mapped = '\u0987';
            } else if (c == '\u09cc') { // ৌ -> উ
                mapped = '\u0989';
            } else {
                mapped = c;
            }
            // Collapse adjacent identical consonants exposed after stripping hasanta (চ+্+ছ -> চচ -> চ)
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) == mapped && mapped >= '\u0995' && mapped <= '\u09b9') {
                continue;
            }
            sb.append(mapped);
        }
        return sb.toString();
    }

    /**
     * Level-4 Vowel-Tolerant Skeleton: strips Romanized a/o/u vowel-sign ambiguity (া, ো, ু) on top
     * of skeleton3 to rescue OOV words like একদাম->একদম, ফতাফাতি->ফাটাফাটি, পরাতা->পুরাটা.
     */
    static String skeleton4(String w) {
        String s3 = skeleton3(w);
        int n = s3.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s3.charAt(i);
            if (c != '\u09be' && c != '\u09cb' && c != '\u09c1') { // skip া, ো, ু
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Fast banded Levenshtein check returning true iff edit distance(a, b) <= maxDist. */
    static boolean editDistanceAtMost(String a, String b, int maxDist) {
        int la = a.length();
        int lb = b.length();
        if (Math.abs(la - lb) > maxDist) {
            return false;
        }
        int[] prev = new int[lb + 1];
        int[] curr = new int[lb + 1];
        for (int j = 0; j <= lb; j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= la; i++) {
            curr[0] = i;
            int rowMin = curr[0];
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= lb; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
                curr[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            if (rowMin > maxDist) {
                return false;
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[lb] <= maxDist;
    }

    static int appendUtf8(byte[] buf, int pos, String s) {
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                buf[pos++] = (byte) c;
            } else if (c < 0x800) {
                buf[pos++] = (byte) (0xC0 | (c >>> 6));
                buf[pos++] = (byte) (0x80 | (c & 0x3F));
            } else if (Character.isHighSurrogate(c)) {
                if (i + 1 < n && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int cp = Character.toCodePoint(c, s.charAt(++i));
                    buf[pos++] = (byte) (0xF0 | (cp >>> 18));
                    buf[pos++] = (byte) (0x80 | ((cp >>> 12) & 0x3F));
                    buf[pos++] = (byte) (0x80 | ((cp >>> 6) & 0x3F));
                    buf[pos++] = (byte) (0x80 | (cp & 0x3F));
                } else {
                    buf[pos++] = 0x3F;
                }
            } else if (Character.isLowSurrogate(c)) {
                buf[pos++] = 0x3F;
            } else {
                buf[pos++] = (byte) (0xE0 | (c >>> 12));
                buf[pos++] = (byte) (0x80 | ((c >>> 6) & 0x3F));
                buf[pos++] = (byte) (0x80 | (c & 0x3F));
            }
        }
        return pos;
    }

    private static final byte[] B64_LUT = buildB64Lut();

    private static byte[] buildB64Lut() {
        byte[] t = new byte[128];
        java.util.Arrays.fill(t, (byte) -1);
        for (int i = 'A'; i <= 'Z'; i++) t[i] = (byte) (i - 'A');
        for (int i = 'a'; i <= 'z'; i++) t[i] = (byte) (i - 'a' + 26);
        for (int i = '0'; i <= '9'; i++) t[i] = (byte) (i - '0' + 52);
        t['+'] = 62;
        t['/'] = 63;
        return t;
    }

    /** Fast pure-Java Base64 decoder using direct LUT writes (zero Android API-level dependencies). */
    static byte[] decodeBase64Chunks(String[] chunks) {
        int totalLen = 0;
        for (String c : chunks) {
            totalLen += c.length();
        }
        byte[] out = new byte[(totalLen * 3) / 4 + 4];
        int outPos = 0;
        int buf = 0;
        int bits = 0;
        for (String chunk : chunks) {
            int clen = chunk.length();
            for (int i = 0; i < clen; i++) {
                char ch = chunk.charAt(i);
                if (ch >= 128) {
                    continue;
                }
                int v = B64_LUT[ch];
                if (v < 0) {
                    continue;
                }
                buf = (buf << 6) | v;
                bits += 6;
                if (bits >= 8) {
                    bits -= 8;
                    out[outPos++] = (byte) (buf >>> bits);
                }
            }
        }
        return java.util.Arrays.copyOf(out, outPos);
    }
}

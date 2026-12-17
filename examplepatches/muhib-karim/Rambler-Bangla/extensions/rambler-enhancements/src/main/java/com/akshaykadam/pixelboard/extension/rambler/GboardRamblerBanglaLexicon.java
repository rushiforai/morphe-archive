package com.akshaykadam.pixelboard.extension.rambler;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Full-language offline Bengali orthography &amp; phonetic-skeleton spell-correction engine
 * backed by 150,887 authoritative Bengali words and 31,853 frequency-ranked spoken entries.
 */
public final class GboardRamblerBanglaLexicon {

    private static final String[] SUFFIXES = {
        "গুলোতে", "গুলোই", "গুলোর", "গুলোকে", "গুলোও", "গুলাতে", "গুলাই", "গুলার", "গুলাও",
        "গুলো", "গুলা", "টুকু", "তুকু", "ভাবেই", "ভাবে", "দেরকে", "দেরই", "দেরও", "দের",
        "টাকে", "টাতে", "টার", "টায়", "টাও", "টাই", "টিকে", "টিতে", "টির", "টিও", "টিই",
        "মতো", "মত", "টা", "টি", "কেও", "কেই", "তেও", "তেই", "কে", "তে", "এর", "ের", "রা", "ই", "ও", "ে", "য়", "র"
    };

    private static final String[] PROTECT_SUFFIXES = {
        "গুলোতে", "গুলোই", "গুলোর", "গুলোকে", "গুলাতে", "গুলাই", "গুলার",
        "গুলো", "গুলা", "টুকু", "দেরকে", "দেরই", "দের", "টাকে", "টাতে", "টার", "টাও", "টাই", "টায়",
        "টিকে", "টিতে", "টির", "টিও", "টিই", "টা", "টি", "কেও", "কেই", "তেও", "তেই",
        "\u09af\u09bc\u09c7\u09b0", "\u09af\u09bc\u09c7", "তম", "বার", "জন",
        "কে", "তে", "এর", "ের", "ে", "য়", "রা", "ই", "ও"
    };

    private static final String[][] COLLOQUIAL_VERB_ENDINGS = {
        {"তেসিলাম", "তেছিলাম"}, {"তেশিলাম", "তেছিলাম"}, {"তেচিলাম", "তেছিলাম"},
        {"তেসিলা", "তেছিলা"}, {"তেশিলা", "তেছিলা"}, {"তেসিলো", "তেছিলো"}, {"তেশিলো", "তেছিলো"},
        {"তেসিল", "তেছিল"}, {"তেশিল", "তেছিল"}, {"তেসেন", "তেছেন"}, {"তেশেন", "তেছেন"},
        {"তেসি", "তেছি"}, {"তেশি", "তেছি"}, {"তেচি", "তেছি"}, {"তেসে", "তেছে"}, {"তেশে", "তেছে"},
        {"তেচে", "তেছে"}, {"তেসো", "তেছো"}, {"তেশো", "তেছো"}, {"তেচো", "তেছো"},
        {"তাসি", "তাছি"}, {"তাসে", "তাছে"}, {"তাচি", "তাছি"}, {"তাচে", "তাছে"}
    };

    private static final String[][] SHORT_COLLOQUIAL_VERB_ENDINGS = {
        {"সিলাম", "ছিলাম"}, {"চিলাম", "ছিলাম"}, {"সিলা", "ছিলা"}, {"চিলা", "ছিলা"},
        {"সিলো", "ছিলো"}, {"চিলো", "ছিলো"}, {"সিল", "ছিল"}, {"চিল", "ছিল"},
        {"সেন", "ছেন"}, {"চেন", "ছেন"}, {"সি", "ছি"}, {"চি", "ছি"},
        {"সে", "ছে"}, {"চে", "ছে"}, {"সো", "ছো"}, {"চো", "ছো"}
    };

    private static final String[][] GENITIVE_TA_TO_TTA = {
        {"তাকে", "টাকে"}, {"তাতে", "টাতে"}, {"তার", "টার"}, {"তাও", "টাও"}, {"তাই", "টাই"}, {"তা", "টা"}
    };

    private static final String[][] NASAL_CONJUNCT_PAIRS = {
        {"\u09a8\u0997", "\u0999\u09cd\u0997"}, {"\u09a8\u09cd\u0997", "\u0999\u09cd\u0997"}, {"\u0982\u0997", "\u0999\u09cd\u0997"},
        {"\u09a8\u0995", "\u0999\u09cd\u0995"}, {"\u09a8\u09cd\u0995", "\u0999\u09cd\u0995"}, {"\u0982\u0995", "\u0999\u09cd\u0995"},
        {"\u09a8\u0996", "\u0999\u09cd\u0996"}, {"\u09a8\u09cd\u0996", "\u0999\u09cd\u0996"}, {"\u0982\u0996", "\u0999\u09cd\u0996"},
        {"\u09a8\u0998", "\u0999\u09cd\u0998"}, {"\u09a8\u09cd\u0998", "\u0999\u09cd\u0998"}, {"\u0982\u0998", "\u0999\u09cd\u0998"},
        {"\u09a8\u099a", "\u099e\u09cd\u099a"}, {"\u09a8\u09cd\u099a", "\u099e\u09cd\u099a"},
        {"\u09a8\u099b", "\u099e\u09cd\u099b"}, {"\u09a8\u09cd\u099b", "\u099e\u09cd\u099b"},
        {"\u09a8\u099c", "\u099e\u09cd\u099c"}, {"\u09a8\u09cd\u099c", "\u099e\u09cd\u099c"},
        {"\u09a8\u099d", "\u099e\u09cd\u099d"}, {"\u09a8\u09cd\u099d", "\u099e\u09cd\u099d"}
    };

    private static final char[] BENGALI_CONSONANTS = {
        '\u0995', '\u0996', '\u0997', '\u0998', '\u0999', '\u099a', '\u099b', '\u099c', '\u099d', '\u099e',
        '\u099f', '\u09a0', '\u09a1', '\u09a2', '\u09a3', '\u09a4', '\u09a5', '\u09a6', '\u09a7', '\u09a8',
        '\u09aa', '\u09ab', '\u09ac', '\u09ad', '\u09ae', '\u09af', '\u09b0', '\u09b2',
        '\u09b6', '\u09b7', '\u09b8', '\u09b9', '\u09dc', '\u09dd', '\u09df'
    };

    private static final String[] R_NUKTA_REPS = {"\u09a1\u09bc", "\u09a2\u09bc"};
    private static final char[] V_JA = {'\u09b8', '\u09b6', '\u09b7', '\u099b'};
    private static final char[] V_SA_SHA = {'\u099c', '\u099b'};
    private static final char[] V_SSA = {'\u099c'};
    private static final char[] V_CHA = {'\u09b8', '\u099c'};
    private static final char[] H_SHA = {'\u09b8', '\u09b7'};
    private static final char[] H_SA = {'\u09b6', '\u09b7'};
    private static final char[] H_SSA = {'\u09b6', '\u09b8'};
    private static final char[] H_NA = {'\u09a3'}, H_NNA = {'\u09a8'};
    private static final char[] H_I = {'\u09c0'}, H_II = {'\u09bf'};
    private static final char[] H_U = {'\u09c2'}, H_UU = {'\u09c1'};
    private static final char[] H_JA = {'\u09af'}, H_YA = {'\u099c'};
    private static final char[] H_TA = {'\u09ce'}, H_KTA = {'\u09a4'};

    private static final int TOP_SPOKEN_LIMIT = 5000;
    private static final int MAX_INDEXED_SPOKEN = 65534;
    private static final int MAX_CORRECT_WORD_LEN = 48;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;
    private static final int[] SKEL_INIT_CAPS = {65536, 32768, 32768, 16384};
    private static final int[] SKEL_SPOKEN_LIMITS = {MAX_INDEXED_SPOKEN, 22000, 25000, 10000};
    private static final int LEX_CACHE_MAGIC = 0x52424C58; // "RBLX"
    private static final int LEX_CACHE_VERSION = 1;
    private static final String LEX_CACHE_FILE = "rblex_idx_v1.bin";

    private static final class Snapshot {
        final byte[] validBlob, spokenBlob;
        final int[] validOffsets, spokenOffsets, l1Table, l2Table, l3Table, l4Table, topSpokenTable;
        final int validCount, spokenCount;

        Snapshot(byte[] validBlob, int[] validOffsets, int validCount,
                byte[] spokenBlob, int[] spokenOffsets, int spokenCount,
                int[] l1Table, int[] l2Table, int[] l3Table, int[] l4Table, int[] topSpokenTable) {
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
    private static volatile CountDownLatch READY = new CountDownLatch(1);
    private static volatile long loadMs = -1L;
    private static final Object LOAD_LOCK = new Object();
    private static final ThreadLocal<Boolean> COLD_WAITED = new ThreadLocal<>();
    private static final ThreadLocal<byte[]> UTF8_SCRATCH = ThreadLocal.withInitial(() -> new byte[256]);

    private GboardRamblerBanglaLexicon() {}

    private static boolean inFailureCooldown() {
        long failAt = lastLoadFailureMs;
        if (failAt == 0L) return false;
        long elapsed = System.currentTimeMillis() - failAt;
        return elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS;
    }

    private static boolean tryBeginLoad() {
        if (snapshot != null || loading || inFailureCooldown()) return false;
        synchronized (GboardRamblerBanglaLexicon.class) {
            if (snapshot != null || loading || inFailureCooldown()) return false;
            if (READY.getCount() == 0L) READY = new CountDownLatch(1);
            loading = true;
            return true;
        }
    }

    /** Starts one-time background decompression &amp; indexing; never throws. */
    public static void preload() {
        if (!tryBeginLoad()) return;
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

    static void resetColdWaitForVoice() {
        COLD_WAITED.remove();
        GboardRamblerBanglaLM.resetColdWaitForVoice();
    }

    /** Returns the loaded snapshot, waiting at most once within the shared 150ms voice cold-start budget. */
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

    /** Deterministic blocking loader for JVM unit tests only (never called on voice commit thread). */
    public static int loadBlockingForTesting() {
        loadNow();
        Snapshot s = snapshot;
        return s == null ? 0 : s.validCount;
    }

    public static int validWordCount() {
        Snapshot s = snapshot;
        if (s == null) { loadNow(); s = snapshot; }
        return s == null ? 0 : s.validCount;
    }

    static int loadedValidWordCount() { Snapshot s = snapshot; return s == null ? -1 : s.validCount; }
    public static long getLoadMs() { return loadMs; }

    public static boolean isValid(String word) {
        if (word == null || word.length() < 2 || hasIllegalMatraAfterDeadChar(word)) return false;
        Snapshot s = ensureSnapshotNonBlocking();
        return s != null && s.validCount > 0 && containsWord(s, word);
    }

    /** Returns true if {@code word} is directly in the 150k lexicon OR a valid stem + compatible Bengali suffix. */
    public static boolean isKnownOrInflected(String word) {
        if (word == null || word.length() < 2 || hasIllegalMatraAfterDeadChar(word)) return false;
        Snapshot s = ensureSnapshotNonBlocking();
        return s != null && s.validCount > 0 && (containsWord(s, word) || hasValidStemAndSuffix(s, word));
    }

    /** Repairs an OOV Bengali word using the spoken+core lexicon, phonetic-skeleton snap, and suffix stripping. */
    public static String correctWord(String word) {
        if (word == null || word.length() < 2 || word.length() > MAX_CORRECT_WORD_LEN) return word;
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null || s.validCount == 0) return word;
        String direct = correctNoSuffix(s, word, true);
        if (!direct.equals(word)) return direct;
        if (containsWord(s, word) || hasValidStemAndSuffix(s, word)) return word;
        for (String suf : SUFFIXES) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)) {
                String stem = word.substring(0, word.length() - suf.length());
                String outSuf = "তুকু".equals(suf) ? "টুকু" : suf;
                String fixedStem = correctNoSuffix(s, stem, false);
                boolean repaired = !fixedStem.equals(stem) || ("তুকু".equals(suf) && containsWord(s, stem));
                if (repaired && isSuffixCompatible(fixedStem, outSuf)) return fixedStem + outSuf;
            }
        }
        return word;
    }

    static boolean isSuffixCompatible(String stem, String suf) {
        if (stem.isEmpty()) return false;
        char last = stem.charAt(stem.length() - 1);
        if (last == '\u09cd' || last == '\u0981') return false;
        boolean vowelSignEnd = (last >= '\u09be' && last <= '\u09cc') || last == '\u09d7';
        boolean indepVowelEnd = last >= '\u0985' && last <= '\u0994';
        if ("\u09c7\u09b0".equals(suf) || "\u09c7".equals(suf)) {
            return !vowelSignEnd && !indepVowelEnd && last != '\u09ce' && last != '\u0982' && last != '\u0983';
        }
        if ("\u09af\u09bc\u09c7\u09b0".equals(suf) || "\u09af\u09bc\u09c7".equals(suf)) {
            return last == '\u0982' || vowelSignEnd || indepVowelEnd;
        }
        if ("\u09af\u09bc".equals(suf) || "\u09b0".equals(suf)) return vowelSignEnd || indepVowelEnd;
        return true;
    }

    private static boolean hasValidStemAndSuffix(Snapshot s, String word) {
        for (String suf : PROTECT_SUFFIXES) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)) {
                String stem = word.substring(0, word.length() - suf.length());
                if (isSuffixCompatible(stem, suf)) {
                    if (containsWord(s, stem)) return true;
                    if (("\u09c7\u09b0".equals(suf) || "\u09c7".equals(suf))
                            && stem.charAt(stem.length() - 1) == '\u09a4'
                            && containsWord(s, stem.substring(0, stem.length() - 1) + '\u09ce')) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static String correctNoSuffix(Snapshot s, String word, boolean allowStemGuard) {
        if (word.length() < 2) return word;
        String clean = fixIllegalJofola(word);
        if (containsWord(s, clean)) return clean;

        String hit = repairExtraAakarAfterJofola(s, clean);
        if (hit != null) return hit;

        if (clean.contains("চছ")) {
            String cand = clean.replace("চছ", "চ্ছ");
            if (containsWord(s, cand)) return cand;
            clean = cand;
        } else if (clean.contains("চচ")) {
            String cand = clean.replace("চচ", "চ্চ");
            if (containsWord(s, cand)) return cand;
        }
        if ((hit = repairNasalConjunctInValid(s, clean)) != null) return hit;

        String nggaForm = (clean.contains("\u09a8\u0997") || clean.contains("\u09a8\u09cd\u0997"))
                ? clean.replace("\u09a8\u09cd\u0997", "\u0999\u09cd\u0997").replace("\u09a8\u0997", "\u0999\u09cd\u0997")
                : null;

        for (String[] pair : COLLOQUIAL_VERB_ENDINGS) {
            if (clean.length() > pair[0].length() + 1 && clean.endsWith(pair[0])) {
                String stem = clean.substring(0, clean.length() - pair[0].length());
                String cand = stem + pair[1];
                if (containsWord(s, cand)) return cand;
                if (containsWord(s, stem + "তে") || containsWord(s, stem + "ে")) clean = cand;
                break;
            }
        }
        for (String[] pair : SHORT_COLLOQUIAL_VERB_ENDINGS) {
            if (clean.length() > pair[0].length() + 1 && clean.endsWith(pair[0])) {
                String stem = clean.substring(0, clean.length() - pair[0].length());
                String cand = stem + pair[1];
                if (containsWord(s, cand)) return cand;
                if (stem.length() >= 2) {
                    String gemCand = stem + "\u099a\u09cd" + pair[1];
                    if (containsWord(s, gemCand)) return gemCand;
                }
                String c2 = lookupSkeletonWord(s, 2, skeleton2(cand));
                if (c2 != null && c2.endsWith(pair[1]) && Math.abs(c2.length() - cand.length()) <= 1
                        && editDistanceAtMost(skeleton1(cand), skeleton1(c2), 1)) {
                    return c2;
                }
            }
        }
        for (String[] pair : GENITIVE_TA_TO_TTA) {
            if (clean.length() > pair[0].length() + 1 && clean.endsWith(pair[0])) {
                String stem = clean.substring(0, clean.length() - pair[0].length());
                if (stem.length() >= 3 && stem.endsWith("\u09c7\u09b0") && containsWord(s, stem)) {
                    return stem + pair[1];
                }
                if (!containsWord(s, stem + "\u09a4\u09be")) {
                    boolean isBareTa = "\u09a4\u09be".equals(pair[0]);
                    if (isBareTa && (containsWord(s, stem + "\u09a4\u09be\u09ae")
                            || containsWord(s, stem + "\u09a4\u09c7\u09a8"))) return clean;
                    String target = stem + pair[1];
                    if (containsWord(s, target) || (!isBareTa && containsWord(s, stem + "\u099f\u09be"))) return target;
                }
            }
        }
        if (clean.length() >= 3 && clean.charAt(clean.length() - 1) == '\u09c8') {
            String cand = clean.substring(0, clean.length() - 1) + '\u0987';
            if (containsWord(s, cand)) return cand;
        }
        if (clean.length() >= 3 && clean.charAt(clean.length() - 1) == '\u09cb') {
            String stripped = clean.substring(0, clean.length() - 1);
            if (clean.length() >= 4 && clean.charAt(clean.length() - 3) == '\u09cd'
                    && clean.charAt(clean.length() - 2) == '\u09b0') {
                if (containsWord(s, stripped)) return stripped;
                if ((hit = lookupSkeletonWord(s, 1, skeleton1(stripped))) != null) return hit;
                if ((hit = repairSingleHomophoneInValid(s, stripped)) != null) return hit;
            } else if (containsWord(s, stripped)) {
                return clean;
            }
        }

        String k1 = skeleton1(clean);
        int cand1Idx = lookupSkeletonIndex(s, 1, k1);
        String cand1 = cand1Idx >= 0 ? spokenWord(s, cand1Idx) : null;
        if (cand1Idx >= 0 && cand1Idx < 1500) return cand1;
        if ((hit = repairSingleVoicingInSpoken(s, clean, 600)) != null) return hit;
        if (cand1 != null) return cand1;
        if ((hit = repairSingleHomophoneInValid(s, clean)) != null) return hit;
        if (allowStemGuard && hasValidStemAndSuffix(s, clean)) return clean;
        if ((hit = repairSingleVoicingInSpoken(s, clean, 5000)) != null) return hit;

        if (clean.length() >= 3) {
            if ((hit = repairMissingHasantaInValid(s, clean)) != null) return hit;
            if ((hit = repairMedialIndependentVowelInValid(s, clean)) == null && nggaForm != null) {
                hit = repairMedialIndependentVowelInValid(s, nggaForm);
            }
            if (hit != null) return hit;
            if ((hit = repairRomanizedAakarInValid(s, clean)) == null && nggaForm != null) {
                hit = repairRomanizedAakarInValid(s, nggaForm);
            }
            if (hit != null) return hit;
            if ((hit = repairSingleAspirationInValid(s, clean)) != null) return hit;
            if ((hit = repairJofolaNoInValid(s, clean)) != null) return hit;
            if ((hit = repairConjunctOmissionInValid(s, clean)) != null) return hit;
            if (clean.length() == 4 && (hit = repairMissingOkar4Char(s, clean)) != null) return hit;

            String cand2 = lookupSkeletonWord(s, 2, skeleton2(clean));
            if (cand2 != null && Math.abs(cand2.length() - clean.length()) <= 2
                    && editDistanceAtMost(k1, skeleton1(cand2), 2)) return cand2;

            String k3 = skeleton3(clean);
            String cand3 = lookupSkeletonWord(s, 3, k3);
            if (cand3 != null && Math.abs(cand3.length() - clean.length()) <= 2
                    && editDistanceAtMost(k1, skeleton1(cand3), 2)) return cand3;

            if (clean.length() >= 5) {
                String cand4 = lookupSkeletonWord(s, 4, skeleton4(clean));
                if (cand4 != null && Math.abs(cand4.length() - clean.length()) <= 2
                        && editDistanceAtMost(k3, skeleton3(cand4), 1)) return cand4;
            }
        }
        return clean;
    }

    private static String repairSingleHomophoneInValid(Snapshot s, String word) {
        int n = word.length();
        char[] buf = word.toCharArray();
        for (int i = 0; i < n; i++) {
            char orig = buf[i];
            if (i + 1 < n && buf[i + 1] == '\u09bc' && (orig == '\u09a1' || orig == '\u09a2')) {
                String prefix = word.substring(0, i), tail = word.substring(i + 2);
                String c1 = prefix + "\u09b0" + tail;
                if (containsWord(s, c1)) return c1;
                String c2 = prefix + (orig == '\u09a1' ? "\u09a2\u09bc" : "\u09a1\u09bc") + tail;
                if (containsWord(s, c2)) return c2;
                i++;
                continue;
            }
            if (orig == '\u09b0') {
                String prefix = word.substring(0, i), tail = word.substring(i + 1);
                for (String rep : R_NUKTA_REPS) {
                    String cand = prefix + rep + tail;
                    if (containsWord(s, cand)) return cand;
                }
                continue;
            }
            char[] alts = homophoneAlternatives(orig);
            if (alts == null) continue;
            for (char alt : alts) {
                buf[i] = alt;
                String cand = new String(buf);
                if (!hasIllegalMatraAfterDeadChar(cand) && containsWord(s, cand)) return cand;
            }
            buf[i] = orig;
        }
        return null;
    }

    private static String repairSingleVoicingInSpoken(Snapshot s, String word, int maxRank) {
        int n = word.length();
        if (n < 3 || s.topSpokenTable == null || s.topSpokenTable.length == 0
                || GboardRamblerLoanSpell.isKnownLoanOutput(word)) return null;
        char[] buf = word.toCharArray();
        String best = null;
        int bestRank = maxRank;
        for (int i = 0; i < n; i++) {
            char orig = buf[i];
            char[] alts = voicingAlternatives(orig);
            if (alts == null) continue;
            for (char alt : alts) {
                buf[i] = alt;
                String cand = new String(buf);
                int rank = lookupTopSpokenRank(s, cand);
                if (rank >= 0 && rank < bestRank) { bestRank = rank; best = cand; }
            }
            buf[i] = orig;
        }
        return best;
    }

    private static char[] voicingAlternatives(char c) {
        return switch (c) {
            case '\u099c' -> V_JA;
            case '\u09b8', '\u09b6' -> V_SA_SHA;
            case '\u09b7' -> V_SSA;
            case '\u099b' -> V_CHA;
            default -> null;
        };
    }

    private static char[] homophoneAlternatives(char c) {
        return switch (c) {
            case '\u09b6' -> H_SHA; case '\u09b8' -> H_SA; case '\u09b7' -> H_SSA;
            case '\u09a8' -> H_NA;  case '\u09a3' -> H_NNA;
            case '\u09bf' -> H_I;   case '\u09c0' -> H_II;
            case '\u09c1' -> H_U;   case '\u09c2' -> H_UU;
            case '\u099c' -> H_JA;  case '\u09af' -> H_YA;
            case '\u09a4' -> H_TA;  case '\u09ce' -> H_KTA;
            default -> null;
        };
    }

    private static String repairMissingHasantaInValid(Snapshot s, String word) {
        for (int i = 0, n = word.length(); i + 1 < n; i++) {
            if (isBengaliConsonant(word.charAt(i)) && isBengaliConsonant(word.charAt(i + 1))) {
                String cand = word.substring(0, i + 1) + '\u09cd' + word.substring(i + 1);
                if (containsWord(s, cand)) return cand;
            }
        }
        return null;
    }

    private static String repairNasalConjunctInValid(Snapshot s, String word) {
        for (String[] pair : NASAL_CONJUNCT_PAIRS) {
            if (word.contains(pair[0])) {
                String cand = word.replace(pair[0], pair[1]);
                if (containsWord(s, cand)) return cand;
            }
        }
        return null;
    }

    private static String repairMedialIndependentVowelInValid(Snapshot s, String word) {
        int n = word.length();
        for (int i = 1; i < n; i++) {
            if (!isBengaliConsonant(word.charAt(i - 1))) continue;
            char c = word.charAt(i);
            String sign = c == '\u0985' ? "" : (c == '\u0986' ? "\u09be" : null);
            if (sign == null) continue;
            String signed = word.substring(0, i) + sign + word.substring(i + 1);
            if (containsWord(s, signed)) return signed;
            if (n >= 5) {
                String unique = null;
                int hits = 0;
                for (char ch : BENGALI_CONSONANTS) {
                    String cand = word.substring(0, i) + ch + word.substring(i + 1);
                    if (containsWord(s, cand)) {
                        unique = cand;
                        if (++hits > 1) break;
                    }
                }
                if (hits == 1) return unique;
            }
        }
        return null;
    }

    private static String repairSingleAspirationInValid(Snapshot s, String word) {
        int n = word.length();
        if (n < 4) return null;
        char[] buf = word.toCharArray();
        String unique = null;
        int hits = 0;
        for (int i = 0; i < n; i++) {
            char orig = buf[i], alt = aspirationPartner(orig);
            if (alt == 0) continue;
            buf[i] = alt;
            String cand = new String(buf);
            if (containsWord(s, cand)) {
                unique = cand;
                if (++hits > 1) return null;
            }
            buf[i] = orig;
        }
        return hits == 1 ? unique : null;
    }

    private static char aspirationPartner(char c) {
        return switch (c) {
            case '\u0995' -> '\u0996'; case '\u0996' -> '\u0995';
            case '\u0997' -> '\u0998'; case '\u0998' -> '\u0997';
            case '\u099a' -> '\u099b'; case '\u099b' -> '\u099a';
            case '\u099c' -> '\u099d'; case '\u099d' -> '\u099c';
            case '\u099f' -> '\u09a0'; case '\u09a0' -> '\u099f';
            case '\u09a1' -> '\u09a2'; case '\u09a2' -> '\u09a1';
            case '\u09a4' -> '\u09a5'; case '\u09a5' -> '\u09a4';
            case '\u09a6' -> '\u09a7'; case '\u09a7' -> '\u09a6';
            case '\u09aa' -> '\u09ab'; case '\u09ab' -> '\u09aa';
            case '\u09ac' -> '\u09ad'; case '\u09ad' -> '\u09ac';
            default -> 0;
        };
    }

    private static String repairJofolaNoInValid(Snapshot s, String word) {
        if (word.length() < 3 || !word.endsWith("\u09a8\u09cb")) return null;
        String cand = word.substring(0, word.length() - 2) + "\u09a8\u09cd\u09af";
        return containsWord(s, cand) ? cand : repairSingleHomophoneInValid(s, cand);
    }

    private static String repairMissingOkar4Char(Snapshot s, String word) {
        if (word.length() != 4 || !isBengaliConsonant(word.charAt(0))
                || !isBengaliConsonant(word.charAt(1)) || word.charAt(1) == '\u09bc') return null;
        String cand = word.substring(0, 1) + '\u09cb' + word.substring(1);
        String hit = lookupSkeletonWord(s, 1, skeleton1(cand));
        return (hit != null && hit.length() == cand.length()) ? hit : null;
    }

    private static String repairExtraAakarAfterJofola(Snapshot s, String word) {
        if (!word.contains("\u09cd\u09af\u09be")) return null;
        String hitAll = matchValidOrSameLenL1(s, word.replace("\u09cd\u09af\u09be", "\u09cd\u09af"));
        if (hitAll != null) return hitAll;
        for (int from = 0, idx; (idx = word.indexOf("\u09cd\u09af\u09be", from)) >= 0; from = idx + 3) {
            String hit = matchValidOrSameLenL1(s, word.substring(0, idx + 2) + word.substring(idx + 3));
            if (hit != null) return hit;
        }
        return null;
    }

    private static String repairConjunctOmissionInValid(Snapshot s, String word) {
        if (word.contains("\u09a4\u09cd\u09a4")) {
            String cand = word.replace("\u09a4\u09cd\u09a4", "\u09a4\u09cd\u09ac");
            if (containsWord(s, cand)) return cand;
            String hit = lookupSkeletonWord(s, 1, skeleton1(cand));
            if (hit != null && Math.abs(hit.length() - cand.length()) <= 1
                    && editDistanceAtMost(skeleton1(cand), skeleton1(hit), 1)) return hit;
        }
        if (word.contains("\u09a8\u09cd\u09a8")) {
            String hit = matchValidOrSameLenL1(s, word.replace("\u09a8\u09cd\u09a8", "\u09a8\u09cd\u09af"));
            if (hit != null) return hit;
        }
        char c0 = word.charAt(0);
        if (word.length() >= 4 && (c0 == '\u09b8' || c0 == '\u09a6' || c0 == '\u09a4' || c0 == '\u09a8')) {
            char c1 = word.charAt(1);
            if (c1 != '\u09cd' && c1 != '\u09bc') {
                String hit = matchValidOrSameLenL1(s, word.substring(0, 1) + "\u09cd\u09ac" + word.substring(1));
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static String matchValidOrSameLenL1(Snapshot s, String cand) {
        if (containsWord(s, cand)) return cand;
        if (cand.length() >= 3) {
            String hit = lookupSkeletonWord(s, 1, skeleton1(cand));
            if (hit != null && hit.length() == cand.length()) return hit;
        }
        return null;
    }

    private static String repairRomanizedAakarInValid(Snapshot s, String word) {
        int n = word.length();
        if (n < 7 || word.contains("\u09cd\u09af\u09be") || word.contains("\u09cd\u099f")
                || word.contains("\u09cd\u09a1")) return null;
        int[] idxs = new int[4];
        int count = 0;
        for (int i = 0; i < n - 1; i++) {
            if (word.charAt(i) != '\u09be') continue;
            if (i >= 2 && word.charAt(i - 2) == '\u09cd' && word.charAt(i - 1) == '\u09af') continue;
            char nxt = word.charAt(i + 1);
            if (nxt == '\u0987' || nxt == '\u0989' || nxt == '\u0993' || nxt == '\u09df' || nxt == '\u09af') continue;
            if (nxt == '\u09b0' && i + 2 < n && word.charAt(i + 2) == '\u09cd') continue;
            if (count == 4) return null;
            idxs[count++] = i;
        }
        if (count == 0) return null;
        String uniqueDrop = null;
        int dropHits = 0;
        for (int mask = 1, total = 1 << count; mask < total; mask++) {
            StringBuilder sb = new StringBuilder(n);
            for (int j = 0; j < n; j++) {
                boolean skip = false;
                for (int b = 0; b < count; b++) {
                    if ((mask & (1 << b)) != 0 && idxs[b] == j) { skip = true; break; }
                }
                if (!skip) sb.append(word.charAt(j));
            }
            String cand = sb.toString();
            if (containsWord(s, cand)) {
                uniqueDrop = cand;
                if (++dropHits > 1) return null;
            }
        }
        return dropHits == 1 ? uniqueDrop : null;
    }

    private static boolean isBengaliConsonant(char c) {
        return (c >= '\u0995' && c <= '\u09b9') || (c >= '\u09dc' && c <= '\u09df') || c == '\u09bc';
    }

    static String fixIllegalJofola(String text) {
        if (text == null || text.indexOf('\u09cd') < 0) return text;
        String out = text;
        if (out.indexOf("\u09cd\u09df") >= 0) out = out.replace("\u09cd\u09df", "\u09cd\u09af");
        if (out.indexOf("\u09cd\u09af\u09bc") >= 0) out = out.replace("\u09cd\u09af\u09bc", "\u09cd\u09af");
        return out;
    }

    /** Loads synchronously on caller's background thread while respecting retry cooldowns. */
    static void loadQuietlyIfNeeded() {
        if (tryBeginLoad()) loadNow();
    }

    private static final class DeltaValidDecoder {
        byte[] blob;
        int blobPos;
        int[] offsets;
        int maxCount;
        int count;
        private byte[] prevUtf8 = new byte[256];
        private int[] charToByte = new int[129];
        private int prevCharLen;

        DeltaValidDecoder(int estValidCount) {
            blob = new byte[Math.max(65536, estValidCount * 23 + 32768)];
            maxCount = estValidCount + 64;
            offsets = new int[maxCount + 1];
        }

        void acceptLine(byte[] lineBuf, int lineLen) {
            int effLen = (lineLen > 0 && lineBuf[lineLen - 1] == '\r') ? (lineLen - 1) : lineLen;
            if (effLen <= 0) return;
            int lcp = (lineBuf[0] & 0xFF) - 33;
            if (lcp < 0 || lcp > prevCharLen) lcp = 0;
            int bpos = charToByte[lcp], clen = lcp, sufBytes = effLen - 1;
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
            offsets[count++] = blobPos;
            System.arraycopy(prevUtf8, 0, blob, blobPos, bpos);
            blobPos += bpos;
        }
    }

    private static int cacheSchemaHash() {
        int h = (GboardRamblerBanglaLexiconData.SPOKEN_COUNT * 31)
                ^ GboardRamblerBanglaLexiconData.VALID_COUNT;
        h = h * 31 + GboardRamblerBanglaLexiconData.SPOKEN_ASSET_SHA256.hashCode();
        h = h * 31 + GboardRamblerBanglaLexiconData.VALID_ASSET_SHA256.hashCode();
        return h;
    }

    private static Snapshot tryLoadBinaryCache(File cacheFile) {
        if (cacheFile == null || !cacheFile.isFile()) return null;
        try {
            MappedByteBuffer mbb = GboardRamblerPayloadCodec.mapCacheFileReadOnly(
                    cacheFile, LEX_CACHE_MAGIC, LEX_CACHE_VERSION, cacheSchemaHash());
            if (mbb == null) return null;
            int validCount = mbb.getInt();
            int spokenCount = mbb.getInt();
            if (validCount <= 0 || validCount > 500_000 || spokenCount <= 0 || spokenCount > 200_000) {
                throw new IOException("Invalid lexicon cache counts");
            }
            byte[] validBlob = GboardRamblerPayloadCodec.readAlignedByteArray(mbb, 8_000_000);
            int[] validOffsets = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 500_000);
            byte[] spokenBlob = GboardRamblerPayloadCodec.readAlignedByteArray(mbb, 4_000_000);
            int[] spokenOffsets = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 200_000);
            int[] l1 = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 524_288);
            int[] l2 = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 524_288);
            int[] l3 = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 524_288);
            int[] l4 = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 524_288);
            int[] topSpoken = GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 262_144);
            GboardRamblerPayloadCodec.align8Read(mbb);
            if (mbb.remaining() != 4 || mbb.getInt() != ~LEX_CACHE_MAGIC) {
                throw new IOException("Corrupt lexicon cache footer");
            }
            if (validOffsets.length < validCount + 1 || spokenOffsets.length < spokenCount + 1
                    || l1.length == 0 || (l1.length & (l1.length - 1)) != 0
                    || l2.length == 0 || (l2.length & (l2.length - 1)) != 0
                    || l3.length == 0 || (l3.length & (l3.length - 1)) != 0
                    || l4.length == 0 || (l4.length & (l4.length - 1)) != 0
                    || topSpoken.length == 0 || (topSpoken.length & (topSpoken.length - 1)) != 0) {
                throw new IOException("Invalid lexicon cache tables");
            }
            return new Snapshot(validBlob, validOffsets, validCount, spokenBlob, spokenOffsets,
                    spokenCount, l1, l2, l3, l4, topSpoken);
        } catch (Throwable ignored) {
            cacheFile.delete();
            return null;
        }
    }

    private static boolean writeBinaryCache(File cacheDir, Snapshot s) {
        if (cacheDir == null || s == null) return false;
        return GboardRamblerPayloadCodec.writeBinaryCacheAtomic(
                cacheDir, LEX_CACHE_FILE, LEX_CACHE_MAGIC, LEX_CACHE_VERSION, cacheSchemaHash(),
                (ch, buf) -> {
                    buf.clear();
                    buf.putInt(s.validCount);
                    buf.putInt(s.spokenCount);
                    buf.flip();
                    while (buf.hasRemaining()) ch.write(buf);
                    GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, s.validBlob);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.validOffsets);
                    GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, s.spokenBlob);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.spokenOffsets);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.l1Table);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.l2Table);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.l3Table);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.l4Table);
                    GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, s.topSpokenTable);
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
                    Snapshot cached = tryLoadBinaryCache(new File(cacheDir, LEX_CACHE_FILE));
                    if (cached != null) {
                        snapshot = cached;
                        loadMs = (System.nanoTime() - t0) / 1_000_000L;
                        lastLoadFailureMs = 0L;
                        return;
                    }
                }

                byte[] spokenBlob = new byte[640_000];
                int spokenBlobPos = 0, spokenIdx = 0;
                int[] spokenOffsets = new int[34_000];
                int[][] skelTables = new int[4][];
                for (int lv = 0; lv < 4; lv++) skelTables[lv] = new int[SKEL_INIT_CAPS[lv]];
                int[] skelCounts = new int[4];
                int[] topSpokenTable = new int[16384];
                Arrays.fill(topSpokenTable, -1);

                try (BufferedReader br = new BufferedReader(new InputStreamReader(
                        GboardRamblerPayloadCodec.openGzipAsset(
                                GboardRamblerBanglaLexiconData.spokenAssetName(), 32768),
                        StandardCharsets.UTF_8), 32768)) {
                    String w;
                    while ((w = br.readLine()) != null) {
                        if (w.length() < 2) continue;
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

                        if (spokenIdx < TOP_SPOKEN_LIMIT) insertTopSpoken(topSpokenTable, spokenBlob, spokenOffsets, spokenIdx);
                        for (int lv = 0; lv < 4; lv++) {
                            if (spokenIdx >= SKEL_SPOKEN_LIMITS[lv]) continue;
                            if ((skelCounts[lv] + 1) * 2 > skelTables[lv].length) {
                                skelTables[lv] = rehashSkeletonTable(skelTables[lv], spokenBlob, spokenOffsets, lv + 1);
                            }
                            if (insertSkeleton(skelTables[lv], spokenBlob, spokenOffsets, lv + 1,
                                    skeletonForLevel(lv + 1, w), spokenIdx)) {
                                skelCounts[lv]++;
                            }
                        }
                        spokenIdx++;
                    }
                }
                spokenOffsets[spokenIdx] = spokenBlobPos;
                if (spokenBlobPos != spokenBlob.length) spokenBlob = Arrays.copyOf(spokenBlob, spokenBlobPos);
                if (spokenIdx + 1 != spokenOffsets.length) spokenOffsets = Arrays.copyOf(spokenOffsets, spokenIdx + 1);

                DeltaValidDecoder dec = new DeltaValidDecoder(GboardRamblerBanglaLexiconData.VALID_COUNT);
                byte[] lineBuf = new byte[256], ioBuf = new byte[16384];
                int lineLen = 0;
                try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzipAsset(
                        GboardRamblerBanglaLexiconData.validAssetName(), 16384)) {
                    for (int n; (n = gis.read(ioBuf)) >= 0; ) {
                        for (int i = 0; i < n; i++) {
                            byte b = ioBuf[i];
                            if (b == '\n') { dec.acceptLine(lineBuf, lineLen); lineLen = 0; }
                            else {
                                if (lineLen == lineBuf.length) lineBuf = Arrays.copyOf(lineBuf, lineBuf.length * 2);
                                lineBuf[lineLen++] = b;
                            }
                        }
                    }
                }
                if (lineLen > 0) dec.acceptLine(lineBuf, lineLen);
                dec.offsets[dec.count] = dec.blobPos;
                byte[] blob = (dec.blob.length - dec.blobPos > 65536) ? Arrays.copyOf(dec.blob, dec.blobPos) : dec.blob;
                int[] offsets = (dec.offsets.length - (dec.count + 1) > 256)
                        ? Arrays.copyOf(dec.offsets, dec.count + 1) : dec.offsets;

                Snapshot built = new Snapshot(blob, offsets, dec.count, spokenBlob, spokenOffsets, spokenIdx,
                        skelTables[0], skelTables[1], skelTables[2], skelTables[3], topSpokenTable);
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

    private static String spokenWord(Snapshot s, int idx) {
        int start = s.spokenOffsets[idx];
        return new String(s.spokenBlob, start, s.spokenOffsets[idx + 1] - start, StandardCharsets.UTF_8);
    }

    private static int[] tableForLevel(Snapshot s, int level) {
        return switch (level) {
            case 1 -> s.l1Table;
            case 2 -> s.l2Table;
            case 3 -> s.l3Table;
            case 4 -> s.l4Table;
            default -> null;
        };
    }

    private static String skeletonForLevel(int level, String w) {
        return switch (level) {
            case 1 -> skeleton1(w);
            case 2 -> skeleton2(w);
            case 3 -> skeleton3(w);
            case 4 -> skeleton4(w);
            default -> w;
        };
    }

    private static String lookupSkeletonWord(Snapshot s, int level, String key) {
        int idx = lookupSkeletonIndex(s, level, key);
        return idx >= 0 ? spokenWord(s, idx) : null;
    }

    private static int lookupSkeletonIndex(Snapshot s, int level, String key) {
        int[] table = tableForLevel(s, level);
        if (table == null || table.length == 0 || key == null || key.isEmpty()) return -1;
        int hash = fnv1a32Utf8(key), tag = hash & 0xFFFF0000, mask = table.length - 1, slot = hash & mask;
        while (true) {
            int entry = table[slot];
            if (entry == 0) return -1;
            if ((entry & 0xFFFF0000) == tag) {
                int idx = (entry & 0xFFFF) - 1;
                if (key.equals(skeletonForLevel(level, spokenWord(s, idx)))) return idx;
            }
            slot = (slot + 1) & mask;
        }
    }

    private static boolean insertSkeleton(
            int[] table, byte[] spokenBlob, int[] spokenOffsets, int level, String key, int spokenIdx) {
        if (key == null || key.isEmpty()) return false;
        int hash = fnv1a32Utf8(key), tag = hash & 0xFFFF0000, mask = table.length - 1, slot = hash & mask;
        while (true) {
            int entry = table[slot];
            if (entry == 0) { table[slot] = tag | (spokenIdx + 1); return true; }
            if ((entry & 0xFFFF0000) == tag) {
                int existingIdx = (entry & 0xFFFF) - 1;
                int start = spokenOffsets[existingIdx];
                String existingWord = new String(
                        spokenBlob, start, spokenOffsets[existingIdx + 1] - start, StandardCharsets.UTF_8);
                if (key.equals(skeletonForLevel(level, existingWord))) return false;
            }
            slot = (slot + 1) & mask;
        }
    }

    private static int[] rehashSkeletonTable(int[] oldTable, byte[] spokenBlob, int[] spokenOffsets, int level) {
        int newCap = oldTable.length << 1;
        int[] next = new int[newCap];
        int mask = newCap - 1;
        for (int entry : oldTable) {
            if (entry == 0) continue;
            int idx = (entry & 0xFFFF) - 1;
            int start = spokenOffsets[idx];
            String w = new String(spokenBlob, start, spokenOffsets[idx + 1] - start, StandardCharsets.UTF_8);
            int slot = fnv1a32Utf8(skeletonForLevel(level, w)) & mask;
            while (next[slot] != 0) slot = (slot + 1) & mask;
            next[slot] = entry;
        }
        return next;
    }

    private static void insertTopSpoken(int[] table, byte[] spokenBlob, int[] spokenOffsets, int spokenIdx) {
        int start = spokenOffsets[spokenIdx], len = spokenOffsets[spokenIdx + 1] - start;
        int mask = table.length - 1;
        int slot = GboardRamblerLoanRepair.fnv1a32Bytes(spokenBlob, start, len) & mask;
        while (true) {
            int existing = table[slot];
            if (existing < 0) { table[slot] = spokenIdx; return; }
            int eStart = spokenOffsets[existing];
            if (spokenOffsets[existing + 1] - eStart == len
                    && GboardRamblerLoanRepair.bytesEqual(spokenBlob, eStart, spokenBlob, start, len)) return;
            slot = (slot + 1) & mask;
        }
    }

    private static byte[] scratchFor(String s) {
        int maxBytes = s.length() * 3 + 4;
        byte[] buf = UTF8_SCRATCH.get();
        return buf.length < maxBytes ? new byte[maxBytes] : buf;
    }

    private static int lookupTopSpokenRank(Snapshot s, String word) {
        int[] table = s.topSpokenTable;
        if (table == null || table.length == 0 || word == null || word.isEmpty()) return -1;
        byte[] buf = scratchFor(word);
        int len = appendUtf8(buf, 0, word);
        int mask = table.length - 1;
        int slot = GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, len) & mask;
        while (true) {
            int idx = table[slot];
            if (idx < 0) return -1;
            int start = s.spokenOffsets[idx];
            if (s.spokenOffsets[idx + 1] - start == len
                    && GboardRamblerLoanRepair.bytesEqual(s.spokenBlob, start, buf, 0, len)) return idx;
            slot = (slot + 1) & mask;
        }
    }

    private static int fnv1a32Utf8(String s) {
        byte[] buf = scratchFor(s);
        return GboardRamblerLoanRepair.fnv1a32Bytes(buf, 0, appendUtf8(buf, 0, s));
    }

    private static boolean hasIllegalMatraAfterDeadChar(String w) {
        for (int i = 1; i < w.length(); i++) {
            char c = w.charAt(i);
            if ((c >= '\u09be' && c <= '\u09cc') || c == '\u09d7') {
                char prev = w.charAt(i - 1);
                if (prev == '\u09ce' || prev == '\u0982' || prev == '\u0983') return true;
            }
        }
        return false;
    }

    private static boolean containsWord(Snapshot s, String word) {
        return binarySearchValid(s, word, false);
    }

    /** Returns true iff any word in the 150K lexicon starts with {@code prefix}. */
    static boolean hasPrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) return false;
        Snapshot s = ensureSnapshotNonBlocking();
        return s != null && s.validCount > 0 && binarySearchValid(s, prefix, true);
    }

    private static boolean binarySearchValid(Snapshot s, String text, boolean prefix) {
        if (text == null || text.isEmpty()) return false;
        byte[] key = scratchFor(text);
        int keyLen = appendUtf8(key, 0, text);
        int lo = 0, hi = s.validCount - 1;
        byte[] blob = s.validBlob;
        int[] offsets = s.validOffsets;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int start = offsets[mid], len = offsets[mid + 1] - start;
            int cmp = compareUnsigned(blob, start, len, key, keyLen, prefix);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return true;
        }
        return false;
    }

    private static int compareUnsigned(byte[] a, int aOff, int aLen, byte[] b, int bLen, boolean prefix) {
        int min = Math.min(aLen, bLen);
        for (int i = 0; i < min; i++) {
            int diff = (a[aOff + i] & 0xFF) - (b[i] & 0xFF);
            if (diff != 0) return diff;
        }
        return prefix ? (aLen >= bLen ? 0 : -1) : (aLen - bLen);
    }

    /** Level-1 Strict Homophone Skeleton: শ/স/ষ, ন/ণ, ি/ী, ু/ূ, য/জ, ড়/ঢ়/র, ৎ/ত, ং/ঙ, ঁ. */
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
        if (!needsMap) return w;
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = w.charAt(i);
            if (i + 1 < n && w.charAt(i + 1) == '\u09bc') {
                if (c == '\u09a1' || c == '\u09a2') { sb.append('\u09b0'); i++; continue; }
                if (c == '\u09af') { sb.append('\u09df'); i++; continue; }
            }
            switch (c) {
                case '\u09b6', '\u09b7' -> sb.append('\u09b8');
                case '\u09a3' -> sb.append('\u09a8');
                case '\u09c0' -> sb.append('\u09bf');
                case '\u0988' -> sb.append('\u0987');
                case '\u09c2' -> sb.append('\u09c1');
                case '\u098a' -> sb.append('\u0989');
                case '\u09af' -> sb.append('\u099c');
                case '\u09dc', '\u09dd' -> sb.append('\u09b0');
                case '\u09ce' -> sb.append('\u09a4');
                case '\u0999' -> sb.append('\u0982');
                case '\u0981' -> {}
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Level-2 Aspiration, Jofola (ব্য↔বে) &amp; Geminate Skeleton. */
    static String skeleton2(String w) {
        int rawLen = w.length();
        StringBuilder pre = new StringBuilder(rawLen);
        for (int i = 0; i < rawLen; i++) {
            char c = w.charAt(i);
            if (i + 2 < rawLen && w.charAt(i + 1) == '\u09cd' && w.charAt(i + 2) == '\u09af'
                    && (i + 3 >= rawLen || w.charAt(i + 3) != '\u09bc')) {
                pre.append(c);
                if (i + 3 >= rawLen || w.charAt(i + 3) != '\u09be') pre.append('\u09c7');
                i += 2;
                continue;
            }
            pre.append(c);
        }
        String s1 = skeleton1(pre.toString());
        int n = s1.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = foldAspiration(s1.charAt(i));
            if (i + 2 < n && s1.charAt(i + 1) == '\u09cd' && c == foldAspiration(s1.charAt(i + 2))) {
                sb.append(c);
                i += 2;
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static char foldAspiration(char c) {
        return switch (c) {
            case '\u099d' -> '\u099c'; case '\u09ad' -> '\u09ac';
            case '\u0996' -> '\u0995'; case '\u0998' -> '\u0997';
            case '\u09a5' -> '\u09a4'; case '\u09a7' -> '\u09a6';
            case '\u099b' -> '\u099a'; case '\u09ab' -> '\u09aa';
            case '\u09a0' -> '\u099f'; case '\u09a2' -> '\u09a1';
            default -> c;
        };
    }

    /** Level-3 Romanized-Banglish Repair Skeleton: dental<->retroflex, initial আ<->অ, diphthongs, hasanta. */
    static String skeleton3(String w) {
        String s2 = skeleton2(w);
        int n = s2.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s2.charAt(i);
            if (c == '\u09cd') continue;
            char mapped;
            if (i == 0 && c == '\u0986') mapped = '\u0985';
            else if (c == '\u09a8' && i + 1 < n && s2.charAt(i + 1) == '\u09b8') mapped = '\u0982';
            else if (c == '\u099f' || c == '\u09a0' || c == '\u09a5') mapped = '\u09a4';
            else if (c == '\u09a1' || c == '\u09a2' || c == '\u09a7') mapped = '\u09a6';
            else if (c == '\u09c8') mapped = '\u0987';
            else if (c == '\u09cc') mapped = '\u0989';
            else mapped = c;
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) == mapped && mapped >= '\u0995' && mapped <= '\u09b9') {
                continue;
            }
            sb.append(mapped);
        }
        return sb.toString();
    }

    /** Level-4 Vowel-Tolerant Skeleton: strips া, ো, ু on top of skeleton3. */
    static String skeleton4(String w) {
        String s3 = skeleton3(w);
        StringBuilder sb = new StringBuilder(s3.length());
        for (int i = 0; i < s3.length(); i++) {
            char c = s3.charAt(i);
            if (c != '\u09be' && c != '\u09cb' && c != '\u09c1') sb.append(c);
        }
        return sb.toString();
    }

    /** Fast banded Levenshtein check returning true iff edit distance(a, b) <= maxDist. */
    static boolean editDistanceAtMost(String a, String b, int maxDist) {
        int la = a.length(), lb = b.length();
        if (Math.abs(la - lb) > maxDist) return false;
        int[] prev = new int[lb + 1], curr = new int[lb + 1];
        for (int j = 0; j <= lb; j++) prev[j] = j;
        for (int i = 1; i <= la; i++) {
            curr[0] = i;
            int rowMin = i;
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= lb; j++) {
                int v = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + (ca == b.charAt(j - 1) ? 0 : 1));
                curr[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (rowMin > maxDist) return false;
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[lb] <= maxDist;
    }

    static int appendUtf8(byte[] buf, int pos, String s) {
        return GboardRamblerPayloadCodec.appendUtf8(buf, pos, s);
    }
}

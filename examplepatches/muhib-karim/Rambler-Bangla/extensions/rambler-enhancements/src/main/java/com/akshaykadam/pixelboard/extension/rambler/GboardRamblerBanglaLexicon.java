package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.MappedByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.zip.GZIPInputStream;

/** Full-language offline Bengali orthography &amp; phonetic-skeleton spell-correction engine backed by 150,887 authoritative Bengali words and 31,853 frequency-ranked spoken entries. */
public final class GboardRamblerBanglaLexicon {
    private static final String[] SUFFIXES = {
        "গুলোতে", "গুলোই", "গুলোর", "গুলোকে", "গুলোও", "গুলাতে", "গুলাই", "গুলার", "গুলাও", "গুলো", "গুলা",
        "টুকু", "তুকু", "ভাবেই", "ভাবে", "দেরকে", "দেরই", "দেরও", "দের", "টাকে", "টাতে", "টার", "টায়", "টাও", "টাই",
        "টিকে", "টিতে", "টির", "টিও", "টিই", "মতো", "মত", "টা", "টি", "কেও", "কেই", "তেও", "তেই", "কে", "তে", "এর", "ের", "রা", "ই", "ও", "ে", "য়", "র"
    };
    private static final String[] PROTECT_SUFFIXES = {
        "গুলোতে", "গুলোই", "গুলোর", "গুলোকে", "গুলাতে", "গুলাই", "গুলার", "গুলো", "গুলা", "টুকু", "দেরকে", "দেরই", "দের",
        "টাকে", "টাতে", "টার", "টাও", "টাই", "টায়", "টিকে", "টিতে", "টির", "টিও", "টিই", "টা", "টি", "কেও", "কেই", "তেও", "তেই",
        "\u09af\u09bc\u09c7\u09b0", "\u09af\u09bc\u09c7", "তম", "বার", "জন", "কে", "তে", "এর", "ের", "ে", "য়", "রা", "ই", "ও"
    };
    private static final String[] COLLOQUIAL_VERB_ENDINGS = {
        "তেসিলাম", "তেছিলাম", "তেশিলাম", "তেছিলাম", "তেচিলাম", "তেছিলাম", "তেসিলা", "তেছিলা", "তেশিলা", "তেছিলা", "তেসিলো", "তেছিলো", "তেশিলো", "তেছিলো",
        "তেসিল", "তেছিল", "তেশিল", "তেছিল", "তেসেন", "তেছেন", "তেশেন", "তেছেন", "তেসি", "তেছি", "তেশি", "তেছি", "তেচি", "তেছি", "তেসে", "তেছে",
        "তেশে", "তেছে", "তেচে", "তেছে", "তেসো", "তেছো", "তেশো", "তেছো", "তেচো", "তেছো", "তাসি", "তাছি", "তাসে", "তাছে", "তাচি", "তাছি", "তাচে", "তাছে"
    };
    private static final String[] SHORT_COLLOQUIAL_VERB_ENDINGS = {
        "সিলাম", "ছিলাম", "চিলাম", "ছিলাম", "সিলা", "ছিলা", "চিলা", "ছিলা", "সিলো", "ছিলো", "চিলো", "ছিলো", "সিল", "ছিল", "চিল", "ছিল",
        "সেন", "ছেন", "চেন", "ছেন", "সি", "ছি", "চি", "ছি", "সে", "ছে", "চে", "ছে", "সো", "ছো", "চো", "ছো"
    };
    private static final String[] GENITIVE_TA_TO_TTA = {"তাকে", "টাকে", "তাতে", "টাতে", "তার", "টার", "তাও", "টাও", "তাই", "টাই", "তা", "টা"};
    private static final String[] NASAL_CONJUNCT_PAIRS = {
        "\u09a8\u0997", "\u0999\u09cd\u0997", "\u09a8\u09cd\u0997", "\u0999\u09cd\u0997", "\u0982\u0997", "\u0999\u09cd\u0997", "\u09a8\u0995", "\u0999\u09cd\u0995", "\u09a8\u09cd\u0995", "\u0999\u09cd\u0995",
        "\u0982\u0995", "\u0999\u09cd\u0995", "\u09a8\u0996", "\u0999\u09cd\u0996", "\u09a8\u09cd\u0996", "\u0999\u09cd\u0996", "\u0982\u0996", "\u0999\u09cd\u0996", "\u09a8\u0998", "\u0999\u09cd\u0998",
        "\u09a8\u09cd\u0998", "\u0999\u09cd\u0998", "\u0982\u0998", "\u0999\u09cd\u0998", "\u09a8\u099a", "\u099e\u09cd\u099a", "\u09a8\u09cd\u099a", "\u099e\u09cd\u099a", "\u09a8\u099b", "\u099e\u09cd\u099b",
        "\u09a8\u09cd\u099b", "\u099e\u09cd\u099b", "\u09a8\u099c", "\u099e\u09cd\u099c", "\u09a8\u09cd\u099c", "\u099e\u09cd\u099c", "\u09a8\u099d", "\u099e\u09cd\u099d", "\u09a8\u09cd\u099d", "\u099e\u09cd\u099d"
    };
    private static final String BN_CONS_LIST = "\u0995\u0996\u0997\u0998\u0999\u099a\u099b\u099c\u099d\u099e\u099f\u09a0\u09a1\u09a2\u09a3\u09a4\u09a5\u09a6\u09a7\u09a8\u09aa\u09ab\u09ac\u09ad\u09ae\u09af\u09b0\u09b2\u09b6\u09b7\u09b8\u09b9\u09dc\u09dd\u09df";
    private static final String ASP_PAIRS = "\u0995\u0996\u0997\u0998\u099a\u099b\u099c\u099d\u099f\u09a0\u09a1\u09a2\u09a4\u09a5\u09a6\u09a7\u09aa\u09ab\u09ac\u09ad";
    private static final String[] R_NUKTA_REPS = {"\u09a1\u09bc", "\u09a2\u09bc"};
    private static final int TOP_SPOKEN_LIMIT = 5000, MAX_INDEXED_SPOKEN = 65534, MAX_CORRECT_WORD_LEN = 48, LEX_CACHE_MAGIC = 0x52424C58, LEX_CACHE_VERSION = 1;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;
    private static final int[] SKEL_INIT_CAPS = {65536, 32768, 32768, 16384}, SKEL_SPOKEN_LIMITS = {MAX_INDEXED_SPOKEN, 22000, 25000, 10000};
    private static final String LEX_CACHE_FILE = "rblex_idx_v1.bin";
    private static final class Snapshot {
        final byte[] validBlob, spokenBlob; final int[] validOffsets, spokenOffsets, l1Table, l2Table, l3Table, l4Table, topSpokenTable; final int validCount, spokenCount;
        Snapshot(byte[] vb, int[] vo, int vc, byte[] sb, int[] so, int sc, int[] l1, int[] l2, int[] l3, int[] l4, int[] ts) {
            validBlob = vb; validOffsets = vo; validCount = vc; spokenBlob = sb; spokenOffsets = so; spokenCount = sc; l1Table = l1; l2Table = l2; l3Table = l3; l4Table = l4; topSpokenTable = ts;
        }
    }

    private static volatile Snapshot snapshot; private static volatile boolean loading; private static volatile long lastLoadFailureMs, loadMs = -1L;
    private static volatile CountDownLatch READY = new CountDownLatch(1);
    private static final Object LOAD_LOCK = new Object(); private static final ThreadLocal<Boolean> COLD_WAITED = new ThreadLocal<>();
    private GboardRamblerBanglaLexicon() {}

    private static boolean beginLoad(boolean async) {
        if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return false;
        synchronized (GboardRamblerBanglaLexicon.class) {
            if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return false;
            if (READY.getCount() == 0L) READY = new CountDownLatch(1);
            loading = true;
        }
        if (async) spawnDaemon("rambler-bn-lexicon", GboardRamblerBanglaLexicon::loadNow, () -> {
            synchronized (GboardRamblerBanglaLexicon.class) { loading = false; lastLoadFailureMs = System.currentTimeMillis(); READY.countDown(); }
        });
        else loadNow();
        return true;
    }

    /** Starts one-time background decompression &amp; indexing; never throws. */
    public static void preload() { beginLoad(true); }

    static void resetColdWaitForVoice() { COLD_WAITED.remove(); GboardRamblerBanglaLM.resetColdWaitForVoice(); }

    /** Returns the loaded snapshot, waiting at most once within the shared 150ms voice cold-start budget. */
    static Snapshot ensureSnapshotNonBlocking() {
        Snapshot s = snapshot; if (s != null) return s;
        preload(); if ((s = snapshot) != null) return s;
        if (loading) { awaitColdWaitOnce(READY, COLD_WAITED); s = snapshot; }
        return s;
    }

    /** Deterministic blocking loader for JVM unit tests only (never called on voice commit thread). */
    public static int loadBlockingForTesting() { loadNow(); Snapshot s = snapshot; return s == null ? 0 : s.validCount; }
    public static int validWordCount() { Snapshot s = snapshot; if (s == null) { loadNow(); s = snapshot; } return s == null ? 0 : s.validCount; }
    static int loadedValidWordCount() { Snapshot s = snapshot; return s == null ? -1 : s.validCount; }
    public static long getLoadMs() { return loadMs; }
    public static boolean isValid(String word) { return checkValidWord(word, false); }
    /** Returns true if {@code word} is directly in the 150k lexicon OR a valid stem + compatible Bengali suffix. */
    public static boolean isKnownOrInflected(String word) { return checkValidWord(word, true); }

    private static boolean checkValidWord(String word, boolean allowInflect) {
        if (word == null || word.length() < 2 || hasIllegalMatraAfterDeadChar(word)) return false;
        Snapshot s = ensureSnapshotNonBlocking(); return s != null && s.validCount > 0 && (containsWord(s, word) || (allowInflect && hasValidStemAndSuffix(s, word)));
    }

    /** Repairs an OOV Bengali word using the spoken+core lexicon, phonetic-skeleton snap, and suffix stripping. */
    public static String correctWord(String word) {
        if (word == null || word.length() < 2 || word.length() > MAX_CORRECT_WORD_LEN) return word;
        Snapshot s = ensureSnapshotNonBlocking(); if (s == null || s.validCount == 0) return word;
        String direct = correctNoSuffix(s, word, true); if (!direct.equals(word)) return direct;
        if (containsWord(s, word) || hasValidStemAndSuffix(s, word)) return word;
        for (String suf : SUFFIXES) {
            if (word.length() <= suf.length() + 1 || !word.endsWith(suf)) continue;
            String stem = word.substring(0, word.length() - suf.length()), outSuf = "তুকু".equals(suf) ? "টুকু" : suf, fixed = correctNoSuffix(s, stem, false);
            if ((!fixed.equals(stem) || ("তুকু".equals(suf) && containsWord(s, stem))) && isSuffixCompatible(fixed, outSuf)) return fixed + outSuf;
        }
        return word;
    }

    static boolean isSuffixCompatible(String stem, String suf) {
        if (stem.isEmpty()) return false; char last = stem.charAt(stem.length() - 1); if (last == '\u09cd' || last == '\u0981') return false;
        boolean vowelEnd = ((last >= '\u09be' && last <= '\u09cc') || last == '\u09d7') || (last >= '\u0985' && last <= '\u0994');
        if ("\u09c7\u09b0".equals(suf) || "\u09c7".equals(suf)) return !vowelEnd && last != '\u09ce' && last != '\u0982' && last != '\u0983';
        if ("\u09af\u09bc\u09c7\u09b0".equals(suf) || "\u09af\u09bc\u09c7".equals(suf)) return last == '\u0982' || vowelEnd;
        return (!"\u09af\u09bc".equals(suf) && !"\u09b0".equals(suf)) || vowelEnd;
    }

    private static boolean hasValidStemAndSuffix(Snapshot s, String word) {
        for (String suf : PROTECT_SUFFIXES) {
            if (word.length() <= suf.length() + 1 || !word.endsWith(suf)) continue;
            String stem = word.substring(0, word.length() - suf.length()); if (!isSuffixCompatible(stem, suf)) continue;
            if (containsWord(s, stem) || (("\u09c7\u09b0".equals(suf) || "\u09c7".equals(suf)) && stem.charAt(stem.length() - 1) == '\u09a4' && containsWord(s, stem.substring(0, stem.length() - 1) + '\u09ce'))) return true;
        }
        return false;
    }

    private static String correctNoSuffix(Snapshot s, String word, boolean allowStemGuard) {
        if (word.length() < 2) return word;
        String clean = fixIllegalJofola(word), hit; if (containsWord(s, clean)) return clean;
        if ((hit = repairGeminateYaToJofolaInValid(s, clean)) != null) return hit;
        if (clean.contains("\u09cd\u09af\u09be")) {
            if ((hit = matchValidOrSameLenL1(s, clean.replace("\u09cd\u09af\u09be", "\u09cd\u09af"))) != null) return hit;
            for (int f = 0, idx; (idx = clean.indexOf("\u09cd\u09af\u09be", f)) >= 0; f = idx + 3)
                if ((hit = matchValidOrSameLenL1(s, clean.substring(0, idx + 2) + clean.substring(idx + 3))) != null) return hit;
        }
        if (clean.contains("\u09bf\u0986")) {
            String cand = clean.replace("\u09bf\u0986", "\u09bf\u09af\u09bc\u09be");
            if (containsWord(s, cand)) return cand;
        }
        if (clean.contains("চছ")) { String cand = clean.replace("চছ", "চ্ছ"); if (containsWord(s, cand)) return cand; clean = cand; }
        else if (clean.contains("চচ")) { String cand = clean.replace("চচ", "চ্চ"); if (containsWord(s, cand)) return cand; }
        for (int i = 0; i < NASAL_CONJUNCT_PAIRS.length; i += 2) if (clean.contains(NASAL_CONJUNCT_PAIRS[i])) {
            String cand = clean.replace(NASAL_CONJUNCT_PAIRS[i], NASAL_CONJUNCT_PAIRS[i + 1]); if (containsWord(s, cand)) return cand;
        }
        String nggaForm = (clean.contains("\u09a8\u0997") || clean.contains("\u09a8\u09cd\u0997")) ? clean.replace("\u09a8\u09cd\u0997", "\u0999\u09cd\u0997").replace("\u09a8\u0997", "\u0999\u09cd\u0997") : null;
        for (int i = 0; i < COLLOQUIAL_VERB_ENDINGS.length; i += 2) {
            String bad = COLLOQUIAL_VERB_ENDINGS[i], rep = COLLOQUIAL_VERB_ENDINGS[i + 1];
            if (clean.length() > bad.length() + 1 && clean.endsWith(bad)) {
                String stem = clean.substring(0, clean.length() - bad.length()), cand = stem + rep;
                if (containsWord(s, cand)) return cand;
                if (containsWord(s, stem + "তে") || containsWord(s, stem + "ে")) clean = cand;
                break;
            }
        }
        for (int i = 0; i < SHORT_COLLOQUIAL_VERB_ENDINGS.length; i += 2) {
            String bad = SHORT_COLLOQUIAL_VERB_ENDINGS[i], rep = SHORT_COLLOQUIAL_VERB_ENDINGS[i + 1];
            if (clean.length() <= bad.length() + 1 || !clean.endsWith(bad)) continue;
            String stem = clean.substring(0, clean.length() - bad.length()), cand = stem + rep;
            if (containsWord(s, cand)) return cand;
            if (stem.length() >= 2 && containsWord(s, stem + "\u099a\u09cd" + rep)) return stem + "\u099a\u09cd" + rep;
            String c2 = lookupSkeletonWord(s, 2, skeleton2(cand));
            if (c2 != null && c2.endsWith(rep) && Math.abs(c2.length() - cand.length()) <= 1 && editDistanceAtMost(skeleton1(cand), skeleton1(c2), 1)) return c2;
        }
        for (int i = 0; i < GENITIVE_TA_TO_TTA.length; i += 2) {
            String bad = GENITIVE_TA_TO_TTA[i], rep = GENITIVE_TA_TO_TTA[i + 1];
            if (clean.length() <= bad.length() + 1 || !clean.endsWith(bad)) continue;
            String stem = clean.substring(0, clean.length() - bad.length());
            if (stem.length() >= 3 && stem.endsWith("\u09c7\u09b0") && containsWord(s, stem)) return stem + rep;
            if (!containsWord(s, stem + "\u09a4\u09be")) {
                boolean isBareTa = "\u09a4\u09be".equals(bad);
                if (isBareTa && (containsWord(s, stem + "\u09a4\u09be\u09ae") || containsWord(s, stem + "\u09a4\u09c7\u09a8"))) return clean;
                String target = stem + rep; if (containsWord(s, target) || (!isBareTa && containsWord(s, stem + "\u099f\u09be"))) return target;
            }
        }
        if (clean.length() >= 3 && clean.charAt(clean.length() - 1) == '\u09c8') { String cand = clean.substring(0, clean.length() - 1) + '\u0987'; if (containsWord(s, cand)) return cand; }
        if (clean.length() >= 3 && clean.charAt(clean.length() - 1) == '\u09cb') {
            String stripped = clean.substring(0, clean.length() - 1);
            if (clean.length() >= 4 && clean.charAt(clean.length() - 3) == '\u09cd' && clean.charAt(clean.length() - 2) == '\u09b0') {
                if (containsWord(s, stripped)) return stripped;
                if ((hit = lookupSkeletonWord(s, 1, skeleton1(stripped))) != null) return hit;
                if ((hit = repairSingleHomophoneInValid(s, stripped)) != null) return hit;
            } else if (containsWord(s, stripped)) return clean;
        }
        String k1 = skeleton1(clean); int cand1Idx = lookupSkeletonIndex(s, 1, k1); String cand1 = cand1Idx >= 0 ? spokenWord(s, cand1Idx) : null;
        if (cand1Idx >= 0 && cand1Idx < 1500) return cand1;
        if ((hit = repairSingleVoicingInSpoken(s, clean, 600)) != null) return hit;
        if (cand1 != null) return cand1;
        if ((hit = repairSingleHomophoneInValid(s, clean)) != null) return hit;
        if (allowStemGuard && hasValidStemAndSuffix(s, clean)) return clean;
        if ((hit = repairSingleVoicingInSpoken(s, clean, 5000)) != null) return hit;
        if (clean.length() >= 3) {
            for (int i = 0, n = clean.length(); i + 1 < n; i++) if (isBengaliConsonant(clean.charAt(i)) && isBengaliConsonant(clean.charAt(i + 1))) {
                String c = clean.substring(0, i + 1) + '\u09cd' + clean.substring(i + 1); if (containsWord(s, c)) return c;
            }
            if ((hit = repairMedialIndependentVowelInValid(s, clean)) == null && nggaForm != null) hit = repairMedialIndependentVowelInValid(s, nggaForm);
            if (hit != null) return hit;
            if ((hit = repairRomanizedAakarInValid(s, clean)) == null && nggaForm != null) hit = repairRomanizedAakarInValid(s, nggaForm);
            if (hit != null) return hit;
            if ((hit = repairSingleAspirationInValid(s, clean)) != null) return hit;
            if (clean.endsWith("\u09a8\u09cb")) {
                String cand = clean.substring(0, clean.length() - 2) + "\u09a8\u09cd\u09af";
                if (containsWord(s, cand)) return cand;
                if ((hit = repairSingleHomophoneInValid(s, cand)) != null) return hit;
            }
            if ((hit = repairConjunctOmissionInValid(s, clean)) != null) return hit;
            if (clean.length() == 4 && isBengaliConsonant(clean.charAt(0)) && isBengaliConsonant(clean.charAt(1)) && clean.charAt(1) != '\u09bc') {
                String h4 = matchValidOrSameLenL1(s, clean.substring(0, 1) + '\u09cb' + clean.substring(1)); if (h4 != null && !containsWord(s, clean.substring(0, 1) + '\u09cb' + clean.substring(1))) return h4;
            }
            String cand2 = lookupSkeletonWord(s, 2, skeleton2(clean));
            if (cand2 != null && Math.abs(cand2.length() - clean.length()) <= 2 && editDistanceAtMost(k1, skeleton1(cand2), 2)) return cand2;
            String k3 = skeleton3(clean), cand3 = lookupSkeletonWord(s, 3, k3);
            if (cand3 != null && Math.abs(cand3.length() - clean.length()) <= 2 && editDistanceAtMost(k1, skeleton1(cand3), 2)) return cand3;
            String cand4 = clean.length() >= 5 ? lookupSkeletonWord(s, 4, skeleton4(clean)) : null;
            if (cand4 != null && Math.abs(cand4.length() - clean.length()) <= 2 && editDistanceAtMost(k3, skeleton3(cand4), 1)) return cand4;
        }
        return clean;
    }

    /**
     * Repairs malformed geminate+ya clusters (e.g., স্সয়া/স্সযা/সমশ্শয়া → সমস্যা), extra
     * gemination before yophola (কল্ল্যাণ → কল্যাণ), and non-geminate C+য় (সমসয়া → সমস্যা)
     * only when the repaired word exists in the authoritative valid lexicon.
     */
    private static boolean isSibilant(char c) { return c == '\u09b8' || c == '\u09b6' || c == '\u09b7'; }
    private static boolean isSameOrSibilantPair(char a, char b) { return a == b || (isSibilant(a) && isSibilant(b)); }

    private static String repairGeminateYaToJofolaInValid(Snapshot s, String word) {
        if (word == null || word.length() < 4) return null;
        int n = word.length();
        if (word.indexOf('\u09cd') >= 0) {
            for (int i = 0; i + 3 < n; i++) {
                char c1 = word.charAt(i), c2 = word.charAt(i + 2);
                if (word.charAt(i + 1) != '\u09cd' || !isSameOrSibilantPair(c1, c2)) continue;
                int ya = i + 3, end = -1;
                if (ya + 1 < n && word.charAt(ya) == '\u09af' && word.charAt(ya + 1) == '\u09bc') end = ya + 2;
                else if (word.charAt(ya) == '\u09df' || word.charAt(ya) == '\u09af') end = ya + 1;
                else if (ya + 1 < n && word.charAt(ya) == '\u09cd' && word.charAt(ya + 1) == '\u09af') end = ya + 2;
                if (end < 0) continue;
                String candidate = word.substring(0, i) + c1 + "\u09cd\u09af" + word.substring(end);
                if (containsWord(s, candidate)) return candidate;
                String homophone = repairSingleHomophoneInValid(s, candidate);
                if (homophone != null) return homophone;
            }
        }
        if (!hasValidStemAndSuffix(s, word)) {
            for (int i = 0; i + 1 < n; i++) {
                char c = word.charAt(i);
                if (!isBnConsonant(c) || (i > 0 && word.charAt(i - 1) == '\u09cd')) continue;
                int end = -1;
                if (i + 2 < n && word.charAt(i + 1) == '\u09af' && word.charAt(i + 2) == '\u09bc') end = i + 3;
                else if (word.charAt(i + 1) == '\u09df') end = i + 2;
                if (end < 0) continue;
                String candidate = word.substring(0, i) + c + "\u09cd\u09af" + word.substring(end);
                if (containsWord(s, candidate)) return candidate;
            }
        }
        return null;
    }

    private static String repairSingleHomophoneInValid(Snapshot s, String word) {
        int n = word.length(); char[] buf = word.toCharArray();
        for (int i = 0; i < n; i++) {
            char orig = buf[i];
            if (i + 1 < n && buf[i + 1] == '\u09bc' && (orig == '\u09a1' || orig == '\u09a2')) {
                String p = word.substring(0, i), t = word.substring(i + 2), c1 = p + "\u09b0" + t, c2 = p + (orig == '\u09a1' ? "\u09a2\u09bc" : "\u09a1\u09bc") + t;
                if (containsWord(s, c1)) return c1; if (containsWord(s, c2)) return c2;
                i++; continue;
            }
            if (orig == '\u09b0') { String p = word.substring(0, i), t = word.substring(i + 1); for (String r : R_NUKTA_REPS) if (containsWord(s, p + r + t)) return p + r + t; continue; }
            String alts = switch (orig) {
                case '\u09b6' -> "\u09b8\u09b7"; case '\u09b8' -> "\u09b6\u09b7"; case '\u09b7' -> "\u09b6\u09b8";
                case '\u09a8' -> "\u09a3"; case '\u09a3' -> "\u09a8"; case '\u09bf' -> "\u09c0"; case '\u09c0' -> "\u09bf";
                case '\u09c1' -> "\u09c2"; case '\u09c2' -> "\u09c1"; case '\u099c' -> "\u09af"; case '\u09af' -> "\u099c";
                case '\u09a4' -> "\u09ce"; case '\u09ce' -> "\u09a4"; default -> null;
            };
            if (alts == null) continue;
            for (int k = 0; k < alts.length(); k++) { buf[i] = alts.charAt(k); String cand = new String(buf); if (!hasIllegalMatraAfterDeadChar(cand) && containsWord(s, cand)) return cand; }
            buf[i] = orig;
        }
        return null;
    }

    private static String repairSingleVoicingInSpoken(Snapshot s, String word, int maxRank) {
        int n = word.length(), bestRank = maxRank; if (n < 3 || s.topSpokenTable == null || s.topSpokenTable.length == 0 || GboardRamblerLoanSpell.isKnownLoanOutput(word)) return null;
        char[] buf = word.toCharArray(); String best = null;
        for (int i = 0; i < n; i++) {
            char orig = buf[i];
            String alts = switch (orig) { case '\u099c' -> "\u09b8\u09b6\u09b7\u099b"; case '\u09b8', '\u09b6' -> "\u099c\u099b"; case '\u09b7' -> "\u099c"; case '\u099b' -> "\u09b8\u099c"; default -> null; };
            if (alts == null) continue;
            for (int k = 0; k < alts.length(); k++) {
                buf[i] = alts.charAt(k); int rank = probeUtf8Table(new String(buf), s.spokenBlob, s.spokenOffsets, 1, 0, s.topSpokenTable);
                if (rank >= 0 && rank < bestRank) { bestRank = rank; best = new String(buf); }
            }
            buf[i] = orig;
        }
        return best;
    }

    private static String repairMedialIndependentVowelInValid(Snapshot s, String word) {
        int n = word.length(); char[] buf = null;
        for (int i = 1; i < n; i++) {
            if (!isBengaliConsonant(word.charAt(i - 1))) continue;
            char c = word.charAt(i); String sign = c == '\u0985' ? "" : (c == '\u0986' ? "\u09be" : null); if (sign == null) continue;
            String signed = word.substring(0, i) + sign + word.substring(i + 1); if (containsWord(s, signed)) return signed;
            if (n >= 5) {
                if (buf == null) buf = word.toCharArray();
                String unique = null; int hits = 0;
                for (int k = 0; k < BN_CONS_LIST.length(); k++) { buf[i] = BN_CONS_LIST.charAt(k); String cand = new String(buf); if (containsWord(s, cand)) { unique = cand; if (++hits > 1) break; } }
                buf[i] = c; if (hits == 1) return unique;
            }
        }
        return null;
    }

    private static String repairSingleAspirationInValid(Snapshot s, String word) {
        int n = word.length(); if (n < 4) return null;
        char[] buf = word.toCharArray(); String unique = null; int hits = 0;
        for (int i = 0; i < n; i++) {
            char orig = buf[i]; int idx = ASP_PAIRS.indexOf(orig); if (idx < 0) continue;
            buf[i] = ASP_PAIRS.charAt(idx ^ 1); String cand = new String(buf);
            if (containsWord(s, cand)) { unique = cand; if (++hits > 1) return null; }
            buf[i] = orig;
        }
        return hits == 1 ? unique : null;
    }

    private static String repairConjunctOmissionInValid(Snapshot s, String word) {
        if (word.contains("\u09a4\u09cd\u09a4")) {
            String cand = word.replace("\u09a4\u09cd\u09a4", "\u09a4\u09cd\u09ac"); if (containsWord(s, cand)) return cand;
            String hit = lookupSkeletonWord(s, 1, skeleton1(cand));
            if (hit != null && Math.abs(hit.length() - cand.length()) <= 1 && editDistanceAtMost(skeleton1(cand), skeleton1(hit), 1)) return hit;
        }
        if (word.contains("\u09a8\u09cd\u09a8")) { String hit = matchValidOrSameLenL1(s, word.replace("\u09a8\u09cd\u09a8", "\u09a8\u09cd\u09af")); if (hit != null) return hit; }
        char c0 = word.charAt(0);
        if (word.length() >= 4 && (c0 == '\u09b8' || c0 == '\u09a6' || c0 == '\u09a4' || c0 == '\u09a8') && word.charAt(1) != '\u09cd' && word.charAt(1) != '\u09bc') {
            String initHit = matchValidOrSameLenL1(s, word.substring(0, 1) + "\u09cd\u09ac" + word.substring(1));
            if (initHit != null) return initHit;
        }
        return repairMedialGeminateConjunctInValid(s, word);
    }

    private static final String[] SIBILANT_BASES = {"\u09b8", "\u09b6", "\u09b7"};
    private static final char[] PHOLA_SECONDS = {'\u09af', '\u09ac', '\u09ae'};

    /** Repairs spoken geminate assimilations (e.g. সমস্সা→সমস্যা, বক্তব্ব→বক্তব্য, আত্তীয়→আত্মীয়, সাহাজ্জ→সাহায্য) on a unique lexicon hit. */
    private static String repairMedialGeminateConjunctInValid(Snapshot s, String word) {
        if (word == null || word.length() < 4 || word.indexOf('\u09cd') < 0) return null;
        String uniqueDirect = null, uniqueHomo = null;
        for (int i = 0, n = word.length(); i + 2 < n; i++) {
            char c1 = word.charAt(i), c2 = word.charAt(i + 2);
            if (word.charAt(i + 1) != '\u09cd' || !isSameOrSibilantPair(c1, c2)) continue;
            String prefix = word.substring(0, i), tail = word.substring(i + 3);
            int baseCount = isSibilant(c1) ? 3 : 1;
            for (int b = 0; b < baseCount; b++) {
                String base = baseCount == 3 ? SIBILANT_BASES[b] : String.valueOf(c1);
                for (char sec : PHOLA_SECONDS) {
                    String cand = prefix + base + '\u09cd' + sec + tail;
                    if (containsWord(s, cand)) {
                        if (uniqueDirect == null) uniqueDirect = cand;
                        else if (!uniqueDirect.equals(cand)) return null;
                    } else if (uniqueDirect == null) {
                        String h = repairSingleHomophoneInValid(s, cand);
                        if (h != null) {
                            if (uniqueHomo == null) uniqueHomo = h;
                            else if (!uniqueHomo.equals(h)) uniqueHomo = "";
                        }
                    }
                }
            }
            if (c1 == '\u099c' && c2 == '\u099c') {
                String cand = prefix + "\u09af\u09cd\u09af" + tail;
                if (containsWord(s, cand)) {
                    if (uniqueDirect == null) uniqueDirect = cand;
                    else if (!uniqueDirect.equals(cand)) return null;
                } else if (uniqueDirect == null) {
                    String h = repairSingleHomophoneInValid(s, cand);
                    if (h != null) {
                        if (uniqueHomo == null) uniqueHomo = h;
                        else if (!uniqueHomo.equals(h)) uniqueHomo = "";
                    }
                }
            }
        }
        if (uniqueDirect != null) return uniqueDirect;
        return (uniqueHomo != null && !uniqueHomo.isEmpty()) ? uniqueHomo : null;
    }

    private static String matchValidOrSameLenL1(Snapshot s, String cand) {
        if (containsWord(s, cand)) return cand;
        String hit = cand.length() >= 3 ? lookupSkeletonWord(s, 1, skeleton1(cand)) : null;
        return (hit != null && hit.length() == cand.length()) ? hit : null;
    }

    private static String repairRomanizedAakarInValid(Snapshot s, String word) {
        int n = word.length(), count = 0;
        if (n < 7 || word.contains("\u09cd\u09af\u09be") || word.contains("\u09cd\u099f") || word.contains("\u09cd\u09a1")) return null;
        int[] idxs = new int[4];
        for (int i = 0; i < n - 1; i++) {
            if (word.charAt(i) != '\u09be' || (i >= 2 && word.charAt(i - 2) == '\u09cd' && word.charAt(i - 1) == '\u09af')) continue;
            char nxt = word.charAt(i + 1);
            if (nxt == '\u0987' || nxt == '\u0989' || nxt == '\u0993' || nxt == '\u09df' || nxt == '\u09af' || (nxt == '\u09b0' && i + 2 < n && word.charAt(i + 2) == '\u09cd')) continue;
            if (count == 4) return null; else idxs[count++] = i;
        }
        if (count == 0) return null;
        String uniqueDrop = null; int dropHits = 0; StringBuilder sb = new StringBuilder(n);
        for (int mask = 1, total = 1 << count; mask < total; mask++) {
            sb.setLength(0);
            for (int j = 0; j < n; j++) { boolean skip = false; for (int b = 0; b < count; b++) if ((mask & (1 << b)) != 0 && idxs[b] == j) { skip = true; break; } if (!skip) sb.append(word.charAt(j)); }
            String cand = sb.toString(); if (containsWord(s, cand)) { uniqueDrop = cand; if (++dropHits > 1) return null; }
        }
        return dropHits == 1 ? uniqueDrop : null;
    }

    private static boolean isBengaliConsonant(char c) { return isBnConsonant(c) || c == '\u09bc'; }

    static String fixIllegalJofola(String text) {
        if (text == null || text.indexOf('\u09cd') < 0) return text;
        String out = text.indexOf("\u09cd\u09df") >= 0 ? text.replace("\u09cd\u09df", "\u09cd\u09af") : text;
        return out.indexOf("\u09cd\u09af\u09bc") >= 0 ? out.replace("\u09cd\u09af\u09bc", "\u09cd\u09af") : out;
    }

    static void loadQuietlyIfNeeded() { beginLoad(false); }

    private static final class DeltaValidDecoder {
        byte[] blob; int blobPos, maxCount, count, prevCharLen; int[] offsets; private byte[] prevUtf8 = new byte[256]; private int[] charToByte = new int[129];
        DeltaValidDecoder(int est) { blob = new byte[Math.max(65536, est * 23 + 32768)]; maxCount = est + 64; offsets = new int[maxCount + 1]; }
        void acceptLine(byte[] lineBuf, int lineLen) {
            int effLen = (lineLen > 0 && lineBuf[lineLen - 1] == '\r') ? (lineLen - 1) : lineLen; if (effLen <= 0) return;
            int lcp = (lineBuf[0] & 0xFF) - 33; if (lcp < 0 || lcp > prevCharLen) lcp = 0;
            int bpos = charToByte[lcp], clen = lcp, sufBytes = effLen - 1;
            if (bpos + sufBytes > prevUtf8.length) prevUtf8 = Arrays.copyOf(prevUtf8, Math.max(prevUtf8.length * 2, bpos + sufBytes + 64));
            if (clen + sufBytes + 2 >= charToByte.length) charToByte = Arrays.copyOf(charToByte, Math.max(charToByte.length * 2, clen + sufBytes + 16));
            for (int j = 1; j < effLen; j++) {
                byte lb = lineBuf[j]; if ((lb & 0xC0) != 0x80) { charToByte[clen] = bpos; clen += ((lb & 0xF8) == 0xF0) ? 2 : 1; }
                prevUtf8[bpos++] = lb;
            }
            charToByte[clen] = bpos; prevCharLen = clen;
            if (count >= maxCount) { offsets = Arrays.copyOf(offsets, offsets.length * 2); maxCount = offsets.length - 1; }
            if (blobPos + bpos > blob.length) blob = Arrays.copyOf(blob, Math.max(blob.length * 2, blobPos + bpos + 4096));
            offsets[count++] = blobPos; System.arraycopy(prevUtf8, 0, blob, blobPos, bpos); blobPos += bpos;
        }
    }

    private static int cacheSchemaHash() {
        int h = (GboardRamblerBanglaLexiconData.SPOKEN_COUNT * 31) ^ GboardRamblerBanglaLexiconData.VALID_COUNT;
        return (h * 31 + GboardRamblerBanglaLexiconData.SPOKEN_ASSET_SHA256.hashCode()) * 31 + GboardRamblerBanglaLexiconData.VALID_ASSET_SHA256.hashCode();
    }

    private static Snapshot tryLoadBinaryCache(File cacheFile) {
        if (cacheFile == null || !cacheFile.isFile()) return null;
        try {
            MappedByteBuffer mbb = mapCacheFileReadOnly(cacheFile, LEX_CACHE_MAGIC, LEX_CACHE_VERSION, cacheSchemaHash()); if (mbb == null) return null;
            int vc = mbb.getInt(), sc = mbb.getInt(); if (vc <= 0 || vc > 500_000 || sc <= 0 || sc > 200_000) throw new IOException("Invalid lexicon cache counts");
            byte[] vb = readAlignedByteArray(mbb, 8_000_000); int[] vo = readAlignedIntArray(mbb, 500_000);
            byte[] sb = readAlignedByteArray(mbb, 4_000_000); int[] so = readAlignedIntArray(mbb, 200_000);
            int[] l1 = readAlignedIntArray(mbb, 524_288), l2 = readAlignedIntArray(mbb, 524_288), l3 = readAlignedIntArray(mbb, 524_288), l4 = readAlignedIntArray(mbb, 524_288), ts = readAlignedIntArray(mbb, 262_144);
            align8Read(mbb); if (mbb.remaining() != 4 || mbb.getInt() != ~LEX_CACHE_MAGIC) throw new IOException("Corrupt lexicon cache footer");
            if (vo.length < vc + 1 || so.length < sc + 1 || !allPow2(l1, l2, l3, l4, ts)) throw new IOException("Invalid lexicon cache tables");
            return new Snapshot(vb, vo, vc, sb, so, sc, l1, l2, l3, l4, ts);
        } catch (Throwable ignored) { cacheFile.delete(); return null; }
    }

    private static boolean writeBinaryCache(File cacheDir, Snapshot s) {
        return cacheDir != null && s != null && writeBinaryCacheAtomic(cacheDir, LEX_CACHE_FILE, LEX_CACHE_MAGIC, LEX_CACHE_VERSION, cacheSchemaHash(), (ch, buf) -> {
            buf.clear(); buf.putInt(s.validCount); buf.putInt(s.spokenCount); buf.flip(); while (buf.hasRemaining()) ch.write(buf);
            writeAlignedByteArray(ch, buf, s.validBlob); writeAlignedIntArray(ch, buf, s.validOffsets);
            writeAlignedByteArray(ch, buf, s.spokenBlob); writeAlignedIntArray(ch, buf, s.spokenOffsets);
            writeAlignedIntArray(ch, buf, s.l1Table); writeAlignedIntArray(ch, buf, s.l2Table); writeAlignedIntArray(ch, buf, s.l3Table); writeAlignedIntArray(ch, buf, s.l4Table); writeAlignedIntArray(ch, buf, s.topSpokenTable);
        });
    }

    static void loadNow() {
        if (snapshot != null) { loading = false; READY.countDown(); return; }
        synchronized (LOAD_LOCK) {
            if (snapshot != null) { READY.countDown(); return; }
            long t0 = System.nanoTime();
            try {
                File cacheDir = resolveUnlockedCacheDir();
                if (cacheDir != null) { Snapshot c = tryLoadBinaryCache(new File(cacheDir, LEX_CACHE_FILE)); if (c != null) { snapshot = c; loadMs = (System.nanoTime() - t0) / 1_000_000L; lastLoadFailureMs = 0L; return; } }
                byte[] spokenBlob = new byte[640_000]; int spokenBlobPos = 0, spokenIdx = 0; int[] spokenOffsets = new int[34_000], skelCounts = new int[4];
                int[][] skelTables = new int[4][]; for (int lv = 0; lv < 4; lv++) skelTables[lv] = new int[SKEL_INIT_CAPS[lv]];
                try (BufferedReader br = new BufferedReader(new InputStreamReader(openGzipAsset(GboardRamblerBanglaLexiconData.spokenAssetName(), 32768), StandardCharsets.UTF_8), 32768)) {
                    for (String w; (w = br.readLine()) != null; ) {
                        if (w.length() < 2) continue;
                        if (spokenIdx + 1 >= spokenOffsets.length) spokenOffsets = Arrays.copyOf(spokenOffsets, spokenOffsets.length * 2);
                        int needed = w.length() * 3 + 4; if (spokenBlobPos + needed > spokenBlob.length) spokenBlob = Arrays.copyOf(spokenBlob, Math.max(spokenBlob.length * 2, spokenBlobPos + needed + 4096));
                        spokenOffsets[spokenIdx] = spokenBlobPos; spokenOffsets[spokenIdx + 1] = (spokenBlobPos = appendUtf8(spokenBlob, spokenBlobPos, w));
                        for (int lv = 0; lv < 4; lv++) {
                            if (spokenIdx >= SKEL_SPOKEN_LIMITS[lv]) continue;
                            if ((skelCounts[lv] + 1) * 2 > skelTables[lv].length) skelTables[lv] = rehashSkeletonTable(skelTables[lv], spokenBlob, spokenOffsets, lv + 1);
                            String sk = skeletonForLevel(lv + 1, w);
                            if (sk != null && !sk.isEmpty()) { int hash = fnv1a32Utf8(sk, 0, sk.length()), r = probeSkeletonSlot(skelTables[lv], spokenBlob, spokenOffsets, lv + 1, sk, hash); if (r < 0) { skelTables[lv][~r] = (hash & 0xFFFF0000) | (spokenIdx + 1); skelCounts[lv]++; } }
                        }
                        spokenIdx++;
                    }
                }
                if (spokenBlobPos != spokenBlob.length) spokenBlob = Arrays.copyOf(spokenBlob, spokenBlobPos);
                spokenOffsets[spokenIdx] = spokenBlobPos; if (spokenIdx + 1 != spokenOffsets.length) spokenOffsets = Arrays.copyOf(spokenOffsets, spokenIdx + 1);
                int[] topSpokenTable = buildHashTable(spokenBlob, spokenOffsets, 1, 0, Math.min(spokenIdx, TOP_SPOKEN_LIMIT), 16384, false, null);
                DeltaValidDecoder dec = new DeltaValidDecoder(GboardRamblerBanglaLexiconData.VALID_COUNT); byte[] lineBuf = new byte[256], ioBuf = new byte[16384]; int lineLen = 0;
                try (GZIPInputStream gis = openGzipAsset(GboardRamblerBanglaLexiconData.validAssetName(), 16384)) {
                    for (int n; (n = gis.read(ioBuf)) >= 0; ) for (int i = 0; i < n; i++) {
                        byte b = ioBuf[i];
                        if (b == '\n') { dec.acceptLine(lineBuf, lineLen); lineLen = 0; } else { if (lineLen == lineBuf.length) lineBuf = Arrays.copyOf(lineBuf, lineBuf.length * 2); lineBuf[lineLen++] = b; }
                    }
                }
                if (lineLen > 0) dec.acceptLine(lineBuf, lineLen); dec.offsets[dec.count] = dec.blobPos;
                byte[] blob = (dec.blob.length - dec.blobPos > 65536) ? Arrays.copyOf(dec.blob, dec.blobPos) : dec.blob;
                int[] offsets = (dec.offsets.length - (dec.count + 1) > 256) ? Arrays.copyOf(dec.offsets, dec.count + 1) : dec.offsets;
                Snapshot built = new Snapshot(blob, offsets, dec.count, spokenBlob, spokenOffsets, spokenIdx, skelTables[0], skelTables[1], skelTables[2], skelTables[3], topSpokenTable);
                snapshot = built; if (cacheDir != null) writeBinaryCache(cacheDir, built);
                loadMs = (System.nanoTime() - t0) / 1_000_000L; lastLoadFailureMs = 0L;
            } catch (Throwable err) { lastLoadFailureMs = System.currentTimeMillis(); }
            finally { loading = false; READY.countDown(); }
        }
    }

    private static String spokenWord(Snapshot s, int idx) { int st = s.spokenOffsets[idx]; return new String(s.spokenBlob, st, s.spokenOffsets[idx + 1] - st, StandardCharsets.UTF_8); }
    private static String skeletonForLevel(int lv, String w) { return switch (lv) { case 1 -> skeleton1(w); case 2 -> skeleton2(w); case 3 -> skeleton3(w); case 4 -> skeleton4(w); default -> w; }; }
    private static String lookupSkeletonWord(Snapshot s, int lv, String key) { int idx = lookupSkeletonIndex(s, lv, key); return idx >= 0 ? spokenWord(s, idx) : null; }

    private static int probeSkeletonSlot(int[] table, byte[] blob, int[] offsets, int level, String key, int hash) {
        for (int tag = hash & 0xFFFF0000, mask = table.length - 1, slot = hash & mask;; slot = (slot + 1) & mask) {
            int entry = table[slot]; if (entry == 0) return ~slot;
            if ((entry & 0xFFFF0000) == tag) { int idx = (entry & 0xFFFF) - 1, st = offsets[idx]; if (key.equals(skeletonForLevel(level, new String(blob, st, offsets[idx + 1] - st, StandardCharsets.UTF_8)))) return idx; }
        }
    }

    private static int lookupSkeletonIndex(Snapshot s, int level, String key) {
        int[] table = switch (level) { case 1 -> s.l1Table; case 2 -> s.l2Table; case 3 -> s.l3Table; case 4 -> s.l4Table; default -> null; };
        if (table == null || table.length == 0 || key == null || key.isEmpty()) return -1;
        int r = probeSkeletonSlot(table, s.spokenBlob, s.spokenOffsets, level, key, fnv1a32Utf8(key, 0, key.length())); return r >= 0 ? r : -1;
    }

    private static int[] rehashSkeletonTable(int[] oldTable, byte[] spokenBlob, int[] spokenOffsets, int level) {
        int mask = (oldTable.length << 1) - 1; int[] next = new int[mask + 1];
        for (int entry : oldTable) if (entry != 0) {
            int idx = (entry & 0xFFFF) - 1, st = spokenOffsets[idx]; String sk = skeletonForLevel(level, new String(spokenBlob, st, spokenOffsets[idx + 1] - st, StandardCharsets.UTF_8));
            int slot = fnv1a32Utf8(sk, 0, sk.length()) & mask; while (next[slot] != 0) slot = (slot + 1) & mask; next[slot] = entry;
        }
        return next;
    }

    private static boolean hasIllegalMatraAfterDeadChar(String w) {
        for (int i = 1; i < w.length(); i++) {
            char c = w.charAt(i), prev = w.charAt(i - 1);
            if (((c >= '\u09be' && c <= '\u09cc') || c == '\u09d7') && (prev == '\u09ce' || prev == '\u0982' || prev == '\u0983')) return true;
        }
        return false;
    }

    private static boolean containsWord(Snapshot s, String word) { return word != null && !word.isEmpty() && bsearchUtf8Table(s.validBlob, s.validOffsets, s.validCount, word, false) >= 0; }
    static boolean hasPrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) return false;
        Snapshot s = ensureSnapshotNonBlocking(); return s != null && s.validCount > 0 && bsearchUtf8Table(s.validBlob, s.validOffsets, s.validCount, prefix, true) >= 0;
    }

    static String skeleton1(String w) {
        int n = w.length(); boolean needsMap = false;
        for (int i = 0; i < n; i++) if ("\u09bc\u09b6\u09b7\u09a3\u09c0\u0988\u09c2\u098a\u09af\u09dc\u09dd\u09ce\u0999\u0981".indexOf(w.charAt(i)) >= 0) { needsMap = true; break; }
        if (!needsMap) return w;
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = w.charAt(i);
            if (i + 1 < n && w.charAt(i + 1) == '\u09bc') { if (c == '\u09a1' || c == '\u09a2') { sb.append('\u09b0'); i++; continue; } if (c == '\u09af') { sb.append('\u09df'); i++; continue; } }
            switch (c) {
                case '\u09b6', '\u09b7' -> sb.append('\u09b8'); case '\u09a3' -> sb.append('\u09a8'); case '\u09c0' -> sb.append('\u09bf');
                case '\u0988' -> sb.append('\u0987'); case '\u09c2' -> sb.append('\u09c1'); case '\u098a' -> sb.append('\u0989');
                case '\u09af' -> sb.append('\u099c'); case '\u09dc', '\u09dd' -> sb.append('\u09b0'); case '\u09ce' -> sb.append('\u09a4');
                case '\u0999' -> sb.append('\u0982'); case '\u0981' -> {} default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    static String skeleton2(String w) {
        int rawLen = w.length(); StringBuilder pre = new StringBuilder(rawLen);
        for (int i = 0; i < rawLen; i++) {
            if (i + 2 < rawLen && w.charAt(i + 1) == '\u09cd' && w.charAt(i + 2) == '\u09af' && (i + 3 >= rawLen || w.charAt(i + 3) != '\u09bc')) {
                pre.append(w.charAt(i)); if (i + 3 >= rawLen || w.charAt(i + 3) != '\u09be') pre.append('\u09c7'); i += 2; continue;
            }
            pre.append(w.charAt(i));
        }
        String s1 = skeleton1(pre.toString()); int n = s1.length(); StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = foldAspiration(s1.charAt(i));
            if (i + 2 < n && s1.charAt(i + 1) == '\u09cd' && c == foldAspiration(s1.charAt(i + 2))) { sb.append(c); i += 2; } else sb.append(c);
        }
        return sb.toString();
    }

    private static char foldAspiration(char c) { int idx = ASP_PAIRS.indexOf(c); return idx > 0 && (idx & 1) == 1 ? ASP_PAIRS.charAt(idx - 1) : c; }

    static String skeleton3(String w) {
        String s2 = skeleton2(w); int n = s2.length(); StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = s2.charAt(i), m; if (c == '\u09cd') continue;
            if (i == 0 && c == '\u0986') m = '\u0985';
            else if (c == '\u09a8' && i + 1 < n && s2.charAt(i + 1) == '\u09b8') m = '\u0982';
            else if (c == '\u099f' || c == '\u09a0' || c == '\u09a5') m = '\u09a4';
            else if (c == '\u09a1' || c == '\u09a2' || c == '\u09a7') m = '\u09a6';
            else m = c == '\u09c8' ? '\u0987' : (c == '\u09cc' ? '\u0989' : c);
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) == m && m >= '\u0995' && m <= '\u09b9') continue;
            sb.append(m);
        }
        return sb.toString();
    }

    static String skeleton4(String w) {
        String s3 = skeleton3(w); StringBuilder sb = new StringBuilder(s3.length());
        for (int i = 0; i < s3.length(); i++) { char c = s3.charAt(i); if (c != '\u09be' && c != '\u09cb' && c != '\u09c1') sb.append(c); }
        return sb.toString();
    }

    static boolean editDistanceAtMost(String a, String b, int maxDist) {
        int la = a.length(), lb = b.length(); if (Math.abs(la - lb) > maxDist) return false;
        int[] prev = new int[lb + 1], curr = new int[lb + 1]; for (int j = 0; j <= lb; j++) prev[j] = j;
        for (int i = 1; i <= la; i++) {
            curr[0] = i; int rowMin = i; char ca = a.charAt(i - 1);
            for (int j = 1; j <= lb; j++) { int v = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + (ca == b.charAt(j - 1) ? 0 : 1)); curr[j] = v; if (v < rowMin) rowMin = v; }
            if (rowMin > maxDist) return false;
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[lb] <= maxDist;
    }

    static int appendUtf8(byte[] buf, int pos, String s) { return GboardRamblerPayloadCodec.appendUtf8(buf, pos, s); }
}

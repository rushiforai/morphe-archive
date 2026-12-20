/*
 * Time-aligned Dual-Engine Bilingual Fusion (Zipformer Bangla + Parakeet English).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLexicon;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import dev.abotmaker.ramblerenhancements.RamblerSherpaAsrEngine.TimedTranscript;
import dev.abotmaker.ramblerenhancements.RamblerSherpaAsrEngine.TimedWord;
import java.text.Normalizer;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

/** Fuses timed Zipformer Bangla and Parakeet English transcripts with lexicon and phonetic verification. */
public final class RamblerBilingualFusionEngine {
    public static final String DUAL_PAYLOAD_PREFIX = "\u0001RAMBLER_DUAL\n";
    public static final String IPC_LANG_BN_MIX = "bn-mix", IPC_LANG_BN_DUAL = "bn-dual";

    private static final float SPAN_LEAD_PAD_SEC = 0.08f, SPAN_TRAIL_PAD_SEC = 0.12f;

    /** Short/ambiguous English words that frequently misfire on Bengali acoustics. */
    private static final Set<String> NOISE_STOPWORDS = Set.of(
            "into", "from", "that", "this", "with", "have", "will", "been", "were", "what", "when", "then", "than",
            "they", "them", "their", "there", "here", "some", "more", "also", "just", "very", "even", "only", "much",
            "such", "most", "each", "same", "both", "does", "done", "make", "made", "take", "took", "come", "came",
            "give", "gave", "good", "well", "high", "back", "over", "down", "upon", "part", "port", "bold", "bolt",
            "near", "shop", "keep", "cord", "core", "coat", "coda");

    private static final Set<String> EDGE_TRIM_STOPWORDS = Set.of(
            "at", "the", "in", "to", "on", "of", "a", "an", "is", "are", "or", "as", "by", "for", "it", "and");

    private static final Set<String> NATIVE_BN_PARTICLES = Set.of(
            "আজকে", "এ", "টা", "টি", "কে", "তে", "এর", "ও", "ই", "তো", "না", "আর", "কিন্তু", "নিয়ে", "আছে",
            "করে", "দিও", "থেকে", "যদি", "তাহলে", "সব", "কিছু", "আমি", "তুমি", "সে", "তার", "ভালো", "হবে", "হয়",
            "বলতে", "বলছি", "করছি", "করতে", "নাও", "এখন", "তাই", "যাই", "হোক", "কেন", "নাকি", "নতুন", "দেখি");

    private static final Set<String> VALID_SINGLE_EN = Set.of("a", "i");

    public interface Lexicon {
        boolean isEnglishWord(String lower);
        boolean isBanglaWord(String bnWord);
        String englishToPhoneticBangla(String lower);
    }

    public static final Lexicon DEFAULT_LEXICON = new Lexicon() {
        @Override public boolean isEnglishWord(String lower) { return GboardRamblerScriptFix.isEnglishWord(lower); }
        @Override public boolean isBanglaWord(String bnWord) { return GboardRamblerBanglaLexicon.isValid(bnWord); }
        @Override public String englishToPhoneticBangla(String lower) { return GboardRamblerScriptFix.englishToPhoneticBangla(lower); }
    };

    public static final class TimedPair {
        public final TimedTranscript bn, en;
        public TimedPair(TimedTranscript bn, TimedTranscript en) {
            this.bn = bn == null ? TimedTranscript.EMPTY : bn;
            this.en = en == null ? TimedTranscript.EMPTY : en;
        }
    }

    private static final class EnSpan {
        final int startIdx, endIdx;
        final float startSec, endSec;
        final String text;
        final int wordCount, contentCount;
        EnSpan(int si, int ei, float s0, float s1, String txt, int wc, int cc) {
            startIdx = si; endIdx = ei; startSec = s0; endSec = s1; text = txt; wordCount = wc; contentCount = cc;
        }
    }

    private RamblerBilingualFusionEngine() {}

    public static String serializeDualPayload(TimedTranscript bn, TimedTranscript en) {
        try {
            JSONObject root = new JSONObject();
            root.put("bn", transcriptToJson(bn));
            root.put("en", transcriptToJson(en));
            return DUAL_PAYLOAD_PREFIX + root.toString();
        } catch (Throwable err) {
            return bn != null ? bn.text : "";
        }
    }

    public static TimedPair parseDualPayload(String raw) {
        if (raw == null || !raw.startsWith(DUAL_PAYLOAD_PREFIX)) return null;
        try {
            JSONObject root = new JSONObject(raw.substring(DUAL_PAYLOAD_PREFIX.length()));
            return new TimedPair(jsonToTranscript(root.optJSONObject("bn")), jsonToTranscript(root.optJSONObject("en")));
        } catch (Throwable err) {
            return null;
        }
    }

    private static JSONObject transcriptToJson(TimedTranscript t) throws Exception {
        JSONObject obj = new JSONObject();
        TimedTranscript safe = t == null ? TimedTranscript.EMPTY : t;
        obj.put("text", safe.text);
        JSONArray arr = new JSONArray();
        for (TimedWord w : safe.words) {
            arr.put(new JSONArray().put(w.text).put(Math.round(w.startSec * 1000f) / 1000.0).put(Math.round(w.endSec * 1000f) / 1000.0));
        }
        obj.put("words", arr);
        return obj;
    }

    private static TimedTranscript jsonToTranscript(JSONObject obj) {
        if (obj == null) return TimedTranscript.EMPTY;
        String text = obj.optString("text", "");
        JSONArray arr = obj.optJSONArray("words");
        if (arr == null || arr.length() == 0) return new TimedTranscript(text, Collections.emptyList());
        ArrayList<TimedWord> words = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            JSONArray item = arr.optJSONArray(i);
            if (item == null || item.length() < 3) continue;
            String wt = item.optString(0, "");
            if (!wt.isEmpty()) words.add(new TimedWord(wt, (float) item.optDouble(1, 0.0), (float) item.optDouble(2, 0.0)));
        }
        return new TimedTranscript(text, words);
    }

    public static String fuse(TimedTranscript bn, TimedTranscript en, boolean mixMode) {
        return fuse(bn, en, mixMode, DEFAULT_LEXICON);
    }

    public static String fuse(TimedTranscript bn, TimedTranscript en, boolean mixMode, Lexicon lex) {
        TimedTranscript safeBn = bn == null ? TimedTranscript.EMPTY : bn;
        TimedTranscript safeEn = en == null ? TimedTranscript.EMPTY : en;
        Lexicon safeLex = lex == null ? DEFAULT_LEXICON : lex;
        String bnText = safeBn.text.trim(), enText = safeEn.text.trim();
        if (enText.isEmpty()) return bnText;
        if (bnText.isEmpty()) return enText;
        List<TimedWord> bnWords = safeBn.words;
        List<TimedWord> enWords = safeEn.words;
        if (enWords.isEmpty()) return bnText;
        if (bnWords.isEmpty()) return enText;

        int nEn = enWords.size();
        String[] enClean = new String[nEn];
        boolean[] validEn = new boolean[nEn], contentEn = new boolean[nEn];
        int validTotal = 0;
        for (int i = 0; i < nEn; i++) {
            String lo = cleanAsciiWord(enWords.get(i).text);
            enClean[i] = lo;
            boolean ok = !lo.isEmpty() && (lo.length() >= 2 || VALID_SINGLE_EN.contains(lo)) && safeLex.isEnglishWord(lo);
            validEn[i] = ok;
            if (ok) {
                validTotal++;
                contentEn[i] = lo.length() >= 4 && !NOISE_STOPWORDS.contains(lo);
            }
        }
        float validRatio = validTotal / (float) nEn;
        if (nEn >= 2 && validRatio >= 0.80f && !hasOovGibberishRunOverBangla(enWords, validEn, bnWords, safeLex)) {
            return enText;
        }

        // Group contiguous valid EN words (bridging a single short stopword when flanked by valid EN).
        ArrayList<EnSpan> accepted = new ArrayList<>();
        int i = 0;
        while (i < nEn) {
            if (!validEn[i]) { i++; continue; }
            int j = i;
            while (j < nEn) {
                if (validEn[j]) { j++; continue; }
                boolean bridgeable = j > i && j + 1 < nEn && validEn[j + 1] && enClean[j].length() <= 3;
                if (bridgeable) { j++; continue; }
                break;
            }
            // Split/trim stopword edges and interior particles that align to valid native Bangla words.
            for (EnSpan sub : splitAndTrimSpan(i, j - 1, enWords, enClean, contentEn, bnWords, safeLex)) {
                if (shouldAcceptSpan(sub, enWords, enClean, bnWords, mixMode, safeLex)) {
                    accepted.add(sub);
                }
            }
            i = j;
        }
        if (accepted.isEmpty()) return bnText;

        // Build chronological merged output replacing only Bangla words covered by accepted EN spans.
        ArrayList<String> out = new ArrayList<>(bnWords.size() + accepted.size());
        boolean[] usedSpan = new boolean[accepted.size()];
        for (TimedWord bw : bnWords) {
            float mid = (bw.startSec + bw.endSec) * 0.5f;
            int hit = -1;
            for (int si = 0; si < accepted.size(); si++) {
                EnSpan sp = accepted.get(si);
                if (mid >= sp.startSec && mid <= sp.endSec) { hit = si; break; }
            }
            if (hit >= 0) {
                if (!usedSpan[hit]) {
                    usedSpan[hit] = true;
                    out.add(accepted.get(hit).text);
                }
            } else {
                String cleanBn = bw.text.trim();
                if (!cleanBn.isEmpty()) out.add(cleanBn);
            }
        }
        for (int si = 0; si < accepted.size(); si++) {
            if (!usedSpan[si]) insertByTime(out, accepted.get(si), bnWords, accepted, usedSpan);
        }
        return normalizeSpaces(String.join(" ", out));
    }

    private static void insertByTime(List<String> out, EnSpan missing, List<TimedWord> bnWords, List<EnSpan> all, boolean[] used) {
        if (missing == null || missing.text.isEmpty()) return;
        float mid = (missing.startSec + missing.endSec) * 0.5f;
        int pos = out.size(), seen = 0;
        for (TimedWord bw : bnWords) {
            if ((bw.startSec + bw.endSec) * 0.5f > mid) { pos = Math.min(out.size(), seen); break; }
            seen++;
        }
        out.add(pos, missing.text);
    }

    private static boolean hasOovGibberishRunOverBangla(List<TimedWord> enWords, boolean[] validEn, List<TimedWord> bnWords, Lexicon lex) {
        int i = 0;
        while (i < enWords.size()) {
            if (validEn[i]) { i++; continue; }
            int j = i;
            while (j < enWords.size() && !validEn[j]) j++;
            if (j - i >= 2) {
                float s0 = enWords.get(i).startSec - SPAN_LEAD_PAD_SEC;
                float s1 = enWords.get(j - 1).endSec + SPAN_TRAIL_PAD_SEC;
                int bnValid = 0;
                for (TimedWord bw : bnWords) {
                    float mid = (bw.startSec + bw.endSec) * 0.5f;
                    if (mid >= s0 && mid <= s1 && isValidBanglaWord(bw.text, lex)) bnValid++;
                }
                if (bnValid >= 2) return true;
            }
            i = j;
        }
        return false;
    }

    private static List<EnSpan> splitAndTrimSpan(int from, int to, List<TimedWord> enWords, String[] enClean,
            boolean[] contentEn, List<TimedWord> bnWords, Lexicon lex) {
        int start = from, end = to;
        while (start <= end && (isEdgeStopwordOverNativeBn(start, enWords, enClean, bnWords, lex)
                || isUnmatchedEdgeOverNativeBn(start, enWords, enClean, bnWords, lex))) start++;
        while (end >= start && (isEdgeStopwordOverNativeBn(end, enWords, enClean, bnWords, lex)
                || isUnmatchedEdgeOverNativeBn(end, enWords, enClean, bnWords, lex))) end--;
        if (start > end) return Collections.emptyList();

        ArrayList<EnSpan> subs = new ArrayList<>();
        int segStart = start;
        for (int k = start + 1; k < end; k++) {
            if (isEdgeStopwordOverNativeBn(k, enWords, enClean, bnWords, lex)) {
                addSubSpan(subs, segStart, k - 1, enWords, enClean, contentEn);
                segStart = k + 1;
            }
        }
        addSubSpan(subs, segStart, end, enWords, enClean, contentEn);
        return subs;
    }

    private static void addSubSpan(List<EnSpan> out, int si, int ei, List<TimedWord> enWords, String[] enClean, boolean[] contentEn) {
        if (si > ei) return;
        StringBuilder sb = new StringBuilder();
        int wc = 0, cc = 0;
        for (int k = si; k <= ei; k++) {
            String raw = enWords.get(k).text.trim();
            if (raw.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(stripTrailingClausePunct(raw));
            wc++;
            if (contentEn[k]) cc++;
        }
        if (wc == 0) return;
        float s0 = Math.max(0f, enWords.get(si).startSec - SPAN_LEAD_PAD_SEC);
        float s1 = enWords.get(ei).endSec + SPAN_TRAIL_PAD_SEC;
        out.add(new EnSpan(si, ei, s0, s1, sb.toString(), wc, cc));
    }

    private static boolean isEdgeStopwordOverNativeBn(int idx, List<TimedWord> enWords, String[] enClean, List<TimedWord> bnWords, Lexicon lex) {
        String lo = enClean[idx];
        if (!EDGE_TRIM_STOPWORDS.contains(lo)) return false;
        float s0 = enWords.get(idx).startSec - SPAN_LEAD_PAD_SEC;
        float s1 = enWords.get(idx).endSec + SPAN_TRAIL_PAD_SEC;
        for (TimedWord bw : bnWords) {
            float mid = (bw.startSec + bw.endSec) * 0.5f;
            if (mid < s0 || mid > s1) continue;
            String cleanBn = cleanBnWord(bw.text);
            if (!cleanBn.isEmpty() && !matchesEnglishLoanword(cleanBn, lo, lex)
                    && (NATIVE_BN_PARTICLES.contains(cleanBn) || lex.isBanglaWord(cleanBn))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isUnmatchedEdgeOverNativeBn(int idx, List<TimedWord> enWords, String[] enClean, List<TimedWord> bnWords, Lexicon lex) {
        String lo = enClean[idx];
        float s0 = enWords.get(idx).startSec - SPAN_LEAD_PAD_SEC;
        float s1 = enWords.get(idx).endSec + SPAN_TRAIL_PAD_SEC;
        int ov = 0;
        for (TimedWord bw : bnWords) {
            float mid = (bw.startSec + bw.endSec) * 0.5f;
            if (mid < s0 || mid > s1) continue;
            String cleanBn = cleanBnWord(bw.text);
            if (cleanBn.isEmpty()) continue;
            ov++;
            if (!isValidBanglaWord(cleanBn, lex) || matchesEnglishLoanword(cleanBn, lo, lex)) return false;
        }
        return ov > 0;
    }

    private static boolean shouldAcceptSpan(EnSpan sp, List<TimedWord> enWords, String[] enClean,
            List<TimedWord> bnWords, boolean mixMode, Lexicon lex) {
        ArrayList<String> ovBn = new ArrayList<>();
        int bnOov = 0, bnNativeValid = 0, loanMatches = 0;
        for (TimedWord bw : bnWords) {
            float mid = (bw.startSec + bw.endSec) * 0.5f;
            if (mid < sp.startSec || mid > sp.endSec) continue;
            String cleanBn = cleanBnWord(bw.text);
            if (cleanBn.isEmpty()) continue;
            ovBn.add(cleanBn);
            boolean matched = false;
            for (int k = sp.startIdx; k <= sp.endIdx; k++) {
                if (enClean[k].length() >= 3 && matchesEnglishLoanword(cleanBn, enClean[k], lex)) {
                    matched = true;
                    break;
                }
            }
            if (matched) loanMatches++;
            if (isValidBanglaWord(cleanBn, lex)) {
                if (!matched && !isLoanwordSpelling(cleanBn, sp, enClean, lex)) bnNativeValid++;
            } else {
                bnOov++;
            }
        }
        // Compound split check (e.g., Zipformer "কি বোর্ড" vs Parakeet "keyboard").
        if (loanMatches == 0 && ovBn.size() >= 2) {
            String joinedBn = String.join("", ovBn);
            for (int k = sp.startIdx; k <= sp.endIdx; k++) {
                if (enClean[k].length() >= 4 && matchesEnglishLoanword(joinedBn, enClean[k], lex)) {
                    loanMatches++;
                    break;
                }
            }
        }
        if (sp.wordCount >= 3) {
            boolean majorityEn = bnNativeValid == 0 || (bnOov + loanMatches) * 2 >= sp.wordCount || bnNativeValid * 2 < sp.wordCount;
            return mixMode ? majorityEn : (majorityEn && (bnOov >= 1 || bnNativeValid == 0));
        }
        if (sp.wordCount == 2) {
            if (sp.contentCount < 1) return false;
            return mixMode ? (loanMatches >= 1 || bnOov >= 1 || bnNativeValid == 0) : (bnOov >= 1);
        }
        if (sp.contentCount < 1) return false;
        return mixMode ? (loanMatches >= 1) : (bnOov >= 1 && loanMatches >= 1);
    }

    private static boolean isLoanwordSpelling(String cleanBn, EnSpan sp, String[] enClean, Lexicon lex) {
        for (int k = sp.startIdx; k <= sp.endIdx; k++) {
            if (matchesEnglishLoanword(cleanBn, enClean[k], lex)) return true;
        }
        return false;
    }

    static boolean matchesEnglishLoanword(String bnWord, String enLower, Lexicon lex) {
        if (bnWord == null || enLower == null || enLower.length() < 3) return false;
        String g2p = lex.englishToPhoneticBangla(enLower);
        if (g2p == null || g2p.isEmpty()) return false;
        String skBn = normalizeBnSkeleton(bnWord), skG2p = normalizeBnSkeleton(g2p);
        if (skBn.isEmpty() || skG2p.isEmpty()) return false;
        if (skBn.equals(skG2p)) return true;
        int minLen = Math.min(skBn.length(), skG2p.length());
        if (minLen >= 2 && levenshtein(skBn, skG2p) <= Math.max(1, minLen / 3)) return true;
        String cBn = stripMatras(skBn), cG2p = stripMatras(skG2p);
        int cMin = Math.min(cBn.length(), cG2p.length());
        return cMin >= 2 && (cBn.equals(cG2p) || levenshtein(cBn, cG2p) <= Math.max(1, cMin / 3));
    }

    static String normalizeBnSkeleton(String s) {
        if (s == null || s.isEmpty()) return "";
        String norm = Normalizer.normalize(s, Normalizer.Form.NFC);
        norm = norm.replace("\u200C", "").replace("\u200D", "").replace("\u09CD", "")
                .replace("\u0985\u09AF\u09BC\u09BE", "এ").replace("\u09AF\u09BC\u09BE", "ে")
                .replace("\u09AF\u09BC", "য").replace("\u09A1\u09BC", "র").replace("\u09A2\u09BC", "র");
        StringBuilder sb = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); i++) {
            char c = norm.charAt(i);
            if (c < '\u0980' || c > '\u09FF') continue;
            switch (c) {
                case 'ী' -> sb.append('ি');
                case 'ূ' -> sb.append('ু');
                case 'ণ' -> sb.append('ন');
                case 'ষ', 'স' -> sb.append('শ');
                case 'ৈ' -> sb.append('ই');
                case 'ৌ' -> sb.append('ও');
                case 'ং' -> sb.append('ন');
                case 'ো' -> sb.append('ও');
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String stripMatras(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 'া' || c == 'ি' || c == 'ী' || c == 'ু' || c == 'ূ' || c == 'ৃ' || c == 'ে' || c == 'ৈ' || c == 'ো' || c == 'ৌ') continue;
            sb.append(c);
        }
        return sb.toString();
    }

    private static int levenshtein(String a, String b) {
        int m = a.length(), n = b.length();
        int[] prev = new int[n + 1], cur = new int[n + 1];
        for (int j = 0; j <= n; j++) prev[j] = j;
        for (int i = 1; i <= m; i++) {
            cur[0] = i;
            for (int j = 1; j <= n; j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev; prev = cur; cur = tmp;
        }
        return prev[n];
    }

    private static boolean isValidBanglaWord(String w, Lexicon lex) {
        String clean = cleanBnWord(w);
        return !clean.isEmpty() && (NATIVE_BN_PARTICLES.contains(clean) || lex.isBanglaWord(clean));
    }

    private static String cleanAsciiWord(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= 'A' && c <= 'Z') sb.append((char) (c + 32));
            else if (c >= 'a' && c <= 'z') sb.append(c);
        }
        return sb.toString();
    }

    private static String cleanBnWord(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF' && c != '\u0964') sb.append(c);
        }
        return sb.toString();
    }

    private static String stripTrailingClausePunct(String raw) {
        int end = raw.length();
        while (end > 0) {
            char c = raw.charAt(end - 1);
            if (c == ',' || c == ';' || c == ':' || c == '.' || c == '?' || c == '!') end--;
            else break;
        }
        return end > 0 ? raw.substring(0, end) : raw;
    }

    private static String normalizeSpaces(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }
}

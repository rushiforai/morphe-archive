/*
 * Time-aligned Dual-Engine Bilingual Fusion v2 (Zipformer Bangla + Parakeet English).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLexicon;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaToLatin;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import dev.abotmaker.ramblerenhancements.RamblerSherpaAsrEngine.TimedTranscript;
import dev.abotmaker.ramblerenhancements.RamblerSherpaAsrEngine.TimedWord;
import java.text.Normalizer;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

/** Fuses timed Zipformer Bangla and Parakeet English transcripts with clock-skew estimation and phonetic verification. */
public final class RamblerBilingualFusionEngine {
    public static final String DUAL_PAYLOAD_PREFIX = "\u0001RAMBLER_DUAL\n";
    public static final String IPC_LANG_BN_MIX = "bn-mix", IPC_LANG_BN_DUAL = "bn-dual",
            IPC_LANG_EN_AUTO_BN = "en-auto-bn";

    private static final Set<String> SUSPICIOUS_BANGLISH_TOKENS = Set.of(
            "ami", "amar", "amra", "tumi", "tomar", "apni", "apnar", "bangla", "banglay", "banglate",
            "kotha", "bhalo", "valo", "boli", "bolchi", "bolsi", "korchi", "korsi", "korbo",
            "tahole", "keno", "kintu", "accha", "ekhon", "jokhon", "tokhon", "jodi", "shob",
            "shobkichu", "ashe", "ashar", "kivabe", "kemon", "acho", "achi", "hobe", "hoy",
            "hoyeche", "hocche", "bujhte", "bujhi", "thik", "ajke", "kalke");

    private static final float SPAN_LEAD_PAD_SEC = 0.08f, SPAN_TRAIL_PAD_SEC = 0.12f;
    private static final float MIN_EFFECTIVE_WIDTH_SEC = 0.06f, DEFAULT_SINGLE_WIDTH_SEC = 0.16f, MAX_SINGLE_WIDTH_SEC = 0.28f;
    private static final float MAX_ANCHOR_SKEW_SEC = 0.45f, MAX_CLOCK_OFFSET_SEC = 0.35f;
    private static final float WHOLE_EN_MATCH_WINDOW_SEC = 0.35f, ADJACENT_ECHO_GAP_SEC = 0.25f;

    /** Short/ambiguous English words that frequently misfire on Bengali acoustics. */
    private static final Set<String> NOISE_STOPWORDS = Set.of(
            "into", "from", "that", "this", "with", "have", "will", "been", "were", "what", "when", "then", "than",
            "they", "them", "their", "there", "here", "some", "more", "also", "just", "very", "even", "only", "much",
            "such", "most", "each", "same", "both", "does", "done", "make", "made", "take", "took", "come", "came",
            "give", "gave", "good", "well", "high", "back", "over", "down", "upon", "part", "port", "bold", "bolt",
            "near", "shop", "keep", "cord", "core", "coat", "coda");

    private static final Set<String> SHORT_EN_CONTENT_WORDS = Set.of(
            "app", "mix", "mic", "bug", "fix", "api", "key", "run", "set", "tab", "log", "dev", "bar", "pdf",
            "url", "zip", "off", "new", "add", "use", "try", "yes", "ram", "cpu", "gpu", "llm", "nmt", "vad",
            "asr", "otp", "vpn", "sim", "sms", "tag", "web", "git", "box", "day", "way", "end", "top", "max",
            "min", "raw", "wav", "pro", "low", "red", "big");

    private static final Set<String> EDGE_TRIM_STOPWORDS = Set.of(
            "at", "the", "in", "to", "on", "of", "a", "an", "is", "are", "or", "as", "by", "for", "it", "and");

    private static final Set<String> NATIVE_BN_PARTICLES = Set.of(
            "আজকে", "এ", "টা", "টি", "কে", "তে", "এর", "ও", "ই", "তো", "না", "আর", "কিন্তু", "নিয়ে", "আছে",
            "করে", "দিও", "থেকে", "যদি", "তাহলে", "সব", "কিছু", "আমি", "তুমি", "সে", "তার", "ভালো", "হবে", "হয়",
            "বলতে", "বলছি", "করছি", "করতে", "নাও", "এখন", "তাই", "যাই", "হোক", "কেন", "নাকি", "নতুন", "দেখি");

    private static final Set<String> SHORT_BN_PARTICLES_ALIGNABLE_TO_EN = Set.of("এ", "ও", "ই");

    private static final Set<String> PROTECTED_BN_ANCHORS = Set.of(
            "বাংলা", "বাংলায়", "বাংলাতে", "বাংলাদেশ", "বাংলিশ", "রাম্বলার");

    private static final Map<String, Set<String>> PROTECTED_BN_ALLOWED_EN = Map.of(
            "বাংলা", Set.of("bangla", "bengali"),
            "বাংলায়", Set.of("bangla", "bengali"),
            "বাংলাতে", Set.of("bangla", "bengali"),
            "বাংলাদেশ", Set.of("bangladesh"),
            "বাংলিশ", Set.of("banglish"),
            "রাম্বলার", Set.of("rambler"));

    private static final String[] BN_ENCLITIC_SUFFIXES = {
            "গুলোতে", "গুলোকে", "গুলোর", "গুলো", "গুলা", "টাকে", "টাতে", "টার", "টায়", "টাই", "টাও",
            "দের", "য়ের", "য়ে", "টা", "টি", "তে", "কে", "ের", "েই", "ে", "য়", "ই", "ও"
    };

    private static final Set<String> PRESERVED_CLITICS = Set.of(
            "টা", "টি", "গুলো", "গুলা", "টাকে", "টার", "টায়", "গুলোতে", "গুলোকে", "গুলোর",
            "ে", "েই", "ের", "য়ে", "য়ের");

    private static final Map<String, Set<String>> SHORT_EN_BN_ECHOES = Map.ofEntries(
            Map.entry("the", Set.of("দ্য", "দি", "দ")),
            Map.entry("of", Set.of("অফ")),
            Map.entry("in", Set.of("ইন")),
            Map.entry("on", Set.of("অন")),
            Map.entry("to", Set.of("টু")),
            Map.entry("so", Set.of("সো")),
            Map.entry("if", Set.of("ইফ")),
            Map.entry("or", Set.of("অর")),
            Map.entry("and", Set.of("অ্যান্ড", "এন্ড")),
            Map.entry("but", Set.of("বাট")),
            Map.entry("not", Set.of("নট")),
            Map.entry("for", Set.of("ফর")),
            Map.entry("mix", Set.of("মিক্স")),
            Map.entry("off", Set.of("অফ")),
            Map.entry("is", Set.of("ইজ")),
            Map.entry("it", Set.of("ইট")),
            Map.entry("are", Set.of("আর")),
            Map.entry("my", Set.of("মাই")),
            Map.entry("we", Set.of("উই")),
            Map.entry("do", Set.of("ডু")),
            Map.entry("now", Set.of("নাও")),
            Map.entry("how", Set.of("হাউ")),
            Map.entry("out", Set.of("আউট")),
            Map.entry("you", Set.of("ইউ")),
            Map.entry("all", Set.of("অল")),
            Map.entry("can", Set.of("ক্যান")),
            Map.entry("was", Set.of("ওয়াজ")),
            Map.entry("has", Set.of("হ্যাজ")),
            Map.entry("one", Set.of("ওয়ান")),
            Map.entry("two", Set.of("টু")));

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
        final String text, firstEnClean, lastEnClean;
        final int wordCount, contentCount;
        EnSpan(int si, int ei, float s0, float s1, String txt, int wc, int cc, String firstEn, String lastEn) {
            startIdx = si; endIdx = ei; startSec = s0; endSec = s1; text = txt;
            wordCount = wc; contentCount = cc; firstEnClean = firstEn; lastEnClean = lastEn;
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

        int nEn = enWords.size(), nBn = bnWords.size();
        String[] enClean = new String[nEn];
        boolean[] validEn = new boolean[nEn], contentEn = new boolean[nEn];
        for (int i = 0; i < nEn; i++) {
            String lo = cleanAsciiWord(enWords.get(i).text);
            enClean[i] = lo;
            validEn[i] = (lo.length() >= 2 || VALID_SINGLE_EN.contains(lo)) && safeLex.isEnglishWord(lo);
        }

        float[][] bnIv = effectiveIntervals(bnWords);
        float[][] rawEnIv = effectiveIntervals(enWords);
        float clockOffset = estimateClockOffsetSec(bnWords, bnIv, enWords, rawEnIv, enClean, safeLex);
        float[][] enIv = shiftIntervals(rawEnIv, clockOffset);

        // Recover a dictionary miss only with an exact, time-aligned pronunciation and a
        // dictionary-backed neighbor. A recovered word cannot vouch for the next one.
        int validTotal = 0;
        boolean previousKnown = false;
        for (int i = 0; i < nEn; i++) {
            String lo = enClean[i];
            boolean known = validEn[i];
            if (!known && lo.length() >= 4 && (previousKnown || (i + 1 < nEn && validEn[i + 1]))) {
                for (int bi = 0; bi < nBn; bi++) {
                    if (!bnMidInRange(bnIv, bi, enIv[i][0], enIv[i][1])) continue;
                    String bnWord = cleanBnWord(bnWords.get(bi).text);
                    if (!isValidBanglaWord(bnWord, safeLex) && !isProtectedAnchorViolation(bnWord, lo)
                            && isExactEchoMatch(bnWord, lo, safeLex)) {
                        validEn[i] = true;
                        break;
                    }
                }
            }
            previousKnown = known;
            if (validEn[i]) {
                validTotal++;
                contentEn[i] = (lo.length() >= 4 && !NOISE_STOPWORDS.contains(lo)) || SHORT_EN_CONTENT_WORDS.contains(lo);
            }
        }

        // Adjacent Parakeet indices aren't necessarily adjacent speech. Keep Zipformer
        // words in gaps and split at native words misheard as English, before padding.
        boolean[] keepBn = new boolean[nBn], splitBefore = new boolean[nEn];
        boolean allowWhole = true;
        int next = 0;
        for (int bi = 0; bi < nBn; bi++) {
            float mid = (bnIv[bi][0] + bnIv[bi][1]) * .5f;
            while (next < nEn && enIv[next][1] < mid) next++;
            String word = cleanBnWord(bnWords.get(bi).text);
            if (word.isEmpty()) continue;
            String[] stem = stripBnEnclitic(word);
            boolean clitic = stem != null && PRESERVED_CLITICS.contains(stem[1]);
            boolean particle = NATIVE_BN_PARTICLES.contains(word) || PRESERVED_CLITICS.contains(word);
            boolean gap = next == nEn || mid < enIv[next][0];
            if (gap) {
                if (!particle && !clitic && ((next > 0 && mid <= enIv[next - 1][1] + SPAN_TRAIL_PAD_SEC)
                        || (next < nEn && mid >= enIv[next][0] - SPAN_LEAD_PAD_SEC))) continue;
            } else if (particle) {
                if (matchesShortArticle(word, enClean[next]) || matchesEchoOrLoanword(word, enClean[next], safeLex)) continue;
            } else {
                if (!clitic) continue;
                // Some English entries are themselves inflected (fileta). Only replace
                // a loan with its English stem, never with a romanized Bangla ending.
                if (isExactEchoMatch(word, enClean[next], safeLex) && !isKnownLoanOutputSafe(stem[0])) continue;
                if (mixMode && matchesEchoOrLoanword(stem[0], enClean[next], safeLex)) {
                    allowWhole = false; // emit the suffix alongside its aligned English stem
                    continue;
                }
            }
            keepBn[bi] = true;
            allowWhole = false;
            if (next < nEn) {
                splitBefore[next] = true;
                if (!gap) validEn[next] = false;
            }
        }

        float validRatio = validTotal / (float) nEn;
        if (allowWhole && shouldTakeWholeEnglish(enWords, enClean, enIv, validEn, validRatio, bnWords, bnIv, safeLex)) {
            return enText;
        }

        // Group contiguous valid EN words (bridging a single short stopword when flanked by valid EN).
        ArrayList<EnSpan> accepted = new ArrayList<>();
        int i = 0;
        while (i < nEn) {
            if (!validEn[i]) { i++; continue; }
            int j = i;
            while (j < nEn) {
                if (j > i && splitBefore[j]) break;
                if (validEn[j]) { j++; continue; }
                boolean bridgeable = j > i && j + 1 < nEn && validEn[j + 1] && enClean[j].length() <= 3;
                if (bridgeable) { j++; continue; }
                break;
            }
            for (EnSpan sub : splitAndTrimSpan(i, j - 1, enWords, enIv, enClean, contentEn, bnWords, bnIv, safeLex)) {
                if (shouldAcceptSpan(sub, enWords, enClean, bnWords, bnIv, mixMode, safeLex)) {
                    accepted.add(sub);
                }
            }
            i = j;
        }
        if (accepted.isEmpty()) return bnText;

        // Precompute how many Bangla words overlap each accepted span & which Bangla words get absorbed as adjacent echoes.
        int[] bnOwner = new int[nBn];
        Arrays.fill(bnOwner, -1);
        boolean[] spanMatched = new boolean[accepted.size()];
        for (int bi = 0; bi < nBn; bi++) {
            if (keepBn[bi]) continue;
            for (int si = 0; si < accepted.size(); si++) {
                EnSpan sp = accepted.get(si);
                if (bnMidInRange(bnIv, bi, sp.startSec, sp.endSec)) {
                    bnOwner[bi] = si;
                    spanMatched[si] = true;
                    break;
                }
            }
        }
        // Absorb immediately adjacent uncovered Bangla words that phonetically echo the span boundary.
        // When a span already matched an overlapping Bangla word, only absorb exact echo duplicates
        // (and never swallow a distinct word carrying an overt Bangla clitic like ফাইলটা).
        for (int bi = 0; bi < nBn; bi++) {
            if (keepBn[bi] || bnOwner[bi] >= 0) continue;
            String cleanBn = cleanBnWord(bnWords.get(bi).text);
            if (cleanBn.isEmpty()) continue;
            String[] stemSuf = stripBnEnclitic(cleanBn);
            boolean hasPreservedClitic = stemSuf != null && PRESERVED_CLITICS.contains(stemSuf[1]);
            float b0 = bnIv[bi][0], b1 = bnIv[bi][1];
            for (int si = 0; si < accepted.size(); si++) {
                EnSpan sp = accepted.get(si);
                boolean matchedAlready = spanMatched[si];
                if (matchedAlready && hasPreservedClitic) continue;
                boolean beforeNear = b0 < sp.startSec && (sp.startSec - b1) <= ADJACENT_ECHO_GAP_SEC
                        && !isProtectedAnchorViolation(cleanBn, sp.firstEnClean)
                        && (matchedAlready ? isExactEchoMatch(cleanBn, sp.firstEnClean, safeLex)
                                : matchesEchoOrLoanword(cleanBn, sp.firstEnClean, safeLex));
                boolean afterNear = b1 > sp.endSec && (b0 - sp.endSec) <= ADJACENT_ECHO_GAP_SEC
                        && !isProtectedAnchorViolation(cleanBn, sp.lastEnClean)
                        && (matchedAlready ? isExactEchoMatch(cleanBn, sp.lastEnClean, safeLex)
                                : matchesEchoOrLoanword(cleanBn, sp.lastEnClean, safeLex));
                if (beforeNear || afterNear) {
                    bnOwner[bi] = si;
                    spanMatched[si] = true;
                    break;
                }
            }
        }

        // Merge in time order. Echoes have already been resolved with timestamps;
        // a second text-only dedup pass can delete distinct words and their clitics.
        ArrayList<String> out = new ArrayList<>(nBn + accepted.size());
        int si = 0;
        for (int bi = 0; bi < nBn; bi++) {
            int hit = bnOwner[bi];
            while (si < accepted.size()) {
                EnSpan sp = accepted.get(si);
                if (si > hit && (spanMatched[si] || sp.startSec + sp.endSec > bnIv[bi][0] + bnIv[bi][1])) break;
                out.add(mixMode && spanMatched[si]
                        ? buildEmittedSpanText(sp, enWords, enClean, enIv, bnWords, bnIv, bnOwner, si, safeLex)
                        : sp.text);
                si++;
            }
            if (hit < 0) {
                String cleanBn = bnWords.get(bi).text.trim();
                if (!cleanBn.isEmpty()) out.add(cleanBn);
            }
        }
        while (si < accepted.size()) out.add(accepted.get(si++).text);
        return normalizeSpaces(String.join(" ", out));
    }

    static float[][] effectiveIntervals(List<TimedWord> words) {
        int n = words.size();
        float[][] iv = new float[n][2];
        for (int i = 0; i < n; i++) {
            TimedWord w = words.get(i);
            float s = Math.max(0f, w.startSec);
            float e = Math.max(s, w.endSec);
            if (e - s < MIN_EFFECTIVE_WIDTH_SEC) {
                float nextStart = (i + 1 < n) ? Math.max(0f, words.get(i + 1).startSec) : -1f;
                float est = nextStart > s + 0.04f ? (nextStart - 0.01f) : (s + DEFAULT_SINGLE_WIDTH_SEC);
                e = Math.max(e, Math.min(s + MAX_SINGLE_WIDTH_SEC, est));
            }
            iv[i][0] = s;
            iv[i][1] = e;
        }
        return iv;
    }

    private static float[][] shiftIntervals(float[][] iv, float offset) {
        if (offset == 0f) return iv;
        float[][] out = new float[iv.length][2];
        for (int i = 0; i < iv.length; i++) {
            float s = Math.max(0f, iv[i][0] + offset);
            float e = Math.max(s, iv[i][1] + offset);
            out[i][0] = s;
            out[i][1] = e;
        }
        return out;
    }

    static float estimateClockOffsetSec(List<TimedWord> bnWords, float[][] bnIv,
            List<TimedWord> enWords, float[][] enIv, String[] enClean, Lexicon lex) {
        ArrayList<Float> deltas = new ArrayList<>();
        for (int j = 0; j < enWords.size(); j++) {
            String lo = enClean[j];
            if (lo.length() < 4) continue;
            float enMid = (enIv[j][0] + enIv[j][1]) * 0.5f;
            float bestAbs = Float.MAX_VALUE;
            float bestDelta = 0f;
            boolean found = false;
            for (int i = 0; i < bnWords.size(); i++) {
                float bnMid = (bnIv[i][0] + bnIv[i][1]) * 0.5f;
                float diff = bnMid - enMid;
                float absDiff = Math.abs(diff);
                if (absDiff > MAX_ANCHOR_SKEW_SEC || absDiff >= bestAbs) continue;
                String cleanBn = cleanBnWord(bnWords.get(i).text);
                if (!cleanBn.isEmpty() && matchesEnglishLoanword(cleanBn, lo, lex)) {
                    bestAbs = absDiff;
                    bestDelta = diff;
                    found = true;
                }
            }
            if (found) deltas.add(bestDelta);
        }
        if (deltas.isEmpty()) return 0f;
        Collections.sort(deltas);
        float median = deltas.get(deltas.size() / 2);
        return Math.max(-MAX_CLOCK_OFFSET_SEC, Math.min(MAX_CLOCK_OFFSET_SEC, median));
    }

    private static boolean shouldTakeWholeEnglish(List<TimedWord> enWords, String[] enClean, float[][] enIv,
            boolean[] validEn, float validRatio, List<TimedWord> bnWords, float[][] bnIv, Lexicon lex) {
        if (enWords.size() < 2 || validRatio < 0.80f) return false;
        if (hasOovGibberishRunOverBangla(enWords, enIv, validEn, bnWords, bnIv, lex)) return false;

        int nativeBnNonLoanCount = 0;
        boolean strongNativeParticleHit = false;
        for (int bi = 0; bi < bnWords.size(); bi++) {
            String cleanBn = cleanBnWord(bnWords.get(bi).text);
            if (cleanBn.isEmpty()) continue;
            float w0 = bnIv[bi][0] - WHOLE_EN_MATCH_WINDOW_SEC;
            float w1 = bnIv[bi][1] + WHOLE_EN_MATCH_WINDOW_SEC;

            String anchor = resolveProtectedAnchor(cleanBn);
            if (anchor != null) {
                Set<String> allowed = PROTECTED_BN_ALLOWED_EN.get(anchor);
                boolean matchedAnchor = false;
                for (int j = 0; j < enWords.size(); j++) {
                    if (enIv[j][1] < w0 || enIv[j][0] > w1) continue;
                    if (allowed != null && allowed.contains(enClean[j])) { matchedAnchor = true; break; }
                }
                if (!matchedAnchor) return false;
            }

            if (!isValidBanglaWord(cleanBn, lex)) continue;
            boolean matchesAlignedEn = false;
            boolean alignsShortEnArticle = false;
            for (int j = 0; j < enWords.size(); j++) {
                if (!validEn[j] || enIv[j][1] < w0 || enIv[j][0] > w1) continue;
                if (matchesEchoOrLoanword(cleanBn, enClean[j], lex)) { matchesAlignedEn = true; break; }
                if (matchesShortArticle(cleanBn, enClean[j])) {
                    alignsShortEnArticle = true;
                }
            }
            if (matchesAlignedEn || alignsShortEnArticle || isKnownLoanOutputSafe(cleanBn)) continue;
            nativeBnNonLoanCount++;
            if (NATIVE_BN_PARTICLES.contains(cleanBn) && !SHORT_BN_PARTICLES_ALIGNABLE_TO_EN.contains(cleanBn)) {
                strongNativeParticleHit = true;
            }
        }
        if (strongNativeParticleHit) return false;
        if (nativeBnNonLoanCount == 0) return true;
        if (bnWords.size() <= 4) return false;
        if (validRatio >= 0.90f && enWords.size() >= 4) {
            // Tolerate stray Zipformer hallucinations (e.g. "বাফ" for "of") on a clearly valid English sentence.
            return nativeBnNonLoanCount < 3 && nativeBnNonLoanCount * 3 <= bnWords.size();
        }
        return nativeBnNonLoanCount < 2;
    }

    private static String resolveProtectedAnchor(String cleanBn) {
        if (PROTECTED_BN_ANCHORS.contains(cleanBn)) return cleanBn;
        String[] stemSuf = stripBnEnclitic(cleanBn);
        return (stemSuf != null && PROTECTED_BN_ANCHORS.contains(stemSuf[0])) ? stemSuf[0] : null;
    }

    private static boolean isProtectedAnchorViolation(String cleanBn, String enLower) {
        String anchor = resolveProtectedAnchor(cleanBn);
        if (anchor == null) return false;
        Set<String> allowed = PROTECTED_BN_ALLOWED_EN.get(anchor);
        return allowed == null || !allowed.contains(enLower);
    }

    private static boolean isKnownLoanOutputSafe(String cleanBn) {
        try { return GboardRamblerLoanSpell.isKnownLoanOutput(cleanBn); }
        catch (Throwable ignored) { return false; }
    }

    private static boolean matchesShortArticle(String bn, String en) {
        return SHORT_BN_PARTICLES_ALIGNABLE_TO_EN.contains(bn)
                && ("a".equals(en) || "i".equals(en) || "of".equals(en) || "or".equals(en));
    }

    private static boolean bnMidInRange(float[][] bnIv, int bi, float s0, float s1) {
        float mid = (bnIv[bi][0] + bnIv[bi][1]) * 0.5f;
        return mid >= s0 && mid <= s1;
    }

    private static String buildEmittedSpanText(EnSpan sp, List<TimedWord> enWords, String[] enClean, float[][] enIv,
            List<TimedWord> bnWords, float[][] bnIv, int[] bnOwner, int spanIdx, Lexicon lex) {
        StringBuilder sb = new StringBuilder();
        boolean[] cliticUsed = new boolean[bnWords.size()];
        for (int k = sp.startIdx; k <= sp.endIdx; k++) {
            String raw = enWords.get(k).text.trim();
            if (raw.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(stripTrailingClausePunct(raw));
            String enLo = enClean[k];
            if (enLo.isEmpty()) continue;
            float w0 = Math.max(0f, enIv[k][0] - SPAN_LEAD_PAD_SEC);
            float w1 = enIv[k][1] + SPAN_TRAIL_PAD_SEC;
            for (int bi = 0; bi < bnWords.size(); bi++) {
                if (cliticUsed[bi] || bnOwner[bi] != spanIdx || !bnMidInRange(bnIv, bi, w0, w1)) continue;
                String[] stemSuf = stripBnEnclitic(cleanBnWord(bnWords.get(bi).text));
                if (stemSuf != null && PRESERVED_CLITICS.contains(stemSuf[1])
                        && matchesEchoOrLoanword(stemSuf[0], enLo, lex)
                        && !nextUncoveredMatches(bnWords, bnOwner, bi, stemSuf[1])) {
                    sb.append(' ').append(GboardRamblerLoanSpell.mixedSuffix(stemSuf[1]));
                    cliticUsed[bi] = true;
                    break;
                }
            }
        }
        return sb.length() > 0 ? sb.toString() : sp.text;
    }

    private static boolean nextUncoveredMatches(List<TimedWord> bnWords, int[] bnOwner, int bi, String suf) {
        for (int j = bi + 1; j < bnWords.size(); j++) {
            if (bnOwner[j] >= 0) continue;
            return suf.equals(cleanBnWord(bnWords.get(j).text));
        }
        return false;
    }

    private static boolean hasOovGibberishRunOverBangla(List<TimedWord> enWords, float[][] enIv,
            boolean[] validEn, List<TimedWord> bnWords, float[][] bnIv, Lexicon lex) {
        int i = 0;
        while (i < enWords.size()) {
            if (validEn[i]) { i++; continue; }
            int j = i;
            while (j < enWords.size() && !validEn[j]) j++;
            if (j - i >= 2) {
                float s0 = Math.max(0f, enIv[i][0] - SPAN_LEAD_PAD_SEC);
                float s1 = enIv[j - 1][1] + SPAN_TRAIL_PAD_SEC;
                int bnValid = 0;
                for (int bi = 0; bi < bnWords.size(); bi++) {
                    if (bnMidInRange(bnIv, bi, s0, s1) && isValidBanglaWord(bnWords.get(bi).text, lex)) bnValid++;
                }
                if (bnValid >= 2) return true;
            }
            i = j;
        }
        return false;
    }

    private static List<EnSpan> splitAndTrimSpan(int from, int to, List<TimedWord> enWords, float[][] enIv,
            String[] enClean, boolean[] contentEn, List<TimedWord> bnWords, float[][] bnIv, Lexicon lex) {
        int start = from, end = to;
        while (start <= end && (isEdgeStopwordOverNativeBn(start, enIv, enClean, bnWords, bnIv, lex)
                || isProtectedAnchorConflict(start, enIv, enClean, bnWords, bnIv)
                || isUnmatchedEdgeOverNativeBn(start, enIv, enClean, bnWords, bnIv, lex))) start++;
        while (end >= start && (isEdgeStopwordOverNativeBn(end, enIv, enClean, bnWords, bnIv, lex)
                || isProtectedAnchorConflict(end, enIv, enClean, bnWords, bnIv)
                || isUnmatchedEdgeOverNativeBn(end, enIv, enClean, bnWords, bnIv, lex))) end--;
        if (start > end) return Collections.emptyList();

        ArrayList<EnSpan> subs = new ArrayList<>();
        int segStart = start;
        for (int k = start + 1; k < end; k++) {
            if (isProtectedAnchorConflict(k, enIv, enClean, bnWords, bnIv)) {
                addSubSpan(subs, segStart, k - 1, enWords, enIv, enClean, contentEn);
                segStart = k + 1;
            }
        }
        addSubSpan(subs, segStart, end, enWords, enIv, enClean, contentEn);
        return subs;
    }

    private static void addSubSpan(List<EnSpan> out, int si, int ei, List<TimedWord> enWords,
            float[][] enIv, String[] enClean, boolean[] contentEn) {
        if (si > ei) return;
        StringBuilder sb = new StringBuilder();
        int wc = 0, cc = 0;
        String firstEn = "", lastEn = "";
        for (int k = si; k <= ei; k++) {
            String raw = enWords.get(k).text.trim();
            if (raw.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(stripTrailingClausePunct(raw));
            if (wc == 0) firstEn = enClean[k];
            lastEn = enClean[k];
            wc++;
            if (contentEn[k]) cc++;
        }
        if (wc == 0) return;
        float s0 = Math.max(0f, enIv[si][0] - SPAN_LEAD_PAD_SEC);
        float s1 = enIv[ei][1] + SPAN_TRAIL_PAD_SEC;
        out.add(new EnSpan(si, ei, s0, s1, sb.toString(), wc, cc, firstEn, lastEn));
    }

    private static boolean isEdgeStopwordOverNativeBn(int idx, float[][] enIv, String[] enClean,
            List<TimedWord> bnWords, float[][] bnIv, Lexicon lex) {
        String lo = enClean[idx];
        if (!EDGE_TRIM_STOPWORDS.contains(lo)) return false;
        float s0 = Math.max(0f, enIv[idx][0] - SPAN_LEAD_PAD_SEC);
        float s1 = enIv[idx][1] + SPAN_TRAIL_PAD_SEC;
        for (int bi = 0; bi < bnWords.size(); bi++) {
            if (!bnMidInRange(bnIv, bi, s0, s1)) continue;
            String cleanBn = cleanBnWord(bnWords.get(bi).text);
            if (!cleanBn.isEmpty() && !matchesEchoOrLoanword(cleanBn, lo, lex)
                    && (NATIVE_BN_PARTICLES.contains(cleanBn) || lex.isBanglaWord(cleanBn))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isProtectedAnchorConflict(int idx, float[][] enIv, String[] enClean,
            List<TimedWord> bnWords, float[][] bnIv) {
        String lo = enClean[idx];
        float s0 = Math.max(0f, enIv[idx][0] - SPAN_LEAD_PAD_SEC);
        float s1 = enIv[idx][1] + SPAN_TRAIL_PAD_SEC;
        for (int bi = 0; bi < bnWords.size(); bi++) {
            if (!bnMidInRange(bnIv, bi, s0, s1)) continue;
            String cleanBn = cleanBnWord(bnWords.get(bi).text);
            if (!cleanBn.isEmpty() && isProtectedAnchorViolation(cleanBn, lo)) return true;
        }
        return false;
    }

    private static boolean isUnmatchedEdgeOverNativeBn(int idx, float[][] enIv, String[] enClean,
            List<TimedWord> bnWords, float[][] bnIv, Lexicon lex) {
        if (isProtectedAnchorConflict(idx, enIv, enClean, bnWords, bnIv)) return true;
        String lo = enClean[idx];
        float s0 = Math.max(0f, enIv[idx][0] - SPAN_LEAD_PAD_SEC);
        float s1 = enIv[idx][1] + SPAN_TRAIL_PAD_SEC;
        int ov = 0;
        for (int bi = 0; bi < bnWords.size(); bi++) {
            if (!bnMidInRange(bnIv, bi, s0, s1)) continue;
            String cleanBn = cleanBnWord(bnWords.get(bi).text);
            if (cleanBn.isEmpty()) continue;
            ov++;
            if (!isValidBanglaWord(cleanBn, lex) || matchesEchoOrLoanword(cleanBn, lo, lex)) return false;
        }
        return ov > 0;
    }

    private static boolean shouldAcceptSpan(EnSpan sp, List<TimedWord> enWords, String[] enClean,
            List<TimedWord> bnWords, float[][] bnIv, boolean mixMode, Lexicon lex) {
        ArrayList<String> ovBn = new ArrayList<>();
        int bnOov = 0, bnNativeValid = 0, bnFuzzyNativeValid = 0, loanMatches = 0, exactLoanMatches = 0, knownLoanHits = 0;
        for (int bi = 0; bi < bnWords.size(); bi++) {
            if (!bnMidInRange(bnIv, bi, sp.startSec, sp.endSec)) continue;
            String cleanBn = cleanBnWord(bnWords.get(bi).text);
            if (cleanBn.isEmpty()) continue;
            ovBn.add(cleanBn);
            boolean matched = false, exactMatched = false;
            boolean knownLoan = isKnownLoanOutputSafe(cleanBn);
            for (int k = sp.startIdx; k <= sp.endIdx; k++) {
                if (enClean[k].length() >= 2 && matchesEchoOrLoanword(cleanBn, enClean[k], lex)) {
                    matched = true;
                    if (isExactEchoOrStemMatch(cleanBn, enClean[k], lex)) exactMatched = true;
                    break;
                }
            }
            if (matched) loanMatches++;
            if (exactMatched) exactLoanMatches++;
            if (knownLoan && matched) knownLoanHits++;
            if (isValidBanglaWord(cleanBn, lex)) {
                if (!knownLoan && !exactMatched) {
                    if (isLoanwordSpelling(cleanBn, sp, enClean, lex)) bnFuzzyNativeValid++;
                    else bnNativeValid++;
                }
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
                    if (isExactEchoMatch(joinedBn, enClean[k], lex)) exactLoanMatches++;
                    break;
                }
            }
        }
        for (String cleanBn : ovBn) {
            String anchor = resolveProtectedAnchor(cleanBn);
            if (anchor == null) continue;
            Set<String> allowed = PROTECTED_BN_ALLOWED_EN.get(anchor);
            boolean matchedAnchor = false;
            for (int k = sp.startIdx; k <= sp.endIdx; k++) {
                if (allowed != null && allowed.contains(enClean[k])) { matchedAnchor = true; break; }
            }
            if (!matchedAnchor) return false;
        }
        if (sp.wordCount >= 3) {
            boolean majorityEn = bnNativeValid == 0 || (bnOov + loanMatches) * 2 >= sp.wordCount || bnNativeValid * 2 < sp.wordCount;
            return mixMode ? majorityEn : (majorityEn && (bnOov >= 1 || bnNativeValid == 0 || loanMatches >= 2));
        }
        int effNativeMix = bnNativeValid + bnFuzzyNativeValid;
        if (sp.wordCount == 2) {
            if (sp.contentCount < 1) return false;
            return mixMode
                    ? (effNativeMix == 0 || exactLoanMatches >= 2 || (loanMatches >= 1 && (bnOov >= 1 || knownLoanHits >= 1)))
                    : (bnOov >= 1 || (loanMatches >= 2 && bnNativeValid == 0));
        }
        if (sp.contentCount < 1) return false;
        if (ovBn.size() == 1 && isProtectedAnchorViolation(ovBn.get(0), sp.firstEnClean)) return false;
        if (!mixMode) return bnOov >= 1 && loanMatches >= 1;
        // On Mix keyboard, never let a fuzzy 1-word English guess overwrite a valid native Bangla word.
        return (bnOov >= 1 && loanMatches >= 1) || knownLoanHits >= 1 || (exactLoanMatches >= 1 && effNativeMix == 0);
    }

    private static boolean isExactEchoOrStemMatch(String cleanBn, String enLower, Lexicon lex) {
        if (isExactEchoMatch(cleanBn, enLower, lex)) return true;
        String[] stemSuf = stripBnEnclitic(cleanBn);
        return stemSuf != null && isExactEchoMatch(stemSuf[0], enLower, lex);
    }

    public static boolean containsLatinLetters(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) return true;
        }
        return false;
    }

    public static boolean shouldCheckBanglaFallbackForEnglish(String enText) {
        return shouldCheckBanglaFallbackForEnglish(enText, DEFAULT_LEXICON);
    }

    static boolean shouldCheckBanglaFallbackForEnglish(String enText, Lexicon lex) {
        if (enText == null || enText.trim().isEmpty()) return false;
        Lexicon safeLex = lex == null ? DEFAULT_LEXICON : lex;
        int total = 0, valid = 0;
        for (String tok : enText.trim().split("\\s+")) {
            String lo = cleanAsciiWord(tok);
            if (lo.isEmpty()) continue;
            total++;
            if (SUSPICIOUS_BANGLISH_TOKENS.contains(lo)) return true;
            if (safeLex.isEnglishWord(lo)) valid++;
        }
        if (total == 0) return true;
        if (total == 1) return valid == 0;
        return (valid / (float) total) < 0.85f;
    }

    /**
     * For English-keyboard Auto mode: keeps clean English verbatim, and when Bangla speech is detected,
     * fuses any genuine English spans with TinyASR's accurate Bangla and outputs phonetic Banglish.
     */
    public static String fuseEnglishKeyboardAutoBangla(TimedTranscript bn, TimedTranscript en) {
        return fuseEnglishKeyboardAutoBangla(bn, en, DEFAULT_LEXICON);
    }

    static String fuseEnglishKeyboardAutoBangla(TimedTranscript bn, TimedTranscript en, Lexicon lex) {
        TimedTranscript safeBn = bn == null ? TimedTranscript.EMPTY : bn;
        TimedTranscript safeEn = en == null ? TimedTranscript.EMPTY : en;
        Lexicon safeLex = lex == null ? DEFAULT_LEXICON : lex;
        String bnText = safeBn.text.trim(), enText = safeEn.text.trim();
        if (bnText.isEmpty()) return enText;
        if (enText.isEmpty()) return GboardRamblerBanglaToLatin.transliterate(bnText);

        int enTotal = 0, enValid = 0;
        boolean hasBanglishCue = false;
        for (String tok : enText.split("\\s+")) {
            String lo = cleanAsciiWord(tok);
            if (lo.isEmpty()) continue;
            enTotal++;
            if (SUSPICIOUS_BANGLISH_TOKENS.contains(lo)) hasBanglishCue = true;
            if (safeLex.isEnglishWord(lo)) enValid++;
        }
        int bnTotal = 0, bnValid = 0;
        for (String tok : bnText.split("\\s+")) {
            String bw = cleanBnWord(tok);
            if (bw.isEmpty()) continue;
            bnTotal++;
            if (isValidBanglaWord(bw, safeLex)) bnValid++;
        }
        float enRatio = enTotal == 0 ? 0f : (enValid / (float) enTotal);
        float bnRatio = bnTotal == 0 ? 0f : (bnValid / (float) bnTotal);
        if (!hasBanglishCue && enTotal >= 2 && enRatio >= 0.85f && bnRatio < 0.60f) return enText;
        if (bnValid >= 1 && bnRatio >= 0.50f && (hasBanglishCue || bnRatio > enRatio || enRatio < 0.72f)) {
            String fused = fuse(safeBn, safeEn, true, safeLex);
            return GboardRamblerBanglaToLatin.transliterate(fused);
        }
        return enText;
    }

    private static boolean isLoanwordSpelling(String cleanBn, EnSpan sp, String[] enClean, Lexicon lex) {
        for (int k = sp.startIdx; k <= sp.endIdx; k++) {
            if (matchesEchoOrLoanword(cleanBn, enClean[k], lex)) return true;
        }
        return false;
    }

    static String[] stripBnEnclitic(String cleanBn) {
        if (cleanBn == null || cleanBn.isEmpty()) return null;
        for (String suf : BN_ENCLITIC_SUFFIXES) {
            if (cleanBn.length() >= suf.length() + 2 && cleanBn.endsWith(suf)) {
                return new String[] {cleanBn.substring(0, cleanBn.length() - suf.length()), suf};
            }
        }
        return null;
    }

    static boolean matchesEchoOrLoanword(String bnWord, String enLower, Lexicon lex) {
        if (bnWord == null || bnWord.isEmpty() || enLower == null || enLower.isEmpty()) return false;
        Set<String> echoes = SHORT_EN_BN_ECHOES.get(enLower);
        if (echoes != null) {
            if (echoes.contains(bnWord)) return true;
            String skBn = normalizeBnSkeleton(bnWord);
            for (String e : echoes) {
                if (skBn.equals(normalizeBnSkeleton(e))) return true;
            }
            String[] stemSuf = stripBnEnclitic(bnWord);
            if (stemSuf != null && echoes.contains(stemSuf[0])) return true;
        }
        return enLower.length() >= 3 && matchesEnglishLoanword(bnWord, enLower, lex);
    }

    static boolean matchesEnglishLoanword(String bnWord, String enLower, Lexicon lex) {
        if (bnWord == null || enLower == null || enLower.length() < 3) return false;
        String g2p = lex.englishToPhoneticBangla(enLower);
        if (g2p == null || g2p.isEmpty()) return false;
        if (matchesPhoneticTarget(bnWord, g2p)) return true;
        String[] stemSuf = stripBnEnclitic(bnWord);
        return stemSuf != null && matchesPhoneticTarget(stemSuf[0], g2p);
    }

    private static boolean isExactEchoMatch(String bnWord, String enLower, Lexicon lex) {
        if (bnWord == null || bnWord.isEmpty() || enLower == null || enLower.isEmpty()) return false;
        Set<String> echoes = SHORT_EN_BN_ECHOES.get(enLower);
        if (echoes != null) {
            if (echoes.contains(bnWord)) return true;
            String skBn = normalizeBnSkeleton(bnWord);
            for (String e : echoes) if (skBn.equals(normalizeBnSkeleton(e))) return true;
        }
        if (enLower.length() < 3) return false;
        String g2p = lex.englishToPhoneticBangla(enLower);
        if (g2p == null || g2p.isEmpty()) return false;
        String skBn = normalizeBnSkeleton(bnWord), skG2p = normalizeBnSkeleton(g2p);
        return !skBn.isEmpty() && skBn.equals(skG2p);
    }

    private static boolean matchesPhoneticTarget(String bnWord, String g2p) {
        String skBn = normalizeBnSkeleton(bnWord), skG2p = normalizeBnSkeleton(g2p);
        if (skBn.isEmpty() || skG2p.isEmpty()) return false;
        if (skBn.equals(skG2p)) return true;
        int minLen = Math.min(skBn.length(), skG2p.length());
        if (minLen >= 3 && levenshtein(skBn, skG2p) <= Math.max(1, minLen / 3)) return true;
        String cBn = foldConsonants(stripMatras(skBn)), cG2p = foldConsonants(stripMatras(skG2p));
        int cMin = Math.min(cBn.length(), cG2p.length());
        if (cMin >= 3 && cBn.equals(cG2p)) return true;
        return cMin >= 5 && levenshtein(cBn, cG2p) <= Math.max(1, cMin / 4);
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

    private static String foldConsonants(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case 'ফ' -> sb.append('প');
                case 'ভ' -> sb.append('ব');
                case 'খ' -> sb.append('ক');
                case 'ঘ' -> sb.append('গ');
                case 'থ' -> sb.append('ত');
                case 'ধ' -> sb.append('দ');
                case 'ঠ' -> sb.append('ট');
                case 'ঢ' -> sb.append('ড');
                case 'ছ' -> sb.append('চ');
                case 'ঝ' -> sb.append('জ');
                default -> sb.append(c);
            }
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

/*
 * 100%-offline on-device Bangla AI Rewrite Engine (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLM;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPunctuation;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic 100%-offline Bangla/mixed-script rewriting across five modes:
 * {@link #MODE_PROOFREAD}, {@link #MODE_FORMAL}, {@link #MODE_CASUAL},
 * {@link #MODE_SHORTER}, and {@link #MODE_SUMMARIZE}.
 * Protects {@code @handles}, {@code #tags}, URLs, emails, numeric codes, and user
 * dictionary words from mutation.
 */
public final class RamblerBanglaRewriteEngine {
    public static final String MODE_PROOFREAD = "proofread";
    public static final String MODE_FORMAL = "formal";
    public static final String MODE_CASUAL = "casual";
    public static final String MODE_SHORTER = "shorter";
    public static final String MODE_SUMMARIZE = "summarize";

    private static final char SENTINEL_START = '\uE000';
    private static final char SENTINEL_END = '\uE001';

    private static final Pattern URL_PATTERN = Pattern.compile(
            "(?i)(?:https?://|ftp://|www\\.)[^\\s<>\"'\\)\\]]+");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    private static final Pattern MENTION_OR_TAG_PATTERN = Pattern.compile(
            "(?<![\\p{L}\\d_\\u0980-\\u09FF])[@#][A-Za-z0-9_\\u0980-\\u09FF][A-Za-z0-9_.\\-\\u0980-\\u09FF]*");
    private static final Pattern NUMERIC_CODE_PATTERN = Pattern.compile(
            "(?<![\\p{L}\\d\\u0980-\\u09FF" + SENTINEL_START + SENTINEL_END + "])"
                    + "(?:[0-9]{2,}[.:/-][0-9]+(?:[.:/-][0-9]+)*"
                    + "|[\\u09E6-\\u09EF]{1,2}:[\\u09E6-\\u09EF]{2}"
                    + "|[0-9]{3,}"
                    + "|[\\u09E6-\\u09EF]{4,})"
                    + "(?![\\p{L}\\d\\u0980-\\u09FF" + SENTINEL_START + SENTINEL_END + "])");

    private static final Pattern SPACE_BEFORE_PUNCT = Pattern.compile("\\s+([,.;:!?।॥])");
    private static final Pattern MULTI_SPACES = Pattern.compile("[ \\t]{2,}");
    private static final Pattern MULTI_COMMAS = Pattern.compile("\\s*,\\s*(?:,\\s*)+");
    private static final Pattern EN_CONTRACTION_PATTERN = Pattern.compile(
            "(?i)\\b(don't|can't|won't|didn't|doesn't|isn't|aren't|wasn't|weren't|"
                    + "haven't|hasn't|hadn't|wouldn't|couldn't|shouldn't|"
                    + "i'm|you're|we're|they're|it's|that's|there's|what's|who's|"
                    + "i've|you've|we've|they've|i'll|you'll|we'll|they'll|"
                    + "i'd|you'd|let's|gonna|wanna|gotta)\\b");

    private static final Pattern EN_SHORTER_FILLERS = Pattern.compile(
            "(?i)(?:^|(?<=\\s|[(\\[\"']))(?:as a matter of fact|at the end of the day|"
                    + "to be honest|in my opinion|in fact|more or less|pretty much|"
                    + "kind of|sort of|you know|basically|literally|actually|honestly)"
                    + "(?=$|[\\s,.;:!?)'\"\\]])");

    private static final Pattern BN_SHORTER_PHRASES = Pattern.compile(
            "(?u)(?:^|(?<=\\s|[।,]))(?:"
                    + "সত্যি বলতে গেলে|এক কথায় বলতে গেলে|সত্যি বলতে|বলতে গেলে|"
                    + "যাই হোক|যাইহোক|মোটামুটি|সাধারণত|একটুখানি|একটু যদি|কোনোভাবেই যেন|"
                    + "আমি বলতে চাচ্ছিলাম যে|আমি বলতে চাই যে|আপনাকে জানাতে চাই যে|জানাতে চাই যে|"
                    + "একটা কথা বলার ছিল যে|একটা কথা বলার ছিল|মূলত আসলে|ইয়ে মানে)"
                    + "(?=$|[\\s।,.;:!?])");

    private static final Map<String, String> EN_CONTRACTIONS = buildEnContractions();
    private static final Map<String, String> CASUAL_TO_FORMAL_PRONOUNS = buildCasualToFormalPronouns();
    private static final Map<String, String> FORMAL_TO_CASUAL_PRONOUNS = buildFormalToCasualPronouns();
    private static final Map<String, String> CASUAL_TO_FORMAL_VERBS = buildCasualToFormalVerbs();
    private static final Map<String, String> FORMAL_TO_CASUAL_2ND_VERBS = buildFormalToCasual2ndVerbs();
    private static final Map<String, String> FORMAL_TO_CASUAL_3RD_VERBS = buildFormalToCasual3rdVerbs();

    private static final Set<String> SECOND_OR_HONORIFIC_PRONOUNS = unmodifiableSet(
            "তুমি", "তোমার", "তোমাকে", "তোমায়", "তোমরা", "তোমাদের",
            "তুই", "তোর", "তোকে", "তোরা", "তোদের",
            "আপনি", "আপনার", "আপনাকে", "আপনারা", "আপনাদের",
            "উনি", "উনার", "উনাকে", "উনারা", "উনাদের",
            "তিনি", "তাঁর", "তাঁকে", "তাঁরা", "তাঁদের",
            "স্যার", "ম্যাডাম", "জনাব");

    private static final Set<String> FORMAL_SECOND_PRONOUNS = unmodifiableSet(
            "আপনি", "আপনার", "আপনাকে", "আপনারা", "আপনাদের");

    private static final Set<String> THIRD_HONORIFIC_PRONOUNS = unmodifiableSet(
            "উনি", "উনার", "উনাকে", "উনারা", "উনাদের",
            "তিনি", "তাঁর", "তাঁকে", "তাঁরা", "তাঁদের");

    private static final Set<String> INANIMATE_SUBJECTS = unmodifiableSet(
            "বৃষ্টি", "সমস্যা", "কাজটা", "কাজ", "সময়", "দেরি", "ভালো", "খারাপ", "ঠিক",
            "এটা", "ওটা", "সেটা", "কিছু", "সব", "লাভ", "ক্ষতি", "অসুবিধা", "দরকার", "প্রয়োজন");

    private static final Set<String> AMBIGUOUS_BE_LE_VERBS = unmodifiableSet(
            "হবে", "লাগবে", "চলবে", "পড়বে", "মিলবে", "থাকবে",
            "হলে", "করলে", "গেলে", "বললে", "দিলে", "নিলে", "দেখলে", "আসলে", "থাকলে", "পারলে", "চাইলে");

    private static final Set<String> CONDITIONAL_ONLY_LE = unmodifiableSet(
            "হলে", "সম্ভব", "চাইলে");

    private static final Set<String> O_FOLLOWING_VERBS = unmodifiableSet(
            "আসে", "আসছে", "এসেছে", "আসবে", "যায়", "যাচ্ছে", "গেছে", "যাবে",
            "করে", "করছে", "করেছে", "করবে", "বলে", "বলছে", "বলেছে", "বলবে",
            "দেয়", "দিচ্ছে", "দিয়েছে", "দেবে", "দিবে", "নেয়", "নিচ্ছে", "নিয়েছে", "নেবে",
            "থাকে", "থাকছে", "থাকবে", "পারে", "পারছে", "পারবে", "দেখে", "দেখছে", "দেখেছে", "দেখবে",
            "জানে", "খায়", "খাচ্ছে", "খেয়েছে", "খাবে", "পড়ে", "পড়ছে", "পড়েছে", "পড়বে",
            "হয়", "হচ্ছে", "হয়েছে", "আছে", "ছিল", "এখন", "আজ", "কাল", "খুব", "ভালো", "না");

    private static final Set<String> O_CLAUSE_STARTERS = unmodifiableSet(
            "যে", "যদি", "কিন্তু", "কারণ", "তাহলে", "আসলে", "তবে", "এখন", "এবং", "আর");

    private static final Set<String> NON_VERB_UN_WORDS = unmodifiableSet(
            "আগুন", "বেগুন", "সাবুন", "মামুন", "হারুন", "তরুণ", "করুণ",
            "ফাল্গুন", "জুন", "শগুন", "দ্বিগুণ", "তিনগুণ", "নতুন", "ধুন", "গুণ", "চুন");

    private static final Set<String> NON_VERB_BEN_WORDS = unmodifiableSet(
            "ওভেন", "সেভেন", "ইলেভেন", "হ্যাভেন", "ড্রাইভেন", "হোসেন", "মোহসেন");

    private static final Set<String> ASLE_KEEP_PREV = unmodifiableSet(
            "তুমি", "আপনি", "সে", "ও", "উনি", "তিনি", "তুই", "কেউ", "সবাই",
            "ভাই", "বন্ধু", "কাল", "আজ", "পরে", "এখন", "এখানে", "বাসায়", "বাড়িতে", "অফিসে");

    private static final Set<String> MANE_KEEP_PREV = unmodifiableSet(
            "এর", "তার", "এটার", "কথার", "শব্দের", "বাক্যের");

    private static final Set<String> MANE_KEEP_NEXT = unmodifiableSet(
            "কী", "কি", "হলো", "হল", "হয়", "নেই", "আছে", "বোঝায়", "করো", "করেন");

    private static final Set<String> STOPWORDS = unmodifiableSet(
            "আমি", "আমরা", "তুমি", "তোমরা", "আপনি", "আপনারা", "সে", "তারা", "ও", "ওরা", "উনি",
            "এটা", "ওটা", "সেটা", "এই", "ওই", "সেই", "যে", "যার", "যা", "কি", "কী", "কে", "কেন",
            "আর", "এবং", "বা", "কিন্তু", "তবে", "যদি", "তাহলে", "কারণ", "জন্য", "থেকে", "দিয়ে",
            "করে", "হয়", "হয়েছে", "হবে", "আছে", "নেই", "না", "নি", "তো", "একটা", "একটি",
            "কিছু", "সব", "অনেক", "খুব", "আরও", "এখন", "তার", "এর", "তা", "হলো", "ছিল", "বলে",
            "the", "a", "an", "is", "are", "was", "were", "be", "been", "to", "of", "and",
            "or", "in", "on", "at", "for", "with", "this", "that", "it", "i", "you", "we", "they");

    private static final String[][] SHORTER_REPLACEMENTS = {
            {"এই মুহূর্তে", "এখন"},
            {"খুব শীঘ্রই", "শীঘ্রই"},
            {"খুব তাড়াতাড়ি", "দ্রুত"},
            {"যত তাড়াতাড়ি সম্ভব", "দ্রুত"},
            {"অনেক অনেক ধন্যবাদ", "অসংখ্য ধন্যবাদ"},
            {"অসংখ্য অসংখ্য ধন্যবাদ", "অসংখ্য ধন্যবাদ"},
            {"যদি সম্ভব হয় তাহলে", "সম্ভব হলে"},
            {"যদি সম্ভব হয়", "সম্ভব হলে"},
            {"দয়া করে আমাকে একটু", "দয়া করে"},
            {"কোনো ধরনের কোনো", "কোনো"},
            {"সব কিছু মিলিয়ে", "সব মিলিয়ে"},
            {"এই কারণেই", "তাই"},
            {"সেই জন্যই", "তাই"}
    };

    /** Result of an on-device rewrite invocation. */
    public static final class RewriteResult {
        public final String original;
        public final String rewritten;
        public final String mode;
        public final boolean changed;
        public final long elapsedMs;

        public RewriteResult(
                String original, String rewritten, String mode, boolean changed, long elapsedMs) {
            this.original = original == null ? "" : original;
            this.rewritten = rewritten == null ? "" : rewritten;
            this.mode = mode == null ? MODE_PROOFREAD : mode;
            this.changed = changed;
            this.elapsedMs = Math.max(0L, elapsedMs);
        }
    }

    private static final class MaskedPayload {
        final String maskedText;
        final List<String> entities;

        MaskedPayload(String maskedText, List<String> entities) {
            this.maskedText = maskedText;
            this.entities = entities;
        }
    }

    private RamblerBanglaRewriteEngine() {}

    public static String displayModeLabel(String mode) {
        String norm = RamblerBanglaAiSettings.normalizeRewriteMode(mode);
        switch (norm) {
            case MODE_FORMAL:
                return "Formal";
            case MODE_CASUAL:
                return "Casual";
            case MODE_SHORTER:
                return "Shorter";
            case MODE_SUMMARIZE:
                return "Summarize";
            case MODE_PROOFREAD:
            default:
                return "Proofread";
        }
    }

    public static RewriteResult rewrite(Context ctx, String text, String mode) {
        long t0 = System.nanoTime();
        String normMode = RamblerBanglaAiSettings.normalizeRewriteMode(mode);
        if (text == null || text.trim().isEmpty()) {
            long elapsed = (System.nanoTime() - t0) / 1_000_000L;
            String orig = text == null ? "" : text;
            return new RewriteResult(orig, orig, normMode, false, elapsed);
        }

        String originalNfc = Normalizer.normalize(text, Normalizer.Form.NFC);
        Set<String> protectedWords = loadProtectedUserWords(ctx);
        MaskedPayload masked = maskProtectedEntities(originalNfc);

        String out;
        switch (normMode) {
            case MODE_FORMAL:
                out = rewriteFormal(masked.maskedText, protectedWords);
                break;
            case MODE_CASUAL:
                out = rewriteCasual(masked.maskedText, protectedWords);
                break;
            case MODE_SHORTER:
                out = rewriteShorter(masked.maskedText, protectedWords);
                break;
            case MODE_SUMMARIZE:
                out = rewriteSummarize(masked.maskedText, protectedWords);
                break;
            case MODE_PROOFREAD:
            default:
                out = proofreadMasked(masked.maskedText, protectedWords, true);
                break;
        }

        String restored = unmaskProtectedEntities(out, masked.entities);
        String finalText = Normalizer.normalize(restored, Normalizer.Form.NFC).trim();
        if (finalText.isEmpty() && !originalNfc.trim().isEmpty()) {
            finalText = originalNfc.trim();
        }
        long elapsed = (System.nanoTime() - t0) / 1_000_000L;
        return new RewriteResult(text, finalText, normMode, !finalText.equals(text), elapsed);
    }

    private static String proofreadMasked(
            String maskedText, Set<String> protectedWords, boolean allowAutoPunct) {
        String work = maskedText;
        HexSpokenCleanup.CleanupResult cleanup = HexSpokenCleanup.clean(
                work, "bn", true, true, false, protectedWords);
        if (!cleanup.clearedAll && !cleanup.text.isEmpty()) {
            work = cleanup.text;
        }
        if (GboardRamblerPayloadCodec.containsBengali(work)) {
            work = GboardRamblerBanglaNormalizer.normalize(work, false);
            if (allowAutoPunct) {
                work = GboardRamblerPunctuation.punctuate(work, GboardRamblerPunctuation.MODE_SMART);
            }
            work = normalizeSentencePeriodsToDari(work);
        }
        work = cleanupWhitespaceAndPunct(work);
        return Normalizer.normalize(work, Normalizer.Form.NFC);
    }

    private static String rewriteFormal(String maskedText, Set<String> protectedWords) {
        String work = proofreadMasked(maskedText, protectedWords, true);
        work = expandEnglishContractions(work);
        work = transformBanglaRegister(work, true, protectedWords);
        if (GboardRamblerPayloadCodec.containsBengali(work)) {
            work = normalizeSentencePeriodsToDari(work);
        }
        work = ensureTerminalPunctuation(work);
        return cleanupWhitespaceAndPunct(work);
    }

    private static String rewriteCasual(String maskedText, Set<String> protectedWords) {
        boolean hadTerminal = hasTerminalPunctuation(maskedText);
        String work = proofreadMasked(maskedText, protectedWords, hadTerminal);
        work = work.replace("অনুগ্রহপূর্বক", "একটু").replace("অনুগ্রহ করে", "একটু");
        work = transformBanglaRegister(work, false, protectedWords);
        if (GboardRamblerPayloadCodec.containsBengali(work)) {
            work = normalizeSentencePeriodsToDari(work);
        }
        return cleanupWhitespaceAndPunct(work);
    }

    private static String rewriteShorter(String maskedText, Set<String> protectedWords) {
        String work = proofreadMasked(maskedText, protectedWords, false);
        work = stripProtectedBanglaAsleMane(work, protectedWords);
        work = stripRegexProtected(work, BN_SHORTER_PHRASES, protectedWords);
        work = stripRegexProtected(work, EN_SHORTER_FILLERS, protectedWords);
        for (String[] pair : SHORTER_REPLACEMENTS) {
            if (work.contains(pair[0]) && !protectedWords.contains(pair[0])) {
                work = replaceBoundedPhrase(work, pair[0], pair[1]);
            }
        }
        work = deduplicateAdjacentClauses(work);
        work = MULTI_COMMAS.matcher(work).replaceAll(", ");
        work = cleanupWhitespaceAndPunct(work);
        if (work.startsWith(",") || work.startsWith("।")) {
            work = work.substring(1).trim();
        }
        if (GboardRamblerPayloadCodec.containsBengali(work)) {
            work = normalizeSentencePeriodsToDari(work);
        }
        return work;
    }

    private static String rewriteSummarize(String maskedText, Set<String> protectedWords) {
        String cleaned = proofreadMasked(maskedText, protectedWords, false);
        List<String> sentences = splitSentences(cleaned);
        if (sentences.size() <= 1) {
            return rewriteShorter(maskedText, protectedWords);
        }

        int n = sentences.size();
        Map<String, Integer> docTf = new HashMap<>();
        List<List<String>> sentWords = new ArrayList<>(n);
        for (String s : sentences) {
            List<String> words = tokenizeContentWords(s);
            sentWords.add(words);
            for (String w : words) {
                if (!STOPWORDS.contains(w.toLowerCase(Locale.ROOT))) {
                    Integer prev = docTf.get(w);
                    docTf.put(w, prev == null ? 1 : prev + 1);
                }
            }
        }

        double[] scores = new double[n];
        for (int i = 0; i < n; i++) {
            List<String> words = sentWords.get(i);
            double score = 0.0;
            int contentCount = 0;
            for (String w : words) {
                String lower = w.toLowerCase(Locale.ROOT);
                if (STOPWORDS.contains(lower)) continue;
                contentCount++;
                int tf = docTf.containsKey(w) ? docTf.get(w) : 1;
                double rarity = GboardRamblerPayloadCodec.containsBengali(w)
                        ? Math.max(0.5, -GboardRamblerBanglaLM.wordUnigramLogP(w))
                        : 3.5;
                score += (1.0 + Math.log(tf)) * rarity;
            }
            score = score / Math.sqrt(Math.max(1, contentCount));
            if (i == 0) score += 1.25;
            else if (i == 1) score += 0.45;
            else if (n >= 4 && i == n - 1) score += 0.25;
            score += countEntitiesInSentence(sentences.get(i)) * 0.75;
            scores[i] = score;
        }

        int targetCount = n >= 4 ? Math.min(3, Math.max(2, (n + 1) / 3)) : 1;
        List<Integer> rankedIndices = new ArrayList<>(n);
        for (int i = 0; i < n; i++) rankedIndices.add(i);
        Collections.sort(rankedIndices, (a, b) -> {
            int cmp = Double.compare(scores[b], scores[a]);
            return cmp != 0 ? cmp : Integer.compare(a, b);
        });

        List<Integer> chosen = new ArrayList<>(rankedIndices.subList(0, targetCount));
        Collections.sort(chosen);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chosen.size(); i++) {
            String sent = ensureTerminalPunctuation(sentences.get(chosen.get(i)).trim());
            if (n >= 4) {
                if (i > 0) sb.append('\n');
                sb.append("• ").append(sent);
            } else {
                if (i > 0) sb.append(' ');
                sb.append(sent);
            }
        }
        return sb.toString();
    }

    private static String transformBanglaRegister(
            String text, boolean toFormal, Set<String> protectedWords) {
        if (text.isEmpty() || !GboardRamblerPayloadCodec.containsBengali(text)) {
            return text;
        }
        // Split into clause chunks preserving separators (।, ?, !, ,, ;, \n)
        StringBuilder out = new StringBuilder(text.length() + 16);
        int n = text.length();
        int start = 0;
        for (int i = 0; i <= n; i++) {
            boolean end = (i == n);
            char c = end ? 0 : text.charAt(i);
            if (end || c == '\u0964' || c == '\u0965' || c == '?' || c == '!'
                    || c == ',' || c == ';' || c == '\n' || c == '\r'
                    || (c == '.' && !isEmbeddedDot(text, i))) {
                if (i > start) {
                    out.append(transformBanglaClause(text.substring(start, i), toFormal, protectedWords));
                }
                if (!end) out.append(c);
                start = i + 1;
            }
        }
        return out.toString();
    }

    private static String transformBanglaClause(
            String clause, boolean toFormal, Set<String> protectedWords) {
        // Tokenize preserving exact whitespace
        ArrayList<String> parts = new ArrayList<>();
        ArrayList<Boolean> isWord = new ArrayList<>();
        int n = clause.length();
        for (int i = 0; i < n; ) {
            boolean ws = Character.isWhitespace(clause.charAt(i));
            int j = i + 1;
            while (j < n && Character.isWhitespace(clause.charAt(j)) == ws) j++;
            parts.add(clause.substring(i, j));
            isWord.add(!ws);
            i = j;
        }

        boolean has2ndOrHonorificSubject = false;
        boolean hasFormal2ndSubject = false;
        boolean has3rdHonorificSubject = false;
        boolean hasInanimateSubject = false;
        ArrayList<Integer> wordPartIndices = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            if (!isWord.get(i)) continue;
            wordPartIndices.add(i);
            String core = stripOuterPunct(parts.get(i));
            if (SECOND_OR_HONORIFIC_PRONOUNS.contains(core)) has2ndOrHonorificSubject = true;
            if (FORMAL_SECOND_PRONOUNS.contains(core)) hasFormal2ndSubject = true;
            if (THIRD_HONORIFIC_PRONOUNS.contains(core)) has3rdHonorificSubject = true;
            if (INANIMATE_SUBJECTS.contains(core)) hasInanimateSubject = true;
        }

        int wordCount = wordPartIndices.size();
        for (int wi = 0; wi < wordCount; wi++) {
            int pi = wordPartIndices.get(wi);
            String raw = parts.get(pi);
            if (raw.indexOf(SENTINEL_START) >= 0) continue;

            int leadEnd = 0;
            while (leadEnd < raw.length() && isTrimPunct(raw.charAt(leadEnd))) leadEnd++;
            int trailStart = raw.length();
            while (trailStart > leadEnd && isTrimPunct(raw.charAt(trailStart - 1))) trailStart--;
            if (leadEnd >= trailStart) continue;

            String core = raw.substring(leadEnd, trailStart);
            if (protectedWords.contains(core)) continue;

            String prevCore = wi > 0 ? stripOuterPunct(parts.get(wordPartIndices.get(wi - 1))) : "";
            String nextCore = wi + 1 < wordCount ? stripOuterPunct(parts.get(wordPartIndices.get(wi + 1))) : "";
            boolean isClauseFinal = (wi == wordCount - 1);

            String replaced;
            if (toFormal) {
                replaced = mapToFormalToken(
                        core, wi == 0, prevCore, nextCore,
                        has2ndOrHonorificSubject, has3rdHonorificSubject, hasInanimateSubject, isClauseFinal);
                if ("উনি".equals(replaced)) {
                    has3rdHonorificSubject = true;
                }
            } else {
                boolean preferThird = has3rdHonorificSubject && !hasFormal2ndSubject;
                replaced = mapToCasualToken(core, preferThird);
            }

            if (replaced != null && !replaced.equals(core)) {
                parts.set(pi, raw.substring(0, leadEnd) + replaced + raw.substring(trailStart));
            }
        }

        StringBuilder sb = new StringBuilder(clause.length() + 12);
        for (String p : parts) sb.append(p);
        return sb.toString();
    }

    private static String mapToFormalToken(
            String core, boolean atClauseStart, String prevCore, String nextCore,
            boolean has2ndOrHonorificSubject, boolean has3rdHonorificSubject,
            boolean hasInanimateSubject, boolean isClauseFinal) {
        String pron = CASUAL_TO_FORMAL_PRONOUNS.get(core);
        if (pron != null) return pron;

        if ("ও".equals(core)) {
            boolean starter = atClauseStart || O_CLAUSE_STARTERS.contains(prevCore);
            if (starter && O_FOLLOWING_VERBS.contains(nextCore)) {
                return "উনি";
            }
            return null;
        }

        String exactVerb = CASUAL_TO_FORMAL_VERBS.get(core);
        if (exactVerb != null) {
            if (AMBIGUOUS_BE_LE_VERBS.contains(core)) {
                if (core.endsWith("লে") && !CONDITIONAL_ONLY_LE.contains(core)) {
                    return (has2ndOrHonorificSubject && isClauseFinal) ? exactVerb : null;
                }
                if (CONDITIONAL_ONLY_LE.contains(core)) {
                    return (has2ndOrHonorificSubject && isClauseFinal && "হলে".equals(core)) ? exactVerb : null;
                }
                // -বে forms like হবে/থাকবে/লাগবে/চলবে/পড়বে
                if (hasInanimateSubject && !has2ndOrHonorificSubject && !has3rdHonorificSubject) {
                    return null;
                }
                if ("হবে".equals(core) && !has2ndOrHonorificSubject && !has3rdHonorificSubject) {
                    return null;
                }
            }
            return exactVerb;
        }

        if (has3rdHonorificSubject) {
            if ("আছে".equals(core)) return "আছেন";
            if ("ছিল".equals(core)) return "ছিলেন";
            if ("করে".equals(core)) return "করেন";
            if ("করছে".equals(core)) return "করছেন";
            if ("করেছে".equals(core)) return "করেছেন";
            if ("বলে".equals(core)) return "বলেন";
            if ("বলছে".equals(core)) return "বলছেন";
            if ("বলেছে".equals(core)) return "বলেছেন";
            if ("যায়".equals(core)) return "যান";
            if ("যাচ্ছে".equals(core)) return "যাচ্ছেন";
            if ("গেছে".equals(core)) return "গিয়েছেন";
            if ("আসে".equals(core)) return "আসেন";
            if ("আসছে".equals(core)) return "আসছেন";
            if ("এসেছে".equals(core)) return "এসেছেন";
            if ("দেয়".equals(core)) return "দেন";
            if ("দিচ্ছে".equals(core)) return "দিচ্ছেন";
            if ("দিয়েছে".equals(core)) return "দিয়েছেন";
            if ("থাকে".equals(core)) return "থাকেন";
            if ("থাকছে".equals(core)) return "থাকছেন";
            if ("পারে".equals(core)) return "পারেন";
            if ("হয়েছে".equals(core)) return "হয়েছেন";
        }

        // Safe general suffix rules for unseen Bangla verbs
        if (core.length() >= 4 && (core.endsWith("ছো") || core.endsWith("ছিস"))) {
            String stem = core.endsWith("ছো")
                    ? core.substring(0, core.length() - 2)
                    : core.substring(0, core.length() - 3);
            return stem + "ছেন";
        }
        if (core.length() >= 5 && (core.endsWith("ছিলে") || core.endsWith("ছিলি"))) {
            return core.substring(0, core.length() - 4) + "ছিলেন";
        }
        if (core.length() >= 4 && core.endsWith("বি")) {
            return core.substring(0, core.length() - 2) + "বেন";
        }
        if (core.length() >= 4 && core.endsWith("বে")
                && !hasInanimateSubject
                && (has2ndOrHonorificSubject || has3rdHonorificSubject || isClauseFinal)) {
            return core.substring(0, core.length() - 2) + "বেন";
        }
        if (core.length() >= 4 && core.endsWith("লি")) {
            return core.substring(0, core.length() - 2) + "লেন";
        }
        if (core.length() >= 4 && core.endsWith("লে")
                && has2ndOrHonorificSubject && isClauseFinal) {
            return core.substring(0, core.length() - 2) + "লেন";
        }
        return null;
    }

    private static String mapToCasualToken(String core, boolean preferThird) {
        String pron = FORMAL_TO_CASUAL_PRONOUNS.get(core);
        if (pron != null) return pron;

        if (preferThird) {
            String v3 = FORMAL_TO_CASUAL_3RD_VERBS.get(core);
            if (v3 != null) return v3;
        }
        String v2 = FORMAL_TO_CASUAL_2ND_VERBS.get(core);
        if (v2 != null) return v2;

        if (NON_VERB_UN_WORDS.contains(core) || NON_VERB_BEN_WORDS.contains(core)) {
            return null;
        }
        if (core.length() >= 4 && core.endsWith("ছেন")) {
            return core.substring(0, core.length() - 3) + (preferThird ? "ছে" : "ছো");
        }
        if (core.length() >= 5 && core.endsWith("ছিলেন")) {
            return core.substring(0, core.length() - 5) + (preferThird ? "ছিল" : "ছিলে");
        }
        if (core.length() >= 4 && core.endsWith("বেন")) {
            return core.substring(0, core.length() - 3) + "বে";
        }
        if (core.length() >= 4 && core.endsWith("লেন")) {
            return core.substring(0, core.length() - 3) + (preferThird ? "ল" : "লে");
        }
        return null;
    }

    private static String expandEnglishContractions(String text) {
        Matcher m = EN_CONTRACTION_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer(text.length() + 16);
        while (m.find()) {
            String token = m.group(1);
            if (token == null) continue;
            String exp = EN_CONTRACTIONS.get(token.toLowerCase(Locale.US));
            if (exp == null) continue;
            if (Character.isUpperCase(token.charAt(0))) {
                exp = Character.toUpperCase(exp.charAt(0)) + exp.substring(1);
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(exp));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String stripProtectedBanglaAsleMane(String text, Set<String> protectedWords) {
        String work = text;
        if (!protectedWords.contains("আসলে") && work.contains("আসলে")) {
            Pattern p = Pattern.compile("(?u)(?:^|(?<=\\s|[।,]))আসলে(?=$|[\\s।,.;:!?])");
            Matcher m = p.matcher(work);
            StringBuffer sb = new StringBuffer();
            while (m.find()) {
                String before = extractNeighborWord(work, m.start(), -1);
                if (ASLE_KEEP_PREV.contains(before)) {
                    m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
                } else {
                    m.appendReplacement(sb, "");
                }
            }
            m.appendTail(sb);
            work = sb.toString();
        }
        if (!protectedWords.contains("মানে") && work.contains("মানে")) {
            Pattern p = Pattern.compile("(?u)(?:^|(?<=\\s|[।,]))মানে(?=$|[\\s।,.;:!?])");
            Matcher m = p.matcher(work);
            StringBuffer sb = new StringBuffer();
            while (m.find()) {
                String before = extractNeighborWord(work, m.start(), -1);
                String after = extractNeighborWord(work, m.end(), 1);
                if (MANE_KEEP_PREV.contains(before) || MANE_KEEP_NEXT.contains(after)) {
                    m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
                } else {
                    m.appendReplacement(sb, "");
                }
            }
            m.appendTail(sb);
            work = sb.toString();
        }
        return work;
    }

    private static String extractNeighborWord(String text, int pos, int dir) {
        int n = text.length();
        if (dir < 0) {
            int j = pos - 1;
            while (j >= 0 && Character.isWhitespace(text.charAt(j))) j--;
            int end = j + 1;
            while (j >= 0 && !Character.isWhitespace(text.charAt(j)) && !isTrimPunct(text.charAt(j))) j--;
            return end > j + 1 ? text.substring(j + 1, end) : "";
        }
        int j = pos;
        while (j < n && (Character.isWhitespace(text.charAt(j)) || text.charAt(j) == ',')) j++;
        int start = j;
        while (j < n && !Character.isWhitespace(text.charAt(j)) && !isTrimPunct(text.charAt(j))) j++;
        return j > start ? text.substring(start, j) : "";
    }

    private static String stripRegexProtected(String text, Pattern p, Set<String> protectedWords) {
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String match = m.group(0);
            if (match != null && (protectedWords.contains(match.trim())
                    || protectedWords.contains(match.trim().toLowerCase(Locale.ROOT)))) {
                m.appendReplacement(sb, Matcher.quoteReplacement(match));
            } else {
                m.appendReplacement(sb, "");
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String replaceBoundedPhrase(String text, String src, String dst) {
        int pos = 0;
        StringBuilder sb = null;
        int last = 0;
        while (pos < text.length()) {
            int idx = text.indexOf(src, pos);
            if (idx < 0) break;
            int end = idx + src.length();
            boolean leftOk = idx == 0 || Character.isWhitespace(text.charAt(idx - 1)) || isTrimPunct(text.charAt(idx - 1));
            boolean rightOk = end == text.length() || Character.isWhitespace(text.charAt(end)) || isTrimPunct(text.charAt(end));
            if (leftOk && rightOk) {
                if (sb == null) sb = new StringBuilder(text.length());
                sb.append(text, last, idx).append(dst);
                last = end;
                pos = end;
            } else {
                pos = idx + 1;
            }
        }
        return sb == null ? text : sb.append(text, last, text.length()).toString();
    }

    private static String deduplicateAdjacentClauses(String text) {
        String[] segments = text.split("(?<=[।?!,\\n])");
        if (segments.length <= 1) return text;
        StringBuilder sb = new StringBuilder(text.length());
        String prevNorm = "";
        for (String seg : segments) {
            String norm = stripOuterPunct(seg.trim());
            if (!norm.isEmpty() && norm.equals(prevNorm)) continue;
            if (!norm.isEmpty()) prevNorm = norm;
            sb.append(seg);
        }
        return sb.toString();
    }

    private static List<String> splitSentences(String text) {
        ArrayList<String> list = new ArrayList<>();
        int n = text.length();
        int start = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            boolean sentEnd = c == '\u0964' || c == '\u0965' || c == '?' || c == '!'
                    || c == '\n' || (c == '.' && !isEmbeddedDot(text, i));
            if (sentEnd) {
                int end = (c == '\n') ? i : i + 1;
                String s = text.substring(start, end).trim();
                if (!s.isEmpty()) list.add(s);
                start = i + 1;
            }
        }
        if (start < n) {
            String tail = text.substring(start).trim();
            if (!tail.isEmpty()) list.add(tail);
        }
        return list;
    }

    private static List<String> tokenizeContentWords(String sentence) {
        ArrayList<String> words = new ArrayList<>();
        String[] raw = sentence.split("\\s+");
        for (String r : raw) {
            String c = stripOuterPunct(r);
            if (!c.isEmpty() && c.indexOf(SENTINEL_START) < 0) {
                words.add(c);
            }
        }
        return words;
    }

    private static int countEntitiesInSentence(String sentence) {
        int count = 0;
        int n = sentence.length();
        for (int i = 0; i < n; i++) {
            if (sentence.charAt(i) == SENTINEL_START) count++;
        }
        String[] tokens = sentence.split("\\s+");
        for (String t : tokens) {
            String c = stripOuterPunct(t);
            if (c.isEmpty() || c.indexOf(SENTINEL_START) >= 0) continue;
            boolean hasDigit = false;
            for (int k = 0; k < c.length(); k++) {
                char ch = c.charAt(k);
                if ((ch >= '0' && ch <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(ch)) {
                    hasDigit = true;
                    break;
                }
            }
            if (hasDigit || (c.length() >= 2 && Character.isUpperCase(c.charAt(0)))) {
                count++;
            }
        }
        return count;
    }

    private static MaskedPayload maskProtectedEntities(String text) {
        ArrayList<String> entities = new ArrayList<>();
        String work = text;
        work = maskPattern(work, URL_PATTERN, entities);
        work = maskPattern(work, EMAIL_PATTERN, entities);
        work = maskPattern(work, MENTION_OR_TAG_PATTERN, entities);
        work = maskPattern(work, NUMERIC_CODE_PATTERN, entities);
        return new MaskedPayload(work, entities);
    }

    private static String maskPattern(String input, Pattern pattern, List<String> entities) {
        Matcher m = pattern.matcher(input);
        StringBuffer sb = new StringBuffer(input.length());
        while (m.find()) {
            String match = m.group(0);
            if (match == null || match.indexOf(SENTINEL_START) >= 0) {
                m.appendReplacement(sb, Matcher.quoteReplacement(match == null ? "" : match));
                continue;
            }
            int idx = entities.size();
            entities.add(match);
            String token = SENTINEL_START + Integer.toString(idx) + SENTINEL_END;
            m.appendReplacement(sb, Matcher.quoteReplacement(token));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String unmaskProtectedEntities(String text, List<String> entities) {
        if (entities.isEmpty() || text.indexOf(SENTINEL_START) < 0) return text;
        StringBuilder sb = new StringBuilder(text.length() + entities.size() * 12);
        int n = text.length();
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c == SENTINEL_START) {
                int end = text.indexOf(SENTINEL_END, i + 1);
                if (end > i + 1) {
                    String numStr = text.substring(i + 1, end);
                    try {
                        int idx = Integer.parseInt(numStr);
                        if (idx >= 0 && idx < entities.size()) {
                            sb.append(entities.get(idx));
                            i = end;
                            continue;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static Set<String> loadProtectedUserWords(Context ctx) {
        if (ctx == null) return Collections.emptySet();
        try {
            List<String> words = RamblerMuseStatsBridge.readWords(ctx);
            if (words == null || words.isEmpty()) return Collections.emptySet();
            LinkedHashSet<String> set = new LinkedHashSet<>(words.size());
            for (String w : words) {
                if (w != null && !w.trim().isEmpty()) {
                    set.add(Normalizer.normalize(w.trim(), Normalizer.Form.NFC));
                }
            }
            return Collections.unmodifiableSet(set);
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    private static String normalizeSentencePeriodsToDari(String text) {
        if (text == null || text.indexOf('.') < 0) return text;
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c == '.') {
                boolean prevBn = i > 0 && GboardRamblerPayloadCodec.isBengaliWordChar(text.charAt(i - 1));
                boolean ellipsis = (i > 0 && text.charAt(i - 1) == '.')
                        || (i + 1 < len && text.charAt(i + 1) == '.');
                boolean nextBound = i + 1 == len || Character.isWhitespace(text.charAt(i + 1))
                        || text.charAt(i + 1) == '"' || text.charAt(i + 1) == '\u201d'
                        || text.charAt(i + 1) == ')';
                if (!ellipsis && nextBound && prevBn) {
                    sb.append('\u0964');
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static String ensureTerminalPunctuation(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return "";
        char last = trimmed.charAt(trimmed.length() - 1);
        if (last == '\u0964' || last == '\u0965' || last == '.' || last == '?'
                || last == '!' || last == '\u2026' || last == ':') {
            return trimmed;
        }
        if (last == SENTINEL_END) return trimmed;
        if (isAsciiAlphaChar(last)) {
            return trimmed + ".";
        }
        return GboardRamblerPayloadCodec.containsBengali(trimmed)
                ? (trimmed + "\u0964")
                : (trimmed + ".");
    }

    private static boolean isAsciiAlphaChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean hasTerminalPunctuation(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return false;
        char last = trimmed.charAt(trimmed.length() - 1);
        return last == '\u0964' || last == '\u0965' || last == '.' || last == '?' || last == '!';
    }

    private static String cleanupWhitespaceAndPunct(String text) {
        String work = SPACE_BEFORE_PUNCT.matcher(text).replaceAll("$1");
        work = MULTI_SPACES.matcher(work).replaceAll(" ");
        return work.trim();
    }

    private static boolean isEmbeddedDot(String text, int dotIdx) {
        int prev = dotIdx - 1;
        int next = dotIdx + 1;
        if (prev >= 0 && next < text.length()) {
            char cp = text.charAt(prev);
            char cn = text.charAt(next);
            return ((cp >= '0' && cp <= '9') && (cn >= '0' && cn <= '9'))
                    || (isAsciiAlnum(cp) && isAsciiAlnum(cn));
        }
        return false;
    }

    private static boolean isAsciiAlnum(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    private static String stripOuterPunct(String s) {
        int start = 0, end = s.length();
        while (start < end && isTrimPunct(s.charAt(start))) start++;
        while (end > start && isTrimPunct(s.charAt(end - 1))) end--;
        return start >= end ? "" : s.substring(start, end);
    }

    private static boolean isTrimPunct(char c) {
        return c == '"' || c == '\'' || c == '(' || c == ')' || c == '[' || c == ']'
                || c == '{' || c == '}' || c == ',' || c == ';' || c == ':'
                || c == '.' || c == '?' || c == '!' || c == '\u0964' || c == '\u0965'
                || c == '\u201c' || c == '\u201d' || c == '\u2018' || c == '\u2019'
                || c == '\u2026';
    }

    private static Set<String> unmodifiableSet(String... items) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(items)));
    }

    private static Map<String, String> buildEnContractions() {
        HashMap<String, String> m = new HashMap<>(48);
        m.put("don't", "do not");
        m.put("can't", "cannot");
        m.put("won't", "will not");
        m.put("didn't", "did not");
        m.put("doesn't", "does not");
        m.put("isn't", "is not");
        m.put("aren't", "are not");
        m.put("wasn't", "was not");
        m.put("weren't", "were not");
        m.put("haven't", "have not");
        m.put("hasn't", "has not");
        m.put("hadn't", "had not");
        m.put("wouldn't", "would not");
        m.put("couldn't", "could not");
        m.put("shouldn't", "should not");
        m.put("i'm", "I am");
        m.put("you're", "you are");
        m.put("we're", "we are");
        m.put("they're", "they are");
        m.put("it's", "it is");
        m.put("that's", "that is");
        m.put("there's", "there is");
        m.put("what's", "what is");
        m.put("who's", "who is");
        m.put("i've", "I have");
        m.put("you've", "you have");
        m.put("we've", "we have");
        m.put("they've", "they have");
        m.put("i'll", "I will");
        m.put("you'll", "you will");
        m.put("we'll", "we will");
        m.put("they'll", "they will");
        m.put("i'd", "I would");
        m.put("you'd", "you would");
        m.put("let's", "let us");
        m.put("gonna", "going to");
        m.put("wanna", "want to");
        m.put("gotta", "got to");
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, String> buildCasualToFormalPronouns() {
        HashMap<String, String> m = new HashMap<>(32);
        m.put("তুমি", "আপনি");
        m.put("তুই", "আপনি");
        m.put("তুমিও", "আপনিও");
        m.put("তুইও", "আপনিও");
        m.put("তুমিই", "আপনিই");
        m.put("তুইই", "আপনিই");
        m.put("তোমার", "আপনার");
        m.put("তোর", "আপনার");
        m.put("তোমারও", "আপনারও");
        m.put("তোরও", "আপনারও");
        m.put("তোমাকে", "আপনাকে");
        m.put("তোমায়", "আপনাকে");
        m.put("তোকে", "আপনাকে");
        m.put("তোমাকেও", "আপনাকেও");
        m.put("তোকেও", "আপনাকেও");
        m.put("তোমরা", "আপনারা");
        m.put("তোরা", "আপনারা");
        m.put("তোমাদের", "আপনাদের");
        m.put("তোদের", "আপনাদের");
        m.put("ওর", "উনার");
        m.put("ওকে", "উনাকে");
        m.put("ওরা", "উনারা");
        m.put("ওদের", "উনাদের");
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, String> buildFormalToCasualPronouns() {
        HashMap<String, String> m = new HashMap<>(24);
        m.put("আপনি", "তুমি");
        m.put("আপনিও", "তুমিও");
        m.put("আপনিই", "তুমিই");
        m.put("আপনার", "তোমার");
        m.put("আপনারও", "তোমারও");
        m.put("আপনাকে", "তোমাকে");
        m.put("আপনাকেও", "তোমাকেও");
        m.put("আপনারা", "তোমরা");
        m.put("আপনাদের", "তোমাদের");
        m.put("উনি", "ও");
        m.put("উনার", "ওর");
        m.put("উনাকে", "ওকে");
        m.put("উনারা", "ওরা");
        m.put("উনাদের", "ওদের");
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, String> buildCasualToFormalVerbs() {
        HashMap<String, String> m = new HashMap<>(256);
        addVerbGroup(m, "করুন", "করো", "করিস");
        addVerbGroup(m, "করছেন", "করছো", "করছ", "করছিস");
        addVerbGroup(m, "করেছেন", "করেছো", "করেছ", "করেছিস");
        addVerbGroup(m, "করবেন", "করবে", "করবি");
        addVerbGroup(m, "করলেন", "করলে", "করলি");
        addVerbGroup(m, "করছিলেন", "করছিলে", "করছিলি");
        addVerbGroup(m, "করেছিলেন", "করেছিলে", "করেছিলি");

        addVerbGroup(m, "দিন", "দাও", "দিস");
        addVerbGroup(m, "দিচ্ছেন", "দিচ্ছো", "দিচ্ছ", "দিচ্ছিস");
        addVerbGroup(m, "দিয়েছেন", "দিয়েছো", "দিয়েছ", "দিয়েছিস");
        addVerbGroup(m, "দেবেন", "দেবে");
        addVerbGroup(m, "দিবেন", "দিবে", "দিবি");
        addVerbGroup(m, "দিলেন", "দিলে", "দিলি");

        addVerbGroup(m, "বলুন", "বলো", "বলিস");
        addVerbGroup(m, "বলছেন", "বলছো", "বলছ", "বলছিস");
        addVerbGroup(m, "বলেছেন", "বলেছো", "বলেছ", "বলেছিস");
        addVerbGroup(m, "বলবেন", "বলবে", "বলবি");
        addVerbGroup(m, "বললেন", "বললে", "বললি");
        addVerbGroup(m, "বলছিলেন", "বলছিলে", "বলছিলি");

        addVerbGroup(m, "যান", "যাও", "যাস");
        addVerbGroup(m, "যাচ্ছেন", "যাচ্ছো", "যাচ্ছ", "যাচ্ছিস");
        addVerbGroup(m, "গিয়েছেন", "গিয়েছো", "গিয়েছ", "গিয়েছিস");
        addVerbGroup(m, "যাবেন", "যাবে", "যাবি");
        addVerbGroup(m, "গেলেন", "গেলে", "গেলি");

        addVerbGroup(m, "আসুন", "আসো", "আসিস");
        addVerbGroup(m, "আসছেন", "আসছো", "আসছ", "আসছিস");
        addVerbGroup(m, "এসেছেন", "এসেছো", "এসেছ", "এসেছিস");
        addVerbGroup(m, "আসবেন", "আসবে", "আসবি");
        addVerbGroup(m, "আসলেন", "আসলে", "আসলি");
        addVerbGroup(m, "এলেন", "এলে", "এলি");

        addVerbGroup(m, "দেখুন", "দেখো", "দেখিস");
        addVerbGroup(m, "দেখছেন", "দেখছো", "দেখছ", "দেখছিস");
        addVerbGroup(m, "দেখেছেন", "দেখেছো", "দেখেছ", "দেখেছিস");
        addVerbGroup(m, "দেখবেন", "দেখবে", "দেখবি");
        addVerbGroup(m, "দেখলেন", "দেখলে", "দেখলি");

        addVerbGroup(m, "জানুন", "জানো", "জানিস");
        addVerbGroup(m, "জানছেন", "জানছো", "জানছ");
        addVerbGroup(m, "জেনেছেন", "জেনেছো", "জেনেছ");
        addVerbGroup(m, "জানবেন", "জানবে", "জানবি");
        addVerbGroup(m, "জানান", "জানাও");
        addVerbGroup(m, "জানাবেন", "জানাবে");

        addVerbGroup(m, "পারুন", "পারো", "পারিস");
        addVerbGroup(m, "পারছেন", "পারছো", "পারছ");
        addVerbGroup(m, "পেরেছেন", "পেরেছো", "পেরেছ");
        addVerbGroup(m, "পারবেন", "পারবে", "পারবি");
        addVerbGroup(m, "পারলেন", "পারলে", "পারলি");

        addVerbGroup(m, "থাকুন", "থাকো", "থাকিস");
        addVerbGroup(m, "থাকছেন", "থাকছো", "থাকছ");
        addVerbGroup(m, "থেকেছেন", "থেকেছো", "থেকেছ");
        addVerbGroup(m, "থাকবেন", "থাকবে", "থাকবি");
        addVerbGroup(m, "থাকলেন", "থাকলে");

        addVerbGroup(m, "শুনুন", "শোনো", "শুনিস");
        addVerbGroup(m, "শুনছেন", "শুনছো", "শুনছ", "শুনছিস");
        addVerbGroup(m, "শুনেছেন", "শুনেছো", "শুনেছ", "শুনেছিস");
        addVerbGroup(m, "শুনবেন", "শুনবে", "শুনবি");
        addVerbGroup(m, "শুনলেন", "শুনলে", "শুনলি");

        addVerbGroup(m, "নিন", "নাও", "নিস");
        addVerbGroup(m, "নিচ্ছেন", "নিচ্ছো", "নিচ্ছ", "নিচ্ছিস");
        addVerbGroup(m, "নিয়েছেন", "নিয়েছো", "নিয়েছ", "নিয়েছিস");
        addVerbGroup(m, "নেবেন", "নেবে");
        addVerbGroup(m, "নিবেন", "নিবে", "নিবি");
        addVerbGroup(m, "নিলেন", "নিলে", "নিলি");

        addVerbGroup(m, "লিখুন", "লেখো", "লিখিস");
        addVerbGroup(m, "লিখছেন", "লিখছো", "লিখছ", "লিখছিস");
        addVerbGroup(m, "লিখেছেন", "লিখেছো", "লিখেছ", "লিখেছিস");
        addVerbGroup(m, "লিখবেন", "লিখবে", "লিখবি");
        addVerbGroup(m, "লিখলেন", "লিখলে", "লিখলি");

        addVerbGroup(m, "পাঠান", "পাঠাও", "পাঠাস");
        addVerbGroup(m, "পাঠাচ্ছেন", "পাঠাচ্ছো", "পাঠাচ্ছ");
        addVerbGroup(m, "পাঠিয়েছেন", "পাঠিয়েছো", "পাঠিয়েছ");
        addVerbGroup(m, "পাঠাবেন", "পাঠাবে", "পাঠাবি");
        addVerbGroup(m, "পাঠালেন", "পাঠালে");

        addVerbGroup(m, "রাখুন", "রাখো", "রাখিস");
        addVerbGroup(m, "রাখছেন", "রাখছো", "রাখছ");
        addVerbGroup(m, "রেখেছেন", "রেখেছো", "রেখেছ");
        addVerbGroup(m, "রাখবেন", "রাখবে", "রাখবি");
        addVerbGroup(m, "রাখলেন", "রাখলে");

        addVerbGroup(m, "আছেন", "আছো", "আছিস");
        addVerbGroup(m, "ছিলেন", "ছিলে", "ছিলি");

        addVerbGroup(m, "হন", "হও", "হস");
        addVerbGroup(m, "হচ্ছেন", "হচ্ছো", "হচ্ছ");
        addVerbGroup(m, "হয়েছেন", "হয়েছো", "হয়েছ");
        addVerbGroup(m, "হবেন", "হবে", "হবি");
        addVerbGroup(m, "হলেন", "হলে", "হলি");

        addVerbGroup(m, "খান", "খাও", "খাস");
        addVerbGroup(m, "খাচ্ছেন", "খাচ্ছো", "খাচ্ছ", "খাচ্ছিস");
        addVerbGroup(m, "খেয়েছেন", "খেয়েছো", "খেয়েছ", "খেয়েছিস");
        addVerbGroup(m, "খাবেন", "খাবে", "খাবি");
        addVerbGroup(m, "খেলেন", "খেলে", "খেলি");

        addVerbGroup(m, "পড়ুন", "পড়ো", "পড়িস");
        addVerbGroup(m, "পড়ছেন", "পড়ছো", "পড়ছ");
        addVerbGroup(m, "পড়েছেন", "পড়েছো", "পড়েছ");
        addVerbGroup(m, "পড়বেন", "পড়বে", "পড়বি");

        addVerbGroup(m, "বসুন", "বসো", "বসিস");
        addVerbGroup(m, "বসছেন", "বসছো", "বসছ");
        addVerbGroup(m, "বসেছেন", "বসেছো", "বসেছ");
        addVerbGroup(m, "বসবেন", "বসবে");

        addVerbGroup(m, "চলুন", "চলো", "চলিস");
        addVerbGroup(m, "চলবেন", "চলবে");
        addVerbGroup(m, "ফিরুন", "ফিরো");
        addVerbGroup(m, "ফিরবেন", "ফিরবে");
        addVerbGroup(m, "খুলুন", "খোলো", "খুলিস");
        addVerbGroup(m, "খুলবেন", "খুলবে");
        addVerbGroup(m, "ধরুন", "ধরো", "ধরিস");
        addVerbGroup(m, "ধরবেন", "ধরবে");
        addVerbGroup(m, "বুঝুন", "বোঝো");
        addVerbGroup(m, "বুঝছেন", "বুঝছো", "বুঝছ");
        addVerbGroup(m, "বুঝেছেন", "বুঝেছো", "বুঝেছ");
        addVerbGroup(m, "বুঝবেন", "বুঝবে");
        addVerbGroup(m, "ভাবুন", "ভাবো", "ভাবিস");
        addVerbGroup(m, "ভাবছেন", "ভাবছো", "ভাবছ");
        addVerbGroup(m, "ভেবেছেন", "ভেবেছো", "ভেবেছ");
        addVerbGroup(m, "ভাববেন", "ভাববে");
        addVerbGroup(m, "শিখুন", "শেখো");
        addVerbGroup(m, "শিখবেন", "শিখবে");
        addVerbGroup(m, "দেখান", "দেখাও");
        addVerbGroup(m, "দেখাবেন", "দেখাবে");
        addVerbGroup(m, "বোঝান", "বোঝাও");
        addVerbGroup(m, "বোঝাবেন", "বোঝাবে");
        addVerbGroup(m, "থামান", "থামাও");
        addVerbGroup(m, "চালান", "চালাও");
        addVerbGroup(m, "চালান", "চালাও");
        addVerbGroup(m, "চালাবেন", "চালাবে");
        addVerbGroup(m, "উঠুন", "ওঠো");
        addVerbGroup(m, "নামুন", "নামো");
        addVerbGroup(m, "হাসুন", "হাসো");
        addVerbGroup(m, "ভালোবাসুন", "ভালোবাসো");
        return Collections.unmodifiableMap(m);
    }

    private static void addVerbGroup(Map<String, String> m, String formal, String... casualForms) {
        for (String c : casualForms) m.put(c, formal);
    }

    private static Map<String, String> buildFormalToCasual2ndVerbs() {
        HashMap<String, String> m = new HashMap<>(160);
        m.put("করুন", "করো");
        m.put("করছেন", "করছো");
        m.put("করেছেন", "করেছো");
        m.put("করবেন", "করবে");
        m.put("করলেন", "করলে");
        m.put("করছিলেন", "করছিলে");
        m.put("করেছিলেন", "করেছিলে");

        m.put("দিন", "দাও");
        m.put("দিচ্ছেন", "দিচ্ছো");
        m.put("দিয়েছেন", "দিয়েছো");
        m.put("দেবেন", "দেবে");
        m.put("দিবেন", "দিবে");
        m.put("দিলেন", "দিলে");

        m.put("বলুন", "বলো");
        m.put("বলছেন", "বলছো");
        m.put("বলেছেন", "বলেছো");
        m.put("বলবেন", "বলবে");
        m.put("বললেন", "বললে");
        m.put("বলছিলেন", "বলছিলে");

        m.put("যান", "যাও");
        m.put("যাচ্ছেন", "যাচ্ছো");
        m.put("গিয়েছেন", "গিয়েছো");
        m.put("যাবেন", "যাবে");
        m.put("গেলেন", "গেলে");

        m.put("আসুন", "আসো");
        m.put("আসছেন", "আসছো");
        m.put("এসেছেন", "এসেছো");
        m.put("আসবেন", "আসবে");
        m.put("আসলেন", "আসলে");
        m.put("এলেন", "এলে");

        m.put("দেখুন", "দেখো");
        m.put("দেখছেন", "দেখছো");
        m.put("দেখেছেন", "দেখেছো");
        m.put("দেখবেন", "দেখবে");
        m.put("দেখলেন", "দেখলে");

        m.put("জানুন", "জানো");
        m.put("জানেন", "জানো");
        m.put("জানছেন", "জানছো");
        m.put("জেনেছেন", "জেনেছো");
        m.put("জানবেন", "জানবে");
        m.put("জানান", "জানাও");
        m.put("জানাবেন", "জানাবে");

        m.put("পারুন", "পারো");
        m.put("পারেন", "পারো");
        m.put("পারছেন", "পারছো");
        m.put("পেরেছেন", "পেরেছো");
        m.put("পারবেন", "পারবে");
        m.put("পারলেন", "পারলে");

        m.put("থাকুন", "থাকো");
        m.put("থাকেন", "থাকো");
        m.put("থাকছেন", "থাকছো");
        m.put("থেকেছেন", "থেকেছো");
        m.put("থাকবেন", "থাকবে");
        m.put("থাকলেন", "থাকলে");

        m.put("শুনুন", "শোনো");
        m.put("শুনছেন", "শুনছো");
        m.put("শুনেছেন", "শুনেছো");
        m.put("শুনবেন", "শুনবে");
        m.put("শুনলেন", "শুনলে");

        m.put("নিন", "নাও");
        m.put("নিচ্ছেন", "নিচ্ছো");
        m.put("নিয়েছেন", "নিয়েছো");
        m.put("নেবেন", "নেবে");
        m.put("নিবেন", "নিবে");
        m.put("নিলেন", "নিলে");

        m.put("লিখুন", "লেখো");
        m.put("লিখছেন", "লিখছো");
        m.put("লিখেছেন", "লিখেছো");
        m.put("লিখবেন", "লিখবে");
        m.put("লিখলেন", "লিখলে");

        m.put("পাঠান", "পাঠাও");
        m.put("পাঠাচ্ছেন", "পাঠাচ্ছো");
        m.put("পাঠিয়েছেন", "পাঠিয়েছো");
        m.put("পাঠাবেন", "পাঠাবে");
        m.put("পাঠালেন", "পাঠালে");

        m.put("রাখুন", "রাখো");
        m.put("রাখছেন", "রাখছো");
        m.put("রেখেছেন", "রেখেছো");
        m.put("রাখবেন", "রাখবে");
        m.put("রাখলেন", "রাখলে");

        m.put("আছেন", "আছো");
        m.put("ছিলেন", "ছিলে");

        m.put("হন", "হও");
        m.put("হচ্ছেন", "হচ্ছো");
        m.put("হয়েছেন", "হয়েছো");
        m.put("হবেন", "হবে");
        m.put("হলেন", "হলে");

        m.put("খান", "খাও");
        m.put("খাচ্ছেন", "খাচ্ছো");
        m.put("খেয়েছেন", "খেয়েছো");
        m.put("খাবেন", "খাবে");
        m.put("খেলেন", "খেলে");

        m.put("পড়ুন", "পড়ো");
        m.put("পড়ছেন", "পড়ছো");
        m.put("পড়েছেন", "পড়েছো");
        m.put("পড়বেন", "পড়বে");
        m.put("বসুন", "বসো");
        m.put("বসছেন", "বসছো");
        m.put("বসেছেন", "বসেছো");
        m.put("বসবেন", "বসবে");
        m.put("চলুন", "চলো");
        m.put("চলবেন", "চলবে");
        m.put("ফিরুন", "ফিরো");
        m.put("ফিরবেন", "ফিরবে");
        m.put("খুলুন", "খোলো");
        m.put("খুলবেন", "খুলবে");
        m.put("ধরুন", "ধরো");
        m.put("ধরবেন", "ধরবে");
        m.put("বুঝুন", "বোঝো");
        m.put("বুঝছেন", "বুঝছো");
        m.put("বুঝেছেন", "বুঝেছো");
        m.put("বুঝবেন", "বুঝবে");
        m.put("ভাবুন", "ভাবো");
        m.put("ভাবছেন", "ভাবছো");
        m.put("ভেবেছেন", "ভেবেছো");
        m.put("ভাববেন", "ভাববে");
        m.put("শিখুন", "শেখো");
        m.put("শিখবেন", "শিখবে");
        m.put("দেখান", "দেখাও");
        m.put("দেখাবেন", "দেখাবে");
        m.put("বোঝান", "বোঝাও");
        m.put("বোঝাবেন", "বোঝাবে");
        m.put("থামান", "থামাও");
        m.put("চালান", "চালাও");
        m.put("চালাবেন", "চালাবে");
        m.put("উঠুন", "ওঠো");
        m.put("নামুন", "নামো");
        m.put("হাসুন", "হাসো");
        m.put("ভালোবাসুন", "ভালোবাসো");
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, String> buildFormalToCasual3rdVerbs() {
        HashMap<String, String> m = new HashMap<>(64);
        m.put("আছেন", "আছে");
        m.put("ছিলেন", "ছিল");
        m.put("করেন", "করে");
        m.put("করছেন", "করছে");
        m.put("করেছেন", "করেছে");
        m.put("করবেন", "করবে");
        m.put("করলেন", "করল");
        m.put("বলছেন", "বলছে");
        m.put("বলেছেন", "বলেছে");
        m.put("বলবেন", "বলবে");
        m.put("বললেন", "বলল");
        m.put("যান", "যায়");
        m.put("যাচ্ছেন", "যাচ্ছে");
        m.put("গিয়েছেন", "গেছে");
        m.put("যাবেন", "যাবে");
        m.put("গেলেন", "গেল");
        m.put("আসেন", "আসে");
        m.put("আসছেন", "আসছে");
        m.put("এসেছেন", "এসেছে");
        m.put("আসবেন", "আসবে");
        m.put("এলেন", "এল");
        m.put("দেন", "দেয়");
        m.put("দিচ্ছেন", "দিচ্ছে");
        m.put("দিয়েছেন", "দিয়েছে");
        m.put("দেবেন", "দেবে");
        m.put("দিবেন", "দিবে");
        m.put("নেন", "নেয়");
        m.put("নিচ্ছেন", "নিচ্ছে");
        m.put("নিয়েছেন", "নিয়েছে");
        m.put("নেবেন", "নেবে");
        m.put("থাকেন", "থাকে");
        m.put("থাকছেন", "থাকছে");
        m.put("থাকবেন", "থাকবে");
        m.put("পারেন", "পারে");
        m.put("পারবেন", "পারবে");
        m.put("হয়েছেন", "হয়েছে");
        m.put("হবেন", "হবে");
        m.put("খাবেন", "খাবে");
        m.put("পাঠাবেন", "পাঠাবে");
        m.put("পাঠিয়েছেন", "পাঠিয়েছে");
        return Collections.unmodifiableMap(m);
    }
}

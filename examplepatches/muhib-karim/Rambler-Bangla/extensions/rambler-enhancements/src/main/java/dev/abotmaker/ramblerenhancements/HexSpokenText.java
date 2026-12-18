/*
 * Anomaly Hex deterministic post-processing pipeline (5 Styles, Spoken Lists, Numbers,
 * Punctuation, Case, French Spacing, Signature, Custom Replacements & Learned Fixes).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic &lt;1 ms dictation formatter combining Anomaly Hex ({@code SpokenText.kt}),
 * spoken EN/BN numbers &amp; punctuation commands, 5 writing styles ({@code Polished},
 * {@code Casual}, {@code Formal}, {@code Notes}, {@code Verbatim}), vocabulary biasing,
 * explicit replacements, and promoted learned fixes.
 */
public final class HexSpokenText {
    public static final class FormattedOutput {
        public final String text;
        public final boolean clearedAll;
        public final int deletePrecedingWords;

        public FormattedOutput(String text, boolean clearedAll, int deletePrecedingWords) {
            this.text = text == null ? "" : text;
            this.clearedAll = clearedAll;
            this.deletePrecedingWords = Math.max(0, deletePrecedingWords);
        }
    }

    private static final Pattern MULTI_SPACES = Pattern.compile("[ \\t]{2,}");
    private static final Pattern NEWLINE_SPACES = Pattern.compile("[ \\t]*\\n[ \\t]*");
    private static final Pattern NUMBERED_LIST_CUE = Pattern.compile(
            "(?iu)(?:\\b(?:number|item|point|step)\\s+(?:one|two|three|four|five|1|2|3|4|5)\\b|(?:এক|দুই|তিন|চার|পাঁচ)\\s*(?:নাম্বার|নম্বর))[:,]?\\s+");
    private static final Pattern ORDINAL_LIST_CUE = Pattern.compile(
            "(?iu)\\b(first|second|third|fourth|fifth)\\b[:,]?\\s+");
    private static final Pattern SENTENCE_CAP = Pattern.compile("(^|[.!?।]\\s+|\\n(?:-\\s+|\\d+\\.\\s+)?)(\\p{Ll})");
    private static final Pattern LONE_I = Pattern.compile("\\bi(?=['’]|\\b)");
    private static final Pattern FRENCH_SPACE = Pattern.compile("\\s*([;:?!])");
    private static final Pattern SPACE_BEFORE_PUNCT = Pattern.compile("\\s+([,.;:!?।])");
    private static final Pattern TRAILING_PERIOD_ONLY = Pattern.compile("(?<!\\.)\\.$");
    private static final String EN_NUM_WORD =
            "(?:zero|one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve|"
                    + "thirteen|fourteen|fifteen|sixteen|seventeen|eighteen|nineteen|twenty|"
                    + "thirty|forty|fifty|sixty|seventy|eighty|ninety|hundred)";
    private static final Pattern SPOKEN_NUM_SEQ_PATTERN = Pattern.compile(
            "(?iu)\\b" + EN_NUM_WORD + "(?:(?:\\s+|\\s*-\\s*)" + EN_NUM_WORD + ")*\\b");
    private static final Pattern BN_PERCENT_PATTERN = Pattern.compile(
            "(?u)\\b(\\d+)\\s*(?:percent|শতাংশ)\\b", Pattern.CASE_INSENSITIVE);

    private static final Map<String, Integer> EN_ONES = buildEnOnes();
    private static final Map<String, Integer> EN_TENS = buildEnTens();
    private static final List<Map.Entry<Pattern, String>> SPOKEN_PUNCT_RULES = buildPunctRules();
    private static final List<Map.Entry<Pattern, String>> FORMAL_CONTRACTIONS = buildFormalContractions();
    private static final Map<String, String> BN_FORMAL_HONORIFICS = buildBnFormalHonorifics();

    private HexSpokenText() {}

    public static FormattedOutput format(
            String rawTranscript,
            HexOfflineSettings.Snapshot cfg,
            HexVocabularyStore.VocabSnapshot vocab,
            List<HexLearnedFixesStore.FixRule> learnedFixes,
            boolean useBengaliNumerals) {
        if (rawTranscript == null) return new FormattedOutput("", false, 0);
        String work = Normalizer.normalize(rawTranscript.trim(), Normalizer.Form.NFC);
        if (work.isEmpty()) return new FormattedOutput("", false, 0);

        HexOfflineSettings.Snapshot settings = cfg != null ? cfg : HexOfflineSettings.Snapshot.defaults();
        String style = HexOfflineSettings.normalizeStyle(settings.style);

        Set<String> protectedTokens = new HashSet<>();
        if (vocab != null && vocab.words != null) protectedTokens.addAll(vocab.words);

        if (HexOfflineSettings.STYLE_VERBATIM.equals(style)) {
            work = applyReplacementsAndFixes(work, vocab, learnedFixes);
            work = MULTI_SPACES.matcher(work).replaceAll(" ").trim();
            return new FormattedOutput(work, false, 0);
        }

        HexSpokenCleanup.CleanupResult cleaned = HexSpokenCleanup.clean(
                work,
                settings.language,
                settings.removeFillers,
                settings.voiceEditCommands,
                HexOfflineSettings.HEDGE_AGGRESSIVE.equals(settings.hedgeMode),
                protectedTokens);
        if (cleaned.clearedAll) {
            return new FormattedOutput("", true, cleaned.deletePrecedingWords);
        }
        work = cleaned.text;
        if (work.isEmpty()) {
            return new FormattedOutput("", false, cleaned.deletePrecedingWords);
        }

        if (settings.punctuationCommands) {
            work = applySpokenPunctuation(work);
        }
        if (settings.spokenNumbers) {
            work = applySpokenNumbers(work, useBengaliNumerals);
        }

        work = applyReplacementsAndFixes(work, vocab, learnedFixes);
        work = restoreVocabularyCasing(work, vocab);

        if (settings.smartLists || HexOfflineSettings.STYLE_NOTES.equals(style)) {
            work = applySmartLists(work, HexOfflineSettings.STYLE_NOTES.equals(style));
        }

        work = applyStylePass(work, style);

        if (settings.sentenceEnds && !HexOfflineSettings.STYLE_CASUAL.equals(style)) {
            work = ensureSentenceEnds(work, style);
        }

        work = applyLetterCase(work, settings.letterCase);
        work = SPACE_BEFORE_PUNCT.matcher(work).replaceAll("$1");
        if (settings.frenchSpacing && settings.language.toLowerCase(Locale.US).startsWith("fr")) {
            work = applyFrenchSpacing(work);
        }
        work = NEWLINE_SPACES.matcher(work).replaceAll("\n");
        work = MULTI_SPACES.matcher(work).replaceAll(" ").trim();

        if (!settings.signature.isEmpty() && !work.isEmpty()) {
            work = work + "\n" + settings.signature;
        }
        return new FormattedOutput(work, false, cleaned.deletePrecedingWords);
    }

    static String applySpokenPunctuation(String text) {
        String work = text;
        for (Map.Entry<Pattern, String> rule : SPOKEN_PUNCT_RULES) {
            work = rule.getKey().matcher(work).replaceAll(Matcher.quoteReplacement(rule.getValue()));
        }
        return work;
    }

    static String applySpokenNumbers(String text, boolean bengaliDigits) {
        Matcher m = SPOKEN_NUM_SEQ_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String phrase = m.group(0).trim();
            Integer value = parseEnglishNumberPhrase(phrase);
            if (value != null) {
                String digits = Integer.toString(value);
                if (bengaliDigits) digits = toBengaliDigits(digits);
                m.appendReplacement(sb, Matcher.quoteReplacement(digits));
            } else {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
            }
        }
        m.appendTail(sb);
        String out = sb.toString();
        if (bengaliDigits) {
            Matcher pm = BN_PERCENT_PATTERN.matcher(out);
            StringBuffer pb = new StringBuffer();
            while (pm.find()) {
                pm.appendReplacement(pb, Matcher.quoteReplacement(toBengaliDigits(pm.group(1)) + "%"));
            }
            pm.appendTail(pb);
            out = pb.toString();
        }
        return out;
    }

    private static Integer parseEnglishNumberPhrase(String phrase) {
        String[] parts = phrase.toLowerCase(Locale.US).replace('-', ' ').trim().split("\\s+");
        if (parts.length == 0) return null;
        if (parts.length == 1 && ("one".equals(parts[0]) || "zero".equals(parts[0]))) {
            // Avoid rewriting standalone pronouns/indefinite "one" in English prose ("one day")
            return null;
        }
        int total = 0;
        int current = 0;
        for (String tok : parts) {
            if ("hundred".equals(tok)) {
                if (current == 0) current = 1;
                current *= 100;
            } else if (EN_ONES.containsKey(tok)) {
                current += EN_ONES.get(tok);
            } else if (EN_TENS.containsKey(tok)) {
                current += EN_TENS.get(tok);
            } else {
                return null;
            }
        }
        total += current;
        return (total >= 0 && total <= 999) ? total : null;
    }

    static String applySmartLists(String text, boolean forceBulletClauses) {
        Matcher m = NUMBERED_LIST_CUE.matcher(text);
        int explicitCount = 0;
        while (m.find()) explicitCount++;
        if (explicitCount >= 2) {
            return formatSplitSegments(NUMBERED_LIST_CUE.split(text));
        }
        Matcher om = ORDINAL_LIST_CUE.matcher(text);
        boolean sawFirst = false;
        int ordCount = 0;
        while (om.find()) {
            String tok = om.group(1);
            if ("first".equalsIgnoreCase(tok)) sawFirst = true;
            ordCount++;
        }
        if (sawFirst && ordCount >= 2) {
            return formatSplitSegments(ORDINAL_LIST_CUE.split(text));
        }
        if (forceBulletClauses) {
            String[] parts = text.split("\\s*(?:\\n|;|\\bnext point\\b|\\bbullet\\b)\\s*");
            if (parts.length >= 2) {
                StringBuilder out = new StringBuilder();
                for (String p : parts) {
                    String s = p.trim();
                    if (!s.isEmpty()) {
                        if (out.length() > 0) out.append('\n');
                        out.append("- ").append(capitalizeFirst(s));
                    }
                }
                if (out.length() > 0) return out.toString();
            }
        }
        return text;
    }

    private static String formatSplitSegments(String[] segments) {
        StringBuilder out = new StringBuilder();
        int idx = 1;
        if (segments.length > 0 && !segments[0].trim().isEmpty()) {
            out.append(segments[0].trim()).append('\n');
        }
        for (int i = 1; i < segments.length; i++) {
            String seg = segments[i].trim().replaceAll("[,.;]+$", "").trim();
            if (!seg.isEmpty()) {
                if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                out.append(idx++).append(". ").append(capitalizeFirst(seg));
            }
        }
        return out.toString();
    }

    private static String applyStylePass(String text, String style) {
        String out = LONE_I.matcher(text).replaceAll("I");
        if (HexOfflineSettings.STYLE_CASUAL.equals(style)) {
            out = TRAILING_PERIOD_ONLY.matcher(out.trim()).replaceAll("");
            return out;
        }
        if (HexOfflineSettings.STYLE_FORMAL.equals(style)) {
            for (Map.Entry<Pattern, String> entry : FORMAL_CONTRACTIONS) {
                out = entry.getKey().matcher(out).replaceAll(entry.getValue());
            }
            for (Map.Entry<String, String> bn : BN_FORMAL_HONORIFICS.entrySet()) {
                out = out.replaceAll("(?u)(?<![\\u0980-\\u09FF])" + Pattern.quote(bn.getKey())
                        + "(?![\\u0980-\\u09FF])", bn.getValue());
            }
        }
        return out;
    }

    private static String ensureSentenceEnds(String text, String style) {
        if (text.isEmpty()) return text;
        if (HexOfflineSettings.STYLE_NOTES.equals(style) && text.contains("\n- ")) {
            return text;
        }
        char last = text.charAt(text.length() - 1);
        if (last == '.' || last == '?' || last == '!' || last == '।' || last == ':' || last == '\n') {
            return text;
        }
        boolean hasBengali = containsBengali(text);
        return text + (hasBengali ? "।" : ".");
    }

    private static String applyLetterCase(String text, String mode) {
        return switch (HexOfflineSettings.normalizeCase(mode)) {
            case HexOfflineSettings.CASE_LOWER -> text.toLowerCase(Locale.ROOT);
            case HexOfflineSettings.CASE_UPPER -> text.toUpperCase(Locale.ROOT);
            case HexOfflineSettings.CASE_KEEP -> text;
            default -> {
                Matcher m = SENTENCE_CAP.matcher(text);
                StringBuffer sb = new StringBuffer();
                while (m.find()) {
                    m.appendReplacement(sb, Matcher.quoteReplacement(
                            m.group(1) + m.group(2).toUpperCase(Locale.ROOT)));
                }
                m.appendTail(sb);
                yield sb.toString();
            }
        };
    }

    private static String applyFrenchSpacing(String text) {
        return FRENCH_SPACE.matcher(text).replaceAll(" $1");
    }

    private static String applyReplacementsAndFixes(
            String text,
            HexVocabularyStore.VocabSnapshot vocab,
            List<HexLearnedFixesStore.FixRule> learnedFixes) {
        String out = text;
        List<Map.Entry<String, String>> ordered = new ArrayList<>();
        if (learnedFixes != null) {
            for (HexLearnedFixesStore.FixRule r : learnedFixes) {
                if (r != null && r.enabled && !r.heard.isEmpty() && !r.meant.isEmpty()) {
                    ordered.add(Map.entry(r.heard, r.meant));
                }
            }
        }
        if (vocab != null && vocab.replacements != null) {
            for (HexVocabularyStore.WordReplacement r : vocab.replacements) {
                if (r != null && !r.from.isEmpty() && !r.to.isEmpty()) {
                    ordered.add(Map.entry(r.from, r.to));
                }
            }
        }
        ordered.sort((a, b) -> Integer.compare(b.getKey().length(), a.getKey().length()));
        for (Map.Entry<String, String> pair : ordered) {
            out = replaceWholeTerm(out, pair.getKey(), pair.getValue());
        }
        return out;
    }

    private static String restoreVocabularyCasing(String text, HexVocabularyStore.VocabSnapshot vocab) {
        if (vocab == null || vocab.words == null || vocab.words.isEmpty()) return text;
        String out = text;
        List<String> sorted = new ArrayList<>(vocab.words);
        sorted.sort((a, b) -> Integer.compare(b.length(), a.length()));
        for (String term : sorted) {
            if (term == null || term.trim().isEmpty()) continue;
            out = replaceWholeTerm(out, term.trim(), term.trim());
        }
        return out;
    }

    static String replaceWholeTerm(String text, String from, String to) {
        if (from.isEmpty()) return text;
        boolean asciiEdge = isWordChar(from.charAt(0)) && isWordChar(from.charAt(from.length() - 1));
        String pat = asciiEdge
                ? ("(?<![\\p{L}\\p{N}])" + Pattern.quote(from) + "(?![\\p{L}\\p{N}])")
                : Pattern.quote(from);
        return Pattern.compile(pat, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                .matcher(text).replaceAll(Matcher.quoteReplacement(to));
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c);
    }

    private static String capitalizeFirst(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static boolean containsBengali(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF' && (c < '\u09E6' || c > '\u09EF')) return true;
        }
        return false;
    }

    public static String toBengaliDigits(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') sb.append((char) ('\u09E6' + (c - '0')));
            else sb.append(c);
        }
        return sb.toString();
    }

    private static Map<String, Integer> buildEnOnes() {
        Map<String, Integer> m = new HashMap<>();
        String[] w = {"zero","one","two","three","four","five","six","seven","eight","nine",
                "ten","eleven","twelve","thirteen","fourteen","fifteen","sixteen","seventeen","eighteen","nineteen"};
        for (int i = 0; i < w.length; i++) m.put(w[i], i);
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, Integer> buildEnTens() {
        Map<String, Integer> m = new HashMap<>();
        m.put("twenty", 20); m.put("thirty", 30); m.put("forty", 40); m.put("fifty", 50);
        m.put("sixty", 60); m.put("seventy", 70); m.put("eighty", 80); m.put("ninety", 90);
        return Collections.unmodifiableMap(m);
    }

    private static List<Map.Entry<Pattern, String>> buildPunctRules() {
        List<Map.Entry<Pattern, String>> r = new ArrayList<>();
        r.add(Map.entry(Pattern.compile("(?:^|\\s+)(?:new paragraph|নতুন অনুচ্ছেদ)(?=$|\\s+)",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "\n\n"));
        r.add(Map.entry(Pattern.compile("(?:^|\\s+)(?:new line|next line|নতুন লাইন)(?=$|\\s+)",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "\n"));
        r.add(Map.entry(Pattern.compile("\\s*\\bquestion mark\\b|(?:^|\\s+)প্রশ্নবোধক(?=$|[\\s,.!?।])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "?"));
        r.add(Map.entry(Pattern.compile("\\s*\\bexclamation (?:mark|point)\\b|(?:^|\\s+)বিস্ময়সূচক(?=$|[\\s,.!?।])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "!"));
        r.add(Map.entry(Pattern.compile("\\s*\\b(?:full stop|period)\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "."));
        r.add(Map.entry(Pattern.compile("(?u)(?:^|\\s+)দাড়ি(?=$|[\\s,.!?।])"), "।"));
        r.add(Map.entry(Pattern.compile("\\s*\\bcomma\\b|(?:^|\\s+)কমা(?=$|[\\s,.!?।])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), ","));
        r.add(Map.entry(Pattern.compile("\\s*\\bsemicolon\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), ";"));
        r.add(Map.entry(Pattern.compile("\\s*\\bcolon\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), ":"));
        return Collections.unmodifiableList(r);
    }

    private static List<Map.Entry<Pattern, String>> buildFormalContractions() {
        List<Map.Entry<Pattern, String>> list = new ArrayList<>();
        list.add(Map.entry(Pattern.compile("(?i)\\bgonna\\b"), "going to"));
        list.add(Map.entry(Pattern.compile("(?i)\\bwanna\\b"), "want to"));
        list.add(Map.entry(Pattern.compile("(?i)\\bgotta\\b"), "have to"));
        list.add(Map.entry(Pattern.compile("(?i)\\bkinda\\b"), "somewhat"));
        list.add(Map.entry(Pattern.compile("(?i)\\bdunno\\b"), "do not know"));
        return Collections.unmodifiableList(list);
    }

    private static Map<String, String> buildBnFormalHonorifics() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("তুমি", "আপনি");
        m.put("তোমার", "আপনার");
        m.put("তোমাকে", "আপনাকে");
        m.put("তোমরা", "আপনারা");
        m.put("করো", "করুন");
        m.put("দাও", "দিন");
        m.put("বলো", "বলুন");
        m.put("যাও", "যান");
        m.put("আসো", "আসুন");
        m.put("দেখো", "দেখুন");
        return Collections.unmodifiableMap(m);
    }
}

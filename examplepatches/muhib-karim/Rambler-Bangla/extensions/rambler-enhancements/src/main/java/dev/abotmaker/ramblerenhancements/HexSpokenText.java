/*
 * Anomaly Hex deterministic post-processing pipeline (5 Styles, Spoken Lists, Numbers,
 * Punctuation, Case, French Spacing, Signature, Custom Replacements & Learned Fixes).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

/** Deterministic &lt;1 ms dictation formatter combining Anomaly Hex ({@code SpokenText.kt}) and Bangla rules. */
public final class HexSpokenText {
    public static final class FormattedOutput {
        public final String text; public final boolean clearedAll; public final int deletePrecedingWords;
        public FormattedOutput(String t, boolean c, int d) { text = t == null ? "" : t; clearedAll = c; deletePrecedingWords = Math.max(0, d); }
    }

    private static final Pattern MULTI_SPACES = Pattern.compile("[ \\t]{2,}"),
            NEWLINE_SPACES = Pattern.compile("[ \\t]*\\n[ \\t]*"),
            NUMBERED_LIST_CUE = Pattern.compile("(?iu)(?:\\b(?:number|item|point|step)\\s+(?:one|two|three|four|five|1|2|3|4|5)\\b|(?:এক|দুই|তিন|চার|পাঁচ)\\s*(?:নাম্বার|নম্বর))[:,]?\\s+"),
            ORDINAL_LIST_CUE = Pattern.compile("(?iu)\\b(first|second|third|fourth|fifth)\\b[:,]?\\s+"),
            BULLET_CLAUSE_SPLIT = Pattern.compile("\\s*(?:\\n|;|\\bnext point\\b|\\bbullet\\b)\\s*"),
            TRAILING_SEG_PUNCT = Pattern.compile("[,.;]+$"),
            SENTENCE_CAP = Pattern.compile("(^|[.!?।]\\s+|\\n(?:-\\s+|\\d+\\.\\s+)?)(\\p{Ll})"),
            LONE_I = Pattern.compile("\\bi(?=['’]|\\b)"),
            FRENCH_SPACE = Pattern.compile("\\s*([;:?!])"),
            SPACE_BEFORE_PUNCT = Pattern.compile("\\s+([,.;:!?।])"),
            TRAILING_PERIOD_ONLY = Pattern.compile("(?<!\\.)\\.$"),
            FORMAL_EN_PAT = Pattern.compile("(?i)\\b(gonna|wanna|gotta|kinda|dunno)\\b"),
            FORMAL_BN_PAT = Pattern.compile("(?u)(?<![\\u0980-\\u09FF])(তুমি|তোমার|তোমাকে|তোমরা|করো|দাও|বলো|যাও|আসো|দেখো)(?![\\u0980-\\u09FF])");
    private static final Map<String, String> FORMAL_EN_MAP = Map.of("gonna", "going to", "wanna", "want to", "gotta", "have to", "kinda", "somewhat", "dunno", "do not know"),
            FORMAL_BN_MAP = Map.of("তুমি", "আপনি", "তোমার", "আপনার", "তোমাকে", "আপনাকে", "তোমরা", "আপনারা", "করো", "করুন", "দাও", "দিন", "বলো", "বলুন", "যাও", "যান", "আসো", "আসুন", "দেখো", "দেখুন");
    private static final List<Map.Entry<Pattern, String>> SPOKEN_PUNCT_RULES = buildPunctRules();

    private HexSpokenText() {}

    public static FormattedOutput format(String raw, HexOfflineSettings.Snapshot cfg,
            HexVocabularyStore.VocabSnapshot vocab, List<HexLearnedFixesStore.FixRule> fixes, boolean bnDigits) {
        if (raw == null) return new FormattedOutput("", false, 0);
        String work = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC);
        if (work.isEmpty()) return new FormattedOutput("", false, 0);
        HexOfflineSettings.Snapshot s = cfg != null ? cfg : HexOfflineSettings.Snapshot.defaults();
        String style = HexOfflineSettings.normalizeStyle(s.style);
        if (HexOfflineSettings.STYLE_VERBATIM.equals(style)) {
            return new FormattedOutput(MULTI_SPACES.matcher(applyReplacementsAndFixes(work, vocab, fixes)).replaceAll(" ").trim(), false, 0);
        }
        Set<String> prot = (vocab != null && vocab.words != null) ? new HashSet<>(vocab.words) : Collections.emptySet();
        HexSpokenCleanup.CleanupResult cl = HexSpokenCleanup.clean(work, s.language, s.removeFillers,
                s.voiceEditCommands, HexOfflineSettings.HEDGE_AGGRESSIVE.equals(s.hedgeMode), prot);
        if (cl.clearedAll || cl.text.isEmpty()) return new FormattedOutput("", cl.clearedAll, cl.deletePrecedingWords);
        work = cl.text;
        if (s.punctuationCommands) work = applySpokenPunctuation(work);
        if (s.spokenNumbers) work = HexSpokenNumbers.digits(work, vocab != null ? vocab.words : Collections.emptyList(), bnDigits);
        work = restoreVocabularyCasing(applyReplacementsAndFixes(HexSpokenCleanup.counts(HexSpokenCleanup.symbols(work, s.language), s.language), vocab, fixes), vocab);
        if (s.smartLists || HexOfflineSettings.STYLE_NOTES.equals(style)) work = applySmartLists(work, HexOfflineSettings.STYLE_NOTES.equals(style));
        work = applyStylePass(work, style);
        if (s.sentenceEnds && !HexOfflineSettings.STYLE_CASUAL.equals(style)) work = ensureSentenceEnds(work, style);
        work = applyLetterCase(work, s.letterCase);
        work = SPACE_BEFORE_PUNCT.matcher(work).replaceAll("$1");
        if (s.frenchSpacing && s.language.toLowerCase(Locale.ROOT).startsWith("fr")) work = FRENCH_SPACE.matcher(work).replaceAll(" $1");
        work = MULTI_SPACES.matcher(NEWLINE_SPACES.matcher(work).replaceAll("\n")).replaceAll(" ").trim();
        if (!s.signature.isEmpty() && !work.isEmpty()) work = work + "\n" + s.signature;
        return new FormattedOutput(work, false, cl.deletePrecedingWords);
    }

    static String applySpokenPunctuation(String text) {
        String w = text; for (Map.Entry<Pattern, String> r : SPOKEN_PUNCT_RULES) w = r.getKey().matcher(w).replaceAll(Matcher.quoteReplacement(r.getValue())); return w;
    }
    static String applySpokenNumbers(String text, boolean bn) { return HexSpokenNumbers.digits(text, Collections.emptyList(), bn); }

    static String applySmartLists(String text, boolean forceBullets) {
        int exp = 0, ord = 0; for (Matcher m = NUMBERED_LIST_CUE.matcher(text); m.find(); ) exp++;
        if (exp >= 2) return formatSplitSegments(NUMBERED_LIST_CUE.split(text));
        boolean sawFirst = false;
        for (Matcher m = ORDINAL_LIST_CUE.matcher(text); m.find(); ) { if ("first".equalsIgnoreCase(m.group(1))) sawFirst = true; ord++; }
        if (sawFirst && ord >= 2) return formatSplitSegments(ORDINAL_LIST_CUE.split(text));
        if (forceBullets) {
            String[] ps = BULLET_CLAUSE_SPLIT.split(text);
            if (ps.length >= 2) {
                StringBuilder out = new StringBuilder();
                for (String p : ps) { String s = p.trim(); if (!s.isEmpty()) { if (out.length() > 0) out.append('\n'); out.append("- ").append(capitalizeFirst(s)); } }
                if (out.length() > 0) return out.toString();
            }
        }
        return text;
    }

    private static String formatSplitSegments(String[] segs) {
        StringBuilder out = new StringBuilder(); int idx = 1;
        if (segs.length > 0 && !segs[0].trim().isEmpty()) out.append(segs[0].trim()).append('\n');
        for (int i = 1; i < segs.length; i++) {
            String s = TRAILING_SEG_PUNCT.matcher(segs[i].trim()).replaceAll("").trim();
            if (!s.isEmpty()) { if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n'); out.append(idx++).append(". ").append(capitalizeFirst(s)); }
        }
        return out.toString();
    }

    private static String applyStylePass(String text, String style) {
        String out = LONE_I.matcher(text).replaceAll("I");
        if (HexOfflineSettings.STYLE_CASUAL.equals(style)) return TRAILING_PERIOD_ONLY.matcher(out.trim()).replaceAll("");
        if (HexOfflineSettings.STYLE_FORMAL.equals(style)) {
            out = HexSpokenCleanup.replaceWithBuffer(out, FORMAL_EN_PAT, m -> FORMAL_EN_MAP.getOrDefault(m.group(1).toLowerCase(Locale.ROOT), m.group(0)));
            out = HexSpokenCleanup.replaceWithBuffer(out, FORMAL_BN_PAT, m -> FORMAL_BN_MAP.getOrDefault(m.group(1), m.group(0)));
        }
        return out;
    }

    private static String ensureSentenceEnds(String text, String style) {
        if (text.isEmpty() || (HexOfflineSettings.STYLE_NOTES.equals(style) && text.contains("\n- "))) return text;
        char last = text.charAt(text.length() - 1);
        return (last == '.' || last == '?' || last == '!' || last == '।' || last == ':' || last == '\n') ? text : (text + (containsBengali(text) ? "।" : "."));
    }

    private static String applyLetterCase(String text, String mode) {
        return switch (HexOfflineSettings.normalizeCase(mode)) {
            case HexOfflineSettings.CASE_LOWER -> text.toLowerCase(Locale.ROOT);
            case HexOfflineSettings.CASE_UPPER -> text.toUpperCase(Locale.ROOT);
            case HexOfflineSettings.CASE_KEEP -> text;
            default -> HexSpokenCleanup.replaceWithBuffer(text, SENTENCE_CAP, m -> m.group(1) + m.group(2).toUpperCase(Locale.ROOT));
        };
    }

    private static String applyReplacementsAndFixes(String text, HexVocabularyStore.VocabSnapshot vocab, List<HexLearnedFixesStore.FixRule> fixes) {
        List<Map.Entry<String, String>> ord = new ArrayList<>();
        if (fixes != null) for (HexLearnedFixesStore.FixRule r : fixes) if (r != null && r.enabled && !r.heard.isEmpty() && !r.meant.isEmpty()) ord.add(Map.entry(r.heard, r.meant));
        if (vocab != null && vocab.replacements != null) for (HexVocabularyStore.WordReplacement r : vocab.replacements) if (r != null && !r.from.isEmpty() && !r.to.isEmpty()) ord.add(Map.entry(r.from, r.to));
        ord.sort((a, b) -> Integer.compare(b.getKey().length(), a.getKey().length()));
        String out = text; for (Map.Entry<String, String> p : ord) out = replaceWholeTerm(out, p.getKey(), p.getValue()); return out;
    }

    private static String restoreVocabularyCasing(String text, HexVocabularyStore.VocabSnapshot vocab) {
        if (vocab == null || vocab.words == null || vocab.words.isEmpty()) return text;
        List<String> sorted = new ArrayList<>(vocab.words); sorted.sort((a, b) -> Integer.compare(b.length(), a.length()));
        String out = text; for (String t : sorted) if (t != null && !t.trim().isEmpty()) { String tr = t.trim(); out = replaceWholeTerm(out, tr, tr); }
        return out;
    }

    static String replaceWholeTerm(String text, String from, String to) {
        if (from.isEmpty()) return text;
        String nf = Normalizer.normalize(from, Normalizer.Form.NFC), nt = Normalizer.normalize(to, Normalizer.Form.NFC);
        String pat = (isWordChar(nf.charAt(0)) ? "(?<![\\p{L}\\p{N}\\p{M}])" : "") + Pattern.quote(nf)
                + (isWordChar(nf.charAt(nf.length() - 1)) ? "(?![\\p{L}\\p{N}\\p{M}])" : "");
        return Pattern.compile(pat, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(text).replaceAll(Matcher.quoteReplacement(nt));
    }

    private static boolean isWordChar(char c) {
        int t = Character.getType(c); return Character.isLetterOrDigit(c) || t == Character.NON_SPACING_MARK || t == Character.COMBINING_SPACING_MARK;
    }
    private static String capitalizeFirst(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    public static boolean containsBengali(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c >= '\u0980' && c <= '\u09FF' && (c < '\u09E6' || c > '\u09EF')) return true; }
        return false;
    }
    public static String toBengaliDigits(String s) { return HexSpokenNumbers.toBengaliDigits(s); }

    private static List<Map.Entry<Pattern, String>> buildPunctRules() {
        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        String[] spec = {
                "(?:^|\\s+)(?:new paragraph|নতুন অনুচ্ছেদ)(?=$|\\s+)", "\n\n", "(?:^|\\s+)(?:new line|next line|নতুন লাইন)(?=$|\\s+)", "\n",
                "\\s*\\bquestion mark\\b|(?:^|\\s+)প্রশ্নবোধক(?=$|[\\s,.!?।])", "?",
                "\\s*\\bexclamation (?:mark|point)\\b|(?:^|\\s+)বিস্ময়সূচক(?=$|[\\s,.!?।])", "!",
                "\\s*\\b(?:full stop|period)\\b", ".", "(?u)(?:^|\\s+)দাড়ি(?=$|[\\s,.!?।])", "।",
                "\\s*\\bcomma\\b|(?:^|\\s+)কমা(?=$|[\\s,.!?।])", ",", "\\s*\\bsemicolon\\b", ";", "\\s*\\bcolon\\b", ":"};
        List<Map.Entry<Pattern, String>> r = new ArrayList<>(spec.length / 2);
        for (int i = 0; i < spec.length; i += 2) r.add(Map.entry(Pattern.compile(spec[i], spec[i].startsWith("(?u)") ? 0 : flags), spec[i + 1]));
        return Collections.unmodifiableList(r);
    }
}

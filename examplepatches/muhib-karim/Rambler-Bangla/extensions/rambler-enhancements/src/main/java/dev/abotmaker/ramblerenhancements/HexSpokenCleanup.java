/*
 * Deterministic spoken cleanup (Anomaly Hex MIT parity + Humming voice edits + Bangla fillers).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ultra-fast (&lt;1 ms) deterministic speech-disfluency cleaner ported from Anomaly Hex
 * ({@code SpokenCleanup.kt}) and expanded with Humming voice editing commands plus native
 * Bengali ({@code bn}) hesitation/correction rules.
 */
public final class HexSpokenCleanup {
    public static final class CleanupResult {
        public final String text;
        public final boolean clearedAll;
        public final int deletePrecedingWords;

        public CleanupResult(String text, boolean clearedAll, int deletePrecedingWords) {
            this.text = text == null ? "" : text;
            this.clearedAll = clearedAll;
            this.deletePrecedingWords = Math.max(0, deletePrecedingWords);
        }
    }

    private static final Pattern EN_STUTTER = Pattern.compile(
            "(?iu)\\b(\\p{L}{1,16})(?:\\s+\\1){1,3}\\b");
    private static final Pattern BN_STUTTER = Pattern.compile(
            "(?u)(?<![\\u0980-\\u09FF])([\\u0980-\\u09FF]{1,18})(?:\\s+\\1){2,4}(?![\\u0980-\\u09FF])");

    private static final Pattern CLEAR_ALL_CMD = Pattern.compile(
            "(?iu)^(?:clear that|clear sentence|clear all|cancel that|বাতিল করো|সব মোছো)$");
    private static final Pattern DELETE_LAST_WORD_CMD = Pattern.compile(
            "(?iu)(?:^|\\s+)(?:scratch that|delete last word|delete that word|undo last|আগের শব্দ মোছো)$");

    private static final Pattern EN_SELF_CORRECTION = Pattern.compile(
            "(?iu)\\b\\p{L}[\\p{L}'-]*(?:[\\s,]+(?:wait no|no wait|sorry i mean|actually no|actually wait)|,\\s*i mean)\\s+");
    private static final Pattern BN_SELF_CORRECTION = Pattern.compile(
            "(?u)[\\u0980-\\u09FF]+[\\s,]+(?:সরি মানে|ভুল বললাম|না না মানে|মানে হলো না)\\s+");

    private static final Set<String> INTENTIONAL_EN_REPEATS = Set.of("had", "that", "bye", "ha", "no", "blah");

    private static final Pattern EN_FILLER_WORDS = Pattern.compile(
            "(?iu)(?:^|(?<=\\s|[(\\[\"]))(?:uh+|um+|uhm+|er+|erm+|ah+|hmm+|mhm+|mm+)(?=$|[\\s,.;:!?)'\"\\]])");
    private static final Pattern ES_FILLER_WORDS = Pattern.compile(
            "(?iu)(?:^|(?<=\\s))(?:eh+|este+|pues bueno|o sea)(?=$|[\\s,.;:!?])");
    private static final Pattern DE_FILLER_WORDS = Pattern.compile(
            "(?iu)(?:^|(?<=\\s))(?:äh+|ähm+|hm+|öhm+|tja)(?=$|[\\s,.;:!?])");
    private static final Pattern NO_FILLER_WORDS = Pattern.compile(
            "(?iu)(?:^|(?<=\\s))(?:øh+|eh+|hm+|liksom)(?=$|[\\s,.;:!?])");
    private static final Pattern BN_FILLER_WORDS = Pattern.compile(
            "(?u)(?:^|(?<=\\s|[।,]))(?:উম+|আহ+|অ্যাঁ+|হুঁ+|ইয়ে মানে|আসলে মানে)(?=$|[\\s।,.;:!?])");

    private static final Pattern AGGRESSIVE_HEDGES = Pattern.compile(
            "(?iu)(?:^|(?<=\\s|[(\"]))(?:you know|sort of|kind of|basically|literally)(?=$|[\\s,.;:!?])");

    private static final Pattern MULTI_COMMA_CLEAN = Pattern.compile("\\s*,\\s*(?:,\\s*)+");
    private static final Pattern SPACE_BEFORE_PUNCT = Pattern.compile("\\s+([,.;:!?।])");
    private static final Pattern MULTI_SPACES = Pattern.compile("[ \\t]{2,}");

    private static final Map<String, Pattern> LANG_FILLERS = buildLangFillers();

    private HexSpokenCleanup() {}

    public static CleanupResult clean(
            String input,
            String languageCode,
            boolean removeFillers,
            boolean voiceEditCommands,
            boolean aggressiveHedges,
            Set<String> protectedTokens) {
        if (input == null) return new CleanupResult("", false, 0);
        String work = input.trim();
        if (work.isEmpty()) return new CleanupResult("", false, 0);

        Set<String> protectedLower = lowerSet(protectedTokens);

        if (voiceEditCommands) {
            if (CLEAR_ALL_CMD.matcher(work).matches()) {
                return new CleanupResult("", true, 0);
            }
            if (DELETE_LAST_WORD_CMD.matcher(work).find()) {
                String stripped = DELETE_LAST_WORD_CMD.matcher(work).replaceAll("").trim();
                if (stripped.isEmpty()) {
                    return new CleanupResult("", false, 1);
                }
                work = dropLastWord(stripped);
            }
            // Spoken inline correction e.g. "Tuesday wait no Wednesday" -> "Wednesday"
            work = EN_SELF_CORRECTION.matcher(work).replaceAll("");
            work = BN_SELF_CORRECTION.matcher(work).replaceAll("");
        }

        if (removeFillers) {
            work = deduplicateStutters(work, protectedLower);
            String lang = normalizeLangPrefix(languageCode);
            Pattern langPattern = LANG_FILLERS.getOrDefault(lang, EN_FILLER_WORDS);
            work = stripProtectedAware(work, EN_FILLER_WORDS, protectedLower);
            if (langPattern != EN_FILLER_WORDS) {
                work = stripProtectedAware(work, langPattern, protectedLower);
            }
            work = stripProtectedAware(work, BN_FILLER_WORDS, protectedLower);
            if (aggressiveHedges) {
                work = stripProtectedAware(work, AGGRESSIVE_HEDGES, protectedLower);
            }
        }

        work = MULTI_COMMA_CLEAN.matcher(work).replaceAll(", ");
        work = SPACE_BEFORE_PUNCT.matcher(work).replaceAll("$1");
        work = MULTI_SPACES.matcher(work).replaceAll(" ").trim();
        return new CleanupResult(work, false, 0);
    }

    private static String deduplicateStutters(String text, Set<String> protectedLower) {
        String pass1 = deduplicateWithPattern(text, EN_STUTTER, protectedLower);
        return deduplicateWithPattern(pass1, BN_STUTTER, protectedLower);
    }

    private static String deduplicateWithPattern(String text, Pattern pattern, Set<String> protectedLower) {
        Matcher m = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String word = m.group(1);
            String lower = word == null ? "" : word.toLowerCase(Locale.ROOT);
            if (!lower.isEmpty() && (protectedLower.contains(lower) || INTENTIONAL_EN_REPEATS.contains(lower))) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
            } else {
                m.appendReplacement(sb, Matcher.quoteReplacement(word == null ? "" : word));
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String stripProtectedAware(String text, Pattern p, Set<String> protectedLower) {
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String match = m.group(0);
            if (match != null && protectedLower.contains(match.trim().toLowerCase(Locale.ROOT))) {
                m.appendReplacement(sb, Matcher.quoteReplacement(match));
            } else {
                m.appendReplacement(sb, "");
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String dropLastWord(String s) {
        String trimmed = s.trim();
        int idx = trimmed.lastIndexOf(' ');
        return idx <= 0 ? "" : trimmed.substring(0, idx).trim();
    }

    private static Set<String> lowerSet(Set<String> src) {
        if (src == null || src.isEmpty()) return Collections.emptySet();
        Set<String> out = new HashSet<>(src.size());
        for (String w : src) {
            if (w != null && !w.trim().isEmpty()) {
                out.add(w.trim().toLowerCase(Locale.ROOT));
            }
        }
        return out;
    }

    private static String normalizeLangPrefix(String code) {
        if (code == null || code.isEmpty()) return "en";
        int dash = code.indexOf('-');
        String base = (dash > 0 ? code.substring(0, dash) : code).trim().toLowerCase(Locale.US);
        return base.isEmpty() ? "en" : base;
    }

    private static Map<String, Pattern> buildLangFillers() {
        Map<String, Pattern> m = new HashMap<>();
        m.put("en", EN_FILLER_WORDS);
        m.put("es", ES_FILLER_WORDS);
        m.put("de", DE_FILLER_WORDS);
        m.put("no", NO_FILLER_WORDS);
        m.put("nb", NO_FILLER_WORDS);
        m.put("nn", NO_FILLER_WORDS);
        m.put("bn", BN_FILLER_WORDS);
        return Collections.unmodifiableMap(m);
    }
}

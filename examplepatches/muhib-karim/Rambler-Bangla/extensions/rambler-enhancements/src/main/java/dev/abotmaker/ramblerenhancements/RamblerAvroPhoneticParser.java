/*
 * Rambler Bangla - Deterministic OmicronLab Avro Phonetic 5 parser.
 *
 * Loads OpenBangla Keyboard's GPL-3.0 avrophonetic.json ruleset compiled into
 * assets/rambler_ml/avro_phonetic.bin.gz.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerAvroData;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** Exact implementation of the OmicronLab Avro Phonetic specification. */
public final class RamblerAvroPhoneticParser {
    private static final int MATCH_PREFIX = 0, MATCH_SUFFIX = 1;
    private static final int SCOPE_VOWEL = 0, SCOPE_CONSONANT = 1, SCOPE_NUMBER = 2, SCOPE_PUNCTUATION = 3, SCOPE_EXACT = 4;

    private static final class Match {
        final int type;
        final int scope;
        final boolean negated;
        final String value;

        Match(int type, int scope, boolean negated, String value) {
            this.type = type;
            this.scope = scope;
            this.negated = negated;
            this.value = value;
        }
    }

    private static final class Rule {
        final String replace;
        final Match[] matches;

        Rule(String replace, Match[] matches) {
            this.replace = replace;
            this.matches = matches;
        }
    }

    private static final class PatternEntry {
        final String find;
        final String replace;
        final Rule[] rules;

        PatternEntry(String find, String replace, Rule[] rules) {
            this.find = find;
            this.replace = replace;
            this.rules = rules;
        }
    }

    private static final class RuleSet {
        final boolean[] vowel = new boolean[128];
        final boolean[] consonant = new boolean[128];
        final boolean[] number = new boolean[128];
        final boolean[] caseSensitive = new boolean[128];
        final int maxFindLen;
        final Map<String, PatternEntry> byFind;

        RuleSet(String vowels, String consonants, String caseSens, String numbers, List<PatternEntry> patterns) {
            mark(vowel, vowels, true);
            mark(consonant, consonants, true);
            mark(number, numbers, false);
            mark(caseSensitive, caseSens, true);
            int maxLen = 1;
            Map<String, PatternEntry> map = new HashMap<>(patterns.size() * 2);
            for (PatternEntry p : patterns) {
                if (p.find.length() > maxLen) maxLen = p.find.length();
                map.putIfAbsent(p.find, p);
            }
            this.maxFindLen = maxLen;
            this.byFind = map;
        }

        private static void mark(boolean[] lut, String chars, boolean bothCases) {
            if (chars == null) return;
            for (int i = 0; i < chars.length(); i++) {
                char c = chars.charAt(i);
                if (c < 128) lut[c] = true;
                if (bothCases) {
                    char lo = Character.toLowerCase(c);
                    char hi = Character.toUpperCase(c);
                    if (lo < 128) lut[lo] = true;
                    if (hi < 128) lut[hi] = true;
                }
            }
        }

        boolean isVowel(char c) { return c < 128 && vowel[c]; }
        boolean isConsonant(char c) { return c < 128 && consonant[c]; }
        boolean isNumber(char c) { return c < 128 && number[c]; }
        boolean isCaseSensitive(char c) { return c < 128 && caseSensitive[c]; }
        boolean isPunctuation(char c) { return !(isVowel(c) || isConsonant(c)); }
    }

    private static volatile RuleSet cachedRules;

    private RamblerAvroPhoneticParser() {}

    /** Converts using strict OmicronLab Avro Phonetic rules (Bengali digits & auto-dari enabled). */
    public static String parseStrict(String input) {
        return parse(input, true, true);
    }

    /**
     * Converts an ASCII/mixed input string using OmicronLab Avro Phonetic rules.
     *
     * @param input raw typed string
     * @param bengaliDigits if {@code false}, ASCII {@code 0-9} remain ASCII
     * @param autoDari if {@code false}, ASCII {@code .} stays {@code .} instead of {@code ।}
     */
    public static String parse(String input, boolean bengaliDigits, boolean autoDari) {
        if (input == null || input.isEmpty()) return "";
        RuleSet rules = loadRules();
        if (rules == null) return input;
        String fixed = fixString(input, rules);
        int len = fixed.length();
        StringBuilder out = new StringBuilder(len * 2);
        for (int cur = 0; cur < len; ) {
            char curChar = fixed.charAt(cur);
            if (!bengaliDigits && rules.isNumber(curChar)) {
                out.append(curChar);
                cur++;
                continue;
            }
            if (!autoDari && curChar == '.') {
                out.append('.');
                cur++;
                continue;
            }
            PatternEntry matched = null;
            int maxTry = Math.min(rules.maxFindLen, len - cur);
            for (int fl = maxTry; fl >= 1; fl--) {
                PatternEntry p = rules.byFind.get(fixed.substring(cur, cur + fl));
                if (p != null) {
                    if (!autoDari && p.find.indexOf('.') >= 0 && allDots(p.find)) continue;
                    matched = p;
                    break;
                }
            }
            if (matched == null) {
                out.append(curChar);
                cur++;
                continue;
            }
            int end = cur + matched.find.length();
            String rep = matched.replace;
            for (Rule rule : matched.rules) {
                if (matchesAll(fixed, cur, end, rule.matches, rules)) {
                    rep = rule.replace;
                    break;
                }
            }
            out.append(rep);
            cur = end;
        }
        return out.toString();
    }

    /** Preserves case only for Avro case-sensitive characters ({@code oiudgjnrstyz}). */
    static String fixString(String input, RuleSet rules) {
        char[] out = new char[input.length()];
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            out[i] = rules.isCaseSensitive(c) ? c : Character.toLowerCase(c);
        }
        return new String(out);
    }

    static boolean isLoaded() {
        return cachedRules != null;
    }

    static void preload() {
        if (cachedRules != null) return;
        try {
            Thread t = new Thread(RamblerAvroPhoneticParser::loadRules, "rambler-avro-rules");
            t.setDaemon(true);
            t.start();
        } catch (Throwable ignored) {}
    }

    private static boolean allDots(String s) {
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) != '.') return false;
        return true;
    }

    private static boolean matchesAll(String fixed, int cur, int end, Match[] matches, RuleSet rules) {
        int len = fixed.length();
        for (Match m : matches) {
            boolean ok;
            if (m.scope == SCOPE_EXACT) {
                if (m.type == MATCH_PREFIX) {
                    int s = cur - m.value.length();
                    ok = s >= 0 && fixed.regionMatches(s, m.value, 0, m.value.length());
                } else {
                    ok = end + m.value.length() <= len && fixed.regionMatches(end, m.value, 0, m.value.length());
                }
            } else {
                int chk = m.type == MATCH_PREFIX ? (cur - 1) : end;
                if (chk < 0 || chk >= len) {
                    ok = (m.scope == SCOPE_PUNCTUATION);
                } else {
                    char ch = fixed.charAt(chk);
                    ok = switch (m.scope) {
                        case SCOPE_VOWEL -> rules.isVowel(ch);
                        case SCOPE_CONSONANT -> rules.isConsonant(ch);
                        case SCOPE_NUMBER -> rules.isNumber(ch);
                        case SCOPE_PUNCTUATION -> rules.isPunctuation(ch);
                        default -> false;
                    };
                }
            }
            if (m.negated) ok = !ok;
            if (!ok) return false;
        }
        return true;
    }

    private static RuleSet loadRules() {
        RuleSet rs = cachedRules;
        if (rs != null) return rs;
        synchronized (RamblerAvroPhoneticParser.class) {
            if (cachedRules != null) return cachedRules;
            try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzipAsset(GboardRamblerAvroData.PHONETIC_ASSET_NAME, 8192);
                 BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {
                String header = br.readLine();
                if (!"AVRO_PHONETIC_V1".equals(header)) return null;
                String vowels = "", consonants = "", caseSens = "", numbers = "";
                List<PatternEntry> patterns = new ArrayList<>(300);
                String curFind = null, curRep = null;
                List<Rule> curRules = new ArrayList<>();
                String curRuleRep = null;
                List<Match> curMatches = new ArrayList<>();
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.isEmpty()) continue;
                    String[] parts = splitTabs(line);
                    String tag = parts[0];
                    if ("V".equals(tag) && parts.length >= 2) vowels = unescape(parts[1]);
                    else if ("C".equals(tag) && parts.length >= 2) consonants = unescape(parts[1]);
                    else if ("S".equals(tag) && parts.length >= 2) caseSens = unescape(parts[1]);
                    else if ("N".equals(tag) && parts.length >= 2) numbers = unescape(parts[1]);
                    else if ("P".equals(tag) && parts.length >= 3) {
                        flushRule(curRules, curRuleRep, curMatches);
                        curRuleRep = null;
                        curMatches.clear();
                        flushPattern(patterns, curFind, curRep, curRules);
                        curRules.clear();
                        curFind = unescape(parts[1]);
                        curRep = unescape(parts[2]);
                    } else if ("R".equals(tag) && parts.length >= 2) {
                        flushRule(curRules, curRuleRep, curMatches);
                        curMatches.clear();
                        curRuleRep = unescape(parts[1]);
                    } else if ("M".equals(tag) && parts.length >= 3) {
                        int type = "suffix".equals(parts[1]) ? MATCH_SUFFIX : MATCH_PREFIX;
                        String rawScope = unescape(parts[2]);
                        boolean neg = rawScope.startsWith("!");
                        String sc = neg ? rawScope.substring(1) : rawScope;
                        int scope = switch (sc) {
                            case "vowel" -> SCOPE_VOWEL;
                            case "consonant" -> SCOPE_CONSONANT;
                            case "number" -> SCOPE_NUMBER;
                            case "punctuation" -> SCOPE_PUNCTUATION;
                            case "exact" -> SCOPE_EXACT;
                            default -> -1;
                        };
                        String val = parts.length >= 4 ? unescape(parts[3]) : "";
                        curMatches.add(new Match(type, scope, neg, val));
                    }
                }
                flushRule(curRules, curRuleRep, curMatches);
                flushPattern(patterns, curFind, curRep, curRules);
                cachedRules = new RuleSet(vowels, consonants, caseSens, numbers, patterns);
                return cachedRules;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static void flushRule(List<Rule> rules, String rep, List<Match> matches) {
        if (rep != null) rules.add(new Rule(rep, matches.toArray(new Match[0])));
    }

    private static void flushPattern(List<PatternEntry> patterns, String find, String rep, List<Rule> rules) {
        if (find != null) patterns.add(new PatternEntry(find, rep != null ? rep : "", rules.toArray(new Rule[0])));
    }

    static String[] splitTabs(String line) {
        List<String> out = new ArrayList<>(4);
        int start = 0, idx;
        while ((idx = line.indexOf('\t', start)) >= 0) {
            out.add(line.substring(start, idx));
            start = idx + 1;
        }
        out.add(line.substring(start));
        return out.toArray(new String[0]);
    }

    static String unescape(String s) {
        if (s.indexOf('\\') < 0) return s;
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                switch (n) {
                    case '\\' -> sb.append('\\');
                    case 't' -> sb.append('\t');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    default -> sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}

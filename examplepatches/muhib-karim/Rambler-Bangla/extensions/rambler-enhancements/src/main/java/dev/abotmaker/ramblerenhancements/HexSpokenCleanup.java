/*
 * Deterministic spoken cleanup (Anomaly Hex MIT parity + Humming voice edits + Bangla fillers).
 *
 * Copyright (c) 2026 Christopher Langton (Anomaly Hex, MIT License)
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors (GNU GPL v3.0)
 * Licensed under the GNU General Public License v3.0. See LICENSE, ATTRIBUTION.md, and THIRD-PARTY-NOTICES.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.util.*;
import java.util.function.Function;
import java.util.regex.*;

/** Ultra-fast (&lt;1 ms) deterministic speech-disfluency cleaner (EN/ES/DE/NO/BN). */
public final class HexSpokenCleanup {
    public static final class CleanupResult {
        public final String text; public final boolean clearedAll; public final int deletePrecedingWords;
        public CleanupResult(String t, boolean c, int d) { text = t == null ? "" : t; clearedAll = c; deletePrecedingWords = Math.max(0, d); }
    }

    private static final String LATIN_CHAR = "A-Za-z\\u00C0-\\u00D6\\u00D8-\\u00F6\\u00F8-\\u024F", CLOSE_MARKS = ",.;:!?\u2026\"\u201D\u00BB)";
    private static final Pattern EN_STUTTER = Pattern.compile("(?iu)(?<![" + LATIN_CHAR + "\\p{N}])([" + LATIN_CHAR + "]{1,16})(?:\\s+\\1){1,3}(?![" + LATIN_CHAR + "\\p{N}])"),
            EN_MULTI_STUTTER = Pattern.compile("(?iu)(?<![" + LATIN_CHAR + "\\p{N}])([" + LATIN_CHAR + "]{1,16}(?:\\s+[" + LATIN_CHAR + "]{1,16}){1,3})\\s+\\1(?![" + LATIN_CHAR + "\\p{N}])"),
            EN_FRAGMENT_STUTTER = Pattern.compile("(?i)(?<![" + LATIN_CHAR + "])([A-Za-z]{1,3})-\\s+(?=\\1[" + LATIN_CHAR + "])"),
            BN_STUTTER = Pattern.compile("(?u)(?<![\\u0980-\\u09FF])([\\u0980-\\u09FF]{1,18})(?:\\s+\\1){2,4}(?![\\u0980-\\u09FF])"),
            CLEAR_ALL_CMD = Pattern.compile("(?iu)^(?:clear that|clear sentence|clear all|cancel that|বাতিল করো|সব মোছো)$"),
            DELETE_LAST_WORD_CMD = Pattern.compile("(?iu)(?:^|\\s+)(?:scratch that|delete last word|delete that word|undo last|আগের শব্দ মোছো)$"),
            EN_SELF_CORRECTION = Pattern.compile("(?iu)(?<![" + LATIN_CHAR + "])([" + LATIN_CHAR + "][" + LATIN_CHAR + "'-]*)(?:[\\s,]+(?:wait no|no wait|sorry i mean|actually no|actually wait)|,\\s*i mean)\\s+"),
            BN_SELF_CORRECTION = Pattern.compile("(?u)(?<![\\u0980-\\u09FF])[\\u0980-\\u09FF]+[\\s,]+(?:সরি মানে|ভুল বললাম|না না মানে|মানে হলো না)(?![\\u0980-\\u09FF])\\s+"),
            EN_FILLER_WORDS = Pattern.compile("(?iu)(?:^|(?<=\\s|[(\\[\"]))((?:uh+|um+|uhm+|er+|erm+|ah+|hmm+|mhm+|mm+))(?!\\s+oh\\b)(?:,\\s*)?(?=$|[\\s,.;:!?)'\"\\]])"),
            ES_FILLER_WORDS = Pattern.compile("(?iu)(?:^|(?<=\\s))(eh+|este+|pues bueno|o sea)(?:,\\s*)?(?=$|[\\s,.;:!?])"),
            DE_FILLER_WORDS = Pattern.compile("(?iu)(?:^|(?<=\\s))(äh+|ähm+|hm+|öhm+|tja)(?:,\\s*)?(?=$|[\\s,.;:!?])"),
            NO_FILLER_WORDS = Pattern.compile("(?iu)(?:^|(?<=\\s))(øh+|eh+|hm+|liksom)(?:,\\s*)?(?=$|[\\s,.;:!?])"),
            BN_FILLER_WORDS = Pattern.compile("(?u)(?:^|(?<=\\s|[।,(\\[\"]))(উম+|আহ+|অ্যাঁ+|হুঁ+|ইয়ে মানে|আসলে মানে)(?![\\u0980-\\u09FF])(?:[।,]\\s*)?(?=$|[\\s।,.;:!?)'\"\\]])"),
            AGGRESSIVE_HEDGES = Pattern.compile("(?iu)(?:^|(?<=\\s|[(\"]))(you know|sort of|kind of|basically|literally)(?:,\\s*)?(?=$|[\\s,.;:!?])"),
            LEADING_ELLIPSIS_BEFORE_FILLER = Pattern.compile("(?iu)^(?:\\.\\.\\.|\\u2026)\\s+(?=(?:uh+|um+|uhm+|er+|erm+|ah+|hmm+|mhm+|mm+|eh+|este+|äh+|ähm+|øh+|উম+|আহ+|অ্যাঁ+|হুঁ+)(?:$|[\\s,.;:!?।]))"),
            MULTI_COMMA_CLEAN = Pattern.compile("\\s*,\\s*(?:,\\s*)+"), LEADING_COMMA_CLEAN = Pattern.compile("^\\s*,+\\s*"),
            SPACE_BEFORE_PUNCT = Pattern.compile("\\s+([,.;:!?।])"), MULTI_SPACES = Pattern.compile("[ \\t]{2,}"),
            NON_SPACE = Pattern.compile("\\S+"), WHITESPACE_SPLIT = Pattern.compile("\\s+"), DOT_SPLIT = Pattern.compile("\\.");

    private static final Set<String> INTENTIONAL_EN_REPEATS = Set.of("had", "that", "bye", "ha", "no", "blah"),
            NEGATION_PROTECT = Set.of("not no never none nothing nobody nowhere neither nor cannot cant dont doesnt didnt wont wouldnt shouldnt couldnt isnt arent wasnt werent hasnt havent hadnt mustnt neednt aint".split(" ")),
            SUPPORTED_LANGUAGES = Set.of("en", "es", "de", "no", "nb", "nn", "bn");
    private static final Map<String, Integer> COUNT_WORDS = buildCountWords();
    private static final Map<String, Pattern> LANG_FILLERS = Map.of(
            "en", EN_FILLER_WORDS, "es", ES_FILLER_WORDS, "de", DE_FILLER_WORDS,
            "no", NO_FILLER_WORDS, "nb", NO_FILLER_WORDS, "nn", NO_FILLER_WORDS, "bn", BN_FILLER_WORDS);

    private HexSpokenCleanup() {}

    public static boolean supports(String code) { return SUPPORTED_LANGUAGES.contains(normalizeLangPrefix(code)); }

    public static CleanupResult clean(String input, String languageCode, boolean removeFillers,
            boolean voiceEditCommands, boolean aggressiveHedges, Set<String> protectedTokens) {
        if (input == null) return new CleanupResult("", false, 0);
        String work = input.trim();
        if (work.isEmpty()) return new CleanupResult("", false, 0);
        Set<String> prot = lowerSet(protectedTokens);

        if (voiceEditCommands) {
            if (CLEAR_ALL_CMD.matcher(work).matches()) return new CleanupResult("", true, 0);
            if (DELETE_LAST_WORD_CMD.matcher(work).find()) {
                String stripped = DELETE_LAST_WORD_CMD.matcher(work).replaceAll("").trim();
                if (stripped.isEmpty()) return new CleanupResult("", false, 1);
                int sp = stripped.lastIndexOf(' ');
                work = sp <= 0 ? "" : stripped.substring(0, sp).trim();
            }
            work = BN_SELF_CORRECTION.matcher(applyEnglishSelfCorrections(work)).replaceAll("");
        }

        if (removeFillers) {
            work = LEADING_ELLIPSIS_BEFORE_FILLER.matcher(work).replaceFirst("");
            work = EN_FRAGMENT_STUTTER.matcher(work).replaceAll("");
            work = deduplicatePattern(deduplicateMultiWord(deduplicatePattern(work, EN_STUTTER, prot), prot), BN_STUTTER, prot);
            Pattern langPat = LANG_FILLERS.getOrDefault(normalizeLangPrefix(languageCode), EN_FILLER_WORDS);
            work = stripProtectedAware(work, EN_FILLER_WORDS, prot);
            if (langPat != EN_FILLER_WORDS) work = stripProtectedAware(work, langPat, prot);
            work = stripProtectedAware(work, BN_FILLER_WORDS, prot);
            if (aggressiveHedges) work = stripProtectedAware(work, AGGRESSIVE_HEDGES, prot);
            work = LEADING_COMMA_CLEAN.matcher(work).replaceFirst("");
        }

        work = MULTI_SPACES.matcher(SPACE_BEFORE_PUNCT.matcher(MULTI_COMMA_CLEAN.matcher(work).replaceAll(", ")).replaceAll("$1")).replaceAll(" ").trim();
        return new CleanupResult(work, false, 0);
    }

    /** Converts spoken "@" / "at sign" / "at the rate" email addresses. */
    public static String symbols(String text, String lang) {
        if (text == null || text.isEmpty() || !isEnglishLang(lang)) return text == null ? "" : text;
        if (!text.toLowerCase(Locale.ROOT).contains("at")) return text;
        List<SpanToken> tokens = gluedDomains(tokenizeSpans(text));
        List<TextEdit> edits = new ArrayList<>();
        for (int consumed = -1, i = 0; i < tokens.size(); ) {
            int[] marker = symbolMarker(tokens, i);
            if (marker == null) { i++; continue; }
            int end = marker[0], next = end + 1; boolean amb = marker[1] == 1;
            if (amb && next < tokens.size() && "of".equals(bareToken(tokens.get(next).word))) { i = next; continue; }
            DomainMatch domain = addressDomain(tokens, next);
            if (domain != null) {
                int start = i; List<String> local = new ArrayList<>();
                if (i - 1 > consumed && i - 1 >= 0) {
                    String part = localPart(tokens.get(i - 1).word);
                    if (part != null) {
                        local.add(part); start = i - 1;
                        while (start - 2 > consumed && start >= 2 && "dot".equals(tokens.get(start - 1).word.toLowerCase(Locale.ROOT))) {
                            String bef = localPart(tokens.get(start - 2).word);
                            if (bef == null) break;
                            local.add(0, bef); start -= 2;
                        }
                    }
                }
                edits.add(new TextEdit(tokens.get(start).start, tokens.get(domain.endIndex).end,
                        (String.join(".", local) + "@" + String.join(".", domain.labels)).toLowerCase(Locale.ROOT) + domain.trailing));
                consumed = domain.endIndex; i = domain.endIndex + 1;
            } else if (!amb && !"language".equals(next < tokens.size() ? bareToken(tokens.get(next).word) : "")) {
                edits.add(new TextEdit(tokens.get(i).start, tokens.get(end).end, "@" + takeTrailingMarks(tokens.get(end).word)));
                consumed = end; i = end + 1;
            } else i = end + 1;
        }
        return spliceEdits(text, edits);
    }

    /** Converts spoken count runs of 3+ numbers starting at 1. */
    public static String counts(String text, String lang) {
        if (text == null || text.isEmpty() || !isEnglishLang(lang)) return text == null ? "" : text;
        List<SpanToken> tokens = tokenizeSpans(text);
        List<TextEdit> edits = new ArrayList<>();
        for (int i = 0; i < tokens.size(); ) {
            String joined = joinedCount(tokens, i);
            if (joined != null) { edits.add(new TextEdit(tokens.get(i).start, tokens.get(i).end, joined)); i++; continue; }
            List<CountEntry> count = new ArrayList<>();
            while (i + count.size() < tokens.size()) {
                CountEntry num = countNumber(tokens.get(i + count.size()).word);
                if (num == null || num.value != count.size() + 1) break;
                count.add(num);
                if (!num.trailing.isEmpty() && !",".equals(num.trailing)) break;
            }
            String prev = i > 0 ? bareToken(tokens.get(i - 1).word) : "";
            boolean followsNum = countNumber(prev) != null || "zero".equals(prev) || isAllAsciiDigits(prev);
            if (count.size() < 3 || followsNum) { i++; continue; }
            int last = i + count.size() - 1;
            StringBuilder sb = new StringBuilder();
            for (int n = 0; n < count.size(); n++) {
                if (n > 0) sb.append(' ');
                sb.append(count.get(n).value).append(n == count.size() - 1 ? count.get(n).trailing : ",");
            }
            edits.add(new TextEdit(tokens.get(i).start, tokens.get(last).end, sb.toString()));
            i = last + 1;
        }
        return spliceEdits(text, edits);
    }

    static String replaceWithBuffer(String text, Pattern p, Function<Matcher, String> fn) {
        Matcher m = p.matcher(text); StringBuffer sb = new StringBuffer();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(fn.apply(m)));
        m.appendTail(sb); return sb.toString();
    }

    private static String applyEnglishSelfCorrections(String text) {
        return replaceWithBuffer(text, EN_SELF_CORRECTION, m -> {
            String w = m.group(1), lo = w == null ? "" : w.replace('\u2019', '\'').toLowerCase(Locale.ROOT);
            return (NEGATION_PROTECT.contains(lo) || lo.endsWith("n't")) ? m.group(0) : "";
        });
    }

    private static String deduplicateMultiWord(String text, Set<String> prot) {
        return replaceWithBuffer(text, EN_MULTI_STUTTER, m -> {
            String ph = m.group(1); String[] ps = ph == null ? new String[0] : WHITESPACE_SPLIT.split(ph.trim());
            boolean keep = ps.length == 0;
            for (String p : ps) { String l = p.toLowerCase(Locale.ROOT); if (prot.contains(l) || INTENTIONAL_EN_REPEATS.contains(l)) { keep = true; break; } }
            return keep ? m.group(0) : ph;
        });
    }

    private static String deduplicatePattern(String text, Pattern pat, Set<String> prot) {
        return replaceWithBuffer(text, pat, m -> {
            String w = m.group(1), lo = w == null ? "" : w.toLowerCase(Locale.ROOT);
            return (!lo.isEmpty() && (prot.contains(lo) || INTENTIONAL_EN_REPEATS.contains(lo))) ? m.group(0) : (w == null ? "" : w);
        });
    }

    private static String stripProtectedAware(String text, Pattern p, Set<String> prot) {
        return replaceWithBuffer(text, p, m -> {
            String core = m.groupCount() >= 1 ? m.group(1) : m.group(0), key = core == null ? "" : core.trim().toLowerCase(Locale.ROOT);
            return (!key.isEmpty() && prot.contains(key)) ? m.group(0) : "";
        });
    }

    private static Set<String> lowerSet(Set<String> src) {
        if (src == null || src.isEmpty()) return Collections.emptySet();
        Set<String> out = new HashSet<>(src.size());
        for (String w : src) if (w != null && !w.trim().isEmpty()) out.add(w.trim().toLowerCase(Locale.ROOT));
        return out;
    }

    private static String normalizeLangPrefix(String code) {
        if (code == null || code.isEmpty()) return "en";
        String clean = code.trim(); int dash = clean.indexOf('-'), under = clean.indexOf('_');
        int sep = dash > 0 && under > 0 ? Math.min(dash, under) : Math.max(dash, under);
        String base = (sep > 0 ? clean.substring(0, sep) : clean).trim().toLowerCase(Locale.ROOT);
        return base.isEmpty() ? "en" : base;
    }
    private static boolean isEnglishLang(String lang) { return lang == null || lang.trim().isEmpty() || "en".equals(normalizeLangPrefix(lang)); }

    private static final class SpanToken { final String word; final int start, end; SpanToken(String w, int s, int e) { word = w; start = s; end = e; } }
    private static final class TextEdit { final int start, end; final String value; TextEdit(int s, int e, String v) { start = s; end = e; value = v; } }
    private static final class DomainMatch { final List<String> labels; final int endIndex; final String trailing; DomainMatch(List<String> l, int e, String t) { labels = l; endIndex = e; trailing = t; } }
    private static final class CountEntry { final int value; final String trailing; CountEntry(int v, String t) { value = v; trailing = t; } }

    private static List<SpanToken> tokenizeSpans(String text) {
        List<SpanToken> list = new ArrayList<>();
        for (Matcher m = NON_SPACE.matcher(text); m.find(); ) list.add(new SpanToken(m.group(), m.start(), m.end()));
        return list;
    }
    private static String coreWord(String w) { int e = w.length(); while (e > 0 && CLOSE_MARKS.indexOf(w.charAt(e - 1)) >= 0) e--; return w.substring(0, e); }
    private static String takeTrailingMarks(String w) { return w.substring(coreWord(w).length()); }
    private static String bareToken(String w) {
        int s = 0, e = w.length(); String open = "¿¡\"\u201C\u00AB(\u201E";
        while (s < w.length() && open.indexOf(w.charAt(s)) >= 0) s++;
        while (e > s && CLOSE_MARKS.indexOf(w.charAt(e - 1)) >= 0) e--;
        return w.substring(s, e).toLowerCase(Locale.ROOT);
    }
    private static boolean endsSentenceToken(String w) {
        int e = w.length(); while (e > 0 && "\"\u201D\u00BB)".indexOf(w.charAt(e - 1)) >= 0) e--;
        if (e == 0) return false; char c = w.charAt(e - 1); return c == '.' || c == '!' || c == '?' || c == '\u2026';
    }
    private static String spliceEdits(String text, List<TextEdit> edits) {
        if (edits.isEmpty()) return text;
        StringBuilder out = new StringBuilder(text.length()); int cur = 0;
        for (TextEdit ed : edits) if (ed.start >= cur && ed.end >= ed.start && ed.end <= text.length()) { out.append(text, cur, ed.start).append(ed.value); cur = ed.end; }
        return out.append(text, cur, text.length()).toString();
    }

    private static List<SpanToken> gluedDomains(List<SpanToken> tokens) {
        List<SpanToken> out = new ArrayList<>(tokens.size());
        for (int i = 0; i < tokens.size(); i++) {
            SpanToken t = tokens.get(i); String lo = t.word.toLowerCase(Locale.ROOT), bef = i > 0 ? tokens.get(i - 1).word.toLowerCase(Locale.ROOT) : null;
            if ("at".equals(bef) && lo.startsWith("therate") && isDomain(t.word.substring(7))) {
                out.add(new SpanToken(t.word.substring(0, 3), t.start, t.start + 3));
                out.add(new SpanToken(t.word.substring(3, 7), t.start + 3, t.start + 7));
                out.add(new SpanToken(t.word.substring(7), t.start + 7, t.end));
                continue;
            }
            String pfx = ("the".equals(bef) && i >= 2 && "at".equals(tokens.get(i - 2).word.toLowerCase(Locale.ROOT)) && lo.startsWith("rate"))
                    ? "rate" : (("at".equals(bef) && lo.startsWith("sign")) ? "sign" : null);
            if (pfx != null && isDomain(t.word.substring(pfx.length()))) {
                int sp = pfx.length(); out.add(new SpanToken(t.word.substring(0, sp), t.start, t.start + sp)); out.add(new SpanToken(t.word.substring(sp), t.start + sp, t.end));
            } else out.add(t);
        }
        return out;
    }

    private static boolean isDomain(String w) {
        String[] ls = DOT_SPLIT.split(coreWord(w), -1);
        if (ls.length < 2 || !hasValidTld(ls[ls.length - 1])) return false;
        for (String l : ls) if (!isLabel(l)) return false;
        return true;
    }
    private static boolean hasValidTld(String top) {
        if (top.length() < 2) return false; for (int i = 0; i < top.length(); i++) if (!Character.isLetter(top.charAt(i))) return false; return true;
    }
    private static int[] symbolMarker(List<SpanToken> ts, int i) {
        if ("at-sign".equals(bareToken(ts.get(i).word))) return new int[] {i, 0};
        if (!"at".equals(ts.get(i).word.toLowerCase(Locale.ROOT))) return null;
        if (i + 1 < ts.size() && "sign".equals(bareToken(ts.get(i + 1).word))) return new int[] {i + 1, 0};
        if (i + 2 < ts.size() && "the".equals(ts.get(i + 1).word.toLowerCase(Locale.ROOT)) && "rate".equals(bareToken(ts.get(i + 2).word))) return new int[] {i + 2, 1};
        return null;
    }
    private static DomainMatch addressDomain(List<SpanToken> ts, int from) {
        List<String> ls = new ArrayList<>(); int pos = from; String trailing = "";
        while (pos < ts.size()) {
            String w = ts.get(pos).word, core = coreWord(w); if (core.isEmpty()) return null;
            for (String p : DOT_SPLIT.split(core, -1)) { if (!isLabel(p)) return null; ls.add(p); }
            trailing = w.substring(core.length());
            SpanToken fol = pos + 2 < ts.size() ? ts.get(pos + 2) : null;
            if (!trailing.isEmpty() || pos + 1 >= ts.size() || !"dot".equals(ts.get(pos + 1).word.toLowerCase(Locale.ROOT)) || fol == null) break;
            if (!isLabel(DOT_SPLIT.split(coreWord(fol.word), -1)[0])) break;
            pos += 2;
        }
        return (ls.size() >= 2 && hasValidTld(ls.get(ls.size() - 1))) ? new DomainMatch(ls, pos, trailing) : null;
    }
    private static boolean isLabel(String s) {
        if (s.isEmpty() || s.length() > 63 || s.charAt(0) == '-' || s.charAt(s.length() - 1) == '-') return false;
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c >= 128 || (!Character.isLetterOrDigit(c) && c != '-')) return false; }
        return true;
    }
    private static String localPart(String w) {
        if (w.isEmpty() || !Character.isLetterOrDigit(w.charAt(0)) || !Character.isLetterOrDigit(w.charAt(w.length() - 1))) return null;
        for (int i = 0; i < w.length(); i++) { char c = w.charAt(i); if (c >= 128 || (!Character.isLetterOrDigit(c) && "._-+".indexOf(c) < 0)) return null; }
        return w;
    }
    private static CountEntry countNumber(String w) {
        String c = coreWord(w), tr = w.substring(c.length()); Integer m = COUNT_WORDS.get(c.toLowerCase(Locale.ROOT));
        if (m != null) return new CountEntry(m, tr);
        return (c.isEmpty() || c.length() > 2 || c.charAt(0) == '0' || !isAllAsciiDigits(c)) ? null : new CountEntry(Integer.parseInt(c), tr);
    }
    private static String joinedCount(List<SpanToken> ts, int i) {
        if (i <= 0) return null; SpanToken bef = ts.get(i - 1); String bb = bareToken(bef.word);
        if ((!"test".equals(bb) && !"testing".equals(bb)) || endsSentenceToken(bef.word)) return null;
        String w = ts.get(i).word, c = coreWord(w), tr = w.substring(c.length());
        if (c.length() < 3 || !"123456789".startsWith(c) || (tr.isEmpty() && i != ts.size() - 1)) return null;
        StringBuilder sb = new StringBuilder(); for (int k = 0; k < c.length(); k++) { if (k > 0) sb.append(", "); sb.append(c.charAt(k)); }
        return sb.append(tr).toString();
    }
    private static boolean isAllAsciiDigits(String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) < '0' || s.charAt(i) > '9') return false; return !s.isEmpty(); }
    private static Map<String, Integer> buildCountWords() {
        String[] ws = "one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen twenty".split(" ");
        Map<String, Integer> m = new HashMap<>(ws.length); for (int i = 0; i < ws.length; i++) m.put(ws[i], i + 1);
        return Collections.unmodifiableMap(m);
    }
}

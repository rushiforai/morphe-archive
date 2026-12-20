/*
 * Deterministic spoken number normalization (Anomaly Hex SpokenNumbers.kt MIT parity + Bangla ITN).
 *
 * Copyright (c) 2026 Christopher Langton (Anomaly Hex, MIT License)
 * Adapted & extended with Bengali ITN/percentages for Rambler Bangla (GNU GPL v3.0).
 * See LICENSE, ATTRIBUTION.md, and THIRD-PARTY-NOTICES.md.
 */
package dev.abotmaker.ramblerenhancements;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaITN;
import java.text.BreakIterator;
import java.util.*;
import java.util.regex.*;

/** Port of Anomaly Hex {@code SpokenNumbers.kt} combined with Bengali spoken percentages & ITN. */
public final class HexSpokenNumbers {
    private static final Set<String> SENTENCE_ENDS = Set.of(".", "!", "?", "\u2026", ":"),
            MONTHS = wordSet("january february march april may june july august september october november december"),
            UNITS = wordSet("k km kg mph kph gb mb tb kb lb lbs oz ml mg cm mm ft mile foot inch kilo kilogram gram pound ounce degree liter litre gallon meter metre kilometer kilometre"),
            ONE_UNITS = wordSet("km kg mph gb mb tb kb lb oz mile inch kilo kilogram gram pound ounce degree liter litre gallon meter metre kilometer kilometre"),
            IRREGULAR_PLURALS = wordSet("people children men women feet teeth mice geese cattle"),
            BRIDGES = wordSet("more other extra new old big small little different separate additional whole full main quick short long free good great bad major minor key young large huge tiny"),
            NOT_PLURAL = wordSet("this his hers its yes less unless perhaps always towards besides whereas across plus minus thus was has does goes gets says seems means makes equals times ours yours theirs sometimes lets afterwards nowadays looks sounds needs wants takes comes works feels stays becomes remains keeps tells gives knows thinks"),
            FRACTIONS = wordSet("half halves third thirds quarter quarters fourths fifths sixths sevenths eighths ninths tenths"),
            DECADES = wordSet("twenties thirties forties fifties sixties seventies eighties nineties hundreds thousands millions billions dozen dozens"),
            POINT_GUARD_WORDS = wordSet("at some that this any the one a"), ARITHMETIC_OPS = wordSet("minus plus times over equals"),
            ARITHMETIC_RESULT_VERBS = wordSet("is equals makes"), POSSESSIVES = wordSet("my your his her our their"),
            RANGE_LINKS = wordSet("to through or past");

    private static final Map<String, Long> DIGIT_WORDS = seqMap("zero one two three four five six seven eight nine", 0L, 1L),
            TEEN_WORDS = seqMap("ten eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen", 10L, 1L),
            TENS_WORDS = seqMap("twenty thirty forty fifty sixty seventy eighty ninety", 20L, 10L),
            BIG_WORDS = Map.of("thousand", 1_000L, "million", 1_000_000L, "billion", 1_000_000_000L, "trillion", 1_000_000_000_000L),
            ORDINALS = buildOrdinals();

    private static final Pattern DIGIT_PERCENT_PATTERN = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}])(\\d+|[\\u09E6-\\u09EF]+)\\s*(?:percent|শতাংশ)(?![\\p{L}\\p{N}\\u0980-\\u09FF])"),
            BN_WORD_PERCENT_PATTERN = Pattern.compile("(?u)(?<![\\u0980-\\u09FF])([\\u0980-\\u09FF]+)\\s+(শতাংশ|পার্সেন্ট|পারসেন্ট)(?![\\u0980-\\u09FF])");
    private static final Map<String, Integer> BN_PERCENT_WORDS = buildBnPercentWords();

    private HexSpokenNumbers() {}

    public static String digits(String text) { return digits(text, Collections.emptyList(), false); }
    public static String digits(String text, List<String> protectedTerms) { return digits(text, protectedTerms, false); }

    public static String digits(String text, List<String> protectedTerms, boolean bengaliDigits) {
        if (text == null || text.isEmpty()) return text == null ? "" : text;
        String out = applyDigitPercentNormalization(digitsEnglish(text, protectedTerms, bengaliDigits), bengaliDigits);
        return containsBengali(out) ? GboardRamblerBanglaITN.normalize(applyBengaliWordPercentages(out, bengaliDigits), bengaliDigits) : out;
    }

    private static String digitsEnglish(String text, List<String> protectedTerms, boolean bengaliDigits) {
        List<Token> tokens = protect(tokenize(text), protectedTerms);
        boolean any = false; for (Token t : tokens) if (isNumberish(t) || isOrdinal(t.word)) { any = true; break; }
        if (!any) return text;
        List<Change> edits = new ArrayList<>();
        for (int i = 0; i < tokens.size(); ) {
            Outcome o = match(tokens, i);
            if (o.kind == Outcome.Kind.EDIT) { edits.add(new Change(tokens.get(o.first).start, tokens.get(o.last).end, bengaliDigits ? toBengaliDigits(o.text) : o.text)); i = o.last + 1; }
            else i = o.kind == Outcome.Kind.SKIP ? Math.max(o.last, i) + 1 : i + 1;
        }
        if (edits.isEmpty()) return text;
        StringBuilder sb = new StringBuilder(text.length()); int cursor = 0;
        for (Change e : edits) { sb.append(text, cursor, e.start).append(e.text); cursor = e.end; }
        return sb.append(text, cursor, text.length()).toString();
    }

    private interface MatchReplacement { String replace(Matcher m); }
    private static String rewriteMatches(String text, Pattern pat, MatchReplacement fn) {
        Matcher m = pat.matcher(text); StringBuilder sb = null; int last = 0;
        while (m.find()) { String r = fn.replace(m); if (r == null) continue; if (sb == null) sb = new StringBuilder(text.length()); sb.append(text, last, m.start()).append(r); last = m.end(); }
        return sb == null ? text : sb.append(text, last, text.length()).toString();
    }

    private static String applyDigitPercentNormalization(String text, boolean bn) {
        if (!text.contains("শতাংশ") && !text.toLowerCase(Locale.ROOT).contains("percent")) return text;
        return rewriteMatches(text, DIGIT_PERCENT_PATTERN, m -> (!bn && !m.group(0).contains("শতাংশ")) ? null : ((bn ? toBengaliDigits(m.group(1)) : toAsciiDigits(m.group(1))) + "%"));
    }

    private static String applyBengaliWordPercentages(String text, boolean bn) {
        if (!text.contains("শতাংশ") && !text.contains("পার্সেন্ট") && !text.contains("পারসেন্ট")) return text;
        return rewriteMatches(text, BN_WORD_PERCENT_PATTERN, m -> {
            Integer v = BN_PERCENT_WORDS.get(m.group(1));
            if (v == null || (v < 2 && "শতাংশ".equals(m.group(2)))) return null; // Guard "এক শতাংশ" land unit
            String num = Integer.toString(v); return (bn ? toBengaliDigits(num) : num) + "%";
        });
    }

    private static final class Change { final int start, end; final String text; Change(int s, int e, String t) { start = s; end = e; text = t; } }
    private static final class Token {
        final int start, end; final String lead, core, trail, word; final boolean hasDigit, startsSentence, letters; boolean protectedTerm;
        Token(int s, int e, String l, String c, String tr, boolean d, boolean ss, boolean let) {
            start = s; end = e; lead = l; core = c; trail = tr; word = c.toLowerCase(Locale.ROOT); hasDigit = d; startsSentence = ss; letters = let;
        }
        boolean isOpen() { return trail.isEmpty(); }
        boolean isCapital() { return !core.isEmpty() && Character.isUpperCase(core.codePointAt(0)); }
    }

    private static int[] characters(String text) {
        BreakIterator b = BreakIterator.getCharacterInstance(Locale.ROOT); b.setText(text);
        List<Integer> s = new ArrayList<>(text.length() + 1); for (int at = b.first(); at != BreakIterator.DONE; at = b.next()) s.add(at);
        int[] arr = new int[s.size()]; for (int i = 0; i < arr.length; i++) arr[i] = s.get(i); return arr;
    }

    private static List<Token> tokenize(String text) {
        int[] at = characters(text); List<Token> tokens = new ArrayList<>();
        for (int prevEnd = 0, c = 0; c < at.length - 1; ) {
            if (isSpace(text.codePointAt(at[c]))) { c++; continue; }
            int end = c; while (end < at.length - 1 && !isSpace(text.codePointAt(at[end]))) end++;
            int cs = c, ce = end; while (cs < end && !isWordChar(text.codePointAt(at[cs]))) cs++; while (ce > cs && !isWordChar(text.codePointAt(at[ce - 1]))) ce--;
            Token prev = tokens.isEmpty() ? null : tokens.get(tokens.size() - 1);
            boolean nl = false, hasDig = false, allLet = true;
            for (int k = prevEnd; k < c; k++) if (isLineBreak(text.codePointAt(at[k]))) { nl = true; break; }
            for (int k = c; k < end; k++) if (isNumeral(text.codePointAt(at[k]))) { hasDig = true; break; }
            for (int k = cs; k < ce; k++) if (!Character.isAlphabetic(text.codePointAt(at[k]))) { allLet = false; break; }
            boolean ss = prev == null || nl || (!prev.trail.isEmpty() && prevEnd > 0 && SENTENCE_ENDS.contains(text.substring(at[prevEnd - 1], at[prevEnd])));
            tokens.add(new Token(at[c], at[end], text.substring(at[c], at[cs]), text.substring(at[cs], at[ce]), text.substring(at[ce], at[end]), hasDig, ss, allLet));
            prevEnd = c = end;
        }
        return tokens;
    }

    private static boolean isSpace(int c) {
        return (c >= 0x09 && c <= 0x0D) || c == 0x20 || c == 0x85 || c == 0xA0 || c == 0x1680 || (c >= 0x2000 && c <= 0x200A) || c == 0x2028 || c == 0x2029 || c == 0x202F || c == 0x205F || c == 0x3000;
    }
    private static boolean isLineBreak(int c) { return (c >= 0x0A && c <= 0x0D) || c == 0x85 || c == 0x2028 || c == 0x2029; }
    private static boolean isNumeral(int c) { int t = Character.getType(c); return t == Character.DECIMAL_DIGIT_NUMBER || t == Character.LETTER_NUMBER || t == Character.OTHER_NUMBER; }
    private static boolean isWordChar(int c) { return Character.isAlphabetic(c) || isNumeral(c); }

    private static List<String> splitSubWords(String text) {
        String low = text.toLowerCase(Locale.ROOT); int[] at = characters(low); List<String> words = new ArrayList<>(); int start = -1;
        for (int c = 0; c < at.length - 1; c++) {
            boolean inW = isWordChar(low.codePointAt(at[c])); if (inW && start < 0) start = c; if (!inW && start >= 0) { words.add(low.substring(at[start], at[c])); start = -1; }
        }
        if (start >= 0) words.add(low.substring(at[start])); return words;
    }

    private static List<Token> protect(List<Token> tokens, List<String> terms) {
        if (terms == null || terms.isEmpty() || tokens.isEmpty()) return tokens;
        List<String> flatW = new ArrayList<>(); List<Integer> flatI = new ArrayList<>();
        for (int i = 0; i < tokens.size(); i++) for (String w : splitSubWords(tokens.get(i).core)) { flatW.add(w); flatI.add(i); }
        for (String term : terms) {
            if (term == null || term.isEmpty()) continue; List<String> want = splitSubWords(term); if (want.isEmpty() || want.size() > flatW.size()) continue;
            boolean rel = false; for (String w : want) if (kind(w) != null || ORDINALS.containsKey(w) || "oh".equals(w)) { rel = true; break; }
            if (!rel) continue;
            for (int s = 0; s <= flatW.size() - want.size(); s++) {
                boolean eq = true; for (int o = 0; o < want.size(); o++) if (!flatW.get(s + o).equals(want.get(o))) { eq = false; break; }
                if (eq) for (int o = 0; o < want.size(); o++) tokens.get(flatI.get(s + o)).protectedTerm = true;
            }
        }
        return tokens;
    }

    private static final class Outcome {
        enum Kind { EDIT, SKIP, NONE }
        static final Outcome NONE = new Outcome(Kind.NONE, 0, 0, null);
        final Kind kind; final int first, last; final String text;
        private Outcome(Kind k, int f, int l, String t) { kind = k; first = f; last = l; text = t; }
        static Outcome edit(int f, int l, String t) { return new Outcome(Kind.EDIT, f, l, t); }
        static Outcome skip(int l) { return new Outcome(Kind.SKIP, 0, l, null); }
    }
    private static final class NumKind { enum Type { DIGIT, TEEN, TENS, TENS_UNIT, HUNDRED, BIG } final Type type; final long value; NumKind(Type t, long v) { type = t; value = v; } }
    private static final class Written { final String text; final int end; final boolean ambiguous; Written(String t, int e) { this(t, e, false); } Written(String t, int e, boolean a) { text = t; end = e; ambiguous = a; } }
    private static final class Cardinal {
        final long value; final int end, words; final boolean isYear, hasScale; long bigScaleValue; String bigScaleWord; int bigScales; boolean ambiguous; Long single;
        Cardinal(long v, int e, int w, boolean y, boolean hs) { value = v; end = e; words = w; isYear = y; hasScale = hs; }
    }
    private enum Last { NONE, UNITS, TEEN, TENS, HUNDRED, BIG, AND }

    private static List<String> hyphenParts(String w) { List<String> p = new ArrayList<>(2); for (String s : w.split("-", -1)) if (!s.isEmpty()) p.add(s); return p; }
    private static NumKind kind(String w) {
        Long v;
        if ((v = DIGIT_WORDS.get(w)) != null) return new NumKind(NumKind.Type.DIGIT, v);
        if ((v = TEEN_WORDS.get(w)) != null) return new NumKind(NumKind.Type.TEEN, v);
        if ((v = TENS_WORDS.get(w)) != null) return new NumKind(NumKind.Type.TENS, v);
        if ("hundred".equals(w)) return new NumKind(NumKind.Type.HUNDRED, 100L);
        if ((v = BIG_WORDS.get(w)) != null) return new NumKind(NumKind.Type.BIG, v);
        List<String> p = hyphenParts(w);
        if (p.size() == 2) { Long t = TENS_WORDS.get(p.get(0)), u = DIGIT_WORDS.get(p.get(1)); if (t != null && u != null && u > 0) return new NumKind(NumKind.Type.TENS_UNIT, t + u); }
        return null;
    }

    private static boolean isNumberish(Token t) { return !t.hasDigit && !t.protectedTerm && kind(t.word) != null; }
    private static boolean isOrdinal(String w) { if (ORDINALS.containsKey(w)) return true; List<String> p = hyphenParts(w); return p.size() == 2 && TENS_WORDS.containsKey(p.get(0)) && ORDINALS.containsKey(p.get(1)); }
    private static Long spokenDigit(Token t) { return (t.hasDigit || t.protectedTerm) ? null : ("oh".equals(t.word) ? Long.valueOf(0L) : DIGIT_WORDS.get(t.word)); }

    private static Outcome match(List<Token> t, int i) {
        Token tok = t.get(i); if (tok.hasDigit || tok.protectedTerm) return Outcome.NONE;
        if (MONTHS.contains(tok.word) && tok.isOpen() && ((!"may".equals(tok.word) && !"march".equals(tok.word)) || tok.isCapital())) {
            Written d = ordinal(t, i + 1); if (d != null) return Outcome.edit(i + 1, d.end, t.get(i + 1).lead + d.text + t.get(d.end).trail);
        }
        if ("the".equals(tok.word) && tok.isOpen()) {
            Written d = ordinal(t, i + 1);
            if (d != null && t.get(d.end).isOpen() && d.end + 2 < t.size() && "of".equals(t.get(d.end + 1).word)
                    && t.get(d.end + 1).isOpen() && MONTHS.contains(t.get(d.end + 2).word)) return Outcome.edit(i + 1, d.end, t.get(i + 1).lead + d.text);
        }
        if (("minus".equals(tok.word) || "negative".equals(tok.word)) && tok.isOpen() && !followsNumber(t, i)) {
            Outcome after = number(t, i + 1, true);
            return (after.kind == Outcome.Kind.EDIT && after.first == i + 1) ? Outcome.edit(i, after.last, tok.lead + "-" + after.text) : Outcome.NONE;
        }
        Outcome run = digitRun(t, i); return run != null ? run : number(t, i, false);
    }

    private static boolean leadsScale(List<Token> t, int i) {
        return "a".equals(t.get(i).word) && t.get(i).isOpen() && i + 2 < t.size() && t.get(i + 1).isOpen()
                && !t.get(i + 1).protectedTerm && !t.get(i + 1).hasDigit && ("hundred".equals(t.get(i + 1).word) || "thousand".equals(t.get(i + 1).word));
    }
    private static boolean isName(List<Token> t, int i, int end) {
        if (!t.get(i).isCapital() || end + 1 >= t.size() || !t.get(end + 1).isCapital()) return false;
        if (t.get(i).startsSentence) {
            boolean cap = false; for (int k = i + 1; k <= end; k++) if (t.get(k).isCapital() && !t.get(k).core.equals(t.get(k).core.toUpperCase(Locale.ROOT))) { cap = true; break; }
            if (!cap) return false;
        }
        String nx = t.get(end + 1).word; return !"i".equals(nx) && !nx.startsWith("i'") && !nx.startsWith("i\u2019");
    }
    private static boolean followsNumber(List<Token> t, int i) { return i > 0 && t.get(i - 1).isOpen() && (t.get(i - 1).hasDigit || isNumberish(t.get(i - 1))); }

    private static Written ordinal(List<Token> t, int j) {
        if (j >= t.size() || t.get(j).hasDigit || t.get(j).protectedTerm) return null;
        String w = t.get(j).word; Long v = ORDINALS.get(w); int end = j;
        if (v == null) {
            Long tens = TENS_WORDS.get(w), unit = (j + 1 < t.size()) ? ORDINALS.get(t.get(j + 1).word) : null;
            if (tens != null && t.get(j).isOpen() && j + 1 < t.size() && !t.get(j + 1).hasDigit && !t.get(j + 1).protectedTerm && unit != null && unit < 10) { v = tens + unit; end = j + 1; }
            else { List<String> p = hyphenParts(w); if (p.size() == 2) { Long tp = TENS_WORDS.get(p.get(0)), up = ORDINALS.get(p.get(1)); if (tp != null && up != null && up < 10) v = tp + up; } }
        }
        if (v == null || v < 1L || v > 31L) return null; long m100 = v % 100L;
        String sfx = (m100 >= 11L && m100 <= 13L) ? "th" : switch ((int) (v % 10L)) { case 1 -> "st"; case 2 -> "nd"; case 3 -> "rd"; default -> "th"; };
        return new Written(v + sfx, end);
    }

    private static Outcome digitRun(List<Token> t, int i) {
        boolean leadOh = "oh".equals(t.get(i).word);
        if (leadOh && (t.get(i).startsSentence || !"oh".equals(t.get(i).core) || !t.get(i).isOpen())) return null;
        if (!leadOh && i > 0 && "oh".equals(t.get(i - 1).word) && t.get(i - 1).isOpen()) return Outcome.skip(clusterEnd(t, i));
        Long first = spokenDigit(t.get(i)); if (first == null || followsNumber(t, i)) return null;
        List<Long> digs = new ArrayList<>(); digs.add(first); List<Integer> grp = new ArrayList<>(); int g = 1, end = i;
        while (end + 1 < t.size()) {
            Long nx = spokenDigit(t.get(end + 1)); if (nx == null || (!t.get(end).isOpen() && !",".equals(t.get(end).trail))) break;
            if (!t.get(end).isOpen()) { grp.add(g); g = 0; } digs.add(nx); g++; end++;
        }
        grp.add(g); if (digs.size() < 3 || (leadOh && grp.size() > 1)) return null;
        if (t.get(end).isOpen() && end + 1 < t.size()) {
            if (isMeridiem(t.get(end + 1))) return null;
            if (isNumberish(t.get(end + 1)) || t.get(end + 1).hasDigit) return Outcome.skip(end);
        }
        StringBuilder joined = new StringBuilder(digs.size()); for (Long d : digs) joined.append(d);
        if (digs.size() == 10 && (grp.equals(List.of(10)) || grp.equals(List.of(3, 3, 4)))) {
            String s = joined.toString(); return Outcome.edit(i, end, t.get(i).lead + s.substring(0, 3) + "-" + s.substring(3, 6) + "-" + s.substring(6) + t.get(end).trail);
        }
        return grp.size() != 1 ? null : Outcome.edit(i, end, t.get(i).lead + joined + t.get(end).trail);
    }

    private static Cardinal year(List<Token> t, int i) {
        if (!t.get(i).isOpen() || i + 1 >= t.size() || t.get(i + 1).hasDigit) return null;
        long cent = "nineteen".equals(t.get(i).word) ? 19L : ("twenty".equals(t.get(i).word) ? 20L : -1L); if (cent < 0L) return null;
        int j = i + 1, end = j; Long rest = null; NumKind k = kind(t.get(j).word);
        if (k != null && (k.type == NumKind.Type.TEEN || k.type == NumKind.Type.TENS_UNIT)) rest = k.value;
        else if (k != null && k.type == NumKind.Type.TENS) { Long u = nonzeroDigitAfter(t, j); rest = u != null ? k.value + u : k.value; if (u != null) end = j + 1; }
        else if ("oh".equals(t.get(j).word)) { rest = nonzeroDigitAfter(t, j); if (rest != null) end = j + 1; }
        return rest == null ? null : new Cardinal(cent * 100L + rest, end, end - i + 1, true, false);
    }

    private static Long nonzeroDigitAfter(List<Token> t, int aft) {
        if (!t.get(aft).isOpen() || aft + 1 >= t.size() || t.get(aft + 1).hasDigit) return null;
        NumKind k = kind(t.get(aft + 1).word); return (k != null && k.type == NumKind.Type.DIGIT && k.value > 0L) ? k.value : null;
    }

    private static Cardinal cardinal(List<Token> t, int i) {
        if (i >= t.size() || !(isNumberish(t.get(i)) || leadsScale(t, i))) return null;
        Cardinal p = year(t, i);
        if (p == null) {
            boolean fromA = leadsScale(t, i), hasScale = false, amb = false, zero = false;
            long total = 0L, cur = fromA ? 1L : 0L, lastBigV = 0L; Last last = fromA ? Last.UNITS : Last.NONE;
            int words = fromA ? 1 : 0, end = i, j = fromA ? i + 1 : i, bigSc = 0; String lastBigW = null;
            while (j < t.size()) {
                Token tok = t.get(j); if (tok.hasDigit) break;
                if ("and".equals(tok.word) && (last == Last.HUNDRED || last == Last.BIG) && tok.isOpen()
                        && j + 1 < t.size() && isNumberish(t.get(j + 1)) && additive(kind(t.get(j + 1).word))) { last = Last.AND; j++; continue; }
                NumKind fk = kind(tok.word); if (fk == null) break;
                boolean canAdd = last == Last.NONE || last == Last.HUNDRED || last == Last.BIG || last == Last.AND;
                if (fk.type == NumKind.Type.DIGIT) {
                    if (fk.value == 0L) { if (words != 0) { amb = true; break; } zero = true; }
                    else { if (!canAdd && last != Last.TENS) { amb = true; break; } cur += fk.value; } last = Last.UNITS;
                } else if (fk.type == NumKind.Type.TEEN || fk.type == NumKind.Type.TENS || fk.type == NumKind.Type.TENS_UNIT) {
                    if (!canAdd) { amb = true; break; } cur += fk.value;
                    last = fk.type == NumKind.Type.TENS ? Last.TENS : (fk.type == NumKind.Type.TEEN ? Last.TEEN : Last.UNITS);
                } else if (fk.type == NumKind.Type.HUNDRED) {
                    if ((last != Last.UNITS && last != Last.TEEN && last != Last.TENS) || cur < 1L || cur > 99L) { amb = words > 0; break; }
                    cur *= 100L; last = Last.HUNDRED; hasScale = true;
                } else if (fk.type == NumKind.Type.BIG) {
                    if ((last != Last.UNITS && last != Last.TEEN && last != Last.TENS && last != Last.HUNDRED) || cur <= 0L || (lastBigW != null && fk.value >= lastBigV)) { amb = words > 0; break; }
                    total += cur * fk.value; cur = 0L; last = Last.BIG; hasScale = true; lastBigV = fk.value; lastBigW = tok.word; bigSc++;
                }
                words++; end = j++; if (zero || !tok.isOpen()) break;
            }
            if (words == 0 || (fromA && end <= i + 1)) return null;
            p = new Cardinal(total + cur, end, words, false, hasScale);
            if (last == Last.BIG && lastBigW != null) { p.bigScaleValue = lastBigV; p.bigScaleWord = lastBigW; }
            p.bigScales = bigSc; p.ambiguous = amb;
            NumKind firstK = kind(t.get(i).word); if (words == 1 && firstK != null && firstK.type == NumKind.Type.DIGIT) p.single = firstK.value;
        }
        if ((t.get(p.end).isOpen() && p.end + 1 < t.size() && isNumberish(t.get(p.end + 1))) || (followsNumber(t, i) && !t.get(i - 1).hasDigit)
                || (i >= 2 && t.get(i - 1).isOpen() && t.get(i - 2).isOpen() && !t.get(i - 2).hasDigit && !t.get(i - 2).protectedTerm
                && (("and".equals(t.get(i - 1).word) && ("hundred".equals(t.get(i - 2).word) || BIG_WORDS.containsKey(t.get(i - 2).word)))
                || ("point".equals(t.get(i - 1).word) && kind(t.get(i - 2).word) != null)))) p.ambiguous = true;
        return p;
    }

    private static boolean additive(NumKind k) { return k != null && ((k.type == NumKind.Type.DIGIT && k.value > 0L) || k.type == NumKind.Type.TEEN || k.type == NumKind.Type.TENS || k.type == NumKind.Type.TENS_UNIT); }
    private static int clusterEnd(List<Token> t, int i) { int j = i; while (j + 1 < t.size() && t.get(j).isOpen() && (isNumberish(t.get(j + 1)) || "point".equals(t.get(j + 1).word))) j++; return j; }

    private static String written(Cardinal n) {
        if (n.isYear) return Long.toString(n.value);
        if (n.bigScaleWord != null && n.bigScales == 1 && n.bigScaleValue >= 1_000_000L && n.value % n.bigScaleValue == 0L) return (n.value / n.bigScaleValue) + " " + n.bigScaleWord;
        String plain = Long.toString(n.value); if (n.value < 10_000L) return plain;
        StringBuilder out = new StringBuilder(plain.length() + plain.length() / 3);
        for (int idx = 0, len = plain.length(); idx < len; idx++) { if (idx > 0 && (len - idx) % 3 == 0) out.append(','); out.append(plain.charAt(idx)); }
        return out.toString();
    }

    private static Written decimal(List<Token> t, Cardinal n, int i) {
        if (n.isYear || n.bigScaleWord != null || !t.get(n.end).isOpen() || n.end + 2 >= t.size()
                || !"point".equals(t.get(n.end + 1).word) || !t.get(n.end + 1).isOpen() || t.get(n.end + 1).hasDigit) return null;
        if (n.value == 1L && n.words == 1 && i > 0 && POINT_GUARD_WORDS.contains(t.get(i - 1).word)) return null;
        StringBuilder text = new StringBuilder(Long.toString(n.value)); int end = n.end, pts = 0, j = n.end + 1;
        while (j + 1 < t.size() && t.get(end).isOpen() && "point".equals(t.get(j).word) && t.get(j).isOpen() && !t.get(j).hasDigit) {
            StringBuilder digs = new StringBuilder(); int k = j + 1; Written pair = twoDigits(t, k);
            if (pair != null) { digs.append(pair.text); end = pair.end; k = pair.end + 1; }
            else while (k < t.size()) { Long d = spokenDigit(t.get(k)); if (d == null) break; digs.append(d); end = k++; if (!t.get(end).isOpen()) break; }
            if (digs.length() == 0) break; text.append('.').append(digs); pts++; j = k;
        }
        if (pts == 0) return null;
        if (pts == 1 && t.get(end).isOpen() && end + 1 < t.size() && !t.get(end + 1).hasDigit) {
            Long big = BIG_WORDS.get(t.get(end + 1).word); if (big != null && big >= 1_000_000L) text.append(' ').append(t.get(++end).word);
        }
        return new Written(text.toString(), end, t.get(end).isOpen() && end + 1 < t.size() && isNumberish(t.get(end + 1)));
    }

    private static Written twoDigits(List<Token> t, int k) {
        if (k >= t.size() || t.get(k).hasDigit || t.get(k).protectedTerm) return null;
        NumKind kind = kind(t.get(k).word); if (kind == null) return null;
        if (kind.type == NumKind.Type.TEEN || kind.type == NumKind.Type.TENS_UNIT) return new Written(Long.toString(kind.value), k);
        if (kind.type == NumKind.Type.TENS) {
            NumKind u = (t.get(k).isOpen() && k + 1 < t.size() && !t.get(k + 1).hasDigit && !t.get(k + 1).protectedTerm) ? kind(t.get(k + 1).word) : null;
            return (u != null && u.type == NumKind.Type.DIGIT && u.value > 0L) ? new Written(Long.toString(kind.value + u.value), k + 1) : new Written(Long.toString(kind.value), k);
        }
        return null;
    }

    private static Outcome number(List<Token> t, int i, boolean forced) {
        if (i >= t.size() || !(isNumberish(t.get(i)) || leadsScale(t, i))) return Outcome.NONE;
        Outcome clock = clockTime(t, i); if (clock != null) return clock;
        Cardinal p = cardinal(t, i); if (p == null) return Outcome.NONE; if (p.ambiguous) return Outcome.skip(clusterEnd(t, i));
        String text = written(p); int end = p.end; boolean isDec = false; Written pt = decimal(t, p, i);
        if (pt != null) { if (pt.ambiguous) return Outcome.skip(clusterEnd(t, pt.end)); text = pt.text; end = pt.end; isDec = true; }
        String lead = t.get(i).lead; int next = end + 1; boolean open = t.get(end).isOpen() && next < t.size();
        if ((open && t.get(next).hasDigit) || (i > 0 && t.get(i - 1).isOpen() && t.get(i - 1).hasDigit) || (!forced && isName(t, i, end))) return Outcome.skip(end);
        boolean plain = !isDec && !p.isYear && !p.hasScale;
        if (open && !forced && ARITHMETIC_OPS.contains(t.get(next).word) && t.get(next).isOpen() && next + 1 < t.size() && isNumberish(t.get(next + 1))) {
            int last = clusterEnd(t, next + 1);
            if (t.get(last).isOpen() && last + 2 < t.size() && ARITHMETIC_RESULT_VERBS.contains(t.get(last + 1).word)
                    && t.get(last + 1).isOpen() && isNumberish(t.get(last + 2))) last = clusterEnd(t, last + 2);
            return Outcome.skip(last);
        }
        if (open && !forced && plain) {
            Integer sec = ratioSecond(t, end);
            if (sec != null) { Outcome aft = number(t, sec, false); if (aft.kind == Outcome.Kind.EDIT && aft.first == sec) return Outcome.edit(i, end, lead + text); }
        }
        if (!forced && plain && p.value <= 11L && i >= 2 && ("foot".equals(t.get(i - 1).word) || "feet".equals(t.get(i - 1).word))
                && t.get(i - 1).isOpen() && t.get(i - 2).isOpen() && (t.get(i - 2).hasDigit || height(t, i - 2))) return Outcome.edit(i, end, lead + text + t.get(end).trail);
        if (open) {
            String word = t.get(next).word;
            if ("percent".equals(word)) return Outcome.edit(i, next, lead + text + "%" + t.get(next).trail);
            if ("per".equals(word) && t.get(next).isOpen() && next + 1 < t.size() && "cent".equals(t.get(next + 1).word)) return Outcome.edit(i, next + 1, lead + text + "%" + t.get(next + 1).trail);
            if ("dollar".equals(word) || "dollars".equals(word)) return money(t, i, text, isDec, next);
            if (isOrdinal(word)) return Outcome.skip(next);
            if (plain && p.value >= 1L && p.value <= 12L && (isMeridiem(t.get(next)) || "o'clock".equals(word) || "o\u2019clock".equals(word))) return Outcome.edit(i, end, lead + text);
            if (!forced && plain && p.value < 100L) { Outcome r = range(t, p, i, end, lead + text); if (r != null) return r; }
            if (isCountNoun(t, next)) {
                if (forced || !plain || p.value >= 10L) return Outcome.edit(i, end, lead + text);
                Long s = p.single; boolean poss = i > 0 && POSSESSIVES.contains(t.get(i - 1).word);
                return (s != null && ((s >= 2L && !("cents".equals(word) && poss)) || (s == 1L && ONE_UNITS.contains(word)))) ? Outcome.edit(i, end, lead + text) : Outcome.skip(end);
            }
            if (FRACTIONS.contains(word) || DECADES.contains(word) || ("and".equals(word) && next + 2 < t.size() && "a".equals(t.get(next + 1).word) && FRACTIONS.contains(t.get(next + 2).word))) return Outcome.skip(end);
        }
        return (forced || !plain || p.value >= 10L) ? Outcome.edit(i, end, lead + text + t.get(end).trail) : Outcome.skip(end);
    }

    private static Integer ratioSecond(List<Token> t, int end) {
        int k = end + 1; if ("times".equals(openWord(t, k))) k++;
        if ("in".equals(openWord(t, k)) && k == end + 1) k++;
        else if ("out".equals(openWord(t, k)) && "of".equals(openWord(t, k + 1))) k += 2; else return null;
        return (k < t.size() && isNumberish(t.get(k))) ? k : null;
    }

    private static String openWord(List<Token> t, int k) { return (k < t.size() && t.get(k).isOpen()) ? t.get(k).word : null; }
    private static boolean height(List<Token> t, int k) { Cardinal f = cardinal(t, k); return f != null && !f.ambiguous && f.end == k && f.single != null && f.single >= 2L; }

    private static Outcome range(List<Token> t, Cardinal first, int i, int end, String text) {
        int link = end + 1; String w = t.get(link).word;
        if (!(RANGE_LINKS.contains(w) || ("and".equals(w) && i > 0 && "between".equals(t.get(i - 1).word))) || !t.get(link).isOpen()) return null;
        Cardinal sec = cardinal(t, link + 1); if (sec == null || sec.ambiguous) return null;
        int sEnd = sec.end; boolean sPlain = !sec.isYear && !sec.hasScale && sec.value < 100L; Written pt = decimal(t, sec, link + 1);
        if (pt != null) { sEnd = pt.end; sPlain = false; }
        if (!sPlain) {
            boolean endsScale = "hundred".equals(t.get(sEnd).word) || BIG_WORDS.containsKey(t.get(sEnd).word);
            return ("past".equals(w) || (endsScale && ("or".equals(w) || first.value >= 2L))) ? Outcome.skip(sEnd) : Outcome.edit(i, end, text);
        }
        String aft = (sEnd + 1 < t.size() && t.get(sEnd).isOpen()) ? t.get(sEnd + 1).word : "";
        boolean pct = "percent".equals(aft) || ("per".equals(aft) && sEnd + 2 < t.size() && "cent".equals(t.get(sEnd + 2).word));
        boolean unitAft = t.get(sEnd).isOpen() && (isCountNoun(t, sEnd + 1) || pct);
        return ("past".equals(w) || !unitAft || ("or".equals(w) && Long.valueOf(1L).equals(first.single))) ? Outcome.skip(sEnd) : Outcome.edit(i, end, text);
    }

    private static Outcome clockTime(List<Token> t, int i) {
        if (i + 2 >= t.size() || !t.get(i).isOpen() || !t.get(i + 1).isOpen() || t.get(i + 1).hasDigit) return null;
        NumKind f = kind(t.get(i).word); if (f == null || !((f.type == NumKind.Type.DIGIT && f.value > 0L) || (f.type == NumKind.Type.TEEN && f.value <= 12L))) return null;
        Long mins = null; int end = i + 1;
        NumKind third = !t.get(i + 2).hasDigit ? kind(t.get(i + 2).word) : null, sec = kind(t.get(i + 1).word);
        Long u = (third != null && third.type == NumKind.Type.DIGIT && third.value > 0L) ? third.value : null;
        if (sec != null && (sec.type == NumKind.Type.TEEN || (sec.type == NumKind.Type.TENS_UNIT && sec.value < 60L))) mins = sec.value;
        else if (sec != null && sec.type == NumKind.Type.TENS && sec.value <= 50L) { mins = u != null ? sec.value + u : sec.value; if (u != null) end = i + 2; }
        else if ("oh".equals(t.get(i + 1).word) && u != null) { mins = u; end = i + 2; }
        if (mins == null || !t.get(end).isOpen() || end + 1 >= t.size() || !isMeridiem(t.get(end + 1))) return null;
        return Outcome.edit(i, end, t.get(i).lead + f.value + ":" + (mins < 10L ? "0" : "") + mins);
    }

    private static boolean isMeridiem(Token tok) { String p = tok.word.replace(".", ""); return !tok.hasDigit && ("am".equals(p) || "pm".equals(p)); }

    private static Outcome money(List<Token> t, int i, String amt, boolean isDec, int dollars) {
        String w = amt; int end = dollars, dot = w.indexOf('.'); if (isDec && dot >= 0 && w.length() - dot == 2) w += "0";
        if (!isDec && w.indexOf(' ') < 0 && t.get(dollars).isOpen()) {
            int j = dollars + 1; if (j < t.size() && "and".equals(t.get(j).word) && t.get(j).isOpen()) j++;
            Cardinal c = cardinal(t, j);
            if (c != null && !c.ambiguous && !c.isYear && !c.hasScale && c.value >= 1L && c.value <= 99L && t.get(c.end).isOpen()
                    && c.end + 1 < t.size() && ("cents".equals(t.get(c.end + 1).word) || "cent".equals(t.get(c.end + 1).word))) {
                w += "." + (c.value < 10L ? "0" : "") + c.value; end = c.end + 1;
            }
        }
        return Outcome.edit(i, end, t.get(i).lead + "$" + w + t.get(end).trail);
    }

    private static boolean isCountNoun(List<Token> t, int k) {
        if (k >= t.size() || t.get(k).hasDigit || t.get(k).core.isEmpty()) return false;
        String w = t.get(k).word; return UNITS.contains(w) || ((BRIDGES.contains(w) && t.get(k).isOpen()) ? isPlural(t, k + 1) : isPlural(t, k));
    }

    private static boolean isPlural(List<Token> t, int k) {
        if (k >= t.size() || t.get(k).hasDigit || t.get(k).core.isEmpty() || !Character.isLowerCase(t.get(k).core.codePointAt(0)) || !t.get(k).letters) return false;
        String w = t.get(k).word; return IRREGULAR_PLURALS.contains(w) || (w.length() >= 3 && w.endsWith("s") && !w.endsWith("ss")
                && !w.endsWith("us") && !w.endsWith("is") && !NOT_PLURAL.contains(w) && !FRACTIONS.contains(w) && !DECADES.contains(w));
    }

    static String toBengaliDigits(String s) { return mapDigits(s, '0', '\u09E6'); }
    private static String toAsciiDigits(String s) { return mapDigits(s, '\u09E6', '0'); }
    private static String mapDigits(String s, char fromBase, char toBase) {
        StringBuilder sb = new StringBuilder(s.length()); char top = (char) (fromBase + 9);
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); sb.append(c >= fromBase && c <= top ? (char) (toBase + (c - fromBase)) : c); }
        return sb.toString();
    }
    private static boolean containsBengali(String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) >= '\u0980' && s.charAt(i) <= '\u09FF') return true; return false; }
    private static Set<String> wordSet(String words) { return Set.of(words.split(" ")); }
    private static Map<String, Long> seqMap(String words, long start, long step) {
        String[] arr = words.split(" "); Map<String, Long> m = new HashMap<>(arr.length); for (int i = 0; i < arr.length; i++) m.put(arr[i], start + i * step);
        return Collections.unmodifiableMap(m);
    }
    private static Map<String, Long> buildOrdinals() {
        Map<String, Long> m = new HashMap<>(seqMap("first second third fourth fifth sixth seventh eighth ninth tenth eleventh twelfth thirteenth fourteenth fifteenth sixteenth seventeenth eighteenth nineteenth twentieth", 1L, 1L));
        m.putAll(seqMap("thirtieth fortieth fiftieth sixtieth seventieth eightieth ninetieth", 30L, 10L)); m.put("hundredth", 100L); m.put("thousandth", 1_000L);
        return Collections.unmodifiableMap(m);
    }
    private static Map<String, Integer> buildBnPercentWords() {
        String[] pairs = ("শূন্য:0 এক:1 দুই:2 তিন:3 চার:4 পাঁচ:5 ছয়:6 ছয়:6 সাত:7 আট:8 নয়:9 নয়:9 "
                + "দশ:10 এগারো:11 বারো:12 তেরো:13 চৌদ্দ:14 পনেরো:15 ষোলো:16 সতেরো:17 আঠারো:18 উনিশ:19 বিশ:20 "
                + "একুশ:21 বাইশ:22 তেইশ:23 চব্বিশ:24 পঁচিশ:25 ছাব্বিশ:26 সাতাশ:27 আটাশ:28 ঊনত্রিশ:29 ত্রিশ:30 তিরিশ:30 "
                + "পঁয়ত্রিশ:35 চল্লিশ:40 পঁয়তাল্লিশ:45 পঞ্চাশ:50 পঞ্চান্ন:55 ষাট:60 সত্তর:70 পঁচাত্তর:75 আশি:80 নব্বই:90 একশ:100 একশো:100").split(" ");
        Map<String, Integer> m = new HashMap<>(pairs.length);
        for (String kv : pairs) { int sep = kv.indexOf(':'); m.put(kv.substring(0, sep), Integer.parseInt(kv.substring(sep + 1))); }
        return Collections.unmodifiableMap(m);
    }
}

package dev.abotmaker.ramblerenhancements;

import java.util.regex.*;

/** ReDoS-safe regex validation, step-bounded matching, and bounded replacement expansion. */
final class RamblerRegexSafety {
    static final int MAX_REGEX_PATTERN_LEN = 256, MAX_REGEX_INPUT_LEN = 8192, MAX_REGEX_CHAR_ACCESSES = 200_000;
    private static final int MAX_UNBOUNDED_QUANTIFIERS = 2;
    private static final int ATOM_NONE = 0, ATOM_ANY = 1, ATOM_WORD = 2, ATOM_DIGIT = 3, ATOM_SPACE = 4, ATOM_CLASS = 5, ATOM_LITERAL = 6, ATOM_GROUP = 7;

    private RamblerRegexSafety() {}
    static final class RegexStepLimitException extends RuntimeException {}

    static final class BoundedCharSequence implements CharSequence {
        private final CharSequence delegate;
        private final int[] remaining;
        BoundedCharSequence(CharSequence d, int[] rem) { delegate = d; remaining = rem; }
        @Override public int length() { return delegate.length(); }
        @Override public char charAt(int index) { if (--remaining[0] < 0) throw new RegexStepLimitException(); return delegate.charAt(index); }
        @Override public CharSequence subSequence(int start, int end) { return new BoundedCharSequence(delegate.subSequence(start, end), remaining); }
        @Override public String toString() { return delegate.toString(); }
    }

    static String validateReplaceRulePattern(String find, String replace, boolean regex) {
        if (find == null || find.isEmpty()) return "Find pattern cannot be empty.";
        if (replace != null && replace.length() > RamblerTextPipeline.MAX_REPLACE_RULE_REPLACE_LEN) {
            return "Replacement text is too long (maximum " + RamblerTextPipeline.MAX_REPLACE_RULE_REPLACE_LEN + " characters).";
        }
        if (!regex) return null;
        if (find.length() > MAX_REGEX_PATTERN_LEN) return "Regex pattern is too long (maximum " + MAX_REGEX_PATTERN_LEN + " characters).";
        if (hasUnsafeRegexQuantifier(find)) {
            return "Unsafe regex detected (nested quantifier, ambiguous alternation, overlapping or excessive unbounded quantifiers, quantified backreference, or inline comments flag).";
        }
        Pattern compiled;
        try { compiled = Pattern.compile(find); }
        catch (PatternSyntaxException err) { String d = err.getDescription(); return "Invalid regex syntax" + (d == null || d.isEmpty() ? "." : (": " + d)); }
        if (replace != null && !replace.isEmpty()) {
            int groupCount = compiled.matcher("").groupCount(), len = replace.length();
            for (int i = 0; i < len; i++) {
                char c = replace.charAt(i);
                if (c == '\\') { if (i + 1 >= len) return "Replacement cannot end with a single trailing backslash (\\)."; i++; }
                else if (c == '$') {
                    if (i + 1 >= len) return "Replacement contains a dangling '$' (escape literal '$' as '\\$').";
                    char nxt = replace.charAt(i + 1);
                    if (nxt == '{') {
                        int close = replace.indexOf('}', i + 2);
                        if (close <= i + 2) return "Unclosed named capture group reference '${...}' in replacement.";
                        String name = replace.substring(i + 2, close);
                        if (!isValidGroupName(name) || !patternHasNamedGroup(find, name)) return "Replacement references unknown capture group '${" + name + "}'.";
                        i = close;
                    } else if (nxt >= '0' && nxt <= '9') {
                        int refNum = nxt - '0';
                        if (refNum > groupCount) return groupCount == 0
                                ? ("Replacement references capture group $" + refNum + ", but pattern has no capture groups.")
                                : ("Replacement references capture group $" + refNum + ", but pattern only has " + groupCount + " group(s).");
                        i = consumeGroupDigits(replace, i + 2, refNum, groupCount) - 1;
                    } else return "Invalid group reference '$" + nxt + "' in replacement (escape literal '$' as '\\$').";
                }
            }
        }
        return null;
    }

    private static int consumeGroupDigits(String s, int pos, int initialRef, int groupCount) {
        int refNum = initialRef, j = pos;
        while (j < s.length() && s.charAt(j) >= '0' && s.charAt(j) <= '9') {
            int next = refNum * 10 + (s.charAt(j) - '0');
            if (next > groupCount) break;
            refNum = next; j++;
        }
        return j;
    }

    private static boolean isValidGroupName(String name) {
        if (name == null || name.isEmpty() || !isAsciiAlpha(name.charAt(0))) return false;
        for (int i = 1; i < name.length(); i++) { char c = name.charAt(i); if (!isAsciiAlpha(c) && (c < '0' || c > '9')) return false; }
        return true;
    }

    private static boolean isAsciiAlpha(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }

    private static boolean patternHasNamedGroup(String pattern, String targetName) {
        if (pattern == null || targetName == null || targetName.isEmpty()) return false;
        for (int i = 0, n = pattern.length(); i < n; i++) {
            char c = pattern.charAt(i);
            if (c == '\\') {
                if (i + 1 >= n) break;
                if (pattern.charAt(i + 1) == 'Q') { int eq = pattern.indexOf("\\E", i + 2); if (eq < 0) break; i = eq + 1; } else i++;
            } else if (c == '[') {
                i++;
                for (boolean ccStart = true; i < n; ) {
                    char cc = pattern.charAt(i);
                    if (cc == '\\' && i + 1 < n) { if (pattern.charAt(i + 1) == 'Q') { int eq = pattern.indexOf("\\E", i + 2); i = eq >= 0 ? (eq + 2) : n; } else i += 2; ccStart = false; }
                    else if (ccStart && cc == '^') i++;
                    else if (cc == ']' && !ccStart) break;
                    else { ccStart = false; i++; }
                }
            } else if (c == '(' && i + 3 < n && pattern.charAt(i + 1) == '?' && pattern.charAt(i + 2) == '<') {
                char q2 = pattern.charAt(i + 3);
                if (q2 != '=' && q2 != '!') {
                    int close = pattern.indexOf('>', i + 3);
                    if (close > i + 3) { if (targetName.equals(pattern.substring(i + 3, close))) return true; i = close; }
                }
            }
        }
        return false;
    }

    static boolean hasUnsafeRegexQuantifier(String pattern) {
        if (pattern == null || pattern.isEmpty()) return false;
        int n = pattern.length(), depth = 0, totalUnbounded = 0;
        boolean[] groupRisk = new boolean[64]; int[] prevKind = new int[64], qMeta = new int[5]; char[] prevChar = new char[64];
        for (int i = 0; i < n; i++) {
            char c = pattern.charAt(i);
            if (c == '(') {
                if (depth + 1 >= groupRisk.length) return true;
                groupRisk[++depth] = false; prevKind[depth] = ATOM_NONE; prevChar[depth] = 0;
                if (i + 1 < n && pattern.charAt(i + 1) == '?') {
                    int p = i + 2;
                    if (p < n) {
                        char q = pattern.charAt(p);
                        if (q == ':' || q == '=' || q == '!' || q == '>') i = p;
                        else if (q == '<' && p + 1 < n) {
                            char q2 = pattern.charAt(p + 1);
                            if (q2 == '=' || q2 == '!') i = p + 1;
                            else { int close = pattern.indexOf('>', p + 1); if (close > p + 1) i = close; }
                        } else {
                            boolean disabling = false, enablesComments = false; int fp = p;
                            while (fp < n) {
                                char fc = pattern.charAt(fp);
                                if (fc == '-' || fc == '+') { disabling = fc == '-'; fp++; }
                                else if (isAsciiAlpha(fc)) { if (fc == 'x' && !disabling) enablesComments = true; fp++; }
                                else break;
                            }
                            if (fp < n && (pattern.charAt(fp) == ':' || pattern.charAt(fp) == ')')) {
                                if (enablesComments) return true;
                                i = fp; if (pattern.charAt(fp) == ')') depth--;
                            }
                        }
                    }
                }
                continue;
            }
            if (c == ')') {
                boolean innerRisk = depth > 0 && groupRisk[depth];
                if (depth > 0) depth--;
                boolean hasQ = scanRegexQuantifier(pattern, i + 1, qMeta), isRiskQ = hasQ && qMeta[3] != 0, followedRisk = hasQ && qMeta[4] != 0;
                if (innerRisk && followedRisk) return true;
                if (depth > 0 && (innerRisk || isRiskQ)) groupRisk[depth] = true;
                if (hasQ) {
                    i = qMeta[0];
                    if (qMeta[1] != 0 && ++totalUnbounded > MAX_UNBOUNDED_QUANTIFIERS) return true;
                    if (qMeta[2] != 0 && followedRisk) {
                        if (prevKind[depth] != ATOM_NONE && atomsMayOverlap(prevKind[depth], prevChar[depth], ATOM_GROUP, '\0')) return true;
                        prevKind[depth] = ATOM_GROUP; prevChar[depth] = '\0'; continue;
                    }
                }
                prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0'; continue;
            }
            if (c == '|' || c == '^' || c == '$') { if (c == '|' && depth > 0) groupRisk[depth] = true; prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0'; continue; }
            int curKind = ATOM_LITERAL; char curChar = c;
            if (c == '[') {
                int j = i + 1; boolean negated = j < n && pattern.charAt(j) == '^', hasWs = false;
                if (negated) j++;
                if (j < n && pattern.charAt(j) == ']') j++;
                while (j < n) {
                    char cc = pattern.charAt(j);
                    if (cc == '\\' && j + 1 < n) { if ("sWDtnrf".indexOf(pattern.charAt(j + 1)) >= 0) hasWs = true; j += 2; continue; }
                    if (cc == ']') break;
                    if (Character.isWhitespace(cc)) hasWs = true;
                    j++;
                }
                i = Math.min(j, n - 1); curKind = (negated || hasWs) ? ATOM_ANY : ATOM_CLASS; curChar = '\0';
            } else if (c == '\\') {
                if (i + 1 >= n) { prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0'; continue; }
                char next = pattern.charAt(i + 1);
                if (next >= '1' && next <= '9') {
                    int j = i + 2; while (j < n && pattern.charAt(j) >= '0' && pattern.charAt(j) <= '9') j++;
                    if (j < n && (pattern.charAt(j) == '+' || pattern.charAt(j) == '*' || pattern.charAt(j) == '{')) return true;
                    if (depth > 0) groupRisk[depth] = true; prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0'; i = j - 1; continue;
                }
                if (next == 'k' && i + 2 < n && pattern.charAt(i + 2) == '<') {
                    int close = pattern.indexOf('>', i + 3);
                    if (close > i + 3) {
                        if (close + 1 < n && (pattern.charAt(close + 1) == '+' || pattern.charAt(close + 1) == '*' || pattern.charAt(close + 1) == '{')) return true;
                        if (depth > 0) groupRisk[depth] = true; prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0'; i = close; continue;
                    }
                }
                if ("bBAZzG".indexOf(next) >= 0) { prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0'; i++; continue; }
                if (next == 'Q') { int eq = pattern.indexOf("\\E", i + 2); i = eq >= 0 ? (eq + 1) : (n - 1); prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0'; continue; }
                if ((next == 'p' || next == 'P') && i + 2 < n && pattern.charAt(i + 2) == '{') {
                    int close = pattern.indexOf('}', i + 3); i = close > i + 2 ? close : (i + 1); curKind = (next == 'P') ? ATOM_ANY : ATOM_CLASS; curChar = '\0';
                } else {
                    i++; curChar = '\0';
                    if (next == 'w') curKind = ATOM_WORD; else if (next == 'd') curKind = ATOM_DIGIT; else if (next == 's') curKind = ATOM_SPACE;
                    else if (next == 'W' || next == 'D' || next == 'S') curKind = ATOM_ANY;
                    else { curKind = ATOM_LITERAL; curChar = next == 't' ? '\t' : next == 'n' ? '\n' : next == 'r' ? '\r' : next; }
                }
            } else if (c == '.') { curKind = ATOM_ANY; curChar = '\0'; }
            if (scanRegexQuantifier(pattern, i + 1, qMeta)) {
                i = qMeta[0];
                if (depth > 0 && qMeta[3] != 0) groupRisk[depth] = true;
                if (qMeta[1] != 0 && ++totalUnbounded > MAX_UNBOUNDED_QUANTIFIERS) return true;
                if (qMeta[2] != 0) {
                    if (prevKind[depth] != ATOM_NONE && atomsMayOverlap(prevKind[depth], prevChar[depth], curKind, curChar)) return true;
                    prevKind[depth] = curKind; prevChar[depth] = curChar; continue;
                }
            }
            prevKind[depth] = ATOM_NONE; prevChar[depth] = '\0';
        }
        return false;
    }

    private static boolean scanRegexQuantifier(String pat, int pos, int[] out) {
        int n = pat.length();
        if (pos >= n) return false;
        char q = pat.charAt(pos);
        if (q == '*' || q == '+' || q == '?') {
            out[0] = pos + (pos + 1 < n && (pat.charAt(pos + 1) == '?' || pat.charAt(pos + 1) == '+') ? 1 : 0);
            out[1] = out[4] = q == '?' ? 0 : 1; out[2] = out[3] = 1; return true;
        }
        if (q != '{') return false;
        int[] min = parseQuantDigits(pat, pos + 1); int k = min[1];
        if (min[2] == 0 || k >= n) return false;
        if (pat.charAt(k) == '}') {
            out[0] = k + (k + 1 < n && (pat.charAt(k + 1) == '?' || pat.charAt(k + 1) == '+') ? 1 : 0);
            out[1] = out[2] = 0; out[3] = 1; out[4] = min[0] > 1 ? 1 : 0; return true;
        }
        if (pat.charAt(k) != ',') return false;
        int[] max = parseQuantDigits(pat, k + 1); k = max[1];
        if (k >= n || pat.charAt(k) != '}') return false;
        boolean unbounded = max[2] == 0;
        out[0] = k + (k + 1 < n && (pat.charAt(k + 1) == '?' || pat.charAt(k + 1) == '+') ? 1 : 0);
        out[1] = unbounded ? 1 : 0; out[2] = (unbounded || max[0] != min[0]) ? 1 : 0;
        out[3] = 1; out[4] = (unbounded || max[0] > 1 || min[0] > 1) ? 1 : 0; return true;
    }

    private static int[] parseQuantDigits(String pat, int pos) {
        int val = 0, count = 0, n = pat.length();
        while (pos < n && pat.charAt(pos) >= '0' && pat.charAt(pos) <= '9') { val = Math.min(1_000_000, val * 10 + (pat.charAt(pos++) - '0')); count++; }
        return new int[]{val, pos, count};
    }

    private static boolean atomsMayOverlap(int k1, char c1, int k2, char c2) {
        if (k1 == ATOM_NONE || k2 == ATOM_NONE) return false;
        if (k1 == ATOM_ANY || k2 == ATOM_ANY || k1 == ATOM_GROUP || k2 == ATOM_GROUP) return true;
        if (k1 == k2) return k1 != ATOM_LITERAL || Character.toLowerCase(c1) == Character.toLowerCase(c2);
        if (k1 > k2) { int tk = k1; k1 = k2; k2 = tk; char tc = c1; c1 = c2; c2 = tc; }
        if (k1 == ATOM_WORD && k2 == ATOM_DIGIT) return true;
        if (k1 == ATOM_SPACE) return k2 == ATOM_LITERAL && Character.isWhitespace(c2);
        if (k1 == ATOM_CLASS && k2 == ATOM_LITERAL) return !Character.isWhitespace(c2);
        if (k2 == ATOM_CLASS && (k1 == ATOM_WORD || k1 == ATOM_DIGIT)) return true;
        if (k2 == ATOM_LITERAL && k1 == ATOM_DIGIT) return c2 >= '0' && c2 <= '9';
        return k2 == ATOM_LITERAL && k1 == ATOM_WORD && (isAsciiAlpha(c2) || (c2 >= '0' && c2 <= '9') || c2 == '_');
    }

    static String truncateSurrogateSafe(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) return value;
        int cut = maxLen; if (cut > 0 && Character.isHighSurrogate(value.charAt(cut - 1))) cut--;
        return value.substring(0, cut);
    }

    static boolean appendBoundedReplacement(StringBuilder sb, Matcher matcher, String source, String template, int maxOutputLen) {
        if (template == null || template.isEmpty()) return true;
        for (int i = 0, len = template.length(), groupCount = matcher.groupCount(); i < len; ) {
            char c = template.charAt(i);
            if (c == '\\') {
                if (++i >= len) throw new IllegalArgumentException("character to be escaped is missing");
                if (sb.length() + 1 > maxOutputLen) return false;
                sb.append(template.charAt(i++));
            } else if (c == '$') {
                if (++i >= len) throw new IllegalArgumentException("Illegal group reference: group index is missing");
                char next = template.charAt(i);
                if (next == '{') {
                    int close = template.indexOf('}', i + 1);
                    if (close <= i + 1) throw new IllegalArgumentException("named capturing group is missing trailing '}'");
                    String val = matcher.group(template.substring(i + 1, close));
                    if (val != null) { if (sb.length() + val.length() > maxOutputLen) return false; sb.append(val); }
                    i = close + 1;
                } else if (next >= '0' && next <= '9') {
                    int refNum = next - '0';
                    if (refNum > groupCount) throw new IndexOutOfBoundsException("No group " + refNum);
                    int nextPos = consumeGroupDigits(template, i + 1, refNum, groupCount);
                    for (int k = i + 1; k < nextPos; k++) refNum = refNum * 10 + (template.charAt(k) - '0');
                    i = nextPos; int gs = matcher.start(refNum), ge = matcher.end(refNum);
                    if (gs >= 0 && ge >= gs) { if (sb.length() + (ge - gs) > maxOutputLen) return false; sb.append(source, gs, ge); }
                } else throw new IllegalArgumentException("Illegal group reference");
            } else {
                int litStart = i++;
                while (i < len && template.charAt(i) != '\\' && template.charAt(i) != '$') i++;
                if (sb.length() + (i - litStart) > maxOutputLen) return false;
                sb.append(template, litStart, i);
            }
        }
        return true;
    }
}

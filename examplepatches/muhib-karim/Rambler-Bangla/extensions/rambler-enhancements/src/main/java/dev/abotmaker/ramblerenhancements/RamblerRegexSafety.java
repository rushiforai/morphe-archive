package dev.abotmaker.ramblerenhancements;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * ReDoS-safe regex validation, step-bounded matching, and bounded replacement template expansion
 * extracted from {@link RamblerTextPipeline}.
 */
final class RamblerRegexSafety {
    static final int MAX_REGEX_PATTERN_LEN = 256;
    static final int MAX_REGEX_INPUT_LEN = 8192;
    static final int MAX_REGEX_CHAR_ACCESSES = 200_000;
    private static final int MAX_UNBOUNDED_QUANTIFIERS = 2;

    private static final int ATOM_NONE = 0;
    private static final int ATOM_ANY = 1;
    private static final int ATOM_WORD = 2;
    private static final int ATOM_DIGIT = 3;
    private static final int ATOM_SPACE = 4;
    private static final int ATOM_CLASS = 5;
    private static final int ATOM_LITERAL = 6;
    private static final int ATOM_GROUP = 7;

    private RamblerRegexSafety() {
    }

    static final class RegexStepLimitException extends RuntimeException {
    }

    /** Step-limited CharSequence wrapper that aborts catastrophic regex backtracking in <2 ms. */
    static final class BoundedCharSequence implements CharSequence {
        private final CharSequence delegate;
        private final int[] remaining;

        BoundedCharSequence(CharSequence delegate, int[] remaining) {
            this.delegate = delegate;
            this.remaining = remaining;
        }

        @Override
        public int length() {
            return delegate.length();
        }

        @Override
        public char charAt(int index) {
            if (--remaining[0] < 0) {
                throw new RegexStepLimitException();
            }
            return delegate.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return new BoundedCharSequence(delegate.subSequence(start, end), remaining);
        }

        @Override
        public String toString() {
            return delegate.toString();
        }
    }

    /**
     * Validates a Find &amp; Replace pattern and replacement template before saving.
     *
     * @return {@code null} if valid, or a human-readable error message explaining why it is invalid
     */
    static String validateReplaceRulePattern(String find, String replace, boolean regex) {
        if (find == null || find.isEmpty()) {
            return "Find pattern cannot be empty.";
        }
        if (replace != null && replace.length() > RamblerTextPipeline.MAX_REPLACE_RULE_REPLACE_LEN) {
            return "Replacement text is too long (maximum "
                    + RamblerTextPipeline.MAX_REPLACE_RULE_REPLACE_LEN + " characters).";
        }
        if (!regex) {
            return null;
        }
        if (find.length() > MAX_REGEX_PATTERN_LEN) {
            return "Regex pattern is too long (maximum " + MAX_REGEX_PATTERN_LEN + " characters).";
        }
        if (hasUnsafeRegexQuantifier(find)) {
            return "Unsafe regex detected (nested quantifier, ambiguous alternation, overlapping or excessive unbounded quantifiers, quantified backreference, or inline comments flag).";
        }
        final Pattern compiled;
        try {
            compiled = Pattern.compile(find);
        } catch (PatternSyntaxException err) {
            String desc = err.getDescription();
            return "Invalid regex syntax" + (desc == null || desc.isEmpty() ? "." : (": " + desc));
        }
        if (replace != null && !replace.isEmpty()) {
            int groupCount = compiled.matcher("").groupCount();
            int len = replace.length();
            for (int i = 0; i < len; i++) {
                char c = replace.charAt(i);
                if (c == '\\') {
                    if (i + 1 >= len) {
                        return "Replacement cannot end with a single trailing backslash (\\).";
                    }
                    i++;
                    continue;
                }
                if (c == '$') {
                    if (i + 1 >= len) {
                        return "Replacement contains a dangling '$' (escape literal '$' as '\\$').";
                    }
                    char nxt = replace.charAt(i + 1);
                    if (nxt == '{') {
                        int close = replace.indexOf('}', i + 2);
                        if (close <= i + 2) {
                            return "Unclosed named capture group reference '${...}' in replacement.";
                        }
                        String name = replace.substring(i + 2, close);
                        if (!isValidGroupName(name) || !patternHasNamedGroup(find, name)) {
                            return "Replacement references unknown capture group '${" + name + "}'.";
                        }
                        i = close;
                    } else if (nxt >= '0' && nxt <= '9') {
                        int refNum = nxt - '0';
                        if (refNum > groupCount) {
                            return groupCount == 0
                                    ? ("Replacement references capture group $" + refNum + ", but pattern has no capture groups.")
                                    : ("Replacement references capture group $" + refNum + ", but pattern only has " + groupCount + " group(s).");
                        }
                        int j = i + 2;
                        while (j < len) {
                            char digit = replace.charAt(j);
                            if (digit < '0' || digit > '9') {
                                break;
                            }
                            int nextRef = refNum * 10 + (digit - '0');
                            if (nextRef <= groupCount) {
                                refNum = nextRef;
                                j++;
                            } else {
                                break;
                            }
                        }
                        i = j - 1;
                    } else {
                        return "Invalid group reference '$" + nxt + "' in replacement (escape literal '$' as '\\$').";
                    }
                }
            }
        }
        return null;
    }

    private static boolean isValidGroupName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        char first = name.charAt(0);
        if (!((first >= 'a' && first <= 'z') || (first >= 'A' && first <= 'Z'))) {
            return false;
        }
        for (int i = 1; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Scans {@code pattern} for a real named capturing group {@code (?<targetName>...)} outside
     * {@code \Q...\E} quoted literals, escaped sequences, and {@code [...]} character classes.
     * Avoids JDK 20+ {@code Pattern.namedGroups()} to stay {@code minSdk = 26} lint-clean.
     */
    private static boolean patternHasNamedGroup(String pattern, String targetName) {
        if (pattern == null || targetName == null || targetName.isEmpty()) {
            return false;
        }
        int n = pattern.length();
        for (int i = 0; i < n; i++) {
            char c = pattern.charAt(i);
            if (c == '\\') {
                if (i + 1 >= n) {
                    break;
                }
                if (pattern.charAt(i + 1) == 'Q') {
                    int endQ = pattern.indexOf("\\E", i + 2);
                    if (endQ < 0) {
                        break;
                    }
                    i = endQ + 1;
                } else {
                    i++;
                }
                continue;
            }
            if (c == '[') {
                int ccDepth = 1;
                i++;
                boolean ccStart = true;
                while (i < n && ccDepth > 0) {
                    char cc = pattern.charAt(i);
                    if (cc == '\\' && i + 1 < n) {
                        if (pattern.charAt(i + 1) == 'Q') {
                            int endQ = pattern.indexOf("\\E", i + 2);
                            i = endQ >= 0 ? (endQ + 2) : n;
                        } else {
                            i += 2;
                        }
                        ccStart = false;
                        continue;
                    }
                    if (ccStart && cc == '^') {
                        i++;
                        continue;
                    }
                    if (cc == ']' && !ccStart) {
                        ccDepth--;
                        i++;
                        continue;
                    }
                    if (cc == '[') {
                        ccDepth++;
                        ccStart = true;
                        i++;
                        continue;
                    }
                    ccStart = false;
                    i++;
                }
                i--;
                continue;
            }
            if (c == '(' && i + 3 < n && pattern.charAt(i + 1) == '?' && pattern.charAt(i + 2) == '<') {
                char q2 = pattern.charAt(i + 3);
                if (q2 != '=' && q2 != '!') {
                    int close = pattern.indexOf('>', i + 3);
                    if (close > i + 3) {
                        if (targetName.equals(pattern.substring(i + 3, close))) {
                            return true;
                        }
                        i = close;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Detects nested or ambiguous quantified groups ({@code (a+)+}, {@code ((a)+)+},
     * {@code (a{1,5})+}, {@code (a|a)+}, {@code (a?)+}), quantified backreferences ({@code (a+)\1+},
     * {@code (?<x>a+)\k<x>+}), inline {@code (?x)} comments flags, more than
     * {@value #MAX_UNBOUNDED_QUANTIFIERS} unbounded quantifiers ({@code *}, {@code +},
     * {@code {m,}}) across all group depths, and adjacent overlapping variable-length quantified
     * atoms ({@code .*.*}, {@code .+.+}, {@code \w+\w+}, {@code a?a?}).
     */
    static boolean hasUnsafeRegexQuantifier(String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            return false;
        }
        int n = pattern.length();
        boolean[] groupHasRisk = new boolean[64];
        int[] prevQuantKind = new int[64];
        char[] prevQuantChar = new char[64];
        int[] qMeta = new int[5];
        int depth = 0;
        int totalUnbounded = 0;

        for (int i = 0; i < n; i++) {
            char c = pattern.charAt(i);
            if (c == '(') {
                if (depth + 1 >= groupHasRisk.length) {
                    return true;
                }
                depth++;
                groupHasRisk[depth] = false;
                prevQuantKind[depth] = ATOM_NONE;
                prevQuantChar[depth] = 0;
                if (i + 1 < n && pattern.charAt(i + 1) == '?') {
                    int p = i + 2;
                    if (p < n) {
                        char q = pattern.charAt(p);
                        if (q == ':' || q == '=' || q == '!' || q == '>') {
                            i = p;
                        } else if (q == '<' && p + 1 < n) {
                            char q2 = pattern.charAt(p + 1);
                            if (q2 == '=' || q2 == '!') {
                                i = p + 1;
                            } else {
                                int close = pattern.indexOf('>', p + 1);
                                if (close > p + 1) {
                                    i = close;
                                }
                            }
                        } else {
                            boolean disabling = false;
                            boolean enablesComments = false;
                            int fp = p;
                            while (fp < n) {
                                char fc = pattern.charAt(fp);
                                if (fc == '-') {
                                    disabling = true;
                                    fp++;
                                } else if (fc == '+') {
                                    disabling = false;
                                    fp++;
                                } else if ((fc >= 'a' && fc <= 'z') || (fc >= 'A' && fc <= 'Z')) {
                                    if (fc == 'x' && !disabling) {
                                        enablesComments = true;
                                    }
                                    fp++;
                                } else {
                                    break;
                                }
                            }
                            if (fp < n && pattern.charAt(fp) == ':') {
                                if (enablesComments) {
                                    return true;
                                }
                                i = fp;
                            } else if (fp < n && pattern.charAt(fp) == ')') {
                                if (enablesComments) {
                                    return true;
                                }
                                i = fp;
                                depth--;
                            }
                        }
                    }
                }
                continue;
            }
            if (c == ')') {
                boolean innerRisk = depth > 0 && groupHasRisk[depth];
                if (depth > 0) {
                    depth--;
                }
                boolean hasQuant = scanRegexQuantifier(pattern, i + 1, qMeta);
                boolean isInnerRiskQuant = hasQuant && qMeta[3] != 0;
                boolean followedByRiskQuant = hasQuant && qMeta[4] != 0;
                if (innerRisk && followedByRiskQuant) {
                    return true;
                }
                if (depth > 0 && (innerRisk || isInnerRiskQuant)) {
                    groupHasRisk[depth] = true;
                }
                if (hasQuant) {
                    i = qMeta[0];
                    if (qMeta[1] != 0) {
                        totalUnbounded++;
                        if (totalUnbounded > MAX_UNBOUNDED_QUANTIFIERS) {
                            return true;
                        }
                    }
                    if (qMeta[2] != 0 && followedByRiskQuant) {
                        if (prevQuantKind[depth] != ATOM_NONE
                                && atomsMayOverlap(prevQuantKind[depth], prevQuantChar[depth], ATOM_GROUP, '\0')) {
                            return true;
                        }
                        prevQuantKind[depth] = ATOM_GROUP;
                        prevQuantChar[depth] = '\0';
                    } else {
                        prevQuantKind[depth] = ATOM_NONE;
                        prevQuantChar[depth] = '\0';
                    }
                } else {
                    prevQuantKind[depth] = ATOM_NONE;
                    prevQuantChar[depth] = '\0';
                }
                continue;
            }
            if (c == '|') {
                if (depth > 0) {
                    groupHasRisk[depth] = true;
                }
                prevQuantKind[depth] = ATOM_NONE;
                prevQuantChar[depth] = '\0';
                continue;
            }
            if (c == '^' || c == '$') {
                prevQuantKind[depth] = ATOM_NONE;
                prevQuantChar[depth] = '\0';
                continue;
            }

            int curKind = ATOM_LITERAL;
            char curChar = c;
            if (c == '[') {
                int j = i + 1;
                boolean negated = false;
                if (j < n && pattern.charAt(j) == '^') {
                    negated = true;
                    j++;
                }
                if (j < n && pattern.charAt(j) == ']') {
                    j++;
                }
                boolean hasWs = false;
                while (j < n) {
                    char cc = pattern.charAt(j);
                    if (cc == '\\' && j + 1 < n) {
                        char esc = pattern.charAt(j + 1);
                        if (esc == 's' || esc == 'W' || esc == 'D'
                                || esc == 't' || esc == 'n' || esc == 'r' || esc == 'f') {
                            hasWs = true;
                        }
                        j += 2;
                        continue;
                    }
                    if (cc == ']') {
                        break;
                    }
                    if (Character.isWhitespace(cc)) {
                        hasWs = true;
                    }
                    j++;
                }
                i = Math.min(j, n - 1);
                curKind = (negated || hasWs) ? ATOM_ANY : ATOM_CLASS;
                curChar = '\0';
            } else if (c == '\\') {
                if (i + 1 >= n) {
                    prevQuantKind[depth] = ATOM_NONE;
                    prevQuantChar[depth] = '\0';
                    continue;
                }
                char next = pattern.charAt(i + 1);
                if (next >= '1' && next <= '9') {
                    int j = i + 2;
                    while (j < n && pattern.charAt(j) >= '0' && pattern.charAt(j) <= '9') {
                        j++;
                    }
                    if (j < n && isRegexQuantifierStart(pattern.charAt(j))) {
                        return true;
                    }
                    if (depth > 0) {
                        groupHasRisk[depth] = true;
                    }
                    prevQuantKind[depth] = ATOM_NONE;
                    prevQuantChar[depth] = '\0';
                    i = j - 1;
                    continue;
                }
                if (next == 'k' && i + 2 < n && pattern.charAt(i + 2) == '<') {
                    int close = pattern.indexOf('>', i + 3);
                    if (close > i + 3) {
                        int after = close + 1;
                        if (after < n && isRegexQuantifierStart(pattern.charAt(after))) {
                            return true;
                        }
                        if (depth > 0) {
                            groupHasRisk[depth] = true;
                        }
                        prevQuantKind[depth] = ATOM_NONE;
                        prevQuantChar[depth] = '\0';
                        i = close;
                        continue;
                    }
                }
                if (next == 'b' || next == 'B' || next == 'A' || next == 'Z' || next == 'z' || next == 'G') {
                    prevQuantKind[depth] = ATOM_NONE;
                    prevQuantChar[depth] = '\0';
                    i++;
                    continue;
                }
                if (next == 'Q') {
                    int endQ = pattern.indexOf("\\E", i + 2);
                    i = endQ >= 0 ? (endQ + 1) : (n - 1);
                    prevQuantKind[depth] = ATOM_NONE;
                    prevQuantChar[depth] = '\0';
                    continue;
                }
                if ((next == 'p' || next == 'P') && i + 2 < n && pattern.charAt(i + 2) == '{') {
                    int close = pattern.indexOf('}', i + 3);
                    i = close > i + 2 ? close : (i + 1);
                    curKind = (next == 'P') ? ATOM_ANY : ATOM_CLASS;
                    curChar = '\0';
                } else {
                    i++;
                    if (next == 'w') {
                        curKind = ATOM_WORD;
                        curChar = '\0';
                    } else if (next == 'd') {
                        curKind = ATOM_DIGIT;
                        curChar = '\0';
                    } else if (next == 's') {
                        curKind = ATOM_SPACE;
                        curChar = '\0';
                    } else if (next == 'W' || next == 'D' || next == 'S') {
                        curKind = ATOM_ANY;
                        curChar = '\0';
                    } else {
                        curKind = ATOM_LITERAL;
                        curChar = (next == 't') ? '\t' : (next == 'n') ? '\n' : (next == 'r') ? '\r' : next;
                    }
                }
            } else if (c == '.') {
                curKind = ATOM_ANY;
                curChar = '\0';
            }

            if (scanRegexQuantifier(pattern, i + 1, qMeta)) {
                i = qMeta[0];
                boolean isUnbounded = qMeta[1] != 0;
                boolean isVarLen = qMeta[2] != 0;
                boolean isRiskQuant = qMeta[3] != 0;
                if (depth > 0 && isRiskQuant) {
                    groupHasRisk[depth] = true;
                }
                if (isUnbounded) {
                    totalUnbounded++;
                    if (totalUnbounded > MAX_UNBOUNDED_QUANTIFIERS) {
                        return true;
                    }
                }
                if (isVarLen) {
                    if (prevQuantKind[depth] != ATOM_NONE
                            && atomsMayOverlap(prevQuantKind[depth], prevQuantChar[depth], curKind, curChar)) {
                        return true;
                    }
                    prevQuantKind[depth] = curKind;
                    prevQuantChar[depth] = curChar;
                } else {
                    prevQuantKind[depth] = ATOM_NONE;
                    prevQuantChar[depth] = '\0';
                }
            } else {
                prevQuantKind[depth] = ATOM_NONE;
                prevQuantChar[depth] = '\0';
            }
        }
        return false;
    }

    private static boolean scanRegexQuantifier(String pattern, int pos, int[] outMeta) {
        int n = pattern.length();
        if (pos >= n) {
            return false;
        }
        char q = pattern.charAt(pos);
        if (q == '*' || q == '+') {
            int end = pos;
            if (end + 1 < n && (pattern.charAt(end + 1) == '?' || pattern.charAt(end + 1) == '+')) {
                end++;
            }
            outMeta[0] = end;
            outMeta[1] = 1;
            outMeta[2] = 1;
            outMeta[3] = 1;
            outMeta[4] = 1;
            return true;
        }
        if (q == '?') {
            int end = pos;
            if (end + 1 < n && (pattern.charAt(end + 1) == '?' || pattern.charAt(end + 1) == '+')) {
                end++;
            }
            outMeta[0] = end;
            outMeta[1] = 0;
            outMeta[2] = 1;
            outMeta[3] = 1;
            outMeta[4] = 0;
            return true;
        }
        if (q == '{') {
            int k = pos + 1;
            int min = 0;
            int minDigits = 0;
            while (k < n && pattern.charAt(k) >= '0' && pattern.charAt(k) <= '9') {
                min = Math.min(1_000_000, min * 10 + (pattern.charAt(k) - '0'));
                minDigits++;
                k++;
            }
            if (minDigits == 0 || k >= n) {
                return false;
            }
            if (pattern.charAt(k) == '}') {
                int end = k;
                if (end + 1 < n && (pattern.charAt(end + 1) == '?' || pattern.charAt(end + 1) == '+')) {
                    end++;
                }
                outMeta[0] = end;
                outMeta[1] = 0;
                outMeta[2] = 0;
                outMeta[3] = 1;
                outMeta[4] = min > 1 ? 1 : 0;
                return true;
            }
            if (pattern.charAt(k) == ',') {
                k++;
                int max = 0;
                int maxDigits = 0;
                while (k < n && pattern.charAt(k) >= '0' && pattern.charAt(k) <= '9') {
                    max = Math.min(1_000_000, max * 10 + (pattern.charAt(k) - '0'));
                    maxDigits++;
                    k++;
                }
                if (k < n && pattern.charAt(k) == '}') {
                    int end = k;
                    if (end + 1 < n && (pattern.charAt(end + 1) == '?' || pattern.charAt(end + 1) == '+')) {
                        end++;
                    }
                    boolean unbounded = maxDigits == 0;
                    boolean varLen = unbounded || max != min;
                    boolean repeatsMoreThanOnce = unbounded || max > 1 || min > 1;
                    outMeta[0] = end;
                    outMeta[1] = unbounded ? 1 : 0;
                    outMeta[2] = varLen ? 1 : 0;
                    outMeta[3] = 1;
                    outMeta[4] = repeatsMoreThanOnce ? 1 : 0;
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean atomsMayOverlap(int k1, char c1, int k2, char c2) {
        if (k1 == ATOM_NONE || k2 == ATOM_NONE) {
            return false;
        }
        if (k1 == ATOM_ANY || k2 == ATOM_ANY || k1 == ATOM_GROUP || k2 == ATOM_GROUP) {
            return true;
        }
        if (k1 == k2) {
            if (k1 == ATOM_LITERAL) {
                return Character.toLowerCase(c1) == Character.toLowerCase(c2);
            }
            return true;
        }
        if (k1 == ATOM_SPACE || k2 == ATOM_SPACE) {
            int otherKind = (k1 == ATOM_SPACE) ? k2 : k1;
            char otherChar = (k1 == ATOM_SPACE) ? c2 : c1;
            return otherKind == ATOM_LITERAL && Character.isWhitespace(otherChar);
        }
        if ((k1 == ATOM_WORD && k2 == ATOM_DIGIT) || (k1 == ATOM_DIGIT && k2 == ATOM_WORD)) {
            return true;
        }
        if (k1 == ATOM_CLASS || k2 == ATOM_CLASS) {
            int otherKind = (k1 == ATOM_CLASS) ? k2 : k1;
            char otherChar = (k1 == ATOM_CLASS) ? c2 : c1;
            if (otherKind == ATOM_WORD || otherKind == ATOM_DIGIT) {
                return true;
            }
            return otherKind == ATOM_LITERAL && !Character.isWhitespace(otherChar);
        }
        if (k1 == ATOM_LITERAL || k2 == ATOM_LITERAL) {
            int classKind = (k1 == ATOM_LITERAL) ? k2 : k1;
            char lit = (k1 == ATOM_LITERAL) ? c1 : c2;
            if (classKind == ATOM_DIGIT) {
                return lit >= '0' && lit <= '9';
            }
            if (classKind == ATOM_WORD) {
                return (lit >= 'a' && lit <= 'z')
                        || (lit >= 'A' && lit <= 'Z')
                        || (lit >= '0' && lit <= '9')
                        || lit == '_';
            }
        }
        return false;
    }

    private static boolean isRegexQuantifierStart(char c) {
        return c == '+' || c == '*' || c == '{';
    }

    static String truncateSurrogateSafe(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value;
        }
        int cut = maxLen;
        if (cut > 0 && Character.isHighSurrogate(value.charAt(cut - 1))) {
            cut--;
        }
        return value.substring(0, cut);
    }

    /**
     * Bounded replacement template expander equivalent to {@link Matcher#appendReplacement}
     * ({@code \x}, {@code \$}, {@code $0}..{@code $N}, {@code ${name}}) that checks
     * {@code sb.length() + addLen > maxOutputLen} BEFORE appending every literal segment or
     * capture group, preventing single-match {@code $0} OOM amplification.
     */
    static boolean appendBoundedReplacement(
            StringBuilder sb,
            Matcher matcher,
            String source,
            String template,
            int maxOutputLen) {
        if (template == null || template.isEmpty()) {
            return true;
        }
        int len = template.length();
        int groupCount = matcher.groupCount();
        int i = 0;
        while (i < len) {
            char c = template.charAt(i);
            if (c == '\\') {
                i++;
                if (i >= len) {
                    throw new IllegalArgumentException("character to be escaped is missing");
                }
                if (sb.length() + 1 > maxOutputLen) {
                    return false;
                }
                sb.append(template.charAt(i));
                i++;
            } else if (c == '$') {
                i++;
                if (i >= len) {
                    throw new IllegalArgumentException("Illegal group reference: group index is missing");
                }
                char next = template.charAt(i);
                if (next == '{') {
                    int close = template.indexOf('}', i + 1);
                    if (close <= i + 1) {
                        throw new IllegalArgumentException("named capturing group is missing trailing '}'");
                    }
                    String name = template.substring(i + 1, close);
                    String groupVal = matcher.group(name);
                    if (groupVal != null) {
                        if (sb.length() + groupVal.length() > maxOutputLen) {
                            return false;
                        }
                        sb.append(groupVal);
                    }
                    i = close + 1;
                } else if (next >= '0' && next <= '9') {
                    int refNum = next - '0';
                    if (refNum > groupCount) {
                        throw new IndexOutOfBoundsException("No group " + refNum);
                    }
                    i++;
                    while (i < len) {
                        char digit = template.charAt(i);
                        if (digit < '0' || digit > '9') {
                            break;
                        }
                        int nextRef = refNum * 10 + (digit - '0');
                        if (nextRef <= groupCount) {
                            refNum = nextRef;
                            i++;
                        } else {
                            break;
                        }
                    }
                    int gs = matcher.start(refNum);
                    int ge = matcher.end(refNum);
                    if (gs >= 0 && ge >= gs) {
                        int gLen = ge - gs;
                        if (sb.length() + gLen > maxOutputLen) {
                            return false;
                        }
                        sb.append(source, gs, ge);
                    }
                } else {
                    throw new IllegalArgumentException("Illegal group reference");
                }
            } else {
                int literalStart = i;
                i++;
                while (i < len) {
                    char ch = template.charAt(i);
                    if (ch == '\\' || ch == '$') {
                        break;
                    }
                    i++;
                }
                int segLen = i - literalStart;
                if (sb.length() + segLen > maxOutputLen) {
                    return false;
                }
                sb.append(template, literalStart, i);
            }
        }
        return true;
    }
}

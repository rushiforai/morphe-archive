/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloInlineCalculator.java
// Java / Pure JVM / Clean-room Vietnamese Money & Math Inline Chat Expression Evaluator

package app.zaxor.extension.zalo.chat;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.Normalizer;
import java.util.Locale;

/**
 * 100% pure-Java, zero-dependency inline Vietnamese money &amp; arithmetic expression parser
 * for Zalo's chat composer.
 *
 * <p>Triggers strictly on a trailing {@code =<expr>} segment starting at index 0 or after
 * whitespace (never matching emoticons like {@code =))}, URLs like {@code ?v=123}, or bare
 * single numbers like {@code =5}). Supports Vietnamese currency shorthand ({@code 150k},
 * {@code 3k5}, {@code 1tr5}, {@code 2.5tr}, {@code 1cu2}, {@code 5xi}, {@code 2xi5}),
 * arithmetic ({@code + - * × x / ÷ ()}), and intuitive percentage discounts/markups
 * ({@code 500k-15%} = {@code 425.000đ}, {@code 200k+8%} = {@code 216.000đ}).</p>
 */
public final class ZaloInlineCalculator {

    private static final int MAX_EXPR_LENGTH = 120;
    private static final int MAX_DEPTH = 24;
    private static final double MAX_ABS_VALUE = 1e14; // 100 trillion VND cap

    private ZaloInlineCalculator() { }

    /** Immutable result of evaluating a trailing inline {@code =<expr>} segment. */
    public static final class EvalResult {
        /** Start index of the {@code '='} character inside the original input string. */
        public final int triggerStart;
        /** Exclusive end index of the evaluated expression inside the original input string. */
        public final int triggerEnd;
        /** Raw expression text after {@code '='} (trimmed). */
        public final String rawExpression;
        /** Exact computed numeric value. */
        public final double value;
        /** Rounded VND integer amount ({@code > 0} when eligible for VietQR handoff). */
        public final long amountVnd;
        /** True when Vietnamese currency units were used or the value formats as VND. */
        public final boolean currencyMode;
        /** Human-friendly display string (e.g. {@code 480.000đ} or {@code 96} or {@code 2.5}). */
        public final String formatted;

        EvalResult(int triggerStart, int triggerEnd, String rawExpression,
                double value, long amountVnd, boolean currencyMode, String formatted) {
            this.triggerStart = triggerStart;
            this.triggerEnd = triggerEnd;
            this.rawExpression = rawExpression;
            this.value = value;
            this.amountVnd = amountVnd;
            this.currencyMode = currencyMode;
            this.formatted = formatted;
        }

        /** Replaces {@code =<expr>} with just the formatted result (e.g. {@code 480.000đ}). */
        public String applyResultOnly(String original) {
            if (original == null || triggerStart < 0 || triggerEnd > original.length() || triggerStart > triggerEnd) {
                return original != null ? original : "";
            }
            return original.substring(0, triggerStart) + formatted + original.substring(triggerEnd);
        }

        /** Replaces {@code =<expr>} with transparent equation form (e.g. {@code 150k*3+30k = 480.000đ}). */
        public String applyWithEquation(String original) {
            if (original == null || triggerStart < 0 || triggerEnd > original.length() || triggerStart > triggerEnd) {
                return original != null ? original : "";
            }
            return original.substring(0, triggerStart) + rawExpression + " = " + formatted + original.substring(triggerEnd);
        }
    }

    /**
     * Scans {@code input} for an active trailing {@code =<expr>} expression and evaluates it.
     * Returns {@code null} for ordinary text, emoticons, URLs, incomplete syntax, or division by zero.
     */
    public static EvalResult evaluateInput(String input) {
        if (input == null || input.length() < 3) return null;
        int len = input.length();
        // Trim trailing spaces only for boundary check, never evaluate across newlines after expression
        int end = len;
        while (end > 0 && input.charAt(end - 1) == ' ') end--;
        if (end < 3) return null;

        // Locate the last '=' on the current line preceded by start-of-string or whitespace.
        int lineStart = input.lastIndexOf('\n', end - 1) + 1;
        int eqPos = -1;
        for (int i = end - 1; i >= lineStart; i--) {
            if (input.charAt(i) == '=') {
                if (i == lineStart || Character.isWhitespace(input.charAt(i - 1))) {
                    eqPos = i;
                    break;
                }
            }
        }
        if (eqPos < 0) return null;
        String rawExpr = input.substring(eqPos + 1, end).trim();
        if (rawExpr.isEmpty() || rawExpr.length() > MAX_EXPR_LENGTH) return null;

        // Fast rejection of emoticons like "=))", "=D", "=P" or non-math starts.
        char first = rawExpr.charAt(0);
        if (!((first >= '0' && first <= '9') || first == '(' || first == '-' || first == '+')) {
            return null;
        }

        Parser parser = new Parser(rawExpr);
        Double val = parser.parse();
        if (val == null || Double.isNaN(val) || Double.isInfinite(val)) return null;
        if (Math.abs(val) > MAX_ABS_VALUE) return null;

        // Require at least one operator OR a Vietnamese currency suffix so bare "=5" stays inert.
        if (!parser.hasOperator && !parser.usedCurrencyUnit) return null;

        boolean currencyMode = parser.usedCurrencyUnit;
        long roundedVnd = (currencyMode && val >= 1000.0) ? Math.round(val)
            : (!currencyMode && val >= 1000.0 && Math.abs(val - Math.rint(val)) < 1e-6 ? Math.round(val) : 0L);
        String formatted = formatResult(val, currencyMode);
        return new EvalResult(eqPos, end, rawExpr, val, roundedVnd, currencyMode, formatted);
    }

    /** Formats a numeric evaluation cleanly in Vietnamese VND or plain decimal style. */
    public static String formatResult(double value, boolean currencyMode) {
        if (Math.abs(value) < 1e-9) value = 0.0;
        if (currencyMode) {
            long rounded = Math.round(value);
            return formatVndDots(rounded) + "\u0111";
        }
        if (Math.abs(value - Math.rint(value)) < 1e-7 && Math.abs(value) < 1e13) {
            long whole = Math.round(value);
            return Math.abs(whole) >= 1000L ? formatVndDots(whole) : Long.toString(whole);
        }
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        sym.setGroupingSeparator(',');
        sym.setDecimalSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0.##", sym);
        return df.format(value);
    }

    /** Formats an integer with Vietnamese dot thousands grouping (e.g. {@code 480.000}). */
    public static String formatVndDots(long amount) {
        boolean neg = amount < 0;
        String digits = Long.toString(neg ? -amount : amount);
        StringBuilder sb = new StringBuilder(digits.length() + digits.length() / 3 + 1);
        if (neg) sb.append('-');
        int len = digits.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) sb.append('.');
            sb.append(digits.charAt(i));
        }
        return sb.toString();
    }

    private static String foldAsciiLower(String raw) {
        String s = raw.replace('\u0111', 'd').replace('\u0110', 'D');
        return Normalizer.normalize(s, Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
            .toLowerCase(Locale.ROOT);
    }

    private static final class Parser {
        private final String s;
        private final int n;
        private int pos;
        private int depth;
        boolean hasOperator;
        boolean usedCurrencyUnit;

        Parser(String raw) {
            this.s = foldAsciiLower(raw)
                .replace('\u00D7', '*') // ×
                .replace('\u00F7', '/'); // ÷
            this.n = this.s.length();
        }

        Double parse() {
            Double v = parseAddSub();
            skipSpaces();
            if (v == null || pos != n) return null;
            return v;
        }

        private Double parseAddSub() {
            Double left = parseMulDiv();
            if (left == null) return null;
            while (true) {
                skipSpaces();
                if (pos >= n) break;
                char op = s.charAt(pos);
                if (op != '+' && op != '-') break;
                pos++;
                hasOperator = true;
                TermResult rhs = parseMulDivWithPercentFlag();
                if (rhs == null) return null;
                if (rhs.isBarePercent) {
                    double delta = left * rhs.value;
                    left = (op == '+') ? (left + delta) : (left - delta);
                } else {
                    left = (op == '+') ? (left + rhs.value) : (left - rhs.value);
                }
            }
            return left;
        }

        private static final class TermResult {
            final double value;
            final boolean isBarePercent;

            TermResult(double value, boolean isBarePercent) {
                this.value = value;
                this.isBarePercent = isBarePercent;
            }
        }

        private Double parseMulDiv() {
            TermResult r = parseMulDivWithPercentFlag();
            return r != null ? r.value : null;
        }

        private TermResult parseMulDivWithPercentFlag() {
            TermResult left = parseUnary();
            if (left == null) return null;
            double acc = left.value;
            boolean barePct = left.isBarePercent;
            while (true) {
                skipSpaces();
                if (pos >= n) break;
                char op = s.charAt(pos);
                if (op == 'x' && isMultiplyX()) {
                    op = '*';
                }
                if (op != '*' && op != '/') break;
                pos++;
                hasOperator = true;
                barePct = false;
                TermResult right = parseUnary();
                if (right == null) return null;
                if (op == '*') {
                    acc *= right.value;
                } else {
                    if (Math.abs(right.value) < 1e-12) return null;
                    acc /= right.value;
                }
            }
            return new TermResult(acc, barePct);
        }

        private boolean isMultiplyX() {
            // Treat 'x' as multiply unless it starts "xi" (Vietnamese 100,000 shorthand).
            return pos + 1 >= n || s.charAt(pos + 1) != 'i';
        }

        private TermResult parseUnary() {
            skipSpaces();
            if (pos >= n) return null;
            char c = s.charAt(pos);
            if (c == '+') {
                pos++;
                return parseUnary();
            }
            if (c == '-') {
                pos++;
                TermResult inner = parseUnary();
                if (inner == null) return null;
                return new TermResult(-inner.value, inner.isBarePercent);
            }
            return parsePrimary();
        }

        private TermResult parsePrimary() {
            skipSpaces();
            if (pos >= n) return null;
            if (s.charAt(pos) == '(') {
                if (++depth > MAX_DEPTH) return null;
                pos++;
                Double inner = parseAddSub();
                skipSpaces();
                if (inner == null || pos >= n || s.charAt(pos) != ')') return null;
                pos++;
                depth--;
                skipSpaces();
                boolean pct = false;
                if (pos < n && s.charAt(pos) == '%') {
                    pos++;
                    hasOperator = true;
                    inner /= 100.0;
                    pct = true;
                }
                return new TermResult(inner, pct);
            }
            return parseNumberWithUnit();
        }

        private TermResult parseNumberWithUnit() {
            skipSpaces();
            int start = pos;
            boolean seenDigit = false;
            boolean seenDot = false;
            while (pos < n) {
                char c = s.charAt(pos);
                if (c >= '0' && c <= '9') {
                    seenDigit = true;
                    pos++;
                } else if (c == '.' || c == ',') {
                    // Distinguish thousands grouping (e.g. 150.000) vs decimal separator (e.g. 2.5tr / 3,5k)
                    if (isThousandsGroupAt(pos)) {
                        pos++;
                    } else if (!seenDot) {
                        seenDot = true;
                        pos++;
                    } else {
                        break;
                    }
                } else {
                    break;
                }
            }
            if (!seenDigit) return null;

            String numToken = normalizeNumberToken(s.substring(start, pos));
            double base;
            try {
                base = Double.parseDouble(numToken);
            } catch (NumberFormatException e) {
                return null;
            }

            // Optional Vietnamese money suffix (with optional trailing fractional digits like 1tr5 / 3k5 / 2xi5)
            double mult = matchCurrencyMultiplier();
            if (mult > 1.0) {
                usedCurrencyUnit = true;
                // Check infix fractional shorthand like 1tr5 -> 1.5 * 1e6, 1tr25 -> 1.25 * 1e6, 3k5 -> 3.5 * 1e3
                if (!seenDot && pos < n && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') {
                    int fStart = pos;
                    while (pos < n && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') pos++;
                    String fracDigits = s.substring(fStart, pos);
                    if (fracDigits.length() > 3) return null;
                    double frac = Double.parseDouble("0." + fracDigits);
                    base = (base + frac) * mult;
                } else {
                    base *= mult;
                }
                // Consume optional trailing 'd' or "vnd"
                skipOptionalVndTail();
            } else if (matchStandaloneVndTail()) {
                usedCurrencyUnit = true;
            }

            skipSpaces();
            boolean pct = false;
            if (pos < n && s.charAt(pos) == '%') {
                pos++;
                hasOperator = true;
                base /= 100.0;
                pct = true;
            }
            return new TermResult(base, pct);
        }

        private boolean isThousandsGroupAt(int sepPos) {
            if (sepPos + 3 >= n) return false;
            char c1 = s.charAt(sepPos + 1);
            char c2 = s.charAt(sepPos + 2);
            char c3 = s.charAt(sepPos + 3);
            if (!(isDigit(c1) && isDigit(c2) && isDigit(c3))) return false;
            // Must not be followed by a 4th digit (e.g. 1.2345 is decimal, not thousands)
            return sepPos + 4 >= n || !isDigit(s.charAt(sepPos + 4));
        }

        private static boolean isDigit(char c) {
            return c >= '0' && c <= '9';
        }

        private String normalizeNumberToken(String raw) {
            StringBuilder out = new StringBuilder(raw.length());
            int len = raw.length();
            for (int i = 0; i < len; i++) {
                char c = raw.charAt(i);
                if (c == '.' || c == ',') {
                    // Drop separator if followed by exactly 3 digits and then end or another separator
                    int rem = len - i - 1;
                    boolean threeDigits = rem >= 3 && isDigit(raw.charAt(i + 1))
                        && isDigit(raw.charAt(i + 2)) && isDigit(raw.charAt(i + 3))
                        && (rem == 3 || raw.charAt(i + 4) == '.' || raw.charAt(i + 4) == ',');
                    if (!threeDigits) {
                        out.append('.');
                    }
                } else {
                    out.append(c);
                }
            }
            return out.toString();
        }

        private double matchCurrencyMultiplier() {
            if (startsWithWord("trieu")) { pos += 5; return 1_000_000.0; }
            if (startsWithUnit("tr")) { pos += 2; return 1_000_000.0; }
            if (startsWithWord("cu")) { pos += 2; return 1_000_000.0; }
            if (startsWithUnit("m")) { pos += 1; return 1_000_000.0; }
            if (startsWithWord("nghin")) { pos += 5; return 1_000.0; }
            if (startsWithWord("ngan")) { pos += 4; return 1_000.0; }
            if (startsWithUnit("xi")) { pos += 2; return 100_000.0; }
            if (startsWithUnit("k")) { pos += 1; return 1_000.0; }
            return 1.0;
        }

        private void skipOptionalVndTail() {
            if (startsWithWord("vnd")) { pos += 3; }
            else if (pos < n && s.charAt(pos) == 'd' && (pos + 1 >= n || !isLetter(s.charAt(pos + 1)))) { pos += 1; }
        }

        private boolean matchStandaloneVndTail() {
            if (startsWithWord("vnd")) { pos += 3; return true; }
            if (pos < n && s.charAt(pos) == 'd' && (pos + 1 >= n || !isLetter(s.charAt(pos + 1)))) {
                pos += 1;
                return true;
            }
            return false;
        }

        private boolean startsWithWord(String word) {
            if (!s.startsWith(word, pos)) return false;
            int after = pos + word.length();
            return after >= n || !isLetter(s.charAt(after));
        }

        /** Matches currency unit like 'k', 'tr', 'm', 'xi' which may be followed by infix digits (1tr5) or multiply 'x' (150kx3). */
        private boolean startsWithUnit(String unit) {
            if (!s.startsWith(unit, pos)) return false;
            int after = pos + unit.length();
            if (after >= n) return true;
            char next = s.charAt(after);
            if (!isLetter(next)) return true;
            return next == 'x' && (after + 1 < n)
                && (isDigit(s.charAt(after + 1)) || s.charAt(after + 1) == '(' || Character.isWhitespace(s.charAt(after + 1)));
        }

        private static boolean isLetter(char c) {
            return (c >= 'a' && c <= 'z');
        }

        private void skipSpaces() {
            while (pos < n && Character.isWhitespace(s.charAt(pos))) pos++;
        }
    }
}

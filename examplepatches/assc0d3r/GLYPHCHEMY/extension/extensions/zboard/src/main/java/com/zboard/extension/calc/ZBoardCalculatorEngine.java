package com.zboard.extension.calc;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Pure-Java, 100% offline dynamic BigDecimal (MathContext.DECIMAL64) arithmetic solver.
 * Zero hardcoding. Supports:
 * - +, -, −, –, *, ×, ·, digit-x-digit, /, ÷, ^ (right-assoc, |exp|<=1000), ², ³, √
 * - (...) with implicit multiplication: 2(3+4), (2+3)(4+5), 2√9
 * - Smart phone-style %: 100+10% -> 110, 100-20% -> 80, 200*18% -> 36, 500/20% -> 2500, 17%5 -> 2
 * - Currency/label prefixes preserved via sourceStartOffset & sourceLength (₹500+18% -> 590)
 * - Chat-safe guards: rejects dates, times, versions, lone numbers, word-joined tokens, phone numbers.
 */
public final class ZBoardCalculatorEngine {
    private static final int MAX_WINDOW = 80;
    private static final int MAX_EXPR_LEN = 64;
    private static final int MAX_DEPTH = 24;
    private static final int OUTPUT_SCALE = 8;
    private static final MathContext MC = MathContext.DECIMAL64;

    private ZBoardCalculatorEngine() {}

    public static final class CalcResult {
        public final String sourceExpression;
        public final int sourceStartOffset;
        public final int sourceLength;
        public final String formattedValue;
        public final BigDecimal value;

        public CalcResult(String sourceExpression, int sourceStartOffset, int sourceLength,
                          String formattedValue, BigDecimal value) {
            this.sourceExpression = sourceExpression;
            this.sourceStartOffset = sourceStartOffset;
            this.sourceLength = sourceLength;
            this.formattedValue = formattedValue;
            this.value = value;
        }
    }

    public static CalcResult evaluateTrailing(String textBeforeCursor) {
        return evaluateTrailing(textBeforeCursor, false);
    }

    public static CalcResult evaluateTrailing(String textBeforeCursor, boolean groupThousands) {
        if (textBeforeCursor == null || textBeforeCursor.isEmpty()) return null;

        int winStart = Math.max(0, textBeforeCursor.length() - MAX_WINDOW);
        String tail = textBeforeCursor.substring(winStart);

        // Trim trailing whitespace and check optional trailing '='
        int end = tail.length();
        while (end > 0 && Character.isWhitespace(tail.charAt(end - 1))) end--;
        if (end == 0) return null;

        boolean hadEquals = false;
        int exprEnd = end;
        if (tail.charAt(exprEnd - 1) == '=') {
            hadEquals = true;
            exprEnd--;
            while (exprEnd > 0 && Character.isWhitespace(tail.charAt(exprEnd - 1))) exprEnd--;
        }
        if (exprEnd == 0) return null;

        // Walk backward over expression characters
        int start = exprEnd;
        while (start > 0 && isExprChar(tail.charAt(start - 1))) {
            start--;
        }
        // Trim leading spaces or stray currency/punctuation inside match
        while (start < exprEnd && (Character.isWhitespace(tail.charAt(start)) || tail.charAt(start) == ',')) {
            start++;
        }
        // If preceded directly by a letter (e.g. "v2+3", "room1+2", "mix2", "next"), guard carefully:
        // Allow "next 2x3" (space before start), reject "v2+3" / "abc-5" (letter directly before start).
        if (start > 0 && Character.isLetter(tail.charAt(start - 1))) {
            return null;
        }

        // Guard against leading lone '+' phone numbers like "+91 9876543210"
        if (start < exprEnd && tail.charAt(start) == '+' && (start == 0 || Character.isWhitespace(tail.charAt(start - 1)))) {
            // Check if there's no real binary op other than the leading '+'
            String check = tail.substring(start + 1, exprEnd);
            if (!hasBinaryOp(check) && !check.contains("√") && !check.contains("²") && !check.contains("³")) {
                return null;
            }
        }

        String rawExpr = tail.substring(start, exprEnd).trim();
        if (rawExpr.isEmpty() || rawExpr.length() > MAX_EXPR_LEN) return null;

        // Chat-safe guards
        if (isDateOrTimeOrVersion(rawExpr)) return null;

        // Normalize Unicode symbols, commas inside numbers, and digit-x-digit multiplication
        String expr = normalize(rawExpr);
        if (expr.isEmpty()) return null;

        // Reject incomplete trailing binary operators
        char last = expr.charAt(expr.length() - 1);
        if (last == '+' || last == '-' || last == '*' || last == '/' || last == '^' || last == '(' || last == '√') {
            return null;
        }

        // Require a real operator, root, or superscript (or postfix % with '=')
        if (!containsMeaningfulOp(expr) && !(hadEquals && expr.endsWith("%"))) {
            return null;
        }

        try {
            Parser p = new Parser(expr);
            BigDecimal result = p.parseExpression();
            p.skipSpaces();
            if (!p.isEnd()) return null;
            if (!p.hadOperator) return null;

            String formatted = formatBigDecimal(result, groupThousands);
            int absStart = winStart + start;
            int absEnd = winStart + end;
            String sourceExpr = hadEquals ? rawExpr + "=" : rawExpr;
            return new CalcResult(sourceExpr, absStart, absEnd - absStart, formatted, result);
        } catch (ArithmeticException | IllegalArgumentException e) {
            return null;
        }
    }

    private static boolean isExprChar(char c) {
        return (c >= '0' && c <= '9')
                || c == '.' || c == ',' || c == '+' || c == '-' || c == '*' || c == '/'
                || c == '^' || c == '%' || c == '(' || c == ')' || c == ' '
                || c == '×' || c == '÷' || c == '−' || c == '–' || c == '·'
                || c == '√' || c == '²' || c == '³' || c == 'x' || c == 'X';
    }

    private static boolean isDateOrTimeOrVersion(String s) {
        // Dates like 22/12/2026 or 2026-12-22
        if (s.matches("\\d{1,4}/\\d{1,2}/\\d{1,4}") || s.matches("\\d{4}-\\d{1,2}-\\d{1,2}")) return true;
        // Times like 21:09
        if (s.contains(":")) return true;
        // Versions/IPs like 1.2.3 or 18.8.3
        if (s.matches("\\d+(\\.\\d+){2,}")) return true;
        return false;
    }

    private static boolean hasBinaryOp(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '+' || c == '-' || c == '*' || c == '/' || c == '×' || c == '÷' || c == '−' || c == '^' || c == '%') {
                return true;
            }
        }
        return false;
    }

    private static boolean containsMeaningfulOp(String expr) {
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '+' || c == '*' || c == '/' || c == '^' || c == '√' || c == '²' || c == '³') {
                return true;
            }
            if (c == '-' && i > 0) {
                char prev = expr.charAt(i - 1);
                if (Character.isDigit(prev) || prev == ')' || prev == '%' || prev == '²' || prev == '³') {
                    return true;
                }
            }
            if (c == '%' && i + 1 < expr.length()) {
                char next = expr.charAt(i + 1);
                if (Character.isDigit(next) || next == '(' || next == '.') {
                    return true;
                }
            }
        }
        // Check implicit multiplication like 2(3+4) or (2+3)(4+5)
        if (expr.contains("(") && expr.contains(")")) return true;
        return false;
    }

    private static String normalize(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == ',') {
                if (i > 0 && i + 1 < raw.length()
                        && Character.isDigit(raw.charAt(i - 1))
                        && Character.isDigit(raw.charAt(i + 1))) {
                    continue;
                }
                return "";
            } else if (c == '×' || c == '·') {
                sb.append('*');
            } else if (c == 'x' || c == 'X') {
                if (i > 0 && i + 1 < raw.length()) {
                    char prev = raw.charAt(i - 1);
                    char next = raw.charAt(i + 1);
                    if ((Character.isDigit(prev) || prev == ')' || prev == ' ')
                            && (Character.isDigit(next) || next == '(' || next == ' ')) {
                        sb.append('*');
                    } else {
                        return "";
                    }
                } else {
                    return "";
                }
            } else if (c == '÷') {
                sb.append('/');
            } else if (c == '−' || c == '–') {
                sb.append('-');
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    private static String formatBigDecimal(BigDecimal value, boolean groupThousands) {
        BigDecimal rounded = value.setScale(OUTPUT_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
        if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        double abs = rounded.abs().doubleValue();
        if (abs >= 1e12 || abs < 1e-6) {
            return rounded.toString();
        }
        if (groupThousands) {
            DecimalFormat df = new DecimalFormat("#,##0.########");
            return df.format(rounded);
        }
        return rounded.toPlainString();
    }

    private static final class Parser {
        private final String s;
        private int pos;
        private int depth;
        boolean hadOperator;

        Parser(String s) { this.s = s; }
        boolean isEnd() { return pos >= s.length(); }
        void skipSpaces() { while (pos < s.length() && s.charAt(pos) == ' ') pos++; }
        char peek() { return pos < s.length() ? s.charAt(pos) : '\0'; }

        BigDecimal parseExpression() {
            if (++depth > MAX_DEPTH) throw new IllegalArgumentException("Max depth exceeded");
            try {
                BigDecimal left = parseTerm().value;
                while (true) {
                    skipSpaces();
                    char c = peek();
                    if (c == '+' || c == '-') {
                        pos++;
                        hadOperator = true;
                        TermResult right = parseTerm();
                        if (right.isPercent) {
                            BigDecimal delta = left.multiply(right.value, MC);
                            left = (c == '+') ? left.add(delta, MC) : left.subtract(delta, MC);
                        } else {
                            left = (c == '+') ? left.add(right.value, MC) : left.subtract(right.value, MC);
                        }
                    } else {
                        break;
                    }
                }
                return left;
            } finally {
                depth--;
            }
        }

        private TermResult parseTerm() {
            FactorResult first = parsePower();
            BigDecimal left = first.value;
            boolean singlePercent = first.isPercent;
            while (true) {
                skipSpaces();
                char c = peek();
                if (c == '*' || c == '/') {
                    pos++;
                    hadOperator = true;
                    singlePercent = false;
                    BigDecimal right = parsePower().value;
                    if (c == '*') {
                        left = left.multiply(right, MC);
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) throw new ArithmeticException("Div by zero");
                        left = left.divide(right, MC);
                    }
                } else if (c == '(' || c == '√') {
                    // Implicit multiplication: 2(3+4), (2+3)(4+5), 2√9
                    hadOperator = true;
                    singlePercent = false;
                    BigDecimal right = parsePower().value;
                    left = left.multiply(right, MC);
                } else if (c == '%') {
                    int saved = pos;
                    pos++;
                    skipSpaces();
                    char next = peek();
                    if (Character.isDigit(next) || next == '(' || next == '.') {
                        hadOperator = true;
                        singlePercent = false;
                        BigDecimal right = parsePower().value;
                        if (right.compareTo(BigDecimal.ZERO) == 0) throw new ArithmeticException("Mod by zero");
                        left = left.remainder(right, MC);
                    } else {
                        pos = saved;
                        break;
                    }
                } else {
                    break;
                }
            }
            return new TermResult(left, singlePercent);
        }

        private FactorResult parsePower() {
            FactorResult base = parseUnary();
            skipSpaces();
            if (peek() == '^') {
                pos++;
                hadOperator = true;
                BigDecimal exp = parsePower().value;
                if (exp.abs().compareTo(BigDecimal.valueOf(1000)) > 0) {
                    throw new ArithmeticException("Exponent too large");
                }
                double d = Math.pow(base.value.doubleValue(), exp.doubleValue());
                if (Double.isNaN(d) || Double.isInfinite(d)) throw new ArithmeticException("Invalid power");
                return new FactorResult(BigDecimal.valueOf(d), false);
            }
            return base;
        }

        private FactorResult parseUnary() {
            skipSpaces();
            char c = peek();
            if (c == '+') { pos++; return parseUnary(); }
            if (c == '-') {
                pos++;
                FactorResult inner = parseUnary();
                return new FactorResult(inner.value.negate(), inner.isPercent);
            }
            if (c == '√') {
                pos++;
                hadOperator = true;
                FactorResult inner = parseUnary();
                if (inner.value.compareTo(BigDecimal.ZERO) < 0) throw new ArithmeticException("Negative sqrt");
                double d = Math.sqrt(inner.value.doubleValue());
                return new FactorResult(BigDecimal.valueOf(d), false);
            }
            return parsePrimary();
        }

        private FactorResult parsePrimary() {
            skipSpaces();
            BigDecimal value;
            if (peek() == '(') {
                pos++;
                value = parseExpression();
                skipSpaces();
                if (peek() != ')') throw new IllegalArgumentException("Missing ')'");
                pos++;
            } else {
                value = parseNumber();
            }

            boolean isPercent = false;
            while (true) {
                skipSpaces();
                char next = peek();
                if (next == '²') {
                    pos++;
                    hadOperator = true;
                    value = value.multiply(value, MC);
                } else if (next == '³') {
                    pos++;
                    hadOperator = true;
                    value = value.multiply(value, MC).multiply(value, MC);
                } else if (next == '%') {
                    int saved = pos;
                    pos++;
                    skipSpaces();
                    char after = peek();
                    if (Character.isDigit(after) || after == '(' || after == '.') {
                        pos = saved;
                        break;
                    }
                    hadOperator = true;
                    isPercent = true;
                    value = value.divide(BigDecimal.valueOf(100), MC);
                    break;
                } else {
                    break;
                }
            }
            return new FactorResult(value, isPercent);
        }

        private BigDecimal parseNumber() {
            skipSpaces();
            int start = pos;
            boolean dot = false;
            while (!isEnd()) {
                char c = s.charAt(pos);
                if (Character.isDigit(c)) pos++;
                else if (c == '.' && !dot) { dot = true; pos++; }
                else break;
            }
            if (pos == start) throw new IllegalArgumentException("Expected number");
            return new BigDecimal(s.substring(start, pos));
        }
    }

    private static final class FactorResult {
        final BigDecimal value;
        final boolean isPercent;
        FactorResult(BigDecimal value, boolean isPercent) {
            this.value = value;
            this.isPercent = isPercent;
        }
    }

    private static final class TermResult {
        final BigDecimal value;
        final boolean isPercent;
        TermResult(BigDecimal value, boolean isPercent) {
            this.value = value;
            this.isPercent = isPercent;
        }
    }
}

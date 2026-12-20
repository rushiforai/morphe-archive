package dev.jason.gboardpatches.extension.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** Small, deterministic arithmetic parser used by the keyboard calculator. */
public final class GboardCalculatorEngine {
    static final int MAX_EXPRESSION_LENGTH = 128, MAX_BINARY_OPERATIONS = 63, MAX_POWER_EXPONENT = 1000;
    private static final int MAX_PARENTHESES_DEPTH = 16, MAX_RESULT_EXPONENT = 3000;
    private static final MathContext MATH_CONTEXT = new MathContext(16, RoundingMode.HALF_EVEN),
            DOUBLE_POW_CONTEXT = new MathContext(14, RoundingMode.HALF_EVEN);
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100), MAX_POWER_EXPONENT_BD = BigDecimal.valueOf(MAX_POWER_EXPONENT);

    private GboardCalculatorEngine() {}

    public static Evaluation evaluate(String rawExpression) {
        if (rawExpression != null && rawExpression.length() > MAX_EXPRESSION_LENGTH) return Evaluation.error("Expression is too long");
        String expr = normalize(rawExpression);
        if (expr.isEmpty()) return Evaluation.empty();
        try {
            Parser p = new Parser(expr); BigDecimal val = p.parseExpression(); p.skipSpaces();
            if (!p.isAtEnd()) return Evaluation.error("Unexpected character");
            BigDecimal norm = checkMagnitude(val).round(MATH_CONTEXT).stripTrailingZeros();
            return Evaluation.valid(norm.compareTo(BigDecimal.ZERO) == 0 ? "0" : norm.toPlainString());
        } catch (ParseFailure f) { return f.incomplete ? Evaluation.incomplete() : Evaluation.error(f.getMessage()); }
        catch (DivideByZeroException f) { return Evaluation.error("Cannot divide by zero"); }
        catch (ArithmeticException f) { String m = f.getMessage(); return Evaluation.error(m != null && !m.isEmpty() ? m : "Arithmetic overflow or domain error"); }
    }

    private static String normalize(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim(); if (trimmed.isEmpty()) return "";
        StringBuilder out = new StringBuilder(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c >= '\u09e6' && c <= '\u09ef') out.append((char) ('0' + (c - '\u09e6')));
            else { int idx = "\u2212\u00d7\u00f7\uff08\uff09\uff05".indexOf(c); out.append(idx >= 0 ? "-*/()%".charAt(idx) : c); }
        }
        return out.toString();
    }

    private static BigDecimal checkMagnitude(BigDecimal value) {
        if (value.signum() == 0) return BigDecimal.ZERO;
        BigDecimal norm = value.round(MATH_CONTEXT).stripTrailingZeros();
        if (Math.abs((long) norm.precision() - (long) norm.scale() - 1L) > MAX_RESULT_EXPONENT) throw new ArithmeticException("Result out of range");
        return norm;
    }

    private static BigDecimal pow(BigDecimal base, BigDecimal exponent) {
        if (exponent.abs().compareTo(MAX_POWER_EXPONENT_BD) > 0) throw new ArithmeticException("Exponent out of range");
        BigDecimal strippedExp = exponent.stripTrailingZeros();
        if (strippedExp.scale() <= 0) {
            int expInt = strippedExp.intValueExact();
            if (base.signum() == 0) { if (expInt < 0) throw new DivideByZeroException(); return expInt == 0 ? BigDecimal.ONE : BigDecimal.ZERO; }
            if (expInt == 0) return BigDecimal.ONE;
            BigDecimal nb = base.stripTrailingZeros(); long be = (long) nb.precision() - (long) nb.scale() - 1L;
            if (nb.abs().compareTo(BigDecimal.TEN) >= 0 && Math.abs(be) * Math.abs((long) expInt) > MAX_RESULT_EXPONENT + 10L) throw new ArithmeticException("Result out of range");
            return checkMagnitude(base.pow(expInt, MATH_CONTEXT));
        }
        int baseSign = base.signum();
        if (baseSign < 0) throw new ArithmeticException("Invalid power domain");
        if (baseSign == 0) { if (exponent.signum() < 0) throw new DivideByZeroException(); return BigDecimal.ZERO; }
        double bd = base.doubleValue(), ed = exponent.doubleValue();
        if (!Double.isFinite(bd) || !Double.isFinite(ed) || bd == 0.0) throw new ArithmeticException("Result out of range");
        double powered = Math.pow(bd, ed);
        if (Double.isNaN(powered)) throw new ArithmeticException("Invalid power domain");
        if (Double.isInfinite(powered) || powered == 0.0) throw new ArithmeticException("Result out of range");
        return checkMagnitude(BigDecimal.valueOf(powered).round(DOUBLE_POW_CONTEXT));
    }

    public enum Status { EMPTY, INCOMPLETE, VALID, ERROR }

    public static final class Evaluation {
        private final Status status; private final String result, message;
        private Evaluation(Status status, String result, String message) { this.status = status; this.result = result; this.message = message; }
        public Status getStatus() { return status; }
        public String getResult() { return result; }
        public String getMessage() { return message; }
        public boolean isValid() { return status == Status.VALID; }
        private static Evaluation empty() { return new Evaluation(Status.EMPTY, "", ""); }
        private static Evaluation incomplete() { return new Evaluation(Status.INCOMPLETE, "", ""); }
        private static Evaluation valid(String r) { return new Evaluation(Status.VALID, r, ""); }
        private static Evaluation error(String m) { return new Evaluation(Status.ERROR, "", m == null ? "Invalid expression" : m); }
    }

    private static final class ParsedValue {
        final BigDecimal value; final boolean relativePercent, endedWithParen;
        ParsedValue(BigDecimal value, boolean relPct, boolean endedParen) { this.value = value; this.relativePercent = relPct; this.endedWithParen = endedParen; }
    }

    private static final class Parser {
        private final String expression; private int index, depth, binaryOperations;
        private Parser(String expression) { this.expression = expression; }

        private BigDecimal parseExpression() throws ParseFailure {
            BigDecimal value = parseTerm().value;
            while (true) {
                skipSpaces(); boolean plus = consume('+');
                if (!plus && !consume('-')) return value;
                recordBinaryOperation(); ParsedValue r = parseTerm();
                BigDecimal delta = r.relativePercent ? checkMagnitude(value.multiply(r.value, MATH_CONTEXT)) : r.value;
                value = checkMagnitude(plus ? value.add(delta, MATH_CONTEXT) : value.subtract(delta, MATH_CONTEXT));
            }
        }

        private ParsedValue parseTerm() throws ParseFailure {
            ParsedValue left = parseUnary(); BigDecimal value = left.value;
            boolean relPct = left.relativePercent, endedParen = left.endedWithParen;
            while (true) {
                int before = index; skipSpaces(); boolean hadSpace = index > before;
                if (consume('*')) {
                    recordBinaryOperation(); ParsedValue r = parseUnary();
                    value = checkMagnitude(value.multiply(r.value, MATH_CONTEXT)); relPct = false; endedParen = r.endedWithParen;
                } else if (consume('/')) {
                    recordBinaryOperation(); ParsedValue r = parseUnary();
                    if (r.value.compareTo(BigDecimal.ZERO) == 0) throw new DivideByZeroException();
                    value = checkMagnitude(value.divide(r.value, MATH_CONTEXT)); relPct = false; endedParen = r.endedWithParen;
                } else if (!isAtEnd() && (expression.charAt(index) == '('
                        || (endedParen && !hadSpace && ((expression.charAt(index) >= '0' && expression.charAt(index) <= '9') || expression.charAt(index) == '.')))) {
                    recordBinaryOperation(); ParsedValue r = parsePower();
                    value = checkMagnitude(value.multiply(r.value, MATH_CONTEXT)); relPct = false; endedParen = r.endedWithParen;
                } else return new ParsedValue(value, relPct, endedParen);
            }
        }

        private ParsedValue parseUnary() throws ParseFailure {
            skipSpaces(); boolean neg = false;
            while (true) { if (consume('+')) skipSpaces(); else if (consume('-')) { neg = !neg; skipSpaces(); } else break; }
            ParsedValue power = parsePower();
            return !neg ? power : new ParsedValue(power.value.negate(MATH_CONTEXT), power.relativePercent, power.endedWithParen);
        }

        private ParsedValue parsePower() throws ParseFailure {
            ParsedValue base = parsePostfix(); int saved = index; skipSpaces();
            if (consume('^')) { recordBinaryOperation(); ParsedValue exp = parseUnary(); return new ParsedValue(pow(base.value, exp.value), false, exp.endedWithParen); }
            index = saved; return base;
        }

        private ParsedValue parsePostfix() throws ParseFailure {
            ParsedValue primary = parsePrimary(); BigDecimal value = primary.value; boolean hasPct = false, endedParen = primary.endedWithParen;
            while (true) {
                int saved = index; skipSpaces();
                if (consume('%')) { value = checkMagnitude(value.divide(ONE_HUNDRED, MATH_CONTEXT)); hasPct = true; endedParen = false; }
                else { index = saved; break; }
            }
            return new ParsedValue(value, hasPct, endedParen);
        }

        private ParsedValue parsePrimary() throws ParseFailure {
            skipSpaces(); if (isAtEnd()) throw ParseFailure.incomplete();
            if (consume('(')) {
                if (++depth > MAX_PARENTHESES_DEPTH) throw ParseFailure.invalid("Too many parentheses");
                BigDecimal val = parseExpression(); skipSpaces();
                if (!consume(')')) throw isAtEnd() ? ParseFailure.incomplete() : ParseFailure.invalid("Missing closing parenthesis");
                depth--; return new ParsedValue(val, false, true);
            }
            return new ParsedValue(parseNumber(), false, false);
        }

        private BigDecimal parseNumber() throws ParseFailure {
            int start = index, curGroup = 0, firstGroup = -1, midGroups = 0;
            boolean decimal = false, comma = false, digit = false, allTwo = true, allThree = true; StringBuilder clean = null;
            while (!isAtEnd()) {
                char v = expression.charAt(index);
                if (v >= '0' && v <= '9') { digit = true; curGroup++; if (clean != null) clean.append(v); index++; }
                else if (v == ',' && !decimal) {
                    if (curGroup == 0) throw ParseFailure.invalid("Invalid comma grouping");
                    if (!comma) {
                        firstGroup = curGroup; if (firstGroup > 3) throw ParseFailure.invalid("Invalid comma grouping");
                        clean = new StringBuilder(16).append(expression, start, index); comma = true;
                    } else {
                        midGroups++; if (curGroup != 2) allTwo = false; if (curGroup != 3) allThree = false;
                        if (!allTwo && !allThree) throw ParseFailure.invalid("Invalid comma grouping");
                    }
                    curGroup = 0; index++;
                } else if (v == '.' && !decimal) {
                    if (comma) validateFinalCommaGroup(firstGroup, curGroup, midGroups, allTwo, allThree);
                    decimal = true; if (clean != null) clean.append(v); index++;
                } else break;
            }
            if (!digit) throw ParseFailure.invalid("Number expected");
            if (comma && !decimal) validateFinalCommaGroup(firstGroup, curGroup, midGroups, allTwo, allThree);
            try { return new BigDecimal(clean != null ? clean.toString() : expression.substring(start, index), MATH_CONTEXT); }
            catch (NumberFormatException f) { throw ParseFailure.invalid("Invalid number"); }
        }

        private static void validateFinalCommaGroup(int first, int last, int mid, boolean allTwo, boolean allThree) throws ParseFailure {
            if (last != 3 || (mid > 0 && !(allThree && first >= 1 && first <= 3) && !(allTwo && first >= 1 && first <= 2))) {
                throw ParseFailure.invalid("Invalid comma grouping");
            }
        }

        private void recordBinaryOperation() throws ParseFailure { if (++binaryOperations > MAX_BINARY_OPERATIONS) throw ParseFailure.invalid("Too many operations"); }
        private boolean consume(char expected) { if (!isAtEnd() && expression.charAt(index) == expected) { index++; return true; } return false; }
        private void skipSpaces() { while (!isAtEnd() && Character.isWhitespace(expression.charAt(index))) index++; }
        private boolean isAtEnd() { return index >= expression.length(); }
    }

    private static final class DivideByZeroException extends ArithmeticException { DivideByZeroException() { super("Cannot divide by zero"); } }
    private static final class ParseFailure extends Exception {
        final boolean incomplete;
        private ParseFailure(String m, boolean inc) { super(m); incomplete = inc; }
        static ParseFailure incomplete() { return new ParseFailure("", true); }
        static ParseFailure invalid(String m) { return new ParseFailure(m, false); }
    }
}

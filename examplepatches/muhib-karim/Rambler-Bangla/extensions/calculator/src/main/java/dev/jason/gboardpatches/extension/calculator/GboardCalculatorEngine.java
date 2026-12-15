package dev.jason.gboardpatches.extension.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** Small, deterministic arithmetic parser used by the keyboard calculator. */
public final class GboardCalculatorEngine {
    static final int MAX_EXPRESSION_LENGTH = 128;
    static final int MAX_BINARY_OPERATIONS = 63;
    static final int MAX_POWER_EXPONENT = 1000;
    private static final int MAX_PARENTHESES_DEPTH = 16;
    private static final int MAX_RESULT_EXPONENT = 3000;
    private static final MathContext MATH_CONTEXT =
            new MathContext(16, RoundingMode.HALF_EVEN);
    private static final MathContext DOUBLE_POW_CONTEXT =
            new MathContext(14, RoundingMode.HALF_EVEN);
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal MAX_POWER_EXPONENT_BD = BigDecimal.valueOf(MAX_POWER_EXPONENT);

    private GboardCalculatorEngine() {
    }

    public static Evaluation evaluate(String rawExpression) {
        if (rawExpression != null && rawExpression.length() > MAX_EXPRESSION_LENGTH) {
            return Evaluation.error("Expression is too long");
        }
        String expression = normalize(rawExpression);
        if (expression.isEmpty()) {
            return Evaluation.empty();
        }
        try {
            Parser parser = new Parser(expression);
            BigDecimal value = parser.parseExpression();
            parser.skipSpaces();
            if (!parser.isAtEnd()) {
                return Evaluation.error("Unexpected character");
            }
            return Evaluation.valid(format(checkMagnitude(value)));
        } catch (ParseFailure failure) {
            return failure.incomplete
                    ? Evaluation.incomplete()
                    : Evaluation.error(failure.getMessage());
        } catch (DivideByZeroException failure) {
            return Evaluation.error("Cannot divide by zero");
        } catch (ArithmeticException failure) {
            String message = failure.getMessage();
            return Evaluation.error(
                    message != null && !message.isEmpty()
                            ? message
                            : "Arithmetic overflow or domain error");
        }
    }

    private static String normalize(String rawExpression) {
        if (rawExpression == null) {
            return "";
        }
        String trimmed = rawExpression.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        StringBuilder normalized = new StringBuilder(trimmed.length());
        for (int index = 0; index < trimmed.length(); index++) {
            char c = trimmed.charAt(index);
            if (c >= '\u09e6' && c <= '\u09ef') {
                normalized.append((char) ('0' + (c - '\u09e6')));
            } else {
                switch (c) {
                    case '\u2212':
                        normalized.append('-');
                        break;
                    case '\u00d7':
                        normalized.append('*');
                        break;
                    case '\u00f7':
                        normalized.append('/');
                        break;
                    case '\uff08':
                        normalized.append('(');
                        break;
                    case '\uff09':
                        normalized.append(')');
                        break;
                    case '\uff05':
                        normalized.append('%');
                        break;
                    default:
                        normalized.append(c);
                        break;
                }
            }
        }
        return normalized.toString();
    }

    private static BigDecimal checkMagnitude(BigDecimal value) {
        if (value.signum() == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal normalized = value.round(MATH_CONTEXT).stripTrailingZeros();
        long exponent = (long) normalized.precision() - (long) normalized.scale() - 1L;
        if (Math.abs(exponent) > MAX_RESULT_EXPONENT) {
            throw new ArithmeticException("Result out of range");
        }
        return normalized;
    }

    private static BigDecimal pow(BigDecimal base, BigDecimal exponent) {
        if (exponent.abs().compareTo(MAX_POWER_EXPONENT_BD) > 0) {
            throw new ArithmeticException("Exponent out of range");
        }
        BigDecimal strippedExp = exponent.stripTrailingZeros();
        if (strippedExp.scale() <= 0) {
            int expInt = strippedExp.intValueExact();
            if (base.signum() == 0) {
                if (expInt < 0) {
                    throw new DivideByZeroException();
                }
                return expInt == 0 ? BigDecimal.ONE : BigDecimal.ZERO;
            }
            if (expInt == 0) {
                return BigDecimal.ONE;
            }
            BigDecimal normBase = base.stripTrailingZeros();
            long baseExp = (long) normBase.precision() - (long) normBase.scale() - 1L;
            if (normBase.abs().compareTo(BigDecimal.TEN) >= 0
                    && Math.abs(baseExp) * Math.abs((long) expInt) > MAX_RESULT_EXPONENT + 10L) {
                throw new ArithmeticException("Result out of range");
            }
            return checkMagnitude(base.pow(expInt, MATH_CONTEXT));
        }
        int baseSign = base.signum();
        if (baseSign < 0) {
            throw new ArithmeticException("Invalid power domain");
        }
        if (baseSign == 0) {
            if (exponent.signum() < 0) {
                throw new DivideByZeroException();
            }
            return BigDecimal.ZERO;
        }
        double baseDouble = base.doubleValue();
        double expDouble = exponent.doubleValue();
        if (!Double.isFinite(baseDouble)
                || !Double.isFinite(expDouble)
                || (baseSign > 0 && baseDouble == 0.0)) {
            throw new ArithmeticException("Result out of range");
        }
        double powered = Math.pow(baseDouble, expDouble);
        if (Double.isNaN(powered)) {
            throw new ArithmeticException("Invalid power domain");
        }
        if (Double.isInfinite(powered) || (baseSign > 0 && powered == 0.0)) {
            throw new ArithmeticException("Result out of range");
        }
        return checkMagnitude(BigDecimal.valueOf(powered).round(DOUBLE_POW_CONTEXT));
    }

    private static String format(BigDecimal value) {
        BigDecimal normalized = value.round(MATH_CONTEXT).stripTrailingZeros();
        if (normalized.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return normalized.toPlainString();
    }

    public enum Status {
        EMPTY,
        INCOMPLETE,
        VALID,
        ERROR
    }

    public static final class Evaluation {
        private final Status status;
        private final String result;
        private final String message;

        private Evaluation(Status status, String result, String message) {
            this.status = status;
            this.result = result;
            this.message = message;
        }

        public Status getStatus() {
            return status;
        }

        public String getResult() {
            return result;
        }

        public String getMessage() {
            return message;
        }

        public boolean isValid() {
            return status == Status.VALID;
        }

        private static Evaluation empty() {
            return new Evaluation(Status.EMPTY, "", "");
        }

        private static Evaluation incomplete() {
            return new Evaluation(Status.INCOMPLETE, "", "");
        }

        private static Evaluation valid(String result) {
            return new Evaluation(Status.VALID, result, "");
        }

        private static Evaluation error(String message) {
            return new Evaluation(Status.ERROR, "",
                    message == null ? "Invalid expression" : message);
        }
    }

    private static final class ParsedValue {
        private final BigDecimal value;
        private final boolean relativePercent;
        private final boolean endedWithParen;

        private ParsedValue(BigDecimal value, boolean relativePercent, boolean endedWithParen) {
            this.value = value;
            this.relativePercent = relativePercent;
            this.endedWithParen = endedWithParen;
        }
    }

    private static final class Parser {
        private final String expression;
        private int index;
        private int depth;
        private int binaryOperations;

        private Parser(String expression) {
            this.expression = expression;
        }

        private BigDecimal parseExpression() throws ParseFailure {
            BigDecimal value = parseTerm().value;
            while (true) {
                skipSpaces();
                if (consume('+')) {
                    recordBinaryOperation();
                    ParsedValue right = parseTerm();
                    BigDecimal delta = right.relativePercent
                            ? checkMagnitude(value.multiply(right.value, MATH_CONTEXT))
                            : right.value;
                    value = checkMagnitude(value.add(delta, MATH_CONTEXT));
                } else if (consume('-')) {
                    recordBinaryOperation();
                    ParsedValue right = parseTerm();
                    BigDecimal delta = right.relativePercent
                            ? checkMagnitude(value.multiply(right.value, MATH_CONTEXT))
                            : right.value;
                    value = checkMagnitude(value.subtract(delta, MATH_CONTEXT));
                } else {
                    return value;
                }
            }
        }

        private ParsedValue parseTerm() throws ParseFailure {
            ParsedValue left = parseUnary();
            BigDecimal value = left.value;
            boolean relativePercent = left.relativePercent;
            boolean endedWithParen = left.endedWithParen;
            while (true) {
                int beforeSpaces = index;
                skipSpaces();
                boolean hadSpace = index > beforeSpaces;
                if (consume('*')) {
                    recordBinaryOperation();
                    ParsedValue right = parseUnary();
                    value = checkMagnitude(value.multiply(right.value, MATH_CONTEXT));
                    relativePercent = false;
                    endedWithParen = right.endedWithParen;
                } else if (consume('/')) {
                    recordBinaryOperation();
                    ParsedValue right = parseUnary();
                    if (right.value.compareTo(BigDecimal.ZERO) == 0) {
                        throw new DivideByZeroException();
                    }
                    value = checkMagnitude(value.divide(right.value, MATH_CONTEXT));
                    relativePercent = false;
                    endedWithParen = right.endedWithParen;
                } else if (startsImplicitMultiplication(endedWithParen, hadSpace)) {
                    recordBinaryOperation();
                    ParsedValue right = parsePower();
                    value = checkMagnitude(value.multiply(right.value, MATH_CONTEXT));
                    relativePercent = false;
                    endedWithParen = right.endedWithParen;
                } else {
                    return new ParsedValue(value, relativePercent, endedWithParen);
                }
            }
        }

        private boolean startsImplicitMultiplication(
                boolean prevEndedWithParen, boolean hadSpace) {
            if (isAtEnd()) {
                return false;
            }
            char next = expression.charAt(index);
            if (next == '(') {
                return true;
            }
            return prevEndedWithParen && !hadSpace
                    && (isAsciiDigit(next) || next == '.');
        }

        private ParsedValue parseUnary() throws ParseFailure {
            skipSpaces();
            boolean negative = false;
            while (true) {
                if (consume('+')) {
                    skipSpaces();
                } else if (consume('-')) {
                    negative = !negative;
                    skipSpaces();
                } else {
                    break;
                }
            }
            ParsedValue power = parsePower();
            if (!negative) {
                return power;
            }
            return new ParsedValue(
                    power.value.negate(MATH_CONTEXT),
                    power.relativePercent,
                    power.endedWithParen);
        }

        private ParsedValue parsePower() throws ParseFailure {
            ParsedValue base = parsePostfix();
            int saved = index;
            skipSpaces();
            if (consume('^')) {
                recordBinaryOperation();
                ParsedValue exponent = parseUnary();
                BigDecimal powered = pow(base.value, exponent.value);
                return new ParsedValue(powered, false, exponent.endedWithParen);
            }
            index = saved;
            return base;
        }

        private ParsedValue parsePostfix() throws ParseFailure {
            ParsedValue primary = parsePrimary();
            BigDecimal value = primary.value;
            boolean hasPercent = false;
            boolean endedWithParen = primary.endedWithParen;
            while (true) {
                int saved = index;
                skipSpaces();
                if (consume('%')) {
                    value = checkMagnitude(value.divide(ONE_HUNDRED, MATH_CONTEXT));
                    hasPercent = true;
                    endedWithParen = false;
                } else {
                    index = saved;
                    break;
                }
            }
            return new ParsedValue(value, hasPercent, endedWithParen);
        }

        private ParsedValue parsePrimary() throws ParseFailure {
            skipSpaces();
            if (isAtEnd()) {
                throw ParseFailure.incomplete();
            }
            if (consume('(')) {
                depth++;
                if (depth > MAX_PARENTHESES_DEPTH) {
                    throw ParseFailure.invalid("Too many parentheses");
                }
                BigDecimal value = parseExpression();
                skipSpaces();
                if (!consume(')')) {
                    throw isAtEnd()
                            ? ParseFailure.incomplete()
                            : ParseFailure.invalid("Missing closing parenthesis");
                }
                depth--;
                return new ParsedValue(value, false, true);
            }
            return new ParsedValue(parseNumber(), false, false);
        }

        private BigDecimal parseNumber() throws ParseFailure {
            int start = index;
            boolean decimalSeen = false;
            boolean commaSeen = false;
            boolean digitSeen = false;
            int currentGroupDigits = 0;
            int firstGroupDigits = -1;
            int intermediateGroupCount = 0;
            boolean intermediateAllTwo = true;
            boolean intermediateAllThree = true;
            StringBuilder clean = null;

            while (!isAtEnd()) {
                char value = expression.charAt(index);
                if (isAsciiDigit(value)) {
                    digitSeen = true;
                    currentGroupDigits++;
                    if (clean != null) {
                        clean.append(value);
                    }
                    index++;
                } else if (value == ',' && !decimalSeen) {
                    if (currentGroupDigits == 0) {
                        throw ParseFailure.invalid("Invalid comma grouping");
                    }
                    if (!commaSeen) {
                        firstGroupDigits = currentGroupDigits;
                        if (firstGroupDigits > 3) {
                            throw ParseFailure.invalid("Invalid comma grouping");
                        }
                        clean = new StringBuilder(16);
                        clean.append(expression, start, index);
                        commaSeen = true;
                    } else {
                        intermediateGroupCount++;
                        if (currentGroupDigits != 2) {
                            intermediateAllTwo = false;
                        }
                        if (currentGroupDigits != 3) {
                            intermediateAllThree = false;
                        }
                        if (!intermediateAllTwo && !intermediateAllThree) {
                            throw ParseFailure.invalid("Invalid comma grouping");
                        }
                    }
                    currentGroupDigits = 0;
                    index++;
                } else if (value == '.' && !decimalSeen) {
                    if (commaSeen) {
                        validateFinalCommaGroup(
                                firstGroupDigits, currentGroupDigits,
                                intermediateGroupCount, intermediateAllTwo, intermediateAllThree);
                    }
                    decimalSeen = true;
                    if (clean != null) {
                        clean.append(value);
                    }
                    index++;
                } else {
                    break;
                }
            }
            if (!digitSeen) {
                throw ParseFailure.invalid("Number expected");
            }
            if (commaSeen && !decimalSeen) {
                validateFinalCommaGroup(
                        firstGroupDigits, currentGroupDigits,
                        intermediateGroupCount, intermediateAllTwo, intermediateAllThree);
            }
            String token = clean != null
                    ? clean.toString()
                    : expression.substring(start, index);
            try {
                return new BigDecimal(token, MATH_CONTEXT);
            } catch (NumberFormatException failure) {
                throw ParseFailure.invalid("Invalid number");
            }
        }

        private static void validateFinalCommaGroup(
                int firstGroupDigits,
                int finalGroupDigits,
                int intermediateGroupCount,
                boolean intermediateAllTwo,
                boolean intermediateAllThree) throws ParseFailure {
            if (finalGroupDigits != 3) {
                throw ParseFailure.invalid("Invalid comma grouping");
            }
            if (intermediateGroupCount > 0) {
                boolean validWestern =
                        intermediateAllThree && firstGroupDigits >= 1 && firstGroupDigits <= 3;
                boolean validSouthAsian =
                        intermediateAllTwo && firstGroupDigits >= 1 && firstGroupDigits <= 2;
                if (!validWestern && !validSouthAsian) {
                    throw ParseFailure.invalid("Invalid comma grouping");
                }
            }
        }

        private void recordBinaryOperation() throws ParseFailure {
            binaryOperations++;
            if (binaryOperations > MAX_BINARY_OPERATIONS) {
                throw ParseFailure.invalid("Too many operations");
            }
        }

        private boolean consume(char expected) {
            if (!isAtEnd() && expression.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private void skipSpaces() {
            while (!isAtEnd() && Character.isWhitespace(expression.charAt(index))) {
                index++;
            }
        }

        private static boolean isAsciiDigit(char value) {
            return value >= '0' && value <= '9';
        }

        private boolean isAtEnd() {
            return index >= expression.length();
        }
    }

    private static final class DivideByZeroException extends ArithmeticException {
        private DivideByZeroException() {
            super("Cannot divide by zero");
        }
    }

    private static final class ParseFailure extends Exception {
        private final boolean incomplete;

        private ParseFailure(String message, boolean incomplete) {
            super(message);
            this.incomplete = incomplete;
        }

        private static ParseFailure incomplete() {
            return new ParseFailure("", true);
        }

        private static ParseFailure invalid(String message) {
            return new ParseFailure(message, false);
        }
    }
}

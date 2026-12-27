package dev.jason.gboardpatches.extension.vietextras;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds a complete arithmetic expression immediately before the editor cursor. From the Simple
 * Calculator of jasonwu1994's Gboard-patches (GPLv3), but dates and phone numbers are left alone,
 * and 250.000 is a quarter of a million, as it is written in Vietnam.
 */
final class CalcSuggestion {
    private static final int MAX_FRACTION_DIGITS = 3;
    private static final int SCIENTIFIC_EXPONENT_THRESHOLD = 12;

    private CalcSuggestion() {
    }

    public static Candidate fromTextBeforeCursor(CharSequence textBeforeCursor) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) {
            return null;
        }
        int originalEnd = textBeforeCursor.length();
        int end = originalEnd;
        int trailingSpaceCount = 0;
        while (end > 0 && Character.isWhitespace(textBeforeCursor.charAt(end - 1))) {
            if (textBeforeCursor.charAt(end - 1) != ' ') {
                return null;
            }
            trailingSpaceCount++;
            end--;
        }
        if (trailingSpaceCount > 1) {
            return null;
        }
        boolean asked = end > 0 && isEquals(textBeforeCursor.charAt(end - 1));
        if (asked) {
            end--;
        }
        int start = end;
        int lowerBound = Math.max(
                0, end - CalcEngine.MAX_EXPRESSION_LENGTH);
        while (start > lowerBound && isExpressionCharacter(textBeforeCursor.charAt(start - 1))) {
            start--;
        }
        if (start == lowerBound && lowerBound > 0
                && isExpressionCharacter(textBeforeCursor.charAt(lowerBound - 1))) {
            return null;
        }
        while (start < end && (Character.isWhitespace(textBeforeCursor.charAt(start))
                || ",.".indexOf(textBeforeCursor.charAt(start)) >= 0)) {
            start++;
        }
        if (start >= end
                || originalEnd - start > CalcEngine.MAX_EXPRESSION_LENGTH
                || hasInvalidWhitespace(textBeforeCursor, start, originalEnd)) {
            return null;
        }
        String expression = textBeforeCursor.subSequence(start, end).toString();
        // "x2+3" and "8:30+5" are no sums, and "26/12" or "0901-234-567" only with "=" at the end.
        if (start > 0 && isPartOfWord(textBeforeCursor.charAt(start - 1))
                || !asked && !hasPlainOperator(expression)) {
            return null;
        }
        if (!hasAtLeastTwoNumbers(expression)) {
            return null;
        }
        StringBuilder plain = new StringBuilder();
        int style = readNumbers(expression, plain);
        if (style < 0) {
            return null;
        }
        CalcEngine.Evaluation evaluation = CalcEngine.evaluate(plain.toString());
        if (!evaluation.isValid()) {
            return null;
        }
        String result = writeNumber(formatSuggestionResult(evaluation.getResult()), style);
        return result.isEmpty()
                ? null
                : new Candidate(expression, result, originalEnd - start);
    }

    private static boolean hasInvalidWhitespace(CharSequence value, int start, int end) {
        boolean previousWasSpace = false;
        for (int index = start; index < end; index++) {
            char current = value.charAt(index);
            if (Character.isWhitespace(current) && current != ' ') {
                return true;
            }
            boolean currentIsSpace = current == ' ';
            if (currentIsSpace && previousWasSpace) {
                return true;
            }
            previousWasSpace = currentIsSpace;
        }
        return false;
    }

    private static boolean isEquals(char value) {
        return value == '=' || value == '\uff1d';
    }

    private static boolean isLineBreak(char value) {
        return value == '\n'
                || value == '\r'
                || value == '\u0085'
                || value == '\u2028'
                || value == '\u2029';
    }

    private static boolean isExpressionCharacter(char value) {
        return Character.isDigit(value)
                || (Character.isWhitespace(value) && !isLineBreak(value))
                || value == '.'
                || value == ','
                || value == '+'
                || value == '-'
                || value == '*'
                || value == '/'
                || value == '\u2212'
                || value == '\u00d7'
                || value == '\u00f7'
                || value == '('
                || value == ')'
                || value == '\uff08'
                || value == '\uff09';
    }

    private static final Pattern NUMBER = Pattern.compile("[0-9.,]+");
    private static final int DECIMAL_COMMA = 1;
    private static final int GROUPS = 2;

    /** Writes all numbers the way the engine reads them. The style they had, or -1. */
    private static int readNumbers(String expression, StringBuilder plain) {
        int style = 0;
        int done = 0;
        Matcher numbers = NUMBER.matcher(expression);
        while (numbers.find()) {
            String number = numbers.group();
            plain.append(expression, done, numbers.start());
            done = numbers.end();
            if (number.matches("\\d{1,3}(\\.\\d{3})+(,\\d+)?")) {
                style |= GROUPS | DECIMAL_COMMA;
                plain.append(number.replace(".", "").replace(',', '.'));
            } else if (number.matches("\\d{1,3}(,\\d{3}){2,}(\\.\\d+)?")) {
                style |= GROUPS;
                plain.append(number.replace(",", ""));
            } else if (number.matches("\\d+,\\d+")) {
                style |= DECIMAL_COMMA;
                plain.append(number.replace(',', '.'));
            } else if (number.matches("\\d+(\\.\\d*)?|\\.\\d+")) {
                plain.append(number);
            } else {
                return -1;
            }
        }
        plain.append(expression.substring(done));
        return style;
    }

    private static String writeNumber(String result, int style) {
        if (style == 0 || !result.matches("-?\\d+(\\.\\d+)?")) {
            return result;
        }
        int point = result.indexOf('.');
        StringBuilder whole = new StringBuilder(point < 0 ? result : result.substring(0, point));
        boolean comma = (style & DECIMAL_COMMA) != 0;
        if ((style & GROUPS) != 0) {
            int first = whole.charAt(0) == '-' ? 1 : 0;
            for (int at = whole.length() - 3; at > first; at -= 3) {
                whole.insert(at, comma ? '.' : ',');
            }
        }
        return point < 0 ? whole.toString()
                : whole.append(comma ? ',' : '.').append(result.substring(point + 1)).toString();
    }

    private static boolean isPartOfWord(char value) {
        return Character.isLetter(value) || ":_@#$%".indexOf(value) >= 0;
    }

    private static boolean hasPlainOperator(String expression) {
        for (int index = 1; index < expression.length(); index++) {
            if ("+*\u00d7\u00f7".indexOf(expression.charAt(index)) >= 0) return true;
        }
        return false;
    }

    private static boolean hasAtLeastTwoNumbers(String expression) {
        int numberCount = 0;
        boolean inNumber = false;
        for (int index = 0; index < expression.length(); index++) {
            char value = expression.charAt(index);
            if (Character.isDigit(value)) {
                if (!inNumber) {
                    numberCount++;
                    if (numberCount >= 2) {
                        return true;
                    }
                }
                inNumber = true;
            } else if (value != '.') {
                inNumber = false;
            }
        }
        return false;
    }

    private static String formatSuggestionResult(String rawResult) {
        try {
            BigDecimal value = new BigDecimal(rawResult);
            if (value.compareTo(BigDecimal.ZERO) == 0) {
                return "0";
            }
            BigDecimal normalized = value.stripTrailingZeros();
            int exponent = normalized.precision() - normalized.scale() - 1;
            if (exponent >= SCIENTIFIC_EXPONENT_THRESHOLD) {
                return formatScientific(normalized, exponent);
            }
            BigDecimal rounded = value.scale() > MAX_FRACTION_DIGITS
                    ? value.setScale(MAX_FRACTION_DIGITS, RoundingMode.HALF_UP)
                    : value;
            return rounded.stripTrailingZeros().toPlainString();
        } catch (NumberFormatException ignored) {
            return "";
        }
    }

    private static String formatScientific(BigDecimal value, int exponent) {
        BigDecimal coefficient = value.movePointLeft(exponent);
        if (coefficient.scale() > MAX_FRACTION_DIGITS) {
            coefficient = coefficient.setScale(MAX_FRACTION_DIGITS, RoundingMode.HALF_UP);
        }
        coefficient = coefficient.stripTrailingZeros();
        if (coefficient.abs().compareTo(BigDecimal.TEN) >= 0) {
            coefficient = coefficient.movePointLeft(1).stripTrailingZeros();
            exponent++;
        }
        return coefficient.toPlainString() + "\u00d710" + superscript(exponent);
    }

    private static String superscript(int value) {
        String plain = Integer.toString(value);
        StringBuilder result = new StringBuilder(plain.length());
        for (int index = 0; index < plain.length(); index++) {
            switch (plain.charAt(index)) {
                case '-': result.append('\u207b'); break;
                case '0': result.append('\u2070'); break;
                case '1': result.append('\u00b9'); break;
                case '2': result.append('\u00b2'); break;
                case '3': result.append('\u00b3'); break;
                case '4': result.append('\u2074'); break;
                case '5': result.append('\u2075'); break;
                case '6': result.append('\u2076'); break;
                case '7': result.append('\u2077'); break;
                case '8': result.append('\u2078'); break;
                case '9': result.append('\u2079'); break;
                default: throw new IllegalArgumentException("Unsupported exponent");
            }
        }
        return result.toString();
    }

    public static final class Candidate {
        private final String expression;
        private final String result;
        private final int deleteBeforeCursorCount;

        private Candidate(String expression, String result, int deleteBeforeCursorCount) {
            this.expression = expression;
            this.result = result;
            this.deleteBeforeCursorCount = deleteBeforeCursorCount;
        }

        public String getExpression() {
            return expression;
        }

        public String getEquation() {
            return expression + "=" + result;
        }

        public String getResult() {
            return result;
        }

        public int getDeleteBeforeCursorCount() {
            return deleteBeforeCursorCount;
        }
    }
}

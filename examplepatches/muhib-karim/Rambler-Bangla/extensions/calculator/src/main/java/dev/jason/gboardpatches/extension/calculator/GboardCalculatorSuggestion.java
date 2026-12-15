package dev.jason.gboardpatches.extension.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Finds a complete arithmetic expression immediately before the editor cursor. */
public final class GboardCalculatorSuggestion {
    private static final int MAX_FRACTION_DIGITS = 3;
    private static final int SMALL_VALUE_SIGNIFICANT_DIGITS = 3;
    private static final int SCIENTIFIC_EXPONENT_THRESHOLD = 12;
    private static final int NEGATIVE_SCIENTIFIC_EXPONENT_THRESHOLD = -6;

    private GboardCalculatorSuggestion() {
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
        boolean hasTrailingEquals = false;
        if (end > 0 && isEquals(textBeforeCursor.charAt(end - 1))) {
            end--;
            hasTrailingEquals = true;
            while (end > 0 && textBeforeCursor.charAt(end - 1) == ' ') {
                end--;
            }
        }
        int start = end;
        int lowerBound = Math.max(
                0, end - GboardCalculatorEngine.MAX_EXPRESSION_LENGTH);
        while (start > lowerBound) {
            char prev = textBeforeCursor.charAt(start - 1);
            if (isExpressionCharacter(prev)) {
                start--;
            } else if (isDigitGroupingComma(textBeforeCursor, start - 1, end)) {
                start--;
            } else {
                break;
            }
        }
        if (start == lowerBound && lowerBound > 0
                && (isExpressionCharacter(textBeforeCursor.charAt(lowerBound - 1))
                        || isDigitGroupingComma(textBeforeCursor, lowerBound - 1, end))) {
            return null;
        }
        while (start < end && Character.isWhitespace(textBeforeCursor.charAt(start))) {
            start++;
        }
        if (start >= end
                || originalEnd - start > GboardCalculatorEngine.MAX_EXPRESSION_LENGTH
                || hasInvalidWhitespace(textBeforeCursor, start, originalEnd)) {
            return null;
        }
        if (start > 0 && isForbiddenLeftBoundary(textBeforeCursor.charAt(start - 1))) {
            return null;
        }
        String expression = textBeforeCursor.subSequence(start, end).toString();
        if (!isActionableExpression(expression, hasTrailingEquals)
                || (!hasTrailingEquals && looksLikeDateOrPhoneOrProse(expression))) {
            return null;
        }
        GboardCalculatorEngine.Evaluation evaluation =
                GboardCalculatorEngine.evaluate(expression);
        if (!evaluation.isValid()) {
            return null;
        }
        String result = formatSuggestionResult(evaluation.getResult());
        if (result.isEmpty()) {
            return null;
        }
        if (containsBengaliDigit(expression)) {
            result = toBengaliDigits(result);
        }
        return new Candidate(expression, result, originalEnd - start);
    }

    private static boolean isDigitGroupingComma(CharSequence text, int commaIndex, int end) {
        return commaIndex > 0
                && commaIndex + 1 < end
                && text.charAt(commaIndex) == ','
                && isSupportedDigit(text.charAt(commaIndex - 1))
                && isSupportedDigit(text.charAt(commaIndex + 1));
    }

    private static boolean isForbiddenLeftBoundary(char value) {
        return Character.isLetterOrDigit(value)
                || value == ','
                || value == '.'
                || value == '_'
                || value == '@'
                || value == '#'
                || value == '\\'
                || value == '+'
                || value == '-'
                || value == '*'
                || value == '/'
                || value == '^'
                || value == '%'
                || value == '\u2212'
                || value == '\u00d7'
                || value == '\u00f7'
                || value == '\uff05';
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

    private static boolean isSupportedDigit(char value) {
        return (value >= '0' && value <= '9')
                || (value >= '\u09e6' && value <= '\u09ef');
    }

    private static boolean isExpressionCharacter(char value) {
        return isSupportedDigit(value)
                || (Character.isWhitespace(value) && !isLineBreak(value))
                || value == '.'
                || value == '+'
                || value == '-'
                || value == '*'
                || value == '/'
                || value == '^'
                || value == '%'
                || value == '\u2212'
                || value == '\u00d7'
                || value == '\u00f7'
                || value == '\uff05'
                || value == '('
                || value == ')'
                || value == '\uff08'
                || value == '\uff09';
    }

    private static boolean isActionableExpression(String expression, boolean hasTrailingEquals) {
        if (hasAtLeastTwoNumbers(expression)) {
            return true;
        }
        return hasTrailingEquals && hasPercentOperator(expression);
    }

    private static boolean hasPercentOperator(String expression) {
        for (int index = 0; index < expression.length(); index++) {
            char value = expression.charAt(index);
            if (value == '%' || value == '\uff05') {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAtLeastTwoNumbers(String expression) {
        int numberCount = 0;
        boolean inNumber = false;
        for (int index = 0; index < expression.length(); index++) {
            char value = expression.charAt(index);
            if (isSupportedDigit(value)) {
                if (!inNumber) {
                    numberCount++;
                    if (numberCount >= 2) {
                        return true;
                    }
                }
                inNumber = true;
            } else if (value != '.' && value != ',') {
                inNumber = false;
            }
        }
        return false;
    }

    private static boolean looksLikeDateOrPhoneOrProse(String expression) {
        String ascii = toAsciiDigitsAndAsciiOps(expression);
        if (looksLikeSpaceSeparatedParentheticalProse(ascii)) {
            return true;
        }
        if (looksLikeParenthesizedPhone(ascii) || looksLikeInternationalSpacedPhone(ascii)) {
            return true;
        }
        return looksLikeHyphenDateOrPhone(ascii) || looksLikeSlashDate(ascii);
    }

    private static String toAsciiDigitsAndAsciiOps(String expression) {
        StringBuilder out = new StringBuilder(expression.length());
        for (int index = 0; index < expression.length(); index++) {
            char c = expression.charAt(index);
            if (c >= '\u09e6' && c <= '\u09ef') {
                out.append((char) ('0' + (c - '\u09e6')));
            } else if (c == '\u2212') {
                out.append('-');
            } else if (c == '\uff08') {
                out.append('(');
            } else if (c == '\uff09') {
                out.append(')');
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /** Rejects prose like "1 (2)" that has no explicit operator and spaces before '('. */
    private static boolean looksLikeSpaceSeparatedParentheticalProse(String ascii) {
        boolean hasExplicitOperator = false;
        boolean hasSpaceBeforeOpenParen = false;
        for (int index = 0; index < ascii.length(); index++) {
            char c = ascii.charAt(index);
            if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '%'
                    || c == '\u00d7' || c == '\u00f7' || c == '\uff05') {
                hasExplicitOperator = true;
            } else if (c == '(' && index > 0 && ascii.charAt(index - 1) == ' ') {
                hasSpaceBeforeOpenParen = true;
            }
        }
        return !hasExplicitOperator && hasSpaceBeforeOpenParen;
    }

    /** Rejects phone formats such as "(800) 555-1234" or "(017)123-4567". */
    private static boolean looksLikeParenthesizedPhone(String ascii) {
        int len = ascii.length();
        if (len < 10 || ascii.charAt(0) != '(') {
            return false;
        }
        int close = ascii.indexOf(')');
        if (close < 3 || close > 6) {
            return false;
        }
        for (int i = 1; i < close; i++) {
            if (!isAsciiDigit(ascii.charAt(i))) {
                return false;
            }
        }
        int pos = close + 1;
        if (pos < len && ascii.charAt(pos) == ' ') {
            pos++;
        }
        int dash = ascii.indexOf('-', pos);
        if (dash < 0 || dash != ascii.lastIndexOf('-')) {
            return false;
        }
        int leftLen = dash - pos;
        int rightLen = len - dash - 1;
        if (leftLen < 2 || leftLen > 5 || rightLen < 3 || rightLen > 6) {
            return false;
        }
        for (int i = pos; i < len; i++) {
            if (i != dash && !isAsciiDigit(ascii.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Rejects international phone formats like "+880 1711-123456" or "+1 800-555-0199". */
    private static boolean looksLikeInternationalSpacedPhone(String ascii) {
        if (ascii.length() < 8 || ascii.charAt(0) != '+') {
            return false;
        }
        int space = ascii.indexOf(' ');
        if (space < 2 || space > 5) {
            return false;
        }
        for (int i = 1; i < space; i++) {
            if (!isAsciiDigit(ascii.charAt(i))) {
                return false;
            }
        }
        String rest = ascii.substring(space + 1);
        return rest.indexOf('-') > 0 && isPureHyphenDigits(rest);
    }

    /** Rejects ISO/calendar dates (2026-12-05, 05-12-2026) and hyphenated phone numbers. */
    private static boolean looksLikeHyphenDateOrPhone(String ascii) {
        if (ascii.indexOf('-') < 0 || ascii.indexOf(' ') >= 0) {
            return false;
        }
        boolean leadingPlus = ascii.startsWith("+");
        String body = leadingPlus ? ascii.substring(1) : ascii;
        if (!isPureHyphenDigits(body)) {
            return false;
        }
        String[] parts = body.split("-", -1);
        if (parts.length < 2) {
            return false;
        }
        if (leadingPlus) {
            return true;
        }
        int totalDigits = 0;
        for (String part : parts) {
            if (part.isEmpty()) {
                return false;
            }
            if (part.length() >= 2 && part.charAt(0) == '0') {
                // Multi-digit zero-padded groups (01711-123456, 2026-12-05, 555-0123).
                return true;
            }
            totalDigits += part.length();
        }
        if (parts.length == 3) {
            // ISO date YYYY-M-D / YYYY-MM-DD
            if (parts[0].length() == 4 && parts[1].length() <= 2 && parts[2].length() <= 2) {
                int year = parseSmallInt(parts[0]);
                int month = parseSmallInt(parts[1]);
                int day = parseSmallInt(parts[2]);
                if (year >= 1000 && year <= 2999 && month >= 1 && month <= 12
                        && day >= 1 && day <= 31) {
                    return true;
                }
            }
            // DD-MM-YYYY or MM-DD-YYYY
            if (parts[2].length() == 4 && parts[0].length() <= 2 && parts[1].length() <= 2) {
                int first = parseSmallInt(parts[0]);
                int second = parseSmallInt(parts[1]);
                int year = parseSmallInt(parts[2]);
                boolean validDayMonth = first >= 1 && second >= 1
                        && ((first <= 31 && second <= 12) || (first <= 12 && second <= 31));
                if (year >= 1900 && year <= 2199 && validDayMonth) {
                    return true;
                }
            }
            // Multi-segment phone numbers like 800-555-1234 or 123-456-7890
            if (totalDigits >= 7 && totalDigits <= 15 && allPartsBetween(parts, 1, 6)) {
                return true;
            }
        }
        if (parts.length > 3 && totalDigits >= 7 && totalDigits <= 16
                && allPartsBetween(parts, 1, 6)) {
            return true;
        }
        if (parts.length == 2) {
            int l0 = parts[0].length();
            int l1 = parts[1].length();
            if ((l0 == 3 && l1 == 4) || (l0 >= 3 && l0 <= 5 && l1 >= 6 && l1 <= 8)) {
                return true;
            }
        }
        return false;
    }

    /** Rejects narrow 4-digit-year slash dates (05/12/2026, 2026/12/05, 12/31/2025). */
    private static boolean looksLikeSlashDate(String ascii) {
        if (ascii.indexOf('/') < 0 || ascii.indexOf(' ') >= 0) {
            return false;
        }
        if (!isPureSeparatedDigits(ascii, '/')) {
            return false;
        }
        String[] parts = ascii.split("/", -1);
        if (parts.length != 3) {
            return false;
        }
        // YYYY/M/D or YYYY/MM/DD
        if (parts[0].length() == 4
                && parts[1].length() >= 1 && parts[1].length() <= 2
                && parts[2].length() >= 1 && parts[2].length() <= 2) {
            int year = parseSmallInt(parts[0]);
            int month = parseSmallInt(parts[1]);
            int day = parseSmallInt(parts[2]);
            if (year >= 1900 && year <= 2199 && month >= 1 && month <= 12
                    && day >= 1 && day <= 31) {
                return true;
            }
        }
        // DD/MM/YYYY or MM/DD/YYYY
        if (parts[2].length() == 4
                && parts[0].length() >= 1 && parts[0].length() <= 2
                && parts[1].length() >= 1 && parts[1].length() <= 2) {
            int first = parseSmallInt(parts[0]);
            int second = parseSmallInt(parts[1]);
            int year = parseSmallInt(parts[2]);
            boolean validDayMonth = first >= 1 && second >= 1
                    && ((first <= 31 && second <= 12) || (first <= 12 && second <= 31));
            if (year >= 1900 && year <= 2199 && validDayMonth) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPureHyphenDigits(String value) {
        return isPureSeparatedDigits(value, '-');
    }

    private static boolean isPureSeparatedDigits(String value, char separator) {
        if (value.isEmpty() || value.charAt(0) == separator
                || value.charAt(value.length() - 1) == separator) {
            return false;
        }
        boolean sawSeparator = false;
        boolean prevSeparator = false;
        for (int index = 0; index < value.length(); index++) {
            char c = value.charAt(index);
            if (c == separator) {
                if (prevSeparator) {
                    return false;
                }
                sawSeparator = true;
                prevSeparator = true;
            } else if (isAsciiDigit(c)) {
                prevSeparator = false;
            } else {
                return false;
            }
        }
        return sawSeparator;
    }

    private static boolean allPartsBetween(String[] parts, int minLen, int maxLen) {
        for (String part : parts) {
            if (part.length() < minLen || part.length() > maxLen) {
                return false;
            }
        }
        return true;
    }

    private static int parseSmallInt(String digits) {
        int val = 0;
        for (int i = 0; i < digits.length(); i++) {
            val = val * 10 + (digits.charAt(i) - '0');
        }
        return val;
    }

    private static boolean isAsciiDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean containsBengaliDigit(String text) {
        for (int index = 0; index < text.length(); index++) {
            char c = text.charAt(index);
            if (c >= '\u09e6' && c <= '\u09ef') {
                return true;
            }
        }
        return false;
    }

    private static String toBengaliDigits(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); index++) {
            char c = text.charAt(index);
            if (c >= '0' && c <= '9') {
                out.append((char) ('\u09e6' + (c - '0')));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String formatSuggestionResult(String rawResult) {
        try {
            BigDecimal value = new BigDecimal(rawResult);
            if (value.compareTo(BigDecimal.ZERO) == 0) {
                return "0";
            }
            BigDecimal normalized = value.stripTrailingZeros();
            int exponent = normalized.precision() - normalized.scale() - 1;
            if (exponent >= SCIENTIFIC_EXPONENT_THRESHOLD
                    || exponent <= NEGATIVE_SCIENTIFIC_EXPONENT_THRESHOLD) {
                return formatScientific(normalized, exponent);
            }
            int targetScale = exponent <= -(MAX_FRACTION_DIGITS + 1)
                    ? (-exponent + (SMALL_VALUE_SIGNIFICANT_DIGITS - 1))
                    : MAX_FRACTION_DIGITS;
            BigDecimal rounded = value.scale() > targetScale
                    ? value.setScale(targetScale, RoundingMode.HALF_UP)
                    : value;
            if (rounded.compareTo(BigDecimal.ZERO) == 0) {
                return formatScientific(normalized, exponent);
            }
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

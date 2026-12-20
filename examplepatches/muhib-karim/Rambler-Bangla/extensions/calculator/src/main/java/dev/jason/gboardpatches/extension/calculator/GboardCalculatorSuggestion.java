package dev.jason.gboardpatches.extension.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Finds a complete arithmetic expression immediately before the editor cursor. */
public final class GboardCalculatorSuggestion {
    private static final int MAX_FRACTION_DIGITS = 3, SMALL_VALUE_SIG_DIGITS = 3, SCI_POS_EXP = 12, SCI_NEG_EXP = -6;
    private static final String SUP = "\u2070\u00b9\u00b2\u00b3\u2074\u2075\u2076\u2077\u2078\u2079";

    private GboardCalculatorSuggestion() {}

    public static Candidate fromTextBeforeCursor(CharSequence textBeforeCursor) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) return null;
        int originalEnd = textBeforeCursor.length(), end = originalEnd, trailingSpaces = 0;
        while (end > 0 && Character.isWhitespace(textBeforeCursor.charAt(end - 1))) {
            if (textBeforeCursor.charAt(end - 1) != ' ') return null;
            trailingSpaces++; end--;
        }
        if (trailingSpaces > 1) return null;
        boolean hasEq = false;
        if (end > 0 && (textBeforeCursor.charAt(end - 1) == '=' || textBeforeCursor.charAt(end - 1) == '\uff1d')) {
            end--; hasEq = true;
            while (end > 0 && textBeforeCursor.charAt(end - 1) == ' ') end--;
        }
        int start = end, lowerBound = Math.max(0, end - GboardCalculatorEngine.MAX_EXPRESSION_LENGTH);
        while (start > lowerBound && isExprOrGroupChar(textBeforeCursor, start - 1, end)) start--;
        if (start == lowerBound && lowerBound > 0 && isExprOrGroupChar(textBeforeCursor, lowerBound - 1, end)) return null;
        while (start < end && Character.isWhitespace(textBeforeCursor.charAt(start))) start++;
        if (start >= end || originalEnd - start > GboardCalculatorEngine.MAX_EXPRESSION_LENGTH || hasInvalidWhitespace(textBeforeCursor, start, originalEnd)) return null;
        if (start > 0 && (Character.isLetterOrDigit(textBeforeCursor.charAt(start - 1)) || ",._@#\\+-*/^%\u2212\u00d7\u00f7\uff05".indexOf(textBeforeCursor.charAt(start - 1)) >= 0)) return null;
        String expr = textBeforeCursor.subSequence(start, end).toString();
        if (!(hasAtLeastTwoNumbers(expr) || (hasEq && (expr.indexOf('%') >= 0 || expr.indexOf('\uff05') >= 0))) || (!hasEq && looksLikeDateOrPhoneOrProse(expr))) return null;
        GboardCalculatorEngine.Evaluation eval = GboardCalculatorEngine.evaluate(expr);
        if (!eval.isValid()) return null;
        String result = formatSuggestionResult(eval.getResult());
        if (result.isEmpty()) return null;
        return new Candidate(expr, containsBengaliDigit(expr) ? toBengaliDigits(result) : result, originalEnd - start);
    }

    private static boolean isExprOrGroupChar(CharSequence text, int idx, int end) {
        char c = text.charAt(idx);
        return isSupportedDigit(c) || (Character.isWhitespace(c) && "\n\r\u0085\u2028\u2029".indexOf(c) < 0)
                || ".+-*/^%\u2212\u00d7\u00f7\uff05()\uff08\uff09".indexOf(c) >= 0
                || (idx > 0 && idx + 1 < end && c == ',' && isSupportedDigit(text.charAt(idx - 1)) && isSupportedDigit(text.charAt(idx + 1)));
    }

    private static boolean hasInvalidWhitespace(CharSequence value, int start, int end) {
        boolean prevSpace = false;
        for (int i = start; i < end; i++) {
            char c = value.charAt(i);
            if (Character.isWhitespace(c) && c != ' ') return true;
            if (c == ' ' && prevSpace) return true;
            prevSpace = c == ' ';
        }
        return false;
    }

    private static boolean isSupportedDigit(char v) { return (v >= '0' && v <= '9') || (v >= '\u09e6' && v <= '\u09ef'); }

    private static boolean hasAtLeastTwoNumbers(String expr) {
        int count = 0; boolean inNum = false;
        for (int i = 0; i < expr.length(); i++) {
            char v = expr.charAt(i);
            if (isSupportedDigit(v)) { if (!inNum && ++count >= 2) return true; inNum = true; }
            else if (v != '.' && v != ',') inNum = false;
        }
        return false;
    }

    private static boolean looksLikeDateOrPhoneOrProse(String expr) {
        StringBuilder out = new StringBuilder(expr.length());
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c >= '\u09e6' && c <= '\u09ef') out.append((char) ('0' + (c - '\u09e6')));
            else if (c == '\u2212') out.append('-');
            else if (c == '\uff08') out.append('(');
            else if (c == '\uff09') out.append(')');
            else out.append(c);
        }
        String ascii = out.toString();
        return looksLikeParentheticalProse(ascii) || looksLikeParenthesizedPhone(ascii)
                || looksLikeIntlSpacedPhone(ascii) || looksLikeHyphenDateOrPhone(ascii) || looksLikeSlashDate(ascii);
    }

    private static boolean looksLikeParentheticalProse(String ascii) {
        boolean hasOp = false, spaceParen = false;
        for (int i = 0; i < ascii.length(); i++) {
            char c = ascii.charAt(i);
            if ("+-*/^%\u00d7\u00f7\uff05".indexOf(c) >= 0) hasOp = true;
            else if (c == '(' && i > 0 && ascii.charAt(i - 1) == ' ') spaceParen = true;
        }
        return !hasOp && spaceParen;
    }

    private static boolean looksLikeParenthesizedPhone(String ascii) {
        int len = ascii.length(), close = ascii.indexOf(')');
        if (len < 10 || ascii.charAt(0) != '(' || close < 3 || close > 6 || !allDigits(ascii, 1, close)) return false;
        int pos = close + (close + 1 < len && ascii.charAt(close + 1) == ' ' ? 2 : 1), dash = ascii.indexOf('-', pos), l = dash - pos, r = len - dash - 1;
        return dash >= 0 && dash == ascii.lastIndexOf('-') && l >= 2 && l <= 5 && r >= 3 && r <= 6
                && allDigits(ascii, pos, dash) && allDigits(ascii, dash + 1, len);
    }

    private static boolean looksLikeIntlSpacedPhone(String ascii) {
        int space = ascii.indexOf(' ');
        if (ascii.length() < 8 || ascii.charAt(0) != '+' || space < 2 || space > 5 || !allDigits(ascii, 1, space)) return false;
        String rest = ascii.substring(space + 1);
        return rest.indexOf('-') > 0 && isPureSeparatedDigits(rest, '-');
    }

    private static boolean looksLikeHyphenDateOrPhone(String ascii) {
        if (ascii.indexOf('-') < 0 || ascii.indexOf(' ') >= 0) return false;
        boolean leadPlus = ascii.startsWith("+");
        String body = leadPlus ? ascii.substring(1) : ascii;
        if (!isPureSeparatedDigits(body, '-')) return false;
        String[] parts = body.split("-", -1);
        if (parts.length < 2) return false;
        if (leadPlus) return true;
        int total = 0;
        for (String p : parts) { if (p.isEmpty()) return false; if (p.length() >= 2 && p.charAt(0) == '0') return true; total += p.length(); }
        if (parts.length == 3 && isCalendarDate(parts, 1000, 2999)) return true;
        if (parts.length >= 3 && total >= 7 && total <= (parts.length == 3 ? 15 : 16) && allPartsBetween(parts, 1, 6)) return true;
        return parts.length == 2 && ((parts[0].length() == 3 && parts[1].length() == 4) || (parts[0].length() >= 3 && parts[0].length() <= 5 && parts[1].length() >= 6 && parts[1].length() <= 8));
    }

    private static boolean looksLikeSlashDate(String ascii) {
        if (ascii.indexOf('/') < 0 || ascii.indexOf(' ') >= 0 || !isPureSeparatedDigits(ascii, '/')) return false;
        String[] parts = ascii.split("/", -1);
        return parts.length == 3 && isCalendarDate(parts, 1900, 2199);
    }

    private static boolean isCalendarDate(String[] p, int minY, int maxY) {
        if (p[0].length() == 4 && p[1].length() >= 1 && p[1].length() <= 2 && p[2].length() >= 1 && p[2].length() <= 2) {
            int y = parseSmallInt(p[0]), m = parseSmallInt(p[1]), d = parseSmallInt(p[2]);
            if (y >= minY && y <= maxY && m >= 1 && m <= 12 && d >= 1 && d <= 31) return true;
        }
        if (p[2].length() == 4 && p[0].length() >= 1 && p[0].length() <= 2 && p[1].length() >= 1 && p[1].length() <= 2) {
            int a = parseSmallInt(p[0]), b = parseSmallInt(p[1]), y = parseSmallInt(p[2]);
            return y >= 1900 && y <= 2199 && a >= 1 && b >= 1 && ((a <= 31 && b <= 12) || (a <= 12 && b <= 31));
        }
        return false;
    }

    private static boolean allDigits(String s, int from, int to) {
        for (int i = from; i < to; i++) if (s.charAt(i) < '0' || s.charAt(i) > '9') return false;
        return true;
    }

    private static boolean isPureSeparatedDigits(String value, char sep) {
        if (value.isEmpty() || value.charAt(0) == sep || value.charAt(value.length() - 1) == sep) return false;
        boolean sawSep = false, prevSep = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == sep) { if (prevSep) return false; sawSep = true; prevSep = true; }
            else if (c >= '0' && c <= '9') prevSep = false;
            else return false;
        }
        return sawSep;
    }

    private static boolean allPartsBetween(String[] parts, int minLen, int maxLen) {
        for (String p : parts) if (p.length() < minLen || p.length() > maxLen) return false;
        return true;
    }

    private static int parseSmallInt(String digits) {
        int v = 0; for (int i = 0; i < digits.length(); i++) v = v * 10 + (digits.charAt(i) - '0'); return v;
    }

    private static boolean containsBengaliDigit(String text) {
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) >= '\u09e6' && text.charAt(i) <= '\u09ef') return true;
        return false;
    }

    private static String toBengaliDigits(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) { char c = text.charAt(i); out.append(c >= '0' && c <= '9' ? (char) ('\u09e6' + (c - '0')) : c); }
        return out.toString();
    }

    private static String formatSuggestionResult(String rawResult) {
        try {
            BigDecimal value = new BigDecimal(rawResult);
            if (value.compareTo(BigDecimal.ZERO) == 0) return "0";
            BigDecimal norm = value.stripTrailingZeros();
            int exp = norm.precision() - norm.scale() - 1;
            if (exp >= SCI_POS_EXP || exp <= SCI_NEG_EXP) return formatScientific(norm, exp);
            int targetScale = exp <= -(MAX_FRACTION_DIGITS + 1) ? (-exp + (SMALL_VALUE_SIG_DIGITS - 1)) : MAX_FRACTION_DIGITS;
            BigDecimal rounded = value.scale() > targetScale ? value.setScale(targetScale, RoundingMode.HALF_UP) : value;
            return rounded.compareTo(BigDecimal.ZERO) == 0 ? formatScientific(norm, exp) : rounded.stripTrailingZeros().toPlainString();
        } catch (NumberFormatException ignored) { return ""; }
    }

    private static String formatScientific(BigDecimal value, int exp) {
        BigDecimal coeff = value.movePointLeft(exp);
        if (coeff.scale() > MAX_FRACTION_DIGITS) coeff = coeff.setScale(MAX_FRACTION_DIGITS, RoundingMode.HALF_UP);
        coeff = coeff.stripTrailingZeros();
        if (coeff.abs().compareTo(BigDecimal.TEN) >= 0) { coeff = coeff.movePointLeft(1).stripTrailingZeros(); exp++; }
        String plain = Integer.toString(exp);
        StringBuilder sup = new StringBuilder(plain.length());
        for (int i = 0; i < plain.length(); i++) {
            char c = plain.charAt(i);
            if (c == '-') sup.append('\u207b'); else if (c >= '0' && c <= '9') sup.append(SUP.charAt(c - '0')); else throw new IllegalArgumentException("Unsupported exponent");
        }
        return coeff.toPlainString() + "\u00d710" + sup;
    }

    public static final class Candidate {
        private final String expression, result; private final int deleteBeforeCursorCount;
        private Candidate(String expr, String res, int del) { expression = expr; result = res; deleteBeforeCursorCount = del; }
        public String getExpression() { return expression; }
        public String getEquation() { return expression + "=" + result; }
        public String getResult() { return result; }
        public int getDeleteBeforeCursorCount() { return deleteBeforeCursorCount; }
    }
}

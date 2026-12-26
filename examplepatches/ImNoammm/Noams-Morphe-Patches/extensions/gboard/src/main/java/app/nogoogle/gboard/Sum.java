package app.nogoogle.gboard;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The answer to a sum that ends a text with "=": Calculator shows it. */
final class Sum {
    // Digits, + - * / ^ % and brackets, with the signs phones have for them. Not right after a letter: "x1+2=".
    private static final Pattern TYPED = Pattern.compile("(?<![\\p{L}\\p{N}_.,])([0-9(.+\\-\u2212\u2013]"
            + "[0-9., \u00a0\u202f()+\\-\u2212\u2013*\u00d7\u00b7xX/\u00f7:^%]*)= ?$");
    // 1 234 567 in some languages
    private static final Pattern NUMBER = Pattern.compile("[1-9][0-9]{0,2}( [0-9]{3})+(?![0-9])([.,][0-9]+)?|[0-9.,]+");
    private static final int MAX_DIGITS = 20;

    private final String text; // with one sign for each operation
    private final char decimal; // how the phone's language writes 1.5
    private int at;
    private boolean percent; // the last value read was a percentage
    private char typedDecimal;

    private Sum(String text, char decimal) {
        this.text = text;
        this.decimal = decimal;
    }

    /** The answer, or null when the text doesn't end with a sum and "=". */
    static String answer(CharSequence before, char decimal) {
        Matcher m = TYPED.matcher(before);
        if (!m.find()) return null;
        String text = m.group(1).replaceAll("[\u00a0\u202f]", " ").replaceAll("[\u2212\u2013]", "-")
                .replaceAll("[\u00d7\u00b7xX]", "*").replaceAll("[\u00f7:]", "/").trim();
        if (!text.matches(".*[0-9%)] *[+\\-*/^].*")) return null; // a number alone
        Sum sum = new Sum(text, decimal);
        BigDecimal r;
        try {
            r = sum.plus();
        } catch (ArithmeticException | IllegalArgumentException e) { // divided by zero, or not a sum
            return null;
        }
        if (sum.at < text.length()) return null;
        if (r.scale() > 10) r = r.setScale(10, RoundingMode.HALF_UP);
        String s = r.signum() == 0 ? "0" : r.stripTrailingZeros().toPlainString();
        if (s.length() > MAX_DIGITS) return null;
        return s.replace('.', sum.typedDecimal != 0 ? sum.typedDecimal : decimal);
    }

    private boolean next(char c) {
        while (at < text.length() && text.charAt(at) == ' ') at++;
        if (at >= text.length() || text.charAt(at) != c) return false;
        at++;
        return true;
    }

    private BigDecimal plus() {
        BigDecimal r = times();
        while (true) {
            boolean minus = next('-');
            if (!minus && !next('+')) return r;
            BigDecimal t = times();
            if (percent) t = t.multiply(r); // 200 + 10% is 220
            r = minus ? r.subtract(t) : r.add(t);
            percent = false;
        }
    }

    private BigDecimal times() {
        BigDecimal r = power();
        while (true) {
            if (next('*')) r = r.multiply(power());
            else if (next('/')) r = r.divide(power(), MathContext.DECIMAL128);
            else return r;
            percent = false; // 200 * 10% is 20
        }
    }

    private BigDecimal power() {
        if (next('-')) return power().negate();
        if (next('+')) return power();
        BigDecimal r = value();
        if (!next('^')) return r;
        int n = power().intValueExact();
        if (Math.abs(n) > 99) throw new ArithmeticException();
        percent = false;
        return r.pow(n, MathContext.DECIMAL128);
    }

    private BigDecimal value() {
        BigDecimal r;
        if (next('(')) {
            r = plus();
            if (!next(')')) throw new IllegalArgumentException();
        } else {
            Matcher m = NUMBER.matcher(text).region(at, text.length());
            if (!m.lookingAt()) throw new IllegalArgumentException();
            at = m.end();
            r = number(m.group().replace(" ", ""));
        }
        percent = next('%');
        return percent ? r.movePointLeft(2) : r;
    }

    /** 1,234.5 or 1.234,5 as the phone's language writes them, and 2.5 or 2,5 in any. */
    private BigDecimal number(String s) {
        char thousands = decimal == ',' ? '.' : ',';
        if (s.matches("[1-9][0-9]{0,2}(\\" + thousands + "[0-9]{3})+(\\" + decimal + "[0-9]+)?")) {
            s = s.replace(String.valueOf(thousands), "");
        }
        int sign = Math.max(s.indexOf('.'), s.indexOf(','));
        if (sign >= 0) typedDecimal = s.charAt(sign);
        if (s.matches("0[0-9].*")) throw new IllegalArgumentException(); // a date or a phone number
        return new BigDecimal(s.replace(',', '.')); // with two signs it isn't a number
    }
}

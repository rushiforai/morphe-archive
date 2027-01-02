package org.classicbudget.patch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** An amount typed by a person. */
final class TypedAmount {
    private TypedAmount() { }

    static BigDecimal parse(String text, Locale locale) throws NumberFormatException {
        return parse(text, DecimalFormatSymbols.getInstance(locale).getGroupingSeparator());
    }

    /**
     * Comma and dot both mark the decimals. Only whole groups of three after the thousands separator of the locale
     * are thousands: "1,200" is 1200 in English and 1.20 in Polish; "1,5" and "1.5" are one and a half everywhere.
     */
    static BigDecimal parse(String text, char grouping) throws NumberFormatException {
        StringBuilder clean = new StringBuilder();
        for (char c : text.toCharArray()) if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) clean.append(c);
        String number = clean.toString();
        if ((grouping == ',' || grouping == '.') && number.matches("[-+]?[1-9][0-9]{0,2}(\\" + grouping + "[0-9]{3})+([,.][0-9]*)?")) {
            int end = Math.max(number.lastIndexOf(','), number.lastIndexOf('.'));
            String whole = number.charAt(end) == grouping ? number : number.substring(0, end);
            number = whole.replace(String.valueOf(grouping), "") + number.substring(whole.length());
        }
        return new BigDecimal(number.replace(',', '.'));
    }

    /** Hundredths, rounded; an empty field is zero. */
    static long cents(String text, Locale locale) throws NumberFormatException {
        if (text.trim().isEmpty()) return 0;
        return parse(text, locale).setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }
}

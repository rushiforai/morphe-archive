package app.larptok.extension.videolarp;

import java.math.BigDecimal;
import java.util.Locale;

/** Reads counts typed the way TikTok shows them ("1.2M", "48,3K", "1 234") and writes them back. */
public final class Counts {
    private Counts() {
    }

    /** -1 for an empty field (keep TikTok's count); throws NumberFormatException for anything unreadable. */
    public static long parse(String text) {
        String value = text == null ? "" : text.trim().toUpperCase(Locale.ROOT).replace(" ", "").replace(" ", "");
        if (value.isEmpty()) return -1;
        long unit = 1;
        char last = value.charAt(value.length() - 1);
        if (last == 'K') unit = 1000L;
        else if (last == 'M') unit = 1000000L;
        else if (last == 'B') unit = 1000000000L;
        if (unit != 1) value = value.substring(0, value.length() - 1);
        if (unit == 1) {
            // Whole numbers: dots and commas are only thousands separators.
            value = value.replace(".", "").replace(",", "");
        } else {
            value = value.replace(',', '.');
        }
        if (value.isEmpty()) throw new NumberFormatException(text);
        BigDecimal number = new BigDecimal(value).multiply(BigDecimal.valueOf(unit));
        if (number.signum() < 0 || number.compareTo(BigDecimal.valueOf(Long.MAX_VALUE / 2)) > 0) {
            throw new NumberFormatException(text);
        }
        return number.longValue();
    }

    /** TikTok's short form, for hints: 950, 12.3K, 4.5M, 1.2B. */
    public static String format(long count) {
        if (count < 0) return "";
        if (count < 10000) return Long.toString(count);
        if (count < 1000000) return trim(count / 1000.0) + "K";
        if (count < 1000000000) return trim(count / 1000000.0) + "M";
        return trim(count / 1000000000.0) + "B";
    }

    private static String trim(double value) {
        String text = String.format(Locale.US, "%.1f", Math.floor(value * 10) / 10);
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }
}

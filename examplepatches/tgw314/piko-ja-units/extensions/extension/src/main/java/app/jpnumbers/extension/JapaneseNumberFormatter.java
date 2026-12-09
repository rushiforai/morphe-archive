package app.jpnumbers.extension;

import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Formats abbreviated counts with Japanese units (万, 億, 兆) instead of K, M and B. */
public final class JapaneseNumberFormatter {
    private static final long MAN = 10_000L;
    private static final long OKU = 100_000_000L;
    private static final long CHO = 1_000_000_000_000L;

    private JapaneseNumberFormatter() {
    }

    /**
     * Returns the replacement label for an abbreviated count. {@code maxLength} is the widest
     * label the caller can display, or {@code null} when the width is unknown; a one-decimal
     * result that does not fit is retried once without the fraction.
     */
    public static String format(long count, Integer maxLength) {
        if (count < 0) return "-" + formatAbsolute(-count, maxLength);

        return formatAbsolute(count, maxLength);
    }

    private static String formatAbsolute(long count, Integer maxLength) {
        if (count < MAN) return formatPlain(count);

        long divider;
        String unit;
        if (count >= CHO) {
            divider = CHO;
            unit = "兆";
        } else if (count >= OKU) {
            divider = OKU;
            unit = "億";
        } else {
            divider = MAN;
            unit = "万";
        }

        double value = count / (double) divider;
        int fractionDigits = value < 100 ? 1 : 0;
        String result = formatUnit(value, fractionDigits) + unit;
        if (fractionDigits == 1 && maxLength != null && result.length() > maxLength) {
            result = formatUnit(value, 0) + unit;
        }
        return result;
    }

    private static String formatPlain(long count) {
        return createFormat(true, 0).format(count);
    }

    private static String formatUnit(double value, int fractionDigits) {
        return createFormat(false, fractionDigits).format(value);
    }

    private static NumberFormat createFormat(boolean grouping, int maxFractionDigits) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.getDefault());
        format.setGroupingUsed(grouping);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(maxFractionDigits);
        // Truncate, matching the abbreviated format NewX already uses.
        format.setRoundingMode(RoundingMode.DOWN);
        return format;
    }
}

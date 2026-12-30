package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Locale;

public class CountFormatHelperTest {
    @Test
    public void formatsExactNumbersWithUsGrouping() {
        assertEquals("0", CountFormatHelper.formatExact(0L, Locale.US));
        assertEquals("42", CountFormatHelper.formatExact(42L, Locale.US));
        assertEquals("999", CountFormatHelper.formatExact(999L, Locale.US));
        assertEquals("1,234", CountFormatHelper.formatExact(1_234L, Locale.US));
        assertEquals("12,345", CountFormatHelper.formatExact(12_345L, Locale.US));
        assertEquals("1,234,567", CountFormatHelper.formatExact(1_234_567L, Locale.US));
        assertEquals("9,223,372,036,854,775,807", CountFormatHelper.formatExact(Long.MAX_VALUE, Locale.US));
    }

    @Test
    public void formatsExactNumbersWithGermanGrouping() {
        assertEquals("1.234", CountFormatHelper.formatExact(1_234L, Locale.GERMANY));
        assertEquals("1.234.567", CountFormatHelper.formatExact(1_234_567L, Locale.GERMANY));
    }

    @Test
    public void formatsNegativeNumbersWithoutAbbreviation() {
        assertEquals("-1,234", CountFormatHelper.formatExact(-1_234L, Locale.US));
    }
}

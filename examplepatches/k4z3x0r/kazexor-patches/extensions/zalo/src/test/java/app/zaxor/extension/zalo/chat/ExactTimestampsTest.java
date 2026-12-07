package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Locale;
import java.util.TimeZone;

public class ExactTimestampsTest {
    @Test
    public void formats24HourAnd12HourWithSeconds() {
        // 2026-01-15T14:05:09Z -> UTC+7 is 21:05:09 / 9:05:09 PM
        long epochMs = 1768485909000L;
        TimeZone vn = TimeZone.getTimeZone("GMT+07:00");
        assertEquals("21:05:09", ExactTimestamps.formatExact(epochMs, true, vn, Locale.US));
        assertEquals("9:05:09 PM", ExactTimestamps.formatExact(epochMs, false, vn, Locale.US));

        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals("14:05:09", ExactTimestamps.formatExact(epochMs, true, utc, Locale.US));
        assertEquals("2:05:09 PM", ExactTimestamps.formatExact(epochMs, false, utc, Locale.US));
    }

    @Test
    public void formatsMidnightCorrectly() {
        // 2026-01-15T00:00:03Z
        long epochMs = 1768435203000L;
        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals("00:00:03", ExactTimestamps.formatExact(epochMs, true, utc, Locale.US));
        assertEquals("12:00:03 AM", ExactTimestamps.formatExact(epochMs, false, utc, Locale.US));
    }
}

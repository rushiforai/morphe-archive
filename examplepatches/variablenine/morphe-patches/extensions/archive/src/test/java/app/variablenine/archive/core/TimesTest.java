package app.variablenine.archive.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class TimesTest {

    @Test
    public void readsTheFormsRedditUses() {
        long expected = Instant.parse("2025-01-02T03:04:05Z").getEpochSecond();
        assertEquals(expected, Times.parse("2025-01-02T03:04:05.000000+0000"));
        assertEquals(expected, Times.parse("2025-01-02T03:04:05.987654+0000"));
        assertEquals(expected, Times.parse("2025-01-02T03:04:05Z"));
        assertEquals(expected, Times.parse("2025-01-02T03:04:05.123Z"));
        assertEquals(expected, Times.parse("2025-01-02T03:04:05+00:00"));
        assertEquals(expected, Times.parse("2025-01-02T03:04:05"));
        assertEquals(expected, Times.parse("2025-01-01T19:04:05-0800"));
        assertEquals(expected, Times.parse("2025-01-02T08:34:05.5+05:30"));
    }

    @Test
    public void refusesWhatIsNotATime() {
        String[] wrong = {null, "", "1735787045", "2025-01-02", "2025-01-02 03:04:05Z", "2025-13-02T03:04:05Z",
                "2025-01-02T03:04:05.Z", "2025-01-02T03:04:05ZZ", "2025-01-02T03:04:05+1", "2025-01-02T03:04:05 UTC",
                "2025-01-02T03:04:0xZ", "2025-01-02T25:04:05Z", "2025-01-02T03:04:05+99:00"};
        for (String text : wrong) {
            try {
                Times.parse(text);
                fail("accepted: " + text);
            } catch (IllegalArgumentException expected) {
                // Good.
            }
        }
    }

    @Test
    public void writesTheFormTheAppAccepts() {
        assertEquals("1970-01-01T00:00:00.000000+0000", Times.format(0));
        assertEquals("2025-01-02T03:04:05.000000+0000", Times.format(Instant.parse("2025-01-02T03:04:05Z").getEpochSecond()));
        assertEquals("2024-02-29T23:59:59.000000+0000", Times.format(Instant.parse("2024-02-29T23:59:59Z").getEpochSecond()));
        assertEquals("2005-06-23T00:00:00.000000+0000", Times.format(Instant.parse("2005-06-23T00:00:00Z").getEpochSecond()));
    }

    @Test
    public void refusesToWriteAYearTheAppCannotRead() {
        assertEquals("9999-12-31T23:59:59.000000+0000", Times.format(253_402_300_799L));
        assertEquals("0000-01-01T00:00:00.000000+0000", Times.format(-62_167_219_200L));
        for (long seconds : new long[]{253_402_300_800L, 1_800_000_000_000L, Long.MAX_VALUE, -62_167_219_201L,
                Long.MIN_VALUE}) {
            try {
                String text = Times.format(seconds);
                fail("wrote " + text);
            } catch (IllegalArgumentException expected) {
                // Good.
            }
        }
    }

    @Test
    public void agreesWithThePlatformCalendarOnRandomMoments() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'.000000+0000'");
        Random random = new Random(7);
        for (int i = 0; i < 20_000; i++) {
            // From 1970 to about 2100, which covers every leap year rule that matters.
            long seconds = (long) (random.nextDouble() * 4_102_444_800L);
            String text = Times.format(seconds);
            assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(seconds), ZoneOffset.UTC).format(formatter), text);
            assertEquals(seconds, Times.parse(text));
        }
    }
}

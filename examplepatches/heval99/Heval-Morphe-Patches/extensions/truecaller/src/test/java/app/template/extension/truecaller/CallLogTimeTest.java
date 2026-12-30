package app.template.extension.truecaller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.TimeZone;

import org.junit.Test;

public class CallLogTimeTest {
    private static final long HOUR = 60 * 60 * 1000L;
    /** 2026-12-24 00:00 UTC. */
    private static final long MIDNIGHT = 1_798_070_400_000L;

    @Test
    public void olderTextGetsTheTime() {
        assertEquals("Yesterday, 14:05", CallLogTime.join("Yesterday", "14:05"));
        assertEquals("12 Dec, 2:05 PM", CallLogTime.join("12 Dec", "2:05 PM"));
    }

    @Test
    public void textThatHasTheTimeOrNothingToShowStays() {
        assertEquals("14:05", CallLogTime.join("14:05", "14:05"));
        assertEquals("", CallLogTime.join("", "14:05"));
        assertNull(CallLogTime.join(null, "14:05"));
        assertEquals("Yesterday", CallLogTime.join("Yesterday", ""));
    }

    @Test
    public void todayFollowsTheZone() {
        TimeZone utc = TimeZone.getTimeZone("UTC"), copenhagen = TimeZone.getTimeZone("Europe/Copenhagen");
        assertTrue(CallLogTime.isToday(MIDNIGHT, MIDNIGHT + 23 * HOUR, utc));
        assertFalse(CallLogTime.isToday(MIDNIGHT - 1, MIDNIGHT, utc));
        // 23:30 UTC on the 23rd is already the 24th in Copenhagen.
        assertTrue(CallLogTime.isToday(MIDNIGHT - HOUR / 2, MIDNIGHT + HOUR, copenhagen));
        assertFalse(CallLogTime.isToday(MIDNIGHT - HOUR / 2, MIDNIGHT + HOUR, utc));
    }
}

package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Calendar;
import java.util.TimeZone;

import org.junit.Test;

/** When the live match notification may come back, and that FotMob's own answer stays without a saved range. */
public class QuietAlertsTest {
    private static Calendar at(int month, int day, int hour, int minute, int second) {
        Calendar time = Calendar.getInstance(TimeZone.getTimeZone("Europe/Copenhagen"));
        time.set(2026, month, day, hour, minute, second);
        time.set(Calendar.MILLISECOND, 0);
        return time;
    }

    @Test
    public void theNextEndOfTheQuietHours() {
        assertEquals(3600L + 5, QuietAlerts.secondsUntil(7 * 60, at(Calendar.DECEMBER, 24, 6, 0, 0)));
        assertEquals("a running minute counts", 49 * 60 + 30L + 5, QuietAlerts.secondsUntil(7 * 60, at(Calendar.DECEMBER, 24, 6, 10, 30)));
        assertEquals("the end's own minutes", 25 * 60L + 5, QuietAlerts.secondsUntil(6 * 60 + 45, at(Calendar.DECEMBER, 24, 6, 20, 0)));
        assertEquals("over midnight", 9 * 3600L + 5, QuietAlerts.secondsUntil(7 * 60, at(Calendar.DECEMBER, 24, 22, 0, 0)));
        assertEquals("the end itself is the next day's", 24 * 3600L + 5, QuietAlerts.secondsUntil(7 * 60, at(Calendar.DECEMBER, 24, 7, 0, 0)));
        assertEquals("the clocks go forward", 8 * 3600L + 5, QuietAlerts.secondsUntil(7 * 60, at(Calendar.MARCH, 28, 22, 0, 0)));
    }

    @Test
    public void withoutARangeTheAppsAnswerStays() {
        assertTrue(QuietAlerts.muted(true) && QuietAlerts.mutedLive(true));
        assertFalse(QuietAlerts.muted(false) || QuietAlerts.mutedLive(false));
    }
}

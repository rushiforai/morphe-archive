package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertEquals;

import java.util.Calendar;
import java.util.Date;

import org.junit.Test;

public class StaleEstimatedDatePatchTest {
    private static final Date NOW = new Date(1_000_000_000_000L);
    private static final Date PAST = new Date(NOW.getTime() - 5L * 86_400_000L);
    private static final Date FUTURE = new Date(NOW.getTime() + 3L * 86_400_000L);

    @Test
    public void pastDateIsNegative() {
        assertEquals("-5 J", StaleEstimatedDatePatch.signed("5 J", PAST, NOW));
        assertEquals("-103", StaleEstimatedDatePatch.signed("103", PAST, NOW));
    }

    @Test
    public void upcomingDateIsUnchanged() {
        assertEquals("3 J", StaleEstimatedDatePatch.signed("3 J", FUTURE, NOW));
    }

    @Test
    public void earlierTodayIsNotNegative() {
        assertEquals("0 J", StaleEstimatedDatePatch.signed("0 J", new Date(NOW.getTime() - 3_600_000L), NOW));
    }

    @Test
    public void descriptionOfAPastDateReadsTheNegativeValue() {
        // The app would read a date one day past as "Tomorrow".
        assertEquals("-1 J", StaleEstimatedDatePatch.description("Demain", "-1 J"));
        assertEquals("Demain", StaleEstimatedDatePatch.description("Demain", "1 J"));
    }

    private static Date at(int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(2026, Calendar.DECEMBER, day, hour, minute);
        return calendar.getTime();
    }

    @Test
    public void lateYesterdayIsOneDayBefore() {
        Date now = at(18, 10, 0);
        Date estimated = at(17, 23, 59);
        StaleEstimatedDatePatch.alignPastDate(estimated, now);
        assertEquals(now.getTime() - 86_400_000L, estimated.getTime());
    }

    @Test
    public void earlyYesterdayIsOneDayBefore() {
        Date now = at(18, 0, 30);
        Date estimated = at(17, 0, 0);
        StaleEstimatedDatePatch.alignPastDate(estimated, now);
        assertEquals(now.getTime() - 86_400_000L, estimated.getTime());
    }

    @Test
    public void fiveCalendarDaysAgo() {
        Date now = at(18, 10, 0);
        Date estimated = at(13, 23, 0);
        StaleEstimatedDatePatch.alignPastDate(estimated, now);
        assertEquals(now.getTime() - 5 * 86_400_000L, estimated.getTime());
    }

    @Test
    public void todayAndUpcomingDatesAreKept() {
        Date now = at(18, 10, 0);
        Date earlierToday = at(18, 1, 0);
        Date tomorrow = at(19, 12, 0);
        StaleEstimatedDatePatch.alignPastDate(earlierToday, now);
        StaleEstimatedDatePatch.alignPastDate(tomorrow, now);
        assertEquals(at(18, 1, 0), earlierToday);
        assertEquals(at(19, 12, 0), tomorrow);
    }
}

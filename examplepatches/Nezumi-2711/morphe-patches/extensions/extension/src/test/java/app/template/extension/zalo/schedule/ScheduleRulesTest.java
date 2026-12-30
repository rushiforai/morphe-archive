package app.template.extension.zalo.schedule;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class ScheduleRulesTest {
    private static final TimeZone VIETNAM = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    private static long at(TimeZone zone, int year, int month, int day, int hour, int minute) {
        Calendar time = new GregorianCalendar(zone);
        time.clear();
        time.set(year, month - 1, day, hour, minute);
        return time.getTimeInMillis();
    }

    private static int bits(int... days) {
        int bits = 0;
        for (int day : days) bits |= ScheduleRules.dayBit(day);
        return bits;
    }

    @Test
    public void dailyIsLaterTodayOrTomorrow() {
        // 28 December 2026 is a Monday.
        long now = at(VIETNAM, 2026, 12, 28, 18, 30);
        assertEquals(at(VIETNAM, 2026, 12, 28, 18, 31), ScheduleRules.next(now, 18, 31, ScheduleRules.EVERY_DAY, VIETNAM));
        assertEquals("the same minute is the next day", at(VIETNAM, 2026, 12, 29, 18, 30),
            ScheduleRules.next(now, 18, 30, ScheduleRules.EVERY_DAY, VIETNAM));
        assertEquals(now, ScheduleRules.next(now - 1, 18, 30, ScheduleRules.EVERY_DAY, VIETNAM));
    }

    @Test
    public void weeklyPicksTheNextChosenDay() {
        long monday = at(VIETNAM, 2026, 12, 28, 18, 30);
        int days = bits(Calendar.MONDAY, Calendar.FRIDAY);
        assertEquals("over the new year", at(VIETNAM, 2027, 1, 1, 8, 0), ScheduleRules.next(monday, 8, 0, days, VIETNAM));
        assertEquals("a full week later", at(VIETNAM, 2027, 1, 4, 8, 0),
            ScheduleRules.next(monday, 8, 0, bits(Calendar.MONDAY), VIETNAM));
        assertEquals(at(VIETNAM, 2027, 1, 3, 8, 0), ScheduleRules.next(monday, 8, 0, bits(Calendar.SUNDAY), VIETNAM));
    }

    @Test
    public void keepsTheWallClockOverDaylightSaving() {
        TimeZone paris = TimeZone.getTimeZone("Europe/Paris");
        // Clocks go forward on 28 March 2027.
        long before = at(paris, 2027, 3, 27, 8, 0);
        long next = ScheduleRules.next(before, 8, 0, ScheduleRules.EVERY_DAY, paris);
        assertEquals(at(paris, 2027, 3, 28, 8, 0), next);
        assertEquals(23 * 60 * 60 * 1000L, next - before);
    }

    @Test
    public void anHourLateIsStillSent() {
        assertFalse(ScheduleRules.isTooLate(0, ScheduleRules.LATE_MS));
        assertTrue(ScheduleRules.isTooLate(0, ScheduleRules.LATE_MS + 1));
    }

    @Test
    public void onlyRepeatingMessagesGoOnAfterAFailure() {
        ScheduledMessage message = new ScheduledMessage("id", "account", "uid");
        message.setTime(1000, 0);
        assertFalse(message.isDue(999, true));
        assertTrue(message.isDue(1000, true));
        assertFalse("switched off", message.isDue(1000, false));
        message.failed = true;
        assertFalse("waits for a retry", message.isDue(1000, true));
        message.force = true;
        assertTrue(message.isDue(0, false));
        message.sending = true;
        assertFalse("never twice at once", message.isDue(1000, true));

        ScheduledMessage daily = new ScheduledMessage("id", "account", "uid");
        daily.setTime(1000, ScheduleRules.EVERY_DAY);
        daily.failed = true;
        assertTrue(daily.isDue(1000, true));
        daily.advance(1000);
        assertTrue(daily.at > 1000);
    }
}

package app.template.extension.zalo.schedule;

import java.util.Calendar;
import java.util.TimeZone;

/** When a scheduled message is due, late, or next. No Android here, so it is unit tested. */
final class ScheduleRules {
    private ScheduleRules() { }

    /** A message at most this late is still sent without asking. */
    static final long LATE_MS = 60L * 60 * 1000;
    /** Bit {@code Calendar.DAY_OF_WEEK - 1} of a repeat mask: Sunday is bit 0. */
    static final int EVERY_DAY = 0x7F;

    static boolean isTooLate(long at, long now) {
        return now - at > LATE_MS;
    }

    static int dayBit(int calendarDay) {
        return 1 << (calendarDay - 1);
    }

    /** The first {@code hour:minute} strictly after {@code after} on one of {@code days}, in {@code zone}. */
    static long next(long after, int hour, int minute, int days, TimeZone zone) {
        if ((days & EVERY_DAY) == 0) throw new IllegalArgumentException("no weekday");
        Calendar day = Calendar.getInstance(zone);
        day.setTimeInMillis(after);
        // Noon never falls in a daylight saving gap, so adding days stays on the right date.
        day.set(Calendar.HOUR_OF_DAY, 12);
        while (true) {
            Calendar candidate = (Calendar) day.clone();
            candidate.set(Calendar.HOUR_OF_DAY, hour);
            candidate.set(Calendar.MINUTE, minute);
            candidate.set(Calendar.SECOND, 0);
            candidate.set(Calendar.MILLISECOND, 0);
            if ((days & dayBit(day.get(Calendar.DAY_OF_WEEK))) != 0 && candidate.getTimeInMillis() > after) {
                return candidate.getTimeInMillis();
            }
            day.add(Calendar.DATE, 1);
        }
    }
}

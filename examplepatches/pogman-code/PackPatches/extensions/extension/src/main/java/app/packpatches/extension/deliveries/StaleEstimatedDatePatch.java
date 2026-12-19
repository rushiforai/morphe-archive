package app.packpatches.extension.deliveries;

import java.util.Calendar;
import java.util.Date;

@SuppressWarnings("unused")
public final class StaleEstimatedDatePatch {
    private StaleEstimatedDatePatch() {
    }

    private static final long DAY = 86_400_000L;

    /**
     * The app counts whole 24 hours to the estimated date, so a date late yesterday would be 0.
     * A past date is moved to exactly as many days before now as calendar days have passed,
     * for the app to count those, with its own units. Dates of today are kept.
     */
    public static void alignPastDate(Date date) {
        alignPastDate(date, new Date());
    }

    static void alignPastDate(Date date, Date now) {
        if (date == null || !date.before(now)) return;
        long days = Math.round((startOfDay(now) - startOfDay(date)) / (double) DAY);
        if (days > 0) date.setTime(now.getTime() - days * DAY);
    }

    private static long startOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    /**
     * The app formats the distance to the estimated date without sign: a past date gets a minus.
     */
    public static String signed(String text, Date date) {
        return signed(text, date, new Date());
    }

    static String signed(String text, Date date, Date now) {
        if (text == null || date == null || !date.before(now) || text.startsWith("0")) {
            return text;
        }
        return "-" + text;
    }

    /**
     * Spoken description: the app's wording only fits upcoming dates, so a past one reads the shown value.
     */
    public static String description(String description, String shown) {
        return shown != null && shown.startsWith("-") ? shown : description;
    }
}

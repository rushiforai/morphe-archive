package app.template.extension.flashscore;

import java.time.LocalDateTime;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "12-hour time" ({@value #TWELVE_HOURS}) and "Date order" (2026-12-24). The app writes every time as 20:45 and every
 * date as 31.12. or 31.12.2026 by hand, whatever the phone is set to. Patched into the start of those formatters: a
 * null answer runs the stock code.
 */
@SuppressWarnings("unused")
public final class ClockText {
    static final String TWELVE_HOURS = "flashscore.time_12_hour";
    static final String DAY_FIRST = "flashscore.date_order_day";
    static final String MONTH_FIRST = "flashscore.date_order_month";
    static final String YEAR_FIRST = "flashscore.date_order_year";

    private static final int STOCK = 0, DAY = 1, MONTH = 2, YEAR = 3;

    private ClockText() {
    }

    /** Patched into the time formatters: "8:45 PM", or null for the stock text. */
    public static String time(LocalDateTime time) {
        try {
            if (time == null || !HevalSettings.isEnabled(TWELVE_HOURS)) return null;
            return twelveHours(time.getHour(), time.getMinute());
        } catch (Throwable failure) {
            HevalSettings.reportFailure(TWELVE_HOURS, failure);
            return null;
        }
    }

    /** Patched into the formatters of a day and month: "31/12", or null for the stock text. */
    public static String shortDate(LocalDateTime date) {
        return date(date, false);
    }

    /** Patched into the formatters of a day, month and year: "31/12/2026", or null for the stock text. */
    public static String longDate(LocalDateTime date) {
        return date(date, true);
    }

    private static String date(LocalDateTime date, boolean year) {
        String option = DAY_FIRST;
        try {
            if (date == null) return null;
            int order = STOCK;
            if (HevalSettings.isEnabled(DAY_FIRST)) {
                order = DAY;
            } else if (HevalSettings.isEnabled(option = MONTH_FIRST)) {
                order = MONTH;
            } else if (HevalSettings.isEnabled(option = YEAR_FIRST)) {
                order = YEAR;
            }
            return ordered(order, date.getDayOfMonth(), date.getMonthValue(), year ? date.getYear() : 0);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(option, failure);
            return null;
        }
    }

    static String twelveHours(int hour, int minute) {
        int shown = hour % 12 == 0 ? 12 : hour % 12;
        return shown + ":" + two(minute) + (hour < 12 ? " AM" : " PM");
    }

    /** The date in {@code order}, without a year when {@code year} is 0; null for the stock order. */
    static String ordered(int order, int day, int month, int year) {
        switch (order) {
            case DAY:
                return two(day) + "/" + two(month) + (year == 0 ? "" : "/" + year);
            case MONTH:
                return two(month) + "/" + two(day) + (year == 0 ? "" : "/" + year);
            case YEAR:
                return (year == 0 ? "" : year + "-") + two(month) + "-" + two(day);
            default:
                return null;
        }
    }

    private static String two(int value) {
        return value < 10 ? "0" + value : Integer.toString(value);
    }
}

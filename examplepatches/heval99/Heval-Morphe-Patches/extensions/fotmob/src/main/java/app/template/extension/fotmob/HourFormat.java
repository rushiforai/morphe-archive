package app.template.extension.fotmob;

import android.content.Context;
import android.text.format.DateFormat;
import android.text.format.DateUtils;

import java.text.SimpleDateFormat;
import java.util.Locale;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hooks of "24-hour time" (switch {@value #FEATURE}): every app call to
 * DateFormat.is24HourFormat(Context), DateFormat.getTimeFormat(Context) and
 * DateUtils.formatDateTime(Context, long, int) goes through here. While the switch is on they answer
 * true, a 24-hour time format, and a time formatted on the 24-hour clock; otherwise, or on any error,
 * the framework's own answer.
 */
@SuppressWarnings("unused")
public final class HourFormat {

    static final String FEATURE = "fotmob.time_24_hour";

    private HourFormat() { }

    private static boolean on() {
        try {
            return HevalSettings.isEnabled(FEATURE);
        } catch (Throwable failure) {
            return false;
        }
    }

    public static boolean is24HourFormat(Context context) {
        if (on()) return true;
        return DateFormat.is24HourFormat(context);
    }

    /**
     * The framework builds this from the locale's best "Hm" or "hm" pattern after asking its own
     * is24HourFormat, which the redirect cannot reach, so the 24-hour pattern is built here the same way.
     */
    public static java.text.DateFormat getTimeFormat(Context context) {
        if (on()) {
            try {
                Locale locale = context.getResources().getConfiguration().locale;
                if (locale == null) locale = Locale.getDefault();
                return new SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "Hm"), locale);
            } catch (Throwable failure) {
                // Stock below.
            }
        }
        return DateFormat.getTimeFormat(context);
    }

    /**
     * The framework picks 12 or 24 hours with its own is24HourFormat when a time is shown and the caller
     * chose neither; the 24-hour flag is added in that case only.
     */
    @SuppressWarnings("deprecation")
    public static String formatDateTime(Context context, long millis, int flags) {
        return DateUtils.formatDateTime(context, millis, with24Hour(flags, on()));
    }

    /** {@code flags} plus FORMAT_24HOUR when {@code on}, a time is shown and no 12/24-hour flag is set. */
    @SuppressWarnings("deprecation")
    static int with24Hour(int flags, boolean on) {
        int clock = DateUtils.FORMAT_12HOUR | DateUtils.FORMAT_24HOUR;
        if (!on || (flags & DateUtils.FORMAT_SHOW_TIME) == 0 || (flags & clock) != 0) return flags;
        return flags | DateUtils.FORMAT_24HOUR;
    }
}

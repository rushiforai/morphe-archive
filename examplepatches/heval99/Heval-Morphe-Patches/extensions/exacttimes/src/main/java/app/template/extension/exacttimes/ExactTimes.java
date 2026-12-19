package app.template.extension.exacttimes;

import android.content.Context;
import android.text.format.DateUtils;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Shows real times instead of relative ones ("5 min ago"): the time alone for today, otherwise the
 * date and time (with the year when it is not this year), in the device's locale and 12/24-hour
 * setting. The getRelativeTimeSpanString methods have the same descriptors as the DateUtils methods
 * whose call sites the patch redirects here. Any failure falls back to the stock relative text.
 */
@SuppressWarnings("unused")
public final class ExactTimes {

    private static volatile Context application;

    private ExactTimes() {
    }

    /** Redirect for DateUtils.getRelativeTimeSpanString(J). */
    public static CharSequence getRelativeTimeSpanString(long time) {
        try {
            return format(application(), time);
        } catch (Throwable failure) {
            return DateUtils.getRelativeTimeSpanString(time);
        }
    }

    /** Redirect for DateUtils.getRelativeTimeSpanString(Context, J). */
    public static CharSequence getRelativeTimeSpanString(Context context, long time) {
        try {
            return format(context, time);
        } catch (Throwable failure) {
            return DateUtils.getRelativeTimeSpanString(context, time);
        }
    }

    /**
     * Redirect for DateUtils.getRelativeTimeSpanString(J, J, J, I). A minimum resolution of a day or
     * more asks for a day label ("Today", "Tomorrow", "Yesterday"), which stays as it is.
     */
    public static CharSequence getRelativeTimeSpanString(long time, long now, long minResolution, int flags) {
        if (minResolution >= DateUtils.DAY_IN_MILLIS) {
            return DateUtils.getRelativeTimeSpanString(time, now, minResolution, flags);
        }
        try {
            return format(application(), time);
        } catch (Throwable failure) {
            return DateUtils.getRelativeTimeSpanString(time, now, minResolution, flags);
        }
    }

    /** The exact time text for [time] (epoch milliseconds), or null when it cannot be made. */
    public static String exact(Context context, long time) {
        try {
            return format(context != null ? context : application(), time);
        } catch (Throwable failure) {
            return null;
        }
    }

    /** The exact time text for [time] (epoch milliseconds) with the app's Context, or null. */
    public static String exact(long time) {
        return exact(null, time);
    }

    private static String format(Context context, long time) {
        final Calendar then = Calendar.getInstance();
        then.setTimeInMillis(time);
        final Calendar now = Calendar.getInstance();
        final boolean sameYear = then.get(Calendar.YEAR) == now.get(Calendar.YEAR);
        final boolean today = sameYear && then.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
        if (context == null) {
            final DateFormat format = today
                    ? DateFormat.getTimeInstance(DateFormat.SHORT)
                    : DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
            return format.format(new Date(time));
        }
        int flags = DateUtils.FORMAT_SHOW_TIME;
        if (!today) {
            flags |= DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_MONTH
                    | (sameYear ? DateUtils.FORMAT_NO_YEAR : DateUtils.FORMAT_SHOW_YEAR);
        }
        return DateUtils.formatDateTime(context, time, flags);
    }

    private static Context application() {
        Context context = application;
        if (context == null) {
            try {
                context = (Context) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                application = context;
            } catch (Throwable ignored) {
                // Without a Context the locale's java.text format is used.
            }
        }
        return context;
    }
}

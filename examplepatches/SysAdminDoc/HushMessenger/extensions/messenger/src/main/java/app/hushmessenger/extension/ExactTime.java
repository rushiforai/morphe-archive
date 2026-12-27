package app.hushmessenger.extension;

import android.content.Context;
import android.text.format.DateUtils;
import android.util.Log;

import java.util.Calendar;

/**
 * Exact times in your chat list (#372). Messenger writes how long ago a chat's last message came ("5m", "2h", "Mon")
 * next to each chat in the list. The patch hands that text and the time it was made from to {@link #text} right after
 * Messenger's formatter returns, and with the switch on the row shows the clock time instead: the time alone for today,
 * the weekday and time for the last six days, the date and time for earlier this year, and the date with its year for
 * older chats. Android's own date formats write it, so it follows the phone's language and its 12 or 24 hour setting.
 * [FULL] under it writes the numeric date with its year and the time for every chat instead.
 * Public, since the call comes from Messenger's own class in another package.
 */
public final class ExactTime {
    static final String KEY = "exact_time";
    /** Always show the date and time: every chat gets its full date and time, however recent (#372). */
    static final String FULL = "exact_time_full";
    /** Chats from this many days back show the weekday instead of the date. */
    static final int WEEKDAY_DAYS = 6;
    private static final String TAG = "HushMessenger";
    private static volatile boolean logged;

    private ExactTime() {}

    static void resetForTests() {
        logged = false;
    }

    /** The chat list time for a chat whose last message came at [millis]: Messenger's [stock] text with the switch off. */
    public static String text(String stock, long millis) {
        if (stock == null || millis <= 0) return stock;
        try {
            if (!Settings.wouldUse(KEY)) return stock;
            Context context = Settings.appContext;
            if (context == null) return stock;
            String exact = clockText(context, millis, System.currentTimeMillis(), Settings.preferences.getBoolean(FULL, false));
            Settings.enabled(KEY);
            if (!logged) {
                logged = true;
                Log.i(TAG, "exact_time: the chat list shows the time a chat's last message came");
            }
            return exact;
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Couldn't write the exact time in your chat list", error);
            return stock;
        }
    }

    /** The clock text for [millis] as it reads at [now]. */
    static String clockText(Context context, long millis, long now) {
        return clockText(context, millis, now, false);
    }

    /** The clock text for [millis] as it reads at [now], or with [full] its numeric date, year and time whenever it was. */
    static String clockText(Context context, long millis, long now, boolean full) {
        if (full) return DateUtils.formatDateTime(context, millis,
            DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR | DateUtils.FORMAT_NUMERIC_DATE | DateUtils.FORMAT_SHOW_TIME);
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(millis);
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(now);
        int flags;
        if (sameDay(then, today) || millis > now) {
            flags = DateUtils.FORMAT_SHOW_TIME;
        } else if (daysBefore(then, today) <= WEEKDAY_DAYS) {
            flags = DateUtils.FORMAT_SHOW_WEEKDAY | DateUtils.FORMAT_ABBREV_WEEKDAY | DateUtils.FORMAT_SHOW_TIME;
        } else if (then.get(Calendar.YEAR) == today.get(Calendar.YEAR)) {
            flags = DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_NO_YEAR | DateUtils.FORMAT_ABBREV_MONTH | DateUtils.FORMAT_SHOW_TIME;
        } else {
            flags = DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR | DateUtils.FORMAT_ABBREV_MONTH;
        }
        return DateUtils.formatDateTime(context, millis, flags);
    }

    private static boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    /** Whole calendar days from [then]'s date to [today]'s. */
    private static long daysBefore(Calendar then, Calendar today) {
        Calendar a = midnight(then), b = midnight(today);
        return Math.round((b.getTimeInMillis() - a.getTimeInMillis()) / (double) DateUtils.DAY_IN_MILLIS);
    }

    private static Calendar midnight(Calendar day) {
        Calendar out = (Calendar) day.clone();
        out.set(Calendar.HOUR_OF_DAY, 0);
        out.set(Calendar.MINUTE, 0);
        out.set(Calendar.SECOND, 0);
        out.set(Calendar.MILLISECOND, 0);
        return out;
    }
}

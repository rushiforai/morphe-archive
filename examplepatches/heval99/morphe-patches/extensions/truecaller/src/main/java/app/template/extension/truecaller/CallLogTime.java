package app.template.extension.truecaller;

import android.content.Context;
import android.text.format.DateFormat;

import java.util.Date;
import java.util.TimeZone;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Show the time on older calls": a call log row shows the time for today's calls, but only "Yesterday", the weekday or the
 * date for older ones. While the feature is on the time follows, in the phone's 12 or 24-hour format ("Yesterday, 14:05").
 */
@SuppressWarnings("unused")
public final class CallLogTime {
    static final String FEATURE = "truecaller.call_log_exact_time";
    private static final long DAY = 24 * 60 * 60 * 1000L;

    private CallLogTime() {
    }

    /** Called with the row's stock text; answers the text to show. */
    public static String withTime(Context context, long time, String stock) {
        try {
            if (!HevalSettings.isEnabled(FEATURE) || isToday(time, System.currentTimeMillis(), TimeZone.getDefault())) return stock;
            return join(stock, DateFormat.getTimeFormat(context).format(new Date(time)));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return stock;
        }
    }

    /** Truecaller's own test: both moments shifted by the zone's current offset, whole days compared. */
    static boolean isToday(long time, long now, TimeZone zone) {
        long offset = zone.getOffset(now);
        return (now + offset) / DAY == (time + offset) / DAY;
    }

    static String join(String stock, String clock) {
        return stock == null || stock.isEmpty() || clock.isEmpty() || stock.contains(clock) ? stock : stock + ", " + clock;
    }
}

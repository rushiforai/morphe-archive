package app.template.extension.hevalcontrols;

import java.util.Calendar;
import java.util.Set;

/**
 * The value of an hours setting ({@link Feature#KIND_HOURS}, 2026-12-24): one entry {@code HH:MM-HH:MM} in the
 * setting's list, so profiles, backups and resets treat it like any other list. An end before the start is on the
 * next day. Notification hooks ask {@link #active(String)}.
 */
@SuppressWarnings("unused")
public final class QuietHours {
    private static final int DAY = 24 * 60;

    private QuietHours() { }

    /** Whether it is now between the two times the user picked in {@code featureId}. False (stock) on any doubt. Never throws. */
    public static boolean active(String featureId) {
        try {
            int[] range = of(HevalSettings.getHidden(featureId));
            if (range == null) return false;
            Calendar now = Calendar.getInstance();
            return contains(range, now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(featureId, failure);
            return false;
        }
    }

    /** Start and end in minutes after midnight, or null when {@code picked} holds no valid range. */
    public static int[] of(Set<String> picked) {
        for (String key : picked) {
            int[] range = parse(key);
            if (range != null) return range;
        }
        return null;
    }

    /** Whether {@code minute} (after midnight) is in a range of {@link #of}. The start counts, the end does not. */
    public static boolean contains(int[] range, int minute) {
        return range[0] < range[1] ? minute >= range[0] && minute < range[1] : minute >= range[0] || minute < range[1];
    }

    /** The stored entry of a range, or null when it is not one (the same time twice, or outside a day). */
    public static String key(int from, int to) {
        if (from == to || from < 0 || to < 0 || from >= DAY || to >= DAY) return null;
        return time(from) + '-' + time(to);
    }

    static int[] parse(String key) {
        if (key == null || key.length() != 11 || key.charAt(5) != '-') return null;
        int from = minutes(key, 0), to = minutes(key, 6);
        return from < 0 || to < 0 || from == to ? null : new int[] {from, to};
    }

    private static int minutes(String key, int at) {
        for (int i = at; i < at + 5; i++) {
            char c = key.charAt(i);
            if (i == at + 2 ? c != ':' : c < '0' || c > '9') return -1;
        }
        int hour = (key.charAt(at) - '0') * 10 + key.charAt(at + 1) - '0';
        int minute = (key.charAt(at + 3) - '0') * 10 + key.charAt(at + 4) - '0';
        return hour > 23 || minute > 59 ? -1 : hour * 60 + minute;
    }

    private static String time(int minutes) {
        int hour = minutes / 60, minute = minutes % 60;
        return "" + (char) ('0' + hour / 10) + (char) ('0' + hour % 10) + ':' + (char) ('0' + minute / 10) + (char) ('0' + minute % 10);
    }
}

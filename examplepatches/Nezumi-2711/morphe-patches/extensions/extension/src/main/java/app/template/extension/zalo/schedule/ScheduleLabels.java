package app.template.extension.zalo.schedule;

import android.content.Context;
import android.text.format.DateFormat;

import java.util.Calendar;
import java.util.Date;

import app.template.extension.zalo.lock.ChatLock;

/** Words for scheduled messages, and dates for other lists. */
public final class ScheduleLabels {
    private ScheduleLabels() { }

    /** Monday first; the values are {@code Calendar.DAY_OF_WEEK}. */
    static final int[] WEEK = { Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
        Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY };

    static String day(int calendarDay, boolean vi) {
        String[] names = vi ? new String[] { "CN", "T2", "T3", "T4", "T5", "T6", "T7" }
            : new String[] { "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat" };
        return names[calendarDay - 1];
    }

    /** "Hôm nay", "T4, 30/12". */
    public static String date(long at, boolean vi) {
        String date = dateInText(at, vi);
        return Character.toUpperCase(date.charAt(0)) + date.substring(1);
    }

    /** As {@link #date}, inside a sentence: "hôm nay". */
    static String dateInText(long at, boolean vi) {
        Calendar time = Calendar.getInstance();
        int today = dayNumber(time);
        time.setTimeInMillis(at);
        int days = dayNumber(time) - today;
        String date = day(time.get(Calendar.DAY_OF_WEEK), vi) + ", " + DateFormat.format("d/M", time);
        if (days == 0) return vi ? "hôm nay" : "today";
        if (days == 1) return vi ? "ngày mai" : "tomorrow";
        return time.get(Calendar.YEAR) == Calendar.getInstance().get(Calendar.YEAR) ? date
            : date + "/" + time.get(Calendar.YEAR);
    }

    /** Counts calendar days, for the days between two dates. */
    static int dayNumber(Calendar time) {
        return (int) Math.floorDiv(time.getTimeInMillis() + time.get(Calendar.ZONE_OFFSET) + time.get(Calendar.DST_OFFSET),
            24L * 60 * 60 * 1000);
    }

    public static String clock(Context context, long at) {
        return DateFormat.getTimeFormat(context).format(new Date(at));
    }

    /** "18:30 hôm nay". */
    public static String time(Context context, long at, boolean vi) {
        return clock(context, at) + " " + dateInText(at, vi);
    }

    /** "Hằng ngày", "T2, T4 hằng tuần", or null for once. */
    static String repeat(int days, boolean vi) {
        if (days == 0) return null;
        if (days == ScheduleRules.EVERY_DAY) return vi ? "Hằng ngày" : "Every day";
        return vi ? weekdays(days, true) + " hằng tuần" : "Every " + weekdays(days, false);
    }

    /** "T2, T4". */
    static String weekdays(int days, boolean vi) {
        StringBuilder names = new StringBuilder();
        for (int day : WEEK) {
            if ((days & ScheduleRules.dayBit(day)) == 0) continue;
            if (names.length() > 0) names.append(", ");
            names.append(day(day, vi));
        }
        return names.toString();
    }

    /** The conversation's name; a locked chat is not named. */
    static String chat(String uid, boolean vi) {
        if (ChatLock.isLocked(uid)) return vi ? "Cuộc trò chuyện đã khóa" : "Locked chat";
        String name = ChatLock.displayName(uid);
        return name != null ? name : vi ? "Cuộc trò chuyện" : "Chat";
    }

    /** The text on one line, then what is attached. */
    static String content(ScheduledMessage message, boolean vi) {
        int photos = 0;
        int videos = 0;
        StringBuilder all = new StringBuilder();
        for (ScheduledMessage.Part part : message.parts) {
            if (ScheduledMessage.VIDEO.equals(part.type)) videos++;
            else if (part.isMedia()) photos++;
            else add(all, ScheduledMessage.TEXT.equals(part.type) ? part.text.trim().replaceAll("\\s+", " ") : part.name);
        }
        if (photos > 0) add(all, photos + (vi ? " ảnh" : photos == 1 ? " photo" : " photos"));
        if (videos > 0) add(all, videos + (vi ? " video" : videos == 1 ? " video" : " videos"));
        return all.toString();
    }

    private static void add(StringBuilder all, String next) {
        if (all.length() > 0) all.append(", ");
        all.append(next);
    }
}

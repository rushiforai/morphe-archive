package org.classicbudget.patch;

import java.util.*;
import java.util.regex.*;

/**
 * End date of a scheduled transaction (26.11, user decision).
 *
 * YNAB4 has no end date (docs/ANALIZA_ZLECEN_WINDOWS.md), so it is kept as a marker at the end of
 * the schedule's memo: "[koniec 2027-03-15]" (Polish phone) or "[end 2027-03-15]"; both are read.
 * The memo syncs to the desktop like any other edit and the user sees the end date there too.
 * The desktop copies the memo into every posted occurrence: that is accepted, it is not cleaned up.
 *
 * Rule: the last occurrence falls on or before the end date, for every frequency.
 * Enforcement without the desktop knowing about it: when only one occurrence is left, Plus turns
 * the schedule into "Once", which both the desktop and the original phone scheduler post once and
 * then delete natively. When the next date is already after the end, Plus removes the schedule.
 */
public final class ScheduleEnd {
    private ScheduleEnd() {}

    private static final Pattern MARKER = Pattern.compile(
        "\\s*\\[(?:koniec|end)[ :]+([0-9]{4}-[0-9]{2}-[0-9]{2})\\]", Pattern.CASE_INSENSITIVE);

    /** Safety bound for counting: Daily for 30 years. */
    static final int LIMIT = 11000;

    public static final String KEEP = "keep", MAKE_ONCE = "once", REMOVE = "remove";

    /** End date from the memo, or null. With several markers the last one wins. */
    public static String parse(String memo) {
        if (memo == null) return null;
        Matcher matcher = MARKER.matcher(memo);
        String found = null;
        while (matcher.find()) {
            if (valid(matcher.group(1))) found = matcher.group(1);
        }
        return found;
    }

    /** Memo as the user wrote it, without any marker. */
    public static String strip(String memo) {
        if (memo == null) return "";
        return MARKER.matcher(memo).replaceAll("").trim();
    }

    /** Memo with exactly one marker at its end; end null or empty means no end date. */
    public static String with(String memo, String end, boolean polish) {
        String text = strip(memo);
        if (end == null || end.trim().isEmpty()) return text;
        if (!valid(end)) throw new IllegalArgumentException(PlusLang.tr("End date: use YYYY-MM-DD.", "Data końca: wpisz RRRR-MM-DD."));
        String marker = "[" + (polish ? "koniec " : "end ") + end + "]";
        return text.isEmpty() ? marker : text + " " + marker;
    }

    public static boolean valid(String iso) {
        if (iso == null || !iso.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) return false;
        java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        format.setLenient(false);
        try {
            format.parse(iso);
            return true;
        } catch (java.text.ParseException bad) {
            return false;
        }
    }

    /** Occurrences from `date` (inclusive) up to `end` (inclusive). Without an end: -1. */
    public static int remaining(String date, String frequency, int twiceDay, String end) {
        if (end == null) return -1;
        if (!valid(date)) return -1;
        Calendar last = ReportData.day(end);
        Calendar current = ReportData.day(date);
        int firstDay = current.get(Calendar.DAY_OF_MONTH);
        int count = 0;
        while (current != null && !current.after(last) && count < LIMIT) {
            count++;
            current = ReportData.next(current, frequency, twiceDay, firstDay);
        }
        return count;
    }

    /** Date of the last occurrence on or before `end`, or null when there is none. */
    public static String last(String date, String frequency, int twiceDay, String end) {
        if (end == null || !valid(date)) return null;
        Calendar limit = ReportData.day(end);
        Calendar current = ReportData.day(date);
        int firstDay = current.get(Calendar.DAY_OF_MONTH);
        String found = null;
        int steps = 0;
        while (current != null && !current.after(limit) && steps < LIMIT) {
            found = ReportData.iso(current);
            current = ReportData.next(current, frequency, twiceDay, firstDay);
            steps++;
        }
        return found;
    }

    /** What Plus does with a schedule whose memo may carry an end date. */
    public static String action(String date, String frequency, int twiceDay, String memo) {
        String end = parse(memo);
        if (end == null) return KEEP;
        // A frequency this code does not know is left to the desktop rather than guessed.
        if (!Arrays.asList(ScheduledStore.FREQUENCIES).contains(frequency)) return KEEP;
        int left = remaining(date, frequency, twiceDay, end);
        // An unreadable date is never a reason to delete anything.
        if (left < 0) return KEEP;
        if (left == 0) return REMOVE;
        if (left == 1 && !"Once".equals(frequency)) return MAKE_ONCE;
        return KEEP;
    }
}

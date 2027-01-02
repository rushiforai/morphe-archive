package app.mapsvoice.extension.patchlog;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** How old the log's lines are, so that it clears itself (owner, 2027-01-01: it was very long). No Android in here. */
final class LogAge {
    /** Lines older than this go when the app starts. */
    static final long KEPT_MS = 2 * 24 * 60 * 60_000L;
    private static final long DAY = 24 * 60 * 60_000L;
    private static final Pattern TIME = Pattern.compile("^(\\d\\d)-(\\d\\d) (\\d\\d):(\\d\\d):(\\d\\d)");

    private LogAge() {
    }

    /**
     * Where the lines to keep start in [log]: at the first one younger than {@link #KEPT_MS} ([log]'s length: none is). Everything after
     * it stays, whatever its time: the car's clock can be wrong for a while after a start.
     */
    static int kept(String log, long now) {
        if (wrong(now)) return 0;
        int from = 0;
        while (from < log.length()) {
            Long time = time(log, from, now);
            if (time != null && time >= now - KEPT_MS) return from;
            int end = log.indexOf('\n', from);
            if (end < 0) break;
            from = end + 1;
        }
        return log.length();
    }

    /** The lines since the app last started: from the line that names it and its version. */
    static String lastStart(String log) {
        int mark = log.length();
        while ((mark = log.lastIndexOf(" ----- ", mark - 1)) >= 0) {
            int from = log.lastIndexOf('\n', mark) + 1, end = log.indexOf('\n', mark);
            String line = log.substring(from, end < 0 ? log.length() : end);
            if (TIME.matcher(line).find() && !line.contains(LastCrash.MARK) && !line.contains(" ----- Patch log ")) return log.substring(from);
            if (mark == 0) break;
        }
        return log;
    }

    /** The head unit doesn't know the date yet. */
    private static boolean wrong(long now) {
        Calendar today = new GregorianCalendar();
        today.setTimeInMillis(now);
        return today.get(Calendar.YEAR) < 2026;
    }

    /** The line's time; Android's log leaves out the year: last year's if it would be far ahead. */
    private static Long time(String log, int from, long now) {
        Matcher m = TIME.matcher(log.substring(from, Math.min(log.length(), from + 14)));
        if (!m.find()) return null;
        Calendar at = new GregorianCalendar();
        at.setTimeInMillis(now);
        int year = at.get(Calendar.YEAR);
        at.clear();
        at.set(year, Integer.parseInt(m.group(1)) - 1, Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4)),
                Integer.parseInt(m.group(5)));
        if (at.getTimeInMillis() > now + 180 * DAY) at.set(Calendar.YEAR, year - 1);
        return at.getTimeInMillis();
    }
}

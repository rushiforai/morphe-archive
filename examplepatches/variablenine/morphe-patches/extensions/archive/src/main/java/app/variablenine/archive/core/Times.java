package app.variablenine.archive.core;

/**
 * Times as Reddit's GraphQL writes them, to and from seconds since 1970 UTC.
 *
 * <p>Written out by hand because the forms Reddit uses ({@code +0000} without a colon,
 * six digits of fraction) are not all understood by one of the platform's parsers, and
 * because the Reddit app is strict the other way round: it refuses several forms that
 * look just as valid.</p>
 */
public final class Times {

    private Times() {
    }

    /**
     * Understands {@code 2025-01-02T03:04:05} followed by an optional fraction and an
     * optional zone ({@code Z}, {@code +0000}, {@code +00:00}, {@code -0800} ...).
     *
     * @return seconds since 1970 UTC, fractions dropped
     * @throws IllegalArgumentException for anything else
     */
    public static long parse(String text) {
        if (text == null || text.length() < 19) throw new IllegalArgumentException("time");
        if (text.charAt(4) != '-' || text.charAt(7) != '-' || text.charAt(10) != 'T'
                || text.charAt(13) != ':' || text.charAt(16) != ':') {
            throw new IllegalArgumentException("time");
        }
        int year = digits(text, 0, 4);
        int month = digits(text, 5, 7);
        int day = digits(text, 8, 10);
        int hour = digits(text, 11, 13);
        int minute = digits(text, 14, 16);
        int second = digits(text, 17, 19);
        if (month < 1 || month > 12 || day < 1 || day > 31 || hour > 23 || minute > 59 || second > 60) {
            throw new IllegalArgumentException("time");
        }

        int i = 19;
        int n = text.length();
        if (i < n && text.charAt(i) == '.') {
            i++;
            int from = i;
            while (i < n && text.charAt(i) >= '0' && text.charAt(i) <= '9') i++;
            if (i == from) throw new IllegalArgumentException("time");
        }
        long offset = 0;
        if (i < n) {
            char sign = text.charAt(i);
            if (sign == 'Z' && i == n - 1) {
                i = n;
            } else if (sign == '+' || sign == '-') {
                int hours;
                int minutes;
                if (n - i == 5) {
                    hours = digits(text, i + 1, i + 3);
                    minutes = digits(text, i + 3, i + 5);
                } else if (n - i == 6 && text.charAt(i + 3) == ':') {
                    hours = digits(text, i + 1, i + 3);
                    minutes = digits(text, i + 4, i + 6);
                } else {
                    throw new IllegalArgumentException("time");
                }
                if (hours > 18 || minutes > 59) throw new IllegalArgumentException("time");
                offset = (hours * 3600L + minutes * 60L) * (sign == '-' ? -1 : 1);
                i = n;
            }
        }
        if (i != n) throw new IllegalArgumentException("time");

        return daysSince1970(year, month, day) * 86400L + hour * 3600L + minute * 60L + second - offset;
    }

    /**
     * The one form the Reddit app is known to accept with a fraction:
     * {@code 2025-01-02T03:04:05.000000+0000}.
     *
     * @throws IllegalArgumentException for a time outside the years 0000 to 9999, which
     * cannot be written in that form. The app would refuse the page such a time is on.
     */
    public static String format(long seconds) {
        long days = Math.floorDiv(seconds, 86400L);
        int rest = (int) Math.floorMod(seconds, 86400L);

        // Days to a date in the Gregorian calendar (Howard Hinnant's civil_from_days).
        long z = days + 719468;
        long era = Math.floorDiv(z, 146097L);
        long dayOfEra = z - era * 146097;
        long yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365;
        long dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100);
        long mp = (5 * dayOfYear + 2) / 153;
        long day = dayOfYear - (153 * mp + 2) / 5 + 1;
        long month = mp < 10 ? mp + 3 : mp - 9;
        long year = yearOfEra + era * 400 + (month <= 2 ? 1 : 0);
        if (year < 0 || year > 9999) throw new IllegalArgumentException("time");

        StringBuilder out = new StringBuilder(31);
        pad(out, year, 4).append('-');
        pad(out, month, 2).append('-');
        pad(out, day, 2).append('T');
        pad(out, rest / 3600, 2).append(':');
        pad(out, rest % 3600 / 60, 2).append(':');
        pad(out, rest % 60, 2).append(".000000+0000");
        return out.toString();
    }

    private static long daysSince1970(int year, int month, int day) {
        // Howard Hinnant's days_from_civil.
        long y = month <= 2 ? year - 1 : year;
        long era = Math.floorDiv(y, 400L);
        long yearOfEra = y - era * 400;
        long dayOfYear = (153L * (month > 2 ? month - 3 : month + 9) + 2) / 5 + day - 1;
        long dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear;
        return era * 146097 + dayOfEra - 719468;
    }

    private static int digits(String text, int from, int to) {
        int value = 0;
        for (int i = from; i < to; i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') throw new IllegalArgumentException("time");
            value = value * 10 + (c - '0');
        }
        return value;
    }

    private static StringBuilder pad(StringBuilder out, long value, int width) {
        String digits = Long.toString(value);
        for (int i = digits.length(); i < width; i++) out.append('0');
        return out.append(digits);
    }
}

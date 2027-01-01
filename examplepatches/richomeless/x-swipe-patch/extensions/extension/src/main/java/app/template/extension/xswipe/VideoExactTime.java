package app.template.extension.xswipe;

import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Formats a post's exact time for the immersive video caption, Instagram style:
 * "6d 2h 48m ago" on the first line, "Dec 23, 1:47 PM" on the second
 * (relative on top, exact date below).
 *
 * Called from the stock date composable in place of X's own relative-date
 * formatter, so the text keeps the stock place, color and text style; only
 * the string changes. The argument is a kotlin.time.Instant, read through
 * reflection (its toEpochMilliseconds, obfuscated to e() in both supported
 * X versions) because the extension is compiled without X's classes.
 *
 * Collapsed, only the relative line shows; expanded shows both. The date
 * composable is shared between the two states, so the patch sets
 * {@link #setCollapsedOnly} around the collapsed call site. Composition
 * runs synchronously on the main thread, and the collapsed and expanded
 * call sites are different composer groups, each remembering its own
 * string, so the flag is never observed by the wrong state.
 */
public final class VideoExactTime {

    private static boolean collapsedOnly;

    private static volatile Class<?> cachedInstantClass;
    private static volatile Method cachedEpochMethod;

    private static final ThreadLocal<Calendar> THREAD_THEN = ThreadLocal.withInitial(Calendar::getInstance);
    private static final ThreadLocal<Calendar> THREAD_NOW = ThreadLocal.withInitial(Calendar::getInstance);
    private static final ThreadLocal<Date> THREAD_DATE = ThreadLocal.withInitial(Date::new);
    private static final ThreadLocal<LocaleFormats> THREAD_FORMATS = new ThreadLocal<>();

    private static final class LocaleFormats {
        final Locale locale;
        final Map<String, SimpleDateFormat> map = new HashMap<>(4);

        LocaleFormats(Locale locale) {
            this.locale = locale;
        }

        SimpleDateFormat get(String pattern) {
            SimpleDateFormat fmt = map.get(pattern);
            if (fmt == null) {
                fmt = new SimpleDateFormat(pattern, locale);
                map.put(pattern, fmt);
            }
            return fmt;
        }
    }

    private VideoExactTime() {
    }

    public static void setCollapsedOnly(boolean collapsed) {
        collapsedOnly = collapsed;
    }

    private static long toEpochMillis(Object instant) throws Exception {
        Class<?> ic = instant.getClass();
        Method m = cachedEpochMethod;
        if (cachedInstantClass != ic || m == null) {
            m = ic.getMethod("e");
            cachedEpochMethod = m;
            cachedInstantClass = ic;
        }
        return (Long) m.invoke(instant);
    }

    private static String formatDate(String pattern, long epochMillis) {
        Locale locale = Locale.getDefault();
        LocaleFormats formats = THREAD_FORMATS.get();
        if (formats == null || !locale.equals(formats.locale)) {
            formats = new LocaleFormats(locale);
            THREAD_FORMATS.set(formats);
        }
        Date date = THREAD_DATE.get();
        date.setTime(epochMillis);
        return formats.get(pattern).format(date);
    }

    public static String format(Object instant) {
        long epochMillis;
        try {
            epochMillis = toEpochMillis(instant);
        } catch (Exception e) {
            return "";
        }
        return format(epochMillis, System.currentTimeMillis(), collapsedOnly);
    }

    /**
     * Timeline post header form: stock shows one unit ("5h"); this keeps
     * the stock thresholds but adds the next unit down, so "5h 23m" and
     * "2d 3h". Under an hour the minute is already exact, and from a week
     * stock shows the date, so both stay as stock. No "ago": the header
     * has no room for it and stock does not show it either.
     */
    public static String formatTimeline(Object instant) {
        long epochMillis;
        try {
            epochMillis = toEpochMillis(instant);
        } catch (Exception e) {
            return "";
        }
        return formatTimeline(epochMillis, System.currentTimeMillis());
    }

    private static int pendingMaxWidth;
    private static Object currentLambda;
    private static final Map<Object, Integer> headerWidths =
            Collections.synchronizedMap(new WeakHashMap<>());

    /** Called at the start of the header MeasurePolicy with bounded maxWidth (or 0). */
    public static void setPendingMaxWidth(int maxWidth) {
        pendingMaxWidth = maxWidth;
    }

    /** Returns max(contentWidth, pendingMaxWidth) and stores it for this header lambda. */
    public static int expandHeaderWidth(Object lambda, int contentWidth) {
        int maxW = pendingMaxWidth;
        readSettings();
        int width = (pinTime && maxW > contentWidth && maxW < (Integer.MAX_VALUE / 2)) ? maxW : contentWidth;
        if (lambda != null) {
            headerWidths.put(lambda, width);
        }
        return width;
    }

    /** Marks which header placement lambda is currently running invoke(). */
    public static void setCurrentLambda(Object lambda) {
        currentLambda = lambda;
    }

    /** Pins timestampLayoutId to the far right edge without overlapping the username. */
    public static int timestampX(int naturalX, int timestampWidth) {
        Object lam = currentLambda;
        Integer headerW = lam != null ? headerWidths.get(lam) : null;
        if (headerW == null || headerW <= 0) {
            return naturalX;
        }
        int pinnedX = headerW - timestampWidth;
        readSettings();
        return pinTime && pinnedX > naturalX ? pinnedX : naturalX;
    }

    private static long settingsReadAt;
    private static boolean pinTime = true;
    private static boolean secondUnit = true;

    /** The header switches, re-read at most once a second: layout asks for them for every post. */
    private static void readSettings() {
        long now = System.currentTimeMillis();
        if (now - settingsReadAt < 1000L) return;
        settingsReadAt = now;
        pinTime = SwipeSettings.value(SwipeSettings.PIN_TIME, true);
        secondUnit = SwipeSettings.value(SwipeSettings.SECOND_UNIT, true);
    }

    /** Applies both switches to the header text ("· 13h 32m"). */
    public static String headerText(String text) {
        readSettings();
        if (pinTime && text.startsWith("\u00b7 ")) text = text.substring(2);
        if (!secondUnit) text = text.replaceFirst("([dh]) \\d+[hm]$", "$1");
        return text;
    }

    /** "13h 32m" / "1d 23h" with a thin gap before the small second unit. */
    public static String thinGap(String text) {
        return text.replaceFirst("([dh]) (?=\\d+[hm]$)", "$1\u2009");
    }

    /** Index where the small second unit starts (the thin gap), or -1. */
    public static int minutesStart(String text) {
        int gap = text.lastIndexOf('\u2009');
        return gap > 0 && (text.endsWith("m") || text.endsWith("h")) ? gap : -1;
    }

    static String formatTimeline(long epochMillis, long nowMillis) {
        long elapsedSeconds = (nowMillis - epochMillis) / 1000L;
        if (elapsedSeconds <= 0L) {
            return "now";
        }
        long days = elapsedSeconds / 86400L;
        long hours = (elapsedSeconds % 86400L) / 3600L;
        long minutes = (elapsedSeconds % 3600L) / 60L;
        if (days >= 7L) {
            Calendar then = THREAD_THEN.get();
            then.setTimeInMillis(epochMillis);
            Calendar now = THREAD_NOW.get();
            now.setTimeInMillis(nowMillis);
            String pattern = then.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                    ? "MMM d"
                    : "MMM d, yyyy";
            return formatDate(pattern, epochMillis);
        }
        if (days >= 1L) {
            // No zero part: exactly one day reads "24h", not "1d 0h".
            if (hours == 0L) {
                return days == 1L ? "24h" : days + "d";
            }
            return days + "d " + hours + "h";
        }
        if (hours >= 1L) {
            return minutes == 0L ? hours + "h" : hours + "h " + minutes + "m";
        }
        if (minutes >= 1L) {
            return minutes + "m";
        }
        return elapsedSeconds + "s";
    }

    static String format(long epochMillis, long nowMillis) {
        return format(epochMillis, nowMillis, false);
    }

    static String format(long epochMillis, long nowMillis, boolean relativeOnly) {
        Calendar then = THREAD_THEN.get();
        then.setTimeInMillis(epochMillis);
        Calendar now = THREAD_NOW.get();
        now.setTimeInMillis(nowMillis);

        String pattern = then.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                ? "MMM d, h:mm a"
                : "MMM d, yyyy, h:mm a";
        String absolute = formatDate(pattern, epochMillis);

        long elapsedSeconds = Math.max(0L, (nowMillis - epochMillis) / 1000L);
        long days = elapsedSeconds / 86400L;
        long hours = (elapsedSeconds % 86400L) / 3600L;
        long minutes = (elapsedSeconds % 3600L) / 60L;
        long seconds = elapsedSeconds % 60L;

        String relative;
        if (days >= 365L) {
            // Whole years of 365 days; the leftover days and hours stay exact.
            relative = (days / 365L) + "y " + (days % 365L) + "d " + hours + "h ago";
        } else if (days >= 1L) {
            // Covers a month and more too: total days, never a rounded month.
            relative = days + "d " + hours + "h " + minutes + "m ago";
        } else if (hours >= 1L) {
            relative = hours + "h " + minutes + "m ago";
        } else if (minutes >= 1L) {
            relative = minutes + "m ago";
        } else {
            relative = seconds + "s ago";
        }
        return relativeOnly ? relative : relative + "\n" + absolute;
    }
}

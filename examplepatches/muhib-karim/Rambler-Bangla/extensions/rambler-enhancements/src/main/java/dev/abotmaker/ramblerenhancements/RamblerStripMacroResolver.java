/*
 * Rambler Bangla - Pure dynamic slash macro & snippet placeholder resolver for Strip 2.0.
 *
 * Evaluates built-in dynamic slash macros (/date, /time, /now, /bdate) and expands
 * {{date}}, {{time}}, {{now}}, {{bdate}} placeholders inside custom /snippets using an
 * injectable clock/timezone so unit tests remain 100% deterministic and commit-time
 * evaluation is always live.
 */
package dev.abotmaker.ramblerenhancements;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Clock-injectable dynamic macro evaluator and compact chip preview formatter for Strip 2.0.
 */
public final class RamblerStripMacroResolver {
    public static final String MACRO_DATE = "/date";
    public static final String MACRO_TIME = "/time";
    public static final String MACRO_NOW = "/now";
    public static final String MACRO_BDATE = "/bdate";

    private static final String[] BUILTIN_MACROS = {
            MACRO_DATE,
            MACRO_TIME,
            MACRO_NOW,
            MACRO_BDATE
    };

    private static final int MAX_SNIPPET_PREVIEW_VALUE_CHARS = 10;

    public interface Clock {
        long nowMillis();

        TimeZone timeZone();
    }

    public static final Clock SYSTEM_CLOCK = new Clock() {
        @Override
        public long nowMillis() {
            return System.currentTimeMillis();
        }

        @Override
        public TimeZone timeZone() {
            return TimeZone.getDefault();
        }
    };

    public static final class MacroCandidate {
        public final String trigger;
        public final String value;
        public final String displayLabel;

        public MacroCandidate(String trigger, String value, String displayLabel) {
            this.trigger = trigger;
            this.value = value;
            this.displayLabel = displayLabel;
        }
    }

    private static volatile Clock defaultClock = SYSTEM_CLOCK;

    private RamblerStripMacroResolver() {
    }

    public static Clock fixedClock(final long epochMillis, final TimeZone timeZone) {
        final TimeZone tz = timeZone != null ? timeZone : TimeZone.getTimeZone("UTC");
        return new Clock() {
            @Override
            public long nowMillis() {
                return epochMillis;
            }

            @Override
            public TimeZone timeZone() {
                return tz;
            }
        };
    }

    public static Clock fixedUtcClock(long epochMillis) {
        return fixedClock(epochMillis, TimeZone.getTimeZone("UTC"));
    }

    static void setClockForTesting(Clock clock) {
        defaultClock = clock != null ? clock : SYSTEM_CLOCK;
    }

    static void resetClockForTesting() {
        defaultClock = SYSTEM_CLOCK;
    }

    static Clock activeClock() {
        return defaultClock;
    }

    public static boolean isBuiltInMacro(String token) {
        if (token == null) {
            return false;
        }
        String lower = token.trim().toLowerCase(Locale.US);
        return MACRO_DATE.equals(lower)
                || MACRO_TIME.equals(lower)
                || MACRO_NOW.equals(lower)
                || MACRO_BDATE.equals(lower);
    }

    public static String evaluateMacro(String trigger) {
        return evaluateMacro(trigger, defaultClock);
    }

    public static String evaluateMacro(String trigger, Clock clock) {
        if (trigger == null) {
            return null;
        }
        String lower = trigger.trim().toLowerCase(Locale.US);
        if (!isBuiltInMacro(lower)) {
            return null;
        }
        Calendar cal = calendarFor(clock != null ? clock : defaultClock);
        return evaluateMacroWithCalendar(lower, cal);
    }

    public static List<MacroCandidate> matchMacros(String slashPrefix, int maxResults) {
        return matchMacros(slashPrefix, maxResults, defaultClock);
    }

    public static List<MacroCandidate> matchMacros(
            String slashPrefix, int maxResults, Clock clock) {
        if (slashPrefix == null || !slashPrefix.startsWith("/") || maxResults <= 0) {
            return Collections.emptyList();
        }
        String lowerPrefix = slashPrefix.toLowerCase(Locale.US);
        Calendar cal = calendarFor(clock != null ? clock : defaultClock);
        List<MacroCandidate> out = new ArrayList<MacroCandidate>(
                Math.min(maxResults, BUILTIN_MACROS.length));
        for (String macro : BUILTIN_MACROS) {
            if (!macro.startsWith(lowerPrefix)) {
                continue;
            }
            String value = evaluateMacroWithCalendar(macro, cal);
            if (value != null) {
                out.add(new MacroCandidate(macro, value, formatMacroChip(macro, value)));
                if (out.size() >= maxResults) {
                    break;
                }
            }
        }
        return out;
    }

    public static String expandPlaceholders(String template) {
        return expandPlaceholders(template, defaultClock);
    }

    public static String expandPlaceholders(String template, Clock clock) {
        if (template == null || template.indexOf("{{") < 0) {
            return template;
        }
        Calendar cal = null;
        StringBuilder sb = new StringBuilder(template.length() + 16);
        int len = template.length();
        int i = 0;
        while (i < len) {
            int open = template.indexOf("{{", i);
            if (open < 0) {
                sb.append(template, i, len);
                break;
            }
            sb.append(template, i, open);
            int close = template.indexOf("}}", open + 2);
            if (close < 0) {
                sb.append(template, open, len);
                break;
            }
            String key = template.substring(open + 2, close).trim().toLowerCase(Locale.US);
            String macroTrigger = placeholderToMacroTrigger(key);
            if (macroTrigger != null) {
                if (cal == null) {
                    cal = calendarFor(clock != null ? clock : defaultClock);
                }
                String value = evaluateMacroWithCalendar(macroTrigger, cal);
                if (value != null) {
                    sb.append(value);
                } else {
                    sb.append(template, open, close + 2);
                }
            } else {
                sb.append(template, open, close + 2);
            }
            i = close + 2;
        }
        return sb.toString();
    }

    public static String formatMacroChip(String trigger, String value) {
        if (trigger == null) {
            return value == null ? "" : value;
        }
        if (value == null || value.isEmpty()) {
            return trigger;
        }
        return trigger + " \u2192 " + value;
    }

    /**
     * Renders a compact suggestion-strip chip preview for a custom {@code /snippet}, e.g.
     * {@code "/bkash → 017123456…"} or {@code "/hi → Hello"}.
     */
    public static String formatSnippetChip(String trigger, String expandedValue) {
        if (trigger == null) {
            return expandedValue == null ? "" : expandedValue;
        }
        if (expandedValue == null) {
            return trigger;
        }
        String singleLine = collapseWhitespace(expandedValue);
        if (singleLine.isEmpty()) {
            return trigger;
        }
        String preview;
        if (singleLine.length() > MAX_SNIPPET_PREVIEW_VALUE_CHARS) {
            int cut = MAX_SNIPPET_PREVIEW_VALUE_CHARS - 1;
            if (cut > 0 && Character.isHighSurrogate(singleLine.charAt(cut - 1))) {
                cut--;
            }
            preview = singleLine.substring(0, Math.max(1, cut)).trim() + "\u2026";
        } else {
            preview = singleLine;
        }
        return trigger + " \u2192 " + preview;
    }

    public static String toBengaliDigits(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (ch >= '0' && ch <= '9') {
                sb.append((char) ('\u09E6' + (ch - '0')));
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private static String placeholderToMacroTrigger(String key) {
        if ("date".equals(key)) {
            return MACRO_DATE;
        }
        if ("time".equals(key)) {
            return MACRO_TIME;
        }
        if ("now".equals(key)) {
            return MACRO_NOW;
        }
        if ("bdate".equals(key)) {
            return MACRO_BDATE;
        }
        return null;
    }

    private static Calendar calendarFor(Clock clock) {
        TimeZone tz = clock.timeZone();
        Calendar cal = Calendar.getInstance(tz != null ? tz : TimeZone.getDefault(), Locale.US);
        cal.setTimeInMillis(clock.nowMillis());
        return cal;
    }

    private static String evaluateMacroWithCalendar(String lowerTrigger, Calendar cal) {
        if (MACRO_DATE.equals(lowerTrigger)) {
            return formatIsoDate(cal);
        }
        if (MACRO_TIME.equals(lowerTrigger)) {
            return formatTime24(cal);
        }
        if (MACRO_NOW.equals(lowerTrigger)) {
            return formatIsoDate(cal) + " " + formatTime24(cal);
        }
        if (MACRO_BDATE.equals(lowerTrigger)) {
            return toBengaliDigits(formatIsoDate(cal));
        }
        return null;
    }

    private static String formatIsoDate(Calendar cal) {
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        StringBuilder sb = new StringBuilder(10);
        appendFourDigits(sb, year);
        sb.append('-');
        appendTwoDigits(sb, month);
        sb.append('-');
        appendTwoDigits(sb, day);
        return sb.toString();
    }

    private static String formatTime24(Calendar cal) {
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        StringBuilder sb = new StringBuilder(5);
        appendTwoDigits(sb, hour);
        sb.append(':');
        appendTwoDigits(sb, minute);
        return sb.toString();
    }

    private static void appendTwoDigits(StringBuilder sb, int value) {
        int v = Math.abs(value);
        if (v < 10) {
            sb.append('0');
        }
        sb.append(v);
    }

    private static void appendFourDigits(StringBuilder sb, int value) {
        int v = Math.abs(value);
        if (v < 1000) {
            sb.append('0');
        }
        if (v < 100) {
            sb.append('0');
        }
        if (v < 10) {
            sb.append('0');
        }
        sb.append(v);
    }

    private static String collapseWhitespace(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        boolean prevSpace = false;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (Character.isWhitespace(ch)) {
                if (sb.length() > 0 && !prevSpace) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else {
                sb.append(ch);
                prevSpace = false;
            }
        }
        int len = sb.length();
        if (len > 0 && sb.charAt(len - 1) == ' ') {
            sb.setLength(len - 1);
        }
        return sb.toString();
    }
}

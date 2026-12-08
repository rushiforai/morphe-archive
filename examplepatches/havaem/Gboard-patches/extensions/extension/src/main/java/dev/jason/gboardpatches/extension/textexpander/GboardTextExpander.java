package dev.jason.gboardpatches.extension.textexpander;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Shortcut storage format, trigger detection and template expansion; no Android types. */
public final class GboardTextExpander {
    public static final int MAX_SHORTCUT_LENGTH = 32;
    static final String CURSOR = "{cursor}";
    /**
     * Separates a shortcut from the apps it is limited to in a stored key. It counts as
     * whitespace, so it can never be part of a shortcut someone types.
     */
    static final char APP_SEPARATOR = '\u001F';
    // {date}, {time}, with an optional shift such as +7d or -2h and an optional :pattern.
    private static final Pattern DATE_TIME = Pattern.compile(
            "\\{(date|time)(?:([+-])(\\d{1,4})(min|[dwmyh]))?(?::([^{}]+))?\\}");

    private GboardTextExpander() { }

    /** Values for the template variables, read only when the template uses them. */
    public interface Variables {
        Calendar now();
        /** The date in the phone's short format. */
        String date(Date when);
        /** The time in the phone's short format. */
        String time(Date when);
        String clipboard();
    }

    public static final class Expansion {
        public final String text;
        /** Index in {@link #text} where the cursor goes, or -1 for the end. */
        public final int cursor;

        Expansion(String text, int cursor) {
            this.text = text;
            this.cursor = cursor;
        }
    }

    private static final String WRAP_OPEN = "([{<\"'`*_~“‘«「『";
    private static final String WRAP_CLOSE = ")]}>\"'`*_~”’»」』";

    /** The closing mark for a typed opening mark that wraps a selection, or null. */
    public static String wrapClose(Object typed) {
        String text = typed == null ? null : String.valueOf(typed);
        int index = text == null || text.length() != 1 ? -1 : WRAP_OPEN.indexOf(text.charAt(0));
        return index < 0 ? null : String.valueOf(WRAP_CLOSE.charAt(index));
    }

    /** The word just typed: the run of non-whitespace before the cursor, or null. */
    public static String trailingToken(CharSequence before) {
        if (before == null) return null;
        int end = before.length();
        int start = end;
        while (start > 0 && !Character.isWhitespace(before.charAt(start - 1))) start--;
        return start == end ? null : before.subSequence(start, end).toString();
    }

    /**
     * Shortcuts that start with the word being typed, ignoring case, for the suggestion row.
     * A single letter or digit is too common to suggest on; a single symbol such as ';' is not.
     */
    public static List<String> matchingShortcuts(Map<String, String> shortcuts, String token,
            int limit) {
        List<String> matches = new ArrayList<>();
        if (token == null || token.isEmpty() || shortcuts == null) return matches;
        if (token.length() == 1 && Character.isLetterOrDigit(token.charAt(0))) return matches;
        String typed = token.toLowerCase(Locale.ROOT);
        for (String shortcut : shortcuts.keySet()) {
            if (shortcut.toLowerCase(Locale.ROOT).startsWith(typed)) {
                matches.add(shortcut);
                if (matches.size() == limit) break;
            }
        }
        return matches;
    }

    public static Expansion expand(String template, Variables variables) {
        String text = dateTimes(template, variables);
        text = replace(text, "{clipboard}", variables::clipboard);
        int cursor = text.indexOf(CURSOR);
        if (cursor >= 0) text = text.replace(CURSOR, "");
        return new Expansion(text, cursor);
    }

    /** Fills every {date...} and {time...}; one with a bad shift or pattern stays as typed. */
    private static String dateTimes(String text, Variables variables) {
        Matcher matcher = DATE_TIME.matcher(text);
        if (!matcher.find()) return text;
        Calendar now = variables.now();
        StringBuffer out = new StringBuffer();
        do {
            String value = dateTime(matcher, now, variables);
            matcher.appendReplacement(out,
                    Matcher.quoteReplacement(value == null ? matcher.group() : value));
        } while (matcher.find());
        matcher.appendTail(out);
        return out.toString();
    }

    private static String dateTime(Matcher matcher, Calendar now, Variables variables) {
        Calendar when = (Calendar) now.clone();
        if (matcher.group(2) != null) {
            int amount = Integer.parseInt(matcher.group(3));
            if (matcher.group(2).equals("-")) amount = -amount;
            switch (matcher.group(4)) {
                case "d" -> when.add(Calendar.DAY_OF_MONTH, amount);
                case "w" -> when.add(Calendar.WEEK_OF_YEAR, amount);
                case "m" -> when.add(Calendar.MONTH, amount);
                case "y" -> when.add(Calendar.YEAR, amount);
                case "h" -> when.add(Calendar.HOUR_OF_DAY, amount);
                default -> when.add(Calendar.MINUTE, amount);
            }
        }
        boolean date = matcher.group(1).equals("date");
        String pattern = matcher.group(5);
        if (pattern == null) {
            return date ? variables.date(when.getTime()) : variables.time(when.getTime());
        }
        try {
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.getDefault());
            format.setTimeZone(when.getTimeZone());
            return format.format(when.getTime());
        } catch (IllegalArgumentException badPattern) {
            return null;
        }
    }

    /** The shortcut part of a stored key. */
    public static String name(String key) {
        int separator = key.indexOf(APP_SEPARATOR);
        return separator < 0 ? key : key.substring(0, separator);
    }

    /** Packages a stored key is limited to; empty means every app. */
    public static Set<String> apps(String key) {
        int separator = key.indexOf(APP_SEPARATOR);
        if (separator < 0) return Collections.emptySet();
        Set<String> apps = new LinkedHashSet<>();
        for (String app : key.substring(separator + 1).split(",")) {
            if (!app.isEmpty()) apps.add(app);
        }
        return apps;
    }

    public static String key(String name, Collection<String> apps) {
        if (apps == null || apps.isEmpty()) return name;
        return name + APP_SEPARATOR + String.join(",", apps);
    }

    /**
     * The shortcuts that apply in one app, shortcut to text, in list order. A shortcut limited
     * to this app wins over one with the same name for every app.
     */
    public static Map<String, String> forApp(Map<String, String> stored, String packageName) {
        Map<String, String> result = new LinkedHashMap<>();
        Set<String> specific = new HashSet<>();
        for (Map.Entry<String, String> entry : stored.entrySet()) {
            String name = name(entry.getKey());
            Set<String> apps = apps(entry.getKey());
            if (apps.isEmpty()) {
                if (!specific.contains(name)) result.put(name, entry.getValue());
            } else if (packageName != null && apps.contains(packageName)
                    && specific.add(name)) {
                result.put(name, entry.getValue());
            }
        }
        return result;
    }

    /** Drops accents and turns đ into d, for usernames, file names and plain SMS. */
    public static String stripAccents(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd').replace('Đ', 'D');
        return Normalizer.normalize(decomposed, Normalizer.Form.NFC);
    }

    private static String replace(String text, String token, Supplier<String> value) {
        if (!text.contains(token)) return text;
        String resolved = value.get();
        return text.replace(token, resolved == null ? "" : resolved);
    }

    /** A shortcut must be one word that fits the trigger lookback. */
    public static boolean validShortcut(String shortcut) {
        if (shortcut == null || shortcut.isEmpty() || shortcut.length() > MAX_SHORTCUT_LENGTH) {
            return false;
        }
        for (int i = 0; i < shortcut.length(); i++) {
            if (Character.isWhitespace(shortcut.charAt(i))) return false;
        }
        return true;
    }

    /**
     * Encodes shortcuts as lines of {@code shortcut TAB expansion}, with backslash, tab and
     * newline escaped, so the stored value stays readable in a backup.
     */
    public static String encode(Map<String, String> shortcuts) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, String> entry : shortcuts.entrySet()) {
            out.append(escape(entry.getKey())).append('\t').append(escape(entry.getValue()))
                    .append('\n');
        }
        return out.toString();
    }

    /** Insertion-ordered; malformed lines and invalid shortcuts are skipped. */
    public static Map<String, String> decode(String value) {
        Map<String, String> result = new LinkedHashMap<>();
        if (value == null || value.isEmpty()) return result;
        for (String line : value.split("\r?\n")) {
            int tab = line.indexOf('\t');
            if (tab <= 0) continue;
            String shortcut = unescape(line.substring(0, tab));
            if (validShortcut(name(shortcut))) {
                result.put(shortcut, unescape(line.substring(tab + 1)));
            }
        }
        return result;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
    }

    private static String unescape(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != '\\' || i + 1 == value.length()) {
                out.append(c);
                continue;
            }
            char next = value.charAt(++i);
            out.append(next == 't' ? '\t' : next == 'n' ? '\n' : next);
        }
        return out.toString();
    }
}

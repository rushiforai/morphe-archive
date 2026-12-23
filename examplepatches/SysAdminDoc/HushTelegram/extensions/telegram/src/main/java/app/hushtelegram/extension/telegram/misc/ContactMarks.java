/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Finds the phone numbers, @usernames and Telegram links to a person, group or channel in a piece
 * of text, for Hide names and photos (#130). Each find is a start and an end in the text.
 *
 * <p>When a number could go either way it counts as a phone number, since a block too many costs
 * less than one too few. Dates, times, amounts, IP addresses, email addresses and digits that are
 * part of a word don't count.
 */
final class ContactMarks {
    private ContactMarks() {}

    private static final String[] HOSTS = {"t.me", "telegram.me", "telegram.dog"};
    /** First parts of a Telegram link that lead to something other than a person, a group or a channel. */
    private static final Set<String> NOT_NAMES = new HashSet<>(Arrays.asList("addstickers", "addemoji", "addtheme",
            "setlanguage", "proxy", "socks", "share", "login", "giftcode", "invoice", "nft"));
    private static final int SHORTEST_NAME = 3;
    private static final int FEWEST_DIGITS = 7;
    private static final int MOST_DIGITS = 15;
    /** How many spaces, dashes and brackets can sit between two groups of a phone number, as in "(555) - 0100". */
    private static final int WIDEST_GAP = 3;

    /** Every find in [text], in order, with the ones that touch joined. */
    static List<int[]> find(CharSequence text) {
        if (text == null || text.length() == 0) return Collections.emptyList();
        List<int[]> found = new ArrayList<>();
        names(text, found);
        links(text, found);
        phones(text, found);
        return joined(found);
    }

    /** Whether [text] holds a link into Telegram of any kind. Its preview shows a name and a photo. */
    static boolean telegramLink(CharSequence text) {
        if (text == null) return false;
        String lower = text.toString().toLowerCase(Locale.ROOT);
        if (lower.contains("tg://")) return true;
        for (String host : HOSTS) {
            for (int at = lower.indexOf(host); at >= 0; at = lower.indexOf(host, at + 1)) if (hostAt(lower, at, host)) return true;
        }
        return false;
    }

    static List<int[]> joined(List<int[]> ranges) {
        List<int[]> sorted = new ArrayList<>(ranges);
        Collections.sort(sorted, (a, b) -> Integer.compare(a[0], b[0]));
        List<int[]> out = new ArrayList<>();
        for (int[] range : sorted) {
            int[] last = out.isEmpty() ? null : out.get(out.size() - 1);
            if (last != null && range[0] <= last[1]) last[1] = Math.max(last[1], range[1]);
            else out.add(new int[] {range[0], range[1]});
        }
        return out;
    }

    // @usernames

    private static void names(CharSequence text, List<int[]> found) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) != '@') continue;
            // The @ of an email address follows its first half.
            if (i > 0 && (wordChar(text.charAt(i - 1)) || text.charAt(i - 1) == '.' || text.charAt(i - 1) == '-' || text.charAt(i - 1) == '+')) continue;
            int end = nameEnd(text, i + 1);
            if (end - i - 1 >= SHORTEST_NAME && latin(text.charAt(i + 1))) found.add(new int[] {i, end});
        }
    }

    private static int nameEnd(CharSequence text, int from) {
        int end = from;
        while (end < text.length() && (latin(text.charAt(end)) || text.charAt(end) == '_' || (text.charAt(end) >= '0' && text.charAt(end) <= '9'))) end++;
        return end;
    }

    // Links

    private static void links(CharSequence text, List<int[]> found) {
        String lower = text.toString().toLowerCase(Locale.ROOT);
        // Lowercasing changes the length of a few letters, and then the places no longer line up.
        if (lower.length() != text.length()) lower = asciiLower(text);
        for (int at = lower.indexOf("tg://"); at >= 0; at = lower.indexOf("tg://", at + 1)) {
            if (at == 0 || !wordChar(lower.charAt(at - 1))) found.add(new int[] {at, linkEnd(lower, at)});
        }
        for (String host : HOSTS) {
            for (int at = lower.indexOf(host); at >= 0; at = lower.indexOf(host, at + 1)) {
                if (!hostAt(lower, at, host)) continue;
                int start = at;
                boolean named = false;
                if (at > 0 && lower.charAt(at - 1) == '.') {
                    // name.t.me
                    int from = at - 1;
                    while (from > 0 && (wordChar(lower.charAt(from - 1)) || lower.charAt(from - 1) == '-')) from--;
                    named = !lower.substring(from, at - 1).equals("www");
                    start = from;
                }
                int path = at + host.length() + 1;
                if (!named && path <= lower.length() && lower.charAt(path - 1) == '/') named = leadsToSomeone(lower, path);
                if (!named) continue;
                for (String scheme : new String[] {"https://", "http://"}) {
                    if (lower.startsWith(scheme, start - scheme.length())) start -= scheme.length();
                }
                found.add(new int[] {start, linkEnd(lower, at)});
            }
        }
    }

    /** Whether what follows t.me/ at [path] is a name, an invite, or a private chat's number. */
    private static boolean leadsToSomeone(String lower, int path) {
        if (lower.startsWith("+", path)) return path + 1 < lower.length() && !Character.isWhitespace(lower.charAt(path + 1));
        if (lower.startsWith("c/", path) || lower.startsWith("m/", path)) return true;
        int end = nameEnd(lower, path);
        return end - path >= SHORTEST_NAME && !NOT_NAMES.contains(lower.substring(path, end));
    }

    /** Whether the [host] at [at] stands on its own, not inside a longer host such as "pit.me" or "t.media". */
    private static boolean hostAt(String lower, int at, String host) {
        if (at > 0 && (wordChar(lower.charAt(at - 1)) || lower.charAt(at - 1) == '-' || lower.charAt(at - 1) == '@')) return false;
        int after = at + host.length();
        return after >= lower.length() || !(wordChar(lower.charAt(after)) || lower.charAt(after) == '-');
    }

    private static int linkEnd(String lower, int from) {
        int end = from;
        while (end < lower.length() && !Character.isWhitespace(lower.charAt(end)) && "<>\"'".indexOf(lower.charAt(end)) < 0) end++;
        while (end > from && ".,;:!?)".indexOf(lower.charAt(end - 1)) >= 0) end--;
        return end;
    }

    private static String asciiLower(CharSequence text) {
        StringBuilder out = new StringBuilder(text);
        for (int i = 0; i < out.length(); i++) {
            char c = out.charAt(i);
            if (c >= 'A' && c <= 'Z') out.setCharAt(i, (char) (c + 32));
        }
        return out.toString();
    }

    // Phone numbers

    private static void phones(CharSequence text, List<int[]> found) {
        int i = 0;
        while (i < text.length()) {
            int digit = firstDigit(text, i);
            if (digit < 0) {
                i++;
                continue;
            }
            int end = digit;
            int next = digit;
            while (next >= 0) {
                end = next;
                while (end < text.length() && Character.isDigit(text.charAt(end))) end++;
                next = nextGroup(text, end);
            }
            if (startsHere(text, i) && phone(text, i, end)) found.add(new int[] {i, end});
            i = end;
        }
    }

    /** The first digit of a number starting at [i] with a digit, a plus or a bracket, or -1. */
    private static int firstDigit(CharSequence text, int i) {
        int at = i;
        while (at < text.length() && at - i < 2 && (text.charAt(at) == '+' || text.charAt(at) == '(')) at++;
        return at < text.length() && Character.isDigit(text.charAt(at)) ? at : -1;
    }

    /** The first digit of the next group after a group ending at [end], or -1 when the number ends there. */
    private static int nextGroup(CharSequence text, int end) {
        for (int at = end; at < text.length() && at - end <= WIDEST_GAP; at++) {
            char c = text.charAt(at);
            if (Character.isDigit(c)) return at;
            if (!gap(c)) return -1;
        }
        return -1;
    }

    private static boolean gap(char c) {
        return blank(c) || c == '-' || c == '(' || c == ')' || c == '.' || (c >= 0x2010 && c <= 0x2015);
    }

    /** A space of any width on the same line. */
    private static boolean blank(char c) {
        return c == ' ' || c == '\t' || c == 0xA0 || c == 0x202F || (c >= 0x2000 && c <= 0x200A);
    }

    /** Whether what comes before [start] lets a phone number start there. */
    private static boolean startsHere(CharSequence text, int start) {
        if (start == 0) return true;
        char before = text.charAt(start - 1);
        if (wordChar(before)) return false;
        if (text.charAt(start) == '+') return true;
        if (before == '/' || before == '=') {
            String lead = text.subSequence(Math.max(0, start - 6), start).toString().toLowerCase(Locale.ROOT);
            return lead.endsWith("wa.me/") || lead.endsWith("phone=");
        }
        // The minutes of a time and the thousands of an amount, but not "tel:555".
        if (".,:".indexOf(before) >= 0) return start < 2 || !Character.isDigit(text.charAt(start - 2));
        return "@#%".indexOf(before) < 0 && Character.getType(before) != Character.CURRENCY_SYMBOL && before != 0x2116;
    }

    private static boolean phone(CharSequence text, int start, int end) {
        List<int[]> groups = groups(text, start, end);
        boolean plus = text.charAt(start) == '+' || (text.charAt(start) == '(' && start + 1 < end && text.charAt(start + 1) == '+');
        char after = end < text.length() ? text.charAt(end) : ' ';
        if (after == '@') return false;
        // Hours before a colon belong to a time, "12.21.2026 10:30".
        if (after == ':' && end + 1 < text.length() && Character.isDigit(text.charAt(end + 1)) && !plus) {
            groups.remove(groups.size() - 1);
            if (groups.isEmpty()) return false;
        }
        int digits = 0;
        for (int[] group : groups) digits += group[1] - group[0];
        if (wordChar(after) && !plus && (groups.size() == 1 || digits < 10)) return false;
        if (plus) return digits >= FEWEST_DIGITS;
        if (groups.size() == 1) {
            return digits >= FEWEST_DIGITS && digits <= MOST_DIGITS && !compactDate(text, groups.get(0));
        }
        digits -= dates(text, groups);
        return digits >= FEWEST_DIGITS && !address(text, groups) && !decimal(text, groups) && !amount(text, groups);
    }

    private static List<int[]> groups(CharSequence text, int start, int end) {
        List<int[]> groups = new ArrayList<>();
        for (int i = start; i < end; i++) {
            if (!Character.isDigit(text.charAt(i))) continue;
            int from = i;
            while (i < end && Character.isDigit(text.charAt(i))) i++;
            groups.add(new int[] {from, i});
        }
        return groups;
    }

    /** How many digits of [groups] belong to dates such as 12.21.2026 or 2026-12-21. */
    private static int dates(CharSequence text, List<int[]> groups) {
        int digits = 0;
        for (int i = 0; i + 2 < groups.size(); i++) {
            int[] a = groups.get(i), b = groups.get(i + 1), c = groups.get(i + 2);
            char mark = text.charAt(a[1]);
            if ((mark != '.' && mark != '-') || b[0] - a[1] != 1 || c[0] - b[1] != 1 || text.charAt(b[1]) != mark) continue;
            // Another group on the same mark makes it a longer number, not a date.
            if (i + 3 < groups.size() && text.charAt(c[1]) == mark) continue;
            if (i > 0 && text.charAt(a[0] - 1) == mark) continue;
            int first = value(text, a), second = value(text, b), third = value(text, c);
            boolean yearLast = a[1] - a[0] <= 2 && b[1] - b[0] <= 2 && (c[1] - c[0] == 4 || c[1] - c[0] == 2)
                    && first >= 1 && second >= 1 && first <= 31 && second <= 31 && (first <= 12 || second <= 12);
            boolean yearFirst = a[1] - a[0] == 4 && b[1] - b[0] <= 2 && c[1] - c[0] <= 2 && second >= 1 && second <= 12 && third >= 1 && third <= 31;
            if (!yearLast && !yearFirst) continue;
            digits += a[1] - a[0] + b[1] - b[0] + c[1] - c[0];
            i += 2;
        }
        return digits;
    }

    /** 20261221. */
    private static boolean compactDate(CharSequence text, int[] group) {
        if (group[1] - group[0] != 8) return false;
        int all = value(text, group);
        int year = all / 10000, month = all / 100 % 100, day = all % 100;
        return year >= 1900 && year < 2100 && month >= 1 && month <= 12 && day >= 1 && day <= 31;
    }

    /** 192.168.1.100. */
    private static boolean address(CharSequence text, List<int[]> groups) {
        if (groups.size() != 4) return false;
        for (int i = 0; i < 4; i++) {
            int[] group = groups.get(i);
            if (group[1] - group[0] > 3 || value(text, group) > 255) return false;
            if (i > 0 && (group[0] - groups.get(i - 1)[1] != 1 || text.charAt(group[0] - 1) != '.')) return false;
        }
        return true;
    }

    /** 3.14159265, but not 555.0100. */
    private static boolean decimal(CharSequence text, List<int[]> groups) {
        if (groups.size() != 2) return false;
        int[] whole = groups.get(0), part = groups.get(1);
        return part[0] - whole[1] == 1 && text.charAt(whole[1]) == '.' && !(whole[1] - whole[0] == 3 && part[1] - part[0] == 4);
    }

    /** 1 500 000 and 12.500.000. A local number in threes starts with three digits or a zero. */
    private static boolean amount(CharSequence text, List<int[]> groups) {
        int[] first = groups.get(0);
        if (first[1] - first[0] > 2 || Character.digit(text.charAt(first[0]), 10) == 0) return false;
        for (int i = 1; i < groups.size(); i++) {
            int[] group = groups.get(i);
            char mark = text.charAt(group[0] - 1);
            if (group[1] - group[0] != 3 || group[0] - groups.get(i - 1)[1] != 1 || !(blank(mark) || mark == '.')) return false;
        }
        return true;
    }

    private static int value(CharSequence text, int[] group) {
        int value = 0;
        for (int i = group[0]; i < group[1] && i < group[0] + 9; i++) value = value * 10 + Character.digit(text.charAt(i), 10);
        return value;
    }

    private static boolean latin(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    static boolean wordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    /** Whether [start] to [end] isn't part of a longer word. */
    static boolean alone(CharSequence text, int start, int end) {
        return edge(text, start) && edge(text, end);
    }

    /** Whether a word can end or start at [at]. In scripts written without spaces it can anywhere. */
    static boolean edge(CharSequence text, int at) {
        if (at <= 0 || at >= text.length()) return true;
        char before = text.charAt(at - 1), after = text.charAt(at);
        return !wordChar(before) || !wordChar(after) || unspaced(before) || unspaced(after);
    }

    private static boolean unspaced(char c) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(c);
        return Character.isIdeographic(c) || block == Character.UnicodeBlock.HIRAGANA || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.THAI || block == Character.UnicodeBlock.LAO || block == Character.UnicodeBlock.KHMER
                || block == Character.UnicodeBlock.MYANMAR || block == Character.UnicodeBlock.HANGUL_SYLLABLES;
    }
}

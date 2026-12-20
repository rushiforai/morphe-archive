package app.variablenine.archive.editor;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds, in a text somebody is writing, the signs of Reddit's markdown and what they
 * stand around: which letters will be bold, which a heading, and which signs will not be
 * there at all once the text is posted. Nothing is changed. The text is only read.
 *
 * <p>The rules are the ones of CommonMark as far as they are followed here, with what
 * Reddit adds: spoilers, superscript, and names of communities and people as links. What
 * a comment looks like in the end is decided by Reddit's servers. This is a likeness of
 * it for the eye, made on the phone, and it prefers to leave something as it is over
 * drawing it in a way it may not come out.</p>
 *
 * <p>Left out: tables, headings that are underlined instead of begun with a sign, lists
 * and quotes inside of each other, and links whose address stands somewhere else in the
 * text.</p>
 */
public final class Markdown {

    /** Signs that will not be in the comment: they say how something else is drawn. */
    public static final int MARK = 0;
    public static final int BOLD = 1;
    public static final int ITALIC = 2;
    public static final int STRIKE = 3;
    public static final int CODE = 4;
    public static final int SPOILER = 5;
    public static final int SUPER = 6;
    public static final int LINK = 7;
    public static final int QUOTE = 8;
    /** A heading of the first order. The ones below it follow, down to the sixth. */
    public static final int HEADING = 9;

    /** A text longer than this is left alone. Reddit takes no comment that long. */
    static final int LONGEST = 40_000;

    /** A piece of the text, from start to end without the end, and what it is. */
    public static final class Span {
        public final int start;
        public final int end;
        public final int kind;

        Span(int start, int end, int kind) {
            this.start = start;
            this.end = end;
            this.kind = kind;
        }

        @Override
        public String toString() {
            return kind + ":" + start + "-" + end;
        }
    }

    /** A row of the same sign that may begin or end something drawn differently. */
    private static final class Run {
        final char sign;
        /** How many signs it had. */
        final int length;
        /** Where its unused signs begin, and how many are left. */
        int at;
        int left;
        final boolean opens;
        final boolean closes;

        Run(char sign, int at, int length, boolean opens, boolean closes) {
            this.sign = sign;
            this.at = at;
            this.length = length;
            this.left = length;
            this.opens = opens;
            this.closes = closes;
        }
    }

    private final CharSequence text;
    private final int length;
    private final List<Span> found = new ArrayList<>();

    private Markdown(CharSequence text) {
        this.text = text;
        this.length = text.length();
    }

    /** @return what was found, in no particular order. Empty for a text without any of it. Never throws. */
    public static List<Span> scan(CharSequence text) {
        try {
            if (text == null || text.length() > LONGEST) return new ArrayList<>();
            Markdown markdown = new Markdown(text);
            markdown.blocks();
            return markdown.found;
        } catch (RuntimeException e) {
            return new ArrayList<>();
        }
    }

    private void add(int start, int end, int kind) {
        if (start >= 0 && end > start && end <= length) found.add(new Span(start, end, kind));
    }

    // ---- lines -------------------------------------------------------------------------------------

    private void blocks() {
        int at = 0;
        // The lines of a paragraph are read as one: what begins on one line may end on the next.
        int paragraph = -1;
        int paragraphEnd = -1;
        char fence = 0;
        int fenceLength = 0;
        // Under an entry of a list, lines that are set in belong to the entry.
        boolean listed = false;
        while (at < length) {
            int end = at;
            while (end < length && text.charAt(end) != '\n') end++;
            int first = at;
            int indent = 0;
            while (first < end && (text.charAt(first) == ' ' || text.charAt(first) == '\t')) {
                indent += text.charAt(first) == '\t' ? 4 : 1;
                first++;
            }

            if (fence != 0) {
                if (indent < 4 && row(first, end, fence) >= fenceLength && blank(first + row(first, end, fence), end)) {
                    add(first, end, MARK);
                    fence = 0;
                } else {
                    add(at, end, CODE);
                }
            } else if (first == end) {
                paragraph = inline(paragraph, paragraphEnd);
            } else if (indent >= 4 && paragraph < 0 && !listed) {
                // Four spaces in front, and not in the middle of a paragraph: code.
                add(first, end, CODE);
            } else if (indent < 4 && fenceAt(first, end) > 0) {
                paragraph = inline(paragraph, paragraphEnd);
                add(first, end, MARK);
                fence = text.charAt(first);
                fenceLength = fenceAt(first, end);
            } else if (indent < 4 && rule(first, end)) {
                paragraph = inline(paragraph, paragraphEnd);
                add(first, end, MARK);
            } else if (indent < 4 && heading(first, end) > 0) {
                paragraph = inline(paragraph, paragraphEnd);
                int level = heading(first, end);
                int words = first + level;
                while (words < end && space(words)) words++;
                add(first, words, MARK);
                // Signs behind the words close the heading and are not part of it.
                int stop = end;
                while (stop > words && space(stop - 1)) stop--;
                int closing = stop;
                while (closing > words && text.charAt(closing - 1) == '#') closing--;
                if (closing < stop && (closing == words || space(closing - 1))) {
                    add(closing, stop, MARK);
                    stop = closing;
                    while (stop > words && space(stop - 1)) stop--;
                }
                add(words, stop, HEADING + level - 1);
                inline(words, stop);
            } else {
                // The signs of a quote and of a list stand in front of a line's words.
                int from = first;
                boolean begins = false;
                boolean quote = false;
                while (from < end && text.charAt(from) == '>' && !(from + 1 < end && text.charAt(from + 1) == '!')) {
                    add(from, from + 1, MARK);
                    from++;
                    if (from < end && text.charAt(from) == ' ') from++;
                    quote = true;
                    begins = true;
                }
                int item = afterListSign(from, end);
                if (item >= 0) {
                    from = item;
                    begins = true;
                    listed = true;
                } else if (indent < 2) {
                    listed = false;
                }
                if (quote) add(from, end, QUOTE);
                if (begins || paragraph < 0) {
                    inline(paragraph, paragraphEnd);
                    paragraph = from;
                }
                paragraphEnd = end;
            }
            at = end + 1;
        }
        inline(paragraph, paragraphEnd);
    }

    private boolean space(int at) {
        char c = text.charAt(at);
        return c == ' ' || c == '\t';
    }

    private boolean blank(int from, int to) {
        for (int i = from; i < to; i++) {
            if (!space(i)) return false;
        }
        return true;
    }

    /** How many times a sign stands in a row from here. */
    private int row(int from, int to, char sign) {
        int at = from;
        while (at < to && text.charAt(at) == sign) at++;
        return at - from;
    }

    /** @return the length of the fence a block of code begins with here. 0: none. */
    private int fenceAt(int first, int end) {
        char sign = text.charAt(first);
        if (sign != '`' && sign != '~') return 0;
        int signs = row(first, end, sign);
        if (signs < 3) return 0;
        if (sign == '`') {
            // What follows names the language, and has none of the sign in it.
            for (int i = first + signs; i < end; i++) {
                if (text.charAt(i) == '`') return 0;
            }
        }
        return signs;
    }

    /** A line of three or more of the same of these signs and nothing else: a rule across the page. */
    private boolean rule(int first, int end) {
        char sign = text.charAt(first);
        if (sign != '-' && sign != '*' && sign != '_') return false;
        int signs = 0;
        for (int i = first; i < end; i++) {
            if (text.charAt(i) == sign) signs++;
            else if (!space(i)) return false;
        }
        return signs >= 3;
    }

    /** @return the order of the heading that begins here, 1 to 6. 0: none does. */
    private int heading(int first, int end) {
        int signs = row(first, end, '#');
        if (signs < 1 || signs > 6) return 0;
        return first + signs == end || space(first + signs) ? signs : 0;
    }

    /** @return where the words of a list's entry begin, if a list's sign stands here. -1: none does. */
    private int afterListSign(int from, int end) {
        if (from >= end) return -1;
        int at = from;
        char c = text.charAt(at);
        if (c == '-' || c == '+' || c == '*') {
            at++;
        } else {
            while (at < end && at - from < 9 && text.charAt(at) >= '0' && text.charAt(at) <= '9') at++;
            if (at == from || at >= end || (text.charAt(at) != '.' && text.charAt(at) != ')')) return -1;
            at++;
        }
        if (at >= end || !space(at)) return -1;
        while (at < end && space(at)) at++;
        return at;
    }

    // ---- within a paragraph ------------------------------------------------------------------------

    /** Reads the words from here to there. @return -1, for whoever keeps where a paragraph began */
    private int inline(int from, int to) {
        if (from < 0 || to <= from) return -1;
        List<Run> runs = new ArrayList<>();
        List<Integer> brackets = new ArrayList<>();
        int spoiler = -1;
        int at = from;
        while (at < to) {
            char c = text.charAt(at);
            if (c == '\\' && at + 1 < to && punctuation(text.charAt(at + 1))) {
                add(at, at + 1, MARK);
                at += 2;
            } else if (c == '`') {
                int signs = row(at, to, '`');
                int close = closingTicks(at + signs, to, signs);
                if (close >= 0) {
                    add(at, at + signs, MARK);
                    add(at + signs, close, CODE);
                    add(close, close + signs, MARK);
                    at = close + signs;
                } else {
                    at += signs;
                }
            } else if (c == '>' && at + 1 < to && text.charAt(at + 1) == '!') {
                if (spoiler < 0) spoiler = at;
                at += 2;
            } else if (c == '!' && at + 1 < to && text.charAt(at + 1) == '<' && spoiler >= 0) {
                add(spoiler, spoiler + 2, MARK);
                add(spoiler + 2, at, SPOILER);
                add(at, at + 2, MARK);
                spoiler = -1;
                at += 2;
            } else if (c == '[') {
                brackets.add(at);
                at++;
            } else if (c == ']' && !brackets.isEmpty()) {
                int open = brackets.remove(brackets.size() - 1);
                int close = at + 1 < to && text.charAt(at + 1) == '(' ? closingParenthesis(at + 2, to) : -1;
                if (close >= 0 && at > open + 1) {
                    // An address among the words of a link is part of that link, not one of its own.
                    for (int i = found.size() - 1; i >= 0; i--) {
                        Span inside = found.get(i);
                        if (inside.kind == LINK && inside.start > open && inside.end <= at) found.remove(i);
                    }
                    add(open, open + 1, MARK);
                    add(open + 1, at, LINK);
                    add(at, close + 1, MARK);
                    at = close + 1;
                } else {
                    at++;
                }
            } else if (c == '^' && at + 1 < to && !Character.isWhitespace(text.charAt(at + 1))) {
                if (text.charAt(at + 1) == '(') {
                    int close = closingParenthesis(at + 2, to);
                    if (close >= 0) {
                        add(at, at + 2, MARK);
                        add(at + 2, close, SUPER);
                        add(close, close + 1, MARK);
                        at += 2;
                        continue;
                    }
                }
                int word = at + 1;
                while (word < to && !Character.isWhitespace(text.charAt(word))) word++;
                add(at, at + 1, MARK);
                add(at + 1, word, SUPER);
                at++;
            } else if (c == '*' || c == '_' || c == '~') {
                int signs = row(at, to, c);
                runs.add(run(c, at, signs, from, to));
                at += signs;
            } else if (boundary(at, from)) {
                int address = addressEnd(at, to, !brackets.isEmpty());
                if (address > at) {
                    add(at, address, LINK);
                    at = address;
                } else {
                    at++;
                }
            } else {
                at++;
            }
        }
        pair(runs);
        return -1;
    }

    private static boolean punctuation(char c) {
        if (c < 128) {
            return (c >= '!' && c <= '/') || (c >= ':' && c <= '@') || (c >= '[' && c <= '`') || (c >= '{' && c <= '~');
        }
        switch (Character.getType(c)) {
            case Character.CONNECTOR_PUNCTUATION:
            case Character.DASH_PUNCTUATION:
            case Character.START_PUNCTUATION:
            case Character.END_PUNCTUATION:
            case Character.INITIAL_QUOTE_PUNCTUATION:
            case Character.FINAL_QUOTE_PUNCTUATION:
            case Character.OTHER_PUNCTUATION:
            case Character.MATH_SYMBOL:
            case Character.CURRENCY_SYMBOL:
            case Character.MODIFIER_SYMBOL:
            case Character.OTHER_SYMBOL:
                return true;
            default:
                return false;
        }
    }

    /** @return where a row of exactly so many of the sign for code begins, from here on. -1: nowhere. */
    private int closingTicks(int from, int to, int signs) {
        int at = from;
        while (at < to) {
            if (text.charAt(at) != '`') {
                at++;
                continue;
            }
            int row = row(at, to, '`');
            if (row == signs) return at;
            at += row;
        }
        return -1;
    }

    /** @return where the parenthesis closes that was opened in front of here, on the same line. -1: nowhere. */
    private int closingParenthesis(int from, int to) {
        int open = 1;
        for (int at = from; at < to; at++) {
            char c = text.charAt(at);
            if (c == '\n') return -1;
            if (c == '\\') at++;
            else if (c == '(') open++;
            else if (c == ')' && --open == 0) return at;
        }
        return -1;
    }

    /** Whether a word can begin here: nothing in front, or something that is neither letter nor digit nor a slash. */
    private boolean boundary(int at, int from) {
        if (at == from) return true;
        char before = text.charAt(at - 1);
        return !Character.isLetterOrDigit(before) && before != '/' && before != '_';
    }

    private boolean starts(int at, int to, String with) {
        if (at + with.length() > to) return false;
        for (int i = 0; i < with.length(); i++) {
            if (Character.toLowerCase(text.charAt(at + i)) != with.charAt(i)) return false;
        }
        return true;
    }

    /**
     * @return where the address ends that begins here: one of the web, or the name of a
     *         community or a person the way Reddit links them. The place itself: none begins here.
     * @param bracketed whether it stands in the words of a link, which end at a bracket
     */
    private int addressEnd(int at, int to, boolean bracketed) {
        int scheme = starts(at, to, "https://") ? 8 : starts(at, to, "http://") ? 7 : 0;
        if (scheme > 0) {
            int end = at;
            while (end < to && !Character.isWhitespace(text.charAt(end)) && text.charAt(end) != '<'
                    && !(bracketed && text.charAt(end) == ']')) {
                end++;
            }
            // What ends a sentence or closes a bracket around the address is not part of it.
            while (end > at) {
                char last = text.charAt(end - 1);
                if (last == '.' || last == ',' || last == ';' || last == ':' || last == '!' || last == '?'
                        || last == ')' || last == ']' || last == '"' || last == '\'' || last == '*' || last == '_'
                        || last == '~') {
                    end--;
                } else {
                    break;
                }
            }
            return end > at + scheme ? end : at;
        }
        int name = at;
        if (name < to && text.charAt(name) == '/') name++;
        if (name + 2 >= to || text.charAt(name + 1) != '/') return at;
        char kind = text.charAt(name);
        if (kind != 'r' && kind != 'u') return at;
        int end = name + 2;
        while (end < to && (Character.isLetterOrDigit(text.charAt(end)) || text.charAt(end) == '_'
                || (kind == 'u' && text.charAt(end) == '-'))) {
            end++;
        }
        return end - (name + 2) >= 2 ? end : at;
    }

    // ---- bold, italics, struck through -------------------------------------------------------------

    private boolean white(int at, int from, int to) {
        return at < from || at >= to || Character.isWhitespace(text.charAt(at));
    }

    private boolean mark(int at, int from, int to) {
        return at >= from && at < to && punctuation(text.charAt(at));
    }

    private Run run(char sign, int at, int signs, int from, int to) {
        int before = at - 1;
        int after = at + signs;
        boolean left = !white(after, from, to)
                && (!mark(after, from, to) || white(before, from, to) || mark(before, from, to));
        boolean right = !white(before, from, to)
                && (!mark(before, from, to) || white(after, from, to) || mark(after, from, to));
        if (sign == '_') {
            // Inside a word it is a letter like any other: snake_case_names stay as they are.
            return new Run(sign, at, signs, left && (!right || mark(before, from, to)),
                    right && (!left || mark(after, from, to)));
        }
        return new Run(sign, at, signs, left, right);
    }

    /** Puts together the rows that begin something with the rows that end it, the nearest first. */
    private void pair(List<Run> runs) {
        for (int c = 0; c < runs.size(); c++) {
            Run closer = runs.get(c);
            if (!closer.closes || closer.left == 0) continue;
            for (int o = c - 1; o >= 0; o--) {
                Run opener = runs.get(o);
                if (opener.sign != closer.sign || !opener.opens || opener.left == 0) continue;
                int use;
                int kind;
                if (closer.sign == '~') {
                    // Two of them strike a text through. One alone is a sign like any other.
                    if (opener.left < 2 || closer.left < 2) continue;
                    use = 2;
                    kind = STRIKE;
                } else {
                    // A row that could do both does not pair with one whose length adds up
                    // with its own to a multiple of three, unless both are such multiples.
                    if ((opener.closes || closer.opens) && (opener.length + closer.length) % 3 == 0
                            && !(opener.length % 3 == 0 && closer.length % 3 == 0)) {
                        continue;
                    }
                    use = opener.left >= 2 && closer.left >= 2 ? 2 : 1;
                    kind = use == 2 ? BOLD : ITALIC;
                }
                // The opener's innermost signs and the closer's first ones.
                int open = opener.at + opener.left - use;
                add(open, open + use, MARK);
                add(open + use, closer.at, kind);
                add(closer.at, closer.at + use, MARK);
                opener.left -= use;
                closer.at += use;
                closer.left -= use;
                // What stands between the two can pair with nothing outside of them.
                for (int between = o + 1; between < c; between++) runs.get(between).left = 0;
                // The same row may end something else with the signs it has left.
                if (closer.left > 0) c--;
                break;
            }
        }
    }
}

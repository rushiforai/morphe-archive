package dev.abotmaker.ramblerenhancements;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Finds which words of a cloud dictation are new. Gboard either inserts only the new words, or
 * hands over the whole text of the box with the changes in it, and only the new words may count.
 */
final class RamblerDictationDiff {
    /** What Gboard is about to do with the text it hands over. */
    enum Kind {
        /** Not known, as the patch didn't find Gboard's own answer in this version. */
        UNKNOWN,
        /** It only holds new words, even if they repeat what is there already. */
        APPENDED,
        /** It is the whole text, which takes the place of what is there. */
        REPLACED
    }

    /** More than this is too slow to compare word by word while the keyboard waits. */
    private static final long MAX_COMPARISONS = 1_000_000L;

    /** With changes around it, fewer new words than this are part of the change. */
    private static final int MIN_DICTATED_WORDS = 5;
    /** With changes around it, a dictation has more than this many new words for each change. */
    private static final int MAX_CHANGED_SHARE = 3;

    private static final class Token {
        final String key;
        final int start;
        final int end;

        Token(String key, int start, int end) {
            this.key = key;
            this.start = start;
            this.end = end;
        }
    }

    private RamblerDictationDiff() {
    }

    static final class Result {
        /** The words that were not in the text box before. */
        final String newWords;
        /** The user changed what was there, so most of what they said is not in the text. */
        final boolean edit;

        Result(String newWords, boolean edit) {
            this.newWords = newWords;
            this.edit = edit;
        }
    }

    /**
     * Compares {@code committed} with the text box before it: {@code before} the cursor or the
     * selection, {@code selected}, and {@code after} it. Each of them can be null.
     */
    static Result compare(
            String committed, String before, String selected, String after, Kind kind) {
        if (committed == null || committed.trim().isEmpty()) {
            return new Result("", false);
        }
        if (kind == Kind.APPENDED) {
            return new Result(committed, false);
        }
        String head = before == null ? "" : before;
        String middle = selected == null ? "" : selected;
        String tail = after == null ? "" : after;
        List<Token> words = tokens(committed);
        List<Token> existing = tokens(head + middle + tail);
        if (words.isEmpty() || existing.isEmpty()) {
            return new Result(committed, false);
        }
        int[] match = matches(words, existing);
        if (kind == Kind.REPLACED || isWholeText(match, existing.size())) {
            return new Result(without(committed, words, match),
                    isEdit(match, existing, head.length(), head.length() + middle.length()));
        }
        // Gboard may have looked at the current paragraph only.
        String paragraphHead = head.substring(head.lastIndexOf('\n') + 1);
        String paragraphTail = tail.indexOf('\n') < 0 ? tail : tail.substring(0, tail.indexOf('\n'));
        List<Token> inParagraph = tokens(paragraphHead + middle + paragraphTail);
        if (!inParagraph.isEmpty() && inParagraph.size() < existing.size()) {
            match = matches(words, inParagraph);
            if (isWholeText(match, inParagraph.size())) {
                return new Result(without(committed, words, match),
                        isEdit(match, inParagraph, paragraphHead.length(),
                                paragraphHead.length() + middle.length()));
            }
        }
        return new Result(committed, false);
    }

    /**
     * Without Gboard's own answer: the text is only taken for the whole box if most of what was
     * there came back. If nothing in it is new, the user more likely said the same thing again.
     */
    private static boolean isWholeText(int[] match, int existingWords) {
        int same = 0;
        for (int m : match) {
            if (m >= 0) {
                same++;
            }
        }
        return same < match.length && same >= 2 && same * 3 > existingWords * 2;
    }

    /**
     * Whether the user asked for a change, instead of dictating at the cursor. Rambler can also
     * correct a word nearby while the user dictates, so a long dictation with a few of those is
     * no edit.
     */
    private static boolean isEdit(int[] match, List<Token> existing, int from, int to) {
        int cursor = 0;
        int selectionEnd = 0;
        for (Token token : existing) {
            if (token.start < from) {
                cursor++;
            }
            if (token.start < to) {
                selectionEnd++;
            }
        }
        int dictated = 0;
        int changed = 0;
        if (selectionEnd > cursor) {
            // What was selected is what the user wanted to change.
            changed = selectionEnd - cursor;
            for (int m : match) {
                if (m < 0) {
                    dictated++;
                } else if (m >= cursor && m < selectionEnd) {
                    changed--;
                }
            }
        } else {
            int previous = -1;
            boolean anyKept = false;
            for (int i = 0; i <= match.length; ) {
                int added = 0;
                while (i < match.length && match[i] < 0) {
                    added++;
                    i++;
                }
                int next = i < match.length ? match[i] : existing.size();
                anyKept |= i < match.length;
                int removed = next - previous - 1;
                if (previous < 0 || i == match.length) {
                    // The text box can go on past what Gboard looked at, and that is not removed.
                    removed = Math.min(removed, added);
                }
                changed += removed;
                if (previous < cursor && cursor <= next) {
                    dictated += added;
                } else {
                    changed += added;
                }
                previous = next;
                i++;
            }
            if (!anyKept) {
                return true;
            }
        }
        return changed > 0
                && (dictated < MIN_DICTATED_WORDS || dictated <= changed * MAX_CHANGED_SHARE);
    }

    /** Joins the words that are new, with the punctuation between neighbors as it was. */
    private static String without(String text, List<Token> words, int[] match) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < match.length; i++) {
            if (match[i] >= 0) {
                continue;
            }
            int last = i;
            while (last + 1 < match.length && match[last + 1] < 0) {
                last++;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(text, words.get(i).start, words.get(last).end);
            i = last;
        }
        return out.toString();
    }

    /**
     * For each word, where it was in the text box before, or -1 if it is new. Finds the most words
     * both texts have in the same order.
     */
    private static int[] matches(List<Token> words, List<Token> existing) {
        int n = words.size();
        int m = existing.size();
        int[] match = new int[n];
        Arrays.fill(match, -1);
        int head = 0;
        while (head < n && head < m && words.get(head).key.equals(existing.get(head).key)) {
            match[head] = head;
            head++;
        }
        int tail = 0;
        while (tail < n - head && tail < m - head
                && words.get(n - 1 - tail).key.equals(existing.get(m - 1 - tail).key)) {
            tail++;
            match[n - tail] = m - tail;
        }
        int rows = n - head - tail;
        int cols = m - head - tail;
        if (rows == 0 || cols == 0 || (long) rows * cols > MAX_COMPARISONS) {
            return match;
        }
        int[][] length = new int[rows + 1][cols + 1];
        for (int i = rows - 1; i >= 0; i--) {
            for (int j = cols - 1; j >= 0; j--) {
                length[i][j] = words.get(head + i).key.equals(existing.get(head + j).key)
                        ? length[i + 1][j + 1] + 1
                        : Math.max(length[i + 1][j], length[i][j + 1]);
            }
        }
        int i = 0;
        int j = 0;
        while (i < rows && j < cols) {
            if (words.get(head + i).key.equals(existing.get(head + j).key)) {
                match[head + i] = head + j;
                i++;
                j++;
            } else if (length[i + 1][j] >= length[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }
        return match;
    }

    /** Words between spaces, or single characters in scripts that are written without spaces. */
    private static List<Token> tokens(String text) {
        if (text.isEmpty()) {
            return Collections.emptyList();
        }
        List<Token> out = new ArrayList<Token>();
        int start = -1;
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            int next = i + Character.charCount(cp);
            boolean unspaced = RamblerDictationStats.isUnspacedScript(cp)
                    && Character.isLetter(cp);
            if (unspaced || Character.isWhitespace(cp) || Character.isSpaceChar(cp)) {
                addToken(out, text, start, i);
                start = -1;
            }
            if (unspaced) {
                while (next < text.length()
                        && RamblerDictationStats.isCombiningMark(text.codePointAt(next))) {
                    next += Character.charCount(text.codePointAt(next));
                }
                addToken(out, text, i, next);
            } else if (start < 0 && !Character.isWhitespace(cp) && !Character.isSpaceChar(cp)) {
                start = i;
            }
            i = next;
        }
        addToken(out, text, start, text.length());
        return out;
    }

    /** Case and punctuation don't make a word new, so they are left out of what is compared. */
    private static void addToken(List<Token> out, String text, int start, int end) {
        if (start < 0 || start >= end) {
            return;
        }
        StringBuilder key = new StringBuilder(end - start);
        for (int i = start; i < end; ) {
            int cp = text.codePointAt(i);
            if (Character.isLetterOrDigit(cp) || RamblerDictationStats.isCombiningMark(cp)) {
                key.appendCodePoint(cp);
            }
            i += Character.charCount(cp);
        }
        if (key.length() > 0) {
            out.add(new Token(key.toString().toLowerCase(Locale.ROOT), start, end));
        }
    }
}

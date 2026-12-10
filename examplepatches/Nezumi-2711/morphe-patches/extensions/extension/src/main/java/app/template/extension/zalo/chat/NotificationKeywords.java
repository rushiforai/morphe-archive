package app.template.extension.zalo.chat;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/**
 * The parsed keyword list of the Notification keyword filter and its matcher. Android-free, so it is unit
 * tested on the JVM. Keywords and notification text go through the same {@link #normalize}: diacritics
 * removed (NFD, combining marks dropped, đ/Đ to d), lower case, whitespace runs collapsed to one space.
 * A text matches when it contains a keyword (substring).
 */
public final class NotificationKeywords {
    /** Keywords shorter than this (after normalization, in code points) are dropped. */
    public static final int MIN_LENGTH = 2;

    private static final NotificationKeywords EMPTY = new NotificationKeywords(new String[0], new int[0]);

    private final String[] keywords;
    /** 1-based line of each keyword in the stored text, the index logged on a match. */
    private final int[] lines;

    private NotificationKeywords(String[] keywords, int[] lines) {
        this.keywords = keywords;
        this.lines = lines;
    }

    /** One keyword per line: each line is normalized; empty and too-short lines are dropped. */
    public static NotificationKeywords parse(String raw) {
        if (raw == null || raw.isEmpty()) return EMPTY;
        List<String> kept = new ArrayList<>();
        List<Integer> keptLines = new ArrayList<>();
        String[] split = raw.split("\r\n|\r|\n", -1);
        for (int index = 0; index < split.length; index++) {
            String keyword = normalize(split[index]);
            if (keyword.codePointCount(0, keyword.length()) < MIN_LENGTH || kept.contains(keyword)) continue;
            kept.add(keyword);
            keptLines.add(index + 1);
        }
        if (kept.isEmpty()) return EMPTY;
        int[] lines = new int[keptLines.size()];
        for (int index = 0; index < lines.length; index++) lines[index] = keptLines.get(index);
        return new NotificationKeywords(kept.toArray(new String[0]), lines);
    }

    /**
     * The text to store for what the user typed: each line trimmed, empty and too-short lines dropped,
     * one keyword per line. Lines keep the user's spelling; matching normalizes them.
     */
    public static String clean(String raw) {
        if (raw == null) return "";
        StringBuilder out = new StringBuilder();
        for (String line : raw.split("\r\n|\r|\n")) {
            String trimmed = line.trim();
            String keyword = normalize(trimmed);
            if (keyword.codePointCount(0, keyword.length()) < MIN_LENGTH) continue;
            if (out.length() > 0) out.append('\n');
            out.append(trimmed);
        }
        return out.toString();
    }

    public boolean isEmpty() {
        return keywords.length == 0;
    }

    public int size() {
        return keywords.length;
    }

    /** 1-based line of the first keyword contained in {@code text}, or 0 when none is (or text is empty). */
    public int match(CharSequence text) {
        if (keywords.length == 0 || text == null || text.length() == 0) return 0;
        String normalized = normalize(text);
        if (normalized.isEmpty()) return 0;
        for (int index = 0; index < keywords.length; index++) {
            if (normalized.contains(keywords[index])) return lines[index];
        }
        return 0;
    }

    /**
     * Lower case without diacritics, whitespace runs (including non-breaking spaces) as one space, no
     * leading or trailing space. Null gives "".
     */
    public static String normalize(CharSequence text) {
        if (text == null || text.length() == 0) return "";
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(decomposed.length());
        boolean pendingSpace = false;
        for (int offset = 0; offset < decomposed.length(); ) {
            int codePoint = decomposed.codePointAt(offset);
            offset += Character.charCount(codePoint);
            int type = Character.getType(codePoint);
            if (type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                continue;
            }
            if (Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint)) {
                pendingSpace = out.length() > 0;
                continue;
            }
            if (codePoint == 'đ' || codePoint == 'Đ') {
                codePoint = 'd';
            } else {
                codePoint = Character.toLowerCase(codePoint);
            }
            if (pendingSpace) {
                out.append(' ');
                pendingSpace = false;
            }
            out.appendCodePoint(codePoint);
        }
        return out.toString();
    }
}

package app.template.extension.zalo.notes;

/** The one-line preview of a note shown under its row in chat info. Android-free. */
public final class NotePreview {
    private NotePreview() { }

    /** Longest preview, in UTF-16 units, before the ellipsis. */
    public static final int MAX = 60;

    /**
     * {@code text} on one line: every run of whitespace becomes one space, the ends are trimmed and anything
     * past {@code max} units is replaced by an ellipsis (never splitting a surrogate pair). Empty when
     * {@code text} is blank.
     */
    public static String oneLine(String text, int max) {
        if (text == null) return "";
        StringBuilder out = new StringBuilder(Math.min(text.length(), max + 2));
        boolean pendingSpace = false;
        for (int index = 0; index < text.length(); index++) {
            char c = text.charAt(index);
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                pendingSpace = out.length() > 0;
                continue;
            }
            if (pendingSpace) out.append(' ');
            pendingSpace = false;
            out.append(c);
            if (out.length() > max + 2) break;
        }
        if (out.length() <= max) return out.toString();
        int end = max;
        if (Character.isHighSurrogate(out.charAt(end - 1)) && Character.isLowSurrogate(out.charAt(end))) end--;
        while (end > 0 && out.charAt(end - 1) == ' ') end--;
        return out.substring(0, end) + "…";
    }

    public static String oneLine(String text) {
        return oneLine(text, MAX);
    }
}

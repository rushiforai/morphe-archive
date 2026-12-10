package app.variablenine.archive.core;

/** Turns what a person wrote, as the archive stores it, into the plain text of a list row. */
public final class Text {

    /** A row shows about five lines. More is cut off by the app anyway. */
    private static final int LONGEST = 500;

    private Text() {
    }

    /** A title or name as one line of plain text. */
    public static String line(String stored) {
        if (stored == null) return "";
        String text = unescape(stored);
        StringBuilder out = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (isSpace(c)) {
                space = out.length() > 0;
                continue;
            }
            if (space) out.append(' ');
            space = false;
            out.append(c);
        }
        return out.toString();
    }

    /** A space, the end of a line, or one of the characters below a space that are no text at all. */
    private static boolean isSpace(char c) {
        return c <= ' ' || c == 0x7f;
    }

    /**
     * The words of a title that Reddit put into the address of a comment, for when the
     * title itself is not to be had: {@code /r/name/comments/id/words_of_the_title/id/}.
     *
     * @return null if the address has no such part
     */
    public static String titleFromPermalink(String permalink) {
        if (permalink == null) return null;
        String[] parts = permalink.split("/");
        // "", "r", name, "comments", post id, words, comment id
        if (parts.length < 6 || !"comments".equals(parts[3]) || parts[5].isEmpty()) return null;
        String words = parts[5].replace('_', ' ').trim();
        if (words.isEmpty()) return null;
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    /** Reddit hands out text with these five characters written as HTML entities, and so does the archive. */
    private static String unescape(String text) {
        if (text.indexOf('&') < 0) return text;
        return text.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
                .replace("&#39;", "'").replace("&#x200B;", "").replace("&nbsp;", " ").replace("&amp;", "&");
    }

    /**
     * The archive stores Reddit's markdown with {@code < > &} written as HTML entities.
     * A row shows plain text, so the commonest markup is taken out: it would only be in
     * the way of reading.
     */
    public static String preview(String markdown) {
        if (markdown == null || markdown.isEmpty()) return "";
        String text = markdown.length() > 4 * LONGEST ? markdown.substring(0, 4 * LONGEST) : markdown;
        text = unescape(text);
        // [words](address) -> words
        text = text.replaceAll("\\[([^\\]\\n]{0,300})\\]\\([^)\\s]{0,2000}\\)", "$1");
        // Quote and heading marks at the start of a line.
        text = text.replaceAll("(?m)^[ \\t]*(>+|#{1,6})[ \\t]*", "");
        text = text.replace("**", "").replace("~~", "").replace("`", "");

        return shortened(text);
    }

    /** Plain text on one line, cut to what a row shows. */
    public static String shortened(String text) {
        StringBuilder out = new StringBuilder(Math.min(text.length(), LONGEST + 1));
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (isSpace(c) || c == '\u200B') {
                space = out.length() > 0;
                continue;
            }
            if (space) out.append(' ');
            space = false;
            out.append(c);
            if (out.length() >= LONGEST) {
                // Not in the middle of a character that takes two chars.
                if (Character.isHighSurrogate(c)) out.setLength(out.length() - 1);
                out.append('…');
                break;
            }
        }
        return out.toString();
    }
}

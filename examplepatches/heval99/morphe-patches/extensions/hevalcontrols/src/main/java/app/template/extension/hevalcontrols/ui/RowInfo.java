package app.template.extension.hevalcontrols.ui;

/**
 * The decisions behind a row's info button (issue #274), free of Android types so they run in JVM
 * unit tests ({@code RowInfoTest}). A row cuts its description after a few lines; the info button
 * shows only while the text is actually cut and opens a dialog with the full text.
 */
final class RowInfo {
    private RowInfo() { }

    /**
     * Whether a laid-out description hides part of its text: the last shown line carries an ellipsis,
     * or it ends before the text does (trailing white space aside). {@code lineCount} 0 means no
     * layout yet, which is never "cut".
     */
    static boolean isCut(CharSequence text, int lineCount, int lastLineEnd, int lastLineEllipsis) {
        if (text == null || lineCount <= 0) return false;
        if (lastLineEllipsis > 0) return true;
        int end = text.length();
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) end--;
        return lastLineEnd < end;
    }

    /**
     * The dialog text: the full description, then what the feature needs, then when a change takes
     * effect. {@code needs} is the dependency names, empty when it has none.
     */
    static String text(String description, String needs, boolean restartRequired, boolean buildTimeOnly) {
        StringBuilder text = new StringBuilder(description == null ? "" : description.trim());
        if (needs != null && !needs.isEmpty()) append(text, "Needs " + needs + ".");
        if (buildTimeOnly) append(text, "Applied at patch time; it cannot be changed here.");
        else if (restartRequired) append(text, "Restart the app after changing it.");
        return text.toString();
    }

    private static void append(StringBuilder text, String part) {
        if (text.length() > 0) text.append("\n\n");
        text.append(part);
    }

    /** The spoken label of the info button. */
    static String label(String name) {
        return "Full description of " + name;
    }
}

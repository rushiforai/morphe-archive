package app.template.extension.hevalcontrols.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * The decisions behind a row's info button (issue #274), free of Android types so they run in JVM
 * unit tests ({@code RowInfoTest}). A row cuts its description after a few lines; the info button
 * shows while the text is actually cut, or when the setting has a drawing ({@link PreviewScene}), and opens a
 * dialog with the full text.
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

    /** The dialog's notes below the description: what the feature needs ({@code needs} is empty when nothing), then when a change applies. */
    static List<String> notes(String needs, boolean restartRequired, boolean buildTimeOnly) {
        List<String> notes = new ArrayList<>();
        if (needs != null && !needs.isEmpty()) notes.add("Needs " + needs + ".");
        if (buildTimeOnly) notes.add("Applied at patch time; it cannot be changed here.");
        else if (restartRequired) notes.add("Restart the app after changing it.");
        return notes;
    }

    /** The spoken label of the info button. */
    static String label(String name) {
        return "Full description of " + name;
    }
}

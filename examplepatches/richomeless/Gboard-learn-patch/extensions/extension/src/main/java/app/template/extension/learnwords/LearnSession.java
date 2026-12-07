package app.template.extension.learnwords;

/**
 * Pure state machine that decides when a word has just been finished.
 *
 * Fed with the text before the cursor after every selection update. A word counts as finished
 * when the previous snapshot ended in a word being typed and the new snapshot is the same text
 * with that word followed by one to three separators (space, punctuation). Moving the cursor
 * somewhere else, or pasting, does not match and is not learned.
 */
final class LearnSession {
    /** Characters requested from the editor before the cursor. */
    static final int WINDOW = 128;
    private static final int MAX_SEPARATORS = 3;
    private static final int COMPARE_TAIL = 16;

    private String previous = "";

    void reset() {
        previous = "";
    }

    /** Returns the finished word in the form to store, or null. */
    String onTextBeforeCursor(CharSequence beforeCursor) {
        String now = beforeCursor == null ? "" : beforeCursor.toString();
        String before = previous;
        previous = now;

        String finished = finishedExactly(before, now);
        if (finished == null) {
            finished = finishedBeforeMoreText(before, now);
        }
        return finished;
    }

    /** The usual case: the word was followed by one to three separators and nothing else. */
    private static String finishedExactly(String before, String now) {
        WordText.Tail current = WordText.splitTail(now);
        if (current.token.isEmpty() || current.seps.isEmpty()
                || current.seps.length() > MAX_SEPARATORS) {
            return null;
        }
        WordText.Tail old = WordText.splitTail(before);
        if (!old.seps.isEmpty() || old.token.isEmpty()) {
            return null;
        }
        boolean truncated = before.length() >= WINDOW || now.length() >= WINDOW;
        if (!sameRegion(old.head, current.head, truncated)) {
            return null;
        }
        return WordText.learnable(current.token);
    }

    /**
     * Fast typing: two updates were merged, so the word and the space after it arrive together
     * with the first letters of the next word ("word" becomes "word nex"). The word was still
     * finished, so it is learned too.
     */
    private static String finishedBeforeMoreText(String before, String now) {
        if (before.length() >= WINDOW || now.length() >= WINDOW || now.length() <= before.length()
                || !now.startsWith(before)) {
            return null;
        }
        WordText.Tail old = WordText.splitTail(before);
        if (!old.seps.isEmpty() || old.token.isEmpty()) {
            return null;
        }
        if (!WordText.startsWithSeparator(now.substring(before.length()))) {
            return null;
        }
        return WordText.learnable(old.token);
    }

    private static boolean sameRegion(String a, String b, boolean truncated) {
        if (!truncated) {
            return a.equals(b);
        }
        int n = Math.min(COMPARE_TAIL, Math.min(a.length(), b.length()));
        return a.regionMatches(a.length() - n, b, b.length() - n, n);
    }
}

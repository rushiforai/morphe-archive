package dev.electroundead.gboardvoice;

/**
 * Pure-Java prefix-diff synchronization for "Stream -> Direct into field" dictation.
 *
 * Unlike {@code InputConnection.setComposingText}, which causes repeated full-phrase duplication
 * in editors or IMEs that clear composing spans (e.g. TinyASR 250ms ticks in Google Keep or
 * WebView/React inputs), this helper computes the exact minimal delta from the text we already
 * committed in the active phrase and verifies the suffix immediately before the cursor before
 * deleting anything.
 */
final class DirectStreamEditorSync {
    static final class EditPlan {
        final int deleteChars;
        final String appendText;
        final String nextCommitted;

        EditPlan(int deleteChars, String appendText, String nextCommitted) {
            this.deleteChars = deleteChars;
            this.appendText = appendText;
            this.nextCommitted = nextCommitted;
        }

        boolean isNoOp() {
            return deleteChars == 0 && appendText.isEmpty();
        }
    }

    private String committed = "";

    void reset() {
        committed = "";
    }

    String getCommitted() {
        return committed;
    }

    int getCommittedLength() {
        return committed.length();
    }

    /**
     * Computes the minimal edit needed to transform {@code committed} into {@code target},
     * validating against {@code actualBeforeCursor} when deletion is required so we never
     * corrupt user text if the cursor was moved manually.
     */
    EditPlan planUpdate(String rawTarget, String actualBeforeCursor) {
        String target = rawTarget == null ? "" : rawTarget;
        if (target.isEmpty() || target.equals(committed)) {
            return new EditPlan(0, "", committed);
        }
        int lcp = longestCommonPrefix(committed, target);
        int deleteCount = committed.length() - lcp;
        String append = target.substring(lcp);

        if (deleteCount > 0) {
            String expectedSuffix = committed.substring(lcp);
            if (actualBeforeCursor == null || !actualBeforeCursor.endsWith(expectedSuffix)) {
                // Cursor was moved or editor altered text: never delete unrelated characters.
                if (actualBeforeCursor != null && actualBeforeCursor.endsWith(target)) {
                    committed = target;
                    return new EditPlan(0, "", committed);
                }
                committed = target;
                return new EditPlan(0, append, committed);
            }
        }
        committed = target;
        return new EditPlan(deleteCount, append, committed);
    }

    /**
     * Returns how many characters before the cursor can be safely deleted to undo the active
     * direct-stream phrase on Cancel, and resets internal state.
     */
    int planCancelDelete(String actualBeforeCursor) {
        String prev = committed;
        committed = "";
        if (prev.isEmpty() || actualBeforeCursor == null) {
            return 0;
        }
        return actualBeforeCursor.endsWith(prev) ? prev.length() : 0;
    }

    static int longestCommonPrefix(String a, String b) {
        int max = Math.min(a.length(), b.length());
        int i = 0;
        while (i < max && a.charAt(i) == b.charAt(i)) {
            i++;
        }
        return i;
    }
}

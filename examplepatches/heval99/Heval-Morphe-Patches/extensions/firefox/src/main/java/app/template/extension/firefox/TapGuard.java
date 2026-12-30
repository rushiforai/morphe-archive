package app.template.extension.firefox;

/**
 * Drops the second of two quick taps on the same tab. Its row is still there for a moment, and closing a tab that is
 * already closed would make the app forget the one that Undo brings back.
 */
final class TapGuard {
    static final long REPEAT_MS = 1000;

    private String last;
    private long at;

    /** False when the same tab was accepted less than a second ago. */
    boolean accept(String id, long now) {
        if (id.equals(last) && now - at < REPEAT_MS) return false;
        last = id;
        at = now;
        return true;
    }
}

package io.github.osamudazai666.skipintro;

/** Morphe choices for the Media3 player. The order matches the four patch options. */
public final class SegmentActions {
    static final int INTRO = 0, RECAP = 1, CREDITS = 2, PREVIEW = 3;
    private static final long UNDO_MS = 5000;
    private static final String[] LABELS = {"Skip Intro", "Skip Recap", "Skip Credits", "Skip Preview"};
    private static volatile String[] modes = {"Button", "Button", "Button", "Button"};
    private final boolean[] handled = new boolean[4];
    private long before = -1, destination, skippedAt;

    public static void configure(String choices) {
        String[] values = choices.split(",");
        if (values.length != 4) return;
        for (String mode : values) {
            if (!mode.equals("Button") && !mode.equals("Auto") && !mode.equals("Off")) return;
        }
        modes = values;
    }

    static boolean enabled(int type) {
        return !"Off".equals(modes[type]);
    }

    static boolean allOff() {
        for (String mode : modes) if (!"Off".equals(mode)) return false;
        return true;
    }

    static String label(int type) {
        return LABELS[type];
    }

    static boolean joinRecap() {
        return "Button".equals(modes[INTRO]) && "Button".equals(modes[RECAP]);
    }

    boolean automatic(int type, Lookup.Times times, long duration) {
        if (handled[type] || !"Auto".equals(modes[type])) return false;
        boolean audio = type == INTRO && times.matchedIntro || type == CREDITS && times.matchedCredits;
        // Keep a match manual if playback could end before the viewer can undo it.
        return !audio || times.target(type) <= duration - UNDO_MS;
    }

    void skipped(int type, long position, long target, long duration, long now) {
        handled[type] = true;
        before = target <= duration - 500 ? position : -1;
        destination = target;
        skippedAt = now;
    }

    void clearUndo() {
        before = -1;
    }

    long undoAt(long position, long now) {
        long elapsed = now - skippedAt;
        // Accept normal playback after the jump, including fast playback and seek rounding.
        if (elapsed < 0 || elapsed >= UNDO_MS || position < destination - 500
            || position > destination + 500 + 3 * elapsed) clearUndo();
        return before;
    }
}

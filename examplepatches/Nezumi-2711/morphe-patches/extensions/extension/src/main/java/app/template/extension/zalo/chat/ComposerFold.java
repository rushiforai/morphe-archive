package app.template.extension.zalo.chat;

/** The decisions of {@link ComposerCollapse}, without Android types: what folds, and what the timer does. */
final class ComposerFold {
    private ComposerFold() { }

    /** Kinds of the buttons right of the message field; anything Zalo may add besides these is {@link #OTHER}. */
    static final int AA = 0;
    static final int MORE = 1;
    static final int MIC = 2;
    static final int PHOTO = 3;
    static final int OTHER = 4;

    static final int DEFAULT_TIMEOUT = 5000;
    static final int[] TIMEOUTS = { 3000, DEFAULT_TIMEOUT, 10000 };
    /** How often a held button is looked at again. */
    static final long HOLD_POLL_MS = 100;

    /** What the auto-collapse timer does when it fires. */
    static final int POLL = 0;
    static final int RESTART = 1;
    static final int COLLAPSE = 2;

    /**
     * Which of the group's buttons (left to right) fold. A kept button, and in the floating composer the last one
     * (it sits in the glass circle), never does. Nothing folds when there would be only one: the arrow would take
     * as much room as the button it hides.
     */
    static boolean[] folds(int[] kinds, boolean aa, boolean more, boolean mic, boolean photo, boolean floating) {
        boolean[] folds = new boolean[kinds.length];
        int count = 0;
        for (int index = 0; index < kinds.length; index++) {
            int kind = kinds[index];
            boolean wanted = kind == AA ? aa : kind == MORE ? more : kind == MIC ? mic : kind != PHOTO || photo;
            folds[index] = wanted && !(floating && index == kinds.length - 1);
            if (folds[index]) count++;
        }
        return count < 2 ? new boolean[kinds.length] : folds;
    }

    /** Whether the arrow takes the place of the folded buttons. */
    static boolean arrow(boolean[] folds) {
        for (boolean fold : folds) {
            if (fold) return true;
        }
        return false;
    }

    /** The auto-collapse time in ms; anything but a choice counts as the default. */
    static int timeout(int stored) {
        for (int choice : TIMEOUTS) {
            if (choice == stored) return stored;
        }
        return DEFAULT_TIMEOUT;
    }

    /**
     * The timer fired: wait while a button is held, start the full time again once it is released, and collapse
     * only after a full time without a held button.
     */
    static int tick(boolean pressed, boolean wasHeld) {
        return pressed ? POLL : wasHeld ? RESTART : COLLAPSE;
    }
}

package dev.mozkey.bridge;

import android.content.Context;

/**
 * How Japanese is typed ({@link Settings#INPUT_MODE}): Panta's live conversion, or Gboard's own
 * engine and composing as they come ("simple"). In the simple mode Mozkey is not bound (at most
 * its dictionary's words are added to Gboard's candidates: {@link Settings#COMBINED}), the
 * editor's connection is not wrapped and the strip has nothing to show; the keyboard's own parts
 * (long presses, the 12-key keys' shape, the glass) stay.
 *
 * Fixed for the life of the process: Gboard holds a session of the engine it started with, so a
 * change restarts the keyboard (SettingsActivity).
 */
final class InputMode {
    private static volatile Boolean simple;

    private InputMode() {}

    static boolean simple() {
        Boolean s = simple;
        if (s != null) return s;
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
            if (context == null) return false;
            s = Settings.simple(context);
            simple = s;
            return s;
        } catch (Throwable t) {
            return false;  // before the phone is unlocked the settings cannot be read
        }
    }

    /** Tests: read anew. */
    static void forget() {
        simple = null;
    }
}

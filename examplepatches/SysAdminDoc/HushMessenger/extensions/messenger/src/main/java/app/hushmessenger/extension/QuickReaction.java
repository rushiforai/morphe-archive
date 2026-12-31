package app.hushmessenger.extension;

import android.util.Log;

/**
 * Hide the quick reaction button (#329). The like (or the chat's own emoji) at the end of the message box sends at a tap,
 * right where Send shows up once something's typed. Messenger draws it from its own Litho piece, asked once per draw of
 * the message box, and a piece that draws nothing leaves the space to the box. The patch asks {@link #hidden} as that
 * piece starts: true means it draws nothing. Some composers (Chat bar buttons in the + menu turns one on) draw the piece
 * inside a round button with its own dark circle (#439), so the patch also asks as that button starts while it holds a
 * quick reaction piece, and true leaves out the circle too. Send, the mic and everything typed are untouched.
 * Public, since the call comes from Messenger's own class in another package.
 */
public final class QuickReaction {
    static final String KEY = "quick_reaction";
    private static final String TAG = "HushMessenger";
    private static volatile boolean logged;

    private QuickReaction() {}

    /** Whether the quick reaction button stays off the message box. Off, Pause, safe mode and a failure answer false. */
    public static boolean hidden() {
        try {
            if (!Settings.enabled(KEY)) return false;
            if (!logged) {
                logged = true;
                Log.i(TAG, KEY + ": took the quick reaction button off the message box");
            }
            return true;
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't take the quick reaction button off the message box", error);
            return false;
        }
    }
}

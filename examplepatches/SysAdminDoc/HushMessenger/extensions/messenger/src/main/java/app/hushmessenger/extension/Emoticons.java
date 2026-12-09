package app.hushmessenger.extension;

import android.util.Log;

/**
 * Keep typed emoticons as text (#306). Messenger draws :) and the other typed faces as emoji wherever a message shows,
 * by looking each one up in one table of text faces as the text is laid out. The message itself still holds the
 * characters typed. The patch asks {@link #keepAsText} as that lookup starts: true answers that no face matched, so the
 * text stays as typed in the chat, the chat list and the message box. Emoji picked from the keyboard are untouched.
 * Public, since the call comes from Messenger's own class in another package.
 */
public final class Emoticons {
    static final String KEY = "keep_emoticons";
    private static final String TAG = "HushMessenger";
    private static volatile boolean logged;

    private Emoticons() {}

    /** Whether typed emoticons stay as text. Off, Pause, safe mode and a failure answer false. */
    public static boolean keepAsText() {
        try {
            if (!Settings.enabled(KEY)) return false;
            if (!logged) {
                logged = true;
                Log.i(TAG, KEY + ": typed emoticons stay as text");
            }
            return true;
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't keep typed emoticons as text", error);
            return false;
        }
    }
}

package app.noam.extension.bump;

import android.content.Context;
import android.media.AudioManager;

/**
 * Whether you are on a call. Bump tells from the phone's audio mode, which cell calls and calls in other apps both
 * change, and sends it to friends with the location. It's masked where Bump reads it for that; its own audio reads
 * the mode elsewhere and isn't touched.
 */
public final class Calls {
    static final String KEY = "hide_calls";
    private static AudioManager.OnModeChangedListener listener;

    private Calls() {
    }

    /** Bump made its listener for the audio mode. */
    public static void made(Object made) {
        listener = (AudioManager.OnModeChangedListener) made;
    }

    /** The audio mode Bump gets to see. */
    public static int mode(int mode) {
        return Utils.getBoolean(KEY, false) ? AudioManager.MODE_NORMAL : mode;
    }

    /** The switch moved: Bump hears the mode again, masked or real, so a call in progress changes at once. */
    static void refresh() {
        Context context = Utils.context();
        if (listener == null || context == null) return;
        listener.onModeChanged(context.getSystemService(AudioManager.class).getMode());
    }
}

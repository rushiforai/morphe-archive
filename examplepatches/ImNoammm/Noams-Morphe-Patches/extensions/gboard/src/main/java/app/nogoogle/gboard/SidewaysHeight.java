package app.nogoogle.gboard;

import android.content.Context;
import android.content.res.Configuration;

/**
 * Sideways, Gboard leaves 97 dp of the app in view above the keyboard. With a big display size or a number row the keyboard
 * is that high from the start, so its Resize can't make it any higher. This gives Resize more room, and nothing else: what a
 * keyboard, the emojis or the clipboard come with stays within Gboard's own limit. Part of the "Keyboard extras" patch.
 */
@SuppressWarnings("unused")
public final class SidewaysHeight {
    /** An app's title bar and a part of its text field: one that gets no height at all loses the focus, and the keyboard closes. */
    private static final int APP_DP = 72;
    private static int more;
    private static float raise = 1; // Gboard's limit times this is the raised one

    private SidewaysHeight() {
    }

    /** Patched in where Gboard works out the greatest height: what to leave of the app, in pixels. */
    public static int leave(int pixels, boolean fullScreen) {
        Context c = NoGoogleSettings.context();
        boolean sideways = c != null && c.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        int left = sideways && !fullScreen ? Math.min(pixels, Look.dp(c, APP_DP)) : pixels;
        more = pixels - left;
        return left;
    }

    /** Patched in where a keyboard is told that greatest height, right after it was worked out: Gboard's own limit. */
    public static int own(int greatest) {
        int own = greatest > more ? greatest - more : greatest;
        raise = own > 0 ? (float) greatest / own : 1;
        return own;
    }

    /** Patched in where a keyboard's height is worked out with what it was resized to: the raised limit. */
    public static float raised(float own) {
        return own * raise;
    }

    public static int raised(int own) {
        return Math.round(own * raise);
    }
}

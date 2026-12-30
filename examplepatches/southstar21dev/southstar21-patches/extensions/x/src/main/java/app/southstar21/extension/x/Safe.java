package app.southstar21.extension.x;

import android.util.Log;

import app.southstar21.extension.x.navbar.Bridge;

/** Runs what X calls into ours, so that nothing of ours that fails ever reaches X. */
public final class Safe {
    private Safe() {
    }

    /** Runs {@code work}. Errors too are only logged: a missing field or method is one. */
    public static void hook(String what, Runnable work) {
        try {
            work.run();
        } catch (Throwable t) {
            Log.e(XHooks.TAG, what + " failed", t);
        }
    }

    /** What a function that returns nothing gives back to X's code, or null if that can't be had. */
    public static Object nothing() {
        try {
            return Bridge.unit();
        } catch (Throwable t) {
            return null;
        }
    }
}

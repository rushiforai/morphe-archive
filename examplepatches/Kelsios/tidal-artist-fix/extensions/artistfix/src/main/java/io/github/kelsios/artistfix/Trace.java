package io.github.kelsios.artistfix;

import android.util.Log;

/**
 * The detailed log. It is off unless the user turns it on, and then the long parts are not even put together.
 * Problems are always logged, but there are hardly any.
 */
final class Trace {

    static final String TAG = "TidalArtistFix";

    private Trace() {
    }

    /** To be asked before anything that takes more than a few words. */
    static boolean isOn() {
        return Prefs.isOn(Prefs.LOG);
    }

    static void i(String message) {
        if (isOn()) {
            Log.i(TAG, message);
        }
    }
}

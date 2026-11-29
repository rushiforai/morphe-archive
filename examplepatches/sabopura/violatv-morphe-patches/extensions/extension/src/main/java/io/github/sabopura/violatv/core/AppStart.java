package io.github.sabopura.violatv.core;

import android.app.Application;

import io.github.sabopura.violatv.layout.Amoled;
import io.github.sabopura.violatv.layout.Bits;
import io.github.sabopura.violatv.layout.NavBar;
import io.github.sabopura.violatv.layout.PlayerButtons;

/**
 * Features that work from the app's start without a hook of their own (they watch the app's screens):
 * each starts once, when the ledger says its patch put it in, whatever its switch, which they read
 * as they go so a change takes effect without a restart.
 */
final class AppStart {
    /** One such feature: its number and its start. */
    interface Starter {
        void start(Application app) throws Exception;
    }

    static final int[] FEATURES = {Features.INTERFACE_AMOLED, Features.INTERFACE_HIDE_BITS, Features.INTERFACE_NAV_BAR, Features.PLAYBACK_HIDE_BUTTONS};
    static final Starter[] STARTERS = {Amoled::start, Bits::start, NavBar::start, PlayerButtons::start};

    private AppStart() {
    }

    static void run(Application app, Patched patched) {
        for (int i = 0; i < FEATURES.length; i++) {
            if (!patched.applied(FEATURES[i])) continue;
            try {
                STARTERS[i].start(app);
            } catch (Throwable error) {
                Guard.failed(FEATURES[i], error);
            }
        }
    }
}

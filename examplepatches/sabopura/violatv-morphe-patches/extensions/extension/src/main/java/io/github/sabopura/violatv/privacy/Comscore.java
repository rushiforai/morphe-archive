package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature O1a. Twitch starts Comscore, an audience measurement SDK, each time its main screen learns the viewer's
 * consent, whatever the consent is (it only labels the reports with it), and its Android player tells Comscore each
 * time it goes to the background or comes back, started or not. While the switch is on, the start is skipped (Twitch's
 * own "started" mark stays unset, so each later change of consent asks again), and so is Comscore's set-up, which every
 * one of its classes and calls runs first: its native library never loads, so it never sends. The player's two calls
 * are skipped too, so they don't reach the missing native code.
 */
public final class Comscore {
    private static final int FEATURE = Features.PRIVACY_COMSCORE;

    private Comscore() {
    }

    /**
     * Hook (SkipIf at Twitch's start of Comscore, Comscore's set-up and its foreground calls): whether to skip it. On any
     * failure, Twitch goes on as usual.
     */
    public static boolean stop() {
        try {
            return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }
}

package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D2. Twitch's "keep playing audio in the background" setting reads "never" until it is
 * chosen in Twitch's Preferences. While the switch is on, a setting never chosen reads "always"; a
 * choice made in Preferences, "never" included, is read as made.
 */
public final class BackgroundAudio {
    /** Twitch's stored value for playing in the background whatever is connected. */
    static final String ALWAYS = "always";
    private static final int FEATURE = Features.PLAYBACK_BACKGROUND_AUDIO;

    private BackgroundAudio() {
    }

    /** Hook (ReplaceCalls of the store's read of the setting, with the value an unchosen setting gives). */
    public static String read(Object store, String key, String fallback) {
        String given = fallback;
        try {
            if (Settings.enabled(FEATURE) && !Guard.failed(FEATURE)) given = ALWAYS;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return stored(store, key, given);
    }

    /** A bridge: the patch fills this with a call of the store's read of a string setting. */
    static String stored(Object store, String key, String fallback) {
        return null;
    }
}

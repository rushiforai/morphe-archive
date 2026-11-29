package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B1. Twitch decides per channel whether a live stream opens in its React Native
 * "Ultralight" theatre or in the Android one, and a server experiment moves some accounts to the
 * React Native one, where ViolaTV's playback and ad features do not reach. While the switch is on,
 * every channel gets the decision Twitch gives a channel that is not live, which keeps the Android
 * player; the callers only check for the React Native route.
 */
public final class NativePlayer {
    private static final int FEATURE = Features.PLAYBACK_NATIVE_PLAYER;

    private NativePlayer() {
    }

    /** Hook (ReplaceReturn of Twitch's theatre route decision). */
    public static Object route(Object decision) {
        try {
            if (Settings.enabled(FEATURE) && !Guard.failed(FEATURE)) return refused();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return decision;
    }

    /** A bridge: the patch fills this with a read of the decision for a channel that is not live. */
    static Object refused() {
        return null;
    }
}

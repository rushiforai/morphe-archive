package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D5. Twitch plays live streams in IVS's low-latency mode, which keeps a small buffer and stalls
 * more on a weak connection. While the switch is on, the native player's IVS player is set to normal latency
 * just before each load (through the player's shared hooks), so it keeps a larger buffer.
 */
final class NormalLatency {
    private static final int FEATURE = Features.PLAYBACK_NORMAL_LATENCY;

    private NormalLatency() {
    }

    /** The native player is about to load: low latency off while on. */
    static void loading(Object player) {
        try {
            if (!on()) return;
            Object media = PlayerEvents.mediaOf(player);
            if (media != null) PlayerEvents.setLowLatency(media, false);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}

package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D6. Twitch's player has a panel of video stats (bit rate, buffer, latency, resolution, ...) that
 * Twitch's staff get when they turn on a debug setting: an ⓘ button in the player's controls, which opens the
 * panel over the video. While the switch is on, the player asks and is told yes, so the button is there.
 */
public final class VideoStats {
    private static final int FEATURE = Features.PLAYBACK_VIDEO_STATS;

    private VideoStats() {
    }

    /** Hook (SkipIf at the entry of "show the video debug panel", answering true): yes while on. */
    public static boolean show() {
        try {
            return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }
}

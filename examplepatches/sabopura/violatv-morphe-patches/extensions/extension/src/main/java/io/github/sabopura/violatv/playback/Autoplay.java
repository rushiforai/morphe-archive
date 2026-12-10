package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature "Don't autoplay previews and clips". Twitch's Video Autoplay (Always, Wi-Fi only, Never) stays as you set
 * it, and its settings screen shows and saves it as before; what changes is each place that decides from it whether
 * a preview plays by itself, which hears Never while the switch is on:
 *  - the React Native feed (its first props, its settings module and their updates, the first card fetched ahead)
 *    asks one function, (setting, on Wi-Fi) to play;
 *  - the Android home's feed and a channel's preview hear the setting from the observer of its changes.
 * The clips feeds move on to the next clip unless Auto-Advance, a yes/no Twitch saves once you set it in a clip's
 * menu, says no; until then it reads as no while the switch is on. The React Native clips feed follows that switch
 * only with its newer clip options, which it then has, along with the switch in a clip's menu.
 */
public final class Autoplay {
    private static final int FEATURE = Features.PLAYBACK_FEED_AUTOPLAY;
    /** Twitch's preference for the clips feeds' Auto-Advance. */
    static final String CLIP_AUTO_ADVANCE = "clips_feed_auto_advance_enabled";

    private Autoplay() {
    }

    /** Hook (ReplaceReturn of the React Native feed's "play by itself?", from the setting and Wi-Fi): no while on. */
    public static boolean play(boolean play) {
        try {
            if (on()) return false;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return play;
    }

    /** Hook (ReplaceResult of the setting as the observer of its changes makes it from the saved text): Never while on. */
    public static Object observed(Object chosen) {
        try {
            if (on()) {
                Object never = never();
                if (never != null) return never;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return chosen;
    }

    /**
     * Hook (ReplaceCalls of the settings store's read of a yes/no, in the clips feeds' "move on to the next clip?"):
     * Auto-Advance, while never set, reads as no while on; once set, as it was set.
     */
    public static boolean saved(Object store, String key, boolean unset) {
        boolean fallback = unset;
        try {
            if (CLIP_AUTO_ADVANCE.equals(key) && on()) fallback = false;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return read(store, key, fallback);
    }

    /** Hook (ReplaceReturn of the React Native clips feed's "newer clip options?"): yes while on, so it follows Auto-Advance. */
    public static boolean clipOptions(boolean newer) {
        try {
            if (on()) return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return newer;
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** Bridge: Twitch's Never, the constant of the autoplay setting's enum. */
    static Object never() {
        return null;
    }

    /** Bridge: the settings store's read of a yes/no, [fallback] while it was never saved. */
    static boolean read(Object store, String key, boolean fallback) {
        return fallback;
    }
}

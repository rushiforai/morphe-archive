package io.github.jordanwoodson.extension.shared.twitch;

import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * No automatic feed refresh: Twitch's native lists each have a timer that says when what they show is too old, asked
 * when the app comes back. A list that was never filled, or that the app has emptied itself, still loads.
 */
public final class TwitchFeedRefresh {
    private TwitchFeedRefresh() {
    }

    /** Called instead of the timer's own question, with the timer. */
    public static boolean due(Object timer) {
        return stale(timer) && !(loaded(timer) != null && Settings.isEnabled("no_feed_refresh"));
    }

    // Filled in by the patch, which knows the names of the timer's class.
    static boolean stale(Object timer) {
        return false;
    }

    /** When the list was last filled, or null. */
    static Object loaded(Object timer) {
        return null;
    }
}

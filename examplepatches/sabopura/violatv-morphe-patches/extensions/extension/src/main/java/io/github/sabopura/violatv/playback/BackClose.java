package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D22. In Twitch's Android player, back shrinks the player to the mini player. While the switch is on, back
 * closes the player instead, the way the mini player's own close does. Twitch's shrink still runs first, so the
 * screen's orientation and the keyboard are put back as they are for the mini player, and the mini player is closed
 * before it is drawn. The minimise button and the swipe down still give the mini player.
 */
public final class BackClose {
    private static final int FEATURE = Features.PLAYBACK_BACK_CLOSES_PLAYER;

    private BackClose() {
    }

    /** Hook (ReplaceReturn of the player screen's shrink, (source) -> whether it shrank): what it returns, as it was. */
    public static boolean shrunk(Object screen, Object source, boolean shrank) {
        try {
            if (shrank && on() && source != null && source == backPress()) {
                dismiss(routerOf(screen), activityOf(screen), trackerOf(screen));
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return shrank;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the shrink's source for back (Twitch's BACK_PRESS). */
    static Object backPress() {
        return null;
    }

    /** A bridge: the patch fills this with a read of the player screen's router. */
    static Object routerOf(Object screen) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the player screen's activity. */
    static Object activityOf(Object screen) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the player screen's tracker, which the close reports to. */
    static Object trackerOf(Object screen) {
        return null;
    }

    /** A bridge: the patch fills this with the router's close of the player screen (router, activity, tracker). */
    static void dismiss(Object router, Object activity, Object tracker) {
    }
}

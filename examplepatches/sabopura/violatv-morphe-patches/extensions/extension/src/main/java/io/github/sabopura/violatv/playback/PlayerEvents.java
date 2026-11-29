package io.github.sabopura.violatv.playback;

import android.view.View;

import io.github.sabopura.violatv.ads.StreamAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;

/**
 * The player's shared hooks (the core feature "player hooks"): several features need the same places of
 * Twitch's player, and a place takes one hook, so the hook is here and passes each event to the features
 * the patch put in. Each feature reads its own switch. A feature that fails is turned off alone.
 *
 * The bridges below reach Twitch's player for those features: the presenter's own calls (retry, speed,
 * pause) and the IVS player's public API (state, length, delay, speed, mute).
 */
public final class PlayerEvents {
    private static final int FEATURE = Features.CORE_PLAYER_HOOKS;
    private static volatile Patched patched;

    private PlayerEvents() {
    }

    /** Hook (SkipIf at the entry of the native player's load, which never skips): a stream or video is about to load. */
    public static boolean loading(Object player) {
        try {
            if (applied(Features.ADS_COVER)) StreamAds.loading(player);
            if (applied(Features.PLAYBACK_NORMAL_LATENCY)) NormalLatency.loading(player);
            if (applied(Features.PLAYBACK_MUTE_LOCK)) TouchLock.loading(player);
            if (applied(Features.PLAYBACK_KEEP_LATENCY)) KeepLatency.loading(player);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (SkipIf at the entry of a player presenter's attach to its view, which never skips): a player is on screen. */
    public static boolean attached(Object presenter, Object viewDelegate) {
        try {
            View shown = viewOf(viewDelegate);
            if (shown != null) OnScreen.attached(presenter, shown);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (ReplaceCalls of the live controls' view lookup in their constructor): the view, after the features saw it. */
    public static View liveControl(int id, View root) {
        View found = null;
        boolean looked = false;
        try {
            found = find(id, root);
            looked = true;
            if (found != null && applied(Features.PLAYBACK_LATENCY) && id == id(root, "stream_stats_text")) found = Latency.stats(found);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return looked ? found : find(id, root);
    }

    /** Hook (ReplaceCalls of findViewById in the player settings sheet's constructor): the view, after the menu saw it. */
    public static View sheetView(View root, int id) {
        View found = null;
        boolean looked = false;
        try {
            found = root.findViewById(id);
            looked = true;
            if (found != null && id == id(root, PlayerMenu.ANCHOR)) PlayerMenu.found(found);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return looked ? found : root.findViewById(id);
    }

    /** Whether the patch put [feature] in (read from the ledger once). */
    static boolean applied(int feature) {
        Patched known = patched;
        if (known == null) patched = known = Patched.read();
        return known.applied(feature);
    }

    /** The id of the view resource [name] in the app [view] belongs to. */
    static int id(View view, String name) {
        return Ids.of(view.getContext(), name);
    }

    /** A bridge: the patch fills this with a read of a view delegate's view. */
    static View viewOf(Object viewDelegate) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a player presenter's player (the native player for live). */
    static Object wrapperOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the native player's IVS player (a cast that fails for another player). */
    static Object mediaOf(Object player) {
        return null;
    }

    /** A bridge: the patch fills this with Twitch's retry of a player presenter (position, new token), as its error screen's. */
    static void retry(Object presenter, Integer position, boolean newToken) {
    }

    /** A bridge: the patch fills this with a player presenter's speed setter (Twitch's videos' speed rows call it). */
    static void setRate(Object presenter, Float rate) {
    }

    /** A bridge: the patch fills this with a player presenter's speed (null while Twitch has set none). */
    static Float rateOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with Twitch's pause of a player presenter (the one other screens call). */
    static void pause(Object presenter) {
    }

    /** A bridge: the patch fills this with the IVS player's getState(). */
    static Object stateOf(Object media) {
        return null;
    }

    /** A bridge: the patch fills this with the IVS player's getDuration(), in milliseconds. */
    static long durationOf(Object media) {
        return 0;
    }

    /** A bridge: the patch fills this with the IVS player's getLiveLatency(), in milliseconds. */
    static long latencyOf(Object media) {
        return 0;
    }

    /** A bridge: the patch fills this with the IVS player's setPlaybackRate(float). */
    static void setSpeed(Object media, float rate) {
    }

    /** A bridge: the patch fills this with the IVS player's setMuted(boolean). */
    static void setMuted(Object media, boolean muted) {
    }

    /** A bridge: the patch fills this with the IVS player's isMuted(). */
    static boolean mutedOf(Object media) {
        return false;
    }

    /** A bridge: the patch fills this with the IVS player's setLiveLowLatencyEnabled(boolean). */
    static void setLowLatency(Object media, boolean on) {
    }

    /** A bridge: the patch fills this with the live controls' view lookup (an id under a root view). */
    static View find(int id, View root) {
        return null;
    }
}

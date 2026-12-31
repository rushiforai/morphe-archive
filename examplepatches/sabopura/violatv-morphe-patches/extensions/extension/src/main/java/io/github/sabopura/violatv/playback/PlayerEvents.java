package io.github.sabopura.violatv.playback;

import android.os.Looper;
import android.util.Log;
import android.view.View;

import io.github.sabopura.violatv.ads.StreamAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Trace;

/**
 * The player's shared hooks (the core feature "player hooks"): several features need the same places of
 * Twitch's player, and a place takes one hook, so the hook is here and passes each event to the features
 * the patch put in. Each feature reads its own switch. A feature that fails is turned off alone.
 *
 * The bridges below reach Twitch's player for those features: the presenter's own calls (retry, speed,
 * pause) and the IVS player's public API (state, length, place, delay, speed, volume).
 */
public final class PlayerEvents {
    private static final int FEATURE = Features.CORE_PLAYER_HOOKS;
    private static volatile Patched patched;

    private PlayerEvents() {
    }

    /** The visible native player wrapper. A different stream can be active in the feed. */
    public static Object visiblePlayer() {
        Object presenter = OnScreen.presenter();
        return OnScreen.media(presenter) == null ? null : wrapperOf(presenter);
    }

    /** Only the current presenter's own video surface. Feed players can send cues at the same time. */
    public static View videoFor(Object media) {
        if (media == null || OnScreen.media(OnScreen.presenter()) != media) return null;
        View root = OnScreen.view();
        int container = id(root, "playback_view_container");
        return container == 0 ? null : root.findViewById(container);
    }

    /** Hook (SkipIf at the entry of the native player's load, which never skips): a stream or video is about to load. */
    public static boolean loading(Object player) {
        try {
            if (Looper.myLooper() != Looper.getMainLooper()) offMain();
            if (applied(Features.ADS_COVER)) StreamAds.loading(player);
            if (applied(Features.PLAYBACK_NORMAL_LATENCY)) NormalLatency.loading(player);
            if (applied(Features.PLAYBACK_KEEP_LATENCY)) KeepLatency.loading(player);
            if (applied(Features.PLAYBACK_AUDIO_ONLY)) AudioOnly.loading(player);
            if (applied(Features.PLAYBACK_KEEP_PLACE)) KeepPlace.loading(player);
            if (applied(Features.PLAYBACK_CHANNEL_MEMORY)) ChannelMemory.loading(player);
            if (applied(Features.PLAYBACK_WEAK_NETWORK)) WeakNetwork.loading(player);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /**
     * A load came on another thread than the main one: the features that see loads keep their state for the main
     * thread's ticks, unguarded (QA 1.1.0, Q6-R1-34: every load seen came on the main thread). Told once, in Android's
     * log and in the detailed log, so a report shows it.
     */
    static void offMain() {
        String thread = Thread.currentThread().getName();
        Trace.note(FEATURE, "a native player loads off the main thread: " + thread);
        if (toldOffMain) return;
        toldOffMain = true;
        Log.w(Guard.TAG, "a native player loads off the main thread: " + thread);
    }

    private static boolean toldOffMain;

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
        // Twitch's lookup runs once, as without ViolaTV, and its error goes on to Twitch; an error of ViolaTV's part
        // stops the hooks and leaves the view as Twitch found it.
        View found = null;
        boolean looked = false;
        try {
            found = find(id, root);
            looked = true;
            if (found != null && applied(Features.PLAYBACK_LATENCY) && id == id(root, "stream_stats_text")) return Latency.stats(found);
        } catch (Throwable error) {
            if (!looked) throw error;
            Guard.failed(FEATURE, error);
        }
        return found;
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
            if (!looked) throw error;
            Guard.failed(FEATURE, error);
        }
        return found;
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

    /** A bridge: the patch fills this with the IVS player's getPosition(), in milliseconds. */
    static long positionOf(Object media) {
        return 0;
    }

    /** A bridge: the patch fills this with the IVS player's getVolume() (0 to 1). */
    static float volumeOf(Object media) {
        return 0;
    }

    /** A bridge: the patch fills this with the IVS player's setVolume(float). */
    static void setVolume(Object media, float volume) {
    }

    /** A bridge: the patch fills this with the IVS player's getLiveLatency(), in milliseconds. */
    static long latencyOf(Object media) {
        return 0;
    }

    /** A bridge: the patch fills this with the IVS player's setPlaybackRate(float). */
    static void setSpeed(Object media, float rate) {
    }

    /** A bridge: the patch fills this with the IVS player's setLiveLowLatencyEnabled(boolean). */
    static void setLowLatency(Object media, boolean on) {
    }

    /** A bridge: the patch fills this with the live controls' view lookup (an id under a root view). */
    static View find(int id, View root) {
        return null;
    }
}

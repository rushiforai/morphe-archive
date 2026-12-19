package io.github.sabopura.violatv.ads;

import io.github.sabopura.violatv.core.ByIdentity;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature A8. On the live channels the viewer lists, the ad features step aside, so the streamer earns from the
 * views as without ViolaTV: A1 leaves the stream's own playlist to the player, A2 doesn't cover, A6 doesn't use
 * the proxy, A4 lets the player's ad requests for the channel's live stream through and A3 gives Twitch's own check
 * its own answer. A video's or a clip's ads stay as the features make them, as A1 and A2 can't tell their channel.
 * Each of them asks [watches] with the channel it knows (from the stream's address, the player's path, the ad
 * request); this class also notes the channel of each ad request of the app's own as it is made, for A3, which asks
 * about the request it checks: two players (a stream and Home's autoplay, say) can ask for ads at the same time.
 */
public final class Support {
    private static final int FEATURE = Features.ADS_SUPPORT_CHANNELS;
    private static final int LIST = Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS;
    /**
     * The live channel of each ad request of the app's own, as it was made; gone with the request. By the request
     * itself: Twitch's is a data class whose hash changes when Twitch writes its rads token after the first check.
     */
    static final ByIdentity<String> REQUESTED = new ByIdentity<>();

    private Support() {
    }

    /** Whether the viewer supports [channel] (a user name, as a stream's address or an ad request names it). */
    public static boolean watches(String channel) {
        try {
            if (channel == null || !on()) return false;
            String wanted = normal(channel);
            if (wanted.isEmpty()) return false;
            for (String name : Settings.words(LIST)) {
                if (normal(name).equals(wanted)) return true;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** A name as the list compares it (Settings.name). */
    static String normal(String name) {
        return Settings.name(name);
    }

    /**
     * The channel whose stream IVS player [media] plays, or null. Its path is the stream's master playlist address, one
     * of its renditions' playlists, or (Twitch's native player, seen on 2026-11-29) the master playlist's text itself,
     * which lists the renditions; for a rendition, the channel is the one A1 noted when the stream's master came.
     */
    static String channelOfPlayer(Object media) {
        if (media == null) return null;
        String path = pathOf(media);
        if (path == null) return null;
        if (!path.startsWith("#EXTM3U")) {
            String channel = StitchedAds.channelOf(PlaylistProxy.usherOf(path));
            return channel != null ? channel : channelOfRendition(path);
        }
        for (Master.Variant variant : Master.read(path).variants) {
            String channel = channelOfRendition(variant.url);
            if (channel != null) return channel;
        }
        return null;
    }

    /** The channel A1 noted for the rendition playlist at [url], or null. */
    static String channelOfRendition(String url) {
        StitchedAds.Rendition rendition = StitchedAds.RENDITIONS.get(url);
        return rendition == null ? null : rendition.stream.channel;
    }

    /** Whether the stream IVS player [media] plays is of a channel the viewer supports. */
    static boolean watchesPlayer(Object media) {
        try {
            return on() && watches(channelOfPlayer(media));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /**
     * Hook (ReplaceCalls of the call that hands a new ad request of the app's own to its ad tracker, in the one place
     * that makes them, right before the request goes on to its check): notes the request's channel (none for a video's
     * or a clip's ads: only live channels are supported), then makes the call.
     */
    public static void request(Object tracker, Object request) {
        try {
            Object info = on() && request != null ? infoOf(request) : null;
            String channel = info != null && live(info) ? nameOf(channelOf(info)) : null;
            if (channel != null) REQUESTED.put(request, channel);
            if (channel != null && watches(channel)) Trace.note(FEATURE, "an ad request of the app's on a channel you support: it goes as Twitch's");
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        track(tracker, request);
    }

    /** Whether the app's ad request [request] (the one its check holds) is for a channel the viewer supports. */
    static boolean requestWatched(Object request) {
        return request != null && watches(REQUESTED.get(request));
    }

    /**
     * Whether the ad request with [info] is for a live stream: its content mode is Twitch's LIVE (its name kept, its
     * tracking name "live"), or unset, which Twitch's ad screens take as live.
     */
    static boolean live(Object info) {
        Object mode = modeOf(snapshotOf(info));
        return mode == null || mode instanceof Enum && ("LIVE".equals(((Enum<?>) mode).name()) || "live".equals(mode.toString()));
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with IVS's Player.getPath(). */
    static String pathOf(Object media) {
        return null;
    }

    /** A bridge: the patch fills this with the replaced call, handing [request] to the ad tracker. */
    static void track(Object tracker, Object request) {
    }

    /** A bridge: the patch fills this with the ad request's getter of its info. */
    static Object infoOf(Object request) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the info's tracking snapshot (the one that holds its content mode). */
    static Object snapshotOf(Object info) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the snapshot's content mode (Twitch's ContentMode, kept by name). */
    static Object modeOf(Object snapshot) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the info's channel. */
    static Object channelOf(Object info) {
        return null;
    }

    /** A bridge: the patch fills this with the channel's getName() (its user name). */
    static String nameOf(Object channel) {
        return null;
    }
}

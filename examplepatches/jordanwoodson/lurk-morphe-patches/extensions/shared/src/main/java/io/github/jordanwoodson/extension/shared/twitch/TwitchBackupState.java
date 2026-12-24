package io.github.jordanwoodson.extension.shared.twitch;

import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Which live streams' players are on their picture-by-picture stream, for the two patches that act on a stitched ad
 * break: Avoid stitched ads moves a channel's player there and says so here, and Mute live ads asks before it mutes
 * for an ad cue. A cue the player meets on the picture-by-picture stream is one it read before it was moved, for an
 * ad it never plays, unless that stream has ads itself, as Twitch's do since December 2026: then its cues count like
 * any other. Kept by channel, so that one player's break says nothing about another player's stream.
 * Neither patch needs the other, so this names neither of them and no Android type.
 */
final class TwitchBackupState {
    /** Mute live ads, told the channel whose stream changed sides. */
    interface Listener {
        void changed(String channel);
    }

    /** A player polls its playlist every few seconds: a backup served this recently is the one it plays. */
    private static final long SERVING_MS = 10_000;
    /** When each channel's picture-by-picture playlist was last served, by [now]; only channels avoiding a break. */
    private static final ConcurrentMap<String, Long> served = new ConcurrentHashMap<>();
    private static volatile Listener listener;

    private TwitchBackupState() {
    }

    static long now() {
        return System.nanoTime() / 1_000_000;
    }

    private static String key(String channel) {
        return channel == null ? "" : channel.toLowerCase(Locale.ROOT);
    }

    /**
     * Whether the player of [channel] is on its picture-by-picture stream right now, without ads. For a player whose
     * channel isn't known (null), whether any player is.
     */
    static boolean serving(String channel) {
        long now = now();
        if (channel != null) {
            Long last = served.get(key(channel));
            return last != null && now - last < SERVING_MS;
        }
        for (Long last : served.values()) {
            if (now - last < SERVING_MS) return true;
        }
        return false;
    }

    /** Another picture-by-picture playlist of [channel] went to its player. */
    static void servedBackup(String channel) {
        // Only while its break is still being avoided: a late playlist must not bring an ended one back.
        served.replace(key(channel), now());
    }

    /** The picture-by-picture stream of [channel] has ads now too: Mute live ads takes its cues for this break. */
    static void backupHasAds(String channel) {
        served.remove(key(channel));
    }

    /** [channel]'s stream moved to its picture-by-picture stream, or off it. Either way no ad plays there now. */
    static void changed(String channel, boolean toBackup) {
        if (toBackup) served.put(key(channel), now());
        else served.remove(key(channel));
        Listener told = listener;
        if (told != null) told.changed(key(channel));
    }

    /** Mute live ads, to end what it did for the side the stream left. */
    static void listen(Listener onChange) {
        listener = onChange;
    }
}

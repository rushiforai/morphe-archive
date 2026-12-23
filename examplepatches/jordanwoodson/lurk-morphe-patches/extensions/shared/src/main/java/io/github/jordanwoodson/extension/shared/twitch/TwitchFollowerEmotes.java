package io.github.jordanwoodson.extension.shared.twitch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * A channel's follower emotes in the native emote picker (issue 80), part of Use native player. The React Native
 * picker unlocks them for everyone who follows the channel. The native one unlocks an emote only when a set of the
 * viewer's own has it, and Twitch doesn't always list the follower set there.
 *
 * <p>Whether the viewer follows comes from the chat input: for its followers-only mode it asks Twitch about the open
 * channel and listens for follows and unfollows. Only a follow it confirmed for that very channel counts, and only the
 * channel's follower set is added; the picker's subscriber emotes come in another argument, which this never reads.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class TwitchFollowerEmotes {
    /** Part of Use native player: with it off, live channels have the picker that already does this. */
    static final String KEY = "native_player";
    private static final int CHANNELS = 32;

    /** When the viewer followed each channel (a Tuid), for the channels whose chat says they do. */
    private static final Map<Object, Long> follows = new LinkedHashMap<Object, Long>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Object, Long> eldest) {
            return size() > CHANNELS;
        }
    };

    private TwitchFollowerEmotes() {
    }

    /** Injection point: the end of the constructor of the chat input's state, which is made anew for every change. */
    public static void chatState(Object state) {
        try {
            Object channel = stateChannel(state);
            Long since = channel == null ? null : stateFollowedAt(state);
            if (since != null) note(channel, stateFollowing(state), since);
        } catch (RuntimeException e) {
            Logger.d("follower emotes: chat state not read: " + e);
        }
    }

    /**
     * The chat input for {@code channel} says whether the viewer follows it, and since when (0 when it doesn't know).
     * When it moves to another channel, its state names the new one with the old one's answer until Twitch has
     * answered again. That answer has the old channel's time, so it says nothing about the new one.
     */
    static void note(Object channel, boolean following, long since) {
        synchronized (follows) {
            boolean confirmed = following && since > 0;
            for (Map.Entry<Object, Long> other : follows.entrySet()) {
                if (confirmed && other.getValue() == since && !other.getKey().equals(channel)) confirmed = false;
            }
            if (confirmed) follows.put(channel, since);
            else follows.remove(channel);
        }
    }

    static boolean follows(Object channel) {
        synchronized (follows) {
            return follows.containsKey(channel);
        }
    }

    /**
     * Injection point: the native picker, about to build its sections from the viewer's own sets. {@code follower} is
     * the Optional with the channel's follower set, which Twitch shows locked unless the viewer's sets have it.
     */
    public static List ownedSets(List sets, Object channel, Object follower) {
        try {
            if (sets == null || channel == null || !Settings.isEnabled(KEY) || !follows(channel)) return sets;
            Object set = value(follower);
            if (set == null || !isOwnerSet(set) || !followerOnly(set) || sets.contains(set)) return sets;
            ArrayList owned = new ArrayList(sets);
            owned.add(set);
            return owned;
        } catch (RuntimeException e) {
            Logger.d("follower emotes: picker left as it is: " + e);
            return sets;
        }
    }

    /** Whether every emote of {@code set} is one Twitch gives to followers. */
    private static boolean followerOnly(Object set) {
        List emotes = setEmotes(set);
        if (emotes == null || emotes.isEmpty()) return false;
        for (Object emote : emotes) {
            Object type = emoteType(emote);
            if (!(type instanceof Enum) || !((Enum) type).name().equals("FOLLOWER")) return false;
        }
        return true;
    }

    // Filled in at patch time, so that no name of Twitch's is written here.

    /** The channel (a Tuid) the chat input's state is for, or null before it has one. */
    private static Object stateChannel(Object state) {
        return null;
    }

    private static boolean stateFollowing(Object state) {
        return false;
    }

    /** When the viewer followed, in milliseconds; 0 when they don't or Twitch hasn't said. */
    private static Long stateFollowedAt(Object state) {
        return null;
    }

    /** What an Optional holds, or null. */
    private static Object value(Object optional) {
        return null;
    }

    private static boolean isOwnerSet(Object set) {
        return false;
    }

    private static List setEmotes(Object set) {
        return null;
    }

    private static Object emoteType(Object emote) {
        return null;
    }
}

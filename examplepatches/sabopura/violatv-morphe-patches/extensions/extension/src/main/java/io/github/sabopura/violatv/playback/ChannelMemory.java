package io.github.sabopura.violatv.playback;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature P4. One broadcaster is loud and the next quiet; one channel's videos are watched at 1.5x and another's at 1x.
 * While the switch is on, each channel keeps its own:
 * - Volume: a row in the player's settings sets the channel's volume (100% to 25%) through Twitch's own player volume,
 *   which keeps Twitch's mute (a level set while muted comes back on unmute). Twitch sets the volume back to 100% at
 *   each load and after another app's sound ducked it, so the channel's level is put back each tick it finds 100%,
 *   as the player comes on screen, and right after each load. A load while muted sets the level Twitch gives back on
 *   unmute to 100%, so that one is put back too, behind the mute (Twitch's mute button tells the mute, as the Mute row
 *   and the multiview read it).
 * - Video speed: the speed a channel's video is left at (Twitch's speed rows or ViolaTV's) is kept for that channel,
 *   and its next video starts at it. In a video's first seconds Twitch's load sets the speed back to 1x, so the
 *   channel's is put back then; a speed other than 1x chosen in those seconds is the viewer's, and is kept.
 * The levels are kept in this app only, at most [MOST] channels (the longest unchanged let go); a channel back at 100%
 * and no speed keeps nothing. Off, a level put on the player is taken back to 100%, as Twitch has it, behind the mute
 * too. The multiview's second stream is a player of ViolaTV's own, which keeps its own volume.
 */
final class ChannelMemory {
    private static final int FEATURE = Features.PLAYBACK_CHANNEL_MEMORY;
    static final String FILE = "violatv_channels";
    static final float[] LEVELS = {1f, 0.85f, 0.7f, 0.55f, 0.4f, 0.25f};
    static final int MOST = 300;
    /** How long after a video comes on screen its speed is still Twitch's load, not the viewer's choice. */
    static final long SETTLE_MILLIS = 6_000;
    /** The player a level was put on (Twitch's player behind the presenter), and the level. */
    private static WeakReference<Object> leveled = new WeakReference<>(null);
    private static float level = 1f;
    /**
     * The IVS players Twitch loaded whose level has not been put back since: a load sets the level Twitch keeps behind
     * its mute to 100%. One for each player: a second player's load (Home's autoplay, a preload) before the first one's
     * level was put back leaves the first one's in place (QA 1.1.0, Q11).
     */
    static final Set<Object> LOADED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    /** The video whose speed is watched: its presenter, id, when it came on screen, and the speed seen last (0 for none yet). */
    private static WeakReference<Object> watched = new WeakReference<>(null);
    private static String video;
    private static long since;
    private static float seen;
    /** Whether the viewer chose this video's speed in its first seconds, so it is no longer put back. */
    private static boolean chose;

    private ChannelMemory() {
    }

    /** Each tick of the player on screen: puts the channel's volume and video speed back, and keeps a new speed. */
    static void tick(Object player, Context context) {
        try {
            if (!on()) {
                giveBack();
                return;
            }
            String channel = level(player, context);
            if (channel != null && !OnScreen.live(player)) speed(store(context), channel, player);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The player came on screen: its channel's volume at once, not at the next tick. */
    static void volume(Object player, Context context) {
        try {
            if (on()) level(player, context);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** A native player is about to load: right after the load (which sets Twitch's volume to 100%), the level goes back. */
    static void loading(Object nativePlayer) {
        try {
            if (!on()) return;
            Object media = mediaOf(nativePlayer);
            if (media == null) return;
            LOADED.add(media);
            // The load runs on from here and sets the volume; the channel's level follows it.
            OnScreen.main().post(() -> {
                try {
                    Object player = OnScreen.presenter();
                    View shown = OnScreen.view();
                    loadedAgain(media);
                    if (on() && player != null && shown != null && OnScreen.media(player) == media) level(player, shown.getContext());
                } catch (Throwable error) {
                    Guard.failed(FEATURE, error);
                }
            });
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Puts the channel's level on [player]'s presenter where Twitch has set its volume to 100% (a load, the end of a
     * duck), or, after a load while muted, behind the mute; the channel, or null without one.
     */
    private static String level(Object player, Context context) {
        String channel = channelOf(player);
        Object wrapper = PlayerEvents.wrapperOf(player);
        Object media = OnScreen.media(player);
        if (channel == null || wrapper == null || media == null) return null;
        float chosen = kept(store(context), channel)[0];
        float now = PlayerEvents.volumeOf(media);
        boolean reset = LOADED.contains(media);
        if (Math.abs(now - 1f) < 0.01f) {
            LOADED.remove(media);
            if (chosen < 0.99f) put(wrapper, chosen);
        } else if (reset && now < 0.01f && Boolean.TRUE.equals(TouchLock.muted())) {
            // Muted through the load: Twitch's level for its unmute is 100% now; setting it while muted only sets that.
            LOADED.remove(media);
            if (chosen < 0.99f) put(wrapper, chosen);
        }
        return channel;
    }

    /**
     * A video's speed: in its first seconds the channel's is put back over Twitch's load (1x); a speed the viewer
     * chooses, then or later, is kept for the channel.
     */
    private static void speed(SharedPreferences store, String channel, Object player) {
        String id = videoId(player);
        if (id == null) return;
        Float rate = PlayerEvents.rateOf(player);
        float now = rate == null ? 1f : rate;
        float kept = kept(store, channel)[1];
        if (player != watched.get() || !id.equals(video)) {
            watched = new WeakReference<>(player);
            video = id;
            since = System.currentTimeMillis();
            seen = 0;
            chose = false;
        }
        boolean changed = seen > 0 && Math.abs(now - seen) > 0.01f;
        if (!chose && System.currentTimeMillis() - since < SETTLE_MILLIS) {
            // Twitch's load sets 1x; any other new speed in these seconds is the viewer's own.
            if (changed && Math.abs(now - 1f) > 0.01f) {
                chose = true;
            } else {
                if (kept > 0 && Math.abs(now - kept) > 0.01f) PlayerEvents.setRate(player, kept);
                seen = kept > 0 ? kept : now;
                return;
            }
        } else if (!changed) {
            if (seen <= 0) seen = now;
            return;
        }
        seen = now;
        save(store, channel, kept(store, channel)[0], now);
    }

    /**
     * The IVS player [media] was loaded: the load sets the speed back to 1x, so the watched video's first seconds
     * start again from it, however late it came on a slow network, and its 1x isn't taken for the viewer's
     * (QA 1.1.0, Q6-R1-13).
     */
    static void loadedAgain(Object media) {
        Object watching = watched.get();
        if (watching == null || OnScreen.media(watching) != media) return;
        since = System.currentTimeMillis();
        chose = false;
    }

    /** Puts [chosen] on Twitch's player [wrapper] (100% takes nothing of ViolaTV's). */
    private static void put(Object wrapper, float chosen) {
        setVolume(wrapper, chosen);
        leveled = new WeakReference<>(wrapper);
        level = chosen;
    }

    /**
     * Off: the player a level was put on goes back to 100%, unless Twitch or the viewer moved it since. While it is
     * muted, its level waits behind the mute: 100% is set there, which Twitch's unmute gives back.
     */
    private static void giveBack() {
        Object wrapper = leveled.get();
        leveled.clear();
        LOADED.clear();
        if (wrapper == null) return;
        Object media = mediaOf(wrapper);
        if (media == null) return;
        float now = PlayerEvents.volumeOf(media);
        Object player = OnScreen.presenter();
        boolean muted = now < 0.01f && player != null && PlayerEvents.wrapperOf(player) == wrapper && Boolean.TRUE.equals(TouchLock.muted());
        if (Math.abs(now - level) < 0.01f || muted) setVolume(wrapper, 1f);
    }

    private static Object mediaOf(Object wrapper) {
        try {
            return PlayerEvents.mediaOf(wrapper);
        } catch (ClassCastException notIvs) {
            return null;
        }
    }

    /** Whether the player's settings get the row: on, with a channel on screen. */
    static boolean shown() {
        try {
            Object player = OnScreen.presenter();
            return on() && player != null && channelOf(player) != null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    static String label() {
        float chosen = 1f;
        try {
            View shown = OnScreen.view();
            Object player = OnScreen.presenter();
            String channel = player == null ? null : channelOf(player);
            if (shown != null && channel != null) chosen = kept(store(shown.getContext()), channel)[0];
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return Notice.text("Volume for this channel: ", "このチャンネルの音量：") + percent(chosen);
    }

    static String percent(float level) {
        return Math.round(level * 100) + "%";
    }

    /** The row's tap: the levels, the channel's checked; a choice is kept and put on the player at once. */
    static void choose() {
        try {
            Object player = OnScreen.presenter();
            View shown = OnScreen.view();
            String channel = player == null ? null : channelOf(player);
            if (shown == null || channel == null) return;
            Context context = shown.getContext();
            float now = kept(store(context), channel)[0];
            String[] labels = new String[LEVELS.length];
            int checked = -1;
            for (int i = 0; i < LEVELS.length; i++) {
                labels[i] = percent(LEVELS[i]);
                if (Math.abs(LEVELS[i] - now) < 0.01f) checked = i;
            }
            ScreenDialogs.keep(new AlertDialog.Builder(context)
                    .setTitle(Notice.text("Volume for this channel", "このチャンネルの音量"))
                    .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                        dialog.dismiss();
                        picked(context, player, channel, LEVELS[which]);
                    })
                    .show(), FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static void picked(Context context, Object player, String channel, float chosen) {
        try {
            SharedPreferences store = store(context);
            save(store, channel, chosen, kept(store, channel)[1]);
            Object wrapper = PlayerEvents.wrapperOf(player);
            if (wrapper != null) put(wrapper, chosen);
            PlayerMenu.refresh();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The channel's {volume, video speed (0 for none)}; 100% and none for a channel never set. */
    static float[] kept(SharedPreferences store, String channel) {
        String[] parts = store.getString(channel, "").split(";");
        try {
            float volume = Float.parseFloat(parts[0]);
            float speed = Float.parseFloat(parts[1]);
            return new float[]{volume >= 0.1f && volume <= 1f ? volume : 1f, speed >= 0.25f && speed <= 4f ? speed : 0f};
        } catch (RuntimeException unset) {
            return new float[]{1f, 0f};
        }
    }

    /**
     * Keeps [channel]'s volume and speed with the time, and lets the longest unchanged go past [MOST] channels; a
     * channel at 100% with no speed keeps nothing.
     */
    static void save(SharedPreferences store, String channel, float volume, float speed) {
        SharedPreferences.Editor edit = store.edit();
        if (volume >= 0.99f && speed <= 0f) {
            edit.remove(channel).apply();
            return;
        }
        edit.putString(channel, String.format(Locale.ROOT, "%.2f;%.2f;%d", volume, speed, System.currentTimeMillis()));
        Map<String, ?> all = store.getAll();
        if (!all.containsKey(channel) && all.size() >= MOST) {
            String oldest = null;
            long oldestAt = Long.MAX_VALUE;
            for (Map.Entry<String, ?> entry : all.entrySet()) {
                long at = usedAt(String.valueOf(entry.getValue()));
                if (at < oldestAt) {
                    oldestAt = at;
                    oldest = entry.getKey();
                }
            }
            if (oldest != null) edit.remove(oldest);
        }
        edit.apply();
    }

    private static long usedAt(String value) {
        String[] parts = value.split(";");
        try {
            return Long.parseLong(parts[2]);
        } catch (RuntimeException unknown) {
            return 0;
        }
    }

    static SharedPreferences store(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** The channel (its login, lower case) whose stream or video [presenter] holds, or null (a clip's, or none yet). */
    static String channelOf(Object presenter) {
        String name = null;
        try {
            Object stream = streamOf(presenter);
            if (stream != null) name = streamChannel(stream);
        } catch (ClassCastException notLive) {
            try {
                Object held = vodOf(presenter);
                if (held != null) name = vodChannel(held);
            } catch (ClassCastException notAVideo) {
                return null;
            }
        }
        return name == null || name.isEmpty() ? null : name.toLowerCase(Locale.ROOT);
    }

    /** The id of the video [presenter] holds, or null. */
    static String videoId(Object presenter) {
        try {
            Object held = vodOf(presenter);
            return held == null ? null : vodId(held);
        } catch (ClassCastException notAVideo) {
            return null;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the live presenter's stream (a cast that fails for another presenter). */
    static Object streamOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with StreamModel.getChannelName(). */
    static String streamChannel(Object stream) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a video presenter's video (a cast that fails for another presenter). */
    static Object vodOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with VodModel.getChannelName(). */
    static String vodChannel(Object video) {
        return null;
    }

    /** A bridge: the patch fills this with VodModel.getId(). */
    static String vodId(Object video) {
        return null;
    }

    /** A bridge: the patch fills this with Twitch's own volume of its player (kept while muted, given back on unmute). */
    static void setVolume(Object wrapper, float volume) {
    }
}

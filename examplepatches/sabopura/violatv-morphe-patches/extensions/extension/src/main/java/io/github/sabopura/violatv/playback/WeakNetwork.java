package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature P19. On a train the signal comes and goes, and Twitch's player stops at each gap. Twitch tells IVS not to wait
 * for the network in its native player (NetworkRecoveryMode NONE, unlike its React Native players), so a fetch that fails
 * while the signal is gone is an error: measured on 32.2.0, a video then went back to its start and stood still, and stayed
 * so after the signal came back, until the viewer did something. And while the connection can't carry the picture, the
 * player keeps stalling on it. While the switch is on:
 *  - the IVS player of the player on screen waits for the network (IVS's own RESUME) while it plays a video: it plays what
 *    it has read, then waits where it is, and goes on by itself when the signal is back (measured: a 90 second gap, then
 *    it played on from the second it had stopped at). Not a live stream: after a 20 second gap a live stream that waited
 *    so played its sound on a picture that stood still for good (2026-12-01, Q8-8), while Twitch's NONE makes Twitch load
 *    the stream again once the signal is back. Only the player on screen: Twitch's other native players (an ad's, a feed
 *    preview's, a clip's) keep Twitch's NONE. Whether it plays a video is Twitch's own: its video player's presenter
 *    holds the video (a live stream's ad has a length too). Twitch's NONE comes back when another player comes on
 *    screen, at each load (until the next tick reads what plays), and at the next tick or load after the switch goes off;
 *  - when the stream on screen has stalled for [STALL_MILLIS] while it can be seen, it plays its audio-only rendition
 *    (far less data than the video), as Twitch's own background audio does, so the sound goes on; the switch drops what
 *    the stall had buffered of the picture, so the sound is fetched at once. After [WAIT_MILLIS], once the sound plays and
 *    the screen can be seen, the quality it played comes back, and a live stream catches up with the broadcaster by
 *    Twitch's own catch-up (IVS speeds up a live stream that fell behind). A stall soon after the picture came back waits
 *    twice as long the next time, up to [MOST_WAIT_MILLIS]; another stream, or a new load, starts from the first wait.
 * A quality the viewer picks meanwhile is theirs and stays (but audio only, the one this feature picked, can't be told
 * from its own pick: IVS plays the same rendition). While "audio only on mobile data or face down" holds, or the screen
 * can't be seen, this drops nothing and brings no picture back, at a load too: the picture waits until it can come.
 * Switched off, the picture comes back at the next tick or load.
 */
final class WeakNetwork {
    private static final int FEATURE = Features.PLAYBACK_WEAK_NETWORK;
    static final String AUTO = "auto";
    /** How long the player on screen buffers before its video is dropped. */
    static final long STALL_MILLIS = 4_000;
    /** A load buffers on its own at first: stalls in this time after a load don't count. */
    static final long LOAD_MILLIS = 10_000;
    /** How long the sound plays before the picture is tried again, at first and at most. */
    static final long WAIT_MILLIS = 30_000;
    static final long MOST_WAIT_MILLIS = 8 * 60_000;
    /** A stall this soon after the picture came back means the connection can't carry it yet. */
    static final long RELAPSE_MILLIS = 30_000;
    /** When the player on screen came on screen or last loaded. */
    private static long loadedAt;
    /**
     * The native player on screen, whose IVS player this feature set to wait for the network, so Twitch's NONE goes back
     * when another comes on screen or the switch is off. The native player, not its IVS player: Twitch lets go of the IVS
     * player when it releases it, so a released one is never touched.
     */
    private static WeakReference<Object> watched = new WeakReference<>(null);
    /** Whether the watched player was set to wait for the network (a video), or left with Twitch's NONE (live). */
    private static boolean resumes;
    /** The IVS player whose video this feature dropped, what it played (a quality's name or auto), and when. */
    private static WeakReference<Object> dropped = new WeakReference<>(null);
    private static String before;
    private static long droppedAt;
    /** Since when the player on screen buffers (0: it doesn't), when the picture last came back, and the wait now. */
    private static long stalledSince;
    private static long restoredAt = -RELAPSE_MILLIS;
    private static long wait = WAIT_MILLIS;

    private WeakNetwork() {
    }

    /**
     * A native player is about to load (the player's shared hooks): the player on screen loads anew (another stream, a
     * reload: Twitch's own, once the signal is back), so the load's own buffering doesn't count and the wait starts from
     * the first again. What loads may be live: Twitch's NONE until the next tick reads it. The audio-only rendition this
     * feature picked goes back to what it played first where it can now (the screen seen, Audio only not holding);
     * else the drop is kept, and the picture comes back once it can. Twitch's other native players (an ad's, a feed
     * preview's, a clip's) load through here too, and are left as Twitch has them.
     */
    static void loading(Object player) {
        try {
            if (player == null || player != watched.get()) return;
            Object media = media(player);
            if (resumes && media != null) setRecovery(media, none());
            resumes = false;
            if (!on()) {
                if (dropped.get() != null && dropped.get() == media) {
                    forget();
                    if (onAudio(media)) putBack(media);
                }
                giveBack();
                return;
            }
            boolean kept = keptAtLoad(media);
            long now = SystemClock.uptimeMillis();
            if (kept) {
                stalledSince = 0;
                loadedAt = now;
            } else {
                fresh(now);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * At a load of [media]: puts its picture back where it can come now, and whether its drop is kept until it can:
     * while Audio only holds, the screen can't be seen, or IVS knows no qualities (a load after an error). A drop that
     * plays something else by now (the viewer's pick) is forgotten.
     */
    private static boolean keptAtLoad(Object media) {
        if (media == null || dropped.get() != media) return false;
        Collection<?> qualities = qualities(media);
        if (qualities == null || qualities.isEmpty()) return true;
        if (!onAudio(media)) return false;
        if (AudioOnly.holding() || !seen(OnScreen.view())) return true;
        putBack(media);
        return false;
    }

    /** Whether [view] shows in the app's screen that can be seen (not with the screen off, locked, or the app out of sight). */
    static boolean seen(View view) {
        return view != null && view.getWindowVisibility() == View.VISIBLE;
    }

    /**
     * Whether [player] plays a video, by Twitch's own player: its video player's presenter holds the video (a cast that
     * fails for the live player's). Where video chapters, which reads it, isn't in the app, a length shorter than a
     * live stream's says so.
     */
    static boolean video(Object player) {
        if (!PlayerEvents.applied(Features.PLAYBACK_VOD_CHAPTERS)) return !OnScreen.live(player);
        try {
            return VodChapters.videoOf(player) != null;
        } catch (ClassCastException live) {
            return false;
        }
    }

    /** Each tick of the player on screen: waits for the network, drops the video after a stall, brings the picture back. */
    static void tick(Object player, View shown) {
        try {
            Object wrapper = player == null ? null : PlayerEvents.wrapperOf(player);
            Object media = media(wrapper);
            if (!on()) {
                if (dropped.get() != null) restore(shown.getContext());
                giveBack();
                return;
            }
            if (media == null) return;
            long now = SystemClock.uptimeMillis();
            if (wrapper != watched.get()) {
                // Another player on screen (or the first): the last one gets Twitch's NONE back, and this one waits.
                giveBack();
                watched = new WeakReference<>(wrapper);
                resumes = false;
                fresh(now);
            }
            // A video waits for the network; a live stream keeps Twitch's NONE (asked each tick: a load may change it).
            boolean video = video(player);
            if (video != resumes) {
                setRecovery(media, video ? resume() : none());
                resumes = video;
            }
            // As Audio only counts it: the app's screen shows.
            boolean seen = seen(shown);
            String state = String.valueOf(PlayerEvents.stateOf(media));
            if (dropped.get() != null) {
                // IVS reports the quality it switches from until the sound arrives: what plays then is told at the way back.
                // Not while the phone has no network it can reach: the video would have nothing to come from (QA 1.1.0, Q13b).
                if (seen && "PLAYING".equals(state) && !AudioOnly.holding() && now - droppedAt >= wait && Retry.online(shown.getContext())) {
                    restore(shown.getContext());
                }
                return;
            }
            if (!seen || !"BUFFERING".equals(state) || now - loadedAt < LOAD_MILLIS || AudioOnly.holding() || onAudio(media)
                    || !Retry.online(shown.getContext())) {
                stalledSince = 0;
                return;
            }
            if (stalledSince == 0) stalledSince = now;
            else if (now - stalledSince >= STALL_MILLIS) drop(media, shown.getContext(), now);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** A player new on screen, or loading anew: its first buffering doesn't count, and the wait starts from the first. */
    private static void fresh(long now) {
        forget();
        loadedAt = now;
        wait = WAIT_MILLIS;
        restoredAt = -RELAPSE_MILLIS;
    }

    /** The IVS player of native player [wrapper] (null for none, a released one, or a player that isn't IVS). */
    static Object media(Object wrapper) {
        if (wrapper == null) return null;
        try {
            return PlayerEvents.mediaOf(wrapper);
        } catch (ClassCastException notIvs) {
            return null;
        }
    }

    /** Twitch's own NONE for the native player this feature set to wait for the network, unless Twitch released it. */
    static void giveBack() {
        Object media = media(watched.get());
        boolean set = resumes;
        watched = new WeakReference<>(null);
        resumes = false;
        if (media != null && set) setRecovery(media, none());
    }

    /** Plays [media]'s audio-only rendition, keeping what it played; a stall soon after the last way back doubles the wait. */
    static void drop(Object media, Context context, long now) {
        stalledSince = 0;
        Collection<?> qualities = qualities(media);
        Object audio = qualities == null ? null : audioOf(qualities);
        if (audio == null) return;
        wait = now - restoredAt < RELAPSE_MILLIS ? Math.min(MOST_WAIT_MILLIS, wait * 2) : WAIT_MILLIS;
        Object playing = autoQuality(media) ? null : quality(media);
        before = playing == null ? AUTO : name(playing);
        dropped = new WeakReference<>(media);
        droppedAt = now;
        setAutoQuality(media, false);
        // Not smooth: what the stall buffered of the picture goes, and the sound is fetched at once.
        setQuality(media, audio, false);
        note("audio only after a stall, for " + wait / 1000 + " seconds (it played " + before + ")");
        Notice.show(context, "Weak connection: audio only for now. The video comes back by itself.",
                "回線が弱いので、いったん音だけにしました。映像は自動で戻ります。");
    }

    /**
     * Puts back what the dropped player played (auto when its quality is gone), unless it plays something else by now (a
     * quality the viewer picked).
     */
    static void restore(Context context) {
        Object media = dropped.get();
        forget();
        if (media == null || media != OnScreen.media(OnScreen.last()) || !onAudio(media)) return;
        putBack(media);
        restoredAt = SystemClock.uptimeMillis();
        Notice.show(context, "The video is back", "映像に戻しました");
    }

    /** Puts back on [media] the quality it played before the drop (auto when that quality is gone). */
    static void putBack(Object media) {
        Collection<?> qualities = qualities(media);
        Object back = AUTO.equals(before) || qualities == null ? null : named(qualities, before);
        if (back == null) setAutoQuality(media, true);
        else setQuality(media, back, false);
        note("video again (" + (back == null ? AUTO : before) + ")");
    }

    private static void forget() {
        dropped = new WeakReference<>(null);
        stalledSince = 0;
    }

    /** Whether [media] plays its audio-only rendition (picked, not by auto). */
    static boolean onAudio(Object media) {
        Collection<?> qualities = qualities(media);
        Object audio = qualities == null ? null : audioOf(qualities);
        Object playing = audio == null || autoQuality(media) ? null : quality(media);
        return playing != null && Objects.equals(name(audio), name(playing));
    }

    /** The audio-only rendition among [qualities] (IVS gives it no size), or null. A null in the list is passed by, as Twitch does. */
    static Object audioOf(Collection<?> qualities) {
        for (Object quality : qualities) {
            if (quality == null) continue;
            if (AudioOnly.AUDIO_ONLY.equals(name(quality)) || (width(quality) == 0 && height(quality) == 0)) return quality;
        }
        return null;
    }

    static Object named(Collection<?> qualities, String name) {
        for (Object quality : qualities) {
            if (quality != null && name.equals(name(quality))) return quality;
        }
        return null;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    private static void note(String message) {
        Log.i(Guard.TAG, message);
        Trace.note(FEATURE, message);
    }

    /** A bridge: the patch fills this with IVS's Player.setNetworkRecoveryMode(mode). */
    static void setRecovery(Object media, Object mode) {
    }

    /** A bridge: the patch fills this with IVS's NetworkRecoveryMode.RESUME. */
    static Object resume() {
        return null;
    }

    /** A bridge: the patch fills this with IVS's NetworkRecoveryMode.NONE, which Twitch gives its native player. */
    static Object none() {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Player.getQualities(). */
    static Set<?> qualities(Object media) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Player.getQuality(). */
    static Object quality(Object media) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Player.isAutoQualityMode(). */
    static boolean autoQuality(Object media) {
        return false;
    }

    /** A bridge: the patch fills this with a call of IVS's Player.setAutoQualityMode(boolean). */
    static void setAutoQuality(Object media, boolean on) {
    }

    /** A bridge: the patch fills this with a call of IVS's Player.setQuality(Quality, boolean). */
    static void setQuality(Object media, Object quality, boolean smooth) {
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getName(). */
    static String name(Object quality) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getWidth(). */
    static int width(Object quality) {
        return 0;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getHeight(). */
    static int height(Object quality) {
        return 0;
    }

}

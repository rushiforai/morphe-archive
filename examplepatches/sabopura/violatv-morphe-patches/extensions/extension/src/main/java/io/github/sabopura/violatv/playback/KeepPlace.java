package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.os.SystemClock;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D23. When a video's stream fails (the network dropped while the screen was off, say), Twitch loads the video
 * again, not where it was playing but where it last loaded or was sought to: the viewer is sent minutes back, or to the
 * start, and in a video still being recorded to its end. While the switch is on, the place of the video on screen is
 * kept at each tick while it plays. When Twitch loads that same video again (same presenter, same IVS player, same video
 * id) after its stream broke off (the IVS player stopped: an error, or idle) and it plays somewhere its kept place could
 * not have come to by then, it is sought back there once through the video presenter's own seek (so Twitch keeps that
 * place for its next load too), with a note.
 *
 * A load while the video still plays or is paused is Twitch's own on purpose (a quality, another place it opens the video
 * at): it only keeps the place where the video is then. A seek of the viewer's own loads nothing, so it is never undone;
 * nor is a load of another video.
 */
final class KeepPlace {
    private static final int FEATURE = Features.PLAYBACK_KEEP_PLACE;
    static final long OFF_MILLIS = 10_000;
    /** How long after a load the place is put back; a load that takes longer to play again is left as it is. */
    static final long WAIT_MILLIS = 60_000;
    /** How long a place put back takes to land (two ticks and a little). */
    static final long SETTLE_MILLIS = 5_000;
    /** The presenter and the IVS player of the video whose place is kept, the video's id, and its place (ms). */
    private static WeakReference<Object> presenter = new WeakReference<>(null);
    private static WeakReference<Object> media = new WeakReference<>(null);
    private static String video;
    private static long place = -1;
    /** When the place was kept (SystemClock.elapsedRealtime). */
    private static long keptAt;
    /** When the load of the kept video after its stream broke off began, or 0 while none is pending. */
    private static long reloaded;
    /** When the place was last put back (SystemClock.elapsedRealtime), or 0. */
    private static long putBack;

    private KeepPlace() {
    }

    /** Each tick of the player on screen: keeps the place of a video that plays, or puts it back after a load. */
    static void tick(Object player, Context context) {
        try {
            if (!on()) {
                forget();
                return;
            }
            Object now = OnScreen.media(player);
            if (now == null || OnScreen.live(player)) return;
            boolean playing = "PLAYING".equals(String.valueOf(PlayerEvents.stateOf(now)));
            long position = PlayerEvents.positionOf(now);
            String id = videoId(player);
            if (reloaded != 0) {
                if (SystemClock.elapsedRealtime() - reloaded > WAIT_MILLIS || !kept(player, now, id)) {
                    reloaded = 0;
                } else if (playing) {
                    reloaded = 0;
                    if (!reached(position)) {
                        putBack = SystemClock.elapsedRealtime();
                        seekTo(player, (int) place);
                        if (context != null) Notice.show(context, "Back to where the video was", "動画を見ていた位置に戻しました");
                        return;
                    }
                }
                if (reloaded != 0) return;
            }
            if (playing && id != null) keep(player, now, id, position);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Whether a load of the kept video waits to be put back, or was put back within [SETTLE_MILLIS] (its seek still
     * landing): another feature's seek then would undo it.
     */
    static boolean puttingBack() {
        return on() && (reloaded != 0 || putBack != 0 && SystemClock.elapsedRealtime() - putBack < SETTLE_MILLIS);
    }

    /** Whether the video [id] in [player]'s presenter with the IVS player [now] is the one whose place is kept. */
    private static boolean kept(Object player, Object now, String id) {
        return player == presenter.get() && now == media.get() && id != null && id.equals(video);
    }

    /** Whether [position] is where the video could have played to from its kept place by now (so it plays on as it was). */
    static boolean reached(long position) {
        return position >= place - OFF_MILLIS && position <= place + SystemClock.elapsedRealtime() - keptAt + OFF_MILLIS;
    }

    private static void keep(Object player, Object now, String id, long position) {
        presenter = new WeakReference<>(player);
        media = new WeakReference<>(now);
        video = id;
        place = position;
        keptAt = SystemClock.elapsedRealtime();
    }

    /** A native player is about to load: if it holds the video whose place is kept, the place waits to be put back. */
    static void loading(Object player) {
        try {
            if (!on() || place < 0) return;
            Object loading = PlayerEvents.mediaOf(player);
            if (loading == null || loading != media.get()) return;
            String state = String.valueOf(PlayerEvents.stateOf(loading));
            if ("ERROR".equals(state) || "IDLE".equals(state)) {
                reloaded = SystemClock.elapsedRealtime();
            } else if ("PLAYING".equals(state)) {
                // Twitch's own load while the video plays (a quality, say): the place is where it plays now.
                place = PlayerEvents.positionOf(loading);
                keptAt = SystemClock.elapsedRealtime();
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The id of the video [presenter] holds, or null: a live stream's or a clip's presenter, or none yet. */
    static String videoId(Object presenter) {
        try {
            Object video = videoOf(presenter);
            return video == null ? null : idOf(video);
        } catch (ClassCastException notAVideo) {
            return null;
        }
    }

    /** A bridge: the patch fills this with a read of a video presenter's video (a cast that fails for another presenter). */
    static Object videoOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with VodModel.getId(). */
    static String idOf(Object video) {
        return null;
    }

    /** A bridge: the patch fills this with the video presenter's seekTo(milliseconds). */
    static void seekTo(Object presenter, int millis) {
    }

    private static void forget() {
        presenter.clear();
        media.clear();
        video = null;
        place = -1;
        reloaded = 0;
        putBack = 0;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}

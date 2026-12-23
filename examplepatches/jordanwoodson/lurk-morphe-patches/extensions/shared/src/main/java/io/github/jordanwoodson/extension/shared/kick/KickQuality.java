package io.github.jordanwoodson.extension.shared.kick;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Keep the chosen quality. A quality picked in Kick's player is only a ceiling: Media3 goes lower whenever its bandwidth
 * estimate says so, and the next stream starts on Auto. While the switch is on the picked height is Media3's smallest
 * video too, so only that quality is left to play, and every stream, video and clip starts with it until Auto is
 * picked. Where a stream doesn't have it Media3 plays the next one below, or the lowest.
 *
 * A stream held at a quality the connection can't carry stalls. So the player is watched: a second stall within a minute,
 * or eight seconds without playing, drops the smallest size and lowers the ceiling to the next quality, and again if
 * that doesn't play either. (Leaving it to Media3 isn't enough: a live stream of Kick's stalls on until it falls
 * behind the live window, also on Auto.) After two minutes without a stall the picked quality is tried again, then
 * after four, and so on up to half an hour. A pick or another source starts over.
 *
 * The clip editor's player is left alone. The switch is read once, as Kick's quality menu is changed at startup too:
 * Kick keeps a pick in its JavaScript, which a kept one never reached, so with the switch on the menu ticks what
 * [picked] says instead.
 */
@SuppressWarnings("unused")
public final class KickQuality {
    static final String PIN = "pin_quality";
    /** The kept height, among what Lurk keeps for Kick's player on this phone. */
    static final String HEIGHT = "quality";
    /** Media3's Player.STATE_BUFFERING and STATE_READY. */
    private static final int BUFFERING = 2;
    private static final int READY = 3;
    /** Without playing for this long, or stalled twice this close together, the connection can't carry the quality. */
    static final long STALLED_MS = 8_000;
    static final long REPEATED_MS = 60_000;
    /** How long after a seek or a new quality buffering is its doing. */
    static final long OWN_MS = 2_000;
    /** How long without a stall until the picked quality is tried again, the first time and at most. */
    static final long RETRY_MS = 120_000;
    static final long LAST_RETRY_MS = 1_800_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** By Kick's player, and by its ExoPlayer. React Native picks on its own thread, so every use is synchronized. */
    private static final Map<Object, Playback> PLAYERS = new WeakHashMap<>();
    private static final Map<Object, Playback> EXO_PLAYERS = new WeakHashMap<>();
    /** The thread on which Lurk itself sets a ceiling right now. */
    private static volatile Thread applying;
    static volatile Boolean on;

    /** What one player plays at. Its fields are guarded by PLAYERS. */
    private static final class Playback {
        final WeakReference<Object> player;
        final Runnable watch = () -> watch(this);
        final Runnable retry = () -> retry(this);
        /** The height it is held at, or 0 on Auto. */
        int height;
        /** The connection couldn't carry that: the ceiling it was lowered to, or 0. */
        int lowered;
        /** How long to stay there without a stall, and since when there was none. */
        long wait;
        long steady;
        /** The source played, so buffering is a stall unless it comes before [own]. */
        boolean played;
        long own;
        /** When it began to buffer and when it last stalled, or 0. */
        long buffering;
        long stalled;

        Playback(Object player) {
            this.player = new WeakReference<>(player);
        }

        /** Holds it at [height] afresh. */
        void hold(int height) {
            this.height = height;
            lowered = 0;
            wait = 0;
            stalled = 0;
            own = SystemClock.uptimeMillis() + OWN_MS;
            MAIN.removeCallbacks(retry);
        }
    }

    private KickQuality() {
    }

    // ---------------------------------------------------------------------------------------------
    // The quality

    /** Injection point: the start of the player's prepare(), which loads a source: it starts at the kept quality. */
    public static void onLoad(Object player) {
        if (player == null || !on() || KickSpeed.clipEditor(player)) return;
        try {
            int height = kept();
            int cap = height > 0 ? KickPlayer.meteredCap(player) : 0;
            if (cap > 0 && cap < height) height = cap;
            synchronized (PLAYERS) {
                Playback playback = PLAYERS.get(player);
                if (playback == null) {
                    playback = new Playback(player);
                    PLAYERS.put(player, playback);
                    EXO_PLAYERS.put(exoPlayer(player), playback);
                }
                playback.hold(height);
                playback.played = false;
            }
            if (height <= 0) return;
            Logger.d("keep quality: starts at " + height);
            apply(player, height);
        } catch (RuntimeException e) {
            Logger.d("keep quality: " + e);
        }
    }

    /**
     * Injection point: the start of the player's setMaxResolution(VideoSize), before Kick's player or Quality on mobile
     * data see it: every stream start without a kept quality, Auto and every pick. A size set right after Kick
     * read the video tracks is a start or Auto, any other one a pick (see KickPlayer.onVideoTracksRead).
     */
    public static Object maxResolution(Object player, Object size) {
        if (applying == Thread.currentThread()) return size;
        if (player != null && on()) {
            try {
                boolean picked = size != null && !KickPlayer.tracksRead(player);
                int height = picked ? KickPlayer.sizeHeight(size) : 0;
                pick(player, height, height > 0 ? Math.min(KickPlayer.sizeWidth(size), height) : 0);
            } catch (RuntimeException e) {
                Logger.d("keep quality: " + e);
            }
        }
        return KickPlayer.maxResolution(player, size);
    }

    /** Holds [player] at [height], and later ones at [kept], the short side of an upright video; 0 is Auto. */
    private static void pick(Object player, int height, int kept) {
        synchronized (PLAYERS) {
            Playback playback = PLAYERS.get(player);
            if (playback == null || playback.height == 0 && height == 0) return;
            playback.hold(height);
        }
        SharedPreferences state = KickSpeed.state();
        if (state != null) state.edit().putInt(HEIGHT, kept).apply();
        Logger.d("keep quality: " + (height > 0 ? height + " was picked" : "Auto was picked"));
    }

    /**
     * Injection point: the player's maxResolution as React Native reads it. Kick only reads it when a source is
     * ready, to start one without a ceiling on Auto, and with this patch in its quality menu, to tick the
     * picked one: the kept quality as the stream has it, or nothing on Auto.
     */
    public static Object picked(Object player, Object size) {
        if (player == null || !on() || KickSpeed.clipEditor(player)) return size;
        try {
            int height;
            synchronized (PLAYERS) {
                Playback playback = PLAYERS.get(player);
                height = playback == null ? 0 : playback.height;
            }
            if (height <= 0) return null;
            int track = KickPlayer.startingHeight(KickPlayer.videoHeights(player), height, true);
            // Looking at the tracks here must not make the next ceiling a start.
            KickPlayer.forgetTracksRead();
            return KickPlayer.videoSize(Integer.MAX_VALUE, track > 0 ? track : height);
        } catch (RuntimeException e) {
            Logger.d("keep quality: " + e);
            return size;
        }
    }

    /**
     * Injection point: before Kick builds the track selection parameters with a new ceiling, on the main thread. Its
     * own smallest size is none, and what was set here before is still in them.
     */
    public static void constrain(Object exoPlayer, Object builder) {
        if (exoPlayer == null || !on()) return;
        int height;
        synchronized (PLAYERS) {
            Playback playback = EXO_PLAYERS.get(exoPlayer);
            if (playback == null) return;
            height = playback.lowered > 0 ? 0 : playback.height;
        }
        setMinVideoSize(builder, 0, height);
    }

    /** Has Kick's player set [height] as its ceiling, and with it what [constrain] adds. */
    private static void apply(Object player, int height) {
        applying = Thread.currentThread();
        try {
            setMaxResolution(player, KickPlayer.videoSize(Integer.MAX_VALUE, height));
        } finally {
            applying = null;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // The way out for a slow connection, on the main thread

    /** Injection point: the start of onPlaybackStateChanged(int) of Kick's Media3 listener. */
    public static void onPlaybackState(Object player, int state) {
        if (player == null || !on()) return;
        long now = SystemClock.uptimeMillis();
        boolean again = false;
        Playback playback;
        synchronized (PLAYERS) {
            playback = PLAYERS.get(player);
            if (playback == null) return;
            MAIN.removeCallbacks(playback.watch);
            if (state == READY) playback.played = true;
            if (state != BUFFERING) {
                playback.buffering = 0;
                return;
            }
            playback.buffering = now;
            MAIN.postDelayed(playback.watch, STALLED_MS);
            if (playback.played && now >= playback.own && playing(player)) {
                again = playback.stalled > 0 && now - playback.stalled < REPEATED_MS;
                playback.stalled = now;
                playback.steady = now;
            }
        }
        if (again) lower(playback, "stalled twice");
    }

    /** Injection point: the start of onPositionDiscontinuity of that listener, which a seek calls before it buffers. */
    public static void onSeek(Object player) {
        if (player == null || !on()) return;
        synchronized (PLAYERS) {
            Playback playback = PLAYERS.get(player);
            if (playback != null) playback.own = SystemClock.uptimeMillis() + OWN_MS;
        }
    }

    /** Injection point: the start of the player's close(). */
    public static void onClose(Object player) {
        if (player == null || !on()) return;
        synchronized (PLAYERS) {
            Playback playback = PLAYERS.remove(player);
            if (playback == null) return;
            EXO_PLAYERS.values().remove(playback);
            playback.buffering = 0;
            playback.hold(0);
            MAIN.removeCallbacks(playback.watch);
        }
    }

    /** Still buffering after [STALLED_MS]: too slow, unless it is paused. Looked at again after as long. */
    private static void watch(Playback playback) {
        Object player = playback.player.get();
        if (player == null) return;
        synchronized (PLAYERS) {
            if (playback.buffering == 0) return;
        }
        if (playing(player)) lower(playback, "didn't play for " + STALLED_MS / 1000 + " seconds");
        MAIN.postDelayed(playback.watch, STALLED_MS);
    }

    /** Goes from the held quality, or the one it was lowered to, to the stream's next one below, if it has one. */
    private static void lower(Playback playback, String why) {
        Object player = playback.player.get();
        if (player == null) return;
        try {
            List<Integer> heights = KickPlayer.videoHeights(player);
            KickPlayer.forgetTracksRead();
            int next = 0;
            synchronized (PLAYERS) {
                if (playback.height <= 0) return;
                boolean held = playback.lowered == 0;
                int from = held ? KickPlayer.startingHeight(heights, playback.height, true) : playback.lowered;
                for (int height : heights) if (height < from && height > next) next = height;
                if (next == 0) return;
                long now = SystemClock.uptimeMillis();
                if (held) playback.wait = playback.wait == 0 ? RETRY_MS : Math.min(2 * playback.wait, LAST_RETRY_MS);
                playback.lowered = next;
                playback.stalled = 0;
                playback.steady = now;
                playback.own = now + OWN_MS;
                MAIN.removeCallbacks(playback.retry);
                MAIN.postDelayed(playback.retry, playback.wait);
            }
            Logger.d("keep quality: " + why + ", down to " + next);
            apply(player, next);
        } catch (RuntimeException e) {
            Logger.d("keep quality: " + e);
        }
    }

    /** Back to the picked quality once there was no stall for as long as it was to wait. */
    private static void retry(Playback playback) {
        Object player = playback.player.get();
        if (player == null) return;
        int height;
        synchronized (PLAYERS) {
            height = playback.height;
            if (height <= 0 || playback.lowered == 0) return;
            long now = SystemClock.uptimeMillis();
            long left = playback.steady + playback.wait - now;
            if (left > 0 || playback.buffering > 0 || !playing(player)) {
                MAIN.postDelayed(playback.retry, left > 0 ? left : RETRY_MS);
                return;
            }
            playback.lowered = 0;
            playback.stalled = 0;
            playback.own = now + OWN_MS;
        }
        Logger.d("keep quality: tries " + height + " again");
        try {
            apply(player, height);
        } catch (RuntimeException e) {
            Logger.d("keep quality: " + e);
        }
    }

    private static int kept() {
        SharedPreferences state = KickSpeed.state();
        try {
            return state == null ? 0 : state.getInt(HEIGHT, 0);
        } catch (ClassCastException e) {
            Logger.d("keep quality: " + e);
            return 0;
        }
    }

    private static boolean on() {
        Boolean value = on;
        if (value == null) on = value = Settings.isRegistered(PIN) && Settings.isEnabled(PIN);
        return value;
    }

    // ---------------------------------------------------------------------------------------------
    // Bridges, filled in at patch time.

    /** ((VideoPlayer) player).getPlayer(). */
    private static Object exoPlayer(Object player) {
        return null;
    }

    /** ((VideoPlayer) player).getPlayer().getPlayWhenReady(): it is meant to play. */
    private static boolean playing(Object player) {
        return false;
    }

    /** ((VideoPlayer) player).setMaxResolution((VideoSize) size). */
    private static void setMaxResolution(Object player, Object size) {
    }

    /** ((TrackSelectionParameters.Builder) builder).setMinVideoSize(width, height). */
    private static void setMinVideoSize(Object builder, int width, int height) {
    }
}

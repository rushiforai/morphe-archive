package io.github.jordanwoodson.extension.shared.kick;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * The speed of Kick's player: Default playback speed, Remember playback speed and Hold for 2x speed. All three set it
 * through the player's own setter, so Kick's speed menu shows it.
 *
 * A recording (a video or a clip) starts at the remembered or the default speed; a speed picked in Kick's menu
 * stands for as long as that player lives, as in Kick itself. A stream that is live, also one that was rewound, plays
 * at 1x: faster than that it would run into the live edge and stall. The clip editor keeps its own. While both are off
 * nothing is set.
 *
 * Hold for 2x speed is a long press KickTouch reads; here it changes the speed and puts it back.
 */
@SuppressWarnings("unused")
public final class KickSpeed {
    static final String DEFAULT = "default_speed";
    static final String REMEMBER = "remember_speed";
    static final String HOLD = "hold_speed";
    static final float FAST = 2f;
    /** The name Kick gives the looping player of its clip editor, where a clip is cut at normal speed. */
    private static final String CLIP_EDITOR = "ClipCreator";
    /** Media3's Player.STATE_READY. */
    static final int READY = 3;
    /** What Lurk keeps for Kick's player on this phone; not a setting. */
    private static final String STATE = "lurk_kick";
    private static final String SPEED = "speed";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final class Playback {
        /** A source was loaded and hasn't been ready to play yet. */
        boolean loading;
        /** The speed last picked in Kick's menu on this player, or 0. */
        float picked;
    }

    /** By Kick's player. React Native picks a speed on its own thread, so every use is synchronized. */
    private static final Map<Object, Playback> PLAYERS = new WeakHashMap<>();
    /** The player a finger holds at 2x, and the speed it had. Main thread only. */
    private static WeakReference<Object> held = new WeakReference<>(null);
    private static float before;

    private KickSpeed() {
    }

    // ---------------------------------------------------------------------------------------------
    // Default and remembered speed

    /** Injection point: the start of the player's prepare(), which loads a source. */
    public static void onLoad(Object player) {
        if (player == null || !starts() || clipEditor(player)) return;
        synchronized (PLAYERS) {
            playback(player).loading = true;
        }
    }

    /**
     * Injection point: React Native's `player.playbackRate = speed`, which only Kick's speed menu sets. Lurk's own
     * changes don't come through here.
     */
    public static void onPicked(Object player, float speed) {
        if (player == null || speed <= 0 || !starts()) return;
        synchronized (PLAYERS) {
            playback(player).picked = speed;
        }
        if (!on(REMEMBER)) return;
        SharedPreferences state = state();
        if (state != null) state.edit().putFloat(SPEED, speed).apply();
        Logger.d("speed: remembered " + speed);
    }

    /**
     * Injection point: the start of onPlaybackStateChanged(int) of Kick's Media3 listener, on the main thread. The
     * first time a source is ready, before its first frame plays, it gets its speed: only then does Media3 know whether
     * it is live. Later ones (after a stall or a seek) leave the speed alone.
     */
    public static void onPlaybackState(Object player, int playbackState) {
        if (player == null || playbackState != READY || !starts()) return;
        float picked;
        synchronized (PLAYERS) {
            Playback playback = playback(player);
            if (!playback.loading) return;
            playback.loading = false;
            picked = playback.picked;
        }
        try {
            float speed = live(player) ? 1f : picked > 0 ? picked : startSpeed();
            if (speed <= 0 || speed == speed(player)) return;
            setSpeed(player, speed);
            Logger.d("speed: starts at " + speed);
        } catch (RuntimeException e) {
            Logger.d("speed: " + e);
        }
    }

    /** The speed a recording starts at: the remembered one, else the default, else 0 for Kick's own. */
    private static float startSpeed() {
        if (on(REMEMBER)) {
            try {
                SharedPreferences state = state();
                float remembered = state == null ? 0 : state.getFloat(SPEED, 0);
                if (remembered > 0) return remembered;
            } catch (ClassCastException e) {
                Logger.d("speed: " + e);
            }
        }
        return Settings.isRegistered(DEFAULT) ? Settings.getInt(DEFAULT) / 100f : 0;
    }

    private static boolean starts() {
        return on(REMEMBER) || Settings.isRegistered(DEFAULT) && Settings.getInt(DEFAULT) > 0;
    }

    private static Playback playback(Object player) {
        Playback playback = PLAYERS.get(player);
        if (playback == null) {
            playback = new Playback();
            PLAYERS.put(player, playback);
        }
        return playback;
    }

    // ---------------------------------------------------------------------------------------------
    // Hold for 2x speed, on the main thread

    /** Whether a long press on this player view is Lurk's to speed it up: the switch is on and a recording plays. */
    static boolean takes(View view) {
        if (!on(HOLD)) return false;
        Object player = videoPlayer(view);
        return player != null && playing(player) && !live(player);
    }

    /** Plays the view's recording at 2x. False when it already is that fast by Kick's own menu. */
    static boolean hold(View view) {
        Object player = videoPlayer(view);
        if (player == null) return false;
        float speed = speed(player);
        if (speed >= FAST) return false;
        before = speed;
        held = new WeakReference<>(player);
        setSpeed(player, FAST);
        Logger.d("hold speed: " + speed + " to " + FAST);
        return true;
    }

    /** The finger lifted: back to the speed before, unless something else changed it meanwhile. */
    static void release() {
        Object player = held.get();
        held = new WeakReference<>(null);
        if (player == null) return;
        float speed = before;
        // Kick's player hands a speed to Media3 in a message to this thread, and Media3's answer sets the player's own.
        // Two changes ahead of the first message would answer each other for ever, so this one queues up behind it.
        MAIN.post(() -> {
            if (speed(player) != FAST) return;
            setSpeed(player, speed);
            Logger.d("hold speed: back to " + speed);
        });
    }

    private static boolean on(String key) {
        return Settings.isRegistered(key) && Settings.isEnabled(key);
    }

    static boolean clipEditor(Object player) {
        return CLIP_EDITOR.equals(id(player));
    }

    static SharedPreferences state() {
        Context context = Settings.appContext();
        return context == null ? null : context.getSharedPreferences(STATE, Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------------------------------------
    // Bridges, filled in at patch time.

    /** ((VideoView) view).getVideoPlayer(), or null. */
    private static Object videoPlayer(View view) {
        return null;
    }

    /** ((VideoPlayer) player).getPlayerId(). */
    private static Object id(Object player) {
        return null;
    }

    /** ((VideoPlayer) player).getPlayer().isCurrentMediaItemLive(): also true for a live stream that was rewound. */
    private static boolean live(Object player) {
        return false;
    }

    /** ((VideoPlayer) player).getPlayer().isPlaying(). */
    private static boolean playing(Object player) {
        return false;
    }

    /** ((VideoPlayer) player).getPlaybackParameters().speed. */
    private static float speed(Object player) {
        return 0;
    }

    /** ((VideoPlayer) player).setPlaybackParameters(new PlaybackParameters(speed)); the player corrects the pitch. */
    private static void setSpeed(Object player, float speed) {
    }
}

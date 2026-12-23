package io.github.jordanwoodson.extension.shared.rumble;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.KeyEvent;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Network;
import io.github.jordanwoodson.extension.shared.SleepTimer;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Playback settings for Rumble: start quality, signed-out resume, remembered speed and the sleep timer. With a
 * setting off, each hook returns Rumble's own value.
 */
@SuppressWarnings("unused")
public final class RumblePlayback {
    static final String QUALITY = "video_quality";
    static final String LIVE = "video_quality_live";
    static final String MOBILE = "video_quality_mobile";
    static final String REMEMBER_SPEED = "remember_speed";
    static final String DEFAULT_SPEED = "default_speed";

    /** Lurk's own state for Rumble (not user choices, which are in the settings file). */
    private static final String STATE = "lurk_rumble";
    private static final String SPEED = "speed";
    /** The video page in Rumble's enum of what a speed applies to; its other constant is everything else. */
    private static final String VIDEO_PAGE = "VideoDetails";
    /** The remembered speed while there is no Context to keep it in (probes). */
    private static volatile String speedInMemory;

    private RumblePlayback() {
    }

    // ---------------------------------------------------------------------------------------------
    // Default video quality

    /** The default quality's height, 0 for Rumble's default or when Default video quality isn't included. */
    static int wifiHeight() {
        return Settings.isRegistered(QUALITY) ? Settings.getInt(QUALITY) : 0;
    }

    /** The highest height to start at on mobile data, 0 for no cap. */
    static int capHeight() {
        return Settings.isRegistered(MOBILE) ? Settings.getInt(MOBILE) : 0;
    }

    /** Whether the mobile-data cap applies to the video starting now. */
    static boolean capActive() {
        return capHeight() > 0 && Network.isMetered(Settings.appContext());
    }

    /** Whether a default quality applies to live streams too (Live streams too). */
    static boolean liveToo() {
        return Settings.isRegistered(LIVE) && Settings.isEnabled(LIVE);
    }

    /**
     * Whether the video the player is loading on this thread is live. The player's video load sets it and
     * the start-source chooser it calls next reads and clears it; other callers of the chooser (the Shorts
     * cache) find none, and Shorts aren't live.
     */
    private static final ThreadLocal<Boolean> LOADING_LIVE = new ThreadLocal<>();

    /** Injection point: the start of the player's video load, with the video it loads. */
    public static void loadingVideo(Object video) {
        boolean live = false;
        if (video != null) {
            try {
                Object status = liveStatus(video);
                String name = status instanceof Enum ? ((Enum<?>) status).name() : "";
                // Rumble's player counts a stream that is live or not started yet (OFFLINE) as live.
                live = "LIVE".equals(name) || "OFFLINE".equals(name);
            } catch (RuntimeException e) {
                Logger.d("quality: no live status, " + e);
            }
        }
        LOADING_LIVE.set(live);
    }

    /**
     * Injection point: the start of Rumble's start-source chooser, with its sources, the height it starts at
     * when there is no Auto (720p, or the Shorts' own), whether Auto may be picked and data saver. Rumble
     * starts on Auto whenever it may and a source is Auto. Returns the height to start at without Auto, or
     * -1 to leave Rumble's choice.
     */
    public static int startHeight(List<?> sources, int height, boolean allowAuto, boolean lowQuality) {
        Boolean loading = LOADING_LIVE.get();
        LOADING_LIVE.remove();
        boolean live = loading != null && loading;
        if (lowQuality) return -1; // Data saver picks the lowest source; it wins.
        int wifi = wifiHeight();
        boolean useDefault = wifi > 0 && (!live || liveToo());
        int cap = capActive() ? capHeight() : 0;
        if (cap <= 0) return useDefault ? wifi : -1;
        int[] heights = new int[sources == null ? 0 : sources.size()];
        boolean auto = false;
        for (int i = 0; i < heights.length; i++) {
            try {
                heights[i] = sourceHeight(sources.get(i));
            } catch (RuntimeException e) {
                heights[i] = 0;
            }
            if (heights[i] == 0) auto = true;
        }
        int base;
        if (useDefault) base = wifi;
        else if (allowAuto && auto) base = cap; // Auto on mobile data starts at the cap.
        else base = height;
        return cappedHeight(base, cap, heights);
    }

    /**
     * The height to start at under a cap: [base] (what Rumble or the default quality would start at),
     * lowered to the highest available height at or below the cap. Rumble picks the source nearest a height,
     * which can land above the cap when no source matches; an available height can't. Without any, the
     * lowest height, and without sources the target itself (Rumble then falls back to Auto).
     */
    static int cappedHeight(int base, int cap, int[] heights) {
        int target = base > 0 ? Math.min(base, cap) : cap;
        int best = 0;
        int lowest = Integer.MAX_VALUE;
        for (int height : heights) {
            if (height <= 0) continue;
            if (height <= target && height > best) best = height;
            if (height < lowest) lowest = height;
        }
        if (best > 0) return best;
        return lowest != Integer.MAX_VALUE ? lowest : target;
    }

    // ---------------------------------------------------------------------------------------------
    // Resume videos when signed out

    /**
     * Injection point: where a video starts when you aren't signed in, which is 0 in Rumble. Returns the
     * position Rumble kept on the phone (milliseconds) while the switch is on.
     */
    public static long signedOutPosition(long local) {
        return Settings.isEnabled("resume_signed_out") && local > 0 ? local : 0;
    }

    // ---------------------------------------------------------------------------------------------
    // Remember playback speed

    /** Whether a speed was picked since Rumble last reset its speeds to 1x. */
    private static volatile boolean pickedSinceReset;

    /** Injection point: a speed picked in the player (a constant of Rumble's speed enum). */
    public static void onSpeedPicked(Enum<?> speed) {
        if (speed == null) return;
        pickedSinceReset = true;
        if (!on(REMEMBER_SPEED)) return;
        speedInMemory = speed.name();
        SharedPreferences state = state();
        if (state != null) state.edit().putString(SPEED, speed.name()).apply();
    }

    /** Injection point: Rumble setting every speed back to 1x (its player service starting over). */
    public static void onSpeedReset() {
        pickedSinceReset = false;
    }

    /**
     * Injection point: the speed a player starts at. Returns the speed last picked while Remember playback speed
     * is on; otherwise, until a speed is picked, the default playback speed; else null for Rumble's own (1x
     * unless picked). {@code normal} is the enum's 1x constant, {@code scope} what the player is for: the speed can
     * only be picked on the video page, so feed previews and Shorts keep Rumble's 1x.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Enum<?> rememberedSpeed(Enum<?> normal, Enum<?> scope) {
        if (normal == null || scope == null || !VIDEO_PAGE.equals(scope.name())) return null;
        String name = null;
        if (on(REMEMBER_SPEED)) {
            try {
                SharedPreferences state = state();
                name = state != null ? state.getString(SPEED, null) : speedInMemory;
            } catch (RuntimeException e) {
                // Storage that can't be read, or a value of another type: no remembered speed.
                name = null;
            }
        }
        if (name == null && !pickedSinceReset) name = defaultSpeedName();
        if (name == null) return null;
        try {
            return Enum.valueOf((Class) normal.getDeclaringClass(), name);
        } catch (RuntimeException e) {
            // Not a speed of this version, or an enum whose values the runtime can't list: Rumble's own.
            return null;
        }
    }

    /** The default playback speed as a constant name of Rumble's speed enum, or null for 1x. */
    static String defaultSpeedName() {
        if (!Settings.isRegistered(DEFAULT_SPEED)) return null;
        switch (Settings.getInt(DEFAULT_SPEED)) {
            case 25: return "SPEED_0_25";
            case 50: return "SPEED_0_5";
            case 75: return "SPEED_0_75";
            case 90: return "SPEED_0_9";
            case 125: return "SPEED_1_25";
            case 150: return "SPEED_1_5";
            case 175: return "SPEED_1_75";
            case 200: return "SPEED_2";
            default: return null;
        }
    }

    /** Whether a switch of an included patch is on; keys of patches left out count as off. */
    private static boolean on(String key) {
        return Settings.isRegistered(key) && Settings.isEnabled(key);
    }

    private static SharedPreferences state() {
        Context context = Settings.appContext();
        return context == null ? null : context.getSharedPreferences(STATE, Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------------------------------------
    // Sleep timer

    private static volatile boolean pauseActionSet;
    /** Listeners whose player stopped playing without being paused: it buffers, or one video ended in a row. */
    private static final Set<Object> WAITING = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));

    /**
     * Injection point: the player service's listener seeing playback start or stop (Media3's
     * onIsPlayingChanged). "Not playing" is also what a stream that buffers reports, with the player still set
     * to play. That is not a stop: the timer keeps counting, pauses the stream even if its time runs out
     * during the stall, and doesn't start over when the picture comes back. (It used to start over at every
     * stall, so a stream that stalled now and then was never paused.) Only a real pause, which clears the
     * player's play-when-ready, stops the timer, and the play after it starts it again.
     */
    public static void onPlayingChanged(Object listener, boolean playing) {
        setPauseAction();
        if (listener == null) return;
        if (playing) {
            if (!WAITING.remove(listener)) SleepTimer.onPlay(listener);
        } else if (wantsToPlay(listener)) {
            WAITING.add(listener);
        } else {
            WAITING.remove(listener);
            SleepTimer.onStop(listener);
        }
    }

    private static void setPauseAction() {
        if (pauseActionSet) return;
        pauseActionSet = true;
        SleepTimer.setPauseAction(RumblePlayback::pauseStarted);
    }

    /** The TV that Rumble casts to, as the timer's player: there is one cast at a time, whatever page is open. */
    private static final Object CAST = new Object();
    private static boolean castPlaying;

    /**
     * Injection point: Rumble's player hearing whether the TV (Roku, Fire TV or Google Cast) plays, and false when
     * casting ends. Rumble pauses the player on the phone when casting starts, which stops the timer for it, and the
     * TV would play on all night. A page that is opened again while the TV plays reports the same playback once more,
     * which isn't a new start.
     */
    public static void onCastPlaying(boolean playing) {
        setPauseAction();
        if (playing) {
            ENDS.remove(CAST);
            if (!WAITING.remove(CAST) && !castPlaying) SleepTimer.onPlay(CAST);
            castPlaying = true;
            stayAwake(true);
        } else if (castPlaying && castSetToPlay()) {
            // It loads, or its video ended: the same two cases as on the phone.
            WAITING.add(CAST);
            stopUnlessNext(CAST);
        } else {
            castStopped();
        }
    }

    private static void castStopped() {
        castPlaying = false;
        WAITING.remove(CAST);
        ENDS.remove(CAST);
        SleepTimer.onStop(CAST);
        stayAwake(false);
    }

    private static PowerManager.WakeLock awake;

    /**
     * Nothing plays on the phone while it casts, so with its screen off it may sleep, and the timer with it. Keeps
     * the processor awake until the timer has run out; does nothing with the timer off.
     */
    private static void stayAwake(boolean casting) {
        try {
            if (!casting) {
                if (awake != null && awake.isHeld()) awake.release();
                return;
            }
            int minutes = Settings.getInt(SleepTimer.KEY);
            if (minutes <= 0 || (awake != null && awake.isHeld())) return;
            if (awake == null) {
                Context context = Settings.appContext();
                PowerManager power = context == null ? null : context.getSystemService(PowerManager.class);
                if (power == null) return;
                awake = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "lurk:sleep_timer");
                awake.setReferenceCounted(false);
            }
            awake.acquire((minutes + 1) * 60_000L);
        } catch (RuntimeException e) {
            Logger.d("sleep timer: can't keep the phone awake, " + e);
        }
    }

    /** Media3's STATE_ENDED. */
    private static final int ENDED = 4;
    /** How long after a video's end the next one may still start by itself (Rumble counts down to it). */
    private static final long NEXT_VIDEO_MILLIS = 60_000;
    /** Listeners whose video ended, with the number of that end. */
    private static final Map<Object, Integer> ENDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static int ends;

    /**
     * Injection point: the player service's listener seeing Media3's onPlaybackStateChanged. A video that ended
     * still wants to play, and one that autoplay starts after it doesn't start the timer over. But when nothing
     * follows, playback is over, and the timer mustn't say later that it paused it.
     */
    public static void onPlaybackState(Object listener, int state) {
        if (listener == null) return;
        if (state != ENDED) {
            ENDS.remove(listener);
            return;
        }
        stopUnlessNext(listener);
    }

    /** Counts a player that waits as stopped, unless it plays again soon. */
    private static void stopUnlessNext(Object player) {
        int end = ++ends;
        ENDS.put(player, end);
        WeakReference<Object> ended = new WeakReference<>(player);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Object still = ended.get();
            Integer last = still == null ? null : ENDS.get(still);
            if (last == null || last != end) return;
            ENDS.remove(still);
            if (still == CAST) castStopped();
            else if (WAITING.remove(still)) SleepTimer.onStop(still);
        }, NEXT_VIDEO_MILLIS);
    }

    private static boolean wantsToPlay(Object listener) {
        try {
            return playWhenReady(listener);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Replaced at patch time: whether the listener's player is set to play (Media3's playWhenReady), which
     * stays true while it buffers. False without the bridge, when every "not playing" counts as a stop.
     */
    private static boolean playWhenReady(Object listener) {
        return false;
    }

    /**
     * Pauses each player service whose listener reported playback, through the pause Rumble's media session
     * uses. Only when none could be paused does it fall back to a media key, which the system sends to the
     * active media session, possibly another app's.
     */
    static void pauseStarted() {
        int paused = 0;
        List<Object> started = SleepTimer.started();
        for (Object listener : started) {
            if (listener == CAST) {
                if (pauseTv()) paused++;
                continue;
            }
            try {
                if (pausePlayer(listener)) paused++;
            } catch (Throwable t) {
                Logger.d("sleep timer: " + t);
            }
            // A player paused while it was buffering reports nothing more: it is stopped as of now.
            if (WAITING.remove(listener)) SleepTimer.onStop(listener);
        }
        if (paused > 0) {
            Logger.d("sleep timer: paused " + paused + " player" + (paused == 1 ? "" : "s"));
        } else if (started.size() > 1 || !started.contains(CAST)) {
            pauseByMediaKey();
        }
    }

    private static boolean pauseTv() {
        boolean paused = false;
        try {
            paused = castSetToPlay() && pauseCast();
        } catch (Throwable t) {
            Logger.d("sleep timer: " + t);
        }
        castStopped();
        return paused;
    }

    /** Replaced at patch time: pauses the TV that Rumble casts to; false when there is none. */
    private static boolean pauseCast() {
        return false;
    }

    /** Replaced at patch time: whether Rumble casts and the TV is set to play (Media3's playWhenReady). */
    private static boolean castSetToPlay() {
        return false;
    }

    /** Replaced at patch time: pauses the player of a player service listener; false if it has none. */
    private static boolean pausePlayer(Object listener) {
        return false;
    }

    /** Fallback: a media key, as a headset's pause button would send, to the system's active media session. */
    static void pauseByMediaKey() {
        Context context = Settings.appContext();
        AudioManager audio = context == null ? null : context.getSystemService(AudioManager.class);
        if (audio == null) {
            Logger.d("sleep timer: no audio service");
            return;
        }
        long now = SystemClock.uptimeMillis();
        audio.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
        audio.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
        Logger.d("sleep timer: sent pause");
    }

    /** Replaced at patch time: a player video source's height (0 for Auto). */
    private static int sourceHeight(Object source) {
        return 0;
    }

    /** Replaced at patch time: a video's livestream status (an enum: UNKNOWN, ENDED, OFFLINE, LIVE). */
    private static Object liveStatus(Object video) {
        return null;
    }
}

package app.southstar21.extension.youtubemusic.player;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioTrack;
import android.media.MediaMetadata;
import android.media.VolumeShaper;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks' fades: the volume rises over a song's first seconds and falls over its last.
 * <p>
 * The audio output (Media3's audio sink) hands the patch its track whenever it sets the track's
 * volume. While a fade is set, a ticker on a thread of its own fades the tracks with volume
 * shapers, which scale whatever volume a track is given (by YouTube Music, or by another patch
 * such as Morphe Patches' Smart loudness control), so the fade never fights over the volume.
 * There can be more than one track: Morphe Patches' Crossfade plays two songs at once.
 * Where the song is comes from YouTube Music itself, as it makes up the state for its media session
 * (see {@link #state}): the session only hears of it up to a second later, and a fade in would come
 * after a second at full volume. The song's length, and the state where that can't be read, come from
 * the media session its playback notification carries. {@link SongClock} covers what neither has said yet.
 * The position worked out between two states can run a
 * little ahead (after a seek, while the song buffers) until a pause puts it right. So a pause
 * keeps the level reached while playing, and playback going on glides from it to the level for
 * where the song is, rather than jumping. The ticker looks again as soon as playback goes on.
 */
@SuppressWarnings("unused")
public final class PlayerFade {
    public static final String[] FADE_IN_NAMES = {"Off", "1 s", "2 s", "3 s", "5 s"};
    public static final String[] FADE_OUT_NAMES = {"Off", "2 s", "3 s", "5 s", "8 s"};
    /** How low a fade goes: to half the volume, a quarter, or silence. */
    public static final String[] DEPTH_NAMES = {"Soft", "Medium", "Full"};
    /** What the fades are for, by the output the song plays on. */
    public static final String[] OUTPUT_NAMES = {"Always", "Bluetooth", "Headset", "Both"};
    private static final float[] IN_SECONDS = {0f, 1f, 2f, 3f, 5f};
    private static final float[] OUT_SECONDS = {0f, 2f, 3f, 5f, 8f};
    private static final float[] FLOOR = {0.5f, 0.25f, 0f};

    private static final long TICK_MS = 40;
    private static final long IDLE_TICK_MS = 400;
    private static final long SESSION_RETRY_MS = 3000;
    /**
     * A new track can play before YouTube Music's notification names the session. This long, it's
     * looked for often, and the fade in goes by the track's own time.
     */
    static final long SESSION_WAIT_MS = 6000;
    private static final long SESSION_WAIT_RETRY_MS = 100;

    /** The audio output's tracks, each with its shaper. Guarded by the class lock. */
    private static final Map<AudioTrack, Shaped> tracks = new WeakHashMap<>();

    /** A track's shaper, held here (one that's garbage collected is closed), and its level. */
    private static final class Shaped {
        VolumeShaper shaper;
        float level = 1f;
        /** Whether its output is one the fades are for, and when that was looked up. */
        boolean faded = true;
        long outputAt;
    }

    /** How often a track's output is looked up, while the fades aren't for every one. */
    private static final long OUTPUT_MS = 1000;

    /** What YouTube Music last said of playback, right as it changed; null before, or if it can't be read. */
    private static volatile Said said;

    private static final class Said {
        final int state;
        final long position;
        final float speed;
        final long at;

        Said(int state, long position, float speed, long at) {
            this.state = state;
            this.position = position;
            this.speed = speed;
            this.at = at;
        }
    }

    /**
     * Called by the patch with each playback state YouTube Music makes up for its media session,
     * before the session gets it: one of PlaybackState's states, where the song is (ms), and the speed.
     */
    public static void state(int state, long position, float speed) {
        try {
            said = new Said(state, Math.max(0, position), speed, SystemClock.elapsedRealtime());
            if (fading()) kick();
            PlaybackSpeed.playbackChanged();
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Fade", t);
        }
    }

    /** The fade's scale last worked out while playing, kept while paused. */
    private static volatile float held = -1f;
    /** Where the song was paused (ms), or -1 when it isn't; and when playing went on, from what. */
    private static volatile long pausedAt = -1;
    private static volatile long resumedAt;
    private static volatile float resumedFrom = -1f;
    /** How long playing again takes to get from the level kept to the one for its spot. */
    private static final long RESUME_GLIDE_MS = 500;
    /** A move this far while paused is a seek: no glide then. */
    private static final long SEEK_MS = 1500;

    private static Handler handler;
    private static boolean ticking;
    private static final Runnable TICK = PlayerFade::tick;
    private static volatile MediaController controller;
    private static long sessionCheckedAt;
    /** When the latest track came (elapsed time), or 0 before the first. */
    private static volatile long trackAt;

    private PlayerFade() {
    }

    /**
     * Called by the patch whenever the audio output sets its track's volume, which it also does
     * for each new track before it plays: a new track starts at the fade's level.
     */
    public static void track(AudioTrack audioTrack) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || audioTrack == null) return;
            boolean added;
            synchronized (PlayerFade.class) {
                added = !tracks.containsKey(audioTrack);
                if (added) tracks.put(audioTrack, new Shaped());
            }
            if (added) trackAt = SystemClock.elapsedRealtime();
            if (!fading()) return;
            // The ticker's thread first: the media session's callbacks run on it.
            start();
            if (added) {
                float level = gain();
                synchronized (PlayerFade.class) {
                    Shaped shaped = tracks.get(audioTrack);
                    if (shaped != null && level < 1f && faded(audioTrack, shaped)
                            && !shape(audioTrack, shaped, level, false)) {
                        tracks.remove(audioTrack);
                    }
                }
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Fade", t);
        }
    }

    /** The fade settings changed: the ticker starts, or puts the volume back. */
    public static void refresh() {
        boolean any;
        synchronized (PlayerFade.class) {
            any = !tracks.isEmpty();
        }
        if (any) start();
    }

    private static boolean fading() {
        return Settings.fadeIn() > 0 || Settings.fadeOut() > 0;
    }

    private static synchronized void start() {
        if (handler == null) {
            HandlerThread thread = new HandlerThread("southstar21 fade");
            thread.start();
            handler = new Handler(thread.getLooper());
        }
        if (ticking) return;
        ticking = true;
        handler.post(TICK);
    }

    /** Playback started, paused or moved: a tick now, rather than at the next idle one. */
    private static synchronized void kick() {
        if (!ticking || handler == null) return;
        handler.removeCallbacks(TICK);
        handler.post(TICK);
    }

    private static void tick() {
        long next = TICK_MS;
        try {
            if (!fading()) {
                // Off: the shapers go, and the ticker stops.
                synchronized (PlayerFade.class) {
                    for (Shaped shaped : tracks.values()) unshape(shaped);
                    ticking = false;
                }
                return;
            }
            float level = gain();
            synchronized (PlayerFade.class) {
                if (tracks.isEmpty()) {
                    ticking = false;
                    return;
                }
                List<AudioTrack> released = new ArrayList<>();
                for (Map.Entry<AudioTrack, Shaped> entry : tracks.entrySet()) {
                    Shaped shaped = entry.getValue();
                    float own = level >= 1f || faded(entry.getKey(), shaped) ? level : 1f;
                    boolean change = shaped.shaper == null ? own < 0.999f : Math.abs(own - shaped.level) > 0.001f;
                    if (change && !shape(entry.getKey(), shaped, own, true)) released.add(entry.getKey());
                }
                for (AudioTrack audioTrack : released) tracks.remove(audioTrack);
            }
            Said now = said(controller);
            // A new track is faded by its own time until something is said of it.
            if (!waitingForSession() && (now == null || now.state != PlaybackState.STATE_PLAYING)) next = IDLE_TICK_MS;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Fade", t);
            next = IDLE_TICK_MS;
        }
        handler.postDelayed(TICK, next);
    }

    /** Whether the fades are for the output this track plays on. Holding the class lock. */
    private static boolean faded(AudioTrack audioTrack, Shaped shaped) {
        int wanted = Settings.fadeOutput();
        if (wanted == 0) return true;
        long now = SystemClock.elapsedRealtime();
        if (shaped.outputAt != 0 && now - shaped.outputAt < OUTPUT_MS) return shaped.faded;
        AudioDeviceInfo device = audioTrack.getRoutedDevice();
        // No device yet before it plays: the one it will most likely get.
        int kind = device != null ? AudioOutput.kindOf(device.getType()) : AudioOutput.current(Settings.context());
        shaped.outputAt = now;
        shaped.faded = isFor(wanted, kind);
        return shaped.faded;
    }

    /** Whether the fades, set to {@code wanted} (an index into OUTPUT_NAMES), are for this kind of output. */
    static boolean isFor(int wanted, int kind) {
        return wanted == 0 || wanted == kind || wanted == 3 && kind != AudioOutput.OTHER;
    }

    /**
     * Puts {@code audioTrack}'s volume at {@code level} of what it's given: over a tick when
     * {@code glide}, else at once. False if the track was released. Holding the class lock.
     */
    private static boolean shape(AudioTrack audioTrack, Shaped shaped, float level, boolean glide) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true;
        level = Math.max(0f, Math.min(1f, level));
        VolumeShaper.Configuration config = new VolumeShaper.Configuration.Builder()
                .setInterpolatorType(VolumeShaper.Configuration.INTERPOLATOR_TYPE_LINEAR)
                .setCurve(new float[]{0f, 1f}, new float[]{level, level})
                .setDuration(glide ? TICK_MS : 1)
                .build();
        try {
            if (shaped.shaper == null) {
                VolumeShaper created = audioTrack.createVolumeShaper(config);
                created.apply(VolumeShaper.Operation.PLAY);
                shaped.shaper = created;
            } else {
                // Joined: the glide starts from the level the shaper is at.
                shaped.shaper.replace(config, VolumeShaper.Operation.PLAY, glide);
            }
            shaped.level = level;
            return true;
        } catch (RuntimeException e) {
            // Released, or in a state that takes no shaper (IllegalStateException, or
            // IllegalArgumentException for other errors): a new track comes with the next song.
            unshape(shaped);
            return false;
        }
    }

    /** Takes the shaper off its track, which plays at the volume it's given again. Holding the class lock. */
    private static void unshape(Shaped shaped) {
        if (shaped.shaper != null) {
            try {
                shaped.shaper.close();
            } catch (Throwable ignored) {
                // Released with its track.
            }
        }
        shaped.shaper = null;
        shaped.level = 1f;
    }

    /** Guards the pause and resume state below: gain() runs on the player's thread and the ticker's. */
    private static final Object GAIN_LOCK = new Object();

    /** Whether a track came so recently that its session may still be on its way. */
    private static boolean waitingForSession() {
        return isWaiting(trackAt, SystemClock.elapsedRealtime());
    }

    static boolean isWaiting(long trackAt, long now) {
        return trackAt > 0 && now - trackAt < SESSION_WAIT_MS;
    }

    /** The volume's scale for where the song is now: 1 outside the fades. */
    private static float gain() {
        synchronized (GAIN_LOCK) {
            return gainLocked();
        }
    }

    /** The last word on playback: YouTube Music's own, or the session's where that can't be read. */
    private static Said said(MediaController session) {
        Said live = said;
        if (live != null) return live;
        PlaybackState state = session == null ? null : session.getPlaybackState();
        if (state == null) return null;
        long at = state.getLastPositionUpdateTime();
        return new Said(state.getState(), Math.max(0, state.getPosition()), state.getPlaybackSpeed(),
                at > 0 ? at : SystemClock.elapsedRealtime());
    }

    private static float gainLocked() {
        MediaController session = session();
        Said state = said(session);
        long now = SystemClock.elapsedRealtime();
        if (state == null) {
            // Nothing said yet: a new track plays a song from its start.
            return waitingForSession() ? levelAt(now - trackAt, 0) : 1f;
        }
        // Paused: the level it had, not one from a position that may lag behind.
        if (state.state == PlaybackState.STATE_PAUSED && held >= 0f) {
            if (pausedAt < 0) pausedAt = state.position;
            return held;
        }
        MediaMetadata metadata = session == null ? null : session.getMetadata();
        long duration = metadata == null ? 0 : metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
        boolean playing = state.state == PlaybackState.STATE_PLAYING;
        float gain = levelAt(SongClock.position(now, state.at, state.position, playing, state.speed, duration,
                trackAt, said != null), duration);
        if (!playing) {
            // Buffering, skipping to another song...: not going on from the pause.
            pausedAt = -1;
            return gain;
        }
        if (pausedAt >= 0) {
            boolean seeked = Math.abs(state.position - pausedAt) > SEEK_MS;
            resumedFrom = seeked ? -1f : held;
            resumedAt = now;
            pausedAt = -1;
        }
        long since = now - resumedAt;
        if (resumedFrom >= 0f && since < RESUME_GLIDE_MS) {
            gain = resumedFrom + (gain - resumedFrom) * since / (float) RESUME_GLIDE_MS;
        }
        held = gain;
        return gain;
    }

    /** The volume's scale at this position in a song this long (0 if unknown), as set. */
    private static float levelAt(long position, long duration) {
        return level(position, duration, IN_SECONDS[clamp(Settings.fadeIn(), IN_SECONDS.length)] * 1000f,
                OUT_SECONDS[clamp(Settings.fadeOut(), OUT_SECONDS.length)] * 1000f,
                FLOOR[clamp(Settings.fadeDepth(), FLOOR.length)]);
    }

    /** The same, for a fade in and out this long (ms, 0 for none) that go down to {@code floor}. */
    static float level(long position, long duration, float in, float out, float floor) {
        float level = 1f;
        if (in > 0 && position >= 0 && position < in) level = Math.min(level, position / in);
        if (out > 0 && duration > 0) {
            long left = duration - position;
            if (left < out) level = Math.min(level, Math.max(0f, left / out));
        }
        if (level >= 1f) return 1f;
        // Squared, so the change sounds even rather than sudden at the quiet end.
        return floor + (1f - floor) * level * level;
    }

    private static int clamp(int index, int length) {
        return Math.max(0, Math.min(length - 1, index));
    }

    /**
     * YouTube Music's media session, from its playback notification (see Playback). Kept until
     * the session ends rather than looked up every few seconds: its callbacks drive the fade.
     */
    private static MediaController session() {
        if (controller != null) return controller;
        long now = SystemClock.elapsedRealtime();
        if (now - sessionCheckedAt < (waitingForSession() ? SESSION_WAIT_RETRY_MS : SESSION_RETRY_MS)) return null;
        sessionCheckedAt = now;
        Context context = Settings.context();
        if (context == null) return null;
        MediaSession.Token token = Playback.notificationSession(context);
        if (token == null) return null;
        controller = new MediaController(context, token);
        controller.registerCallback(new MediaController.Callback() {
            @Override
            public void onSessionDestroyed() {
                controller = null;
            }

            @Override
            public void onPlaybackStateChanged(PlaybackState state) {
                kick();
            }
        }, handler);
        return controller;
    }
}

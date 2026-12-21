package app.southstar21.extension.youtubemusic.player;

import android.content.Context;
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
 * Where the song is comes from YouTube Music's own media session (the one its playback
 * notification carries).
 * The session's position is only sent now and then, so the one worked out between can run a
 * little ahead (after a seek, while the song buffers) until a pause puts it right. So a pause
 * keeps the level reached while playing, and playback going on glides from it to the level for
 * where the song is, rather than jumping. The ticker looks again as soon as playback goes on.
 */
@SuppressWarnings("unused")
public final class PlayerFade {
    public static final String[] FADE_IN_NAMES = {"Off", "1 s", "2 s", "3 s", "5 s"};
    public static final String[] FADE_OUT_NAMES = {"Off", "2 s", "3 s", "5 s", "8 s"};
    /** How low a fade goes: to half the volume, a quarter, or silence. */
    public static final String[] DEPTH_NAMES = {"Light", "Medium", "Full"};
    private static final float[] IN_SECONDS = {0f, 1f, 2f, 3f, 5f};
    private static final float[] OUT_SECONDS = {0f, 2f, 3f, 5f, 8f};
    private static final float[] FLOOR = {0.5f, 0.25f, 0f};

    private static final long TICK_MS = 40;
    private static final long IDLE_TICK_MS = 400;
    private static final long SESSION_RETRY_MS = 3000;

    /** The audio output's tracks, each with its shaper. Guarded by the class lock. */
    private static final Map<AudioTrack, Shaped> tracks = new WeakHashMap<>();

    /** A track's shaper, held here (one that's garbage collected is closed), and its level. */
    private static final class Shaped {
        VolumeShaper shaper;
        float level = 1f;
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
            if (!fading()) return;
            // The ticker's thread first: the media session's callbacks run on it.
            start();
            if (added) {
                float level = gain();
                synchronized (PlayerFade.class) {
                    Shaped shaped = tracks.get(audioTrack);
                    if (shaped != null && level < 1f && !shape(audioTrack, shaped, level, false)) {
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
                    boolean change = shaped.shaper == null ? level < 0.999f : Math.abs(level - shaped.level) > 0.001f;
                    if (change && !shape(entry.getKey(), shaped, level, true)) released.add(entry.getKey());
                }
                for (AudioTrack audioTrack : released) tracks.remove(audioTrack);
            }
            MediaController session = controller;
            PlaybackState state = session == null ? null : session.getPlaybackState();
            if (state == null || state.getState() != PlaybackState.STATE_PLAYING) next = IDLE_TICK_MS;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Fade", t);
            next = IDLE_TICK_MS;
        }
        handler.postDelayed(TICK, next);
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

    /** The volume's scale for where the song is now: 1 outside the fades. */
    private static float gain() {
        synchronized (GAIN_LOCK) {
            return gainLocked();
        }
    }

    private static float gainLocked() {
        MediaController session = session();
        if (session == null) return 1f;
        PlaybackState state = session.getPlaybackState();
        if (state == null) return 1f;
        int playback = state.getState();
        // Paused: the level it had, not one from a position that may lag behind.
        if (playback == PlaybackState.STATE_PAUSED && held >= 0f) {
            if (pausedAt < 0) pausedAt = Math.max(0, state.getPosition());
            return held;
        }
        float gain = gain(session, state);
        if (playback != PlaybackState.STATE_PLAYING) {
            // Buffering, skipping to another song...: not going on from the pause.
            pausedAt = -1;
            return gain;
        }
        long now = SystemClock.elapsedRealtime();
        if (pausedAt >= 0) {
            boolean seeked = Math.abs(state.getPosition() - pausedAt) > SEEK_MS;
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

    private static float gain(MediaController session, PlaybackState state) {
        long position = state.getPosition();
        if (state.getState() == PlaybackState.STATE_PLAYING && state.getLastPositionUpdateTime() > 0) {
            position += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime())
                    * state.getPlaybackSpeed());
        }
        MediaMetadata metadata = session.getMetadata();
        long duration = metadata == null ? 0 : metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);

        float level = 1f;
        float in = IN_SECONDS[clamp(Settings.fadeIn(), IN_SECONDS.length)] * 1000f;
        if (in > 0 && position >= 0 && position < in) level = Math.min(level, position / in);
        float out = OUT_SECONDS[clamp(Settings.fadeOut(), OUT_SECONDS.length)] * 1000f;
        if (out > 0 && duration > 0) {
            long left = duration - position;
            if (left < out) level = Math.min(level, Math.max(0f, left / out));
        }
        if (level >= 1f) return 1f;
        // Squared, so the change sounds even rather than sudden at the quiet end.
        float floor = FLOOR[clamp(Settings.fadeDepth(), FLOOR.length)];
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
        if (now - sessionCheckedAt < SESSION_RETRY_MS) return null;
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

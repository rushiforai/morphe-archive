package app.southstar21.extension.youtubemusic.player;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioTrack;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.lang.ref.WeakReference;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks' fades: the volume rises over a song's first seconds and falls over its last.
 * <p>
 * The audio output (Media3's audio sink) sets its track's volume in one method; the patch passes
 * that volume through {@link #volume}, which keeps the track and the volume it asked for. While a
 * fade is set, a ticker on a thread of its own scales the track's volume by where the song is,
 * read from YouTube Music's own media session (the one its playback notification carries).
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

    private static WeakReference<AudioTrack> track = new WeakReference<>(null);
    /** The volume the audio output asked for, and the one last set on the track. */
    private static volatile float base = 1f;
    private static volatile float applied = -1f;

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
    private static MediaController controller;
    private static long sessionCheckedAt;

    private PlayerFade() {
    }

    /** Called by the patch with the volume the audio output is about to give its track. */
    public static float volume(AudioTrack audioTrack, float volume) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || audioTrack == null) return volume;
            if (track.get() != audioTrack) track = new WeakReference<>(audioTrack);
            base = volume;
            if (!fading()) {
                applied = volume;
                return volume;
            }
            start();
            float scaled = volume * gain();
            applied = scaled;
            return scaled;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Fade", t);
            return volume;
        }
    }

    /** The fade settings changed: the ticker starts, or puts the volume back. */
    public static void refresh() {
        if (track.get() != null) start();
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
            AudioTrack audioTrack = track.get();
            if (audioTrack == null || !fading()) {
                // Off, or no track: the volume asked for, and the ticker stops.
                if (audioTrack != null && applied != base) {
                    audioTrack.setVolume(base);
                    applied = base;
                }
                synchronized (PlayerFade.class) {
                    ticking = false;
                }
                return;
            }
            float volume = base * gain();
            if (Math.abs(volume - applied) > 0.001f) {
                audioTrack.setVolume(volume);
                applied = volume;
            }
            PlaybackState state = controller == null ? null : controller.getPlaybackState();
            if (state == null || state.getState() != PlaybackState.STATE_PLAYING) next = IDLE_TICK_MS;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Fade", t);
            next = IDLE_TICK_MS;
        }
        handler.postDelayed(TICK, next);
    }

    /** The volume's scale for where the song is now: 1 outside the fades. */
    private static float gain() {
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

    /** YouTube Music's media session, from its playback notification. */
    private static MediaController session() {
        if (controller != null) return controller;
        long now = SystemClock.elapsedRealtime();
        if (now - sessionCheckedAt < SESSION_RETRY_MS) return null;
        sessionCheckedAt = now;
        Context context = Settings.context();
        if (context == null) return null;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return null;
        for (StatusBarNotification posted : manager.getActiveNotifications()) {
            Object token = posted.getNotification().extras.getParcelable(Notification.EXTRA_MEDIA_SESSION);
            if (token instanceof MediaSession.Token) {
                controller = new MediaController(context, (MediaSession.Token) token);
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
        return null;
    }
}

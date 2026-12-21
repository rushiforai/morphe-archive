package app.southstar21.extension.youtubemusic.player;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;

/**
 * YouTube Music's playback, through its media session: where the song is, how long it is, and
 * seeking. The session is the one the activity has, or the one its playback notification names
 * (an app may read its own notifications).
 */
public final class Playback {
    private static MediaController controller;
    private static long nextLookup;

    private Playback() {
    }

    /** The media controller, looked up again every few seconds (a new session can replace the old one). */
    public static MediaController controller(Activity activity) {
        long now = SystemClock.uptimeMillis();
        if (now < nextLookup && controller != null) return controller;
        nextLookup = now + 5000;
        try {
            MediaController c = activity.getMediaController();
            if (c == null) {
                // The application, not the activity: this is kept after the activity is gone.
                MediaSession.Token token = notificationSession(activity);
                if (token != null) c = new MediaController(activity.getApplicationContext(), token);
            }
            controller = c;
        } catch (Throwable t) {
            Log.w(YouTubeMusicHooks.TAG, "No media session", t);
        }
        return controller;
    }

    /** The media session YouTube Music's playback notification names, or null. */
    static MediaSession.Token notificationSession(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return null;
        for (StatusBarNotification posted : manager.getActiveNotifications()) {
            Object token = posted.getNotification().extras.getParcelable(Notification.EXTRA_MEDIA_SESSION);
            if (token instanceof MediaSession.Token) return (MediaSession.Token) token;
        }
        return null;
    }

    /** Where playback is in the song (ms), or -1 if unknown. */
    public static long position(MediaController c) {
        PlaybackState state = c == null ? null : c.getPlaybackState();
        if (state == null) return -1;
        long position = state.getPosition();
        if (state.getState() == PlaybackState.STATE_PLAYING && state.getLastPositionUpdateTime() > 0) {
            position += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime())
                    * state.getPlaybackSpeed());
        }
        return Math.max(0, position);
    }

    /** The song's length (ms), or -1 if unknown. */
    public static long duration(MediaController c) {
        MediaMetadata metadata = c == null ? null : c.getMetadata();
        if (metadata == null) return -1;
        long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
        return duration > 0 ? duration : -1;
    }

    /** Skips by {@code deltaMs} (back if negative), kept inside the song. False without a session. */
    public static boolean seekBy(Activity activity, long deltaMs) {
        MediaController c = controller(activity);
        long position = position(c);
        if (position < 0) return false;
        long target = Math.max(0, position + deltaMs);
        long duration = duration(c);
        // Not past the end: that would end the song instead of skipping into it.
        if (duration > 0) target = Math.min(target, Math.max(0, duration - 1000));
        c.getTransportControls().seekTo(target);
        return true;
    }

    /** "1:05", "12:40" or "1:02:03". */
    public static String format(long ms) {
        long seconds = Math.max(0, ms) / 1000;
        long h = seconds / 3600, m = seconds / 60 % 60, s = seconds % 60;
        return h > 0 ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", h, m, s)
                : String.format(java.util.Locale.ROOT, "%d:%02d", m, s);
    }
}

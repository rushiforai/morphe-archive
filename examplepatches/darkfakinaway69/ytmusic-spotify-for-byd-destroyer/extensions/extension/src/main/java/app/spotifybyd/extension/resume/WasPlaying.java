package app.spotifybyd.extension.resume;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * "Resume playback after restart": remembers whether a song was playing when the car went off, so that
 * {@link ResumeService} never starts music the driver had paused.
 * <p>
 * "Playing" is saved at once. A pause is saved only when it lasts, and not once the head unit is shutting down: a
 * player that stops because the car goes off was not paused by anyone. A pause before the first song counts for
 * nothing either, since every player starts out paused.
 */
public final class WasPlaying {
    static final String TAG = "BydResume";
    private static final String FILE = "byd_resume", KEY = "playing";
    private static final long PAUSE_COUNTS_MS = 3_000;

    /** Spotify's media sessions, and whether each one plays. */
    private static final Map<MediaSession, Boolean> sessions = new WeakHashMap<>();
    private static final Runnable paused = () -> save(false);
    private static boolean playing, shuttingDown;
    private static Context app;
    private static Handler work;

    private WasPlaying() {
    }

    /** Injection point: replaces Spotify's MediaSession.setPlaybackState calls. */
    public static void setPlaybackState(MediaSession session, PlaybackState state) {
        session.setPlaybackState(state);
        try {
            note(session, state == null ? PlaybackState.STATE_NONE : state.getState());
        } catch (Throwable t) {
            Log.w(TAG, "Playback state", t);
        }
    }

    private static synchronized void note(MediaSession session, int state) {
        switch (state) {
            case PlaybackState.STATE_PLAYING:
                sessions.put(session, true);
                break;
            case PlaybackState.STATE_NONE:
            case PlaybackState.STATE_STOPPED:
            case PlaybackState.STATE_PAUSED:
                sessions.put(session, false);
                break;
            default:    // loading, skipping, or an error such as no internet: nobody paused
                return;
        }
        boolean now = sessions.containsValue(true);
        if (now == playing || !ready()) return;
        playing = now;
        work.removeCallbacks(paused);
        if (now) {
            shuttingDown = false;
            work.post(() -> save(true));
        } else if (!shuttingDown) {
            work.postDelayed(paused, PAUSE_COUNTS_MS);
        }
    }

    private static boolean ready() {
        if (app != null) return true;
        Context context = currentApplication();
        if (context == null) return false;
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        work = new Handler(thread.getLooper());
        context.registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent i) {
                shutdown();
            }
        }, new IntentFilter(Intent.ACTION_SHUTDOWN));
        app = context;
        return true;
    }

    /** The car goes off: what was saved stays, whatever the player does now. */
    private static synchronized void shutdown() {
        shuttingDown = true;
        work.removeCallbacks(paused);
        Log.i(TAG, "The head unit goes off; was playing: " + saved(app));
    }

    private static void save(boolean value) {
        // Written before this returns: the head unit may end the app any moment.
        app.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(KEY, value).commit();
    }

    /** Whether a song was playing last. */
    static boolean saved(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY, false);
    }

    private static Context currentApplication() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}

package app.southstar21.extension.youtubemusic.player;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;

/** The song that's on, by its video id, from YouTube Music's playback service. */
@SuppressWarnings("unused")
public final class PlayingSong {
    /** The services made so far, the newest last. YouTube Music 9.51.51 makes two, and plays with either. */
    private static final List<WeakReference<Object>> services = new ArrayList<>();

    private PlayingSong() {
    }

    /** Called by the patch as YouTube Music's playback service is made. */
    public static void created(Object playbackService) {
        synchronized (services) {
            services.add(new WeakReference<>(playbackService));
        }
    }

    /** The service that has a song on, else the newest one; null before there is one. */
    static Object service() {
        Object newest = null;
        synchronized (services) {
            for (int i = services.size() - 1; i >= 0; i--) {
                Object service = services.get(i).get();
                if (service == null) {
                    services.remove(i);
                    continue;
                }
                if (newest == null) newest = service;
                if (id(service) != null) return service;
            }
        }
        return newest;
    }

    /** Replaced by the patch: the id of the song that's on in this service, or null. */
    public static String id(Object service) {
        return null;
    }

    /** The id of the song that's on, or null; also for one YouTube Music opened with, until it plays. */
    public static String id() {
        try {
            Object playback = service();
            return playback == null ? null : id(playback);
        } catch (Throwable t) {
            Log.w(YouTubeMusicHooks.TAG, "No song id", t);
            return null;
        }
    }
}

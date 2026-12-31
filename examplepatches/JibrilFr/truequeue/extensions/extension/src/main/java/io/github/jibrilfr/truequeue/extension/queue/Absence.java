package io.github.jibrilfr.truequeue.extension.queue;

import android.content.Context;
import android.media.session.PlaybackState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.jibrilfr.truequeue.extension.app.AppContext;
import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.app.Preferences;
import io.github.jibrilfr.truequeue.extension.settings.Feature;
import io.github.jibrilfr.truequeue.extension.settings.QueueLifetime;

/**
 * Tells if the user comes back after a long time without music, even if the app was closed.
 *
 * <p>Going on with the same music keeps their queue, however long they were away. Choosing other music starts anew, except
 * for the songs they added since they are back.
 */
@SuppressWarnings("unused")
public final class Absence {

    private static final String KEY = "last_heard";

    private static final Listening LISTENING = new Listening();
    private static boolean isLoaded;

    /** The queue of the app and its playing song when it was last put in order. */
    private static Set<Long> lastIds = Set.of();
    private static String lastSong = "";

    /** The entries added since the user is back, and when the absence they come back from started. */
    private static final Set<Long> SINCE_RETURN = new HashSet<>();
    private static long returnedFrom;

    private Absence() {
    }

    /** Hook: the app tells Android what the player does. */
    public static void playbackState(PlaybackState state) {
        try {
            Context context = AppContext.get();
            if (context == null || !Feature.PERSONAL_QUEUE.isOn()) return;
            synchronized (LISTENING) {
                load(context);
                final boolean isPlaying = state.getState() == PlaybackState.STATE_PLAYING;
                if (LISTENING.update(isPlaying, System.currentTimeMillis())) {
                    Preferences.of(context).edit().putLong(KEY, LISTENING.lastHeard()).apply();
                }
            }
        } catch (Exception ex) {
            Log.error("playbackState failed", ex);
        }
    }

    /** @return If the user did not listen to music for the time chosen in the settings, and did not start long ago. */
    static boolean isLong() {
        Context context = AppContext.get();
        if (context == null) return false;
        synchronized (LISTENING) {
            load(context);
            return LISTENING.isAway(System.currentTimeMillis(), QueueLifetime.milliseconds(context));
        }
    }

    /** The app now has these entries, and plays this song. */
    static void follow(List<Long> ids, String song) {
        lastIds = new HashSet<>(ids);
        lastSong = song;
    }

    /** @return If this entry is neither in the queue the app had, nor the song it stopped at. */
    static boolean isOtherMusic(long id, String song) {
        return !lastIds.contains(id) && !lastSong.equals(song);
    }

    /** The user added these entries to their queue. */
    static void added(List<Long> ids) {
        final long absence = LISTENING.absenceStart(System.currentTimeMillis());
        if (returnedFrom != absence) SINCE_RETURN.clear();
        returnedFrom = absence;
        if (isLong()) SINCE_RETURN.addAll(ids);
    }

    /** @return The entries that the user already had before the absence. */
    static List<Long> old(List<Long> ids) {
        List<Long> old = new ArrayList<>(ids);
        if (returnedFrom == LISTENING.absenceStart(System.currentTimeMillis())) old.removeAll(SINCE_RETURN);
        return old;
    }

    private static void load(Context context) {
        if (isLoaded) return;
        isLoaded = true;
        LISTENING.restore(Preferences.of(context).getLong(KEY, 0));
    }
}

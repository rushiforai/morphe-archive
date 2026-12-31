package io.github.jibrilfr.truequeue.extension.queue;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.util.List;

import io.github.jibrilfr.truequeue.extension.app.Preferences;

/**
 * Remembers which songs of the queue are the user's while the app is closed.
 *
 * <p>The app saves its own queue, but the ids of the entries change when it opens again. The songs of the user are right
 * after the playing one, so they are found again by comparing the songs at that place.
 */
final class SavedQueue {

    private static final String KEY = "personal_queue";
    /** Not used in the id of a song. */
    private static final String SEPARATOR = ",";

    /** Null until the songs are read or saved. */
    @Nullable
    private static List<String> lastSaved;

    private SavedQueue() {
    }

    static boolean exists(@Nullable Context context) {
        return context != null && Preferences.of(context).contains(KEY);
    }

    static List<String> load(@Nullable Context context) {
        if (context == null) return List.of();
        String saved = Preferences.of(context).getString(KEY, "");
        lastSaved = saved.isEmpty() ? List.of() : List.of(saved.split(SEPARATOR));
        return lastSaved;
    }

    /** @return If the songs were not the ones already saved. */
    static boolean save(@Nullable Context context, List<String> songs) {
        if (context == null || songs.equals(lastSaved)) return false;
        lastSaved = List.copyOf(songs);
        SharedPreferences.Editor editor = Preferences.of(context).edit();
        if (songs.isEmpty()) {
            editor.remove(KEY);
        } else {
            editor.putString(KEY, String.join(SEPARATOR, songs));
        }
        editor.apply();
        return true;
    }

    /**
     * What is left of the saved songs in the queue of the app.
     *
     * @param count   How many songs after the playing one are the user's.
     * @param missing The songs that have to be added again.
     */
    record Found(int count, List<String> missing) {
    }

    /**
     * The app can open with the queue it had, with one that lacks the last changes, or with another playlist if the user
     * was quick to start one.
     *
     * @param saved   The songs of the user when the app closed.
     * @param playing The playing song now.
     * @param next    The songs after it.
     */
    static Found find(List<String> saved, String playing, List<String> next) {
        int first = 0;
        int count = 0;
        // The first songs may have played since they were saved.
        for (int skipped = 0; skipped < saved.size(); skipped++) {
            final int same = sameStart(saved.subList(skipped, saved.size()), next);
            if (same > count) {
                first = skipped;
                count = same;
            }
        }
        if (count == 0) first = saved.indexOf(playing) + 1;
        return new Found(count, saved.subList(first + count, saved.size()));
    }

    /** @return How many songs are the same at the start of both lists. */
    static int sameStart(List<String> songs, List<String> others) {
        int same = 0;
        while (same < songs.size() && same < others.size() && songs.get(same).equals(others.get(same))) same++;
        return same;
    }
}

package io.github.jibrilfr.truequeue.extension.queue;

import android.os.SystemClock;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.lang.ref.Reference;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.commands.QueueCommands;

/** Reads and changes the queue of the app. */
final class AppQueue {

    /** Between the ids of the song and of the video of an entry. */
    private static final String VERSIONS = "/";

    /** Far more than the user can do, in case the app keeps undoing the changes. */
    private final RunLimiter changes = new RunLimiter(20, 2000);
    private final QueueAccess access;

    AppQueue(QueueAccess access) {
        this.access = access;
    }

    /** If the music plays on this device, and not on a speaker or a television. */
    boolean isLocal() {
        return access.truequeue_isLocal();
    }

    Object[] items() {
        return access.truequeue_items(QueueAccess.QUEUE);
    }

    /** The index of the playing entry, or -1. */
    int current() {
        return access.truequeue_current();
    }

    long id(Object item) {
        return access.truequeue_id(item);
    }

    List<Long> ids(Object[] items) {
        List<Long> ids = new ArrayList<>(items.length);
        for (Object item : items) ids.add(id(item));
        return ids;
    }

    /** @return The ids of the list on the screen, which changes during a drag, or null if it is not ready. */
    @Nullable
    List<Long> ids(ShownList shown) {
        List<Long> ids = new ArrayList<>();
        for (int index = 0; index < shown.truequeue_size(); index++) {
            Object item = ((Reference<?>) shown.truequeue_get(index)).get();
            if (item == null) return null;
            ids.add(id(item));
        }
        return ids;
    }

    /** Identifies the song of an entry, whether the player plays its song or its video. */
    String song(Object item) {
        return TextUtils.join(VERSIONS, access.truequeue_videoIds(item));
    }

    /** If an entry is a file of this device. The app never mixes them with the songs of YouTube Music. */
    boolean isDeviceFile(Object item) {
        return access.truequeue_isDeviceFile(item);
    }

    /** @return The first song that autoplay suggests, or null. */
    @Nullable
    Long firstSuggestion() {
        Object[] suggestions = access.truequeue_items(QueueAccess.SUGGESTIONS);
        return suggestions.length == 0 ? null : id(suggestions[0]);
    }

    void removeSuggestions(Set<String> songs) {
        Object[] suggestions = access.truequeue_items(QueueAccess.SUGGESTIONS);
        for (int index = suggestions.length - 1; index >= 0; index--) {
            if (songs.contains(song(suggestions[index]))) access.truequeue_remove(QueueAccess.SUGGESTIONS, index);
        }
    }

    /** Asks the server for a song again. It arrives later, at the end of the queue of the user. */
    void add(String song) {
        String videoId = song.split(VERSIONS)[0];
        access.truequeue_enqueue(QueueCommands.addToQueue(new QueueCommands.Song(videoId, false)));
    }

    /** @return If the entries were inserted. */
    boolean insert(int index, List<Object> items) {
        if (!changes.allows(SystemClock.uptimeMillis())) return false;
        for (Object item : items) {
            // The new playlist can play songs while the previous one played videos.
            if (item instanceof VersionedItem versioned) versioned.truequeue_followPlayer();
        }
        Log.debug("Putting back " + items.size());
        access.truequeue_insert(index, items);
        return true;
    }

    /** Removes the entries with these ids, and the extra copies of the others. */
    void clean(Set<Long> unwanted) {
        for (int index : QueueOrder.unwanted(ids(items()), current(), unwanted)) {
            access.truequeue_remove(QueueAccess.QUEUE, index);
        }
    }

    /** Moves the entries of the user right after the playing one. */
    void arrange(List<Long> mine) {
        List<Long> ids = ids(items());
        List<Long> arranged = QueueOrder.arrange(ids, current(), mine);
        if (arranged.equals(ids) || !changes.allows(SystemClock.uptimeMillis())) return;
        for (QueueOrder.Move move : QueueOrder.moves(ids, arranged)) {
            Log.debug("Moving " + move.from() + " to " + move.to());
            access.truequeue_move(move.from(), move.to());
        }
    }
}

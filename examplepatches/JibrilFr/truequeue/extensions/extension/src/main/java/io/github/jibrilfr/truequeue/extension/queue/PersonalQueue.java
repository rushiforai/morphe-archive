package io.github.jibrilfr.truequeue.extension.queue;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The songs the user chose to play next, in order.
 *
 * <p>The app keeps a single list that mixes these songs with the rest of the playlist. This class only remembers which
 * entries of that list are the user's. An entry is known by its id in the list and not by its song, since the same
 * song can be added twice.
 *
 * <p>The user's songs always sit together, right after the playing song. {@link QueueOrder} puts them back there
 * whenever the app changes its list.
 *
 * <p>Not thread safe. It does not depend on Android or on the app.
 */
public final class PersonalQueue {

    /** What a drag did to the dragged entry. */
    public enum Drag {
        /** It joined the user's queue. */
        JOINED,
        /** It left the user's queue. */
        LEFT,
        /** It stayed in the part it was in. */
        STAYED
    }

    private final List<Long> ids = new ArrayList<>();
    /** The request that brought each entry added at the end. */
    private final Map<Long, Long> requests = new HashMap<>();
    /** The playing entry, if it left the user's queue because it started. */
    @Nullable
    private Long started;

    public PersonalQueue() {
    }

    /** Copies a queue, to see what a change would do. */
    public PersonalQueue(PersonalQueue other) {
        ids.addAll(other.ids);
        started = other.started;
    }

    /** The entries of the user, in the order they play. */
    public List<Long> ids() {
        return new ArrayList<>(ids);
    }

    public boolean isEmpty() {
        return ids.isEmpty();
    }

    public int size() {
        return ids.size();
    }

    public boolean contains(long id) {
        return ids.contains(id);
    }

    /** Adds entries after the last one of the user, as "Add to queue" does. */
    public void addLast(Collection<Long> added) {
        insert(ids.size(), added);
    }

    /**
     * Same as above, when the server can answer to several requests in another order than the one of the user.
     *
     * @param request A number that grows with each request. The entries go before the ones of later requests.
     */
    public void addLast(Collection<Long> added, long request) {
        int index = ids.size();
        while (index > 0 && requests.getOrDefault(ids.get(index - 1), Long.MIN_VALUE) > request) index--;
        insert(index, added);
        for (Long id : added) requests.put(id, request);
        requests.keySet().retainAll(new HashSet<>(ids));
    }

    /** Adds entries before the first one of the user, as "Play next" does. */
    public void addFirst(Collection<Long> added) {
        insert(0, added);
    }

    private void insert(int index, Collection<Long> added) {
        Set<Long> known = new HashSet<>(ids);
        List<Long> fresh = new ArrayList<>();
        for (Long id : added) {
            if (known.add(id)) fresh.add(id);
        }
        ids.addAll(index, fresh);
    }

    public void clear() {
        ids.clear();
        started = null;
    }

    /** Forgets an entry the user removed. */
    public boolean remove(long id) {
        return ids.remove((Long) id);
    }

    /**
     * Follows the playing entry.
     *
     * <p>When an entry of the user starts, the ones before it were skipped, so they leave with it. When the user jumps to
     * a song of the playlist, nothing leaves: the user's songs still come next.
     *
     * @param id   The playing entry.
     * @param next The entry after it in the list of the app, or null.
     */
    public void playing(long id, @Nullable Long next) {
        if (started != null && started != id) {
            // The user went back to the previous song, so the one that had started is the next one again.
            if (started.equals(next)) addFirst(List.of(started));
            started = null;
        }

        int index = ids.indexOf(id);
        if (index < 0) return;
        ids.subList(0, index + 1).clear();
        started = id;
    }

    /**
     * Follows a list that is not put in order, because another device plays it. The entries that already played there, or
     * that are gone, leave.
     *
     * @param list    The entries of the app.
     * @param current The index of the playing entry.
     */
    public void follow(List<Long> list, int current) {
        List<Long> next = new ArrayList<>(list.subList(current + 1, list.size()));
        playing(list.get(current), next.isEmpty() ? null : next.get(0));
        next.retainAll(new HashSet<>(ids));
        ids.clear();
        ids.addAll(next);
    }

    /**
     * Follows an entry the user dragged inside the list of the app.
     *
     * <p>The title of the rest of the playlist is above the first entry that was not dragged. So an entry dropped right
     * after the last one of the user is above that title: it is in the user's queue. If the queue is empty there is no
     * title, and the entry only changes place in the playlist.
     *
     * @param list    The entries of the app after the drag.
     * @param current The index of the playing entry after the drag, or -1.
     * @param dragged The entry the user dragged.
     */
    public Drag drag(List<Long> list, int current, long dragged) {
        int position = list.indexOf(dragged);
        if (position < 0) return Drag.STAYED;

        final boolean wasMine = ids.remove((Long) dragged);
        // How many entries of the user play before the dragged one, if it is still in their part.
        final int offset = position - current - 1;
        final boolean isMine = offset >= 0 && offset <= ids.size() && (wasMine || !ids.isEmpty());

        if (isMine) ids.add(offset, dragged);
        if (isMine == wasMine) return Drag.STAYED;
        return isMine ? Drag.JOINED : Drag.LEFT;
    }
}

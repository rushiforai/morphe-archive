package io.github.jibrilfr.truequeue.extension.queue;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.jibrilfr.truequeue.extension.app.AppContext;
import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.app.Messages;
import io.github.jibrilfr.truequeue.extension.queue.PersonalQueue.Drag;
import io.github.jibrilfr.truequeue.extension.settings.Feature;

/**
 * Keeps the songs of the user right after the playing song, whatever the app does to its queue.
 *
 * <p>The patch calls the methods marked as hooks. They only note what the user did. The queue of the app is put in order
 * a moment later, once the app is done with its own change.
 *
 * <p>If anything fails, the error is logged and the queue of the app stays as the app made it.
 */
@SuppressWarnings("unused")
public final class QueueKeeper {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable ARRANGE = QueueKeeper::arrange;

    private static final PersonalQueue MINE = new PersonalQueue();
    /** The entries of the user, to put them back when the app replaces its queue. */
    private static final Map<Long, Object> ITEMS = new HashMap<>();
    /** The entries of the user that the app refuses in the present queue, until another one starts. */
    private static final Map<Long, Object> WAITING = new LinkedHashMap<>();
    /** The entries after the ones of the user. */
    private static List<Long> rest = List.of();

    /** The songs the app asked its server for, with the number of the request. */
    private static final Map<Object, Long> REQUESTS = new WeakHashMap<>();
    private static long lastRequest;
    private static final DragPath DRAG = new DragPath();

    @Nullable
    private static AppQueue queue;
    /** The entries of the queue before the app adds some, or null when it is not adding any. */
    @Nullable
    private static Set<Long> idsBeforeAdding;
    /** The entries of the user before they cleared the queue, to be able to undo it. */
    private static final Map<Long, Object> CLEARED = new LinkedHashMap<>();
    private static final Runnable FORGET_CLEARED = QueueKeeper::forgetCleared;
    private static final long UNDO_MILLISECONDS = 6000;
    /** The user has to open the queue first to see the button. */
    private static final long UNDO_OLD_MILLISECONDS = 30_000;
    /** Every entry the user cleared, since the app can bring them back later. */
    private static final Set<Long> UNWANTED = new HashSet<>();

    /** If the songs saved before the app closed were already looked for. */
    private static boolean restored;
    /** Each song to add again is a request to the server. */
    private static final int MAXIMUM_ADDED_AGAIN = 50;

    private QueueKeeper() {
    }

    /** Hook: the app created its queue. */
    public static void created(QueueAccess access) {
        try {
            queue = new AppQueue(access);
            access.truequeue_listen(new QueueListener(), new PlayingListener());
            changed();
        } catch (Exception ex) {
            Log.error("created failed", ex);
        }
    }

    /** Hook: the queue or the playing song changed. Called on any thread, and often. */
    public static void changed() {
        if (!Feature.PERSONAL_QUEUE.isOn()) return;
        MAIN.removeCallbacks(ARRANGE);
        MAIN.post(ARRANGE);
    }

    /**
     * Hook: the app asks its server for songs the user adds.
     *
     * @param request What receives the answer.
     */
    public static void asked(Object request) {
        REQUESTS.put(request, ++lastRequest);
    }

    /** Hook: if the request that adds songs must not tell the server which queue they are for. */
    public static boolean isHiddenFromServer() {
        try {
            // Songs added to an empty queue are the whole queue.
            return isActive() && queue.current() >= 0;
        } catch (Exception ex) {
            Log.error("isHiddenFromServer failed", ex);
            return false;
        }
    }

    /**
     * Hook: the server answered to this request. Its answer can describe a new queue, which is not the one that plays.
     *
     * @param hasContext Not 0 if there is a description.
     * @return 0 to ignore it.
     */
    public static int keepQueueContext(int hasContext) {
        return isHiddenFromServer() ? 0 : hasContext;
    }

    /** Hook: the app is about to add songs the user asked for. */
    public static void beforeAdding() {
        try {
            idsBeforeAdding = isActive() ? new HashSet<>(queue.ids(queue.items())) : null;
        } catch (Exception ex) {
            Log.error("beforeAdding failed", ex);
        }
    }

    /**
     * Hook: the app added the songs the user asked for.
     *
     * @param request  What received the answer of the server.
     * @param position Where the user wanted them, a constant of an enum of the app.
     */
    public static void afterAdding(Object request, Enum<?> position) {
        try {
            Set<Long> before = idsBeforeAdding;
            idsBeforeAdding = null;
            if (before == null || !isActive()) return;

            List<Long> added = new ArrayList<>();
            Set<String> songs = new HashSet<>();
            for (Object item : queue.items()) {
                long id = queue.id(item);
                if (before.contains(id)) continue;
                added.add(id);
                songs.add(queue.song(item));
            }
            Long number = REQUESTS.remove(request);
            add(added, position, number == null ? ++lastRequest : number);
            // The app leaves a suggestion in its place when the user adds it to the queue, so it would play twice.
            queue.removeSuggestions(songs);
        } catch (Exception ex) {
            Log.error("afterAdding failed", ex);
        }
    }

    /**
     * Hook: the user added a song that the app already had, either in the queue or in the suggestions of autoplay, so the
     * app moved it instead of adding it.
     *
     * @param position Where the user wanted it, a constant of an enum of the app.
     */
    public static void afterMovingInstead(boolean moved, Enum<?> position) {
        try {
            if (!moved || !isActive()) return;
            Object[] items = queue.items();
            final int index = isPlayNext(position) ? queue.current() + 1 : items.length - 1;
            if (index < 0 || index >= items.length) return;

            long id = queue.id(items[index]);
            MINE.remove(id);
            add(List.of(id), position, ++lastRequest);
        } catch (Exception ex) {
            Log.error("afterMovingInstead failed", ex);
        }
    }

    private static void add(List<Long> added, Enum<?> position, long request) {
        if (isPlayNext(position)) {
            MINE.addFirst(added);
        } else {
            MINE.addLast(added, request);
        }
        Absence.added(added);
        Log.debug("Added " + added.size() + ", now " + MINE.size());
        changed();
    }

    private static boolean isPlayNext(Enum<?> position) {
        return position.name().equals("INSERT_AFTER_CURRENT_VIDEO");
    }

    /** Hook: the user removed a song from the queue. */
    public static void removed(Object item) {
        try {
            if (queue != null && MINE.remove(queue.id(item))) changed();
        } catch (Exception ex) {
            Log.error("removed failed", ex);
        }
    }

    /**
     * Hook: the user dragged a song.
     *
     * @param list The list it was dragged in.
     * @param to   The index it was dropped at.
     */
    public static void dragged(int list, int to) {
        try {
            final boolean isBack = DRAG.isBack(to);
            DRAG.end();
            if (list != QueueAccess.QUEUE || !isActive()) return;
            changed();
            if (isBack) return;
            Object[] items = queue.items();
            if (to < 0 || to >= items.length) return;

            long id = queue.id(items[to]);
            Drag result = MINE.drag(queue.ids(items), queue.current(), id);
            if (result == Drag.JOINED) {
                Absence.added(List.of(id));
                Messages.show("added");
            }
            Log.debug("Dragged to " + to + ": " + result + ", now " + MINE.size());
        } catch (Exception ex) {
            Log.error("dragged failed", ex);
        }
    }

    /** Hook: the user moves an entry over another one, and did not drop it yet. */
    public static void dragging(int list, ShownList shown, int from, int to) {
        try {
            DRAG.move(from, to);
            if (list != QueueAccess.QUEUE || !isActive()) return;
            List<Long> ids = queue.ids(shown);
            if (ids == null) return;
            Object[] items = queue.items();
            int playing = queue.current();
            if (playing < 0 || playing >= items.length || to >= ids.size()) return;

            int current = ids.indexOf(queue.id(items[playing]));
            PersonalQueue preview = new PersonalQueue(MINE);
            if (!DRAG.isBack(to)) preview.drag(ids, current, ids.get(to));
            showSections(ids, current, preview);
        } catch (Exception ex) {
            Log.error("dragging failed", ex);
        }
    }

    /** Removes the songs of the user from the queue. */
    static void clear() {
        if (!isActive()) return;
        clear(MINE.ids(), UNDO_MILLISECONDS);
        // The button to undo is above the next song, so there is none without it.
        if (queue.current() + 1 >= queue.items().length && queue.firstSuggestion() == null) Messages.show("cleared");
        changed();
    }

    private static void clear(List<Long> ids, long undoMilliseconds) {
        Log.debug("Clearing " + ids.size() + " of " + MINE.size());
        CLEARED.clear();
        WAITING.clear();
        for (long id : ids) {
            Object item = ITEMS.remove(id);
            if (item != null) CLEARED.put(id, item);
            MINE.remove(id);
            UNWANTED.add(id);
        }
        queue.clean(UNWANTED);
        MAIN.removeCallbacks(FORGET_CLEARED);
        MAIN.postDelayed(FORGET_CLEARED, undoMilliseconds);
    }

    /** The user chose other music after a long time without any, so the songs they had added are not wanted anymore. */
    private static void clearOld() {
        List<Long> old = Absence.old(MINE.ids());
        if (old.isEmpty() && WAITING.isEmpty()) return;
        clear(old, UNDO_OLD_MILLISECONDS);
        Messages.show("cleared_old");
    }

    static void undoClear() {
        UNWANTED.removeAll(CLEARED.keySet());
        putBack(CLEARED);
        forgetCleared();
    }

    private static void forgetCleared() {
        MAIN.removeCallbacks(FORGET_CLEARED);
        CLEARED.clear();
        changed();
    }

    /** Puts entries that left the queue of the app back in the one of the user. */
    private static void putBack(Map<Long, Object> items) {
        ITEMS.putAll(items);
        MINE.addFirst(items.keySet());
        rest = List.of();
    }

    /** @return The id of an entry, or null if the queue does not exist yet. */
    @Nullable
    static Long idOf(Object item) {
        return queue == null || item == null || !Feature.PERSONAL_QUEUE.isOn() ? null : queue.id(item);
    }

    private static void showSections(List<Long> ids, int current, PersonalQueue mine) {
        final boolean canUndo = mine.isEmpty() && !CLEARED.isEmpty();
        List<Long> next = ids.subList(current + 1, ids.size());
        QueueSections.show(QueueSections.Sections.of(next, mine.size(), canUndo, queue.firstSuggestion()));
    }

    private static boolean isActive() {
        return Feature.PERSONAL_QUEUE.isOn() && queue != null && queue.isLocal();
    }

    private static void arrange() {
        try {
            if (queue == null || !Feature.PERSONAL_QUEUE.isOn()) return;
            final boolean isLocal = queue.isLocal();
            if (isLocal) queue.clean(UNWANTED);

            Object[] items = queue.items();
            int current = queue.current();
            // The queue is empty for a moment while another playlist loads.
            if (current < 0 || current >= items.length) return;
            if (!isLocal) {
                followOtherDevice(items, current);
                return;
            }

            if (!restored) {
                restored = true;
                restore(items, current);
            } else if (Absence.isLong() && Absence.isOtherMusic(queue.id(items[current]), queue.song(items[current]))) {
                clearOld();
                items = queue.items();
                current = queue.current();
            } else {
                recognize(items, current);
            }
            MINE.playing(
                    queue.id(items[current]),
                    current + 1 < items.length ? queue.id(items[current + 1]) : null);
            rememberItems(items);
            setAside(items[current]);
            if (!putBackMissing(queue.ids(items), current)) return;
            queue.arrange(MINE.ids());

            List<Long> arranged = queue.ids(queue.items());
            int playing = queue.current();
            rest = QueueOrder.rest(arranged, playing, MINE.ids());
            Absence.follow(arranged, queue.song(queue.items()[playing]));
            showSections(arranged, playing, MINE);
            QueueSaving.save(songs());
        } catch (Exception ex) {
            Log.error("arrange failed", ex);
        }
    }

    /** The other device has its own order. The songs it played must not come back once this device plays again. */
    private static void followOtherDevice(Object[] items, int current) {
        QueueSections.show(QueueSections.Sections.NONE);
        if (!restored) return;
        MINE.follow(queue.ids(items), current);
        rememberItems(items);
        SavedQueue.save(AppContext.get(), songs());
    }

    private static void rememberItems(Object[] items) {
        Set<Long> mine = new HashSet<>(MINE.ids());
        for (Object item : items) {
            long id = queue.id(item);
            if (mine.contains(id)) ITEMS.put(id, item);
        }
        ITEMS.keySet().retainAll(mine);
    }

    /** The app does not allow files of this device and songs of YouTube Music in the same queue. */
    private static void setAside(Object playing) {
        final boolean isDeviceFile = queue.isDeviceFile(playing);
        Map<Long, Object> allowed = new LinkedHashMap<>();
        WAITING.forEach((id, item) -> {
            if (queue.isDeviceFile(item) == isDeviceFile) allowed.put(id, item);
        });
        WAITING.keySet().removeAll(allowed.keySet());
        ITEMS.forEach((id, item) -> {
            if (queue.isDeviceFile(item) != isDeviceFile && MINE.remove(id)) WAITING.put(id, item);
        });
        ITEMS.keySet().removeAll(WAITING.keySet());
        if (!allowed.isEmpty()) putBack(allowed);
    }

    /**
     * The app replaces its whole queue when the user starts another playlist.
     *
     * @return If the queue now has the songs of the user.
     */
    private static boolean putBackMissing(List<Long> ids, int current) {
        Set<Long> known = new HashSet<>(ids);
        List<Object> missing = new ArrayList<>();
        final boolean wasReplaced = QueueOrder.wasReplaced(rest, ids);
        for (long id : MINE.ids()) {
            if (known.contains(id)) continue;
            Object item = ITEMS.get(id);
            if (item == null || !wasReplaced) {
                MINE.remove(id);
            } else {
                missing.add(item);
            }
        }
        return missing.isEmpty() || queue.insert(current + 1, missing);
    }

    /** Finds the songs of the user again after the app was closed. */
    private static void restore(Object[] items, int current) {
        List<String> next = nextSongs(items, current);
        List<String> saved = SavedQueue.load(AppContext.get());
        SavedQueue.Found found = SavedQueue.find(saved, queue.song(items[current]), next);
        List<Long> ids = new ArrayList<>();
        for (int index = current + 1; index <= current + found.count(); index++) {
            ids.add(queue.id(items[index]));
        }
        MINE.addFirst(ids);
        // The user started other music before the old queue came back.
        final boolean isOld = found.count() == 0 && Absence.isLong();
        final boolean addAgain = !isOld && !queue.isDeviceFile(items[current]);
        Log.debug("Restored " + ids.size() + " of " + saved.size() + ", " + next.size() + " songs come next, "
                + found.missing().size() + " are missing, adding them again: " + addAgain);
        if (!addAgain) return;
        found.missing().stream().limit(MAXIMUM_ADDED_AGAIN).forEach(queue::add);
    }

    private static List<String> nextSongs(Object[] items, int current) {
        List<String> next = new ArrayList<>();
        for (int index = current + 1; index < items.length; index++) next.add(queue.song(items[index]));
        return next;
    }

    /**
     * The app can load the queue it saved without having been closed, for example when the user left it and comes back.
     * The songs of the user are already in it then, but as other entries.
     */
    private static void recognize(Object[] items, int current) {
        List<Long> mine = MINE.ids();
        List<Long> ids = queue.ids(items);
        if (mine.isEmpty() || !Collections.disjoint(ids, mine)) return;

        final int count = SavedQueue.sameStart(songs(), nextSongs(items, current));
        if (count == 0) return;
        Log.debug("Recognized " + count + " of " + mine.size());
        MINE.clear();
        MINE.addLast(ids.subList(current + 1, current + 1 + Math.min(count, mine.size())));
        MINE.addLast(mine.subList(Math.min(count, mine.size()), mine.size()));
    }

    private static List<String> songs() {
        List<String> songs = new ArrayList<>();
        for (long id : MINE.ids()) songs.add(queue.song(ITEMS.get(id)));
        for (Object item : WAITING.values()) songs.add(queue.song(item));
        return songs;
    }

    /** The user turned the personal queue on or off. The songs stay in the queue of the app. */
    public static void turned(boolean on) {
        try {
            forget();
            CLEARED.clear();
            QueueSections.show(QueueSections.Sections.NONE);
        } catch (Exception ex) {
            Log.error("turned failed", ex);
        }
    }

    /** Hook: the user closed the player, and the queue with it. */
    public static void dismissed() {
        try {
            forget();
        } catch (Exception ex) {
            Log.error("dismissed failed", ex);
        }
    }

    private static void forget() {
        Log.debug("Forgetting " + MINE.size());
        MINE.clear();
        ITEMS.clear();
        WAITING.clear();
        SavedQueue.save(AppContext.get(), List.of());
    }
}

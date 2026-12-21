package oto.queue;

import android.app.Service;
import android.media.MediaPlayer;
import android.os.Handler;
import android.view.View;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;
import oto.catalog.OnlineSource;

public final class QueueRuntime {
    private static volatile Service service;
    private static final ThreadLocal<Boolean> explicitShuffle = new ThreadLocal<>();
    private static final ThreadLocal<InitialOrder> initialOrder = new ThreadLocal<>();
    private static final ThreadLocal<Selection> selection = new ThreadLocal<>();
    private static final Map<MediaPlayer, Long> systemPlayers = new WeakHashMap<>();
    private static final AtomicLong handoff = new AtomicLong(-1);
    private static final long UNKNOWN_HANDOFF = -2;
    private static volatile long prepared = -1;

    private static final class ShuffleAllSongs extends ArrayList<Object> {
        ShuffleAllSongs(ArrayList<Object> songs) { super(songs); }
    }

    private static final class GenreSongs extends ArrayList<Object> {
        GenreSongs(ArrayList<Object> songs) { super(songs); }
    }

    private static final class OnlineSongs extends ArrayList<Object> {
        OnlineSongs(List<?> songs) { super(songs); }
    }

    private enum InitialOrder { BY_GENRE, SEARCH_RESULTS }

    private static final class Selection {
        final Object queue;
        final long previous;
        final Object deferred;
        final boolean rewind;
        final boolean includeEarlier;

        Selection(Object queue, long previous, Object deferred, boolean rewind, boolean includeEarlier) {
            this.queue = queue;
            this.previous = previous;
            this.deferred = deferred;
            this.rewind = rewind;
            this.includeEarlier = includeEarlier;
        }
    }

    private QueueRuntime() {}

    public static void attach(Service current) {
        service = current;
        updateSections(state(current));
    }

    public static void detach(Service current) {
        if (service == current) {
            service = null;
            prepared = -1;
            handoff.set(-1);
            QueueSectionView.update(QueueSections.HIDDEN);
        }
    }

    public static void explicitShuffle() { explicitShuffle.set(true); }

    public static ArrayList<Object> tagShortcut(ArrayList<Object> songs) { return new ShuffleAllSongs(songs); }

    public static void shortcutShuffle(List<?> songs) {
        if (songs instanceof ShuffleAllSongs) explicitShuffle();
    }

    public static List<Object> genreSource(ArrayList<Object> songs, int selected) {
        return selected >= 0 && selected < songs.size() ? new GenreSongs(songs) : Collections.emptyList();
    }

    public static void beginInitialShuffle(List<?> songs) {
        if (songs instanceof GenreSongs) initialOrder.set(InitialOrder.BY_GENRE);
        else if (songs instanceof OnlineSongs) initialOrder.set(InitialOrder.SEARCH_RESULTS);
        else initialOrder.remove();
    }

    public static boolean orderInitialQueue(Object state) {
        InitialOrder order = initialOrder.get();
        initialOrder.remove();
        if (order == null) return false;
        if (order == InitialOrder.BY_GENRE) {
            GenreOrder.arrange(rows(state), index(state), QueueRuntime::genres, new Random());
        } else {
            QueueOrder.moveSelectedFirst(rows(state), index(state));
        }
        set(state, "a\u0305", 0);
        explicitShuffle();
        return true;
    }

    public static boolean playOnline(List<?> songs, int selected, boolean start) {
        Service owner = service;
        if (owner == null || !start || selected < 0 || selected >= songs.size()) return false;
        Object track = songs.get(selected);
        if (OnlineSource.videoId((String) read(RowModel.PATH, track)) == null) return false;
        Object helper = invoke(owner, "a\u030e");
        Object state = get(helper, "a\u0305");
        synchronized (state) {
            List<Object> playing = rows(state);
            int current = index(state);
            if (current >= 0 && current < playing.size() && scoped(state, playing)) {
                if (song(playing.get(current)).equals(track)) {
                    playAt(owner, current);
                    return true;
                }
                int next = current + 1;
                invoke(helper, "a\u0300", new Class<?>[]{int.class, List.class}, next, Collections.singletonList(track));
                playAt(owner, next);
                return true;
            }
        }
        invoke(owner, "a\u0330", new Class<?>[]{String.class}, "YouTube Music");
        invoke(helper, "a\u031b", new Class<?>[]{int.class, List.class}, selected, new OnlineSongs(songs));
        return true;
    }

    private static void playAt(Service owner, int index) {
        try {
            RowModel.PLAY_AT.invoke(null, owner, index);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Riproduzione dalla coda", error);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> genres(Object row) {
        Object track = song(row);
        List<String> genres = (List<String>) read(RowModel.GENRES, track);
        return genres == null || genres.isEmpty()
                ? Collections.singletonList((String) read(RowModel.GENRE, track)) : genres;
    }

    public static void start(Object state) {
        boolean explicit = Boolean.TRUE.equals(explicitShuffle.get());
        explicitShuffle.remove();
        if (!explicit) return;
        ArrayList<Object> playing = rows(state);
        ArrayList<Object> original = original(state);
        IdentityHashMap<Object, Object> marked = new IdentityHashMap<>();
        for (int i = 0; i < original.size(); i++) {
            Object row = original.get(i);
            Object tagged = withId(row, id(row) | QueueOrder.SHUFFLE);
            marked.put(row, tagged);
            original.set(i, tagged);
        }
        for (int i = 0; i < playing.size(); i++) {
            Object row = playing.get(i);
            Object tagged = marked.computeIfAbsent(row, value -> withId(value, id(value) | QueueOrder.SHUFFLE));
            playing.set(i, tagged);
        }
        prepared = -1;
        handoff.set(-1);
    }

    public static int insert(Object state, List<Object> batch, int requested) {
        ArrayList<Object> playing = rows(state);
        if (!scoped(state, playing)) return requested;
        for (int i = 0; i < batch.size(); i++) {
            Object row = batch.get(i);
            batch.set(i, withId(row, id(row) | QueueOrder.MANUAL_ENTRY));
        }
        return QueueOrder.insert(playing, QueueRuntime::id, index(state), requested);
    }

    public static int next(Object helper, boolean manual) {
        Object state = get(helper, "a\u0305");
        synchronized (state) {
            ArrayList<Object> list = rows(state);
            return scoped(state, list) ? QueueOrder.next(list, QueueRuntime::id, index(state),
                    name(get(state, "a\u0307")), manual) : -1;
        }
    }

    public static int terminal(Object state) {
        synchronized (state) {
            List<Object> list = rows(state);
            if (!scoped(state, list)) return -1;
            int current = index(state);
            return QueueOrder.following(list, QueueRuntime::id, current) < 0
                    && QueueOrder.pendingAfterReorder(list, QueueRuntime::id, current) < 0 ? 1 : 0;
        }
    }

    public static void removePendingNext(Handler handler, int message, Service owner, Object reason) {
        Object state = state(owner);
        synchronized (state) {
            if (scoped(state, rows(state)) && "MANUAL_NEXT".equals(name(reason))) return;
        }
        handler.removeMessages(message);
    }

    public static int resolveNext(Service owner, int requested, Object reason) {
        String cause = name(reason);
        if (!"MANUAL_NEXT".equals(cause) && !"AUTOPLAY".equals(cause)) return requested;
        Object helper = invoke(owner, "a\u030e");
        Object state = get(helper, "a\u0305");
        synchronized (state) {
            if (!scoped(state, rows(state))) return requested;
            return nativeNext(helper, "MANUAL_NEXT".equals(cause));
        }
    }

    public static int beginSelection(Service owner, Object state, int requested) {
        List<Object> playing = rows(state);
        if (!scoped(state, playing)) {
            selection.remove();
            return requested;
        }
        int current = index(state);
        String cause = name(get(owner, "a\u0332"));
        boolean userPick = "USER_PICK".equals(cause);
        boolean backward = requested >= 0 && requested < current && current < playing.size();
        boolean rewind = backward && (userPick || "MANUAL_PREV".equals(cause)
                || QueueOrder.pending(itemId(playing, requested)));
        boolean wrap = backward && ("AUTOPLAY".equals(cause) || "MANUAL_NEXT".equals(cause));
        boolean upcomingPick = userPick && QueueOrder.upcomingPickPosition(playing, QueueRuntime::id, current, requested) != requested;
        boolean deferred = rewind || wrap || upcomingPick;
        boolean includeEarlier = upcomingPick && QueueSettings.includeEarlier(owner);
        selection.set(new Selection(state, itemId(playing, current), deferred ? playing.get(requested) : null, rewind, includeEarlier));
        // Keep the published cursor steady until the player accepts a source that changes the queue sections.
        return deferred ? current : requested;
    }

    public static Object selectionSong(Object currentSong) {
        Selection pending = selection.get();
        return pending == null || pending.deferred == null ? currentSong : song(pending.deferred);
    }

    public static void settleSelection(Service owner, boolean accepted) {
        Selection before = selection.get();
        selection.remove();
        if (before == null) return;
        Object state = before.queue;
        Object snapshot;
        boolean changedRows = false;
        synchronized (state) {
            List<Object> list = rows(state);
            if (accepted) {
                if (before.deferred != null) {
                    int target = list.indexOf(before.deferred);
                    if (target < 0) return;
                    int current = index(state);
                    int position = target;
                    if (scoped(state, list) && target < current) {
                        if (before.rewind) {
                            changedRows = retainQueueBoundary(state, list, current);
                        } else {
                            changedRows = clearHistory(state, list);
                        }
                    } else if (scoped(state, list) && before.includeEarlier) {
                        // Pending manual entries before the new cursor must keep priority.
                        changedRows = retainQueueBoundary(state, list, target);
                    } else if (scoped(state, list)) {
                        position = QueueOrder.promoteUpcomingPick(list, QueueRuntime::id, current, target);
                        changedRows = position != target;
                    }
                    set(state, "a\u0305", position);
                    changedRows |= consume(state);
                } else if (!consume(state)) {
                    return;
                }
            } else {
                if (before.deferred != null || before.previous == -1) return;
                int previousIndex = -1;
                for (int i = 0; i < list.size(); i++) {
                    if (id(list.get(i)) == before.previous) {
                        previousIndex = i;
                        break;
                    }
                }
                if (previousIndex < 0) return;
                set(state, "a\u0305", previousIndex);
            }
            snapshot = invoke(state, "a\u0300");
        }
        publishQueueChange(owner, state, snapshot, changedRows);
    }

    private static void publishQueueChange(Service owner, Object state, Object snapshot, boolean changedRows) {
        invoke(state, "a\u0302", new Class<?>[]{snapshot.getClass()}, snapshot);
        if (changedRows) invoke(owner, "a\u0317", new Class<?>[]{String.class}, "com.piyush.music.queuechanged");
    }

    public static boolean consume(Object state) {
        List<Object> list = rows(state);
        int position = index(state);
        long current = itemId(list, position);
        if (!scoped(state, list) || !QueueOrder.pending(current)) return false;
        replaceId(state, position, current | QueueOrder.PLAYED);
        return true;
    }

    public static void beforeHandoff(Object state, int target) {
        List<Object> playing = rows(state);
        int current = index(state);
        if (target < 0 || target >= current || !scoped(state, playing)) return;
        if (QueueOrder.pending(itemId(playing, target))) retainQueueBoundary(state, playing, current);
        else clearHistory(state, playing);
    }

    private static boolean retainQueueBoundary(Object state, List<Object> list, int position) {
        long occurrence = itemId(list, position);
        if (!QueueOrder.scoped(occurrence) || QueueOrder.historyEnd(occurrence)) return false;
        replaceId(state, position, occurrence | QueueOrder.HISTORY_END);
        return true;
    }

    private static boolean clearHistory(Object state, List<Object> playing) {
        boolean changed = false;
        for (int i = 0; i < playing.size(); i++) {
            long occurrence = id(playing.get(i));
            if (QueueOrder.historyEnd(occurrence)) {
                replaceId(state, i, occurrence & ~QueueOrder.HISTORY_END);
                changed = true;
            }
        }
        return changed;
    }

    private static void replaceId(Object state, int position, long newId) {
        List<Object> list = rows(state);
        Object row = list.get(position);
        Object replacement = withId(row, newId);
        list.set(position, replacement);
        List<Object> source = original(state);
        int sourceIndex = source.indexOf(row);
        if (sourceIndex >= 0) source.set(sourceIndex, replacement);
    }

    public static void recordPreload(Service owner, int target, Object targetSong) {
        Object state = state(owner);
        synchronized (state) {
            List<Object> list = rows(state);
            prepared = scoped(state, list) && target >= 0 && target < list.size()
                    && targetSong == song(list.get(target)) ? id(list.get(target)) : -1;
        }
    }

    public static void systemPrepared(MediaPlayer pending) {
        synchronized (systemPlayers) {
            systemPlayers.put(pending, prepared != -1 ? prepared : UNKNOWN_HANDOFF);
        }
    }

    public static void systemHandoff(MediaPlayer active) {
        synchronized (systemPlayers) {
            Long occurrence = systemPlayers.remove(active);
            handoff.set(occurrence == null ? UNKNOWN_HANDOFF : occurrence);
        }
    }

    public static void nativeHandoff(Object armedSong) {
        handoff.set(armedOccurrence(armedSong));
    }

    public static boolean recoverStalePreload(Service owner) {
        long playingOccurrence = handoff.getAndSet(-1);
        if (playingOccurrence == -1) playingOccurrence = prepared;
        Object helper = invoke(owner, "a\u030e");
        Object state = get(helper, "a\u0305");
        synchronized (state) {
            List<Object> list = rows(state);
            if (!scoped(state, list)) return false;
            int next = nativeNext(helper, false);
            if ("NONE".equals(name(get(state, "a\u0307"))) && terminal(state) == 1) return false;
            long nextId = itemId(list, next);
            if (QueueOrder.restoreTrackId(nextId) == QueueOrder.restoreTrackId(playingOccurrence)) {
                // A manual edit can move the armed occurrence without changing its identity.
                set(owner, "a\u0313", next);
                return false;
            }
        }
        invoke(owner, "a\u0323", new Class<?>[]{boolean.class}, false);
        return true;
    }

    public static boolean allowCrossfade(Object armedSong) {
        long occurrence = armedOccurrence(armedSong);
        if (occurrence == UNKNOWN_HANDOFF) return false;
        handoff.set(occurrence);
        return true;
    }

    private static long armedOccurrence(Object armedSong) {
        Service owner = service;
        if (owner == null) return -1;
        Object helper = invoke(owner, "a\u030e");
        Object state = get(helper, "a\u0305");
        synchronized (state) {
            List<Object> list = rows(state);
            if (!scoped(state, list)) return -1;
            int next = nativeNext(helper, false);
            return armedSong != null && next >= 0 && next < list.size() && armedSong.equals(song(list.get(next)))
                    ? id(list.get(next)) : UNKNOWN_HANDOFF;
        }
    }

    public static boolean canReorder(int from, int to) {
        Service owner = service;
        if (owner == null) return true;
        Object state = state(owner);
        synchronized (state) {
            List<Object> playing = rows(state);
            return !scoped(state, playing) || QueueOrder.canReorder(playing, QueueRuntime::id, index(state), from, to);
        }
    }

    static boolean canPromote(Object row) {
        Service owner = service;
        if (owner == null || row == null) return false;
        Object state = state(owner);
        synchronized (state) {
            return promotionTarget(state, row) >= 0;
        }
    }

    static void promoteUpcoming(Object row, boolean includeEarlier) {
        Service owner = service;
        if (owner == null || row == null) return;
        Object state = state(owner);
        Object snapshot;
        synchronized (state) {
            int target = promotionTarget(state, row);
            if (target < 0) return;
            List<Object> playing = rows(state);
            int start = QueueOrder.queueEnd(playing, QueueRuntime::id, index(state)) + 1;
            IdentityHashMap<Object, Object> promoted = new IdentityHashMap<>();
            QueueOrder.promoteUpcoming(playing, start, target, includeEarlier, old -> {
                Object queued = withId(old, id(old) | QueueOrder.MANUAL_ENTRY);
                promoted.put(old, queued);
                return queued;
            });
            List<Object> original = original(state);
            for (int i = 0; i < original.size(); i++) {
                Object queued = promoted.get(original.get(i));
                if (queued != null) original.set(i, queued);
            }
            snapshot = invoke(state, "a\u0300");
        }
        publishQueueChange(owner, state, snapshot, true);
    }

    private static int promotionTarget(Object state, Object row) {
        List<Object> playing = rows(state);
        return scoped(state, playing)
                ? QueueOrder.promotionTarget(playing, QueueRuntime::id, index(state), id(row)) : -1;
    }

    public static boolean prepareReorder(Object state, int from, int to) {
        synchronized (state) {
            List<Object> playing = rows(state);
            if (!scoped(state, playing)) return true;
            int current = index(state);
            if (!QueueOrder.canReorder(playing, QueueRuntime::id, current, from, to)) return false;
            int boundarySource = QueueOrder.queueEndSource(QueueOrder.queueEnd(playing, QueueRuntime::id, current), from, to);
            if (boundarySource >= 0) retainQueueBoundary(state, playing, boundarySource);
            return true;
        }
    }

    public static void prepareRemoval(Object state, int position) {
        // The native remove command already holds the state monitor.
        List<Object> playing = rows(state);
        if (!scoped(state, playing)) return;
        int boundary = QueueOrder.replacementHistoryEnd(playing, QueueRuntime::id, index(state), position);
        if (boundary >= 0) retainQueueBoundary(state, playing, boundary);
    }

    public static void updateSections(Object state) {
        synchronized (state) {
            List<Object> playing = rows(state);
            QueueSections sections = scoped(state, playing)
                    ? QueueSections.forTimeline(playing, QueueRuntime::id, index(state)) : QueueSections.HIDDEN;
            QueueSectionView.update(sections);
        }
    }

    public static void bindRow(Object holder, View view) {
        long rowId = id(get(holder, "a\u031b"));
        QueueSectionView.bind(view, rowId);
        Object binding = get(holder, "a\u0314");
        View grip = (View) get(binding, "a\u031b");
        grip.setVisibility(View.VISIBLE);
    }

    public static long storeId(Object row) {
        return QueueOrder.storeTrackId((long) read(RowModel.TRACK_ID, song(row)), id(row));
    }

    public static ArrayList<Object> restore(List<? extends Number> stored, Map<?, ?> songs, AtomicLong sequence) {
        ArrayList<Object> rows = new ArrayList<>(stored.size());
        for (Number entry : stored) {
            long encoded = entry.longValue();
            Object song = songs.get(encoded);
            if (song != null) {
                rows.add(newRow(song, sequence.incrementAndGet()));
            } else if (QueueOrder.scoped(encoded)) {
                song = songs.get(QueueOrder.restoreTrackId(encoded));
                if (song != null) rows.add(newRow(song, QueueOrder.restoreOccurrenceId(encoded, sequence.incrementAndGet())));
            }
        }
        return rows;
    }

    public static void relink(Object state) {
        List<Object> playing = rows(state);
        if (!scoped(state, playing)) return;
        Map<Long, ArrayDeque<Object>> occurrences = new HashMap<>();
        for (Object row : playing) occurrences.computeIfAbsent(storeId(row), key -> new ArrayDeque<>()).add(row);
        List<Object> original = original(state);
        for (int i = 0; i < original.size(); i++) {
            ArrayDeque<Object> matches = occurrences.get(storeId(original.get(i)));
            if (matches != null && !matches.isEmpty()) original.set(i, matches.remove());
        }
    }

    public static void leaveScope(Service owner) {
        Object state = state(owner);
        synchronized (state) {
            List<Object> playing = rows(state);
            if (!scoped(state, playing)) return;
            IdentityHashMap<Object, Object> plain = new IdentityHashMap<>();
            List<Object> original = original(state);
            for (int i = 0; i < playing.size(); i++) {
                Object row = playing.get(i);
                Object untagged = withId(row, id(row) & ~QueueOrder.TAGS);
                plain.put(row, untagged);
                playing.set(i, untagged);
            }
            for (int i = 0; i < original.size(); i++) {
                Object row = original.get(i);
                Object untagged = plain.get(row);
                original.set(i, untagged != null ? untagged : withId(row, id(row) & ~QueueOrder.TAGS));
            }
            prepared = -1;
        }
    }

    private static int nativeNext(Object helper, boolean manual) {
        return (int) invoke(helper, "a\u0316", new Class<?>[]{boolean.class}, manual);
    }

    private static Object state(Service owner) { return get(invoke(owner, "a\u030e"), "a\u0305"); }

    @SuppressWarnings("unchecked")
    private static ArrayList<Object> rows(Object state) { return (ArrayList<Object>) get(state, "a\u0303"); }

    @SuppressWarnings("unchecked")
    private static ArrayList<Object> original(Object state) { return (ArrayList<Object>) get(state, "a\u0304"); }

    private static int index(Object state) { return (int) get(state, "a\u0305"); }

    private static boolean scoped(Object state, List<Object> list) {
        return !list.isEmpty() && QueueOrder.scoped(id(list.get(0))) && "SHUFFLE".equals(name(get(state, "a\u0306")));
    }

    private static String name(Object value) { return ((Enum<?>) value).name(); }

    private static long itemId(List<Object> list, int index) {
        return index < 0 || index >= list.size() ? -1 : id(list.get(index));
    }

    private static long id(Object row) { return (long) read(RowModel.ROW_ID, row); }

    private static Object song(Object row) { return read(RowModel.SONG, row); }

    private static Object withId(Object row, long id) { return newRow(song(row), id); }

    private static Object newRow(Object song, long id) {
        try {
            return RowModel.CONSTRUCTOR.newInstance(song, id);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("QueueSong constructor", error);
        }
    }

    private static Object read(Method method, Object target) {
        try {
            return method.invoke(target);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Queue method " + method.getName(), error);
        }
    }

    private static final class RowModel {
        static final Constructor<?> CONSTRUCTOR;
        static final Method ROW_ID, SONG, TRACK_ID, GENRES, GENRE, PATH, PLAY_AT;

        static {
            try {
                ClassLoader loader = QueueRuntime.class.getClassLoader();
                Class<?> track = Class.forName("com.piyush.music.models.Song", false, loader);
                Class<?> row = Class.forName("com.piyush.music.models.QueueSong", false, loader);
                CONSTRUCTOR = row.getConstructor(track, long.class);
                ROW_ID = row.getMethod("getUniqueId");
                SONG = row.getMethod("getSong");
                TRACK_ID = track.getMethod("getId");
                GENRES = track.getMethod("getGenres");
                GENRE = track.getMethod("getGenre");
                PATH = track.getMethod("getPath");
                Class<?> commands = Class.forName("o⃒", false, loader);
                PLAY_AT = commands.getMethod("a\u0300", commands, int.class);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Modelli della coda di Oto Music", error);
            }
        }
    }

    private static Object get(Object target, String name) {
        try {
            return target.getClass().getField(name).get(target);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Queue field " + name, error);
        }
    }

    private static void set(Object target, String name, Object value) {
        try {
            Field field = target.getClass().getField(name);
            field.set(target, value);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Queue field " + name, error);
        }
    }

    private static Object invoke(Object target, String name) { return invoke(target, name, new Class<?>[0]); }

    private static Object invoke(Object target, String name, Class<?>[] types, Object... args) {
        try {
            Method method = target.getClass().getMethod(name, types);
            return method.invoke(target, args);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Queue method " + name, error);
        }
    }
}

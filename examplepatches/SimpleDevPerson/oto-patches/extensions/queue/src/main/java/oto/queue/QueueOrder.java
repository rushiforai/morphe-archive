package oto.queue;

import java.util.List;
import java.util.function.ToLongFunction;
import java.util.function.UnaryOperator;

public final class QueueOrder {
    public static final long SHUFFLE = 1L << 61;
    public static final long MANUAL = 1L << 60;
    public static final long MANUAL_ENTRY = SHUFFLE | MANUAL;
    public static final long PLAYED = 1L << 59;
    public static final long HISTORY_END = 1L << 58;
    public static final long TAGS = MANUAL_ENTRY | PLAYED | HISTORY_END;

    private QueueOrder() {}

    public static boolean scoped(long id) { return (id & SHUFFLE) != 0 && id >= 0; }

    public static long coverOccurrenceId(long id) {
        return scoped(id) ? id & ~(PLAYED | HISTORY_END) : id;
    }

    public static <T> void moveSelectedFirst(List<T> playing, int index) {
        if (index > 0) playing.add(0, playing.remove(index));
    }

    public static boolean consumed(long id) { return scoped(id) && (id & PLAYED) != 0; }

    public static boolean pending(long id) {
        return manualEntry(id) && !consumed(id);
    }

    public static <T> int insert(List<T> playing, ToLongFunction<T> id, int position, int requested) {
        int first = Math.max(0, Math.min(playing.size(), position + 1));
        if (requested != -1) return first;
        int history = historyEnd(playing, id, first - 1);
        int afterManual = first;
        for (int i = first; i < playing.size(); i++) {
            if (manualEntry(id.applyAsLong(playing.get(i)))) afterManual = i + 1;
            else if (i > history) break;
        }
        return afterManual;
    }

    private static boolean manualEntry(long id) { return scoped(id) && (id & MANUAL) != 0; }

    public static boolean historyEnd(long id) { return scoped(id) && (id & HISTORY_END) != 0; }

    public static <T> int historyEnd(List<T> playing, ToLongFunction<T> id, int current) {
        for (int i = playing.size() - 1; i > current; i--) {
            if (historyEnd(id.applyAsLong(playing.get(i)))) return i;
        }
        return current;
    }

    public static <T> int queueEnd(List<T> playing, ToLongFunction<T> id, int current) {
        return extendThroughManual(playing, id, historyEnd(playing, id, current));
    }

    public static <T> int promotionTarget(List<T> playing, ToLongFunction<T> id, int current, long selected) {
        if (current < 0 || current >= playing.size() || !scoped(selected)) return -1;
        for (int i = queueEnd(playing, id, current) + 1; i < playing.size(); i++) {
            if (id.applyAsLong(playing.get(i)) == selected) return i;
        }
        return -1;
    }

    public static <T> void promoteUpcoming(List<T> playing, int first, int selected, boolean includeEarlier,
                                           UnaryOperator<T> promote) {
        if (!includeEarlier) {
            T queued = promote.apply(playing.get(selected));
            if (first == selected) {
                playing.set(first, queued);
            } else {
                playing.remove(selected);
                playing.add(first, queued);
            }
            return;
        }
        for (int i = first; i <= selected; i++) playing.set(i, promote.apply(playing.get(i)));
    }

    private static <T> int extendThroughManual(List<T> playing, ToLongFunction<T> id, int end) {
        while (end + 1 < playing.size() && manualEntry(id.applyAsLong(playing.get(end + 1)))) end++;
        return end;
    }

    public static <T> boolean canReorder(List<T> playing, ToLongFunction<T> id, int current, int from, int to) {
        if (from < 0 || from >= playing.size() || to < 0 || to >= playing.size()) return false;
        int end = queueEnd(playing, id, current);
        return (from <= end) == (to <= end);
    }

    public static int queueEndSource(int end, int from, int to) {
        if (from == to || from > end || to > end) return -1;
        if (to == end) return from;
        return from == end ? end - 1 : end;
    }

    public static <T> int replacementHistoryEnd(List<T> playing, ToLongFunction<T> id, int current, int removed) {
        if (removed <= 0 || removed >= playing.size() || removed - 1 <= current) return -1;
        return historyEnd(id.applyAsLong(playing.get(removed))) ? removed - 1 : -1;
    }

    public static <T> int upcomingPickPosition(List<T> playing, ToLongFunction<T> id, int current, int selected) {
        if (current < 0 || selected >= playing.size() || selected <= current || selected - current == 1) return selected;
        long occurrence = id.applyAsLong(playing.get(selected));
        return scoped(occurrence) && !manualEntry(occurrence) && selected > historyEnd(playing, id, current)
                ? current + 1 : selected;
    }

    public static <T> int promoteUpcomingPick(List<T> playing, ToLongFunction<T> id, int current, int selected) {
        int position = upcomingPickPosition(playing, id, current, selected);
        if (position != selected) playing.add(position, playing.remove(selected));
        return position;
    }

    public static long restoreTrackId(long storedId) { return storedId & ~TAGS; }

    public static long restoreOccurrenceId(long storedId, long occurrenceId) {
        return scoped(storedId) ? occurrenceId | (storedId & TAGS) : occurrenceId;
    }

    public static long storeTrackId(long trackId, long occurrenceId) {
        return trackId < 0 || !scoped(occurrenceId) ? trackId : trackId | (occurrenceId & TAGS);
    }

    public static <T> int following(List<T> playing, ToLongFunction<T> id, int position) {
        for (int i = Math.max(0, position + 1); i < playing.size(); i++) {
            if (!consumed(id.applyAsLong(playing.get(i)))) return i;
        }
        return -1;
    }

    /** A negative override lets Oto apply its native repeat-one rules. */
    public static <T> int next(List<T> playing, ToLongFunction<T> id, int current, String repeat, boolean manual) {
        if ("THIS".equals(repeat) && !manual) return -1;
        int queued = pendingAfterReorder(playing, id, current);
        if (queued >= 0) return queued;
        int next = following(playing, id, current);
        if (next >= 0 && pending(id.applyAsLong(playing.get(next)))) return next;
        if ("THIS".equals(repeat)) return -1;
        if (next >= 0) return next;
        if (manual || "ALL".equals(repeat)) return following(playing, id, -1);
        return current;
    }

    public static <T> int pendingAfterReorder(List<T> playing, ToLongFunction<T> id, int current) {
        int marker = historyEnd(playing, id, -1);
        if (marker < 0 || current >= playing.size()) return -1;
        int end = extendThroughManual(playing, id, Math.max(current, marker));
        for (int i = 0; i <= end; i++) {
            if (i != current && pending(id.applyAsLong(playing.get(i)))) return i;
        }
        return -1;
    }
}

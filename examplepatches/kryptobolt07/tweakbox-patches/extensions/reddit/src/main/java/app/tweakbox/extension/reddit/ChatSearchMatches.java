package app.tweakbox.extension.reddit;

import java.util.List;

/** The match a room search is currently pointing at, kept by event id so it survives re-queries. */
final class ChatSearchMatches {
    /** Position in the active list, or -1 when none. */
    int current = -1;
    String currentEventId;

    void reset() {
        current = -1;
        currentEventId = null;
    }

    /** Points at {@code eventId}. Position is -1 when the active list no longer holds it. */
    void select(List<ChatSearchIndex.Match> active, String eventId) {
        current = indexOf(active, eventId);
        currentEventId = eventId;
    }

    /** Re-finds the selected event in a fresh list and drops it when it is gone. */
    void reindex(List<ChatSearchIndex.Match> active) {
        if (currentEventId == null) return;
        current = indexOf(active, currentEventId);
        if (current < 0) currentEventId = null;
    }

    /** Position a step from here, or -1 when that is out of range. */
    int stepTarget(int size, int direction) {
        int next = current < 0 ? 0 : current + direction;
        return next < 0 || next >= size ? -1 : next;
    }

    static int indexOf(List<ChatSearchIndex.Match> list, String eventId) {
        for (int i = 0; i < list.size(); i++) {
            if (eventId.equals(list.get(i).message.id)) return i;
        }
        return -1;
    }
}

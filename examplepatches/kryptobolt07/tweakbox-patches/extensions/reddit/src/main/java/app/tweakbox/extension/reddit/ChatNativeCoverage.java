package app.tweakbox.extension.reddit;

import android.database.Cursor;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Positions that Reddit's own cache holds. Every event has one, also edits, reactions and joins that search never
 * shows. Counting messages alone leaves a hole at each of those, and every hole would cost a request.
 */
final class ChatNativeCoverage {
    private static final String POSITIONS = "SELECT t.roomId,t.parentId,t.seqId,e.originServerTs,e.type FROM timeline_event t "
            + "JOIN event e ON e.roomId=t.roomId AND e.eventId=t.eventId "
            + "WHERE t.scope IS NULL AND t.seqId IS NOT NULL ORDER BY t.roomId,t.parentId,t.seqId";
    private static final String THREADS = "SELECT t.roomId,coalesce(t.completeSeqId,t.seqId),e.originServerTs,"
            + "e.unsignedData FROM timeline_event t JOIN event e ON e.roomId=t.roomId AND e.eventId=t.eventId "
            + "WHERE t.scope IS NULL AND t.seqId IS NOT NULL AND (t.parentId IS NULL OR t.parentId='') "
            + "AND e.unsignedData LIKE '%\"m.thread\"%'";

    /** Streams of one chat. The main one has an empty key, a thread has the position of its first message. */
    private static final class Room {
        final Map<String, ChatHistoryRanges> streams = new HashMap<>();
        final Map<String, Thread> threads = new HashMap<>();
    }

    private static final class Thread {
        final long started;
        final JSONObject unsigned;

        Thread(long started, JSONObject unsigned) {
            this.started = started;
            this.unsigned = unsigned;
        }
    }

    private final Map<String, Room> rooms = new HashMap<>();

    /** Read this before the messages, so that a message arriving in between is not counted without being shown. */
    static ChatNativeCoverage read(ChatCache.Database db) throws InterruptedException {
        ChatNativeCoverage result = new ChatNativeCoverage();
        try {
            try (Cursor c = db.query(POSITIONS)) {
                for (int i = 1; c != null && c.moveToNext(); i++) {
                    if ((i & 1023) == 0) ChatCache.checkCancelled();
                    String parent = c.isNull(1) ? "" : c.getString(1);
                    long time = c.isNull(3) ? 0 : c.getLong(3);
                    result.add(c.getString(0), parent, c.getLong(2), time);
                    if ("m.room.create".equals(c.getString(4))) result.begin(c.getString(0), c.getLong(2));
                }
            }
            try (Cursor c = db.query(THREADS)) {
                while (c != null && c.moveToNext()) {
                    ChatCache.checkCancelled();
                    try {
                        result.thread(c.getString(0), c.getString(1), c.getLong(2), new JSONObject(c.getString(3)));
                    } catch (JSONException ignored) {
                        // The message itself is still searched.
                    }
                }
            }
        } catch (RuntimeException unavailable) {
            // Without positions nothing is assumed. Search then reads those pages itself.
            ChatSearch.logFailure("Cached message positions unavailable", unavailable);
        }
        return result;
    }

    void add(String room, String parent, long position, long time) {
        rooms.computeIfAbsent(room, r -> new Room()).streams
                .computeIfAbsent(parent, p -> new ChatHistoryRanges()).add(position, position, time, time);
    }

    /** The chat was created here, so nothing is missing below. */
    void begin(String room, long position) {
        if (position > 0) rooms.get(room).streams.get("").add(0, position - 1);
    }

    void thread(String room, String parent, long started, JSONObject unsigned) {
        if (ChatEventParser.hasReplies(unsigned)) {
            rooms.computeIfAbsent(room, r -> new Room()).threads.put(parent, new Thread(started, unsigned));
        }
    }

    /**
     * Count these positions as saved. Call this only when every message at them is written too. Positions up to a
     * message from before {@code kept} do not count, because that message is not saved.
     */
    boolean claim(ChatHistory history, long kept, Iterable<ChatSearchIndex.Message> messages) {
        Room room = rooms.get(history.state.room.id);
        if (room == null) return false;
        Map<String, Long> cuts = new HashMap<>();
        for (ChatSearchIndex.Message row : messages) {
            if (row.timestamp >= kept || row.cached == null) continue;
            cuts.merge(row.cached.stream == null ? "" : row.cached.stream, row.cached.position, Math::max);
        }
        boolean claimed = false;
        for (Map.Entry<String, ChatHistoryRanges> entry : room.streams.entrySet()) {
            ChatHistoryCursor stream = history.stream(entry.getKey().isEmpty() ? null : entry.getKey());
            if (stream == null) continue;
            ChatHistoryRanges ranges = entry.getValue();
            Long cut = cuts.get(entry.getKey());
            if (cut != null) {
                ranges = new ChatHistoryRanges();
                ranges.add(entry.getValue());
                ranges.cut(cut, kept);
            }
            claimed |= stream.keep(ranges);
        }
        return claimed;
    }

    /** Tell one chat's streams what does not need a request. */
    void apply(ChatHistory history, long active) {
        Room room = rooms.get(history.state.room.id);
        if (room == null) return;
        for (Map.Entry<String, Thread> entry : room.threads.entrySet()) {
            history.thread(entry.getKey(), entry.getValue().started, entry.getValue().unsigned);
        }
        for (Map.Entry<String, ChatHistoryRanges> entry : room.streams.entrySet()) {
            ChatHistoryCursor cursor = entry.getKey().isEmpty() ? history.main : history.threads.get(entry.getKey());
            if (cursor != null) cursor.observe(entry.getValue(), active);
        }
    }
}

package app.tweakbox.extension.reddit;

import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Read only the SDK's latest positions on the current account's outgoing events. */
final class ChatReceipts {
    private ChatReceipts() {}

    static final class Readers {
        final Set<String> people = new HashSet<>();
        long time;
    }

    static void accept(Map<String, Readers> result, String me, String room, String stream, String parent,
                       String event, String author, String reader, long sent, long seen) {
        // Pagination fabricates a receipt for each sender at their own event timestamp.
        if (me == null || !me.equals(author) || reader == null || reader.isEmpty() || reader.equals(me)
                || event == null || sent <= 0 || seen <= sent) return;
        if (!room.equals(stream) && !(room + "|main").equals(stream)
                && (parent == null || !(room + "|" + parent).equals(stream))) return;
        Readers readers = result.computeIfAbsent(event, unused -> new Readers());
        readers.people.add(reader);
        readers.time = Math.max(readers.time, seen);
    }

    private static final class Queue {
        static final ExecutorService IO = Executors.newSingleThreadExecutor();
        static final Handler UI = new Handler(Looper.getMainLooper());
    }

    static void schedule(Runnable refresh) {
        cancel(refresh);
        Queue.UI.postDelayed(refresh, 300);
    }

    static void cancel(Runnable refresh) { Queue.UI.removeCallbacks(refresh); }

    static void request(Object session, String room, String me, Consumer<Map<String, Readers>> callback) {
        Queue.IO.execute(() -> {
            if (!ExtraFeatures.search()) return;
            Map<String, Readers> next = load(session, room, me);
            Queue.UI.post(() -> callback.accept(next));
        });
    }

    private static Map<String, Readers> load(Object session, String room, String me) {
        String id = room.replace("'", "''");
        String sql = "SELECT r.roomId,t.parentId,r.eventId,e.sender,r.userId,e.originServerTs,r.originServerTs "
                + "FROM read_receipt r JOIN event e ON e.roomId='" + id + "' AND e.eventId=r.eventId "
                + "JOIN timeline_event t ON t.roomId=e.roomId AND t.eventId=e.eventId "
                + "WHERE (r.roomId='" + id + "' OR (r.roomId>='" + id + "|' AND r.roomId<'" + id + "}')) "
                + "AND e.type='m.room.message' AND r.userId<>e.sender AND r.originServerTs>e.originServerTs";
        Map<String, Readers> result = new HashMap<>();
        try (Cursor cursor = ChatCache.readSession(session, sql)) {
            while (cursor != null && cursor.moveToNext()) {
                accept(result, me, room, cursor.getString(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getLong(5), cursor.getLong(6));
            }
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not read chat receipts", failure);
            return Collections.emptyMap();
        }
        return result;
    }
}

package app.tweakbox.extension.reddit;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves what Reddit has cached, before Reddit removes it again. Works in small steps and writes a message only when
 * storage lacks it or holds an older version. The copied rows do not stay in memory, because Reddit's are there already.
 */
final class ChatCacheCopy {
    private static final int BATCH = 1000;

    private final ArrayDeque<String> waiting = new ArrayDeque<>();
    /** Versions known to be saved, for the few messages that were edited or have replies. */
    private final Map<String, Long> versions = new HashMap<>();

    /** Reddit's cache was read again. */
    void refresh(ChatCatalog catalog) {
        waiting.clear();
        waiting.addAll(catalog.cachedRooms());
    }

    boolean done() { return waiting.isEmpty(); }

    /** One transaction with the next chats that changed. Returns how many messages it wrote. */
    int step(ChatCatalog catalog, ChatHistoryStore store, long kept) {
        Map<ChatHistory, List<ChatSearchIndex.Message>> batch = new HashMap<>();
        int count = 0;
        while (count < BATCH && !waiting.isEmpty()) {
            String room = waiting.poll();
            ChatHistory history = catalog.histories.get(room);
            if (history == null) continue;
            history.kept = kept;
            List<ChatSearchIndex.Message> rows = changed(catalog.cached(room), history, store, kept);
            boolean claimed = catalog.claim(history, kept);
            if (!claimed && rows.isEmpty() && history.dirty.isEmpty()) continue;
            for (ChatSearchIndex.Message row : rows) history.adopt(row);
            batch.put(history, rows);
            count += rows.size();
        }
        if (batch.isEmpty()) return 0;
        // After a failure the rows stay queued in memory. Their positions already count as saved, so a later write
        // must include them.
        store.save(batch.keySet());
        for (Map.Entry<ChatHistory, List<ChatSearchIndex.Message>> entry : batch.entrySet()) {
            entry.getKey().release(entry.getValue());
        }
        for (List<ChatSearchIndex.Message> rows : batch.values()) for (ChatSearchIndex.Message row : rows) {
            if (row.cached.version(row) > 0) versions.put(key(row), row.cached.version(row));
        }
        return count;
    }

    private List<ChatSearchIndex.Message> changed(List<ChatSearchIndex.Message> cached, ChatHistory history,
                                                  ChatHistoryStore store, long kept) {
        List<ChatSearchIndex.Message> result = new ArrayList<>();
        Map<String, Long> stored = null;
        for (ChatSearchIndex.Message row : cached) {
            if (row.cached == null || row.timestamp < kept || history.deleted(row.id)) continue;
            if (history.original(row.id) != null) {
                history.revise(row);
                continue;
            }
            ChatHistoryCursor stream = history.stream(row.cached.stream);
            if (stream == null) continue;
            if (stream.saved(row.cached.position)) {
                long version = row.cached.version(row);
                if (version == 0 || versions.getOrDefault(key(row), 0L) >= version) continue;
                if (stored == null) stored = store.versions(history.state.room.id);
                long known = stored.getOrDefault(row.id, 0L);
                if (known >= version) {
                    versions.put(key(row), known);
                    continue;
                }
            }
            result.add(row);
        }
        return result.isEmpty() ? Collections.emptyList() : result;
    }

    private static String key(ChatSearchIndex.Message row) { return ChatCache.eventKey(row.roomId, row.id); }
}

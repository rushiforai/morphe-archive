package app.tweakbox.extension.reddit;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static app.tweakbox.extension.reddit.ChatHistoryTest.room;
import static org.junit.Assert.*;

public class ChatCacheCopyTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    private HistoryTestDatabase open() throws Exception {
        return new HistoryTestDatabase(new File(folder.getRoot(), "copy.db"));
    }

    private static ChatSearchIndex.Message cached(int position, String body, long edited) {
        ChatSearchIndex.Message row = new ChatSearchIndex.Message("$" + position, "peer", "Peer", 1000 + position, body,
                null, "one", "One", "", "", false);
        row.cached = new ChatSearchIndex.Cached(null, position, edited == 0 ? null : "$edit" + edited, edited);
        return row;
    }

    private static List<ChatSearchIndex.Message> cached(int from, int to) {
        List<ChatSearchIndex.Message> rows = new ArrayList<>();
        for (int i = from; i <= to; i++) rows.add(cached(i, "message " + i, 0));
        return rows;
    }

    /** What Reddit has cached: these messages, and some event at every position from {@code from} to {@code to}. */
    private static ChatCache reddit(int from, int to, List<ChatSearchIndex.Message> rows) {
        ChatCache cache = new ChatCache(Collections.emptyList(), Collections.emptyMap(),
                new ChatSearchIndex(rows, "me"), Collections.emptySet(), Collections.emptyList(),
                Collections.emptyMap(), false, true, "me", Collections.emptySet());
        for (int i = from; i <= to; i++) cache.coverage.add("one", "", i, 1000 + i);
        return cache;
    }

    private static ChatCatalog catalog(ChatCache cache, int head) throws Exception {
        ChatCatalog catalog = new ChatCatalog(cache);
        catalog.add(room("one").put("last_seq_id", head));
        catalog.seed();
        return catalog;
    }

    private static int copy(ChatCacheCopy copy, ChatCatalog catalog, ChatHistoryStore store, long kept) {
        copy.refresh(catalog);
        int written = 0;
        while (!copy.done()) written += copy.step(catalog, store, kept);
        return written;
    }

    @Test public void copiesOnceAndSurvivesRedditRemovingIt() throws Exception {
        try (HistoryTestDatabase db = open()) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            // Position 5 is a reaction. It counts as read, but there is nothing to save.
            List<ChatSearchIndex.Message> rows = cached(0, 9);
            rows.remove(5);
            ChatCatalog catalog = catalog(reddit(0, 9, rows), 9);
            ChatCacheCopy copy = new ChatCacheCopy();
            assertEquals(9, copy(copy, catalog, store, 0));
            assertEquals(9, db.count("message"));
            assertTrue(catalog.histories.get("one").rows().isEmpty());
            assertEquals(0, copy(copy, catalog, store, 0));
            assertEquals(0, copy(new ChatCacheCopy(), catalog, store, 0));

            // While Reddit has them, they are not loaded a second time.
            ChatCatalog same = catalog(reddit(0, 9, rows), 9);
            store.restore(same, Long.MAX_VALUE);
            assertTrue(same.histories.get("one").rows().isEmpty());
            assertEquals(9, same.snapshot().index.totalMessages());
        }
        try (HistoryTestDatabase db = open()) {
            // After a restart, Reddit has kept only the newest. Nothing has to be requested again.
            ChatCatalog trimmed = catalog(reddit(8, 9, cached(8, 9)), 9);
            new ChatHistoryStore(db).restore(trimmed, Long.MAX_VALUE);
            assertNull(trimmed.histories.get("one").pending());
            assertEquals(9, trimmed.snapshot().index.totalMessages());
        }
    }

    @Test public void onlyNewAndChangedMessagesAreWritten() throws Exception {
        try (HistoryTestDatabase db = open()) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            copy(new ChatCacheCopy(), catalog(reddit(0, 3, cached(0, 3)), 3), store, 0);

            List<ChatSearchIndex.Message> rows = cached(0, 5);
            rows.remove(4);
            rows.set(1, cached(1, "corrected", 2000));
            rows.get(2).threadRoot = true;
            ChatCatalog next = catalog(reddit(0, 5, rows), 5);
            store.restore(next, Long.MAX_VALUE);
            assertEquals(3, copy(new ChatCacheCopy(), next, store, 0));
            assertEquals(0, copy(new ChatCacheCopy(), next, store, 0));
            assertEquals(5, db.count("message"));
        }
        try (HistoryTestDatabase db = open()) {
            ChatCatalog alone = catalog(reddit(0, -1, new ArrayList<>()), 5);
            new ChatHistoryStore(db).restore(alone, Long.MAX_VALUE);
            ChatCache cache = alone.snapshot();
            assertEquals(1, cache.index.search(new ChatQuery("corrected")).size());
            assertEquals(1, cache.index.search(new ChatQuery("has:thread")).size());
        }
    }

    @Test public void messagesOutsideTheLimitAreNeitherSavedNorCounted() throws Exception {
        try (HistoryTestDatabase db = open()) {
            ChatCatalog catalog = catalog(reddit(0, 9, cached(0, 9)), 9);
            assertEquals(4, copy(new ChatCacheCopy(), catalog, new ChatHistoryStore(db), 1006));
        }
        try (HistoryTestDatabase db = open()) {
            ChatCatalog alone = catalog(reddit(0, -1, new ArrayList<>()), 9);
            new ChatHistoryStore(db).restore(alone, Long.MAX_VALUE);
            assertTrue(alone.histories.get("one").pending().parameters().endsWith("before=6&seq=5"));
        }
    }

    @Test public void removalInTheSameSessionKeepsResults() throws Exception {
        ChatCatalog catalog = catalog(reddit(0, 9, cached(0, 9)), 9);
        catalog.replace(reddit(8, 9, cached(8, 9)));
        assertEquals(10, catalog.snapshot().index.totalMessages());
        // It was not saved before Reddit removed it, so it is now.
        try (HistoryTestDatabase db = open()) {
            new ChatHistoryStore(db).saveAll(catalog);
            assertEquals(8, db.count("message"));
        }
    }

    @Test public void failedWriteIsRepeatedInFull() throws Exception {
        try (HistoryTestDatabase db = open()) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(reddit(0, 3, cached(0, 3)), 3);
            db.failStream = true;
            assertThrows(IllegalStateException.class, () -> copy(new ChatCacheCopy(), catalog, store, 0));
            assertEquals(0, db.count("message"));
            db.failStream = false;
            store.saveAll(catalog);
            assertEquals(4, db.count("message"));
        }
    }

    @Test public void messagesInBothPlacesCountOnce() throws Exception {
        try (HistoryTestDatabase db = open()) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(reddit(0, 9, cached(0, 9)), 9);
            copy(new ChatCacheCopy(), catalog, store, 0);
            ChatCache cache = catalog.snapshot();
            cache.stored = new ChatCache.Stored() {
                @Override public void read(String room, ChatQuery query,
                                           java.util.function.Predicate<ChatSearchIndex.Message> visitor) { }
                @Override public int count(String room) { return store.countOlder(1005, room); }
                @Override public long floor() { return 1005; }
            };
            assertEquals(10, cache.totalMessages(null));
        }
    }
}

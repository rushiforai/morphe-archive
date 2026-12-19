package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.List;

import static app.tweakbox.extension.reddit.ChatHistoryTest.*;
import static org.junit.Assert.*;

public class ChatHistoryStoreTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    private File file(String owner) { return new File(folder.getRoot(), ChatHistoryStore.filename(owner)); }

    private static ChatCatalog catalog(int head) throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(room("one").put("last_seq_id", head));
        return catalog;
    }

    private static void page(ChatHistory room, int... seq) throws Exception {
        JSONArray events = new JSONArray();
        for (int n : seq) events.put(message(n));
        room.ingest(events, room.pending());
    }

    @Test public void restartResumesAtHoleAndNewHeadSkipsSavedPrefix() throws Exception {
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(8);
            ChatHistory room = catalog.histories.get("one");
            page(room, 8, 7, 6);
            store.savePage(room);
            store.savePage(room);
            assertEquals(3, db.count("message"));
            store.reconcile(catalog);
            assertEquals(3, db.count("message"));
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(8);
            store.restore(catalog, Long.MAX_VALUE);
            ChatHistory room = catalog.histories.get("one");
            assertTrue(room.pending().parameters().endsWith("seq=5"));
            assertEquals(3, catalog.snapshot().index.totalMessages());
            page(room, 5, 4, 3, 2, 1, 0);
            store.savePage(room);
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog same = catalog(8);
            store.restore(same, Long.MAX_VALUE);
            assertNull(same.histories.get("one").pending());
            assertEquals(9, same.snapshot().index.totalMessages());
            ChatCatalog newer = catalog(10);
            store.restore(newer, Long.MAX_VALUE);
            ChatHistory room = newer.histories.get("one");
            assertTrue(room.pending().parameters().endsWith("before=2&seq=10"));
            page(room, 10, 9);
            assertNull(room.pending());
        }
    }

    @Test public void failedCoverageWriteRollsBackMessagesAndSdkEvictionReopensGap() throws Exception {
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatHistory room = catalog(4).histories.get("one");
            room.main.observe(4);
            page(room, 3, 2);
            store.savePage(room);
            db.failStream = true;
            page(room, 1, 0);
            assertThrows(IllegalStateException.class, () -> store.savePage(room));
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatCatalog catalog = catalog(4);
            new ChatHistoryStore(db).restore(catalog, Long.MAX_VALUE);
            assertEquals(2, db.count("message"));
            ChatHistory room = catalog.histories.get("one");
            assertTrue(room.pending().parameters().endsWith("before=5&seq=4"));
            room.main.observe(4);
            assertTrue(room.pending().parameters().endsWith("seq=1"));
        }
    }

    @Test public void tenThousandMessagesUseOneStreamAndNoReplayedPages() throws Exception {
        final int size = 10000;
        File path = file("me");
        try (HistoryTestDatabase db = new HistoryTestDatabase(path)) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatHistory room = catalog(size - 1).histories.get("one");
            for (int top = size - 1; top >= 0; top -= 100) {
                JSONArray events = new JSONArray();
                for (int i = top; i > top - 100; i--) events.put(message(i));
                room.ingest(events, room.pending());
                store.savePage(room);
            }
            assertEquals(size, db.count("message"));
            assertEquals(1, db.count("stream"));
            db.read("SELECT positions FROM stream", row -> {
                assertEquals("0:9999:1000:10999", row.text(0));
                return true;
            });
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(path)) {
            ChatCatalog catalog = catalog(size - 1);
            long start = System.nanoTime();
            new ChatHistoryStore(db).restore(catalog, Long.MAX_VALUE);
            ChatCache restored = catalog.snapshot();
            long elapsed = (System.nanoTime() - start) / 1000000;
            assertNull(catalog.histories.get("one").pending());
            assertEquals(size, restored.index.totalMessages());
            assertEquals(1, restored.index.search(new ChatQuery("message 9999")).size());
            System.out.println("Synthetic short messages: " + path.length() + " bytes, restore and index "
                    + elapsed + " ms");
        }
    }

    @Test public void deletionRevocationAndAccountSeparation() throws Exception {
        assertFalse(file("secret-owner").getName().contains("secret-owner"));
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(1);
            page(catalog.histories.get("one"), 1, 0);
            store.saveAll(catalog);
            assertEquals(2, db.count("message"));
            catalog.deny("one");
            store.reconcile(catalog);
            assertEquals(0, db.count("message"));
            assertEquals(0, db.count("stream"));
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("other"))) {
            new ChatHistoryStore(db);
            assertEquals(0, db.count("room"));
        }
    }

    @Test public void redactionsEditsAndThreadCursorsSurviveRestart() throws Exception {
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatHistory history = catalog(3).histories.get("one");
            JSONObject edit = message(3);
            edit.getJSONObject("content").put("m.new_content", new JSONObject().put("msgtype", "m.text")
                    .put("body", "new version")).put("m.relates_to", new JSONObject()
                    .put("event_id", "$2").put("rel_type", "m.replace"));
            JSONObject thread = message(2).put("unsigned", new JSONObject().put("m.relations",
                    new JSONObject().put("m.thread", new JSONObject().put("count", 1))));
            history.ingest(new JSONArray().put(edit).put(thread).put(message(1)).put(message(0)), history.pending());
            store.savePage(history);
            history.suppress("$1");
            history.ingest(new JSONArray(), history.pending());
            store.savePage(history);
            db.read("SELECT body FROM message WHERE event='$1'", row -> {
                assertNull(row.text(0));
                return true;
            });
            db.read("SELECT body FROM message WHERE event='$2'", row -> {
                assertEquals("new version", row.text(0));
                return true;
            });
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatCatalog catalog = catalog(3);
            new ChatHistoryStore(db).restore(catalog, Long.MAX_VALUE);
            assertNull(catalog.histories.get("one").pending());
            ChatCache cache = catalog.snapshot();
            assertFalse(cache.index.ids.contains("$1"));
            assertEquals(1, cache.index.search(new ChatQuery("new version")).size());
            assertEquals(1, cache.index.search(new ChatQuery("has:thread")).size());
        }
    }

    private static ChatCache.Stored stored(ChatHistoryStore store, long floor) {
        return new ChatCache.Stored() {
            @Override public void read(String room, ChatQuery query,
                                       java.util.function.Predicate<ChatSearchIndex.Message> visitor) {
                store.older(floor + 1, room, query, visitor);
            }
            @Override public int count(String room) { return store.countOlder(floor, room); }
            @Override public long floor() { return floor; }
        };
    }

    @Test public void messagesBeyondMemoryStaySearchableAndEditable() throws Exception {
        final int size = 400;
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(size);
            ChatHistory room = catalog.histories.get("one");
            JSONArray events = new JSONArray();
            for (int i = size - 1; i >= 0; i--) events.put(message(i));
            room.ingest(events, room.pending());
            catalog.weight = room.weight;
            store.savePage(room);
            catalog.trim(60_000);
            assertTrue(catalog.weight <= 60_000);
            assertTrue(room.rows().size() < 100);
            assertEquals(size, db.count("message"));

            ChatCache cache = catalog.snapshot();
            cache.stored = stored(store, catalog.floor);
            assertEquals(size, cache.totalMessages(null));
            assertEquals(size, cache.totalMessages("one"));
            List<ChatSearchIndex.Match> hits = cache.search(new ChatQuery("message"), null, () -> false);
            assertEquals(size, hits.size());
            for (int i = 1; i < hits.size(); i++) {
                assertTrue(hits.get(i - 1).message.timestamp > hits.get(i).message.timestamp);
            }
            assertEquals(1, cache.search(new ChatQuery("MESSAGE from:one before:1971-01-01 \"message 7\""), "one",
                    () -> false).stream().filter(hit -> hit.message.id.equals("$7")).count());
            assertEquals(0, cache.search(new ChatQuery("message"), "other", () -> false).stream()
                    .filter(hit -> hit.message.id.equals("$7")).count());
            // Wildcards of the storage query are ordinary text to the user.
            assertEquals(0, cache.search(new ChatQuery("messag_"), null, () -> false).size());
            assertEquals(0, cache.search(new ChatQuery("%"), null, () -> false).size());

            // An edit whose original left memory must not blank the saved row.
            JSONObject edit = message(size);
            edit.getJSONObject("content").put("m.new_content", new JSONObject().put("msgtype", "m.text")
                    .put("body", "changed")).put("m.relates_to", new JSONObject()
                    .put("event_id", "$7").put("rel_type", "m.replace"));
            room.ingest(new JSONArray().put(edit), room.pending());
            store.savePage(room);
            db.read("SELECT body,sent FROM message WHERE event='$7'", row -> {
                assertEquals("changed", row.text(0));
                assertEquals(1007, row.number(1));
                return true;
            });
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatCatalog catalog = catalog(size);
            new ChatHistoryStore(db).restore(catalog, 60_000);
            assertTrue(catalog.floor > 1000);
            assertTrue(catalog.histories.get("one").rows().size() < 120);
            // Positions come from storage, so nothing is downloaded again.
            assertNull(catalog.histories.get("one").pending());
            long[] totals = ChatHistoryStore.totals(db);
            assertEquals(size, totals[0]);
            assertEquals(1, totals[1]);
            assertEquals(1000, totals[2]);
        }
    }

    @Test public void pagedReadVisitsEveryRowOnceEvenWhenTimesRepeat() throws Exception {
        final int size = 9001;
        try (HistoryTestDatabase db = new HistoryTestDatabase(file("me"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatHistory room = catalog(size - 1).histories.get("one");
            JSONArray events = new JSONArray();
            for (int i = size - 1; i >= 0; i--) events.put(message(i).put("origin_server_ts", 1000 + i / 7));
            room.ingest(events, room.pending());
            store.savePage(room);
            java.util.Set<String> seen = new java.util.HashSet<>();
            store.older(Long.MAX_VALUE, null, new ChatQuery("message"), row -> {
                assertTrue(seen.add(row.id));
                return true;
            });
            assertEquals(size, seen.size());
            int[] visits = {0};
            store.older(Long.MAX_VALUE, null, new ChatQuery("message"), row -> ++visits[0] < 10);
            assertEquals(10, visits[0]);
        }
    }

    @Test public void ageAndSizeLimitsDropOldCoverageAndAllowSessionReload() throws Exception {
        File path = file("me");
        long now = System.currentTimeMillis();
        long day = 86_400_000L;
        try (HistoryTestDatabase db = new HistoryTestDatabase(path)) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(9);
            ChatHistory room = catalog.histories.get("one");
            JSONArray events = new JSONArray();
            for (int i = 9; i >= 0; i--) {
                // seq 0..4 are 40+ days old; seq 5..9 are recent (last 5 days).
                long ts = i < 5 ? now - (45 - i) * day : now - (9 - i) * day;
                events.put(message(i).put("origin_server_ts", ts));
            }
            room.ingest(events, room.pending());
            store.savePage(room);
            assertEquals(10, db.count("message"));
            assertNull(room.pending());

            // Age limit of 30 days deletes seq 0..4 and removes their saved coverage.
            long kept = ChatStorage.prune(store, catalog, 0, 30 * day);
            assertTrue(kept > now - 31 * day);
            assertEquals(5, db.count("message"));
            // Saved ranges dropped seq 0..4, while this session still has them in memory.
            assertTrue(room.main.ranges().startsWith("5:9:"));
            assertNull(room.pending());

            // Size limit shrinks oldest remaining messages first.
            long cut = ChatStorage.prune(store, catalog, 1, 0);
            assertTrue(cut > 0);
            assertEquals(0, db.count("message"));
        }
        // On a fresh restart, the pruned messages are missing from storage so they can be loaded again,
        // and when reloaded with kept set, they stay in memory without being saved back to disk.
        try (HistoryTestDatabase db = new HistoryTestDatabase(path)) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(9);
            store.restore(catalog, Long.MAX_VALUE);
            ChatHistory room = catalog.histories.get("one");
            assertNotNull(room.pending());
            room.kept = now;
            JSONArray old = new JSONArray();
            for (int i = 9; i >= 0; i--) old.put(message(i).put("origin_server_ts", now - (10 - i) * day));
            room.ingest(old, room.pending());
            store.savePage(room);
            assertEquals(0, db.count("message"));
            assertEquals(10, catalog.snapshot().index.totalMessages());
        }
    }

    @Test public void oldSchemaMigratesSeqAndGoneColumnsAndCutsUnknownPositions() throws Exception {
        File path = new File(folder.getRoot(), "legacy.db");
        try (HistoryTestDatabase db = new HistoryTestDatabase(path)) {
            db.write("CREATE TABLE room(id INTEGER PRIMARY KEY, name TEXT UNIQUE, disabled INTEGER)");
            db.write("INSERT INTO room VALUES(1,'one',0)");
            db.write("CREATE TABLE message(r INTEGER, event TEXT, sender TEXT, sent INTEGER,"
                    + "body TEXT, media TEXT, url TEXT, w INTEGER, h INTEGER, root INTEGER, deleted INTEGER,"
                    + "edit TEXT, edited INTEGER, display TEXT, PRIMARY KEY(r,event)) WITHOUT ROWID");
            db.write("INSERT INTO message VALUES(1,'$1','peer',1001,'old',NULL,NULL,0,0,0,0,NULL,0,'Pat')");
            db.write("INSERT INTO message VALUES(1,'$2','peer',5000,'new',NULL,NULL,0,0,0,0,NULL,0,'Pat')");
            db.write("CREATE TABLE stream(r INTEGER, parent TEXT, head INTEGER, positions TEXT, PRIMARY KEY(r,parent)) WITHOUT ROWID");
            db.write("INSERT INTO stream VALUES(1,'',2,'0:2')");
            db.write("CREATE TABLE person(user TEXT PRIMARY KEY, name TEXT, seen INTEGER) WITHOUT ROWID");
            db.write("INSERT INTO person VALUES('t2_old','OldPat',100)");

            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = catalog(2);
            ChatRoomPages pages = new ChatRoomPages();
            store.directory(catalog.rooms, catalog.names, pages, System.currentTimeMillis());
            assertEquals("OldPat", catalog.names.get("t2_old"));
            assertFalse(catalog.names.deleted("t2_old"));
            store.restore(catalog, Long.MAX_VALUE);
            assertNull(catalog.histories.get("one").pending());

            // Deleting a pre-migration row (seq IS NULL) clears saved coverage so it can be reloaded.
            assertTrue(store.deleteBefore(catalog, 2000));
            assertEquals(1, db.count("message"));
            db.read("SELECT positions FROM stream WHERE r=1", row -> {
                assertEquals("", row.text(0));
                return true;
            });
        }
    }
}

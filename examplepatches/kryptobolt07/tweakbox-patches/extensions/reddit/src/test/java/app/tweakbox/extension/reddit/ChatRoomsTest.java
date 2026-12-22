package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static app.tweakbox.extension.reddit.ChatHistoryTest.*;
import static org.junit.Assert.*;

/** Inventory first, filters later. IDs and names here are synthetic. */
public class ChatRoomsTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    private static final Runnable NONE = () -> {};

    private static JSONObject typed(String id, String type, String membership) throws JSONException {
        JSONObject raw = room(id).put("membership", membership);
        raw.getJSONArray("state").getJSONObject(0).getJSONObject("content").put("type", type);
        return raw;
    }

    private static JSONObject bare(String id) throws JSONException { return new JSONObject().put("room_id", id); }

    private static ChatRooms.Local local(String id, String kind, ChatRooms.Status status, boolean hidden) {
        ChatRooms.Local row = new ChatRooms.Local(id);
        row.kind = kind;
        row.name = id;
        row.status = status;
        row.visibility = hidden ? 2 : 1;
        return row;
    }

    private static JSONObject page(String next, JSONObject... rooms) throws JSONException {
        JSONArray batch = new JSONArray();
        for (JSONObject room : rooms) batch.put(room);
        return new JSONObject().put("rooms", batch).put("next_batch", next == null ? "" : next);
    }

    private static ChatRooms.Status status(ChatCatalog catalog, String id) { return catalog.rooms.get(id).status; }

    /** The reported account: 1,895 rooms, of which only some reach the list and only some the native cache. */
    @Test public void unreadLimitsRoomsAndEveryResultCategoryTogether() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(typed("marked", "direct", "join"));
        catalog.add(typed("read", "direct", "join"));
        catalog.add(typed("hidden", "direct", "join").put("hidden", true));
        List<ChatPeople.Member> rooms = catalog.rooms.members();
        Set<String> unread = new java.util.HashSet<>(Arrays.asList("marked", "hidden"));
        ChatQuery.FilterSpec spec = ChatQuery.FilterSpec.EMPTY.withKind(ChatRoomFilter.UNREAD);
        assertEquals(2, ChatRoomFilter.filter(rooms, spec.kinds, unread).size());
        spec = spec.withKind("type.DIRECT").withKind("status.JOINED");
        ChatSelections scope = ChatRoomFilter.scope(rooms, spec, unread);
        assertEquals(Collections.singleton("marked"), scope.ids());
        ChatQuery query = new ChatQuery("", spec.withRooms(scope), ChatQuery.ScopeKind.GLOBAL, null, null);
        List<ChatSearchIndex.Message> posts = new ArrayList<>();
        for (ChatPeople.Member room : rooms) {
            assertEquals(room.id.equals("marked"), query.reaches(room, "me", new ChatNames()));
            posts.add(new ChatSearchIndex.Message(room.id, "s", "Sam", 5, "beach.jpg", null,
                    room.id, "Room", "image", "", 20, 40, false));
            posts.add(new ChatSearchIndex.Message(room.id + "link", "s", "Sam", 9, "https://example.org", null,
                    room.id, "Room", "", "", 0, 0, false));
        }
        ChatSearchIndex index = new ChatSearchIndex(posts, "me");
        assertEquals(2, index.search(query).size());
        assertEquals("marked", index.search(query, ChatSearchIndex.Category.MEDIA).get(0).message.roomId);
        assertEquals("marked", index.search(query, ChatSearchIndex.Category.LINKS).get(0).message.roomId);
        ChatSelections none = ChatRoomFilter.scope(rooms, spec.withInRoom("read", "Read"), unread);
        assertTrue(index.search(new ChatQuery("", spec.withRooms(none), ChatQuery.ScopeKind.GLOBAL, null, null)).isEmpty());
        assertEquals(2, ChatRoomFilter.filter(rooms, spec.withKind(ChatRoomFilter.UNREAD).kinds, unread).size());
    }

    @Test public void everyReportedRoomIsExplainedAndOnlyJoinedRoomsAreReadable() throws Exception {
        List<JSONObject> server = new ArrayList<>();
        List<ChatRooms.Local> sdk = new ArrayList<>();
        JSONArray map = new JSONArray();
        for (int i = 0; i < 1856; i++) {
            String id = "!direct" + i;
            boolean hidden = i % 40 == 0;
            if (i < 1750) server.add(typed(id, "direct", "join"));
            if (i % 2 == 0 || i >= 1750) sdk.add(local(id, "direct", ChatRooms.Status.JOINED, hidden));
        }
        for (int i = 0; i < 18; i++) server.add(typed("!mod" + i, "reddit_modmail", "join"));
        for (int i = 0; i < 3; i++) sdk.add(local("!request" + i, "direct", ChatRooms.Status.REQUEST, false));
        for (int i = 0; i < 14; i++) map.put("!left" + i);
        for (int i = 0; i < 4; i++) server.add(typed("!modleft" + i, "reddit_modmail", "leave"));

        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.rooms.sdk(sdk);
        catalog.rooms.mapped(new JSONObject().put("@t2_peer:reddit.com", map));
        ChatRoomPages pages = new ChatRoomPages();
        int[] requests = {0};
        pages.collect(catalog, cursor -> {
            requests[0]++;
            int from = cursor == null ? 0 : Integer.parseInt(cursor);
            int to = Math.min(server.size(), from + 200);
            // Servers may repeat a boundary row on the next page.
            return page(to == server.size() ? null : "" + to,
                    server.subList(Math.max(0, from - 1), to).toArray(new JSONObject[0]));
        }, NONE);

        ChatRooms.Report counts = catalog.rooms.report(pages.complete);
        assertEquals(1895, counts.total);
        assertEquals(1895, counts.displayed);
        assertEquals(1895, catalog.snapshot().rooms.size());
        assertEquals(0, counts.unexplained());
        assertEquals(9, requests[0]);
        assertEquals(counts.rows, counts.listed + counts.repeats);
        assertEquals(8, counts.repeats);
        assertEquals(1873, counts.type(ChatRooms.Type.DIRECT));
        assertEquals(22, counts.type(ChatRooms.Type.MODMAIL));
        assertEquals(1874, counts.status(ChatRooms.Status.JOINED));
        assertEquals(1874, counts.readable);
        assertEquals(3, counts.status(ChatRooms.Status.REQUEST));
        assertEquals(4, counts.status(ChatRooms.Status.LEFT));
        // The contact map proves the chat existed, not that the account left it.
        assertEquals(14, counts.mappedOnly);
        assertEquals(14, counts.status(ChatRooms.Status.UNKNOWN));
        assertTrue(counts.hidden > 0);
        catalog.seedRooms();
        assertEquals(1874, catalog.histories.size());
        assertFalse(counts.toString().contains("!"));
    }

    @Test public void missingFieldsNeverEraseAndTypesStayIndependentOfAccess() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(typed("a", "direct", "join"));
        catalog.add(bare("a"));
        ChatPeople.Member a = catalog.rooms.get("a").member();
        assertEquals("a", a.name);
        assertEquals(ChatRooms.Type.DIRECT, a.type);
        assertTrue(a.readable);

        catalog.add(bare("ghost"));
        ChatPeople.Member ghost = catalog.rooms.get("ghost").member();
        assertEquals("Unnamed chat", ghost.name);
        assertEquals(ChatRooms.Status.UNKNOWN, ghost.status);
        assertFalse(ghost.readable);

        catalog.add(typed("new", "hologram", "join"));
        assertEquals(ChatRooms.Type.UNKNOWN, catalog.rooms.get("new").type());
        assertEquals("hologram", catalog.rooms.get("new").kind);
        assertTrue(catalog.rooms.readable("new"));

        JSONObject invite = bare("invite").put("membership", "invite").put("invite_state",
                new JSONObject().put("events", room("Pat").getJSONArray("state")));
        catalog.add(invite);
        assertEquals("Pat", catalog.rooms.get("invite").name);
        assertEquals(ChatRooms.Status.REQUEST, status(catalog, "invite"));
        assertEquals(4, catalog.snapshot().rooms.size());
        assertNull(catalog.histories.get("invite"));
    }

    @Test public void conflictsHideMessagesAndStaleCacheDoesNotUndoTheServer() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        JSONObject disagree = typed("one", "direct", "join");
        disagree.getJSONArray("state").put(new JSONObject().put("type", "m.room.member").put("state_key", "me")
                .put("content", new JSONObject().put("membership", "leave")));
        catalog.add(disagree);
        assertEquals(ChatRooms.Status.LEFT, status(catalog, "one"));

        ChatRooms.Local joined = local("two", "direct", ChatRooms.Status.JOINED, false);
        catalog.rooms.sdk(Collections.singletonList(joined));
        assertTrue(catalog.rooms.readable("two"));
        catalog.add(typed("two", "direct", "leave"));
        assertTrue(catalog.rooms.lost("two"));
        // Unchanged native row: older evidence. It must not restore access.
        catalog.rooms.sdk(Collections.singletonList(joined));
        assertFalse(catalog.rooms.readable("two"));
        // Reddit drops inactive rooms. The row and its status survive.
        catalog.rooms.sdk(Collections.emptyList());
        assertEquals(ChatRooms.Status.LEFT, status(catalog, "two"));
        // A row that returns is a change, so a rejoined chat opens up again.
        catalog.rooms.sdk(Collections.singletonList(joined));
        assertTrue(catalog.rooms.readable("two"));
        // A departure reported by native sync applies without asking the server.
        catalog.rooms.sdk(Collections.singletonList(local("two", "direct", ChatRooms.Status.LEFT, false)));
        assertTrue(catalog.rooms.lost("two"));
    }

    @Test public void temporaryPreviewsAreCountedButNotListed() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.rooms.sdk(Arrays.asList(local("peek", "community", ChatRooms.Status.PREVIEW, false),
                local("self", "direct", ChatRooms.Status.JOINED, false)));
        ChatRooms.Report counts = catalog.rooms.report(true);
        assertEquals(2, counts.total);
        assertEquals(1, counts.displayed);
        assertEquals(0, counts.unexplained());
        assertEquals(1, catalog.rooms.members().size());
    }

    @Test public void restartResumesSavedPageThenReopensWithoutRequests() throws Exception {
        File file = new File(folder.getRoot(), "account.db");
        List<String> calls = new ArrayList<>();
        ChatRoomPages.Source source = cursor -> {
            calls.add(cursor);
            if (cursor == null) return page("p2", typed("a", "direct", "join"), typed("gone", "direct", "leave"));
            if (calls.size() == 2) throw new IOException();
            return page(null, typed("b", "reddit_modmail", "join"));
        };
        try (HistoryTestDatabase db = new HistoryTestDatabase(file)) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = new ChatCatalog(empty("me"));
            ChatRoomPages pages = new ChatRoomPages();
            assertThrows(IOException.class, () -> pages.collect(catalog, source,
                    () -> store.saveDirectory(catalog.rooms, catalog.names, pages)));
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file)) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = new ChatCatalog(empty("me"));
            ChatRoomPages pages = new ChatRoomPages();
            store.directory(catalog.rooms, catalog.names, pages, System.currentTimeMillis());
            assertEquals(2, catalog.snapshot().rooms.size());
            catalog.pins(new JSONObject().put("rooms", new JSONArray().put("a")));
            pages.collect(catalog, source, () -> store.saveDirectory(catalog.rooms, catalog.names, pages));
            assertEquals(Arrays.asList(null, "p2", "p2"), calls);
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file)) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = new ChatCatalog(empty("me"));
            ChatRoomPages pages = new ChatRoomPages();
            long now = System.currentTimeMillis();
            store.directory(catalog.rooms, catalog.names, pages, now);
            assertTrue(pages.complete);
            pages.collect(catalog, cursor -> { throw new AssertionError(); }, NONE);
            assertEquals(3, catalog.snapshot().rooms.size());
            assertEquals(ChatRooms.Status.LEFT, status(catalog, "gone"));
            assertEquals(ChatRooms.Type.MODMAIL, catalog.rooms.get("b").type());
            assertEquals(3, catalog.rooms.report(true).listed);
            assertTrue(catalog.rooms.changed().isEmpty());
            // Old, or written by a clock that has since moved back.
            for (long when : new long[]{now + ChatRoomPages.KEEP_MS + 60_000, now - ChatRoomPages.KEEP_MS}) {
                ChatRoomPages later = new ChatRoomPages();
                store.directory(new ChatRooms(), new ChatNames(), later, when);
                assertFalse(later.complete);
            }
        }
    }

    @Test public void earlierStorageFileKeepsMessagesAndTraversesOnce() throws Exception {
        File file = new File(folder.getRoot(), "dev5.db");
        try (HistoryTestDatabase db = new HistoryTestDatabase(file)) {
            db.write("CREATE TABLE metadata(version INTEGER PRIMARY KEY, refreshed INTEGER)");
            db.write("INSERT INTO metadata VALUES(1,?)", System.currentTimeMillis());
            db.write("CREATE TABLE room(id INTEGER PRIMARY KEY, name TEXT UNIQUE, disabled INTEGER)");
            db.write("INSERT INTO room VALUES(1,'a',0)");
            db.write("CREATE TABLE message(r INTEGER, event TEXT, sender TEXT, sent INTEGER,"
                    + "body TEXT, media TEXT, url TEXT, w INTEGER, h INTEGER, root INTEGER, deleted INTEGER,"
                    + "edit TEXT, edited INTEGER, display TEXT, PRIMARY KEY(r,event)) WITHOUT ROWID");
            db.write("INSERT INTO message VALUES(1,'$9','peer',1009,'kept',NULL,NULL,0,0,0,0,NULL,0,'Pat')");
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = new ChatCatalog(empty("me"));
            ChatRoomPages pages = new ChatRoomPages();
            store.directory(catalog.rooms, catalog.names, pages, System.currentTimeMillis());
            assertFalse(pages.resting());
            catalog.add(room("a"));
            store.restore(catalog, Long.MAX_VALUE);
            store.saveDirectory(catalog.rooms, catalog.names, pages);
            assertEquals(1, catalog.snapshot().index.search(new ChatQuery("kept")).size());
            assertEquals(1, db.count("room"));
            assertEquals(1, db.count("directory"));
        }
    }

    @Test public void leavingPurgesMessagesButKeepsTheRoom() throws Exception {
        try (HistoryTestDatabase db = new HistoryTestDatabase(new File(folder.getRoot(), "leave.db"))) {
            ChatHistoryStore store = new ChatHistoryStore(db);
            ChatCatalog catalog = new ChatCatalog(empty("me"));
            catalog.add(room("one").put("chunk", new JSONArray().put(message(3)).put(message(2))));
            catalog.add(room("two").put("chunk", new JSONArray().put(message(5))));
            store.saveAll(catalog);
            store.saveDirectory(catalog.rooms, catalog.names, new ChatRoomPages());
            assertEquals(3, db.count("message"));
            // Missing from the next traversal is not evidence of anything.
            catalog.rooms.begin();
            store.reconcile(catalog);
            assertEquals(3, db.count("message"));
            catalog.add(typed("one", "direct", "ban"));
            store.reconcile(catalog);
            assertEquals(1, db.count("message"));
            assertEquals(1, db.count("stream"));
            assertEquals(2, catalog.snapshot().rooms.size());
            assertEquals(1, catalog.snapshot().index.totalMessages());
        }
    }

    @Test public void expiredCursorRestartsOnceAndEmptyPagesStop() throws Exception {
        long now = System.currentTimeMillis();
        ChatRoomPages pages = new ChatRoomPages();
        pages.restore("old", now + 1000, true, now);
        List<String> calls = new ArrayList<>();
        pages.collect(new ChatCatalog(empty("me")), cursor -> {
            calls.add(cursor);
            if ("old".equals(cursor)) throw new ChatDirectoryClient.Failure(400, 0);
            return page(null, room("a"));
        }, NONE);
        assertEquals(Arrays.asList("old", null), calls);

        ChatRoomPages idle = new ChatRoomPages();
        int[] requests = {0};
        ChatRoomPages.Source endless = cursor -> page("next" + requests[0]++);
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        assertThrows(IOException.class, () -> idle.collect(catalog, endless, NONE));
        assertThrows(IOException.class, () -> idle.collect(catalog, endless, NONE));
        assertEquals(3, requests[0]);
        assertTrue(idle.partial() && idle.resting());
    }

    @Test public void unknownRoomsAreResolvedOnceAndCommunitiesNeedSelection() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.rooms.mapped(new JSONObject().put("peer", new JSONArray().put("x").put("y").put("z")));
        Set<String> all = Collections.emptySet();
        assertEquals(Arrays.asList("x", "y"), catalog.unresolved(all, 2));
        assertEquals(Collections.singletonList("z"), catalog.unresolved(Collections.singleton("z"), 2));
        JSONObject own = new JSONObject().put("state", room("x").getJSONArray("state").put(new JSONObject()
                .put("type", "m.room.member").put("state_key", "me")
                .put("content", new JSONObject().put("membership", "join"))));
        catalog.resolve("x", own);
        assertTrue(catalog.rooms.readable("x"));
        catalog.resolve("y", new JSONObject().put("state", new JSONArray()));
        assertFalse(catalog.rooms.readable("y"));
        catalog.deny("z");
        assertTrue(catalog.unresolved(all, 9).isEmpty());
        assertThrows(IOException.class, () -> catalog.resolve("x", new JSONObject().put("room_id", "other")));

        catalog.add(typed("big", "community", "join").put("last_seq_id", 900));
        ChatHistory.Step step = catalog.next(Collections.singleton("big"),
                ChatHistoryCursor.Window.ALL, Collections.emptySet());
        assertNotNull(step);
        assertEquals("big", step.history.state.room.id);
        assertNull(catalog.next(Collections.singleton("big"),
                ChatHistoryCursor.Window.ALL, Collections.singleton("big")));
    }

    @Test public void typeAndStatusFiltersCombineAndNeverWidenToEveryChat() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(typed("d", "direct", "join"));
        catalog.add(typed("h", "direct", "join").put("hidden", true));
        catalog.add(typed("m", "reddit_modmail", "join"));
        catalog.add(typed("q", "reddit_modmail", "leave"));
        List<ChatPeople.Member> rooms = catalog.rooms.members();
        ChatQuery.FilterSpec spec = ChatQuery.FilterSpec.EMPTY.withKind("type.DIRECT").withKind("type.MODMAIL")
                .withKind("status.HIDDEN").withKind("status.LEFT");
        assertEquals(2, ChatRoomFilter.filter(rooms, spec.kinds).size());
        assertFalse(spec.hasMessageConstraint());
        assertEquals(1, spec.activeCount());
        assertEquals(1, ChatRoomFilter.filter(rooms, ChatSelections.of(
                Arrays.asList("type.DIRECT", "status.JOINED"))).size());
        ChatSelections none = ChatRoomFilter.scope(rooms, spec.withInRoom("d", "d"));
        assertFalse(none.ids().isEmpty());
        assertFalse(none.contains("d"));
        assertTrue(ChatRoomFilter.scope(rooms, ChatQuery.FilterSpec.EMPTY).ids().isEmpty());
        assertFalse(catalog.rooms.get("q").member().openable());
        assertTrue(catalog.rooms.get("h").member().openable());
    }

    @Test public void hiddenMessagesAnswerASearchButNotTheOpeningScreen() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(typed("h", "direct", "join").put("hidden", true)
                .put("chunk", new JSONArray().put(message(7))));
        ChatCache cache = catalog.snapshot();
        cache.prepareBrowse();
        assertTrue(cache.browse.messages.isEmpty());
        assertEquals(1, cache.index.search(new ChatQuery("message 7")).size());
    }

    @Test public void jsonNullNextBatchCompletesDirectoryTraversalImmediately() throws Exception {
        ChatRoomPages pages = new ChatRoomPages();
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        int[] requests = {0};
        pages.collect(catalog, cursor -> {
            requests[0]++;
            return new JSONObject()
                    .put("rooms", new JSONArray().put(typed("!last", "direct", "join")))
                    .put("next_batch", JSONObject.NULL);
        }, NONE);
        assertEquals(1, requests[0]);
        assertTrue(pages.complete);
        assertTrue(pages.resting());
        assertNull(pages.cursor());
    }
}

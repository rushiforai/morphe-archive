package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ChatHistoryTest {
    static ChatCache empty(String owner) {
        return new ChatCache(Collections.emptyList(), Collections.emptyMap(),
                new ChatSearchIndex(Collections.emptyList(), owner), Collections.emptySet(),
                Collections.emptyList(), Collections.emptyMap(), false, true, owner, Collections.emptySet());
    }

    static JSONObject room(String id) throws JSONException {
        JSONArray state = new JSONArray()
                .put(new JSONObject().put("type", "com.reddit.chat.type")
                        .put("content", new JSONObject().put("type", "direct")))
                .put(new JSONObject().put("type", "m.room.member").put("state_key", "peer")
                        .put("content", new JSONObject().put("membership", "join").put("displayname", id)
                                .put("avatar_url", "mxc://chat/" + id)));
        return new JSONObject().put("room_id", id).put("membership", "join").put("state", state);
    }

    static ChatRoomState state(String id) throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(room(id));
        return catalog.histories.get(id).state;
    }

    static JSONObject message(int seq) throws JSONException {
        return new JSONObject().put("event_id", "$" + seq).put("type", "m.room.message")
                .put("seq_id", "r.s" + seq).put("sender", "peer").put("origin_server_ts", 1000 + seq)
                .put("content", new JSONObject().put("msgtype", "m.text").put("body", "message " + seq));
    }

    @Test public void traverseOnceResumeAtFailedPageAndKeepEveryRoom() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        ChatRoomPages pages = new ChatRoomPages();
        JSONObject first = new JSONObject().put("rooms", new JSONArray().put(room("a"))
                .put(room("hidden").put("hidden", true))).put("next_batch", "after-a");
        JSONObject last = new JSONObject().put("rooms", new JSONArray().put(room("a")).put(room("b"))
                .put(room("invite").put("membership", "invite")));
        List<String> calls = new ArrayList<>();
        ChatRoomPages.Source source = cursor -> {
            calls.add(cursor);
            if (calls.size() == 2) throw new IOException();
            return cursor == null ? first : last;
        };
        assertThrows(IOException.class, () -> pages.collect(catalog, source, () -> {}));
        pages.collect(catalog, source, () -> {});
        pages.collect(catalog, source, () -> {});
        assertEquals(Arrays.asList(null, "after-a", "after-a"), calls);
        catalog.pins(new JSONObject().put("rooms", new JSONArray().put("hidden").put("b").put("b")));
        ChatCache snapshot = catalog.snapshot();
        assertEquals(4, snapshot.rooms.size());
        assertEquals("hidden", snapshot.rooms.get(0).id);
        assertTrue(snapshot.rooms.get(0).pinned && snapshot.rooms.get(0).hidden);
        assertEquals("b", snapshot.rooms.get(1).id);
        assertEquals("mxc://chat/b", snapshot.rooms.get(1).avatar);
        assertFalse(snapshot.rooms.get(2).pinned);
        assertEquals(ChatRooms.Status.REQUEST, snapshot.roomById.get("invite").status);
        // A request is listed, but nothing may read its messages.
        assertFalse(catalog.histories.containsKey("invite"));
        assertTrue(catalog.histories.containsKey("hidden"));
    }

    @Test public void cyclicRoomCursorDoesNotLoopOrRetryCompletedPages() throws Exception {
        ChatRoomPages pages = new ChatRoomPages();
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        JSONObject same = new JSONObject().put("rooms", new JSONArray()).put("next_batch", "same");
        List<String> calls = new ArrayList<>();
        ChatRoomPages.Source source = cursor -> { calls.add(cursor); return same; };
        assertThrows(IOException.class, () -> pages.collect(catalog, source, () -> {}));
        assertThrows(IOException.class, () -> pages.collect(catalog, source, () -> {}));
        assertEquals(Arrays.asList(null, "same"), calls);
    }

    @Test public void boundedRequestsSkipSeparateKnownSpansAndStopAtEnd() throws Exception {
        ChatHistoryCursor cursor = new ChatHistoryCursor(null);
        cursor.head(100);
        for (int i = 0; i <= 100; i++) if (i <= 60 || i == 70 || i >= 81) cursor.observe(i);
        assertTrue(cursor.parameters().endsWith("before=20&seq=80"));
        for (int i = 76; i <= 80; i++) cursor.observe(i);
        assertTrue(cursor.parameters().endsWith("before=15&seq=75"));
        JSONArray events = new JSONArray();
        for (int i = 75; i >= 71; i--) events.put(message(i));
        cursor.advance(events);
        assertTrue(cursor.parameters().endsWith("before=9&seq=69"));
        assertThrows(IOException.class, () -> cursor.advance(events));
        assertTrue(cursor.parameters().endsWith("before=9&seq=69"));
        cursor.advance(new JSONArray().put(message(61)));
        assertTrue(cursor.done());
        assertThrows(IOException.class, cursor::parameters);
    }

    @Test public void sharedResultsPreservePinsRedactionsEditsAndThreadStreams() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        JSONObject raw = room("one");
        raw.getJSONArray("state").put(new JSONObject().put("type", "m.room.pinned_events")
                .put("content", new JSONObject().put("pinned", new JSONArray().put("$9"))));
        JSONObject root = message(9).put("unsigned", new JSONObject().put("m.relations",
                new JSONObject().put("m.thread", new JSONObject().put("count", 1))));
        catalog.add(raw.put("chunk", new JSONArray().put(root).put(message(10))));
        ChatHistory history = catalog.histories.get("one");
        assertTrue(history.pending().parameters().endsWith("seq=8"));
        JSONObject edit = message(8);
        edit.getJSONObject("content").put("m.new_content", new JSONObject().put("msgtype", "m.text")
                .put("body", "replacement")).put("m.relates_to", new JSONObject()
                .put("event_id", "$7").put("rel_type", "m.replace"));
        JSONObject deletion = new JSONObject().put("type", "m.room.redaction").put("redacts", "$6").put("seq_id", 5);
        history.ingest(new JSONArray().put(edit).put(message(7)).put(deletion).put(message(6))
                .put(message(6)).put(message(0)), history.pending());
        assertTrue(history.pending().parameters().endsWith("parent=r.s9"));
        history.ingest(new JSONArray(), history.pending());
        assertNull(history.pending());
        ChatCache shared = catalog.snapshot();
        shared.prepareBrowse();
        assertEquals(4, shared.browse.messages.size());
        assertEquals(1, shared.browse.pins.size());
        assertTrue(shared.browse.pins.get(0).message.threadRoot);
        ChatCache local = empty("me");
        ChatCache merged = ChatCatalog.overlay(local, shared, "one");
        assertEquals(shared.index.ids, merged.index.ids);
        assertEquals(1, merged.index.search(new ChatQuery("replacement")).size());
        assertFalse(merged.index.ids.contains("$6"));
        assertEquals(0, ChatCatalog.overlay(empty("other"), shared, "one").index.totalMessages());
    }

    @Test public void rejectsWrongRoomAndInvalidCursorWithoutAdvancing() throws Exception {
        ChatHistory history = new ChatHistory(state("one"));
        history.main.head(40);
        JSONArray wrong = new JSONArray().put(message(38).put("room_id", "two"));
        assertThrows(IOException.class, () -> history.ingest(wrong, history.main));
        assertTrue(history.main.parameters().endsWith("seq=40"));
        assertEquals(-1, ChatHistoryCursor.sequence("broken"));
        assertEquals(42, ChatHistoryCursor.sequence("x.t3.s42"));
    }

    @Test public void newestFrontierFirstAndStoppingAtSettled() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(room("older").put("last_seq_id", 10)
                .put("chunk", new JSONArray().put(message(10).put("origin_server_ts", 2000))));
        catalog.add(room("newer").put("last_seq_id", 20)
                .put("chunk", new JSONArray().put(message(20).put("origin_server_ts", 5000))));
        catalog.add(room("unknown").put("last_seq_id", 5));

        java.util.Set<String> all = new java.util.HashSet<>(Arrays.asList("older", "newer", "unknown"));
        // A room with unknown activity time is checked first so it cannot hide a recent match.
        ChatHistory.Step first = catalog.next(all, ChatHistoryCursor.Window.ALL, Collections.emptySet());
        assertEquals("unknown", first.history.state.room.id);
        assertEquals(Long.MAX_VALUE, first.page.time);
        first.history.ingest(new JSONArray().put(message(5).put("origin_server_ts", 1000))
                .put(message(0).put("origin_server_ts", 900)), first.cursor);

        // Next comes "newer" (frontier 5000) ahead of "older" (frontier 2000).
        ChatHistory.Step second = catalog.next(all, ChatHistoryCursor.Window.ALL, Collections.emptySet());
        assertEquals("newer", second.history.state.room.id);
        assertEquals(5000, second.page.time);
        second.history.ingest(new JSONArray().put(message(19).put("origin_server_ts", 1500)), second.cursor);

        // Now "older" (2000) is ahead of "newer" (1500), and both are below a settled threshold of 2500.
        ChatHistory.Step third = catalog.next(all, ChatHistoryCursor.Window.ALL, Collections.emptySet());
        assertEquals("older", third.history.state.room.id);
        assertEquals(2000, third.page.time);
        assertTrue(third.page.time <= 2500);
    }

    @Test public void dateSeekingHalvesLargeGapAndSkipsShortcutsWhenUnordered() throws Exception {
        ChatHistoryCursor cursor = new ChatHistoryCursor(null);
        cursor.head(1000);
        // Active at 10000, searching before 2000 over a gap of 1001 (> 2*PAGE): halves the gap first.
        ChatHistoryCursor.Window before = new ChatHistoryCursor.Window(500, 2000);
        ChatHistoryCursor.Page probe = cursor.next(before, 10000);
        assertNotNull(probe);
        assertEquals(500, probe.position);
        assertEquals(2000, probe.time);

        // Probe lands at ts 4000..4500 (still >= until=2000): cursor jumps below 401..500 and halves again.
        cursor.parameters(probe);
        cursor.advance(new JSONArray()
                .put(message(500).put("origin_server_ts", 4500))
                .put(message(401).put("origin_server_ts", 4000)));
        ChatHistoryCursor.Page second = cursor.next(before, 10000);
        assertNotNull(second);
        assertEquals(200, second.position);

        // An empty window never requests anything.
        assertNull(cursor.next(new ChatHistoryCursor.Window(5000, 2000), 10000));

        // When timestamps move backwards beyond clock skew, date shortcuts turn off.
        ChatHistoryCursor skewed = new ChatHistoryCursor(null);
        skewed.head(500);
        skewed.parameters(skewed.next(ChatHistoryCursor.Window.ALL, 10000));
        skewed.advance(new JSONArray()
                .put(message(500).put("origin_server_ts", 1000))
                .put(message(499).put("origin_server_ts", 200_000)));
        ChatHistoryCursor.Page fallback = skewed.next(new ChatHistoryCursor.Window(0, 500), 10000);
        assertNotNull(fallback);
        assertEquals(498, fallback.position);
    }

    /** A people filter must not download groups that these people were never in. */
    @Test public void knownMembersRuleOutGroups() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("@t2_me:reddit.com"));
        for (String id : new String[]{"r-with", "r-without", "r-unknown"}) {
            catalog.add(new JSONObject().put("room_id", id).put("membership", "join").put("state", new JSONArray()
                    .put(new JSONObject().put("type", "com.reddit.chat.type")
                            .put("content", new JSONObject().put("type", "private_group")))
                    .put(new JSONObject().put("type", "m.room.name")
                            .put("content", new JSONObject().put("name", "Team")))));
        }
        catalog.names.offer("@t2_me:reddit.com", "me", ChatNames.LIVE);
        catalog.people("r-with", members("@t2_alice:reddit.com", "leave"));
        catalog.people("r-without", members("@t2_bob:reddit.com", "join"));
        java.util.Set<String> all = new java.util.HashSet<>(Arrays.asList("r-with", "r-without", "r-unknown"));

        ChatQuery alice = new ChatQuery("", ChatQuery.FilterSpec.EMPTY.withFrom("@t2_alice:reddit.com", "Alice"),
                ChatQuery.ScopeKind.GLOBAL, null, null);
        assertTrue(alice.bySender("@t2_me:reddit.com"));
        assertEquals(new java.util.HashSet<>(Arrays.asList("r-with", "r-unknown")), catalog.within(all, alice));
        assertEquals(new java.util.HashSet<>(Arrays.asList("r-with", "r-unknown")),
                catalog.within(all, new ChatQuery("from:alice")));
        assertEquals(all, catalog.within(all, new ChatQuery("-from:alice hello")));
        assertFalse(new ChatQuery("hello").bySender("@t2_me:reddit.com"));

        ChatQuery me = new ChatQuery("", ChatQuery.FilterSpec.EMPTY.withFrom("@t2_me:reddit.com", "Me"),
                ChatQuery.ScopeKind.GLOBAL, null, null);
        assertFalse(me.bySender("@t2_me:reddit.com"));
        assertEquals(all, catalog.within(all, me));
        assertEquals("A member list must not rename the group", "Team",
                catalog.snapshot().roomById.get("r-without").name);

        // A message proves that someone joined after the list was read.
        catalog.rooms.counterpart("r-without", "@t2_alice:reddit.com");
        assertEquals(all, catalog.within(all, alice));
    }

    private static JSONObject members(String user, String membership) throws Exception {
        return new JSONObject().put("chunk", new JSONArray().put(new JSONObject().put("type", "m.room.member")
                .put("state_key", user).put("sender", user).put("content", new JSONObject()
                        .put("membership", membership).put("displayname", user.substring(4, user.indexOf(':'))))));
    }

    @Test public void queryReachesAndWindowNarrowCandidateChats() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        JSONObject alice = room("r-alice");
        alice.getJSONArray("state").getJSONObject(1).put("state_key", "@t2_alice:reddit.com")
                .getJSONObject("content").put("displayname", "Alice");
        JSONObject bob = room("r-bob");
        bob.getJSONArray("state").getJSONObject(1).put("state_key", "@t2_bob:reddit.com")
                .getJSONObject("content").put("displayname", "Bob");
        JSONObject group = new JSONObject().put("room_id", "r-group").put("membership", "join")
                .put("state", new JSONArray()
                        .put(new JSONObject().put("type", "com.reddit.chat.type")
                                .put("content", new JSONObject().put("type", "private_group")))
                        .put(new JSONObject().put("type", "m.room.name")
                                .put("content", new JSONObject().put("name", "Team"))));
        catalog.add(alice);
        catalog.add(bob);
        catalog.add(group);
        catalog.names.offer("me", "Me", ChatNames.LIVE);
        ChatCache cache = catalog.snapshot();
        ChatPeople.Member mAlice = cache.roomById.get("r-alice");
        ChatPeople.Member mBob = cache.roomById.get("r-bob");
        ChatPeople.Member mGroup = cache.roomById.get("r-group");

        ChatQuery fromAlice = new ChatQuery("from:alice");
        assertTrue(fromAlice.reaches(mAlice, "me", cache.names));
        assertFalse(fromAlice.reaches(mBob, "me", cache.names));
        assertTrue(fromAlice.reaches(mGroup, "me", cache.names));

        ChatQuery either = new ChatQuery("from:alice OR from:bob");
        assertTrue(either.reaches(mAlice, "me", cache.names));
        assertTrue(either.reaches(mBob, "me", cache.names));

        ChatQuery inTeam = new ChatQuery("in:team");
        assertFalse(inTeam.reaches(mAlice, "me", cache.names));
        assertTrue(inTeam.reaches(mGroup, "me", cache.names));

        ChatHistoryCursor.Window bounded = new ChatQuery("after:2025-01-01 before:2025-02-01").window();
        assertTrue(bounded.from > 0 && bounded.until > bounded.from && bounded.until < Long.MAX_VALUE);
        ChatHistoryCursor.Window widened = new ChatQuery("before:2025-01-01 OR after:2025-06-01").window();
        assertEquals(0, widened.from);
        assertEquals(Long.MAX_VALUE, widened.until);

        // Snapshot frontiers reflect unread gaps accurately against query windows.
        ChatCatalog unreadCat = new ChatCatalog(empty("me"));
        unreadCat.add(room("r-gap").put("last_seq_id", 10)
                .put("chunk", new JSONArray().put(message(10).put("origin_server_ts", 5000))));
        ChatCache unreadCache = unreadCat.snapshot();
        java.util.Set<String> onlyGap = Collections.singleton("r-gap");
        assertTrue(unreadCache.hasUnread(onlyGap, ChatHistoryCursor.Window.ALL));
        assertTrue(unreadCache.hasUnread(onlyGap, new ChatHistoryCursor.Window(1000, 6000)));
        assertFalse(unreadCache.hasUnread(onlyGap, new ChatHistoryCursor.Window(6000, 9000)));
        assertFalse(unreadCache.hasUnread(onlyGap, new ChatHistoryCursor.Window(9000, 1000)));
    }

    private static ChatHistory cached(ChatNativeCoverage coverage, long active) throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(room("one"));
        ChatHistory history = catalog.histories.get("one");
        coverage.apply(history, active);
        return history;
    }

    private static JSONObject replies(long last) throws JSONException {
        return new JSONObject().put("m.relations", new JSONObject().put("m.thread", new JSONObject()
                .put("count", 1).put("latest_event", new JSONObject().put("origin_server_ts", last))));
    }

    @Test public void cachedEventsThatAreNotMessagesLeaveNoHoles() throws Exception {
        ChatNativeCoverage coverage = new ChatNativeCoverage();
        // Every position has an event, whatever its type. The chat was created at position 3.
        for (int i = 3; i <= 400; i++) coverage.add("one", "", i, 1000 + i);
        coverage.begin("one", 3);
        ChatHistory history = cached(coverage, 1400);
        assertNull(history.pending());
        assertNull(history.missing(1400));

        // Activity after the newest cached event means that the end is not known yet.
        assertNotNull(cached(coverage, 9000).pending());
    }

    @Test public void onlyWhatTheCacheLacksIsRequestedAndReported() throws Exception {
        ChatNativeCoverage coverage = new ChatNativeCoverage();
        for (int i = 300; i <= 400; i++) coverage.add("one", "", i, 1000 + i);
        ChatHistory history = cached(coverage, 1400);
        ChatHistory.Step step = history.next(ChatHistoryCursor.Window.ALL, 1400);
        assertEquals(299, step.page.position);
        // The search stands at the oldest cached event, not at the latest activity.
        assertEquals(1300, step.page.time);
        assertNull(history.next(new ChatHistoryCursor.Window(1350, 1400), 1400));
    }

    @Test public void scatteredHolesShareOneRequest() {
        ChatHistoryCursor cursor = new ChatHistoryCursor(null);
        cursor.head(300);
        for (int i = 0; i <= 300; i++) if (i != 290 && i != 250 && i != 200 && i != 120) cursor.observe(i, 1000 + i);
        ChatHistoryCursor.Page page = cursor.next(ChatHistoryCursor.Window.ALL, 0);
        assertEquals(290, page.position);
        assertEquals(91, page.limit);
    }

    @Test public void threadsStayInsideTheirOwnTime() throws Exception {
        ChatNativeCoverage coverage = new ChatNativeCoverage();
        for (int i = 0; i <= 10; i++) coverage.add("one", "", i, 1000 + i);
        coverage.thread("one", "r.s5", 1005, replies(2000));
        ChatHistory history = cached(coverage, 1010);
        // Unread replies sit between the first message and the last reply, whenever the chat itself was last active.
        ChatHistory.Step step = history.next(ChatHistoryCursor.Window.ALL, 90_000);
        assertTrue(step.cursor.parameters(step.page).endsWith("parent=r.s5"));
        assertEquals(2000, step.page.time);
        assertNull(history.next(new ChatHistoryCursor.Window(0, 1005), 90_000));
        assertNull(history.next(new ChatHistoryCursor.Window(2001, 90_000), 90_000));
        assertNotNull(history.next(new ChatHistoryCursor.Window(1500, 1600), 90_000));
        assertArrayEquals(new long[]{2000, 1005}, history.missing(90_000));

        // Replies up to the last one are cached, so nothing is left to read.
        coverage.add("one", "r.s5", 0, 1500);
        coverage.add("one", "r.s5", 1, 2000);
        assertNull(cached(coverage, 1010).pending());
    }
}

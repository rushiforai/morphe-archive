package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.Collections;
import java.util.Set;

import static app.tweakbox.extension.reddit.ChatHistoryTest.*;
import static org.junit.Assert.*;

/** Names of people whose account is gone. All IDs and names are synthetic. */
public class ChatNamesTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    private static final String GONE = "@t2_gone:reddit.com";

    private static JSONObject member(String user, String sender, String shown, String kept) throws JSONException {
        JSONObject event = new JSONObject().put("type", "m.room.member").put("state_key", user)
                .put("sender", sender).put("origin_server_ts", 500)
                .put("content", new JSONObject().put("membership", "join").put("displayname", shown));
        if (kept != null) event.put("unsigned", new JSONObject().put("m.relations", new JSONObject()
                .put("com.reddit.profile", new JSONObject().put("username", kept))));
        return event;
    }

    private static JSONObject chat(String id, JSONObject... members) throws JSONException {
        JSONArray state = new JSONArray().put(new JSONObject().put("type", "com.reddit.chat.type")
                .put("content", new JSONObject().put("type", "direct")));
        for (JSONObject member : members) state.put(member);
        return new JSONObject().put("room_id", id).put("membership", "join").put("state", state);
    }

    private static JSONObject from(String sender, int seq) throws JSONException {
        return message(seq).put("sender", sender);
    }

    @Test public void placeholdersAreNeverNames() {
        for (String weak : new String[]{null, "", " ", "[deleted]", "[removed]", "t2_abc12", "@t2_abc12:reddit.com",
                "!S0meR00m1dValue:reddit.com", "!S0meR00m1dValueWithoutServer"}) {
            assertTrue(String.valueOf(weak), ChatNames.weak(weak));
        }
        // Real usernames and group titles, including ones that look close.
        for (String real : new String[]{"Pat", "deleted", "someone", "t2_fan club", "!important notes", "!hey", "[mods] only"}) {
            assertFalse(real, ChatNames.weak(real));
        }
    }

    @Test public void deletedAccountKeepsTheNameFromItsOwnRecord() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(chat("!one", member(GONE, GONE, "[deleted]", "old_name"))
                .put("chunk", new JSONArray().put(from(GONE, 3))));
        ChatCache cache = catalog.snapshot();
        assertEquals("old_name", cache.roomById.get("!one").name);
        assertFalse(cache.roomById.get("!one").placeholder);
        ChatSearchIndex.Match hit = cache.index.search(new ChatQuery("message 3")).get(0);
        assertEquals("old_name", hit.message.sender);
        assertEquals("old_name", hit.message.roomName);
        assertEquals(1, cache.index.search(new ChatQuery("from:old_name")).size());
    }

    @Test public void profileOfTheInviterIsNotGivenToTheInvitedPerson() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(chat("!one", member(GONE, "me", "[deleted]", "my_own_name")));
        assertNull(catalog.names.get(GONE));
        assertEquals("Username unavailable", catalog.snapshot().roomById.get("!one").name);
        assertTrue(catalog.snapshot().roomById.get("!one").placeholder);
    }

    @Test public void oneRoomNamesThePersonEverywhereAndLiveNamesWin() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(chat("!one", member(GONE, GONE, "[deleted]", "old_name")));
        catalog.add(chat("!two", member(GONE, "me", "[deleted]", null)));
        assertEquals("old_name", catalog.snapshot().roomById.get("!two").name);

        ChatNames names = new ChatNames();
        names.offer(GONE, "newest", 900);
        names.offer("t2_gone", "older", 100);
        assertEquals("newest", names.get("t2_gone"));
        names.offer(GONE, "current", ChatNames.LIVE);
        names.offer(GONE, "newest", 901);
        names.offer(GONE, "[deleted]", ChatNames.LIVE);
        assertEquals("current", names.get(GONE));
        assertEquals("shown", names.label(GONE, "shown"));
        assertEquals("current", names.label(GONE, "[deleted]"));
    }

    @Test public void memberListIsAskedOnceAndOnlyForUnnamedDirectChats() throws Exception {
        Set<String> all = Collections.emptySet();
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(room("named"));
        catalog.add(chat("!one", member(GONE, "me", "", null)));
        assertEquals(Collections.singletonList("!one"), catalog.anonymous(all, 9));
        catalog.members("!one", new JSONObject().put("chunk", new JSONArray()
                .put(member(GONE, GONE, "[deleted]", "old_name"))
                // A former membership in the answer says nothing about this account's access.
                .put(member("me", "me", "Me", null).put("content", new JSONObject().put("membership", "leave")))));
        assertTrue(catalog.anonymous(all, 9).isEmpty());
        assertTrue(catalog.rooms.readable("!one"));
        assertEquals("old_name", catalog.snapshot().roomById.get("!one").name);

        catalog.add(chat("!two", member("@t2_x:reddit.com", "me", "", null)));
        catalog.members("!two", new JSONObject());
        assertTrue(catalog.anonymous(all, 9).isEmpty());
    }

    @Test public void namesSurviveARestart() throws Exception {
        File file = new File(folder.getRoot(), "names.db");
        try (HistoryTestDatabase db = new HistoryTestDatabase(file)) {
            ChatCatalog catalog = new ChatCatalog(empty("me"));
            catalog.add(chat("!one", member(GONE, GONE, "[deleted]", "old_name")));
            ChatHistoryStore store = new ChatHistoryStore(db);
            store.saveDirectory(catalog.rooms, catalog.names, new ChatRoomPages());
            assertTrue(catalog.names.unsaved().isEmpty());
            assertEquals(1, db.count("person"));
        }
        try (HistoryTestDatabase db = new HistoryTestDatabase(file)) {
            ChatCatalog catalog = new ChatCatalog(empty("me"));
            new ChatHistoryStore(db).directory(catalog.rooms, catalog.names, new ChatRoomPages(), 0);
            assertEquals("old_name", catalog.names.get(GONE));
            assertTrue(catalog.names.deleted(GONE));
            assertTrue(catalog.names.unsaved().isEmpty());
        }
    }

    @Test public void deletedFlagStaysSeparateFromRecoveredNameAndMatchesDeletedSearch() throws Exception {
        ChatCatalog catalog = new ChatCatalog(empty("me"));
        catalog.add(chat("!gone", member(GONE, GONE, "[deleted]", "old_name"))
                .put("chunk", new JSONArray().put(from(GONE, 3))));
        catalog.add(chat("!live", member("@t2_live:reddit.com", "@t2_live:reddit.com", "active_user", null))
                .put("chunk", new JSONArray().put(from("@t2_live:reddit.com", 4))));

        ChatCache cache = catalog.snapshot();
        ChatPeople.Member goneRoom = cache.roomById.get("!gone");
        ChatPeople.Member liveRoom = cache.roomById.get("!live");
        assertEquals("old_name", goneRoom.name);
        assertTrue(goneRoom.gone);
        assertFalse(liveRoom.gone);
        assertTrue(goneRoom.searchable.contains("deleted"));
        assertFalse(liveRoom.searchable.contains("deleted"));

        // status.DELETED filter selects only deleted-account chats.
        ChatSelections deletedOnly = ChatSelections.of(Collections.singleton("status.DELETED"));
        assertTrue(ChatRoomFilter.matches(goneRoom, deletedOnly));
        assertFalse(ChatRoomFilter.matches(liveRoom, deletedOnly));

        // from:deleted, from:[deleted], and from:old_name all match the recovered account's messages.
        assertEquals(1, cache.index.search(new ChatQuery("from:deleted")).size());
        assertEquals(1, cache.index.search(new ChatQuery("from:[deleted]")).size());
        assertEquals(1, cache.index.search(new ChatQuery("from:old_name")).size());
        assertTrue(new ChatQuery("from:deleted").reaches(goneRoom, "me", cache.names));

        // Only a LIVE profile name clears the gone flag.
        ChatNames names = new ChatNames();
        names.offer(GONE, "old_name", 100);
        names.gone(GONE);
        assertTrue(names.deleted(GONE));
        names.offer(GONE, "older_copy", 200);
        assertTrue(names.deleted(GONE));
        names.offer(GONE, "restored_user", ChatNames.LIVE);
        assertFalse(names.deleted(GONE));
        assertEquals("restored_user", names.get(GONE));
    }
}

package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class ChatSearchRegressionTest {
    @Test public void mediaMetadataMatchesInBothSearchPaths() throws Exception {
        String json = "{'body':'trip','filename':'Beach.jpg','msgtype':'m.image','info':{'w':640,'h':320}}";
        ChatSearchIndex.Message photo = ChatEventParser.parseEvent("a","Room","b",1,"c","Sam",null,"m.room.message",json,false);
        ChatSearchIndex index = new ChatSearchIndex(Collections.singletonList(photo), "me");
        for (String term : new String[]{"trip","beach","image","640x320"}) {
            assertEquals(1, index.search(new ChatQuery(term)).size());
            assertEquals(1, index.search(new ChatQuery(term), ChatSearchIndex.Category.MEDIA).size());
        }
        assertTrue(index.search(new ChatQuery("different.jpg")).isEmpty());
    }

    @Test public void filterIntersectionAndTabParity() throws Exception {
        ChatSearchIndex.Message image = message("a", "one", "image", "pic");
        ChatSearchIndex.Message link = message("b", "one", "", "https://example.org");
        ChatSearchIndex.Message text = message("c", "one", "", "pic");
        ChatSearchIndex.Message other = message("d", "two", "image", "pic");
        ChatSearchIndex index = new ChatSearchIndex(Arrays.asList(image, link, text, other), "me");
        ChatQuery.FilterSpec spec = ChatQuery.FilterSpec.EMPTY.withFrom("sender", "Sender")
                .withHas("image").withHas("link").withOn(LocalDate.of(2026, 1, 1), null);
        for (ChatQuery.ScopeKind scope : ChatQuery.ScopeKind.values()) {
            ChatQuery query = new ChatQuery("", spec.withInRoom("one", "One"), scope, "one", "One", ZoneOffset.UTC);
            ChatSearchIndex scoped = scope == ChatQuery.ScopeKind.GLOBAL ? index
                    : new ChatSearchIndex(Arrays.asList(image, link, text), "me");
            assertEquals(2, scoped.search(query).size());
            assertSame(image, scoped.search(query, ChatSearchIndex.Category.MEDIA).get(0).message);
            assertSame(link, scoped.search(query, ChatSearchIndex.Category.LINKS).get(0).message);
            assertEquals(1, scoped.search(query, ChatSearchIndex.Category.PINS).size());
        }
        assertEquals(1, index.search(new ChatQuery("has:link")).size());
        assertTrue(new ChatQuery("has:link").hasOperators);
        assertFalse(new ChatQuery("two words").hasOperators);
    }

    private static ChatSearchIndex.Message message(String id, String room, String media, String body) {
        return new ChatSearchIndex.Message(id, "sender", "Sender", 1767225600000L, body,
                null, room, room, media, "", "a".equals(id));
    }

    @Test public void nativeUserAvatarWinsOverMatrixMemberPortrait() throws Exception {
        String snoo = "https://i.redd.it/snoovatar/avatars/abc.png";
        String nft = "https://i.redd.it/snoovatar/avatars/nftv2_xyz.png";
        String matrixFallback = "mxc://chat/icon";
        assertEquals(snoo, ChatCache.resolveAvatarUrl(Collections.singletonMap("@t2_me:reddit.com", snoo),
                "@t2_me:reddit.com", matrixFallback));
        assertEquals(matrixFallback, ChatCache.resolveAvatarUrl(Collections.emptyMap(), "@t2_me:reddit.com", matrixFallback));
        assertTrue(ChatCache.isSnoovatarUrl(snoo));
        assertTrue(ChatCache.isSnoovatarUrl(nft));
        assertTrue(ChatCache.isSnoovatarUrl("https://styles.redditmedia.com/t5_x/styles/profileIcon_snoo-nftv2_1.png"));
        assertFalse(ChatCache.isSnoovatarUrl("https://i.redd.it/snoovatar/avatars/abc-headshot.png"));

        // Snoovatar beats isNsfw; isNsfw hides custom icon behind deterministic default.
        assertEquals(snoo, ChatCache.pickUserAvatar("@t2_a:reddit.com", snoo, "https://i.redd.it/custom.png", true));
        assertTrue(ChatCache.pickUserAvatar("@t2_a:reddit.com", null, "https://i.redd.it/custom.png", true)
                .contains("/avatars/defaults/v2/avatar_default_"));
        assertEquals("https://i.redd.it/custom.png",
                ChatCache.pickUserAvatar("@t2_a:reddit.com", null, "https://i.redd.it/custom.png", false));

        // com.reddit.profile snoovatar_url wins over m.room.member avatar_url.
        org.json.JSONObject content = new org.json.JSONObject().put("avatar_url", matrixFallback);
        org.json.JSONObject unsigned = new org.json.JSONObject().put("m.relations", new org.json.JSONObject()
                .put("com.reddit.profile", new org.json.JSONObject()
                        .put("snoovatar_url", snoo).put("icon_url", "https://i.redd.it/icon.png")));
        assertEquals(snoo, ChatNames.portrait("@t2_a:reddit.com", "@t2_a:reddit.com", content, unsigned));

        // ChatRooms.people heals a stale persisted direct room avatar with the authoritative user avatar.
        ChatRooms rooms = new ChatRooms();
        rooms.restore("!r1", 0, "direct", "Alice", matrixFallback, "@t2_a:reddit.com", "", 100);
        rooms.people(new ChatNames(), Collections.singletonMap("@t2_a:reddit.com", snoo));
        assertEquals(snoo, rooms.get("!r1").avatar);
    }
}

package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ChatMediaTextTest {
    private static ChatSearchIndex.Message row(String id, String sender, long seconds, String body, String media) {
        return new ChatSearchIndex.Message(id, sender, sender, seconds * 1000, body, null, "room", "Room", media, "", 4, 3, false);
    }

    private static ChatSearchIndex.Message text(String id, String sender, long seconds, String body) {
        return row(id, sender, seconds, body, "");
    }

    private static ChatSearchIndex.Message photo(String id, String sender, long seconds) {
        return row(id, sender, seconds, "Image", "image");
    }

    private static ChatSearchIndex index(ChatSearchIndex.Message... rows) {
        return new ChatSearchIndex(Arrays.asList(rows), "me");
    }

    @Test public void showsTheNearestMessageItsSenderSentWithIt() {
        ChatSearchIndex.Message picture = photo("p", "me", 100);
        assertEquals("before", index(text("a", "me", 99, "before"), picture).mediaText(picture));
        assertEquals("after", index(picture, text("a", "me", 120, "after")).mediaText(picture));
        assertEquals("near", index(text("a", "me", 60, "far"), picture, text("b", "me", 101, " near ")).mediaText(picture));
        assertEquals("two lines", index(text("a", "me", 99, "two\n\nlines"), picture).mediaText(picture));
    }

    @Test public void neverBorrowsAMessageThatIsNotAboutThePicture() {
        ChatSearchIndex.Message picture = photo("p", "me", 100);
        assertEquals("", index(picture).mediaText(picture));
        assertEquals("", index(text("a", "you", 99, "theirs"), picture).mediaText(picture));
        assertEquals("", index(text("a", "me", 98, "mine"), text("b", "you", 99, "theirs"), picture).mediaText(picture));
        assertEquals("", index(text("a", "me", 39, "old"), picture).mediaText(picture));
        ChatSearchIndex.Message reply = text("a", "me", 99, "in a thread");
        reply.thread = "root";
        assertEquals("", index(reply, picture).mediaText(picture));
        assertEquals("main", index(text("b", "me", 98, "main"), reply, picture).mediaText(picture));
        ChatSearchIndex.Message sticker = row("s", "me", 100, "", "sticker");
        assertEquals("", index(text("a", "me", 99, "hi"), sticker).mediaText(sticker));
    }

    @Test public void picturesSentTogetherShareTheText() {
        ChatSearchIndex.Message one = photo("1", "me", 100), two = photo("2", "me", 101), three = photo("3", "me", 102);
        ChatSearchIndex index = index(text("a", "me", 99, "the trip"), one, two, three);
        for (ChatSearchIndex.Message picture : Arrays.asList(one, two, three)) assertEquals("the trip", index.mediaText(picture));
    }

    @Test public void aRealCaptionWins() {
        ChatSearchIndex.Message picture = row("p", "me", 100, "at the lake\nIMG_1.jpg", "image");
        assertEquals("at the lake", index(text("a", "me", 99, "other"), picture).mediaText(picture));
    }

    @Test public void searchingTheTextFindsThePictureInMediaOnly() throws Exception {
        ChatSearchIndex index = index(text("a", "me", 99, "beach day"), photo("p", "me", 100), photo("q", "me", 101),
                text("b", "you", 500, "beach"), photo("z", "you", 900));
        List<ChatSearchIndex.Match> found = index.search(new ChatQuery("beach"));
        ChatBrowse all = new ChatBrowse(found, index, ChatHistoryCursor.Window.ALL);
        assertEquals(Arrays.asList("q", "p"), ids(all.media));
        assertEquals(Arrays.asList("b", "a"), ids(all.messages));
        assertEquals(Collections.singletonList("p"),
                ids(new ChatBrowse(found, index, new ChatHistoryCursor.Window(0, 101_000)).media));
        assertTrue(new ChatBrowse(found).media.isEmpty());
    }

    private static List<String> ids(List<ChatSearchIndex.Match> matches) {
        List<String> ids = new ArrayList<>();
        for (ChatSearchIndex.Match match : matches) ids.add(match.message.id);
        return ids;
    }
}

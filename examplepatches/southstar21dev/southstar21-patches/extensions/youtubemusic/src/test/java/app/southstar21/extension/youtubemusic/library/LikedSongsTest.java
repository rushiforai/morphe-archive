package app.southstar21.extension.youtubemusic.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Only Liked songs is taken out of a page's items, whatever it's called in the app's language. */
public class LikedSongsTest {
    /** Like one of YouTube Music's messages. */
    public static final class Message {
        private final byte[] data;

        Message(String data) {
            this.data = data.getBytes(StandardCharsets.ISO_8859_1);
        }

        public byte[] toByteArray() {
            return data;
        }
    }

    /** An item with its message inside. */
    static final class Holder {
        static final Message SHARED = new Message("\u0004VLLM");
        final int number = 1;
        final Object nothing = null;
        final Message message;

        Holder(Message message) {
            this.message = message;
        }
    }

    private static final Message LIKED = new Message("\n\u0004VLLM\u0012");
    private static final Message OTHER = new Message("\n\u0024VLLM1234");

    @Test
    public void takesItOut() {
        List<Object> items = new ArrayList<>(Arrays.asList(OTHER, LIKED, "text"));
        LikedSongs.remove(items);
        assertEquals(Arrays.asList(OTHER, "text"), items);
    }

    @Test
    public void alsoInsideAnotherItem() {
        Holder other = new Holder(OTHER);
        List<Object> items = new ArrayList<>(Arrays.asList(new Holder(LIKED), other, null));
        LikedSongs.remove(items);
        assertEquals(Arrays.asList(other, null), items);
    }

    @Test
    public void moreThanOneAreSomethingElse() {
        List<Object> items = new ArrayList<>(Arrays.asList(LIKED, new Holder(LIKED)));
        LikedSongs.remove(items);
        assertEquals(2, items.size());
    }

    @Test
    public void theBytesWhereverTheyAre() {
        assertTrue(LikedSongs.contains(new byte[]{1, 2, 3}, new byte[]{2, 3}));
        assertFalse(LikedSongs.contains(new byte[]{1, 2}, new byte[]{2, 3}));
        assertFalse(LikedSongs.contains(new byte[0], new byte[]{1}));
    }
}

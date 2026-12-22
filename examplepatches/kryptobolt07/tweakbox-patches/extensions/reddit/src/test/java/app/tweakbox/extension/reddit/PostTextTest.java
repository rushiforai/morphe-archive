package app.tweakbox.extension.reddit;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class PostTextTest {
    @Test public void sitsAfterRedditsCopyText() {
        assertEquals(2, PostText.place(Arrays.asList("Save", "Copy Text", "Hide"), "Copy text"));
        assertEquals(1, PostText.place(Collections.singletonList("Save"), "Copy text"));
    }

    @Test public void copiesWhatWasWritten() {
        assertEquals("a & b\n\n* c", PostText.text("a &amp; b\n\n* c\n\n&#x200B;"));
        assertEquals("", PostText.text(null));
        assertEquals("", PostText.text(" \n&#x200B;"));
    }

    @Test public void everyMenuKeepsItsOwnText() {
        int first = PostText.remember("one"), second = PostText.remember("two");
        assertNotEquals(first, second);
        assertEquals("one", PostText.offered(first));
        assertEquals("two", PostText.offered(second));
        assertNull(PostText.offered(1));
    }
}

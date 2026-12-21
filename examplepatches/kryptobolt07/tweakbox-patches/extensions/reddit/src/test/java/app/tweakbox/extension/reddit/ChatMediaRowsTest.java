package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ChatMediaRowsTest {
    @Test public void neverRenderPlaceholdersInsteadOfNames() {
        assertEquals("", ChatMediaRows.caption("Images", ""));
        assertEquals("", ChatMediaRows.caption("image\nmxc://server/id", ""));
        assertEquals("Beach", ChatMediaRows.caption("Beach\nGIF", ""));
        assertEquals("beach.png", ChatMediaRows.caption(ChatMediaRows.withFilename("image", "beach.png"), ""));
        assertEquals("Beach", ChatMediaRows.overlay("Image", "Beach"));
    }
    @Test public void stableTwoColumnRowsAndPartialTail() {
        ChatSearchIndex.Message photo = new ChatSearchIndex.Message("id","me","Sam",1,"trip",null,
                "room","Room","image","",640,480,false);
        ChatSearchIndex.Match match = new ChatSearchIndex.Match(photo, 0, Collections.emptyList());
        List<ChatMediaRows.Row<ChatSearchIndex.Match>> rows = ChatMediaRows.masonry(Collections.nCopies(7, match));
        assertEquals(2, rows.size());
        assertEquals(4, rows.get(0).cells.size());
        assertEquals(3, rows.get(1).cells.size());
        assertTrue(ChatMediaRows.masonry(Collections.emptyList()).isEmpty());
        assertEquals("trip\nfile.jpg", ChatMediaRows.overlay("trip","old caption\nfile.jpg"));
        assertEquals("new caption", ChatMediaRows.overlay("new caption","old caption"));
        assertEquals("photo.png", ChatMediaRows.overlay("photo.png","photo.png"));
        assertEquals(90, ChatMediaRows.height(160, 1920, 1080));
        assertEquals(240, ChatMediaRows.height(160, 2, 3));
        assertEquals("file.jpg", ChatMediaRows.caption("caption\nfile.jpg", "sender"));
        assertEquals(496, ChatMediaRows.size(1000, 8));
        assertEquals(1, ChatMediaRows.size(0, 8));
    }
}

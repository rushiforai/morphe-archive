package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ChatMediaRowsTest {
    @Test public void stableTwoColumnRowsAndPartialTail() {
        List<ChatMediaRows.Row<Integer>> rows = ChatMediaRows.pack(Arrays.asList(1,2,3,4,5));
        assertEquals(3, rows.size());
        assertEquals(Arrays.asList(3,4), rows.get(1).cells);
        assertEquals(Collections.singletonList(5), rows.get(2).cells);
        assertTrue(ChatMediaRows.pack(Collections.emptyList()).isEmpty());
        assertEquals(496, ChatMediaRows.size(1000, 8));
        assertEquals(1, ChatMediaRows.size(0, 8));
    }
}

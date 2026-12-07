package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class RecallHistoryTest {
    @Test
    public void addDeduplicatesPrependsAndEnforcesMaxCap() {
        List<RecallHistory.Entry> list = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            list = RecallHistory.addEntry(list,
                new RecallHistory.Entry("id-" + i, i * 1000L, "c1", "u1", "Anh T\u00fa", "", 0, "Tin " + i, 0),
                3);
        }
        assertEquals(3, list.size());
        assertEquals("id-5", list.get(0).id);
        assertEquals("id-4", list.get(1).id);
        assertEquals("id-3", list.get(2).id);

        // Updating existing id moves it to the top without duplicating.
        list = RecallHistory.addEntry(list,
            new RecallHistory.Entry("id-3", 9999L, "c1", "u1", "Anh T\u00fa", "", 0, "Updated 3", 0),
            3);
        assertEquals(3, list.size());
        assertEquals("id-3", list.get(0).id);
        assertEquals("Updated 3", list.get(0).text);
    }

    @Test
    public void jsonRoundTripWithVietnameseUnicodeAndEscapes() {
        List<RecallHistory.Entry> entries = new ArrayList<>();
        entries.add(new RecallHistory.Entry("g:100", 1733445566000L, "group_9", "u42",
            "Nguy\u1ec5n V\u0103n A", "Nh\u00f3m \u0103n ch\u01a1i", 0, "L\u1ee1 nh\u1eafn \"b\u00ed m\u1eadt\"\nd\u00f2ng 2", 0));
        entries.add(new RecallHistory.Entry("c:200", 1733445500000L, "u77", "u77",
            "Tr\u1ea7n B", "", 2, "", 1));

        String json = RecallHistory.toJson(entries);
        List<RecallHistory.Entry> decoded = RecallHistory.fromJson(json);
        assertEquals(2, decoded.size());
        assertEquals("g:100", decoded.get(0).id);
        assertEquals("Nguy\u1ec5n V\u0103n A \u00b7 Nh\u00f3m \u0103n ch\u01a1i", decoded.get(0).displayTitle(true));
        assertEquals("L\u1ee1 nh\u1eafn \"b\u00ed m\u1eadt\"\nd\u00f2ng 2", decoded.get(0).displayBody(true));
        assertEquals("[H\u00ecnh \u1ea3nh]", decoded.get(1).displayBody(true));
        assertEquals("[Photo]", decoded.get(1).displayBody(false));
    }

    @Test
    public void handlesCorruptJsonAndFiltersByQuery() {
        assertTrue(RecallHistory.fromJson(null).isEmpty());
        assertTrue(RecallHistory.fromJson("{not-an-array").isEmpty());

        List<RecallHistory.Entry> list = new ArrayList<>();
        list.add(new RecallHistory.Entry("1", 10L, "c1", "u1", "Minh", "", 0, "T\u1ed1i nay \u0111i c\u00e0 ph\u00ea", 0));
        list.add(new RecallHistory.Entry("2", 20L, "c2", "u2", "Lan", "Team Dev", 6, "clip", 0));

        assertEquals(1, RecallHistory.filterEntries(list, "c\u00e0 ph\u00ea").size());
        assertEquals(1, RecallHistory.filterEntries(list, "team dev").size());
        assertEquals(2, RecallHistory.filterEntries(list, "").size());
        assertNull(RecallHistory.typeLabel(0, true));
        assertEquals("Video", RecallHistory.typeLabel(6, true));
        assertEquals("Tin nh\u1eafn tho\u1ea1i", RecallHistory.typeLabel(10, true));
    }
}

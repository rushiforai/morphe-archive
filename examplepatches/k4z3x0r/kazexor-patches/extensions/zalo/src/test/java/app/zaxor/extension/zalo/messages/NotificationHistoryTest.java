package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class NotificationHistoryTest {
    @Test
    public void chatProtectionKeepsOnlyNonContentFieldsInSavedAndExportedRows() {
        NotificationHistory.Entry original = new NotificationHistory.Entry(
            1L, 1100L, 7, "fixture-sender", "fixture-message", "fixture-subtext",
            "chat_group", "fixture-chat-id", "fixture-channel", null);
        assertSame(original, NotificationHistory.redactForChatLock(original, false, false));
        NotificationHistory.Entry redacted = NotificationHistory.redactForChatLock(original, true, false);
        assertEquals(NotificationHistory.CAT_MESSAGE, redacted.category);
        assertEquals(original.timestampMs, redacted.timestampMs);
        assertEquals(original.notificationId, redacted.notificationId);
        assertEquals("Zalo", redacted.title);
        assertEquals("Notification hidden (chat lock)", redacted.text);
        assertEquals("", redacted.type);
        assertFalse(NotificationHistory.toJson(java.util.Collections.singletonList(redacted), false)
            .contains("fixture-"));
        assertEquals("fixture-message", original.text);
    }

    @Test
    public void classifiesCategoriesAccurately() {
        assertEquals(NotificationHistory.CAT_MESSAGE, NotificationHistory.classifyCategory("chat_1_1", "zalo_msg"));
        assertEquals(NotificationHistory.CAT_MESSAGE, NotificationHistory.classifyCategory("chat_group", ""));
        assertEquals(NotificationHistory.CAT_MESSAGE, NotificationHistory.classifyCategory("stranger_chat", ""));
        assertEquals(NotificationHistory.CAT_CALL, NotificationHistory.classifyCategory("miss_call_zalo", ""));
        assertEquals(NotificationHistory.CAT_CALL, NotificationHistory.classifyCategory("", "incoming_call_channel"));
        assertEquals(NotificationHistory.CAT_OTHER, NotificationHistory.classifyCategory("timeline_promo", "promo"));
    }

    @Test
    public void deduplicatesWithinWindowAndCapsSize() {
        List<NotificationHistory.Entry> list = new ArrayList<>();
        NotificationHistory.Entry e1 = new NotificationHistory.Entry(
            1L, 10_000L, 42, "Minh", "H\u1eb9n g\u1eb7p nh\u00e9", "", "chat_1_1", "u1", "msg", null);
        NotificationHistory.Entry dup = new NotificationHistory.Entry(
            2L, 18_000L, 42, "Minh", "H\u1eb9n g\u1eb7p nh\u00e9", "", "chat_1_1", "u1", "msg", null);
        NotificationHistory.Entry later = new NotificationHistory.Entry(
            3L, 40_000L, 42, "Minh", "H\u1eb9n g\u1eb7p nh\u00e9", "", "chat_1_1", "u1", "msg", null);

        list = NotificationHistory.addEntry(list, e1, 2, NotificationHistory.DEDUP_WINDOW_MS);
        assertEquals(1, list.size());
        list = NotificationHistory.addEntry(list, dup, 2, NotificationHistory.DEDUP_WINDOW_MS);
        assertEquals(1, list.size());
        assertEquals(18_000L, list.get(0).timestampMs);

        list = NotificationHistory.addEntry(list, later, 2, NotificationHistory.DEDUP_WINDOW_MS);
        assertEquals(2, list.size());

        NotificationHistory.Entry call = new NotificationHistory.Entry(
            4L, 50_000L, 99, "Lan", "Cu\u1ed9c g\u1ecdi nh\u1ee1", "", "miss_call_zalo", "u2", "call", null);
        list = NotificationHistory.addEntry(list, call, 2, NotificationHistory.DEDUP_WINDOW_MS);
        assertEquals(2, list.size());
        assertEquals("Lan", list.get(0).title);
        assertEquals(NotificationHistory.CAT_CALL, list.get(0).category);
    }

    @Test
    public void jsonRoundTripAndAccentInsensitiveFiltering() {
        List<NotificationHistory.Entry> items = new ArrayList<>();
        items.add(new NotificationHistory.Entry(
            1L, 1000L, 10, "Anh T\u00fa", "Ki\u1ec3m tra b\u1ea3n v\u00e1 m\u1edbi", "", "chat_1_1", "u1", "msg", null));
        items.add(new NotificationHistory.Entry(
            2L, 2000L, 11, "Nh\u00f3m Dev", "Cu\u1ed9c g\u1ecdi video", "", "miss_call_zalo", "g1", "call", null));
        items.add(new NotificationHistory.Entry(
            3L, 3000L, 12, "Zalo Official", "Khuy\u1ebfn m\u00e3i cu\u1ed1i tu\u1ea7n", "", "promo", "oa", "other", null));

        String json = NotificationHistory.toJson(items, true);
        List<NotificationHistory.Entry> restored = NotificationHistory.fromJson(json);
        assertEquals(3, restored.size());
        assertEquals("Anh T\u00fa", restored.get(0).title);
        assertEquals(NotificationHistory.CAT_MESSAGE, restored.get(0).category);
        assertEquals(NotificationHistory.CAT_CALL, restored.get(1).category);
        assertEquals(NotificationHistory.CAT_OTHER, restored.get(2).category);

        assertEquals(1, NotificationHistory.filterEntries(restored, NotificationHistory.CAT_CALL, "").size());
        assertEquals(1, NotificationHistory.filterEntries(restored, NotificationHistory.CAT_ALL, "kiem tra ban va").size());
        assertEquals(1, NotificationHistory.filterEntries(restored, NotificationHistory.CAT_MESSAGE, "anh tu").size());
        assertTrue(NotificationHistory.filterEntries(restored, NotificationHistory.CAT_CALL, "anh tu").isEmpty());
        assertTrue(NotificationHistory.fromJson("not json").isEmpty());
    }
}

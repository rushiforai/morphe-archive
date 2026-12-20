package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class GroupNotificationsTest {
    @Test
    public void chatsGetTheirOwnKey() {
        assertEquals("zalo_chat_123", GroupNotifications.keyFor("chat_1_1", "123"));
        assertEquals("zalo_chat_group_9", GroupNotifications.keyFor("chat_group", "group_9"));
    }

    @Test
    public void hiddenSharesOneKey() {
        assertEquals("zalo_chat_hidden", GroupNotifications.keyFor("hidden", "123"));
    }

    @Test
    public void otherTypesAndEmptySubTypeKeepZaloKey() {
        assertNull(GroupNotifications.keyFor("incoming_call", "123"));
        assertNull(GroupNotifications.keyFor("chat_1_1", ""));
        assertNull(GroupNotifications.keyFor("chat_group", null));
        assertNull(GroupNotifications.keyFor(null, "1"));
    }

    @Test
    public void conversationGroupsAndSummaryIds() {
        org.junit.Assert.assertTrue(GroupNotifications.isConversationGroup("zalo_chat_1"));
        org.junit.Assert.assertFalse(GroupNotifications.isConversationGroup("zalo_notify"));
        org.junit.Assert.assertFalse(GroupNotifications.isConversationGroup(null));
        org.junit.Assert.assertNotEquals(GroupNotifications.summaryId("zalo_chat_1"), GroupNotifications.summaryId("zalo_chat_2"));
    }
}

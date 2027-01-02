package app.lowmist.extension.telegramx.tdlib;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChatIdsTest {

    private static final long CHANNEL = -1001234567890L;
    private static final long NEW_CHANNEL = -1009876543210L;
    private static final long BASIC_GROUP = -123456789L;
    private static final long USER = 7123456789L;

    @Test
    public void groupsAndChannels() {
        for (long id : new long[]{CHANNEL, NEW_CHANNEL, BASIC_GROUP}) {
            assertTrue(ChatIds.isGroupOrChannel(id));
            assertFalse(ChatIds.isSecret(id));
            assertFalse(ChatIds.isPrivate(id));
        }
    }

    @Test
    public void secretChatsAreNotGroups() {
        for (int secretChatId : new int[]{1, -1, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
            long id = -2_000_000_000_000L + secretChatId;
            assertTrue(ChatIds.isSecret(id));
            assertFalse(ChatIds.isGroupOrChannel(id));
        }
    }

    @Test
    public void usersAreNotGroups() {
        assertTrue(ChatIds.isPrivate(USER));
        assertFalse(ChatIds.isGroupOrChannel(USER));
    }
}

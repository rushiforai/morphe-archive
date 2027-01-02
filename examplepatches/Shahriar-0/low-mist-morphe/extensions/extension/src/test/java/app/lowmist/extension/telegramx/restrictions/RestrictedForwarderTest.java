package app.lowmist.extension.telegramx.restrictions;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.TdApi;
import org.junit.Test;

import java.util.List;

public class RestrictedForwarderTest {

    private static final long CHANNEL = -1001234567890L;

    private static TdApi.Message message(long chatId, long albumId) {
        TdApi.Message message = new TdApi.Message();
        message.chatId = chatId;
        message.mediaAlbumId = albumId;
        return message;
    }

    @Test
    public void albumsStayTogetherAndInOrder() {
        TdApi.Message[] messages = {
                message(CHANNEL, 0), message(CHANNEL, 7), message(CHANNEL, 7), message(CHANNEL, 8),
                null, message(CHANNEL, 0), message(CHANNEL, 0)
        };

        List<List<TdApi.Message>> groups = RestrictedForwarder.groupAlbums(messages);

        int[] sizes = groups.stream().mapToInt(List::size).toArray();
        assertArrayEquals(new int[]{1, 2, 1, 1, 1, 1}, sizes);
        assertSame(messages[2], groups.get(1).get(1));
    }

    @Test
    public void priceIsSplit() {
        TdApi.MessageSendOptions options = new TdApi.MessageSendOptions();
        assertSame(options, RestrictedForwarder.getOptions(options, 5, 2));

        options.paidMessageStarCount = 50;
        options.disableNotification = true;
        TdApi.MessageSendOptions part = RestrictedForwarder.getOptions(options, 5, 2);
        assertEquals(20, part.paidMessageStarCount);
        assertTrue(part.disableNotification);
    }

    @Test
    public void privateAndDisappearingMessagesAreNotUnlocked() {
        assertTrue(RestrictedContentPatch.canUnlock(message(CHANNEL, 0)));
        assertFalse(RestrictedContentPatch.canUnlock(message(123456789, 0)));
        assertFalse(RestrictedContentPatch.canUnlock(message(-2_000_000_000_005L, 0)));

        TdApi.Message disappearing = message(CHANNEL, 0);
        disappearing.selfDestructType = new TdApi.MessageSelfDestructTypeImmediately();
        assertFalse(RestrictedContentPatch.canUnlock(disappearing));

        TdApi.Message paid = message(CHANNEL, 0);
        paid.content = new TdApi.MessagePaidMedia();
        assertFalse(RestrictedContentPatch.canUnlock(paid));
    }
}

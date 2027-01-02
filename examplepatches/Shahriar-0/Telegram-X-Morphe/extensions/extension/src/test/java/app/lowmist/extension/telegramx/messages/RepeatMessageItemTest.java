package app.lowmist.extension.telegramx.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;
import org.junit.Before;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.tdlib.MessageStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;

public class RepeatMessageItemTest {

    private static final int CLIENT = 70;
    private static final long GROUP = -1001234567890L;

    @Before
    public void setUp() {
        TestContext.install();
        Client.reset();
    }

    private static StoredMessage store(long chatId, TdApi.MessageContent content, boolean canBeSaved) {
        TdApi.Message message = new TdApi.Message();
        message.id = 5;
        message.chatId = chatId;
        message.canBeSaved = canBeSaved;
        message.content = content;
        new MessageStore().onUpdate(CLIENT, new TdApi.UpdateNewMessage(message));
        return MessageStore.get(CLIENT, chatId, 5);
    }

    @Test
    public void onlyOffersWhatTelegramCanCopy() {
        assertTrue(RepeatMessageItem.canRepeat(CLIENT, store(GROUP, new TdApi.MessageText(), true)));
        assertFalse(RepeatMessageItem.canRepeat(CLIENT, store(GROUP, new TdApi.MessageText(), false)));
        assertFalse(RepeatMessageItem.canRepeat(CLIENT, store(GROUP, new TdApi.MessageChatUpgradeTo(), true)));
        assertFalse(RepeatMessageItem.canRepeat(CLIENT, store(-2_000_000_000_001L, new TdApi.MessageText(), true)));
    }

    @Test
    public void sendsACopyToTheSameChat() {
        new RepeatMessageItem().onPressed(null, CLIENT, store(GROUP, new TdApi.MessageText(), true));

        TdApi.ForwardMessages request = (TdApi.ForwardMessages) Client.sent.get(0);
        assertEquals(GROUP, request.chatId);
        assertEquals(GROUP, request.fromChatId);
        assertEquals(5, request.messageIds[0]);
        assertTrue(request.sendCopy);
    }
}

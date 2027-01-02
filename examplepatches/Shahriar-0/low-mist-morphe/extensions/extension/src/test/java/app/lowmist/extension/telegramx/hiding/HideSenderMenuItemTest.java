package app.lowmist.extension.telegramx.hiding;

import static org.junit.Assert.assertEquals;

import org.drinkless.tdlib.TdApi;
import org.junit.Before;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;

public class HideSenderMenuItemTest {

    private static final long GROUP = -1001234567890L;
    private static final long PERSON = 20;

    private final TdApi.Message message = new TdApi.Message();

    @Before
    public void setUp() {
        TestContext.install();
        message.chatId = GROUP;
        message.senderId = new TdApi.MessageSenderUser(PERSON);
    }

    @Test
    public void onlyOtherPeopleInGroupsCanBeHidden() {
        assertEquals(PERSON, HideSenderMenuItem.getSenderId(message));

        message.isOutgoing = true;
        assertEquals(0, HideSenderMenuItem.getSenderId(message));
        message.isOutgoing = false;

        message.chatId = PERSON;
        assertEquals(0, HideSenderMenuItem.getSenderId(message));
        message.chatId = GROUP;

        message.senderId = new TdApi.MessageSenderChat(GROUP);
        assertEquals(0, HideSenderMenuItem.getSenderId(message));
    }
}

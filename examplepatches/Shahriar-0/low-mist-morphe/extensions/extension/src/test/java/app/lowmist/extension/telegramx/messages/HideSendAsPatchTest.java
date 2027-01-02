package app.lowmist.extension.telegramx.messages;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.drinkless.tdlib.TdApi;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.UserStore;

public class HideSendAsPatchTest {

    private static final int CLIENT = 71;
    private static final long ME = 50;

    @Before
    public void setUp() {
        TestContext.install();
        Settings.HIDE_SEND_AS.save(true);
        new UserStore().onUpdate(CLIENT, new TdApi.UpdateOption("my_id", new TdApi.OptionValueInteger(ME)));
    }

    @After
    public void tearDown() {
        Settings.HIDE_SEND_AS.resetToDefault();
    }

    private static TdApi.MessageSender getShown(TdApi.MessageSender sender) {
        TdApi.UpdateChatMessageSender update = new TdApi.UpdateChatMessageSender(-1001234567890L, sender);
        new HideSendAsPatch().onUpdate(CLIENT, update);
        return update.messageSenderId;
    }

    @Test
    public void buttonOnlyStaysForAChannel() {
        assertNull(getShown(new TdApi.MessageSenderUser(ME)));
        assertNotNull(getShown(new TdApi.MessageSenderChat(-1009876543210L)));
    }
}

package app.lowmist.extension.telegramx.notifications;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.TdApi;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.settings.Settings;

public class IgnoreMutedMentionsPatchTest {

    private static final int CLIENT = 1;
    private static final long GROUP = -1001234567890L;

    private IgnoreMutedMentionsPatch patch;

    @Before
    public void setUp() {
        TestContext.install();
        Settings.IGNORE_MUTED_MENTIONS.save(true);
        patch = new IgnoreMutedMentionsPatch();
    }

    @After
    public void tearDown() {
        Settings.IGNORE_MUTED_MENTIONS.resetToDefault();
    }

    private boolean isShown(long chatId, TdApi.NotificationGroupType type) {
        TdApi.Notification notification = new TdApi.Notification(
                1, 0, false, new TdApi.NotificationTypeNewMessage(new TdApi.Message(), true));
        return patch.onUpdate(CLIENT, new TdApi.UpdateNotificationGroup(
                1, type, chatId, chatId, 0, 1, new TdApi.Notification[]{notification}, new int[0]));
    }

    private void muteGroup(boolean useDefault, int muteFor) {
        TdApi.ChatNotificationSettings settings = new TdApi.ChatNotificationSettings();
        settings.useDefaultMuteFor = useDefault;
        settings.muteFor = muteFor;
        patch.onUpdate(CLIENT, new TdApi.UpdateChatNotificationSettings(GROUP, settings));
    }

    private void muteAllGroups() {
        TdApi.ScopeNotificationSettings settings = new TdApi.ScopeNotificationSettings();
        settings.muteFor = 100;
        patch.onUpdate(CLIENT, new TdApi.UpdateScopeNotificationSettings(
                new TdApi.NotificationSettingsScopeGroupChats(), settings));
    }

    @Test
    public void onlyMentionsInMutedChatsAreRemoved() {
        assertTrue(isShown(GROUP, new TdApi.NotificationGroupTypeMentions()));
        muteGroup(false, 100);
        assertFalse(isShown(GROUP, new TdApi.NotificationGroupTypeMentions()));
        assertTrue(isShown(GROUP, null));
        assertTrue(isShown(5, new TdApi.NotificationGroupTypeMentions()));
    }

    @Test
    public void settingOfTheChatIsBeforeTheOneOfAllGroups() {
        muteAllGroups();
        assertFalse(isShown(GROUP, new TdApi.NotificationGroupTypeMentions()));
        muteGroup(false, 0);
        assertTrue(isShown(GROUP, new TdApi.NotificationGroupTypeMentions()));
        muteGroup(true, 0);
        assertFalse(isShown(GROUP, new TdApi.NotificationGroupTypeMentions()));
    }
}

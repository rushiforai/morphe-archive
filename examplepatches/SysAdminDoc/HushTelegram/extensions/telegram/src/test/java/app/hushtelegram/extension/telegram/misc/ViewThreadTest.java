/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** View Thread on every reply in a group without a linked channel (#161). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ViewThreadTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.VIEW_THREAD);
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.MESSAGE_MENU_VIEW_THREAD);
        Settings.MESSAGE_MENU_VIEW_THREAD.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
    }

    @Test public void offByDefaultSoOnlyAGroupWithALinkedChannelGetsTelegramsRow() {
        assertFalse(Settings.MESSAGE_MENU_VIEW_THREAD.get());
        assertEquals(0, ViewThread.linked(0));
        assertEquals(1, ViewThread.linked(1));
    }

    @Test public void withTheSwitchOnEveryGroupGoesOnToTelegramsOwnThreadChecks() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        assertEquals(1, ViewThread.linked(0));
        assertEquals("a linked channel stays Telegram's answer", 1, ViewThread.linked(1));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("view thread checked"));
    }

    @Test public void aBuildWithoutThePatchsPartKeepsTelegramsAnswer() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        PatchFamilyForTests.installed();
        assertEquals(0, ViewThread.linked(0));
    }

    @Test public void pausingOrAnEarlyStartKeepsTelegramsAnswer() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, ViewThread.linked(0));
            PauseForTests.resume();
            assertEquals(reason.name(), 1, ViewThread.linked(0));
        }
        SettingsContextRule.withoutContext(() -> assertEquals(0, ViewThread.linked(0)));
    }

    @Test public void anUnreadableSwitchKeepsTelegramsAnswerAndReportsIt() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        SettingReadsForTests.breakReads(Settings.MESSAGE_MENU_VIEW_THREAD);
        assertEquals(0, ViewThread.linked(0));
        assertEquals(1, ViewThread.linked(1));
        assertFalse(HookStatus.missing(FamilyNames.MESSAGE_MENU_REPEAT).isEmpty());
    }

    /** Minimal stand-ins matching Telegram's kept TLRPC public field names. */
    private static final class FakeChat {
        public boolean has_link;
    }

    private static final class FakeReplies {
        public int replies;
    }

    private static final class FakeReplyHeader {
        public int reply_to_top_id;
        public int reply_to_msg_id;
        public Object reply_to_peer_id;
    }

    private static final class FakeMessage {
        public FakeReplies replies;
        public FakeReplyHeader reply_to;
    }

    private static FakeChat chat(boolean hasLink) {
        FakeChat chat = new FakeChat();
        chat.has_link = hasLink;
        return chat;
    }

    private static FakeMessage reply(int topId, int replyMsgId, Object replyPeer, int repliesCount) {
        FakeMessage message = new FakeMessage();
        if (repliesCount >= 0) {
            message.replies = new FakeReplies();
            message.replies.replies = repliesCount;
        }
        if (topId > 0 || replyMsgId > 0 || replyPeer != null) {
            message.reply_to = new FakeReplyHeader();
            message.reply_to.reply_to_top_id = topId;
            message.reply_to.reply_to_msg_id = replyMsgId;
            message.reply_to.reply_to_peer_id = replyPeer;
        }
        return message;
    }

    @Test public void repliesInOrdinarySupergroupsRedirectToThreadRootAndScrollToTappedReply() {
        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        FakeChat plain = chat(false);

        // Direct reply to thread root: reply_to_top_id == 0, reply_to_msg_id == root.
        FakeMessage direct = reply(0, 100, null, -1);
        assertEquals(100, ViewThread.threadId(plain, direct, 105));
        assertEquals(105, ViewThread.scrollToId(plain, direct, 105));

        // Nested reply: reply_to_top_id wins over reply_to_msg_id (even when quoting across chats).
        FakeMessage nested = reply(100, 105, new Object(), 0);
        assertEquals(100, ViewThread.threadId(plain, nested, 112));
        assertEquals(112, ViewThread.scrollToId(plain, nested, 112));

        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("view thread redirected to root"));
    }

    @Test public void threadRootsLinkedGroupsCrossChatRepliesAndOffOrPausedKeepStockIds() {
        FakeChat plain = chat(false);
        FakeChat linked = chat(true);
        FakeMessage direct = reply(0, 100, null, -1);

        // Switch off keeps stock.
        assertEquals(105, ViewThread.threadId(plain, direct, 105));
        assertEquals(0, ViewThread.scrollToId(plain, direct, 105));

        Settings.MESSAGE_MENU_VIEW_THREAD.save(true);
        // Linked discussion group stays stock.
        assertEquals(105, ViewThread.threadId(linked, direct, 105));
        assertEquals(0, ViewThread.scrollToId(linked, direct, 105));

        // Message that already has replies of its own stays stock.
        FakeMessage root = reply(0, 50, null, 3);
        assertEquals(100, ViewThread.threadId(plain, root, 100));
        assertEquals(0, ViewThread.scrollToId(plain, root, 100));

        // Cross-chat reply without reply_to_top_id stays stock.
        FakeMessage crossChat = reply(0, 77, new Object(), -1);
        assertEquals(105, ViewThread.threadId(plain, crossChat, 105));
        assertEquals(0, ViewThread.scrollToId(plain, crossChat, 105));

        // Standalone message without reply_to stays stock.
        FakeMessage standalone = reply(0, 0, null, -1);
        assertEquals(105, ViewThread.threadId(plain, standalone, 105));
        assertEquals(0, ViewThread.scrollToId(plain, standalone, 105));

        // Paused keeps stock.
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(105, ViewThread.threadId(plain, direct, 105));
        assertEquals(0, ViewThread.scrollToId(plain, direct, 105));
        PauseForTests.resume();

        // Missing capability keeps stock.
        PatchFamilyForTests.installed();
        assertEquals(105, ViewThread.threadId(plain, direct, 105));
        assertEquals(0, ViewThread.scrollToId(plain, direct, 105));
    }
}

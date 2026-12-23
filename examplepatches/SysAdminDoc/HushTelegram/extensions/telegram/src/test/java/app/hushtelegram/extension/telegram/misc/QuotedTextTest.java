/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** A reply can quote a chosen part of a message, and that part goes too when a hidden person wrote it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = QuotedTextTest.Messages.class, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class QuotedTextTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    /** What the patch's field reads answer for a {@link Message}, in place of Telegram's. */
    @Implements(value = BlockedSenders.class, isInAndroidSdk = false)
    public static class Messages {
        static final List<Object> REBUILT = new ArrayList<>();
        @Implementation protected static long chat(Object message) { return ((Message) message).chat; }
        @Implementation protected static long sender(Object message) { return ((Message) message).sender; }
        @Implementation protected static boolean post(Object message) { return ((Message) message).post; }
        @Implementation protected static Object quoted(Object message) {
            if (((Message) message).broken) throw new IllegalStateException("no reply");
            return ((Message) message).quoted;
        }
        @Implementation protected static boolean blocked(Object message, long peer) { return peer == BLOCKED; }
        @Implementation protected static boolean voiceOrRound(Object message) { return ((Message) message).voice; }
        @Implementation protected static void rebuild(Object message) { REBUILT.add(message); }
    }

    static final class Message {
        final long chat;
        final long sender;
        boolean post;
        boolean voice;
        boolean broken;
        Message quoted;

        Message(long chat, long sender) {
            this.chat = chat;
            this.sender = sender;
        }
    }

    private static final long GROUP = -42L;
    private static final long ANN = 42L;
    private static final long BOB = 43L;
    private static final long BLOCKED = 44L;
    private static final String PART = "a part";

    @Before public void reset() { restore(); }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.HIDE_BLOCKED_IN_GROUPS);
        Settings.HIDE_BLOCKED_IN_GROUPS.resetToDefault();
        Settings.IGNORE_LIST.resetToDefault();
        Settings.IGNORED_USERS.resetToDefault();
        Settings.HIDDEN_VOICES.resetToDefault();
        Messages.REBUILT.clear();
        HookStatus.clear();
        BlockedSenders.resetForTests();
    }

    @Test public void aPartOfWhatABlockedPersonWroteGoesWithTheRestOfIt() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        assertNull(BlockedSenders.quotedText(answer(BOB, said(BLOCKED)), PART));
        assertEquals("someone else's stays", PART, BlockedSenders.quotedText(answer(BOB, said(ANN)), PART));
        assertTrue(report(), report().contains("quoted part hidden"));

        Message alone = new Message(BLOCKED, BOB);
        alone.quoted = new Message(BLOCKED, BLOCKED);
        assertEquals("a private chat keeps it", PART, BlockedSenders.quotedText(alone, PART));
        Message channel = answer(BOB, said(BLOCKED));
        channel.quoted.post = true;
        assertEquals("a channel's post keeps it", PART, BlockedSenders.quotedText(channel, PART));
    }

    @Test public void theIgnoreListsPeopleAndTheirVoiceMessagesGoTheSameWay() {
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        assertNull(BlockedSenders.quotedText(answer(BOB, said(ANN)), PART));
        assertEquals("blocking is off", PART, BlockedSenders.quotedText(answer(ANN, said(BLOCKED)), PART));

        IgnoredUsers.setVoice(GROUP, BOB, true);
        Message caption = said(BOB);
        assertEquals("what they wrote stays", PART, BlockedSenders.quotedText(answer(ANN, caption), PART));
        caption.voice = true;
        assertNull("a voice message's caption goes with it", BlockedSenders.quotedText(answer(ANN, caption), PART));
    }

    @Test public void offPausedOrUnreadableTelegramsOwnTextIsHandedBack() {
        Message answer = answer(BOB, said(BLOCKED));
        assertEquals("both off", PART, BlockedSenders.quotedText(answer, PART));
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        assertNull(BlockedSenders.quotedText(answer, null));
        assertEquals("", BlockedSenders.quotedText(answer, ""));
        assertEquals(PART, BlockedSenders.quotedText(null, PART));
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), PART, BlockedSenders.quotedText(answer, PART));
            PauseForTests.resume();
        }
        answer.broken = true;
        assertEquals("a message that can't be read", PART, BlockedSenders.quotedText(answer, PART));
        assertTrue(report(), report().contains("quoted part"));
        SettingReadsForTests.breakReads(Settings.HIDE_BLOCKED_IN_GROUPS);
        assertEquals("an unreadable switch", PART, BlockedSenders.quotedText(answer(BOB, said(BLOCKED)), PART));
    }

    @Test public void aReplyShownBeforeItsMessageCameInIsBuiltAgainOnce() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        Message early = answer(BOB, null);
        Message whole = answer(BOB, null);
        assertEquals("nobody knows yet who wrote it", PART, BlockedSenders.quotedText(early, PART));
        assertEquals(PART, BlockedSenders.quotedText(early, PART));
        assertFalse(BlockedSenders.hideReply(early));
        assertTrue(Messages.REBUILT.isEmpty());

        early.quoted = said(BLOCKED);
        whole.quoted = said(BLOCKED);
        assertTrue("one that showed no part is left alone", BlockedSenders.hideReply(whole));
        assertTrue(Messages.REBUILT.isEmpty());
        assertTrue(BlockedSenders.hideReply(early));
        assertEquals(List.of(early), Messages.REBUILT);
        assertNull(BlockedSenders.quotedText(early, PART));
        assertTrue("built again once, not every time it draws", BlockedSenders.hideReply(early));
        assertEquals(1, Messages.REBUILT.size());
    }

    @Test public void aReplyToSomeoneElseOrOutsideAGroupIsntBuiltAgain() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        Message other = answer(BOB, null);
        assertEquals(PART, BlockedSenders.quotedText(other, PART));
        other.quoted = said(ANN);
        assertFalse(BlockedSenders.hideReply(other));

        Message alone = new Message(BLOCKED, BOB);
        assertEquals(PART, BlockedSenders.quotedText(alone, PART));
        alone.quoted = said(BLOCKED);
        assertTrue(BlockedSenders.hideReply(alone));
        assertTrue(Messages.REBUILT.isEmpty());
    }

    @Test public void onlySoManyWait() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        List<Message> waiting = new ArrayList<>();
        for (int i = 0; i <= BlockedSenders.AWAITED_KEPT; i++) {
            waiting.add(answer(BOB, null));
            BlockedSenders.quotedText(waiting.get(i), PART);
        }
        for (Message message : waiting) {
            message.quoted = said(BLOCKED);
            assertTrue(BlockedSenders.hideReply(message));
        }
        assertEquals("the oldest went", waiting.subList(1, waiting.size()), Messages.REBUILT);
    }

    private static Message said(long sender) { return new Message(GROUP, sender); }

    private static Message answer(long sender, Message quoted) {
        Message answer = said(sender);
        answer.quoted = quoted;
        return answer;
    }

    private static String report() { return String.join("\n", HookStatus.report()); }
}

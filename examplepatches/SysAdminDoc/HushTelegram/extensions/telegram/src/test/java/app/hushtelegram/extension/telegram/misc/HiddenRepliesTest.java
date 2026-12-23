/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

/** What others write in a group in answer to someone left out of it, with Hide replies to hidden people on. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = HiddenRepliesTest.Messages.class, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class HiddenRepliesTest {
    private static final long GROUP = -1001234567890L;
    private static final long ELSEWHERE = -1009876543210L;
    private static final long HIDDEN = 42L;
    private static final long FRIEND = 7L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** What the patch's field reads answer for a {@link Message}, in place of Telegram's. */
    @Implements(value = BlockedSenders.class, isInAndroidSdk = false)
    public static class Messages {
        static final Set<Long> blocked = new HashSet<>();
        @Implementation protected static long chat(Object message) { return ((Message) message).chat; }
        @Implementation protected static long sender(Object message) { return ((Message) message).sender; }
        @Implementation protected static boolean post(Object message) { return ((Message) message).post; }
        @Implementation protected static Object quoted(Object message) { return ((Message) message).quoted; }
        @Implementation protected static int account(Object message) { return ((Message) message).account; }
        @Implementation protected static int messageId(Object message) { return ((Message) message).id; }
        @Implementation protected static boolean blocked(Object message, long peer) { return blocked.contains(peer); }
        @Implementation protected static boolean voiceOrRound(Object message) { return ((Message) message).voice; }
        @Implementation protected static boolean own(Object message) { return ((Message) message).own; }
        @Implementation protected static boolean wrote(Object message) { return !((Message) message).service; }
        @Implementation protected static int answeredId(Object message) { return ((Message) message).answers; }
    }

    static final class Message {
        final long chat;
        final int id;
        final long sender;
        int account;
        boolean post;
        boolean own;
        boolean service;
        boolean voice;
        Message quoted;
        int answers;

        Message(long chat, int id, long sender) {
            this.chat = chat;
            this.id = id;
            this.sender = sender;
        }

        /** An answer whose answered message is filled in, as on a page that was loaded. */
        Message to(Message answered) {
            quoted = answered;
            answers = answered.id;
            return this;
        }

        /** An answer that has just come in, so only the ID of what it answers is known. */
        Message toId(int answered) {
            answers = answered;
            return this;
        }
    }

    @Before public void reset() { restore(); }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.HIDE_BLOCKED_REPLIES);
        Settings.HIDE_BLOCKED_REPLIES.resetToDefault();
        Settings.HIDE_BLOCKED_IN_GROUPS.resetToDefault();
        Settings.IGNORE_LIST.resetToDefault();
        Settings.IGNORED_USERS.resetToDefault();
        Settings.IGNORED_IN_GROUPS.resetToDefault();
        Settings.HIDDEN_VOICES.resetToDefault();
        Messages.blocked.clear();
        HookStatus.clear();
        BlockedSenders.resetPaging();
        BlockedSenders.resetForTests();
    }

    /** Blocks {@link #HIDDEN} and turns both switches on. */
    private static void blocking() {
        Messages.blocked.add(HIDDEN);
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        Settings.HIDE_BLOCKED_REPLIES.save(true);
    }

    private static boolean leftOut(Message message) {
        return BlockedSenders.type(message, 3) != 3;
    }

    private static boolean quiet(Message message) {
        return BlockedSenders.skipNotification(message, false);
    }

    @Test public void offByDefaultAnswersToABlockedPersonStay() {
        assertFalse(Settings.HIDE_BLOCKED_REPLIES.get());
        Messages.blocked.add(HIDDEN);
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        Message theirs = new Message(GROUP, 10, HIDDEN);
        assertTrue("their own message goes, as before", leftOut(theirs));
        assertFalse(leftOut(new Message(GROUP, 11, FRIEND).to(theirs)));
        assertFalse(leftOut(new Message(GROUP, 12, FRIEND).toId(10)));
        assertFalse(quiet(new Message(GROUP, 12, FRIEND).toId(10)));
        assertNull("nothing is remembered while it's off", HiddenReplies.author(0, GROUP, 10));
    }

    @Test public void alone_theSwitchHidesNothing() {
        Messages.blocked.add(HIDDEN);
        Settings.IGNORED_USERS.save("42");
        Settings.HIDE_BLOCKED_REPLIES.save(true);
        Message theirs = new Message(GROUP, 10, HIDDEN);
        assertFalse(leftOut(theirs));
        assertFalse(leftOut(new Message(GROUP, 11, FRIEND).to(theirs)));
        assertFalse(quiet(new Message(GROUP, 11, FRIEND).to(theirs)));
    }

    @Test public void onAnAnswerToABlockedPersonGoesAndDoesntNotify() {
        blocking();
        Message theirs = new Message(GROUP, 10, HIDDEN);
        Message answer = new Message(GROUP, 11, FRIEND).to(theirs);
        assertTrue(leftOut(answer));
        assertTrue(quiet(answer));
        Message friends = new Message(GROUP, 12, FRIEND);
        assertFalse("a message that answers nobody", leftOut(friends));
        assertFalse(quiet(friends));
        assertFalse("an answer to someone else", leftOut(new Message(GROUP, 13, 8L).to(friends)));
        assertFalse("an answer to an answer that went", leftOut(new Message(GROUP, 14, 8L).to(answer)));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("reply to a hidden person left out 1"));
        assertTrue(report, report.contains("notification of a reply to a hidden person skipped 1"));
    }

    @Test public void yourOwnAnswersStay() {
        blocking();
        Message theirs = new Message(GROUP, 10, HIDDEN);
        Message mine = new Message(GROUP, 11, FRIEND).to(theirs);
        mine.own = true;
        assertFalse(leftOut(mine));
        assertTrue(leftOut(theirs));
        Message sent = new Message(GROUP, 12, FRIEND).toId(10);
        sent.own = true;
        assertFalse(leftOut(sent));
    }

    @Test public void privateChatsAndChannelPostsStay() {
        blocking();
        assertFalse("a private chat", leftOut(new Message(HIDDEN, 11, FRIEND).to(new Message(HIDDEN, 10, HIDDEN))));
        Message post = new Message(GROUP, 12, FRIEND).to(new Message(GROUP, 10, HIDDEN));
        post.post = true;
        assertFalse("a channel's post", leftOut(post));
    }

    @Test public void aTopicOpenedByABlockedPersonKeepsItsMessages() {
        blocking();
        // Every message in a topic answers the service line that opened it.
        Message opened = new Message(GROUP, 20, HIDDEN);
        opened.service = true;
        assertTrue("the line itself goes, as before", leftOut(opened));
        assertFalse(leftOut(new Message(GROUP, 21, FRIEND).to(opened)));
        assertFalse(leftOut(new Message(GROUP, 22, FRIEND).toId(20)));
    }

    @Test public void anAnswerThatJustCameInGoesOnceTheAnsweredMessageWasLeftOut() {
        blocking();
        Message answer = new Message(GROUP, 11, FRIEND).toId(10);
        assertFalse("this phone hasn't seen message 10", leftOut(answer));
        assertTrue("Telegram looks at message 10", leftOut(new Message(GROUP, 10, HIDDEN)));
        assertTrue(leftOut(answer));
        assertTrue(quiet(answer));
        assertFalse("another group's message 10", leftOut(new Message(ELSEWHERE, 11, FRIEND).toId(10)));
        Message second = new Message(GROUP, 11, FRIEND).toId(10);
        second.account = 1;
        assertFalse("another account's", leftOut(second));
    }

    @Test public void aNotificationSkippedInTheBackgroundIsRememberedToo() {
        blocking();
        assertTrue(quiet(new Message(GROUP, 10, HIDDEN)));
        assertTrue(quiet(new Message(GROUP, 11, FRIEND).toId(10)));
    }

    @Test public void takingSomeoneOffTheListBringsTheAnswersBack() {
        blocking();
        assertTrue(leftOut(new Message(GROUP, 10, HIDDEN)));
        assertTrue(leftOut(new Message(GROUP, 11, FRIEND).toId(10)));
        Messages.blocked.clear();
        assertFalse(leftOut(new Message(GROUP, 11, FRIEND).toId(10)));
        assertFalse(leftOut(new Message(GROUP, 11, FRIEND).to(new Message(GROUP, 10, HIDDEN))));
    }

    @Test public void theIgnoreListsPeopleCountInTheirGroups() {
        Settings.HIDE_BLOCKED_REPLIES.save(true);
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save("42");
        Message theirs = new Message(GROUP, 10, HIDDEN);
        assertTrue(leftOut(theirs));
        assertTrue(leftOut(new Message(GROUP, 11, FRIEND).to(theirs)));
        assertTrue(quiet(new Message(GROUP, 12, FRIEND).toId(10)));
        assertFalse(leftOut(new Message(GROUP, 13, FRIEND).to(new Message(GROUP, 9, 8L))));
    }

    @Test public void aGroupsPreviewSkipsTheAnswersAsWell() {
        Settings.HIDE_BLOCKED_REPLIES.save(true);
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save("42");
        Message friends = new Message(GROUP, 9, FRIEND);
        assertFalse(leftOut(friends));
        Message theirs = new Message(GROUP, 10, HIDDEN);
        ArrayList<?> shown = BlockedSenders.preview(new ArrayList<>(Arrays.asList(new Message(GROUP, 11, 8L).to(theirs))));
        assertNotNull(shown);
        assertSame("the newest one anyone can see", friends, shown.get(0));
        Settings.HIDE_BLOCKED_REPLIES.save(false);
        Message answer = new Message(GROUP, 12, 8L).to(theirs);
        ArrayList<?> asked = new ArrayList<>(Arrays.asList(answer));
        assertSame("off, the answer is the preview", asked, BlockedSenders.preview(asked));
    }

    @Test public void aPauseOrAnUnreadableSwitchKeepsTheAnswers() {
        blocking();
        Message answer = new Message(GROUP, 11, FRIEND).to(new Message(GROUP, 10, HIDDEN));
        SettingReadsForTests.breakReads(Settings.HIDE_BLOCKED_REPLIES);
        assertFalse(leftOut(answer));
        assertFalse(quiet(answer));
        assertTrue("the person's own message still goes", leftOut(new Message(GROUP, 10, HIDDEN)));
        SettingReadsForTests.mend(Settings.HIDE_BLOCKED_REPLIES);
        assertTrue(leftOut(answer));
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse(HiddenReplies.on());
        assertFalse(leftOut(answer));
    }

    @Test public void onlyTheLatestOnesAreRemembered() {
        for (int id = 1; id <= HiddenReplies.KEPT + 5; id++) HiddenReplies.leftOut(0, GROUP, id, HIDDEN, false);
        assertNull(HiddenReplies.author(0, GROUP, 5));
        assertEquals(HIDDEN, HiddenReplies.author(0, GROUP, 6).sender);
        assertEquals(HIDDEN, HiddenReplies.author(0, GROUP, HiddenReplies.KEPT + 5).sender);
        HiddenReplies.leftOut(0, GROUP, -3, HIDDEN, false);
        assertNull("a message still sending has no ID others answer", HiddenReplies.author(0, GROUP, -3));
    }
}

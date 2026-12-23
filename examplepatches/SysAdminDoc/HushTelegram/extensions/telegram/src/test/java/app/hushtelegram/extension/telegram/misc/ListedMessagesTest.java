/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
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
import org.robolectric.shadows.ShadowLooper;

/** What an open group already lists, once its sender is blocked or ignored. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {ListedMessagesTest.Messages.class, ListedMessagesTest.Chats.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class ListedMessagesTest {
    private static final long GROUP = -1001234567890L;
    private static final long OTHER = -1009876543210L;
    private static final long ANN = 42L;
    private static final long BOB = 7L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** What the patch's field reads answer for a {@link Message}, in place of Telegram's. */
    @Implements(value = BlockedSenders.class, isInAndroidSdk = false)
    public static class Messages {
        static final Set<Long> blocked = new HashSet<>();
        @Implementation protected static long chat(Object message) { return ((Message) message).chat; }
        @Implementation protected static long sender(Object message) { return ((Message) message).sender; }
        @Implementation protected static boolean post(Object message) { return ((Message) message).post; }
        @Implementation protected static Object quoted(Object message) { return null; }
        @Implementation protected static int account(Object message) { return ((Message) message).account; }
        @Implementation protected static int messageId(Object message) { return ((Message) message).id; }
        @Implementation protected static boolean blocked(Object message, long peer) { return blocked.contains(peer); }
        @Implementation protected static boolean voiceOrRound(Object message) { return ((Message) message).voice; }
        @Implementation protected static boolean own(Object message) { return ((Message) message).own; }
        @Implementation protected static boolean wrote(Object message) { return true; }
        @Implementation protected static int answeredId(Object message) { return ((Message) message).answers; }
    }

    /** The notice the open chats get. */
    @Implements(value = ListedMessages.class, isInAndroidSdk = false)
    public static class Chats {
        static final List<String> gone = new ArrayList<>();
        @Implementation protected static boolean apart(Object message) { return ((Message) message).apart; }
        @Implementation protected static void vanish(Object message, ArrayList<Integer> ids) {
            gone.add(((Message) message).account + " " + ((Message) message).chat + " " + ids);
        }
    }

    private static final class Message {
        final long chat;
        final int id;
        final long sender;
        int account;
        boolean post;
        boolean own;
        boolean voice;
        boolean apart;
        int answers;

        Message(long chat, int id, long sender) {
            this.chat = chat;
            this.id = id;
            this.sender = sender;
        }
    }

    /** What the open chats list, held as they'd hold it. */
    private final List<Message> open = new ArrayList<>();

    @Before public void reset() { restore(); }

    @After public void restore() {
        PauseForTests.resume();
        for (var setting : Arrays.asList(Settings.HIDE_BLOCKED_REPLIES, Settings.HIDE_BLOCKED_IN_GROUPS, Settings.IGNORE_LIST)) setting.resetToDefault();
        for (var list : Arrays.asList(Settings.IGNORED_USERS, Settings.IGNORED_IN_GROUPS, Settings.HIDDEN_VOICES)) list.resetToDefault();
        ShadowLooper.idleMainLooper();
        Messages.blocked.clear();
        Chats.gone.clear();
        open.clear();
        HookStatus.clear();
        BlockedSenders.resetPaging();
        BlockedSenders.resetForTests();
    }

    /** Lists [message] in an open chat, which asks for its type first. */
    private Message list(Message message) {
        open.add(message);
        assertEquals("it's listed", 3, BlockedSenders.type(message, 3));
        return message;
    }

    private Message list(long chat, int id, long sender) {
        return list(new Message(chat, id, sender));
    }

    /** What left the open chats since the last look. */
    private static List<String> gone() {
        ShadowLooper.idleMainLooper();
        List<String> gone = new ArrayList<>(Chats.gone);
        Chats.gone.clear();
        return gone;
    }

    private static List<String> none() { return Collections.emptyList(); }

    @Test public void blockingSomeoneTakesTheirMessagesOutOfTheOpenGroup() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        list(GROUP, 10, ANN);
        list(GROUP, 11, BOB);
        list(GROUP, 12, ANN);
        list(OTHER, 5, ANN);
        ListedMessages.blockedListChanged();
        assertEquals("nobody is blocked yet", none(), gone());

        Messages.blocked.add(ANN);
        ListedMessages.blockedListChanged();
        assertEquals("each group in one notice", Arrays.asList("0 " + GROUP + " [10, 12]", "0 " + OTHER + " [5]"), gone());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("listed messages left an open chat 2"));

        ListedMessages.blockedListChanged();
        assertEquals("once is enough", none(), gone());
    }

    @Test public void eachAccountsMessagesGoByThemselves() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        list(GROUP, 10, ANN);
        Message second = new Message(GROUP, 10, ANN);
        second.account = 1;
        list(second);
        Messages.blocked.add(ANN);
        ListedMessages.blockedListChanged();
        assertEquals(Arrays.asList("0 " + GROUP + " [10]", "1 " + GROUP + " [10]"), gone());
    }

    @Test public void ignoringSomeoneTakesTheirMessagesOutAtOnce() {
        Settings.IGNORE_LIST.save(true);
        list(GROUP, 10, ANN);
        list(GROUP, 11, BOB);
        list(OTHER, 5, ANN);
        assertTrue(IgnoredUsers.setIn(GROUP, ANN, true));
        assertEquals("in the one group", Collections.singletonList("0 " + GROUP + " [10]"), gone());
        assertTrue(IgnoredUsers.set(ANN, true));
        assertEquals("then everywhere", Collections.singletonList("0 " + OTHER + " [5]"), gone());
        assertTrue(IgnoredUsers.set(ANN, false));
        assertEquals("and taking them off removes nothing", none(), gone());
    }

    @Test public void hidingSomeonesVoiceMessagesTakesOnlyThoseOut() {
        Settings.IGNORE_LIST.save(true);
        Message said = new Message(GROUP, 10, ANN);
        said.voice = true;
        list(said);
        list(GROUP, 11, ANN);
        assertTrue(IgnoredUsers.setVoice(GROUP, ANN, true));
        assertEquals(Collections.singletonList("0 " + GROUP + " [10]"), gone());
    }

    @Test public void answersToThemGoTooWhileThoseAreHidden() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        // The answer was listed first, and it knows only the ID of what it answers.
        Message answer = new Message(GROUP, 11, BOB);
        answer.answers = 10;
        Message mine = new Message(GROUP, 12, BOB);
        mine.answers = 10;
        mine.own = true;
        list(answer);
        list(mine);
        list(GROUP, 10, ANN);
        Messages.blocked.add(ANN);
        ListedMessages.blockedListChanged();
        assertEquals("their own alone", Collections.singletonList("0 " + GROUP + " [10]"), gone());

        Settings.HIDE_BLOCKED_REPLIES.save(true);
        list(GROUP, 20, 8L);
        Message second = new Message(GROUP, 21, BOB);
        second.answers = 20;
        list(second);
        Messages.blocked.add(8L);
        ListedMessages.blockedListChanged();
        assertEquals("with the answer to them", Collections.singletonList("0 " + GROUP + " [20, 21]"), gone());
    }

    @Test public void whatTheOpenChatNumbersApartStays() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        Message scheduled = new Message(GROUP, 10, ANN);
        scheduled.apart = true;
        list(scheduled);
        list(GROUP, -5, ANN);
        Message post = new Message(GROUP, 12, ANN);
        post.post = true;
        list(post);
        list(ANN, 13, ANN);
        Messages.blocked.add(ANN);
        ListedMessages.blockedListChanged();
        assertEquals("a scheduled one, one still sending, a channel's post and a private chat", none(), gone());
    }

    @Test public void offAndPausedRememberAndTakeOutNothing() {
        list(GROUP, 10, ANN);
        assertEquals("nothing is remembered while both switches are off", 0, ListedMessages.countForTests());
        Messages.blocked.add(ANN);
        ListedMessages.blockedListChanged();
        assertEquals(none(), gone());

        Messages.blocked.clear();
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        list(GROUP, 11, ANN);
        assertEquals(1, ListedMessages.countForTests());
        Messages.blocked.add(ANN);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        ListedMessages.blockedListChanged();
        assertEquals("paused", none(), gone());
    }

    @Test public void onlySoManyAreRemembered() {
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        for (int id = 1; id <= ListedMessages.KEPT + 5; id++) list(GROUP, id, id <= 6 ? ANN : BOB);
        assertEquals(ListedMessages.KEPT, ListedMessages.countForTests());
        Messages.blocked.add(ANN);
        ListedMessages.blockedListChanged();
        assertEquals("the earliest listed went first", Collections.singletonList("0 " + GROUP + " [6]"), gone());
    }
}

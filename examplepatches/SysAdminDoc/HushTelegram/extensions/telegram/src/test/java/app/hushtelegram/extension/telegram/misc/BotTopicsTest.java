/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.os.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

/** A bot with topics opens on the list of them, View as messages keeps it a chat, View as topics brings the list back (#134). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {BotTopicsTest.Menu.class, BotTopicsTest.Screens.class})
public class BotTopicsTest {
    private static final long BOT = 77, EMPTY = 78, PLAIN_BOT = 79;
    private static final String COULDNT = "Couldn't switch the view. Try again.";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        restore();
        Utils.setContext(RuntimeEnvironment.getApplication());
        PatchFamilyForTests.inBuild(PatchFamily.MY_MESSAGES);
        Screens.bots.put(BOT, "Support bot");
        Screens.bots.put(EMPTY, "New bot");
        Screens.none.add(EMPTY);
    }

    @After public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        Settings.BOT_TOPICS.resetToDefault();
        Settings.BOT_TOPICS_AS_CHAT.resetToDefault();
        Settings.ADMIN_TOOLS.resetToDefault();
        BotTopics.resetForTests();
        MyMessages.resetForTests();
        Screens.bots.clear();
        Screens.none.clear();
        HookStatus.clear();
        ShadowToast.reset();
    }

    private static Bundle arguments(long user) {
        Bundle arguments = new Bundle();
        arguments.putLong("user_id", user);
        return arguments;
    }

    private static Chat chat(long user) {
        Chat chat = new Chat();
        chat.arguments = arguments(user);
        chat.dialog = user;
        return chat;
    }

    private static Topics topics(long dialog) {
        Topics list = new Topics();
        list.dialog = dialog;
        return list;
    }

    private static void idle(long ms) {
        ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test public void offByDefaultLeavesEveryScreenAlone() {
        assertFalse(Settings.BOT_TOPICS.get());
        Chat chat = chat(BOT);
        assertSame(chat, BotTopics.opens(null, chat));
        MyMessages.headerMenu(chat);
        assertTrue(chat.items.isEmpty());
        Topics list = topics(-BOT);
        BotTopics.listShown(list);
        assertNull("the title stays Telegram's", list.title);
        assertFalse("View as messages stays Telegram's", BotTopics.listClick(list, 1));
        assertTrue(list.opened.isEmpty());
    }

    @Test public void aTapOnABotWithTopicsOpensTheListInTheChatsPlace() {
        Settings.BOT_TOPICS.save(true);
        Object opened = BotTopics.opens(null, chat(BOT));
        assertTrue(opened instanceof Topics);
        assertEquals("the list takes a bot as a negative chat", -BOT, ((Topics) opened).dialog);
        assertTrue(report().contains("bot topics opened"));

        Chat fromFolder = chat(BOT);
        fromFolder.arguments.putInt("dialog_folder_id", 1);
        fromFolder.arguments.putInt("dialog_filter_id", 4);
        assertTrue("a tap in the archive or a folder says so too", BotTopics.opens(null, fromFolder) instanceof Topics);
    }

    @Test public void everythingElseOpensAsBefore() {
        Settings.BOT_TOPICS.save(true);
        Chat message = chat(BOT);
        message.arguments.putInt("message_id", 5);
        Chat search = chat(BOT);
        search.arguments.putString("search_string", "x");
        Chat group = new Chat();
        group.arguments = new Bundle();
        group.arguments.putLong("chat_id", 12);
        Chat onTopic = chat(BOT);
        onTopic.arguments = null;
        Object other = new Object();
        for (Object screen : Arrays.asList(message, search, group, onTopic, chat(PLAIN_BOT), chat(EMPTY), other)) {
            assertSame(screen, BotTopics.opens(null, screen));
        }
        assertNull(BotTopics.opens(null, null));
        assertFalse(report().contains("bot topics opened"));

        Chat broken = chat(BOT);
        broken.fail = true;
        assertSame("a screen that throws still opens", broken, BotTopics.opens(null, broken));
    }

    @Test public void theListPassesABotOnAsAPerson() {
        Bundle bundle = new Bundle();
        BotTopics.peer(bundle, "chat_id", -BOT);
        assertEquals(BOT, bundle.getLong("user_id"));
        assertFalse(bundle.containsKey("chat_id"));

        Bundle group = new Bundle();
        BotTopics.peer(group, "chat_id", 12);
        assertEquals("a group with topics stays a group with everything off", 12, group.getLong("chat_id"));
        assertFalse(group.containsKey("user_id"));
        BotTopics.peer(group, "topic_id", -3);
        assertEquals(-3, group.getLong("topic_id"));
    }

    @Test public void theListGetsTheBotsNameAndAGroupsKeepsItsOwn() {
        Settings.BOT_TOPICS.save(true);
        Topics list = topics(-BOT);
        BotTopics.listShown(list);
        assertEquals("Support bot", list.title);
        Topics group = topics(12);
        BotTopics.listShown(group);
        assertNull(group.title);
        Topics picking = topics(0);
        BotTopics.listShown(picking);
        assertNull("a list open to pick a topic", picking.title);
        BotTopics.listShown(null);
        idle(10_000);
        assertTrue("a bot that has topics stays on its list", list.opened.isEmpty());
    }

    @Test public void aListThatTurnsOutEmptyGivesWayToTheChatOnce() {
        Settings.BOT_TOPICS.save(true);
        Topics list = (Topics) BotTopics.opens(null, chat(BOT));
        BotTopics.listShown(list);
        idle(10_000);
        assertTrue(list.opened.isEmpty());

        // The topics finish loading and there are none, while the list still slides in.
        Screens.none.add(BOT);
        list.last = false;
        BotTopics.listShown(list);
        idle(BotTopics.LEAVE_WAIT * 2L);
        assertTrue("never while another screen is on top", list.opened.isEmpty());
        list.last = true;
        list.refusals = 1;
        idle(BotTopics.LEAVE_WAIT * 2L);
        assertEquals("a refused try is made again", Collections.singletonList(BOT), list.opened);
        BotTopics.listShown(list);
        idle(10_000);
        assertEquals("once", 1, list.opened.size());
        assertEquals("the bot isn't kept as a chat by that", "", Settings.BOT_TOPICS_AS_CHAT.get());
        assertTrue(report().contains("bot without topics opened as a chat"));
    }

    @Test public void anEmptyListYouLeftIsLeftAlone() {
        Settings.BOT_TOPICS.save(true);
        Topics list = (Topics) BotTopics.opens(null, chat(BOT));
        Screens.none.add(BOT);
        list.last = false;
        BotTopics.listShown(list);
        idle(BotTopics.LEAVE_WAIT * (BotTopics.LEAVE_TRIES + 1L));
        list.last = true;
        idle(10_000);
        assertTrue("the tries run out", list.opened.isEmpty());

        // A list you opened yourself from the chat's menu was never put in the chat's place.
        Topics own = topics(-EMPTY);
        BotTopics.listShown(own);
        idle(10_000);
        assertEquals("New bot", own.title);
        assertTrue(own.opened.isEmpty());
    }

    @Test public void viewAsMessagesOpensTheChatAndKeepsItThatWay() {
        Settings.BOT_TOPICS.save(true);
        Topics list = topics(-BOT);
        assertFalse("the list's other choices are Telegram's", BotTopics.listClick(list, 2));
        assertTrue(BotTopics.listClick(list, 1));
        assertEquals(Collections.singletonList(BOT), list.opened);
        assertTrue(BotTopics.asChat(BOT));
        Chat chat = chat(BOT);
        assertSame("from now on a tap opens the chat", chat, BotTopics.opens(null, chat));

        Topics group = topics(12);
        assertFalse("a group's goes to Telegram", BotTopics.listClick(group, 1));
        assertTrue(group.opened.isEmpty());
    }

    @Test public void viewAsMessagesThatDoesntOpenSaysSo() {
        Settings.BOT_TOPICS.save(true);
        Topics list = topics(-BOT);
        list.refusals = 1;
        assertTrue("still ours, or Telegram asks its server about a group that isn't one", BotTopics.listClick(list, 1));
        ShadowLooper.idleMainLooper();
        assertEquals(COULDNT, ShadowToast.getTextOfLatestToast());

        ShadowToast.reset();
        Topics broken = topics(-BOT);
        broken.fail = true;
        assertTrue(BotTopics.listClick(broken, 1));
        ShadowLooper.idleMainLooper();
        assertEquals(COULDNT, ShadowToast.getTextOfLatestToast());
    }

    @Test public void aBotsChatGetsTheItemOnceWithMyMessagesOff() {
        Settings.BOT_TOPICS.save(true);
        assertFalse(Settings.MY_MESSAGES.get());
        Chat chat = chat(BOT);
        MyMessages.headerMenu(chat);
        MyMessages.headerMenu(chat);
        assertEquals(Collections.singletonList(BotTopics.ITEM + " View as topics"), chat.items);

        Chat person = chat(PLAIN_BOT);
        MyMessages.headerMenu(person);
        assertTrue("a bot or person without topics", person.items.isEmpty());
        Chat group = chat(-12);
        MyMessages.headerMenu(group);
        assertTrue(group.items.isEmpty());
        Chat bare = chat(BOT);
        bare.hasHeader = false;
        MyMessages.headerMenu(bare);
        assertTrue("a chat that built no menu", bare.items.isEmpty());
    }

    @Test public void viewAsTopicsBringsTheListBack() {
        Settings.BOT_TOPICS.save(true);
        BotTopics.keepAsChat(BOT, true);
        BotTopics.keepAsChat(EMPTY, true);
        Chat chat = chat(BOT);
        assertTrue(MyMessages.headerClick(chat, BotTopics.ITEM));
        assertEquals(1, chat.lists);
        assertFalse(BotTopics.asChat(BOT));
        assertTrue("the other bot stays a chat", BotTopics.asChat(EMPTY));
        assertTrue(BotTopics.opens(null, chat(BOT)) instanceof Topics);

        Chat empty = chat(EMPTY);
        assertTrue(MyMessages.headerClick(empty, BotTopics.ITEM));
        ShadowLooper.idleMainLooper();
        assertEquals("This bot has no topics yet.", ShadowToast.getTextOfLatestToast());
        assertEquals(0, empty.lists);

        ShadowToast.reset();
        Chat broken = chat(BOT);
        broken.fail = true;
        assertTrue(MyMessages.headerClick(broken, BotTopics.ITEM));
        ShadowLooper.idleMainLooper();
        assertEquals(COULDNT, ShadowToast.getTextOfLatestToast());
    }

    @Test public void theBotsKeptAsChatsStayWithinTheLimit() {
        for (long bot = 1; bot <= IgnoredUsers.LIMIT + 2L; bot++) BotTopics.keepAsChat(bot, true);
        assertFalse("the oldest picks go first", BotTopics.asChat(1) || BotTopics.asChat(2));
        assertTrue(BotTopics.asChat(3) && BotTopics.asChat(IgnoredUsers.LIMIT + 2L));
        BotTopics.keepAsChat(3, true);
        BotTopics.keepAsChat(IgnoredUsers.LIMIT + 3L, true);
        assertTrue("a bot picked again counts as the newest", BotTopics.asChat(3));
        assertFalse(BotTopics.asChat(4));
    }

    @Test public void pausedOrNotInTheBuildLeavesTelegramAlone() {
        Settings.BOT_TOPICS.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertStock();
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.inBuild(PatchFamily.CHAT_TYPE_FOLDERS);
        assertStock();
    }

    private static void assertStock() {
        Chat chat = chat(BOT);
        assertSame(chat, BotTopics.opens(null, chat));
        MyMessages.headerMenu(chat);
        assertTrue(chat.items.isEmpty());
        assertTrue("an item left in an open menu is still ours", MyMessages.headerClick(chat, BotTopics.ITEM));
        assertEquals("and does nothing", 0, chat.lists);
        Topics list = topics(-BOT);
        BotTopics.listShown(list);
        assertNull(list.title);
        assertFalse(BotTopics.listClick(list, 1));
    }

    /** A chat screen as the stubs see it: what it was opened with, its dialog and the items its menu got. */
    static final class Chat {
        Bundle arguments;
        long dialog;
        boolean hasHeader = true;
        boolean fail;
        int lists;
        final List<String> items = new ArrayList<>();
    }

    /** A topic list: its dialog, what its title was set to and the chats opened over it. */
    static final class Topics {
        long dialog;
        String title;
        boolean last = true;
        boolean fail;
        int refusals;
        final List<Long> opened = new ArrayList<>();
    }

    @Implements(value = MyMessages.class, isInAndroidSdk = false)
    public static class Menu {
        @Implementation protected static boolean hasHeader(Object chat) { return ((Chat) chat).hasHeader; }
        @Implementation protected static boolean group(Object chat) { return false; }
        @Implementation protected static Object chatOf(Object delegate) { return delegate; }
        @Implementation protected static long dialog(Object chat) { return ((Chat) chat).dialog; }
        @Implementation protected static Object addHeaderItem(Object chat, int id, int icon, String text) {
            ((Chat) chat).items.add(id + " " + text);
            return text;
        }
    }

    @Implements(value = BotTopics.class, isInAndroidSdk = false)
    public static class Screens {
        /** The bots whose chats have topics, by name, and those of them with none yet. */
        static final Map<Long, String> bots = new HashMap<>();
        static final List<Long> none = new ArrayList<>();

        @Implementation protected static Bundle arguments(Object screen) {
            if (!(screen instanceof Chat)) return null;
            if (((Chat) screen).fail) throw new IllegalStateException("screen unavailable");
            return ((Chat) screen).arguments;
        }
        @Implementation protected static int account(Object screen) { return 0; }
        @Implementation protected static boolean bot(int account, long user) { return bots.containsKey(user); }
        @Implementation protected static String name(int account, long user) { return bots.get(user); }
        @Implementation protected static boolean empty(int account, long user) { return none.contains(user); }
        @Implementation protected static Object list(long user) { return topics(-user); }
        @Implementation protected static long listDialog(Object list) { return ((Topics) list).dialog; }
        @Implementation protected static void dress(Object list, String name) { ((Topics) list).title = name; }
        @Implementation protected static Object listOf(Object delegate) { return delegate; }
        @Implementation protected static int messagesItem() { return 1; }
        @Implementation protected static boolean openChat(Object list, long user) {
            Topics topics = (Topics) list;
            if (topics.fail) throw new IllegalStateException("screen unavailable");
            if (topics.refusals-- > 0) return false;
            topics.opened.add(user);
            return true;
        }
        @Implementation protected static boolean last(Object screen) { return ((Topics) screen).last; }
        @Implementation protected static void openList(Object chat) {
            if (((Chat) chat).fail) throw new IllegalStateException("screen unavailable");
            ((Chat) chat).lists++;
        }
    }
}

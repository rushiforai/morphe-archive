/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Tell me when read in a chat's menu at the top (#168), with the chat stood in for. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = ReadNoticesMenuTest.Host.class)
public class ReadNoticesMenuTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final long ME = 1000;
    private final ReadNoticesTest.Fake telegram = new ReadNoticesTest.Fake();

    @Before public void setUp() {
        reset();
        ReadNotices.telegram = telegram;
        telegram.selves.put(0, ME);
        telegram.selves.put(1, 2000L);
        telegram.loaded.put(5L, new ReadNotices.Chat("Alex Kim", false));
        telegram.loaded.put(ME, new ReadNotices.Chat("Me", true));
        telegram.loaded.put(8L, new ReadNotices.Chat("Weather bot", true));
        telegram.loaded.put(-70L, new ReadNotices.Chat("Book club", false));
        telegram.loaded.put(-90L, new ReadNotices.Chat("News", true));
    }

    @After public void tearDown() {
        reset();
    }

    private static void reset() {
        PauseForTests.resume();
        Settings.READ_NOTICES.resetToDefault();
        Settings.READ_NOTICES_GROUPS.resetToDefault();
        Settings.READ_NOTICES_PICKED.resetToDefault();
        RuntimeEnvironment.getApplication().getSharedPreferences(ReadNotices.PREFS, Context.MODE_PRIVATE).edit().clear().commit();
        ReadNoticesMenu.resetForTests();
        ReadNotices.resetForTests();
        HookStatus.clear();
        ShadowToast.reset();
    }

    private static void on() {
        Settings.READ_NOTICES.save(true);
        Settings.READ_NOTICES_PICKED.save(true);
    }

    /** What the tap's toast says, once its write is done. */
    private static String toast() throws Exception {
        java.util.concurrent.CountDownLatch written = new java.util.concurrent.CountDownLatch(1);
        assertTrue(Utils.runInOrderOnBackgroundThread(written::countDown));
        assertTrue(written.await(10, java.util.concurrent.TimeUnit.SECONDS));
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }

    private static Chat shown(long dialog) {
        Chat chat = new Chat(dialog);
        ReadNoticesMenu.headerMenu(chat);
        return chat;
    }

    @Test public void theItemComesOnlyWithBothSwitchesOn() {
        assertTrue(shown(5).items.isEmpty());
        Settings.READ_NOTICES.save(true);
        assertTrue("every private chat counts already", shown(5).items.isEmpty());
        Settings.READ_NOTICES_PICKED.save(true);
        Chat chat = shown(5);
        ReadNoticesMenu.headerMenu(chat);
        assertEquals("once, however often the chat updates its menu", 1, chat.items.size());
        assertEquals(ReadNoticesMenu.ITEM, chat.items.get(0).id);
        assertEquals("Tell me when read", chat.items.get(0).text);
        Settings.READ_NOTICES.save(false);
        assertTrue(shown(5).items.isEmpty());
    }

    @Test public void aChatThatCantGetANotificationHasNoItem() {
        on();
        assertTrue("Saved Messages", shown(ME).items.isEmpty());
        assertTrue("a bot", shown(8).items.isEmpty());
        assertTrue("someone Telegram hasn't loaded", shown(404).items.isEmpty());
        assertTrue("groups are off", shown(-70).items.isEmpty());
        Settings.READ_NOTICES_GROUPS.save(true);
        assertEquals(1, shown(-70).items.size());
        assertTrue("a channel", shown(-90).items.isEmpty());
        Chat bare = new Chat(5);
        bare.hasHeader = false;
        ReadNoticesMenu.headerMenu(bare);
        assertTrue("a chat that built no menu", bare.items.isEmpty());
        ReadNoticesMenu.headerMenu(null);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertTrue(reason.name(), shown(5).items.isEmpty());
            PauseForTests.resume();
        }
    }

    @Test public void aTapPicksTheChatAndTheNextTakesItBack() throws Exception {
        on();
        Chat chat = shown(5);
        assertTrue(ReadNoticesMenu.headerClick(chat, ReadNoticesMenu.ITEM));
        assertEquals("You'll be told when this chat reads your messages.", toast());
        assertEquals(Collections.singleton(5L), ReadNotices.picked(ME));
        assertEquals("the label says what a tap does now", "Stop telling me when read", chat.items.get(0).text);
        assertEquals("a chat opened again reads its pick", "Stop telling me when read", shown(5).items.get(0).text);
        Chat other = new Chat(5);
        other.account = 1;
        ReadNoticesMenu.headerMenu(other);
        assertEquals("another account has picks of its own", "Tell me when read", other.items.get(0).text);

        assertTrue(ReadNoticesMenu.headerClick(chat, ReadNoticesMenu.ITEM));
        assertEquals("You won't be told when this chat reads your messages.", toast());
        assertTrue(ReadNotices.picked(ME).isEmpty());
        assertEquals("Tell me when read", chat.items.get(0).text);
    }

    @Test public void aPickThatCouldntBeSavedSaysSo() throws Exception {
        on();
        Chat chat = shown(5);
        chat.account = 7;
        assertTrue(ReadNoticesMenu.headerClick(chat, ReadNoticesMenu.ITEM));
        assertEquals("Couldn't save the chats. Try again in a moment.", toast());
        assertTrue(ReadNoticesMenu.headerClick(null, ReadNoticesMenu.ITEM));
        assertTrue(ReadNotices.picked(ME).isEmpty());
    }

    @Test public void telegramsOwnChoicesPassThrough() {
        on();
        Chat chat = shown(5);
        for (int id : new int[]{-1, 0, 1, 13, 14, ReadsMenu.ITEM, MyMessages.ITEM, ChatReveal.SPOILERS_ITEM, ChatReveal.QUOTES_ITEM, -79}) {
            assertFalse(ReadNoticesMenu.headerClick(chat, id));
        }
        assertNull(ShadowToast.getLatestToast());
        assertTrue(ReadNotices.picked(ME).isEmpty());
    }

    static final class Chat {
        final long dialog;
        int account;
        boolean hasHeader = true;
        final List<Item> items = new ArrayList<>();

        Chat(long dialog) { this.dialog = dialog; }
    }

    static final class Item {
        final int id;
        String text;
        Item(int id, String text) { this.id = id; this.text = text; }
    }

    @Implements(value = ReadNoticesMenu.class, isInAndroidSdk = false)
    public static class Host {
        @Implementation protected static boolean hasHeader(Object chat) { return ((Chat) chat).hasHeader; }
        @Implementation protected static Object chatOf(Object delegate) { return delegate; }
        @Implementation protected static Object addHeaderItem(Object chat, int id, int icon, String text) {
            Item item = new Item(id, text);
            ((Chat) chat).items.add(item);
            return item;
        }
        @Implementation protected static void setHeaderText(Object item, String text) { ((Item) item).text = text; }
        @Implementation protected static long dialogId(Object chat) { return ((Chat) chat).dialog; }
        @Implementation protected static int account(Object chat) { return ((Chat) chat).account; }
    }
}

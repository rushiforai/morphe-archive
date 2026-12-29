/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;

/** Message history (#182): which messages get it, that it opens the chat's own search from the sender, and that it says so when it can't. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {MessageHistoryTest.Menu.class, MessageHistoryTest.Host.class}, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class MessageHistoryTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int ICON = 0x7f08066f;
    private static final long SELF = 777L, PERSON = 42L, STRANGER = 43L, GROUP = -100555L, CHANNEL = -100123L, BASIC_GROUP = -55L,
            SECRET = 0x4000000000000001L;

    /** A message as the open chat holds it, with what Telegram answers for it. */
    static final class Message {
        final int id;
        final long dialog;
        final long sender;
        boolean service;
        boolean apart;

        Message(int id, long dialog, long sender) {
            this.id = id;
            this.dialog = dialog;
            this.sender = sender;
        }
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Object selected;
        static Activity activity;

        @Implementation protected static Object selected(Object chat) { return selected; }
        @Implementation protected static Activity activity(Object chat) { return activity; }
        @Implementation protected static ArrayList<?> grouped(Object chat) { return null; }
        @Implementation protected static int id(Object message) { return ((Message) message).id; }
        @Implementation protected static long dialog(Object message) { return ((Message) message).dialog; }
        @Implementation protected static long sender(Object message) { return ((Message) message).sender; }
        @Implementation protected static int account(Object message) { return 2; }
        @Implementation protected static long selfId(int account) { return account == 2 ? SELF : 0; }
        @Implementation protected static boolean secret(long dialog) { return dialog == SECRET; }
        @Implementation protected static boolean restricted(Object message) { return false; }
        @Implementation protected static boolean blocked(Object message) { return false; }
    }

    @Implements(value = MessageHistory.class, isInAndroidSdk = false)
    public static class Host {
        static final List<String> calls = new ArrayList<>();
        static final Set<Long> known = new HashSet<>();
        static boolean searchable;
        static boolean opens;

        @Implementation protected static int icon() { return ICON; }
        @Implementation protected static boolean searchable(Object chat) { return searchable; }
        @Implementation protected static Object peer(int account, long id) {
            if (account != 2 || !known.contains(id)) return null;
            return id > 0 ? "person " + id : "group " + -id;
        }
        @Implementation protected static boolean open(Object chat, Object peer) {
            calls.add("open " + peer);
            return opens;
        }
        @Implementation protected static boolean service(Object message) { return ((Message) message).service; }
        @Implementation protected static boolean apart(Object message) { return ((Message) message).apart; }
        @Implementation protected static boolean broadcast(int account, long dialog) { return account == 2 && dialog == CHANNEL; }
    }

    private ActivityController<Activity> controller;

    @Before public void setUp() throws Exception {
        restore();
        Settings.MESSAGE_MENU_HISTORY.save(true);
        PatchFamilyForTests.installed(PatchFamily.Capability.MESSAGE_HISTORY);
        controller = Robolectric.buildActivity(Activity.class).setup();
        Menu.activity = controller.get();
        Host.known.addAll(Arrays.asList(SELF, PERSON, GROUP, CHANNEL, BASIC_GROUP));
        Host.searchable = true;
        Host.opens = true;
    }

    @After public void restore() throws Exception {
        settle();
        PauseForTests.resume();
        Settings.MESSAGE_MENU_HISTORY.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        Menu.selected = null;
        Menu.activity = null;
        Host.calls.clear();
        Host.known.clear();
        Host.searchable = false;
        Host.opens = false;
        HookStatus.clear();
        ShadowToast.reset();
        if (controller != null) {
            controller.pause().stop().destroy();
            controller = null;
        }
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private static List<Object> offered(Object message, List<Object> items, List<Object> icons) {
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        items.add("Message details");
        icons.add(0);
        MessageMenuTools.offer(new Object(), message, icons, items, options, false);
        return options;
    }

    private static boolean offered(Message message) {
        return offered(message, new ArrayList<>(), new ArrayList<>()).contains(MessageMenuTools.HISTORY);
    }

    private static void choose(Message message) throws Exception {
        Menu.selected = message;
        MessageMenu.chosen(new Object(), MessageMenuTools.HISTORY);
        settle();
    }

    @Test public void theItemSitsAboveMessageDetailsWithItsOwnNumberAndIcon() {
        List<Object> items = new ArrayList<>(), icons = new ArrayList<>();
        List<Object> options = offered(new Message(5, GROUP, PERSON), items, icons);
        assertEquals(Arrays.asList(MessageMenuTools.HISTORY, MessageMenu.DETAILS), options);
        assertEquals(Arrays.asList("Message history", "Message details"), items);
        assertEquals(Arrays.asList(ICON, 0), icons);
        assertEquals(0x48544d1d, MessageMenuTools.HISTORY);
        assertTrue("grouped under More with the other items", MessageMenuGroup.ours(MessageMenuTools.HISTORY));
        assertTrue(MessageMenuTools.owns(MessageMenuTools.HISTORY));
        assertEquals(Settings.MESSAGE_MENU_HISTORY, MessageMenuTools.setting(MessageMenuTools.HISTORY));
        assertTrue(MessageMenuTools.any());
    }

    @Test public void messagesFromSomeoneTheSearchCanPickGetIt() {
        assertTrue("a member of a group", offered(new Message(5, GROUP, PERSON)));
        assertTrue("your own message in a group", offered(new Message(5, GROUP, SELF)));
        assertTrue("a post sent as a channel in a group", offered(new Message(5, GROUP, CHANNEL)));
        assertTrue("an anonymous admin, sent as the group", offered(new Message(5, GROUP, GROUP)));
        assertTrue("a basic group", offered(new Message(5, BASIC_GROUP, PERSON)));
        assertTrue("a chat with one person", offered(new Message(5, PERSON, PERSON)));
        assertTrue("your side of that chat", offered(new Message(5, PERSON, SELF)));
    }

    @Test public void messagesWhereTheSearchCantPickOrWouldFindEverythingDont() {
        assertFalse("a channel's own post", offered(new Message(5, CHANNEL, CHANNEL)));
        assertFalse("Saved Messages", offered(new Message(5, SELF, SELF)));
        assertFalse("a secret chat", offered(new Message(5, SECRET, PERSON)));
        assertFalse("not sent yet", offered(new Message(-3, GROUP, SELF)));
        assertFalse("no sender", offered(new Message(5, GROUP, 0)));
        assertFalse("a sender the app doesn't know", offered(new Message(5, GROUP, STRANGER)));
        Message joined = new Message(5, GROUP, PERSON);
        joined.service = true;
        assertFalse("a service message", offered(joined));
        Message scheduled = new Message(5, GROUP, SELF);
        scheduled.apart = true;
        assertFalse("scheduled or a quick reply", offered(scheduled));
        Host.searchable = false;
        assertFalse("a chat screen without its search bar", offered(new Message(5, GROUP, PERSON)));
    }

    @Test public void choosingItOpensTheChatsSearchFromTheSenderOnceTheMenuHasClosed() throws Exception {
        Menu.selected = new Message(5, GROUP, PERSON);
        MessageMenu.chosen(new Object(), MessageMenuTools.HISTORY);
        assertEquals("nothing while the menu is still closing", Collections.emptyList(), Host.calls);
        settle();
        assertEquals(Collections.singletonList("open person " + PERSON), Host.calls);

        Host.calls.clear();
        choose(new Message(6, GROUP, CHANNEL));
        assertEquals("a post sent as a channel searches from the channel", Collections.singletonList("open group " + -CHANNEL), Host.calls);
        assertNull(ShadowToast.getLatestToast());
    }

    @Test public void aSearchThatWontOpenOrASenderGoneSinceTheMenuSaysSo() throws Exception {
        String said = "Can't search this chat right now";
        Host.opens = false;
        choose(new Message(5, GROUP, PERSON));
        assertEquals(Collections.singletonList("open person " + PERSON), Host.calls);
        assertEquals(said, ShadowToast.getTextOfLatestToast());

        ShadowToast.reset();
        Host.calls.clear();
        Host.opens = true;
        Host.searchable = false;
        choose(new Message(5, GROUP, PERSON));
        assertEquals("nothing opens without the search bar", Collections.emptyList(), Host.calls);
        assertEquals(said, ShadowToast.getTextOfLatestToast());
    }

    @Test public void offPausedOrOnABuildWithoutItNothingShowsAndNothingRuns() throws Exception {
        Message message = new Message(5, GROUP, PERSON);
        Settings.MESSAGE_MENU_HISTORY.save(false);
        assertFalse(offered(message));
        assertFalse(MessageMenuTools.any());
        choose(message);
        Settings.MESSAGE_MENU_HISTORY.save(true);
        PatchFamilyForTests.installed();
        assertFalse(offered(message));
        PatchFamilyForTests.installed(PatchFamily.Capability.MESSAGE_HISTORY);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse(offered(message));
        choose(message);
        assertEquals(Collections.emptyList(), Host.calls);
    }
}

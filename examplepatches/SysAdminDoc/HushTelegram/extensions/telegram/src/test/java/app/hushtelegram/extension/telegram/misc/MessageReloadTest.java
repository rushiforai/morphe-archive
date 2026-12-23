/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;

/**
 * Reload this message in the message menu: where it's offered, what it asks the server for, that the
 * fresh message goes to Telegram as an edit, and that one the server no longer has is only told about.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {MessageReloadTest.Menu.class, MessageReloadTest.Telegram.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class MessageReloadTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    static final int RELOAD_ICON = 77;
    static final long PERSON = 100L;
    static final long GROUP = -200L;
    static final long SUPERGROUP = -300L;
    static final long SECRET = 0x4000000000000001L;

    /** A message as the open chat holds it. */
    static final class Message {
        final int id;
        final long dialog;
        boolean apart;

        Message(int id, long dialog) {
            this.id = id;
            this.dialog = dialog;
        }
    }

    /** Telegram's request callback, a message of its answer, and the answer. */
    public interface Answer { void run(Object response, Object error); }
    public static class TL_message {
        public int id;
        public TL_message(int id) { this.id = id; }
    }
    public static class TL_messageEmpty extends TL_message { public TL_messageEmpty(int id) { super(id); } }
    public static class TL_messages_messages {
        public ArrayList<Object> messages = new ArrayList<>();
        public ArrayList<Object> chats = new ArrayList<>(Collections.singletonList("chat"));
        public ArrayList<Object> users = new ArrayList<>(Collections.singletonList("user"));
        TL_messages_messages(Object... messages) { this.messages.addAll(Arrays.asList(messages)); }
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Object selected;
        static Activity activity;
        static ArrayList<Object> album;

        @Implementation protected static Object selected(Object chat) { return selected; }
        @Implementation protected static Activity activity(Object chat) { return activity; }
        @Implementation protected static ArrayList<?> grouped(Object chat) { return album; }
        @Implementation protected static int account(Object message) { return 2; }
        @Implementation protected static boolean secret(long dialog) { return dialog == SECRET; }
        @Implementation protected static int id(Object message) { return message instanceof Message ? ((Message) message).id : 0; }
        @Implementation protected static long dialog(Object message) { return message instanceof Message ? ((Message) message).dialog : 0L; }
    }

    /** The stubs the patch writes. */
    @Implements(value = MessageReload.class, isInAndroidSdk = false)
    public static class Telegram {
        static final List<String> asked = new ArrayList<>();
        static final List<String> edits = new ArrayList<>();
        static Object callback;
        static boolean sends = true;
        static boolean takes = true;

        @Implementation protected static boolean apart(Object message) { return ((Message) message).apart; }
        @Implementation protected static long channel(Object message) { return ((Message) message).dialog == SUPERGROUP ? -SUPERGROUP : 0L; }
        @Implementation protected static Object request(int account, long channel, ArrayList<Integer> ids) { return account + " " + channel + " " + ids; }
        @Implementation protected static Class<?> requestDelegate() { return Answer.class; }
        @Implementation protected static boolean sendRequest(int account, Object request, Object callback) {
            asked.add(String.valueOf(request));
            Telegram.callback = callback;
            return sends;
        }
        @Implementation protected static boolean edited(int account, boolean channel, ArrayList<Object> fresh, ArrayList<Object> users, ArrayList<Object> chats) {
            StringBuilder ids = new StringBuilder();
            for (Object each : fresh) ids.append(' ').append(((TL_message) each).id);
            edits.add(account + " " + channel + ids + " " + users + " " + chats);
            return takes;
        }
        @Implementation protected static int icon() { return RELOAD_ICON; }
    }

    private ActivityController<Activity> controller;

    @Before public void setUp() throws Exception {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.RELOAD_MESSAGE);
        Settings.MESSAGE_MENU_RELOAD.save(true);
        controller = Robolectric.buildActivity(Activity.class).setup();
        Menu.activity = controller.get();
    }

    @After public void restore() throws Exception {
        settle();
        PauseForTests.resume();
        PatchFamilyForTests.resetCapabilities();
        Settings.MESSAGE_MENU_RELOAD.resetToDefault();
        Menu.selected = null;
        Menu.activity = null;
        Menu.album = null;
        Telegram.asked.clear();
        Telegram.edits.clear();
        Telegram.callback = null;
        Telegram.sends = true;
        Telegram.takes = true;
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

    private static List<Object> menu(Object message, List<Object> items, List<Object> icons) {
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        items.add("Message details");
        icons.add(0);
        MessageMenuTools.offer(new Object(), message, icons, items, options, false);
        return options;
    }

    private static boolean offered(Object message) {
        return menu(message, new ArrayList<>(), new ArrayList<>()).contains(MessageMenuTools.RELOAD);
    }

    private static void choose(Message message) throws Exception {
        ShadowToast.reset();
        Menu.selected = message;
        MessageMenu.chosen(new Object(), MessageMenuTools.RELOAD);
        settle();
    }

    private static void answer(Object response, Object error) throws Exception {
        ((Answer) Telegram.callback).run(response, error);
        settle();
    }

    private static String toast() {
        return String.valueOf(ShadowToast.getTextOfLatestToast());
    }

    @Test public void itStartsOffAndSitsBeforeDetails() {
        List<Object> items = new ArrayList<>(), icons = new ArrayList<>();
        assertEquals(Arrays.asList(MessageMenuTools.RELOAD, MessageMenu.DETAILS), menu(new Message(7, GROUP), items, icons));
        assertEquals(Arrays.asList("Reload this message", "Message details"), items);
        assertEquals(Arrays.asList(RELOAD_ICON, 0), icons);
        assertTrue(MessageMenuTools.any());
        assertTrue(MessageMenuTools.owns(MessageMenuTools.RELOAD));
        assertEquals(Settings.MESSAGE_MENU_RELOAD, MessageMenuTools.setting(MessageMenuTools.RELOAD));

        Settings.MESSAGE_MENU_RELOAD.resetToDefault();
        assertFalse(Settings.MESSAGE_MENU_RELOAD.get());
        assertFalse(offered(new Message(7, GROUP)));
        assertFalse(MessageMenuTools.any());
        Settings.MESSAGE_MENU_RELOAD.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse("paused", offered(new Message(7, GROUP)));
        PauseForTests.resume();
        PatchFamilyForTests.installed();
        assertFalse("a build without the stubs", offered(new Message(7, GROUP)));
    }

    @Test public void onlyAMessageTheServerKnowsOffersIt() {
        assertTrue("a private chat", offered(new Message(7, PERSON)));
        assertTrue("a supergroup", offered(new Message(7, SUPERGROUP)));
        assertFalse("a secret chat", offered(new Message(7, SECRET)));
        assertFalse("a number only this phone uses", offered(new Message(-7, PERSON)));
        Message sending = new Message(7, PERSON);
        sending.apart = true;
        assertFalse("still sending, scheduled or a quick reply", offered(sending));
        assertFalse(offered(null));
    }

    @Test public void aTapAsksOnceAndTheAnswerGoesInAsAnEdit() throws Exception {
        choose(new Message(7, SUPERGROUP));
        assertEquals("the supergroup's own request", Collections.singletonList("2 300 [7]"), Telegram.asked);
        assertEquals("nothing is said before the answer", 0, ShadowToast.shownToastCount());
        answer(new TL_messages_messages(new TL_message(7), new TL_message(8)), null);
        assertEquals("only the message asked for, with the people and chats named", Collections.singletonList("2 true 7 [user] [chat]"), Telegram.edits);
        assertEquals("Message reloaded", toast());

        choose(new Message(9, PERSON));
        assertEquals("outside channels there's no channel to name", "2 0 [9]", Telegram.asked.get(1));
        answer(new TL_messages_messages(new TL_message(9)), null);
        assertEquals("2 false 9 [user] [chat]", Telegram.edits.get(1));
    }

    @Test public void anAlbumReloadsWholeWithoutTheOneStillSending() throws Exception {
        Message sending = new Message(6, GROUP);
        sending.apart = true;
        Menu.album = new ArrayList<>(Arrays.asList(new Message(4, GROUP), new Message(5, GROUP), sending));
        choose((Message) Menu.album.get(0));
        assertEquals(Collections.singletonList("2 0 [4, 5]"), Telegram.asked);
    }

    @Test public void aMessageTheServerNoLongerHasStaysAndIsTold() throws Exception {
        choose(new Message(7, SUPERGROUP));
        answer(new TL_messages_messages(new TL_messageEmpty(7)), null);
        assertEquals("nothing goes to Telegram, which would take the message out", Collections.emptyList(), Telegram.edits);
        assertEquals("This message isn't on the server anymore", toast());

        choose(new Message(8, PERSON));
        answer(new TL_messages_messages(), null);
        assertEquals(Collections.emptyList(), Telegram.edits);
        assertEquals("This message isn't on the server anymore", toast());

        // An album with a photo deleted from it: what's left is fresh, and the note still shows.
        Menu.album = new ArrayList<>(Arrays.asList(new Message(4, GROUP), new Message(5, GROUP)));
        choose((Message) Menu.album.get(0));
        answer(new TL_messages_messages(new TL_message(5), new TL_messageEmpty(4)), null);
        assertEquals(Collections.singletonList("2 false 5 [user] [chat]"), Telegram.edits);
        assertEquals("This message isn't on the server anymore", toast());
    }

    @Test public void anErrorOrARefusalSaysItDidNotWork() throws Exception {
        String failed = "Couldn't complete that action. Try again.";
        choose(new Message(7, SUPERGROUP));
        answer(null, "FLOOD_WAIT_3");
        assertEquals(failed, toast());
        assertEquals(Collections.emptyList(), Telegram.edits);
        choose(new Message(7, SUPERGROUP));
        Telegram.takes = false;
        answer(new TL_messages_messages(new TL_message(7)), null);
        assertEquals(failed, toast());
        Telegram.sends = false;
        choose(new Message(7, SUPERGROUP));
        assertEquals(failed, toast());
    }
}

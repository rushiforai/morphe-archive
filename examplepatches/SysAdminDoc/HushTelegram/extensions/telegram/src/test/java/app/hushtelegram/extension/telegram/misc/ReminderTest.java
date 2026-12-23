/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.shadows.ShadowToast;

/** Remind me: which messages get it, what each kind of chat sends, and that nothing goes out without a time picked for it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {ReminderTest.Menu.class, ReminderTest.Host.class}, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class ReminderTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int ICON = 0x7f010006;
    private static final long SELF = 777L, PERSON = 42L, CHANNEL = -100123L, BASIC_GROUP = -55L, SECRET = 0x4000000000000001L;

    /** A message as the open chat holds it, with what Telegram answers for it. */
    static final class Message {
        final int id;
        final long dialog;
        boolean restricted;
        boolean blocked;

        Message(int id, long dialog) {
            this.id = id;
            this.dialog = dialog;
        }
    }

    /** Telegram's answer to its picker: the date, how often to repeat, and whether to make a sound, in the order R8 left them. */
    public interface Answer {
        void picked(int date, int repeat, boolean notify);
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Object selected;
        static Activity activity;
        static ArrayList<Object> album;
        static long self;

        @Implementation protected static Object selected(Object chat) { return selected; }
        @Implementation protected static Activity activity(Object chat) { return activity; }
        @Implementation protected static ArrayList<?> grouped(Object chat) { return album; }
        @Implementation protected static int id(Object message) { return ((Message) message).id; }
        @Implementation protected static long dialog(Object message) { return ((Message) message).dialog; }
        @Implementation protected static int account(Object message) { return 2; }
        @Implementation protected static long selfId(int account) { return account == 2 ? self : 0; }
        @Implementation protected static boolean secret(long dialog) { return dialog == SECRET; }
        @Implementation protected static boolean restricted(Object message) { return ((Message) message).restricted; }
        @Implementation protected static boolean blocked(Object message) { return ((Message) message).blocked; }
    }

    @Implements(value = Reminder.class, isInAndroidSdk = false)
    public static class Host {
        static final List<String> calls = new ArrayList<>();
        static Class<?> answer;
        static Answer open;
        static boolean opens;
        static int result;

        @Implementation protected static int icon() { return ICON; }
        @Implementation protected static boolean channel(int account, long dialog) { return account == 2 && dialog == CHANNEL; }
        @Implementation protected static Class<?> pickerAnswer() { return answer; }
        @Implementation protected static boolean pick(Context context, long self, Object asked) {
            calls.add("pick " + self);
            open = (Answer) asked;
            return opens;
        }
        @Implementation protected static int forwardAt(int account, ArrayList<Object> messages, long self, int date) {
            List<Integer> ids = new ArrayList<>();
            for (Object message : messages) ids.add(((Message) message).id);
            calls.add("forward " + account + " " + ids + " to " + self + " at " + date);
            return result;
        }
        @Implementation protected static boolean linkAt(int account, long self, String text, int date) {
            calls.add("text " + account + " " + text + " to " + self + " at " + date);
            return result == 0;
        }
    }

    private ActivityController<Activity> controller;

    @Before public void setUp() throws Exception {
        restore();
        Settings.MESSAGE_MENU_REMIND.save(true);
        PatchFamilyForTests.installed(PatchFamily.Capability.REMIND_ME);
        controller = Robolectric.buildActivity(Activity.class).setup();
        Menu.activity = controller.get();
        Menu.self = SELF;
        Host.answer = Answer.class;
        Host.opens = true;
    }

    @After public void restore() throws Exception {
        settle();
        PauseForTests.resume();
        Settings.MESSAGE_MENU_REMIND.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        Menu.selected = null;
        Menu.activity = null;
        Menu.album = null;
        Host.calls.clear();
        Host.answer = null;
        Host.open = null;
        Host.opens = false;
        Host.result = 0;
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

    private static int soon() {
        return (int) (System.currentTimeMillis() / 1000) + 3600;
    }

    private static List<Object> offered(Object message, boolean forwardable, List<Object> items, List<Object> icons) {
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        items.add("Message details");
        icons.add(0);
        MessageMenuTools.offer(new Object(), message, icons, items, options, forwardable);
        return options;
    }

    private static boolean offered(Object message, boolean forwardable) {
        return offered(message, forwardable, new ArrayList<>(), new ArrayList<>()).contains(MessageMenuTools.REMIND);
    }

    private static void choose(Message message) throws Exception {
        Menu.selected = message;
        MessageMenu.chosen(new Object(), MessageMenuTools.REMIND);
        settle();
    }

    @Test public void theItemSitsAboveMessageDetailsWithItsOwnNumberAndIcon() {
        List<Object> items = new ArrayList<>(), icons = new ArrayList<>();
        List<Object> options = offered(new Message(5, PERSON), true, items, icons);
        assertEquals(Arrays.asList(MessageMenuTools.REMIND, MessageMenu.DETAILS), options);
        assertEquals(Arrays.asList("Remind me", "Message details"), items);
        assertEquals(Arrays.asList(ICON, 0), icons);
        assertEquals(0x48544d1f, MessageMenuTools.REMIND);
        assertTrue(MessageMenuTools.owns(MessageMenuTools.REMIND));
        assertEquals(Settings.MESSAGE_MENU_REMIND, MessageMenuTools.setting(MessageMenuTools.REMIND));
        assertTrue(MessageMenuTools.any());
    }

    @Test public void onlyMessagesThatCanComeBackToYouGetIt() {
        assertTrue(offered(new Message(5, PERSON), true));
        assertFalse("Telegram has no Forward for it", offered(new Message(5, PERSON), false));
        assertFalse("not sent yet", offered(new Message(-3, PERSON), true));
        assertFalse("a secret chat", offered(new Message(5, SECRET), true));
        Message blocked = new Message(5, PERSON);
        blocked.blocked = true;
        assertFalse("Telegram won't forward it", offered(blocked, true));

        Message inChannel = new Message(5, CHANNEL), inGroup = new Message(5, BASIC_GROUP), withPerson = new Message(5, PERSON);
        for (Message each : Arrays.asList(inChannel, inGroup, withPerson)) each.restricted = true;
        assertTrue("a channel's message has a link", offered(inChannel, false));
        assertFalse("a basic group's has none", offered(inGroup, false));
        assertFalse("a person's has none", offered(withPerson, true));
    }

    @Test public void offPausedOrOnABuildWithoutItNothingShowsAndNothingRuns() throws Exception {
        Message message = new Message(5, PERSON);
        Settings.MESSAGE_MENU_REMIND.save(false);
        assertFalse(offered(message, true));
        assertFalse(MessageMenuTools.any());
        choose(message);
        Settings.MESSAGE_MENU_REMIND.save(true);
        PatchFamilyForTests.installed();
        assertFalse(offered(message, true));
        PatchFamilyForTests.installed(PatchFamily.Capability.REMIND_ME);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse(offered(message, true));
        choose(message);
        assertEquals(Collections.emptyList(), Host.calls);
    }

    @Test public void theMessageGoesToYourOwnChatAtTheTimePickedAndNotBefore() throws Exception {
        choose(new Message(5, PERSON));
        assertEquals("only the picker opens", Collections.singletonList("pick " + SELF), Host.calls);
        assertNull(ShadowToast.getLatestToast());
        int date = soon();
        Host.open.picked(date, 0, true);
        settle();
        assertEquals(Arrays.asList("pick " + SELF, "forward 2 [5] to " + SELF + " at " + date), Host.calls);
        assertEquals("Reminder set in Saved Messages", ShadowToast.getTextOfLatestToast());
    }

    @Test public void anAlbumComesBackWhole() throws Exception {
        Message first = new Message(5, PERSON), second = new Message(6, PERSON);
        Menu.album = new ArrayList<>(Arrays.asList(first, second));
        choose(second);
        // However the build orders the two numbers, the date is the larger one.
        int date = soon();
        Host.open.picked(86400, date, false);
        settle();
        assertEquals("forward 2 [5, 6] to " + SELF + " at " + date, Host.calls.get(1));
    }

    @Test public void aChatThatDoesntAllowSavingSendsOnlyALink() throws Exception {
        Message message = new Message(31, CHANNEL);
        message.restricted = true;
        choose(message);
        int date = soon();
        Host.open.picked(date, 0, true);
        settle();
        assertEquals(Arrays.asList("pick " + SELF, "text 2 https://t.me/c/100123/31 to " + SELF + " at " + date), Host.calls);

        Host.calls.clear();
        Message group = new Message(31, BASIC_GROUP);
        group.restricted = true;
        choose(group);
        assertEquals("no link, so nothing at all", Collections.emptyList(), Host.calls);
        assertEquals("Couldn't set the reminder. Try again.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void aRefusedSendAPassedTimeOrAPickerThatDoesntOpenSaysSo() throws Exception {
        String said = "Couldn't set the reminder. Try again.";
        choose(new Message(5, PERSON));
        // Robolectric's clock starts at zero, so an hour goes by before a minute past zero is a passed time.
        ShadowSystemClock.advanceBy(Duration.ofHours(1));
        Host.open.picked(60, 0, true);
        settle();
        assertEquals("a passed time would go out at once", 1, Host.calls.size());
        assertEquals(said, ShadowToast.getTextOfLatestToast());

        ShadowToast.reset();
        Host.result = 1;
        Host.open.picked(soon(), 0, true);
        settle();
        assertEquals(said, ShadowToast.getTextOfLatestToast());

        ShadowToast.reset();
        Host.opens = false;
        choose(new Message(5, PERSON));
        assertEquals(said, ShadowToast.getTextOfLatestToast());

        ShadowToast.reset();
        Host.answer = null;
        choose(new Message(5, PERSON));
        assertEquals(said, ShadowToast.getTextOfLatestToast());
    }

    @Test public void turnedOffWithThePickerOpenNothingIsSent() throws Exception {
        choose(new Message(5, PERSON));
        Settings.MESSAGE_MENU_REMIND.save(false);
        Host.open.picked(soon(), 0, true);
        settle();
        assertEquals(Collections.singletonList("pick " + SELF), Host.calls);
    }
}

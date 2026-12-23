/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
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
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

/** Jump to first message: which chats offer it, and the way it takes in each. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {FirstMessageTest.Menu.class, FirstMessageTest.Screen.class})
public class FirstMessageTest {
    private static final long PERSON = 42, GROUP = -1001234, OLD_GROUP = -567, SECRET = 0x4000000000000007L;
    private static final String JUMP = "jump " + FirstMessage.EARLIEST;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.inBuild(PatchFamily.MY_MESSAGES);
    }

    @After public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.resetCapabilities();
        Settings.FIRST_MESSAGE.resetToDefault();
        Settings.MY_MESSAGES.resetToDefault();
        FirstMessage.resetForTests();
        MyMessages.resetForTests();
        HookStatus.clear();
        ShadowToast.reset();
    }

    private static void choose(Chat chat) {
        assertTrue("the item is ours, so Telegram never gets its number", MyMessages.headerClick(chat, FirstMessage.ITEM));
        ShadowLooper.idleMainLooper();
    }

    private static List<String> item() {
        return Collections.singletonList(FirstMessage.ITEM + " Jump to first message");
    }

    @Test public void everyChatWithAMenuGetsTheItemOnceAndASecretChatDoesnt() {
        Chat off = new Chat(GROUP);
        assertFalse(Settings.FIRST_MESSAGE.get());
        MyMessages.headerMenu(off);
        assertTrue("off by default", off.items.isEmpty());

        Settings.FIRST_MESSAGE.save(true);
        assertFalse(Settings.MY_MESSAGES.get());
        for (long dialog : new long[] {PERSON, GROUP, OLD_GROUP}) {
            Chat chat = new Chat(dialog);
            MyMessages.headerMenu(chat);
            MyMessages.headerMenu(chat);
            assertEquals(item(), chat.items);
        }
        for (long dialog : new long[] {SECRET, 0}) {
            Chat chat = new Chat(dialog);
            MyMessages.headerMenu(chat);
            assertTrue(String.valueOf(dialog), chat.items.isEmpty());
        }
        Chat bare = new Chat(GROUP);
        bare.hasHeader = false;
        MyMessages.headerMenu(bare);
        assertTrue("a chat that built no menu", bare.items.isEmpty());

        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        Chat paused = new Chat(GROUP);
        MyMessages.headerMenu(paused);
        assertTrue("paused", paused.items.isEmpty());
        PauseForTests.resume();
        PatchFamilyForTests.installed();
        Chat without = new Chat(GROUP);
        MyMessages.headerMenu(without);
        assertTrue("a build without the jump", without.items.isEmpty());
    }

    @Test public void theChoiceTakesTheChatsOwnJumpToTheEarliestDate() {
        Settings.FIRST_MESSAGE.save(true);
        Chat chat = new Chat(PERSON);
        choose(chat);
        assertEquals(Collections.singletonList(JUMP), chat.went);
        assertNull(ShadowToast.getLatestToast());

        // An item left in an open menu after the switch went off is still ours, and does nothing.
        Settings.FIRST_MESSAGE.save(false);
        choose(chat);
        assertEquals(Collections.singletonList(JUMP), chat.went);
        assertFalse("another item is Telegram's", FirstMessage.headerClick(chat, 7));
    }

    @Test public void aChatStillLoadingIsWaitedForAndOneThatClosedIsLeftAlone() {
        Settings.FIRST_MESSAGE.save(true);
        Chat chat = new Chat(GROUP);
        chat.loaded = false;
        choose(chat);
        assertTrue(chat.went.isEmpty());
        chat.loaded = true;
        ShadowLooper.idleMainLooper(FirstMessage.LOAD_WAIT, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals(Collections.singletonList(JUMP), chat.went);

        Chat closed = new Chat(GROUP);
        closed.loaded = false;
        choose(closed);
        closed.open = false;
        closed.loaded = true;
        ShadowLooper.idleMainLooper(FirstMessage.LOAD_WAIT, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue(closed.went.isEmpty());

        // A chat with nothing in it isn't looked at for good.
        Chat empty = new Chat(GROUP);
        empty.loaded = false;
        choose(empty);
        ShadowLooper.shadowMainLooper().idleFor(Duration.ofMillis((long) FirstMessage.LOAD_WAIT * (FirstMessage.LOAD_TRIES + 2)));
        assertEquals("one look, then one for each try", FirstMessage.LOAD_TRIES + 1, empty.looks);
        assertTrue(ShadowLooper.shadowMainLooper().isIdle());
        assertTrue(empty.went.isEmpty());
    }

    @Test public void aGroupThatBecameASupergroupStartsInItsOlderHalf() {
        Settings.FIRST_MESSAGE.save(true);
        Chat chat = new Chat(GROUP);
        chat.older = OLD_GROUP;
        choose(chat);
        assertEquals("3 " + OLD_GROUP + " " + FirstMessage.EARLIEST, Screen.asked);
        assertTrue("nothing moves before the answer", chat.went.isEmpty());
        assertFalse(chat.dismissed);
        Screen.answer(new Answer(new Message(90), new TL_messageEmpty(3), new Message(17), new Message(40)), null);
        assertEquals(Collections.singletonList("message 17"), chat.went);
        assertTrue("the spinner goes with the answer", chat.dismissed);
    }

    @Test public void withoutTheOlderHalfItTakesThePlainJump() {
        Settings.FIRST_MESSAGE.save(true);
        for (Object[] answer : new Object[][] {{null, new Object()}, {new Answer(), null}, {new Object(), null}}) {
            Chat joinedLater = new Chat(GROUP);
            joinedLater.older = OLD_GROUP;
            choose(joinedLater);
            Screen.answer(answer[0], answer[1]);
            assertEquals(Arrays.toString(answer), Collections.singletonList(JUMP), joinedLater.went);
            assertTrue(joinedLater.dismissed);
        }
        Chat unsent = new Chat(GROUP);
        unsent.older = OLD_GROUP;
        unsent.sends = false;
        choose(unsent);
        assertEquals(Collections.singletonList(JUMP), unsent.went);
        assertTrue(unsent.dismissed);
    }

    @Test public void aCanceledSpinnerOrAClosedChatStaysWhereItIs() {
        Settings.FIRST_MESSAGE.save(true);
        Chat canceled = new Chat(GROUP);
        canceled.older = OLD_GROUP;
        choose(canceled);
        canceled.spinner.cancel();
        ShadowLooper.idleMainLooper();
        Screen.answer(new Answer(new Message(17)), null);
        assertTrue(canceled.went.isEmpty());

        Chat closed = new Chat(GROUP);
        closed.older = OLD_GROUP;
        choose(closed);
        closed.open = false;
        Screen.answer(new Answer(new Message(17)), null);
        assertTrue(closed.went.isEmpty());
        assertTrue(closed.dismissed);
    }

    @Test public void aFailureSaysSo() {
        Settings.FIRST_MESSAGE.save(true);
        Chat chat = new Chat(PERSON);
        chat.fails = true;
        choose(chat);
        assertEquals("Couldn't go to the first message.", ShadowToast.getTextOfLatestToast());
        assertTrue(String.join("\n", HookStatus.report()).contains("first message choice"));
    }

    static final class Chat {
        final long dialog;
        long older;
        boolean hasHeader = true, open = true, loaded = true, sends = true, fails, dismissed;
        int looks;
        Dialog spinner;
        final List<String> items = new ArrayList<>(), went = new ArrayList<>();

        Chat(long dialog) {
            this.dialog = dialog;
        }
    }

    /** Telegram's request callback, a messages.Messages and what's in one. */
    public interface Delegate {
        void run(Object response, Object error);
    }

    public static final class Answer {
        public final ArrayList<Object> messages;

        Answer(Object... messages) {
            this.messages = new ArrayList<>(Arrays.asList(messages));
        }
    }

    public static class Message {
        public final int id;

        Message(int id) {
            this.id = id;
        }
    }

    public static final class TL_messageEmpty extends Message {
        TL_messageEmpty(int id) {
            super(id);
        }
    }

    @Implements(value = MyMessages.class, isInAndroidSdk = false)
    public static class Menu {
        @Implementation protected static boolean hasHeader(Object chat) { return ((Chat) chat).hasHeader; }
        @Implementation protected static boolean group(Object chat) { return false; }
        @Implementation protected static long dialog(Object chat) { return ((Chat) chat).dialog; }
        @Implementation protected static Object chatOf(Object delegate) { return delegate; }
        @Implementation protected static Object addHeaderItem(Object chat, int id, int icon, String text) {
            ((Chat) chat).items.add(id + " " + text);
            return text;
        }
    }

    @Implements(value = FirstMessage.class, isInAndroidSdk = false)
    public static class Screen {
        static String asked;
        static Object callback;
        static Chat asking;

        static void answer(Object response, Object error) {
            try {
                Method run = Delegate.class.getMethod("run", Object.class, Object.class);
                run.invoke(callback, response, error);
            } catch (ReflectiveOperationException failure) {
                throw new AssertionError(failure);
            }
            ShadowLooper.idleMainLooper();
        }

        @Implementation protected static boolean open(Object chat) { return ((Chat) chat).open; }
        @Implementation protected static boolean loaded(Object chat) {
            ((Chat) chat).looks++;
            return ((Chat) chat).loaded;
        }
        @Implementation protected static long olderHalf(Object chat) { return ((Chat) chat).older; }
        @Implementation protected static int account(Object chat) {
            asking = (Chat) chat;
            return 3;
        }
        @Implementation protected static void jump(Object chat, int date) {
            if (((Chat) chat).fails) throw new IllegalStateException("no jump");
            ((Chat) chat).went.add("jump " + date);
        }
        @Implementation protected static void show(Object chat, int id) { ((Chat) chat).went.add("message " + id); }
        @Implementation protected static Object request(int account, long dialog, int date) { return account + " " + dialog + " " + date; }
        @Implementation protected static Class<?> requestDelegate() { return Delegate.class; }
        @Implementation protected static boolean sendRequest(int account, Object request, Object answer) {
            asked = String.valueOf(request);
            callback = answer;
            return asking.sends;
        }
        @Implementation protected static Dialog spinner(Object chat) {
            Chat owner = (Chat) chat;
            Dialog spinner = new Dialog(Robolectric.buildActivity(Activity.class).setup().get()) {
                @Override public void dismiss() {
                    owner.dismissed = true;
                    super.dismiss();
                }
            };
            owner.spinner = spinner;
            return spinner;
        }
    }
}

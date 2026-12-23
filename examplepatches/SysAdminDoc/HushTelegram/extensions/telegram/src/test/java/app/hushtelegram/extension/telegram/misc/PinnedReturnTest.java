/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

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
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowSystemClock;

/** Back after a tap on the pinned message bar, on a chat screen that keeps its return place the way Telegram's does. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = PinnedReturnTest.Screen.class, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class PinnedReturnTest {
    private static final long GROUP = -1001234567890L;
    private static final int PINNED = 500;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** What the patch's stubs answer for a {@link Chat}, in place of Telegram's. */
    @Implements(value = PinnedReturn.class, isInAndroidSdk = false)
    public static class Screen {
        @Implementation protected static View fragmentView(Object chat) { return ((Chat) chat).root; }
        @Implementation protected static Object rowMessage(Object view) { return view instanceof Row ? view : null; }
        @Implementation protected static int messageId(Object message) { return ((Row) message).message; }
        @Implementation protected static long dialog(Object message) { return ((Row) message).dialog; }
        @Implementation protected static long group(Object chat) { return ((Chat) chat).group; }
        @Implementation protected static int place(Object chat) { return ((Chat) chat).place; }
        @Implementation protected static Object places(Object chat) { return ((Chat) chat).places; }
        @Implementation protected static void scroll(Object chat, int message) { ((Chat) chat).scroll(message, 0); }
    }

    /** A message's row. */
    static final class Row extends View {
        final int message;
        final long dialog;

        Row(int message, long dialog) {
            super(RuntimeEnvironment.getApplication());
            this.message = message;
            this.dialog = dialog;
        }
    }

    /** A chat with a 1000 pixel tall list, each row 200 of them. */
    static final class Chat {
        final FrameLayout root = new FrameLayout(RuntimeEnvironment.getApplication());
        final FrameLayout list = new FrameLayout(RuntimeEnvironment.getApplication());
        final List<Integer> scrolls = new ArrayList<>();
        long group = GROUP;
        /** Telegram's returnToMessageId. */
        int place;
        /** Plus Messenger's stack of them, or null. */
        Stack<Integer> places;

        Chat() {
            // A header without a message sits in the same view, beside the list.
            View header = new View(RuntimeEnvironment.getApplication());
            root.addView(header);
            header.layout(0, 0, 500, 100);
            root.addView(list);
            root.layout(0, 0, 500, 1100);
            list.layout(0, 100, 500, 1100);
        }

        Chat showing(Integer... messages) {
            return showingFrom(GROUP, messages);
        }

        Chat showingFrom(long dialog, Integer... messages) {
            list.removeAllViews();
            int top = 0;
            for (int message : messages) {
                add(new Row(message, dialog), top);
                top += 200;
            }
            return this;
        }

        void add(Row row, int top) {
            ((ViewGroup) list).addView(row);
            row.layout(0, top, 500, top + 200);
        }

        /** Telegram's scroll to a message, which keeps where it came from and, on Plus, stacks it. */
        void scroll(int message, int from) {
            scrolls.add(message);
            place = from;
            if (places != null && from != 0) places.push(from);
        }

        /** A tap on the pinned bar, as patched: the scroll is told where it comes from. */
        void tapPinned(int message) {
            scroll(message, PinnedReturn.from(this, message));
        }
    }

    @Before public void reset() { restore(); }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.PINNED_RETURN);
        Settings.PINNED_RETURN.resetToDefault();
        PinnedReturn.resetForTests();
        HookStatus.clear();
    }

    private static void later() {
        ShadowSystemClock.advanceBy(Duration.ofMillis(PinnedReturn.STEPPING_MS + 1));
    }

    @Test public void offByDefaultTheJumpComesFromNowhereAndBackIsTelegrams() {
        assertFalse(Settings.PINNED_RETURN.get());
        Chat chat = new Chat().showing(901, 902, 903, 904, 905);
        chat.tapPinned(PINNED);
        assertEquals(0, chat.place);
        assertFalse(PinnedReturn.back(chat, 1));
        assertEquals(Collections.singletonList(PINNED), chat.scrolls);
    }

    @Test public void backGoesToTheMessageThatWasInTheMiddleOnce() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901, 902, 903, 904, 905);
        chat.tapPinned(PINNED);
        assertEquals("Telegram's down button goes there too", 903, chat.place);
        chat.showing(498, 499, PINNED, 501, 502);
        assertTrue(PinnedReturn.back(chat, 1));
        assertEquals(Arrays.asList(PINNED, 903), chat.scrolls);
        chat.showing(901, 902, 903, 904, 905);
        assertFalse("the next press leaves the chat", PinnedReturn.back(chat, 1));
        assertEquals(2, chat.scrolls.size());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("Back went to the place before a pinned message 1"));
    }

    @Test public void askingWhatBackWouldDoChangesNothing() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901, 902, 903);
        chat.tapPinned(PINNED);
        chat.showing(PINNED);
        assertTrue(PinnedReturn.back(chat, 0));
        assertTrue(PinnedReturn.back(chat, 0));
        assertEquals(1, chat.scrolls.size());
        assertTrue(PinnedReturn.back(chat, 1));
        assertEquals(2, chat.scrolls.size());
    }

    @Test public void goingOnThroughThePinnedMessagesKeepsTheFirstPlace() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901, 902, 903, 904, 905);
        chat.tapPinned(PINNED);
        assertEquals("before the first one is on screen", 903, chat.place);
        chat.tapPinned(400);
        assertEquals(903, chat.place);
        chat.showing(399, 400, 401);
        later();
        chat.tapPinned(300);
        assertEquals("while it's on screen", 903, chat.place);
        chat.showing(299, 300, 301);
        assertTrue(PinnedReturn.back(chat, 1));
        assertEquals(903, (int) chat.scrolls.get(chat.scrolls.size() - 1));
    }

    @Test public void aTapFromSomewhereElseKeepsTheNewPlace() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901, 902, 903, 904, 905);
        chat.tapPinned(PINNED);
        chat.showing(701, 702, 703, 704, 705);
        later();
        chat.tapPinned(PINNED);
        assertEquals(703, chat.place);
    }

    @Test public void aPinnedMessageAlreadyOnScreenKeepsNoPlace() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(498, 499, PINNED, 501);
        chat.tapPinned(PINNED);
        assertEquals(0, chat.place);
        assertFalse(PinnedReturn.back(chat, 1));
    }

    @Test public void aPlaceTelegramDroppedOrReplacedLeavesBackAlone() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901, 902, 903);
        chat.tapPinned(PINNED);
        // The reader scrolled down to the newest message, where Telegram drops the place.
        chat.showing(999, 1000);
        chat.place = 0;
        assertFalse(PinnedReturn.back(chat, 1));
        chat.showing(901, 902, 903);
        chat.tapPinned(PINNED);
        // A tap on a reply's quote after that: the place is the reply's now.
        chat.showing(PINNED, 501);
        chat.place = 501;
        assertFalse(PinnedReturn.back(chat, 1));
        chat.place = 903;
        assertFalse("and it's forgotten for good", PinnedReturn.back(chat, 1));
    }

    @Test public void aPinnedMessageAtTheBottomStillGoesBack() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(301, 302, 303);
        chat.tapPinned(PINNED);
        chat.showing(499, PINNED);
        chat.place = 0;
        assertTrue(PinnedReturn.back(chat, 1));
        assertEquals(303, (int) chat.scrolls.get(1));
    }

    @Test public void onlyTheChatsOwnMessagesOnScreenCount() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901);
        // An ad, one still sending, one from before the group moved and one scrolled out of view.
        chat.add(new Row(-10000001, GROUP), 400);
        chat.add(new Row(-3, GROUP), 420);
        chat.add(new Row(77, -555L), 440);
        chat.add(new Row(902, GROUP), 1400);
        chat.tapPinned(PINNED);
        assertEquals(901, chat.place);
        Chat person = new Chat().showingFrom(4321L, 11, 12, 13);
        person.group = 0L;
        person.tapPinned(5);
        assertEquals("a private chat has one numbering", 13, person.place);
        Chat empty = new Chat();
        empty.tapPinned(PINNED);
        assertEquals(0, empty.place);
        assertFalse(PinnedReturn.back(empty, 1));
    }

    @Test public void plussListOfPlacesHoldsThePlaceOnce() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901, 902, 903);
        chat.places = new Stack<>();
        chat.places.push(850);
        chat.tapPinned(PINNED);
        chat.tapPinned(400);
        assertEquals(Arrays.asList(850, 903), new ArrayList<>(chat.places));
        assertTrue(PinnedReturn.back(chat, 1));
        assertEquals("the reply's place is still there", Collections.singletonList(850), new ArrayList<>(chat.places));
    }

    @Test public void eachChatHasItsOwnPlace() {
        Settings.PINNED_RETURN.save(true);
        Chat first = new Chat().showing(901, 902, 903);
        Chat second = new Chat().showing(901, 902, 903);
        first.tapPinned(PINNED);
        assertFalse(PinnedReturn.back(second, 1));
        assertTrue(PinnedReturn.back(first, 1));
    }

    @Test public void aPauseOrAnUnreadableSwitchIsTelegrams() {
        Settings.PINNED_RETURN.save(true);
        Chat chat = new Chat().showing(901, 902, 903);
        chat.tapPinned(PINNED);
        SettingReadsForTests.breakReads(Settings.PINNED_RETURN);
        assertFalse(PinnedReturn.back(chat, 1));
        assertEquals(0, PinnedReturn.from(chat, PINNED));
        SettingReadsForTests.mend(Settings.PINNED_RETURN);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse(PinnedReturn.back(chat, 1));
        assertEquals(0, PinnedReturn.from(chat, PINNED));
        assertEquals(0, PinnedReturn.from(null, PINNED));
        assertFalse(PinnedReturn.back(null, 1));
    }
}

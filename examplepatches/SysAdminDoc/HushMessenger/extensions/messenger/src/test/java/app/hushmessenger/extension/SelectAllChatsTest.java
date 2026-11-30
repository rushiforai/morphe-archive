package app.hushmessenger.extension;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;

/** Select all chats adds a Select all button to the bar Messenger shows while you pick chats (#207). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class SelectAllChatsTest {
    /** Messenger's selection state as 588 keeps it: the picked keys, the picking flag and the static redraw. */
    public static final class State {
        final List<Object> A02 = new ArrayList<>();
        boolean A01;
        static int redraws;

        static void A00(State state) { redraws++; }
    }

    /** A loaded chat with its thread key. */
    public static final class Chat {
        final Object A0e;

        Chat(Object key) { A0e = key; }
    }

    private static final String NAMES = "A02,A00,A01,A0e";
    private final Object config = new Object();
    private final Object some = new Object();
    private final Object every = new Object();
    private final State state = new State();
    private final List<Object> chats = new ArrayList<>(Arrays.asList(new Chat("one"), new Chat("two"), null, new Chat("three"), new Chat("two")));

    @Before public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
        SelectAllChats.resetForTests();
        State.redraws = 0;
    }

    private static void on() {
        Settings.preferences.edit().putBoolean(SelectAllChats.KEY, true).commit();
    }

    @Test public void thereIsNoButtonWithTheSwitchOffOrWhenYouArentPicking() {
        state.A01 = true;
        SelectAllChats.seen(state, chats, NAMES);
        assertNull(SelectAllChats.label(config));
        on();
        assertNull("The bar has nothing for the chats you picked", SelectAllChats.label(null));
        state.A01 = false;
        assertNull(SelectAllChats.label(config));
        assertSame(some, SelectAllChats.icon(some, every));
    }

    @Test public void theButtonPicksEveryLoadedChatThenClearsThem() {
        on();
        state.A01 = true;
        SelectAllChats.seen(state, chats, NAMES);
        assertEquals("Select all", SelectAllChats.label(config));
        assertSame(some, SelectAllChats.icon(some, every));

        assertTrue(SelectAllChats.tapped(SelectAllChats.BUTTON_ID));
        assertEquals(Arrays.asList("one", "two", "three"), state.A02);
        assertEquals(1, State.redraws);
        assertEquals("Unselect all", SelectAllChats.label(config));
        assertSame(every, SelectAllChats.icon(some, every));

        assertTrue(SelectAllChats.tapped(SelectAllChats.BUTTON_ID));
        assertEquals(List.of(), state.A02);
        assertEquals(2, State.redraws);
        assertEquals("Select all", SelectAllChats.label(config));
        assertTrue(Settings.lastActive(SelectAllChats.KEY) > 0);
    }

    @Test public void chatsPickedByHandStayPickedOnceEach() {
        on();
        state.A01 = true;
        state.A02.add("two");
        SelectAllChats.seen(state, chats, NAMES);
        assertTrue(SelectAllChats.tapped(SelectAllChats.BUTTON_ID));
        assertEquals(Arrays.asList("two", "one", "three"), state.A02);
    }

    @Test public void messengersOwnButtonsGoBackToIt() {
        on();
        state.A01 = true;
        SelectAllChats.seen(state, chats, NAMES);
        assertFalse(SelectAllChats.tapped("BulkArchiveThreadsButton"));
        assertFalse(SelectAllChats.tapped(null));
        assertEquals(List.of(), state.A02);
        assertEquals(0, State.redraws);
    }

    @Test public void anEmptyListStartsAsSelectAll() {
        on();
        state.A01 = true;
        SelectAllChats.seen(state, new ArrayList<>(), NAMES);
        assertEquals("Select all", SelectAllChats.label(config));
        assertTrue(SelectAllChats.tapped(SelectAllChats.BUTTON_ID));
        assertEquals(List.of(), state.A02);
    }

    @Test public void namesItCantReadLeaveNoButton() {
        on();
        state.A01 = true;
        SelectAllChats.seen(state, chats, "A02,A00");
        assertNull(SelectAllChats.label(config));
        SelectAllChats.seen(state, chats, "A02,A00,A01,missing");
        assertNull(SelectAllChats.label(config));
        assertTrue("A tap on our button is still ours", SelectAllChats.tapped(SelectAllChats.BUTTON_ID));
        assertEquals(List.of(), state.A02);
    }
}

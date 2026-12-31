package app.hushmessenger.extension;

import com.facebook.auth.usersession.FbUserSession;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/**
 * Mark all as read (#433): what the long press on Chats marks, through the members the patch proves, and what Clear the
 * unread number takes off the badge. The fakes carry the names Messenger 591's own classes have (8Rv.A03, the menu row's
 * A00, the home screen's A03, the chat summary's A11 folder).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class MarkAllReadTest {
    public enum Folder { NONE, INBOX, PENDING, ARCHIVED }

    public static final class Chat {
        Folder A11;
        final String name;
        final boolean unread;

        Chat(String name, Folder folder, boolean unread) {
            this.name = name;
            this.A11 = folder;
            this.unread = unread;
        }
    }

    /** Messenger's read manager: made for the account, and its static mark. */
    public static final class Manager {
        static final List<String> marked = new ArrayList<>();
        static final List<Object> madeFor = new ArrayList<>();

        public Manager(FbUserSession session) {
            madeFor.add(session);
        }

        static void A03(Chat chat, Manager manager, boolean newest) {
            marked.add(newest ? chat.name : chat.name + " from an older message");
        }
    }

    /** Mark as read's menu row: shown for an unread chat that isn't archived. */
    public static final class Row {
        public static boolean A00(FbUserSession session, Chat chat) {
            return session != null && chat.unread && chat.A11 != Folder.ARCHIVED;
        }
    }

    public static final class Home {
        final FbUserSession session;

        Home(FbUserSession session) {
            this.session = session;
        }

        static FbUserSession A03(Home home) {
            return home.session;
        }
    }

    private static final String P = "Lapp/hushmessenger/extension/MarkAllReadTest$";
    private static final String SESSION = "Lcom/facebook/auth/usersession/FbUserSession;";
    static final String ROUTE = P + "Manager;->A03(" + P + "Chat;" + P + "Manager;Z)V|" + P + "Row;->A00(" + SESSION + P + "Chat;)Z|"
        + P + "Home;->A03(" + P + "Home;)" + SESSION + "|" + P + "Chat;->A11:" + P + "Folder;";

    @Test public void markAllMarksTheUnreadChatsUnderChatsThroughMessengersOwnCheck() throws Throwable {
        on();
        FbUserSession session = new FbUserSession("1");
        List<Object> rows = new ArrayList<>(List.of(
            new Chat("unread", Folder.INBOX, true), "a header row", new Chat("read", Folder.INBOX, false),
            new Chat("archived", Folder.ARCHIVED, true), new Chat("request", Folder.PENDING, true), new Chat("also unread", Folder.INBOX, true)));
        assertSame("The list goes on to Messenger as it was", rows, MarkAllRead.listed(rows));

        assertEquals(2, MarkAllRead.markAll(new Home(session)));
        assertEquals("Each through the mark Mark as read makes, from the newest message", List.of("unread", "also unread"), Manager.marked);
        assertEquals("with a manager made for the home screen's account", List.of(session), Manager.madeFor);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aListOfArchivedChatsOrRequestsDoesntStandInForTheChatList() throws Throwable {
        on();
        MarkAllRead.listed(List.of(new Chat("unread", Folder.INBOX, true)));
        MarkAllRead.listed(List.of(new Chat("request", Folder.PENDING, true), new Chat("archived", Folder.ARCHIVED, true)));
        MarkAllRead.listed(List.of());
        assertEquals(1, MarkAllRead.markAll(new Home(new FbUserSession("1"))));
        assertEquals(List.of("unread"), Manager.marked);

        // Off, the lists aren't read at all.
        Settings.preferences.edit().putBoolean(MarkAllRead.KEY, false).commit();
        MarkAllRead.listed(List.of(new Chat("later", Folder.INBOX, true)));
        Manager.marked.clear();
        assertEquals(1, MarkAllRead.markAll(new Home(new FbUserSession("1"))));
        assertEquals(List.of("unread"), Manager.marked);
    }

    @Test public void withoutTheRouteNothingIsMarked() {
        on();
        MarkAllRead.routeForTests = null;
        assertEquals("The unpatched stub names nothing", "", HostScreens.markReadRoute());
        MarkAllRead.listed(List.of(new Chat("unread", Folder.INBOX, true)));
        assertThrows(IllegalStateException.class, () -> MarkAllRead.markAll(new Home(new FbUserSession("1"))));
        assertEquals(List.of(), Manager.marked);
        // No account yet is a failure too, never a mark under nobody.
        MarkAllRead.routeForTests = ROUTE;
        assertThrows(IllegalStateException.class, () -> MarkAllRead.markAll(new Home(null)));
    }

    @Test public void clearingTheNumberTakesTodaysCountOffUntilItDropsBelowIt() {
        on();
        assertFalse("Nothing counted yet, nothing to clear", MarkAllRead.clearNumber());
        assertEquals(3, UnreadBadge.total(null, "t", "s", 0, 3, 0, 0, 0));
        assertTrue(MarkAllRead.clearNumber());
        assertEquals("The stuck count comes off", 0, UnreadBadge.total(null, "t", "s", 0, 3, 0, 0, 0));
        assertEquals("and a new chat counts above it", 2, UnreadBadge.total(null, "t", "s", 0, 5, 0, 0, 0));
        assertEquals("A count under it lowers it", 0, UnreadBadge.total(null, "t", "s", 0, 1, 0, 0, 0));
        assertEquals(1, Settings.preferences.getInt(MarkAllRead.FLOOR, 0));
        assertEquals(1, UnreadBadge.total(null, "t", "s", 0, 2, 0, 0, 0));
        assertEquals("and none left clears it", 0, UnreadBadge.total(null, "t", "s", 0, 0, 0, 0, 0));
        assertFalse(Settings.preferences.contains(MarkAllRead.FLOOR));
        assertEquals(4, UnreadBadge.total(null, "t", "s", 0, 4, 0, 0, 0));

        // Turning the switch off gives Messenger's whole count back.
        assertTrue(MarkAllRead.clearNumber());
        Settings.preferences.edit().putBoolean(MarkAllRead.KEY, false).commit();
        assertEquals(4, UnreadBadge.total(null, "t", "s", 0, 4, 0, 0, 0));
        assertFalse(Settings.preferences.contains(MarkAllRead.FLOOR));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    private static void on() {
        Settings.preferences.edit().putBoolean(MarkAllRead.KEY, true).commit();
    }

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        UnreadBadge.resetForTests();
        MarkAllRead.resetForTests();
        MarkAllRead.routeForTests = ROUTE;
        Manager.marked.clear();
        Manager.madeFor.clear();
    }

    @After public void restore() {
        MarkAllRead.resetForTests();
        UnreadBadge.resetForTests();
    }
}

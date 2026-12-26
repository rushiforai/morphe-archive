package app.hushmessenger.extension;

import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class LocalPinsTest {
    public static final class Key {
        final String id;

        public Key(String id) {
            this.id = id;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** A chat row's hash reads the pinned flag in Messenger, which is why LocalPins may only compare rows by identity. */
    public static final class Summary {
        public Key key;
        public boolean flag;
        public boolean other;
        /** The last activity the chat list shows, in Messenger's milliseconds. */
        public long time;

        public Summary(String id) {
            key = new Key(id);
        }

        static Summary at(String id, long time) {
            Summary row = new Summary(id);
            row.time = time;
            return row;
        }

        static Summary pinnedAt(String id, long time) {
            Summary row = at(id, time);
            row.flag = true;
            return row;
        }

        @Override public boolean equals(Object o) {
            return o instanceof Summary && ((Summary) o).key.id.equals(key.id) && ((Summary) o).flag == flag;
        }

        @Override public int hashCode() {
            return key.id.hashCode() + (flag ? 1 : 0);
        }

        @Override public String toString() {
            return key.id;
        }
    }

    /** An item in Messenger's list that isn't a chat, like a section header. */
    public static final class Header {
    }

    public static final class Rows extends ArrayList<Object> {
        public static Rows copyOf(Collection<?> rows) {
            Rows copy = new Rows();
            copy.addAll(rows);
            return copy;
        }
    }

    public static final class Supplier {
        public Rows list;
        public int count;
        /** A long that isn't the chat's, for a route that names the wrong one. */
        public long seen;
        int subscribed;

        Supplier(Object... rows) {
            list = Rows.copyOf(Arrays.asList(rows));
        }

        private static void subscribe(Supplier supplier, boolean retry) {
            assertTrue(retry);
            supplier.subscribed++;
        }
    }

    private static final String SUMMARY = "Lapp/hushmessenger/extension/LocalPinsTest$Summary;";
    private static final String SUPPLIER = "Lapp/hushmessenger/extension/LocalPinsTest$Supplier;";
    private static final String ROUTE = SUMMARY + "->key:Lapp/hushmessenger/extension/LocalPinsTest$Key;|" + SUMMARY + "->flag:Z|" + SUMMARY + "->other:Z|"
        + SUPPLIER + "->list:Lapp/hushmessenger/extension/LocalPinsTest$Rows;|" + SUPPLIER + "->subscribe(" + SUPPLIER + "Z)V|" + SUPPLIER + "->count:I";
    /** The route a patch that proved the chat list's time writes (#422). */
    private static final String TIMED = ROUTE + "|" + SUMMARY + "->time:J";

    private Context context;

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().putBoolean(LocalPins.KEY, true).commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        ShadowToast.reset();
        LocalPins.resetForTests();
        File folder = context.getDatabasePath(LocalPins.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        account("100");
        LocalPins.route = LocalPins.Route.of(ROUTE, LocalPinsTest.class.getClassLoader());
    }

    private void account(String id) throws IOException {
        assertTrue(new File(context.getDatabasePath(LocalPins.KEY).getParentFile(), "msys_database_" + id).createNewFile());
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static List<String> order(Supplier supplier) {
        List<String> names = new ArrayList<>();
        for (Object row : supplier.list) names.add(row.toString());
        return names;
    }

    /** Messenger's next process: nothing kept in memory, the saved pins still in its preferences. */
    private void restart() throws Exception {
        LocalPins.resetForTests();
        LocalPins.route = LocalPins.Route.of(ROUTE, LocalPinsTest.class.getClassLoader());
    }

    @Test public void aPinPastTheAccountsLimitStaysHereAndSitsUnderItsServerPins() {
        Summary server = new Summary("server");
        server.other = true;
        Summary first = new Summary("first");
        Summary second = new Summary("second");
        Summary plain = new Summary("plain");
        Header header = new Header();
        Supplier supplier = new Supplier(server, header, plain, second, first);

        assertTrue("Messenger's count said the account is full", LocalPins.pinFull(second.key));
        assertTrue(LocalPins.pinFull(first.key));
        LocalPins.arrange(supplier);

        assertTrue(first.flag);
        assertTrue(second.flag);
        assertFalse(plain.flag);
        assertEquals("Pinned order, not list order, and nothing dropped",
            Arrays.asList("server", "second", "first", header.toString(), "plain"), order(supplier));
        assertTrue(Settings.lastActive(LocalPins.KEY) > 0);
    }

    @Test public void keepingAPinRunsTheListsOwnSubscribeAndSaysSo() {
        Summary chat = new Summary("chat");
        Supplier supplier = new Supplier(new Summary("plain"), chat);
        LocalPins.arrange(supplier);

        assertTrue(LocalPins.pinFull(chat.key));
        idle();
        assertEquals(1, supplier.subscribed);
        assertEquals(new SettingsText(context).get("local_pin_kept"), ShadowToast.getTextOfLatestToast());

        LocalPins.arrange(supplier);
        assertTrue(LocalPins.unpinning(chat.key));
        idle();
        assertEquals(2, supplier.subscribed);
        assertEquals(new SettingsText(context).get("local_pin_removed"), ShadowToast.getTextOfLatestToast());
    }

    @Test public void anUnchangedListIsLeftAloneSoRepeatedReadsDontChurnIt() {
        Summary chat = new Summary("chat");
        Supplier supplier = new Supplier(chat, new Summary("plain"));
        assertTrue(LocalPins.pinFull(chat.key));
        Rows before = supplier.list;
        LocalPins.arrange(supplier);
        assertSame(before, supplier.list);
        assertTrue(chat.flag);
    }

    @Test public void theFirstListWithASavedPinReloadsOnceSoMessengersOwnPinsGetTheirFlags() throws Exception {
        assertTrue(LocalPins.pinFull(new Key("chat")));
        restart();
        Summary chat = new Summary("chat");
        Supplier empty = new Supplier();
        LocalPins.arrange(empty);
        Supplier other = new Supplier(new Summary("plain"));
        LocalPins.arrange(other);
        Supplier supplier = new Supplier(new Summary("plain"), chat);
        LocalPins.arrange(supplier);
        LocalPins.arrange(supplier);
        assertEquals("Not before it had a chance to load", 0, supplier.subscribed);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        assertEquals(1, supplier.subscribed);
        assertEquals("No saved pin on these lists", 0, empty.subscribed + other.subscribed);
        LocalPins.arrange(supplier);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        assertEquals("Reads that follow don't start it again", 1, supplier.subscribed);
    }

    @Test public void pinsComeBackAfterARestartInTheSameOrder() throws Exception {
        Summary a = new Summary("a");
        Summary b = new Summary("b");
        assertTrue(LocalPins.pinFull(b.key));
        assertTrue(LocalPins.pinFull(a.key));
        restart();

        Summary againA = new Summary("a");
        Summary againB = new Summary("b");
        Supplier supplier = new Supplier(new Summary("plain"), againA, againB);
        LocalPins.arrange(supplier);
        assertEquals(Arrays.asList("b", "a", "plain"), order(supplier));
        assertTrue(againA.flag && againB.flag);
    }

    @Test public void aNewlyLoadedRowForTheSameChatGetsMarkedToo() {
        Summary chat = new Summary("chat");
        assertTrue(LocalPins.pinFull(chat.key));
        LocalPins.arrange(new Supplier(new Summary("plain"), chat));

        Summary fresh = new Summary("chat");
        Supplier supplier = new Supplier(new Summary("plain"), fresh);
        LocalPins.arrange(supplier);
        assertTrue("A list update builds new rows", fresh.flag);
        assertEquals(Arrays.asList("chat", "plain"), order(supplier));
    }

    @Test public void unpinningTakesItOffTheRowAndOutOfTheSavedPins() throws Exception {
        Summary chat = new Summary("chat");
        Supplier supplier = new Supplier(new Summary("plain"), chat);
        assertFalse("Nothing to unpin yet", LocalPins.unpinRow(false, chat));
        assertTrue(LocalPins.pinFull(chat.key));
        LocalPins.arrange(supplier);

        assertTrue(LocalPins.unpinRow(false, chat));
        assertFalse("The Pin row steps aside for it", LocalPins.pinRow(true, chat));

        assertTrue(LocalPins.unpinning(chat.key));
        LocalPins.arrange(supplier);
        assertFalse(chat.flag);
        assertFalse(LocalPins.unpinRow(false, chat));

        restart();
        assertFalse("It stays gone", LocalPins.unpinning(chat.key));
        Summary again = new Summary("chat");
        LocalPins.arrange(new Supplier(again));
        assertFalse(again.flag);
    }

    @Test public void anUnpinThatReloadsFreshRowsLeavesTheDrawnRowMarkedSoTheListRedrawsIt() {
        // On a phone an unpin's reload brings new rows. The drawn row still points at the old one, so clearing that one
        // made the two compare equal and the pin mark stayed until a restart.
        Summary drawn = new Summary("chat");
        Supplier supplier = new Supplier(new Summary("plain"), drawn);
        assertTrue(LocalPins.pinFull(drawn.key));
        LocalPins.arrange(supplier);
        assertTrue(drawn.flag);

        assertTrue(LocalPins.unpinning(drawn.key));
        Summary fresh = new Summary("chat");
        supplier.list = Rows.copyOf(Arrays.asList(new Summary("plain"), fresh));
        LocalPins.arrange(supplier);
        assertFalse(fresh.flag);
        assertNotEquals("The list sees the chat change and redraws it", drawn, fresh);
        assertEquals(Arrays.asList("plain", "chat"), order(supplier));

        // If that old row ever comes back in a list, its mark comes off there.
        supplier.list = Rows.copyOf(Arrays.asList(new Summary("plain"), drawn));
        LocalPins.arrange(supplier);
        assertFalse(drawn.flag);
        assertEquals(drawn, fresh);
    }

    @Test public void aServerPinsUnpinStillGoesToTheServer() {
        assertFalse(LocalPins.unpinning(new Key("server")));
        Summary server = new Summary("server");
        server.flag = true;
        assertTrue("Messenger's own Unpin row stays", LocalPins.unpinRow(true, server));
    }

    @Test public void thePinRowComesBackOnChatsMessengerRefusesAndThatPinStaysHere() {
        Summary refused = new Summary("refused");
        assertTrue(LocalPins.pinRow(false, refused));
        assertTrue("The server can't take this one, so the pin call stops here", LocalPins.pinning(refused.key));
        assertFalse("Only once", LocalPins.pinning(refused.key));
        Supplier supplier = new Supplier(new Summary("plain"), refused);
        LocalPins.arrange(supplier);
        assertTrue(refused.flag);
        assertEquals(Arrays.asList("refused", "plain"), order(supplier));
    }

    @Test public void aChatMessengerOffersPinForStillGoesToTheServerUntilFull() {
        Summary chat = new Summary("chat");
        assertTrue(LocalPins.pinRow(true, chat));
        assertFalse("Messenger's own pin keeps going", LocalPins.pinning(chat.key));
        assertTrue("Unless its count says full", LocalPins.pinFull(chat.key));
    }

    @Test public void anAlreadyPinnedChatNeverGetsAPinRow() {
        Summary server = new Summary("server");
        server.flag = true;
        assertFalse(LocalPins.pinRow(false, server));
        server.flag = false;
        server.other = true;
        assertFalse(LocalPins.pinRow(false, server));
        assertFalse("Messenger offered no row and none was promised", LocalPins.pinning(server.key));
    }

    @Test public void offPauseSafeModeAndAMissingControlBringStockBackAndKeepThePins() throws Exception {
        for (String state : new String[] {"off", "paused", "safe", "missing"}) {
            reset();
            Set<String> installed = Settings.installed;
            Summary chat = new Summary("chat");
            Supplier supplier = new Supplier(new Summary("plain"), chat);
            assertTrue(state, LocalPins.pinFull(chat.key));
            LocalPins.arrange(supplier);
            assertTrue(state, chat.flag);
            idle();
            int subscribes = supplier.subscribed;

            Settings.preferences.edit().putBoolean(LocalPins.KEY, !state.equals("off"))
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(context);
            if (state.equals("missing")) Settings.installed = Collections.emptySet();

            Summary fresh = new Summary("chat");
            Supplier stock = new Supplier(new Summary("plain"), fresh);
            LocalPins.arrange(stock);
            LocalPins.arrange(supplier);
            assertFalse(state + " takes the mark back off", chat.flag);
            assertFalse(state, fresh.flag);
            assertEquals(state + " keeps Messenger's order", Arrays.asList("plain", "chat"), order(stock));

            assertFalse(state, LocalPins.pinRow(false, chat));
            assertTrue(state, LocalPins.pinRow(true, chat));
            assertFalse(state, LocalPins.unpinRow(false, chat));
            assertTrue(state, LocalPins.unpinRow(true, chat));
            assertFalse(state + " lets the can't pin dialog show", LocalPins.pinFull(new Key("another")));
            assertFalse(state, LocalPins.pinning(new Key("another")));
            assertFalse(state, LocalPins.unpinning(chat.key));
            idle();
            assertEquals(state, subscribes, supplier.subscribed);

            Settings.installed = installed;
            Settings.preferences.edit().putBoolean(LocalPins.KEY, true).putBoolean("paused", false).putBoolean("safe_mode", false).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(context);
            restart();
            Summary back = new Summary("chat");
            Supplier later = new Supplier(new Summary("plain"), back);
            LocalPins.arrange(later);
            assertTrue(state + " kept the pin for later", back.flag);
            assertEquals(state, Arrays.asList("chat", "plain"), order(later));
        }
    }

    @Test public void eachAccountKeepsItsOwnPins() throws Exception {
        assertTrue(LocalPins.pinFull(new Key("mine")));
        File folder = context.getDatabasePath(LocalPins.KEY).getParentFile();
        assertTrue(new File(folder, "msys_database_100").delete());
        account("200");
        restart();

        Summary mine = new Summary("mine");
        LocalPins.arrange(new Supplier(mine));
        assertFalse(mine.flag);
    }

    @Test public void noAccountYetIsAskedAgainOnlyAfterAPause() throws Exception {
        assertTrue(LocalPins.pinFull(new Key("mine")));
        assertTrue(new File(context.getDatabasePath(LocalPins.KEY).getParentFile(), "msys_database_100").delete());
        restart();
        Summary early = new Summary("mine");
        LocalPins.arrange(new Supplier(early));
        assertFalse(early.flag);

        account("100");
        Summary next = new Summary("mine");
        LocalPins.arrange(new Supplier(next));
        assertFalse("the next draw doesn't list the database folder again", next.flag);

        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(2000));
        Summary later = new Summary("mine");
        LocalPins.arrange(new Supplier(later));
        assertTrue(later.flag);
    }

    @Test public void aTapRightAfterSignInDoesntWaitOutThePause() throws Exception {
        assertTrue(LocalPins.pinFull(new Key("mine")));
        assertTrue(new File(context.getDatabasePath(LocalPins.KEY).getParentFile(), "msys_database_100").delete());
        restart();
        LocalPins.arrange(new Supplier(new Summary("chat")));
        account("100");
        assertTrue(LocalPins.unpinning(new Key("mine")));
        assertTrue(LocalPins.pinFull(new Key("chat")));
    }

    @Test public void theCurrentAccountComesFromItsDatabase() {
        File folder = context.getDatabasePath(LocalPins.KEY).getParentFile();
        assertEquals("100", LocalSearchStore.currentUser(folder));
        assertTrue(new File(folder, "msys_database_100").delete());
        assertNull(LocalSearchStore.currentUser(folder));
    }

    @Test public void withNoAccountToSaveUnderThePinIsLeftToMessenger() throws Exception {
        File folder = context.getDatabasePath(LocalPins.KEY).getParentFile();
        assertTrue(new File(folder, "msys_database_100").delete());
        restart();
        assertFalse("The can't pin dialog tells them, rather than a pin that disappears", LocalPins.pinFull(new Key("chat")));
    }

    @Test public void aBuildWithNoRouteStaysStock() {
        LocalPins.route = null;
        Summary chat = new Summary("chat");
        Supplier supplier = new Supplier(new Summary("plain"), chat);
        assertFalse(LocalPins.pinFull(chat.key));
        assertFalse(LocalPins.pinning(chat.key));
        assertFalse(LocalPins.unpinning(chat.key));
        assertFalse(LocalPins.pinRow(false, chat));
        assertTrue(LocalPins.pinRow(true, chat));
        assertFalse(LocalPins.unpinRow(false, chat));
        LocalPins.arrange(supplier);
        assertEquals(Arrays.asList("plain", "chat"), order(supplier));
    }

    private void sortOn() throws Exception {
        Settings.preferences.edit().putBoolean(LocalPins.SORT, true).commit();
        LocalPins.route = LocalPins.Route.of(TIMED, LocalPinsTest.class.getClassLoader());
    }

    /** #422: Messenger's own pins go newest first, in the places they hold, and every other row stays where it was. */
    @Test public void theSortPutsMessengersOwnPinsNewestFirstAndLeavesTheRestWhereTheyAre() throws Exception {
        sortOn();
        Summary old = Summary.pinnedAt("old", 100);
        Summary newest = Summary.at("newest", 300);
        newest.other = true;
        Summary middle = Summary.pinnedAt("middle", 200);
        Header header = new Header();
        Supplier supplier = new Supplier(old, newest, middle, header, Summary.at("busy", 999), Summary.at("quiet", 50));

        LocalPins.arrange(supplier);
        assertEquals(Arrays.asList("newest", "middle", "old", header.toString(), "busy", "quiet"), order(supplier));
        assertFalse("Only read, never marked", newest.flag);
        assertTrue(Settings.lastActive(LocalPins.KEY) > 0);

        Rows sorted = supplier.list;
        LocalPins.arrange(supplier);
        assertSame("A sorted list is left alone", sorted, supplier.list);
        assertEquals("Not before it had a chance to load", 0, supplier.subscribed);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        assertEquals("The first list has no flags on Messenger's pins yet, so it reloads once", 1, supplier.subscribed);
        LocalPins.arrange(supplier);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        assertEquals(1, supplier.subscribed);
    }

    @Test public void theSortTakesThePinsKeptOnThisPhoneByTheirTimeNotTheOrderTheyWerePinned() throws Exception {
        sortOn();
        Summary first = Summary.at("first", 10);
        Summary second = Summary.at("second", 30);
        Summary third = Summary.at("third", 20);
        assertTrue(LocalPins.pinFull(first.key));
        assertTrue(LocalPins.pinFull(second.key));
        assertTrue(LocalPins.pinFull(third.key));
        Supplier supplier = new Supplier(Summary.at("plain", 99), first, second, third);

        LocalPins.arrange(supplier);
        assertEquals(Arrays.asList("second", "third", "first", "plain"), order(supplier));
        assertTrue(first.flag && second.flag && third.flag);

        Settings.preferences.edit().putBoolean(LocalPins.SORT, false).commit();
        Supplier unsorted = new Supplier(Summary.at("plain", 99), Summary.at("first", 10), Summary.at("second", 30), Summary.at("third", 20));
        LocalPins.arrange(unsorted);
        assertEquals("The saved order is still there", Arrays.asList("first", "second", "third", "plain"), order(unsorted));
    }

    @Test public void theSortMixesMessengersPinsAndTheOnesKeptHere() throws Exception {
        sortOn();
        Summary local = Summary.at("local", 50);
        assertTrue(LocalPins.pinFull(local.key));
        Summary server = Summary.pinnedAt("server", 10);
        Summary other = Summary.at("other", 30);
        other.other = true;
        Supplier supplier = new Supplier(server, other, Summary.at("plain", 70), local);

        LocalPins.arrange(supplier);
        assertEquals(Arrays.asList("local", "other", "server", "plain"), order(supplier));
    }

    @Test public void aSavedPinThatIsntOnThisListDoesntStopMessengersPinsSorting() throws Exception {
        sortOn();
        assertTrue(LocalPins.pinFull(new Key("elsewhere")));
        Supplier supplier = new Supplier(Summary.pinnedAt("old", 1), Summary.pinnedAt("new", 2), Summary.at("plain", 3));
        LocalPins.arrange(supplier);
        assertEquals(Arrays.asList("new", "old", "plain"), order(supplier));
    }

    @Test public void equalTimesKeepTheirOrderAndPinsWithNoTimeGoAfterTheOnesWithOne() throws Exception {
        sortOn();
        Supplier supplier = new Supplier(Summary.pinnedAt("none", 0), Summary.pinnedAt("tieA", 5), Summary.pinnedAt("tieB", 5),
            Summary.pinnedAt("below", -1), Summary.pinnedAt("latest", 7), Summary.at("plain", 9));
        LocalPins.arrange(supplier);
        assertEquals(Arrays.asList("latest", "tieA", "tieB", "none", "below", "plain"), order(supplier));

        Supplier reversed = new Supplier(Summary.pinnedAt("tieB", 5), Summary.pinnedAt("tieA", 5));
        LocalPins.arrange(reversed);
        assertEquals("A tie keeps the order Messenger gave it", Arrays.asList("tieB", "tieA"), order(reversed));
    }

    /**
     * With the sort off, paused, in safe mode, missing, or on a route with no time, the order is today's. With Pin more
     * chats off the sort still orders Messenger's own pins, and the pin kept on the phone stays an ordinary row (#422).
     */
    @Test public void withTheSortOffOrPausedThePinsKeepTodaysOrder() throws Exception {
        for (String state : new String[] {"sort off", "no time", "off", "paused", "safe", "missing"}) {
            reset();
            sortOn();
            Set<String> installed = Settings.installed;
            assertTrue(state, LocalPins.pinFull(new Key("local")));
            if (state.equals("sort off")) Settings.preferences.edit().putBoolean(LocalPins.SORT, false).commit();
            if (state.equals("no time")) LocalPins.route = LocalPins.Route.of(ROUTE, LocalPinsTest.class.getClassLoader());
            Settings.preferences.edit().putBoolean(LocalPins.KEY, !state.equals("off"))
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(context);
            if (state.equals("missing")) Settings.installed = Collections.emptySet();

            Supplier supplier = new Supplier(Summary.pinnedAt("server", 1), Summary.pinnedAt("server2", 9), Summary.at("plain", 50),
                Summary.at("local", 99));
            LocalPins.arrange(supplier);
            boolean on = state.equals("sort off") || state.equals("no time");
            List<String> expected = on ? Arrays.asList("server", "server2", "local", "plain")
                : state.equals("off") ? Arrays.asList("server2", "server", "plain", "local") : Arrays.asList("server", "server2", "plain", "local");
            assertEquals(state, expected, order(supplier));
            Settings.installed = installed;
        }
        Settings.preferences.edit().putBoolean("paused", false).putBoolean("safe_mode", false).commit();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
    }

    /** A route from before the time was proved still pins; a time that isn't the chat's own long is refused, so nothing runs. */
    @Test public void anOldRouteStillWorksAndABadTimeIsRefused() throws Exception {
        ClassLoader loader = LocalPinsTest.class.getClassLoader();
        assertNull(LocalPins.Route.of(ROUTE, loader).time);
        assertEquals(long.class, LocalPins.Route.of(TIMED, loader).time.getType());
        for (String bad : new String[] {ROUTE + "|" + SUMMARY + "->flag:Z", ROUTE + "|" + SUPPLIER + "->seen:J", TIMED + "|" + SUMMARY + "->time:J",
                ROUTE + "|" + SUMMARY + "->gone:J", ROUTE + "|time"}) {
            try {
                LocalPins.Route.of(bad, loader);
                fail(bad);
            } catch (IllegalStateException | ReflectiveOperationException expected) {
                // Refused: the patch can only have written a proved route.
            }
        }
    }

    @Test public void theSortSitsUnderPinMoreChats() {
        assertEquals(LocalPins.KEY, Settings.SUB_SWITCHES.get(LocalPins.SORT));
        assertTrue(Settings.installed.contains(LocalPins.KEY));
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            View title = root.findViewWithTag("title_line_" + LocalPins.SORT);
            assertNotNull("Its row is in settings", title);
            View owner = root.findViewWithTag("title_line_" + LocalPins.KEY);
            assertNotNull(owner);
            ViewGroup meet = (ViewGroup) owner.getParent();
            while (!isAncestor(meet, title)) meet = (ViewGroup) meet.getParent();
            assertEquals("in the block Pin more chats heads", 2, meet.getChildCount());
        }
    }

    private static boolean isAncestor(ViewGroup group, View view) {
        for (View at = view; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            if (at == group) return true;
        }
        return false;
    }

    @Test public void aRowThatIsntAChatKeepsMessengersAnswer() {
        assertTrue(LocalPins.pinRow(true, new Header()));
        assertFalse(LocalPins.pinRow(false, new Header()));
        assertFalse(LocalPins.unpinRow(false, null));
    }
}

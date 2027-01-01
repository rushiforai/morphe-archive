package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Select all on Messenger's newer Delete messages: the chip, what it ticks and what it says (#207). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class UnsendPickingTest {
    /** A chat list the way the search meets it: a RecyclerView whose rows keep their message one object down. */
    public static final class ChatList extends RecyclerView {
        final List<Object> rows = new ArrayList<>();

        ChatList(Context context) {
            super(context);
        }
    }

    /** A picking mode message, which only the ids seam knows how to read. */
    public static final class Item {
        final String id;

        Item(String id) {
            this.id = id;
        }
    }

    public static final class Row {
        final Item item;

        Row(Item item) {
            this.item = item;
        }
    }

    /**
     * A 591 chat row as the search meets it: a holder whose render info holds the row's component, which holds the row
     * model, which holds the message, four objects down, next to a tree of the holder's own objects (#429).
     */
    public static final class Holder {
        final Tree tree = new Tree();
        final Info info;

        Holder(Item item) {
            info = new Info(new Component(new RowModel(item)));
        }
    }

    public static final class Leaf {
        final Object a = new Object(), b = new Object(), c = new Object(), d = new Object(), e = new Object(), f = new Object();
    }

    public static final class Tree {
        final Leaf a = new Leaf(), b = new Leaf(), c = new Leaf(), d = new Leaf(), e = new Leaf(), f = new Leaf(), g = new Leaf(), h = new Leaf();
    }

    public static final class Info {
        final Component component;

        Info(Component component) {
            this.component = component;
        }
    }

    public static final class Component {
        final RowModel row;

        Component(RowModel row) {
            this.row = row;
        }
    }

    public static final class RowModel {
        final Item message;

        RowModel(Item message) {
            this.message = message;
        }
    }

    /** A date line between messages, with no message of its own. */
    public static final class Divider {
        final String label = "Today";
    }

    /** Messenger's Delete bar, which keeps the chat's view. */
    public static final class Bar {
        final View A02;

        Bar(View view) {
            A02 = view;
        }
    }

    /** Named like Messenger's, which is all the extension checks. */
    public static final class EnterBulkDeleteEvent {
        final int A00;
        final boolean A01;

        EnterBulkDeleteEvent(int count) {
            A00 = count;
            A01 = false;
        }
    }

    public static final class ExitBulkDeleteEvent { }

    /** An Enter event with two ints, so neither can be taken for the count. */
    public static final class OddEnterBulkDeleteEvent {
        final int A00 = 1;
        final int A01 = 2;
    }

    private static final Object PICKER = new Object();
    private static final Object CHAT = new Object();
    private static final Object SINK = new Object();
    private final Item a = new Item("a");
    private final Item b = new Item("b");
    private final Item c = new Item("c");
    /** What Messenger has ticked, in tick order, and every call Select all made, as the id and + or -. */
    private final List<Object> selected = new ArrayList<>();
    private final List<String> calls = new ArrayList<>();
    private UnsendPicking.Picker stockPicker;
    private UnsendPicking.Ids stockIds;
    private Bar bar;

    @Before public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
        stockPicker = UnsendPicking.picker;
        stockIds = UnsendPicking.ids;
        UnsendPicking.ids = value -> value instanceof Item ? ((Item) value).id : null;
        UnsendPicking.picker = (who, key, sink, message, on) -> {
            assertSame(PICKER, who);
            assertSame(CHAT, key);
            assertSame(SINK, sink);
            calls.add(((Item) message).id + (on ? "+" : "-"));
            messengerPicks((Item) message, on);
        };
    }

    @After public void restore() {
        UnsendPicking.ended();
        UnsendPicking.picker = stockPicker;
        UnsendPicking.ids = stockIds;
        UnsendPicking.ticking = false;
    }

    private static void on() {
        Settings.preferences.edit().putBoolean(UnsendMore.KEY, true).commit();
    }

    private static void pass(long ms) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }

    /**
     * What Delete and a circle tap do in Messenger: the patched call reports itself to the extension first, ticks or
     * unticks the message, then tells the Delete bar how many are ticked.
     */
    private void messengerPicks(Item message, boolean on) {
        UnsendPicking.picked(PICKER, CHAT, SINK, message);
        if (!on) selected.remove(message);
        else if (!selected.contains(message)) selected.add(message);
        UnsendPicking.bulkDelete(bar, null, null, null, new EnterBulkDeleteEvent(selected.size()));
    }

    /** An activity showing a chat list with [rows], and the Delete bar over it. */
    private Activity showing(Object... rows) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        ChatList list = new ChatList(activity);
        list.rows.addAll(Arrays.asList(rows));
        return showingList(activity, list);
    }

    /** [activity] showing [list], and the Delete bar over it. */
    private Activity showingList(Activity activity, View list) {
        FrameLayout frame = new FrameLayout(activity);
        frame.addView(list);
        activity.setContentView(frame);
        bar = new Bar(frame);
        pass(0);
        return activity;
    }

    /** The chips over the chat. */
    private static List<TextView> chips(Activity activity) {
        List<TextView> found = new ArrayList<>();
        ViewGroup content = activity.findViewById(android.R.id.content);
        for (int i = 0; i < content.getChildCount(); i++) {
            if (content.getChildAt(i) instanceof TextView) found.add((TextView) content.getChildAt(i));
        }
        return found;
    }

    private static TextView chip(Activity activity) {
        List<TextView> found = chips(activity);
        assertTrue(found.size() <= 1);
        return found.isEmpty() ? null : found.get(0);
    }

    private static void says(String text, TextView chip) {
        assertEquals(text, chip.getText().toString());
        assertEquals(text, chip.getContentDescription().toString());
    }

    @Test public void theChipComesWithDeleteMessagesAndGoesWhenPickingEnds() {
        on();
        Activity activity = showing(new Row(a), new Divider(), new Row(b), new Row(c));
        assertNull(chip(activity));
        messengerPicks(b, true);
        TextView chip = chip(activity);
        assertNotNull(chip);
        says("Select all", chip);
        assertTrue(chip.isClickable());
        messengerPicks(a, true);
        assertEquals(1, chips(activity).size());
        UnsendPicking.bulkDelete(bar, null, null, null, new ExitBulkDeleteEvent());
        pass(0);
        assertNull(chip(activity));
        assertNull(UnsendPicking.last);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** #454: the window detaching the whole chat walks content's children, the chat first, so the chip can't go mid-walk. */
    @Test public void leavingTheWholeScreenTakesTheChipAfterTheDetachWalk() {
        on();
        Activity activity = showing(new Row(a), new Row(b));
        messengerPicks(a, true);
        TextView chip = chip(activity);
        assertNotNull(chip);
        ViewGroup content = activity.findViewById(android.R.id.content);
        ((ViewGroup) content.getParent()).removeView(content);
        pass(0);
        assertNull(chip.getParent());
        assertNull(UnsendPicking.last);
    }

    /**
     * Select all makes the circle tap's call once for each message the chat has loaded, in the list's order, a message
     * two rows show included, and keeps the message you held as the one to look for. Unselect all unticks them.
     */
    @Test public void selectAllTicksEveryLoadedMessageOnceAndUnselectAllUnticksThem() {
        on();
        Activity activity = showing(new Row(a), new Divider(), new Row(b), new Row(c), new Row(c));
        messengerPicks(b, true);
        TextView chip = chip(activity);
        chip.performClick();
        assertEquals(Arrays.asList("a+", "b+", "c+"), calls);
        assertEquals(Arrays.asList(b, a, c), selected);
        says("Unselect all", chip);
        assertSame(b, UnsendPicking.last.message.get());
        assertFalse(UnsendPicking.ticking);
        calls.clear();
        chip.performClick();
        assertEquals(Arrays.asList("a-", "b-", "c-"), calls);
        assertTrue(selected.isEmpty());
        says("Select all", chip);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** 0.35.0 looked three objects into each row, and 591's rows keep their message four down: "No messages to select" (#429). */
    @Test public void selectAllReachesMessagesKeptFourObjectsDownLike591sRows() {
        on();
        Activity activity = showing(new Holder(a), new Divider(), new Holder(b), new Holder(c));
        messengerPicks(b, true);
        TextView chip = chip(activity);
        chip.performClick();
        assertEquals(Arrays.asList("a+", "b+", "c+"), calls);
        says("Unselect all", chip);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /**
     * 591 keeps the rows in the list's adapter's binder, past what the list search read of the view, and each row's
     * message behind its render info, past what the row search read of the holder's component tree (#429).
     */
    @Test public void selectAllReadsTheRowsFrom591sAdapterAndBinder() {
        on();
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        showingList(activity, Chat591.list(activity, Chat591.text(a), Chat591.date(), Chat591.photo(b), Chat591.text(c)));
        messengerPicks(c, true);
        TextView chip = chip(activity);
        chip.performClick();
        assertEquals(Arrays.asList("a+", "b+", "c+"), calls);
        says("Unselect all", chip);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void untickingOneAfterSelectAllPutsSelectAllBack() {
        on();
        Activity activity = showing(new Row(a), new Row(b), new Row(c));
        messengerPicks(a, true);
        TextView chip = chip(activity);
        chip.performClick();
        says("Unselect all", chip);
        messengerPicks(c, false);
        says("Select all", chip);
        // Ticking it again by hand leaves the chip offering to tick them all, which changes nothing but the label.
        messengerPicks(c, true);
        says("Select all", chip);
        calls.clear();
        chip.performClick();
        assertEquals(Arrays.asList("a+", "b+", "c+"), calls);
        says("Unselect all", chip);
    }

    @Test public void withTheSwitchOffMessengerPicksOnItsOwn() {
        Activity activity = showing(new Row(a), new Row(b));
        messengerPicks(b, true);
        messengerPicks(a, true);
        assertNull(chip(activity));
        assertNull(UnsendPicking.last);
        assertTrue(calls.isEmpty());
    }

    @Test public void aChatWithNothingToTickSaysSoAndKeepsSelectAll() {
        on();
        Activity activity = showing(new Divider(), new Divider());
        messengerPicks(b, true);
        TextView chip = chip(activity);
        chip.performClick();
        assertTrue(calls.isEmpty());
        assertEquals("No messages to select", ShadowToast.getTextOfLatestToast());
        says("Select all", chip);
        String missed = Settings.hookErrors.get(UnsendMore.KEY);
        assertTrue("where the search stopped goes to the settings row and Report a problem: " + missed,
            missed.startsWith("Select all found no messages next to " + Item.class.getName() + ": 1 list(s); "));
        assertTrue(missed, missed.substring(0, missed.lastIndexOf('|')).length() <= Settings.MAX_SEARCH_NOTE);
    }

    @Test public void leavingTheChatTakesTheChip() {
        on();
        Activity activity = showing(new Row(a), new Row(b));
        messengerPicks(a, true);
        assertNotNull(chip(activity));
        bar.A02.setVisibility(View.GONE);
        pass(100);
        assertNull(chip(activity));
        assertNull(UnsendPicking.last);
    }

    @Test public void aBarWithoutItsViewOrAnEventWithoutACountChangesNothing() {
        on();
        Activity activity = showing(new Row(a), new Row(b));
        UnsendPicking.bulkDelete(null, null, null, null, new EnterBulkDeleteEvent(1));
        UnsendPicking.bulkDelete(new Object(), null, null, null, new EnterBulkDeleteEvent(1));
        UnsendPicking.bulkDelete(bar, null, null, null, null);
        assertNull(chip(activity));
        assertEquals(-1, UnsendPicking.countOf(new ExitBulkDeleteEvent()));
        assertEquals(-1, UnsendPicking.countOf(new OddEnterBulkDeleteEvent()));
        assertEquals(2, UnsendPicking.countOf(new EnterBulkDeleteEvent(2)));
        // An Enter event whose count can't be read still shows the chip, and its label stays as it was.
        UnsendPicking.bulkDelete(bar, null, null, null, new OddEnterBulkDeleteEvent());
        says("Select all", chip(activity));
        messengerPicks(a, true);
        chip(activity).performClick();
        UnsendPicking.bulkDelete(bar, null, null, null, new OddEnterBulkDeleteEvent());
        says("Unselect all", chip(activity));
        assertTrue(Settings.hookErrors.isEmpty());
    }
}

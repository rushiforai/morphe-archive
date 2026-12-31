package app.hushmessenger.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Looper;
import android.widget.FrameLayout;
import android.widget.ListView;
import androidx.recyclerview.widget.RecyclerView;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Forward several messages lists the chat's messages from Forward and opens the forward screen for each one picked (#398). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class ForwardSeveralTest {
    /** A chat list the way the search meets it: a RecyclerView whose rows keep their message one object down. */
    public static final class ChatList extends RecyclerView {
        final List<Object> rows = new ArrayList<>();

        ChatList(Context context) {
            super(context);
        }
    }

    /** One of the chat list's message models: an id, words in a field declared as text, and when it was sent. */
    public static final class Model {
        final String id;
        final CharSequence text;
        final long time;

        Model(String id, CharSequence text, long time) {
            this.id = id;
            this.text = text;
            this.time = time;
        }
    }

    public static final class Row {
        final Model model;

        Row(Model model) {
            this.model = model;
        }
    }

    /** A 591 chat row: holder, render info, row component and row model, then the message, four objects down (#398). */
    public static final class Holder {
        final Info info;

        Holder(Model model) {
            info = new Info(new Component(new RowModel(model)));
        }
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
        final Model message;

        RowModel(Model message) {
            this.message = message;
        }
    }

    /** A forward event for one message. */
    public static final class Event {
        final Model message;

        Event(Model message) {
            this.message = message;
        }
    }

    private final List<Object> opened = new ArrayList<>();
    private ForwardSeveral.Reader stockReader;
    private ForwardSeveral.Opener stockOpener;

    @Before public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
        stockReader = ForwardSeveral.reader;
        stockOpener = ForwardSeveral.opener;
        ForwardSeveral.resetForTests();
        ForwardSeveral.reader = new ForwardSeveral.Reader() {
            @Override public Object messageOf(Object event) { return event instanceof Event ? ((Event) event).message : null; }
            @Override public String idOf(Object message) { return ((Model) message).id; }
            @Override public Object eventFor(Object held, Object message) { return new Event((Model) message); }
            @Override public boolean isMessage(Object value) { return value instanceof Model; }
            @Override public long sentAt(Object message) { return ((Model) message).time; }
        };
        ForwardSeveral.opener = (forward, event) -> opened.add(event);
    }

    @After public void restore() {
        ForwardSeveral.reader = stockReader;
        ForwardSeveral.opener = stockOpener;
        ForwardSeveral.resetForTests();
    }

    private static void on() {
        Settings.preferences.edit().putBoolean(ForwardSeveral.KEY, true).commit();
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static void pass(long ms) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }

    /** A started chat screen showing one chat list holding [models], one row each. */
    private static ActivityController<Activity> chat(Model... models) {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();
        FrameLayout frame = new FrameLayout(activity);
        ChatList list = new ChatList(activity);
        for (Model model : models) list.rows.add(new Row(model));
        frame.addView(list);
        activity.setContentView(frame);
        idle();
        return controller;
    }

    private static Object messageOf(Object event) {
        return ((Event) event).message;
    }

    @Test public void forwardGoesOnAsItWasWithTheSwitchOffOrNothingElseLoaded() {
        Model held = new Model("m1", "held", 10);
        Model other = new Model("m2", "other", 20);
        Activity activity = chat(held, other).get();
        assertEquals("Off: Messenger's own forward", 0, ForwardSeveral.forward(activity, null, null, null, new Event(held)));
        on();
        Activity alone = chat(held).get();
        assertEquals("Only the held one loaded: Messenger's own forward", 0, ForwardSeveral.forward(alone, null, null, null, new Event(held)));
        ForwardSeveral.opening = true;
        assertEquals("The extension's own forward screen goes through", 0, ForwardSeveral.forward(activity, null, null, null, new Event(held)));
        assertNull(ShadowDialog.getLatestDialog());
        assertTrue("a chat with one message isn't a search that missed", Settings.hookErrors.isEmpty());
    }

    /** 0.35.0 looked three objects into each row, so on 591 Forward found nothing to list and opened Messenger's own (#398). */
    @Test public void forwardListsMessagesKeptFourObjectsDownLike591sRows() {
        on();
        Model older = new Model("m1", "older", 10);
        Model held = new Model("m2", "held", 20);
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();
        FrameLayout frame = new FrameLayout(activity);
        ChatList list = new ChatList(activity);
        list.rows.add(new Holder(older));
        list.rows.add(new Holder(held));
        frame.addView(list);
        activity.setContentView(frame);
        idle();
        assertEquals(1, ForwardSeveral.forward(activity, null, null, null, new Event(held)));
        idle();
        assertEquals(2, ((AlertDialog) ShadowDialog.getLatestDialog()).getListView().getCount());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** 591 keeps the rows in the list's adapter's binder, each message behind a holder's render info (#398). */
    @Test public void forwardReadsTheRowsFrom591sAdapterAndBinder() {
        on();
        Model older = new Model("m1", "older", 10);
        Model photo = new Model("m2", null, 20);
        Model held = new Model("m3", "held", 30);
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();
        FrameLayout frame = new FrameLayout(activity);
        frame.addView(Chat591.list(activity, Chat591.text(older), Chat591.date(), Chat591.photo(photo), Chat591.text(held)));
        activity.setContentView(frame);
        idle();
        assertEquals(1, ForwardSeveral.forward(activity, null, null, null, new Event(held)));
        idle();
        assertEquals(3, ((AlertDialog) ShadowDialog.getLatestDialog()).getListView().getCount());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aSearchThatMissesEvenTheHeldMessageSaysWhereItStopped() {
        on();
        Model held = new Model("m2", "held", 20);
        Activity activity = chat().get();
        assertEquals(0, ForwardSeveral.forward(activity, null, null, null, new Event(held)));
        String missed = Settings.hookErrors.get(ForwardSeveral.KEY);
        assertTrue(missed, missed.startsWith("Forward found no messages next to " + Model.class.getName() + ": 1 list(s); "));
    }

    @Test public void forwardListsTheChatsMessagesOldestFirstWithTheHeldOneTickedAndForwardsThePicks() {
        on();
        Model newest = new Model("m3", "newest", 30);
        Model held = new Model("m2", "  the   held\none  ", 20);
        Model photo = new Model("m1", null, 10);
        Activity activity = chat(newest, held, photo).get();
        Event event = new Event(held);
        assertEquals(1, ForwardSeveral.forward(activity, "session", "chat", "adapter", event));
        idle();
        AlertDialog picker = (AlertDialog) ShadowDialog.getLatestDialog();
        assertTrue(picker.isShowing());
        ListView list = picker.getListView();
        assertEquals(3, list.getCount());
        assertEquals(Arrays.asList("Photo, sticker or file", "the held one", "newest"),
            Arrays.asList(list.getItemAtPosition(0).toString(), list.getItemAtPosition(1).toString(), list.getItemAtPosition(2).toString()));
        assertTrue("The held message starts ticked", list.isItemChecked(1));
        assertFalse(list.isItemChecked(0));
        picker.getButton(DialogInterface.BUTTON_NEUTRAL).performClick();
        idle();
        picker.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        idle();
        assertEquals("The oldest goes first, through an event made from the held one's", 1, opened.size());
        assertSame(photo, messageOf(opened.get(0)));
        assertEquals("Message 1 of 3", ShadowToast.getTextOfLatestToast());
    }

    @Test public void eachForwardScreenOpensAfterComingBackFromTheLast() {
        Model a = new Model("a", "a", 1);
        Model b = new Model("b", "b", 2);
        Model c = new Model("c", "c", 3);
        ActivityController<Activity> controller = chat(a, b, c);
        Event heldEvent = new Event(b);
        ForwardSeveral.Forward forward = new ForwardSeveral.Forward(controller.get(), null, null, null, heldEvent, "b");
        ForwardSeveral.start(forward, controller.get(), Arrays.asList(
            new ForwardSeveral.Pick(a, "a", "a", 1), new ForwardSeveral.Pick(b, "b", "b", 2), new ForwardSeveral.Pick(c, "c", "c", 3)));
        assertEquals(1, opened.size());
        pass(ForwardSeveral.GAP_MS);
        assertEquals("Nothing more until the forward screen has come and gone", 1, opened.size());
        controller.pause();
        controller.resume();
        idle();
        assertEquals("Then it waits the gap", 1, opened.size());
        pass(ForwardSeveral.GAP_MS);
        assertEquals(2, opened.size());
        assertSame("The held message forwards with its own event", heldEvent, opened.get(1));
        assertEquals("Message 2 of 3", ShadowToast.getTextOfLatestToast());
        controller.pause();
        controller.resume();
        pass(ForwardSeveral.GAP_MS);
        assertEquals(3, opened.size());
        assertSame(c, messageOf(opened.get(2)));
        controller.pause();
        controller.resume();
        pass(ForwardSeveral.GAP_MS);
        assertEquals(3, opened.size());
        assertNull(ForwardSeveral.running);
    }

    @Test public void aForwardScreenThatNeverComesUpStopsTheBatch() {
        Model a = new Model("a", "a", 1);
        Model b = new Model("b", "b", 2);
        ActivityController<Activity> controller = chat(a, b);
        ForwardSeveral.Forward forward = new ForwardSeveral.Forward(controller.get(), null, null, null, new Event(a), "a");
        ForwardSeveral.start(forward, controller.get(), Arrays.asList(new ForwardSeveral.Pick(a, "a", "a", 1), new ForwardSeveral.Pick(b, "b", "b", 2)));
        pass(ForwardSeveral.OPEN_MS);
        assertNull(ForwardSeveral.running);
        assertEquals("Stopped at 1 of 2", ShadowToast.getTextOfLatestToast());
        controller.pause();
        controller.resume();
        pass(ForwardSeveral.GAP_MS);
        assertEquals(Collections.singletonList(forward.event), opened);
    }
}

package app.hushmessenger.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Looper;
import android.widget.Button;
import android.widget.FrameLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.facebook.messaging.deletemessage.ui.UnsendMessageDialogFragment;
import com.facebook.messaging.model.messages.Message;
import com.facebook.messaging.model.threadkey.ThreadKey;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Unsend several messages puts Pick more on the Unsend dialog, lists your messages and unsends the ones you tick (#207). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class UnsendMoreTest {
    /** A chat list the way the search meets it: a RecyclerView whose rows keep their message one object down. */
    public static final class ChatList extends RecyclerView {
        final List<Object> rows = new ArrayList<>();

        ChatList(Context context) {
            super(context);
        }
    }

    public static final class Holder {
        final Message message;

        Holder(Message message) {
            this.message = message;
        }
    }

    public static final class Row {
        final Holder holder;

        Row(Message message) {
            holder = new Holder(message);
        }
    }

    /** A date line between messages, with no message of its own. */
    public static final class Divider {
        final String label = "Today";
    }

    private static final String ME = "100";
    private final ThreadKey chat = new ThreadKey(null, 1L);
    private final ThreadKey otherChat = new ThreadKey(null, 2L);
    private final Map<Object, String> texts = new IdentityHashMap<>();
    private final Map<Object, String> senders = new IdentityHashMap<>();
    private final List<Object> sent = new ArrayList<>();
    private UnsendMore.Reader stockReader;
    private UnsendMore.Unsender stockUnsender;
    private Context context;

    @Before public void reset() {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
        stockReader = UnsendMore.reader;
        stockUnsender = UnsendMore.unsender;
        UnsendMore.running = null;
        UnsendMore.reader = new UnsendMore.Reader() {
            @Override public String idOf(Object message) { return ((Message) message).A1m; }
            @Override public String textOf(Object message) { return texts.get(message); }
            @Override public String senderOf(Object message) { return senders.get(message); }
        };
        UnsendMore.unsender = (dialog, unused, message) -> sent.add(message);
    }

    @After public void restore() {
        UnsendMore.reader = stockReader;
        UnsendMore.unsender = stockUnsender;
        UnsendMore.running = null;
    }

    private static void on() {
        Settings.preferences.edit().putBoolean(UnsendMore.KEY, true).commit();
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static void pass(long ms) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }

    /** A message with [id] and [text] in [key]'s chat, from [sender] when the can-unsend check lets it through, else null. */
    private Message message(String id, String text, ThreadKey key, String sender) {
        Message message = new Message();
        message.A1m = id;
        message.A0e = key;
        texts.put(message, text);
        if (sender != null) senders.put(message, sender);
        return message;
    }

    private Message mine(String id, String text) {
        return message(id, text, chat, ME);
    }

    /** An activity showing one chat list per entry of [lists], each holding that entry's rows. */
    private static Activity showing(List<List<Object>> lists) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout frame = new FrameLayout(activity);
        for (List<Object> rows : lists) {
            ChatList list = new ChatList(activity);
            list.rows.addAll(rows);
            frame.addView(list);
        }
        activity.setContentView(frame);
        idle();
        return activity;
    }

    private static List<String> ids(List<UnsendMore.Pick> picks) {
        List<String> ids = new ArrayList<>();
        for (UnsendMore.Pick pick : picks) ids.add(pick.id);
        return ids;
    }

    private static List<Boolean> pressed(List<UnsendMore.Pick> picks) {
        List<Boolean> pressed = new ArrayList<>();
        for (UnsendMore.Pick pick : picks) pressed.add(pick.pressed);
        return pressed;
    }

    @Test public void thereIsNoButtonWithTheSwitchOffOrOnAnyOtherDialog() {
        UnsendMessageDialogFragment dialog = new UnsendMessageDialogFragment();
        assertNull(UnsendMore.label(dialog));
        assertFalse(UnsendMore.picked(dialog));
        on();
        assertEquals("Pick more", UnsendMore.label(dialog));
        assertNull(UnsendMore.label(new Object()));
        assertNull(UnsendMore.label(null));
        assertFalse(UnsendMore.picked(new Object()));
        assertFalse(UnsendMore.picked(null));
    }

    @Test public void thePickerListsYourMessagesFromThisChatInTheListsOrder() throws Exception {
        Message older = mine("m1", "older");
        Message theirs = message("m2", "theirs", chat, "200");
        Message held = mine("m3", "held");
        Message elsewhere = message("m4", "other chat", otherChat, ME);
        Message locked = message("m5", "too old to unsend", chat, null);
        Message again = mine("m1", "older, twice");
        Message unsaved = mine(null, "still sending");
        Message newer = mine("m6", "newer");
        List<Object> rows = Arrays.asList(new Row(older), new Divider(), new Row(theirs), new Row(held), new Row(elsewhere),
            new Row(locked), new Row(again), null, new Row(unsaved), new Row(newer));
        // Another list on screen that doesn't hold the held message isn't read.
        Activity activity = showing(Arrays.asList(Collections.singletonList(new Row(mine("x1", "inbox"))), rows));
        List<UnsendMore.Pick> picks = UnsendMore.picks(activity.getWindow().getDecorView(), held);
        assertEquals(Arrays.asList("m1", "m3", "m6"), ids(picks));
        assertEquals(Arrays.asList(false, true, false), pressed(picks));
        assertSame(older, picks.get(0).message);
        assertEquals("older", picks.get(0).line);
    }

    @Test public void theHeldMessageIsListedEvenWhenNoListHoldsIt() throws Exception {
        Activity activity = showing(Collections.singletonList(Collections.singletonList(new Row(mine("m1", "older")))));
        Message held = mine("m3", "held");
        List<UnsendMore.Pick> picks = UnsendMore.picks(activity.getWindow().getDecorView(), held);
        assertEquals(Collections.singletonList("m3"), ids(picks));
        assertTrue(picks.get(0).pressed);
        assertEquals("With no id to look for, only the held one is listed", 1,
            UnsendMore.picks(activity.getWindow().getDecorView(), mine(null, "still sending")).size());
    }

    @Test public void eachLineShowsTheMessageOnOneShortLine() {
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 30; i++) longText.append("word ");
        List<UnsendMore.Pick> picks = new ArrayList<>();
        for (String text : Arrays.asList(null, "   ", "  hi \n  there ", longText.toString())) {
            picks.add(new UnsendMore.Pick(new Message(), "id", text, false));
        }
        List<String> lines = UnsendMore.lines(picks, new SettingsText(context));
        assertEquals("Photo, sticker or file", lines.get(0));
        assertEquals("Photo, sticker or file", lines.get(1));
        assertEquals("hi there", lines.get(2));
        assertEquals(UnsendMore.LINE, lines.get(3).length());
        assertTrue(lines.get(3).endsWith("..."));
    }

    @Test public void selectAllTicksEveryLineThenClearsThemAndUnsendStartsWithTheFirst() {
        on();
        Activity activity = showing(Collections.emptyList());
        Message held = mine("m1", "held");
        Message other = mine("m2", "other");
        UnsendMore.show(new UnsendMessageDialogFragment(), activity, Arrays.asList(
            new UnsendMore.Pick(held, "m1", "held", true), new UnsendMore.Pick(other, "m2", "other", false)));
        idle();
        AlertDialog picker = (AlertDialog) ShadowDialog.getLatestDialog();
        assertTrue(picker.isShowing());
        Button all = picker.getButton(DialogInterface.BUTTON_NEUTRAL);
        Button go = picker.getButton(DialogInterface.BUTTON_POSITIVE);
        assertEquals("Select all", all.getText().toString());
        assertTrue("The held message starts ticked", go.isEnabled());
        all.performClick();
        idle();
        assertTrue("Select all leaves the picker open", picker.isShowing());
        assertEquals("Unselect all", all.getText().toString());
        all.performClick();
        idle();
        assertEquals("Select all", all.getText().toString());
        assertFalse("Nothing ticked, nothing to unsend", go.isEnabled());
        all.performClick();
        go.performClick();
        idle();
        assertEquals(Collections.singletonList(held), sent);
        assertEquals(Arrays.asList(held, other), UnsendMore.running.messages);
    }

    @Test public void theBatchUnsendsOneAtATimeEachAfterTheLastOnesAnswer() {
        Message a = mine("a", "a");
        Message b = mine("b", "b");
        Message c = mine("c", "c");
        Object callback = new Object();
        UnsendMore.start(new UnsendMessageDialogFragment(), context, Arrays.asList(a, b, c));
        assertEquals(Collections.singletonList(a), sent);
        pass(UnsendMore.GAP_MS);
        assertEquals("Nothing goes before the answer", 1, sent.size());
        UnsendMore.finished(callback, 1);
        idle();
        assertEquals("Then it waits the gap", 1, sent.size());
        pass(UnsendMore.GAP_MS);
        assertEquals(Arrays.asList(a, b), sent);
        UnsendMore.finished(callback, 1);
        idle();
        pass(UnsendMore.GAP_MS);
        assertEquals(Arrays.asList(a, b, c), sent);
        UnsendMore.finished(callback, 1);
        idle();
        pass(UnsendMore.GAP_MS);
        assertNull(UnsendMore.running);
        assertEquals("Unsent 3 of 3", ShadowToast.getTextOfLatestToast());
    }

    @Test public void aFailedUnsendLeavesTheRestAlone() {
        Message a = mine("a", "a");
        Message b = mine("b", "b");
        UnsendMore.start(new UnsendMessageDialogFragment(), context, Arrays.asList(a, b));
        UnsendMore.finished(new Object(), 0);
        idle();
        pass(UnsendMore.GAP_MS);
        assertEquals(Collections.singletonList(a), sent);
        assertNull(UnsendMore.running);
        assertEquals("Stopped. Unsent 0 of 2", ShadowToast.getTextOfLatestToast());
        // An answer with nothing running is an unsend of Messenger's own.
        UnsendMore.finished(new Object(), 1);
        idle();
        pass(UnsendMore.GAP_MS);
        assertEquals(1, sent.size());
    }

    @Test public void anUnsendThatNeverAnswersStopsTheBatch() {
        Message a = mine("a", "a");
        Message b = mine("b", "b");
        UnsendMore.start(new UnsendMessageDialogFragment(), context, Arrays.asList(a, b));
        pass(UnsendMore.WAIT_MS);
        assertNull(UnsendMore.running);
        assertEquals("Stopped. Unsent 0 of 2", ShadowToast.getTextOfLatestToast());
        UnsendMore.finished(new Object(), 1);
        idle();
        pass(UnsendMore.GAP_MS);
        assertEquals("A late answer sends nothing more", Collections.singletonList(a), sent);
    }

    @Test public void anUnsendThatThrowsStopsTheBatch() {
        UnsendMore.unsender = (dialog, unused, message) -> { throw new IllegalStateException("changed"); };
        UnsendMore.start(new UnsendMessageDialogFragment(), context, Arrays.asList(mine("a", "a"), mine("b", "b")));
        assertNull(UnsendMore.running);
        assertEquals("Stopped. Unsent 0 of 2", ShadowToast.getTextOfLatestToast());
        assertTrue(Settings.hookErrors.containsKey(UnsendMore.KEY));
    }

    @Test public void aSecondBatchWaitsForTheFirst() {
        Message a = mine("a", "a");
        UnsendMore.start(new UnsendMessageDialogFragment(), context, Collections.singletonList(a));
        UnsendMore.start(new UnsendMessageDialogFragment(), context, Collections.singletonList(mine("b", "b")));
        assertEquals(Collections.singletonList(a), sent);
        assertEquals(Collections.singletonList(a), UnsendMore.running.messages);
    }

    @Test public void theDialogsActivityIsFoundThroughItsDialogOrItsOwnField() throws Exception {
        Activity activity = showing(Collections.emptyList());
        UnsendMessageDialogFragment dialog = new UnsendMessageDialogFragment();
        assertNull(UnsendMore.activityOf(dialog));
        dialog.A03 = activity;
        assertSame(activity, UnsendMore.activityOf(dialog));
        Activity other = Robolectric.buildActivity(Activity.class).setup().get();
        dialog.A01 = new Dialog(other);
        assertSame("The dialog's own activity comes first", other, UnsendMore.activityOf(dialog));
    }

    @Test public void pickMoreOpensThePickerInsteadOfMessengersHandler() {
        on();
        Message older = mine("m1", "older");
        Message held = mine("m3", "held");
        Activity activity = showing(Collections.singletonList(Arrays.asList(new Row(older), new Row(held))));
        UnsendMessageDialogFragment dialog = new UnsendMessageDialogFragment();
        dialog.A02 = held;
        dialog.A03 = activity;
        assertTrue(UnsendMore.picked(dialog));
        idle();
        AlertDialog picker = (AlertDialog) ShadowDialog.getLatestDialog();
        assertTrue(picker.isShowing());
        assertEquals(2, picker.getListView().getCount());
        dialog.A02 = null;
        assertFalse("Without the held message Messenger's own handler runs", UnsendMore.picked(dialog));
    }
}

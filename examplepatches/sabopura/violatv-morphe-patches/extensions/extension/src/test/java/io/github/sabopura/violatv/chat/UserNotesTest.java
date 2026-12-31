package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewOverlay;
import android.view.Window;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.invocation.Invocation;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;

/** chat.user_notes: the notes as the list keeps them, the rows' dots, the menu's row and the note's window. */
public class UserNotesTest {
    private static final int LIST = Features.LIST_CHAT_USER_NOTES_NOTES;
    private final Context context = mock(Context.class);
    /** The screen the chat is on. */
    private final Activity screen = mock(Activity.class);
    private final Resources resources = mock(Resources.class);
    private final Dialog dialog = mock(Dialog.class);
    private final Window window = mock(Window.class);
    private final List<String> saved = new ArrayList<>();
    private Locale before;

    @Before
    public void fresh() {
        Switches.reset();
        Switches.set(Features.CHAT_USER_NOTES, true);
        UserNotes.ROWS.clear();
        UserNotes.MARKS.clear();
        UserNotes.watching = false;
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        when(resources.getConfiguration()).thenReturn(configuration);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(context.getResources()).thenReturn(resources);
        when(screen.getResources()).thenReturn(resources);
        UserNotes.open = new java.lang.ref.WeakReference<>(null);
        when(dialog.getWindow()).thenReturn(window);
        UserNotes.dialogs = made -> dialog;
        UserNotes.saver = (made, text) -> {
            saved.add(text);
            List<String> lines = new ArrayList<>();
            for (String line : text.split("\n")) if (!line.trim().isEmpty()) lines.add(line.trim());
            Switches.list(LIST, lines.toArray(new String[0]));
        };
        before = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @After
    public void back() {
        Switches.reset();
        UserNotes.ROWS.clear();
        UserNotes.MARKS.clear();
        UserNotes.watching = false;
        UserNotes.dialogs = Dialog::new;
        UserNotes.open = new java.lang.ref.WeakReference<>(null);
        UserNotes.saver = (made, text) -> io.github.sabopura.violatv.core.Settings.keep(made, LIST, text);
        MessageMenu.patched = null;
        Locale.setDefault(before);
    }

    private static MessageMenu.Seen seen(String login, String name) {
        return new MessageMenu.Seen("1", login, name, "hi", "hi", "42", 0);
    }

    private static MessageMenu.Seen from(Object id, String login, String name) {
        Object message = new Object();
        Object sender = new Object();
        try (MockedStatic<MessageMenu> bridges = mockStatic(MessageMenu.class, CALLS_REAL_METHODS)) {
            bridges.when(() -> MessageMenu.idOf(message)).thenReturn("same-message-id");
            bridges.when(() -> MessageMenu.tagsOf(message)).thenReturn(Collections.singletonMap("user-id", id));
            bridges.when(() -> MessageMenu.senderOf(message)).thenReturn(sender);
            bridges.when(() -> MessageMenu.usernameOf(sender)).thenReturn(login);
            bridges.when(() -> MessageMenu.displayNameOf(sender)).thenReturn(name);
            return MessageMenu.seen(message);
        }
    }

    private void write(MessageMenu.Seen sender, String text) {
        try (MockedConstruction<TextView> buttons = mockConstruction(TextView.class)) {
            UserNotes.rows(sender, screen).get(0).tap.run();
            UserNotes.open.get().done(text);
        }
    }

    @Test
    public void notesAndDotsFollowTheSenderWhenTheirLoginChanges() {
        MessageMenu.Seen old = from("11", "alice", "A");
        MessageMenu.Seen renamed = from("11", "bob", "B");
        View row = row(mock(ViewOverlay.class));
        UserNotes.bound(row, renamed);
        write(old, "met at the cup");
        assertEquals("Note: met at the cup", UserNotes.rows(renamed, screen).get(0).text);
        assertTrue(UserNotes.MARKS.containsKey(row));
        assertEquals("#11 alice: met at the cup\n", saved.get(0));
        write(renamed, "same person");
        assertEquals("#11 bob: same person\n", saved.get(1));
        assertEquals("Note: same person", UserNotes.rows(old, screen).get(0).text);
        write(old, "");
        assertFalse(UserNotes.MARKS.containsKey(row));
        assertEquals("", saved.get(2));
    }

    @Test
    public void recycledLoginsAndMatchingDisplayNamesCannotReadOrEditAnotherUsersNote() {
        MessageMenu.Seen original = from("11", "alice", "Alice");
        MessageMenu.Seen recycled = from("22", "alice", "Alice");
        MessageMenu.Seen sameDisplay = from("33", "bob", "Alice");
        write(original, "private");
        View row = row(mock(ViewOverlay.class));
        UserNotes.bound(row, original);
        assertTrue(UserNotes.MARKS.containsKey(row));
        for (MessageMenu.Seen other : new MessageMenu.Seen[]{recycled, sameDisplay}) {
            UserNotes.bound(row, other);
            assertFalse(UserNotes.MARKS.containsKey(row));
            assertEquals("Add a note", UserNotes.rows(other, screen).get(0).text);
            write(other, "different person");
            assertEquals("Note: private", UserNotes.rows(original, screen).get(0).text);
            write(other, "");
            assertEquals("Note: private", UserNotes.rows(original, screen).get(0).text);
            assertEquals("Add a note", UserNotes.rows(other, screen).get(0).text);
        }
    }

    @Test
    public void idNotesNeverTakeOverLegacyNameOnlyLines() {
        Switches.list(LIST, "alice: archived", "あおい：older");
        MessageMenu.Seen alice = from("11", "alice", "あおい");
        assertEquals("Add a note", UserNotes.rows(alice, screen).get(0).text);
        write(alice, "verified");
        assertEquals("alice: archived\nあおい：older\n#11 alice: verified\n", saved.get(0));
        assertEquals("Note: archived", UserNotes.rows(seen("alice", "あおい"), screen).get(0).text);
        write(alice, "");
        assertEquals("alice: archived\nあおい：older\n", saved.get(1));
    }

    @Test
    public void malformedAndMissingIdsCannotMatchOrReplaceIdNotes() {
        Switches.list(LIST, "#11 alice：private", "#11 previous: duplicate", "#0 bogus: invalid");
        for (Object id : new Object[]{null, "", " 11", "+11", "１１", "011", "0", "11 alice", "11\n#22", "1".repeat(1000)}) {
            MessageMenu.Seen unknown = from(id, "alice", "#11");
            assertEquals("Add a note", UserNotes.rows(unknown, screen).get(0).text);
        }
        write(from(null, "alice", "#11"), "legacy");
        MessageMenu.Seen alice = from("11", "newname", "New Name");
        assertEquals("Note: private", UserNotes.rows(alice, screen).get(0).text);
        write(alice, "edited");
        assertEquals("#0 bogus: invalid\nalice: legacy\n#11 newname: edited\n", saved.get(1));
    }

    @Test
    public void settingsAndBackupsRejectIncompleteIdsAndInjectedLogins() {
        for (String invalid : new String[]{"#: empty", "#11: no login", "#x bob: text", "#-1 alice: text",
                "#11 two words: text", "#11 " + "a".repeat(51) + ": overlong", "#" + "1".repeat(21) + " a: text"}) {
            assertNull(invalid, UserNotes.split(invalid));
        }
        for (String invalid : new String[]{"#11", "#11 alice", "bob\n#11 alice", "bob:wrong", "bob：x", "x".repeat(51)}) {
            assertTrue(UserNotes.rows(seen(invalid, "Bob"), screen).isEmpty());
        }
        Switches.list(LIST, "#11 alice_2: first", "#22 alice_2: second");
        MessageMenu.Seen alice = from("11", "Renamed_1", "Renamed");
        assertEquals("Note: first", UserNotes.rows(alice, screen).get(0).text);
        write(alice, "updated");
        assertEquals("#22 alice_2: second\n#11 Renamed_1: updated\n", saved.get(0));
    }

    private View row(ViewOverlay overlay) {
        View row = mock(View.class);
        when(row.getOverlay()).thenReturn(overlay);
        when(row.getContext()).thenReturn(context);
        when(row.getResources()).thenReturn(resources);
        when(row.getWidth()).thenReturn(400);
        when(row.getHeight()).thenReturn(60);
        when(row.getPaddingTop()).thenReturn(8);
        return row;
    }

    @Test
    public void theListKeepsANoteByNameColonNoteTheFirstOfANameWinning() {
        Switches.list(LIST, "Sora: met at the cup", "sora: a second line", "no colon here", ": no name", "aoi:", "あおい：絵師さん: 大会", "あおい: second");
        assertEquals("met at the cup", UserNotes.noteOf(seen("sora", "Sora")));
        assertEquals("met at the cup", UserNotes.noteOf(seen("SORA", null)));
        // A line may name the display name, after a full-width colon too; the login is looked up first.
        assertEquals("絵師さん: 大会", UserNotes.noteOf(seen("aoi_1", "あおい")));
        assertEquals("b", UserNotes.split("a:b：c")[1].substring(0, 1));
        assertEquals("c", UserNotes.split("a：c:b")[1].substring(0, 1));
        assertNull(UserNotes.noteOf(seen("aoi", "")));
        assertNull(UserNotes.noteOf(seen(null, null)));
        // Read once per list: the same array gives the same notes.
        assertSame(UserNotes.notes(), UserNotes.notes());
        // Names are matched trimmed; no name matches nothing.
        assertEquals("met at the cup", UserNotes.noteOf(seen(" Sora ", null)));
        assertNull(UserNotes.noteOf(seen("", " ")));
        assertNull(UserNotes.split(null));
    }

    @Test
    public void theListIsReadWithLimitsWhereverItCameFrom() {
        StringBuilder long300 = new StringBuilder();
        for (int i = 0; i < 300; i++) long300.append('n');
        StringBuilder name60 = new StringBuilder();
        for (int i = 0; i < 60; i++) name60.append('x');
        String[] lines = new String[UserNotes.MOST + 3];
        lines[0] = "long: " + long300;
        lines[1] = name60 + ": a name no one has";
        for (int i = 2; i < lines.length; i++) lines[i] = "p" + i + ": note " + i;
        Switches.list(LIST, lines);
        // A note typed in the settings or come from a backup is cut as the window cuts it; a name too long is no name.
        assertEquals(UserNotes.LONGEST, UserNotes.noteOf(seen("long", null)).length());
        assertNull(UserNotes.noteOf(seen(name60.toString(), null)));
        // No more than MOST notes are read: the first ones.
        assertEquals(UserNotes.MOST, UserNotes.notes().size());
        assertEquals("note 2", UserNotes.noteOf(seen("p2", null)));
        assertNull(UserNotes.noteOf(seen("p" + (lines.length - 1), null)));
        // Saving one more drops the oldest, so the new one is read.
        String[] full = new String[UserNotes.MOST];
        for (int i = 0; i < full.length; i++) full[i] = "q" + i + ": n";
        String saved = UserNotes.with(full, seen("new", "New"), "fresh");
        assertFalse(saved.startsWith("q0:"));
        assertTrue(saved.startsWith("q1: n\n"));
        assertTrue(saved.endsWith("new: fresh\n"));
        // Changing a note there is drops nothing.
        assertTrue(UserNotes.with(full, seen("q5", null), "changed").startsWith("q0: n\n"));
        // The menu's row shows the note's start only.
        StringBuilder long50 = new StringBuilder();
        for (int i = 0; i < 50; i++) long50.append(i % 2 == 0 ? "あ" : "\uD83D\uDE00");
        String shown = UserNotes.shortened(long50.toString());
        assertEquals(UserNotes.SHOWN + 1, shown.codePointCount(0, shown.length()));
        assertTrue(shown.endsWith("…"));
        assertEquals("short", UserNotes.shortened("short"));
    }

    @Test
    public void aNoteSavedReplacesThePersonsLinesAndAnEmptyOneRemovesThem() {
        String[] lines = {"sora: old", "Sora Display: older", "aoi: keep", "plain line"};
        assertEquals("aoi: keep\nplain line\nsora: new\n", UserNotes.with(lines, seen("sora", "Sora Display"), "  new  "));
        // Without a display name, a line naming it stays.
        assertEquals("Sora Display: older\naoi: keep\nplain line\n", UserNotes.with(lines, seen("sora", null), ""));
        assertEquals("x: a b\n", UserNotes.with(new String[0], seen("x", "X"), "a\r\nb"));
        StringBuilder long201 = new StringBuilder();
        for (int i = 0; i < UserNotes.LONGEST + 1; i++) long201.append('n');
        assertEquals(UserNotes.LONGEST, UserNotes.clean(long201.toString()).length());
        assertEquals("", UserNotes.clean(null));
        // Never between the halves of an emoji at the cut (Q6-V10: a plain substring here passed every test).
        StringBuilder emoji = new StringBuilder();
        for (int i = 0; i < UserNotes.LONGEST - 1; i++) emoji.append('n');
        assertEquals(UserNotes.LONGEST - 1, UserNotes.clean(emoji.append("😀😀").toString()).length());
        // A note of full-width or no-break spaces alone is no note (QA 1.1.0, Q6-V12).
        assertEquals("", UserNotes.clean("　  "));
        assertEquals("x: a b\n", UserNotes.with(new String[0], seen("x", "X"), " a　 b "));
        assertEquals("", UserNotes.with(new String[] {"x: old"}, seen("x", "X"), " 　"));
    }

    @Test
    public void aRowFromSomeoneWithANoteGetsADotThatGoesWithTheNoteOrTheSwitch() {
        ViewOverlay overlay = mock(ViewOverlay.class);
        View row = row(overlay);
        UserNotes.bound(row, seen("sora", "Sora"));
        verify(overlay, never()).add(any(android.graphics.drawable.Drawable.class));
        UserNotes.save(context, seen("sora", "Sora"), "met at the cup");
        assertEquals("sora: met at the cup\n", saved.get(0));
        UserNotes.Mark mark = UserNotes.MARKS.get(row);
        verify(overlay).add(mark);
        // Bound again (Twitch reuses rows), the dot stays once and follows the row's size.
        UserNotes.bound(row, seen("sora", "Sora"));
        verify(overlay, times(1)).add(any(android.graphics.drawable.Drawable.class));
        Canvas canvas = mock(Canvas.class);
        mark.draw(canvas);
        verify(canvas).drawCircle(eq(400f - 12f), eq(8f + 18f), eq(6f), any());
        mark.setAlpha(0);
        mark.setColorFilter(null);
        assertEquals(android.graphics.PixelFormat.TRANSLUCENT, mark.getOpacity());
        // Off (seen when a screen comes back from the settings), the dot goes; on again, it comes back.
        Switches.set(Features.CHAT_USER_NOTES, false);
        new UserNotes.Screens().onActivityResumed(mock(Activity.class));
        verify(overlay).remove(mark);
        assertTrue(UserNotes.MARKS.isEmpty());
        Switches.set(Features.CHAT_USER_NOTES, true);
        UserNotes.refresh();
        assertEquals(1, UserNotes.MARKS.size());
        // The row reused for someone else, or for a row of no one, loses the dot.
        UserNotes.bound(row, seen("aoi", "Aoi"));
        assertTrue(UserNotes.MARKS.isEmpty());
        UserNotes.bound(row, seen("sora", "Sora"));
        UserNotes.bound(row, null);
        assertTrue(UserNotes.MARKS.isEmpty());
        assertFalse(UserNotes.ROWS.containsKey(row));
        UserNotes.bound(row, seen("", ""));
        assertFalse(UserNotes.ROWS.containsKey(row));
        assertFalse(Guard.failed(Features.CHAT_USER_NOTES));
        // A row that can't be marked stops the feature alone.
        UserNotes.bound(null, seen("sora", "Sora"));
        assertTrue(Guard.failed(Features.CHAT_USER_NOTES));
    }

    @Test
    public void theMenuOffersToAddANoteOrShowsTheNoteToChange() {
        Switches.set(Features.CHAT_USER_NOTES, false);
        assertTrue(UserNotes.rows(seen("sora", "Sora"), context).isEmpty());
        Switches.set(Features.CHAT_USER_NOTES, true);
        assertTrue(UserNotes.rows(seen("", ""), context).isEmpty());
        // Without a screen to open over, or over one going, the tap opens nothing.
        UserNotes.rows(seen("sora", "Sora"), context).get(0).tap.run();
        Activity going = mock(Activity.class);
        when(going.isFinishing()).thenReturn(true);
        UserNotes.rows(seen("sora", "Sora"), going).get(0).tap.run();
        Activity gone = mock(Activity.class);
        when(gone.isDestroyed()).thenReturn(true);
        UserNotes.rows(seen("sora", "Sora"), gone).get(0).tap.run();
        verify(dialog, never()).show();
        // An open window is held weakly by UserNotes.open; on a phone its buttons, in the window Android shows,
        // hold it while it is open. Here the buttons are mocks that keep what they are given, as Android's do, so
        // a collection mid-test (as one in a full run once did) leaves the open window there.
        try (MockedConstruction<TextView> buttons = mockConstruction(TextView.class)) {
            // The screen, seen through the context of a themed view.
            ContextWrapper themed = mock(ContextWrapper.class);
            when(themed.getBaseContext()).thenReturn(screen);
            when(themed.getResources()).thenReturn(resources);
            List<MessageMenu.Row> rows = UserNotes.rows(seen("sora", "Sora"), themed);
            assertEquals("Add a note", rows.get(0).text);
            assertEquals(Features.CHAT_USER_NOTES, rows.get(0).feature);
            rows.get(0).tap.run();
            verify(dialog).show();
            verify(window).setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            UserNotes.Editor first = UserNotes.open.get();
            assertSame(themed, first.context);
            System.gc();
            // A second window closes the first; the screen going closes the one open, and another screen's going doesn't.
            UserNotes.edit(screen, seen("aoi", null), null);
            verify(dialog, times(1)).dismiss();
            System.gc();
            UserNotes.Screens screens = new UserNotes.Screens();
            screens.onActivityDestroyed(going);
            verify(dialog, times(1)).dismiss();
            screens.onActivityDestroyed(screen);
            verify(dialog, times(2)).dismiss();
            assertNull(UserNotes.open.get());
            assertFalse(Guard.failed(Features.CHAT_USER_NOTES));
            Switches.list(LIST, "sora: met at the cup");
            Locale.setDefault(Locale.JAPAN);
            assertEquals("メモ：met at the cup", UserNotes.rows(seen("sora", "Sora"), context).get(0).text);
            assertEquals("メモを付ける", UserNotes.rows(seen("aoi", "Aoi"), context).get(0).text);
            Locale.setDefault(Locale.US);
            assertEquals("Note: met at the cup", UserNotes.rows(seen("sora", "Sora"), context).get(0).text);
            // A long note shows its start, so the menu keeps to one line.
            String story = "met at the summer cup final, we talked about the second map for a long while";
            Switches.list(LIST, "sora: " + story);
            assertEquals("Note: " + story.substring(0, UserNotes.SHOWN).trim() + "…", UserNotes.rows(seen("sora", "Sora"), context).get(0).text);
            assertNull(UserNotes.screenOf(null));
            // A window that can't be closed stops the feature alone.
            UserNotes.edit(screen, seen("aoi", null), null);
            doThrow(new IllegalStateException("broken")).when(dialog).dismiss();
            screens.onActivityDestroyed(screen);
            assertTrue(Guard.failed(Features.CHAT_USER_NOTES));
        }
    }

    @Test
    public void theWindowSavesRemovesOrLeavesTheNote() {
        Switches.list(LIST, "sora: met at the cup", "aoi: keep");
        UserNotes.Editor editor = new UserNotes.Editor(context, seen("sora", "Sora"), "met at the cup");
        // The field is a stub on the JVM: what it holds is read as text.
        editor.done("from the cup final");
        assertEquals("aoi: keep\nsora: from the cup final\n", saved.get(0));
        verify(dialog).dismiss();
        editor.done("");
        assertEquals("aoi: keep\n", saved.get(1));
        // In a light chat, in Japanese, for a note not written yet.
        Configuration light = new Configuration();
        light.uiMode = Configuration.UI_MODE_NIGHT_NO;
        when(resources.getConfiguration()).thenReturn(light);
        Locale.setDefault(Locale.JAPAN);
        when(dialog.getWindow()).thenReturn(null);
        new UserNotes.Editor(context, seen("aoi", "あおい"), null);
        List<String> clicked = new ArrayList<>();
        UserNotes.Editor.click(() -> clicked.add("tapped"));
        assertEquals(1, clicked.size());
        assertFalse(Guard.failed(Features.CHAT_USER_NOTES));
        UserNotes.Editor.click(() -> {
            throw new IllegalStateException("broken");
        });
        assertTrue(Guard.failed(Features.CHAT_USER_NOTES));
    }

    @Test
    public void aWindowOnSomeoneWithoutADisplayNameIsTitledWithTheirLogin() {
        Locale.setDefault(Locale.US);
        try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            new UserNotes.Editor(context, seen("aoi", null), null);
            new UserNotes.Editor(context, seen("sora", "  "), null);
            new UserNotes.Editor(context, seen("kumo", " Kumo "), null);
            List<String> shown = new ArrayList<>();
            for (TextView text : texts.constructed()) {
                for (Invocation call : mockingDetails(text).getInvocations()) {
                    if ("setText".equals(call.getMethod().getName())) shown.add(String.valueOf((Object) call.getArgument(0)));
                }
            }
            assertTrue(shown.toString(), shown.contains("Note on aoi"));
            assertTrue(shown.toString(), shown.contains("Note on sora"));
            assertTrue(shown.toString(), shown.contains("Note on Kumo"));
        }
    }

    @Test
    public void theScreensAreWatchedOnceInTheApp() {
        Application app = mock(Application.class);
        UserNotes.watch(context);
        assertFalse(UserNotes.watching);
        UserNotes.watch(app);
        UserNotes.watch(app);
        verify(app, times(1)).registerActivityLifecycleCallbacks(any(UserNotes.Screens.class));
        UserNotes.Screens screens = new UserNotes.Screens();
        Activity activity = mock(Activity.class);
        screens.onActivityCreated(activity, null);
        screens.onActivityStarted(activity);
        screens.onActivityPaused(activity);
        screens.onActivityStopped(activity);
        screens.onActivitySaveInstanceState(activity, null);
        screens.onActivityDestroyed(activity);
        // A row that breaks while the rows are marked again stops the feature, not the screen.
        View broken = mock(View.class);
        when(broken.getOverlay()).thenThrow(new IllegalStateException("broken"));
        UserNotes.ROWS.put(broken, seen("sora", "Sora"));
        Switches.list(LIST, "sora: x");
        screens.onActivityResumed(activity);
        assertTrue(Guard.failed(Features.CHAT_USER_NOTES));
        assertEquals(0, UserNotes.noteIcon());
    }

    @Test
    public void theMessageMenuTellsTheNotesWhoEachRowIsFromAndAddsTheirRow() {
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[],\"chat.user_notes\":[]},\"skipped\":{}}");
        assertTrue(MessageMenu.applied(Features.CHAT_USER_NOTES));
        List<MessageMenu.Row> rows = MessageMenu.rowsOf(Features.CHAT_USER_NOTES, UserNotes::rows, seen("sora", "Sora"), context);
        assertEquals(1, rows.size());
    }
}

/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;
import android.view.View;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class EditBarTest {
    private static final EditBar.Cells REAL_CELLS = EditBar.cells;
    private static final long SELF = 99;
    private static final long CHAT = -42;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Cells cells = new Cells();
    private ActivityController<Activity> screen;

    @Before public void aChatScreen() {
        restore();
        EditBar.cells = cells;
        Settings.KEEP_EDIT_HISTORY.save(true);
        screen = Robolectric.buildActivity(Activity.class).setup();
    }

    @After public void restore() {
        if (screen != null) screen.close();
        screen = null;
        KeepEdits.clear();
        KeepEdits.forgetAllForTests();
        Settings.KEEP_EDIT_HISTORY.resetToDefault();
        EditBar.cells = REAL_CELLS;
        EditBar.forgetForTests();
        ShadowDialog.reset();
        HookStatus.clear();
    }

    /** A bubble on screen showing the messages [ids]. */
    private View bubble(int... ids) {
        View bubble = new View(screen.get());
        screen.get().addContentView(bubble, new android.view.ViewGroup.LayoutParams(10, 10));
        List<long[]> messages = new ArrayList<>();
        for (int id : ids) messages.add(new long[] {SELF, CHAT, id});
        cells.messages.put(bubble, messages);
        return bubble;
    }

    /** What Telegram asks as it lays a bubble with [comments] comments out, and the text its bar shows. */
    private static String text(View bubble, int comments) {
        return EditBar.count(bubble, comments) == 0 ? EditBar.label("Leave a comment") : comments + " Comments";
    }

    @Test public void aMessageWithEarlierVersionsGetsTheBarAndItsText() {
        View bubble = bubble(7);
        assertEquals("nothing kept yet", 0, EditBar.offered(bubble, 0, 0));
        assertEquals("Leave a comment", text(bubble, 0));
        KeepEdits.remember(SELF, CHAT, 7, "one", 10);
        assertEquals(1, EditBar.offered(bubble, 0, 0));
        assertEquals("View 1 edit", text(bubble, 0));
        KeepEdits.remember(SELF, CHAT, 7, "two", 11);
        assertEquals(1, EditBar.offered(bubble, 0, 0));
        assertEquals("View 2 edits", text(bubble, 0));
        // A group message with replies has a count of its own that the bar doesn't show.
        assertEquals("View 2 edits", text(bubble, 5));

        // The bubble is reused for another message.
        View other = bubble(8);
        cells.messages.put(bubble, cells.messages.get(other));
        assertEquals(0, EditBar.offered(bubble, 0, 0));
        assertEquals("Leave a comment", text(bubble, 0));
        assertEquals("a label nobody asked to change is Telegram's", "View in chat", EditBar.label("View in chat"));
    }

    @Test public void anAlbumCountsEveryPhotosEdits() {
        KeepEdits.remember(SELF, CHAT, 7, "one", 10);
        KeepEdits.remember(SELF, CHAT, 8, "two", 11);
        View bubble = bubble(7, 8, 9);
        assertEquals(1, EditBar.offered(bubble, 0, 0));
        assertEquals("View 2 edits", text(bubble, 0));
    }

    @Test public void telegramsOwnBarAndOtherScreensKeepTheirs() {
        KeepEdits.remember(SELF, CHAT, 7, "one", 10);
        View bubble = bubble(7);
        assertEquals("a post with comments", 0, EditBar.offered(bubble, 1, 1));
        assertEquals("3 Comments", text(bubble, 3));
        assertEquals("Leave a comment", text(bubble, 0));
        assertEquals("a post without them in a channel that has comments", 1, EditBar.offered(bubble, 1, 0));
        cells.opens = false;
        assertEquals("the pinned list opens nothing", 0, EditBar.offered(bubble, 0, 0));
        cells.opens = true;
        cells.messages.put(bubble, Collections.singletonList(new long[] {SELF, 1271266957L, 7}));
        KeepEdits.remember(SELF, 1271266957L, 7, "one", 10);
        assertEquals("the Replies chat has a bar on every bubble", 0, EditBar.offered(bubble, 0, 0));
    }

    @Test public void offReadsAsStock() {
        KeepEdits.remember(SELF, CHAT, 7, "one", 10);
        View bubble = bubble(7);
        assertEquals(1, EditBar.offered(bubble, 0, 0));
        Settings.KEEP_EDIT_HISTORY.save(false);
        assertEquals(0, EditBar.offered(bubble, 0, 0));
        assertEquals("Leave a comment", text(bubble, 0));
        assertEquals(0, EditBar.pressed(bubble));
        assertNull(ShadowDialog.getLatestDialog());
    }

    @Test public void aTapOpensTheHistoryAndStockBarsKeepTheirTap() {
        KeepEdits.remember(SELF, CHAT, 7, "one", 10);
        View bubble = bubble(7);
        assertEquals("a bar of Telegram's", 0, EditBar.pressed(bubble));
        assertEquals(1, EditBar.offered(bubble, 0, 0));
        assertEquals(1, EditBar.pressed(bubble));
        shadowOf(Looper.getMainLooper()).idle();
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        dialog.dismiss();
    }

    /** A bubble that can't be read shows as it would without the patch, and the report says so. */
    @Test public void aBubbleThatCantBeReadIsLeftAlone() {
        View bubble = bubble(7);
        cells.messages.remove(bubble);
        assertEquals(0, EditBar.offered(bubble, 0, 0));
        assertTrue(HookStatus.missing(app.hushtelegram.extension.telegram.settings.FamilyNames.KEEP_DELETED_MESSAGES).toString()
                .contains("edit history bar"));
    }

    @Test public void anEditOfABubbleOnScreenLaysItOutAgain() {
        View on = bubble(7);
        View off = new View(Utils.getContext());
        cells.messages.put(off, Collections.singletonList(new long[] {SELF, CHAT, 8}));
        EditBar.offered(on, 0, 0);
        EditBar.offered(off, 0, 0);
        List<Object> redrawn = new ArrayList<>();
        KeepEdits.Source source = new Redraws(redrawn);
        EditBar.kept(source, SELF, CHAT, 7);
        EditBar.kept(source, SELF, CHAT, 8);
        EditBar.kept(source, SELF, CHAT, 9);
        EditBar.kept(source, SELF + 1, CHAT, 7);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Arrays.asList("objects of 1"), redrawn);
    }

    private static final class Cells implements EditBar.Cells {
        final Map<Object, List<long[]>> messages = new HashMap<>();
        boolean opens = true;

        @Override public List<long[]> messages(Object cell) {
            List<long[]> shown = messages.get(cell);
            if (shown == null) throw new IllegalStateException("no message");
            return shown;
        }

        @Override public List<Object> objects(Object cell) {
            return Collections.singletonList("objects of " + messages(cell).size());
        }

        @Override public boolean opens(Object cell) { return opens; }
    }

    private static final class Redraws implements KeepEdits.Source {
        private final List<Object> redrawn;

        Redraws(List<Object> redrawn) { this.redrawn = redrawn; }

        @Override public long self() { return SELF; }

        @Override public void post(Runnable work) { throw new AssertionError(); }

        @Override public KeepEdits.Stored stored(long dialogId, int id) { throw new AssertionError(); }

        @Override public KeepEdits.Kind kind(long dialogId) { throw new AssertionError(); }

        @Override public EditMedia.OnPhone media(KeepEdits.Stored stored) { throw new AssertionError(); }

        @Override public void fetch(KeepEdits.Stored stored) { throw new AssertionError(); }

        @Override public void redraw(long dialogId, ArrayList<Object> messages) {
            assertEquals(CHAT, dialogId);
            redrawn.addAll(messages);
        }
    }
}

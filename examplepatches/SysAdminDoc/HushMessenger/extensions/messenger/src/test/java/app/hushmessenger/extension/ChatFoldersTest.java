package app.hushmessenger.extension;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import java.io.File;
import java.io.IOException;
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
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Chat folders (#425): chats filed into folders of your own, the chat list showing one of them, and its name on top. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class ChatFoldersTest {
    private Context context;
    private final Object mute = new Object();

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().putBoolean(ChatFolders.KEY, true).commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ShadowToast.reset();
        File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        account("100");
        restart();
    }

    @After public void restore() {
        ChatFolders.resetForTests();
        ChatHiding.resetForTests();
    }

    private void account(String id) throws IOException {
        assertTrue(new File(context.getDatabasePath(ChatHiding.KEY).getParentFile(), "msys_database_" + id).createNewFile());
    }

    private void signOut(String id) {
        assertTrue(new File(context.getDatabasePath(ChatHiding.KEY).getParentFile(), "msys_database_" + id).delete());
    }

    /** Messenger's next process: nothing kept in memory, the folders still in its preferences. */
    private static void restart() throws Exception {
        ChatFolders.resetForTests();
        ChatHiding.resetForTests();
        PreviewTaps.resetForTests();
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE, ChatHidingTest.class.getClassLoader());
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private String text(String key, Object... arguments) {
        return new SettingsText(context).get(key, arguments);
    }

    private static ChatHidingTest.Summary chat(String key, String name) {
        ChatHidingTest.Summary chat = new ChatHidingTest.Summary(key);
        chat.name = name;
        return chat;
    }

    private static List<String> names(Object rows) {
        List<String> names = new ArrayList<>();
        for (Object row : (List<?>) rows) names.add(row.toString());
        return names;
    }

    private String made(String name) {
        String id = ChatFolders.create(name);
        assertTrue(id, ChatFolders.isId(id));
        return id;
    }

    /**
     * #454: a page with none of the folder's chats leaves Messenger's items read counting no chats, so it shows the
     * first-load footer and never asks for the next page. The filter asks once per page until a folder chat shows.
     */
    @Test public void aPageWithNoneOfTheFoldersChatsAsksMessengerForTheNextOne() throws Exception {
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE + "|Lapp/hushmessenger/extension/ChatHidingTest$Supplier;->more()V",
            ChatHidingTest.class.getClassLoader());
        String old = made("Old friends");
        assertTrue(ChatFolders.file("old", "Old", old, true));
        assertTrue(ChatFolders.show(old));
        idle();
        ChatHidingTest.Supplier supplier = new ChatHidingTest.Supplier();
        ChatHidingTest.Summary mom = chat("mom", "Mom"), ana = chat("ana", "Ana");

        assertEquals(Collections.emptyList(), names(ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(mom, ana))));
        idle();
        assertEquals("Messenger is asked for the next page", 1, supplier.more);
        ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(mom, ana));
        idle();
        assertEquals("A redraw of the same page doesn't ask again", 1, supplier.more);

        assertEquals(Arrays.asList("old"), names(ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(mom, ana, chat("old", "Old")))));
        idle();
        assertEquals("Once the folder's chat shows, nothing more is asked", 1, supplier.more);
    }

    @Test public void showingAFolderLeavesEveryOtherChatOffTheListUntilAllChatsIsPicked() {
        ChatHidingTest.Supplier supplier = new ChatHidingTest.Supplier();
        ChatHidingTest.Summary mom = chat("mom", "Mom"), ana = chat("ana", "Ana"), boss = chat("boss", "Boss");
        Object header = new Object();
        ChatHidingTest.Rows stock = ChatHidingTest.Rows.of(header, mom, ana, boss);
        assertSame("No folders, nothing changes", stock, ChatHiding.inboxRows(supplier, stock));

        String family = made("Family");
        String work = made("Work");
        assertTrue(ChatFolders.file("mom", "Mom", family, true));
        assertTrue(ChatFolders.file("ana", "Ana", family, true));
        assertTrue(ChatFolders.file("boss", "Boss", work, true));
        assertSame("A folder no one shows changes nothing", stock, ChatHiding.inboxRows(supplier, stock));

        assertTrue(ChatFolders.show(family));
        idle();
        assertTrue("The list reads itself again", supplier.subscribed >= 1);
        Object shown = ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(header, mom, ana, boss));
        assertTrue(shown instanceof ChatHidingTest.Rows);
        assertEquals("Rows that aren't chats stay", Arrays.asList(header.toString(), "mom", "ana"), names(shown));
        // A new message gives Messenger a fresh row for the same chat.
        assertEquals(Arrays.asList("ana"), names(ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(chat("boss", "Boss"), chat("ana", "Ana")))));
        assertTrue(Settings.lastActive(ChatFolders.KEY) > 0);

        assertTrue(ChatFolders.show(work));
        assertEquals(Arrays.asList("boss"), names(ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(mom, ana, boss))));
        assertFalse("Showing what shows already changes nothing", ChatFolders.show(work));

        Settings.preferences.edit().putBoolean(ChatFolders.KEY, false).commit();
        ChatHidingTest.Rows off = ChatHidingTest.Rows.of(mom, ana, boss);
        assertSame("Off, every chat shows and the folders stay", off, ChatHiding.inboxRows(supplier, off));
        Settings.preferences.edit().putBoolean(ChatFolders.KEY, true).putBoolean("paused", true).commit();
        assertSame("Paused, every chat shows", off, ChatHiding.inboxRows(supplier, off));
        Settings.preferences.edit().putBoolean("paused", false).commit();

        assertTrue(ChatFolders.show(null));
        ChatHidingTest.Rows all = ChatHidingTest.Rows.of(mom, ana, boss);
        assertSame("All chats", all, ChatHiding.inboxRows(supplier, all));
    }

    @Test public void aHiddenChatStaysHiddenInsideItsFolder() {
        Settings.preferences.edit().putBoolean(ChatHiding.KEY, true).putString(ChatHiding.SAVED + "100", "ana\tAna").commit();
        String family = made("Family");
        ChatFolders.file("mom", "Mom", family, true);
        ChatFolders.file("ana", "Ana", family, true);
        ChatFolders.show(family);
        ChatHidingTest.Supplier supplier = new ChatHidingTest.Supplier();
        assertEquals(Collections.singletonList("mom"),
            names(ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(chat("mom", "Mom"), chat("ana", "Ana"), chat("x", "X")))));
    }

    @Test public void foldersAreKeptPerAccountAndSurviveARestart() throws Exception {
        String family = made("Family");
        ChatFolders.file("mom", "Mom", family, true);
        ChatFolders.show(family);
        restart();
        assertEquals("Family", ChatFolders.folders().get(0).name);
        assertEquals(family, ChatFolders.shown());
        assertEquals(Collections.singleton(family), ChatFolders.foldersOf("mom"));
        assertEquals("Family", ChatFolders.headerName());

        signOut("100");
        account("200");
        restart();
        assertTrue("Another account has folders of its own", ChatFolders.folders().isEmpty());
        assertNull(ChatFolders.shown());
        assertNull(ChatFolders.shownChats());
    }

    @Test public void namesAreCleanedAndAFolderCantBeBlankTakenOrOneTooMany() {
        assertEquals("chat_folders_name_blank", ChatFolders.create("  \t "));
        String family = made("  Family \n time  ");
        assertEquals("Family time", ChatFolders.folders().get(0).name);
        assertEquals("chat_folders_name_taken", ChatFolders.create("family TIME"));
        assertEquals(ChatFolders.MAX_NAME, ChatFolders.clean("x".repeat(40)).length());
        String work = made("Work");
        assertEquals("chat_folders_name_taken", ChatFolders.rename(work, "Family time"));
        assertNull("A folder keeps its own name", ChatFolders.rename(family, "FAMILY TIME"));
        assertNull(ChatFolders.rename(work, "Office"));
        assertEquals("Office", ChatFolders.folders().get(1).name);
        assertEquals("chat_folders_name_blank", ChatFolders.rename(work, ""));
        for (int i = ChatFolders.folders().size(); i < ChatFolders.MAX_FOLDERS; i++) made("Folder " + i);
        assertEquals("chat_folders_full", ChatFolders.create("One more"));
    }

    @Test public void deletingAFolderKeepsItsChatsInTheirOtherFoldersAndShowsAllChatsIfItWasShown() {
        String family = made("Family");
        String friends = made("Friends");
        ChatFolders.file("ana", "Ana", family, true);
        ChatFolders.file("ana", "Ana", friends, true);
        ChatFolders.file("mom", "Mom", family, true);
        ChatFolders.show(family);
        assertTrue(ChatFolders.delete(family));
        assertNull(ChatFolders.shown());
        assertEquals(Collections.singleton(friends), ChatFolders.foldersOf("ana"));
        assertTrue("A chat in no folder is let go", ChatFolders.foldersOf("mom").isEmpty());
        assertFalse(ChatFolders.delete(family));
        assertEquals("A new folder never takes an old id", "3", made("Family"));
    }

    @Test public void aHandEditedOrOldBackupCantBreakTheList() {
        ChatFolders.Shelf shelf = ChatFolders.Shelf.parse("f\t1\tFamily\nf\t1\tAgain\nf\t2\t\nnonsense\nc\tana\t1,9\tAna\nc\tghost\t9\tGhost\ns\t9");
        assertEquals(1, shelf.folders.size());
        assertEquals(Collections.singleton("1"), shelf.chats.get("ana").in);
        assertNull("A chat only in a missing folder goes", shelf.chats.get("ghost"));
        assertNull("A missing folder shows every chat", shelf.shown);
        assertEquals("f\t1\tFamily\nc\tana\t1\tAna", shelf.encode());
        assertNotNull("Backups carry each account's folders", ChoiceCodec.value(ChatFolders.SAVED + "100"));
    }

    @Test public void theMenuRowSaysAddToFolderThenChangeFoldersAndOpensTheChatsSheet() {
        ChatHidingTest.Summary ana = chat("ONE_TO_ONE:200:100", "Ana");
        ArrayList<Object> rows = new ArrayList<>(Arrays.asList(mute, null, null, null, null));
        ChatHiding.menuRows(new ChatHidingTest.Menu(ana), rows);
        ChatHidingTest.Built row = null;
        for (Object one : rows) if (one instanceof ChatHidingTest.Built && ((ChatHidingTest.Built) one).builder.id == ChatFolders.ROW_ID) row = (ChatHidingTest.Built) one;
        assertNotNull(rows.toString(), row);
        assertEquals(text("chat_folders_add"), row.builder.label.toString());
        assertEquals("The first icon Messenger has", ChatHidingTest.Icons.EYE, row.builder.picture);
        assertEquals("hush_chat_folders", row.name);

        assertTrue(ChatHiding.menuTapped(new ChatHidingTest.Menu(ana), ChatFolders.ROW_ID));
        Intent opened = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertNotNull(opened);
        assertEquals("ONE_TO_ONE:200:100", opened.getStringExtra(ChatFolders.CHAT_EXTRA));
        assertEquals("Ana", opened.getStringExtra(ChatFolders.NAME_EXTRA));

        ChatFolders.file("ONE_TO_ONE:200:100", "Ana", made("Friends"), true);
        rows = new ArrayList<>(Arrays.asList(mute, null, null, null, null));
        ChatHiding.menuRows(new ChatHidingTest.Menu(ana), rows);
        boolean changed = false;
        for (Object one : rows) {
            if (one instanceof ChatHidingTest.Built && ((ChatHidingTest.Built) one).builder.id == ChatFolders.ROW_ID)
                changed = text("chat_folders_change").equals(((ChatHidingTest.Built) one).builder.label.toString());
        }
        assertTrue(changed);

        Settings.preferences.edit().putBoolean(ChatFolders.KEY, false).commit();
        rows = new ArrayList<>(Arrays.asList(mute, null, null, null, null));
        ChatHiding.menuRows(new ChatHidingTest.Menu(ana), rows);
        for (Object one : rows) assertFalse("Off, no row", one instanceof ChatHidingTest.Built && ((ChatHidingTest.Built) one).builder.id == ChatFolders.ROW_ID);
    }

    @Test public void theLogosLongPressPicksAFolderOnceThereAreFoldersAndOpensSettingsBefore() {
        Settings.logoLongPressed(context);
        Intent first = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertNotNull(first);
        assertFalse("No folders yet, so settings open as before", first.getBooleanExtra(ChatFolders.PICK_EXTRA, false));

        made("Family");
        Settings.logoLongPressed(context);
        Intent pick = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertTrue(pick.getBooleanExtra(ChatFolders.PICK_EXTRA, false));

        Settings.preferences.edit().putBoolean("paused", true).commit();
        Settings.logoLongPressed(context);
        assertFalse("Paused, the press is the way back into settings",
            shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity().getBooleanExtra(ChatFolders.PICK_EXTRA, false));
    }

    /**
     * A drawable that paints itself solid green and counts its draws, standing in for the wordmark. Like Messenger's, it
     * has a constant state, so reading its look draws a copy and the count is only what reached the screen.
     */
    static final class Mark extends Drawable {
        int draws;

        @Override public ConstantState getConstantState() {
            return new ConstantState() {
                @Override public Drawable newDrawable() { return new Mark(); }

                @Override public int getChangingConfigurations() { return 0; }
            };
        }

        @Override public void draw(Canvas canvas) {
            draws++;
            canvas.drawColor(Color.GREEN);
        }

        @Override public int getIntrinsicWidth() { return 300; }

        @Override public int getIntrinsicHeight() { return 60; }

        @Override public void setAlpha(int alpha) { }

        @Override public void setColorFilter(ColorFilter filter) { }

        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    static final class Calls implements Drawable.Callback {
        int invalidated;

        @Override public void invalidateDrawable(Drawable who) { invalidated++; }

        @Override public void scheduleDrawable(Drawable who, Runnable what, long when) { }

        @Override public void unscheduleDrawable(Drawable who, Runnable what) { }
    }

    @Test public void theShownFoldersNameTakesTheWordmarksPlaceAndGoesWhenAllChatsShow() {
        Mark wordmark = new Mark();
        Drawable header = HomeHeader.dress(wordmark);
        assertTrue(header instanceof ChatFolders.FolderHeader);
        assertSame("The next render gets the same one", header, HomeHeader.dress(wordmark));
        assertEquals("It keeps the wordmark's size", 300, header.getIntrinsicWidth());
        assertEquals(60, header.getIntrinsicHeight());
        Calls calls = new Calls();
        header.setCallback(calls);
        header.setBounds(0, 0, 300, 60);
        Bitmap drawn = Bitmap.createBitmap(300, 60, Bitmap.Config.ARGB_8888);
        header.draw(new Canvas(drawn));
        assertEquals("No folder shows, so the wordmark does", 1, wordmark.draws);

        String family = made("Family");
        ChatFolders.show(family);
        idle();
        assertTrue("It draws again at once", calls.invalidated > 0);
        drawn.eraseColor(Color.TRANSPARENT);
        header.draw(new Canvas(drawn));
        assertEquals("The wordmark gives way to the name", 1, wordmark.draws);

        ChatFolders.show(null);
        header.draw(new Canvas(drawn));
        assertEquals(2, wordmark.draws);

        Settings.preferences.edit().putBoolean(ChatFolders.KEY, false).commit();
        Mark next = new Mark();
        assertSame("Off at render, the wordmark goes back as it was", next, HomeHeader.dress(next));
    }

    private static List<String> texts(View root) {
        List<String> all = new ArrayList<>();
        if (root instanceof TextView && !(root instanceof EditText)) all.add(((TextView) root).getText().toString());
        if (root instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) root).getChildCount(); i++) all.addAll(texts(((ViewGroup) root).getChildAt(i)));
        return all;
    }

    @Test public void aChatsSheetFilesItIntoFoldersAndANewOneAndClosesBackToMessenger() {
        String family = made("Family");
        made("Work");
        Intent intent = HostScreens.intentFor(context, HostScreens.SETTINGS)
            .putExtra(ChatFolders.CHAT_EXTRA, "ONE_TO_ONE:200:100").putExtra(ChatFolders.NAME_EXTRA, "Ana");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            SettingsActivity page = screen.get();
            View settings = ((ViewGroup) page.findViewById(android.R.id.content)).getChildAt(0);
            assertEquals("Settings doesn't show behind the sheet", View.INVISIBLE, settings.getVisibility());
            idle();
            Dialog sheet = ShadowDialog.getLatestDialog();
            assertNotNull(sheet);
            View root = sheet.getWindow().getDecorView();
            assertTrue(texts(root).contains(text("chat_folders_for", "Ana")));
            Switch inFamily = root.findViewWithTag("chat_folders_in_" + family);
            assertFalse(inFamily.isChecked());
            inFamily.performClick();
            assertEquals(Collections.singleton(family), ChatFolders.foldersOf("ONE_TO_ONE:200:100"));
            assertEquals("Ana", ChatFolders.chatsIn(family).get(0)[1]);

            ((EditText) root.findViewWithTag("chat_folders_sheet_name")).setText("Partners");
            root.findViewWithTag("chat_folders_sheet_new").performClick();
            assertEquals("The chat goes straight into the new folder", 2, ChatFolders.foldersOf("ONE_TO_ONE:200:100").size());
            assertNotNull(root.findViewWithTag("chat_folders_in_3"));

            ((EditText) root.findViewWithTag("chat_folders_sheet_name")).setText("family");
            root.findViewWithTag("chat_folders_sheet_new").performClick();
            assertEquals(text("chat_folders_name_taken"), ShadowToast.getTextOfLatestToast());

            root.findViewWithTag("chat_folders_sheet_done").performClick();
            idle();
            assertFalse(sheet.isShowing());
            assertTrue("Done goes back to Messenger", page.isFinishing());
        }
    }

    @Test public void theLogosSheetShowsAFolderAndClosesBackToMessenger() {
        String family = made("Family");
        ChatFolders.file("mom", "Mom", family, true);
        Intent intent = HostScreens.intentFor(context, HostScreens.SETTINGS).putExtra(ChatFolders.PICK_EXTRA, true);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            SettingsActivity page = screen.get();
            idle();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            assertEquals(text("chat_folders_current", text("chat_folders_all")), ((Button) root.findViewWithTag("chat_folders_pick_all")).getText().toString());
            root.findViewWithTag("chat_folders_pick_" + family).performClick();
            assertEquals(family, ChatFolders.shown());
            assertEquals(text("chat_folders_showing", "Family"), ShadowToast.getTextOfLatestToast());
            idle();
            assertTrue(page.isFinishing());
        }
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            idle();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            root.findViewWithTag("chat_folders_settings").performClick();
            Intent opened = shadowOf(screen.get()).getNextStartedActivity();
            assertNotNull("HushMessenger settings stay one tap away", opened);
            assertFalse(opened.getBooleanExtra(ChatFolders.PICK_EXTRA, false));
            assertTrue(screen.get().isFinishing());
        }
    }

    @Test public void settingsListTheFoldersWithShowRenameAndDelete() {
        String family = made("Family");
        ChatFolders.file("mom", "Mom", family, true);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View list = screen.get().getWindow().getDecorView().findViewWithTag("chat_folders_list");
            assertNotNull(list);
            assertTrue(texts(list).contains("Family"));
            assertTrue(texts(list).contains(new SettingsText(context).count("chat_folders_count", 1)));
            list.findViewWithTag("chat_folders_show_" + family).performClick();
            assertEquals(family, ChatFolders.shown());
            assertNotNull("All chats comes back while a folder shows", list.findViewWithTag("chat_folders_show_all"));
            assertNull("The shown folder has no Show", list.findViewWithTag("chat_folders_show_" + family));

            list.findViewWithTag("chat_folders_delete_" + family).performClick();
            assertTrue(ChatFolders.folders().isEmpty());
            assertNull(ChatFolders.shown());
            assertNotNull(list.findViewWithTag("chat_folders_none"));

            ((EditText) list.findViewWithTag("chat_folders_new_name")).setText("Classmates");
            list.findViewWithTag("chat_folders_new").performClick();
            assertEquals("Classmates", ChatFolders.folders().get(0).name);
        }
    }
}

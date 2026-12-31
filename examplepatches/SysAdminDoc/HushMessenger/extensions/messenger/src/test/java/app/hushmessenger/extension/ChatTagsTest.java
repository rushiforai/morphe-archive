package app.hushmessenger.extension;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.text.Spanned;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import java.io.File;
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

/** Chat tags (#448): labels of your own on chats, shown on each chat's line in the chat list, and as folders. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class ChatTagsTest {
    private Context context;

    /** Like Messenger's LastMessageThreadSnippet (LX/2sn on 591.1): one CharSequence field and a constructor taking it. */
    static final class TextSnippet {
        final CharSequence A00;

        TextSnippet(CharSequence text) {
            A00 = text;
        }
    }

    /** A snippet that isn't only a text, like typing. */
    static final class TypingSnippet {
        final CharSequence A00;
        final int A01;

        TypingSnippet(CharSequence text, int who) {
            A00 = text;
            A01 = who;
        }
    }

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().putBoolean(ChatTags.KEY, true).commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ShadowToast.reset();
        File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        assertTrue(new File(folder, "msys_database_100").createNewFile());
        restart();
    }

    @After public void restore() {
        ChatTags.resetForTests();
        ChatFolders.resetForTests();
        ChatHiding.resetForTests();
    }

    /** Messenger's next process: nothing kept in memory, the tags still in its preferences. */
    private static void restart() throws Exception {
        ChatTags.resetForTests();
        ChatFolders.resetForTests();
        ChatHiding.resetForTests();
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE, ChatHidingTest.class.getClassLoader());
    }

    private String text(String key, Object... arguments) {
        return new SettingsText(context).get(key, arguments);
    }

    private static String made(String name) {
        String id = ChatTags.create(name);
        assertTrue(id, ChatTags.isId(id));
        return id;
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

    @Test public void tagsAreKeptPerChatRenamedRecoloredAndDeletedAndSurviveARestart() throws Exception {
        String work = made("Work");
        String family = made("  Family\n");
        assertEquals("Family", ChatTags.tags().get(1).name);
        assertEquals("Each new tag takes the next color", 1, ChatTags.tags().get(1).color);
        assertEquals("chat_tags_name_blank", ChatTags.create(" "));
        assertEquals("Names are taken case aside", "chat_tags_name_taken", ChatTags.create("work"));
        String longName = made("Friends from the old neighborhood");
        assertEquals("Long names are cut", "Friends from the old", ChatTags.tags().get(2).name);
        assertTrue(ChatTags.delete(longName));

        assertTrue(ChatTags.tag("mom", "Mom", family, true));
        assertTrue(ChatTags.tag("boss", "Boss", work, true));
        assertTrue(ChatTags.tag("boss", "Boss", family, true));
        assertFalse("Tagging twice changes nothing", ChatTags.tag("boss", "Boss", work, true));
        assertFalse("No such tag", ChatTags.tag("boss", "Boss", "99", true));
        assertEquals(new java.util.LinkedHashSet<>(Arrays.asList(work, family)), ChatTags.tagsOf("boss"));
        assertEquals(2, ChatTags.chatsWith(family).size());

        assertNull(ChatTags.rename(work, "Office"));
        assertEquals("chat_tags_name_taken", ChatTags.rename(work, "family"));
        assertEquals(1, ChatTags.recolor(work));
        assertEquals(2, ChatTags.recolor(family));

        restart();
        assertEquals("Office", ChatTags.tags().get(0).name);
        assertEquals(1, ChatTags.tags().get(0).color);
        assertEquals("Boss", ChatTags.chatsWith(work).get(0)[1]);
        assertNotNull("Backups carry each account's tags", ChoiceCodec.value(ChatTags.SAVED + "100"));

        assertTrue(ChatTags.delete(work));
        assertEquals("Deleting a tag takes it off its chats", Collections.singleton(family), ChatTags.tagsOf("boss"));
        assertTrue(ChatTags.tag("mom", "Mom", family, false));
        assertTrue(ChatTags.tagsOf("mom").isEmpty());
        for (int i = ChatTags.tags().size(); i < ChatTags.MAX_TAGS; i++) made("Tag " + i);
        assertEquals("chat_tags_full", ChatTags.create("One more"));

        ChatTags.Shelf broken = ChatTags.Shelf.parse("t\t1\t99\tWork\nnonsense\nt\tx\t0\tBad\nc\tana\t1,7\tAna\nc\tnone\t7\tNo one");
        assertEquals(1, broken.tags.size());
        assertEquals("A color out of range wraps", 99 % ChatTags.COLORS.length, broken.tags.get(0).color);
        assertEquals(Collections.singleton("ana"), broken.chats.keySet());
    }

    @Test public void aTaggedChatsLineShowsItsTagsInFrontOfItsLastMessageOrInItsPlace() {
        String work = made("Work");
        String family = made("Family");
        ChatTags.tag("ONE_TO_ONE:200:100", "Ana", family, true);
        ChatTags.tag("ONE_TO_ONE:200:100", "Ana", work, true);
        ChatHidingTest.Summary ana = chat("ONE_TO_ONE:200:100", "Ana");
        TextSnippet stock = new TextSnippet("See you at 6");

        Object tagged = ChatTags.snippet(ana, stock);
        assertTrue(tagged instanceof TextSnippet);
        CharSequence line = ((TextSnippet) tagged).A00;
        assertEquals("Tags in the order they were made, then the message", "Work Family See you at 6", line.toString());
        ChatTags.Label[] labels = ((Spanned) line).getSpans(0, line.length(), ChatTags.Label.class);
        assertEquals(2, labels.length);
        assertEquals(ChatTags.COLORS[0], labels[0].color);
        assertEquals("Work", line.subSequence(((Spanned) line).getSpanStart(labels[0]), ((Spanned) line).getSpanEnd(labels[0])).toString());
        assertEquals(ChatTags.COLORS[1], labels[1].color);
        assertTrue(Settings.lastActive(ChatTags.KEY) > 0);

        Settings.preferences.edit().putBoolean(ChatTags.IN_PLACE, true).commit();
        assertEquals("In place of the preview", "Work Family", ((TextSnippet) ChatTags.snippet(ana, stock)).A00.toString());
        assertEquals("A chat with no message yet gets its tags too", "Work Family", ((TextSnippet) ChatTags.snippet(ana, null)).A00.toString());

        TextSnippet other = new TextSnippet("Hi");
        assertSame("An untagged chat keeps its line", other, ChatTags.snippet(chat("ONE_TO_ONE:300:100", "Bo"), other));
        TypingSnippet typing = new TypingSnippet("typing", 1);
        assertSame("Typing and other snippets stay as they are", typing, ChatTags.snippet(ana, typing));
        assertSame("Not a chat", stock, ChatTags.snippet(new Object(), stock));

        Settings.preferences.edit().putBoolean(ChatTags.KEY, false).commit();
        assertSame("Off, the line is Messenger's", stock, ChatTags.snippet(ana, stock));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void withTagsWorkingAsFoldersTheLogosPickerShowsOneTagsChats() {
        Settings.preferences.edit().putBoolean(ChatFolders.KEY, true).commit();
        String work = made("Work");
        ChatTags.tag("boss", "Boss", work, true);
        ChatHidingTest.Supplier supplier = new ChatHidingTest.Supplier();
        ChatHidingTest.Rows stock = ChatHidingTest.Rows.of(chat("mom", "Mom"), chat("boss", "Boss"));
        String folder = ChatTags.FOLDER_PREFIX + work;
        assertFalse("Not a folder until Tags work as folders is on", ChatFolders.show(folder));

        Settings.preferences.edit().putBoolean(ChatTags.AS_FOLDERS, true).commit();
        assertEquals(1, ChatTags.folders().size());
        assertTrue(ChatFolders.show(folder));
        assertEquals(folder, ChatFolders.shown());
        assertEquals("Work", ChatFolders.headerName());
        assertEquals(Arrays.asList("boss"), names(ChatHiding.inboxRows(supplier, ChatHidingTest.Rows.of(chat("mom", "Mom"), chat("boss", "Boss")))));

        Settings.preferences.edit().putBoolean(ChatTags.AS_FOLDERS, false).commit();
        assertNull("Every chat once tags stop working as folders", ChatFolders.shown());
        assertSame(stock, ChatHiding.inboxRows(supplier, stock));
    }

    @Test public void theMenuRowOpensAChatsSheetThatTagsItAndMakesNewTags() {
        String work = made("Work");
        ChatHidingTest.Summary ana = chat("ONE_TO_ONE:200:100", "Ana");
        ArrayList<Object> rows = new ArrayList<>(Arrays.asList(new Object(), null, null, null, null));
        ChatHiding.menuRows(new ChatHidingTest.Menu(ana), rows);
        ChatHidingTest.Built row = null;
        for (Object one : rows) if (one instanceof ChatHidingTest.Built && ((ChatHidingTest.Built) one).builder.id == ChatTags.ROW_ID) row = (ChatHidingTest.Built) one;
        assertNotNull(rows.toString(), row);
        assertEquals(text("chat_tags_row"), row.builder.label.toString());
        assertTrue(ChatHiding.menuTapped(new ChatHidingTest.Menu(ana), ChatTags.ROW_ID));
        Intent intent = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertNotNull(intent);
        assertEquals("ONE_TO_ONE:200:100", intent.getStringExtra(ChatTags.CHAT_EXTRA));
        assertEquals("Ana", intent.getStringExtra(ChatTags.NAME_EXTRA));

        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            SettingsActivity page = screen.get();
            shadowOf(Looper.getMainLooper()).idle();
            Dialog sheet = ShadowDialog.getLatestDialog();
            View root = sheet.getWindow().getDecorView();
            CheckBox box = root.findViewWithTag("chat_tags_on_" + work);
            assertFalse(box.isChecked());
            box.performClick();
            assertEquals(Collections.singleton(work), ChatTags.tagsOf("ONE_TO_ONE:200:100"));

            ((EditText) root.findViewWithTag("chat_tags_sheet_name")).setText("Family");
            root.findViewWithTag("chat_tags_sheet_new").performClick();
            assertEquals("The chat gets the new tag at once", 2, ChatTags.tagsOf("ONE_TO_ONE:200:100").size());
            assertNotNull(root.findViewWithTag("chat_tags_on_2"));
            ((EditText) root.findViewWithTag("chat_tags_sheet_name")).setText("work");
            root.findViewWithTag("chat_tags_sheet_new").performClick();
            assertEquals(text("chat_tags_name_taken"), ShadowToast.getTextOfLatestToast());

            root.findViewWithTag("chat_tags_sheet_done").performClick();
            shadowOf(Looper.getMainLooper()).idle();
            assertFalse(sheet.isShowing());
            assertTrue("Done goes back to Messenger", page.isFinishing());
        }
    }
}

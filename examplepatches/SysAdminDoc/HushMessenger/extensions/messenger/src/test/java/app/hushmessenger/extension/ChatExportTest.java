package app.hushmessenger.extension;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Looper;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ChatExportTest {
    private static final long NOW = 1_800_000_000_000L;
    private static final long ANA = 200, ME = 100;

    /** One file the shelf was handed. */
    private static final class Saved {
        final String name, mime, content;

        Saved(String name, String mime, byte[] content) {
            this.name = name;
            this.mime = mime;
            this.content = new String(content, StandardCharsets.UTF_8);
        }
    }

    private Context context;
    private File folder;
    private SQLiteDatabase database;
    private final List<Saved> saved = new ArrayList<>();
    private MessageLogExport.Shelf shippedShelf;
    private java.util.concurrent.Executor shippedWorker;
    private IOException shelfFails;

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        // The switch's patch comes with the 590 retarget, so the preview manifest doesn't list it yet.
        java.util.Set<String> features = new java.util.HashSet<>(Settings.installed);
        features.add(ChatExport.KEY);
        Settings.installed = java.util.Collections.unmodifiableSet(features);
        Settings.preferences.edit().clear().putBoolean(ChatExport.KEY, true).commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ShadowToast.reset();
        folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        database = SQLiteDatabase.openOrCreateDatabase(new File(folder, "msys_database_" + ME), null);
        database.execSQL("CREATE TABLE messages(thread_key LONG_INT NOT NULL, timestamp_ms LONG_INT NOT NULL DEFAULT 0, message_id TEXT NOT NULL,"
            + " text TEXT, sender_id LONG_INT NOT NULL, is_admin_message BOOL NOT NULL DEFAULT 0, is_unsent BOOL NOT NULL DEFAULT 0)");
        database.execSQL("CREATE TABLE contacts(id LONG_INT, name TEXT)");
        database.execSQL("INSERT INTO contacts VALUES (" + ANA + ", 'Ana'), (" + ME + ", 'Sam')");
        ChatHiding.resetForTests();
        PreviewTaps.resetForTests();
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE, ChatHidingTest.class.getClassLoader());
        shippedWorker = ChatExport.worker;
        ChatExport.worker = Runnable::run;
        ChatExport.clock = () -> NOW;
        shippedShelf = MessageLogExport.shelf;
        shelfFails = null;
        MessageLogExport.shelf = (to, name, mime, content) -> {
            if (shelfFails != null) throw shelfFails;
            saved.add(new Saved(name, mime, content));
        };
    }

    @After public void restore() {
        database.close();
        MessageLogExport.shelf = shippedShelf;
        ChatExport.clock = System::currentTimeMillis;
        ChatExport.worker = shippedWorker;
        Settings.initialize(context);
    }

    private void message(long chat, long time, String id, String text, long sender, int admin, int unsent) {
        ContentValues row = new ContentValues();
        row.put("thread_key", chat);
        row.put("timestamp_ms", time);
        row.put("message_id", id);
        row.put("text", text);
        row.put("sender_id", sender);
        row.put("is_admin_message", admin);
        row.put("is_unsent", unsent);
        database.insertOrThrow("messages", null, row);
    }

    private static String stamp(long time) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date(time));
    }

    private String text(String key, Object... arguments) {
        return new SettingsText(context).get(key, arguments);
    }

    private ChatHidingTest.Summary ana() {
        ChatHidingTest.Summary chat = new ChatHidingTest.Summary("ONE_TO_ONE:" + ANA + ":" + ME);
        chat.name = "Ana";
        return chat;
    }

    private ArrayList<Object> menuRows(ChatHidingTest.Summary chat, Object mute) {
        ArrayList<Object> rows = new ArrayList<>(Arrays.asList(mute, null, null));
        ChatHiding.menuRows(new ChatHidingTest.Menu(chat), rows);
        return rows;
    }

    private String tap(ChatHidingTest.Summary chat) {
        ShadowToast.reset();
        assertTrue("our row is never Messenger's", ChatHiding.menuTapped(new ChatHidingTest.Menu(chat), ChatExport.ROW_ID));
        shadowOf(Looper.getMainLooper()).idle();
        return ShadowToast.getTextOfLatestToast();
    }

    @Test public void aChatsMenuGetsExportChatThatSavesWhatThePhoneHasForThatChat() {
        long day = 86_400_000L;
        message(ANA, NOW - 3 * day, "m1", "Hi, are we still on for Friday?", ANA, 0, 0);
        message(ANA, NOW - 2 * day, "m2", "Yes, 7pm", ME, 0, 0);
        message(ANA, NOW - 2 * day + 60_000, "m3", "Gone", ANA, 0, 1);
        message(ANA, NOW - 2 * day + 120_000, "m4", "Ana named the group", ANA, 1, 0);
        message(ANA, NOW - day, "m5", null, ANA, 0, 0);
        message(ANA, NOW - day + 1, "m6", "   ", ME, 0, 0);
        message(ANA, NOW - 1000, "m7", "Two lines\nof words", 999, 0, 0);
        message(300, NOW - day, "x1", "Another chat", 300, 0, 0);

        Object mute = new Object();
        ArrayList<Object> rows = menuRows(ana(), mute);
        assertSame(mute, rows.get(0));
        ChatHidingTest.Built row = (ChatHidingTest.Built) rows.get(1);
        assertEquals(ChatExport.ROW_ID, row.builder.id);
        assertEquals("hush_export_chat", row.name);
        assertEquals(text("chat_export_row"), row.builder.label.toString());
        assertEquals("No download icon in this menu, so the message one", ChatHidingTest.Icons.MESSAGE, row.builder.picture);

        assertEquals(text("chat_export_saved"), tap(ana()));
        assertEquals(1, saved.size());
        Saved file = saved.get(0);
        assertEquals("Messenger chat Ana " + new SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.US).format(new Date(NOW)) + ".txt", file.name);
        assertEquals("text/plain", file.mime);
        assertEquals("Ana\n" + text("chat_export_header", stamp(NOW)) + "\n\n"
            + stamp(NOW - 3 * day) + "  Ana\nHi, are we still on for Friday?\n\n"
            + stamp(NOW - 2 * day) + "  Sam\nYes, 7pm\n\n"
            + stamp(NOW - 1000) + "  999\nTwo lines\nof words\n\n", file.content);
        assertTrue(Settings.hookErrors.isEmpty());
        assertFalse("Messenger's own rows stay its own", ChatHiding.menuTapped(new ChatHidingTest.Menu(ana()), 0x4b));
    }

    @Test public void theRowStaysOutWhenItsOffOrPausedAndAStaleTapSavesNothing() {
        message(ANA, NOW - 1000, "m1", "Hi", ANA, 0, 0);
        Object mute = new Object();
        Settings.preferences.edit().putBoolean(ChatExport.KEY, false).commit();
        assertEquals(Arrays.asList(mute, null, null), menuRows(ana(), mute));
        Settings.preferences.edit().putBoolean(ChatExport.KEY, true).putBoolean("paused", true).commit();
        assertEquals(Arrays.asList(mute, null, null), menuRows(ana(), mute));
        // A menu that was open when the switch went off writes nothing.
        assertNull(tap(ana()));
        Settings.preferences.edit().putBoolean("paused", false).putBoolean(ChatExport.KEY, false).commit();
        assertNull(tap(ana()));
        assertTrue(saved.isEmpty());
    }

    @Test @Config(sdk = 28) public void beforeAndroid10ThereIsNoRowSinceDownloadNeedsAPermission() {
        Object mute = new Object();
        assertEquals(Arrays.asList(mute, null, null), menuRows(ana(), mute));
    }

    @Test public void aChatThePhoneHasNothingForSaysSoAndAFailedSaveSaysThat() throws Exception {
        message(300, NOW - 1000, "x1", "Another chat", 300, 0, 0);
        assertEquals(text("chat_export_empty"), tap(ana()));
        assertTrue(saved.isEmpty());

        message(ANA, NOW - 1000, "m1", "Hi", ANA, 0, 0);
        shelfFails = new IOException("no room");
        assertEquals(text("chat_export_failed"), tap(ana()));
        assertTrue(saved.isEmpty());

        // No database to read, as after signing out.
        shelfFails = null;
        database.close();
        assertTrue(new File(folder, "msys_database_" + ME).delete());
        assertEquals(text("chat_export_failed"), tap(ana()));
        assertTrue(saved.isEmpty());
        database = SQLiteDatabase.openOrCreateDatabase(new File(folder, "msys_database_" + ME), null);
    }

    @Test public void aLongChatIsReadAPageAtATimeAndKeepsTheNewestPastTheLimit() {
        database.beginTransaction();
        try {
            for (int i = 0; i < 2500; i++) message(ANA, NOW - 2500 + i, String.format(Locale.US, "m%05d", i), "word " + i, i % 2 == 0 ? ANA : ME, 0, 0);
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
        ChatExport.Read all = ChatExport.read(database, ANA, ChatExport.MAX_MESSAGES);
        assertFalse(all.cut);
        assertEquals(2500, all.oldestFirst.size());
        assertEquals("word 0", all.oldestFirst.get(0).text);
        assertEquals("word 2499", all.oldestFirst.get(2499).text);

        ChatExport.Read newest = ChatExport.read(database, ANA, 1500);
        assertTrue(newest.cut);
        assertEquals(1500, newest.oldestFirst.size());
        assertEquals("The oldest ones are what's left out", "word 1000", newest.oldestFirst.get(0).text);
        assertTrue(ChatExport.text("Ana", newest, NOW, new SettingsText(context))
            .startsWith("Ana\n" + text("chat_export_header", stamp(NOW)) + "\n" + text("chat_export_cut", 1500) + "\n\n"));
    }

    @Test public void theFileNameKeepsOnlyWhatAFileNameCanHold() {
        String when = new SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.US).format(new Date(NOW));
        assertEquals("Messenger chat Ana B C D " + when + ".txt", ChatExport.fileName(" Ana/B:C*?\"D\n ", NOW));
        assertEquals("Messenger chat " + when + ".txt", ChatExport.fileName(null, NOW));
        assertEquals("Messenger chat " + when + ".txt", ChatExport.fileName("/:*", NOW));
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 100; i++) longName.append('x');
        assertEquals(ChatExport.MAX_NAME_CHARS, ChatExport.fileName(longName.toString(), NOW).length() - "Messenger chat  .txt".length() - when.length());
        assertTrue(ChatExport.text(null, new ChatExport.Read(10), NOW, new SettingsText(context)).startsWith(text("chat_export_unnamed") + "\n"));
    }
}

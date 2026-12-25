package app.hushmessenger.extension;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.LongSupplier;

/**
 * Export chat (#352): Export chat in the menu a long press on a chat opens writes that chat's messages to a text file in
 * Download/Messenger. It reads only what Messenger already saved on this phone, out of Messenger's own database opened
 * read-only the way the saved messages search reads it, so nothing is fetched, scrolled or sent. A message the phone
 * never kept, or one without words (a photo, a sticker), isn't in the file.
 */
public final class ChatExport {
    static final String KEY = "chat_export";
    /** "HU" and a 6, after Schedule a message. */
    static final int ROW_ID = 0x48550006;
    private static final String ROW_NAME = "hush_export_chat";
    static final int PAGE = 1000;
    /** The newest this many go in the file. A text file much past that is more than a phone's apps open comfortably. */
    static final int MAX_MESSAGES = 50_000;
    /** The longest a chat's name runs in the file's name. */
    static final int MAX_NAME_CHARS = 60;

    /** One file at a time, off Messenger's thread: a long chat takes a moment to read. */
    static volatile Executor worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "HushChatExport");
        thread.setDaemon(true);
        return thread;
    });
    static volatile LongSupplier clock = System::currentTimeMillis;

    private ChatExport() {}

    /** One message for the file. */
    static final class Line {
        final long time;
        final String sender, text;

        Line(long time, String sender, String text) {
            this.time = time;
            this.sender = sender;
            this.text = text;
        }
    }

    /** What was read: the messages oldest first, and whether older ones were left out to keep the file a size phones open. */
    static final class Read {
        final List<Line> oldestFirst = new ArrayList<>();
        /** How many fit, and whether older ones were left out past that. */
        final int limit;
        boolean cut;

        Read(int limit) {
            this.limit = limit;
        }
    }

    /** Adds Export chat to the menu a long press on a chat opens, when the switch is on and Android has Download for it. */
    static void menuRow(ChatHiding.Route target, ArrayList<Object> rows) {
        try {
            Context context = Settings.appContext;
            if (context == null || Build.VERSION.SDK_INT < 29 || !Settings.wouldUse(KEY)) return;
            Object row = target.row(ROW_ID, ROW_NAME, new SettingsText(context).get("chat_export_row"), "DOWNLOAD", "ARROW_DOWN", "MESSAGE");
            if (row == null) return;
            ChatHiding.place(rows, row);
            Settings.enabled(KEY);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add Export chat", error);
        }
    }

    /** Writes the file for the chat whose menu was tapped, then says where it went or why it didn't. */
    static void menuTapped(ChatHiding.Route target, Object menu) {
        Context context = Settings.appContext;
        try {
            if (context == null || !target.menu.isInstance(menu) || !Settings.enabled(KEY)) return;
            Object chat = target.menuSummary.get(menu);
            if (!target.summary.isInstance(chat)) return;
            File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
            String key = target.key(chat);
            String name = target.name(chat, folder == null ? null : LocalSearchStore.currentUser(folder));
            worker.execute(() -> say(context, save(context, folder, key, name)));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't export this chat", error);
        }
    }

    /**
     * Reads the chat [key] out of the database in [folder] and saves the file. Returns the text key of what to say: saved,
     * nothing saved for this chat, or failed. Runs on the worker.
     */
    static String save(Context context, File folder, String key, String name) {
        try {
            long chat = LocalSearchStore.chatNumber(key);
            File file = folder == null ? null : LocalSearchStore.database(folder);
            if (chat < 0 || file == null) return "chat_export_failed";
            Read read;
            try (SQLiteDatabase database = SQLiteDatabase.openDatabase(file.getPath(), null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS)) {
                read = read(database, chat, MAX_MESSAGES);
            }
            if (read.oldestFirst.isEmpty()) return "chat_export_empty";
            long now = clock.getAsLong();
            String content = text(name, read, now, new SettingsText(context));
            MessageLogExport.shelf.add(context, fileName(name, now), "text/plain", content.getBytes(StandardCharsets.UTF_8));
            return "chat_export_saved";
        } catch (Throwable failed) {
            Settings.hookFailedPrivately(KEY, "Can't export this chat", failed);
            return "chat_export_failed";
        }
    }

    /** The chat's messages with words, newest pages first until the chat ends or [limit] of them, then put oldest first. */
    static Read read(SQLiteDatabase database, long chat, int limit) {
        Read result = new Read(limit);
        List<Line> newestFirst = new ArrayList<>();
        Map<Long, String> names = new HashMap<>();
        long time = Long.MAX_VALUE;
        String id = "";
        while (true) {
            int read = 0;
            try (Cursor rows = database.rawQuery(
                "SELECT message_id, text, timestamp_ms, sender_id FROM messages WHERE thread_key = ? AND text IS NOT NULL"
                    + " AND is_unsent = 0 AND is_admin_message = 0 AND (timestamp_ms < ? OR (timestamp_ms = ? AND message_id < ?))"
                    + " ORDER BY timestamp_ms DESC, message_id DESC LIMIT " + PAGE,
                new String[] {Long.toString(chat), Long.toString(time), Long.toString(time), id})) {
                while (rows.moveToNext()) {
                    read++;
                    id = rows.getString(0);
                    time = rows.getLong(2);
                    String words = rows.getString(1);
                    if (words.trim().isEmpty()) continue;
                    if (newestFirst.size() >= limit) {
                        result.cut = true;
                        break;
                    }
                    long sender = rows.getLong(3);
                    String who = LocalSearchStore.name(database, sender, names);
                    newestFirst.add(new Line(time, who == null || who.trim().isEmpty() ? Long.toString(sender) : who.trim(), words));
                }
            }
            if (result.cut || read < PAGE) break;
        }
        Collections.reverse(newestFirst);
        result.oldestFirst.addAll(newestFirst);
        return result;
    }

    /** The file: the chat's name, when and from what it was made, then each message under its time and sender. */
    static String text(String name, Read read, long now, SettingsText labels) {
        StringBuilder out = new StringBuilder();
        out.append(name == null || name.trim().isEmpty() ? labels.get("chat_export_unnamed") : name.trim()).append('\n');
        out.append(labels.get("chat_export_header", stamp(now))).append('\n');
        if (read.cut) out.append(labels.get("chat_export_cut", read.limit)).append('\n');
        out.append('\n');
        for (Line line : read.oldestFirst) {
            out.append(stamp(line.time)).append("  ").append(line.sender).append('\n').append(line.text).append("\n\n");
        }
        return out.toString();
    }

    /** "Messenger chat Ana 2026-12-12 17.05.30.txt", with anything a file name can't hold taken out of the chat's name. */
    static String fileName(String name, long now) {
        StringBuilder clean = new StringBuilder();
        String from = name == null ? "" : name.trim();
        for (int i = 0; i < from.length() && clean.length() < MAX_NAME_CHARS; i++) {
            char c = from.charAt(i);
            clean.append(Character.isISOControl(c) || "/\\:*?\"<>|".indexOf(c) >= 0 ? ' ' : c);
        }
        String chat = clean.toString().trim().replaceAll(" {2,}", " ");
        String when = new SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.US).format(new Date(now));
        return "Messenger chat " + (chat.isEmpty() ? "" : chat + " ") + when + ".txt";
    }

    private static String stamp(long time) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date(time));
    }

    private static void say(Context context, String key) {
        new Handler(Looper.getMainLooper()).post(() ->
            Toast.makeText(context, new SettingsText(context).get(key), Toast.LENGTH_SHORT).show());
    }
}

/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * The texts Read as text made (#124), in a table of its own keyed by chat and message. Telegram's
 * messages and its own transcriptions are never read or written here. A secret chat's text stays in
 * memory and goes with the app. Everything else goes after {@link #KEPT_MILLIS}.
 */
final class VoiceTextStore {
    private VoiceTextStore() {}

    static final String NAME = "hushtelegram_voice_text.db";
    static final String TABLE = "voice_text";
    private static final String SERVICE = "service";
    /** How long a text is kept: 90 days. */
    static final long KEPT_MILLIS = 90L * 24 * 60 * 60 * 1000;
    /** The most texts kept; the oldest go first. */
    static final int MOST = 2000;

    /** One voice message: its chat, its number there, and the number of the sound itself. */
    static final class Key {
        final long dialog;
        final int message;
        /** Telegram's number for the sound, so two accounts' message numbers can't be mixed up. */
        final long sound;

        Key(long dialog, int message, long sound) {
            this.dialog = dialog;
            this.message = message;
            this.sound = sound;
        }

        @Override public boolean equals(Object other) {
            return other instanceof Key && ((Key) other).dialog == dialog && ((Key) other).message == message && ((Key) other).sound == sound;
        }

        @Override public int hashCode() {
            return (Long.hashCode(dialog) * 31 + message) * 31 + Long.hashCode(sound);
        }
    }

    private static final Map<Key, String> texts = new HashMap<>();
    /** The ones the person's AI service wrote. The phone wrote the rest. */
    private static final Set<Key> served = new HashSet<>();
    private static boolean loading;
    private static boolean loaded;
    /** Goes up with every wipe, so a load that was already running can't bring the old texts back. */
    private static int wipes;

    /** The text kept for the message, or null when there's none or the table hasn't been read yet. */
    static synchronized String text(Key key) {
        return key == null ? null : texts.get(key);
    }

    /** Whether the person's AI service wrote the text kept for the message, and not the phone. */
    static synchronized boolean byService(Key key) {
        return key != null && served.contains(key);
    }

    /** Reads the table once, off the main thread, and runs {@code after} on the main thread when texts came of it. */
    static void load(Runnable after) {
        Context context = Utils.getContext();
        int run;
        synchronized (VoiceTextStore.class) {
            if (loaded || loading || context == null) return;
            loading = true;
            run = wipes;
        }
        if (!Utils.runInOrderOnBackgroundThread(() -> {
            Map<Key, String> found = new HashMap<>();
            Set<Key> theirs = new HashSet<>();
            try {
                found = read(context, System.currentTimeMillis(), theirs);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "voice texts read", failure);
            }
            synchronized (VoiceTextStore.class) {
                loading = false;
                if (run != wipes) return;
                loaded = true;
                // A text made while the table was being read is newer than what the table had.
                for (Map.Entry<Key, String> each : found.entrySet()) {
                    if (texts.putIfAbsent(each.getKey(), each.getValue()) == null && theirs.contains(each.getKey())) served.add(each.getKey());
                }
            }
            if (!found.isEmpty()) Utils.runOnMainThread(after);
        })) {
            synchronized (VoiceTextStore.class) {
                loading = false;
            }
        }
    }

    /** Keeps the text: in memory at once, and in the table too unless the chat is a secret one. */
    static void keep(Key key, String text, boolean secret) {
        keep(key, text, secret, false);
    }

    /** As above, noting with [service] that the person's AI service wrote it. */
    static void keep(Key key, String text, boolean secret, boolean service) {
        synchronized (VoiceTextStore.class) {
            texts.put(key, text);
            if (service) served.add(key);
            else served.remove(key);
        }
        if (secret) return;
        write("voice text save", database -> {
            ContentValues row = new ContentValues();
            row.put("dialog", key.dialog);
            row.put("message", key.message);
            row.put("sound", key.sound);
            row.put("text", text);
            row.put("made", System.currentTimeMillis());
            row.put(SERVICE, service ? 1 : 0);
            if (database.insertWithOnConflict(TABLE, null, row, SQLiteDatabase.CONFLICT_REPLACE) < 0) {
                throw new IllegalStateException("the text wasn't kept");
            }
        });
    }

    static void remove(Key key) {
        synchronized (VoiceTextStore.class) {
            texts.remove(key);
            served.remove(key);
        }
        write("voice text remove", database -> database.delete(TABLE, "dialog=? AND message=? AND sound=?",
                new String[]{String.valueOf(key.dialog), String.valueOf(key.message), String.valueOf(key.sound)}));
    }

    /** Deletes every text, the table's file included. Run off the main thread. */
    static void forgetAll(Context context) {
        synchronized (VoiceTextStore.class) {
            wipes++;
            texts.clear();
            served.clear();
            loaded = false;
        }
        synchronized (Table.class) {
            if (context.getDatabasePath(NAME).exists() && !context.deleteDatabase(NAME)) {
                throw new IllegalStateException("Couldn't delete " + NAME);
            }
        }
    }

    private interface Work {
        void run(SQLiteDatabase database);
    }

    private static void write(String what, Work work) {
        Context context = Utils.getContext();
        if (context == null) return;
        int run;
        synchronized (VoiceTextStore.class) {
            run = wipes;
        }
        Utils.runInOrderOnBackgroundThread(() -> {
            try {
                synchronized (Table.class) {
                    synchronized (VoiceTextStore.class) {
                        if (run != wipes) return;
                    }
                    try (Table table = new Table(context)) {
                        work.run(table.getWritableDatabase());
                    }
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, what, failure);
            }
        });
    }

    /** Every text still young enough at {@code now}. The old ones, and the ones past {@link #MOST}, are deleted on the way. */
    static Map<Key, String> read(Context context, long now) {
        return read(context, now, new HashSet<>());
    }

    /** As above. The keys of those the person's AI service wrote are added to {@code theirs}. */
    private static Map<Key, String> read(Context context, long now, Set<Key> theirs) {
        Map<Key, String> found = new HashMap<>();
        synchronized (Table.class) {
            // Nothing has ever been read, so no file is made just to look.
            if (!context.getDatabasePath(NAME).exists()) return found;
            try (Table table = new Table(context)) {
                SQLiteDatabase database = table.getWritableDatabase();
                database.delete(TABLE, "made<?", new String[]{String.valueOf(now - KEPT_MILLIS)});
                database.execSQL("DELETE FROM " + TABLE + " WHERE rowid NOT IN (SELECT rowid FROM " + TABLE + " ORDER BY made DESC LIMIT " + MOST + ")");
                try (Cursor rows = database.query(TABLE, new String[]{"dialog", "message", "sound", "text", SERVICE}, null, null, null, null, null)) {
                    while (rows.moveToNext()) {
                        Key key = new Key(rows.getLong(0), rows.getInt(1), rows.getLong(2));
                        found.put(key, rows.getString(3));
                        if (rows.getInt(4) != 0) theirs.add(key);
                    }
                }
            }
        }
        return found;
    }

    /** As a fresh start of the app: nothing in memory, the table as it is. */
    static synchronized void restartForTests() {
        texts.clear();
        served.clear();
        loaded = false;
        loading = false;
    }

    /** The table's file. Opened for one job at a time and closed after it. */
    private static final class Table extends SQLiteOpenHelper {
        Table(Context context) {
            super(context, NAME, null, 1);
        }

        @Override public void onCreate(SQLiteDatabase database) {
            database.execSQL("CREATE TABLE " + TABLE + " (dialog INTEGER NOT NULL, message INTEGER NOT NULL, sound INTEGER NOT NULL, "
                    + "text TEXT NOT NULL, made INTEGER NOT NULL, PRIMARY KEY (dialog, message, sound))");
        }

        /** Adds the column that came later. The version stays 1, so an older HushTelegram still opens the table. */
        @Override public void onOpen(SQLiteDatabase database) {
            try (Cursor columns = database.rawQuery("PRAGMA table_info(" + TABLE + ")", null)) {
                int name = columns.getColumnIndexOrThrow("name");
                while (columns.moveToNext()) if (SERVICE.equals(columns.getString(name))) return;
            }
            database.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + SERVICE + " INTEGER NOT NULL DEFAULT 0");
        }

        @Override public void onUpgrade(SQLiteDatabase database, int from, int to) {}
    }
}

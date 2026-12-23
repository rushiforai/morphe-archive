package app.template.extension.zalo.vault;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Local state of the message backup ({@code nezumi_zvault_messages.db}). Its own file, so {@link VaultStore} keeps its
 * version and an older build can still open it.
 * <ul>
 *   <li>{@code log}: one append-only log of packs per account and vault, with the next pack number.</li>
 *   <li>{@code seen}: messages already in that log, with a hash of the row that was uploaded.</li>
 *   <li>{@code event}: deletions not uploaded yet.</li>
 * </ul>
 */
final class TextStore extends SQLiteOpenHelper {
    static final class Log {
        long id;
        String uid;
        /** Random name of this install's log; a new one is drawn when the server copy does not match. */
        String install;
        int next;
        /** Pack number whose upload started and was not confirmed locally, or -1. */
        int pending;
        long scannedAt;
        long fullScanAt;
    }

    /** A message in a pack being uploaded, with the hash to remember once it is stored. */
    static final class Seen {
        final String owner;
        /** {@link TextPack#key}. */
        final String key;
        final long hash;

        Seen(String owner, String key, long hash) {
            this.owner = owner;
            this.key = key;
            this.hash = hash;
        }
    }

    static final class Event {
        long id;
        TextPack.Record record;
    }

    TextStore(Context context) {
        super(context, "nezumi_zvault_messages.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE log (id INTEGER PRIMARY KEY, uid TEXT NOT NULL, vault TEXT NOT NULL,"
            + " install TEXT NOT NULL, next INTEGER NOT NULL DEFAULT 0, pending INTEGER NOT NULL DEFAULT -1,"
            + " scanned_at INTEGER NOT NULL DEFAULT 0, full_scan_at INTEGER NOT NULL DEFAULT 0, UNIQUE (uid, vault))");
        db.execSQL("CREATE TABLE seen (log INTEGER NOT NULL, owner TEXT NOT NULL, message TEXT NOT NULL,"
            + " hash INTEGER NOT NULL, PRIMARY KEY (log, owner, message)) WITHOUT ROWID");
        // sender NULL: the whole conversation was deleted.
        db.execSQL("CREATE TABLE event (id INTEGER PRIMARY KEY AUTOINCREMENT, uid TEXT NOT NULL, at INTEGER NOT NULL,"
            + " owner TEXT NOT NULL, cid TEXT, gid TEXT, sender TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 only.
    }

    /** The log of {@code uid} in the vault with this salt, created on first use. */
    Log log(String uid, String vault) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("uid", uid);
        values.put("vault", vault);
        values.put("install", UUID.randomUUID().toString());
        db.insertWithOnConflict("log", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        try (Cursor cursor = db.rawQuery("SELECT id, install, next, pending, scanned_at, full_scan_at FROM log"
                + " WHERE uid = ? AND vault = ?", new String[] { uid, vault })) {
            if (!cursor.moveToFirst()) throw new IllegalStateException("message log missing");
            Log log = new Log();
            log.id = cursor.getLong(0);
            log.uid = uid;
            log.install = cursor.getString(1);
            log.next = cursor.getInt(2);
            log.pending = cursor.getInt(3);
            log.scannedAt = cursor.getLong(4);
            log.fullScanAt = cursor.getLong(5);
            return log;
        }
    }

    private void update(Log log, String column, long value) {
        ContentValues values = new ContentValues();
        values.put(column, value);
        getWritableDatabase().update("log", values, "id = ?", new String[] { Long.toString(log.id) });
    }

    void setPending(Log log, int pack) {
        update(log, "pending", pack);
        log.pending = pack;
    }

    void setNext(Log log, int next) {
        update(log, "next", next);
        log.next = next;
    }

    void setScanned(Log log, long at, boolean full) {
        update(log, "scanned_at", at);
        log.scannedAt = at;
        if (!full) return;
        update(log, "full_scan_at", at);
        log.fullScanAt = at;
    }

    /** Starts a new, empty log: everything still on the phone is uploaded again. The old one stays on the server. */
    void restart(Log log) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("install", UUID.randomUUID().toString());
            values.put("next", 0);
            values.put("pending", -1);
            values.put("scanned_at", 0);
            values.put("full_scan_at", 0);
            db.update("log", values, "id = ?", new String[] { Long.toString(log.id) });
            db.delete("seen", "log = ?", new String[] { Long.toString(log.id) });
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    boolean isSeen(Log log, String owner, String key, long hash) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT hash FROM seen WHERE log = ? AND owner = ? AND message = ?",
                new String[] { Long.toString(log.id), owner, key })) {
            return cursor.moveToFirst() && cursor.getLong(0) == hash;
        }
    }

    /** The pack {@code log.next} is on the server: remember its messages and drop its deletions. */
    void commit(Log log, List<Seen> messages, List<Event> events) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (Seen message : messages) {
                ContentValues values = new ContentValues();
                values.put("log", log.id);
                values.put("owner", message.owner);
                values.put("message", message.key);
                values.put("hash", message.hash);
                db.insertWithOnConflict("seen", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
            for (Event event : events) db.delete("event", "id = ?", new String[] { Long.toString(event.id) });
            // Deleted while this pack was on its way: forget them again, so a re-inserted message is uploaded.
            for (Event event : events(log.uid)) forget(db, log.uid, event.record);
            ContentValues values = new ContentValues();
            values.put("next", log.next + 1);
            values.put("pending", -1);
            db.update("log", values, "id = ?", new String[] { Long.toString(log.id) });
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        log.next++;
        log.pending = -1;
    }

    void addDeletions(String uid, List<TextPack.Record> deletions) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (TextPack.Record deletion : deletions) {
                boolean chat = deletion.kind == TextPack.CHAT_DELETED;
                ContentValues values = new ContentValues();
                values.put("uid", uid);
                values.put("at", deletion.at);
                values.put("owner", deletion.owner);
                values.put("cid", chat ? null : deletion.cid);
                values.put("gid", chat ? null : deletion.gid);
                values.put("sender", chat ? null : deletion.sender);
                db.insertOrThrow("event", null, values);
                forget(db, uid, deletion);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static void forget(SQLiteDatabase db, String uid, TextPack.Record deletion) {
        String logs = "log IN (SELECT id FROM log WHERE uid = ?) AND owner = ?";
        if (deletion.kind == TextPack.CHAT_DELETED) db.delete("seen", logs, new String[] { uid, deletion.owner });
        else db.delete("seen", logs + " AND message = ?",
            new String[] { uid, deletion.owner, TextPack.key(uid, deletion.cid, deletion.gid, deletion.sender) });
    }

    /** Deletions waiting for upload, oldest first. */
    List<Event> events(String uid) {
        List<Event> out = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT id, at, owner, cid, gid, sender FROM event WHERE uid = ? ORDER BY id", new String[] { uid })) {
            while (cursor.moveToNext()) {
                Event event = new Event();
                event.id = cursor.getLong(0);
                event.record = cursor.isNull(5) ? TextPack.Record.chatDeleted(cursor.getLong(1), cursor.getString(2))
                    : TextPack.Record.messageDeleted(cursor.getLong(1), cursor.getString(2), cursor.getString(3),
                        cursor.getString(4), cursor.getString(5));
                out.add(event);
            }
        }
        return out;
    }

    long seenCount(Log log) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM seen WHERE log = ?",
                new String[] { Long.toString(log.id) })) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }
}

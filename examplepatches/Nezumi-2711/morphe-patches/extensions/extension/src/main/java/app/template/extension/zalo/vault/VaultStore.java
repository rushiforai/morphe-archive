package app.template.extension.zalo.vault;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * ZVault's own SQLite database ({@code nezumi_zvault.db}, separate from every Zalo database):
 * <ul>
 *   <li>{@code queue}: media waiting for backup; survives process death.</li>
 *   <li>{@code uploaded}: media known to be in the vault (a cache; rebuildable with HEAD).</li>
 *   <li>{@code remote_miss}: media a HEAD found missing, so restores are not retried on every tap.</li>
 *   <li>{@code restored}: files ZVault wrote back from the vault, for the 200 MB LRU.</li>
 *   <li>{@code catalog}: the last listing of the bucket ({@link VaultCatalog}).</li>
 *   <li>{@code deleted}: objects the user deleted from the server, not to be uploaded again.</li>
 * </ul>
 */
final class VaultStore extends SQLiteOpenHelper {
    static final int PENDING = 0;
    static final int DOWNLOADING = 1;
    static final int READY = 2;
    static final int SKIPPED = 4;
    static final int LOST = 5;

    private static final String NAME = "nezumi_zvault.db";
    private static final int VERSION = 1;

    VaultStore(Context context) {
        super(context, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE queue (owner TEXT NOT NULL, gid TEXT NOT NULL, cid TEXT, sender TEXT,"
            + " type INTEGER NOT NULL, msg_ts INTEGER NOT NULL, enqueued INTEGER NOT NULL,"
            + " state INTEGER NOT NULL DEFAULT 0, attempts INTEGER NOT NULL DEFAULT 0,"
            + " next_try INTEGER NOT NULL DEFAULT 0, prefetched INTEGER NOT NULL DEFAULT 0,"
            + " size INTEGER NOT NULL DEFAULT -1, path TEXT, download_started INTEGER NOT NULL DEFAULT 0,"
            + " deadline_notified INTEGER NOT NULL DEFAULT 0, error TEXT, PRIMARY KEY (owner, gid))");
        db.execSQL("CREATE INDEX queue_state ON queue (state, next_try)");
        db.execSQL("CREATE TABLE uploaded (owner TEXT NOT NULL, gid TEXT NOT NULL, size INTEGER NOT NULL,"
            + " uploaded_at INTEGER NOT NULL, type INTEGER NOT NULL DEFAULT 0, path TEXT,"
            + " PRIMARY KEY (owner, gid))");
        db.execSQL("CREATE INDEX uploaded_time ON uploaded (uploaded_at)");
        db.execSQL("CREATE TABLE remote_miss (owner TEXT NOT NULL, gid TEXT NOT NULL,"
            + " checked_at INTEGER NOT NULL, PRIMARY KEY (owner, gid))");
        db.execSQL("CREATE TABLE restored (path TEXT PRIMARY KEY, owner TEXT NOT NULL, gid TEXT NOT NULL,"
            + " size INTEGER NOT NULL, restored_at INTEGER NOT NULL, last_used INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 only.
    }

    /** Tables added later. The version stays 1, so that going back to an older build still opens the database. */
    @Override
    public void onOpen(SQLiteDatabase db) {
        if (db.isReadOnly()) return;
        db.execSQL("CREATE TABLE IF NOT EXISTS catalog (object_key TEXT PRIMARY KEY, size INTEGER NOT NULL,"
            + " uploaded_at INTEGER NOT NULL, type INTEGER NOT NULL, owner TEXT, gid TEXT, name TEXT,"
            + " hidden INTEGER NOT NULL, sent_at INTEGER NOT NULL, path TEXT, searched INTEGER NOT NULL, title TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS deleted (object_key TEXT PRIMARY KEY, deleted_at INTEGER NOT NULL)");
    }

    static final class Item {
        String owner;
        String gid;
        String cid;
        String sender;
        int type;
        long msgTs;
        long enqueued;
        int state;
        int attempts;
        boolean prefetched;
        long size;
        String path;
        long downloadStarted;
        boolean deadlineNotified;
        long nextTry;

        String key() {
            return owner + '|' + gid;
        }
    }

    /** Adds {@code item} unless it is already uploaded or queued; true when it was added. */
    boolean enqueue(Item item) {
        SQLiteDatabase db = getWritableDatabase();
        if (isUploaded(item.owner, item.gid)) return false;
        ContentValues values = new ContentValues();
        values.put("owner", item.owner);
        values.put("gid", item.gid);
        values.put("cid", item.cid);
        values.put("sender", item.sender);
        values.put("type", item.type);
        values.put("msg_ts", item.msgTs);
        values.put("enqueued", item.enqueued);
        return db.insertWithOnConflict("queue", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1;
    }

    /** Every unfinished row, oldest message first. */
    List<Item> unfinished(int limit) {
        return items("state IN (0, 1, 2)", null, "msg_ts ASC", limit);
    }

    Item find(String owner, String gid) {
        List<Item> found = items("owner = ? AND gid = ?", new String[] { owner, gid }, null, 1);
        return found.isEmpty() ? null : found.get(0);
    }

    private List<Item> items(String where, String[] args, String order, int limit) {
        List<Item> out = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query("queue", null, where, args, null, null, order,
                Integer.toString(limit))) {
            while (cursor.moveToNext()) {
                Item item = new Item();
                item.owner = cursor.getString(cursor.getColumnIndexOrThrow("owner"));
                item.gid = cursor.getString(cursor.getColumnIndexOrThrow("gid"));
                item.cid = cursor.getString(cursor.getColumnIndexOrThrow("cid"));
                item.sender = cursor.getString(cursor.getColumnIndexOrThrow("sender"));
                item.type = cursor.getInt(cursor.getColumnIndexOrThrow("type"));
                item.msgTs = cursor.getLong(cursor.getColumnIndexOrThrow("msg_ts"));
                item.enqueued = cursor.getLong(cursor.getColumnIndexOrThrow("enqueued"));
                item.state = cursor.getInt(cursor.getColumnIndexOrThrow("state"));
                item.attempts = cursor.getInt(cursor.getColumnIndexOrThrow("attempts"));
                item.prefetched = cursor.getInt(cursor.getColumnIndexOrThrow("prefetched")) != 0;
                item.size = cursor.getLong(cursor.getColumnIndexOrThrow("size"));
                item.path = cursor.getString(cursor.getColumnIndexOrThrow("path"));
                item.downloadStarted = cursor.getLong(cursor.getColumnIndexOrThrow("download_started"));
                item.nextTry = cursor.getLong(cursor.getColumnIndexOrThrow("next_try"));
                item.deadlineNotified = cursor.getInt(cursor.getColumnIndexOrThrow("deadline_notified")) != 0;
                out.add(item);
            }
        }
        return out;
    }

    void setState(Item item, int state, String error) {
        ContentValues values = new ContentValues();
        values.put("state", state);
        values.put("error", error);
        update(item, values);
    }

    void markDownloading(Item item, long now) {
        ContentValues values = new ContentValues();
        values.put("state", DOWNLOADING);
        values.put("prefetched", 1);
        values.put("download_started", now);
        update(item, values);
    }

    /** Zalo downloads do not survive a process death: put items left DOWNLOADING back in the queue. */
    int abandonDownloads() {
        ContentValues values = new ContentValues();
        values.put("state", PENDING);
        values.put("next_try", 0);
        return getWritableDatabase().update("queue", values, "state = ?",
            new String[] { Integer.toString(DOWNLOADING) });
    }

    void markReady(String owner, String gid, String path, long size) {
        ContentValues values = new ContentValues();
        values.put("state", READY);
        values.put("path", path);
        values.put("size", size);
        values.put("next_try", 0);
        getWritableDatabase().update("queue", values, "owner = ? AND gid = ? AND state IN (0, 1, 2)",
            new String[] { owner, gid });
    }

    void retryLater(Item item, int state, long nextTry, String error) {
        ContentValues values = new ContentValues();
        values.put("state", state);
        values.put("attempts", item.attempts + 1);
        values.put("next_try", nextTry);
        values.put("error", error);
        update(item, values);
    }

    /** Waits without counting an attempt (e.g. no Wi-Fi yet). */
    void postpone(Item item, long nextTry) {
        ContentValues values = new ContentValues();
        values.put("next_try", nextTry);
        update(item, values);
    }

    /** "Back up now": every unfinished row is due at once, whatever its backoff, with all attempts left. */
    void retryAllNow() {
        ContentValues values = new ContentValues();
        values.put("next_try", 0);
        values.put("attempts", 0);
        getWritableDatabase().update("queue", values, "state IN (0, 1, 2)", null);
    }

    /** Puts a download Zalo no longer runs back in the queue, so that it is asked for again. */
    void requeue(Item item) {
        ContentValues values = new ContentValues();
        values.put("state", PENDING);
        values.put("next_try", 0);
        update(item, values);
    }

    /** Drops one queue row (its conversation is no longer backed up). */
    void delete(Item item) {
        getWritableDatabase().delete("queue", "owner = ? AND gid = ?", new String[] { item.owner, item.gid });
    }

    /** Drops every unfinished queue row of a conversation; uploaded media stays in the vault. */
    int deleteUnfinished(String owner) {
        return getWritableDatabase().delete("queue", "owner = ? AND state IN (0, 1, 2)", new String[] { owner });
    }

    void markDeadlineNotified(Item item) {
        ContentValues values = new ContentValues();
        values.put("deadline_notified", 1);
        update(item, values);
    }

    private void update(Item item, ContentValues values) {
        getWritableDatabase().update("queue", values, "owner = ? AND gid = ?", new String[] { item.owner, item.gid });
    }

    void markUploaded(String owner, String gid, long size, int type, String path, long now) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("owner", owner);
            values.put("gid", gid);
            values.put("size", size);
            values.put("uploaded_at", now);
            values.put("type", type);
            values.put("path", path);
            db.insertWithOnConflict("uploaded", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            db.delete("queue", "owner = ? AND gid = ?", new String[] { owner, gid });
            db.delete("remote_miss", "owner = ? AND gid = ?", new String[] { owner, gid });
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    boolean isUploaded(String owner, String gid) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT 1 FROM uploaded WHERE owner = ? AND gid = ? LIMIT 1", new String[] { owner, gid })) {
            return cursor.moveToFirst();
        }
    }

    /** Millis of the last HEAD miss, or 0. */
    long remoteMissAt(String owner, String gid) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT checked_at FROM remote_miss WHERE owner = ? AND gid = ?", new String[] { owner, gid })) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }

    void markRemoteMiss(String owner, String gid, long now) {
        ContentValues values = new ContentValues();
        values.put("owner", owner);
        values.put("gid", gid);
        values.put("checked_at", now);
        getWritableDatabase().insertWithOnConflict("remote_miss", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    long uploadedCount() {
        return count("SELECT COUNT(*) FROM uploaded");
    }

    long uploadedBytes() {
        return count("SELECT COALESCE(SUM(size), 0) FROM uploaded");
    }

    long lostCount() {
        return count("SELECT COUNT(*) FROM queue WHERE state = 5");
    }

    long skippedCount() {
        return count("SELECT COUNT(*) FROM queue WHERE state = 4");
    }

    private long count(String sql) {
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }

    // ==================== bucket listing ====================

    List<VaultEntry> objects() {
        List<VaultEntry> out = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT object_key, size, uploaded_at, type, owner, gid,"
                + " name, hidden, sent_at, path, searched, title FROM catalog", null)) {
            while (cursor.moveToNext()) {
                VaultEntry entry = new VaultEntry();
                entry.key = cursor.getString(0);
                entry.size = cursor.getLong(1);
                entry.uploadedAt = cursor.getLong(2);
                entry.type = cursor.getInt(3);
                entry.owner = cursor.getString(4);
                entry.gid = cursor.getString(5);
                entry.name = cursor.getString(6);
                entry.hidden = cursor.getInt(7) != 0;
                entry.sentAt = cursor.getLong(8);
                entry.path = cursor.getString(9);
                entry.searched = cursor.getInt(10) != 0;
                entry.title = cursor.getString(11);
                out.add(entry);
            }
        }
        return out;
    }

    void replaceObjects(List<VaultEntry> entries) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("catalog", null, null);
            for (VaultEntry entry : entries) db.insertOrThrow("catalog", null, values(entry));
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    void updateObject(VaultEntry entry) {
        getWritableDatabase().update("catalog", values(entry), "object_key = ?", new String[] { entry.key });
    }

    private static ContentValues values(VaultEntry entry) {
        ContentValues values = new ContentValues();
        values.put("object_key", entry.key);
        values.put("size", entry.size);
        values.put("uploaded_at", entry.uploadedAt);
        values.put("type", entry.type);
        values.put("owner", entry.owner);
        values.put("gid", entry.gid);
        values.put("name", entry.name);
        values.put("hidden", entry.hidden ? 1 : 0);
        values.put("sent_at", entry.sentAt);
        values.put("path", entry.path);
        values.put("searched", entry.searched ? 1 : 0);
        values.put("title", entry.title);
        return values;
    }

    /** The object is gone from the server for good: forgets it, and never uploads it again. */
    void markDeleted(VaultEntry entry, long now) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("object_key", entry.key);
            values.put("deleted_at", now);
            db.insertWithOnConflict("deleted", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            db.delete("catalog", "object_key = ?", new String[] { entry.key });
            if (entry.owner != null) {
                db.delete("uploaded", "owner = ? AND gid = ?", new String[] { entry.owner, entry.gid });
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    boolean isDeleted(String objectKey) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT 1 FROM deleted WHERE object_key = ?",
                new String[] { objectKey })) {
            return cursor.moveToFirst();
        }
    }

    static final class Uploaded {
        String owner;
        String gid;
        long size;
        long uploadedAt;
        int type;
        String path;
    }

    List<Uploaded> recentUploaded(int limit) {
        List<Uploaded> out = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT owner, gid, size, uploaded_at, type, path FROM uploaded ORDER BY uploaded_at DESC LIMIT "
                    + limit, null)) {
            while (cursor.moveToNext()) {
                Uploaded row = new Uploaded();
                row.owner = cursor.getString(0);
                row.gid = cursor.getString(1);
                row.size = cursor.getLong(2);
                row.uploadedAt = cursor.getLong(3);
                row.type = cursor.getInt(4);
                row.path = cursor.getString(5);
                out.add(row);
            }
        }
        return out;
    }

    static final class Restored {
        String path;
        String owner;
        String gid;
        long size;
        long lastUsed;
    }

    void markRestored(String path, String owner, String gid, long size, long now) {
        ContentValues values = new ContentValues();
        values.put("path", path);
        values.put("owner", owner);
        values.put("gid", gid);
        values.put("size", size);
        values.put("restored_at", now);
        values.put("last_used", now);
        getWritableDatabase().insertWithOnConflict("restored", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    List<Restored> restored() {
        List<Restored> out = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT path, owner, gid, size, last_used FROM restored ORDER BY last_used ASC", null)) {
            while (cursor.moveToNext()) {
                Restored row = new Restored();
                row.path = cursor.getString(0);
                row.owner = cursor.getString(1);
                row.gid = cursor.getString(2);
                row.size = cursor.getLong(3);
                row.lastUsed = cursor.getLong(4);
                out.add(row);
            }
        }
        return out;
    }

    void touchRestored(String owner, String gid, long lastUsed) {
        ContentValues values = new ContentValues();
        values.put("last_used", lastUsed);
        getWritableDatabase().update("restored", values, "owner = ? AND gid = ? AND last_used < ?",
            new String[] { owner, gid, Long.toString(lastUsed) });
    }

    void forgetRestored(String path) {
        getWritableDatabase().delete("restored", "path = ?", new String[] { path });
    }

    /** Drops finished bookkeeping older than {@code before}: skipped/lost queue rows and HEAD misses. */
    void prune(long before) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("queue", "state IN (4, 5) AND enqueued < ?", new String[] { Long.toString(before) });
        db.delete("remote_miss", "checked_at < ?", new String[] { Long.toString(before) });
    }
}

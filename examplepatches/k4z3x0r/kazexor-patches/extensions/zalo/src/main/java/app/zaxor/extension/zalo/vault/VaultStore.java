/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * ZVault's own SQLite database ({@code zaxor_zvault.db}, separate from every Zalo database):
 * <ul>
 *   <li>{@code queue}: media waiting for backup; survives process death.</li>
 *   <li>{@code uploaded}: media known to be in the vault (a cache; rebuildable with HEAD).</li>
 *   <li>{@code remote_miss}: media a HEAD found missing, so restores are not retried on every tap.</li>
 *   <li>{@code restored}: files ZVault wrote back from the vault, for the 200 MB LRU.</li>
 * </ul>
 */
final class VaultStore extends SQLiteOpenHelper {
    static final int PENDING = 0;
    static final int DOWNLOADING = 1;
    static final int READY = 2;
    static final int SKIPPED = 4;
    static final int LOST = 5;

    private static final String NAME = "zaxor_zvault.db";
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

        String key() {
            return owner + '|' + gid;
        }
    }

    void enqueue(Item item) {
        SQLiteDatabase db = getWritableDatabase();
        if (isUploaded(item.owner, item.gid)) return;
        ContentValues values = new ContentValues();
        values.put("owner", item.owner);
        values.put("gid", item.gid);
        values.put("cid", item.cid);
        values.put("sender", item.sender);
        values.put("type", item.type);
        values.put("msg_ts", item.msgTs);
        values.put("enqueued", item.enqueued);
        db.insertWithOnConflict("queue", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /** Pending, downloading and ready rows whose retry time has come, oldest message first. */
    List<Item> due(long now, int limit) {
        return items("state IN (0, 1, 2) AND next_try <= ?", new String[] { Long.toString(now) },
            "msg_ts ASC", limit);
    }

    /** Every unfinished row, for deadline notifications. */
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

    long pendingCount() {
        return count("SELECT COUNT(*) FROM queue WHERE state IN (0, 1, 2)");
    }

    long lostCount() {
        return count("SELECT COUNT(*) FROM queue WHERE state = 5");
    }

    private long count(String sql) {
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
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

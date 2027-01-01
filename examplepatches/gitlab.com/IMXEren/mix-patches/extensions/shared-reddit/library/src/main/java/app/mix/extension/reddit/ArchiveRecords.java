/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.reddit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import org.json.JSONObject;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Reuses raw archive records when the same IDs occur in different requests. */
public final class ArchiveRecords {
    private static final int MAX_RECORD_CHARS = 16 * 1024;
    private static final int MAX_RECORDS = 1000;
    private static final long HIT_TTL = TimeUnit.HOURS.toMillis(1);
    private static final long MISS_TTL = TimeUnit.MINUTES.toMillis(10);
    private static volatile Store store;

    private ArchiveRecords() {}

    static synchronized void initialize(Context context) {
        if (store == null) store = new Store(context);
    }

    /** A present null value is a cached miss. An absent key still needs a lookup. */
    public static Map<String, JSONObject> get(String kind, Collection<String> ids) {
        Map<String, JSONObject> result = new HashMap<>();
        Store current = store;
        if (current == null || ids.isEmpty()) return result;
        StringBuilder where = new StringBuilder("kind=? AND expires>? AND id IN (");
        String[] args = new String[ids.size() + 2];
        args[0] = kind;
        args[1] = Long.toString(System.currentTimeMillis());
        int i = 2;
        for (String id : ids) {
            if (i > 2) where.append(',');
            where.append('?');
            args[i++] = id;
        }
        where.append(')');
        try (Cursor rows = current.getReadableDatabase().query("records", new String[]{"id", "data"},
                where.toString(), args, null, null, null)) {
            while (rows.moveToNext()) {
                result.put(rows.getString(0), rows.isNull(1) ? null : new JSONObject(rows.getString(1)));
            }
        } catch (Exception error) {
            Log.w("MixArchive", "Archive record cache read failed: " + error.getClass().getSimpleName());
        }
        return result;
    }

    /** Writes a successful batch in one transaction and bounds storage across all record types. */
    public static void put(String kind, Map<String, JSONObject> records) {
        Store current = store;
        if (current == null || records.isEmpty()) return;
        try {
            SQLiteDatabase db = current.getWritableDatabase();
            db.beginTransaction();
            try {
                long now = System.currentTimeMillis();
                for (Map.Entry<String, JSONObject> entry : records.entrySet()) {
                    JSONObject value = entry.getValue();
                    String json = value == null ? null : value.toString();
                    if (json != null && json.length() > MAX_RECORD_CHARS) continue;
                    ContentValues row = new ContentValues(4);
                    row.put("kind", kind);
                    row.put("id", entry.getKey());
                    row.put("expires", now + (value == null ? MISS_TTL : HIT_TTL));
                    row.put("data", json);
                    db.insertWithOnConflict("records", null, row, SQLiteDatabase.CONFLICT_REPLACE);
                }
                db.delete("records", "expires<=?", new String[]{Long.toString(now)});
                db.execSQL("DELETE FROM records WHERE rowid IN (SELECT rowid FROM records "
                        + "ORDER BY expires DESC, rowid DESC LIMIT -1 OFFSET " + MAX_RECORDS + ")");
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (RuntimeException error) {
            Log.w("MixArchive", "Archive record cache write failed: " + error.getClass().getSimpleName());
        }
    }

    private static final class Store extends SQLiteOpenHelper {
        Store(Context context) {
            super(context, "mix_archive_records.db", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE records (kind TEXT NOT NULL, id TEXT NOT NULL, "
                    + "expires INTEGER NOT NULL, data TEXT, PRIMARY KEY(kind,id))");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int from, int to) {
            db.execSQL("DROP TABLE records");
            onCreate(db);
        }
    }
}

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Process;
import app.vibegram.extension.settings.VibeGramLog;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bounded local SQLite store for message IDs marked as deleted by Anti-Delete.
 * Uses a dedicated database (vibegram_antidelete.db) so Telegram's cache4.db
 * is never modified or corrupted.
 */
final class VibeGramAntiDeleteStore {
    private static final String DB_NAME = "vibegram_antidelete.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "deleted_messages";
    private static final int MAX_ENTRIES = 5000;

    private static final Map<String, Long> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Long>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
                    return size() > MAX_ENTRIES;
                }
            }
    );

    private static volatile DbHelper dbHelper;
    private static volatile boolean loaded;

    private VibeGramAntiDeleteStore() {
    }

    static synchronized void init(Context context) {
        if (context == null || Process.isIsolated()) {
            return;
        }
        if (dbHelper == null) {
            Context appCtx = context.getApplicationContext();
            dbHelper = new DbHelper(appCtx != null ? appCtx : context);
        }
        if (!loaded) {
            loaded = true;
            loadCache();
        }
    }

    private static void loadCache() {
        DbHelper helper = dbHelper;
        if (helper == null) {
            return;
        }
        Cursor cursor = null;
        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT channel_id, msg_id, deleted_at FROM " + TABLE
                            + " ORDER BY deleted_at DESC LIMIT " + MAX_ENTRIES,
                    null
            );
            while (cursor.moveToNext()) {
                long channelId = cursor.getLong(0);
                int msgId = cursor.getInt(1);
                long ts = cursor.getLong(2);
                CACHE.put(makeKey(channelId, msgId), ts);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.loadCache", t);
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable t) {
                    VibeGramLog.warn("antidelete.loadCache.close", t);
                }
            }
        }
    }

    static void recordDeleted(long channelId, List<Integer> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (int i = 0; i < msgIds.size(); i++) {
            Integer idObj = msgIds.get(i);
            if (idObj == null) {
                continue;
            }
            int msgId = idObj.intValue();
            if (msgId <= 0) {
                continue;
            }
            CACHE.put(makeKey(channelId, msgId), now);
        }
        DbHelper helper = dbHelper;
        if (helper == null) {
            return;
        }
        SQLiteDatabase db = null;
        try {
            db = helper.getWritableDatabase();
            db.beginTransaction();
            ContentValues cv = new ContentValues(3);
            for (int i = 0; i < msgIds.size(); i++) {
                Integer idObj = msgIds.get(i);
                if (idObj == null) {
                    continue;
                }
                int msgId = idObj.intValue();
                if (msgId <= 0) {
                    continue;
                }
                cv.put("channel_id", channelId);
                cv.put("msg_id", msgId);
                cv.put("deleted_at", now);
                db.insertWithOnConflict(TABLE, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.execSQL(
                    "DELETE FROM " + TABLE + " WHERE rowid NOT IN ("
                            + "SELECT rowid FROM " + TABLE + " ORDER BY deleted_at DESC LIMIT "
                            + MAX_ENTRIES + ")"
            );
            db.setTransactionSuccessful();
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.recordDeleted", t);
        } finally {
            if (db != null) {
                try {
                    if (db.inTransaction()) {
                        db.endTransaction();
                    }
                } catch (Throwable t) {
                    VibeGramLog.warn("antidelete.recordDeleted.endTx", t);
                }
            }
        }
    }

    static boolean isDeleted(long channelId, int msgId) {
        if (msgId <= 0) {
            return false;
        }
        return CACHE.containsKey(makeKey(channelId, msgId));
    }

    static void removeDeleted(long channelId, List<Integer> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        StringBuilder placeholders = new StringBuilder();
        int validCount = 0;
        for (int i = 0; i < msgIds.size(); i++) {
            Integer idObj = msgIds.get(i);
            if (idObj == null || idObj.intValue() <= 0) {
                continue;
            }
            CACHE.remove(makeKey(channelId, idObj.intValue()));
            if (validCount > 0) {
                placeholders.append(',');
            }
            placeholders.append('?');
            validCount++;
        }
        if (validCount == 0 || Process.isIsolated()) {
            return;
        }
        DbHelper helper = dbHelper;
        if (helper == null) {
            return;
        }
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            String[] args = new String[validCount + 1];
            args[0] = String.valueOf(channelId);
            int argIdx = 1;
            for (int i = 0; i < msgIds.size(); i++) {
                Integer idObj = msgIds.get(i);
                if (idObj != null && idObj.intValue() > 0) {
                    args[argIdx++] = String.valueOf(idObj.intValue());
                }
            }
            db.execSQL(
                    "DELETE FROM " + TABLE + " WHERE channel_id=? AND msg_id IN ("
                            + placeholders + ")",
                    args
            );
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.removeDeleted", t);
        }
    }

    static int getCount() {
        return CACHE.size();
    }

    static void clearAll(Context context) {
        CACHE.clear();
        if (Process.isIsolated()) {
            return;
        }
        if (dbHelper == null && context != null) {
            init(context);
        }
        DbHelper helper = dbHelper;
        if (helper == null) {
            return;
        }
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            db.delete(TABLE, null, null);
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.clearAll", t);
        }
    }

    private static String makeKey(long channelId, int msgId) {
        return channelId + ":" + msgId;
    }

    private static final class DbHelper extends SQLiteOpenHelper {
        DbHelper(Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS " + TABLE + " ("
                            + "channel_id INTEGER NOT NULL, "
                            + "msg_id INTEGER NOT NULL, "
                            + "deleted_at INTEGER NOT NULL, "
                            + "PRIMARY KEY (channel_id, msg_id))"
            );
            db.execSQL(
                    "CREATE INDEX IF NOT EXISTS idx_deleted_at ON " + TABLE + " (deleted_at)"
            );
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            onCreate(db);
        }
    }
}

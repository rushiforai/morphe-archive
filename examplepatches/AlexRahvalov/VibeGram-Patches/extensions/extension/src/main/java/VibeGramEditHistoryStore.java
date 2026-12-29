import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Process;
import app.vibegram.extension.settings.VibeGramLog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bounded local SQLite store for message edit snapshots (vibegram_edithistory.db).
 * Separate from Telegram's cache4.db so the host database is never modified.
 */
final class VibeGramEditHistoryStore {
    private static final String DB_NAME = "vibegram_edithistory.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "message_edits";
    private static final int MAX_ROWS = 5000;

    static final class EditEntry {
        final long channelId;
        final int msgId;
        final String text;
        final long editedAt;

        EditEntry(long channelId, int msgId, String text, long editedAt) {
            this.channelId = channelId;
            this.msgId = msgId;
            this.text = text;
            this.editedAt = editedAt;
        }
    }

    static final class EditedMessageSummary {
        final long channelId;
        final int msgId;
        final String latestText;
        final int versionCount;
        final long lastEditedAt;

        EditedMessageSummary(
                long channelId,
                int msgId,
                String latestText,
                int versionCount,
                long lastEditedAt
        ) {
            this.channelId = channelId;
            this.msgId = msgId;
            this.latestText = latestText;
            this.versionCount = versionCount;
            this.lastEditedAt = lastEditedAt;
        }
    }

    private static final Map<String, String> LAST_TEXT_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(512, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > 2000;
                }
            }
    );

    private static final Map<String, Integer> VERSION_COUNT_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Integer>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > MAX_ROWS;
                }
            }
    );

    private static volatile DbHelper dbHelper;
    private static volatile boolean loaded;

    private VibeGramEditHistoryStore() {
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
                    "SELECT channel_id, msg_id, COUNT(*), MAX(edited_at) FROM " + TABLE
                            + " GROUP BY channel_id, msg_id HAVING COUNT(*) >= 2"
                            + " ORDER BY MAX(edited_at) DESC LIMIT " + MAX_ROWS,
                    null
            );
            while (cursor.moveToNext()) {
                String key = makeKey(cursor.getLong(0), cursor.getInt(1));
                VERSION_COUNT_CACHE.put(key, cursor.getInt(2));
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.loadCache", t);
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable t) {
                    VibeGramLog.warn("edithistory.loadCache.close", t);
                }
            }
        }
    }

    static void recordSnapshot(long channelId, int msgId, String text, long timestampMs) {
        if (msgId <= 0 || text == null || text.length() == 0) {
            return;
        }
        String key = makeKey(channelId, msgId);
        String prev = LAST_TEXT_CACHE.get(key);
        if (text.equals(prev)) {
            return;
        }
        LAST_TEXT_CACHE.put(key, text);

        DbHelper helper = dbHelper;
        if (helper == null || Process.isIsolated()) {
            return;
        }
        long effectiveTs = timestampMs > 0L ? timestampMs : System.currentTimeMillis();
        Cursor cursor = null;
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            String lastStored = null;
            int count = 0;
            boolean alreadyRecorded = false;
            cursor = db.rawQuery(
                    "SELECT text, edited_at FROM " + TABLE + " WHERE channel_id=? AND msg_id=?"
                            + " ORDER BY edited_at ASC, id ASC",
                    new String[] { String.valueOf(channelId), String.valueOf(msgId) }
            );
            while (cursor.moveToNext()) {
                String rowText = cursor.getString(0);
                long rowTs = cursor.getLong(1);
                if (text.equals(rowText) && rowTs == effectiveTs) {
                    alreadyRecorded = true;
                }
                lastStored = rowText;
                count++;
            }
            cursor.close();
            cursor = null;

            if (alreadyRecorded || text.equals(lastStored)) {
                if (count >= 2) {
                    VERSION_COUNT_CACHE.put(key, count);
                }
                return;
            }

            ContentValues cv = new ContentValues(4);
            cv.put("channel_id", channelId);
            cv.put("msg_id", msgId);
            cv.put("text", text);
            cv.put("edited_at", effectiveTs);
            db.insert(TABLE, null, cv);

            int newCount = count + 1;
            if (newCount >= 2) {
                VERSION_COUNT_CACHE.put(key, newCount);
            }

            if (newCount == 2 || (newCount % 25 == 0)) {
                db.execSQL(
                        "DELETE FROM " + TABLE + " WHERE id NOT IN ("
                                + "SELECT id FROM " + TABLE + " ORDER BY id DESC LIMIT "
                                + MAX_ROWS + ")"
                );
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.recordSnapshot", t);
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable t) {
                    VibeGramLog.warn("edithistory.recordSnapshot.close", t);
                }
            }
        }
    }

    static boolean hasHistory(long channelId, int msgId) {
        if (msgId <= 0) {
            return false;
        }
        Integer count = VERSION_COUNT_CACHE.get(makeKey(channelId, msgId));
        return count != null && count.intValue() >= 2;
    }

    static int getEditedMessageCount() {
        return VERSION_COUNT_CACHE.size();
    }

    static List<EditedMessageSummary> getRecentEditedMessages(int limit) {
        List<EditedMessageSummary> result = new ArrayList<EditedMessageSummary>();
        DbHelper helper = dbHelper;
        if (helper == null || Process.isIsolated()) {
            return result;
        }
        Cursor cursor = null;
        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT channel_id, msg_id, COUNT(*) AS cnt, MAX(edited_at) AS last_ts,"
                            + " (SELECT t2.text FROM " + TABLE + " t2"
                            + "  WHERE t2.channel_id = t1.channel_id AND t2.msg_id = t1.msg_id"
                            + "  ORDER BY t2.id DESC LIMIT 1) AS latest_text"
                            + " FROM " + TABLE + " t1"
                            + " GROUP BY channel_id, msg_id HAVING cnt >= 2"
                            + " ORDER BY last_ts DESC LIMIT " + limit,
                    null
            );
            while (cursor.moveToNext()) {
                result.add(new EditedMessageSummary(
                        cursor.getLong(0),
                        cursor.getInt(1),
                        cursor.getString(4),
                        cursor.getInt(2),
                        cursor.getLong(3)
                ));
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.getRecent", t);
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable t) {
                    VibeGramLog.warn("edithistory.getRecent.close", t);
                }
            }
        }
        return result;
    }

    static List<EditEntry> getVersions(long channelId, int msgId) {
        List<EditEntry> result = new ArrayList<EditEntry>();
        DbHelper helper = dbHelper;
        if (helper == null || Process.isIsolated()) {
            return result;
        }
        Cursor cursor = null;
        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT text, edited_at FROM " + TABLE
                            + " WHERE channel_id=? AND msg_id=? ORDER BY edited_at ASC, id ASC",
                    new String[] { String.valueOf(channelId), String.valueOf(msgId) }
            );
            String prevText = null;
            long prevTs = -1L;
            while (cursor.moveToNext()) {
                String rowText = cursor.getString(0);
                long rowTs = cursor.getLong(1);
                if (rowText != null && rowText.equals(prevText) && rowTs == prevTs) {
                    continue;
                }
                prevText = rowText;
                prevTs = rowTs;
                result.add(new EditEntry(channelId, msgId, rowText, rowTs));
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.getVersions", t);
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable t) {
                    VibeGramLog.warn("edithistory.getVersions.close", t);
                }
            }
        }
        return result;
    }

    static void clearAll(Context context) {
        LAST_TEXT_CACHE.clear();
        VERSION_COUNT_CACHE.clear();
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
            VibeGramLog.warn("edithistory.clearAll", t);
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
                            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                            + "channel_id INTEGER NOT NULL, "
                            + "msg_id INTEGER NOT NULL, "
                            + "text TEXT NOT NULL, "
                            + "edited_at INTEGER NOT NULL)"
            );
            db.execSQL(
                    "CREATE INDEX IF NOT EXISTS idx_edit_msg ON " + TABLE
                            + " (channel_id, msg_id)"
            );
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            onCreate(db);
        }
    }
}

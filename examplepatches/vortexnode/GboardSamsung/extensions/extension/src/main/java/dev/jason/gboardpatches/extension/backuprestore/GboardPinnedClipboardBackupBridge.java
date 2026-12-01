package dev.jason.gboardpatches.extension.backuprestore;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Bridges Gboard's pinned text clipboard items (gboard_clipboard.db) with
 * GboardPatchesBackupManager, supporting both Merge (keep existing pinned items)
 * and Replace restore modes.
 */
public final class GboardPinnedClipboardBackupBridge {
    private static final String TAG = "GboardPatches";
    public static final String MIRROR_PREF_FILE = "gboard_pinned_clipboard_backup_mirror";
    static final String DB_NAME = "gboard_clipboard.db";
    private static final int PINNED_FLAG_MASK = 1;

    private GboardPinnedClipboardBackupBridge() {
    }

    public static final class PinnedItem {
        public final String text;
        public final long timestamp;
        public final int itemType;

        public PinnedItem(String text, long timestamp, int itemType) {
            this.text = text == null ? "" : text;
            this.timestamp = timestamp;
            this.itemType = itemType <= 0 ? PINNED_FLAG_MASK : itemType;
        }
    }

    public static void snapshotToMirror(Context context, SharedPreferences targetMirror) {
        if (context == null || targetMirror == null) {
            return;
        }
        try {
            List<PinnedItem> items = readPinnedItems(context);
            SharedPreferences.Editor editor = targetMirror.edit().clear();
            int index = 0;
            for (PinnedItem item : items) {
                index++;
                editor.putString(displayKey(item, index), encodeItem(item));
            }
            editor.commit();
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to snapshot pinned clipboard items", failure);
        }
    }

    public static boolean restoreFromMirror(Context context) {
        return restoreFromMirror(context, true);
    }

    public static boolean restoreFromMirror(Context context, boolean merge) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences mirror = GboardPatchesSettings.openPreferences(context, MIRROR_PREF_FILE);
            if (mirror == null) {
                return false;
            }
            Map<String, ?> all = mirror.getAll();
            List<PinnedItem> incoming = new ArrayList<>(all.size());
            for (Object raw : all.values()) {
                if (raw instanceof String json) {
                    PinnedItem item = decodeItem(json);
                    if (item != null && !item.text.isEmpty()) {
                        incoming.add(item);
                    }
                }
            }
            if (incoming.isEmpty() && merge) {
                return true;
            }
            List<File> dbFiles = resolveExistingDatabaseFiles(context);
            if (dbFiles.isEmpty()) {
                return true;
            }
            for (File dbFile : dbFiles) {
                writePinnedItems(dbFile, incoming, merge);
            }
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to restore pinned clipboard items", failure);
            return false;
        }
    }

    private static List<PinnedItem> readPinnedItems(Context context) {
        LinkedHashMap<String, PinnedItem> deduped = new LinkedHashMap<>();
        for (File dbFile : resolveExistingDatabaseFiles(context)) {
            readDatabase(dbFile, deduped);
        }
        return new ArrayList<>(deduped.values());
    }

    private static void readDatabase(File dbFile, Map<String, PinnedItem> out) {
        if (dbFile == null || !dbFile.isFile() || dbFile.length() == 0L) {
            return;
        }
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            int flags = dbFile.canWrite()
                    ? SQLiteDatabase.OPEN_READWRITE
                    : SQLiteDatabase.OPEN_READONLY;
            db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, flags);
            TableSchema schema = discoverTableSchema(db);
            if (schema == null) {
                return;
            }
            String uriFilter = schema.uriCol != null
                    ? " AND (" + schema.uriCol + " IS NULL OR " + schema.uriCol + " = '')"
                    : "";
            String sql = "SELECT " + schema.textCol
                    + ", " + (schema.timestampCol != null ? schema.timestampCol : "0")
                    + ", " + schema.itemTypeCol
                    + " FROM " + schema.tableName
                    + " WHERE (" + schema.itemTypeCol + " & 1) != 0"
                    + " AND " + schema.textCol + " IS NOT NULL"
                    + " AND " + schema.textCol + " != ''"
                    + uriFilter
                    + (schema.timestampCol != null ? " ORDER BY " + schema.timestampCol + " DESC" : "");
            cursor = db.rawQuery(sql, null);
            while (cursor.moveToNext()) {
                String text = cursor.isNull(0) ? "" : cursor.getString(0);
                long ts = cursor.isNull(1) ? 0L : cursor.getLong(1);
                int type = cursor.isNull(2) ? PINNED_FLAG_MASK : cursor.getInt(2);
                if (!text.isEmpty()) {
                    out.putIfAbsent(text, new PinnedItem(text, ts, type));
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Could not read gboard_clipboard.db at " + dbFile.getPath(), failure);
        } finally {
            closeQuietly(cursor);
            closeQuietly(db);
        }
    }

    private static void writePinnedItems(File dbFile, List<PinnedItem> incoming, boolean merge) {
        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READWRITE);
            TableSchema schema = discoverTableSchema(db);
            if (schema == null) {
                return;
            }
            Set<String> existingTexts = new HashSet<>();
            if (merge) {
                Cursor c = null;
                try {
                    c = db.rawQuery("SELECT " + schema.textCol + " FROM " + schema.tableName
                            + " WHERE (" + schema.itemTypeCol + " & 1) != 0 AND " + schema.textCol + " IS NOT NULL",
                            null);
                    while (c.moveToNext()) {
                        String t = c.getString(0);
                        if (t != null) {
                            existingTexts.add(t);
                        }
                    }
                } finally {
                    closeQuietly(c);
                }
            }
            db.beginTransaction();
            try {
                if (!merge) {
                    String uriFilter = schema.uriCol != null
                            ? " AND (" + schema.uriCol + " IS NULL OR " + schema.uriCol + " = '')"
                            : "";
                    db.delete(schema.tableName,
                            "(" + schema.itemTypeCol + " & 1) != 0 AND " + schema.textCol + " IS NOT NULL" + uriFilter,
                            null);
                }
                long now = System.currentTimeMillis();
                for (PinnedItem item : incoming) {
                    if (merge && existingTexts.contains(item.text)) {
                        continue;
                    }
                    ContentValues cv = new ContentValues();
                    cv.put(schema.textCol, item.text);
                    cv.put(schema.itemTypeCol, item.itemType | PINNED_FLAG_MASK);
                    if (schema.timestampCol != null) {
                        cv.put(schema.timestampCol, item.timestamp > 0L ? item.timestamp : now);
                    }
                    if (schema.entityTypeCol != null) {
                        cv.put(schema.entityTypeCol, 0);
                    }
                    db.insert(schema.tableName, null, cv);
                    existingTexts.add(item.text);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Could not write gboard_clipboard.db at " + dbFile.getPath(), failure);
        } finally {
            closeQuietly(db);
        }
    }

    private static final class TableSchema {
        final String tableName;
        final String textCol;
        final String timestampCol;
        final String itemTypeCol;
        final String entityTypeCol;
        final String uriCol;

        TableSchema(String tableName, String textCol, String timestampCol,
                String itemTypeCol, String entityTypeCol, String uriCol) {
            this.tableName = tableName;
            this.textCol = textCol;
            this.timestampCol = timestampCol;
            this.itemTypeCol = itemTypeCol;
            this.entityTypeCol = entityTypeCol;
            this.uriCol = uriCol;
        }
    }

    private static TableSchema discoverTableSchema(SQLiteDatabase db) {
        Cursor tables = null;
        try {
            tables = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_%'",
                    null);
            while (tables.moveToNext()) {
                String table = tables.getString(0);
                if (table == null || table.isEmpty()) {
                    continue;
                }
                TableSchema candidate = inspectColumns(db, table);
                if (candidate != null) {
                    return candidate;
                }
            }
        } finally {
            closeQuietly(tables);
        }
        return null;
    }

    private static TableSchema inspectColumns(SQLiteDatabase db, String table) {
        Cursor cols = null;
        try {
            cols = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            String textCol = null;
            String tsCol = null;
            String itemTypeCol = null;
            String entityTypeCol = null;
            String uriCol = null;
            while (cols.moveToNext()) {
                String name = cols.getString(1);
                if (name == null) continue;
                String lower = name.toLowerCase(Locale.ROOT);
                if ("text".equals(lower)) textCol = name;
                else if ("timestamp".equals(lower)) tsCol = name;
                else if ("item_type".equals(lower)) itemTypeCol = name;
                else if ("entity_type".equals(lower)) entityTypeCol = name;
                else if ("uri".equals(lower)) uriCol = name;
            }
            if (textCol != null && itemTypeCol != null) {
                return new TableSchema(table, textCol, tsCol, itemTypeCol, entityTypeCol, uriCol);
            }
        } finally {
            closeQuietly(cols);
        }
        return null;
    }

    private static List<File> resolveExistingDatabaseFiles(Context context) {
        List<File> files = new ArrayList<>(2);
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                Context deCtx = base.createDeviceProtectedStorageContext();
                if (deCtx != null) {
                    File deDb = deCtx.getDatabasePath(DB_NAME);
                    if (deDb != null && deDb.isFile() && deDb.length() > 0L) {
                        files.add(deDb);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        File ceDb = base.getDatabasePath(DB_NAME);
        if (ceDb != null && ceDb.isFile() && ceDb.length() > 0L) {
            boolean duplicate = !files.isEmpty() && files.get(0).getPath().equals(ceDb.getPath());
            if (!duplicate) {
                files.add(ceDb);
            }
        }
        return files;
    }

    private static void closeQuietly(Cursor c) {
        if (c != null) {
            try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void closeQuietly(SQLiteDatabase db) {
        if (db != null) {
            try { db.close(); } catch (Throwable ignored) {}
        }
    }

    public static String displayKey(PinnedItem item, int index) {
        String single = item.text.replace('\n', ' ').trim();
        if (single.length() > 48) {
            single = single.substring(0, 47) + "…";
        }
        return "#" + index + " " + single;
    }

    public static String encodeItem(PinnedItem item) {
        try {
            return new JSONObject()
                    .put("t", item.text)
                    .put("ts", item.timestamp)
                    .put("ty", item.itemType)
                    .toString();
        } catch (Throwable ignored) {
            return "{}";
        }
    }

    public static PinnedItem decodeItem(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            JSONObject obj = new JSONObject(json);
            String text = obj.optString("t", "");
            if (text.isEmpty()) {
                return null;
            }
            return new PinnedItem(text, obj.optLong("ts", 0L), obj.optInt("ty", PINNED_FLAG_MASK));
        } catch (Throwable ignored) {
            return null;
        }
    }
}

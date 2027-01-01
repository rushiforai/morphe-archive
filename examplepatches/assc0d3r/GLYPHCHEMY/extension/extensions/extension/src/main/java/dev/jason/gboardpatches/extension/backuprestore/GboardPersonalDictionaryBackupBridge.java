package dev.jason.gboardpatches.extension.backuprestore;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.provider.UserDictionary;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Bridges Gboard's stock Personal Dictionary SQLite database (PersonalDictionary.db)
 * and Android's UserDictionary with GboardPatchesBackupManager so personal words and shortcuts
 * are included in full backup and selectively restorable with diff preview.
 */
public final class GboardPersonalDictionaryBackupBridge {
    private static final String TAG = "GboardPatches";
    public static final String MIRROR_PREF_FILE = "gboard_personal_dictionary_backup_mirror";
    static final String DB_NAME = "PersonalDictionary.db";
    private static final String TABLE_ENTRY = "entry";
    private static final String CREATE_ENTRY_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS entry(_id INTEGER PRIMARY KEY, word TEXT, shortcut TEXT, locale TEXT)";
    private static final String ACTION_PERSONAL_DICT_UPDATE =
            "com.google.android.inputmethod.latin.PERSONAL_DICTIONARY_UPDATE";

    private GboardPersonalDictionaryBackupBridge() {
    }

    public static final class DictionaryEntry {
        public final String word;
        public final String shortcut;
        public final String locale;

        public DictionaryEntry(String word, String shortcut, String locale) {
            this.word = word == null ? "" : word;
            this.shortcut = shortcut == null ? "" : shortcut;
            this.locale = locale == null ? "" : locale;
        }
    }

    /**
     * Reads Gboard's stock PersonalDictionary.db (and system UserDictionary if available)
     * directly into the exact SharedPreferences mirror instance used by BackupManager.
     */
    public static void snapshotToMirror(Context context, SharedPreferences targetMirror) {
        if (context == null || targetMirror == null) {
            return;
        }
        try {
            List<DictionaryEntry> entries = readAllEntries(context);
            SharedPreferences.Editor editor = targetMirror.edit().clear();
            int seq = 0;
            for (DictionaryEntry entry : entries) {
                String baseKey = entryDisplayKey(entry);
                String key = baseKey;
                while (mirrorContainsKey(key, entries, seq)) {
                    seq++;
                    key = baseKey + " #" + seq;
                }
                editor.putString(key, encodeEntry(entry));
                seq++;
            }
            editor.commit();
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to snapshot stock PersonalDictionary.db into backup mirror", failure);
        }
    }

    private static boolean mirrorContainsKey(
            String key, List<DictionaryEntry> entries, int currentIndex) {
        for (int i = 0; i < currentIndex; i++) {
            if (key.equals(entryDisplayKey(entries.get(i)))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Restores entries from the backup mirror SharedPreferences back into Gboard's
     * PersonalDictionary.db inside an atomic SQLite transaction.
     */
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
            List<DictionaryEntry> entries = new ArrayList<>(all.size());
            for (Object raw : all.values()) {
                if (raw instanceof String json) {
                    DictionaryEntry parsed = decodeEntry(json);
                    if (parsed != null && !parsed.word.isEmpty()) {
                        entries.add(parsed);
                    }
                }
            }
            List<File> targets = resolveWriteDatabaseFiles(context);
            if (targets.isEmpty()) {
                return false;
            }
            for (File dbFile : targets) {
                File parent = dbFile.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(dbFile, null);
                try {
                    db.execSQL(CREATE_ENTRY_TABLE_SQL);
                    java.util.Set<String> existingKeys = new java.util.HashSet<>();
                    if (merge) {
                        Cursor c = null;
                        try {
                            c = db.rawQuery("SELECT word, shortcut, locale FROM " + TABLE_ENTRY, null);
                            while (c.moveToNext()) {
                                String w = c.isNull(0) ? "" : c.getString(0);
                                String s = c.isNull(1) ? "" : c.getString(1);
                                String l = c.isNull(2) ? "" : c.getString(2);
                                existingKeys.add(uniqueKey(new DictionaryEntry(w, s, l)));
                            }
                        } finally {
                            if (c != null) try { c.close(); } catch (Throwable ignored) {}
                        }
                    }
                    db.beginTransaction();
                    try {
                        if (!merge) {
                            db.delete(TABLE_ENTRY, null, null);
                        }
                        for (DictionaryEntry entry : entries) {
                            String k = uniqueKey(entry);
                            if (merge && existingKeys.contains(k)) {
                                continue;
                            }
                            ContentValues values = new ContentValues(3);
                            values.put("word", entry.word);
                            values.put("shortcut", entry.shortcut);
                            values.put("locale", entry.locale);
                            db.insert(TABLE_ENTRY, null, values);
                            existingKeys.add(k);
                        }
                        db.setTransactionSuccessful();
                    } finally {
                        db.endTransaction();
                    }
                } finally {
                    db.close();
                }
            }
            try {
                Intent notify = new Intent(ACTION_PERSONAL_DICT_UPDATE);
                notify.setPackage(context.getPackageName());
                context.sendBroadcast(notify);
            } catch (Throwable ignored) {
                // Best-effort live reload notification.
            }
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to restore stock PersonalDictionary.db from backup mirror", failure);
            return false;
        }
    }

    private static List<DictionaryEntry> readAllEntries(Context context) {
        LinkedHashMap<String, DictionaryEntry> deduped = new LinkedHashMap<>();
        for (File dbFile : resolveExistingDatabaseFiles(context)) {
            readSingleDatabase(dbFile, deduped);
        }
        readSystemUserDictionary(context, deduped);
        return new ArrayList<>(deduped.values());
    }

    private static void readSingleDatabase(File dbFile, Map<String, DictionaryEntry> out) {
        if (dbFile == null || !dbFile.isFile() || dbFile.length() == 0L) {
            return;
        }
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            // Open read-write when possible so SQLite automatically replays any pending -wal journal.
            int flags = dbFile.canWrite()
                    ? SQLiteDatabase.OPEN_READWRITE
                    : SQLiteDatabase.OPEN_READONLY;
            db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, flags);
            cursor = db.rawQuery(
                    "SELECT word, shortcut, locale FROM " + TABLE_ENTRY + " ORDER BY locale, word, shortcut",
                    null);
            while (cursor.moveToNext()) {
                String word = cursor.isNull(0) ? "" : cursor.getString(0);
                String shortcut = cursor.isNull(1) ? "" : cursor.getString(1);
                String locale = cursor.isNull(2) ? "" : cursor.getString(2);
                if (!word.isEmpty()) {
                    DictionaryEntry entry = new DictionaryEntry(word, shortcut, locale);
                    out.putIfAbsent(uniqueKey(entry), entry);
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Could not read PersonalDictionary.db at " + dbFile.getPath(), failure);
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                }
            }
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void readSystemUserDictionary(Context context, Map<String, DictionaryEntry> out) {
        Cursor cursor = null;
        try {
            ContentResolver resolver = context.getContentResolver();
            if (resolver == null) {
                return;
            }
            cursor = resolver.query(
                    UserDictionary.Words.CONTENT_URI,
                    new String[] {
                            UserDictionary.Words.WORD,
                            UserDictionary.Words.SHORTCUT,
                            UserDictionary.Words.LOCALE
                    },
                    null,
                    null,
                    null);
            if (cursor == null) {
                return;
            }
            while (cursor.moveToNext()) {
                String word = cursor.isNull(0) ? "" : cursor.getString(0);
                String shortcut = cursor.isNull(1) ? "" : cursor.getString(1);
                String locale = cursor.isNull(2) ? "" : cursor.getString(2);
                if (!word.isEmpty()) {
                    DictionaryEntry entry = new DictionaryEntry(word, shortcut, locale);
                    out.putIfAbsent(uniqueKey(entry), entry);
                }
            }
        } catch (Throwable ignored) {
            // Android 10+ may restrict UserDictionary provider access; PersonalDictionary.db is primary.
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                }
            }
        }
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

    private static List<File> resolveWriteDatabaseFiles(Context context) {
        List<File> existing = resolveExistingDatabaseFiles(context);
        if (!existing.isEmpty()) {
            return existing;
        }
        List<File> fallback = new ArrayList<>(1);
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                Context deCtx = base.createDeviceProtectedStorageContext();
                if (deCtx != null) {
                    File deDb = deCtx.getDatabasePath(DB_NAME);
                    if (deDb != null) {
                        fallback.add(deDb);
                        return fallback;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        File ceDb = base.getDatabasePath(DB_NAME);
        if (ceDb != null) {
            fallback.add(ceDb);
        }
        return fallback;
    }

    private static String uniqueKey(DictionaryEntry entry) {
        return entry.locale + "\u0000" + entry.shortcut + "\u0000" + entry.word;
    }

    public static String entryDisplayKey(DictionaryEntry entry) {
        String loc = (entry.locale == null || entry.locale.isEmpty()) ? "all" : entry.locale;
        if (entry.shortcut != null && !entry.shortcut.isEmpty()) {
            return loc + " / " + entry.shortcut + " -> " + entry.word;
        }
        return loc + " / " + entry.word;
    }

    public static String encodeEntry(DictionaryEntry entry) {
        try {
            return new JSONObject()
                    .put("w", entry.word)
                    .put("s", entry.shortcut)
                    .put("l", entry.locale)
                    .toString();
        } catch (Throwable ignored) {
            return "{}";
        }
    }

    public static DictionaryEntry decodeEntry(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            JSONObject obj = new JSONObject(json);
            String word = obj.optString("w", "");
            if (word.isEmpty()) {
                return null;
            }
            return new DictionaryEntry(word, obj.optString("s", ""), obj.optString("l", ""));
        } catch (Throwable ignored) {
            return null;
        }
    }
}

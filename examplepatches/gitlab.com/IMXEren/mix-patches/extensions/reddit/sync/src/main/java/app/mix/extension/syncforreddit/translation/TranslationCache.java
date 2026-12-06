/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;

import app.morphe.extension.shared.Utils;

/**
 * Google's translations kept on the phone across restarts, least recently used dropped first. A text's key
 * holds a hash of it, so an edited post or comment is translated again.
 */
final class TranslationCache {
    private static final String TAG = "MixTranslate";
    private static final String NAME = "mix_translations.db";
    private static final int MAX_ENTRIES = 5_000;
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final long MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000;
    // How often the limits are applied, in stored translations.
    private static final int TRIM_EVERY = 100;

    private static SQLiteOpenHelper helper;
    private static int writes;

    private TranslationCache() {
    }

    private static synchronized SQLiteDatabase database() {
        if (helper == null) {
            helper = new SQLiteOpenHelper(Utils.getContext(), NAME, null, 1) {
                @Override
                public void onCreate(SQLiteDatabase db) {
                    db.execSQL("CREATE TABLE translations (key TEXT PRIMARY KEY, html TEXT, source TEXT,"
                            + " size INTEGER NOT NULL, created INTEGER NOT NULL, used INTEGER NOT NULL)");
                    db.execSQL("CREATE INDEX translations_used ON translations (used)");
                }

                @Override
                public void onUpgrade(SQLiteDatabase db, int from, int to) {
                    db.execSQL("DROP TABLE IF EXISTS translations");
                    onCreate(db);
                }
            };
        }
        return helper.getWritableDatabase();
    }

    /** The stored translation for [key], or null. Marks it as used. */
    static HtmlTranslator.Result get(String key) {
        try {
            SQLiteDatabase db = database();
            long now = System.currentTimeMillis();
            try (Cursor row = db.rawQuery("SELECT html, source, created FROM translations WHERE key = ?", new String[]{key})) {
                if (!row.moveToFirst()) return null;
                if (now - row.getLong(2) > MAX_AGE_MS) return null;
                ContentValues used = new ContentValues();
                used.put("used", now);
                db.update("translations", used, "key = ?", new String[]{key});
                return new HtmlTranslator.Result(row.isNull(0) ? null : row.getString(0), row.getString(1));
            }
        } catch (Exception error) {
            Log.w(TAG, "Translation cache read failed: " + error.getClass().getSimpleName());
            return null;
        }
    }

    static void put(String key, HtmlTranslator.Result result) {
        try {
            SQLiteDatabase db = database();
            long now = System.currentTimeMillis();
            ContentValues row = new ContentValues();
            row.put("key", key);
            row.put("html", result.html);
            row.put("source", result.source);
            row.put("size", key.length() + (result.html == null ? 0 : result.html.length() * 2));
            row.put("created", now);
            row.put("used", now);
            db.insertWithOnConflict("translations", null, row, SQLiteDatabase.CONFLICT_REPLACE);
            boolean trim;
            synchronized (TranslationCache.class) {
                trim = ++writes % TRIM_EVERY == 1;
            }
            if (trim) trim(db, now);
        } catch (Exception error) {
            Log.w(TAG, "Translation cache write failed: " + error.getClass().getSimpleName());
        }
    }

    /** Drops expired translations, then the least recently used beyond the limits. */
    private static void trim(SQLiteDatabase db, long now) {
        db.delete("translations", "created < ?", new String[]{String.valueOf(now - MAX_AGE_MS)});
        db.execSQL("DELETE FROM translations WHERE key IN (SELECT key FROM translations ORDER BY used DESC LIMIT -1 OFFSET "
                + MAX_ENTRIES + ")");
        long bytes = 0;
        try (Cursor rows = db.rawQuery("SELECT used, size FROM translations ORDER BY used DESC", null)) {
            while (rows.moveToNext()) {
                bytes += rows.getLong(1);
                if (bytes > MAX_BYTES) {
                    db.delete("translations", "used <= ?", new String[]{String.valueOf(rows.getLong(0))});
                    break;
                }
            }
        }
    }

    /** The cache's size on disk, in bytes. */
    static long size() {
        File file = Utils.getContext().getDatabasePath(NAME);
        return file.exists() ? file.length() : 0;
    }

    static void clear() {
        try {
            database().delete("translations", null, null);
            database().execSQL("VACUUM");
        } catch (Exception error) {
            Log.w(TAG, "Translation cache clear failed: " + error.getClass().getSimpleName());
        }
    }
}

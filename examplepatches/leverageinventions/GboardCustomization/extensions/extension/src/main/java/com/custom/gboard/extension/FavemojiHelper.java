package com.custom.gboard.extension;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Runtime helper for FavemojiPatch.
 * Synchronizes user-defined favorite emojis into Gboard's expression-history.db (emoji_shares)
 * in exact order and installs SQLite RAISE(IGNORE) triggers to freeze writes while enabled.
 */
public final class FavemojiHelper {

    private static final String EXPRESSION_HISTORY_DB = "expression-history.db";
    private static final String TABLE_EMOJI_SHARES = "emoji_shares";
    private static final long MILLIS_PER_DAY = 86_400_000L;

    private static final String TRIGGER_BLOCK_INSERT = "favemoji_block_insert";
    private static final String TRIGGER_BLOCK_UPDATE = "favemoji_block_update";
    private static final String TRIGGER_BLOCK_DELETE = "favemoji_block_delete";

    private static volatile boolean startupSynced = false;

    private FavemojiHelper() {
    }

    /**
     * Runs once per process on Gboard startup to ensure expression-history.db and its
     * write-freeze triggers match the saved Favemoji state.
     */
    public static void ensureSyncedOnStartup(Context context) {
        if (context == null || startupSynced) {
            return;
        }
        CustomSettingsHelper.ensureInitialized(context);
        startupSynced = true;
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        final boolean enabled = CustomSettingsHelper.isFavemojiEnabled();
        final String rawList = CustomSettingsHelper.getFavemojiList();
        new Thread(new Runnable() {
            @Override
            public void run() {
                syncFavoritesToDatabase(app, enabled, rawList);
            }
        }, "FavemojiStartupSync").start();
    }

    /**
     * Synchronizes favorite emojis and SQLite RAISE(IGNORE) triggers on emoji_shares.
     * When enabled with a non-empty list: drops triggers, replaces emoji_shares in exact order,
     * and installs RAISE(IGNORE) triggers so Gboard cannot mutate or reorder emoji_shares.
     * When disabled (or list empty): drops the triggers so Gboard resumes normal recents.
     * Returns null on success, or a short error message if SQLite fails.
     */
    public static synchronized String syncFavoritesToDatabase(
            Context context,
            boolean enabled,
            String rawEmojis) {
        if (context == null) {
            return null;
        }

        File dbFile = context.getDatabasePath(EXPRESSION_HISTORY_DB);
        if (dbFile == null || !dbFile.exists()) {
            return null;
        }

        List<String> emojis = enabled ? parseEmojis(rawEmojis) : new ArrayList<String>();
        boolean shouldLock = enabled && !emojis.isEmpty();

        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READWRITE);

            // Wait up to 3s if Gboard's own WAL connection is briefly busy.
            execPragma(db, "PRAGMA busy_timeout = 3000");

            Set<String> columns = readTableColumns(db, TABLE_EMOJI_SHARES);
            if (columns.isEmpty() || !columns.contains("emoji")) {
                return null;
            }

            db.beginTransaction();
            try {
                // Always drop existing triggers first so we can write cleanly or unlock when disabled.
                dropFreezeTriggers(db);

                if (shouldLock) {
                    long nowMillis = System.currentTimeMillis();
                    long truncatedDayMillis = (nowMillis / MILLIS_PER_DAY) * MILLIS_PER_DAY;
                    int total = emojis.size();

                    db.delete(TABLE_EMOJI_SHARES, null, null);

                    for (int i = 0; i < total; i++) {
                        String emoji = emojis.get(i);
                        ContentValues values = new ContentValues();
                        values.put("emoji", emoji);

                        if (columns.contains("base_variant_emoji")) {
                            values.put("base_variant_emoji", stripSkinToneModifiers(emoji));
                        }
                        if (columns.contains("truncated_timestamp_millis")) {
                            values.put("truncated_timestamp_millis", truncatedDayMillis);
                        }
                        if (columns.contains("last_event_millis")) {
                            values.put("last_event_millis", nowMillis - (i * 1000L));
                        }
                        if (columns.contains("shares")) {
                            values.put("shares", (long) (total - i) * 100L);
                        }

                        db.insertWithOnConflict(
                                TABLE_EMOJI_SHARES,
                                null,
                                values,
                                SQLiteDatabase.CONFLICT_REPLACE);
                    }

                    // Install native SQLite triggers that silently ignore all Gboard writes to emoji_shares.
                    installFreezeTriggers(db);
                }

                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }

            // Flush WAL frames into the main DB file before Reload kills the process.
            execPragma(db, "PRAGMA wal_checkpoint(TRUNCATE)");
            return null;
        } catch (Throwable t) {
            return "Favemoji sync error: " + t.getClass().getSimpleName() + ": " + t.getMessage();
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable ignored) {
                    // Ignore close error.
                }
            }
        }
    }

    private static void dropFreezeTriggers(SQLiteDatabase db) {
        db.execSQL("DROP TRIGGER IF EXISTS " + TRIGGER_BLOCK_INSERT);
        db.execSQL("DROP TRIGGER IF EXISTS " + TRIGGER_BLOCK_UPDATE);
        db.execSQL("DROP TRIGGER IF EXISTS " + TRIGGER_BLOCK_DELETE);
    }

    private static void installFreezeTriggers(SQLiteDatabase db) {
        db.execSQL("CREATE TRIGGER IF NOT EXISTS " + TRIGGER_BLOCK_INSERT
                + " BEFORE INSERT ON " + TABLE_EMOJI_SHARES
                + " BEGIN SELECT RAISE(IGNORE); END;");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS " + TRIGGER_BLOCK_UPDATE
                + " BEFORE UPDATE ON " + TABLE_EMOJI_SHARES
                + " BEGIN SELECT RAISE(IGNORE); END;");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS " + TRIGGER_BLOCK_DELETE
                + " BEFORE DELETE ON " + TABLE_EMOJI_SHARES
                + " BEGIN SELECT RAISE(IGNORE); END;");
    }

    private static void execPragma(SQLiteDatabase db, String pragma) {
        Cursor c = null;
        try {
            c = db.rawQuery(pragma, null);
            if (c != null) {
                c.moveToFirst();
            }
        } catch (Throwable ignored) {
            // Best-effort pragma.
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Throwable ignored) {
                    // Ignore.
                }
            }
        }
    }

    /**
     * Splits raw user input into ordered, deduplicated Unicode grapheme clusters,
     * preserving complex emojis (skin tones, flags, ZWJ sequences, variation selectors).
     */
    public static List<String> parseEmojis(String raw) {
        List<String> result = new ArrayList<String>();
        if (raw == null || raw.trim().isEmpty()) {
            return result;
        }

        LinkedHashSet<String> seen = new LinkedHashSet<String>();
        BreakIterator iterator = BreakIterator.getCharacterInstance();
        iterator.setText(raw);

        int start = iterator.first();
        for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
            String grapheme = raw.substring(start, end).trim();
            if (grapheme.isEmpty()) {
                continue;
            }
            if (isSeparatorOrControl(grapheme)) {
                continue;
            }
            seen.add(grapheme);
        }

        result.addAll(seen);
        return result;
    }

    private static boolean isSeparatorOrControl(String grapheme) {
        if (grapheme.length() == 1) {
            char ch = grapheme.charAt(0);
            if (ch == ',' || ch == ';' || ch == '|' || Character.isWhitespace(ch) || Character.isISOControl(ch)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes Fitzpatrick skin-tone modifier code points (U+1F3FB..U+1F3FF)
     * to compute Gboard's base_variant_emoji column cleanly.
     */
    private static String stripSkinToneModifiers(String emoji) {
        StringBuilder sb = new StringBuilder(emoji.length());
        int i = 0;
        while (i < emoji.length()) {
            int cp = emoji.codePointAt(i);
            int charCount = Character.charCount(cp);
            if (cp < 0x1F3FB || cp > 0x1F3FF) {
                sb.append(emoji, i, i + charCount);
            }
            i += charCount;
        }
        return sb.length() > 0 ? sb.toString() : emoji;
    }

    private static Set<String> readTableColumns(SQLiteDatabase db, String tableName) {
        Set<String> columns = new HashSet<String>();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
            if (cursor != null) {
                int nameIndex = cursor.getColumnIndex("name");
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0) {
                        String col = cursor.getString(nameIndex);
                        if (col != null) {
                            columns.add(col);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Return empty set on failure.
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                    // Ignore close error.
                }
            }
        }
        return columns;
    }
}

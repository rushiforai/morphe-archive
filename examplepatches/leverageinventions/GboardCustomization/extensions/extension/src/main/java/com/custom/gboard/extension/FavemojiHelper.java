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
 * in exact order and blocks subsequent history mutations while Favemoji is enabled.
 */
public final class FavemojiHelper {

    private static final String EXPRESSION_HISTORY_DB = "expression-history.db";
    private static final String TABLE_EMOJI_SHARES = "emoji_shares";
    private static final long MILLIS_PER_DAY = 86_400_000L;

    private static volatile boolean startupSynced = false;

    private FavemojiHelper() {
    }

    /**
     * Fast-path guard invoked by FavemojiPatch before writes to emoji_shares.
     */
    public static boolean shouldBlockEmojiHistoryWrites() {
        return CustomSettingsHelper.isFavemojiActive();
    }

    /**
     * Runs once per process on Gboard startup to ensure expression-history.db reflects
     * the configured favorite emojis whenever Favemoji is enabled.
     */
    public static void ensureSyncedOnStartup(Context context) {
        if (context == null) {
            return;
        }
        CustomSettingsHelper.ensureInitialized(context);
        if (startupSynced || !CustomSettingsHelper.isFavemojiActive()) {
            return;
        }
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
     * Replaces Gboard's emoji_shares table with the user's favorite emojis in exact order.
     * No-op when disabled or when the emoji list is empty.
     */
    public static synchronized void syncFavoritesToDatabase(
            Context context,
            boolean enabled,
            String rawEmojis) {
        if (context == null || !enabled) {
            return;
        }
        List<String> emojis = parseEmojis(rawEmojis);
        if (emojis.isEmpty()) {
            return;
        }

        File dbFile = context.getDatabasePath(EXPRESSION_HISTORY_DB);
        if (dbFile == null || !dbFile.exists()) {
            return;
        }

        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READWRITE);

            Set<String> columns = readTableColumns(db, TABLE_EMOJI_SHARES);
            if (columns.isEmpty() || !columns.contains("emoji")) {
                return;
            }

            long nowMillis = System.currentTimeMillis();
            long truncatedDayMillis = (nowMillis / MILLIS_PER_DAY) * MILLIS_PER_DAY;
            int total = emojis.size();

            db.beginTransaction();
            try {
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

                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable ignored) {
            // Never crash Gboard if the database is locked or schema differs.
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

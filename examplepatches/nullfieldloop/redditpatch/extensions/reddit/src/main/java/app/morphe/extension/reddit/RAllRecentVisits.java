/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONObject;

import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Adds subreddits opened in r/all to Reddit's own "Recently visited" list in the sidebar.
 *
 * <p>Reddit keeps that list in the {@code recent_subreddits} table of one database per account
 * ({@code reddit_db_<username>}, or {@code reddit_db_anonymous} when logged out). A row is written the way Reddit
 * writes one when you visit a subreddit, and the table is trimmed to Reddit's 25 rows. Incognito writes nothing.
 */
final class RAllRecentVisits {
    static final String TABLE = "recent_subreddits";
    static final int MAX_ROWS = 25;
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{2,21}");

    private RAllRecentVisits() {
    }

    /** The subreddit name for a single-subreddit path such as {@code /r/pics}, or null for anything else. */
    static String subredditName(String path) {
        if (path == null || !path.startsWith("/r/")) return null;
        String name = path.substring(3);
        if (name.endsWith("/")) name = name.substring(0, name.length() - 1);
        if (!NAME.matcher(name).matches()) return null;
        String lower = name.toLowerCase(Locale.US);
        if (lower.equals("all") || lower.equals("popular") || lower.equals("random") || lower.equals("randnsfw")
            || lower.equals("friends") || lower.equals("mod")) {
            return null;
        }
        return name;
    }

    /** Reddit's database name for an account, or null in Incognito. */
    static String databaseName(String account, String anonymousAccount, boolean incognito) {
        if (incognito) return null;
        if (account == null || account.isEmpty() || account.equals(anonymousAccount)) return "reddit_db_anonymous";
        return "reddit_db_" + account;
    }

    /** Builds the row from a subreddit's "about" data. Returns null when required fields are missing. */
    static ContentValues row(JSONObject about, long nowMillis) {
        if (about == null) return null;
        String id = about.optString("id", "");
        String kindWithId = about.optString("name", "");
        String displayName = about.optString("display_name", "");
        if (id.isEmpty() || kindWithId.isEmpty() || displayName.isEmpty()) return null;
        ContentValues v = new ContentValues();
        v.put("subredditId", id);
        v.put("recentSubredditKindWithId", kindWithId);
        v.put("displayName", displayName);
        v.put("displayNamePrefixed", about.optString("display_name_prefixed", "r/" + displayName));
        v.put("iconImg", emptyToNull(about.optString("icon_img", "")));
        v.put("keyColor", about.optString("primary_color", ""));
        v.put("description", about.optString("description", ""));
        v.put("publicDescription", about.optString("public_description", ""));
        v.put("descriptionHtml", emptyToNull(about.optString("description_html", "")));
        v.put("url", about.optString("url", "/r/" + displayName + "/"));
        v.put("subscribers", about.optLong("subscribers", 0));
        if (about.has("active_user_count") && !about.isNull("active_user_count")) {
            v.put("accountsActive", about.optLong("active_user_count", 0));
        }
        v.put("bannerImg", emptyToNull(about.optString("banner_img", "")));
        v.put("over18", about.optBoolean("over18", false) ? 1 : 0);
        v.put("subredditType", about.optString("subreddit_type", "public"));
        v.put("lastVisited", nowMillis);
        v.put("createdUtc", (long) about.optDouble("created_utc", 0));
        putBoolean(v, "quarantined", about, "quarantine");
        putBoolean(v, "isModerator", about, "user_is_moderator");
        v.put("communityIconUrl", emptyToNull(about.optString("community_icon", "")));
        v.put("submitType", emptyToNull(about.optString("submission_type", "")));
        putBoolean(v, "allowImages", about, "allow_images");
        putBoolean(v, "spoilersEnabled", about, "spoilers_enabled");
        putBoolean(v, "allowPolls", about, "allow_polls");
        putBoolean(v, "allowVideos", about, "allow_videos");
        v.put("isMyReddit", 0);
        v.put("isMuted", about.optBoolean("user_is_muted", false) ? 1 : 0);
        putBoolean(v, "isContributor", about, "user_is_contributor");
        return v;
    }

    /**
     * Writes the row into Reddit's database. Does nothing when the database or table is missing, so a Reddit
     * version that moved the list is left alone. Columns this Reddit version lacks are skipped.
     */
    static boolean record(Context context, String databaseName, ContentValues row) {
        if (context == null || databaseName == null || row == null) return false;
        File file = context.getDatabasePath(databaseName);
        if (!file.isFile()) return false;
        SQLiteDatabase db = null;
        try {
            // Reddit keeps this database in WAL mode. Opening it the same way stops Android from trying to
            // switch the journal mode, which fails with "database is locked" while Reddit has it open.
            db = SQLiteDatabase.openDatabase(file.getPath(), null,
                SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
            Set<String> columns = columns(db);
            if (columns.isEmpty()) return false;
            ContentValues values = new ContentValues();
            for (String key : row.keySet()) {
                if (columns.contains(key)) values.put(key, row.getAsString(key));
            }
            db.beginTransaction();
            try {
                db.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
                db.execSQL("DELETE FROM " + TABLE + " WHERE subredditId NOT IN (SELECT subredditId FROM " + TABLE
                    + " ORDER BY lastVisited DESC LIMIT " + MAX_ROWS + ")");
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            return true;
        } finally {
            if (db != null) db.close();
        }
    }

    private static Set<String> columns(SQLiteDatabase db) {
        Set<String> out = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + TABLE + ")", null)) {
            int nameIndex = c.getColumnIndex("name");
            while (c.moveToNext()) out.add(c.getString(nameIndex));
        }
        return out;
    }

    private static void putBoolean(ContentValues v, String column, JSONObject about, String key) {
        if (about.has(key) && !about.isNull(key)) v.put(column, about.optBoolean(key, false) ? 1 : 0);
    }

    private static String emptyToNull(String s) {
        return s == null || s.isEmpty() ? null : s;
    }
}

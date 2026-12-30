/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.instagram.utils.MediaUrls;
import app.morphe.extension.shared.Logger;

/**
 * Store for captured Instants: InstantsDownloadHook writes their CDN links here, and the
 * "Saved Instants" screen reads them back for viewing and download.
 */
public class PikoInstantsDb extends SQLiteOpenHelper {

    private static final String DB_NAME = "piko_instants_vault.db";
    // Keep schema version 4 so adding nullable dedup_key remains rollback-compatible with v4 builds.
    private static final int DB_VERSION = 4;
    private static final String TABLE = "saved_instants";

    private static final String COL_ID = "media_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_IMAGE_URL = "image_url";
    private static final String COL_VIDEO_URL = "video_url";
    private static final String COL_IS_VIDEO = "is_video";
    private static final String COL_TS = "ts";
    private static final String COL_USERID = "userid";
    private static final String COL_EXPIRES_AT = "expires_at";
    private static final String COL_TAKEN_AT = "taken_at_ms";
    private static final String COL_SHORTCODE = "shortcode";
    private static final String COL_DEDUP_KEY = "dedup_key";

    private static volatile PikoInstantsDb sInstance;

    public static synchronized PikoInstantsDb getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PikoInstantsDb(context.getApplicationContext());
        }
        return sInstance;
    }

    private PikoInstantsDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
            "CREATE TABLE " + TABLE + " (" +
                COL_ID + " TEXT PRIMARY KEY, " +
                COL_USERNAME + " TEXT, " +
                COL_IMAGE_URL + " TEXT, " +
                COL_VIDEO_URL + " TEXT, " +
                COL_IS_VIDEO + " INTEGER DEFAULT 0, " +
                COL_TS + " INTEGER, " +
                COL_USERID + " TEXT, " +
                COL_EXPIRES_AT + " INTEGER DEFAULT 0, " +
                COL_TAKEN_AT + " INTEGER, " +
                COL_SHORTCODE + " TEXT, " +
                COL_DEDUP_KEY + " TEXT" +
            ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v1 -> v2: add a stable userid so grouping survives username changes. Best-effort.
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_USERID + " TEXT");
            } catch (Throwable t) {
                Logger.printException(() -> "PikoInstantsDb.onUpgrade v2 failed", t);
            }
        }
        // v2 -> v3: store the CDN expiry so the vault can remove expired rows when opened.
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_EXPIRES_AT
                        + " INTEGER DEFAULT 0");
            } catch (Throwable t) {
                Logger.printException(() -> "PikoInstantsDb.onUpgrade v3 failed", t);
            }
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_TAKEN_AT + " INTEGER");
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_SHORTCODE + " TEXT");
        }
        ensureDedupKeyColumn(db, true);
        backfillAndDeduplicate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Test builds briefly wrote version 5 with the same nullable dedup_key column; keep all rows.
        ensureDedupKeyColumn(db, false);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            ensureDedupKeyColumn(db, false);
        }
    }

    private static boolean hasColumn(SQLiteDatabase db, String column) {
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + TABLE + ")", null)) {
            int nameIndex = c.getColumnIndex("name");
            while (c.moveToNext()) {
                if (nameIndex >= 0 && column.equals(c.getString(nameIndex))) return true;
            }
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.hasColumn failed for " + column, t);
        }
        return false;
    }

    private static void ensureDedupKeyColumn(SQLiteDatabase db, boolean throwOnFailure) {
        if (hasColumn(db, COL_DEDUP_KEY)) return;
        try {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_DEDUP_KEY + " TEXT");
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.ensureDedupKeyColumn ALTER failed", t);
            if (throwOnFailure && !hasColumn(db, COL_DEDUP_KEY)) {
                throw t;
            }
        }
        if (throwOnFailure && !hasColumn(db, COL_DEDUP_KEY)) {
            throw new IllegalStateException("Failed to add column " + COL_DEDUP_KEY);
        }
    }

    /** Canonical asset key for deduping captures whose media_id changes across opens. */
    public static String dedupKey(String imageUrl, String videoUrl, boolean isVideo) {
        String playback = isVideo && videoUrl != null && !videoUrl.isEmpty() ? videoUrl : imageUrl;
        String key = MediaUrls.assetKey(playback);
        if (key != null) return (isVideo ? "v:" : "i:") + key;
        if (isVideo && imageUrl != null && !imageUrl.isEmpty()) {
            String thumbKey = MediaUrls.assetKey(imageUrl);
            if (thumbKey != null) return "v:" + thumbKey;
        }
        return null;
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private static boolean isExpiredAt(long expiresAt, long now) {
        return expiresAt > 0 && expiresAt <= now;
    }

    private static String playbackUrlOf(String imageUrl, String videoUrl, boolean isVideo) {
        return isVideo && !isEmpty(videoUrl) ? videoUrl : imageUrl;
    }

    private static boolean isBetterImage(String existingImage, String candidateImage, long now) {
        if (isEmpty(candidateImage)) return false;
        long candidateExp = MediaUrls.expiresAt(candidateImage);
        if (isExpiredAt(candidateExp, now)) return false;
        if (isEmpty(existingImage)) return true;
        long existingExp = MediaUrls.expiresAt(existingImage);
        if (isExpiredAt(existingExp, now)) return true;
        return existingExp > 0 && candidateExp > existingExp;
    }

    private static boolean shouldReplaceLink(boolean existingHasVideo, boolean existingHasPlayback,
                                             long existingExpiresAt, boolean newHasVideo,
                                             boolean newHasPlayback, long newExpiresAt, long now) {
        if (!newHasPlayback || isExpiredAt(newExpiresAt, now)) return false;
        // Never downgrade a valid video to a thumbnail-only capture, even if the thumbnail lives longer.
        if (existingHasVideo && !isExpiredAt(existingExpiresAt, now) && !newHasVideo) return false;
        if (newHasVideo && !existingHasVideo) return true;
        if (!existingHasPlayback || isExpiredAt(existingExpiresAt, now)) return true;
        return existingExpiresAt > 0 && newExpiresAt > existingExpiresAt;
    }

    /** Records an instant, ignoring duplicates by media id or canonical CDN asset. Best-effort. */
    public synchronized void insertOrIgnore(String mediaId, String username, String userId, String imageUrl,
                               String videoUrl, boolean isVideo, Long takenAtMillis, String shortcode) {
        if (mediaId == null || mediaId.isEmpty()) return;
        try {
            SQLiteDatabase db = getWritableDatabase();
            ensureDedupKeyColumn(db, false);
            String playbackUrl = playbackUrlOf(imageUrl, videoUrl, isVideo);
            boolean hasPlayback = !isEmpty(playbackUrl);
            boolean hasVideo = isVideo && !isEmpty(videoUrl);
            long expiresAt = MediaUrls.expiresAt(playbackUrl);
            long now = System.currentTimeMillis();
            String key = dedupKey(imageUrl, videoUrl, isVideo);

            String[] cols = {COL_ID, COL_USERNAME, COL_USERID, COL_IMAGE_URL, COL_VIDEO_URL,
                    COL_IS_VIDEO, COL_EXPIRES_AT, COL_DEDUP_KEY, COL_TAKEN_AT, COL_SHORTCODE};

            // Same media_id: backfill sender/capture metadata or refresh playback if better.
            try (Cursor c = db.query(TABLE, cols, COL_ID + "=?",
                    new String[]{mediaId}, null, null, null, "1")) {
                if (c.moveToFirst()) {
                    mergeCursorRow(db, c, username, userId, imageUrl, videoUrl, isVideo,
                            hasVideo, hasPlayback, expiresAt, now, takenAtMillis, shortcode, key);
                    return;
                }
            }

            // Different media_id but same underlying CDN asset: dedupe and optionally refresh/backfill.
            if (key != null) {
                try (Cursor c = db.query(TABLE, cols, COL_DEDUP_KEY + "=?",
                        new String[]{key}, null, null,
                        COL_EXPIRES_AT + " DESC, " + COL_TS + " DESC", "1")) {
                    if (c.moveToFirst()) {
                        mergeCursorRow(db, c, username, userId, imageUrl, videoUrl, isVideo,
                                hasVideo, hasPlayback, expiresAt, now, takenAtMillis, shortcode, key);
                        return;
                    }
                }
            }

            ContentValues cv = new ContentValues();
            cv.put(COL_ID, mediaId);
            cv.put(COL_USERNAME, username);
            cv.put(COL_USERID, userId);
            cv.put(COL_IMAGE_URL, imageUrl);
            cv.put(COL_VIDEO_URL, videoUrl);
            cv.put(COL_IS_VIDEO, isVideo ? 1 : 0);
            cv.put(COL_TS, now);
            cv.put(COL_EXPIRES_AT, expiresAt);
            cv.put(COL_TAKEN_AT, takenAtMillis);
            cv.put(COL_SHORTCODE, shortcode);
            cv.put(COL_DEDUP_KEY, key);
            db.insertWithOnConflict(TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.insertOrIgnore failed", t);
        }
    }

    private static void mergeCursorRow(SQLiteDatabase db, Cursor c, String username, String userId,
                                       String imageUrl, String videoUrl, boolean isVideo,
                                       boolean newHasVideo, boolean newHasPlayback,
                                       long newExpiresAt, long now, Long takenAtMillis,
                                       String shortcode, String key) {
        String existingImage = c.getString(3);
        String existingVideo = c.getString(4);
        boolean existingIsVideo = c.getInt(5) == 1;
        boolean existingHasVideo = existingIsVideo && !isEmpty(existingVideo);
        boolean existingHasPlayback = !isEmpty(playbackUrlOf(existingImage, existingVideo, existingIsVideo));
        Long existingTakenAt = c.isNull(8) ? null : c.getLong(8);
        String existingShortcode = c.getString(9);
        mergeIntoExisting(db, c.getString(0), c.getString(1), c.getString(2), existingImage,
                existingHasVideo, existingHasPlayback, c.getLong(6), c.getString(7),
                existingTakenAt, existingShortcode, username, userId, imageUrl, videoUrl, isVideo,
                newHasVideo, newHasPlayback, newExpiresAt, now, takenAtMillis, shortcode, key);
    }

    private static void mergeIntoExisting(SQLiteDatabase db, String existingId,
                                          String existingUsername, String existingUserId,
                                          String existingImage, boolean existingHasVideo,
                                          boolean existingHasPlayback, long existingExpiresAt,
                                          String existingKey, Long existingTakenAt,
                                          String existingShortcode, String username, String userId,
                                          String imageUrl, String videoUrl, boolean isVideo,
                                          boolean newHasVideo, boolean newHasPlayback,
                                          long newExpiresAt, long now, Long takenAtMillis,
                                          String shortcode, String key) {
        ContentValues updates = new ContentValues();
        if (isEmpty(existingUsername) && !isEmpty(username)) updates.put(COL_USERNAME, username);
        if (isEmpty(existingUserId) && !isEmpty(userId)) updates.put(COL_USERID, userId);
        if (existingTakenAt == null && takenAtMillis != null) updates.put(COL_TAKEN_AT, takenAtMillis);
        if (isEmpty(existingShortcode) && !isEmpty(shortcode)) updates.put(COL_SHORTCODE, shortcode);
        if (shouldReplaceLink(existingHasVideo, existingHasPlayback, existingExpiresAt,
                newHasVideo, newHasPlayback, newExpiresAt, now)) {
            String bestImage = isBetterImage(imageUrl, existingImage, now) ? existingImage : imageUrl;
            updates.put(COL_IMAGE_URL, bestImage);
            updates.put(COL_VIDEO_URL, videoUrl);
            updates.put(COL_IS_VIDEO, isVideo ? 1 : 0);
            updates.put(COL_EXPIRES_AT, newExpiresAt);
            updates.put(COL_TS, now);
            if (!isEmpty(key)) updates.put(COL_DEDUP_KEY, key);
        } else {
            if (isEmpty(existingKey) && !isEmpty(key)) updates.put(COL_DEDUP_KEY, key);
            if (existingHasVideo && isBetterImage(existingImage, imageUrl, now)) {
                updates.put(COL_IMAGE_URL, imageUrl);
            }
        }
        if (updates.size() > 0) {
            db.update(TABLE, updates, COL_ID + "=?", new String[]{existingId});
        }
    }

    /** Backfills dedup keys and removes duplicate rows sharing the same CDN asset. */
    public synchronized int deduplicate() {
        try {
            SQLiteDatabase db = getWritableDatabase();
            ensureDedupKeyColumn(db, false);
            return backfillAndDeduplicate(db);
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.deduplicate failed", t);
            return 0;
        }
    }

    private static int backfillAndDeduplicate(SQLiteDatabase db) {
        int removed = 0;
        long now = System.currentTimeMillis();
        java.util.Map<String, Keeper> keepers = new java.util.HashMap<>();
        db.beginTransaction();
        try (Cursor c = db.query(
                TABLE,
                new String[]{COL_ID, COL_USERNAME, COL_USERID, COL_IMAGE_URL, COL_VIDEO_URL,
                        COL_IS_VIDEO, COL_EXPIRES_AT, COL_DEDUP_KEY, COL_TAKEN_AT, COL_SHORTCODE},
                null, null, null, null, COL_TS + " DESC")) {
            while (c.moveToNext()) {
                String id = c.getString(0);
                String username = c.getString(1);
                String userId = c.getString(2);
                String imageUrl = c.getString(3);
                String videoUrl = c.getString(4);
                boolean isVideo = c.getInt(5) == 1;
                long expiresAt = c.getLong(6);
                String storedKey = c.getString(7);
                Long takenAt = c.isNull(8) ? null : c.getLong(8);
                String shortcode = c.getString(9);
                boolean hasVideo = isVideo && !isEmpty(videoUrl);
                boolean hasPlayback = !isEmpty(playbackUrlOf(imageUrl, videoUrl, isVideo));
                String computedKey = dedupKey(imageUrl, videoUrl, isVideo);
                String key = computedKey != null ? computedKey : storedKey;
                if (isEmpty(key)) continue;

                Keeper existing = keepers.get(key);
                if (existing == null) {
                    if (!key.equals(storedKey)) {
                        ContentValues cv = new ContentValues();
                        cv.put(COL_DEDUP_KEY, key);
                        db.update(TABLE, cv, COL_ID + "=?", new String[]{id});
                    }
                    keepers.put(key, new Keeper(id, username, userId, imageUrl, hasVideo,
                            hasPlayback, expiresAt, takenAt, shortcode));
                    continue;
                }

                if (shouldReplaceLink(existing.hasVideo, existing.hasPlayback, existing.expiresAt,
                        hasVideo, hasPlayback, expiresAt, now)) {
                    ContentValues cv = new ContentValues();
                    if (isEmpty(username) && !isEmpty(existing.username)) {
                        cv.put(COL_USERNAME, existing.username);
                        username = existing.username;
                    }
                    if (isEmpty(userId) && !isEmpty(existing.userId)) {
                        cv.put(COL_USERID, existing.userId);
                        userId = existing.userId;
                    }
                    if (takenAt == null && existing.takenAt != null) {
                        cv.put(COL_TAKEN_AT, existing.takenAt);
                        takenAt = existing.takenAt;
                    }
                    if (isEmpty(shortcode) && !isEmpty(existing.shortcode)) {
                        cv.put(COL_SHORTCODE, existing.shortcode);
                        shortcode = existing.shortcode;
                    }
                    if (hasVideo && isBetterImage(imageUrl, existing.imageUrl, now)) {
                        cv.put(COL_IMAGE_URL, existing.imageUrl);
                        imageUrl = existing.imageUrl;
                    }
                    if (!key.equals(storedKey)) cv.put(COL_DEDUP_KEY, key);
                    if (cv.size() > 0) db.update(TABLE, cv, COL_ID + "=?", new String[]{id});
                    db.delete(TABLE, COL_ID + "=?", new String[]{existing.id});
                    keepers.put(key, new Keeper(id, username, userId, imageUrl, hasVideo,
                            hasPlayback, expiresAt, takenAt, shortcode));
                } else {
                    ContentValues cv = new ContentValues();
                    if (isEmpty(existing.username) && !isEmpty(username)) {
                        cv.put(COL_USERNAME, username);
                        existing.username = username;
                    }
                    if (isEmpty(existing.userId) && !isEmpty(userId)) {
                        cv.put(COL_USERID, userId);
                        existing.userId = userId;
                    }
                    if (existing.takenAt == null && takenAt != null) {
                        cv.put(COL_TAKEN_AT, takenAt);
                        existing.takenAt = takenAt;
                    }
                    if (isEmpty(existing.shortcode) && !isEmpty(shortcode)) {
                        cv.put(COL_SHORTCODE, shortcode);
                        existing.shortcode = shortcode;
                    }
                    if (existing.hasVideo && isBetterImage(existing.imageUrl, imageUrl, now)) {
                        cv.put(COL_IMAGE_URL, imageUrl);
                        existing.imageUrl = imageUrl;
                    }
                    if (cv.size() > 0) db.update(TABLE, cv, COL_ID + "=?", new String[]{existing.id});
                    db.delete(TABLE, COL_ID + "=?", new String[]{id});
                }
                removed++;
            }
            db.setTransactionSuccessful();
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.backfillAndDeduplicate failed", t);
        } finally {
            try {
                db.endTransaction();
            } catch (Throwable t) {
                Logger.printException(() -> "PikoInstantsDb.backfillAndDeduplicate endTransaction failed", t);
            }
        }
        return removed;
    }

    private static final class Keeper {
        final String id;
        String username;
        String userId;
        String imageUrl;
        final boolean hasVideo;
        final boolean hasPlayback;
        final long expiresAt;
        Long takenAt;
        String shortcode;

        Keeper(String id, String username, String userId, String imageUrl, boolean hasVideo,
               boolean hasPlayback, long expiresAt, Long takenAt, String shortcode) {
            this.id = id;
            this.username = username;
            this.userId = userId;
            this.imageUrl = imageUrl;
            this.hasVideo = hasVideo;
            this.hasPlayback = hasPlayback;
            this.expiresAt = expiresAt;
            this.takenAt = takenAt;
            this.shortcode = shortcode;
        }
    }

    public boolean has(String mediaId) {
        if (mediaId == null || mediaId.isEmpty()) return false;
        try (Cursor c = getReadableDatabase().query(
                TABLE, new String[]{COL_ID}, COL_ID + "=?", new String[]{mediaId},
                null, null, null, "1")) {
            return c.moveToFirst();
        } catch (Throwable t) {
            return false;
        }
    }

    public static final class SavedInstant {
        public final String mediaId;
        public final String username;
        public final String imageUrl;
        public final String videoUrl;
        public final String videoFlag;
        public final String capturedAtMillis;
        public final String userId;
        public final String expiresAtMillis;
        public final String takenAtMillis;
        public final String shortcode;

        private SavedInstant(Cursor cursor) {
            mediaId = cursor.getString(0);
            username = cursor.getString(1);
            imageUrl = cursor.getString(2);
            videoUrl = cursor.getString(3);
            videoFlag = String.valueOf(cursor.getInt(4));
            capturedAtMillis = String.valueOf(cursor.getLong(5));
            userId = cursor.getString(6);
            expiresAtMillis = String.valueOf(cursor.getLong(7));
            takenAtMillis = cursor.getString(8);
            shortcode = cursor.getString(9);
        }

        public SavedInstant(String mediaId, String username, String imageUrl, String videoUrl,
                            String videoFlag, String capturedAtMillis, String userId,
                            String expiresAtMillis, String takenAtMillis, String shortcode) {
            this.mediaId = mediaId;
            this.username = username;
            this.imageUrl = imageUrl;
            this.videoUrl = videoUrl;
            this.videoFlag = videoFlag;
            this.capturedAtMillis = capturedAtMillis;
            this.userId = userId;
            this.expiresAtMillis = expiresAtMillis;
            this.takenAtMillis = takenAtMillis;
            this.shortcode = shortcode;
        }
    }

    /** Newest capture first, independent of the original posting time. */
    public List<SavedInstant> getAll() {
        List<SavedInstant> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE,
                new String[]{COL_ID, COL_USERNAME, COL_IMAGE_URL, COL_VIDEO_URL, COL_IS_VIDEO, COL_TS,
                        COL_USERID, COL_EXPIRES_AT, COL_TAKEN_AT, COL_SHORTCODE},
                null, null, null, null, COL_TS + " DESC")) {
            while (c.moveToNext()) {
                out.add(new SavedInstant(c));
            }
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.getAll failed", t);
        }
        return out;
    }

    /** Only rows with a known expiry can be purged without checking the CDN. */
    public synchronized int purgeExpired() {
        try {
            return getWritableDatabase().delete(
                    TABLE,
                    COL_EXPIRES_AT + " > 0 AND " + COL_EXPIRES_AT + " <= ?",
                    new String[]{String.valueOf(System.currentTimeMillis())});
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.purgeExpired failed", t);
            return 0;
        }
    }

    public synchronized void delete(String mediaId) {
        try {
            getWritableDatabase().delete(TABLE, COL_ID + "=?", new String[]{mediaId});
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.delete failed", t);
        }
    }

    /** Deletes only if the row still points at the failed URL (avoids deleting in-place renewals). */
    public synchronized boolean deleteIfThumbUrlMatches(String mediaId, String failedUrl) {
        if (mediaId == null || mediaId.isEmpty()) return false;
        if (failedUrl == null || failedUrl.isEmpty()) {
            delete(mediaId);
            return true;
        }
        try {
            SQLiteDatabase db = getWritableDatabase();
            try (Cursor c = db.query(
                    TABLE,
                    new String[]{COL_IMAGE_URL, COL_VIDEO_URL, COL_IS_VIDEO},
                    COL_ID + "=?",
                    new String[]{mediaId},
                    null, null, null, "1")) {
                if (!c.moveToFirst()) return false;
                String image = c.getString(0);
                String video = c.getString(1);
                boolean isVideo = c.getInt(2) == 1;
                String currentThumb = !isEmpty(image) ? image : (isVideo ? video : null);
                if (!failedUrl.equals(currentThumb)) return false;
                // Keep video rows whose playback URL is still unexpired even if the preview died.
                if (isVideo && !isEmpty(video) && !MediaUrls.isExpired(video)) return false;
            }
            return db.delete(TABLE, COL_ID + "=?", new String[]{mediaId}) > 0;
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.deleteIfThumbUrlMatches failed", t);
            return false;
        }
    }

    public synchronized void clearAll() {
        try {
            getWritableDatabase().delete(TABLE, null, null);
        } catch (Throwable t) {
            Logger.printException(() -> "PikoInstantsDb.clearAll failed", t);
        }
    }
}

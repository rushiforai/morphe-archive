package app.morphe.extension.gphotos.mediascanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Persistent private SQLite index mirroring the Android MediaStore.Files schema.
 * Supports full SQL query execution (COUNT, MAX, row-value comparisons, IN clauses,
 * Bundle queryArgs, and URI-scoped queries) for seamless integration with Google Photos'
 * ContentResolverWrapper (wtr/wba), MediaStoreSync (alch/akbo), and AllPhotosScanConsumer (axak/avvj).
 */
public final class MediaScannerDatabase {
    public static final String DB_NAME = "morphe_gphotos_media_scanner.db";
    public static final String TABLE_ITEMS = "scanner_media_items";
    public static final String TABLE_META = "scanner_meta";

    public static final int SOURCE_NATIVE_MEDIASTORE = 1;
    public static final int SOURCE_FILESYSTEM = 2;
    public static final int SOURCE_SAF = 3;

    private static final String[] DEFAULT_PROJECTION = new String[]{
            "_id",
            "_data",
            "relative_path",
            "_display_name",
            "title",
            "mime_type",
            "media_type",
            "_size",
            "date_added",
            "date_modified",
            "datetaken",
            "generation_added",
            "generation_modified",
            "width",
            "height",
            "orientation",
            "duration",
            "bucket_id",
            "bucket_display_name",
            "latitude",
            "longitude",
            "is_pending",
            "is_trashed",
            "date_expires",
            "owner_package_name",
            "volume_name"
    };

    private static final Set<String> KNOWN_COLUMNS = new HashSet<>(Arrays.asList(
            "_id",
            "_data",
            "relative_path",
            "_display_name",
            "title",
            "mime_type",
            "media_type",
            "_size",
            "date_added",
            "date_modified",
            "datetaken",
            "generation_added",
            "generation_modified",
            "width",
            "height",
            "orientation",
            "duration",
            "bucket_id",
            "bucket_display_name",
            "latitude",
            "longitude",
            "is_pending",
            "is_trashed",
            "date_expires",
            "owner_package_name",
            "volume_name",
            "is_favorite",
            "is_download",
            "is_drm",
            "resolution",
            "description",
            "album",
            "artist",
            "xmp",
            "canonical_key",
            "real_file_path",
            "saf_uri",
            "source_type",
            "content_identity_hash",
            "last_seen_scan_id",
            "is_deleted"
    ));

    public static final class ScannedMediaRecord {
        public long id;
        public String dataPath;
        public String relativePath;
        public String displayName;
        public String title;
        public String mimeType;
        public int mediaType;
        public long sizeBytes;
        public long dateAddedSec;
        public long dateModifiedSec;
        public long dateTakenMs;
        public long generationAdded;
        public long generationModified;
        public int width;
        public int height;
        public int orientation;
        public long durationMs;
        public int bucketId;
        public String bucketDisplayName;
        public String canonicalKey;
        public String realFilePath;
        public String safUri;
        public int sourceType;
        public String contentIdentityHash;
        public long lastSeenScanId;
        public int isDeleted;
    }

    private static volatile MediaScannerDatabase instance;

    private final File dbFile;
    private final ReentrantReadWriteLock dbLock = new ReentrantReadWriteLock();
    private final ConcurrentHashMap<Long, ScannedMediaRecord> activeById = new ConcurrentHashMap<>();
    private volatile List<ScannedMediaRecord> activeSnapshot = Collections.emptyList();
    private SQLiteDatabase db;

    public MediaScannerDatabase(File dbFile) {
        this.dbFile = dbFile;
        ensureOpen();
    }

    public static synchronized MediaScannerDatabase getInstance(Context context) {
        if (instance == null) {
            File file = context.getDatabasePath(DB_NAME);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            instance = new MediaScannerDatabase(file);
        }
        return instance;
    }

    public static synchronized void setTestInstance(MediaScannerDatabase testDb) {
        if (instance != null && instance != testDb) {
            try {
                instance.close();
            } catch (Throwable ignored) {
            }
        }
        instance = testDb;
    }

    public SQLiteDatabase ensureOpen() {
        dbLock.writeLock().lock();
        try {
            if (db != null && db.isOpen()) {
                return db;
            }
            if (dbFile.getParentFile() != null && !dbFile.getParentFile().exists()) {
                dbFile.getParentFile().mkdirs();
            }
            db = SQLiteDatabase.openOrCreateDatabase(dbFile, null);
            try {
                db.enableWriteAheadLogging();
            } catch (Throwable ignored) {
            }
            initSchema(db);
            refreshInMemoryCacheLocked();
            return db;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    private void refreshInMemoryCacheLocked() {
        if (db == null || !db.isOpen()) return;
        activeById.clear();
        List<ScannedMediaRecord> snapshot = new ArrayList<>();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_ITEMS + " WHERE is_deleted = 0 ORDER BY date_modified DESC, _id DESC",
                null)) {
            if (c != null) {
                while (c.moveToNext()) {
                    ScannedMediaRecord rec = cursorToRecord(c);
                    activeById.put(rec.id, rec);
                    snapshot.add(rec);
                }
            }
        } catch (Throwable t) {
            Log.w(MediaScannerConfig.TAG, "Failed preloading in-memory scanner cache", t);
        }
        activeSnapshot = Collections.unmodifiableList(snapshot);
    }

    private void rebuildSnapshotFromActiveMap() {
        List<ScannedMediaRecord> list = new ArrayList<>(activeById.values());
        Collections.sort(list, (a, b) -> {
            int cmp = Long.compare(b.dateModifiedSec, a.dateModifiedSec);
            return cmp != 0 ? cmp : Long.compare(b.id, a.id);
        });
        activeSnapshot = Collections.unmodifiableList(list);
    }

    public void acquireWriteLockForTest() {
        dbLock.writeLock().lock();
    }

    public void releaseWriteLockForTest() {
        if (dbLock.isWriteLockedByCurrentThread()) {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Lock-free O(1) lookup of an active indexed record from the in-memory cache.
     */
    public ScannedMediaRecord getActiveRecordByIdFast(long id) {
        if (id <= 0L) return null;
        return activeById.get(id);
    }

    private static void initSchema(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_META + " ("
                + "meta_key TEXT PRIMARY KEY NOT NULL, "
                + "meta_value INTEGER NOT NULL"
                + ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ITEMS + " ("
                + "_id INTEGER PRIMARY KEY NOT NULL, "
                + "_data TEXT UNIQUE, "
                + "relative_path TEXT, "
                + "_display_name TEXT, "
                + "title TEXT, "
                + "mime_type TEXT, "
                + "media_type INTEGER NOT NULL DEFAULT 1, "
                + "_size INTEGER NOT NULL DEFAULT 0, "
                + "date_added INTEGER NOT NULL DEFAULT 0, "
                + "date_modified INTEGER NOT NULL DEFAULT 0, "
                + "datetaken INTEGER NOT NULL DEFAULT 0, "
                + "generation_added INTEGER NOT NULL DEFAULT 1, "
                + "generation_modified INTEGER NOT NULL DEFAULT 1, "
                + "width INTEGER NOT NULL DEFAULT 0, "
                + "height INTEGER NOT NULL DEFAULT 0, "
                + "orientation INTEGER NOT NULL DEFAULT 0, "
                + "duration INTEGER NOT NULL DEFAULT 0, "
                + "bucket_id INTEGER, "
                + "bucket_display_name TEXT, "
                + "latitude REAL, "
                + "longitude REAL, "
                + "is_pending INTEGER NOT NULL DEFAULT 0, "
                + "is_trashed INTEGER NOT NULL DEFAULT 0, "
                + "date_expires INTEGER, "
                + "owner_package_name TEXT, "
                + "volume_name TEXT NOT NULL DEFAULT 'external_primary', "
                + "is_favorite INTEGER NOT NULL DEFAULT 0, "
                + "is_download INTEGER NOT NULL DEFAULT 0, "
                + "is_drm INTEGER NOT NULL DEFAULT 0, "
                + "resolution TEXT, "
                + "description TEXT, "
                + "album TEXT, "
                + "artist TEXT, "
                + "xmp BLOB, "
                + "canonical_key TEXT UNIQUE NOT NULL, "
                + "real_file_path TEXT, "
                + "saf_uri TEXT, "
                + "source_type INTEGER NOT NULL DEFAULT 2, "
                + "content_identity_hash TEXT, "
                + "last_seen_scan_id INTEGER NOT NULL DEFAULT 0, "
                + "is_deleted INTEGER NOT NULL DEFAULT 0"
                + ");");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_scanner_date_mod_id "
                + "ON " + TABLE_ITEMS + "(is_deleted, date_modified DESC, _id DESC);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_scanner_gen_mod_id "
                + "ON " + TABLE_ITEMS + "(is_deleted, generation_modified DESC, _id DESC);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_scanner_media_type "
                + "ON " + TABLE_ITEMS + "(is_deleted, media_type);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_scanner_bucket "
                + "ON " + TABLE_ITEMS + "(is_deleted, bucket_id);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_scanner_identity "
                + "ON " + TABLE_ITEMS + "(is_deleted, _size, content_identity_hash);");
    }

    public long nextMetaCounter(String key, long initialBase) {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            long current = initialBase;
            try (Cursor c = sdb.rawQuery(
                    "SELECT meta_value FROM " + TABLE_META + " WHERE meta_key = ?",
                    new String[]{key})) {
                if (c != null && c.moveToFirst()) {
                    current = Math.max(initialBase, c.getLong(0));
                }
            }
            long next = current + 1L;
            ContentValues cv = new ContentValues();
            cv.put("meta_key", key);
            cv.put("meta_value", next);
            sdb.insertWithOnConflict(TABLE_META, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            return next;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public long nextSyntheticMediaId() {
        return nextMetaCounter("next_synthetic_id", MediaScannerConfig.SYNTHETIC_ID_BASE);
    }

    public long nextGenerationNumber() {
        return nextMetaCounter("generation_counter", 100L);
    }

    public long nextScanCycleId() {
        return nextMetaCounter("scan_cycle_id", 1L);
    }

    public int getActiveMediaCount() {
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE is_deleted = 0", null)) {
                if (c != null && c.moveToFirst()) {
                    return c.getInt(0);
                }
            }
            return 0;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    private SQLiteDatabase ensureOpenReadLocked() {
        if (db != null && db.isOpen()) {
            return db;
        }
        dbLock.readLock().unlock();
        try {
            return ensureOpen();
        } finally {
            dbLock.readLock().lock();
        }
    }

    public ScannedMediaRecord getRecordById(long id) {
        ScannedMediaRecord cached = activeById.get(id);
        if (cached != null) {
            return cached;
        }
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT * FROM " + TABLE_ITEMS + " WHERE _id = ? LIMIT 1",
                    new String[]{String.valueOf(id)})) {
                if (c != null && c.moveToFirst()) {
                    return cursorToRecord(c);
                }
            }
            return null;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    public ScannedMediaRecord getRecordByCanonicalKey(String canonicalKey) {
        if (TextUtils.isEmpty(canonicalKey)) return null;
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT * FROM " + TABLE_ITEMS + " WHERE canonical_key = ? LIMIT 1",
                    new String[]{canonicalKey})) {
                if (c != null && c.moveToFirst()) {
                    return cursorToRecord(c);
                }
            }
            return null;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    public ScannedMediaRecord getRecordByDataPath(String dataPath) {
        if (TextUtils.isEmpty(dataPath)) return null;
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT * FROM " + TABLE_ITEMS + " WHERE _data = ? LIMIT 1",
                    new String[]{dataPath})) {
                if (c != null && c.moveToFirst()) {
                    return cursorToRecord(c);
                }
            }
            return null;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    /**
     * Finds a candidate record that was moved or renamed in the current scan cycle:
     * queries candidates under readLock and releases the lock before performing File.exists() disk I/O
     * so UI queries never contend with filesystem existence checks.
     */
    public ScannedMediaRecord findMovedOrRenamedCandidate(
            long sizeBytes,
            String contentIdentityHash,
            long currentScanId
    ) {
        if (sizeBytes <= 0 || TextUtils.isEmpty(contentIdentityHash)) {
            return null;
        }
        List<ScannedMediaRecord> candidates = new ArrayList<>();
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT * FROM " + TABLE_ITEMS
                            + " WHERE _size = ? AND content_identity_hash = ? AND last_seen_scan_id < ?",
                    new String[]{
                            String.valueOf(sizeBytes),
                            contentIdentityHash,
                            String.valueOf(currentScanId)
                    })) {
                if (c != null) {
                    while (c.moveToNext()) {
                        candidates.add(cursorToRecord(c));
                    }
                }
            }
        } finally {
            dbLock.readLock().unlock();
        }

        // Perform File.exists() checks strictly outside any database lock
        for (ScannedMediaRecord candidate : candidates) {
            if (!TextUtils.isEmpty(candidate.realFilePath)) {
                File oldFile = new File(candidate.realFilePath);
                if (!oldFile.exists()) {
                    return candidate;
                }
            } else if (candidate.isDeleted == 1) {
                return candidate;
            }
        }
        return null;
    }

    public void upsertRecord(ScannedMediaRecord record) {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            ContentValues cv = recordToContentValues(record);
            sdb.insertWithOnConflict(TABLE_ITEMS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            if (record.isDeleted == 0) {
                activeById.put(record.id, record);
            } else {
                activeById.remove(record.id);
            }
            rebuildSnapshotFromActiveMap();
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public void markSeenInScan(long id, long scanId) {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            ContentValues cv = new ContentValues();
            cv.put("last_seen_scan_id", scanId);
            cv.put("is_deleted", 0);
            sdb.update(TABLE_ITEMS, cv, "_id = ?", new String[]{String.valueOf(id)});
            ScannedMediaRecord existing = activeById.get(id);
            if (existing != null) {
                existing.lastSeenScanId = scanId;
                existing.isDeleted = 0;
            } else {
                refreshInMemoryCacheLocked();
            }
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Marks any records from the given sourceType that were not seen in currentScanId as deleted,
     * and returns the count of newly deleted items.
     */
    public int markUnseenAsDeleted(int sourceType, long currentScanId) {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            long gen = nextGenerationNumber();
            ContentValues cv = new ContentValues();
            cv.put("is_deleted", 1);
            cv.put("generation_modified", gen);
            int affected = sdb.update(
                    TABLE_ITEMS,
                    cv,
                    "source_type = ? AND is_deleted = 0 AND last_seen_scan_id < ?",
                    new String[]{String.valueOf(sourceType), String.valueOf(currentScanId)}
            );
            if (affected > 0) {
                refreshInMemoryCacheLocked();
            }
            return affected;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Marks all records from a given sourceType as deleted (e.g., when storage or SAF permission is lost).
     */
    public int markAllSourceDeleted(int sourceType) {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            long gen = nextGenerationNumber();
            ContentValues cv = new ContentValues();
            cv.put("is_deleted", 1);
            cv.put("generation_modified", gen);
            int affected = sdb.update(
                    TABLE_ITEMS,
                    cv,
                    "source_type = ? AND is_deleted = 0",
                    new String[]{String.valueOf(sourceType)}
            );
            if (affected > 0) {
                refreshInMemoryCacheLocked();
            }
            return affected;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Executes a full MediaStore-compatible SQL query against scanner_media_items.
     */
    public Cursor queryMediaStore(
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder,
            Integer limitOverride,
            boolean matchPending,
            boolean matchTrashed
    ) {
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            return queryMediaStoreLocked(
                    sdb,
                    uri,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder,
                    limitOverride,
                    matchPending,
                    matchTrashed
            );
        } finally {
            dbLock.readLock().unlock();
        }
    }

    /**
     * Non-blocking query path for Android's Main UI / Backup-Settings threads:
     * serves single-item lookups lock-free from activeById, tries readLock for <= 15 ms,
     * and falls back immediately to the immutable in-memory snapshot if a background write lock is active.
     */
    public Cursor queryMediaStoreNonBlocking(
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder,
            Integer limitOverride,
            boolean matchPending,
            boolean matchTrashed
    ) {
        String path = uri != null && uri.getPath() != null ? uri.getPath() : "/external/file";
        long parsedUriId = parseTrailingUriId(path);
        if (parsedUriId >= 0L && TextUtils.isEmpty(selection)) {
            ScannedMediaRecord cached = activeById.get(parsedUriId);
            List<ScannedMediaRecord> single = cached != null
                    ? Collections.singletonList(cached)
                    : Collections.emptyList();
            return buildSnapshotCursor(uri, projection, single);
        }

        boolean locked = false;
        try {
            locked = dbLock.readLock().tryLock(15L, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        if (locked) {
            try {
                SQLiteDatabase sdb = (db != null && db.isOpen()) ? db : null;
                if (sdb != null) {
                    return queryMediaStoreLocked(
                            sdb,
                            uri,
                            projection,
                            selection,
                            selectionArgs,
                            sortOrder,
                            limitOverride,
                            matchPending,
                            matchTrashed
                    );
                }
            } finally {
                dbLock.readLock().unlock();
            }
        }
        return buildSnapshotCursor(uri, projection, activeSnapshot);
    }

    private Cursor queryMediaStoreLocked(
            SQLiteDatabase sdb,
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder,
            Integer limitOverride,
            boolean matchPending,
            boolean matchTrashed
    ) {
        String uriStr = uri != null ? uri.toString() : "content://media/external/file";
        String path = uri != null && uri.getPath() != null ? uri.getPath() : "/external/file";

        List<String> whereClauses = new ArrayList<>();
        List<String> bindArgs = new ArrayList<>();

        whereClauses.add("is_deleted = 0");

        // 1. Check media_type constraint implied by URI path (/images/media vs /video/media)
        if (path.contains("/images/media")) {
            whereClauses.add("media_type = " + MediaScannerConfig.MEDIA_TYPE_IMAGE);
        } else if (path.contains("/video/media")) {
            whereClauses.add("media_type = " + MediaScannerConfig.MEDIA_TYPE_VIDEO);
        }

        // 2. Check trailing numeric item ID in URI (e.g., content://media/external/file/900000001)
        long parsedUriId = parseTrailingUriId(path);
        if (parsedUriId >= 0L) {
            whereClauses.add("_id = ?");
            bindArgs.add(String.valueOf(parsedUriId));
        }

        // 3. Default pending / trashed filtering unless requested or explicitly in selection
        String selLower = selection != null ? selection.toLowerCase(Locale.US) : "";
        if (!matchPending && !selLower.contains("is_pending")) {
            whereClauses.add("is_pending = 0");
        }
        if (!matchTrashed && !selLower.contains("is_trashed")) {
            whereClauses.add("is_trashed = 0");
        }

        // 4. Caller's SQL selection & selectionArgs
        if (!TextUtils.isEmpty(selection)) {
            String normalizedSelection = selection.replace(
                    "(?, ?)",
                    "(CAST(? AS INTEGER), CAST(? AS INTEGER))"
            );
            whereClauses.add("(" + normalizedSelection + ")");
            if (selectionArgs != null) {
                Collections.addAll(bindArgs, selectionArgs);
            }
        }

        // 5. Build SELECT projection
        String[] effectiveProj = (projection != null && projection.length > 0)
                ? projection
                : DEFAULT_PROJECTION;
        StringBuilder selectCols = new StringBuilder();
        for (int i = 0; i < effectiveProj.length; i++) {
            if (i > 0) selectCols.append(", ");
            String col = effectiveProj[i];
            if (col == null || col.trim().isEmpty()) {
                selectCols.append("NULL");
                continue;
            }
            String trimmed = col.trim();
            if (KNOWN_COLUMNS.contains(trimmed)) {
                selectCols.append(trimmed);
            } else if (isSqlExpression(trimmed)) {
                selectCols.append(trimmed);
            } else {
                // Unknown bare column name: return NULL aliased to that column name
                String safeAlias = trimmed.replace("\"", "");
                selectCols.append("NULL AS \"").append(safeAlias).append("\"");
            }
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ").append(selectCols).append(" FROM ").append(TABLE_ITEMS);
        if (!whereClauses.isEmpty()) {
            sql.append(" WHERE ").append(TextUtils.join(" AND ", whereClauses));
        }

        // 6. Sort order and LIMIT
        String cleanSort = sortOrder != null ? sortOrder.trim() : "";
        boolean sortHasLimit = cleanSort.toUpperCase(Locale.US).contains("LIMIT ");
        if (!cleanSort.isEmpty()) {
            sql.append(" ORDER BY ").append(cleanSort);
        }

        Integer finalLimit = limitOverride;
        if (finalLimit == null && uri != null) {
            try {
                String qLimit = uri.getQueryParameter("limit");
                if (!TextUtils.isEmpty(qLimit)) {
                    finalLimit = Integer.parseInt(qLimit.trim());
                }
            } catch (Throwable ignored) {
            }
        }
        if (finalLimit != null && finalLimit > 0 && !sortHasLimit) {
            sql.append(" LIMIT ").append(finalLimit);
        }

        try {
            return sdb.rawQuery(sql.toString(), bindArgs.toArray(new String[0]));
        } catch (Throwable t) {
            Log.e(MediaScannerConfig.TAG, "SQL query error on URI " + uriStr + " SQL=" + sql, t);
            return new MatrixCursor(effectiveProj);
        }
    }

    /**
     * Unpacks Android 11+ (API 30+) Bundle queryArgs and delegates to queryMediaStore.
     */
    public Cursor queryMediaStoreWithBundle(
            Uri uri,
            String[] projection,
            Bundle queryArgs
    ) {
        return queryMediaStoreWithBundleInternal(uri, projection, queryArgs, false);
    }

    public Cursor queryMediaStoreWithBundleNonBlocking(
            Uri uri,
            String[] projection,
            Bundle queryArgs
    ) {
        return queryMediaStoreWithBundleInternal(uri, projection, queryArgs, true);
    }

    private Cursor queryMediaStoreWithBundleInternal(
            Uri uri,
            String[] projection,
            Bundle queryArgs,
            boolean nonBlocking
    ) {
        String selection = null;
        String[] selectionArgs = null;
        String sortOrder = null;
        Integer limit = null;
        boolean matchPending = false;
        boolean matchTrashed = false;

        if (queryArgs != null) {
            selection = queryArgs.getString("android:query-arg-sql-selection");
            selectionArgs = queryArgs.getStringArray("android:query-arg-sql-selection-args");
            sortOrder = queryArgs.getString("android:query-arg-sql-sort-order");
            if (queryArgs.containsKey("android:query-arg-limit")) {
                limit = queryArgs.getInt("android:query-arg-limit");
            }
            String groupBy = queryArgs.getString("android:query-arg-sql-group-by");
            if (!TextUtils.isEmpty(groupBy) && !TextUtils.isEmpty(selection)) {
                selection = selection + ") GROUP BY (" + groupBy;
            }
            int pendingMode = queryArgs.getInt("android:query-arg-match-pending", 0);
            int trashedMode = queryArgs.getInt("android:query-arg-match-trashed", 0);
            matchPending = (pendingMode == 1);
            matchTrashed = (trashedMode == 1);
        }

        if (nonBlocking) {
            return queryMediaStoreNonBlocking(
                    uri, projection, selection, selectionArgs, sortOrder, limit, matchPending, matchTrashed
            );
        }
        return queryMediaStore(
                uri, projection, selection, selectionArgs, sortOrder, limit, matchPending, matchTrashed
        );
    }

    private Cursor buildSnapshotCursor(Uri uri, String[] projection, List<ScannedMediaRecord> records) {
        String[] cols = (projection != null && projection.length > 0) ? projection : DEFAULT_PROJECTION;
        MatrixCursor mc = new MatrixCursor(cols, Math.max(1, records.size()));
        String path = uri != null && uri.getPath() != null ? uri.getPath() : "/external/file";
        boolean imagesOnly = path.contains("/images/media");
        boolean videosOnly = path.contains("/video/media");
        long filterId = parseTrailingUriId(path);

        for (ScannedMediaRecord r : records) {
            if (r == null || r.isDeleted != 0) continue;
            if (imagesOnly && r.mediaType != MediaScannerConfig.MEDIA_TYPE_IMAGE) continue;
            if (videosOnly && r.mediaType != MediaScannerConfig.MEDIA_TYPE_VIDEO) continue;
            if (filterId >= 0L && r.id != filterId) continue;

            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                row[i] = getRecordColumnValue(r, cols[i]);
            }
            mc.addRow(row);
        }
        return mc;
    }

    private static Object getRecordColumnValue(ScannedMediaRecord r, String rawCol) {
        if (rawCol == null) return null;
        String col = rawCol.trim();
        switch (col) {
            case "_id": return r.id;
            case "_data": return r.dataPath;
            case "relative_path": return r.relativePath;
            case "_display_name": return r.displayName;
            case "title": return r.title;
            case "mime_type": return r.mimeType;
            case "media_type": return r.mediaType;
            case "_size": return r.sizeBytes;
            case "date_added": return r.dateAddedSec;
            case "date_modified": return r.dateModifiedSec;
            case "datetaken": return r.dateTakenMs;
            case "generation_added": return r.generationAdded;
            case "generation_modified": return r.generationModified;
            case "width": return r.width;
            case "height": return r.height;
            case "orientation": return r.orientation;
            case "duration": return r.durationMs;
            case "bucket_id": return r.bucketId;
            case "bucket_display_name": return r.bucketDisplayName;
            case "is_pending": return 0;
            case "is_trashed": return 0;
            case "is_favorite": return 0;
            case "is_download": return 0;
            case "is_drm": return 0;
            case "volume_name": return "external_primary";
            case "resolution": return (r.width > 0 && r.height > 0) ? (r.width + "x" + r.height) : null;
            case "canonical_key": return r.canonicalKey;
            case "real_file_path": return r.realFilePath;
            case "saf_uri": return r.safUri;
            case "source_type": return r.sourceType;
            case "content_identity_hash": return r.contentIdentityHash;
            case "last_seen_scan_id": return r.lastSeenScanId;
            case "is_deleted": return r.isDeleted;
            default: return null;
        }
    }

    private static long parseTrailingUriId(String path) {
        if (TextUtils.isEmpty(path)) return -1L;
        int slash = path.lastIndexOf('/');
        if (slash < 0 || slash == path.length() - 1) return -1L;
        String lastSegment = path.substring(slash + 1);
        for (int i = 0; i < lastSegment.length(); i++) {
            char c = lastSegment.charAt(i);
            if (c < '0' || c > '9') return -1L;
        }
        try {
            return Long.parseLong(lastSegment);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    private static boolean isSqlExpression(String col) {
        return col.contains("(")
                || col.contains(")")
                || col.contains(" ")
                || col.contains("*")
                || col.contains("+")
                || col.contains("-");
    }

    private static ContentValues recordToContentValues(ScannedMediaRecord r) {
        ContentValues cv = new ContentValues();
        cv.put("_id", r.id);
        cv.put("_data", r.dataPath);
        cv.put("relative_path", r.relativePath);
        cv.put("_display_name", r.displayName);
        cv.put("title", r.title);
        cv.put("mime_type", r.mimeType);
        cv.put("media_type", r.mediaType);
        cv.put("_size", r.sizeBytes);
        cv.put("date_added", r.dateAddedSec);
        cv.put("date_modified", r.dateModifiedSec);
        cv.put("datetaken", r.dateTakenMs);
        cv.put("generation_added", r.generationAdded);
        cv.put("generation_modified", r.generationModified);
        cv.put("width", r.width);
        cv.put("height", r.height);
        cv.put("orientation", r.orientation);
        cv.put("duration", r.durationMs);
        cv.put("bucket_id", r.bucketId);
        cv.put("bucket_display_name", r.bucketDisplayName);
        cv.put("is_pending", 0);
        cv.put("is_trashed", 0);
        cv.put("volume_name", "external_primary");
        if (r.width > 0 && r.height > 0) {
            cv.put("resolution", r.width + "x" + r.height);
        }
        cv.put("canonical_key", r.canonicalKey);
        cv.put("real_file_path", r.realFilePath);
        cv.put("saf_uri", r.safUri);
        cv.put("source_type", r.sourceType);
        cv.put("content_identity_hash", r.contentIdentityHash);
        cv.put("last_seen_scan_id", r.lastSeenScanId);
        cv.put("is_deleted", r.isDeleted);
        return cv;
    }

    private static ScannedMediaRecord cursorToRecord(Cursor c) {
        ScannedMediaRecord r = new ScannedMediaRecord();
        r.id = getLong(c, "_id", 0L);
        r.dataPath = getString(c, "_data", null);
        r.relativePath = getString(c, "relative_path", null);
        r.displayName = getString(c, "_display_name", null);
        r.title = getString(c, "title", null);
        r.mimeType = getString(c, "mime_type", null);
        r.mediaType = getInt(c, "media_type", 1);
        r.sizeBytes = getLong(c, "_size", 0L);
        r.dateAddedSec = getLong(c, "date_added", 0L);
        r.dateModifiedSec = getLong(c, "date_modified", 0L);
        r.dateTakenMs = getLong(c, "datetaken", 0L);
        r.generationAdded = getLong(c, "generation_added", 1L);
        r.generationModified = getLong(c, "generation_modified", 1L);
        r.width = getInt(c, "width", 0);
        r.height = getInt(c, "height", 0);
        r.orientation = getInt(c, "orientation", 0);
        r.durationMs = getLong(c, "duration", 0L);
        r.bucketId = getInt(c, "bucket_id", 0);
        r.bucketDisplayName = getString(c, "bucket_display_name", null);
        r.canonicalKey = getString(c, "canonical_key", null);
        r.realFilePath = getString(c, "real_file_path", null);
        r.safUri = getString(c, "saf_uri", null);
        r.sourceType = getInt(c, "source_type", SOURCE_FILESYSTEM);
        r.contentIdentityHash = getString(c, "content_identity_hash", "");
        r.lastSeenScanId = getLong(c, "last_seen_scan_id", 0L);
        r.isDeleted = getInt(c, "is_deleted", 0);
        return r;
    }

    private static String getString(Cursor c, String col, String def) {
        int idx = c.getColumnIndex(col);
        return (idx >= 0 && !c.isNull(idx)) ? c.getString(idx) : def;
    }

    private static long getLong(Cursor c, String col, long def) {
        int idx = c.getColumnIndex(col);
        return (idx >= 0 && !c.isNull(idx)) ? c.getLong(idx) : def;
    }

    private static int getInt(Cursor c, String col, int def) {
        int idx = c.getColumnIndex(col);
        return (idx >= 0 && !c.isNull(idx)) ? c.getInt(idx) : def;
    }

    public void close() {
        dbLock.writeLock().lock();
        try {
            activeById.clear();
            activeSnapshot = Collections.emptyList();
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable ignored) {
                }
                db = null;
            }
        } finally {
            dbLock.writeLock().unlock();
        }
    }
}

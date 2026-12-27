package app.morphe.extension.gphotos.usbscanner;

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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * High-performance batched SQLite MediaStore mirror.
 * Fixes the O(N^2 log N) per-row snapshot rebuild bottleneck by executing batched
 * transactions and rebuilding the immutable UI snapshot once per batch/scan.
 * Preserves EXIF metadata on soft-deleted rows so replugging a USB pendrive restores
 * 10,000+ items in < 2 seconds without re-extracting metadata.
 */
public final class UsbScannerDatabase {
    public static final String DB_NAME = "morphe_usb_media_scanner.db";
    public static final String TABLE_ITEMS = "scanner_media_items";
    public static final String TABLE_META = "scanner_meta";

    public static final int SOURCE_NATIVE_MEDIASTORE = 1;
    public static final int SOURCE_FILESYSTEM = 2;
    public static final int SOURCE_SAF = 3;

    private static final String[] DEFAULT_PROJECTION = new String[]{
            "_id", "_data", "relative_path", "_display_name", "title",
            "mime_type", "media_type", "_size", "date_added", "date_modified",
            "datetaken", "generation_added", "generation_modified",
            "width", "height", "orientation", "duration",
            "bucket_id", "bucket_display_name", "latitude", "longitude",
            "is_pending", "is_trashed", "date_expires", "owner_package_name",
            "volume_name"
    };

    private static final Set<String> KNOWN_COLUMNS = new HashSet<>(Arrays.asList(
            "_id", "_data", "relative_path", "_display_name", "title",
            "mime_type", "media_type", "_size", "date_added", "date_modified",
            "datetaken", "generation_added", "generation_modified",
            "width", "height", "orientation", "duration",
            "bucket_id", "bucket_display_name", "latitude", "longitude",
            "is_pending", "is_trashed", "date_expires", "owner_package_name",
            "volume_name", "is_favorite", "is_download", "is_drm",
            "resolution", "description", "album", "artist", "xmp",
            "canonical_key", "real_file_path", "saf_uri", "saf_tree_uri",
            "source_type", "metadata_enriched", "last_seen_scan_id", "is_deleted"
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
        public String volumeName = "external_primary";
        public String canonicalKey;
        public String realFilePath;
        public String safUri;
        public String safTreeUri;
        public int sourceType;
        public int metadataEnriched;
        public long lastSeenScanId;
        public int isDeleted;
        public byte[] sha1Fingerprint;
    }

    public static final class DiffStub {
        public final long id;
        public final String canonicalKey;
        public final long sizeBytes;
        public final long dateModifiedSec;
        public final int isDeleted;
        public final String dataPath;
        public final String bucketDisplayName;
        public final String volumeName;
        public final long generationAdded;
        public final int metadataEnriched;

        public DiffStub(
                long id, String canonicalKey, long sizeBytes, long dateModifiedSec,
                int isDeleted, String dataPath, String bucketDisplayName, String volumeName,
                long generationAdded, int metadataEnriched
        ) {
            this.id = id;
            this.canonicalKey = canonicalKey;
            this.sizeBytes = sizeBytes;
            this.dateModifiedSec = dateModifiedSec;
            this.isDeleted = isDeleted;
            this.dataPath = dataPath;
            this.bucketDisplayName = bucketDisplayName;
            this.volumeName = volumeName;
            this.generationAdded = generationAdded;
            this.metadataEnriched = metadataEnriched;
        }
    }

    private static volatile UsbScannerDatabase instance;

    private final File dbFile;
    private final ReentrantReadWriteLock dbLock = new ReentrantReadWriteLock();
    private final ConcurrentHashMap<Long, ScannedMediaRecord> activeById = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> activeSizeByPath = new ConcurrentHashMap<>();
    private volatile List<ScannedMediaRecord> activeSnapshot = Collections.emptyList();
    private volatile boolean snapshotDirty = false;
    private SQLiteDatabase db;

    public UsbScannerDatabase(File dbFile) {
        this.dbFile = dbFile;
        ensureOpen();
    }

    public static synchronized UsbScannerDatabase getInstance(Context context) {
        if (instance == null) {
            File file = context.getDatabasePath(DB_NAME);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            instance = new UsbScannerDatabase(file);
        }
        return instance;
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
                db.execSQL("PRAGMA synchronous = NORMAL;");
                db.execSQL("PRAGMA temp_store = MEMORY;");
            } catch (Throwable ignored) {
            }
            initSchema(db);
            refreshInMemoryCacheLocked();
            return db;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    private SQLiteDatabase ensureOpenReadLocked() {
        if (db != null && db.isOpen()) return db;
        dbLock.readLock().unlock();
        try {
            return ensureOpen();
        } finally {
            dbLock.readLock().lock();
        }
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
                + "saf_tree_uri TEXT, "
                + "source_type INTEGER NOT NULL DEFAULT 2, "
                + "metadata_enriched INTEGER NOT NULL DEFAULT 0, "
                + "last_seen_scan_id INTEGER NOT NULL DEFAULT 0, "
                + "is_deleted INTEGER NOT NULL DEFAULT 0, "
                + "sha1_fingerprint BLOB"
                + ");");

        try {
            db.execSQL("ALTER TABLE " + TABLE_ITEMS + " ADD COLUMN sha1_fingerprint BLOB;");
        } catch (Throwable ignored) {
            // Column already exists on upgraded databases.
        }

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_usb_date_mod_id "
                + "ON " + TABLE_ITEMS + "(is_deleted, date_modified DESC, _id DESC);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_usb_gen_mod_id "
                + "ON " + TABLE_ITEMS + "(is_deleted, generation_modified DESC, _id DESC);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_usb_media_type "
                + "ON " + TABLE_ITEMS + "(is_deleted, media_type);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_usb_bucket "
                + "ON " + TABLE_ITEMS + "(is_deleted, bucket_id);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_usb_enrich "
                + "ON " + TABLE_ITEMS + "(is_deleted, metadata_enriched, date_modified DESC);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_usb_tree "
                + "ON " + TABLE_ITEMS + "(saf_tree_uri, is_deleted);");
    }

    private void refreshInMemoryCacheLocked() {
        if (db == null || !db.isOpen()) return;
        activeById.clear();
        activeSizeByPath.clear();
        List<ScannedMediaRecord> snapshot = new ArrayList<>();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_ITEMS + " WHERE is_deleted = 0 ORDER BY date_modified DESC, _id DESC",
                null)) {
            if (c != null) {
                while (c.moveToNext()) {
                    ScannedMediaRecord rec = cursorToRecord(c);
                    activeById.put(rec.id, rec);
                    if (!TextUtils.isEmpty(rec.dataPath) && rec.sizeBytes > 0L) {
                        activeSizeByPath.put(rec.dataPath, rec.sizeBytes);
                    }
                    snapshot.add(rec);
                }
            }
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Failed preloading in-memory scanner cache", t);
        }
        activeSnapshot = Collections.unmodifiableList(snapshot);
    }

    public void rebuildSnapshotNow() {
        List<ScannedMediaRecord> list = new ArrayList<>(activeById.values());
        Collections.sort(list, (a, b) -> {
            int cmp = Long.compare(b.dateModifiedSec, a.dateModifiedSec);
            return cmp != 0 ? cmp : Long.compare(b.id, a.id);
        });
        activeSnapshot = Collections.unmodifiableList(list);
        snapshotDirty = false;
    }

    public void rebuildSnapshotIfDirty() {
        if (snapshotDirty) {
            rebuildSnapshotNow();
        }
    }

    public ScannedMediaRecord getActiveRecordByIdFast(long id) {
        if (id <= 0L) return null;
        return activeById.get(id);
    }

    public long getSizeBytesByDataPathFast(String dataPath) {
        if (TextUtils.isEmpty(dataPath)) return 0L;
        Long v = activeSizeByPath.get(dataPath);
        return v != null ? v : 0L;
    }

    public long getMetaLong(String key, long def) {
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT meta_value FROM " + TABLE_META + " WHERE meta_key = ?",
                    new String[]{key})) {
                if (c != null && c.moveToFirst()) return c.getLong(0);
            }
            return def;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    public void setMetaLong(String key, long value) {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            ContentValues cv = new ContentValues(2);
            cv.put("meta_key", key);
            cv.put("meta_value", value);
            sdb.insertWithOnConflict(TABLE_META, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Bumps generation_modified on all active SAF rows ordered oldest->newest so newest items
     * receive the highest generation_modified (causing Google Photos to re-sync local_media
     * newest-first without wiping cached SHA-1 fingerprints in media_store_extension).
     */
    public int bumpActiveSafGenerationsNewestFirst() {
        List<ScannedMediaRecord> activeSaf = new ArrayList<>();
        for (ScannedMediaRecord r : activeById.values()) {
            if (r != null && r.isDeleted == 0 && r.sourceType == SOURCE_SAF) {
                activeSaf.add(r);
            }
        }
        if (activeSaf.isEmpty()) return 0;
        Collections.sort(activeSaf, (a, b) -> {
            long ta = a.dateTakenMs > 0L ? a.dateTakenMs : (a.dateModifiedSec * 1000L);
            long tb = b.dateTakenMs > 0L ? b.dateTakenMs : (b.dateModifiedSec * 1000L);
            int cmp = Long.compare(ta, tb);
            return cmp != 0 ? cmp : Long.compare(a.id, b.id);
        });
        long genStart = allocateGenerationRange(activeSaf.size());
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try {
                long gen = genStart;
                ContentValues cv = new ContentValues(1);
                String[] arg = new String[1];
                for (ScannedMediaRecord r : activeSaf) {
                    cv.put("generation_modified", gen);
                    arg[0] = String.valueOf(r.id);
                    sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                    r.generationModified = gen;
                    gen++;
                }
                sdb.setTransactionSuccessful();
            } finally {
                sdb.endTransaction();
            }
            snapshotDirty = true;
            return activeSaf.size();
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public long allocateMetaRange(String key, long initialBase, long count) {
        if (count <= 0L) return initialBase;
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
            long firstAllocated = current + 1L;
            long newTop = current + count;
            ContentValues cv = new ContentValues();
            cv.put("meta_key", key);
            cv.put("meta_value", newTop);
            sdb.insertWithOnConflict(TABLE_META, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            return firstAllocated;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public long nextScanCycleId() {
        return allocateMetaRange("scan_cycle_id", 1L, 1L);
    }

    public long nextGenerationNumber() {
        return allocateMetaRange("generation_counter", 100L, 1L);
    }

    public long allocateSyntheticIdRange(int count) {
        return allocateMetaRange("next_synthetic_id", UsbScannerConfig.SYNTHETIC_ID_BASE, count);
    }

    public long allocateGenerationRange(int count) {
        return allocateMetaRange("generation_counter", 100L, count);
    }

    /**
     * Lightweight diff map (only 9 scalar columns instead of SELECT *) for Phase 1 diffing
     * and instant replug restore — drastically cuts RAM & GC on 50k-250k file drives.
     */
    public Map<String, DiffStub> loadDiffStubsForSource(int sourceType) {
        Map<String, DiffStub> map = new HashMap<>();
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT _id, canonical_key, _size, date_modified, is_deleted, "
                            + "_data, bucket_display_name, volume_name, generation_added, metadata_enriched "
                            + "FROM " + TABLE_ITEMS + " WHERE source_type = ?",
                    new String[]{String.valueOf(sourceType)})) {
                if (c != null) {
                    while (c.moveToNext()) {
                        String key = c.getString(1);
                        if (!TextUtils.isEmpty(key)) {
                            map.put(key, new DiffStub(
                                    c.getLong(0), key, c.getLong(2), c.getLong(3),
                                    c.getInt(4), c.getString(5), c.getString(6), c.getString(7),
                                    c.getLong(8), c.getInt(9)
                            ));
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Failed loading lightweight diff stubs", t);
        } finally {
            dbLock.readLock().unlock();
        }
        return map;
    }

    /**
     * Batched restore of soft-deleted rows (instant replug restore keeping cached EXIF!).
     */
    public void restoreBatch(List<ScannedMediaRecord> records, long scanId) {
        if (records == null || records.isEmpty()) return;
        long genStart = allocateGenerationRange(records.size());
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try {
                long gen = genStart;
                String[] arg = new String[1];
                for (ScannedMediaRecord rec : records) {
                    ContentValues cv = new ContentValues();
                    cv.put("is_deleted", 0);
                    cv.put("last_seen_scan_id", scanId);
                    cv.put("generation_modified", gen);
                    if (!TextUtils.isEmpty(rec.dataPath)) cv.put("_data", rec.dataPath);
                    if (!TextUtils.isEmpty(rec.relativePath)) cv.put("relative_path", rec.relativePath);
                    if (rec.bucketId != 0) cv.put("bucket_id", rec.bucketId);
                    if (!TextUtils.isEmpty(rec.bucketDisplayName)) cv.put("bucket_display_name", rec.bucketDisplayName);
                    if (!TextUtils.isEmpty(rec.volumeName)) cv.put("volume_name", rec.volumeName);
                    if (!TextUtils.isEmpty(rec.safTreeUri)) cv.put("saf_tree_uri", rec.safTreeUri);
                    arg[0] = String.valueOf(rec.id);
                    sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                    gen++;
                }
                sdb.setTransactionSuccessful();
            } finally {
                sdb.endTransaction();
            }
            refreshInMemoryCacheLocked();
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Batched upsert inside a single SQLite transaction.
     * Defers expensive full-list snapshot sorting until rebuildSnapshotIfDirty() at end of scan!
     */
    public void upsertBatch(List<ScannedMediaRecord> records) {
        if (records == null || records.isEmpty()) return;
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try {
                for (ScannedMediaRecord rec : records) {
                    ContentValues cv = recordToContentValues(rec);
                    sdb.insertWithOnConflict(TABLE_ITEMS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                    if (rec.isDeleted == 0) {
                        activeById.put(rec.id, rec);
                        if (!TextUtils.isEmpty(rec.dataPath) && rec.sizeBytes > 0L) {
                            activeSizeByPath.put(rec.dataPath, rec.sizeBytes);
                        }
                    } else {
                        activeById.remove(rec.id);
                        if (!TextUtils.isEmpty(rec.dataPath)) {
                            activeSizeByPath.remove(rec.dataPath);
                        }
                    }
                }
                sdb.setTransactionSuccessful();
            } finally {
                sdb.endTransaction();
            }
            snapshotDirty = true;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Batched update of last_seen_scan_id for unchanged active rows (single SQLite transaction).
     */
    public void markSeenBatch(List<Long> ids, long scanId) {
        if (ids == null || ids.isEmpty()) return;
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try {
                ContentValues cv = new ContentValues(1);
                cv.put("last_seen_scan_id", scanId);
                String[] arg = new String[1];
                for (Long id : ids) {
                    if (id == null) continue;
                    arg[0] = String.valueOf(id);
                    sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                    ScannedMediaRecord existing = activeById.get(id);
                    if (existing != null) {
                        existing.lastSeenScanId = scanId;
                    }
                }
                sdb.setTransactionSuccessful();
            } finally {
                sdb.endTransaction();
            }
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    /**
     * Batched Phase 2 metadata update: only bumps generation_modified when EXIF meaningfully
     * changed dimensions, orientation, duration, or dateTaken (>60s difference from Phase 1),
     * preventing unnecessary Google Photos MediaStore re-sync churn.
     * Returns count of rows whose generation_modified was bumped.
     */
    public int updateMetadataBatch(List<ScannedMediaRecord> enrichedRecords) {
        if (enrichedRecords == null || enrichedRecords.isEmpty()) return 0;
        int meaningfulChanges = 0;
        long genStart = allocateGenerationRange(enrichedRecords.size());
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try {
                long gen = genStart;
                String[] arg = new String[1];
                for (ScannedMediaRecord rec : enrichedRecords) {
                    ScannedMediaRecord prev = activeById.get(rec.id);
                    boolean changed = (prev == null)
                            || (rec.width > 0 && rec.width != prev.width)
                            || (rec.height > 0 && rec.height != prev.height)
                            || (rec.orientation != prev.orientation)
                            || (rec.durationMs > 0L && rec.durationMs != prev.durationMs)
                            || (rec.dateTakenMs > 0L && Math.abs(rec.dateTakenMs - prev.dateTakenMs) > 60_000L);

                    ContentValues cv = new ContentValues();
                    cv.put("width", rec.width);
                    cv.put("height", rec.height);
                    cv.put("orientation", rec.orientation);
                    cv.put("datetaken", rec.dateTakenMs);
                    cv.put("duration", rec.durationMs);
                    cv.put("metadata_enriched", 1);
                    if (rec.width > 0 && rec.height > 0) {
                        cv.put("resolution", rec.width + "x" + rec.height);
                    }
                    if (changed) {
                        cv.put("generation_modified", gen);
                        rec.generationModified = gen;
                        gen++;
                        meaningfulChanges++;
                    }
                    rec.metadataEnriched = 1;

                    arg[0] = String.valueOf(rec.id);
                    sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);

                    if (prev != null) {
                        prev.width = rec.width;
                        prev.height = rec.height;
                        prev.orientation = rec.orientation;
                        prev.dateTakenMs = rec.dateTakenMs;
                        prev.durationMs = rec.durationMs;
                        if (changed) prev.generationModified = rec.generationModified;
                        prev.metadataEnriched = 1;
                    }
                }
                sdb.setTransactionSuccessful();
            } finally {
                sdb.endTransaction();
            }
            if (meaningfulChanges > 0) {
                snapshotDirty = true;
            }
            return meaningfulChanges;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public List<ScannedMediaRecord> queryUnenrichedBatch(int limit) {
        List<ScannedMediaRecord> out = new ArrayList<>();
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT * FROM " + TABLE_ITEMS
                            + " WHERE is_deleted = 0 AND metadata_enriched = 0"
                            + " ORDER BY date_modified DESC, _id DESC LIMIT " + Math.max(1, limit),
                    null)) {
                if (c != null) {
                    while (c.moveToNext()) {
                        out.add(cursorToRecord(c));
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Failed querying unenriched items", t);
        } finally {
            dbLock.readLock().unlock();
        }
        return out;
    }

    public int countUnenrichedActive() {
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE is_deleted = 0 AND metadata_enriched = 0",
                    null)) {
                if (c != null && c.moveToFirst()) return c.getInt(0);
            }
            return 0;
        } finally {
            dbLock.readLock().unlock();
        }
    }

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
     * Instant (~10ms) soft-delete for a specific ejected/unmounted USB/SD volume UUID.
     * Skips a full Phase 1 directory walk and preserves EXIF metadata for instant replug restore.
     */
    public int markVolumeDeletedFast(String volumeUuid) {
        if (TextUtils.isEmpty(volumeUuid)) return 0;
        String cleanUuid = volumeUuid.replace(":", "").replace("/", "").trim();
        if (cleanUuid.isEmpty()) return 0;

        long startMs = System.currentTimeMillis();
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            long gen = nextGenerationNumber();
            ContentValues cv = new ContentValues(2);
            cv.put("is_deleted", 1);
            cv.put("generation_modified", gen);

            String safPattern = "%/" + cleanUuid + "%";
            String dataPattern = "/storage/" + cleanUuid + "/%";
            int affected = sdb.update(
                    TABLE_ITEMS,
                    cv,
                    "is_deleted = 0 AND (saf_tree_uri LIKE ? OR _data LIKE ?)",
                    new String[]{safPattern, dataPattern}
            );
            if (affected > 0) {
                String uuidLower = cleanUuid.toLowerCase(Locale.US);
                String dataPrefixLower = ("/storage/" + cleanUuid + "/").toLowerCase(Locale.US);
                for (Map.Entry<Long, ScannedMediaRecord> entry : activeById.entrySet()) {
                    ScannedMediaRecord r = entry.getValue();
                    if (r == null) continue;
                    boolean matchTree = r.safTreeUri != null && r.safTreeUri.toLowerCase(Locale.US).contains(uuidLower);
                    boolean matchData = r.dataPath != null && r.dataPath.toLowerCase(Locale.US).startsWith(dataPrefixLower);
                    if (matchTree || matchData) {
                        activeById.remove(entry.getKey());
                        if (!TextUtils.isEmpty(r.dataPath)) {
                            activeSizeByPath.remove(r.dataPath);
                        }
                    }
                }
                rebuildSnapshotNow();
                Log.i(UsbScannerConfig.TAG, "Instant eject: marked " + affected
                        + " items deleted for volume " + cleanUuid
                        + " in " + (System.currentTimeMillis() - startMs) + "ms");
            }
            return affected;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public int deleteRecordsForSafTree(String treeUriStr) {
        if (TextUtils.isEmpty(treeUriStr)) return 0;
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            int affected = sdb.delete(TABLE_ITEMS, "saf_tree_uri = ?", new String[]{treeUriStr});
            if (affected > 0) {
                refreshInMemoryCacheLocked();
            }
            return affected;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public void resetAllMetadataEnrichedFlag() {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            ContentValues cv = new ContentValues(1);
            cv.put("metadata_enriched", 0);
            sdb.update(TABLE_ITEMS, cv, "source_type != ?", new String[]{String.valueOf(SOURCE_NATIVE_MEDIASTORE)});
            refreshInMemoryCacheLocked();
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public int getActiveMediaCount() {
        return activeById.size();
    }

    public int getActiveCountForSafTree(String treeUriStr) {
        if (TextUtils.isEmpty(treeUriStr)) return 0;
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE saf_tree_uri = ? AND is_deleted = 0",
                    new String[]{treeUriStr})) {
                if (c != null && c.moveToFirst()) return c.getInt(0);
            }
            return 0;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    public int getActiveCountBySource(int sourceType) {
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE source_type = ? AND is_deleted = 0",
                    new String[]{String.valueOf(sourceType)})) {
                if (c != null && c.moveToFirst()) return c.getInt(0);
            }
            return 0;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    /**
     * Persists a batch of 20-byte SHA-1 content fingerprints in a single SQLite transaction
     * so replugging a USB drive restores dedup_keys instantaneously without re-reading the drive.
     * For rows in {@code bumpGenIds} (newly hashed items transitioning from unhashed -> hashed),
     * bumps generation_modified ONCE so Google Photos immediately flips local_media from fake:<id>
     * to the real dedup_key without waiting ~10-25 minutes for DatabaseProcessorJobService.
     *
     * @return number of newly hashed active rows whose generation_modified was bumped.
     */
    public int updateSha1FingerprintsBatch(Map<Long, byte[]> updates, Set<Long> bumpGenIds) {
        if (updates == null || updates.isEmpty()) return 0;
        int toBump = 0;
        if (bumpGenIds != null && !bumpGenIds.isEmpty()) {
            for (Long id : bumpGenIds) {
                if (id != null && updates.containsKey(id)) toBump++;
            }
        }
        long genCursor = toBump > 0 ? allocateGenerationRange(toBump) : 0L;
        int bumpedCount = 0;

        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try {
                String[] arg = new String[1];
                for (Map.Entry<Long, byte[]> entry : updates.entrySet()) {
                    Long id = entry.getKey();
                    byte[] hash = entry.getValue();
                    if (id == null || id <= 0L || hash == null || hash.length != 20) continue;
                    boolean shouldBump = toBump > 0 && bumpGenIds != null && bumpGenIds.contains(id);
                    ContentValues cv = new ContentValues(shouldBump ? 2 : 1);
                    cv.put("sha1_fingerprint", hash);
                    long newGen = 0L;
                    if (shouldBump) {
                        newGen = genCursor++;
                        cv.put("generation_modified", newGen);
                        bumpedCount++;
                    }
                    arg[0] = String.valueOf(id);
                    sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                    ScannedMediaRecord prev = activeById.get(id);
                    if (prev != null) {
                        prev.sha1Fingerprint = hash;
                        if (shouldBump) {
                            prev.generationModified = newGen;
                        }
                    }
                }
                sdb.setTransactionSuccessful();
            } finally {
                sdb.endTransaction();
            }
            if (bumpedCount > 0) {
                snapshotDirty = true;
            }
            return bumpedCount;
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Failed persisting SHA-1 fingerprint batch", t);
            return 0;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public int getActiveExternalCount() {
        int count = 0;
        for (ScannedMediaRecord r : activeById.values()) {
            if (r != null && r.isDeleted == 0 && r.sourceType != SOURCE_NATIVE_MEDIASTORE) {
                count++;
            }
        }
        return count;
    }

    public int getActiveExternalCachedSha1Count() {
        int count = 0;
        for (ScannedMediaRecord r : activeById.values()) {
            if (r != null && r.isDeleted == 0 && r.sourceType != SOURCE_NATIVE_MEDIASTORE
                    && r.sha1Fingerprint != null && r.sha1Fingerprint.length == 20) {
                count++;
            }
        }
        return count;
    }

    public int getActiveExternalCountForBuckets(Set<Integer> bucketIds, boolean includeDcimCamera) {
        if ((bucketIds == null || bucketIds.isEmpty()) && !includeDcimCamera) return 0;
        int count = 0;
        for (ScannedMediaRecord r : activeById.values()) {
            if (r != null && r.isDeleted == 0 && r.sourceType != SOURCE_NATIVE_MEDIASTORE
                    && matchesBackupFilter(r, bucketIds, includeDcimCamera)) {
                count++;
            }
        }
        return count;
    }

    public int getActiveExternalCachedSha1CountForBuckets(Set<Integer> bucketIds, boolean includeDcimCamera) {
        if ((bucketIds == null || bucketIds.isEmpty()) && !includeDcimCamera) return 0;
        int count = 0;
        for (ScannedMediaRecord r : activeById.values()) {
            if (r != null && r.isDeleted == 0 && r.sourceType != SOURCE_NATIVE_MEDIASTORE
                    && r.sha1Fingerprint != null && r.sha1Fingerprint.length == 20
                    && matchesBackupFilter(r, bucketIds, includeDcimCamera)) {
                count++;
            }
        }
        return count;
    }

    private static boolean matchesBackupFilter(
            ScannedMediaRecord r, Set<Integer> bucketIds, boolean includeDcimCamera
    ) {
        if (bucketIds != null && bucketIds.contains(r.bucketId)) return true;
        if (includeDcimCamera && r.relativePath != null
                && r.relativePath.toLowerCase(Locale.US).contains("dcim/camera")) {
            return true;
        }
        return false;
    }

    /**
     * Bumps generation_modified newest-first on active unhashed external items.
     * Pass {@code bucketIds != null} to target specific newly backup-enabled folders,
     * or {@code null} to target all active unhashed external items.
     */
    public int bumpUnhashedExternalGenerations(Set<Integer> bucketIds) {
        List<ScannedMediaRecord> targets = new ArrayList<>();
        for (ScannedMediaRecord r : activeById.values()) {
            if (r == null || r.isDeleted != 0 || r.sourceType == SOURCE_NATIVE_MEDIASTORE) continue;
            if (r.sha1Fingerprint != null && r.sha1Fingerprint.length == 20) continue;
            if (bucketIds != null && !bucketIds.contains(r.bucketId)) continue;
            targets.add(r);
        }
        if (targets.isEmpty()) return 0;
        Collections.sort(targets, (a, b) -> {
            long ta = a.dateTakenMs > 0L ? a.dateTakenMs : (a.dateModifiedSec * 1000L);
            long tb = b.dateTakenMs > 0L ? b.dateTakenMs : (b.dateModifiedSec * 1000L);
            int cmp = Long.compare(ta, tb);
            return cmp != 0 ? cmp : Long.compare(a.id, b.id);
        });
        long gen = allocateGenerationRange(targets.size());
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try {
                ContentValues cv = new ContentValues(1);
                String[] arg = new String[1];
                for (ScannedMediaRecord r : targets) {
                    cv.put("generation_modified", gen);
                    arg[0] = String.valueOf(r.id);
                    sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                    r.generationModified = gen;
                    gen++;
                }
                sdb.setTransactionSuccessful();
            } finally {
                sdb.endTransaction();
            }
            snapshotDirty = true;
            return targets.size();
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Failed bumping unhashed generations for backup folders", t);
            return 0;
        } finally {
            dbLock.writeLock().unlock();
        }
    }

    public int getCachedSha1Count() {
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE sha1_fingerprint IS NOT NULL",
                    null)) {
                if (c != null && c.moveToFirst()) return c.getInt(0);
            }
            return 0;
        } catch (Throwable ignored) {
            return 0;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    public ScannedMediaRecord getRecordById(long id) {
        ScannedMediaRecord cached = activeById.get(id);
        if (cached != null) return cached;
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            try (Cursor c = sdb.rawQuery(
                    "SELECT * FROM " + TABLE_ITEMS + " WHERE _id = ? LIMIT 1",
                    new String[]{String.valueOf(id)})) {
                if (c != null && c.moveToFirst()) return cursorToRecord(c);
            }
            return null;
        } finally {
            dbLock.readLock().unlock();
        }
    }

    // ==================== MediaStore-Compatible SQL Queries ====================

    public Cursor queryMediaStore(
            Uri uri, String[] projection, String selection, String[] selectionArgs,
            String sortOrder, Integer limitOverride, boolean matchPending, boolean matchTrashed
    ) {
        dbLock.readLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpenReadLocked();
            return queryMediaStoreLocked(sdb, uri, projection, selection, selectionArgs,
                    sortOrder, limitOverride, matchPending, matchTrashed);
        } finally {
            dbLock.readLock().unlock();
        }
    }

    public Cursor queryMediaStoreNonBlocking(
            Uri uri, String[] projection, String selection, String[] selectionArgs,
            String sortOrder, Integer limitOverride, boolean matchPending, boolean matchTrashed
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
                    return queryMediaStoreLocked(sdb, uri, projection, selection, selectionArgs,
                            sortOrder, limitOverride, matchPending, matchTrashed);
                }
            } finally {
                dbLock.readLock().unlock();
            }
        }
        if (snapshotDirty && activeSnapshot.isEmpty() && !activeById.isEmpty()) {
            rebuildSnapshotNow();
        }
        return buildSnapshotCursor(uri, projection, activeSnapshot);
    }

    public Cursor queryMediaStoreWithBundle(Uri uri, String[] projection, Bundle queryArgs) {
        return queryMediaStoreWithBundleInternal(uri, projection, queryArgs, false);
    }

    public Cursor queryMediaStoreWithBundleNonBlocking(Uri uri, String[] projection, Bundle queryArgs) {
        return queryMediaStoreWithBundleInternal(uri, projection, queryArgs, true);
    }

    private Cursor queryMediaStoreWithBundleInternal(
            Uri uri, String[] projection, Bundle queryArgs, boolean nonBlocking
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
            matchPending = queryArgs.getInt("android:query-arg-match-pending", 0) == 1;
            matchTrashed = queryArgs.getInt("android:query-arg-match-trashed", 0) == 1;
        }

        if (nonBlocking) {
            return queryMediaStoreNonBlocking(uri, projection, selection, selectionArgs,
                    sortOrder, limit, matchPending, matchTrashed);
        }
        return queryMediaStore(uri, projection, selection, selectionArgs,
                sortOrder, limit, matchPending, matchTrashed);
    }

    private Cursor queryMediaStoreLocked(
            SQLiteDatabase sdb, Uri uri, String[] projection, String selection,
            String[] selectionArgs, String sortOrder, Integer limitOverride,
            boolean matchPending, boolean matchTrashed
    ) {
        String uriStr = uri != null ? uri.toString() : "content://media/external/file";
        String path = uri != null && uri.getPath() != null ? uri.getPath() : "/external/file";

        List<String> whereClauses = new ArrayList<>();
        List<String> bindArgs = new ArrayList<>();

        whereClauses.add("is_deleted = 0");

        if (path.contains("/images/media")) {
            whereClauses.add("media_type = " + UsbScannerConfig.MEDIA_TYPE_IMAGE);
        } else if (path.contains("/video/media")) {
            whereClauses.add("media_type = " + UsbScannerConfig.MEDIA_TYPE_VIDEO);
        }

        long parsedUriId = parseTrailingUriId(path);
        if (parsedUriId >= 0L) {
            whereClauses.add("_id = ?");
            bindArgs.add(String.valueOf(parsedUriId));
        }

        String selLower = selection != null ? selection.toLowerCase(Locale.US) : "";
        if (!matchPending && !selLower.contains("is_pending")) {
            whereClauses.add("is_pending = 0");
        }
        if (!matchTrashed && !selLower.contains("is_trashed")) {
            whereClauses.add("is_trashed = 0");
        }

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

        String[] effectiveProj = (projection != null && projection.length > 0)
                ? projection : DEFAULT_PROJECTION;
        StringBuilder selectCols = new StringBuilder();
        for (int i = 0; i < effectiveProj.length; i++) {
            if (i > 0) selectCols.append(", ");
            String col = effectiveProj[i];
            if (col == null || col.trim().isEmpty()) {
                selectCols.append("NULL");
                continue;
            }
            String trimmed = col.trim();
            if (KNOWN_COLUMNS.contains(trimmed) || isSqlExpression(trimmed)) {
                selectCols.append(trimmed);
            } else {
                String safeAlias = trimmed.replace("\"", "");
                selectCols.append("NULL AS \"").append(safeAlias).append("\"");
            }
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ").append(selectCols).append(" FROM ").append(TABLE_ITEMS);
        if (!whereClauses.isEmpty()) {
            sql.append(" WHERE ").append(TextUtils.join(" AND ", whereClauses));
        }

        String cleanSort = sortOrder != null ? sortOrder.trim() : "";
        boolean sortHasLimit = cleanSort.toUpperCase(Locale.US).contains("LIMIT ");
        if (!cleanSort.isEmpty()) {
            sql.append(" ORDER BY ").append(cleanSort);
        }

        Integer finalLimit = limitOverride;
        if (finalLimit == null && uri != null) {
            try {
                String qLimit = uri.getQueryParameter("limit");
                if (!TextUtils.isEmpty(qLimit)) finalLimit = Integer.parseInt(qLimit.trim());
            } catch (Throwable ignored) {
            }
        }
        if (finalLimit != null && finalLimit > 0 && !sortHasLimit) {
            sql.append(" LIMIT ").append(finalLimit);
        }

        try {
            return sdb.rawQuery(sql.toString(), bindArgs.toArray(new String[0]));
        } catch (Throwable t) {
            Log.e(UsbScannerConfig.TAG, "SQL query error on URI " + uriStr + " SQL=" + sql, t);
            return new MatrixCursor(effectiveProj);
        }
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
            if (imagesOnly && r.mediaType != UsbScannerConfig.MEDIA_TYPE_IMAGE) continue;
            if (videosOnly && r.mediaType != UsbScannerConfig.MEDIA_TYPE_VIDEO) continue;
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
        switch (rawCol.trim()) {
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
            case "volume_name": return !TextUtils.isEmpty(r.volumeName) ? r.volumeName : "external_primary";
            case "resolution": return (r.width > 0 && r.height > 0) ? (r.width + "x" + r.height) : null;
            default: return null;
        }
    }

    private static long parseTrailingUriId(String path) {
        if (TextUtils.isEmpty(path)) return -1L;
        int slash = path.lastIndexOf('/');
        if (slash < 0 || slash == path.length() - 1) return -1L;
        String last = path.substring(slash + 1);
        for (int i = 0; i < last.length(); i++) {
            char c = last.charAt(i);
            if (c < '0' || c > '9') return -1L;
        }
        try {
            return Long.parseLong(last);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    private static boolean isSqlExpression(String col) {
        return col.contains("(") || col.contains(")") || col.contains(" ")
                || col.contains("*") || col.contains("+") || col.contains("-");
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
        cv.put("volume_name", !TextUtils.isEmpty(r.volumeName) ? r.volumeName : "external_primary");
        if (r.width > 0 && r.height > 0) {
            cv.put("resolution", r.width + "x" + r.height);
        }
        cv.put("canonical_key", r.canonicalKey);
        cv.put("real_file_path", r.realFilePath);
        cv.put("saf_uri", r.safUri);
        cv.put("saf_tree_uri", r.safTreeUri);
        cv.put("source_type", r.sourceType);
        cv.put("metadata_enriched", r.metadataEnriched);
        cv.put("last_seen_scan_id", r.lastSeenScanId);
        cv.put("is_deleted", r.isDeleted);
        if (r.sha1Fingerprint != null && r.sha1Fingerprint.length == 20) {
            cv.put("sha1_fingerprint", r.sha1Fingerprint);
        } else {
            cv.putNull("sha1_fingerprint");
        }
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
        r.volumeName = getString(c, "volume_name", "external_primary");
        r.canonicalKey = getString(c, "canonical_key", null);
        r.realFilePath = getString(c, "real_file_path", null);
        r.safUri = getString(c, "saf_uri", null);
        r.safTreeUri = getString(c, "saf_tree_uri", null);
        r.sourceType = getInt(c, "source_type", SOURCE_FILESYSTEM);
        r.metadataEnriched = getInt(c, "metadata_enriched", 0);
        r.lastSeenScanId = getLong(c, "last_seen_scan_id", 0L);
        r.isDeleted = getInt(c, "is_deleted", 0);
        r.sha1Fingerprint = getBlob(c, "sha1_fingerprint");
        return r;
    }

    private static byte[] getBlob(Cursor c, String col) {
        int idx = c.getColumnIndex(col);
        return (idx >= 0 && !c.isNull(idx)) ? c.getBlob(idx) : null;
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
}

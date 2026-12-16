package app.morphe.extension.gphotos.usbscanner;

import android.content.*;
import android.database.*;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** High-performance batched SQLite MediaStore mirror preserving EXIF/SHA-1 across USB ejects. */
public final class UsbScannerDatabase {
    public static final String DB_NAME = "morphe_usb_media_scanner.db", TABLE_ITEMS = "scanner_media_items", TABLE_META = "scanner_meta";
    public static final int SOURCE_NATIVE_MEDIASTORE = 1, SOURCE_FILESYSTEM = 2, SOURCE_SAF = 3;

    private static final String[] DEFAULT_PROJECTION = {
            "_id", "_data", "relative_path", "_display_name", "title", "mime_type", "media_type",
            "_size", "date_added", "date_modified", "datetaken", "generation_added", "generation_modified",
            "width", "height", "orientation", "duration", "bucket_id", "bucket_display_name",
            "latitude", "longitude", "is_pending", "is_trashed", "date_expires", "owner_package_name", "volume_name"
    };
    private static final Set<String> KNOWN_COLUMNS = new HashSet<>(Arrays.asList(
            "_id", "_data", "relative_path", "_display_name", "title", "mime_type", "media_type", "_size",
            "date_added", "date_modified", "datetaken", "generation_added", "generation_modified",
            "width", "height", "orientation", "duration", "bucket_id", "bucket_display_name",
            "latitude", "longitude", "is_pending", "is_trashed", "date_expires", "owner_package_name",
            "volume_name", "is_favorite", "is_download", "is_drm", "resolution", "description", "album",
            "artist", "xmp", "canonical_key", "real_file_path", "saf_uri", "saf_tree_uri",
            "source_type", "metadata_enriched", "last_seen_scan_id", "is_deleted"));

    public static final class ScannedMediaRecord {
        public long id, sizeBytes, dateAddedSec, dateModifiedSec, dateTakenMs, generationAdded, generationModified, durationMs, lastSeenScanId;
        public int mediaType, width, height, orientation, bucketId, sourceType, metadataEnriched, isDeleted;
        public String dataPath, relativePath, displayName, title, mimeType, bucketDisplayName;
        public String volumeName = "external_primary", canonicalKey, realFilePath, safUri, safTreeUri;
        public byte[] sha1Fingerprint;
    }

    public static final class DiffStub {
        public final long id, sizeBytes, dateModifiedSec, generationAdded;
        public final int isDeleted, metadataEnriched;
        public final String canonicalKey, dataPath, bucketDisplayName, volumeName;

        public DiffStub(long id, String canonicalKey, long sizeBytes, long dateModifiedSec, int isDeleted,
                        String dataPath, String bucketDisplayName, String volumeName, long generationAdded, int metadataEnriched) {
            this.id = id; this.canonicalKey = canonicalKey; this.sizeBytes = sizeBytes;
            this.dateModifiedSec = dateModifiedSec; this.isDeleted = isDeleted; this.dataPath = dataPath;
            this.bucketDisplayName = bucketDisplayName; this.volumeName = volumeName;
            this.generationAdded = generationAdded; this.metadataEnriched = metadataEnriched;
        }
    }

    private interface SqlTxWork { int run(SQLiteDatabase sdb); }

    private static volatile UsbScannerDatabase instance;
    private final File dbFile;
    private final ReentrantReadWriteLock dbLock = new ReentrantReadWriteLock();
    private final ConcurrentHashMap<Long, ScannedMediaRecord> activeById = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> activeSizeByPath = new ConcurrentHashMap<>();
    private volatile List<ScannedMediaRecord> activeSnapshot = Collections.emptyList();
    private volatile boolean snapshotDirty;
    private SQLiteDatabase db;

    public UsbScannerDatabase(File dbFile) { this.dbFile = dbFile; ensureOpen(); }

    public static synchronized UsbScannerDatabase getInstance(Context context) {
        if (instance == null) {
            File file = context.getDatabasePath(DB_NAME);
            if (file.getParentFile() != null && !file.getParentFile().exists()) file.getParentFile().mkdirs();
            instance = new UsbScannerDatabase(file);
        }
        return instance;
    }

    public SQLiteDatabase ensureOpen() {
        dbLock.writeLock().lock();
        try {
            if (db != null && db.isOpen()) return db;
            if (dbFile.getParentFile() != null && !dbFile.getParentFile().exists()) dbFile.getParentFile().mkdirs();
            db = SQLiteDatabase.openOrCreateDatabase(dbFile, null);
            try { db.enableWriteAheadLogging(); db.execSQL("PRAGMA synchronous = NORMAL;"); db.execSQL("PRAGMA temp_store = MEMORY;"); } catch (Throwable ignored) {}
            initSchema(db);
            refreshInMemoryCacheLocked();
            return db;
        } finally { dbLock.writeLock().unlock(); }
    }

    private SQLiteDatabase ensureOpenReadLocked() {
        if (db != null && db.isOpen()) return db;
        dbLock.readLock().unlock();
        try { return ensureOpen(); } finally { dbLock.readLock().lock(); }
    }

    private int runWriteTx(String errMsg, SqlTxWork work) {
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            sdb.beginTransactionNonExclusive();
            try { int res = work.run(sdb); sdb.setTransactionSuccessful(); return res; }
            finally { sdb.endTransaction(); }
        } catch (Throwable t) {
            if (errMsg != null) Log.w(UsbScannerConfig.TAG, errMsg, t);
            return 0;
        } finally { dbLock.writeLock().unlock(); }
    }

    private static void initSchema(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_META + " (meta_key TEXT PRIMARY KEY NOT NULL, meta_value INTEGER NOT NULL);");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ITEMS + " ("
                + "_id INTEGER PRIMARY KEY NOT NULL, _data TEXT UNIQUE, relative_path TEXT, _display_name TEXT, "
                + "title TEXT, mime_type TEXT, media_type INTEGER NOT NULL DEFAULT 1, _size INTEGER NOT NULL DEFAULT 0, "
                + "date_added INTEGER NOT NULL DEFAULT 0, date_modified INTEGER NOT NULL DEFAULT 0, datetaken INTEGER NOT NULL DEFAULT 0, "
                + "generation_added INTEGER NOT NULL DEFAULT 1, generation_modified INTEGER NOT NULL DEFAULT 1, "
                + "width INTEGER NOT NULL DEFAULT 0, height INTEGER NOT NULL DEFAULT 0, orientation INTEGER NOT NULL DEFAULT 0, "
                + "duration INTEGER NOT NULL DEFAULT 0, bucket_id INTEGER, bucket_display_name TEXT, latitude REAL, longitude REAL, "
                + "is_pending INTEGER NOT NULL DEFAULT 0, is_trashed INTEGER NOT NULL DEFAULT 0, date_expires INTEGER, "
                + "owner_package_name TEXT, volume_name TEXT NOT NULL DEFAULT 'external_primary', "
                + "is_favorite INTEGER NOT NULL DEFAULT 0, is_download INTEGER NOT NULL DEFAULT 0, is_drm INTEGER NOT NULL DEFAULT 0, "
                + "resolution TEXT, description TEXT, album TEXT, artist TEXT, xmp BLOB, canonical_key TEXT UNIQUE NOT NULL, "
                + "real_file_path TEXT, saf_uri TEXT, saf_tree_uri TEXT, source_type INTEGER NOT NULL DEFAULT 2, "
                + "metadata_enriched INTEGER NOT NULL DEFAULT 0, last_seen_scan_id INTEGER NOT NULL DEFAULT 0, "
                + "is_deleted INTEGER NOT NULL DEFAULT 0, sha1_fingerprint BLOB);");
        try { db.execSQL("ALTER TABLE " + TABLE_ITEMS + " ADD COLUMN sha1_fingerprint BLOB;"); } catch (Throwable ignored) {}
        for (String idx : new String[]{
                "idx_usb_date_mod_id ON " + TABLE_ITEMS + "(is_deleted, date_modified DESC, _id DESC);",
                "idx_usb_gen_mod_id ON " + TABLE_ITEMS + "(is_deleted, generation_modified DESC, _id DESC);",
                "idx_usb_media_type ON " + TABLE_ITEMS + "(is_deleted, media_type);",
                "idx_usb_bucket ON " + TABLE_ITEMS + "(is_deleted, bucket_id);",
                "idx_usb_enrich ON " + TABLE_ITEMS + "(is_deleted, metadata_enriched, date_modified DESC);",
                "idx_usb_tree ON " + TABLE_ITEMS + "(saf_tree_uri, is_deleted);"
        }) db.execSQL("CREATE INDEX IF NOT EXISTS " + idx);
    }

    private void refreshInMemoryCacheLocked() {
        if (db == null || !db.isOpen()) return;
        activeById.clear(); activeSizeByPath.clear();
        List<ScannedMediaRecord> snapshot = new ArrayList<>();
        try (Cursor c = db.rawQuery("SELECT * FROM " + TABLE_ITEMS + " WHERE is_deleted = 0 ORDER BY date_modified DESC, _id DESC", null)) {
            while (c != null && c.moveToNext()) {
                ScannedMediaRecord rec = cursorToRecord(c);
                activeById.put(rec.id, rec);
                if (!TextUtils.isEmpty(rec.dataPath) && rec.sizeBytes > 0L) activeSizeByPath.put(rec.dataPath, rec.sizeBytes);
                snapshot.add(rec);
            }
        } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Failed preloading in-memory scanner cache", t); }
        activeSnapshot = Collections.unmodifiableList(snapshot);
    }

    public void rebuildSnapshotNow() {
        List<ScannedMediaRecord> list = new ArrayList<>(activeById.values());
        Collections.sort(list, (a, b) -> { int cmp = Long.compare(b.dateModifiedSec, a.dateModifiedSec); return cmp != 0 ? cmp : Long.compare(b.id, a.id); });
        activeSnapshot = Collections.unmodifiableList(list);
        snapshotDirty = false;
    }

    public void rebuildSnapshotIfDirty() { if (snapshotDirty) rebuildSnapshotNow(); }
    public ScannedMediaRecord getActiveRecordByIdFast(long id) { return id <= 0L ? null : activeById.get(id); }

    public long getSizeBytesByDataPathFast(String dataPath) {
        Long v = TextUtils.isEmpty(dataPath) ? null : activeSizeByPath.get(dataPath);
        return v != null ? v : 0L;
    }

    private long readScalarLong(String sql, long def, String... args) {
        dbLock.readLock().lock();
        try (Cursor c = ensureOpenReadLocked().rawQuery(sql, args)) {
            return (c != null && c.moveToFirst()) ? c.getLong(0) : def;
        } catch (Throwable ignored) { return def; }
        finally { dbLock.readLock().unlock(); }
    }

    public long getMetaLong(String key, long def) { return readScalarLong("SELECT meta_value FROM " + TABLE_META + " WHERE meta_key = ?", def, key); }

    public void setMetaLong(String key, long value) {
        dbLock.writeLock().lock();
        try {
            ContentValues cv = new ContentValues(2);
            cv.put("meta_key", key); cv.put("meta_value", value);
            ensureOpen().insertWithOnConflict(TABLE_META, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        } finally { dbLock.writeLock().unlock(); }
    }

    public long allocateMetaRange(String key, long initialBase, long count) {
        if (count <= 0L) return initialBase;
        dbLock.writeLock().lock();
        try {
            SQLiteDatabase sdb = ensureOpen();
            long cur = initialBase;
            try (Cursor c = sdb.rawQuery("SELECT meta_value FROM " + TABLE_META + " WHERE meta_key = ?", new String[]{key})) {
                if (c != null && c.moveToFirst()) cur = Math.max(initialBase, c.getLong(0));
            }
            ContentValues cv = new ContentValues(2);
            cv.put("meta_key", key); cv.put("meta_value", cur + count);
            sdb.insertWithOnConflict(TABLE_META, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            return cur + 1L;
        } finally { dbLock.writeLock().unlock(); }
    }

    public long nextScanCycleId() { return allocateMetaRange("scan_cycle_id", 1L, 1L); }
    public long nextGenerationNumber() { return allocateMetaRange("generation_counter", 100L, 1L); }
    public long allocateSyntheticIdRange(int count) { return allocateMetaRange("next_synthetic_id", UsbScannerConfig.SYNTHETIC_ID_BASE, count); }
    public long allocateGenerationRange(int count) { return allocateMetaRange("generation_counter", 100L, count); }

    private int bumpSortedGenerations(List<ScannedMediaRecord> targets) {
        if (targets.isEmpty()) return 0;
        Collections.sort(targets, (a, b) -> {
            long ta = a.dateTakenMs > 0L ? a.dateTakenMs : (a.dateModifiedSec * 1000L);
            long tb = b.dateTakenMs > 0L ? b.dateTakenMs : (b.dateModifiedSec * 1000L);
            int cmp = Long.compare(ta, tb); return cmp != 0 ? cmp : Long.compare(a.id, b.id);
        });
        long[] gen = { allocateGenerationRange(targets.size()) };
        return runWriteTx("Failed bumping sorted generations", sdb -> {
            ContentValues cv = new ContentValues(1); String[] arg = new String[1];
            for (ScannedMediaRecord r : targets) {
                cv.put("generation_modified", gen[0]); arg[0] = String.valueOf(r.id);
                sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                r.generationModified = gen[0]++;
            }
            snapshotDirty = true;
            return targets.size();
        });
    }

    public int bumpActiveSafGenerationsNewestFirst() {
        List<ScannedMediaRecord> t = new ArrayList<>();
        for (ScannedMediaRecord r : activeById.values()) if (r != null && r.isDeleted == 0 && r.sourceType == SOURCE_SAF) t.add(r);
        return bumpSortedGenerations(t);
    }

    public int bumpUnhashedExternalGenerations(Set<Integer> bucketIds) {
        List<ScannedMediaRecord> t = new ArrayList<>();
        for (ScannedMediaRecord r : activeById.values()) {
            if (r != null && r.isDeleted == 0 && r.sourceType != SOURCE_NATIVE_MEDIASTORE
                    && (r.sha1Fingerprint == null || r.sha1Fingerprint.length != 20)
                    && (bucketIds == null || bucketIds.contains(r.bucketId))) t.add(r);
        }
        return bumpSortedGenerations(t);
    }

    public Map<String, DiffStub> loadDiffStubsForSource(int sourceType) {
        Map<String, DiffStub> map = new HashMap<>();
        dbLock.readLock().lock();
        try (Cursor c = ensureOpenReadLocked().rawQuery(
                "SELECT _id, canonical_key, _size, date_modified, is_deleted, _data, bucket_display_name, volume_name, generation_added, metadata_enriched FROM "
                        + TABLE_ITEMS + " WHERE source_type = ?", new String[]{String.valueOf(sourceType)})) {
            while (c != null && c.moveToNext()) {
                String key = c.getString(1);
                if (!TextUtils.isEmpty(key)) map.put(key, new DiffStub(c.getLong(0), key, c.getLong(2), c.getLong(3), c.getInt(4), c.getString(5), c.getString(6), c.getString(7), c.getLong(8), c.getInt(9)));
            }
        } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Failed loading diff stubs", t); }
        finally { dbLock.readLock().unlock(); }
        return map;
    }

    public void restoreBatch(List<ScannedMediaRecord> records, long scanId) {
        if (records == null || records.isEmpty()) return;
        long[] gen = { allocateGenerationRange(records.size()) };
        runWriteTx(null, sdb -> {
            String[] arg = new String[1];
            for (ScannedMediaRecord rec : records) {
                ContentValues cv = new ContentValues();
                cv.put("is_deleted", 0); cv.put("last_seen_scan_id", scanId); cv.put("generation_modified", gen[0]++);
                if (!TextUtils.isEmpty(rec.dataPath)) cv.put("_data", rec.dataPath);
                if (!TextUtils.isEmpty(rec.relativePath)) cv.put("relative_path", rec.relativePath);
                if (rec.bucketId != 0) cv.put("bucket_id", rec.bucketId);
                if (!TextUtils.isEmpty(rec.bucketDisplayName)) cv.put("bucket_display_name", rec.bucketDisplayName);
                if (!TextUtils.isEmpty(rec.volumeName)) cv.put("volume_name", rec.volumeName);
                if (!TextUtils.isEmpty(rec.safTreeUri)) cv.put("saf_tree_uri", rec.safTreeUri);
                arg[0] = String.valueOf(rec.id);
                sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
            }
            refreshInMemoryCacheLocked();
            return records.size();
        });
    }

    public void upsertBatch(List<ScannedMediaRecord> records) {
        if (records == null || records.isEmpty()) return;
        runWriteTx(null, sdb -> {
            for (ScannedMediaRecord rec : records) {
                sdb.insertWithOnConflict(TABLE_ITEMS, null, recordToContentValues(rec), SQLiteDatabase.CONFLICT_REPLACE);
                if (rec.isDeleted == 0) {
                    activeById.put(rec.id, rec);
                    if (!TextUtils.isEmpty(rec.dataPath) && rec.sizeBytes > 0L) activeSizeByPath.put(rec.dataPath, rec.sizeBytes);
                } else {
                    activeById.remove(rec.id);
                    if (!TextUtils.isEmpty(rec.dataPath)) activeSizeByPath.remove(rec.dataPath);
                }
            }
            snapshotDirty = true;
            return records.size();
        });
    }

    public void markSeenBatch(List<Long> ids, long scanId) {
        if (ids == null || ids.isEmpty()) return;
        runWriteTx(null, sdb -> {
            ContentValues cv = new ContentValues(1); cv.put("last_seen_scan_id", scanId);
            String[] arg = new String[1];
            for (Long id : ids) if (id != null) {
                arg[0] = String.valueOf(id);
                sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                ScannedMediaRecord ex = activeById.get(id); if (ex != null) ex.lastSeenScanId = scanId;
            }
            return ids.size();
        });
    }

    public int updateMetadataBatch(List<ScannedMediaRecord> enrichedRecords) {
        if (enrichedRecords == null || enrichedRecords.isEmpty()) return 0;
        long[] gen = { allocateGenerationRange(enrichedRecords.size()) };
        return runWriteTx(null, sdb -> {
            int meaningful = 0; String[] arg = new String[1];
            for (ScannedMediaRecord rec : enrichedRecords) {
                ScannedMediaRecord prev = activeById.get(rec.id);
                boolean changed = prev == null || (rec.width > 0 && rec.width != prev.width)
                        || (rec.height > 0 && rec.height != prev.height) || rec.orientation != prev.orientation
                        || (rec.durationMs > 0L && rec.durationMs != prev.durationMs)
                        || (rec.dateTakenMs > 0L && Math.abs(rec.dateTakenMs - prev.dateTakenMs) > 60_000L);
                ContentValues cv = new ContentValues();
                cv.put("width", rec.width); cv.put("height", rec.height); cv.put("orientation", rec.orientation);
                cv.put("datetaken", rec.dateTakenMs); cv.put("duration", rec.durationMs); cv.put("metadata_enriched", 1);
                if (rec.width > 0 && rec.height > 0) cv.put("resolution", rec.width + "x" + rec.height);
                if (changed) { cv.put("generation_modified", gen[0]); rec.generationModified = gen[0]++; meaningful++; }
                rec.metadataEnriched = 1;
                arg[0] = String.valueOf(rec.id);
                sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                if (prev != null) {
                    prev.width = rec.width; prev.height = rec.height; prev.orientation = rec.orientation;
                    prev.dateTakenMs = rec.dateTakenMs; prev.durationMs = rec.durationMs;
                    if (changed) prev.generationModified = rec.generationModified;
                    prev.metadataEnriched = 1;
                }
            }
            if (meaningful > 0) snapshotDirty = true;
            return meaningful;
        });
    }

    public List<ScannedMediaRecord> queryUnenrichedBatch(int limit) {
        List<ScannedMediaRecord> out = new ArrayList<>();
        dbLock.readLock().lock();
        try (Cursor c = ensureOpenReadLocked().rawQuery(
                "SELECT * FROM " + TABLE_ITEMS + " WHERE is_deleted = 0 AND metadata_enriched = 0 ORDER BY date_modified DESC, _id DESC LIMIT " + Math.max(1, limit), null)) {
            while (c != null && c.moveToNext()) out.add(cursorToRecord(c));
        } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Failed querying unenriched items", t); }
        finally { dbLock.readLock().unlock(); }
        return out;
    }

    public int countUnenrichedActive() { return (int) readScalarLong("SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE is_deleted = 0 AND metadata_enriched = 0", 0L); }

    private int markDeletedWhere(String where, String... args) {
        dbLock.writeLock().lock();
        try {
            ContentValues cv = new ContentValues(2);
            cv.put("is_deleted", 1); cv.put("generation_modified", nextGenerationNumber());
            int affected = ensureOpen().update(TABLE_ITEMS, cv, where, args);
            if (affected > 0) refreshInMemoryCacheLocked();
            return affected;
        } finally { dbLock.writeLock().unlock(); }
    }

    public int markUnseenAsDeleted(int sourceType, long currentScanId) {
        return markDeletedWhere("source_type = ? AND is_deleted = 0 AND last_seen_scan_id < ?", String.valueOf(sourceType), String.valueOf(currentScanId));
    }

    public int markAllSourceDeleted(int sourceType) { return markDeletedWhere("source_type = ? AND is_deleted = 0", String.valueOf(sourceType)); }

    public int markVolumeDeletedFast(String volumeUuid) {
        if (TextUtils.isEmpty(volumeUuid)) return 0;
        String cleanUuid = volumeUuid.replace(":", "").replace("/", "").trim();
        if (cleanUuid.isEmpty()) return 0;
        dbLock.writeLock().lock();
        try {
            ContentValues cv = new ContentValues(2);
            cv.put("is_deleted", 1); cv.put("generation_modified", nextGenerationNumber());
            int affected = ensureOpen().update(TABLE_ITEMS, cv, "is_deleted = 0 AND (saf_tree_uri LIKE ? OR _data LIKE ?)",
                    new String[]{"%/" + cleanUuid + "%", "/storage/" + cleanUuid + "/%"});
            if (affected > 0) {
                String uuidLower = cleanUuid.toLowerCase(Locale.US), dataPrefixLower = ("/storage/" + cleanUuid + "/").toLowerCase(Locale.US);
                for (Map.Entry<Long, ScannedMediaRecord> entry : activeById.entrySet()) {
                    ScannedMediaRecord r = entry.getValue();
                    if (r != null && ((r.safTreeUri != null && r.safTreeUri.toLowerCase(Locale.US).contains(uuidLower))
                            || (r.dataPath != null && r.dataPath.toLowerCase(Locale.US).startsWith(dataPrefixLower)))) {
                        activeById.remove(entry.getKey());
                        if (!TextUtils.isEmpty(r.dataPath)) activeSizeByPath.remove(r.dataPath);
                    }
                }
                rebuildSnapshotNow();
            }
            return affected;
        } finally { dbLock.writeLock().unlock(); }
    }

    public int deleteRecordsForSafTree(String treeUriStr) {
        if (TextUtils.isEmpty(treeUriStr)) return 0;
        dbLock.writeLock().lock();
        try {
            int affected = ensureOpen().delete(TABLE_ITEMS, "saf_tree_uri = ?", new String[]{treeUriStr});
            if (affected > 0) refreshInMemoryCacheLocked();
            return affected;
        } finally { dbLock.writeLock().unlock(); }
    }

    public void resetAllMetadataEnrichedFlag() {
        dbLock.writeLock().lock();
        try {
            ContentValues cv = new ContentValues(1); cv.put("metadata_enriched", 0);
            ensureOpen().update(TABLE_ITEMS, cv, "source_type != ?", new String[]{String.valueOf(SOURCE_NATIVE_MEDIASTORE)});
            refreshInMemoryCacheLocked();
        } finally { dbLock.writeLock().unlock(); }
    }

    public int getActiveMediaCount() { return activeById.size(); }

    public int getActiveCountForSafTree(String treeUriStr) {
        return TextUtils.isEmpty(treeUriStr) ? 0 : (int) readScalarLong("SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE saf_tree_uri = ? AND is_deleted = 0", 0L, treeUriStr);
    }

    public int getActiveCountBySource(int sourceType) {
        return (int) readScalarLong("SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE source_type = ? AND is_deleted = 0", 0L, String.valueOf(sourceType));
    }

    public int updateSha1FingerprintsBatch(Map<Long, byte[]> updates, Set<Long> bumpGenIds) {
        if (updates == null || updates.isEmpty()) return 0;
        int toBump = 0;
        if (bumpGenIds != null) for (Long id : bumpGenIds) if (id != null && updates.containsKey(id)) toBump++;
        final int finalToBump = toBump;
        final long[] genCursor = { toBump > 0 ? allocateGenerationRange(toBump) : 0L };
        return runWriteTx("Failed persisting SHA-1 batch", sdb -> {
            int bumped = 0; String[] arg = new String[1];
            for (Map.Entry<Long, byte[]> e : updates.entrySet()) {
                Long id = e.getKey(); byte[] hash = e.getValue();
                if (id == null || id <= 0L || hash == null || hash.length != 20) continue;
                boolean bump = finalToBump > 0 && bumpGenIds != null && bumpGenIds.contains(id);
                ContentValues cv = new ContentValues(bump ? 2 : 1);
                cv.put("sha1_fingerprint", hash);
                long newGen = bump ? genCursor[0]++ : 0L;
                if (bump) { cv.put("generation_modified", newGen); bumped++; }
                arg[0] = String.valueOf(id);
                sdb.update(TABLE_ITEMS, cv, "_id = ?", arg);
                ScannedMediaRecord prev = activeById.get(id);
                if (prev != null) { prev.sha1Fingerprint = hash; if (bump) prev.generationModified = newGen; }
            }
            if (bumped > 0) snapshotDirty = true;
            return bumped;
        });
    }

    private int countExternal(boolean requireSha1, boolean applyBucketFilter, Set<Integer> bucketIds, boolean includeDcim) {
        if (applyBucketFilter && (bucketIds == null || bucketIds.isEmpty()) && !includeDcim) return 0;
        int count = 0;
        for (ScannedMediaRecord r : activeById.values()) {
            if (r == null || r.isDeleted != 0 || r.sourceType == SOURCE_NATIVE_MEDIASTORE) continue;
            if (requireSha1 && (r.sha1Fingerprint == null || r.sha1Fingerprint.length != 20)) continue;
            if (applyBucketFilter && !((bucketIds != null && bucketIds.contains(r.bucketId))
                    || (includeDcim && r.relativePath != null && r.relativePath.toLowerCase(Locale.US).contains("dcim/camera")))) continue;
            count++;
        }
        return count;
    }

    public int getActiveExternalCount() { return countExternal(false, false, null, false); }
    public int getActiveExternalCachedSha1Count() { return countExternal(true, false, null, false); }
    public int getActiveExternalCountForBuckets(Set<Integer> b, boolean dcim) { return countExternal(false, true, b, dcim); }
    public int getActiveExternalCachedSha1CountForBuckets(Set<Integer> b, boolean dcim) { return countExternal(true, true, b, dcim); }
    public int getCachedSha1Count() { return (int) readScalarLong("SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE sha1_fingerprint IS NOT NULL", 0L); }

    public ScannedMediaRecord getRecordById(long id) {
        ScannedMediaRecord cached = activeById.get(id);
        if (cached != null) return cached;
        dbLock.readLock().lock();
        try (Cursor c = ensureOpenReadLocked().rawQuery("SELECT * FROM " + TABLE_ITEMS + " WHERE _id = ? LIMIT 1", new String[]{String.valueOf(id)})) {
            return (c != null && c.moveToFirst()) ? cursorToRecord(c) : null;
        } finally { dbLock.readLock().unlock(); }
    }

    public Cursor queryMediaStore(Uri uri, String[] proj, String sel, String[] args, String sort, Integer limit, boolean pending, boolean trashed) {
        dbLock.readLock().lock();
        try { return queryMediaStoreLocked(ensureOpenReadLocked(), uri, proj, sel, args, sort, limit, pending, trashed); }
        finally { dbLock.readLock().unlock(); }
    }

    public Cursor queryMediaStoreNonBlocking(Uri uri, String[] proj, String sel, String[] args, String sort, Integer limit, boolean pending, boolean trashed) {
        String path = uri != null && uri.getPath() != null ? uri.getPath() : "/external/file";
        long uriId = parseTrailingUriId(path);
        if (uriId >= 0L && TextUtils.isEmpty(sel)) {
            ScannedMediaRecord c = activeById.get(uriId);
            return buildSnapshotCursor(uri, proj, c != null ? Collections.singletonList(c) : Collections.emptyList());
        }
        boolean locked = false;
        try { locked = dbLock.readLock().tryLock(15L, TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        if (locked) {
            try { if (db != null && db.isOpen()) return queryMediaStoreLocked(db, uri, proj, sel, args, sort, limit, pending, trashed); }
            finally { dbLock.readLock().unlock(); }
        }
        if (snapshotDirty && activeSnapshot.isEmpty() && !activeById.isEmpty()) rebuildSnapshotNow();
        return buildSnapshotCursor(uri, proj, activeSnapshot);
    }

    public Cursor queryMediaStoreWithBundle(Uri uri, String[] proj, Bundle args) { return queryBundle(uri, proj, args, false); }
    public Cursor queryMediaStoreWithBundleNonBlocking(Uri uri, String[] proj, Bundle args) { return queryBundle(uri, proj, args, true); }

    private Cursor queryBundle(Uri uri, String[] proj, Bundle q, boolean nonBlocking) {
        String sel = q != null ? q.getString("android:query-arg-sql-selection") : null;
        String[] sArgs = q != null ? q.getStringArray("android:query-arg-sql-selection-args") : null;
        String sort = q != null ? q.getString("android:query-arg-sql-sort-order") : null;
        Integer limit = (q != null && q.containsKey("android:query-arg-limit")) ? q.getInt("android:query-arg-limit") : null;
        String groupBy = q != null ? q.getString("android:query-arg-sql-group-by") : null;
        if (!TextUtils.isEmpty(groupBy) && !TextUtils.isEmpty(sel)) sel = sel + ") GROUP BY (" + groupBy;
        boolean pending = q != null && q.getInt("android:query-arg-match-pending", 0) == 1;
        boolean trashed = q != null && q.getInt("android:query-arg-match-trashed", 0) == 1;
        return nonBlocking ? queryMediaStoreNonBlocking(uri, proj, sel, sArgs, sort, limit, pending, trashed)
                : queryMediaStore(uri, proj, sel, sArgs, sort, limit, pending, trashed);
    }

    private Cursor queryMediaStoreLocked(SQLiteDatabase sdb, Uri uri, String[] proj, String sel, String[] args, String sort, Integer limitOverride, boolean pending, boolean trashed) {
        String path = uri != null && uri.getPath() != null ? uri.getPath() : "/external/file";
        List<String> where = new ArrayList<>(), bind = new ArrayList<>();
        where.add("is_deleted = 0");
        if (path.contains("/images/media")) where.add("media_type = " + UsbScannerConfig.MEDIA_TYPE_IMAGE);
        else if (path.contains("/video/media")) where.add("media_type = " + UsbScannerConfig.MEDIA_TYPE_VIDEO);
        long uriId = parseTrailingUriId(path);
        if (uriId >= 0L) { where.add("_id = ?"); bind.add(String.valueOf(uriId)); }
        String selLower = sel != null ? sel.toLowerCase(Locale.US) : "";
        if (!pending && !selLower.contains("is_pending")) where.add("is_pending = 0");
        if (!trashed && !selLower.contains("is_trashed")) where.add("is_trashed = 0");
        if (!TextUtils.isEmpty(sel)) { where.add("(" + sel.replace("(?, ?)", "(CAST(? AS INTEGER), CAST(? AS INTEGER))") + ")"); if (args != null) Collections.addAll(bind, args); }
        String[] effProj = (proj != null && proj.length > 0) ? proj : DEFAULT_PROJECTION;
        StringBuilder cols = new StringBuilder();
        for (int i = 0; i < effProj.length; i++) {
            if (i > 0) cols.append(", ");
            String t = effProj[i] != null ? effProj[i].trim() : "";
            if (t.isEmpty()) cols.append("NULL");
            else if (KNOWN_COLUMNS.contains(t) || t.contains("(") || t.contains(")") || t.contains(" ") || t.contains("*") || t.contains("+") || t.contains("-")) cols.append(t);
            else cols.append("NULL AS \"").append(t.replace("\"", "")).append("\"");
        }
        StringBuilder sql = new StringBuilder("SELECT ").append(cols).append(" FROM ").append(TABLE_ITEMS).append(" WHERE ").append(TextUtils.join(" AND ", where));
        String cleanSort = sort != null ? sort.trim() : "";
        if (!cleanSort.isEmpty()) sql.append(" ORDER BY ").append(cleanSort);
        Integer limit = limitOverride;
        if (limit == null && uri != null) try { String ql = uri.getQueryParameter("limit"); if (!TextUtils.isEmpty(ql)) limit = Integer.parseInt(ql.trim()); } catch (Throwable ignored) {}
        if (limit != null && limit > 0 && !cleanSort.toUpperCase(Locale.US).contains("LIMIT ")) sql.append(" LIMIT ").append(limit);
        try { return sdb.rawQuery(sql.toString(), bind.toArray(new String[0])); }
        catch (Throwable t) { Log.e(UsbScannerConfig.TAG, "SQL query error on URI " + uri, t); return new MatrixCursor(effProj); }
    }

    private Cursor buildSnapshotCursor(Uri uri, String[] proj, List<ScannedMediaRecord> records) {
        String[] cols = (proj != null && proj.length > 0) ? proj : DEFAULT_PROJECTION;
        MatrixCursor mc = new MatrixCursor(cols, Math.max(1, records.size()));
        String path = uri != null && uri.getPath() != null ? uri.getPath() : "/external/file";
        boolean img = path.contains("/images/media"), vid = path.contains("/video/media");
        long filterId = parseTrailingUriId(path);
        for (ScannedMediaRecord r : records) {
            if (r == null || r.isDeleted != 0 || (img && r.mediaType != UsbScannerConfig.MEDIA_TYPE_IMAGE)
                    || (vid && r.mediaType != UsbScannerConfig.MEDIA_TYPE_VIDEO) || (filterId >= 0L && r.id != filterId)) continue;
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) row[i] = getRecordColumnValue(r, cols[i]);
            mc.addRow(row);
        }
        return mc;
    }

    private static Object getRecordColumnValue(ScannedMediaRecord r, String rawCol) {
        if (rawCol == null) return null;
        switch (rawCol.trim()) {
            case "_id": return r.id; case "_data": return r.dataPath; case "relative_path": return r.relativePath;
            case "_display_name": return r.displayName; case "title": return r.title; case "mime_type": return r.mimeType;
            case "media_type": return r.mediaType; case "_size": return r.sizeBytes; case "date_added": return r.dateAddedSec;
            case "date_modified": return r.dateModifiedSec; case "datetaken": return r.dateTakenMs;
            case "generation_added": return r.generationAdded; case "generation_modified": return r.generationModified;
            case "width": return r.width; case "height": return r.height; case "orientation": return r.orientation;
            case "duration": return r.durationMs; case "bucket_id": return r.bucketId; case "bucket_display_name": return r.bucketDisplayName;
            case "is_pending": case "is_trashed": case "is_favorite": case "is_download": case "is_drm": return 0;
            case "volume_name": return !TextUtils.isEmpty(r.volumeName) ? r.volumeName : "external_primary";
            case "resolution": return (r.width > 0 && r.height > 0) ? (r.width + "x" + r.height) : null;
            default: return null;
        }
    }

    static String parseTrailingUriPathSegment(String path) {
        if (TextUtils.isEmpty(path)) return null;
        String clean = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        int slash = clean.lastIndexOf('/');
        return (slash >= 0 && slash < clean.length() - 1) ? clean.substring(slash + 1) : null;
    }

    static long parseTrailingUriId(String path) {
        String last = parseTrailingUriPathSegment(path);
        if (TextUtils.isEmpty(last)) return -1L;
        for (int i = 0; i < last.length(); i++) if (last.charAt(i) < '0' || last.charAt(i) > '9') return -1L;
        try { return Long.parseLong(last); } catch (NumberFormatException e) { return -1L; }
    }

    private static ContentValues recordToContentValues(ScannedMediaRecord r) {
        ContentValues cv = new ContentValues();
        cv.put("_id", r.id); cv.put("_data", r.dataPath); cv.put("relative_path", r.relativePath);
        cv.put("_display_name", r.displayName); cv.put("title", r.title); cv.put("mime_type", r.mimeType);
        cv.put("media_type", r.mediaType); cv.put("_size", r.sizeBytes); cv.put("date_added", r.dateAddedSec);
        cv.put("date_modified", r.dateModifiedSec); cv.put("datetaken", r.dateTakenMs);
        cv.put("generation_added", r.generationAdded); cv.put("generation_modified", r.generationModified);
        cv.put("width", r.width); cv.put("height", r.height); cv.put("orientation", r.orientation);
        cv.put("duration", r.durationMs); cv.put("bucket_id", r.bucketId);
        cv.put("bucket_display_name", r.bucketDisplayName); cv.put("is_pending", 0); cv.put("is_trashed", 0);
        cv.put("volume_name", !TextUtils.isEmpty(r.volumeName) ? r.volumeName : "external_primary");
        if (r.width > 0 && r.height > 0) cv.put("resolution", r.width + "x" + r.height);
        cv.put("canonical_key", r.canonicalKey); cv.put("real_file_path", r.realFilePath);
        cv.put("saf_uri", r.safUri); cv.put("saf_tree_uri", r.safTreeUri);
        cv.put("source_type", r.sourceType); cv.put("metadata_enriched", r.metadataEnriched);
        cv.put("last_seen_scan_id", r.lastSeenScanId); cv.put("is_deleted", r.isDeleted);
        if (r.sha1Fingerprint != null && r.sha1Fingerprint.length == 20) cv.put("sha1_fingerprint", r.sha1Fingerprint);
        else cv.putNull("sha1_fingerprint");
        return cv;
    }

    private static ScannedMediaRecord cursorToRecord(Cursor c) {
        ScannedMediaRecord r = new ScannedMediaRecord();
        r.id = colLong(c, "_id", 0L); r.dataPath = colStr(c, "_data", null);
        r.relativePath = colStr(c, "relative_path", null); r.displayName = colStr(c, "_display_name", null);
        r.title = colStr(c, "title", null); r.mimeType = colStr(c, "mime_type", null);
        r.mediaType = colInt(c, "media_type", 1); r.sizeBytes = colLong(c, "_size", 0L);
        r.dateAddedSec = colLong(c, "date_added", 0L); r.dateModifiedSec = colLong(c, "date_modified", 0L);
        r.dateTakenMs = colLong(c, "datetaken", 0L); r.generationAdded = colLong(c, "generation_added", 1L);
        r.generationModified = colLong(c, "generation_modified", 1L); r.width = colInt(c, "width", 0);
        r.height = colInt(c, "height", 0); r.orientation = colInt(c, "orientation", 0);
        r.durationMs = colLong(c, "duration", 0L); r.bucketId = colInt(c, "bucket_id", 0);
        r.bucketDisplayName = colStr(c, "bucket_display_name", null); r.volumeName = colStr(c, "volume_name", "external_primary");
        r.canonicalKey = colStr(c, "canonical_key", null); r.realFilePath = colStr(c, "real_file_path", null);
        r.safUri = colStr(c, "saf_uri", null); r.safTreeUri = colStr(c, "saf_tree_uri", null);
        r.sourceType = colInt(c, "source_type", SOURCE_FILESYSTEM); r.metadataEnriched = colInt(c, "metadata_enriched", 0);
        r.lastSeenScanId = colLong(c, "last_seen_scan_id", 0L); r.isDeleted = colInt(c, "is_deleted", 0);
        int shaIdx = c.getColumnIndex("sha1_fingerprint");
        r.sha1Fingerprint = (shaIdx >= 0 && !c.isNull(shaIdx)) ? c.getBlob(shaIdx) : null;
        return r;
    }

    private static String colStr(Cursor c, String col, String d) { int i = c.getColumnIndex(col); return (i >= 0 && !c.isNull(i)) ? c.getString(i) : d; }
    private static long colLong(Cursor c, String col, long d) { int i = c.getColumnIndex(col); return (i >= 0 && !c.isNull(i)) ? c.getLong(i) : d; }
    private static int colInt(Cursor c, String col, int d) { int i = c.getColumnIndex(col); return (i >= 0 && !c.isNull(i)) ? c.getInt(i) : d; }
}

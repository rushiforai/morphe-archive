package app.morphe.extension.gphotos.usbscanner;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Process;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** Two-phase External Storage & USB Media Scanner Engine (fast Phase 1 pass + low-contention Phase 2 EXIF). */
public final class UsbMediaScannerEngine {
    private static final int BATCH_FLUSH_SIZE = 500;
    private static final int ENRICH_BATCH_SIZE = 50;
    private static final long PHASE1_NOTIFY_INTERVAL_MS = 3000L;
    private static final long PHASE2_NOTIFY_INTERVAL_MS = 18_000L;
    private static final long PHASE2_BATCH_YIELD_MS = 40L;

    public static final class ScanProgress {
        public volatile String phase = "Idle";
        public volatile boolean running, enriching;
        public volatile int phase1Discovered, phase1Added, phase1Restored, phase1Deleted, enrichDone, enrichTotal, totalActive;
        public volatile long lastPhase1ElapsedMs;
        public volatile String currentTarget = "";
    }

    public static final ScanProgress PROGRESS = new ScanProgress();
    private static final AtomicLong LAST_NOTIFY_MS = new AtomicLong(0L);
    private static final AtomicBoolean CANCEL_ENRICHMENT = new AtomicBoolean(false);
    private static volatile ExecutorService enrichPool;
    private final UsbScannerDatabase db;

    public UsbMediaScannerEngine(UsbScannerDatabase db) { this.db = db; }
    public static void cancelEnrichment() { CANCEL_ENRICHMENT.set(true); }

    public synchronized void runFastPhase1Scan(Context context, ContentResolver rawResolver, boolean forceFullExifRescan) {
        if (context == null || rawResolver == null) return;
        if (UsbScannerConfig.isMainThread()) { Log.w(UsbScannerConfig.TAG, "Refusing blocking scan on Main Thread"); return; }

        CANCEL_ENRICHMENT.set(true);
        long startMs = System.currentTimeMillis();
        PROGRESS.running = true;
        PROGRESS.phase = "Phase 1: Scanning folders...";
        PROGRESS.phase1Discovered = PROGRESS.phase1Added = PROGRESS.phase1Restored = PROGRESS.phase1Deleted = 0;
        PROGRESS.currentTarget = "";
        if (forceFullExifRescan) db.resetAllMetadataEnrichedFlag();

        long scanId = db.nextScanCycleId();
        int totalAdded = 0, totalRestored = 0, totalDeleted = 0, bumpedForRefresh = 0;

        try {
            Map<String, Long> nativePathToId = new HashMap<>();
            if (UsbScannerConfig.hasStorageRuntimePermission(context)) {
                PROGRESS.currentTarget = "Internal MediaStore";
                int[] nc = syncNativeMediaStoreFast(rawResolver, scanId, nativePathToId);
                totalAdded += nc[0]; totalRestored += nc[1]; totalDeleted += nc[2];

                List<File> fsRoots = UsbScannerConfig.getActiveFilesystemScanRoots(context);
                int[] fc = !fsRoots.isEmpty()
                        ? scanDirectFilesystemFast(context, rawResolver, fsRoots, nativePathToId, scanId)
                        : new int[]{0, 0, db.markAllSourceDeleted(UsbScannerDatabase.SOURCE_FILESYSTEM)};
                totalAdded += fc[0]; totalRestored += fc[1]; totalDeleted += fc[2];
            } else {
                totalDeleted += db.markAllSourceDeleted(UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE);
                totalDeleted += db.markAllSourceDeleted(UsbScannerDatabase.SOURCE_FILESYSTEM);
            }

            List<Uri> safTrees = UsbScannerConfig.getAuthorizedSafTreeUris(context);
            int[] sc = !safTrees.isEmpty()
                    ? scanSafTreesFast(context, rawResolver, safTrees, scanId)
                    : new int[]{0, 0, db.markAllSourceDeleted(UsbScannerDatabase.SOURCE_SAF)};
            totalAdded += sc[0]; totalRestored += sc[1]; totalDeleted += sc[2];

            if (forceFullExifRescan || db.getMetaLong("size_bytes_sync_v1", 0L) == 0L) {
                bumpedForRefresh = db.bumpActiveSafGenerationsNewestFirst();
                db.setMetaLong("size_bytes_sync_v1", 1L);
            }
            db.rebuildSnapshotIfDirty();

            PROGRESS.phase1Added = totalAdded;
            PROGRESS.phase1Restored = totalRestored;
            PROGRESS.phase1Deleted = totalDeleted;
            PROGRESS.lastPhase1ElapsedMs = System.currentTimeMillis() - startMs;
            PROGRESS.totalActive = db.getActiveMediaCount();
            PROGRESS.enrichTotal = db.countUnenrichedActive();
            PROGRESS.enrichDone = 0;
            if (totalAdded > 0 || totalRestored > 0 || totalDeleted > 0 || bumpedForRefresh > 0) {
                notifyMediaStoreObserversNow(rawResolver);
            }
        } catch (Throwable t) {
            Log.e(UsbScannerConfig.TAG, "Phase 1 scan error", t);
        } finally {
            PROGRESS.running = false;
            PROGRESS.currentTarget = "";
        }

        if (UsbScannerConfig.isExifEnrichmentEnabled(context) && db.countUnenrichedActive() > 0) {
            schedulePhase2Enrichment(context.getApplicationContext(), rawResolver);
        } else {
            PROGRESS.phase = "Ready (" + db.getActiveMediaCount() + " items)";
        }
    }

    private void flushBatchResults(ContentResolver rawResolver, long scanId,
                                   List<UsbScannerDatabase.ScannedMediaRecord> upsertBatch,
                                   List<UsbScannerDatabase.ScannedMediaRecord> restoreBatch,
                                   List<Long> seenIds) {
        Comparator<UsbScannerDatabase.ScannedMediaRecord> oldestFirst = (a, b) -> {
            long ta = a.dateTakenMs > 0L ? a.dateTakenMs : (a.dateModifiedSec * 1000L);
            long tb = b.dateTakenMs > 0L ? b.dateTakenMs : (b.dateModifiedSec * 1000L);
            int cmp = Long.compare(ta, tb);
            return cmp != 0 ? cmp : Long.compare(a.id, b.id);
        };
        if (!upsertBatch.isEmpty()) {
            Collections.sort(upsertBatch, oldestFirst);
            int needNewIds = 0;
            for (UsbScannerDatabase.ScannedMediaRecord r : upsertBatch) if (r.id <= 0L) needNewIds++;
            long nextId = needNewIds > 0 ? db.allocateSyntheticIdRange(needNewIds) : 0L;
            long nextGen = db.allocateGenerationRange(upsertBatch.size());
            for (UsbScannerDatabase.ScannedMediaRecord r : upsertBatch) {
                if (r.id <= 0L) r.id = nextId++;
                long gen = nextGen++;
                if (r.generationAdded <= 0L) r.generationAdded = gen;
                r.generationModified = gen;
            }
            for (int i = 0; i < upsertBatch.size(); i += BATCH_FLUSH_SIZE) {
                int end = Math.min(upsertBatch.size(), i + BATCH_FLUSH_SIZE);
                db.upsertBatch(upsertBatch.subList(i, end));
                PROGRESS.totalActive = db.getActiveMediaCount();
                PROGRESS.phase = "Phase 1: Indexed " + end + "/" + upsertBatch.size() + " files...";
                notifyMediaStoreObserversThrottled(rawResolver, PHASE1_NOTIFY_INTERVAL_MS);
            }
        }
        if (!restoreBatch.isEmpty()) {
            Collections.sort(restoreBatch, oldestFirst);
            for (int i = 0; i < restoreBatch.size(); i += BATCH_FLUSH_SIZE) {
                int end = Math.min(restoreBatch.size(), i + BATCH_FLUSH_SIZE);
                db.restoreBatch(restoreBatch.subList(i, end), scanId);
                PROGRESS.totalActive = db.getActiveMediaCount();
                notifyMediaStoreObserversThrottled(rawResolver, PHASE1_NOTIFY_INTERVAL_MS);
            }
        }
        if (!seenIds.isEmpty()) db.markSeenBatch(seenIds, scanId);
    }

    private int[] syncNativeMediaStoreFast(ContentResolver rawResolver, long scanId, Map<String, Long> outPathToId) {
        int added = 0, restored = 0;
        Map<String, UsbScannerDatabase.DiffStub> existingMap = db.loadDiffStubsForSource(UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE);
        List<UsbScannerDatabase.ScannedMediaRecord> upsertBatch = new ArrayList<>(BATCH_FLUSH_SIZE);
        List<UsbScannerDatabase.ScannedMediaRecord> restoreBatch = new ArrayList<>(BATCH_FLUSH_SIZE);
        List<Long> seenIds = new ArrayList<>(BATCH_FLUSH_SIZE);
        boolean has29 = Build.VERSION.SDK_INT >= 29, has30 = Build.VERSION.SDK_INT >= 30;

        UsbMediaStoreBridge.enterInternalQuery();
        try {
            List<String> proj = new ArrayList<>(Arrays.asList(
                    "_id", "_data", "_display_name", "title", "mime_type", "media_type", "_size", "date_added",
                    "date_modified", "datetaken", "width", "height", "orientation", "duration", "bucket_id", "bucket_display_name"));
            if (has29) proj.add("relative_path");
            String sel = "(media_type = 1 OR media_type = 3)" + (has29 ? " AND is_pending = 0" : "") + (has30 ? " AND is_trashed = 0" : "");

            try (Cursor c = rawResolver.query(MediaStore.Files.getContentUri("external"),
                    proj.toArray(new String[0]), sel, null, "date_modified DESC")) {
                while (c != null && c.moveToNext()) {
                    long nativeId = c.getLong(0);
                    String dataPath = c.getString(1);
                    if (nativeId <= 0L || TextUtils.isEmpty(dataPath)) continue;
                    outPathToId.put(dataPath, nativeId);
                    String canonicalKey = "native:" + nativeId;
                    long size = c.getLong(6), dateMod = c.getLong(8);
                    UsbScannerDatabase.DiffStub prev = existingMap.get(canonicalKey);
                    if (prev != null && prev.sizeBytes == size && prev.dateModifiedSec == dateMod) {
                        if (prev.isDeleted == 0) seenIds.add(prev.id);
                        else {
                            UsbScannerDatabase.ScannedMediaRecord r = new UsbScannerDatabase.ScannedMediaRecord();
                            r.id = prev.id;
                            restoreBatch.add(r);
                            restored++;
                        }
                    } else {
                        String displayName = !TextUtils.isEmpty(c.getString(2)) ? c.getString(2) : new File(dataPath).getName();
                        String mime = UsbScannerConfig.resolveMimeType(displayName, c.getString(4));
                        if (mime == null) continue;
                        UsbScannerDatabase.ScannedMediaRecord rec = new UsbScannerDatabase.ScannedMediaRecord();
                        rec.id = nativeId; rec.dataPath = dataPath;
                        String rel = (has29 && !c.isNull(16)) ? c.getString(16) : null;
                        rec.relativePath = !TextUtils.isEmpty(rel) ? rel : UsbScannerConfig.computeRelativePath(dataPath);
                        rec.displayName = displayName;
                        rec.title = !TextUtils.isEmpty(c.getString(3)) ? c.getString(3) : UsbScannerConfig.getTitleFromFileName(displayName);
                        rec.mimeType = mime; rec.mediaType = c.getInt(5); rec.sizeBytes = size;
                        rec.dateAddedSec = c.getLong(7); rec.dateModifiedSec = dateMod;
                        long dt = c.isNull(9) ? 0L : c.getLong(9);
                        rec.dateTakenMs = dt > 0L ? dt : (dateMod * 1000L);
                        rec.width = c.isNull(10) ? 0 : c.getInt(10); rec.height = c.isNull(11) ? 0 : c.getInt(11);
                        rec.orientation = c.isNull(12) ? 0 : c.getInt(12); rec.durationMs = c.isNull(13) ? 0L : c.getLong(13);
                        String parent = new File(dataPath).getParent();
                        rec.bucketId = c.isNull(14) ? UsbScannerConfig.computeBucketId(parent) : c.getInt(14);
                        rec.bucketDisplayName = !TextUtils.isEmpty(c.getString(15)) ? c.getString(15) : UsbScannerConfig.computeBucketDisplayName(parent);
                        long gen = db.nextGenerationNumber();
                        rec.generationAdded = prev != null ? prev.generationAdded : gen; rec.generationModified = gen;
                        rec.canonicalKey = canonicalKey; rec.realFilePath = dataPath;
                        rec.sourceType = UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE;
                        rec.metadataEnriched = 1; rec.lastSeenScanId = scanId;
                        upsertBatch.add(rec); added++;
                    }
                    if (upsertBatch.size() >= BATCH_FLUSH_SIZE) { db.upsertBatch(upsertBatch); upsertBatch.clear(); }
                    if (restoreBatch.size() >= BATCH_FLUSH_SIZE) { db.restoreBatch(restoreBatch, scanId); restoreBatch.clear(); }
                    if (seenIds.size() >= BATCH_FLUSH_SIZE) { db.markSeenBatch(seenIds, scanId); seenIds.clear(); }
                }
            }
        } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Native MediaStore sync warning", t); }
        finally { UsbMediaStoreBridge.exitInternalQuery(); }

        flushBatchResults(rawResolver, scanId, upsertBatch, restoreBatch, seenIds);
        return new int[]{added, restored, db.markUnseenAsDeleted(UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE, scanId)};
    }

    private int[] scanDirectFilesystemFast(Context context, ContentResolver rawResolver, List<File> roots,
                                           Map<String, Long> nativePathToId, long scanId) {
        Map<String, UsbScannerDatabase.DiffStub> existingMap = db.loadDiffStubsForSource(UsbScannerDatabase.SOURCE_FILESYSTEM);
        List<UsbScannerDatabase.ScannedMediaRecord> upsertBatch = new ArrayList<>(BATCH_FLUSH_SIZE);
        List<UsbScannerDatabase.ScannedMediaRecord> restoreBatch = new ArrayList<>(BATCH_FLUSH_SIZE);
        List<Long> seenIds = new ArrayList<>(BATCH_FLUSH_SIZE);
        Set<String> visitedDirs = new HashSet<>();
        int[] counters = {0, 0};
        boolean respectNomedia = UsbScannerConfig.isRespectNomediaNonDcim(context);
        boolean tagUsb = UsbScannerConfig.isTagUsbFoldersEnabled(context);

        for (File root : roots) {
            PROGRESS.currentTarget = root.getAbsolutePath();
            boolean isRem = !root.getAbsolutePath().startsWith("/storage/emulated/") && !root.getAbsolutePath().startsWith("/sdcard");
            traverseFsFast(root, 0, isRem, respectNomedia, tagUsb, visitedDirs, nativePathToId, existingMap,
                    upsertBatch, restoreBatch, seenIds, scanId, counters, rawResolver);
        }
        flushBatchResults(rawResolver, scanId, upsertBatch, restoreBatch, seenIds);
        return new int[]{counters[0], counters[1], db.markUnseenAsDeleted(UsbScannerDatabase.SOURCE_FILESYSTEM, scanId)};
    }

    private void traverseFsFast(File dir, int depth, boolean isRemovable, boolean respectNomedia, boolean tagUsb,
                                Set<String> visitedDirs, Map<String, Long> nativePathToId,
                                Map<String, UsbScannerDatabase.DiffStub> existingMap,
                                List<UsbScannerDatabase.ScannedMediaRecord> upsertBatch,
                                List<UsbScannerDatabase.ScannedMediaRecord> restoreBatch,
                                List<Long> seenIds, long scanId, int[] counters, ContentResolver rawResolver) {
        if (dir == null || depth > UsbScannerConfig.MAX_SCAN_DEPTH) return;
        String dirCanonical;
        try { dirCanonical = dir.getCanonicalPath(); } catch (Throwable t) { dirCanonical = dir.getAbsolutePath(); }
        if (!visitedDirs.add(dirCanonical)) return;
        if (respectNomedia && !dirCanonical.toLowerCase(Locale.ROOT).contains("/dcim") && new File(dir, ".nomedia").exists()) return;

        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (PROGRESS.phase1Discovered >= UsbScannerConfig.MAX_FILES_PER_SCAN) return;
            String name = child.getName();
            if (child.isDirectory()) {
                if (!UsbScannerConfig.isIgnoredDirectoryName(name, isRemovable && depth == 0)) {
                    traverseFsFast(child, depth + 1, isRemovable, respectNomedia, tagUsb, visitedDirs, nativePathToId,
                            existingMap, upsertBatch, restoreBatch, seenIds, scanId, counters, rawResolver);
                }
                continue;
            }
            if (!child.isFile() || UsbScannerConfig.isTemporaryOrHiddenFile(name)) continue;
            int mediaType = UsbScannerConfig.resolveMediaType(name, null);
            String mimeType = mediaType != 0 ? UsbScannerConfig.resolveMimeType(name, null) : null;
            long size = child.length();
            if (mediaType == 0 || mimeType == null || !UsbScannerConfig.isWithinBackupSizeLimit(size)) continue;

            String path;
            try { path = child.getCanonicalPath(); } catch (Throwable t) { path = child.getAbsolutePath(); }
            if (nativePathToId.containsKey(path)) continue;

            PROGRESS.phase1Discovered++;
            long lastModMs = child.lastModified();
            if (lastModMs <= 0L) lastModMs = System.currentTimeMillis();
            long modSec = Math.max(1L, lastModMs / 1000L);
            String key = "file:" + path;
            String parentPath = new File(path).getParent();
            String baseBucket = UsbScannerConfig.computeBucketDisplayName(parentPath);
            String bucketName = (isRemovable && tagUsb) ? (baseBucket + " (USB)") : baseBucket;

            UsbScannerDatabase.DiffStub prev = existingMap.get(key);
            if (prev != null && prev.sizeBytes == size && prev.dateModifiedSec == modSec) {
                if (prev.isDeleted == 0 && TextUtils.equals(prev.bucketDisplayName, bucketName)) seenIds.add(prev.id);
                else {
                    UsbScannerDatabase.ScannedMediaRecord r = new UsbScannerDatabase.ScannedMediaRecord();
                    r.id = prev.id; r.bucketDisplayName = bucketName; r.bucketId = UsbScannerConfig.computeBucketId(parentPath);
                    restoreBatch.add(r); counters[1]++;
                }
            } else {
                UsbScannerDatabase.ScannedMediaRecord rec = new UsbScannerDatabase.ScannedMediaRecord();
                rec.id = (prev != null && prev.id > 0L) ? prev.id : db.allocateSyntheticIdRange(1);
                rec.dataPath = path; rec.relativePath = UsbScannerConfig.computeRelativePath(path);
                rec.displayName = name; rec.title = UsbScannerConfig.getTitleFromFileName(name);
                rec.mimeType = mimeType; rec.mediaType = mediaType; rec.sizeBytes = size;
                rec.dateAddedSec = rec.dateModifiedSec = modSec;
                long fnDate = UsbScannerConfig.parseDateFromFileName(name);
                rec.dateTakenMs = fnDate > 0L ? fnDate : lastModMs;
                long gen = db.nextGenerationNumber();
                rec.generationAdded = prev != null ? prev.generationAdded : gen; rec.generationModified = gen;
                rec.bucketId = UsbScannerConfig.computeBucketId(parentPath); rec.bucketDisplayName = bucketName;
                rec.canonicalKey = key; rec.realFilePath = path;
                rec.sourceType = UsbScannerDatabase.SOURCE_FILESYSTEM; rec.lastSeenScanId = scanId;
                upsertBatch.add(rec); counters[0]++;
            }
            if (upsertBatch.size() >= BATCH_FLUSH_SIZE) {
                db.upsertBatch(upsertBatch); upsertBatch.clear();
                PROGRESS.totalActive = db.getActiveMediaCount();
                notifyMediaStoreObserversThrottled(rawResolver, PHASE1_NOTIFY_INTERVAL_MS);
            }
            if (restoreBatch.size() >= BATCH_FLUSH_SIZE) { db.restoreBatch(restoreBatch, scanId); restoreBatch.clear(); }
            if (seenIds.size() >= BATCH_FLUSH_SIZE) { db.markSeenBatch(seenIds, scanId); seenIds.clear(); }
        }
    }

    private int[] scanSafTreesFast(Context context, ContentResolver rawResolver, List<Uri> treeUris, long scanId) {
        Map<String, UsbScannerDatabase.DiffStub> existingMap = db.loadDiffStubsForSource(UsbScannerDatabase.SOURCE_SAF);
        List<UsbScannerDatabase.ScannedMediaRecord> upsertBatch = new ArrayList<>(BATCH_FLUSH_SIZE);
        List<UsbScannerDatabase.ScannedMediaRecord> restoreBatch = new ArrayList<>(BATCH_FLUSH_SIZE);
        List<Long> seenIds = new ArrayList<>(BATCH_FLUSH_SIZE);
        int[] counters = {0, 0};
        boolean tagUsb = UsbScannerConfig.isTagUsbFoldersEnabled(context);
        boolean useVol = UsbScannerConfig.isUseUsbVolumeNameEnabled(context);

        UsbMediaStoreBridge.enterInternalQuery();
        try {
            for (Uri treeUri : treeUris) {
                if (treeUri == null) continue;
                try {
                    String rootDocId = DocumentsContract.getTreeDocumentId(treeUri);
                    String volId = UsbScannerConfig.extractVolumeIdFromDocId(rootDocId);
                    PROGRESS.currentTarget = UsbScannerConfig.formatFriendlySafLabel(treeUri);
                    traverseSafFast(rawResolver, treeUri, treeUri.toString(), volId,
                            UsbScannerConfig.computeVolumeNameForSaf(volId, useVol), rootDocId,
                            UsbScannerConfig.extractSubPathFromDocId(rootDocId), 0, tagUsb, new HashSet<>(),
                            existingMap, upsertBatch, restoreBatch, seenIds, scanId, counters);
                } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "SAF tree unavailable: " + treeUri, t); }
            }
        } finally { UsbMediaStoreBridge.exitInternalQuery(); }

        flushBatchResults(rawResolver, scanId, upsertBatch, restoreBatch, seenIds);
        return new int[]{counters[0], counters[1], db.markUnseenAsDeleted(UsbScannerDatabase.SOURCE_SAF, scanId)};
    }

    private void traverseSafFast(ContentResolver rawResolver, Uri treeUri, String treeUriStr, String volumeId,
                                 String targetVolumeName, String parentDocId, String currentSubPath, int depth,
                                 boolean tagUsb, Set<String> visitedDocs, Map<String, UsbScannerDatabase.DiffStub> existingMap,
                                 List<UsbScannerDatabase.ScannedMediaRecord> upsertBatch,
                                 List<UsbScannerDatabase.ScannedMediaRecord> restoreBatch,
                                 List<Long> seenIds, long scanId, int[] counters) {
        if (depth > UsbScannerConfig.MAX_SCAN_DEPTH || TextUtils.isEmpty(parentDocId) || !visitedDocs.add(parentDocId)) return;
        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId);
        String[] proj = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED};
        boolean isRemovableRoot = (depth == 0) && !"primary".equalsIgnoreCase(volumeId);

        try (Cursor c = rawResolver.query(childrenUri, proj, null, null, null)) {
            while (c != null && c.moveToNext()) {
                if (PROGRESS.phase1Discovered >= UsbScannerConfig.MAX_FILES_PER_SCAN) return;
                String docId = c.getString(0), displayName = c.getString(1), mimeType = c.getString(2);
                if (TextUtils.isEmpty(docId) || TextUtils.isEmpty(displayName)) continue;

                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mimeType)) {
                    if (!UsbScannerConfig.isIgnoredDirectoryName(displayName, isRemovableRoot)) {
                        String nextSub = TextUtils.isEmpty(currentSubPath) ? displayName : (currentSubPath + "/" + displayName);
                        traverseSafFast(rawResolver, treeUri, treeUriStr, volumeId, targetVolumeName, docId, nextSub,
                                depth + 1, tagUsb, visitedDocs, existingMap, upsertBatch, restoreBatch, seenIds, scanId, counters);
                    }
                    continue;
                }
                if (UsbScannerConfig.isTemporaryOrHiddenFile(displayName)) continue;
                int mediaType = UsbScannerConfig.resolveMediaType(displayName, mimeType);
                String resolvedMime = mediaType != 0 ? UsbScannerConfig.resolveMimeType(displayName, mimeType) : null;
                long size = c.isNull(3) ? -1L : c.getLong(3);
                if (mediaType == 0 || resolvedMime == null || (size >= 0L && !UsbScannerConfig.isWithinBackupSizeLimit(size))) continue;

                PROGRESS.phase1Discovered++;
                String docUriStr = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId).toString();
                String key = "saf:" + docUriStr;
                long lastModMs = c.isNull(4) ? System.currentTimeMillis() : c.getLong(4);
                long modSec = Math.max(1L, (lastModMs > 0L ? lastModMs : System.currentTimeMillis()) / 1000L);
                long effSize = Math.max(0L, size);
                UsbScannerConfig.SafPathInfo pi = UsbScannerConfig.buildCleanSafPathInfo(volumeId, currentSubPath, displayName, tagUsb);
                long fnDateMs = UsbScannerConfig.parseDateFromFileName(displayName);
                long phase1DateMs = fnDateMs > 0L ? fnDateMs : (modSec * 1000L);

                UsbScannerDatabase.DiffStub prev = existingMap.get(key);
                if (prev != null && prev.sizeBytes == effSize && prev.dateModifiedSec == modSec) {
                    boolean unchangedMeta = prev.isDeleted == 0 && TextUtils.equals(prev.bucketDisplayName, pi.bucketDisplayName)
                            && TextUtils.equals(prev.dataPath, pi.syntheticDataPath) && TextUtils.equals(prev.volumeName, targetVolumeName);
                    if (unchangedMeta) {
                        seenIds.add(prev.id);
                    } else {
                        UsbScannerDatabase.ScannedMediaRecord r = new UsbScannerDatabase.ScannedMediaRecord();
                        r.id = prev.id; r.dateModifiedSec = modSec; r.dateTakenMs = phase1DateMs;
                        r.dataPath = pi.syntheticDataPath; r.relativePath = pi.relativePath;
                        r.bucketId = pi.bucketId; r.bucketDisplayName = pi.bucketDisplayName;
                        r.volumeName = targetVolumeName; r.safTreeUri = treeUriStr;
                        restoreBatch.add(r); counters[1]++;
                    }
                } else {
                    UsbScannerDatabase.ScannedMediaRecord rec = new UsbScannerDatabase.ScannedMediaRecord();
                    rec.id = (prev != null && prev.id > 0L) ? prev.id : 0L;
                    rec.dataPath = pi.syntheticDataPath; rec.relativePath = pi.relativePath;
                    rec.displayName = displayName; rec.title = UsbScannerConfig.getTitleFromFileName(displayName);
                    rec.mimeType = resolvedMime; rec.mediaType = mediaType; rec.sizeBytes = effSize;
                    rec.dateAddedSec = rec.dateModifiedSec = modSec; rec.dateTakenMs = phase1DateMs;
                    rec.generationAdded = prev != null ? prev.generationAdded : 0L;
                    rec.bucketId = pi.bucketId; rec.bucketDisplayName = pi.bucketDisplayName; rec.volumeName = targetVolumeName;
                    rec.canonicalKey = key; rec.safUri = docUriStr; rec.safTreeUri = treeUriStr;
                    rec.sourceType = UsbScannerDatabase.SOURCE_SAF;
                    rec.metadataEnriched = (mediaType == UsbScannerConfig.MEDIA_TYPE_IMAGE && fnDateMs > 0L) ? 1 : 0;
                    rec.lastSeenScanId = scanId;
                    upsertBatch.add(rec); counters[0]++;
                }
                if (seenIds.size() >= BATCH_FLUSH_SIZE) { db.markSeenBatch(seenIds, scanId); seenIds.clear(); }
            }
        } catch (SecurityException se) {
            Log.i(UsbScannerConfig.TAG, "SAF node permission unavailable: " + parentDocId);
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Failed traversing SAF node " + parentDocId, t);
        }
    }

    private static synchronized ExecutorService getEnrichPool() {
        if (enrichPool == null || enrichPool.isShutdown()) {
            enrichPool = Executors.newFixedThreadPool(1, r -> {
                Thread t = new Thread(() -> {
                    try { Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND); } catch (Throwable ignored) {}
                    r.run();
                }, "MorpheUsbExifWorker");
                t.setDaemon(true);
                return t;
            });
        }
        return enrichPool;
    }

    private void schedulePhase2Enrichment(final Context appCtx, final ContentResolver rawResolver) {
        CANCEL_ENRICHMENT.set(false);
        Thread coord = new Thread(() -> runPhase2EnrichmentLoop(appCtx, rawResolver), "MorpheUsbExifCoord");
        coord.setDaemon(true);
        coord.start();
    }

    private void runPhase2EnrichmentLoop(Context appCtx, ContentResolver rawResolver) {
        int totalPending = db.countUnenrichedActive();
        if (totalPending <= 0) {
            PROGRESS.enriching = false;
            PROGRESS.phase = "Ready (" + db.getActiveMediaCount() + " items)";
            return;
        }
        PROGRESS.enriching = true; PROGRESS.enrichTotal = totalPending; PROGRESS.enrichDone = 0;
        PROGRESS.phase = "Phase 2: Enriching EXIF 0 / " + totalPending;
        ExecutorService pool = getEnrichPool();
        AtomicInteger doneCounter = new AtomicInteger(0);
        int pendingChanged = 0;

        try {
            while (!CANCEL_ENRICHMENT.get() && UsbScannerConfig.isExifEnrichmentEnabled(appCtx)) {
                List<UsbScannerDatabase.ScannedMediaRecord> batch = db.queryUnenrichedBatch(ENRICH_BATCH_SIZE);
                if (batch.isEmpty()) break;
                List<Callable<UsbScannerDatabase.ScannedMediaRecord>> tasks = new ArrayList<>(batch.size());
                for (UsbScannerDatabase.ScannedMediaRecord rec : batch) tasks.add(() -> enrichSingleRecord(appCtx, rawResolver, rec));

                List<UsbScannerDatabase.ScannedMediaRecord> updated = new ArrayList<>(batch.size());
                for (Future<UsbScannerDatabase.ScannedMediaRecord> f : pool.invokeAll(tasks)) {
                    if (CANCEL_ENRICHMENT.get()) break;
                    try { UsbScannerDatabase.ScannedMediaRecord r = f.get(); if (r != null) updated.add(r); }
                    catch (Throwable ignored) {}
                }
                if (!updated.isEmpty()) {
                    pendingChanged += db.updateMetadataBatch(updated);
                    int done = doneCounter.addAndGet(updated.size());
                    PROGRESS.enrichDone = done;
                    PROGRESS.phase = "Phase 2: EXIF " + done + " / " + totalPending;
                    if (pendingChanged >= 500) {
                        db.rebuildSnapshotIfDirty();
                        notifyMediaStoreObserversThrottled(rawResolver, PHASE2_NOTIFY_INTERVAL_MS);
                        pendingChanged = 0;
                    }
                }
                try { Thread.sleep(PHASE2_BATCH_YIELD_MS); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
            }
            if (!CANCEL_ENRICHMENT.get()) {
                db.rebuildSnapshotIfDirty();
                if (pendingChanged > 0) notifyMediaStoreObserversNow(rawResolver);
            }
        } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Phase 2 EXIF enrichment interrupted", t); }
        finally {
            PROGRESS.enriching = false;
            PROGRESS.totalActive = db.getActiveMediaCount();
            if (!PROGRESS.running) PROGRESS.phase = "Ready (" + PROGRESS.totalActive + " items)";
        }
    }

    private static UsbScannerDatabase.ScannedMediaRecord enrichSingleRecord(
            Context appCtx, ContentResolver rawResolver, UsbScannerDatabase.ScannedMediaRecord rec) {
        if (CANCEL_ENRICHMENT.get()) return null;
        UsbMediaStoreBridge.enterInternalQuery();
        try {
            UsbMetadataExtractor.MediaMetadata meta = null;
            if (!TextUtils.isEmpty(rec.realFilePath)) {
                meta = UsbMetadataExtractor.extractFromFile(new File(rec.realFilePath), rec.mediaType, rec.dateTakenMs);
            } else if (!TextUtils.isEmpty(rec.safUri)) {
                meta = UsbMetadataExtractor.extractFromSafUri(appCtx, rawResolver, Uri.parse(rec.safUri), rec.mediaType, rec.dateTakenMs);
            }
            if (meta != null && meta.valid) {
                if (meta.width > 0) rec.width = meta.width;
                if (meta.height > 0) rec.height = meta.height;
                rec.orientation = meta.orientation;
                if (meta.dateTakenMs > 0L) rec.dateTakenMs = meta.dateTakenMs;
                if (meta.durationMs > 0L) rec.durationMs = meta.durationMs;
            }
            rec.metadataEnriched = 1;
            return rec;
        } catch (Throwable ignored) { rec.metadataEnriched = 1; return rec; }
        finally { UsbMediaStoreBridge.exitInternalQuery(); }
    }

    public static void notifyMediaStoreObserversThrottled(ContentResolver resolver, long minIntervalMs) {
        long now = System.currentTimeMillis(), prev = LAST_NOTIFY_MS.get();
        if (now - prev >= minIntervalMs && LAST_NOTIFY_MS.compareAndSet(prev, now)) notifyMediaStoreObserversNow(resolver);
    }

    public static void notifyMediaStoreObserversNow(ContentResolver resolver) {
        if (resolver == null) return;
        try {
            resolver.notifyChange(MediaStore.Files.getContentUri("external"), null);
            resolver.notifyChange(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null);
            resolver.notifyChange(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null);
        } catch (Throwable ignored) {}
    }
}

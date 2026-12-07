package app.morphe.extension.gphotos.mediascanner;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Independent Media Scanner engine performing:
 * 1. Optional native MediaStore reconciliation (filtering out stale/deleted MediaStore rows
 *    and binding existing native _id values to prevent duplicates).
 * 2. Direct filesystem traversal with canonical-path symlink loop prevention, incremental
 *    (size, mtime) skip, move/rename identity preservation, and corrupt-file rejection.
 * 3. Storage Access Framework (SAF) DocumentTree traversal via ContentResolver streams.
 */
public final class FileSystemAndSafScanner {

    public static final class ScanSummary {
        public final long scanId;
        public final int addedCount;
        public final int updatedCount;
        public final int movedCount;
        public final int deletedCount;
        public final int unchangedCount;
        public final int skippedInvalidCount;
        public final int totalActiveCount;
        public final long elapsedMs;

        public ScanSummary(
                long scanId,
                int addedCount,
                int updatedCount,
                int movedCount,
                int deletedCount,
                int unchangedCount,
                int skippedInvalidCount,
                int totalActiveCount,
                long elapsedMs
        ) {
            this.scanId = scanId;
            this.addedCount = addedCount;
            this.updatedCount = updatedCount;
            this.movedCount = movedCount;
            this.deletedCount = deletedCount;
            this.unchangedCount = unchangedCount;
            this.skippedInvalidCount = skippedInvalidCount;
            this.totalActiveCount = totalActiveCount;
            this.elapsedMs = elapsedMs;
        }

        public boolean hasChanges() {
            return (addedCount + updatedCount + movedCount + deletedCount) > 0;
        }

        @Override
        public String toString() {
            return "ScanSummary{scanId=" + scanId
                    + ", added=" + addedCount
                    + ", updated=" + updatedCount
                    + ", moved=" + movedCount
                    + ", deleted=" + deletedCount
                    + ", unchanged=" + unchangedCount
                    + ", skippedInvalid=" + skippedInvalidCount
                    + ", totalActive=" + totalActiveCount
                    + ", elapsedMs=" + elapsedMs + "}";
        }
    }

    private static final class CandidateFile {
        final File file;
        final String canonicalPath;
        final String canonicalKey;
        final String fileName;
        final int mediaType;
        final String mimeType;
        final long sizeBytes;
        final long lastModifiedMs;
        final long lastModifiedSec;

        CandidateFile(
                File file,
                String canonicalPath,
                String fileName,
                int mediaType,
                String mimeType,
                long sizeBytes,
                long lastModifiedMs
        ) {
            this.file = file;
            this.canonicalPath = canonicalPath;
            this.canonicalKey = "file:" + canonicalPath;
            this.fileName = fileName;
            this.mediaType = mediaType;
            this.mimeType = mimeType;
            this.sizeBytes = sizeBytes;
            this.lastModifiedMs = lastModifiedMs;
            this.lastModifiedSec = Math.max(1L, lastModifiedMs / 1000L);
        }
    }

    private static final long MIN_NOTIFY_INTERVAL_MS = 5000L;
    private static final AtomicLong LAST_NOTIFY_MS = new AtomicLong(0L);

    private final MediaScannerDatabase db;

    public FileSystemAndSafScanner(MediaScannerDatabase db) {
        this.db = db;
    }

    /**
     * Runs a complete incremental scan cycle across native MediaStore (if available),
     * accessible filesystem scan roots, and persisted SAF document trees.
     */
    public synchronized ScanSummary runScan(Context context, ContentResolver rawResolver, boolean forceFullMetadata) {
        return runScan(context, rawResolver, forceFullMetadata, false);
    }

    public synchronized ScanSummary runScan(
            Context context,
            ContentResolver rawResolver,
            boolean forceFullMetadata,
            boolean bypassNotifyThrottle
    ) {
        if (MediaScannerConfig.isMainThread() && MediaStoreBridge.isAutoBackgroundScanEnabled()) {
            Log.w(MediaScannerConfig.TAG, "Refusing blocking media scan on Main Thread", null);
            return null;
        }
        long startNs = System.nanoTime();
        long scanId = db.nextScanCycleId();

        int added = 0;
        int updated = 0;
        int moved = 0;
        int deleted = 0;
        int unchanged = 0;
        int skippedInvalid = 0;

        // Step 1: Reconcile with native MediaStore if accessible
        Map<String, Long> nativePathToId = new HashMap<>();
        if (rawResolver != null && MediaScannerConfig.hasStorageRuntimePermission(context)) {
            reconcileNativeMediaStore(rawResolver, nativePathToId);
        }

        // Step 2: Direct Filesystem Scan
        if (!MediaScannerConfig.hasStorageRuntimePermission(context)) {
            // Permission lost or not granted: mark filesystem items inaccessible/deleted
            deleted += db.markAllSourceDeleted(MediaScannerDatabase.SOURCE_FILESYSTEM);
        } else {
            List<File> roots = MediaScannerConfig.getActiveFilesystemScanRoots(context);
            List<CandidateFile> candidates = new ArrayList<>();
            Set<String> visitedDirs = new HashSet<>();
            Set<String> seenFiles = new HashSet<>();
            int[] invalidCounter = new int[]{0};

            for (File root : roots) {
                collectFilesystemCandidates(
                        root,
                        0,
                        visitedDirs,
                        seenFiles,
                        candidates,
                        invalidCounter
                );
            }
            skippedInvalid += invalidCounter[0];

            List<CandidateFile> newCandidates = new ArrayList<>();

            // Pass 2A: Match existing canonical keys first (fast incremental check)
            for (CandidateFile cf : candidates) {
                MediaScannerDatabase.ScannedMediaRecord existing = db.getRecordByCanonicalKey(cf.canonicalKey);
                if (existing != null) {
                    boolean unchangedFile = !forceFullMetadata
                            && existing.isDeleted == 0
                            && existing.sizeBytes == cf.sizeBytes
                            && existing.dateModifiedSec == cf.lastModifiedSec;
                    if (unchangedFile) {
                        db.markSeenInScan(existing.id, scanId);
                        unchanged++;
                    } else {
                        MetadataExtractor.MediaMetadata meta = MetadataExtractor.extractFromFile(
                                cf.file, cf.mediaType, cf.lastModifiedMs);
                        if (!meta.isValidMedia) {
                            skippedInvalid++;
                            continue;
                        }
                        populateRecordFromCandidate(existing, cf, meta, scanId, false);
                        db.upsertRecord(existing);
                        updated++;
                    }
                } else {
                    newCandidates.add(cf);
                }
            }

            // Pass 2B: Process new candidate paths (detecting moved/renamed files before allocating new IDs)
            List<String> newlyAddedPathsForSystemHint = new ArrayList<>();
            for (CandidateFile cf : newCandidates) {
                MetadataExtractor.MediaMetadata meta = MetadataExtractor.extractFromFile(
                        cf.file, cf.mediaType, cf.lastModifiedMs);
                if (!meta.isValidMedia) {
                    skippedInvalid++;
                    continue;
                }

                // Check if this file was moved or renamed from an unseen record whose old file was deleted
                MediaScannerDatabase.ScannedMediaRecord movedRecord = db.findMovedOrRenamedCandidate(
                        cf.sizeBytes, meta.contentIdentityHash, scanId);
                if (movedRecord != null) {
                    populateRecordFromCandidate(movedRecord, cf, meta, scanId, false);
                    db.upsertRecord(movedRecord);
                    moved++;
                } else {
                    MediaScannerDatabase.ScannedMediaRecord fresh = new MediaScannerDatabase.ScannedMediaRecord();
                    Long nativeId = nativePathToId.get(cf.canonicalPath);
                    if (nativeId != null && nativeId > 0L && db.getRecordById(nativeId) == null) {
                        fresh.id = nativeId;
                    } else {
                        fresh.id = db.nextSyntheticMediaId();
                    }
                    populateRecordFromCandidate(fresh, cf, meta, scanId, true);
                    db.upsertRecord(fresh);
                    added++;
                    newlyAddedPathsForSystemHint.add(cf.canonicalPath);
                }
            }

            // Pass 2C: Mark any unseen filesystem records as deleted
            deleted += db.markUnseenAsDeleted(MediaScannerDatabase.SOURCE_FILESYSTEM, scanId);

            // Courtesy non-blocking hint to Android's native MediaScannerConnection
            if (context != null && !newlyAddedPathsForSystemHint.isEmpty()) {
                try {
                    String[] pathsArr = newlyAddedPathsForSystemHint.toArray(new String[0]);
                    MediaScannerConnection.scanFile(context, pathsArr, null, null);
                } catch (Throwable ignored) {
                }
            }
        }

        // Step 3: Storage Access Framework (SAF) DocumentTree Scan
        if (!MediaScannerConfig.hasSafPersistedPermissions(context)) {
            deleted += db.markAllSourceDeleted(MediaScannerDatabase.SOURCE_SAF);
        } else if (rawResolver != null) {
            List<Uri> safTrees = MediaScannerConfig.getAuthorizedSafTreeUris(context);
            int[] safCounts = scanSafTrees(rawResolver, safTrees, scanId, forceFullMetadata);
            added += safCounts[0];
            updated += safCounts[1];
            unchanged += safCounts[2];
            skippedInvalid += safCounts[3];
            deleted += db.markUnseenAsDeleted(MediaScannerDatabase.SOURCE_SAF, scanId);
        }

        int totalActive = db.getActiveMediaCount();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        ScanSummary summary = new ScanSummary(
                scanId,
                added,
                updated,
                moved,
                deleted,
                unchanged,
                skippedInvalid,
                totalActive,
                elapsedMs
        );

        // Step 4: Notify Google Photos ContentObservers when changes occurred
        Log.i(MediaScannerConfig.TAG, "Completed " + summary);
        if (summary.hasChanges() && rawResolver != null) {
            if (bypassNotifyThrottle) {
                notifyMediaStoreObserversNow(rawResolver);
            } else {
                notifyMediaStoreObservers(rawResolver);
            }
        }

        return summary;
    }

    /**
     * Direct programmatic ingestion of a SAF Document entry (used both by SAF tree traversal
     * and by direct SAF URI registration).
     */
    public synchronized boolean ingestSafDocument(
            ContentResolver rawResolver,
            Uri documentUri,
            String displayName,
            String mimeType,
            String relativeFolderPath,
            long sizeBytes,
            long lastModifiedMs,
            long scanId,
            boolean forceFullMetadata,
            int[] countsOut // [added, updated, unchanged, skippedInvalid]
    ) {
        if (documentUri == null || TextUtils.isEmpty(displayName)) {
            if (countsOut != null) countsOut[3]++;
            return false;
        }
        if (MediaScannerConfig.isTemporaryOrHiddenFile(displayName)) {
            return false;
        }
        int mediaType = MediaScannerConfig.resolveMediaType(displayName, mimeType);
        if (mediaType != MediaScannerConfig.MEDIA_TYPE_IMAGE && mediaType != MediaScannerConfig.MEDIA_TYPE_VIDEO) {
            return false;
        }
        String resolvedMime = MediaScannerConfig.resolveMimeType(displayName, mimeType);
        if (resolvedMime == null) {
            if (countsOut != null) countsOut[3]++;
            return false;
        }
        if (sizeBytes >= 0 && !MediaScannerConfig.isWithinBackupSizeLimit(sizeBytes)) {
            if (countsOut != null) countsOut[3]++;
            return false;
        }

        String cleanRel = (relativeFolderPath == null || relativeFolderPath.trim().isEmpty())
                ? "DCIM/SAF/"
                : relativeFolderPath.replace('\\', '/');
        if (cleanRel.startsWith("/")) cleanRel = cleanRel.substring(1);
        if (!cleanRel.endsWith("/")) cleanRel = cleanRel + "/";

        String syntheticParent = "/storage/emulated/0/" + cleanRel.substring(0, cleanRel.length() - 1);
        String syntheticDataPath = syntheticParent + "/" + displayName;
        String canonicalKey = "saf:" + documentUri.toString();
        long modSec = Math.max(1L, (lastModifiedMs > 0 ? lastModifiedMs : System.currentTimeMillis()) / 1000L);

        MediaScannerDatabase.ScannedMediaRecord existing = db.getRecordByCanonicalKey(canonicalKey);
        if (existing != null) {
            if (!forceFullMetadata
                    && existing.isDeleted == 0
                    && (sizeBytes <= 0 || existing.sizeBytes == sizeBytes)
                    && existing.dateModifiedSec == modSec) {
                db.markSeenInScan(existing.id, scanId);
                if (countsOut != null) countsOut[2]++;
                return true;
            }
        }

        MetadataExtractor.MediaMetadata meta = MetadataExtractor.extractFromSafUri(
                rawResolver,
                documentUri,
                mediaType,
                sizeBytes,
                lastModifiedMs
        );
        if (!meta.isValidMedia) {
            if (countsOut != null) countsOut[3]++;
            return false;
        }

        long gen = db.nextGenerationNumber();
        MediaScannerDatabase.ScannedMediaRecord record = existing != null
                ? existing
                : new MediaScannerDatabase.ScannedMediaRecord();
        if (existing == null) {
            record.id = db.nextSyntheticMediaId();
            record.dateAddedSec = modSec;
            record.generationAdded = gen;
        }
        record.dataPath = syntheticDataPath;
        record.relativePath = cleanRel;
        record.displayName = displayName;
        record.title = MediaScannerConfig.getTitleFromFileName(displayName);
        record.mimeType = resolvedMime;
        record.mediaType = mediaType;
        record.sizeBytes = sizeBytes > 0 ? sizeBytes : MediaScannerConfig.MIN_VALID_FILE_SIZE_BYTES;
        record.dateModifiedSec = modSec;
        record.dateTakenMs = meta.dateTakenMs;
        record.generationModified = gen;
        record.width = meta.width;
        record.height = meta.height;
        record.orientation = meta.orientation;
        record.durationMs = meta.durationMs;
        record.bucketId = MediaScannerConfig.computeBucketId(syntheticParent);
        record.bucketDisplayName = MediaScannerConfig.computeBucketDisplayName(syntheticParent);
        record.canonicalKey = canonicalKey;
        record.realFilePath = null;
        record.safUri = documentUri.toString();
        record.sourceType = MediaScannerDatabase.SOURCE_SAF;
        record.contentIdentityHash = meta.contentIdentityHash;
        record.lastSeenScanId = scanId;
        record.isDeleted = 0;

        db.upsertRecord(record);
        if (countsOut != null) {
            if (existing == null) countsOut[0]++;
            else countsOut[1]++;
        }
        return true;
    }

    private void populateRecordFromCandidate(
            MediaScannerDatabase.ScannedMediaRecord record,
            CandidateFile cf,
            MetadataExtractor.MediaMetadata meta,
            long scanId,
            boolean isNew
    ) {
        long gen = db.nextGenerationNumber();
        String normalizedDataPath = cf.canonicalPath.replace('\\', '/');
        int lastSlash = normalizedDataPath.lastIndexOf('/');
        String parentPath = lastSlash > 0
                ? normalizedDataPath.substring(0, lastSlash)
                : "/storage/emulated/0/DCIM/Camera";

        if (isNew) {
            record.dateAddedSec = cf.lastModifiedSec;
            record.generationAdded = gen;
        }
        record.dataPath = normalizedDataPath;
        record.relativePath = MediaScannerConfig.computeRelativePath(normalizedDataPath);
        record.displayName = cf.fileName;
        record.title = MediaScannerConfig.getTitleFromFileName(cf.fileName);
        record.mimeType = cf.mimeType;
        record.mediaType = cf.mediaType;
        record.sizeBytes = cf.sizeBytes;
        record.dateModifiedSec = cf.lastModifiedSec;
        record.dateTakenMs = meta.dateTakenMs;
        record.generationModified = gen;
        record.width = meta.width;
        record.height = meta.height;
        record.orientation = meta.orientation;
        record.durationMs = meta.durationMs;
        record.bucketId = MediaScannerConfig.computeBucketId(parentPath);
        record.bucketDisplayName = MediaScannerConfig.computeBucketDisplayName(parentPath);
        record.canonicalKey = cf.canonicalKey;
        record.realFilePath = cf.canonicalPath;
        record.safUri = null;
        record.sourceType = MediaScannerDatabase.SOURCE_FILESYSTEM;
        record.contentIdentityHash = meta.contentIdentityHash;
        record.lastSeenScanId = scanId;
        record.isDeleted = 0;
    }

    private void collectFilesystemCandidates(
            File dir,
            int depth,
            Set<String> visitedCanonicalDirs,
            Set<String> seenCanonicalFiles,
            List<CandidateFile> outCandidates,
            int[] invalidCounter
    ) {
        if (dir == null || depth > MediaScannerConfig.MAX_SCAN_DEPTH) {
            return;
        }
        if (outCandidates.size() >= MediaScannerConfig.MAX_FILES_PER_SCAN) {
            return;
        }
        if (!dir.exists() || !dir.isDirectory() || !dir.canRead()) {
            return;
        }
        if (depth > 0 && MediaScannerConfig.isIgnoredDirectoryName(dir.getName())) {
            return;
        }

        // Symlink loop prevention via canonical path tracking
        String canonicalDir;
        try {
            canonicalDir = dir.getCanonicalPath();
        } catch (Throwable t) {
            return;
        }
        if (!visitedCanonicalDirs.add(canonicalDir)) {
            return;
        }

        // Respect .nomedia outside DCIM
        String lowerDir = canonicalDir.replace('\\', '/').toLowerCase(Locale.US);
        boolean inDcim = lowerDir.contains("/dcim");
        if (!inDcim && new File(dir, ".nomedia").exists()) {
            return;
        }

        File[] children;
        try {
            children = dir.listFiles();
        } catch (Throwable t) {
            return;
        }
        if (children == null) {
            return;
        }

        for (File child : children) {
            if (child == null) continue;
            if (outCandidates.size() >= MediaScannerConfig.MAX_FILES_PER_SCAN) break;

            String name = child.getName();
            if (child.isDirectory()) {
                if (!MediaScannerConfig.isIgnoredDirectoryName(name)) {
                    collectFilesystemCandidates(
                            child,
                            depth + 1,
                            visitedCanonicalDirs,
                            seenCanonicalFiles,
                            outCandidates,
                            invalidCounter
                    );
                }
                continue;
            }

            if (!child.isFile() || MediaScannerConfig.isTemporaryOrHiddenFile(name)) {
                continue;
            }

            int mediaType = MediaScannerConfig.resolveMediaType(name, null);
            if (mediaType != MediaScannerConfig.MEDIA_TYPE_IMAGE
                    && mediaType != MediaScannerConfig.MEDIA_TYPE_VIDEO) {
                continue;
            }
            String mimeType = MediaScannerConfig.resolveMimeType(name, null);
            if (mimeType == null) {
                continue;
            }

            if (!child.canRead()) {
                invalidCounter[0]++;
                continue;
            }

            long size = child.length();
            if (!MediaScannerConfig.isWithinBackupSizeLimit(size)) {
                invalidCounter[0]++;
                continue;
            }

            String canonicalFile;
            try {
                canonicalFile = child.getCanonicalPath();
            } catch (Throwable t) {
                canonicalFile = child.getAbsolutePath();
            }
            if (!seenCanonicalFiles.add(canonicalFile)) {
                continue;
            }

            long lastModMs = child.lastModified();
            if (lastModMs <= 0L) {
                lastModMs = System.currentTimeMillis();
            }

            outCandidates.add(new CandidateFile(
                    child,
                    canonicalFile,
                    name,
                    mediaType,
                    mimeType,
                    size,
                    lastModMs
            ));
        }
    }

    private void reconcileNativeMediaStore(ContentResolver rawResolver, Map<String, Long> outPathToId) {
        MediaStoreBridge.enterInternalQuery();
        try {
            Uri filesUri = MediaStore.Files.getContentUri("external");
            String[] proj = new String[]{"_id", "_data", "media_type", "_size", "date_modified"};
            String sel = "media_type = 1 OR media_type = 3";
            try (Cursor c = rawResolver.query(filesUri, proj, sel, null, null)) {
                if (c == null) return;
                int idIdx = c.getColumnIndex("_id");
                int dataIdx = c.getColumnIndex("_data");
                if (idIdx < 0 || dataIdx < 0) return;

                while (c.moveToNext()) {
                    long nativeId = c.getLong(idIdx);
                    String dataPath = c.getString(dataIdx);
                    if (nativeId <= 0L || TextUtils.isEmpty(dataPath)) continue;

                    File f = new File(dataPath);
                    if (!f.exists() || !f.isFile() || f.length() < MediaScannerConfig.MIN_VALID_FILE_SIZE_BYTES) {
                        // Stale MediaStore entry (file no longer exists on disk or is empty):
                        // If it exists in our DB, mark it deleted so Google Photos won't read stale ghosts.
                        MediaScannerDatabase.ScannedMediaRecord rec = db.getRecordByDataPath(dataPath);
                        if (rec != null && rec.isDeleted == 0) {
                            rec.isDeleted = 1;
                            rec.generationModified = db.nextGenerationNumber();
                            db.upsertRecord(rec);
                        }
                        continue;
                    }

                    String canonical;
                    try {
                        canonical = f.getCanonicalPath();
                    } catch (Throwable t) {
                        canonical = f.getAbsolutePath();
                    }
                    outPathToId.put(canonical, nativeId);
                }
            }
        } catch (Throwable t) {
            Log.w(MediaScannerConfig.TAG, "Native MediaStore reconciliation skipped", t);
        } finally {
            MediaStoreBridge.exitInternalQuery();
        }
    }

    private int[] scanSafTrees(
            ContentResolver rawResolver,
            List<Uri> treeUris,
            long scanId,
            boolean forceFullMetadata
    ) {
        int[] counts = new int[]{0, 0, 0, 0}; // added, updated, unchanged, skippedInvalid
        if (treeUris == null || treeUris.isEmpty()) return counts;

        MediaStoreBridge.enterInternalQuery();
        try {
            for (Uri treeUri : treeUris) {
                if (treeUri == null) continue;
                try {
                    String rootDocId = DocumentsContract.getTreeDocumentId(treeUri);
                    String baseRel = deriveRelativeFolderFromSafDocId(rootDocId);
                    Set<String> visitedDocs = new HashSet<>();
                    traverseSafNode(
                            rawResolver,
                            treeUri,
                            rootDocId,
                            baseRel,
                            0,
                            visitedDocs,
                            scanId,
                            forceFullMetadata,
                            counts
                    );
                } catch (Throwable t) {
                    // May be a single document URI rather than a tree URI
                    try {
                        querySingleSafDocument(rawResolver, treeUri, scanId, forceFullMetadata, counts);
                    } catch (Throwable ignored) {
                    }
                }
            }
        } finally {
            MediaStoreBridge.exitInternalQuery();
        }
        return counts;
    }

    private void traverseSafNode(
            ContentResolver rawResolver,
            Uri treeUri,
            String parentDocId,
            String currentRelativePath,
            int depth,
            Set<String> visitedDocIds,
            long scanId,
            boolean forceFullMetadata,
            int[] counts
    ) {
        if (depth > MediaScannerConfig.MAX_SCAN_DEPTH || TextUtils.isEmpty(parentDocId)) {
            return;
        }
        if (!visitedDocIds.add(parentDocId)) {
            return;
        }

        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId);
        String[] proj = new String[]{
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
        };

        try (Cursor c = rawResolver.query(childrenUri, proj, null, null, null)) {
            if (c == null) return;
            while (c.moveToNext()) {
                String docId = c.getString(0);
                String displayName = c.getString(1);
                String mimeType = c.getString(2);
                long size = c.isNull(3) ? -1L : c.getLong(3);
                long lastMod = c.isNull(4) ? System.currentTimeMillis() : c.getLong(4);

                if (TextUtils.isEmpty(docId) || TextUtils.isEmpty(displayName)) {
                    continue;
                }
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mimeType)) {
                    if (!MediaScannerConfig.isIgnoredDirectoryName(displayName)) {
                        String childRel = currentRelativePath.endsWith("/")
                                ? (currentRelativePath + displayName + "/")
                                : (currentRelativePath + "/" + displayName + "/");
                        traverseSafNode(
                                rawResolver,
                                treeUri,
                                docId,
                                childRel,
                                depth + 1,
                                visitedDocIds,
                                scanId,
                                forceFullMetadata,
                                counts
                        );
                    }
                } else {
                    Uri docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId);
                    ingestSafDocument(
                            rawResolver,
                            docUri,
                            displayName,
                            mimeType,
                            currentRelativePath,
                            size,
                            lastMod,
                            scanId,
                            forceFullMetadata,
                            counts
                    );
                }
            }
        } catch (Throwable t) {
            Log.w(MediaScannerConfig.TAG, "Failed traversing SAF tree node " + parentDocId, t);
        }
    }

    private void querySingleSafDocument(
            ContentResolver rawResolver,
            Uri docUri,
            long scanId,
            boolean forceFullMetadata,
            int[] counts
    ) {
        String[] proj = new String[]{
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
        };
        try (Cursor c = rawResolver.query(docUri, proj, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String name = c.getString(0);
                String mime = c.getString(1);
                long size = c.isNull(2) ? -1L : c.getLong(2);
                long lastMod = c.isNull(3) ? System.currentTimeMillis() : c.getLong(3);
                ingestSafDocument(
                        rawResolver,
                        docUri,
                        name,
                        mime,
                        "DCIM/SAF/",
                        size,
                        lastMod,
                        scanId,
                        forceFullMetadata,
                        counts
                );
            }
        }
    }

    private static String deriveRelativeFolderFromSafDocId(String docId) {
        if (TextUtils.isEmpty(docId)) return "DCIM/SAF/";
        int colon = docId.indexOf(':');
        String rel = (colon >= 0 && colon < docId.length() - 1)
                ? docId.substring(colon + 1)
                : docId;
        rel = rel.replace('\\', '/');
        if (rel.startsWith("/")) rel = rel.substring(1);
        if (rel.isEmpty()) return "DCIM/SAF/";
        return rel.endsWith("/") ? rel : (rel + "/");
    }

    private static void notifyMediaStoreObservers(ContentResolver resolver) {
        long now = System.currentTimeMillis();
        long prev = LAST_NOTIFY_MS.get();
        if (now - prev < MIN_NOTIFY_INTERVAL_MS || !LAST_NOTIFY_MS.compareAndSet(prev, now)) {
            return;
        }
        notifyMediaStoreObserversNow(resolver);
    }

    private static void notifyMediaStoreObserversNow(ContentResolver resolver) {
        try {
            resolver.notifyChange(MediaStore.Files.getContentUri("external"), null);
            resolver.notifyChange(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null);
            resolver.notifyChange(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null);
        } catch (Throwable ignored) {
        }
    }
}

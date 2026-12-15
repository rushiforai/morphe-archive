package app.morphe.extension.shared.patches.library;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;

/**
 * Runtime manager for Library Power v1:
 * <ul>
 *   <li>Stock-first toggle ({@link #PREF_KEY_ENABLED}, default {@code false})</li>
 *   <li>Strictly read-only scan of {@link MediaStore.Files} + read-only {@code gphotos*.db}
 *       {@code remote_media} cross-reference + readable adjacent Takeout {@code .json} sidecars</li>
 *   <li>Atomic, bounded v1 JSON manifest export into app-private {@code files/morphe_exports/}</li>
 * </ul>
 *
 * <p>Zero destructive mutations and zero Locked Folder reads.
 */
public final class LibraryPowerManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_ENABLED = "morphe_library_power_enabled";

    private static final String EXPORTS_DIR = "morphe_exports";
    private static final String MANIFEST_PREFIX = "library_manifest_";
    private static final String MANIFEST_SUFFIX = ".json";

    public static final int MAX_SCAN_ITEMS = 10_000;
    private static final int MAX_CLOUD_INDEX_ROWS = 150_000;
    private static final int MAX_EXPORT_FILES = 10;
    private static final long MAX_SIDECAR_BYTES = 64L * 1024L;
    private static final long SECONDS_TIMESTAMP_THRESHOLD = 10_000_000_000L;
    private static final long TEMP_PRUNE_AGE_MS = 60_000L;

    private LibraryPowerManager() {
    }

    public static final class ScanResult {
        public final List<LibraryDateParser.MediaRecord> records;
        public final LibraryDateParser.LibrarySummary summary;
        public final long scannedAtMs;
        public final String cloudLedgerDb;
        public final boolean truncated;
        public final String warning;

        public ScanResult(List<LibraryDateParser.MediaRecord> records,
                          LibraryDateParser.LibrarySummary summary,
                          long scannedAtMs,
                          String cloudLedgerDb,
                          boolean truncated,
                          String warning) {
            this.records = records != null
                    ? Collections.unmodifiableList(new ArrayList<>(records))
                    : Collections.emptyList();
            this.summary = summary != null ? summary : LibraryDateParser.summarize(this.records);
            this.scannedAtMs = scannedAtMs;
            this.cloudLedgerDb = cloudLedgerDb != null ? cloudLedgerDb : "Unavailable";
            this.truncated = truncated;
            this.warning = warning;
        }
    }

    private static final class RawLocalItem {
        final long mediaId;
        final String filename;
        final String lowerFilename;
        final String bucket;
        final String mime;
        final long sizeBytes;
        final long dateTakenMs;
        final String dataPath;
        final String normalizedPath;
        final String nameSizeKey;

        RawLocalItem(long mediaId, String filename, String bucket, String mime,
                     long sizeBytes, long dateTakenMs, String dataPath) {
            this.mediaId = mediaId;
            this.filename = filename != null ? filename : "";
            this.lowerFilename = this.filename.trim().toLowerCase(Locale.US);
            this.bucket = bucket != null ? bucket : "";
            this.mime = mime != null ? mime : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.dateTakenMs = Math.max(0L, dateTakenMs);
            this.dataPath = dataPath != null ? dataPath : "";
            this.normalizedPath = normalizePath(this.dataPath);
            this.nameSizeKey = (!this.lowerFilename.isEmpty() && this.sizeBytes > 0L)
                    ? (this.lowerFilename + "|" + this.sizeBytes)
                    : "";
        }
    }

    private static final class CloudBackupIndex {
        final Set<Long> backedUpMediaIds = new HashSet<>();
        final Set<String> backedUpPaths = new HashSet<>();
        final Set<String> backedUpNameSizes = new HashSet<>();
        final Set<String> backedUpNamesFallback = new HashSet<>();
        String primaryDb = "Unavailable";
        int primaryDbRows = -1;

        boolean isBackedUp(RawLocalItem item) {
            if (item.mediaId > 0L && backedUpMediaIds.contains(item.mediaId)) {
                return true;
            }
            if (!item.normalizedPath.isEmpty() && backedUpPaths.contains(item.normalizedPath)) {
                return true;
            }
            if (!item.nameSizeKey.isEmpty() && backedUpNameSizes.contains(item.nameSizeKey)) {
                return true;
            }
            return !item.lowerFilename.isEmpty() && backedUpNamesFallback.contains(item.lowerFilename);
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        return prefs(context).getBoolean(PREF_KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(PREF_KEY_ENABLED, enabled).apply();
    }

    public static String getSummary(Context context) {
        return isEnabled(context)
                ? "Smart filters, date-drift audit & v1 manifest export active"
                : "Off — stock Google Photos library";
    }

    /**
     * Performs a read-only local audit of up to {@value #MAX_SCAN_ITEMS} newest images and videos
     * from {@link MediaStore.Files}, cross-referencing read-only {@code gphotos*.db}
     * {@code remote_media} rows and adjacent readable Takeout {@code .json} sidecars.
     */
    public static ScanResult scanLocalLibrary(Context context) {
        long now = System.currentTimeMillis();
        if (context == null) {
            return new ScanResult(Collections.emptyList(), LibraryDateParser.summarize(null),
                    now, "Unavailable", false, "Context unavailable");
        }

        Context appContext = context.getApplicationContext();
        List<RawLocalItem> scanned = new ArrayList<>();
        boolean truncated = false;
        String warning = null;

        try {
            ContentResolver resolver = appContext.getContentResolver();
            Uri uri = MediaStore.Files.getContentUri("external");
            // Use API-1/API-11 column constants with fallback projection if a vendor ROM rejects DATE_TAKEN.
            String[] fullProjection = new String[]{
                    MediaStore.Files.FileColumns._ID,
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Files.FileColumns.MIME_TYPE,
                    MediaStore.Files.FileColumns.SIZE,
                    MediaStore.Images.Media.DATE_TAKEN,
                    MediaStore.Files.FileColumns.DATA
            };
            String[] fallbackProjection = new String[]{
                    MediaStore.Files.FileColumns._ID,
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Files.FileColumns.MIME_TYPE,
                    MediaStore.Files.FileColumns.SIZE,
                    MediaStore.Files.FileColumns.DATA
            };
            String selection = "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                    + " OR " + MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO + ")";
            String sortOrder = MediaStore.Files.FileColumns.DATE_ADDED + " DESC";

            Cursor cursor = null;
            try {
                try {
                    cursor = resolver.query(uri, fullProjection, selection, null, sortOrder);
                } catch (IllegalArgumentException e) {
                    cursor = resolver.query(uri, fallbackProjection, selection, null, sortOrder);
                }
                if (cursor == null) {
                    warning = "MediaStore query returned no cursor (storage permission may be restricted)";
                } else {
                    int idCol = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID);
                    int nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
                    int bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                    int mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE);
                    int sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE);
                    int takenCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
                    int dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA);

                    while (cursor.moveToNext()) {
                        if (Thread.currentThread().isInterrupted()) {
                            break;
                        }
                        if (scanned.size() >= MAX_SCAN_ITEMS) {
                            truncated = true;
                            break;
                        }

                        long mediaId = (idCol >= 0 && !cursor.isNull(idCol)) ? cursor.getLong(idCol) : -1L;
                        String dataPath = (dataCol >= 0 && !cursor.isNull(dataCol)) ? cursor.getString(dataCol) : null;
                        String filename = (nameCol >= 0 && !cursor.isNull(nameCol)) ? cursor.getString(nameCol) : null;
                        if ((filename == null || filename.isEmpty()) && dataPath != null && !dataPath.isEmpty()) {
                            filename = new File(dataPath).getName();
                        }
                        if (filename == null) {
                            filename = "";
                        }
                        if (filename.startsWith(".trashed-") || filename.startsWith(".pending-")) {
                            continue;
                        }

                        String bucket = (bucketCol >= 0 && !cursor.isNull(bucketCol)) ? cursor.getString(bucketCol) : "";
                        if ((bucket == null || bucket.isEmpty()) && dataPath != null && !dataPath.isEmpty()) {
                            File parent = new File(dataPath).getParentFile();
                            bucket = parent != null ? parent.getName() : "";
                        }
                        String mime = (mimeCol >= 0 && !cursor.isNull(mimeCol)) ? cursor.getString(mimeCol) : "";
                        long sizeBytes = (sizeCol >= 0 && !cursor.isNull(sizeCol)) ? Math.max(0L, cursor.getLong(sizeCol)) : 0L;
                        long rawTaken = (takenCol >= 0 && !cursor.isNull(takenCol)) ? Math.max(0L, cursor.getLong(takenCol)) : 0L;
                        long dateTakenMs = (rawTaken > 0L && rawTaken < SECONDS_TIMESTAMP_THRESHOLD)
                                ? rawTaken * 1000L
                                : rawTaken;

                        scanned.add(new RawLocalItem(mediaId, filename, bucket, mime, sizeBytes, dateTakenMs, dataPath));
                    }
                }
            } finally {
                if (cursor != null) {
                    try {
                        cursor.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (SecurityException se) {
            warning = "Media read permission not granted (" + se.getClass().getSimpleName() + ")";
            Logger.printDebug(() -> "LibraryPowerManager.scanLocalLibrary permission denied: " + se.getMessage());
        } catch (Throwable t) {
            warning = "MediaStore scan error: " + t.getMessage();
            Logger.printException(() -> "LibraryPowerManager.scanLocalLibrary failed", t);
        }

        // Cross-reference only local items against read-only gphotos*.db so heap remains O(scanned).
        CloudBackupIndex cloudIndex = buildReadOnlyCloudIndex(appContext, scanned);

        // Per-directory .json filename cache avoids up to 30k FUSE stat() calls on Android 11-16.
        Map<String, Set<String>> sidecarDirCache = new HashMap<>();
        List<LibraryDateParser.MediaRecord> records = new ArrayList<>(scanned.size());
        for (int i = 0; i < scanned.size(); i++) {
            if (Thread.currentThread().isInterrupted()) {
                break;
            }
            RawLocalItem raw = scanned.get(i);
            boolean cloudBackedUp = cloudIndex.isBackedUp(raw);
            LibraryDateParser.ParsedDate parsedDate = tryParseAdjacentTakeoutSidecar(raw.dataPath, sidecarDirCache);
            if (parsedDate == null) {
                parsedDate = LibraryDateParser.parseFromFilename(raw.filename);
            }
            boolean hasDrift = parsedDate != null
                    && LibraryDateParser.hasDateDrift(raw.dateTakenMs, parsedDate.epochMs);

            records.add(new LibraryDateParser.MediaRecord(
                    raw.filename,
                    raw.bucket,
                    raw.mime,
                    raw.sizeBytes,
                    raw.dateTakenMs,
                    cloudBackedUp,
                    parsedDate,
                    hasDrift));
        }

        LibraryDateParser.LibrarySummary summary = LibraryDateParser.summarize(records);
        return new ScanResult(records, summary, now, cloudIndex.primaryDb, truncated, warning);
    }

    /**
     * Atomically writes a versioned v1 JSON manifest to
     * {@code files/morphe_exports/library_manifest_<ts>.json} and prunes older manifests beyond
     * {@value #MAX_EXPORT_FILES}.
     */
    public static File saveManifestToPrivateDir(Context context, List<LibraryDateParser.MediaRecord> records) {
        if (context == null) {
            return null;
        }
        File tmp = null;
        try {
            File dir = new File(context.getApplicationContext().getFilesDir(), EXPORTS_DIR);
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }

            long now = System.currentTimeMillis();
            String json = LibraryDateParser.exportManifestJson(records, now);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

            tmp = new File(dir, "." + MANIFEST_PREFIX + now + ".tmp");
            File target = new File(dir, MANIFEST_PREFIX + now + MANIFEST_SUFFIX);

            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(bytes);
                fos.flush();
                try {
                    fos.getFD().sync();
                } catch (Throwable ignored) {
                }
            }

            if (!tmp.renameTo(target)) {
                tmp.delete();
                return null;
            }
            tmp = null;
            pruneOldExports(dir);
            return target;
        } catch (Throwable t) {
            if (tmp != null && tmp.exists()) {
                tmp.delete();
            }
            Logger.printException(() -> "LibraryPowerManager.saveManifestToPrivateDir failed", t);
            return null;
        }
    }

    private static CloudBackupIndex buildReadOnlyCloudIndex(Context context, List<RawLocalItem> scanned) {
        CloudBackupIndex index = new CloudBackupIndex();
        Set<Long> targetMediaIds = new HashSet<>(scanned.size());
        Set<String> targetPaths = new HashSet<>(scanned.size());
        Set<String> targetNameSizes = new HashSet<>(scanned.size());
        Set<String> targetNames = new HashSet<>(scanned.size());
        for (int i = 0; i < scanned.size(); i++) {
            RawLocalItem item = scanned.get(i);
            if (item.mediaId > 0L) targetMediaIds.add(item.mediaId);
            if (!item.normalizedPath.isEmpty()) targetPaths.add(item.normalizedPath);
            if (!item.nameSizeKey.isEmpty()) targetNameSizes.add(item.nameSizeKey);
            if (!item.lowerFilename.isEmpty()) targetNames.add(item.lowerFilename);
        }

        try {
            String[] dbs = context.databaseList();
            if (dbs == null) return index;

            for (String dbName : dbs) {
                if (Thread.currentThread().isInterrupted()) {
                    break;
                }
                if (dbName == null || !dbName.startsWith("gphotos") || !dbName.endsWith(".db")) {
                    continue;
                }
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.exists() || !dbFile.canRead()) {
                    continue;
                }

                SQLiteDatabase db = null;
                try {
                    db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY);
                    Set<String> remoteCols = getTableColumns(db, "remote_media");
                    if (remoteCols.isEmpty()) {
                        continue;
                    }
                    int dbRows = 0;
                    StringBuilder rmWhere = new StringBuilder(remoteCols.contains("state") ? "rm.state = 0" : "1=1");
                    if (remoteCols.contains("trash_timestamp")) {
                        rmWhere.append(" AND (rm.trash_timestamp IS NULL OR rm.trash_timestamp = 0)");
                    }

                    if (!scanned.isEmpty()) {
                        // 1. Exact join from local_media -> remote_media via dedup_key (highest precision).
                        Set<String> localCols = getTableColumns(db, "local_media");
                        if (localCols.contains("dedup_key") && remoteCols.contains("dedup_key")) {
                            boolean hasContentUri = localCols.contains("content_uri");
                            String pathCol = firstExistingColumn(localCols, "filepath", "_data", "file_path");
                            String idCol = firstExistingColumn(localCols, "media_store_id", "local_media_store_id");

                            StringBuilder cols = new StringBuilder();
                            cols.append(hasContentUri ? "lm.content_uri" : "NULL").append(", ");
                            cols.append(pathCol != null ? "lm." + pathCol : "NULL").append(", ");
                            cols.append(idCol != null ? "lm." + idCol : "NULL");

                            StringBuilder sql = new StringBuilder();
                            sql.append("SELECT ").append(cols)
                                    .append(" FROM local_media lm INNER JOIN remote_media rm ON lm.dedup_key = rm.dedup_key WHERE ")
                                    .append(rmWhere);
                            if (localCols.contains("state")) {
                                sql.append(" AND (lm.state = 0 OR lm.state IS NULL)");
                            }
                            if (localCols.contains("trash_timestamp")) {
                                sql.append(" AND (lm.trash_timestamp IS NULL OR lm.trash_timestamp = 0)");
                            }
                            sql.append(" LIMIT ").append(MAX_CLOUD_INDEX_ROWS);

                            try (Cursor c = db.rawQuery(sql.toString(), null)) {
                                if (c != null) {
                                    while (c.moveToNext()) {
                                        if (Thread.currentThread().isInterrupted()) break;
                                        dbRows++;
                                        String contentUri = !c.isNull(0) ? c.getString(0) : null;
                                        String path = !c.isNull(1) ? c.getString(1) : null;
                                        long storeId = !c.isNull(2) ? c.getLong(2) : -1L;
                                        if (storeId > 0L && targetMediaIds.contains(storeId)) {
                                            index.backedUpMediaIds.add(storeId);
                                        }
                                        long uriId = extractTrailingLongId(contentUri);
                                        if (uriId > 0L && targetMediaIds.contains(uriId)) {
                                            index.backedUpMediaIds.add(uriId);
                                        }
                                        String normPath = normalizePath(path);
                                        if (!normPath.isEmpty() && targetPaths.contains(normPath)) {
                                            index.backedUpPaths.add(normPath);
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        }

                        // 2. Fallback remote_media filename + size_bytes index filtered against local items.
                        if (remoteCols.contains("filename")) {
                            boolean hasSize = remoteCols.contains("size_bytes");
                            String sql = "SELECT rm.filename" + (hasSize ? ", rm.size_bytes" : ", 0")
                                    + " FROM remote_media rm WHERE " + rmWhere
                                    + " AND rm.filename IS NOT NULL AND rm.filename != ''"
                                    + " LIMIT " + MAX_CLOUD_INDEX_ROWS;
                            try (Cursor c = db.rawQuery(sql, null)) {
                                if (c != null) {
                                    while (c.moveToNext()) {
                                        if (Thread.currentThread().isInterrupted()) break;
                                        dbRows++;
                                        String fn = c.getString(0);
                                        long sz = !c.isNull(1) ? c.getLong(1) : 0L;
                                        if (fn == null || fn.isEmpty()) continue;
                                        String lower = fn.trim().toLowerCase(Locale.US);
                                        if (hasSize && sz > 0L) {
                                            String key = lower + "|" + sz;
                                            if (targetNameSizes.contains(key)) {
                                                index.backedUpNameSizes.add(key);
                                            }
                                        } else if (!hasSize && targetNames.contains(lower)) {
                                            index.backedUpNamesFallback.add(lower);
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }

                    if (dbRows > index.primaryDbRows || "Unavailable".equals(index.primaryDb)) {
                        index.primaryDbRows = dbRows;
                        index.primaryDb = dbName;
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (db != null) {
                        try {
                            db.close();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return index;
    }

    private static LibraryDateParser.ParsedDate tryParseAdjacentTakeoutSidecar(
            String mediaPath, Map<String, Set<String>> sidecarDirCache) {
        if (mediaPath == null || mediaPath.isEmpty()) {
            return null;
        }
        File mediaFile = new File(mediaPath);
        File parentDir = mediaFile.getParentFile();
        if (parentDir == null) {
            return null;
        }
        String parentPath = parentDir.getPath();
        Set<String> jsonNames = sidecarDirCache.get(parentPath);
        if (jsonNames == null) {
            jsonNames = listJsonFilenames(parentDir);
            sidecarDirCache.put(parentPath, jsonNames);
        }
        if (jsonNames.isEmpty()) {
            return null;
        }

        String[] candidates = buildSidecarCandidateNames(mediaFile.getName());
        for (String candidateName : candidates) {
            if (candidateName == null || !jsonNames.contains(candidateName)) continue;
            try {
                File f = new File(parentDir, candidateName);
                if (!f.isFile() || !f.canRead()) continue;
                long len = f.length();
                if (len <= 0L || len > MAX_SIDECAR_BYTES) continue;
                String json = readSmallUtf8File(f, (int) len);
                LibraryDateParser.ParsedDate parsed = LibraryDateParser.parseFromTakeoutSidecarJson(json);
                if (parsed != null) {
                    return parsed;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Set<String> listJsonFilenames(File dir) {
        try {
            String[] names = dir.list((d, name) -> name != null && name.toLowerCase(Locale.US).endsWith(".json"));
            if (names == null || names.length == 0) {
                return Collections.emptySet();
            }
            Set<String> set = new HashSet<>(names.length);
            Collections.addAll(set, names);
            return set;
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    private static String[] buildSidecarCandidateNames(String baseName) {
        if (baseName == null || baseName.isEmpty()) {
            return new String[0];
        }
        String withoutExt = null;
        int dot = baseName.lastIndexOf('.');
        if (dot > 0) {
            withoutExt = baseName.substring(0, dot) + ".json";
        }
        return new String[]{
                baseName + ".json",
                baseName + ".supplemental-metadata.json",
                withoutExt
        };
    }

    private static String readSmallUtf8File(File file, int size) throws Exception {
        byte[] buf = new byte[size];
        try (FileInputStream fis = new FileInputStream(file)) {
            int offset = 0;
            while (offset < buf.length) {
                int read = fis.read(buf, offset, buf.length - offset);
                if (read < 0) break;
                offset += read;
            }
            return new String(buf, 0, offset, StandardCharsets.UTF_8);
        }
    }

    private static void pruneOldExports(File dir) {
        File[] files = dir.listFiles((d, name) -> name.startsWith(MANIFEST_PREFIX) && name.endsWith(MANIFEST_SUFFIX));
        if (files != null && files.length > MAX_EXPORT_FILES) {
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (int i = MAX_EXPORT_FILES; i < files.length; i++) {
                files[i].delete();
            }
        }
        long now = System.currentTimeMillis();
        File[] temps = dir.listFiles((d, name) -> name.startsWith("." + MANIFEST_PREFIX) && name.endsWith(".tmp"));
        if (temps != null) {
            for (File t : temps) {
                if (now - t.lastModified() > TEMP_PRUNE_AGE_MS) {
                    t.delete();
                }
            }
        }
    }

    private static Set<String> getTableColumns(SQLiteDatabase db, String tableName) {
        Set<String> cols = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + tableName + ")", null)) {
            if (c != null) {
                int nameIdx = c.getColumnIndex("name");
                while (c.moveToNext()) {
                    String col = nameIdx >= 0 ? c.getString(nameIdx) : c.getString(1);
                    if (col != null) {
                        cols.add(col.toLowerCase(Locale.US));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return cols;
    }

    private static String firstExistingColumn(Set<String> cols, String... candidates) {
        for (String col : candidates) {
            if (cols.contains(col.toLowerCase(Locale.US))) {
                return col;
            }
        }
        return null;
    }

    private static String normalizePath(String path) {
        if (path == null) return "";
        String trimmed = path.trim();
        if (trimmed.isEmpty()) return "";
        if (trimmed.startsWith("/sdcard/")) {
            trimmed = "/storage/emulated/0/" + trimmed.substring("/sdcard/".length());
        }
        return trimmed.toLowerCase(Locale.US);
    }

    private static long extractTrailingLongId(String uri) {
        if (uri == null || uri.isEmpty()) return -1L;
        int slash = uri.lastIndexOf('/');
        if (slash < 0 || slash + 1 >= uri.length()) return -1L;
        String tail = uri.substring(slash + 1);
        int q = tail.indexOf('?');
        if (q >= 0) {
            tail = tail.substring(0, q);
        }
        if (tail.isEmpty()) return -1L;
        for (int i = 0; i < tail.length(); i++) {
            char c = tail.charAt(i);
            if (c < '0' || c > '9') return -1L;
        }
        try {
            return Long.parseLong(tail);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}

package app.morphe.extension.shared.patches.storage;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Android runtime preferences and read-only media/SQLite analyzer for Storage Rescue v1.
 *
 * <p>Stock-first contract: disabled by default ({@code false}). All inspection paths are strictly
 * read-only: MediaStore is queried without mutations and Google Photos {@code gphotos*.db}
 * databases are opened with {@link SQLiteDatabase#OPEN_READONLY}. Zero files are modified or
 * deleted.
 */
public final class StorageRescueManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_ENABLED = "morphe_storage_rescue_enabled";
    public static final String PREF_KEY_KEEP_RECENT_DAYS = "morphe_storage_rescue_keep_days";
    public static final String PREF_KEY_SKIP_RAW_HEIC = "morphe_storage_rescue_skip_raw_heic";
    public static final String PREF_KEY_SKIP_VIDEOS = "morphe_storage_rescue_skip_videos";

    /** Hard cap on scanned MediaStore items to keep scan latency and heap usage bounded. */
    public static final int MAX_SCAN_ITEMS = 10_000;

    private static final long SECONDS_TIMESTAMP_THRESHOLD = 10_000_000_000L;
    private static volatile String sLastScannedDbName = "None detected";

    public static final class DeviceScanResult {
        public final StorageRescuePlanner.Plan plan;
        public final String dbSource;

        public DeviceScanResult(StorageRescuePlanner.Plan plan, String dbSource) {
            this.plan = plan;
            this.dbSource = dbSource != null ? dbSource : "None detected";
        }
    }

    private StorageRescueManager() {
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

    public static int getKeepRecentDays(Context context) {
        if (context == null) return StorageRescuePlanner.DEFAULT_KEEP_RECENT_DAYS;
        return prefs(context).getInt(PREF_KEY_KEEP_RECENT_DAYS, StorageRescuePlanner.DEFAULT_KEEP_RECENT_DAYS);
    }

    public static void setKeepRecentDays(Context context, int keepRecentDays) {
        if (context == null) return;
        prefs(context).edit().putInt(PREF_KEY_KEEP_RECENT_DAYS, keepRecentDays).apply();
    }

    public static boolean isSkipRawHeicMotion(Context context) {
        if (context == null) return true;
        return prefs(context).getBoolean(PREF_KEY_SKIP_RAW_HEIC, true);
    }

    public static void setSkipRawHeicMotion(Context context, boolean skip) {
        if (context == null) return;
        prefs(context).edit().putBoolean(PREF_KEY_SKIP_RAW_HEIC, skip).apply();
    }

    public static boolean isSkipVideos(Context context) {
        if (context == null) return false;
        return prefs(context).getBoolean(PREF_KEY_SKIP_VIDEOS, false);
    }

    public static void setSkipVideos(Context context, boolean skip) {
        if (context == null) return;
        prefs(context).edit().putBoolean(PREF_KEY_SKIP_VIDEOS, skip).apply();
    }

    public static StorageRescuePlanner.Policy getPolicy(Context context) {
        return new StorageRescuePlanner.Policy(
                getKeepRecentDays(context),
                isSkipRawHeicMotion(context),
                isSkipVideos(context),
                StorageRescuePlanner.DEFAULT_MIN_SIZE_BYTES
        );
    }

    public static void applyPolicy(Context context,
                                   int keepRecentDays,
                                   boolean skipRawHeicMotion,
                                   boolean skipVideos) {
        if (context == null) return;
        prefs(context).edit()
                .putInt(PREF_KEY_KEEP_RECENT_DAYS, keepRecentDays)
                .putBoolean(PREF_KEY_SKIP_RAW_HEIC, skipRawHeicMotion)
                .putBoolean(PREF_KEY_SKIP_VIDEOS, skipVideos)
                .apply();
    }

    public static void applyConfig(Context context,
                                   boolean enabled,
                                   int keepRecentDays,
                                   boolean skipRawHeicMotion,
                                   boolean skipVideos) {
        if (context == null) return;
        prefs(context).edit()
                .putBoolean(PREF_KEY_ENABLED, enabled)
                .putInt(PREF_KEY_KEEP_RECENT_DAYS, keepRecentDays)
                .putBoolean(PREF_KEY_SKIP_RAW_HEIC, skipRawHeicMotion)
                .putBoolean(PREF_KEY_SKIP_VIDEOS, skipVideos)
                .apply();
    }

    public static String formatKeepDays(int keepRecentDays) {
        return StorageRescuePlanner.formatKeepDays(keepRecentDays);
    }

    public static String getSummary(Context context) {
        if (!isEnabled(context)) {
            return "Off — stock Google Photos storage";
        }
        return "Dry-run ready • Keep " + formatKeepDays(getKeepRecentDays(context));
    }

    public static String getLastScannedDbName() {
        return sLastScannedDbName;
    }

    /**
     * Scans up to {@link #MAX_SCAN_ITEMS} real local images and videos from {@link MediaStore.Files}
     * (ordered largest first), cross-references read-only {@code gphotos*.db} tables
     * ({@code local_media} joined with {@code remote_media} where {@code rm.state = 0}) to verify
     * cloud backup status truthfully, and returns a dry-run {@link StorageRescuePlanner.Plan}.
     */
    public static StorageRescuePlanner.Plan analyzeDeviceDryRun(Context context) {
        return analyzeDeviceDryRunDetailed(context, getPolicy(context)).plan;
    }

    public static StorageRescuePlanner.Plan analyzeDeviceDryRun(
            Context context,
            StorageRescuePlanner.Policy policy
    ) {
        return analyzeDeviceDryRunDetailed(context, policy).plan;
    }

    public static DeviceScanResult analyzeDeviceDryRunDetailed(
            Context context,
            StorageRescuePlanner.Policy policy
    ) {
        StorageRescuePlanner.Policy activePolicy = policy != null ? policy : StorageRescuePlanner.Policy.defaults();
        long nowMs = System.currentTimeMillis();
        if (context == null) {
            sLastScannedDbName = "None detected";
            return new DeviceScanResult(StorageRescuePlanner.buildDryRunPlan(null, activePolicy, nowMs), "None detected");
        }

        List<ScannedLocalItem> scanned = scanMediaStore(context);
        if (scanned.isEmpty()) {
            String dbName = detectPhotosDbName(context);
            sLastScannedDbName = dbName;
            return new DeviceScanResult(StorageRescuePlanner.buildDryRunPlan(null, activePolicy, nowMs), dbName);
        }

        VerifiedCloudIndex cloudIndex = loadReadOnlyCloudIndex(context, scanned);
        sLastScannedDbName = cloudIndex.primaryDb;
        List<StorageRescuePlanner.MediaItem> items = new ArrayList<>(scanned.size());
        for (int i = 0; i < scanned.size(); i++) {
            ScannedLocalItem raw = scanned.get(i);
            boolean cloudVerified = cloudIndex.isVerified(raw);
            items.add(new StorageRescuePlanner.MediaItem(
                    raw.filename,
                    raw.mimeType,
                    raw.sizeBytes,
                    raw.captureTimeMs,
                    cloudVerified,
                    raw.bucketName
            ));
        }

        return new DeviceScanResult(StorageRescuePlanner.buildDryRunPlan(items, activePolicy, nowMs), cloudIndex.primaryDb);
    }

    private static final class ScannedLocalItem {
        final long id;
        final int mediaType;
        final String filename;
        final String lowerFilename;
        final String mimeType;
        final long sizeBytes;
        final long captureTimeMs;
        final String bucketName;
        final String dataPath;
        final String normalizedPath;
        final String primaryUriKey;
        final String fileUriKey;
        final String nameSizeKey;

        ScannedLocalItem(
                long id,
                int mediaType,
                String filename,
                String mimeType,
                long sizeBytes,
                long captureTimeMs,
                String bucketName,
                String dataPath
        ) {
            this.id = id;
            this.mediaType = mediaType;
            this.filename = filename != null ? filename : "";
            this.lowerFilename = this.filename.trim().toLowerCase(Locale.US);
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = sizeBytes < 0L ? 0L : sizeBytes;
            this.captureTimeMs = captureTimeMs;
            this.bucketName = bucketName != null ? bucketName : "";
            this.dataPath = dataPath != null ? dataPath : "";
            this.normalizedPath = normalizePath(this.dataPath);
            if (id > 0L) {
                String typeBucket = mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO ? "video" : "images";
                this.primaryUriKey = typeBucket + "/" + id;
                this.fileUriKey = "file/" + id;
            } else {
                this.primaryUriKey = "";
                this.fileUriKey = "";
            }
            this.nameSizeKey = (!this.lowerFilename.isEmpty() && this.sizeBytes > 0L)
                    ? (this.lowerFilename + "|" + this.sizeBytes)
                    : "";
        }
    }

    private static final class VerifiedCloudIndex {
        final Set<String> verifiedUriKeys = new HashSet<>();
        final Set<String> verifiedPaths = new HashSet<>();
        final Set<String> verifiedNameSizes = new HashSet<>();
        final Set<String> verifiedNamesFallback = new HashSet<>();
        String primaryDb = "None detected";
        int primaryDbRows = -1;

        boolean isVerified(ScannedLocalItem item) {
            if (!item.primaryUriKey.isEmpty() && verifiedUriKeys.contains(item.primaryUriKey)) {
                return true;
            }
            if (!item.fileUriKey.isEmpty() && verifiedUriKeys.contains(item.fileUriKey)) {
                return true;
            }
            if (!item.normalizedPath.isEmpty() && verifiedPaths.contains(item.normalizedPath)) {
                return true;
            }
            if (!item.nameSizeKey.isEmpty() && verifiedNameSizes.contains(item.nameSizeKey)) {
                return true;
            }
            return !item.lowerFilename.isEmpty() && verifiedNamesFallback.contains(item.lowerFilename);
        }
    }

    @SuppressWarnings("deprecation")
    private static List<ScannedLocalItem> scanMediaStore(Context context) {
        List<ScannedLocalItem> results = new ArrayList<>();
        ContentResolver resolver = context.getContentResolver();
        if (resolver == null) {
            return results;
        }

        Uri uri = MediaStore.Files.getContentUri("external");
        String[] fullProjection = new String[]{
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.MEDIA_TYPE,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.MIME_TYPE,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Files.FileColumns.DATE_ADDED,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Files.FileColumns.DATA
        };
        String[] fallbackProjection = new String[]{
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.MEDIA_TYPE,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.MIME_TYPE,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.DATE_ADDED,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Files.FileColumns.DATA
        };

        String selection = "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + " = "
                + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                + " OR " + MediaStore.Files.FileColumns.MEDIA_TYPE + " = "
                + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO + ")"
                + " AND " + MediaStore.Files.FileColumns.SIZE + " > 0";
        String sortOrder = MediaStore.Files.FileColumns.SIZE + " DESC";

        Cursor cursor = null;
        try {
            try {
                cursor = resolver.query(uri, fullProjection, selection, null, sortOrder);
            } catch (IllegalArgumentException e) {
                cursor = resolver.query(uri, fallbackProjection, selection, null, sortOrder);
            }
            if (cursor == null) {
                return results;
            }

            int idCol = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID);
            int typeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MEDIA_TYPE);
            int nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
            int mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE);
            int sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE);
            int dateTakenCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
            int dateAddedCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_ADDED);
            int bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
            int dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA);

            while (cursor.moveToNext() && results.size() < MAX_SCAN_ITEMS) {
                if (Thread.currentThread().isInterrupted()) {
                    break;
                }
                long id = idCol >= 0 ? cursor.getLong(idCol) : -1L;
                int mediaType = typeCol >= 0 ? cursor.getInt(typeCol) : MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE;
                String dataPath = dataCol >= 0 ? cursor.getString(dataCol) : null;
                String displayName = nameCol >= 0 ? cursor.getString(nameCol) : null;
                if ((displayName == null || displayName.trim().isEmpty()) && dataPath != null && !dataPath.isEmpty()) {
                    displayName = new File(dataPath).getName();
                }
                if (displayName != null && (displayName.startsWith(".trashed-") || displayName.startsWith(".pending-"))) {
                    continue;
                }
                String mimeType = mimeCol >= 0 ? cursor.getString(mimeCol) : null;
                long sizeBytes = sizeCol >= 0 ? cursor.getLong(sizeCol) : 0L;
                long dateTaken = dateTakenCol >= 0 ? cursor.getLong(dateTakenCol) : 0L;
                long dateAdded = dateAddedCol >= 0 ? cursor.getLong(dateAddedCol) : 0L;
                long captureTimeMs = resolveCaptureTimeMs(dateTaken, dateAdded);
                String bucket = bucketCol >= 0 ? cursor.getString(bucketCol) : null;

                results.add(new ScannedLocalItem(
                        id,
                        mediaType,
                        displayName,
                        mimeType,
                        sizeBytes,
                        captureTimeMs,
                        bucket,
                        dataPath
                ));
            }
        } catch (Throwable ignored) {
            // Permission missing or scoped-storage restriction: return whatever was honestly read.
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return results;
    }

    private static long resolveCaptureTimeMs(long dateTaken, long dateAdded) {
        if (dateTaken > 0L) {
            return dateTaken < SECONDS_TIMESTAMP_THRESHOLD ? dateTaken * 1000L : dateTaken;
        }
        if (dateAdded > 0L) {
            return dateAdded < SECONDS_TIMESTAMP_THRESHOLD ? dateAdded * 1000L : dateAdded;
        }
        return 0L;
    }

    private static String detectPhotosDbName(Context context) {
        try {
            String[] dbs = context.databaseList();
            if (dbs == null) return "None detected";
            for (String dbName : dbs) {
                if (dbName != null && dbName.startsWith("gphotos") && dbName.endsWith(".db")) {
                    File dbFile = context.getDatabasePath(dbName);
                    if (dbFile != null && dbFile.exists()) {
                        return dbName;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "None detected";
    }

    private static VerifiedCloudIndex loadReadOnlyCloudIndex(Context context, List<ScannedLocalItem> scanned) {
        VerifiedCloudIndex index = new VerifiedCloudIndex();
        sLastScannedDbName = "None detected";

        Set<String> targetUriKeys = new HashSet<>(scanned.size() * 2);
        Set<String> targetPaths = new HashSet<>(scanned.size());
        Set<String> targetNameSizes = new HashSet<>(scanned.size());
        Set<String> targetNames = new HashSet<>(scanned.size());

        for (int i = 0; i < scanned.size(); i++) {
            ScannedLocalItem item = scanned.get(i);
            if (!item.primaryUriKey.isEmpty()) targetUriKeys.add(item.primaryUriKey);
            if (!item.fileUriKey.isEmpty()) targetUriKeys.add(item.fileUriKey);
            if (!item.normalizedPath.isEmpty()) targetPaths.add(item.normalizedPath);
            if (!item.nameSizeKey.isEmpty()) targetNameSizes.add(item.nameSizeKey);
            if (!item.lowerFilename.isEmpty()) targetNames.add(item.lowerFilename);
        }

        try {
            String[] dbs = context.databaseList();
            if (dbs == null) {
                return index;
            }
            for (String dbName : dbs) {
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
                    Set<String> localCols = getTableColumns(db, "local_media");
                    Set<String> remoteCols = getTableColumns(db, "remote_media");
                    if (!localCols.contains("dedup_key")
                            || !remoteCols.contains("dedup_key")
                            || !remoteCols.contains("state")) {
                        continue;
                    }

                    int dbRows = 0;

                    String uriExpr = localCols.contains("content_uri") ? "lm.content_uri" : "NULL";
                    String pathExpr = "NULL";
                    if (localCols.contains("filepath")) {
                        pathExpr = "lm.filepath";
                    } else if (localCols.contains("_data")) {
                        pathExpr = "lm._data";
                    } else if (localCols.contains("file_path")) {
                        pathExpr = "lm.file_path";
                    }

                    String nameExpr = "NULL";
                    if (localCols.contains("filename")) {
                        nameExpr = "lm.filename";
                    } else if (remoteCols.contains("filename")) {
                        nameExpr = "rm.filename";
                    }

                    String sizeExpr = "0";
                    if (localCols.contains("size_bytes")) {
                        sizeExpr = "COALESCE(lm.size_bytes, 0)";
                    } else if (remoteCols.contains("size_bytes")) {
                        sizeExpr = "COALESCE(rm.size_bytes, 0)";
                    }

                    StringBuilder sql = new StringBuilder();
                    sql.append("SELECT ")
                            .append(uriExpr).append(", ")
                            .append(pathExpr).append(", ")
                            .append(nameExpr).append(", ")
                            .append(sizeExpr)
                            .append(" FROM local_media lm INNER JOIN remote_media rm ON lm.dedup_key = rm.dedup_key ")
                            .append("WHERE rm.state = 0");
                    if (remoteCols.contains("trash_timestamp")) {
                        sql.append(" AND (rm.trash_timestamp IS NULL OR rm.trash_timestamp = 0)");
                    }
                    if (localCols.contains("state")) {
                        sql.append(" AND (lm.state = 0 OR lm.state IS NULL)");
                    }
                    if (localCols.contains("trash_timestamp")) {
                        sql.append(" AND (lm.trash_timestamp IS NULL OR lm.trash_timestamp = 0)");
                    }

                    try (Cursor c = db.rawQuery(sql.toString(), null)) {
                        if (c == null) {
                            continue;
                        }
                        while (c.moveToNext()) {
                            if (Thread.currentThread().isInterrupted()) {
                                break;
                            }
                            dbRows++;
                            String contentUri = c.isNull(0) ? null : c.getString(0);
                            String filepath = c.isNull(1) ? null : c.getString(1);
                            String filename = c.isNull(2) ? null : c.getString(2);
                            long sizeBytes = c.isNull(3) ? 0L : c.getLong(3);

                            boolean hasStrongLocator = false;

                            String uriKey = extractMediaUriKey(contentUri);
                            if (!uriKey.isEmpty()) {
                                hasStrongLocator = true;
                                if (targetUriKeys.contains(uriKey)) {
                                    index.verifiedUriKeys.add(uriKey);
                                }
                            }

                            String normPath = normalizePath(filepath);
                            if (!normPath.isEmpty()) {
                                hasStrongLocator = true;
                                if (targetPaths.contains(normPath)) {
                                    index.verifiedPaths.add(normPath);
                                }
                            }

                            String lowerName = normalizeBaseName(filename);
                            if (lowerName.isEmpty() && filepath != null && !filepath.isEmpty()) {
                                lowerName = normalizeBaseName(filepath);
                            }

                            if (!lowerName.isEmpty()) {
                                if (sizeBytes > 0L) {
                                    String nsKey = lowerName + "|" + sizeBytes;
                                    if (targetNameSizes.contains(nsKey)) {
                                        index.verifiedNameSizes.add(nsKey);
                                    }
                                } else if (!hasStrongLocator && targetNames.contains(lowerName)) {
                                    index.verifiedNamesFallback.add(lowerName);
                                }
                            }
                        }
                    }
                    if (dbRows > index.primaryDbRows || "None detected".equals(index.primaryDb)) {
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

    private static String extractMediaUriKey(String contentUri) {
        if (contentUri == null) {
            return "";
        }
        String trimmed = contentUri.trim();
        if (!trimmed.startsWith("content://media/")) {
            return "";
        }
        int lastSlash = trimmed.lastIndexOf('/');
        if (lastSlash < 0 || lastSlash == trimmed.length() - 1) {
            return "";
        }
        String idPart = trimmed.substring(lastSlash + 1);
        int queryIdx = idPart.indexOf('?');
        if (queryIdx >= 0) {
            idPart = idPart.substring(0, queryIdx);
        }
        if (idPart.isEmpty()) {
            return "";
        }
        for (int i = 0; i < idPart.length(); i++) {
            char ch = idPart.charAt(i);
            if (ch < '0' || ch > '9') {
                return "";
            }
        }
        String lower = trimmed.toLowerCase(Locale.US);
        if (lower.contains("/video/media/")) {
            return "video/" + idPart;
        }
        if (lower.contains("/images/media/")) {
            return "images/" + idPart;
        }
        if (lower.contains("/file/")) {
            return "file/" + idPart;
        }
        return "";
    }

    private static String normalizePath(String path) {
        if (path == null) {
            return "";
        }
        String trimmed = path.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.startsWith("/sdcard/")) {
            trimmed = "/storage/emulated/0/" + trimmed.substring("/sdcard/".length());
        }
        return trimmed.toLowerCase(Locale.US);
    }

    private static String normalizeBaseName(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        int slash = Math.max(trimmed.lastIndexOf('/'), trimmed.lastIndexOf('\\'));
        String base = slash >= 0 ? trimmed.substring(slash + 1) : trimmed;
        return base.toLowerCase(Locale.US);
    }
}

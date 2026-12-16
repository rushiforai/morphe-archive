package app.morphe.extension.shared.patches.storage;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Shared read-only MediaStore, Google Photos SQLite ({@code gphotos*.db}), preference, and
 * bounded file utility helpers for Storage Rescue, Library Power, Flag Snapshots, and Network boost.
 */
public final class LocalLibraryIndex {

    public static final int MAX_SCAN_ITEMS = 10_000;
    private static final String PREFS_NAME = "morphe_settings";
    private static final long SECONDS_THRESHOLD = 10_000_000_000L;

    private LocalLibraryIndex() {
    }

    public static final class LocalMediaRow {
        public final long id;
        public final int mediaType;
        public final String filename;
        public final String lowerFilename;
        public final String mimeType;
        public final long sizeBytes;
        public final long captureTimeMs;
        public final String bucketName;
        public final String dataPath;
        public final String normalizedPath;
        public final String primaryUriKey;
        public final String fileUriKey;
        public final String nameSizeKey;

        LocalMediaRow(long id, int mediaType, String filename, String mimeType,
                      long sizeBytes, long captureTimeMs, String bucketName, String dataPath) {
            this.id = id;
            this.mediaType = mediaType;
            this.filename = filename != null ? filename : "";
            this.lowerFilename = this.filename.trim().toLowerCase(Locale.US);
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.captureTimeMs = Math.max(0L, captureTimeMs);
            this.bucketName = bucketName != null ? bucketName : "";
            this.dataPath = dataPath != null ? dataPath : "";
            this.normalizedPath = normalizePath(this.dataPath);
            if (id > 0L) {
                String bucket = mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO ? "video" : "images";
                this.primaryUriKey = bucket + "/" + id;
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

    public static final class MediaScanOutput {
        public final List<LocalMediaRow> items = new ArrayList<>();
        public boolean truncated;
        public String warning;
    }

    public static final class CloudIndex {
        public final Set<Long> mediaIds = new HashSet<>();
        public final Set<String> uriKeys = new HashSet<>();
        public final Set<String> paths = new HashSet<>();
        public final Set<String> nameSizes = new HashSet<>();
        public final Set<String> namesFallback = new HashSet<>();
        public String primaryDb;
        public int primaryDbRows = -1;

        CloudIndex(String defaultDb) {
            this.primaryDb = defaultDb;
        }

        public boolean isMatched(LocalMediaRow item, boolean checkUriKeys, boolean checkMediaId) {
            if (checkMediaId && item.id > 0L && mediaIds.contains(item.id)) return true;
            if (checkUriKeys && ((!item.primaryUriKey.isEmpty() && uriKeys.contains(item.primaryUriKey))
                    || (!item.fileUriKey.isEmpty() && uriKeys.contains(item.fileUriKey)))) {
                return true;
            }
            if (!item.normalizedPath.isEmpty() && paths.contains(item.normalizedPath)) return true;
            if (!item.nameSizeKey.isEmpty() && nameSizes.contains(item.nameSizeKey)) return true;
            return !item.lowerFilename.isEmpty() && namesFallback.contains(item.lowerFilename);
        }
    }

    public static SharedPreferences morphePrefs(Context context) {
        Context app = context.getApplicationContext();
        return (app != null ? app : context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static long normalizeMs(long ts) {
        if (ts <= 0L) return 0L;
        return ts < SECONDS_THRESHOLD ? ts * 1000L : ts;
    }

    @SuppressWarnings("deprecation")
    public static MediaScanOutput scanMediaStore(Context context,
                                                 String sortOrder,
                                                 boolean requirePositiveSize,
                                                 boolean dateAddedFallback,
                                                 boolean parentBucketFallback,
                                                 int maxItems) {
        MediaScanOutput out = new MediaScanOutput();
        ContentResolver resolver = context != null ? context.getContentResolver() : null;
        if (resolver == null) return out;

        Uri uri = MediaStore.Files.getContentUri("external");
        String[] fullProj = {
                MediaStore.Files.FileColumns._ID, MediaStore.Files.FileColumns.MEDIA_TYPE,
                MediaStore.Files.FileColumns.DISPLAY_NAME, MediaStore.Files.FileColumns.MIME_TYPE,
                MediaStore.Files.FileColumns.SIZE, MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Files.FileColumns.DATE_ADDED, MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Files.FileColumns.DATA
        };
        String[] fallbackProj = {
                MediaStore.Files.FileColumns._ID, MediaStore.Files.FileColumns.MEDIA_TYPE,
                MediaStore.Files.FileColumns.DISPLAY_NAME, MediaStore.Files.FileColumns.MIME_TYPE,
                MediaStore.Files.FileColumns.SIZE, MediaStore.Files.FileColumns.DATE_ADDED,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME, MediaStore.Files.FileColumns.DATA
        };
        String selection = "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                + " OR " + MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO + ")"
                + (requirePositiveSize ? " AND " + MediaStore.Files.FileColumns.SIZE + ">0" : "");

        Cursor c = null;
        try {
            try {
                c = resolver.query(uri, fullProj, selection, null, sortOrder);
            } catch (IllegalArgumentException ignored) {
                c = resolver.query(uri, fallbackProj, selection, null, sortOrder);
            }
            if (c == null) {
                out.warning = "MediaStore query returned no cursor (storage permission may be restricted)";
                return out;
            }
            int iId = c.getColumnIndex(MediaStore.Files.FileColumns._ID);
            int iType = c.getColumnIndex(MediaStore.Files.FileColumns.MEDIA_TYPE);
            int iName = c.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
            int iMime = c.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE);
            int iSize = c.getColumnIndex(MediaStore.Files.FileColumns.SIZE);
            int iTaken = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
            int iAdded = c.getColumnIndex(MediaStore.Files.FileColumns.DATE_ADDED);
            int iBucket = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
            int iData = c.getColumnIndex(MediaStore.Files.FileColumns.DATA);

            while (c.moveToNext()) {
                if (Thread.currentThread().isInterrupted()) break;
                if (out.items.size() >= maxItems) {
                    out.truncated = true;
                    break;
                }
                String path = (iData >= 0 && !c.isNull(iData)) ? c.getString(iData) : null;
                String name = (iName >= 0 && !c.isNull(iName)) ? c.getString(iName) : null;
                if ((name == null || name.trim().isEmpty()) && path != null && !path.isEmpty()) {
                    name = new File(path).getName();
                }
                if (name != null && (name.startsWith(".trashed-") || name.startsWith(".pending-"))) continue;

                long taken = (iTaken >= 0 && !c.isNull(iTaken)) ? normalizeMs(Math.max(0L, c.getLong(iTaken))) : 0L;
                if (taken == 0L && dateAddedFallback && iAdded >= 0 && !c.isNull(iAdded)) {
                    taken = normalizeMs(c.getLong(iAdded));
                }
                String bucket = (iBucket >= 0 && !c.isNull(iBucket)) ? c.getString(iBucket) : "";
                if (parentBucketFallback && (bucket == null || bucket.isEmpty()) && path != null && !path.isEmpty()) {
                    File p = new File(path).getParentFile();
                    bucket = p != null ? p.getName() : "";
                }
                out.items.add(new LocalMediaRow(
                        (iId >= 0 && !c.isNull(iId)) ? c.getLong(iId) : -1L,
                        (iType >= 0 && !c.isNull(iType)) ? c.getInt(iType) : MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE,
                        name,
                        (iMime >= 0 && !c.isNull(iMime)) ? c.getString(iMime) : null,
                        (iSize >= 0 && !c.isNull(iSize)) ? c.getLong(iSize) : 0L,
                        taken, bucket, path));
            }
        } catch (SecurityException se) {
            out.warning = "Media read permission not granted (" + se.getClass().getSimpleName() + ")";
        } catch (Throwable t) {
            out.warning = "MediaStore scan error: " + t.getMessage();
        } finally {
            if (c != null) {
                try { c.close(); } catch (Throwable ignored) {}
            }
        }
        return out;
    }

    public static List<File> findPhotosDatabases(Context context) {
        List<File> out = new ArrayList<>();
        try {
            String[] dbs = context != null ? context.databaseList() : null;
            if (dbs != null) {
                for (String name : dbs) {
                    if (isPhotosDb(name)) {
                        File f = context.getDatabasePath(name);
                        if (f != null && f.exists()) out.add(f);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static String detectFirstPhotosDb(Context context, String fallback) {
        List<File> dbs = findPhotosDatabases(context);
        return dbs.isEmpty() ? fallback : dbs.get(0).getName();
    }

    private static boolean isPhotosDb(String name) {
        return name != null && name.startsWith("gphotos") && name.endsWith(".db");
    }

    public static CloudIndex queryReadOnlyCloudIndex(Context context,
                                                     List<LocalMediaRow> scanned,
                                                     boolean allowRemoteFallback,
                                                     int limitRows,
                                                     String defaultDbLabel) {
        CloudIndex index = new CloudIndex(defaultDbLabel);
        Set<Long> targetIds = new HashSet<>(scanned.size());
        Set<String> targetUris = new HashSet<>(scanned.size() * 2);
        Set<String> targetPaths = new HashSet<>(scanned.size());
        Set<String> targetNameSizes = new HashSet<>(scanned.size());
        Set<String> targetNames = new HashSet<>(scanned.size());

        for (LocalMediaRow r : scanned) {
            if (r.id > 0L) targetIds.add(r.id);
            if (!r.primaryUriKey.isEmpty()) targetUris.add(r.primaryUriKey);
            if (!r.fileUriKey.isEmpty()) targetUris.add(r.fileUriKey);
            if (!r.normalizedPath.isEmpty()) targetPaths.add(r.normalizedPath);
            if (!r.nameSizeKey.isEmpty()) targetNameSizes.add(r.nameSizeKey);
            if (!r.lowerFilename.isEmpty()) targetNames.add(r.lowerFilename);
        }

        try {
            String[] dbs = context != null ? context.databaseList() : null;
            if (dbs == null) return index;

            for (String dbName : dbs) {
                if (Thread.currentThread().isInterrupted()) break;
                if (!isPhotosDb(dbName)) continue;
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.exists() || !dbFile.canRead()) continue;

                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
                    Set<String> remoteCols = getTableColumns(db, "remote_media");
                    if (remoteCols.isEmpty()) continue;
                    Set<String> localCols = getTableColumns(db, "local_media");
                    boolean canJoin = localCols.contains("dedup_key") && remoteCols.contains("dedup_key")
                            && (allowRemoteFallback || remoteCols.contains("state"));
                    if (!allowRemoteFallback && !canJoin) continue;

                    int dbRows = 0;
                    String rmWhere = (remoteCols.contains("state") ? "rm.state = 0" : "1=1")
                            + (remoteCols.contains("trash_timestamp") ? " AND (rm.trash_timestamp IS NULL OR rm.trash_timestamp = 0)" : "");
                    String limitClause = limitRows > 0 ? (" LIMIT " + limitRows) : "";

                    if (!scanned.isEmpty() && canJoin) {
                        String pathCol = firstExistingColumn(localCols, "filepath", "_data", "file_path");
                        String idCol = allowRemoteFallback ? firstExistingColumn(localCols, "media_store_id", "local_media_store_id") : null;
                        String nameCol = localCols.contains("filename") ? "lm.filename"
                                : (remoteCols.contains("filename") ? "rm.filename" : "NULL");
                        String sizeCol = localCols.contains("size_bytes") ? "COALESCE(lm.size_bytes, 0)"
                                : (remoteCols.contains("size_bytes") ? "COALESCE(rm.size_bytes, 0)" : "0");

                        String sql = "SELECT " + (localCols.contains("content_uri") ? "lm.content_uri" : "NULL") + ", "
                                + (pathCol != null ? "lm." + pathCol : "NULL") + ", "
                                + nameCol + ", " + sizeCol + ", "
                                + (idCol != null ? "lm." + idCol : "-1")
                                + " FROM local_media lm INNER JOIN remote_media rm ON lm.dedup_key = rm.dedup_key WHERE " + rmWhere
                                + (localCols.contains("state") ? " AND (lm.state = 0 OR lm.state IS NULL)" : "")
                                + (localCols.contains("trash_timestamp") ? " AND (lm.trash_timestamp IS NULL OR lm.trash_timestamp = 0)" : "")
                                + limitClause;

                        try (Cursor c = db.rawQuery(sql, null)) {
                            while (c != null && c.moveToNext()) {
                                if (Thread.currentThread().isInterrupted()) break;
                                dbRows++;
                                String contentUri = c.isNull(0) ? null : c.getString(0);
                                String filepath = c.isNull(1) ? null : c.getString(1);
                                String filename = c.isNull(2) ? null : c.getString(2);
                                long sizeBytes = c.isNull(3) ? 0L : c.getLong(3);
                                long storeId = c.isNull(4) ? -1L : c.getLong(4);

                                if (storeId > 0L && targetIds.contains(storeId)) index.mediaIds.add(storeId);
                                long uriId = extractTrailingLongId(contentUri);
                                if (uriId > 0L && targetIds.contains(uriId)) index.mediaIds.add(uriId);

                                String uriKey = extractMediaUriKey(contentUri);
                                boolean strong = !uriKey.isEmpty();
                                if (strong && targetUris.contains(uriKey)) index.uriKeys.add(uriKey);

                                String normPath = normalizePath(filepath);
                                if (!normPath.isEmpty()) {
                                    strong = true;
                                    if (targetPaths.contains(normPath)) index.paths.add(normPath);
                                }

                                String lowerName = normalizeBaseName(filename);
                                if (lowerName.isEmpty() && filepath != null && !filepath.isEmpty()) {
                                    lowerName = normalizeBaseName(filepath);
                                }
                                if (!lowerName.isEmpty()) {
                                    if (sizeBytes > 0L) {
                                        String ns = lowerName + "|" + sizeBytes;
                                        if (targetNameSizes.contains(ns)) index.nameSizes.add(ns);
                                    } else if (!strong && targetNames.contains(lowerName)) {
                                        index.namesFallback.add(lowerName);
                                    }
                                }
                            }
                        } catch (Throwable ignored) {}
                    }

                    if (allowRemoteFallback && !scanned.isEmpty() && remoteCols.contains("filename")) {
                        boolean hasSize = remoteCols.contains("size_bytes");
                        String sql = "SELECT rm.filename" + (hasSize ? ", rm.size_bytes" : ", 0")
                                + " FROM remote_media rm WHERE " + rmWhere
                                + " AND rm.filename IS NOT NULL AND rm.filename != ''" + limitClause;
                        try (Cursor c = db.rawQuery(sql, null)) {
                            while (c != null && c.moveToNext()) {
                                if (Thread.currentThread().isInterrupted()) break;
                                dbRows++;
                                String fn = c.getString(0);
                                long sz = c.isNull(1) ? 0L : c.getLong(1);
                                if (fn == null || fn.isEmpty()) continue;
                                String lower = fn.trim().toLowerCase(Locale.US);
                                if (hasSize && sz > 0L) {
                                    String key = lower + "|" + sz;
                                    if (targetNameSizes.contains(key)) index.nameSizes.add(key);
                                } else if (!hasSize && targetNames.contains(lower)) {
                                    index.namesFallback.add(lower);
                                }
                            }
                        } catch (Throwable ignored) {}
                    }

                    if (dbRows > index.primaryDbRows || defaultDbLabel.equals(index.primaryDb)) {
                        index.primaryDbRows = dbRows;
                        index.primaryDb = dbName;
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return index;
    }

    public static Set<String> getTableColumns(SQLiteDatabase db, String tableName) {
        Set<String> cols = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + tableName + ")", null)) {
            if (c != null) {
                int idx = c.getColumnIndex("name");
                while (c.moveToNext()) {
                    String col = idx >= 0 ? c.getString(idx) : c.getString(1);
                    if (col != null) cols.add(col.toLowerCase(Locale.US));
                }
            }
        } catch (Throwable ignored) {}
        return cols;
    }

    public static String firstExistingColumn(Set<String> cols, String... candidates) {
        for (String col : candidates) {
            if (cols.contains(col.toLowerCase(Locale.US))) return col;
        }
        return null;
    }

    public static String extractMediaUriKey(String contentUri) {
        if (contentUri == null) return "";
        String t = contentUri.trim();
        if (!t.startsWith("content://media/")) return "";
        long id = extractTrailingLongId(t);
        if (id <= 0L) return "";
        String lower = t.toLowerCase(Locale.US);
        if (lower.contains("/video/media/")) return "video/" + id;
        if (lower.contains("/images/media/")) return "images/" + id;
        return lower.contains("/file/") ? ("file/" + id) : "";
    }

    public static long extractTrailingLongId(String uri) {
        if (uri == null || uri.isEmpty()) return -1L;
        int slash = uri.lastIndexOf('/');
        if (slash < 0 || slash + 1 >= uri.length()) return -1L;
        String tail = uri.substring(slash + 1);
        int q = tail.indexOf('?');
        if (q >= 0) tail = tail.substring(0, q);
        if (tail.isEmpty()) return -1L;
        for (int i = 0; i < tail.length(); i++) {
            char ch = tail.charAt(i);
            if (ch < '0' || ch > '9') return -1L;
        }
        try {
            return Long.parseLong(tail);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    public static String normalizePath(String path) {
        if (path == null) return "";
        String t = path.trim();
        if (t.isEmpty()) return "";
        if (t.startsWith("/sdcard/")) t = "/storage/emulated/0/" + t.substring("/sdcard/".length());
        return t.toLowerCase(Locale.US);
    }

    public static String normalizeBaseName(String value) {
        if (value == null) return "";
        String t = value.trim();
        if (t.isEmpty()) return "";
        int slash = Math.max(t.lastIndexOf('/'), t.lastIndexOf('\\'));
        return (slash >= 0 ? t.substring(slash + 1) : t).toLowerCase(Locale.US);
    }

    public static String readUtf8File(File file) {
        if (file == null || !file.isFile()) return null;
        try {
            return readUtf8File(file, 16 * 1024 * 1024);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String readUtf8File(File file, int maxBytes) throws Exception {
        byte[] buf = new byte[(int) Math.min(file.length(), maxBytes)];
        try (FileInputStream fis = new FileInputStream(file)) {
            int off = 0;
            while (off < buf.length) {
                int r = fis.read(buf, off, buf.length - off);
                if (r < 0) break;
                off += r;
            }
            return new String(buf, 0, off, StandardCharsets.UTF_8);
        }
    }

    public static void pruneFiles(File dir, String prefix, String suffix, int maxKeep, long tempPruneAgeMs) {
        File[] files = dir.listFiles((d, name) -> name.startsWith(prefix) && name.endsWith(suffix));
        if (files != null && files.length > maxKeep) {
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (int i = maxKeep; i < files.length; i++) files[i].delete();
        }
        if (tempPruneAgeMs > 0L) {
            long now = System.currentTimeMillis();
            File[] temps = dir.listFiles((d, name) -> name.startsWith("." + prefix) && name.endsWith(".tmp"));
            if (temps != null) {
                for (File t : temps) {
                    if (now - t.lastModified() > tempPruneAgeMs) t.delete();
                }
            }
        }
    }
}

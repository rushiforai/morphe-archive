package app.morphe.extension.shared.patches.toolkit;

import android.app.Activity;
import android.content.*;
import android.database.*;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.*;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.text.TextUtils;
import android.widget.Toast;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.*;
import app.morphe.extension.shared.*;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.patches.toolkit.similarity.ImageSimilarityEngine;
import app.morphe.extension.shared.requests.ExportSafety;

/** Native SQLite scanner for Google Photos databases and cloud-action dispatch via {@link ToolkitCloudOps}. */
public class StorageScanner {
    public enum SourceType {
        LIBRARY("Library"), SEARCH("Search"), ALBUMS("Albums"), SHARED("Shared"),
        FAVORITES("Favorites"), TRASH("Trash"), LOCKED("Locked Folder");
        public final String displayName;
        SourceType(String n) { this.displayName = n; }
        @Override public String toString() { return displayName; }
    }
    public enum SpaceFilter {
        ANY("Any"), CONSUMING("Consuming"), NON_CONSUMING("Non-Consuming");
        public final String label;
        SpaceFilter(String l) { this.label = l; }
    }
    public static class AlbumInfo {
        public final String mediaKey, title;
        public final int itemCount;
        public final boolean isShared;
        public AlbumInfo(String k, String t, int c, boolean s) {
            this.mediaKey = k; this.title = t != null && !t.isEmpty() ? t : "Untitled Album";
            this.itemCount = c; this.isShared = s;
        }
        public AlbumInfo(String k, String t, int c) { this(k, t, c, false); }
        @Override public String toString() { return title + " (" + itemCount + ")"; }
    }
    public static class FilterCriteria {
        public SourceType source = SourceType.LIBRARY;
        public List<String> albumsInclude = new ArrayList<>(), albumsExclude = new ArrayList<>();
        public String searchQuery = "", intervalType = "include", dateType = "taken";
        public String fileNameRegex = "", fileNameMatchType = "include", descriptionRegex = "", descriptionMatchType = "include";
        public long lowerBoundaryDate, higherBoundaryDate, lowerBoundarySize, higherBoundarySize, maxCumulativeBytes;
        public int imageHeight = 16, compareLimit = 5000, minWidth, maxWidth, minHeight, maxHeight, limit = 20000;
        public float similarityThreshold, minDuration, maxDuration;
        public SpaceFilter space = SpaceFilter.ANY;
        public String quality, mediaType, uploadStatus;
        public Boolean archived, owned, hasLocation, favorite;
        public Double boundSouth, boundWest, boundNorth, boundEast;
        public boolean excludeShared, excludeFavorites, sortBySize = true;
    }
    public static class AccountInfo {
        public final int accountId;
        public final String accountName, dbPath, gaiaId;
        public AccountInfo(int id, String name, String path, String gaia) {
            this.accountId = id; this.accountName = name; this.dbPath = path; this.gaiaId = gaia != null ? gaia : "";
        }
        public AccountInfo(int id, String name, String path) { this(id, name, path, ""); }
        @Override public String toString() { return accountName; }
    }
    public static class MediaItem {
        public final String dedupKey, mediaKey, filename, remoteUrl, mimeType, caption;
        public final long sizeBytes, quotaBytes, captureTimestamp, trashTimestamp, duration;
        public final int width, height;
        public final boolean isArchived, isFavorite, isMicroVideo;
        public final double latitude, longitude;
        public long perceptualHash;
        public int clusterId = -1;
        public boolean isDuplicate, isCloudBackedUp;
        public MediaItem(String dk, String mk, String fn, long sz, long qb, long ts, String url,
                         long tr, int w, int h, long dur, boolean arch, boolean fav, boolean mv,
                         String mime, double lat, double lon, String cap) {
            this.dedupKey = dk; this.mediaKey = mk; this.filename = fn != null ? fn : "Unknown";
            this.sizeBytes = sz; this.quotaBytes = qb; this.captureTimestamp = ts; this.remoteUrl = url;
            this.trashTimestamp = tr; this.width = w; this.height = h; this.duration = dur;
            this.isArchived = arch; this.isFavorite = fav; this.isMicroVideo = mv;
            this.mimeType = internMime(mime); this.latitude = lat; this.longitude = lon;
            this.caption = cap != null && !cap.isEmpty() ? cap : "";
        }
        private static String internMime(String m) {
            if (m == null || m.isEmpty()) return "";
            for (String s : new String[]{"image/jpeg", "image/png", "image/heic", "image/webp", "video/mp4", "video/quicktime"}) if (s.equalsIgnoreCase(m)) return s;
            return m.intern();
        }
        public boolean isTrashed() { return trashTimestamp > 0; }
        public String getFormattedSize() { return formatBytes(sizeBytes); }
        public String getFormattedQuota() { return formatBytes(quotaBytes); }
    }
    public static class StorageBreakdown { public long photoBytes, videoBytes, screenshotBytes, quotaBytes, freeBytes, totalBytes; public int photoCount, videoCount, screenshotCount, quotaCount, freeCount, totalCount; }
    public static class ActionResult { public final boolean success; public final int affectedCount; public final String message; public ActionResult(boolean s, int c, String m) { this.success = s; this.affectedCount = c; this.message = m; } }
    public static final class LocalExportFile {
        public final Uri contentUri; public final String filePath, displayName, dedupKey; public final long sizeBytes; public final ToolkitBatchPlanner.LocalCleanVerdict verdict;
        public LocalExportFile(Uri u, String p, String n, long sz, String dk, ToolkitBatchPlanner.LocalCleanVerdict v) { contentUri = u; filePath = p; displayName = n; sizeBytes = sz; dedupKey = dk; verdict = v; }
    }
    public static final class LocalCleanScanResult {
        public final List<LocalExportFile> safeFiles, blockedFiles; public final long safeBytes, blockedBytes; public final int cloudTrashCount; public final String errorMessage;
        public LocalCleanScanResult(List<LocalExportFile> s, List<LocalExportFile> b, long sb, long bb, int tc, String err) { safeFiles = s; blockedFiles = b; safeBytes = sb; blockedBytes = bb; cloudTrashCount = tc; errorMessage = err; }
    }
    private interface CursorHandler { void read(Cursor c); }

    public static volatile List<MediaItem> sPendingUnlockItems;
    public static volatile int sPendingUnlockAccountId = -1;
    public static volatile Runnable sPendingUnlockCallback;
    public static volatile Consumer<String> sActionProgressCallback;

    private static final Set<String> sArchiveChecked = Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, Boolean> TABLE_CACHE = lruMap(512);
    private static final Map<String, Set<String>> COL_CACHE = lruMap(512);
    private static final Map<String, Pattern> PAT_CACHE = lruMap(256);
    private static final Pattern FN_DT = Pattern.compile(".*?(20\\d{2}|19\\d{2})[-_]?([01]\\d)[-_]?([0-3]\\d)[_T -]?([0-2]\\d)[-_:.]?([0-5]\\d)[-_:.]?([0-5]\\d).*");
    private static final Pattern FN_D = Pattern.compile(".*?(20\\d{2}|19\\d{2})[-_]?([01]\\d)[-_]?([0-3]\\d).*");
    private static final Pattern FN_MS = Pattern.compile(".*?(1[5-8]\\d{11})(?:\\D.*)?$");
    private static final Pattern FN_S = Pattern.compile(".*?(1[5-8]\\d{8})(?:\\D.*)?$");

    static SQLiteDatabase openDb(File f, boolean w) {
        return f != null && f.exists() ? SQLiteDatabase.openDatabase(f.getAbsolutePath(), null, (w ? SQLiteDatabase.OPEN_READWRITE : SQLiteDatabase.OPEN_READONLY) | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING) : null;
    }
    static SQLiteDatabase openAccountDb(Context ctx, int id, boolean w) { return ctx != null ? openDb(ctx.getDatabasePath("gphotos" + id + ".db"), w) : null; }
    private static void execNoop(SQLiteDatabase db, String sql) { try (Cursor c = db.rawQuery(sql, null)) { if (c != null) c.moveToFirst(); } catch (Throwable ignored) {} }
    private static void tuneDb(SQLiteDatabase db) { if (db != null) { execNoop(db, "PRAGMA cache_size = -8000"); execNoop(db, "PRAGMA temp_store = MEMORY"); } }
    private static String firstCol(SQLiteDatabase db, String tbl, String... cands) { for (String c : cands) if (hasColumn(db, tbl, c)) return c; return null; }
    private static String captionExpr(SQLiteDatabase db, String t) {
        boolean c = hasColumn(db, t, "caption"), u = hasColumn(db, t, "user_specified_caption");
        return (c && u) ? "COALESCE(NULLIF(user_specified_caption, ''), caption, '')" : (u ? "COALESCE(user_specified_caption, '')" : (c ? "COALESCE(caption, '')" : "''"));
    }
    private static String queryOneStr(SQLiteDatabase db, String sql, String arg, boolean skipLocal) {
        try (Cursor c = db.rawQuery(sql, new String[]{arg})) {
            if (c != null && c.moveToFirst()) { String s = c.getString(0); if (s != null && !s.trim().isEmpty() && (!skipLocal || !s.startsWith("local:"))) return s.trim(); }
        } catch (Throwable ignored) {}
        return null;
    }
    private static int queryCount(SQLiteDatabase db, String sql) {
        try (Cursor c = db.rawQuery(sql, null)) { return c != null && c.moveToFirst() ? c.getInt(0) : 0; } catch (Throwable ignored) { return 0; }
    }
    private static void runInChunks(List<String> keys, int step, SQLiteDatabase db, String sqlFmt, CursorHandler h) {
        for (int off = 0; off < keys.size(); off += step) {
            List<String> ch = keys.subList(off, Math.min(keys.size(), off + step));
            try (Cursor c = db.rawQuery(String.format(Locale.US, sqlFmt, buildPlaceholders(ch.size())), ch.toArray(new String[0]))) {
                while (c != null && c.moveToNext()) h.read(c);
            } catch (Throwable ignored) {}
        }
    }

    public static List<AccountInfo> getAvailableAccounts(Context ctx) {
        List<AccountInfo> list = new ArrayList<>();
        try {
            SharedPreferences sp = ctx.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            for (int i = 0; i < 10; i++) {
                String n = sp.getString(i + ".account_name", null); File db = ctx.getDatabasePath("gphotos" + i + ".db");
                if (n != null && db.exists()) list.add(new AccountInfo(i, n, db.getAbsolutePath(), sp.getString(i + ".gaia_id", "")));
            }
        } catch (Throwable t) { Logger.printException(() -> "Error discovering accounts", t); }
        if (list.isEmpty()) {
            File dir = ctx.getDatabasePath("gphotos1.db").getParentFile();
            File[] dbs = dir != null && dir.exists() ? dir.listFiles((d, n) -> n.matches("gphotos\\d+\\.db")) : null;
            if (dbs != null) for (File f : dbs) try {
                list.add(new AccountInfo(Integer.parseInt(f.getName().replace("gphotos", "").replace(".db", "")), "Account " + f.getName().replaceAll("\\D", ""), f.getAbsolutePath(), ""));
            } catch (Throwable ignored) {}
        }
        return list;
    }

    public static AccountInfo getActiveAccount(Context ctx) {
        List<AccountInfo> accs = getAvailableAccounts(ctx);
        if (accs.isEmpty()) return null;
        for (String[] k : new String[][]{{"accounts", "key.active-account-key"}, {"photos.backup.backup_prefs", "backup_prefs_account_id"}, {"morphe_account_prefs", "selected_account_index"}}) {
            try {
                int id = ctx.getSharedPreferences(k[0], Context.MODE_PRIVATE).getInt(k[1], -1);
                if (id >= 0) for (AccountInfo a : accs) if (a.accountId == id) return a;
            } catch (Throwable ignored) {}
        }
        return accs.get(0);
    }

    public static void ensureArchiveSyncTriggers(SQLiteDatabase db) {
        if (db == null || !hasTable(db, "remote_media") || !hasTable(db, "media") || !hasTable(db, "collections")) return;
        try {
            if (queryCount(db, "SELECT 1 FROM sqlite_master WHERE type='trigger' AND name='trg_main_library_sync' LIMIT 1") > 0) return;
            for (String old : new String[]{"trg_main_archive", "trg_album_insert_archive", "trg_album_update_archive", "trg_main_unarchive"}) db.execSQL("DROP TRIGGER IF EXISTS " + old + ";");
            String notIn = "collection_id NOT IN (SELECT collection_media_key FROM collections)";
            String cas = "UPDATE remote_media SET is_archived = NEW.is_archived WHERE dedup_key = NEW.dedup_key AND is_archived != NEW.is_archived; UPDATE media SET is_archived = NEW.is_archived WHERE dedup_key = NEW.dedup_key AND is_archived != NEW.is_archived;";
            String gCond = "WHEN EXISTS (SELECT 1 FROM remote_media WHERE dedup_key = NEW.dedup_key AND " + notIn + " AND is_archived != NEW.is_archived) ";
            String gSet = "(SELECT is_archived FROM remote_media WHERE dedup_key = NEW.dedup_key AND " + notIn + " LIMIT 1) WHERE _id = NEW._id;";
            for (String ddl : new String[]{
                "CREATE TRIGGER IF NOT EXISTS trg_main_library_sync AFTER UPDATE OF is_archived ON remote_media WHEN NEW." + notIn + " BEGIN " + cas + " END;",
                "CREATE TRIGGER IF NOT EXISTS trg_main_library_insert_sync AFTER INSERT ON remote_media WHEN NEW." + notIn + " BEGIN " + cas + " END;",
                "CREATE TRIGGER IF NOT EXISTS trg_album_insert_sync AFTER INSERT ON remote_media WHEN NEW.collection_id IN (SELECT collection_media_key FROM collections) BEGIN UPDATE remote_media SET is_archived = COALESCE((SELECT is_archived FROM remote_media WHERE dedup_key = NEW.dedup_key AND " + notIn + " LIMIT 1), 0) WHERE _id = NEW._id; END;",
                "CREATE TRIGGER IF NOT EXISTS trg_media_sync_guard AFTER UPDATE OF is_archived ON media " + gCond + "BEGIN UPDATE media SET is_archived = " + gSet + " END;",
                "CREATE TRIGGER IF NOT EXISTS trg_media_insert_guard AFTER INSERT ON media " + gCond + "BEGIN UPDATE media SET is_archived = " + gSet + " END;",
                "CREATE INDEX IF NOT EXISTS idx_remote_media_active_archive ON remote_media (dedup_key, is_archived) WHERE state = 0 AND trash_timestamp = 0;",
                "CREATE INDEX IF NOT EXISTS idx_remote_media_archived_only ON remote_media (dedup_key) WHERE is_archived = 1;"
            }) db.execSQL(ddl);
        } catch (Throwable t) { Logger.printException(() -> "Error ensuring archive sync triggers", t); }
    }

    public static void ensureArchiveConsistency(AccountInfo acc) {
        if (acc == null || acc.dbPath == null || !sArchiveChecked.add(acc.dbPath)) return;
        File f = new File(acc.dbPath); if (!f.exists()) return;
        new Thread(() -> {
            try (SQLiteDatabase db = openDb(f, true)) {
                if (db == null) return;
                ensureArchiveSyncTriggers(db);
                if (hasTable(db, "remote_media") && hasTable(db, "media") && hasTable(db, "collections")) {
                    db.beginTransactionNonExclusive();
                    try {
                        String ni = "NOT IN (SELECT collection_media_key FROM collections)";
                        db.execSQL("UPDATE remote_media SET is_archived = (SELECT is_archived FROM remote_media r2 WHERE r2.dedup_key = remote_media.dedup_key AND r2.collection_id " + ni + " LIMIT 1) WHERE collection_id IN (SELECT collection_media_key FROM collections) AND EXISTS (SELECT 1 FROM remote_media r2 WHERE r2.dedup_key = remote_media.dedup_key AND r2.collection_id " + ni + " AND r2.is_archived != remote_media.is_archived);");
                        db.execSQL("UPDATE media SET is_archived = (SELECT is_archived FROM remote_media WHERE remote_media.dedup_key = media.dedup_key AND remote_media.collection_id " + ni + " LIMIT 1) WHERE EXISTS (SELECT 1 FROM remote_media WHERE remote_media.dedup_key = media.dedup_key AND remote_media.collection_id " + ni + " AND remote_media.is_archived != media.is_archived);");
                        db.setTransactionSuccessful();
                    } finally { db.endTransaction(); }
                }
            } catch (Throwable ignored) {}
        }, "morphe-archive-consistency").start();
    }

    public static StorageBreakdown getStorageSummary(AccountInfo acc) {
        StorageBreakdown b = new StorageBreakdown();
        if (acc == null) return b;
        try (SQLiteDatabase db = openDb(new File(acc.dbPath), false)) {
            if (db == null) return b;
            tuneDb(db);
            String tbl = hasTable(db, "remote_media") ? "remote_media" : "media";
            if (!hasTable(db, tbl)) return b;
            String ss = "(filename LIKE 'Screenshot%' OR filename LIKE 'Screenshot_%')", img = "mime_type LIKE 'image/%' AND NOT " + ss;
            String sql = "SELECT SUM(CASE WHEN mime_type LIKE 'video/%' THEN coalesce(size_bytes,0) ELSE 0 END), COUNT(CASE WHEN mime_type LIKE 'video/%' THEN 1 END), "
                    + "SUM(CASE WHEN " + img + " THEN coalesce(size_bytes,0) ELSE 0 END), COUNT(CASE WHEN " + img + " THEN 1 END), "
                    + "SUM(CASE WHEN " + ss + " THEN coalesce(size_bytes,0) ELSE 0 END), COUNT(CASE WHEN " + ss + " THEN 1 END), "
                    + "SUM(CASE WHEN quota_charged_bytes > 0 THEN quota_charged_bytes ELSE 0 END), COUNT(CASE WHEN quota_charged_bytes > 0 THEN 1 END), "
                    + "SUM(CASE WHEN coalesce(quota_charged_bytes,0) <= 0 THEN coalesce(size_bytes,0) ELSE 0 END), COUNT(CASE WHEN coalesce(quota_charged_bytes,0) <= 0 THEN 1 END), "
                    + "SUM(coalesce(size_bytes,0)), COUNT(1) FROM " + tbl + " WHERE (trash_timestamp IS NULL OR trash_timestamp = 0)";
            try (Cursor c = db.rawQuery(sql, null)) {
                if (c != null && c.moveToFirst()) {
                    b.videoBytes = c.getLong(0); b.videoCount = c.getInt(1); b.photoBytes = c.getLong(2); b.photoCount = c.getInt(3);
                    b.screenshotBytes = c.getLong(4); b.screenshotCount = c.getInt(5); b.quotaBytes = c.getLong(6); b.quotaCount = c.getInt(7);
                    b.freeBytes = c.getLong(8); b.freeCount = c.getInt(9); b.totalBytes = c.getLong(10); b.totalCount = c.getInt(11);
                }
            }
        } catch (Throwable t) { SafeLog.e("morphe: StorageScanner", "getStorageSummary error", t); }
        return b;
    }

    public static List<AlbumInfo> getAvailableAlbums(AccountInfo acc) {
        if (acc == null) return Collections.emptyList();
        Map<String, AlbumInfo> map = new LinkedHashMap<>();
        try (SQLiteDatabase db = openDb(new File(acc.dbPath), false)) {
            if (db == null) return Collections.emptyList();
            tuneDb(db);
            if (hasTable(db, "collections")) {
                String tCol = hasColumn(db, "collections", "title_text") ? "coalesce(title_text, title)" : "title";
                queryAlbumsInto(db, "SELECT collection_media_key, " + tCol + " as t, " + (hasColumn(db, "collections", "total_items") ? "total_items" : "0") + ", "
                        + (hasColumn(db, "collections", "audience") ? "(audience > 1)" : "0") + " FROM collections WHERE t IS NOT NULL AND t != ''"
                        + (hasColumn(db, "collections", "is_hidden") ? " AND (is_hidden = 0 OR is_hidden IS NULL)" : "") + " ORDER BY t COLLATE NOCASE ASC", map, false, false);
            }
            if (hasTable(db, "envelopes")) {
                queryAlbumsInto(db, "SELECT media_key, title, " + (hasColumn(db, "envelopes", "total_item_count") ? "total_item_count" : "0") + ", 1"
                        + " FROM envelopes WHERE title IS NOT NULL AND title != ''"
                        + (hasColumn(db, "envelopes", "is_hidden") ? " AND (is_hidden = 0 OR is_hidden IS NULL)" : "") + " ORDER BY title COLLATE NOCASE ASC", map, true, true);
            }
            if (map.isEmpty() && hasTable(db, "remote_media")) {
                try (Cursor c = db.rawQuery("SELECT DISTINCT collection_id FROM remote_media WHERE collection_id IS NOT NULL AND collection_id != ''", null)) {
                    while (c != null && c.moveToNext()) {
                        String k = c.getString(0);
                        if (k != null && !k.isEmpty() && !map.containsKey(k)) map.put(k, new AlbumInfo(k, "Album (" + k.substring(0, Math.min(8, k.length())) + "…)", 0, false));
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) { Logger.printException(() -> "Error fetching albums", t); }
        return new ArrayList<>(map.values());
    }

    private static void queryAlbumsInto(SQLiteDatabase db, String sql, Map<String, AlbumInfo> map, boolean shared, boolean skipDup) {
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c != null && c.moveToNext()) {
                String k = c.getString(0), t = c.getString(1);
                if (k != null && t != null && !t.trim().isEmpty() && (!skipDup || !map.containsKey(k))) map.put(k, new AlbumInfo(k, t.trim(), c.getInt(2), shared || c.getInt(3) == 1));
            }
        } catch (Throwable ignored) {}
    }

    private static boolean regexAllowed(Pattern p, String matchType, String text) {
        if (p == null) return true;
        boolean matches = p.matcher(text != null ? text : "").find();
        return !("exclude".equals(matchType) ? matches : ("include".equals(matchType) && !matches));
    }

    private static void appendRange(StringBuilder w, List<String> a, String col, long lo, long hi, boolean excl) {
        if (lo > 0 && hi > 0) { w.append(excl ? " AND NOT (" : " AND (").append(col).append(" >= ? AND ").append(col).append(" <= ?)"); a.add(String.valueOf(lo)); a.add(String.valueOf(hi)); }
        else if (lo > 0) { w.append(" AND ").append(col).append(excl ? " < ?" : " >= ?"); a.add(String.valueOf(lo)); }
        else if (hi > 0) { w.append(" AND ").append(col).append(excl ? " > ?" : " <= ?"); a.add(String.valueOf(hi)); }
    }

    public static List<MediaItem> queryMedia(AccountInfo acc, FilterCriteria crit) {
        List<MediaItem> items = new ArrayList<>();
        if (acc == null || crit == null) return items;
        File f = new File(acc.dbPath); if (!f.exists()) return items;
        if (crit.source == SourceType.TRASH) { Context ctx = Utils.getContext(); if (ctx != null) ToolkitCloudOps.syncCloudTrashToLocalDb(ctx, acc); }
        try (SQLiteDatabase db = openDb(f, false)) {
            if (db == null) return items;
            tuneDb(db);
            String tbl = crit.source == SourceType.SHARED ? "shared_media" : "remote_media";
            if (crit.source == SourceType.LOCKED) {
                tbl = "remote_locked_media";
                if ((!hasTable(db, tbl) || queryCount(db, "SELECT count(*) FROM " + tbl) == 0) && hasTable(db, "account_local_locked_media")) tbl = "account_local_locked_media";
            }
            if (!hasTable(db, tbl)) return items;
            StringBuilder where = new StringBuilder("1=1"); List<String> args = new ArrayList<>();
            boolean hasState = hasColumn(db, tbl, "state"), hasTrash = hasColumn(db, tbl, "trash_timestamp");
            if (crit.source == SourceType.LIBRARY || crit.source == SourceType.SEARCH || crit.source == SourceType.ALBUMS || crit.source == SourceType.FAVORITES) {
                if (hasState) where.append(" AND (state IS NULL OR state != 2)");
                if (hasTrash) where.append(" AND (trash_timestamp IS NULL OR trash_timestamp = 0)");
            }
            if (crit.source == SourceType.LIBRARY && crit.excludeFavorites) where.append(" AND (is_favorite IS NULL OR is_favorite = 0)");
            else if (crit.source == SourceType.FAVORITES) where.append(" AND is_favorite = 1");
            else if (crit.source == SourceType.TRASH) where.append(hasState ? " AND (state = 2 OR (trash_timestamp IS NOT NULL AND trash_timestamp > 0))" : " AND trash_timestamp > 0");
            else if (crit.source == SourceType.ALBUMS) {
                if (crit.albumsInclude.isEmpty()) return items;
                where.append(" AND collection_id IN (").append(buildPlaceholders(crit.albumsInclude.size())).append(')'); args.addAll(crit.albumsInclude);
            } else if (crit.source == SourceType.SEARCH && crit.searchQuery != null && !crit.searchQuery.trim().isEmpty()) {
                String q = "%" + crit.searchQuery.trim() + "%"; where.append(" AND (filename LIKE ?"); args.add(q);
                for (String col : new String[]{"caption", "user_specified_caption"}) if (hasColumn(db, tbl, col)) { where.append(" OR ").append(col).append(" LIKE ?"); args.add(q); }
                where.append(')');
            }
            if (!crit.albumsExclude.isEmpty()) {
                String ph = buildPlaceholders(crit.albumsExclude.size());
                where.append(" AND (collection_id IS NULL OR collection_id NOT IN (").append(ph).append("))"); args.addAll(crit.albumsExclude);
                if ("remote_media".equals(tbl) && hasTable(db, "shared_media")) { where.append(" AND dedup_key NOT IN (SELECT dedup_key FROM shared_media WHERE collection_id IN (").append(ph).append("))"); args.addAll(crit.albumsExclude); }
            }
            if (hasColumn(db, tbl, "quota_charged_bytes")) {
                if (crit.space == SpaceFilter.CONSUMING || "original".equalsIgnoreCase(crit.quality)) where.append(" AND quota_charged_bytes > 0");
                else if (crit.space == SpaceFilter.NON_CONSUMING || "storage-saver".equalsIgnoreCase(crit.quality)) where.append(" AND (quota_charged_bytes = 0 OR quota_charged_bytes IS NULL)");
            }
            appendRange(where, args, "uploaded".equals(crit.dateType) && hasColumn(db, tbl, "utc_timestamp") ? "utc_timestamp" : "capture_timestamp", crit.lowerBoundaryDate, crit.higherBoundaryDate, !"include".equals(crit.intervalType));
            appendRange(where, args, "size_bytes", crit.lowerBoundarySize, crit.higherBoundarySize, false);
            appendRange(where, args, "width", crit.minWidth, crit.maxWidth, false);
            appendRange(where, args, "height", crit.minHeight, crit.maxHeight, false);
            appendRange(where, args, "duration", crit.minDuration > 0 ? (long) (crit.minDuration * 1000) : 0, crit.maxDuration > 0 ? (long) (crit.maxDuration * 1000) : 0, false);
            if ("image".equalsIgnoreCase(crit.mediaType)) where.append(" AND (mime_type LIKE 'image/%' OR type = 1)");
            else if ("video".equalsIgnoreCase(crit.mediaType)) where.append(" AND (mime_type LIKE 'video/%' OR type = 2)");
            else if ("live".equalsIgnoreCase(crit.mediaType)) where.append(" AND is_micro_video = 1");
            if (crit.archived != null) {
                if ("remote_media".equals(tbl)) where.append(crit.archived ? " AND (is_archived = 1 OR dedup_key IN (SELECT dedup_key FROM remote_media WHERE is_archived = 1))" : " AND is_archived = 0 AND dedup_key NOT IN (SELECT dedup_key FROM remote_media WHERE is_archived = 1)");
                else if (hasColumn(db, tbl, "is_archived")) where.append(" AND is_archived = ").append(crit.archived ? "1" : "0");
                else if (hasTable(db, "media")) where.append(" AND dedup_key ").append(crit.archived ? "IN" : "NOT IN").append(" (SELECT dedup_key FROM media WHERE is_archived = 1)");
            }
            if (crit.favorite != null && crit.source != SourceType.FAVORITES) where.append(" AND is_favorite = ").append(crit.favorite ? "1" : "0");
            if (crit.owned != null && hasColumn(db, tbl, "is_owned")) where.append(" AND is_owned = ").append(crit.owned ? "1" : "0");
            if (crit.uploadStatus != null && hasColumn(db, tbl, "upload_status")) { where.append(" AND upload_status = ?"); args.add(crit.uploadStatus); }
            boolean hasLat = hasColumn(db, tbl, "latitude"), hasLon = hasColumn(db, tbl, "longitude");
            if (hasLat && hasLon) {
                if (Boolean.TRUE.equals(crit.hasLocation)) where.append(" AND (latitude IS NOT NULL AND latitude != 0.0)");
                else if (Boolean.FALSE.equals(crit.hasLocation)) where.append(" AND (latitude IS NULL OR latitude = 0.0)");
                if (crit.boundSouth != null && crit.boundNorth != null) { where.append(" AND (latitude >= ? AND latitude <= ?)"); args.add(String.valueOf(crit.boundSouth)); args.add(String.valueOf(crit.boundNorth)); }
                if (crit.boundWest != null && crit.boundEast != null) { where.append(" AND (longitude >= ? AND longitude <= ?)"); args.add(String.valueOf(crit.boundWest)); args.add(String.valueOf(crit.boundEast)); }
            }
            String ord = (crit.space == SpaceFilter.CONSUMING && hasColumn(db, tbl, "quota_charged_bytes")) ? "quota_charged_bytes DESC, size_bytes DESC" : (crit.sortBySize ? "size_bytes DESC" : "capture_timestamp DESC");
            String mkE = hasColumn(db, tbl, "remote_media_key") ? "COALESCE(NULLIF(remote_media_key, ''), media_key)" : (hasColumn(db, tbl, "media_key") ? "media_key" : "dedup_key");
            String urlE = hasColumn(db, tbl, "remote_url") ? "remote_url" : (hasColumn(db, tbl, "private_file_path") ? "private_file_path" : "''");
            String trE = hasTrash ? (hasState ? "CASE WHEN state = 2 AND (trash_timestamp IS NULL OR trash_timestamp = 0) THEN 1 ELSE COALESCE(trash_timestamp, 0) END" : "COALESCE(trash_timestamp, 0)") : (hasState ? "CASE WHEN state = 2 THEN 1 ELSE 0 END" : "0");
            String sql = "SELECT dedup_key, " + mkE + ", filename, size_bytes, " + (hasColumn(db, tbl, "quota_charged_bytes") ? "quota_charged_bytes" : "0")
                    + ", capture_timestamp, " + urlE + ", " + trE + ", width, height, duration, "
                    + (hasColumn(db, tbl, "is_archived") ? "is_archived" : "0") + ", " + (hasColumn(db, tbl, "is_favorite") ? "is_favorite" : "0") + ", "
                    + (hasColumn(db, tbl, "is_micro_video") ? "is_micro_video" : "0") + ", mime_type, "
                    + (hasLat ? "latitude" : "0.0") + ", " + (hasLon ? "longitude" : "0.0") + ", " + captionExpr(db, tbl)
                    + " FROM " + tbl + " WHERE " + where + ("remote_media".equals(tbl) ? " GROUP BY dedup_key" : "") + " ORDER BY " + ord + " LIMIT " + crit.limit;
            Pattern fnPat = getCachedPattern(crit.fileNameRegex), descPat = getCachedPattern(crit.descriptionRegex);
            boolean cloudDef = "remote_media".equals(tbl) || "shared_media".equals(tbl) || "remote_locked_media".equals(tbl);
            readMediaCursor(db, sql, args.toArray(new String[0]), crit, fnPat, descPat, cloudDef, "account_local_locked_media".equals(tbl), null, items);
            if (crit.source == SourceType.ALBUMS && hasTable(db, "shared_media") && !crit.albumsInclude.isEmpty()) {
                String smk = hasColumn(db, "shared_media", "remote_media_key") ? "COALESCE(NULLIF(remote_media_key, ''), media_key)" : "media_key";
                readMediaCursor(db, "SELECT dedup_key, " + smk + ", filename, size_bytes, quota_charged_bytes, capture_timestamp, remote_url, 0, width, height, duration, 0, (is_favorite IS NOT NULL AND is_favorite = 1), (is_micro_video IS NOT NULL AND is_micro_video = 1), mime_type, "
                        + (hasColumn(db, "shared_media", "latitude") ? "latitude" : "0.0") + ", " + (hasColumn(db, "shared_media", "longitude") ? "longitude" : "0.0") + ", " + captionExpr(db, "shared_media")
                        + " FROM shared_media WHERE collection_id IN (" + buildPlaceholders(crit.albumsInclude.size()) + ")", crit.albumsInclude.toArray(new String[0]), crit, fnPat, descPat, true, false, collectDedupKeys(items), items);
            }
            if (crit.source == SourceType.LOCKED && hasTable(db, "account_local_locked_media")) {
                readMediaCursor(db, "SELECT dedup_key, dedup_key, filename, size_bytes, 0, capture_timestamp, private_file_path, 0, width, height, duration, 0, 0, (is_micro_video IS NOT NULL AND is_micro_video = 1), mime_type, "
                        + (hasColumn(db, "account_local_locked_media", "latitude") ? "latitude" : "0.0") + ", " + (hasColumn(db, "account_local_locked_media", "longitude") ? "longitude" : "0.0") + ", '' FROM account_local_locked_media",
                        null, crit, fnPat, null, false, true, collectDedupKeys(items), items);
            }
        } catch (Throwable t) { Logger.printException(() -> "Error querying media items", t); }
        return items;
    }

    private static Set<String> collectDedupKeys(List<MediaItem> items) {
        Set<String> seen = new HashSet<>(items.size());
        for (MediaItem it : items) seen.add(it.dedupKey);
        return seen;
    }

    private static void readMediaCursor(SQLiteDatabase db, String sql, String[] args, FilterCriteria crit,
                                        Pattern fnPat, Pattern descPat, boolean defCloud, boolean chkLock, Set<String> seen, List<MediaItem> out) {
        boolean fileUri = chkLock && seen != null, hasRemLock = chkLock && hasTable(db, "remote_locked_media");
        try (Cursor c = db.rawQuery(sql, args)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && c instanceof AbstractWindowedCursor) try { ((AbstractWindowedCursor) c).setWindow(new CursorWindow("MorpheScan", 16L << 20)); } catch (Throwable ignored) {}
            while (c != null && c.moveToNext()) {
                String dk = c.getString(0);
                if (seen != null && (dk == null || seen.contains(dk))) continue;
                String fn = c.getString(2), cap = c.getString(17);
                if (!regexAllowed(fnPat, crit.fileNameMatchType, fn) || !regexAllowed(descPat, crit.descriptionMatchType, cap)) continue;
                String url = c.getString(6);
                if (fileUri && url != null && url.startsWith("/")) url = "file://" + url;
                MediaItem mi = new MediaItem(dk, c.getString(1), fn, c.getLong(3), c.getLong(4), c.getLong(5), url, c.getLong(7), c.getInt(8), c.getInt(9),
                        c.getLong(10), c.getInt(11) == 1, c.getInt(12) == 1, c.getInt(13) == 1, c.getString(14), c.getDouble(15), c.getDouble(16), cap);
                mi.isCloudBackedUp = defCloud || (hasRemLock && dk != null && !dk.isEmpty() && existsByDedup(db, "remote_locked_media", dk));
                out.add(mi); if (seen != null) seen.add(dk);
            }
        } catch (Throwable ignored) {}
    }

    public static long calculateAverageHash(Bitmap b, int s) { return ImageSimilarityEngine.calculateDifferenceHash(b, s); }
    public static float calculateSimilarity(long a, long b, int s) { return ImageSimilarityEngine.calculateSimilarity(a, b, s); }
    public static List<List<MediaItem>> clusterSimilarItems(List<MediaItem> i, float t, int s) { return ImageSimilarityEngine.clusterSimilarItems(i, t, s); }
    public static void resolveTaskRunner() { ToolkitCloudOps.resolveTaskRunner(); }
    public static Object runTaskSync(Context c, Object t) { return ToolkitCloudOps.runTaskSync(c, t); }
    public static void runTaskAsync(Context c, Object t) { ToolkitCloudOps.runTaskAsync(c, t); }
    public static int getTaskStatusCode(Object r) { return ToolkitCloudOps.getTaskStatusCode(r); }
    public static Bundle getTaskResultBundle(Object r) { return ToolkitCloudOps.getTaskResultBundle(r); }
    public static Object getServiceLocator(Context c, Class<?> s) { return ToolkitCloudOps.getServiceLocator(c, s); }
    public static void flushActionQueue(Context c, int a, long i) { ToolkitCloudOps.flushActionQueue(c, a, i); }
    public static Object resolveMediaKey(String k) { return ToolkitCloudOps.resolveMediaKey(k); }
    public static String createNativeCloudAlbum(Context c, int a, String t, List<String> k) { return ToolkitCloudOps.createNativeCloudAlbum(c, a, t, k, null); }
    public static String createNativeCloudAlbum(Context c, int a, String t, List<String> k, int[] o) { return ToolkitCloudOps.createNativeCloudAlbum(c, a, t, k, o); }
    public static boolean setCloudAlbumTitle(Context c, int a, String k, String t) { return ToolkitCloudOps.setCloudAlbumTitle(c, a, k, t); }
    public static int addMediaToCloudAlbum(Context c, int a, String k, List<String> ks) { return ToolkitCloudOps.addMediaToCloudAlbum(c, a, k, ks); }
    public static boolean deleteCloudAlbum(Context c, int a, String k) { return ToolkitCloudOps.deleteCloudAlbum(c, a, k); }
    public static boolean executeOnlineTrashTask(Context c, int a, List<MediaItem> i) { return ToolkitCloudOps.executeOnlineTrashTask(c, a, i); }

    public static Set<String> findVerifiedReuploadDedupKeys(Context ctx, AccountInfo acc, Map<String, String> origToUri) {
        Set<String> verified = new HashSet<>();
        Map<String, String> copies = resolveExportedCopyDedupKeys(ctx, acc, origToUri);
        if (copies.isEmpty()) return verified;
        try (SQLiteDatabase db = openDb(new File(acc.dbPath), false)) {
            if (db == null || !hasTable(db, "remote_media")) return verified;
            String qf = hasColumn(db, "remote_media", "quota_charged_bytes") ? "AND (quota_charged_bytes IS NULL OR quota_charged_bytes = 0) " : "";
            String tf = hasColumn(db, "remote_media", "trash_timestamp") ? "AND (trash_timestamp IS NULL OR trash_timestamp = 0) " : "";
            for (String copyDk : copies.values()) {
                try (Cursor c = db.rawQuery("SELECT 1 FROM remote_media WHERE dedup_key = ? AND state = 0 " + tf + qf + "LIMIT 1", new String[]{copyDk})) {
                    if (c != null && c.moveToFirst()) for (Map.Entry<String, String> e : copies.entrySet()) if (copyDk.equals(e.getValue())) verified.add(e.getKey());
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return verified;
    }

    public static Map<String, String> resolveExportedCopyDedupKeys(Context ctx, AccountInfo acc, Map<String, String> origToUri) {
        Map<String, String> res = new LinkedHashMap<>();
        if (acc == null || acc.dbPath == null || origToUri == null || origToUri.isEmpty()) return res;
        try (SQLiteDatabase db = openDb(new File(acc.dbPath), false)) {
            if (db == null || !hasTable(db, "local_media")) return res;
            for (Map.Entry<String, String> e : origToUri.entrySet()) {
                String orig = e.getKey(), uri = e.getValue();
                if (orig == null || orig.isEmpty() || uri == null || uri.isEmpty()) continue;
                try (Cursor c = db.rawQuery("SELECT dedup_key FROM local_media WHERE (content_uri = ? OR filepath = ?) LIMIT 1", new String[]{uri, uri})) {
                    if (c != null && c.moveToFirst()) { String dk = c.getString(0); if (dk != null && !dk.isEmpty() && !dk.equals(orig)) res.put(orig, dk); }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return res;
    }

    public static Map<MediaItem, String> prepareOffloadFolderCandidates(Context ctx, AccountInfo acc, File folder, String stampTag) {
        Map<MediaItem, String> matched = new LinkedHashMap<>();
        if (acc == null || acc.dbPath == null || folder == null || !folder.isDirectory()) return matched;
        File[] files = folder.listFiles(); if (files == null || files.length == 0) return matched;
        String tag = (stampTag != null && !stampTag.trim().isEmpty()) ? stampTag.trim() : ("morphe-offload:" + Long.toHexString(System.currentTimeMillis()));
        List<String> rescanned = new ArrayList<>();
        try (SQLiteDatabase db = openDb(new File(acc.dbPath), false)) {
            if (db == null || !hasTable(db, "remote_media")) return matched;
            String mkE = hasColumn(db, "remote_media", "remote_media_key") ? "COALESCE(NULLIF(remote_media_key, ''), media_key)" : "media_key";
            String qE = hasColumn(db, "remote_media", "quota_charged_bytes") ? "quota_charged_bytes" : "0";
            String tf = hasColumn(db, "remote_media", "trash_timestamp") ? "AND (trash_timestamp IS NULL OR trash_timestamp = 0) " : "";
            for (File f : files) {
                if (!f.isFile() || f.length() <= 0L) continue;
                String p = f.getAbsolutePath();
                MediaItem found = hasTable(db, "local_media") ? queryOffloadRow(db, "SELECT r.dedup_key, " + mkE.replace("remote_media_key", "r.remote_media_key").replace("media_key", "r.media_key")
                        + ", r.filename, r.size_bytes, r.quota_charged_bytes, r.capture_timestamp, r.remote_url, r.mime_type FROM local_media l JOIN remote_media r ON l.dedup_key = r.dedup_key "
                        + "WHERE l.filepath = ? AND r.state = 0 " + tf + "AND COALESCE(r.quota_charged_bytes, 0) > 0 LIMIT 1", new String[]{p}) : null;
                if (found == null) found = queryOffloadRow(db, "SELECT dedup_key, " + mkE + ", filename, size_bytes, " + qE + ", capture_timestamp, remote_url, mime_type FROM remote_media WHERE filename = ? AND size_bytes = ? AND state = 0 " + tf + "AND COALESCE(" + qE + ", 0) > 0 LIMIT 1", new String[]{f.getName(), String.valueOf(f.length())});
                if (found != null) try { if (DedupBreaker.tag(f, tag + ":" + found.dedupKey)) { matched.put(found, p); rescanned.add(p); } } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        if (ctx != null && !rescanned.isEmpty()) try { MediaScannerConnection.scanFile(ctx.getApplicationContext(), rescanned.toArray(new String[0]), null, null); } catch (Throwable ignored) {}
        return matched;
    }

    private static MediaItem queryOffloadRow(SQLiteDatabase db, String sql, String[] args) {
        try (Cursor c = db.rawQuery(sql, args)) {
            if (c != null && c.moveToFirst()) return new MediaItem(c.getString(0), c.getString(1), c.getString(2), c.getLong(3), c.getLong(4), c.getLong(5), c.getString(6), 0L, 0, 0, 0L, false, false, false, c.getString(7), 0.0, 0.0, "");
        } catch (Throwable ignored) {}
        return null;
    }

    static List<String> resolveRemoteMediaKeys(Context ctx, int accId, List<MediaItem> items) {
        Set<String> keys = new LinkedHashSet<>();
        if (items == null || items.isEmpty()) return new ArrayList<>();
        try (SQLiteDatabase db = openAccountDb(ctx, accId, false)) {
            for (MediaItem it : items) { String rk = resolveSingleRemoteKey(db, it); if (rk != null && !rk.isEmpty()) keys.add(rk); }
        } catch (Throwable ignored) {}
        return new ArrayList<>(keys);
    }

    private static String resolveSingleRemoteKey(SQLiteDatabase db, MediaItem it) {
        if (db == null) return null;
        if (it.dedupKey != null && !it.dedupKey.trim().isEmpty()) {
            String r;
            if (hasTable(db, "remote_media")) {
                String ord = hasTable(db, "collections") ? "ORDER BY (collection_id IN (SELECT collection_media_key FROM collections)) ASC, is_canonical DESC LIMIT 1" : "ORDER BY is_canonical DESC LIMIT 1";
                if ((r = queryOneStr(db, "SELECT COALESCE(NULLIF(remote_media_key, ''), media_key) FROM remote_media WHERE dedup_key = ? " + ord, it.dedupKey, true)) != null) return r;
            }
            if (hasTable(db, "media") && hasColumn(db, "media", "canonical_media_key")
                    && (r = queryOneStr(db, "SELECT canonical_media_key FROM media WHERE dedup_key = ? AND canonical_media_key IS NOT NULL AND canonical_media_key != '' LIMIT 1", it.dedupKey, true)) != null) return r;
            if (hasTable(db, "shared_media")
                    && (r = queryOneStr(db, "SELECT remote_media_key FROM shared_media WHERE dedup_key = ? AND remote_media_key IS NOT NULL AND remote_media_key != '' LIMIT 1", it.dedupKey, true)) != null) return r;
            if (hasTable(db, "remote_locked_media")
                    && (r = queryOneStr(db, "SELECT COALESCE(NULLIF(remote_media_key, ''), media_key) FROM remote_locked_media WHERE dedup_key = ? LIMIT 1", it.dedupKey, true)) != null) return r;
        }
        if (it.mediaKey != null && !it.mediaKey.trim().isEmpty() && !it.mediaKey.startsWith("local:")) {
            boolean r = hasTable(db, "remote_media"), l = hasTable(db, "remote_locked_media");
            if (r || l) {
                String sql = (r && l) ? "SELECT 1 FROM remote_media WHERE media_key=? OR remote_media_key=? UNION SELECT 1 FROM remote_locked_media WHERE media_key=? OR remote_media_key=? LIMIT 1"
                        : "SELECT 1 FROM " + (r ? "remote_media" : "remote_locked_media") + " WHERE media_key=? OR remote_media_key=? LIMIT 1";
                String[] args = (r && l) ? new String[]{it.mediaKey, it.mediaKey, it.mediaKey, it.mediaKey} : new String[]{it.mediaKey, it.mediaKey};
                try (Cursor c = db.rawQuery(sql, args)) { if (c != null && c.moveToFirst()) return it.mediaKey.trim(); } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static boolean existsByDedup(SQLiteDatabase db, String tbl, String dk) {
        if (!hasTable(db, tbl)) return false;
        try (Cursor c = db.rawQuery("SELECT 1 FROM " + tbl + " WHERE dedup_key = ? LIMIT 1", new String[]{dk})) { return c != null && c.moveToFirst(); } catch (Throwable ignored) { return false; }
    }

    private static boolean hasSharedOnlyItems(String dbPath, List<MediaItem> items) {
        if (dbPath == null || dbPath.isEmpty() || items == null || items.isEmpty()) return false;
        try (SQLiteDatabase db = openDb(new File(dbPath), false)) {
            if (db == null || !hasTable(db, "shared_media")) return false;
            for (MediaItem it : items) {
                if (it == null || it.dedupKey == null || it.dedupKey.trim().isEmpty()) continue;
                String dk = it.dedupKey.trim();
                if (existsByDedup(db, "shared_media", dk) && !existsByDedup(db, "remote_media", dk) && !existsByDedup(db, "remote_locked_media", dk)) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void syncPendingLocalTrash(Context ctx, int accId) {
        if (ctx == null) return;
        new Thread(() -> {
            try {
                File dbf = ctx.getDatabasePath("gphotos" + accId + ".db");
                if (!dbf.exists()) for (AccountInfo a : getAvailableAccounts(ctx)) if (a.accountId == accId) { dbf = new File(a.dbPath); break; }
                if (!dbf.exists()) return;
                try (SQLiteDatabase hDb = openDb(dbf, true)) {
                    if (hDb != null) {
                        hDb.execSQL("UPDATE remote_media SET trash_timestamp = 0 WHERE is_archived = 1 AND trash_timestamp > 0;");
                        if (hasTable(hDb, "media")) hDb.execSQL("UPDATE media SET trash_timestamp = 0, is_deleted = 0 WHERE is_archived = 1 AND trash_timestamp > 0;");
                        ensureArchiveSyncTriggers(hDb);
                        String colSub = hasTable(hDb, "collections") ? " AND collection_id NOT IN (SELECT collection_media_key FROM collections)" : "";
                        hDb.execSQL("UPDATE remote_media SET is_archived = 1 WHERE is_archived = 0 AND dedup_key IN (SELECT dedup_key FROM remote_media WHERE is_archived = 1" + colSub + ");");
                        if (hasTable(hDb, "media")) {
                            hDb.execSQL("UPDATE media SET is_archived = 1 WHERE (is_archived IS NULL OR is_archived = 0) AND dedup_key IN (SELECT dedup_key FROM remote_media WHERE is_archived = 1" + colSub + ");");
                            if (hasTable(hDb, "local_media")) {
                                hDb.execSQL("DELETE FROM media WHERE has_local = 1 AND dedup_key NOT IN (SELECT dedup_key FROM local_media);");
                                hDb.execSQL("UPDATE media SET in_camera_folder = (SELECT l.in_camera_folder FROM local_media l WHERE l.dedup_key = media.dedup_key) WHERE has_local = 1 AND dedup_key IN (SELECT dedup_key FROM local_media) AND in_camera_folder != (SELECT l.in_camera_folder FROM local_media l WHERE l.dedup_key = media.dedup_key);");
                            }
                        }
                    }
                } catch (Throwable ignored) {}
                List<MediaItem> pending = new ArrayList<>();
                try (SQLiteDatabase db = openDb(dbf, false)) {
                    if (db == null || !hasTable(db, "remote_media")) return;
                    Set<String> seen = new HashSet<>();
                    String rke = hasColumn(db, "remote_media", "remote_media_key") ? "COALESCE(NULLIF(remote_media_key, ''), media_key) AS media_key" : "media_key";
                    String sql = "SELECT dedup_key, " + rke + ", filename, size_bytes FROM remote_media WHERE (state = 2 OR (trash_timestamp IS NOT NULL AND trash_timestamp > 0)) AND (is_archived IS NULL OR is_archived = 0)"
                            + (hasTable(db, "media") ? " UNION SELECT dedup_key, '' AS media_key, '' AS filename, 0 AS size_bytes FROM media WHERE (is_deleted = 1 OR (trash_timestamp IS NOT NULL AND trash_timestamp > 0)) AND (is_archived IS NULL OR is_archived = 0) AND dedup_key NOT IN (SELECT dedup_key FROM remote_media)" : "");
                    try (Cursor c = db.rawQuery(sql, null)) {
                        while (c != null && c.moveToNext()) {
                            String dk = c.getString(0);
                            if (dk != null && !dk.isEmpty() && seen.add(dk)) pending.add(new MediaItem(dk, c.getString(1), c.getString(2), c.getLong(3), 0, 0, "", 1, 0, 0, 0, false, false, false, "", 0, 0, ""));
                        }
                    }
                }
                if (!pending.isEmpty() && ToolkitCloudOps.executeOnlineTrashTask(ctx, accId, pending)) syncAndNotify(ctx, accId);
            } catch (Throwable ignored) {}
        }).start();
    }

    public static void onMarsGridActivityCreated(Activity activity) {
        if (activity == null || sPendingUnlockItems == null || sPendingUnlockItems.isEmpty()) return;
        final List<MediaItem> items = sPendingUnlockItems; final int accId = sPendingUnlockAccountId; final Runnable cb = sPendingUnlockCallback;
        sPendingUnlockItems = null; sPendingUnlockAccountId = -1; sPendingUnlockCallback = null;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            Toast.makeText(activity, "Unlocking " + items.size() + " item(s) from Locked Folder...", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                boolean ok = false; try { ok = ToolkitCloudOps.executeOnlineMarsRemoveTask(activity, accId, items); } catch (Throwable ignored) {}
                boolean fOk = ok;
                activity.runOnUiThread(() -> {
                    Toast.makeText(activity, fOk ? "Successfully unlocked " + items.size() + " item(s)!" : "Failed to unlock items.", Toast.LENGTH_SHORT).show();
                    syncAndNotify(activity, accId); if (cb != null) cb.run(); activity.finish();
                });
            }).start();
        }, 600);
    }

    public static boolean isItemCloudBackedUp(MediaItem it) {
        if (it == null) return false;
        if (it.isCloudBackedUp || it.quotaBytes > 0) return true;
        if (it.remoteUrl != null) { String u = it.remoteUrl.trim(); if (u.startsWith("http://") || u.startsWith("https://") || u.startsWith("//")) return true; }
        if (it.mediaKey != null && !it.mediaKey.trim().isEmpty()) {
            String k = it.mediaKey.trim();
            return !k.startsWith("local:") && !k.startsWith("/") && !k.startsWith("file:") && !k.equals(it.dedupKey);
        }
        return false;
    }

    public static boolean isLockedFolderBackupEnabled(Context ctx, int accId) {
        if (ctx == null) return false;
        try { if (ctx.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE).getBoolean("photos.backup.back_up_mars", false)) return true; } catch (Throwable ignored) {}
        if (accId >= 0) try (SQLiteDatabase db = openAccountDb(ctx, accId, false)) {
            if (db != null && hasTable(db, "remote_locked_media") && DatabaseUtils.queryNumEntries(db, "remote_locked_media") > 0) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean launchMarsUnlockIntent(Context ctx, int accId) {
        if (ctx == null) return false;
        try {
            String pkg = "com.google." + "android.apps.photos";
            Intent grid = new Intent(ctx, loadClass(ctx, pkg + ".mars.grid.MarsGridActivity")).putExtra("account_id", accId).putExtra("is_mars_screen", true);
            if (!(ctx instanceof Activity)) grid.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Intent target = grid;
            try {
                target = new Intent(ctx, loadClass(ctx, pkg + ".mars.auth.MarsReauthActivity")).putExtra("account_id", accId).putExtra("pass_through_intent", grid);
                if (!(ctx instanceof Activity)) target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            } catch (Throwable ignored) {}
            Intent launch = target;
            if (ctx instanceof Activity) ((Activity) ctx).runOnUiThread(() -> { try { ctx.startActivity(launch); } catch (Throwable ignored) {} });
            else ctx.startActivity(launch);
            return true;
        } catch (Throwable t) { Logger.printException(() -> "Failed to launch Locked Folder authentication", t); return false; }
    }

    private static Class<?> loadClass(Context c, String n) throws ClassNotFoundException { try { return c.getClassLoader().loadClass(n); } catch (Throwable e) { return Class.forName(n); } }

    public static Long parseDateFromFilename(String fn) {
        if (fn == null || fn.trim().isEmpty()) return null;
        String base = new File(fn).getName(); int dot = base.lastIndexOf('.'); if (dot > 0) base = base.substring(0, dot);
        for (int i = 0; i < 2; i++) {
            Matcher m = (i == 0 ? FN_DT : FN_D).matcher(base);
            if (m.matches()) try {
                int y = Integer.parseInt(m.group(1)), mo = Integer.parseInt(m.group(2)), d = Integer.parseInt(m.group(3));
                int h = i == 0 ? Integer.parseInt(m.group(4)) : 12, mi = i == 0 ? Integer.parseInt(m.group(5)) : 0, s = i == 0 ? Integer.parseInt(m.group(6)) : 0;
                if (mo >= 1 && mo <= 12 && d >= 1 && d <= 31 && h <= 23 && mi <= 59 && s <= 59) {
                    Calendar cal = Calendar.getInstance(); cal.set(y, mo - 1, d, h, mi, s); cal.set(Calendar.MILLISECOND, 0); return cal.getTimeInMillis();
                }
            } catch (Throwable ignored) {}
        }
        for (int i = 0; i < 2; i++) {
            Matcher m = (i == 0 ? FN_MS : FN_S).matcher(base);
            if (m.matches()) try { long ms = Long.parseLong(m.group(1)) * (i == 0 ? 1L : 1000L); if (ms > 946684800000L && ms < 2524608000000L) return ms; } catch (Throwable ignored) {}
        }
        return null;
    }

    public static ActionResult executeDatabaseAction(Context ctx, AccountInfo account, String act, List<MediaItem> items, String param) {
        if (account == null) return new ActionResult(false, 0, "No account selected");
        if ((items == null || items.isEmpty()) && !("toTrash".equals(act) && param != null && !param.trim().isEmpty())) return new ActionResult(false, 0, "No items selected");
        if ("toNewAlbum".equals(act)) {
            String title = param != null && !param.trim().isEmpty() ? param.trim() : "New Album";
            List<String> keys = resolveRemoteMediaKeys(ctx, account.accountId, items); int[] added = new int[1];
            if (createNativeCloudAlbum(ctx, account.accountId, title, keys, added) == null) return new ActionResult(false, 0, "Failed to create cloud album on Google Photos servers. Please check your internet connection.");
            return (keys.isEmpty() && !items.isEmpty())
                    ? new ActionResult(true, added[0], "Created album '" + title + "'. Note: Selected local item(s) must be backed up to cloud before adding to album.")
                    : new ActionResult(true, added[0], "Successfully created album '" + title + "' with " + added[0] + " items");
        }
        if ("toExistingAlbum".equals(act)) {
            if (param == null || param.trim().isEmpty()) return new ActionResult(false, 0, "No album selected");
            List<String> keys = resolveRemoteMediaKeys(ctx, account.accountId, items);
            if (keys.isEmpty()) return new ActionResult(false, 0, "None of the selected items are backed up to cloud yet. Google Photos albums require backed-up photos.");
            int added = addMediaToCloudAlbum(ctx, account.accountId, param.trim(), keys);
            return added > 0 ? new ActionResult(true, added, "Successfully added " + added + " items to album") : new ActionResult(false, 0, "Failed to add items to cloud album on Google Photos servers.");
        }
        if ("lock".equals(act) || "unLock".equals(act)) {
            boolean locking = "lock".equals(act);
            if (locking && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
                for (MediaItem it : items) if (resolveLocalFilePath(account, it.dedupKey) != null && requestAllFilesPerm(ctx))
                    return new ActionResult(false, 0, "All files access is required to move local camera media to Locked Folder. Please allow access in Settings.");
            }
            if (!locking && sActionProgressCallback != null) sActionProgressCallback.accept("Unlocking " + items.size() + " items from Locked Folder...");
            boolean ok = locking ? ToolkitCloudOps.executeOnlineMarsMoveTask(ctx, account.accountId, items) : ToolkitCloudOps.executeOnlineMarsRemoveTask(ctx, account.accountId, items);
            syncAndNotify(ctx, account.accountId);
            return new ActionResult(ok, items.size(), locking ? (ok ? "Successfully moved " + items.size() + " items to Locked Folder" : "Failed to move items to Locked Folder") : (ok ? "Successfully moved " + items.size() + " items out of Locked Folder to Cloud Library" : "Failed to unlock items from Locked Folder"));
        }
        if ("removeFromAlbum".equals(act)) {
            if (param == null || param.trim().isEmpty()) return new ActionResult(false, 0, "No album specified to remove items from");
            boolean ok = false;
            for (String k : param.trim().split(",")) if (!k.trim().isEmpty() && ToolkitCloudOps.executeOnlineRemoveFromAlbumTask(ctx, account.accountId, k.trim(), items)) ok = true;
            syncAndNotify(ctx, account.accountId);
            return new ActionResult(ok, items.size(), ok ? "Successfully removed " + items.size() + " items from album" : "Failed to remove items from album");
        }
        if ("setDateFromFilename".equals(act)) return ToolkitCloudOps.executeSetDateFromFilename(ctx, account, items);

        boolean hasCloud = items != null && !items.isEmpty() && !resolveRemoteMediaKeys(ctx, account.accountId, items).isEmpty();
        if ("toTrash".equals(act)) {
            boolean ok = ToolkitCloudOps.executeOnlineTrashTask(ctx, account.accountId, items);
            if (!ok && hasSharedOnlyItems(account.dbPath, items)) return new ActionResult(false, 0, "Cannot move shared/conversation items to Trash: items not saved to your library must be cleared by leaving the conversation or using Remove from Album on a shared album.");
            if (hasCloud && !ok) return new ActionResult(false, 0, "Cloud trash failed: Google Photos rejected or could not dispatch the server trash action. No local changes were made.");
            int delAlb = 0;
            if (param != null && !param.trim().isEmpty()) for (String k : param.split(",")) if (!k.trim().isEmpty()) { deleteCloudAlbum(ctx, account.accountId, k.trim()); delAlb++; }
            if (items != null && !items.isEmpty()) try (SQLiteDatabase db = openDb(new File(account.dbPath), true)) {
                if (db != null) { db.beginTransaction(); try { writeTrashState(db, items, true); db.setTransactionSuccessful(); } finally { db.endTransaction(); } }
            } catch (Throwable ignored) {}
            syncAndNotify(ctx, account.accountId);
            int c = items != null ? items.size() : 0;
            return new ActionResult(true, c, delAlb > 0 ? "Moved " + c + " items to Trash & deleted " + delAlb + " album(s)" : "Successfully moved " + c + " items to Trash");
        }
        File dbFile = new File(account.dbPath);
        if (!dbFile.exists()) return new ActionResult(false, 0, "Database file not found");
        if ("copyDescFromOther".equals(act)) return new ActionResult(false, 0, "Action 'copyDescFromOther' deprecated to prevent cloud desynchronization");
        if ("restoreTrash".equals(act) && !ToolkitCloudOps.executeOnlineRestoreTask(ctx, account.accountId, items)) return new ActionResult(false, 0, "Cloud restore failed: unable to resolve trash items from Google Photos servers");
        if (("toArchive".equals(act) || "unArchive".equals(act)) && !ToolkitCloudOps.executeOnlineArchiveTask(ctx, account.accountId, items, "toArchive".equals(act)) && hasCloud)
            return new ActionResult(false, 0, "Cloud " + ("toArchive".equals(act) ? "archive" : "unarchive") + " failed: unable to sync archive state to Google Photos servers. No local changes were made.");
        if (("toFavorite".equals(act) || "unFavorite".equals(act)) && !ToolkitCloudOps.executeOnlineFavoriteTask(ctx, account.accountId, items, "toFavorite".equals(act)) && hasCloud)
            return new ActionResult(false, 0, "Cloud " + ("toFavorite".equals(act) ? "favorite" : "unfavorite") + " failed: unable to sync favorite state to Google Photos servers. No local changes were made.");

        int count = items.size();
        try (SQLiteDatabase db = openDb(dbFile, true)) {
            if (db == null) return new ActionResult(false, 0, "Database unavailable");
            db.beginTransaction();
            String msg;
            try {
                if ("restoreTrash".equals(act)) { writeTrashState(db, items, false); msg = "Successfully restored " + count + " items from Trash"; }
                else if ("toArchive".equals(act) || "unArchive".equals(act)) { boolean a = "toArchive".equals(act); applyArchiveMutation(db, items, a); msg = "Successfully " + (a ? "archived " : "un-archived ") + count + " items"; }
                else if ("toFavorite".equals(act) || "unFavorite".equals(act)) { boolean f = "toFavorite".equals(act); applyFavoriteMutation(db, items, f); msg = "Successfully " + (f ? "added " + count + " items to favorites" : "removed " + count + " items from favorites"); }
                else return new ActionResult(false, 0, "Action " + act + " not supported directly");
                db.setTransactionSuccessful();
            } finally { try { db.endTransaction(); } catch (Throwable ignored) {} }
            syncAndNotify(ctx, account.accountId);
            return new ActionResult(true, count, msg);
        } catch (Throwable t) { return new ActionResult(false, 0, "Error: " + t.getMessage()); }
    }

    private static boolean requestAllFilesPerm(Context ctx) {
        for (String act : new String[]{Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION}) try {
            Intent i = new Intent(act).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION.equals(act)) i.setData(Uri.parse("package:" + ctx.getPackageName()));
            ctx.startActivity(i); return true;
        } catch (Throwable ignored) {}
        return false;
    }
    private static void syncAndNotify(Context ctx, int accId) { ToolkitCloudOps.triggerOnlineSync(ctx, accId); ToolkitCloudOps.notifyUiChanges(ctx, accId); }

    private static void writeTrashState(SQLiteDatabase db, List<MediaItem> items, boolean trash) {
        long ts = trash ? System.currentTimeMillis() : 0L; int st = trash ? 2 : 0, del = trash ? 1 : 0;
        boolean hasRmSt = hasColumn(db, "remote_media", "state"), hasM = hasTable(db, "media"), hasL = !trash && hasTable(db, "local_media");
        boolean lSt = hasL && hasColumn(db, "local_media", "state"), lDes = hasL && hasColumn(db, "local_media", "desired_state");
        for (MediaItem it : items) {
            ContentValues cv = new ContentValues(); cv.put("trash_timestamp", ts); if (hasRmSt) cv.put("state", st); if (trash) cv.put("is_archived", 0);
            db.update("remote_media", cv, "dedup_key = ?", new String[]{it.dedupKey});
            if (hasM) { ContentValues mv = new ContentValues(); mv.put("trash_timestamp", ts); mv.put("is_deleted", del); if (trash) mv.put("is_archived", 0); db.update("media", mv, "dedup_key = ?", new String[]{it.dedupKey}); }
            if (hasL) { ContentValues lv = new ContentValues(); lv.put("trash_timestamp", 0); if (lSt) lv.put("state", 0); if (lDes) lv.put("desired_state", 0); db.update("local_media", lv, "dedup_key = ?", new String[]{it.dedupKey}); }
        }
    }

    private static void updateRemoteRow(SQLiteDatabase db, MediaItem it, ContentValues rmCv, ContentValues mCv) {
        boolean hasDk = it.dedupKey != null && !it.dedupKey.isEmpty(), diffMk = it.mediaKey != null && !it.mediaKey.isEmpty() && (!hasDk || !it.mediaKey.equals(it.dedupKey));
        List<String> cl = new ArrayList<>(), args = new ArrayList<>();
        if (hasDk) { cl.add("dedup_key = ?"); args.add(it.dedupKey); }
        if (diffMk) {
            if (hasColumn(db, "remote_media", "media_key")) { cl.add("media_key = ?"); args.add(it.mediaKey); }
            if (hasColumn(db, "remote_media", "remote_media_key")) { cl.add("remote_media_key = ?"); args.add(it.mediaKey); }
        }
        if (!cl.isEmpty()) db.update("remote_media", rmCv, "(" + TextUtils.join(" OR ", cl) + ")", args.toArray(new String[0]));
        if (mCv != null && hasTable(db, "media")) {
            List<String> mc = new ArrayList<>(), ma = new ArrayList<>();
            if (hasDk) { mc.add("dedup_key = ?"); ma.add(it.dedupKey); }
            if (diffMk && hasColumn(db, "media", "canonical_media_key")) { mc.add("canonical_media_key = ?"); ma.add(it.mediaKey); }
            if (!mc.isEmpty()) db.update("media", mCv, "(" + TextUtils.join(" OR ", mc) + ")", ma.toArray(new String[0]));
        }
    }

    private static void applyArchiveMutation(SQLiteDatabase db, List<MediaItem> items, boolean arch) {
        int a = arch ? 1 : 0;
        boolean rmO = hasColumn(db, "remote_media", "last_archive_origin"), rmSt = hasColumn(db, "remote_media", "state"), mO = hasTable(db, "media") && hasColumn(db, "media", "last_archive_origin");
        boolean hasL = hasTable(db, "local_media"), lO = hasL && hasColumn(db, "local_media", "last_archive_origin"), lSt = hasL && hasColumn(db, "local_media", "state"), lDes = hasL && hasColumn(db, "local_media", "desired_state");
        for (MediaItem it : items) {
            ContentValues r = new ContentValues(), m = new ContentValues();
            r.put("is_archived", a); r.put("trash_timestamp", 0); if (rmO) r.put("last_archive_origin", a); if (rmSt) r.put("state", 0);
            m.put("is_archived", a); m.put("trash_timestamp", 0); m.put("is_deleted", 0); if (mO) m.put("last_archive_origin", a);
            updateRemoteRow(db, it, r, m);
            if (hasL && it.dedupKey != null && !it.dedupKey.isEmpty()) {
                ContentValues l = new ContentValues(); l.put("is_archived", a); l.put("trash_timestamp", 0); if (lO) l.put("last_archive_origin", a); if (lSt) l.put("state", 0); if (lDes) l.put("desired_state", 0);
                db.update("local_media", l, "dedup_key = ?", new String[]{it.dedupKey});
            }
        }
        ensureArchiveSyncTriggers(db);
        if (hasTable(db, "remote_media") && hasTable(db, "media") && hasTable(db, "collections")) {
            String sub = "SELECT dedup_key FROM remote_media WHERE is_archived = " + a + " AND collection_id NOT IN (SELECT collection_media_key FROM collections)";
            db.execSQL("UPDATE remote_media SET is_archived = " + a + " WHERE is_archived = " + (arch ? 0 : 1) + " AND dedup_key IN (" + sub + ");");
            db.execSQL("UPDATE media SET is_archived = " + a + " WHERE " + (arch ? "(is_archived IS NULL OR is_archived = 0)" : "is_archived = 1") + " AND dedup_key IN (" + sub + ");");
        }
    }

    private static void applyFavoriteMutation(SQLiteDatabase db, List<MediaItem> items, boolean fav) {
        boolean hasL = hasTable(db, "local_media");
        for (MediaItem it : items) {
            ContentValues cv = new ContentValues(); cv.put("is_favorite", fav ? 1 : 0);
            updateRemoteRow(db, it, cv, cv);
            if (hasL && it.dedupKey != null && !it.dedupKey.isEmpty()) db.update("local_media", cv, "dedup_key = ?", new String[]{it.dedupKey});
        }
    }

    public static String exportToCsv(List<MediaItem> items) { return exportToCsv(items, false); }
    public static String exportToCsv(List<MediaItem> items, boolean full) { StringWriter sw = new StringWriter(); try { exportToCsv(items, full, sw); } catch (IOException ignored) {} return sw.toString(); }
    public static void exportToCsv(List<MediaItem> items, boolean full, Writer w) throws IOException {
        w.write(full ? "mediaKey,dedupKey,fileName,takenAt,width,height,durationMs,sizeBytes,takesUpSpace,spaceTakenBytes,isArchived,isFavorite,latitude,longitude,caption,thumbnailUrl\n"
                : "fileName,takenAt,width,height,durationMs,sizeBytes,isArchived,isFavorite\n");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US); sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        for (MediaItem it : items) {
            String ts = it.captureTimestamp > 0 ? sdf.format(new Date(it.captureTimestamp)) : "";
            w.write(full ? ExportSafety.csvCell(it.mediaKey) + "," + ExportSafety.csvCell(it.dedupKey) + "," + ExportSafety.csvCell(it.filename) + "," + ts + "," + it.width + "," + it.height + "," + it.duration + "," + it.sizeBytes + "," + (it.quotaBytes > 0) + "," + it.quotaBytes + "," + it.isArchived + "," + it.isFavorite + "," + it.latitude + "," + it.longitude + "," + ExportSafety.csvCell(it.caption) + "," + ExportSafety.csvCell(it.remoteUrl) + "\n"
                    : ExportSafety.csvCell(it.filename) + "," + ts + "," + it.width + "," + it.height + "," + it.duration + "," + it.sizeBytes + "," + it.isArchived + "," + it.isFavorite + "\n");
        }
        w.flush();
    }

    private static <K, V> Map<K, V> lruMap(int max) {
        return Collections.synchronizedMap(new LinkedHashMap<K, V>(32, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<K, V> e) { return size() > max; } });
    }
    public static void clearSchemaCache() { TABLE_CACHE.clear(); COL_CACHE.clear(); PAT_CACHE.clear(); }
    public static Pattern getCachedPattern(String r) {
        if (r == null || r.isEmpty()) return null;
        Pattern c = PAT_CACHE.get(r); if (c != null) return c;
        try { Pattern p = Pattern.compile(r, Pattern.CASE_INSENSITIVE); PAT_CACHE.put(r, p); return p; } catch (Throwable t) { return null; }
    }
    static boolean hasTable(SQLiteDatabase db, String tbl) {
        if (db == null || tbl == null) return false;
        String k = db.getPath() + ":" + tbl.toLowerCase(); Boolean c = TABLE_CACHE.get(k); if (c != null) return c;
        try (Cursor cur = db.rawQuery("SELECT 1 FROM sqlite_master WHERE type IN ('table','view') AND name=?", new String[]{tbl})) {
            boolean ex = cur != null && cur.moveToFirst(); TABLE_CACHE.put(k, ex); return ex;
        } catch (Throwable ignored) { return false; }
    }
    static boolean hasColumn(SQLiteDatabase db, String tbl, String col) {
        if (db == null || tbl == null || col == null) return false;
        String k = db.getPath() + ":" + tbl.toLowerCase(); Set<String> cols = COL_CACHE.get(k);
        if (cols == null) {
            cols = new HashSet<>();
            try (Cursor c = db.rawQuery("PRAGMA table_info(" + tbl + ")", null)) { while (c != null && c.moveToNext()) if (c.getString(1) != null) cols.add(c.getString(1).toLowerCase()); } catch (Throwable ignored) {}
            COL_CACHE.put(k, cols);
        }
        return cols.contains(col.toLowerCase());
    }

    public static byte[] buildCollectionProtobuf(String colKey, String title, String albumId, String gaiaId) {
        try {
            ByteArrayOutputStream f1 = new ByteArrayOutputStream(), f2i = new ByteArrayOutputStream(), f2 = new ByteArrayOutputStream(), f4s = new ByteArrayOutputStream(), f4i = new ByteArrayOutputStream(), f4 = new ByteArrayOutputStream(), out = new ByteArrayOutputStream();
            writePbStr(f1, 1, colKey); writePbStr(f2i, 5, title); writePbMsg(f2, 2, f2i.toByteArray());
            if (albumId != null && !albumId.isEmpty()) writePbStr(f4s, 3, albumId);
            if (gaiaId != null && !gaiaId.isEmpty()) writePbStr(f4s, 1, gaiaId);
            writePbStr(f4i, 1, colKey); writePbMsg(f4i, 2, f4s.toByteArray()); writePbMsg(f4, 4, f4i.toByteArray());
            out.write(f1.toByteArray()); out.write(f2.toByteArray()); out.write(f4.toByteArray());
            return out.toByteArray();
        } catch (Throwable t) { return new byte[0]; }
    }
    private static void writePbVarint(OutputStream os, long v) throws IOException { while ((v & ~0x7FL) != 0) { os.write((int) ((v & 0x7F) | 0x80)); v >>>= 7; } os.write((int) v); }
    private static void writePbStr(OutputStream os, int n, String s) throws IOException { if (s != null) writePbMsg(os, n, s.getBytes(StandardCharsets.UTF_8)); }
    private static void writePbMsg(OutputStream os, int n, byte[] b) throws IOException { if (b != null) { writePbVarint(os, (n << 3) | 2); writePbVarint(os, b.length); os.write(b); } }

    public static String resolveLocalFilePath(AccountInfo acc, String dk) {
        if (acc == null || dk == null || dk.isEmpty()) return null;
        try (SQLiteDatabase db = openDb(new File(acc.dbPath), false)) {
            if (db == null) return null;
            String col = hasTable(db, "local_media") ? firstCol(db, "local_media", "content_uri", "filepath", "_data", "file_path") : null;
            String p = col != null ? queryOneStr(db, "SELECT " + col + " FROM local_media WHERE dedup_key = ? LIMIT 1", dk, false) : null;
            if (p != null) return p;
            if (hasTable(db, "synced_folder_media_metadata")) return queryOneStr(db, "SELECT file_path FROM synced_folder_media_metadata WHERE dedup_key = ? LIMIT 1", dk, false);
        } catch (Throwable ignored) {}
        return null;
    }

    public static String resolveLocalOriginalPath(Context ctx, AccountInfo acc, MediaItem item) {
        if (ctx == null || item == null) return null;
        if (acc != null && item.dedupKey != null && !item.dedupKey.isEmpty()) {
            String direct = resolveLocalFilePath(acc, item.dedupKey);
            if (isVerifiedLocal(ctx, direct, item, 0L, 0, 0)) return direct;
        }
        long itemMs = LocalOriginalStaging.normalizeEpochMs(item.captureTimestamp);
        long minTs = itemMs > LocalOriginalStaging.CAPTURE_TOLERANCE_MS ? itemMs - LocalOriginalStaging.CAPTURE_TOLERANCE_MS : 0L;
        long maxTs = itemMs > 0L ? itemMs + LocalOriginalStaging.CAPTURE_TOLERANCE_MS : Long.MAX_VALUE;
        if (acc != null && acc.dbPath != null && item.filename != null && !item.filename.isEmpty()) {
            try (SQLiteDatabase db = openDb(new File(acc.dbPath), false)) {
                if (db != null && hasTable(db, "local_media")) {
                    String pCol = firstCol(db, "local_media", "content_uri", "filepath", "_data", "file_path"), tsCol = firstCol(db, "local_media", "capture_timestamp", "utc_timestamp");
                    if (pCol != null && tsCol != null) {
                        boolean hasFn = hasColumn(db, "local_media", "filename");
                        String sql = "SELECT " + pCol + ", " + tsCol + ", " + (hasColumn(db, "local_media", "size_bytes") ? "size_bytes" : "0") + ", "
                                + (hasColumn(db, "local_media", "width") ? "width" : "0") + ", " + (hasColumn(db, "local_media", "height") ? "height" : "0")
                                + " FROM local_media WHERE " + (hasFn ? "filename = ? AND " : "") + tsCol + " BETWEEN ? AND ?" + (hasColumn(db, "local_media", "state") ? " AND (state IS NULL OR state = 0)" : "") + " LIMIT 16";
                        String[] args = hasFn ? new String[]{item.filename, String.valueOf(minTs), String.valueOf(maxTs)} : new String[]{String.valueOf(minTs), String.valueOf(maxTs)};
                        try (Cursor c = db.rawQuery(sql, args)) {
                            while (c != null && c.moveToNext()) {
                                String p = c.getString(0);
                                if (p == null || p.isEmpty() || (!hasFn && !item.filename.equalsIgnoreCase(new File(p).getName()))) continue;
                                if ((itemMs <= 0L || LocalOriginalStaging.withinTimestampTolerance(c.getLong(1), itemMs)) && isVerifiedLocal(ctx, p, item, c.getLong(2), c.getInt(3), c.getInt(4))) return p;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (item.filename != null && !item.filename.isEmpty() && itemMs > 0L) {
            ContentResolver cr = ctx.getContentResolver();
            String[] proj = {"_id", "_size", "width", "height", "datetaken"};
            String[] args = {item.filename, String.valueOf(itemMs - LocalOriginalStaging.CAPTURE_TOLERANCE_MS), String.valueOf(itemMs + LocalOriginalStaging.CAPTURE_TOLERANCE_MS)};
            for (Uri base : new Uri[]{MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Video.Media.EXTERNAL_CONTENT_URI}) {
                try (Cursor c = cr.query(base, proj, "_display_name = ? AND datetaken BETWEEN ? AND ?", args, null)) {
                    while (c != null && c.moveToNext()) {
                        long sz = c.getLong(1); int w = c.getInt(2), h = c.getInt(3);
                        if (!LocalOriginalStaging.withinTimestampTolerance(c.getLong(4), itemMs) || !LocalOriginalStaging.matchesQuality(sz, w, h, item)) continue;
                        String uriStr = ContentUris.withAppendedId(base, c.getLong(0)).toString();
                        if (isVerifiedLocal(ctx, uriStr, item, sz, w, h)) return uriStr;
                    }
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static boolean isVerifiedLocal(Context ctx, String src, MediaItem item, long hintBytes, int w, int h) {
        if (src == null || src.isEmpty() || item == null) return false;
        if (src.startsWith("content://")) {
            try (InputStream is = ctx.getContentResolver().openInputStream(Uri.parse(src))) { if (is == null) return false; } catch (Throwable ignored) { return false; }
            return (hintBytes > 0L || item.sizeBytes <= 0L) && LocalOriginalStaging.matchesQuality(hintBytes > 0L ? hintBytes : Math.max(1L, item.sizeBytes), w, h, item);
        }
        File f = new File(src.startsWith("file://") ? src.substring(7) : src);
        if (!f.exists() || !f.isFile() || !f.canRead()) return false;
        boolean isVid = item.duration > 0L || (item.mimeType != null && item.mimeType.toLowerCase(Locale.ROOT).startsWith("video/"));
        if ((w <= 0 || h <= 0) && item.width > 0 && item.height > 0 && !isVid) try {
            BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true; BitmapFactory.decodeFile(f.getAbsolutePath(), o);
            if (o.outWidth > 0 && o.outHeight > 0) { w = o.outWidth; h = o.outHeight; }
        } catch (Throwable ignored) {}
        return LocalOriginalStaging.matchesQuality(f.length(), w, h, item);
    }

    public static LibraryCarry.MetadataSnapshot readItemMetadataSnapshot(Context ctx, int accId, String dk) {
        if (ctx == null || dk == null || dk.isEmpty()) return new LibraryCarry.MetadataSnapshot(dk, false, false, Collections.emptyList());
        boolean fav = false, arch = false; Set<String> albums = new LinkedHashSet<>();
        try (SQLiteDatabase db = openAccountDb(ctx, accId, false)) {
            if (db == null) return new LibraryCarry.MetadataSnapshot(dk, false, false, Collections.emptyList());
            for (String tbl : new String[]{"remote_media", "media"}) if (hasTable(db, tbl)) {
                try (Cursor c = db.rawQuery("SELECT " + (hasColumn(db, tbl, "is_favorite") ? "MAX(is_favorite)" : "0") + ", "
                        + (hasColumn(db, tbl, "is_archived") ? "MAX(is_archived)" : "0") + " FROM " + tbl + " WHERE dedup_key = ?", new String[]{dk})) {
                    if (c != null && c.moveToFirst()) { if (c.getInt(0) == 1) fav = true; if (c.getInt(1) == 1) arch = true; }
                }
            }
            if (hasTable(db, "remote_media") && hasColumn(db, "remote_media", "collection_id")) {
                collectStrings(db, "SELECT DISTINCT collection_id FROM remote_media WHERE dedup_key = ? AND collection_id IS NOT NULL AND collection_id != ''"
                        + (hasColumn(db, "remote_media", "trash_timestamp") ? " AND (trash_timestamp IS NULL OR trash_timestamp = 0)" : "")
                        + (hasColumn(db, "remote_media", "state") ? " AND (state IS NULL OR state = 0)" : "")
                        + (hasTable(db, "collections") ? " AND collection_id IN (SELECT collection_media_key FROM collections)" : ""), dk, albums);
            }
            if (hasTable(db, "shared_media") && hasColumn(db, "shared_media", "collection_id")) collectStrings(db, "SELECT DISTINCT collection_id FROM shared_media WHERE dedup_key = ? AND collection_id IS NOT NULL AND collection_id != ''", dk, albums);
        } catch (Throwable t) { Logger.printException(() -> "readItemMetadataSnapshot failed", t); }
        return new LibraryCarry.MetadataSnapshot(dk, fav, arch, new ArrayList<>(albums));
    }
    private static void collectStrings(SQLiteDatabase db, String sql, String arg, Set<String> out) {
        try (Cursor c = db.rawQuery(sql, new String[]{arg})) { while (c != null && c.moveToNext()) if (c.getString(0) != null && !c.getString(0).isEmpty()) out.add(c.getString(0)); } catch (Throwable ignored) {}
    }

    public static LocalCleanScanResult scanExportFolderForSafeClean(Context ctx, AccountInfo acc, boolean allowQuotaConsuming) {
        List<LocalExportFile> safe = new ArrayList<>(), blocked = new ArrayList<>();
        long safeB = 0L, blockedB = 0L; int trashCnt = 0;
        if (ctx == null || acc == null || acc.dbPath == null) return new LocalCleanScanResult(safe, blocked, 0L, 0L, 0, "Missing account database");
        File dbFile = new File(acc.dbPath);
        if (!dbFile.exists()) return new LocalCleanScanResult(safe, blocked, 0L, 0L, 0, "Photos database not found");
        List<LocalExportFile> candidates = queryExportFolderMediaStore(ctx);
        if (candidates.isEmpty()) return new LocalCleanScanResult(safe, blocked, 0L, 0L, 0, "");
        try (SQLiteDatabase db = openDb(dbFile, false)) {
            execNoop(db, "PRAGMA busy_timeout = 3000");
            if (hasTable(db, "remote_media")) trashCnt = queryCount(db, "SELECT COUNT(*) FROM remote_media WHERE state = 2 OR trash_timestamp > 0");
            Map<String, String> uriToDk = new LinkedHashMap<>(), pathToDk = new LinkedHashMap<>();
            if (hasTable(db, "local_media")) {
                boolean hasUri = hasColumn(db, "local_media", "content_uri"); String pCol = firstCol(db, "local_media", "filepath", "file_path", "_data");
                if (pCol != null) try (Cursor c = db.rawQuery("SELECT dedup_key, " + (hasUri ? "content_uri" : "''") + ", " + pCol + " FROM local_media WHERE " + pCol + " LIKE ?", new String[]{"%GooglePhotos_Export%"})) {
                    while (c != null && c.moveToNext()) {
                        String dk = c.getString(0), cu = c.getString(1), fp = c.getString(2);
                        if (dk != null && !dk.isEmpty()) { if (cu != null && !cu.isEmpty()) uriToDk.put(cu, dk); if (fp != null && !fp.isEmpty()) pathToDk.put(fp, dk); }
                    }
                } catch (Throwable ignored) {}
                if (hasUri) {
                    List<String> miss = new ArrayList<>();
                    for (LocalExportFile f : candidates) if (f.contentUri != null && !uriToDk.containsKey(f.contentUri.toString())) miss.add(f.contentUri.toString());
                    runInChunks(miss, 150, db, "SELECT dedup_key, content_uri FROM local_media WHERE content_uri IN (%s)", c -> {
                        if (c.getString(0) != null && c.getString(1) != null) uriToDk.put(c.getString(1), c.getString(0));
                    });
                }
            }
            Set<String> dkSet = new LinkedHashSet<>(); List<String> resolved = new ArrayList<>(candidates.size());
            for (LocalExportFile c : candidates) {
                String dk = c.contentUri != null ? uriToDk.get(c.contentUri.toString()) : null;
                if ((dk == null || dk.isEmpty()) && c.filePath != null && !c.filePath.isEmpty()) dk = pathToDk.get(c.filePath);
                resolved.add(dk); if (dk != null && !dk.isEmpty()) dkSet.add(dk);
            }
            Map<String, long[]> remoteMeta = new LinkedHashMap<>(); List<String> dkList = new ArrayList<>(dkSet);
            if (!dkList.isEmpty() && hasTable(db, "remote_media")) {
                String qC = hasColumn(db, "remote_media", "quota_charged_bytes") ? "quota_charged_bytes" : "0", mkC = hasColumn(db, "remote_media", "media_key") ? "media_key" : "''", trC = hasColumn(db, "remote_media", "trash_timestamp") ? "trash_timestamp" : "0";
                runInChunks(dkList, 150, db, "SELECT dedup_key, state, " + mkC + ", width, height, size_bytes, " + qC + ", " + trC + " FROM remote_media WHERE dedup_key IN (%s)", c -> {
                    String dk = c.getString(0), mk = c.getString(2); if (dk == null) return;
                    long[] cur = remoteMeta.get(dk); if (cur == null) { cur = new long[6]; remoteMeta.put(dk, cur); }
                    if (c.getInt(1) == 2 || c.getLong(7) > 0L) cur[1] = 1L;
                    else if (c.getInt(1) == 0 && mk != null && !mk.isEmpty() && !mk.startsWith("local:")) {
                        cur[0] = 1L; cur[2] = Math.max(cur[2], c.getInt(3)); cur[3] = Math.max(cur[3], c.getInt(4)); cur[4] = Math.max(cur[4], c.getLong(5)); cur[5] = Math.max(cur[5], c.getLong(6));
                    }
                });
            }
            Set<String> pending = new HashSet<>();
            if (!dkList.isEmpty() && hasTable(db, "backup_item_status") && hasColumn(db, "backup_item_status", "try_reupload_if_remote_exists")) {
                runInChunks(dkList, 150, db, "SELECT dedup_key FROM backup_item_status WHERE dedup_key IN (%s) AND try_reupload_if_remote_exists > 0", c -> { if (c.getString(0) != null) pending.add(c.getString(0)); });
            }
            for (int i = 0; i < candidates.size(); i++) {
                LocalExportFile c = candidates.get(i); String dk = resolved.get(i); long[] rm = dk != null ? remoteMeta.get(dk) : null;
                ToolkitBatchPlanner.LocalCleanVerdict v = ToolkitBatchPlanner.evaluateLocalCleanCandidate(rm != null && rm[0] == 1L, rm != null && rm[1] == 1L, dk != null && pending.contains(dk),
                        rm != null ? (int) rm[2] : 0, rm != null ? (int) rm[3] : 0, rm != null ? rm[4] : 0L, rm != null ? rm[5] : 0L, allowQuotaConsuming);
                LocalExportFile ev = new LocalExportFile(c.contentUri, c.filePath, c.displayName, c.sizeBytes, dk != null ? dk : "", v);
                if (v == ToolkitBatchPlanner.LocalCleanVerdict.SAFE_TO_DELETE) { safe.add(ev); safeB += Math.max(0L, c.sizeBytes); } else { blocked.add(ev); blockedB += Math.max(0L, c.sizeBytes); }
            }
        } catch (Throwable t) { return new LocalCleanScanResult(safe, blocked, safeB, blockedB, trashCnt, t.getMessage() != null ? t.getMessage() : "Scan failed"); }
        return new LocalCleanScanResult(safe, blocked, safeB, blockedB, trashCnt, "");
    }

    public static long getAvailableDeviceBytes() {
        for (File d : new File[]{Environment.getExternalStorageDirectory(), Environment.getDataDirectory()}) try { long a = new StatFs(d.getPath()).getAvailableBytes(); if (a > 0L) return a; } catch (Throwable ignored) {}
        return 0L;
    }

    public static long[] getExportFolderSummary(Context ctx) {
        if (ctx == null) return new long[]{0L, 0L};
        List<LocalExportFile> ms = queryExportFolderMediaStore(ctx);
        if (!ms.isEmpty()) { long bytes = 0L; for (LocalExportFile f : ms) bytes += Math.max(0L, f.sizeBytes); return new long[]{ms.size(), bytes}; }
        long cnt = 0L, bytes = 0L;
        try {
            File[] fs = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "GooglePhotos_Export").listFiles();
            if (fs != null) for (File f : fs) if (f != null && f.isFile() && !f.getName().endsWith(".part") && !f.getName().startsWith("export_failures_")) { cnt++; bytes += f.length(); }
        } catch (Throwable ignored) {}
        return new long[]{cnt, bytes};
    }

    @SuppressWarnings("deprecation")
    private static List<LocalExportFile> queryExportFolderMediaStore(Context ctx) {
        List<LocalExportFile> list = new ArrayList<>();
        try {
            String[] proj = {MediaStore.Files.FileColumns._ID, MediaStore.Files.FileColumns.DISPLAY_NAME, MediaStore.Files.FileColumns.SIZE, MediaStore.Files.FileColumns.DATA, MediaStore.Files.FileColumns.MEDIA_TYPE};
            boolean api29 = Build.VERSION.SDK_INT >= 29;
            String sel = MediaStore.Files.FileColumns.MEDIA_TYPE + " IN (1, 3) AND " + (api29 ? "(" + MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ? OR " + MediaStore.Files.FileColumns.DATA + " LIKE ?)" : MediaStore.Files.FileColumns.DATA + " LIKE ?");
            String[] args = api29 ? new String[]{"Pictures/GooglePhotos_Export%", "%/Pictures/GooglePhotos_Export/%"} : new String[]{"%/Pictures/GooglePhotos_Export/%"};
            try (Cursor c = ctx.getContentResolver().query(MediaStore.Files.getContentUri("external"), proj, sel, args, MediaStore.Files.FileColumns._ID + " DESC")) {
                while (c != null && c.moveToNext()) {
                    long id = c.getLong(0);
                    Uri base = c.getInt(4) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    list.add(new LocalExportFile(ContentUris.withAppendedId(base, id), c.getString(3) != null ? c.getString(3) : "", c.getString(1) != null ? c.getString(1) : ("file_" + id), Math.max(0L, c.getLong(2)), "", ToolkitBatchPlanner.LocalCleanVerdict.BLOCKED_NOT_BACKED_UP));
                }
            }
        } catch (Throwable ignored) {}
        return list;
    }

    public static ActionResult deleteLocalExportFiles(Context ctx, List<LocalExportFile> files) {
        if (ctx == null || files == null || files.isEmpty()) return new ActionResult(true, 0, "No verified local export files to clean");
        ContentResolver cr = ctx.getContentResolver(); int del = 0, skip = 0; long freed = 0L;
        for (LocalExportFile f : files) {
            boolean rem = false;
            try { if (f.contentUri != null && cr.delete(f.contentUri, null, null) > 0) rem = true; } catch (Throwable ignored) {}
            if (!rem && f.filePath != null && !f.filePath.isEmpty()) try { File d = new File(f.filePath); if (d.exists() && d.delete()) rem = true; } catch (Throwable ignored) {}
            if (rem) { del++; freed += Math.max(0L, f.sizeBytes); } else skip++;
        }
        return new ActionResult(del > 0 || skip == 0, del, "Cleaned " + del + " verified local file(s), freed " + formatBytes(freed) + (skip > 0 ? " (" + skip + " skipped due to storage permission)" : ""));
    }

    private static String buildPlaceholders(int count) {
        StringBuilder ph = new StringBuilder(Math.max(1, count * 2));
        for (int i = 0; i < count; i++) { if (i > 0) ph.append(','); ph.append('?'); }
        return ph.toString();
    }

    public static String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1048576) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1073741824) return String.format(Locale.US, "%.2f MB", bytes / 1048576.0);
        return String.format(Locale.US, "%.2f GB", bytes / 1073741824.0);
    }
}

package app.morphe.extension.shared.patches;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.content.SharedPreferences;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Manages timeline folder filtering:
 * 1. Hiding the DCIM/Camera roll from the main Photos tab (#89).
 * 2. Show selected (allowlist) and Hide selected (blocklist with auto-show all vs stock-default sub-option)
 *    with independently saved folder selections (#46, #106, #110).
 */
public final class PhotosTimelineFilter {
    public static boolean isPatchIncluded() { return false; }

    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_HIDE_CAMERA = "morphe_hide_camera_in_timeline";
    public static final String PREF_KEY_CUSTOM_BUCKETS = "morphe_custom_timeline_buckets";
    public static final String PREF_KEY_HIDDEN_BUCKETS = "morphe_hidden_timeline_buckets";
    public static final String PREF_KEY_EXCLUDE_MODE = "morphe_timeline_exclude_mode";
    public static final String PREF_KEY_EXCLUDE_AUTO_SHOW_ALL = "morphe_timeline_exclude_auto_show_all";

    // Known bucket ID for Camera folder: /storage/emulated/0/DCIM/Camera hash
    public static final String DEFAULT_CAMERA_BUCKET_ID = TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID;

    private static volatile Boolean cachedHideCamera = null;
    private static volatile Set<String> cachedCustomBuckets = null;
    private static volatile Set<String> cachedHiddenBuckets = null;
    private static volatile Boolean cachedExcludeMode = null;
    private static volatile Boolean cachedExcludeAutoShowAll = null;

    private PhotosTimelineFilter() {}

    public static boolean isExcludeMode() {
        Boolean cached = cachedExcludeMode;
        if (cached != null) return cached;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                boolean val = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .getBoolean(PREF_KEY_EXCLUDE_MODE, false);
                cachedExcludeMode = val;
                return val;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean isExcludeAutoShowAll() {
        Boolean cached = cachedExcludeAutoShowAll;
        if (cached != null) return cached;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                boolean val = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .getBoolean(PREF_KEY_EXCLUDE_AUTO_SHOW_ALL, true);
                cachedExcludeAutoShowAll = val;
                return val;
            }
        } catch (Throwable ignored) {}
        return true;
    }

    public static Set<String> getHiddenBucketIds() {
        Set<String> cached = cachedHiddenBuckets;
        if (cached != null) return cached;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                Set<String> set = prefs.getStringSet(PREF_KEY_HIDDEN_BUCKETS, null);
                cachedHiddenBuckets = set != null ? new HashSet<>(set) : new HashSet<>();
                return cachedHiddenBuckets;
            }
        } catch (Throwable ignored) {}
        return new HashSet<>();
    }

    public static boolean isHideCameraEnabled() {
        if (isExcludeMode()) {
            return getHiddenBucketIds().contains(DEFAULT_CAMERA_BUCKET_ID);
        }
        return !getSelectedCustomBucketIds().contains(DEFAULT_CAMERA_BUCKET_ID);
    }

    public static String getModeSummary() {
        if (isExcludeMode()) {
            int count = getHiddenBucketIds().size();
            String sub = isExcludeAutoShowAll() ? "all folders" : "stock defaults";
            if (count == 0) {
                return "Hide selected (" + sub + ") • None hidden";
            }
            return "Hide selected (" + sub + ") • " + count + (count == 1 ? " folder hidden" : " folders hidden");
        }
        int count = getSelectedCustomBucketIds().size();
        if (count == 0) {
            return "Show selected • Cloud only";
        }
        return "Show selected • " + count + (count == 1 ? " folder" : " folders");
    }

    public static void clearGridCache(Context ctx) {
        try {
            Context context = ctx != null ? ctx : Utils.getContextOrNull();
            if (context == null) return;
            String[] dbs = context.databaseList();
            if (dbs == null) return;
            String[] cacheTables = new String[] {
                    "main_grid_queried_date_headers",
                    "main_grid_query_date_headers",
                    "main_grid_date_headers",
                    "main_grid_queried_count",
                    "all_media_count",
                    "all_media_count_nd_collapsed",
                    "day_segmented_date_headers",
                    "day_segmented_date_headers_nd_collapsed",
                    "day_segmented_location_header_states",
                    "day_segmented_location_headers",
                    "month_date_headers",
                    "year_date_headers"
            };
            boolean excludeMode = isExcludeMode();
            boolean autoShowAll = isExcludeAutoShowAll();
            Set<String> activeBuckets = excludeMode ? getHiddenBucketIds() : getSelectedCustomBucketIds();

            for (String dbName : dbs) {
                if (dbName != null && dbName.startsWith("gphotos") && dbName.endsWith(".db")) {
                    SQLiteDatabase db = null;
                    try {
                        File dbFile = context.getDatabasePath(dbName);
                        if (dbFile != null && dbFile.exists()) {
                            db = SQLiteDatabase.openDatabase(
                                    dbFile.getPath(),
                                    null,
                                    SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING
                            );
                        } else {
                            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null);
                        }
                        try (Cursor c = db.rawQuery("PRAGMA busy_timeout = 3000", null)) {
                            if (c != null) c.moveToFirst();
                        } catch (Throwable ignored) {}
                        Set<String> existingTables = new HashSet<>();
                        try (Cursor tc = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)) {
                            if (tc != null) {
                                while (tc.moveToNext()) {
                                    String name = tc.getString(0);
                                    if (name != null) existingTables.add(name);
                                }
                            }
                        } catch (Throwable ignored) {}

                        // Precompute fresh date headers and total count OUTSIDE the write transaction so
                        // the write lock is only held for a few milliseconds. Rebuilding immediately prevents
                        // Photos 8.3+ from rendering an empty white wall on the first launch after restart
                        // while waiting for QDH/date-header background rebuilds.
                        List<long[]> rebuiltHeaders = null;
                        int totalItems = 0;
                        List<Integer> slotIds = new ArrayList<>();
                        if (existingTables.contains("media")
                                && existingTables.contains("local_media")
                                && existingTables.contains("remote_media")) {
                            try {
                                String headerSql = TimelineSqlRewriter.buildDateHeaderQuery(
                                        existingTables.contains("burst_media"),
                                        activeBuckets,
                                        excludeMode,
                                        autoShowAll
                                );
                                List<long[]> rows = new ArrayList<>();
                                int sum = 0;
                                try (Cursor hc = db.rawQuery(headerSql, null)) {
                                    if (hc != null) {
                                        while (hc.moveToNext()) {
                                            if (hc.isNull(0)) continue;
                                            long ts = hc.getLong(0);
                                            int cnt = hc.getInt(1);
                                            if (cnt > 0) {
                                                rows.add(new long[] { ts, cnt });
                                                sum += cnt;
                                            }
                                        }
                                    }
                                }
                                if (existingTables.contains("header_map")) {
                                    try (Cursor sc = db.rawQuery("SELECT DISTINCT slot_id FROM header_map", null)) {
                                        if (sc != null) {
                                            while (sc.moveToNext()) {
                                                if (!sc.isNull(0)) {
                                                    slotIds.add(sc.getInt(0));
                                                }
                                            }
                                        }
                                    } catch (Throwable ignored) {}
                                }
                                rebuiltHeaders = rows;
                                totalItems = sum;
                            } catch (Throwable rebuildErr) {
                                SafeLog.w("PhotosTimelineFilter", "Failed computing rebuilt date headers in " + dbName + "; falling back to cache clear", rebuildErr);
                                rebuiltHeaders = null;
                            }
                        }

                        int cleared = 0;
                        boolean txStarted = false;
                        try {
                            db.beginTransactionNonExclusive();
                            txStarted = true;
                            for (String t : cacheTables) {
                                if (!existingTables.isEmpty() && !existingTables.contains(t)) {
                                    continue;
                                }
                                try {
                                    db.execSQL("DELETE FROM " + t + ";");
                                    cleared++;
                                } catch (Throwable tErr) {
                                    String msg = tErr.getMessage();
                                    if (msg == null || !msg.contains("no such table")) {
                                        SafeLog.e("PhotosTimelineFilter", "Failed deleting cache table " + t + " in " + dbName, tErr);
                                    }
                                }
                            }

                            if (rebuiltHeaders != null) {
                                // Preserve header_map (slot_id -> grid_settings BLOB) and repopulate all
                                // date-header & count tables so HomeActivity renders the updated grid on frame 1.
                                if (existingTables.contains("day_segmented_date_headers")) {
                                    insertDateHeaders2Col(db, "day_segmented_date_headers", "start_time", "items_under_header", rebuiltHeaders);
                                }
                                if (existingTables.contains("day_segmented_date_headers_nd_collapsed")) {
                                    insertDateHeaders2Col(db, "day_segmented_date_headers_nd_collapsed", "start_time", "items_under_header", rebuiltHeaders);
                                }
                                if (existingTables.contains("main_grid_query_date_headers")) {
                                    insertDateHeaders2Col(db, "main_grid_query_date_headers", "start_time", "items_under_header", rebuiltHeaders);
                                }
                                if (existingTables.contains("main_grid_date_headers")) {
                                    insertDateHeaders2Col(db, "main_grid_date_headers", "timestamp_ms", "item_count", rebuiltHeaders);
                                }
                                if (existingTables.contains("main_grid_queried_date_headers") && !slotIds.isEmpty()) {
                                    insertQueriedDateHeaders(db, slotIds, rebuiltHeaders);
                                }
                                if (existingTables.contains("all_media_count")) {
                                    insertTotalCount(db, "all_media_count", totalItems);
                                }
                                if (existingTables.contains("all_media_count_nd_collapsed")) {
                                    insertTotalCount(db, "all_media_count_nd_collapsed", totalItems);
                                }
                                if (existingTables.contains("main_grid_queried_count")) {
                                    insertTotalCount(db, "main_grid_queried_count", totalItems);
                                }
                            } else if (existingTables.isEmpty() || existingTables.contains("header_map")) {
                                try {
                                    db.execSQL("DELETE FROM header_map;");
                                    cleared++;
                                } catch (Throwable ignored) {}
                            }

                            db.setTransactionSuccessful();
                        } finally {
                            if (txStarted) {
                                try {
                                    db.endTransaction();
                                } catch (Throwable ignored) {}
                            }
                        }

                        try (Cursor c = db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null)) {
                            if (c != null) c.moveToFirst();
                        } catch (Throwable ignored) {}
                        if (rebuiltHeaders != null) {
                            SafeLog.i("PhotosTimelineFilter", "Rebuilt grid cache in " + dbName
                                    + ": " + rebuiltHeaders.size() + " headers, " + totalItems + " items, slots=" + slotIds
                                    + " (cleared " + cleared + " tables)");
                        } else {
                            SafeLog.i("PhotosTimelineFilter", "Cleared " + cleared + " grid cache tables in " + dbName);
                        }
                    } catch (Throwable t) {
                        SafeLog.e("PhotosTimelineFilter", "Failed to clear cache in " + dbName, t);
                    } finally {
                        if (db != null) {
                            try {
                                db.close();
                            } catch (Throwable ignored) {}
                        }
                    }
                }
            }
            notifyTimelineChanged(context);
        } catch (Throwable t) {
            SafeLog.e("PhotosTimelineFilter", "Failed to clear grid cache", t);
        }
    }

    private static void insertDateHeaders2Col(
            SQLiteDatabase db,
            String table,
            String tsCol,
            String countCol,
            List<long[]> headers
    ) {
        if (headers.isEmpty()) return;
        try (SQLiteStatement stmt = db.compileStatement(
                "INSERT OR REPLACE INTO " + table + " (" + tsCol + ", " + countCol + ") VALUES (?, ?)")) {
            for (long[] row : headers) {
                stmt.clearBindings();
                stmt.bindLong(1, row[0]);
                stmt.bindLong(2, row[1]);
                stmt.executeInsert();
            }
        } catch (Throwable t) {
            SafeLog.w("PhotosTimelineFilter", "Failed repopulating " + table, t);
        }
    }

    private static void insertQueriedDateHeaders(
            SQLiteDatabase db,
            List<Integer> slotIds,
            List<long[]> headers
    ) {
        if (slotIds.isEmpty() || headers.isEmpty()) return;
        try (SQLiteStatement stmt = db.compileStatement(
                "INSERT INTO main_grid_queried_date_headers (slot_id, start_time, items_under_header) VALUES (?, ?, ?)")) {
            for (int slotId : slotIds) {
                for (long[] row : headers) {
                    stmt.clearBindings();
                    stmt.bindLong(1, slotId);
                    stmt.bindLong(2, row[0]);
                    stmt.bindLong(3, row[1]);
                    stmt.executeInsert();
                }
            }
        } catch (Throwable t) {
            SafeLog.w("PhotosTimelineFilter", "Failed repopulating main_grid_queried_date_headers", t);
        }
    }

    private static void insertTotalCount(SQLiteDatabase db, String table, int totalCount) {
        try (SQLiteStatement stmt = db.compileStatement("INSERT INTO " + table + " (count) VALUES (?)")) {
            stmt.bindLong(1, totalCount);
            stmt.executeInsert();
        } catch (Throwable t) {
            SafeLog.w("PhotosTimelineFilter", "Failed repopulating " + table, t);
        }
    }

    private static void notifyTimelineChanged(Context context) {
        try {
            Intent fireAlarm = new Intent("com.google.android.libraries.social.mediamonitor.FIRE_ALARM");
            fireAlarm.setPackage(context.getPackageName());
            context.sendBroadcast(fireAlarm);
        } catch (Throwable ignored) {}

        try {
            ContentResolver cr = context.getContentResolver();
            if (cr == null) return;
            try {
                cr.notifyChange(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null);
                cr.notifyChange(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null);
            } catch (Throwable ignored) {}

            String pkg = context.getPackageName();
            String[] authorities = new String[]{
                    pkg + ".contentprovider",
                    "com.google.android.apps.photos.contentprovider",
                    "GPhotos"
            };
            String[] paths = new String[]{"all_photos", "all_media", "media"};
            for (String auth : authorities) {
                for (String path : paths) {
                    try {
                        cr.notifyChange(Uri.parse("content://" + auth + "/" + path), null);
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void setHideCameraEnabled(Context ctx, boolean enabled) {
        if (isExcludeMode()) {
            Set<String> hidden = new HashSet<>(getHiddenBucketIds());
            if (enabled) {
                hidden.add(DEFAULT_CAMERA_BUCKET_ID);
            } else {
                hidden.remove(DEFAULT_CAMERA_BUCKET_ID);
            }
            saveTimelineConfig(ctx, true, isExcludeAutoShowAll(), getSelectedCustomBucketIds(), hidden);
            return;
        }
        Set<String> current = new HashSet<>(getSelectedCustomBucketIds());
        if (enabled) {
            current.remove(DEFAULT_CAMERA_BUCKET_ID);
        } else {
            current.add(DEFAULT_CAMERA_BUCKET_ID);
        }
        setSelectedCustomBucketIds(ctx, current);
    }

    public static Set<String> getSelectedCustomBucketIds() {
        Set<String> cached = cachedCustomBuckets;
        if (cached != null) return cached;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                if (!prefs.contains(PREF_KEY_CUSTOM_BUCKETS)) {
                    // Initial default: Camera is included unless legacy hide camera pref was set to true
                    Set<String> defaultSet = new HashSet<>();
                    boolean legacyHide = prefs.getBoolean(PREF_KEY_HIDE_CAMERA, false);
                    if (!legacyHide) {
                        defaultSet.add(DEFAULT_CAMERA_BUCKET_ID);
                    }
                    cachedCustomBuckets = defaultSet;
                    return cachedCustomBuckets;
                }
                Set<String> set = prefs.getStringSet(PREF_KEY_CUSTOM_BUCKETS, null);
                if (set != null) {
                    cachedCustomBuckets = new HashSet<>(set);
                    return cachedCustomBuckets;
                }
            }
        } catch (Throwable ignored) {}
        Set<String> fallback = new HashSet<>();
        fallback.add(DEFAULT_CAMERA_BUCKET_ID);
        return fallback;
    }

    public static void setSelectedCustomBucketIds(Context ctx, Set<String> bucketIds) {
        saveTimelineConfig(ctx, false, isExcludeAutoShowAll(), bucketIds, getHiddenBucketIds());
    }

    public static void saveTimelineConfig(
            Context ctx,
            boolean excludeMode,
            boolean excludeAutoShowAll,
            Set<String> showBuckets,
            Set<String> hideBuckets
    ) {
        Set<String> safeShow = showBuckets != null ? new HashSet<>(showBuckets) : new HashSet<>();
        Set<String> safeHide = hideBuckets != null ? new HashSet<>(hideBuckets) : new HashSet<>();
        cachedExcludeMode = excludeMode;
        cachedExcludeAutoShowAll = excludeAutoShowAll;
        cachedCustomBuckets = safeShow;
        cachedHiddenBuckets = safeHide;
        cachedHideCamera = excludeMode
                ? safeHide.contains(DEFAULT_CAMERA_BUCKET_ID)
                : !safeShow.contains(DEFAULT_CAMERA_BUCKET_ID);
        try {
            Context context = ctx != null ? ctx : Utils.getContextOrNull();
            if (context != null) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(PREF_KEY_EXCLUDE_MODE, excludeMode)
                        .putBoolean(PREF_KEY_EXCLUDE_AUTO_SHOW_ALL, excludeAutoShowAll)
                        .putStringSet(PREF_KEY_CUSTOM_BUCKETS, new HashSet<>(safeShow))
                        .putStringSet(PREF_KEY_HIDDEN_BUCKETS, new HashSet<>(safeHide))
                        .putBoolean(PREF_KEY_HIDE_CAMERA, cachedHideCamera)
                        .commit();
                clearGridCache(context);
            }
        } catch (Throwable t) {
            SafeLog.e("PhotosTimelineFilter", "Failed to save timeline folder config", t);
        }
    }

    /**
     * Checks if this query is explicitly scoped to specific folder buckets, the Camera folder,
     * specific media items (e.g. cover thumbnails for device folders via media_store_id), or memories.
     * Non-timeline queries must NEVER be filtered or suppressed by timeline rules.
     *
     * - Bucket folders: use bucket_id / local_bucket_id markers.
     * - Camera folder full-screen: uses in_primary_storage and +local_in_camera_folder markers.
     * - Folder cover thumbnails (Collections -> Camera card preview): use media_store_id / local_media_store_id.
     * - Memories carousel / stories: use memories.memory_key / FROM memories.
     */
    public static boolean isFolderQuery(String sql) {
        return TimelineSqlRewriter.isFolderQuery(sql);
    }

    /**
     * Final query rewriter called from AllMediaQuery.aH() right before return-object.
     * Intercepts all queries generated for the home feed, MainGridCollection, headers, and counts.
     */
    public static String filterTimelineSqlQuery(String sql) {
        if (sql == null || sql.isEmpty()) return sql;

        if (isFolderQuery(sql)) {
            SafeLog.i("PhotosTimelineFilter", "Skipping timeline filter for folder-specific query");
            return sql;
        }

        boolean excludeMode = isExcludeMode();
        boolean autoShowAll = isExcludeAutoShowAll();
        Set<String> activeBuckets = excludeMode ? getHiddenBucketIds() : getSelectedCustomBucketIds();
        String result = TimelineSqlRewriter.rewriteTimelineSqlQuery(sql, activeBuckets, excludeMode, autoShowAll);

        boolean changed = !result.equals(sql);
        SafeLog.i("PhotosTimelineFilter", "filterTimelineSqlQuery: modified=" + changed);
        if (changed) {
            SafeLog.i("PhotosTimelineFilter", "Original SQL: " + sql);
            SafeLog.i("PhotosTimelineFilter", "Rewritten SQL: " + result);
        }

        return result;
    }

    public static class DeviceFolder {
        public final String bucketId;
        public final String displayName;
        public final String relativePath;
        public final int itemCount;
        public final boolean isCamera;

        public DeviceFolder(String bucketId, String displayName, String relativePath, int itemCount, boolean isCamera) {
            this.bucketId = bucketId;
            this.displayName = displayName;
            this.relativePath = relativePath;
            this.itemCount = itemCount;
            this.isCamera = isCamera;
        }
    }

    public static String extractRelativePath(String fullPath) {
        if (fullPath == null || fullPath.isEmpty()) return "";
        int lastSlash = fullPath.lastIndexOf('/');
        if (lastSlash <= 0) return fullPath;
        String dir = fullPath.substring(0, lastSlash);

        if (dir.startsWith("/storage/emulated/")) {
            int nextSlash = dir.indexOf('/', "/storage/emulated/".length());
            if (nextSlash != -1 && nextSlash < dir.length() - 1) {
                return dir.substring(nextSlash + 1);
            }
        } else if (dir.startsWith("/storage/")) {
            int nextSlash = dir.indexOf('/', "/storage/".length());
            if (nextSlash != -1 && nextSlash < dir.length() - 1) {
                return "[SD Card] " + dir.substring(nextSlash + 1);
            }
        } else if (dir.startsWith("/sdcard/")) {
            return dir.substring("/sdcard/".length());
        }
        return dir;
    }

    public static boolean isTrashFolder(String relPath, String name) {
        if (name != null) {
            String lower = name.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains(".trash") || lower.contains(".trashed") || lower.equals("trash") || lower.equals("bin") || lower.equals("recycle bin") || lower.contains("lost+found")) {
                return true;
            }
        }
        if (relPath != null) {
            String lower = relPath.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains(".trash") || lower.contains(".trashed") || lower.contains("/trash") || lower.contains("lost+found")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Queries local_media and MediaStore for all device folders that currently contain images or videos.
     * Extracts relative paths to disambiguate folders with identical names under different parent directories.
     */
    public static List<DeviceFolder> getDeviceFolders(Context context) {
        Map<String, DeviceFolder> folders = new LinkedHashMap<>();

        // Always put Camera at the top
        folders.put(DEFAULT_CAMERA_BUCKET_ID, new DeviceFolder(
                DEFAULT_CAMERA_BUCKET_ID,
                "Camera",
                "DCIM/Camera",
                0,
                true
        ));

        // 1. Query local_media table in gphotos2.db (very fast, covers known media)
        try {
            String[] dbs = context.databaseList();
            if (dbs != null) {
                for (String dbName : dbs) {
                    if (dbName != null && dbName.startsWith("gphotos") && dbName.endsWith(".db")) {
                        File dbFile = context.getDatabasePath(dbName);
                        if (dbFile == null || !dbFile.exists()) continue;
                        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(
                                dbFile.getPath(),
                                null,
                                SQLiteDatabase.OPEN_READONLY
                        )) {
                            try (Cursor p = db.rawQuery("PRAGMA busy_timeout = 3000", null)) {
                                if (p != null) p.moveToFirst();
                            } catch (Throwable ignored) {}
                            try (Cursor c = db.rawQuery(
                                    "SELECT bucket_id, folder_name, filepath, COUNT(*) " +
                                    "FROM local_media WHERE (state = 0 OR state IS NULL) AND (trash_timestamp IS NULL OR trash_timestamp = 0) " +
                                    "GROUP BY bucket_id", null)) {
                                if (c != null) {
                                    while (c.moveToNext()) {
                                        String bId = c.getString(0);
                                        String fName = c.getString(1);
                                        String fPath = c.getString(2);
                                        int count = c.getInt(3);
                                        if (bId == null || bId.isEmpty()) continue;

                                        boolean isCam = DEFAULT_CAMERA_BUCKET_ID.equals(bId) ||
                                                (fName != null && "camera".equalsIgnoreCase(fName));

                                        String relPath = extractRelativePath(fPath);
                                        if (relPath.isEmpty() && isCam) relPath = "DCIM/Camera";

                                        if (!isCam && isTrashFolder(relPath, fName)) continue;

                                        String dispName = (fName != null && !fName.isEmpty()) ? fName : (isCam ? "Camera" : relPath);

                                        folders.put(bId, new DeviceFolder(bId, dispName, relPath, count, isCam));
                                    }
                                }
                            }
                        } catch (Throwable t) {
                            SafeLog.w("PhotosTimelineFilter", "Failed reading " + dbName + " for device folders", t);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            SafeLog.e("PhotosTimelineFilter", "Failed to query local_media for folders", t);
        }

        // 2. Query MediaStore to find any device folders on internal or external storage
        try {
            ContentResolver resolver = context.getContentResolver();
            Uri uri = MediaStore.Files.getContentUri("external");
            String[] projection = new String[] {
                    MediaStore.Files.FileColumns.BUCKET_ID,
                    MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                    MediaStore.Files.FileColumns.DATA
            };
            String selection = MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                    + " OR " + MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO;

            try (Cursor cursor = resolver.query(uri, projection, selection, null, null)) {
                if (cursor != null) {
                    int idCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.BUCKET_ID);
                    int nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME);
                    int dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA);

                    Map<String, Integer> msCounts = new HashMap<>();
                    Map<String, String> msPaths = new HashMap<>();
                    Map<String, String> msNames = new HashMap<>();

                    while (cursor.moveToNext()) {
                        String id = cursor.getString(idCol);
                        if (id == null || id.isEmpty()) continue;

                        int current = msCounts.containsKey(id) ? msCounts.get(id) : 0;
                        msCounts.put(id, current + 1);

                        if (!msPaths.containsKey(id) && dataCol != -1) {
                            String d = cursor.getString(dataCol);
                            if (d != null) msPaths.put(id, d);
                        }
                        if (!msNames.containsKey(id) && nameCol != -1) {
                            String n = cursor.getString(nameCol);
                            if (n != null) msNames.put(id, n);
                        }
                    }

                    for (Map.Entry<String, Integer> entry : msCounts.entrySet()) {
                        String id = entry.getKey();
                        int count = entry.getValue();
                        String fPath = msPaths.get(id);
                        String fName = msNames.get(id);

                        boolean isCam = DEFAULT_CAMERA_BUCKET_ID.equals(id) ||
                                (fName != null && "camera".equalsIgnoreCase(fName));

                        String relPath = extractRelativePath(fPath);
                        if (relPath.isEmpty() && isCam) relPath = "DCIM/Camera";

                        if (!isCam && isTrashFolder(relPath, fName)) continue;

                        String dispName = (fName != null && !fName.isEmpty()) ? fName : (isCam ? "Camera" : relPath);

                        if (folders.containsKey(id)) {
                            DeviceFolder existing = folders.get(id);
                            int finalCount = Math.max(existing.itemCount, count);
                            String finalPath = existing.relativePath.isEmpty() ? relPath : existing.relativePath;
                            folders.put(id, new DeviceFolder(id, existing.displayName, finalPath, finalCount, existing.isCamera));
                        } else {
                            folders.put(id, new DeviceFolder(id, dispName, relPath, count, isCam));
                        }
                    }
                }
            }
        } catch (Throwable t) {
            SafeLog.e("PhotosTimelineFilter", "Failed to query MediaStore device folders", t);
        }

        List<DeviceFolder> resultList = new ArrayList<>(folders.values());
        Collections.sort(resultList, (a, b) -> {
            if (a.isCamera && !b.isCamera) return -1;
            if (!a.isCamera && b.isCamera) return 1;
            int nameCmp = a.displayName.compareToIgnoreCase(b.displayName);
            if (nameCmp != 0) return nameCmp;
            return a.relativePath.compareToIgnoreCase(b.relativePath);
        });
        return resultList;
    }

    /**
     * Displays a clean M3 folder checklist dialog with Show/Hide mode switcher,
     * Hide-mode auto-show sub-option, independently saved lists, and two-line items
     * (Title + Path & Count) to disambiguate folders with identical child names (#46, #89, #110).
     */
    public static void showFolderPickerDialog(Activity activity, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        List<DeviceFolder> allFolders = getDeviceFolders(activity);

        final boolean initialExcludeMode = isExcludeMode();
        final boolean initialAutoShowAll = isExcludeAutoShowAll();
        final Set<String> initialShowSet = new HashSet<>(getSelectedCustomBucketIds());
        final Set<String> initialHideSet = new HashSet<>(getHiddenBucketIds());

        final boolean[] workingExcludeMode = new boolean[] { initialExcludeMode };
        final boolean[] workingAutoShowAll = new boolean[] { initialAutoShowAll };
        final Set<String> workingShowSet = new HashSet<>(initialShowSet);
        final Set<String> workingHideSet = new HashSet<>(initialHideSet);
        final boolean[] syncingUi = new boolean[] { false };

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        root.setPadding(padH, (int) (4 * density), padH, (int) (8 * density));

        // 1. Segmented mode switcher: Show selected | Hide selected
        LinearLayout modeBar = new LinearLayout(activity);
        modeBar.setOrientation(LinearLayout.HORIZONTAL);
        modeBar.setGravity(Gravity.CENTER_VERTICAL);
        int barPad = (int) (4 * density);
        modeBar.setPadding(barPad, barPad, barPad, barPad);
        LinearLayout.LayoutParams modeBarLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        modeBarLp.bottomMargin = (int) (10 * density);
        modeBar.setLayoutParams(modeBarLp);
        modeBar.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.card, theme.cardBorder, (int) Math.max(1, density), 14 * density));

        final TextView tabShow = new TextView(activity);
        tabShow.setText("Show selected");
        tabShow.setTextSize(13f);
        tabShow.setGravity(Gravity.CENTER);
        tabShow.setSingleLine(true);
        tabShow.setMinimumHeight((int) (40 * density));
        tabShow.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        tabShow.setClickable(true);
        tabShow.setFocusable(true);
        tabShow.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView tabHide = new TextView(activity);
        tabHide.setText("Hide selected");
        tabHide.setTextSize(13f);
        tabHide.setGravity(Gravity.CENTER);
        tabHide.setSingleLine(true);
        tabHide.setMinimumHeight((int) (40 * density));
        tabHide.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        tabHide.setClickable(true);
        tabHide.setFocusable(true);
        tabHide.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        modeBar.addView(tabShow);
        modeBar.addView(tabHide);
        root.addView(modeBar);

        // 2. Dynamic mode description
        final TextView tvDesc = new TextView(activity);
        tvDesc.setTextSize(12.5f);
        tvDesc.setTextColor(theme.textSecondary);
        tvDesc.setLineSpacing(0, 1.15f);
        root.addView(tvDesc);

        // 3. Hide-mode sub-option: Auto-show all unbacked folders (Option A) vs Stock defaults minus hidden (Option B)
        final LinearLayout subOptionCard = new LinearLayout(activity);
        subOptionCard.setOrientation(LinearLayout.HORIZONTAL);
        subOptionCard.setGravity(Gravity.CENTER_VERTICAL);
        subOptionCard.setClickable(true);
        subOptionCard.setFocusable(true);
        int subPadH = (int) (12 * density);
        int subPadV = (int) (10 * density);
        subOptionCard.setPadding(subPadH, subPadV, subPadH, subPadV);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = (int) (10 * density);
        subOptionCard.setLayoutParams(subLp);
        subOptionCard.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 14 * density));

        LinearLayout subTextCol = new LinearLayout(activity);
        subTextCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams subTextLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        subTextLp.rightMargin = (int) (10 * density);
        subTextCol.setLayoutParams(subTextLp);

        TextView tvSubTitle = new TextView(activity);
        tvSubTitle.setText("Auto-show all unbacked folders");
        tvSubTitle.setTextSize(13.5f);
        tvSubTitle.setTextColor(theme.textPrimary);
        tvSubTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        subTextCol.addView(tvSubTitle);

        final TextView tvSubHint = new TextView(activity);
        tvSubHint.setTextSize(11.5f);
        tvSubHint.setTextColor(theme.textSecondary);
        tvSubHint.setLineSpacing(0, 1.1f);
        subTextCol.addView(tvSubHint);

        final Switch swAutoShow = new Switch(activity);
        swAutoShow.setChecked(workingAutoShowAll[0]);

        subOptionCard.addView(subTextCol);
        subOptionCard.addView(swAutoShow);
        root.addView(subOptionCard);

        // 4. Live selection summary caption
        final TextView tvCount = new TextView(activity);
        tvCount.setTextSize(11.5f);
        tvCount.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.topMargin = (int) (8 * density);
        countLp.bottomMargin = (int) (4 * density);
        tvCount.setLayoutParams(countLp);
        root.addView(tvCount);

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (310 * density)));
        scroll.setVerticalScrollBarEnabled(true);

        LinearLayout listLayout = new LinearLayout(activity);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(0, (int) (4 * density), 0, (int) (8 * density));

        final List<Runnable> rowSyncs = new ArrayList<>();
        final Runnable[] updateCountRef = new Runnable[1];

        for (DeviceFolder folder : allFolders) {
            final LinearLayout item = new LinearLayout(activity);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setMinimumHeight((int) (56 * density));
            item.setClickable(true);
            item.setFocusable(true);
            int pH = (int) (12 * density);
            int pV = (int) (10 * density);
            item.setPadding(pH, pV, pH, pV);
            LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            itemLp.bottomMargin = (int) (8 * density);
            item.setLayoutParams(itemLp);

            final CheckBox cb = new CheckBox(activity);
            Runnable syncCardStyle = () -> {
                boolean checked = cb.isChecked();
                int fill;
                int stroke;
                int strokePx;
                if (checked && workingExcludeMode[0]) {
                    fill = MorpheUiPrimitives.dangerBg(theme);
                    stroke = MorpheUiPrimitives.dangerFg(theme);
                    strokePx = (int) (2 * density);
                } else if (checked) {
                    fill = theme.cardActive;
                    stroke = theme.cardBorderActive;
                    strokePx = (int) (2 * density);
                } else {
                    fill = theme.surfaceContainer;
                    stroke = theme.cardBorder;
                    strokePx = (int) Math.max(1, density);
                }
                item.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                        fill, 0x225AE3CF, stroke, strokePx, 14 * density));
            };

            Runnable syncRowFromActiveSet = () -> {
                Set<String> active = workingExcludeMode[0] ? workingHideSet : workingShowSet;
                cb.setChecked(active.contains(folder.bucketId));
                syncCardStyle.run();
            };
            rowSyncs.add(syncRowFromActiveSet);

            cb.setOnCheckedChangeListener((btn, checked) -> {
                if (syncingUi[0]) return;
                Set<String> active = workingExcludeMode[0] ? workingHideSet : workingShowSet;
                if (checked) {
                    active.add(folder.bucketId);
                } else {
                    active.remove(folder.bucketId);
                }
                syncCardStyle.run();
                if (updateCountRef[0] != null) updateCountRef[0].run();
            });

            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textColLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            textColLp.setMargins((int) (10 * density), 0, 0, 0);
            textCol.setLayoutParams(textColLp);

            TextView tvName = new TextView(activity);
            tvName.setText(folder.displayName);
            tvName.setTextSize(15f);
            tvName.setTextColor(theme.textPrimary);
            tvName.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textCol.addView(tvName);

            TextView tvSub = new TextView(activity);
            String sub = folder.relativePath;
            if (folder.isCamera) {
                sub += " • Primary camera roll";
            } else if (folder.itemCount > 0) {
                sub += " • " + folder.itemCount + (folder.itemCount == 1 ? " item" : " items");
            }
            tvSub.setText(sub);
            tvSub.setTextSize(12f);
            tvSub.setTextColor(theme.textSecondary);
            tvSub.setLineSpacing(0, 1.1f);
            textCol.addView(tvSub);

            item.addView(cb);
            item.addView(textCol);

            item.setOnClickListener(v -> cb.setChecked(!cb.isChecked()));

            listLayout.addView(item);
        }

        scroll.addView(listLayout);
        root.addView(scroll);

        Runnable updateCount = () -> {
            if (workingExcludeMode[0]) {
                int n = workingHideSet.size();
                tvCount.setText(n == 0
                        ? "No folders checked to hide"
                        : n + (n == 1 ? " folder hidden from timeline" : " folders hidden from timeline"));
                tvCount.setTextColor(n > 0 ? MorpheUiPrimitives.dangerFg(theme) : theme.textSecondary);
            } else {
                int n = workingShowSet.size();
                tvCount.setText(n == 0
                        ? "No local folders checked (cloud-only timeline)"
                        : n + (n == 1 ? " folder shown on timeline" : " folders shown on timeline"));
                tvCount.setTextColor(theme.primary);
            }
        };
        updateCountRef[0] = updateCount;

        Runnable syncModeUi = () -> {
            boolean exclude = workingExcludeMode[0];
            boolean autoAll = workingAutoShowAll[0];
            int ripple = theme.isDark ? 0x225AE3CF : 0x16006A60;

            tabShow.setTextColor(!exclude ? theme.onPrimary : theme.textSecondary);
            tabShow.setTypeface(Typeface.create("sans-serif-medium", !exclude ? Typeface.BOLD : Typeface.NORMAL));
            tabShow.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                    !exclude ? theme.primary : Color.TRANSPARENT, ripple,
                    !exclude ? theme.primary : Color.TRANSPARENT, !exclude ? (int) Math.max(1, density) : 0, 10 * density));

            tabHide.setTextColor(exclude ? theme.onPrimary : theme.textSecondary);
            tabHide.setTypeface(Typeface.create("sans-serif-medium", exclude ? Typeface.BOLD : Typeface.NORMAL));
            tabHide.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                    exclude ? theme.primary : Color.TRANSPARENT, ripple,
                    exclude ? theme.primary : Color.TRANSPARENT, exclude ? (int) Math.max(1, density) : 0, 10 * density));

            subOptionCard.setVisibility(exclude ? View.VISIBLE : View.GONE);
            if (!exclude) {
                tvDesc.setText("Only checked folders appear on your main Photos timeline (new folders stay hidden until checked). Uncheck Camera to hide your camera roll:");
            } else if (autoAll) {
                tvDesc.setText("All device folders (including newly created ones) appear on your main Photos timeline except the checked folders below:");
            } else {
                tvDesc.setText("Google Photos keeps its normal default folder visibility and hides any folders checked below:");
            }

            tvSubHint.setText(autoAll
                    ? "ON: Automatically show newly created & unbacked folders unless hidden below"
                    : "OFF: Keep stock Photos visibility and only hide checked folders below");

            syncingUi[0] = true;
            try {
                for (Runnable r : rowSyncs) {
                    r.run();
                }
            } finally {
                syncingUi[0] = false;
            }
            updateCount.run();
        };

        tabShow.setOnClickListener(v -> {
            if (workingExcludeMode[0]) {
                workingExcludeMode[0] = false;
                syncModeUi.run();
            }
        });
        tabHide.setOnClickListener(v -> {
            if (!workingExcludeMode[0]) {
                workingExcludeMode[0] = true;
                syncModeUi.run();
            }
        });
        swAutoShow.setOnCheckedChangeListener((btn, checked) -> {
            workingAutoShowAll[0] = checked;
            syncModeUi.run();
        });
        subOptionCard.setOnClickListener(v -> swAutoShow.setChecked(!swAutoShow.isChecked()));

        syncModeUi.run();

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Customize Timeline Folders",
                root,
                "Apply & Restart",
                () -> {
                    boolean changed = (workingExcludeMode[0] != initialExcludeMode)
                            || (workingAutoShowAll[0] != initialAutoShowAll)
                            || !workingShowSet.equals(initialShowSet)
                            || !workingHideSet.equals(initialHideSet);
                    if (changed) {
                        saveTimelineConfig(
                                activity,
                                workingExcludeMode[0],
                                workingAutoShowAll[0],
                                workingShowSet,
                                workingHideSet
                        );
                        Toast.makeText(activity, "Timeline folders updated! Restarting Photos...", Toast.LENGTH_SHORT).show();
                        Utils.restartApp(activity);
                    }
                }
        ).show();
    }
}

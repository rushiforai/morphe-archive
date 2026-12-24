package app.morphe.extension.shared.patches;

import android.app.Activity;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.File;
import java.util.*;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;
import static app.morphe.extension.shared.settings.MorpheUiPrimitives.*;

/** Manages timeline folder filtering (Camera hide + allowlist/blocklist modes with live QDH rebuild). */
public final class PhotosTimelineFilter {
    public static boolean isPatchIncluded() { return false; }

    public static final String PREF_KEY_HIDE_CAMERA = "morphe_hide_camera_in_timeline",
            PREF_KEY_CUSTOM_BUCKETS = "morphe_custom_timeline_buckets",
            PREF_KEY_HIDDEN_BUCKETS = "morphe_hidden_timeline_buckets",
            PREF_KEY_EXCLUDE_MODE = "morphe_timeline_exclude_mode",
            PREF_KEY_EXCLUDE_AUTO_SHOW_ALL = "morphe_timeline_exclude_auto_show_all",
            DEFAULT_CAMERA_BUCKET_ID = TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID;

    private static volatile Boolean cachedHideCamera, cachedExcludeMode, cachedExcludeAutoShowAll;
    private static volatile Set<String> cachedCustomBuckets, cachedHiddenBuckets;

    private PhotosTimelineFilter() {}

    private static boolean readBoolPref(Boolean cached, String key, boolean def, int slot) {
        if (cached != null) return cached;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                boolean v = LocalLibraryIndex.morphePrefs(ctx).getBoolean(key, def);
                if (slot == 0) cachedExcludeMode = v; else cachedExcludeAutoShowAll = v;
                return v;
            }
        } catch (Throwable ignored) {}
        return def;
    }

    public static boolean isExcludeMode() { return readBoolPref(cachedExcludeMode, PREF_KEY_EXCLUDE_MODE, false, 0); }
    public static boolean isExcludeAutoShowAll() { return readBoolPref(cachedExcludeAutoShowAll, PREF_KEY_EXCLUDE_AUTO_SHOW_ALL, true, 1); }

    public static Set<String> getHiddenBucketIds() {
        if (cachedHiddenBuckets != null) return cachedHiddenBuckets;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                Set<String> s = LocalLibraryIndex.morphePrefs(ctx).getStringSet(PREF_KEY_HIDDEN_BUCKETS, null);
                return cachedHiddenBuckets = s != null ? new HashSet<>(s) : new HashSet<>();
            }
        } catch (Throwable ignored) {}
        return new HashSet<>();
    }

    public static Set<String> getSelectedCustomBucketIds() {
        if (cachedCustomBuckets != null) return cachedCustomBuckets;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                SharedPreferences prefs = LocalLibraryIndex.morphePrefs(ctx);
                if (!prefs.contains(PREF_KEY_CUSTOM_BUCKETS)) {
                    Set<String> def = new HashSet<>();
                    if (!prefs.getBoolean(PREF_KEY_HIDE_CAMERA, false)) def.add(DEFAULT_CAMERA_BUCKET_ID);
                    return cachedCustomBuckets = def;
                }
                Set<String> set = prefs.getStringSet(PREF_KEY_CUSTOM_BUCKETS, null);
                if (set != null) return cachedCustomBuckets = new HashSet<>(set);
            }
        } catch (Throwable ignored) {}
        Set<String> fallback = new HashSet<>(); fallback.add(DEFAULT_CAMERA_BUCKET_ID);
        return fallback;
    }

    public static boolean isHideCameraEnabled() {
        return isExcludeMode() ? getHiddenBucketIds().contains(DEFAULT_CAMERA_BUCKET_ID) : !getSelectedCustomBucketIds().contains(DEFAULT_CAMERA_BUCKET_ID);
    }

    public static String getModeSummary() {
        if (isExcludeMode()) {
            int n = getHiddenBucketIds().size();
            return "Hide selected (" + (isExcludeAutoShowAll() ? "all folders" : "stock defaults") + ") • "
                    + (n == 0 ? "None hidden" : (n + (n == 1 ? " folder hidden" : " folders hidden")));
        }
        int n = getSelectedCustomBucketIds().size();
        return "Show selected • " + (n == 0 ? "Cloud only" : (n + (n == 1 ? " folder" : " folders")));
    }

    public static void setHideCameraEnabled(Context ctx, boolean enabled) {
        if (isExcludeMode()) {
            Set<String> hidden = new HashSet<>(getHiddenBucketIds());
            if (enabled) hidden.add(DEFAULT_CAMERA_BUCKET_ID); else hidden.remove(DEFAULT_CAMERA_BUCKET_ID);
            saveTimelineConfig(ctx, true, isExcludeAutoShowAll(), getSelectedCustomBucketIds(), hidden);
            return;
        }
        Set<String> cur = new HashSet<>(getSelectedCustomBucketIds());
        if (enabled) cur.remove(DEFAULT_CAMERA_BUCKET_ID); else cur.add(DEFAULT_CAMERA_BUCKET_ID);
        setSelectedCustomBucketIds(ctx, cur);
    }

    public static void setSelectedCustomBucketIds(Context ctx, Set<String> bucketIds) {
        saveTimelineConfig(ctx, false, isExcludeAutoShowAll(), bucketIds, getHiddenBucketIds());
    }

    public static void saveTimelineConfig(Context ctx, boolean excludeMode, boolean excludeAutoShowAll,
                                          Set<String> showBuckets, Set<String> hideBuckets) {
        Set<String> safeShow = showBuckets != null ? new HashSet<>(showBuckets) : new HashSet<>(),
                safeHide = hideBuckets != null ? new HashSet<>(hideBuckets) : new HashSet<>();
        cachedExcludeMode = excludeMode; cachedExcludeAutoShowAll = excludeAutoShowAll;
        cachedCustomBuckets = safeShow; cachedHiddenBuckets = safeHide;
        cachedHideCamera = excludeMode ? safeHide.contains(DEFAULT_CAMERA_BUCKET_ID) : !safeShow.contains(DEFAULT_CAMERA_BUCKET_ID);
        try {
            Context context = ctx != null ? ctx : Utils.getContextOrNull();
            if (context != null) {
                LocalLibraryIndex.morphePrefs(context).edit()
                        .putBoolean(PREF_KEY_EXCLUDE_MODE, excludeMode).putBoolean(PREF_KEY_EXCLUDE_AUTO_SHOW_ALL, excludeAutoShowAll)
                        .putStringSet(PREF_KEY_CUSTOM_BUCKETS, new HashSet<>(safeShow)).putStringSet(PREF_KEY_HIDDEN_BUCKETS, new HashSet<>(safeHide))
                        .putBoolean(PREF_KEY_HIDE_CAMERA, cachedHideCamera).commit();
                clearGridCache(context);
            }
        } catch (Throwable t) { SafeLog.e("PhotosTimelineFilter", "Failed saving timeline config", t); }
    }

    public static void clearGridCache(Context ctx) {
        try {
            Context context = ctx != null ? ctx : Utils.getContextOrNull();
            String[] dbs = context != null ? context.databaseList() : null;
            if (dbs == null) return;
            String[] cacheTables = {"main_grid_queried_date_headers", "main_grid_query_date_headers", "main_grid_date_headers",
                    "main_grid_queried_count", "all_media_count", "all_media_count_nd_collapsed", "day_segmented_date_headers",
                    "day_segmented_date_headers_nd_collapsed", "day_segmented_location_header_states",
                    "day_segmented_location_headers", "month_date_headers", "year_date_headers"};
            boolean excludeMode = isExcludeMode(), autoShowAll = isExcludeAutoShowAll();
            Set<String> activeBuckets = excludeMode ? getHiddenBucketIds() : getSelectedCustomBucketIds();

            for (String dbName : dbs) {
                if (dbName == null || !dbName.startsWith("gphotos") || !dbName.endsWith(".db")) continue;
                SQLiteDatabase db = null;
                try {
                    File dbFile = context.getDatabasePath(dbName);
                    db = (dbFile != null && dbFile.exists())
                            ? SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)
                            : context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null);
                    try (Cursor ignored = db.rawQuery("PRAGMA busy_timeout = 3000", null)) { if (ignored != null) ignored.moveToFirst(); } catch (Throwable ignored) {}
                    Set<String> tables = new HashSet<>();
                    try (Cursor tc = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)) {
                        while (tc != null && tc.moveToNext()) if (tc.getString(0) != null) tables.add(tc.getString(0));
                    } catch (Throwable ignored) {}

                    List<long[]> rebuilt = null; int totalItems = 0; List<Integer> slotIds = new ArrayList<>();
                    if (tables.contains("media") && tables.contains("local_media") && tables.contains("remote_media")) {
                        try {
                            String hSql = TimelineSqlRewriter.buildDateHeaderQuery(tables.contains("burst_media"), activeBuckets, excludeMode, autoShowAll);
                            List<long[]> rows = new ArrayList<>(); int sum = 0;
                            try (Cursor hc = db.rawQuery(hSql, null)) {
                                while (hc != null && hc.moveToNext()) if (!hc.isNull(0) && hc.getInt(1) > 0) { rows.add(new long[]{hc.getLong(0), hc.getInt(1)}); sum += hc.getInt(1); }
                            }
                            if (tables.contains("header_map")) try (Cursor sc = db.rawQuery("SELECT DISTINCT slot_id FROM header_map", null)) {
                                while (sc != null && sc.moveToNext()) if (!sc.isNull(0)) slotIds.add(sc.getInt(0));
                            } catch (Throwable ignored) {}
                            rebuilt = rows; totalItems = sum;
                        } catch (Throwable err) { SafeLog.w("PhotosTimelineFilter", "QDH precompute failed in " + dbName, err); }
                    }

                    boolean tx = false;
                    try {
                        db.beginTransactionNonExclusive(); tx = true;
                        for (String t : cacheTables) if (tables.isEmpty() || tables.contains(t)) try { db.execSQL("DELETE FROM " + t + ";"); } catch (Throwable ignored) {}
                        if (rebuilt != null) {
                            for (String t : new String[]{"day_segmented_date_headers", "day_segmented_date_headers_nd_collapsed", "main_grid_query_date_headers"}) {
                                if (tables.contains(t)) insertHeaders2Col(db, t, "start_time", "items_under_header", rebuilt);
                            }
                            if (tables.contains("main_grid_date_headers")) insertHeaders2Col(db, "main_grid_date_headers", "timestamp_ms", "item_count", rebuilt);
                            if (tables.contains("main_grid_queried_date_headers") && !slotIds.isEmpty()) insertQueriedHeaders(db, slotIds, rebuilt);
                            for (String ct : new String[]{"all_media_count", "all_media_count_nd_collapsed", "main_grid_queried_count"}) {
                                if (tables.contains(ct)) try (SQLiteStatement s = db.compileStatement("INSERT INTO " + ct + " (count) VALUES (?)")) {
                                    s.bindLong(1, totalItems); s.executeInsert();
                                } catch (Throwable ignored) {}
                            }
                        } else if (tables.isEmpty() || tables.contains("header_map")) try { db.execSQL("DELETE FROM header_map;"); } catch (Throwable ignored) {}
                        db.setTransactionSuccessful();
                    } finally { if (tx) try { db.endTransaction(); } catch (Throwable ignored) {} }
                    try (Cursor ignored = db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null)) { if (ignored != null) ignored.moveToFirst(); } catch (Throwable ignored) {}
                } catch (Throwable t) { SafeLog.e("PhotosTimelineFilter", "Failed clearing cache in " + dbName, t); }
                finally { if (db != null) try { db.close(); } catch (Throwable ignored) {} }
            }
            notifyTimelineChanged(context);
        } catch (Throwable t) { SafeLog.e("PhotosTimelineFilter", "Failed clearing grid cache", t); }
    }

    private static void insertHeaders2Col(SQLiteDatabase db, String table, String c1, String c2, List<long[]> rows) {
        if (rows.isEmpty()) return;
        try (SQLiteStatement s = db.compileStatement("INSERT OR REPLACE INTO " + table + " (" + c1 + ", " + c2 + ") VALUES (?, ?)")) {
            for (long[] r : rows) { s.clearBindings(); s.bindLong(1, r[0]); s.bindLong(2, r[1]); s.executeInsert(); }
        } catch (Throwable ignored) {}
    }

    private static void insertQueriedHeaders(SQLiteDatabase db, List<Integer> slots, List<long[]> rows) {
        if (slots.isEmpty() || rows.isEmpty()) return;
        try (SQLiteStatement s = db.compileStatement("INSERT INTO main_grid_queried_date_headers (slot_id, start_time, items_under_header) VALUES (?, ?, ?)")) {
            for (int id : slots) for (long[] r : rows) { s.clearBindings(); s.bindLong(1, id); s.bindLong(2, r[0]); s.bindLong(3, r[1]); s.executeInsert(); }
        } catch (Throwable ignored) {}
    }

    private static void notifyTimelineChanged(Context context) {
        try { context.sendBroadcast(new Intent("com.google.android.libraries.social.mediamonitor.FIRE_ALARM").setPackage(context.getPackageName())); } catch (Throwable ignored) {}
        try {
            ContentResolver cr = context.getContentResolver();
            if (cr == null) return;
            try { cr.notifyChange(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null); cr.notifyChange(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null); } catch (Throwable ignored) {}
            for (String auth : new String[]{context.getPackageName() + ".contentprovider", "com.google.android.apps.photos.contentprovider", "GPhotos"}) {
                for (String path : new String[]{"all_photos", "all_media", "media"}) try { cr.notifyChange(Uri.parse("content://" + auth + "/" + path), null); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isFolderQuery(String sql) { return TimelineSqlRewriter.isFolderQuery(sql); }

    public static String filterTimelineSqlQuery(String sql) {
        if (sql == null || sql.isEmpty() || isFolderQuery(sql)) return sql;
        boolean ex = isExcludeMode();
        return TimelineSqlRewriter.rewriteTimelineSqlQuery(sql, ex ? getHiddenBucketIds() : getSelectedCustomBucketIds(), ex, isExcludeAutoShowAll());
    }

    public static class DeviceFolder {
        public final String bucketId, displayName, relativePath;
        public final int itemCount;
        public final boolean isCamera;

        public DeviceFolder(String bucketId, String displayName, String relativePath, int itemCount, boolean isCamera) {
            this.bucketId = bucketId; this.displayName = displayName; this.relativePath = relativePath;
            this.itemCount = itemCount; this.isCamera = isCamera;
        }
    }

    public static String extractRelativePath(String fullPath) {
        if (fullPath == null || fullPath.isEmpty()) return "";
        int lastSlash = fullPath.lastIndexOf('/');
        if (lastSlash <= 0) return fullPath;
        String dir = fullPath.substring(0, lastSlash);
        if (dir.startsWith("/storage/emulated/")) { int nx = dir.indexOf('/', "/storage/emulated/".length()); if (nx != -1 && nx < dir.length() - 1) return dir.substring(nx + 1); }
        else if (dir.startsWith("/storage/")) { int nx = dir.indexOf('/', "/storage/".length()); if (nx != -1 && nx < dir.length() - 1) return "[SD Card] " + dir.substring(nx + 1); }
        else if (dir.startsWith("/sdcard/")) return dir.substring("/sdcard/".length());
        return dir;
    }

    public static boolean isTrashFolder(String relPath, String name) {
        String nl = name != null ? name.toLowerCase(Locale.ROOT) : "", rl = relPath != null ? relPath.toLowerCase(Locale.ROOT) : "";
        return nl.contains(".trash") || nl.equals("trash") || nl.equals("bin") || nl.equals("recycle bin") || nl.contains("lost+found")
                || rl.contains(".trash") || rl.contains("/trash") || rl.contains("lost+found");
    }

    private static void mergeFolder(Map<String, DeviceFolder> map, String id, String fName, String fPath, int count, boolean keepExisting) {
        if (id == null || id.isEmpty()) return;
        boolean isCam = DEFAULT_CAMERA_BUCKET_ID.equals(id) || "camera".equalsIgnoreCase(fName);
        String relPath = extractRelativePath(fPath);
        if (relPath.isEmpty() && isCam) relPath = "DCIM/Camera";
        if (!isCam && isTrashFolder(relPath, fName)) return;
        String disp = (fName != null && !fName.isEmpty()) ? fName : (isCam ? "Camera" : relPath);
        DeviceFolder ex = keepExisting ? map.get(id) : null;
        map.put(id, ex != null ? new DeviceFolder(id, ex.displayName, ex.relativePath.isEmpty() ? relPath : ex.relativePath, Math.max(ex.itemCount, count), ex.isCamera)
                : new DeviceFolder(id, disp, relPath, count, isCam));
    }

    public static List<DeviceFolder> getDeviceFolders(Context context) {
        Map<String, DeviceFolder> folders = new LinkedHashMap<>();
        folders.put(DEFAULT_CAMERA_BUCKET_ID, new DeviceFolder(DEFAULT_CAMERA_BUCKET_ID, "Camera", "DCIM/Camera", 0, true));
        try {
            for (File dbFile : LocalLibraryIndex.findPhotosDatabases(context)) {
                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
                    try (Cursor ignored = db.rawQuery("PRAGMA busy_timeout = 3000", null)) { if (ignored != null) ignored.moveToFirst(); } catch (Throwable ignored) {}
                    try (Cursor c = db.rawQuery("SELECT bucket_id, folder_name, filepath, COUNT(*) FROM local_media WHERE (state = 0 OR state IS NULL) AND (trash_timestamp IS NULL OR trash_timestamp = 0) GROUP BY bucket_id", null)) {
                        while (c != null && c.moveToNext()) mergeFolder(folders, c.getString(0), c.getString(1), c.getString(2), c.getInt(3), false);
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}

        try {
            String[] proj = {MediaStore.Files.FileColumns.BUCKET_ID, MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME, MediaStore.Files.FileColumns.DATA};
            String sel = MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                    + " OR " + MediaStore.Files.FileColumns.MEDIA_TYPE + "=" + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO;
            try (Cursor cursor = context.getContentResolver().query(MediaStore.Files.getContentUri("external"), proj, sel, null, null)) {
                if (cursor != null) {
                    int idCol = cursor.getColumnIndex(proj[0]), nameCol = cursor.getColumnIndex(proj[1]), dataCol = cursor.getColumnIndex(proj[2]);
                    Map<String, Integer> counts = new HashMap<>(); Map<String, String> paths = new HashMap<>(), names = new HashMap<>();
                    while (cursor.moveToNext()) {
                        String id = cursor.getString(idCol); if (id == null || id.isEmpty()) continue;
                        Integer c = counts.get(id); counts.put(id, (c != null ? c : 0) + 1);
                        if (!paths.containsKey(id) && dataCol != -1 && cursor.getString(dataCol) != null) paths.put(id, cursor.getString(dataCol));
                        if (!names.containsKey(id) && nameCol != -1 && cursor.getString(nameCol) != null) names.put(id, cursor.getString(nameCol));
                    }
                    for (Map.Entry<String, Integer> e : counts.entrySet()) mergeFolder(folders, e.getKey(), names.get(e.getKey()), paths.get(e.getKey()), e.getValue(), true);
                }
            }
        } catch (Throwable ignored) {}

        List<DeviceFolder> res = new ArrayList<>(folders.values());
        Collections.sort(res, (a, b) -> a.isCamera != b.isCamera ? (a.isCamera ? -1 : 1)
                : (!a.displayName.equalsIgnoreCase(b.displayName) ? a.displayName.compareToIgnoreCase(b.displayName) : a.relativePath.compareToIgnoreCase(b.relativePath)));
        return res;
    }

    public static void showFolderPickerDialog(Activity activity, Theme theme) {
        float d = activity.getResources().getDisplayMetrics().density;
        List<DeviceFolder> allFolders = getDeviceFolders(activity);
        boolean initEx = isExcludeMode(), initAuto = isExcludeAutoShowAll();
        Set<String> initShow = new HashSet<>(getSelectedCustomBucketIds()), initHide = new HashSet<>(getHiddenBucketIds());
        boolean[] workEx = {initEx}, workAuto = {initAuto}, syncing = {false};
        Set<String> workShow = new HashSet<>(initShow), workHide = new HashSet<>(initHide);

        LinearLayout root = pad(col(activity, lp(MATCH, WRAP)), d, 18, 4, 18, 8);
        LinearLayout modeBar = pad(row(activity, Gravity.CENTER_VERTICAL, margins(d, 0, 0, 0, 10)), d, 4, 4, 4, 4);
        modeBar.setBackground(outlinedDrawable(theme.card, theme.cardBorder, (int) Math.max(1, d), 14 * d));
        TextView tabShow = makeTab(activity, d, "Show selected"), tabHide = makeTab(activity, d, "Hide selected");
        modeBar.addView(tabShow); modeBar.addView(tabHide); root.addView(modeBar);

        TextView tvDesc = tv(activity, "", 12.5f, theme.textSecondary);
        tvDesc.setLineSpacing(0, 1.15f); root.addView(tvDesc);

        LinearLayout subCard = pad(row(activity, Gravity.CENTER_VERTICAL, margins(d, 0, 10, 0, 0)), d, 12, 10, 12, 10);
        int ripple = theme.isDark ? 0x225AE3CF : 0x16006A60;
        subCard.setBackground(ripplePillDrawable(theme.surfaceContainer, ripple, theme.cardBorder, (int) Math.max(1, d), 14 * d));
        LinearLayout subTextCol = col(activity, lp(0, WRAP, 1f));
        subTextCol.addView(mediumTv(activity, "Auto-show all unbacked folders", 13.5f, theme.textPrimary));
        TextView tvSubHint = tv(activity, "", 11.5f, theme.textSecondary); tvSubHint.setLineSpacing(0, 1.1f);
        subTextCol.addView(tvSubHint);
        Switch swAuto = new Switch(activity); swAuto.setChecked(workAuto[0]);
        subCard.addView(subTextCol); subCard.addView(swAuto); root.addView(subCard);

        TextView tvCount = mediumTv(activity, "", 11.5f, theme.primary);
        tvCount.setLayoutParams(margins(d, 0, 8, 0, 4));
        root.addView(tvCount);

        ScrollView scroll = new ScrollView(activity); scroll.setLayoutParams(lp(MATCH, (int) (310 * d)));
        LinearLayout listLayout = pad(col(activity, lp(MATCH, WRAP)), d, 0, 4, 0, 8);
        List<Runnable> rowSyncs = new ArrayList<>();
        Runnable updateCount = () -> {
            int n = (workEx[0] ? workHide : workShow).size();
            tvCount.setText(workEx[0] ? (n == 0 ? "No folders checked to hide" : n + (n == 1 ? " folder hidden from timeline" : " folders hidden from timeline"))
                    : (n == 0 ? "No local folders checked (cloud-only timeline)" : n + (n == 1 ? " folder shown on timeline" : " folders shown on timeline")));
            tvCount.setTextColor(workEx[0] ? (n > 0 ? dangerFg(theme) : theme.textSecondary) : theme.primary);
        };

        for (DeviceFolder folder : allFolders) {
            LinearLayout item = pad(row(activity, Gravity.CENTER_VERTICAL, margins(d, 0, 0, 0, 8)), d, 12, 10, 12, 10);
            item.setMinimumHeight((int) (56 * d));
            CheckBox cb = new CheckBox(activity);
            Runnable syncStyle = () -> {
                boolean ch = cb.isChecked();
                int fill = ch ? (workEx[0] ? dangerBg(theme) : theme.cardActive) : theme.surfaceContainer,
                        stroke = ch ? (workEx[0] ? dangerFg(theme) : theme.cardBorderActive) : theme.cardBorder;
                item.setBackground(ripplePillDrawable(fill, ripple, stroke, (int) (ch ? 2 * d : Math.max(1, d)), 14 * d));
            };
            rowSyncs.add(() -> { cb.setChecked((workEx[0] ? workHide : workShow).contains(folder.bucketId)); syncStyle.run(); });
            cb.setOnCheckedChangeListener((b, ch) -> {
                if (syncing[0]) return;
                Set<String> active = workEx[0] ? workHide : workShow;
                if (ch) active.add(folder.bucketId); else active.remove(folder.bucketId);
                syncStyle.run(); updateCount.run();
            });
            LinearLayout tc = col(activity, margins(lp(0, WRAP, 1f), (int) (10 * d), 0, 0, 0));
            tc.addView(mediumTv(activity, folder.displayName, 15f, theme.textPrimary));
            String sub = folder.relativePath + (folder.isCamera ? " • Primary camera roll"
                    : (folder.itemCount > 0 ? (" • " + folder.itemCount + (folder.itemCount == 1 ? " item" : " items")) : ""));
            TextView tvSub = tv(activity, sub, 12f, theme.textSecondary); tvSub.setLineSpacing(0, 1.1f);
            tc.addView(tvSub);
            item.addView(cb); item.addView(tc);
            clickable(item, () -> cb.setChecked(!cb.isChecked()));
            listLayout.addView(item);
        }
        scroll.addView(listLayout); root.addView(scroll);

        Runnable syncMode = () -> {
            boolean ex = workEx[0], autoAll = workAuto[0];
            styleTab(tabShow, !ex, d, ripple, theme); styleTab(tabHide, ex, d, ripple, theme);
            subCard.setVisibility(ex ? View.VISIBLE : View.GONE);
            tvDesc.setText(!ex ? "Only checked folders appear on your main Photos timeline (new folders stay hidden until checked). Uncheck Camera to hide your camera roll:"
                    : (autoAll ? "All device folders (including newly created ones) appear on your main Photos timeline except the checked folders below:"
                            : "Google Photos keeps its normal default folder visibility and hides any folders checked below:"));
            tvSubHint.setText(autoAll ? "ON: Automatically show newly created & unbacked folders unless hidden below"
                    : "OFF: Keep stock Photos visibility and only hide checked folders below");
            syncing[0] = true; try { for (Runnable r : rowSyncs) r.run(); } finally { syncing[0] = false; }
            updateCount.run();
        };

        tabShow.setOnClickListener(v -> { if (workEx[0]) { workEx[0] = false; syncMode.run(); } });
        tabHide.setOnClickListener(v -> { if (!workEx[0]) { workEx[0] = true; syncMode.run(); } });
        swAuto.setOnCheckedChangeListener((b, ch) -> { workAuto[0] = ch; syncMode.run(); });
        subCard.setOnClickListener(v -> swAuto.setChecked(!swAuto.isChecked()));
        syncMode.run();

        createM3ActionDialog(activity, "Customize Timeline Folders", root, "Apply & Restart", () -> {
            if (workEx[0] != initEx || workAuto[0] != initAuto || !workShow.equals(initShow) || !workHide.equals(initHide)) {
                saveTimelineConfig(activity, workEx[0], workAuto[0], workShow, workHide);
                toast(activity, "Timeline folders updated! Restarting Photos...");
                Utils.restartApp(activity);
            }
        }).show();
    }

    private static TextView makeTab(Activity a, float d, String label) {
        TextView t = pad(tv(a, label, 13f, 0), d, 10, 8, 10, 8);
        t.setGravity(Gravity.CENTER); singleLine(t); t.setMinimumHeight((int) (40 * d));
        clickable(t, null); t.setLayoutParams(lp(0, WRAP, 1f));
        return t;
    }

    private static void styleTab(TextView tab, boolean sel, float d, int ripple, Theme th) {
        tab.setTextColor(sel ? th.onPrimary : th.textSecondary);
        tab.setTypeface(Typeface.create("sans-serif-medium", sel ? Typeface.BOLD : Typeface.NORMAL));
        tab.setBackground(ripplePillDrawable(sel ? th.primary : Color.TRANSPARENT, ripple, sel ? th.primary : Color.TRANSPARENT, sel ? (int) Math.max(1, d) : 0, 10 * d));
    }
}

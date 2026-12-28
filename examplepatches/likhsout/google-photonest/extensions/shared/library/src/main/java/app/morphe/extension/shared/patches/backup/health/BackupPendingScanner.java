package app.morphe.extension.shared.patches.backup.health;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.patches.toolkit.StorageScanner;

/**
 * Read-only scan of the active account's Photos database for local items with no cloud copy.
 * Opens the database {@code OPEN_READONLY}, writes nothing, and only runs when the user opens
 * the "Not backed up" screen with Backup Health switched on.
 */
public final class BackupPendingScanner {

    /** Rows listed on screen; the total count is always reported separately. */
    public static final int MAX_LISTED = 300;
    private static final int STATUS_CHUNK = 150;
    private static final int MAX_PROBED = 60;

    private BackupPendingScanner() {}

    public static final class Result {
        public final List<BackupPendingPlanner.Item> items = new ArrayList<>();
        public int totalNotBackedUp;
        /** Items in the local library (not trashed), for the history's "N of M". */
        public int localTotal;
        public int accountId = -1;
        public String error = "";
        /** One line per DCIM subfolder other than Camera: how many of its items Photos has flagged as camera items. */
        public String dcimFolderCheck = "";
    }

    public static Result scan(Context context) {
        Result result = new Result();
        if (context == null || !BackupHealth.isEnabled(context)) {
            result.error = "Backup Health is off";
            return result;
        }
        StorageScanner.AccountInfo account;
        try {
            account = StorageScanner.getActiveAccount(context);
        } catch (Throwable t) {
            result.error = "Could not find the signed-in account";
            return result;
        }
        if (account == null || account.dbPath == null) {
            result.error = "No Photos library database found yet";
            return result;
        }
        result.accountId = account.accountId;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(account.dbPath, null, SQLiteDatabase.OPEN_READONLY)) {
            Set<String> local = columns(db, "local_media"), remote = columns(db, "remote_media");
            if (!local.contains("dedup_key") || !remote.contains("dedup_key")) {
                result.error = "This Google Photos version stores its library differently; the list is unavailable";
                return result;
            }
            String where = activeLocal(local) + " AND " + noCloudCopy(db, remote);
            try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM local_media lm WHERE " + where, null)) {
                if (c != null && c.moveToFirst()) result.totalNotBackedUp = c.getInt(0);
            }
            try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM local_media lm WHERE " + activeLocal(local), null)) {
                if (c != null && c.moveToFirst()) result.localTotal = c.getInt(0);
            } catch (Throwable ignored) {}

            String pathCol = first(local, "filepath", "_data", "file_path");
            String timeCol = first(local, "capture_timestamp", "utc_timestamp", "timestamp");
            String mimeCol = first(local, "mime_type", "content_type");
            String uriCol = first(local, "content_uri");
            String sql = "SELECT lm.dedup_key, "
                    + (local.contains("filename") ? "lm.filename" : "NULL") + ", "
                    + (pathCol != null ? "lm." + pathCol : "NULL") + ", "
                    + (local.contains("size_bytes") ? "COALESCE(lm.size_bytes, 0)" : "0") + ", "
                    + (timeCol != null ? "COALESCE(lm." + timeCol + ", 0)" : "0") + ", "
                    + (local.contains("folder_name") ? "lm.folder_name" : "NULL") + ", "
                    + (local.contains("in_camera_folder") ? "COALESCE(lm.in_camera_folder, 0)" : "1") + ", "
                    + (mimeCol != null ? "lm." + mimeCol : "NULL") + ", "
                    + (uriCol != null ? "lm." + uriCol : "NULL")
                    + " FROM local_media lm WHERE " + where
                    + (timeCol != null ? " ORDER BY lm." + timeCol + " DESC" : "")
                    + " LIMIT " + MAX_LISTED;

            List<Object[]> rows = new ArrayList<>();
            List<String> keys = new ArrayList<>();
            try (Cursor c = db.rawQuery(sql, null)) {
                while (c != null && c.moveToNext()) {
                    String key = c.getString(0), path = c.isNull(2) ? null : c.getString(2);
                    String name = c.isNull(1) ? null : c.getString(1);
                    if ((name == null || name.isEmpty()) && path != null) name = new File(path).getName();
                    String folder = c.isNull(5) ? null : c.getString(5);
                    if ((folder == null || folder.isEmpty()) && path != null) {
                        File parent = new File(path).getParentFile();
                        folder = parent != null ? parent.getName() : "";
                    }
                    boolean exists = path == null || !path.startsWith("/") || new File(path).exists();
                    rows.add(new Object[]{key, name, folder, c.getLong(3), c.getLong(4), c.getInt(6) != 0,
                            BackupPendingPlanner.isVideoName(name, c.isNull(7) ? null : c.getString(7)), exists,
                            path, c.isNull(8) ? null : c.getString(8)});
                    keys.add(key);
                }
            }

            result.dcimFolderCheck = dcimFolderCheck(db, local, pathCol);
            Map<String, String> status = queueStatus(db, keys);
            // The status table keeps a row for finished items too; the real queue is backup_queue.
            Set<String> queued = queuedKeys(db, keys);
            Map<String, Integer> cloudMatch = cloudNameMatches(db, remote, rows, "capture_timestamp".equals(timeCol));
            for (Object[] r : rows) {
                String key = (String) r[0];
                Integer match = cloudMatch.get(key);
                result.items.add(new BackupPendingPlanner.Item(key, (String) r[1], (String) r[2], (Long) r[3], (Long) r[4],
                        (Boolean) r[5], (Boolean) r[6], (Boolean) r[7],
                        queued != null ? queued.contains(key) : status.containsKey(key), status.get(key),
                        (String) r[8], (String) r[9], match != null ? match : BackupPendingPlanner.CLOUD_MATCH_NONE));
            }
        } catch (Throwable t) {
            result.error = "Scan failed: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
        }
        return result;
    }

    /** A local row that is live: not removed and not in the trash. */
    private static String activeLocal(Set<String> local) {
        return (local.contains("state") ? "(lm.state = 0 OR lm.state IS NULL)" : "1=1")
                + (local.contains("trash_timestamp") ? " AND (lm.trash_timestamp IS NULL OR lm.trash_timestamp = 0)" : "");
    }

    /** The one definition of "this local row has no cloud copy", shared by the list and the history check. */
    private static String noCloudCopy(SQLiteDatabase db, Set<String> remote) {
        String where = "lm.dedup_key IS NOT NULL AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = lm.dedup_key"
                + (remote.contains("state") ? " AND rm.state = 0" : "")
                + and(realKey(remote, "rm."))
                + ")";
        // Photos records the cloud key of everything this device has uploaded in its own status
        // table. Such an item is backed up even when its remote row is filed under another key
        // (seen with large videos), so it must not be listed here.
        Set<String> statusCols = columns(db, "backup_item_status");
        if (statusCols.contains("dedup_key") && statusCols.contains("media_key_on_upload")) {
            where += " AND NOT EXISTS (SELECT 1 FROM backup_item_status bs WHERE bs.dedup_key = lm.dedup_key"
                    + " AND bs.media_key_on_upload IS NOT NULL AND bs.media_key_on_upload != ''"
                    + (statusCols.contains("try_reupload_if_remote_exists") ? " AND bs.try_reupload_if_remote_exists = 0" : "")
                    + ")";
        }
        return where;
    }

    /**
     * For the items of an earlier retry: {still on the device, of those still without a cloud
     * copy}, or null when that cannot be read. Read-only, and refused while Backup Health is off.
     */
    public static int[] checkKeys(Context context, List<String> keys) {
        if (context == null || keys == null || keys.isEmpty() || !BackupHealth.isEnabled(context)) return null;
        try {
            StorageScanner.AccountInfo account = StorageScanner.getActiveAccount(context);
            if (account == null || account.dbPath == null) return null;
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(account.dbPath, null, SQLiteDatabase.OPEN_READONLY)) {
                Set<String> local = columns(db, "local_media"), remote = columns(db, "remote_media");
                if (!local.contains("dedup_key") || !remote.contains("dedup_key")) return null;
                String pending = noCloudCopy(db, remote);
                int present = 0, stillPending = 0;
                for (int i = 0; i < keys.size(); i += STATUS_CHUNK) {
                    String[] chunk = keys.subList(i, Math.min(i + STATUS_CHUNK, keys.size())).toArray(new String[0]);
                    String in = "lm.dedup_key IN (" + marks(chunk.length) + ") AND " + activeLocal(local);
                    try (Cursor c = db.rawQuery("SELECT COUNT(DISTINCT lm.dedup_key) FROM local_media lm WHERE " + in, chunk)) {
                        if (c != null && c.moveToFirst()) present += c.getInt(0);
                    }
                    try (Cursor c = db.rawQuery("SELECT COUNT(DISTINCT lm.dedup_key) FROM local_media lm WHERE " + in + " AND " + pending, chunk)) {
                        if (c != null && c.moveToFirst()) stillPending += c.getInt(0);
                    }
                }
                return new int[]{present, stillPending};
            }
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Report-only detail: for up to {@link #MAX_PROBED} items, camera and queued ones first, adds
     * what the remote, merged and queue tables say about the same key (counts and flags only), so
     * a wrong "not backed up" can be explained. Runs when the user asks for the report, never when
     * the list opens. Read-only; returns the list unchanged when Backup Health is off or the
     * database cannot be read.
     */
    public static List<BackupPendingPlanner.Item> withProbe(Context context, List<BackupPendingPlanner.Item> items) {
        if (context == null || items == null || items.isEmpty() || !BackupHealth.isEnabled(context)) return items;
        // Items Photos treats as its own to upload come first; the rest of the budget goes to the newest others.
        List<BackupPendingPlanner.Item> picked = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            for (BackupPendingPlanner.Item it : items) {
                if (picked.size() >= MAX_PROBED) break;
                if ((it.inCameraFolder || it.hasQueueRow) == (pass == 0)) picked.add(it);
            }
        }
        if (picked.isEmpty()) return items;
        try {
            StorageScanner.AccountInfo account = StorageScanner.getActiveAccount(context);
            if (account == null || account.dbPath == null) return items;
            Map<String, String> extra;
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(account.dbPath, null, SQLiteDatabase.OPEN_READONLY)) {
                extra = probe(db, picked);
            }
            List<BackupPendingPlanner.Item> out = new ArrayList<>(items.size());
            for (BackupPendingPlanner.Item it : items) {
                String add = extra.get(it.dedupKey);
                if (add == null) { out.add(it); continue; }
                out.add(new BackupPendingPlanner.Item(it.dedupKey, it.filename, it.folder, it.sizeBytes, it.captureTimeMs,
                        it.inCameraFolder, it.isVideo, it.fileExists, it.hasQueueRow,
                        it.statusDetail.isEmpty() ? add : it.statusDetail + "; " + add, it.localPath, it.contentUri, it.cloudMatch));
            }
            return out;
        } catch (Throwable t) {
            return items;
        }
    }

    /**
     * Listed items whose name (and, when comparable, capture time) matches a real cloud item filed
     * under a different key: rows with a server key that are not trashed. filename has no index, so
     * this is one read-only pass over remote_media for every listed name at once.
     */
    private static Map<String, Integer> cloudNameMatches(SQLiteDatabase db, Set<String> remote, List<Object[]> rows, boolean timeComparable) {
        Map<String, Integer> out = new HashMap<>();
        String real = realKey(remote, "");
        if (rows.isEmpty() || !remote.contains("filename") || real.isEmpty()) return out;
        boolean rTime = timeComparable && remote.contains("capture_timestamp");
        Set<String> nameSet = new HashSet<>();
        for (Object[] r : rows) if (r[1] != null && !((String) r[1]).isEmpty()) nameSet.add((String) r[1]);
        if (nameSet.isEmpty()) return out;
        String[] names = nameSet.toArray(new String[0]);
        Set<String> byName = new HashSet<>(), byNameTime = new HashSet<>();
        try (Cursor c = db.rawQuery("SELECT filename, " + (rTime ? "capture_timestamp" : "NULL") + " FROM remote_media"
                + " WHERE filename IN (" + marks(names.length) + ")" + and(real)
                + (remote.contains("state") ? " AND state = 0" : "") + " GROUP BY 1, 2", names)) {
            while (c != null && c.moveToNext()) {
                String name = c.getString(0);
                byName.add(name);
                if (rTime && !c.isNull(1)) byNameTime.add(name + '\n' + c.getLong(1));
            }
        } catch (Throwable t) { return out; }
        for (Object[] r : rows) {
            String name = (String) r[1];
            if (name == null || !byName.contains(name)) continue;
            long time = (Long) r[4];
            out.put((String) r[0], rTime && time != 0L && byNameTime.contains(name + '\n' + time)
                    ? BackupPendingPlanner.CLOUD_MATCH_NAME_AND_TIME : BackupPendingPlanner.CLOUD_MATCH_NAME);
        }
        return out;
    }

    private static String realKey(Set<String> remote, String alias) {
        return BackupPendingPlanner.realCloudKeySql(alias, remote.contains("media_key"), remote.contains("remote_media_key"));
    }

    private static String and(String condition) { return condition.isEmpty() ? "" : " AND " + condition; }

    /** One grouped query per table for all picked keys, instead of a dozen queries per item. */
    private static Map<String, String> probe(SQLiteDatabase db, List<BackupPendingPlanner.Item> picked) {
        Set<String> keySet = new HashSet<>(), nameSet = new HashSet<>();
        for (BackupPendingPlanner.Item it : picked) { keySet.add(it.dedupKey); nameSet.add(it.filename); }
        String[] keys = keySet.toArray(new String[0]), names = nameSet.toArray(new String[0]);
        String inKeys = " WHERE dedup_key IN (" + marks(keys.length) + ")";
        String byKey = " GROUP BY dedup_key";

        Set<String> remote = columns(db, "remote_media"), media = columns(db, "media"),
                st = columns(db, "backup_item_status"), q = columns(db, "backup_queue");
        boolean rState = remote.contains("state"), rMediaKey = remote.contains("media_key");
        String realKey = realKey(remote, "");
        boolean rName = remote.contains("filename"), rTime = rName && remote.contains("capture_timestamp");
        boolean mediaKey = media.contains("dedup_key"), mediaCloud = media.contains("canonical_media_key");
        boolean uploaded = st.contains("dedup_key") && st.contains("media_key_on_upload");
        boolean queue = q.contains("dedup_key"), designation = q.contains("designation");
        boolean requests = columns(db, "upload_requests").contains("dedup_key");

        Map<String, String[]> remoteRows = grouped(db, "SELECT dedup_key, COUNT(*), "
                + (rState ? "GROUP_CONCAT(state)" : "NULL") + ", "
                + (rMediaKey ? "SUM(CASE WHEN media_key LIKE 'local:%' THEN 1 ELSE 0 END)" : "NULL") + ", "
                + (realKey.isEmpty() ? "NULL" : "SUM(CASE WHEN " + realKey + " THEN 1 ELSE 0 END)")
                + " FROM remote_media" + inKeys + byKey, keys, 4);
        // filename has no index, so this is one pass over remote_media for every name at once.
        Map<String, Long> sameName = null, sameNameTime = null;
        if (rName) {
            sameName = new HashMap<>();
            if (rTime) sameNameTime = new HashMap<>();
            try (Cursor c = db.rawQuery("SELECT filename, " + (rTime ? "capture_timestamp" : "NULL") + ", COUNT(*) FROM remote_media"
                    + " WHERE filename IN (" + marks(names.length) + ") GROUP BY 1, 2", names)) {
                while (c != null && c.moveToNext()) {
                    String name = c.getString(0);
                    long n = c.getLong(2);
                    Long sum = sameName.get(name);
                    sameName.put(name, (sum != null ? sum : 0L) + n);
                    if (rTime && !c.isNull(1)) sameNameTime.put(name + '\n' + c.getLong(1), n);
                }
            } catch (Throwable t) { sameName = null; sameNameTime = null; rName = false; rTime = false; }
        }
        Map<String, String[]> mediaRows = !mediaKey ? null : grouped(db, "SELECT dedup_key, COUNT(*), "
                + (mediaCloud ? "SUM(CASE WHEN canonical_media_key IS NOT NULL AND canonical_media_key != '' THEN 1 ELSE 0 END)" : "NULL")
                + " FROM media" + inKeys + byKey, keys, 2);
        Map<String, String[]> uploadedRows = !uploaded ? null : grouped(db, "SELECT dedup_key, COUNT(*) FROM backup_item_status" + inKeys
                + " AND media_key_on_upload IS NOT NULL AND media_key_on_upload != ''" + byKey, keys, 1);
        Map<String, String[]> queueRows = !queue ? null : grouped(db, "SELECT dedup_key, COUNT(*), "
                + (designation ? "GROUP_CONCAT(designation)" : "NULL") + " FROM backup_queue" + inKeys + byKey, keys, 2);
        Map<String, String[]> requestRows = !requests ? null : grouped(db,
                "SELECT dedup_key, COUNT(*) FROM upload_requests" + inKeys + byKey, keys, 1);

        Map<String, String> out = new HashMap<>();
        for (BackupPendingPlanner.Item it : picked) {
            String key = it.dedupKey;
            StringBuilder sb = new StringBuilder();
            sb.append("remote_rows=").append(cell(remoteRows, key, 0, "0"));
            if (rState) sb.append(" remote_states=").append(cell(remoteRows, key, 1, "-"));
            if (rMediaKey) sb.append(" remote_local_keys=").append(cell(remoteRows, key, 2, "0"));
            if (!realKey.isEmpty()) sb.append(" remote_server_keys=").append(cell(remoteRows, key, 3, "0"));
            if (rTime) {
                Long n = sameNameTime.get(it.filename + '\n' + it.captureTimeMs);
                sb.append(" remote_same_name_time=").append(n != null ? n : 0L);
            }
            if (rName) {
                Long n = sameName.get(it.filename);
                sb.append(" remote_same_name=").append(n != null ? n : 0L);
            }
            if (mediaKey) {
                sb.append(" media_rows=").append(cell(mediaRows, key, 0, "0"));
                if (mediaCloud) sb.append(" media_has_cloud_key=").append(cell(mediaRows, key, 1, "0"));
            }
            if (uploaded) sb.append(" uploaded_key_set=").append(cell(uploadedRows, key, 0, "0"));
            if (queue) {
                sb.append(" queue_rows=").append(cell(queueRows, key, 0, "0"));
                if (designation) sb.append(" queue_designation=").append(cell(queueRows, key, 1, "-"));
            }
            if (requests) sb.append(" upload_requests=").append(cell(requestRows, key, 0, "0"));
            out.put(key, sb.toString());
        }
        return out;
    }

    /** Rows of a {@code GROUP BY dedup_key} query keyed by column 0, or null when the query failed. */
    private static Map<String, String[]> grouped(SQLiteDatabase db, String sql, String[] args, int valueCols) {
        Map<String, String[]> out = new HashMap<>();
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c != null && c.moveToNext()) {
                String[] v = new String[valueCols];
                for (int i = 0; i < valueCols; i++) v[i] = c.isNull(i + 1) ? null : c.getString(i + 1);
                out.put(c.getString(0), v);
            }
        } catch (Throwable t) { return null; }
        return out;
    }

    /** "?" when the query failed, {@code absent} when the key has no rows, "-" for a NULL value. */
    private static String cell(Map<String, String[]> rows, String key, int col, String absent) {
        if (rows == null) return "?";
        String[] v = rows.get(key);
        if (v == null) return absent;
        return v[col] != null ? v[col] : "-";
    }

    private static String marks(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i == 0 ? "?" : ",?");
        return sb.toString();
    }

    /** Keys currently in Photos' backup queue, or null when this version has no such table. */
    private static Set<String> queuedKeys(SQLiteDatabase db, List<String> keys) {
        if (!columns(db, "backup_queue").contains("dedup_key")) return null;
        Set<String> out = new HashSet<>();
        for (int i = 0; i < keys.size(); i += STATUS_CHUNK) {
            List<String> chunk = keys.subList(i, Math.min(i + STATUS_CHUNK, keys.size()));
            StringBuilder marks = new StringBuilder();
            for (int k = 0; k < chunk.size(); k++) marks.append(k == 0 ? "?" : ",?");
            try (Cursor c = db.rawQuery("SELECT dedup_key FROM backup_queue WHERE dedup_key IN (" + marks + ")",
                    chunk.toArray(new String[0]))) {
                while (c != null && c.moveToNext()) out.add(c.getString(0));
            } catch (Throwable ignored) {}
        }
        return out;
    }

    /** Photos' own per-item backup status row, rendered as raw {@code column=value} pairs (numbers only). */
    private static Map<String, String> queueStatus(SQLiteDatabase db, List<String> keys) {
        Map<String, String> out = new HashMap<>();
        if (keys.isEmpty() || !columns(db, "backup_item_status").contains("dedup_key")) return out;
        for (int i = 0; i < keys.size(); i += STATUS_CHUNK) {
            List<String> chunk = keys.subList(i, Math.min(i + STATUS_CHUNK, keys.size()));
            StringBuilder marks = new StringBuilder();
            for (int k = 0; k < chunk.size(); k++) marks.append(k == 0 ? "?" : ",?");
            try (Cursor c = db.rawQuery("SELECT * FROM backup_item_status WHERE dedup_key IN (" + marks + ")",
                    chunk.toArray(new String[0]))) {
                int keyIdx = c != null ? c.getColumnIndex("dedup_key") : -1;
                while (c != null && keyIdx >= 0 && c.moveToNext()) {
                    StringBuilder detail = new StringBuilder();
                    for (int col = 0; col < c.getColumnCount(); col++) {
                        if (col == keyIdx || c.getType(col) != Cursor.FIELD_TYPE_INTEGER) continue;
                        long v = c.getLong(col);
                        if (v == 0L) continue;
                        if (detail.length() > 0) detail.append(", ");
                        detail.append(c.getColumnName(col)).append('=').append(v);
                    }
                    out.put(c.getString(keyIdx), detail.toString());
                }
            } catch (Throwable ignored) {}
        }
        return out;
    }

    private static String dcimFolderCheck(SQLiteDatabase db, Set<String> local, String pathCol) {
        if (pathCol == null || !local.contains("in_camera_folder") || !local.contains("folder_name")) return "";
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT folder_name, COUNT(*), SUM(CASE WHEN in_camera_folder != 0 THEN 1 ELSE 0 END) FROM local_media"
                + " WHERE LOWER(" + pathCol + ") LIKE '%/dcim/%' AND LOWER(" + pathCol + ") NOT LIKE '%/dcim/camera/%'"
                + (local.contains("trash_timestamp") ? " AND (trash_timestamp IS NULL OR trash_timestamp = 0)" : "")
                + " GROUP BY folder_name ORDER BY COUNT(*) DESC LIMIT 12";
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c != null && c.moveToNext()) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(c.isNull(0) ? "(no name)" : c.getString(0)).append(": ").append(c.getInt(2)).append(" of ")
                        .append(c.getInt(1)).append(" flagged as camera");
            }
        } catch (Throwable ignored) {}
        return sb.toString();
    }

    private static Set<String> columns(SQLiteDatabase db, String table) {
        Set<String> cols = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int idx = c != null ? c.getColumnIndex("name") : -1;
            while (c != null && idx >= 0 && c.moveToNext()) cols.add(c.getString(idx));
        } catch (Throwable ignored) {}
        return cols;
    }

    private static String first(Set<String> cols, String... candidates) {
        for (String c : candidates) if (cols.contains(c)) return c;
        return null;
    }
}

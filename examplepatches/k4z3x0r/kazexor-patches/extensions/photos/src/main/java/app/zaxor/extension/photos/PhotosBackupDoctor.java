/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// Lists local media that has no cloud copy, why, and resets failed uploads so Photos tries them again.

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PhotosBackupDoctor {

    // Values Google Photos persists in backup_item_status.state (read from the 8.4 upload state enum).
    private static final int STATE_FINISHED = 1;
    private static final int STATE_FAILED = 3;

    private static final int NAMES_PER_REASON = 15;
    private static final int LEDGER_DAYS = 30;

    // Same reset Photos runs in its own failed-upload migration. Locked Folder rows are a separate backup.
    static final String RETRY_SQL = "UPDATE backup_item_status SET state = 2, permanent_failure_reason = 0, "
            + "logged_upload_started = 0, upload_attempt_count = 0, next_attempt_timestamp = 0 "
            + "WHERE dedup_key = ? AND in_locked_folder = 0 AND (state = 3 OR permanent_failure_reason > 0)";

    // Photos keeps a second copy of the verdict on the local row and skips the item while it is set.
    static final String CLEAR_LOCAL_FAILURE_SQL = "UPDATE local_media SET has_upload_permanently_failed = 0 "
            + "WHERE dedup_key = ? AND has_upload_permanently_failed = 1";

    enum Reason {
        FAILED("Upload failed", "Tải lên thất bại"),
        RETRYING("Temporary error, Photos is retrying", "Lỗi tạm, Photos đang thử lại"),
        WAITING("Waiting to upload", "Đang chờ tải lên"),
        NOT_QUEUED("Not queued yet", "Chưa vào hàng đợi"),
        FOLDER_OFF("Folder backup is off", "Thư mục đang tắt sao lưu");

        final String en;
        final String vi;

        Reason(String en, String vi) {
            this.en = en;
            this.vi = vi;
        }
    }

    static final class Item {
        final String dedupKey;
        final String name;
        final Reason reason;
        final int failureCode;

        Item(String dedupKey, String name, Reason reason, int failureCode) {
            this.dedupKey = dedupKey;
            this.name = name;
            this.reason = reason;
            this.failureCode = failureCode;
        }
    }

    private PhotosBackupDoctor() {
    }

    /** Null means Photos already finished this upload. {@code state} is null when there is no status row,
     * which Photos only writes once it starts on the item; until then the item may sit in the queue table alone. */
    static Reason classify(Integer state, int failureCode, int attempts, boolean folderBackedUp, boolean inQueue) {
        if (state != null && state == STATE_FINISHED) return null;
        if (failureCode > 0 || (state != null && state == STATE_FAILED)) return Reason.FAILED;
        if (state == null && inQueue) return Reason.WAITING;
        if (!folderBackedUp) return Reason.FOLDER_OFF;
        if (state == null) return Reason.NOT_QUEUED;
        return attempts > 0 ? Reason.RETRYING : Reason.WAITING;
    }

    static String failureText(int code, boolean vi) {
        switch (code) {
            case 1: return vi ? "Lỗi trên máy khi chuẩn bị tệp" : "Error on this phone while preparing the file";
            case 2: return vi ? "Lỗi từ máy chủ Google" : "Google server error";
            case 3: return vi ? "Loại nội dung không hợp lệ" : "Invalid content type";
            case 4:
            case 5: return vi ? "Định dạng không được hỗ trợ" : "Format not supported";
            case 6: return vi ? "Tệp quá lớn" : "File too large";
            case 7: return vi ? "Độ phân giải quá cao" : "Resolution too high";
            case 8: return vi ? "Tệp hoặc độ phân giải quá lớn" : "File size or resolution too large";
            case 9:
            case 10:
            case 11: return vi ? "Lỗi đồng bộ bản chỉnh sửa trên cloud" : "Cloud edit sync error";
            case 12: return vi ? "Tệp bị thay đổi khi đang tải lên" : "File changed while it was uploading";
            case 13: return vi ? "Không còn tệp trên máy" : "File is no longer on this phone";
            default: return (vi ? "Tải lên thất bại (mã " : "Upload failed (code ") + code + ")";
        }
    }

    static String listSql(Set<String> local, Set<String> remote, Set<String> queue) {
        boolean folder = local.contains("bucket_id") && local.contains("in_camera_folder");
        String name = local.contains("folder_name") ? "l.folder_name" : "NULL";
        String backed = folder
                ? "(l.in_camera_folder = 1 OR l.bucket_id IN (SELECT bucket_id FROM backup_folders))"
                : "1";
        StringBuilder sql = new StringBuilder("SELECT l.dedup_key, l.content_uri, ").append(name)
                .append(", MAX(").append(backed).append("), MAX(b.state), ")
                .append("MAX(b.permanent_failure_reason), MAX(b.upload_attempt_count), ")
                .append(queue.contains("in_locked_folder")
                        ? "EXISTS (SELECT 1 FROM backup_queue q WHERE q.dedup_key = l.dedup_key AND q.in_locked_folder = 0) "
                        : "0 ")
                .append("FROM local_media l LEFT JOIN backup_item_status b ON b.dedup_key = l.dedup_key ")
                .append("AND b.in_locked_folder = 0 ")
                .append("WHERE NOT EXISTS (SELECT 1 FROM remote_media r WHERE r.dedup_key = l.dedup_key ")
                .append("AND r.state = 0")
                // Photos writes a "local:" key before the server confirms the upload.
                .append(remote.contains("remote_media_key") && remote.contains("media_key")
                        ? " AND COALESCE(r.remote_media_key, r.media_key) NOT LIKE 'local:%')" : ")")
                // Placeholder key until Photos has hashed the file: it can never match a cloud row.
                .append(" AND l.dedup_key NOT LIKE 'fake:%'");
        if (local.contains("state")) sql.append(" AND l.state = 0");
        if (local.contains("trash_timestamp")) sql.append(" AND IFNULL(l.trash_timestamp, 0) = 0");
        return sql.append(" GROUP BY l.dedup_key ORDER BY MAX(l._id) DESC").toString();
    }

    /**
     * One entry per day, "day:total:failed" separated by commas, newest last. {@code day} counts from 1970.
     * A second look on the same day replaces that day's numbers.
     */
    static String recordDay(String ledger, long day, int total, int failed) {
        List<String> kept = new ArrayList<>();
        for (String entry : ledger.split(",")) {
            if (entry.matches("\\d{1,9}:\\d{1,9}:\\d{1,9}") && Long.parseLong(entry.substring(0, entry.indexOf(':'))) < day) {
                kept.add(entry);
            }
        }
        kept.add(day + ":" + total + ":" + failed);
        return String.join(",", kept.subList(Math.max(0, kept.size() - LEDGER_DAYS), kept.size()));
    }

    /** Oldest day against the latest one, or empty when there is only one day. */
    static String trend(String ledger, boolean vi) {
        String[] days = ledger.split(",");
        if (days.length < 2) return "";
        String[] first = days[0].split(":");
        String[] last = days[days.length - 1].split(":");
        long span = Long.parseLong(last[0]) - Long.parseLong(first[0]);
        return (vi ? "So với " + span + " ngày trước: chưa sao lưu " : "Compared with " + span + " days ago: not backed up ")
                + first[1] + " \u2192 " + last[1] + (vi ? ", lỗi " : ", failed ") + first[2] + " \u2192 " + last[2] + "\n\n";
    }

    static String formatReport(List<Item> items, boolean vi, int namesPerReason) {
        if (items.isEmpty()) {
            return vi ? "Mọi thứ trên máy đã được sao lưu." : "Everything on this phone is backed up.";
        }
        StringBuilder out = new StringBuilder()
                .append(items.size()).append(vi ? " mục chưa sao lưu" : " not backed up");
        boolean queued = false;
        for (Item item : items) {
            if (item.reason == Reason.WAITING || item.reason == Reason.RETRYING) queued = true;
        }
        if (!queued) {
            out.append("\n").append(vi ? "Không mục nào đang trong hàng đợi, hãy kiểm tra Sao lưu đã bật chưa."
                    : "Nothing is queued, check that Backup is on.");
        }
        for (Reason reason : Reason.values()) {
            List<Item> group = new ArrayList<>();
            for (Item item : items) {
                if (item.reason == reason) group.add(item);
            }
            if (group.isEmpty()) continue;
            out.append("\n\n").append(vi ? reason.vi : reason.en).append(" (").append(group.size()).append(")");
            for (int i = 0; i < Math.min(namesPerReason, group.size()); i++) {
                Item item = group.get(i);
                out.append("\n• ").append(item.name);
                if (reason == Reason.FAILED) out.append(" — ").append(failureText(item.failureCode, vi));
            }
            if (group.size() > namesPerReason) {
                out.append("\n+").append(group.size() - namesPerReason).append(vi ? " mục nữa" : " more");
            }
        }
        return out.toString();
    }

    private static SQLiteDatabase open(File file, boolean write) {
        // WAL flag keeps Photos' journal mode intact while it has the same file open.
        int flags = write ? SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING
                : SQLiteDatabase.OPEN_READONLY;
        return SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, flags);
    }

    private static Set<String> columns(SQLiteDatabase db, String table) {
        Set<String> columns = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            while (c.moveToNext()) columns.add(c.getString(1));
        }
        return columns;
    }

    private static List<Item> scan(SQLiteDatabase db, Map<Long, String> fileNames) {
        List<Item> items = new ArrayList<>();
        try (Cursor c = db.rawQuery(listSql(columns(db, "local_media"), columns(db, "remote_media"),
                columns(db, "backup_queue")), null)) {
            while (c.moveToNext()) {
                int failure = c.getInt(5);
                Reason reason = classify(c.isNull(4) ? null : c.getInt(4), failure, c.getInt(6), c.getInt(3) != 0,
                        c.getInt(7) != 0);
                if (reason == null) continue;
                String uri = c.getString(1);
                String id = uri.substring(uri.lastIndexOf('/') + 1);
                String file = id.matches("\\d{1,18}") ? fileNames.get(Long.parseLong(id)) : null;
                String folder = c.getString(2);
                String name = (folder == null ? "" : folder + "/") + (file == null ? "#" + id : file);
                items.add(new Item(c.getString(0), name, reason, failure));
            }
        }
        return items;
    }

    /** One MediaStore query; an item it does not list keeps its numeric id. */
    private static Map<Long, String> fileNames(Context ctx) {
        Map<Long, String> names = new HashMap<>();
        String[] columns = {MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME};
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Files.getContentUri("external"), columns, null, null, null)) {
            while (c != null && c.moveToNext()) names.put(c.getLong(0), c.getString(1));
        } catch (Throwable e) {
            PhotosLogger.warn("Backup Doctor file names unavailable", e);
        }
        return names;
    }

    private static void retry(SQLiteDatabase db, List<Item> failed) {
        boolean localFlag = columns(db, "local_media").contains("has_upload_permanently_failed");
        db.beginTransaction();
        try {
            for (Item item : failed) {
                db.execSQL(RETRY_SQL, new Object[]{item.dedupKey});
                if (localFlag) db.execSQL(CLEAR_LOCAL_FAILURE_SQL, new Object[]{item.dedupKey});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new Thread(() -> {
            File file = PhotosBackupHealthMonitor.findActiveGPhotosDb(activity);
            List<Item> items = null;
            if (file != null) {
                try (SQLiteDatabase db = open(file, false)) {
                    items = scan(db, fileNames(activity));
                } catch (Throwable e) {
                    PhotosLogger.warn("Backup Doctor scan failed", e);
                }
            }
            final List<Item> found = items;
            activity.runOnUiThread(() -> show(activity, file, found));
        }).start();
    }

    private static void show(Activity activity, File file, List<Item> items) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (items == null) {
            Toast.makeText(activity, PhotosI18n.t("Could not read the Photos library",
                    "Không đọc được thư viện Photos"), Toast.LENGTH_LONG).show();
            return;
        }
        List<Item> failed = new ArrayList<>();
        for (Item item : items) {
            if (item.reason == Reason.FAILED) failed.add(item);
        }
        // Kept per library, so switching accounts does not mix the numbers.
        SharedPreferences history = activity.getSharedPreferences("zaxor_backup_ledger", Context.MODE_PRIVATE);
        String ledger = recordDay(history.getString(file.getName(), ""),
                System.currentTimeMillis() / 86_400_000L, items.size(), failed.size());
        history.edit().putString(file.getName(), ledger).apply();
        String retryLabel = failed.isEmpty() ? null
                : PhotosI18n.t("Retry failed", "Thử lại mục lỗi") + " (" + failed.size() + ")";
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Backup Doctor", "Bác sĩ Backup"),
                PhotosI18n.t("Retry only resets the failed state inside Photos",
                        "Thử lại chỉ đặt lại trạng thái lỗi trong Photos"),
                trend(ledger, PhotosI18n.isVietnamese())
                        + formatReport(items, PhotosI18n.isVietnamese(), NAMES_PER_REASON), false,
                retryLabel, failed.isEmpty() ? null : () -> new Thread(() -> {
                    String message;
                    try (SQLiteDatabase db = open(file, true)) {
                        retry(db, failed);
                        PhotosHooks.recordHit("backup_doctor_retry");
                        message = PhotosI18n.t("Queued again. Reopen Photos to start the upload.",
                                "Đã đưa lại vào hàng đợi. Mở lại Photos để bắt đầu tải lên.");
                    } catch (Throwable e) {
                        PhotosLogger.warn("Backup Doctor retry failed", e);
                        message = PhotosI18n.t("Retry failed", "Không thử lại được");
                    }
                    final String text = message;
                    activity.runOnUiThread(() -> Toast.makeText(activity, text, Toast.LENGTH_LONG).show());
                }).start(),
                // Without a retry button the primary button is already Close.
                retryLabel == null ? null : PhotosI18n.t("Close", "Đóng"), null, null, null);
    }
}

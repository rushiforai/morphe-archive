/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// Estimates which local originals already have a cloud copy and could free space. Read-only: it never removes a file.

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

final class PhotosStorageRescue {

    static final int KEEP_RECENT_DAYS = 30;
    private static final long DAY_SEC = 86_400L;
    private static final int[] TARGETS_GB = {1, 5, 10, 25, 50};

    static final class Item {
        final String name;
        final String folder;
        final long bytes;
        final long addedSec;

        Item(String name, String folder, long bytes, long addedSec) {
            this.name = name;
            this.folder = folder;
            this.bytes = bytes;
            this.addedSec = addedSec;
        }
    }

    private PhotosStorageRescue() {
    }

    /**
     * MediaStore URIs of items whose exact content is active in the cloud. Null when this library cannot prove it.
     * Items still in the upload table as unfinished, edited, hidden in Locked Folder or trashed are left out.
     */
    static String verifiedSql(Set<String> local, Set<String> remote) {
        if (!local.contains("content_uri") || !local.contains("dedup_key") || !local.contains("state")
                || !remote.contains("dedup_key") || !remote.contains("state")) return null;
        String cloudKey = remote.contains("remote_media_key") && remote.contains("media_key")
                ? "COALESCE(r.remote_media_key, r.media_key)"
                : remote.contains("remote_media_key") ? "r.remote_media_key"
                : remote.contains("media_key") ? "r.media_key" : null;
        if (cloudKey == null) return null;
        StringBuilder sql = new StringBuilder("SELECT l.content_uri FROM local_media l WHERE l.state = 0 ")
                .append("AND l.dedup_key NOT LIKE 'fake:%' ");
        if (local.contains("trash_timestamp")) sql.append("AND IFNULL(l.trash_timestamp, 0) = 0 ");
        sql.append("AND EXISTS (SELECT 1 FROM remote_media r WHERE r.dedup_key = l.dedup_key AND r.state = 0 ");
        if (remote.contains("trash_timestamp")) sql.append("AND IFNULL(r.trash_timestamp, 0) = 0 ");
        // A "local:" key is a placeholder Photos writes before the server has confirmed anything.
        return sql.append("AND ").append(cloudKey).append(" NOT LIKE 'local:%') ")
                .append("AND NOT EXISTS (SELECT 1 FROM backup_item_status b WHERE b.dedup_key = l.dedup_key ")
                .append("AND b.state <> 1)").toString();
    }

    /** The date is when the file reached this phone, so a freshly restored library counts as recent. */
    private static boolean isRecent(Item item, long nowSec) {
        return item.addedSec <= 0 || item.addedSec >= nowSec - KEEP_RECENT_DAYS * DAY_SEC;
    }

    /** Explains an empty or short plan; blank when nothing was held back. */
    static String formatHeldBack(List<Item> items, long nowSec, boolean vi) {
        int count = 0;
        long bytes = 0;
        for (Item item : items) {
            if (!isRecent(item, nowSec)) continue;
            count++;
            bytes += item.bytes;
        }
        if (count == 0) return "";
        String size = PhotosStorageHygieneEngine.formatBytes(bytes);
        return vi ? "Đang giữ lại " + count + " mục (" + size + ") đã có trên cloud vì mới vào máy này chưa đến 30 ngày.\n\n"
                : "Kept " + count + " items (" + size + ") that are in the cloud but reached this phone less than 30 days ago.\n\n";
    }

    /** Largest first until the target is met; the newest items always stay on the phone. */
    static List<Item> plan(List<Item> items, long targetBytes, long nowSec) {
        List<Item> sorted = new ArrayList<>();
        for (Item item : items) {
            if (item.bytes > 0 && !isRecent(item, nowSec)) sorted.add(item);
        }
        Collections.sort(sorted, (a, b) -> Long.compare(b.bytes, a.bytes));
        List<Item> chosen = new ArrayList<>();
        long total = 0;
        for (Item item : sorted) {
            if (total >= targetBytes) break;
            chosen.add(item);
            total += item.bytes;
        }
        return chosen;
    }

    static String formatPlan(List<Item> chosen, long targetBytes, boolean vi) {
        long total = 0;
        TreeMap<String, Long> folders = new TreeMap<>();
        for (Item item : chosen) {
            total += item.bytes;
            Long sum = folders.get(item.folder);
            folders.put(item.folder, (sum == null ? 0 : sum) + item.bytes);
        }
        StringBuilder out = new StringBuilder(vi ? "Có thể giải phóng: " : "Could free: ")
                .append(PhotosStorageHygieneEngine.formatBytes(total))
                .append(" (").append(chosen.size()).append(vi ? " mục)" : " items)");
        if (total < targetBytes) {
            out.append(vi ? "\nChưa đủ mục tiêu " : "\nBelow the target of ")
                    .append(PhotosStorageHygieneEngine.formatBytes(targetBytes));
        }
        List<Map.Entry<String, Long>> ranked = new ArrayList<>(folders.entrySet());
        Collections.sort(ranked, (a, b) -> Long.compare(b.getValue(), a.getValue()));
        out.append(vi ? "\n\nTheo thư mục:" : "\n\nBy folder:");
        for (int i = 0; i < Math.min(8, ranked.size()); i++) {
            out.append("\n• ").append(ranked.get(i).getKey()).append(": ")
                    .append(PhotosStorageHygieneEngine.formatBytes(ranked.get(i).getValue()));
        }
        out.append(vi ? "\n\nNặng nhất:" : "\n\nLargest:");
        for (int i = 0; i < Math.min(20, chosen.size()); i++) {
            out.append("\n• ").append(PhotosStorageHygieneEngine.formatBytes(chosen.get(i).bytes))
                    .append(" — ").append(chosen.get(i).name);
        }
        return out.append(vi
                ? "\n\nĐây chỉ là ước tính, chưa có tệp nào bị xóa. Bản trên cloud có thể đã bị nén nếu bạn sao lưu ở chế độ "
                        + "Tiết kiệm bộ nhớ, nên hãy giữ bản gốc quan trọng. Để giải phóng, dùng mục Giải phóng dung lượng của Photos."
                : "\n\nThis is only an estimate and no file was removed. The cloud copy may be compressed if you back up in "
                        + "Storage saver, so keep originals that matter. To free space, use Free up space in Photos.").toString();
    }

    private static Set<String> columns(SQLiteDatabase db, String table) {
        Set<String> names = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            while (c.moveToNext()) names.add(c.getString(1));
        }
        return names;
    }

    /** Null means the library could not answer. */
    private static List<Item> scan(Context ctx) {
        File file = PhotosBackupHealthMonitor.findActiveGPhotosDb(ctx);
        if (file == null) return null;
        Set<Long> verified = new HashSet<>();
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY)) {
            String sql = verifiedSql(columns(db, "local_media"), columns(db, "remote_media"));
            if (sql == null) return null;
            try (Cursor c = db.rawQuery(sql, null)) {
                while (c.moveToNext()) {
                    String uri = c.getString(0);
                    String id = uri == null ? "" : uri.substring(uri.lastIndexOf('/') + 1);
                    if (id.matches("\\d{1,18}")) verified.add(Long.parseLong(id));
                }
            }
            List<Item> items = new ArrayList<>();
            String[] cols = {MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.DATE_ADDED,
                    MediaStore.Images.ImageColumns.BUCKET_DISPLAY_NAME};
            try (Cursor c = ctx.getContentResolver().query(
                    MediaStore.Files.getContentUri("external"), cols, null, null, null)) {
                if (c == null) return null;
                while (c.moveToNext()) {
                    if (!verified.contains(c.getLong(0))) continue;
                    String name = c.getString(1);
                    String folder = c.getString(4);
                    items.add(new Item(name == null ? "#" + c.getLong(0) : name, folder == null ? "/" : folder,
                            c.getLong(2), c.getLong(3)));
                }
            }
            return items;
        } catch (Throwable e) {
            PhotosLogger.warn("Storage Rescue scan failed", e);
            return null;
        }
    }

    static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new Thread(() -> {
            List<Item> items = scan(activity);
            activity.runOnUiThread(() -> pickTarget(activity, items));
        }).start();
    }

    private static void pickTarget(Activity activity, List<Item> items) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (items == null) {
            Toast.makeText(activity, PhotosI18n.t("Could not read the Photos library",
                    "Không đọc được thư viện Photos"), Toast.LENGTH_LONG).show();
            return;
        }
        PhotosHooks.recordHit("storage_rescue_scan");
        String[] labels = new String[TARGETS_GB.length];
        for (int i = 0; i < labels.length; i++) labels[i] = TARGETS_GB[i] + " GB";
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Storage Rescue Planner", "Lập kế hoạch cứu dung lượng"),
                PhotosI18n.t("How much space do you need? Items from the last 30 days are kept.",
                        "Bạn cần bao nhiêu chỗ trống? Mục trong 30 ngày gần đây luôn được giữ."),
                labels, which -> {
                    long target = TARGETS_GB[which] * 1024L * 1024L * 1024L;
                    long now = System.currentTimeMillis() / 1000L;
                    List<Item> chosen = plan(items, target, now);
                    PhotosAuroraModal.showMessage(activity,
                            PhotosI18n.t("Storage Rescue Planner", "Lập kế hoạch cứu dung lượng"),
                            PhotosI18n.t("Preview only", "Chỉ xem trước"),
                            formatHeldBack(items, now, PhotosI18n.isVietnamese())
                                    + formatPlan(chosen, target, PhotosI18n.isVietnamese()), false,
                            null, null, null, null, null, null);
                });
    }
}

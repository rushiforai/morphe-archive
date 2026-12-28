/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// Lists cloud items that count against account storage and opens one in Photos. Never deletes itself.

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PhotosQuotaHogs {

    private static final int NAMES_SHOWN = 50;

    static final class Item {
        final String mediaKey;
        final String name;
        final long bytes;
        final boolean video;
        final int year;

        Item(String mediaKey, String name, long bytes, boolean video, int year) {
            this.mediaKey = mediaKey;
            this.name = name;
            this.bytes = bytes;
            this.video = video;
            this.year = year;
        }
    }

    private PhotosQuotaHogs() {
    }

    /** Null when this Photos library does not record what each item costs. */
    static String listSql(Set<String> columns) {
        if (!columns.contains("quota_charged_bytes")) return null;
        String name = columns.contains("filename") ? "MAX(filename)" : "NULL";
        StringBuilder sql = new StringBuilder("SELECT ").append(name)
                .append(", MAX(quota_charged_bytes), MAX(type), MAX(capture_timestamp), ")
                // media_key can be a "local:" placeholder, so prefer the cloud key when the library has it.
                .append(columns.contains("remote_media_key") ? "MAX(remote_media_key)"
                        : columns.contains("media_key") ? "MAX(media_key)" : "NULL")
                .append(" FROM remote_media ")
                .append("WHERE quota_charged_bytes > 0");
        if (columns.contains("state")) sql.append(" AND state = 0");
        if (columns.contains("trash_timestamp")) sql.append(" AND IFNULL(trash_timestamp, 0) = 0");
        return sql.append(" GROUP BY dedup_key ORDER BY MAX(quota_charged_bytes) DESC").toString();
    }

    /** Photos' own one-up deep link; null when a value would not survive as a query value. */
    static String itemUrl(String mediaKey, String gaiaId) {
        if (mediaKey == null || !mediaKey.matches("[A-Za-z0-9_-]+")
                || gaiaId == null || !gaiaId.matches("[A-Za-z0-9_-]+")) return null;
        return "https://photos.google.com/link/photo?key=" + mediaKey + "&obfsgid=" + gaiaId;
    }

    /** Photos names its library database after the signed-in account's local id. */
    static int accountId(String databaseName) {
        Matcher m = Pattern.compile("gphotos(\\d{1,9})\\.db").matcher(databaseName);
        return m.matches() ? Integer.parseInt(m.group(1)) : -1;
    }

    static String formatReport(List<Item> items, boolean vi, int shown) {
        if (items.isEmpty()) {
            return vi ? "Không có mục đã đồng bộ nào đang chiếm dung lượng. Nếu thư viện vẫn đang đồng bộ, hãy xem lại sau."
                    : "No synced item counts against your storage. If the library is still syncing, check again later.";
        }
        long total = 0, videoBytes = 0;
        int videos = 0;
        TreeMap<Integer, Long> years = new TreeMap<>(Collections.reverseOrder());
        for (Item item : items) {
            total += item.bytes;
            Long year = years.get(item.year);
            years.put(item.year, (year == null ? 0 : year) + item.bytes);
            if (item.video) {
                videos++;
                videoBytes += item.bytes;
            }
        }
        StringBuilder out = new StringBuilder()
                .append(items.size()).append(vi ? " mục đang chiếm " : " items count against your storage: ")
                .append(PhotosStorageHygieneEngine.formatBytes(total))
                .append(vi ? "\n• Video: " : "\n• Videos: ").append(videos)
                .append(" (").append(PhotosStorageHygieneEngine.formatBytes(videoBytes)).append(")")
                .append(vi ? "\n• Ảnh: " : "\n• Photos: ").append(items.size() - videos)
                .append(" (").append(PhotosStorageHygieneEngine.formatBytes(total - videoBytes)).append(")")
                .append(vi ? "\n\nTheo năm chụp:" : "\n\nBy year taken:");
        for (Map.Entry<Integer, Long> year : years.entrySet()) {
            out.append("\n• ").append(year.getKey()).append(": ")
                    .append(PhotosStorageHygieneEngine.formatBytes(year.getValue()));
        }
        out.append(vi ? "\n\nNặng nhất:" : "\n\nLargest:");
        for (int i = 0; i < Math.min(shown, items.size()); i++) {
            Item item = items.get(i);
            out.append("\n• ").append(PhotosStorageHygieneEngine.formatBytes(item.bytes))
                    .append(" — ").append(item.name);
        }
        if (items.size() > shown) {
            out.append("\n+").append(items.size() - shown).append(vi ? " mục nữa" : " more");
        }
        return out.toString();
    }

    /** Null means the library could not answer. */
    private static List<Item> scan(File file) {
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(
                file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY)) {
            Set<String> columns = new HashSet<>();
            try (Cursor c = db.rawQuery("PRAGMA table_info(remote_media)", null)) {
                while (c.moveToNext()) columns.add(c.getString(1));
            }
            String sql = listSql(columns);
            if (sql == null) return null;
            SimpleDateFormat date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            Calendar taken = Calendar.getInstance();
            List<Item> items = new ArrayList<>();
            try (Cursor c = db.rawQuery(sql, null)) {
                while (c.moveToNext()) {
                    String name = c.getString(0);
                    if (name == null || name.isEmpty()) name = date.format(new Date(c.getLong(3)));
                    taken.setTimeInMillis(c.getLong(3));
                    // remote_media.type: 1 photo, 2 video.
                    items.add(new Item(c.getString(4), name, c.getLong(1), c.getInt(2) == 2,
                            taken.get(Calendar.YEAR)));
                }
            }
            return items;
        } catch (Throwable e) {
            PhotosLogger.warn("Quota Hogs scan failed", e);
            return null;
        }
    }

    public static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new Thread(() -> {
            File file = PhotosBackupHealthMonitor.findActiveGPhotosDb(activity);
            List<Item> items = file == null ? null : scan(file);
            String gaiaId = file == null ? null : activity.getSharedPreferences("accounts", Context.MODE_PRIVATE)
                    .getString(accountId(file.getName()) + ".gaia_id", null);
            activity.runOnUiThread(() -> show(activity, items, gaiaId));
        }).start();
    }

    private static void show(Activity activity, List<Item> items, String gaiaId) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (items == null) {
            Toast.makeText(activity, PhotosI18n.t("Could not read the Photos library",
                    "Không đọc được thư viện Photos"), Toast.LENGTH_LONG).show();
            return;
        }
        PhotosHooks.recordHit("quota_hogs_scan");
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Quota Hogs", "Ngốn dung lượng"),
                PhotosI18n.t("Cloud items that use your Google storage", "Mục trên cloud đang dùng dung lượng Google"),
                formatReport(items, PhotosI18n.isVietnamese(), NAMES_SHOWN), false,
                items.isEmpty() ? null : PhotosI18n.t("Open an item", "Mở từng mục"),
                items.isEmpty() ? null : () -> pick(activity, items, gaiaId),
                items.isEmpty() ? null : PhotosI18n.t("Close", "Đóng"), null, null, null);
    }

    private static void pick(Activity activity, List<Item> items, String gaiaId) {
        List<Item> openable = new ArrayList<>();
        for (Item item : items) {
            if (openable.size() == NAMES_SHOWN) break;
            if (itemUrl(item.mediaKey, gaiaId) != null) openable.add(item);
        }
        String[] labels = new String[openable.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = PhotosStorageHygieneEngine.formatBytes(openable.get(i).bytes) + " — " + openable.get(i).name;
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Quota Hogs", "Ngốn dung lượng"),
                PhotosI18n.t("Largest first", "Nặng nhất trước"),
                labels, which -> confirmOpen(activity, openable.get(which), gaiaId));
    }

    private static void confirmOpen(Activity activity, Item item, String gaiaId) {
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Before you delete", "Trước khi xóa"),
                item.name,
                PhotosI18n.t("To keep this item: Download it, then move the file to a computer or another drive.\n\n"
                                + "Delete in Google Photos removes the cloud copy AND the downloaded copy on this phone.\n\n"
                                + "Storage is freed only after the trash is emptied.",
                        "Muốn giữ lại: Tải xuống, rồi chuyển file sang máy tính hoặc ổ khác.\n\n"
                                + "Xóa trong Google Photos sẽ xóa cả bản trên cloud LẪN bản vừa tải về máy.\n\n"
                                + "Dung lượng chỉ được trả lại sau khi dọn thùng rác."),
                false,
                PhotosI18n.t("Open in Photos", "Mở trong Photos"), () -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(itemUrl(item.mediaKey, gaiaId)))
                                .setPackage(activity.getPackageName()));
                    } catch (Throwable e) {
                        PhotosLogger.warn("Quota Hogs could not open the item", e);
                        Toast.makeText(activity, PhotosI18n.t("Could not open this item",
                                "Không mở được mục này"), Toast.LENGTH_LONG).show();
                    }
                },
                PhotosI18n.t("Cancel", "Hủy"), null, null, null);
    }
}

/* Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/** Read-only MediaStore summaries. Orientation metadata does not imply an incorrect rotation. */
final class PhotosLocalMediaReview {
    private static final AtomicBoolean BUSY = new AtomicBoolean();
    private static final int PAGE = 24;

    private PhotosLocalMediaReview() {}

    private static boolean available(Activity host) {
        return host != null && !host.isFinishing() && !host.isDestroyed()
                && PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER);
    }

    static final class Folder {
        final String name;
        long bytes;
        int count;

        Folder(String name) { this.name = name.replace('\n', ' ').replace('\r', ' '); }

        void add(long size) {
            if (size <= 0) return;
            count++;
            bytes = size > Long.MAX_VALUE - bytes ? Long.MAX_VALUE : bytes + size;
        }
    }

    static boolean rotated(int degrees) {
        return degrees == 90 || degrees == 180 || degrees == 270;
    }

    static void open(Activity host, boolean rotations) {
        if (!available(host)) return;
        if (!BUSY.compareAndSet(false, true)) {
            Toast.makeText(host, PhotosI18n.t("Scan in progress", "Đang quét"), Toast.LENGTH_SHORT).show();
            return;
        }
        Context ctx = host.getApplicationContext();
        Toast.makeText(host, PhotosI18n.t("Reading local media…", "Đang đọc tệp trên máy…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Map<String, Folder> folders = new HashMap<>();
            List<String> rows = new ArrayList<>();
            List<Uri> photos = new ArrayList<>();
            boolean partial = false;
            try {
                for (int type = 0; type < (rotations ? 1 : 2); type++) {
                    Uri collection = type == 0 ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                            : MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    String[] projection = rotations
                            ? new String[]{"_id", "_display_name", "orientation"}
                            : new String[]{"bucket_id", "bucket_display_name", "_size"};
                    try (Cursor c = ctx.getContentResolver().query(collection, projection,
                            rotations ? "orientation IN (90,180,270)" : "_size > 0", null, "date_modified DESC")) {
                        if (c == null) { partial = true; continue; }
                        int limit = rotations ? 600 : PhotosStorageHygieneEngine.MAX_GALLERY_SCAN_ITEMS;
                        int seen = 0;
                        while (c.moveToNext()) {
                            if (seen++ >= limit) { partial = true; break; }
                            if (rotations) {
                                int angle = c.getInt(2);
                                if (!rotated(angle)) continue;
                                rows.add(c.getString(1) + " · " + angle + "°");
                                photos.add(ContentUris.withAppendedId(collection, c.getLong(0)));
                            } else {
                                String name = c.isNull(1) ? "—" : c.getString(1);
                                String id = c.getString(0);
                                if (folders.size() >= 2048 && !folders.containsKey(id)) { partial = true; continue; }
                                folders.computeIfAbsent(id, key -> new Folder(name)).add(c.getLong(2));
                            }
                        }
                    } catch (RuntimeException unavailable) {
                        partial = true;
                    }
                }
                List<Folder> sorted = new ArrayList<>(folders.values());
                sorted.sort((a, b) -> Long.compare(b.bytes, a.bytes));
                for (Folder folder : sorted) {
                    rows.add(folder.name + " · " + folder.count + " · " + PhotosStorageHygieneEngine.formatBytes(folder.bytes));
                }
                if (!rotations && rows.size() > 200) {
                    rows.subList(200, rows.size()).clear();
                    partial = true;
                }
                boolean incomplete = partial;
                host.runOnUiThread(() -> {
                    if (!available(host)) return;
                    String title = rotations ? PhotosI18n.t("Review rotated photos", "Xem lại ảnh có thông tin xoay")
                            : PhotosI18n.t("Local space preview", "Dung lượng trên máy");
                    String note = rotations ? PhotosI18n.t("Rotation metadata only. Tap to review a copy.",
                            "Góc xoay từ siêu dữ liệu. Chạm để xem và chỉnh bản sao.")
                            : PhotosI18n.t("Accessible photos and videos only. Backup status unknown. Nothing will be deleted.",
                            "Chỉ tính ảnh và video đọc được. Chưa xác minh sao lưu. Không xóa tệp.");
                    if (incomplete) note += PhotosI18n.t(" Partial scan.", " Kết quả chưa đầy đủ.");
                    if (rows.isEmpty() || !rotations) {
                        String body = rows.isEmpty() ? PhotosI18n.t("No accessible matches", "Không có mục phù hợp đọc được")
                                : String.join("\n", rows);
                        PhotosAuroraModal.showMessage(host, title, note, body, false,
                                PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
                    } else {
                        page(host, title, note, rows, 0, i -> PhotosQuickEditStudioEngine.openEditorForUriAsync(host, photos.get(i)));
                    }
                });
            } finally {
                BUSY.set(false);
            }
        }, "Photos-LocalReview").start();
    }

    private static void page(Activity host, String title, String note, List<String> rows, int start,
            java.util.function.IntConsumer select) {
        if (!available(host)) return;
        int end = Math.min(rows.size(), start + PAGE);
        List<String> labels = new ArrayList<>(rows.subList(start, end));
        if (end < rows.size()) labels.add(PhotosI18n.t("Next page", "Trang tiếp"));
        if (start > 0) labels.add(PhotosI18n.t("Previous page", "Trang trước"));
        PhotosAuroraModal.showActions(host, title + " · " + (start + 1) + "–" + end + "/" + rows.size(), note,
                labels.toArray(new String[0]), i -> {
                    if (!available(host) || i < 0 || i >= labels.size()) return;
                    if (start + i < end) select.accept(start + i);
                    else page(host, title, note, rows, start + i == end && end < rows.size() ? end : start - PAGE, select);
                });
    }
}

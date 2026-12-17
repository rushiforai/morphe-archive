/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosCheckpointExportQueue.java
// Java / Android API 26+ / Independent KazeXor Resumable Checkpoint Export Queue & Cloud-Verified Safe Offload Engine

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@SuppressWarnings("unused")
public final class PhotosCheckpointExportQueue {

    public static final String STATE_PENDING = "PENDING";
    public static final String STATE_DONE = "DONE";
    public static final String STATE_FAILED = "FAILED";

    private PhotosCheckpointExportQueue() {
    }

    public static final class QueueItem {
        public final String id;
        public final String displayName;
        public final long sizeBytes;
        public String state;

        public QueueItem(String id, String displayName, long sizeBytes, String state) {
            this.id = id != null ? id : "";
            this.displayName = displayName != null ? displayName : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.state = state != null ? state : STATE_PENDING;
        }
    }

    public static final class QueueSnapshot {
        public final int total;
        public final int completed;
        public final int pending;
        public final int failed;
        public final long remainingBytes;

        public QueueSnapshot(int total, int completed, int pending, int failed, long remainingBytes) {
            this.total = total;
            this.completed = completed;
            this.pending = pending;
            this.failed = failed;
            this.remainingBytes = remainingBytes;
        }
    }

    public static String serializeQueue(List<QueueItem> items) throws JSONException {
        JSONArray arr = new JSONArray();
        if (items != null) {
            for (QueueItem it : items) {
                if (it == null) continue;
                JSONObject o = new JSONObject();
                o.put("id", it.id);
                o.put("name", it.displayName);
                o.put("bytes", it.sizeBytes);
                o.put("state", it.state);
                arr.put(o);
            }
        }
        return arr.toString();
    }

    public static List<QueueItem> deserializeQueue(String json) {
        List<QueueItem> out = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                out.add(new QueueItem(
                        o.optString("id", ""),
                        o.optString("name", ""),
                        o.optLong("bytes", 0L),
                        o.optString("state", STATE_PENDING)
                ));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static QueueSnapshot summarize(List<QueueItem> items) {
        int total = 0;
        int done = 0;
        int pending = 0;
        int failed = 0;
        long remBytes = 0L;
        if (items != null) {
            for (QueueItem it : items) {
                if (it == null) continue;
                total++;
                if (STATE_DONE.equals(it.state)) {
                    done++;
                } else if (STATE_FAILED.equals(it.state)) {
                    failed++;
                    remBytes += it.sizeBytes;
                } else {
                    pending++;
                    remBytes += it.sizeBytes;
                }
            }
        }
        return new QueueSnapshot(total, done, pending, failed, remBytes);
    }

    /**
     * Cloud-Verified Safe Offload filter: returns ONLY local items whose dedup/content key
     * is verified present in the cloud remote_media set, preventing accidental loss of unbacked files.
     */
    public static List<QueueItem> selectCloudVerifiedOffloadCandidates(List<QueueItem> localItems, Set<String> cloudDedupKeys) {
        List<QueueItem> safe = new ArrayList<>();
        if (localItems == null || cloudDedupKeys == null || cloudDedupKeys.isEmpty()) return safe;
        for (QueueItem it : localItems) {
            if (it != null && !it.id.trim().isEmpty() && cloudDedupKeys.contains(it.id)) {
                safe.add(it);
            }
        }
        return safe;
    }

    // Chỉ giữ JPEG đã xử lý trong vùng riêng, không lưu URI gốc hay xin quyền đọc lâu dài.
    private static final long MAX_QUEUE_BYTES = 64L * 1024 * 1024;
    private static final int MAX_IMAGE_BYTES = 24 * 1024 * 1024;

    private static File directory(Context context) throws IOException {
        File root = context.getNoBackupFilesDir();
        if (root == null) throw new IOException("No private storage");
        File dir = new File(root, "kx-photo-exports");
        if (!dir.isDirectory() && !dir.mkdir() && !dir.isDirectory()) throw new IOException("No queue directory");
        return dir;
    }

    static List<QueueItem> pendingFiles(File dir) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) throw new IOException("Queue unavailable");
        List<QueueItem> items = new ArrayList<>();
        for (File file : files) {
            String name = file.getName();
            if (!file.isFile() || !name.matches("PhotosX0R_[A-Za-z0-9_]+[.]jpg")) continue;
            items.add(new QueueItem(name, name, file.length(), STATE_PENDING));
        }
        return items;
    }

    static synchronized Uri saveExport(Context ctx, byte[] jpeg, String name) {
        if (jpeg == null || jpeg.length == 0 || !name.matches("PhotosX0R_[A-Za-z0-9_]+[.]jpg")) return null;
        if (jpeg.length > MAX_IMAGE_BYTES) return PhotosMotionPhotoEngine.saveToPublicMediaStore(
                ctx, jpeg, "image/jpeg", name, false);
        File tmp = null;
        try {
            File dir = directory(ctx);
            File target = new File(dir, name);
            if (target.exists() || summarize(pendingFiles(dir)).remainingBytes + jpeg.length > MAX_QUEUE_BYTES) {
                return PhotosMotionPhotoEngine.saveToPublicMediaStore(ctx, jpeg, "image/jpeg", name, false);
            }
            tmp = File.createTempFile("kx-", ".part", dir);
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(jpeg);
                out.getFD().sync();
            }
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE);
            return publish(ctx, target, jpeg);
        } catch (IOException | RuntimeException unavailable) {
            return null;
        } finally {
            if (tmp != null && tmp.exists()) tmp.delete();
        }
    }

    private static Uri publish(Context ctx, File file, byte[] data) {
        Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(ctx, data, "image/jpeg", file.getName(), false);
        if (saved != null && !file.delete()) {
            PhotosLogger.warn("Cannot remove completed export checkpoint", null);
        }
        return saved;
    }

    private static synchronized QueueSnapshot readQueue(Context ctx, boolean retry, boolean discard) throws IOException {
        File dir = directory(ctx);
        List<QueueItem> items = pendingFiles(dir);
        if (retry || discard) {
            for (QueueItem item : items) {
                File file = new File(dir, item.id);
                try {
                    if (discard) {
                        if (!file.delete()) throw new IOException("Cannot discard export");
                    } else if (item.sizeBytes <= 0 || item.sizeBytes > MAX_IMAGE_BYTES
                            || publish(ctx, file, Files.readAllBytes(file.toPath())) == null) {
                        item.state = STATE_FAILED;
                        continue;
                    }
                    item.state = STATE_DONE;
                } catch (IOException | RuntimeException error) {
                    item.state = STATE_FAILED;
                }
            }
        }
        return summarize(items);
    }

    static final String MATCH_SQL = "SELECT COUNT(DISTINCT l.dedup_key) FROM local_media l "
            + "JOIN remote_media r ON r.dedup_key = l.dedup_key "
            + "WHERE r.state = 0 AND r.type IN (1, 2) AND length(trim(l.dedup_key)) > 0";

    private static int matchingKeys(Context ctx) {
        // Khi có nhiều tài khoản, không đoán tài khoản hiện tại qua thời gian sửa tệp.
        File selected = null;
        for (String name : ctx.databaseList()) {
            if (!name.startsWith("gphotos") || !name.endsWith(".db")) continue;
            if (selected != null) return -1;
            selected = ctx.getDatabasePath(name);
        }
        if (selected == null || !selected.isFile()) return -1;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(selected.getPath(), null, SQLiteDatabase.OPEN_READONLY);
             Cursor cursor = db.rawQuery(MATCH_SQL, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : -1;
        }
    }

    private static void inspect(Activity host, int action) {
        Context ctx = host.getApplicationContext();
        new Thread(() -> {
            String message;
            boolean canRetry = false;
            try {
                if (action == 1) {
                    int matches = matchingKeys(ctx);
                    message = matches < 0 ? PhotosI18n.t("Cannot identify one photo library.", "Không xác định được một thư viện ảnh duy nhất.")
                            : PhotosI18n.t("Matching local and cloud keys: ", "Số mã ảnh trên máy khớp với đám mây: ") + matches;
                    message += PhotosI18n.t("\nLocal index only. Check the online backup before deleting anything.",
                            "\nChỉ đối chiếu chỉ mục trên máy. Hãy kiểm tra bản sao trực tuyến trước khi xóa.");
                } else {
                    QueueSnapshot snapshot = readQueue(ctx, action == 2, action == 3);
                    canRetry = snapshot.pending + snapshot.failed > 0;
                    message = String.format(Locale.US, PhotosI18n.t(
                            "Pending: %d • Completed: %d • Failed: %d\nRemaining: %s",
                            "Đang chờ: %d • Đã xử lý: %d • Lỗi: %d\nCòn lại: %s"),
                            snapshot.pending, snapshot.completed, snapshot.failed,
                            PhotosStorageHygieneEngine.formatBytes(snapshot.remainingBytes));
                }
            } catch (IOException | RuntimeException unavailable) {
                message = PhotosI18n.t("Cannot read the local data. No deletion performed.",
                        "Không đọc được dữ liệu cục bộ. Không xóa ảnh gốc.");
            }
            final String result = message;
            final boolean retry = canRetry;
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                if (!retry) {
                    PhotosAuroraModal.showMessage(host, PhotosI18n.t("Export & backup", "Xuất và sao lưu"), null,
                            result, false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
                    return;
                }
                PhotosAuroraModal.showActions(host, PhotosI18n.t("Pending exports", "Ảnh chờ xuất"), result,
                        new String[]{PhotosI18n.t("Retry saving", "Thử lưu lại"),
                                PhotosI18n.t("Discard pending copies", "Bỏ bản sao đang chờ")}, which -> {
                            if (which == 0) inspect(host, 2);
                            else if (which == 1) PhotosAuroraModal.showMessage(host,
                                    PhotosI18n.t("Discard pending exports?", "Bỏ các bản chờ xuất?"), null,
                                    PhotosI18n.t("Original photos are kept.", "Ảnh gốc vẫn được giữ."), false,
                                    PhotosI18n.t("Discard", "Bỏ bản chờ"), () -> inspect(host, 3),
                                    PhotosI18n.t("Cancel", "Hủy"), null, null, null);
                        });
            });
        }, "PhotosX0R-Checkpoint").start();
    }

    public static void openExportAndOffloadDialog(Activity host) {
        if (host == null) return;
        PhotosAuroraModal.showActions(host, PhotosI18n.t("Export & backup", "Xuất và sao lưu"),
                PhotosI18n.t("Pending JPEG exports stay in private storage for retry.",
                        "Bản JPEG chờ xuất được giữ trong bộ nhớ riêng để thử lại."),
                new String[]{PhotosI18n.t("View export queue", "Xem hàng đợi xuất"),
                        PhotosI18n.t("Compare local and cloud indexes", "Đối chiếu chỉ mục trên máy và đám mây")},
                which -> inspect(host, which));
    }
}

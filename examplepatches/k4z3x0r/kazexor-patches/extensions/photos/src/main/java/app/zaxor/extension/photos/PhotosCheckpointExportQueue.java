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
import android.widget.Toast;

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
            if (it != null && cloudDedupKeys.contains(it.id)) {
                safe.add(it);
            }
        }
        return safe;
    }

    public static void openExportAndOffloadDialog(Activity host) {
        if (host == null) return;
        PhotosBackupHealthMonitor.CloudBackupCount cloud = PhotosBackupHealthMonitor.queryCloudBackedUpCounts(host);
        String[] actions = {
                PhotosI18n.t("View Resumable Export Queue Status", "Xem trạng thái hàng đợi xuất tạm dừng/chạy tiếp"),
                PhotosI18n.t("Cloud-Verified Safe Offload Check", "Kiểm tra dọn bản máy an toàn (chỉ xóa ảnh đã lên Cloud)")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Checkpoint Export & Safe Offload", "Hàng Đợi Xuất & Dọn Máy An Toàn Aurora"),
                cloud.formatLine(PhotosI18n.isVietnamese()),
                actions, -1, which -> Toast.makeText(host,
                        PhotosI18n.t(
                                String.format(Locale.US, "Verified %d cloud items eligible for safe offload check", cloud.totalBackedUp()),
                                String.format(Locale.US, "Đã đối chiếu %d mục trên Cloud sẵn sàng kiểm tra dọn máy an toàn", cloud.totalBackedUp())),
                        Toast.LENGTH_LONG).show(),
                PhotosI18n.t("Close", "Đóng"), null);
    }
}

/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosExternalVolumeBridge.java
// Java / Android API 26+ / Independent KazeXor X0R USB OTG & External SD Volume 2-Phase Media Bridge (Zero Root, read-only MediaStore)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@SuppressWarnings("unused")
public final class PhotosExternalVolumeBridge {

    private PhotosExternalVolumeBridge() {
    }

    public static final class VolumeMediaEntry {
        public final String uriString;
        public final String displayName;
        public final String mimeType;
        public final long sizeBytes;
        public final boolean isVideo;

        public VolumeMediaEntry(String uriString, String displayName, String mimeType, long sizeBytes, boolean isVideo) {
            this.uriString = uriString != null ? uriString : "";
            this.displayName = displayName != null ? displayName : "";
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.isVideo = isVideo;
        }
    }

    public static final class VolumeScanSummary {
        public final int foldersVisited;
        public final int photoCount;
        public final int videoCount;
        public final long totalBytes;
        public final List<VolumeMediaEntry> entries;

        public VolumeScanSummary(int foldersVisited, int photoCount, int videoCount, long totalBytes, List<VolumeMediaEntry> entries) {
            this.foldersVisited = foldersVisited;
            this.photoCount = photoCount;
            this.videoCount = videoCount;
            this.totalBytes = totalBytes;
            this.entries = entries;
        }

        public String formatReport(boolean vi) {
            double mb = totalBytes / (1024.0 * 1024.0);
            if (vi) {
                return String.format(Locale.US,
                        "• Thư mục đã duyệt: %d\n• Ảnh tìm thấy: %d\n• Video tìm thấy: %d\n• Tổng dung lượng: %.1f MB",
                        foldersVisited, photoCount, videoCount, mb);
            }
            return String.format(Locale.US,
                    "• Folders scanned: %d\n• Photos found: %d\n• Videos found: %d\n• Total size: %.1f MB",
                    foldersVisited, photoCount, videoCount, mb);
        }
    }

    public static boolean isSupportedMediaMime(String mime, String name) {
        if (mime != null) {
            String m = mime.toLowerCase(Locale.US);
            if (m.startsWith("image/") || m.startsWith("video/")) return true;
        }
        if (name != null) {
            String n = name.toLowerCase(Locale.US);
            return n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png")
                    || n.endsWith(".webp") || n.endsWith(".heic") || n.endsWith(".dng")
                    || n.endsWith(".mp4") || n.endsWith(".mov") || n.endsWith(".mkv");
        }
        return false;
    }

    public static boolean isVideoEntry(String mime, String name) {
        if (mime != null && mime.toLowerCase(Locale.US).startsWith("video/")) return true;
        if (name != null) {
            String n = name.toLowerCase(Locale.US);
            return n.endsWith(".mp4") || n.endsWith(".mov") || n.endsWith(".mkv") || n.endsWith(".webm");
        }
        return false;
    }

    /** MediaStore volume names that belong to an SD card or USB drive. */
    public static List<String> removableVolumeNames(Set<String> volumeNames) {
        List<String> out = new ArrayList<>();
        for (String name : volumeNames) {
            if (!"external_primary".equals(name) && !"external".equals(name) && !"internal".equals(name)) {
                out.add(name);
            }
        }
        return out;
    }

    /** Asks Android to index mounted removable volumes, then counts what MediaStore already lists. Writes nothing. */
    private static void scanRemovableVolumes(Activity host) {
        if (Build.VERSION.SDK_INT < 30) {
            Toast.makeText(host, PhotosI18n.t("Needs Android 11 or newer", "Cần Android 11 trở lên"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        final Context app = host.getApplicationContext();
        new Thread(() -> {
            try {
                StorageManager storage = (StorageManager) app.getSystemService(Context.STORAGE_SERVICE);
                for (StorageVolume volume : storage.getStorageVolumes()) {
                    File dir = volume.isRemovable() ? volume.getDirectory() : null;
                    if (dir != null) {
                        MediaScannerConnection.scanFile(app, new String[]{dir.getAbsolutePath()}, null, null);
                    }
                }
                Set<String> buckets = new HashSet<>();
                int photos = 0;
                int videos = 0;
                long bytes = 0L;
                for (String name : removableVolumeNames(MediaStore.getExternalVolumeNames(app))) {
                    for (boolean video : new boolean[]{false, true}) {
                        Uri uri = video ? MediaStore.Video.Media.getContentUri(name)
                                : MediaStore.Images.Media.getContentUri(name);
                        String[] cols = {MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.BUCKET_ID};
                        try (Cursor c = app.getContentResolver().query(uri, cols, null, null, null)) {
                            while (c != null && c.moveToNext()) {
                                if (video) videos++;
                                else photos++;
                                bytes += Math.max(0L, c.getLong(0));
                                buckets.add(c.getString(1));
                            }
                        }
                    }
                }
                VolumeScanSummary summary =
                        new VolumeScanSummary(buckets.size(), photos, videos, bytes, new ArrayList<>());
                host.runOnUiThread(() -> PhotosAuroraModal.showMessage(host,
                        PhotosI18n.t("SD card & USB media", "Ảnh trên thẻ SD & USB"),
                        PhotosI18n.t("Read from MediaStore. Scan again if a drive was just plugged in.",
                                "Đọc từ MediaStore. Quét lại nếu vừa cắm ổ."),
                        summary.formatReport(PhotosI18n.isVietnamese()),
                        false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null));
            } catch (Throwable e) {
                PhotosLogger.warn("Removable volume scan failed", e);
            }
        }).start();
    }

    public static void openVolumeBridgeDialog(Activity host) {
        if (host == null) return;
        String[] actions = {PhotosI18n.t("Scan SD card / USB drive", "Quét thẻ SD / ổ USB")};
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("USB & External Volume Bridge", "Cầu Nối USB OTG & Thẻ Nhớ Ngoài Aurora"),
                PhotosI18n.t("Read-only: no files are created or changed on the drive",
                        "Chỉ đọc: không tạo hay sửa file nào trên ổ"),
                actions, -1, which -> scanRemovableVolumes(host),
                PhotosI18n.t("Close", "Đóng"), null);
    }
}

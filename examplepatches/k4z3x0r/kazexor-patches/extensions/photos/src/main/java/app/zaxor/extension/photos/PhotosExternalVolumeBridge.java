/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosExternalVolumeBridge.java
// Java / Android API 26+ / Independent KazeXor X0R USB OTG & External SD Volume 2-Phase Media Bridge (Zero Root, Pure SAF)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.widget.Toast;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PhotosExternalVolumeBridge {

    private static final int MAX_DEPTH = 6;
    private static final int MAX_ENTRIES = 8000;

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

    /**
     * Phase-1/Phase-2 BFS traversal of an authorized SAF tree URI (USB OTG pendrive or SD card).
     */
    public static VolumeScanSummary scanSafVolumeTree(Context ctx, Uri treeUri) {
        List<VolumeMediaEntry> found = new ArrayList<>();
        if (ctx == null || treeUri == null) {
            return new VolumeScanSummary(0, 0, 0, 0L, found);
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return new VolumeScanSummary(0, 0, 0, 0L, found);

        String rootDocId = DocumentsContract.getTreeDocumentId(treeUri);
        Deque<Object[]> queue = new ArrayDeque<>();
        queue.add(new Object[]{rootDocId, 0});

        int folders = 0;
        int photos = 0;
        int videos = 0;
        long totalBytes = 0L;

        String[] proj = new String[]{
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE
        };

        while (!queue.isEmpty() && found.size() < MAX_ENTRIES) {
            Object[] node = queue.poll();
            String docId = (String) node[0];
            int depth = (Integer) node[1];
            folders++;
            Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId);
            Cursor c = null;
            try {
                c = cr.query(childrenUri, proj, null, null, null);
                if (c != null) {
                    while (c.moveToNext() && found.size() < MAX_ENTRIES) {
                        String childId = c.getString(0);
                        String name = c.getString(1);
                        String mime = c.getString(2);
                        long size = c.isNull(3) ? 0L : c.getLong(3);
                        if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                            if (depth < MAX_DEPTH && name != null && !name.startsWith(".")) {
                                queue.add(new Object[]{childId, depth + 1});
                            }
                        } else if (isSupportedMediaMime(mime, name)) {
                            boolean vid = isVideoEntry(mime, name);
                            if (vid) videos++;
                            else photos++;
                            totalBytes += Math.max(0L, size);
                            Uri itemUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId);
                            found.add(new VolumeMediaEntry(itemUri.toString(), name, mime, size, vid));
                        }
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (c != null) {
                    try {
                        c.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return new VolumeScanSummary(folders, photos, videos, totalBytes, found);
    }

    public static void openVolumeBridgeDialog(Activity host) {
        if (host == null) return;
        String[] actions = {
                PhotosI18n.t("Scan USB OTG / External SD via SAF Picker", "Quét USB OTG / Thẻ nhớ SD gắn ngoài (SAF)"),
                PhotosI18n.t("View External Volume Indexing Guide", "Xem hướng dẫn đọc ảnh/video từ ổ USB ngoài")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("USB & External Volume Bridge", "Cầu Nối USB OTG & Thẻ Nhớ Ngoài Aurora"),
                PhotosI18n.t("2-phase zero-root SAF scanner for USB pendrives & SD cards",
                        "Quét 2 pha không cần root qua SAF cho USB OTG & thẻ nhớ SD"),
                actions, -1, which -> {
                    if (which == 0 && host instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) host).launchSafPickNoMediaTree();
                    } else {
                        PhotosAuroraModal.showMessage(host,
                                PhotosI18n.t("Aurora USB OTG Guide", "Hướng dẫn Cầu Nối USB OTG"),
                                PhotosI18n.t("Zero invasive permissions", "Không cần quyền bộ nhớ xâm lấn"),
                                PhotosI18n.t(
                                        "1. Plug in your USB OTG drive or SD card.\n2. Tap 'Scan USB OTG / External SD' and grant folder access.\n3. Aurora indexes photos/videos up to 6 folders deep without root.",
                                        "1. Cắm USB OTG hoặc thẻ SD vào máy.\n2. Chọn 'Quét USB OTG / Thẻ nhớ SD' và cấp quyền thư mục.\n3. Aurora tự quét ảnh/video sâu 6 tầng hoàn toàn không cần root."),
                                false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
                    }
                },
                PhotosI18n.t("Close", "Đóng"), null);
    }
}

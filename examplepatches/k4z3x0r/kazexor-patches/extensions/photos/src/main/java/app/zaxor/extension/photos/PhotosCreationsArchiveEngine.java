/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosCreationsArchiveEngine.java
// Java / Android API 26+ / Independent KazeXor Made-for-You & Creations Archive Scanner + Scoped Exporter

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PhotosCreationsArchiveEngine {

    public static final String EXPORT_SUBDIR = "Pictures/PhotosAurora-Creations";

    private PhotosCreationsArchiveEngine() {
    }

    public static final class CreationItem {
        public final long id;
        public final String displayName;
        public final String mimeType;
        public final long sizeBytes;
        public final boolean isVideo;
        public final String category;

        public CreationItem(long id, String displayName, String mimeType, long sizeBytes, boolean isVideo, String category) {
            this.id = id;
            this.displayName = displayName != null ? displayName : "";
            this.mimeType = mimeType != null ? mimeType : (isVideo ? "video/mp4" : "image/jpeg");
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.isVideo = isVideo;
            this.category = category != null ? category : "Creation";
        }
    }

    public static final class ArchiveSummary {
        public final List<CreationItem> items;
        public final long totalBytes;

        public ArchiveSummary(List<CreationItem> items, long totalBytes) {
            this.items = items;
            this.totalBytes = Math.max(0L, totalBytes);
        }
    }

    public static String classifyCreationFilename(String displayName, String relativePath) {
        String n = displayName != null ? displayName.toLowerCase(Locale.US) : "";
        String p = relativePath != null ? relativePath.toLowerCase(Locale.US) : "";
        if (n.contains("collage") || p.contains("collage")) return "Collage";
        if (n.contains("animation") || n.endsWith(".gif")) return "Animation";
        if (n.contains("cinematic") || n.contains("effects")) return "Cinematic";
        if (n.contains("movie") || n.contains("highlight_video")) return "Movie";
        if (n.contains("stylized") || n.contains("pop") || n.contains("made_for_you") || n.contains("creation")) {
            return "Made-for-You";
        }
        return null;
    }

    public static ArchiveSummary scanLocalCreations(Context ctx, int maxItems) {
        List<CreationItem> out = new ArrayList<>();
        if (ctx == null || maxItems <= 0) return new ArchiveSummary(out, 0L);
        long total = 0L;
        total += queryCollection(ctx.getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false, out, maxItems);
        if (out.size() < maxItems) {
            total += queryCollection(ctx.getContentResolver(), MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, out, maxItems);
        }
        return new ArchiveSummary(out, total);
    }

    private static long queryCollection(
            ContentResolver cr,
            Uri collection,
            boolean isVideo,
            List<CreationItem> out,
            int maxItems
    ) {
        long bytes = 0L;
        if (cr == null) return 0L;
        String[] proj = Build.VERSION.SDK_INT >= 29
                ? new String[]{
                        MediaStore.MediaColumns._ID,
                        MediaStore.MediaColumns.DISPLAY_NAME,
                        MediaStore.MediaColumns.MIME_TYPE,
                        MediaStore.MediaColumns.SIZE,
                        MediaStore.MediaColumns.RELATIVE_PATH
                }
                : new String[]{
                        MediaStore.MediaColumns._ID,
                        MediaStore.MediaColumns.DISPLAY_NAME,
                        MediaStore.MediaColumns.MIME_TYPE,
                        MediaStore.MediaColumns.SIZE
                };
        try (Cursor c = cr.query(collection, proj, null, null, MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
            if (c == null) return 0L;
            while (c.moveToNext() && out.size() < maxItems) {
                long id = c.getLong(0);
                String name = c.getString(1);
                String mime = c.getString(2);
                long sz = c.getLong(3);
                String rel = Build.VERSION.SDK_INT >= 29 ? c.getString(4) : "";
                if (rel != null && rel.contains("PhotosAurora-Creations")) continue;
                String cat = classifyCreationFilename(name, rel);
                if (cat != null) {
                    out.add(new CreationItem(id, name, mime, sz, isVideo, cat));
                    bytes += Math.max(0L, sz);
                }
            }
        } catch (Throwable t) {
            PhotosLogger.warn("Creations scan failed", t);
        }
        return bytes;
    }

    public static int exportCreationsBatch(Context ctx, List<CreationItem> items, int limit) {
        if (ctx == null || items == null || items.isEmpty()) return 0;
        ContentResolver cr = ctx.getContentResolver();
        int exported = 0;
        int cap = Math.min(items.size(), Math.max(1, limit));
        for (int i = 0; i < cap; i++) {
            CreationItem item = items.get(i);
            Uri srcUri = ContentUris.withAppendedId(
                    item.isVideo ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    item.id);
            if (copyToArchive(cr, srcUri, item)) {
                exported++;
            }
        }
        return exported;
    }

    private static boolean copyToArchive(ContentResolver cr, Uri srcUri, CreationItem item) {
        String safeName = item.displayName.isEmpty() ? ("creation_" + item.id + (item.isVideo ? ".mp4" : ".jpg")) : item.displayName;
        try (InputStream in = cr.openInputStream(srcUri)) {
            if (in == null) return false;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, safeName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, item.mimeType);
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, EXPORT_SUBDIR);
                Uri targetCollection = item.isVideo
                        ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                Uri dst = cr.insert(targetCollection, cv);
                if (dst == null) return false;
                try (OutputStream out = cr.openOutputStream(dst)) {
                    if (out == null) return false;
                    pipe(in, out);
                    return true;
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "PhotosAurora-Creations");
                if (!dir.exists() && !dir.mkdirs()) return false;
                File outFile = new File(dir, safeName);
                try (OutputStream out = new FileOutputStream(outFile)) {
                    pipe(in, out);
                    return true;
                }
            }
        } catch (Throwable t) {
            PhotosLogger.warn("Creations export failed: " + safeName, t);
            return false;
        }
    }

    private static void pipe(InputStream in, OutputStream out) throws Exception {
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
        }
        out.flush();
    }

    public static void openCreationsArchiveDialog(Activity host) {
        if (host == null) return;
        ArchiveSummary sum = scanLocalCreations(host, 60);
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.RESTORE_MADE_FOR_YOU_CREATIONS);
        int hits = PhotosHooks.getHitCount("restore_mfy_creations");
        double mb = sum.totalBytes / (1024.0 * 1024.0);
        String body = PhotosI18n.isVietnamese()
                ? String.format(Locale.US,
                        "• Khôi phục Made-for-You & Creations: %s (hits: %d)\n"
                                + "• Đã phát hiện trên máy: %d tệp Creation (%.1f MB)\n"
                                + "• Thư mục xuất an toàn: %s\n"
                                + "• Hỗ trợ: Collage, Animation/GIF, Cinematic, Movie & Saved Creations.",
                        active ? "ĐANG BẬT" : "ĐANG TẮT", hits, sum.items.size(), mb, EXPORT_SUBDIR)
                : String.format(Locale.US,
                        "• Restore Made-for-You & Creations: %s (hits: %d)\n"
                                + "• Local creations detected: %d items (%.1f MB)\n"
                                + "• Safe export folder: %s\n"
                                + "• Covers: Collage, Animation/GIF, Cinematic, Movie & Saved Creations.",
                        active ? "ACTIVE" : "OFF", hits, sum.items.size(), mb, EXPORT_SUBDIR);

        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("Creations & Made-for-You Archive", "Kho Creations & Dành Cho Bạn"),
                PhotosI18n.t("Restore classic Creations & export offline copies",
                        "Khôi phục Creations gốc & xuất bản sao ngoại tuyến"),
                body, false,
                PhotosI18n.t("Export All (" + sum.items.size() + ")", "Xuất tất cả (" + sum.items.size() + ")"),
                () -> {
                    int n = exportCreationsBatch(host, sum.items, 25);
                    Toast.makeText(host,
                            PhotosI18n.t("Exported " + n + " creations to " + EXPORT_SUBDIR,
                                    "Đã xuất " + n + " tệp Creation vào " + EXPORT_SUBDIR),
                            Toast.LENGTH_SHORT).show();
                },
                PhotosI18n.t("Close", "Đóng"), null, null, null);
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosAlbumAndAutoArchiveStudio.java
// Java / Android API 26+ / Clean-room Batch Album .ZIP Exporter (#265) & Pattern Auto-Archiver (#267)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Clean-room KazeXor Studio combining:
 * <ul>
 *   <li><b>Batch Album / Device Folder .ZIP Exporter</b> (Issue #265): Streams every image and video
 *       from any real device MediaStore folder/album into a standard {@code .zip} file in
 *       {@code Downloads/} with zero 50-photo picker cap.</li>
 *   <li><b>Pattern Auto-Archiver</b> (Issue #267): Configurable glob filename rules + folder scope
 *       that stays in-place when toggling/adding/removing rules (Issue #266 UX) and can preview or
 *       batch-archive matching media on demand.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosAlbumAndAutoArchiveStudio {

    public static final String KEY_AUTO_ARCHIVE_ENABLED = "photos_auto_archive_enabled";
    public static final String KEY_AUTO_ARCHIVE_PATTERNS = "photos_auto_archive_patterns";
    public static final String KEY_AUTO_ARCHIVE_FOLDERS = "photos_auto_archive_folders";
    public static final String KEY_ALBUM_ZIP_INCLUDE_VIDEOS = "photos_album_zip_include_videos";

    private static final int COPY_BUFFER_BYTES = 16 * 1024;
    private static final int MAX_ZIP_ITEMS_SAFETY_CAP = 5000;

    public static final class MediaItem {
        public final Uri uri;
        public final String displayName;
        public final String bucketName;
        public final long sizeBytes;
        public final boolean video;

        public MediaItem(Uri uri, String displayName, String bucketName, long sizeBytes, boolean video) {
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "media";
            this.bucketName = bucketName != null ? bucketName : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.video = video;
        }
    }

    private PhotosAlbumAndAutoArchiveStudio() {
    }

    // -------------------------------------------------------------------------
    // Persistence helpers
    // -------------------------------------------------------------------------

    public static boolean isAutoArchiveEnabled() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        return sp != null && sp.getBoolean(KEY_AUTO_ARCHIVE_ENABLED, false);
    }

    public static void setAutoArchiveEnabled(boolean enabled) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().putBoolean(KEY_AUTO_ARCHIVE_ENABLED, enabled).apply();
        }
    }

    public static boolean isAlbumZipIncludeVideos() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        return sp == null || sp.getBoolean(KEY_ALBUM_ZIP_INCLUDE_VIDEOS, true);
    }

    public static void setAlbumZipIncludeVideos(boolean include) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().putBoolean(KEY_ALBUM_ZIP_INCLUDE_VIDEOS, include).apply();
        }
    }

    public static Set<String> getConfiguredPatterns() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String raw = sp != null ? sp.getString(KEY_AUTO_ARCHIVE_PATTERNS, "") : "";
        return parseTokenCsv(raw);
    }

    public static void setConfiguredPatterns(Set<String> patterns) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        writeTokenCsv(sp, KEY_AUTO_ARCHIVE_PATTERNS, patterns);
    }

    public static void addPattern(String pattern) {
        String clean = sanitizePattern(pattern);
        if (clean.isEmpty()) return;
        Set<String> cur = new LinkedHashSet<>(getConfiguredPatterns());
        cur.add(clean);
        setConfiguredPatterns(cur);
    }

    public static Set<String> getConfiguredTargetFolders() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String raw = sp != null ? sp.getString(KEY_AUTO_ARCHIVE_FOLDERS, "") : "";
        return parseTokenCsv(raw);
    }

    public static void setConfiguredTargetFolders(Set<String> folders) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        writeTokenCsv(sp, KEY_AUTO_ARCHIVE_FOLDERS, folders);
    }

    public static String formatStudioBadge(boolean vi) {
        int rules = getConfiguredPatterns().size();
        boolean on = isAutoArchiveEnabled();
        if (vi) {
            return (on ? "BẬT" : "TẮT") + " \u2022 " + rules + " quy tắc";
        }
        return (on ? "ON" : "OFF") + " \u2022 " + rules + " rules";
    }

    public static String formatActiveListSummary(Set<String> items, String emptyLabel, int maxShown) {
        if (items == null || items.isEmpty()) return emptyLabel;
        List<String> list = new ArrayList<>(items);
        int limit = Math.max(1, Math.min(maxShown, list.size()));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i));
        }
        if (list.size() > limit) {
            sb.append(" (+").append(list.size() - limit).append(")");
        }
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Pure matching & ZIP utilities (unit-tested)
    // -------------------------------------------------------------------------

    static String sanitizePattern(String raw) {
        if (raw == null) return "";
        String s = raw.trim().replace(",", "").replace("\n", "").replace("\r", "");
        if (s.length() > 80) s = s.substring(0, 80);
        return s;
    }

    static Set<String> parseTokenCsv(String raw) {
        if (raw == null || raw.trim().isEmpty()) return Collections.emptySet();
        Set<String> out = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String clean = sanitizePattern(part);
            if (!clean.isEmpty()) out.add(clean);
        }
        return Collections.unmodifiableSet(out);
    }

    private static void writeTokenCsv(SharedPreferences sp, String key, Set<String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            sp.edit().remove(key).apply();
            return;
        }
        List<String> cleaned = new ArrayList<>();
        for (String t : tokens) {
            String c = sanitizePattern(t);
            if (!c.isEmpty() && !cleaned.contains(c)) {
                cleaned.add(c);
            }
        }
        if (cleaned.isEmpty()) {
            sp.edit().remove(key).apply();
        } else {
            sp.edit().putString(key, String.join(",", cleaned)).apply();
        }
    }

    /**
     * Case-insensitive glob matcher supporting {@code *} (any chars) and {@code ?} (single char).
     * Never uses {@code Pattern.compile} on raw user input, preventing regex DoS or syntax crashes.
     */
    public static boolean matchesGlob(String filename, String pattern) {
        if (filename == null || pattern == null) return false;
        String text = filename.toLowerCase(Locale.ROOT);
        String glob = pattern.trim().toLowerCase(Locale.ROOT);
        if (glob.isEmpty()) return false;

        int ti = 0, pi = 0;
        int starIdx = -1, matchIdx = 0;
        int tLen = text.length(), pLen = glob.length();
        while (ti < tLen) {
            if (pi < pLen && (glob.charAt(pi) == '?' || glob.charAt(pi) == text.charAt(ti))) {
                ti++;
                pi++;
            } else if (pi < pLen && glob.charAt(pi) == '*') {
                starIdx = pi;
                matchIdx = ti;
                pi++;
            } else if (starIdx != -1) {
                pi = starIdx + 1;
                matchIdx++;
                ti = matchIdx;
            } else {
                return false;
            }
        }
        while (pi < pLen && glob.charAt(pi) == '*') {
            pi++;
        }
        return pi == pLen;
    }

    public static boolean matchesAnyPattern(String filename, Set<String> patterns) {
        if (filename == null || patterns == null || patterns.isEmpty()) return false;
        for (String pat : patterns) {
            if (matchesGlob(filename, pat)) return true;
        }
        return false;
    }

    public static String sanitizeZipBaseName(String albumName) {
        if (albumName == null || albumName.trim().isEmpty()) return "Album";
        String cleaned = albumName.trim().replaceAll("[^a-zA-Z0-9._-]+", "_");
        while (cleaned.startsWith("_")) cleaned = cleaned.substring(1);
        while (cleaned.endsWith("_")) cleaned = cleaned.substring(0, cleaned.length() - 1);
        if (cleaned.isEmpty()) return "Album";
        return cleaned.length() > 40 ? cleaned.substring(0, 40) : cleaned;
    }

    public static String uniqueZipEntryName(String rawName, Set<String> usedNames) {
        String base = rawName == null ? "item" : rawName.replace('\\', '/');
        int slash = base.lastIndexOf('/');
        if (slash >= 0) base = base.substring(slash + 1);
        base = base.trim();
        if (base.isEmpty() || ".".equals(base) || "..".equals(base)) base = "item";

        if (usedNames == null) return base;
        String candidate = base;
        int dot = base.lastIndexOf('.');
        String stem = dot > 0 ? base.substring(0, dot) : base;
        String ext = dot > 0 ? base.substring(dot) : "";
        int seq = 1;
        while (usedNames.contains(candidate.toLowerCase(Locale.ROOT))) {
            candidate = stem + "_" + seq + ext;
            seq++;
        }
        usedNames.add(candidate.toLowerCase(Locale.ROOT));
        return candidate;
    }

    /**
     * Writes named byte payloads into a standard ZIP stream with unique entry names.
     * Used by unit tests and offline archival routines.
     */
    public static int writeEntriesToZip(OutputStream out, Map<String, byte[]> entries) throws IOException {
        if (out == null || entries == null || entries.isEmpty()) return 0;
        Set<String> used = new HashSet<>();
        int count = 0;
        try (ZipOutputStream zos = new ZipOutputStream(out)) {
            for (Map.Entry<String, byte[]> e : entries.entrySet()) {
                byte[] data = e.getValue();
                if (data == null) continue;
                String name = uniqueZipEntryName(e.getKey(), used);
                zos.putNextEntry(new ZipEntry(name));
                zos.write(data);
                zos.closeEntry();
                count++;
            }
            zos.finish();
        }
        return count;
    }

    // -------------------------------------------------------------------------
    // Issue #265: Batch Album / Device Folder .ZIP Exporter UI & Engine
    // -------------------------------------------------------------------------

    public static void openAlbumZipExporter(final Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        Toast.makeText(host,
                PhotosI18n.t("Scanning device albums & folders\u2026", "Đang quét album & thư mục trên máy\u2026"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        new Thread(() -> {
            final List<PhotosTimelineFilter.DeviceFolder> folders = PhotosTimelineFilter.scanDeviceMediaFolders(appCtx);
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                if (folders.isEmpty()) {
                    Toast.makeText(host,
                            PhotosI18n.t("No device albums found (grant media read permission first).",
                                    "Không tìm thấy thư mục ảnh/video (kiểm tra quyền đọc bộ nhớ)."),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                showAlbumZipPickerDialog(host, folders);
            });
        }, "PhotosX0R-ZipFolderScan").start();
    }

    private static void showAlbumZipPickerDialog(final Activity host, final List<PhotosTimelineFilter.DeviceFolder> folders) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        final boolean includeVideos = isAlbumZipIncludeVideos();
        final int n = Math.min(folders.size(), 40);
        String[] actions = new String[n + 1];
        actions[0] = PhotosI18n.t(
                "Include Videos in Album .ZIP: " + (includeVideos ? "ON" : "OFF") + " (Tap to toggle)",
                "Gồm cả Video trong file .ZIP: " + (includeVideos ? "BẬT" : "TẮT") + " (Chạm để đổi)");
        for (int i = 0; i < n; i++) {
            PhotosTimelineFilter.DeviceFolder df = folders.get(i);
            actions[i + 1] = df.displayName + " (" + df.itemCount + PhotosI18n.t(" items)", " mục)");
        }
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("Batch Album .ZIP Exporter", "Xuất trọn bộ Album ra .ZIP"),
                PhotosI18n.t("Pick any folder to stream all photos/videos into Downloads/*.zip (no 50-item cap)",
                        "Chọn thư mục bất kỳ để đóng gói toàn bộ ảnh/video vào Downloads/*.zip (không giới hạn 50 ảnh)"),
                actions, which -> {
                    if (which == 0) {
                        setAlbumZipIncludeVideos(!includeVideos);
                        showAlbumZipPickerDialog(host, folders);
                        return;
                    }
                    int idx = which - 1;
                    if (idx >= 0 && idx < n) {
                        PhotosTimelineFilter.DeviceFolder chosen = folders.get(idx);
                        exportFolderToDownloadsZip(host, chosen.bucketId, chosen.displayName, includeVideos);
                    }
                });
    }

    private static void exportFolderToDownloadsZip(
            final Activity host,
            final String bucketId,
            final String albumName,
            final boolean includeVideos) {
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        Toast.makeText(host,
                PhotosI18n.t("Archiving '" + albumName + "' to Downloads/*.zip\u2026",
                        "Đang nén '" + albumName + "' vào Downloads/*.zip\u2026"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<MediaItem> items = queryMediaByBucket(appCtx, bucketId, includeVideos);
            exportMediaItemsToDownloadsZip(host, appCtx, items, albumName);
        }, "PhotosX0R-AlbumZipExport").start();
    }

    private static List<MediaItem> queryMediaByBucket(Context ctx, String bucketId, boolean includeVideos) {
        List<MediaItem> out = new ArrayList<>();
        if (ctx == null || bucketId == null || bucketId.isEmpty()) return out;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return out;
        queryMediaUri(cr, MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                MediaStore.MediaColumns.BUCKET_ID + " = ?", new String[]{bucketId}, false, out);
        if (includeVideos) {
            queryMediaUri(cr, MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    MediaStore.MediaColumns.BUCKET_ID + " = ?", new String[]{bucketId}, true, out);
        }
        return out;
    }

    private static List<MediaItem> queryMatchingMediaByPatterns(
            Context ctx,
            Set<String> patterns,
            Set<String> folderFilter,
            boolean includeVideos) {
        List<MediaItem> matched = new ArrayList<>();
        if (ctx == null || patterns == null || patterns.isEmpty()) return matched;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return matched;

        Set<String> folderLower = new HashSet<>();
        if (folderFilter != null) {
            for (String f : folderFilter) {
                folderLower.add(f.toLowerCase(Locale.ROOT));
            }
        }

        List<MediaItem> all = new ArrayList<>();
        queryMediaUri(cr, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null, null, false, all);
        if (includeVideos) {
            queryMediaUri(cr, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null, null, true, all);
        }
        for (MediaItem item : all) {
            if (!folderLower.isEmpty() && !folderLower.contains(item.bucketName.toLowerCase(Locale.ROOT))) {
                continue;
            }
            if (matchesAnyPattern(item.displayName, patterns)) {
                matched.add(item);
                if (matched.size() >= MAX_ZIP_ITEMS_SAFETY_CAP) break;
            }
        }
        return matched;
    }

    private static void queryMediaUri(
            ContentResolver cr,
            Uri baseUri,
            String selection,
            String[] selectionArgs,
            boolean video,
            List<MediaItem> out) {
        String[] projection = {
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.BUCKET_DISPLAY_NAME,
                MediaStore.MediaColumns.SIZE
        };
        try (Cursor c = cr.query(baseUri, projection, selection, selectionArgs,
                MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
            if (c == null) return;
            int idCol = c.getColumnIndex(MediaStore.MediaColumns._ID);
            int nameCol = c.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
            int bucketCol = c.getColumnIndex(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME);
            int sizeCol = c.getColumnIndex(MediaStore.MediaColumns.SIZE);
            while (c.moveToNext() && out.size() < MAX_ZIP_ITEMS_SAFETY_CAP) {
                if (idCol < 0) continue;
                long id = c.getLong(idCol);
                String name = nameCol >= 0 ? c.getString(nameCol) : ("item_" + id);
                String bucket = bucketCol >= 0 ? c.getString(bucketCol) : "";
                long size = sizeCol >= 0 ? c.getLong(sizeCol) : 0L;
                Uri itemUri = ContentUris.withAppendedId(baseUri, id);
                out.add(new MediaItem(itemUri, name, bucket, size, video));
            }
        } catch (Throwable e) {
            PhotosLogger.warn("MediaStore query failed for " + baseUri, e);
        }
    }

    private static void exportMediaItemsToDownloadsZip(
            final Activity host,
            final Context appCtx,
            final List<MediaItem> items,
            final String labelName) {
        if (items == null || items.isEmpty()) {
            host.runOnUiThread(() -> {
                if (!host.isFinishing() && !host.isDestroyed()) {
                    Toast.makeText(host,
                            PhotosI18n.t("No readable media items found to archive.",
                                    "Không tìm thấy ảnh/video nào để đóng gói."),
                            Toast.LENGTH_LONG).show();
                }
            });
            return;
        }
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        final String zipFileName = "PhotosAurora_" + sanitizeZipBaseName(labelName) + "_" + ts + ".zip";
        ContentResolver cr = appCtx.getContentResolver();

        OutputStream rawOut = null;
        Uri createdDownloadUri = null;
        File legacyOutFile = null;
        int writtenCount = 0;
        long totalBytes = 0L;

        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, zipFileName);
                cv.put(MediaStore.Downloads.MIME_TYPE, "application/zip");
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                createdDownloadUri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (createdDownloadUri == null) {
                    throw new IOException("MediaStore.Downloads insert returned null");
                }
                rawOut = cr.openOutputStream(createdDownloadUri);
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (dir != null && !dir.exists()) dir.mkdirs();
                legacyOutFile = new File(dir, zipFileName);
                rawOut = new FileOutputStream(legacyOutFile);
            }
            if (rawOut == null) throw new IOException("Cannot open ZIP output stream");

            Set<String> usedNames = new HashSet<>();
            byte[] buf = new byte[COPY_BUFFER_BYTES];
            try (ZipOutputStream zos = new ZipOutputStream(rawOut)) {
                for (MediaItem item : items) {
                    try (InputStream in = cr.openInputStream(item.uri)) {
                        if (in == null) continue;
                        String entryName = uniqueZipEntryName(item.displayName, usedNames);
                        zos.putNextEntry(new ZipEntry(entryName));
                        int r;
                        while ((r = in.read(buf)) != -1) {
                            zos.write(buf, 0, r);
                            totalBytes += r;
                        }
                        zos.closeEntry();
                        writtenCount++;
                    } catch (Throwable itemErr) {
                        PhotosLogger.warn("Skipped unreadable item during album ZIP: " + item.displayName, itemErr);
                    }
                }
                zos.finish();
            }
            PhotosHooks.recordHit("album_batch_zip_export");

            final int finalCount = writtenCount;
            final String mbStr = String.format(Locale.US, "%.2f MB", totalBytes / (1024.0 * 1024.0));
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                PhotosAuroraModal.showMessage(host,
                        PhotosI18n.t("Album .ZIP Export Complete", "Đã xuất xong Album .ZIP"),
                        PhotosI18n.t("Saved to Downloads/" + zipFileName, "Đã lưu tại Downloads/" + zipFileName),
                        PhotosI18n.t(
                                "Archived " + finalCount + " media files (" + mbStr + ") into:\nDownloads/" + zipFileName,
                                "Đã nén " + finalCount + " ảnh/video (" + mbStr + ") vào:\nDownloads/" + zipFileName),
                        false,
                        PhotosI18n.t("Done", "Xong"), null,
                        null, null, null, null);
            });
        } catch (Throwable e) {
            PhotosLogger.warn("Batch album ZIP export failed", e);
            if (createdDownloadUri != null) {
                try { cr.delete(createdDownloadUri, null, null); } catch (Throwable ignored) {}
            }
            if (legacyOutFile != null && legacyOutFile.exists()) {
                try { legacyOutFile.delete(); } catch (Throwable ignored) {}
            }
            final String errMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            host.runOnUiThread(() -> {
                if (!host.isFinishing() && !host.isDestroyed()) {
                    Toast.makeText(host,
                            PhotosI18n.t("ZIP export failed: " + errMsg, "Xuất .ZIP thất bại: " + errMsg),
                            Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    // -------------------------------------------------------------------------
    // Issue #267: Pattern Auto-Archiver Studio UI (in-place refresh, #266 UX)
    // -------------------------------------------------------------------------

    public static void openAutoArchiveStudio(final Activity host, final Runnable onStateChanged) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        final boolean enabled = isAutoArchiveEnabled();
        final Set<String> patterns = getConfiguredPatterns();
        final Set<String> targetFolders = getConfiguredTargetFolders();

        String patSummary = formatActiveListSummary(patterns,
                PhotosI18n.t("none yet", "chưa có"), 4);
        String folderSummary = formatActiveListSummary(targetFolders,
                PhotosI18n.t("All folders", "Mọi thư mục"), 3);

        String subtitle = PhotosI18n.t(
                "Patterns: " + patSummary + "  \u2022  Scope: " + folderSummary,
                "Mẫu tên: " + patSummary + "  \u2022  Phạm vi: " + folderSummary);

        String[] actions = {
                PhotosI18n.t("Auto-Archive Rules: " + (enabled ? "ON" : "OFF") + " (Tap to toggle)",
                        "Quy tắc Tự động Lưu trữ: " + (enabled ? "BẬT" : "TẮT") + " (Chạm để đổi)"),
                PhotosI18n.t("Add Filename Pattern (e.g. Screenshot*, Private*, WA_*)",
                        "Thêm mẫu tên tệp (vd: Screenshot*, Private*, WA_*)"),
                PhotosI18n.t("View / Remove Patterns (" + patterns.size() + ")",
                        "Xem / Xóa mẫu tên đã thêm (" + patterns.size() + ")"),
                PhotosI18n.t("Select Target Folders (" + (targetFolders.isEmpty() ? "All" : String.valueOf(targetFolders.size())) + ")",
                        "Chọn thư mục áp dụng (" + (targetFolders.isEmpty() ? "Tất cả" : String.valueOf(targetFolders.size())) + ")"),
                PhotosI18n.t("Preview Matching Media Now",
                        "Quét thử ảnh/video khớp quy tắc ngay"),
                PhotosI18n.t("Archive All Matching Items to Downloads/*.zip",
                        "Đóng gói toàn bộ ảnh/video khớp vào Downloads/*.zip")
        };

        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("Pattern Auto-Archiver Studio", "Tự Động Lưu Trữ Theo Mẫu Tên"),
                subtitle,
                actions, which -> {
                    if (which == 0) {
                        setAutoArchiveEnabled(!enabled);
                        if (onStateChanged != null) onStateChanged.run();
                        openAutoArchiveStudio(host, onStateChanged);
                    } else if (which == 1) {
                        promptAddPattern(host, onStateChanged);
                    } else if (which == 2) {
                        openRemovePatternsDialog(host, onStateChanged);
                    } else if (which == 3) {
                        openTargetFolderPicker(host, onStateChanged);
                    } else if (which == 4) {
                        runPatternPreview(host, onStateChanged);
                    } else if (which == 5) {
                        runPatternArchiveToZip(host);
                    }
                });
    }

    private static void promptAddPattern(final Activity host, final Runnable onStateChanged) {
        PhotosAuroraModal.showInput(host,
                PhotosI18n.t("Add Filename Pattern", "Thêm mẫu tên tệp"),
                PhotosI18n.t("Supports * (any chars) and ? (1 char), case-insensitive",
                        "Hỗ trợ * (mọi ký tự) và ? (1 ký tự), không phân biệt hoa thường"),
                "Screenshot*, Private*, *receipt*", "", 0, 80,
                PhotosI18n.t("Add", "Thêm"), raw -> {
                    if (raw != null && !raw.trim().isEmpty()) {
                        for (String part : raw.split(",")) {
                            addPattern(part);
                        }
                        setAutoArchiveEnabled(true);
                        if (onStateChanged != null) onStateChanged.run();
                    }
                    openAutoArchiveStudio(host, onStateChanged);
                });
    }

    private static void openRemovePatternsDialog(final Activity host, final Runnable onStateChanged) {
        final List<String> list = new ArrayList<>(getConfiguredPatterns());
        if (list.isEmpty()) {
            Toast.makeText(host,
                    PhotosI18n.t("No patterns added yet.", "Chưa có mẫu tên nào."),
                    Toast.LENGTH_SHORT).show();
            openAutoArchiveStudio(host, onStateChanged);
            return;
        }
        final String[] labels = list.toArray(new String[0]);
        final boolean[] checked = new boolean[list.size()];
        for (int i = 0; i < checked.length; i++) checked[i] = true;

        PhotosAuroraModal.showMultiChoice(host,
                PhotosI18n.t("Active Filename Patterns", "Các mẫu tên đang hoạt động"),
                PhotosI18n.t("Uncheck any pattern to remove it", "Bỏ tick mẫu tên để xóa"),
                labels, checked, PhotosI18n.t("Save", "Lưu"), result -> {
                    Set<String> kept = new LinkedHashSet<>();
                    for (int i = 0; i < list.size(); i++) {
                        if (result[i]) kept.add(list.get(i));
                    }
                    setConfiguredPatterns(kept);
                    if (onStateChanged != null) onStateChanged.run();
                    openAutoArchiveStudio(host, onStateChanged);
                });
    }

    private static void openTargetFolderPicker(final Activity host, final Runnable onStateChanged) {
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        Toast.makeText(host,
                PhotosI18n.t("Scanning folders\u2026", "Đang quét thư mục\u2026"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final List<PhotosTimelineFilter.DeviceFolder> folders = PhotosTimelineFilter.scanDeviceMediaFolders(appCtx);
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                if (folders.isEmpty()) {
                    Toast.makeText(host,
                            PhotosI18n.t("No MediaStore folders found.", "Không tìm thấy thư mục MediaStore."),
                            Toast.LENGTH_SHORT).show();
                    openAutoArchiveStudio(host, onStateChanged);
                    return;
                }
                Set<String> current = getConfiguredTargetFolders();
                final int n = Math.min(folders.size(), 40);
                final String[] labels = new String[n];
                final boolean[] checked = new boolean[n];
                for (int i = 0; i < n; i++) {
                    PhotosTimelineFilter.DeviceFolder df = folders.get(i);
                    labels[i] = df.displayName + " (" + df.itemCount + ")";
                    checked[i] = current.contains(df.displayName);
                }
                PhotosAuroraModal.showMultiChoice(host,
                        PhotosI18n.t("Target Folders (Empty = All)", "Thư mục áp dụng (Trống = Tất cả)"),
                        PhotosI18n.t("Check folders to restrict pattern scanning", "Tick thư mục để giới hạn phạm vi quét"),
                        labels, checked, PhotosI18n.t("Apply", "Áp dụng"), result -> {
                            Set<String> next = new LinkedHashSet<>();
                            for (int i = 0; i < n; i++) {
                                if (result[i]) next.add(folders.get(i).displayName);
                            }
                            setConfiguredTargetFolders(next);
                            if (onStateChanged != null) onStateChanged.run();
                            openAutoArchiveStudio(host, onStateChanged);
                        });
            });
        }, "PhotosX0R-AutoArchiveFolderScan").start();
    }

    private static void runPatternPreview(final Activity host, final Runnable onStateChanged) {
        final Set<String> patterns = getConfiguredPatterns();
        if (patterns.isEmpty()) {
            Toast.makeText(host,
                    PhotosI18n.t("Add at least one pattern first.", "Hãy thêm ít nhất một mẫu tên trước."),
                    Toast.LENGTH_SHORT).show();
            openAutoArchiveStudio(host, onStateChanged);
            return;
        }
        final Set<String> scopeFolders = getConfiguredTargetFolders();
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        Toast.makeText(host,
                PhotosI18n.t("Scanning MediaStore\u2026", "Đang quét MediaStore\u2026"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final List<MediaItem> matched = queryMatchingMediaByPatterns(appCtx, patterns, scopeFolders, true);
            long totalBytes = 0L;
            StringBuilder preview = new StringBuilder();
            int show = Math.min(matched.size(), 25);
            for (int i = 0; i < matched.size(); i++) {
                totalBytes += matched.get(i).sizeBytes;
                if (i < show) {
                    MediaItem m = matched.get(i);
                    preview.append("\u2022 ").append(m.displayName);
                    if (!m.bucketName.isEmpty()) preview.append("  [").append(m.bucketName).append("]");
                    preview.append("\n");
                }
            }
            if (matched.size() > show) {
                preview.append("... +").append(matched.size() - show).append(" more");
            }
            final String mbStr = String.format(Locale.US, "%.2f MB", totalBytes / (1024.0 * 1024.0));
            final String body = matched.isEmpty()
                    ? PhotosI18n.t("No media files matched your active patterns.", "Không có ảnh/video nào khớp mẫu tên hiện tại.")
                    : preview.toString();
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                PhotosAuroraModal.showMessage(host,
                        PhotosI18n.t("Pattern Match Preview (" + matched.size() + ")",
                                "Kết quả quét mẫu tên (" + matched.size() + ")"),
                        PhotosI18n.t("Total size: " + mbStr, "Tổng dung lượng: " + mbStr),
                        body, true,
                        PhotosI18n.t("Back", "Quay lại"), () -> openAutoArchiveStudio(host, onStateChanged),
                        PhotosI18n.t("Close", "Đóng"), null, null, null);
            });
        }, "PhotosX0R-PatternPreview").start();
    }

    private static void runPatternArchiveToZip(final Activity host) {
        final Set<String> patterns = getConfiguredPatterns();
        if (patterns.isEmpty()) {
            Toast.makeText(host,
                    PhotosI18n.t("Add at least one pattern first.", "Hãy thêm ít nhất một mẫu tên trước."),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        final Set<String> scopeFolders = getConfiguredTargetFolders();
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        Toast.makeText(host,
                PhotosI18n.t("Archiving matching media to Downloads/*.zip\u2026",
                        "Đang nén ảnh/video khớp vào Downloads/*.zip\u2026"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<MediaItem> matched = queryMatchingMediaByPatterns(appCtx, patterns, scopeFolders, true);
            exportMediaItemsToDownloadsZip(host, appCtx, matched, "AutoArchive");
        }, "PhotosX0R-PatternZip").start();
    }
}

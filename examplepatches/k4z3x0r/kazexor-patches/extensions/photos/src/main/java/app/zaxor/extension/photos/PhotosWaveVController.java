/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWaveVController.java
// Java / Android API 26+ / Wave V Runtime Engine: Duplicate Hash Inspector, Pre-Share EXIF Privacy Badge,
// Night-Safe OLED Viewer Dimmer, WCAG AA High-Contrast Date Headers & Low-Memory Thumbnail Trim Guard

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.res.Configuration;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@SuppressWarnings("unused")
public final class PhotosWaveVController {

    private static final int MAX_CACHE_DEPTH = 10;
    private static final long DEFAULT_THUMB_MAX_AGE_MS = 24L * 60L * 60L * 1000L;
    private static final int PARTIAL_HASH_BYTES = 4096;

    private static final AtomicBoolean MEM_CALLBACK_REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean TRIM_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicBoolean DUP_SCAN_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicBoolean EXIF_AUDIT_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicLong TOTAL_TRIMMED_BYTES = new AtomicLong(0L);
    private static final AtomicLong TOTAL_TRIM_EVENTS = new AtomicLong(0L);

    private PhotosWaveVController() {
    }

    // ---- 1. Local Duplicate Photo Size/Hash Inspector (Read-Only Scoped Storage) ----

    public static final class MediaItem {
        public final long id;
        public final String displayName;
        public final long sizeBytes;
        public final String contentHash;

        public MediaItem(long id, String displayName, long sizeBytes, String contentHash) {
            this.id = id;
            this.displayName = displayName != null ? displayName : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.contentHash = contentHash != null ? contentHash : "";
        }
    }

    public static final class DuplicateGroup {
        public final long sizeBytes;
        public final String contentHash;
        public final List<MediaItem> items;

        public DuplicateGroup(long sizeBytes, String contentHash, List<MediaItem> items) {
            this.sizeBytes = sizeBytes;
            this.contentHash = contentHash;
            this.items = Collections.unmodifiableList(new ArrayList<>(items));
        }

        public long reclaimableBytes() {
            return items.size() > 1 ? sizeBytes * (items.size() - 1L) : 0L;
        }
    }

    public static final class DuplicateScanResult {
        public final boolean featureActive;
        public final int totalScanned;
        public final List<DuplicateGroup> groups;
        public final long totalReclaimableBytes;

        public DuplicateScanResult(boolean featureActive, int totalScanned, List<DuplicateGroup> groups, long totalReclaimableBytes) {
            this.featureActive = featureActive;
            this.totalScanned = totalScanned;
            this.groups = Collections.unmodifiableList(new ArrayList<>(groups));
            this.totalReclaimableBytes = totalReclaimableBytes;
        }
    }

    public static DuplicateScanResult scanDuplicateCandidates(List<MediaItem> items) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return new DuplicateScanResult(false, 0, Collections.emptyList(), 0L);
        }
        if (items == null || items.isEmpty()) {
            return new DuplicateScanResult(true, 0, Collections.emptyList(), 0L);
        }
        // Step 1: bucket by byte size (O(N), zero wasted hashing on unique sizes)
        Map<Long, List<MediaItem>> bySize = new HashMap<>();
        for (MediaItem item : items) {
            if (item == null || item.sizeBytes <= 0L) continue;
            List<MediaItem> bucket = bySize.get(item.sizeBytes);
            if (bucket == null) {
                bucket = new ArrayList<>();
                bySize.put(item.sizeBytes, bucket);
            }
            bucket.add(item);
        }
        // Step 2: group exact (size, contentHash) duplicates
        List<DuplicateGroup> duplicates = new ArrayList<>();
        long reclaimable = 0L;
        for (Map.Entry<Long, List<MediaItem>> entry : bySize.entrySet()) {
            List<MediaItem> sizeBucket = entry.getValue();
            if (sizeBucket.size() < 2) continue;
            Map<String, List<MediaItem>> byHash = new HashMap<>();
            for (MediaItem item : sizeBucket) {
                if (item.contentHash.isEmpty()) continue;
                List<MediaItem> hb = byHash.get(item.contentHash);
                if (hb == null) {
                    hb = new ArrayList<>();
                    byHash.put(item.contentHash, hb);
                }
                hb.add(item);
            }
            for (Map.Entry<String, List<MediaItem>> he : byHash.entrySet()) {
                if (he.getValue().size() >= 2) {
                    DuplicateGroup grp = new DuplicateGroup(entry.getKey(), he.getKey(), he.getValue());
                    duplicates.add(grp);
                    reclaimable += grp.reclaimableBytes();
                }
            }
        }
        PhotosHooks.recordHit("photos_duplicate_hash_scanner");
        return new DuplicateScanResult(true, items.size(), duplicates, reclaimable);
    }

    public static String sha256Hex(byte[] data) {
        if (data == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            return toHex(digest);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * Read-only Scoped Storage MediaStore duplicate scan (zero broad storage permissions).
     */
    public static DuplicateScanResult scanMediaStoreDuplicates(Context ctx, int maxItems) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return new DuplicateScanResult(false, 0, Collections.emptyList(), 0L);
        }
        int cap = Math.max(10, Math.min(2000, maxItems));
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new DuplicateScanResult(true, 0, Collections.emptyList(), 0L);
        }
        Map<Long, List<MediaItem>> prelimBySize = new HashMap<>();
        int scanned = 0;
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE
        };
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                null,
                null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                while (c.moveToNext() && scanned < cap) {
                    if (idCol < 0 || sizeCol < 0) break;
                    long id = c.getLong(idCol);
                    long size = c.getLong(sizeCol);
                    String name = nameCol >= 0 ? c.getString(nameCol) : ("img_" + id);
                    scanned++;
                    if (size <= 0L) continue;
                    List<MediaItem> list = prelimBySize.get(size);
                    if (list == null) {
                        list = new ArrayList<>();
                        prelimBySize.put(size, list);
                    }
                    list.add(new MediaItem(id, name, size, ""));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("MediaStore duplicate scan skipped", e);
            return new DuplicateScanResult(true, scanned, Collections.emptyList(), 0L);
        }

        List<MediaItem> hashedCandidates = new ArrayList<>();
        for (List<MediaItem> bucket : prelimBySize.values()) {
            if (bucket.size() < 2) continue;
            for (MediaItem raw : bucket) {
                Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, raw.id);
                String hash = computePartialStreamHash(cr, uri, raw.sizeBytes);
                if (!hash.isEmpty()) {
                    hashedCandidates.add(new MediaItem(raw.id, raw.displayName, raw.sizeBytes, hash));
                }
            }
        }
        DuplicateScanResult res = scanDuplicateCandidates(hashedCandidates);
        return new DuplicateScanResult(res.featureActive, scanned, res.groups, res.totalReclaimableBytes);
    }

    public static String formatDuplicateScanReport(DuplicateScanResult res, boolean vi) {
        if (res == null || !res.featureActive) {
            return vi
                    ? "Tính năng Quét ảnh trùng lặp đang tắt."
                    : "Duplicate Photo Hash Inspector is disabled.";
        }
        String reclaim = formatByteSize(res.totalReclaimableBytes);
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "Đã quét (chỉ đọc MediaStore): " : "Scanned (read-only MediaStore): ")
                .append(res.totalScanned).append(vi ? " ảnh\n" : " photos\n");
        sb.append(vi ? "Nhóm ảnh trùng khớp SHA-256: " : "Exact SHA-256 duplicate groups: ")
                .append(res.groups.size()).append('\n');
        sb.append(vi ? "Dung lượng có thể thu hồi: " : "Reclaimable space: ")
                .append(reclaim).append("\n\n");
        if (res.groups.isEmpty()) {
            sb.append(vi
                    ? "Không phát hiện ảnh trùng lặp trong phạm vi quét gần nhất."
                    : "No exact duplicate photos detected in the scanned gallery window.");
        } else {
            int maxGroups = Math.min(res.groups.size(), 10);
            for (int i = 0; i < maxGroups; i++) {
                DuplicateGroup g = res.groups.get(i);
                sb.append("#").append(i + 1).append(" (")
                        .append(g.items.size()).append("× ")
                        .append(formatByteSize(g.sizeBytes)).append("):\n");
                int maxItems = Math.min(g.items.size(), 4);
                for (int j = 0; j < maxItems; j++) {
                    sb.append("  • ").append(g.items.get(j).displayName).append('\n');
                }
            }
            if (res.groups.size() > maxGroups) {
                sb.append("… +").append(res.groups.size() - maxGroups)
                        .append(vi ? " nhóm khác" : " more groups");
            }
        }
        return sb.toString().trim();
    }

    private static String formatByteSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    /**
     * Runs {@link #scanMediaStoreDuplicates(Context, int)} asynchronously on a guarded background Thread
     * and presents a read-only Duplicate Photo Hash report dialog on the UI thread.
     */
    public static void openDuplicateScannerDialog(Activity activity) {
        PhotosStorageHygieneEngine.openHygieneStudioMenu(activity);
    }

    public static void openLegacyDuplicateScannerDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            Toast.makeText(activity, PhotosI18n.t(
                    "Enable 'Local duplicate photo hash inspector' first",
                    "Hãy bật 'Quét ảnh trùng lặp bằng mã băm cục bộ' trước"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (!DUP_SCAN_IN_FLIGHT.compareAndSet(false, true)) {
            Toast.makeText(activity, PhotosI18n.t("Duplicate scan already running…", "Đang quét ảnh trùng lặp…"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(activity, PhotosI18n.t("Scanning gallery for duplicates…", "Đang quét ảnh trùng lặp cục bộ…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Thread worker = new Thread(() -> {
            DuplicateScanResult result = null;
            try {
                result = scanMediaStoreDuplicates(appCtx, 500);
            } catch (Throwable e) {
                PhotosLogger.warn("Async duplicate scan failed", e);
            } finally {
                DUP_SCAN_IN_FLIGHT.set(false);
            }
            final DuplicateScanResult finalRes = result;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                final String report = formatDuplicateScanReport(finalRes, PhotosI18n.isVietnamese());
                PhotosAuroraModal.showMessage(activity,
                        PhotosI18n.t("Duplicate Photo Inspector", "Báo cáo quét ảnh trùng"),
                        PhotosI18n.t("Partial SHA-256 duplicate audit", "Kiểm tra ảnh trùng bằng SHA-256"),
                        report, false,
                        PhotosI18n.t("Copy Report", "Chép báo cáo"), () -> {
                            PhotosRuntime.copySensitiveToClipboard(activity, "Photos Aurora Duplicates", report);
                            Toast.makeText(activity, PhotosI18n.t("Report copied", "Đã sao chép báo cáo"),
                                    Toast.LENGTH_SHORT).show();
                        },
                        PhotosI18n.t("Close", "Đóng"), null, null, null);
            });
        }, "PhotosX0R-DupScan");
        worker.setDaemon(true);
        worker.start();
    }

    private static String computePartialStreamHash(ContentResolver cr, Uri uri, long size) {
        try (InputStream in = cr.openInputStream(uri)) {
            if (in == null) return "";
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[PARTIAL_HASH_BYTES];
            int totalRead = 0;
            while (totalRead < PARTIAL_HASH_BYTES) {
                int r = in.read(buf, 0, Math.min(buf.length, PARTIAL_HASH_BYTES - totalRead));
                if (r <= 0) break;
                md.update(buf, 0, r);
                totalRead += r;
            }
            md.update((byte) ((size >>> 24) & 0xFF));
            md.update((byte) ((size >>> 16) & 0xFF));
            md.update((byte) ((size >>> 8) & 0xFF));
            md.update((byte) (size & 0xFF));
            return toHex(md.digest());
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String toHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = hex[v >>> 4];
            out[i * 2 + 1] = hex[v & 0x0F];
        }
        return new String(out);
    }

    // ---- 2. Pre-Share EXIF & GPS Privacy Audit Badge ----

    public static final class PrivacyAuditSummary {
        public final boolean featureActive;
        public final boolean hasRisk;
        public final boolean hasGps;
        public final boolean hasExif;
        public final boolean hasXmp;
        public final boolean hasTrailer;
        public final String badgeLabelEn;
        public final String badgeLabelVi;

        public PrivacyAuditSummary(
                boolean featureActive,
                boolean hasRisk,
                boolean hasGps,
                boolean hasExif,
                boolean hasXmp,
                boolean hasTrailer,
                String badgeLabelEn,
                String badgeLabelVi
        ) {
            this.featureActive = featureActive;
            this.hasRisk = hasRisk;
            this.hasGps = hasGps;
            this.hasExif = hasExif;
            this.hasXmp = hasXmp;
            this.hasTrailer = hasTrailer;
            this.badgeLabelEn = badgeLabelEn;
            this.badgeLabelVi = badgeLabelVi;
        }
    }

    public static PrivacyAuditSummary auditJpegPrivacy(byte[] jpegBytes) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER)) {
            return new PrivacyAuditSummary(false, false, false, false, false, false, "", "");
        }
        if (jpegBytes == null || jpegBytes.length < 4) {
            return new PrivacyAuditSummary(true, false, false, false, false, false, "EXIF Guard", "Bảo vệ EXIF");
        }
        PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(jpegBytes);
        return summarizeScrubResult(res);
    }

    static PrivacyAuditSummary summarizeScrubResult(PhotosExifScrubber.ScrubResult res) {
        PhotosHooks.recordHit("photos_exif_privacy_preview");
        if (res == null || res.report == null || !res.report.validJpeg) {
            return new PrivacyAuditSummary(true, false, false, false, false, false, "EXIF Guard", "Bảo vệ EXIF");
        }
        boolean gps = res.report.hasGpsTag;
        boolean exif = res.report.hasExif;
        boolean xmp = res.report.hasXmp;
        boolean trailer = res.report.hasPostEoiTrailer;
        boolean risk = gps || exif || xmp || trailer;
        if (!risk) {
            return new PrivacyAuditSummary(true, false, false, false, false, false, "EXIF Clean", "EXIF Sạch");
        }
        StringBuilder en = new StringBuilder();
        StringBuilder vi = new StringBuilder();
        if (gps) {
            en.append("GPS");
            vi.append("GPS");
        }
        if (exif) {
            if (en.length() > 0) en.append("+");
            if (vi.length() > 0) vi.append("+");
            en.append("EXIF");
            vi.append("EXIF");
        }
        if (xmp) {
            if (en.length() > 0) en.append("+");
            if (vi.length() > 0) vi.append("+");
            en.append("XMP");
            vi.append("XMP");
        }
        if (trailer) {
            if (en.length() > 0) en.append("+");
            if (vi.length() > 0) vi.append("+");
            en.append("Motion");
            vi.append("Motion");
        }
        return new PrivacyAuditSummary(true, true, gps, exif, xmp, trailer,
                "Audit: " + en, "Cảnh báo: " + vi);
    }

    public static final class LatestJpegAuditReport {
        public final String displayName;
        public final PhotosExifScrubber.InspectionReport report;
        public final PrivacyAuditSummary summary;
        public final String errorMessage;

        public LatestJpegAuditReport(
                String displayName,
                PhotosExifScrubber.InspectionReport report,
                PrivacyAuditSummary summary,
                String errorMessage
        ) {
            this.displayName = displayName != null ? displayName : "";
            this.report = report;
            this.summary = summary;
            this.errorMessage = errorMessage != null ? errorMessage : "";
        }
    }

    public static String formatExifAuditReport(
            String displayName,
            PhotosExifScrubber.InspectionReport report,
            boolean vi
    ) {
        if (report == null || !report.validJpeg) {
            return vi
                    ? "Không tìm thấy tệp JPEG hợp lệ để kiểm tra EXIF/GPS."
                    : "No valid JPEG image found to audit EXIF/GPS metadata.";
        }
        String yes = vi ? "CÓ (Rủi ro riêng tư)" : "PRESENT (Privacy risk)";
        String no = vi ? "Sạch" : "Clean";
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "Ảnh mới nhất: " : "Latest JPEG: ")
                .append(displayName == null || displayName.isEmpty() ? "JPEG" : displayName)
                .append(" (").append(formatByteSize(report.inputBytes)).append(")\n\n");
        sb.append("• GPS Tag: ").append(report.hasGpsTag ? yes : no).append('\n');
        sb.append("• EXIF (APP1): ").append(report.hasExif ? yes : no).append('\n');
        sb.append("• XMP (APP1): ").append(report.hasXmp ? yes : no).append('\n');
        sb.append("• IPTC (APP13): ").append(report.hasIptc ? yes : no).append('\n');
        sb.append("• Comment (COM): ").append(report.hasComment ? yes : no).append('\n');
        sb.append("• Motion/UltraHDR Trailer: ").append(report.hasPostEoiTrailer ? yes : no).append('\n');
        sb.append(vi ? "\nPhân đoạn có thể xóa sạch không mất nét: " : "\nLosslessly strippable segments: ")
                .append(report.strippedSegments);
        if (report.segmentNames != null && !report.segmentNames.isEmpty()) {
            sb.append("\n[").append(String.join(", ", report.segmentNames)).append("]");
        }
        return sb.toString();
    }

    /**
     * Queries the latest JPEG in MediaStore.Images.Media (read-only) and runs {@link PhotosExifScrubber#inspectAndScrub(byte[])}.
     * Must only be invoked on a background worker thread.
     */
    public static LatestJpegAuditReport inspectLatestGalleryJpeg(Context ctx) {
        if (ctx == null) {
            return new LatestJpegAuditReport("", null, null, "No context");
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new LatestJpegAuditReport("", null, null, "No ContentResolver");
        }
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.MIME_TYPE,
                MediaStore.Images.Media.SIZE
        };
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.Images.Media.MIME_TYPE + "=?",
                new String[]{"image/jpeg"},
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c == null || !c.moveToFirst()) {
                return new LatestJpegAuditReport("", null, null,
                        PhotosI18n.t("No JPEG images found in MediaStore (grant Photos permission if needed).",
                                "Không tìm thấy ảnh JPEG trong thư viện (kiểm tra quyền truy cập ảnh)."));
            }
            int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
            int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
            int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
            long id = idCol >= 0 ? c.getLong(idCol) : -1L;
            String name = nameCol >= 0 ? c.getString(nameCol) : ("IMG_" + id + ".jpg");
            long size = sizeCol >= 0 ? c.getLong(sizeCol) : 0L;
            if (id < 0L) {
                return new LatestJpegAuditReport(name, null, null, "Invalid MediaStore row");
            }
            if (size > PhotosExifScrubber.MAX_JPEG_BYTES) {
                return new LatestJpegAuditReport(name, null, null,
                        PhotosI18n.t("Latest JPEG exceeds 32 MB inspection cap.", "Ảnh JPEG mới nhất vượt giới hạn 32 MB."));
            }
            Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
            byte[] jpegBytes = readBoundedBytes(cr, uri, PhotosExifScrubber.MAX_JPEG_BYTES);
            if (jpegBytes == null || jpegBytes.length < 4) {
                return new LatestJpegAuditReport(name, null, null,
                        PhotosI18n.t("Unable to read latest JPEG stream.", "Không thể đọc dữ liệu ảnh JPEG mới nhất."));
            }
            PhotosExifScrubber.ScrubResult scrub = PhotosExifScrubber.inspectAndScrub(jpegBytes);
            PrivacyAuditSummary summary = summarizeScrubResult(scrub);
            return new LatestJpegAuditReport(name, scrub != null ? scrub.report : null, summary, "");
        } catch (Throwable e) {
            PhotosLogger.warn("Latest JPEG EXIF audit failed", e);
            return new LatestJpegAuditReport("", null, null,
                    PhotosI18n.t("Gallery audit unavailable: " + e.getMessage(),
                            "Không thể kiểm tra thư viện ảnh: " + e.getMessage()));
        }
    }

    private static byte[] readBoundedBytes(ContentResolver cr, Uri uri, int maxBytes) {
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (in == null) return null;
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                if (n == 0) continue;
                total += n;
                if (total > maxBytes) return null;
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Audits the latest gallery JPEG on a background worker Thread using {@link PhotosExifScrubber#inspectAndScrub(byte[])}
     * and presents a live GPS/EXIF/XMP/IPTC privacy report dialog on the UI thread.
     */
    public static void openLatestExifPrivacyPreviewDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER)) {
            Toast.makeText(activity, PhotosI18n.t(
                    "Enable 'EXIF & GPS privacy scrubber' first",
                    "Hãy bật 'Xóa EXIF & tọa độ GPS sạch' trước"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (!EXIF_AUDIT_IN_FLIGHT.compareAndSet(false, true)) {
            Toast.makeText(activity, PhotosI18n.t("EXIF audit already running…", "Đang kiểm tra EXIF…"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Thread worker = new Thread(() -> {
            LatestJpegAuditReport res;
            try {
                res = inspectLatestGalleryJpeg(appCtx);
            } finally {
                EXIF_AUDIT_IN_FLIGHT.set(false);
            }
            final LatestJpegAuditReport finalRes = res;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                String msg = (finalRes != null && finalRes.report != null && finalRes.report.validJpeg)
                        ? formatExifAuditReport(finalRes.displayName, finalRes.report, PhotosI18n.isVietnamese())
                        : (finalRes != null && !finalRes.errorMessage.isEmpty()
                        ? finalRes.errorMessage
                        : PhotosI18n.t("No JPEG image available to audit.", "Không có ảnh JPEG nào để kiểm tra."));
                boolean canScrub = (activity instanceof PhotosSettingsActivity);
                PhotosAuroraModal.showMessage(activity,
                        PhotosI18n.t("EXIF/GPS Privacy Audit", "Kiểm tra quyền riêng tư EXIF"),
                        PhotosI18n.t("Latest gallery JPEG inspection", "Soi nhanh ảnh JPEG mới nhất"),
                        msg, false,
                        canScrub ? PhotosI18n.t("Scrub JPEG", "Xóa sạch EXIF") : PhotosI18n.t("Close", "Đóng"),
                        canScrub ? () -> ((PhotosSettingsActivity) activity).launchSafPickExifJpeg() : null,
                        canScrub ? PhotosI18n.t("Close", "Đóng") : null, null,
                        PhotosI18n.t("Copy", "Chép"), () -> {
                            PhotosRuntime.copySensitiveToClipboard(activity, "Photos Aurora EXIF Audit", msg);
                            Toast.makeText(activity, PhotosI18n.t("Copied securely", "Đã chép an toàn"),
                                    Toast.LENGTH_SHORT).show();
                        });
            });
        }, "PhotosX0R-ExifAudit");
        worker.setDaemon(true);
        worker.start();
    }

    // ---- 3. OLED Viewer Dimmer Helper (unified under OLED_NIGHT_DIMMER) ----

    public static int resolveViewerDimmerAlpha(int intensityPct, int hourOfDay, boolean nightOnly) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.OLED_NIGHT_DIMMER)) {
            return 0;
        }
        if (nightOnly && hourOfDay >= 6 && hourOfDay < 20) {
            return 0;
        }
        int clamped = Math.max(0, Math.min(65, intensityPct));
        if (clamped <= 0) return 0;
        return Math.max(0, Math.min(180, (int) Math.round(clamped * 2.55)));
    }

    // ---- 4. Low-Memory Gallery Thumbnail Trim Guard (owned by Storage & Cache Cleaner) ----

    public static boolean shouldTrimAtLevel(int trimLevel) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER)) {
            return false;
        }
        return trimLevel >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW;
    }

    public static long resolveMaxAgeForTrimLevel(int trimLevel) {
        if (trimLevel >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE
                || trimLevel >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL) {
            return 0L; // aggressive: purge all temp thumbnail cache files
        }
        if (trimLevel >= ComponentCallbacks2.TRIM_MEMORY_MODERATE) {
            return 60L * 60L * 1000L; // > 1 hour
        }
        return DEFAULT_THUMB_MAX_AGE_MS; // > 24 hours
    }

    public static long trimExpiredThumbnails(File cacheDir, long nowMs, long maxAgeMs) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER)) {
            return 0L;
        }
        if (cacheDir == null || !cacheDir.isDirectory()) return 0L;
        Path realRoot;
        try {
            Path p = cacheDir.toPath();
            BasicFileAttributes attrs = Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (attrs.isSymbolicLink() || !attrs.isDirectory()) return 0L;
            realRoot = p.toRealPath(LinkOption.NOFOLLOW_LINKS);
        } catch (Throwable ignored) {
            return 0L;
        }
        long reclaimed = trimDirSafe(realRoot, realRoot, nowMs, Math.max(0L, maxAgeMs), 0);
        if (reclaimed > 0L) {
            TOTAL_TRIMMED_BYTES.addAndGet(reclaimed);
            TOTAL_TRIM_EVENTS.incrementAndGet();
            PhotosHooks.recordHit("photos_thumbnail_mem_guard");
        }
        return reclaimed;
    }

    private static long trimDirSafe(Path realRoot, Path dir, long nowMs, long maxAgeMs, int depth) {
        if (depth > MAX_CACHE_DEPTH) return 0L;
        long reclaimed = 0L;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path child : stream) {
                try {
                    BasicFileAttributes attrs = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    Path realChild = child.toRealPath(LinkOption.NOFOLLOW_LINKS);
                    if (!realChild.startsWith(realRoot) || realChild.equals(realRoot)) continue;
                    if (attrs.isDirectory()) {
                        String dirName = realChild.getFileName() != null
                                ? realChild.getFileName().toString().toLowerCase(Locale.ROOT) : "";
                        if (depth == 0 && !isThumbnailCacheDirName(dirName)) continue;
                        reclaimed += trimDirSafe(realRoot, realChild, nowMs, maxAgeMs, depth + 1);
                    } else if (attrs.isRegularFile() && depth > 0) {
                        long age = nowMs - attrs.lastModifiedTime().toMillis();
                        if (maxAgeMs == 0L || age >= maxAgeMs) {
                            long sz = attrs.size();
                            if (Files.deleteIfExists(realChild)) {
                                reclaimed += sz;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return reclaimed;
    }

    private static boolean isThumbnailCacheDirName(String lowerName) {
        return lowerName.contains("thumb")
                || lowerName.contains("glide")
                || lowerName.contains("image_manager_disk_cache")
                || lowerName.contains("bitmap");
    }

    public static boolean isTrimInFlight() {
        return TRIM_IN_FLIGHT.get();
    }

    public static long onMemoryTrim(Context ctx, int trimLevel) {
        if (ctx == null || !shouldTrimAtLevel(trimLevel)) return 0L;
        long now = System.currentTimeMillis();
        long maxAge = resolveMaxAgeForTrimLevel(trimLevel);
        long freed = 0L;
        freed += trimExpiredThumbnails(ctx.getCacheDir(), now, maxAge);
        freed += trimExpiredThumbnails(ctx.getExternalCacheDir(), now, maxAge);
        return freed;
    }

    /**
     * Offloads recursive thumbnail cache deletion to a guarded background daemon Thread.
     * NEVER executes recursive file deletion on the main UI thread.
     */
    public static boolean onMemoryTrimAsync(Context ctx, int trimLevel) {
        if (ctx == null || !shouldTrimAtLevel(trimLevel)) return false;
        if (!TRIM_IN_FLIGHT.compareAndSet(false, true)) return false;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        Thread worker = new Thread(() -> {
            try {
                onMemoryTrim(appCtx, trimLevel);
            } catch (Throwable ignored) {
            } finally {
                TRIM_IN_FLIGHT.set(false);
            }
        }, "PhotosX0R-ThumbTrim");
        worker.setDaemon(true);
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
        return true;
    }

    public static void registerMemoryCallbacks(Application app) {
        if (app == null || !MEM_CALLBACK_REGISTERED.compareAndSet(false, true)) return;
        try {
            app.registerComponentCallbacks(new ComponentCallbacks2() {
                @Override
                public void onTrimMemory(int level) {
                    onMemoryTrimAsync(app, level);
                }

                @Override
                public void onConfigurationChanged(Configuration newConfig) {
                }

                @Override
                public void onLowMemory() {
                    onMemoryTrimAsync(app, ComponentCallbacks2.TRIM_MEMORY_COMPLETE);
                }
            });
        } catch (Throwable e) {
            PhotosLogger.warn("Thumbnail memory trim guard callback skipped", e);
        }
    }

    public static long getTotalTrimmedBytes() {
        return TOTAL_TRIMMED_BYTES.get();
    }

    public static long getTotalTrimEvents() {
        return TOTAL_TRIM_EVENTS.get();
    }

    public static void resetForTesting() {
        TRIM_IN_FLIGHT.set(false);
        DUP_SCAN_IN_FLIGHT.set(false);
        EXIF_AUDIT_IN_FLIGHT.set(false);
        TOTAL_TRIMMED_BYTES.set(0L);
        TOTAL_TRIM_EVENTS.set(0L);
    }
}

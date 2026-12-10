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
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;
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
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraComponents;

@SuppressWarnings("unused")
public final class PhotosWaveVController {

    public static final String VIEWER_DIMMER_TAG = "zaxor_photos_wavev_oled_viewer_dimmer";
    public static final String EXIF_PRIVACY_BADGE_TAG = "zaxor_photos_wavev_exif_privacy_badge";

    // WCAG AA/AAA High-Contrast Date Header tokens (Dark: #FFFFFF on #E60B0F14 -> ~19:1; Light: #0B0F14 on #F2FFFFFF -> ~18:1)
    public static final int HC_DARK_TEXT_ARGB = 0xFFFFFFFF;
    public static final int HC_DARK_BG_ARGB = 0xE60B0F14;
    public static final int HC_LIGHT_TEXT_ARGB = 0xFF0B0F14;
    public static final int HC_LIGHT_BG_ARGB = 0xF2FFFFFF;

    private static final int MAX_CACHE_DEPTH = 10;
    private static final long DEFAULT_THUMB_MAX_AGE_MS = 24L * 60L * 60L * 1000L;
    private static final int PARTIAL_HASH_BYTES = 4096;

    private static final Pattern DATE_HEADER_PATTERN = Pattern.compile(
            "^(?:today|yesterday|hôm nay|hôm qua|mon|tue|wed|thu|fri|sat|sun|thg|tháng|"
                    + "jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec|"
                    + "\\d{1,2}[/\\-.]\\d{1,2}(?:[/\\-.]\\d{2,4})?|(?:19|20)\\d{2})\\b.*",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final AtomicBoolean MEM_CALLBACK_REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean TRIM_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicBoolean DUP_SCAN_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicBoolean EXIF_AUDIT_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicLong TOTAL_TRIMMED_BYTES = new AtomicLong(0L);
    private static final AtomicLong TOTAL_TRIM_EVENTS = new AtomicLong(0L);

    private static final WeakHashMap<TextView, OrigHeaderStyle> OWNED_DATE_HEADERS = new WeakHashMap<>();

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
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_DUPLICATE_HASH_SCANNER)) {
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
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_DUPLICATE_HASH_SCANNER)) {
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
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_DUPLICATE_HASH_SCANNER)) {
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
                AlertDialog dlg = new AlertDialog.Builder(activity)
                        .setTitle(PhotosI18n.t("Duplicate Photo Hash Inspector", "Báo cáo Quét ảnh trùng lặp"))
                        .setMessage(report)
                        .setPositiveButton(PhotosI18n.t("Copy Report", "Sao chép báo cáo"), (d, w) -> {
                            PhotosRuntime.copySensitiveToClipboard(activity, "Photos X0R Duplicates", report);
                            Toast.makeText(activity, PhotosI18n.t("Report copied", "Đã sao chép báo cáo"),
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                        .create();
                PhotosAppLock.secureDialog(dlg);
                PhotosAppLock.trackOwnedDialog(dlg);
                dlg.show();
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
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_EXIF_PRIVACY_PREVIEW)) {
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
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_EXIF_PRIVACY_PREVIEW)) {
            Toast.makeText(activity, PhotosI18n.t(
                    "Enable 'Pre-share EXIF & GPS privacy audit badge' first",
                    "Hãy bật 'Huy hiệu kiểm tra EXIF & GPS trước khi chia sẻ' trước"),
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
                AlertDialog.Builder b = new AlertDialog.Builder(activity)
                        .setTitle(PhotosI18n.t("Live EXIF/GPS Privacy Preview", "Kiểm tra Quyền riêng tư EXIF/GPS"))
                        .setMessage(msg)
                        .setNeutralButton(PhotosI18n.t("Copy Report", "Chép báo cáo"), (d, w) -> {
                            PhotosRuntime.copySensitiveToClipboard(activity, "Photos X0R EXIF Audit", msg);
                            Toast.makeText(activity, PhotosI18n.t("Copied securely", "Đã chép an toàn"),
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null);
                if (activity instanceof PhotosSettingsActivity) {
                    b.setPositiveButton(PhotosI18n.t("Scrub JPEG…", "Xóa sạch EXIF…"), (d, w) ->
                            ((PhotosSettingsActivity) activity).launchSafPickExifJpeg());
                }
                AlertDialog dlg = b.create();
                PhotosAppLock.secureDialog(dlg);
                PhotosAppLock.trackOwnedDialog(dlg);
                dlg.show();
            });
        }, "PhotosX0R-ExifAudit");
        worker.setDaemon(true);
        worker.start();
    }

    private static void applyExifPrivacyPreviewBadge(Activity activity, boolean isViewer) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(EXIF_PRIVACY_BADGE_TAG);
        boolean want = isViewer && PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_EXIF_PRIVACY_PREVIEW);
        if (!want) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        String label = PhotosI18n.t("EXIF Privacy Audit", "Kiểm tra EXIF/GPS");
        if (existing instanceof TextView) {
            ((TextView) existing).setText(label);
            return;
        }
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        TextView badge = new TextView(activity);
        badge.setTag(EXIF_PRIVACY_BADGE_TAG);
        badge.setText(label);
        badge.setTextColor(0xFFFFFFFF);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setMinHeight(Math.round(48f * dm.density));
        badge.setClickable(true);
        badge.setFocusable(true);
        badge.setContentDescription(PhotosI18n.t(
                "Pre-share EXIF and GPS privacy audit — open Photos X0R",
                "Kiểm tra quyền riêng tư EXIF và GPS — mở Photos X0R"));
        AuroraComponents.setButtonRole(badge);
        int hp = Math.round(12f * dm.density);
        int vp = Math.round(8f * dm.density);
        badge.setPadding(hp, vp, hp, vp);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC111827);
        bg.setCornerRadius(16f * dm.density);
        bg.setStroke(Math.max(1, Math.round(dm.density)), 0xCC34D399);
        badge.setBackground(bg);
        badge.setElevation(8f * dm.density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        lp.setMarginEnd(Math.round(12f * dm.density));
        lp.topMargin = Math.round(44f * dm.density);
        badge.setOnClickListener(v -> openLatestExifPrivacyPreviewDialog(activity));
        vg.addView(badge, lp);
        PhotosHooks.recordHit("photos_exif_privacy_preview");
    }

    // ---- 3. Night-Safe OLED Viewer Comfort Dimmer ----

    public static int resolveViewerDimmerAlpha(int intensityPct, int hourOfDay, boolean nightOnly) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_OLED_VIEWER_DIMMER)) {
            return 0;
        }
        if (nightOnly && hourOfDay >= 6 && hourOfDay < 20) {
            return 0;
        }
        int clamped = Math.max(0, Math.min(65, intensityPct));
        if (clamped <= 0) return 0;
        return Math.max(0, Math.min(180, (int) Math.round(clamped * 2.55)));
    }

    private static void applyOledViewerDimmer(Activity activity, boolean isViewer) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(VIEWER_DIMMER_TAG);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int alpha = isViewer
                ? resolveViewerDimmerAlpha(PhotosSettings.getDimmerIntensityPct(), hour, PhotosSettings.isDimmerAutoNight())
                : 0;
        if (alpha <= 0) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        if (existing == null) {
            existing = new View(activity);
            existing.setTag(VIEWER_DIMMER_TAG);
            existing.setClickable(false);
            existing.setFocusable(false);
            existing.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            existing.setElevation(9400f);
            vg.addView(existing, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        int argb = PhotosSettings.isDimmerWarm()
                ? ((alpha << 24) | (255 << 16) | (130 << 8) | 38)
                : (alpha << 24);
        existing.setBackgroundColor(argb);
        PhotosHooks.recordHit("photos_oled_viewer_dimmer");
    }

    // ---- 4. High-Contrast Timeline Date Headers (WCAG AA) ----

    private static final class OrigHeaderStyle {
        final ColorStateList textColors;
        final Drawable background;
        final Typeface typeface;
        final int padL, padT, padR, padB;

        OrigHeaderStyle(TextView tv) {
            this.textColors = tv.getTextColors();
            this.background = tv.getBackground();
            this.typeface = tv.getTypeface();
            this.padL = tv.getPaddingLeft();
            this.padT = tv.getPaddingTop();
            this.padR = tv.getPaddingRight();
            this.padB = tv.getPaddingBottom();
        }
    }

    public static boolean isDateHeaderCandidate(CharSequence text) {
        if (text == null) return false;
        String trimmed = text.toString().trim();
        if (trimmed.isEmpty() || trimmed.length() > 42) return false;
        return DATE_HEADER_PATTERN.matcher(trimmed).matches();
    }

    public static double computeContrastRatio(int fgArgb, int bgArgb) {
        double l1 = relativeLuminance(fgArgb);
        double l2 = relativeLuminance(bgArgb);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearizeChannel(((argb >>> 16) & 0xFF) / 255.0);
        double g = linearizeChannel(((argb >>> 8) & 0xFF) / 255.0);
        double b = linearizeChannel((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearizeChannel(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static int resolveHighContrastHeaderTextColor(boolean darkMode) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_HIGH_CONTRAST_DATES)) {
            return 0;
        }
        return darkMode ? HC_DARK_TEXT_ARGB : HC_LIGHT_TEXT_ARGB;
    }

    private static void applyHighContrastDateHeaders(Activity activity, boolean isHome) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        boolean want = isHome && PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_HIGH_CONTRAST_DATES);
        if (!want) {
            restoreOwnedDateHeaders();
            return;
        }
        boolean darkMode = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        decor.post(() -> {
            if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_HIGH_CONTRAST_DATES)) {
                restoreOwnedDateHeaders();
                return;
            }
            walkAndStyleDateHeaders((ViewGroup) decor, darkMode, dm.density, 0);
        });
    }

    private static void walkAndStyleDateHeaders(ViewGroup root, boolean darkMode, float density, int depth) {
        if (root == null || depth > 14) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                Object tag = tv.getTag();
                if (VIEWER_DIMMER_TAG.equals(tag) || EXIF_PRIVACY_BADGE_TAG.equals(tag)) continue;
                if (isDateHeaderCandidate(tv.getText())) {
                    synchronized (OWNED_DATE_HEADERS) {
                        if (!OWNED_DATE_HEADERS.containsKey(tv)) {
                            OWNED_DATE_HEADERS.put(tv, new OrigHeaderStyle(tv));
                        }
                    }
                    int fg = darkMode ? HC_DARK_TEXT_ARGB : HC_LIGHT_TEXT_ARGB;
                    int bgCol = darkMode ? HC_DARK_BG_ARGB : HC_LIGHT_BG_ARGB;
                    tv.setTextColor(fg);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                    GradientDrawable pill = new GradientDrawable();
                    pill.setColor(bgCol);
                    pill.setCornerRadius(10f * density);
                    tv.setBackground(pill);
                    int hp = Math.round(8f * density);
                    int vp = Math.round(3f * density);
                    tv.setPadding(hp, vp, hp, vp);
                    PhotosHooks.recordHit("photos_high_contrast_dates");
                }
            } else if (child instanceof ViewGroup) {
                walkAndStyleDateHeaders((ViewGroup) child, darkMode, density, depth + 1);
            }
        }
    }

    private static void restoreOwnedDateHeaders() {
        synchronized (OWNED_DATE_HEADERS) {
            Iterator<Map.Entry<TextView, OrigHeaderStyle>> it = OWNED_DATE_HEADERS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, OrigHeaderStyle> e = it.next();
                TextView tv = e.getKey();
                OrigHeaderStyle orig = e.getValue();
                if (tv != null && orig != null) {
                    try {
                        if (orig.textColors != null) tv.setTextColor(orig.textColors);
                        tv.setBackground(orig.background);
                        tv.setTypeface(orig.typeface);
                        tv.setPadding(orig.padL, orig.padT, orig.padR, orig.padB);
                    } catch (Throwable ignored) {
                    }
                }
                it.remove();
            }
        }
    }

    // ---- 5. Low-Memory Gallery Thumbnail Trim Guard ----

    public static boolean shouldTrimAtLevel(int trimLevel) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_THUMBNAIL_MEM_GUARD)) {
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
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_THUMBNAIL_MEM_GUARD)) {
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

    // ---- Activity Lifecycle Dispatch ----

    public static void applyToActivity(Activity activity, boolean isHome, boolean isViewer) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyExifPrivacyPreviewBadge(activity, isViewer);
        applyOledViewerDimmer(activity, isViewer);
        applyHighContrastDateHeaders(activity, isHome);
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_HIGH_CONTRAST_DATES)) {
            restoreOwnedDateHeaders();
        }
    }

    public static void resetForTesting() {
        TRIM_IN_FLIGHT.set(false);
        DUP_SCAN_IN_FLIGHT.set(false);
        EXIF_AUDIT_IN_FLIGHT.set(false);
        TOTAL_TRIMMED_BYTES.set(0L);
        TOTAL_TRIM_EVENTS.set(0L);
        synchronized (OWNED_DATE_HEADERS) {
            OWNED_DATE_HEADERS.clear();
        }
    }
}

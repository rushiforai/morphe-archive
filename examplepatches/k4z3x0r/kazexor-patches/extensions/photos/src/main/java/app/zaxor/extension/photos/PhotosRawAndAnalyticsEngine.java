/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosRawAndAnalyticsEngine.java
// Java / Android API 26+ / RAW .dng Sidecar Manager (with Orphan Guard) & Offline Gallery Analytics (Photos Wrapped)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Dual GCam / photography intelligence engine:
 * <ol>
 *   <li><b>RAW {@code .dng} Sidecar Manager:</b> Scans all local {@code .dng} files across
 *       {@link MediaStore}, pairs them strictly by {@code (folderKey + basename)} against sibling
 *       {@code .jpg/.jpeg/.heic} files, enforces an <b>Orphan RAW Guard</b> so unpaired master RAW
 *       files are never auto-selected, and moves redundant sidecars to Android API 30+ Trash.</li>
 *   <li><b>Offline Gallery Analytics ("Photos Wrapped"):</b> Aggregates folder byte budgets,
 *       Photo/Video/Screenshot/RAW ratios, yearly timelines, and stratified EXIF camera/focal-length
 *       stats (bounded 64 KB header sampling) with 1-tap AMOLED Wrapped infographic export.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class PhotosRawAndAnalyticsEngine {

    private static final int MAX_SCAN_ROWS = 50_000;
    private static final int MAX_EXIF_SAMPLES = 360;
    private static final int EXIF_HEADER_READ_BYTES = 65_536;

    // ---- RAW .dng Sidecar Data Models ----

    public static final class RawFileItem {
        public final long id;
        public final Uri uri;
        public final String displayName;
        public final String folderKey;
        public final long sizeBytes;
        public final boolean hasPairedJpg;

        public RawFileItem(long id, Uri uri, String displayName, String folderKey, long sizeBytes, boolean hasPairedJpg) {
            this.id = id;
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.folderKey = folderKey != null ? folderKey : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.hasPairedJpg = hasPairedJpg;
        }
    }

    public static final class RawSidecarAudit {
        public final List<RawFileItem> pairedRedundant;
        public final List<RawFileItem> orphanMasters;
        public final long totalRawBytes;
        public final long reclaimablePairedBytes;

        public RawSidecarAudit(
                List<RawFileItem> pairedRedundant,
                List<RawFileItem> orphanMasters,
                long totalRawBytes,
                long reclaimablePairedBytes
        ) {
            this.pairedRedundant = Collections.unmodifiableList(new ArrayList<>(pairedRedundant));
            this.orphanMasters = Collections.unmodifiableList(new ArrayList<>(orphanMasters));
            this.totalRawBytes = Math.max(0L, totalRawBytes);
            this.reclaimablePairedBytes = Math.max(0L, reclaimablePairedBytes);
        }
    }

    // ---- Offline Gallery Analytics ("Photos Wrapped") Data Models ----

    public static final class AnalyticsEntry {
        public final String bucket;
        public final String displayName;
        public final String mimeType;
        public final long sizeBytes;
        public final long dateTakenMs;
        public final boolean isVideo;

        public AnalyticsEntry(String bucket, String displayName, String mimeType, long sizeBytes, long dateTakenMs, boolean isVideo) {
            this.bucket = (bucket != null && !bucket.trim().isEmpty()) ? bucket.trim() : "Other";
            this.displayName = displayName != null ? displayName : "";
            this.mimeType = mimeType != null ? mimeType.toLowerCase(Locale.ROOT) : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.dateTakenMs = dateTakenMs;
            this.isVideo = isVideo;
        }
    }

    public static final class RankedStat {
        public final String label;
        public final long metric;
        public final int count;

        public RankedStat(String label, long metric, int count) {
            this.label = label;
            this.metric = metric;
            this.count = count;
        }
    }

    public static final class GalleryAnalyticsReport {
        public final int totalItems;
        public final long totalBytes;
        public final int photoCount;
        public final long photoBytes;
        public final int videoCount;
        public final long videoBytes;
        public final int screenshotCount;
        public final long screenshotBytes;
        public final int rawCount;
        public final long rawBytes;
        public final int exifSampledCount;
        public final List<RankedStat> topFoldersByBytes;
        public final List<RankedStat> itemsByYear;
        public final List<RankedStat> topCameraModels;
        public final List<RankedStat> topFocalLengths;

        public GalleryAnalyticsReport(
                int totalItems,
                long totalBytes,
                int photoCount,
                long photoBytes,
                int videoCount,
                long videoBytes,
                int screenshotCount,
                long screenshotBytes,
                int rawCount,
                long rawBytes,
                int exifSampledCount,
                List<RankedStat> topFoldersByBytes,
                List<RankedStat> itemsByYear,
                List<RankedStat> topCameraModels,
                List<RankedStat> topFocalLengths
        ) {
            this.totalItems = totalItems;
            this.totalBytes = totalBytes;
            this.photoCount = photoCount;
            this.photoBytes = photoBytes;
            this.videoCount = videoCount;
            this.videoBytes = videoBytes;
            this.screenshotCount = screenshotCount;
            this.screenshotBytes = screenshotBytes;
            this.rawCount = rawCount;
            this.rawBytes = rawBytes;
            this.exifSampledCount = exifSampledCount;
            this.topFoldersByBytes = Collections.unmodifiableList(new ArrayList<>(topFoldersByBytes));
            this.itemsByYear = Collections.unmodifiableList(new ArrayList<>(itemsByYear));
            this.topCameraModels = Collections.unmodifiableList(new ArrayList<>(topCameraModels));
            this.topFocalLengths = Collections.unmodifiableList(new ArrayList<>(topFocalLengths));
        }

        /** Total photos across regular photos, screenshots, and RAW files. */
        public int totalPhotoCount() {
            return photoCount + screenshotCount + rawCount;
        }
    }

    private PhotosRawAndAnalyticsEngine() {
    }

    // ---- Pure Deterministic RAW Sidecar Logic ----

    public static boolean isRawDngFile(String displayName, String mimeType) {
        String n = displayName != null ? displayName.toLowerCase(Locale.ROOT) : "";
        String m = mimeType != null ? mimeType.toLowerCase(Locale.ROOT) : "";
        return n.endsWith(".dng") || m.contains("x-adobe-dng") || m.contains("dng");
    }

    public static boolean isCompressedPhotoSibling(String displayName, String mimeType) {
        String n = displayName != null ? displayName.toLowerCase(Locale.ROOT) : "";
        String m = mimeType != null ? mimeType.toLowerCase(Locale.ROOT) : "";
        return n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".heic") || n.endsWith(".heif")
                || m.equals("image/jpeg") || m.equals("image/heic") || m.equals("image/heif");
    }

    public static String normalizePairKey(String folderKey, String displayName) {
        String f = folderKey != null ? folderKey.trim().toLowerCase(Locale.ROOT) : "";
        String n = displayName != null ? displayName.trim().toLowerCase(Locale.ROOT) : "";
        int dot = n.lastIndexOf('.');
        String stem = dot > 0 ? n.substring(0, dot) : n;
        // Handle GCam suffix variants like PXL_20260101_120000.RAW-02.ORIGINAL.dng -> PXL_20260101_120000
        int rawIdx = stem.indexOf(".raw-");
        if (rawIdx > 0) {
            stem = stem.substring(0, rawIdx);
        } else if (stem.endsWith(".mp")) {
            stem = stem.substring(0, stem.length() - 3);
        }
        return f + "|" + stem;
    }

    public static RawSidecarAudit pairRawSidecars(List<RawFileItem> rawCandidates, Set<String> siblingKeys) {
        List<RawFileItem> paired = new ArrayList<>();
        List<RawFileItem> orphans = new ArrayList<>();
        long total = 0L;
        long reclaimable = 0L;
        Set<String> keys = siblingKeys != null ? siblingKeys : Collections.<String>emptySet();
        if (rawCandidates != null) {
            for (RawFileItem item : rawCandidates) {
                if (item == null) continue;
                total += item.sizeBytes;
                String pk = normalizePairKey(item.folderKey, item.displayName);
                boolean hasSibling = keys.contains(pk);
                RawFileItem classified = new RawFileItem(
                        item.id, item.uri, item.displayName, item.folderKey, item.sizeBytes, hasSibling);
                if (hasSibling) {
                    paired.add(classified);
                    reclaimable += item.sizeBytes;
                } else {
                    orphans.add(classified);
                }
            }
        }
        Comparator<RawFileItem> largestFirst = new Comparator<RawFileItem>() {
            @Override
            public int compare(RawFileItem a, RawFileItem b) {
                return Long.compare(b.sizeBytes, a.sizeBytes);
            }
        };
        Collections.sort(paired, largestFirst);
        Collections.sort(orphans, largestFirst);
        PhotosHooks.recordHit("raw_dng_sidecar_audit");
        return new RawSidecarAudit(paired, orphans, total, reclaimable);
    }

    public static RawSidecarAudit scanMediaStoreRawDng(Context ctx) {
        if (ctx == null) {
            return new RawSidecarAudit(Collections.<RawFileItem>emptyList(), Collections.<RawFileItem>emptyList(), 0L, 0L);
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new RawSidecarAudit(Collections.<RawFileItem>emptyList(), Collections.<RawFileItem>emptyList(), 0L, 0L);
        }
        List<RawFileItem> raws = new ArrayList<>();
        Set<String> siblingKeys = new HashSet<>();

        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_ID,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.MIME_TYPE,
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
                int bIdCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_ID);
                int bNameCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                int mimeCol = c.getColumnIndex(MediaStore.Images.Media.MIME_TYPE);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int rows = 0;
                while (c.moveToNext() && rows < MAX_SCAN_ROWS) {
                    if (idCol < 0 || nameCol < 0) break;
                    rows++;
                    String name = c.getString(nameCol);
                    String mime = mimeCol >= 0 ? c.getString(mimeCol) : "";
                    String bucketKey = (bIdCol >= 0 && c.getString(bIdCol) != null)
                            ? c.getString(bIdCol)
                            : (bNameCol >= 0 ? c.getString(bNameCol) : "");
                    if (isRawDngFile(name, mime)) {
                        long id = c.getLong(idCol);
                        long size = sizeCol >= 0 ? c.getLong(sizeCol) : 0L;
                        Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                        raws.add(new RawFileItem(id, uri, name, bucketKey, size, false));
                    } else if (isCompressedPhotoSibling(name, mime)) {
                        siblingKeys.add(normalizePairKey(bucketKey, name));
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("RAW .dng MediaStore scan failed", e);
        }
        return pairRawSidecars(raws, siblingKeys);
    }

    public static void openRawSidecarStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning GCam / Pro Mode .dng RAW files…", "Đang quét toàn bộ tệp RAW .dng trên máy…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            RawSidecarAudit audit = scanMediaStoreRawDng(appCtx);
            activity.runOnUiThread(() -> showRawSidecarDialog(activity, audit));
        }, "PhotosX0R-RawScan").start();
    }

    private static void showRawSidecarDialog(Activity activity, RawSidecarAudit audit) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || audit == null) return;
        boolean vi = PhotosI18n.isVietnamese();
        if (audit.pairedRedundant.isEmpty() && audit.orphanMasters.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("RAW .dng Sidecar Manager", "Quản lý ảnh RAW .dng"),
                    PhotosI18n.t("GCam & Pro Mode RAW scan", "Quét tệp RAW .dng trong MediaStore"),
                    PhotosI18n.t("No .dng RAW files found in MediaStore.",
                            "Không tìm thấy tệp RAW .dng nào trong thư viện MediaStore."),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }

        List<RawFileItem> combined = new ArrayList<>(audit.pairedRedundant);
        combined.addAll(audit.orphanMasters);
        int limit = Math.min(combined.size(), 80);
        final String[] labels = new String[limit];
        final boolean[] checked = new boolean[limit];
        for (int i = 0; i < limit; i++) {
            RawFileItem item = combined.get(i);
            String badge = item.hasPairedJpg
                    ? (vi ? "[Có JPG cặp đôi] " : "[Paired JPG] ")
                    : (vi ? "[RAW GỐC ĐƠN LẺ] " : "[ORPHAN MASTER] ");
            labels[i] = badge + item.displayName + " (" + PhotosStorageHygieneEngine.formatBytes(item.sizeBytes) + ")";
            // Orphan RAW Guard: ONLY paired .dng sidecars are pre-checked!
            checked[i] = item.hasPairedJpg;
        }

        String title = "RAW .dng (" + PhotosStorageHygieneEngine.formatBytes(audit.totalRawBytes) + ")";
        String subtitle = vi
                ? (audit.pairedRedundant.size() + " tệp có JPG cặp \u2022 " + audit.orphanMasters.size() + " tệp gốc đơn lẻ")
                : (audit.pairedRedundant.size() + " paired \u2022 " + audit.orphanMasters.size() + " orphan masters");

        PhotosAuroraModal.showMultiChoice(activity, title, subtitle, labels, checked,
                PhotosI18n.t("Trash Selected", "Đẩy Thùng rác"), result -> {
                    List<Uri> toTrash = new ArrayList<>();
                    for (int i = 0; i < limit; i++) {
                        if (result[i] && combined.get(i).uri != null) {
                            toTrash.add(combined.get(i).uri);
                        }
                    }
                    if (toTrash.isEmpty()) {
                        Toast.makeText(activity, PhotosI18n.t("No .dng files selected", "Chưa chọn tệp .dng nào"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PhotosStorageHygieneEngine.requestSystemTrash(activity, toTrash);
                });
    }

    // ---- Pure Deterministic Offline Gallery Analytics ("Photos Wrapped") ----

    public static GalleryAnalyticsReport computeGalleryAnalytics(
            List<AnalyticsEntry> entries,
            List<PhotosExifScrubber.CameraMetadata> sampledExif
    ) {
        int totalItems = 0;
        long totalBytes = 0L;
        int photoCount = 0;
        long photoBytes = 0L;
        int videoCount = 0;
        long videoBytes = 0L;
        int screenshotCount = 0;
        long screenshotBytes = 0L;
        int rawCount = 0;
        long rawBytes = 0L;

        Map<String, long[]> folderMap = new HashMap<>(); // [bytes, count]
        Map<String, long[]> yearMap = new HashMap<>();   // [bytes, count]
        Calendar cal = Calendar.getInstance();

        if (entries != null) {
            for (AnalyticsEntry e : entries) {
                if (e == null) continue;
                totalItems++;
                totalBytes += e.sizeBytes;

                long[] fStat = folderMap.get(e.bucket);
                if (fStat == null) {
                    fStat = new long[2];
                    folderMap.put(e.bucket, fStat);
                }
                fStat[0] += e.sizeBytes;
                fStat[1] += 1L;

                if (e.dateTakenMs > 946684800000L) { // >= year 2000
                    cal.setTimeInMillis(e.dateTakenMs);
                    int yr = cal.get(Calendar.YEAR);
                    if (yr >= 2000 && yr <= 2099) {
                        String yk = Integer.toString(yr);
                        long[] yStat = yearMap.get(yk);
                        if (yStat == null) {
                            yStat = new long[2];
                            yearMap.put(yk, yStat);
                        }
                        yStat[0] += e.sizeBytes;
                        yStat[1] += 1L;
                    }
                }

                if (e.isVideo) {
                    videoCount++;
                    videoBytes += e.sizeBytes;
                } else if (isRawDngFile(e.displayName, e.mimeType)) {
                    rawCount++;
                    rawBytes += e.sizeBytes;
                } else if (PhotosStorageHygieneEngine.isScreenshotMatch(e.bucket, e.displayName)) {
                    screenshotCount++;
                    screenshotBytes += e.sizeBytes;
                } else {
                    photoCount++;
                    photoBytes += e.sizeBytes;
                }
            }
        }

        Map<String, Integer> modelCounts = new HashMap<>();
        Map<String, Integer> focalCounts = new HashMap<>();
        int exifCount = 0;
        if (sampledExif != null) {
            for (PhotosExifScrubber.CameraMetadata m : sampledExif) {
                if (m == null || !m.validJpeg) continue;
                exifCount++;
                String cam = m.cameraLabel();
                if (!cam.isEmpty()) {
                    Integer cur = modelCounts.get(cam);
                    modelCounts.put(cam, cur == null ? 1 : (cur + 1));
                }
                if (!m.focalLength.isEmpty()) {
                    Integer cur = focalCounts.get(m.focalLength);
                    focalCounts.put(m.focalLength, cur == null ? 1 : (cur + 1));
                }
            }
        }

        List<RankedStat> topFolders = toSortedByteStats(folderMap, 10);
        List<RankedStat> byYear = toSortedYearStats(yearMap);
        List<RankedStat> topModels = toSortedCountStats(modelCounts, 6);
        List<RankedStat> topFocals = toSortedCountStats(focalCounts, 6);

        PhotosHooks.recordHit("gallery_analytics_wrapped");
        return new GalleryAnalyticsReport(
                totalItems, totalBytes,
                photoCount, photoBytes,
                videoCount, videoBytes,
                screenshotCount, screenshotBytes,
                rawCount, rawBytes,
                exifCount,
                topFolders, byYear, topModels, topFocals
        );
    }

    public static GalleryAnalyticsReport scanMediaStoreAnalytics(Context ctx) {
        if (ctx == null) {
            return computeGalleryAnalytics(Collections.<AnalyticsEntry>emptyList(), Collections.<PhotosExifScrubber.CameraMetadata>emptyList());
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return computeGalleryAnalytics(Collections.<AnalyticsEntry>emptyList(), Collections.<PhotosExifScrubber.CameraMetadata>emptyList());
        }
        List<AnalyticsEntry> allEntries = new ArrayList<>();
        List<Uri> jpegUris = new ArrayList<>();

        String[] imgProj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.MIME_TYPE,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imgProj, null, null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                int imgRows = 0;
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int bCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                int mimeCol = c.getColumnIndex(MediaStore.Images.Media.MIME_TYPE);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int takenCol = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                while (c.moveToNext() && imgRows < MAX_SCAN_ROWS) {
                    if (idCol < 0) break;
                    imgRows++;
                    long id = c.getLong(idCol);
                    String name = nameCol >= 0 ? c.getString(nameCol) : "";
                    String bucket = bCol >= 0 ? c.getString(bCol) : "";
                    String mime = mimeCol >= 0 ? c.getString(mimeCol) : "";
                    long size = sizeCol >= 0 ? c.getLong(sizeCol) : 0L;
                    long taken = takenCol >= 0 ? c.getLong(takenCol) : 0L;
                    long modMs = modCol >= 0 ? c.getLong(modCol) * 1000L : 0L;
                    long ts = taken > 0L ? taken : modMs;
                    allEntries.add(new AnalyticsEntry(bucket, name, mime, size, ts, false));
                    if ("image/jpeg".equalsIgnoreCase(mime) || (name != null && name.toLowerCase(Locale.ROOT).endsWith(".jpg"))) {
                        jpegUris.add(ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id));
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Analytics image scan failed", e);
        }

        String[] vidProj = {
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_TAKEN,
                MediaStore.Video.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, vidProj, null, null,
                MediaStore.Video.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                int vidRows = 0;
                int nameCol = c.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME);
                int bCol = c.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME);
                int mimeCol = c.getColumnIndex(MediaStore.Video.Media.MIME_TYPE);
                int sizeCol = c.getColumnIndex(MediaStore.Video.Media.SIZE);
                int takenCol = c.getColumnIndex(MediaStore.Video.Media.DATE_TAKEN);
                int modCol = c.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED);
                while (c.moveToNext() && vidRows < MAX_SCAN_ROWS) {
                    vidRows++;
                    String name = nameCol >= 0 ? c.getString(nameCol) : "";
                    String bucket = bCol >= 0 ? c.getString(bCol) : "";
                    String mime = mimeCol >= 0 ? c.getString(mimeCol) : "";
                    long size = sizeCol >= 0 ? c.getLong(sizeCol) : 0L;
                    long taken = takenCol >= 0 ? c.getLong(takenCol) : 0L;
                    long modMs = modCol >= 0 ? c.getLong(modCol) * 1000L : 0L;
                    long ts = taken > 0L ? taken : modMs;
                    allEntries.add(new AnalyticsEntry(bucket, name, mime, size, ts, true));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Analytics video scan failed", e);
        }

        // Stratified bounded EXIF sampling across timeline (<= 64 KB head read per JPEG)
        List<PhotosExifScrubber.CameraMetadata> sampled = new ArrayList<>();
        int totalJpegs = jpegUris.size();
        int step = Math.max(1, totalJpegs / MAX_EXIF_SAMPLES);
        for (int i = 0; i < totalJpegs && sampled.size() < MAX_EXIF_SAMPLES; i += step) {
            byte[] header = readBoundedHead(cr, jpegUris.get(i), EXIF_HEADER_READ_BYTES);
            if (header == null || header.length < 16) continue;
            // Append synthetic minimal SOS+EOI so extractCameraMetadata recognizes truncated EXIF header sample
            byte[] padded = padHeaderForFastExifParse(header);
            PhotosExifScrubber.CameraMetadata m = PhotosExifScrubber.extractCameraMetadata(padded);
            if (m != null && m.hasExif) {
                sampled.add(m);
            }
        }
        return computeGalleryAnalytics(allEntries, sampled);
    }

    public static String formatAnalyticsReport(GalleryAnalyticsReport r, boolean vi) {
        if (r == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "📊 PHOTOS WRAPPED NGOẠI TUYẾN\n" : "📊 OFFLINE PHOTOS WRAPPED\n");
        sb.append(vi ? "Tổng thư viện: " : "Total Library: ")
                .append(r.totalItems).append(vi ? " tệp (" : " items (")
                .append(r.totalPhotoCount()).append(vi ? " ảnh · " : " photos · ")
                .append(r.videoCount).append(vi ? " video) · " : " videos) · ")
                .append(PhotosStorageHygieneEngine.formatBytes(r.totalBytes)).append("\n\n");

        sb.append(vi ? "── Tỷ Lệ Loại Tệp ──\n" : "── Media Breakdown ──\n");
        sb.append(String.format(Locale.US, "• %s: %d (%s)\n",
                vi ? "Ảnh thường" : "Photos", r.photoCount, PhotosStorageHygieneEngine.formatBytes(r.photoBytes)));
        sb.append(String.format(Locale.US, "• %s: %d (%s)\n",
                "Video", r.videoCount, PhotosStorageHygieneEngine.formatBytes(r.videoBytes)));
        sb.append(String.format(Locale.US, "• %s: %d (%s)\n",
                vi ? "Ảnh chụp màn hình" : "Screenshots", r.screenshotCount, PhotosStorageHygieneEngine.formatBytes(r.screenshotBytes)));
        sb.append(String.format(Locale.US, "• %s: %d (%s)\n\n",
                "RAW .dng", r.rawCount, PhotosStorageHygieneEngine.formatBytes(r.rawBytes)));

        if (!r.topFoldersByBytes.isEmpty()) {
            sb.append(vi ? "── Top Thư Mục Ngốn Dung Lượng ──\n" : "── Top Storage Folders ──\n");
            int lim = Math.min(r.topFoldersByBytes.size(), 6);
            for (int i = 0; i < lim; i++) {
                RankedStat s = r.topFoldersByBytes.get(i);
                sb.append(i + 1).append(". ").append(s.label).append(": ")
                        .append(PhotosStorageHygieneEngine.formatBytes(s.metric))
                        .append(" (").append(s.count).append(")\n");
            }
            sb.append('\n');
        }

        if (!r.topCameraModels.isEmpty()) {
            sb.append(vi ? "── Top Máy Ảnh (Mẫu EXIF: " + r.exifSampledCount + ") ──\n"
                    : "── Top Camera Models (EXIF Sample: " + r.exifSampledCount + ") ──\n");
            for (RankedStat s : r.topCameraModels) {
                sb.append("• ").append(s.label).append(" (").append(s.count).append(")\n");
            }
            sb.append('\n');
        }

        if (!r.topFocalLengths.isEmpty()) {
            sb.append(vi ? "── Top Tiêu Cự Chụp Nhiều Nhất ──\n" : "── Top Focal Lengths ──\n");
            for (RankedStat s : r.topFocalLengths) {
                sb.append("• ").append(s.label).append(" (").append(s.count).append(")\n");
            }
            sb.append('\n');
        }

        if (!r.itemsByYear.isEmpty()) {
            sb.append(vi ? "── Thống Kê Theo Năm ──\n" : "── Yearly Breakdown ──\n");
            int lim = Math.min(r.itemsByYear.size(), 8);
            for (int i = 0; i < lim; i++) {
                RankedStat s = r.itemsByYear.get(i);
                sb.append("• ").append(s.label).append(": ").append(s.count)
                        .append(" (").append(PhotosStorageHygieneEngine.formatBytes(s.metric)).append(")\n");
            }
        }
        return sb.toString().trim();
    }

    public static Bitmap renderWrappedCardBitmap(GalleryAnalyticsReport r, boolean vi) {
        if (r == null) return null;
        int w = 1080;
        int h = 1520;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(0xFF000000);

        Paint cardBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardBg.setColor(0xFF0E1525);
        c.drawRoundRect(new RectF(44f, 44f, w - 44f, h - 44f), 42f, 42f, cardBg);

        Paint titleP = new Paint(Paint.ANTI_ALIAS_FLAG);
        titleP.setColor(0xFFF8FAFC);
        titleP.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        titleP.setTextSize(54f);
        c.drawText(vi ? "PHOTOS WRAPPED" : "PHOTOS WRAPPED", 86f, 148f, titleP);

        Paint accentP = new Paint(Paint.ANTI_ALIAS_FLAG);
        accentP.setColor(0xFF38BDF8);
        accentP.setTypeface(Typeface.MONOSPACE);
        accentP.setTextSize(28f);
        c.drawText("PHOTOS Hub · 100% OFFLINE ANALYTICS", 86f, 194f, accentP);

        Paint bigStat = new Paint(Paint.ANTI_ALIAS_FLAG);
        bigStat.setColor(0xFF34D399);
        bigStat.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        bigStat.setTextSize(68f);
        c.drawText(PhotosStorageHygieneEngine.formatBytes(r.totalBytes), 86f, 294f, bigStat);

        Paint subP = new Paint(Paint.ANTI_ALIAS_FLAG);
        subP.setColor(0xFF94A3B8);
        subP.setTextSize(30f);
        c.drawText(r.totalItems + (vi ? " ảnh & video trên thiết bị" : " local media items indexed"), 86f, 340f, subP);

        float y = 420f;
        Paint headP = new Paint(Paint.ANTI_ALIAS_FLAG);
        headP.setColor(0xFFFBBF24);
        headP.setTypeface(Typeface.DEFAULT_BOLD);
        headP.setTextSize(32f);

        Paint bodyP = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyP.setColor(0xFFE2E8F0);
        bodyP.setTextSize(28f);

        Paint barBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        barBg.setColor(0xFF1E293B);
        Paint barFg = new Paint(Paint.ANTI_ALIAS_FLAG);
        barFg.setColor(0xFF3B82F6);

        c.drawText(vi ? "TOP THƯ MỤC NGỐN DUNG LƯỢNG" : "TOP STORAGE FOLDERS", 86f, y, headP);
        y += 42f;
        long maxFolder = r.topFoldersByBytes.isEmpty() ? 1L : Math.max(1L, r.topFoldersByBytes.get(0).metric);
        int fLim = Math.min(r.topFoldersByBytes.size(), 5);
        for (int i = 0; i < fLim; i++) {
            RankedStat st = r.topFoldersByBytes.get(i);
            c.drawText(st.label + " · " + PhotosStorageHygieneEngine.formatBytes(st.metric) + " (" + st.count + ")",
                    86f, y, bodyP);
            y += 14f;
            float frac = Math.min(1f, (float) st.metric / (float) maxFolder);
            c.drawRoundRect(new RectF(86f, y, w - 86f, y + 18f), 9f, 9f, barBg);
            c.drawRoundRect(new RectF(86f, y, 86f + (w - 172f) * Math.max(0.04f, frac), y + 18f), 9f, 9f, barFg);
            y += 56f;
        }

        y += 28f;
        c.drawText(vi ? "TOP MÁY ẢNH & TIÊU CỰ" : "TOP CAMERAS & FOCAL LENGTHS", 86f, y, headP);
        y += 46f;
        int mLim = Math.min(r.topCameraModels.size(), 4);
        for (int i = 0; i < mLim; i++) {
            RankedStat st = r.topCameraModels.get(i);
            c.drawText("📷 " + st.label + " (" + st.count + ")", 86f, y, bodyP);
            y += 42f;
        }
        int flLim = Math.min(r.topFocalLengths.size(), 4);
        for (int i = 0; i < flLim; i++) {
            RankedStat st = r.topFocalLengths.get(i);
            c.drawText("🔭 " + st.label + " (" + st.count + ")", 86f, y, bodyP);
            y += 42f;
        }

        Paint footP = new Paint(Paint.ANTI_ALIAS_FLAG);
        footP.setColor(0xFF64748B);
        footP.setTextSize(24f);
        c.drawText("Generated locally by KazeXor Photos Aurora · Zero cloud upload", 86f, h - 88f, footP);
        return bmp;
    }

    public static void openGalleryAnalyticsStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Toast.makeText(activity,
                PhotosI18n.t("Building Offline Photos Wrapped analytics…", "Đang tổng hợp thống kê Photos Wrapped ngoại tuyến…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            GalleryAnalyticsReport report = scanMediaStoreAnalytics(appCtx);
            activity.runOnUiThread(() -> showAnalyticsDialog(activity, report));
        }, "PhotosX0R-Wrapped").start();
    }

    private static void showAnalyticsDialog(Activity activity, GalleryAnalyticsReport report) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || report == null) return;
        boolean vi = PhotosI18n.isVietnamese();
        String text = formatAnalyticsReport(report, vi);
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Offline Photos Wrapped", "Thống kê Thư viện (Wrapped)"),
                PhotosI18n.t("100% local MediaStore & EXIF analytics", "Phân tích thư viện & máy ảnh 100% ngoại tuyến"),
                text, false,
                PhotosI18n.t("Save Card", "Lưu thẻ ảnh"), () -> {
                    final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
                    new Thread(() -> {
                        Bitmap card = null;
                        try {
                            card = renderWrappedCardBitmap(report, vi);
                            ByteArrayOutputStream bos = new ByteArrayOutputStream();
                            card.compress(Bitmap.CompressFormat.JPEG, 94, bos);
                            String name = "PhotosX0R_Wrapped_" + System.currentTimeMillis() + ".jpg";
                            Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, bos.toByteArray(), "image/jpeg", name, false);
                            activity.runOnUiThread(() -> Toast.makeText(activity,
                                    saved != null
                                            ? PhotosI18n.t("Saved Wrapped Card: " + name, "Đã lưu ảnh Photos Wrapped: " + name)
                                            : PhotosI18n.t("Save failed", "Lưu thất bại"),
                                    Toast.LENGTH_LONG).show());
                        } finally {
                            if (card != null && !card.isRecycled()) card.recycle();
                        }
                    }, "PhotosX0R-WrappedSave").start();
                },
                PhotosI18n.t("Close", "Đóng"), null,
                PhotosI18n.t("Copy", "Chép"), () -> {
                    PhotosRuntime.copySensitiveToClipboard(activity, "Photos Aurora Wrapped", text);
                    Toast.makeText(activity, PhotosI18n.t("Analytics copied", "Đã sao chép bảng thống kê"),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private static List<RankedStat> toSortedByteStats(Map<String, long[]> map, int limit) {
        List<RankedStat> out = new ArrayList<>();
        for (Map.Entry<String, long[]> e : map.entrySet()) {
            out.add(new RankedStat(e.getKey(), e.getValue()[0], (int) e.getValue()[1]));
        }
        Collections.sort(out, new Comparator<RankedStat>() {
            @Override
            public int compare(RankedStat a, RankedStat b) {
                return Long.compare(b.metric, a.metric);
            }
        });
        return out.size() > limit ? out.subList(0, limit) : out;
    }

    private static List<RankedStat> toSortedYearStats(Map<String, long[]> map) {
        List<RankedStat> out = new ArrayList<>();
        for (Map.Entry<String, long[]> e : map.entrySet()) {
            out.add(new RankedStat(e.getKey(), e.getValue()[0], (int) e.getValue()[1]));
        }
        Collections.sort(out, new Comparator<RankedStat>() {
            @Override
            public int compare(RankedStat a, RankedStat b) {
                return b.label.compareTo(a.label);
            }
        });
        return out;
    }

    private static List<RankedStat> toSortedCountStats(Map<String, Integer> map, int limit) {
        List<RankedStat> out = new ArrayList<>();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            out.add(new RankedStat(e.getKey(), e.getValue(), e.getValue()));
        }
        Collections.sort(out, new Comparator<RankedStat>() {
            @Override
            public int compare(RankedStat a, RankedStat b) {
                return Integer.compare(b.count, a.count);
            }
        });
        return out.size() > limit ? out.subList(0, limit) : out;
    }

    private static byte[] readBoundedHead(ContentResolver cr, Uri uri, int maxBytes) {
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream(Math.min(maxBytes, 16384))) {
            if (in == null) return null;
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while (total < maxBytes && (n = in.read(buf, 0, Math.min(buf.length, maxBytes - total))) != -1) {
                if (n == 0) continue;
                bos.write(buf, 0, n);
                total += n;
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Truncates a partial 64 KB JPEG head cleanly before SOS and appends minimal SOS+EOI so
     * {@link PhotosExifScrubber#extractCameraMetadata(byte[])} parses EXIF without reading the full file.
     */
    static byte[] padHeaderForFastExifParse(byte[] head) {
        if (head == null || head.length < 4 || (head[0] & 0xFF) != 0xFF || (head[1] & 0xFF) != 0xD8) {
            return head;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(head.length + 16);
        out.write(0xFF);
        out.write(0xD8);
        int pos = 2;
        int len = head.length;
        while (pos + 4 <= len) {
            if ((head[pos] & 0xFF) != 0xFF) break;
            while (pos < len && (head[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) break;
            int marker = head[pos++] & 0xFF;
            if (marker == 0xDA || marker == 0xD9 || marker == 0x00) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > len) break;
            int segLen = ((head[pos] & 0xFF) << 8) | (head[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) break;
            out.write(0xFF);
            out.write(marker);
            out.write(head, pos, segLen);
            pos += segLen;
        }
        out.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x08, 0x01, 0x01, 0x00, 0x00, 0x3F, 0x00, 0x00, (byte) 0xFF, (byte) 0xD9}, 0, 13);
        return out.toByteArray();
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSearchAndFilterEngine.java
// Java / Android API 26+ / Clean-room Offline Instant EXIF/Media Search (#3), Full Sort-By-Size Explorer (#14) & Boolean Missing-Metadata Auditor (#18)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.text.InputType;
import android.widget.Toast;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Clean-room local-first gallery search, storage ranking, and negative-boolean metadata auditor:
 * <ol>
 *   <li><b>Offline Instant Media &amp; EXIF Search (#3):</b> Replaces slow AI "Ask Photos" with
 *       sub-100ms multi-token local queries across filenames, folders, dates, MIME/extensions,
 *       size operators ({@code >20mb}, {@code >5mb}), recency ({@code 7d}, {@code 30d}), and
 *       optional EXIF camera/focal/aperture tokens ({@code 24mm}, {@code f/1.7}, {@code ISO}).</li>
 *   <li><b>Full Library Sort-By-Size Explorer (#14):</b> Ranks every local image &amp; video strictly
 *       largest-first ({@code SIZE DESC}) with instant threshold filters and 1-tap Target-KB
 *       compression or API 30+ System Trash.</li>
 *   <li><b>Boolean Missing-Metadata Auditor (#18):</b> Surfaces photos missing EXIF capture dates,
 *       missing GPS coordinates, low-resolution web clutter ({@code <720px}), or non-Camera clutter.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class PhotosSearchAndFilterEngine {

    private static final int MAX_INDEX_ITEMS = 8_000;
    private static final int EXIF_SAMPLE_LIMIT = 250;
    private static final int EXIF_HEAD_BYTES = 48 * 1024;

    public static final int AUDIT_MISSING_DATE = 0;
    public static final int AUDIT_MISSING_GPS = 1;
    public static final int AUDIT_LOW_RES = 2;
    public static final int AUDIT_NON_CAMERA = 3;

    public static final class IndexedMedia {
        public final long id;
        public final Uri uri;
        public final String displayName;
        public final String folderName;
        public final String mimeType;
        public final long sizeBytes;
        public final long dateTakenMs;
        public final int width;
        public final int height;
        public final boolean isVideo;
        public final String exifSummary;
        public final boolean hasExifDate;
        public final boolean hasGps;

        public IndexedMedia(
                long id,
                Uri uri,
                String displayName,
                String folderName,
                String mimeType,
                long sizeBytes,
                long dateTakenMs,
                int width,
                int height,
                boolean isVideo,
                String exifSummary,
                boolean hasExifDate,
                boolean hasGps
        ) {
            this.id = id;
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.folderName = folderName != null ? folderName : "";
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.dateTakenMs = dateTakenMs;
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
            this.isVideo = isVideo;
            this.exifSummary = exifSummary != null ? exifSummary : "";
            this.hasExifDate = hasExifDate;
            this.hasGps = hasGps;
        }
    }

    private PhotosSearchAndFilterEngine() {
    }

    // ---- Pure Deterministic Search, Sort & Boolean Audit Algorithms (100% Unit-Testable) ----

    /**
     * Evaluates multi-token offline queries supporting:
     * <ul>
     *   <li>Size filters: {@code >5mb}, {@code >20mb}, {@code >100mb}, {@code <1mb}</li>
     *   <li>Recency filters: {@code 7d}, {@code 30d}, {@code 365d}</li>
     *   <li>Type shortcuts: {@code video}, {@code photo}, {@code raw}, {@code screenshot}</li>
     *   <li>Negation prefix: {@code -screenshot}, {@code -video}</li>
     *   <li>Free tokens matched against filename, folder, YYYY-MM date, MIME, and EXIF optics</li>
     * </ul>
     */
    public static List<IndexedMedia> filterByQuery(List<IndexedMedia> items, String rawQuery, long nowEpochMs) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        String q = rawQuery != null ? rawQuery.trim().toLowerCase(Locale.ROOT) : "";
        if (q.isEmpty()) {
            return new ArrayList<>(items);
        }
        String[] tokens = q.split("\\s+");
        SimpleDateFormat ymdFmt = new SimpleDateFormat("yyyy-MM-dd yyyyMM", Locale.US);
        List<IndexedMedia> out = new ArrayList<>();
        for (IndexedMedia item : items) {
            if (item == null) continue;
            String dateStr = item.dateTakenMs > 0L ? ymdFmt.format(new Date(item.dateTakenMs)) : "";
            String hay = (item.displayName + " " + item.folderName + " " + item.mimeType
                    + " " + dateStr + " " + item.exifSummary).toLowerCase(Locale.ROOT);
            boolean matchedAll = true;
            for (String tok : tokens) {
                if (tok.isEmpty()) continue;
                boolean negate = tok.startsWith("-") && tok.length() > 1;
                String core = negate ? tok.substring(1) : tok;
                boolean hit = matchesSingleToken(item, hay, core, nowEpochMs);
                if (negate ? hit : !hit) {
                    matchedAll = false;
                    break;
                }
            }
            if (matchedAll) {
                out.add(item);
            }
        }
        return out;
    }

    private static boolean matchesSingleToken(IndexedMedia item, String hay, String tok, long nowMs) {
        if (tok.startsWith("folder:") && tok.length() > 7) {
            return item.folderName.toLowerCase(Locale.ROOT).contains(tok.substring(7));
        }
        if (tok.startsWith("ext:") && tok.length() > 4) {
            String ext = tok.substring(4);
            if (!ext.startsWith(".")) ext = "." + ext;
            return item.displayName.toLowerCase(Locale.ROOT).endsWith(ext);
        }
        if (tok.startsWith("year:") && tok.length() == 9) {
            long y = parseSafeLong(tok.substring(5));
            if (y < 1970L || item.dateTakenMs <= 0L) return false;
            java.util.Calendar cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(item.dateTakenMs);
            return cal.get(java.util.Calendar.YEAR) == (int) y;
        }
        if (tok.startsWith("minmb:") && tok.length() > 6) {
            long mb = parseSafeLong(tok.substring(6));
            return mb >= 0L && item.sizeBytes >= (mb * 1024L * 1024L);
        }
        if (tok.startsWith("maxmb:") && tok.length() > 6) {
            long mb = parseSafeLong(tok.substring(6));
            return mb > 0L && item.sizeBytes <= (mb * 1024L * 1024L);
        }
        if (tok.startsWith("camera:") && tok.length() > 7) {
            return item.exifSummary.toLowerCase(Locale.ROOT).contains(tok.substring(7));
        }
        if (tok.startsWith("type:") && tok.length() > 5) {
            String kind = tok.substring(5);
            if ("video".equals(kind) || "videos".equals(kind)) return item.isVideo;
            if ("photo".equals(kind) || "photos".equals(kind)) return !item.isVideo;
            if ("raw".equals(kind) || "dng".equals(kind)) {
                return PhotosRawAndAnalyticsEngine.isRawDngFile(item.displayName, item.mimeType);
            }
            if ("screenshot".equals(kind) || "screenshots".equals(kind)) {
                return PhotosStorageHygieneEngine.isScreenshotMatch(item.folderName, item.displayName);
            }
            return false;
        }
        if (tok.startsWith("tag:") && tok.length() > 4) {
            String tagQuery = tok.substring(4);
            PhotosTagsAndNotesEngine.PhotoTagEntry entry =
                    PhotosTagsAndNotesEngine.loadAllEntries().get(item.displayName);
            if (entry == null) return false;
            String norm = PhotosTagsAndNotesEngine.normalizeTag(tagQuery);
            for (String t : entry.tags) {
                if (t.equalsIgnoreCase(norm) || t.toLowerCase(Locale.ROOT).contains(tagQuery)) return true;
            }
            return entry.note.toLowerCase(Locale.ROOT).contains(tagQuery);
        }
        if (tok.startsWith(">") && tok.endsWith("mb") && tok.length() > 3) {
            long mb = parseSafeLong(tok.substring(1, tok.length() - 2));
            return mb >= 0L && item.sizeBytes > (mb * 1024L * 1024L);
        }
        if (tok.startsWith("<") && tok.endsWith("mb") && tok.length() > 3) {
            long mb = parseSafeLong(tok.substring(1, tok.length() - 2));
            return mb > 0L && item.sizeBytes < (mb * 1024L * 1024L);
        }
        if (tok.endsWith("d") && tok.length() >= 2 && tok.length() <= 5 && isAllDigits(tok.substring(0, tok.length() - 1))) {
            long days = parseSafeLong(tok.substring(0, tok.length() - 1));
            if (days > 0L && item.dateTakenMs > 0L && nowMs > 0L) {
                return (nowMs - item.dateTakenMs) <= (days * 86_400_000L);
            }
            return false;
        }
        if ("video".equals(tok) || "videos".equals(tok)) return item.isVideo;
        if ("photo".equals(tok) || "photos".equals(tok)) return !item.isVideo;
        if ("raw".equals(tok) || "dng".equals(tok)) {
            return PhotosRawAndAnalyticsEngine.isRawDngFile(item.displayName, item.mimeType);
        }
        if ("screenshot".equals(tok) || "screenshots".equals(tok)) {
            return hay.contains("screenshot");
        }
        if ("nogps".equals(tok) || "missing:gps".equals(tok)) {
            return !item.hasGps;
        }
        if ("nodate".equals(tok) || "missing:date".equals(tok)) {
            return !item.hasExifDate;
        }
        return hay.contains(tok);
    }

    /** Full Sort-By-Size ranker (largest-first) with optional minimum byte threshold. */
    public static List<IndexedMedia> sortBySizeDescending(List<IndexedMedia> items, long minBytes) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        List<IndexedMedia> out = new ArrayList<>();
        for (IndexedMedia it : items) {
            if (it != null && it.sizeBytes >= minBytes) {
                out.add(it);
            }
        }
        Collections.sort(out, new Comparator<IndexedMedia>() {
            @Override
            public int compare(IndexedMedia a, IndexedMedia b) {
                int cmp = Long.compare(b.sizeBytes, a.sizeBytes);
                if (cmp != 0) return cmp;
                return Long.compare(b.dateTakenMs, a.dateTakenMs);
            }
        });
        return out;
    }

    /** Negative-boolean metadata auditor (#18). */
    public static List<IndexedMedia> auditMissingMetadata(List<IndexedMedia> items, int auditMode) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        List<IndexedMedia> out = new ArrayList<>();
        for (IndexedMedia it : items) {
            if (it == null) continue;
            if (auditMode == AUDIT_MISSING_DATE) {
                if (!it.isVideo && !it.hasExifDate) out.add(it);
            } else if (auditMode == AUDIT_MISSING_GPS) {
                if (!it.isVideo && !it.hasGps) out.add(it);
            } else if (auditMode == AUDIT_LOW_RES) {
                int maxSide = Math.max(it.width, it.height);
                if (!it.isVideo && maxSide > 0 && maxSide < 720) out.add(it);
            } else if (auditMode == AUDIT_NON_CAMERA) {
                String f = it.folderName.trim().toLowerCase(Locale.ROOT);
                if (!"camera".equals(f) && !f.isEmpty()) out.add(it);
            }
        }
        return out;
    }

    private static boolean isAllDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private static long parseSafeLong(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    // ---- MediaStore Local Scanner ----

    public static List<IndexedMedia> scanDeviceMedia(Context ctx, boolean sampleExif) {
        return scanLocalLibrary(ctx, sampleExif);
    }

    public static List<IndexedMedia> scanLocalLibrary(Context ctx, boolean sampleExif) {
        List<IndexedMedia> items = new ArrayList<>();
        if (ctx == null) return items;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return items;

        int exifCount = 0;
        String[] imgCols = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.MIME_TYPE,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED,
                MediaStore.Images.Media.WIDTH,
                MediaStore.Images.Media.HEIGHT
        };
        try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imgCols,
                null, null, MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                while (c.moveToNext() && items.size() < MAX_INDEX_ITEMS) {
                    long id = c.getLong(0);
                    String name = c.getString(1);
                    String folder = c.getString(2);
                    String mime = c.getString(3);
                    long size = c.getLong(4);
                    long taken = c.getLong(5);
                    long modSec = c.getLong(6);
                    int w = c.getInt(7);
                    int h = c.getInt(8);
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);

                    String exifSum = "";
                    boolean hasExifDate = taken > 0L;
                    boolean hasGps = false;
                    if (sampleExif && exifCount < EXIF_SAMPLE_LIMIT
                            && (mime != null && mime.toLowerCase(Locale.ROOT).contains("jpeg"))) {
                        exifCount++;
                        PhotosExifScrubber.CameraMetadata meta = readFastExifHeader(cr, uri);
                        if (meta != null && meta.validJpeg) {
                            hasExifDate = meta.dateTimeOriginal != null && !meta.dateTimeOriginal.isEmpty();
                            hasGps = meta.hasGps;
                            exifSum = (meta.make + " " + meta.model + " " + meta.focalLength
                                    + " " + meta.fNumber + " " + meta.iso).trim();
                        }
                    }
                    items.add(new IndexedMedia(id, uri, name, folder, mime, size,
                            taken > 0L ? taken : (modSec * 1000L), w, h, false, exifSum, hasExifDate, hasGps));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Offline search image scan error", e);
        }

        String[] vidCols = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_TAKEN,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT
        };
        try (Cursor c = cr.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, vidCols,
                null, null, MediaStore.Video.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                while (c.moveToNext() && items.size() < MAX_INDEX_ITEMS) {
                    long id = c.getLong(0);
                    String name = c.getString(1);
                    String folder = c.getString(2);
                    String mime = c.getString(3);
                    long size = c.getLong(4);
                    long taken = c.getLong(5);
                    long modSec = c.getLong(6);
                    int w = c.getInt(7);
                    int h = c.getInt(8);
                    Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
                    items.add(new IndexedMedia(id, uri, name, folder, mime, size,
                            taken > 0L ? taken : (modSec * 1000L), w, h, true, "", taken > 0L, false));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Offline search video scan error", e);
        }
        return items;
    }

    private static PhotosExifScrubber.CameraMetadata readFastExifHeader(ContentResolver cr, Uri uri) {
        try (InputStream in = cr.openInputStream(uri)) {
            if (in == null) return null;
            byte[] buf = new byte[EXIF_HEAD_BYTES];
            int total = 0;
            int n;
            while (total < buf.length && (n = in.read(buf, total, buf.length - total)) != -1) {
                total += n;
            }
            if (total < 16) return null;
            byte[] head = new byte[total];
            System.arraycopy(buf, 0, head, 0, total);
            byte[] padded = PhotosRawAndAnalyticsEngine.padHeaderForFastExifParse(head);
            return PhotosExifScrubber.extractCameraMetadata(padded);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---- Interactive UI Studios (#3, #14, #18) ----

    public static void openSearchAndAuditHub(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] actions = {
                PhotosI18n.t("1. Instant Offline Search (Filename / EXIF / >20MB / 7d)",
                        "1. Tìm nhanh ngoại tuyến (Tên / EXIF / >20MB / 7d)"),
                PhotosI18n.t("2. Full Sort-By-Size Explorer (Largest First -> Trash/Compress)",
                        "2. Xếp toàn bộ thư viện theo dung lượng (Nặng -> Nhẹ)"),
                PhotosI18n.t("3. Audit Missing EXIF Capture Dates -> Fix Dates",
                        "3. Lọc ảnh THIẾU ngày chụp EXIF -> Sửa ngày"),
                PhotosI18n.t("4. Audit Missing GPS Coordinates -> Batch GPS Tag",
                        "4. Lọc ảnh THIẾU tọa độ GPS -> Bơm GPS hàng loạt"),
                PhotosI18n.t("5. Audit Low-Res Web Clutter (<720px)",
                        "5. Lọc ảnh rác độ phân giải thấp (<720px)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Offline Search & Size Explorer", "Tìm ngoại tuyến & Xếp dung lượng"),
                PhotosI18n.t("Zero-cloud instant search, SIZE DESC ranking & boolean metadata filters",
                        "Tìm ảnh <100ms thay Ask AI, xếp dung lượng & lọc thiếu metadata"),
                actions, which -> {
                    if (which == 0) {
                        promptOfflineSearch(activity);
                    } else if (which == 1) {
                        openSortBySizePicker(activity);
                    } else if (which == 2) {
                        runMissingMetadataAuditAsync(activity, AUDIT_MISSING_DATE);
                    } else if (which == 3) {
                        runMissingMetadataAuditAsync(activity, AUDIT_MISSING_GPS);
                    } else if (which == 4) {
                        runMissingMetadataAuditAsync(activity, AUDIT_LOW_RES);
                    }
                });
    }

    public static void promptOfflineSearch(Activity activity) {
        PhotosAuroraModal.showInput(activity,
                PhotosI18n.t("Offline Instant Media Search", "Tìm kiếm ảnh cục bộ siêu tốc"),
                PhotosI18n.t("Try: screenshot 30d, >20mb video, 24mm, -screenshot, zalo",
                        "Ví dụ: screenshot 30d, >20mb video, 24mm, -screenshot, zalo"),
                PhotosI18n.t("Keywords, EXIF, >10mb, 7d…", "Từ khóa, EXIF, >10mb, 7d…"),
                "", InputType.TYPE_CLASS_TEXT, 120,
                PhotosI18n.t("Search", "Tìm ngay"), query -> runOfflineSearchAsync(activity, query));
    }

    private static void runOfflineSearchAsync(Activity activity, String query) {
        Toast.makeText(activity,
                PhotosI18n.t("Searching local library & EXIF…", "Đang quét chỉ mục & EXIF cục bộ…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext();
        final boolean needExif = query != null && (query.toLowerCase(Locale.ROOT).contains("mm")
                || query.toLowerCase(Locale.ROOT).contains("iso")
                || query.toLowerCase(Locale.ROOT).contains("f/")
                || query.toLowerCase(Locale.ROOT).contains("nogps")
                || query.toLowerCase(Locale.ROOT).contains("nodate")
                || query.toLowerCase(Locale.ROOT).contains("pixel")
                || query.toLowerCase(Locale.ROOT).contains("xiaomi")
                || query.toLowerCase(Locale.ROOT).contains("samsung"));
        new Thread(() -> {
            List<IndexedMedia> all = scanLocalLibrary(appCtx, needExif);
            List<IndexedMedia> hits = filterByQuery(all, query, System.currentTimeMillis());
            PhotosHooks.recordHit("offline_instant_search");
            activity.runOnUiThread(() -> showMediaResultsDialog(activity,
                    PhotosI18n.t("Search Results (" + hits.size() + ")", "Kết quả tìm kiếm (" + hits.size() + ")"),
                    PhotosI18n.t("Query: " + query, "Từ khóa: " + query),
                    hits));
        }, "PhotosX0R-Search").start();
    }

    public static void openSortBySizePicker(Activity activity) {
        String[] tiers = {
                PhotosI18n.t("All Media (Largest First)", "Tất cả Ảnh & Video (Nặng nhất lên đầu)"),
                PhotosI18n.t("Files >= 5 MB", "Tệp từ 5 MB trở lên"),
                PhotosI18n.t("Files >= 20 MB", "Tệp từ 20 MB trở lên"),
                PhotosI18n.t("Files >= 50 MB", "Tệp từ 50 MB trở lên"),
                PhotosI18n.t("Files >= 100 MB", "Tệp từ 100 MB trở lên")
        };
        final long[] minBytes = {0L, 5L * 1024 * 1024, 20L * 1024 * 1024, 50L * 1024 * 1024, 100L * 1024 * 1024};
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Full Sort-By-Size Explorer", "Xếp thư viện theo dung lượng"),
                PhotosI18n.t("Bypasses Google Photos' missing sort-by-size limit", "Giải quyết triệt để việc Google Photos không cho xếp theo dung lượng"),
                tiers, which -> {
                    Toast.makeText(activity,
                            PhotosI18n.t("Ranking entire local library by size…", "Đang xếp hạng dung lượng toàn bộ thư viện…"),
                            Toast.LENGTH_SHORT).show();
                    final Context appCtx = activity.getApplicationContext();
                    final long floor = minBytes[Math.max(0, Math.min(which, minBytes.length - 1))];
                    new Thread(() -> {
                        List<IndexedMedia> all = scanLocalLibrary(appCtx, false);
                        List<IndexedMedia> ranked = sortBySizeDescending(all, floor);
                        PhotosHooks.recordHit("sort_by_size_explorer");
                        long sum = 0L;
                        for (IndexedMedia m : ranked) sum += m.sizeBytes;
                        final long totalBytes = sum;
                        activity.runOnUiThread(() -> showMediaResultsDialog(activity,
                                PhotosI18n.t("Largest Media (" + ranked.size() + ")", "Tệp nặng nhất (" + ranked.size() + ")"),
                                PhotosI18n.t("Combined: " + PhotosStorageHygieneEngine.formatBytes(totalBytes),
                                        "Tổng dung lượng: " + PhotosStorageHygieneEngine.formatBytes(totalBytes)),
                                ranked));
                    }, "PhotosX0R-SortSize").start();
                });
    }

    private static void runMissingMetadataAuditAsync(Activity activity, int mode) {
        Toast.makeText(activity,
                PhotosI18n.t("Auditing local photo metadata…", "Đang kiểm toán metadata ảnh trên máy…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext();
        final boolean needExif = (mode == AUDIT_MISSING_DATE || mode == AUDIT_MISSING_GPS);
        new Thread(() -> {
            List<IndexedMedia> all = scanLocalLibrary(appCtx, needExif);
            List<IndexedMedia> hits = auditMissingMetadata(all, mode);
            PhotosHooks.recordHit("missing_metadata_audit");
            String title = mode == AUDIT_MISSING_DATE
                    ? PhotosI18n.t("Missing EXIF Date (" + hits.size() + ")", "Thiếu ngày chụp EXIF (" + hits.size() + ")")
                    : (mode == AUDIT_MISSING_GPS
                            ? PhotosI18n.t("Missing GPS Location (" + hits.size() + ")", "Thiếu tọa độ GPS (" + hits.size() + ")")
                            : PhotosI18n.t("Low-Res Clutter <720px (" + hits.size() + ")", "Ảnh rác <720px (" + hits.size() + ")"));
            activity.runOnUiThread(() -> showMediaResultsDialog(activity, title,
                    PhotosI18n.t("Tap any item for actions or bulk Trash", "Chạm ảnh để xử lý hoặc dọn hàng loạt"),
                    hits));
        }, "PhotosX0R-MetaAudit").start();
    }

    private static void showMediaResultsDialog(Activity activity, String title, String subtitle, List<IndexedMedia> items) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (items == null || items.isEmpty()) {
            PhotosAuroraModal.showMessage(activity, title, subtitle,
                    PhotosI18n.t("No matching items found on device.", "Không tìm thấy tệp nào phù hợp trên máy."),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        int cap = Math.min(items.size(), 40);
        String[] labels = new String[cap + 1];
        labels[0] = PhotosI18n.t("🗑 Move Top " + Math.min(cap, 25) + " Items to System Trash (API 30+)",
                "🗑 Chuyển Top " + Math.min(cap, 25) + " tệp vào Thùng rác (API 30+)");
        for (int i = 0; i < cap; i++) {
            IndexedMedia m = items.get(i);
            String typeIcon = m.isVideo ? "🎬 " : "🖼 ";
            labels[i + 1] = typeIcon + m.displayName + " · " + PhotosStorageHygieneEngine.formatBytes(m.sizeBytes)
                    + (m.folderName.isEmpty() ? "" : (" (" + m.folderName + ")"));
        }
        PhotosAuroraModal.showActions(activity, title, subtitle, labels, which -> {
            if (which == 0) {
                List<Uri> batch = new ArrayList<>();
                for (int i = 0; i < Math.min(cap, 25); i++) {
                    if (items.get(i).uri != null) batch.add(items.get(i).uri);
                }
                PhotosStorageHygieneEngine.requestSystemTrash(activity, batch);
            } else {
                IndexedMedia chosen = items.get(which - 1);
                openSingleItemQuickActions(activity, chosen);
            }
        });
    }

    private static void openSingleItemQuickActions(Activity activity, IndexedMedia item) {
        if (item == null || item.uri == null) return;
        String[] ops = {
                PhotosI18n.t("Open in Viewer", "Mở xem ảnh / video"),
                PhotosI18n.t("Clean Share (EXIF/GPS Stripped)", "Chia sẻ sạch (Đã tẩy EXIF/GPS)"),
                PhotosI18n.t("Privacy Mosaic & Blackout Editor", "Mở bút che mờ Mosaic / CCCD"),
                PhotosI18n.t("Scan QR / VietQR & Extract 6-Color Palette", "Quét mã QR / VietQR & Bảng màu"),
                PhotosI18n.t("Attach #Tag / Offline Note", "Gắn #Tag / Ghi chú ngoại tuyến"),
                PhotosI18n.t("Move to Android System Trash (API 30+)", "Đẩy vào Thùng rác hệ thống (API 30+)")
        };
        PhotosAuroraModal.showActions(activity,
                item.displayName,
                PhotosStorageHygieneEngine.formatBytes(item.sizeBytes)
                        + (item.width > 0 ? (" · " + item.width + "×" + item.height) : "")
                        + (item.exifSummary.isEmpty() ? "" : (" · " + item.exifSummary)),
                ops, which -> {
                    if (which == 0) {
                        try {
                            Intent view = new Intent(Intent.ACTION_VIEW);
                            view.setDataAndType(item.uri, item.mimeType.isEmpty() ? (item.isVideo ? "video/*" : "image/*") : item.mimeType);
                            view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            activity.startActivity(view);
                        } catch (Throwable ignored) {
                        }
                    } else if (which == 1) {
                        new Thread(() -> {
                            Uri clean = PhotosCleanShareProvider.scrubUriToCleanProvider(activity.getApplicationContext(), item.uri);
                            activity.runOnUiThread(() -> {
                                if (clean != null) {
                                    Intent send = new Intent(Intent.ACTION_SEND);
                                    send.setType("image/jpeg");
                                    send.putExtra(Intent.EXTRA_STREAM, clean);
                                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    activity.startActivity(Intent.createChooser(send, PhotosI18n.t("Clean Share", "Chia sẻ sạch")));
                                }
                            });
                        }, "PhotosX0R-SearchCleanShare").start();
                    } else if (which == 2) {
                        PhotosPrivacyStudioEngine.launchEditorForUri(activity, item.uri, false);
                    } else if (which == 3) {
                        PhotosQrAndPaletteEngine.inspectUriForQrAndPaletteAsync(activity, item.uri, item.displayName);
                    } else if (which == 4) {
                        PhotosTagsAndNotesEngine.promptTagMedia(activity, item.displayName, item.uri);
                    } else if (which == 5) {
                        PhotosStorageHygieneEngine.requestSystemTrash(activity, Collections.singletonList(item.uri));
                    }
                });
    }
}

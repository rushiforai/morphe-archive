/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosMotionPhotoEngine.java
// Java / Android API 26+ / Clean-room Motion Photo (Pixel/Samsung) Lossless MP4 Extractor & Android 14+ Ultra HDR Gainmap Inspector

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;

/**
 * Pure ITU-T T.81 + ISO BMFF ({@code ftyp}) binary analyzer for Google Pixel Motion Photos,
 * Samsung Motion Photos, and Android 14+ Ultra HDR ({@code hdrgm} Gainmap) JPEG containers.
 *
 * <p>Zero host-app obfuscation coupling — 100% lossless byte-exact extraction without re-encoding.</p>
 */
@SuppressWarnings("unused")
public final class PhotosMotionPhotoEngine {

    public static final int MAX_CONTAINER_BYTES = 48 * 1024 * 1024; // 48 MiB safe container cap
    private static final int MIN_MP4_BYTES = 24;

    public static final class MotionAnalysis {
        public final boolean validJpeg;
        public final int totalBytes;
        public final int primaryJpegEnd;
        public final boolean hasMotionVideo;
        public final int mp4StartOffset;
        public final int mp4Length;
        public final String mp4Brand;
        public final boolean hasUltraHdrGainmap;
        public final int gainmapStartOffset;
        public final int gainmapLength;

        public MotionAnalysis(
                boolean validJpeg,
                int totalBytes,
                int primaryJpegEnd,
                boolean hasMotionVideo,
                int mp4StartOffset,
                int mp4Length,
                String mp4Brand,
                boolean hasUltraHdrGainmap,
                int gainmapStartOffset,
                int gainmapLength
        ) {
            this.validJpeg = validJpeg;
            this.totalBytes = totalBytes;
            this.primaryJpegEnd = primaryJpegEnd;
            this.hasMotionVideo = hasMotionVideo;
            this.mp4StartOffset = mp4StartOffset;
            this.mp4Length = mp4Length;
            this.mp4Brand = mp4Brand != null ? mp4Brand : "";
            this.hasUltraHdrGainmap = hasUltraHdrGainmap;
            this.gainmapStartOffset = gainmapStartOffset;
            this.gainmapLength = gainmapLength;
        }
    }

    private PhotosMotionPhotoEngine() {
    }

    /**
     * Parses primary JPEG frame boundary, XMP Motion/Ultra HDR markers, embedded ISO BMFF MP4
     * video offset (Pixel {@code GCamera:MicroVideoOffset} / {@code Container:Directory} /
     * Samsung {@code MotionPhoto_Data}), and secondary Ultra HDR gainmap JPEG slice.
     */
    public static MotionAnalysis analyze(byte[] data) {
        if (data == null || data.length < 4 || data.length > MAX_CONTAINER_BYTES
                || (data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return new MotionAnalysis(false, data != null ? data.length : 0, 0,
                    false, -1, 0, "", false, -1, 0);
        }

        boolean sawSos = false;
        int primaryEnd = -1;
        int xmpMicroVideoOffset = -1;
        boolean xmpHasHdrGainmap = false;

        int pos = 2;
        int len = data.length;
        while (pos < len) {
            if ((data[pos] & 0xFF) != 0xFF) break;
            while (pos < len && (data[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) break;
            int marker = data[pos++] & 0xFF;
            if (marker == 0x00) break;
            if (marker == 0xD9) {
                primaryEnd = pos;
                break;
            }
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > len) break;
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) break;

            if (marker == 0xDA) {
                sawSos = true;
                int nextPos = findNextMarkerAfterScan(data, pos + segLen);
                if (nextPos < 0) break;
                pos = nextPos;
                continue;
            }

            if (marker == 0xE1 && segLen > 32) {
                int payloadStart = pos + 2;
                int payloadLen = segLen - 2;
                if (startsWithAscii(data, payloadStart, payloadLen, "http://ns.adobe.com/xap/")) {
                    String xmp = new String(data, payloadStart, Math.min(payloadLen, 16384), StandardCharsets.ISO_8859_1);
                    if (xmp.contains("hdrgm:Version") || xmp.contains("GainMap") || xmp.contains("HDRGainMap")) {
                        xmpHasHdrGainmap = true;
                    }
                    int parsedOff = parseXmpMotionOffset(xmp);
                    if (parsedOff > 0 && parsedOff < len) {
                        xmpMicroVideoOffset = parsedOff;
                    }
                }
            }
            pos += segLen;
        }

        if (!sawSos || primaryEnd <= 0) {
            return new MotionAnalysis(false, len, 0, false, -1, 0, "", false, -1, 0);
        }

        int mp4Start = -1;
        int mp4Len = 0;
        String mp4Brand = "";
        int gainStart = -1;
        int gainLen = 0;

        if (primaryEnd < len) {
            // 1. Check XMP declared offset from end of file first (Google Motion Photo v1/v2 spec)
            if (xmpMicroVideoOffset > 0 && xmpMicroVideoOffset <= (len - primaryEnd)) {
                int cand = len - xmpMicroVideoOffset;
                String brand = validateIsoBmffFtyp(data, cand, len);
                if (!brand.isEmpty()) {
                    mp4Start = cand;
                    mp4Len = len - cand;
                    mp4Brand = brand;
                }
            }
            // 2. Fallback: scan trailer after primary EOI for valid ISO BMFF ftyp box (handles Samsung & stripped XMP)
            if (mp4Start < 0) {
                int scanned = scanForFtypBox(data, primaryEnd, len);
                if (scanned >= primaryEnd) {
                    String brand = validateIsoBmffFtyp(data, scanned, len);
                    if (!brand.isEmpty()) {
                        mp4Start = scanned;
                        mp4Len = len - scanned;
                        mp4Brand = brand;
                    }
                }
            }
            // 3. Detect secondary Ultra HDR Gainmap JPEG (SOI..EOI after primary EOI, before any MP4)
            int gainSearchEnd = mp4Start > primaryEnd ? mp4Start : len;
            int soiIdx = findSecondaryJpegSoi(data, primaryEnd, gainSearchEnd);
            if (soiIdx >= primaryEnd) {
                int secEnd = findJpegEnd(data, soiIdx, gainSearchEnd);
                if (secEnd > soiIdx + 16 && (xmpHasHdrGainmap || secEnd - soiIdx >= 64)) {
                    gainStart = soiIdx;
                    gainLen = secEnd - soiIdx;
                }
            }
        }

        boolean hasGainmap = gainStart >= 0 && gainLen > 0;
        return new MotionAnalysis(
                true,
                len,
                primaryEnd,
                mp4Start >= 0 && mp4Len >= MIN_MP4_BYTES,
                mp4Start,
                mp4Len,
                mp4Brand,
                hasGainmap,
                gainStart,
                gainLen
        );
    }

    /** Extracts byte-exact embedded MP4 video stream with zero re-encoding, or null if not a Motion Photo. */
    public static byte[] extractMotionMp4(byte[] data) {
        MotionAnalysis a = analyze(data);
        if (!a.validJpeg || !a.hasMotionVideo || a.mp4StartOffset < 0 || a.mp4Length < MIN_MP4_BYTES) {
            return null;
        }
        return Arrays.copyOfRange(data, a.mp4StartOffset, a.mp4StartOffset + a.mp4Length);
    }

    /** Returns a clean byte-exact primary JPEG without the trailing embedded Motion MP4 video. */
    public static byte[] extractStillPhotoOnly(byte[] data) {
        MotionAnalysis a = analyze(data);
        if (!a.validJpeg || a.primaryJpegEnd <= 0 || a.primaryJpegEnd > data.length) {
            return null;
        }
        return Arrays.copyOf(data, a.primaryJpegEnd);
    }

    /**
     * Losslessly scrubs EXIF/GPS/XMP/IPTC from the primary JPEG while optionally preserving the
     * secondary Ultra HDR Gainmap JPEG payload (strips any Motion MP4 video).
     */
    public static byte[] scrubPreservingUltraHdr(byte[] data, boolean keepUltraHdrGainmap) {
        MotionAnalysis a = analyze(data);
        if (!a.validJpeg) return null;
        PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(data);
        if (!res.report.validJpeg || res.cleanedBytes == null) return null;
        if (!keepUltraHdrGainmap || !a.hasUltraHdrGainmap) {
            return res.cleanedBytes;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(res.cleanedBytes.length + a.gainmapLength);
        out.write(res.cleanedBytes, 0, res.cleanedBytes.length);
        out.write(data, a.gainmapStartOffset, a.gainmapLength);
        return out.toByteArray();
    }

    public static String formatAnalysisSummary(String fileName, MotionAnalysis a, boolean vi) {
        if (a == null || !a.validJpeg) {
            return vi ? "Tệp không phải JPEG hợp lệ." : "File is not a valid JPEG image.";
        }
        StringBuilder sb = new StringBuilder();
        if (fileName != null && !fileName.isEmpty()) {
            sb.append(vi ? "Tệp: " : "File: ").append(fileName).append('\n');
        }
        sb.append(vi ? "Ảnh JPEG gốc: " : "Primary JPEG: ")
                .append(PhotosStorageHygieneEngine.formatBytes(a.primaryJpegEnd)).append('\n');
        sb.append(vi ? "Video Motion Photo: " : "Embedded Motion MP4: ");
        if (a.hasMotionVideo) {
            sb.append(vi ? "CÓ (" : "YES (")
                    .append(PhotosStorageHygieneEngine.formatBytes(a.mp4Length))
                    .append(", brand=").append(a.mp4Brand).append(")\n");
        } else {
            sb.append(vi ? "Không có\n" : "None\n");
        }
        sb.append(vi ? "Ultra HDR Gainmap (10-bit): " : "Ultra HDR Gainmap (10-bit): ");
        if (a.hasUltraHdrGainmap) {
            sb.append(vi ? "CÓ (" : "YES (")
                    .append(PhotosStorageHygieneEngine.formatBytes(a.gainmapLength)).append(")");
        } else {
            sb.append(vi ? "Không có" : "None");
        }
        return sb.toString();
    }

    /**
     * Inspects a gallery URI on a background thread and presents one-tap Lossless MP4 Extraction
     * and Clean Still Export actions directly to Android MediaStore (zero broad permissions).
     */
    public static void inspectAndShowActionsForUri(Activity activity, Uri uri, String displayName) {
        if (activity == null || uri == null || activity.isFinishing() || activity.isDestroyed()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Analyzing Motion Photo & Ultra HDR…", "Đang phân tích Motion Photo & Ultra HDR…"),
                Toast.LENGTH_SHORT).show();
        Thread worker = new Thread(() -> {
            byte[] bytes = readBoundedUri(appCtx.getContentResolver(), uri, MAX_CONTAINER_BYTES);
            MotionAnalysis analysis = bytes != null ? analyze(bytes) : null;
            activity.runOnUiThread(() -> showMotionResultDialog(activity, displayName, bytes, analysis));
        }, "PhotosX0R-MotionInspect");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showMotionResultDialog(
            Activity activity,
            String displayName,
            byte[] containerBytes,
            MotionAnalysis analysis
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = PhotosI18n.isVietnamese();
        if (analysis == null || !analysis.validJpeg || containerBytes == null) {
            Toast.makeText(activity,
                    PhotosI18n.t("Could not decode JPEG container (max 48 MB)",
                            "Không đọc được ảnh JPEG (tối đa 48 MB)"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        String msg = formatAnalysisSummary(displayName, analysis, vi);
        if (analysis.hasMotionVideo) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Motion Photo & Ultra HDR", "Tách Motion Photo & Ultra HDR"),
                    displayName != null ? displayName : "",
                    msg, false,
                    PhotosI18n.t("Extract MP4", "Tách MP4 gốc"), () -> {
                        final byte[] mp4 = extractMotionMp4(containerBytes);
                        if (mp4 == null) return;
                        saveMediaAsync(activity, mp4, "video/mp4",
                                "PhotosX0R_Motion_" + System.currentTimeMillis() + ".mp4", true);
                    },
                    PhotosI18n.t("Close", "Đóng"), null,
                    PhotosI18n.t("Still Only", "Lưu ảnh tĩnh"), () -> {
                        final byte[] cleanStill = scrubPreservingUltraHdr(containerBytes, analysis.hasUltraHdrGainmap);
                        if (cleanStill == null) return;
                        saveMediaAsync(activity, cleanStill, "image/jpeg",
                                "PhotosX0R_Still_" + System.currentTimeMillis() + ".jpg", false);
                    });
        } else if (analysis.hasUltraHdrGainmap) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Motion Photo & Ultra HDR", "Tách Motion Photo & Ultra HDR"),
                    displayName != null ? displayName : "",
                    msg, false,
                    PhotosI18n.t("Save Clean HDR", "Lưu sạch HDR"), () -> {
                        final byte[] hdrClean = scrubPreservingUltraHdr(containerBytes, true);
                        if (hdrClean == null) return;
                        saveMediaAsync(activity, hdrClean, "image/jpeg",
                                "PhotosX0R_UltraHDR_" + System.currentTimeMillis() + ".jpg", false);
                    },
                    PhotosI18n.t("Close", "Đóng"), null, null, null);
        } else {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Motion Photo & Ultra HDR", "Tách Motion Photo & Ultra HDR"),
                    displayName != null ? displayName : "",
                    msg, false,
                    PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
        }
    }

    private static void saveMediaAsync(Activity activity, byte[] payload, String mime, String fileName, boolean isVideo) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            Uri saved = saveToPublicMediaStore(appCtx, payload, mime, fileName, isVideo);
            PhotosHooks.recordHit(isVideo ? "motion_photo_mp4_extracted" : "motion_photo_still_saved");
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved to Gallery: " + fileName, "Đã lưu vào Thư viện: " + fileName)
                                : PhotosI18n.t("Save failed", "Lưu tệp thất bại"),
                        Toast.LENGTH_LONG).show();
            });
        }, "PhotosX0R-MotionSave").start();
    }

    static Uri saveToPublicMediaStore(Context ctx, byte[] payload, String mime, String fileName, boolean isVideo) {
        return saveToPublicMediaStore(ctx, payload, mime, fileName, isVideo, 0L);
    }

    static Uri saveToPublicMediaStore(Context ctx, byte[] payload, String mime, String fileName,
            boolean isVideo, long dateTakenMs) {
        if (ctx == null || payload == null || payload.length == 0) return null;
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29MediaWriter.write(ctx, payload, mime, fileName, isVideo, dateTakenMs);
        }
        try {
            File dir = new File(
                    Environment.getExternalStoragePublicDirectory(
                            isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES),
                    "PhotosX0R"
            );
            if (!dir.exists() && !dir.mkdirs()) return null;
            File outFile = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(payload);
            }
            if (dateTakenMs > 946684800000L) {
                try {
                    outFile.setLastModified(dateTakenMs);
                } catch (Throwable ignored) {
                }
            }
            try {
                android.media.MediaScannerConnection.scanFile(
                        ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx,
                        new String[]{outFile.getAbsolutePath()},
                        mime != null ? new String[]{mime} : null,
                        null);
            } catch (Throwable ignored) {
            }
            return Uri.fromFile(outFile);
        } catch (Throwable e) {
            PhotosLogger.warn("Legacy media write failed", e);
            return null;
        }
    }

    static Uri saveFileToPublicMediaStore(Context ctx, File srcFile, String mime, String fileName,
            boolean isVideo, long dateTakenMs) {
        if (ctx == null || srcFile == null || !srcFile.isFile() || srcFile.length() <= 0L) return null;
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29MediaWriter.writeFile(ctx, srcFile, mime, fileName, isVideo, dateTakenMs);
        }
        try {
            File dir = new File(
                    Environment.getExternalStoragePublicDirectory(
                            isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES),
                    "PhotosX0R"
            );
            if (!dir.exists() && !dir.mkdirs()) return null;
            File outFile = new File(dir, fileName);
            try (java.io.FileInputStream fis = new java.io.FileInputStream(srcFile);
                 FileOutputStream fos = new FileOutputStream(outFile)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = fis.read(buf)) != -1) {
                    fos.write(buf, 0, n);
                }
            }
            if (dateTakenMs > 946684800000L) {
                try {
                    outFile.setLastModified(dateTakenMs);
                } catch (Throwable ignored) {
                }
            }
            try {
                android.media.MediaScannerConnection.scanFile(
                        ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx,
                        new String[]{outFile.getAbsolutePath()},
                        mime != null ? new String[]{mime} : null,
                        null);
            } catch (Throwable ignored) {
            }
            return Uri.fromFile(outFile);
        } catch (Throwable e) {
            PhotosLogger.warn("Legacy file media write failed", e);
            return null;
        }
    }

    private static final class Api29MediaWriter {
        static Uri write(Context ctx, byte[] payload, String mime, String fileName,
                boolean isVideo, long dateTakenMs) {
            ContentResolver cr = ctx.getContentResolver();
            if (cr == null) return null;
            Uri collection = isVideo
                    ? MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    : MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + "/PhotosX0R");
            if (dateTakenMs > 946684800000L) {
                cv.put(MediaStore.MediaColumns.DATE_TAKEN, dateTakenMs);
            }
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = null;
            try {
                uri = cr.insert(collection, cv);
                if (uri == null) return null;
                try (OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) throw new java.io.IOException("Missing output stream");
                    os.write(payload);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                if (dateTakenMs > 946684800000L) {
                    done.put(MediaStore.MediaColumns.DATE_TAKEN, dateTakenMs);
                }
                if (cr.update(uri, done, null, null) != 1) throw new java.io.IOException("MediaStore publish failed");
                return uri;
            } catch (Throwable e) {
                PhotosLogger.warn("API 29 MediaStore write failed", e);
                if (uri != null) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
                return null;
            }
        }

        static Uri writeFile(Context ctx, File srcFile, String mime, String fileName,
                boolean isVideo, long dateTakenMs) {
            ContentResolver cr = ctx.getContentResolver();
            if (cr == null) return null;
            Uri collection = isVideo
                    ? MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    : MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + "/PhotosX0R");
            if (dateTakenMs > 946684800000L) {
                cv.put(MediaStore.MediaColumns.DATE_TAKEN, dateTakenMs);
            }
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = null;
            try {
                uri = cr.insert(collection, cv);
                if (uri == null) return null;
                try (java.io.FileInputStream fis = new java.io.FileInputStream(srcFile);
                     OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) return null;
                    byte[] buf = new byte[128 * 1024];
                    int n;
                    while ((n = fis.read(buf)) != -1) {
                        os.write(buf, 0, n);
                    }
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                if (dateTakenMs > 946684800000L) {
                    done.put(MediaStore.MediaColumns.DATE_TAKEN, dateTakenMs);
                }
                if (cr.update(uri, done, null, null) != 1) throw new java.io.IOException("MediaStore publish failed");
                return uri;
            } catch (Throwable e) {
                PhotosLogger.warn("API 29 MediaStore file write failed", e);
                if (uri != null) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
                return null;
            }
        }
    }

    private static int parseXmpMotionOffset(String xmp) {
        if (xmp == null || xmp.isEmpty()) return -1;
        String[] keys = {"MicroVideoOffset=\"", "Item:Length=\""};
        for (String key : keys) {
            int idx = xmp.indexOf(key);
            if (idx < 0) continue;
            // For Item:Length ensure it corresponds to a MotionPhoto semantic item nearby
            if ("Item:Length=\"".equals(key) && !xmp.contains("MotionPhoto") && !xmp.contains("video/mp4")) {
                continue;
            }
            int start = idx + key.length();
            int end = xmp.indexOf('"', start);
            if (end > start && end - start <= 12) {
                try {
                    int val = Integer.parseInt(xmp.substring(start, end).trim());
                    if (val >= MIN_MP4_BYTES) return val;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return -1;
    }

    private static String validateIsoBmffFtyp(byte[] data, int offset, int end) {
        if (offset < 0 || offset + 16 > end) return "";
        int boxSize = ((data[offset] & 0xFF) << 24)
                | ((data[offset + 1] & 0xFF) << 16)
                | ((data[offset + 2] & 0xFF) << 8)
                | (data[offset + 3] & 0xFF);
        if (boxSize < 16 || boxSize > 512 || offset + boxSize > end) return "";
        if (data[offset + 4] != 'f' || data[offset + 5] != 't'
                || data[offset + 6] != 'y' || data[offset + 7] != 'p') {
            return "";
        }
        StringBuilder brand = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            int c = data[offset + 8 + i] & 0xFF;
            if (c < 0x20 || c > 0x7E) return "";
            brand.append((char) c);
        }
        return brand.toString().trim();
    }

    private static int scanForFtypBox(byte[] data, int start, int end) {
        int limit = Math.min(end - 12, start + 2 * 1024 * 1024);
        for (int i = Math.max(4, start); i < limit; i++) {
            if (data[i] == 'f' && data[i + 1] == 't' && data[i + 2] == 'y' && data[i + 3] == 'p') {
                int cand = i - 4;
                if (cand >= start && !validateIsoBmffFtyp(data, cand, end).isEmpty()) {
                    return cand;
                }
            }
        }
        return -1;
    }

    private static int findSecondaryJpegSoi(byte[] data, int start, int end) {
        for (int i = start; i < end - 3; i++) {
            if ((data[i] & 0xFF) == 0xFF && (data[i + 1] & 0xFF) == 0xD8 && (data[i + 2] & 0xFF) == 0xFF) {
                return i;
            }
        }
        return -1;
    }

    private static int findJpegEnd(byte[] data, int soi, int end) {
        int pos = soi + 2;
        while (pos < end) {
            if ((data[pos] & 0xFF) != 0xFF) return -1;
            while (pos < end && (data[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= end) return -1;
            int marker = data[pos++] & 0xFF;
            if (marker == 0x00) return -1;
            if (marker == 0xD9) return pos;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > end) return -1;
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > end) return -1;
            if (marker == 0xDA) {
                int nextPos = findNextMarkerAfterScan(data, pos + segLen);
                if (nextPos < 0 || nextPos > end) return -1;
                pos = nextPos;
                continue;
            }
            pos += segLen;
        }
        return -1;
    }

    private static int findNextMarkerAfterScan(byte[] data, int scanStart) {
        int i = scanStart;
        int len = data.length;
        while (i < len) {
            if ((data[i] & 0xFF) != 0xFF) {
                i++;
                continue;
            }
            int j = i + 1;
            while (j < len && (data[j] & 0xFF) == 0xFF) j++;
            if (j >= len) return -1;
            int m = data[j] & 0xFF;
            if (m == 0x00 || (m >= 0xD0 && m <= 0xD7)) {
                i = j + 1;
                continue;
            }
            return i;
        }
        return -1;
    }

    private static boolean startsWithAscii(byte[] data, int off, int len, String prefix) {
        if (len < prefix.length() || off < 0 || off + prefix.length() > data.length) return false;
        for (int i = 0; i < prefix.length(); i++) {
            if ((data[off + i] & 0xFF) != (prefix.charAt(i) & 0xFF)) return false;
        }
        return true;
    }

    private static byte[] readBoundedUri(ContentResolver cr, Uri uri, int maxBytes) {
        if (cr == null || uri == null) return null;
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            if (in == null) return null;
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) return null;
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }
}

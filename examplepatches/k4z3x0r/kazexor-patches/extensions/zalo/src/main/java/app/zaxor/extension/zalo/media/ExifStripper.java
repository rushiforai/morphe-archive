/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import android.content.Context;
import android.media.ExifInterface;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.TimeZone;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Losslessly strips sensitive GPS, camera/device, and timestamp EXIF metadata from outgoing photos
 * before Zalo uploads them, while preserving pixel quality and image orientation.
 */
public final class ExifStripper {
    private ExifStripper() { }

    private static final String TAG = "ExifStripper";
    private static final String CACHE_DIR_NAME = "zaxor_exif_clean";
    private static final long MAX_FILE_BYTES = 40L * 1024L * 1024L;
    private static final long CACHE_TTL_MS = 20L * 60L * 1000L;
    private static final long IN_FLIGHT_GRACE_MS = 2L * 60L * 1000L;
    private static final int MAX_CACHE_FILES = 128;
    private static final Object CACHE_LOCK = new Object();

    /** Standard EXIF tag names (raw string literals to remain 100% Android API 26 compatible). */
    static final String[] SENSITIVE_TAGS = {
        "GPSLatitude", "GPSLatitudeRef", "GPSLongitude", "GPSLongitudeRef",
        "GPSAltitude", "GPSAltitudeRef", "GPSDateStamp", "GPSTimeStamp",
        "GPSProcessingMethod", "GPSAreaInformation", "GPSSpeed", "GPSSpeedRef",
        "GPSImgDirection", "GPSImgDirectionRef", "GPSDestLatitude", "GPSDestLongitude",
        "GPSDestBearing", "GPSDestDistance", "GPSMapDatum", "GPSSatellites", "GPSStatus",
        "Make", "Model", "Software", "DateTime", "DateTimeOriginal", "DateTimeDigitized",
        "SubSecTime", "SubSecTimeOriginal", "SubSecTimeDigitized",
        "OffsetTime", "OffsetTimeOriginal", "OffsetTimeDigitized",
        "Artist", "Copyright", "UserComment", "ImageDescription", "ImageUniqueID",
        "CameraOwnerName", "BodySerialNumber", "LensMake", "LensModel", "LensSerialNumber",
        "MakerNote",
    };

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.STRIP_PHOTO_EXIF, false);
    }

    /** Pure JPEG extension check for unit tests and fast-path filtering. */
    public static boolean isSupportedImagePath(String path) {
        if (path == null || path.isEmpty()) return false;
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".jpe");
    }

    /**
     * Hooked at entry of Zalo's centralized photo upload builder ({@code Lr3s.c}). Returns a
     * sanitized temp copy in app cache with sensitive EXIF tags stripped, or the original path
     * if disabled, unsupported, or on any error.
     */
    public static String sanitizePhotoPath(String path) {
        try {
            if (path == null || path.isEmpty() || !isSupportedImagePath(path)) return path;
            Context context = ZaloEnv.appContext(Patch.STRIP_PHOTO_EXIF);
            if (!isEnabled(context)) return path;
            File source = new File(path);
            if (!source.isFile()) return path;
            long len = source.length();
            if (len <= 0L || len > MAX_FILE_BYTES) return path;

            File cacheDir = new File(context.getCacheDir(), CACHE_DIR_NAME);
            if (!cacheDir.isDirectory() && !cacheDir.mkdirs()) return path;
            String canonicalSrc = source.getCanonicalPath();
            String canonicalCache = cacheDir.getCanonicalPath();
            if (canonicalSrc.startsWith(canonicalCache + File.separator)) return path;

            pruneCache(cacheDir);
            // A path, size and timestamp can repeat after an edit. Never reuse another upload's copy.
            boolean keepTime = ZaxorPrefs.bool(context, ZaxorPrefs.EXIF_KEEP_CAPTURE_TIME, false);
            long modified = source.lastModified();
            File tmp = File.createTempFile("clean_", ".jpg", cacheDir);
            boolean published = false;
            try {
                if (!stripJpegMetadataFile(source, tmp)) {
                    // Preserve the existing best-effort fallback for nonstandard JPEGs.
                    copyFile(source, tmp);
                    stripExifAttributes(tmp);
                } else {
                    restoreAllowedFields(source, tmp, keepTime);
                }
                if (source.length() != len || source.lastModified() != modified || tmp.length() == 0) return path;
                if (keepTime && !ZaxorPrefs.bool(context, ZaxorPrefs.EXIF_KEEP_CAPTURE_TIME, false)) {
                    if (!stripJpegMetadataFile(source, tmp)) return path;
                    restoreAllowedFields(source, tmp, false);
                }
                Hits.stripPhotoExif();
                published = true;
                return tmp.getAbsolutePath();
            } finally {
                if (!published) tmp.delete();
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.STRIP_PHOTO_EXIF, TAG, "EXIF strip failed; using original photo", failure);
            return path;
        }
    }

    static String captureTime(String value, boolean allowed) {
        if (!allowed || value == null || value.length() != 19 ||
                !value.matches("[0-9]{4}:[0-9]{2}:[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}")) return null;
        SimpleDateFormat format = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        format.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        return format.parse(value, pos) != null && pos.getIndex() == value.length() ? value : null;
    }

    private static void restoreAllowedFields(File source, File copy, boolean keepTime) throws IOException {
        ExifInterface original;
        try {
            original = new ExifInterface(source.getAbsolutePath());
        } catch (IOException | RuntimeException unreadable) {
            return; // Keep the stripped JPEG even when the source EXIF is malformed.
        }
        int orientation = original.getAttributeInt("Orientation", 1);
        String time = keepTime ? captureTime(original.getAttribute("DateTimeOriginal"), true) : null;
        boolean rotated = orientation >= 2 && orientation <= 8;
        if (!rotated && time == null) return;
        try {
            ExifInterface clean = new ExifInterface(copy.getAbsolutePath());
            if (rotated) clean.setAttribute("Orientation", Integer.toString(orientation));
            if (time != null) clean.setAttribute("DateTimeOriginal", time);
            clean.saveAttributes();
            if (time != null && time.equals(new ExifInterface(copy.getAbsolutePath()).getAttribute("DateTimeOriginal"))) {
                ZaxorLog.i(Patch.STRIP_PHOTO_EXIF, TAG, "JPEG capture date retained");
            }
        } catch (IOException | RuntimeException failedWrite) {
            // A partial EXIF rewrite must never be shared. Rebuild the sanitized copy from scratch.
            if (!stripJpegMetadataFile(source, copy)) throw new IOException("JPEG rebuild failed");
        }
    }

    /**
     * Streaming lossless JPEG metadata stripper (O(1) memory; drops APP1/APP12/APP13/COM and
     * truncates cleanly at primary EOI 0xFFD9 to strip appended Motion Photo MP4 / UltraHDR MPF
     * secondary images while supporting multi-scan progressive JPEGs).
     */
    public static boolean stripJpegMetadataFile(File src, File dst) {
        try (InputStream in = new BufferedInputStream(new FileInputStream(src), 16384);
             OutputStream out = new BufferedOutputStream(new FileOutputStream(dst), 16384)) {
            int b0 = in.read();
            int b1 = in.read();
            if (b0 != 0xFF || b1 != 0xD8) return false;
            out.write(0xFF);
            out.write(0xD8);
            byte[] buf = new byte[16384];
            int pendingMarker = -1;
            while (true) {
                int marker;
                if (pendingMarker >= 0) {
                    marker = pendingMarker;
                    pendingMarker = -1;
                } else {
                    int prefix = in.read();
                    if (prefix != 0xFF) return false;
                    marker = in.read();
                    while (marker == 0xFF) marker = in.read();
                    if (marker == -1) return false;
                }
                if (marker == 0xD9) { // Primary EOI — stop immediately (drops Motion Photo MP4 / MPF tails).
                    out.write(0xFF);
                    out.write(0xD9);
                    out.flush();
                    return true;
                }
                if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) {
                    out.write(0xFF);
                    out.write(marker);
                    continue;
                }
                int lenHi = in.read();
                int lenLo = in.read();
                if (lenHi == -1 || lenLo == -1) return false;
                int segLen = (lenHi << 8) | lenLo;
                if (segLen < 2) return false;
                int payload = segLen - 2;
                if (marker == 0xDA) { // SOS — copy header, then scan entropy-coded stream to next marker.
                    out.write(0xFF);
                    out.write(0xDA);
                    out.write(lenHi);
                    out.write(lenLo);
                    int rem = payload;
                    while (rem > 0) {
                        int n = in.read(buf, 0, Math.min(buf.length, rem));
                        if (n <= 0) return false;
                        out.write(buf, 0, n);
                        rem -= n;
                    }
                    while (true) {
                        int b = in.read();
                        if (b == -1) return false;
                        if (b != 0xFF) {
                            out.write(b);
                            continue;
                        }
                        int next = in.read();
                        while (next == 0xFF) next = in.read();
                        if (next == -1) return false;
                        if (next == 0x00 || (next >= 0xD0 && next <= 0xD7)) {
                            out.write(0xFF);
                            out.write(next);
                            continue;
                        }
                        pendingMarker = next;
                        break;
                    }
                    continue;
                }
                boolean drop = (marker == 0xE1 || marker == 0xEC || marker == 0xED || marker == 0xFE);
                if (!drop) {
                    out.write(0xFF);
                    out.write(marker);
                    out.write(lenHi);
                    out.write(lenLo);
                }
                int rem = payload;
                while (rem > 0) {
                    int n = in.read(buf, 0, Math.min(buf.length, rem));
                    if (n <= 0) return false;
                    if (!drop) out.write(buf, 0, n);
                    rem -= n;
                }
            }
        } catch (IOException ignored) {
            return false;
        }
    }

    /** Strips sensitive tags losslessly via ExifInterface while keeping Orientation intact. */
    private static void stripExifAttributes(File jpegFile) throws IOException {
        ExifInterface exif = new ExifInterface(jpegFile.getAbsolutePath());
        String orientation = exif.getAttribute("Orientation");
        boolean modified = false;
        for (String tag : SENSITIVE_TAGS) {
            if (exif.getAttribute(tag) != null) {
                exif.setAttribute(tag, null);
                modified = true;
            }
        }
        if (orientation != null) {
            exif.setAttribute("Orientation", orientation);
        }
        if (modified) {
            exif.saveAttributes();
        }
    }

    /**
     * Pure lossless binary JPEG segment sanitizer (drops APP1 EXIF/XMP, APP12, APP13 IPTC, and COM
     * comment segments, supports multi-scan progressive JPEGs, and truncates cleanly at primary EOI
     * 0xFFD9 to strip appended Android Motion Photo MP4 / UltraHDR secondary images).
     */
    public static byte[] stripJpegMetadataSegments(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 4) return jpeg;
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) return jpeg;

        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length);
        out.write(0xFF);
        out.write(0xD8);
        int pos = 2;
        int pendingMarker = -1;
        while (pendingMarker >= 0 || pos + 1 < jpeg.length) {
            int marker;
            if (pendingMarker >= 0) {
                marker = pendingMarker;
                pendingMarker = -1;
            } else {
                if ((jpeg[pos] & 0xFF) != 0xFF) {
                    return jpeg;
                }
                while (pos < jpeg.length && (jpeg[pos] & 0xFF) == 0xFF) pos++;
                if (pos >= jpeg.length) return jpeg;
                marker = jpeg[pos++] & 0xFF;
            }
            if (marker == 0xD9) { // Primary EOI — stop immediately.
                out.write(0xFF);
                out.write(0xD9);
                return out.toByteArray();
            }
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }
            if (pos + 1 >= jpeg.length) return jpeg;
            int segLen = ((jpeg[pos] & 0xFF) << 8) | (jpeg[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > jpeg.length) return jpeg;
            if (marker == 0xDA) { // SOS — write header, then scan entropy-coded data to next marker.
                out.write(0xFF);
                out.write(0xDA);
                out.write(jpeg, pos, segLen);
                pos += segLen;
                boolean foundNext = false;
                while (pos < jpeg.length) {
                    int b = jpeg[pos++] & 0xFF;
                    if (b != 0xFF) {
                        out.write(b);
                        continue;
                    }
                    while (pos < jpeg.length && (jpeg[pos] & 0xFF) == 0xFF) pos++;
                    if (pos >= jpeg.length) return jpeg;
                    int next = jpeg[pos++] & 0xFF;
                    if (next == 0x00 || (next >= 0xD0 && next <= 0xD7)) {
                        out.write(0xFF);
                        out.write(next);
                        continue;
                    }
                    pendingMarker = next;
                    foundNext = true;
                    break;
                }
                if (!foundNext) return jpeg;
                continue;
            }
            boolean drop = (marker == 0xE1 || marker == 0xEC || marker == 0xED || marker == 0xFE);
            if (!drop) {
                out.write(0xFF);
                out.write(marker);
                out.write(jpeg, pos, segLen);
            }
            pos += segLen;
        }
        return jpeg;
    }

    private static void copyFile(File src, File dst) throws IOException {
        byte[] buf = new byte[16384];
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            int n;
            while ((n = in.read(buf)) >= 0) {
                if (n > 0) out.write(buf, 0, n);
            }
        }
    }

    private static void pruneCache(File dir) {
        synchronized (CACHE_LOCK) {
            File[] files = dir.listFiles();
            if (files == null || files.length == 0) return;
            long now = System.currentTimeMillis();
            long cutoff = now - CACHE_TTL_MS;
            long inFlightFloor = now - IN_FLIGHT_GRACE_MS;
            List<FileStamp> evictable = new ArrayList<>();
            int remaining = 0;
            for (File f : files) {
                long mtime = f.lastModified();
                if (mtime < cutoff) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                } else {
                    remaining++;
                    if (mtime < inFlightFloor) evictable.add(new FileStamp(f, mtime));
                }
            }
            if (remaining > MAX_CACHE_FILES && !evictable.isEmpty()) {
                Collections.sort(evictable, (a, b) -> Long.compare(a.mtime, b.mtime));
                int toDelete = remaining - MAX_CACHE_FILES;
                for (FileStamp fs : evictable) {
                    if (toDelete <= 0) break;
                    if (fs.file.exists() && fs.file.delete()) toDelete--;
                }
            }
        }
    }

    private static final class FileStamp {
        final File file;
        final long mtime;
        FileStamp(File file, long mtime) { this.file = file; this.mtime = mtime; }
    }
}

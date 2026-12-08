/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.media;

import android.graphics.Bitmap;
import android.media.ExifInterface;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Handles high-quality photo uploads (JPEG 100% + high_quality_media_upload flag) and lossless
 * privacy scrubbing of EXIF/GPS/camera/XMP/Motion-Photo metadata on upload.
 */
public final class ThreadsMediaCreation {
    private static final byte[] ICC_PROFILE_MAGIC = new byte[]{
            'I', 'C', 'C', '_', 'P', 'R', 'O', 'F', 'I', 'L', 'E', 0
    };

    /**
     * Safe geometric / color tags preserved when reading ExifInterface so photos never rotate
     * sideways or fail dimension checks while all GPS, camera model, lens, serial, software,
     * timestamp, and thumbnail metadata are suppressed.
     */
    private static final Set<String> SAFE_GEOMETRIC_EXIF_TAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.TAG_IMAGE_WIDTH,
            ExifInterface.TAG_IMAGE_LENGTH,
            ExifInterface.TAG_PIXEL_X_DIMENSION,
            ExifInterface.TAG_PIXEL_Y_DIMENSION,
            ExifInterface.TAG_COLOR_SPACE,
            ExifInterface.TAG_BITS_PER_SAMPLE,
            ExifInterface.TAG_SAMPLES_PER_PIXEL,
            ExifInterface.TAG_PHOTOMETRIC_INTERPRETATION,
            ExifInterface.TAG_COMPRESSION,
            ExifInterface.TAG_X_RESOLUTION,
            ExifInterface.TAG_Y_RESOLUTION,
            ExifInterface.TAG_RESOLUTION_UNIT
    )));

    private ThreadsMediaCreation() {
    }

    /** Called at entry of Threads' {@code high_quality_media_upload} preference reader. */
    public static boolean forceHighQualityUpload() {
        try {
            HookStatus.invoked(FamilyNames.HIGH_QUALITY_UPLOADS);
            if (!Utils.settingsReady() || !Settings.HIGH_QUALITY_UPLOADS.get()) return false;
            HookStatus.counted(FamilyNames.HIGH_QUALITY_UPLOADS, "high-quality upload flag forced");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIGH_QUALITY_UPLOADS, "high_quality_media_upload", t);
            return false;
        }
    }

    /**
     * Shared {@link Bitmap#compress} intercept supporting both High-quality photo uploads (JPEG
     * quality -> 100) and Strip photo EXIF &amp; GPS on upload (strict ITU-T T.81 allowlist).
     */
    public static boolean compressBitmap(Bitmap bitmap, Bitmap.CompressFormat format,
                                         int quality, OutputStream out) {
        if (bitmap == null || format == null || out == null) return false;
        int effectiveQuality = quality;
        boolean stripExif = false;
        try {
            if (SettingsStatus.highQualityUploads() && Utils.settingsReady()
                    && Settings.HIGH_QUALITY_UPLOADS.get()) {
                HookStatus.invoked(FamilyNames.HIGH_QUALITY_UPLOADS);
                if (format == Bitmap.CompressFormat.JPEG && effectiveQuality < 100) {
                    effectiveQuality = 100;
                    HookStatus.counted(FamilyNames.HIGH_QUALITY_UPLOADS, "JPEG quality boosted to 100");
                }
            }
            if (SettingsStatus.stripUploadExifGps() && Utils.settingsReady()
                    && Settings.STRIP_UPLOAD_EXIF_GPS.get()
                    && format == Bitmap.CompressFormat.JPEG) {
                HookStatus.invoked(FamilyNames.STRIP_UPLOAD_EXIF_GPS);
                stripExif = true;
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "compressBitmap", t);
        }

        if (!stripExif) {
            return bitmap.compress(format, effectiveQuality, out);
        }

        byte[] clean;
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream(65536);
            boolean ok = bitmap.compress(format, effectiveQuality, buffer);
            if (!ok) return false;
            byte[] raw = buffer.toByteArray();
            clean = scrubJpegExifGps(raw);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "scrubJpegStream", t);
            return bitmap.compress(format, effectiveQuality, out);
        }
        try {
            out.write(clean);
            HookStatus.counted(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "JPEG uploads scrubbed");
            return true;
        } catch (Throwable t) {
            // Never fall back to bitmap.compress(out) after partial write to avoid corrupting the stream.
            HookStatus.threw(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "writeCleanJpeg", t);
            return false;
        }
    }

    public static boolean isSafeGeometricExifTag(String tag) {
        return tag != null && SAFE_GEOMETRIC_EXIF_TAGS.contains(tag);
    }

    private static boolean isExifStripActive() {
        try {
            return SettingsStatus.stripUploadExifGps()
                    && Utils.settingsReady()
                    && Settings.STRIP_UPLOAD_EXIF_GPS.get();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String getExifAttribute(ExifInterface exif, String tag) {
        if (exif == null) return null;
        if (isExifStripActive() && !isSafeGeometricExifTag(tag)) {
            HookStatus.invoked(FamilyNames.STRIP_UPLOAD_EXIF_GPS);
            HookStatus.counted(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "EXIF tag reads blocked");
            return null;
        }
        return exif.getAttribute(tag);
    }

    public static int getExifAttributeInt(ExifInterface exif, String tag, int defaultValue) {
        if (exif == null) return defaultValue;
        if (isExifStripActive() && !isSafeGeometricExifTag(tag)) {
            HookStatus.invoked(FamilyNames.STRIP_UPLOAD_EXIF_GPS);
            HookStatus.counted(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "EXIF int reads blocked");
            return defaultValue;
        }
        return exif.getAttributeInt(tag, defaultValue);
    }

    public static double getExifAttributeDouble(ExifInterface exif, String tag, double defaultValue) {
        if (exif == null) return defaultValue;
        if (isExifStripActive() && !isSafeGeometricExifTag(tag)) {
            HookStatus.invoked(FamilyNames.STRIP_UPLOAD_EXIF_GPS);
            HookStatus.counted(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "EXIF double reads blocked");
            return defaultValue;
        }
        return exif.getAttributeDouble(tag, defaultValue);
    }

    @SuppressWarnings("deprecation")
    public static boolean getExifLatLong(ExifInterface exif, float[] output) {
        if (exif == null) return false;
        if (isExifStripActive()) {
            HookStatus.invoked(FamilyNames.STRIP_UPLOAD_EXIF_GPS);
            HookStatus.counted(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "EXIF GPS reads blocked");
            return false;
        }
        return exif.getLatLong(output);
    }

    public static boolean hasExifThumbnail(ExifInterface exif) {
        if (exif == null) return false;
        if (isExifStripActive()) {
            HookStatus.invoked(FamilyNames.STRIP_UPLOAD_EXIF_GPS);
            HookStatus.counted(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "EXIF thumbnails stripped");
            return false;
        }
        return exif.hasThumbnail();
    }

    public static byte[] getExifThumbnail(ExifInterface exif) {
        if (exif == null) return null;
        if (isExifStripActive()) {
            HookStatus.invoked(FamilyNames.STRIP_UPLOAD_EXIF_GPS);
            HookStatus.counted(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "EXIF thumbnails stripped");
            return null;
        }
        return exif.getThumbnail();
    }

    private static boolean isIccProfileSegment(byte[] data, int payloadStart, int payloadLen) {
        if (payloadLen < ICC_PROFILE_MAGIC.length) return false;
        for (int k = 0; k < ICC_PROFILE_MAGIC.length; k++) {
            if (data[payloadStart + k] != ICC_PROFILE_MAGIC[k]) return false;
        }
        return true;
    }

    /**
     * Strict ITU-T T.81 JPEG metadata allowlist scrubber:
     * preserves SOI, APP0 (JFIF), APP2 (ICC_PROFILE only), APP14 (Adobe), quantization/Huffman/SOF
     * tables, and the primary SOS..EOI entropy scan; strips APP1 (EXIF/GPS/XMP), APP13 (IPTC),
     * COM (comments), all unknown APPn markers, and any post-EOI Motion Photo / UltraHDR trailers.
     */
    public static byte[] scrubJpegExifGps(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 4
                || (jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8) {
            return jpegBytes;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpegBytes.length);
        out.write(0xFF);
        out.write(0xD8);
        int i = 2;
        int n = jpegBytes.length;
        while (i < n) {
            if ((jpegBytes[i] & 0xFF) != 0xFF) {
                // Unexpected non-marker before SOS: fail closed without dumping unparsed metadata.
                break;
            }
            while (i < n && (jpegBytes[i] & 0xFF) == 0xFF) {
                i++;
            }
            if (i >= n) break;
            int marker = jpegBytes[i] & 0xFF;
            i++;
            if (marker == 0x00 || marker == 0x01 || marker == 0xD8 || (marker >= 0xD0 && marker <= 0xD7)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }
            if (marker == 0xD9) {
                out.write(0xFF);
                out.write(0xD9);
                break;
            }
            if (marker == 0xDA) {
                out.write(0xFF);
                out.write(0xDA);
                if (i + 2 > n) break;
                int sosLen = ((jpegBytes[i] & 0xFF) << 8) | (jpegBytes[i + 1] & 0xFF);
                if (sosLen < 2 || i + sosLen > n) break;
                out.write(jpegBytes, i, sosLen);
                int scanStart = i + sosLen;
                int scanEnd = n;
                for (int p = scanStart; p + 1 < n; p++) {
                    if ((jpegBytes[p] & 0xFF) == 0xFF) {
                        int next = jpegBytes[p + 1] & 0xFF;
                        if (next == 0x00 || (next >= 0xD0 && next <= 0xD7)) {
                            p++;
                            continue;
                        }
                        if (next == 0xD9) {
                            scanEnd = p + 2;
                            break;
                        }
                    }
                }
                out.write(jpegBytes, scanStart, scanEnd - scanStart);
                break;
            }
            if (i + 2 > n) break;
            int segLen = ((jpegBytes[i] & 0xFF) << 8) | (jpegBytes[i + 1] & 0xFF);
            if (segLen < 2 || i + segLen > n) break;
            boolean strip = (marker == 0xFE)
                    || (marker >= 0xE0 && marker <= 0xEF
                        && marker != 0xE0
                        && marker != 0xEE
                        && !(marker == 0xE2 && isIccProfileSegment(jpegBytes, i + 2, segLen - 2)));
            if (!strip) {
                out.write(0xFF);
                out.write(marker);
                out.write(jpegBytes, i, segLen);
            }
            i += segLen;
        }
        return out.toByteArray();
    }
}

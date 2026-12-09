/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.media;

import android.graphics.Bitmap;
import android.media.ExifInterface;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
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
    public static final int MAX_JPEG_BYTES = 32 * 1024 * 1024;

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
            if (isExifStripActive() && format == Bitmap.CompressFormat.JPEG) {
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
            byte[] scrubbed = scrubJpegStrictOrNull(raw);
            clean = scrubbed != null ? scrubbed : raw;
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

    public static boolean isExifStripActive() {
        try {
            return isExifStripActiveForFlags(
                    SettingsStatus.stripUploadExifGps(),
                    SettingsStatus.threadsPreUploadExifStrip()
            );
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isExifStripActiveForFlags(boolean stripUploadPatched, boolean waveVStripPatched) {
        if (!Utils.settingsReady()) return false;
        return (stripUploadPatched && Settings.STRIP_UPLOAD_EXIF_GPS.get())
                || (waveVStripPatched && Settings.THREADS_PRE_UPLOAD_EXIF_STRIP.get());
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
     * enforces 32 MiB cap, rejects 0x00 outside scans, preserves SOI, JFIF APP0 (stripping embedded
     * thumbnails with Xthumb=0/Ythumb=0), APP2 (ICC_PROFILE only), APP14 (Adobe), coding tables
     * (DQT/DHT/DRI/DNL/DHP/EXP/SOF*), Orientation (0x0112 values 2..8 via minimal sanitized 1-tag EXIF),
     * and progressive/multi-scan SOS..EOI streams; strips APP1 EXIF/XMP, APP13 IPTC, COM, unknown APPn,
     * and post-EOI Motion Photo / UltraHDR trailers.
     *
     * @return scrubbed JPEG bytes, or original input untouched if input is null/non-JPEG/invalid/oversized.
     */
    public static byte[] scrubJpegExifGps(byte[] jpegBytes) {
        byte[] scrubbed = scrubJpegStrictOrNull(jpegBytes);
        return scrubbed != null ? scrubbed : jpegBytes;
    }

    /**
     * Strict ITU-T T.81 JPEG allowlist scrubber returning {@code null} when input fails validation
     * (null, oversized &gt;32 MiB, invalid SOI, unexpected non-0xFF framing, illegal 0x00 marker,
     * truncated length, or missing SOS/EOI).
     */
    public static byte[] scrubJpegStrictOrNull(byte[] data) {
        if (data == null || data.length < 4 || data.length > MAX_JPEG_BYTES
                || (data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
        out.write(0xFF);
        out.write(0xD8); // SOI

        boolean sawSos = false;
        boolean sawEoi = false;
        boolean orientationEmitted = false;
        int pos = 2;
        int len = data.length;
        while (pos < len) {
            if ((data[pos] & 0xFF) != 0xFF) {
                return null;
            }
            while (pos < len && (data[pos] & 0xFF) == 0xFF) {
                pos++;
            }
            if (pos >= len) {
                return null;
            }
            int marker = data[pos++] & 0xFF;

            // 0x00 is byte-stuffing only valid inside entropy-coded scans, never as a marker
            if (marker == 0x00) {
                return null;
            }

            // EOI: emit EOI and drop any post-EOI Motion Photo / UltraHDR trailers
            if (marker == 0xD9) {
                out.write(0xFF);
                out.write(0xD9);
                sawEoi = true;
                break;
            }

            // Standalone markers (TEM, RST0..RST7, SOI)
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }

            if (pos + 2 > len) {
                return null;
            }
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) {
                return null;
            }

            // Progressive/multi-scan safe SOS handling: copy header + entropy data up to next real marker
            if (marker == 0xDA) {
                sawSos = true;
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
                int scanStart = pos + segLen;
                int nextMarkerPos = findNextMarkerAfterScan(data, scanStart);
                if (nextMarkerPos < 0) {
                    return null;
                }
                out.write(data, scanStart, nextMarkerPos - scanStart);
                pos = nextMarkerPos;
                continue;
            }

            int payloadStart = pos + 2;
            int payloadLen = segLen - 2;
            boolean keep = shouldKeepSegment(marker, data, payloadStart, payloadLen);

            int preservedOrientation = 1;
            if (marker == 0xE1 && startsWithAscii(data, payloadStart, payloadLen, "Exif\u0000\u0000")) {
                int[] meta = inspectTiffIfd0(data, payloadStart + 6, payloadLen - 6);
                if (meta[1] >= 2 && meta[1] <= 8) {
                    preservedOrientation = meta[1];
                }
            }

            if (marker == 0xE1 && preservedOrientation >= 2 && preservedOrientation <= 8) {
                if (!orientationEmitted) {
                    writeMinimalOrientationExif(out, preservedOrientation);
                    orientationEmitted = true;
                }
            } else if (marker == 0xE0 && keep && (payloadLen > 14
                    || data[payloadStart + 12] != 0 || data[payloadStart + 13] != 0)) {
                // JFIF with embedded thumbnail: strip thumbnail bytes and zero Xthumb/Ythumb cleanly.
                out.write(0xFF);
                out.write(0xE0);
                out.write(0x00);
                out.write(16); // length = 2 + 14
                out.write(data, payloadStart, 12);
                out.write(0x00); // Xthumbnail = 0
                out.write(0x00); // Ythumbnail = 0
            } else if (keep) {
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
            }
            pos += segLen;
        }
        return (sawSos && sawEoi) ? out.toByteArray() : null;
    }

    private static boolean shouldKeepSegment(int marker, byte[] data, int payloadStart, int payloadLen) {
        if (marker == 0xC4 || marker == 0xDB || marker == 0xDD || marker == 0xDC || marker == 0xDE || marker == 0xDF) {
            return true;
        }
        if (marker >= 0xC0 && marker <= 0xCF && marker != 0xC8) {
            return true;
        }
        if (marker == 0xE0) {
            return payloadLen >= 14 && startsWithAscii(data, payloadStart, payloadLen, "JFIF\u0000");
        }
        if (marker == 0xE2) {
            return isIccProfileSegment(data, payloadStart, payloadLen);
        }
        if (marker == 0xEE) {
            return startsWithAscii(data, payloadStart, payloadLen, "Adobe");
        }
        return false;
    }

    private static int findNextMarkerAfterScan(byte[] data, int start) {
        int i = start;
        int len = data.length;
        while (i < len - 1) {
            if ((data[i] & 0xFF) == 0xFF) {
                int j = i + 1;
                while (j < len && (data[j] & 0xFF) == 0xFF) {
                    j++;
                }
                if (j >= len) return -1;
                int next = data[j] & 0xFF;
                if (next == 0x00 || (next >= 0xD0 && next <= 0xD7)) {
                    i = j + 1;
                    continue;
                }
                return i;
            }
            i++;
        }
        return -1;
    }

    private static boolean startsWithAscii(byte[] data, int offset, int len, String prefix) {
        byte[] p = prefix.getBytes(StandardCharsets.ISO_8859_1);
        if (len < p.length || offset < 0 || offset + p.length > data.length) return false;
        for (int i = 0; i < p.length; i++) {
            if (data[offset + i] != p[i]) return false;
        }
        return true;
    }

    private static void writeMinimalOrientationExif(ByteArrayOutputStream out, int orientation) {
        byte[] seg = new byte[]{
                (byte) 0xFF, (byte) 0xE1, 0x00, 34,
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08,
                0x00, 0x01,
                0x01, 0x12, 0x00, 0x03, 0x00, 0x00, 0x00, 0x01,
                0x00, (byte) orientation, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00
        };
        out.write(seg, 0, seg.length);
    }

    /** Returns {hasGps (0/1), orientation (1..8)} with unsigned-long IFD0 offset & TIFF 0x002A magic check. */
    private static int[] inspectTiffIfd0(byte[] data, int tiffStart, int tiffLen) {
        int[] out = new int[]{0, 1};
        try {
            if (tiffStart < 0 || tiffLen < 14 || tiffStart > data.length - tiffLen) return out;
            boolean little = data[tiffStart] == 'I' && data[tiffStart + 1] == 'I';
            boolean big = data[tiffStart] == 'M' && data[tiffStart + 1] == 'M';
            if (!little && !big) return out;
            if (readU16(data, tiffStart + 2, little) != 0x002A) return out;
            long ifdOffset = readU32(data, tiffStart + 4, little) & 0xFFFFFFFFL;
            if (ifdOffset < 8L || ifdOffset > (long) tiffLen - 2L) return out;
            int pos = tiffStart + (int) ifdOffset;
            int tiffEnd = tiffStart + tiffLen;
            int entryCount = readU16(data, pos, little);
            pos += 2;
            for (int i = 0; i < entryCount && pos <= tiffEnd - 12; i++, pos += 12) {
                int tag = readU16(data, pos, little);
                if (tag == 0x8825) {
                    out[0] = 1;
                } else if (tag == 0x0112) {
                    int type = readU16(data, pos + 2, little);
                    if (type == 3) {
                        int val = readU16(data, pos + 8, little);
                        if (val >= 1 && val <= 8) out[1] = val;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static int readU16(byte[] b, int off, boolean little) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        return little ? (b0 | (b1 << 8)) : ((b0 << 8) | b1);
    }

    private static int readU32(byte[] b, int off, boolean little) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        int b2 = b[off + 2] & 0xFF;
        int b3 = b[off + 3] & 0xFF;
        return little
                ? (b0 | (b1 << 8) | (b2 << 16) | (b3 << 24))
                : ((b0 << 24) | (b1 << 16) | (b2 << 8) | b3);
    }
}

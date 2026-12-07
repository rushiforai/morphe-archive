package app.morphe.extension.gphotos.mediascanner;

import android.content.ContentResolver;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Bounded-memory, pure-Java + Android-fallback media metadata extractor.
 * Supports JPEG, PNG, WebP, GIF, BMP, HEIC/HEIF/AVIF, DNG/TIFF, MP4, MOV, M4V, 3GP, MKV, WebM.
 * Safely handles corrupt, truncated, or malformed metadata without crashing or leaking memory.
 */
public final class MetadataExtractor {

    private static final int HEADER_BUFFER_LIMIT = 65536; // 64 KB max buffer for stream headers
    private static final int HASH_SAMPLE_BYTES = 4096;    // 4 KB head + 4 KB tail for move/rename identity

    public static final class MediaMetadata {
        public final boolean isValidMedia;
        public final int width;
        public final int height;
        public final int orientation;
        public final long dateTakenMs;
        public final long durationMs;
        public final String contentIdentityHash;

        public MediaMetadata(
                boolean isValidMedia,
                int width,
                int height,
                int orientation,
                long dateTakenMs,
                long durationMs,
                String contentIdentityHash
        ) {
            this.isValidMedia = isValidMedia;
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
            this.orientation = normalizeOrientation(orientation);
            this.dateTakenMs = dateTakenMs;
            this.durationMs = Math.max(0L, durationMs);
            this.contentIdentityHash = contentIdentityHash != null ? contentIdentityHash : "";
        }

        public static MediaMetadata invalid() {
            return new MediaMetadata(false, 0, 0, 0, 0L, 0L, "");
        }
    }

    private MetadataExtractor() {
    }

    public static int normalizeOrientation(int degrees) {
        int norm = ((degrees % 360) + 360) % 360;
        if (norm == 90 || norm == 180 || norm == 270) {
            return norm;
        }
        return 0;
    }

    public static int exifOrientationToDegrees(int exifOrientation) {
        switch (exifOrientation) {
            case 3:
            case 4:
                return 180;
            case 5:
            case 6:
                return 90;
            case 7:
            case 8:
                return 270;
            default:
                return 0;
        }
    }

    /**
     * Extracts metadata from a local filesystem File with bounded O(1) memory.
     */
    public static MediaMetadata extractFromFile(File file, int mediaType, long fallbackLastModifiedMs) {
        if (file == null || !file.isFile() || !file.canRead()) {
            return MediaMetadata.invalid();
        }
        long length = file.length();
        if (length < MediaScannerConfig.MIN_VALID_FILE_SIZE_BYTES) {
            return MediaMetadata.invalid();
        }

        byte[] header;
        try (FileInputStream fis = new FileInputStream(file)) {
            int toRead = (int) Math.min(length, HEADER_BUFFER_LIMIT);
            header = readUpTo(fis, toRead);
        } catch (Throwable t) {
            return MediaMetadata.invalid();
        }

        if (header.length < 12) {
            return MediaMetadata.invalid();
        }

        String identityHash = computeFileIdentityHash(file, length, header);
        long fallbackDate = fallbackLastModifiedMs > 0 ? fallbackLastModifiedMs : System.currentTimeMillis();

        if (mediaType == MediaScannerConfig.MEDIA_TYPE_IMAGE) {
            return extractImageMetadata(header, file, null, null, fallbackDate, identityHash);
        } else if (mediaType == MediaScannerConfig.MEDIA_TYPE_VIDEO) {
            return extractVideoMetadata(header, file, null, null, fallbackDate, identityHash);
        }
        return MediaMetadata.invalid();
    }

    /**
     * Extracts metadata from a SAF Document Uri via ContentResolver stream.
     */
    public static MediaMetadata extractFromSafUri(
            ContentResolver resolver,
            Uri safUri,
            int mediaType,
            long knownSize,
            long fallbackLastModifiedMs
    ) {
        if (resolver == null || safUri == null) {
            return MediaMetadata.invalid();
        }
        if (knownSize >= 0 && knownSize < MediaScannerConfig.MIN_VALID_FILE_SIZE_BYTES) {
            return MediaMetadata.invalid();
        }

        byte[] header;
        try (InputStream is = resolver.openInputStream(safUri)) {
            if (is == null) {
                return MediaMetadata.invalid();
            }
            header = readUpTo(is, HEADER_BUFFER_LIMIT);
        } catch (Throwable t) {
            return MediaMetadata.invalid();
        }

        if (header.length < (int) MediaScannerConfig.MIN_VALID_FILE_SIZE_BYTES) {
            return MediaMetadata.invalid();
        }

        long effectiveSize = knownSize > 0 ? knownSize : header.length;
        String identityHash = computeHeaderIdentityHash(effectiveSize, header);
        long fallbackDate = fallbackLastModifiedMs > 0 ? fallbackLastModifiedMs : System.currentTimeMillis();

        if (mediaType == MediaScannerConfig.MEDIA_TYPE_IMAGE) {
            return extractImageMetadata(header, null, resolver, safUri, fallbackDate, identityHash);
        } else if (mediaType == MediaScannerConfig.MEDIA_TYPE_VIDEO) {
            return extractVideoMetadata(header, null, resolver, safUri, fallbackDate, identityHash);
        }
        return MediaMetadata.invalid();
    }

    private static MediaMetadata extractImageMetadata(
            byte[] header,
            File localFile,
            ContentResolver resolver,
            Uri safUri,
            long fallbackDateMs,
            String identityHash
    ) {
        int[] wh = new int[]{0, 0};
        int[] orient = new int[]{0};
        long[] dateTaken = new long[]{0L};
        boolean containerRecognized = false;

        try {
            if (isJpeg(header)) {
                containerRecognized = true;
                parseJpegHeader(header, wh, orient, dateTaken);
            } else if (isPng(header)) {
                containerRecognized = true;
                parsePngHeader(header, wh);
            } else if (isGif(header)) {
                containerRecognized = true;
                parseGifHeader(header, wh);
            } else if (isWebp(header)) {
                containerRecognized = true;
                parseWebpHeader(header, wh);
            } else if (isBmp(header)) {
                containerRecognized = true;
                parseBmpHeader(header, wh);
            } else if (isTiffOrDng(header)) {
                containerRecognized = true;
                parseTiffExif(header, 0, header.length, wh, orient, dateTaken);
            } else if (isIsoBmff(header)) {
                containerRecognized = true;
                parseHeifHeader(header, wh, orient);
            }
        } catch (Throwable ignored) {
            // Broken/corrupt metadata inside a recognized container should not crash extraction
        }

        // Android framework fallback if pure-Java parser did not get dimensions or EXIF
        if (localFile != null && (wh[0] <= 0 || wh[1] <= 0 || dateTaken[0] <= 0L)) {
            try {
                ExifInterface exif = new ExifInterface(localFile.getAbsolutePath());
                if (orient[0] == 0) {
                    int eo = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                    orient[0] = exifOrientationToDegrees(eo);
                }
                if (wh[0] <= 0 || wh[1] <= 0) {
                    int ew = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0);
                    int eh = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0);
                    if (ew > 0 && eh > 0) {
                        wh[0] = ew;
                        wh[1] = eh;
                    }
                }
                if (dateTaken[0] <= 0L) {
                    String dt = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL);
                    if (dt == null) dt = exif.getAttribute(ExifInterface.TAG_DATETIME);
                    long parsed = parseExifDateTime(dt);
                    if (parsed > 0L) dateTaken[0] = parsed;
                }
            } catch (Throwable ignored) {
            }
        }

        if (wh[0] <= 0 || wh[1] <= 0) {
            try {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                if (localFile != null) {
                    BitmapFactory.decodeFile(localFile.getAbsolutePath(), opts);
                } else if (resolver != null && safUri != null) {
                    try (InputStream is = resolver.openInputStream(safUri)) {
                        if (is != null) BitmapFactory.decodeStream(is, null, opts);
                    }
                }
                if (opts.outWidth > 0 && opts.outHeight > 0) {
                    wh[0] = opts.outWidth;
                    wh[1] = opts.outHeight;
                    containerRecognized = true;
                }
            } catch (Throwable ignored) {
            }
        }

        if (!containerRecognized) {
            return MediaMetadata.invalid();
        }

        long finalDateTaken = dateTaken[0] > 0L ? dateTaken[0] : fallbackDateMs;
        return new MediaMetadata(true, wh[0], wh[1], orient[0], finalDateTaken, 0L, identityHash);
    }

    private static MediaMetadata extractVideoMetadata(
            byte[] header,
            File localFile,
            ContentResolver resolver,
            Uri safUri,
            long fallbackDateMs,
            String identityHash
    ) {
        int[] wh = new int[]{0, 0};
        int[] orient = new int[]{0};
        long[] durationMs = new long[]{0L};
        long[] creationDateMs = new long[]{0L};
        boolean containerRecognized = false;

        try {
            if (isIsoBmff(header)) {
                containerRecognized = true;
                if (localFile != null) {
                    parseMp4FromRandomAccessFile(localFile, wh, orient, durationMs, creationDateMs);
                } else {
                    parseMp4FromBuffer(header, 0, header.length, wh, orient, durationMs, creationDateMs);
                }
            } else if (isMatroskaOrWebm(header) || isAvi(header)) {
                containerRecognized = true;
            }
        } catch (Throwable ignored) {
        }

        // Android MediaMetadataRetriever fallback when running on device
        if (durationMs[0] <= 0L || wh[0] <= 0 || wh[1] <= 0) {
            MediaMetadataRetriever retriever = null;
            try {
                retriever = new MediaMetadataRetriever();
                if (localFile != null) {
                    retriever.setDataSource(localFile.getAbsolutePath());
                } else if (resolver != null && safUri != null) {
                    // Use file descriptor if available
                    android.os.ParcelFileDescriptor pfd = resolver.openFileDescriptor(safUri, "r");
                    if (pfd != null) {
                        try {
                            retriever.setDataSource(pfd.getFileDescriptor());
                        } finally {
                            pfd.close();
                        }
                    }
                }
                String durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                if (durStr != null && durationMs[0] <= 0L) {
                    durationMs[0] = Long.parseLong(durStr.trim());
                }
                String wStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                String hStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                if (wStr != null && hStr != null && (wh[0] <= 0 || wh[1] <= 0)) {
                    wh[0] = Integer.parseInt(wStr.trim());
                    wh[1] = Integer.parseInt(hStr.trim());
                }
                String rotStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                if (rotStr != null && orient[0] == 0) {
                    orient[0] = Integer.parseInt(rotStr.trim());
                }
                if (durationMs[0] > 0L || (wh[0] > 0 && wh[1] > 0)) {
                    containerRecognized = true;
                }
            } catch (Throwable ignored) {
            } finally {
                if (retriever != null) {
                    try {
                        retriever.release();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        if (!containerRecognized) {
            return MediaMetadata.invalid();
        }

        long finalDateTaken = creationDateMs[0] > 0L ? creationDateMs[0] : fallbackDateMs;
        return new MediaMetadata(true, wh[0], wh[1], orient[0], finalDateTaken, durationMs[0], identityHash);
    }

    // ==================== Container Magic Checks ====================

    public static boolean isJpeg(byte[] b) {
        return b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
    }

    public static boolean isPng(byte[] b) {
        return b.length >= 8
                && (b[0] & 0xFF) == 0x89 && b[1] == 0x50 && b[2] == 0x4E && b[3] == 0x47
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A;
    }

    public static boolean isGif(byte[] b) {
        return b.length >= 6
                && b[0] == 'G' && b[1] == 'I' && b[2] == 'F'
                && b[3] == '8' && (b[4] == '7' || b[4] == '9') && b[5] == 'a';
    }

    public static boolean isWebp(byte[] b) {
        return b.length >= 12
                && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
    }

    public static boolean isBmp(byte[] b) {
        return b.length >= 26 && b[0] == 'B' && b[1] == 'M';
    }

    public static boolean isTiffOrDng(byte[] b) {
        if (b.length < 8) return false;
        boolean little = b[0] == 'I' && b[1] == 'I' && (b[2] & 0xFF) == 42 && b[3] == 0;
        boolean big = b[0] == 'M' && b[1] == 'M' && b[2] == 0 && (b[3] & 0xFF) == 42;
        return little || big;
    }

    public static boolean isIsoBmff(byte[] b) {
        if (b.length < 12) return false;
        return (b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p')
                || (b[4] == 'm' && b[5] == 'o' && b[6] == 'o' && b[7] == 'v')
                || (b[4] == 'w' && b[5] == 'i' && b[6] == 'd' && b[7] == 'e')
                || (b[4] == 'm' && b[5] == 'd' && b[6] == 'a' && b[7] == 't');
    }

    public static boolean isMatroskaOrWebm(byte[] b) {
        return b.length >= 4
                && (b[0] & 0xFF) == 0x1A && (b[1] & 0xFF) == 0x45
                && (b[2] & 0xFF) == 0xDF && (b[3] & 0xFF) == 0xA3;
    }

    public static boolean isAvi(byte[] b) {
        return b.length >= 12
                && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'A' && b[9] == 'V' && b[10] == 'I' && b[11] == ' ';
    }

    // ==================== Image Header & EXIF Parsers ====================

    private static void parsePngHeader(byte[] b, int[] wh) {
        if (b.length >= 24 && b[12] == 'I' && b[13] == 'H' && b[14] == 'D' && b[15] == 'R') {
            int w = readInt32BE(b, 16);
            int h = readInt32BE(b, 20);
            if (w > 0 && h > 0) {
                wh[0] = w;
                wh[1] = h;
            }
        }
    }

    private static void parseGifHeader(byte[] b, int[] wh) {
        if (b.length >= 10) {
            int w = readUInt16LE(b, 6);
            int h = readUInt16LE(b, 8);
            if (w > 0 && h > 0) {
                wh[0] = w;
                wh[1] = h;
            }
        }
    }

    private static void parseBmpHeader(byte[] b, int[] wh) {
        if (b.length >= 26) {
            int w = readInt32LE(b, 18);
            int h = Math.abs(readInt32LE(b, 22));
            if (w > 0 && h > 0) {
                wh[0] = w;
                wh[1] = h;
            }
        }
    }

    private static void parseWebpHeader(byte[] b, int[] wh) {
        if (b.length < 30) return;
        String chunk = new String(b, 12, 4, StandardCharsets.US_ASCII);
        if ("VP8 ".equals(chunk)) {
            if ((b[23] & 0xFF) == 0x9D && (b[24] & 0xFF) == 0x01 && (b[25] & 0xFF) == 0x2A) {
                wh[0] = readUInt16LE(b, 26) & 0x3FFF;
                wh[1] = readUInt16LE(b, 28) & 0x3FFF;
            }
        } else if ("VP8L".equals(chunk)) {
            if ((b[20] & 0xFF) == 0x2F) {
                int bits = readInt32LE(b, 21);
                wh[0] = (bits & 0x3FFF) + 1;
                wh[1] = ((bits >> 14) & 0x3FFF) + 1;
            }
        } else if ("VP8X".equals(chunk)) {
            int wMinus1 = (b[24] & 0xFF) | ((b[25] & 0xFF) << 8) | ((b[26] & 0xFF) << 16);
            int hMinus1 = (b[27] & 0xFF) | ((b[28] & 0xFF) << 8) | ((b[29] & 0xFF) << 16);
            wh[0] = wMinus1 + 1;
            wh[1] = hMinus1 + 1;
        }
    }

    private static void parseJpegHeader(byte[] b, int[] wh, int[] orient, long[] dateTaken) {
        int pos = 2;
        int len = b.length;
        while (pos + 4 <= len) {
            if ((b[pos] & 0xFF) != 0xFF) {
                pos++;
                continue;
            }
            int marker = b[pos + 1] & 0xFF;
            if (marker == 0xFF) {
                pos++;
                continue;
            }
            if (marker == 0xD8 || marker == 0xD9 || (marker >= 0xD0 && marker <= 0xD7) || marker == 0x01) {
                pos += 2;
                continue;
            }
            if (marker == 0xDA) {
                // Start of Scan (SOS) - header segments finished
                break;
            }
            int segLen = readUInt16BE(b, pos + 2);
            if (segLen < 2) {
                break;
            }
            int segStart = pos + 4;
            int segEnd = Math.min(len, pos + 2 + segLen);

            // APP1 (EXIF)
            if (marker == 0xE1 && segStart + 6 <= segEnd) {
                if (b[segStart] == 'E' && b[segStart + 1] == 'x' && b[segStart + 2] == 'i'
                        && b[segStart + 3] == 'f' && b[segStart + 4] == 0 && b[segStart + 5] == 0) {
                    try {
                        parseTiffExif(b, segStart + 6, segEnd - (segStart + 6), wh, orient, dateTaken);
                    } catch (Throwable ignored) {
                    }
                }
            }
            // SOF0..SOF3, SOF5..SOF7, SOF9..SOF11, SOF13..SOF15
            else if ((marker >= 0xC0 && marker <= 0xCF) && marker != 0xC4 && marker != 0xC8 && marker != 0xCC) {
                if (segStart + 5 <= segEnd) {
                    int h = readUInt16BE(b, segStart + 1);
                    int w = readUInt16BE(b, segStart + 3);
                    if (w > 0 && h > 0) {
                        wh[0] = w;
                        wh[1] = h;
                    }
                }
            }
            pos += 2 + segLen;
        }
    }

    private static void parseTiffExif(
            byte[] b,
            int tiffStart,
            int tiffLen,
            int[] wh,
            int[] orient,
            long[] dateTaken
    ) {
        int limit = Math.min(b.length, tiffStart + tiffLen);
        if (tiffStart + 8 > limit) return;
        boolean little;
        if (b[tiffStart] == 'I' && b[tiffStart + 1] == 'I') {
            little = true;
        } else if (b[tiffStart] == 'M' && b[tiffStart + 1] == 'M') {
            little = false;
        } else {
            return;
        }
        int magic = readUInt16(b, tiffStart + 2, little);
        if (magic != 42) return;
        int ifd0Offset = readInt32(b, tiffStart + 4, little);
        if (ifd0Offset < 8 || tiffStart + ifd0Offset + 2 > limit) return;

        int exifIfdOffset = parseIfd(b, tiffStart, limit, tiffStart + ifd0Offset, little, wh, orient, dateTaken);
        if (exifIfdOffset > 0 && tiffStart + exifIfdOffset + 2 <= limit) {
            parseIfd(b, tiffStart, limit, tiffStart + exifIfdOffset, little, wh, orient, dateTaken);
        }
    }

    private static int parseIfd(
            byte[] b,
            int tiffStart,
            int limit,
            int ifdPos,
            boolean little,
            int[] wh,
            int[] orient,
            long[] dateTaken
    ) {
        if (ifdPos + 2 > limit) return -1;
        int entries = readUInt16(b, ifdPos, little);
        if (entries <= 0 || entries > 256) return -1;
        int exifSubIfd = -1;
        int pos = ifdPos + 2;
        for (int i = 0; i < entries && pos + 12 <= limit; i++, pos += 12) {
            int tag = readUInt16(b, pos, little);
            int type = readUInt16(b, pos + 2, little);
            int count = readInt32(b, pos + 4, little);
            int valOffsetPos = pos + 8;

            if (tag == 0x0112) { // Orientation
                int v = readExifIntValue(b, type, valOffsetPos, little);
                if (v >= 1 && v <= 8) {
                    orient[0] = exifOrientationToDegrees(v);
                }
            } else if (tag == 0xA002 || tag == 0x0100) { // ExifImageWidth / ImageWidth
                int v = readExifIntValue(b, type, valOffsetPos, little);
                if (v > 0 && wh[0] <= 0) wh[0] = v;
            } else if (tag == 0xA003 || tag == 0x0101) { // ExifImageLength / ImageLength
                int v = readExifIntValue(b, type, valOffsetPos, little);
                if (v > 0 && wh[1] <= 0) wh[1] = v;
            } else if (tag == 0x8769) { // ExifIFDPointer
                exifSubIfd = readInt32(b, valOffsetPos, little);
            } else if (tag == 0x9003 || tag == 0x9004 || tag == 0x0132) { // DateTimeOriginal / Digitized / DateTime
                if (type == 2 && count > 4 && count <= 64) {
                    int strOff = tiffStart + readInt32(b, valOffsetPos, little);
                    if (strOff >= tiffStart && strOff + count <= limit) {
                        int strLen = count;
                        while (strLen > 0 && b[strOff + strLen - 1] == 0) {
                            strLen--;
                        }
                        String dtStr = new String(b, strOff, strLen, StandardCharsets.US_ASCII).trim();
                        long parsed = parseExifDateTime(dtStr);
                        if (parsed > 0L && (tag == 0x9003 || dateTaken[0] <= 0L)) {
                            dateTaken[0] = parsed;
                        }
                    }
                }
            }
        }
        return exifSubIfd;
    }

    private static int readExifIntValue(byte[] b, int type, int valPos, boolean little) {
        if (type == 3) { // SHORT
            return readUInt16(b, valPos, little);
        } else if (type == 4) { // LONG
            return readInt32(b, valPos, little);
        }
        return 0;
    }

    public static long parseExifDateTime(String dt) {
        if (dt == null || dt.length() < 19) return 0L;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US);
            sdf.setLenient(false);
            Date d = sdf.parse(dt, new ParsePosition(0));
            if (d != null && d.getTime() > 0L) {
                return d.getTime();
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    // ==================== HEIC/HEIF & MP4/MOV ISO BMFF Parsers ====================

    private static void parseHeifHeader(byte[] b, int[] wh, int[] orient) {
        // Scan for 'ispe' (Image Spatial Extents: 4 bytes version/flags + 4 bytes width + 4 bytes height)
        // and 'irot' (Image Rotation: 1 byte angle * 90)
        for (int i = 0; i + 16 <= b.length; i++) {
            if (b[i] == 'i' && b[i + 1] == 's' && b[i + 2] == 'p' && b[i + 3] == 'e') {
                int w = readInt32BE(b, i + 8);
                int h = readInt32BE(b, i + 12);
                if (w > 0 && w <= 65536 && h > 0 && h <= 65536) {
                    wh[0] = w;
                    wh[1] = h;
                }
            } else if (b[i] == 'i' && b[i + 1] == 'r' && b[i + 2] == 'o' && b[i + 3] == 't' && i + 5 <= b.length) {
                int angleCode = b[i + 4] & 0x03;
                orient[0] = normalizeOrientation(angleCode * 90);
            }
        }
    }

    private static void parseMp4FromRandomAccessFile(
            File file,
            int[] wh,
            int[] orient,
            long[] durationMs,
            long[] creationDateMs
    ) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long fileLen = raf.length();
            long pos = 0;
            byte[] boxHeader = new byte[16];
            int hops = 0;
            while (pos + 8 <= fileLen && hops < 128) {
                hops++;
                raf.seek(pos);
                raf.readFully(boxHeader, 0, 8);
                long boxSize = readUInt32BE(boxHeader, 0);
                String boxType = new String(boxHeader, 4, 4, StandardCharsets.US_ASCII);
                int headerSize = 8;
                if (boxSize == 1) {
                    if (pos + 16 > fileLen) break;
                    raf.readFully(boxHeader, 8, 8);
                    boxSize = readInt64BE(boxHeader, 8);
                    headerSize = 16;
                } else if (boxSize == 0) {
                    boxSize = fileLen - pos;
                }
                if (boxSize < headerSize || pos + boxSize > fileLen) {
                    break;
                }
                if ("moov".equals(boxType)) {
                    long payloadSize = boxSize - headerSize;
                    int readSize = (int) Math.min(payloadSize, 512 * 1024L); // Cap moov read at 512 KB
                    byte[] moovBuf = new byte[readSize];
                    raf.seek(pos + headerSize);
                    raf.readFully(moovBuf);
                    parseMoovBox(moovBuf, 0, readSize, wh, orient, durationMs, creationDateMs);
                    break;
                }
                pos += boxSize;
            }
        }
    }

    private static void parseMp4FromBuffer(
            byte[] buf,
            int start,
            int end,
            int[] wh,
            int[] orient,
            long[] durationMs,
            long[] creationDateMs
    ) {
        int pos = start;
        while (pos + 8 <= end) {
            long boxSize = readUInt32BE(buf, pos);
            String boxType = new String(buf, pos + 4, 4, StandardCharsets.US_ASCII);
            int headerSize = 8;
            if (boxSize == 1 && pos + 16 <= end) {
                boxSize = readInt64BE(buf, pos + 8);
                headerSize = 16;
            } else if (boxSize == 0) {
                boxSize = end - pos;
            }
            if (boxSize < headerSize || pos + boxSize > end) {
                break;
            }
            if ("moov".equals(boxType)) {
                parseMoovBox(buf, pos + headerSize, (int) (pos + boxSize), wh, orient, durationMs, creationDateMs);
                break;
            }
            pos += (int) boxSize;
        }
    }

    private static void parseMoovBox(
            byte[] buf,
            int start,
            int end,
            int[] wh,
            int[] orient,
            long[] durationMs,
            long[] creationDateMs
    ) {
        int pos = start;
        while (pos + 8 <= end) {
            long boxSize = readUInt32BE(buf, pos);
            String boxType = new String(buf, pos + 4, 4, StandardCharsets.US_ASCII);
            if (boxSize < 8 || pos + boxSize > end) break;
            int payloadStart = pos + 8;
            int boxEnd = (int) (pos + boxSize);

            if ("mvhd".equals(boxType)) {
                parseMvhdBox(buf, payloadStart, boxEnd, durationMs, creationDateMs);
            } else if ("trak".equals(boxType)) {
                parseMoovBox(buf, payloadStart, boxEnd, wh, orient, durationMs, creationDateMs);
            } else if ("tkhd".equals(boxType)) {
                parseTkhdBox(buf, payloadStart, boxEnd, wh, orient);
            }
            pos = boxEnd;
        }
    }

    private static void parseMvhdBox(
            byte[] buf,
            int start,
            int end,
            long[] durationMs,
            long[] creationDateMs
    ) {
        if (start + 20 > end) return;
        int version = buf[start] & 0xFF;
        long creationSec;
        long timescale;
        long durationUnits;
        if (version == 1) {
            if (start + 32 > end) return;
            creationSec = readInt64BE(buf, start + 4);
            timescale = readUInt32BE(buf, start + 20);
            durationUnits = readInt64BE(buf, start + 24);
        } else {
            creationSec = readUInt32BE(buf, start + 4);
            timescale = readUInt32BE(buf, start + 12);
            durationUnits = readUInt32BE(buf, start + 16);
        }
        if (timescale > 0 && durationUnits > 0 && durationUnits != 0xFFFFFFFFL) {
            durationMs[0] = (durationUnits * 1000L) / timescale;
        }
        // QuickTime/MP4 epoch starts at 1904-01-01 (2082844800 seconds before 1970-01-01)
        long appleEpochOffset = 2082844800L;
        if (creationSec > appleEpochOffset) {
            long unixMs = (creationSec - appleEpochOffset) * 1000L;
            if (unixMs > 946684800000L && unixMs < 4102444800000L) { // Year 2000..2100
                creationDateMs[0] = unixMs;
            }
        }
    }

    private static void parseTkhdBox(byte[] buf, int start, int end, int[] wh, int[] orient) {
        if (start + 84 > end) return;
        int version = buf[start] & 0xFF;
        int matrixStart = version == 1 ? (start + 52) : (start + 40);
        int widthStart = matrixStart + 36;
        if (widthStart + 8 > end) return;

        // Fixed-point 16.16 width and height
        int w = readInt32BE(buf, widthStart) >>> 16;
        int h = readInt32BE(buf, widthStart + 4) >>> 16;
        if (w > 0 && h > 0 && (wh[0] <= 0 || wh[1] <= 0)) {
            wh[0] = w;
            wh[1] = h;
            // Parse 3x3 transformation matrix [a, b, u, c, d, v, x, y, w] in 16.16 fixed-point
            int a = readInt32BE(buf, matrixStart);
            int b = readInt32BE(buf, matrixStart + 4);
            int c = readInt32BE(buf, matrixStart + 12);
            int d = readInt32BE(buf, matrixStart + 16);
            if (a == 0 && b > 0 && c < 0 && d == 0) {
                orient[0] = 90;
            } else if (a < 0 && b == 0 && c == 0 && d < 0) {
                orient[0] = 180;
            } else if (a == 0 && b < 0 && c > 0 && d == 0) {
                orient[0] = 270;
            }
        }
    }

    // ==================== Fast Content Identity Hash (Move/Rename Tracking) ====================

    public static String computeFileIdentityHash(File file, long fileSize, byte[] initialHeader) {
        long fnv = 0xcbf29ce484222325L;
        fnv = fnvUpdateLong(fnv, fileSize);
        int headCount = Math.min(initialHeader.length, HASH_SAMPLE_BYTES);
        fnv = fnvUpdateBytes(fnv, initialHeader, 0, headCount);

        if (fileSize > HASH_SAMPLE_BYTES * 2L && file != null) {
            byte[] tail = new byte[HASH_SAMPLE_BYTES];
            try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                raf.seek(fileSize - HASH_SAMPLE_BYTES);
                int r = raf.read(tail);
                if (r > 0) {
                    fnv = fnvUpdateBytes(fnv, tail, 0, r);
                }
            } catch (Throwable ignored) {
            }
        }
        return Long.toHexString(fnv);
    }

    public static String computeHeaderIdentityHash(long fileSize, byte[] header) {
        long fnv = 0xcbf29ce484222325L;
        fnv = fnvUpdateLong(fnv, fileSize);
        int headCount = Math.min(header.length, HASH_SAMPLE_BYTES);
        fnv = fnvUpdateBytes(fnv, header, 0, headCount);
        if (header.length > headCount) {
            int tailStart = Math.max(headCount, header.length - HASH_SAMPLE_BYTES);
            fnv = fnvUpdateBytes(fnv, header, tailStart, header.length - tailStart);
        }
        return Long.toHexString(fnv);
    }

    private static long fnvUpdateLong(long hash, long val) {
        for (int i = 0; i < 8; i++) {
            hash ^= (val & 0xFFL);
            hash *= 0x100000001b3L;
            val >>>= 8;
        }
        return hash;
    }

    private static long fnvUpdateBytes(long hash, byte[] buf, int off, int len) {
        int end = off + len;
        for (int i = off; i < end; i++) {
            hash ^= (buf[i] & 0xFFL);
            hash *= 0x100000001b3L;
        }
        return hash;
    }

    // ==================== Byte Reading Helpers ====================

    private static byte[] readUpTo(InputStream is, int maxBytes) throws IOException {
        byte[] buf = new byte[maxBytes];
        int total = 0;
        while (total < maxBytes) {
            int r = is.read(buf, total, maxBytes - total);
            if (r <= 0) break;
            total += r;
        }
        if (total == maxBytes) return buf;
        byte[] exact = new byte[total];
        System.arraycopy(buf, 0, exact, 0, total);
        return exact;
    }

    private static int readUInt16BE(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int readUInt16LE(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static int readUInt16(byte[] b, int off, boolean little) {
        return little ? readUInt16LE(b, off) : readUInt16BE(b, off);
    }

    private static int readInt32BE(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    private static long readUInt32BE(byte[] b, int off) {
        return readInt32BE(b, off) & 0xFFFFFFFFL;
    }

    private static int readInt32LE(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }

    private static int readInt32(byte[] b, int off, boolean little) {
        return little ? readInt32LE(b, off) : readInt32BE(b, off);
    }

    private static long readInt64BE(byte[] b, int off) {
        return ((readInt32BE(b, off) & 0xFFFFFFFFL) << 32) | (readInt32BE(b, off + 4) & 0xFFFFFFFFL);
    }
}

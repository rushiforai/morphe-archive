package app.morphe.extension.gphotos.usbscanner;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;

import java.io.ByteArrayInputStream;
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
 * Bounded-memory (64KB) media metadata extractor optimized for SAF and direct files.
 * Decodes JPEG EXIF/SOF, PNG, GIF, WebP, BMP, TIFF/DNG, HEIF, and MP4/MOV moov/mvhd/tkhd
 * in a single read pass to minimize Android 15 ExternalStorageProvider IPC overhead.
 */
public final class UsbMetadataExtractor {
    private static final int HEADER_BUFFER_LIMIT = 65536; // 64 KB

    public static final class MediaMetadata {
        public final boolean valid;
        public final int width;
        public final int height;
        public final int orientation;
        public final long dateTakenMs;
        public final long durationMs;

        public MediaMetadata(boolean valid, int width, int height, int orientation, long dateTakenMs, long durationMs) {
            this.valid = valid;
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
            this.orientation = normalizeOrientation(orientation);
            this.dateTakenMs = dateTakenMs;
            this.durationMs = Math.max(0L, durationMs);
        }

        public static MediaMetadata invalid() {
            return new MediaMetadata(false, 0, 0, 0, 0L, 0L);
        }
    }

    private UsbMetadataExtractor() {
    }

    public static int normalizeOrientation(int degrees) {
        int norm = ((degrees % 360) + 360) % 360;
        return (norm == 90 || norm == 180 || norm == 270) ? norm : 0;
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

    public static MediaMetadata extractFromFile(File file, int mediaType, long fallbackDateMs) {
        if (file == null || !file.isFile() || !file.canRead()) {
            return MediaMetadata.invalid();
        }
        long length = file.length();
        if (length < UsbScannerConfig.MIN_VALID_FILE_SIZE_BYTES) {
            return MediaMetadata.invalid();
        }

        byte[] header;
        try (FileInputStream fis = new FileInputStream(file)) {
            header = readUpTo(fis, (int) Math.min(length, HEADER_BUFFER_LIMIT));
        } catch (Throwable t) {
            return MediaMetadata.invalid();
        }
        if (header.length < 12) return MediaMetadata.invalid();

        if (mediaType == UsbScannerConfig.MEDIA_TYPE_IMAGE) {
            return extractImage(header, file, null, null, fallbackDateMs);
        } else if (mediaType == UsbScannerConfig.MEDIA_TYPE_VIDEO) {
            return extractVideo(header, file, null, null, fallbackDateMs);
        }
        return MediaMetadata.invalid();
    }

    public static MediaMetadata extractFromSafUri(
            Context context,
            ContentResolver resolver,
            Uri safUri,
            int mediaType,
            long fallbackDateMs
    ) {
        if (resolver == null || safUri == null) return MediaMetadata.invalid();

        byte[] header;
        try (InputStream is = resolver.openInputStream(safUri)) {
            if (is == null) return MediaMetadata.invalid();
            header = readUpTo(is, HEADER_BUFFER_LIMIT);
        } catch (Throwable t) {
            return MediaMetadata.invalid();
        }
        if (header.length < 12) return MediaMetadata.invalid();

        if (mediaType == UsbScannerConfig.MEDIA_TYPE_IMAGE) {
            return extractImage(header, null, context, safUri, fallbackDateMs);
        } else if (mediaType == UsbScannerConfig.MEDIA_TYPE_VIDEO) {
            return extractVideo(header, null, context, safUri, fallbackDateMs);
        }
        return MediaMetadata.invalid();
    }

    private static MediaMetadata extractImage(
            byte[] header,
            File localFile,
            Context context,
            Uri safUri,
            long fallbackDateMs
    ) {
        int[] wh = new int[]{0, 0};
        int[] orient = new int[]{0};
        long[] dateTaken = new long[]{0L};
        boolean recognized = false;

        try {
            if (isJpeg(header)) {
                recognized = true;
                parseJpegHeader(header, wh, orient, dateTaken);
            } else if (isPng(header)) {
                recognized = true;
                parsePngHeader(header, wh);
            } else if (isGif(header)) {
                recognized = true;
                parseGifHeader(header, wh);
            } else if (isWebp(header)) {
                recognized = true;
                parseWebpHeader(header, wh);
            } else if (isBmp(header)) {
                recognized = true;
                parseBmpHeader(header, wh);
            } else if (isTiffOrDng(header)) {
                recognized = true;
                parseTiffExif(header, 0, header.length, wh, orient, dateTaken);
            } else if (isIsoBmff(header)) {
                recognized = true;
                parseHeifHeader(header, wh, orient);
            }
        } catch (Throwable ignored) {
        }

        // Fast zero-IPC fallback: try ExifInterface & BitmapFactory directly on our 64KB buffer first!
        if ((wh[0] <= 0 || wh[1] <= 0 || dateTaken[0] <= 0L) && Build.VERSION.SDK_INT >= 24) {
            try {
                ExifInterface exif = new ExifInterface(new ByteArrayInputStream(header));
                if (orient[0] == 0) {
                    orient[0] = exifOrientationToDegrees(
                            exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL));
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
                BitmapFactory.decodeByteArray(header, 0, header.length, opts);
                if (opts.outWidth > 0 && opts.outHeight > 0) {
                    wh[0] = opts.outWidth;
                    wh[1] = opts.outHeight;
                    recognized = true;
                } else if (localFile != null) {
                    BitmapFactory.decodeFile(localFile.getAbsolutePath(), opts);
                    if (opts.outWidth > 0 && opts.outHeight > 0) {
                        wh[0] = opts.outWidth;
                        wh[1] = opts.outHeight;
                        recognized = true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        if (!recognized) return MediaMetadata.invalid();
        long finalDate = dateTaken[0] > 0L ? dateTaken[0] : fallbackDateMs;
        return new MediaMetadata(true, wh[0], wh[1], orient[0], finalDate, 0L);
    }

    private static MediaMetadata extractVideo(
            byte[] header,
            File localFile,
            Context context,
            Uri safUri,
            long fallbackDateMs
    ) {
        int[] wh = new int[]{0, 0};
        int[] orient = new int[]{0};
        long[] durationMs = new long[]{0L};
        long[] creationMs = new long[]{0L};
        boolean recognized = false;

        try {
            if (isIsoBmff(header)) {
                recognized = true;
                parseMp4Atoms(header, 0, header.length, wh, orient, durationMs, creationMs);
                if (localFile != null && (durationMs[0] <= 0L || wh[0] <= 0)) {
                    scanMp4TailFromFile(localFile, wh, orient, durationMs, creationMs);
                }
            } else if (isMkvOrWebm(header) || isAvi(header)) {
                recognized = true;
            }
        } catch (Throwable ignored) {
        }

        // MediaMetadataRetriever fallback for videos whose moov atom is at EOF (common on camera/phone MP4s)
        if (durationMs[0] <= 0L || wh[0] <= 0 || wh[1] <= 0) {
            MediaMetadataRetriever mmr = null;
            ParcelFileDescriptor pfd = null;
            try {
                mmr = new MediaMetadataRetriever();
                boolean dataSourceSet = false;
                if (localFile != null) {
                    mmr.setDataSource(localFile.getAbsolutePath());
                    dataSourceSet = true;
                } else if (context != null && safUri != null) {
                    pfd = context.getContentResolver().openFileDescriptor(safUri, "r");
                    if (pfd != null) {
                        mmr.setDataSource(pfd.getFileDescriptor());
                        dataSourceSet = true;
                    }
                }
                if (dataSourceSet) {
                    String durStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    String wStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                    String hStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                    String rStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                    if (durStr != null && durationMs[0] <= 0L) durationMs[0] = parseLongSafe(durStr);
                    if (wStr != null && wh[0] <= 0) wh[0] = (int) parseLongSafe(wStr);
                    if (hStr != null && wh[1] <= 0) wh[1] = (int) parseLongSafe(hStr);
                    if (rStr != null && orient[0] == 0) orient[0] = (int) parseLongSafe(rStr);
                    if (durationMs[0] > 0L || (wh[0] > 0 && wh[1] > 0)) {
                        recognized = true;
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (mmr != null) {
                    try {
                        mmr.release();
                    } catch (Throwable ignored) {
                    }
                }
                if (pfd != null) {
                    try {
                        pfd.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        if (!recognized) return MediaMetadata.invalid();
        long finalDate = creationMs[0] > 0L ? creationMs[0] : fallbackDateMs;
        return new MediaMetadata(true, wh[0], wh[1], orient[0], finalDate, durationMs[0]);
    }

    // ==================== Container Parsers ====================

    private static boolean isJpeg(byte[] b) {
        return b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
    }

    private static boolean isPng(byte[] b) {
        return b.length >= 24 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
    }

    private static boolean isGif(byte[] b) {
        return b.length >= 10 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8';
    }

    private static boolean isWebp(byte[] b) {
        return b.length >= 16 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
    }

    private static boolean isBmp(byte[] b) {
        return b.length >= 26 && b[0] == 'B' && b[1] == 'M';
    }

    private static boolean isTiffOrDng(byte[] b) {
        if (b.length < 8) return false;
        boolean le = (b[0] == 'I' && b[1] == 'I' && readU16LE(b, 2) == 42);
        boolean be = (b[0] == 'M' && b[1] == 'M' && readU16BE(b, 2) == 42);
        return le || be;
    }

    private static boolean isIsoBmff(byte[] b) {
        return b.length >= 12 && b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p';
    }

    private static boolean isMkvOrWebm(byte[] b) {
        return b.length >= 4 && (b[0] & 0xFF) == 0x1A && (b[1] & 0xFF) == 0x45
                && (b[2] & 0xFF) == 0xDF && (b[3] & 0xFF) == 0xA3;
    }

    private static boolean isAvi(byte[] b) {
        return b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'A' && b[9] == 'V' && b[10] == 'I' && b[11] == ' ';
    }

    private static void parsePngHeader(byte[] b, int[] wh) {
        if (b.length >= 24 && b[12] == 'I' && b[13] == 'H' && b[14] == 'D' && b[15] == 'R') {
            wh[0] = (int) readU32BE(b, 16);
            wh[1] = (int) readU32BE(b, 20);
        }
    }

    private static void parseGifHeader(byte[] b, int[] wh) {
        if (b.length >= 10) {
            wh[0] = readU16LE(b, 6);
            wh[1] = readU16LE(b, 8);
        }
    }

    private static void parseBmpHeader(byte[] b, int[] wh) {
        if (b.length >= 26) {
            wh[0] = Math.abs((int) readU32LE(b, 18));
            wh[1] = Math.abs((int) readU32LE(b, 22));
        }
    }

    private static void parseWebpHeader(byte[] b, int[] wh) {
        if (b.length < 30) return;
        String chunk = new String(b, 12, 4, StandardCharsets.US_ASCII);
        if ("VP8X".equals(chunk) && b.length >= 30) {
            wh[0] = 1 + ((b[24] & 0xFF) | ((b[25] & 0xFF) << 8) | ((b[26] & 0xFF) << 16));
            wh[1] = 1 + ((b[27] & 0xFF) | ((b[28] & 0xFF) << 8) | ((b[29] & 0xFF) << 16));
        } else if ("VP8 ".equals(chunk) && b.length >= 30) {
            wh[0] = readU16LE(b, 26) & 0x3FFF;
            wh[1] = readU16LE(b, 28) & 0x3FFF;
        } else if ("VP8L".equals(chunk) && b.length >= 25) {
            long bits = readU32LE(b, 21);
            wh[0] = (int) (bits & 0x3FFF) + 1;
            wh[1] = (int) ((bits >> 14) & 0x3FFF) + 1;
        }
    }

    private static void parseJpegHeader(byte[] b, int[] wh, int[] orient, long[] dateTaken) {
        int pos = 2;
        while (pos + 4 <= b.length) {
            if ((b[pos] & 0xFF) != 0xFF) {
                pos++;
                continue;
            }
            while (pos < b.length && (b[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= b.length) break;
            int marker = b[pos++] & 0xFF;
            if (marker == 0xD9 || marker == 0xDA) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) continue;
            if (pos + 2 > b.length) break;
            int segLen = readU16BE(b, pos);
            if (segLen < 2) break;
            int segDataStart = pos + 2;
            int segDataEnd = Math.min(b.length, pos + segLen);

            if (marker == 0xE1 && segDataStart + 6 <= segDataEnd) {
                if (b[segDataStart] == 'E' && b[segDataStart + 1] == 'x'
                        && b[segDataStart + 2] == 'i' && b[segDataStart + 3] == 'f'
                        && b[segDataStart + 4] == 0 && b[segDataStart + 5] == 0) {
                    parseTiffExif(b, segDataStart + 6, segDataEnd, wh, orient, dateTaken);
                }
            } else if ((marker >= 0xC0 && marker <= 0xC3)
                    || (marker >= 0xC5 && marker <= 0xC7)
                    || (marker >= 0xC9 && marker <= 0xCB)
                    || (marker >= 0xCD && marker <= 0xCF)) {
                if (segDataStart + 5 <= segDataEnd) {
                    wh[1] = readU16BE(b, segDataStart + 1);
                    wh[0] = readU16BE(b, segDataStart + 3);
                }
            }
            pos += segLen;
        }
    }

    private static void parseTiffExif(byte[] b, int tiffStart, int limit, int[] wh, int[] orient, long[] dateTaken) {
        if (tiffStart + 8 > limit) return;
        boolean le;
        if (b[tiffStart] == 'I' && b[tiffStart + 1] == 'I') le = true;
        else if (b[tiffStart] == 'M' && b[tiffStart + 1] == 'M') le = false;
        else return;

        int magic = readU16(b, tiffStart + 2, le);
        if (magic != 42) return;
        int ifd0Offset = (int) readU32(b, tiffStart + 4, le);
        int exifIfdOffset = parseIfd(b, tiffStart, tiffStart + ifd0Offset, limit, le, wh, orient, dateTaken);
        if (exifIfdOffset > 0) {
            parseIfd(b, tiffStart, tiffStart + exifIfdOffset, limit, le, wh, orient, dateTaken);
        }
    }

    private static int parseIfd(
            byte[] b, int tiffStart, int ifdOffset, int limit, boolean le,
            int[] wh, int[] orient, long[] dateTaken
    ) {
        if (ifdOffset < tiffStart || ifdOffset + 2 > limit) return 0;
        int count = readU16(b, ifdOffset, le);
        int exifSubIfd = 0;
        int entryPos = ifdOffset + 2;

        for (int i = 0; i < count; i++) {
            if (entryPos + 12 > limit) break;
            int tag = readU16(b, entryPos, le);
            int type = readU16(b, entryPos + 2, le);
            int numValues = (int) readU32(b, entryPos + 4, le);
            int valueOffsetPos = entryPos + 8;

            if (tag == 0x0112) {
                orient[0] = exifOrientationToDegrees(readU16(b, valueOffsetPos, le));
            } else if (tag == 0x8769) {
                exifSubIfd = (int) readU32(b, valueOffsetPos, le);
            } else if (tag == 0xA002 || tag == 0x0100) {
                int val = (type == 3) ? readU16(b, valueOffsetPos, le) : (int) readU32(b, valueOffsetPos, le);
                if (val > 0 && wh[0] <= 0) wh[0] = val;
            } else if (tag == 0xA003 || tag == 0x0101) {
                int val = (type == 3) ? readU16(b, valueOffsetPos, le) : (int) readU32(b, valueOffsetPos, le);
                if (val > 0 && wh[1] <= 0) wh[1] = val;
            } else if ((tag == 0x9003 || tag == 0x9004 || tag == 0x0132) && type == 2 && numValues >= 19) {
                int strOff = tiffStart + (int) readU32(b, valueOffsetPos, le);
                if (strOff >= tiffStart && strOff + 19 <= limit) {
                    String s = new String(b, strOff, Math.min(numValues, limit - strOff), StandardCharsets.US_ASCII);
                    long parsed = parseExifDateTime(s);
                    if (parsed > 0L && (tag == 0x9003 || dateTaken[0] <= 0L)) {
                        dateTaken[0] = parsed;
                    }
                }
            }
            entryPos += 12;
        }
        return exifSubIfd;
    }

    private static void parseHeifHeader(byte[] b, int[] wh, int[] orient) {
        int pos = 0;
        while (pos + 8 <= b.length) {
            int size = (int) readU32BE(b, pos);
            if (size < 8) break;
            String type = new String(b, pos + 4, 4, StandardCharsets.US_ASCII);
            int end = Math.min(b.length, pos + size);
            if ("meta".equals(type) && pos + 12 < end) {
                parseHeifMetaBoxes(b, pos + 12, end, wh, orient);
            }
            pos = end;
        }
    }

    private static void parseHeifMetaBoxes(byte[] b, int start, int limit, int[] wh, int[] orient) {
        int pos = start;
        while (pos + 8 <= limit) {
            int size = (int) readU32BE(b, pos);
            if (size < 8) break;
            String type = new String(b, pos + 4, 4, StandardCharsets.US_ASCII);
            int end = Math.min(limit, pos + size);
            if ("iprp".equals(type) || "ipco".equals(type)) {
                parseHeifMetaBoxes(b, pos + 8, end, wh, orient);
            } else if ("ispe".equals(type) && pos + 20 <= end) {
                wh[0] = (int) readU32BE(b, pos + 12);
                wh[1] = (int) readU32BE(b, pos + 16);
            } else if ("irot".equals(type) && pos + 9 <= end) {
                orient[0] = normalizeOrientation((b[pos + 8] & 0x03) * 90);
            }
            pos = end;
        }
    }

    private static void parseMp4Atoms(
            byte[] b, int start, int limit,
            int[] wh, int[] orient, long[] durationMs, long[] creationMs
    ) {
        int pos = start;
        while (pos + 8 <= limit) {
            long boxSize = readU32BE(b, pos);
            int headerLen = 8;
            if (boxSize == 1 && pos + 16 <= limit) {
                boxSize = readU64BE(b, pos + 8);
                headerLen = 16;
            } else if (boxSize == 0) {
                boxSize = limit - pos;
            }
            if (boxSize < headerLen || pos + boxSize > limit) break;
            String type = new String(b, pos + 4, 4, StandardCharsets.US_ASCII);
            int contentStart = pos + headerLen;
            int contentEnd = (int) (pos + boxSize);

            if ("moov".equals(type) || "trak".equals(type) || "mdia".equals(type)) {
                parseMp4Atoms(b, contentStart, contentEnd, wh, orient, durationMs, creationMs);
            } else if ("mvhd".equals(type) && contentStart + 24 <= contentEnd) {
                int version = b[contentStart] & 0xFF;
                long timescale;
                long dur;
                long ctime;
                if (version == 1 && contentStart + 32 <= contentEnd) {
                    ctime = readU64BE(b, contentStart + 4);
                    timescale = readU32BE(b, contentStart + 20);
                    dur = readU64BE(b, contentStart + 24);
                } else {
                    ctime = readU32BE(b, contentStart + 4);
                    timescale = readU32BE(b, contentStart + 12);
                    dur = readU32BE(b, contentStart + 16);
                }
                if (timescale > 0 && dur > 0) {
                    durationMs[0] = (dur * 1000L) / timescale;
                }
                long unixSec = ctime - 2082844800L;
                if (unixSec > 946684800L && unixSec < 4102444800L) {
                    creationMs[0] = unixSec * 1000L;
                }
            } else if ("tkhd".equals(type) && contentStart + 84 <= contentEnd) {
                int version = b[contentStart] & 0xFF;
                int wOff = (version == 1) ? (contentStart + 88) : (contentStart + 76);
                if (wOff + 8 <= contentEnd) {
                    int w = (int) (readU32BE(b, wOff) >>> 16);
                    int h = (int) (readU32BE(b, wOff + 4) >>> 16);
                    if (w > 0 && h > 0 && (w * h) > (wh[0] * wh[1])) {
                        wh[0] = w;
                        wh[1] = h;
                    }
                }
            }
            pos = contentEnd;
        }
    }

    private static void scanMp4TailFromFile(
            File file, int[] wh, int[] orient, long[] durationMs, long[] creationMs
    ) {
        long len = file.length();
        if (len <= HEADER_BUFFER_LIMIT) return;
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long pos = 0;
            byte[] hdr = new byte[16];
            int hops = 0;
            while (pos + 8 <= len && hops++ < 64) {
                raf.seek(pos);
                int r = raf.read(hdr, 0, 8);
                if (r < 8) break;
                long boxSize = readU32BE(hdr, 0);
                int hLen = 8;
                if (boxSize == 1 && pos + 16 <= len) {
                    if (raf.read(hdr, 8, 8) < 8) break;
                    boxSize = readU64BE(hdr, 8);
                    hLen = 16;
                } else if (boxSize == 0) {
                    boxSize = len - pos;
                }
                if (boxSize < hLen) break;
                String type = new String(hdr, 4, 4, StandardCharsets.US_ASCII);
                if ("moov".equals(type)) {
                    int readLen = (int) Math.min(boxSize, 262144L);
                    byte[] moovBuf = new byte[readLen];
                    raf.seek(pos);
                    int n = raf.read(moovBuf, 0, readLen);
                    if (n > 8) {
                        parseMp4Atoms(moovBuf, 0, n, wh, orient, durationMs, creationMs);
                    }
                    break;
                }
                pos += boxSize;
            }
        } catch (Throwable ignored) {
        }
    }

    private static long parseExifDateTime(String raw) {
        if (raw == null) return 0L;
        String clean = raw.replace('\0', ' ').trim();
        if (clean.length() < 19) return 0L;
        clean = clean.substring(0, 19);
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US);
            sdf.setTimeZone(TimeZone.getDefault());
            Date d = sdf.parse(clean, new ParsePosition(0));
            if (d != null && d.getTime() > 946684800000L) {
                return d.getTime();
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static byte[] readUpTo(InputStream is, int maxBytes) throws IOException {
        byte[] buf = new byte[maxBytes];
        int offset = 0;
        while (offset < maxBytes) {
            int n = is.read(buf, offset, maxBytes - offset);
            if (n <= 0) break;
            offset += n;
        }
        if (offset == maxBytes) return buf;
        byte[] trimmed = new byte[offset];
        System.arraycopy(buf, 0, trimmed, 0, offset);
        return trimmed;
    }

    private static long parseLongSafe(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static int readU16(byte[] b, int off, boolean le) {
        return le ? readU16LE(b, off) : readU16BE(b, off);
    }

    private static long readU32(byte[] b, int off, boolean le) {
        return le ? readU32LE(b, off) : readU32BE(b, off);
    }

    private static int readU16BE(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int readU16LE(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static long readU32BE(byte[] b, int off) {
        return (((long) (b[off] & 0xFF)) << 24)
                | (((long) (b[off + 1] & 0xFF)) << 16)
                | (((long) (b[off + 2] & 0xFF)) << 8)
                | ((long) (b[off + 3] & 0xFF));
    }

    private static long readU32LE(byte[] b, int off) {
        return ((long) (b[off] & 0xFF))
                | (((long) (b[off + 1] & 0xFF)) << 8)
                | (((long) (b[off + 2] & 0xFF)) << 16)
                | (((long) (b[off + 3] & 0xFF)) << 24);
    }

    private static long readU64BE(byte[] b, int off) {
        return (readU32BE(b, off) << 32) | (readU32BE(b, off + 4) & 0xFFFFFFFFL);
    }
}

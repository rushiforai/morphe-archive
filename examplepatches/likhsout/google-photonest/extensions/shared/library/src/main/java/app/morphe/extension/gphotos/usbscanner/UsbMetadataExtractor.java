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
 * Decodes JPEG EXIF/SOF, PNG, GIF, WebP, BMP, TIFF/DNG, HEIF, and MP4/MOV atoms in one pass.
 */
public final class UsbMetadataExtractor {
    private static final int HEADER_BUFFER_LIMIT = 65536;

    public static final class MediaMetadata {
        public final boolean valid;
        public final int width, height, orientation;
        public final long dateTakenMs, durationMs;

        public MediaMetadata(boolean valid, int width, int height, int orientation, long dateTakenMs, long durationMs) {
            this.valid = valid;
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
            this.orientation = normalizeOrientation(orientation);
            this.dateTakenMs = dateTakenMs;
            this.durationMs = Math.max(0L, durationMs);
        }

        public static MediaMetadata invalid() { return new MediaMetadata(false, 0, 0, 0, 0L, 0L); }
    }

    private UsbMetadataExtractor() {}

    public static int normalizeOrientation(int degrees) {
        int norm = ((degrees % 360) + 360) % 360;
        return (norm == 90 || norm == 180 || norm == 270) ? norm : 0;
    }

    public static int exifOrientationToDegrees(int exifOrientation) {
        switch (exifOrientation) {
            case 3: case 4: return 180;
            case 5: case 6: return 90;
            case 7: case 8: return 270;
            default: return 0;
        }
    }

    public static MediaMetadata extractFromFile(File file, int mediaType, long fallbackDateMs) {
        if (file == null || !file.isFile() || !file.canRead() || file.length() < UsbScannerConfig.MIN_VALID_FILE_SIZE_BYTES) {
            return MediaMetadata.invalid();
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = readUpTo(fis, (int) Math.min(file.length(), HEADER_BUFFER_LIMIT));
            return dispatchExtract(header, file, null, null, mediaType, fallbackDateMs);
        } catch (Throwable t) { return MediaMetadata.invalid(); }
    }

    public static MediaMetadata extractFromSafUri(Context context, ContentResolver resolver, Uri safUri,
                                                  int mediaType, long fallbackDateMs) {
        if (resolver == null || safUri == null) return MediaMetadata.invalid();
        try (InputStream is = resolver.openInputStream(safUri)) {
            if (is == null) return MediaMetadata.invalid();
            return dispatchExtract(readUpTo(is, HEADER_BUFFER_LIMIT), null, context, safUri, mediaType, fallbackDateMs);
        } catch (Throwable t) { return MediaMetadata.invalid(); }
    }

    private static MediaMetadata dispatchExtract(byte[] header, File localFile, Context context, Uri safUri,
                                                 int mediaType, long fallbackDateMs) {
        if (header.length < 12) return MediaMetadata.invalid();
        if (mediaType == UsbScannerConfig.MEDIA_TYPE_IMAGE) return extractImage(header, localFile, fallbackDateMs);
        if (mediaType == UsbScannerConfig.MEDIA_TYPE_VIDEO) return extractVideo(header, localFile, context, safUri, fallbackDateMs);
        return MediaMetadata.invalid();
    }

    private static MediaMetadata extractImage(byte[] h, File localFile, long fallbackDateMs) {
        int[] wh = {0, 0}, orient = {0};
        long[] dateTaken = {0L};
        boolean recognized = false;
        try {
            if (isJpeg(h)) { recognized = true; parseJpegHeader(h, wh, orient, dateTaken); }
            else if (h.length >= 24 && (h[0] & 0xFF) == 0x89 && asciiEq(h, 1, "PNG") && asciiEq(h, 12, "IHDR")) {
                recognized = true; wh[0] = (int) readU32(h, 16, false); wh[1] = (int) readU32(h, 20, false);
            } else if (asciiEq(h, 0, "GIF8")) {
                recognized = true; wh[0] = readU16(h, 6, true); wh[1] = readU16(h, 8, true);
            } else if (h.length >= 30 && asciiEq(h, 0, "RIFF") && asciiEq(h, 8, "WEBP")) {
                recognized = true; parseWebpHeader(h, wh);
            } else if (h.length >= 26 && h[0] == 'B' && h[1] == 'M') {
                recognized = true; wh[0] = Math.abs((int) readU32(h, 18, true)); wh[1] = Math.abs((int) readU32(h, 22, true));
            } else if (isTiffOrDng(h)) {
                recognized = true; parseTiffExif(h, 0, h.length, wh, orient, dateTaken);
            } else if (asciiEq(h, 4, "ftyp")) {
                recognized = true; parseHeifBoxes(h, 0, h.length, wh, orient);
            }
        } catch (Throwable ignored) {}

        if ((wh[0] <= 0 || wh[1] <= 0 || dateTaken[0] <= 0L) && Build.VERSION.SDK_INT >= 24) {
            try {
                ExifInterface exif = new ExifInterface(new ByteArrayInputStream(h));
                if (orient[0] == 0) orient[0] = exifOrientationToDegrees(exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL));
                if (wh[0] <= 0 || wh[1] <= 0) {
                    int ew = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0);
                    int eh = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0);
                    if (ew > 0 && eh > 0) { wh[0] = ew; wh[1] = eh; }
                }
                if (dateTaken[0] <= 0L) {
                    String dt = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL);
                    long parsed = parseExifDateTime(dt != null ? dt : exif.getAttribute(ExifInterface.TAG_DATETIME));
                    if (parsed > 0L) dateTaken[0] = parsed;
                }
            } catch (Throwable ignored) {}
        }
        if (wh[0] <= 0 || wh[1] <= 0) {
            try {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(h, 0, h.length, opts);
                if (opts.outWidth <= 0 && localFile != null) BitmapFactory.decodeFile(localFile.getAbsolutePath(), opts);
                if (opts.outWidth > 0 && opts.outHeight > 0) { wh[0] = opts.outWidth; wh[1] = opts.outHeight; recognized = true; }
            } catch (Throwable ignored) {}
        }
        return recognized ? new MediaMetadata(true, wh[0], wh[1], orient[0], dateTaken[0] > 0L ? dateTaken[0] : fallbackDateMs, 0L)
                : MediaMetadata.invalid();
    }

    private static MediaMetadata extractVideo(byte[] h, File localFile, Context context, Uri safUri, long fallbackDateMs) {
        int[] wh = {0, 0}, orient = {0};
        long[] durationMs = {0L}, creationMs = {0L};
        boolean recognized = false;
        try {
            if (asciiEq(h, 4, "ftyp")) {
                recognized = true;
                parseMp4Atoms(h, 0, h.length, wh, orient, durationMs, creationMs);
                if (localFile != null && (durationMs[0] <= 0L || wh[0] <= 0)) scanMp4TailFromFile(localFile, wh, orient, durationMs, creationMs);
            } else if (((h[0] & 0xFF) == 0x1A && (h[1] & 0xFF) == 0x45 && (h[2] & 0xFF) == 0xDF && (h[3] & 0xFF) == 0xA3)
                    || (asciiEq(h, 0, "RIFF") && asciiEq(h, 8, "AVI "))) {
                recognized = true;
            }
        } catch (Throwable ignored) {}

        if (durationMs[0] <= 0L || wh[0] <= 0 || wh[1] <= 0) {
            MediaMetadataRetriever mmr = null;
            ParcelFileDescriptor pfd = null;
            try {
                mmr = new MediaMetadataRetriever();
                boolean set = false;
                if (localFile != null) { mmr.setDataSource(localFile.getAbsolutePath()); set = true; }
                else if (context != null && safUri != null && (pfd = context.getContentResolver().openFileDescriptor(safUri, "r")) != null) {
                    mmr.setDataSource(pfd.getFileDescriptor()); set = true;
                }
                if (set) {
                    long d = parseLongSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
                    int w = (int) parseLongSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                    int ht = (int) parseLongSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                    int rot = (int) parseLongSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
                    if (d > 0L && durationMs[0] <= 0L) durationMs[0] = d;
                    if (w > 0 && wh[0] <= 0) wh[0] = w;
                    if (ht > 0 && wh[1] <= 0) wh[1] = ht;
                    if (rot != 0 && orient[0] == 0) orient[0] = rot;
                    if (durationMs[0] > 0L || (wh[0] > 0 && wh[1] > 0)) recognized = true;
                }
            } catch (Throwable ignored) {} finally {
                if (mmr != null) try { mmr.release(); } catch (Throwable ignored) {}
                if (pfd != null) try { pfd.close(); } catch (Throwable ignored) {}
            }
        }
        return recognized ? new MediaMetadata(true, wh[0], wh[1], orient[0], creationMs[0] > 0L ? creationMs[0] : fallbackDateMs, durationMs[0])
                : MediaMetadata.invalid();
    }

    private static boolean asciiEq(byte[] b, int off, String s) {
        if (off + s.length() > b.length) return false;
        for (int i = 0; i < s.length(); i++) if (b[off + i] != (byte) s.charAt(i)) return false;
        return true;
    }

    private static boolean isJpeg(byte[] b) {
        return (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
    }

    private static boolean isTiffOrDng(byte[] b) {
        return (b[0] == 'I' && b[1] == 'I' && readU16(b, 2, true) == 42)
                || (b[0] == 'M' && b[1] == 'M' && readU16(b, 2, false) == 42);
    }

    private static void parseWebpHeader(byte[] b, int[] wh) {
        if (asciiEq(b, 12, "VP8X")) {
            wh[0] = 1 + ((b[24] & 0xFF) | ((b[25] & 0xFF) << 8) | ((b[26] & 0xFF) << 16));
            wh[1] = 1 + ((b[27] & 0xFF) | ((b[28] & 0xFF) << 8) | ((b[29] & 0xFF) << 16));
        } else if (asciiEq(b, 12, "VP8 ")) {
            wh[0] = readU16(b, 26, true) & 0x3FFF;
            wh[1] = readU16(b, 28, true) & 0x3FFF;
        } else if (asciiEq(b, 12, "VP8L")) {
            long bits = readU32(b, 21, true);
            wh[0] = (int) (bits & 0x3FFF) + 1;
            wh[1] = (int) ((bits >> 14) & 0x3FFF) + 1;
        }
    }

    private static void parseJpegHeader(byte[] b, int[] wh, int[] orient, long[] dateTaken) {
        int pos = 2;
        while (pos + 4 <= b.length) {
            if ((b[pos] & 0xFF) != 0xFF) { pos++; continue; }
            while (pos < b.length && (b[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= b.length) break;
            int marker = b[pos++] & 0xFF;
            if (marker == 0xD9 || marker == 0xDA) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) continue;
            if (pos + 2 > b.length) break;
            int segLen = readU16(b, pos, false);
            if (segLen < 2) break;
            int start = pos + 2, end = Math.min(b.length, pos + segLen);
            if (marker == 0xE1 && start + 6 <= end && asciiEq(b, start, "Exif") && b[start + 4] == 0 && b[start + 5] == 0) {
                parseTiffExif(b, start + 6, end, wh, orient, dateTaken);
            } else if ((marker >= 0xC0 && marker <= 0xCF) && marker != 0xC4 && marker != 0xC8 && marker != 0xCC && start + 5 <= end) {
                wh[1] = readU16(b, start + 1, false);
                wh[0] = readU16(b, start + 3, false);
            }
            pos += segLen;
        }
    }

    private static void parseTiffExif(byte[] b, int tiffStart, int limit, int[] wh, int[] orient, long[] dateTaken) {
        if (tiffStart + 8 > limit) return;
        boolean le = (b[tiffStart] == 'I' && b[tiffStart + 1] == 'I');
        if (!le && !(b[tiffStart] == 'M' && b[tiffStart + 1] == 'M')) return;
        if (readU16(b, tiffStart + 2, le) != 42) return;
        int exifIfd = parseIfd(b, tiffStart, tiffStart + (int) readU32(b, tiffStart + 4, le), limit, le, wh, orient, dateTaken);
        if (exifIfd > 0) parseIfd(b, tiffStart, tiffStart + exifIfd, limit, le, wh, orient, dateTaken);
    }

    private static int parseIfd(byte[] b, int tiffStart, int ifdOffset, int limit, boolean le,
                                int[] wh, int[] orient, long[] dateTaken) {
        if (ifdOffset < tiffStart || ifdOffset + 2 > limit) return 0;
        int count = readU16(b, ifdOffset, le), subIfd = 0, ep = ifdOffset + 2;
        for (int i = 0; i < count && ep + 12 <= limit; i++, ep += 12) {
            int tag = readU16(b, ep, le), type = readU16(b, ep + 2, le), n = (int) readU32(b, ep + 4, le), vp = ep + 8;
            if (tag == 0x0112) orient[0] = exifOrientationToDegrees(readU16(b, vp, le));
            else if (tag == 0x8769) subIfd = (int) readU32(b, vp, le);
            else if (tag == 0xA002 || tag == 0x0100 || tag == 0xA003 || tag == 0x0101) {
                int val = type == 3 ? readU16(b, vp, le) : (int) readU32(b, vp, le);
                int idx = (tag == 0xA002 || tag == 0x0100) ? 0 : 1;
                if (val > 0 && wh[idx] <= 0) wh[idx] = val;
            } else if ((tag == 0x9003 || tag == 0x9004 || tag == 0x0132) && type == 2 && n >= 19) {
                int strOff = tiffStart + (int) readU32(b, vp, le);
                if (strOff >= tiffStart && strOff + 19 <= limit) {
                    long parsed = parseExifDateTime(new String(b, strOff, Math.min(n, limit - strOff), StandardCharsets.US_ASCII));
                    if (parsed > 0L && (tag == 0x9003 || dateTaken[0] <= 0L)) dateTaken[0] = parsed;
                }
            }
        }
        return subIfd;
    }

    private static void parseHeifBoxes(byte[] b, int pos, int limit, int[] wh, int[] orient) {
        while (pos + 8 <= limit) {
            int size = (int) readU32(b, pos, false);
            if (size < 8) break;
            String type = new String(b, pos + 4, 4, StandardCharsets.US_ASCII);
            int end = Math.min(limit, pos + size);
            if ("meta".equals(type) && pos + 12 < end) parseHeifBoxes(b, pos + 12, end, wh, orient);
            else if ("iprp".equals(type) || "ipco".equals(type)) parseHeifBoxes(b, pos + 8, end, wh, orient);
            else if ("ispe".equals(type) && pos + 20 <= end) {
                wh[0] = (int) readU32(b, pos + 12, false);
                wh[1] = (int) readU32(b, pos + 16, false);
            } else if ("irot".equals(type) && pos + 9 <= end) {
                orient[0] = normalizeOrientation((b[pos + 8] & 0x03) * 90);
            }
            pos = end;
        }
    }

    private static void parseMp4Atoms(byte[] b, int pos, int limit, int[] wh, int[] orient, long[] durationMs, long[] creationMs) {
        while (pos + 8 <= limit) {
            long boxSize = readU32(b, pos, false);
            int hLen = 8;
            if (boxSize == 1 && pos + 16 <= limit) { boxSize = readU64BE(b, pos + 8); hLen = 16; }
            else if (boxSize == 0) boxSize = limit - pos;
            if (boxSize < hLen || pos + boxSize > limit) break;
            String type = new String(b, pos + 4, 4, StandardCharsets.US_ASCII);
            int cs = pos + hLen, ce = (int) (pos + boxSize);
            if ("moov".equals(type) || "trak".equals(type) || "mdia".equals(type)) {
                parseMp4Atoms(b, cs, ce, wh, orient, durationMs, creationMs);
            } else if ("mvhd".equals(type) && cs + 24 <= ce) {
                int v = b[cs] & 0xFF;
                boolean v1 = v == 1 && cs + 32 <= ce;
                long ctime = v1 ? readU64BE(b, cs + 4) : readU32(b, cs + 4, false);
                long scale = readU32(b, v1 ? cs + 20 : cs + 12, false);
                long dur = v1 ? readU64BE(b, cs + 24) : readU32(b, cs + 16, false);
                if (scale > 0 && dur > 0) durationMs[0] = (dur * 1000L) / scale;
                long unix = ctime - 2082844800L;
                if (unix > 946684800L && unix < 4102444800L) creationMs[0] = unix * 1000L;
            } else if ("tkhd".equals(type) && cs + 84 <= ce) {
                int wOff = cs + ((b[cs] & 0xFF) == 1 ? 88 : 76);
                if (wOff + 8 <= ce) {
                    int w = (int) (readU32(b, wOff, false) >>> 16), ht = (int) (readU32(b, wOff + 4, false) >>> 16);
                    if (w > 0 && ht > 0 && (w * ht) > (wh[0] * wh[1])) { wh[0] = w; wh[1] = ht; }
                }
            }
            pos = ce;
        }
    }

    private static void scanMp4TailFromFile(File file, int[] wh, int[] orient, long[] durationMs, long[] creationMs) {
        long len = file.length();
        if (len <= HEADER_BUFFER_LIMIT) return;
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            byte[] hdr = new byte[16];
            long pos = 0;
            for (int hops = 0; pos + 8 <= len && hops < 64; hops++) {
                raf.seek(pos);
                if (raf.read(hdr, 0, 8) < 8) break;
                long boxSize = readU32(hdr, 0, false);
                int hLen = 8;
                if (boxSize == 1 && pos + 16 <= len && raf.read(hdr, 8, 8) == 8) { boxSize = readU64BE(hdr, 8); hLen = 16; }
                else if (boxSize == 0) boxSize = len - pos;
                if (boxSize < hLen) break;
                if ("moov".equals(new String(hdr, 4, 4, StandardCharsets.US_ASCII))) {
                    byte[] buf = new byte[(int) Math.min(boxSize, 262144L)];
                    raf.seek(pos);
                    int n = raf.read(buf, 0, buf.length);
                    if (n > 8) parseMp4Atoms(buf, 0, n, wh, orient, durationMs, creationMs);
                    break;
                }
                pos += boxSize;
            }
        } catch (Throwable ignored) {}
    }

    private static long parseExifDateTime(String raw) {
        if (raw == null) return 0L;
        String clean = raw.replace('\0', ' ').trim();
        if (clean.length() < 19) return 0L;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US);
            sdf.setTimeZone(TimeZone.getDefault());
            Date d = sdf.parse(clean.substring(0, 19), new ParsePosition(0));
            return (d != null && d.getTime() > 946684800000L) ? d.getTime() : 0L;
        } catch (Throwable ignored) { return 0L; }
    }

    private static byte[] readUpTo(InputStream is, int maxBytes) throws IOException {
        byte[] buf = new byte[maxBytes];
        int off = 0, n;
        while (off < maxBytes && (n = is.read(buf, off, maxBytes - off)) > 0) off += n;
        if (off == maxBytes) return buf;
        byte[] trimmed = new byte[off];
        System.arraycopy(buf, 0, trimmed, 0, off);
        return trimmed;
    }

    private static long parseLongSafe(String s) {
        if (s == null) return 0L;
        try { return Long.parseLong(s.trim()); } catch (Throwable ignored) { return 0L; }
    }

    private static int readU16(byte[] b, int o, boolean le) {
        return le ? ((b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8)) : (((b[o] & 0xFF) << 8) | (b[o + 1] & 0xFF));
    }

    private static long readU32(byte[] b, int o, boolean le) {
        return le ? ((b[o] & 0xFFL) | ((b[o + 1] & 0xFFL) << 8) | ((b[o + 2] & 0xFFL) << 16) | ((b[o + 3] & 0xFFL) << 24))
                : (((b[o] & 0xFFL) << 24) | ((b[o + 1] & 0xFFL) << 16) | ((b[o + 2] & 0xFFL) << 8) | (b[o + 3] & 0xFFL));
    }

    private static long readU64BE(byte[] b, int o) {
        return (readU32(b, o, false) << 32) | (readU32(b, o + 4, false) & 0xFFFFFFFFL);
    }
}

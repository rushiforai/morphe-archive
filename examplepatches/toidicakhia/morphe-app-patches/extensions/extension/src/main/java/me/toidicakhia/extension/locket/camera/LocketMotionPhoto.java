// Handles gallery motion photos for Locket.
// A motion (live) photo is a JPEG with an MP4 appended at the end. The XMP
// block near the start declares the video length (MicroVideoOffset in the
// old GCamera format, or the Container directory Item:Length in the new
// MotionPhoto format), counted backwards from EOF.
package me.toidicakhia.extension.locket.camera;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Locale;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketMotionPhoto {

    private static final String TAG = "MotionPhotoUpload";
    static final int HEAD_BYTES = 64 * 1024;
    private static final Pattern MICRO_VIDEO_OFFSET =
            Pattern.compile("MicroVideoOffset(?:\\s*=\\s*\"|\\s*>|\\s*=\\s*)([0-9]+)");
    private static final Pattern VIDEO_ITEM_LENGTH =
            Pattern.compile("(?:^|[\\s<:])(?:Item:)?Length(?:\\s*=\\s*\"|\\s*>|\\s*=\\s*)([0-9]+)");

    interface StreamOpener {
        InputStream open() throws Exception;
    }

    private LocketMotionPhoto() {}

    static long parseMicroVideoLength(String headText) {
        if (headText == null) {
            return -1;
        }
        Matcher offset = MICRO_VIDEO_OFFSET.matcher(headText);
        if (offset.find()) {
            return parseLength(offset.group(1));
        }
        // New format: pick the Container item that describes the video.
        int from = 0;
        while (from < headText.length()) {
            int begin = headText.indexOf("rdf:li", from);
            if (begin < 0) {
                break;
            }
            int selfClose = headText.indexOf("/>", begin);
            int closeTag = headText.indexOf("</rdf:li>", begin);
            int end;
            int nextFrom;
            if (selfClose >= 0 && (closeTag < 0 || selfClose < closeTag)) {
                end = selfClose;
                nextFrom = selfClose + 2;
            } else if (closeTag >= 0) {
                end = closeTag;
                nextFrom = closeTag + 9;
            } else {
                end = headText.length();
                nextFrom = end;
            }
            String item = headText.substring(begin, end);
            if (item.contains("video/mp4") || item.contains("MotionPhoto") || item.contains("MicroVideo")) {
                Matcher length = VIDEO_ITEM_LENGTH.matcher(item);
                if (length.find()) {
                    long value = parseLength(length.group(1));
                    if (value > 0) {
                        return value;
                    }
                }
            }
            from = nextFrom;
        }
        return -1;
    }

    static boolean hasMotionMarker(String headText) {
        return headText != null && (headText.contains("MicroVideo") || headText.contains("MotionPhoto"));
    }

    private static long parseLength(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    // Reads only JPEG marker segments up to SOS (0xFF 0xDA) or EOI (0xFF 0xD9),
    // capped at maxBytes, avoiding unnecessary reads past header metadata.
    static byte[] readJpegHeader(InputStream in, int maxBytes) throws Exception {
        int b0 = in.read();
        int b1 = in.read();
        if (b0 != 0xff || b1 != 0xd8) {
            return null;
        }
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(Math.min(maxBytes, HEAD_BYTES));
        out.write(0xff);
        out.write(0xd8);
        byte[] buf = new byte[8192];
        while (out.size() < maxBytes) {
            int markerPrefix = in.read();
            if (markerPrefix == -1) {
                break;
            }
            if (markerPrefix != 0xff) {
                // Non-marker byte before SOS; stop rather than scanning entropy data.
                break;
            }
            int marker = markerPrefix;
            while (marker == 0xff) {
                marker = in.read();
                if (marker == -1) {
                    return out.toByteArray();
                }
            }
            out.write(0xff);
            out.write(marker);
            if (marker == 0xda || marker == 0xd9) {
                // SOS or EOI: all XMP/EXIF header segments have been read.
                break;
            }
            if (marker == 0x00 || marker == 0x01 || (marker >= 0xd0 && marker <= 0xd7)) {
                continue;
            }
            int lenHi = in.read();
            int lenLo = in.read();
            if (lenHi == -1 || lenLo == -1) {
                break;
            }
            out.write(lenHi);
            out.write(lenLo);
            int segLen = ((lenHi & 0xff) << 8) | (lenLo & 0xff);
            if (segLen < 2) {
                break;
            }
            int remaining = Math.min(segLen - 2, maxBytes - out.size());
            while (remaining > 0) {
                int n = in.read(buf, 0, Math.min(buf.length, remaining));
                if (n == -1) {
                    return out.toByteArray();
                }
                out.write(buf, 0, n);
                remaining -= n;
            }
        }
        return out.toByteArray();
    }

    // Quick synchronous probe on the pick-result path: reads only JPEG header
    // segments up to SOS. Returns the declared video length, -1 when the head
    // has a motion marker but no usable length (worker falls back to scanning),
    // or -2 when this is not a motion photo at all.
    public static long probeVideoLength(Context context, Uri uri) {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return -2;
            }
            byte[] head = readJpegHeader(in, HEAD_BYTES);
            if (head == null) {
                return -2;
            }
            String text = new String(head, StandardCharsets.ISO_8859_1);
            long length = parseMicroVideoLength(text);
            if (length > 0) {
                return length;
            }
            if (hasMotionMarker(text) || hasMotionFileName(context, uri)) {
                return -1;
            }
            return -2;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Motion photo probe failed", error);
            return -2;
        }
    }

    private static boolean hasMotionFileName(Context context, Uri uri) {
        try (android.database.Cursor cursor = context.getContentResolver()
                .query(uri, new String[] {android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                return isMotionPhotoDisplayName(name);
            }
        } catch (Throwable ignored) {

        }
        return false;
    }

    /** Recognizes the filename conventions used by Google and Samsung gallery providers. */
    static boolean isMotionPhotoDisplayName(String name) {
        if (name == null) {
            return false;
        }
        String normalized = name.trim().toUpperCase(Locale.ROOT);
        return normalized.contains(".MP.") || normalized.startsWith("MVIMG");
    }

    static boolean extractWithFallback(StreamOpener opener, long total, long declaredLength, File target)
            throws Exception {
        if (declaredLength > 0 && total > declaredLength) {
            long declaredStart = total - declaredLength;
            try (InputStream in = opener.open()) {
                if (in == null) {
                    throw new IllegalStateException("Could not open photo");
                }
                copyRange(in, declaredStart, total, target);
            }
            if (isMp4File(target)) {
                return true;
            }
            deleteQuietly(target);
        }
        long scannedStart;
        try (InputStream in = opener.open()) {
            scannedStart = in == null ? -1 : scanForVideoStart(in);
        }
        if (scannedStart < 0 || scannedStart >= total) {
            return false;
        }
        try (InputStream in = opener.open()) {
            if (in == null) {
                throw new IllegalStateException("Could not open photo");
            }
            copyRange(in, scannedStart, total, target);
        }
        return isMp4File(target);
    }

    /** Returns true only when Locket installed the extracted video. */
    static boolean extractAndSubmit(Context context, Uri uri, Object captureVm, long declaredLength,
            Object[] before, Object pick) {
        File extracted = null;
        File sourceSpool = null;
        try {
            File dir = new File(context.getCacheDir(), "locket_motion");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            long total = fileSize(context, uri);
            StreamOpener opener = () -> context.getContentResolver().openInputStream(uri);
            if (total <= 0) {
                // Streaming providers (e.g. cloud galleries) can return length -1. Spool once so
                // the declared-length and MP4-tail paths still have a seekable, sized source.
                sourceSpool = new File(dir, "motion_src_" + System.currentTimeMillis() + ".bin");
                try (InputStream in = opener.open()) {
                    if (in == null) {
                        throw new IllegalStateException("Could not open photo");
                    }
                    copyAll(in, sourceSpool);
                }
                total = sourceSpool.length();
                final File spoolFile = sourceSpool;
                opener = () -> new java.io.FileInputStream(spoolFile);
            }
            if (total <= 0) {
                throw new IllegalStateException("Could not determine photo size");
            }
            extracted = new File(dir, "motion_" + System.currentTimeMillis() + ".mp4");
            if (!extractWithFallback(opener, total, declaredLength, extracted)) {
                throw new IllegalStateException("No embedded MP4 video found");
            }
            LocketLogger.i(TAG,
                    "Extracted embedded video: " + extracted.length() + " bytes from " + total + "-byte photo");
            return LocketVideoUpload.buildDraft(context, Uri.fromFile(extracted), captureVm, before, pick, null, null);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Motion photo conversion failed", error);
            return false;
        } finally {
            deleteQuietly(extracted);
            deleteQuietly(sourceSpool);
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            file.delete();
        }
    }

    private static long fileSize(Context context, Uri uri) throws Exception {
        try (AssetFileDescriptor descriptor = context.getContentResolver().openAssetFileDescriptor(uri, "r")) {
            if (descriptor != null && descriptor.getLength() > 0) {
                return descriptor.getLength();
            }
        } catch (Throwable ignored) {
        }
        try (android.os.ParcelFileDescriptor descriptor =
                context.getContentResolver().openFileDescriptor(uri, "r")) {
            if (descriptor != null && descriptor.getStatSize() > 0) {
                return descriptor.getStatSize();
            }
        } catch (Throwable ignored) {
        }
        if ("file".equals(uri.getScheme()) && uri.getPath() != null) {
            return new File(uri.getPath()).length();
        }
        return -1;
    }

    static void copyAll(InputStream in, File target) throws Exception {
        try (OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    static void copyRange(InputStream in, long start, long total, File target) throws Exception {
        try (OutputStream out = new FileOutputStream(target)) {
            long skipped = 0;
            while (skipped < start) {
                long n = in.skip(start - skipped);
                if (n <= 0) {
                    if (in.read() == -1) {
                        break;
                    }
                    n = 1;
                }
                skipped += n;
            }
            byte[] buffer = new byte[64 * 1024];
            long remaining = total - start;
            while (remaining > 0) {
                int read = in.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                if (read == -1) {
                    break;
                }
                out.write(buffer, 0, read);
                remaining -= read;
            }
            out.flush();
        }
    }

    private static final String[] MP4_BRANDS = {"ftyp", "free", "moov", "mdat", "wide", "skip", "uuid", "styp"};

    static boolean isMp4BoxType(byte[] bytes) {
        String type = new String(bytes, 0, Math.min(4, bytes.length), StandardCharsets.US_ASCII);
        for (String brand : MP4_BRANDS) {
            if (brand.equals(type)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isMp4File(File file) {
        try (InputStream in = new java.io.FileInputStream(file)) {
            byte[] header = new byte[12];
            if (in.read(header) != 12) {
                return false;
            }
            return isMp4BoxType(new byte[] {header[4], header[5], header[6], header[7]});
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isFtypBox(byte[] buf, int offset) {
        return offset + 4 <= buf.length
                && buf[offset] == 'f'
                && buf[offset + 1] == 't'
                && buf[offset + 2] == 'y'
                && buf[offset + 3] == 'p';
    }

    private static long readUint32(byte[] buf, int offset) {
        return ((buf[offset] & 0xffL) << 24)
                | ((buf[offset + 1] & 0xffL) << 16)
                | ((buf[offset + 2] & 0xffL) << 8)
                | (buf[offset + 3] & 0xffL);
    }

    private static boolean isPlausibleBoxSize(long boxSize) {
        return boxSize == 0 || boxSize == 1 || (boxSize >= 8 && boxSize <= 4096);
    }

    static long scanForVideoStart(InputStream in) throws Exception {
        final int chunkSize = 1024 * 1024;
        final int maxTail = 9;
        byte[] window = new byte[maxTail + chunkSize];
        int tailLen = 0;
        long consumed = 0;
        long fallbackStart = -1;
        int read;
        while ((read = in.read(window, tailLen, chunkSize)) != -1) {
            if (read == 0) {
                continue;
            }
            int windowLen = tailLen + read;
            long windowStart = consumed - tailLen;
            for (int i = 0; i + 8 <= windowLen; i++) {
                if ((window[i] & 0xff) == 0xff
                        && (window[i + 1] & 0xff) == 0xd9
                        && i + 10 <= windowLen
                        && isFtypBox(window, i + 6)
                        && isPlausibleBoxSize(readUint32(window, i + 2))) {
                    return windowStart + i + 2;
                }
                if (fallbackStart < 0 && isFtypBox(window, i + 4) && isPlausibleBoxSize(readUint32(window, i))) {
                    // MP4 boxes at the video start are small (ftyp) or 64-bit/zero sized.
                    fallbackStart = windowStart + i;
                }
            }
            tailLen = Math.min(maxTail, windowLen);
            if (tailLen > 0) {
                System.arraycopy(window, windowLen - tailLen, window, 0, tailLen);
            }
            consumed += read;
        }
        return fallbackStart;
    }
}

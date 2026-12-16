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

import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketMotionPhoto {

    private static final String TAG = "MotionPhotoUpload";
    private static final int HEAD_BYTES = 1024 * 1024;
    private static final Pattern MICRO_VIDEO_OFFSET = Pattern.compile(
            "MicroVideoOffset(?:\\s*=\\s*\"|\\s*>|\\s*=\\s*)([0-9]+)");
    private static final Pattern VIDEO_ITEM_LENGTH = Pattern.compile(
            "(?:Item:Length|Length)(?:\\s*=\\s*\"|\\s*>|\\s*=\\s*)([0-9]+)");

    private LocketMotionPhoto() {
    }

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
            int end = headText.indexOf("/rdf:li>", begin);
            String item = headText.substring(begin, end < 0 ? headText.length() : end);
            if (item.contains("video/mp4") || item.contains("MotionPhoto")
                    || item.contains("MicroVideo")) {
                Matcher length = VIDEO_ITEM_LENGTH.matcher(item);
                if (length.find()) {
                    long value = parseLength(length.group(1));
                    if (value > 0) {
                        return value;
                    }
                }
            }
            from = begin + 6;
        }
        return -1;
    }

    static boolean hasMotionMarker(String headText) {
        return headText != null
                && (headText.contains("MicroVideo") || headText.contains("MotionPhoto"));
    }

    private static long parseLength(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    // Quick synchronous probe on the pick-result path: reads only the head
    // of the file. Returns the declared video length, -1 when the head has
    // a motion marker but no usable length (worker falls back to scanning),
    // or -2 when this is not a motion photo at all.
    public static long probeVideoLength(Context context, Uri uri) {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return -2;
            }
            byte[] head = new byte[HEAD_BYTES];
            int read = 0;
            while (read < head.length) {
                int n = in.read(head, read, head.length - read);
                if (n == -1) {
                    break;
                }
                read += n;
            }
            if (read < 2 || (head[0] & 0xff) != 0xff || (head[1] & 0xff) != 0xd8) {
                return -2;
            }
            String text = new String(head, 0, read, StandardCharsets.ISO_8859_1);
            long length = parseMicroVideoLength(text);
            if (length > 0) {
                return length;
            }
            if (hasMotionMarker(text) || hasMotionFileName(context, uri)) {
                return -1;
            }
            return hasAppendedVideoTail(context, uri) ? -1 : -2;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Motion photo probe failed", error);
            return -2;
        }
    }

    private static boolean hasMotionFileName(Context context, Uri uri) {
        try (android.database.Cursor cursor = context.getContentResolver().query(
                uri, new String[]{android.provider.OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                return name != null && (name.contains(".MP.") || name.startsWith("MVIMG"));
            }
        } catch (Throwable ignored) {

        }
        return false;
    }

    // The embedded MP4 begins right after the JPEG EOI marker (FF D9);
    // entropy-coded data cannot contain that pair (FF is byte-stuffed).
    private static boolean hasAppendedVideoTail(Context context, Uri uri) {
        try {
            long total = fileSize(context, uri);
            if (total <= HEAD_BYTES) {
                return false;
            }
            long tailStart = Math.max(0, total - 2L * 1024 * 1024);
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    return false;
                }
                long skipped = 0;
                while (skipped < tailStart) {
                    long n = in.skip(tailStart - skipped);
                    if (n <= 0) {
                        if (in.read() == -1) {
                            return false;
                        }
                        n = 1;
                    }
                    skipped += n;
                }
                java.io.ByteArrayOutputStream tail = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    tail.write(buffer, 0, read);
                }
                byte[] bytes = tail.toByteArray();
                for (int i = 0; i + 10 < bytes.length; i++) {
                    if ((bytes[i] & 0xff) == 0xff && (bytes[i + 1] & 0xff) == 0xd9
                            && isMp4BoxType(new byte[]{bytes[i + 6], bytes[i + 7], bytes[i + 8], bytes[i + 9]})) {
                        long boxSize = ((bytes[i + 2] & 0xffL) << 24) | ((bytes[i + 3] & 0xffL) << 16)
                                | ((bytes[i + 4] & 0xffL) << 8) | (bytes[i + 5] & 0xffL);
                        if (boxSize == 0 || boxSize == 1 || (boxSize >= 8 && boxSize <= 4096)) {
                            return true;
                        }
                    }
                }
                return false;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void extractAndSubmit(
            Context context, Uri uri, Object captureVm, long declaredLength) {
        File extracted = null;
        try {
            long total = fileSize(context, uri);
            long start = declaredLength > 0 && total > declaredLength
                    ? total - declaredLength
                    : scanForVideoStart(context, uri, total);
            if (start < 0 || start >= total) {
                throw new IllegalStateException("No embedded video found");
            }
            File dir = new File(context.getCacheDir(), "locket_motion");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            extracted = new File(dir, "motion_" + System.currentTimeMillis() + ".mp4");
            copyRange(context, uri, start, total, extracted);
            if (!isMp4File(extracted)) {
                throw new IllegalStateException("Extracted segment is not an MP4");
            }
            LocketLogger.i(TAG, "Extracted embedded video: " + extracted.length()
                    + " bytes from " + total + "-byte photo");
            LocketVideoUpload.buildDraft(context, Uri.fromFile(extracted), captureVm);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Motion photo conversion failed", error);
        } finally {
            deleteQuietly(extracted);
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
        }
        if ("file".equals(uri.getScheme()) && uri.getPath() != null) {
            return new File(uri.getPath()).length();
        }
        return -1;
    }

    private static void copyRange(Context context, Uri uri, long start, long total, File target)
            throws Exception {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IllegalStateException("Could not open photo");
            }
            copyRange(in, start, total, target);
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

    private static final String[] MP4_BRANDS = {
            "ftyp", "free", "moov", "mdat", "wide", "skip", "uuid", "styp"
    };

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
            return isMp4BoxType(new byte[]{header[4], header[5], header[6], header[7]});
        } catch (Throwable ignored) {
            return false;
        }
    }

    // Fallback when XMP declares no length: scan for the first MP4 box
    // header whose type follows a plausible box size.
    private static long scanForVideoStart(Context context, Uri uri, long total) throws Exception {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            return in == null ? -1 : scanForVideoStart(in);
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
        byte[] buffer = new byte[1024 * 1024];
        byte[] tail = new byte[0];
        long consumed = 0;
        long fallbackStart = -1;
        int read;
        while ((read = in.read(buffer)) != -1) {
            if (read == 0) {
                continue;
            }
            byte[] window = new byte[tail.length + read];
            System.arraycopy(tail, 0, window, 0, tail.length);
            System.arraycopy(buffer, 0, window, tail.length, read);
            long windowStart = consumed - tail.length;
            for (int i = 0; i + 8 <= window.length; i++) {
                if ((window[i] & 0xff) == 0xff && (window[i + 1] & 0xff) == 0xd9
                        && i + 10 <= window.length
                        && isFtypBox(window, i + 6)
                        && isPlausibleBoxSize(readUint32(window, i + 2))) {
                    return windowStart + i + 2;
                }
                if (fallbackStart < 0 && isFtypBox(window, i + 4)
                        && isPlausibleBoxSize(readUint32(window, i))) {
                    // MP4 boxes at the video start are small (ftyp) or 64-bit/zero sized.
                    fallbackStart = windowStart + i;
                }
            }
            int keep = Math.min(9, window.length);
            tail = new byte[keep];
            System.arraycopy(window, window.length - keep, tail, 0, keep);
            consumed += read;
        }
        return fallbackStart;
    }
}

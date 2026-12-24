package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import android.net.Uri;
import app.morphe.extension.shared.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/**
 * Resolves and stages full-quality local originals before falling back to remote downloads.
 * Lookup order:
 * 1) Direct {@code local_media} match via {@code dedup_key}.
 * 2) {@code local_media} match via {@code filename + capture_timestamp (±2s)} verified against size & resolution.
 * 3) Android {@code MediaStore} match via {@code DISPLAY_NAME + datetaken (±2s)} verified against size & resolution.
 */
public final class LocalOriginalStaging {
    public static final long CAPTURE_TOLERANCE_MS = 2000L;

    public interface ProgressSink {
        void onProgress(long totalBytesWritten);
        boolean shouldStop();
    }

    private LocalOriginalStaging() {}

    public static long normalizeEpochMs(long timestamp) {
        if (timestamp > 0L && timestamp < 10_000_000_000L) {
            return timestamp * 1000L;
        }
        return timestamp;
    }

    public static boolean withinTimestampTolerance(long localCaptureTs, long itemCaptureTs) {
        long localMs = normalizeEpochMs(localCaptureTs);
        long itemMs = normalizeEpochMs(itemCaptureTs);
        if (localMs <= 0L || itemMs <= 0L) return false;
        return Math.abs(localMs - itemMs) <= CAPTURE_TOLERANCE_MS;
    }

    public static boolean matchesQuality(long localBytes, int localWidth, int localHeight,
                                         StorageScanner.MediaItem item) {
        if (item == null || localBytes <= 0L) return false;
        if (item.sizeBytes > 0L && localBytes != item.sizeBytes) {
            return false;
        }
        if (item.width > 0 && item.height > 0) {
            if (localWidth > 0 && localHeight > 0) {
                boolean same = localWidth == item.width && localHeight == item.height;
                boolean rotated = localWidth == item.height && localHeight == item.width;
                if (!same && !rotated) return false;
            } else if (item.sizeBytes <= 0L) {
                // Without dimensions OR an exact byte-size match we cannot prove full quality.
                return false;
            }
        }
        return true;
    }

    public static String resolveLocalOriginal(Context context,
                                              StorageScanner.AccountInfo account,
                                              StorageScanner.MediaItem item) {
        if (context == null || item == null) return null;
        return StorageScanner.resolveLocalOriginalPath(context, account, item);
    }

    public static boolean stageLocalOriginal(Context context,
                                             StorageScanner.AccountInfo account,
                                             StorageScanner.MediaItem item,
                                             File stageFile,
                                             ProgressSink progress) throws IOException {
        if (stageFile == null || item == null) return false;
        String source = resolveLocalOriginal(context, account, item);
        if (source == null || source.isEmpty()) return false;

        InputStream in = openSourceStream(context, source);
        if (in == null) return false;

        try (InputStream closeableIn = in) {
            return copyStreamAtomically(closeableIn, stageFile, progress);
        } catch (IOException ioe) {
            Logger.printInfo(() -> String.format(Locale.ROOT,
                    "Local original staging failed for %s: %s", item.filename, ioe.getMessage()));
            throw ioe;
        }
    }

    private static InputStream openSourceStream(Context context, String source) throws IOException {
        if (source.startsWith("content://")) {
            return context.getContentResolver().openInputStream(Uri.parse(source));
        }
        String filePath = source.startsWith("file://") ? source.substring(7) : source;
        File file = new File(filePath);
        if (!file.exists() || !file.isFile() || !file.canRead() || file.length() <= 0L) {
            return null;
        }
        return new FileInputStream(file);
    }

    private static boolean copyStreamAtomically(InputStream in, File destFile, ProgressSink progress)
            throws IOException {
        File parent = destFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        File tmpFile = new File(parent, destFile.getName() + ".localtmp");
        byte[] buf = new byte[65536];
        long total = 0L;
        boolean completed = false;
        try {
            try (OutputStream out = new FileOutputStream(tmpFile)) {
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (progress != null && progress.shouldStop()) {
                        return false;
                    }
                    out.write(buf, 0, n);
                    total += n;
                    if (progress != null) {
                        progress.onProgress(total);
                    }
                }
                out.flush();
            }
            if (total <= 0L) return false;
            if (destFile.exists()) destFile.delete();
            if (!tmpFile.renameTo(destFile)) {
                throw new IOException("Failed to commit local stage file: " + destFile.getName());
            }
            completed = true;
            return true;
        } finally {
            if (!completed && tmpFile.exists()) {
                tmpFile.delete();
            }
        }
    }
}

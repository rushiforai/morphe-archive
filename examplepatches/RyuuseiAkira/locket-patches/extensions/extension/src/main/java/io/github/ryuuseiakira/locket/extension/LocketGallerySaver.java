// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketGallerySaver.java
// Java / Android API 26+ / Shared MediaStore (API 29+ IS_PENDING) & legacy DCIM gallery exporter

package io.github.ryuuseiakira.locket.extension;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shared public-gallery media saver supporting API 29+ {@link MediaStore} {@code IS_PENDING}
 * transactions and legacy API 26–28 synchronized {@code DCIM} {@code .part} atomic writes.
 */
final class LocketGallerySaver {

    private static final String MEDIASTORE_COL_RELATIVE_PATH = "relative_path";
    private static final String MEDIASTORE_COL_IS_PENDING = "is_pending";
    private static final String MEDIASTORE_COL_DATE_TAKEN = "datetaken";
    private static final int IO_BUFFER_BYTES = 16 * 1024;
    private static final Object LEGACY_FILE_LOCK = new Object();
    private static final AtomicInteger PART_SEQ = new AtomicInteger(0);

    interface StreamCopier {
        boolean copy(OutputStream out) throws IOException;
    }

    private LocketGallerySaver() {
    }

    static boolean saveStreamToGallery(
            Context context,
            InputStream in,
            String dcimSubfolder,
            String fileName,
            String mimeType,
            boolean isVideo,
            long timestampMs,
            long maxBytes,
            boolean requireLegacyStoragePermission,
            boolean resolveUniqueOnLegacy,
            StreamCopier customCopier,
            String logTag
    ) throws IOException {
        if (context == null || (in == null && customCopier == null)) {
            return false;
        }
        String safeSubfolder = (dcimSubfolder == null || dcimSubfolder.isEmpty()) ? "Locket" : dcimSubfolder;
        if (Build.VERSION.SDK_INT >= 29) {
            return saveViaMediaStoreApi29(
                    context, in, safeSubfolder, fileName, mimeType, isVideo, timestampMs, maxBytes, customCopier, logTag);
        }
        return saveViaLegacyDcimDir(
                context,
                in,
                safeSubfolder,
                fileName,
                mimeType,
                timestampMs,
                maxBytes,
                requireLegacyStoragePermission,
                resolveUniqueOnLegacy,
                customCopier,
                logTag
        );
    }

    private static boolean saveViaMediaStoreApi29(
            Context context,
            InputStream in,
            String dcimSubfolder,
            String fileName,
            String mimeType,
            boolean isVideo,
            long timestampMs,
            long maxBytes,
            StreamCopier customCopier,
            String logTag
    ) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = isVideo
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        long effectiveTs = timestampMs > 0L ? timestampMs : System.currentTimeMillis();
        long epochSec = Math.max(1L, effectiveTs / 1000L);
        values.put(MediaStore.MediaColumns.DATE_ADDED, epochSec);
        values.put(MediaStore.MediaColumns.DATE_MODIFIED, epochSec);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MEDIASTORE_COL_RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/" + dcimSubfolder);
            values.put(MEDIASTORE_COL_DATE_TAKEN, effectiveTs);
            values.put(MEDIASTORE_COL_IS_PENDING, 1);
        }

        Uri destUri = resolver.insert(collection, values);
        if (destUri == null) {
            logWarn(logTag, "MediaStore insert returned null for " + fileName);
            return false;
        }
        boolean committed = false;
        try {
            boolean copied;
            try (OutputStream out = resolver.openOutputStream(destUri)) {
                if (out == null) {
                    return false;
                }
                copied = customCopier != null
                        ? customCopier.copy(out)
                        : copyBoundedNonEmpty(in, out, maxBytes, false);
                out.flush();
            }
            if (!copied) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues done = new ContentValues();
                done.put(MEDIASTORE_COL_IS_PENDING, 0);
                resolver.update(destUri, done, null, null);
            }
            committed = true;
            return true;
        } finally {
            if (!committed) {
                try {
                    resolver.delete(destUri, null, null);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean saveViaLegacyDcimDir(
            Context context,
            InputStream in,
            String dcimSubfolder,
            String fileName,
            String mimeType,
            long timestampMs,
            long maxBytes,
            boolean requireLegacyStoragePermission,
            boolean resolveUniqueOnLegacy,
            StreamCopier customCopier,
            String logTag
    ) throws IOException {
        if (requireLegacyStoragePermission
                && context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            logWarn(logTag, "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
            return false;
        }
        File dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File targetDir = new File(dcim, dcimSubfolder);
        if (!targetDir.exists() && !targetDir.mkdirs() && !targetDir.isDirectory()) {
            return false;
        }
        File partFile = new File(
                targetDir,
                fileName + ".part." + Thread.currentThread().getId() + "." + PART_SEQ.incrementAndGet()
        );
        boolean committed = false;
        try {
            boolean copied;
            try (FileOutputStream fos = new FileOutputStream(partFile, false)) {
                copied = customCopier != null
                        ? customCopier.copy(fos)
                        : copyBoundedNonEmpty(in, fos, maxBytes, false);
                fos.flush();
                fos.getFD().sync();
            }
            if (!copied) {
                return false;
            }
            File finalFile;
            synchronized (LEGACY_FILE_LOCK) {
                finalFile = resolveUniqueOnLegacy
                        ? resolveUniqueFile(targetDir, fileName)
                        : new File(targetDir, fileName);
                if (!partFile.renameTo(finalFile)) {
                    if (finalFile.exists() && !finalFile.delete()) {
                        return false;
                    }
                    if (!partFile.renameTo(finalFile)) {
                        return false;
                    }
                }
            }
            committed = true;
            if (timestampMs > 0L) {
                //noinspection ResultOfMethodCallIgnored
                finalFile.setLastModified(timestampMs);
            }
            MediaScannerConnection.scanFile(
                    context,
                    new String[]{finalFile.getAbsolutePath()},
                    new String[]{mimeType},
                    null
            );
            return true;
        } finally {
            if (!committed && partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        }
    }

    static boolean copyBoundedNonEmpty(
            InputStream in,
            OutputStream out,
            long maxBytes,
            boolean throwOnOverflow
    ) throws IOException {
        byte[] buf = new byte[IO_BUFFER_BYTES];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) >= 0) {
            if (n > 0) {
                total += n;
                if (maxBytes > 0L && total > maxBytes) {
                    if (throwOnOverflow) {
                        throw new IOException("Media exceeded " + maxBytes + " byte safety limit");
                    }
                    return false;
                }
                out.write(buf, 0, n);
            }
        }
        if (total <= 0L) {
            if (throwOnOverflow) {
                throw new IOException("Media stream was empty (0 bytes)");
            }
            return false;
        }
        return true;
    }

    private static File resolveUniqueFile(File dir, String desiredName) {
        File candidate = new File(dir, desiredName);
        if (!candidate.exists()) {
            return candidate;
        }
        int dot = desiredName.lastIndexOf('.');
        String stem = dot > 0 ? desiredName.substring(0, dot) : desiredName;
        String ext = dot > 0 ? desiredName.substring(dot) : "";
        for (int n = 1; n <= 999; n++) {
            File alt = new File(dir, stem + "_" + n + ext);
            if (!alt.exists()) {
                return alt;
            }
        }
        return candidate;
    }

    private static void logWarn(String tag, String msg) {
        if (tag == null || tag.isEmpty()) {
            return;
        }
        try {
            LocketPatchesLogger.warn(tag, msg);
        } catch (RuntimeException ignored) {
        }
    }
}

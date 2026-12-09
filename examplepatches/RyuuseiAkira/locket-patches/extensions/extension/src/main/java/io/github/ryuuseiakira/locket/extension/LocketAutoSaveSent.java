// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketAutoSaveSent.java
// Java / Android API 26+ / Automatic MediaStore gallery backup for sent photo & video Moments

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
import android.os.SystemClock;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Automatically saves a clean full-quality copy of every photo and/or video Moment you send
 * directly to {@code DCIM/Locket} (API 29+ via {@link MediaStore}) when
 * {@link LocketPatchFeature#AUTO_SAVE_SENT_MOMENTS} is active.
 *
 * <p>Hooked at {@code ReactNativeFirebaseStorageModule.putFile(...)} so discarded camera retakes
 * never clutter the gallery, and profile/group avatar uploads are automatically skipped.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketAutoSaveSent {

    public static final String SCOPE_ALL = "all";
    public static final String SCOPE_PHOTOS = "photos";
    public static final String SCOPE_VIDEOS = "videos";

    private static final int MAX_DEDUP_KEYS = 64;
    private static final long MAX_SNAPSHOT_BYTES = 256L * 1024L * 1024L;
    private static final long VIDEO_THUMB_SUPPRESS_WINDOW_MS = 4_000L;
    private static final Object DEDUP_LOCK = new Object();
    private static final LinkedHashSet<String> SAVED_KEYS = new LinkedHashSet<>();
    private static final Set<String> IN_FLIGHT_KEYS = new HashSet<>();
    private static volatile long lastVideoSentAtUptimeMs;
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "locket-autosave-sent");
        t.setDaemon(true);
        return t;
    });

    private LocketAutoSaveSent() {
    }

    /** Invoked at entry of {@code ReactNativeFirebaseStorageModule.putFile(...)}. */
    public static void onPutFile(String appName, String storageUrl, String localPath) {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.AUTO_SAVE_SENT_MOMENTS)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.AUTO_SAVE_SENT_MOMENTS)) {
            return;
        }
        if (localPath == null || localPath.trim().isEmpty()) {
            return;
        }
        if (!isMomentStorageTarget(storageUrl)) {
            return;
        }
        final String trimmedPath = localPath.trim();
        final boolean video = isVideoUpload(storageUrl, trimmedPath);
        final long nowUptime = safeUptimeMillis();
        if (video) {
            lastVideoSentAtUptimeMs = nowUptime;
        }
        final String scope = normalizeScope(
                LocketPatchesSettings.getOptionString(LocketPatchOption.AUTO_SAVE_SENT_SCOPE));
        if (!shouldSaveForScope(scope, video)) {
            return;
        }
        if (!video && SCOPE_ALL.equals(scope)) {
            long lastVid = lastVideoSentAtUptimeMs;
            if (lastVid > 0L
                    && (nowUptime - lastVid) >= 0L
                    && (nowUptime - lastVid) <= VIDEO_THUMB_SUPPRESS_WINDOW_MS) {
                LocketPatchesLogger.debug("AutoSave", "Skipped redundant video poster thumbnail upload");
                return;
            }
        }
        final Context context = LocketLifecycle.getAppContext();
        if (context == null) {
            return;
        }

        final File localFile = resolveLocalFile(trimmedPath);
        if (localFile != null && !localFile.isFile()) {
            return;
        }
        final long size = localFile != null ? localFile.length() : -1L;
        if (size == 0L) {
            return;
        }
        final String dedupKey = trimmedPath + "#" + size;
        synchronized (DEDUP_LOCK) {
            if (SAVED_KEYS.contains(dedupKey) || IN_FLIGHT_KEYS.contains(dedupKey)) {
                return;
            }
            IN_FLIGHT_KEYS.add(dedupKey);
        }

        File snapshotFile = null;
        if (localFile != null) {
            try {
                snapshotFile = snapshotToTempFile(context, localFile, null);
            } catch (IOException ex) {
                synchronized (DEDUP_LOCK) {
                    IN_FLIGHT_KEYS.remove(dedupKey);
                }
                LocketPatchesLogger.warn("AutoSave", "Failed snapshotting sent moment file: " + ex.getMessage());
                return;
            }
        } else if (trimmedPath.startsWith("content://")) {
            try {
                snapshotFile = snapshotToTempFile(context, null, trimmedPath);
            } catch (IOException ex) {
                LocketPatchesLogger.debug("AutoSave", "Content URI sync snapshot skipped: " + ex.getMessage());
            }
        }

        final String targetUrl = storageUrl;
        final File tempSnapshot = snapshotFile;
        try {
            IO_EXECUTOR.execute(() -> saveToGallery(
                    context, targetUrl, trimmedPath, localFile, tempSnapshot, dedupKey, video
            ));
        } catch (RuntimeException ex) {
            deleteQuietly(tempSnapshot);
            synchronized (DEDUP_LOCK) {
                IN_FLIGHT_KEYS.remove(dedupKey);
            }
        }
    }

    /** Pure-JVM scope normalizer (unit-tested). */
    public static String normalizeScope(String raw) {
        if (raw == null) {
            return SCOPE_ALL;
        }
        String norm = raw.trim().toLowerCase(Locale.US);
        if (SCOPE_PHOTOS.equals(norm) || SCOPE_VIDEOS.equals(norm)) {
            return norm;
        }
        return SCOPE_ALL;
    }

    /** Pure-JVM scope filter (unit-tested). */
    public static boolean shouldSaveForScope(String scope, boolean isVideo) {
        String norm = normalizeScope(scope);
        if (SCOPE_PHOTOS.equals(norm)) {
            return !isVideo;
        }
        if (SCOPE_VIDEOS.equals(norm)) {
            return isVideo;
        }
        return true;
    }

    /**
     * Pure-JVM classifier returning {@code true} for Moment photo/video uploads while excluding
     * profile pictures, group icons, crash reports, and debug logs without matching random UIDs.
     */
    public static boolean isMomentStorageTarget(String storageUrl) {
        if (storageUrl == null || storageUrl.trim().isEmpty()) {
            return true;
        }
        String lower = storageUrl.trim().toLowerCase(Locale.US).replace("%2f", "/");
        if (!lower.startsWith("/")) {
            lower = "/" + lower;
        }
        if (!lower.endsWith("/")) {
            lower = lower + "/";
        }
        if (lower.contains("/logs/")
                || lower.contains("/log/")
                || lower.contains("crash")
                || lower.contains("/debug/")
                || lower.contains("profile")
                || lower.contains("avatar")
                || lower.contains("group_icon")
                || lower.contains("group_image")) {
            return false;
        }
        return true;
    }

    /**
     * Pure-JVM video detector inspecting {@code localPath}'s file extension strictly (ignoring
     * {@code storageUrl} path segments so {@code .jpg}/{@code .webp} video poster thumbnails
     * uploaded under {@code /videos/} are never misclassified as {@code .mp4}).
     */
    public static boolean isVideoUpload(String storageUrl, String localPath) {
        String clean = stripQueryAndFragment(localPath);
        if (clean.isEmpty()) {
            return false;
        }
        String lower = clean.toLowerCase(Locale.US);
        return lower.endsWith(".mp4")
                || lower.endsWith(".mov")
                || lower.endsWith(".mkv")
                || lower.endsWith(".webm")
                || lower.endsWith(".m4v");
    }

    private static String stripQueryAndFragment(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        int q = s.indexOf('?');
        if (q >= 0) {
            s = s.substring(0, q);
        }
        int h = s.indexOf('#');
        if (h >= 0) {
            s = s.substring(0, h);
        }
        return s;
    }

    private static void saveToGallery(
            Context context,
            String storageUrl,
            String localPath,
            File localFile,
            File snapshotFile,
            String dedupKey,
            boolean video
    ) {
        boolean copied = false;
        try {
            String ext = inferExtension(storageUrl, localPath, video);
            String mime = inferMimeType(ext, video);
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
            String displayName = "Locket_Sent_" + stamp + "." + ext;

            try (InputStream in = snapshotFile != null && snapshotFile.isFile()
                    ? new FileInputStream(snapshotFile)
                    : openSourceStream(context, localFile, localPath)) {
                if (in == null) {
                    return;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    copied = saveViaMediaStoreApi29(context, in, displayName, mime, video);
                } else {
                    copied = saveViaLegacyDcimDir(context, in, displayName, mime);
                }
            }

            if (copied) {
                synchronized (DEDUP_LOCK) {
                    if (SAVED_KEYS.size() >= MAX_DEDUP_KEYS) {
                        String oldest = SAVED_KEYS.iterator().next();
                        SAVED_KEYS.remove(oldest);
                    }
                    SAVED_KEYS.add(dedupKey);
                }
                LocketPatchesLogger.info("AutoSave", "Saved sent moment -> DCIM/Locket/" + displayName);
            }
        } catch (Exception ex) {
            LocketPatchesLogger.warn("AutoSave", "Failed saving sent moment: " + ex.getMessage());
        } finally {
            deleteQuietly(snapshotFile);
            synchronized (DEDUP_LOCK) {
                IN_FLIGHT_KEYS.remove(dedupKey);
            }
        }
    }

    private static boolean saveViaMediaStoreApi29(
            Context context,
            InputStream in,
            String displayName,
            String mime,
            boolean video
    ) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = video
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        long nowSec = System.currentTimeMillis() / 1000L;
        values.put(MediaStore.MediaColumns.DATE_ADDED, nowSec);
        values.put(MediaStore.MediaColumns.DATE_MODIFIED, nowSec);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/Locket");
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        }

        Uri destUri = resolver.insert(collection, values);
        if (destUri == null) {
            LocketPatchesLogger.warn("AutoSave", "MediaStore insert returned null for " + displayName);
            return false;
        }

        boolean committed = false;
        try {
            long total = 0L;
            try (OutputStream out = resolver.openOutputStream(destUri)) {
                if (out == null) {
                    return false;
                }
                byte[] buf = new byte[16384];
                int read;
                while ((read = in.read(buf)) != -1) {
                    if (read > 0) {
                        out.write(buf, 0, read);
                        total += read;
                    }
                }
                out.flush();
            }
            if (total <= 0L) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(destUri, done, null, null);
            }
            committed = true;
            return true;
        } finally {
            if (!committed) {
                try {
                    resolver.delete(destUri, null, null);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean saveViaLegacyDcimDir(
            Context context,
            InputStream in,
            String displayName,
            String mime
    ) throws IOException {
        if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            LocketPatchesLogger.warn("AutoSave",
                    "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
            return false;
        }
        File dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File dir = new File(dcim, "Locket");
        if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) {
            return false;
        }
        File outFile = new File(dir, displayName);
        File partFile = new File(dir, displayName + ".part");
        boolean committed = false;
        try {
            long total = 0L;
            try (FileOutputStream fos = new FileOutputStream(partFile, false)) {
                byte[] buf = new byte[16384];
                int read;
                while ((read = in.read(buf)) != -1) {
                    if (read > 0) {
                        fos.write(buf, 0, read);
                        total += read;
                    }
                }
                fos.flush();
                fos.getFD().sync();
            }
            if (total <= 0L) {
                return false;
            }
            if (!partFile.renameTo(outFile)) {
                if (outFile.exists() && !outFile.delete()) {
                    return false;
                }
                if (!partFile.renameTo(outFile)) {
                    return false;
                }
            }
            committed = true;
            MediaScannerConnection.scanFile(
                    context,
                    new String[]{outFile.getAbsolutePath()},
                    new String[]{mime},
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

    private static long safeUptimeMillis() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    private static File snapshotToTempFile(Context context, File localFile, String contentUri) throws IOException {
        File cacheDir = context.getCacheDir();
        if (cacheDir == null) {
            throw new IOException("Cache directory unavailable");
        }
        File temp = File.createTempFile("locket_autosave_", ".tmp", cacheDir);
        boolean ok = false;
        try (InputStream in = localFile != null
                ? new FileInputStream(localFile)
                : context.getContentResolver().openInputStream(Uri.parse(contentUri));
             FileOutputStream out = new FileOutputStream(temp, false)) {
            if (in == null) {
                throw new IOException("Unable to open source stream");
            }
            byte[] buf = new byte[32768];
            int read;
            long total = 0L;
            while ((read = in.read(buf)) != -1) {
                if (read > 0) {
                    total += read;
                    if (total > MAX_SNAPSHOT_BYTES) {
                        throw new IOException("Sent moment exceeded 256 MiB safety cap");
                    }
                    out.write(buf, 0, read);
                }
            }
            out.flush();
            if (total <= 0L) {
                throw new IOException("Empty source file");
            }
            ok = true;
            return temp;
        } finally {
            if (!ok) {
                deleteQuietly(temp);
            }
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static void closeQuietly(InputStream in) {
        if (in != null) {
            try {
                in.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static File resolveLocalFile(String localPath) {
        if (localPath.startsWith("file://")) {
            Uri uri = Uri.parse(localPath);
            String path = uri.getPath();
            return path != null ? new File(path) : null;
        }
        if (localPath.startsWith("content://")) {
            return null;
        }
        return new File(localPath);
    }

    private static InputStream openSourceStream(Context context, File localFile, String localPath) throws IOException {
        if (localFile != null && localFile.isFile()) {
            return new FileInputStream(localFile);
        }
        if (localPath.startsWith("content://") || localPath.startsWith("file://")) {
            return context.getContentResolver().openInputStream(Uri.parse(localPath));
        }
        return null;
    }

    private static String inferExtension(String storageUrl, String localPath, boolean video) {
        String cleanLocal = stripQueryAndFragment(localPath).toLowerCase(Locale.US);
        if (video) {
            if (cleanLocal.endsWith(".mov")) {
                return "mov";
            }
            if (cleanLocal.endsWith(".webm")) {
                return "webm";
            }
            if (cleanLocal.endsWith(".mkv")) {
                return "mkv";
            }
            return "mp4";
        }
        String lower = cleanLocal + " " + stripQueryAndFragment(storageUrl).toLowerCase(Locale.US);
        if (lower.contains(".png")) {
            return "png";
        }
        if (lower.contains(".webp")) {
            return "webp";
        }
        return "jpg";
    }

    private static String inferMimeType(String ext, boolean video) {
        if (video) {
            if ("mov".equals(ext)) {
                return "video/quicktime";
            }
            if ("webm".equals(ext)) {
                return "video/webm";
            }
            if ("mkv".equals(ext)) {
                return "video/x-matroska";
            }
            return "video/mp4";
        }
        if ("png".equals(ext)) {
            return "image/png";
        }
        if ("webp".equals(ext)) {
            return "image/webp";
        }
        return "image/jpeg";
    }
}

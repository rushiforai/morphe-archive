/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAutoSaveSent.java
// Java / Android API 26+ / Automatic MediaStore gallery backup for sent photo & video Moments

package app.zaxor.extension.locket;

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
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Automatically saves a clean full-quality copy of every photo and/or video Moment you send
 * directly to {@code DCIM/Locket} (API 29+ via {@link MediaStore}) when
 * {@link LocketPatchFeature#AUTO_SAVE_SENT_MOMENTS} is active.
 *
 * <p>Hooked at {@code ReactNativeFirebaseStorageModule.putFile(...)} so discarded camera retakes
 * never clutter the gallery, and profile/group avatar uploads are automatically skipped.
 */
@SuppressWarnings("unused")
public final class LocketAutoSaveSent {

    public static final String SCOPE_ALL = "all";
    public static final String SCOPE_PHOTOS = "photos";
    public static final String SCOPE_VIDEOS = "videos";

    private static final int MAX_DEDUP_KEYS = 64;
    private static final Object DEDUP_LOCK = new Object();
    private static final LinkedHashSet<String> SAVED_KEYS = new LinkedHashSet<>();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-autosave-sent");
        t.setDaemon(true);
        return t;
    });

    private LocketAutoSaveSent() {
    }

    /** Invoked at entry of {@code ReactNativeFirebaseStorageModule.putFile(...)}. */
    public static void onPutFile(String appName, String storageUrl, String localPath) {
        if (localPath == null || localPath.trim().isEmpty()) {
            return;
        }
        if (!isMomentStorageTarget(storageUrl)) {
            return;
        }
        final Context context = LocketPatchesSettings.getAppContext();
        // Record self-post date for Streak Guard regardless of whether Auto-Save Sent is enabled.
        if (context != null) {
            LocketStreakGuard.recordSelfPostNow(context);
            if (LocketWave14ApexEngine.isOnMeteredCellularForHdGuard(context)) {
                LocketPatchesLogger.info("Wave14WifiGuard", "Metered cellular detected during upload (" + storageUrl + ")");
            }
        }
        final boolean video = isVideoUpload(storageUrl, localPath);
        if (!video && !LocketPatchesSettings.isPaused()) {
            LocketPhotoProcessor.ensureSafeUploadPayloadFile(context, localPath);
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.AUTO_SAVE_SENT_MOMENTS)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.AUTO_SAVE_SENT_MOMENTS)) {
            return;
        }
        final String scope = normalizeScope(
                LocketPatchesSettings.getOptionString(LocketPatchOption.AUTO_SAVE_SENT_SCOPE));
        if (!shouldSaveForScope(scope, video)) {
            return;
        }
        if (context == null) {
            return;
        }

        final String trimmedPath = localPath.trim();
        final String targetUrl = storageUrl;
        IO_EXECUTOR.execute(() -> saveToGallery(context, targetUrl, trimmedPath, video));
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
     * profile pictures, group icons, rollcall metadata, and debug logs via path-segment checks
     * (so user UIDs containing {@code "log"} like {@code u_blog123} are never falsely excluded).
     */
    public static boolean isMomentStorageTarget(String storageUrl) {
        if (storageUrl == null || storageUrl.trim().isEmpty()) {
            return true;
        }
        String lower = storageUrl.toLowerCase(Locale.US);
        int q = lower.indexOf('?');
        if (q >= 0) {
            lower = lower.substring(0, q);
        }
        String[] segments = lower.split("/");
        for (String seg : segments) {
            if (seg.isEmpty()) {
                continue;
            }
            if (seg.contains("profile")
                    || seg.contains("avatar")
                    || seg.contains("group_icon")
                    || seg.contains("group_image")
                    || seg.equals("debug")
                    || seg.startsWith("debug_")
                    || seg.startsWith("debug-")
                    || seg.equals("log")
                    || seg.equals("logs")
                    || seg.startsWith("log_")
                    || seg.startsWith("log-")
                    || seg.endsWith(".log")
                    || seg.endsWith("_log.txt")) {
                return false;
            }
        }
        return true;
    }

    /** Pure-JVM video detector from storage URL or local file path/extension. */
    public static boolean isVideoUpload(String storageUrl, String localPath) {
        String combined = ((storageUrl == null ? "" : storageUrl) + " "
                + (localPath == null ? "" : localPath)).toLowerCase(Locale.US);
        return combined.contains(".mp4")
                || combined.contains(".mov")
                || combined.contains(".mkv")
                || combined.contains(".webm")
                || combined.contains("video");
    }

    private static void saveToGallery(Context context, String storageUrl, String localPath, boolean video) {
        try {
            File localFile = resolveLocalFile(localPath);
            long size = localFile != null && localFile.isFile() ? localFile.length() : -1L;
            if (size == 0L) {
                return;
            }
            String dedupKey = localPath + "#" + size;
            synchronized (DEDUP_LOCK) {
                if (SAVED_KEYS.contains(dedupKey)) {
                    return;
                }
            }

            String ext = inferExtension(storageUrl, localPath, video);
            String mime = inferMimeType(ext, video);
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
            String displayName = "Locket_Sent_" + stamp + "." + ext;

            boolean copied = false;
            if (Build.VERSION.SDK_INT < 29) {
                if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    LocketPatchesLogger.warn("AutoSave", "WRITE_EXTERNAL_STORAGE not granted on API < 29");
                    return;
                }
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
                if (!dir.exists() && !dir.mkdirs()) {
                    String fallbackDirName = video ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES;
                    dir = new File(Environment.getExternalStoragePublicDirectory(fallbackDirName), "Locket");
                    if (!dir.exists() && !dir.mkdirs()) {
                        return;
                    }
                }
                File dst = new File(dir, displayName);
                try (InputStream in = openSourceStream(context, localFile, localPath);
                     FileOutputStream out = new FileOutputStream(dst)) {
                    if (in != null) {
                        byte[] buf = new byte[16384];
                        int read;
                        while ((read = in.read(buf)) > 0) {
                            out.write(buf, 0, read);
                        }
                        out.flush();
                        copied = true;
                    }
                }
                if (copied) {
                    //noinspection ResultOfMethodCallIgnored
                    dst.setLastModified(System.currentTimeMillis());
                    MediaScannerConnection.scanFile(
                            context.getApplicationContext(),
                            new String[]{dst.getAbsolutePath()},
                            new String[]{mime},
                            null
                    );
                } else if (dst.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    dst.delete();
                }
            } else {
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
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/Locket");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);

                Uri destUri = resolver.insert(collection, values);
                if (destUri == null) {
                    // MediaStore.Video rejects Pictures/; use Movies/ for videos and Pictures/ for images.
                    String fallbackDir = video ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES;
                    values.put(MediaStore.MediaColumns.RELATIVE_PATH, fallbackDir + "/Locket");
                    destUri = resolver.insert(collection, values);
                }
                if (destUri == null) {
                    LocketPatchesLogger.warn("AutoSave", "MediaStore insert returned null for " + displayName);
                    return;
                }

                try (InputStream in = openSourceStream(context, localFile, localPath);
                     OutputStream out = resolver.openOutputStream(destUri)) {
                    if (in != null && out != null) {
                        byte[] buf = new byte[16384];
                        int read;
                        while ((read = in.read(buf)) > 0) {
                            out.write(buf, 0, read);
                        }
                        out.flush();
                        copied = true;
                    }
                } finally {
                    if (copied) {
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        resolver.update(destUri, done, null, null);
                    } else {
                        resolver.delete(destUri, null, null);
                    }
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
        if (video) {
            return "mp4";
        }
        String lower = ((localPath == null ? "" : localPath) + " "
                + (storageUrl == null ? "" : storageUrl)).toLowerCase(Locale.US);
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

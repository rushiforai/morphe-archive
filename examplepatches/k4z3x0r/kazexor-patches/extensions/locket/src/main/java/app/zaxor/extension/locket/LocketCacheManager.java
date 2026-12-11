/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCacheManager.java
// Java / Android API 26+ / Safe In-App Cache & Storage Inspector and Cleaner (never touches auth or prefs)

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Measures and safely clears Locket's transient cache directories (Glide image cache, video/Exo
 * cache, camera/ReactNative temporary files, and HTTP/WebView caches) while strictly preserving
 * {@code shared_prefs}, {@code databases}, Firebase auth tokens, and patch settings.
 */
@SuppressWarnings("unused")
public final class LocketCacheManager {

    public static final class CacheStats {
        public final long imageCacheBytes;
        public final long videoCacheBytes;
        public final long tempMediaBytes;
        public final long otherCacheBytes;
        public final int totalFiles;

        public CacheStats(
                long imageCacheBytes,
                long videoCacheBytes,
                long tempMediaBytes,
                long otherCacheBytes,
                int totalFiles
        ) {
            this.imageCacheBytes = imageCacheBytes;
            this.videoCacheBytes = videoCacheBytes;
            this.tempMediaBytes = tempMediaBytes;
            this.otherCacheBytes = otherCacheBytes;
            this.totalFiles = totalFiles;
        }

        public long totalBytes() {
            return imageCacheBytes + videoCacheBytes + tempMediaBytes + otherCacheBytes;
        }
    }

    private LocketCacheManager() {
    }

    /** Formats a byte size cleanly for UI display (e.g. {@code 42.6 MB}, {@code 812 KB}). */
    public static String formatBytes(long bytes) {
        if (bytes <= 0L) {
            return "0 KB";
        }
        if (bytes < 1024L * 1024L) {
            long kb = Math.max(1L, bytes / 1024L);
            return kb + " KB";
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    /** Classifies a cache entry name under {@code cacheDir} into image, video, temp, or other. */
    static String classifyCacheName(String name) {
        if (name == null) {
            return "other";
        }
        String lower = name.toLowerCase(Locale.US);
        // Check explicit file extensions first so e.g. "media_123.jpg" is classified as temp, not video.
        if (lower.endsWith(".jpg")
                || lower.endsWith(".jpeg")
                || lower.endsWith(".webp")
                || lower.endsWith(".png")) {
            return "temp";
        }
        if (lower.endsWith(".mp4")
                || lower.endsWith(".mov")
                || lower.endsWith(".m4v")
                || lower.endsWith(".webm")) {
            return "video";
        }
        if (lower.contains("image_manager_disk_cache")
                || lower.contains("glide")
                || lower.contains("fresco")
                || lower.contains("coil")
                || lower.contains("image_cache")) {
            return "image";
        }
        if (lower.contains("video")
                || lower.contains("exo")
                || lower.contains("media")) {
            return "video";
        }
        if (lower.contains("camera")
                || lower.contains("tmp")
                || lower.contains("temp")
                || lower.contains("manipulator")
                || lower.contains("nitro")
                || lower.contains("mrousavy")
                || lower.contains("vision")) {
            return "temp";
        }
        return "other";
    }

    /** Scans {@code cacheDir} and {@code externalCacheDir} safely on a background or caller thread. */
    public static CacheStats scan(Context context) {
        if (context == null) {
            return new CacheStats(0L, 0L, 0L, 0L, 0);
        }
        long[] totals = new long[5]; // [image, video, temp, other, fileCount]
        scanRoot(context.getCacheDir(), totals);
        scanRoot(context.getExternalCacheDir(), totals);
        return new CacheStats(totals[0], totals[1], totals[2], totals[3], (int) totals[4]);
    }

    /**
     * Clears selected safe cache categories inside {@code cacheDir} and {@code externalCacheDir}.
     * Never deletes diagnostic logs, symlinks outside cache roots, or anything outside Android cache dirs.
     *
     * @return total bytes reclaimed.
     */
    public static long clearCategory(Context context, String targetCategory) {
        if (context == null || targetCategory == null) {
            return 0L;
        }
        long beforeBytes = scan(context).totalBytes();
        boolean clearedGlide = false;
        if ("image".equals(targetCategory) || "all".equals(targetCategory)) {
            // Ask Glide to flush its own DiskLruCache journal cleanly so active loaders stay intact.
            clearedGlide = tryClearGlideDiskCache(context);
        }
        long freed = 0L;
        freed += clearRoot(context.getCacheDir(), targetCategory, clearedGlide);
        freed += clearRoot(context.getExternalCacheDir(), targetCategory, clearedGlide);
        if (clearedGlide) {
            long afterBytes = scan(context).totalBytes();
            freed = Math.max(freed, Math.max(0L, beforeBytes - afterBytes));
        }
        LocketPatchesLogger.info("Cache", "Cleared category=" + targetCategory + " freed=" + formatBytes(freed));
        return freed;
    }

    private static boolean tryClearGlideDiskCache(Context context) {
        try {
            Context app = context.getApplicationContext();
            Context target = app != null ? app : context;
            Class<?> glideClass = AuroraReflectCache.findClass("com.bumptech.glide.Glide");
            if (glideClass == null) {
                return false;
            }
            Method getMethod = AuroraReflectCache.findPublicMethod(glideClass, "get", Context.class);
            if (getMethod == null) {
                return false;
            }
            Object glide = getMethod.invoke(null, target);
            if (glide != null) {
                Method clearDisk = AuroraReflectCache.findPublicMethod(glideClass, "clearDiskCache");
                if (clearDisk != null) {
                    clearDisk.invoke(glide);
                    return true;
                }
            }
        } catch (Throwable ignored) {
            // Glide unavailable or renamed; fall back to direct cache deletion.
        }
        return false;
    }

    private static void scanRoot(File root, long[] totals) {
        if (root == null || !root.isDirectory()) {
            return;
        }
        Path rootRealPath = resolveRealRootPath(root);
        if (rootRealPath == null) {
            return;
        }
        File[] children = root.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (isProtectedCacheChild(child.getName()) || isUnsafePath(child, rootRealPath)) {
                continue;
            }
            long[] sizeAndCount = measureRecursive(child, rootRealPath, 0);
            String cat = classifyCacheName(child.getName());
            if ("image".equals(cat)) {
                totals[0] += sizeAndCount[0];
            } else if ("video".equals(cat)) {
                totals[1] += sizeAndCount[0];
            } else if ("temp".equals(cat)) {
                totals[2] += sizeAndCount[0];
            } else {
                totals[3] += sizeAndCount[0];
            }
            totals[4] += sizeAndCount[1];
        }
    }

    private static long clearRoot(File root, String targetCategory, boolean skipGlideDir) {
        if (root == null || !root.isDirectory()) {
            return 0L;
        }
        Path rootRealPath = resolveRealRootPath(root);
        if (rootRealPath == null) {
            return 0L;
        }
        File[] children = root.listFiles();
        if (children == null) {
            return 0L;
        }
        long freed = 0L;
        boolean clearAll = "all".equals(targetCategory);
        for (File child : children) {
            String name = child.getName();
            if (isProtectedCacheChild(name) || isUnsafePath(child, rootRealPath)) {
                continue;
            }
            if (skipGlideDir && name.toLowerCase(Locale.US).contains("image_manager_disk_cache")) {
                // Already cleared safely via Glide.clearDiskCache() without breaking DiskLruCache journal.
                continue;
            }
            if (clearAll || targetCategory.equals(classifyCacheName(name))) {
                freed += deleteRecursive(child, rootRealPath, 0);
            }
        }
        return freed;
    }

    /** Protects diagnostic log exports and active code_cache/WebView lockfiles. */
    private static boolean isProtectedCacheChild(String name) {
        if (name == null) {
            return true;
        }
        String lower = name.toLowerCase(Locale.US);
        return lower.startsWith("locket_patches")
                || lower.equals("webview")
                || lower.equals("org.chromium.android_webview");
    }

    private static Path resolveRealRootPath(File root) {
        try {
            return root.toPath().toRealPath();
        } catch (IOException ex) {
            return null;
        }
    }

    private static boolean isUnsafePath(File file, Path rootRealPath) {
        if (file == null || rootRealPath == null) {
            return true;
        }
        try {
            Path path = file.toPath();
            if (Files.isSymbolicLink(path)) {
                return true;
            }
            Path realPath = path.toRealPath();
            return realPath.equals(rootRealPath) || !realPath.startsWith(rootRealPath);
        } catch (Throwable ex) {
            return true;
        }
    }

    private static long[] measureRecursive(File file, Path rootRealPath, int depth) {
        if (file == null || depth > 12 || isUnsafePath(file, rootRealPath)) {
            return new long[]{0L, 0L};
        }
        if (file.isFile()) {
            return new long[]{Math.max(0L, file.length()), 1L};
        }
        if (!file.isDirectory()) {
            return new long[]{0L, 0L};
        }
        File[] kids = file.listFiles();
        if (kids == null) {
            return new long[]{0L, 0L};
        }
        long bytes = 0L;
        long count = 0L;
        for (File k : kids) {
            long[] sub = measureRecursive(k, rootRealPath, depth + 1);
            bytes += sub[0];
            count += sub[1];
        }
        return new long[]{bytes, count};
    }

    private static long deleteRecursive(File file, Path rootRealPath, int depth) {
        if (file == null || depth > 12 || isUnsafePath(file, rootRealPath)) {
            return 0L;
        }
        long freed = 0L;
        if (file.isDirectory()) {
            File[] kids = file.listFiles();
            if (kids != null) {
                for (File k : kids) {
                    freed += deleteRecursive(k, rootRealPath, depth + 1);
                }
            }
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            return freed;
        }
        if (file.isFile()) {
            long len = Math.max(0L, file.length());
            if (file.delete()) {
                return len;
            }
        }
        return 0L;
    }
}

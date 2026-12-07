// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCacheManager.java
// Java / Android API 26+ / Safe In-App Cache & Storage Inspector and Cleaner (never touches auth or prefs)

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.Locale;

/**
 * Measures and safely clears Locket's transient cache directories (Glide image cache, video/Exo
 * cache, camera/ReactNative temporary files, and HTTP/WebView caches) while strictly preserving
 * {@code shared_prefs}, {@code databases}, Firebase auth tokens, and patch settings.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketCacheManager {

    private static final long RECENT_TEMP_PROTECTION_MS = 60_000L;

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
    public static String classifyCacheName(String name) {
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
            Class<?> glideClass = Class.forName("com.bumptech.glide.Glide");
            Method getMethod = glideClass.getMethod("get", Context.class);
            Object glide = getMethod.invoke(null, target);
            if (glide != null) {
                Method clearDisk = glideClass.getMethod("clearDiskCache");
                clearDisk.invoke(glide);
                return true;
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
        String rootCanonical = resolveCanonicalPrefix(root);
        if (rootCanonical == null) {
            return;
        }
        File[] children = root.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (isProtectedCacheChild(child.getName()) || isUnsafePath(child, rootCanonical)) {
                continue;
            }
            long[] sizeAndCount = measureRecursive(child, rootCanonical, 0);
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

    private static long clearRoot(File root, String targetCategory, boolean clearedGlide) {
        if (root == null || !root.isDirectory()) {
            return 0L;
        }
        String rootCanonical = resolveCanonicalPrefix(root);
        if (rootCanonical == null) {
            return 0L;
        }
        File[] children = root.listFiles();
        if (children == null) {
            return 0L;
        }
        long freed = 0L;
        long nowMs = System.currentTimeMillis();
        boolean clearAll = "all".equals(targetCategory);
        for (File child : children) {
            String name = child.getName();
            if (isProtectedCacheChild(name) || isUnsafePath(child, rootCanonical)) {
                continue;
            }
            boolean isGlideDiskCache = name.toLowerCase(Locale.US).contains("image_manager_disk_cache");
            if (clearedGlide && isGlideDiskCache) {
                // Already cleared safely via Glide.clearDiskCache() without breaking DiskLruCache journal.
                continue;
            }
            String childCategory = classifyCacheName(name);
            if (clearAll || targetCategory.equals(childCategory)) {
                boolean protectGlideJournal = !clearedGlide && isGlideDiskCache;
                freed += deleteRecursive(child, rootCanonical, 0, childCategory, protectGlideJournal, nowMs);
            }
        }
        return freed;
    }

    /** Protects diagnostic log exports and active code_cache/WebView lockfiles. */
    static boolean isProtectedCacheChild(String name) {
        if (name == null) {
            return true;
        }
        String lower = name.toLowerCase(Locale.US);
        return lower.startsWith("locket_patches")
                || lower.equals("webview")
                || lower.equals("org.chromium.android_webview");
    }

    static String resolveCanonicalPrefix(File root) {
        try {
            String canonical = root.getCanonicalPath();
            return canonical.endsWith(File.separator) ? canonical : (canonical + File.separator);
        } catch (IOException ex) {
            return null;
        }
    }

    static boolean isUnsafePath(File file, String rootCanonicalPrefix) {
        if (file == null || rootCanonicalPrefix == null) {
            return true;
        }
        try {
            if (Files.isSymbolicLink(file.toPath())) {
                return true;
            }
            String canonical = file.getCanonicalPath();
            return !canonical.startsWith(rootCanonicalPrefix);
        } catch (Throwable ex) {
            return true;
        }
    }

    private static long[] measureRecursive(File file, String rootCanonicalPrefix, int depth) {
        if (file == null || depth > 12 || isUnsafePath(file, rootCanonicalPrefix)) {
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
            long[] sub = measureRecursive(k, rootCanonicalPrefix, depth + 1);
            bytes += sub[0];
            count += sub[1];
        }
        return new long[]{bytes, count};
    }

    private static long deleteRecursive(
            File file,
            String rootCanonicalPrefix,
            int depth,
            String category,
            boolean protectGlideJournal,
            long nowMs
    ) {
        if (file == null || depth > 12 || isUnsafePath(file, rootCanonicalPrefix)) {
            return 0L;
        }
        long freed = 0L;
        if (file.isDirectory()) {
            boolean subProtectJournal = protectGlideJournal
                    || file.getName().toLowerCase(Locale.US).contains("image_manager_disk_cache");
            File[] kids = file.listFiles();
            if (kids != null) {
                for (File k : kids) {
                    String subCategory = "temp".equals(category) ? "temp" : category;
                    freed += deleteRecursive(k, rootCanonicalPrefix, depth + 1, subCategory, subProtectJournal, nowMs);
                }
            }
            if (!protectGlideJournal) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
            return freed;
        }
        if (file.isFile()) {
            String fileName = file.getName();
            if (protectGlideJournal) {
                String lower = fileName.toLowerCase(Locale.US);
                if ("journal".equals(lower) || "journal.tmp".equals(lower) || "journal.bkp".equals(lower)) {
                    return 0L;
                }
            }
            if ("temp".equals(category) || "temp".equals(classifyCacheName(fileName))) {
                long lastMod = file.lastModified();
                if (lastMod > 0L && (nowMs - lastMod) < RECENT_TEMP_PROTECTION_MS) {
                    return 0L;
                }
            }
            long len = Math.max(0L, file.length());
            if (file.delete()) {
                return len;
            }
        }
        return 0L;
    }
}

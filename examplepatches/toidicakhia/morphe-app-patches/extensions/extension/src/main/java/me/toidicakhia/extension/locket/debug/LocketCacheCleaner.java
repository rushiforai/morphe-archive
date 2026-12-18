package me.toidicakhia.extension.locket.debug;

import android.content.Context;

import java.io.File;

/**
 * Computes and cleans Locket's thumbnail and media caches without touching
 * user preferences, databases, or authentication state.
 */
@SuppressWarnings("unused")
public final class LocketCacheCleaner {
    private static final String[] CACHE_SUBDIRS = {
            "image_cache", "coil_cache", "glide_cache", "image_manager_disk_cache", "video-cache"
    };

    private LocketCacheCleaner() {
    }

    public static long getCacheSizeBytes(Context context) {
        if (context == null) return 0L;
        long total = 0L;
        total += dirSize(context.getCacheDir());
        total += dirSize(context.getExternalCacheDir());
        File filesDir = context.getFilesDir();
        if (filesDir != null) {
            for (String sub : CACHE_SUBDIRS) {
                total += dirSize(new File(filesDir, sub));
            }
        }
        return total;
    }

    public static long cleanAll(Context context) {
        if (context == null) return 0L;
        long before = getCacheSizeBytes(context);
        deleteChildren(context.getCacheDir());
        deleteChildren(context.getExternalCacheDir());
        File filesDir = context.getFilesDir();
        if (filesDir != null) {
            for (String sub : CACHE_SUBDIRS) {
                deleteRecursively(new File(filesDir, sub));
            }
        }
        long after = getCacheSizeBytes(context);
        return Math.max(0L, before - after);
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private static long dirSize(File dir) {
        if (dir == null || !dir.exists()) return 0L;
        if (dir.isFile()) return dir.length();
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        long sum = 0L;
        for (File child : children) {
            sum += dirSize(child);
        }
        return sum;
    }

    private static void deleteChildren(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            deleteRecursively(child);
        }
    }

    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}

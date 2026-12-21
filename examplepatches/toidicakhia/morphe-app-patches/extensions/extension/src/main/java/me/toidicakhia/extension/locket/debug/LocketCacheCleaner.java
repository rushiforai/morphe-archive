package me.toidicakhia.extension.locket.debug;

import android.content.Context;
import java.io.File;

/**
 * Computes and cleans Locket's thumbnail and media caches without touching
 * user preferences, databases, or authentication state.
 */
@SuppressWarnings("unused")
public final class LocketCacheCleaner {
    private LocketCacheCleaner() {}

    public static long getCacheSizeBytes(Context context) {
        if (context == null) return 0L;
        return LocketStorageCleaner.measureUsage(context).appCacheBytes;
    }

    public static long cleanAll(Context context) {
        if (context == null) return 0L;
        return LocketStorageCleaner.pruneAppCache(context);
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    public static long dirSize(File dir) {
        return dirSize(dir, 0);
    }

    private static long dirSize(File dir, int depth) {
        if (dir == null
                || depth > LocketStorageCleaner.MAX_SCAN_DEPTH
                || LocketStorageCleaner.isSymlink(dir)
                || !dir.exists()) {
            return 0L;
        }
        if (dir.isFile()) return dir.length();
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        long sum = 0L;
        for (File child : children) {
            sum += dirSize(child, depth + 1);
        }
        return sum;
    }

    public static void deleteChildren(File dir) {
        if (dir == null || !dir.isDirectory() || LocketStorageCleaner.isSymlink(dir)) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            deleteRecursively(child, 0);
        }
    }

    private static void deleteRecursively(File file, int depth) {
        if (file == null
                || depth > LocketStorageCleaner.MAX_SCAN_DEPTH
                || LocketStorageCleaner.isSymlink(file)
                || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child, depth + 1);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}

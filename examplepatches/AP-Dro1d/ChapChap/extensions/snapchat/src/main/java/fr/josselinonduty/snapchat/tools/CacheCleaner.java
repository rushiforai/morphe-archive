package fr.josselinonduty.snapchat.tools;

import android.content.Context;

import java.io.File;
import java.util.Locale;

/**
 * On-demand cache cleaner for Snapchat's own cache folders. Keeps the Fake Traveler offline map
 * tiles (cacheDir/traveller_tiles) and never touches saved SnapVault exports in shared storage.
 */
public final class CacheCleaner {
    private static final int MAX_DEPTH = 8;
    private static final int MAX_FILES = 20000;

    private CacheCleaner() {}

    public static long cacheSize(Context context) {
        if (context == null) return 0L;
        final long[] total = {0L};
        final int[] count = {0};
        for (File root : roots(context)) measure(root, 0, total, count);
        return total[0];
    }

    public static long clear(Context context) {
        if (context == null) return 0L;
        final long[] freed = {0L};
        final int[] count = {0};
        for (File root : roots(context)) deleteChildren(root, 0, freed, count);
        return freed[0];
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }

    private static File[] roots(Context context) {
        return new File[]{context.getCacheDir(), context.getExternalCacheDir()};
    }

    private static boolean keep(File file) {
        return file != null && "traveller_tiles".equals(file.getName());
    }

    private static void measure(File file, int depth, long[] total, int[] count) {
        if (file == null || depth > MAX_DEPTH || keep(file) || count[0] > MAX_FILES) return;
        if (file.isDirectory()) {
            File[] list = list(file);
            for (File child : list) measure(child, depth + 1, total, count);
        } else if (file.isFile()) {
            count[0]++;
            total[0] += file.length();
        }
    }

    private static void deleteChildren(File dir, int depth, long[] freed, int[] count) {
        if (dir == null || depth > MAX_DEPTH || keep(dir) || count[0] > MAX_FILES) return;
        File[] list = list(dir);
        for (File child : list) {
            if (keep(child)) continue;
            if (child.isDirectory()) {
                deleteChildren(child, depth + 1, freed, count);
                if (count[0] <= MAX_FILES) {
                    //noinspection ResultOfMethodCallIgnored
                    child.delete();
                }
            } else if (child.isFile()) {
                count[0]++;
                long size = child.length();
                if (child.delete()) freed[0] += size;
            }
        }
    }

    private static File[] list(File dir) {
        try {
            File[] list = dir.listFiles();
            if (list != null) return list;
        } catch (Throwable ignored) {
        }
        return new File[0];
    }
}

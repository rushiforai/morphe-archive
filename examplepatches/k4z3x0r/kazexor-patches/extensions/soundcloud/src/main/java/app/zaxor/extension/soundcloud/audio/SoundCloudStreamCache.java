// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudStreamCache.java
// Java / Android API 26+ / ExoPlayer stream cache sizing (up to 20 GB), auto-pruning & safe storage fallback
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.content.Context;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudStreamCache {

    private static final String TRASH_DIR = "exocache-trash";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;
    private static final long MIN_CACHE_BYTES = 120L * 1024 * 1024;
    private static final long FREE_RESERVE_BYTES = 1024L * 1024 * 1024; // Keep >= 1 GiB free
    private static volatile boolean opened;

    private SoundCloudStreamCache() {
    }

    public static boolean hasCustomSize() {
        return SoundCloudSettings.isActive("stream_cache_control")
                && SoundCloudSettings.getStreamCacheBytes() > 0;
    }

    public static long customSize() {
        long chosen = SoundCloudSettings.getStreamCacheBytes();
        if (chosen <= 0) return chosen;
        try {
            File dir = cacheDirectory();
            File parent = dir == null ? null : (dir.isDirectory() ? dir : dir.getParentFile());
            if (parent == null || !parent.exists()) return chosen;
            long usable = parent.getUsableSpace();
            long limit = limitBySpace(usable, 0L);
            return Math.min(chosen, limit);
        } catch (Throwable t) {
            SoundCloudLogger.warn("StreamCache.customSize failed", t);
            return chosen;
        }
    }

    public static long limitBySpace(long freeBytes, long usedBytes) {
        if (freeBytes < 0) return MIN_CACHE_BYTES;
        long available = freeBytes + Math.max(0L, usedBytes);
        return Math.max(MIN_CACHE_BYTES, available - FREE_RESERVE_BYTES);
    }

    /** Safe replacement for Context.getExternalFilesDir when OEM storage returns an unwritable path. */
    public static File safeExternalFilesDir(Context context, String type) {
        if (context == null) return null;
        try {
            File dir = context.getExternalFilesDir(type);
            if (isWritableDir(dir)) return dir;
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static File[] safeExternalFilesDirs(Context context, String type) {
        if (context == null) return new File[0];
        try {
            File[] dirs = context.getExternalFilesDirs(type);
            if (dirs == null) return new File[0];
            List<File> ok = new ArrayList<>(dirs.length);
            for (File d : dirs) {
                if (isWritableDir(d)) ok.add(d);
            }
            return ok.toArray(new File[0]);
        } catch (Throwable ignored) {
            return new File[0];
        }
    }

    private static boolean isWritableDir(File dir) {
        if (dir == null) return false;
        if (!dir.exists() && !dir.mkdirs()) return false;
        return dir.isDirectory() && dir.canWrite();
    }

    /** Injection point before ExoStreamingCache opens SimpleCache. */
    public static void beforeOpen(File directory) {
        if (opened) return;
        opened = true;
        if (!SoundCloudSettings.isActive("stream_cache_control")) return;
        try {
            boolean clear = SoundCloudSettings.getBoolean(SoundCloudSettings.KEY_STREAM_CACHE_CLEAR, false);
            int keepDays = SoundCloudSettings.getStreamCacheDays();
            if (directory != null && directory.isDirectory()) {
                File trash = directory.getParentFile() == null ? null : new File(directory.getParentFile(), TRASH_DIR);
                if (clear) {
                    if (trash != null && (trash.isDirectory() || trash.mkdirs())) {
                        File moved = new File(trash, System.nanoTime() + "-exocache");
                        if (directory.renameTo(moved)) {
                            //noinspection ResultOfMethodCallIgnored
                            directory.mkdirs();
                            SoundCloudLogger.info("StreamCache: cleared cache directory");
                        }
                    }
                    deleteInBackground(trash);
                } else {
                    if (keepDays > 0) {
                        int pruned = pruneOlderThanBounded(directory, System.currentTimeMillis() - keepDays * DAY_MS, 200, 150);
                        if (pruned > 0) {
                            SoundCloudLogger.info("StreamCache: pruned " + pruned + " stale chunks");
                        }
                    }
                    deleteInBackground(trash);
                }
            }
            if (clear) {
                SoundCloudSettings.putBoolean(SoundCloudSettings.KEY_STREAM_CACHE_CLEAR, false);
            }
        } catch (Throwable t) {
            SoundCloudLogger.warn("StreamCache.beforeOpen failed", t);
        }
    }

    public static void requestClearOnNextLaunch() {
        SoundCloudSettings.putBoolean(SoundCloudSettings.KEY_STREAM_CACHE_CLEAR, true);
    }

    public static long measureUsedBytes() {
        File dir = cacheDirectory();
        if (dir == null || !dir.isDirectory()) return 0L;
        long sum = 0L;
        ArrayDeque<File> stack = new ArrayDeque<>();
        stack.push(dir);
        while (!stack.isEmpty()) {
            File[] children = stack.pop().listFiles();
            if (children == null) continue;
            for (File f : children) {
                if (f.isDirectory()) stack.push(f);
                else sum += f.length();
            }
        }
        return sum;
    }

    private static File cacheDirectory() {
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx == null) return null;
        File base = safeExternalFilesDir(ctx, null);
        return new File(base != null ? base : ctx.getFilesDir(), "exocache");
    }

    private static int pruneOlderThanBounded(File directory, long cutoffMs, int maxDelete, long budgetMs) {
        long deadline = System.currentTimeMillis() + budgetMs;
        int removed = 0;
        ArrayDeque<File> stack = new ArrayDeque<>();
        stack.push(directory);
        while (!stack.isEmpty() && removed < maxDelete && System.currentTimeMillis() < deadline) {
            File[] children = stack.pop().listFiles();
            if (children == null) continue;
            for (File f : children) {
                if (f.isDirectory()) {
                    stack.push(f);
                } else if (f.getName().endsWith(".exo") && f.lastModified() < cutoffMs && f.delete()) {
                    removed++;
                    if (removed >= maxDelete || System.currentTimeMillis() >= deadline) break;
                }
            }
        }
        return removed;
    }

    private static void deleteInBackground(File trash) {
        if (trash == null || !trash.exists()) return;
        Thread t = new Thread(() -> deleteTree(trash), "zaxor-sc-cache-trash");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        t.start();
    }

    private static void deleteTree(File root) {
        if (root == null || !root.exists()) return;
        if (root.isDirectory()) {
            File[] children = root.listFiles();
            if (children != null) {
                for (File c : children) deleteTree(c);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        root.delete();
    }
}

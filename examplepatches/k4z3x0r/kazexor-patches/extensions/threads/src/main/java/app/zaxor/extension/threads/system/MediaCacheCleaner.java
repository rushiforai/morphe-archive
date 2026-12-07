/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Locale;

/**
 * Safely measures and cleans Threads' ephemeral cache directories ONLY
 * ({@code getCacheDir()} and {@code getExternalCacheDir()}).
 *
 * <p>Uses {@link LinkOption#NOFOLLOW_LINKS}, canonical root containment, and a bounded recursion
 * depth so symbolic links inside cache directories are unlinked without ever traversing targets
 * outside the cache root (e.g. {@code shared_prefs}, {@code databases}, {@code filesDir}).
 */
public final class MediaCacheCleaner {
    private static final int MAX_DEPTH = 64;

    private MediaCacheCleaner() {
    }

    public static long measureCacheBytes(Context context) {
        if (context == null) return 0L;
        Path internal = realDir(context.getCacheDir());
        Path external = realDir(context.getExternalCacheDir());
        long total = 0L;
        if (internal != null) total += dirSize(internal, internal, 0);
        if (external != null && !external.equals(internal)) total += dirSize(external, external, 0);
        return total;
    }

    public static long clearCache(Context context) {
        if (context == null) return 0L;
        long before = measureCacheBytes(context);
        Path internal = realDir(context.getCacheDir());
        Path external = realDir(context.getExternalCacheDir());
        if (internal != null) deleteChildren(internal);
        if (external != null && !external.equals(internal)) deleteChildren(external);
        long after = measureCacheBytes(context);
        return Math.max(0L, before - after);
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    private static Path realDir(File dir) {
        if (dir == null) return null;
        try {
            Path p = dir.toPath();
            if (!Files.exists(p, LinkOption.NOFOLLOW_LINKS)) return null;
            BasicFileAttributes attrs = Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (attrs.isSymbolicLink() || !attrs.isDirectory()) return null;
            return p.toRealPath();
        } catch (IOException | SecurityException ignored) {
            return null;
        }
    }

    static long dirSize(Path root, Path target, int depth) {
        if (root == null || target == null || depth > MAX_DEPTH) return 0L;
        try {
            BasicFileAttributes attrs = Files.readAttributes(target, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (attrs.isSymbolicLink()) return 0L;
            Path real = target.toRealPath();
            if (!real.startsWith(root)) return 0L;
            if (attrs.isRegularFile()) return Math.max(0L, attrs.size());
            if (!attrs.isDirectory()) return 0L;
            long sum = 0L;
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(real)) {
                for (Path child : stream) {
                    sum += dirSize(root, child, depth + 1);
                }
            }
            return sum;
        } catch (IOException | SecurityException ignored) {
            return 0L;
        }
    }

    static void deleteChildren(Path root) {
        if (root == null) return;
        try {
            if (!Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) return;
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(root)) {
                for (Path child : stream) {
                    deleteRecursively(root, child, 0);
                }
            }
        } catch (IOException | SecurityException ignored) {
        }
    }

    private static void deleteRecursively(Path root, Path target, int depth) {
        if (root == null || target == null || depth > MAX_DEPTH) return;
        try {
            BasicFileAttributes attrs = Files.readAttributes(target, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (attrs.isSymbolicLink()) {
                // Remove symlink entry itself without ever traversing or deleting its target.
                Files.deleteIfExists(target);
                return;
            }
            Path real = target.toRealPath();
            if (!real.startsWith(root) || real.equals(root)) return;
            if (attrs.isDirectory()) {
                try (DirectoryStream<Path> stream = Files.newDirectoryStream(real)) {
                    for (Path child : stream) {
                        deleteRecursively(root, child, depth + 1);
                    }
                }
            }
            Files.deleteIfExists(real);
        } catch (IOException | SecurityException ignored) {
        }
    }
}

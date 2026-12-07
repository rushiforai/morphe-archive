package app.zaxor.extension.chess.x0r;

import android.content.Context;

import java.io.File;
import java.util.Locale;

/**
 * Safe in-app offline storage & cache inspector/cleaner for Chess X0R.
 * Protects login tokens, SharedPreferences, and user accounts; cleans only cache & offline study artifacts.
 */
public final class CacheManager {
    private CacheManager() {}

    public static final class StorageSummary {
        public final long appCacheBytes;
        public final long externalCacheBytes;
        public final long lichessPuzzlesBytes;
        public final long savedReviewsBytes;
        public final long logsBytes;

        StorageSummary(long appCacheBytes, long externalCacheBytes, long lichessPuzzlesBytes, long savedReviewsBytes, long logsBytes) {
            this.appCacheBytes = appCacheBytes;
            this.externalCacheBytes = externalCacheBytes;
            this.lichessPuzzlesBytes = lichessPuzzlesBytes;
            this.savedReviewsBytes = savedReviewsBytes;
            this.logsBytes = logsBytes;
        }

        public long totalBytes() {
            return appCacheBytes + externalCacheBytes + lichessPuzzlesBytes + savedReviewsBytes + logsBytes;
        }
    }

    public static StorageSummary inspect(Context context) {
        if (context == null) return new StorageSummary(0, 0, 0, 0, 0);
        long appCache = dirSize(context.getCacheDir());
        long extCache = dirSize(context.getExternalCacheDir());
        File filesDir = context.getFilesDir();
        File puzzleDb = context.getDatabasePath("morphe_lichess_puzzles.db");
        long puzzles = fileSize(puzzleDb)
            + fileSize(new File(puzzleDb.getPath() + "-journal"))
            + fileSize(new File(puzzleDb.getPath() + "-wal"))
            + fileSize(new File(puzzleDb.getPath() + "-shm"))
            + dirSize(new File(filesDir, "lichess_puzzles"))
            + fileSize(new File(filesDir, "lichess_puzzles.db"))
            + fileSize(new File(filesDir, "lichess_puzzles.tsv"));
        long reviews = dirSize(new File(filesDir, "morphe_reviews"))
            + dirSize(new File(filesDir, "saved_reviews"))
            + fileSize(new File(filesDir, "saved_reviews.json"));
        long logs = fileSize(new File(filesDir, "app-log.txt"))
            + fileSize(new File(filesDir, "app-log.old.txt"))
            + fileSize(new File(filesDir, "last-crash.txt"))
            + dirSize(new File(filesDir, "morphe_logs"))
            + dirSize(new File(filesDir, "x0r_logs"));
        return new StorageSummary(appCache, extCache, puzzles, reviews, logs);
    }

    public static long clearAppCache(Context context) {
        if (context == null) return 0L;
        long freed = deleteChildren(context.getCacheDir());
        freed += deleteChildren(context.getExternalCacheDir());
        return freed;
    }

    public static long clearLogs(Context context) {
        if (context == null) return 0L;
        File filesDir = context.getFilesDir();
        long freed = fileSize(new File(filesDir, "app-log.txt"))
            + fileSize(new File(filesDir, "app-log.old.txt"))
            + fileSize(new File(filesDir, "last-crash.txt"));
        app.zaxor.extension.chess.logs.AppLog.clear();
        new File(filesDir, "app-log.txt").delete();
        new File(filesDir, "app-log.old.txt").delete();
        new File(filesDir, "last-crash.txt").delete();
        freed += deleteChildren(new File(filesDir, "morphe_logs"))
            + deleteChildren(new File(filesDir, "x0r_logs"));
        return freed;
    }

    public static long clearSavedReviews(Context context) {
        if (context == null) return 0L;
        File filesDir = context.getFilesDir();
        long freed = deleteChildren(new File(filesDir, "morphe_reviews"))
            + deleteChildren(new File(filesDir, "saved_reviews"))
            + deleteRecursive(new File(filesDir, "saved_reviews.json"));
        return freed;
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    private static long fileSize(File f) {
        return (f != null && f.isFile()) ? f.length() : 0L;
    }

    private static long dirSize(File dir) {
        if (dir == null || !dir.exists()) return 0L;
        if (dir.isFile()) return dir.length();
        long total = 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        for (File child : children) {
            total += dirSize(child);
        }
        return total;
    }

    private static long deleteChildren(File dir) {
        if (dir == null || !dir.isDirectory()) return 0L;
        long freed = 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        for (File child : children) {
            freed += deleteRecursive(child);
        }
        return freed;
    }

    private static long deleteRecursive(File f) {
        if (f == null || !f.exists()) return 0L;
        if (f.isFile()) {
            long len = f.length();
            return f.delete() ? len : 0L;
        }
        long freed = deleteChildren(f);
        f.delete();
        return freed;
    }
}

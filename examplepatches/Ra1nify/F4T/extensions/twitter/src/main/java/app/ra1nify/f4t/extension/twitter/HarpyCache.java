package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Single entry point for Harpy's local caches. Settings, Privacy Center and
 * Offline Center all display/clear the same set so labels never diverge from
 * what is actually deleted.
 */
final class HarpyCache {

    interface SizeCallback {
        void onResult(long bytes);
    }

    static final String PLAYBACK_DIR = "harpy_media_play";
    private static final ExecutorService DISK_POOL = Executors.newSingleThreadExecutor(
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "f4t-cache-io");
                    t.setDaemon(true);
                    return t;
                }
            });

    private HarpyCache() {
    }

    static void clearAll(Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            DISK_POOL.execute(new Runnable() {
                @Override
                public void run() {
                    clearAllSync(app);
                }
            });
            return;
        }
        clearAllSync(app);
    }

    private static void clearAllSync(Context app) {
        ImageLoader.clearCache(app);
        TweetCache.clear(app);
        deleteChildren(new File(app.getCacheDir(), PLAYBACK_DIR));
    }

    static void clearPlaybackMedia(Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            DISK_POOL.execute(new Runnable() {
                @Override
                public void run() {
                    deleteChildren(new File(app.getCacheDir(), PLAYBACK_DIR));
                }
            });
            return;
        }
        deleteChildren(new File(app.getCacheDir(), PLAYBACK_DIR));
    }

    static void totalBytesAsync(Context context, final SizeCallback callback) {
        if (callback == null) return;
        if (context == null) {
            callback.onResult(0L);
            return;
        }
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        final Handler main = new Handler(Looper.getMainLooper());
        DISK_POOL.execute(new Runnable() {
            @Override
            public void run() {
                final long bytes = totalBytes(app);
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onResult(bytes);
                    }
                });
            }
        });
    }

    static long totalBytes(Context context) {
        if (context == null) return 0L;
        return ImageLoader.diskCacheBytes(context)
                + TweetCache.cacheBytes(context)
                + playbackBytes(context);
    }

    static long playbackBytes(Context context) {
        if (context == null) return 0L;
        return directoryBytes(new File(context.getCacheDir(), PLAYBACK_DIR));
    }

    static long directoryBytes(File file) {
        if (file == null || !file.exists()) return 0L;
        if (file.isFile()) return Math.max(0L, file.length());
        long total = 0L;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                total += directoryBytes(child);
            }
        }
        return total;
    }

    private static void deleteChildren(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (child == null) continue;
            if (child.isDirectory()) {
                deleteChildren(child);
                try {
                    child.delete();
                } catch (Throwable ignored) {
                }
            } else {
                try {
                    child.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}

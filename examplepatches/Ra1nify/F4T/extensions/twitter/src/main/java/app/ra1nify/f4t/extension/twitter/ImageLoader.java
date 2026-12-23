package app.ra1nify.f4t.extension.twitter;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cached remote image loading for avatars and media (no host image pipeline).
 *
 * Two cache tiers: a memory LruCache for the running process and a disk cache in the
 * app files dir so avatars/media survive cold starts like the timeline text cache.
 * Thumbnails fetch the {@code large} variant and decode at a bounded size; the full
 * loader keeps originals for the media viewer. Both paths sample-decode so a few
 * originals cannot stall the grid.
 */
final class ImageLoader {

    private static final String DISK_DIR = "imgcache";
    private static final long DISK_CAP_BYTES = 64L * 1024 * 1024;
    private static final long PRUNE_INTERVAL_MS = 30_000L;
    private static volatile android.content.Context appContext;
    private static volatile boolean highQuality;
    private static volatile long lastPruneMs;
    private static final Object DISK_LOCK = new Object();
    private static final java.util.Map<String, java.util.List<java.lang.ref.WeakReference<ImageView>>> WAITERS =
            new java.util.HashMap<>();

    private static final class DiskEntry {
        final File file;
        final long lastModified;
        final long length;

        DiskEntry(File file, long lastModified, long length) {
            this.file = file;
            this.lastModified = lastModified;
            this.length = length;
        }
    }

    static void setHighQuality(boolean high) {
        highQuality = high;
    }

    /** Clears the in-memory LRU and the on-disk image cache. */
    static void clearCache(android.content.Context context) {
        try {
            CACHE.evictAll();
        } catch (Throwable ignored) {
        }
        android.content.Context ctx = context != null ? context : appContext;
        if (ctx == null) return;
        synchronized (DISK_LOCK) {
            try {
                File dir = new File(ctx.getFilesDir(), DISK_DIR);
                if (dir.isDirectory()) {
                    File[] files = dir.listFiles();
                    if (files != null) {
                        for (File f : files) {
                            try {
                                f.delete();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    static long diskCacheBytes(android.content.Context context) {
        android.content.Context ctx = context != null ? context : appContext;
        if (ctx == null) return 0L;
        return HarpyCache.directoryBytes(new File(ctx.getFilesDir(), DISK_DIR));
    }

    private static final ExecutorService POOL = Executors.newFixedThreadPool(4);
    private static final int MEM_CAP_BYTES = (int) Math.min(
            32L * 1024L * 1024L,
            Math.max(8L * 1024L * 1024L, Runtime.getRuntime().maxMemory() / 8L));
    private static final LruCache<String, Bitmap> CACHE =
            new LruCache<String, Bitmap>(MEM_CAP_BYTES) {
                @Override
                protected int sizeOf(String key, Bitmap value) {
                    return value != null ? value.getByteCount() : 0;
                }
            };

    private ImageLoader() {
    }

    static void load(String url, final ImageView view) {
        loadInternal(url, view, thumbVariant(url), 1024, null, false);
    }

    static void load(String url, final ImageView view, HarpyTheme theme) {
        if (url == null || url.isEmpty()) {
            loadInternal(url, view, "", 1024, null, false);
            return;
        }
        int radiusPx = Math.round(12 * view.getResources().getDisplayMetrics().density);
        String fetchUrl = thumbVariant(url);
        String cacheKey = fetchUrl + "@" + 1024;
        if (CACHE.get(cacheKey) != null) {
            loadInternal(url, view, fetchUrl, 1024, null, true);
            return;
        }
        loadInternal(url, view, fetchUrl, 1024, Shimmer.create(theme, radiusPx), false);
    }

    static void loadFull(String url, final ImageView view) {
        loadInternal(url, view, url, 2048, null, false);
    }

    private static void loadInternal(String url, final ImageView view,
                                     final String fetchUrl, final int maxDim,
                                     android.graphics.drawable.Drawable placeholder,
                                     boolean skipPlaceholder) {
        if (appContext == null && view.getContext() != null) {
            appContext = view.getContext().getApplicationContext();
        }
        if (url == null || url.isEmpty()) {
            view.setTag(null);
            view.setImageDrawable(placeholder != null ? placeholder : Shimmer.createNeutral());
            return;
        }
        final String cacheKey = fetchUrl + "@" + maxDim;
        Bitmap cached = CACHE.get(cacheKey);
        view.setTag(cacheKey);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        if (!skipPlaceholder) {
            view.setImageDrawable(placeholder != null ? placeholder : Shimmer.createNeutral());
        }
        final java.lang.ref.WeakReference<ImageView> viewRef =
                new java.lang.ref.WeakReference<ImageView>(view);
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                final java.util.List<java.lang.ref.WeakReference<ImageView>> waiters;
                final Bitmap warm;
                synchronized (WAITERS) {
                    warm = CACHE.get(cacheKey);
                    if (warm != null) {
                        waiters = null;
                    } else {
                        java.util.List<java.lang.ref.WeakReference<ImageView>> existing =
                                WAITERS.get(cacheKey);
                        if (existing != null) {
                            existing.add(viewRef);
                            return;
                        }
                        waiters = new java.util.ArrayList<>();
                        waiters.add(viewRef);
                        WAITERS.put(cacheKey, waiters);
                    }
                }
                if (warm != null) {
                    final ImageView warmTarget = viewRef.get();
                    if (warmTarget != null) {
                        warmTarget.post(new Runnable() {
                            @Override
                            public void run() {
                                ImageView t = viewRef.get();
                                if (t != null && cacheKey.equals(t.getTag())) {
                                    t.setImageBitmap(warm);
                                }
                            }
                        });
                    }
                    return;
                }
                Bitmap bitmap = null;
                try {
                    byte[] bytes = null;
                    boolean fromNetwork = false;
                    boolean fromDisk = false;
                    if (fetchUrl != null && fetchUrl.startsWith("file://")) {
                        String path = android.net.Uri.parse(fetchUrl).getPath();
                        if (path != null) {
                            File local = new File(path);
                            if (local.exists() && local.isFile()) {
                                try (InputStream input = new FileInputStream(local)) {
                                    bytes = readAll(input);
                                }
                            }
                        }
                    } else {
                        bytes = readDisk(cacheKey);
                        fromDisk = bytes != null;
                    }
                    if (bytes == null && fetchUrl != null && !fetchUrl.startsWith("file://")
                            && app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()) {
                        bytes = app.ra1nify.f4t.extension.twitter.backend.HarpyBackend
                                .get().media().fetchBytesSync(fetchUrl);
                        fromNetwork = bytes != null && bytes.length > 0;
                    }
                    // Decode before caching to disk so error pages or corrupt payloads never poison the URL.
                    bitmap = bytes != null ? decodeSampled(bytes, maxDim) : null;
                    if (fromNetwork && bitmap != null) {
                        writeDisk(cacheKey, bytes);
                    } else if (fromDisk && bitmap == null) {
                        deleteDisk(cacheKey);
                    }
                } catch (Throwable ignored) {
                }
                final Bitmap finalBitmap = bitmap;
                final java.util.List<java.lang.ref.WeakReference<ImageView>> targets;
                synchronized (WAITERS) {
                    if (finalBitmap != null) {
                        CACHE.put(cacheKey, finalBitmap);
                    }
                    if (WAITERS.get(cacheKey) == waiters) {
                        WAITERS.remove(cacheKey);
                    }
                    targets = new java.util.ArrayList<>(waiters);
                }
                for (int i = 0; i < targets.size(); i++) {
                    final java.lang.ref.WeakReference<ImageView> targetRef = targets.get(i);
                    ImageView target = targetRef.get();
                    if (target == null) continue;
                    target.post(new Runnable() {
                        @Override
                        public void run() {
                            ImageView t = targetRef.get();
                            if (t == null || !cacheKey.equals(t.getTag())) return;
                            if (finalBitmap != null) {
                                t.setImageBitmap(finalBitmap);
                            } else {
                                t.setImageDrawable(Shimmer.createNeutral());
                            }
                        }
                    });
                }
            }
        });
    }

    private static File diskFile(String cacheKey) {
        android.content.Context context = appContext;
        if (context == null) return null;
        try {
            File dir = new File(context.getFilesDir(), DISK_DIR);
            if (!dir.isDirectory()) dir.mkdirs();
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest(cacheKey.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder name = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                name.append(Character.forDigit((b >> 4) & 0xF, 16));
                name.append(Character.forDigit(b & 0xF, 16));
            }
            return new File(dir, name.toString() + ".img");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] readDisk(String cacheKey) {
        try {
            File file = diskFile(cacheKey);
            if (file == null) return null;
            synchronized (DISK_LOCK) {
                if (!file.isFile()) return null;
                file.setLastModified(System.currentTimeMillis());
                try (FileInputStream input = new FileInputStream(file)) {
                    return readAll(input);
                }
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void deleteDisk(String cacheKey) {
        try {
            File file = diskFile(cacheKey);
            if (file == null) return;
            synchronized (DISK_LOCK) {
                if (file.isFile()) file.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void writeDisk(String cacheKey, byte[] bytes) {
        File tmp = null;
        try {
            File file = diskFile(cacheKey);
            if (file == null) return;
            tmp = new File(file.getParentFile(), file.getName() + "." + Thread.currentThread().getId() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
            }
            synchronized (DISK_LOCK) {
                if (!tmp.renameTo(file)) {
                    try (FileOutputStream out = new FileOutputStream(file)) {
                        out.write(bytes);
                    }
                    tmp.delete();
                }
                long now = System.currentTimeMillis();
                if (now - lastPruneMs >= PRUNE_INTERVAL_MS) {
                    lastPruneMs = now;
                    pruneDisk(file.getParentFile());
                }
            }
        } catch (Throwable ignored) {
            if (tmp != null) {
                try {
                    tmp.delete();
                } catch (Throwable ignored2) {
                }
            }
        }
    }

    private static void pruneDisk(File dir) {
        try {
            if (dir == null) return;
            File[] files = dir.listFiles();
            if (files == null) return;
            java.util.List<DiskEntry> entries = new java.util.ArrayList<>(files.length);
            long total = 0;
            for (File file : files) {
                if (file == null || !file.isFile()) continue;
                String name = file.getName();
                if (name != null && name.endsWith(".tmp")) continue;
                long size = Math.max(0L, file.length());
                long mtime = file.lastModified();
                total += size;
                entries.add(new DiskEntry(file, mtime, size));
            }
            if (total <= DISK_CAP_BYTES) return;
            java.util.Collections.sort(entries, new java.util.Comparator<DiskEntry>() {
                @Override
                public int compare(DiskEntry a, DiskEntry b) {
                    return Long.compare(a.lastModified, b.lastModified);
                }
            });
            for (int i = 0; i < entries.size() && total > DISK_CAP_BYTES; i++) {
                DiskEntry entry = entries.get(i);
                if (entry.file.delete()) {
                    total -= entry.length;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static byte[] readAll(InputStream input) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > 16 * 1024 * 1024) return null;
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static Bitmap decodeSampled(byte[] bytes, int maxDim) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int sample = 1;
        int largest = Math.max(bounds.outWidth, bounds.outHeight);
        while (largest / sample > maxDim && sample < 64) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
    }

    private static String thumbVariant(String url) {
        if (url == null || url.isEmpty() || highQuality) return url;
        try {
            android.net.Uri uri = android.net.Uri.parse(url);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || !"pbs.twimg.com".equalsIgnoreCase(host)) return url;
            if (path == null || !path.contains("/media/")) return url;
        } catch (Throwable ignored) {
            return url;
        }
        if (url.contains("name=orig")) return url.replace("name=orig", "name=large");
        if (url.contains("name=large") || url.contains("name=medium")
                || url.contains("name=small") || url.contains("name=thumb")) {
            return url;
        }
        return url + (url.contains("?") ? "&name=large" : "?name=large");
    }
}

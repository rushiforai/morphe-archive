package me.toidicakhia.extension.tdtu.m3e.data;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import me.toidicakhia.extension.tdtu.TdtuLiveBridge;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;

/**
 * Pure Android SDK HTTPS image loader with bounded LRU memory cache, capped SHA-256 disk cache,
 * in-flight request coalescing, safe {@code inSampleSize} decoding, and stale-target protection.
 * Sends NO {@code Authorization} header and enforces HTTPS-only bounded redirects.
 */
@SuppressWarnings("unused")
public final class M3eImageLoader {

    private static final String CACHE_DIR_NAME = "tdtu_m3e_img_v1";
    private static final String CACHE_FILE_EXT = ".img";

    private static final int CONNECT_TIMEOUT_MS = 8_000;
    private static final int READ_TIMEOUT_MS = 12_000;
    private static final int MAX_REDIRECTS = 2;
    private static final int MAX_IMAGE_BYTES = 4 * 1024 * 1024;
    private static final int DEFAULT_MAX_DIM_PX = 1024;

    private static final int MAX_MEMORY_BYTES = 10 * 1024 * 1024;
    private static final int MAX_DISK_FILES = 48;
    private static final long MAX_DISK_BYTES = 16L * 1024L * 1024L;
    private static final long STALE_TMP_MAX_AGE_MS = 60_000L;
    private static final long FADE_IN_DURATION_MS = 180L;

    private static final class PendingTarget {
        final WeakReference<ImageView> viewRef;
        final String cacheKey;
        final int reqW;
        final int reqH;
        final int placeholderColor;

        PendingTarget(ImageView view, String cacheKey, int reqW, int reqH, int placeholderColor) {
            this.viewRef = new WeakReference<>(view);
            this.cacheKey = cacheKey;
            this.reqW = reqW;
            this.reqH = reqH;
            this.placeholderColor = placeholderColor;
        }
    }

    // Lazy singleton so static helpers remain usable in pure JVM unit tests.
    private static volatile M3eImageLoader instance;

    private final ExecutorService executor;
    private final LruCache<String, Bitmap> memoryCache;
    private final Object diskLock = new Object();
    private final Object inFlightLock = new Object();
    private final Map<String, List<PendingTarget>> inFlight = new HashMap<>();
    // Main-thread-guarded WeakHashMap avoids colliding with caller-owned View tags.
    private final WeakHashMap<ImageView, String> boundKeys = new WeakHashMap<>();

    private volatile Context appContext;
    private volatile File cacheDir;

    private M3eImageLoader() {
        final AtomicInteger idx = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(3, new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "tdtu-m3e-img-" + idx.getAndIncrement());
                t.setDaemon(true);
                return t;
            }
        });
        this.memoryCache = new LruCache<String, Bitmap>(MAX_MEMORY_BYTES) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                if (value == null || value.isRecycled()) {
                    return 0;
                }
                return value.getAllocationByteCount();
            }
        };
    }

    public static M3eImageLoader getInstance() {
        M3eImageLoader local = instance;
        if (local == null) {
            synchronized (M3eImageLoader.class) {
                local = instance;
                if (local == null) {
                    local = new M3eImageLoader();
                    instance = local;
                }
            }
        }
        return local;
    }

    public static M3eImageLoader getInstance(Context context) {
        M3eImageLoader loader = getInstance();
        if (context != null) {
            loader.init(context);
        }
        return loader;
    }

    public void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = appContext;
        if (app == null) {
            try {
                Context candidate = context.getApplicationContext();
                app = candidate != null ? candidate : context;
            } catch (Throwable ignored) {
                app = context;
            }
            appContext = app;
        }
        if (cacheDir == null) {
            synchronized (diskLock) {
                if (cacheDir == null) {
                    try {
                        File base = app.getCacheDir();
                        if (base != null) {
                            File dir = new File(base, CACHE_DIR_NAME);
                            if (!dir.exists()) {
                                //noinspection ResultOfMethodCallIgnored
                                dir.mkdirs();
                            }
                            cacheDir = dir;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    public void loadInto(
            final ImageView target,
            final String url,
            final int maxWidthPx,
            final int maxHeightPx,
            final int placeholderColor
    ) {
        if (target == null) {
            return;
        }
        if (appContext == null || cacheDir == null) {
            try {
                init(target.getContext());
            } catch (Throwable ignored) {
            }
        }
        final int reqW = maxWidthPx > 0 ? maxWidthPx : DEFAULT_MAX_DIM_PX;
        final int reqH = maxHeightPx > 0 ? maxHeightPx : DEFAULT_MAX_DIM_PX;

        if (!isSafeImageUrl(url)) {
            TdtuLiveBridge.runOnMainThread(new Runnable() {
                @Override
                public void run() {
                    boundKeys.remove(target);
                    target.animate().cancel();
                    target.setAlpha(1f);
                    target.setImageDrawable(new ColorDrawable(placeholderColor));
                }
            });
            return;
        }

        final String cacheKey = url + "|" + reqW + "x" + reqH;
        final Bitmap memHit = getMemoryCached(cacheKey);

        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                boundKeys.put(target, cacheKey);
                target.animate().cancel();
                target.setAlpha(1f);
                if (memHit != null && !memHit.isRecycled()) {
                    target.setImageBitmap(memHit);
                    return;
                }
                target.setImageDrawable(new ColorDrawable(placeholderColor));
                enqueueFetch(target, url, cacheKey, reqW, reqH, placeholderColor);
            }
        });
    }

    public void clearCache() {
        try {
            memoryCache.evictAll();
        } catch (Throwable ignored) {
        }
        synchronized (diskLock) {
            File dir = cacheDir;
            if (dir == null || !dir.isDirectory()) {
                return;
            }
            try {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f != null && f.isFile()) {
                            //noinspection ResultOfMethodCallIgnored
                            f.delete();
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Validates that an image URL uses HTTPS, has a non-empty host, contains no userinfo,
     * and contains no control characters ({@code <= 0x20} or {@code 0x7F}).
     */
    public static boolean isSafeImageUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= 0x20 || c == 0x7F) {
                return false;
            }
        }
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null || !"https".equalsIgnoreCase(scheme)) {
                return false;
            }
            String authority = uri.getRawAuthority();
            if (authority == null || authority.isEmpty() || authority.indexOf('@') >= 0) {
                return false;
            }
            String userInfo = uri.getRawUserInfo();
            if (userInfo != null && !userInfo.isEmpty()) {
                return false;
            }
            String host = uri.getHost();
            if (host == null || host.isEmpty()) {
                return false;
            }
            int port = uri.getPort();
            if (port != -1 && (port < 1 || port > 65535)) {
                return false;
            }

            URL parsed = new URL(url);
            if (!"https".equalsIgnoreCase(parsed.getProtocol())) {
                return false;
            }
            String parsedHost = parsed.getHost();
            if (parsedHost == null || parsedHost.isEmpty()) {
                return false;
            }
            String parsedUserInfo = parsed.getUserInfo();
            return parsedUserInfo == null || parsedUserInfo.isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Computes a power-of-two {@code inSampleSize} ({@code >= 1}) that keeps decoded dimensions
     * bounded relative to {@code reqWidth} and {@code reqHeight}.
     */
    public static int computeInSampleSize(int rawWidth, int rawHeight, int reqWidth, int reqHeight) {
        if (rawWidth <= 0 || rawHeight <= 0 || (reqWidth <= 0 && reqHeight <= 0)) {
            return 1;
        }
        int targetW = reqWidth > 0 ? reqWidth : rawWidth;
        int targetH = reqHeight > 0 ? reqHeight : rawHeight;
        int inSampleSize = 1;
        if (reqWidth > 0 && reqHeight > 0) {
            if (rawHeight > targetH || rawWidth > targetW) {
                int halfHeight = rawHeight / 2;
                int halfWidth = rawWidth / 2;
                while ((halfHeight / inSampleSize) >= targetH
                        && (halfWidth / inSampleSize) >= targetW) {
                    if (inSampleSize >= (1 << 16)) {
                        break;
                    }
                    inSampleSize *= 2;
                }
            }
        } else if (reqWidth > 0) {
            int halfWidth = rawWidth / 2;
            while ((halfWidth / inSampleSize) >= targetW) {
                if (inSampleSize >= (1 << 16)) {
                    break;
                }
                inSampleSize *= 2;
            }
        } else {
            int halfHeight = rawHeight / 2;
            while ((halfHeight / inSampleSize) >= targetH) {
                if (inSampleSize >= (1 << 16)) {
                    break;
                }
                inSampleSize *= 2;
            }
        }
        // Guard against extreme aspect ratios leaving one axis excessively large.
        while ((reqWidth > 0 && (rawWidth / inSampleSize) > targetW * 2L)
                || (reqHeight > 0 && (rawHeight / inSampleSize) > targetH * 2L)) {
            if (inSampleSize >= (1 << 16)) {
                break;
            }
            inSampleSize *= 2;
        }
        return Math.max(1, inSampleSize);
    }

    private void enqueueFetch(
            final ImageView target,
            final String url,
            final String cacheKey,
            final int reqW,
            final int reqH,
            final int placeholderColor
    ) {
        final boolean shouldStart;
        PendingTarget pending = new PendingTarget(target, cacheKey, reqW, reqH, placeholderColor);
        synchronized (inFlightLock) {
            List<PendingTarget> waiters = inFlight.get(url);
            if (waiters != null) {
                waiters.add(pending);
                shouldStart = false;
            } else {
                List<PendingTarget> created = new ArrayList<>(4);
                created.add(pending);
                inFlight.put(url, created);
                shouldStart = true;
            }
        }
        if (!shouldStart) {
            return;
        }
        try {
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    byte[] bytes = null;
                    boolean fromDisk = false;
                    final List<PendingTarget> targets;
                    try {
                        bytes = readDiskCache(url);
                        if (bytes != null) {
                            fromDisk = true;
                        } else {
                            bytes = downloadImageBytes(url);
                        }
                    } catch (Throwable ignored) {
                        bytes = null;
                    } finally {
                        synchronized (inFlightLock) {
                            targets = inFlight.remove(url);
                        }
                    }
                    if (targets == null || targets.isEmpty()) {
                        return;
                    }
                    Map<String, Bitmap> decodedByKey = decodeForTargets(url, bytes, fromDisk, targets);
                    deliverResult(targets, decodedByKey);
                }
            });
        } catch (Throwable ignored) {
            synchronized (inFlightLock) {
                inFlight.remove(url);
            }
        }
    }

    private Map<String, Bitmap> decodeForTargets(
            String url,
            byte[] bytes,
            boolean fromDisk,
            List<PendingTarget> targets
    ) {
        Map<String, Bitmap> result = decodeTargetsFromBytes(bytes, targets);
        if (!result.isEmpty()) {
            if (!fromDisk) {
                writeDiskCache(url, bytes);
            }
            return result;
        }
        if (fromDisk) {
            deleteDiskCacheEntry(url);
            byte[] downloaded = downloadImageBytes(url);
            if (downloaded != null && downloaded.length > 0) {
                result = decodeTargetsFromBytes(downloaded, targets);
                if (!result.isEmpty()) {
                    writeDiskCache(url, downloaded);
                }
            }
        }
        return result;
    }

    private Map<String, Bitmap> decodeTargetsFromBytes(byte[] bytes, List<PendingTarget> targets) {
        Map<String, Bitmap> byCacheKey = new HashMap<>(2);
        if (bytes == null || bytes.length == 0) {
            return byCacheKey;
        }
        Map<String, Bitmap> byDim = new HashMap<>(2);
        for (int i = 0; i < targets.size(); i++) {
            PendingTarget pending = targets.get(i);
            if (pending == null || byCacheKey.containsKey(pending.cacheKey)) {
                continue;
            }
            Bitmap mem = getMemoryCached(pending.cacheKey);
            if (mem != null && !mem.isRecycled()) {
                byCacheKey.put(pending.cacheKey, mem);
                continue;
            }
            String dimKey = pending.reqW + "x" + pending.reqH;
            Bitmap bmp;
            if (byDim.containsKey(dimKey)) {
                bmp = byDim.get(dimKey);
            } else {
                bmp = decodeBitmapSafe(bytes, pending.reqW, pending.reqH);
                byDim.put(dimKey, bmp);
            }
            if (bmp != null) {
                putMemoryCached(pending.cacheKey, bmp);
                byCacheKey.put(pending.cacheKey, bmp);
            }
        }
        return byCacheKey;
    }

    private void deliverResult(
            final List<PendingTarget> targets,
            final Map<String, Bitmap> bitmapsByKey
    ) {
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                boolean animate = M3eMotion.areAnimationsEnabled();
                for (int i = 0; i < targets.size(); i++) {
                    PendingTarget pending = targets.get(i);
                    ImageView iv = pending != null ? pending.viewRef.get() : null;
                    if (iv == null) {
                        continue;
                    }
                    String activeKey = boundKeys.get(iv);
                    if (!pending.cacheKey.equals(activeKey)) {
                        continue;
                    }
                    Bitmap bitmap = bitmapsByKey != null ? bitmapsByKey.get(pending.cacheKey) : null;
                    if (bitmap != null && !bitmap.isRecycled()) {
                        iv.animate().cancel();
                        iv.setImageBitmap(bitmap);
                        if (animate) {
                            iv.setAlpha(0f);
                            iv.animate()
                                    .alpha(1f)
                                    .setDuration(FADE_IN_DURATION_MS)
                                    .setInterpolator(M3eMotion.defaultEffects())
                                    .start();
                        } else {
                            iv.setAlpha(1f);
                        }
                    } else {
                        iv.animate().cancel();
                        iv.setAlpha(1f);
                        iv.setImageDrawable(new ColorDrawable(pending.placeholderColor));
                    }
                }
            }
        });
    }

    private Bitmap getMemoryCached(String key) {
        try {
            Bitmap bmp = memoryCache.get(key);
            if (bmp != null && bmp.isRecycled()) {
                memoryCache.remove(key);
                return null;
            }
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void putMemoryCached(String key, Bitmap bitmap) {
        if (key == null || bitmap == null || bitmap.isRecycled()) {
            return;
        }
        try {
            int byteCount = bitmap.getAllocationByteCount();
            if (byteCount <= 0 || byteCount > MAX_MEMORY_BYTES) {
                return;
            }
            memoryCache.put(key, bitmap);
        } catch (Throwable ignored) {
        }
    }

    private static byte[] downloadImageBytes(String initialUrl) {
        String currentUrl = initialUrl;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (!isSafeImageUrl(currentUrl)) {
                return null;
            }
            HttpURLConnection conn = null;
            try {
                URL parsed = new URL(currentUrl);
                conn = (HttpURLConnection) parsed.openConnection();
                conn.setRequestMethod("GET");
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setUseCaches(false);
                conn.setRequestProperty("Accept", "image/*");
                // Deliberately do NOT send Authorization headers or credentials.

                int status = conn.getResponseCode();
                if (status == HttpURLConnection.HTTP_MOVED_PERM
                        || status == HttpURLConnection.HTTP_MOVED_TEMP
                        || status == HttpURLConnection.HTTP_SEE_OTHER
                        || status == 307
                        || status == 308) {
                    if (hop == MAX_REDIRECTS) {
                        return null;
                    }
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.isEmpty()) {
                        return null;
                    }
                    URL resolved = new URL(parsed, location.trim());
                    String nextUrl = resolved.toString();
                    if (!isSafeImageUrl(nextUrl)) {
                        return null;
                    }
                    currentUrl = nextUrl;
                    continue;
                }
                if (status < 200 || status >= 300) {
                    return null;
                }
                long contentLength = safeContentLength(conn);
                if (contentLength > MAX_IMAGE_BYTES) {
                    return null;
                }
                String contentType = conn.getContentType();
                if (contentType != null) {
                    String lower = contentType.trim().toLowerCase(Locale.ROOT);
                    if (lower.startsWith("text/")
                            || lower.startsWith("application/json")
                            || lower.startsWith("application/xml")) {
                        return null;
                    }
                }
                try (InputStream in = conn.getInputStream()) {
                    return readBytesCapped(in, MAX_IMAGE_BYTES);
                }
            } catch (Throwable ignored) {
                return null;
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
        return null;
    }

    private static long safeContentLength(HttpURLConnection conn) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Api24ContentLength.get(conn);
        }
        String header = conn.getHeaderField("Content-Length");
        if (header == null) {
            return -1L;
        }
        try {
            return Long.parseLong(header.trim());
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    @TargetApi(Build.VERSION_CODES.N)
    private static final class Api24ContentLength {
        static long get(HttpURLConnection conn) {
            return conn.getContentLengthLong();
        }
    }

    private static byte[] readBytesCapped(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = in.read(buffer)) != -1) {
            total += read;
            if (total > maxBytes) {
                throw new IOException("Image exceeds " + maxBytes + " byte cap");
            }
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static Bitmap decodeBitmapSafe(byte[] bytes, int reqWidth, int reqHeight) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            int rawW = bounds.outWidth;
            int rawH = bounds.outHeight;
            if (rawW <= 0 || rawH <= 0) {
                return null;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeInSampleSize(rawW, rawH, reqWidth, reqHeight);
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private File diskCacheFile(String url) {
        File dir = cacheDir;
        if (dir == null || url == null || url.isEmpty()) {
            return null;
        }
        String name = TdtuM3eSession.sha256HexSafe(url);
        if (name == null || name.isEmpty()) {
            return null;
        }
        return new File(dir, name + CACHE_FILE_EXT);
    }

    private byte[] readDiskCache(String url) {
        File file = diskCacheFile(url);
        if (file == null) {
            return null;
        }
        synchronized (diskLock) {
            if (!file.isFile()) {
                return null;
            }
            long len = file.length();
            if (len <= 0L || len > MAX_IMAGE_BYTES) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
                return null;
            }
            try (FileInputStream in = new FileInputStream(file)) {
                byte[] data = readBytesCapped(in, MAX_IMAGE_BYTES);
                // Touch timestamp for LRU-like eviction ordering.
                //noinspection ResultOfMethodCallIgnored
                file.setLastModified(System.currentTimeMillis());
                return data;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private void writeDiskCache(String url, byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_IMAGE_BYTES) {
            return;
        }
        File file = diskCacheFile(url);
        if (file == null) {
            return;
        }
        synchronized (diskLock) {
            File parent = file.getParentFile();
            if (parent == null) {
                return;
            }
            File tmp = new File(
                    parent,
                    file.getName() + "." + System.nanoTime() + "." + Thread.currentThread().getId() + ".tmp"
            );
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
                out.flush();
            } catch (Throwable ignored) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return;
            }
            try {
                if (!tmp.renameTo(file)) {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                    if (!tmp.renameTo(file)) {
                        //noinspection ResultOfMethodCallIgnored
                        tmp.delete();
                        return;
                    }
                }
                pruneDiskCacheLocked(parent);
            } catch (Throwable ignored) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    private void deleteDiskCacheEntry(String url) {
        File file = diskCacheFile(url);
        if (file == null) {
            return;
        }
        synchronized (diskLock) {
            if (file.exists()) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private void pruneDiskCacheLocked(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        try {
            File[] all = dir.listFiles();
            if (all == null || all.length == 0) {
                return;
            }
            long now = System.currentTimeMillis();
            long totalBytes = 0L;
            List<File> imageFiles = new ArrayList<>(all.length);
            for (File f : all) {
                if (f == null || !f.isFile()) {
                    continue;
                }
                String name = f.getName();
                if (name.endsWith(".tmp")) {
                    long lastMod = f.lastModified();
                    if (lastMod <= 0L || (now - lastMod) >= STALE_TMP_MAX_AGE_MS) {
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                } else if (name.endsWith(CACHE_FILE_EXT)) {
                    imageFiles.add(f);
                    totalBytes += Math.max(0L, f.length());
                }
            }
            if (imageFiles.size() <= MAX_DISK_FILES && totalBytes <= MAX_DISK_BYTES) {
                return;
            }
            Collections.sort(imageFiles, new Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return Long.compare(a.lastModified(), b.lastModified());
                }
            });
            int count = imageFiles.size();
            for (File f : imageFiles) {
                if (count <= MAX_DISK_FILES && totalBytes <= MAX_DISK_BYTES) {
                    break;
                }
                long len = Math.max(0L, f.length());
                if (f.delete()) {
                    count--;
                    totalBytes -= len;
                }
            }
        } catch (Throwable ignored) {
        }
    }
}

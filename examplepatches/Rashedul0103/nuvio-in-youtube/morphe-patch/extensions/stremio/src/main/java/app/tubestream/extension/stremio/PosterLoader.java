package app.tubestream.extension.stremio;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Zero-dependency memory LruCache (24 MB) + disk poster cache (50 MB cap, 30-day TTL).
 *
 * Performance design:
 *  - ZERO per-view OnPreDrawListener spam: off-screen posters sit in a single weak pending list
 *    checked by one throttled scroll pulse (scheduleVisibilityCheck()).
 *  - Optional background-thread rounded corners via BitmapShader so scrolling ImageViews never
 *    need expensive clipToOutline() render-node clip paths every frame.
 *  - Tighter inSampleSize decoding cuts RAM and decode time on high-res TMDB/RPDB posters.
 */
public final class PosterLoader {
    private static final int CACHE_KB = 24 * 1024;
    private static final int TIMEOUT_MS = 6000;
    private static final long DISK_TTL_MS = 30L * 24L * 60L * 60L * 1000L;
    private static final long DISK_MAX_BYTES = 50L * 1024L * 1024L;
    private static final String DISK_DIR = "tubestream_posters";

    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static volatile File cachedDiskDir;
    private static final ExecutorService DISK_POOL = Executors.newFixedThreadPool(2);
    private static final ExecutorService NET_POOL = Executors.newFixedThreadPool(4);
    private static final ExecutorService ANIM_POOL = Executors.newFixedThreadPool(2);
    private static final String ANIM_PREFIX = "anim:";
    private static final int STILL_MAX_BYTES = 3 * 1024 * 1024;
    private static final int ANIM_MAX_BYTES = 10 * 1024 * 1024;
    private static final Map<String, List<WeakReference<ImageView>>> IN_FLIGHT = new HashMap<>();
    private static final Map<String, List<WeakReference<ImageView>>> IN_FLIGHT_ANIM = new HashMap<>();
    private static final java.util.Set<Object> ACTIVE_ANIM =
        java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static final List<PendingItem> PENDING = new ArrayList<>();
    private static final java.util.concurrent.atomic.AtomicInteger CACHE_GEN =
        new java.util.concurrent.atomic.AtomicInteger(0);
    private static volatile boolean checkScheduled = false;
    private static int writesSinceTrim = 0;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(CACHE_KB) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount() / 1024;
        }
    };

    private static final class PendingItem {
        final WeakReference<ImageView> targetRef;
        final String url;
        final String key;
        final int reqW;
        final int cornerRadiusPx;

        PendingItem(ImageView target, String url, String key, int reqW, int cornerRadiusPx) {
            this.targetRef = new WeakReference<>(target);
            this.url = url;
            this.key = key;
            this.reqW = reqW;
            this.cornerRadiusPx = cornerRadiusPx;
        }
    }

    private static final Runnable CHECK_VISIBLE_RUNNABLE = () -> {
        checkScheduled = false;
        runVisibilitySweep();
    };

    private PosterLoader() {}

    public static void load(ImageView target, String imageUrl, int maxWidthPx) {
        load(target, imageUrl, maxWidthPx, 0);
    }

    public static void load(ImageView target, String imageUrl, int maxWidthPx, int cornerRadiusPx) {
        if (target == null) return;
        if (imageUrl == null || (!imageUrl.startsWith("https://") && !imageUrl.startsWith("http://"))) {
            target.setTag(null);
            target.setImageDrawable(null);
            return;
        }
        final int reqW = Math.max(120, maxWidthPx);
        final int rad = Math.max(0, cornerRadiusPx);
        final String key = imageUrl + "@" + reqW + "r" + rad;
        target.setTag(key);

        Bitmap cached = CACHE.get(key);
        if (cached != null) {
            target.setImageBitmap(cached);
            return;
        }

        if (target.isAttachedToWindow() && target.isLaidOut() && isNearScreen(target)) {
            fetch(target, imageUrl, key, reqW, rad);
            return;
        }

        synchronized (PENDING) {
            if (PENDING.size() > 600) {
                // Prune dead or stale entries if the user browsed many screens
                Iterator<PendingItem> it = PENDING.iterator();
                while (it.hasNext()) {
                    PendingItem p = it.next();
                    ImageView v = p.targetRef.get();
                    if (v == null || !p.key.equals(v.getTag())) it.remove();
                }
            }
            PENDING.add(new PendingItem(target, imageUrl, key, reqW, rad));
        }
        scheduleVisibilityCheck();
    }

    /**
     * Plays a GIF or animated WebP once its view is near the screen (Android 9+). The view stays
     * empty for still images or failures, so lay it over the still cover.
     */
    public static void loadAnimated(ImageView target, String url, int maxWidthPx) {
        if (Build.VERSION.SDK_INT < 28 || target == null || url == null
            || (!url.startsWith("https://") && !url.startsWith("http://"))) return;
        String key = ANIM_PREFIX + url;
        target.setTag(key);
        synchronized (PENDING) {
            PENDING.add(new PendingItem(target, url, key, Math.max(120, maxWidthPx), 0));
        }
        scheduleVisibilityCheck();
    }

    private static void fetchAnimated(ImageView target, String url, String key, int reqW) {
        synchronized (IN_FLIGHT_ANIM) {
            List<WeakReference<ImageView>> waiting = IN_FLIGHT_ANIM.get(key);
            if (waiting != null) {
                waiting.add(new WeakReference<>(target));
                return;
            }
            waiting = new ArrayList<>();
            waiting.add(new WeakReference<>(target));
            IN_FLIGHT_ANIM.put(key, waiting);
        }
        final int gen = CACHE_GEN.get();
        final Context appCtx = target.getContext().getApplicationContext();
        ANIM_POOL.execute(() -> {
            Drawable decoded = null;
            try {
                if (Build.VERSION.SDK_INT < 28 || gen != CACHE_GEN.get()) return;
                File f = diskFile(appCtx, url);
                byte[] raw = null;
                if (f != null && f.exists()) {
                    if (System.currentTimeMillis() - f.lastModified() > DISK_TTL_MS) {
                        f.delete();
                    } else {
                        raw = Files.readAllBytes(f.toPath());
                    }
                }
                if (raw == null) {
                    raw = downloadBytes(url, ANIM_MAX_BYTES);
                    if (raw == null || gen != CACHE_GEN.get()) return;
                    writeToDisk(appCtx, url, raw, gen);
                }
                Drawable d = ImageDecoder.decodeDrawable(
                    ImageDecoder.createSource(ByteBuffer.wrap(raw)),
                    (decoder, info, source) -> {
                        int w = info.getSize().getWidth();
                        if (w > reqW) {
                            decoder.setTargetSize(reqW, Math.max(1, info.getSize().getHeight() * reqW / w));
                        }
                    });
                if (d instanceof AnimatedImageDrawable) decoded = d;
            } catch (Throwable ignored) {
                // the still cover stays visible
            } finally {
                final List<WeakReference<ImageView>> waiting;
                synchronized (IN_FLIGHT_ANIM) {
                    waiting = IN_FLIGHT_ANIM.remove(key);
                }
                final Drawable finalDrawable = decoded;
                if (finalDrawable != null && waiting != null) {
                    MAIN.post(() -> {
                        if (Build.VERSION.SDK_INT < 28) return;
                        boolean attachedAny = false;
                        for (WeakReference<ImageView> ref : waiting) {
                            ImageView v = ref.get();
                            if (v != null && key.equals(v.getTag())) {
                                v.setImageDrawable(finalDrawable);
                                attachedAny = true;
                            }
                        }
                        if (attachedAny && finalDrawable instanceof AnimatedImageDrawable) {
                            synchronized (ACTIVE_ANIM) {
                                ACTIVE_ANIM.add(finalDrawable);
                            }
                            ((AnimatedImageDrawable) finalDrawable).start();
                        }
                    });
                }
            }
        });
    }

    /** Stops any playing animated cover drawables when leaving the screen or switching tabs. */
    public static void stopAllAnimated() {
        if (Build.VERSION.SDK_INT < 28) return;
        MAIN.post(() -> {
            List<Object> snapshot;
            synchronized (ACTIVE_ANIM) {
                if (ACTIVE_ANIM.isEmpty()) return;
                snapshot = new ArrayList<>(ACTIVE_ANIM);
                ACTIVE_ANIM.clear();
            }
            for (Object o : snapshot) {
                if (o instanceof AnimatedImageDrawable) {
                    try { ((AnimatedImageDrawable) o).stop(); } catch (Throwable ignored) {}
                }
            }
        });
    }

    /** Call once from the vertical/horizontal scroll containers (debounced automatically). */
    public static void scheduleVisibilityCheck() {
        if (checkScheduled) return;
        checkScheduled = true;
        MAIN.postDelayed(CHECK_VISIBLE_RUNNABLE, 90L);
    }

    /** Clears pending unstarted requests when switching tabs so old off-screen views don't linger. */
    public static void clearPending() {
        synchronized (PENDING) {
            PENDING.clear();
        }
        stopAllAnimated();
    }

    private static void runVisibilitySweep() {
        List<PendingItem> toFetch = new ArrayList<>();
        synchronized (PENDING) {
            Iterator<PendingItem> it = PENDING.iterator();
            while (it.hasNext()) {
                PendingItem p = it.next();
                ImageView v = p.targetRef.get();
                if (v == null || !p.key.equals(v.getTag())) {
                    it.remove();
                    continue;
                }
                if (!v.isAttachedToWindow() || !v.isLaidOut()) continue;
                if (isNearScreen(v)) {
                    it.remove();
                    toFetch.add(p);
                }
            }
        }
        for (PendingItem p : toFetch) {
            ImageView v = p.targetRef.get();
            if (v != null && p.key.equals(v.getTag())) {
                fetch(v, p.url, p.key, p.reqW, p.cornerRadiusPx);
            }
        }
    }

    private static boolean isNearScreen(View v) {
        if (!v.isShown()) return false;
        int[] at = new int[2];
        v.getLocationOnScreen(at);
        DisplayMetrics dm = v.getResources().getDisplayMetrics();
        float marginX = dm.widthPixels * 0.45f;
        float marginY = dm.heightPixels * 0.45f;
        return at[0] < dm.widthPixels + marginX && at[0] + v.getWidth() > -marginX
            && at[1] < dm.heightPixels + marginY && at[1] + v.getHeight() > -marginY;
    }

    private static void fetch(ImageView target, String url, String key, int reqW, int cornerRadiusPx) {
        if (key.startsWith(ANIM_PREFIX)) {
            fetchAnimated(target, url, key, reqW);
            return;
        }
        Bitmap cached = CACHE.get(key);
        if (cached != null) {
            target.setImageBitmap(cached);
            return;
        }
        synchronized (IN_FLIGHT) {
            List<WeakReference<ImageView>> waiting = IN_FLIGHT.get(key);
            if (waiting != null) {
                waiting.add(new WeakReference<>(target));
                return;
            }
            waiting = new ArrayList<>();
            waiting.add(new WeakReference<>(target));
            IN_FLIGHT.put(key, waiting);
        }
        final int gen = CACHE_GEN.get();
        final Context appCtx = target.getContext().getApplicationContext();
        DISK_POOL.execute(() -> {
            if (gen != CACHE_GEN.get()) {
                deliver(key, null, gen);
                return;
            }
            Bitmap saved = readFromDisk(appCtx, url, reqW);
            if (saved != null) {
                Bitmap finalBmp = cornerRadiusPx > 0 ? roundCorners(saved, cornerRadiusPx) : saved;
                deliver(key, finalBmp, gen);
                return;
            }
            NET_POOL.execute(() -> {
                Bitmap bmp = null;
                try {
                    if (gen != CACHE_GEN.get()) return;
                    byte[] raw = downloadBytes(url, STILL_MAX_BYTES);
                    if (raw != null && gen == CACHE_GEN.get()) {
                        Bitmap decoded = decodeSampled(raw, reqW);
                        if (decoded != null && gen == CACHE_GEN.get()) {
                            writeToDisk(appCtx, url, raw, gen);
                            bmp = cornerRadiusPx > 0 ? roundCorners(decoded, cornerRadiusPx) : decoded;
                        }
                    }
                } finally {
                    deliver(key, bmp, gen);
                }
            });
        });
    }

    private static Bitmap roundCorners(Bitmap src, int radiusPx) {
        if (src == null || radiusPx <= 0) return src;
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= 0 || h <= 0) return src;
        try {
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            // Scale radius slightly so it matches view display size evenly
            float r = Math.min(radiusPx, Math.min(w, h) / 4f);
            canvas.drawRoundRect(new RectF(0, 0, w, h), r, r, paint);
            if (out != src) src.recycle();
            return out;
        } catch (Throwable ignored) {
            return src;
        }
    }

    private static void deliver(String key, Bitmap bmp, int gen) {
        if (gen == CACHE_GEN.get() && bmp != null) CACHE.put(key, bmp);
        final List<WeakReference<ImageView>> waiting;
        synchronized (IN_FLIGHT) {
            waiting = IN_FLIGHT.remove(key);
        }
        if (gen != CACHE_GEN.get() || bmp == null || waiting == null) return;
        MAIN.post(() -> {
            for (WeakReference<ImageView> ref : waiting) {
                ImageView view = ref.get();
                if (view != null && key.equals(view.getTag())) view.setImageBitmap(bmp);
            }
        });
    }

    public static void clearCache(Context context) {
        CACHE_GEN.incrementAndGet();
        synchronized (PENDING) {
            PENDING.clear();
        }
        synchronized (IN_FLIGHT) {
            IN_FLIGHT.clear();
        }
        synchronized (IN_FLIGHT_ANIM) {
            IN_FLIGHT_ANIM.clear();
        }
        stopAllAnimated();
        CACHE.evictAll();
        try {
            File dir = new File(context.getCacheDir(), DISK_DIR);
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) f.delete();
            }
        } catch (Throwable ignored) {}
    }

    /** Returns {fileCount, totalBytes} for the poster disk cache. */
    public static long[] getCacheStats(Context context) {
        long count = 0L;
        long bytes = 0L;
        try {
            File dir = getDiskDir(context);
            File[] files = dir != null ? dir.listFiles() : null;
            if (files != null) {
                for (File f : files) {
                    if (f.isFile()) {
                        count++;
                        bytes += f.length();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return new long[]{count, bytes};
    }

    private static File getDiskDir(Context ctx) {
        File dir = cachedDiskDir;
        if (dir != null) return dir;
        dir = new File(ctx.getApplicationContext().getCacheDir(), DISK_DIR);
        if (!dir.exists()) dir.mkdirs();
        cachedDiskDir = dir;
        return dir;
    }

    private static File diskFile(Context ctx, String url) {
        try {
            File dir = getDiskDir(ctx);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(url.getBytes(StandardCharsets.UTF_8));
            char[] hex = new char[32];
            for (int i = 0; i < 16; i++) {
                int v = digest[i] & 0xFF;
                hex[i * 2] = HEX[v >>> 4];
                hex[i * 2 + 1] = HEX[v & 0x0F];
            }
            return new File(dir, new String(hex) + ".img");
        } catch (Throwable t) {
            return null;
        }
    }

    private static int computeSampleSize(int outWidth, int reqWidth) {
        int sample = 1;
        while (outWidth / (sample * 2) >= reqWidth) {
            sample *= 2;
        }
        return sample;
    }

    private static Bitmap readFromDisk(Context ctx, String url, int reqWidth) {
        File f = diskFile(ctx, url);
        if (f == null || !f.exists()) return null;
        if (System.currentTimeMillis() - f.lastModified() > DISK_TTL_MS) {
            f.delete();
            return null;
        }
        try {
            String path = f.getPath();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0) return null;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, reqWidth);
            opts.inPreferredConfig = preferredConfigForMime(bounds.outMimeType);
            return BitmapFactory.decodeFile(path, opts);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeToDisk(Context ctx, String url, byte[] data, int gen) {
        if (gen != CACHE_GEN.get()) return;
        File f = diskFile(ctx, url);
        if (f == null) return;
        File tmp = new File(f.getPath() + "." + Thread.currentThread().getId() + ".tmp");
        try {
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(data);
            }
            if (!tmp.renameTo(f)) tmp.delete();
        } catch (Throwable ignored) {
            tmp.delete();
        }
        synchronized (PosterLoader.class) {
            if (++writesSinceTrim < 25) return;
            writesSinceTrim = 0;
        }
        trimDiskCache(ctx);
    }

    private static void trimDiskCache(Context ctx) {
        try {
            File dir = getDiskDir(ctx);
            File[] files = dir.listFiles();
            if (files == null || files.length == 0) return;
            long total = 0L;
            for (File f : files) total += f.length();
            if (total <= DISK_MAX_BYTES) return;
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
            for (File f : files) {
                if (total <= DISK_MAX_BYTES * 3 / 4) break;
                total -= f.length();
                f.delete();
            }
        } catch (Throwable ignored) {}
    }

    private static boolean isSafeRedirectTarget(URL target) {
        String protocol = target.getProtocol();
        if (!"http".equalsIgnoreCase(protocol) && !"https".equalsIgnoreCase(protocol)) return false;
        if (target.getUserInfo() != null) return false;
        String host = target.getHost().replace("[", "").replace("]", "").toLowerCase(java.util.Locale.US);
        if (host.equals("localhost") || host.endsWith(".localhost")
            || host.endsWith(".local") || host.endsWith(".internal")) return false;
        try {
            java.net.InetAddress[] addresses = java.net.InetAddress.getAllByName(host);
            if (addresses.length == 0) return false;
            for (java.net.InetAddress address : addresses) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                    || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                    || address.isMulticastAddress()) return false;
                byte[] b = address.getAddress();
                if (b.length == 4) {
                    if (isRestrictedIpv4(b[0] & 255, b[1] & 255, b[2] & 255)) return false;
                } else if (b.length == 16) {
                    boolean isNat64 = (b[0] & 255) == 0x00 && (b[1] & 255) == 0x64
                        && (b[2] & 255) == 0xff && (b[3] & 255) == 0x9b
                        && b[4] == 0 && b[5] == 0 && b[6] == 0 && b[7] == 0
                        && b[8] == 0 && b[9] == 0 && b[10] == 0 && b[11] == 0;
                    boolean isMappedV4 = b[0] == 0 && b[1] == 0 && b[2] == 0 && b[3] == 0
                        && b[4] == 0 && b[5] == 0 && b[6] == 0 && b[7] == 0
                        && b[8] == 0 && b[9] == 0 && (b[10] & 255) == 0xff && (b[11] & 255) == 0xff;
                    if (isNat64 || isMappedV4) {
                        if (isRestrictedIpv4(b[12] & 255, b[13] & 255, b[14] & 255)) return false;
                    } else {
                        int first = ((b[0] & 255) << 8) | (b[1] & 255);
                        if ((first & 0xfe00) == 0xfc00 || (first & 0xffc0) == 0xfe80
                            || (first & 0xff00) == 0xff00 || first < 0x2000 || first > 0x3fff) return false;
                    }
                } else return false;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRestrictedIpv4(int a, int x, int z) {
        return a == 0 || a == 10 || a == 127 || (a == 100 && x >= 64 && x <= 127)
            || (a == 169 && x == 254) || (a == 172 && x >= 16 && x <= 31)
            || (a == 192 && (x == 0 || x == 168))
            || (a == 198 && (x == 18 || x == 19 || (x == 51 && z == 100)))
            || (a == 203 && x == 0 && z == 113) || a >= 224;
    }

    private static byte[] downloadBytes(String urlString, int maxBytes) {
        if (urlString == null || (!urlString.startsWith("https://") && !urlString.startsWith("http://"))) {
            return null;
        }
        HttpURLConnection conn = null;
        boolean reusable = false;
        String current = urlString;
        try {
            for (int hop = 0; hop <= 5; hop++) {
                URL parsed = new URL(current);
                if (!isSafeRedirectTarget(parsed)) return null;
                conn = (HttpURLConnection) parsed.openConnection();
                conn.setConnectTimeout(TIMEOUT_MS);
                conn.setReadTimeout(TIMEOUT_MS);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("User-Agent", "TubeStream-Stremio/1.0");
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.isEmpty()) return null;
                    URL previous = new URL(current);
                    URL redirected = new URL(previous, location);
                    if ("https".equalsIgnoreCase(previous.getProtocol())
                        && "http".equalsIgnoreCase(redirected.getProtocol())) return null;
                    if (!isSafeRedirectTarget(redirected)) return null;
                    conn.disconnect();
                    conn = null;
                    current = redirected.toString();
                    continue;
                }
                if (code < 200 || code >= 300) return null;
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                try (InputStream in = conn.getInputStream()) {
                    byte[] buf = new byte[8192];
                    int n;
                    int total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > maxBytes) return null;
                        out.write(buf, 0, n);
                    }
                }
                reusable = true;
                return out.toByteArray();
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null && !reusable) conn.disconnect();
        }
    }

    private static Bitmap decodeSampled(byte[] bytes, int reqWidth) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            if (bounds.outWidth <= 0) return null;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, reqWidth);
            opts.inPreferredConfig = preferredConfigForMime(bounds.outMimeType);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Bitmap.Config preferredConfigForMime(String mimeType) {
        if (mimeType != null) {
            String m = mimeType.toLowerCase(java.util.Locale.US);
            if (m.contains("png") || m.contains("webp") || m.contains("gif")) {
                return Bitmap.Config.ARGB_8888;
            }
        }
        return Bitmap.Config.RGB_565;
    }
}

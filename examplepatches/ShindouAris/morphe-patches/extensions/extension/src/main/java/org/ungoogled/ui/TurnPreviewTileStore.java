package org.ungoogled.ui;

import android.annotation.SuppressLint;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.LruCache;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** RAM + disk cache and async downloader for V2 raster map tiles. Never does disk/IPC on the UI thread. */
final class TurnPreviewTileStore {
    private static final String TAG = "UA-TURN-TILE";
    interface Listener {
        void onTilesChanged();
    }

    static final int STATE_HIT = 0;
    static final int STATE_LOADING = 1;
    static final int STATE_FAILED = 2;

    static final int PRIO_COARSE = 0;
    static final int PRIO_CURRENT_FOCUS = 10;
    static final int PRIO_CURRENT_BASE = 20;
    static final int PRIO_PREFETCH_STEP1 = 100;
    static final int PRIO_PREFETCH_STEP2 = 200;
    static final int PRIO_PREFETCH_STEP3 = 300;
    // Allow three sets of 16 tiles (current, next and outgoing junction).
    static final int MAX_IN_FLIGHT = 48;

    static final String STYLE_DAY = "s.e%3Al%7Cp.v%3Aoff%2Cs.t%3A4%7Cp.v%3Aoff%2Cs.t%3A1%7Cp.v%3Aoff%2Cs.t%3A5%7Cs.e%3Ag.f%7Cp.c%3A%23ffd6dee6%2Cs.t%3A81%7Cp.v%3Aoff%2Cs.t%3A2%7Cp.v%3Aoff%2Cs.t%3A40%7Cp.v%3Aon%2Cs.t%3A40%7Cs.e%3Al%7Cp.v%3Aoff%2Cs.t%3A40%7Cs.e%3Ag.f%7Cp.c%3A%23ffc2e4ce%2Cs.t%3A6%7Cp.v%3Aon%2Cs.t%3A6%7Cs.e%3Ag.f%7Cp.c%3A%23ffaed4f5%2Cs.t%3A3%7Cs.e%3Ag.f%7Cp.c%3A%23ffffffff%2Cs.t%3A3%7Cs.e%3Ag.s%7Cp.c%3A%23ffa4b3c2%2Cs.t%3A50%7Cs.e%3Ag.f%7Cp.c%3A%23ffffffff%2Cs.t%3A50%7Cs.e%3Ag.s%7Cp.c%3A%23ff8c9eae%2Cs.t%3A49%7Cs.e%3Ag.f%7Cp.c%3A%23ffffffff%2Cs.t%3A49%7Cs.e%3Ag.s%7Cp.c%3A%23ff798c9e%2Cs.t%3A51%7Cs.e%3Ag.f%7Cp.c%3A%23fff8fafc";
    static final String STYLE_NIGHT = "s.e%3Al%7Cp.v%3Aoff%2Cs.t%3A4%7Cp.v%3Aoff%2Cs.t%3A1%7Cp.v%3Aoff%2Cs.t%3A5%7Cs.e%3Ag.f%7Cp.c%3A%23ff1b2028%2Cs.t%3A81%7Cp.v%3Aoff%2Cs.t%3A2%7Cp.v%3Aoff%2Cs.t%3A40%7Cp.v%3Aon%2Cs.t%3A40%7Cs.e%3Al%7Cp.v%3Aoff%2Cs.t%3A40%7Cs.e%3Ag.f%7Cp.c%3A%23ff1c352b%2Cs.t%3A6%7Cp.v%3Aon%2Cs.t%3A6%7Cs.e%3Ag.f%7Cp.c%3A%23ff142a44%2Cs.t%3A3%7Cs.e%3Ag.f%7Cp.c%3A%23ff4c5b6d%2Cs.t%3A3%7Cs.e%3Ag.s%7Cp.c%3A%23ff12161c%2Cs.t%3A50%7Cs.e%3Ag.f%7Cp.c%3A%23ff5d6f84%2Cs.t%3A49%7Cs.e%3Ag.f%7Cp.c%3A%23ff70849c%2Cs.t%3A51%7Cs.e%3Ag.f%7Cp.c%3A%23ff425060";

    private static final long FAILED_BACKOFF_MS = 15_000L;
    private static final long OFFLINE_BACKOFF_MS = 3_000L;
    private static final int MAX_FAILED = 256;
    private static final int MAX_OFFLINE_MISS = 256;
    private static final long DISK_MAX_BYTES = 20L * 1024L * 1024L;
    private static final long DISK_TARGET_BYTES = 16L * 1024L * 1024L;
    private static final long DISK_TTL_MS = 7L * 24L * 60L * 60L * 1000L;
    private static final long PRUNE_INTERVAL_MS = 30L * 60L * 1000L;
    private static final int MAX_TILE_BYTES = 4 * 1024 * 1024;
    private static final int MIN_TILE_PX = 256;
    private static final int MAX_TILE_PX = 1024;
    // RGB_565 at 512x512 is 512 KB/tile. Keep the combined RAM budget at 24 MB (matching upstream):
    // 20 MB crisp (~40 tiles) + 4 MB coarse (~32 scale=1 backdrop tiles).
    private static final int MEM_CACHE_BYTES = 20 * 1024 * 1024;
    private static final int COARSE_MEM_CACHE_BYTES = 4 * 1024 * 1024;

    private static TurnPreviewTileStore instance;

    static synchronized TurnPreviewTileStore getInstance(Context context) {
        if (instance == null) instance = new TurnPreviewTileStore(context);
        return instance;
    }

    private final Context appContext;
    private final File cacheDir;
    private final LruCache<Long, Bitmap> mem;
    private final LruCache<Long, Bitmap> coarseMem;
    private final ThreadPoolExecutor diskReadPool;
    private final ThreadPoolExecutor netPool;
    private final ThreadPoolExecutor diskWritePool;
    private final TileScheduler scheduler;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AtomicBoolean notifyPosted = new AtomicBoolean(false);
    private final AtomicInteger tmpCounter = new AtomicInteger(0);
    private final AtomicBoolean proxyErrorLogged = new AtomicBoolean(false);
    private final Object lock = new Object();
    private final Object pruneLock = new Object();
    private final LinkedHashMap<Long, Long> failed = new LinkedHashMap<>();
    private final LinkedHashMap<Long, Long> offlineMiss = new LinkedHashMap<>();
    private final java.util.Set<Long> diskKeys = ConcurrentHashMap.newKeySet();
    private final AtomicBoolean diskIndexReady = new AtomicBoolean(false);
    private final AtomicBoolean pruneScheduled = new AtomicBoolean(false);
    private Listener listener;
    private long lastPruneMs = 0L;

    private static ThreadFactory daemonFactory(final String name) {
        return new ThreadFactory() {
            @Override public Thread newThread(Runnable r) {
                Thread t = new Thread(r, name);
                t.setDaemon(true);
                return t;
            }
        };
    }

    private static ThreadFactory daemonMinPrioFactory(final String name) {
        return new ThreadFactory() {
            @Override public Thread newThread(Runnable r) {
                Thread t = new Thread(r, name);
                t.setDaemon(true);
                t.setPriority(Thread.MIN_PRIORITY);
                return t;
            }
        };
    }

    private static LruCache<Long, Bitmap> newBitmapCache(int bytes) {
        return new LruCache<Long, Bitmap>(bytes) {
            @Override protected int sizeOf(Long key, Bitmap value) {
                return Math.max(1, value.getAllocationByteCount());
            }
        };
    }

    private TurnPreviewTileStore(Context context) {
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        cacheDir = new File(appContext.getCacheDir(), "turn_preview_tiles");
        mem = newBitmapCache(MEM_CACHE_BYTES);
        coarseMem = newBitmapCache(COARSE_MEM_CACHE_BYTES);
        appContext.registerComponentCallbacks(new ComponentCallbacks2() {
            @Override public void onTrimMemory(int level) {
                boolean evicted = false;
                if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
                    mem.evictAll();
                    coarseMem.evictAll();
                    evicted = true;
                } else if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
                    mem.trimToSize(mem.maxSize() / 2);
                    coarseMem.trimToSize(coarseMem.maxSize() / 2);
                    evicted = true;
                }
                if (evicted) notifyListenerAsync();
            }
            @Override public void onLowMemory() {
                mem.evictAll();
                coarseMem.evictAll();
                notifyListenerAsync();
            }
            @Override public void onConfigurationChanged(Configuration newConfig) { }
        });
        diskReadPool = new ThreadPoolExecutor(2, 2, 0L, TimeUnit.MILLISECONDS,
                new PriorityBlockingQueue<Runnable>(), daemonFactory("UA-turn-disk"));
        netPool = new ThreadPoolExecutor(6, 6, 0L, TimeUnit.MILLISECONDS,
                new PriorityBlockingQueue<Runnable>(), daemonFactory("UA-turn-net"));
        diskWritePool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<Runnable>(64), daemonMinPrioFactory("UA-turn-io"),
                new ThreadPoolExecutor.DiscardPolicy());
        scheduler = new TileScheduler(diskReadPool, netPool);
        scheduler.submitMaintenance(PRIO_COARSE, () -> {
            try {
                File[] files = cacheDir.listFiles();
                if (files == null) return;
                for (File f : files) {
                    long k = parseDiskFileName(f.getName());
                    if (k >= 0L) diskKeys.add(k);
                }
            } catch (RuntimeException e) {
                Log.w(TAG, "Cannot scan turn preview tile cache", e);
            } finally {
                diskIndexReady.set(true);
            }
        });
    }

    private void schedulePruneDiskCache() {
        if (!pruneScheduled.compareAndSet(false, true)) return;
        scheduler.submitMaintenance(Integer.MAX_VALUE, () -> {
            pruneScheduled.set(false);
            maybePruneDiskCache();
        });
    }

    void setListener(Listener newListener) {
        synchronized (lock) {
            listener = newListener;
        }
        schedulePruneDiskCache();
    }

    private static BitmapFactory.Options decodeOptions() {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        return opts;
    }

    private static Bitmap decodeValidatedBitmap(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try {
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "Cannot read turn preview tile bounds", e);
            return null;
        }
        if (bounds.outWidth < MIN_TILE_PX || bounds.outWidth > MAX_TILE_PX
                || bounds.outHeight < MIN_TILE_PX || bounds.outHeight > MAX_TILE_PX) {
            return null;
        }
        Bitmap bmp = null;
        try {
            bmp = BitmapFactory.decodeFile(file.getAbsolutePath(), decodeOptions());
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "Cannot decode turn preview tile", e);
            return null;
        }
        if (bmp == null
                || bmp.getWidth() < MIN_TILE_PX || bmp.getWidth() > MAX_TILE_PX
                || bmp.getHeight() < MIN_TILE_PX || bmp.getHeight() > MAX_TILE_PX) {
            if (bmp != null) bmp.recycle();
            return null;
        }
        return bmp;
    }

    private static Bitmap decodeValidatedBitmap(byte[] data) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try {
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "Cannot read turn preview tile bounds", e);
            return null;
        }
        if (bounds.outWidth < MIN_TILE_PX || bounds.outWidth > MAX_TILE_PX
                || bounds.outHeight < MIN_TILE_PX || bounds.outHeight > MAX_TILE_PX) {
            return null;
        }
        Bitmap bmp = null;
        try {
            bmp = BitmapFactory.decodeByteArray(data, 0, data.length, decodeOptions());
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "Cannot decode turn preview tile", e);
            return null;
        }
        if (bmp == null
                || bmp.getWidth() < MIN_TILE_PX || bmp.getWidth() > MAX_TILE_PX
                || bmp.getHeight() < MIN_TILE_PX || bmp.getHeight() > MAX_TILE_PX) {
            if (bmp != null) bmp.recycle();
            return null;
        }
        return bmp;
    }

    void clearListener(Listener oldListener) {
        synchronized (lock) {
            if (listener == oldListener) listener = null;
        }
    }

    static long packKey(int z, int wrappedTx, int ty, boolean night, boolean coarse) {
        return ((long) (night ? 1 : 0) << 56)
                | ((long) (coarse ? 1 : 0) << 57)
                | ((long) (z & 0x1F) << 50)
                | ((long) (wrappedTx & 0x1FFFFFF) << 25)
                | (long) (ty & 0x1FFFFFF);
    }

    static long packKey(int z, int wrappedTx, int ty, boolean night) {
        return packKey(z, wrappedTx, ty, night, false);
    }

    static String tileUrl(int z, int wrappedTx, int ty, boolean night, boolean coarse) {
        return "https://mt0.google.com/vt/lyrs=m&x=" + wrappedTx
                + "&y=" + ty + "&z=" + z + "&scale=" + (coarse ? 1 : 2)
                + "&apistyle=" + (night ? STYLE_NIGHT : STYLE_DAY);
    }

    static String tileUrl(int z, int wrappedTx, int ty, boolean night) {
        return tileUrl(z, wrappedTx, ty, night, false);
    }

    static String diskFileName(int z, int wrappedTx, int ty, boolean night, boolean coarse) {
        return (coarse ? (night ? "nc_" : "dc_") : (night ? "n_" : "d_"))
                + z + "_" + wrappedTx + "_" + ty + "_v1.png";
    }

    static long parseDiskFileName(String name) {
        if (name == null) return -1L;
        boolean coarse;
        int prefixLen;
        if (name.startsWith("dc_") || name.startsWith("nc_")) {
            coarse = true;
            prefixLen = 3;
        } else if (name.startsWith("d_") || name.startsWith("n_")) {
            coarse = false;
            prefixLen = 2;
        } else {
            return -1L;
        }
        boolean night = name.charAt(0) == 'n';
        String suffix = "_v1.png";
        if (!name.endsWith(suffix) || name.length() <= prefixLen + suffix.length()) return -1L;
        String mid = name.substring(prefixLen, name.length() - suffix.length());
        String[] parts = mid.split("_", -1);
        if (parts.length != 3) return -1L;
        try {
            int z = Integer.parseInt(parts[0]);
            int tx = Integer.parseInt(parts[1]);
            int ty = Integer.parseInt(parts[2]);
            if (z < 0 || z > 31 || tx < 0 || tx > 0x1FFFFFF || ty < 0 || ty > 0x1FFFFFF) return -1L;
            return packKey(z, tx, ty, night, coarse);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    Bitmap peek(int z, int wrappedTx, int ty, boolean night) {
        return mem.get(packKey(z, wrappedTx, ty, night));
    }

    Bitmap peekCoarse(int z, int wrappedTx, int ty, boolean night) {
        Bitmap bmp = mem.get(packKey(z, wrappedTx, ty, night, false));
        if (bmp != null) return bmp;
        return coarseMem.get(packKey(z, wrappedTx, ty, night, true));
    }

    boolean isKnownOnDisk(int z, int wrappedTx, int ty, boolean night, boolean coarse) {
        return diskKeys.contains(packKey(z, wrappedTx, ty, night, coarse));
    }

    long advancePrefetchGeneration() {
        return scheduler.advancePrefetchGeneration();
    }

    long currentPrefetchGeneration() {
        return scheduler.currentPrefetchGeneration();
    }

    int request(int z, int wrappedTx, int ty, final boolean night) {
        return request(z, wrappedTx, ty, night, false, PRIO_CURRENT_BASE, 0L);
    }

    int request(final int z, final int wrappedTx, final int ty, final boolean night,
            final boolean coarse, final int priority, final long validGen) {
        final long key = packKey(z, wrappedTx, ty, night, coarse);
        if (coarse ? peekCoarse(z, wrappedTx, ty, night) != null : mem.get(key) != null) {
            return STATE_HIT;
        }
        final Listener owner;
        synchronized (lock) {
            owner = listener;
            if (owner == null) return STATE_FAILED;
        }
        if (scheduler.tryPromoteIfInFlight(key, priority, validGen)) {
            return STATE_LOADING;
        }
        synchronized (lock) {
            if (listener != owner) return STATE_FAILED;
            long now = SystemClock.uptimeMillis();
            Long failedUntil = failed.get(key);
            if (failedUntil != null) {
                if (now < failedUntil) return STATE_FAILED;
                failed.remove(key);
            }
            Long offlineUntil = offlineMiss.get(key);
            if (offlineUntil != null) {
                if (now < offlineUntil) return STATE_FAILED;
                offlineMiss.remove(key);
            }
        }
        final boolean preferDisk = diskKeys.contains(key);
        scheduler.submitOrPromote(key, priority, validGen, preferDisk, () -> {
            if (preferDisk) {
                loadFromDisk(owner, key, z, wrappedTx, ty, night, coarse, priority, validGen);
            } else {
                loadFromNetwork(owner, key, z, wrappedTx, ty, night, coarse);
            }
        });
        return STATE_LOADING;
    }

    private File diskFile(int z, int wrappedTx, int ty, boolean night, boolean coarse) {
        return new File(cacheDir, diskFileName(z, wrappedTx, ty, night, coarse));
    }

    private void putMem(long key, Bitmap bmp, boolean coarse) {
        if (coarse) coarseMem.put(key, bmp); else mem.put(key, bmp);
        synchronized (lock) {
            failed.remove(key);
            offlineMiss.remove(key);
        }
    }

    private void loadFromDisk(Listener owner, long key, int z, int wrappedTx, int ty, boolean night,
            boolean coarse, int priority, long validGen) {
        try {
            synchronized (lock) {
                if (owner != listener) return;
            }
            File df = diskFile(z, wrappedTx, ty, night, coarse);
            if (df.isFile()) {
                // Expire from download time, even on routes visited every day.
                long age = System.currentTimeMillis() - df.lastModified();
                Bitmap bmp = age >= 0 && age < DISK_TTL_MS ? decodeValidatedBitmap(df) : null;
                if (bmp != null) {
                    putMem(key, bmp, coarse);
                    return;
                }
                df.delete();
                diskKeys.remove(key);
            } else {
                diskKeys.remove(key);
            }
            synchronized (lock) {
                if (owner != listener) return;
            }
            scheduler.handoffToNetwork(key, priority,
                    () -> loadFromNetwork(owner, key, z, wrappedTx, ty, night, coarse));
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "Tile load failed", e);
        } finally {
            notifyListenerAsync();
        }
    }

    private void loadFromNetwork(Listener owner, long key, int z, int wrappedTx, int ty, boolean night, boolean coarse) {
        try {
            synchronized (lock) {
                if (owner != listener) return;
            }
            if (!diskIndexReady.get()) {
                File df = diskFile(z, wrappedTx, ty, night, coarse);
                if (df.isFile()) {
                    // Expire from download time, even on routes visited every day.
                    long age = System.currentTimeMillis() - df.lastModified();
                    Bitmap bmp = age >= 0 && age < DISK_TTL_MS ? decodeValidatedBitmap(df) : null;
                    if (bmp != null) {
                        diskKeys.add(key);
                        putMem(key, bmp, coarse);
                        return;
                    }
                    df.delete();
                }
            }
            if (!isOnline()) {
                synchronized (lock) {
                    offlineMiss.put(key, SystemClock.uptimeMillis() + OFFLINE_BACKOFF_MS);
                    while (offlineMiss.size() > MAX_OFFLINE_MISS) {
                        Long first = offlineMiss.keySet().iterator().next();
                        offlineMiss.remove(first);
                    }
                }
                return;
            }
            synchronized (lock) {
                if (owner != listener) return;
                offlineMiss.clear();
            }

            byte[] data = download(tileUrl(z, wrappedTx, ty, night, coarse), coarse);
            Bitmap bmp = data != null ? decodeValidatedBitmap(data) : null;
            if (bmp == null) {
                synchronized (lock) {
                    failed.put(key, SystemClock.uptimeMillis() + FAILED_BACKOFF_MS);
                    while (failed.size() > MAX_FAILED) {
                        Long first = failed.keySet().iterator().next();
                        failed.remove(first);
                    }
                }
                return;
            }

            putMem(key, bmp, coarse);
            notifyListenerAsync();

            final File df = diskFile(z, wrappedTx, ty, night, coarse);
            final byte[] dataCopy = data;
            final long fkey = key;
            diskWritePool.execute(() -> writeTileToDisk(fkey, df, dataCopy));
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "Tile load failed", e);
        } finally {
            notifyListenerAsync();
        }
    }

    private void writeTileToDisk(long key, File df, byte[] data) {
        File tmp = null;
        boolean renamed = false;
        try {
            if (!cacheDir.exists()) cacheDir.mkdirs();
            tmp = new File(cacheDir, "tmp_" + Thread.currentThread().getId()
                    + "_" + tmpCounter.incrementAndGet() + ".png");
            OutputStream out = null;
            try {
                out = new FileOutputStream(tmp);
                out.write(data);
                out.flush();
            } finally {
                if (out != null) {
                    try { out.close(); } catch (Exception ignored) { }
                }
            }
            renamed = tmp.renameTo(df);
            if (renamed) {
                diskKeys.add(key);
            } else {
                tmp.delete();
            }
        } catch (Exception e) {
            Log.w(TAG, "Cannot write turn preview tile cache", e);
        } finally {
            if (tmp != null && !renamed) tmp.delete();
            if (renamed) maybePruneDiskCache();
        }
    }

    private byte[] download(String urlStr, boolean coarse) {
        HttpURLConnection conn = null;
        InputStream in = null;
        boolean reusable = false;
        try {
            URL url = new URL(urlStr);
            String hp = Shapes.proxyEffective();
            if (hp != null && !hp.isEmpty()) {
                int colon = hp.lastIndexOf(':');
                if (colon <= 0 || colon == hp.length() - 1) {
                    if (proxyErrorLogged.compareAndSet(false, true)) {
                        Log.w(TAG, "Invalid proxy for turn preview tiles");
                    }
                    return null;
                }
                String host = hp.substring(0, colon).trim();
                if (host.startsWith("[") && host.endsWith("]")) {
                    host = host.substring(1, host.length() - 1);
                }
                host = host.trim();
                if (host.isEmpty() || host.indexOf("://") >= 0 || hasWhitespace(host)) {
                    if (proxyErrorLogged.compareAndSet(false, true)) {
                        Log.w(TAG, "Invalid proxy for turn preview tiles");
                    }
                    return null;
                }
                int port;
                try {
                    port = Integer.parseInt(hp.substring(colon + 1).trim());
                } catch (NumberFormatException e) {
                    if (proxyErrorLogged.compareAndSet(false, true)) {
                        Log.w(TAG, "Invalid proxy for turn preview tiles");
                    }
                    return null;
                }
                if (port < 1 || port > 65535) {
                    if (proxyErrorLogged.compareAndSet(false, true)) {
                        Log.w(TAG, "Invalid proxy for turn preview tiles");
                    }
                    return null;
                }
                Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(host, port));
                conn = (HttpURLConnection) url.openConnection(proxy);
            } else {
                conn = (HttpURLConnection) url.openConnection();
            }
            conn.setConnectTimeout(coarse ? 2000 : 2500);
            conn.setReadTimeout(coarse ? 2500 : 3500);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36");
            int code = conn.getResponseCode();
            if (code != 200) {
                try {
                    InputStream err = conn.getErrorStream();
                    if (err != null) {
                        byte[] drain = new byte[1024];
                        int remaining = 4096;
                        boolean drained = false;
                        while (remaining > 0) {
                            int r = err.read(drain, 0, Math.min(drain.length, remaining));
                            if (r == -1) { drained = true; break; }
                            if (r == 0) break;
                            remaining -= r;
                        }
                        try { err.close(); } catch (Exception ignored) { }
                        reusable = drained;
                    }
                } catch (Exception ignored) {
                    reusable = false;
                }
                return null;
            }
            String ct = conn.getContentType();
            if (ct == null || !ct.toLowerCase(Locale.US).startsWith("image/")) return null;
            long contentLength = conn.getContentLengthLong();
            if (contentLength > MAX_TILE_BYTES) return null;
            in = conn.getInputStream();
            int initial = (contentLength > 0 && contentLength <= MAX_TILE_BYTES)
                    ? (int) Math.min(contentLength, 64 * 1024)
                    : (coarse ? 8192 : 16384);
            ByteArrayOutputStream baos = new ByteArrayOutputStream(Math.max(1, initial));
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > MAX_TILE_BYTES) return null;
                baos.write(buf, 0, n);
            }
            reusable = true;
            return baos.toByteArray();
        } catch (Exception ignored) {
            return null;
        } finally {
            if (in != null) {
                try { in.close(); } catch (Exception ignored) { }
            }
            if (conn != null && !reusable) conn.disconnect();
        }
    }

    private static boolean hasWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) return true;
        }
        return false;
    }

    // Maps keeps ACCESS_NETWORK_STATE (RemovePermissionsPatch leaves it in); RuntimeException covers SecurityException.
    @SuppressLint("MissingPermission")
    private boolean isOnline() {
        try {
            ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(network);
            if (caps == null) return true;
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (RuntimeException e) {
            return true;
        }
    }

    private void maybePruneDiskCache() {
        synchronized (pruneLock) {
            try {
                synchronized (lock) {
                    long now = System.currentTimeMillis();
                    if (now - lastPruneMs < PRUNE_INTERVAL_MS) return;
                    lastPruneMs = now;
                }
                File[] files = cacheDir.listFiles();
                if (files == null || files.length == 0) return;
                long now = System.currentTimeMillis();
                long total = 0L;
                for (File f : files) {
                    if (f.getName().startsWith("tmp_") && now - f.lastModified() <= 3600_000L) {
                        total += f.length();
                        continue;
                    }
                    if (now - f.lastModified() > DISK_TTL_MS) {
                        if (f.delete()) {
                            long k = parseDiskFileName(f.getName());
                            if (k >= 0L) diskKeys.remove(k);
                        }
                    } else {
                        total += f.length();
                    }
                }
                if (total > DISK_MAX_BYTES) {
                    File[] rest = cacheDir.listFiles();
                    if (rest == null) return;
                    FileEntry[] entries = new FileEntry[rest.length];
                    int entryCount = 0;
                    for (File f : rest) {
                        if (f.getName().startsWith("tmp_") && now - f.lastModified() <= 3600_000L) continue;
                        entries[entryCount++] = new FileEntry(f, f.lastModified(), f.length());
                    }
                    Arrays.sort(entries, 0, entryCount, new Comparator<FileEntry>() {
                        @Override public int compare(FileEntry a, FileEntry b) {
                            return Long.compare(a.mtime, b.mtime);
                        }
                    });
                    for (int i = 0; i < entryCount; i++) {
                        if (total <= DISK_TARGET_BYTES) break;
                        FileEntry entry = entries[i];
                        if (entry.file.delete()) {
                            total -= entry.length;
                            long k = parseDiskFileName(entry.file.getName());
                            if (k >= 0L) diskKeys.remove(k);
                        }
                    }
                }
            } catch (RuntimeException e) {
                Log.w(TAG, "Cannot prune turn preview tile cache", e);
            }
        }
    }

    private static final class FileEntry {
        final File file;
        final long mtime;
        final long length;

        FileEntry(File file, long mtime, long length) {
            this.file = file;
            this.mtime = mtime;
            this.length = length;
        }
    }

    private void notifyListenerAsync() {
        synchronized (lock) {
            if (listener == null) return;
        }
        if (!notifyPosted.compareAndSet(false, true)) return;
        main.post(() -> {
            notifyPosted.set(false);
            Listener l;
            synchronized (lock) {
                l = listener;
            }
            if (l != null) l.onTilesChanged();
        });
    }

    // Pure-Java priority scheduler for tile loads: promotion of in-flight tiles and
    // cancellation of stale prefetch work before it ever touches disk or network.
    static final class TileScheduler {
        private final Object lock = new Object();
        private final HashMap<Long, InFlightEntry> inFlight = new HashMap<>();
        private final AtomicLong activePrefetchGen = new AtomicLong(0L);
        private final AtomicLong seqCounter = new AtomicLong(0L);
        private final Executor diskPool;
        private final Executor netPool;
        private final int maxInFlight;

        TileScheduler(Executor diskPool, Executor netPool) {
            this(diskPool, netPool, MAX_IN_FLIGHT);
        }

        TileScheduler(Executor diskPool, Executor netPool, int maxInFlight) {
            this.diskPool = diskPool;
            this.netPool = netPool;
            this.maxInFlight = Math.max(1, maxInFlight);
        }

        long advancePrefetchGeneration() {
            return activePrefetchGen.incrementAndGet();
        }

        long currentPrefetchGeneration() {
            return activePrefetchGen.get();
        }

        boolean isInFlight(long key) {
            synchronized (lock) {
                return inFlight.containsKey(key);
            }
        }

        int inFlightCount() {
            synchronized (lock) {
                return inFlight.size();
            }
        }

        void submitMaintenance(int priority, Runnable task) {
            diskPool.execute(new PrioritizedTask(priority, seqCounter.incrementAndGet(), task));
        }

        private static boolean promoteLocked(InFlightEntry entry, int priority, boolean isCurrent,
                long normalizedGen) {
            boolean wasCurrent = entry.isCurrent;
            if (isCurrent) {
                entry.isCurrent = true;
                entry.validGen = 0L;
            } else if (normalizedGen > entry.validGen) {
                entry.validGen = normalizedGen;
            }
            boolean promotedPriority = priority < entry.priority;
            if (promotedPriority) entry.priority = priority;
            return !entry.started && (promotedPriority || (isCurrent && !wasCurrent));
        }

        boolean submitOrPromote(long key, int priority, long validGen, boolean preferDisk, Runnable body) {
            boolean isCurrent = priority < PRIO_PREFETCH_STEP1;
            long normalizedGen = isCurrent ? 0L : validGen;
            InFlightEntry entry;
            boolean pushDuplicate = false;
            boolean isNew = false;
            synchronized (lock) {
                entry = inFlight.get(key);
                if (entry != null) {
                    pushDuplicate = promoteLocked(entry, priority, isCurrent, normalizedGen);
                } else {
                    if (inFlight.size() >= maxInFlight) {
                        long activeGen = activePrefetchGen.get();
                        Iterator<InFlightEntry> it = inFlight.values().iterator();
                        while (it.hasNext()) {
                            InFlightEntry e = it.next();
                            if (!e.started && !e.isCurrent && e.validGen > 0L
                                    && e.validGen < activeGen) {
                                e.started = true;
                                it.remove();
                            }
                        }
                    }
                    if (inFlight.size() >= maxInFlight && isCurrent) {
                        InFlightEntry victim = null;
                        for (InFlightEntry e : inFlight.values()) {
                            if (!e.started && !e.isCurrent
                                    && (victim == null || e.priority > victim.priority)) {
                                victim = e;
                            }
                        }
                        if (victim != null) {
                            victim.started = true;
                            inFlight.remove(victim.key, victim);
                        }
                    }
                    if (inFlight.size() >= maxInFlight) {
                        return false;
                    }
                    entry = new InFlightEntry();
                    entry.key = key;
                    entry.priority = priority;
                    entry.validGen = normalizedGen;
                    entry.isCurrent = isCurrent;
                    entry.preferDisk = preferDisk;
                    entry.body = body;
                    entry.pool = preferDisk ? diskPool : netPool;
                    inFlight.put(key, entry);
                    isNew = true;
                }
            }
            if (isNew || pushDuplicate) {
                final InFlightEntry e = entry;
                e.pool.execute(new PrioritizedTask(priority, seqCounter.incrementAndGet(),
                        () -> runEntry(e.key, e)));
            }
            return isNew;
        }

        boolean handoffToNetwork(long key, int priority, Runnable netBody) {
            final InFlightEntry netEntry;
            synchronized (lock) {
                InFlightEntry oldEntry = inFlight.get(key);
                if (oldEntry == null) return false;
                if (!oldEntry.isCurrent && oldEntry.validGen > 0L
                        && oldEntry.validGen < activePrefetchGen.get()) {
                    return false;
                }
                int effectivePriority = Math.min(oldEntry.priority, priority);
                netEntry = new InFlightEntry();
                netEntry.key = key;
                netEntry.priority = effectivePriority;
                netEntry.validGen = oldEntry.validGen;
                netEntry.isCurrent = oldEntry.isCurrent;
                netEntry.preferDisk = false;
                netEntry.body = netBody;
                netEntry.pool = netPool;
                oldEntry.handedOff = true;
                inFlight.put(key, netEntry);
            }
            netPool.execute(new PrioritizedTask(netEntry.priority, seqCounter.incrementAndGet(),
                    () -> runEntry(key, netEntry)));
            return true;
        }

        void complete(long key, InFlightEntry entry) {
            synchronized (lock) {
                inFlight.remove(key, entry);
            }
        }

        boolean tryPromoteIfInFlight(long key, int priority, long validGen) {
            boolean isCurrent = priority < PRIO_PREFETCH_STEP1;
            long normalizedGen = isCurrent ? 0L : validGen;
            InFlightEntry entry;
            boolean pushDuplicate = false;
            synchronized (lock) {
                entry = inFlight.get(key);
                if (entry == null) return false;
                pushDuplicate = promoteLocked(entry, priority, isCurrent, normalizedGen);
            }
            if (pushDuplicate) {
                final InFlightEntry e = entry;
                e.pool.execute(new PrioritizedTask(priority, seqCounter.incrementAndGet(),
                        () -> runEntry(e.key, e)));
            }
            return true;
        }

        private void runEntry(long key, InFlightEntry entry) {
            synchronized (lock) {
                if (entry.started) return;
                if (!entry.isCurrent && entry.validGen > 0L
                        && entry.validGen < activePrefetchGen.get()) {
                    entry.started = true;
                    inFlight.remove(key, entry);
                    return;
                }
                entry.started = true;
            }
            try {
                entry.body.run();
            } finally {
                boolean handed;
                synchronized (lock) {
                    handed = entry.handedOff;
                }
                if (!handed) complete(key, entry);
            }
        }
    }

    private static final class InFlightEntry {
        long key;
        int priority;
        long validGen;
        boolean isCurrent;
        boolean preferDisk;
        boolean started;
        boolean handedOff;
        Runnable body;
        Executor pool;
    }

    private static final class PrioritizedTask implements Runnable, Comparable<PrioritizedTask> {
        final int priority;
        final long seq;
        final Runnable delegate;

        PrioritizedTask(int priority, long seq, Runnable delegate) {
            this.priority = priority;
            this.seq = seq;
            this.delegate = delegate;
        }

        @Override public void run() {
            delegate.run();
        }

        @Override public int compareTo(PrioritizedTask other) {
            if (priority != other.priority) return priority < other.priority ? -1 : 1;
            if (seq != other.seq) return seq < other.seq ? -1 : 1;
            return 0;
        }
    }
}

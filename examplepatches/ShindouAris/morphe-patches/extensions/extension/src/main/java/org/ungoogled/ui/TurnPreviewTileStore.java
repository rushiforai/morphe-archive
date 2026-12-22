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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** RAM + disk cache and async downloader for V2 raster map tiles. Never does disk/IPC on the UI thread. */
final class TurnPreviewTileStore {
    private static final String TAG = "UA-TURN-TILE";
    interface Listener {
        void onTilesChanged();
    }

    static final int STATE_HIT = 0;
    static final int STATE_LOADING = 1;
    static final int STATE_FAILED = 2;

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
    // RGB_565 at 512x512 is 512 KB/tile, so 24 MB holds ~48 tiles: 3x the 16-tile viewport
    // (current + prefetch + exit/fade), preventing RAM-cache thrashing that re-decoded disk tiles.
    private static final int MEM_CACHE_BYTES = 24 * 1024 * 1024;

    private static TurnPreviewTileStore instance;

    static synchronized TurnPreviewTileStore getInstance(Context context) {
        if (instance == null) instance = new TurnPreviewTileStore(context);
        return instance;
    }

    private final Context appContext;
    private final File cacheDir;
    private final LruCache<Long, Bitmap> mem;
    private final ExecutorService pool;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AtomicBoolean notifyPosted = new AtomicBoolean(false);
    private final AtomicInteger tmpCounter = new AtomicInteger(0);
    private final AtomicBoolean proxyErrorLogged = new AtomicBoolean(false);
    private final Object lock = new Object();
    private final Object pruneLock = new Object();
    private final Set<Long> inFlight = new HashSet<>();
    private final LinkedHashMap<Long, Long> failed = new LinkedHashMap<>();
    private final LinkedHashMap<Long, Long> offlineMiss = new LinkedHashMap<>();
    private Listener listener;
    private long lastPruneMs = 0L;

    private TurnPreviewTileStore(Context context) {
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        cacheDir = new File(appContext.getCacheDir(), "turn_preview_tiles");
        mem = new LruCache<Long, Bitmap>(MEM_CACHE_BYTES) {
            @Override protected int sizeOf(Long key, Bitmap value) {
                return Math.max(1, value.getAllocationByteCount());
            }
        };
        appContext.registerComponentCallbacks(new ComponentCallbacks2() {
            @Override public void onTrimMemory(int level) {
                boolean evicted = false;
                if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
                    mem.evictAll();
                    evicted = true;
                } else if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
                    mem.trimToSize(mem.maxSize() / 2);
                    evicted = true;
                }
                if (evicted) notifyListenerAsync();
            }
            @Override public void onLowMemory() {
                mem.evictAll();
                notifyListenerAsync();
            }
            @Override public void onConfigurationChanged(Configuration newConfig) { }
        });
        pool = Executors.newFixedThreadPool(4, new ThreadFactory() {
            @Override public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "UA-turn-tile");
                t.setDaemon(true);
                return t;
            }
        });
    }

    void setListener(Listener newListener) {
        synchronized (lock) {
            listener = newListener;
        }
        pool.execute(this::maybePruneDiskCache);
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

    static long packKey(int z, int wrappedTx, int ty, boolean night) {
        return ((long) (night ? 1 : 0) << 56)
                | ((long) (z & 0x1F) << 50)
                | ((long) (wrappedTx & 0x1FFFFFF) << 25)
                | (long) (ty & 0x1FFFFFF);
    }

    static String tileUrl(int z, int wrappedTx, int ty, boolean night) {
        return "https://mt" + ((wrappedTx + ty) & 3) + ".google.com/vt/lyrs=m&x=" + wrappedTx
                + "&y=" + ty + "&z=" + z + "&scale=2&apistyle=" + (night ? STYLE_NIGHT : STYLE_DAY);
    }

    Bitmap peek(int z, int wrappedTx, int ty, boolean night) {
        return mem.get(packKey(z, wrappedTx, ty, night));
    }

    int request(int z, int wrappedTx, int ty, final boolean night) {
        final long key = packKey(z, wrappedTx, ty, night);
        if (mem.get(key) != null) return STATE_HIT;
        final Listener owner;
        synchronized (lock) {
            long now = SystemClock.uptimeMillis();
            owner = listener;
            if (owner == null) return STATE_FAILED;
            // Allow three sets of 16 tiles (current, next and outgoing junction).
            if (inFlight.contains(key) || inFlight.size() >= 48) return STATE_LOADING;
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
            inFlight.add(key);
        }
        final int fz = z;
        final int ftx = wrappedTx;
        final int fty = ty;
        pool.execute(() -> loadTile(owner, key, fz, ftx, fty, night));
        return STATE_LOADING;
    }

    private File diskFile(int z, int wrappedTx, int ty, boolean night) {
        return new File(cacheDir, (night ? "n_" : "d_") + z + "_" + wrappedTx + "_" + ty + "_v1.png");
    }

    private void loadTile(Listener owner, long key, int z, int wrappedTx, int ty, boolean night) {
        try {
            synchronized (lock) {
                if (owner != listener) return;
            }
            File df = diskFile(z, wrappedTx, ty, night);
            if (df.isFile()) {
                // Expire from download time, even on routes visited every day.
                long age = System.currentTimeMillis() - df.lastModified();
                Bitmap bmp = age >= 0 && age < DISK_TTL_MS ? decodeValidatedBitmap(df) : null;
                if (bmp != null) {
                    mem.put(key, bmp);
                    return;
                }
                df.delete();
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

            byte[] data = download(tileUrl(z, wrappedTx, ty, night));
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
                if (!renamed) {
                    tmp.delete();
                }
            } catch (Exception e) {
                Log.w(TAG, "Cannot write turn preview tile cache", e);
            } finally {
                if (tmp != null && !renamed) tmp.delete();
            }
            mem.put(key, bmp);
            maybePruneDiskCache();
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "Tile load failed", e);
        } finally {
            synchronized (lock) {
                inFlight.remove(key);
            }
            notifyListenerAsync();
        }
    }

    private byte[] download(String urlStr) {
        HttpURLConnection conn = null;
        InputStream in = null;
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
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(5000);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36");
            int code = conn.getResponseCode();
            if (code != 200) return null;
            String ct = conn.getContentType();
            if (ct == null || !ct.toLowerCase(Locale.US).startsWith("image/")) return null;
            long contentLength = conn.getContentLengthLong();
            if (contentLength > MAX_TILE_BYTES) return null;
            in = conn.getInputStream();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > MAX_TILE_BYTES) return null;
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        } catch (Exception ignored) {
            return null;
        } finally {
            if (in != null) {
                try { in.close(); } catch (Exception ignored) { }
            }
            if (conn != null) conn.disconnect();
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
                        f.delete();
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
                        if (entry.file.delete()) total -= entry.length;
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
}

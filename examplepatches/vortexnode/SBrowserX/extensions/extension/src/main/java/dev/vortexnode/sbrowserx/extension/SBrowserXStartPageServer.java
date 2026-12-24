package dev.vortexnode.sbrowserx.extension;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Featherweight local loopback server (127.0.0.1) serving the SBrowserX Start Page:
 * - Completely empty minimal canvas when there are no shortcuts (AMOLED black or custom/daily wallpaper).
 * - Optional Open-Meteo weather widget (OFF by default, free, no API key).
 * - Custom shortcuts persisted in SBrowserXPrefs (automatically included in Local & Google Drive backups).
 * - Wallpaper sources: AMOLED Black, Phone Gallery photo, or Bing Daily HD wallpapers with daily auto-rotation.
 * - Optimized downscaled wallpaper caching, local disk+RAM favicon caching, inline zero-fetch initial state,
 *   and auto-recovering accept loop for instant, rock-solid Start Page loading.
 */
public final class SBrowserXStartPageServer {
    private static final String TAG = "SBrowserXStartPage";
    private static final int PREFERRED_PORT = 47391;
    private static final long WEATHER_CACHE_TTL_MS = 20L * 60L * 1000L;
    private static final long AUTO_OPTIMIZE_THRESHOLD_BYTES = 650L * 1024L;
    private static final int MAX_FAVICON_RAM_ENTRIES = 64;

    public static final String WALLPAPER_AMOLED = "amoled";
    public static final String WALLPAPER_LOCAL = "local";
    public static final String WALLPAPER_ONLINE = "online";
    public static final String WALLPAPER_SAMSUNG = "samsung";

    public static final String ONLINE_SRC_BING = "bing";
    public static final String ONLINE_SRC_SPOTLIGHT = "spotlight";
    public static final String ONLINE_SRC_NASA = "nasa";
    public static final String ONLINE_SRC_MIX = "mix";

    public static final String WP_INTERVAL_DAILY = "daily";
    public static final String WP_INTERVAL_6H = "6h";
    public static final String WP_INTERVAL_12H = "12h";
    public static final String WP_INTERVAL_LAUNCH = "launch";
    public static final String WP_INTERVAL_MANUAL = "manual";

    private static final int SEEN_STORIES_MAX = 500;
    private static volatile boolean sCheckedOnLaunch = false;
    private static volatile int sLastLaunchActivityId = 0;

    private static volatile boolean sStarted = false;
    private static volatile boolean sExplicitlyStopped = false;
    private static volatile int sPort = PREFERRED_PORT;
    private static volatile ServerSocket sServerSocket;
    private static volatile Context sAppCtx;
    private static volatile String sCachedWpBytesKey;
    private static volatile byte[] sCachedWpBytes;
    private static final java.util.concurrent.ExecutorService sExecutor =
            java.util.concurrent.Executors.newCachedThreadPool();
    private static final java.util.concurrent.atomic.AtomicBoolean sDailyRefreshing =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final LruCache<String, byte[]> sFaviconRamCache =
            new LruCache<>(MAX_FAVICON_RAM_ENTRIES);

    private static final String WX_DISK_PREFS = "sbrowserx_weather_cache";
    private static volatile Context sLastWxAppCtx = null;
    private static volatile String sCachedWeatherJson = null;
    private static volatile String sCachedWeatherKey = null;
    private static volatile long sCachedWeatherTs = 0L;

    private SBrowserXStartPageServer() {}

    public static String getBaseUrl() {
        return "http://127.0.0.1:" + sPort + "/";
    }

    public static int getPort() {
        return sPort;
    }

    public static boolean isStartPageUrl(String url) {
        return url != null && url.startsWith("http://127.0.0.1:" + sPort);
    }

    public static void invalidateWeatherCache() {
        sCachedWeatherJson = null;
        sCachedWeatherKey = null;
        sCachedWeatherTs = 0L;
        Context ctx = sLastWxAppCtx;
        if (ctx != null) {
            try {
                ctx.getSharedPreferences(WX_DISK_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .remove("json")
                        .remove("key")
                        .remove("ts")
                        .apply();
            } catch (Throwable ignored) {}
        }
        SBrowserXNativeStartPageView.refreshAllAttachedViews();
    }

    public static void invalidateWallpaperCache() {
        sCachedWpBytesKey = null;
        sCachedWpBytes = null;
        SBrowserXNativeStartPageView.invalidateWallpaperBitmapCache();
        SBrowserXNativeStartPageView.refreshAllAttachedViews();
    }

    public static String getCachedWeatherJson() {
        return sCachedWeatherJson;
    }

    public static String getCachedWeatherJson(Context ctx) {
        if (sCachedWeatherJson != null) return sCachedWeatherJson;
        if (ctx == null) return null;
        try {
            Context appCtx = ctx.getApplicationContext();
            sLastWxAppCtx = appCtx;
            android.content.SharedPreferences sp = appCtx.getSharedPreferences(WX_DISK_PREFS, Context.MODE_PRIVATE);
            String json = sp.getString("json", null);
            if (json != null && !json.isEmpty()) {
                sCachedWeatherJson = json;
                sCachedWeatherKey = sp.getString("key", null);
                sCachedWeatherTs = sp.getLong("ts", 0L);
                return json;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static boolean isWeatherCacheFreshPublic(Context ctx) {
        return isWeatherCacheFresh(ctx);
    }

    public static String fetchWeatherJsonPublic(Context ctx) {
        return fetchWeatherJson(ctx);
    }

    public static byte[] loadWallpaperBytesPublic(Context ctx) {
        return loadWallpaperBytes(ctx);
    }

    public static Bitmap enhanceSmallFaviconIfNeeded(Bitmap src) {
        if (src == null || src.isRecycled()) return src;
        int origW = src.getWidth();
        int origH = src.getHeight();
        int maxDim = Math.max(origW, origH);
        if (maxDim <= 0 || maxDim > 48) return src;
        try {
            int w = origW;
            int h = origH;
            int[] pixels = new int[w * h];
            src.getPixels(pixels, 0, w, 0, 0, w, h);

            // Edge-preserving Scale2x/EPX passes with soft tolerance until >= 96px (max 3 passes).
            int passes = 0;
            while (Math.max(w, h) < 96 && passes < 3) {
                int nw = w * 2;
                int nh = h * 2;
                int[] out = new int[nw * nh];
                for (int y = 0; y < h; y++) {
                    int yUp = y > 0 ? y - 1 : 0;
                    int yDn = y < h - 1 ? y + 1 : h - 1;
                    for (int x = 0; x < w; x++) {
                        int xLt = x > 0 ? x - 1 : 0;
                        int xRt = x < w - 1 ? x + 1 : w - 1;

                        int p = pixels[y * w + x];
                        int a = pixels[yUp * w + x];
                        int b = pixels[y * w + xRt];
                        int c = pixels[y * w + xLt];
                        int d = pixels[yDn * w + x];

                        int p1 = p, p2 = p, p3 = p, p4 = p;
                        if (!areColorsSimilar(c, b) && !areColorsSimilar(a, d)) {
                            if (areColorsSimilar(c, a)) p1 = blendPixels(c, a);
                            if (areColorsSimilar(a, b)) p2 = blendPixels(a, b);
                            if (areColorsSimilar(c, d)) p3 = blendPixels(c, d);
                            if (areColorsSimilar(d, b)) p4 = blendPixels(d, b);
                        }

                        int oy = y * 2;
                        int ox = x * 2;
                        out[oy * nw + ox] = p1;
                        out[oy * nw + ox + 1] = p2;
                        out[(oy + 1) * nw + ox] = p3;
                        out[(oy + 1) * nw + ox + 1] = p4;
                    }
                }
                pixels = out;
                w = nw;
                h = nh;
                passes++;
            }

            // Gentle 3x3 unsharp mask to crisp up flat logos and letters without halo ringing.
            int[] sharp = new int[w * h];
            for (int y = 0; y < h; y++) {
                int yUp = y > 0 ? y - 1 : 0;
                int yDn = y < h - 1 ? y + 1 : h - 1;
                for (int x = 0; x < w; x++) {
                    int idx = y * w + x;
                    int center = pixels[idx];
                    int ca = (center >>> 24) & 0xFF;
                    if (ca <= 16) {
                        sharp[idx] = center;
                        continue;
                    }
                    int xLt = x > 0 ? x - 1 : 0;
                    int xRt = x < w - 1 ? x + 1 : w - 1;
                    int n1 = pixels[yUp * w + x];
                    int n2 = pixels[yDn * w + x];
                    int n3 = pixels[y * w + xLt];
                    int n4 = pixels[y * w + xRt];

                    int cr = (center >>> 16) & 0xFF;
                    int cg = (center >>> 8) & 0xFF;
                    int cb = center & 0xFF;

                    int ar = (((n1 >>> 16) & 0xFF) + ((n2 >>> 16) & 0xFF) + ((n3 >>> 16) & 0xFF) + ((n4 >>> 16) & 0xFF)) >> 2;
                    int ag = (((n1 >>> 8) & 0xFF) + ((n2 >>> 8) & 0xFF) + ((n3 >>> 8) & 0xFF) + ((n4 >>> 8) & 0xFF)) >> 2;
                    int ab = ((n1 & 0xFF) + (n2 & 0xFF) + (n3 & 0xFF) + (n4 & 0xFF)) >> 2;

                    int rr = clampByte(cr + ((cr - ar) * 45) / 100);
                    int rg = clampByte(cg + ((cg - ag) * 45) / 100);
                    int rb = clampByte(cb + ((cb - ab) * 45) / 100);
                    sharp[idx] = (ca << 24) | (rr << 16) | (rg << 8) | rb;
                }
            }

            Bitmap enhanced = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            enhanced.setPixels(sharp, 0, w, 0, 0, w, h);
            Log.i(TAG, "favicon enhanced [EPX] " + origW + "x" + origH + " -> " + w + "x" + h);
            return enhanced;
        } catch (Throwable t) {
            Log.w(TAG, "enhanceSmallFaviconIfNeeded failed: " + t.getMessage());
            return src;
        }
    }

    private static boolean areColorsSimilar(int c1, int c2) {
        int a1 = (c1 >>> 24) & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF;
        if (Math.abs(a1 - a2) > 40) return false;
        if (a1 < 20 && a2 < 20) return true;
        int rDiff = Math.abs(((c1 >>> 16) & 0xFF) - ((c2 >>> 16) & 0xFF));
        int gDiff = Math.abs(((c1 >>> 8) & 0xFF) - ((c2 >>> 8) & 0xFF));
        int bDiff = Math.abs((c1 & 0xFF) - (c2 & 0xFF));
        return rDiff <= 28 && gDiff <= 28 && bDiff <= 28;
    }

    private static int blendPixels(int c1, int c2) {
        int a = (((c1 >>> 24) & 0xFF) + ((c2 >>> 24) & 0xFF)) >> 1;
        int r = (((c1 >>> 16) & 0xFF) + ((c2 >>> 16) & 0xFF)) >> 1;
        int g = (((c1 >>> 8) & 0xFF) + ((c2 >>> 8) & 0xFF)) >> 1;
        int b = ((c1 & 0xFF) + (c2 & 0xFF)) >> 1;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int clampByte(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }

    public static byte[] loadOrFetchFaviconPublic(Context ctx, String rawHost) {
        return loadOrFetchFavicon(ctx, rawHost, null);
    }

    public static byte[] loadOrFetchFaviconPublic(Context ctx, String rawHost, String fullUrl) {
        return loadOrFetchFavicon(ctx, rawHost, fullUrl);
    }

    public static boolean saveFaviconBitmapForUrl(Context ctx, String url, Bitmap bmp) {
        if (ctx == null || url == null || bmp == null || bmp.isRecycled()) return false;
        if (bmp.getWidth() < 16 && bmp.getHeight() < 16) return false;
        try {
            android.net.Uri uri = android.net.Uri.parse(url);
            String host = uri.getHost();
            String safeHost = sanitizeFaviconHost(host);
            if (safeHost == null) return false;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (!bmp.compress(Bitmap.CompressFormat.PNG, 95, baos)) return false;
            byte[] png = baos.toByteArray();
            if (png.length <= 32) return false;
            if (isYandexGreyGlobeStub(png, bmp.getWidth(), bmp.getHeight())) return false;
            putFaviconRam(safeHost, png);
            File cacheFile = new File(getFaviconCacheDir(ctx), safeHost + ".png");
            try (FileOutputStream fos = new FileOutputStream(cacheFile)) {
                fos.write(png);
                fos.flush();
            }
            Log.i(TAG, "favicon saved [LiveTab] host=" + safeHost + " bytes=" + png.length + " " + bmp.getWidth() + "x" + bmp.getHeight());
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "saveFaviconBitmapForUrl failed: " + t.getMessage());
            return false;
        }
    }

    private static boolean isYandexGreyGlobeStub(byte[] png, int w, int h) {
        if (png == null || w != 120 || h != 120 || png.length < 3000 || png.length > 7000) return false;
        try {
            Bitmap bmp = BitmapFactory.decodeByteArray(png, 0, png.length);
            if (bmp == null) return false;
            int nonEmpty = 0;
            int greyMatches = 0;
            for (int y = 0; y < 120; y += 6) {
                for (int x = 0; x < 120; x += 6) {
                    int px = bmp.getPixel(x, y);
                    int a = (px >>> 24) & 0xFF;
                    if (a < 20) continue;
                    nonEmpty++;
                    int r = (px >>> 16) & 0xFF;
                    int g = (px >>> 8) & 0xFF;
                    int b = px & 0xFF;
                    if (Math.abs(r - 179) <= 6 && Math.abs(g - 184) <= 6 && Math.abs(b - 198) <= 6) {
                        greyMatches++;
                    }
                }
            }
            bmp.recycle();
            return nonEmpty >= 40 && greyMatches * 100 >= nonEmpty * 92;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static synchronized void stop() {
        sExplicitlyStopped = true;
        sStarted = false;
        ServerSocket ss = sServerSocket;
        sServerSocket = null;
        if (ss != null) {
            try { ss.close(); } catch (Throwable ignored) {}
        }
    }

    public static File getLocalWallpaperFile(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "sbrowserx_wallpaper_local.jpg");
    }

    public static File getOnlineWallpaperFile(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "sbrowserx_wallpaper_online.jpg");
    }

    public static File getSamsungWallpaperFile(Context ctx) {
        if (ctx == null) return null;
        try {
            File qaDir = ctx.getApplicationContext().getDir("qa_images", Context.MODE_PRIVATE);
            String fileName = "qa_wallpaper";
            try {
                Class<?> wuCls = Class.forName("com.sec.android.app.sbrowser.wallpaper.utils.WallpaperUtils");
                Object inst = wuCls.getField("INSTANCE").get(null);
                Object res = wuCls.getMethod("getFileName", Context.class).invoke(inst, ctx);
                if (res instanceof String && !((String) res).isEmpty()) {
                    fileName = (String) res;
                }
            } catch (Throwable ignored) {}
            File primary = new File(qaDir, fileName + ".jpg");
            if (primary.exists() && primary.length() > 0L) return primary;
            File fallback = new File(qaDir, "qa_wallpaper.jpg");
            if (fallback.exists() && fallback.length() > 0L) return fallback;
            return primary;
        } catch (Throwable ignored) {}
        return null;
    }

    private static volatile boolean sOldFaviconDirCleaned = false;

    private static File getFaviconCacheDir(Context ctx) {
        File filesDir = ctx.getApplicationContext().getFilesDir();
        if (!sOldFaviconDirCleaned) {
            sOldFaviconDirCleaned = true;
            try {
                File oldDir = new File(filesDir, "sbx_favicons");
                if (oldDir.isDirectory()) {
                    File[] oldFiles = oldDir.listFiles();
                    if (oldFiles != null) {
                        for (File f : oldFiles) f.delete();
                    }
                    oldDir.delete();
                }
            } catch (Throwable ignored) {}
        }
        File dir = new File(filesDir, "sbx_favicons_v2");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static void invalidateFaviconForHost(Context ctx, String rawHost) {
        if (rawHost == null || rawHost.isEmpty()) return;
        String safeHost = sanitizeFaviconHost(rawHost);
        if (safeHost == null) return;
        sFaviconRamCache.remove(safeHost);
        SBrowserXNativeStartPageView.invalidateFaviconHost(safeHost);
        if (ctx != null) {
            try {
                File f = new File(getFaviconCacheDir(ctx), safeHost + ".png");
                if (f.exists()) f.delete();
            } catch (Throwable ignored) {}
        }
    }

    private static String sanitizeFaviconHost(String rawHost) {
        if (rawHost == null || rawHost.isEmpty()) return null;
        String host = rawHost.trim().toLowerCase(Locale.US);
        StringBuilder sb = new StringBuilder(host.length());
        for (int i = 0; i < host.length() && sb.length() < 120; i++) {
            char c = host.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-') {
                sb.append(c);
            }
        }
        String safeHost = sb.toString();
        if (safeHost.isEmpty()
                || safeHost.startsWith(".")
                || safeHost.endsWith(".")
                || safeHost.startsWith("-")
                || safeHost.endsWith("-")
                || safeHost.contains("..")
                || safeHost.indexOf('.') < 0
                || "http".equals(safeHost)
                || "https".equals(safeHost)) {
            return null;
        }
        return safeHost;
    }

    public static synchronized void ensureStarted(Context ctx) {
        if (ctx != null) {
            sAppCtx = ctx.getApplicationContext();
            SBrowserXNativeStartPageView.prewarmWallpaper(sAppCtx);
        }
    }

    public static byte[] loadOrFetchFavicon(Context ctx, String rawHost) {
        return loadOrFetchFavicon(ctx, rawHost, null);
    }

    public static byte[] loadOrFetchFavicon(Context ctx, String rawHost, String fullUrl) {
        String safeHost = sanitizeFaviconHost(rawHost);
        if (safeHost == null) return null;

        byte[] cachedLowRes = null;
        int cachedMaxPx = 0;

        byte[] ram = sFaviconRamCache.get(safeHost);
        if (ram != null && ram.length > 0) {
            int ramPx = getImageMaxDimension(ram);
            if (ramPx >= 96 || sTriedHiResUpgrade.contains(safeHost)) {
                return ram;
            }
            cachedLowRes = ram;
            cachedMaxPx = ramPx;
        }

        File cacheFile = ctx != null ? new File(getFaviconCacheDir(ctx), safeHost + ".png") : null;
        if (cachedLowRes == null && cacheFile != null && cacheFile.isFile() && cacheFile.length() > 32L) {
            byte[] disk = readRawFileBytes(cacheFile);
            if (disk != null && disk.length > 32) {
                BitmapFactory.Options b = new BitmapFactory.Options();
                b.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(disk, 0, disk.length, b);
                boolean isTinyGlobe = (b.outWidth > 0 && b.outWidth < 16 && b.outHeight < 16);
                boolean isGreyStub = isYandexGreyGlobeStub(disk, b.outWidth, b.outHeight);
                if (!isTinyGlobe && !isGreyStub) {
                    int diskPx = Math.max(b.outWidth, b.outHeight);
                    putFaviconRam(safeHost, disk);
                    if (diskPx >= 96 || sTriedHiResUpgrade.contains(safeHost)) {
                        return disk;
                    }
                    cachedLowRes = disk;
                    cachedMaxPx = diskPx;
                }
            }
        }
        String normalizedUrl = null;
        if (fullUrl != null) {
            String trimmed = fullUrl.trim();
            if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                normalizedUrl = trimmed;
            }
        }
        if (cachedLowRes != null && cachedMaxPx > 0) {
            if (sTriedHiResUpgrade.add(safeHost)) {
                final int existingPx = cachedMaxPx;
                final File targetFile = cacheFile;
                final String bgUrl = normalizedUrl;
                Thread bg = new Thread(() -> {
                    try {
                        byte[] upgraded = fetchFaviconPipeline(safeHost, bgUrl);
                        int upPx = getImageMaxDimension(upgraded);
                        if (upgraded != null && upPx > existingPx) {
                            putFaviconRam(safeHost, upgraded);
                            if (targetFile != null) {
                                try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                                    fos.write(upgraded);
                                    fos.flush();
                                } catch (Throwable ignored) {}
                            }
                            Log.i(TAG, "favicon upgraded [BG] host=" + safeHost + " " + existingPx + "px -> " + upPx + "px");
                        }
                    } catch (Throwable ignored) {}
                }, "sbx-fav-up");
                bg.setDaemon(true);
                bg.start();
            }
            return cachedLowRes;
        }
        sTriedHiResUpgrade.add(safeHost);

        // Tier 0: Chromium's native TerraceFaviconHelper DB (instant, checks full URL first)
        byte[] best = cachedLowRes;
        int bestPx = cachedMaxPx;
        byte[] dbIcon = tryLoadFromChromiumFaviconDb(safeHost, normalizedUrl);
        int dbPx = getImageMaxDimension(dbIcon);
        if (dbIcon != null && dbPx > bestPx) {
            best = dbIcon;
            bestPx = dbPx;
        }
        if (bestPx < 96) {
            byte[] netIcon = fetchFaviconPipeline(safeHost, normalizedUrl);
            int netPx = getImageMaxDimension(netIcon);
            if (netIcon != null && netPx > bestPx) {
                best = netIcon;
                bestPx = netPx;
            }
        }
        if (bestPx < 24) {
            String parentHost = extractParentDomain(safeHost);
            if (parentHost != null) {
                byte[] pDb = tryLoadFromChromiumFaviconDb(parentHost, null);
                int pDbPx = getImageMaxDimension(pDb);
                if (pDb != null && pDbPx > bestPx) {
                    best = pDb;
                    bestPx = pDbPx;
                }
                if (bestPx < 96) {
                    byte[] pNet = fetchFaviconPipeline(parentHost, null);
                    int pNetPx = getImageMaxDimension(pNet);
                    if (pNet != null && pNetPx > bestPx) {
                        best = pNet;
                        bestPx = pNetPx;
                    }
                }
            }
        }
        if (best != null && best.length > 32) {
            if (bestPx >= 16 && best != cachedLowRes) {
                putFaviconRam(safeHost, best);
                if (cacheFile != null) {
                    try (FileOutputStream fos = new FileOutputStream(cacheFile)) {
                        fos.write(best);
                        fos.flush();
                    } catch (Throwable ignored) {}
                }
            }
            return best;
        }
        return cachedLowRes;
    }

    private static byte[] tryLoadFromChromiumFaviconDb(final String safeHost, final String fullUrl) {
        if (safeHost == null || safeHost.isEmpty()) return null;
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            return null;
        }
        java.util.LinkedHashSet<String> candidateSet = new java.util.LinkedHashSet<>();
        if (fullUrl != null && !fullUrl.isEmpty()) {
            candidateSet.add(fullUrl);
        }
        candidateSet.add("https://" + safeHost + "/");
        candidateSet.add("https://" + safeHost);
        candidateSet.add("http://" + safeHost + "/");
        String[] candidates = candidateSet.toArray(new String[0]);

        // Check Samsung IconFetcher memory cache first
        try {
            Class<?> fetcherCls = Class.forName("com.sec.android.app.sbrowser.common.utils.IconFetcher");
            Object inst = fetcherCls.getMethod("getInstance").invoke(null);
            if (inst != null) {
                for (String u : candidates) {
                    Object bmpObj = fetcherCls.getMethod("getBitmapFromMemCache", String.class).invoke(inst, u);
                    if (bmpObj instanceof Bitmap) {
                        Bitmap bmp = (Bitmap) bmpObj;
                        if (!bmp.isRecycled() && (bmp.getWidth() >= 16 || bmp.getHeight() >= 16)) {
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bmp.compress(Bitmap.CompressFormat.PNG, 95, baos);
                            byte[] out = baos.toByteArray();
                            if (out.length > 32) return out;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}

        // Query TerraceFaviconHelper across all icon types (1=FAVICON, 2=TOUCH_ICON, 4=TOUCH_PRECOMPOSED)
        // Matching Samsung QuickAccess IconFetcher$2: minSize=10
        for (final String urlCandidate : candidates) {
            try {
                final Class<?> helperCls = Class.forName("com.sec.terrace.browser.favicon.TerraceFaviconHelper");
                final Class<?> cbCls = Class.forName("com.sec.terrace.browser.favicon.TerraceFaviconHelper$FaviconImageCallback");
                final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
                final java.util.concurrent.atomic.AtomicBoolean destroyed = new java.util.concurrent.atomic.AtomicBoolean(false);
                final byte[][] result = new byte[1][];
                final Object[] holder = new Object[1];

                final android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
                final Runnable safeDestroy = () -> {
                    if (destroyed.compareAndSet(false, true) && holder[0] != null) {
                        try { helperCls.getMethod("destroy").invoke(holder[0]); } catch (Throwable ignored) {}
                    }
                };

                final Object proxyCb = java.lang.reflect.Proxy.newProxyInstance(
                        cbCls.getClassLoader(),
                        new Class<?>[] { cbCls },
                        (proxy, method, args) -> {
                            try {
                                if ("onFaviconAvailable".equals(method.getName()) && args != null && args.length >= 1) {
                                    if (args[0] instanceof Bitmap) {
                                        Bitmap bmp = (Bitmap) args[0];
                                        if (!bmp.isRecycled() && (bmp.getWidth() >= 16 || bmp.getHeight() >= 16)) {
                                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                            bmp.compress(Bitmap.CompressFormat.PNG, 95, baos);
                                            byte[] out = baos.toByteArray();
                                            if (out.length > 32) {
                                                result[0] = out;
                                            }
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            } finally {
                                latch.countDown();
                                mainHandler.post(safeDestroy);
                            }
                            return null;
                        });

                mainHandler.post(() -> {
                    try {
                        Object helper = helperCls.getConstructor().newInstance();
                        holder[0] = helper;
                        try {
                            java.lang.reflect.Method mLargest = helperCls.getMethod(
                                    "getLargestRawFaviconForUrl", String.class, int[].class, int.class, cbCls);
                            mLargest.invoke(helper, urlCandidate, new int[]{1, 2, 4}, 10, proxyCb);
                        } catch (Throwable fallbackEx) {
                            java.lang.reflect.Method mLocal = helperCls.getMethod(
                                    "getLocalFaviconImageForURL", String.class, int.class, int.class, cbCls);
                            boolean started = Boolean.TRUE.equals(mLocal.invoke(helper, urlCandidate, 7, 192, proxyCb));
                            if (!started) {
                                latch.countDown();
                                safeDestroy.run();
                            }
                        }
                    } catch (Throwable ignored) {
                        latch.countDown();
                    }
                });

                latch.await(1200L, java.util.concurrent.TimeUnit.MILLISECONDS);
                mainHandler.postDelayed(safeDestroy, 200L);
                if (result[0] != null) {
                    Log.i(TAG, "favicon hit [ChromiumDB] host=" + safeHost + " url=" + urlCandidate + " bytes=" + result[0].length);
                    return result[0];
                }
            } catch (Throwable t) {
                Log.w(TAG, "favicon err [ChromiumDB] host=" + safeHost + ": " + t.getMessage());
            }
        }
        Log.i(TAG, "favicon miss [ChromiumDB] host=" + safeHost + " url=" + fullUrl);
        return null;
    }

    private static String extractParentDomain(String host) {
        if (host == null) return null;
        String[] parts = host.split("\\.");
        if (parts.length <= 2) return null;
        String last = parts[parts.length - 1];
        String secondLast = parts[parts.length - 2];
        // Keep 3 labels for common multi-part TLDs like co.uk, com.ua, org.ru
        if (last.length() == 2 && (secondLast.equals("co") || secondLast.equals("com") || secondLast.equals("org") || secondLast.equals("net") || secondLast.equals("gov"))) {
            if (parts.length <= 3) return null;
            return parts[parts.length - 3] + "." + secondLast + "." + last;
        }
        return secondLast + "." + last;
    }

    private static byte[] tryFetchWithSamsungWebContentFetcher(String pageUrl, String methodName, boolean cropSquare) {
        if (pageUrl == null || pageUrl.isEmpty() || methodName == null || methodName.isEmpty()) return null;
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            return null;
        }
        try {
            final Class<?> wcfCls = Class.forName("com.sec.android.app.sbrowser.common.utils.WebContentFetcher");
            final Class<?> cbCls = Class.forName("com.sec.android.app.sbrowser.common.utils.WebContentFetcher$FetchContentCallback");
            final Object wcf = wcfCls.getMethod("getInstance").invoke(null);
            if (wcf == null) return null;

            final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            final byte[][] result = new byte[1][];
            final Object proxyCb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(),
                    new Class<?>[] { cbCls },
                    (proxy, method, args) -> {
                        try {
                            if ("onContentFetched".equals(method.getName()) && args != null && args.length >= 3) {
                                if (args[2] instanceof Bitmap) {
                                    Bitmap bmp = (Bitmap) args[2];
                                    if (!bmp.isRecycled() && (bmp.getWidth() >= 16 || bmp.getHeight() >= 16)) {
                                        Bitmap outBmp = bmp;
                                        if (cropSquare) {
                                            int w = bmp.getWidth();
                                            int h = bmp.getHeight();
                                            int side = Math.min(w, h);
                                            if (side >= 16) {
                                                Bitmap sq = (w == h) ? bmp : Bitmap.createBitmap(bmp, (w - side) / 2, (h - side) / 2, side, side);
                                                if (side > 192) {
                                                    Bitmap scaled = Bitmap.createScaledBitmap(sq, 192, 192, true);
                                                    if (sq != bmp && sq != scaled) sq.recycle();
                                                    outBmp = scaled;
                                                } else {
                                                    outBmp = sq;
                                                }
                                            }
                                        }
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        outBmp.compress(Bitmap.CompressFormat.PNG, 95, baos);
                                        if (outBmp != bmp) {
                                            outBmp.recycle();
                                        }
                                        byte[] out = baos.toByteArray();
                                        if (out.length > 32) {
                                            result[0] = out;
                                        }
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                        } finally {
                            latch.countDown();
                        }
                        return null;
                    });

            final java.lang.reflect.Method mFetch = wcfCls.getMethod(methodName, String.class, cbCls);
            android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
            mainHandler.post(() -> {
                try {
                    mFetch.invoke(wcf, pageUrl, proxyCb);
                } catch (Throwable ignored) {
                    latch.countDown();
                }
            });

            latch.await(2500L, java.util.concurrent.TimeUnit.MILLISECONDS);
            return result[0];
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final java.util.Set<String> sTriedHiResUpgrade =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());

    private static int getImageMaxDimension(byte[] png) {
        if (png == null || png.length <= 32) return 0;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(png, 0, png.length, o);
            return Math.max(o.outWidth, o.outHeight);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static byte[] fetchFaviconPipeline(String safeHost, String fullUrl) {
        byte[] best = null;
        int bestPx = 0;
        String targetUrl = (fullUrl != null && !fullUrl.isEmpty()) ? fullUrl : ("https://" + safeHost + "/");

        // Tier 1: Direct site icons (/apple-touch-icon.png, /apple-touch-icon-precomposed.png, /favicon.ico)
        // Prefer native crisp touch icons (usually 180x180) over tiny 32x32 favicons.
        String[] directPaths = new String[] {
            "https://" + safeHost + "/apple-touch-icon.png",
            "https://" + safeHost + "/apple-touch-icon-precomposed.png",
            "https://" + safeHost + "/favicon.ico"
        };
        for (String u : directPaths) {
            try {
                byte[] raw = httpGetBytesFollowRedirects(u, 3500, 524288);
                byte[] png = normalizeValidBitmapToPng(raw, 16);
                int px = getImageMaxDimension(png);
                if (png != null && px > bestPx) {
                    best = png;
                    bestPx = px;
                    Log.i(TAG, "favicon hit [Direct] host=" + safeHost + " url=" + u + " px=" + px);
                    if (bestPx >= 128) return best;
                }
            } catch (Throwable ignored) {}
        }

        // Tier 2: Samsung native WebContentFetcher.fetchTouchIcon (same stack as stock QuickAccess)
        byte[] wcfBytes = tryFetchWithSamsungWebContentFetcher(targetUrl, "fetchTouchIcon", false);
        int wcfPx = getImageMaxDimension(wcfBytes);
        if (wcfBytes != null && wcfPx > bestPx) {
            best = wcfBytes;
            bestPx = wcfPx;
            Log.i(TAG, "favicon hit [WebContentFetcher:TOUCH_ICON] host=" + safeHost + " px=" + wcfPx);
            if (bestPx >= 128) return best;
        }

        // Tier 3: Parse <link rel="...icon..." sizes="..." href="..."> from HTML <head>
        if (bestPx < 128) {
            String[] baseCandidates = new String[] {"https://" + safeHost + "/", "http://" + safeHost + "/"};
            for (String base : baseCandidates) {
                try {
                    byte[] htmlBytes = httpGetBytesFollowRedirects(base, 4000, 65536);
                    if (htmlBytes != null && htmlBytes.length > 0) {
                        String html = new String(htmlBytes, StandardCharsets.UTF_8);
                        String iconHref = extractIconHrefFromHtml(html, base);
                        if (iconHref != null && !iconHref.isEmpty()) {
                            byte[] png = resolveIconHrefToPng(iconHref);
                            int px = getImageMaxDimension(png);
                            if (png != null && px > bestPx) {
                                best = png;
                                bestPx = px;
                                Log.i(TAG, "favicon hit [HTML] host=" + safeHost + " px=" + px);
                                if (bestPx >= 128) return best;
                            }
                        }
                        break;
                    }
                } catch (Throwable ignored) {}
            }
        }

        // Tier 4: Yandex v2 (stub=0 + grey-globe check, 120px) BEFORE Google S2 (only if bestPx < 96)
        if (bestPx < 120) {
            try {
                String yandexUrl = "https://favicon.yandex.net/favicon/v2/" + URLEncoder.encode("https://" + safeHost, "UTF-8") + "?size=120&stub=0";
                byte[] raw = httpGetBytesFollowRedirects(yandexUrl, 3000, 262144);
                byte[] png = normalizeValidBitmapToPng(raw, 16);
                if (png != null && !isYandexGreyGlobeStub(png, 120, 120)) {
                    int px = getImageMaxDimension(png);
                    if (px > bestPx) {
                        best = png;
                        bestPx = px;
                        Log.i(TAG, "favicon hit [Yandex-Fallback] host=" + safeHost + " px=" + px);
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "favicon err [Yandex-Fallback] host=" + safeHost + ": " + t.getMessage());
            }
            if (bestPx < 96) {
                try {
                    String gUrl = "https://www.google.com/s2/favicons?domain_url=" + URLEncoder.encode("https://" + safeHost, "UTF-8") + "&sz=256";
                    byte[] raw = httpGetBytesFollowRedirects(gUrl, 3000, 262144);
                    byte[] png = normalizeValidBitmapToPng(raw, 16);
                    int px = getImageMaxDimension(png);
                    if (png != null && px > bestPx) {
                        best = png;
                        bestPx = px;
                        Log.i(TAG, "favicon hit [Google-Fallback] host=" + safeHost + " px=" + px);
                    }
                } catch (Throwable ignored) {}
            }
            if (bestPx < 32) {
                try {
                    String ddgUrl = "https://icons.duckduckgo.com/ip3/" + URLEncoder.encode(safeHost, "UTF-8") + ".ico";
                    byte[] raw = httpGetBytesFollowRedirects(ddgUrl, 3000, 262144);
                    byte[] png = normalizeValidBitmapToPng(raw, 16);
                    int px = getImageMaxDimension(png);
                    if (png != null && px > bestPx) {
                        best = png;
                        bestPx = px;
                        Log.i(TAG, "favicon hit [DDG-Fallback] host=" + safeHost + " px=" + px);
                    }
                } catch (Throwable ignored) {}
            }
        }

        // Tier 5: Samsung native WebContentFetcher.fetchOgImage (uncropped last resort if still tiny/missing)
        if (bestPx < 64) {
            byte[] ogBytes = tryFetchWithSamsungWebContentFetcher(targetUrl, "fetchOgImage", false);
            int ogPx = getImageMaxDimension(ogBytes);
            if (ogBytes != null && ogPx > bestPx) {
                best = ogBytes;
                bestPx = ogPx;
                Log.i(TAG, "favicon hit [WebContentFetcher:OG_IMAGE] host=" + safeHost + " px=" + ogPx);
            }
        }

        return best;
    }

    private static byte[] resolveIconHrefToPng(String iconHref) {
        if (iconHref == null || iconHref.isEmpty()) return null;
        try {
            String lower = iconHref.toLowerCase(Locale.US);
            if (lower.startsWith("data:image/svg+xml")) {
                int comma = iconHref.indexOf(',');
                if (comma > 0 && comma + 1 < iconHref.length()) {
                    String meta = lower.substring(0, comma);
                    String payload = iconHref.substring(comma + 1);
                    String svgText;
                    if (meta.contains(";base64")) {
                        byte[] decoded = android.util.Base64.decode(payload, android.util.Base64.DEFAULT);
                        svgText = new String(decoded, StandardCharsets.UTF_8);
                    } else {
                        svgText = URLDecoder.decode(payload, "UTF-8");
                    }
                    return renderSimpleSvgToPng(svgText);
                }
                return null;
            }
            if (lower.startsWith("data:image/")) {
                int comma = iconHref.indexOf(";base64,");
                if (comma > 0) {
                    byte[] raw = android.util.Base64.decode(iconHref.substring(comma + 8), android.util.Base64.DEFAULT);
                    return normalizeValidBitmapToPng(raw, 12);
                }
                return null;
            }
            byte[] raw = httpGetBytesFollowRedirects(iconHref, 4000, 524288);
            if (raw == null || raw.length < 16) return null;
            if (lower.endsWith(".svg") || lower.contains(".svg?")) {
                return renderSimpleSvgToPng(new String(raw, StandardCharsets.UTF_8));
            }
            String head = new String(raw, 0, Math.min(256, raw.length), StandardCharsets.UTF_8).trim().toLowerCase(Locale.US);
            if (head.startsWith("<svg") || (head.startsWith("<?xml") && head.contains("<svg"))) {
                return renderSimpleSvgToPng(new String(raw, StandardCharsets.UTF_8));
            }
            return normalizeValidBitmapToPng(raw, 12);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int parseSvgColor(String val, int fallback) {
        if (val == null) return fallback;
        val = val.trim();
        if (val.isEmpty() || "none".equalsIgnoreCase(val) || "transparent".equalsIgnoreCase(val)) return 0;
        if ("#fff".equalsIgnoreCase(val) || "white".equalsIgnoreCase(val)) return 0xFFFFFFFF;
        if ("#000".equalsIgnoreCase(val) || "black".equalsIgnoreCase(val)) return 0xFF000000;
        if (val.startsWith("#") && val.length() == 4) {
            char r = val.charAt(1), g = val.charAt(2), b = val.charAt(3);
            val = "#" + r + r + g + g + b + b;
        }
        try { return android.graphics.Color.parseColor(val); } catch (Throwable ignored) { return fallback; }
    }

    private static float parseSvgFloat(String s, float def) {
        if (s == null || s.isEmpty()) return def;
        try { return Float.parseFloat(s.replaceAll("[^0-9.+-]", "")); } catch (Throwable ignored) { return def; }
    }

    private static android.graphics.Path parseSvgPathData(String d) {
        android.graphics.Path path = new android.graphics.Path();
        if (d == null || d.isEmpty()) return path;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("([a-zA-Z])|([-+]?(?:\\d*\\.\\d+|\\d+))").matcher(d);
        char cmd = 0;
        float[] st = new float[]{0f, 0f, 0f, 0f}; // cx, cy, sx, sy
        java.util.ArrayList<Float> nums = new java.util.ArrayList<>();
        while (m.find()) {
            String tok = m.group();
            if (tok.length() == 1 && Character.isLetter(tok.charAt(0))) {
                if (cmd != 0) {
                    applySvgCmd(path, cmd, nums, st);
                }
                cmd = tok.charAt(0);
                nums.clear();
                if (cmd == 'Z' || cmd == 'z') {
                    path.close();
                    st[0] = st[2];
                    st[1] = st[3];
                    cmd = 0;
                }
            } else {
                try { nums.add(Float.parseFloat(tok)); } catch (Throwable ignored) {}
            }
        }
        if (cmd != 0) {
            applySvgCmd(path, cmd, nums, st);
        }
        return path;
    }

    private static void applySvgCmd(android.graphics.Path path, char cmd, java.util.List<Float> nums, float[] st) {
        int n = nums.size();
        boolean rel = Character.isLowerCase(cmd);
        char c = Character.toUpperCase(cmd);
        switch (c) {
            case 'M': {
                int i = 0;
                boolean first = true;
                while (i + 1 < n) {
                    float x = nums.get(i) + (rel ? st[0] : 0f);
                    float y = nums.get(i + 1) + (rel ? st[1] : 0f);
                    if (first) {
                        path.moveTo(x, y);
                        st[2] = x;
                        st[3] = y;
                        first = false;
                    } else {
                        path.lineTo(x, y);
                    }
                    st[0] = x;
                    st[1] = y;
                    i += 2;
                }
                break;
            }
            case 'L': {
                for (int i = 0; i + 1 < n; i += 2) {
                    float x = nums.get(i) + (rel ? st[0] : 0f);
                    float y = nums.get(i + 1) + (rel ? st[1] : 0f);
                    path.lineTo(x, y);
                    st[0] = x;
                    st[1] = y;
                }
                break;
            }
            case 'H': {
                for (int i = 0; i < n; i++) {
                    float x = nums.get(i) + (rel ? st[0] : 0f);
                    path.lineTo(x, st[1]);
                    st[0] = x;
                }
                break;
            }
            case 'V': {
                for (int i = 0; i < n; i++) {
                    float y = nums.get(i) + (rel ? st[1] : 0f);
                    path.lineTo(st[0], y);
                    st[1] = y;
                }
                break;
            }
            case 'C': {
                for (int i = 0; i + 5 < n; i += 6) {
                    float bx = rel ? st[0] : 0f;
                    float by = rel ? st[1] : 0f;
                    float x1 = nums.get(i) + bx, y1 = nums.get(i + 1) + by;
                    float x2 = nums.get(i + 2) + bx, y2 = nums.get(i + 3) + by;
                    float x = nums.get(i + 4) + bx, y = nums.get(i + 5) + by;
                    path.cubicTo(x1, y1, x2, y2, x, y);
                    st[0] = x;
                    st[1] = y;
                }
                break;
            }
            case 'Q': {
                for (int i = 0; i + 3 < n; i += 4) {
                    float bx = rel ? st[0] : 0f;
                    float by = rel ? st[1] : 0f;
                    float x1 = nums.get(i) + bx, y1 = nums.get(i + 1) + by;
                    float x = nums.get(i + 2) + bx, y = nums.get(i + 3) + by;
                    path.quadTo(x1, y1, x, y);
                    st[0] = x;
                    st[1] = y;
                }
                break;
            }
            default:
                break;
        }
    }

    private static byte[] renderSimpleSvgToPng(String svg) {
        if (svg == null || !svg.toLowerCase(Locale.US).contains("<svg")) return null;
        try {
            float vbW = 36f, vbH = 36f;
            java.util.regex.Matcher vbM = java.util.regex.Pattern.compile("viewBox=['\"]([^'\"]+)['\"]").matcher(svg);
            if (vbM.find()) {
                String[] parts = vbM.group(1).trim().split("[\\s,]+");
                if (parts.length >= 4) {
                    vbW = Math.max(1f, parseSvgFloat(parts[2], 36f));
                    vbH = Math.max(1f, parseSvgFloat(parts[3], 36f));
                }
            }
            int size = 128;
            Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas c = new android.graphics.Canvas(bmp);
            c.scale(size / vbW, size / vbH);

            // Collect simple linearGradient colors by id
            java.util.HashMap<String, int[]> grads = new java.util.HashMap<>();
            java.util.regex.Matcher gm = java.util.regex.Pattern.compile("<linearGradient([^>]*)>([\\s\\S]*?)</linearGradient>").matcher(svg);
            while (gm.find()) {
                String gid = extractHtmlAttr("<g " + gm.group(1) + ">", "id");
                if (gid != null) {
                    java.util.regex.Matcher sm = java.util.regex.Pattern.compile("stop-color=['\"]([^'\"]+)['\"]").matcher(gm.group(2));
                    int c1 = 0xFF1F242D, c2 = 0xFF2B313C;
                    if (sm.find()) c1 = parseSvgColor(sm.group(1), c1);
                    if (sm.find()) c2 = parseSvgColor(sm.group(1), c1);
                    grads.put(gid, new int[]{c1, c2});
                }
            }

            // Walk tags in document order: <g>, <rect>, <circle>, <path>
            float curTx = 0f, curTy = 0f;
            int curStroke = 0, curFill = 0xFFFFFFFF;
            float curSw = 1.5f;
            boolean hasAnyDraw = false;
            java.util.regex.Matcher tm = java.util.regex.Pattern.compile("<(g|rect|circle|path)([^>]*)>").matcher(svg);
            while (tm.find()) {
                String tag = tm.group(1).toLowerCase(Locale.US);
                String attrs = "<" + tag + " " + tm.group(2) + ">";
                String tr = extractHtmlAttr(attrs, "transform");
                if ("g".equals(tag)) {
                    if (tr != null && tr.contains("translate(")) {
                        String inner = tr.substring(tr.indexOf("translate(") + 10);
                        int cl = inner.indexOf(')');
                        if (cl > 0) {
                            String[] tp = inner.substring(0, cl).split("[\\s,]+");
                            if (tp.length >= 1) curTx = parseSvgFloat(tp[0], 0f);
                            if (tp.length >= 2) curTy = parseSvgFloat(tp[1], 0f);
                        }
                    }
                    String fAttr = extractHtmlAttr(attrs, "fill");
                    if (fAttr != null) curFill = parseSvgColor(fAttr, curFill);
                    String sAttr = extractHtmlAttr(attrs, "stroke");
                    if (sAttr != null) curStroke = parseSvgColor(sAttr, curStroke);
                    String swAttr = extractHtmlAttr(attrs, "stroke-width");
                    if (swAttr != null) curSw = parseSvgFloat(swAttr, curSw);
                    continue;
                }
                android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                String fAttr = extractHtmlAttr(attrs, "fill");
                int fillC = fAttr != null ? parseSvgColor(fAttr, 0) : curFill;
                if (fAttr != null && fAttr.startsWith("url(#")) {
                    String gid = fAttr.substring(5, fAttr.length() - 1);
                    int[] gc = grads.get(gid);
                    if (gc != null) {
                        paint.setShader(new android.graphics.LinearGradient(0, 0, vbW, vbH, gc[0], gc[1], android.graphics.Shader.TileMode.CLAMP));
                        fillC = 0xFF000000;
                    }
                }
                String sAttr = extractHtmlAttr(attrs, "stroke");
                int strokeC = sAttr != null ? parseSvgColor(sAttr, 0) : curStroke;
                float sw = parseSvgFloat(extractHtmlAttr(attrs, "stroke-width"), curSw);

                c.save();
                if (!"rect".equals(tag) || tr != null) c.translate(curTx, curTy);

                if ("rect".equals(tag)) {
                    float rx = parseSvgFloat(extractHtmlAttr(attrs, "x"), 0f);
                    float ry = parseSvgFloat(extractHtmlAttr(attrs, "y"), 0f);
                    float rw = parseSvgFloat(extractHtmlAttr(attrs, "width"), vbW);
                    float rh = parseSvgFloat(extractHtmlAttr(attrs, "height"), vbH);
                    float rr = parseSvgFloat(extractHtmlAttr(attrs, "rx"), 0f);
                    if (fillC != 0 || paint.getShader() != null) {
                        paint.setStyle(android.graphics.Paint.Style.FILL);
                        if (paint.getShader() == null) paint.setColor(fillC);
                        c.drawRoundRect(new android.graphics.RectF(rx, ry, rx + rw, ry + rh), rr, rr, paint);
                        hasAnyDraw = true;
                    }
                } else if ("circle".equals(tag)) {
                    float cxv = parseSvgFloat(extractHtmlAttr(attrs, "cx"), vbW / 2f);
                    float cyv = parseSvgFloat(extractHtmlAttr(attrs, "cy"), vbH / 2f);
                    float r = parseSvgFloat(extractHtmlAttr(attrs, "r"), vbW / 2f);
                    if (fillC != 0) {
                        paint.setStyle(android.graphics.Paint.Style.FILL);
                        paint.setColor(fillC);
                        c.drawCircle(cxv, cyv, r, paint);
                        hasAnyDraw = true;
                    }
                    if (strokeC != 0) {
                        paint.setStyle(android.graphics.Paint.Style.STROKE);
                        paint.setColor(strokeC);
                        paint.setStrokeWidth(sw);
                        c.drawCircle(cxv, cyv, r, paint);
                        hasAnyDraw = true;
                    }
                } else if ("path".equals(tag)) {
                    String d = extractHtmlAttr(attrs, "d");
                    android.graphics.Path p = buildSvgPath(d);
                    if (p != null && !p.isEmpty()) {
                        if (fillC != 0) {
                            paint.setStyle(android.graphics.Paint.Style.FILL);
                            paint.setColor(fillC);
                            c.drawPath(p, paint);
                            hasAnyDraw = true;
                        }
                        if (strokeC != 0) {
                            paint.setStyle(android.graphics.Paint.Style.STROKE);
                            paint.setColor(strokeC);
                            paint.setStrokeWidth(sw);
                            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                            paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                            c.drawPath(p, paint);
                            hasAnyDraw = true;
                        }
                    }
                }
                c.restore();
            }
            if (!hasAnyDraw) {
                bmp.recycle();
                return null;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.PNG, 95, baos);
            bmp.recycle();
            return baos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static android.graphics.Path buildSvgPath(String d) {
        if (d == null || d.isEmpty()) return null;
        android.graphics.Path path = new android.graphics.Path();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("([a-zA-Z])|([-+]?(?:\\d*\\.\\d+|\\d+))").matcher(d);
        java.util.ArrayList<String> tokens = new java.util.ArrayList<>();
        while (m.find()) tokens.add(m.group());
        float cx = 0f, cy = 0f, sx = 0f, sy = 0f;
        char cmd = 0;
        int i = 0;
        while (i < tokens.size()) {
            String t = tokens.get(i);
            if (t.length() == 1 && Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    path.close();
                    cx = sx; cy = sy;
                    continue;
                }
            }
            if (cmd == 0) { i++; continue; }
            try {
                boolean rel = Character.isLowerCase(cmd);
                char u = Character.toUpperCase(cmd);
                if (u == 'M' && i + 1 < tokens.size()) {
                    float x = Float.parseFloat(tokens.get(i++));
                    float y = Float.parseFloat(tokens.get(i++));
                    if (rel) { x += cx; y += cy; }
                    path.moveTo(x, y);
                    cx = sx = x; cy = sy = y;
                    cmd = rel ? 'l' : 'L';
                } else if (u == 'L' && i + 1 < tokens.size()) {
                    float x = Float.parseFloat(tokens.get(i++));
                    float y = Float.parseFloat(tokens.get(i++));
                    if (rel) { x += cx; y += cy; }
                    path.lineTo(x, y);
                    cx = x; cy = y;
                } else if (u == 'H' && i < tokens.size()) {
                    float x = Float.parseFloat(tokens.get(i++));
                    if (rel) x += cx;
                    path.lineTo(x, cy);
                    cx = x;
                } else if (u == 'V' && i < tokens.size()) {
                    float y = Float.parseFloat(tokens.get(i++));
                    if (rel) y += cy;
                    path.lineTo(cx, y);
                    cy = y;
                } else if (u == 'C' && i + 5 < tokens.size()) {
                    float x1 = Float.parseFloat(tokens.get(i++)), y1 = Float.parseFloat(tokens.get(i++));
                    float x2 = Float.parseFloat(tokens.get(i++)), y2 = Float.parseFloat(tokens.get(i++));
                    float x = Float.parseFloat(tokens.get(i++)), y = Float.parseFloat(tokens.get(i++));
                    if (rel) { x1 += cx; y1 += cy; x2 += cx; y2 += cy; x += cx; y += cy; }
                    path.cubicTo(x1, y1, x2, y2, x, y);
                    cx = x; cy = y;
                } else if (u == 'Q' && i + 3 < tokens.size()) {
                    float x1 = Float.parseFloat(tokens.get(i++)), y1 = Float.parseFloat(tokens.get(i++));
                    float x = Float.parseFloat(tokens.get(i++)), y = Float.parseFloat(tokens.get(i++));
                    if (rel) { x1 += cx; y1 += cy; x += cx; y += cy; }
                    path.quadTo(x1, y1, x, y);
                    cx = x; cy = y;
                } else {
                    i++;
                }
            } catch (Throwable e) {
                i++;
            }
        }
        return path;
    }

    private static byte[] normalizeValidBitmapToPng(byte[] raw, int minPx) {
        if (raw == null || raw.length < 32) return null;
        try {
            Bitmap bmp = BitmapFactory.decodeByteArray(raw, 0, raw.length);
            if (bmp == null) return null;
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            if (w < minPx && h < minPx) {
                bmp.recycle();
                return null;
            }
            if (w > 256 || h > 256) {
                float scale = 256f / Math.max(w, h);
                Bitmap scaled = Bitmap.createScaledBitmap(bmp, Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)), true);
                if (scaled != bmp) bmp.recycle();
                bmp = scaled;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.PNG, 95, baos);
            bmp.recycle();
            byte[] out = baos.toByteArray();
            return out.length > 32 ? out : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractIconHrefFromHtml(String html, String baseUrl) {
        if (html == null || html.isEmpty()) return null;
        String lower = html.toLowerCase(Locale.US);
        String bestHref = null;
        int bestScore = -1;
        int idx = 0;
        while ((idx = lower.indexOf("<link", idx)) != -1) {
            int end = lower.indexOf('>', idx);
            if (end == -1) break;
            String tag = html.substring(idx, end + 1);
            String tagLower = lower.substring(idx, end + 1);
            idx = end + 1;
            if (!tagLower.contains("icon")) continue;
            String rel = extractHtmlAttr(tag, "rel");
            if (rel == null) continue;
            String relLower = rel.toLowerCase(Locale.US);
            if (!relLower.contains("icon")) continue;
            String href = extractHtmlAttr(tag, "href");
            if (href == null || href.isEmpty()) continue;
            String hrefLower = href.toLowerCase(Locale.US);
            int score;
            if (hrefLower.startsWith("data:image/svg+xml") || hrefLower.endsWith(".svg") || hrefLower.contains(".svg?")) {
                score = 1;
            } else if (hrefLower.startsWith("data:image/")) {
                score = 2;
            } else {
                int sizeBonus = 0;
                String sizesAttr = extractHtmlAttr(tag, "sizes");
                if (sizesAttr != null) {
                    String sLow = sizesAttr.toLowerCase(Locale.US);
                    int xIdx = sLow.indexOf('x');
                    if (xIdx > 0) {
                        try {
                            int parsed = Integer.parseInt(sLow.substring(0, xIdx).replaceAll("[^0-9]", ""));
                            sizeBonus = Math.min(parsed, 512);
                        } catch (Throwable ignored) {}
                    }
                }
                score = (relLower.contains("apple-touch-icon") ? 400 : (hrefLower.contains(".png") ? 200 : 100)) + sizeBonus;
            }
            if (score > bestScore) {
                bestScore = score;
                bestHref = href;
            }
        }
        if (bestHref == null) return null;
        if (bestHref.regionMatches(true, 0, "data:", 0, 5)) return bestHref;
        try {
            return new java.net.URL(new java.net.URL(baseUrl), bestHref).toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractHtmlAttr(String tag, String attrName) {
        String lower = tag.toLowerCase(Locale.US);
        String needle = attrName + "=";
        int p = -1;
        int from = 0;
        while ((from = lower.indexOf(needle, from)) != -1) {
            if (from == 0 || Character.isWhitespace(lower.charAt(from - 1)) || lower.charAt(from - 1) == '<' || lower.charAt(from - 1) == ';') {
                p = from;
                break;
            }
            from += needle.length();
        }
        if (p == -1) return null;
        int valStart = p + attrName.length() + 1;
        while (valStart < tag.length() && Character.isWhitespace(tag.charAt(valStart))) valStart++;
        if (valStart >= tag.length()) return null;
        char quote = tag.charAt(valStart);
        if (quote == '"' || quote == '\'') {
            int valEnd = tag.indexOf(quote, valStart + 1);
            return valEnd > valStart ? tag.substring(valStart + 1, valEnd).trim() : null;
        }
        int valEnd = valStart;
        while (valEnd < tag.length() && !Character.isWhitespace(tag.charAt(valEnd)) && tag.charAt(valEnd) != '>') valEnd++;
        return tag.substring(valStart, valEnd).trim();
    }

    private static byte[] httpGetBytesFollowRedirects(String urlStr, int timeoutMs, int maxBytes) throws Exception {
        String current = urlStr;
        for (int hops = 0; hops < 4; hops++) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new java.net.URL(current).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(timeoutMs);
                conn.setReadTimeout(timeoutMs);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131.0");
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    if (loc == null || loc.isEmpty()) return null;
                    current = new java.net.URL(new java.net.URL(current), loc).toString();
                    continue;
                }
                if (code < 200 || code >= 300) return null;
                try (InputStream is = conn.getInputStream();
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    byte[] buf = new byte[8192];
                    int n;
                    int total = 0;
                    while ((n = is.read(buf)) > 0) {
                        int toWrite = Math.min(n, maxBytes - total);
                        if (toWrite > 0) {
                            baos.write(buf, 0, toWrite);
                            total += toWrite;
                        }
                        if (total >= maxBytes) break;
                    }
                    return baos.toByteArray();
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        return null;
    }

    private static void putFaviconRam(String host, byte[] data) {
        if (host == null || data == null) return;
        sFaviconRamCache.put(host, data);
    }

    private static byte[] readRawFileBytes(File f) {
        if (f == null || !f.isFile()) return null;
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream baos = new ByteArrayOutputStream((int) Math.min(f.length(), 256 * 1024))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) > 0) baos.write(buf, 0, n);
            return baos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    // --- Wallpaper Optimization (Downscale Once to Screen Size + JPEG 86) & Fetching ---

    /**
     * Reads a wallpaper stream, respects EXIF orientation, downscales once to screen resolution
     * (max ~1440-1920px), and writes an optimized JPEG (~150-300 KB) so Start Page decodes instantaneously.
     */
    public static void saveOptimizedWallpaper(Context ctx, InputStream rawStream, File dstFile) throws Exception {
        ByteArrayOutputStream rawBaos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = rawStream.read(buf)) > 0) {
            rawBaos.write(buf, 0, n);
        }
        saveOptimizedWallpaperBytes(ctx, rawBaos.toByteArray(), dstFile);
    }

    public static void saveOptimizedWallpaperBytes(Context ctx, byte[] rawBytes, File dstFile) throws Exception {
        if (rawBytes == null || rawBytes.length == 0 || dstFile == null) {
            throw new IllegalArgumentException("Empty wallpaper bytes");
        }
        byte[] finalBytes = optimizeWallpaperBytes(ctx, rawBytes);
        File tmpFile = new File(dstFile.getParentFile(), dstFile.getName() + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmpFile)) {
            fos.write(finalBytes);
            fos.flush();
        }
        if (!tmpFile.renameTo(dstFile)) {
            try (FileOutputStream fos = new FileOutputStream(dstFile)) {
                fos.write(finalBytes);
                fos.flush();
            }
            tmpFile.delete();
        }
    }

    private static byte[] optimizeWallpaperBytes(Context ctx, byte[] rawBytes) {
        try {
            int targetMax = 1440;
            if (ctx != null) {
                try {
                    DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
                    int screenLong = Math.max(dm.widthPixels, dm.heightPixels);
                    if (screenLong > 0) {
                        targetMax = Math.max(1440, Math.min(3200, screenLong));
                    }
                } catch (Throwable ignored) {}
            }

            int orientation = ExifInterface.ORIENTATION_NORMAL;
            try {
                ExifInterface exif = new ExifInterface(new ByteArrayInputStream(rawBytes));
                orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            } catch (Throwable ignored) {}

            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, bounds);
            int srcW = bounds.outWidth;
            int srcH = bounds.outHeight;
            if (srcW <= 0 || srcH <= 0) return rawBytes;

            // If image is already compact (<400 KB), within screen bounds, and normal orientation, keep verbatim
            if (rawBytes.length <= 900 * 1024
                    && Math.max(srcW, srcH) <= targetMax
                    && orientation == ExifInterface.ORIENTATION_NORMAL) {
                return rawBytes;
            }

            int sample = 1;
            while ((srcW / sample) > targetMax * 2 || (srcH / sample) > targetMax * 2) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, opts);
            if (bmp == null) return rawBytes;

            try {
                int w = bmp.getWidth();
                int h = bmp.getHeight();
                int longSide = Math.max(w, h);
                if (longSide > targetMax) {
                    float scale = (float) targetMax / (float) longSide;
                    int nw = Math.max(1, Math.round(w * scale));
                    int nh = Math.max(1, Math.round(h * scale));
                    Bitmap scaled = Bitmap.createScaledBitmap(bmp, nw, nh, true);
                    if (scaled != bmp) {
                        bmp.recycle();
                        bmp = scaled;
                    }
                }

                Matrix m = new Matrix();
                switch (orientation) {
                    case ExifInterface.ORIENTATION_ROTATE_90: m.postRotate(90f); break;
                    case ExifInterface.ORIENTATION_ROTATE_180: m.postRotate(180f); break;
                    case ExifInterface.ORIENTATION_ROTATE_270: m.postRotate(270f); break;
                    case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: m.preScale(-1f, 1f); break;
                    case ExifInterface.ORIENTATION_FLIP_VERTICAL: m.preScale(1f, -1f); break;
                    default: break;
                }
                if (!m.isIdentity()) {
                    Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                    if (rotated != bmp) {
                        bmp.recycle();
                        bmp = rotated;
                    }
                }

                ByteArrayOutputStream out = new ByteArrayOutputStream(256 * 1024);
                if (bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)) {
                    byte[] compressed = out.toByteArray();
                    if (compressed.length > 0 && compressed.length < rawBytes.length) {
                        return compressed;
                    }
                    if (orientation != ExifInterface.ORIENTATION_NORMAL && compressed.length > 0) {
                        return compressed;
                    }
                }
            } finally {
                if (bmp != null && !bmp.isRecycled()) {
                    bmp.recycle();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "optimizeWallpaperBytes fallback to raw", t);
        }
        return rawBytes;
    }

    private static final String[] BING_MARKETS = new String[] {
            "en-US", "ja-JP", "de-DE", "fr-FR", "zh-CN", "en-GB"
    };

    private static String extractBingStoryKey(String urlBase) {
        if (urlBase == null) return "";
        int ohr = urlBase.indexOf("OHR.");
        if (ohr >= 0) {
            int start = ohr + 4;
            int us = urlBase.indexOf('_', start);
            if (us > start) return urlBase.substring(start, us);
            return urlBase.substring(start);
        }
        return urlBase;
    }

    private static java.util.LinkedHashSet<String> readSeenStories(android.content.SharedPreferences sp) {
        java.util.LinkedHashSet<String> seenSet = new java.util.LinkedHashSet<>();
        String seenRaw = sp.getString("sbx_bing_seen_stories", "");
        if (seenRaw != null && !seenRaw.isEmpty()) {
            for (String s : seenRaw.split("\\|")) {
                if (!s.isEmpty()) seenSet.add(s);
            }
        }
        return seenSet;
    }

    private static void saveSeenStoriesAndLast(android.content.SharedPreferences sp,
                                               java.util.LinkedHashSet<String> seenSet,
                                               String storyKey) {
        if (storyKey != null && !storyKey.isEmpty()) {
            seenSet.remove(storyKey); // Move to most-recent position
            seenSet.add(storyKey);
        }
        while (seenSet.size() > SEEN_STORIES_MAX) {
            java.util.Iterator<String> it = seenSet.iterator();
            if (it.hasNext()) { it.next(); it.remove(); } else break;
        }
        StringBuilder sbSeen = new StringBuilder();
        for (String s : seenSet) {
            if (sbSeen.length() > 0) sbSeen.append('|');
            sbSeen.append(s);
        }
        android.content.SharedPreferences.Editor ed = sp.edit()
                .putString("sbx_bing_seen_stories", sbSeen.toString());
        if (storyKey != null && !storyKey.isEmpty()) {
            ed.putString("sbx_bing_last_story", storyKey);
        }
        ed.apply();
    }

    private static void notifyStartPageWallpaperUpdated(Context ctx) {
        try {
            SBrowserXPrefs.bumpStartPageWallpaperVersion(ctx);
            SBrowserXNativeStartPageView.invalidateWallpaperBitmapCache();
            SBrowserXHooks.refreshStartPageBackdropIfActive();
            SBrowserXNativeStartPageView.refreshAllAttachedViews();
        } catch (Throwable ignored) {}
    }

    public static boolean shouldAutoRefreshOnlineWallpaper(Context ctx) {
        if (ctx == null) return false;
        String interval = SBrowserXPrefs.getStartPageWallpaperInterval(ctx);
        if (WP_INTERVAL_MANUAL.equals(interval)) return false;
        if (WP_INTERVAL_LAUNCH.equals(interval)) return !sCheckedOnLaunch;
        long now = System.currentTimeMillis();
        long lastTs = SBrowserXPrefs.getStartPageOnlineWallpaperLastTs(ctx);
        if (WP_INTERVAL_6H.equals(interval)) {
            return lastTs <= 0L || (now - lastTs) >= 6L * 3600_000L;
        }
        if (WP_INTERVAL_12H.equals(interval)) {
            return lastTs <= 0L || (now - lastTs) >= 12L * 3600_000L;
        }
        // Default: daily (calendar day change)
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(now));
        String lastDate = SBrowserXPrefs.getStartPageOnlineWallpaperDate(ctx);
        return !today.equals(lastDate);
    }

    public static boolean fetchNextOnlineWallpaper(Context ctx, boolean advanceIndex) {
        if (ctx == null) return false;
        try {
            sCheckedOnLaunch = true;
            android.content.SharedPreferences sp = SBrowserXPrefs.prefs(ctx);
            String lastStory = sp.getString("sbx_bing_last_story", "");
            java.util.LinkedHashSet<String> seenSet = readSeenStories(sp);
            String source = SBrowserXPrefs.getStartPageOnlineWallpaperSource(ctx);

            BingWallpaperEntry chosen = null;
            if (ONLINE_SRC_MIX.equals(source)) {
                String[] order = new String[] { ONLINE_SRC_BING, ONLINE_SRC_SPOTLIGHT, ONLINE_SRC_NASA };
                int cursor = SBrowserXPrefs.getStartPageOnlineWallpaperMixCursor(ctx) % order.length;
                String todayCompact = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
                // Cache fetched lists so Pass 1 and Pass 2 never hit the network twice
                java.util.List<BingWallpaperEntry>[] cachedLists = new java.util.List[order.length];
                // Pass 1: prioritize any unseen wallpaper published today (starting from mixCursor)
                if (advanceIndex) {
                    for (int step = 0; step < order.length; step++) {
                        int idx = (cursor + step) % order.length;
                        cachedLists[idx] = fetchCandidatesForSource(ctx, order[idx]);
                        BingWallpaperEntry todayCand = pickFromList(cachedLists[idx], lastStory, seenSet, true, todayCompact);
                        if (todayCand != null) {
                            chosen = todayCand;
                            SBrowserXPrefs.setStartPageOnlineWallpaperMixCursor(ctx, (idx + 1) % order.length);
                            break;
                        }
                    }
                }
                // Pass 2: normal Mix cycle (Bing -> Spotlight -> NASA), picking freshest unseen
                if (chosen == null) {
                    for (int step = 0; step < order.length; step++) {
                        int idx = (cursor + step) % order.length;
                        if (cachedLists[idx] == null) {
                            cachedLists[idx] = fetchCandidatesForSource(ctx, order[idx]);
                        }
                        BingWallpaperEntry cand = pickFromList(cachedLists[idx], lastStory, seenSet, advanceIndex, null);
                        if (cand != null) {
                            chosen = cand;
                            SBrowserXPrefs.setStartPageOnlineWallpaperMixCursor(ctx, (idx + 1) % order.length);
                            break;
                        }
                    }
                }
            } else {
                chosen = pickFromList(fetchCandidatesForSource(ctx, source), lastStory, seenSet, advanceIndex, null);
            }

            if (chosen == null) {
                Log.i(TAG, "No unseen fresh online wallpaper available for source=" + source);
                return false;
            }

            byte[] bytes = downloadBestWallpaperBytes(chosen);
            if (bytes == null) return false;

            File outFile = getOnlineWallpaperFile(ctx);
            saveOptimizedWallpaperBytes(ctx, bytes, outFile);
            invalidateWallpaperCache();

            saveSeenStoriesAndLast(sp, seenSet, chosen.storyKey);
            long now = System.currentTimeMillis();
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(now));
            SBrowserXPrefs.setStartPageOnlineWallpaperDate(ctx, today);
            SBrowserXPrefs.setStartPageOnlineWallpaperLastTs(ctx, now);
            notifyStartPageWallpaperUpdated(ctx);
            Log.i(TAG, "Online wallpaper updated: source=" + chosen.source + " key=" + chosen.storyKey);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "fetchNextOnlineWallpaper failed", t);
            return false;
        }
    }

    private static java.util.List<BingWallpaperEntry> fetchCandidatesForSource(Context ctx, String source) {
        if (ONLINE_SRC_SPOTLIGHT.equals(source)) {
            return fetchSpotlightEntries(20);
        }
        if (ONLINE_SRC_NASA.equals(source)) {
            return fetchNasaEntries(20);
        }
        // Fresh-first: idx=0 only, sorted newest startdate DESC
        return fetchBingEntriesSorted(ctx, 16, false);
    }

    private static BingWallpaperEntry pickFromList(java.util.List<BingWallpaperEntry> candidates,
                                                   String lastStory,
                                                   java.util.LinkedHashSet<String> seenSet,
                                                   boolean skipSeen,
                                                   String requireSortKey) {
        if (candidates == null) return null;
        for (BingWallpaperEntry e : candidates) {
            if (e == null || e.storyKey == null || e.storyKey.isEmpty()) continue;
            if (requireSortKey != null && !requireSortKey.equals(e.sortKey)) continue;
            if (!skipSeen) return e;
            if (!e.storyKey.equals(lastStory) && !seenSet.contains(e.storyKey)) {
                return e;
            }
        }
        return null;
    }

    public static final class BingWallpaperEntry {
        public final String storyKey;
        public final String title;
        public final String copyright;
        public final String dateFormatted;
        public final String previewUrl;
        public final String uhdUrl;
        public final String source;
        final String sortKey;

        public BingWallpaperEntry(String storyKey, String title, String copyright,
                                  String dateFormatted, String previewUrl, String uhdUrl) {
            this(storyKey, title, copyright, dateFormatted, previewUrl, uhdUrl, ONLINE_SRC_BING, "");
        }

        public BingWallpaperEntry(String storyKey, String title, String copyright,
                                  String dateFormatted, String previewUrl, String uhdUrl,
                                  String source, String sortKey) {
            this.storyKey = storyKey;
            this.title = title;
            this.copyright = copyright;
            this.dateFormatted = dateFormatted;
            this.previewUrl = previewUrl;
            this.uhdUrl = uhdUrl;
            this.source = source != null ? source : ONLINE_SRC_BING;
            this.sortKey = sortKey != null ? sortKey : "";
        }
    }

    private static java.util.List<BingWallpaperEntry> fetchBingEntriesSorted(
            Context ctx, int maxCount, boolean includeArchivePages) {
        java.util.ArrayList<BingWallpaperEntry> result = new java.util.ArrayList<>();
        if (ctx == null) return result;
        java.util.LinkedHashSet<String> seenKeys = new java.util.LinkedHashSet<>();
        java.util.ArrayList<String> markets = new java.util.ArrayList<>();
        Locale def = Locale.getDefault();
        String lang = def.getLanguage();
        String country = def.getCountry();
        if (lang != null && !lang.isEmpty()) {
            String tag = (country != null && !country.isEmpty()) ? (lang + "-" + country) : lang;
            markets.add(tag);
        }
        if (includeArchivePages) {
            for (String m : BING_MARKETS) {
                if (!markets.contains(m)) markets.add(m);
            }
        } else {
            if (!markets.contains("en-US")) markets.add("en-US");
        }
        int pages = includeArchivePages ? 2 : 1;
        SimpleDateFormat inFmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
        SimpleDateFormat outFmt = new SimpleDateFormat("d MMM yyyy", def);
        for (String mkt : markets) {
            for (int page = 0; page < pages; page++) {
                int idxOffset = page * 8;
                try {
                    String apiUrl = "https://www.bing.com/HPImageArchive.aspx?format=js&idx="
                            + idxOffset + "&n=8&mkt=" + URLEncoder.encode(mkt, "UTF-8");
                    String jsonStr = httpGetString(apiUrl, 6000);
                    JSONObject root = new JSONObject(jsonStr);
                    JSONArray images = root.optJSONArray("images");
                    if (images == null) continue;
                    for (int i = 0; i < images.length(); i++) {
                        JSONObject imgObj = images.optJSONObject(i);
                        if (imgObj == null) continue;
                        String candRel = imgObj.optString("url", "");
                        String candBase = imgObj.optString("urlbase", candRel);
                        String storyKey = extractBingStoryKey(candBase);
                        if (candRel.isEmpty() || storyKey.isEmpty() || !seenKeys.add(storyKey)) continue;
                        String title = imgObj.optString("title", "").trim();
                        String copyright = imgObj.optString("copyright", "").trim();
                        String startDateRaw = imgObj.optString("startdate", "").trim();
                        String dateFormatted = startDateRaw;
                        if (startDateRaw.length() == 8) {
                            try {
                                Date d = inFmt.parse(startDateRaw);
                                if (d != null) dateFormatted = outFmt.format(d);
                            } catch (Throwable ignored) {}
                        }
                        if (title.isEmpty() && !copyright.isEmpty()) {
                            int paren = copyright.indexOf(" (");
                            title = paren > 0 ? copyright.substring(0, paren).trim() : copyright;
                        }
                        String previewUrl;
                        if (!candBase.isEmpty() && candBase.startsWith("/")) {
                            previewUrl = "https://www.bing.com" + candBase + "_1080x1920.jpg";
                        } else {
                            previewUrl = candRel.startsWith("http") ? candRel : ("https://www.bing.com" + candRel);
                        }
                        String uhdUrl;
                        if (!candBase.isEmpty()) {
                            uhdUrl = candBase.startsWith("http")
                                    ? (candBase + "_UHD.jpg")
                                    : ("https://www.bing.com" + candBase + "_UHD.jpg");
                        } else {
                            uhdUrl = candRel.startsWith("http") ? candRel : ("https://www.bing.com" + candRel);
                        }
                        result.add(new BingWallpaperEntry(
                                storyKey, title, copyright, dateFormatted, previewUrl, uhdUrl,
                                ONLINE_SRC_BING, startDateRaw));
                    }
                } catch (Throwable ignored) {}
            }
            if (result.size() >= maxCount && !includeArchivePages) break;
        }
        // Sort newest startdate DESC so fresh photos always come first!
        java.util.Collections.sort(result, (a, b) -> b.sortKey.compareTo(a.sortKey));
        if (result.size() > maxCount) {
            return new java.util.ArrayList<>(result.subList(0, maxCount));
        }
        return result;
    }

    private static java.util.List<BingWallpaperEntry> fetchSpotlightEntries(int maxCount) {
        java.util.ArrayList<BingWallpaperEntry> result = new java.util.ArrayList<>();
        try {
            int n = Math.max(8, Math.min(30, maxCount));
            String jsonStr = httpGetString("https://peapix.com/spotlight/feed?n=" + n, 7000);
            JSONArray arr = new JSONArray(jsonStr);
            java.util.LinkedHashSet<String> seenKeys = new java.util.LinkedHashSet<>();
            for (int i = 0; i < arr.length() && result.size() < maxCount; i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String imageUrl = obj.optString("imageUrl", "").trim();
                String fullUrl = obj.optString("fullUrl", imageUrl).trim();
                String thumbUrl = obj.optString("thumbUrl", fullUrl).trim();
                String pageUrl = obj.optString("pageUrl", "").trim();
                if (imageUrl.isEmpty() && fullUrl.isEmpty()) continue;
                String id = pageUrl;
                int slash = pageUrl.lastIndexOf('/');
                if (slash >= 0 && slash + 1 < pageUrl.length()) {
                    id = pageUrl.substring(slash + 1);
                }
                if (id.isEmpty()) {
                    id = Integer.toHexString((imageUrl.isEmpty() ? fullUrl : imageUrl).hashCode());
                }
                String storyKey = "spotlight_" + id;
                if (!seenKeys.add(storyKey)) continue;
                String title = obj.optString("title", "").trim();
                String copyright = obj.optString("copyright", "").trim();
                result.add(new BingWallpaperEntry(
                        storyKey,
                        title,
                        copyright,
                        "Windows Spotlight",
                        thumbUrl.isEmpty() ? fullUrl : thumbUrl,
                        imageUrl.isEmpty() ? fullUrl : imageUrl,
                        ONLINE_SRC_SPOTLIGHT,
                        ""));
            }
        } catch (Throwable t) {
            Log.w(TAG, "fetchSpotlightEntries failed", t);
        }
        return result;
    }

    private static java.util.List<BingWallpaperEntry> fetchNasaEntries(int maxCount) {
        java.util.ArrayList<BingWallpaperEntry> result = new java.util.ArrayList<>();
        try {
            String xml = httpGetString("https://www.nasa.gov/feeds/iotd-feed/", 8000);
            if (xml == null || xml.isEmpty()) return result;
            org.xmlpull.v1.XmlPullParser parser = android.util.Xml.newPullParser();
            parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
            parser.setInput(new java.io.StringReader(xml));
            SimpleDateFormat rssIn = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US);
            SimpleDateFormat outFmt = new SimpleDateFormat("d MMM yyyy", Locale.getDefault());
            SimpleDateFormat sortFmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
            java.util.LinkedHashSet<String> seenKeys = new java.util.LinkedHashSet<>();

            boolean inItem = false;
            String tag = "";
            String title = "";
            String desc = "";
            String pubDate = "";
            String imgUrl = "";

            int event = parser.getEventType();
            while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT && result.size() < maxCount) {
                if (event == org.xmlpull.v1.XmlPullParser.START_TAG) {
                    tag = parser.getName();
                    if ("item".equalsIgnoreCase(tag)) {
                        inItem = true;
                        title = "";
                        desc = "";
                        pubDate = "";
                        imgUrl = "";
                    } else if (inItem && "enclosure".equalsIgnoreCase(tag)) {
                        String type = parser.getAttributeValue(null, "type");
                        String url = parser.getAttributeValue(null, "url");
                        if (url != null && !url.isEmpty()
                                && (type == null || type.isEmpty() || type.startsWith("image/"))) {
                            imgUrl = url.trim();
                        }
                    }
                } else if (event == org.xmlpull.v1.XmlPullParser.TEXT && inItem) {
                    String text = parser.getText();
                    if (text != null) {
                        if ("title".equalsIgnoreCase(tag)) title += text;
                        else if ("description".equalsIgnoreCase(tag)) desc += text;
                        else if ("pubDate".equalsIgnoreCase(tag)) pubDate += text;
                    }
                } else if (event == org.xmlpull.v1.XmlPullParser.END_TAG) {
                    String endTag = parser.getName();
                    if ("item".equalsIgnoreCase(endTag) && inItem) {
                        inItem = false;
                        if (!imgUrl.isEmpty()) {
                            String slug = imgUrl;
                            int q = slug.indexOf('?');
                            if (q > 0) slug = slug.substring(0, q);
                            int sl = slug.lastIndexOf('/');
                            if (sl >= 0 && sl + 1 < slug.length()) slug = slug.substring(sl + 1);
                            String storyKey = "nasa_" + slug.replaceAll("[^A-Za-z0-9_\\-]", "_");
                            if (seenKeys.add(storyKey)) {
                                String cleanDesc = desc.replaceAll("<[^>]*>", " ")
                                        .replaceAll("\\s+", " ").trim();
                                String dateFormatted = "NASA";
                                String sortKey = "";
                                try {
                                    Date d = rssIn.parse(pubDate.trim());
                                    if (d != null) {
                                        dateFormatted = outFmt.format(d);
                                        sortKey = sortFmt.format(d);
                                    }
                                } catch (Throwable ignored) {}
                                result.add(new BingWallpaperEntry(
                                        storyKey,
                                        title.trim(),
                                        cleanDesc,
                                        dateFormatted,
                                        imgUrl,
                                        imgUrl,
                                        ONLINE_SRC_NASA,
                                        sortKey));
                            }
                        }
                    }
                    tag = "";
                }
                event = parser.next();
            }
        } catch (Throwable t) {
            Log.w(TAG, "fetchNasaEntries failed", t);
        }
        return result;
    }

    public static java.util.List<BingWallpaperEntry> fetchOnlineWallpaperGallery(
            Context ctx, String source, int maxCount) {
        if (ONLINE_SRC_SPOTLIGHT.equals(source)) {
            return fetchSpotlightEntries(maxCount);
        }
        if (ONLINE_SRC_NASA.equals(source)) {
            return fetchNasaEntries(maxCount);
        }
        if (ONLINE_SRC_MIX.equals(source)) {
            int perSource = Math.max(6, (maxCount + 2) / 3);
            java.util.List<BingWallpaperEntry> bing = fetchBingEntriesSorted(ctx, perSource, true);
            java.util.List<BingWallpaperEntry> spot = fetchSpotlightEntries(perSource);
            java.util.List<BingWallpaperEntry> nasa = fetchNasaEntries(perSource);
            java.util.ArrayList<BingWallpaperEntry> mixed = new java.util.ArrayList<>();
            int maxLen = Math.max(bing.size(), Math.max(spot.size(), nasa.size()));
            for (int i = 0; i < maxLen && mixed.size() < maxCount; i++) {
                if (i < bing.size() && mixed.size() < maxCount) mixed.add(bing.get(i));
                if (i < spot.size() && mixed.size() < maxCount) mixed.add(spot.get(i));
                if (i < nasa.size() && mixed.size() < maxCount) mixed.add(nasa.get(i));
            }
            return mixed;
        }
        return fetchBingEntriesSorted(ctx, maxCount, true);
    }

    public static java.util.List<BingWallpaperEntry> fetchBingWallpaperGallery(Context ctx, int maxCount) {
        return fetchOnlineWallpaperGallery(ctx, SBrowserXPrefs.getStartPageOnlineWallpaperSource(ctx), maxCount);
    }

    public static byte[] fetchPreviewBytes(String urlStr) {
        if (urlStr == null || urlStr.isEmpty()) return null;
        try {
            return httpGetBytes(urlStr, 8000);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] downloadBestWallpaperBytes(BingWallpaperEntry entry) {
        if (entry == null) return null;
        byte[] bytes = null;
        if (entry.uhdUrl != null && !entry.uhdUrl.isEmpty()) {
            try {
                byte[] uhd = httpGetBytes(entry.uhdUrl, 12000);
                if (uhd != null && uhd.length >= 16384) bytes = uhd;
            } catch (Throwable ignored) {}
        }
        if (bytes == null && entry.previewUrl != null && !entry.previewUrl.isEmpty()) {
            try {
                bytes = httpGetBytes(entry.previewUrl, 12000);
            } catch (Throwable ignored) {}
        }
        return (bytes != null && bytes.length >= 1024) ? bytes : null;
    }

    public static boolean applyOnlineWallpaperEntry(Context ctx, BingWallpaperEntry entry) {
        if (ctx == null || entry == null) return false;
        try {
            byte[] bytes = downloadBestWallpaperBytes(entry);
            if (bytes == null) return false;
            File outFile = getOnlineWallpaperFile(ctx);
            saveOptimizedWallpaperBytes(ctx, bytes, outFile);
            invalidateWallpaperCache();

            android.content.SharedPreferences sp = SBrowserXPrefs.prefs(ctx);
            java.util.LinkedHashSet<String> seenSet = readSeenStories(sp);
            saveSeenStoriesAndLast(sp, seenSet, entry.storyKey);

            sCheckedOnLaunch = true;
            SBrowserXPrefs.setStartPageWallpaperMode(ctx, WALLPAPER_ONLINE);
            long now = System.currentTimeMillis();
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(now));
            SBrowserXPrefs.setStartPageOnlineWallpaperDate(ctx, today);
            SBrowserXPrefs.setStartPageOnlineWallpaperLastTs(ctx, now);
            notifyStartPageWallpaperUpdated(ctx);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "applyOnlineWallpaperEntry failed", t);
            return false;
        }
    }

    public static boolean saveBingWallpaperToGallery(Context ctx, BingWallpaperEntry entry) {
        if (ctx == null || entry == null) return false;
        try {
            byte[] bytes = downloadBestWallpaperBytes(entry);
            if (bytes == null) return false;
            String safeKey = entry.storyKey != null
                    ? entry.storyKey.replaceAll("[^A-Za-z0-9_\\-]", "_")
                    : String.valueOf(System.currentTimeMillis());
            if (safeKey.isEmpty()) safeKey = String.valueOf(System.currentTimeMillis());
            String fileName = "SBrowserX_" + safeKey + ".jpg";
            ContentResolver resolver = ctx.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SBrowserX");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return false;
            try (OutputStream os = resolver.openOutputStream(uri)) {
                if (os == null) return false;
                os.write(bytes);
                os.flush();
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "saveBingWallpaperToGallery failed", t);
            return false;
        }
    }

    public static void onBrowserActivityResume(Context ctx) {
        if (ctx == null) return;
        int id = System.identityHashCode(ctx);
        if (sLastLaunchActivityId != 0 && sLastLaunchActivityId != id) {
            sCheckedOnLaunch = false;
        }
        sLastLaunchActivityId = id;
        triggerOnlineWallpaperCheckAsync(ctx);
    }

    public static void triggerOnlineWallpaperCheckAsync(Context ctx) {
        if (ctx == null) return;
        if (!WALLPAPER_ONLINE.equals(SBrowserXPrefs.getStartPageWallpaperMode(ctx))) return;
        if (!shouldAutoRefreshOnlineWallpaper(ctx)) return;
        if (sDailyRefreshing.compareAndSet(false, true)) {
            final Context appCtx = ctx.getApplicationContext();
            sExecutor.execute(() -> {
                try { fetchNextOnlineWallpaper(appCtx, true); } finally { sDailyRefreshing.set(false); }
            });
        }
    }

    private static byte[] loadWallpaperBytes(Context ctx) {
        if (ctx == null) return null;
        String mode = SBrowserXPrefs.getStartPageWallpaperMode(ctx);
        if (WALLPAPER_LOCAL.equals(mode)) {
            return readFileBytesCached(ctx, getLocalWallpaperFile(ctx));
        }
        if (WALLPAPER_SAMSUNG.equals(mode)) {
            return readFileBytesCached(ctx, getSamsungWallpaperFile(ctx));
        }
        if (WALLPAPER_ONLINE.equals(mode)) {
            File f = getOnlineWallpaperFile(ctx);
            if (f.exists() && f.length() > 0L) {
                // Serve cached bytes immediately and refresh async if due (live-swaps Start Page on completion!)
                triggerOnlineWallpaperCheckAsync(ctx);
                return readFileBytesCached(ctx, f);
            }
            fetchNextOnlineWallpaper(ctx, false);
            return readFileBytesCached(ctx, f);
        }
        return null;
    }

    private static byte[] readFileBytesCached(Context ctx, File f) {
        if (f == null || !f.exists()) return null;
        String key = f.getAbsolutePath() + ":" + f.lastModified() + ":" + f.length();
        byte[] cached = sCachedWpBytes;
        if (cached != null && key.equals(sCachedWpBytesKey)) {
            return cached;
        }
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream baos = new ByteArrayOutputStream((int) Math.min(f.length(), 1024 * 1024))) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = fis.read(buf)) > 0) baos.write(buf, 0, n);
            byte[] bytes = baos.toByteArray();

            // One-time auto-downscale for existing oversized (>650 KB) wallpapers already saved on disk
            if (bytes.length > AUTO_OPTIMIZE_THRESHOLD_BYTES) {
                try {
                    byte[] optimized = optimizeWallpaperBytes(ctx, bytes);
                    if (optimized.length > 0 && optimized.length < bytes.length) {
                        bytes = optimized;
                        File tmp = new File(f.getParentFile(), f.getName() + ".opt.tmp");
                        try (FileOutputStream fos = new FileOutputStream(tmp)) {
                            fos.write(bytes);
                            fos.flush();
                        }
                        if (!tmp.renameTo(f)) {
                            try (FileOutputStream fos = new FileOutputStream(f)) {
                                fos.write(bytes);
                                fos.flush();
                            }
                            tmp.delete();
                        }
                        key = f.getAbsolutePath() + ":" + f.lastModified() + ":" + f.length();
                    }
                } catch (Throwable ignored) {}
            }

            sCachedWpBytesKey = key;
            sCachedWpBytes = bytes;
            return bytes;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // --- Open-Meteo Weather Engine (Free, No API Key, Russian & English City Support) ---

    private static boolean isWeatherCacheFresh(Context ctx) {
        if (ctx == null) return false;
        if (sCachedWeatherJson == null) getCachedWeatherJson(ctx);
        if (sCachedWeatherJson == null) return false;
        String cityPref = SBrowserXPrefs.getStartPageWeatherCity(ctx).trim();
        String unit = SBrowserXPrefs.getStartPageWeatherUnit(ctx);
        String lang = SBrowserXStrings.getAppLang().startsWith("ru") ? "ru" : "en";
        String cacheKey = cityPref + "|" + unit + "|" + lang;
        return cacheKey.equals(sCachedWeatherKey)
                && (System.currentTimeMillis() - sCachedWeatherTs) < WEATHER_CACHE_TTL_MS;
    }

    private static String fetchWeatherJson(Context ctx) {
        if (ctx == null || !SBrowserXPrefs.isStartPageWeatherEnabled(ctx)) {
            return "{\"enabled\":false}";
        }
        String cityPref = SBrowserXPrefs.getStartPageWeatherCity(ctx).trim();
        String unit = SBrowserXPrefs.getStartPageWeatherUnit(ctx);
        String lang = SBrowserXStrings.getAppLang().startsWith("ru") ? "ru" : "en";
        String cacheKey = cityPref + "|" + unit + "|" + lang;
        long now = System.currentTimeMillis();
        if (sCachedWeatherJson != null && cacheKey.equals(sCachedWeatherKey) && (now - sCachedWeatherTs) < WEATHER_CACHE_TTL_MS) {
            return sCachedWeatherJson;
        }

        try {
            double lat = 0.0;
            double lon = 0.0;
            String displayCity = cityPref;
            boolean resolved = false;

            if (!cityPref.isEmpty()) {
                String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name="
                        + URLEncoder.encode(cityPref, "UTF-8")
                        + "&count=1&language=" + lang + "&format=json";
                JSONObject geo = new JSONObject(httpGetString(geoUrl, 6000));
                JSONArray results = geo.optJSONArray("results");
                if (results != null && results.length() > 0) {
                    JSONObject first = results.getJSONObject(0);
                    lat = first.getDouble("latitude");
                    lon = first.getDouble("longitude");
                    displayCity = first.optString("name", cityPref);
                    resolved = true;
                }
            }

            if (!resolved) {
                // Automatic IP geolocation fallback (no GPS permission needed)
                JSONObject ipGeo = new JSONObject(httpGetString("https://ipwho.is/", 6000));
                if (ipGeo.optBoolean("success", false)) {
                    lat = ipGeo.getDouble("latitude");
                    lon = ipGeo.getDouble("longitude");
                    displayCity = ipGeo.optString("city", "");
                    resolved = true;
                }
            }

            if (!resolved) {
                return "{\"error\":\"location\"}";
            }

            String tempUnitParam = "F".equalsIgnoreCase(unit) ? "&temperature_unit=fahrenheit" : "";
            String wxUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + lat
                    + "&longitude=" + lon
                    + "&current=temperature_2m,apparent_temperature,weather_code,is_day"
                    + "&hourly=temperature_2m,weather_code,is_day"
                    + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                    + "&timezone=auto&forecast_days=5&forecast_hours=18" + tempUnitParam;
            JSONObject wx = new JSONObject(httpGetString(wxUrl, 6000));
            JSONObject cur = wx.getJSONObject("current");
            JSONObject daily = wx.optJSONObject("daily");
            JSONObject hourly = wx.optJSONObject("hourly");

            JSONObject out = new JSONObject();
            out.put("enabled", true);
            out.put("city", displayCity);
            out.put("temp", Math.round(cur.getDouble("temperature_2m")));
            out.put("feels", Math.round(cur.getDouble("apparent_temperature")));
            out.put("code", cur.optInt("weather_code", 0));
            out.put("isDay", cur.optInt("is_day", 1) == 1);
            out.put("unit", "F".equalsIgnoreCase(unit) ? "°F" : "°C");
            if (hourly != null) {
                JSONArray hTime = hourly.optJSONArray("time");
                JSONArray hTemp = hourly.optJSONArray("temperature_2m");
                JSONArray hCode = hourly.optJSONArray("weather_code");
                JSONArray hDay = hourly.optJSONArray("is_day");
                if (hTime != null && hTemp != null && hCode != null) {
                    JSONArray hOut = new JSONArray();
                    int hLen = Math.min(hTime.length(), Math.min(hTemp.length(), hCode.length()));
                    for (int i = 2; i < hLen && hOut.length() < 5; i += 2) {
                        String ts = hTime.optString(i, "");
                        int tIdx = ts.indexOf('T');
                        String hhmm = (tIdx >= 0 && tIdx + 6 <= ts.length()) ? ts.substring(tIdx + 1, tIdx + 6) : ts;
                        JSONObject item = new JSONObject();
                        item.put("t", hhmm);
                        item.put("temp", Math.round(hTemp.optDouble(i, 0)));
                        item.put("code", hCode.optInt(i, 0));
                        item.put("isDay", hDay == null || hDay.optInt(i, 1) == 1);
                        hOut.put(item);
                    }
                    out.put("hourly", hOut);
                }
            }
            if (daily != null) {
                JSONArray dTime = daily.optJSONArray("time");
                JSONArray dCode = daily.optJSONArray("weather_code");
                JSONArray maxArr = daily.optJSONArray("temperature_2m_max");
                JSONArray minArr = daily.optJSONArray("temperature_2m_min");
                if (maxArr != null && maxArr.length() > 0) out.put("hi", Math.round(maxArr.getDouble(0)));
                if (minArr != null && minArr.length() > 0) out.put("lo", Math.round(minArr.getDouble(0)));
                if (dTime != null && maxArr != null && minArr != null) {
                    JSONArray dOut = new JSONArray();
                    int dLen = Math.min(dTime.length(), Math.min(maxArr.length(), minArr.length()));
                    for (int i = 0; i < dLen && dOut.length() < 5; i++) {
                        JSONObject item = new JSONObject();
                        item.put("d", dTime.optString(i, ""));
                        item.put("code", dCode != null ? dCode.optInt(i, 0) : 0);
                        item.put("hi", Math.round(maxArr.optDouble(i, 0)));
                        item.put("lo", Math.round(minArr.optDouble(i, 0)));
                        dOut.put(item);
                    }
                    out.put("daily", dOut);
                }
            }

            String resStr = out.toString();
            sCachedWeatherJson = resStr;
            sCachedWeatherKey = cacheKey;
            sCachedWeatherTs = now;
            try {
                Context appCtx = ctx.getApplicationContext();
                sLastWxAppCtx = appCtx;
                appCtx.getSharedPreferences(WX_DISK_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putString("json", resStr)
                        .putString("key", cacheKey)
                        .putLong("ts", now)
                        .apply();
            } catch (Throwable ignored) {}
            return resStr;
        } catch (Throwable t) {
            Log.w(TAG, "fetchWeatherJson failed", t);
            return "{\"error\":\"network\"}";
        }
    }

    private static String httpGetString(String urlStr, int timeoutMs) throws Exception {
        byte[] b = httpGetBytes(urlStr, timeoutMs);
        return b != null ? new String(b, StandardCharsets.UTF_8) : "";
    }

    private static byte[] httpGetBytes(String urlStr, int timeoutMs) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new java.net.URL(urlStr).openConnection();
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131.0");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            try (InputStream is = conn.getInputStream();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) baos.write(buf, 0, n);
                return baos.toByteArray();
            }
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // --- Handcrafted Ultra-Clean Start Page HTML/CSS/JS ---

}

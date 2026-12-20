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
import java.util.concurrent.ConcurrentHashMap;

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
    private static final ConcurrentHashMap<String, byte[]> sFaviconRamCache =
            new ConcurrentHashMap<>();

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
        if (safeHost.isEmpty() || safeHost.startsWith(".") || safeHost.contains("..")) return null;
        return safeHost;
    }

    public static synchronized void ensureStarted(Context ctx) {
        if (ctx != null) {
            sAppCtx = ctx.getApplicationContext();
            SBrowserXNativeStartPageView.prewarmWallpaper(sAppCtx);
        }
    }

    private static ServerSocket bindLoopbackSocket() {
        try {
            InetAddress lo = InetAddress.getByAddress(new byte[] {127, 0, 0, 1});
            for (int attempt = 0; attempt < 5; attempt++) {
                ServerSocket ss = null;
                try {
                    ss = new ServerSocket();
                    ss.setReuseAddress(true);
                    ss.bind(new java.net.InetSocketAddress(lo, PREFERRED_PORT), 64);
                    sPort = PREFERRED_PORT;
                    return ss;
                } catch (Throwable busy) {
                    if (ss != null) try { ss.close(); } catch (Throwable ignored) {}
                    if (attempt < 4) {
                        try { Thread.sleep(40L); } catch (InterruptedException ignored) {}
                    }
                }
            }
            ServerSocket fallback = new ServerSocket(0, 64, lo);
            sPort = fallback.getLocalPort();
            return fallback;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to bind StartPage loopback socket", t);
            return null;
        }
    }

    private static void runAcceptLoop(ServerSocket server) {
        boolean unexpectedExit = false;
        try {
            while (server != null && !server.isClosed() && !sExplicitlyStopped) {
                final Socket client = server.accept();
                sExecutor.execute(() -> handleClient(client));
            }
        } catch (Throwable t) {
            if (!sExplicitlyStopped) {
                unexpectedExit = true;
                Log.w(TAG, "StartPage server accept loop interrupted; will auto-restart", t);
            }
        } finally {
            synchronized (SBrowserXStartPageServer.class) {
                if (sServerSocket == server) {
                    sServerSocket = null;
                    sStarted = false;
                }
            }
            if (server != null) {
                try { server.close(); } catch (Throwable ignored) {}
            }
        }
        if (unexpectedExit && !sExplicitlyStopped) {
            try { Thread.sleep(200L); } catch (InterruptedException ignored) {}
            if (!sExplicitlyStopped) {
                Context ctx = sAppCtx != null ? sAppCtx : SBrowserXPrefs.getAppContext();
                if (ctx != null) {
                    ensureStarted(ctx);
                }
            }
        }
    }

    private static void handleClient(Socket socket) {
        try {
            socket.setSoTimeout(5000);
            socket.setTcpNoDelay(true);
            InputStream in = new BufferedInputStream(socket.getInputStream());
            OutputStream out = socket.getOutputStream();

            String requestLine = readLine(in);
            if (requestLine == null || requestLine.isEmpty()) return;
            String[] parts = requestLine.split(" ");
            if (parts.length < 2) return;
            String method = parts[0];
            String rawPath = parts[1];
            String path = rawPath;
            String query = "";
            int qIdx = rawPath.indexOf('?');
            if (qIdx >= 0) {
                path = rawPath.substring(0, qIdx);
                query = rawPath.substring(qIdx + 1);
            }

            int contentLength = 0;
            String headerLine;
            while ((headerLine = readLine(in)) != null && !headerLine.isEmpty()) {
                int colon = headerLine.indexOf(':');
                if (colon > 0) {
                    String name = headerLine.substring(0, colon).trim().toLowerCase(Locale.US);
                    if ("content-length".equals(name)) {
                        try {
                            contentLength = Integer.parseInt(headerLine.substring(colon + 1).trim());
                        } catch (Throwable ignored) {}
                    }
                }
            }

            byte[] bodyBytes = new byte[0];
            if (contentLength > 0 && contentLength < 256 * 1024) {
                bodyBytes = new byte[contentLength];
                int read = 0;
                while (read < contentLength) {
                    int n = in.read(bodyBytes, read, contentLength - read);
                    if (n < 0) break;
                    read += n;
                }
            }

            boolean isHead = "HEAD".equalsIgnoreCase(method);
            Context ctx = sAppCtx != null ? sAppCtx : SBrowserXPrefs.getAppContext();
            if ("/".equals(path) || "/index.html".equals(path)) {
                sendResponse(out, "200 OK", "text/html; charset=utf-8", buildHtmlPage(ctx).getBytes(StandardCharsets.UTF_8), false, isHead);
            } else if ("/api/state".equals(path)) {
                sendResponse(out, "200 OK", "application/json; charset=utf-8", buildStateJson(ctx).getBytes(StandardCharsets.UTF_8), false, isHead);
            } else if ("/api/shortcuts".equals(path) && "POST".equalsIgnoreCase(method)) {
                String jsonBody = new String(bodyBytes, StandardCharsets.UTF_8).trim();
                JSONArray arr = new JSONArray(jsonBody);
                if (ctx != null) {
                    SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                }
                sendResponse(out, "200 OK", "application/json; charset=utf-8", "{\"ok\":true}".getBytes(StandardCharsets.UTF_8), false, isHead);
            } else if ("/api/weather".equals(path)) {
                String wJson = fetchWeatherJson(ctx);
                sendResponse(out, "200 OK", "application/json; charset=utf-8", wJson.getBytes(StandardCharsets.UTF_8), false, isHead);
            } else if ("/api/wallpaper".equals(path)) {
                byte[] img = loadWallpaperBytes(ctx);
                if (img != null && img.length > 0) {
                    sendResponse(out, "200 OK", "image/jpeg", img, true, isHead);
                } else {
                    sendResponse(out, "404 Not Found", "text/plain", new byte[0], false, isHead);
                }
            } else if ("/api/icon".equals(path)) {
                String host = extractQueryParam(query, "h");
                byte[] iconBytes = loadOrFetchFavicon(ctx, host);
                if (iconBytes != null && iconBytes.length > 0) {
                    sendResponse(out, "200 OK", "image/png", iconBytes, true, isHead);
                } else {
                    sendResponse(out, "404 Not Found", "text/plain", new byte[0], false, isHead);
                }
            } else if ("/api/open-settings".equals(path)) {
                if (ctx != null) {
                    try {
                        Intent intent = new Intent(ctx, dev.vortexnode.sbrowserx.extension.settings.SBrowserXStartPageSettingsActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        ctx.startActivity(intent);
                    } catch (Throwable ignored) {}
                }
                sendResponse(out, "200 OK", "application/json; charset=utf-8", "{\"ok\":true}".getBytes(StandardCharsets.UTF_8), false, isHead);
            } else {
                sendResponse(out, "404 Not Found", "text/plain", "Not Found".getBytes(StandardCharsets.UTF_8), false, isHead);
            }
        } catch (Throwable ignored) {
        } finally {
            try { socket.close(); } catch (Throwable ignored) {}
        }
    }

    private static String extractQueryParam(String query, String key) {
        if (query == null || query.isEmpty()) return "";
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            int eq = pair.indexOf('=');
            if (eq > 0 && key.equals(pair.substring(0, eq))) {
                try {
                    return URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                } catch (Throwable ignored) {
                    return pair.substring(eq + 1);
                }
            }
        }
        return "";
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
        if (sFaviconRamCache.size() >= MAX_FAVICON_RAM_ENTRIES) {
            sFaviconRamCache.clear();
        }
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

    private static String readLine(InputStream in) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(64);
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') baos.write(b);
        }
        if (b == -1 && baos.size() == 0) return null;
        return baos.toString("UTF-8");
    }

    private static void sendResponse(OutputStream out, String status, String contentType, byte[] body, boolean immutableCache, boolean isHead) throws Exception {
        String cache = immutableCache
                ? "public, max-age=31536000, immutable"
                : "no-store, no-cache, must-revalidate";
        String headers = "HTTP/1.1 " + status + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Cache-Control: " + cache + "\r\n"
                + "Connection: close\r\n\r\n";
        out.write(headers.getBytes(StandardCharsets.US_ASCII));
        if (!isHead && body.length > 0) {
            out.write(body);
        }
        out.flush();
    }

    private static String buildStateJson(Context ctx) {
        try {
            JSONObject obj = new JSONObject();
            String mode = ctx != null ? SBrowserXPrefs.getStartPageWallpaperMode(ctx) : WALLPAPER_AMOLED;
            int dim = ctx != null ? SBrowserXPrefs.getStartPageWallpaperDim(ctx) : 30;
            boolean weatherOn = ctx != null && SBrowserXPrefs.isStartPageWeatherEnabled(ctx);
            String city = ctx != null ? SBrowserXPrefs.getStartPageWeatherCity(ctx) : "";
            String unit = ctx != null ? SBrowserXPrefs.getStartPageWeatherUnit(ctx) : "C";
            String shortcutsRaw = ctx != null ? SBrowserXPrefs.getStartPageShortcutsJson(ctx) : "[]";
            JSONArray shortcuts;
            try {
                shortcuts = new JSONArray(shortcutsRaw);
            } catch (Throwable ignored) {
                shortcuts = new JSONArray();
            }

            boolean hasWallpaper = false;
            if (ctx != null) {
                if (WALLPAPER_LOCAL.equals(mode)) {
                    hasWallpaper = getLocalWallpaperFile(ctx).exists();
                } else if (WALLPAPER_ONLINE.equals(mode)) {
                    hasWallpaper = true; // will auto-fetch if not cached yet
                }
            }

            obj.put("wallpaperMode", mode);
            obj.put("wallpaperDim", dim);
            obj.put("hasWallpaper", hasWallpaper);
            obj.put("wallpaperVer", ctx != null ? SBrowserXPrefs.getStartPageWallpaperVersion(ctx) : 1);
            if (ctx != null) {
                try {
                    DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
                    float dens = dm.density > 0f ? dm.density : 3.0f;
                    int stPx = 0;
                    int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
                    if (resId > 0) stPx = ctx.getResources().getDimensionPixelSize(resId);
                    int fullHpx = dm.heightPixels;
                    try {
                        android.view.WindowManager wm = (android.view.WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
                        if (wm != null && android.os.Build.VERSION.SDK_INT >= 30) {
                            fullHpx = wm.getCurrentWindowMetrics().getBounds().height();
                        }
                    } catch (Throwable ignored2) {}
                    obj.put("statusBarCss", Math.round(stPx / dens));
                    obj.put("fullHeightCss", Math.round(fullHpx / dens));
                } catch (Throwable ignored) {}
            }
            obj.put("weatherEnabled", weatherOn);
            obj.put("weatherCity", city);
            obj.put("weatherUnit", unit);
            obj.put("shortcuts", shortcuts);
            obj.put("gridCols", ctx != null ? SBrowserXPrefs.getStartPageGridColumns(ctx) : 4);
            obj.put("tileFill", ctx != null && SBrowserXPrefs.isStartPageTileFillEnabled(ctx));
            obj.put("lang", SBrowserXStrings.getAppLang().startsWith("ru") ? "ru" : "en");
            return obj.toString();
        } catch (Throwable t) {
            return "{}";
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

    public static boolean fetchNextOnlineWallpaper(Context ctx, boolean advanceIndex) {
        if (ctx == null) return false;
        try {
            android.content.SharedPreferences sp = SBrowserXPrefs.prefs(ctx);
            String lastStory = sp.getString("sbx_bing_last_story", "");
            String seenRaw = sp.getString("sbx_bing_seen_stories", "");
            java.util.LinkedHashSet<String> seenSet = new java.util.LinkedHashSet<>();
            if (!seenRaw.isEmpty()) {
                for (String s : seenRaw.split("\\|")) {
                    if (!s.isEmpty()) seenSet.add(s);
                }
            }
            int mktCursor = SBrowserXPrefs.getStartPageOnlineWallpaperIndex(ctx) % (BING_MARKETS.length * 2);
            String relUrl = "";
            String urlBase = "";
            String storyKey = "";
            String fallbackRel = "";
            String fallbackBase = "";
            String fallbackStory = "";

            for (int step = 0; step < BING_MARKETS.length * 2; step++) {
                int batch = (mktCursor + step) % (BING_MARKETS.length * 2);
                int mktIdx = batch / 2;
                int idxOffset = (batch % 2) * 8;
                String apiUrl = "https://www.bing.com/HPImageArchive.aspx?format=js&idx=" + idxOffset + "&n=8&mkt=" + BING_MARKETS[mktIdx];
                String jsonStr = httpGetString(apiUrl, 6000);
                JSONObject root = new JSONObject(jsonStr);
                JSONArray images = root.optJSONArray("images");
                if (images == null) continue;
                for (int i = 0; i < images.length(); i++) {
                    JSONObject imgObj = images.optJSONObject(i);
                    if (imgObj == null) continue;
                    String candRel = imgObj.optString("url", "");
                    String candBase = imgObj.optString("urlbase", candRel);
                    String candStory = extractBingStoryKey(candBase);
                    if (candRel.isEmpty() || candStory.isEmpty()) continue;
                    if (fallbackRel.isEmpty() && !candStory.equals(lastStory)) {
                        fallbackRel = candRel;
                        fallbackBase = candBase;
                        fallbackStory = candStory;
                    }
                    if (!advanceIndex || (!candStory.equals(lastStory) && !seenSet.contains(candStory))) {
                        relUrl = candRel;
                        urlBase = candBase;
                        storyKey = candStory;
                        SBrowserXPrefs.setStartPageOnlineWallpaperIndex(ctx, (batch + 1) % (BING_MARKETS.length * 2));
                        break;
                    }
                }
                if (!relUrl.isEmpty()) break;
            }

            if (relUrl.isEmpty() && !fallbackRel.isEmpty()) {
                seenSet.clear();
                if (!lastStory.isEmpty()) seenSet.add(lastStory);
                relUrl = fallbackRel;
                urlBase = fallbackBase;
                storyKey = fallbackStory;
            }
            if (relUrl.isEmpty()) return false;

            byte[] bytes = null;
            if (!urlBase.isEmpty()) {
                String uhdUrl = urlBase.startsWith("http")
                        ? (urlBase + "_UHD.jpg")
                        : ("https://www.bing.com" + urlBase + "_UHD.jpg");
                try {
                    byte[] uhdBytes = httpGetBytes(uhdUrl, 12000);
                    if (uhdBytes != null && uhdBytes.length >= 16384) {
                        bytes = uhdBytes;
                    }
                } catch (Throwable ignored) {}
            }
            if (bytes == null) {
                String imgUrl = relUrl.startsWith("http") ? relUrl : ("https://www.bing.com" + relUrl);
                bytes = httpGetBytes(imgUrl, 12000);
            }
            if (bytes == null || bytes.length < 1024) return false;
            if (!storyKey.isEmpty()) {
                seenSet.add(storyKey);
                while (seenSet.size() > 60) {
                    java.util.Iterator<String> it = seenSet.iterator();
                    if (it.hasNext()) { it.next(); it.remove(); } else break;
                }
                StringBuilder sbSeen = new StringBuilder();
                for (String s : seenSet) {
                    if (sbSeen.length() > 0) sbSeen.append('|');
                    sbSeen.append(s);
                }
                sp.edit()
                        .putString("sbx_bing_last_story", storyKey)
                        .putString("sbx_bing_seen_stories", sbSeen.toString())
                        .apply();
            }

            File outFile = getOnlineWallpaperFile(ctx);
            saveOptimizedWallpaperBytes(ctx, bytes, outFile);
            invalidateWallpaperCache();
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            SBrowserXPrefs.setStartPageOnlineWallpaperDate(ctx, today);
            SBrowserXPrefs.bumpStartPageWallpaperVersion(ctx);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "fetchNextOnlineWallpaper failed", t);
            return false;
        }
    }

    public static final class BingWallpaperEntry {
        public final String storyKey;
        public final String title;
        public final String copyright;
        public final String dateFormatted;
        public final String previewUrl;
        public final String uhdUrl;

        public BingWallpaperEntry(String storyKey, String title, String copyright,
                                  String dateFormatted, String previewUrl, String uhdUrl) {
            this.storyKey = storyKey;
            this.title = title;
            this.copyright = copyright;
            this.dateFormatted = dateFormatted;
            this.previewUrl = previewUrl;
            this.uhdUrl = uhdUrl;
        }
    }

    public static java.util.List<BingWallpaperEntry> fetchBingWallpaperGallery(Context ctx, int maxCount) {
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
        for (String m : BING_MARKETS) {
            if (!markets.contains(m)) markets.add(m);
        }
        SimpleDateFormat inFmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
        SimpleDateFormat outFmt = new SimpleDateFormat("d MMM yyyy", def);
        for (String mkt : markets) {
            if (result.size() >= maxCount) break;
            for (int page = 0; page < 2; page++) {
                if (result.size() >= maxCount) break;
                int idxOffset = page * 8;
                try {
                    String apiUrl = "https://www.bing.com/HPImageArchive.aspx?format=js&idx="
                            + idxOffset + "&n=8&mkt=" + URLEncoder.encode(mkt, "UTF-8");
                    String jsonStr = httpGetString(apiUrl, 6000);
                    JSONObject root = new JSONObject(jsonStr);
                    JSONArray images = root.optJSONArray("images");
                    if (images == null) continue;
                    for (int i = 0; i < images.length(); i++) {
                        if (result.size() >= maxCount) break;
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
                                storyKey, title, copyright, dateFormatted, previewUrl, uhdUrl));
                    }
                } catch (Throwable ignored) {}
            }
        }
        return result;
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
            String seenRaw = sp.getString("sbx_bing_seen_stories", "");
            java.util.LinkedHashSet<String> seenSet = new java.util.LinkedHashSet<>();
            if (!seenRaw.isEmpty()) {
                for (String s : seenRaw.split("\\|")) {
                    if (!s.isEmpty()) seenSet.add(s);
                }
            }
            if (!entry.storyKey.isEmpty()) {
                seenSet.add(entry.storyKey);
                while (seenSet.size() > 60) {
                    java.util.Iterator<String> it = seenSet.iterator();
                    if (it.hasNext()) { it.next(); it.remove(); } else break;
                }
                StringBuilder sbSeen = new StringBuilder();
                for (String s : seenSet) {
                    if (sbSeen.length() > 0) sbSeen.append('|');
                    sbSeen.append(s);
                }
                sp.edit()
                        .putString("sbx_bing_last_story", entry.storyKey)
                        .putString("sbx_bing_seen_stories", sbSeen.toString())
                        .apply();
            }

            SBrowserXPrefs.setStartPageWallpaperMode(ctx, WALLPAPER_ONLINE);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            SBrowserXPrefs.setStartPageOnlineWallpaperDate(ctx, today);
            SBrowserXPrefs.bumpStartPageWallpaperVersion(ctx);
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
            String fileName = "SBrowserX_Bing_" + safeKey + ".jpg";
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
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            String lastDate = SBrowserXPrefs.getStartPageOnlineWallpaperDate(ctx);
            boolean autoDaily = SBrowserXPrefs.isStartPageDailyWallpaperEnabled(ctx);
            if (f.exists() && f.length() > 0L) {
                // Never block Start Page load on Bing network I/O: serve cached bytes immediately, refresh async!
                if (autoDaily && !today.equals(lastDate) && sDailyRefreshing.compareAndSet(false, true)) {
                    final Context appCtx = ctx.getApplicationContext();
                    sExecutor.execute(() -> {
                        try { fetchNextOnlineWallpaper(appCtx, true); } finally { sDailyRefreshing.set(false); }
                    });
                }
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

    private static String buildHtmlPage(Context ctx) {
        String initBgCss = "";
        String initDimCss = "0";
        String initPosCss = "top:0;height:100lvh;min-height:calc(100vh + 240px);";
        boolean wxFresh = isWeatherCacheFresh(ctx);
        if (ctx != null) {
            try {
                String mode = SBrowserXPrefs.getStartPageWallpaperMode(ctx);
                boolean hasWp = (WALLPAPER_LOCAL.equals(mode) && getLocalWallpaperFile(ctx).exists())
                        || (WALLPAPER_ONLINE.equals(mode) && getOnlineWallpaperFile(ctx).exists());
                if (hasWp && !WALLPAPER_AMOLED.equals(mode)) {
                    int ver = SBrowserXPrefs.getStartPageWallpaperVersion(ctx);
                    int dim = SBrowserXPrefs.getStartPageWallpaperDim(ctx);
                    initBgCss = "background-image:url(/api/wallpaper?v=" + ver + ");";
                    initDimCss = String.format(Locale.US, "%.2f", dim / 100.0f);
                }
                DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
                float dens = dm.density > 0f ? dm.density : 3.0f;
                int stPx = 0;
                int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
                if (resId > 0) stPx = ctx.getResources().getDimensionPixelSize(resId);
                int fullHpx = dm.heightPixels;
                try {
                    android.view.WindowManager wm = (android.view.WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
                    if (wm != null && android.os.Build.VERSION.SDK_INT >= 30) {
                        fullHpx = wm.getCurrentWindowMetrics().getBounds().height();
                    }
                } catch (Throwable ignored2) {}
                int stCss = Math.round(stPx / dens);
                int fullCss = Math.round(fullHpx / dens);
                if (stCss > 0 && fullCss > 0) {
                    initPosCss = "top:-" + stCss + "px;height:" + fullCss + "px;min-height:" + fullCss + "px;";
                }
            } catch (Throwable ignored) {}
        }
        return "<!DOCTYPE html><html lang=\"en\"><head>"
                + "<meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no,viewport-fit=cover\">"
                + "<title>SBrowserX</title>"
                + "<style>"
                + "*{box-sizing:border-box;-webkit-tap-highlight-color:transparent;margin:0;padding:0}"
                + "html,body{scrollbar-width:none;-ms-overflow-style:none}"
                + "::-webkit-scrollbar{display:none;width:0;height:0}"
                + "html{width:100%;min-height:100%;background:#000 center/cover no-repeat fixed;" + initBgCss + "}"
                + "body{width:100%;min-height:100%;background:transparent;color:#f5f5f7;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;overflow-x:hidden}"
                + "#bg{position:fixed;left:0;right:0;" + initPosCss + "background:#000 center/cover no-repeat;" + initBgCss + "z-index:0}"
                + "#dim{position:fixed;left:0;right:0;" + initPosCss + "background:#000;opacity:" + initDimCss + ";z-index:1;pointer-events:none}"
                + "#wrap{position:relative;z-index:2;min-height:100%;padding:max(20px,env(safe-area-inset-top)) 18px 96px;display:flex;flex-direction:column;align-items:center}"
                + ".top-actions{position:fixed;top:max(14px,env(safe-area-inset-top));right:14px;z-index:10;display:flex;gap:8px}"
                + ".fab-btn{width:38px;height:38px;border-radius:50%;border:1px solid rgba(255,255,255,.14);background:rgba(16,18,24,.42);backdrop-filter:blur(14px);-webkit-backdrop-filter:blur(14px);color:rgba(255,255,255,.78);font-size:18px;display:flex;align-items:center;justify-content:center;cursor:pointer;opacity:.58;transition:opacity .2s,transform .15s}"
                + ".fab-btn:active{opacity:1;transform:scale(.94)}"
                + "#weather{display:none;margin-top:34px;margin-bottom:26px;padding:14px 20px;border-radius:24px;background:rgba(18,20,28,.48);backdrop-filter:blur(18px);-webkit-backdrop-filter:blur(18px);border:1px solid rgba(255,255,255,.12);min-width:220px;max-width:340px;width:100%;align-items:center;justify-content:space-between;gap:14px}"
                + ".wx-left{display:flex;align-items:center;gap:12px}"
                + ".wx-ico{font-size:32px;line-height:1}"
                + ".wx-temp{font-size:30px;font-weight:700;letter-spacing:-.5px}"
                + ".wx-right{text-align:right}"
                + ".wx-city{font-size:15px;font-weight:600;color:#fff}"
                + ".wx-sub{font-size:12px;color:rgba(255,255,255,.72);margin-top:2px}"
                + "#grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:16px 12px;width:100%;max-width:460px;margin-top:44px}"
                + "#weather[style*='flex'] + #grid{margin-top:8px}"
                + ".tile{display:flex;flex-direction:column;align-items:center;text-decoration:none;color:#f5f5f7;user-select:none;-webkit-user-select:none}"
                + ".tile-ico{width:56px;height:56px;border-radius:18px;background:rgba(20,22,30,.58);backdrop-filter:blur(14px);-webkit-backdrop-filter:blur(14px);border:1px solid rgba(255,255,255,.12);display:flex;align-items:center;justify-content:center;overflow:hidden;font-size:22px;font-weight:700;color:#93c5fd;transition:transform .12s}"
                + ".tile:active .tile-ico{transform:scale(.93)}"
                + ".tile-ico img{width:30px;height:30px;border-radius:7px;object-fit:contain}"
                + ".tile-ico.fill{width:60px;height:60px;border-radius:18px;border:none;background:rgba(20,22,30,.26)}"
                + ".tile-ico.fill img{width:100%;height:100%;border-radius:18px;object-fit:cover}"
                + ".tile-lbl{margin-top:7px;font-size:12px;text-align:center;max-width:74px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;text-shadow:0 1px 4px rgba(0,0,0,.75)}"
                + "#modalBg{display:none;position:fixed;inset:0;background:rgba(0,0,0,.68);backdrop-filter:blur(8px);z-index:30;align-items:center;justify-content:center;padding:20px}"
                + ".modal{width:100%;max-width:340px;background:#14161d;border:1px solid rgba(255,255,255,.12);border-radius:24px;padding:20px}"
                + ".modal h3{font-size:18px;font-weight:700;margin-bottom:14px}"
                + ".modal input{width:100%;padding:12px 14px;border-radius:14px;border:1px solid rgba(255,255,255,.14);background:#0b0c10;color:#fff;font-size:15px;margin-bottom:10px;outline:none}"
                + ".modal input:focus{border-color:#3b82f6}"
                + ".m-row{display:flex;gap:10px;margin-top:8px}"
                + ".btn{flex:1;padding:11px;border-radius:14px;border:none;font-size:14px;font-weight:600;cursor:pointer}"
                + ".btn-pri{background:#2563eb;color:#fff}"
                + ".btn-sec{background:#232632;color:#cbd5e1}"
                + ".btn-del{background:#3f1820;color:#fda4af}"
                + "</style></head><body>"
                + "<div id=\"bg\"></div><div id=\"dim\"></div>"
                + "<div class=\"top-actions\">"
                + "<button class=\"fab-btn\" id=\"btnAdd\" title=\"Add shortcut\">+</button>"
                + "<button class=\"fab-btn\" id=\"btnCfg\" title=\"Settings\">&#9881;</button>"
                + "</div>"
                + "<div id=\"wrap\">"
                + "<div id=\"weather\"><div class=\"wx-left\"><div class=\"wx-ico\" id=\"wxIco\">&#9728;</div><div class=\"wx-temp\" id=\"wxTemp\">--</div></div>"
                + "<div class=\"wx-right\"><div class=\"wx-city\" id=\"wxCity\"></div><div class=\"wx-sub\" id=\"wxSub\"></div></div></div>"
                + "<div id=\"grid\"></div>"
                + "</div>"
                + "<div id=\"modalBg\"><div class=\"modal\">"
                + "<h3 id=\"mTitle\">Shortcut</h3>"
                + "<input id=\"inName\" type=\"text\" placeholder=\"Name\" autocomplete=\"off\">"
                + "<input id=\"inUrl\" type=\"url\" placeholder=\"https://example.com\" autocomplete=\"off\">"
                + "<div class=\"m-row\"><button class=\"btn btn-sec\" id=\"mCancel\">Cancel</button><button class=\"btn btn-del\" id=\"mDel\" style=\"display:none\">Delete</button><button class=\"btn btn-pri\" id=\"mSave\">Save</button></div>"
                + "</div></div>"
                + "<script>"
                + "let STATE=" + buildStateJson(ctx) + ";let EDIT_IDX=-1;"
                + "const INIT_WX=" + (sCachedWeatherJson != null ? sCachedWeatherJson : "null") + ";"
                + "const INIT_WX_FRESH=" + (wxFresh ? "true" : "false") + ";"
                + "const T={en:{add:'Add shortcut',edit:'Edit shortcut',name:'Title',url:'https://example.com',cancel:'Cancel',del:'Delete',save:'Save',feels:'Feels like'},"
                + "ru:{add:'Новый ярлык',edit:'Изменить ярлык',name:'Название',url:'https://example.com',cancel:'Отмена',del:'Удалить',save:'Сохранить',feels:'Ощущается'}};"
                + "function wxIcon(c,day){if(c===0)return day?'&#9728;':'&#127769;';if(c<=2)return day?'&#9925;':'&#9729;';if(c===3)return '&#9729;';if(c<=48)return '&#127787;';if(c<=67)return '&#127783;';if(c<=77)return '&#10052;';if(c<=82)return '&#127782;';return '&#9928;';}"
                + "function getHost(u){try{return new URL(u).hostname;}catch(e){return '';}}"
                + "function renderShortcuts(){"
                + "  const g=document.getElementById('grid');g.innerHTML='';"
                + "  const list=STATE.shortcuts||[];"
                + "  if(list.length===0){g.style.display='none';return;}"
                + "  g.style.display='grid';"
                + "  g.style.gridTemplateColumns='repeat('+(STATE.gridCols===5?5:4)+',minmax(0,1fr))';"
                + "  list.forEach((s,idx)=>{"
                + "    const a=document.createElement('a');a.className='tile';a.href=s.url;"
                + "    const ico=document.createElement('div');ico.className=STATE.tileFill?'tile-ico fill':'tile-ico';"
                + "    const host=getHost(s.url);const letter=((s.title||host||'?')[0]||'?').toUpperCase();"
                + "    if(host){const img=document.createElement('img');img.decoding='async';img.src='/api/icon?h='+encodeURIComponent(host);"
                + "      img.onerror=()=>{ico.textContent=letter;};ico.appendChild(img);}else{ico.textContent=letter;}"
                + "    const lbl=document.createElement('div');lbl.className='tile-lbl';lbl.textContent=s.title||host||s.url;"
                + "    a.appendChild(ico);a.appendChild(lbl);"
                + "    let pt=null;a.addEventListener('touchstart',()=>{pt=setTimeout(()=>{pt=null;openModal(idx);},520);},{passive:true});"
                + "    a.addEventListener('touchend',()=>{if(pt)clearTimeout(pt);});"
                + "    a.addEventListener('touchmove',()=>{if(pt)clearTimeout(pt);});"
                + "    a.addEventListener('contextmenu',e=>{e.preventDefault();openModal(idx);});"
                + "    g.appendChild(a);"
                + "  });"
                + "}"
                + "function openModal(idx){"
                + "  EDIT_IDX=idx;const tr=T[STATE.lang]||T.en;"
                + "  document.getElementById('mTitle').textContent=idx>=0?tr.edit:tr.add;"
                + "  document.getElementById('inName').placeholder=tr.name;"
                + "  document.getElementById('inUrl').placeholder=tr.url;"
                + "  document.getElementById('mCancel').textContent=tr.cancel;"
                + "  document.getElementById('mDel').textContent=tr.del;"
                + "  document.getElementById('mSave').textContent=tr.save;"
                + "  if(idx>=0){const s=STATE.shortcuts[idx];document.getElementById('inName').value=s.title||'';document.getElementById('inUrl').value=s.url||'';document.getElementById('mDel').style.display='block';}"
                + "  else{document.getElementById('inName').value='';document.getElementById('inUrl').value='';document.getElementById('mDel').style.display='none';}"
                + "  document.getElementById('modalBg').style.display='flex';"
                + "}"
                + "function closeModal(){document.getElementById('modalBg').style.display='none';}"
                + "async function persistShortcuts(){"
                + "  await fetch('/api/shortcuts',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(STATE.shortcuts)});"
                + "  renderShortcuts();"
                + "}"
                + "document.getElementById('btnAdd').onclick=()=>openModal(-1);"
                + "document.getElementById('btnCfg').onclick=()=>fetch('/api/open-settings');"
                + "document.getElementById('mCancel').onclick=closeModal;"
                + "document.getElementById('modalBg').onclick=e=>{if(e.target.id==='modalBg')closeModal();};"
                + "document.getElementById('mDel').onclick=async()=>{if(EDIT_IDX>=0){STATE.shortcuts.splice(EDIT_IDX,1);closeModal();await persistShortcuts();}};"
                + "document.getElementById('mSave').onclick=async()=>{"
                + "  let u=document.getElementById('inUrl').value.trim();let n=document.getElementById('inName').value.trim();"
                + "  if(!u)return;if(!/^https?:\\/\\//i.test(u))u='https://'+u;if(!n)n=getHost(u)||u;"
                + "  if(EDIT_IDX>=0)STATE.shortcuts[EDIT_IDX]={title:n,url:u};else STATE.shortcuts.push({title:n,url:u});"
                + "  closeModal();await persistShortcuts();"
                + "};"
                + "function applyWeather(w){"
                + "  if(!w||!w.enabled)return;"
                + "  const tr=T[STATE.lang]||T.en;"
                + "  document.getElementById('wxIco').innerHTML=wxIcon(w.code,w.isDay);"
                + "  document.getElementById('wxTemp').textContent=w.temp+w.unit;"
                + "  document.getElementById('wxCity').textContent=w.city||'';"
                + "  let sub=tr.feels+' '+w.feels+w.unit;"
                + "  if(w.hi!==undefined&&w.lo!==undefined)sub+=' • '+w.lo+'° / '+w.hi+'°';"
                + "  document.getElementById('wxSub').textContent=sub;"
                + "  document.getElementById('weather').style.display='flex';"
                + "}"
                + "renderShortcuts();"
                + "if(STATE.weatherEnabled&&INIT_WX&&INIT_WX.enabled){applyWeather(INIT_WX);}"
                + "async function loadAll(){"
                + "  try{"
                + "    if(STATE.weatherEnabled){"
                + "      const wr=await fetch('/api/weather');const w=await wr.json();"
                + "      applyWeather(w);"
                + "    }"
                + "  }catch(e){}"
                + "}"
                + "async function refreshState(){"
                + "  try{"
                + "    const r=await fetch('/api/state?t='+Date.now(),{cache:'no-store'});const s=await r.json();if(!s)return;"
                + "    const wpChanged=s.wallpaperVer!==STATE.wallpaperVer||s.wallpaperMode!==STATE.wallpaperMode||s.hasWallpaper!==STATE.hasWallpaper;"
                + "    const wxChanged=s.weatherEnabled!==STATE.weatherEnabled||s.weatherCity!==STATE.weatherCity||s.weatherUnit!==STATE.weatherUnit;"
                + "    STATE=s;"
                + "    if(wpChanged){"
                + "      const bgEl=document.getElementById('bg');"
                + "      if(s.hasWallpaper&&s.wallpaperMode!=='amoled'){"
                + "        const u='url(\"/api/wallpaper?v='+(s.wallpaperVer||1)+'\")';"
                + "        bgEl.style.backgroundImage=u;document.documentElement.style.backgroundImage=u;"
                + "      }else{bgEl.style.backgroundImage='none';document.documentElement.style.backgroundImage='none';}"
                + "    }"
                + "    const dimEl=document.getElementById('dim');"
                + "    if(dimEl)dimEl.style.opacity=((s.wallpaperMode==='amoled'||!s.hasWallpaper)?0:Math.max(0,Math.min(80,s.wallpaperDim||0))/100).toFixed(2);"
                + "    if(!s.weatherEnabled){document.getElementById('weather').style.display='none';}"
                + "    else if(wxChanged||document.getElementById('weather').style.display!=='flex'){loadAll();}"
                + "    renderShortcuts();"
                + "  }catch(e){}"
                + "}"
                + "document.addEventListener('visibilitychange',()=>{if(!document.hidden)refreshState();});"
                + "window.addEventListener('pageshow',e=>{if(e.persisted)refreshState();});"
                + "if(STATE.weatherEnabled&&!INIT_WX_FRESH){loadAll();}"
                + "</script></body></html>";
    }
}

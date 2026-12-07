package dev.vortexnode.sbrowserx.extension;

import android.content.Context;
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

    public static boolean isWeatherCacheFreshPublic(Context ctx) {
        return isWeatherCacheFresh(ctx);
    }

    public static String fetchWeatherJsonPublic(Context ctx) {
        return fetchWeatherJson(ctx);
    }

    public static byte[] loadWallpaperBytesPublic(Context ctx) {
        return loadWallpaperBytes(ctx);
    }

    public static byte[] loadOrFetchFaviconPublic(Context ctx, String rawHost) {
        return loadOrFetchFavicon(ctx, rawHost);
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

    private static File getFaviconCacheDir(Context ctx) {
        File dir = new File(ctx.getApplicationContext().getFilesDir(), "sbx_favicons");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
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

    private static byte[] loadOrFetchFavicon(Context ctx, String rawHost) {
        if (rawHost == null || rawHost.isEmpty()) return null;
        String host = rawHost.trim().toLowerCase(Locale.US);
        // Strict hostname sanitization so it is safe both for URLs and cache filenames
        StringBuilder sb = new StringBuilder(host.length());
        for (int i = 0; i < host.length() && sb.length() < 120; i++) {
            char c = host.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-') {
                sb.append(c);
            }
        }
        String safeHost = sb.toString();
        if (safeHost.isEmpty() || safeHost.startsWith(".") || safeHost.contains("..")) return null;

        byte[] ram = sFaviconRamCache.get(safeHost);
        if (ram != null && ram.length > 0) return ram;

        File cacheFile = ctx != null ? new File(getFaviconCacheDir(ctx), safeHost + ".png") : null;
        if (cacheFile != null && cacheFile.isFile() && cacheFile.length() > 32L) {
            byte[] disk = readRawFileBytes(cacheFile);
            if (disk != null && disk.length > 32) {
                putFaviconRam(safeHost, disk);
                return disk;
            }
        }

        byte[] best = fetchFaviconPipeline(safeHost);
        if (best == null) {
            String parentHost = extractParentDomain(safeHost);
            if (parentHost != null) {
                best = fetchFaviconPipeline(parentHost);
            }
        }
        if (best != null && best.length > 32) {
            putFaviconRam(safeHost, best);
            if (cacheFile != null) {
                try (FileOutputStream fos = new FileOutputStream(cacheFile)) {
                    fos.write(best);
                    fos.flush();
                } catch (Throwable ignored) {}
            }
            return best;
        }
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

    private static byte[] fetchFaviconPipeline(String safeHost) {
        byte[] lowResFallback = null;
        // Tier 1: Google S2 favicon service (prefer high-res >16px; keep 16px as fallback)
        try {
            String gUrl = "https://www.google.com/s2/favicons?domain_url=" + URLEncoder.encode("https://" + safeHost, "UTF-8") + "&sz=128";
            byte[] raw = httpGetBytesFollowRedirects(gUrl, 4500, 262144);
            byte[] png = normalizeValidBitmapToPng(raw, 24);
            if (png != null) return png;
            byte[] smallPng = normalizeValidBitmapToPng(raw, 8);
            if (smallPng != null) lowResFallback = smallPng;
        } catch (Throwable ignored) {}

        // Tier 2: DuckDuckGo favicon service
        try {
            String ddgUrl = "https://icons.duckduckgo.com/ip3/" + URLEncoder.encode(safeHost, "UTF-8") + ".ico";
            byte[] raw = httpGetBytesFollowRedirects(ddgUrl, 4500, 262144);
            byte[] png = normalizeValidBitmapToPng(raw, 24);
            if (png != null) return png;
            if (lowResFallback == null) {
                lowResFallback = normalizeValidBitmapToPng(raw, 8);
            }
        } catch (Throwable ignored) {}

        // Tier 2b: Yandex Favicon v2 (stub=1 returns 404 when absent; great for Cloudflare/CIS/mirror domains)
        try {
            String yandexUrl = "https://favicon.yandex.net/favicon/v2/" + URLEncoder.encode("https://" + safeHost, "UTF-8") + "?size=120&stub=1";
            byte[] raw = httpGetBytesFollowRedirects(yandexUrl, 4500, 262144);
            byte[] png = normalizeValidBitmapToPng(raw, 24);
            if (png != null) return png;
            if (lowResFallback == null) {
                lowResFallback = normalizeValidBitmapToPng(raw, 8);
            }
        } catch (Throwable ignored) {}

        // Tier 3: Direct site icons (/apple-touch-icon.png, /favicon.ico)
        String[] directPaths = new String[] {
            "https://" + safeHost + "/apple-touch-icon.png",
            "https://" + safeHost + "/apple-touch-icon-precomposed.png",
            "https://" + safeHost + "/favicon.ico"
        };
        for (String u : directPaths) {
            try {
                byte[] raw = httpGetBytesFollowRedirects(u, 4000, 524288);
                byte[] png = normalizeValidBitmapToPng(raw, 16);
                if (png != null) return png;
            } catch (Throwable ignored) {}
        }

        // Tier 4: Parse <link rel="...icon..." href="..."> from HTML <head>
        try {
            byte[] htmlBytes = httpGetBytesFollowRedirects("https://" + safeHost + "/", 4500, 40960);
            if (htmlBytes != null && htmlBytes.length > 0) {
                String html = new String(htmlBytes, StandardCharsets.UTF_8);
                String iconHref = extractIconHrefFromHtml(html, "https://" + safeHost + "/");
                if (iconHref != null && !iconHref.isEmpty()) {
                    byte[] raw = httpGetBytesFollowRedirects(iconHref, 4000, 524288);
                    byte[] png = normalizeValidBitmapToPng(raw, 12);
                    if (png != null) return png;
                }
            }
        } catch (Throwable ignored) {}

        return lowResFallback;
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
            if (w > 192 || h > 192) {
                float scale = 192f / Math.max(w, h);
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
            if (href == null || href.isEmpty() || href.startsWith("data:")) continue;
            String hrefLower = href.toLowerCase(Locale.US);
            if (hrefLower.endsWith(".svg") || hrefLower.contains(".svg?")) continue;
            int score = relLower.contains("apple-touch-icon") ? 3 : (hrefLower.contains(".png") ? 2 : 1);
            if (score > bestScore) {
                bestScore = score;
                bestHref = href;
            }
        }
        if (bestHref == null) return null;
        try {
            return new java.net.URL(new java.net.URL(baseUrl), bestHref).toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractHtmlAttr(String tag, String attrName) {
        String lower = tag.toLowerCase(Locale.US);
        int p = lower.indexOf(attrName + "=");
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
                        targetMax = Math.max(1080, Math.min(1920, screenLong));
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
            if (rawBytes.length <= 400 * 1024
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
                if (bmp.compress(Bitmap.CompressFormat.JPEG, 86, out)) {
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

    public static boolean fetchNextOnlineWallpaper(Context ctx, boolean advanceIndex) {
        if (ctx == null) return false;
        try {
            int idx = SBrowserXPrefs.getStartPageOnlineWallpaperIndex(ctx);
            if (advanceIndex) {
                idx = (idx + 1) % 8;
                SBrowserXPrefs.setStartPageOnlineWallpaperIndex(ctx, idx);
            }
            String apiUrl = "https://www.bing.com/HPImageArchive.aspx?format=js&idx=" + idx + "&n=1&mkt=en-US";
            String jsonStr = httpGetString(apiUrl, 8000);
            JSONObject root = new JSONObject(jsonStr);
            JSONArray images = root.optJSONArray("images");
            if (images == null || images.length() == 0) return false;
            String relUrl = images.getJSONObject(0).optString("url", "");
            if (relUrl.isEmpty()) return false;
            String imgUrl = relUrl.startsWith("http") ? relUrl : ("https://www.bing.com" + relUrl);
            byte[] bytes = httpGetBytes(imgUrl, 12000);
            if (bytes == null || bytes.length < 1024) return false;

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
        if (ctx == null || sCachedWeatherJson == null) return false;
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

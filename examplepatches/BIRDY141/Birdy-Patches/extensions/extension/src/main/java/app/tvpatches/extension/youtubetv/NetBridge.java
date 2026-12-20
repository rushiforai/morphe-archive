package app.tvpatches.extension.youtubetv;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;

/**
 * Requests for the page scripts. youtube.com/tv's Content Security Policy blocks requests to
 * other sites, so youtv.request() in runtime.js asks the app ("@req <id> <url>" through the
 * title channel) and the answer goes back with youtv.deliver(id, status, body).
 * Only HTTPS GET requests to the hosts below are made.
 */
final class NetBridge {
    static final String REQUEST_PREFIX = "@req ";
    static final String TRANSLATE_PREFIX = "@tx ";

    private static final String[] ALLOWED_HOSTS = {
            "sponsor.ajay.app",                 // SponsorBlock & DeArrow branding
            "dearrow-thumb.ajay.app",           // DeArrow thumbnails (returned as data: URI for CSP)
            "returnyoutubedislikeapi.com",      // Return YouTube Dislike
            "translate.googleapis.com",         // Caption auto-translation fallback
            "raw.githubusercontent.com",        // AiSList community AI-channel filter lists
    };
    private static final int MAX_BODY = 512 * 1024;
    private static final int MAX_AISLIST_BODY = 4 * 1024 * 1024;
    private static final long AISLIST_CACHE_TTL_MS = 24L * 60L * 60L * 1000L;

    private static final ExecutorService executor = Executors.newFixedThreadPool(4);
    private static final Handler main = new Handler(Looper.getMainLooper());

    private NetBridge() {
    }

    static void handle(String message) {
        String rest = message.substring(REQUEST_PREFIX.length());
        int space = rest.indexOf(' ');
        if (space <= 0) return;
        final String id = rest.substring(0, space);
        final String url = rest.substring(space + 1);
        if (!id.matches("[0-9]+")) return;
        if (!isAllowed(url)) {
            Log.w(TvScripts.TAG, "request blocked: " + url);
            deliver(id, 0, "");
            return;
        }
        final long queuedAt = SystemClock.elapsedRealtime();
        executor.execute(() -> {
            long startedAt = SystemClock.elapsedRealtime();
            int status = 0;
            String body = "";
            boolean isAisList = url.startsWith("https://raw.githubusercontent.com/Override92/AiSList/");
            try {
                if (isAisList) {
                    String cached = readAisListCache(url);
                    if (cached != null) {
                        deliver(id, 200, cached);
                        return;
                    }
                }
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                if (c instanceof HttpsURLConnection) {
                    ((HttpsURLConnection) c).setSSLSocketFactory(GmsCoreSupportPatch.platformSocketFactory());
                }
                c.setConnectTimeout(10000);
                c.setReadTimeout(20000);
                c.setRequestProperty("User-Agent", "FaroTV");
                try {
                    status = c.getResponseCode();
                    String contentType = c.getContentType();
                    InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
                    if (in == null) {
                        body = "";
                    } else if (isAisList && status == 200) {
                        body = readCompactAisList(in);
                        writeAisListCache(url, body);
                    } else {
                        byte[] raw = readBytes(in, MAX_BODY);
                        if (status == 200 && contentType != null && contentType.toLowerCase(java.util.Locale.US).startsWith("image/")) {
                            int semi = contentType.indexOf(';');
                            String mime = (semi > 0 ? contentType.substring(0, semi) : contentType).trim();
                            body = "data:" + mime + ";base64," + Base64.encodeToString(raw, Base64.NO_WRAP);
                        } else {
                            body = new String(raw, "UTF-8");
                        }
                    }
                } finally {
                    c.disconnect();
                }
            } catch (Throwable t) {
                Log.w(TvScripts.TAG, "request failed: " + url + ": " + t);
            }
            if (TvScripts.diagnosticsEnabled()) {
                try {
                    Log.i(TvScripts.TAG, "perf-network host=" + new URL(url).getHost()
                            + " queueMs=" + (startedAt - queuedAt)
                            + " fetchMs=" + (SystemClock.elapsedRealtime() - startedAt)
                            + " status=" + status + " chars=" + body.length());
                } catch (Exception ignored) { }
            }
            deliver(id, status, body);
        });
    }

    static void handleTranslate(String message) {
        String rest = message.substring(TRANSLATE_PREFIX.length());
        int s1 = rest.indexOf(' ');
        if (s1 <= 0) return;
        final String id = rest.substring(0, s1);
        int s2 = rest.indexOf(' ', s1 + 1);
        if (s2 <= s1 + 1) return;
        final String lang = rest.substring(s1 + 1, s2);
        final String jsonText = rest.substring(s2 + 1);
        if (!id.matches("[0-9]+") || !lang.matches("[A-Za-z0-9_:-]{2,25}")) {
            deliver(id, 0, "");
            return;
        }
        final String srcLang;
        final String dstLang;
        int colon = lang.indexOf(':');
        if (colon > 0 && colon < lang.length() - 1) {
            srcLang = lang.substring(0, colon);
            dstLang = lang.substring(colon + 1);
        } else {
            srcLang = "auto";
            dstLang = lang;
        }
        final String text;
        try {
            text = new JSONArray("[" + jsonText + "]").getString(0);
        } catch (Throwable t) {
            Log.w(TvScripts.TAG, "translate decode failed: " + t);
            deliver(id, 0, "");
            return;
        }
        executor.execute(() -> {
            int status = 0;
            String body = "";
            try {
                byte[] form = ("q=" + URLEncoder.encode(text, "UTF-8")).getBytes("UTF-8");
                String[] endpoints = {
                        "https://translate.googleapis.com/translate_a/single?client=gtx&sl=" + srcLang + "&tl=" + dstLang + "&dt=t",
                        "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=" + srcLang + "&tl=" + dstLang
                };
                for (String ep : endpoints) {
                    int[] outStatus = new int[1];
                    String res = postForm(ep, form, outStatus);
                    status = outStatus[0];
                    body = res;
                    if (status == 200 && body != null && body.length() > 2 && body.trim().startsWith("[")) {
                        break;
                    }
                }
            } catch (Throwable t) {
                Log.w(TvScripts.TAG, "translate failed: " + t);
            }
            deliver(id, status, body != null ? body : "");
        });
    }

    private static String postForm(String url, byte[] form, int[] outStatus) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            if (c instanceof HttpsURLConnection) {
                ((HttpsURLConnection) c).setSSLSocketFactory(GmsCoreSupportPatch.platformSocketFactory());
            }
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setConnectTimeout(10000);
            c.setReadTimeout(15000);
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            c.setFixedLengthStreamingMode(form.length);
            try (OutputStream os = c.getOutputStream()) {
                os.write(form);
            }
            int st = c.getResponseCode();
            outStatus[0] = st;
            InputStream in = st >= 400 ? c.getErrorStream() : c.getInputStream();
            if (in == null) return "";
            return new String(readBytes(in, MAX_BODY), "UTF-8");
        } catch (Throwable t) {
            outStatus[0] = 0;
            return "";
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static boolean isAllowed(String url) {
        try {
            URL parsed = new URL(url);
            if (!"https".equals(parsed.getProtocol())) return false;
            String host = parsed.getHost();
            if ("raw.githubusercontent.com".equals(host)) {
                return url.startsWith("https://raw.githubusercontent.com/Override92/AiSList/");
            }
            for (String allowed : ALLOWED_HOSTS) {
                if (allowed.equals(host)) return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private static File aisListCacheFile(String url) {
        try {
            Object app = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (!(app instanceof android.content.Context)) return null;
            String name = "aislist_" + Integer.toHexString(url.hashCode()) + ".txt";
            return new File(((android.content.Context) app).getCacheDir(), name);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String readAisListCache(String url) {
        try {
            File f = aisListCacheFile(url);
            if (f == null || !f.isFile()) return null;
            if (System.currentTimeMillis() - f.lastModified() > AISLIST_CACHE_TTL_MS) return null;
            try (FileInputStream fis = new FileInputStream(f)) {
                return new String(readBytes(fis, MAX_AISLIST_BODY), "UTF-8");
            }
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeAisListCache(String url, String content) {
        try {
            if (content == null || content.isEmpty()) return;
            File f = aisListCacheFile(url);
            if (f == null) return;
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(content.getBytes("UTF-8"));
            }
        } catch (Throwable ignored) {}
    }

    private static String readCompactAisList(InputStream in) throws Exception {
        StringBuilder sb = new StringBuilder(65536);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, "UTF-8"), 16384)) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.charAt(0) == '!') continue;
                if (sb.length() > 0) sb.append('\n');
                sb.append(trimmed);
                if (sb.length() > MAX_AISLIST_BODY) break;
            }
        }
        return sb.toString();
    }

    private static byte[] readBytes(InputStream in, int maxBytes) throws Exception {
        try (InputStream input = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = input.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > maxBytes) break;
            }
            return out.toByteArray();
        }
    }

    private static void deliver(String id, int status, String body) {
        final String js = "window.youtv&&youtv.deliver(" + id + "," + status + "," + JSONObject.quote(body) + ");";
        main.post(() -> TvScripts.evaluate(js));
    }
}

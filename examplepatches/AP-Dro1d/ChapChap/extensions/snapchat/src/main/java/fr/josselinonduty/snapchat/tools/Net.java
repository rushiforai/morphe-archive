package fr.josselinonduty.snapchat.tools;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Small HTTP helper (no third-party dependencies). */
public final class Net {
    private static final String TAG = "SnapTweaksNet";
    public static final String UA = "Mozilla/5.0 (Linux; Android 15; SnapTweaks) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";
    public static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    public static final String MAP_UA = "SnapTweaks/1.0 (Android; FakeTraveler)";

    public static final class Response {
        public final int code;
        public final String contentType;
        public final String finalUrl;
        public final byte[] body;

        Response(int code, String contentType, String finalUrl, byte[] body) {
            this.code = code;
            this.contentType = contentType == null ? "" : contentType;
            this.finalUrl = finalUrl;
            this.body = body;
        }

        public String text() {
            return new String(body, StandardCharsets.UTF_8);
        }
    }

    private Net() {}

    public static Response get(String url, String userAgent, int maxBytes, int timeoutMs) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL current = new URL(url);
            for (int redirect = 0; redirect < 6; redirect++) {
                conn = (HttpURLConnection) current.openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(timeoutMs);
                conn.setReadTimeout(timeoutMs);
                conn.setRequestProperty("User-Agent", userAgent == null ? UA : userAgent);
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Accept-Language", "en-US,en;q=0.8");
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    if (loc == null) throw new java.io.IOException("Redirect without Location");
                    current = new URL(current, loc);
                    conn = null;
                    continue;
                }
                InputStream in = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                if (in != null) {
                    byte[] buf = new byte[16384];
                    int total = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        if (total + n > maxBytes) throw new java.io.IOException("Response too large");
                        out.write(buf, 0, n);
                        total += n;
                    }
                    in.close();
                }
                return new Response(code, conn.getContentType(), current.toString(), out.toByteArray());
            }
            throw new java.io.IOException("Too many redirects");
        } catch (Exception e) {
            Log.w(TAG, "GET failed: " + url, e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static Response get(String url, String userAgent, int maxBytes) throws Exception {
        return get(url, userAgent, maxBytes, 20000);
    }

    public static String extensionForMime(String mime) {
        String m = mime == null ? "" : mime.toLowerCase(Locale.ROOT);
        if (m.contains("jpeg") || m.contains("jpg")) return ".jpg";
        if (m.contains("png")) return ".png";
        if (m.contains("webp")) return ".webp";
        if (m.contains("gif")) return ".gif";
        if (m.contains("mp4")) return ".mp4";
        if (m.contains("webm")) return ".webm";
        if (m.contains("quicktime")) return ".mov";
        if (m.contains("mpeg") || m.contains("mp3")) return ".mp3";
        if (m.contains("m4a")) return ".m4a";
        if (m.contains("ogg")) return ".ogg";
        if (m.contains("wav")) return ".wav";
        return "";
    }

    public static boolean isImage(String mime) {
        return mime != null && mime.toLowerCase(Locale.ROOT).startsWith("image/");
    }

    public static boolean isVideo(String mime) {
        return mime != null && mime.toLowerCase(Locale.ROOT).startsWith("video/");
    }

    public static boolean isAudio(String mime) {
        return mime != null && mime.toLowerCase(Locale.ROOT).startsWith("audio/");
    }
}

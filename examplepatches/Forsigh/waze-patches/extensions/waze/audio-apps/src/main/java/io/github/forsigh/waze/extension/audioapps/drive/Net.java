package io.github.forsigh.waze.extension.audioapps.drive;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

/** Plain HTTPS GET for the public, keyless sources (weather, fuel prices). IO thread only. */
final class Net {
    private static final String UA = "Mozilla/5.0 (Linux; Android) WazeDrivingAssistant/1.0";

    private Net() {
    }

    /** The body as text, or null on any failure (offline, 4xx/5xx, larger than {@code maxBytes}). */
    static String get(String url, int maxBytes) {
        return get(url, maxBytes, 10_000, 25_000);
    }

    /** The body as text with custom timeouts, or null on any failure. */
    static String get(String url, int maxBytes, int connectTimeoutMs, int readTimeoutMs) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(connectTimeoutMs);
            c.setReadTimeout(readTimeoutMs);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept", "application/json, text/csv, */*");
            c.setRequestProperty("Accept-Encoding", "gzip");
            int code = c.getResponseCode();
            if (code / 100 != 2) {
                Drive.log("net: " + code + " " + host(url));
                return null;
            }
            InputStream in = c.getInputStream();
            if ("gzip".equalsIgnoreCase(c.getContentEncoding())) in = new GZIPInputStream(in);
            ByteArrayOutputStream out = new ByteArrayOutputStream(64 * 1024);
            byte[] buf = new byte[16 * 1024];
            int n, total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > maxBytes) {
                    Drive.log("net: too large " + host(url));
                    return null;
                }
                out.write(buf, 0, n);
            }
            in.close();
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Drive.log("net: " + host(url) + " " + t.getClass().getSimpleName());
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /**
     * An open stream on the body for a large file read as it comes (national price lists), or null on
     * failure. The caller closes it.
     */
    static InputStream open(String url) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(10_000);
            c.setReadTimeout(40_000);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept-Encoding", "gzip");
            int code = c.getResponseCode();
            if (code / 100 != 2) {
                Drive.log("net: " + code + " " + host(url));
                c.disconnect();
                return null;
            }
            InputStream in = c.getInputStream();
            return "gzip".equalsIgnoreCase(c.getContentEncoding()) ? new GZIPInputStream(in) : in;
        } catch (Throwable t) {
            Drive.log("net: " + host(url) + " " + t.getClass().getSimpleName());
            return null;
        }
    }

    private static String host(String url) {
        try {
            return new URL(url).getHost();
        } catch (Throwable t) {
            return "?";
        }
    }
}

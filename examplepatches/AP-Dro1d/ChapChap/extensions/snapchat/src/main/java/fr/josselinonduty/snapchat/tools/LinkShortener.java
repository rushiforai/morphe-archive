package fr.josselinonduty.snapchat.tools;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Bettercord-inspired link shortener helper for is.gd and TinyURL. Network calls run off the UI thread. */
public final class LinkShortener {
    private static final int MAX_URL = 2048;

    private LinkShortener() {}

    /** Returns a trimmed http/https URL or null when invalid. */
    public static String validate(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty() || s.length() > MAX_URL || s.contains("\n") || s.contains("\r")) return null;
        String low = s.toLowerCase(Locale.ROOT);
        if (!low.startsWith("http://") && !low.startsWith("https://")) return null;
        try {
            java.net.URL u = new java.net.URL(s);
            if (u.getHost() == null || u.getHost().isEmpty()) return null;
            return s;
        } catch (Throwable t) {
            return null;
        }
    }

    public static String endpoint(String provider, String url) throws Exception {
        String encoded = URLEncoder.encode(url, "UTF-8");
        if ("tinyurl".equalsIgnoreCase(provider)) return "https://tinyurl.com/api-create.php?url=" + encoded;
        return "https://is.gd/create.php?format=simple&url=" + encoded;
    }

    /** Blocking call; invoke from a background thread. */
    public static String shorten(String rawUrl, String provider) throws Exception {
        String url = validate(rawUrl);
        if (url == null) throw new IllegalArgumentException("Enter a valid http(s) URL");
        Net.Response response = Net.get(endpoint(provider, url), Net.UA, 4096, 12000);
        if (response.code != 200) throw new IOException("Shortener returned HTTP " + response.code);
        String body = response.text().trim();
        if (!(body.startsWith("https://") || body.startsWith("http://")) || body.length() > 512)
            throw new IOException("Unexpected shortener response");
        return body;
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        boolean valid = validate(" https://example.com/a?b=1 ").equals("https://example.com/a?b=1")
                && validate("http://example.com") != null;
        boolean reject = validate("ftp://example.com") == null && validate("javascript:alert(1)") == null
                && validate("not a url") == null && validate("") == null && validate("https://example.com/\n") == null;
        sb.append((valid && reject ? "PASS " : "FAIL ") + "link_shortener_validates_http_urls\n");
        if (valid && reject) pass++; else fail++;
        try {
            boolean enc = endpoint("is.gd", "https://example.com/a b?x=1").equals("https://is.gd/create.php?format=simple&url=https%3A%2F%2Fexample.com%2Fa+b%3Fx%3D1")
                    && endpoint("tinyurl", "https://example.com").startsWith("https://tinyurl.com/api-create.php?url=");
            sb.append((enc ? "PASS " : "FAIL ") + "link_shortener_endpoint_encoding\n");
            if (enc) pass++; else fail++;
        } catch (Throwable t) {
            sb.append("FAIL link_shortener_endpoint_exception\n"); fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}

/*
 * Copyright 2026 Save Instants contributors
 *
 * The rule HushGram's MediaUrlPolicy applies, in the small: the extension only ever fetches
 * HTTPS addresses on Meta's media servers, the first one and every redirect.
 */
package app.saveinstants.extension;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

final class MediaUrls {
    private static final String[] DOMAINS = {"fbcdn.net", "fbsbx.com", "cdninstagram.com"};
    private static final int MAX_REDIRECTS = 5;

    private MediaUrls() {
    }

    /** Why [url] may not be fetched, or null when it may. */
    static String refusal(URL url) {
        if (!"https".equalsIgnoreCase(url.getProtocol())) return "it is not HTTPS";
        if (url.getUserInfo() != null) return "it carries user info";
        String host = url.getHost();
        if (host == null || host.isEmpty()) return "it has no host";
        String name = host.toLowerCase(Locale.ROOT);
        while (name.endsWith(".")) name = name.substring(0, name.length() - 1);
        for (String domain : DOMAINS) {
            if (name.equals(domain) || name.endsWith("." + domain)) return null;
        }
        return "it is not on a Meta media server";
    }

    /** An open, answered (200) connection to [address], following redirects only where [refusal] allows. */
    static HttpURLConnection open(String address) throws IOException {
        String next = address;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            URL url = new URL(next);
            String why = refusal(url);
            if (why != null) throw new IOException("Refused " + url.getHost() + ": " + why);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(30_000);
            int code = connection.getResponseCode();
            if (code == HttpURLConnection.HTTP_OK) return connection;
            if (code >= 300 && code < 400) {
                String location = connection.getHeaderField("Location");
                connection.disconnect();
                if (location == null) throw new IOException("Redirect without a location");
                next = new URL(url, location).toString();
                continue;
            }
            connection.disconnect();
            throw new IOException("HTTP " + code);
        }
        throw new IOException("Too many redirects");
    }
}
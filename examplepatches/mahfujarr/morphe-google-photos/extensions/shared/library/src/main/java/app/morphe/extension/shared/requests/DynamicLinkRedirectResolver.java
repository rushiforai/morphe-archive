package app.morphe.extension.shared.requests;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Pure-Java HTTPS resolver for Google Photos short dynamic links ({@code photos.app.goo.gl}).
 *
 * <p>Resolves both long dynamic links carrying an explicit {@code ?link=} query parameter and
 * short links via trusted HTTPS redirects to {@code photos.google.com}. Never sends credentials
 * or cookies and refuses redirects to non-Google hosts.
 */
public final class DynamicLinkRedirectResolver {
    private static final int MAX_REDIRECTS = 5;
    private static final int TIMEOUT_MS = 10000;

    private DynamicLinkRedirectResolver() {}

    /**
     * Resolves a {@code photos.app.goo.gl} URL to its target {@code photos.google.com} URL.
     *
     * @return the resolved HTTPS target URL, or {@code null} if the URL is not a supported
     *         short link or could not be safely resolved.
     */
    public static String resolve(String rawUrl) {
        URI initial = parseInitial(rawUrl);
        if (initial == null) {
            return null;
        }
        String current = initial.toString();

        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            URI uri = parseHttps(current);
            if (uri == null) {
                return null;
            }
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            if (isPhotosTargetHost(host)) {
                return uri.toString();
            }
            if (!isAllowedShortLinkHost(host)) {
                return null;
            }
            if ("photos.app.goo.gl".equals(host)) {
                String embedded = extractQueryLink(uri);
                if (embedded != null) {
                    return embedded;
                }
            }
            if (hop == MAX_REDIRECTS) {
                return null;
            }

            String next = fetchRedirectLocation(uri);
            if (next == null) {
                return null;
            }
            current = next;
        }
        return null;
    }

    static boolean isPhotosTargetHost(String host) {
        if (host == null) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        return "photos.google.com".equals(lower) || "photos.sandbox.google.com".equals(lower);
    }

    static boolean isAllowedShortLinkHost(String host) {
        if (host == null) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        return "photos.app.goo.gl".equals(lower) || "goo.gl".equals(lower);
    }

    private static URI parseInitial(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null || uri.getRawUserInfo() != null) {
                return null;
            }
            if (!"photos.app.goo.gl".equalsIgnoreCase(host)) {
                return null;
            }
            if ("https".equalsIgnoreCase(scheme)) {
                if (uri.getPort() != -1 && uri.getPort() != 443) return null;
                return uri;
            }
            if ("http".equalsIgnoreCase(scheme)) {
                if (uri.getPort() != -1 && uri.getPort() != 80) return null;
                return new URI("https", null, host, -1, uri.getRawPath(), uri.getRawQuery(), uri.getRawFragment());
            }
            return null;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    private static URI parseHttps(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            URI uri = new URI(value);
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || uri.getRawUserInfo() != null
                    || (uri.getPort() != -1 && uri.getPort() != 443)) {
                return null;
            }
            return uri;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    static String extractQueryLink(URI uri) {
        String rawQuery = uri.getRawQuery();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return null;
        }
        String[] pairs = rawQuery.split("&");
        for (String pair : pairs) {
            int eq = pair.indexOf('=');
            if (eq <= 0) continue;
            String key = pair.substring(0, eq);
            if (!"link".equals(key)) continue;
            String rawVal = pair.substring(eq + 1);
            try {
                String decoded = URLDecoder.decode(rawVal, StandardCharsets.UTF_8.name());
                URI target = parseHttps(decoded);
                if (target != null && isPhotosTargetHost(target.getHost())) {
                    return target.toString();
                }
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    private static String fetchRedirectLocation(URI uri) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)");

            int status = conn.getResponseCode();
            if (status != 301 && status != 302 && status != 303 && status != 307 && status != 308) {
                return null;
            }
            String location = conn.getHeaderField("Location");
            if (location == null || location.isEmpty()) {
                return null;
            }
            URI resolved = uri.resolve(new URI(location));
            URI safe = parseHttps(resolved.toString());
            if (safe == null) {
                return null;
            }
            String nextHost = safe.getHost();
            if (!isPhotosTargetHost(nextHost) && !isAllowedShortLinkHost(nextHost)) {
                return null;
            }
            return safe.toString();
        } catch (IOException | URISyntaxException | IllegalArgumentException e) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}

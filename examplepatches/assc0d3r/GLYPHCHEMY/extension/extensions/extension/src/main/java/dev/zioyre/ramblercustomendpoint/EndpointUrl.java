package dev.zioyre.ramblercustomendpoint;

import java.net.URI;
import java.util.Locale;

/**
 * Parsed gateway URL. Users enter the WebSocket URL ({@code ws://host:port/v1/rambler/stream} or
 * just {@code wss://host}); the health URL is derived from it so both always hit the same gateway.
 */
public final class EndpointUrl {
    public static final String STREAM_PATH = "/v1/rambler/stream";
    public static final String HEALTH_PATH = "/v1/rambler/health";

    public final boolean secure;
    public final String host;
    public final int port;
    /** Path prefix in front of {@code /v1/rambler/...}, never ending with '/'. */
    public final String basePath;
    /** Raw query (without '?') preserved from the user URL, or empty. */
    public final String query;

    private EndpointUrl(boolean secure, String host, int port, String basePath, String query) {
        this.secure = secure;
        this.host = host;
        this.port = port;
        this.basePath = basePath;
        this.query = query;
    }

    /** Returns {@code null} instead of throwing for anything that is not a usable ws(s) URL. */
    public static EndpointUrl parseOrNull(String raw) {
        try {
            return parse(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static EndpointUrl parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Gateway URL is empty");
        }
        URI uri;
        try {
            uri = new URI(raw.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Malformed gateway URL: " + e.getMessage());
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        boolean secure;
        switch (scheme) {
            case "ws":
            case "http":
                secure = false;
                break;
            case "wss":
            case "https":
                secure = true;
                break;
            default:
                throw new IllegalArgumentException("Gateway URL must start with ws:// or wss://");
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            throw new IllegalArgumentException("Gateway URL has no host");
        }
        if (host.startsWith("[") && host.endsWith("]")) {
            host = host.substring(1, host.length() - 1);
        }
        int port = uri.getPort();
        if (port == -1) {
            port = secure ? 443 : 80;
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Gateway URL port out of range");
        }
        String path = uri.getRawPath() == null ? "" : uri.getRawPath();
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        if (path.endsWith(STREAM_PATH)) {
            path = path.substring(0, path.length() - STREAM_PATH.length());
        } else if (path.endsWith(HEALTH_PATH)) {
            path = path.substring(0, path.length() - HEALTH_PATH.length());
        }
        String query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
        return new EndpointUrl(secure, host, port, path, query);
    }

    public String streamPathAndQuery() {
        return basePath + STREAM_PATH + (query.isEmpty() ? "" : "?" + query);
    }

    public String healthPath() {
        return basePath + HEALTH_PATH;
    }

    /** Host header value: bracketed IPv6 and explicit port only when non-default. */
    public String hostHeader() {
        String h = host.indexOf(':') >= 0 ? "[" + host + "]" : host;
        boolean defaultPort = (secure && port == 443) || (!secure && port == 80);
        return defaultPort ? h : h + ":" + port;
    }

    public String streamUrl() {
        return (secure ? "wss://" : "ws://") + hostHeader() + streamPathAndQuery();
    }

    public String healthUrl() {
        return (secure ? "https://" : "http://") + hostHeader() + healthPath();
    }

    @Override
    public String toString() {
        return streamUrl();
    }
}

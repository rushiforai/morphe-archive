package android.net;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class Uri {
    private final String raw;
    private final URI parsed;

    private Uri(String raw) {
        this.raw = raw != null ? raw : "";
        URI u = null;
        try {
            u = new URI(this.raw.replace(" ", "%20"));
        } catch (Throwable ignored) {
        }
        this.parsed = u;
    }

    public static Uri parse(String uriString) {
        if (uriString == null) throw new NullPointerException("uriString");
        return new Uri(uriString);
    }

    public String getScheme() {
        if (parsed != null && parsed.getScheme() != null) return parsed.getScheme();
        int colon = raw.indexOf(':');
        return colon > 0 ? raw.substring(0, colon) : null;
    }

    public String getAuthority() {
        if (parsed != null && parsed.getAuthority() != null) return parsed.getAuthority();
        int idx = raw.indexOf("://");
        if (idx < 0) return null;
        int start = idx + 3;
        int slash = raw.indexOf('/', start);
        int q = raw.indexOf('?', start);
        int end = slash >= 0 ? slash : (q >= 0 ? q : raw.length());
        return raw.substring(start, end);
    }

    public String getHost() {
        return getAuthority();
    }

    public String getPath() {
        if (parsed != null && parsed.getRawPath() != null) {
            try {
                return URLDecoder.decode(parsed.getRawPath(), StandardCharsets.UTF_8.name());
            } catch (Throwable ignored) {
                return parsed.getPath();
            }
        }
        int idx = raw.indexOf("://");
        if (idx < 0) return raw;
        int slash = raw.indexOf('/', idx + 3);
        if (slash < 0) return "";
        int q = raw.indexOf('?', slash);
        return q >= 0 ? raw.substring(slash, q) : raw.substring(slash);
    }

    public String getQueryParameter(String key) {
        String q = parsed != null ? parsed.getRawQuery() : null;
        if (q == null) {
            int qi = raw.indexOf('?');
            if (qi >= 0) q = raw.substring(qi + 1);
        }
        if (q == null || key == null) return null;
        for (String pair : q.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String k = pair.substring(0, eq);
                if (key.equals(k)) {
                    try {
                        return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8.name());
                    } catch (Throwable e) {
                        return pair.substring(eq + 1);
                    }
                }
            }
        }
        return null;
    }

    public static String encode(String s) {
        if (s == null) return null;
        try {
            return URLEncoder.encode(s, StandardCharsets.UTF_8.name());
        } catch (Throwable e) {
            return s;
        }
    }

    @Override
    public String toString() {
        return raw;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Uri)) return false;
        return Objects.equals(raw, ((Uri) o).raw);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(raw);
    }
}
